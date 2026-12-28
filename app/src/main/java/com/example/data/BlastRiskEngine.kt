package com.example.data

import java.util.Locale
import kotlin.math.roundToInt

object BlastRiskEngine {

    fun assess(
        telemetry: ParsedTelemetry,
        previous: TelemetryReadingEntity?,
        thresholds: AlertThresholds,
        language: AppLanguage,
    ): BlastAssessment {
        val factors = mutableListOf<String>()
        var weightedScore = 0f

        fun evaluateHigh(
            value: Float?,
            warn: Float,
            crit: Float,
            maxWeight: Float,
            labelEn: String,
            labelTe: String,
            unit: String,
        ) {
            if (value == null) return
            val ratio = when {
                value >= crit -> {
                    val over = ((value - crit) / (crit * 0.25f).coerceAtLeast(1f)).coerceIn(0f, 0.2f)
                    (0.85f + over).coerceAtMost(1f)
                }
                value >= warn -> {
                    0.45f + 0.40f * ((value - warn) / (crit - warn).coerceAtLeast(1f))
                }
                else -> {
                    0.45f * (value / warn.coerceAtLeast(1f)).coerceIn(0f, 1f)
                }
            }
            weightedScore += ratio * maxWeight
            val formatted = String.format(Locale.US, "%.1f%s", value, unit)
            if (value >= crit) {
                factors += if (language == AppLanguage.TELUGU) "$labelTe తీవ్ర స్థాయి ($formatted)" else "$labelEn critical ($formatted)"
            } else if (value >= warn) {
                factors += if (language == AppLanguage.TELUGU) "$labelTe హెచ్చరిక ($formatted)" else "$labelEn elevated ($formatted)"
            }
        }

        // Core thermal, gas, load, oil, and vibration weights (total ~100)
        evaluateHigh(telemetry.oilTemp, thresholds.oilTempWarn, thresholds.oilTempCrit, 28f, "Oil temperature", "నూనె ఉష్ణోగ్రత", "°C")
        evaluateHigh(telemetry.windingTemp, thresholds.windingTempWarn, thresholds.windingTempCrit, 20f, "Winding hot-spot", "వైండింగ్ వేడి", "°C")
        evaluateHigh(telemetry.gasPpm, thresholds.gasWarnPpm, thresholds.gasCritPpm, 24f, "Flammable gas/smoke", "మండే వాయువు/పొగ", " ppm")
        evaluateHigh(telemetry.loadCurrent, thresholds.currentWarnA, thresholds.currentCritA, 12f, "Overload current", "లోడ్ కరెంట్", "A")
        evaluateHigh(telemetry.vibrationG, thresholds.vibrationWarnG, thresholds.vibrationCritG, 8f, "Tank vibration", "కంపనం", "g")

        // Oil level (lower is worse)
        telemetry.oilLevelPct?.let { lvl ->
            val ratio = when {
                lvl <= thresholds.oilLevelCritPct -> 1.0f
                lvl <= thresholds.oilLevelWarnPct -> 0.5f + 0.5f * ((thresholds.oilLevelWarnPct - lvl) / (thresholds.oilLevelWarnPct - thresholds.oilLevelCritPct).coerceAtLeast(1f))
                else -> ((100f - lvl) / (100f - thresholds.oilLevelWarnPct).coerceAtLeast(1f)).coerceIn(0f, 0.4f)
            }
            weightedScore += ratio * 8f
            val fmt = "${lvl.roundToInt()}%"
            if (lvl <= thresholds.oilLevelCritPct) {
                factors += if (language == AppLanguage.TELUGU) "నూనె మట్టం ప్రమాదకరంగా తగ్గింది ($fmt)" else "Oil level critically low ($fmt)"
            } else if (lvl <= thresholds.oilLevelWarnPct) {
                factors += if (language == AppLanguage.TELUGU) "నూనె మట్టం తక్కువ ($fmt)" else "Oil level low ($fmt)"
            }
        }

        // Thermal rate-of-rise spike
        var ratePerMin: Float? = null
        if (telemetry.oilTemp != null && previous?.oilTemp != null && !telemetry.isTestPacket) {
            val dtMin = ((telemetry.timestamp - previous.timestamp) / 60_000f).coerceAtLeast(0.05f)
            if (dtMin <= 15f) {
                val ror = (telemetry.oilTemp - previous.oilTemp) / dtMin
                ratePerMin = ror
                if (ror >= 3.0f) {
                    weightedScore += 12f
                    val rorFmt = String.format(Locale.US, "+%.1f°C/m", ror)
                    factors += if (language == AppLanguage.TELUGU) "వేగవంతమైన ఉష్ణోగ్రత పెరుగుదల ($rorFmt)" else "Rapid thermal spike ($rorFmt)"
                }
            }
        }

        // If ESP32 message itself signals fire/blast/smoke keywords, boost score
        val msgLower = telemetry.espMessage?.lowercase(Locale.US).orEmpty()
        if (msgLower.contains("blast") || msgLower.contains("fire") || msgLower.contains("explosion") || msgLower.contains("arc")) {
            weightedScore = maxOf(weightedScore, 92f)
            factors += if (language == AppLanguage.TELUGU) "ESP32 అత్యవసర హెచ్చరిక సందేశం" else "ESP32 emergency keyword triggered"
        }

        val finalScore = weightedScore.roundToInt().coerceIn(0, 100)
        val computedLevel = when {
            finalScore >= 75 -> RiskLevel.CRITICAL
            finalScore >= 52 -> RiskLevel.WARNING
            finalScore >= 32 -> RiskLevel.ELEVATED
            else -> RiskLevel.NORMAL
        }
        val level = telemetry.statusOverride?.let { override ->
            if (override.priority > computedLevel.priority) override else computedLevel
        } ?: computedLevel

        val summary = when {
            factors.isNotEmpty() -> factors.joinToString(" • ")
            language == AppLanguage.TELUGU -> "అన్ని పారామీటర్లు సురక్షిత పరిధిలో ఉన్నాయి."
            else -> "All monitored parameters are within safe thermal limits."
        }

        return BlastAssessment(
            score = finalScore,
            level = level,
            factors = factors,
            rateOfRisePerMin = ratePerMin,
            formattedSummary = summary,
        )
    }

    fun buildSmsBody(
        telemetry: ParsedTelemetry,
        assessment: BlastAssessment,
        language: AppLanguage,
    ): String {
        val prefix = if (telemetry.isTestPacket) "[TEST] " else ""
        val sb = StringBuilder()
        if (language == AppLanguage.TELUGU) {
            sb.append("${prefix}TransGuard హెచ్చరిక [${assessment.level.label}]\n")
            sb.append("ట్రాన్స్‌ఫార్మర్: ${telemetry.nodeId} | పేలుడు ప్రమాదం: ${assessment.score}%\n")
            telemetry.oilTemp?.let { sb.append("నూనె వేడి: ${String.format(Locale.US, "%.1f", it)}°C  ") }
            telemetry.gasPpm?.let { sb.append("వాయువు: ${it.roundToInt()}ppm  ") }
            telemetry.loadCurrent?.let { sb.append("లోడ్: ${String.format(Locale.US, "%.1f", it)}A") }
            sb.append("\n")
            if (!telemetry.espMessage.isNullOrBlank()) {
                sb.append("ESP32 సందేశం: ${telemetry.espMessage}\n")
            }
            if (telemetry.hasGps) {
                val lat = String.format(Locale.US, "%.6f", telemetry.latitude)
                val lng = String.format(Locale.US, "%.6f", telemetry.longitude)
                sb.append("GPS: $lat, $lng\n")
                sb.append("మ్యాప్: https://maps.google.com/?q=$lat,$lng")
            } else {
                sb.append("GPS: లభ్యం కాలేదు")
            }
        } else {
            sb.append("${prefix}TransGuard ALERT [${assessment.level.label}]\n")
            sb.append("Node: ${telemetry.nodeId} | Blast Risk: ${assessment.score}%\n")
            telemetry.oilTemp?.let { sb.append("Oil: ${String.format(Locale.US, "%.1f", it)}°C  ") }
            telemetry.gasPpm?.let { sb.append("Gas: ${it.roundToInt()}ppm  ") }
            telemetry.loadCurrent?.let { sb.append("Load: ${String.format(Locale.US, "%.1f", it)}A") }
            sb.append("\n")
            if (!telemetry.espMessage.isNullOrBlank()) {
                sb.append("ESP32: ${telemetry.espMessage}\n")
            }
            if (telemetry.hasGps) {
                val lat = String.format(Locale.US, "%.6f", telemetry.latitude)
                val lng = String.format(Locale.US, "%.6f", telemetry.longitude)
                sb.append("GPS: $lat, $lng\n")
                sb.append("Map: https://maps.google.com/?q=$lat,$lng")
            } else {
                sb.append("GPS: Not available")
            }
        }
        return sb.toString().trim()
    }
}
