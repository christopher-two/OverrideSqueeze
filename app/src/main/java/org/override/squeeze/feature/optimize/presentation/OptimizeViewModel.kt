package org.override.squeeze.feature.optimize.presentation

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.override.squeeze.feature.optimize.domain.usecase.RunOptimization

class OptimizeViewModel(
    private val runOptimization: RunOptimization,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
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
            _uiState.update {
                it.copy(
                    isOptimizing = true,
                    errorMessage = null,
                    hasError = false,
                )
            }
            try {
                val result = withContext(ioDispatcher) { runOptimization() }
                _uiState.update {
                    it.copy(isOptimizing = false, result = result)
                }
            } catch (cancellation: CancellationException) {
                _uiState.update { it.copy(isOptimizing = false) }
                throw cancellation
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(
                        isOptimizing = false,
                        errorMessage = error.message,
                        hasError = true,
                    )
                }
            }
        }
    }
}
