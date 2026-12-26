package io.github.peredaniel.mathexpression

import io.github.peredaniel.mathexpression.InvalidExpressionException.Reason
import kotlin.math.pow
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs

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
    fun transformations() {
        val prices = mapOf("apple" to 0.5, "pear" to 0.75)
        assertEquals(3.0, MathExpression("3 * apple + 2 * pear") { prices[it] ?: 0.0 }.evaluate())

        val received = mutableListOf<String>()
        val power =
            MathExpression("2^(1 + 2)") { operand ->
                received += operand
                val (base, exponent) = operand.split("^").map { it.toDouble() }
                base.pow(exponent)
            }
        assertEquals(8.0, power.evaluate())
        assertEquals(listOf("2^3"), received)
    }
}
