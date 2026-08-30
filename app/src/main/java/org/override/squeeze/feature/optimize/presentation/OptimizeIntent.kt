package org.override.squeeze.feature.optimize.presentation

sealed interface OptimizeIntent {
    data object StartClicked : OptimizeIntent
    data object ViewResultClicked : OptimizeIntent
}
