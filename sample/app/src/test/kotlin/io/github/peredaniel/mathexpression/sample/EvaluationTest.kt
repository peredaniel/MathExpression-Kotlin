package io.github.peredaniel.mathexpression.sample

import io.github.peredaniel.mathexpression.sample.evaluator.Evaluation
import io.github.peredaniel.mathexpression.sample.evaluator.ExampleExpression
import io.github.peredaniel.mathexpression.sample.evaluator.MathTransformation
import kotlin.test.Test
import kotlin.test.assertEquals

class EvaluationTest {
    @Test
    fun `the examples evaluate as their descriptions say`() {
        val expected =
            listOf(
                Evaluation.Result("9"),
                Evaluation.Result("2"),
                Evaluation.Result("54"),
                Evaluation.Result("5"),
                Evaluation.Invalid("2(3 + 4)", 0..1, "An operator is missing between “2” and “(”."),
                Evaluation.Invalid("(1 + 2", 0..0, "A bracket is missing its partner."),
            )
        assertEquals(expected, ExampleExpression.all.map { Evaluation.of(it.expression, it.transformation) })
    }

    @Test
    fun `nothing typed shows nothing`() {
        assertEquals(Evaluation.None, Evaluation.of("", MathTransformation.NUMERIC_VALUE_OR_ZERO))
        assertEquals(Evaluation.None, Evaluation.of("   ", MathTransformation.COUNT))
    }

    @Test
    fun `factorial only applies to non-negative integers`() {
        assertEquals(Evaluation.Result("120"), Evaluation.of("5!", MathTransformation.FACTORIAL))
        assertEquals(Evaluation.Result("1"), Evaluation.of("0!", MathTransformation.FACTORIAL))
        assertEquals(Evaluation.Result("0"), Evaluation.of("2.5! + x", MathTransformation.FACTORIAL))
    }

    @Test
    fun `results are formatted with up to six decimals, whatever the locale`() {
        assertEquals("0.333333", formatResult(1.0 / 3))
        assertEquals("2.5", formatResult(2.5))
        assertEquals("100000000000000000000", formatResult(1e20))
        assertEquals("-∞", formatResult(Double.NEGATIVE_INFINITY))
        assertEquals("NaN", formatResult(Double.NaN))
    }
}
