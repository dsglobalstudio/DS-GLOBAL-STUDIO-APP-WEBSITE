package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CinzelFamily
import com.example.ui.theme.LocalLuxuryPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private data class DustParticle(
    val xFactor: Float,
    val yFactor: Float,
    val radiusDp: Float,
    val speedFactor: Float,
    val phase: Float,
    val isBokeh: Boolean,
)

@Composable
fun AmbientLuxuryBackdrop(
    modifier: Modifier = Modifier,
    intensity: Float = 1f,
) {
    val palette = LocalLuxuryPalette.current
    val infinite = rememberInfiniteTransition(label = "ambient_luxury")
    val drift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 18000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "drift",
    )
    val breath by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "breath",
    )

    val particles = remember {
        List(28) { idx ->
            val seed = (idx * 37 + 13) % 100
            DustParticle(
                xFactor = ((idx * 29 + 11) % 100) / 100f,
                yFactor = ((idx * 53 + 7) % 100) / 100f,
                radiusDp = if (idx % 6 == 0) 18f + (seed % 20) else 1.2f + (seed % 4) * 0.65f,
                speedFactor = 0.4f + (idx % 5) * 0.22f,
                phase = idx * 0.72f,
                isBokeh = idx % 6 == 0,
            )
        }
    }

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(palette.bgTop, palette.bgMid, palette.bgBottom),
            ),
        )

        // Ethereal radial aura blooms
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.bokehPrimary.copy(alpha = palette.bokehPrimary.alpha * intensity), Color.Transparent),
                center = Offset(w * (0.22f + 0.08f * breath), h * 0.16f),
                radius = w * 0.78f,
            ),
            radius = w * 0.78f,
            center = Offset(w * (0.22f + 0.08f * breath), h * 0.16f),
        )
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.bokehSecondary.copy(alpha = palette.bokehSecondary.alpha * intensity), Color.Transparent),
                center = Offset(w * (0.85f - 0.1f * breath), h * 0.74f),
                radius = w * 0.72f,
            ),
            radius = w * 0.72f,
            center = Offset(w * (0.85f - 0.1f * breath), h * 0.74f),
        )

        // Translucent flowing silk ribbons
        val ribbonPhase = drift * 2f * PI.toFloat()
        val silkPath1 = Path().apply {
            moveTo(-w * 0.1f, h * 0.34f + sin(ribbonPhase) * h * 0.03f)
            cubicTo(
                w * 0.28f, h * 0.20f + cos(ribbonPhase + 0.8f) * h * 0.05f,
                w * 0.65f, h * 0.50f + sin(ribbonPhase + 1.4f) * h * 0.05f,
                w * 1.15f, h * 0.30f + cos(ribbonPhase) * h * 0.04f,
            )
            lineTo(w * 1.15f, h * 0.38f + cos(ribbonPhase) * h * 0.04f)
            cubicTo(
                w * 0.65f, h * 0.57f + sin(ribbonPhase + 1.4f) * h * 0.05f,
                w * 0.28f, h * 0.28f + cos(ribbonPhase + 0.8f) * h * 0.05f,
                -w * 0.1f, h * 0.40f + sin(ribbonPhase) * h * 0.03f,
            )
            close()
        }
        drawPath(
            path = silkPath1,
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, palette.ribbonPrimary.copy(alpha = palette.ribbonPrimary.alpha * intensity), Color.Transparent),
            ),
        )

        val silkPath2 = Path().apply {
            moveTo(-w * 0.1f, h * 0.72f + cos(ribbonPhase + 1.1f) * h * 0.04f)
            cubicTo(
                w * 0.35f, h * 0.60f + sin(ribbonPhase + 0.5f) * h * 0.04f,
                w * 0.70f, h * 0.84f + cos(ribbonPhase + 2.0f) * h * 0.04f,
                w * 1.12f, h * 0.68f + sin(ribbonPhase) * h * 0.03f,
            )
            lineTo(w * 1.12f, h * 0.75f + sin(ribbonPhase) * h * 0.03f)
            cubicTo(
                w * 0.70f, h * 0.90f + cos(ribbonPhase + 2.0f) * h * 0.04f,
                w * 0.35f, h * 0.68f + sin(ribbonPhase + 0.5f) * h * 0.04f,
                -w * 0.1f, h * 0.79f + cos(ribbonPhase + 1.1f) * h * 0.04f,
            )
            close()
        }
        drawPath(
            path = silkPath2,
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, palette.ribbonSecondary.copy(alpha = palette.ribbonSecondary.alpha * intensity), Color.Transparent),
            ),
        )

        // Champagne-gold dust particles and soft bokeh orbs
        particles.forEach { p ->
            val t = (drift * p.speedFactor + p.phase / (2f * PI.toFloat())) % 1f
            val x = (p.xFactor * w + sin(t * 2f * PI.toFloat() + p.phase) * 18.dp.toPx()).coerceIn(0f, w)
            val y = ((p.yFactor - t * 0.35f + 1f) % 1f) * h
            val twinkle = (0.35f + 0.65f * ((sin(drift * 4f * PI.toFloat() + p.phase) + 1f) / 2f)) * intensity
            if (p.isBokeh) {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(palette.bokehPrimary.copy(alpha = 0.22f * twinkle), Color.Transparent),
                        center = Offset(x, y),
                        radius = p.radiusDp.dp.toPx(),
                    ),
                    radius = p.radiusDp.dp.toPx(),
                    center = Offset(x, y),
                )
            } else {
                drawCircle(
                    color = palette.metallicStart.copy(alpha = 0.58f * twinkle),
                    radius = p.radiusDp.dp.toPx(),
                    center = Offset(x, y),
                )
            }
        }
    }
}

@Composable
fun LiquidGoldWordmark(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: Float = 26f,
    letterSpacing: Float = 4.2f,
    textAlign: TextAlign = TextAlign.Center,
) {
    val palette = LocalLuxuryPalette.current
    val infinite = rememberInfiniteTransition(label = "wordmark_sheen")
    val sheen by infinite.animateFloat(
        initialValue = -0.5f,
        targetValue = 1.5f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "sheen",
    )

    val brush = Brush.linearGradient(
        colorStops = arrayOf(
            (sheen - 0.35f).coerceIn(0f, 1f) to palette.metallicEnd,
            sheen.coerceIn(0f, 1f) to palette.metallicStart,
            (sheen + 0.35f).coerceIn(0f, 1f) to palette.metallicMid,
            1f to palette.metallicEnd,
        ),
    )

    Text(
        text = text,
        modifier = modifier,
        textAlign = textAlign,
        style = MaterialTheme.typography.headlineSmall.copy(
            fontFamily = CinzelFamily,
            fontWeight = FontWeight.Medium,
            fontSize = fontSize.sp,
            letterSpacing = letterSpacing.sp,
            brush = brush,
        ),
    )
}

@Composable
fun CrystallineWaterVessel(
    currentMl: Int,
    goalMl: Int,
    rippleTrigger: Int,
    modifier: Modifier = Modifier,
    vesselSize: Dp = 236.dp,
) {
    val palette = LocalLuxuryPalette.current
    val targetFraction = (currentMl.toFloat() / goalMl.coerceAtLeast(1)).coerceIn(0f, 1f)
    val animatedFill by animateFloatAsState(
        targetValue = targetFraction,
        animationSpec = tween(durationMillis = 900, easing = FastOutSlowInEasing),
        label = "water_fill",
    )

    val infinite = rememberInfiniteTransition(label = "water_wave")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3600, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "wave_phase",
    )
    val bubbleLift by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "bubble_lift",
    )

    val rippleProgress = remember { Animatable(1f) }
    LaunchedEffect(rippleTrigger) {
        if (rippleTrigger > 0) {
            rippleProgress.snapTo(0f)
            rippleProgress.animateTo(1f, animationSpec = tween(durationMillis = 1000, easing = FastOutSlowInEasing))
        }
    }

    val percent = ((currentMl.toFloat() / goalMl.coerceAtLeast(1)) * 100f).toInt().coerceIn(0, 999)

    Box(
        modifier = modifier.size(vesselSize),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val outerPad = 14.dp.toPx()
            val radius = (size.minDimension / 2f) - outerPad
            val center = Offset(size.width / 2f, size.height / 2f)

            // Outer celestial halo ring
            drawCircle(
                brush = Brush.sweepGradient(
                    listOf(
                        palette.metallicStart.copy(alpha = 0.65f),
                        palette.metallicEnd.copy(alpha = 0.25f),
                        palette.accentGlow.copy(alpha = 0.72f),
                        palette.metallicStart.copy(alpha = 0.65f),
                    ),
                ),
                radius = radius + 8.dp.toPx(),
                center = center,
                style = Stroke(width = 1.6.dp.toPx()),
            )

            // Ripple burst on water log
            if (rippleProgress.value < 0.99f) {
                val r = radius * (0.78f + rippleProgress.value * 0.34f)
                drawCircle(
                    color = palette.waterCrest.copy(alpha = (1f - rippleProgress.value) * 0.6f),
                    radius = r,
                    center = center,
                    style = Stroke(width = 2.5.dp.toPx() * (1f - rippleProgress.value)),
                )
            }

            // Inner glass vessel backing
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(palette.cardElevated, palette.bgMid),
                    center = Offset(center.x - radius * 0.25f, center.y - radius * 0.25f),
                    radius = radius * 1.4f,
                ),
                radius = radius,
                center = center,
            )

            val clipCircle = Path().apply {
                addOval(Rect(center.x - radius, center.y - radius, center.x + radius, center.y + radius))
            }

            clipPath(clipCircle) {
                val liquidTopY = (center.y + radius) - (radius * 2f * animatedFill.coerceAtLeast(0.06f))
                val amplitude = 7.dp.toPx()

                // Secondary translucent back wave
                val backWave = Path().apply {
                    moveTo(center.x - radius, center.y + radius)
                    lineTo(center.x - radius, liquidTopY)
                    val steps = 40
                    for (i in 0..steps) {
                        val x = (center.x - radius) + (radius * 2f) * (i.toFloat() / steps)
                        val y = liquidTopY + sin(wavePhase + 1.8f + i * 0.32f) * (amplitude * 0.85f) - 4.dp.toPx()
                        lineTo(x, y)
                    }
                    lineTo(center.x + radius, center.y + radius)
                    close()
                }
                drawPath(
                    path = backWave,
                    brush = Brush.verticalGradient(
                        colors = listOf(palette.waterCrest.copy(alpha = 0.42f), palette.waterBottom.copy(alpha = 0.55f)),
                        startY = liquidTopY - amplitude,
                        endY = center.y + radius,
                    ),
                )

                // Primary front liquid wave
                val frontWave = Path().apply {
                    moveTo(center.x - radius, center.y + radius)
                    lineTo(center.x - radius, liquidTopY)
                    val steps = 40
                    for (i in 0..steps) {
                        val x = (center.x - radius) + (radius * 2f) * (i.toFloat() / steps)
                        val y = liquidTopY + sin(wavePhase + i * 0.34f) * amplitude
                        lineTo(x, y)
                    }
                    lineTo(center.x + radius, center.y + radius)
                    close()
                }
                drawPath(
                    path = frontWave,
                    brush = Brush.verticalGradient(
                        colors = listOf(palette.waterTop.copy(alpha = 0.90f), palette.waterBottom.copy(alpha = 0.94f)),
                        startY = liquidTopY - amplitude,
                        endY = center.y + radius,
                    ),
                )

                // Shimmering meniscus crest
                val crestPath = Path().apply {
                    val steps = 40
                    for (i in 0..steps) {
                        val x = (center.x - radius) + (radius * 2f) * (i.toFloat() / steps)
                        val y = liquidTopY + sin(wavePhase + i * 0.34f) * amplitude
                        if (i == 0) moveTo(x, y) else lineTo(x, y)
                    }
                }
                drawPath(
                    path = crestPath,
                    color = palette.waterCrest.copy(alpha = 0.85f),
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round),
                )

                // Rising crystalline micro-bubbles
                repeat(7) { i ->
                    val bx = center.x + ((i - 3) * radius * 0.22f) + sin(wavePhase + i) * 5.dp.toPx()
                    val t = (bubbleLift + i * 0.14f) % 1f
                    val by = (center.y + radius) - t * (radius * 2f * animatedFill.coerceAtLeast(0.15f))
                    if (by > liquidTopY + 8.dp.toPx()) {
                        drawCircle(
                            color = palette.waterCrest.copy(alpha = (1f - t) * 0.52f),
                            radius = (2.2f + (i % 3) * 1.1f).dp.toPx(),
                            center = Offset(bx, by),
                        )
                    }
                }

                // Prismatic curved glass sheen
                drawArc(
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.36f), Color.Transparent),
                    ),
                    startAngle = 205f,
                    sweepAngle = 72f,
                    useCenter = false,
                    topLeft = Offset(center.x - radius + 12.dp.toPx(), center.y - radius + 12.dp.toPx()),
                    size = Size((radius - 12.dp.toPx()) * 2f, (radius - 12.dp.toPx()) * 2f),
                    style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round),
                )
            }

            // Vessel rim stroke
            drawCircle(
                color = palette.cardBorder,
                radius = radius,
                center = center,
                style = Stroke(width = 1.8.dp.toPx()),
            )
        }

        // Centered metric typography
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(horizontal = 24.dp)) {
            Text(
                text = "$percent%",
                style = MaterialTheme.typography.displayLarge.copy(
                    fontSize = 40.sp,
                    letterSpacing = 1.5.sp,
                ),
                color = if (animatedFill > 0.55f && palette.theme.isDark) {
                    palette.bgTop
                } else {
                    palette.textPrimary
                },
            )
            Text(
                text = "${currentMl} / ${goalMl} ml",
                style = MaterialTheme.typography.labelLarge,
                color = if (animatedFill > 0.55f && palette.theme.isDark) {
                    palette.bgTop.copy(alpha = 0.85f)
                } else {
                    palette.textSecondary
                },
            )
        }
    }
}

@Composable
fun WeeklyStreakRing(
    progress: Float,
    modifier: Modifier = Modifier,
    ringSize: Dp = 68.dp,
    strokeWidth: Dp = 6.dp,
    centerText: String = "",
    centerSubtext: String? = null,
) {
    val palette = LocalLuxuryPalette.current
    val animatedProgress by animateFloatAsState(
        targetValue = progress.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 750, easing = FastOutSlowInEasing),
        label = "streak_ring",
    )

    Box(modifier = modifier.size(ringSize), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val stroke = strokeWidth.toPx()
            val inset = stroke / 2f + 2.dp.toPx()
            val arcSize = Size(size.width - inset * 2f, size.height - inset * 2f)

            drawArc(
                color = palette.cardBorder.copy(alpha = 0.28f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )

            if (animatedProgress > 0.01f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        listOf(
                            palette.metallicMid,
                            palette.metallicStart,
                            palette.accentGlow,
                            palette.metallicMid,
                        ),
                    ),
                    startAngle = -90f,
                    sweepAngle = 360f * animatedProgress,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round),
                )

                // Glowing leading bead
                val angleRad = ((-90f + 360f * animatedProgress) * PI / 180f).toFloat()
                val r = arcSize.width / 2f
                val cx = size.width / 2f + cos(angleRad) * r
                val cy = size.height / 2f + sin(angleRad) * r
                drawCircle(
                    color = palette.metallicStart,
                    radius = stroke * 0.62f,
                    center = Offset(cx, cy),
                )
            }
        }

        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            if (centerText.isNotEmpty()) {
                Text(
                    text = centerText,
                    style = if (ringSize >= 120.dp) MaterialTheme.typography.headlineLarge else MaterialTheme.typography.labelLarge,
                    color = palette.textPrimary,
                )
            }
            if (!centerSubtext.isNullOrEmpty()) {
                Text(
                    text = centerSubtext,
                    style = MaterialTheme.typography.labelSmall,
                    color = palette.textSecondary,
                )
            }
        }
    }
}

@Composable
fun GlassShimmerDivider(modifier: Modifier = Modifier) {
    val palette = LocalLuxuryPalette.current
    Canvas(modifier = modifier.size(width = 120.dp, height = 10.dp)) {
        val midY = size.height / 2f
        drawLine(
            brush = Brush.horizontalGradient(
                listOf(Color.Transparent, palette.metallicMid, palette.metallicStart, palette.metallicMid, Color.Transparent),
            ),
            start = Offset(0f, midY),
            end = Offset(size.width, midY),
            strokeWidth = 1.dp.toPx(),
        )
        drawRoundRect(
            color = palette.metallicStart,
            topLeft = Offset(size.width / 2f - 2.5.dp.toPx(), midY - 2.5.dp.toPx()),
            size = Size(5.dp.toPx(), 5.dp.toPx()),
            cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
        )
    }
}
