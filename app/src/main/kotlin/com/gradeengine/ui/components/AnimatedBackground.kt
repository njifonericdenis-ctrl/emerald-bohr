package com.gradeengine.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.InfiniteTransition
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.gradeengine.ui.theme.GradePalette

/**
 * Three slowly pulsing/drifting radial-gradient "orbs" in the background.
 *
 * Each orb has a different duration and amplitude so they never sync up, creating
 * an organic shimmer effect that makes the glass cards above them "tint" dynamically.
 *
 * The orb colors come from the active [GradePalette], driven by the student's grade.
 */
@Composable
fun AnimatedBackground(
    modifier: Modifier = Modifier,
    palette: GradePalette
) {
    val transition: InfiniteTransition = rememberInfiniteTransition(label = "orbs")

    // Orb 1 — slow drift, top-left area
    val orb1Y by transition.animateFloat(
        initialValue = 0f, targetValue = 1f, label = "orb1Y",
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 8000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val orb1Scale by transition.animateFloat(
        initialValue = 0.85f, targetValue = 1.15f, label = "orb1Scale",
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Orb 2 — medium drift, center-right
    val orb2X by transition.animateFloat(
        initialValue = 0f, targetValue = 1f, label = "orb2X",
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 10000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )
    val orb2Scale by transition.animateFloat(
        initialValue = 1.0f, targetValue = 1.3f, label = "orb2Scale",
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 7500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    // Orb 3 — faster pulse, bottom
    val orb3Scale by transition.animateFloat(
        initialValue = 0.7f, targetValue = 1.1f, label = "orb3Scale",
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 5000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        )
    )

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // ── Orb 1 ──
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.orb1.copy(alpha = 0.55f), Color.Transparent),
                center = Offset(x = w * 0.20f, y = h * (0.15f + orb1Y * 0.15f)),
                radius = w * 0.55f * orb1Scale
            ),
            center = Offset(x = w * 0.20f, y = h * (0.15f + orb1Y * 0.15f)),
            radius = w * 0.55f * orb1Scale
        )

        // ── Orb 2 ──
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.orb2.copy(alpha = 0.45f), Color.Transparent),
                center = Offset(x = w * (0.65f + orb2X * 0.10f), y = h * 0.40f),
                radius = w * 0.50f * orb2Scale
            ),
            center = Offset(x = w * (0.65f + orb2X * 0.10f), y = h * 0.40f),
            radius = w * 0.50f * orb2Scale
        )

        // ── Orb 3 ──
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(palette.orb3.copy(alpha = 0.35f), Color.Transparent),
                center = Offset(x = w * 0.50f, y = h * 0.80f),
                radius = w * 0.45f * orb3Scale
            ),
            center = Offset(x = w * 0.50f, y = h * 0.80f),
            radius = w * 0.45f * orb3Scale
        )
    }
}
