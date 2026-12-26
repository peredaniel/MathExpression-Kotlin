package io.github.peredaniel.mathexpression.sample.evaluator

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.peredaniel.mathexpression.sample.theme.SampleTheme

@Composable
fun EvaluatorScreen(
    onBack: () -> Unit,
    viewModel: EvaluatorViewModel = viewModel(),
) {
    EvaluatorContent(
        expression = viewModel.expression,
        onExpressionChange = { viewModel.expression = it },
        transformation = viewModel.transformation,
        onTransformationChange = { viewModel.transformation = it },
        evaluation = viewModel.evaluation,
        onExampleTap = viewModel::apply,
        onBack = onBack,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EvaluatorContent(
    expression: String,
    onExpressionChange: (String) -> Unit,
    transformation: MathTransformation,
    onTransformationChange: (MathTransformation) -> Unit,
    evaluation: Evaluation,
    onExampleTap: (ExampleExpression) -> Unit,
    onBack: () -> Unit,
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Evaluator") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        LazyColumn(contentPadding = padding) {
            item {
                Column(
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.padding(vertical = 8.dp),
                ) {
                    ExpressionField(expression, onChange = onExpressionChange)
                    TransformationPicker(transformation, onSelect = onTransformationChange)
                    EvaluationCard(evaluation)
                    SectionTitle("Examples", Modifier.padding(horizontal = 16.dp).padding(top = 8.dp))
                }
            }
            items(ExampleExpression.all) { example ->
                ListItem(
                    onClick = { onExampleTap(example) },
                    trailingContent = { Text(example.transformation.title) },
                ) {
                    Text(example.expression, fontFamily = FontFamily.Monospace)
                }
            }
            item {
                Caption(
                    "Tap an example to evaluate it. The last two show validation errors.",
                    Modifier.padding(horizontal = 16.dp).padding(bottom = 16.dp),
                )
            }
        }
    }
}

@Composable
private fun ExpressionField(
    expression: String,
    onChange: (String) -> Unit,
) {
    OutlinedTextField(
        value = expression,
        onValueChange = onChange,
        label = { Text("Expression") },
        placeholder = { Text("(1 + 2) * 3", fontFamily = FontFamily.Monospace) },
        textStyle = MaterialTheme.typography.bodyLarge.copy(fontFamily = FontFamily.Monospace),
        singleLine = true,
        keyboardOptions =
            KeyboardOptions(
                keyboardType = KeyboardType.Ascii,
                capitalization = KeyboardCapitalization.None,
                autoCorrectEnabled = false,
                imeAction = ImeAction.Done,
            ),
        trailingIcon = {
            if (expression.isNotEmpty()) {
                IconButton(onClick = { onChange("") }) {
                    Icon(Icons.Default.Clear, contentDescription = "Clear expression")
                }
            }
        },
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
    )
}

@Composable
private fun TransformationPicker(
    selected: MathTransformation,
    onSelect: (MathTransformation) -> Unit,
) {
    Column(Modifier.padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        SectionTitle("Transformation")
        val options = MathTransformation.entries
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            options.forEachIndexed { index, transformation ->
                SegmentedButton(
                    selected = transformation == selected,
                    onClick = { onSelect(transformation) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = options.size),
                    // The fill shows the selection: a checkmark would leave too little room for the titles.
                    icon = {},
                ) {
                    Text(transformation.title, maxLines = 1)
                }
            }
        }
        Caption(selected.summary)
    }
}

@Composable
private fun EvaluationCard(evaluation: Evaluation) {
    Card(Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
        AnimatedContent(
            targetState = evaluation,
            contentKey = { it::class },
            label = "Evaluation",
            modifier = Modifier.padding(16.dp),
        ) { shown ->
            when (shown) {
                Evaluation.None -> {
                    Text("Type an expression to see its value.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }

                is Evaluation.Result -> {
                    Text(
                        shown.value,
                        style = MaterialTheme.typography.displaySmall,
                        maxLines = 1,
                        modifier = Modifier.semantics { contentDescription = "Result: ${shown.value}" },
                    )
                }

                is Evaluation.Invalid -> {
                    InvalidExpression(shown)
                }
            }
        }
    }
}

@Composable
private fun InvalidExpression(invalid: Evaluation.Invalid) {
    val error = MaterialTheme.colorScheme.error
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            highlighting(invalid.expression, invalid.range, error),
            fontFamily = FontFamily.Monospace,
            style = MaterialTheme.typography.bodyLarge,
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = error)
            Text(invalid.message, color = error)
        }
    }
}

/** The expression with the part that causes the problem highlighted: what [IntRange] ranges of errors are for. */
private fun highlighting(
    expression: String,
    range: IntRange,
    color: Color,
): AnnotatedString =
    buildAnnotatedString {
        append(expression)
        if (!range.isEmpty()) {
            addStyle(
                SpanStyle(color = color, background = color.copy(alpha = 0.15f), fontWeight = FontWeight.Bold),
                start = range.first,
                end = range.last + 1,
            )
        }
    }

@Composable
private fun SectionTitle(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text,
        style = MaterialTheme.typography.titleSmall,
        color = MaterialTheme.colorScheme.primary,
        modifier = modifier,
    )
}

@Composable
private fun Caption(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = modifier,
    )
}

@Preview(showBackground = true)
@Composable
private fun EvaluatorScreenPreview() {
    val expression = "2(3 + 4)"
    val transformation = MathTransformation.NUMERIC_VALUE_OR_ZERO
    SampleTheme {
        EvaluatorContent(
            expression = expression,
            onExpressionChange = {},
            transformation = transformation,
            onTransformationChange = {},
            evaluation = Evaluation.of(expression, transformation),
            onExampleTap = {},
            onBack = {},
        )
    }
}
