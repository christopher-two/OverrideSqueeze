package org.override.squeeze.feature.result.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.override.squeeze.R
import org.override.squeeze.core.ui.theme.AppDimensions

@Composable
fun ResultScreen(
    uiState: ResultUiState,
    onIntent: (ResultIntent) -> Unit,
) {
    val result = uiState.lastResult

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(AppDimensions.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(AppDimensions.section),
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.compactItem)) {
            Text(
                text = stringResource(R.string.result_title),
                style = MaterialTheme.typography.headlineMedium,
            )
            Text(
                text = stringResource(R.string.result_subtitle),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
        if (uiState.isLoading) {
            Text(stringResource(R.string.result_loading), style = MaterialTheme.typography.bodyLarge)
        } else if (result == null) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(AppDimensions.content),
                    verticalArrangement = Arrangement.spacedBy(AppDimensions.item),
                ) {
                    Text(
                        text = stringResource(R.string.result_empty_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    Text(stringResource(R.string.result_empty_description))
                    Button(
                        onClick = { onIntent(ResultIntent.GoToOptimizeClicked) },
                    ) {
                        Text(stringResource(R.string.result_go_to_optimize_action))
                    }
                }
            }
        } else {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(AppDimensions.content),
                    verticalArrangement = Arrangement.spacedBy(AppDimensions.item),
                ) {
                    Text(
                        text = stringResource(R.string.result_latest_title),
                        style = MaterialTheme.typography.titleLarge,
                    )
                    ResultRow(
                        label = stringResource(R.string.result_files_optimized_label),
                        value = result.filesOptimized.toString(),
                    )
                    ResultRow(
                        label = stringResource(R.string.result_space_recovered_label),
                        value = stringResource(R.string.result_space_recovered_value, result.spaceRecoveredMb),
                    )
                    ResultRow(
                        label = stringResource(R.string.result_duration_label),
                        value = stringResource(R.string.result_duration_value, result.durationSeconds),
                    )
                    Text(
                        text = stringResource(R.string.result_total_runs, uiState.totalRuns),
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                    uiState.latestBatch?.let { batch ->
                        Text(stringResource(R.string.result_image_batch, batch.images.size))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(AppDimensions.compactItem)) {
                            items(batch.images) { image ->
                                Text(image.originalName, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ResultRow(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.compactItem / 4)) {
        Text(label, style = MaterialTheme.typography.labelLarge)
        Text(value, style = MaterialTheme.typography.headlineSmall)
    }
}
