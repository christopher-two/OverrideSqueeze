package org.override.squeeze.feature.optimize.data

import java.io.File
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import org.override.squeeze.feature.optimize.domain.model.OptimizationResult

/** Removes only stale, disposable files owned by this application. */
class FileOptimizationEngine(
    private val cacheDir: File,
    private val downloadsDir: File?,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    suspend fun run(includeDownloads: Boolean): OptimizationResult = withContext(ioDispatcher) {
        val startedAt = System.currentTimeMillis()
        val roots = buildList {
            add(cacheDir)
            if (includeDownloads) downloadsDir?.let(::add)
        }
        var files = 0
        var bytes = 0L
        val cutoff = startedAt - STALE_FILE_AGE_MS
        roots.filter(File::exists).forEach { root ->
            root.walkTopDown().forEach { file ->
                coroutineContext.ensureActive()
                if (!file.isFile || file.lastModified() > cutoff || !isDisposable(file)) return@forEach
                val size = file.length()
                if (file.delete()) {
                    files++
                    bytes += size
                }
            }
        }
        OptimizationResult(
            filesOptimized = files,
            spaceRecoveredMb = (bytes / BYTES_PER_MB).toInt(),
            durationSeconds = ((System.currentTimeMillis() - startedAt) / 1_000L).toInt(),
        )
    }

    private fun isDisposable(file: File): Boolean =
        file.extension.lowercase() in setOf("tmp", "temp", "cache", "log")

    private companion object {
        const val BYTES_PER_MB = 1_048_576L
        const val STALE_FILE_AGE_MS = 24 * 60 * 60 * 1_000L
    }
}
