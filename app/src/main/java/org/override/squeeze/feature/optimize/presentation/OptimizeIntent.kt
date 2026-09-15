package org.override.squeeze.feature.optimize.presentation

sealed interface OptimizeIntent {
    data object StartClicked : OptimizeIntent
    data class ImagesSelected(val uris: List<String>) : OptimizeIntent
    data object ViewResultClicked : OptimizeIntent
}
