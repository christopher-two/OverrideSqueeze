package org.override.squeeze.core.data

import kotlinx.coroutines.combine
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import org.override.squeeze.core.data.database.OptimizationRunDao
import org.override.squeeze.core.data.database.OptimizationRunEntity
import org.override.squeeze.core.data.preferences.AppPreferences
import org.override.squeeze.core.domain.SqueezeRepository
import org.override.squeeze.core.domain.model.AppSettings
import org.override.squeeze.core.domain.model.OptimizationResult
import org.override.squeeze.core.domain.model.OptimizationSummary

class RoomSqueezeRepository(
    private val optimizationRunDao: OptimizationRunDao,
    private val appPreferences: AppPreferences,
) : SqueezeRepository {

    override fun observeSummary(): Flow<OptimizationSummary> = combine(
        optimizationRunDao.observeTotalRuns(),
        optimizationRunDao.observeLatest(),
    ) { totalRuns, latestRun ->
        OptimizationSummary(
            totalRuns = totalRuns,
            lastResult = latestRun?.toDomain(),
        )
    }

    override fun observeSettings(): Flow<AppSettings> = appPreferences.settings

    override suspend fun runOptimization(): OptimizationResult {
        delay(450)
        val result = OptimizationResult(
            filesOptimized = 128,
            spaceRecoveredMb = 642,
            durationSeconds = 18,
        )
        optimizationRunDao.insert(
            OptimizationRunEntity(
                filesOptimized = result.filesOptimized,
                spaceRecoveredMb = result.spaceRecoveredMb,
                durationSeconds = result.durationSeconds,
            )
        )
        return result
    }

    override suspend fun setAutoOptimize(enabled: Boolean) {
        appPreferences.setAutoOptimize(enabled)
    }

    override suspend fun setIncludeDownloads(enabled: Boolean) {
        appPreferences.setIncludeDownloads(enabled)
    }
}

private fun OptimizationRunEntity.toDomain() = OptimizationResult(
    filesOptimized = filesOptimized,
    spaceRecoveredMb = spaceRecoveredMb,
    durationSeconds = durationSeconds,
)
