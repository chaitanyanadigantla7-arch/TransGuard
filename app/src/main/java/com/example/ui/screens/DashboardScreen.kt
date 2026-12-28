package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Contacts
import androidx.compose.material.icons.rounded.DeviceThermostat
import androidx.compose.material.icons.rounded.ElectricalServices
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.OilBarrel
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.data.Esp32Settings
import com.example.data.RiskLevel
import com.example.data.TelemetryReadingEntity
import com.example.ui.DashboardSnapshot
import com.example.ui.components.BlastRiskGaugeCard
import com.example.ui.components.GpsLocationCard
import com.example.ui.components.LanguageTogglePill
import com.example.ui.components.StatusPulsePill
import com.example.ui.components.TelemetryMetricCard
import com.example.ui.components.connectionColor
import com.example.ui.components.riskColor
import com.example.ui.i18n.appStrings
import com.example.ui.theme.TransGuardTokens
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun DashboardScreen(
    snapshot: DashboardSnapshot,
    settings: Esp32Settings,
    language: AppLanguage,
    recentReadings: List<TelemetryReadingEntity>,
    contactsCount: Int,
    alertsCount: Int,
    onToggleLanguage: () -> Unit,
    onToggleMonitoring: () -> Unit,
    onPingOnce: () -> Unit,
    onBroadcastSms: () -> Unit,
    onOpenMaps: (Double, Double, String) -> Unit,
    onCopyCoords: (String) -> Unit,
    onNavigateToEsp32: () -> Unit,
    onNavigateToContacts: () -> Unit,
    onNavigateToAlerts: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val status = TransGuardTokens.status
    val telemetry = snapshot.latestTelemetry
    val assessment = snapshot.latestAssessment
    val level = assessment?.level ?: RiskLevel.STANDBY
    val connColor = connectionColor(snapshot.linkStats.status)

    val chronological = remember(recentReadings) { recentReadings.reversed() }
    val oilHist = remember(chronological) { chronological.mapNotNull { it.oilTemp }.takeLast(14) }
    val windHist = remember(chronological) { chronological.mapNotNull { it.windingTemp }.takeLast(14) }
    val gasHist = remember(chronological) { chronological.mapNotNull { it.gasPpm }.takeLast(14) }
    val curHist = remember(chronological) { chronological.mapNotNull { it.loadCurrent }.takeLast(14) }
    val lvlHist = remember(chronological) { chronological.mapNotNull { it.oilLevelPct }.takeLast(14) }
    val vibHist = remember(chronological) { chronological.mapNotNull { it.vibrationG }.takeLast(14) }
    val humHist = remember(chronological) { chronological.mapNotNull { it.humidityPct }.takeLast(14) }
    val voltHist = remember(chronological) { chronological.mapNotNull { it.voltageV }.takeLast(14) }

    val previewShield = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_transguard_shield_1798471710256)
    } else {
        null
    }
    val previewHero = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_transformer_hero_1798471495453)
    } else {
        null
    }

    val thresholds = settings.thresholds

    val mutedColor = MaterialTheme.colorScheme.onSurfaceVariant

    fun colorForHigh(v: Float?, warn: Float, crit: Float): Color = when {
        v == null -> mutedColor
        v >= crit -> status.critical
        v >= warn -> status.warning
        else -> status.normal
    }

    fun colorForLow(v: Float?, warn: Float, crit: Float): Color = when {
        v == null -> mutedColor
        v <= crit -> status.critical
        v <= warn -> status.warning
        else -> status.normal
    }

    LazyColumn(
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = 24.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = modifier.fillMaxSize(),
    ) {
        // Brand Header with User Logo + Language Toggle
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.size(44.dp),
                    ) {
                        AsyncImage(
                            model = R.drawable.img_transguard_shield_1798471710256,
                            contentDescription = "TransGuard Logo",
                            placeholder = previewShield,
                            error = previewShield,
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(3.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = s.appName,
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.onBackground,
                            maxLines = 1,
                        )
                        Text(
                            text = "${settings.nodeId} • ${s.appSubtitle}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                LanguageTogglePill(language = language, onToggle = onToggleLanguage)
            }
        }

        // Link Control Strip
        item {
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        StatusPulsePill(
                            text = s.connectionLabel(snapshot.linkStats.status),
                            color = connColor,
                            pulse = snapshot.isMonitoring,
                            onClick = onNavigateToEsp32,
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        val timeText = snapshot.linkStats.lastPacketTimeMs?.let {
                            SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(it))
                        } ?: "—"
                        Text(
                            text = "${snapshot.linkStats.lastSource} • $timeText",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = onPingOnce,
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("ping_esp32_button"),
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Refresh,
                                contentDescription = s.pingNow,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Button(
                            onClick = onToggleMonitoring,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (snapshot.isMonitoring) status.critical else MaterialTheme.colorScheme.primary,
                                contentColor = if (snapshot.isMonitoring) Color.White else MaterialTheme.colorScheme.onPrimary,
                            ),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 0.dp),
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .height(48.dp)
                                .testTag("toggle_monitoring_button"),
                        ) {
                            Icon(
                                imageVector = if (snapshot.isMonitoring) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp),
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (snapshot.isMonitoring) s.stopMonitoring else s.connectEsp32,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
        }

        // Quick KPI Row (SMS Contacts, Alerts Logged, Packets Rx)
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                QuickStatChip(
                    icon = Icons.Rounded.Contacts,
                    label = s.activeContactsLabel,
                    value = contactsCount.toString(),
                    accent = MaterialTheme.colorScheme.primary,
                    onClick = onNavigateToContacts,
                    modifier = Modifier.weight(1f),
                )
                QuickStatChip(
                    icon = Icons.Rounded.NotificationsActive,
                    label = s.alertsLoggedLabel,
                    value = alertsCount.toString(),
                    accent = status.warning,
                    onClick = onNavigateToAlerts,
                    modifier = Modifier.weight(1f),
                )
                QuickStatChip(
                    icon = Icons.Rounded.Memory,
                    label = s.packetsRxLabel,
                    value = snapshot.linkStats.packetsReceived.toString(),
                    accent = MaterialTheme.colorScheme.secondary,
                    onClick = onNavigateToEsp32,
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Blast Risk Hero Gauge
        item {
            BlastRiskGaugeCard(
                score = assessment?.score ?: 0,
                level = level,
                rateOfRisePerMin = assessment?.rateOfRisePerMin,
                factors = assessment?.factors.orEmpty(),
                isTestPacket = telemetry?.isTestPacket == true,
                onBroadcastClick = onBroadcastSms,
                hasTelemetry = telemetry != null,
            )
        }

        // Empty / Waiting Banner when no ESP32 packet has arrived yet
        if (telemetry == null) {
            item {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(16f / 9f),
                        ) {
                            AsyncImage(
                                model = R.drawable.img_transformer_hero_1798471495453,
                                contentDescription = "Distribution Transformer Station",
                                placeholder = previewHero,
                                error = previewHero,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize(),
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(
                                                Color.Transparent,
                                                Color(0xE00B0F14),
                                            ),
                                        ),
                                    ),
                            )
                            Column(
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(16.dp),
                            ) {
                                Text(
                                    text = s.awaitingTitle,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White,
                                )
                            }
                        }
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = s.awaitingSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Button(
                                onClick = onNavigateToEsp32,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(48.dp)
                                    .testTag("configure_esp32_cta"),
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Wifi,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp),
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(s.configureLink)
                            }
                        }
                    }
                }
            }
        }

        // Latest ESP32 Message Banner
        if (!telemetry?.espMessage.isNullOrBlank()) {
            item {
                val accent = riskColor(level)
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = accent.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(14.dp),
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(accent.copy(alpha = 0.18f)),
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = null,
                                tint = accent,
                                modifier = Modifier.size(18.dp),
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = s.latestEspMessage,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = accent,
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = telemetry?.espMessage.orEmpty(),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                            )
                        }
                    }
                }
            }
        }

        // GPS Location & Maps Card
        item {
            GpsLocationCard(
                latitude = telemetry?.latitude,
                longitude = telemetry?.longitude,
                altitudeM = telemetry?.altitudeM,
                satellites = telemetry?.satellites,
                nodeId = telemetry?.nodeId ?: settings.nodeId,
                onOpenMaps = { lat, lng -> onOpenMaps(lat, lng, telemetry?.nodeId ?: settings.nodeId) },
                onCopyCoords = onCopyCoords,
            )
        }

        // Multi-Parameter Sensor Grid Header
        item {
            Text(
                text = s.liveParametersTitle,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onBackground,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        // Row 1: Oil Temp & Winding Temp
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TelemetryMetricCard(
                    title = s.paramOilTemp,
                    valueText = telemetry?.oilTemp?.let { String.format(Locale.US, "%.1f", it) } ?: "—",
                    unit = "°C",
                    icon = Icons.Rounded.DeviceThermostat,
                    progress = (telemetry?.oilTemp ?: 0f) / 120f,
                    statusColor = colorForHigh(telemetry?.oilTemp, thresholds.oilTempWarn, thresholds.oilTempCrit),
                    history = oilHist,
                    thresholdText = "W ${thresholds.oilTempWarn.toInt()}° / C ${thresholds.oilTempCrit.toInt()}°",
                    modifier = Modifier.weight(1f),
                )
                TelemetryMetricCard(
                    title = s.paramWindingTemp,
                    valueText = telemetry?.windingTemp?.let { String.format(Locale.US, "%.1f", it) } ?: "—",
                    unit = "°C",
                    icon = Icons.Rounded.Bolt,
                    progress = (telemetry?.windingTemp ?: 0f) / 140f,
                    statusColor = colorForHigh(telemetry?.windingTemp, thresholds.windingTempWarn, thresholds.windingTempCrit),
                    history = windHist,
                    thresholdText = "W ${thresholds.windingTempWarn.toInt()}° / C ${thresholds.windingTempCrit.toInt()}°",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Row 2: Gas/Smoke & Load Current
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TelemetryMetricCard(
                    title = s.paramGasLevel,
                    valueText = telemetry?.gasPpm?.let { "${it.toInt()}" } ?: "—",
                    unit = "ppm",
                    icon = Icons.Rounded.Air,
                    progress = (telemetry?.gasPpm ?: 0f) / 900f,
                    statusColor = colorForHigh(telemetry?.gasPpm, thresholds.gasWarnPpm, thresholds.gasCritPpm),
                    history = gasHist,
                    thresholdText = "W ${thresholds.gasWarnPpm.toInt()} / C ${thresholds.gasCritPpm.toInt()}",
                    modifier = Modifier.weight(1f),
                )
                TelemetryMetricCard(
                    title = s.paramLoadCurrent,
                    valueText = telemetry?.loadCurrent?.let { String.format(Locale.US, "%.1f", it) } ?: "—",
                    unit = "A",
                    icon = Icons.Rounded.ElectricalServices,
                    progress = (telemetry?.loadCurrent ?: 0f) / 130f,
                    statusColor = colorForHigh(telemetry?.loadCurrent, thresholds.currentWarnA, thresholds.currentCritA),
                    history = curHist,
                    thresholdText = "W ${thresholds.currentWarnA.toInt()}A / C ${thresholds.currentCritA.toInt()}A",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Row 3: Oil Level & Vibration
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TelemetryMetricCard(
                    title = s.paramOilLevel,
                    valueText = telemetry?.oilLevelPct?.let { "${it.toInt()}" } ?: "—",
                    unit = "%",
                    icon = Icons.Rounded.OilBarrel,
                    progress = (telemetry?.oilLevelPct ?: 0f) / 100f,
                    statusColor = colorForLow(telemetry?.oilLevelPct, thresholds.oilLevelWarnPct, thresholds.oilLevelCritPct),
                    history = lvlHist,
                    thresholdText = "Low <${thresholds.oilLevelWarnPct.toInt()}% / <${thresholds.oilLevelCritPct.toInt()}%",
                    modifier = Modifier.weight(1f),
                )
                TelemetryMetricCard(
                    title = s.paramVibration,
                    valueText = telemetry?.vibrationG?.let { String.format(Locale.US, "%.2f", it) } ?: "—",
                    unit = "g",
                    icon = Icons.Rounded.Vibration,
                    progress = (telemetry?.vibrationG ?: 0f) / 6f,
                    statusColor = colorForHigh(telemetry?.vibrationG, thresholds.vibrationWarnG, thresholds.vibrationCritG),
                    history = vibHist,
                    thresholdText = "W ${thresholds.vibrationWarnG}g / C ${thresholds.vibrationCritG}g",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Row 4: Humidity & Line Voltage
        item {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxWidth(),
            ) {
                TelemetryMetricCard(
                    title = s.paramHumidity,
                    valueText = telemetry?.humidityPct?.let { "${it.toInt()}" } ?: "—",
                    unit = "%",
                    icon = Icons.Rounded.WaterDrop,
                    progress = (telemetry?.humidityPct ?: 0f) / 100f,
                    statusColor = MaterialTheme.colorScheme.secondary,
                    history = humHist,
                    thresholdText = "RH Sensor",
                    modifier = Modifier.weight(1f),
                )
                TelemetryMetricCard(
                    title = s.paramLineVoltage,
                    valueText = telemetry?.voltageV?.let { String.format(Locale.US, "%.1f", it) } ?: "—",
                    unit = "V",
                    icon = Icons.Rounded.Bolt,
                    progress = (telemetry?.voltageV ?: 0f) / 280f,
                    statusColor = if (telemetry?.voltageV != null && (telemetry.voltageV > 250f || telemetry.voltageV < 195f)) {
                        status.warning
                    } else {
                        status.normal
                    },
                    history = voltHist,
                    thresholdText = "Nominal 230V",
                    modifier = Modifier.weight(1f),
                )
            }
        }

        // Error banner if link errored
        snapshot.linkStats.lastError?.let { err ->
            item {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = status.criticalContainer,
                    border = BorderStroke(1.dp, status.critical.copy(alpha = 0.5f)),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Text(
                        text = err,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun QuickStatChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp),
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = accent,
                    modifier = Modifier.size(15.dp),
                )
                Text(
                    text = value,
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
            Spacer(modifier = Modifier.height(2.dp))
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
