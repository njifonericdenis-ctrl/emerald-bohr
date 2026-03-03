package com.gradeengine.engine

import com.gradeengine.model.Assignment
import com.gradeengine.model.CalculationResult
import com.gradeengine.model.Course

/**
 * Core calculation engine. All functions are pure (no side-effects) and
 * delegate error / pending states through [CalculationResult].
 */
object GradeCalculator {

    /**
     * Calculates the weighted mean grade across all categories in a [Course].
     *
     * Formula:  Grade = Σ (categoryAverage_i × weight_i)
     *
     * If no category has any assignments yet → [CalculationResult.Pending].
     * If categories are present but weights are invalid → [CalculationResult.Error].
     */
    fun calculateWeightedGrade(course: Course): CalculationResult {
        if (course.categories.isEmpty()) return CalculationResult.Pending

        // Validate weights before computing
        InputValidator.validateWeights(course.categories)?.let { return it }

        // Categories with assignments contribute; empty categories are skipped
        // (their weight is excluded and the remaining weights are re-normalised)
        val populated = course.categories.filter { it.assignments.isNotEmpty() }
        if (populated.isEmpty()) return CalculationResult.Pending

        val populatedWeightSum = populated.sumOf { it.weight }
        val weightedSum = populated.sumOf { category ->
            (category.averagePercentage ?: 0.0) * category.weight
        }

        // Re-normalise: divide by how much weight is actually represented
        val grade = weightedSum / populatedWeightSum

        val letter = GpaConverter.toLetter(grade)
        val gpa = GpaConverter.toGpa(grade, course.gpaScale)
        return CalculationResult.Success(grade, letter, gpa)
    }

    /**
     * Simple point-based calculation: total earned ÷ total possible × 100.
     *
     * Used as an alternative when no category weights are defined.
     */
    fun calculatePointBased(assignments: List<Assignment>): CalculationResult {
        if (assignments.isEmpty()) return CalculationResult.Pending

        val totalEarned = assignments.sumOf { it.score }
        val totalPossible = assignments.sumOf { it.totalPoints }

        if (totalPossible <= 0.0) {
            return CalculationResult.Error("Total possible points must be greater than 0.")
        }

        val grade = (totalEarned / totalPossible) * 100.0
        val letter = GpaConverter.toLetter(grade)
        val gpa = GpaConverter.toGpa(grade, "4.0")
        return CalculationResult.Success(grade, letter, gpa)
    }
}
