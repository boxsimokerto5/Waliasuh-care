package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import com.example.data.model.HinduWorshipHelper
import com.example.data.model.HinduWorshipLocalSave
import com.example.data.model.HinduWorshipRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL

object HinduWorshipPhotoLoader {

    private const val CACHE_DIR_NAME = "hindu_pdf_photos"

    suspend fun preloadPhotosForPdfRecords(
        context: Context,
        records: List<HinduWorshipRecord>,
        localSavesByRecordId: Map<Long, HinduWorshipLocalSave> = emptyMap()
    ): Map<Long, List<String>> = withContext(Dispatchers.IO) {
        val result = LinkedHashMap<Long, List<String>>()
        val cacheDir = File(context.cacheDir, CACHE_DIR_NAME).apply {
            if (!exists()) mkdirs()
        }

        for (rec in records) {
            if (rec.isDeleted) continue
            val localSave = localSavesByRecordId[rec.id]
            val entries = HinduWorshipHelper.extractPhotoEntries(rec, localSave)
            if (entries.isEmpty()) continue

            val hasLocalAll = HinduWorshipHelper.hasSavedAllPhotosLocally(rec, localSave)
            val allowRemote = !HinduWorshipHelper.isProofExpired(rec) && !rec.isMediaPurgedFromServer

            val resolvedSources = ArrayList<String>(entries.size)
            entries.forEachIndexed { idx, entry ->
                val localUriOrPath = resolveExistingLocalSource(context, entry.galleryUri)
                    ?: resolveExistingLocalSource(context, entry.localPath)
                if (localUriOrPath != null) {
                    resolvedSources.add(localUriOrPath)
                    return@forEachIndexed
                }

                if (!allowRemote && !hasLocalAll) return@forEachIndexed

                val remoteCandidate = downloadRemoteToCache(
                    cacheDir = cacheDir,
                    recordId = rec.id,
                    photoIndex = idx,
                    urls = listOf(entry.remoteUrl, entry.fallbackUrl)
                )
                if (remoteCandidate != null) {
                    resolvedSources.add(remoteCandidate.absolutePath)
                }
            }

            if (resolvedSources.isNotEmpty()) {
                result[rec.id] = resolvedSources
            }
        }
        result
    }

    private fun resolveExistingLocalSource(context: Context, rawSource: String): String? {
        val clean = rawSource.trim()
        if (clean.isBlank() || clean.startsWith("http", ignoreCase = true)) return null
        return runCatching {
            if (clean.startsWith("content://") || clean.startsWith("file://")) {
                val uri = Uri.parse(clean)
                val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, opts)
                }
                if (opts.outWidth > 0 && opts.outHeight > 0) clean else null
            } else {
                val f = File(clean)
                if (f.exists() && f.length() > 0L) {
                    val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                    BitmapFactory.decodeFile(f.absolutePath, opts)
                    if (opts.outWidth > 0 && opts.outHeight > 0) f.absolutePath else null
                } else null
            }
        }.getOrNull()
    }

    private fun downloadRemoteToCache(
        cacheDir: File,
        recordId: Long,
        photoIndex: Int,
        urls: List<String>
    ): File? {
        for (rawUrl in urls) {
            val url = rawUrl.trim()
            if (!url.startsWith("http", ignoreCase = true)) continue
            val hashTag = url.hashCode().toUInt().toString(16)
            val cached = File(cacheDir, "hindu_${recordId}_${photoIndex}_$hashTag.jpg")
            if (cached.exists() && cached.length() > 0L && isValidImageFile(cached)) {
                return cached
            }
            val tempFile = File(cacheDir, "tmp_hindu_${recordId}_${photoIndex}_$hashTag.jpg")
            val downloaded = runCatching {
                val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 10_000
                    readTimeout = 15_000
                    instanceFollowRedirects = true
                }
                try {
                    if (conn.responseCode in 200..299) {
                        conn.inputStream.use { input ->
                            FileOutputStream(tempFile).use { out ->
                                input.copyTo(out)
                            }
                        }
                        if (tempFile.exists() && tempFile.length() > 0L && isValidImageFile(tempFile)) {
                            if (cached.exists()) cached.delete()
                            if (tempFile.renameTo(cached)) cached else tempFile
                        } else {
                            tempFile.delete()
                            null
                        }
                    } else {
                        tempFile.delete()
                        null
                    }
                } finally {
                    conn.disconnect()
                }
            }.getOrNull()
            if (downloaded != null) return downloaded
        }
        return null
    }

    private fun isValidImageFile(file: File): Boolean {
        return runCatching {
            val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(file.absolutePath, opts)
            opts.outWidth > 0 && opts.outHeight > 0
        }.getOrDefault(false)
    }

    fun decodePdfBitmap(
        context: Context,
        source: String,
        maxDimension: Int = 480
    ): Bitmap? {
        val clean = source.trim()
        if (clean.isBlank() || clean.startsWith("http", ignoreCase = true)) return null
        return runCatching {
            val isUri = clean.startsWith("content://") || clean.startsWith("file://")
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            if (isUri) {
                val uri = Uri.parse(clean)
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, bounds)
                }
            } else {
                val f = File(clean)
                if (!f.exists() || f.length() <= 0L) return null
                BitmapFactory.decodeFile(f.absolutePath, bounds)
            }
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

            val sample = calculateInSampleSize(bounds.outWidth, bounds.outHeight, maxDimension, maxDimension)
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sample }
            val decoded = if (isUri) {
                val uri = Uri.parse(clean)
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, decodeOpts)
                }
            } else {
                BitmapFactory.decodeFile(clean, decodeOpts)
            } ?: return null

            val rotationDeg = runCatching {
                if (isUri) {
                    val uri = Uri.parse(clean)
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        readExifRotation(ExifInterface(stream))
                    } ?: 0f
                } else {
                    readExifRotation(ExifInterface(clean))
                }
            }.getOrDefault(0f)

            if (rotationDeg == 0f) {
                decoded
            } else {
                val matrix = Matrix().apply { postRotate(rotationDeg) }
                Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                    if (it !== decoded) decoded.recycle()
                }
            }
        }.getOrNull()
    }

    private fun readExifRotation(exif: ExifInterface): Float {
        return when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
            ExifInterface.ORIENTATION_ROTATE_90 -> 90f
            ExifInterface.ORIENTATION_ROTATE_180 -> 180f
            ExifInterface.ORIENTATION_ROTATE_270 -> 270f
            else -> 0f
        }
    }

    private fun calculateInSampleSize(width: Int, height: Int, reqWidth: Int, reqHeight: Int): Int {
        var inSampleSize = 1
        if (height > reqHeight || width > reqWidth) {
            val halfHeight = height / 2
            val halfWidth = width / 2
            while ((halfHeight / inSampleSize) >= reqHeight && (halfWidth / inSampleSize) >= reqWidth) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }
}
