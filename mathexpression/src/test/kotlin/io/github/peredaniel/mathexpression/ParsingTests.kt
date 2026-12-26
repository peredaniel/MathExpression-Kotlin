package io.github.peredaniel.mathexpression

import io.github.peredaniel.mathexpression.InvalidExpressionException.Reason
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull

/**
 * Inputs that are easy to get wrong. Expected values are written as Kotlin expressions, so both sides follow the
 * same IEEE 754 rounding.
 */
class ParsingTests {
    @TestFactory
    fun `evaluates correctly`(): List<DynamicTest> =
        listOf(
            // Signs after operators.
            "2 * +3" to 2.0 * 3,
            "6 / +3" to 6.0 / 3,
            "2 * - - 3" to 2.0 * 3,
            "2 - - 3" to 2.0 + 3,
            "-(2 + 3) * 2" to -(2.0 + 3) * 2,
            // Left associativity.
            "8 / 2 / 2" to 8.0 / 2 / 2,
            "1 / 3 / 7" to 1.0 / 3 / 7,
            "10 - 3 - 2" to 10.0 - 3 - 2,
            // Exponent notation.
            "1e-5 * 100000" to 1e-5 * 100_000,
            "2.5e+2" to 250.0,
            "1E3 - 1" to 999.0,
            // Decimal points.
            ".5 + 5." to 5.5,
            // Values of parenthesized parts keep full precision.
            "(1 / 3) * 3" to (1.0 / 3) * 3,
            "(1 / 100000000000000000000) * 100000000000000000000" to (1.0 / 1e20) * 1e20,
            "(0 - 5) * 2" to -10.0,
            "(1 / 0) + 1" to Double.POSITIVE_INFINITY,
            "0 / 0" to Double.NaN,
            // Any whitespace is ignored, Unicode spaces included.
            "1\t+ 2" to 3.0,
            "1 +\n2" to 3.0,
            "1\u00A0+\u20032" to 3.0,
            "1\u000B+\u000C2\u0085" to 3.0,
        ).map { (input, expected) ->
            dynamicTest(quoted(input)) { assertEvaluates(expected, input) }
        }

    @TestFactory
    fun `rejects malformed input`(): List<DynamicTest> =
        listOf(
            "(1 + 2" to Reason.UnevenOpeningClosingBracketNumber,
            "((1 + 2)" to Reason.UnevenOpeningClosingBracketNumber,
            "(1 + 2))" to Reason.UnevenOpeningClosingBracketNumber,
            ")1 + 2(" to Reason.MisplacedBrackets,
            "1) + (2" to Reason.MisplacedBrackets,
            "()" to Reason.EmptyExpression,
            "1 + ()" to Reason.EmptyExpression,
            " \t\n" to Reason.EmptyExpression,
            // Numbers separated only by whitespace are a missing operator, not one number.
            "1 2" to Reason.MissingOperator("12"),
            "3.5 4" to Reason.MissingOperator("54"),
            "1\t2" to Reason.MissingOperator("12"),
            "12 * 3 4" to Reason.MissingOperator("34"),
            "1 .5" to Reason.MissingOperator("1."),
            "½(1)" to Reason.MissingOperator("½("),
            "Ⅻ(1)" to Reason.MissingOperator("Ⅻ("),
        ).map { (input, expected) ->
            dynamicTest(quoted(input)) { assertEquals(expected, invalidExpression(input)?.reason) }
        }

    /**
     * The transformation receives the operand without whitespace, with each parenthesized part replaced by its value
     * written so that [String.toDouble] reads it back.
     */
    @TestFactory
    fun `transformation receives the operand`(): List<DynamicTest> =
        listOf(
            "x ^ (1 + 2)" to "x^3",
            "x^(1 / 4)" to "x^0.25",
            "x^(0 - 2)" to "x^-2",
            "(1 / 100000000000000000000)^x" to "1.0E-20^x",
            "x^(1 / 0)" to "x^Infinity",
            "ab_cd" to "ab_cd",
            // Whitespace inside a word is dropped, unless it separates two numbers.
            "unit price" to "unitprice",
            "x 1" to "x1",
            "2 x" to "2x",
            "inf" to "inf",
            "0x10" to "0x10",
            "👍🏽" to "👍🏽",
        ).map { (input, operand) ->
            dynamicTest(quoted(input)) { assertEvaluates(1.0, input) { if (it == operand) 1.0 else 0.0 } }
        }

    @Test
    fun `the default transformation reads numbers and falls back to zero`() {
        assertEvaluates(Double.POSITIVE_INFINITY, "Infinity")
        assertEvaluates(0.0, "x + y")
    }

    @Test
    fun `underscore is an ordinary character`() {
        assertEvaluates(6.0, "ab_cd + 1") { it.toDoubleOrNull() ?: it.length.toDouble() }
    }

    @Test
    fun `long expressions do not exhaust the stack`() {
        val terms = 50_000
        assertEvaluates(terms.toDouble(), List(terms) { "1" }.joinToString(" + "))

        val depth = 10_000
        assertEvaluates(1.0, "(".repeat(depth) + "1" + ")".repeat(depth))

        // Each bracket on the right leaves its left operand waiting on the stack, so the stack grows with the depth.
        assertEvaluates((depth + 1).toDouble(), "1 + (".repeat(depth) + "1" + ")".repeat(depth))
    }

    @Test
    fun `parseOrNull returns null for invalid expressions`() {
        assertNull(MathExpression.parseOrNull("1 +"))
        assertEquals(3.0, MathExpression.parseOrNull("1 + 2")?.evaluate())
        assertEquals(4.0, MathExpression.parseOrNull("x + 2") { 2.0 }?.evaluate())
    }
}
