package org.override.squeeze.feature.optimize.domain.model

import kotlinx.serialization.Serializable

object ImageMetadata {
    const val GPS = "gps"
    const val CAMERA = "camera"
    const val CAPTURE_DATE = "capture_date"
    const val EXIF = "exif"
}

@Serializable
data class ImageOptimizationBatch(
    val completedAt: Long,
    val images: List<OptimizedImage>,
) {
    val totalBytesSaved: Long
        get() = images.sumOf { it.originalBytes - it.optimizedBytes }
}

@Serializable
data class OptimizedImage(
    val originalName: String,
    val originalUri: String,
    val optimizedUri: String,
    val originalBytes: Long,
    val optimizedBytes: Long,
    val originalWidth: Int,
    val originalHeight: Int,
    val optimizedWidth: Int,
    val optimizedHeight: Int,
    val removedMetadata: List<String>,
)
