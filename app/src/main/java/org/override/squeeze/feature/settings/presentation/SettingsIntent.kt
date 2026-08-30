package org.override.squeeze.feature.settings.presentation

sealed interface SettingsIntent {
    data class AutoOptimizeChanged(val enabled: Boolean) : SettingsIntent
    data class IncludeDownloadsChanged(val enabled: Boolean) : SettingsIntent
}
