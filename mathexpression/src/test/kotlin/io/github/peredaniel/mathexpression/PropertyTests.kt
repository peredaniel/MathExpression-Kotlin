package io.github.peredaniel.mathexpression

import io.github.peredaniel.mathexpression.InvalidExpressionException.Reason
import org.junit.jupiter.api.DynamicTest
import org.junit.jupiter.api.DynamicTest.dynamicTest
import org.junit.jupiter.api.TestFactory
import kotlin.random.Random
import kotlin.test.assertTrue
import kotlin.test.fail

/** Property-based tests: thousands of generated inputs per run, from fixed seeds so that failures reproduce. */
class PropertyTests {
    private val seeds = 0L until 20L
    private val expressionsPerSeed = 250

    private fun perSeed(test: (seed: Long, random: Random) -> Unit): List<DynamicTest> =
        seeds.map { seed -> dynamicTest("seed $seed") { test(seed, SeededRandom(seed)) } }

    private fun same(
        actual: Double,
        expected: Double,
    ): Boolean = if (actual.isNaN()) expected.isNaN() else actual.toRawBits() == expected.toRawBits()

    /**
     * Every generated expression evaluates to exactly the value of the tree it was written from, bit for bit,
     * including the sign of zero. Any `NaN` matches any `NaN`.
     */
    @TestFactory
    fun `evaluation matches the reference`() =
        perSeed { seed, random ->
            repeat(expressionsPerSeed) {
                val tree = ExpressionTree.generate(depth = 6, random)
                val input = tree.render(random)
                val expected = tree.value
                val actual =
                    try {
                        MathExpression(input, ExpressionTree::transform).evaluate()
                    } catch (e: InvalidExpressionException) {
                        fail("Seed $seed: \"$input\" was rejected with ${e.reason}")
                    }
                assertTrue(same(actual, expected), "Seed $seed: \"$input\" gave $actual, expected $expected")
            }
        }

    /**
     * Arbitrary strings built from the characters the parser cares about either throw an
     * [InvalidExpressionException] or evaluate: they never crash or hang.
     */
    @TestFactory
    fun `arbitrary input never crashes`() =
        perSeed { _, random ->
            val alphabet = "0123456789.eE+-*/()() xy_\t"
            var accepted = 0
            repeat(expressionsPerSeed) {
                val input = String(CharArray(random.nextInt(0, 41)) { alphabet[random.nextInt(alphabet.length)] })
                MathExpression.parseOrNull(input)?.let {
                    it.evaluate()
                    accepted++
                }
            }
            // Sanity check that the generator reaches the evaluator, not only the validation errors.
            assertTrue(accepted > 0)
        }

    /** For arbitrary invalid strings, the range lies within the input and highlights what its reason names. */
    @TestFactory
    fun `error ranges point at the problem`() =
        perSeed { _, random ->
            val alphabet = "0123456789.+-*/()() xy\t"
            var rejected = 0
            repeat(expressionsPerSeed) {
                val input = String(CharArray(random.nextInt(0, 31)) { alphabet[random.nextInt(alphabet.length)] })
                val exception = invalidExpression(input) ?: return@repeat
                rejected++

                val range = exception.range
                assertTrue(range.first >= 0 && range.last < input.length, "\"$input\": range $range out of bounds")
                val highlighted = input.substring(range).filterNot { it.isWhitespace() }
                val expected =
                    when (val reason = exception.reason) {
                        Reason.EmptyExpression -> if (input.isBlank()) setOf("") else setOf("()")
                        Reason.MisplacedBrackets -> setOf(")")
                        Reason.UnevenOpeningClosingBracketNumber -> setOf("(", ")")
                        is Reason.InvalidConsecutiveOperators -> setOf(reason.operators)
                        is Reason.StartsWithNonSumOrSubtractionOperator -> setOf(reason.symbol)
                        is Reason.EndsWithOperator -> setOf(reason.symbol)
                        is Reason.MissingOperator -> setOf(reason.characters)
                    }
                assertTrue(highlighted in expected, "\"$input\": ${exception.reason} highlights \"$highlighted\"")
                // Only an input that is nothing but whitespace is highlighted with whitespace at its edges.
                if (!input.isBlank()) {
                    val text = input.substring(range)
                    assertTrue(
                        !text.first().isWhitespace() && !text.last().isWhitespace(),
                        "\"$input\": outer whitespace",
                    )
                }
            }
            assertTrue(rejected > 0)
        }

    /** Wrapping a valid expression in brackets, or adding whitespace around it, never changes its value. */
    @TestFactory
    fun `brackets and whitespace do not change the value`() =
        perSeed { _, random ->
            repeat(expressionsPerSeed) {
                val input = ExpressionTree.generate(depth = 4, random).render(random)
                val plain = MathExpression(input, ExpressionTree::transform).evaluate()
                val wrapped = MathExpression(" ( \n$input\t) ", ExpressionTree::transform).evaluate()
                assertTrue(same(plain, wrapped), "\"$input\"")
            }
        }
}

/**
 * A randomly generated expression, used as the reference for property-based tests.
 *
 * The tree knows its own value, computed directly with [Double] arithmetic, so it does not depend on any parser.
 * [render] writes it as a string with only the brackets that precedence and left associativity require, plus random
 * redundant brackets, signs and whitespace.
 */
private sealed class ExpressionTree {
    data class Number(
        val literal: String,
    ) : ExpressionTree()

    data class Variable(
        val name: String,
    ) : ExpressionTree()

    /** An operand with a run of signs in front of it, such as `-+-`. */
    data class Signed(
        val signs: String,
        val operand: ExpressionTree,
    ) : ExpressionTree()

    data class Binary(
        val operator: Operator,
        val left: ExpressionTree,
        val right: ExpressionTree,
    ) : ExpressionTree()

    data class Parenthesized(
        val inner: ExpressionTree,
    ) : ExpressionTree()

    enum class Operator(
        val symbol: String,
        val precedence: Int,
    ) {
        ADD("+", 1),
        SUBTRACT("-", 1),
        MULTIPLY("*", 2),
        DIVIDE("/", 2),
    }

    val value: Double
        get() =
            when (this) {
                is Number -> {
                    literal.toDouble()
                }

                is Variable -> {
                    transform(name)
                }

                is Signed -> {
                    if (signs.count { it == '-' } % 2 == 1) -operand.value else operand.value
                }

                is Binary -> {
                    when (operator) {
                        Operator.ADD -> left.value + right.value
                        Operator.SUBTRACT -> left.value - right.value
                        Operator.MULTIPLY -> left.value * right.value
                        Operator.DIVIDE -> left.value / right.value
                    }
                }

                is Parenthesized -> {
                    inner.value
                }
            }

    /** The precedence of the node as an operand: binary nodes have their operator's, anything else binds tighter. */
    private val precedence: Int get() = if (this is Binary) operator.precedence else 3

    fun render(random: Random): String {
        val tokens = mutableListOf<String>()
        appendTokens(tokens)
        return tokens.joinToString("") { whitespace(random) + it } + whitespace(random)
    }

    private fun appendTokens(tokens: MutableList<String>) {
        when (this) {
            is Number -> {
                tokens += literal
            }

            is Variable -> {
                tokens += name
            }

            is Signed -> {
                signs.forEach { tokens += it.toString() }
                operand.appendTokens(tokens, wrapped = operand.precedence < 3)
            }

            is Binary -> {
                left.appendTokens(tokens, wrapped = left.precedence < operator.precedence)
                tokens += operator.symbol
                right.appendTokens(tokens, wrapped = right.precedence <= operator.precedence)
            }

            is Parenthesized -> {
                inner.appendTokens(tokens, wrapped = true)
            }
        }
    }

    private fun appendTokens(
        tokens: MutableList<String>,
        wrapped: Boolean,
    ) {
        if (wrapped) tokens += "("
        appendTokens(tokens)
        if (wrapped) tokens += ")"
    }

    companion object {
        private val variables =
            mapOf(
                "x" to 2.0,
                "y" to -3.5,
                "rate" to 0.07,
                "n_1" to 12.0,
                "big" to 1e300,
                "tiny" to Double.MIN_VALUE,
                "zero" to 0.0,
            )
        private val variableNames = variables.keys.sorted()

        /** The value of an operand, the way the tests' transformation computes it. */
        fun transform(operand: String): Double = variables[operand] ?: Double.NaN

        fun generate(
            depth: Int,
            random: Random,
        ): ExpressionTree {
            val roll = random.nextInt(10)
            if (depth == 0 || roll < 3) return randomAtom(random)
            return when (roll) {
                3 -> {
                    Signed(randomSigns(random), generate(depth - 1, random))
                }

                4 -> {
                    Parenthesized(generate(depth - 1, random))
                }

                else -> {
                    Binary(
                        Operator.entries[random.nextInt(Operator.entries.size)],
                        generate(depth - 1, random),
                        generate(depth - 1, random),
                    )
                }
            }
        }

        private fun randomAtom(random: Random): ExpressionTree {
            if (random.nextInt(5) == 0) return Variable(variableNames[random.nextInt(variableNames.size)])
            val integer = random.nextInt(0, 1000)
            val fraction = random.nextInt(0, 1000)
            val exponent = random.nextInt(0, 31)
            val literal =
                when (random.nextInt(10)) {
                    in 0..3 -> "$integer"
                    in 4..5 -> "$integer.$fraction"
                    6 -> ".$fraction"
                    7 -> "$integer."
                    8 -> "$integer.${fraction}e-$exponent"
                    else -> "$integer${if (random.nextBoolean()) "E+" else "e"}$exponent"
                }
            return Number(literal)
        }

        private fun randomSigns(random: Random): String =
            String(
                CharArray(random.nextInt(1, 4)) {
                    if (random.nextBoolean()) '-' else '+'
                },
            )

        private fun whitespace(random: Random): String =
            when (random.nextInt(20)) {
                in 0..9 -> ""
                in 10..16 -> " "
                17 -> "  "
                18 -> "\t"
                else -> "\n"
            }
    }
}
