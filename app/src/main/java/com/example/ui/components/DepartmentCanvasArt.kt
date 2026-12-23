package com.example.ui.components

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import com.example.data.DepartmentMotif
import com.example.ui.theme.LocalLuxuryPalette
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun DepartmentArtworkOverlay(
    motif: DepartmentMotif,
    modifier: Modifier = Modifier,
) {
    val palette = LocalLuxuryPalette.current
    val infinite = rememberInfiniteTransition(label = "dept_motif")
    val phase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 12000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "motif_phase",
    )

    Canvas(modifier = modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height
        val cx = w * 0.5f
        val cy = h * 0.44f
        val gold = palette.metallicStart
        val mid = palette.metallicMid
        val glow = palette.accentGlow

        when (motif) {
            DepartmentMotif.ARCHES -> {
                // Sculptural floating marble arches & light shafts
                val shift = sin(phase) * 8.dp.toPx()
                repeat(3) { i ->
                    val rw = w * (0.34f + i * 0.14f)
                    val rh = h * (0.48f + i * 0.08f)
                    drawArc(
                        brush = Brush.verticalGradient(listOf(gold.copy(alpha = 0.65f - i * 0.15f), Color.Transparent)),
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(cx - rw / 2f + shift * (i - 1) * 0.4f, cy - rh * 0.45f),
                        size = Size(rw, rh),
                        style = Stroke(width = 1.6.dp.toPx()),
                    )
                }
            }

            DepartmentMotif.FLUTED_RELIEF -> {
                // Vertical glowing golden fluted architectural waves
                val lines = 14
                for (i in 0..lines) {
                    val x = w * (0.12f + i * (0.76f / lines))
                    val wave = sin(phase + i * 0.55f) * 10.dp.toPx()
                    drawLine(
                        brush = Brush.verticalGradient(
                            listOf(Color.Transparent, gold.copy(alpha = 0.55f), mid.copy(alpha = 0.25f), Color.Transparent),
                        ),
                        start = Offset(x, h * 0.15f + wave),
                        end = Offset(x, h * 0.75f + wave),
                        strokeWidth = 2.dp.toPx(),
                        cap = StrokeCap.Round,
                    )
                }
            }

            DepartmentMotif.JEWEL_PRISM -> {
                // Rotating faceted diamond silhouette with light beams
                val r = size.minDimension * 0.24f
                rotate(degrees = (phase * 180f / PI.toFloat()) * 0.25f, pivot = Offset(cx, cy)) {
                    val diamond = Path().apply {
                        moveTo(cx, cy - r)
                        lineTo(cx + r * 0.76f, cy)
                        lineTo(cx, cy + r)
                        lineTo(cx - r * 0.76f, cy)
                        close()
                    }
                    drawPath(diamond, brush = Brush.linearGradient(listOf(gold, glow.copy(alpha = 0.2f), mid)), style = Stroke(2.dp.toPx()))
                    drawLine(gold.copy(alpha = 0.5f), Offset(cx, cy - r), Offset(cx, cy + r), 1.dp.toPx())
                    drawLine(gold.copy(alpha = 0.5f), Offset(cx - r * 0.76f, cy), Offset(cx + r * 0.76f, cy), 1.dp.toPx())
                }
                drawCircle(
                    brush = Brush.radialGradient(listOf(gold.copy(alpha = 0.28f), Color.Transparent), Offset(cx, cy), r * 1.9f),
                    radius = r * 1.9f,
                    center = Offset(cx, cy),
                )
            }

            DepartmentMotif.CALLIGRAPHY -> {
                // Flowing ink calligraphy bezier flourishes + embossed oval seal
                val sway = sin(phase) * 14.dp.toPx()
                val strokePath = Path().apply {
                    moveTo(w * 0.15f, cy + 28.dp.toPx())
                    cubicTo(w * 0.32f, cy - 52.dp.toPx() + sway, w * 0.62f, cy + 58.dp.toPx() - sway, w * 0.85f, cy - 22.dp.toPx())
                }
                drawPath(strokePath, brush = Brush.horizontalGradient(listOf(Color.Transparent, gold, glow, Color.Transparent)), style = Stroke(2.5.dp.toPx(), cap = StrokeCap.Round))
                drawCircle(gold.copy(alpha = 0.45f), size.minDimension * 0.15f, Offset(cx, cy), style = Stroke(1.4.dp.toPx()))
            }

            DepartmentMotif.HOLO_GLASS -> {
                // Floating holographic frosted glass cards
                val driftY = sin(phase) * 8.dp.toPx()
                repeat(3) { i ->
                    val offset = (i - 1) * 34.dp.toPx()
                    drawRoundRect(
                        color = gold.copy(alpha = 0.16f + i * 0.08f),
                        topLeft = Offset(cx - 58.dp.toPx() + offset, cy - 36.dp.toPx() + driftY * (i - 1) * 0.7f - i * 10.dp.toPx()),
                        size = Size(116.dp.toPx(), 72.dp.toPx()),
                        cornerRadius = CornerRadius(14.dp.toPx(), 14.dp.toPx()),
                        style = Stroke(width = 1.4.dp.toPx()),
                    )
                }
            }

            DepartmentMotif.KINETIC_RIBBONS -> {
                // Dual exploding liquid-gold sine ribbons
                repeat(2) { idx ->
                    val ribbon = Path().apply {
                        val steps = 36
                        for (s in 0..steps) {
                            val t = s.toFloat() / steps
                            val x = w * (0.06f + t * 0.88f)
                            val y = cy + sin(phase + idx * 1.9f + t * 6.5f) * (28.dp.toPx() + idx * 14.dp.toPx())
                            if (s == 0) moveTo(x, y) else lineTo(x, y)
                        }
                    }
                    drawPath(ribbon, brush = Brush.horizontalGradient(listOf(Color.Transparent, if (idx == 0) gold else glow, Color.Transparent)), style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round))
                }
            }

            DepartmentMotif.CLOUD_LIBRARY -> {
                // Turning gilded book pages arc fan
                val fan = 6
                for (i in 0 until fan) {
                    val spread = 0.25f + (i.toFloat() / fan) * 0.85f + sin(phase) * 0.08f
                    val page = Path().apply {
                        moveTo(cx, cy + 36.dp.toPx())
                        quadraticTo(cx - w * 0.22f * spread, cy - 30.dp.toPx(), cx - w * 0.34f * spread, cy + 12.dp.toPx())
                    }
                    val pageR = Path().apply {
                        moveTo(cx, cy + 36.dp.toPx())
                        quadraticTo(cx + w * 0.22f * spread, cy - 30.dp.toPx(), cx + w * 0.34f * spread, cy + 12.dp.toPx())
                    }
                    val alpha = 0.25f + (i.toFloat() / fan) * 0.45f
                    drawPath(page, color = gold.copy(alpha = alpha), style = Stroke(1.3.dp.toPx(), cap = StrokeCap.Round))
                    drawPath(pageR, color = mid.copy(alpha = alpha), style = Stroke(1.3.dp.toPx(), cap = StrokeCap.Round))
                }
            }

            DepartmentMotif.ACOUSTIC_SPHERES -> {
                // Rippling liquid-gold concentric soundwaves
                repeat(4) { i ->
                    val prog = ((phase / (2f * PI.toFloat())) + i * 0.25f) % 1f
                    val r = 18.dp.toPx() + prog * (size.minDimension * 0.34f)
                    drawCircle(
                        color = gold.copy(alpha = (1f - prog) * 0.65f),
                        radius = r,
                        center = Offset(cx, cy),
                        style = Stroke(width = 1.6.dp.toPx()),
                    )
                }
                drawCircle(
                    brush = Brush.radialGradient(listOf(gold.copy(alpha = 0.85f), glow.copy(alpha = 0.1f))),
                    radius = 16.dp.toPx(),
                    center = Offset(cx, cy),
                )
            }

            DepartmentMotif.GALLERY_ORBIT -> {
                // Orbiting prismatic gallery frames
                val rx = size.minDimension * 0.30f
                val ry = size.minDimension * 0.14f
                repeat(5) { i ->
                    val angle = phase + i * (2f * PI.toFloat() / 5f)
                    val px = cx + cos(angle) * rx
                    val py = cy + sin(angle) * ry
                    drawRoundRect(
                        color = gold.copy(alpha = 0.35f + ((sin(angle) + 1f) * 0.28f)),
                        topLeft = Offset(px - 16.dp.toPx(), py - 22.dp.toPx()),
                        size = Size(32.dp.toPx(), 44.dp.toPx()),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                        style = Stroke(width = 1.5.dp.toPx()),
                    )
                }
            }
        }
    }
}
