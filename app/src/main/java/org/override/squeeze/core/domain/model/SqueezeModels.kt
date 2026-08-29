package org.override.squeeze.core.domain.model

data class AppSettings(
    val autoOptimize: Boolean = true,
    val includeDownloads: Boolean = false,
)

data class OptimizationResult(
    val filesOptimized: Int,
    val spaceRecoveredMb: Int,
    val durationSeconds: Int,
)

data class OptimizationSummary(
    val totalRuns: Int = 0,
    val lastResult: OptimizationResult? = null,
)
