package com.example.util

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.TextPaint
import android.text.TextUtils
import com.example.data.model.ChatMediaLocalSave
import com.example.data.model.ChildStudent
import com.example.data.model.ChristianWorshipHelper
import com.example.data.model.ChristianWorshipRecord
import com.example.data.model.FastingRecord
import com.example.data.model.HaidRecord
import com.example.data.model.HinduWorshipHelper
import com.example.data.model.HinduWorshipRecord
import com.example.data.model.MedicalRecord
import com.example.data.model.MengajiHelper
import com.example.data.model.MengajiRecord
import com.example.data.model.ParentExpectation
import com.example.data.model.ParentExpectationHelper
import com.example.data.model.ParentMessage
import com.example.data.model.ParentMessageHelper
import com.example.data.model.SchoolProfile
import com.example.data.model.SholatHelper
import com.example.data.model.SholatRecord
import com.example.data.model.TabunganHelper
import com.example.data.model.TabunganTransaction
import com.example.data.model.VisitConfirmation
import com.example.data.model.VisitHelper
import com.example.data.model.VisitRecord
import com.example.data.model.VisitSession
import com.example.data.model.VisitSessionSwap
import com.example.data.model.WaliGalleryHelper
import com.example.data.model.WaliGalleryLocalSave
import com.example.data.model.WaliGalleryPost
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.AppLanguageManager
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date

object ParentPortalPdfHelper {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842

    /**
     * PDF Rekap Riwayat Puasa Khusus Per Anak (untuk Portal Orang Tua).
     */
    fun generateStudentFastingReportPdf(
        context: Context,
        student: ChildStudent,
        records: List<FastingRecord>,
        periodLabel: String,
        waliName: String = "Wali Asuh",
        schoolProfile: SchoolProfile = SchoolProfile()
    ): File? {
        val document = PdfDocument()
        var currentPage: PdfDocument.Page? = null
        return try {
            renderStudentFastingReportPages(
                context = context,
                student = student,
                records = records,
                periodLabel = periodLabel,
                waliName = waliName,
                schoolProfile = schoolProfile,
                startNewCanvas = { num ->
                    val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, num).create()
                    currentPage = document.startPage(pageInfo)
                    currentPage!!.canvas
                },
                finishCanvas = {
                    currentPage?.let {
                        document.finishPage(it)
                        currentPage = null
                    }
                }
            )

            val outputDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val cleanStudent = student.name.replace(Regex("[^a-zA-Z0-9]"), "_").take(25)
            val cleanPeriod = periodLabel.replace(Regex("[^a-zA-Z0-9]"), "_").take(20)
            val file = File(outputDir, "Rekap_Puasa_${cleanStudent}_$cleanPeriod.pdf")
            FileOutputStream(file).use { out ->
                document.writeTo(out)
                out.flush()
            }
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            runCatching { currentPage?.let { document.finishPage(it) } }
            runCatching { document.close() }
        }
    }

    internal fun renderStudentFastingReportPages(
        context: Context,
        student: ChildStudent,
        records: List<FastingRecord>,
        periodLabel: String,
        waliName: String = "Wali Asuh",
        schoolProfile: SchoolProfile = SchoolProfile(),
        startNewCanvas: (pageNumber: Int) -> Canvas,
        finishCanvas: () -> Unit = {}
    ) {
        val lang = AppLanguageManager.getLanguage(context)
        val isEn = lang == AppLanguage.ENGLISH
        val pageWidth = PAGE_WIDTH
        val pageHeight = PAGE_HEIGHT
        val marginX = 35f
        val contentRight = pageWidth - marginX

        var pageNumber = 1
        var canvas = startNewCanvas(pageNumber)
        val paint = Paint().apply { isAntiAlias = true }

        var currentY = 35f
        currentY = PdfReportGenerator.drawHeader(
            context = context,
            canvas = canvas,
            paint = paint,
            width = pageWidth,
            startY = currentY,
            schoolProfile = schoolProfile,
            unitTitle = PdfReportGenerator.UNIT_BIMBINGAN_SPIRITUAL
        )

        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 12f
        paint.color = Color.rgb(15, 23, 42)
        canvas.drawText(
            if (isEn) "STUDENT FASTING DEVELOPMENT REPORT" else "LAPORAN RIWAYAT PUASA ANAK ASUH",
            pageWidth / 2f,
            currentY,
            paint
        )
        currentY += 13f
        paint.textSize = 9.5f
        paint.color = Color.rgb(15, 118, 110)
        canvas.drawText(
            (if (isEn) "PERIOD: " else "PERIODE: ") + periodLabel.uppercase(lang.locale),
            pageWidth / 2f,
            currentY,
            paint
        )
        paint.textAlign = Paint.Align.LEFT
        currentY += 14f

        currentY = PdfReportGenerator.drawStudentBio(canvas, paint, pageWidth, currentY, student, isEn)

        val sorted = records.sortedWith(compareByDescending<FastingRecord> { it.sessionDate }.thenByDescending { it.createdAt })
        val sahurCount = sorted.count { it.isSahurChecked }
        val bukaCount = sorted.count { it.isBukaChecked }
        val fullCount = sorted.count { it.isSahurChecked && it.isBukaChecked }
        val ratePct = if (sorted.isNotEmpty()) ((fullCount * 100f) / sorted.size).toInt() else 0

        val kpiRect = RectF(marginX, currentY, contentRight, currentY + 42f)
        paint.style = Paint.Style.FILL
        paint.color = Color.rgb(240, 253, 250)
        canvas.drawRoundRect(kpiRect, 6f, 6f, paint)
        paint.style = Paint.Style.STROKE
        paint.color = Color.rgb(153, 246, 228)
        paint.strokeWidth = 1f
        canvas.drawRoundRect(kpiRect, 6f, 6f, paint)
        paint.style = Paint.Style.FILL

        val kpis = listOf(
            (if (isEn) "Total Sessions" else "Total Sesi") to "${sorted.size}",
            (if (isEn) "Sahur Checked" else "Sahur") to "$sahurCount",
            (if (isEn) "Iftar Checked" else "Buka Puasa") to "$bukaCount",
            (if (isEn) "Full Complete" else "Tuntas Penuh") to "$fullCount ($ratePct%)"
        )
        val colW = (contentRight - marginX) / kpis.size
        kpis.forEachIndexed { idx, (lbl, v) ->
            val cx = marginX + idx * colW + colW / 2f
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 7.5f
            paint.color = Color.rgb(17, 94, 89)
            canvas.drawText(lbl, cx, currentY + 15f, paint)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 10.5f
            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText(v, cx, currentY + 32f, paint)
        }
        paint.textAlign = Paint.Align.LEFT
        currentY += 54f

        val dateFmt = SimpleDateFormat("d MMM yyyy", lang.locale)
        val tWidths = floatArrayOf(26f, 82f, 165f, 68f, 68f, (contentRight - marginX) - 409f)
        val tHeaders = listOf(
            "No",
            if (isEn) "Date" else "Tanggal",
            if (isEn) "Fasting Session" else "Sesi / Jenis Puasa",
            "Sahur",
            if (isEn) "Iftar" else "Buka",
            if (isEn) "Notes" else "Pembina / Catatan"
        )

        fun drawTableHeader(yPos: Float): Float {
            val h = 21f
            paint.style = Paint.Style.FILL
            paint.color = Color.rgb(15, 118, 110)
            canvas.drawRect(marginX, yPos, contentRight, yPos + h, paint)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 8f
            paint.color = Color.WHITE
            var cx = marginX
            tHeaders.forEachIndexed { idx, title ->
                if (idx == 3 || idx == 4) {
                    paint.textAlign = Paint.Align.CENTER
                    canvas.drawText(title, cx + tWidths[idx] / 2f, yPos + 14f, paint)
                } else {
                    paint.textAlign = Paint.Align.LEFT
                    canvas.drawText(title, cx + 5f, yPos + 14f, paint)
                }
                cx += tWidths[idx]
            }
            paint.textAlign = Paint.Align.LEFT
            return yPos + h
        }

        if (sorted.isEmpty()) {
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            paint.textSize = 9.5f
            paint.color = Color.rgb(100, 116, 139)
            canvas.drawText(
                if (isEn) "No fasting attendance records for this period." else "Belum ada catatan riwayat puasa pada periode ini.",
                marginX + 6f,
                currentY + 12f,
                paint
            )
            currentY += 30f
        } else {
            currentY = drawTableHeader(currentY)
            val rowH = 20f
            sorted.forEachIndexed { idx, rec ->
                if (currentY + rowH > pageHeight - 130f) {
                    finishCanvas()
                    pageNumber++
                    canvas = startNewCanvas(pageNumber)
                    currentY = 38f
                    currentY = drawTableHeader(currentY)
                }

                paint.style = Paint.Style.FILL
                paint.color = if (idx % 2 == 0) Color.WHITE else Color.rgb(248, 250, 252)
                canvas.drawRect(marginX, currentY, contentRight, currentY + rowH, paint)

                var cx = marginX
                paint.textSize = 8f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.color = Color.rgb(15, 23, 42)
                canvas.drawText("${idx + 1}.", cx + 5f, currentY + 13.5f, paint)
                cx += tWidths[0]

                val dStr = if (rec.sessionDate > 0L) dateFmt.format(Date(rec.sessionDate)) else "-"
                canvas.drawText(dStr, cx + 5f, currentY + 13.5f, paint)
                cx += tWidths[1]

                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                val titleClip = TextUtils.ellipsize(
                    rec.sessionTitle.ifBlank { if (isEn) "Fasting" else "Puasa" },
                    TextPaint(paint),
                    tWidths[2] - 8f,
                    TextUtils.TruncateAt.END
                ).toString()
                canvas.drawText(titleClip, cx + 5f, currentY + 13.5f, paint)
                cx += tWidths[2]

                paint.textAlign = Paint.Align.CENTER
                paint.color = if (rec.isSahurChecked) Color.rgb(21, 128, 61) else Color.rgb(148, 163, 184)
                canvas.drawText(
                    if (rec.isSahurChecked) (if (isEn) "Yes" else "Ya") else "-",
                    cx + tWidths[3] / 2f,
                    currentY + 13.5f,
                    paint
                )
                cx += tWidths[3]

                paint.color = if (rec.isBukaChecked) Color.rgb(21, 128, 61) else Color.rgb(148, 163, 184)
                canvas.drawText(
                    if (rec.isBukaChecked) (if (isEn) "Yes" else "Ya") else "-",
                    cx + tWidths[4] / 2f,
                    currentY + 13.5f,
                    paint
                )
                cx += tWidths[4]

                paint.textAlign = Paint.Align.LEFT
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.color = Color.rgb(71, 85, 105)
                val noteSummary = listOfNotNull(
                    rec.waliName.takeIf { it.isNotBlank() },
                    rec.notes.takeIf { it.isNotBlank() }
                ).joinToString(" • ").ifBlank { "-" }
                val noteClip = TextUtils.ellipsize(
                    noteSummary,
                    TextPaint(paint),
                    tWidths[5] - 8f,
                    TextUtils.TruncateAt.END
                ).toString()
                canvas.drawText(noteClip, cx + 5f, currentY + 13.5f, paint)

                paint.style = Paint.Style.STROKE
                paint.color = Color.rgb(226, 232, 240)
                paint.strokeWidth = 0.5f
                canvas.drawRect(marginX, currentY, contentRight, currentY + rowH, paint)
                paint.style = Paint.Style.FILL
                currentY += rowH
            }
            currentY += 14f
        }

        if (currentY > pageHeight - 135f) {
            finishCanvas()
            pageNumber++
            canvas = startNewCanvas(pageNumber)
            currentY = 38f
        }
        PdfReportGenerator.drawFooterSignatures(context, canvas, paint, pageWidth, pageHeight, currentY, waliName, schoolProfile)
        finishCanvas()
    }

    /**
     * PDF Rekap Siklus Haid Khusus Per Siswi (untuk Portal Orang Tua).
     */
    fun generateStudentHaidReportPdf(
        context: Context,
        student: ChildStudent,
        records: List<HaidRecord>,
        periodLabel: String,
        waliName: String = "Wali Asuh",
        schoolProfile: SchoolProfile = SchoolProfile()
    ): File? {
        val document = PdfDocument()
        var currentPage: PdfDocument.Page? = null
        return try {
            renderStudentHaidReportPages(
                context = context,
                student = student,
                records = records,
                periodLabel = periodLabel,
                waliName = waliName,
                schoolProfile = schoolProfile,
                startNewCanvas = { num ->
                    val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, num).create()
                    currentPage = document.startPage(pageInfo)
                    currentPage!!.canvas
                },
                finishCanvas = {
                    currentPage?.let {
                        document.finishPage(it)
                        currentPage = null
                    }
                }
            )

            val outputDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val cleanStudent = student.name.replace(Regex("[^a-zA-Z0-9]"), "_").take(25)
            val cleanPeriod = periodLabel.replace(Regex("[^a-zA-Z0-9]"), "_").take(20)
            val file = File(outputDir, "Rekap_Haid_${cleanStudent}_$cleanPeriod.pdf")
            FileOutputStream(file).use { out ->
                document.writeTo(out)
                out.flush()
            }
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            runCatching { currentPage?.let { document.finishPage(it) } }
            runCatching { document.close() }
        }
    }

    internal fun renderStudentHaidReportPages(
        context: Context,
        student: ChildStudent,
        records: List<HaidRecord>,
        periodLabel: String,
        waliName: String = "Wali Asuh",
        schoolProfile: SchoolProfile = SchoolProfile(),
        startNewCanvas: (pageNumber: Int) -> Canvas,
        finishCanvas: () -> Unit = {}
    ) {
        val lang = AppLanguageManager.getLanguage(context)
        val isEn = lang == AppLanguage.ENGLISH
        val pageWidth = PAGE_WIDTH
        val pageHeight = PAGE_HEIGHT
        val marginX = 35f
        val contentRight = pageWidth - marginX

        var pageNumber = 1
        var canvas = startNewCanvas(pageNumber)
        val paint = Paint().apply { isAntiAlias = true }

        var currentY = 35f
        currentY = PdfReportGenerator.drawHeader(
            context = context,
            canvas = canvas,
            paint = paint,
            width = pageWidth,
            startY = currentY,
            schoolProfile = schoolProfile,
            unitTitle = PdfReportGenerator.UNIT_LAYANAN_KESEHATAN
        )

        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 12f
        paint.color = Color.rgb(15, 23, 42)
        canvas.drawText(
            if (isEn) "STUDENT MENSTRUAL CYCLE & CARE REPORT" else "LAPORAN PEMANTAUAN SIKLUS HAID SISWI",
            pageWidth / 2f,
            currentY,
            paint
        )
        currentY += 13f
        paint.textSize = 9.5f
        paint.color = Color.rgb(190, 24, 93)
        canvas.drawText(
            (if (isEn) "PERIOD: " else "PERIODE: ") + periodLabel.uppercase(lang.locale),
            pageWidth / 2f,
            currentY,
            paint
        )
        paint.textAlign = Paint.Align.LEFT
        currentY += 14f

        currentY = PdfReportGenerator.drawStudentBio(canvas, paint, pageWidth, currentY, student, isEn)

        val sorted = records.sortedByDescending { it.startDate }
        val latest = sorted.firstOrNull()
        val avgDuration = if (sorted.isNotEmpty()) {
            (sorted.sumOf { it.durationDays }.toFloat() / sorted.size).toInt()
        } else 0
        val istihadhahCount = sorted.count { it.isIstihadhahWarning || it.isAutoCompletedByLimit }
        val statusStr = when {
            latest == null -> if (isEn) "No Logs" else "Belum Ada Catatan"
            latest.isActive -> if (isEn) "Active (Day ${latest.durationDays})" else "Haid Hari ke-${latest.durationDays}"
            else -> if (isEn) "Suci (Day ${latest.suciDayCount})" else "Masa Suci Hari ke-${latest.suciDayCount}"
        }

        val kpiRect = RectF(marginX, currentY, contentRight, currentY + 42f)
        paint.style = Paint.Style.FILL
        paint.color = Color.rgb(253, 242, 248)
        canvas.drawRoundRect(kpiRect, 6f, 6f, paint)
        paint.style = Paint.Style.STROKE
        paint.color = Color.rgb(249, 168, 212)
        paint.strokeWidth = 1f
        canvas.drawRoundRect(kpiRect, 6f, 6f, paint)
        paint.style = Paint.Style.FILL

        val kpis = listOf(
            (if (isEn) "Current Status" else "Status Terkini") to statusStr,
            (if (isEn) "Recorded Cycles" else "Total Siklus") to "${sorted.size}",
            (if (isEn) "Avg Duration" else "Rata-rata Durasi") to if (avgDuration > 0) "$avgDuration Hr" else "-",
            (if (isEn) "15-Day Flag" else "Batas 15 Hari") to "$istihadhahCount"
        )
        val colW = (contentRight - marginX) / kpis.size
        kpis.forEachIndexed { idx, (lbl, v) ->
            val cx = marginX + idx * colW + colW / 2f
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 7.4f
            paint.color = Color.rgb(157, 23, 77)
            canvas.drawText(lbl, cx, currentY + 15f, paint)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 9.5f
            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText(
                TextUtils.ellipsize(v, TextPaint(paint), colW - 8f, TextUtils.TruncateAt.END).toString(),
                cx,
                currentY + 32f,
                paint
            )
        }
        paint.textAlign = Paint.Align.LEFT
        currentY += 54f

        val dateFmt = SimpleDateFormat("d MMM yyyy", lang.locale)
        val tWidths = floatArrayOf(26f, 84f, 84f, 52f, 92f, (contentRight - marginX) - 338f)
        val tHeaders = listOf(
            "No",
            if (isEn) "Start Date" else "Tgl Mulai",
            if (isEn) "Suci Date" else "Tgl Suci",
            if (isEn) "Days" else "Durasi",
            "Status",
            if (isEn) "Symptoms & Notes" else "Keluhan & Catatan"
        )

        fun drawTableHeader(yPos: Float): Float {
            val h = 21f
            paint.style = Paint.Style.FILL
            paint.color = Color.rgb(190, 24, 93)
            canvas.drawRect(marginX, yPos, contentRight, yPos + h, paint)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 8f
            paint.color = Color.WHITE
            var cx = marginX
            tHeaders.forEachIndexed { idx, title ->
                if (idx == 3) {
                    paint.textAlign = Paint.Align.CENTER
                    canvas.drawText(title, cx + tWidths[idx] / 2f, yPos + 14f, paint)
                } else {
                    paint.textAlign = Paint.Align.LEFT
                    canvas.drawText(title, cx + 5f, yPos + 14f, paint)
                }
                cx += tWidths[idx]
            }
            paint.textAlign = Paint.Align.LEFT
            return yPos + h
        }

        if (sorted.isEmpty()) {
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            paint.textSize = 9.5f
            paint.color = Color.rgb(100, 116, 139)
            canvas.drawText(
                if (isEn) "No haid cycle records found." else "Belum ada catatan siklus haid untuk siswi ini.",
                marginX + 6f,
                currentY + 12f,
                paint
            )
            currentY += 30f
        } else {
            currentY = drawTableHeader(currentY)
            val rowH = 22f
            sorted.forEachIndexed { idx, rec ->
                if (currentY + rowH > pageHeight - 130f) {
                    finishCanvas()
                    pageNumber++
                    canvas = startNewCanvas(pageNumber)
                    currentY = 38f
                    currentY = drawTableHeader(currentY)
                }

                paint.style = Paint.Style.FILL
                paint.color = if (idx % 2 == 0) Color.WHITE else Color.rgb(252, 249, 251)
                canvas.drawRect(marginX, currentY, contentRight, currentY + rowH, paint)

                var cx = marginX
                paint.textSize = 8f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.color = Color.rgb(15, 23, 42)
                canvas.drawText("${idx + 1}.", cx + 5f, currentY + 14f, paint)
                cx += tWidths[0]

                canvas.drawText(dateFmt.format(Date(rec.startDate)), cx + 5f, currentY + 14f, paint)
                cx += tWidths[1]

                val endStr = rec.effectiveEndDate?.let { dateFmt.format(Date(it)) } ?: "-"
                canvas.drawText(endStr, cx + 5f, currentY + 14f, paint)
                cx += tWidths[2]

                paint.textAlign = Paint.Align.CENTER
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                canvas.drawText("${rec.durationDays} ${if (isEn) "d" else "Hr"}", cx + tWidths[3] / 2f, currentY + 14f, paint)
                cx += tWidths[3]

                paint.textAlign = Paint.Align.LEFT
                val stText = when {
                    rec.isActive -> if (isEn) "Active Haid" else "Sedang Haid"
                    rec.isAutoCompletedByLimit -> if (isEn) "Auto Suci (15d)" else "Suci Otomatis (15h)"
                    else -> if (isEn) "Completed (Suci)" else "Selesai (Suci)"
                }
                paint.color = if (rec.isActive) Color.rgb(190, 24, 93) else Color.rgb(21, 128, 61)
                canvas.drawText(stText, cx + 5f, currentY + 14f, paint)
                cx += tWidths[4]

                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.color = Color.rgb(71, 85, 105)
                val symNotes = listOfNotNull(
                    rec.symptoms.takeIf { it.isNotBlank() && it != "-" },
                    rec.notes.takeIf { it.isNotBlank() }
                ).joinToString(" • ").ifBlank { "-" }
                val symClip = TextUtils.ellipsize(
                    symNotes,
                    TextPaint(paint),
                    tWidths[5] - 8f,
                    TextUtils.TruncateAt.END
                ).toString()
                canvas.drawText(symClip, cx + 5f, currentY + 14f, paint)

                paint.style = Paint.Style.STROKE
                paint.color = Color.rgb(226, 232, 240)
                paint.strokeWidth = 0.5f
                canvas.drawRect(marginX, currentY, contentRight, currentY + rowH, paint)
                paint.style = Paint.Style.FILL
                currentY += rowH
            }
            currentY += 14f
        }

        if (currentY > pageHeight - 135f) {
            finishCanvas()
            pageNumber++
            canvas = startNewCanvas(pageNumber)
            currentY = 38f
        }
        PdfReportGenerator.drawFooterSignatures(context, canvas, paint, pageWidth, pageHeight, currentY, waliName, schoolProfile)
        finishCanvas()
    }

    /**
     * PDF Catatan Harapan Karakter & Doa Orang Tua (untuk Portal Orang Tua).
     */
    fun generateStudentHarapanReportPdf(
        context: Context,
        student: ChildStudent,
        expectations: List<ParentExpectation>,
        waliName: String = "Wali Asuh",
        schoolProfile: SchoolProfile = SchoolProfile()
    ): File? {
        val document = PdfDocument()
        var currentPage: PdfDocument.Page? = null
        return try {
            renderStudentHarapanReportPages(
                context = context,
                student = student,
                expectations = expectations,
                waliName = waliName,
                schoolProfile = schoolProfile,
                startNewCanvas = { num ->
                    val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, num).create()
                    currentPage = document.startPage(pageInfo)
                    currentPage!!.canvas
                },
                finishCanvas = {
                    currentPage?.let {
                        document.finishPage(it)
                        currentPage = null
                    }
                }
            )

            val outputDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val cleanStudent = student.name.replace(Regex("[^a-zA-Z0-9]"), "_").take(25)
            val file = File(outputDir, "Harapan_Orang_Tua_$cleanStudent.pdf")
            FileOutputStream(file).use { out ->
                document.writeTo(out)
                out.flush()
            }
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            runCatching { currentPage?.let { document.finishPage(it) } }
            runCatching { document.close() }
        }
    }

    internal fun renderStudentHarapanReportPages(
        context: Context,
        student: ChildStudent,
        expectations: List<ParentExpectation>,
        waliName: String = "Wali Asuh",
        schoolProfile: SchoolProfile = SchoolProfile(),
        startNewCanvas: (pageNumber: Int) -> Canvas,
        finishCanvas: () -> Unit = {}
    ) {
        val lang = AppLanguageManager.getLanguage(context)
        val isEn = lang == AppLanguage.ENGLISH
        val pageWidth = PAGE_WIDTH
        val pageHeight = PAGE_HEIGHT
        val marginX = 35f
        val contentRight = pageWidth - marginX
        val boxW = contentRight - marginX

        var pageNumber = 1
        var canvas = startNewCanvas(pageNumber)
        val paint = Paint().apply { isAntiAlias = true }

        var currentY = 35f
        currentY = PdfReportGenerator.drawHeader(
            context = context,
            canvas = canvas,
            paint = paint,
            width = pageWidth,
            startY = currentY,
            schoolProfile = schoolProfile,
            unitTitle = PdfReportGenerator.UNIT_BIMBINGAN_SPIRITUAL
        )

        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 12f
        paint.color = Color.rgb(15, 23, 42)
        canvas.drawText(
            if (isEn) "PARENT CHARACTER EXPECTATIONS & PRAYERS" else "CATATAN HARAPAN KARAKTER & DOA ORANG TUA",
            pageWidth / 2f,
            currentY,
            paint
        )
        currentY += 16f
        paint.textAlign = Paint.Align.LEFT

        currentY = PdfReportGenerator.drawStudentBio(canvas, paint, pageWidth, currentY, student, isEn)

        val sorted = expectations.sortedByDescending { it.updatedAt }
        val dateFmt = SimpleDateFormat("d MMM yyyy HH:mm", lang.locale)

        if (sorted.isEmpty()) {
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            paint.textSize = 9.5f
            paint.color = Color.rgb(100, 116, 139)
            canvas.drawText(
                if (isEn) "No parent expectations recorded yet." else "Belum ada catatan harapan orang tua tersimpan.",
                marginX + 6f,
                currentY + 12f,
                paint
            )
            currentY += 32f
        } else {
            sorted.forEachIndexed { idx, item ->
                val focusLabels = ParentExpectationHelper.parseFocusList(item.characterFocusCsv)
                    .joinToString(", ") { ParentExpectationHelper.displayFocusLabel(it, isEn) }
                val lines = buildList {
                    if (focusLabels.isNotBlank()) {
                        add((if (isEn) "Focus: " else "Fokus: ") + focusLabels)
                    }
                    if (item.characterExpectation.isNotBlank()) {
                        add((if (isEn) "Expectation: " else "Harapan Karakter: ") + item.characterExpectation)
                    }
                    if (item.adviceFocusNotes.isNotBlank()) {
                        add((if (isEn) "Advice Focus: " else "Poin Nasehat: ") + item.adviceFocusNotes)
                    }
                    if (item.parentPrayerMessage.isNotBlank()) {
                        add((if (isEn) "Prayer / Message: " else "Doa & Pesan: ") + item.parentPrayerMessage)
                    }
                    if (item.waliFollowUpNote.isNotBlank()) {
                        add((if (isEn) "Wali Asuh Response: " else "Tindak Lanjut Wali Asuh: ") + item.waliFollowUpNote)
                    }
                }
                val cardHeight = 28f + lines.size * 15f + 8f
                if (currentY + cardHeight > pageHeight - 130f) {
                    finishCanvas()
                    pageNumber++
                    canvas = startNewCanvas(pageNumber)
                    currentY = 38f
                }

                val cardRect = RectF(marginX, currentY, contentRight, currentY + cardHeight)
                paint.style = Paint.Style.FILL
                paint.color = Color.rgb(248, 250, 252)
                canvas.drawRoundRect(cardRect, 6f, 6f, paint)
                paint.style = Paint.Style.STROKE
                paint.color = if (item.waliFollowUpNote.isNotBlank()) Color.rgb(16, 185, 129) else Color.rgb(203, 213, 225)
                paint.strokeWidth = 0.9f
                canvas.drawRoundRect(cardRect, 6f, 6f, paint)
                paint.style = Paint.Style.FILL

                var ly = currentY + 15f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textSize = 9f
                paint.color = Color.rgb(4, 120, 87)
                canvas.drawText(
                    "#${idx + 1} • ${dateFmt.format(Date(item.updatedAt))}",
                    marginX + 10f,
                    ly,
                    paint
                )
                ly += 14f

                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.textSize = 8.5f
                paint.color = Color.rgb(15, 23, 42)
                lines.forEach { line ->
                    val clipped = TextUtils.ellipsize(
                        line.replace("\n", " "),
                        TextPaint(paint),
                        boxW - 20f,
                        TextUtils.TruncateAt.END
                    ).toString()
                    canvas.drawText(clipped, marginX + 10f, ly, paint)
                    ly += 15f
                }
                currentY += cardHeight + 8f
            }
        }

        if (currentY > pageHeight - 135f) {
            finishCanvas()
            pageNumber++
            canvas = startNewCanvas(pageNumber)
            currentY = 38f
        }
        PdfReportGenerator.drawFooterSignatures(context, canvas, paint, pageWidth, pageHeight, currentY, waliName, schoolProfile)
        finishCanvas()
    }

    /**
     * Rapor Terpadu Lengkap Ananda (1 PDF Ringkas mencakup Profil Kesehatan Dasar,
     * Pembinaan Ibadah/Mengaji/Kristen, Puasa, Haid (khusus siswi), Riwayat Berobat,
     * Saldo Tabungan Titipan, dan Harapan Orang Tua).
     */
    fun generateParentComprehensiveReportPdf(
        context: Context,
        student: ChildStudent,
        schoolProfile: SchoolProfile,
        waliName: String,
        isChristianStudent: Boolean,
        isFemaleStudent: Boolean,
        sholatRecords: List<SholatRecord>,
        mengajiRecords: List<MengajiRecord>,
        christianRecords: List<ChristianWorshipRecord>,
        fastingRecords: List<FastingRecord>,
        haidRecords: List<HaidRecord>,
        medicalRecords: List<MedicalRecord>,
        tabunganTransactions: List<TabunganTransaction>,
        expectations: List<ParentExpectation>,
        isHinduStudent: Boolean = false,
        hinduRecords: List<HinduWorshipRecord> = emptyList()
    ): File? {
        val document = PdfDocument()
        var currentPage: PdfDocument.Page? = null
        return try {
            renderParentComprehensiveReportPages(
                context = context,
                student = student,
                schoolProfile = schoolProfile,
                waliName = waliName,
                isChristianStudent = isChristianStudent,
                isFemaleStudent = isFemaleStudent,
                sholatRecords = sholatRecords,
                mengajiRecords = mengajiRecords,
                christianRecords = christianRecords,
                fastingRecords = fastingRecords,
                haidRecords = haidRecords,
                medicalRecords = medicalRecords,
                tabunganTransactions = tabunganTransactions,
                expectations = expectations,
                isHinduStudent = isHinduStudent,
                hinduRecords = hinduRecords,
                startNewCanvas = { num ->
                    val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, num).create()
                    currentPage = document.startPage(pageInfo)
                    currentPage!!.canvas
                },
                finishCanvas = {
                    currentPage?.let {
                        document.finishPage(it)
                        currentPage = null
                    }
                }
            )

            val outputDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val cleanStudent = student.name.replace(Regex("[^a-zA-Z0-9]"), "_").take(25)
            val file = File(outputDir, "Rapor_Terpadu_${cleanStudent}.pdf")
            FileOutputStream(file).use { out ->
                document.writeTo(out)
                out.flush()
            }
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            runCatching { currentPage?.let { document.finishPage(it) } }
            runCatching { document.close() }
        }
    }

    internal fun renderParentComprehensiveReportPages(
        context: Context,
        student: ChildStudent,
        schoolProfile: SchoolProfile,
        waliName: String,
        isChristianStudent: Boolean,
        isFemaleStudent: Boolean,
        sholatRecords: List<SholatRecord>,
        mengajiRecords: List<MengajiRecord>,
        christianRecords: List<ChristianWorshipRecord>,
        fastingRecords: List<FastingRecord>,
        haidRecords: List<HaidRecord>,
        medicalRecords: List<MedicalRecord>,
        tabunganTransactions: List<TabunganTransaction>,
        expectations: List<ParentExpectation>,
        startNewCanvas: (pageNumber: Int) -> Canvas,
        finishCanvas: () -> Unit = {},
        isHinduStudent: Boolean = false,
        hinduRecords: List<HinduWorshipRecord> = emptyList()
    ) {
        val lang = AppLanguageManager.getLanguage(context)
        val isEn = lang == AppLanguage.ENGLISH
        val pageWidth = PAGE_WIDTH
        val pageHeight = PAGE_HEIGHT
        val marginX = 35f
        val contentRight = pageWidth - marginX
        val boxW = contentRight - marginX

        var pageNumber = 1
        var canvas = startNewCanvas(pageNumber)
        val paint = Paint().apply { isAntiAlias = true }

        val dateFmt = SimpleDateFormat("d MMM yyyy", lang.locale)
        val monthKey = SholatHelper.todayDateKey().substring(0, 7)

        var currentY = 35f
        currentY = PdfReportGenerator.drawHeader(
            context = context,
            canvas = canvas,
            paint = paint,
            width = pageWidth,
            startY = currentY,
            schoolProfile = schoolProfile,
            unitTitle = if (isEn) "STUDENT INTEGRATED DEVELOPMENT REPORT" else "RAPOR TERPADU PERKEMBANGAN ANANDA"
        )

        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 12f
        paint.color = Color.rgb(15, 23, 42)
        canvas.drawText(
            if (isEn) "PARENT PORTAL COMPREHENSIVE SUMMARY" else "RINGKASAN LENGKAP PORTAL ORANG TUA",
            pageWidth / 2f,
            currentY,
            paint
        )
        currentY += 12f
        paint.textSize = 9f
        paint.color = Color.rgb(4, 120, 87)
        canvas.drawText(
            (if (isEn) "PRINTED: " else "DICETAK: ") + dateFmt.format(Date()).uppercase(lang.locale),
            pageWidth / 2f,
            currentY,
            paint
        )
        paint.textAlign = Paint.Align.LEFT
        currentY += 14f

        currentY = PdfReportGenerator.drawStudentBio(canvas, paint, pageWidth, currentY, student, isEn)

        fun drawSectionBlock(
            title: String,
            accentColor: Int,
            bgColor: Int,
            borderColor: Int,
            lines: List<String>
        ) {
            val blockHeight = 24f + lines.size * 14f + 6f
            if (currentY + blockHeight > pageHeight - 125f) {
                finishCanvas()
                pageNumber++
                canvas = startNewCanvas(pageNumber)
                currentY = 38f
            }

            val rect = RectF(marginX, currentY, contentRight, currentY + blockHeight)
            paint.style = Paint.Style.FILL
            paint.color = bgColor
            canvas.drawRoundRect(rect, 6f, 6f, paint)
            paint.style = Paint.Style.STROKE
            paint.color = borderColor
            paint.strokeWidth = 0.9f
            canvas.drawRoundRect(rect, 6f, 6f, paint)
            paint.style = Paint.Style.FILL

            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 9.5f
            paint.color = accentColor
            canvas.drawText(title, marginX + 10f, currentY + 15f, paint)

            var ly = currentY + 30f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 8.4f
            paint.color = Color.rgb(30, 41, 59)
            lines.forEach { rawLine ->
                val clipped = TextUtils.ellipsize(
                    rawLine.replace("\n", " "),
                    TextPaint(paint),
                    boxW - 20f,
                    TextUtils.TruncateAt.END
                ).toString()
                canvas.drawText(clipped, marginX + 10f, ly, paint)
                ly += 14f
            }
            currentY += blockHeight + 8f
        }

        // 1. Profil Kesehatan Dasar & Pembina
        drawSectionBlock(
            title = if (isEn) "1. HEALTH PROFILE & CAREGIVER" else "1. PROFIL KESEHATAN DASAR & PEMBINA",
            accentColor = Color.rgb(67, 56, 202),
            bgColor = Color.rgb(238, 242, 255),
            borderColor = Color.rgb(199, 210, 254),
            lines = listOf(
                (if (isEn) "Blood Type: " else "Golongan Darah: ") + student.bloodType.ifBlank { "-" } +
                    "   |   " + (if (isEn) "Allergies: " else "Riwayat Alergi: ") + student.allergies.ifBlank { if (isEn) "None" else "Tidak ada" },
                (if (isEn) "Caregiver Team: " else "Tim Wali Asuh: ") + waliName.ifBlank { "Wali Asuh" }
            )
        )

        // 2. Pembinaan Ibadah (Sesuai Agama)
        if (isChristianStudent) {
            val pagi = christianRecords.count { ChristianWorshipHelper.normalizeType(it.activityType) == ChristianWorshipRecord.TYPE_DOA_PAGI }
            val malam = christianRecords.count { ChristianWorshipHelper.normalizeType(it.activityType) == ChristianWorshipRecord.TYPE_DOA_MALAM }
            val gereja = christianRecords.count { ChristianWorshipHelper.normalizeType(it.activityType) == ChristianWorshipRecord.TYPE_KE_GEREJA }
            val latestChristian = christianRecords.maxByOrNull { it.activityDate }
            drawSectionBlock(
                title = if (isEn) "2. CHRISTIAN WORSHIP & NURTURE" else "2. PEMBINAAN IBADAH AGAMA KRISTEN",
                accentColor = Color.rgb(30, 58, 138),
                bgColor = Color.rgb(239, 246, 255),
                borderColor = Color.rgb(191, 219, 254),
                lines = listOf(
                    if (isEn) "Total Records: ${christianRecords.size} (Morning $pagi • Evening $malam • Church $gereja)"
                    else "Total Catatan: ${christianRecords.size} (Doa Pagi $pagi • Doa Malam $malam • Gereja $gereja)",
                    if (latestChristian != null) {
                        (if (isEn) "Latest Activity: " else "Kegiatan Terakhir: ") +
                            "${dateFmt.format(Date(latestChristian.activityDate))} — ${latestChristian.title.ifBlank { latestChristian.activityType }}"
                    } else {
                        if (isEn) "Latest Activity: No worship logs recorded yet." else "Kegiatan Terakhir: Belum ada catatan ibadah."
                    }
                )
            )
        } else if (isHinduStudent) {
            val activeHindu = hinduRecords.filter { !it.isDeleted }
            val triSandhyaCount = activeHindu.count { HinduWorshipHelper.isTriSandhya(it.activityType) }
            val puraCount = activeHindu.count { HinduWorshipHelper.normalizeType(it.activityType) == HinduWorshipRecord.TYPE_SEMBAHYANG_PURA }
            val dharmaCount = activeHindu.count { HinduWorshipHelper.isExtraType(it.activityType) }
            val latestHindu = activeHindu.maxByOrNull { it.activityDate }
            drawSectionBlock(
                title = if (isEn) "2. HINDU DHARMA & DAILY WORSHIP" else "2. PEMBINAAN IBADAH & DHARMA AGAMA HINDU",
                accentColor = Color.rgb(180, 83, 9),
                bgColor = Color.rgb(255, 247, 237),
                borderColor = Color.rgb(254, 215, 170),
                lines = listOf(
                    if (isEn) "Total Records: ${activeHindu.size} (Tri Sandhya $triSandhyaCount • Temple $puraCount • Sloka/Seva $dharmaCount)"
                    else "Total Catatan: ${activeHindu.size} (Tri Sandhya $triSandhyaCount • Pura $puraCount • Sloka/Seva $dharmaCount)",
                    if (latestHindu != null) {
                        (if (isEn) "Latest Activity: " else "Kegiatan Terakhir: ") +
                            "${dateFmt.format(Date(latestHindu.activityDate))} — ${latestHindu.title.ifBlank { HinduWorshipHelper.activityShortLabel(latestHindu.activityType, isEn) }}"
                    } else {
                        if (isEn) "Latest Activity: No Hindu worship logs recorded yet." else "Kegiatan Terakhir: Belum ada catatan ibadah Hindu."
                    }
                )
            )
        } else {
            val sholatStats = SholatHelper.computeStudentAnalytics(listOf(student), sholatRecords, monthKey).first()
            val sortedMengaji = mengajiRecords.sortedByDescending { it.sessionDate }
            val latestMengaji = sortedMengaji.firstOrNull()
            val fluentMengaji = mengajiRecords.count { MengajiHelper.isFluent(it.fluencyStatus) }
            drawSectionBlock(
                title = if (isEn) "2. 5 DAILY PRAYERS & MENGAJI" else "2. PEMBINAAN SHOLAT 5 WAKTU & MENGAJI",
                accentColor = Color.rgb(15, 118, 110),
                bgColor = Color.rgb(240, 253, 250),
                borderColor = Color.rgb(153, 246, 228),
                lines = listOf(
                    if (isEn) "Prayer This Month ($monthKey): Jamaah ${sholatStats.jamaahRatePercent}% (${sholatStats.jamaahCount}x Jamaah, ${sholatStats.munfaridCount}x Munfarid, ${sholatStats.alfaCount}x Alfa)"
                    else "Sholat Bulan Ini ($monthKey): Jamaah ${sholatStats.jamaahRatePercent}% (${sholatStats.jamaahCount}x Jamaah, ${sholatStats.munfaridCount}x Munfarid, ${sholatStats.alfaCount}x Alfa)",
                    if (latestMengaji != null) {
                        (if (isEn) "Mengaji (${mengajiRecords.size}x, $fluentMengaji fluent): Last " else "Mengaji (${mengajiRecords.size}x, $fluentMengaji lancar): Terakhir ") +
                            "${MengajiHelper.formatCompactPosition(latestMengaji)} (${dateFmt.format(Date(latestMengaji.sessionDate))})"
                    } else {
                        if (isEn) "Mengaji: No mengaji sessions recorded yet." else "Mengaji: Belum ada catatan sesi mengaji."
                    }
                )
            )
        }

        // 3. Puasa & (Khusus Siswi) Haid
        val sahurCount = fastingRecords.count { it.isSahurChecked }
        val bukaCount = fastingRecords.count { it.isBukaChecked }
        val latestFast = fastingRecords.maxByOrNull { it.sessionDate }
        val fastingLine = if (fastingRecords.isNotEmpty()) {
            if (isEn) {
                "Fasting: ${fastingRecords.size} sessions (Sahur $sahurCount • Iftar $bukaCount) • Latest: ${latestFast?.sessionTitle.orEmpty()}"
            } else {
                "Puasa: ${fastingRecords.size} sesi (Sahur $sahurCount • Buka $bukaCount) • Terakhir: ${latestFast?.sessionTitle.orEmpty()}"
            }
        } else {
            if (isEn) "Fasting: No fasting records yet." else "Puasa: Belum ada catatan puasa."
        }
        val worshipHealthLines = buildList {
            add(fastingLine)
            if (isFemaleStudent) {
                val latestHaid = haidRecords.maxByOrNull { it.startDate }
                add(
                    when {
                        latestHaid == null -> if (isEn) "Haid Monitoring: No cycle logs recorded yet." else "Pemantauan Haid: Belum ada catatan siklus haid."
                        latestHaid.isActive -> if (isEn) "Haid Monitoring: Active cycle (Day ${latestHaid.durationDays}) • Total ${haidRecords.size} cycles"
                        else "Pemantauan Haid: Sedang Haid (Hari ke-${latestHaid.durationDays}) • Total ${haidRecords.size} siklus"
                        else -> if (isEn) "Haid Monitoring: Suci Period (Day ${latestHaid.suciDayCount}) • Total ${haidRecords.size} cycles"
                        else "Pemantauan Haid: Masa Suci (Hari ke-${latestHaid.suciDayCount}) • Total ${haidRecords.size} siklus"
                    }
                )
            }
        }
        drawSectionBlock(
            title = if (isFemaleStudent) {
                if (isEn) "3. FASTING & HAID CYCLE MONITORING" else "3. IBADAH PUASA & PEMANTAUAN SIKLUS HAID"
            } else {
                if (isEn) "3. FASTING DEVELOPMENT" else "3. PEMBINAAN IBADAH PUASA"
            },
            accentColor = if (isFemaleStudent) Color.rgb(190, 24, 93) else Color.rgb(15, 118, 110),
            bgColor = if (isFemaleStudent) Color.rgb(253, 242, 248) else Color.rgb(236, 253, 245),
            borderColor = if (isFemaleStudent) Color.rgb(249, 168, 212) else Color.rgb(167, 243, 208),
            lines = worshipHealthLines
        )

        // 4. Riwayat Kesehatan / Berobat
        val sortedMed = medicalRecords.sortedByDescending { it.planDate }
        val latestMed = sortedMed.firstOrNull()
        drawSectionBlock(
            title = if (isEn) "4. HEALTH & MEDICAL VISITS" else "4. KESEHATAN & RIWAYAT BEROBAT",
            accentColor = Color.rgb(2, 132, 199),
            bgColor = Color.rgb(240, 249, 255),
            borderColor = Color.rgb(186, 230, 253),
            lines = listOf(
                if (sortedMed.isEmpty()) {
                    if (isEn) "Total Visits: 0 (Alhamdulillah, no illness records)"
                    else "Total Kunjungan: 0 (Alhamdulillah, belum ada riwayat sakit)"
                } else {
                    if (isEn) "Total Medical Visits: ${sortedMed.size}x" else "Total Riwayat Berobat: ${sortedMed.size} kali"
                },
                if (latestMed != null) {
                    (if (isEn) "Latest Visit: " else "Kunjungan Terakhir: ") +
                        "${dateFmt.format(Date(latestMed.planDate))} • ${latestMed.complaint.ifBlank { "-" }} (${latestMed.faskes})"
                } else {
                    if (isEn) "Current Condition: Healthy & Monitored" else "Kondisi Saat Ini: Sehat & Terpantau"
                }
            )
        )

        // 5. Tabungan Titipan & Harapan Orang Tua
        val tabTotals = TabunganHelper.computeAggregateTotals(tabunganTransactions)
        val latestExpectation = expectations.maxByOrNull { it.updatedAt }
        drawSectionBlock(
            title = if (isEn) "5. ALLOWANCE SAVINGS & CHARACTER HOPES" else "5. TABUNGAN TITIPAN & HARAPAN KARAKTER",
            accentColor = Color.rgb(180, 83, 9),
            bgColor = Color.rgb(255, 251, 235),
            borderColor = Color.rgb(253, 230, 138),
            lines = listOf(
                if (isEn) "Savings Balance: ${TabunganHelper.formatRupiah(tabTotals.totalBalance)} (In ${TabunganHelper.formatRupiah(tabTotals.totalIn)} • Out ${TabunganHelper.formatRupiah(tabTotals.totalOut)})"
                else "Saldo Tabungan: ${TabunganHelper.formatRupiah(tabTotals.totalBalance)} (Masuk ${TabunganHelper.formatRupiah(tabTotals.totalIn)} • Keluar ${TabunganHelper.formatRupiah(tabTotals.totalOut)})",
                if (latestExpectation != null) {
                    val base = (if (isEn) "Latest Hope (${expectations.size} total): " else "Harapan Terakhir (${expectations.size} catatan): ") +
                        latestExpectation.characterExpectation
                    if (latestExpectation.waliFollowUpNote.isNotBlank()) {
                        "$base • Follow-up: ${latestExpectation.waliFollowUpNote}"
                    } else base
                } else {
                    if (isEn) "Character Hopes: Not submitted yet." else "Harapan Karakter: Belum ada catatan dikirim."
                }
            )
        )

        if (currentY > pageHeight - 135f) {
            finishCanvas()
            pageNumber++
            canvas = startNewCanvas(pageNumber)
            currentY = 38f
        }
        PdfReportGenerator.drawFooterSignatures(context, canvas, paint, pageWidth, pageHeight, currentY, waliName, schoolProfile)
        finishCanvas()
    }

    private fun wrapTextLines(text: String, paint: Paint, maxWidth: Float, maxLines: Int = 4): List<String> {
        val clean = text.replace("\r\n", "\n").trim()
        if (clean.isEmpty()) return emptyList()
        val result = mutableListOf<String>()
        val paragraphs = clean.split("\n")
        for (para in paragraphs) {
            val words = para.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
            if (words.isEmpty()) continue
            var line = ""
            for (word in words) {
                val candidate = if (line.isEmpty()) word else "$line $word"
                if (paint.measureText(candidate) <= maxWidth) {
                    line = candidate
                } else {
                    if (line.isNotEmpty()) {
                        result.add(line)
                        if (result.size >= maxLines) break
                    }
                    line = if (paint.measureText(word) <= maxWidth) {
                        word
                    } else {
                        TextUtils.ellipsize(word, TextPaint(paint), maxWidth, TextUtils.TruncateAt.END).toString()
                    }
                }
            }
            if (result.size >= maxLines) break
            if (line.isNotEmpty()) {
                result.add(line)
                if (result.size >= maxLines) break
            }
        }
        return result.take(maxLines)
    }

    private fun decodeLocalThumbnailBitmap(context: Context, uriOrPath: String): Bitmap? {
        val clean = uriOrPath.trim()
        if (clean.isBlank() || clean.startsWith("http", ignoreCase = true)) return null
        return runCatching {
            val optsBounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            if (clean.startsWith("content://") || clean.startsWith("file://")) {
                val uri = Uri.parse(clean)
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, optsBounds)
                }
                val sample = calculateInSampleSize(optsBounds.outWidth, optsBounds.outHeight, 240, 240)
                val optsDecode = BitmapFactory.Options().apply { inSampleSize = sample }
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    BitmapFactory.decodeStream(stream, null, optsDecode)
                }
            } else {
                val file = File(clean)
                if (!file.exists()) return null
                BitmapFactory.decodeFile(file.absolutePath, optsBounds)
                val sample = calculateInSampleSize(optsBounds.outWidth, optsBounds.outHeight, 240, 240)
                val optsDecode = BitmapFactory.Options().apply { inSampleSize = sample }
                BitmapFactory.decodeFile(file.absolutePath, optsDecode)
            }
        }.getOrNull()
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

    /**
     * PDF Album Dokumentasi Galeri Kegiatan Wali Asuh (untuk Portal Orang Tua).
     */
    fun generateStudentGalleryReportPdf(
        context: Context,
        student: ChildStudent,
        posts: List<WaliGalleryPost>,
        localSavesByPostId: Map<Long, WaliGalleryLocalSave>,
        periodLabel: String,
        waliName: String = "Wali Asuh",
        schoolProfile: SchoolProfile = SchoolProfile()
    ): File? {
        val document = PdfDocument()
        var currentPage: PdfDocument.Page? = null
        return try {
            renderStudentGalleryReportPages(
                context = context,
                student = student,
                posts = posts,
                localSavesByPostId = localSavesByPostId,
                periodLabel = periodLabel,
                waliName = waliName,
                schoolProfile = schoolProfile,
                startNewCanvas = { num ->
                    val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, num).create()
                    currentPage = document.startPage(pageInfo)
                    currentPage!!.canvas
                },
                finishCanvas = {
                    currentPage?.let {
                        document.finishPage(it)
                        currentPage = null
                    }
                }
            )

            val outputDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val cleanStudent = student.name.replace(Regex("[^a-zA-Z0-9]"), "_").take(25)
            val cleanPeriod = periodLabel.replace(Regex("[^a-zA-Z0-9]"), "_").take(20)
            val file = File(outputDir, "Galeri_Wali_${cleanStudent}_$cleanPeriod.pdf")
            FileOutputStream(file).use { out ->
                document.writeTo(out)
                out.flush()
            }
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            runCatching { currentPage?.let { document.finishPage(it) } }
            runCatching { document.close() }
        }
    }

    internal fun renderStudentGalleryReportPages(
        context: Context,
        student: ChildStudent,
        posts: List<WaliGalleryPost>,
        localSavesByPostId: Map<Long, WaliGalleryLocalSave> = emptyMap(),
        periodLabel: String = "Semua Riwayat",
        waliName: String = "Wali Asuh",
        schoolProfile: SchoolProfile = SchoolProfile(),
        startNewCanvas: (pageNumber: Int) -> Canvas,
        finishCanvas: () -> Unit = {}
    ) {
        val lang = AppLanguageManager.getLanguage(context)
        val isEn = lang == AppLanguage.ENGLISH
        val pageWidth = PAGE_WIDTH
        val pageHeight = PAGE_HEIGHT
        val marginX = 35f
        val contentRight = pageWidth - marginX
        val boxW = contentRight - marginX

        var pageNumber = 1
        var canvas = startNewCanvas(pageNumber)
        val paint = Paint().apply { isAntiAlias = true }

        var currentY = 35f
        currentY = PdfReportGenerator.drawHeader(
            context = context,
            canvas = canvas,
            paint = paint,
            width = pageWidth,
            startY = currentY,
            schoolProfile = schoolProfile,
            unitTitle = PdfReportGenerator.UNIT_BIMBINGAN_SPIRITUAL
        )

        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 12f
        paint.color = Color.rgb(15, 23, 42)
        canvas.drawText(
            if (isEn) "CAREGIVER ACTIVITY GALLERY REPORT" else "LAPORAN DOKUMENTASI GALERI WALI ASUH",
            pageWidth / 2f,
            currentY,
            paint
        )
        currentY += 13f
        paint.textSize = 9.5f
        paint.color = Color.rgb(15, 118, 110)
        canvas.drawText(
            (if (isEn) "PERIOD: " else "PERIODE: ") + periodLabel.uppercase(lang.locale),
            pageWidth / 2f,
            currentY,
            paint
        )
        paint.textAlign = Paint.Align.LEFT
        currentY += 14f

        currentY = PdfReportGenerator.drawStudentBio(canvas, paint, pageWidth, currentY, student, isEn)

        val sorted = posts.filter { !it.isDeleted }.sortedByDescending { it.createdAt }
        val savedLocallyCount = sorted.count { localSavesByPostId[it.id]?.localGalleryUri?.isNotBlank() == true }
        val tagCount = sorted.map { it.activityTag.trim().uppercase() }.filter { it.isNotBlank() }.distinct().size

        val kpiRect = RectF(marginX, currentY, contentRight, currentY + 42f)
        paint.style = Paint.Style.FILL
        paint.color = Color.rgb(240, 253, 250)
        canvas.drawRoundRect(kpiRect, 6f, 6f, paint)
        paint.style = Paint.Style.STROKE
        paint.color = Color.rgb(153, 246, 228)
        paint.strokeWidth = 1f
        canvas.drawRoundRect(kpiRect, 6f, 6f, paint)
        paint.style = Paint.Style.FILL

        val kpis = listOf(
            (if (isEn) "Total Moments" else "Total Momen") to "${sorted.size}",
            (if (isEn) "Saved Locally" else "Tersimpan di HP") to "$savedLocallyCount",
            (if (isEn) "Categories" else "Kategori") to "$tagCount"
        )
        val colW = (contentRight - marginX) / kpis.size
        kpis.forEachIndexed { idx, (lbl, v) ->
            val cx = marginX + idx * colW + colW / 2f
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 7.5f
            paint.color = Color.rgb(17, 94, 89)
            canvas.drawText(lbl, cx, currentY + 15f, paint)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 10.5f
            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText(v, cx, currentY + 32f, paint)
        }
        paint.textAlign = Paint.Align.LEFT
        currentY += 54f

        val dateFmt = SimpleDateFormat("d MMM yyyy HH:mm", lang.locale)
        if (sorted.isEmpty()) {
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            paint.textSize = 9.5f
            paint.color = Color.rgb(100, 116, 139)
            canvas.drawText(
                if (isEn) "No caregiver activity gallery moments in this period." else "Belum ada dokumentasi galeri kegiatan pada periode ini.",
                marginX + 6f,
                currentY + 12f,
                paint
            )
            currentY += 32f
        } else {
            sorted.forEachIndexed { idx, post ->
                val localUri = localSavesByPostId[post.id]?.localGalleryUri.orEmpty()
                val bitmap = decodeLocalThumbnailBitmap(context, localUri)
                    ?: decodeLocalThumbnailBitmap(context, post.photoUrl)
                val captionPaint = Paint(paint).apply {
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    textSize = 8.4f
                }
                val thumbW = 68f
                val thumbH = 54f
                val textMaxW = boxW - thumbW - 28f
                val captionLines = wrapTextLines(
                    text = post.caption.ifBlank { if (isEn) "(Activity documentation photo)" else "(Foto dokumentasi kegiatan)" },
                    paint = captionPaint,
                    maxWidth = textMaxW,
                    maxLines = 3
                )
                val cardHeight = maxOf(70f, 34f + captionLines.size * 12.5f + 10f)
                if (currentY + cardHeight > pageHeight - 130f) {
                    bitmap?.recycle()
                    finishCanvas()
                    pageNumber++
                    canvas = startNewCanvas(pageNumber)
                    currentY = 38f
                }

                val cardRect = RectF(marginX, currentY, contentRight, currentY + cardHeight)
                paint.style = Paint.Style.FILL
                paint.color = if (idx % 2 == 0) Color.WHITE else Color.rgb(248, 250, 252)
                canvas.drawRoundRect(cardRect, 6f, 6f, paint)
                paint.style = Paint.Style.STROKE
                paint.color = Color.rgb(203, 213, 225)
                paint.strokeWidth = 0.8f
                canvas.drawRoundRect(cardRect, 6f, 6f, paint)
                paint.style = Paint.Style.FILL

                val thumbRect = RectF(marginX + 8f, currentY + 8f, marginX + 8f + thumbW, currentY + 8f + thumbH)
                if (bitmap != null) {
                    runCatching {
                        val srcRect = Rect(0, 0, bitmap.width, bitmap.height)
                        canvas.drawBitmap(bitmap, srcRect, thumbRect, paint)
                    }
                    bitmap.recycle()
                } else {
                    paint.color = Color.rgb(240, 253, 250)
                    canvas.drawRoundRect(thumbRect, 5f, 5f, paint)
                    paint.style = Paint.Style.STROKE
                    paint.color = Color.rgb(153, 246, 228)
                    canvas.drawRoundRect(thumbRect, 5f, 5f, paint)
                    paint.style = Paint.Style.FILL
                    paint.textAlign = Paint.Align.CENTER
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    paint.textSize = 7.5f
                    paint.color = Color.rgb(15, 118, 110)
                    val thumbLabel = if (post.isMediaPurgedFromServer) {
                        if (isEn) "Archived" else "Arsip"
                    } else if (post.photoUrl.isNotBlank()) {
                        if (isEn) "Cloud Photo" else "Foto Cloud"
                    } else {
                        if (isEn) "Photo" else "Foto"
                    }
                    canvas.drawText(thumbLabel, thumbRect.centerX(), thumbRect.centerY() + 3f, paint)
                    paint.textAlign = Paint.Align.LEFT
                }

                val textX = thumbRect.right + 10f
                var ly = currentY + 17f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textSize = 8.5f
                paint.color = Color.rgb(15, 118, 110)
                val tagLabel = WaliGalleryHelper.tagLabel(post.activityTag, isEn)
                val metaLine = "#${idx + 1} • $tagLabel • ${dateFmt.format(Date(post.createdAt))}"
                canvas.drawText(
                    TextUtils.ellipsize(metaLine, TextPaint(paint), textMaxW, TextUtils.TruncateAt.END).toString(),
                    textX,
                    ly,
                    paint
                )
                ly += 12.5f

                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textSize = 8f
                paint.color = Color.rgb(71, 85, 105)
                val caregiverStatus = buildString {
                    append(if (isEn) "Caregiver: " else "Pembina: ")
                    append(post.waliName.ifBlank { waliName })
                    if (localUri.isNotBlank()) {
                        append(if (isEn) " • Saved in Phone" else " • Tersimpan di HP")
                    }
                }
                canvas.drawText(
                    TextUtils.ellipsize(caregiverStatus, TextPaint(paint), textMaxW, TextUtils.TruncateAt.END).toString(),
                    textX,
                    ly,
                    paint
                )
                ly += 13f

                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.textSize = 8.4f
                paint.color = Color.rgb(15, 23, 42)
                captionLines.forEach { line ->
                    canvas.drawText(line, textX, ly, paint)
                    ly += 12.5f
                }

                currentY += cardHeight + 8f
            }
        }

        if (currentY > pageHeight - 135f) {
            finishCanvas()
            pageNumber++
            canvas = startNewCanvas(pageNumber)
            currentY = 38f
        }
        PdfReportGenerator.drawFooterSignatures(context, canvas, paint, pageWidth, pageHeight, currentY, waliName, schoolProfile)
        finishCanvas()
    }

    /**
     * PDF Transkrip Percakapan Orang Tua & Wali Asuh (untuk Portal Orang Tua).
     */
    fun generateStudentChatTranscriptPdf(
        context: Context,
        student: ChildStudent,
        messages: List<ParentMessage>,
        localSavesByMessageId: Map<Long, ChatMediaLocalSave> = emptyMap(),
        periodLabel: String,
        waliName: String = "Wali Asuh",
        schoolProfile: SchoolProfile = SchoolProfile()
    ): File? {
        val document = PdfDocument()
        var currentPage: PdfDocument.Page? = null
        return try {
            renderStudentChatTranscriptPages(
                context = context,
                student = student,
                messages = messages,
                localSavesByMessageId = localSavesByMessageId,
                periodLabel = periodLabel,
                waliName = waliName,
                schoolProfile = schoolProfile,
                startNewCanvas = { num ->
                    val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, num).create()
                    currentPage = document.startPage(pageInfo)
                    currentPage!!.canvas
                },
                finishCanvas = {
                    currentPage?.let {
                        document.finishPage(it)
                        currentPage = null
                    }
                }
            )

            val outputDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val cleanStudent = student.name.replace(Regex("[^a-zA-Z0-9]"), "_").take(25)
            val cleanPeriod = periodLabel.replace(Regex("[^a-zA-Z0-9]"), "_").take(20)
            val file = File(outputDir, "Transkrip_Pesan_${cleanStudent}_$cleanPeriod.pdf")
            FileOutputStream(file).use { out ->
                document.writeTo(out)
                out.flush()
            }
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            runCatching { currentPage?.let { document.finishPage(it) } }
            runCatching { document.close() }
        }
    }

    internal fun renderStudentChatTranscriptPages(
        context: Context,
        student: ChildStudent,
        messages: List<ParentMessage>,
        localSavesByMessageId: Map<Long, ChatMediaLocalSave> = emptyMap(),
        periodLabel: String = "Semua Riwayat",
        waliName: String = "Wali Asuh",
        schoolProfile: SchoolProfile = SchoolProfile(),
        startNewCanvas: (pageNumber: Int) -> Canvas,
        finishCanvas: () -> Unit = {}
    ) {
        val lang = AppLanguageManager.getLanguage(context)
        val isEn = lang == AppLanguage.ENGLISH
        val pageWidth = PAGE_WIDTH
        val pageHeight = PAGE_HEIGHT
        val marginX = 35f
        val contentRight = pageWidth - marginX
        val boxW = contentRight - marginX

        var pageNumber = 1
        var canvas = startNewCanvas(pageNumber)
        val paint = Paint().apply { isAntiAlias = true }

        var currentY = 35f
        currentY = PdfReportGenerator.drawHeader(
            context = context,
            canvas = canvas,
            paint = paint,
            width = pageWidth,
            startY = currentY,
            schoolProfile = schoolProfile,
            unitTitle = PdfReportGenerator.UNIT_BIMBINGAN_SPIRITUAL
        )

        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 12f
        paint.color = Color.rgb(15, 23, 42)
        canvas.drawText(
            if (isEn) "PARENT & CAREGIVER CHAT TRANSCRIPT" else "TRANSKRIP PERCAKAPAN ORANG TUA & WALI ASUH",
            pageWidth / 2f,
            currentY,
            paint
        )
        currentY += 13f
        paint.textSize = 9.5f
        paint.color = Color.rgb(67, 56, 202)
        canvas.drawText(
            (if (isEn) "PERIOD: " else "PERIODE: ") + periodLabel.uppercase(lang.locale),
            pageWidth / 2f,
            currentY,
            paint
        )
        paint.textAlign = Paint.Align.LEFT
        currentY += 14f

        currentY = PdfReportGenerator.drawStudentBio(canvas, paint, pageWidth, currentY, student, isEn)

        val sorted = messages.sortedBy { it.createdAt }
        val parentCount = sorted.count { it.senderRole.equals("PARENT", ignoreCase = true) }
        val waliCount = sorted.size - parentCount
        val photoCount = sorted.count { ParentMessageHelper.isPhotoMessage(it, localSavesByMessageId[it.id]) }

        val kpiRect = RectF(marginX, currentY, contentRight, currentY + 42f)
        paint.style = Paint.Style.FILL
        paint.color = Color.rgb(238, 242, 255)
        canvas.drawRoundRect(kpiRect, 6f, 6f, paint)
        paint.style = Paint.Style.STROKE
        paint.color = Color.rgb(199, 210, 254)
        paint.strokeWidth = 1f
        canvas.drawRoundRect(kpiRect, 6f, 6f, paint)
        paint.style = Paint.Style.FILL

        val kpis = listOf(
            (if (isEn) "Total Messages" else "Total Pesan") to "${sorted.size}",
            (if (isEn) "From Parent" else "Dari Orang Tua") to "$parentCount",
            (if (isEn) "From Caregiver" else "Dari Wali Asuh") to "$waliCount",
            (if (isEn) "Photo Messages" else "Lampiran Foto") to "$photoCount"
        )
        val colW = (contentRight - marginX) / kpis.size
        kpis.forEachIndexed { idx, (lbl, v) ->
            val cx = marginX + idx * colW + colW / 2f
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 7.4f
            paint.color = Color.rgb(55, 48, 163)
            canvas.drawText(lbl, cx, currentY + 15f, paint)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 10.5f
            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText(v, cx, currentY + 32f, paint)
        }
        paint.textAlign = Paint.Align.LEFT
        currentY += 54f

        val dateFmt = SimpleDateFormat("d MMM yyyy HH:mm", lang.locale)
        if (sorted.isEmpty()) {
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            paint.textSize = 9.5f
            paint.color = Color.rgb(100, 116, 139)
            canvas.drawText(
                if (isEn) "No conversation messages recorded in this period." else "Belum ada riwayat percakapan pada periode ini.",
                marginX + 6f,
                currentY + 12f,
                paint
            )
            currentY += 32f
        } else {
            val bodyPaint = Paint(paint).apply {
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                textSize = 8.4f
            }
            sorted.forEach { msg ->
                val isParent = msg.senderRole.equals("PARENT", ignoreCase = true)
                val localSave = localSavesByMessageId[msg.id]
                val isPhoto = ParentMessageHelper.isPhotoMessage(msg, localSave)
                val senderTitle = buildString {
                    append(
                        if (isParent) {
                            if (isEn) "Parent" else "Orang Tua"
                        } else {
                            if (isEn) "Wali Asuh" else "Wali Asuh"
                        }
                    )
                    val name = msg.senderName.ifBlank {
                        if (isParent) msg.parentName else msg.waliName.ifBlank { waliName }
                    }
                    if (name.isNotBlank()) append(" ($name)")
                }
                val displayBody = buildString {
                    if (isPhoto) {
                        append(if (isEn) "[Photo Attachment] " else "[Lampiran Foto] ")
                    }
                    append(msg.messageContent.trim())
                }.ifBlank { if (isEn) "[Photo]" else "[Foto]" }

                val wrappedLines = wrapTextLines(displayBody, bodyPaint, boxW - 20f, maxLines = 6)
                val cardHeight = 24f + wrappedLines.size * 12.5f + 6f
                if (currentY + cardHeight > pageHeight - 130f) {
                    finishCanvas()
                    pageNumber++
                    canvas = startNewCanvas(pageNumber)
                    currentY = 38f
                }

                val cardRect = RectF(marginX, currentY, contentRight, currentY + cardHeight)
                paint.style = Paint.Style.FILL
                paint.color = if (isParent) Color.rgb(238, 242, 255) else Color.rgb(248, 250, 252)
                canvas.drawRoundRect(cardRect, 6f, 6f, paint)
                paint.style = Paint.Style.STROKE
                paint.color = if (isParent) Color.rgb(199, 210, 254) else Color.rgb(203, 213, 225)
                paint.strokeWidth = 0.8f
                canvas.drawRoundRect(cardRect, 6f, 6f, paint)
                paint.style = Paint.Style.FILL

                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textSize = 8.2f
                paint.color = if (isParent) Color.rgb(67, 56, 202) else Color.rgb(15, 118, 110)
                canvas.drawText(
                    TextUtils.ellipsize(senderTitle, TextPaint(paint), boxW - 125f, TextUtils.TruncateAt.END).toString(),
                    marginX + 10f,
                    currentY + 14.5f,
                    paint
                )

                paint.textAlign = Paint.Align.RIGHT
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.textSize = 7.5f
                paint.color = Color.rgb(100, 116, 139)
                canvas.drawText(dateFmt.format(Date(msg.createdAt)), contentRight - 10f, currentY + 14.5f, paint)
                paint.textAlign = Paint.Align.LEFT

                var ly = currentY + 27f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.textSize = 8.4f
                paint.color = Color.rgb(15, 23, 42)
                wrappedLines.forEach { line ->
                    canvas.drawText(line, marginX + 10f, ly, paint)
                    ly += 12.5f
                }

                currentY += cardHeight + 6f
            }
            currentY += 6f
        }

        if (currentY > pageHeight - 135f) {
            finishCanvas()
            pageNumber++
            canvas = startNewCanvas(pageNumber)
            currentY = 38f
        }
        PdfReportGenerator.drawFooterSignatures(context, canvas, paint, pageWidth, pageHeight, currentY, waliName, schoolProfile)
        finishCanvas()
    }

    /**
     * PDF Jadwal Kunjungan & Kartu Konfirmasi Barcode Orang Tua (untuk Portal Orang Tua).
     */
    fun generateStudentVisitPassPdf(
        context: Context,
        student: ChildStudent,
        matchedSessions: List<VisitSession>,
        confirmations: List<VisitConfirmation>,
        visitRecords: List<VisitRecord>,
        waliName: String = "Wali Asuh",
        schoolProfile: SchoolProfile = SchoolProfile(),
        visitSessionSwaps: List<VisitSessionSwap> = emptyList()
    ): File? {
        val document = PdfDocument()
        var currentPage: PdfDocument.Page? = null
        return try {
            renderStudentVisitPassPages(
                context = context,
                student = student,
                matchedSessions = matchedSessions,
                confirmations = confirmations,
                visitRecords = visitRecords,
                waliName = waliName,
                schoolProfile = schoolProfile,
                visitSessionSwaps = visitSessionSwaps,
                startNewCanvas = { num ->
                    val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, num).create()
                    currentPage = document.startPage(pageInfo)
                    currentPage!!.canvas
                },
                finishCanvas = {
                    currentPage?.let {
                        document.finishPage(it)
                        currentPage = null
                    }
                }
            )

            val outputDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val cleanStudent = student.name.replace(Regex("[^a-zA-Z0-9]"), "_").take(25)
            val file = File(outputDir, "Kartu_Kunjungan_${cleanStudent}.pdf")
            FileOutputStream(file).use { out ->
                document.writeTo(out)
                out.flush()
            }
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            runCatching { currentPage?.let { document.finishPage(it) } }
            runCatching { document.close() }
        }
    }

    internal fun renderStudentVisitPassPages(
        context: Context,
        student: ChildStudent,
        matchedSessions: List<VisitSession>,
        confirmations: List<VisitConfirmation>,
        visitRecords: List<VisitRecord>,
        waliName: String = "Wali Asuh",
        schoolProfile: SchoolProfile = SchoolProfile(),
        visitSessionSwaps: List<VisitSessionSwap> = emptyList(),
        startNewCanvas: (pageNumber: Int) -> Canvas,
        finishCanvas: () -> Unit = {}
    ) {
        val lang = AppLanguageManager.getLanguage(context)
        val isEn = lang == AppLanguage.ENGLISH
        val pageWidth = PAGE_WIDTH
        val pageHeight = PAGE_HEIGHT
        val marginX = 35f
        val contentRight = pageWidth - marginX
        val boxW = contentRight - marginX

        var pageNumber = 1
        var canvas = startNewCanvas(pageNumber)
        val paint = Paint().apply { isAntiAlias = true }

        var currentY = 35f
        currentY = PdfReportGenerator.drawHeader(
            context = context,
            canvas = canvas,
            paint = paint,
            width = pageWidth,
            startY = currentY,
            schoolProfile = schoolProfile,
            unitTitle = if (isEn) "PARENT VISIT NOTIFICATION & ENTRY PASS" else "PEMBERITAHUAN JADWAL & KARTU KUNJUNGAN"
        )

        val districtKey = VisitHelper.resolveStudentDistrictKey(student)
        val districtLabel = VisitHelper.displayDistrict(districtKey, isEn)

        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 12f
        paint.color = Color.rgb(15, 23, 42)
        canvas.drawText(
            if (isEn) "PARENT VISIT SCHEDULE & BARCODE PASS" else "JADWAL KUNJUNGAN & TIKET KONFIRMASI ORANG TUA",
            pageWidth / 2f,
            currentY,
            paint
        )
        currentY += 13f
        paint.textSize = 9.5f
        paint.color = Color.rgb(15, 118, 110)
        canvas.drawText(
            (if (isEn) "REGISTERED DISTRICT: " else "KECAMATAN TERDAFTAR: ") + districtLabel.uppercase(lang.locale),
            pageWidth / 2f,
            currentY,
            paint
        )
        paint.textAlign = Paint.Align.LEFT
        currentY += 14f

        currentY = PdfReportGenerator.drawStudentBio(canvas, paint, pageWidth, currentY, student, isEn)

        val sortedSessions = matchedSessions.sortedWith(
            compareByDescending<VisitSession> { it.isActive }
                .thenBy { it.getVisitDatesList().firstOrNull() ?: Long.MAX_VALUE }
        )

        val dateFmt = SimpleDateFormat("EEEE, d MMMM yyyy", lang.locale)
        val timeFmt = SimpleDateFormat("HH:mm", lang.locale)

        if (sortedSessions.isEmpty()) {
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            paint.textSize = 9.5f
            paint.color = Color.rgb(100, 116, 139)
            canvas.drawText(
                if (isEn) {
                    "No parent visit session currently matches your child's district ($districtLabel)."
                } else {
                    "Belum ada sesi kunjungan yang dijadwalkan untuk kecamatan anak asuh ($districtLabel)."
                },
                marginX + 6f,
                currentY + 14f,
                paint
            )
            currentY += 34f
        } else {
            val infoPaint = Paint(paint).apply {
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                textSize = 8.4f
            }
            sortedSessions.forEachIndexed { idx, session ->
                val sessionDate = session.getVisitDatesList().firstOrNull() ?: 0L
                val dateLabel = if (sessionDate > 0L) dateFmt.format(Date(sessionDate)) else "-"
                val conf = VisitHelper.findEffectiveConfirmationForSession(confirmations, session, student, visitSessionSwaps, sessionDate)
                val checkInRec = visitRecords.filter { it.sessionId == session.id }.let { recs ->
                    VisitHelper.findVisitForStudent(recs, student, if (sessionDate > 0L) sessionDate else null)
                }
                val hasQr = conf != null && conf.isHadir
                val qrSide = 82f
                val textAvailW = if (hasQr) boxW - qrSide - 34f else boxW - 22f

                val infoLines = buildList {
                    add((if (isEn) "Visit Date: " else "Tanggal Kunjungan: ") + dateLabel)
                    add((if (isEn) "Visiting Hours: " else "Jam Kunjungan (Undangan): ") + session.displayTimeRange())
                    val districtsList = session.getDistrictsList().joinToString(", ") { VisitHelper.displayDistrict(it, isEn) }
                    if (districtsList.isNotBlank()) {
                        add((if (isEn) "Session Districts: " else "Kecamatan Sesi: ") + districtsList)
                    }
                    when {
                        conf == null -> add(
                            if (isEn) "Confirmation Status: Not Confirmed Yet"
                            else "Status Konfirmasi: Belum Mengisi Konfirmasi"
                        )
                        conf.isHadir -> {
                            add(if (isEn) "Confirmation Status: CONFIRMED ATTENDING" else "Status Konfirmasi: TERKONFIRMASI HADIR")
                            add(
                                (if (isEn) "Visitor: " else "Pengunjung: ") +
                                    listOfNotNull(
                                        conf.visitorRelation.takeIf { it.isNotBlank() },
                                        conf.visitorName.takeIf { it.isNotBlank() }
                                    ).joinToString(" — ").ifBlank { "-" }
                            )
                            if (conf.estimatedArrivalTime.isNotBlank()) {
                                add((if (isEn) "Estimated Arrival: " else "Perkiraan Jam Tiba: ") + conf.estimatedArrivalTime)
                            }
                            if (conf.notes.isNotBlank()) {
                                add((if (isEn) "Notes: " else "Catatan: ") + conf.notes)
                            }
                            add((if (isEn) "Pass Code: " else "Kode Tiket: ") + conf.barcodeToken)
                        }
                        else -> {
                            add(if (isEn) "Confirmation Status: UNABLE TO ATTEND" else "Status Konfirmasi: BERHALANGAN HADIR")
                            if (conf.notes.isNotBlank()) {
                                add((if (isEn) "Reason/Notes: " else "Keterangan: ") + conf.notes)
                            }
                        }
                    }
                    if (checkInRec != null) {
                        add(
                            if (isEn) {
                                "Arrival Scan: Checked in at ${timeFmt.format(Date(checkInRec.checkedInAt))}"
                            } else {
                                "Kehadiran Asrama: Sudah hadir & discan pukul ${timeFmt.format(Date(checkInRec.checkedInAt))}"
                            }
                        )
                    }
                }

                val wrappedLines = infoLines.flatMap { wrapTextLines(it, infoPaint, textAvailW, maxLines = 2) }
                val contentH = 26f + wrappedLines.size * 13f + 10f
                val cardHeight = maxOf(contentH, if (hasQr) qrSide + 34f else 84f)

                if (currentY + cardHeight > pageHeight - 130f) {
                    finishCanvas()
                    pageNumber++
                    canvas = startNewCanvas(pageNumber)
                    currentY = 38f
                }

                val cardRect = RectF(marginX, currentY, contentRight, currentY + cardHeight)
                paint.style = Paint.Style.FILL
                paint.color = when {
                    conf?.isHadir == true -> Color.rgb(240, 253, 250)
                    conf != null -> Color.rgb(255, 251, 235)
                    else -> Color.rgb(248, 250, 252)
                }
                canvas.drawRoundRect(cardRect, 8f, 8f, paint)
                paint.style = Paint.Style.STROKE
                paint.color = when {
                    conf?.isHadir == true -> Color.rgb(15, 118, 110)
                    conf != null -> Color.rgb(217, 119, 6)
                    else -> Color.rgb(203, 213, 225)
                }
                paint.strokeWidth = 1f
                canvas.drawRoundRect(cardRect, 8f, 8f, paint)
                paint.style = Paint.Style.FILL

                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textSize = 9.5f
                paint.color = Color.rgb(15, 118, 110)
                val headerLine = "#${idx + 1} • ${session.title}"
                canvas.drawText(
                    TextUtils.ellipsize(headerLine, TextPaint(paint), textAvailW, TextUtils.TruncateAt.END).toString(),
                    marginX + 10f,
                    currentY + 16f,
                    paint
                )

                var ly = currentY + 31f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.textSize = 8.4f
                paint.color = Color.rgb(15, 23, 42)
                wrappedLines.forEach { line ->
                    canvas.drawText(line, marginX + 10f, ly, paint)
                    ly += 13f
                }

                if (hasQr && conf != null) {
                    val qrLeft = contentRight - qrSide - 10f
                    val qrTop = currentY + 10f
                    val qrBmp = StudentCardRenderer.generateQrBitmap(conf.qrPayload(), 256)
                    if (qrBmp != null) {
                        val qrFrame = RectF(qrLeft - 3f, qrTop - 3f, qrLeft + qrSide + 3f, qrTop + qrSide + 3f)
                        paint.color = Color.WHITE
                        paint.style = Paint.Style.FILL
                        canvas.drawRoundRect(qrFrame, 5f, 5f, paint)
                        paint.color = Color.rgb(15, 118, 110)
                        paint.style = Paint.Style.STROKE
                        paint.strokeWidth = 0.8f
                        canvas.drawRoundRect(qrFrame, 5f, 5f, paint)
                        paint.style = Paint.Style.FILL
                        val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
                        canvas.drawBitmap(qrBmp, null, RectF(qrLeft, qrTop, qrLeft + qrSide, qrTop + qrSide), bmpPaint)
                        qrBmp.recycle()

                        paint.textAlign = Paint.Align.CENTER
                        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        paint.textSize = 6.8f
                        paint.color = Color.rgb(15, 118, 110)
                        canvas.drawText(
                            if (isEn) "SCAN ON ARRIVAL" else "SCAN SAAT DATANG",
                            qrLeft + qrSide / 2f,
                            qrTop + qrSide + 13f,
                            paint
                        )
                        paint.textAlign = Paint.Align.LEFT
                    }
                }

                currentY += cardHeight + 10f
            }
        }

        if (currentY > pageHeight - 135f) {
            finishCanvas()
            pageNumber++
            canvas = startNewCanvas(pageNumber)
            currentY = 38f
        }
        PdfReportGenerator.drawFooterSignatures(context, canvas, paint, pageWidth, pageHeight, currentY, waliName, schoolProfile)
        finishCanvas()
    }

    /**
     * PDF E-Tiket Kunjungan Resmi khusus untuk 1 sesi yang sudah dikonfirmasi hadir,
     * lengkap dengan detail siswa, jadwal sesi, pengunjung, dan Barcode QR besar.
     */
    fun generateSingleVisitSessionTicketPdf(
        context: Context,
        student: ChildStudent,
        session: VisitSession,
        confirmation: VisitConfirmation,
        checkInRecord: VisitRecord? = null,
        incomingSwap: VisitSessionSwap? = null,
        waliName: String = "Wali Asuh",
        schoolProfile: SchoolProfile = SchoolProfile()
    ): File? {
        if (!confirmation.isHadir) return null
        val document = PdfDocument()
        var currentPage: PdfDocument.Page? = null
        return try {
            renderSingleVisitSessionTicketPage(
                context = context,
                student = student,
                session = session,
                confirmation = confirmation,
                checkInRecord = checkInRecord,
                incomingSwap = incomingSwap,
                waliName = waliName,
                schoolProfile = schoolProfile,
                startNewCanvas = { num ->
                    val pageInfo = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, num).create()
                    currentPage = document.startPage(pageInfo)
                    currentPage!!.canvas
                },
                finishCanvas = {
                    currentPage?.let {
                        document.finishPage(it)
                        currentPage = null
                    }
                }
            )

            val outputDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val cleanStudent = student.name.replace(Regex("[^a-zA-Z0-9]"), "_").take(20)
            val cleanTitle = session.title.replace(Regex("[^a-zA-Z0-9]"), "_").take(20)
            val file = File(outputDir, "Tiket_${cleanStudent}_${cleanTitle}.pdf")
            FileOutputStream(file).use { out ->
                document.writeTo(out)
                out.flush()
            }
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        } finally {
            runCatching { currentPage?.let { document.finishPage(it) } }
            runCatching { document.close() }
        }
    }

    internal fun renderSingleVisitSessionTicketPage(
        context: Context,
        student: ChildStudent,
        session: VisitSession,
        confirmation: VisitConfirmation,
        checkInRecord: VisitRecord? = null,
        incomingSwap: VisitSessionSwap? = null,
        waliName: String = "Wali Asuh",
        schoolProfile: SchoolProfile = SchoolProfile(),
        startNewCanvas: (pageNumber: Int) -> Canvas,
        finishCanvas: () -> Unit = {}
    ) {
        val effectiveConfirmation = VisitHelper.normalizeConfirmationForSession(confirmation, session, student)
        val lang = AppLanguageManager.getLanguage(context)
        val isEn = lang == AppLanguage.ENGLISH
        val pageWidth = PAGE_WIDTH
        val pageHeight = PAGE_HEIGHT
        val marginX = 34f
        val contentRight = pageWidth - marginX
        val ticketW = contentRight - marginX

        val canvas = startNewCanvas(1)
        val paint = Paint().apply { isAntiAlias = true }
        val dateFmt = SimpleDateFormat("EEEE, d MMMM yyyy", lang.locale)
        val shortDateTimeFmt = SimpleDateFormat("d MMM yyyy, HH:mm", lang.locale)
        val timeFmt = SimpleDateFormat("HH:mm", lang.locale)

        var currentY = 30f
        currentY = PdfReportGenerator.drawHeader(
            context = context,
            canvas = canvas,
            paint = paint,
            width = pageWidth,
            startY = currentY,
            schoolProfile = schoolProfile,
            unitTitle = if (isEn) "OFFICIAL PARENT VISIT E-TICKET" else "E-TIKET RESMI KUNJUNGAN ORANG TUA"
        )

        val tealPrimary = Color.rgb(15, 118, 110)
        val tealDark = Color.rgb(17, 94, 89)
        val tealSoft = Color.rgb(240, 253, 250)
        val tealBorder = Color.rgb(153, 246, 228)
        val slate900 = Color.rgb(15, 23, 42)
        val slate600 = Color.rgb(71, 85, 105)
        val slateBorder = Color.rgb(203, 213, 225)

        val ticketTop = currentY + 4f
        val innerLeft = marginX + 18f
        val innerRight = contentRight - 18f
        val innerW = innerRight - innerLeft

        // 1. Header Banner Tiket (Solid Teal)
        val bannerH = 66f
        val bannerRect = RectF(marginX, ticketTop, contentRight, ticketTop + bannerH)
        paint.style = Paint.Style.FILL
        paint.color = tealPrimary
        canvas.drawRoundRect(bannerRect, 12f, 12f, paint)
        canvas.drawRect(marginX, ticketTop + 16f, contentRight, ticketTop + bannerH, paint)

        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 8f
        paint.color = Color.rgb(204, 251, 241)
        canvas.drawText(
            if (isEn) "OFFICIAL ADMISSION PASS • FOSTER CARE VISIT" else "KARTU MASUK RESMI • KUNJUNGAN WALI MURID",
            innerLeft,
            ticketTop + 18f,
            paint
        )

        val statusLabel = when {
            checkInRecord != null -> if (isEn) "CHECKED IN" else "SUDAH CHECK-IN"
            else -> if (isEn) "CONFIRMED ATTENDING" else "TERKONFIRMASI HADIR"
        }
        paint.textSize = 8.5f
        val badgeW = (paint.measureText(statusLabel) + 20f).coerceAtLeast(110f)
        val badgeRect = RectF(innerRight - badgeW, ticketTop + 12f, innerRight, ticketTop + 32f)
        paint.color = Color.WHITE
        canvas.drawRoundRect(badgeRect, 10f, 10f, paint)
        paint.textAlign = Paint.Align.CENTER
        paint.color = if (checkInRecord != null) Color.rgb(21, 128, 61) else tealDark
        canvas.drawText(statusLabel, badgeRect.centerX(), badgeRect.centerY() + 3f, paint)
        paint.textAlign = Paint.Align.LEFT

        paint.textSize = 14f
        paint.color = Color.WHITE
        val titleMaxW = innerW - badgeW - 14f
        canvas.drawText(
            TextUtils.ellipsize(session.title, TextPaint(paint), titleMaxW, TextUtils.TruncateAt.END).toString(),
            innerLeft,
            ticketTop + 39f,
            paint
        )

        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 8.2f
        paint.color = Color.rgb(204, 251, 241)
        canvas.drawText(
            if (isEn) {
                "Valid exclusively for this visit session • Present QR code at dormitory gate"
            } else {
                "Berlaku khusus untuk sesi kunjungan ini • Tunjukkan barcode di gerbang asrama"
            },
            innerLeft,
            ticketTop + 54f,
            paint
        )

        var y = ticketTop + bannerH + 14f

        // 2. Highlight Bar Jadwal & Jam Kunjungan
        val dates = session.getVisitDatesList()
        val dateText = if (dates.isEmpty()) {
            "-"
        } else {
            dates.joinToString(" / ") { dateFmt.format(Date(it)) }
        }
        val etaText = confirmation.estimatedArrivalTime.ifBlank { "-" }
        val scheduleH = 54f
        val schedRect = RectF(innerLeft, y, innerRight, y + scheduleH)
        paint.style = Paint.Style.FILL
        paint.color = tealSoft
        canvas.drawRoundRect(schedRect, 8f, 8f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 0.9f
        paint.color = tealBorder
        canvas.drawRoundRect(schedRect, 8f, 8f, paint)
        paint.style = Paint.Style.FILL

        val col1X = innerLeft + 10f
        val col2X = innerLeft + innerW * 0.48f
        val col3X = innerLeft + innerW * 0.77f

        fun drawMiniLabelValue(x: Float, topY: Float, label: String, value: String, maxW: Float, valColor: Int = slate900) {
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 7.3f
            paint.color = tealPrimary
            canvas.drawText(label, x, topY + 14f, paint)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 9.2f
            paint.color = valColor
            val lines = wrapTextLines(value, paint, maxW, maxLines = 2)
            var ly = topY + 28f
            lines.forEach { ln ->
                canvas.drawText(ln, x, ly, paint)
                ly += 11f
            }
        }

        drawMiniLabelValue(
            x = col1X,
            topY = y,
            label = if (isEn) "VISIT DATE" else "TANGGAL KUNJUNGAN",
            value = dateText,
            maxW = col2X - col1X - 10f
        )
        drawMiniLabelValue(
            x = col2X,
            topY = y,
            label = if (isEn) "VISITING HOURS" else "JAM KUNJUNGAN",
            value = session.displayTimeRange(),
            maxW = col3X - col2X - 10f,
            valColor = Color.rgb(3, 105, 161)
        )
        drawMiniLabelValue(
            x = col3X,
            topY = y,
            label = if (isEn) "EST. ARRIVAL" else "PERKIRAAN TIBA",
            value = etaText,
            maxW = innerRight - col3X - 8f
        )

        y += scheduleH + 14f

        // 3. Grid 2 Kolom: Data Anak Asuh & Pembina
        val districtLabel = VisitHelper.displayDistrict(VisitHelper.resolveStudentDistrictKey(student), isEn)
        val schoolCode = schoolProfile.tenantCode.ifBlank { "SRT1-KDR" }
        val midColX = innerLeft + innerW * 0.52f
        val colMaxW = innerW * 0.46f

        fun drawFieldPair(x: Float, topY: Float, label: String, value: String): Float {
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 7.5f
            paint.color = slate600
            canvas.drawText(label.uppercase(lang.locale), x, topY, paint)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 9.5f
            paint.color = slate900
            canvas.drawText(
                TextUtils.ellipsize(value.ifBlank { "-" }, TextPaint(paint), colMaxW, TextUtils.TruncateAt.END).toString(),
                x,
                topY + 12f,
                paint
            )
            return topY + 28f
        }

        var leftY = y + 6f
        leftY = drawFieldPair(innerLeft, leftY, if (isEn) "Student Name" else "Nama Anak Asuh", student.name)
        leftY = drawFieldPair(
            innerLeft,
            leftY,
            "NIS / NISN",
            listOf(student.nis, student.nik).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { "-" }
        )
        leftY = drawFieldPair(
            innerLeft,
            leftY,
            if (isEn) "Class & Dormitory" else "Kelas & Asrama",
            listOf(student.classGrade, student.dormitory).filter { it.isNotBlank() }.joinToString(" — ").ifBlank { "-" }
        )

        var rightY = y + 6f
        rightY = drawFieldPair(innerLeft + innerW * 0.52f, rightY, if (isEn) "Home District" else "Kecamatan Domisili", districtLabel)
        rightY = drawFieldPair(
            midColX,
            rightY,
            if (isEn) "Foster Caregiver" else "Wali Asuh Pembina",
            waliName.ifBlank { student.assignedWaliName.ifBlank { "Wali Asuh" } }
        )
        rightY = drawFieldPair(midColX, rightY, if (isEn) "School Code" else "Kode Sekolah", schoolCode)

        y = maxOf(leftY, rightY) + 2f

        // 4. Detail Pengunjung, Penyesuaian & Keterangan Sesi
        val visitorInfo = listOfNotNull(
            confirmation.visitorRelation.takeIf { it.isNotBlank() },
            confirmation.visitorName.takeIf { it.isNotBlank() }
        ).joinToString(" — ").ifBlank { "-" }
        val districtsCovered = session.getDistrictsList().joinToString(", ") { VisitHelper.displayDistrict(it, isEn) }

        val detailPaint = Paint(paint).apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textSize = 8.4f
        }
        val detailRows = buildList {
            add((if (isEn) "Registered Visitor: " else "Pengunjung Terdaftar: ") + visitorInfo)
            if (checkInRecord != null) {
                add(
                    if (isEn) {
                        "Gate Check-In: Verified at ${timeFmt.format(Date(checkInRecord.checkedInAt))} (${checkInRecord.visitorRelation})"
                    } else {
                        "Check-In Gerbang: Terverifikasi pukul ${timeFmt.format(Date(checkInRecord.checkedInAt))} (${checkInRecord.visitorRelation})"
                    }
                )
            }
            if (incomingSwap != null) {
                val origin = incomingSwap.fromSessionTitle.ifBlank { if (isEn) "previous session" else "sesi sebelumnya" }
                val reasonSuffix = if (incomingSwap.reason.isNotBlank()) " (${incomingSwap.reason})" else ""
                add(
                    if (isEn) {
                        "Schedule Adjustment: Moved from \"$origin\"$reasonSuffix"
                    } else {
                        "Penyesuaian Jadwal: Dipindahkan dari sesi \"$origin\"$reasonSuffix"
                    }
                )
            }
            if (session.description.isNotBlank()) {
                add((if (isEn) "Session Info: " else "Keterangan Sesi: ") + session.description)
            }
            if (districtsCovered.isNotBlank()) {
                add((if (isEn) "Covered Districts: " else "Cakupan Wilayah: ") + districtsCovered)
            }
            if (confirmation.notes.isNotBlank()) {
                add((if (isEn) "Parent Notes: " else "Catatan Orang Tua: ") + confirmation.notes)
            }
        }

        val wrappedDetails = detailRows.flatMap { wrapTextLines(it, detailPaint, innerW - 20f, maxLines = 2) }
        val detailBoxH = 22f + wrappedDetails.size * 12.5f + 8f
        val detailRect = RectF(innerLeft, y, innerRight, y + detailBoxH)
        paint.style = Paint.Style.FILL
        paint.color = Color.rgb(248, 250, 252)
        canvas.drawRoundRect(detailRect, 8f, 8f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 0.8f
        paint.color = slateBorder
        canvas.drawRoundRect(detailRect, 8f, 8f, paint)
        paint.style = Paint.Style.FILL

        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 7.6f
        paint.color = tealPrimary
        canvas.drawText(
            if (isEn) "VISITOR & SESSION DETAILS" else "DETAIL PENGUNJUNG & SESI KUNJUNGAN",
            innerLeft + 10f,
            y + 14f,
            paint
        )

        var dy = y + 27f
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 8.4f
        paint.color = slate900
        wrappedDetails.forEach { line ->
            canvas.drawText(line, innerLeft + 10f, dy, paint)
            dy += 12.5f
        }

        y += detailBoxH + 18f

        // 5. Garis Perforasi Sobek Tiket + Notch Samping
        val tearY = y
        val tearPaint = Paint(paint).apply {
            style = Paint.Style.STROKE
            strokeWidth = 1.2f
            color = slateBorder
            pathEffect = DashPathEffect(floatArrayOf(7f, 5f), 0f)
        }
        canvas.drawLine(marginX + 12f, tearY, contentRight - 12f, tearY, tearPaint)

        y += 16f

        // 6. Stub Tiket Bawah: QR Barcode Besar + Kode Tiket + Panduan Check-In
        val qrSize = 148f
        val qrBoxPad = 8f
        val qrLeft = innerLeft + qrBoxPad
        val qrTop = y + qrBoxPad
        val qrOuterRect = RectF(innerLeft, y, innerLeft + qrSize + qrBoxPad * 2f, y + qrSize + qrBoxPad * 2f)

        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        canvas.drawRoundRect(qrOuterRect, 10f, 10f, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.1f
        paint.color = tealPrimary
        canvas.drawRoundRect(qrOuterRect, 10f, 10f, paint)
        paint.style = Paint.Style.FILL

        val qrBmp = StudentCardRenderer.generateQrBitmap(effectiveConfirmation.qrPayload(), 512)
        if (qrBmp != null) {
            val bmpPaint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG)
            canvas.drawBitmap(qrBmp, null, RectF(qrLeft, qrTop, qrLeft + qrSize, qrTop + qrSize), bmpPaint)
            qrBmp.recycle()
        }

        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 7.6f
        paint.color = tealPrimary
        canvas.drawText(
            if (isEn) "SCAN AT DORMITORY GATE" else "PINDAI DI GERBANG ASRAMA",
            qrOuterRect.centerX(),
            qrOuterRect.bottom + 13f,
            paint
        )
        paint.textAlign = Paint.Align.LEFT

        val stubTextX = qrOuterRect.right + 18f
        val stubMaxW = innerRight - stubTextX
        var sy = y + 12f

        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 8f
        paint.color = tealPrimary
        canvas.drawText(
            if (isEn) "GATE ENTRY PASS CODE" else "KODE VERIFIKASI GERBANG",
            stubTextX,
            sy,
            paint
        )
        sy += 19f

        paint.typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        paint.textSize = 13.5f
        paint.color = slate900
        canvas.drawText(
            TextUtils.ellipsize(effectiveConfirmation.barcodeToken.ifBlank { "-" }, TextPaint(paint), stubMaxW, TextUtils.TruncateAt.END).toString(),
            stubTextX,
            sy,
            paint
        )
        sy += 15f

        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 8.2f
        paint.color = slate600
        val confirmedAtText = shortDateTimeFmt.format(Date(confirmation.confirmedAt))
        canvas.drawText(
            (if (isEn) "Confirmed: " else "Dikonfirmasi: ") + confirmedAtText,
            stubTextX,
            sy,
            paint
        )
        sy += 18f

        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 8.2f
        paint.color = slate900
        canvas.drawText(
            if (isEn) "Gate Check-In Guide:" else "Panduan Masuk Asrama:",
            stubTextX,
            sy,
            paint
        )
        sy += 13f

        val guideSteps = if (isEn) {
            listOf(
                "1. Show this PDF ticket (digital or printed) to Wali Asuh.",
                "2. Present the QR code on arrival for instant attendance scan.",
                "3. Arrive within the listed visiting hours."
            )
        } else {
            listOf(
                "1. Tunjukkan e-tiket PDF ini (atau hasil print) ke Wali Asuh.",
                "2. Scan QR Code saat tiba untuk pencatatan daftar hadir resmi.",
                "3. Harap hadir sesuai rentang jam kunjungan yang tertera."
            )
        }
        val guidePaint = Paint(paint).apply {
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            textSize = 8.1f
        }
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 8.1f
        paint.color = slate600
        guideSteps.forEach { step ->
            wrapTextLines(step, guidePaint, stubMaxW, maxLines = 2).forEach { ln ->
                canvas.drawText(ln, stubTextX, sy, paint)
                sy += 11.5f
            }
            sy += 2f
        }

        val ticketBottom = maxOf(qrOuterRect.bottom + 24f, sy + 8f)

        // Outer Frame Border Tiket + Cutout Notches
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f
        paint.color = tealPrimary
        canvas.drawRoundRect(RectF(marginX, ticketTop, contentRight, ticketBottom), 12f, 12f, paint)

        val notchR = 9f
        paint.style = Paint.Style.FILL
        paint.color = Color.WHITE
        canvas.drawCircle(marginX, tearY, notchR, paint)
        canvas.drawCircle(contentRight, tearY, notchR, paint)
        paint.style = Paint.Style.STROKE
        paint.strokeWidth = 1.5f
        paint.color = tealPrimary
        canvas.drawArc(RectF(marginX - notchR, tearY - notchR, marginX + notchR, tearY + notchR), -90f, 180f, false, paint)
        canvas.drawArc(RectF(contentRight - notchR, tearY - notchR, contentRight + notchR, tearY + notchR), 90f, 180f, false, paint)
        paint.style = Paint.Style.FILL

        // 7. Footer Verifikasi Singkat (tetap muat di 1 halaman A4)
        val footerY = minOf(ticketBottom + 26f, pageHeight - 28f)
        paint.textAlign = Paint.Align.CENTER
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
        paint.textSize = 8f
        paint.color = slate600
        val schoolDisplay = schoolProfile.schoolName.ifBlank { "Wali Asuh Care" }
        canvas.drawText(
            if (isEn) {
                "Official Digital Visit Ticket issued by $schoolDisplay • Printed ${shortDateTimeFmt.format(Date())}"
            } else {
                "E-Tiket Kunjungan Resmi diterbitkan oleh $schoolDisplay • Dicetak ${shortDateTimeFmt.format(Date())}"
            },
            pageWidth / 2f,
            footerY,
            paint
        )
        paint.textAlign = Paint.Align.LEFT

        finishCanvas()
    }
}
