package io.github.peredaniel.mathexpression.sample.calculator

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import io.github.peredaniel.mathexpression.sample.theme.SampleTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculatorScreen(
    onBack: () -> Unit,
    viewModel: CalculatorViewModel = viewModel(),
) {
    val state = viewModel.state
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(state.errorMessage) {
        if (state.errorMessage != null) haptics.performHapticFeedback(HapticFeedbackType.Reject)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Calculator") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                },
            )
        },
    ) { padding ->
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp),
            modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp),
        ) {
            Spacer(Modifier.weight(1f))
            // Keeps the keypad a comfortable size on tablets and in landscape.
            val content = Modifier.widthIn(max = 480.dp).fillMaxWidth()
            Display(state, content)
            CalculatorKeypad(
                clearKeyTitle = state.clearKeyTitle,
                onKeyTap = { key ->
                    haptics.performHapticFeedback(HapticFeedbackType.KeyboardTap)
                    viewModel.keyTapped(key)
                },
                modifier = content,
            )
        }
    }
}

@Composable
private fun Display(
    state: CalculatorState,
    modifier: Modifier = Modifier,
) {
    Column(modifier, horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Text(
            CalculatorKey.displaySymbols(state.expression),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            // Like on phone calculators, a long expression shows its end, where the user is typing.
            overflow = TextOverflow.StartEllipsis,
            modifier = Modifier.semantics { contentDescription = "Expression: ${state.expression}" },
        )
        Text(
            CalculatorKey.displaySymbols(state.operationResult),
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Light,
            color =
                if (state.errorMessage == null) {
                    MaterialTheme.colorScheme.onSurface
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f)
                },
            maxLines = 1,
            autoSize = TextAutoSize.StepBased(minFontSize = 24.sp, maxFontSize = 76.sp),
            textAlign = TextAlign.End,
            modifier = Modifier.fillMaxWidth().semantics { contentDescription = "Result: ${state.operationResult}" },
        )
        AnimatedVisibility(visible = state.errorMessage != null) {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = MaterialTheme.colorScheme.error)
                Text(
                    state.errorMessage.orEmpty(),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.End,
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun CalculatorScreenPreview() {
    SampleTheme { CalculatorScreen(onBack = {}) }
}
