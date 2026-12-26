package io.github.peredaniel.mathexpression.sample.calculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.peredaniel.mathexpression.sample.theme.SampleTheme

/** A key of the calculator keypad. */
data class CalculatorKey(
    /** The string sent to the calculator, using the operators MathExpression understands. */
    val input: String,
    val role: Role,
) {
    enum class Role { DIGIT, FUNCTION, OPERATION }

    /** The symbol shown on the key. */
    val label: String
        get() = if (input == "+/-") "±" else displaySymbols(input)

    val accessibilityLabel: String
        get() =
            when (input) {
                "AC" -> "All clear"
                "C" -> "Clear"
                "(" -> "Open parenthesis"
                ")" -> "Close parenthesis"
                "/" -> "Divide"
                "*" -> "Multiply"
                "-" -> "Minus"
                "+" -> "Plus"
                "=" -> "Equals"
                "." -> "Decimal point"
                "+/-" -> "Change sign"
                else -> input
            }

    companion object {
        fun digit(input: String) = CalculatorKey(input, Role.DIGIT)

        fun function(input: String) = CalculatorKey(input, Role.FUNCTION)

        fun operation(input: String) = CalculatorKey(input, Role.OPERATION)

        /** Replaces the ASCII operators MathExpression parses with the symbols people expect to read. */
        fun displaySymbols(text: String): String = text.replace("*", "×").replace("/", "÷").replace("-", "−")
    }
}

@Composable
fun CalculatorKeypad(
    clearKeyTitle: String,
    onKeyTap: (String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val rows =
        listOf(
            listOf(
                CalculatorKey.function(clearKeyTitle),
                CalculatorKey.function("("),
                CalculatorKey.function(")"),
                CalculatorKey.operation("/"),
            ),
            listOf("7", "8", "9").map(CalculatorKey::digit) + CalculatorKey.operation("*"),
            listOf("4", "5", "6").map(CalculatorKey::digit) + CalculatorKey.operation("-"),
            listOf("1", "2", "3").map(CalculatorKey::digit) + CalculatorKey.operation("+"),
            listOf(
                CalculatorKey.digit("0"),
                CalculatorKey.digit("."),
                CalculatorKey.function("+/-"),
                CalculatorKey.operation("="),
            ),
        )
    Column(modifier, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        for (row in rows) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                for (key in row) {
                    KeypadButton(key, onClick = { onKeyTap(key.input) }, modifier = Modifier.weight(1f))
                }
            }
        }
    }
}

@Composable
private fun KeypadButton(
    key: CalculatorKey,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors =
        when (key.role) {
            CalculatorKey.Role.DIGIT -> {
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                    contentColor = MaterialTheme.colorScheme.onSurface,
                )
            }

            CalculatorKey.Role.FUNCTION -> {
                ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
                )
            }

            CalculatorKey.Role.OPERATION -> {
                ButtonDefaults.buttonColors()
            }
        }
    Button(
        onClick = onClick,
        shape = CircleShape,
        colors = colors,
        contentPadding = ButtonDefaults.TextButtonContentPadding,
        modifier =
            modifier
                .aspectRatio(1f)
                .semantics { contentDescription = key.accessibilityLabel },
    ) {
        Text(
            key.label,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = if (key.role == CalculatorKey.Role.OPERATION) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun CalculatorKeypadPreview() {
    SampleTheme { CalculatorKeypad(clearKeyTitle = "AC", onKeyTap = {}) }
}
