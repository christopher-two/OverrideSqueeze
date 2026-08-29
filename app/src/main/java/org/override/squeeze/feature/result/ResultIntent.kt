package org.override.squeeze.feature.result

sealed interface ResultIntent {
    data object GoToOptimizeClicked : ResultIntent
}
