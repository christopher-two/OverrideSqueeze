package org.override.squeeze.feature.result

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.override.squeeze.core.domain.SqueezeRepository
import org.override.squeeze.core.domain.model.OptimizationResult

data class ResultUiState(
    val totalRuns: Int = 0,
    val lastResult: OptimizationResult? = null,
)

class ResultViewModel(
    repository: SqueezeRepository,
) : ViewModel() {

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
}
