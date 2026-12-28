package com.example.ui.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.AppLanguage
import com.example.ui.theme.NotoSansTeluguFamily
import com.example.ui.theme.SpaceGroteskFamily
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    language: AppLanguage,
    onFinished: () -> Unit,
) {
    val logoScale = remember { Animatable(0.55f) }
    val logoAlpha = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val textOffset = remember { Animatable(24f) }
    val barProgress = remember { Animatable(0f) }

    val pulse = rememberInfiniteTransition(label = "splash_radar")
    val ring1 by pulse.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.48f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ring1",
    )
    val ring1Alpha by pulse.animateFloat(
        initialValue = 0.45f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ring1Alpha",
    )
    val ring2 by pulse.animateFloat(
        initialValue = 0.65f,
        targetValue = 1.48f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, delayMillis = 600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ring2",
    )
    val ring2Alpha by pulse.animateFloat(
        initialValue = 0.35f,
        targetValue = 0f,
        animationSpec = infiniteRepeatable(
            animation = tween(1600, delayMillis = 600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "ring2Alpha",
    )
    val sweepAngle by pulse.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(2200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sweep",
    )

    LaunchedEffect(Unit) {
        launch {
            logoAlpha.animateTo(1f, animationSpec = tween(420, easing = FastOutSlowInEasing))
        }
        launch {
            logoScale.animateTo(
                1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow,
                ),
            )
        }
        launch {
            delay(320)
            textAlpha.animateTo(1f, animationSpec = tween(450, easing = FastOutSlowInEasing))
        }
        launch {
            delay(320)
            textOffset.animateTo(0f, animationSpec = tween(450, easing = FastOutSlowInEasing))
        }
        launch {
            barProgress.animateTo(1f, animationSpec = tween(2150, easing = FastOutSlowInEasing))
        }
        delay(2350)
        onFinished()
    }

    val navy = Color(0xFF0B2239)
    val deepBlue = Color(0xFF0B3C6D)
    val orange = Color(0xFFF97316)
    val cyan = Color(0xFF06B6D4)

    val previewPainter = if (LocalInspectionMode.current) {
        painterResource(R.drawable.img_transguard_shield_1798471710256)
    } else {
        null
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(
                    colors = listOf(Color(0xFFFFFFFF), Color(0xFFF6F9FC), Color(0xFFFFFFFF)),
                ),
            )
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished,
            ),
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp),
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(260.dp),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val baseR = size.minDimension * 0.34f

                    // Expanding telemetry pulse rings
                    drawCircle(
                        color = orange.copy(alpha = ring1Alpha),
                        radius = baseR * ring1,
                        center = center,
                        style = Stroke(width = 3.dp.toPx()),
                    )
                    drawCircle(
                        color = cyan.copy(alpha = ring2Alpha),
                        radius = baseR * ring2,
                        center = center,
                        style = Stroke(width = 2.5.dp.toPx()),
                    )

                    // Subtle orbital telemetry arc
                    drawArc(
                        color = cyan.copy(alpha = 0.28f),
                        startAngle = sweepAngle,
                        sweepAngle = 70f,
                        useCenter = false,
                        topLeft = Offset(center.x - baseR * 1.18f, center.y - baseR * 1.18f),
                        size = Size(baseR * 2.36f, baseR * 2.36f),
                        style = Stroke(width = 2.5.dp.toPx()),
                    )
                    drawArc(
                        color = orange.copy(alpha = 0.28f),
                        startAngle = sweepAngle + 180f,
                        sweepAngle = 70f,
                        useCenter = false,
                        topLeft = Offset(center.x - baseR * 1.18f, center.y - baseR * 1.18f),
                        size = Size(baseR * 2.36f, baseR * 2.36f),
                        style = Stroke(width = 2.5.dp.toPx()),
                    )
                }

                AsyncImage(
                    model = R.drawable.img_transguard_shield_1798471710256,
                    contentDescription = "TransGuard Logo",
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(204.dp)
                        .scale(logoScale.value)
                        .alpha(logoAlpha.value),
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .alpha(textAlpha.value)
                    .padding(top = textOffset.value.dp),
            ) {
                Text(
                    text = buildAnnotatedString {
                        withStyle(SpanStyle(color = navy, fontWeight = FontWeight.ExtraBold)) {
                            append("Trans")
                        }
                        withStyle(SpanStyle(color = orange, fontWeight = FontWeight.ExtraBold)) {
                            append("G")
                        }
                        withStyle(SpanStyle(color = navy, fontWeight = FontWeight.ExtraBold)) {
                            append("uard")
                        }
                    },
                    fontFamily = SpaceGroteskFamily,
                    fontSize = 40.sp,
                    letterSpacing = (-0.8).sp,
                )

                Spacer(modifier = Modifier.height(4.dp))

                Text(
                    text = "TRANSFORMER HEAT PREDICTOR",
                    fontFamily = SpaceGroteskFamily,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 12.sp,
                    letterSpacing = 2.0.sp,
                    color = deepBlue,
                    textAlign = TextAlign.Center,
                )

                if (language == AppLanguage.TELUGU) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "ట్రాన్స్‌ఫార్మర్ ఉష్ణోగ్రత & పేలుడు అంచనా వ్యవస్థ",
                        fontFamily = NotoSansTeluguFamily,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 13.sp,
                        color = orange,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            Spacer(modifier = Modifier.height(44.dp))

            // Animated initialization bar
            Box(
                modifier = Modifier
                    .size(width = 180.dp, height = 5.dp)
                    .clip(RoundedCornerShape(50))
                    .background(Color(0xFFE2E8F0)),
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawRoundRect(
                        brush = Brush.horizontalGradient(listOf(deepBlue, cyan, orange)),
                        cornerRadius = CornerRadius(10f, 10f),
                        size = Size(size.width * barProgress.value, size.height),
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.alpha(textAlpha.value),
            ) {
                Text(
                    text = if (language == AppLanguage.TELUGU) {
                        "ESP32 టెలిమెట్రీ & SMS అలర్ట్ సిద్ధం అవుతోంది..."
                    } else {
                        "Initializing ESP32 & SMS Telemetry..."
                    },
                    fontFamily = if (language == AppLanguage.TELUGU) NotoSansTeluguFamily else SpaceGroteskFamily,
                    fontSize = 11.sp,
                    color = Color(0xFF64748B),
                )
            }
        }
    }
}
