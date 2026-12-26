package io.github.peredaniel.mathexpression.sample.evaluator

/** The transformations the evaluator offers, to turn the parts of an expression that are not numbers into numbers. */
enum class MathTransformation(
    val title: String,
    /** What the transformation does to the parts of an expression that are not numbers. */
    val summary: String,
    val function: (String) -> Double,
) {
    NUMERIC_VALUE_OR_ZERO(
        title = "Number or zero",
        summary = "Anything that is not a number counts as 0.",
        function = { it.toDoubleOrNull() ?: 0.0 },
    ),
    COUNT(
        title = "String count",
        summary = "Every non-numeric word is replaced by its number of characters, so \"abc\" counts as 3.",
        function = { it.length.toDouble() },
    ),
    FACTORIAL(
        title = "Factorial",
        summary =
            "Terms of the form n! are replaced by the factorial of n, which must be a non-negative integer, " +
                "so \"4!\" counts as 24.",
        function = { operand ->
            operand
                .takeIf { it.endsWith("!") }
                ?.dropLast(1)
                ?.toIntOrNull()
                ?.takeIf { it >= 0 }
                ?.let { factorial(it) }
                ?: 0.0
        },
    ),
}

private fun factorial(n: Int): Double = (2..n).fold(1.0) { product, factor -> product * factor }
