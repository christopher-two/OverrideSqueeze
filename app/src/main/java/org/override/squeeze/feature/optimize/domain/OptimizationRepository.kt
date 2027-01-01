package org.override.squeeze.feature.optimize.domain

import kotlinx.coroutines.flow.Flow
import org.override.squeeze.feature.optimize.domain.model.OptimizationResult
import org.override.squeeze.feature.optimize.domain.model.OptimizationSummary

interface OptimizationRepository {
    fun observeSummary(): Flow<OptimizationSummary>

    suspend fun runOptimization(includeDownloads: Boolean): OptimizationResult

    suspend fun recordResult(result: OptimizationResult) = Unit
}
