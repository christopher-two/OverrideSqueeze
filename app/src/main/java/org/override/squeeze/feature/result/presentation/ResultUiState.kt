package org.override.squeeze.feature.result.presentation

import org.override.squeeze.feature.optimize.domain.model.OptimizationResult

data class ResultUiState(
    val isLoading: Boolean = false,
    val totalRuns: Int = 0,
    val lastResult: OptimizationResult? = null,
)
