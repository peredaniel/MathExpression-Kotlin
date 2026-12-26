package io.github.peredaniel.mathexpression

/**
 * Thrown for a string that isn't a valid expression: why, and where.
 *
 * Check [reason] to handle each kind of problem, and use [range] to point at it in the input:
 *
 * ```kotlin
 * val input = "2(3 + 4)"
 * try {
 *     MathExpression(input)
 * } catch (e: InvalidExpressionException) {
 *     println(e.message)                 // An operator is missing between “2” and “(”.
 *     println(input.substring(e.range))  // 2(
 * }
 * ```
 *
 * @property reason Why the expression is invalid.
 * @property range The part of the input that causes the problem, as indices into the string passed to
 *   [MathExpression]: `input.substring(range)` is the text to highlight. Each [Reason] documents what it covers.
 */
public class InvalidExpressionException(
    public val reason: Reason,
    public val range: IntRange,
) : IllegalArgumentException() {
    /** A description of the problem, in English, that can be shown to users. */
    override val message: String
        get() = reason.message

    /**
     * The kinds of problem that make a string invalid.
     *
     * New reasons may be added in minor releases, for example when new syntax is supported. Include an `else` branch
     * when you use `when` over a reason as an expression, so your code keeps compiling when that happens.
     */
    public sealed class Reason {
        internal abstract val message: String

        /**
         * The expression, or a pair of parentheses, contains nothing. The range is the empty pair of parentheses,
         * or the whole input if it's empty or only whitespace.
         */
        public data object EmptyExpression : Reason() {
            override val message: String get() = "There is nothing to evaluate."
        }

        /**
         * The expression has both a closing bracket without an opening one before it and an opening bracket
         * without a closing one after it, as in `)1 + 2(`. The range is the first closing bracket without a
         * partner.
         */
        public data object MisplacedBrackets : Reason() {
            override val message: String get() = "A closing bracket comes before its opening bracket."
        }

        /**
         * The expression has more opening brackets than closing ones, or vice versa, as in `(1 + 2`. The range is
         * the first bracket without a partner.
         */
        public data object UnevenOpeningClosingBracketNumber : Reason() {
            override val message: String get() = "A bracket is missing its partner."
        }

        /**
         * Two operators appear together in a combination that has no meaning, such as `**` or `+/`. The range is
         * both operators, and any whitespace between them.
         *
         * @property operators The offending pair, such as `+*`.
         */
        public data class InvalidConsecutiveOperators(
            public val operators: String,
        ) : Reason() {
            override val message: String
                get() = "“${operators.secondCharacter}” can't follow “${operators.firstCharacter}”."
        }

        /**
         * The expression, or a parenthesized part of it, starts with `*` or `/`. The range is the operator.
         *
         * @property symbol The operator.
         */
        public data class StartsWithNonSumOrSubtractionOperator(
            public val symbol: String,
        ) : Reason() {
            override val message: String get() = "“$symbol” needs a value before it."
        }

        /**
         * The expression, or a parenthesized part of it, ends with an operator. The range is the operator.
         *
         * @property symbol The operator.
         */
        public data class EndsWithOperator(
            public val symbol: String,
        ) : Reason() {
            override val message: String get() = "“$symbol” needs a value after it."
        }

        /**
         * A number touches a bracket, two brackets touch, or two numbers are separated only by whitespace, with no
         * operator between them, as in `2(3 + 4)` or `1 2`. Implicit multiplication is not supported. The range is
         * the two characters, and any whitespace between them.
         *
         * @property characters The offending pair of characters, without the whitespace, such as `2(`.
         */
        public data class MissingOperator(
            public val characters: String,
        ) : Reason() {
            override val message: String
                get() =
                    "An operator is missing between “${characters.firstCharacter}” and " +
                        "“${characters.secondCharacter}”."
        }
    }
}

private val String.firstCharacter: String
    get() = characterAt(0)

private val String.secondCharacter: String
    get() = characterAt(if (isEmpty()) 0 else Character.charCount(codePointAt(0)))

/** The code point starting at [index], as a string, or an empty string past the end. */
private fun String.characterAt(index: Int): String =
    if (index >= length) "" else substring(index, index + Character.charCount(codePointAt(index)))
