package io.github.peredaniel.mathexpression.sample.evaluator

/** A ready-made expression for the evaluator, showing off one feature of the library. */
data class ExampleExpression(
    val expression: String,
    val transformation: MathTransformation,
) {
    companion object {
        val all: List<ExampleExpression> =
            listOf(
                ExampleExpression("(1 + 2) * 3", MathTransformation.NUMERIC_VALUE_OR_ZERO),
                ExampleExpression("10 / 4 - 0.5", MathTransformation.NUMERIC_VALUE_OR_ZERO),
                ExampleExpression("3! + 4! * 2", MathTransformation.FACTORIAL),
                ExampleExpression("abc + de * f", MathTransformation.COUNT),
                ExampleExpression("2(3 + 4)", MathTransformation.NUMERIC_VALUE_OR_ZERO),
                ExampleExpression("(1 + 2", MathTransformation.NUMERIC_VALUE_OR_ZERO),
            )
    }
}
