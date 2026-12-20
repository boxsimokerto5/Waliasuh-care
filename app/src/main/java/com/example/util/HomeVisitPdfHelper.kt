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
            y += 12f

            // Subtle divider under title
            paint.strokeWidth = 1.2f
            paint.color = Color.rgb(15, 118, 110)
            canvas.drawLine(marginX, y, pageWidth - marginX, y, paint)
            y += 26f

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

            if (report.sessionTitle.isNotBlank()) {
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textSize = 10f
                paint.color = Color.rgb(71, 85, 105)
                canvas.drawText("SESI", labelX, y, paint)
                canvas.drawText(":", colonX, y, paint)
                paint.typeface = Typeface.DEFAULT
                canvas.drawText(report.sessionTitle, valueX, y, paint)
                y += 22f
            } else {
                y += 8f
            }

            // LAPORAN KUNJUNGAN:
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 10.5f
            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText("LAPORAN KUNJUNGAN :", labelX, y, paint)
            y += 14f

            paint.typeface = Typeface.DEFAULT
            paint.textSize = 10.5f
            val reportLines = wrapParagraphs(
                report.reportText.ifBlank { "-" },
                paint,
                contentWidth - 20f
            )
            val lineHeight = 15.5f

            val remainingForText = (bottomLimit - y - 24f).coerceAtLeast(60f)
            val maxLinesFirstPass = (remainingForText / lineHeight).toInt().coerceAtLeast(1)

            if (reportLines.size <= maxLinesFirstPass) {
                val boxHeight = (reportLines.size * lineHeight) + 20f
                val boxRect = RectF(marginX, y, pageWidth - marginX, y + boxHeight)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 0.8f
                paint.color = Color.rgb(203, 213, 225)
                canvas.drawRoundRect(boxRect, 6f, 6f, paint)
                paint.style = Paint.Style.FILL
                paint.color = Color.rgb(15, 23, 42)
                reportLines.forEachIndexed { idx, line ->
                    canvas.drawText(line, marginX + 10f, y + 18f + (idx * lineHeight), paint)
                }
                y += boxHeight + 22f
            } else {
                reportLines.forEach { line ->
                    if (y + lineHeight > bottomLimit) {
                        drawFooter(canvas, paint, pageWidth, pageHeight, marginX, pageNumber)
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
                    canvas.drawText(line, marginX, y + 10f, paint)
                    y += lineHeight
                }
                y += 18f
            }

            // DOKUMENTASI KUNJUNGAN :
            val cols = 2
            val rowsNeeded = if (loadedBitmaps.isEmpty()) 1 else (loadedBitmaps.size + 1) / 2
            val gap = 12f
            val cellWidth = (contentWidth - gap) / cols
            val cellHeight = if (rowsNeeded == 1) 185f else 160f
            val totalPhotosHeight = 28f + (rowsNeeded * cellHeight) + ((rowsNeeded - 1) * gap)

            if (y + totalPhotosHeight > bottomLimit && pageNumber == 1) {
                drawFooter(canvas, paint, pageWidth, pageHeight, marginX, pageNumber)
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
            y += 12f

            if (loadedBitmaps.isEmpty()) {
                paint.style = Paint.Style.FILL
                paint.typeface = Typeface.DEFAULT
                paint.textSize = 9.5f
                paint.color = Color.rgb(100, 116, 139)
                canvas.drawText("Foto dokumentasi sedang dimuat atau belum tersedia secara lokal.", marginX, y + 16f, paint)
            } else {
                loadedBitmaps.forEachIndexed { idx, bmp ->
                    val col = idx % cols
                    val row = idx / cols
                    val left = marginX + col * (cellWidth + gap)
                    val top = y + row * (cellHeight + gap)
                    val destRect = RectF(left, top, left + cellWidth, top + cellHeight)

                    // Subtle frame background
                    paint.style = Paint.Style.FILL
                    paint.color = Color.rgb(248, 250, 252)
                    canvas.drawRoundRect(destRect, 6f, 6f, paint)

                    // Center-crop bitmap into frame
                    val srcRect = computeCenterCropRect(bmp.width, bmp.height, cellWidth, cellHeight)
                    canvas.drawBitmap(bmp, srcRect, destRect, paint)

                    // Border
                    paint.style = Paint.Style.STROKE
                    paint.strokeWidth = 0.8f
                    paint.color = Color.rgb(203, 213, 225)
                    canvas.drawRoundRect(destRect, 6f, 6f, paint)

                    // Small photo index tag
                    paint.style = Paint.Style.FILL
                    paint.color = Color.argb(170, 15, 23, 42)
                    val tagRect = RectF(left + 6f, top + 6f, left + 48f, top + 22f)
                    canvas.drawRoundRect(tagRect, 4f, 4f, paint)
                    paint.color = Color.WHITE
                    paint.textSize = 8.5f
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    canvas.drawText("Foto ${idx + 1}", left + 12f, top + 17f, paint)
                }
            }

            drawFooter(canvas, paint, pageWidth, pageHeight, marginX, pageNumber)
            document.finishPage(page)

            loadedBitmaps.forEach { it.recycle() }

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

    private fun drawFooter(
        canvas: android.graphics.Canvas,
        paint: Paint,
        pageWidth: Int,
        pageHeight: Int,
        marginX: Float,
        pageNumber: Int
    ) {
        val stamp = SimpleDateFormat("d MMM yyyy HH:mm", Locale("id", "ID")).format(Date())
        paint.style = Paint.Style.FILL
        paint.typeface = Typeface.DEFAULT
        paint.textSize = 8f
        paint.color = Color.rgb(100, 116, 139)
        paint.textAlign = Paint.Align.LEFT
        canvas.drawText("Dicetak pada $stamp", marginX, pageHeight - 26f, paint)
        paint.textAlign = Paint.Align.RIGHT
        canvas.drawText("Halaman $pageNumber", pageWidth - marginX, pageHeight - 26f, paint)
        paint.textAlign = Paint.Align.LEFT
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
