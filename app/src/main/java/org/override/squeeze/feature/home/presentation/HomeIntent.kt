package org.override.squeeze.feature.home.presentation

sealed interface HomeIntent {
    data object OptimizeClicked : HomeIntent
    data object ResultClicked : HomeIntent
    data object SettingsClicked : HomeIntent
}
