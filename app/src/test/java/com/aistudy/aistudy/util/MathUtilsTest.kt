package com.aistudy.aistudy.util

import org.junit.Assert.assertEquals
import org.junit.Test

class MathUtilsTest {

    @Test
    fun testFormatMath_derivativeAndSpacing() {
        val input = "f ' ( x )  =  ( x - 1 ) ( x - 2 ) ^ 2 ( x - 3 )"
        val expected = "f'(x) = (x - 1)(x - 2)²(x - 3)"
        assertEquals(expected, MathUtils.formatMath(input))
    }

    @Test
    fun testFormatMath_exponentsAndSubscripts() {
        val input = "x^2 + y^3 + a_1 + b_n"
        val expected = "x² + y³ + a₁ + bₙ"
        assertEquals(expected, MathUtils.formatMath(input))
    }

    @Test
    fun testFormatMath_latexSymbols() {
        val input = "\\frac{-b \\pm \\sqrt{b^2 - 4ac}}{2a}"
        val expected = "(-b ± √(b² - 4ac))/(2a)"
        assertEquals(expected, MathUtils.formatMath(input))
    }

    @Test
    fun testFormatMath_comparisonOperators() {
        val input = "x <= 5 and y >= 10 and z != 0"
        val expected = "x ≤ 5 and y ≥ 10 and z ≠ 0"
        assertEquals(expected, MathUtils.formatMath(input))
    }
}
