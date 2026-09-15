package org.override.squeeze.feature.optimize.data

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.File
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.override.squeeze.feature.optimize.domain.model.ImageOptimizationBatch
import org.override.squeeze.feature.optimize.domain.model.OptimizedImage

class ImageOptimizationEngine(
    private val contentResolver: ContentResolver,
    private val outputDir: File,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    suspend fun optimize(uris: List<String>): ImageOptimizationBatch = withContext(ioDispatcher) {
        outputDir.mkdirs()
        val images = uris.mapNotNull { uriString -> optimizeOne(Uri.parse(uriString)) }
        require(images.isNotEmpty()) { "No compatible images could be processed" }
        ImageOptimizationBatch(System.currentTimeMillis(), images)
    }

    private fun optimizeOne(uri: Uri): OptimizedImage? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        val bitmap = contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it)
        } ?: return null
        val name = queryName(uri) ?: "image-${System.currentTimeMillis()}"
        val output = File(outputDir, "${System.currentTimeMillis()}-${name.substringBeforeLast('.')}.jpg")
        output.outputStream().use { stream ->
            check(bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, stream))
        }
        bitmap.recycle()

        val originalBytes = contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length } ?: 0L
        return OptimizedImage(
            originalName = name,
            originalUri = uri.toString(),
            optimizedUri = Uri.fromFile(output).toString(),
            originalBytes = originalBytes,
            optimizedBytes = output.length(),
            originalWidth = bounds.outWidth,
            originalHeight = bounds.outHeight,
            optimizedWidth = bounds.outWidth,
            optimizedHeight = bounds.outHeight,
            removedMetadata = listOf("EXIF", "GPS", "camera details", "capture date"),
        )
    }

    private fun queryName(uri: Uri): String? = contentResolver.query(
        uri,
        arrayOf(android.provider.OpenableColumns.DISPLAY_NAME),
        null,
        null,
        null,
    )?.use { cursor ->
        if (cursor.moveToFirst()) cursor.getString(0) else null
    }

    private companion object {
        const val JPEG_QUALITY = 86
    }
}
