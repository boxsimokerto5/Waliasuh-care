package com.example.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.data.model.MedicalRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.TimeUnit
import kotlin.math.max
import kotlin.math.roundToInt

data class ControlDocSlot(
    val localPath: String = "",
    val remoteUrl: String = ""
) {
    val hasAny: Boolean
        get() = localPath.isNotBlank() || remoteUrl.isNotBlank()

    fun displayModel(): Any? {
        if (localPath.isNotBlank()) {
            val file = File(localPath)
            if (file.exists() && file.length() > 0L) return file
        }
        return remoteUrl.trim().takeIf { it.isNotBlank() }
    }
}

object ControlDocumentHelper {
    const val MAX_DOCS = 3
    private const val DOCS_DIR = "control_docs"
    private const val DOCS_CACHE_DIR = "control_docs_cache"
    private const val MAX_DIMENSION_PX = 1600
    private const val JPEG_QUALITY = 88

    private val httpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .build()
    }

    fun parseList(raw: String?): List<String> {
        val clean = raw?.trim().orEmpty()
        if (clean.isBlank()) return emptyList()
        return runCatching {
            if (clean.startsWith("[")) {
                val arr = JSONArray(clean)
                buildList {
                    for (i in 0 until arr.length()) {
                        add(arr.optString(i, "").trim())
                    }
                }.take(MAX_DOCS)
            } else {
                clean.split("|||")
                    .map { it.trim() }
                    .take(MAX_DOCS)
            }
        }.getOrDefault(emptyList())
    }

    fun serializeList(items: List<String>): String {
        val trimmed = items.take(MAX_DOCS).map { it.trim() }
        if (trimmed.all { it.isBlank() }) return ""
        return JSONArray().apply {
            trimmed.forEach { put(it) }
        }.toString()
    }

    fun extractSlots(record: MedicalRecord): List<ControlDocSlot> {
        return extractSlots(record.controlDocLocalPaths, record.controlDocUrls)
    }

    fun extractSlots(rawLocalPaths: String?, rawRemoteUrls: String?): List<ControlDocSlot> {
        val paths = parseList(rawLocalPaths)
        val urls = parseList(rawRemoteUrls)
        val count = max(paths.size, urls.size).coerceAtMost(MAX_DOCS)
        return buildList {
            for (i in 0 until count) {
                val p = paths.getOrNull(i).orEmpty()
                val u = urls.getOrNull(i).orEmpty()
                val slot = ControlDocSlot(localPath = p, remoteUrl = u)
                if (slot.hasAny) add(slot)
            }
        }
    }

    fun packSlots(slots: List<ControlDocSlot>): Pair<String, String> {
        val clean = slots.filter { it.hasAny }.take(MAX_DOCS)
        if (clean.isEmpty()) return "" to ""
        val pathsJson = serializeList(clean.map { it.localPath })
        val urlsJson = serializeList(clean.map { it.remoteUrl })
        return pathsJson to urlsJson
    }

    suspend fun saveScannedUriToLocal(
        context: Context,
        sourceUri: Uri,
        idHint: Long = System.currentTimeMillis()
    ): File? = withContext(Dispatchers.IO) {
        try {
            val bytes = compressUriToCrispDocumentJpeg(context, sourceUri) ?: return@withContext null
            val outDir = File(context.filesDir, DOCS_DIR).apply { if (!exists()) mkdirs() }
            val outFile = File(outDir, "kontrol_${idHint}_${System.nanoTime()}.jpg")
            outFile.writeBytes(bytes)
            if (outFile.exists() && outFile.length() > 0L) outFile else null
        } catch (_: Exception) {
            null
        }
    }

    private fun compressUriToCrispDocumentJpeg(context: Context, sourceUri: Uri): ByteArray? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(sourceUri)?.use { input ->
            BitmapFactory.decodeStream(input, null, bounds)
        }
        val rawBytesFallback = runCatching {
            context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
        }.getOrNull()

        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return rawBytesFallback?.takeIf { it.isNotEmpty() }
        }

        var inSample = 1
        while ((bounds.outWidth / inSample) > MAX_DIMENSION_PX * 2 ||
            (bounds.outHeight / inSample) > MAX_DIMENSION_PX * 2
        ) {
            inSample *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = inSample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = context.contentResolver.openInputStream(sourceUri)?.use { input ->
            BitmapFactory.decodeStream(input, null, decodeOpts)
        } ?: return rawBytesFallback?.takeIf { it.isNotEmpty() }

        val rotationDegrees = runCatching {
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                val exif = ExifInterface(input)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        }.getOrDefault(0f)

        val rotated = if (rotationDegrees != 0f) {
            val matrix = Matrix().apply { postRotate(rotationDegrees) }
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                if (it !== decoded) decoded.recycle()
            }
        } else {
            decoded
        }

        val maxSide = max(rotated.width, rotated.height)
        val scaled = if (maxSide > MAX_DIMENSION_PX) {
            val scale = MAX_DIMENSION_PX.toFloat() / maxSide.toFloat()
            val targetW = (rotated.width * scale).roundToInt().coerceAtLeast(1)
            val targetH = (rotated.height * scale).roundToInt().coerceAtLeast(1)
            Bitmap.createScaledBitmap(rotated, targetW, targetH, true).also {
                if (it !== rotated) rotated.recycle()
            }
        } else {
            rotated
        }

        var quality = JPEG_QUALITY
        val out = ByteArrayOutputStream()
        scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
        while (out.size() > 480 * 1024 && quality > 64) {
            out.reset()
            quality -= 8
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
        }
        scaled.recycle()
        return out.toByteArray()
    }

    fun deleteLocalDocFile(path: String) {
        if (path.isBlank()) return
        runCatching {
            val f = File(path)
            if (f.exists()) f.delete()
        }
    }

    fun deleteRemovedLocalDocs(oldRecord: MedicalRecord?, newSlots: List<ControlDocSlot>) {
        if (oldRecord == null) return
        val keepSet = newSlots.mapNotNull { it.localPath.trim().takeIf(String::isNotBlank) }.toSet()
        extractSlots(oldRecord).forEach { slot ->
            val p = slot.localPath.trim()
            if (p.isNotBlank() && p !in keepSet) {
                deleteLocalDocFile(p)
            }
        }
    }

    suspend fun resolveOrDownloadDocFile(
        context: Context,
        slot: ControlDocSlot,
        cacheKey: String = System.currentTimeMillis().toString()
    ): File? = withContext(Dispatchers.IO) {
        val localClean = slot.localPath.trim()
        if (localClean.isNotBlank()) {
            val localFile = File(localClean)
            if (localFile.exists() && localFile.length() > 0L) {
                return@withContext localFile
            }
        }

        val url = slot.remoteUrl.trim()
        if (!url.startsWith("http", ignoreCase = true)) return@withContext null

        val dir = File(context.cacheDir, DOCS_CACHE_DIR).apply { if (!exists()) mkdirs() }
        val safeKey = cacheKey.replace(Regex("[^A-Za-z0-9_-]"), "_").take(40)
        val ext = if (url.contains(".webp", true)) "webp" else "jpg"
        val cached = File(dir, "cached_kontrol_$safeKey.$ext")
        if (cached.exists() && cached.length() > 0L) return@withContext cached

        val ok = runCatching {
            val req = Request.Builder().url(url).get().build()
            httpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) error("HTTP ${resp.code}")
                val bytes = resp.body?.bytes() ?: error("Empty body")
                FileOutputStream(cached).use { out -> out.write(bytes) }
            }
            cached.exists() && cached.length() > 0L
        }.getOrDefault(false)

        if (ok) cached else null
    }

    suspend fun downloadDocToDevice(
        context: Context,
        slot: ControlDocSlot,
        studentName: String,
        pageIndex: Int,
        cacheKey: String = "${studentName.hashCode()}_${pageIndex}_${System.currentTimeMillis()}"
    ): Result<String> = withContext(Dispatchers.IO) {
        val srcFile = resolveOrDownloadDocFile(context, slot, cacheKey)
            ?: return@withContext Result.failure(IllegalStateException("File dokumen tidak ditemukan"))

        val safeStudent = studentName
            .replace(Regex("[^A-Za-z0-9_-]+"), "_")
            .trim('_')
            .take(28)
            .ifBlank { "Siswa" }
        val isWebp = srcFile.name.endsWith(".webp", ignoreCase = true)
        val ext = if (isWebp) "webp" else "jpg"
        val mimeType = if (isWebp) "image/webp" else "image/jpeg"
        val displayName = "Berkas_Kontrol_${safeStudent}_Hal${pageIndex + 1}_${System.currentTimeMillis() % 10000}.$ext"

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
                    resolver.update(
                        uri,
                        ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) },
                        null,
                        null
                    )
                    true
                } catch (e: Exception) {
                    runCatching { resolver.delete(uri, null, null) }
                    throw e
                }
            }.getOrNull()
            if (savedMediaStore == true) {
                return@withContext Result.success("Pictures/WaliAsuhCare/$displayName")
            }
        }

        return@withContext runCatching {
            val baseDir = context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: context.filesDir
            val galleryDir = File(baseDir, "WaliAsuhCare").apply { mkdirs() }
            val dest = File(galleryDir, displayName)
            srcFile.copyTo(dest, overwrite = true)
            if (!dest.exists() || dest.length() <= 0L) error("Gagal menyimpan file")
            dest.absolutePath
        }
    }
}
