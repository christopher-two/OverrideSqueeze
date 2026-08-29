package org.override.squeeze.feature.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import org.override.squeeze.core.domain.SqueezeRepository

class ResultViewModel(
    repository: SqueezeRepository,
) : ViewModel() {

    private val effectChannel = Channel<ResultEffect>(Channel.BUFFERED)
    val effects: Flow<ResultEffect> = effectChannel.receiveAsFlow()

    val uiState: StateFlow<ResultUiState> = repository.observeSummary()
        .map { summary ->
            ResultUiState(
                totalRuns = summary.totalRuns,
                lastResult = summary.lastResult,
            )
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ResultUiState(),
        )

    fun onIntent(intent: ResultIntent) {
        when (intent) {
            ResultIntent.GoToOptimizeClicked -> {
                effectChannel.trySend(ResultEffect.NavigateToOptimize)
            }
        }
    }
}
