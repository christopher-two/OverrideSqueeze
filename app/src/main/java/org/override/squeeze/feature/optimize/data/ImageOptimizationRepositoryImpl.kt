package org.override.squeeze.feature.optimize.data

import android.content.Context
import java.io.File
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.json.Json
import org.override.squeeze.feature.optimize.domain.ImageOptimizationRepository
import org.override.squeeze.feature.optimize.domain.model.ImageOptimizationBatch

class ImageOptimizationRepositoryImpl(
    context: Context,
    private val engine: ImageOptimizationEngine,
) : ImageOptimizationRepository {
    private val storage = File(context.filesDir, "latest_image_optimization.json")
    private val latest = MutableStateFlow(readStored())

    override suspend fun optimize(uris: List<String>): ImageOptimizationBatch {
        val batch = engine.optimize(uris)
        storage.writeText(Json.encodeToString(batch))
        latest.value = batch
        return batch
    }

    override fun observeLatestBatch(): Flow<ImageOptimizationBatch?> = latest.asStateFlow()

    private fun readStored(): ImageOptimizationBatch? = runCatching {
        if (storage.exists()) Json.decodeFromString<ImageOptimizationBatch>(storage.readText()) else null
    }.getOrNull()
}
