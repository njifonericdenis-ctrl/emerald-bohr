package com.gradeengine.model

/**
 * Sealed class representing the possible outcomes of a grade calculation.
 *
 * Using a sealed class lets callers use exhaustive `when` expressions and
 * removes the need for nullable return types or exceptions for expected states.
 */
sealed class CalculationResult {

    /**
     * A valid grade was calculated.
     *
     * @param gradePercentage Final weighted grade as a percentage (e.g. 87.5).
     * @param letterGrade     Letter representation (e.g. "B+").
     * @param gpa             Grade on the selected GPA scale (e.g. 3.3).
     */
    data class Success(
        val gradePercentage: Double,
        val letterGrade: String,
        val gpa: Double
    ) : CalculationResult()

    /**
     * A calculation could not be completed due to invalid input.
     *
     * @param message Human-readable explanation of what went wrong.
     */
    data class Error(val message: String) : CalculationResult()

    /**
     * No assignments have been entered yet; the engine cannot produce a result.
     * The UI should display "—" or "N/A" in this state.
     */
    data object Pending : CalculationResult()
}
