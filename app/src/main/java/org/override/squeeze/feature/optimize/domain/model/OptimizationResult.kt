package org.override.squeeze.feature.optimize.domain.model

data class OptimizationResult(
    val filesOptimized: Int,
    val spaceRecoveredMb: Int,
    val durationSeconds: Int,
)
