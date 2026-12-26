package io.github.peredaniel.mathexpression

import kotlin.math.pow
import kotlin.random.Random
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals

/**
 * The same formulas with each transformed operand: for every template, the expected value given the value of each
 * integer and of each transformed operand.
 */
private val transformationCases: List<Pair<String, (List<Double>) -> Double>> =
    listOf(
        Formula.Transformation.PRODUCT_OF_ADDITION to { v -> (v[0] + v[1]) * (v[2] + v[3]) },
        Formula.Transformation.PRODUCT_OF_SUBTRACTION to { v -> (v[0] - v[1]) * (v[2] - v[3]) },
        Formula.Transformation.PRODUCT_OF_ADDITION_WITH_SUBTRACTION to { v -> (v[0] + v[1]) * (v[2] - v[3]) },
        Formula.Transformation.DIVISION_OF_ADDITION_WITH_SUBTRACTION to { v -> (v[0] + v[1]) / (v[2] - v[3]) },
        Formula.Transformation.DIVISION_OF_PRODUCT_OF_ADDITIONS_WITH_PRODUCT_OF_SUBTRACTIONS to
            { v -> (v[0] + v[1]) * (v[2] + v[3]) / ((v[4] - v[5]) * (v[6] - v[7])) },
        Formula.Transformation.DIVISION_OF_CROSSED_PRODUCTS to
            { v -> (v[0] + v[1]) * (v[2] - v[3]) / ((v[4] + v[5]) * (v[6] - v[7])) },
    )

/**
 * Fills each template with random integers alternating with operands from [operand], and checks the result against
 * the expected value. Templates with two integers are also checked with the first integer and operand repeated,
 * which gives squares and the difference of two squares.
 */
private fun checkTransformation(
    operand: () -> Pair<String, Double>,
    transformation: (String) -> Double,
) {
    for ((template, expected) in transformationCases) {
        val placeholders = template.split("%d").size - 1
        val arguments = mutableListOf<Any>()
        val values = mutableListOf<Double>()
        repeat(placeholders) {
            val integer = Random.nextShort()
            val (text, value) = operand()
            arguments.addAll(listOf(integer, text))
            values.addAll(listOf(integer.toDouble(), value))
        }
        assertEvaluates(expected(values), formula(template, *arguments.toTypedArray()), places = 6, transformation)

        if (placeholders == 2) {
            // The same integer and operand on both sides: `(a + b) * (a + b)`, `(a + b) * (a - b)`...
            val repeated = arguments.take(2) + arguments.take(2)
            assertEvaluates(
                expected(values.take(2) + values.take(2)),
                formula(template, *repeated.toTypedArray()),
                places = 6,
                transformation,
            )
        }
    }
}

class CountTransformationTests {
    @Test
    fun `operands evaluate to their length`() {
        checkTransformation(
            operand = {
                val text = Random.nextString(Random.nextInt(5, 21))
                text to text.length.toDouble()
            },
            transformation = { it.length.toDouble() },
        )
    }
}

class FactorialTransformationTests {
    @Test
    fun `operands evaluate to their factorial`() {
        checkTransformation(
            operand = {
                val n = Random.nextInt(0, 11)
                "$n!" to n.factorial().toDouble()
            },
            transformation = { operand ->
                operand
                    .takeIf { it.endsWith("!") }
                    ?.dropLast(1)
                    ?.toIntOrNull()
                    ?.factorial()
                    ?.toDouble() ?: 0.0
            },
        )
    }
}

/**
 * Mathematical functions can be defined as transformations, with limitations: transformations are applied last,
 * when an operand is neither a number, an operator nor a parenthesized part. With exponentiation as `^`, only
 * non-negative bases work, because the sign of a base is read as an operator before the transformation sees it.
 * A negative exponent works when written in brackets: its value is spliced into the operand.
 */
class ExponentialTransformationTests {
    private val transformation: (String) -> Double = { operand ->
        val parts = operand.split("^")
        val base = parts.getOrNull(0)?.let { MathExpression.parseOrNull(it) }
        val exponent = parts.getOrNull(1)?.let { MathExpression.parseOrNull(it) }
        if (parts.size != 2 || base == null || exponent == null) 0.0 else base.evaluate().pow(exponent.evaluate())
    }

    private fun power(input: String): Double = evaluate(input, transformation)

    @Test
    fun `simple addition of exponentials`() {
        val (a, b, c, d) =
            listOf(
                Random.nextInt(0, 101),
                Random.nextInt(1, 5),
                Random.nextInt(0, 9),
                Random.nextInt(1, 16),
            )
        assertEquals(
            a.toDouble().pow(b) + c.toDouble().pow(d),
            power("($a ^ $b) + ($c ^ $d)"),
        )
    }

    @Test
    fun `addition of exponents`() {
        val (a, b, c) = listOf(Random.nextInt(0, 11), Random.nextInt(1, 8), Random.nextInt(1, 8))
        val product = power("($a^$b) * ($a^$c)")
        assertEquals(power("$a ^ ($b + $c)"), product)
        assertEquals(a.toDouble().pow(b + c), product)
    }

    @Test
    fun `addition of bases`() {
        val (a, b, c) = listOf(Random.nextInt(0, 51), Random.nextInt(0, 51), Random.nextInt(1, 6))
        assertEquals((a + b).toDouble().pow(c), power("($a + $b) ^ $c"))
    }

    @Test
    fun `simple product of exponentials`() {
        val (a, b, c, d) =
            listOf(
                Random.nextInt(0, 51),
                Random.nextInt(1, 6),
                Random.nextInt(0, 11),
                Random.nextInt(1, 9),
            )
        assertEquals(a.toDouble().pow(b) * c.toDouble().pow(d), power("($a^$b) * ($c^$d)"))
    }

    @Test
    fun `exponential of exponential`() {
        val (a, b, c) = listOf(Random.nextInt(0, 11), Random.nextInt(0, 8), Random.nextInt(1, 8))
        val nested = power("($a ^ $b) ^ $c")
        assertEquals(power("$a ^ ($b * $c)"), nested)
        assertEquals(a.toDouble().pow(b).pow(c), nested)
    }

    @Test
    fun `negative exponent`() {
        val (a, b) = listOf(Random.nextInt(0, 21), Random.nextInt(1, 7))
        // The bracket's value is spliced into the operand, so the transformation receives `a^-b`.
        val negative = power("$a^(-$b)")
        // `pow(a, -b)` and `1 / pow(a, b)` can differ in the last bit: Java's `pow` may be off by one unit in the last
        // place (ulp), as for 9^-3. That is floating-point rounding, not the parser.
        val expected = 1.0 / a.toDouble().pow(b)
        val ulp = Math.ulp(expected)
        assertEquals(power("1 / ($a^$b)"), negative, ulp)
        assertEquals(expected, negative, ulp)
    }

    @Test
    fun `negative base with even exponent gives the wrong result`() {
        val a = Random.nextInt(-20, 1) - 1
        val b = Random.nextEven(1..6)
        assertNotEquals(a.toDouble().pow(b), power("$a^$b"))
    }
}
