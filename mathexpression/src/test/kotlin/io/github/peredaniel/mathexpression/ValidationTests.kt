package io.github.peredaniel.mathexpression

import io.github.peredaniel.mathexpression.InvalidExpressionException.Reason
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
import kotlin.test.assertNull

class ValidationTests {
    /** Fills a template with random operands. Every template subtracts the fifth from the fourth in a divisor. */
    private fun fill(template: String): String {
        val (a, b, c, d) = List(4) { Random.nextShort() }
        return formula(template, a, b, c, d, Random.nextShortExcluding(d))
    }

    private fun cases(vararg cases: Pair<String, Reason>): List<DynamicTest> =
        cases.map { (template, reason) ->
            dynamicTest(template) {
                val input = fill(template)
                assertEquals(reason, invalidExpression(input)?.reason, "\"$input\"")
            }
        }

    @Test
    fun `empty expression throws`() {
        assertEquals(Reason.EmptyExpression, invalidExpression("")?.reason)
    }

    @TestFactory
    fun `malformed brackets throw`() =
        cases(
            Formula.Invalid.UNEVEN_BRACKET_NUMBER to Reason.UnevenOpeningClosingBracketNumber,
            Formula.Invalid.MISPLACED_BRACKETS to Reason.MisplacedBrackets,
        )

    @TestFactory
    fun `ending with an operator throws`() =
        cases(
            Formula.Invalid.MISPLACED_SUM_AND_CLOSING_BRACKET to Reason.EndsWithOperator("+"),
            Formula.Invalid.MISPLACED_SUBTRACTION_AND_CLOSING_BRACKET to Reason.EndsWithOperator("-"),
            Formula.Invalid.MISPLACED_PRODUCT_AND_CLOSING_BRACKET to Reason.EndsWithOperator("*"),
            Formula.Invalid.MISPLACED_DIVISION_AND_CLOSING_BRACKET to Reason.EndsWithOperator("/"),
            Formula.Invalid.ENDS_WITH_SUM to Reason.EndsWithOperator("+"),
            Formula.Invalid.ENDS_WITH_SUBTRACTION to Reason.EndsWithOperator("-"),
            Formula.Invalid.ENDS_WITH_PRODUCT to Reason.EndsWithOperator("*"),
            Formula.Invalid.ENDS_WITH_DIVISION to Reason.EndsWithOperator("/"),
        )

    @TestFactory
    fun `starting with a multiplicative operator throws`() =
        cases(
            Formula.Invalid.MISPLACED_OPENING_BRACKET_AND_PRODUCT to Reason.StartsWithNonSumOrSubtractionOperator("*"),
            Formula.Invalid.MISPLACED_OPENING_BRACKET_AND_DIVISION to Reason.StartsWithNonSumOrSubtractionOperator("/"),
            Formula.Invalid.STARTS_WITH_PRODUCT to Reason.StartsWithNonSumOrSubtractionOperator("*"),
            Formula.Invalid.STARTS_WITH_DIVISION to Reason.StartsWithNonSumOrSubtractionOperator("/"),
        )

    @TestFactory
    fun `invalid consecutive operators throw`() =
        cases(
            Formula.Invalid.PRODUCT_FOLLOWED_BY_DIVISION to Reason.InvalidConsecutiveOperators("*/"),
            Formula.Invalid.DIVISION_FOLLOWED_BY_PRODUCT to Reason.InvalidConsecutiveOperators("/*"),
            Formula.Invalid.CONSECUTIVE_PRODUCTS to Reason.InvalidConsecutiveOperators("**"),
            Formula.Invalid.CONSECUTIVE_DIVISIONS to Reason.InvalidConsecutiveOperators("//"),
            Formula.Invalid.SUM_FOLLOWED_BY_PRODUCT to Reason.InvalidConsecutiveOperators("+*"),
            Formula.Invalid.SUM_FOLLOWED_BY_DIVISION to Reason.InvalidConsecutiveOperators("+/"),
            Formula.Invalid.SUBTRACTION_FOLLOWED_BY_PRODUCT to Reason.InvalidConsecutiveOperators("-*"),
            Formula.Invalid.SUBTRACTION_FOLLOWED_BY_DIVISION to Reason.InvalidConsecutiveOperators("-/"),
        )

    @TestFactory
    fun `implicit multiplication throws`() =
        cases(
            Formula.Invalid.NUMBER_BEFORE_OPENING_BRACKET to Reason.MissingOperator("2("),
            Formula.Invalid.NUMBER_AFTER_CLOSING_BRACKET to Reason.MissingOperator(")2"),
            Formula.Invalid.ADJACENT_BRACKETS to Reason.MissingOperator(")("),
        )

    @Test
    fun `the exception is an IllegalArgumentException carrying the reason`() {
        val exception = assertFailsWith<IllegalArgumentException> { MathExpression("2(1 + 2)") }
        val reason = assertIs<InvalidExpressionException>(exception).reason
        assertEquals("2(", assertIs<Reason.MissingOperator>(reason).characters)
    }

    @TestFactory
    fun `valid formulas do not throw`(): List<DynamicTest> =
        listOf(
            Formula.Valid.GENERIC,
            Formula.Valid.CONSECUTIVE_SUBTRACTIONS,
            Formula.Valid.CONSECUTIVE_SUMS,
            Formula.Valid.CONSECUTIVE_SUM_AND_SUBTRACTION,
            Formula.Valid.CONSECUTIVE_SUBTRACTION_AND_SUM,
            Formula.Valid.NEGATED_BRACKET,
            Formula.Valid.NEGATED_BRACKET_PRODUCT,
            Formula.Valid.NUMBER_BEFORE_PARENTHESIZED_PRODUCT,
            Formula.Valid.PARENTHESIZED_PRODUCT_BEFORE_NUMBER,
        ).map { template ->
            dynamicTest(template) {
                val input = fill(template)
                assertNull(invalidExpression(input), "\"$input\"")
            }
        }
}
