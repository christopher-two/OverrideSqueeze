package org.override.squeeze.core.domain

import kotlinx.coroutines.flow.Flow
import org.override.squeeze.core.domain.model.AppSettings
import org.override.squeeze.core.domain.model.OptimizationResult
import org.override.squeeze.core.domain.model.OptimizationSummary

interface SqueezeRepository {
    fun observeSummary(): Flow<OptimizationSummary>

    fun observeSettings(): Flow<AppSettings>

    suspend fun runOptimization(): OptimizationResult

    suspend fun setAutoOptimize(enabled: Boolean)

    suspend fun setIncludeDownloads(enabled: Boolean)
}
