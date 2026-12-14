package com.example.util

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.data.model.ShiftMessage
import com.example.data.model.ShiftMessagePhotoHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.roundToInt

object ShiftMessageMediaHelper {
    private const val PHOTO_DIR = "shift_photos"
    private const val MAX_DIMENSION_PX = 1280
    private const val JPEG_QUALITY = 82

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    fun createTempCameraImageUri(context: Context): Pair<Uri, File> {
        val dir = File(context.cacheDir, PHOTO_DIR).apply { if (!exists()) mkdirs() }
        val file = File(dir, "cam_shift_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
        return uri to file
    }

    suspend fun compressAndSavePhoto(
        context: Context,
        sourceUri: Uri,
        idHint: Long = System.currentTimeMillis(),
        indexHint: Int = 0
    ): File? = withContext(Dispatchers.IO) {
        try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            val srcW = boundsOpts.outWidth
            val srcH = boundsOpts.outHeight
            if (srcW <= 0 || srcH <= 0) return@withContext null

            var inSample = 1
            while ((srcW / inSample) > MAX_DIMENSION_PX * 2 || (srcH / inSample) > MAX_DIMENSION_PX * 2) {
                inSample *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = inSample }
            val decoded = context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return@withContext null

            val rotationDeg = context.contentResolver.openInputStream(sourceUri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f

            val rotated = if (rotationDeg != 0f) {
                val matrix = Matrix().apply { postRotate(rotationDeg) }
                Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                    if (it !== decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            val maxSide = max(rotated.width, rotated.height)
            val finalBmp = if (maxSide > MAX_DIMENSION_PX) {
                val scale = MAX_DIMENSION_PX.toFloat() / maxSide.toFloat()
                val newW = (rotated.width * scale).roundToInt().coerceAtLeast(1)
                val newH = (rotated.height * scale).roundToInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(rotated, newW, newH, true).also {
                    if (it !== rotated) rotated.recycle()
                }
            } else {
                rotated
            }

            val outDir = File(context.filesDir, PHOTO_DIR).apply { if (!exists()) mkdirs() }
            val outFile = File(outDir, "shift_${idHint}_${indexHint}_${System.currentTimeMillis()}.jpg")
            FileOutputStream(outFile).use { fos ->
                finalBmp.compress(Bitmap.CompressFormat.JPEG, JPEG_QUALITY, fos)
            }
            finalBmp.recycle()
            if (outFile.exists() && outFile.length() > 0L) outFile else null
        } catch (_: Exception) {
            null
        }
    }

    fun readFileForUploadBytes(file: File): ByteArray? {
        if (!file.exists() || file.length() <= 0L) return null
        return runCatching {
            val bytes = file.readBytes()
            if (bytes.size <= 450 * 1024) return@runCatching bytes
            val bmp = BitmapFactory.decodeFile(file.absolutePath) ?: return@runCatching bytes
            val baos = ByteArrayOutputStream()
            bmp.compress(Bitmap.CompressFormat.JPEG, 74, baos)
            bmp.recycle()
            baos.toByteArray()
        }.getOrNull()
    }

    fun deleteLocalPhotoFiles(rawLocalPaths: String) {
        ShiftMessagePhotoHelper.decodePhotoValues(rawLocalPaths).forEach { path ->
            runCatching {
                val f = File(path)
                if (f.exists()) f.delete()
            }
        }
    }

    fun resolveExistingLocalFile(path: String): File? {
        val clean = path.trim()
        if (clean.isBlank() || clean.startsWith("http", ignoreCase = true)) return null
        val f = File(clean)
        return if (f.exists() && f.length() > 0L) f else null
    }

    suspend fun resolveOrDownloadPhotoFile(
        context: Context,
        primaryModel: String,
        fallbackModel: String? = null,
        cacheKey: String = System.currentTimeMillis().toString()
    ): File? = withContext(Dispatchers.IO) {
        resolveExistingLocalFile(primaryModel)?.let { return@withContext it }

        val urls = listOfNotNull(primaryModel.trim(), fallbackModel?.trim())
            .filter { it.startsWith("http", ignoreCase = true) }
            .distinct()
        if (urls.isEmpty()) return@withContext null

        val dir = File(context.cacheDir, PHOTO_DIR).apply { if (!exists()) mkdirs() }
        val safeKey = cacheKey.replace(Regex("[^A-Za-z0-9_-]"), "_").take(32)
        val dest = File(dir, "cached_shift_$safeKey.jpg")
        if (dest.exists() && dest.length() > 0L) return@withContext dest

        for (url in urls) {
            val ok = runCatching {
                val req = Request.Builder().url(url).get().build()
                httpClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) error("HTTP ${resp.code}")
                    val bytes = resp.body?.bytes() ?: error("Empty body")
                    dest.writeBytes(bytes)
                }
                dest.exists() && dest.length() > 0L
            }.getOrDefault(false)
            if (ok) return@withContext dest
        }
        null
    }

    suspend fun savePhotoToGallery(
        context: Context,
        primaryModel: String,
        fallbackModel: String?,
        messageId: Long,
        photoIndex: Int
    ): Boolean = withContext(Dispatchers.IO) {
        val srcFile = resolveOrDownloadPhotoFile(
            context = context,
            primaryModel = primaryModel,
            fallbackModel = fallbackModel,
            cacheKey = "${messageId}_$photoIndex"
        ) ?: return@withContext false

        val displayName = "Shift_Operan_${messageId}_${photoIndex + 1}.jpg"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            !Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
        ) {
            val savedMediaStore = runCatching {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                    put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/WaliAsuhCare")
                    put(MediaStore.Images.Media.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                    ?: error("MediaStore insert returned null")
                try {
                    resolver.openOutputStream(uri)?.use { out ->
                        srcFile.inputStream().use { input -> input.copyTo(out) }
                    } ?: error("Cannot open MediaStore stream")
                    resolver.update(uri, ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) }, null, null)
                    true
                } catch (e: Exception) {
                    runCatching { resolver.delete(uri, null, null) }
                    throw e
                }
            }.getOrNull()
            if (savedMediaStore == true) return@withContext true
        }

        return@withContext runCatching {
            val baseDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: context.filesDir
            val galleryDir = File(baseDir, "WaliAsuhCare").apply { mkdirs() }
            val dest = File(galleryDir, displayName)
            srcFile.copyTo(dest, overwrite = true)
            dest.exists() && dest.length() > 0L
        }.getOrDefault(false)
    }

    suspend fun sharePhotoWithText(
        context: Context,
        primaryModel: String,
        fallbackModel: String?,
        cacheKey: String,
        captionText: String,
        chooserTitle: String
    ): Boolean {
        val file = resolveOrDownloadPhotoFile(context, primaryModel, fallbackModel, cacheKey)
        val sendIntent = if (file != null && file.exists()) {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", file)
            Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, captionText)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
        } else {
            Intent(Intent.ACTION_SEND).apply {
                type = "text/plain"
                putExtra(Intent.EXTRA_TEXT, captionText)
            }
        }
        return withContext(Dispatchers.Main) {
            runCatching {
                context.startActivity(
                    Intent.createChooser(sendIntent, chooserTitle).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                )
                true
            }.getOrDefault(false)
        }
    }
}
