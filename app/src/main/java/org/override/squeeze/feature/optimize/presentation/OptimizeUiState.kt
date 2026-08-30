package org.override.squeeze.feature.optimize.presentation

import org.override.squeeze.feature.optimize.domain.model.OptimizationResult

data class OptimizeUiState(
    val isOptimizing: Boolean = false,
    val result: OptimizationResult? = null,
    val errorMessage: String? = null,
    val hasError: Boolean = false,
)
