package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ai.AiChatMessage
import com.example.ai.AiDiagnosisReport
import com.example.ai.AiDiagnosisState
import com.example.data.AppLanguage
import com.example.data.ParsedTelemetry
import com.example.ui.theme.TransGuardTokens

@Composable
fun AiScreen(
    language: AppLanguage,
    latestTelemetry: ParsedTelemetry?,
    diagnosisState: AiDiagnosisState,
    chatMessages: List<AiChatMessage>,
    isChatBusy: Boolean,
    onRunDiagnosis: () -> Unit,
    onSendQuestion: (String) -> Unit,
    onClearChat: () -> Unit,
    onSendSmsDraft: (String) -> Unit,
    onCopyText: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val isTe = language == AppLanguage.TELUGU
    val status = TransGuardTokens.status
    var question by remember { mutableStateOf("") }
    val listState = rememberLazyListState()

    val quickPrompts = remember(isTe) {
        if (isTe) {
            listOf(
                "85°C నూనె ఉష్ణోగ్రత సురక్షితమేనా?",
                "పేలుడు ప్రమాదాన్ని ఎలా నివారించాలి?",
                "ESP32 JSON డేటా ఎలా పంపాలి?",
                "MQ-2 గ్యాస్ సెన్సార్ వైరింగ్ సూచనలు",
            )
        } else {
            listOf(
                "Is 85°C oil temp safe?",
                "How to prevent transformer blast?",
                "Explain DGA / gas sensor spikes",
                "ESP32 Wi-Fi + GPS JSON guide",
            )
        }
    }

    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(listState.layoutInfo.totalItemsCount - 1)
        }
    }

    Column(modifier = modifier.fillMaxSize()) {
        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 12.dp, bottom = 6.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(
                            Brush.linearGradient(
                                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.secondary),
                            ),
                        ),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = null,
                        tint = Color.Black,
                        modifier = Modifier.size(20.dp),
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(
                        text = if (isTe) "AI భద్రతా విశ్లేషకుడు" else "AI Safety Analyst",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground,
                        maxLines = 1,
                    )
                    Text(
                        text = if (isTe) "Gemini ఆధారిత డయాగ్నస్టిక్స్" else "Powered by Gemini AI",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            if (chatMessages.isNotEmpty()) {
                IconButton(
                    onClick = onClearChat,
                    modifier = Modifier.testTag("ai_clear_chat_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.DeleteSweep,
                        contentDescription = if (isTe) "చాట్ క్లియర్ చేయి" else "Clear Chat",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }

        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 6.dp, bottom = 14.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
        ) {
            // Transformer Health Diagnosis Card
            item {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(
                            text = if (isTe) "స్మార్ట్ ట్రాన్స్‌ఫార్మర్ ఆరోగ్య విశ్లేషణ" else "Smart Transformer Diagnosis",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = if (latestTelemetry != null) {
                                if (isTe) {
                                    "నోడ్ ${latestTelemetry.nodeId} యొక్క తాజా సెన్సార్ డేటాపై AI నిపుణుల నివేదిక పొందండి."
                                } else {
                                    "Generate a structured risk report, root causes, safety steps, and SMS draft from node ${latestTelemetry.nodeId}."
                                }
                            } else {
                                if (isTe) {
                                    "విశ్లేషణ కోసం ముందుగా ESP32 డేటాను అందుకోండి లేదా ESP32 ట్యాబ్‌లో టెస్ట్ ప్యాకెట్ పంపండి."
                                } else {
                                    "Connect your ESP32 module (or send a diagnostic test packet in the ESP32 tab) to run a live AI health report."
                                }
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = onRunDiagnosis,
                            enabled = latestTelemetry != null && diagnosisState !is AiDiagnosisState.Loading,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("run_ai_diagnosis_button"),
                        ) {
                            if (diagnosisState is AiDiagnosisState.Loading) {
                                CircularProgressIndicator(
                                    strokeWidth = 2.dp,
                                    color = MaterialTheme.colorScheme.onPrimary,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (isTe) "విశ్లేషిస్తోంది..." else "Analyzing Telemetry...")
                            } else {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (isTe) "AI నివేదిక రూపొందించు" else "Analyze Transformer Health")
                            }
                        }

                        AnimatedVisibility(visible = diagnosisState is AiDiagnosisState.Error) {
                            val err = (diagnosisState as? AiDiagnosisState.Error)?.message.orEmpty()
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = status.criticalContainer,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 10.dp),
                            ) {
                                Row(
                                    verticalAlignment = Alignment.Top,
                                    modifier = Modifier.padding(10.dp),
                                ) {
                                    Icon(Icons.Rounded.ErrorOutline, null, tint = status.critical, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = err,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onErrorContainer,
                                    )
                                }
                            }
                        }

                        AnimatedVisibility(visible = diagnosisState is AiDiagnosisState.Success) {
                            val report = (diagnosisState as? AiDiagnosisState.Success)?.report
                            if (report != null) {
                                DiagnosisReportContent(
                                    report = report,
                                    isTe = isTe,
                                    onSendSmsDraft = onSendSmsDraft,
                                    onCopyText = onCopyText,
                                )
                            }
                        }
                    }
                }
            }

            // Quick Prompt Chips
            item {
                Column {
                    Text(
                        text = if (isTe) "త్వరిత ప్రశ్నలు" else "Quick Safety Questions",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                    ) {
                        quickPrompts.forEach { prompt ->
                            AssistChip(
                                onClick = { if (!isChatBusy) onSendQuestion(prompt) },
                                label = { Text(prompt, maxLines = 1, overflow = TextOverflow.Ellipsis) },
                            )
                        }
                    }
                }
            }

            // Chat History
            items(chatMessages, key = { it.id }) { msg ->
                ChatBubble(msg = msg)
            }
        }

        // Input Composer
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp),
            ) {
                OutlinedTextField(
                    value = question,
                    onValueChange = { question = it },
                    placeholder = {
                        Text(
                            if (isTe) "ట్రాన్స్‌ఫార్మర్ లేదా ESP32 గురించి అడగండి..." else "Ask about transformer safety or ESP32...",
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    maxLines = 3,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("ai_chat_input"),
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    onClick = {
                        val q = question.trim()
                        if (q.isNotEmpty() && !isChatBusy) {
                            onSendQuestion(q)
                            question = ""
                        }
                    },
                    enabled = question.isNotBlank() && !isChatBusy,
                    shape = CircleShape,
                    color = if (question.isNotBlank() && !isChatBusy) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surfaceContainerHigh
                    },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("ai_chat_send_button"),
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (isChatBusy) {
                            CircularProgressIndicator(
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp),
                            )
                        } else {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = if (isTe) "పంపండి" else "Send",
                                tint = if (question.isNotBlank()) {
                                    MaterialTheme.colorScheme.onPrimary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(20.dp),
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun DiagnosisReportContent(
    report: AiDiagnosisReport,
    isTe: Boolean,
    onSendSmsDraft: (String) -> Unit,
    onCopyText: (String) -> Unit,
) {
    val status = TransGuardTokens.status
    Column(
        verticalArrangement = Arrangement.spacedBy(10.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 12.dp),
    ) {
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = MaterialTheme.colorScheme.surfaceContainerLow,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = if (isTe) "సారాంశం" else "Assessment Summary",
                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.primary,
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = report.riskSummary,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }

        if (report.probableCauses.isNotEmpty()) {
            ReportBulletBlock(
                icon = Icons.Rounded.ReportProblem,
                tint = status.warning,
                title = if (isTe) "సంభావ్య కారణాలు" else "Probable Causes",
                items = report.probableCauses,
            )
        }
        if (report.immediateActions.isNotEmpty()) {
            ReportBulletBlock(
                icon = Icons.Rounded.HealthAndSafety,
                tint = status.critical,
                title = if (isTe) "తక్షణ భద్రతా చర్యలు" else "Immediate Safety Actions",
                items = report.immediateActions,
            )
        }
        if (report.maintenanceSteps.isNotEmpty()) {
            ReportBulletBlock(
                icon = Icons.Rounded.Build,
                tint = MaterialTheme.colorScheme.secondary,
                title = if (isTe) "నిర్వహణ సూచనలు" else "Maintenance Checklist",
                items = report.maintenanceSteps,
            )
        }

        if (report.smsDraft.isNotBlank()) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Button(
                    onClick = { onSendSmsDraft(report.smsDraft) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("send_ai_sms_draft_button"),
                ) {
                    Icon(Icons.Rounded.Sms, null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(if (isTe) "AI SMS పంపు" else "Send SMS Draft", maxLines = 1)
                }
                OutlinedButton(
                    onClick = { onCopyText(report.smsDraft) },
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .height(48.dp)
                        .testTag("copy_ai_sms_draft_button"),
                ) {
                    Icon(Icons.Rounded.ContentCopy, if (isTe) "కాపీ" else "Copy", modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun ReportBulletBlock(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    title: String,
    items: List<String>,
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = tint.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = tint, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.labelLarge,
                    color = tint,
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            items.forEach { item ->
                Text(
                    text = "• $item",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(vertical = 1.dp),
                )
            }
        }
    }
}

@Composable
private fun ChatBubble(msg: AiChatMessage) {
    val status = TransGuardTokens.status
    val align = if (msg.isUser) Alignment.CenterEnd else Alignment.CenterStart
    val bg = when {
        msg.isError -> status.criticalContainer
        msg.isUser -> MaterialTheme.colorScheme.primaryContainer
        else -> MaterialTheme.colorScheme.surface
    }
    val border = when {
        msg.isError -> BorderStroke(1.dp, status.critical.copy(alpha = 0.5f))
        msg.isUser -> BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.4f))
        else -> BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    }

    Box(
        contentAlignment = align,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Surface(
            shape = RoundedCornerShape(
                topStart = 16.dp,
                topEnd = 16.dp,
                bottomStart = if (msg.isUser) 16.dp else 4.dp,
                bottomEnd = if (msg.isUser) 4.dp else 16.dp,
            ),
            color = bg,
            border = border,
            modifier = Modifier.fillMaxWidth(0.90f),
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = msg.text.ifEmpty { if (msg.isStreaming) "•••" else "" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (msg.isError) MaterialTheme.colorScheme.onErrorContainer else MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}
