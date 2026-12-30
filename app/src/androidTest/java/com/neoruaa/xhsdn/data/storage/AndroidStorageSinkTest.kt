package com.neoruaa.xhsdn.data.storage

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Color
import android.media.ExifInterface
import android.os.Environment
import android.provider.MediaStore
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import com.neoruaa.xhsdn.utils.decodeSampledBitmap
import com.neoruaa.xhsdn.utils.deleteStoredMedia
import com.neoruaa.xhsdn.utils.storedMediaExists
import java.io.ByteArrayOutputStream
import java.io.File
import org.junit.Assert.assertArrayEquals
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AndroidStorageSinkTest {
    private val context = ApplicationProvider.getApplicationContext<Context>()

    @Test
    @SdkSuppress(minSdkVersion = 29)
    fun mediaStoreResultCanBeReadPreviewedAndDeletedByUri() {
        val sink = AndroidStorageSink(context)
        var stored: StoredMediaRef? = null
        try {
            val ref = sink.store(
                destination = StorageDestination.DefaultMediaStore,
                displayName = "storage_sink_test_${System.nanoTime()}.png",
                mimeType = "image/png",
                writer = StorageStreamWriter { output ->
                    val bitmap = Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888)
                    try {
                        bitmap.eraseColor(Color.RED)
                        assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output))
                    } finally {
                        bitmap.recycle()
                    }
                },
            )
            stored = ref

            assertTrue(ref.uri.startsWith("content://media/"))
            val publishTime = 1_700_000_000_456L
            assertTrue(sink.writeTimestamp(ref, publishTime))
            assertTrue(sink.writeTimestamp(ref, publishTime))
            assertFalse(sink.writeTimestamp(ref, 0L))
            assertFalse(sink.writeTimestamp(ref, -1L))
            context.contentResolver.query(
                ref.androidUri,
                arrayOf(
                    MediaStore.MediaColumns.DATE_MODIFIED,
                    MediaStore.Images.ImageColumns.DATE_TAKEN,
                ),
                null,
                null,
                null,
            )!!.use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(publishTime / 1000L, cursor.getLong(0))
                assertEquals(publishTime / 1000L, cursor.getLong(1) / 1000L)
            }
            assertTrue(context.storedMediaExists(ref))
            assertNotNull(context.decodeSampledBitmap(ref, 32, 32))
            assertTrue(context.deleteStoredMedia(ref))
            assertFalse(context.storedMediaExists(ref))
            assertFalse(sink.writeTimestamp(ref, publishTime))
            stored = null
        } finally {
            stored?.let(context::deleteStoredMedia)
        }
    }

    @Test
    @SdkSuppress(minSdkVersion = 29)
    fun mediaStoreTimestampSupportsVideoTextAndPreservesEmbeddedExif() {
        val sink = AndroidStorageSink(context)
        val publishTime = 1_700_000_000_456L
        val storedRefs = mutableListOf<StoredMediaRef>()
        try {
            val videoBytes = InstrumentationRegistry.getInstrumentation().context.assets
                .open("live_photo_av.mp4")
                .use { it.readBytes() }
            val videoRef = sink.store(
                destination = StorageDestination.DefaultMediaStore,
                displayName = "storage_sink_video_${System.nanoTime()}.mp4",
                mimeType = "video/mp4",
                sizeBytes = videoBytes.size.toLong(),
            ) { it.write(videoBytes) }
            storedRefs += videoRef
            assertTrue(sink.writeTimestamp(videoRef, publishTime))
            context.contentResolver.query(
                videoRef.androidUri,
                arrayOf(
                    MediaStore.MediaColumns.DATE_MODIFIED,
                    MediaStore.Video.VideoColumns.DATE_TAKEN,
                ),
                null,
                null,
                null,
            )!!.use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(publishTime / 1000L, cursor.getLong(0))
                assertEquals(publishTime / 1000L, cursor.getLong(1) / 1000L)
            }
            sink.open(videoRef)!!.use { assertArrayEquals(videoBytes, it.readBytes()) }

            val textBytes = "note publish timestamp test".toByteArray()
            val textRef = sink.store(
                destination = StorageDestination.DefaultMediaStore,
                displayName = "storage_sink_note_${System.nanoTime()}.txt",
                mimeType = "text/plain",
                sizeBytes = textBytes.size.toLong(),
            ) { it.write(textBytes) }
            storedRefs += textRef
            assertTrue(sink.writeTimestamp(textRef, publishTime))
            context.contentResolver.query(
                textRef.androidUri,
                arrayOf(MediaStore.MediaColumns.DATE_MODIFIED),
                null,
                null,
                null,
            )!!.use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(publishTime / 1000L, cursor.getLong(0))
            }

            val exifJpegBytes = createJpegWithOriginalExifDate()
            val exifRef = sink.store(
                destination = StorageDestination.DefaultMediaStore,
                displayName = "storage_sink_exif_${System.nanoTime()}.jpg",
                mimeType = "image/jpeg",
                sizeBytes = exifJpegBytes.size.toLong(),
            ) { it.write(exifJpegBytes) }
            storedRefs += exifRef
            assertTrue(sink.writeTimestamp(exifRef, publishTime))
            context.contentResolver.query(
                exifRef.androidUri,
                arrayOf(MediaStore.MediaColumns.DATE_MODIFIED),
                null,
                null,
                null,
            )!!.use { cursor ->
                assertTrue(cursor.moveToFirst())
                assertEquals(publishTime / 1000L, cursor.getLong(0))
            }
            sink.open(exifRef)!!.use { assertArrayEquals(exifJpegBytes, it.readBytes()) }
        } finally {
            storedRefs.forEach(context::deleteStoredMedia)
        }
    }

    @Test
    fun legacyFileRefUpdatesDiskTimestampAndRejectsMissingOrInvalid() {
        val sink = AndroidStorageSink(context)
        val publishTime = 1_700_000_000_456L
        val file = File(context.cacheDir, "timestamp_legacy_ref_${System.nanoTime()}.txt")
        try {
            file.writeText("timestamp test")
            val ref = StoredMediaRef.fromLegacyFile(file, "text/plain")
            assertTrue(sink.writeTimestamp(ref, publishTime))
            assertEquals(publishTime / 1000L, file.lastModified() / 1000L)
            assertFalse(sink.writeTimestamp(ref, 0L))
            assertFalse(sink.writeTimestamp(ref, -5_000L))
            assertEquals(publishTime / 1000L, file.lastModified() / 1000L)
            assertTrue(file.delete())
            assertFalse(sink.writeTimestamp(ref, publishTime))
        } finally {
            file.delete()
        }
    }

    @Test
    @SdkSuppress(minSdkVersion = 24, maxSdkVersion = 28)
    fun legacyResultUsesPublicPathAndCanBeReadPreviewedAndDeleted() {
        assertEquals("Public storage validation requires WRITE_EXTERNAL_STORAGE",
            PackageManager.PERMISSION_GRANTED, context.checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE))
        assertEquals("Public storage validation requires READ_EXTERNAL_STORAGE",
            PackageManager.PERMISSION_GRANTED, context.checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE))
        val bitmap = Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888)
        val bytes = try {
            bitmap.eraseColor(Color.RED)
            ByteArrayOutputStream().use { output ->
                assertTrue(bitmap.compress(Bitmap.CompressFormat.PNG, 100, output))
                output.toByteArray()
            }
        } finally {
            bitmap.recycle()
        }
        val sink = AndroidStorageSink(context)
        var stored: StoredMediaRef? = null
        try {
            val ref = sink.store(
                destination = StorageDestination.DefaultMediaStore,
                displayName = "legacy_storage_sink_test_${System.nanoTime()}.png",
                mimeType = "image/png",
                sizeBytes = bytes.size.toLong(),
                writer = StorageStreamWriter { it.write(bytes) },
            )
            stored = ref
            val file = File(checkNotNull(ref.legacyPath))
            val publicDirectory = File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_PICTURES), "xhsdn")
            assertEquals(publicDirectory.canonicalFile, file.canonicalFile.parentFile)
            assertEquals(bytes.size.toLong(), ref.sizeBytes)
            val publishTime = 1_700_000_000_456L
            assertTrue(sink.writeTimestamp(ref, publishTime))
            assertEquals(publishTime / 1000L, file.lastModified() / 1000L)
            assertTrue(context.storedMediaExists(ref))
            sink.open(ref)!!.use { assertArrayEquals(bytes, it.readBytes()) }
            val preview = context.decodeSampledBitmap(ref, 32, 32)
            assertNotNull(preview)
            preview?.recycle()
            assertTrue(context.deleteStoredMedia(ref))
            assertFalse(context.storedMediaExists(ref))
            assertFalse(file.exists())
            stored = null
        } finally {
            stored?.let(context::deleteStoredMedia)
        }
    }

    private fun createJpegWithOriginalExifDate(): ByteArray {
        val bitmap = Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888)
        val raw = try {
            bitmap.eraseColor(Color.BLUE)
            ByteArrayOutputStream().use { output ->
                assertTrue(bitmap.compress(Bitmap.CompressFormat.JPEG, 95, output))
                output.toByteArray()
            }
        } finally {
            bitmap.recycle()
        }
        val temp = File(context.cacheDir, "exif_fixture_${System.nanoTime()}.jpg")
        return try {
            temp.writeBytes(raw)
            ExifInterface(temp.absolutePath).apply {
                setAttribute(ExifInterface.TAG_DATETIME_ORIGINAL, "2020:05:06 07:08:09")
                setAttribute(ExifInterface.TAG_OFFSET_TIME_ORIGINAL, "+08:00")
                setAttribute(ExifInterface.TAG_DATETIME, "2020:05:06 07:08:09")
                saveAttributes()
            }
            temp.readBytes()
        } finally {
            temp.delete()
        }
    }
}
