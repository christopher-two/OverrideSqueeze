package org.override.squeeze.feature.home

sealed interface HomeEffect {
    data object NavigateToOptimize : HomeEffect
    data object NavigateToResult : HomeEffect
    data object NavigateToSettings : HomeEffect
}
