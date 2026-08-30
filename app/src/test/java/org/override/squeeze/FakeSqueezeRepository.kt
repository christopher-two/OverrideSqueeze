package org.override.squeeze

import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.override.squeeze.feature.optimize.domain.OptimizationRepository
import org.override.squeeze.feature.optimize.domain.model.OptimizationResult
import org.override.squeeze.feature.optimize.domain.model.OptimizationSummary
import org.override.squeeze.feature.settings.domain.SettingsRepository
import org.override.squeeze.feature.settings.domain.model.AppSettings

class FakeSqueezeRepository(
    initialSummary: OptimizationSummary = OptimizationSummary(),
    initialSettings: AppSettings = AppSettings(),
) : OptimizationRepository, SettingsRepository {

    private val summary = MutableStateFlow(initialSummary)
    private val settings = MutableStateFlow(initialSettings)

    var optimizationResult = OptimizationResult(
        filesOptimized = 128,
        spaceRecoveredMb = 642,
        durationSeconds = 18,
    )
    var optimizationError: Throwable? = null
    var optimizationGate: CompletableDeferred<Unit>? = null
    var optimizationCalls: Int = 0
        private set
    val autoOptimizeUpdates = mutableListOf<Boolean>()
    val includeDownloadsUpdates = mutableListOf<Boolean>()

    override fun observeSummary(): Flow<OptimizationSummary> = summary.asStateFlow()

    override fun observeSettings(): Flow<AppSettings> = settings.asStateFlow()

    override suspend fun runOptimization(includeDownloads: Boolean): OptimizationResult {
        optimizationCalls += 1
        optimizationGate?.await()
        optimizationError?.let { throw it }
        return optimizationResult
    }

    override suspend fun setAutoOptimize(enabled: Boolean) {
        autoOptimizeUpdates += enabled
        settings.value = settings.value.copy(autoOptimize = enabled)
    }

    override suspend fun setIncludeDownloads(enabled: Boolean) {
        includeDownloadsUpdates += enabled
        settings.value = settings.value.copy(includeDownloads = enabled)
    }

    fun emitSummary(value: OptimizationSummary) {
        summary.value = value
    }

    fun emitSettings(value: AppSettings) {
        settings.value = value
    }
}
