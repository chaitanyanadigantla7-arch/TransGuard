package com.example.ai

import android.util.Log
import com.example.data.AppLanguage
import com.example.data.BlastAssessment
import com.example.data.ParsedTelemetry
import com.google.firebase.Firebase
import com.google.firebase.ai.GenerativeModel
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.Content
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.ServerException
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.util.Locale

private const val TAG = "TransGuardAI"
private const val PRIMARY_TIMEOUT_MS = 25_000L
private const val FALLBACK_TIMEOUT_MS = 35_000L

private val TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:429|503|504)\\b")
private val NON_TRANSIENT_HTTP_STATUS_REGEX = Regex("\\b(?:400|401|403)\\b")
private val TRANSIENT_SERVER_ERROR_PHRASES = listOf(
    "unavailable",
    "overloaded",
    "high demand",
    "resource exhausted",
    "resource_exhausted",
    "quota",
    "rate limit",
    "too many requests",
    "deadline exceeded",
)

data class AiDiagnosisReport(
    val riskSummary: String,
    val probableCauses: List<String>,
    val immediateActions: List<String>,
    val maintenanceSteps: List<String>,
    val smsDraft: String,
    val generatedAtMs: Long = System.currentTimeMillis(),
)

data class AiChatMessage(
    val id: Long = System.nanoTime(),
    val isUser: Boolean,
    val text: String,
    val isStreaming: Boolean = false,
    val isError: Boolean = false,
)

sealed interface AiDiagnosisState {
    data object Idle : AiDiagnosisState
    data object Loading : AiDiagnosisState
    data class Success(val report: AiDiagnosisReport) : AiDiagnosisState
    data class Error(val message: String) : AiDiagnosisState
}

class TransGuardAiAssistant {

    private val systemPrompt = content {
        text(
            "You are TransGuard Safety Analyst, an expert electrical distribution transformer " +
                "diagnostics engineer helping field technicians, utility operators, and public users. " +
                "Give practical, concise, safety-first guidance about transformer overheating, oil " +
                "degradation, dissolved gas / smoke (MQ-2/MQ-5), overload current, vibration, blast " +
                "prevention, ESP32 Wi-Fi + GPS telemetry setup, and SMS alerting. Always emphasize " +
                "de-energizing safely, keeping clear of blast zones, and contacting authorized utility " +
                "protection engineers for high-voltage hazards.",
        )
    }

    private val diagnosisSchema = Schema.obj(
        properties = mapOf(
            "riskSummary" to Schema.string(description = "Concise 2-sentence engineering assessment of current transformer condition and blast risk."),
            "probableCauses" to Schema.array(
                items = Schema.string(),
                description = "2 to 4 likely root causes based on the sensor readings.",
            ),
            "immediateActions" to Schema.array(
                items = Schema.string(),
                description = "2 to 4 urgent, safety-first actions for operators.",
            ),
            "maintenanceSteps" to Schema.array(
                items = Schema.string(),
                description = "2 to 4 preventive maintenance checks once safe.",
            ),
            "smsDraft" to Schema.string(description = "Concise SMS alert message summarizing the risk and recommended action (under 160 characters)."),
        ),
    )

    private fun createChatModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt,
        )

    private fun createDiagnosisModel(modelName: String, level: ThinkingLevel): GenerativeModel =
        Firebase.ai.generativeModel(
            modelName = modelName,
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = diagnosisSchema
                maxOutputTokens = 4096
                thinkingConfig = thinkingConfig {
                    thinkingLevel = level
                }
            },
            systemInstruction = systemPrompt,
        )

    // Lazy initialization prevents Firebase.ai evaluation before configureAppCheck() runs
    private val primaryChatModel by lazy {
        createChatModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }
    private val fallbackChatModel by lazy {
        createChatModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private val primaryDiagnosisModel by lazy {
        createDiagnosisModel("gemini-4-hydrogen", ThinkingLevel.LOW)
    }
    private val fallbackDiagnosisModel by lazy {
        createDiagnosisModel("gemini-3.5-flash-lite", ThinkingLevel.MINIMAL)
    }

    private fun isTransientAiFailure(e: Exception): Boolean {
        if (e is RequestTimeoutException || e is QuotaExceededException) return true
        if (e is ServerException) {
            val msg = e.message.orEmpty().lowercase(Locale.US)
            if ("app check" in msg || NON_TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg)) {
                return false
            }
            return TRANSIENT_HTTP_STATUS_REGEX.containsMatchIn(msg) ||
                TRANSIENT_SERVER_ERROR_PHRASES.any { it in msg }
        }
        return false
    }

    private suspend fun <T> runWithFallback(
        primary: GenerativeModel,
        fallback: GenerativeModel,
        block: suspend (GenerativeModel) -> T,
    ): T {
        try {
            return withTimeout(PRIMARY_TIMEOUT_MS) { block(primary) }
        } catch (e: TimeoutCancellationException) {
            currentCoroutineContext().ensureActive()
            Log.w(TAG, "Primary model timed out after ${PRIMARY_TIMEOUT_MS}ms; falling back", e)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            if (!isTransientAiFailure(e)) throw e
            Log.w(TAG, "Primary model hit transient error; falling back", e)
        }
        return withTimeout(FALLBACK_TIMEOUT_MS) { block(fallback) }
    }

    suspend fun diagnoseTransformer(
        telemetry: ParsedTelemetry,
        assessment: BlastAssessment?,
        language: AppLanguage,
    ): AiDiagnosisReport {
        val langInstruction = if (language == AppLanguage.TELUGU) {
            "Respond strictly in clear, natural Telugu (తెలుగు) script for all JSON field values. Keep technical units like °C, ppm, A, V, g as-is."
        } else {
            "Respond in clear, professional English."
        }

        val prompt = buildString {
            appendLine("Analyze this distribution transformer snapshot from TransGuard ESP32 telemetry:")
            appendLine("- Node ID: ${telemetry.nodeId}")
            appendLine("- Computed Blast Risk Score: ${assessment?.score ?: 0}% (${assessment?.level?.label ?: "UNKNOWN"})")
            telemetry.oilTemp?.let { appendLine("- Oil Temperature: ${String.format(Locale.US, "%.1f", it)} °C") }
            telemetry.windingTemp?.let { appendLine("- Winding Hot-Spot Temp: ${String.format(Locale.US, "%.1f", it)} °C") }
            telemetry.gasPpm?.let { appendLine("- Flammable Gas / Smoke (MQ sensor): ${it.toInt()} ppm") }
            telemetry.loadCurrent?.let { appendLine("- Load Current: ${String.format(Locale.US, "%.1f", it)} A") }
            telemetry.oilLevelPct?.let { appendLine("- Oil Level: ${it.toInt()} %") }
            telemetry.vibrationG?.let { appendLine("- Tank Vibration: ${String.format(Locale.US, "%.2f", it)} g") }
            telemetry.humidityPct?.let { appendLine("- Ambient Humidity: ${it.toInt()} %") }
            telemetry.voltageV?.let { appendLine("- Line Voltage: ${String.format(Locale.US, "%.1f", it)} V") }
            if (telemetry.hasGps) {
                appendLine("- GPS: ${String.format(Locale.US, "%.6f", telemetry.latitude)}, ${String.format(Locale.US, "%.6f", telemetry.longitude)}")
            }
            if (!telemetry.espMessage.isNullOrBlank()) {
                appendLine("- ESP32 Alert Message: ${telemetry.espMessage}")
            }
            if (!assessment?.factors.isNullOrEmpty()) {
                appendLine("- Flagged Factors: ${assessment!!.factors.joinToString("; ")}")
            }
            appendLine(langInstruction)
        }

        val rawJson = runWithFallback(primaryDiagnosisModel, fallbackDiagnosisModel) { model ->
            val buffer = StringBuilder()
            model.generateContentStream(prompt).collect { chunk ->
                buffer.append(chunk.text.orEmpty())
            }
            buffer.toString()
        }

        if (rawJson.isBlank()) {
            throw IllegalStateException("AI model returned an empty diagnosis.")
        }

        val json = JSONObject(rawJson)
        fun readList(key: String): List<String> {
            val arr = json.optJSONArray(key) ?: return emptyList()
            return (0 until arr.length()).mapNotNull { arr.optString(it).takeIf { s -> s.isNotBlank() } }
        }

        return AiDiagnosisReport(
            riskSummary = json.optString("riskSummary").ifBlank { rawJson },
            probableCauses = readList("probableCauses"),
            immediateActions = readList("immediateActions"),
            maintenanceSteps = readList("maintenanceSteps"),
            smsDraft = json.optString("smsDraft"),
        )
    }

    suspend fun streamChatReply(
        history: List<AiChatMessage>,
        userQuestion: String,
        telemetryContext: ParsedTelemetry?,
        assessment: BlastAssessment?,
        language: AppLanguage,
        onPartialText: (String) -> Unit,
    ): String {
        val chatHistory = mutableListOf<Content>()
        history.filter { !it.isError && it.text.isNotBlank() }.takeLast(10).forEach { msg ->
            chatHistory += content(if (msg.isUser) "user" else "model") {
                text(msg.text)
            }
        }

        val ctxBlock = if (telemetryContext != null) {
            buildString {
                append("[Live TransGuard Snapshot - Node: ${telemetryContext.nodeId}")
                assessment?.let { append(", Risk: ${it.score}% ${it.level.label}") }
                telemetryContext.oilTemp?.let { append(", Oil: ${String.format(Locale.US, "%.1f", it)}°C") }
                telemetryContext.gasPpm?.let { append(", Gas: ${it.toInt()}ppm") }
                telemetryContext.loadCurrent?.let { append(", Current: ${String.format(Locale.US, "%.1f", it)}A") }
                telemetryContext.oilLevelPct?.let { append(", OilLvl: ${it.toInt()}%") }
                append("]\n")
            }
        } else {
            ""
        }

        val langNote = if (language == AppLanguage.TELUGU) {
            "\n(Please reply clearly in Telugu script.)"
        } else {
            ""
        }

        val fullUserPrompt = "$ctxBlock$userQuestion$langNote"

        return runWithFallback(primaryChatModel, fallbackChatModel) { model ->
            val chat = model.startChat(history = chatHistory)
            val buffer = StringBuilder()
            chat.sendMessageStream(fullUserPrompt).collect { chunk ->
                val delta = chunk.text
                if (!delta.isNullOrEmpty()) {
                    buffer.append(delta)
                    onPartialText(buffer.toString())
                }
            }
            buffer.toString()
        }
    }
}
