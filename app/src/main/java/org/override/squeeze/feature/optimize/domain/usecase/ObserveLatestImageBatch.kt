package org.override.squeeze.feature.optimize.domain.usecase

import kotlinx.coroutines.flow.Flow
import org.override.squeeze.feature.optimize.domain.ImageOptimizationRepository
import org.override.squeeze.feature.optimize.domain.model.ImageOptimizationBatch

class ObserveLatestImageBatch(private val repository: ImageOptimizationRepository) {
    operator fun invoke(): Flow<ImageOptimizationBatch?> = repository.observeLatestBatch()
}
