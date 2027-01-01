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
import org.override.squeeze.feature.optimize.domain.usecase.OptimizeImages
import org.override.squeeze.feature.optimize.domain.usecase.ObserveLatestImageBatch
import org.override.squeeze.feature.optimize.domain.usecase.RunOptimization
import org.override.squeeze.feature.optimize.domain.model.OptimizationResult

class OptimizeViewModel(
    private val runOptimization: RunOptimization,
    private val optimizeImages: OptimizeImages? = null,
    observeLatestImageBatch: ObserveLatestImageBatch? = null,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ViewModel() {

    private val _uiState = MutableStateFlow(OptimizeUiState())
    val uiState: StateFlow<OptimizeUiState> = _uiState.asStateFlow()

    init {
        observeLatestImageBatch?.let { observe -> viewModelScope.launch {
            observe().collect { batch ->
                _uiState.update { it.copy(latestBatch = batch) }
            }
        } }
    }

    private val effectChannel = Channel<OptimizeEffect>(Channel.BUFFERED)
    val effects: Flow<OptimizeEffect> = effectChannel.receiveAsFlow()

    fun onIntent(intent: OptimizeIntent) {
        when (intent) {
            OptimizeIntent.StartClicked -> startOptimization()
            is OptimizeIntent.ImagesSelected -> optimizeImages(intent.uris)
            OptimizeIntent.ViewResultClicked -> {
                if (_uiState.value.result != null) {
                    effectChannel.trySend(OptimizeEffect.NavigateToResult)
                }
            }
        }
    }

    fun dismissResultSheet() {
        _uiState.update { it.copy(showResultSheet = false) }
    }

    private fun optimizeImages(uris: List<String>) {
        if (_uiState.value.isOptimizing || uris.isEmpty()) return
        val imageOptimizer = optimizeImages ?: return
        viewModelScope.launch {
            _uiState.update { it.copy(isOptimizing = true, errorMessage = null, hasError = false) }
            try {
                val startedAt = System.currentTimeMillis()
                val batch = withContext(ioDispatcher) { imageOptimizer(uris) }
                val durationSeconds = ((System.currentTimeMillis() - startedAt) / 1_000L).toInt()
                val savedMb = (batch.totalBytesSaved / BYTES_PER_MB).toInt()
                _uiState.update {
                    it.copy(
                        isOptimizing = false,
                        result = OptimizationResult(batch.images.size, savedMb, durationSeconds),
                        latestBatch = batch,
                        showResultSheet = true,
                    )
                }
            } catch (cancellation: CancellationException) {
                _uiState.update { it.copy(isOptimizing = false) }
                throw cancellation
            } catch (error: Exception) {
                _uiState.update {
                    it.copy(isOptimizing = false, errorMessage = error.message, hasError = true)
                }
            }
        }
    }

    private companion object {
        const val BYTES_PER_MB = 1_048_576L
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
