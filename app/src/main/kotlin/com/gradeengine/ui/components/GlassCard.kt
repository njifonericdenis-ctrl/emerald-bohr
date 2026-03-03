package com.gradeengine.ui.components

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

/**
 * Production-ready glassmorphism card — TWO-LAYER approach.
 *
 * The key fix: blur is applied ONLY to the background layer, NOT to the content.
 * Applying Modifier.blur() to a Box that contains children composites them to near-zero
 * alpha over time, causing the black screen bug.
 *
 * Layer 1 (bottom, blurred): The frosted white background.
 * Layer 2 (top, unblurred):  The border stroke + all child content.
 *
 * @param blurRadius   Frost intensity in dp. Pass 0.dp to disable blur.
 * @param cornerRadius Corner radius; defaults to 24.dp per the spec.
 * @param alpha        Fill transparency (0.0–1.0); 0.12 by default.
 */
@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    blurRadius: Dp = 20.dp,
    cornerRadius: Dp = 24.dp,
    alpha: Float = 0.12f,
    content: @Composable () -> Unit
) {
    val shape = RoundedCornerShape(cornerRadius)
    val effectiveBlur = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) blurRadius else 0.dp

    Box(modifier = modifier.clip(shape)) {

        // ── Layer 1: Blurred frosted background (NO content here) ─────────────
        Box(
            modifier = Modifier
                .matchParentSize()
                .then(
                    if (effectiveBlur > 0.dp) Modifier.blur(effectiveBlur) else Modifier
                )
                .background(Color.White.copy(alpha = alpha))
        )

        // ── Layer 2: Glass border stroke ──────────────────────────────────────
        Box(
            modifier = Modifier
                .matchParentSize()
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0.30f),
                            Color.White.copy(alpha = 0.05f)
                        )
                    ),
                    shape = shape
                )
        )

        // ── Layer 3: Content — fully visible, never blurred ───────────────────
        Box(modifier = Modifier.padding(16.dp)) {
            content()
        }
    }
}
