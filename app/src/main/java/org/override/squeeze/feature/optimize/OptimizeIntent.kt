package org.override.squeeze.feature.optimize

sealed interface OptimizeIntent {
    data object StartClicked : OptimizeIntent
    data object ViewResultClicked : OptimizeIntent
}
