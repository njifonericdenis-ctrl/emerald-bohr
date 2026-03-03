package com.gradeengine.engine

import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.junit.jupiter.params.ParameterizedTest
import org.junit.jupiter.params.provider.CsvSource

class GpaConverterTest {

    // ─── Letter Grade Boundaries ───────────────────────────────────────────────

    @ParameterizedTest(name = "{0}% → {1}")
    @CsvSource(
        "100.0, A+",
        "97.0,  A+",
        "96.9,  A",
        "93.0,  A",
        "92.9,  A-",
        "90.0,  A-",
        "89.9,  B+",
        "87.0,  B+",
        "86.9,  B",
        "83.0,  B",
        "82.9,  B-",
        "80.0,  B-",
        "79.9,  C+",
        "77.0,  C+",
        "76.9,  C",
        "73.0,  C",
        "72.9,  C-",
        "70.0,  C-",
        "69.9,  D+",
        "63.0,  D",
        "60.0,  D-",
        "59.9,  F",
        "0.0,   F"
    )
    fun `toLetter boundary values`(percentage: Double, expected: String) {
        assertEquals(expected.trim(), GpaConverter.toLetter(percentage))
    }

    // ─── 4.0 Scale ─────────────────────────────────────────────────────────────

    @ParameterizedTest(name = "{0}% on 4.0 → {1}")
    @CsvSource(
        "95.0, 4.0",
        "91.0, 3.7",
        "88.0, 3.3",
        "84.0, 3.0",
        "81.0, 2.7",
        "78.0, 2.3",
        "74.0, 2.0",
        "71.0, 1.7",
        "68.0, 1.3",
        "64.0, 1.0",
        "61.0, 0.7",
        "50.0, 0.0"
    )
    fun `toGpa 40 scale`(percentage: Double, expected: Double) {
        assertEquals(expected, GpaConverter.toGpa(percentage, "4.0"), 0.01)
    }

    // ─── 5.0 Scale ─────────────────────────────────────────────────────────────

    @Test
    fun `toGpa 50 scale A is 5_0`() {
        assertEquals(5.0, GpaConverter.toGpa(95.0, "5.0"), 0.01)
    }

    @Test
    fun `toGpa 50 scale B is 4_0`() {
        assertEquals(4.0, GpaConverter.toGpa(84.0, "5.0"), 0.01)
    }

    @Test
    fun `unknown scale defaults to 4_0`() {
        // should not throw, falls back gracefully
        val gpa = GpaConverter.toGpa(85.0, "UNKNOWN")
        assertEquals(3.0, gpa, 0.01)
    }

    // ─── Format ─────────────────────────────────────────────────────────────────

    @Test
    fun `formatGpa rounds to two decimals`() {
        assertEquals("3.30", GpaConverter.formatGpa(3.3))
        assertEquals("4.00", GpaConverter.formatGpa(4.0))
    }
}
