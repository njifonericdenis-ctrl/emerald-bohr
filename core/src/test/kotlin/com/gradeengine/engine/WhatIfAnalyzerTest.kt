package com.gradeengine.engine

import com.gradeengine.model.Assignment
import com.gradeengine.model.Category
import com.gradeengine.model.Course
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class WhatIfAnalyzerTest {

    private fun courseWith(examPct: Double, examWeight: Double = 0.70): Course = Course(
        name = "Test Course",
        categories = listOf(
            Category(
                name = "Exams",
                weight = examWeight,
                assignments = listOf(Assignment("Mid", examPct, 100.0))
            ),
            Category("HW", 1.0 - examWeight) // empty, upcoming
        )
    )

    @Test
    fun `achievable target returns correct required percentage`() {
        // Exams 70 % weight, current 85 % average → contribution = 59.5
        // HW 30 % weight, target 90 %
        // needed = (90 - 59.5) / 0.30 = 101.67 > 100 → Impossible
        // Let's pick a reachable scenario:
        // Exams 70 %, current 92 % → contribution = 64.4
        // HW 30 %, target 80 % → needed = (80 - 64.4) / 0.30 = 52.0 %
        val course = courseWith(92.0)
        val result = WhatIfAnalyzer.requiredScore(
            course = course,
            targetGrade = 80.0,
            upcomingWeight = 0.30,
            upcomingTotalPts = 100.0
        )
        assertTrue(result is WhatIfAnalyzer.WhatIfResult.Achievable)
        val achievable = result as WhatIfAnalyzer.WhatIfResult.Achievable
        assertEquals(52.0, achievable.requiredPercentage, 0.5)
    }

    @Test
    fun `impossible target returns Impossible`() {
        // Exams 70 %, current 60 % → contribution = 42
        // HW 30 %, target 95 %
        // needed = (95 - 42) / 0.30 = 176.7 % → Impossible
        val course = courseWith(60.0)
        val result = WhatIfAnalyzer.requiredScore(
            course = course,
            targetGrade = 95.0,
            upcomingWeight = 0.30,
            upcomingTotalPts = 100.0
        )
        assertTrue(result is WhatIfAnalyzer.WhatIfResult.Impossible)
    }

    @Test
    fun `empty course returns Insufficient`() {
        val course = Course("Empty")
        val result = WhatIfAnalyzer.requiredScore(course, 85.0, 0.30, 100.0)
        assertTrue(result is WhatIfAnalyzer.WhatIfResult.Insufficient)
    }

    @Test
    fun `zero upcoming weight returns Insufficient`() {
        val course = courseWith(85.0)
        val result = WhatIfAnalyzer.requiredScore(course, 90.0, 0.0, 100.0)
        assertTrue(result is WhatIfAnalyzer.WhatIfResult.Insufficient)
    }

    @Test
    fun `perfect current standing still calculates correctly`() {
        // Exams 50 %, current 100 % → contribution = 50
        // HW 50 %, target 75 %
        // needed = (75 - 50) / 0.50 = 50 %
        val course = courseWith(100.0, 0.50)
        val result = WhatIfAnalyzer.requiredScore(course, 75.0, 0.50, 100.0)
        assertTrue(result is WhatIfAnalyzer.WhatIfResult.Achievable)
        assertEquals(50.0, (result as WhatIfAnalyzer.WhatIfResult.Achievable).requiredPercentage, 0.5)
    }
}
