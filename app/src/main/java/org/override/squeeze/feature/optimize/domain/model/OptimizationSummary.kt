package org.override.squeeze.feature.optimize.domain.model

data class OptimizationSummary(
    val totalRuns: Int = 0,
    val lastResult: OptimizationResult? = null,
)
