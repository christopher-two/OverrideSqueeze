package org.override.squeeze.feature.optimize.domain.usecase

import org.override.squeeze.feature.optimize.domain.ImageOptimizationRepository
import org.override.squeeze.feature.optimize.domain.model.ImageOptimizationBatch

class OptimizeImages(private val repository: ImageOptimizationRepository) {
    suspend operator fun invoke(uris: List<String>): ImageOptimizationBatch = repository.optimize(uris)
}
