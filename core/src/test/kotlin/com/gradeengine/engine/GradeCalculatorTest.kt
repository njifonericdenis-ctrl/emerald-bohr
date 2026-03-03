package com.gradeengine.engine

import com.gradeengine.model.*
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class GradeCalculatorTest {

    // ─── Weighted Grade ────────────────────────────────────────────────────────

    @Test
    fun `weighted grade with two equal-weight categories`() {
        val course = Course(
            name = "Math 101",
            categories = listOf(
                Category("Exams",    0.50, listOf(Assignment("Midterm", 85.0, 100.0))),
                Category("Homework", 0.50, listOf(Assignment("HW1",     90.0, 100.0)))
            )
        )
        val result = GradeCalculator.calculateWeightedGrade(course) as CalculationResult.Success
        assertEquals(87.5, result.gradePercentage, 0.01)
        assertEquals("B+", result.letterGrade)
    }

    @Test
    fun `weighted grade with asymmetric weights`() {
        // Exams 70 %, Quizzes 30 %
        val course = Course(
            name = "Chemistry",
            categories = listOf(
                Category("Exams",   0.70, listOf(Assignment("Final", 70.0, 100.0))),
                Category("Quizzes", 0.30, listOf(Assignment("Q1",    100.0, 100.0)))
            )
        )
        val result = GradeCalculator.calculateWeightedGrade(course) as CalculationResult.Success
        // 0.70*70 + 0.30*100 = 49 + 30 = 79.0
        assertEquals(79.0, result.gradePercentage, 0.01)
        assertEquals("C+", result.letterGrade)
    }

    @Test
    fun `empty course returns Pending`() {
        val result = GradeCalculator.calculateWeightedGrade(Course("Empty"))
        assertTrue(result is CalculationResult.Pending)
    }

    @Test
    fun `course with categories but no assignments returns Pending`() {
        val course = Course(
            name = "History",
            categories = listOf(
                Category("Exams", 0.60),
                Category("HW",    0.40)
            )
        )
        val result = GradeCalculator.calculateWeightedGrade(course)
        assertTrue(result is CalculationResult.Pending)
    }

    @Test
    fun `invalid weights return Error`() {
        val course = Course(
            name = "Bad Weights",
            categories = listOf(
                Category("A", 0.40, listOf(Assignment("x", 80.0, 100.0))),
                Category("B", 0.40, listOf(Assignment("y", 80.0, 100.0)))
                // sum = 0.80, not 1.0
            )
        )
        val result = GradeCalculator.calculateWeightedGrade(course)
        assertTrue(result is CalculationResult.Error)
    }

    // ─── Point-Based Grade ─────────────────────────────────────────────────────

    @Test
    fun `point based simple sum`() {
        val assignments = listOf(
            Assignment("Test 1", 45.0, 50.0),
            Assignment("Test 2", 38.0, 50.0)
        )
        val result = GradeCalculator.calculatePointBased(assignments) as CalculationResult.Success
        assertEquals(83.0, result.gradePercentage, 0.01)
    }

    @Test
    fun `point based empty list returns Pending`() {
        val result = GradeCalculator.calculatePointBased(emptyList())
        assertTrue(result is CalculationResult.Pending)
    }

    @ParameterizedTest(name = "{0} / {1} pts → {2} %")
    @CsvSource(
        "100, 100, 100.0",
        "0, 100, 0.0",
        "75, 100, 75.0",
        "55, 80, 68.75"
    )
    fun `point based parametrized percentages`(score: Double, total: Double, expected: Double) {
        val result = GradeCalculator.calculatePointBased(
            listOf(Assignment("x", score, total))
        ) as CalculationResult.Success
        assertEquals(expected, result.gradePercentage, 0.01)
    }
}
