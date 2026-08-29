package org.override.squeeze.feature.settings

data class SettingsUiState(
    val autoOptimize: Boolean = true,
    val includeDownloads: Boolean = false,
)
