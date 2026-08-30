package org.override.squeeze.feature.optimize.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.override.squeeze.feature.optimize.domain.OptimizationRepository
import org.override.squeeze.feature.optimize.domain.model.OptimizationSummary

class ObserveOptimizationSummary(
    private val repository: OptimizationRepository,
) {
    operator fun invoke(): Flow<OptimizationSummary> = repository.observeSummary()
}
