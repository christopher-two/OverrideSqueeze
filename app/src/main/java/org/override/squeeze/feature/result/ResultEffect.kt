package org.override.squeeze.feature.result

sealed interface ResultEffect {
    data object NavigateToOptimize : ResultEffect
}
