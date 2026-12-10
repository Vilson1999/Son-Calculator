package com.example

import com.example.calculator.ArithmeticEngine
import com.example.calculator.EvaluationResult
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ArithmeticEngineTest {

    @Test
    fun basicOperations_evaluateCorrectly() {
        assertSuccess("12+8", "20")
        assertSuccess("25−9", "16")
        assertSuccess("6×7", "42")
        assertSuccess("100÷4", "25")
    }

    @Test
    fun operatorPrecedence_multiplicationBeforeAddition() {
        assertSuccess("2+3×4", "14")
        assertSuccess("10−8÷2", "6")
    }

    @Test
    fun decimals_exactBigDecimalMath() {
        assertSuccess("0.1+0.2", "0.3")
        assertSuccess("1.5×2", "3")
        assertSuccess("12.54×54.86", "687.94")
        assertSuccess("10÷3", "3.33")
    }

    @Test
    fun negativeNumbers_evaluateCorrectly() {
        assertSuccess("−5+12", "7")
        assertSuccess("5×−3", "−15")
    }

    @Test
    fun divideByZero_returnsDivideByZero() {
        val result = ArithmeticEngine.evaluate("10÷0")
        assertTrue(result is EvaluationResult.DivideByZero)
    }

    @Test
    fun incompleteExpression_returnsIncomplete() {
        val result = ArithmeticEngine.evaluate("12+")
        assertTrue(result is EvaluationResult.Incomplete)
    }

    @Test
    fun displayFormatting_addsCommasAndSpaces() {
        assertEquals("1,250 + 345", ArithmeticEngine.formatExpressionForDisplay("1250+345"))
    }

    private fun assertSuccess(expr: String, expected: String) {
        val res = ArithmeticEngine.evaluate(expr)
        assertTrue("Expected Success for $expr but got $res", res is EvaluationResult.Success)
        assertEquals(expected, (res as EvaluationResult.Success).formattedValue)
    }
}
