package com.gradeengine.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gradeengine.ui.components.AnimatedBackground
import com.gradeengine.ui.components.GlassCard
import com.gradeengine.ui.theme.GradePaletteC
import com.gradeengine.ui.viewmodel.GradeViewModel
import kotlin.math.roundToInt

@Composable
fun SettingsScreen(
    viewModel: GradeViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AnimatedBackground(modifier = Modifier.fillMaxSize(), palette = GradePaletteC)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp)
        ) {
            Spacer(Modifier.height(52.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(Modifier.width(8.dp))
                Text("Settings", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            }

            Spacer(Modifier.height(24.dp))

            // ── Blur Intensity ────────────────────────────────────────────────
            GlassCard(modifier = Modifier.fillMaxWidth(), blurRadius = state.blurRadius.dp) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Frost Blur Intensity", style = MaterialTheme.typography.titleMedium, color = Color.White)
                        Text("${state.blurRadius.roundToInt()} dp", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.6f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Slider(
                        value = state.blurRadius,
                        onValueChange = { viewModel.setBlurRadius(it) },
                        valueRange = 0f..30f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = Color.White.copy(alpha = 0.6f),
                            inactiveTrackColor = Color.White.copy(alpha = 0.15f)
                        )
                    )
                    Text(
                        text = "Note: blur requires Android 12+ (API 31). Uses solid glass on older devices.",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White.copy(alpha = 0.4f)
                    )
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── GPA Scale ─────────────────────────────────────────────────────
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("GPA Scale", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Spacer(Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        listOf("4.0", "5.0").forEach { scale ->
                            val selected = state.course.gpaScale == scale
                            FilterChip(
                                selected = selected,
                                onClick = { viewModel.setGpaScale(scale) },
                                label = { Text("$scale Scale", color = if (selected) Color(0xFF060812) else Color.White) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color.White,
                                    containerColor = Color.White.copy(alpha = 0.12f)
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = Color.White.copy(alpha = 0.25f),
                                    selectedBorderColor = Color.Transparent
                                )
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            // ── Course Name ───────────────────────────────────────────────────
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                var courseName by remember(state.course.name) { mutableStateOf(state.course.name) }
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text("Course Name", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Spacer(Modifier.height(12.dp))
                    GlassTextField(
                        value = courseName,
                        onValueChange = { courseName = it; viewModel.setCourseName(it) },
                        label = "Course Name",
                        placeholder = "e.g. Calculus II"
                    )
                }
            }
        }
    }
}
