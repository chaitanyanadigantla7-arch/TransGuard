package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.GppGood
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.ui.theme.TransGuardTokens

@Composable
fun SafetyOnboardingDialog(
    language: AppLanguage,
    onAccept: () -> Unit,
) {
    val isTe = language == AppLanguage.TELUGU
    val status = TransGuardTokens.status

    AlertDialog(
        onDismissRequest = {},
        icon = {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(status.warningContainer),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Security,
                    contentDescription = null,
                    tint = status.warning,
                    modifier = Modifier.size(26.dp),
                )
            }
        },
        title = {
            Text(
                text = if (isTe) "భద్రతా & గోప్యతా సూచన" else "Safety & Privacy Notice",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                NoticeItem(
                    icon = Icons.Rounded.WarningAmber,
                    title = if (isTe) "సహాయక పర్యవేక్షణ సాధనం" else "Assistive Safety Tool",
                    body = if (isTe) {
                        "TransGuard ధృవీకరించబడిన విద్యుత్ రక్షణ రిలేలకు లేదా అత్యవసర సేవలకు ప్రత్యామ్నాయం కాదు. హై-వోల్టేజ్ ప్రమాదాల సమయంలో ఎల్లప్పుడూ సురక్షిత దూరంలో ఉండి అధికారిక ఇంజనీర్లకు సమాచారం ఇవ్వండి."
                    } else {
                        "TransGuard assists with ESP32 transformer monitoring and SMS alerts, but does not replace certified utility protection relays or official emergency services."
                    },
                )
                NoticeItem(
                    icon = Icons.Rounded.GppGood,
                    title = if (isTe) "లోకల్ డేటా & SMS అనుమతి" else "Local Telemetry & SMS",
                    body = if (isTe) {
                        "సెన్సార్ రీడింగ్‌లు, GPS మరియు కాంటాక్ట్‌లు మీ ఫోన్‌లోనే సురక్షితంగా నిల్వ చేయబడతాయి. SEND_SMS అనుమతి కేవలం మీరు జోడించిన కాంటాక్ట్‌లకు హెచ్చరిక పంపడానికి మాత్రమే ఉపయోగించబడుతుంది."
                    } else {
                        "Sensor logs, GPS coordinates, and contacts remain stored locally on your device. SMS permission is used solely to alert your chosen contacts."
                    },
                )
                NoticeItem(
                    icon = Icons.Rounded.Info,
                    title = if (isTe) "AI విశ్లేషణ" else "Optional AI Diagnostics",
                    body = if (isTe) {
                        "మీరు AI డయాగ్నస్టిక్స్ లేదా అసిస్టెంట్ ఉపయోగించినప్పుడు మాత్రమే టెలిమెట్రీ వివరాలు Gemini AI విశ్లేషణ కోసం సురక్షితంగా పంపబడతాయి."
                    } else {
                        "Only when you explicitly request an AI diagnosis or send a question are relevant readings sent securely to Gemini AI for analysis."
                    },
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onAccept,
                shape = RoundedCornerShape(10.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("accept_safety_notice_button"),
            ) {
                Text(if (isTe) "అర్థమైంది, ప్రారంభించండి" else "I Understand & Continue")
            }
        },
    )
}

@Composable
fun PrivacyAndAboutDialog(
    language: AppLanguage,
    versionName: String,
    onDismiss: () -> Unit,
) {
    val isTe = language == AppLanguage.TELUGU
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isTe) "TransGuard గురించి & గోప్యతా విధానం" else "About TransGuard & Privacy",
                style = MaterialTheme.typography.titleLarge,
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.verticalScroll(rememberScrollState()),
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column(modifier = Modifier.padding(12.dp)) {
                        Text(
                            text = "TransGuard v$versionName",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.primary,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = if (isTe) {
                                "మల్టీ-పారామీటర్ డిస్ట్రిబ్యూషన్ ట్రాన్స్‌ఫార్మర్ ఉష్ణోగ్రత & పేలుడు అంచనా వ్యవస్థ"
                            } else {
                                "Multi-Parameter Distribution Transformer Heat & Blast Prediction System with ESP32 Wi-Fi, GPS & Automated SMS Alerts."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                Text(
                    text = if (isTe) {
                        "• డేటా గోప్యత: మీ కాంటాక్ట్‌లు, హెచ్చరిక లాగ్‌లు మరియు సెట్టింగ్‌లు మీ పరికరంలోని Room & DataStore లో మాత్రమే నిల్వ అవుతాయి.\n" +
                            "• SMS & GPS: అలర్ట్ సందేశాలు మీ ఎంపిక చేసిన కాంటాక్ట్‌లకు మాత్రమే వెళతాయి. ప్రకటనలు లేదా ట్రాకింగ్ లేదు.\n" +
                            "• AI విశ్లేషణ: Gemini AI సూచనలు కేవలం సమాచార సహాయం కోసం మాత్రమే — హై-వోల్టేజ్ పని ఎల్లప్పుడూ ధృవీకరించబడిన ఇంజనీర్ల పర్యవేక్షణలోనే చేయాలి."
                    } else {
                        "• Data Privacy: Emergency contacts, alert logs, and ESP32 settings are stored locally on your device. No ads or background location tracking.\n" +
                            "• Permissions: SEND_SMS is optional (falls back to your SMS app composer). INTERNET is used for local ESP32 Wi-Fi links and on-demand Gemini AI diagnostics.\n" +
                            "• Electrical Safety: AI insights and blast risk scores are advisory only. Always follow utility lockout/tagout protocols and emergency procedures."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isTe) "మూసివేయి" else "Close")
            }
        },
    )
}

@Composable
private fun NoticeItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    body: String,
) {
    Row(
        verticalAlignment = Alignment.Top,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier
                .padding(top = 2.dp)
                .size(18.dp),
        )
        Spacer(modifier = Modifier.width(10.dp))
        Column {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = body,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
