package com.example.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.provider.OpenableColumns
import com.example.data.model.CamScanHelper
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

data class PdfMergeSourceItem(
    val id: String = UUID.randomUUID().toString(),
    val displayName: String,
    val pageCount: Int,
    val sizeBytes: Long,
    val uri: Uri? = null,
    val localFile: File? = null,
    val isFromCamScanner: Boolean = false
)

data class PdfMergeOutputResult(
    val cachePdfFile: File,
    val savedLocationLabel: String,
    val fileName: String,
    val totalFilesMerged: Int,
    val totalPages: Int,
    val outputSizeBytes: Long
)

object PdfMergerHelper {
    private const val CACHE_PDF_DIR = "pdfs"
    private const val CACHE_FILE_PREFIX = "pdf_merge_"
    private const val MAX_PAGE_SIDE_PX = 1800
    private const val RENDER_SCALE_MULTIPLIER = 2.25f

    fun defaultMergedFileName(nowMillis: Long = System.currentTimeMillis()): String {
        val stamp = SimpleDateFormat("ddMMyy_HHmm", Locale("id", "ID")).format(Date(nowMillis))
        return "Gabungan_PDF_$stamp"
    }

    fun sanitizeOutputBaseName(raw: String): String {
        val withoutExt = raw.trim().replace(Regex("\\.pdf$", RegexOption.IGNORE_CASE), "")
        if (withoutExt.isBlank()) return "Gabungan_PDF"
        return CamScanHelper.sanitizeFileName(withoutExt)
    }

    fun formatFileSize(bytes: Long): String {
        return when {
            bytes < 1024L -> "$bytes B"
            bytes < 1024L * 1024L -> "${(bytes / 1024.0).roundToInt().coerceAtLeast(1)} KB"
            else -> String.format(Locale.US, "%.1f MB", bytes / (1024.0 * 1024.0))
        }
    }

    fun <T> moveItem(items: List<T>, fromIndex: Int, toIndex: Int): List<T> {
        if (fromIndex !in items.indices || toIndex !in items.indices || fromIndex == toIndex) {
            return items
        }
        val mutable = items.toMutableList()
        val moved = mutable.removeAt(fromIndex)
        mutable.add(toIndex, moved)
        return mutable
    }

    suspend fun inspectPdfUri(
        context: Context,
        uri: Uri,
        isEn: Boolean = false
    ): Result<PdfMergeSourceItem> = withContext(Dispatchers.IO) {
        runCatching {
            val (queriedName, queriedSize) = queryUriMetadata(context, uri)
            val resolvedName = queriedName
                ?.takeIf { it.isNotBlank() }
                ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
                ?: "Dokumen.pdf"

            val pfd = context.contentResolver.openFileDescriptor(uri, "r")
                ?: error(if (isEn) "Unable to open PDF file." else "File PDF tidak dapat dibuka.")

            val pageCount = pfd.use { descriptor ->
                try {
                    PdfRenderer(descriptor).use { renderer ->
                        renderer.pageCount
                    }
                } catch (_: SecurityException) {
                    error(
                        if (isEn) {
                            "\"$resolvedName\" is password-protected and cannot be merged."
                        } else {
                            "\"$resolvedName\" terkunci password sehingga tidak dapat digabung."
                        }
                    )
                }
            }

            if (pageCount <= 0) {
                error(
                    if (isEn) {
                        "\"$resolvedName\" has no valid PDF pages."
                    } else {
                        "\"$resolvedName\" tidak memiliki halaman PDF yang valid."
                    }
                )
            }

            val sizeBytes = queriedSize.takeIf { it > 0L }
                ?: runCatching { pfdLengthFallback(context, uri) }.getOrDefault(0L)

            PdfMergeSourceItem(
                displayName = resolvedName,
                pageCount = pageCount,
                sizeBytes = sizeBytes,
                uri = uri,
                localFile = null,
                isFromCamScanner = false
            )
        }
    }

    suspend fun inspectLocalPdfFile(
        file: File,
        displayTitle: String,
        isFromCamScanner: Boolean = true,
        isEn: Boolean = false
    ): Result<PdfMergeSourceItem> = withContext(Dispatchers.IO) {
        runCatching {
            if (!file.exists() || file.length() <= 0L) {
                error(if (isEn) "PDF file not found on device." else "File PDF tidak ditemukan di perangkat.")
            }
            val pfd = ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
            val pageCount = pfd.use { descriptor ->
                try {
                    PdfRenderer(descriptor).use { renderer ->
                        renderer.pageCount
                    }
                } catch (_: SecurityException) {
                    error(
                        if (isEn) {
                            "\"$displayTitle\" is password-protected."
                        } else {
                            "\"$displayTitle\" terkunci password."
                        }
                    )
                }
            }
            if (pageCount <= 0) {
                error(if (isEn) "Invalid PDF pages." else "Halaman PDF tidak valid.")
            }
            val safeLabel = if (displayTitle.endsWith(".pdf", ignoreCase = true)) {
                displayTitle
            } else {
                "$displayTitle.pdf"
            }
            PdfMergeSourceItem(
                displayName = safeLabel,
                pageCount = pageCount,
                sizeBytes = file.length(),
                uri = null,
                localFile = file,
                isFromCamScanner = isFromCamScanner
            )
        }
    }

    suspend fun mergePdfsToDevice(
        context: Context,
        sources: List<PdfMergeSourceItem>,
        outputBaseName: String,
        isEn: Boolean = false,
        onProgress: (processedPages: Int, totalPages: Int) -> Unit = { _, _ -> }
    ): Result<PdfMergeOutputResult> = withContext(Dispatchers.IO) {
        runCatching {
            if (sources.size < 2) {
                error(
                    if (isEn) {
                        "Select at least 2 PDF files to merge."
                    } else {
                        "Pilih minimal 2 file PDF untuk digabungkan."
                    }
                )
            }

            val cacheDir = File(context.cacheDir, CACHE_PDF_DIR).apply { if (!exists()) mkdirs() }
            clearOldTemporaryMerges(cacheDir)

            val safeBase = sanitizeOutputBaseName(outputBaseName)
            val suffix = (System.currentTimeMillis() % 10000L).toString().padStart(4, '0')
            val finalDisplayName = "${safeBase}_$suffix.pdf"
            val tempCacheFile = File(cacheDir, "${CACHE_FILE_PREFIX}${finalDisplayName}")

            val estimatedTotalPages = sources.sumOf { it.pageCount.coerceAtLeast(1) }.coerceAtLeast(1)
            val notifSession = DownloadNotificationHelper.begin(
                context = context,
                taskTitle = if (isEn) "PDF Merger" else "Gabung PDF",
                isEn = isEn,
                initialTotalSteps = estimatedTotalPages
            )
            var currentPageNumber = 0
            val outPdf = PdfDocument()

            try {
                try {
                    sources.forEach { source ->
                        val pfd = openDescriptorForSource(context, source, isEn)
                        pfd.use { descriptor ->
                            val renderer = try {
                                PdfRenderer(descriptor)
                            } catch (_: SecurityException) {
                                error(
                                    if (isEn) {
                                        "\"${source.displayName}\" is password-protected."
                                    } else {
                                        "\"${source.displayName}\" terkunci password."
                                    }
                                )
                            }
                            renderer.use { pdfRenderer ->
                                for (pageIdx in 0 until pdfRenderer.pageCount) {
                                    val srcPage = pdfRenderer.openPage(pageIdx)
                                    val srcW = srcPage.width.coerceAtLeast(1)
                                    val srcH = srcPage.height.coerceAtLeast(1)
                                    val maxSrcSide = max(srcW, srcH).toFloat()
                                    val desiredScale = RENDER_SCALE_MULTIPLIER.coerceAtMost(
                                        (MAX_PAGE_SIDE_PX / maxSrcSide).coerceAtLeast(1f)
                                    )
                                    val targetW = (srcW * desiredScale).roundToInt().coerceIn(1, MAX_PAGE_SIDE_PX)
                                    val targetH = (srcH * desiredScale).roundToInt().coerceIn(1, MAX_PAGE_SIDE_PX)

                                    val bitmap = Bitmap.createBitmap(targetW, targetH, Bitmap.Config.ARGB_8888)
                                    try {
                                        bitmap.eraseColor(Color.WHITE)
                                        srcPage.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                                    } finally {
                                        srcPage.close()
                                    }

                                    currentPageNumber++
                                    val pageInfo = PdfDocument.PageInfo.Builder(
                                        targetW,
                                        targetH,
                                        currentPageNumber
                                    ).create()
                                    val outPage = outPdf.startPage(pageInfo)
                                    try {
                                        outPage.canvas.drawColor(Color.WHITE)
                                        outPage.canvas.drawBitmap(bitmap, 0f, 0f, null)
                                    } finally {
                                        outPdf.finishPage(outPage)
                                        bitmap.recycle()
                                    }
                                    onProgress(currentPageNumber, estimatedTotalPages)
                                    notifSession.updateProgress(
                                        currentPageNumber,
                                        estimatedTotalPages,
                                        if (isEn) "pages" else "hal"
                                    )
                                }
                            }
                        }
                    }

                    if (currentPageNumber <= 0) {
                        error(if (isEn) "No pages could be merged." else "Tidak ada halaman yang berhasil digabungkan.")
                    }

                    FileOutputStream(tempCacheFile).use { fos ->
                        outPdf.writeTo(fos)
                    }
                } finally {
                    outPdf.close()
                }

                if (!tempCacheFile.exists() || tempCacheFile.length() <= 0L) {
                    error(if (isEn) "Failed to write merged PDF." else "Gagal membuat file PDF gabungan.")
                }

                val savedLocation = saveMergedPdfToDeviceDownloads(
                    context = context,
                    displayName = finalDisplayName,
                    sourcePdf = tempCacheFile
                )

                notifSession.complete(
                    fileName = finalDisplayName,
                    savedLocationLabel = savedLocation,
                    previewFile = tempCacheFile,
                    mimeType = "application/pdf",
                    extraSummary = "$currentPageNumber ${if (isEn) "pages" else "halaman"} • ${formatFileSize(tempCacheFile.length())}"
                )

                PdfMergeOutputResult(
                    cachePdfFile = tempCacheFile,
                    savedLocationLabel = savedLocation,
                    fileName = finalDisplayName,
                    totalFilesMerged = sources.size,
                    totalPages = currentPageNumber,
                    outputSizeBytes = tempCacheFile.length()
                )
            } catch (t: Throwable) {
                notifSession.fail(t.message)
                throw t
            }
        }
    }

    private fun openDescriptorForSource(
        context: Context,
        source: PdfMergeSourceItem,
        isEn: Boolean
    ): ParcelFileDescriptor {
        source.localFile?.let { file ->
            if (!file.exists() || file.length() <= 0L) {
                error(
                    if (isEn) "File \"${source.displayName}\" is no longer available."
                    else "File \"${source.displayName}\" sudah tidak tersedia."
                )
            }
            return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        }
        val uri = source.uri ?: error(
            if (isEn) "Invalid PDF source." else "Sumber file PDF tidak valid."
        )
        return context.contentResolver.openFileDescriptor(uri, "r")
            ?: error(
                if (isEn) "Unable to read \"${source.displayName}\"."
                else "Gagal membaca \"${source.displayName}\"."
            )
    }

    private fun saveMergedPdfToDeviceDownloads(
        context: Context,
        displayName: String,
        sourcePdf: File
    ): String {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q &&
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
                    sourcePdf.inputStream().use { input -> input.copyTo(out) }
                } ?: error("Cannot open Downloads output stream")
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
            ).apply { if (!exists()) mkdirs() }
            val dest = File(dir, displayName)
            sourcePdf.copyTo(dest, overwrite = true)
            "Download/WaliAsuhCare/$displayName"
        }
    }

    private fun clearOldTemporaryMerges(cacheDir: File) {
        val now = System.currentTimeMillis()
        cacheDir.listFiles()?.forEach { f ->
            if (f.name.startsWith(CACHE_FILE_PREFIX) && (now - f.lastModified()) > 1000L * 60L * 15L) {
                runCatching { f.delete() }
            }
        }
    }

    private fun queryUriMetadata(context: Context, uri: Uri): Pair<String?, Long> {
        var name: String? = null
        var size = 0L
        runCatching {
            context.contentResolver.query(
                uri,
                arrayOf(OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE),
                null,
                null,
                null
            )?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (nameIdx >= 0) name = cursor.getString(nameIdx)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) size = cursor.getLong(sizeIdx)
                }
            }
        }
        return name to size
    }

    private fun pfdLengthFallback(context: Context, uri: Uri): Long {
        return context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length }?.takeIf { it > 0L } ?: 0L
    }
}
