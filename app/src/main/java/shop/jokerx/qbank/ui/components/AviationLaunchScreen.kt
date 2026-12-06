package shop.jokerx.qbank.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import shop.jokerx.qbank.R
import shop.jokerx.qbank.ui.theme.QbankCobalt

/**
 * Signature Qbank Aviation Launch Sequence:
 * 1) Deep cockpit atmospheric gradient with drifting altitude light particles
 * 2) Smooth flight-telemetry & radar glide-slope waveform sweeping left-to-right
 * 3) Expanding concentric translucent aviation radar rings + central vector aircraft emblem
 * 4) Crisp Qbank wordmark, calm status subtitle, and smooth progress glide into the app
 */
@Composable
fun AviationLaunchScreen(onFinished: () -> Unit) {
    val waveProgress = remember { Animatable(0f) }
    val emblemScale = remember { Animatable(0.4f) }
    val emblemAlpha = remember { Animatable(0f) }
    val ringsExpand = remember { Animatable(0f) }
    val textAlpha = remember { Animatable(0f) }
    val barProgress = remember { Animatable(0f) }
    val screenAlpha = remember { Animatable(1f) }

    val particleDrift by rememberInfiniteTransition(label = "altitude_particles").animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(4200, easing = LinearEasing), RepeatMode.Reverse),
        label = "drift"
    )

    LaunchedEffect(Unit) {
        // Phase 1: Flight-path / radar telemetry sweep across center
        waveProgress.animateTo(1f, tween(durationMillis = 850, easing = FastOutSlowInEasing))

        // Phase 2: Emblem springs into view + concentric radar rings expand
        launch {
            emblemAlpha.animateTo(1f, tween(320))
        }
        launch {
            emblemScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMediumLow)
            )
        }
        launch {
            ringsExpand.animateTo(1f, tween(900, easing = FastOutSlowInEasing))
        }

        delay(220)

        // Phase 3: Qbank wordmark + subtitle + smooth bottom progress bar
        launch { textAlpha.animateTo(1f, tween(420)) }
        barProgress.animateTo(1f, tween(durationMillis = 950, easing = FastOutSlowInEasing))

        // Phase 4: Seamless lift & fade out into main app
        screenAlpha.animateTo(0f, tween(320, easing = FastOutSlowInEasing))
        onFinished()
    }

    val backgroundBrush = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF061022),
            Color(0xFF0E2558),
            QbankCobalt
        )
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .alpha(screenAlpha.value)
            .background(backgroundBrush)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onFinished
            )
    ) {
        // Atmospheric drifting particles + flight-path telemetry sweep + concentric radar rings
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cy = h * 0.44f
            val cx = w * 0.5f

            // Subtle altitude particles
            val particles = listOf(
                Triple(0.16f, 0.22f, 4.5f),
                Triple(0.82f, 0.18f, 3.5f),
                Triple(0.24f, 0.68f, 5.0f),
                Triple(0.76f, 0.62f, 4.0f),
                Triple(0.62f, 0.29f, 3.0f),
                Triple(0.35f, 0.36f, 2.8f)
            )
            particles.forEachIndexed { idx, (px, py, radius) ->
                val yOffset = (if (idx % 2 == 0) 1f else -1f) * particleDrift * 18f
                drawCircle(
                    color = Color.White.copy(alpha = 0.16f),
                    radius = radius,
                    center = Offset(w * px, h * py + yOffset)
                )
            }

            // Concentric aviation radar rings
            val ringProgress = ringsExpand.value
            if (ringProgress > 0f) {
                listOf(92.dp.toPx(), 138.dp.toPx(), 188.dp.toPx()).forEachIndexed { idx, maxR ->
                    val r = maxR * (0.55f + 0.45f * ringProgress)
                    val a = ((0.22f - idx * 0.055f) * ringProgress).coerceAtLeast(0f)
                    drawCircle(
                        color = Color.White.copy(alpha = a),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.2.dp.toPx())
                    )
                }
            }

            // Animated Flight-Path & Radar Telemetry Waveform (sweeping left -> right)
            val sweep = waveProgress.value
            if (sweep > 0f) {
                val points = listOf(
                    0.00f to 0.00f,
                    0.22f to 0.00f,
                    0.29f to -0.025f,
                    0.34f to 0.020f,
                    0.41f to -0.095f,
                    0.47f to 0.065f,
                    0.53f to -0.045f,
                    0.59f to 0.00f,
                    0.72f to 0.00f,
                    0.78f to -0.020f,
                    0.83f to 0.00f,
                    1.00f to 0.00f
                )
                val path = Path()
                val targetX = w * sweep
                var started = false
                for (i in 0 until points.size - 1) {
                    val (x1f, y1f) = points[i]
                    val (x2f, y2f) = points[i + 1]
                    val x1 = w * x1f
                    val y1 = cy + h * y1f
                    val x2 = w * x2f
                    val y2 = cy + h * y2f
                    if (!started) {
                        path.moveTo(x1, y1)
                        started = true
                    }
                    if (x2 <= targetX) {
                        path.lineTo(x2, y2)
                    } else if (x1 < targetX) {
                        val t = (targetX - x1) / (x2 - x1)
                        path.lineTo(targetX, y1 + (y2 - y1) * t)
                        break
                    } else {
                        break
                    }
                }
                drawPath(
                    path = path,
                    color = Color.White.copy(alpha = 0.85f),
                    style = Stroke(
                        width = 2.4.dp.toPx(),
                        cap = StrokeCap.Round,
                        join = StrokeJoin.Round
                    )
                )
            }
        }

        // Central Emblem + Qbank Wordmark + Subtitle
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 32.dp)
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.weight(0.36f))

            // Frosted Circular Aviation Emblem
            Box(
                modifier = Modifier
                    .size(92.dp)
                    .scale(emblemScale.value)
                    .alpha(emblemAlpha.value)
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.16f))
                    .padding(10.dp)
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                // Crisp vector aircraft silhouette drawn natively on Canvas
                Canvas(modifier = Modifier.size(40.dp)) {
                    val u = size.width
                    val v = size.height
                    val plane = Path().apply {
                        moveTo(u * 0.50f, v * 0.08f)
                        lineTo(u * 0.58f, v * 0.38f)
                        lineTo(u * 0.92f, v * 0.56f)
                        lineTo(u * 0.92f, v * 0.66f)
                        lineTo(u * 0.58f, v * 0.58f)
                        lineTo(u * 0.56f, v * 0.80f)
                        lineTo(u * 0.72f, v * 0.90f)
                        lineTo(u * 0.72f, v * 0.96f)
                        lineTo(u * 0.50f, v * 0.90f)
                        lineTo(u * 0.28f, v * 0.96f)
                        lineTo(u * 0.28f, v * 0.90f)
                        lineTo(u * 0.44f, v * 0.80f)
                        lineTo(u * 0.42f, v * 0.58f)
                        lineTo(u * 0.08f, v * 0.66f)
                        lineTo(u * 0.08f, v * 0.56f)
                        lineTo(u * 0.42f, v * 0.38f)
                        close()
                    }
                    drawPath(plane, color = QbankCobalt)
                }
            }

            Spacer(Modifier.height(26.dp))

            Text(
                text = "Qbank",
                style = MaterialTheme.typography.headlineSmall.copy(
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.5).sp
                ),
                color = Color.White,
                modifier = Modifier.alpha(textAlpha.value)
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = stringResource(R.string.launch_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = Color.White.copy(alpha = 0.78f),
                modifier = Modifier.alpha(textAlpha.value)
            )

            Spacer(Modifier.weight(0.46f))

            LinearProgressIndicator(
                progress = { barProgress.value },
                modifier = Modifier
                    .fillMaxWidth(0.56f)
                    .height(3.dp)
                    .clip(RoundedCornerShape(999.dp))
                    .alpha(textAlpha.value),
                color = Color.White,
                trackColor = Color.White.copy(alpha = 0.24f)
            )
            Spacer(Modifier.height(36.dp))
        }
    }
}
