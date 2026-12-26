package io.github.peredaniel.mathexpression.sample.menu

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import io.github.peredaniel.mathexpression.sample.Destination
import io.github.peredaniel.mathexpression.sample.theme.SampleTheme

private data class MenuEntry(
    val destination: Destination,
    val title: String,
    val summary: String,
)

private val entries =
    listOf(
        MenuEntry(
            Destination.Calculator,
            "Calculator",
            "A simple calculator, similar to the one on your phone, for everyday computations.",
        ),
        MenuEntry(
            Destination.Evaluator,
            "Evaluator",
            "Evaluate any expression as you type, optionally using a transformation to turn words into numbers.",
        ),
    )

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MenuScreen(onOpen: (Destination) -> Unit) {
    Scaffold(topBar = { TopAppBar(title = { Text("MathExpression") }) }) { padding ->
        LazyColumn(contentPadding = padding) {
            items(entries) { entry ->
                ListItem(
                    onClick = { onOpen(entry.destination) },
                    supportingContent = { Text(entry.summary) },
                ) {
                    Text(entry.title, style = MaterialTheme.typography.titleMedium)
                }
            }
            item {
                Column(Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                    Text(
                        "Both screens are built on MathExpression, which parses and evaluates arithmetic " +
                            "expressions given as text.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Preview
@Composable
private fun MenuScreenPreview() {
    SampleTheme { MenuScreen(onOpen = {}) }
}
