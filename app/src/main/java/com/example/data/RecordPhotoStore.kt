package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

enum class RecordPhotoKind(val suffix: String, val labelBn: String) {
    BOX("box", "বক্সের ছবি"),
    RECEIPT("receipt", "রসিদ / ক্যাশমেমো")
}

/**
 * Private on-device JPEG store for box & receipt photo attachments on saved phone records.
 * Uses app-private internal storage (zero broad storage permissions needed).
 */
object RecordPhotoStore {

    private const val ROOT_DIR = "record_photos"
    private const val MAX_DIMENSION_PX = 1440
    private const val JPEG_QUALITY = 84

    private fun safeSegment(raw: String): String =
        raw.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(64).ifBlank { "default" }

    private fun userDir(context: Context, userId: String): File {
        val dir = File(File(context.filesDir, ROOT_DIR), safeSegment(userId))
        if (!dir.exists()) dir.mkdirs()
        return dir
    }

    fun photoFile(context: Context, userId: String, recordId: String, kind: RecordPhotoKind): File =
        File(userDir(context, userId), "${safeSegment(recordId)}_${kind.suffix}.jpg")

    fun hasPhoto(context: Context, userId: String, recordId: String, kind: RecordPhotoKind): Boolean {
        if (recordId.isBlank()) return false
        val file = photoFile(context, userId, recordId, kind)
        return file.exists() && file.length() > 0L
    }

    fun loadPreviewBitmap(
        context: Context,
        userId: String,
        recordId: String,
        kind: RecordPhotoKind,
        maxEdgePx: Int = 1280
    ): Bitmap? {
        if (recordId.isBlank()) return null
        val file = photoFile(context, userId, recordId, kind)
        if (!file.exists()) return null

        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        var sample = 1
        while (bounds.outWidth / sample > maxEdgePx * 2 || bounds.outHeight / sample > maxEdgePx * 2) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return runCatching { BitmapFactory.decodeFile(file.absolutePath, opts) }.getOrNull()
    }

    suspend fun saveFromUri(
        context: Context,
        userId: String,
        recordId: String,
        kind: RecordPhotoKind,
        sourceUri: Uri
    ): Result<File> = withContext(Dispatchers.IO) {
        runCatching {
            val bitmap = decodeScaledBitmap(context, sourceUri, MAX_DIMENSION_PX)
                ?: throw IllegalStateException("ছবিটি পড়া যায়নি")
            val dest = photoFile(context, userId, recordId, kind)
            val tmp = File(dest.parentFile, "${dest.name}.tmp")
            FileOutputStream(tmp).use { out ->
                bitmap.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, out)
                out.flush()
            }
            if (tmp.exists()) {
                if (dest.exists()) dest.delete()
                tmp.renameTo(dest)
            }
            bitmap.recycle()
            dest
        }
    }

    suspend fun copyTempPhotosToRecord(
        context: Context,
        userId: String,
        sourceKey: String,
        targetRecordId: String
    ) = withContext(Dispatchers.IO) {
        if (sourceKey.isBlank() || targetRecordId.isBlank() || sourceKey == targetRecordId) return@withContext
        RecordPhotoKind.entries.forEach { kind ->
            val src = photoFile(context, userId, sourceKey, kind)
            if (src.exists()) {
                val dst = photoFile(context, userId, targetRecordId, kind)
                runCatching {
                    src.copyTo(dst, overwrite = true)
                    src.delete()
                }
            }
        }
    }

    fun deletePhoto(context: Context, userId: String, recordId: String, kind: RecordPhotoKind) {
        if (recordId.isBlank()) return
        runCatching {
            val file = photoFile(context, userId, recordId, kind)
            if (file.exists()) file.delete()
        }
    }

    fun deleteAllForRecord(context: Context, userId: String, recordId: String) {
        if (recordId.isBlank()) return
        RecordPhotoKind.entries.forEach { kind ->
            deletePhoto(context, userId, recordId, kind)
        }
    }

    fun getShareUri(context: Context, userId: String, recordId: String, kind: RecordPhotoKind): Uri? {
        val file = photoFile(context, userId, recordId, kind)
        if (!file.exists()) return null
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
    }

    private fun decodeScaledBitmap(context: Context, uri: Uri, maxEdge: Int): Bitmap? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, uri)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val w = info.size.width
                val h = info.size.height
                val largest = maxOf(w, h)
                if (largest > maxEdge) {
                    val ratio = maxEdge.toFloat() / largest.toFloat()
                    decoder.setTargetSize(
                        (w * ratio).toInt().coerceAtLeast(1),
                        (h * ratio).toInt().coerceAtLeast(1)
                    )
                }
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }
            var sample = 1
            while (bounds.outWidth / sample > maxEdge * 2 || bounds.outHeight / sample > maxEdge * 2) {
                sample *= 2
            }
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, opts)
            } ?: return null
            val largest = maxOf(raw.width, raw.height)
            if (largest > maxEdge) {
                val ratio = maxEdge.toFloat() / largest.toFloat()
                val scaled = Bitmap.createScaledBitmap(
                    raw,
                    (raw.width * ratio).toInt().coerceAtLeast(1),
                    (raw.height * ratio).toInt().coerceAtLeast(1),
                    true
                )
                if (scaled !== raw) raw.recycle()
                scaled
            } else {
                raw
            }
        }
    }
}
