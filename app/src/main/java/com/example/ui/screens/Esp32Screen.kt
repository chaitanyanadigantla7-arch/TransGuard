package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.SettingsSuggest
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AlertThresholds
import com.example.data.AppLanguage
import com.example.data.Esp32LinkStats
import com.example.data.Esp32PayloadParser
import com.example.data.Esp32Settings
import com.example.data.LinkProtocol
import com.example.data.RiskLevel
import com.example.ui.components.StatusPulsePill
import com.example.ui.components.connectionColor
import com.example.ui.i18n.appStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.ThemeMode
import com.example.ui.theme.TransGuardTokens
import kotlin.math.roundToInt

@Composable
fun Esp32Screen(
    settings: Esp32Settings,
    linkStats: Esp32LinkStats,
    isMonitoring: Boolean,
    language: AppLanguage,
    themeMode: ThemeMode,
    onSelectLanguage: (AppLanguage) -> Unit,
    onSelectTheme: (ThemeMode) -> Unit,
    onSaveSettings: (Esp32Settings) -> Unit,
    onToggleMonitoring: () -> Unit,
    onPingOnce: () -> Unit,
    onInjectPreset: (RiskLevel) -> Unit,
    onInjectCustomPayload: (String) -> Unit,
    onCopySampleJson: (String) -> Unit,
    onOpenPrivacyAbout: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val status = TransGuardTokens.status
    val connColor = connectionColor(linkStats.status)

    var nodeId by remember(settings.nodeId) { mutableStateOf(settings.nodeId) }
    var httpUrl by remember(settings.httpUrl) { mutableStateOf(settings.httpUrl) }
    var udpPort by remember(settings.udpPort) { mutableStateOf(settings.udpPort.toString()) }
    var pollSec by remember(settings.pollIntervalSec) { mutableFloatStateOf(settings.pollIntervalSec.toFloat()) }
    var protocol by remember(settings.protocol) { mutableStateOf(settings.protocol) }
    var notifEnabled by remember(settings.notificationsEnabled) { mutableStateOf(settings.notificationsEnabled) }

    var oilWarn by remember(settings.thresholds.oilTempWarn) { mutableFloatStateOf(settings.thresholds.oilTempWarn) }
    var oilCrit by remember(settings.thresholds.oilTempCrit) { mutableFloatStateOf(settings.thresholds.oilTempCrit) }
    var gasWarn by remember(settings.thresholds.gasWarnPpm) { mutableFloatStateOf(settings.thresholds.gasWarnPpm) }
    var gasCrit by remember(settings.thresholds.gasCritPpm) { mutableFloatStateOf(settings.thresholds.gasCritPpm) }
    var currentWarn by remember(settings.thresholds.currentWarnA) { mutableFloatStateOf(settings.thresholds.currentWarnA) }

    var showThresholds by remember { mutableStateOf(false) }
    var showPayloadGuide by remember { mutableStateOf(false) }
    var showDiagnosticTester by remember { mutableStateOf(false) }
    var customPayload by remember { mutableStateOf("") }

    LaunchedEffect(settings.protocol) { protocol = settings.protocol }

    val previewBanner = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_esp32_link_banner_1798471493896)
    } else {
        null
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        item {
            Text(
                text = s.esp32Title,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
            )
        }

        // Hero Banner
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .aspectRatio(16f / 7.5f),
                ) {
                    AsyncImage(
                        model = R.drawable.img_esp32_link_banner_1798471493896,
                        contentDescription = "ESP32 Wi-Fi GPS Telemetry Module",
                        placeholder = previewBanner,
                        error = previewBanner,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize(),
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xD90B0F14), Color(0x440B0F14)),
                                ),
                            ),
                    )
                    Column(
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier
                            .align(Alignment.CenterStart)
                            .padding(16.dp),
                    ) {
                        StatusPulsePill(
                            text = s.connectionLabel(linkStats.status),
                            color = connColor,
                            pulse = isMonitoring,
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = settings.nodeId,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                        )
                        Text(
                            text = s.protocolLabel(protocol),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFFD1D5DB),
                        )
                    }
                }
            }
        }

        // Language Selector (English & తెలుగు)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.Translate,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(20.dp),
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = s.languageSectionTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        LanguageOptionCard(
                            title = "English",
                            subtitle = s.languageEnglishDesc,
                            selected = language == AppLanguage.ENGLISH,
                            onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("select_language_en"),
                        )
                        LanguageOptionCard(
                            title = "తెలుగు",
                            subtitle = s.languageTeluguDesc,
                            selected = language == AppLanguage.TELUGU,
                            onClick = { onSelectLanguage(AppLanguage.TELUGU) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("select_language_te"),
                        )
                    }
                }
            }
        }

        // Theme Mode Selector
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = s.themeSectionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        FilterChip(
                            selected = themeMode == ThemeMode.DARK,
                            onClick = { onSelectTheme(ThemeMode.DARK) },
                            leadingIcon = { Icon(Icons.Rounded.DarkMode, null, modifier = Modifier.size(16.dp)) },
                            label = { Text(s.themeDark) },
                            modifier = Modifier.testTag("theme_dark_chip"),
                        )
                        FilterChip(
                            selected = themeMode == ThemeMode.LIGHT,
                            onClick = { onSelectTheme(ThemeMode.LIGHT) },
                            leadingIcon = { Icon(Icons.Rounded.LightMode, null, modifier = Modifier.size(16.dp)) },
                            label = { Text(s.themeLight) },
                            modifier = Modifier.testTag("theme_light_chip"),
                        )
                        FilterChip(
                            selected = themeMode == ThemeMode.SYSTEM,
                            onClick = { onSelectTheme(ThemeMode.SYSTEM) },
                            leadingIcon = { Icon(Icons.Rounded.SettingsSuggest, null, modifier = Modifier.size(16.dp)) },
                            label = { Text(s.themeSystem) },
                            modifier = Modifier.testTag("theme_system_chip"),
                        )
                    }
                }
            }
        }

        // ESP32 Connection Config Card
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = s.connectionSectionTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        LinkProtocol.entries.forEach { p ->
                            FilterChip(
                                selected = protocol == p,
                                onClick = { protocol = p },
                                label = {
                                    Text(
                                        s.protocolLabel(p),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                },
                                modifier = Modifier.testTag("protocol_${p.name}"),
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedTextField(
                        value = nodeId,
                        onValueChange = { nodeId = it },
                        label = { Text(s.nodeIdLabel) },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("esp32_node_id_input"),
                    )

                    if (protocol == LinkProtocol.HTTP_POLL || protocol == LinkProtocol.DUAL) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = httpUrl,
                            onValueChange = { httpUrl = it },
                            label = { Text(s.httpUrlLabel) },
                            placeholder = { Text("http://192.168.4.1/data") },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("esp32_url_input"),
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Row(
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(s.pollIntervalLabel, style = MaterialTheme.typography.bodySmall)
                            Text(
                                "${pollSec.roundToInt()}${s.secondsShort}",
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.primary,
                            )
                        }
                        Slider(
                            value = pollSec,
                            onValueChange = { pollSec = it },
                            valueRange = 1f..30f,
                            steps = 28,
                        )
                    }

                    if (protocol == LinkProtocol.UDP_LISTEN || protocol == LinkProtocol.DUAL) {
                        Spacer(modifier = Modifier.height(10.dp))
                        OutlinedTextField(
                            value = udpPort,
                            onValueChange = { udpPort = it.filter { ch -> ch.isDigit() } },
                            label = { Text(s.udpPortLabel) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("esp32_udp_port_input"),
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Text(
                            text = s.notificationsToggle,
                            style = MaterialTheme.typography.bodyMedium,
                            modifier = Modifier.weight(1f),
                        )
                        Switch(
                            checked = notifEnabled,
                            onCheckedChange = { notifEnabled = it },
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        OutlinedButton(
                            onClick = {
                                onSaveSettings(
                                    settings.copy(
                                        nodeId = nodeId.ifBlank { "TX-01" },
                                        httpUrl = httpUrl.trim(),
                                        udpPort = udpPort.toIntOrNull()?.coerceIn(1024, 65535) ?: 8888,
                                        pollIntervalSec = pollSec.roundToInt(),
                                        protocol = protocol,
                                        notificationsEnabled = notifEnabled,
                                        thresholds = AlertThresholds(
                                            oilTempWarn = oilWarn,
                                            oilTempCrit = maxOf(oilCrit, oilWarn + 5f),
                                            windingTempWarn = settings.thresholds.windingTempWarn,
                                            windingTempCrit = settings.thresholds.windingTempCrit,
                                            gasWarnPpm = gasWarn,
                                            gasCritPpm = maxOf(gasCrit, gasWarn + 50f),
                                            currentWarnA = currentWarn,
                                            currentCritA = maxOf(settings.thresholds.currentCritA, currentWarn + 10f),
                                            oilLevelWarnPct = settings.thresholds.oilLevelWarnPct,
                                            oilLevelCritPct = settings.thresholds.oilLevelCritPct,
                                            vibrationWarnG = settings.thresholds.vibrationWarnG,
                                            vibrationCritG = settings.thresholds.vibrationCritG,
                                        ),
                                    ),
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("save_esp32_settings_button"),
                        ) {
                            Text(s.saveSettings, maxLines = 1)
                        }
                        Button(
                            onClick = onToggleMonitoring,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isMonitoring) status.critical else MaterialTheme.colorScheme.primary,
                                contentColor = if (isMonitoring) Color.White else MaterialTheme.colorScheme.onPrimary,
                            ),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("esp32_start_stop_button"),
                        ) {
                            Icon(
                                imageVector = if (isMonitoring) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isMonitoring) s.stopMonitoring else s.startMonitoring, maxLines = 1)
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onPingOnce,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("esp32_ping_once_button"),
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(s.pingNow)
                    }
                }
            }
        }

        // Link Diagnostics Card
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = s.linkStatsTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                    )
                    Spacer(modifier = Modifier.height(10.dp))
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        DiagStat(s.packetsRxLabel, "${linkStats.packetsReceived}", Modifier.weight(1f))
                        DiagStat(s.failedAttemptsLabel, "${linkStats.failedAttempts}", Modifier.weight(1f))
                        DiagStat(
                            s.lastLatencyLabel,
                            linkStats.lastLatencyMs?.let { "${it}ms" } ?: "—",
                            Modifier.weight(1f),
                        )
                    }
                    if (!linkStats.lastRawPayload.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(10.dp))
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth(),
                        ) {
                            Text(
                                text = linkStats.lastRawPayload,
                                fontFamily = JetBrainsMonoFamily,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 6,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(10.dp),
                            )
                        }
                    }
                }
            }
        }

        // Expandable Thresholds
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showThresholds = !showThresholds },
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Tune, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(s.thresholdsTitle, style = MaterialTheme.typography.titleMedium)
                        }
                        Icon(if (showThresholds) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null)
                    }
                    AnimatedVisibility(visible = showThresholds) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            ThresholdSliderRow("${s.paramOilTemp} (Warn)", "${oilWarn.roundToInt()}°C", oilWarn, 50f..100f) { oilWarn = it }
                            ThresholdSliderRow("${s.paramOilTemp} (Crit)", "${oilCrit.roundToInt()}°C", oilCrit, 70f..125f) { oilCrit = it }
                            ThresholdSliderRow("${s.paramGasLevel} (Warn)", "${gasWarn.roundToInt()} ppm", gasWarn, 100f..600f) { gasWarn = it }
                            ThresholdSliderRow("${s.paramGasLevel} (Crit)", "${gasCrit.roundToInt()} ppm", gasCrit, 300f..1000f) { gasCrit = it }
                            ThresholdSliderRow("${s.paramLoadCurrent} (Warn)", "${currentWarn.roundToInt()} A", currentWarn, 30f..150f) { currentWarn = it }
                        }
                    }
                }
            }
        }

        // Expandable JSON Payload Guide
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showPayloadGuide = !showPayloadGuide },
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Code, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(s.payloadGuideTitle, style = MaterialTheme.typography.titleMedium)
                        }
                        Icon(if (showPayloadGuide) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore, null)
                    }
                    AnimatedVisibility(visible = showPayloadGuide) {
                        Column(modifier = Modifier.padding(top = 12.dp)) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                Text(
                                    text = Esp32PayloadParser.SAMPLE_JSON_TEMPLATE,
                                    fontFamily = JetBrainsMonoFamily,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(12.dp),
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            OutlinedButton(
                                onClick = { onCopySampleJson(Esp32PayloadParser.SAMPLE_JSON_TEMPLATE) },
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("copy_sample_json_button"),
                            ) {
                                Icon(Icons.Rounded.ContentCopy, null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(s.copyJson)
                            }
                        }
                    }
                }
            }
        }

        // Explicitly Labeled Diagnostic Packet Tester (collapsible for clean public release UX)
        item {
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { showDiagnosticTester = !showDiagnosticTester },
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Rounded.Science,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(20.dp),
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = s.testPacketTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                        Icon(
                            imageVector = if (showDiagnosticTester) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = null,
                        )
                    }
                    AnimatedVisibility(visible = showDiagnosticTester) {
                        Column(modifier = Modifier.padding(top = 8.dp)) {
                            Text(
                                text = s.testPacketSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth(),
                            ) {
                                OutlinedButton(
                                    onClick = { onInjectPreset(RiskLevel.NORMAL) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("inject_normal_test_button"),
                                ) {
                                    Text(s.injectNormal, color = status.normal, maxLines = 1)
                                }
                                OutlinedButton(
                                    onClick = { onInjectPreset(RiskLevel.WARNING) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("inject_warning_test_button"),
                                ) {
                                    Text(s.injectWarning, color = status.warning, maxLines = 1)
                                }
                                Button(
                                    onClick = { onInjectPreset(RiskLevel.CRITICAL) },
                                    colors = ButtonDefaults.buttonColors(containerColor = status.critical, contentColor = Color.White),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(48.dp)
                                        .testTag("inject_critical_test_button"),
                                ) {
                                    Text(s.injectCritical, maxLines = 1)
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = customPayload,
                                onValueChange = { customPayload = it },
                                label = { Text(s.customJsonLabel) },
                                minLines = 3,
                                maxLines = 5,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("custom_payload_input"),
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Button(
                                onClick = {
                                    if (customPayload.isNotBlank()) {
                                        onInjectCustomPayload(customPayload)
                                    }
                                },
                                enabled = customPayload.isNotBlank(),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("process_custom_payload_button"),
                            ) {
                                Text(s.sendCustomJson)
                            }
                        }
                    }
                }
            }
        }

        // About, Privacy & Safety Card for Public Use
        item {
            OutlinedButton(
                onClick = onOpenPrivacyAbout,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
                    .testTag("privacy_about_button"),
            ) {
                Text(
                    if (language == AppLanguage.TELUGU) {
                        "TransGuard గురించి • గోప్యత & భద్రతా విధానం"
                    } else {
                        "About TransGuard • Privacy & Safety Policy"
                    },
                )
            }
        }
    }
}

@Composable
private fun LanguageOptionCard(
    title: String,
    subtitle: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLow,
        border = BorderStroke(
            width = if (selected) 2.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline,
        ),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.85f) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun DiagStat(label: String, value: String, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = MaterialTheme.colorScheme.surfaceContainerLow,
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Text(
                text = value,
                fontFamily = JetBrainsMonoFamily,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun ThresholdSliderRow(
    label: String,
    valueText: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    onChange: (Float) -> Unit,
) {
    Column(modifier = Modifier.padding(vertical = 2.dp)) {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = Modifier.fillMaxWidth(),
        ) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(
                valueText,
                fontFamily = JetBrainsMonoFamily,
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.primary,
            )
        }
        Slider(value = value.coerceIn(range.start, range.endInclusive), onValueChange = onChange, valueRange = range)
    }
}
