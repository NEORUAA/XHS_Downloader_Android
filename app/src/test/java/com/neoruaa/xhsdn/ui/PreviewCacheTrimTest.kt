package com.neoruaa.xhsdn.ui

import java.io.File
import kotlin.random.Random
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PreviewCacheTrimTest {

    private class FakeFile(
        parent: File,
        name: String,
        private val size: Long,
        private val timestamps: () -> Long,
        private val onDelete: (FakeFile) -> Unit = {},
    ) : File(parent, name) {
        var deleted = false
        override fun length(): Long = size
        override fun lastModified(): Long = timestamps()
        override fun delete(): Boolean {
            deleted = true
            onDelete(this)
            return true
        }
    }

    @Test
    fun trimReadsEachTimestampOnceSoConcurrentChangesCannotBreakSort() {
        // Other coroutines rewrite the previews directory while cleanup sorts
        // it; the comparator must use a snapshot, i.e. one read per file.
        val random = Random(42)
        val dir = File("build/tmp/preview-trim-test").apply { mkdirs() }
        val reads = HashMap<String, Int>()
        val files = Array(64) { i ->
            FakeFile(dir, "p$i", 1024L * 1024, {
                reads["p$i"] = (reads["p$i"] ?: 0) + 1
                random.nextLong()
            })
        }
        trimPreviewCache(files, files[0], 32L * 1024 * 1024)
        files.forEach { f ->
            assertTrue("${f.name} timestamp read ${reads[f.name]} times", (reads[f.name] ?: 0) <= 1)
        }
    }

    @Test
    fun trimDeletesOldestFirstAndKeepsCurrentFile() {
        val dir = File("build/tmp/preview-trim-test").apply { mkdirs() }
        val deletionOrder = mutableListOf<String>()
        // 40 files of 1 MiB, timestamps shuffled; index 0 is the newest and kept.
        val files = Array(40) { i ->
            FakeFile(dir, "p$i", 1024L * 1024, { (40 - i).toLong() }, { deletionOrder += it.name })
        }
        trimPreviewCache(files, files[0], 32L * 1024 * 1024)
        assertFalse(files[0].deleted)
        assertEquals(8, deletionOrder.size)
        assertEquals((39 downTo 32).map { "p$it" }, deletionOrder)
        assertTrue(files.drop(1).take(31).none { it.deleted })
    }
}