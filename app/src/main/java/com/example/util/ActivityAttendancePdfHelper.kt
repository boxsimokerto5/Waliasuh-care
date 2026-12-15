package com.example.util

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.data.model.ActivityAttendanceHelper
import com.example.data.model.ActivityAttendanceRecord
import com.example.data.model.ActivityAttendanceStatus
import com.example.data.model.ActivityCategory
import com.example.data.model.ActivityDailySummary
import com.example.data.model.ChildStudent
import com.example.data.model.SchoolProfile
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.AppLanguageManager
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ActivityAttendancePdfHelper {

    private const val UNIT_PRESENSI_KEGIATAN = "KOORDINATOR PRESENSI KEGIATAN SISWA"

    fun generateDailyActivityRecapPdf(
        context: Context,
        dateKey: String,
        summary: ActivityDailySummary,
        schoolProfile: SchoolProfile = SchoolProfile(),
        waliName: String = "Wali Asuh"
    ): File? {
        return try {
            val lang = AppLanguageManager.getLanguage(context)
            val isEn = lang == AppLanguage.ENGLISH
            val readableDate = ActivityAttendanceHelper.formatDateReadable(dateKey, isEn)

            val document = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            var pageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            var page = document.startPage(pageInfo)
            var canvas = page.canvas
            val paint = Paint().apply { isAntiAlias = true }

            var currentY = PdfReportGenerator.drawHeader(
                context = context,
                canvas = canvas,
                paint = paint,
                width = pageWidth,
                startY = 35f,
                schoolProfile = schoolProfile,
                unitTitle = UNIT_PRESENSI_KEGIATAN
            )

            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 12f
            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText(
                if (isEn) "DAILY STUDENT ACTIVITY ATTENDANCE RECAP" else "REKAPITULASI PRESENSI KEGIATAN HARIAN SISWA",
                pageWidth / 2f,
                currentY,
                paint
            )
            currentY += 13f
            paint.textSize = 9.5f
            paint.color = Color.rgb(15, 118, 110)
            canvas.drawText(
                "${if (isEn) "Activity Date" else "Tanggal Kegiatan"}: $readableDate",
                pageWidth / 2f,
                currentY,
                paint
            )
            paint.textAlign = Paint.Align.LEFT
            currentY += 16f

            // Daily Summary KPI Box
            val boxRect = RectF(35f, currentY, pageWidth - 35f, currentY + 58f)
            paint.color = Color.rgb(240, 253, 250)
            paint.style = Paint.Style.FILL
            canvas.drawRoundRect(boxRect, 6f, 6f, paint)
            paint.color = Color.rgb(15, 118, 110)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1f
            canvas.drawRoundRect(boxRect, 6f, 6f, paint)
            paint.style = Paint.Style.FILL

            var statY = currentY + 15f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 9.5f
            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText(
                if (isEn) "DAILY ATTENDANCE SUMMARY:" else "RINGKASAN PRESENSI KEGIATAN HARI INI:",
                45f,
                statY,
                paint
            )
            statY += 14f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 8.5f
            paint.color = Color.rgb(51, 65, 85)
            canvas.drawText(
                "• Total Tercatat: ${summary.totalCount} (${summary.categoriesHeld.size} Kegiatan)",
                45f,
                statY,
                paint
            )
            canvas.drawText("• Hadir: ${summary.hadirCount} (${summary.hadirPercent}%)", 320f, statY, paint)
            statY += 13f
            canvas.drawText(
                "• Izin: ${summary.izinCount}   |   Sakit: ${summary.sakitCount}   |   Alfa: ${summary.alfaCount}",
                45f,
                statY,
                paint
            )
            currentY += 72f

            if (summary.categoriesHeld.isEmpty()) {
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                paint.textSize = 9.5f
                paint.color = Color.rgb(100, 116, 139)
                canvas.drawText(
                    if (isEn) "No activity attendance records found for this date." else "Belum ada presensi kegiatan tercatat pada tanggal ini.",
                    40f,
                    currentY + 6f,
                    paint
                )
                currentY += 24f
            } else {
                for (catSum in summary.categoriesHeld) {
                    if (currentY > pageHeight - 150f) {
                        document.finishPage(page)
                        pageNumber++
                        pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                        page = document.startPage(pageInfo)
                        canvas = page.canvas
                        currentY = 40f
                    }
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    paint.textSize = 10f
                    paint.color = Color.rgb(15, 118, 110)
                    val sessionInfo = catSum.sessionTitles.firstOrNull()?.let { " — $it" }.orEmpty()
                    canvas.drawText(
                        "${catSum.categoryName}$sessionInfo (${catSum.hadirCount}/${catSum.totalCount} Hadir • ${catSum.hadirPercent}%)",
                        35f,
                        currentY,
                        paint
                    )
                    currentY += 4f
                    paint.color = Color.rgb(203, 213, 225)
                    paint.strokeWidth = 0.8f
                    canvas.drawLine(35f, currentY, pageWidth - 35f, currentY, paint)
                    currentY += 12f

                    for ((idx, rec) in catSum.records.withIndex()) {
                        if (currentY > pageHeight - 135f) {
                            document.finishPage(page)
                            pageNumber++
                            pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                            page = document.startPage(pageInfo)
                            canvas = page.canvas
                            currentY = 40f
                        }
                        val statusEnum = ActivityAttendanceStatus.fromCode(rec.status)
                        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                        paint.textSize = 8.4f
                        paint.color = Color.rgb(30, 41, 59)
                        val notePart = rec.notes.trim().takeIf { it.isNotBlank() }?.let { " • Catatan: ${it.take(36)}" }.orEmpty()
                        canvas.drawText(
                            "${idx + 1}. ${rec.studentName.take(32)} (${rec.studentClass.ifBlank { "-" }})",
                            42f,
                            currentY,
                            paint
                        )
                        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        paint.color = when (statusEnum) {
                            ActivityAttendanceStatus.HADIR -> Color.rgb(21, 128, 61)
                            ActivityAttendanceStatus.IZIN -> Color.rgb(2, 132, 199)
                            ActivityAttendanceStatus.SAKIT -> Color.rgb(180, 83, 9)
                            ActivityAttendanceStatus.ALFA -> Color.rgb(185, 28, 28)
                        }
                        canvas.drawText(
                            "${statusEnum.label(isEn)}$notePart",
                            335f,
                            currentY,
                            paint
                        )
                        currentY += 12.5f
                    }
                    currentY += 8f
                }
            }

            if (currentY > pageHeight - 140f) {
                document.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                page = document.startPage(pageInfo)
                canvas = page.canvas
                currentY = 40f
            }
            PdfReportGenerator.drawFooterSignatures(
                context = context,
                canvas = canvas,
                paint = paint,
                width = pageWidth,
                height = pageHeight,
                startY = currentY,
                waliName = waliName,
                schoolProfile = schoolProfile,
                signerRoleTitle = "Wali Asuh / Pembina Kegiatan"
            )
            document.finishPage(page)

            val outputDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val cleanDate = dateKey.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val file = File(outputDir, "Presensi_Kegiatan_$cleanDate.pdf")
            FileOutputStream(file).use { document.writeTo(it) }
            document.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun generateMonthlyActivityRecapPdf(
        context: Context,
        monthKey: String,
        records: List<ActivityAttendanceRecord>,
        students: List<ChildStudent>,
        categories: List<ActivityCategory>,
        schoolProfile: SchoolProfile = SchoolProfile(),
        waliName: String = "Wali Asuh"
    ): File? {
        return try {
            val lang = AppLanguageManager.getLanguage(context)
            val isEn = lang == AppLanguage.ENGLISH
            val monthTitle = ActivityAttendanceHelper.formatMonthTitle(monthKey, isEn)
            val monthRecords = records.filter { !it.isDeleted && it.dateKey.startsWith("$monthKey-") }
            val hadirCount = monthRecords.count { ActivityAttendanceStatus.fromCode(it.status) == ActivityAttendanceStatus.HADIR }
            val izinCount = monthRecords.count { ActivityAttendanceStatus.fromCode(it.status) == ActivityAttendanceStatus.IZIN }
            val sakitCount = monthRecords.count { ActivityAttendanceStatus.fromCode(it.status) == ActivityAttendanceStatus.SAKIT }
            val alfaCount = monthRecords.count { ActivityAttendanceStatus.fromCode(it.status) == ActivityAttendanceStatus.ALFA }
            val pct = if (monthRecords.isEmpty()) 0 else ((hadirCount * 100.0) / monthRecords.size).toInt()
            val activeDays = monthRecords.map { it.dateKey }.distinct().size
            val leaderboard = ActivityAttendanceHelper.computeMonthlyLeaderboard(students, records, monthKey)

            val document = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            var pageNumber = 1
            var pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
            var page = document.startPage(pageInfo)
            var canvas = page.canvas
            val paint = Paint().apply { isAntiAlias = true }

            var currentY = PdfReportGenerator.drawHeader(
                context = context,
                canvas = canvas,
                paint = paint,
                width = pageWidth,
                startY = 35f,
                schoolProfile = schoolProfile,
                unitTitle = UNIT_PRESENSI_KEGIATAN
            )

            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 12f
            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText(
                if (isEn) "MONTHLY ACTIVITY ATTENDANCE REPORT" else "LAPORAN BULANAN PRESENSI KEGIATAN SISWA",
                pageWidth / 2f,
                currentY,
                paint
            )
            currentY += 13f
            paint.textSize = 9.5f
            paint.color = Color.rgb(29, 78, 216)
            val printedStr = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date())
            canvas.drawText(
                "${if (isEn) "Month" else "Periode"}: $monthTitle  •  ${if (isEn) "Printed" else "Dicetak"}: $printedStr",
                pageWidth / 2f,
                currentY,
                paint
            )
            paint.textAlign = Paint.Align.LEFT
            currentY += 16f

            // Monthly KPI Box
            val boxRect = RectF(35f, currentY, pageWidth - 35f, currentY + 62f)
            paint.color = Color.rgb(239, 246, 255)
            paint.style = Paint.Style.FILL
            canvas.drawRoundRect(boxRect, 6f, 6f, paint)
            paint.color = Color.rgb(29, 78, 216)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1f
            canvas.drawRoundRect(boxRect, 6f, 6f, paint)
            paint.style = Paint.Style.FILL

            var statY = currentY + 15f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 9.5f
            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText(
                if (isEn) "MONTHLY EXECUTIVE SUMMARY:" else "RINGKASAN EKSEKUTIF BULAN $monthTitle:".uppercase(Locale.ROOT),
                45f,
                statY,
                paint
            )
            statY += 14f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 8.5f
            paint.color = Color.rgb(51, 65, 85)
            canvas.drawText("• Hari Kegiatan Aktif: $activeDays Hari (${categories.count { !it.isDeleted && it.isActive }} Kategori)", 45f, statY, paint)
            canvas.drawText("• Total Presensi: ${monthRecords.size} ($pct% Hadir)", 335f, statY, paint)
            statY += 13f
            canvas.drawText("• Hadir: $hadirCount  |  Izin: $izinCount  |  Sakit: $sakitCount  |  Alfa: $alfaCount", 45f, statY, paint)
            currentY += 76f

            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 10f
            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText(
                if (isEn) "STUDENT ATTENDANCE BREAKDOWN (${leaderboard.size} Students):" else "REKAP KEHADIRAN PER ANAK ASUH (${leaderboard.size} Siswa):",
                35f,
                currentY,
                paint
            )
            currentY += 14f

            if (leaderboard.isEmpty()) {
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                paint.textSize = 9f
                paint.color = Color.rgb(100, 116, 139)
                canvas.drawText(
                    if (isEn) "No attendance records logged in this month." else "Belum ada catatan presensi kegiatan di bulan ini.",
                    40f,
                    currentY + 6f,
                    paint
                )
                currentY += 22f
            } else {
                for ((idx, item) in leaderboard.withIndex()) {
                    if (currentY > pageHeight - 135f) {
                        document.finishPage(page)
                        pageNumber++
                        pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                        page = document.startPage(pageInfo)
                        canvas = page.canvas
                        currentY = 40f
                    }
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    paint.textSize = 8.5f
                    paint.color = Color.rgb(15, 23, 42)
                    canvas.drawText(
                        "${idx + 1}. ${item.student.name.take(30)} (${item.student.classGrade.ifBlank { "-" }})",
                        40f,
                        currentY,
                        paint
                    )
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    paint.textSize = 8.3f
                    paint.color = if (item.alfaCount > 0) Color.rgb(185, 28, 28) else Color.rgb(21, 128, 61)
                    canvas.drawText(
                        "${item.attendancePercent}% Hadir • H:${item.hadirCount} I:${item.izinCount} S:${item.sakitCount} A:${item.alfaCount} (Total ${item.totalLogged})",
                        285f,
                        currentY,
                        paint
                    )
                    currentY += 13f
                }
            }

            if (currentY > pageHeight - 140f) {
                document.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                page = document.startPage(pageInfo)
                canvas = page.canvas
                currentY = 40f
            }
            PdfReportGenerator.drawFooterSignatures(
                context = context,
                canvas = canvas,
                paint = paint,
                width = pageWidth,
                height = pageHeight,
                startY = currentY,
                waliName = waliName,
                schoolProfile = schoolProfile,
                signerRoleTitle = "Wali Asuh / Admin Sekolah"
            )
            document.finishPage(page)

            val outputDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val cleanMonth = monthKey.replace(Regex("[^a-zA-Z0-9_-]"), "_")
            val file = File(outputDir, "Rekap_Bulanan_Kegiatan_$cleanMonth.pdf")
            FileOutputStream(file).use { document.writeTo(it) }
            document.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun buildDailyWhatsappSummary(
        dateKey: String,
        schoolName: String,
        summary: ActivityDailySummary,
        isEn: Boolean
    ): String {
        val dateLabel = ActivityAttendanceHelper.formatDateReadable(dateKey, isEn)
        val header = if (isEn) {
            "*ACTIVITY ATTENDANCE RECAP*\nSchool: ${schoolName.ifBlank { "Sekolah Rakyat" }}\nDate: $dateLabel"
        } else {
            "*REKAP PRESENSI KEGIATAN SISWA*\nSekolah: ${schoolName.ifBlank { "Sekolah Rakyat" }}\nTanggal: $dateLabel"
        }
        if (summary.totalCount == 0) {
            return "$header\n\n" + if (isEn) "No activities recorded on this date." else "Belum ada presensi kegiatan tercatat pada tanggal ini."
        }
        val sb = StringBuilder(header)
        sb.append("\n\n")
        sb.append(
            if (isEn) {
                "Total: ${summary.totalCount} | Present: ${summary.hadirCount} (${summary.hadirPercent}%) | Excused: ${summary.izinCount} | Sick: ${summary.sakitCount} | Absent: ${summary.alfaCount}"
            } else {
                "Total: ${summary.totalCount} | Hadir: ${summary.hadirCount} (${summary.hadirPercent}%) | Izin: ${summary.izinCount} | Sakit: ${summary.sakitCount} | Alfa: ${summary.alfaCount}"
            }
        )
        summary.categoriesHeld.forEach { cat ->
            val session = cat.sessionTitles.firstOrNull()?.let { " ($it)" }.orEmpty()
            sb.append("\n\n*• ${cat.categoryName}$session*")
            sb.append("\n  H:${cat.hadirCount} | I:${cat.izinCount} | S:${cat.sakitCount} | A:${cat.alfaCount} (${cat.hadirPercent}%)")
            val nonHadir = cat.records.filter {
                ActivityAttendanceStatus.fromCode(it.status) != ActivityAttendanceStatus.HADIR
            }
            if (nonHadir.isNotEmpty()) {
                nonHadir.take(15).forEach { rec ->
                    val stLbl = ActivityAttendanceStatus.fromCode(rec.status).label(isEn)
                    val note = rec.notes.trim().takeIf { it.isNotBlank() }?.let { " - $it" }.orEmpty()
                    sb.append("\n  - ${rec.studentName} (${rec.studentClass.ifBlank { "-" }}): *$stLbl*$note")
                }
            }
        }
        return sb.toString()
    }
}
