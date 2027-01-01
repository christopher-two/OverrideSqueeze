package org.override.squeeze.feature.optimize.domain.usecase

import org.override.squeeze.feature.optimize.domain.ImageOptimizationRepository
import org.override.squeeze.feature.optimize.domain.OptimizationRepository
import org.override.squeeze.feature.optimize.domain.model.ImageOptimizationBatch
import org.override.squeeze.feature.optimize.domain.model.OptimizationResult

class OptimizeImages(
    private val repository: ImageOptimizationRepository,
    private val optimizationRepository: OptimizationRepository? = null,
) {
    suspend operator fun invoke(uris: List<String>): ImageOptimizationBatch {
        val startedAt = System.currentTimeMillis()
        val batch = repository.optimize(uris)
        val durationSeconds = ((System.currentTimeMillis() - startedAt) / 1_000L).toInt()
        optimizationRepository?.recordResult(
            OptimizationResult(
                filesOptimized = batch.images.size,
                spaceRecoveredMb = (batch.totalBytesSaved / BYTES_PER_MB).toInt(),
                durationSeconds = durationSeconds,
            )
        )
        return batch
    }

    private companion object {
        const val BYTES_PER_MB = 1_048_576L
    }
}
