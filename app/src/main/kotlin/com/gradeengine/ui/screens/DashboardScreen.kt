package com.gradeengine.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SmallFloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gradeengine.model.CalculationResult
import com.gradeengine.ui.components.AnimatedBackground
import com.gradeengine.ui.components.AssignmentTile
import com.gradeengine.ui.components.GlassCard
import com.gradeengine.ui.components.GradeArcIndicator
import com.gradeengine.ui.components.GradeTrendChart
import com.gradeengine.ui.components.WhatIfCard
import com.gradeengine.ui.theme.LocalGradePalette
import com.gradeengine.ui.theme.paletteForGrade
import com.gradeengine.ui.viewmodel.GradeViewModel

@Composable
fun DashboardScreen(
    viewModel: GradeViewModel,
    onAddCategory: () -> Unit,
    onAddAssignment: (Int) -> Unit,
    onSettings: () -> Unit,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val result = state.calculationResult

    // Grade-aware palette for this frame
    val currentPct = (result as? CalculationResult.Success)?.gradePercentage ?: 50.0
    val targetPalette = paletteForGrade(currentPct)

    // Animate background color shifts
    val animOrb1 by animateColorAsState(targetPalette.orb1, tween(1500), label = "orb1Color")
    val animOrb2 by animateColorAsState(targetPalette.orb2, tween(1500), label = "orb2Color")
    val animOrb3 by animateColorAsState(targetPalette.orb3, tween(1500), label = "orb3Color")
    val animAccent by animateColorAsState(targetPalette.accent, tween(1500), label = "accentColor")

    val livePalette = targetPalette.copy(
        orb1 = animOrb1, orb2 = animOrb2, orb3 = animOrb3, accent = animAccent
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        // ── Layer 1: Animated Orb Background ──────────────────────────────────
        AnimatedBackground(
            modifier = Modifier.fillMaxSize(),
            palette = livePalette
        )

        // ── Layer 2: Content ───────────────────────────────────────────────────
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header row
            item {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 52.dp, bottom = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Grade",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White
                        )
                        Text(
                            text = state.course.name,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.55f)
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to courses", tint = Color.White.copy(alpha = 0.75f))
                        }
                        IconButton(onClick = onSettings) {
                            Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.White.copy(alpha = 0.75f))
                        }
                    }
                }
            }

            // ── Main Grade Card (60 % width) ─────────────────────────────────
            item {
                GlassCard(
                    modifier = Modifier.fillMaxWidth(0.95f),
                    blurRadius = state.blurRadius.dp
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        when (result) {
                            is CalculationResult.Success -> {
                                GradeArcIndicator(
                                    percentage = result.gradePercentage,
                                    letter = result.letterGrade,
                                    size = 190.dp
                                )
                                Spacer(Modifier.height(12.dp))
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    StatChip(label = "GPA (${state.course.gpaScale})", value = "%.2f".format(result.gpa))
                                    StatChip(label = "Grade", value = "${"%.1f".format(result.gradePercentage)}%")
                                    StatChip(label = "Letter", value = result.letterGrade)
                                }
                            }
                            is CalculationResult.Pending -> {
                                GradeArcIndicator(percentage = 0.0, letter = "—", size = 190.dp)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    text = "Add assignments to see your grade",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.5f)
                                )
                            }
                            is CalculationResult.Error -> {
                                Text(
                                    text = "⚠ ${result.message}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            }

            // ── Grade Trend Line Chart (only shows if 2+ data points) ───────
            if (state.course.history.size >= 2) {
                item {
                    GlassCard(blurRadius = state.blurRadius.dp, modifier = Modifier.fillMaxWidth()) {
                        GradeTrendChart(
                            history = state.course.history,
                            lineColor = livePalette.accent,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }
                }
            }

            // ── What-If Calculator Card ───────────────────────────────────────
            item {
                WhatIfCard(
                    blurRadius = state.blurRadius.dp,
                    onCalculate = { tg, wt, tp ->
                        viewModel.runWhatIf(tg, wt, tp)
                    },
                    whatIfResult = state.whatIfResult,
                    onClear = { viewModel.clearWhatIf() }
                )
            }

            // ── Categories + Assignments ──────────────────────────────────────
            itemsIndexed(state.course.categories) { catIdx, category ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    blurRadius = (state.blurRadius * 0.6f).dp,
                    alpha = 0.08f
                ) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(
                                    text = category.name,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color.White
                                )
                                Text(
                                    text = "${"%.0f".format(category.weight * 100)}% of grade" +
                                        category.averagePercentage?.let { " · ${"%.1f".format(it)}% avg" }.orEmpty(),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Color.White.copy(alpha = 0.55f)
                                )
                            }
                            SmallFloatingActionButton(
                                onClick = { onAddAssignment(catIdx) },
                                containerColor = Color.White.copy(alpha = 0.12f),
                                contentColor = Color.White,
                                elevation = FloatingActionButtonDefaults.elevation(0.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = "Add assignment")
                            }
                        }

                        if (category.assignments.isNotEmpty()) {
                            Spacer(Modifier.height(10.dp))
                            category.assignments.forEachIndexed { aIdx, assignment ->
                                AssignmentTile(
                                    assignment = assignment,
                                    onDelete = { viewModel.removeAssignment(catIdx, aIdx) }
                                )
                                if (aIdx < category.assignments.lastIndex) Spacer(Modifier.height(8.dp))
                            }
                        }
                    }
                }
            }

            // Bottom padding for FAB
            item { Spacer(Modifier.height(88.dp)) }
        }

        // ── FAB: Add Category ─────────────────────────────────────────────────
        FloatingActionButton(
            onClick = onAddCategory,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = livePalette.accent,
            contentColor = Color(0xFF060812),
            shape = CircleShape
        ) {
            Icon(Icons.Default.Add, contentDescription = "Add category")
        }
    }
}

@Composable
private fun StatChip(label: String, value: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = value, style = MaterialTheme.typography.titleLarge, color = Color.White)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.55f))
    }
}
