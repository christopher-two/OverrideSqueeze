package org.override.squeeze.feature.optimize.data

import android.content.ContentResolver
import android.content.ContentValues
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.provider.OpenableColumns
import androidx.exifinterface.media.ExifInterface
import java.io.File
import java.io.OutputStream
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.withContext
import org.override.squeeze.R
import org.override.squeeze.feature.optimize.domain.model.ImageMetadata
import org.override.squeeze.feature.optimize.domain.model.ImageOptimizationBatch
import org.override.squeeze.feature.optimize.domain.model.OptimizedImage

/**
 * Optimizes images without resizing them, removing metadata and encoding each image with the
 * smallest lossless/visually-lossless format available for its kind. Work is bounded and runs in
 * parallel so large selections do not exhaust memory while still finishing as fast as possible.
 */
class ImageOptimizationEngine(
    private val contentResolver: ContentResolver,
    private val cacheDir: File,
    private val resources: Resources,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val cpuDispatcher: CoroutineDispatcher = Dispatchers.Default.limitedParallelism(MAX_WORKERS),
) {

    suspend fun optimize(uris: List<String>): ImageOptimizationBatch = withContext(ioDispatcher) {
        require(uris.isNotEmpty()) { resources.getString(R.string.optimize_error_select_image) }
        val workDir = File(cacheDir, "image_optimization").apply { mkdirs() }
        val images = coroutineScope {
            uris.map { uriString ->
                async(cpuDispatcher) { optimizeOne(Uri.parse(uriString), workDir) }
            }.awaitAll()
        }.filterNotNull()
        require(images.isNotEmpty()) { resources.getString(R.string.optimize_error_no_compatible) }
        ImageOptimizationBatch(System.currentTimeMillis(), images)
    }

    private fun optimizeOne(uri: Uri, workDir: File): OptimizedImage? {
        val name = queryName(uri) ?: "image-${System.nanoTime()}.jpg"
        val mimeType = resolveMimeType(uri, name)
        if (mimeType == MIME_GIF) return null

        val originalBytes = querySize(uri)
        val removedMetadata = detectRemovedMetadata(uri)
        var bitmap: Bitmap? = null
        var tempFile: File? = null
        return try {
            val decoded = decodeBitmap(uri) ?: return null
            bitmap = decoded
            val width = decoded.width
            val height = decoded.height
            val (format, extension, outputMime) = chooseFormat(mimeType)
            val temp = File.createTempFile("optimized-", ".$extension", workDir)
            tempFile = temp
            val compressed = temp.outputStream().buffered().use { output ->
                decoded.compress(format, LOSSY_QUALITY, output)
            }
            if (!compressed) return null

            // If re-encoding did not actually save space, keep the original bytes untouched.
            val shouldKeepOriginal = originalBytes > 0L && temp.length() >= originalBytes
            if (shouldKeepOriginal) {
                val (outputUri, writtenBytes) = publishOriginal(uri, name, mimeType)
                OptimizedImage(
                    originalName = name,
                    originalUri = uri.toString(),
                    optimizedUri = outputUri.toString(),
                    originalBytes = originalBytes,
                    optimizedBytes = writtenBytes,
                    originalWidth = width,
                    originalHeight = height,
                    optimizedWidth = width,
                    optimizedHeight = height,
                    removedMetadata = emptyList(),
                )
            } else {
                val (outputUri, writtenBytes) = publishToMediaStore(
                    displayName = optimizedName(name, extension),
                    mimeType = outputMime,
                ) { output ->
                    temp.inputStream().buffered().use { input -> input.copyTo(output) }
                }
                OptimizedImage(
                    originalName = name,
                    originalUri = uri.toString(),
                    optimizedUri = outputUri.toString(),
                    originalBytes = originalBytes,
                    optimizedBytes = writtenBytes,
                    originalWidth = width,
                    originalHeight = height,
                    optimizedWidth = width,
                    optimizedHeight = height,
                    removedMetadata = removedMetadata,
                )
            }
        } catch (cancellation: CancellationException) {
            throw cancellation
        } catch (_: Exception) {
            null
        } catch (_: OutOfMemoryError) {
            null
        } finally {
            bitmap?.recycle()
            tempFile?.delete()
        }
    }

    private fun decodeBitmap(uri: Uri): Bitmap? = runCatching {
        val source = ImageDecoder.createSource(contentResolver, uri)
        ImageDecoder.decodeBitmap(source) { decoder, _, _ ->
            decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
        }
    }.getOrNull()

    private fun chooseFormat(mimeType: String): Triple<Bitmap.CompressFormat, String, String> {
        val losslessSource = mimeType in LOSSLESS_MIME_TYPES
        return when {
            losslessSource && Build.VERSION.SDK_INT >= Build.VERSION_CODES.R ->
                Triple(Bitmap.CompressFormat.WEBP_LOSSLESS, "webp", MIME_WEBP)

            losslessSource -> Triple(Bitmap.CompressFormat.PNG, "png", MIME_PNG)

            Build.VERSION.SDK_INT >= Build.VERSION_CODES.R ->
                Triple(Bitmap.CompressFormat.WEBP_LOSSY, "webp", MIME_WEBP)

            else -> Triple(Bitmap.CompressFormat.JPEG, "jpg", MIME_JPEG)
        }
    }

    private fun publishOriginal(uri: Uri, originalName: String, mimeType: String): Pair<Uri, Long> {
        val extension = originalName.substringAfterLast('.', "jpg")
        return publishToMediaStore(
            displayName = optimizedName(originalName, extension),
            mimeType = mimeType,
        ) { output ->
            val input = contentResolver.openInputStream(uri)
                ?: error(resources.getString(R.string.optimize_error_read_original))
            input.use { it.copyTo(output) }
        }
    }

    private inline fun publishToMediaStore(
        displayName: String,
        mimeType: String,
        write: (OutputStream) -> Long,
    ): Pair<Uri, Long> {
        val values = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
            put(MediaStore.Images.Media.MIME_TYPE, mimeType)
            put(
                MediaStore.Images.Media.RELATIVE_PATH,
                "${Environment.DIRECTORY_PICTURES}/$OUTPUT_FOLDER",
            )
            put(MediaStore.Images.Media.IS_PENDING, 1)
        }
        val collection = MediaStore.Images.Media.EXTERNAL_CONTENT_URI
        val outputUri = contentResolver.insert(collection, values)
            ?: error(resources.getString(R.string.optimize_error_create_output))
        try {
            val bytesWritten = contentResolver.openOutputStream(outputUri, "w")?.use(write)
                ?: error(resources.getString(R.string.optimize_error_open_output))
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            contentResolver.update(outputUri, values, null, null)
            return outputUri to bytesWritten
        } catch (error: Throwable) {
            contentResolver.delete(outputUri, null, null)
            throw error
        }
    }

    private fun resolveMimeType(uri: Uri, name: String): String =
        contentResolver.getType(uri)?.lowercase()
            ?: when (name.substringAfterLast('.', "").lowercase()) {
                "png" -> MIME_PNG
                "webp" -> MIME_WEBP
                "gif" -> MIME_GIF
                "bmp" -> "image/bmp"
                else -> MIME_JPEG
            }

    private fun detectRemovedMetadata(uri: Uri): List<String> = runCatching {
        contentResolver.openInputStream(uri)?.use { stream ->
            val exif = ExifInterface(stream)
            buildList {
                if (exif.latLong != null) add(ImageMetadata.GPS)
                if (exif.getAttribute(ExifInterface.TAG_MAKE) != null ||
                    exif.getAttribute(ExifInterface.TAG_MODEL) != null
                ) {
                    add(ImageMetadata.CAMERA)
                }
                if (exif.getAttribute(ExifInterface.TAG_DATETIME_ORIGINAL) != null ||
                    exif.getAttribute(ExifInterface.TAG_DATETIME) != null
                ) {
                    add(ImageMetadata.CAPTURE_DATE)
                }
                if (exif.getAttribute(ExifInterface.TAG_ORIENTATION) != null ||
                    exif.getAttribute(ExifInterface.TAG_FOCAL_LENGTH) != null ||
                    exif.getAttribute(ExifInterface.TAG_EXPOSURE_TIME) != null
                ) {
                    add(ImageMetadata.EXIF)
                }
            }
        }.orEmpty()
    }.getOrDefault(emptyList())

    private fun querySize(uri: Uri): Long = runCatching {
        contentResolver.openAssetFileDescriptor(uri, "r")?.use { descriptor ->
            descriptor.length.takeIf { it >= 0L }
        }
    }.getOrNull() ?: 0L

    private fun queryName(uri: Uri): String? = runCatching {
        contentResolver.query(
            uri,
            arrayOf(OpenableColumns.DISPLAY_NAME),
            null,
            null,
            null,
        )?.use { cursor ->
            if (cursor.moveToFirst()) cursor.getString(0) else null
        }
    }.getOrNull()

    private fun optimizedName(originalName: String, extension: String): String {
        val base = originalName.substringBeforeLast('.', originalName)
        return "$base-optimized.$extension"
    }

    private companion object {
        val MAX_WORKERS = Runtime.getRuntime().availableProcessors().coerceIn(1, 4)
        const val LOSSY_QUALITY = 92
        const val OUTPUT_FOLDER = "OverrideSqueeze"
        const val MIME_GIF = "image/gif"
        const val MIME_JPEG = "image/jpeg"
        const val MIME_PNG = "image/png"
        const val MIME_WEBP = "image/webp"
        val LOSSLESS_MIME_TYPES = setOf(MIME_PNG, MIME_WEBP, "image/bmp")
    }
}
