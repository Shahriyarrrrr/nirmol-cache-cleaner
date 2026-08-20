package com.shahriyar.nirmol.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.shahriyar.nirmol.ui.theme.Amber
import com.shahriyar.nirmol.ui.theme.Faint
import com.shahriyar.nirmol.ui.theme.Muted
import com.shahriyar.nirmol.ui.theme.SlateEdge
import com.shahriyar.nirmol.ui.theme.Teal
import kotlin.math.cos
import kotlin.math.sin

private const val START_ANGLE = 138f
private const val SWEEP_TOTAL = 264f
private const val TICKS = 56

/**
 * The one bold element in the app. A 264-degree instrument dial where the arc is
 * total capacity, teal is space in use, and the amber segment at the leading edge
 * of that teal is the slice a clean would hand back. Reading it takes no legend.
 */
@Composable
fun StorageDial(
    usedFraction: Float,
    reclaimFraction: Float,
    scanning: Boolean,
    value: String,
    unit: String,
    caption: String,
    modifier: Modifier = Modifier
) {
    val used by animateFloatAsState(
        targetValue = usedFraction.coerceIn(0f, 1f),
        animationSpec = tween(900, easing = FastOutSlowInEasing),
        label = "used"
    )
    val reclaim by animateFloatAsState(
        targetValue = reclaimFraction.coerceIn(0f, used),
        animationSpec = tween(700, easing = FastOutSlowInEasing),
        label = "reclaim"
    )

    val transition = rememberInfiniteTransition(label = "dial")
    val sweepAngle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2400, easing = LinearEasing)),
        label = "sweep"
    )
    val pulse by transition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse"
    )

    Box(
        modifier = modifier.aspectRatio(1f),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize().padding(12.dp)) {
            val stroke = size.minDimension * 0.075f
            val inset = stroke / 2f + size.minDimension * 0.06f
            val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
            val topLeft = Offset(inset, inset)
            val radius = arcSize.minDimension / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            // Ambient glow, scaled by how much there is to reclaim.
            if (reclaim > 0f || scanning) {
                val glow = if (scanning) pulse * 0.5f else (0.2f + reclaim * 2.2f).coerceAtMost(0.55f)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Amber.copy(alpha = glow * 0.28f), Color.Transparent),
                        center = center,
                        radius = radius * 1.15f
                    ),
                    radius = radius * 1.15f,
                    center = center
                )
            }

            // Capacity track.
            drawArc(
                color = SlateEdge,
                startAngle = START_ANGLE,
                sweepAngle = SWEEP_TOTAL,
                useCenter = false,
                topLeft = topLeft,
                size = arcSize,
                style = Stroke(width = stroke, cap = StrokeCap.Round)
            )

            // Space in use.
            if (used > 0f) {
                drawArc(
                    color = Teal.copy(alpha = 0.85f),
                    startAngle = START_ANGLE,
                    sweepAngle = SWEEP_TOTAL * used,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }

            // Reclaimable slice, parked at the leading edge of what is in use.
            if (reclaim > 0f) {
                val reclaimSweep = (SWEEP_TOTAL * reclaim).coerceAtLeast(3f)
                drawArc(
                    color = Amber,
                    startAngle = START_ANGLE + SWEEP_TOTAL * used - reclaimSweep,
                    sweepAngle = reclaimSweep,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(width = stroke, cap = StrokeCap.Round)
                )
            }

            // Radar pass while scanning.
            if (scanning) {
                rotate(sweepAngle, center) {
                    drawArc(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                Color.Transparent,
                                Amber.copy(alpha = 0.0f),
                                Amber.copy(alpha = 0.75f)
                            ),
                            center = center
                        ),
                        startAngle = 0f,
                        sweepAngle = 66f,
                        useCenter = false,
                        topLeft = topLeft,
                        size = arcSize,
                        style = Stroke(width = stroke * 0.7f, cap = StrokeCap.Round)
                    )
                }
            }

            // Tick ring: a graduated scale, brighter across the used portion.
            val tickOuter = radius - stroke * 0.95f
            val tickInner = tickOuter - size.minDimension * 0.035f
            for (i in 0..TICKS) {
                val progress = i.toFloat() / TICKS
                val angleDeg = START_ANGLE + SWEEP_TOTAL * progress
                val rad = Math.toRadians(angleDeg.toDouble())
                val cosA = cos(rad).toFloat()
                val sinA = sin(rad).toFloat()
                val major = i % 7 == 0
                val lit = progress <= used
                drawLine(
                    color = when {
                        lit && major -> Teal.copy(alpha = 0.9f)
                        lit -> Teal.copy(alpha = 0.4f)
                        major -> Faint
                        else -> Faint.copy(alpha = 0.35f)
                    },
                    start = Offset(center.x + cosA * tickInner, center.y + sinA * tickInner),
                    end = Offset(center.x + cosA * tickOuter, center.y + sinA * tickOuter),
                    strokeWidth = if (major) 2.4f else 1.2f,
                    cap = StrokeCap.Round
                )
            }
        }

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text = value,
                    style = MaterialTheme.typography.displayLarge,
                    color = if (reclaim > 0f || scanning) Amber else MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = unit,
                    style = MaterialTheme.typography.headlineMedium.copy(fontSize = 20.sp),
                    color = Muted,
                    modifier = Modifier.padding(start = 6.dp, bottom = 8.dp)
                )
            }
            Text(
                text = caption.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = Muted,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(top = 2.dp, start = 24.dp, end = 24.dp)
            )
        }
    }
}
