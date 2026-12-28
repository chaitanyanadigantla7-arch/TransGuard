package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material.icons.rounded.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppLanguage
import com.example.data.ConnectionStatus
import com.example.data.RiskLevel
import com.example.ui.i18n.appStrings
import com.example.ui.theme.JetBrainsMonoFamily
import com.example.ui.theme.SpaceGroteskFamily
import com.example.ui.theme.TelemetryValueLarge
import com.example.ui.theme.TransGuardTokens
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun riskColor(level: RiskLevel): Color {
    val status = TransGuardTokens.status
    return when (level) {
        RiskLevel.STANDBY -> MaterialTheme.colorScheme.onSurfaceVariant
        RiskLevel.NORMAL -> status.normal
        RiskLevel.ELEVATED -> status.elevated
        RiskLevel.WARNING -> status.warning
        RiskLevel.CRITICAL -> status.critical
    }
}

@Composable
fun riskContainerColor(level: RiskLevel): Color {
    val status = TransGuardTokens.status
    return when (level) {
        RiskLevel.STANDBY -> MaterialTheme.colorScheme.surfaceContainerHigh
        RiskLevel.NORMAL -> status.normalContainer
        RiskLevel.ELEVATED -> status.elevatedContainer
        RiskLevel.WARNING -> status.warningContainer
        RiskLevel.CRITICAL -> status.criticalContainer
    }
}

@Composable
fun connectionColor(conn: ConnectionStatus): Color {
    val status = TransGuardTokens.status
    return when (conn) {
        ConnectionStatus.LIVE_HTTP, ConnectionStatus.DUAL_ACTIVE -> status.normal
        ConnectionStatus.UDP_LISTENING -> MaterialTheme.colorScheme.secondary
        ConnectionStatus.CONNECTING -> status.warning
        ConnectionStatus.ERROR -> status.critical
        ConnectionStatus.OFFLINE -> MaterialTheme.colorScheme.onSurfaceVariant
    }
}

@Composable
fun LanguageTogglePill(
    language: AppLanguage,
    onToggle: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onToggle,
        shape = RoundedCornerShape(50),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier
            .height(48.dp)
            .testTag("language_toggle_button"),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 12.dp),
        ) {
            Icon(
                imageVector = Icons.Rounded.Translate,
                contentDescription = "Switch Language",
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(16.dp),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = if (language == AppLanguage.ENGLISH) "EN | తె" else "తె | EN",
                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                color = MaterialTheme.colorScheme.onSurface,
            )
        }
    }
}

@Composable
fun StatusPulsePill(
    text: String,
    color: Color,
    pulse: Boolean,
    onClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier,
) {
    val infinite = rememberInfiniteTransition(label = "status_pulse")
    val alpha by infinite.animateFloat(
        initialValue = if (pulse) 0.45f else 1f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "pulse_alpha",
    )
    Surface(
        shape = RoundedCornerShape(50),
        color = color.copy(alpha = 0.14f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f)),
        modifier = modifier
            .then(
                if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier,
            ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
        ) {
            Box(
                modifier = Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = if (pulse) alpha else 1f)),
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 0.6.sp,
                ),
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun BlastRiskGaugeCard(
    score: Int,
    level: RiskLevel,
    rateOfRisePerMin: Float?,
    factors: List<String>,
    isTestPacket: Boolean,
    onBroadcastClick: () -> Unit,
    hasTelemetry: Boolean,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val accent = riskColor(level)
    val animatedScore by animateFloatAsState(
        targetValue = score.coerceIn(0, 100).toFloat(),
        animationSpec = tween(durationMillis = 650, easing = FastOutSlowInEasing),
        label = "risk_gauge_score",
    )
    val surfaceColor = MaterialTheme.colorScheme.surface
    val trackColor = MaterialTheme.colorScheme.surfaceContainerHighest
    val warningColor = TransGuardTokens.status.warning
    val criticalColor = TransGuardTokens.status.critical
    val normalColor = TransGuardTokens.status.normal

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = surfaceColor,
        border = BorderStroke(
            width = 1.dp,
            color = if (level == RiskLevel.CRITICAL || level == RiskLevel.WARNING) {
                accent.copy(alpha = 0.65f)
            } else {
                MaterialTheme.colorScheme.outline
            },
        ),
        modifier = modifier.fillMaxWidth(),
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.radialGradient(
                        colors = listOf(accent.copy(alpha = 0.16f), Color.Transparent),
                        center = Offset(300f, 120f),
                        radius = 520f,
                    ),
                )
                .padding(18.dp),
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column {
                        Text(
                            text = s.blastRiskIndex,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (rateOfRisePerMin != null) {
                            val sign = if (rateOfRisePerMin >= 0) "+" else ""
                            Text(
                                text = "${s.thermalRateOfRise}: $sign${String.format(Locale.US, "%.1f", rateOfRisePerMin)}°C/m",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (rateOfRisePerMin >= 3f) criticalColor else MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        if (isTestPacket) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.secondaryContainer,
                            ) {
                                Text(
                                    text = s.testModeBadge,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                )
                            }
                        }
                        StatusPulsePill(
                            text = s.riskLabel(level),
                            color = accent,
                            pulse = level == RiskLevel.CRITICAL || level == RiskLevel.WARNING,
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(168.dp),
                ) {
                    Canvas(modifier = Modifier.size(216.dp, 152.dp)) {
                        val strokeW = 18.dp.toPx()
                        val pad = strokeW / 2f + 6.dp.toPx()
                        val diameter = minOf(size.width - pad * 2f, (size.height - pad) * 2f)
                        val left = (size.width - diameter) / 2f
                        val top = pad
                        val arcSize = Size(diameter, diameter)

                        // Background track (180 degrees)
                        drawArc(
                            color = trackColor,
                            startAngle = 180f,
                            sweepAngle = 180f,
                            useCenter = false,
                            topLeft = Offset(left, top),
                            size = arcSize,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round),
                        )

                        // Subtle tick marks
                        val cx = left + diameter / 2f
                        val cy = top + diameter / 2f
                        val tickR = diameter / 2f - strokeW * 0.95f
                        for (i in 0..10) {
                            val angleRad = Math.toRadians(180.0 + i * 18.0)
                            val x1 = cx + (tickR - 6.dp.toPx()) * cos(angleRad).toFloat()
                            val y1 = cy + (tickR - 6.dp.toPx()) * sin(angleRad).toFloat()
                            val x2 = cx + tickR * cos(angleRad).toFloat()
                            val y2 = cy + tickR * sin(angleRad).toFloat()
                            drawLine(
                                color = trackColor.copy(alpha = if (i % 5 == 0) 0.95f else 0.5f),
                                start = Offset(x1, y1),
                                end = Offset(x2, y2),
                                strokeWidth = if (i % 5 == 0) 2.5.dp.toPx() else 1.5.dp.toPx(),
                                cap = StrokeCap.Round,
                            )
                        }

                        // Active sweep arc
                        if (hasTelemetry && animatedScore > 0.5f) {
                            val sweep = (animatedScore / 100f) * 180f
                            val gradient = Brush.horizontalGradient(
                                colors = listOf(normalColor, warningColor, criticalColor),
                                startX = left,
                                endX = left + diameter,
                            )
                            drawArc(
                                brush = gradient,
                                startAngle = 180f,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = Offset(left, top),
                                size = arcSize,
                                style = Stroke(width = strokeW, cap = StrokeCap.Round),
                            )

                            // Glowing needle dot
                            val tipAngle = Math.toRadians(180.0 + sweep.toDouble())
                            val tipX = cx + (diameter / 2f) * cos(tipAngle).toFloat()
                            val tipY = cy + (diameter / 2f) * sin(tipAngle).toFloat()
                            drawCircle(
                                color = accent.copy(alpha = 0.35f),
                                radius = 14.dp.toPx(),
                                center = Offset(tipX, tipY),
                            )
                            drawCircle(
                                color = Color.White,
                                radius = 5.5.dp.toPx(),
                                center = Offset(tipX, tipY),
                            )
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(top = 42.dp),
                    ) {
                        Text(
                            text = if (hasTelemetry) "${animatedScore.toInt()}%" else "—",
                            fontFamily = SpaceGroteskFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 46.sp,
                            lineHeight = 48.sp,
                            color = if (hasTelemetry) accent else MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        Text(
                            text = s.riskLabel(level),
                            style = MaterialTheme.typography.labelMedium.copy(
                                letterSpacing = 1.4.sp,
                                fontWeight = FontWeight.Bold,
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                if (factors.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = riskContainerColor(level).copy(alpha = 0.7f),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                            Text(
                                text = s.riskFactorsTitle,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = accent,
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            factors.take(4).forEach { factor ->
                                Text(
                                    text = "• $factor",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                )
                            }
                        }
                    }
                }

                if (hasTelemetry) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = onBroadcastClick,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (level == RiskLevel.CRITICAL) criticalColor else MaterialTheme.colorScheme.primary,
                            contentColor = if (level == RiskLevel.CRITICAL) Color.White else MaterialTheme.colorScheme.onPrimary,
                        ),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("broadcast_sms_button"),
                    ) {
                        Text(
                            text = s.broadcastSms,
                            style = MaterialTheme.typography.labelLarge,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TelemetryMetricCard(
    title: String,
    valueText: String,
    unit: String,
    icon: ImageVector,
    progress: Float,
    statusColor: Color,
    history: List<Float>,
    thresholdText: String,
    modifier: Modifier = Modifier,
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        modifier = modifier,
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f),
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(28.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(statusColor.copy(alpha = 0.14f)),
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = title,
                            tint = statusColor,
                            modifier = Modifier.size(16.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = valueText,
                        style = TelemetryValueLarge,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                    )
                    if (unit.isNotEmpty() && valueText != "—") {
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = unit,
                            style = MaterialTheme.typography.labelSmall,
                            color = statusColor,
                            modifier = Modifier.padding(bottom = 3.dp),
                        )
                    }
                }
                if (history.size >= 2) {
                    Sparkline(
                        values = history,
                        color = statusColor,
                        modifier = Modifier.size(56.dp, 24.dp),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Threshold bar
            val trackBg = MaterialTheme.colorScheme.surfaceContainerHighest
            val clamped = progress.coerceIn(0f, 1f)
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp),
            ) {
                drawRoundRect(
                    color = trackBg,
                    cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                    size = size,
                )
                if (clamped > 0f) {
                    drawRoundRect(
                        color = statusColor,
                        cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
                        size = Size(size.width * clamped, size.height),
                    )
                }
            }

            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = thresholdText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
fun Sparkline(
    values: List<Float>,
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(modifier = modifier) {
        if (values.size < 2) return@Canvas
        val minV = values.minOrNull() ?: 0f
        val maxV = values.maxOrNull() ?: 1f
        val range = (maxV - minV).coerceAtLeast(0.5f)
        val path = Path()
        values.forEachIndexed { idx, v ->
            val x = (idx.toFloat() / (values.size - 1)) * size.width
            val y = size.height - ((v - minV) / range) * (size.height * 0.85f) - size.height * 0.08f
            if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
        }
        drawPath(
            path = path,
            color = color,
            style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
        )
    }
}

@Composable
fun GpsLocationCard(
    latitude: Double?,
    longitude: Double?,
    altitudeM: Float?,
    satellites: Int?,
    nodeId: String,
    onOpenMaps: (Double, Double) -> Unit,
    onCopyCoords: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val s = appStrings()
    val hasFix = latitude != null && longitude != null && !(latitude == 0.0 && longitude == 0.0)
    val accent = MaterialTheme.colorScheme.secondary
    val outline = MaterialTheme.colorScheme.outline

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, outline),
        modifier = modifier.fillMaxWidth(),
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(accent.copy(alpha = 0.14f)),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.GpsFixed,
                            contentDescription = s.gpsCardTitle,
                            tint = accent,
                            modifier = Modifier.size(18.dp),
                        )
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    Column {
                        Text(
                            text = s.gpsCardTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Text(
                            text = nodeId,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
                if (hasFix && satellites != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer,
                    ) {
                        Text(
                            text = "${s.gpsSatellites}: $satellites",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Radar coordinate visual
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerLow),
            ) {
                Canvas(modifier = Modifier.matchParentSize()) {
                    val step = 22.dp.toPx()
                    var x = 0f
                    while (x < size.width) {
                        drawLine(
                            color = accent.copy(alpha = 0.08f),
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = 1f,
                        )
                        x += step
                    }
                    var y = 0f
                    while (y < size.height) {
                        drawLine(
                            color = accent.copy(alpha = 0.08f),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = 1f,
                        )
                        y += step
                    }
                    if (hasFix) {
                        val center = Offset(size.width * 0.82f, size.height * 0.5f)
                        drawCircle(accent.copy(alpha = 0.12f), radius = 34.dp.toPx(), center = center)
                        drawCircle(accent.copy(alpha = 0.25f), radius = 20.dp.toPx(), center = center)
                        drawCircle(accent, radius = 6.dp.toPx(), center = center)
                        drawCircle(Color.White, radius = 2.5.dp.toPx(), center = center)
                    }
                }

                Column(
                    verticalArrangement = Arrangement.Center,
                    modifier = Modifier
                        .matchParentSize()
                        .padding(horizontal = 14.dp),
                ) {
                    if (hasFix) {
                        val latStr = String.format(Locale.US, "%.6f", latitude)
                        val lngStr = String.format(Locale.US, "%.6f", longitude)
                        Text(
                            text = "LAT  $latStr°",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "LNG  $lngStr°",
                            fontFamily = JetBrainsMonoFamily,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                        )
                        if (altitudeM != null) {
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "${s.gpsAltitude}: ${String.format(Locale.US, "%.1f", altitudeM)} m",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                        }
                    } else {
                        Text(
                            text = s.gpsNoFix,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }

            if (hasFix) {
                val latVal = latitude!!
                val lngVal = longitude!!
                val coordsText = String.format(Locale.US, "%.6f, %.6f", latVal, lngVal)
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    Button(
                        onClick = { onOpenMaps(latVal, lngVal) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("open_maps_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Map,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = s.openInMaps,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                        )
                    }
                    OutlinedButton(
                        onClick = { onCopyCoords(coordsText) },
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .height(48.dp)
                            .testTag("copy_coords_button"),
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ContentCopy,
                            contentDescription = s.copyCoords,
                            modifier = Modifier.size(18.dp),
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(text = s.copyCoords, maxLines = 1)
                    }
                }
            }
        }
    }
}
