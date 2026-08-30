package org.override.squeeze.feature.settings.presentation

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import org.override.squeeze.R
import org.override.squeeze.core.ui.components.SettingRow
import org.override.squeeze.core.ui.theme.AppDimensions

@Composable
fun SettingsScreen(
    uiState: SettingsUiState,
    onIntent: (SettingsIntent) -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(AppDimensions.screenHorizontal),
        verticalArrangement = Arrangement.spacedBy(AppDimensions.compactItem),
    ) {
        Text(
            text = stringResource(R.string.settings_title),
            style = MaterialTheme.typography.headlineMedium,
        )
        Text(
            text = stringResource(R.string.settings_subtitle),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider(modifier = Modifier.padding(vertical = AppDimensions.item))
        SettingRow(
            title = stringResource(R.string.settings_auto_optimize_title),
            description = stringResource(R.string.settings_auto_optimize_description),
            checked = uiState.autoOptimize,
            onCheckedChange = { enabled ->
                onIntent(SettingsIntent.AutoOptimizeChanged(enabled))
            },
        )
        SettingRow(
            title = stringResource(R.string.settings_include_downloads_title),
            description = stringResource(R.string.settings_include_downloads_description),
            checked = uiState.includeDownloads,
            onCheckedChange = { enabled ->
                onIntent(SettingsIntent.IncludeDownloadsChanged(enabled))
            },
        )
        if (uiState.hasError) {
            Text(
                text = uiState.errorMessage ?: stringResource(R.string.settings_save_failed),
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.semantics {
                    liveRegion = LiveRegionMode.Polite
                },
            )
        }
    }
}
