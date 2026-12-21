package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.data.model.HomeVisitHelper
import com.example.data.model.HomeVisitReport
import com.example.data.model.JournalImageAttachment
import com.example.data.model.SchoolProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object HomeVisitPdfHelper {

    suspend fun generateReportPdf(
        context: Context,
        report: HomeVisitReport,
        schoolProfile: SchoolProfile = SchoolProfile()
    ): File? = withContext(Dispatchers.IO) {
        try {
            val loadedBitmaps = report.photos.take(HomeVisitHelper.MAX_PHOTOS).mapNotNull { att ->
                loadAttachmentBitmap(att)
            }

            val document = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val marginX = 52f
            val contentWidth = pageWidth - (marginX * 2f)
            val bottomLimit = pageHeight - 54f

            var pageNumber = 1
            var page = document.startPage(
                PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            )
            var canvas = page.canvas
            val paint = Paint().apply { isAntiAlias = true }

            var y = 62f

            // Header matching official template:
            // LAPORAN SUPERVISI PEMBELAJARAN MANDIRI
            // SEKOLAH RAKYAT KABUPATEN KEDIRI
            val schoolNameUpper = schoolProfile.schoolName
                .trim()
                .ifBlank { "SEKOLAH RAKYAT KABUPATEN KEDIRI" }
                .uppercase(Locale.getDefault())

            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 13f
            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText("LAPORAN SUPERVISI PEMBELAJARAN MANDIRI", pageWidth / 2f, y, paint)
            y += 18f
            canvas.drawText(schoolNameUpper, pageWidth / 2f, y, paint)
            y += 28f

            // Key-value fields matching official template
            paint.textAlign = Paint.Align.LEFT
            val labelX = marginX
            val colonX = marginX + 124f
            val valueX = marginX + 136f
            val valueMaxWidth = (pageWidth - marginX) - valueX

            val fields = listOf(
                "NAMA SISWA" to report.studentName.ifBlank { "-" },
                "KELAS" to report.studentClass.ifBlank { "-" },
                "ALAMAT SISWA" to report.studentAddress.ifBlank { "-" },
                "NAMA ORTU/WALI" to report.parentName.ifBlank { "-" },
                "HARI, TANGGAL" to HomeVisitHelper.formatDayDate(report.visitDate, isEn = false),
                "PETUGAS" to report.officerName.ifBlank { "-" }
            )

            fields.forEach { (label, rawVal) ->
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textSize = 10.5f
                paint.color = Color.rgb(15, 23, 42)
                canvas.drawText(label, labelX, y, paint)
                canvas.drawText(":", colonX, y, paint)

                paint.typeface = Typeface.DEFAULT
                paint.textSize = 10.5f
                val wrapped = wrapText(rawVal, paint, valueMaxWidth)
                wrapped.forEachIndexed { idx, line ->
                    canvas.drawText(line, valueX, y + (idx * 15f), paint)
                }
                y += maxOf(21f, (wrapped.size * 15f) + 6f)
            }

            y += 8f

            // LAPORAN KUNJUNGAN:
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 10.5f
            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText("LAPORAN KUNJUNGAN :", labelX, y, paint)
            y += 18f

            paint.typeface = Typeface.DEFAULT
            paint.textSize = 10.5f
            paint.color = Color.rgb(15, 23, 42)
            val reportLines = wrapParagraphs(
                report.reportText.ifBlank { "-" },
                paint,
                contentWidth
            )
            val lineHeight = 15.5f

            reportLines.forEach { line ->
                if (y + lineHeight > bottomLimit) {
                    document.finishPage(page)
                    pageNumber += 1
                    page = document.startPage(
                        PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                    )
                    canvas = page.canvas
                    y = 54f
                    paint.typeface = Typeface.DEFAULT
                    paint.textSize = 10.5f
                    paint.color = Color.rgb(15, 23, 42)
                }
                canvas.drawText(line, marginX, y, paint)
                y += lineHeight
            }
            y += 20f

            // DOKUMENTASI KUNJUNGAN :
            val validBitmaps = loadedBitmaps.filter { !it.isRecycled && it.width > 0 && it.height > 0 }
            val gap = 12f
            val headerSpace = 22f

            data class PhotoDrawItem(val bitmap: Bitmap, val width: Float, val height: Float)
            data class PhotoRowLayout(val items: List<PhotoDrawItem>, val rowHeight: Float)

            val photoRows: List<PhotoRowLayout> = validBitmaps.chunked(2).map { rowBmps ->
                if (rowBmps.size == 1) {
                    val bmp = rowBmps[0]
                    val ratio = (bmp.width.toFloat() / bmp.height.toFloat()).coerceIn(0.4f, 3.0f)
                    val maxH = if (ratio < 1f) 265f else 225f
                    var drawW = contentWidth
                    var drawH = drawW / ratio
                    if (drawH > maxH) {
                        drawH = maxH
                        drawW = drawH * ratio
                    }
                    PhotoRowLayout(
                        items = listOf(PhotoDrawItem(bmp, drawW, drawH)),
                        rowHeight = drawH
                    )
                } else {
                    val b0 = rowBmps[0]
                    val b1 = rowBmps[1]
                    val r0 = (b0.width.toFloat() / b0.height.toFloat()).coerceIn(0.4f, 3.0f)
                    val r1 = (b1.width.toFloat() / b1.height.toFloat()).coerceIn(0.4f, 3.0f)
                    val bothPortrait = r0 < 0.95f && r1 < 0.95f
                    val bothLandscape = r0 >= 0.95f && r1 >= 0.95f
                    val maxRowH = when {
                        bothPortrait -> 270f
                        bothLandscape -> 225f
                        else -> 255f
                    }
                    val minRowH = 120f
                    val idealRowH = (contentWidth - gap) / (r0 + r1)
                    val rowH = idealRowH.coerceIn(minRowH, maxRowH)
                    var w0 = rowH * r0
                    var w1 = rowH * r1
                    val totalW = w0 + w1 + gap
                    if (totalW > contentWidth) {
                        val scale = (contentWidth - gap) / (w0 + w1)
                        w0 *= scale
                        w1 *= scale
                        val adjustedH = (rowH * scale).coerceAtLeast(1f)
                        PhotoRowLayout(
                            items = listOf(PhotoDrawItem(b0, w0, adjustedH), PhotoDrawItem(b1, w1, adjustedH)),
                            rowHeight = adjustedH
                        )
                    } else {
                        PhotoRowLayout(
                            items = listOf(PhotoDrawItem(b0, w0, rowH), PhotoDrawItem(b1, w1, rowH)),
                            rowHeight = rowH
                        )
                    }
                }
            }

            val firstBlockHeight = headerSpace + (photoRows.firstOrNull()?.rowHeight ?: 24f)
            if (y + firstBlockHeight > bottomLimit) {
                document.finishPage(page)
                pageNumber += 1
                page = document.startPage(
                    PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                )
                canvas = page.canvas
                y = 54f
            }

            paint.style = Paint.Style.FILL
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 10.5f
            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText("DOKUMENTASI KUNJUNGAN :", labelX, y, paint)
            y += 14f

            if (photoRows.isEmpty()) {
                paint.style = Paint.Style.FILL
                paint.typeface = Typeface.DEFAULT
                paint.textSize = 9.5f
                paint.color = Color.rgb(100, 116, 139)
                canvas.drawText("Foto dokumentasi sedang dimuat atau belum tersedia.", marginX, y + 14f, paint)
            } else {
                paint.isFilterBitmap = true
                photoRows.forEachIndexed { rowIdx, row ->
                    if (rowIdx > 0 && y + row.rowHeight > bottomLimit) {
                        document.finishPage(page)
                        pageNumber += 1
                        page = document.startPage(
                            PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                        )
                        canvas = page.canvas
                        y = 54f
                        paint.isFilterBitmap = true
                    }
                    val totalRowWidth = row.items.sumOf { it.width.toDouble() }.toFloat() +
                        (row.items.size - 1).coerceAtLeast(0) * gap
                    var cursorX = marginX + ((contentWidth - totalRowWidth) / 2f).coerceAtLeast(0f)

                    row.items.forEach { item ->
                        val destRect = RectF(cursorX, y, cursorX + item.width, y + item.height)
                        val srcRect = Rect(0, 0, item.bitmap.width, item.bitmap.height)

                        // Clip bitmap cleanly into rounded rectangle preserving 100% aspect ratio
                        canvas.save()
                        val clipPath = android.graphics.Path().apply {
                            addRoundRect(destRect, 6f, 6f, android.graphics.Path.Direction.CW)
                        }
                        canvas.clipPath(clipPath)
                        paint.style = Paint.Style.FILL
                        paint.color = Color.rgb(248, 250, 252)
                        canvas.drawRect(destRect, paint)
                        canvas.drawBitmap(item.bitmap, srcRect, destRect, paint)
                        canvas.restore()

                        // Subtle border around actual photo bounds
                        paint.style = Paint.Style.STROKE
                        paint.strokeWidth = 0.8f
                        paint.color = Color.rgb(203, 213, 225)
                        canvas.drawRoundRect(destRect, 6f, 6f, paint)

                        cursorX += item.width + gap
                    }
                    y += row.rowHeight + gap
                }
            }

            document.finishPage(page)

            loadedBitmaps.forEach { if (!it.isRecycled) it.recycle() }

            val outDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val safeName = report.studentName
                .lowercase(Locale.ROOT)
                .replace(Regex("[^a-z0-9]+"), "_")
                .trim('_')
                .take(28)
                .ifBlank { "siswa" }
            val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date(report.visitDate))
            val outFile = File(outDir, "home_visit_${safeName}_$stamp.pdf")
            FileOutputStream(outFile).use { fos ->
                document.writeTo(fos)
            }
            document.close()
            outFile
        } catch (_: Exception) {
            null
        }
    }

    private fun loadAttachmentBitmap(att: JournalImageAttachment): Bitmap? {
        if (att.localPath.isNotBlank()) {
            val localFile = File(att.localPath)
            if (localFile.exists() && localFile.length() > 0L) {
                runCatching {
                    val bmp = BitmapFactory.decodeFile(localFile.absolutePath)
                    if (bmp != null) return bmp
                }
            }
        }
        val candidates = listOf(att.url, att.fallbackUrl).filter { it.startsWith("http") }
        for (urlStr in candidates) {
            val bmp = runCatching {
                val conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    connectTimeout = 8000
                    readTimeout = 15000
                    instanceFollowRedirects = true
                }
                conn.inputStream.use { input ->
                    BitmapFactory.decodeStream(input)
                }
            }.getOrNull()
            if (bmp != null) return bmp
        }
        return null
    }

    private fun computeCenterCropRect(srcW: Int, srcH: Int, dstW: Float, dstH: Float): Rect {
        val srcRatio = srcW.toFloat() / srcH.toFloat()
        val dstRatio = dstW / dstH
        return if (srcRatio > dstRatio) {
            val newW = (srcH * dstRatio).toInt()
            val offsetX = (srcW - newW) / 2
            Rect(offsetX, 0, offsetX + newW, srcH)
        } else {
            val newH = (srcW / dstRatio).toInt()
            val offsetY = (srcH - newH) / 2
            Rect(0, offsetY, srcW, offsetY + newH)
        }
    }

    private fun wrapParagraphs(text: String, paint: Paint, maxWidth: Float): List<String> {
        val result = mutableListOf<String>()
        text.split('\n').forEach { paragraph ->
            if (paragraph.isBlank()) {
                result.add("")
            } else {
                result.addAll(wrapText(paragraph, paint, maxWidth))
            }
        }
        return if (result.isEmpty()) listOf("-") else result
    }

    private fun wrapText(text: String, paint: Paint, maxWidth: Float): List<String> {
        val words = text.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
        if (words.isEmpty()) return listOf("")
        val lines = mutableListOf<String>()
        var current = StringBuilder()
        words.forEach { word ->
            val candidate = if (current.isEmpty()) word else "$current $word"
            if (paint.measureText(candidate) <= maxWidth) {
                current = StringBuilder(candidate)
            } else {
                if (current.isNotEmpty()) lines.add(current.toString())
                current = StringBuilder(word)
            }
        }
        if (current.isNotEmpty()) lines.add(current.toString())
        return lines
    }
}
