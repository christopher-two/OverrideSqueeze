package org.override.squeeze.feature.optimize.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import org.override.squeeze.R
import org.override.squeeze.core.ui.theme.AppDimensions

@Composable
fun OptimizeScreen(
    uiState: OptimizeUiState,
    onIntent: (OptimizeIntent) -> Unit,
) {
    val inProgressDescription = stringResource(R.string.optimize_in_progress)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(AppDimensions.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(AppDimensions.section),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(AppDimensions.compactItem),
        ) {
            Text(
                text = stringResource(R.string.optimize_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = stringResource(R.string.optimize_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                 modifier = Modifier.padding(AppDimensions.content),
                 verticalArrangement = Arrangement.spacedBy(AppDimensions.item),
            ) {
                Text(
                    text = stringResource(R.string.optimize_ready_title),
                    style = MaterialTheme.typography.titleLarge,
                )
                Text(
                    text = stringResource(R.string.optimize_ready_description),
                    style = MaterialTheme.typography.bodyMedium,
                )
                Button(
                    onClick = { onIntent(OptimizeIntent.StartClicked) },
                    enabled = !uiState.isOptimizing,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    if (uiState.isOptimizing) {
                        CircularProgressIndicator(
                            modifier = Modifier
                                 .size(20.dp)
                                .semantics {
                                    contentDescription = inProgressDescription
                                },
                            color = MaterialTheme.colorScheme.onPrimary,
                             strokeWidth = 2.dp,
                        )
                    } else {
                        Text(stringResource(R.string.optimize_start_action))
                    }
                }
            }
        }
        uiState.result?.let { result ->
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(AppDimensions.content),
                    verticalArrangement = Arrangement.spacedBy(AppDimensions.compactItem),
                ) {
                    Text(
                        text = stringResource(R.string.optimize_complete_title),
                        style = MaterialTheme.typography.titleMedium,
                    )
                    Text(stringResource(R.string.optimize_files_optimized, result.filesOptimized))
                    Text(stringResource(R.string.optimize_space_recovered, result.spaceRecoveredMb))
                    Button(
                        onClick = { onIntent(OptimizeIntent.ViewResultClicked) },
                    ) {
                        Text(stringResource(R.string.optimize_view_result_action))
                    }
                }
            }
        }
        if (uiState.isOptimizing) {
            Text(
                text = inProgressDescription,
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (uiState.hasError) {
            Text(
                text = uiState.errorMessage ?: stringResource(R.string.optimize_failed),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
