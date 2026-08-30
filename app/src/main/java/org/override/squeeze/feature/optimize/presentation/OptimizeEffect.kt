package org.override.squeeze.feature.optimize.presentation

sealed interface OptimizeEffect {
    data object NavigateToResult : OptimizeEffect
}
