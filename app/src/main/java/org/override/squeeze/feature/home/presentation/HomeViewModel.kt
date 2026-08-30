package org.override.squeeze.feature.home.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import org.override.squeeze.feature.optimize.domain.usecase.ObserveOptimizationSummary

class HomeViewModel(
    observeOptimizationSummary: ObserveOptimizationSummary,
) : ViewModel() {

    private val effectChannel = Channel<HomeEffect>(Channel.BUFFERED)
    val effects: Flow<HomeEffect> = effectChannel.receiveAsFlow()

    val uiState: StateFlow<HomeUiState> = observeOptimizationSummary()
        .map { summary ->
            HomeUiState(
                totalRuns = summary.totalRuns,
                filesOptimized = summary.lastResult?.filesOptimized ?: 0,
                spaceRecoveredMb = summary.lastResult?.spaceRecoveredMb ?: 0,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = HomeUiState(),
        )

    fun onIntent(intent: HomeIntent) {
        val effect = when (intent) {
            HomeIntent.OptimizeClicked -> HomeEffect.NavigateToOptimize
            HomeIntent.ResultClicked -> HomeEffect.NavigateToResult
            HomeIntent.SettingsClicked -> HomeEffect.NavigateToSettings
        }
        effectChannel.trySend(effect)
    }
}
