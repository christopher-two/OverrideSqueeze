package org.override.squeeze.feature.result.presentation

import org.override.squeeze.feature.optimize.domain.model.OptimizationResult
import org.override.squeeze.feature.optimize.domain.model.ImageOptimizationBatch

data class ResultUiState(
    val isLoading: Boolean = false,
    val totalRuns: Int = 0,
    val lastResult: OptimizationResult? = null,
    val latestBatch: ImageOptimizationBatch? = null,
)
