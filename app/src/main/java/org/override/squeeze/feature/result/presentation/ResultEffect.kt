package org.override.squeeze.feature.result.presentation

sealed interface ResultEffect {
    data object NavigateToOptimize : ResultEffect
}
