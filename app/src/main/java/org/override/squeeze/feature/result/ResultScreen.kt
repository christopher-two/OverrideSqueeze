package org.override.squeeze.feature.result

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import org.override.squeeze.core.navigation.Optimize

@Composable
fun ResultScreen(
    viewModel: ResultViewModel,
    onNavigate: (NavKey) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val result = uiState.lastResult

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                ResultEffect.NavigateToOptimize -> onNavigate(Optimize)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Result", style = MaterialTheme.typography.headlineMedium)
            Text(
                "A clear snapshot of your latest optimization run.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (result == null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("No optimization yet", style = MaterialTheme.typography.titleLarge)
                    Text("Run your first optimization to see the result here.")
                    Button(
                        onClick = {
                            viewModel.onIntent(ResultIntent.GoToOptimizeClicked)
                        },
                    ) {
                        Text("Go to Optimize")
                    }
                }
            }
        } else {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Text("Latest run", style = MaterialTheme.typography.titleLarge)
                    ResultRow("Files optimized", result.filesOptimized.toString())
                    ResultRow("Space recovered", "${result.spaceRecoveredMb} MB")
                    ResultRow("Duration", "${result.durationSeconds} seconds")
                    Text(
                        "Total runs: ${uiState.totalRuns}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Text(value, style = MaterialTheme.typography.headlineSmall)
    }
}
