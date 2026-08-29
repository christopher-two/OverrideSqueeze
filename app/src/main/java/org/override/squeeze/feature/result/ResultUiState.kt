package org.override.squeeze.feature.result

import org.override.squeeze.core.domain.model.OptimizationResult

data class ResultUiState(
    val totalRuns: Int = 0,
    val lastResult: OptimizationResult? = null,
)
