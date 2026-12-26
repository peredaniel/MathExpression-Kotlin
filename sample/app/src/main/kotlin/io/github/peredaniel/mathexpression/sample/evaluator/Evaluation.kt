package io.github.peredaniel.mathexpression.sample.evaluator

import io.github.peredaniel.mathexpression.InvalidExpressionException
import io.github.peredaniel.mathexpression.MathExpression
import io.github.peredaniel.mathexpression.sample.formatResult

/** What the evaluator shows for an expression. */
sealed interface Evaluation {
    /** Nothing typed yet. */
    data object None : Evaluation

    data class Result(
        val value: String,
    ) : Evaluation

    /**
     * The expression is not valid. [range] is the part of [expression] that causes the problem, to highlight, and
     * [message] describes it.
     */
    data class Invalid(
        val expression: String,
        val range: IntRange,
        val message: String,
    ) : Evaluation

    companion object {
        fun of(
            expression: String,
            transformation: MathTransformation,
        ): Evaluation {
            if (expression.isBlank()) return None
            return try {
                Result(formatResult(MathExpression(expression, transformation.function).evaluate()))
            } catch (e: InvalidExpressionException) {
                Invalid(expression, e.range, e.message)
            }
        }
    }
}
