package com.gradeengine.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.gradeengine.model.GradeSnapshot

/**
 * A sleek minimal line chart drawing the history of the student's grade.
 */
@Composable
fun GradeTrendChart(
    history: List<GradeSnapshot>,
    modifier: Modifier = Modifier,
    lineColor: Color = Color.White
) {
    if (history.size < 2) return // Need at least two data points to draw a line

    Column(modifier = modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            text = "Grade Trend",
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold),
            color = Color.White,
            modifier = Modifier.padding(horizontal = 4.dp)
        )

        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
        ) {
            val width = size.width
            val height = size.height

            // Scale calculations
            val minGrade = history.minOf { it.gradePercentage }.coerceAtMost(80.0)
            val maxGrade = history.maxOf { it.gradePercentage }.coerceAtLeast(100.0)
            val gradeRange = (maxGrade - minGrade).coerceAtLeast(1.0) // Prevent div by zero

            val startTime = history.first().timestampMs
            val endTime = history.last().timestampMs
            val timeRange = (endTime - startTime).coerceAtLeast(1)

            val path = Path()
            history.forEachIndexed { index, snapshot ->
                // X maps from time (0 to width)
                val x = if (timeRange <= 1L) {
                    // Only one point logically (or all same timestamp), space evenly
                    (width / (history.size - 1)) * index
                } else {
                    ((snapshot.timestampMs - startTime).toFloat() / timeRange.toFloat()) * width
                }

                // Y maps from grade bounds (height to 0 = bottom to top)
                val y = height - (((snapshot.gradePercentage - minGrade).toFloat() / gradeRange.toFloat()) * height)

                if (index == 0) {
                    path.moveTo(x, y)
                } else {
                    path.lineTo(x, y)
                }
            }

            drawPath(
                path = path,
                color = lineColor.copy(alpha = 0.8f),
                style = Stroke(
                    width = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                    join = StrokeJoin.Round
                )
            )

            // Draw a subtle baseline
            drawLine(
                color = Color.White.copy(alpha = 0.2f),
                start = Offset(0f, height),
                end = Offset(width, height),
                strokeWidth = 1.dp.toPx()
            )
        }
    }
}
