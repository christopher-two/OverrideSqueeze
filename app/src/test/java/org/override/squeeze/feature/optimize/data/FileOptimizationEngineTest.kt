package org.override.squeeze.feature.optimize.data

import java.io.File
import java.nio.file.Files
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class FileOptimizationEngineTest {
    @Test
    fun removesOnlyOldDisposableFiles() = runTest {
        val root = Files.createTempDirectory("override-squeeze-test").toFile()
        val disposable = File(root, "old.tmp").apply { writeBytes(ByteArray(2_000)) }
        disposable.setLastModified(System.currentTimeMillis() - 2 * 24 * 60 * 60 * 1_000L)
        val recent = File(root, "recent.tmp").apply { writeText("keep") }
        val important = File(root, "document.txt").apply { writeText("keep") }

        val result = FileOptimizationEngine(root, null).run(includeDownloads = false)

        assertEquals(1, result.filesOptimized)
        assertTrue(!disposable.exists())
        assertTrue(recent.exists())
        assertTrue(important.exists())
        root.deleteRecursively()
    }
}
