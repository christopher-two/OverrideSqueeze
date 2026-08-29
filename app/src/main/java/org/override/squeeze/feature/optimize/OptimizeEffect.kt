package org.override.squeeze.feature.optimize

sealed interface OptimizeEffect {
    data object NavigateToResult : OptimizeEffect
}
