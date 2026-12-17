package com.example.util

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Matrix
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.pdf.PdfDocument
import android.graphics.pdf.PdfRenderer
import android.media.ExifInterface
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.os.ParcelFileDescriptor
import android.provider.MediaStore
import android.provider.OpenableColumns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

enum class PdfCompressionLevel(val maxSidePx: Int, val jpegQuality: Int) {
    LIGHT(maxSidePx = 1550, jpegQuality = 82),
    MEDIUM(maxSidePx = 1150, jpegQuality = 60),
    EXTREME(maxSidePx = 850, jpegQuality = 38)
}

enum class ImageToPdfPageMode {
    FIT_IMAGE,
    A4_PORTRAIT
}

data class PdfCompressionOutputResult(
    val cachePdfFile: File,
    val savedLocationLabel: String,
    val fileName: String,
    val originalSizeBytes: Long,
    val compressedSizeBytes: Long,
    val totalPages: Int,
    val savedPercent: Int
)

data class PdfOrganizerPageSpec(
    val originalZeroIndex: Int,
    val rotationDegrees: Int = 0
)

data class PdfSplitBatchResult(
    val cachePdfFiles: List<File>,
    val savedLocationLabels: List<String>,
    val totalPagesExported: Int
)

data class PdfToImagesOutputResult(
    val cacheImageFiles: List<File>,
    val savedCount: Int,
    val savedLocationLabel: String
)

data class ImageToPdfSourceItem(
    val id: String = UUID.randomUUID().toString(),
    val uri: Uri,
    val displayName: String,
    val sizeBytes: Long
)

data class SignatureStroke(
    val normalizedPoints: List<Pair<Float, Float>>,
    val colorInt: Int,
    val strokeWidthFactor: Float = 0.012f
)

data class PdfSignaturePlacement(
    val targetZeroBasedPage: Int,
    val normalizedCenterX: Float = 0.74f,
    val normalizedCenterY: Float = 0.80f,
    val widthRatio: Float = 0.34f,
    val stampCaption: String = ""
)

object PdfToolboxHelper {
    private const val CACHE_PDF_DIR = "pdfs"
    private const val CACHE_IMG_DIR = "cam_scanner"
    private const val TEMP_PREFIX = "pdf_tool_"
    private const val A4_WIDTH_PX = 1240
    private const val A4_HEIGHT_PX = 1754

    fun defaultToolFileName(prefix: String, nowMillis: Long = System.currentTimeMillis()): String {
        val stamp = SimpleDateFormat("ddMMyy_HHmm", Locale.forLanguageTag("id-ID")).format(Date(nowMillis))
        return "${prefix}_$stamp"
    }

    fun rotateClockwise(currentDegrees: Int): Int = ((currentDegrees % 360) + 360 + 90) % 360

    fun parsePageRangeSelection(input: String, totalPages: Int): Set<Int> {
        if (totalPages <= 0) return emptySet()
        val trimmed = input.trim()
        if (trimmed.isBlank()) return emptySet()
        val result = linkedSetOf<Int>()
        trimmed.split(",", ";").forEach { token ->
            val part = token.trim()
            if (part.isEmpty()) return@forEach
            if (part.contains("-")) {
                val bounds = part.split("-", limit = 2)
                val start = bounds.getOrNull(0)?.trim()?.toIntOrNull()
                val end = bounds.getOrNull(1)?.trim()?.toIntOrNull()
                if (start != null && end != null) {
                    val low = minOf(start, end).coerceIn(1, totalPages)
                    val high = maxOf(start, end).coerceIn(1, totalPages)
                    for (p in low..high) {
                        result.add(p - 1)
                    }
                }
            } else {
                val single = part.toIntOrNull()
                if (single != null && single in 1..totalPages) {
                    result.add(single - 1)
                }
            }
        }
        return result
    }

    suspend fun renderPdfThumbnails(
        context: Context,
        source: PdfMergeSourceItem,
        maxThumbSidePx: Int = 220,
        maxRenderCount: Int = 40
    ): List<Bitmap?> = withContext(Dispatchers.IO) {
        runCatching {
            val descriptor = openDescriptor(context, source, isEn = false)
            descriptor.use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    val count = renderer.pageCount
                    val limit = minOf(count, maxRenderCount)
                    val thumbs = MutableList<Bitmap?>(count) { null }
                    for (i in 0 until limit) {
                        val page = renderer.openPage(i)
                        try {
                            val w = page.width.coerceAtLeast(1)
                            val h = page.height.coerceAtLeast(1)
                            val scale = maxThumbSidePx.toFloat() / max(w, h).toFloat()
                            val tw = (w * scale).roundToInt().coerceIn(48, maxThumbSidePx)
                            val th = (h * scale).roundToInt().coerceIn(48, maxThumbSidePx)
                            val bmp = Bitmap.createBitmap(tw, th, Bitmap.Config.RGB_565)
                            bmp.eraseColor(Color.WHITE)
                            page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                            thumbs[i] = bmp
                        } finally {
                            page.close()
                        }
                    }
                    thumbs
                }
            }
        }.getOrDefault(emptyList())
    }

    suspend fun renderSinglePagePreview(
        context: Context,
        source: PdfMergeSourceItem,
        zeroBasedPage: Int,
        maxSidePx: Int = 920
    ): Bitmap? = withContext(Dispatchers.IO) {
        runCatching {
            val descriptor = openDescriptor(context, source, isEn = false)
            descriptor.use { pfd ->
                PdfRenderer(pfd).use { renderer ->
                    if (zeroBasedPage !in 0 until renderer.pageCount) return@runCatching null
                    val page = renderer.openPage(zeroBasedPage)
                    try {
                        val w = page.width.coerceAtLeast(1)
                        val h = page.height.coerceAtLeast(1)
                        val scale = (maxSidePx.toFloat() / max(w, h).toFloat()).coerceAtMost(2.5f)
                        val tw = (w * scale).roundToInt().coerceIn(1, maxSidePx)
                        val th = (h * scale).roundToInt().coerceIn(1, maxSidePx)
                        val bmp = Bitmap.createBitmap(tw, th, Bitmap.Config.ARGB_8888)
                        bmp.eraseColor(Color.WHITE)
                        page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                        bmp
                    } finally {
                        page.close()
                    }
                }
            }
        }.getOrNull()
    }

    suspend fun compressPdfToDevice(
        context: Context,
        source: PdfMergeSourceItem,
        level: PdfCompressionLevel,
        outputBaseName: String,
        isEn: Boolean = false,
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> }
    ): Result<PdfCompressionOutputResult> = withContext(Dispatchers.IO) {
        runCatching {
            val cacheDir = ensureCachePdfDir(context)
            val safeBase = PdfMergerHelper.sanitizeOutputBaseName(outputBaseName)
            val suffix = (System.currentTimeMillis() % 10000L).toString().padStart(4, '0')
            val finalDisplayName = "${safeBase}_$suffix.pdf"
            val tempFile = File(cacheDir, "$TEMP_PREFIX$finalDisplayName")

            val notifSession = DownloadNotificationHelper.begin(
                context = context,
                taskTitle = if (isEn) "Compress PDF" else "Kompres PDF",
                isEn = isEn,
                initialTotalSteps = source.pageCount.coerceAtLeast(1)
            )
            try {
                val outPdf = PdfDocument()
                var renderedPages = 0
                try {
                    openDescriptor(context, source, isEn).use { pfd ->
                        PdfRenderer(pfd).use { renderer ->
                            val total = renderer.pageCount.coerceAtLeast(1)
                            for (idx in 0 until renderer.pageCount) {
                                val srcPage = renderer.openPage(idx)
                                val w = srcPage.width.coerceAtLeast(1)
                                val h = srcPage.height.coerceAtLeast(1)
                                val scale = (level.maxSidePx.toFloat() / max(w, h).toFloat()).coerceAtMost(1.8f)
                                val tw = (w * scale).roundToInt().coerceIn(120, level.maxSidePx)
                                val th = (h * scale).roundToInt().coerceIn(120, level.maxSidePx)
                                val rawBitmap = Bitmap.createBitmap(tw, th, Bitmap.Config.ARGB_8888)
                                try {
                                    rawBitmap.eraseColor(Color.WHITE)
                                    srcPage.render(rawBitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                                } finally {
                                    srcPage.close()
                                }

                                val jpegBytes = ByteArrayOutputStream().use { baos ->
                                    rawBitmap.compress(Bitmap.CompressFormat.JPEG, level.jpegQuality, baos)
                                    rawBitmap.recycle()
                                    baos.toByteArray()
                                }
                                val compressedBmp = BitmapFactory.decodeByteArray(jpegBytes, 0, jpegBytes.size)
                                    ?: error(if (isEn) "Failed to re-encode page ${idx + 1}" else "Gagal memproses halaman ${idx + 1}")

                                renderedPages++
                                val pageInfo = PdfDocument.PageInfo.Builder(
                                    compressedBmp.width.coerceAtLeast(1),
                                    compressedBmp.height.coerceAtLeast(1),
                                    renderedPages
                                ).create()
                                val outPage = outPdf.startPage(pageInfo)
                                try {
                                    outPage.canvas.drawColor(Color.WHITE)
                                    outPage.canvas.drawBitmap(compressedBmp, 0f, 0f, null)
                                } finally {
                                    outPdf.finishPage(outPage)
                                    compressedBmp.recycle()
                                }
                                onProgress(renderedPages, total)
                                notifSession.updateProgress(renderedPages, total, if (isEn) "pages" else "hal")
                            }
                        }
                    }
                    FileOutputStream(tempFile).use { fos -> outPdf.writeTo(fos) }
                } finally {
                    outPdf.close()
                }

                if (!tempFile.exists() || tempFile.length() <= 0L) {
                    error(if (isEn) "Failed to build compressed PDF." else "Gagal membuat PDF terkompresi.")
                }

                val savedLabel = savePdfToDeviceDownloads(context, finalDisplayName, tempFile)
                val originalSize = source.sizeBytes.coerceAtLeast(tempFile.length())
                val newSize = tempFile.length()
                val savedPct = if (originalSize > 0L && newSize < originalSize) {
                    (((originalSize - newSize) * 100.0) / originalSize).roundToInt().coerceIn(0, 99)
                } else {
                    0
                }

                notifSession.complete(
                    fileName = finalDisplayName,
                    savedLocationLabel = savedLabel,
                    previewFile = tempFile,
                    mimeType = "application/pdf",
                    extraSummary = "${PdfMergerHelper.formatFileSize(newSize)} ($savedPct% ${if (isEn) "smaller" else "lebih hemat"})"
                )

                PdfCompressionOutputResult(
                    cachePdfFile = tempFile,
                    savedLocationLabel = savedLabel,
                    fileName = finalDisplayName,
                    originalSizeBytes = source.sizeBytes,
                    compressedSizeBytes = newSize,
                    totalPages = renderedPages,
                    savedPercent = savedPct
                )
            } catch (t: Throwable) {
                notifSession.fail(t.message)
                throw t
            }
        }
    }

    suspend fun buildOrganizedPdfToDevice(
        context: Context,
        source: PdfMergeSourceItem,
        pageSpecs: List<PdfOrganizerPageSpec>,
        outputBaseName: String,
        isEn: Boolean = false,
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> }
    ): Result<PdfMergeOutputResult> = withContext(Dispatchers.IO) {
        runCatching {
            if (pageSpecs.isEmpty()) {
                error(if (isEn) "Select at least 1 PDF page." else "Pilih minimal 1 halaman PDF.")
            }
            val cacheDir = ensureCachePdfDir(context)
            val safeBase = PdfMergerHelper.sanitizeOutputBaseName(outputBaseName)
            val suffix = (System.currentTimeMillis() % 10000L).toString().padStart(4, '0')
            val finalDisplayName = "${safeBase}_$suffix.pdf"
            val tempFile = File(cacheDir, "$TEMP_PREFIX$finalDisplayName")

            val notifSession = DownloadNotificationHelper.begin(
                context = context,
                taskTitle = if (isEn) "Arrange PDF" else "Atur Halaman PDF",
                isEn = isEn,
                initialTotalSteps = pageSpecs.size.coerceAtLeast(1)
            )
            try {
                val outPdf = PdfDocument()
                var written = 0
                try {
                    openDescriptor(context, source, isEn).use { pfd ->
                        PdfRenderer(pfd).use { renderer ->
                            val total = pageSpecs.size
                            pageSpecs.forEach { spec ->
                                if (spec.originalZeroIndex !in 0 until renderer.pageCount) return@forEach
                                val rendered = renderTransformedPageBitmap(renderer, spec.originalZeroIndex, spec.rotationDegrees)
                                written++
                                val pageInfo = PdfDocument.PageInfo.Builder(
                                    rendered.width.coerceAtLeast(1),
                                    rendered.height.coerceAtLeast(1),
                                    written
                                ).create()
                                val outPage = outPdf.startPage(pageInfo)
                                try {
                                    outPage.canvas.drawColor(Color.WHITE)
                                    outPage.canvas.drawBitmap(rendered, 0f, 0f, null)
                                } finally {
                                    outPdf.finishPage(outPage)
                                    rendered.recycle()
                                }
                                onProgress(written, total)
                                notifSession.updateProgress(written, total, if (isEn) "pages" else "hal")
                            }
                        }
                    }
                    if (written <= 0) {
                        error(if (isEn) "No valid pages selected." else "Tidak ada halaman valid yang dipilih.")
                    }
                    FileOutputStream(tempFile).use { fos -> outPdf.writeTo(fos) }
                } finally {
                    outPdf.close()
                }

                val savedLabel = savePdfToDeviceDownloads(context, finalDisplayName, tempFile)
                notifSession.complete(
                    fileName = finalDisplayName,
                    savedLocationLabel = savedLabel,
                    previewFile = tempFile,
                    mimeType = "application/pdf",
                    extraSummary = "$written ${if (isEn) "pages" else "halaman"} • ${PdfMergerHelper.formatFileSize(tempFile.length())}"
                )
                PdfMergeOutputResult(
                    cachePdfFile = tempFile,
                    savedLocationLabel = savedLabel,
                    fileName = finalDisplayName,
                    totalFilesMerged = 1,
                    totalPages = written,
                    outputSizeBytes = tempFile.length()
                )
            } catch (t: Throwable) {
                notifSession.fail(t.message)
                throw t
            }
        }
    }

    suspend fun splitEachSelectedPageToDevice(
        context: Context,
        source: PdfMergeSourceItem,
        pageSpecs: List<PdfOrganizerPageSpec>,
        outputBaseName: String,
        isEn: Boolean = false,
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> }
    ): Result<PdfSplitBatchResult> = withContext(Dispatchers.IO) {
        runCatching {
            if (pageSpecs.isEmpty()) {
                error(if (isEn) "Select at least 1 page to split." else "Pilih minimal 1 halaman untuk dipisah.")
            }
            val cacheDir = ensureCachePdfDir(context)
            val safeBase = PdfMergerHelper.sanitizeOutputBaseName(outputBaseName)
            val suffix = (System.currentTimeMillis() % 10000L).toString().padStart(4, '0')
            val outFiles = mutableListOf<File>()
            val outLabels = mutableListOf<String>()

            val notifSession = DownloadNotificationHelper.begin(
                context = context,
                taskTitle = if (isEn) "Split PDF" else "Pisah Halaman PDF",
                isEn = isEn,
                initialTotalSteps = pageSpecs.size.coerceAtLeast(1)
            )
            try {
                openDescriptor(context, source, isEn).use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        val total = pageSpecs.size
                        pageSpecs.forEachIndexed { idx, spec ->
                            if (spec.originalZeroIndex !in 0 until renderer.pageCount) return@forEachIndexed
                            val singleName = "${safeBase}_Hal${spec.originalZeroIndex + 1}_$suffix.pdf"
                            val tempFile = File(cacheDir, "$TEMP_PREFIX$singleName")
                            val doc = PdfDocument()
                            try {
                                val rendered = renderTransformedPageBitmap(renderer, spec.originalZeroIndex, spec.rotationDegrees)
                                val info = PdfDocument.PageInfo.Builder(
                                    rendered.width.coerceAtLeast(1),
                                    rendered.height.coerceAtLeast(1),
                                    1
                                ).create()
                                val outPage = doc.startPage(info)
                                try {
                                    outPage.canvas.drawColor(Color.WHITE)
                                    outPage.canvas.drawBitmap(rendered, 0f, 0f, null)
                                } finally {
                                    doc.finishPage(outPage)
                                    rendered.recycle()
                                }
                                FileOutputStream(tempFile).use { fos -> doc.writeTo(fos) }
                            } finally {
                                doc.close()
                            }
                            if (tempFile.exists() && tempFile.length() > 0L) {
                                outFiles.add(tempFile)
                                outLabels.add(savePdfToDeviceDownloads(context, singleName, tempFile))
                            }
                            onProgress(idx + 1, total)
                            notifSession.updateProgress(idx + 1, total, if (isEn) "files" else "file")
                        }
                    }
                }
                if (outFiles.isEmpty()) {
                    error(if (isEn) "No PDF pages could be split." else "Tidak ada halaman PDF yang berhasil dipisah.")
                }
                notifSession.complete(
                    fileName = "${safeBase}_$suffix (${outFiles.size} PDF)",
                    savedLocationLabel = outLabels.firstOrNull() ?: "Download/WaliAsuhCare",
                    previewFile = outFiles.firstOrNull(),
                    mimeType = "application/pdf"
                )
                PdfSplitBatchResult(
                    cachePdfFiles = outFiles,
                    savedLocationLabels = outLabels,
                    totalPagesExported = outFiles.size
                )
            } catch (t: Throwable) {
                notifSession.fail(t.message)
                throw t
            }
        }
    }

    suspend fun exportPdfPagesToGallery(
        context: Context,
        source: PdfMergeSourceItem,
        selectedZeroIndices: List<Int>,
        outputBaseName: String,
        highQuality: Boolean = true,
        isEn: Boolean = false,
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> }
    ): Result<PdfToImagesOutputResult> = withContext(Dispatchers.IO) {
        runCatching {
            if (selectedZeroIndices.isEmpty()) {
                error(if (isEn) "Select at least 1 PDF page." else "Pilih minimal 1 halaman PDF.")
            }
            val cacheDir = File(context.cacheDir, CACHE_IMG_DIR).apply { if (!exists()) mkdirs() }
            val safeBase = PdfMergerHelper.sanitizeOutputBaseName(outputBaseName)
            val stamp = (System.currentTimeMillis() % 10000L).toString().padStart(4, '0')
            val maxSide = if (highQuality) 2200 else 1280
            val quality = if (highQuality) 95 else 78
            val savedFiles = mutableListOf<File>()
            var gallerySavedCount = 0

            val notifSession = DownloadNotificationHelper.begin(
                context = context,
                taskTitle = if (isEn) "PDF to Images" else "PDF ke Gambar",
                isEn = isEn,
                initialTotalSteps = selectedZeroIndices.size.coerceAtLeast(1)
            )
            try {
                openDescriptor(context, source, isEn).use { pfd ->
                    PdfRenderer(pfd).use { renderer ->
                        val validIndices = selectedZeroIndices.filter { it in 0 until renderer.pageCount }
                        if (validIndices.isEmpty()) {
                            error(if (isEn) "Selected pages are invalid." else "Halaman terpilih tidak valid.")
                        }
                        validIndices.forEachIndexed { orderIdx, pageIdx ->
                            val page = renderer.openPage(pageIdx)
                            val bmp = try {
                                val w = page.width.coerceAtLeast(1)
                                val h = page.height.coerceAtLeast(1)
                                val scale = (maxSide.toFloat() / max(w, h).toFloat()).coerceAtMost(2.5f)
                                val tw = (w * scale).roundToInt().coerceIn(1, maxSide)
                                val th = (h * scale).roundToInt().coerceIn(1, maxSide)
                                Bitmap.createBitmap(tw, th, Bitmap.Config.ARGB_8888).also { bitmap ->
                                    bitmap.eraseColor(Color.WHITE)
                                    page.render(bitmap, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
                                }
                            } finally {
                                page.close()
                            }

                            val fileName = "${safeBase}_Hal${pageIdx + 1}_$stamp.jpg"
                            val cacheImg = File(cacheDir, fileName)
                            FileOutputStream(cacheImg).use { fos ->
                                bmp.compress(Bitmap.CompressFormat.JPEG, quality, fos)
                            }
                            bmp.recycle()

                            if (cacheImg.exists() && cacheImg.length() > 0L) {
                                savedFiles.add(cacheImg)
                                saveJpgToGalleryPictures(context, fileName, cacheImg)
                                gallerySavedCount++
                            }
                            onProgress(orderIdx + 1, validIndices.size)
                            notifSession.updateProgress(orderIdx + 1, validIndices.size, "JPG")
                        }
                    }
                }

                if (gallerySavedCount <= 0) {
                    error(if (isEn) "Failed to export PDF pages." else "Gagal mengekspor halaman PDF ke gambar.")
                }
                val locationLabel = "Pictures/WaliAsuhCare ($gallerySavedCount JPG)"
                notifSession.complete(
                    fileName = if (gallerySavedCount == 1) savedFiles.first().name else "${safeBase}_$stamp ($gallerySavedCount JPG)",
                    savedLocationLabel = locationLabel,
                    previewFile = savedFiles.firstOrNull(),
                    mimeType = "image/jpeg"
                )
                PdfToImagesOutputResult(
                    cacheImageFiles = savedFiles,
                    savedCount = gallerySavedCount,
                    savedLocationLabel = locationLabel
                )
            } catch (t: Throwable) {
                notifSession.fail(t.message)
                throw t
            }
        }
    }

    suspend fun inspectImageUri(
        context: Context,
        uri: Uri
    ): Result<ImageToPdfSourceItem> = withContext(Dispatchers.IO) {
        runCatching {
            val (name, size) = queryUriMetadata(context, uri)
            val resolvedName = name?.takeIf { it.isNotBlank() }
                ?: uri.lastPathSegment?.substringAfterLast('/')?.takeIf { it.isNotBlank() }
                ?: "Foto_Galeri.jpg"
            val resolvedSize = size.takeIf { it > 0L }
                ?: runCatching {
                    context.contentResolver.openAssetFileDescriptor(uri, "r")?.use { it.length }?.takeIf { it > 0L } ?: 0L
                }.getOrDefault(0L)
            ImageToPdfSourceItem(
                uri = uri,
                displayName = resolvedName,
                sizeBytes = resolvedSize
            )
        }
    }

    suspend fun convertImagesToPdfToDevice(
        context: Context,
        images: List<ImageToPdfSourceItem>,
        outputBaseName: String,
        pageMode: ImageToPdfPageMode = ImageToPdfPageMode.A4_PORTRAIT,
        isEn: Boolean = false,
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> }
    ): Result<PdfMergeOutputResult> = withContext(Dispatchers.IO) {
        runCatching {
            if (images.isEmpty()) {
                error(if (isEn) "Select at least 1 image." else "Pilih minimal 1 gambar.")
            }
            val cacheDir = ensureCachePdfDir(context)
            val safeBase = PdfMergerHelper.sanitizeOutputBaseName(outputBaseName)
            val suffix = (System.currentTimeMillis() % 10000L).toString().padStart(4, '0')
            val finalDisplayName = "${safeBase}_$suffix.pdf"
            val tempFile = File(cacheDir, "$TEMP_PREFIX$finalDisplayName")

            val notifSession = DownloadNotificationHelper.begin(
                context = context,
                taskTitle = if (isEn) "Images to PDF" else "Foto ke PDF",
                isEn = isEn,
                initialTotalSteps = images.size.coerceAtLeast(1)
            )
            try {
                val outPdf = PdfDocument()
                var pagesWritten = 0
                val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                try {
                    images.forEachIndexed { idx, img ->
                        val bitmap = decodeUriBitmap(context, img.uri, maxSidePx = 1800) ?: return@forEachIndexed
                        pagesWritten++
                        try {
                            if (pageMode == ImageToPdfPageMode.A4_PORTRAIT) {
                                val pageInfo = PdfDocument.PageInfo.Builder(A4_WIDTH_PX, A4_HEIGHT_PX, pagesWritten).create()
                                val page = outPdf.startPage(pageInfo)
                                try {
                                    page.canvas.drawColor(Color.WHITE)
                                    val margin = 52f
                                    val availW = A4_WIDTH_PX - margin * 2f
                                    val availH = A4_HEIGHT_PX - margin * 2f
                                    val fitScale = minOf(availW / bitmap.width.toFloat(), availH / bitmap.height.toFloat())
                                    val drawW = bitmap.width * fitScale
                                    val drawH = bitmap.height * fitScale
                                    val left = (A4_WIDTH_PX - drawW) / 2f
                                    val top = (A4_HEIGHT_PX - drawH) / 2f
                                    page.canvas.drawBitmap(
                                        bitmap,
                                        null,
                                        RectF(left, top, left + drawW, top + drawH),
                                        paint
                                    )
                                } finally {
                                    outPdf.finishPage(page)
                                }
                            } else {
                                val pw = bitmap.width.coerceAtLeast(100)
                                val ph = bitmap.height.coerceAtLeast(100)
                                val pageInfo = PdfDocument.PageInfo.Builder(pw, ph, pagesWritten).create()
                                val page = outPdf.startPage(pageInfo)
                                try {
                                    page.canvas.drawColor(Color.WHITE)
                                    page.canvas.drawBitmap(bitmap, 0f, 0f, paint)
                                } finally {
                                    outPdf.finishPage(page)
                                }
                            }
                        } finally {
                            bitmap.recycle()
                        }
                        onProgress(idx + 1, images.size)
                        notifSession.updateProgress(idx + 1, images.size, if (isEn) "photos" else "foto")
                    }

                    if (pagesWritten <= 0) {
                        error(if (isEn) "Unable to decode selected images." else "Gambar yang dipilih tidak dapat diproses.")
                    }
                    FileOutputStream(tempFile).use { fos -> outPdf.writeTo(fos) }
                } finally {
                    outPdf.close()
                }

                val savedLabel = savePdfToDeviceDownloads(context, finalDisplayName, tempFile)
                notifSession.complete(
                    fileName = finalDisplayName,
                    savedLocationLabel = savedLabel,
                    previewFile = tempFile,
                    mimeType = "application/pdf",
                    extraSummary = "$pagesWritten ${if (isEn) "pages" else "halaman"} • ${PdfMergerHelper.formatFileSize(tempFile.length())}"
                )
                PdfMergeOutputResult(
                    cachePdfFile = tempFile,
                    savedLocationLabel = savedLabel,
                    fileName = finalDisplayName,
                    totalFilesMerged = images.size,
                    totalPages = pagesWritten,
                    outputSizeBytes = tempFile.length()
                )
            } catch (t: Throwable) {
                notifSession.fail(t.message)
                throw t
            }
        }
    }

    suspend fun signPdfToDevice(
        context: Context,
        source: PdfMergeSourceItem,
        strokes: List<SignatureStroke>,
        placement: PdfSignaturePlacement,
        outputBaseName: String,
        isEn: Boolean = false,
        onProgress: (done: Int, total: Int) -> Unit = { _, _ -> }
    ): Result<PdfMergeOutputResult> = withContext(Dispatchers.IO) {
        runCatching {
            val hasInk = strokes.any { it.normalizedPoints.size >= 2 }
            if (!hasInk && placement.stampCaption.isBlank()) {
                error(
                    if (isEn) "Draw a signature or enter a stamp label first."
                    else "Buat goresan tanda tangan atau isi label stempel terlebih dahulu."
                )
            }
            val cacheDir = ensureCachePdfDir(context)
            val safeBase = PdfMergerHelper.sanitizeOutputBaseName(outputBaseName)
            val suffix = (System.currentTimeMillis() % 10000L).toString().padStart(4, '0')
            val finalDisplayName = "${safeBase}_$suffix.pdf"
            val tempFile = File(cacheDir, "$TEMP_PREFIX$finalDisplayName")

            val notifSession = DownloadNotificationHelper.begin(
                context = context,
                taskTitle = if (isEn) "Sign PDF" else "Tanda Tangan PDF",
                isEn = isEn,
                initialTotalSteps = source.pageCount.coerceAtLeast(1)
            )
            try {
                val outPdf = PdfDocument()
                var written = 0
                try {
                    openDescriptor(context, source, isEn).use { pfd ->
                        PdfRenderer(pfd).use { renderer ->
                            val total = renderer.pageCount.coerceAtLeast(1)
                            val safeTargetPage = placement.targetZeroBasedPage.coerceIn(0, renderer.pageCount - 1)
                            for (idx in 0 until renderer.pageCount) {
                                val pageBmp = renderTransformedPageBitmap(renderer, idx, 0)
                                written++
                                val pageInfo = PdfDocument.PageInfo.Builder(
                                    pageBmp.width.coerceAtLeast(1),
                                    pageBmp.height.coerceAtLeast(1),
                                    written
                                ).create()
                                val outPage = outPdf.startPage(pageInfo)
                                try {
                                    outPage.canvas.drawColor(Color.WHITE)
                                    outPage.canvas.drawBitmap(pageBmp, 0f, 0f, null)
                                    if (idx == safeTargetPage) {
                                        drawSignatureOverlayOnCanvas(
                                            canvas = outPage.canvas,
                                            pageWidth = pageBmp.width.toFloat(),
                                            pageHeight = pageBmp.height.toFloat(),
                                            strokes = strokes,
                                            placement = placement
                                        )
                                    }
                                } finally {
                                    outPdf.finishPage(outPage)
                                    pageBmp.recycle()
                                }
                                onProgress(written, total)
                                notifSession.updateProgress(written, total, if (isEn) "pages" else "hal")
                            }
                        }
                    }
                    FileOutputStream(tempFile).use { fos -> outPdf.writeTo(fos) }
                } finally {
                    outPdf.close()
                }

                val savedLabel = savePdfToDeviceDownloads(context, finalDisplayName, tempFile)
                notifSession.complete(
                    fileName = finalDisplayName,
                    savedLocationLabel = savedLabel,
                    previewFile = tempFile,
                    mimeType = "application/pdf",
                    extraSummary = "$written ${if (isEn) "pages" else "halaman"} • ${PdfMergerHelper.formatFileSize(tempFile.length())}"
                )
                PdfMergeOutputResult(
                    cachePdfFile = tempFile,
                    savedLocationLabel = savedLabel,
                    fileName = finalDisplayName,
                    totalFilesMerged = 1,
                    totalPages = written,
                    outputSizeBytes = tempFile.length()
                )
            } catch (t: Throwable) {
                notifSession.fail(t.message)
                throw t
            }
        }
    }

    private fun drawSignatureOverlayOnCanvas(
        canvas: Canvas,
        pageWidth: Float,
        pageHeight: Float,
        strokes: List<SignatureStroke>,
        placement: PdfSignaturePlacement
    ) {
        val boxW = (pageWidth * placement.widthRatio.coerceIn(0.16f, 0.72f))
        val boxH = boxW * 0.50f
        val left = (pageWidth * placement.normalizedCenterX - boxW / 2f).coerceIn(12f, (pageWidth - boxW - 12f).coerceAtLeast(12f))
        val top = (pageHeight * placement.normalizedCenterY - boxH / 2f).coerceIn(12f, (pageHeight - boxH - 28f).coerceAtLeast(12f))

        strokes.forEach { stroke ->
            if (stroke.normalizedPoints.size < 2) return@forEach
            val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = stroke.colorInt
                style = Paint.Style.STROKE
                strokeCap = Paint.Cap.ROUND
                strokeJoin = Paint.Join.ROUND
                strokeWidth = (boxW * stroke.strokeWidthFactor).coerceIn(2.5f, 12f)
            }
            val path = Path()
            stroke.normalizedPoints.forEachIndexed { i, pt ->
                val x = left + pt.first.coerceIn(0f, 1f) * boxW
                val y = top + pt.second.coerceIn(0f, 1f) * boxH
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            canvas.drawPath(path, paint)
        }

        val caption = placement.stampCaption.trim()
        if (caption.isNotBlank()) {
            val textColor = strokes.firstOrNull()?.colorInt ?: Color.parseColor("#1E3A8A")
            val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = textColor
                textSize = (boxW * 0.085f).coerceIn(14f, 30f)
                textAlign = Paint.Align.CENTER
                isFakeBoldText = true
            }
            canvas.drawText(caption, left + boxW / 2f, top + boxH + textPaint.textSize * 1.15f, textPaint)
        }
    }

    private fun renderTransformedPageBitmap(
        renderer: PdfRenderer,
        pageIndex: Int,
        rotationDegrees: Int
    ): Bitmap {
        val page = renderer.openPage(pageIndex)
        val raw = try {
            val w = page.width.coerceAtLeast(1)
            val h = page.height.coerceAtLeast(1)
            val maxSide = 1650
            val scale = (maxSide.toFloat() / max(w, h).toFloat()).coerceAtMost(2.0f)
            val tw = (w * scale).roundToInt().coerceIn(1, maxSide)
            val th = (h * scale).roundToInt().coerceIn(1, maxSide)
            Bitmap.createBitmap(tw, th, Bitmap.Config.ARGB_8888).also { bmp ->
                bmp.eraseColor(Color.WHITE)
                page.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT)
            }
        } finally {
            page.close()
        }
        val normRot = ((rotationDegrees % 360) + 360) % 360
        if (normRot == 0) return raw
        val matrix = Matrix().apply { postRotate(normRot.toFloat()) }
        return Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true).also {
            if (it !== raw) raw.recycle()
        }
    }

    private fun openDescriptor(
        context: Context,
        source: PdfMergeSourceItem,
        isEn: Boolean
    ): ParcelFileDescriptor {
        source.localFile?.let { file ->
            if (!file.exists() || file.length() <= 0L) {
                error(if (isEn) "File \"${source.displayName}\" is missing." else "File \"${source.displayName}\" tidak ditemukan.")
            }
            return ParcelFileDescriptor.open(file, ParcelFileDescriptor.MODE_READ_ONLY)
        }
        val uri = source.uri ?: error(if (isEn) "Invalid PDF source." else "Sumber PDF tidak valid.")
        return context.contentResolver.openFileDescriptor(uri, "r")
            ?: error(if (isEn) "Unable to read \"${source.displayName}\"." else "Gagal membaca \"${source.displayName}\".")
    }

    private fun ensureCachePdfDir(context: Context): File =
        File(context.cacheDir, CACHE_PDF_DIR).apply {
            if (!exists()) mkdirs()
            val now = System.currentTimeMillis()
            listFiles()?.forEach { f ->
                if (f.name.startsWith(TEMP_PREFIX) && (now - f.lastModified()) > 1000L * 60L * 15L) {
                    runCatching { f.delete() }
                }
            }
        }

    private fun savePdfToDeviceDownloads(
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
                } ?: error("Cannot open Downloads stream")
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

    private fun saveJpgToGalleryPictures(
        context: Context,
        displayName: String,
        sourceImg: File
    ) {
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
                ?: error("MediaStore Images insert failed")
            try {
                resolver.openOutputStream(uri)?.use { out ->
                    sourceImg.inputStream().use { input -> input.copyTo(out) }
                } ?: error("Cannot open Pictures stream")
                resolver.update(
                    uri,
                    ContentValues().apply { put(MediaStore.Images.Media.IS_PENDING, 0) },
                    null,
                    null
                )
            } catch (e: Exception) {
                runCatching { resolver.delete(uri, null, null) }
                throw e
            }
        } else {
            val dir = File(
                context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: context.filesDir,
                "WaliAsuhCare"
            ).apply { if (!exists()) mkdirs() }
            val dest = File(dir, displayName)
            sourceImg.copyTo(dest, overwrite = true)
        }
    }

    private fun decodeUriBitmap(context: Context, uri: Uri, maxSidePx: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var inSample = 1
        while ((bounds.outWidth / inSample) > maxSidePx * 2 || (bounds.outHeight / inSample) > maxSidePx * 2) {
            inSample *= 2
        }
        val opts = BitmapFactory.Options().apply {
            inSampleSize = inSample
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = context.contentResolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, opts) }
            ?: return null
        val rotDeg = runCatching {
            context.contentResolver.openInputStream(uri)?.use { input ->
                when (ExifInterface(input).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f
        }.getOrDefault(0f)
        val rotated = if (rotDeg != 0f) {
            val m = Matrix().apply { postRotate(rotDeg) }
            Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, m, true).also {
                if (it !== decoded) decoded.recycle()
            }
        } else {
            decoded
        }
        val curMax = max(rotated.width, rotated.height)
        if (curMax <= maxSidePx) return rotated
        val scale = maxSidePx.toFloat() / curMax.toFloat()
        val tw = (rotated.width * scale).roundToInt().coerceAtLeast(1)
        val th = (rotated.height * scale).roundToInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(rotated, tw, th, true).also {
            if (it !== rotated) rotated.recycle()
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
}
