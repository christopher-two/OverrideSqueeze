package org.override.squeeze.feature.optimize

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.override.squeeze.core.domain.SqueezeRepository

class OptimizeViewModel(
    private val repository: SqueezeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OptimizeUiState())
    val uiState: StateFlow<OptimizeUiState> = _uiState.asStateFlow()

    private val effectChannel = Channel<OptimizeEffect>(Channel.BUFFERED)
    val effects: Flow<OptimizeEffect> = effectChannel.receiveAsFlow()

    fun onIntent(intent: OptimizeIntent) {
        when (intent) {
            OptimizeIntent.StartClicked -> startOptimization()
            OptimizeIntent.ViewResultClicked -> {
                if (_uiState.value.result != null) {
                    effectChannel.trySend(OptimizeEffect.NavigateToResult)
                }
            }
        }
    }

    private fun startOptimization() {
        if (_uiState.value.isOptimizing) return

        viewModelScope.launch {
            _uiState.update { it.copy(isOptimizing = true, errorMessage = null) }
            runCatching { repository.runOptimization() }
                .onSuccess { result ->
                    _uiState.update {
                        it.copy(isOptimizing = false, result = result)
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isOptimizing = false,
                            errorMessage = error.message ?: "Optimization failed",
                        )
                    }
                }
        }
    }
}
