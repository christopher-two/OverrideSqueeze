package org.override.squeeze.feature.result.presentation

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

class ResultViewModel(
    observeOptimizationSummary: ObserveOptimizationSummary,
) : ViewModel() {

    private val effectChannel = Channel<ResultEffect>(Channel.BUFFERED)
    val effects: Flow<ResultEffect> = effectChannel.receiveAsFlow()

    val uiState: StateFlow<ResultUiState> = observeOptimizationSummary()
        .map { summary ->
            ResultUiState(
                isLoading = false,
                totalRuns = summary.totalRuns,
                lastResult = summary.lastResult,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ResultUiState(isLoading = true),
        )

    fun onIntent(intent: ResultIntent) {
        when (intent) {
            ResultIntent.GoToOptimizeClicked -> {
                effectChannel.trySend(ResultEffect.NavigateToOptimize)
            }
        }
    }
}
