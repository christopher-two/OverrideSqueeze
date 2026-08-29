package org.override.squeeze.feature.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import org.override.squeeze.core.domain.SqueezeRepository

data class HomeUiState(
    val totalRuns: Int = 0,
    val filesOptimized: Int = 0,
    val spaceRecoveredMb: Int = 0,
)

class HomeViewModel(
    repository: SqueezeRepository,
) : ViewModel() {

    val uiState: StateFlow<HomeUiState> = repository.observeSummary()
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
}
