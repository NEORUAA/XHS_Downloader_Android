package com.neoruaa.xhsdn.data.storage

import java.io.File
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class StorageTreeDirectoryTest {
    private val primaryRoot = File("/mnt/primary")
    private val homeRoot = File("/mnt/primary/Documents")

    @Test
    fun resolvesPrimaryHomeAndSecondaryTrees() {
        assertEquals(
            File("/mnt/primary/Pictures/xhsdn"),
            resolve("primary:Pictures/xhsdn"),
        )
        assertEquals(
            File("/mnt/primary/Documents/Downloads"),
            resolve("home:Downloads"),
        )
        assertEquals(
            File("/mnt/1234-5678/DCIM/xhsdn"),
            resolve("1234-5678:DCIM/xhsdn"),
        )
    }

    @Test
    fun resolvesDocumentFilePathsForTimestampWrites() {
        assertEquals(
            File("/mnt/primary/Pictures/xhsdn/note.jpg"),
            resolve("primary:Pictures/xhsdn/note.jpg"),
        )
        assertEquals(
            File("/mnt/primary/Documents/Notes/note.jpg"),
            resolve("home:Notes/note.jpg"),
        )
        assertEquals(
            File("/mnt/1234-5678/Download/note.mp4"),
            resolve("1234-5678:Download/note.mp4"),
        )
        assertEquals(
            File("/storage/emulated/0/Pictures/xhsdn/note.jpg"),
            resolve("raw:/storage/emulated/0/Pictures/xhsdn/note.jpg"),
        )
    }

    @Test
    fun rejectsInvalidOrEscapingDocumentIds() {
        assertNull(resolve("invalid"))
        assertNull(resolve("primary:../outside"))
        assertNull(resolve("raw:/data/local/tmp"))
    }

    @Test
    fun validatesAndComparesPublishTimestampsAtSecondPrecision() {
        assertFalse(isValidPublishTimestamp(-1L))
        assertFalse(isValidPublishTimestamp(0L))
        assertFalse(isValidPublishTimestamp(999L))
        assertTrue(isValidPublishTimestamp(1_000L))
        assertTrue(isValidPublishTimestamp(1_700_000_000_456L))

        assertTrue(timestampsMatchAtSecondPrecision(1_700_000_000_000L, 1_700_000_000_456L))
        assertTrue(timestampsMatchAtSecondPrecision(1_700_000_000_999L, 1_700_000_000_001L))
        assertFalse(timestampsMatchAtSecondPrecision(1_700_000_001_000L, 1_700_000_000_999L))
        assertFalse(timestampsMatchAtSecondPrecision(null, 1_700_000_000_000L))
        assertFalse(timestampsMatchAtSecondPrecision(0L, 0L))

        assertTrue(secondsMatchTimestamp(1_700_000_000L, 1_700_000_000_456L))
        assertFalse(secondsMatchTimestamp(1_700_000_001L, 1_700_000_000_456L))
        assertFalse(secondsMatchTimestamp(null, 1_700_000_000_000L))
        assertFalse(secondsMatchTimestamp(0L, 500L))
    }

    private fun resolve(documentId: String): File? = resolveStorageTreeDirectory(
        documentId = documentId,
        primaryRoot = primaryRoot,
        homeRoot = homeRoot,
        secondaryRoot = { File("/mnt/$it") },
    )
}
