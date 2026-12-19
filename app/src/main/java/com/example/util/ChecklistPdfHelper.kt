package com.example.util

import android.content.Context
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import com.example.data.model.ChecklistHelper
import com.example.data.model.ChecklistRecord
import com.example.data.model.ChecklistSession
import com.example.data.model.ChildStudent
import com.example.data.model.SchoolProfile
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.AppLanguageManager
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object ChecklistPdfHelper {

    private const val UNIT_TITLE = "KOORDINATOR CHECKLIST & KEGIATAN SEKOLAH"

    fun generateSessionRecapPdf(
        context: Context,
        session: ChecklistSession,
        students: List<ChildStudent>,
        records: List<ChecklistRecord>,
        schoolProfile: SchoolProfile = SchoolProfile(),
        printerName: String = "Wali Asuh"
    ): File? {
        return try {
            val isEn = AppLanguageManager.getLanguage(context) == AppLanguage.ENGLISH
            val rows = ChecklistHelper.buildRowsForSession(students, session, records)
            val stats = ChecklistHelper.computeSessionStats(students, session, records)
            val jenjangLabel = ChecklistHelper.formatJenjangLabel(session.targetJenjang, isEn)
            val statusLabel = if (session.isActive) {
                if (isEn) "ACTIVE" else "AKTIF"
            } else {
                if (isEn) "HISTORY (CLOSED)" else "HISTORI (NONAKTIF)"
            }
            val pct = if (stats.totalStudents > 0) {
                ((stats.checkedCount * 100f) / stats.totalStudents).toInt()
            } else 0

            val document = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val marginX = 32f
            val tableWidth = pageWidth - (marginX * 2f)
            val bottomLimit = pageHeight - 58f

            var pageNumber = 1
            var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
            var canvas = page.canvas
            val paint = Paint().apply { isAntiAlias = true }

            var currentY = PdfReportGenerator.drawHeader(
                context = context,
                canvas = canvas,
                paint = paint,
                width = pageWidth,
                startY = 34f,
                schoolProfile = schoolProfile,
                unitTitle = UNIT_TITLE
            )

            // Title block
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 12f
            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText(
                if (isEn) "CHECKLIST SESSION RECAP REPORT" else "LAPORAN REKAP SESI CHECKLIST",
                pageWidth / 2f,
                currentY,
                paint
            )
            currentY += 14f

            paint.textSize = 11f
            paint.color = Color.rgb(15, 118, 110)
            canvas.drawText(session.title.uppercase(Locale.getDefault()), pageWidth / 2f, currentY, paint)
            currentY += 12f

            paint.typeface = Typeface.DEFAULT
            paint.textSize = 8.5f
            paint.color = Color.rgb(71, 85, 105)
            val metaLine = if (isEn) {
                "Level: $jenjangLabel  •  Status: $statusLabel  •  Date: ${ChecklistHelper.formatDate(session.sessionDate, true)}"
            } else {
                "Jenjang: $jenjangLabel  •  Status: $statusLabel  •  Tanggal: ${ChecklistHelper.formatDate(session.sessionDate, false)}"
            }
            canvas.drawText(metaLine, pageWidth / 2f, currentY, paint)
            currentY += 10f

            if (session.description.isNotBlank()) {
                val descShort = session.description.take(96)
                canvas.drawText(descShort, pageWidth / 2f, currentY, paint)
                currentY += 12f
            } else {
                currentY += 6f
            }
            paint.textAlign = Paint.Align.LEFT

            // KPI Summary Strip
            val cardGap = 8f
            val cardWidth = (tableWidth - cardGap * 3f) / 4f
            val kpiItems = listOf(
                Triple(if (isEn) "TOTAL" else "TOTAL SISWA", "${stats.totalStudents}", Color.rgb(15, 23, 42)),
                Triple(if (isEn) "CHECKED" else "SUDAH DICENTANG", "${stats.checkedCount}", Color.rgb(5, 150, 105)),
                Triple(if (isEn) "PENDING" else "BELUM DICENTANG", "${stats.uncheckedCount}", Color.rgb(217, 119, 6)),
                Triple(if (isEn) "PROGRESS" else "PERSENTASE", "$pct%", Color.rgb(2, 132, 199))
            )
            kpiItems.forEachIndexed { idx, (label, value, accent) ->
                val left = marginX + idx * (cardWidth + cardGap)
                val rect = RectF(left, currentY, left + cardWidth, currentY + 38f)
                paint.style = Paint.Style.FILL
                paint.color = Color.rgb(248, 250, 252)
                canvas.drawRoundRect(rect, 6f, 6f, paint)
                paint.style = Paint.Style.STROKE
                paint.strokeWidth = 0.8f
                paint.color = Color.rgb(203, 213, 225)
                canvas.drawRoundRect(rect, 6f, 6f, paint)
                paint.style = Paint.Style.FILL

                paint.textAlign = Paint.Align.CENTER
                paint.textSize = 6.5f
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.color = Color.rgb(100, 116, 139)
                canvas.drawText(label, left + cardWidth / 2f, currentY + 13f, paint)

                paint.textSize = 12.5f
                paint.color = accent
                canvas.drawText(value, left + cardWidth / 2f, currentY + 30f, paint)
            }
            paint.textAlign = Paint.Align.LEFT
            currentY += 48f

            // Table column definitions (sum = 531f)
            val colNo = 24f
            val colName = 152f
            val colClass = 74f
            val colStatus = 68f
            val colActor = 127f
            val colTime = tableWidth - (colNo + colName + colClass + colStatus + colActor)

            fun drawTableHeader(y: Float): Float {
                val rect = RectF(marginX, y, marginX + tableWidth, y + 20f)
                paint.color = Color.rgb(15, 118, 110)
                paint.style = Paint.Style.FILL
                canvas.drawRoundRect(rect, 4f, 4f, paint)

                paint.color = Color.WHITE
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                paint.textSize = 7.5f
                var x = marginX + 4f
                canvas.drawText("No", x, y + 13f, paint); x += colNo
                canvas.drawText(if (isEn) "Student Name / NIS" else "Nama Siswa / NIS", x, y + 13f, paint); x += colName
                canvas.drawText(if (isEn) "Class / Level" else "Kelas / Jenjang", x, y + 13f, paint); x += colClass
                canvas.drawText("Status", x, y + 13f, paint); x += colStatus
                canvas.drawText(if (isEn) "Last Marked By" else "Pencatat Terakhir", x, y + 13f, paint); x += colActor
                canvas.drawText(if (isEn) "Updated" else "Waktu", x, y + 13f, paint)
                return y + 20f
            }

            fun startNewPage() {
                // Footer on previous page
                paint.textSize = 7f
                paint.color = Color.rgb(148, 163, 184)
                paint.typeface = Typeface.DEFAULT
                canvas.drawText(
                    "Waliasuh Care • ${session.title} • Hal $pageNumber",
                    marginX,
                    pageHeight - 22f,
                    paint
                )
                document.finishPage(page)
                pageNumber++
                page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create())
                canvas = page.canvas
                currentY = 34f
                currentY = drawTableHeader(currentY)
            }

            currentY = drawTableHeader(currentY)

            if (rows.isEmpty()) {
                currentY += 24f
                paint.textAlign = Paint.Align.CENTER
                paint.typeface = Typeface.DEFAULT
                paint.textSize = 9f
                paint.color = Color.rgb(100, 116, 139)
                canvas.drawText(
                    if (isEn) "No students found for this level." else "Belum ada siswa pada jenjang ini.",
                    pageWidth / 2f,
                    currentY,
                    paint
                )
                paint.textAlign = Paint.Align.LEFT
            } else {
                rows.forEachIndexed { idx, row ->
                    val rowHeight = 25f
                    if (currentY + rowHeight > bottomLimit) {
                        startNewPage()
                    }
                    if (idx % 2 == 1) {
                        paint.color = Color.rgb(248, 250, 252)
                        paint.style = Paint.Style.FILL
                        canvas.drawRect(marginX, currentY, marginX + tableWidth, currentY + rowHeight, paint)
                    }
                    paint.color = Color.rgb(226, 232, 240)
                    paint.strokeWidth = 0.5f
                    canvas.drawLine(marginX, currentY + rowHeight, marginX + tableWidth, currentY + rowHeight, paint)

                    var x = marginX + 4f
                    paint.typeface = Typeface.DEFAULT
                    paint.textSize = 7.5f
                    paint.color = Color.rgb(71, 85, 105)
                    canvas.drawText("${idx + 1}", x, currentY + 15f, paint)
                    x += colNo

                    // Name & NIS
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    paint.textSize = 7.6f
                    paint.color = Color.rgb(15, 23, 42)
                    canvas.drawText(truncateText(row.studentName, 29), x, currentY + 11f, paint)
                    paint.typeface = Typeface.DEFAULT
                    paint.textSize = 6.5f
                    paint.color = Color.rgb(100, 116, 139)
                    val nisDorm = buildList {
                        if (row.studentNis.isNotBlank()) add("NIS: ${row.studentNis}")
                        if (row.studentDorm.isNotBlank()) add(row.studentDorm)
                    }.joinToString(" • ").ifBlank { "-" }
                    canvas.drawText(truncateText(nisDorm, 32), x, currentY + 20f, paint)
                    x += colName

                    // Class & Jenjang
                    paint.textSize = 7.2f
                    paint.color = Color.rgb(30, 41, 59)
                    canvas.drawText(truncateText(row.studentClass.ifBlank { "-" }, 14), x, currentY + 11f, paint)
                    paint.textSize = 6.4f
                    paint.color = Color.rgb(100, 116, 139)
                    canvas.drawText(row.studentJenjang.ifBlank { "-" }, x, currentY + 20f, paint)
                    x += colClass

                    // Status
                    val badgeText = if (row.isChecked) {
                        if (isEn) "CHECKED" else "SUDAH"
                    } else {
                        if (row.lastActorName.isNotBlank() || row.lastActorId.isNotBlank()) {
                            if (isEn) "UNCHECKED" else "BATAL"
                        } else {
                            if (isEn) "PENDING" else "BELUM"
                        }
                    }
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    paint.textSize = 7f
                    paint.color = when {
                        row.isChecked -> Color.rgb(5, 150, 105)
                        row.lastActorName.isNotBlank() || row.lastActorId.isNotBlank() -> Color.rgb(220, 38, 38)
                        else -> Color.rgb(180, 83, 9)
                    }
                    canvas.drawText(badgeText, x, currentY + 15f, paint)
                    x += colStatus

                    // Actor Name & ID
                    paint.typeface = Typeface.DEFAULT
                    paint.textSize = 7.1f
                    paint.color = Color.rgb(30, 41, 59)
                    val actorName = row.lastActorName.ifBlank { "-" }
                    canvas.drawText(truncateText(actorName, 24), x, currentY + 11f, paint)
                    if (row.lastActorId.isNotBlank()) {
                        paint.textSize = 6.2f
                        paint.color = Color.rgb(100, 116, 139)
                        canvas.drawText("ID: ${truncateText(row.lastActorId, 20)}", x, currentY + 20f, paint)
                    }
                    x += colActor

                    // Timestamp
                    paint.textSize = 6.7f
                    paint.color = Color.rgb(71, 85, 105)
                    canvas.drawText(
                        ChecklistHelper.formatDateTime(row.lastActionAt, isEn),
                        x,
                        currentY + 15f,
                        paint
                    )

                    currentY += rowHeight
                }
            }

            // Signature block
            if (currentY + 64f > bottomLimit) {
                startNewPage()
            }
            currentY += 18f
            val printedAt = SimpleDateFormat("dd MMM yyyy, HH:mm", if (isEn) Locale.ENGLISH else Locale("id", "ID")).format(Date())
            paint.typeface = Typeface.DEFAULT
            paint.textSize = 7.5f
            paint.color = Color.rgb(71, 85, 105)
            canvas.drawText(
                if (isEn) "Created by: ${session.createdBy} (${session.createdById.ifBlank { "-" }})"
                else "Dibuat oleh: ${session.createdBy} (${session.createdById.ifBlank { "-" }})",
                marginX,
                currentY,
                paint
            )
            currentY += 12f
            canvas.drawText(
                if (isEn) "Printed by: $printerName • $printedAt"
                else "Dicetak oleh: $printerName • $printedAt",
                marginX,
                currentY,
                paint
            )

            // Final page footer
            paint.textSize = 7f
            paint.color = Color.rgb(148, 163, 184)
            canvas.drawText(
                "Waliasuh Care • ${session.title} • Hal $pageNumber",
                marginX,
                pageHeight - 22f,
                paint
            )

            document.finishPage(page)

            val outDir = File(context.cacheDir, "reports").apply { mkdirs() }
            val safeName = session.title
                .replace(Regex("[^a-zA-Z0-9_-]+"), "_")
                .trim('_')
                .ifBlank { "checklist" }
            val outFile = File(outDir, "rekap_checklist_${safeName}_${System.currentTimeMillis()}.pdf")
            FileOutputStream(outFile).use { fos ->
                document.writeTo(fos)
            }
            document.close()
            outFile
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun truncateText(raw: String, maxLen: Int): String {
        val clean = raw.trim()
        return if (clean.length <= maxLen) clean else clean.take((maxLen - 1).coerceAtLeast(1)) + "…"
    }
}
