package org.override.squeeze.feature.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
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
import org.override.squeeze.core.navigation.Result
import org.override.squeeze.core.navigation.Settings

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onNavigate: (NavKey) -> Unit,
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                HomeEffect.NavigateToOptimize -> onNavigate(Optimize)
                HomeEffect.NavigateToResult -> onNavigate(Result)
                HomeEffect.NavigateToSettings -> onNavigate(Settings)
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxWidth(),
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Welcome to OverrideSqueeze",
                    style = MaterialTheme.typography.headlineMedium,
                )
                Text(
                    text = "Keep your workspace lean and ready.",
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
                text = "Quick actions",
                style = MaterialTheme.typography.titleLarge,
            )
        }
        item {
            ActionCard(
                title = "Optimize now",
                description = "Find and remove unnecessary weight from your workspace.",
                actionLabel = "Start",
                onClick = { viewModel.onIntent(HomeIntent.OptimizeClicked) },
            )
        }
        item {
            ActionCard(
                title = "Review results",
                description = "See the latest optimization summary and recovered space.",
                actionLabel = "View",
                onClick = { viewModel.onIntent(HomeIntent.ResultClicked) },
            )
        }
        item {
            ActionCard(
                title = "Configure settings",
                description = "Choose how automatic optimization should behave.",
                actionLabel = "Open",
                onClick = { viewModel.onIntent(HomeIntent.SettingsClicked) },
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
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Text(
                text = "Workspace health",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                SummaryMetric("Runs", uiState.totalRuns.toString())
                SummaryMetric("Files", uiState.filesOptimized.toString())
                SummaryMetric("Recovered", "${uiState.spaceRecoveredMb} MB")
            }
        }
    }
}

@Composable
private fun SummaryMetric(label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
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

@Composable
private fun ActionCard(
    title: String,
    description: String,
    actionLabel: String,
    onClick: () -> Unit,
) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Text(text = title, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            FilledTonalButton(onClick = onClick) {
                Text(actionLabel)
            }
        }
    }
}
