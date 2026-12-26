package io.github.peredaniel.mathexpression.sample.calculator

import io.github.peredaniel.mathexpression.InvalidExpressionException
import io.github.peredaniel.mathexpression.MathExpression
import io.github.peredaniel.mathexpression.sample.formatResult
import kotlin.math.abs
import kotlin.math.truncate

/** What the calculator shows. */
data class CalculatorState(
    /** The number being typed, or the last result. */
    val operationResult: String = "0",
    /** The expression typed so far, ending with `=` after an evaluation. */
    val expression: String = "",
    val clearKeyTitle: String = "AC",
    val errorMessage: String? = null,
)

/**
 * A basic calculator that builds an expression key by key and evaluates it with [MathExpression].
 *
 * It behaves like the calculators on phones: an operator after `=` continues from the result, a second operator
 * replaces the first, and a number or `(` right after `)` (or `(` right after a number) multiplies. MathExpression
 * rejects implicit multiplication, so the calculator adds the `*` itself. Invalid expressions that can still be typed,
 * such as an unclosed bracket, show the library's validation error.
 */
class Calculator {
    var state: CalculatorState = CalculatorState()
        private set

    /** The completed parts of the expression: numbers, operators and brackets. */
    private val tokens = mutableListOf<String>()

    /** The number being typed, as typed. */
    private var entry: String? = null

    /** The result of the last evaluation, while it is on screen. */
    private var result: Double? = null
    private var openBrackets = 0

    /** Handles a key press. After a validation error, the next key press starts a new calculation. */
    fun keyTapped(key: String) {
        if (state.errorMessage != null) {
            reset()
        }
        when (key) {
            "0", "1", "2", "3", "4", "5", "6", "7", "8", "9", "." -> typeDigit(key)
            "+/-" -> toggleSign()
            "+", "-", "*", "/" -> typeOperator(key)
            "(" -> openBracket()
            ")" -> closeBracket()
            "=" -> evaluate()
            "C" -> clearEntry()
            "AC" -> reset()
        }
        updateDisplay()
    }

    fun reset() {
        tokens.clear()
        entry = null
        result = null
        openBrackets = 0
        state = CalculatorState()
    }

    // Keys

    private fun clearEntry() {
        entry = null
        state = state.copy(operationResult = "0")
    }

    private fun typeDigit(digit: String) {
        startNewCalculationIfShowingResult()
        if (tokens.lastOrNull() == ")") {
            tokens += "*"
        }

        var number = entry ?: ""
        if (digit == ".") {
            if ("." in number) return
            number = if (number.isEmpty() || number == "-") "${number}0." else "$number."
        } else if (number == "0" || number == "-0") {
            number = number.dropLast(1) + digit
        } else {
            number += digit
        }
        entry = number
        state = state.copy(operationResult = number)
    }

    private fun toggleSign() {
        val result = result
        if (entry == null && result != null) {
            // Continue from the result, negated.
            tokens.clear()
            entry = token(result)
            this.result = null
        }
        val number = entry
        if (number == null || number == "0") return
        val toggled = if (number.startsWith("-")) number.drop(1) else "-$number"
        entry = toggled
        state = state.copy(operationResult = toggled)
    }

    private fun typeOperator(symbol: String) {
        result?.let {
            // Continue from the result.
            tokens.clear()
            tokens += token(it)
            result = null
        }
        commitEntry()
        if (tokens.isEmpty()) {
            // Like phone calculators, an operator first applies to the value on screen.
            tokens += state.operationResult
        } else if (isOperator(tokens.last())) {
            // A second operator replaces the first.
            tokens.removeAt(tokens.lastIndex)
        }
        tokens += symbol
    }

    private fun openBracket() {
        startNewCalculationIfShowingResult()
        commitEntry()
        val last = tokens.lastOrNull()
        if (last != null && (last == ")" || isNumber(last))) {
            tokens += "*"
        }
        tokens += "("
        openBrackets++
    }

    private fun closeBracket() {
        if (openBrackets == 0 || result != null) return
        commitEntry()
        tokens += ")"
        openBrackets--
    }

    private fun evaluate() {
        // Pressing `=` again keeps the result.
        if (result != null) return
        commitEntry()
        if (tokens.lastOrNull()?.let(::isOperator) == true) {
            // Like phone calculators, `8 - =` uses the value on screen: `8 - 8`.
            tokens += state.operationResult
        }
        if (tokens.isEmpty()) return

        val text = text(tokens)
        state =
            try {
                val value = MathExpression(text).evaluate()
                result = value
                state.copy(operationResult = formatResult(value), expression = "$text =")
            } catch (e: InvalidExpressionException) {
                state.copy(errorMessage = e.message, expression = text)
            }
    }

    // Helpers

    private fun commitEntry() {
        entry?.let {
            tokens += it
            entry = null
        }
    }

    private fun startNewCalculationIfShowingResult() {
        if (result != null) {
            tokens.clear()
            result = null
            openBrackets = 0
        }
    }

    private fun updateDisplay() {
        state = state.copy(clearKeyTitle = if (entry == null) "AC" else "C")
        if (result == null && state.errorMessage == null) {
            state = state.copy(expression = text(tokens))
        }
    }

    private companion object {
        /** Joins tokens with spaces, except inside brackets: `2 * (3 + 4)`. */
        fun text(tokens: List<String>): String =
            buildString {
                for (token in tokens) {
                    if (isNotEmpty() && last() != '(' && token != ")") append(' ')
                    append(token)
                }
            }

        fun isOperator(token: String): Boolean = token in setOf("+", "-", "*", "/")

        fun isNumber(token: String): Boolean = !isOperator(token) && token != "(" && token != ")"

        /** Writes a result so that MathExpression reads it back exactly, whatever the display format. */
        fun token(value: Double): String =
            if (abs(value) < 1e15 && truncate(value) == value) value.toLong().toString() else value.toString()
    }
}
