package com.gradeengine.engine

import com.gradeengine.model.Assignment
import com.gradeengine.model.CalculationResult
import com.gradeengine.model.Category

private const val WEIGHT_SUM_TOLERANCE = 0.001

/**
 * Validates inputs before they reach the calculation engine.
 *
 * Every public function returns a [CalculationResult.Error] describing the
 * problem, or `null` when the input is valid — callers short-circuit on non-null.
 */
object InputValidator {

    /**
     * Checks that category weights sum to 1.0 (± [WEIGHT_SUM_TOLERANCE]).
     */
    fun validateWeights(categories: List<Category>): CalculationResult.Error? {
        if (categories.isEmpty()) return null // empty course is handled as Pending
        val sum = categories.sumOf { it.weight }
        return if (Math.abs(sum - 1.0) > WEIGHT_SUM_TOLERANCE) {
            CalculationResult.Error(
                "Category weights must sum to 100 % (1.0), but they sum to ${
                    "%.4f".format(sum)
                }."
            )
        } else null
    }

    /**
     * Checks that a single category weight is in range (0, 1].
     */
    fun validateCategoryWeight(weight: Double): CalculationResult.Error? =
        when {
            weight <= 0.0 -> CalculationResult.Error("Category weight must be greater than 0.")
            weight > 1.0  -> CalculationResult.Error("Category weight cannot exceed 1.0 (100 %).")
            else          -> null
        }

    /**
     * Checks that an assignment has valid, non-negative values and that the
     * score does not exceed totalPoints.
     */
    fun validateAssignment(assignment: Assignment): CalculationResult.Error? =
        when {
            assignment.totalPoints <= 0.0 ->
                CalculationResult.Error("Total points must be greater than 0.")
            assignment.score < 0.0 ->
                CalculationResult.Error("Score cannot be negative.")
            assignment.score > assignment.totalPoints ->
                CalculationResult.Error(
                    "Score (${assignment.score}) cannot exceed total points (${assignment.totalPoints})."
                )
            else -> null
        }

    /**
     * Validates raw score/totalPoints before a [Assignment] object is constructed.
     */
    fun validateAssignmentValues(score: Double, totalPoints: Double): CalculationResult.Error? =
        validateAssignment(Assignment("_", score, totalPoints))
}
