package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Environment
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import com.example.data.model.ChildStudent
import com.example.data.model.SchoolProfile
import com.example.data.model.StudentBaselineAssessment
import com.example.data.model.StudentBaselineAssessmentHelper
import java.io.File
import java.io.FileOutputStream

object BaselineAssessmentPdfGenerator {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 34f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2)

    private val TEAL_DARK = Color.rgb(15, 118, 110)
    private val TEAL_LIGHT = Color.rgb(240, 253, 250)
    private val SLATE_DARK = Color.rgb(15, 23, 42)
    private val SLATE_MUTED = Color.rgb(71, 85, 105)
    private val BORDER = Color.rgb(203, 213, 225)
    private val PURPLE_TEXT = Color.rgb(109, 40, 217)
    private val PURPLE_BG = Color.rgb(245, 243, 255)
    private val AMBER_BG = Color.rgb(255, 251, 235)
    private val AMBER_TEXT = Color.rgb(146, 64, 14)

    private data class PdfRow(
        val code: String,
        val question: String,
        val answer: String,
        val note: String = "",
        val isSensitive: Boolean = false
    )

    fun generatePdf(
        context: Context,
        student: ChildStudent,
        assessment: StudentBaselineAssessment,
        schoolProfile: SchoolProfile,
        waliName: String,
        includeSensitive: Boolean
    ): File? {
        return runCatching {
            val doc = PdfDocument()
            var pageNum = 1
            var page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
            var canvas = page.canvas
            var y = 34f

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = TEAL_DARK
                textSize = 16f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = SLATE_MUTED
                textSize = 8.5f
            }
            val sectionPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 10f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val cellTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = SLATE_DARK
                textSize = 8.2f
            }
            val codePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = TEAL_DARK
                textSize = 8f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
            val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeWidth = 0.6f
                color = BORDER
            }

            fun drawFooter(c: Canvas, pNum: Int) {
                val footPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = SLATE_MUTED
                    textSize = 7.5f
                }
                c.drawText("Waliasuh Care • Instrumen Asesmen Awal Siswa (${student.name})", MARGIN_X, PAGE_HEIGHT - 18f, footPaint)
                val pText = "Halaman $pNum"
                c.drawText(pText, PAGE_WIDTH - MARGIN_X - footPaint.measureText(pText), PAGE_HEIGHT - 18f, footPaint)
            }

            fun ensureSpace(needed: Float) {
                if (y + needed > PAGE_HEIGHT - 38f) {
                    drawFooter(canvas, pageNum)
                    doc.finishPage(page)
                    pageNum++
                    page = doc.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                    canvas = page.canvas
                    y = 32f
                }
            }

            // Header
            val schoolLabel = schoolProfile.schoolName.ifBlank { "SEKOLAH RAKYAT" }.uppercase()
            canvas.drawText("$schoolLabel • ACUAN APLIKASI WALIASUH CARE", MARGIN_X, y + 8f, Paint(subPaint).apply {
                color = TEAL_DARK
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            })
            y += 18f
            canvas.drawText("Instrumen Asesmen Awal Siswa", MARGIN_X, y + 12f, titlePaint)
            y += 22f
            canvas.drawText("Pemetaan kondisi kesehatan, kemandirian, keluarga, psikologis & akademik sebelum tinggal di asrama", MARGIN_X, y + 8f, subPaint)
            y += 16f
            fillPaint.color = TEAL_DARK
            canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + 2f, fillPaint)
            y += 10f

            // Metadata Box
            fillPaint.color = TEAL_LIGHT
            canvas.drawRoundRect(RectF(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + 40f), 6f, 6f, fillPaint)
            canvas.drawRoundRect(RectF(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + 40f), 6f, 6f, strokePaint)
            val metaLeftX = MARGIN_X + 10f
            val metaRightX = MARGIN_X + CONTENT_WIDTH / 2f + 8f
            val metaLabel = Paint(cellTextPaint).apply { typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD) }
            canvas.drawText("Nama Siswa : ${student.name}", metaLeftX, y + 15f, metaLabel)
            canvas.drawText("Wali Asuh  : ${waliName.ifBlank { "-" }}", metaLeftX, y + 30f, cellTextPaint)
            canvas.drawText("Tanggal    : ${assessment.assessmentDate.ifBlank { StudentBaselineAssessmentHelper.todayDateLabel() }}", metaRightX, y + 15f, metaLabel)
            canvas.drawText("Sumber Data: ${assessment.sourceRole} (${assessment.filledByName.ifBlank { "-" }})", metaRightX, y + 30f, cellTextPaint)
            y += 48f

            // Pinned summary strip
            if (StudentBaselineAssessmentHelper.hasPinnedSummaryData(assessment)) {
                val pinText = buildList {
                    if (assessment.c03Allergies.isNotBlank()) add("Alergi (C03): ${assessment.c03Allergies}")
                    if (assessment.c04RoutineMeds.isNotBlank()) add("Obat Rutin (C04): ${assessment.c04RoutineMeds}")
                    if (assessment.d03BedwettingFrequency.isNotBlank() && !assessment.d03BedwettingFrequency.equals("Tidak pernah", true)) {
                        add("Kebutuhan Malam (D03): ${assessment.d03BedwettingFrequency} ${assessment.d03NightProtectionNotes}".trim())
                    }
                    if (assessment.e02EmotionTriggerAndSoothing.isNotBlank()) add("Trigger Emosi (E02): ${assessment.e02EmotionTriggerAndSoothing}")
                }.joinToString(" | ")
                val pLayout = StaticLayout.Builder.obtain(pinText, 0, pinText.length, TextPaint(cellTextPaint).apply { color = AMBER_TEXT }, (CONTENT_WIDTH - 20f).toInt())
                    .setAlignment(Layout.Alignment.ALIGN_NORMAL).build()
                val boxH = pLayout.height + 24f
                fillPaint.color = AMBER_BG
                canvas.drawRoundRect(RectF(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + boxH), 5f, 5f, fillPaint)
                canvas.drawRoundRect(RectF(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + boxH), 5f, 5f, strokePaint)
                canvas.drawText("RINGKASAN TERSEMAT SERAH-TERIMA SHIFT:", MARGIN_X + 10f, y + 13f, Paint(codePaint).apply { color = AMBER_TEXT })
                canvas.save()
                canvas.translate(MARGIN_X + 10f, y + 18f)
                pLayout.draw(canvas)
                canvas.restore()
                y += boxH + 10f
            }

            fun drawSection(title: String, rows: List<PdfRow>) {
                ensureSpace(46f)
                fillPaint.color = TEAL_DARK
                canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + 20f, fillPaint)
                canvas.drawText(title, MARGIN_X + 8f, y + 13.5f, sectionPaint)
                y += 20f

                val codeW = 36f
                val qW = 190f
                val aW = CONTENT_WIDTH - codeW - qW

                rows.forEach { row ->
                    val displayAns = if (row.isSensitive && !includeSensitive) {
                        "[Akses Terbatas — Khusus Wali Asuh & Kepala Asrama]"
                    } else {
                        row.answer.ifBlank { "-" }
                    }
                    val qFull = if (row.isSensitive) "${row.question} [Akses Terbatas]" else row.question
                    val qPaint = TextPaint(cellTextPaint).apply {
                        if (row.isSensitive) color = PURPLE_TEXT
                    }
                    val qLayout = StaticLayout.Builder.obtain(qFull, 0, qFull.length, qPaint, (qW - 10f).toInt()).build()
                    val aLayout = StaticLayout.Builder.obtain(displayAns, 0, displayAns.length, qPaint, (aW - 10f).toInt()).build()
                    val rowH = maxOf(22f, maxOf(qLayout.height, aLayout.height) + 10f)
                    ensureSpace(rowH + 4f)

                    fillPaint.color = if (row.isSensitive) PURPLE_BG else Color.WHITE
                    canvas.drawRect(MARGIN_X, y, MARGIN_X + CONTENT_WIDTH, y + rowH, fillPaint)
                    canvas.drawRect(MARGIN_X, y, MARGIN_X + codeW, y + rowH, strokePaint)
                    canvas.drawRect(MARGIN_X + codeW, y, MARGIN_X + codeW + qW, y + rowH, strokePaint)
                    canvas.drawRect(MARGIN_X + codeW + qW, y, MARGIN_X + CONTENT_WIDTH, y + rowH, strokePaint)

                    canvas.drawText(row.code, MARGIN_X + 6f, y + 13f, Paint(codePaint).apply {
                        color = if (row.isSensitive) PURPLE_TEXT else TEAL_DARK
                    })
                    canvas.save()
                    canvas.translate(MARGIN_X + codeW + 5f, y + 5f)
                    qLayout.draw(canvas)
                    canvas.restore()
                    canvas.save()
                    canvas.translate(MARGIN_X + codeW + qW + 5f, y + 5f)
                    aLayout.draw(canvas)
                    canvas.restore()
                    y += rowH
                }
                y += 8f
            }

            val isFemale = StudentBaselineAssessmentHelper.isFemale(student)

            drawSection("A. Identitas & Administrasi Awal", listOf(
                PdfRow("A01", "Nama lengkap & panggilan", listOf(assessment.a01FullName, assessment.a01Nickname).filter { it.isNotBlank() }.joinToString(" • ")),
                PdfRow("A02", "NIK / NISN & asal sekolah", listOf(assessment.a02NikNisn, assessment.a02PrevSchool).filter { it.isNotBlank() }.joinToString(" • ")),
                PdfRow("A03", "Jenis kelamin, TTL & kamar", assessment.a03GenderBirthRoom),
                PdfRow("A04", "Wali yang menyerahkan", assessment.a04HandoverGuardian),
                PdfRow("A05", "Kontak darurat utama & cadangan", listOf(assessment.a05EmergencyPrimary, assessment.a05EmergencyBackup).filter { it.isNotBlank() }.joinToString("\n")),
                PdfRow("A06", "Dokumen pendukung", (assessment.a06Documents.joinToString(", ") + " " + assessment.a06Notes).trim())
            ))

            drawSection("B. Latar Belakang Keluarga & Lingkungan Rumah", listOf(
                PdfRow("B01", "Status keluarga", assessment.b01FamilyStatus, isSensitive = true),
                PdfRow("B02", "Anggota serumah & pengasuh utama", assessment.b02HouseholdMembers),
                PdfRow("B03", "Pekerjaan & jam kerja orang tua", assessment.b03ParentOccupation),
                PdfRow("B04", "Kondisi ekonomi & fasilitas rumah", assessment.b04EconomyFacilities),
                PdfRow("B05", "Peristiwa besar 1–3 tahun terakhir", assessment.b05MajorEvents, isSensitive = true),
                PdfRow("B06", "Pola komunikasi di rumah", assessment.b06CommunicationPattern),
                PdfRow("B07", "Pihak yang boleh menjemput/berkunjung", assessment.b07AuthorizedPickup)
            ))

            drawSection("C. Kesehatan Fisik, Medis & Rujukan", listOf(
                PdfRow("C01", "Penyakit kronis/bawaan", (assessment.c01ChronicIllness.joinToString(", ") + " " + assessment.c01Notes).trim()),
                PdfRow("C02", "Rawat inap / operasi / kecelakaan", assessment.c02HospitalSurgeryHistory),
                PdfRow("C03", "Alergi & gejalanya", assessment.c03Allergies),
                PdfRow("C04", "Obat/suplemen rutin", assessment.c04RoutineMeds),
                PdfRow("C05", "Imunisasi & BPJS/KIS", assessment.c05ImmunizationHealthInsurance),
                PdfRow("C06", "Penglihatan/pendengaran/motorik", assessment.c06SensoryMotorIssues),
                PdfRow("C07", "Keluhan saat kelelahan/stres", assessment.c07StressFatigueSymptoms)
            ))

            val dRows = mutableListOf(
                PdfRow("D01", "Nafsu makan & pantangan", assessment.d01EatingHabits),
                PdfRow("D02", "Jam tidur & kesulitan tidur", assessment.d02SleepPatterns),
                PdfRow("D03", "Mengompol & kebutuhan malam", listOf(assessment.d03BedwettingFrequency, assessment.d03NightProtectionNotes).filter { it.isNotBlank() }.joinToString(" • ")),
                PdfRow("D04", "Kemandirian mandi/sikat gigi/kuku", listOf(assessment.d04SelfCareScale, assessment.d04SelfCareNotes).filter { it.isNotBlank() }.joinToString(" • ")),
                PdfRow("D05", "Kemandirian cuci baju & ranjang", listOf(assessment.d05ChoreScale, assessment.d05ChoreNotes).filter { it.isNotBlank() }.joinToString(" • "))
            )
            if (isFemale) {
                dRows.add(PdfRow("D06", "Kebersihan menstruasi (siswi)", listOf(assessment.d06MenstruationStatus, assessment.d06MenstruationNotes).filter { it.isNotBlank() }.joinToString(" • ")))
            }
            drawSection("D. Pola Makan, Tidur & Kebersihan Diri (ADL)", dRows)

            drawSection("E. Psikologis, Emosi, Trauma & Relasi Sosial", listOf(
                PdfRow("E01", "Karakter dominan di rumah", (assessment.e01DominantTraits.joinToString(", ") + " " + assessment.e01Notes).trim()),
                PdfRow("E02", "Trigger emosi & cara menenangkan", assessment.e02EmotionTriggerAndSoothing),
                PdfRow("E03", "Riwayat relasi sebaya / bullying", listOf(assessment.e03BullyingHistory, assessment.e03BullyingNotes).filter { it.isNotBlank() }.joinToString(" • "), isSensitive = true),
                PdfRow("E04", "Riwayat perilaku berisiko", listOf(assessment.e04RiskBehaviorHistory, assessment.e04RiskBehaviorNotes).filter { it.isNotBlank() }.joinToString(" • "), isSensitive = true),
                PdfRow("E05", "Kesiapan mental di asrama", listOf(assessment.e05BoardingReadiness, assessment.e05BoardingNotes).filter { it.isNotBlank() }.joinToString(" • ")),
                PdfRow("E06", "Bahasa & dialek sehari-hari", assessment.e06DailyLanguageDialect)
            ))

            drawSection("F. Gawai, Media Sosial & Keuangan Pribadi", listOf(
                PdfRow("F01", "Durasi gawai & jam puncak", listOf(assessment.f01ScreenDuration, assessment.f01PeakHours).filter { it.isNotBlank() }.joinToString(" • ")),
                PdfRow("F02", "Aplikasi favorit & kecanduan", assessment.f02FavoriteAppsAddiction),
                PdfRow("F03", "Kebiasaan uang saku", listOf(assessment.f03AllowanceHabit, assessment.f03AllowanceNotes).filter { it.isNotBlank() }.joinToString(" • ")),
                PdfRow("F04", "Barang berharga dibawa/hilang", assessment.f04ValuablesNotes)
            ))

            drawSection("G. Akademik, Gaya Belajar, Ibadah & Minat", listOf(
                PdfRow("G01", "Capaian akademik & mapel", assessment.g01AcademicSummary),
                PdfRow("G02", "Hambatan belajar khusus", (assessment.g02LearningBarriers.joinToString(", ") + " " + assessment.g02Notes).trim()),
                PdfRow("G03", "Gaya belajar & kebiasaan PR", listOf(assessment.g03LearningStyle, assessment.g03HomeworkHabit).filter { it.isNotBlank() }.joinToString(" • ")),
                PdfRow("G04", "Kebiasaan ibadah harian", listOf(assessment.g04WorshipHabit, assessment.g04WorshipNotes).filter { it.isNotBlank() }.joinToString(" • ")),
                PdfRow("G05", "Bakat, hobi & ekstrakurikuler", assessment.g05TalentsHobbies)
            ))

            val consentText = buildString {
                append(if (assessment.h03AgreedRules) "[v] Tata tertib  " else "[ ] Tata tertib  ")
                append(if (assessment.h03AgreedInspection) "[v] Pemeriksaan barang/kesehatan  " else "[ ] Pemeriksaan  ")
                append(if (assessment.h03AgreedEmergency) "[v] Rujukan darurat" else "[ ] Rujukan darurat")
                if (assessment.h03ConsentSignedName.isNotBlank()) append("\nPenyetuju: ${assessment.h03ConsentSignedName}")
            }
            val riskText = StudentBaselineAssessmentHelper.riskLabel(assessment.h04RiskLevel, false) +
                (assessment.h04RiskNote.takeIf { it.isNotBlank() }?.let { "\nCatatan: $it" } ?: "")

            drawSection("H. Harapan, Persetujuan & Catatan Kritis Wali Asuh", listOf(
                PdfRow("H01", "3 harapan utama orang tua/wali", assessment.h01ParentHopes),
                PdfRow("H02", "Informasi rahasia untuk Wali Asuh", assessment.h02ConfidentialNotes, isSensitive = true),
                PdfRow("H03", "Persetujuan tata tertib & darurat", consentText),
                PdfRow("H04", "Ringkasan Risiko Awal (Wali Asuh)", riskText)
            ))

            // Signature block
            ensureSpace(88f)
            y += 12f
            val sigLeftX = MARGIN_X + 70f
            val sigRightX = PAGE_WIDTH - MARGIN_X - 130f
            val sigCenter = Paint(cellTextPaint).apply { textAlign = Paint.Align.CENTER }
            canvas.drawText("Mengetahui,", sigLeftX, y, sigCenter)
            canvas.drawText("Orang Tua / Wali Siswa", sigLeftX, y + 12f, sigCenter)
            canvas.drawText("( ${assessment.h03ConsentSignedName.ifBlank { assessment.filledByName.ifBlank { "........................" } }} )", sigLeftX, y + 60f, sigCenter)

            canvas.drawText("Petugas Asesmen,", sigRightX, y, sigCenter)
            canvas.drawText("Wali Asuh Sekolah Rakyat", sigRightX, y + 12f, sigCenter)
            canvas.drawText("( ${waliName.ifBlank { "........................" }} )", sigRightX, y + 60f, sigCenter)

            drawFooter(canvas, pageNum)
            doc.finishPage(page)

            val safeName = student.name.replace(Regex("[^A-Za-z0-9]+"), "_").trim('_').ifBlank { "Siswa" }
            val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS) ?: context.filesDir
            val outFile = File(dir, "Asesmen_Awal_${safeName}.pdf")
            FileOutputStream(outFile).use { doc.writeTo(it) }
            doc.close()
            outFile
        }.getOrNull()
    }
}
