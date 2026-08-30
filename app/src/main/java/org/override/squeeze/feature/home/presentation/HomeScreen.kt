package org.override.squeeze.feature.home.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import org.override.squeeze.R
import org.override.squeeze.core.ui.components.ActionCard
import org.override.squeeze.core.ui.theme.AppDimensions

@Composable
fun HomeScreen(
    uiState: HomeUiState,
    onIntent: (HomeIntent) -> Unit,
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = AppDimensions.screenHorizontal, vertical = AppDimensions.screenVertical),
        verticalArrangement = Arrangement.spacedBy(AppDimensions.item),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.compactItem)) {
                Text(
                    text = stringResource(R.string.home_welcome_title),
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = stringResource(R.string.home_welcome_subtitle),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }
        item {
            SummaryCard(uiState = uiState)
        }
        item {
            Text(
                text = stringResource(R.string.home_quick_actions),
                style = MaterialTheme.typography.titleLarge,
            )
        }
        item {
            ActionCard(
                title = stringResource(R.string.home_optimize_title),
                description = stringResource(R.string.home_optimize_description),
                actionLabel = stringResource(R.string.home_optimize_action),
                onClick = { onIntent(HomeIntent.OptimizeClicked) },
            )
        }
        item {
            ActionCard(
                title = stringResource(R.string.home_result_title),
                description = stringResource(R.string.home_result_description),
                actionLabel = stringResource(R.string.home_result_action),
                onClick = { onIntent(HomeIntent.ResultClicked) },
            )
        }
        item {
            ActionCard(
                title = stringResource(R.string.home_settings_title),
                description = stringResource(R.string.home_settings_description),
                actionLabel = stringResource(R.string.home_settings_action),
                onClick = { onIntent(HomeIntent.SettingsClicked) },
            )
        }
    }
}

@Composable
private fun SummaryCard(uiState: HomeUiState) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer,
        ),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(
            modifier = Modifier.padding(AppDimensions.content),
            verticalArrangement = Arrangement.spacedBy(AppDimensions.item),
        ) {
            Text(
                text = stringResource(R.string.home_workspace_health),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                SummaryMetric(
                    label = stringResource(R.string.home_runs),
                    value = uiState.totalRuns.toString(),
                )
                SummaryMetric(
                    label = stringResource(R.string.home_files),
                    value = uiState.filesOptimized.toString(),
                )
                SummaryMetric(
                    label = stringResource(R.string.home_recovered),
                    value = stringResource(R.string.home_recovered_value, uiState.spaceRecoveredMb),
                )
            }
        }
    }
}

@Composable
private fun SummaryMetric(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(AppDimensions.compactItem / 2)) {
        Text(
            text = value,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}
