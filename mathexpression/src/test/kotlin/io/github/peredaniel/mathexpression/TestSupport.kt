package io.github.peredaniel.mathexpression

import java.util.Locale
import kotlin.math.abs
import kotlin.math.floor
import kotlin.math.pow
import kotlin.math.sign
import kotlin.random.Random
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import kotlin.test.fail

/** The exception `MathExpression(input)` throws, or `null` if the input is valid. */
internal fun invalidExpression(input: String): InvalidExpressionException? =
    try {
        MathExpression(input)
        null
    } catch (e: InvalidExpressionException) {
        e
    }

/** The value of [input], failing the test if it is not a valid expression. */
internal fun evaluate(
    input: String,
    transformation: (String) -> Double = { it.toDoubleOrNull() ?: 0.0 },
): Double =
    try {
        MathExpression(input, transformation).evaluate()
    } catch (e: InvalidExpressionException) {
        fail("\"$input\" was rejected: ${e.reason}")
    }

/**
 * Asserts that [input] evaluates to [expected]. With [places], both sides are rounded first, to tolerate the
 * rounding errors that floating-point arithmetic makes when operations are grouped differently.
 */
internal fun assertEvaluates(
    expected: Double,
    input: String,
    places: Int? = null,
    transformation: (String) -> Double = { it.toDoubleOrNull() ?: 0.0 },
) {
    val actual = evaluate(input, transformation)
    if (expected.isNaN()) {
        assertTrue(actual.isNaN(), "\"$input\" gave $actual, expected NaN")
    } else if (places == null) {
        assertEquals(expected, actual, "\"$input\"")
    } else {
        assertEquals(expected.roundedToPlaces(places), actual.roundedToPlaces(places), "\"$input\"")
    }
}

/** Fills a template with `%d` and `%s` placeholders, independently of the default locale. */
internal fun formula(
    template: String,
    vararg arguments: Any,
): String = String.format(Locale.ROOT, template, *arguments)

/** Rounds half away from zero, like Swift's `.toNearestOrAwayFromZero`. */
internal fun Double.roundedToPlaces(places: Int): Double {
    if (isInfinite() || isNaN()) return this
    val divisor = 10.0.pow(places)
    return sign * floor(abs(this * divisor) + 0.5) / divisor
}

internal fun Int.factorial(): Int = if (this > 1) this * (this - 1).factorial() else 1

internal fun Random.nextShort(): Int = nextInt(Short.MIN_VALUE.toInt(), Short.MAX_VALUE + 1)

internal fun Random.nextShortExcluding(excluded: Int): Int {
    while (true) {
        val value = nextShort()
        if (value != excluded) return value
    }
}

internal fun Random.nextEven(range: IntRange): Int {
    val value = nextInt(range.first, range.last + 1)
    return when {
        value % 2 == 0 -> value
        value > 0 -> value - 1
        else -> value + 1
    }
}

internal fun Random.nextString(length: Int): String {
    val letters = "abcdefghijklmnopqrstuvwxyzABCDEFGHIJKLMNOPQRSTUVWXYZ0123456789"
    return String(CharArray(length) { letters[nextInt(letters.length)] })
}

/**
 * A deterministic random number generator (SplitMix64), so that property-based tests generate the same inputs on
 * every run and failures reproduce.
 */
internal class SeededRandom(
    seed: Long,
) : Random() {
    private var state = seed

    override fun nextLong(): Long {
        state += -0x61c8864680b583ebL // 0x9E3779B97F4A7C15
        var z = state
        z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L // 0xBF58476D1CE4E5B9
        z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L // 0x94D049BB133111EB
        return z xor (z ushr 31)
    }

    override fun nextBits(bitCount: Int): Int = if (bitCount == 0) 0 else (nextLong() ushr (64 - bitCount)).toInt()
}

/** [input] quoted, with tabs and line breaks escaped, to name a test after it. */
internal fun quoted(input: String): String = "\"" + input.replace("\t", "\\t").replace("\n", "\\n") + "\""
