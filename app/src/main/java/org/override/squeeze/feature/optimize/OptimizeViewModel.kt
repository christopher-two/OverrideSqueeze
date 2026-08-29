package org.override.squeeze.feature.optimize

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import org.override.squeeze.core.domain.SqueezeRepository
import org.override.squeeze.core.domain.model.OptimizationResult

data class OptimizeUiState(
    val isOptimizing: Boolean = false,
    val result: OptimizationResult? = null,
    val errorMessage: String? = null,
)

class OptimizeViewModel(
    private val repository: SqueezeRepository,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OptimizeUiState())
    val uiState = _uiState.asStateFlow()

    fun optimize() {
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
