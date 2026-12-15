package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.R
import com.example.data.model.ChildStudent
import com.example.data.model.CumulativeThresholdBand
import com.example.data.model.PedomanPelanggaranCatalog
import com.example.data.model.PedomanRiskCategory
import com.example.data.model.PelanggaranHelper
import com.example.data.model.PelanggaranRecord
import com.example.data.model.PelanggaranRuleSpec
import com.example.data.model.SchoolProfile
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.AppLanguageManager
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

object PelanggaranPdfHelper {

    private const val UNIT_SATGAS_PELANGGARAN = "SATGAS PENANGANAN PELANGGARAN & DISIPLIN POSITIF"

    fun generatePelanggaranRecapPdf(
        context: Context,
        records: List<PelanggaranRecord>,
        students: List<ChildStudent>,
        waliName: String = "Wali Asuh",
        schoolProfile: SchoolProfile = SchoolProfile()
    ): File? {
        return try {
            val lang = AppLanguageManager.getLanguage(context)
            val isEn = lang == AppLanguage.ENGLISH
            val activeRecords = records.filter { !it.isDeleted }
                .sortedByDescending { it.incidentDate.takeIf { d -> d > 0L } ?: it.createdAt }
            val stats = PelanggaranHelper.computeSchoolStats(activeRecords)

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
                unitTitle = UNIT_SATGAS_PELANGGARAN
            )

            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 12f
            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText(
                if (isEn) "SCHOOL STUDENT CONDUCT & VIOLATION RECAP" else "REKAPITULASI CATATAN PELANGGARAN & PEMBINAAN SISWA",
                pageWidth / 2f,
                currentY,
                paint
            )
            currentY += 13f
            paint.textSize = 9.5f
            paint.color = Color.rgb(185, 28, 28)
            val dateStr = SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date())
            canvas.drawText(
                "${if (isEn) "Printed" else "Dicetak"}: $dateStr • ${students.size} ${if (isEn) "Students" else "Siswa"}",
                pageWidth / 2f,
                currentY,
                paint
            )
            paint.textAlign = Paint.Align.LEFT
            currentY += 16f

            // Executive KPI Box
            val boxRect = RectF(35f, currentY, pageWidth - 35f, currentY + 78f)
            paint.color = Color.rgb(254, 242, 242)
            paint.style = Paint.Style.FILL
            canvas.drawRoundRect(boxRect, 6f, 6f, paint)
            paint.color = Color.rgb(185, 28, 28)
            paint.style = Paint.Style.STROKE
            paint.strokeWidth = 1f
            canvas.drawRoundRect(boxRect, 6f, 6f, paint)
            paint.style = Paint.Style.FILL

            var statY = currentY + 15f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 9.5f
            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText(
                if (isEn) "EXECUTIVE SUMMARY:" else "RINGKASAN EKSEKUTIF SEKOLAH:",
                45f,
                statY,
                paint
            )
            statY += 14f
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 8.5f
            paint.color = Color.rgb(51, 65, 85)
            canvas.drawText("• Total Kasus: ${stats.totalCases}", 45f, statY, paint)
            canvas.drawText("• Kasus Aktif: ${stats.activeCases}", 195f, statY, paint)
            canvas.drawText("• Lewat SLA: ${stats.overdueSlaCount}", 345f, statY, paint)
            statY += 13f
            canvas.drawText("• Ringan: ${stats.ringanCount} | Sedang: ${stats.sedangCount} | Berat: ${stats.beratCount}", 45f, statY, paint)
            canvas.drawText("• Eskalasi Satgas Pusat: ${stats.escalatedCount}", 345f, statY, paint)
            statY += 13f
            canvas.drawText("• Kebaikan / Reward: ${stats.rewardRecordsCount}x (Pengurangan -${stats.totalRewardPointsAwarded} Poin)", 45f, statY, paint)

            currentY += 92f

            // Top student points & appreciation list
            val studentSummaries = students.map { PelanggaranHelper.computeStudentSummary(activeRecords, it) }
                .filter { it.totalPoints > 0 || it.appreciationPoints > 0 }
                .sortedWith(
                    compareByDescending<com.example.data.model.StudentDisciplineSummary> { it.totalPoints }
                        .thenByDescending { it.appreciationPoints }
                )

            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 10f
            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText(
                if (isEn) "STUDENTS WITH CUMULATIVE CONDUCT POINTS (${studentSummaries.size}):" else "REKAP AKUMULASI POIN PER ANAK ASUH (${studentSummaries.size} Siswa):",
                35f,
                currentY,
                paint
            )
            currentY += 14f

            if (studentSummaries.isEmpty()) {
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                paint.textSize = 9f
                paint.color = Color.rgb(100, 116, 139)
                canvas.drawText(
                    if (isEn) "No violation points recorded (Clean record)." else "Belum ada poin pelanggaran tercatat (Kondisi Kondusif).",
                    40f,
                    currentY + 6f,
                    paint
                )
                currentY += 22f
            } else {
                for ((idx, sum) in studentSummaries.take(20).withIndex()) {
                    if (currentY > pageHeight - 135f) {
                        document.finishPage(page)
                        pageNumber++
                        pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                        page = document.startPage(pageInfo)
                        canvas = page.canvas
                        currentY = 40f
                    }
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    paint.textSize = 8.8f
                    paint.color = Color.rgb(15, 23, 42)
                    canvas.drawText(
                        "${idx + 1}. ${sum.student.name} (${sum.student.classGrade.ifBlank { "-" }})",
                        40f,
                        currentY,
                        paint
                    )
                    paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    paint.textSize = 8.2f
                    paint.color = Color.rgb(71, 85, 105)
                    val apprSuffix = if (sum.appreciationPoints > 0) " • Apresiasi +${sum.appreciationPoints}" else ""
                    canvas.drawText(
                        "${sum.totalPoints} Poin • ${sum.thresholdBand.titleId} • ${sum.ringanCount}R/${sum.sedangCount}S/${sum.beratCount}B$apprSuffix",
                        260f,
                        currentY,
                        paint
                    )
                    currentY += 13f
                }
                currentY += 8f
            }

            // Case Log (masking confidential cases)
            if (currentY > pageHeight - 160f) {
                document.finishPage(page)
                pageNumber++
                pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                page = document.startPage(pageInfo)
                canvas = page.canvas
                currentY = 40f
            }
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 10f
            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText(
                if (isEn) "RECENT INCIDENT LOG (${activeRecords.size} Cases):" else "DAFTAR KASUS TERCATAT (${activeRecords.size} Kasus):",
                35f,
                currentY,
                paint
            )
            currentY += 14f

            for ((idx, rec) in activeRecords.take(35).withIndex()) {
                if (currentY > pageHeight - 130f) {
                    document.finishPage(page)
                    pageNumber++
                    pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNumber).create()
                    page = document.startPage(pageInfo)
                    canvas = page.canvas
                    currentY = 40f
                }
                val isConf = PelanggaranHelper.isRecordConfidential(rec)
                val cat = PedomanRiskCategory.fromCode(rec.riskCategory)
                val ptsPrefix = if (cat.isReward) "-" else "+"
                val dateLbl = DateUtils.formatShortDate(rec.incidentDate.takeIf { it > 0L } ?: rec.createdAt)
                val summaryLine = if (isConf) {
                    "${idx + 1}. [$dateLbl] ${rec.studentName} • ${rec.ruleCode} (${cat.labelId}, $ptsPrefix${rec.points}p) — [KASUS SENSITIF TERPROTEKSI]"
                } else {
                    "${idx + 1}. [$dateLbl] ${rec.studentName} • ${rec.ruleCode} (${cat.labelId}, $ptsPrefix${rec.points}p) — ${rec.title.take(58)}"
                }
                paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                paint.textSize = 8.2f
                paint.color = Color.rgb(30, 41, 59)
                canvas.drawText(summaryLine, 40f, currentY, paint)
                currentY += 13f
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
                signerRoleTitle = "Ketua Satgas SR / Wali Asuh"
            )
            document.finishPage(page)

            val outputDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(Date())
            val file = File(outputDir, "Rekap_Pelanggaran_Sekolah_$stamp.pdf")
            FileOutputStream(file).use { document.writeTo(it) }
            document.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    fun generateBeritaAcaraPelanggaranPdf(
        context: Context,
        record: PelanggaranRecord,
        cumulativePoints: Int,
        thresholdBand: CumulativeThresholdBand,
        reporterName: String = record.reportedByName,
        schoolProfile: SchoolProfile = SchoolProfile(),
        ruleSpecs: List<PelanggaranRuleSpec> = PedomanPelanggaranCatalog.RULES
    ): File? {
        return try {
            val lang = AppLanguageManager.getLanguage(context)
            val localizedContext = AppLanguageManager.createLocalizedContext(context, lang)
            val isEn = lang == AppLanguage.ENGLISH
            val cat = PedomanRiskCategory.fromCode(record.riskCategory)
            val ruleSpec = ruleSpecs.firstOrNull { it.code.equals(record.ruleCode, ignoreCase = true) }
                ?: PedomanPelanggaranCatalog.findRule(record.ruleCode)
            val isConf = PelanggaranHelper.isRecordConfidential(record)

            val document = PdfDocument()
            val pageWidth = 595
            val pageHeight = 842
            val pageInfo = PdfDocument.PageInfo.Builder(pageWidth, pageHeight, 1).create()
            val page = document.startPage(pageInfo)
            val canvas = page.canvas
            val paint = Paint().apply { isAntiAlias = true }

            var y = PdfReportGenerator.drawHeader(
                context = context,
                canvas = canvas,
                paint = paint,
                width = pageWidth,
                startY = 35f,
                schoolProfile = schoolProfile,
                unitTitle = UNIT_SATGAS_PELANGGARAN
            )

            // Judul Berita Acara
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.textSize = 11.5f
            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText(
                if (isEn) "OFFICIAL INCIDENT & INITIAL HANDLING REPORT" else "BERITA ACARA PENANGANAN AWAL & ESKALASI KASUS",
                pageWidth / 2f,
                y,
                paint
            )
            y += 12f
            paint.textSize = 8.8f
            paint.color = Color.rgb(185, 28, 28)
            val docNo = "BA-${record.ruleCode}-${record.id.toString().takeLast(6)}"
            canvas.drawText("Nomor Dokumen: $docNo${if (isConf) "  •  DOKUMEN RAHASIA" else ""}", pageWidth / 2f, y, paint)
            paint.textAlign = Paint.Align.LEFT
            y += 16f

            // A. Identitas Anak & Kejadian
            y = drawSectionHeading(canvas, paint, "A. IDENTITAS PESERTA DIDIK & KEJADIAN", y)
            y = drawKeyValueRow(canvas, paint, "Nama Lengkap Siswa", record.studentName, y)
            y = drawKeyValueRow(canvas, paint, "NIS / Kelas / Asrama", "${record.studentNis.ifBlank { "-" }} • ${record.studentClass.ifBlank { "-" }} • ${record.studentDorm.ifBlank { "-" }}", y)
            val incidentDateStr = SimpleDateFormat("dd MMMM yyyy HH:mm", Locale("id", "ID")).format(Date(record.incidentDate.takeIf { it > 0L } ?: record.createdAt))
            y = drawKeyValueRow(canvas, paint, "Waktu & Lokasi Kejadian", "$incidentDateStr WIB • ${record.location.ifBlank { "-" }}", y)
            y = drawKeyValueRow(canvas, paint, "Pelapor / Wali Asuh", reporterName.ifBlank { record.reportedByName }, y)
            if (record.witnesses.isNotBlank() && !isConf) {
                y = drawKeyValueRow(canvas, paint, "Saksi Terkait", record.witnesses, y)
            }
            y += 8f

            // B. Klasifikasi Pedoman Pasal & Ambang Akumulasi
            y = drawSectionHeading(canvas, paint, "B. KLASIFIKASI PEDOMAN ${ruleSpecs.size} PASAL & AKUMULASI POIN", y)
            y = drawKeyValueRow(canvas, paint, "Kode & Kategori Pasal", "${record.ruleCode} (${cat.labelId} • +${record.points} Poin)", y)
            y = drawKeyValueRow(canvas, paint, "Batas Waktu (SLA)", if (record.verbalWarningOrder in 1..3 && cat == PedomanRiskCategory.RINGAN) "Teguran Lisan ke-${record.verbalWarningOrder}/3" else cat.slaLabelId, y)
            y = drawKeyValueRow(canvas, paint, "Akumulasi Poin Anak", "$cumulativePoints Poin — ${thresholdBand.titleId} (${thresholdBand.pointRangeLabel})", y)
            y = drawKeyValueRow(canvas, paint, "Status Kasus & Eskalasi", "${PelanggaranHelper.statusLabel(record.followUpStatus, false)}${if (record.escalatedToSatgasPusat) " • ESKALASI SATGAS PUSAT" else ""}", y)
            y += 8f

            // C. Uraian Pasal & Kronologi Kejadian
            y = drawSectionHeading(canvas, paint, "C. URAIAN PELANGGARAN & KRONOLOGI", y)
            y = drawWrappedParagraph(canvas, "Pasal Acuan: ${ruleSpec?.description ?: record.title}", y, 38f, pageWidth - 76f, bold = true)
            y += 4f
            val chronoText = if (isConf) {
                "Kasus ditandai RAHASIA sesuai mandat perlindungan anak (${record.ruleCode}). Detail kronologi tersimpan terbatas di sistem untuk Satgas SR / Konselor / Pimpinan Sekolah."
            } else {
                "Kronologi: ${record.chronology.ifBlank { record.title }}"
            }
            y = drawWrappedParagraph(canvas, chronoText, y, 38f, pageWidth - 76f, bold = false)
            y += 8f

            // D. Penanganan Awal & Tindak Lanjut
            y = drawSectionHeading(canvas, paint, "D. PENANGANAN AWAL & RENCANA PEMBINAAN", y)
            y = drawWrappedParagraph(canvas, "Penanganan Awal: ${record.initialHandlingNote.ifBlank { ruleSpec?.initialHandling ?: "-" }}", y, 38f, pageWidth - 76f, bold = false)
            if (record.followUpActions.isNotBlank()) {
                y += 3f
                y = drawWrappedParagraph(canvas, "Tindak Lanjut / Sanksi: ${record.followUpActions}", y, 38f, pageWidth - 76f, bold = false)
            }
            y += 3f
            y = drawKeyValueRow(
                canvas,
                paint,
                "Koordinasi Orang Tua & Konseling",
                "Ortu Dihubungi: ${if (record.parentNotified) "Sudah" else "Belum"} • Taut Konseling: ${if (record.linkedKonselingId > 0L) "Sudah Ditautkan" else "Belum"}",
                y
            )
            y += 14f

            // E. Blok Tanda Tangan Ganda (Pelapor / Ketua Satgas SR & Kepala Sekolah)
            val sigY = y.coerceAtMost(pageHeight - 138f)
            val datePattern = if (isEn) "MMMM d, yyyy" else "d MMMM yyyy"
            val todayDate = SimpleDateFormat(datePattern, lang.locale).format(Date())
            val cityLabel = schoolProfile.city.trim().ifBlank { "Indonesia" }

            // Kiri: Kepala Sekolah Rakyat
            paint.textAlign = Paint.Align.LEFT
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.textSize = 8.5f
            paint.color = Color.rgb(71, 85, 105)
            canvas.drawText("Mengetahui,", 40f, sigY, paint)
            canvas.drawText("Kepala ${schoolProfile.shortName.ifBlank { "Sekolah Rakyat" }},", 40f, sigY + 12f, paint)
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.color = Color.rgb(15, 23, 42)
            canvas.drawText(schoolProfile.adminName.ifBlank { "Kepala Sekolah Rakyat" }, 40f, sigY + 76f, paint)

            // Kanan: Pelapor / Ketua Satgas SR + QR Stempel Verifikasi
            val rightX = pageWidth - 40f
            paint.textAlign = Paint.Align.RIGHT
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            paint.color = Color.rgb(71, 85, 105)
            canvas.drawText("$cityLabel, $todayDate", rightX, sigY, paint)
            canvas.drawText("Pelapor / Ketua Satgas SR,", rightX, sigY + 12f, paint)

            val signerName = reporterName.ifBlank { "Wali Asuh / Satgas SR" }
            val qrBitmap = StudentCardRenderer.generateQrBitmap("$docNo|$signerName", 200)
            if (qrBitmap != null) {
                val qrSize = 46f
                val qrRect = RectF(rightX - qrSize, sigY + 18f, rightX, sigY + 18f + qrSize)
                canvas.drawBitmap(qrBitmap, null, qrRect, Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG))
                qrBitmap.recycle()
            }
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            paint.color = Color.rgb(185, 28, 28)
            canvas.drawText(signerName, rightX, sigY + 76f, paint)

            // Disclaimer footer
            paint.textAlign = Paint.Align.CENTER
            paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
            paint.textSize = 6.5f
            paint.color = Color.rgb(148, 163, 184)
            canvas.drawText(
                localizedContext.getString(R.string.disclaimer_pdf_footer),
                pageWidth / 2f,
                pageHeight - 15f,
                paint
            )
            paint.textAlign = Paint.Align.LEFT

            document.finishPage(page)
            val outputDir = File(context.cacheDir, "pdfs").apply { mkdirs() }
            val cleanStudent = record.studentName.replace(Regex("[^a-zA-Z0-9]"), "_").take(24)
            val file = File(outputDir, "Berita_Acara_${record.ruleCode}_${cleanStudent}.pdf")
            FileOutputStream(file).use { document.writeTo(it) }
            document.close()
            file
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    private fun drawSectionHeading(canvas: Canvas, paint: Paint, title: String, y: Float): Float {
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.textSize = 9.5f
        paint.color = Color.rgb(185, 28, 28)
        canvas.drawText(title, 35f, y, paint)
        paint.color = Color.rgb(226, 232, 240)
        paint.strokeWidth = 0.8f
        canvas.drawLine(35f, y + 4f, 560f, y + 4f, paint)
        return y + 15f
    }

    private fun drawKeyValueRow(canvas: Canvas, paint: Paint, label: String, value: String, y: Float): Float {
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
        paint.textSize = 8.5f
        paint.color = Color.rgb(71, 85, 105)
        canvas.drawText(label, 38f, y, paint)
        paint.typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        paint.color = Color.rgb(15, 23, 42)
        canvas.drawText(": ${value.take(78)}", 190f, y, paint)
        return y + 13f
    }

    private fun drawWrappedParagraph(
        canvas: Canvas,
        text: String,
        y: Float,
        x: Float,
        width: Float,
        bold: Boolean
    ): Float {
        val tp = TextPaint().apply {
            isAntiAlias = true
            textSize = 8.5f
            typeface = Typeface.create(Typeface.DEFAULT, if (bold) Typeface.BOLD else Typeface.NORMAL)
            color = Color.rgb(30, 41, 59)
        }
        val layout = StaticLayout.Builder.obtain(text, 0, text.length, tp, width.toInt())
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(2f, 1.0f)
            .build()
        canvas.save()
        canvas.translate(x, y - 8f)
        layout.draw(canvas)
        canvas.restore()
        return y + layout.height + 2f
    }
}
