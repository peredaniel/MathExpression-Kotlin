package io.github.peredaniel.mathexpression.sample.calculator

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel

/** Keeps the [Calculator] across configuration changes, such as rotating the screen. */
class CalculatorViewModel : ViewModel() {
    private val calculator = Calculator()

    var state by mutableStateOf(calculator.state)
        private set

    fun keyTapped(key: String) {
        calculator.keyTapped(key)
        state = calculator.state
    }
}
