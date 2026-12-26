package io.github.peredaniel.mathexpression

import io.github.peredaniel.mathexpression.InvalidExpressionException.Reason
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class ErrorPositionTests {
    private data class Case(
        val input: String,
        val reason: Reason,
        /** Where the range starts, as a UTF-16 index. */
        val offset: Int,
        /** What the range covers. */
        val text: String,
    )

    @TestFactory
    fun `the range covers the problem`(): List<DynamicTest> =
        listOf(
            Case("", Reason.EmptyExpression, 0, ""),
            Case(" \t\n", Reason.EmptyExpression, 0, " \t\n"),
            Case("1 + ( )", Reason.EmptyExpression, 4, "( )"),
            Case("(1 + 2", Reason.UnevenOpeningClosingBracketNumber, 0, "("),
            Case("1 + (2 * (3 + 4)", Reason.UnevenOpeningClosingBracketNumber, 4, "("),
            Case("(1 + 2))", Reason.UnevenOpeningClosingBracketNumber, 7, ")"),
            Case(")1 + 2(", Reason.MisplacedBrackets, 0, ")"),
            Case("1) + (2", Reason.MisplacedBrackets, 1, ")"),
            Case("2 + * 3", Reason.InvalidConsecutiveOperators("+*"), 2, "+ *"),
            Case("2 - - * 3", Reason.InvalidConsecutiveOperators("-*"), 4, "- *"),
            Case("(/ 2)", Reason.StartsWithNonSumOrSubtractionOperator("/"), 1, "/"),
            Case("* 2", Reason.StartsWithNonSumOrSubtractionOperator("*"), 0, "*"),
            Case("1 + (2 -  )", Reason.EndsWithOperator("-"), 7, "-"),
            Case("10 +  ", Reason.EndsWithOperator("+"), 3, "+"),
            Case("2(3 + 4)", Reason.MissingOperator("2("), 0, "2("),
            Case("(1)  (2)", Reason.MissingOperator(")("), 2, ")  ("),
            Case("(3 + 4) 2", Reason.MissingOperator(")2"), 6, ") 2"),
            Case("1 + 23  45", Reason.MissingOperator("34"), 5, "3  4"),
            // Characters made of several code points or UTF-16 units before the problem.
            Case("👍🏽 + é + (1", Reason.UnevenOpeningClosingBracketNumber, 11, "("),
            Case("🇪🇸 * * 2", Reason.InvalidConsecutiveOperators("**"), 5, "* *"),
            // A number outside the Basic Multilingual Plane, made of two UTF-16 units.
            Case("𝟙(2)", Reason.MissingOperator("𝟙("), 0, "𝟙("),
        ).map { case ->
            dynamicTest(quoted(case.input)) {
                val exception = assertNotNull(invalidExpression(case.input))
                assertEquals(case.reason, exception.reason)
                assertEquals(case.offset, exception.range.first)
                assertEquals(case.text, case.input.substring(exception.range))
            }
        }

    @TestFactory
    fun `the message describes the reason`(): List<DynamicTest> =
        listOf(
            Reason.EmptyExpression to "There is nothing to evaluate.",
            Reason.MisplacedBrackets to "A closing bracket comes before its opening bracket.",
            Reason.UnevenOpeningClosingBracketNumber to "A bracket is missing its partner.",
            Reason.InvalidConsecutiveOperators("+*") to "“*” can't follow “+”.",
            Reason.StartsWithNonSumOrSubtractionOperator("/") to "“/” needs a value before it.",
            Reason.EndsWithOperator("-") to "“-” needs a value after it.",
            Reason.MissingOperator("2(") to "An operator is missing between “2” and “(”.",
            Reason.MissingOperator("𝟙(") to "An operator is missing between “𝟙” and “(”.",
            // Reasons built by hand, with fewer characters than expected.
            Reason.MissingOperator("") to "An operator is missing between “” and “”.",
            Reason.InvalidConsecutiveOperators("+") to "“” can't follow “+”.",
        ).map { (reason, message) ->
            dynamicTest(reason.toString()) {
                val exception = InvalidExpressionException(reason, 0..0)
                assertEquals(message, exception.message)
                assertEquals(message, exception.localizedMessage)
            }
        }
}
