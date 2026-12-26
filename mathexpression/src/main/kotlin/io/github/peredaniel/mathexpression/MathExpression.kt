package io.github.peredaniel.mathexpression

/**
 * A validated arithmetic expression that can be evaluated to a [Double].
 *
 * An expression combines operands with `+`, `-`, `*` and `/`, grouped with parentheses. Products and divisions are
 * evaluated before sums and subtractions, and operators of the same precedence are evaluated left to right.
 * Whitespace is ignored, except that two numbers separated only by whitespace, such as `1 2`, are an error.
 *
 * Operands that are not decimal numbers, such as `x` or `2^3`, are handed to a `transformation`, which turns them
 * into numbers:
 *
 * ```kotlin
 * val expression = MathExpression("(1 + 2) * 3")
 * expression.evaluate() // 9.0
 *
 * val count = MathExpression("ab + cde") { it.length.toDouble() }
 * count.evaluate() // 5.0
 * ```
 *
 * The expression is parsed and validated once, when it is created; [evaluate] reuses the parsed form. Instances are
 * immutable, so they can be shared between threads as long as the transformation can.
 *
 * @constructor Parses and validates [expression].
 * @param expression The expression to parse.
 * @param transformation Turns each operand that is not a decimal number into a number. It receives the operand
 *   without whitespace; a parenthesized part next to it, as in `2^(1 + 2)`, is replaced by its value (`2^3`). The
 *   default converts the operand with [String.toDoubleOrNull] and falls back to zero.
 * @throws InvalidExpressionException If [expression] is not a valid expression. The exception says why and where
 *   the problem is.
 */
public class MathExpression
    @JvmOverloads
    @Throws(InvalidExpressionException::class)
    public constructor(
        expression: String,
        private val transformation: (String) -> Double = DEFAULT_TRANSFORMATION,
    ) {
        private val program: Program = ExpressionParser.parse(expression)

        /**
         * Computes the value of the expression.
         *
         * Arithmetic follows IEEE 754: dividing by zero gives an infinity, and `0 / 0` gives `NaN`.
         */
        public fun evaluate(): Double = program.evaluate(transformation)

        public companion object {
            private val DEFAULT_TRANSFORMATION: (String) -> Double = { it.toDoubleOrNull() ?: 0.0 }

            /**
             * Parses and validates [expression], like the constructor, but returns `null` instead of throwing if
             * the expression is not valid.
             */
            @JvmStatic
            @JvmOverloads
            public fun parseOrNull(
                expression: String,
                transformation: (String) -> Double = DEFAULT_TRANSFORMATION,
            ): MathExpression? =
                try {
                    MathExpression(expression, transformation)
                } catch (_: InvalidExpressionException) {
                    null
                }
        }
    }
