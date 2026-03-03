package com.gradeengine.engine

import com.gradeengine.model.Course

/**
 * Calculates the minimum score a student must earn on a future assignment
 * to reach a desired final grade.
 */
object WhatIfAnalyzer {

    /**
     * Sealed result specific to a what-if query.
     */
    sealed class WhatIfResult {
        /** The student needs to score [requiredPercentage] on the upcoming assignment. */
        data class Achievable(val requiredPercentage: Double) : WhatIfResult()

        /** The target is mathematically impossible even with a perfect score. */
        data class Impossible(
            val maxAchievable: Double,
            val message: String
        ) : WhatIfResult()

        /** Not enough information to compute (no categories with assignments). */
        data object Insufficient : WhatIfResult()
    }

    /**
     * Computes the required score on an upcoming assignment.
     *
     * @param course             The current course state.
     * @param targetGrade        Desired final grade percentage (e.g. 90.0).
     * @param upcomingWeight     Weight of the upcoming assignment's category as
     *                           a fraction (0.0–1.0). Must already be part of
     *                           [course.categories] weights summing to 1.0.
     * @param upcomingTotalPts   Total points possible on the upcoming assignment.
     *
     * Logic:
     *   currentContribution = Σ (categoryAvg_i × weight_i)  for all populated categories
     *                         excluding the upcoming category weight
     *   needed = (target − currentContribution) / upcomingWeight
     */
    fun requiredScore(
        course: Course,
        targetGrade: Double,
        upcomingWeight: Double,
        upcomingTotalPts: Double
    ): WhatIfResult {
        if (course.categories.isEmpty()) return WhatIfResult.Insufficient

        // Contribution from already-graded categories (exclude upcoming weight)
        val currentContribution = course.categories
            .filter { it.assignments.isNotEmpty() }
            .sumOf { (it.averagePercentage ?: 0.0) * it.weight }

        if (upcomingWeight <= 0.0) return WhatIfResult.Insufficient

        val neededPercentage = (targetGrade - currentContribution) / upcomingWeight

        // Check if even a perfect score can reach the target
        val maxAchievable = currentContribution + (100.0 * upcomingWeight)
        return if (neededPercentage > 100.0) {
            WhatIfResult.Impossible(
                maxAchievable = maxAchievable,
                message = "Even a perfect score gives %.1f%% — target of %.1f%% is out of reach."
                    .format(maxAchievable, targetGrade)
            )
        } else {
            val requiredRaw = (neededPercentage / 100.0) * upcomingTotalPts
            WhatIfResult.Achievable(requiredPercentage = neededPercentage)
        }
    }
}
