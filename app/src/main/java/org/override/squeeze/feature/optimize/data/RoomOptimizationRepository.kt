package org.override.squeeze.feature.optimize.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import org.override.squeeze.feature.optimize.data.database.OptimizationRunDao
import org.override.squeeze.feature.optimize.data.database.OptimizationRunEntity
import org.override.squeeze.feature.optimize.domain.OptimizationRepository
import org.override.squeeze.feature.optimize.domain.model.OptimizationResult
import org.override.squeeze.feature.optimize.domain.model.OptimizationSummary

class RoomOptimizationRepository(
    private val optimizationRunDao: OptimizationRunDao,
    private val optimizationEngine: FileOptimizationEngine,
) : OptimizationRepository {

    override fun observeSummary(): Flow<OptimizationSummary> = combine(
        optimizationRunDao.observeTotalRuns(),
        optimizationRunDao.observeLatest(),
    ) { totalRuns, latestRun ->
        OptimizationSummary(
            totalRuns = totalRuns,
            lastResult = latestRun?.toDomain(),
        )
    }

    override suspend fun runOptimization(includeDownloads: Boolean): OptimizationResult {
        val result = optimizationEngine.run(includeDownloads)
        optimizationRunDao.insert(
            OptimizationRunEntity(
                filesOptimized = result.filesOptimized,
                spaceRecoveredMb = result.spaceRecoveredMb,
                durationSeconds = result.durationSeconds,
            )
        )
        return result
    }

}

private fun OptimizationRunEntity.toDomain() = OptimizationResult(
    filesOptimized = filesOptimized,
    spaceRecoveredMb = spaceRecoveredMb,
    durationSeconds = durationSeconds,
)
