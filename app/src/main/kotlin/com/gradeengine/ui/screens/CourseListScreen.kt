package com.gradeengine.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LibraryBooks
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gradeengine.ui.components.AnimatedBackground
import com.gradeengine.ui.components.GlassCard
import com.gradeengine.ui.theme.GradePaletteA
import com.gradeengine.ui.viewmodel.CourseListViewModel
import com.gradeengine.ui.viewmodel.GradeViewModel

/**
 * Entry screen — shows all saved courses and lets the user create new ones.
 * Tapping a course loads it into [GradeViewModel] and navigates to the Dashboard.
 */
@Composable
fun CourseListScreen(
    courseListViewModel: CourseListViewModel,
    gradeViewModel: GradeViewModel,
    onOpenCourse: () -> Unit
) {
    val courses by courseListViewModel.courseNames.collectAsState()

    var showNewCourseDialog by remember { mutableStateOf(false) }
    var deleteTarget by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        AnimatedBackground(modifier = Modifier.fillMaxSize(), palette = GradePaletteA)

        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header
            item {
                Column(modifier = Modifier.padding(top = 56.dp, bottom = 8.dp)) {
                    Text(
                        text = "Grade",
                        style = MaterialTheme.typography.headlineMedium,
                        color = Color.White
                    )
                    Text(
                        text = "${courses.size} course${if (courses.size == 1) "" else "s"}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.5f)
                    )
                }
            }

            // Empty state
            if (courses.isEmpty()) {
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(
                            modifier = Modifier.fillMaxWidth().padding(16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                Icons.Default.LibraryBooks, 
                                contentDescription = null, 
                                tint = Color.White.copy(alpha = 0.8f),
                                modifier = Modifier.size(64.dp)
                            )
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "No courses yet",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                "Tap + to add your first course",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }

            // Course tiles
            items(courses) { courseName ->
                GlassCard(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        // Course name — tapping opens it
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .padding(end = 8.dp)
                        ) {
                            Text(
                                text = courseName,
                                style = MaterialTheme.typography.titleLarge,
                                color = Color.White
                            )
                            Text(
                                text = "Tap to open →",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.4f)
                            )
                        }

                        // Open button
                        androidx.compose.material3.FilledTonalButton(
                            onClick = {
                                gradeViewModel.loadCourse(courseListViewModel.filePathFor(courseName))
                                onOpenCourse()
                            },
                            colors = androidx.compose.material3.ButtonDefaults.filledTonalButtonColors(
                                containerColor = Color.White.copy(alpha = 0.15f),
                                contentColor = Color.White
                            )
                        ) {
                            Text("Open")
                        }

                        // Delete button
                        IconButton(
                            onClick = { deleteTarget = courseName },
                            modifier = Modifier.size(36.dp)
                        ) {
                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Delete $courseName",
                                tint = Color.White.copy(alpha = 0.45f)
                            )
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(88.dp)) }
        }

        // FAB — Add new course
        FloatingActionButton(
            onClick = { showNewCourseDialog = true },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(24.dp),
            containerColor = GradePaletteA.accent,
            contentColor = Color(0xFF060812),
            shape = CircleShape
        ) {
            Icon(Icons.Default.Add, contentDescription = "New course")
        }
    }

    // ── New Course Dialog ─────────────────────────────────────────────────────
    if (showNewCourseDialog) {
        var newName by remember { mutableStateOf("") }
        var error by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showNewCourseDialog = false; newName = ""; error = null },
            title = { Text("New Course", color = Color.White) },
            text = {
                Column {
                    GlassTextField(
                        value = newName,
                        onValueChange = { newName = it; error = null },
                        label = "Course Name",
                        placeholder = "e.g. Calculus II"
                    )
                    if (error != null) {
                        Spacer(Modifier.height(8.dp))
                        Text(error!!, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    when {
                        newName.isBlank() -> error = "Name cannot be empty."
                        !courseListViewModel.createCourse(newName) -> error = "A course with that name already exists."
                        else -> {
                            showNewCourseDialog = false
                            newName = ""
                            error = null
                        }
                    }
                }) { Text("Create", color = GradePaletteA.accent) }
            },
            dismissButton = {
                TextButton(onClick = { showNewCourseDialog = false; newName = ""; error = null }) {
                    Text("Cancel", color = Color.White.copy(alpha = 0.6f))
                }
            },
            containerColor = Color(0xFF111827)
        )
    }

    // ── Delete Confirmation Dialog ────────────────────────────────────────────
    deleteTarget?.let { name ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Delete \"$name\"?", color = Color.White) },
            text = { Text("This cannot be undone.", color = Color.White.copy(alpha = 0.7f)) },
            confirmButton = {
                TextButton(onClick = {
                    courseListViewModel.deleteCourse(name)
                    deleteTarget = null
                }) { Text("Delete", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Cancel", color = Color.White.copy(alpha = 0.6f))
                }
            },
            containerColor = Color(0xFF111827)
        )
    }
}
