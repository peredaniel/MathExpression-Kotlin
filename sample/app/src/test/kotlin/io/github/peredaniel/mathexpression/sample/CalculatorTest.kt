package io.github.peredaniel.mathexpression.sample

import io.github.peredaniel.mathexpression.sample.calculator.Calculator
import io.github.peredaniel.mathexpression.sample.calculator.CalculatorState
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

class CalculatorTest {
    /** Taps the keys in order, each separated by a space, and returns what the calculator shows. */
    private fun tap(keys: String): CalculatorState {
        val calculator = Calculator()
        keys.split(" ").forEach(calculator::keyTapped)
        return calculator.state
    }

    @Test
    fun `evaluates an expression with brackets`() {
        val state = tap("2 * ( 3 + 4 ) =")
        assertEquals("14", state.operationResult)
        assertEquals("2 * (3 + 4) =", state.expression)
    }

    @Test
    fun `multiplies a number and a bracket next to each other, which MathExpression rejects`() {
        assertEquals("2 * (3) =", tap("2 ( 3 ) =").expression)
        assertEquals("(2) * 3 =", tap("( 2 ) 3 =").expression)
        assertEquals("(2) * (3) =", tap("( 2 ) ( 3 ) =").expression)
    }

    @Test
    fun `a second operator replaces the first`() {
        assertEquals("10", tap("5 + * 2 =").operationResult)
    }

    @Test
    fun `equals after an operator uses the value on screen`() {
        val state = tap("8 - =")
        assertEquals("8 - 8 =", state.expression)
        assertEquals("0", state.operationResult)
    }

    @Test
    fun `an operator after equals continues from the result`() {
        assertEquals("20", tap("2 + 3 = * 4 =").operationResult)
        assertEquals("5 * 4 =", tap("2 + 3 = * 4 =").expression)
    }

    @Test
    fun `a digit after equals starts a new calculation`() {
        assertEquals("7", tap("2 + 3 = 7").operationResult)
        assertEquals("", tap("2 + 3 = 7").expression)
    }

    @Test
    fun `pressing equals again keeps the result`() {
        assertEquals("5", tap("2 + 3 = =").operationResult)
    }

    @Test
    fun `change sign`() {
        assertEquals("-5", tap("5 +/-").operationResult)
        assertEquals("5", tap("5 +/- +/-").operationResult)
        assertEquals("-2", tap("5 +/- + 3 =").operationResult)
        // After equals, the result is negated and can be used further.
        assertEquals("-2", tap("1 + 1 = +/-").operationResult)
        assertEquals("1", tap("1 + 1 = +/- + 3 =").operationResult)
    }

    @Test
    fun `decimal point`() {
        assertEquals("0.5", tap(". 5").operationResult)
        assertEquals("1.25", tap("1 . 2 . 5").operationResult)
        assertEquals("0.75", tap(". 5 + . 2 5 =").operationResult)
    }

    @Test
    fun `leading zeros are replaced`() {
        assertEquals("7", tap("0 0 7").operationResult)
    }

    @Test
    fun `shows the library's validation error`() {
        val state = tap("( 1 + 2 =")
        assertEquals("A bracket is missing its partner.", state.errorMessage)
        assertEquals("(1 + 2", state.expression)
        // The next key starts over, so there is no entry to clear.
        assertEquals("AC", state.clearKeyTitle)
    }

    @Test
    fun `the key after an error starts a new calculation`() {
        val state = tap("( 1 + 2 = 4")
        assertNull(state.errorMessage)
        assertEquals("4", state.operationResult)
        assertEquals("", state.expression)
    }

    @Test
    fun `closing a bracket that was never opened does nothing`() {
        assertEquals("1 + 2 =", tap("1 + 2 ) =").expression)
    }

    @Test
    fun `clear and all clear`() {
        assertEquals("C", tap("1 2").clearKeyTitle)
        val cleared = tap("1 + 2 C")
        assertEquals("0", cleared.operationResult)
        assertEquals("AC", cleared.clearKeyTitle)
        assertEquals("1 +", cleared.expression)
        assertEquals(CalculatorState(), tap("1 + 2 AC"))
    }

    @Test
    fun `division by zero gives infinity`() {
        assertEquals("∞", tap("1 / 0 =").operationResult)
    }
}
