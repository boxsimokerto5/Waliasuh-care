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
            val webpBytes = WaliGalleryMediaHelper.compressUriToWebpBytes(
                context = context,
                imageUri = sourceUri,
                maxDimensionPx = MAX_DIMENSION_PX,
                targetMaxBytes = 220 * 1024
            ) ?: return@withContext null

            val outDir = File(context.filesDir, PHOTO_DIR).apply { if (!exists()) mkdirs() }
            val outFile = File(outDir, "shift_${idHint}_${indexHint}_${System.currentTimeMillis()}.webp")
            outFile.writeBytes(webpBytes)
            if (outFile.exists() && outFile.length() > 0L) outFile else null
        } catch (_: Exception) {
            null
        }
    }

    fun readFileForUploadBytes(file: File): ByteArray? {
        if (!file.exists() || file.length() <= 0L) return null
        return runCatching {
            val bytes = file.readBytes()
            val isAlreadyWebp = file.name.endsWith(".webp", ignoreCase = true)
            if (isAlreadyWebp && bytes.size <= 260 * 1024) return@runCatching bytes
            val bmp = BitmapFactory.decodeFile(file.absolutePath) ?: return@runCatching bytes
            val webp = WaliGalleryMediaHelper.compressBitmapToWebpBytes(
                bitmap = bmp,
                targetMaxBytes = 220 * 1024
            )
            bmp.recycle()
            webp ?: bytes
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
        val ext = if (urls.any { it.contains(".jpg", true) || it.contains(".jpeg", true) }) "jpg" else "webp"
        val dest = File(dir, "cached_shift_$safeKey.$ext")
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

        val isWebp = srcFile.name.endsWith(".webp", ignoreCase = true)
        val ext = if (isWebp) "webp" else "jpg"
        val mimeType = if (isWebp) "image/webp" else "image/jpeg"
        val displayName = "Shift_Operan_${messageId}_${photoIndex + 1}.$ext"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
            !Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
        ) {
            val savedMediaStore = runCatching {
                val resolver = context.contentResolver
                val values = ContentValues().apply {
                    put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
                    put(MediaStore.Images.Media.MIME_TYPE, mimeType)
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
            val mimeType = if (file.name.endsWith(".webp", ignoreCase = true)) "image/webp" else "image/jpeg"
            Intent(Intent.ACTION_SEND).apply {
                type = mimeType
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
