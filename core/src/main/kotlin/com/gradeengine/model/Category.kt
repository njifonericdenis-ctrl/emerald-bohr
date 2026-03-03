package com.gradeengine.model

import kotlinx.serialization.Serializable

/**
 * A grading category (e.g. "Exams") with its contribution weight in the final grade.
 *
 * @param name        Human-readable name shown in the UI.
 * @param weight      Fraction of the final grade (0.0–1.0). E.g. 0.50 = 50 %.
 * @param assignments Graded items belonging to this category.
 */
@Serializable
data class Category(
    val name: String,
    val weight: Double,
    val assignments: List<Assignment> = emptyList()
) {
    /**
     * Average percentage earned across all assignments in this category.
     * Returns null if there are no assignments yet (Pending state).
     */
    val averagePercentage: Double?
        get() = if (assignments.isEmpty()) null
                else assignments.sumOf { it.percentage } / assignments.size

    /** Weighted contribution of this category to the final grade (0.0–100.0). */
    val weightedContribution: Double?
        get() = averagePercentage?.let { it * weight }
}
