package com.example.util

import android.content.ClipData
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.pdf.PdfDocument
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.data.model.CamScanHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

object CamScannerFileHelper {
    private const val ROOT_DIR = "cam_scanner"
    private const val PAGES_DIR = "cam_scanner/pages"
    private const val PDFS_DIR = "cam_scanner/pdfs"
    private const val HD_MAX_SIDE_PX = 3840
    private const val HD_JPEG_QUALITY = 96

    private fun ensurePagesDir(context: Context): File =
        File(context.filesDir, PAGES_DIR).apply { if (!exists()) mkdirs() }

    private fun ensurePdfsDir(context: Context): File =
        File(context.filesDir, PDFS_DIR).apply { if (!exists()) mkdirs() }

    private fun ensureShareCacheDir(context: Context): File =
        File(context.cacheDir, ROOT_DIR).apply { if (!exists()) mkdirs() }

    suspend fun savePageUrisToHdJpgs(
        context: Context,
        uris: List<Uri>
    ): List<String> = withContext(Dispatchers.IO) {
        val outDir = ensurePagesDir(context)
        val savedPaths = mutableListOf<String>()
        uris.forEachIndexed { idx, uri ->
            val file = saveSingleUriToHdJpg(context, uri, outDir, idx)
            if (file != null && file.exists() && file.length() > 0L) {
                savedPaths.add(file.absolutePath)
            }
        }
        savedPaths
    }

    private fun saveSingleUriToHdJpg(
        context: Context,
        sourceUri: Uri,
        outDir: File,
        indexHint: Int
    ): File? {
        return runCatching {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                BitmapFactory.decodeStream(input, null, bounds)
            }
            val rotationDegrees = readExifRotation(context, sourceUri)
            val isJpeg = bounds.outMimeType.equals("image/jpeg", ignoreCase = true)
            val maxSide = max(bounds.outWidth, bounds.outHeight)
            val outFile = File(outDir, "scan_${System.currentTimeMillis()}_${indexHint}_${System.nanoTime() % 100000}.jpg")

            // Jika sudah JPEG beresolusi HD tanpa perlu rotasi/downscale, salin byte asli tanpa re-kompresi
            if (isJpeg && rotationDegrees == 0f && maxSide in 1..HD_MAX_SIDE_PX) {
                context.contentResolver.openInputStream(sourceUri)?.use { input ->
                    FileOutputStream(outFile).use { output ->
                        input.copyTo(output)
                    }
                }
                if (outFile.exists() && outFile.length() > 0L) {
                    return@runCatching outFile
                }
            }

            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
                val raw = context.contentResolver.openInputStream(sourceUri)?.use { it.readBytes() }
                if (raw != null && raw.isNotEmpty()) {
                    outFile.writeBytes(raw)
                    return@runCatching outFile
                }
                return@runCatching null
            }

            var inSample = 1
            while ((bounds.outWidth / inSample) > HD_MAX_SIDE_PX * 2 ||
                (bounds.outHeight / inSample) > HD_MAX_SIDE_PX * 2
            ) {
                inSample *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = inSample
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val decoded = context.contentResolver.openInputStream(sourceUri)?.use { input ->
                BitmapFactory.decodeStream(input, null, decodeOpts)
            } ?: return@runCatching null

            val rotated = if (rotationDegrees != 0f) {
                val matrix = Matrix().apply { postRotate(rotationDegrees) }
                Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true).also {
                    if (it !== decoded) decoded.recycle()
                }
            } else {
                decoded
            }

            val currentMax = max(rotated.width, rotated.height)
            val finalBitmap = if (currentMax > HD_MAX_SIDE_PX) {
                val scale = HD_MAX_SIDE_PX.toFloat() / currentMax.toFloat()
                val w = (rotated.width * scale).roundToInt().coerceAtLeast(1)
                val h = (rotated.height * scale).roundToInt().coerceAtLeast(1)
                Bitmap.createScaledBitmap(rotated, w, h, true).also {
                    if (it !== rotated) rotated.recycle()
                }
            } else {
                rotated
            }

            FileOutputStream(outFile).use { out ->
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, HD_JPEG_QUALITY, out)
            }
            finalBitmap.recycle()
            outFile.takeIf { it.exists() && it.length() > 0L }
        }.getOrNull()
    }

    private fun readExifRotation(context: Context, sourceUri: Uri): Float {
        return runCatching {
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
    }

    suspend fun saveMlKitPdfToInternal(
        context: Context,
        pdfUri: Uri,
        title: String
    ): String = withContext(Dispatchers.IO) {
        runCatching {
            val outDir = ensurePdfsDir(context)
            val safeName = CamScanHelper.sanitizeFileName(title)
            val outFile = File(outDir, "${safeName}_${System.currentTimeMillis()}.pdf")
            context.contentResolver.openInputStream(pdfUri)?.use { input ->
                FileOutputStream(outFile).use { output ->
                    input.copyTo(output)
                }
            }
            if (outFile.exists() && outFile.length() > 0L) outFile.absolutePath else ""
        }.getOrDefault("")
    }

    suspend fun ensureOrBuildPdfFile(
        context: Context,
        title: String,
        pagePaths: List<String>,
        existingPdfPath: String = "",
        compactMode: Boolean = false,
        forShareCache: Boolean = true
    ): File? = withContext(Dispatchers.IO) {
        val safeName = CamScanHelper.sanitizeFileName(title)
        val suffix = if (compactMode) "_Ringkas" else "_HD"
        val targetDir = if (forShareCache) ensureShareCacheDir(context) else ensurePdfsDir(context)
        val targetFile = File(targetDir, "$safeName$suffix.pdf")

        // Jika bukan mode ringkas & PDF asli ML Kit masih ada & valid, salin langsung agar kualitas & ukuran optimal
        if (!compactMode && existingPdfPath.isNotBlank()) {
            val existing = File(existingPdfPath)
            if (existing.exists() && existing.length() > 0L) {
                runCatching {
                    existing.copyTo(targetFile, overwrite = true)
                }
                if (targetFile.exists() && targetFile.length() > 0L) {
                    return@withContext targetFile
                }
            }
        }

        val validPages = pagePaths.map { File(it) }.filter { it.exists() && it.length() > 0L }
        if (validPages.isEmpty()) return@withContext null

        val maxEdgeTarget = if (compactMode) 1100 else 1920
        val jpegPrecompressQuality = if (compactMode) 70 else 92

        val pdf = PdfDocument()
        try {
            val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            validPages.forEachIndexed { idx, pageFile ->
                val decoded = decodeSampledBitmap(pageFile, maxEdgeTarget) ?: return@forEachIndexed
                val prepared = recompressForPdfIfNeeded(decoded, jpegPrecompressQuality).also {
                    if (it !== decoded) decoded.recycle()
                }
                val pageWidth = prepared.width.coerceAtLeast(100)
                val pageHeight = prepared.height.coerceAtLeast(100)
                val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, idx + 1).create()
                val page = pdf.startPage(pageInfo)
                val canvas: Canvas = page.canvas
                canvas.drawColor(Color.WHITE)
                canvas.drawBitmap(
                    prepared,
                    null,
                    Rect(0, 0, pageWidth, pageHeight),
                    paint
                )
                pdf.finishPage(page)
                prepared.recycle()
            }

            if (pdf.pages.isEmpty()) {
                return@withContext null
            }
            FileOutputStream(targetFile).use { out ->
                pdf.writeTo(out)
            }
            targetFile.takeIf { it.exists() && it.length() > 0L }
        } catch (_: Exception) {
            null
        } finally {
            pdf.close()
        }
    }

    private fun decodeSampledBitmap(file: File, maxSideTarget: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var inSample = 1
        while ((bounds.outWidth / inSample) > maxSideTarget * 2 ||
            (bounds.outHeight / inSample) > maxSideTarget * 2
        ) {
            inSample *= 2
        }
        val opts = BitmapFactory.Options().apply {
            inSampleSize = inSample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = BitmapFactory.decodeFile(file.absolutePath, opts) ?: return null
        val curMax = max(decoded.width, decoded.height)
        if (curMax <= maxSideTarget) return decoded
        val scale = maxSideTarget.toFloat() / curMax.toFloat()
        val w = (decoded.width * scale).roundToInt().coerceAtLeast(1)
        val h = (decoded.height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(decoded, w, h, true).also {
            if (it !== decoded) decoded.recycle()
        }
    }

    private fun recompressForPdfIfNeeded(bitmap: Bitmap, quality: Int): Bitmap {
        return runCatching {
            val stream = ByteArrayOutputStream()
            bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
            val bytes = stream.toByteArray()
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: bitmap
        }.getOrDefault(bitmap)
    }

    suspend fun prepareShareableJpgFiles(
        context: Context,
        title: String,
        pagePaths: List<String>,
        singlePageIndex: Int? = null
    ): List<File> = withContext(Dispatchers.IO) {
        val shareDir = ensureShareCacheDir(context)
        val safeName = CamScanHelper.sanitizeFileName(title)
        val indices = if (singlePageIndex != null && singlePageIndex in pagePaths.indices) {
            listOf(singlePageIndex)
        } else {
            pagePaths.indices.toList()
        }
        indices.mapNotNull { idx ->
            val src = File(pagePaths[idx])
            if (!src.exists() || src.length() <= 0L) return@mapNotNull null
            val pageSuffix = if (pagePaths.size > 1) "_Hal${idx + 1}" else ""
            val dest = File(shareDir, "${safeName}${pageSuffix}_HD.jpg")
            runCatching {
                src.copyTo(dest, overwrite = true)
                dest.takeIf { it.exists() && it.length() > 0L }
            }.getOrNull()
        }
    }

    fun launchShareJpgs(
        context: Context,
        files: List<File>,
        title: String,
        isEn: Boolean
    ) {
        if (files.isEmpty()) {
            Toast.makeText(
                context,
                if (isEn) "No JPG image found to share." else "File JPG tidak ditemukan.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        try {
            val authority = "${context.packageName}.provider"
            val uris = ArrayList<Uri>(files.map { FileProvider.getUriForFile(context, authority, it) })
            val sendIntent = if (uris.size == 1) {
                Intent(Intent.ACTION_SEND).apply {
                    type = "image/jpeg"
                    putExtra(Intent.EXTRA_STREAM, uris.first())
                    putExtra(Intent.EXTRA_SUBJECT, title)
                    putExtra(
                        Intent.EXTRA_TEXT,
                        if (isEn) "HD Scan Document: $title" else "Hasil Scan HD: $title"
                    )
                    clipData = ClipData.newRawUri(title, uris.first())
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            } else {
                Intent(Intent.ACTION_SEND_MULTIPLE).apply {
                    type = "image/jpeg"
                    putParcelableArrayListExtra(Intent.EXTRA_STREAM, uris)
                    putExtra(Intent.EXTRA_SUBJECT, title)
                    putExtra(
                        Intent.EXTRA_TEXT,
                        if (isEn) "HD Scan Document ($title - ${uris.size} pages)" else "Hasil Scan HD ($title - ${uris.size} halaman)"
                    )
                    val clip = ClipData.newRawUri(title, uris.first())
                    for (i in 1 until uris.size) {
                        clip.addItem(ClipData.Item(uris[i]))
                    }
                    clipData = clip
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                }
            }
            val chooserTitle = if (isEn) "Share HD JPG" else "Bagikan JPG Kualitas HD"
            val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(
                context,
                if (isEn) "Failed to share JPG: ${e.message}" else "Gagal membagikan JPG: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun launchSharePdf(
        context: Context,
        pdfFile: File,
        title: String,
        isEn: Boolean
    ) {
        if (!pdfFile.exists() || pdfFile.length() <= 0L) {
            Toast.makeText(
                context,
                if (isEn) "PDF file not available." else "File PDF tidak tersedia.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", pdfFile)
            val sendIntent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_SUBJECT, "$title.pdf")
                putExtra(
                    Intent.EXTRA_TEXT,
                    if (isEn) "Scanned PDF Document: $title" else "Dokumen Scan PDF: $title"
                )
                clipData = ClipData.newRawUri(title, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            val chooserTitle = if (isEn) "Share PDF Document" else "Bagikan Dokumen PDF"
            val chooser = Intent.createChooser(sendIntent, chooserTitle).apply {
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(chooser)
        } catch (e: Exception) {
            Toast.makeText(
                context,
                if (isEn) "Failed to share PDF: ${e.message}" else "Gagal membagikan PDF: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun openPdfPreview(
        context: Context,
        pdfFile: File,
        isEn: Boolean
    ) {
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", pdfFile)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                clipData = ClipData.newRawUri(pdfFile.name, uri)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(Intent.createChooser(intent, if (isEn) "Open PDF" else "Buka PDF"))
        } catch (_: Exception) {
            Toast.makeText(
                context,
                if (isEn) "No PDF reader app installed." else "Tidak ada aplikasi pembaca PDF di perangkat ini.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    suspend fun saveJpgsToGallery(
        context: Context,
        title: String,
        pagePaths: List<String>,
        singlePageIndex: Int? = null,
        isEn: Boolean = false
    ): Result<Int> = withContext(Dispatchers.IO) {
        runCatching {
            val safeName = CamScanHelper.sanitizeFileName(title)
            val indices = if (singlePageIndex != null && singlePageIndex in pagePaths.indices) {
                listOf(singlePageIndex)
            } else {
                pagePaths.indices.toList()
            }
            val notifSession = DownloadNotificationHelper.begin(
                context = context,
                taskTitle = if (isEn) "Cam Scanner JPG" else "JPG Cam Scanner",
                isEn = isEn,
                initialTotalSteps = indices.size.coerceAtLeast(1)
            )
            try {
                var savedCount = 0
                var firstPreviewFile: File? = null
                var lastDisplayName = "${safeName}.jpg"
                indices.forEachIndexed { orderIdx, idx ->
                    val src = File(pagePaths[idx])
                    if (!src.exists() || src.length() <= 0L) return@forEachIndexed
                    val pageSuffix = if (pagePaths.size > 1) "_Hal${idx + 1}" else ""
                    val displayName = "${safeName}${pageSuffix}_${System.currentTimeMillis() % 10000}.jpg"
                    lastDisplayName = displayName

                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                        !Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
                    ) {
                        val resolver = context.contentResolver
                        val values = ContentValues().apply {
                            put(MediaStore.Images.Media.DISPLAY_NAME, displayName)
                            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                            put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/WaliAsuhCare")
                            put(MediaStore.Images.Media.IS_PENDING, 1)
                        }
                        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                            ?: error("MediaStore insert failed")
                        try {
                            resolver.openOutputStream(uri)?.use { out ->
                                src.inputStream().use { input -> input.copyTo(out) }
                            } ?: error("Cannot open stream")
                            resolver.update(
                                uri,
                                ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) },
                                null,
                                null
                            )
                            if (firstPreviewFile == null) firstPreviewFile = src
                            savedCount++
                        } catch (e: Exception) {
                            runCatching { resolver.delete(uri, null, null) }
                            throw e
                        }
                    } else {
                        val dir = File(
                            context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: context.filesDir,
                            "WaliAsuhCare"
                        ).apply { mkdirs() }
                        val dest = File(dir, displayName)
                        src.copyTo(dest, overwrite = true)
                        if (dest.exists() && dest.length() > 0L) {
                            if (firstPreviewFile == null) firstPreviewFile = src
                            savedCount++
                        }
                    }
                    notifSession.updateProgress(
                        orderIdx + 1,
                        indices.size.coerceAtLeast(1),
                        if (isEn) "photos" else "foto"
                    )
                }
                if (savedCount <= 0) error("Tidak ada file gambar valid")
                notifSession.complete(
                    fileName = if (savedCount == 1) lastDisplayName else "$safeName ($savedCount JPG)",
                    savedLocationLabel = "Pictures/WaliAsuhCare",
                    previewFile = firstPreviewFile,
                    mimeType = "image/jpeg"
                )
                savedCount
            } catch (t: Throwable) {
                notifSession.fail(t.message)
                throw t
            }
        }
    }

    suspend fun savePdfToDownloads(
        context: Context,
        title: String,
        pdfFile: File,
        isEn: Boolean = false
    ): Result<String> = withContext(Dispatchers.IO) {
        runCatching {
            if (!pdfFile.exists() || pdfFile.length() <= 0L) error("File PDF tidak valid")
            val safeName = CamScanHelper.sanitizeFileName(title)
            val displayName = "${safeName}_${System.currentTimeMillis() % 10000}.pdf"
            val notifSession = DownloadNotificationHelper.begin(
                context = context,
                taskTitle = if (isEn) "Cam Scanner PDF" else "PDF Cam Scanner",
                isEn = isEn,
                initialTotalSteps = 1
            )
            try {
                val savedLabel = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
                    !Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
                ) {
                    val resolver = context.contentResolver
                    val values = ContentValues().apply {
                        put(MediaStore.Downloads.DISPLAY_NAME, displayName)
                        put(MediaStore.Downloads.MIME_TYPE, "application/pdf")
                        put(MediaStore.Downloads.RELATIVE_PATH, "${Environment.DIRECTORY_DOWNLOADS}/WaliAsuhCare")
                        put(MediaStore.Downloads.IS_PENDING, 1)
                    }
                    val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                        ?: error("MediaStore Downloads insert failed")
                    try {
                        resolver.openOutputStream(uri)?.use { out ->
                            pdfFile.inputStream().use { input -> input.copyTo(out) }
                        } ?: error("Cannot open stream")
                        resolver.update(
                            uri,
                            ContentValues().apply { put(MediaStore.Downloads.IS_PENDING, 0) },
                            null,
                            null
                        )
                        "Download/WaliAsuhCare/$displayName"
                    } catch (e: Exception) {
                        runCatching { resolver.delete(uri, null, null) }
                        throw e
                    }
                } else {
                    val dir = File(
                        context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir,
                        "WaliAsuhCare"
                    ).apply { mkdirs() }
                    val dest = File(dir, displayName)
                    pdfFile.copyTo(dest, overwrite = true)
                    dest.absolutePath
                }
                notifSession.complete(
                    fileName = displayName,
                    savedLocationLabel = "Download/WaliAsuhCare/$displayName",
                    previewFile = pdfFile,
                    mimeType = "application/pdf",
                    extraSummary = PdfMergerHelper.formatFileSize(pdfFile.length())
                )
                savedLabel
            } catch (t: Throwable) {
                notifSession.fail(t.message)
                throw t
            }
        }
    }

    fun deleteLocalFiles(paths: List<String>, pdfPath: String) {
        paths.forEach { p ->
            if (p.isNotBlank()) {
                runCatching {
                    val f = File(p)
                    if (f.exists()) f.delete()
                }
            }
        }
        if (pdfPath.isNotBlank()) {
            runCatching {
                val f = File(pdfPath)
                if (f.exists()) f.delete()
            }
        }
    }
}
