package com.gradeengine.engine

import com.gradeengine.model.Assignment
import com.gradeengine.model.Category
import com.gradeengine.model.CalculationResult
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test

class InputValidatorTest {

    // ─── Weight Validation ─────────────────────────────────────────────────────

    @Test
    fun `valid weights pass`() {
        val cats = listOf(
            Category("A", 0.50),
            Category("B", 0.30),
            Category("C", 0.20)
        )
        assertNull(InputValidator.validateWeights(cats))
    }

    @Test
    fun `weights summing to 0_9 return Error`() {
        val cats = listOf(
            Category("A", 0.50),
            Category("B", 0.40)
        )
        val error = InputValidator.validateWeights(cats)
        assertNotNull(error)
        assertTrue(error is CalculationResult.Error)
    }

    @Test
    fun `weights summing to 1_1 return Error`() {
        val cats = listOf(
            Category("A", 0.60),
            Category("B", 0.50)
        )
        assertNotNull(InputValidator.validateWeights(cats))
    }

    @Test
    fun `empty category list passes weight validation`() {
        // Empty course is Pending, not an error
        assertNull(InputValidator.validateWeights(emptyList()))
    }

    @Test
    fun `weight of exactly 1_0 passes`() {
        val cats = listOf(Category("Solo", 1.0))
        assertNull(InputValidator.validateWeights(cats))
    }

    // ─── Assignment Validation ─────────────────────────────────────────────────

    @Test
    fun `valid assignment passes`() {
        assertNull(InputValidator.validateAssignment(Assignment("Exam", 85.0, 100.0)))
    }

    @Test
    fun `negative score returns Error`() {
        val error = InputValidator.validateAssignment(Assignment("Exam", -5.0, 100.0))
        assertNotNull(error)
        assertTrue(error?.message?.contains("negative") == true)
    }

    @Test
    fun `score exceeding totalPoints returns Error`() {
        val error = InputValidator.validateAssignment(Assignment("Bonus Exam", 110.0, 100.0))
        assertNotNull(error)
    }

    @Test
    fun `zero totalPoints returns Error`() {
        val error = InputValidator.validateAssignment(Assignment("Blank", 0.0, 0.0))
        assertNotNull(error)
    }

    @Test
    fun `score equal to totalPoints is valid`() {
        // Perfect score — should pass
        assertNull(InputValidator.validateAssignment(Assignment("Perfect", 100.0, 100.0)))
    }

    // ─── Category Weight Range ────────────────────────────────────────────────

    @Test
    fun `category weight of zero returns Error`() {
        assertNotNull(InputValidator.validateCategoryWeight(0.0))
    }

    @Test
    fun `category weight exceeding 1 returns Error`() {
        assertNotNull(InputValidator.validateCategoryWeight(1.5))
    }

    @Test
    fun `valid category weight 0_5 passes`() {
        assertNull(InputValidator.validateCategoryWeight(0.5))
    }
}
