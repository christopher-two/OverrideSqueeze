package org.override.squeeze.feature.optimize

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation3.runtime.NavKey
import org.override.squeeze.core.navigation.Result

@Composable
fun OptimizeScreen(
    viewModel: OptimizeViewModel,
    onNavigate: (NavKey) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                OptimizeEffect.NavigateToResult -> onNavigate(Result)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Text("Optimize", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Run a lightweight cleanup pass over your workspace.",
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Text("Ready when you are", style = MaterialTheme.typography.titleLarge)
                Text(
                    "The demo repository reports a deterministic result so the flow is ready for a real data source.",
                    style = MaterialTheme.typography.bodyMedium,
                )
                Button(
                    onClick = {
                        viewModel.onIntent(OptimizeIntent.StartClicked)
                    },
                    enabled = !uiState.isOptimizing,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (uiState.isOptimizing) {
                        CircularProgressIndicator()
                    } else {
                        Text("Start optimization")
                    }
                }
            }
        }
        uiState.result?.let { result ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Text("Optimization complete", style = MaterialTheme.typography.titleMedium)
                    Text("${result.filesOptimized} files optimized")
                    Text("${result.spaceRecoveredMb} MB recovered")
                    Button(
                        onClick = {
                            viewModel.onIntent(OptimizeIntent.ViewResultClicked)
                        },
                    ) {
                        Text("View full result")
                    }
                }
            }
        }
        uiState.errorMessage?.let { message ->
            Text(
                text = message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
