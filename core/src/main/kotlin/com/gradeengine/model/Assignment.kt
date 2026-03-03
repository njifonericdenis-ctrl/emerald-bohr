package com.gradeengine.model

import kotlinx.serialization.Serializable

/**
 * Represents a single graded item within a category.
 *
 * @param name        Display name of the assignment (e.g. "Midterm Exam").
 * @param score       Points the student earned (must be ≥ 0 and ≤ totalPoints).
 * @param totalPoints Maximum possible points for this assignment (must be > 0).
 */
@Serializable
data class Assignment(
    val name: String,
    val score: Double,
    val totalPoints: Double
) {
    /** Percentage score for this assignment (0.0–100.0). */
    val percentage: Double
        get() = if (totalPoints > 0.0) (score / totalPoints) * 100.0 else 0.0
}
