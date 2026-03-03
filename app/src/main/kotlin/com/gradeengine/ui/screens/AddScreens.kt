package com.gradeengine.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.gradeengine.ui.components.AnimatedBackground
import com.gradeengine.ui.components.GlassCard
import com.gradeengine.ui.theme.GradePaletteB
import com.gradeengine.ui.viewmodel.GradeViewModel

@Composable
fun AddCategoryScreen(
    viewModel: GradeViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()

    var name by remember { mutableStateOf("") }
    var weightText by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AnimatedBackground(modifier = Modifier.fillMaxSize(), palette = GradePaletteB)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Spacer(Modifier.height(52.dp))

            // Back button + title
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(Modifier.width(8.dp))
                Text("Add Category", style = MaterialTheme.typography.headlineMedium, color = Color.White)
            }

            Spacer(Modifier.height(24.dp))

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {

                    GlassTextField(
                        value = name,
                        onValueChange = { name = it; localError = null },
                        label = "Category Name",
                        placeholder = "e.g. Exams"
                    )

                    GlassTextField(
                        value = weightText,
                        onValueChange = { weightText = it; localError = null },
                        label = "Weight (%)",
                        placeholder = "e.g. 50",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )

                    val errorMsg = localError ?: state.errorMessage
                    if (errorMsg != null) {
                        Text(text = errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val w = weightText.toDoubleOrNull()
                            if (name.isBlank()) { localError = "Category name cannot be empty."; return@Button }
                            if (w == null) { localError = "Enter a valid weight percentage."; return@Button }
                            val ok = viewModel.addCategory(name, w)
                            if (ok) onBack()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.18f))
                    ) {
                        Text("Add Category", color = Color.White)
                    }
                }
            }

            // Weight summary hint
            state.course.categories.takeIf { it.isNotEmpty() }?.let { cats ->
                Spacer(Modifier.height(16.dp))
                val usedPct = cats.sumOf { it.weight } * 100
                Text(
                    text = "Current total weight: ${"%.1f".format(usedPct)}% / 100%",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (usedPct > 100) MaterialTheme.colorScheme.error else Color.White.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
fun AddAssignmentScreen(
    viewModel: GradeViewModel,
    categoryIndex: Int,
    onBack: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    val category = state.course.categories.getOrNull(categoryIndex)

    var name by remember { mutableStateOf("") }
    var scoreText by remember { mutableStateOf("") }
    var totalText by remember { mutableStateOf("") }
    var localError by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AnimatedBackground(modifier = Modifier.fillMaxSize(), palette = GradePaletteB)

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp)
        ) {
            Spacer(Modifier.height(52.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back", tint = Color.White)
                }
                Spacer(Modifier.width(8.dp))
                Column {
                    Text("Add Assignment", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                    category?.let {
                        Text("in ${it.name}", style = MaterialTheme.typography.bodyMedium, color = Color.White.copy(alpha = 0.55f))
                    }
                }
            }

            Spacer(Modifier.height(24.dp))

            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(16.dp)) {

                    GlassTextField(
                        value = name,
                        onValueChange = { name = it; localError = null },
                        label = "Assignment Name",
                        placeholder = "e.g. Midterm Exam"
                    )

                    GlassTextField(
                        value = scoreText,
                        onValueChange = { scoreText = it; localError = null },
                        label = "Score Earned",
                        placeholder = "e.g. 85",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )

                    GlassTextField(
                        value = totalText,
                        onValueChange = { totalText = it; localError = null },
                        label = "Total Points",
                        placeholder = "e.g. 100",
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )

                    val errorMsg = localError ?: state.errorMessage
                    if (errorMsg != null) {
                        Text(text = errorMsg, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }

                    Button(
                        modifier = Modifier.fillMaxWidth(),
                        onClick = {
                            val score = scoreText.toDoubleOrNull()
                            val total = totalText.toDoubleOrNull()
                            if (name.isBlank()) { localError = "Assignment name cannot be empty."; return@Button }
                            if (score == null) { localError = "Enter a valid score."; return@Button }
                            if (total == null) { localError = "Enter valid total points."; return@Button }
                            val ok = viewModel.addAssignment(categoryIndex, name, score, total)
                            if (ok) onBack()
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.18f))
                    ) {
                        Text("Add Assignment", color = Color.White)
                    }
                }
            }
        }
    }
}

/** Styled text field that matches the glass aesthetic. */
@Composable
fun GlassTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String = "",
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, color = Color.White.copy(alpha = 0.7f)) },
        placeholder = { Text(placeholder, color = Color.White.copy(alpha = 0.35f)) },
        singleLine = true,
        keyboardOptions = keyboardOptions,
        modifier = Modifier.fillMaxWidth(),
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color.White.copy(alpha = 0.5f),
            unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            cursorColor = Color.White
        )
    )
}
