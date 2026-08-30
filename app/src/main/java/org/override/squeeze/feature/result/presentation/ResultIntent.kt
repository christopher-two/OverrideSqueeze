package org.override.squeeze.feature.result.presentation

sealed interface ResultIntent {
    data object GoToOptimizeClicked : ResultIntent
}
