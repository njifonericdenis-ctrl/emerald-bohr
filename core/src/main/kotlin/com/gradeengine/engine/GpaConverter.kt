package com.gradeengine.engine

/**
 * Converts a percentage grade to a letter grade and a GPA value on 4.0 or 5.0 scale.
 *
 * Default scale breakpoints follow the common US standard.
 * Callers may pass a custom [GradeScale] to override any boundary.
 */
object GpaConverter {

    /** A single entry in the grading scale. */
    data class GradeScale(
        val letter: String,
        val minPercentage: Double,
        val gpa40: Double,
        val gpa50: Double
    )

    /** Default scale — ordered descending so first match wins. */
    val defaultScale: List<GradeScale> = listOf(
        GradeScale("A+",  97.0, 4.0, 5.0),
        GradeScale("A",   93.0, 4.0, 5.0),
        GradeScale("A-",  90.0, 3.7, 4.7),
        GradeScale("B+",  87.0, 3.3, 4.3),
        GradeScale("B",   83.0, 3.0, 4.0),
        GradeScale("B-",  80.0, 2.7, 3.7),
        GradeScale("C+",  77.0, 2.3, 3.3),
        GradeScale("C",   73.0, 2.0, 3.0),
        GradeScale("C-",  70.0, 1.7, 2.7),
        GradeScale("D+",  67.0, 1.3, 2.3),
        GradeScale("D",   63.0, 1.0, 2.0),
        GradeScale("D-",  60.0, 0.7, 1.7),
        GradeScale("F",    0.0, 0.0, 0.0)
    )

    /**
     * Converts [percentage] (0.0–100.0) to a letter grade string.
     *
     * @param scale Custom scale; defaults to [defaultScale].
     */
    fun toLetter(percentage: Double, scale: List<GradeScale> = defaultScale): String =
        scale.firstOrNull { percentage >= it.minPercentage }?.letter ?: "F"

    /**
     * Converts [percentage] (0.0–100.0) to a GPA value.
     *
     * @param gpaScale "4.0" or "5.0". Anything else falls back to 4.0.
     * @param scale    Custom scale; defaults to [defaultScale].
     */
    fun toGpa(
        percentage: Double,
        gpaScale: String,
        scale: List<GradeScale> = defaultScale
    ): Double {
        val entry = scale.firstOrNull { percentage >= it.minPercentage }
            ?: scale.last()
        return if (gpaScale == "5.0") entry.gpa50 else entry.gpa40
    }

    /**
     * Returns a display-friendly string for the GPA rounded to 2 decimal places.
     * Uses [java.util.Locale.US] to ensure a period decimal separator regardless of device locale.
     */
    fun formatGpa(gpa: Double): String = String.format(java.util.Locale.US, "%.2f", gpa)
}
