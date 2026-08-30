package org.override.squeeze.feature.optimize.domain.usecase

import org.override.squeeze.feature.optimize.domain.OptimizationRepository
import org.override.squeeze.feature.optimize.domain.model.OptimizationResult
import org.override.squeeze.feature.settings.domain.SettingsRepository
import kotlinx.coroutines.flow.first

class RunOptimization(
    private val repository: OptimizationRepository,
    private val settingsRepository: SettingsRepository,
) {
    suspend operator fun invoke(): OptimizationResult = repository.runOptimization(
        includeDownloads = settingsRepository.observeSettings().first().includeDownloads,
    )
}
