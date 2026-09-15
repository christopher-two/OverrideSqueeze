package org.override.squeeze.feature.optimize.domain

import kotlinx.coroutines.flow.Flow
import org.override.squeeze.feature.optimize.domain.model.ImageOptimizationBatch

interface ImageOptimizationRepository {
    suspend fun optimize(uris: List<String>): ImageOptimizationBatch

    fun observeLatestBatch(): Flow<ImageOptimizationBatch?>
}
