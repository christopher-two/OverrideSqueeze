package org.override.squeeze.feature.settings.presentation

data class SettingsUiState(
    val autoOptimize: Boolean = true,
    val includeDownloads: Boolean = false,
    val errorMessage: String? = null,
    val hasError: Boolean = false,
)
