package com.gradeengine.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.gradeengine.ui.theme.LocalGradePalette

/**
 * Animated circular arc showing the student's current grade percentage.
 *
 * The arc sweeps from empty to the target value with a spring-like ease,
 * and its gradient color matches the active [GradePalette].
 *
 * @param percentage Grade value 0.0–100.0
 * @param letter     Letter grade string (e.g. "B+")
 * @param size       Overall composable diameter
 */
@Composable
fun GradeArcIndicator(
    percentage: Double,
    letter: String,
    modifier: Modifier = Modifier,
    size: Dp = 180.dp
) {
    val palette = LocalGradePalette.current

    // Animate sweep angle (0 → target)
    var targetSweep by remember { mutableFloatStateOf(0f) }
    LaunchedEffect(percentage) { targetSweep = (percentage / 100f * 300f).toFloat() }

    val animatedSweep by animateFloatAsState(
        targetValue = targetSweep,
        animationSpec = tween(durationMillis = 1200, easing = FastOutSlowInEasing),
        label = "arc"
    )

    Box(modifier = modifier.size(size), contentAlignment = Alignment.Center) {
        Canvas(modifier = Modifier.size(size)) {
            val strokeWidth = 14.dp.toPx()
            val inset = strokeWidth / 2
            val arcSize = androidx.compose.ui.geometry.Size(
                this.size.width - strokeWidth,
                this.size.height - strokeWidth
            )

            // Track (background arc)
            drawArc(
                color = Color.White.copy(alpha = 0.08f),
                startAngle = 120f,
                sweepAngle = 300f,
                useCenter = false,
                topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                size = arcSize,
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // Filled arc with gradient
            if (animatedSweep > 0f) {
                drawArc(
                    brush = Brush.sweepGradient(
                        colors = listOf(palette.orb2, palette.accent, palette.orb1),
                    ),
                    startAngle = 120f,
                    sweepAngle = animatedSweep,
                    useCenter = false,
                    topLeft = androidx.compose.ui.geometry.Offset(inset, inset),
                    size = arcSize,
                    style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
                )
            }
        }

        // Center label
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(
                text = letter,
                style = MaterialTheme.typography.displayMedium.copy(
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    fontSize = 40.sp
                )
            )
            Text(
                text = "${"%.1f".format(percentage)}%",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = Color.White.copy(alpha = 0.75f)
                )
            )
        }
    }
}
