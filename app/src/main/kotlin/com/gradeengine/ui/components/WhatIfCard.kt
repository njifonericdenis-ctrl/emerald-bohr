package com.gradeengine.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gradeengine.engine.WhatIfAnalyzer
import com.gradeengine.ui.screens.GlassTextField

/**
 * Expandable glass card that exposes the WhatIfAnalyzer to the user.
 *
 * When collapsed it shows a single tap-to-expand row.
 * When expanded it reveals three input fields + a result banner.
 */
@Composable
fun WhatIfCard(
    modifier: Modifier = Modifier,
    blurRadius: androidx.compose.ui.unit.Dp = 20.dp,
    onCalculate: (targetGrade: Double, upcomingWeightPct: Double, upcomingTotalPts: Double) -> Unit,
    whatIfResult: WhatIfAnalyzer.WhatIfResult?,
    onClear: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var targetText by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("") }
    var totalPtsText by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    GlassCard(modifier = modifier.fillMaxWidth(), blurRadius = blurRadius) {
        Column(modifier = Modifier.fillMaxWidth()) {

            // ── Header row (always visible) ───────────────────────────────────
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        expanded = !expanded
                        // clear result when collapsing
                        if (!expanded) { onClear(); localError = null }
                    }
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.TrendingUp,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.padding(end = 8.dp).size(20.dp)
                        )
                        Text(
                            text = "What-If Calculator",
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White
                        )
                    }
                    Text(
                        text = "Find the score you need to hit your target",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp
                                  else Icons.Default.KeyboardArrowDown,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = Color.White.copy(alpha = 0.7f)
                )
            }

            // ── Expandable body ───────────────────────────────────────────────
            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically(),
                exit = shrinkVertically()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    GlassTextField(
                        value = targetText,
                        onValueChange = { targetText = it; localError = null },
                        label = "Target Final Grade (%)",
                        placeholder = "e.g. 90",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    GlassTextField(
                        value = weightText,
                        onValueChange = { weightText = it; localError = null },
                        label = "Upcoming Category Weight (%)",
                        placeholder = "e.g. 30  (weight of that category)",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )
                    GlassTextField(
                        value = totalPtsText,
                        onValueChange = { totalPtsText = it; localError = null },
                        label = "Assignment Total Points",
                        placeholder = "e.g. 100",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )

                    if (localError != null) {
                        Text(
                            text = localError!!,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val tg = targetText.toDoubleOrNull()
                            val wt = weightText.toDoubleOrNull()
                            val tp = totalPtsText.toDoubleOrNull()
                            when {
                                tg == null || tg <= 0 || tg > 100 ->
                                    localError = "Target grade must be between 1 and 100."
                                wt == null || wt <= 0 || wt > 100 ->
                                    localError = "Category weight must be between 1 and 100."
                                tp == null || tp <= 0 ->
                                    localError = "Total points must be greater than 0."
                                else -> onCalculate(tg, wt, tp)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White.copy(alpha = 0.18f)
                        )
                    ) {
                        Text("Calculate", color = Color.White)
                    }

                    // ── Result banner ─────────────────────────────────────────
                    whatIfResult?.let { result ->
                        Spacer(Modifier.height(4.dp))
                        WhatIfResultBanner(result)
                    }
                }
            }
        }
    }
}

@Composable
private fun WhatIfResultBanner(result: WhatIfAnalyzer.WhatIfResult) {
    val display = when (result) {
        is WhatIfAnalyzer.WhatIfResult.Achievable -> ResultDisplay(
            icon = Icons.Default.CheckCircle,
            headline = "You need ${String.format(java.util.Locale.US, "%.1f", result.requiredPercentage)}%",
            detail = "Score that percentage on the upcoming assignment to hit your target.",
            color = Color(0xFF00E5A0)
        )
        is WhatIfAnalyzer.WhatIfResult.Impossible -> ResultDisplay(
            icon = Icons.Default.Cancel,
            headline = "Target not reachable",
            detail = result.message,
            color = Color(0xFFFF5252)
        )
        WhatIfAnalyzer.WhatIfResult.Insufficient -> ResultDisplay(
            icon = Icons.Default.Warning,
            headline = "Not enough data",
            detail = "Add assignments to your categories first.",
            color = Color(0xFFFFAB40)
        )
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(
                imageVector = display.icon,
                contentDescription = null,
                tint = display.color,
                modifier = Modifier.padding(end = 6.dp).size(20.dp)
            )
            Text(
                text = display.headline,
                style = MaterialTheme.typography.titleMedium,
                color = display.color
            )
        }
        Spacer(Modifier.height(4.dp))
        Text(
            text = display.detail,
            style = MaterialTheme.typography.bodySmall,
            color = Color.White.copy(alpha = 0.65f)
        )
    }
}

private data class ResultDisplay(
    val icon: ImageVector,
    val headline: String,
    val detail: String,
    val color: Color
)
