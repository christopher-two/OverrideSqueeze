package org.override.squeeze.feature.optimize.presentation

import org.override.squeeze.feature.optimize.domain.model.OptimizationResult
import org.override.squeeze.feature.optimize.domain.model.ImageOptimizationBatch

data class OptimizeUiState(
    val isOptimizing: Boolean = false,
    val result: OptimizationResult? = null,
    val latestBatch: ImageOptimizationBatch? = null,
    val showResultSheet: Boolean = false,
    val errorMessage: String? = null,
    val hasError: Boolean = false,
)
