package io.github.peredaniel.mathexpression.sample.evaluator

import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/** Evaluates the expression whenever it or the transformation changes. */
class EvaluatorViewModel : ViewModel() {
    var expression by mutableStateOf("")
    var transformation by mutableStateOf(MathTransformation.NUMERIC_VALUE_OR_ZERO)

    val evaluation: Evaluation by derivedStateOf { Evaluation.of(expression, transformation) }

    fun apply(example: ExampleExpression) {
        transformation = example.transformation
        expression = example.expression
    }
}
