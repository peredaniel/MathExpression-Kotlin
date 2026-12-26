package io.github.peredaniel.mathexpression

import io.github.peredaniel.mathexpression.InvalidExpressionException.Reason
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull
import kotlin.test.assertTrue

/** The examples in README.md, so that the documentation can't drift from the code. */
class ReadmeTests {
    @Test
    fun `getting started`() {
        assertEquals(63.0, MathExpression("(3 + 4) * 9").evaluate())
        assertEquals(2.0, MathExpression("8 / 2 / 2").evaluate())
    }

    @Test
    fun validation() {
        val input = "2(3 + 4)"
        val e = assertFailsWith<InvalidExpressionException> { MathExpression(input) }
        assertEquals("An operator is missing between “2” and “(”.", e.message)
        assertEquals("2(", input.substring(e.range))
        assertEquals("2(", assertIs<Reason.MissingOperator>(e.reason).characters)
    }

    @Test
    fun `reasons table`() {
        val examples =
            mapOf(
                "" to Reason.EmptyExpression,
                "1 + ()" to Reason.EmptyExpression,
                "(a + b" to Reason.UnevenOpeningClosingBracketNumber,
                "(a + b))" to Reason.UnevenOpeningClosingBracketNumber,
                ") x + (y * 3" to Reason.MisplacedBrackets,
                "2 * / 3" to Reason.InvalidConsecutiveOperators("*/"),
                "2 + * 3" to Reason.InvalidConsecutiveOperators("+*"),
                "* 2" to Reason.StartsWithNonSumOrSubtractionOperator("*"),
                "(/ x)" to Reason.StartsWithNonSumOrSubtractionOperator("/"),
                "2 +" to Reason.EndsWithOperator("+"),
                "(a + b -)" to Reason.EndsWithOperator("-"),
                "2(3 + 4)" to Reason.MissingOperator("2("),
                "(1)(2)" to Reason.MissingOperator(")("),
                "1 2" to Reason.MissingOperator("12"),
            )
        for ((input, reason) in examples) {
            assertEquals(reason, invalidExpression(input)?.reason, quoted(input))
        }
    }

    @Test
    fun syntax() {
        assertEquals(listOf("unitprice"), received("unit price * 2"))
    }

    @Test
    fun `order of operations`() {
        assertEquals(-6.0, MathExpression("-2 * 3").evaluate())
        assertEquals(-6.0, MathExpression("2 * -3").evaluate())
        assertEquals(2.0, MathExpression("8 / 2 / 2").evaluate())
        assertEquals(5.0, MathExpression("10 - 3 - 2").evaluate())
        assertEquals(Double.POSITIVE_INFINITY, MathExpression("1 / 0").evaluate())
        assertTrue(MathExpression("0 / 0").evaluate().isNaN())
    }

    @Test
    fun `validation details`() {
        assertNull(MathExpression.parseOrNull("1 +"))
        assertEquals(1.0, MathExpression("2 - -3 + 2 * -3 + 6 / +3").evaluate())
    }

    @Test
    fun transformations() {
        val prices = mapOf("apple" to 0.5, "pear" to 0.75)
        assertEquals(3.0, MathExpression("3 * apple + 2 * pear") { prices[it] ?: 0.0 }.evaluate())

        // Called once per operand that isn't a decimal number, on every evaluation.
        var calls = 0
        val twice =
            MathExpression("x + 1.5 + 2e3 + x") {
                calls++
                1.0
            }
        twice.evaluate()
        twice.evaluate()
        assertEquals(4, calls)

        // Signs are stripped and applied to the value; parenthesized parts are spliced in; operators come first.
        assertEquals(listOf("abc"), received("-abc * 2"))
        assertEquals(-6.0, MathExpression("-abc * 2") { 3.0 }.evaluate())
        assertEquals(listOf("2^3"), received("2^(1 + 2)"))
        assertEquals(listOf("-2^2"), received("(-2)^2"))
        assertEquals(listOf("x^"), received("x^-1"))

        // An exception from the transformation propagates out of evaluate().
        val throwing = MathExpression("x") { throw IllegalStateException("unknown operand") }
        assertFailsWith<IllegalStateException> { throwing.evaluate() }
    }

    @Test
    fun exponentiation() {
        val power: (String) -> Double = { operand ->
            val parts = operand.split("^").mapNotNull { it.toDoubleOrNull() }
            if (parts.size == 2) parts[0].pow(parts[1]) else Double.NaN
        }
        assertEquals(8.0, MathExpression("2^(1 + 2)", power).evaluate())
        assertEquals(-4.0, MathExpression("-2^2", power).evaluate())
        assertEquals(4.0, MathExpression("(-2)^2", power).evaluate())
        assertEquals(0.125, MathExpression("2^(-3)", power).evaluate())
        assertTrue(MathExpression("2^-3", power).evaluate().isNaN())
    }

    /** The operands a transformation receives when [input] is evaluated. */
    private fun received(input: String): List<String> {
        val operands = mutableListOf<String>()
        MathExpression(input) {
            operands += it
            1.0
        }.evaluate()
        return operands
    }
}
