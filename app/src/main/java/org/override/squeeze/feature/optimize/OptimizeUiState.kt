package org.override.squeeze.feature.optimize

import org.override.squeeze.core.domain.model.OptimizationResult

data class OptimizeUiState(
    val isOptimizing: Boolean = false,
    val result: OptimizationResult? = null,
    val errorMessage: String? = null,
)
