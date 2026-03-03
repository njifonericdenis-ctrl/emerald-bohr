package com.gradeengine.model

import kotlinx.serialization.Serializable

/**
 * Represents a single point in time recording the user's overall grade.
 */
@Serializable
data class GradeSnapshot(
    val timestampMs: Long,
    val gradePercentage: Double
)

/**
 * Top-level container representing a single course.
 *
 * @param name       Course name identifier.
 * @param categories All grading categories for this course.
 * @param gpaScale   Target GPA scale: "4.0" or "5.0".
 * @param history    Time-series record of the course grade.
 */
@Serializable
data class Course(
    val name: String,
    val categories: List<Category> = emptyList(),
    val gpaScale: String = "4.0",
    val history: List<GradeSnapshot> = emptyList()
) {
    /** Flat list of every assignment across all categories. */
    val allAssignments: List<Assignment>
        get() = categories.flatMap { it.assignments }
}
