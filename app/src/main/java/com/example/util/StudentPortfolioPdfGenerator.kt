package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Path
import android.graphics.Rect
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.os.Bundle
import android.os.CancellationSignal
import android.os.ParcelFileDescriptor
import android.print.PageRange
import android.print.PrintAttributes
import android.print.PrintDocumentAdapter
import android.print.PrintDocumentInfo
import android.print.PrintManager
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import android.text.TextUtils
import android.widget.Toast
import androidx.core.content.FileProvider
import com.example.R
import com.example.data.model.ActivityAttendanceRecord
import com.example.data.model.ActivityAttendanceStatus
import com.example.data.model.ChildStudent
import com.example.data.model.ChristianWorshipHelper
import com.example.data.model.ChristianWorshipRecord
import com.example.data.model.FastingJenjangHelper
import com.example.data.model.FastingRecord
import com.example.data.model.HaidRecord
import com.example.data.model.HinduWorshipHelper
import com.example.data.model.HinduWorshipRecord
import com.example.data.model.HomeVisitReport
import com.example.data.model.KonselingHelper
import com.example.data.model.KonselingRecord
import com.example.data.model.MedicalRecord
import com.example.data.model.MengajiHelper
import com.example.data.model.MengajiRecord
import com.example.data.model.ParentExpectation
import com.example.data.model.ParentExpectationHelper
import com.example.data.model.PedomanPelanggaranCatalog
import com.example.data.model.PedomanRiskCategory
import com.example.data.model.PelanggaranHelper
import com.example.data.model.PelanggaranRecord
import com.example.data.model.PelanggaranRuleSpec
import com.example.data.model.SchoolProfile
import com.example.data.model.SholatRecord
import com.example.data.model.SholatStatus
import com.example.data.model.SholatWaktu
import com.example.data.model.StudentHomeProfile
import com.example.data.model.StudentReligionHelper
import com.example.data.model.TabunganHelper
import com.example.data.model.TabunganTransaction
import com.example.data.model.VisitRecord
import com.example.data.remote.pocketbase.PocketBaseConfig
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.AppLanguageManager
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.concurrent.TimeUnit
import kotlin.math.min
import kotlin.math.roundToInt

enum class PortfolioPeriod(
    val labelId: String,
    val labelEn: String,
    val daysBack: Int?
) {
    BULAN_INI("Bulan Ini", "This Month", 31),
    SEMESTER("Semester (6 Bln)", "Semester (6 Mos)", 183),
    TAHUNAN("1 Tahun", "1 Year", 366),
    SEMUA("Semua Data", "All Time", null);

    fun label(isEn: Boolean): String = if (isEn) labelEn else labelId

    fun minTimestampMillis(nowMillis: Long = System.currentTimeMillis()): Long? {
        val days = daysBack ?: return null
        return Calendar.getInstance().apply {
            timeInMillis = nowMillis
            add(Calendar.DAY_OF_YEAR, -days)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }
}

data class StudentPortfolioOptions(
    val includeStudentData: Boolean = true, // Mandatory, always forced true in generator
    val includeSummary: Boolean = true,
    val includeMedical: Boolean = true,
    val includeWorship: Boolean = true,
    val includeFasting: Boolean = true,
    val includeHaid: Boolean = false,
    val includeActivityAttendance: Boolean = true,
    val includeDiscipline: Boolean = true,
    val includeCounseling: Boolean = false,
    val includeParentVisits: Boolean = true,
    val includeHomeVisits: Boolean = true,
    val includeSavings: Boolean = true,
    val includeContactsAndExpectations: Boolean = true,
    val hideSensitiveIds: Boolean = true,
    val hideConfidentialDiscipline: Boolean = true,
    val period: PortfolioPeriod = PortfolioPeriod.SEMESTER,
    val waliNote: String = "",
    val principalName: String = "",
    val cityDateLabel: String = ""
)

data class StudentPortfolioData(
    val student: ChildStudent,
    val schoolProfile: SchoolProfile = SchoolProfile(),
    val waliName: String = "Wali Asuh",
    val homeProfile: StudentHomeProfile? = null,
    val medicalRecords: List<MedicalRecord> = emptyList(),
    val mengajiRecords: List<MengajiRecord> = emptyList(),
    val sholatRecords: List<SholatRecord> = emptyList(),
    val christianWorshipRecords: List<ChristianWorshipRecord> = emptyList(),
    val hinduWorshipRecords: List<HinduWorshipRecord> = emptyList(),
    val fastingRecords: List<FastingRecord> = emptyList(),
    val haidRecords: List<HaidRecord> = emptyList(),
    val activityAttendanceRecords: List<ActivityAttendanceRecord> = emptyList(),
    val pelanggaranRecords: List<PelanggaranRecord> = emptyList(),
    val pelanggaranRuleSpecs: List<PelanggaranRuleSpec> = PedomanPelanggaranCatalog.RULES,
    val konselingRecords: List<KonselingRecord> = emptyList(),
    val visitRecords: List<VisitRecord> = emptyList(),
    val homeVisitReports: List<HomeVisitReport> = emptyList(),
    val tabunganTransactions: List<TabunganTransaction> = emptyList(),
    val parentExpectations: List<ParentExpectation> = emptyList(),
    val canAccessCounseling: Boolean = false,
    val canAccessSavings: Boolean = false,
    val medicalOnlyMode: Boolean = false
) {
    val isChristian: Boolean get() = StudentReligionHelper.isChristian(student)
    val isHindu: Boolean get() = StudentReligionHelper.isHindu(student)
    val isMuslim: Boolean get() = !isChristian && !isHindu
    val isFemale: Boolean
        get() {
            val g = student.gender.trim().uppercase(Locale.ROOT)
            return g == "P" || g.startsWith("PEREMPUAN") || g.startsWith("F") || g.contains("PUTRI")
        }

    fun filteredByPeriod(period: PortfolioPeriod): StudentPortfolioData {
        val minTs = period.minTimestampMillis() ?: return this
        return copy(
            medicalRecords = medicalRecords.filter { (it.treatmentDate ?: it.planDate) >= minTs },
            mengajiRecords = mengajiRecords.filter { it.sessionDate >= minTs },
            sholatRecords = sholatRecords.filter { it.dateMillis >= minTs },
            christianWorshipRecords = christianWorshipRecords.filter { it.activityDate >= minTs },
            hinduWorshipRecords = hinduWorshipRecords.filter { it.activityDate >= minTs },
            fastingRecords = fastingRecords.filter { (if (it.sessionDate > 0L) it.sessionDate else it.createdAt) >= minTs },
            haidRecords = haidRecords.filter { it.startDate >= minTs },
            activityAttendanceRecords = activityAttendanceRecords.filter { it.activityDate >= minTs },
            pelanggaranRecords = pelanggaranRecords.filter { (if (it.incidentDate > 0L) it.incidentDate else it.createdAt) >= minTs },
            konselingRecords = konselingRecords.filter { it.sessionDate >= minTs },
            visitRecords = visitRecords.filter { it.visitDate >= minTs },
            homeVisitReports = homeVisitReports.filter { it.visitDate >= minTs },
            tabunganTransactions = tabunganTransactions.filter { it.transactionDate >= minTs },
            parentExpectations = parentExpectations // Always retain family expectations for context
        )
    }

    val worshipRecordCount: Int
        get() = when {
            isChristian -> christianWorshipRecords.count { !it.isDeleted }
            isHindu -> hinduWorshipRecords.count { !it.isDeleted }
            else -> mengajiRecords.size + sholatRecords.size
        }
}

object StudentPortfolioPdfGenerator {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_L = 32f
    private const val MARGIN_R = 32f
    private const val MARGIN_TOP = 26f
    private const val MARGIN_BOTTOM = 42f
    private const val CONTENT_W = PAGE_WIDTH - MARGIN_L - MARGIN_R
    private const val MAX_Y = PAGE_HEIGHT - MARGIN_BOTTOM

    // Official portfolio palette
    private val COLOR_NAVY = Color.parseColor("#0F2A4A")
    private val COLOR_NAVY_SOFT = Color.parseColor("#1E3A5F")
    private val COLOR_TEAL = Color.parseColor("#0F766E")
    private val COLOR_TEAL_BG = Color.parseColor("#F0FDFA")
    private val COLOR_SLATE_BG = Color.parseColor("#F8FAFC")
    private val COLOR_ALT_ROW = Color.parseColor("#F4F7FB")
    private val COLOR_BORDER = Color.parseColor("#CBD5E1")
    private val COLOR_HAIRLINE = Color.parseColor("#E2E8F0")
    private val COLOR_TEXT = Color.parseColor("#0F172A")
    private val COLOR_TEXT_MUTED = Color.parseColor("#475569")
    private val COLOR_TEXT_LIGHT = Color.parseColor("#64748B")
    private val COLOR_EMERALD_BG = Color.parseColor("#ECFDF5")
    private val COLOR_EMERALD = Color.parseColor("#047857")
    private val COLOR_AMBER_BG = Color.parseColor("#FFFBEB")
    private val COLOR_AMBER = Color.parseColor("#B45309")
    private val COLOR_ROSE_BG = Color.parseColor("#FEF2F2")
    private val COLOR_ROSE = Color.parseColor("#BE123C")
    private val COLOR_INDIGO_BG = Color.parseColor("#EEF2FF")
    private val COLOR_INDIGO = Color.parseColor("#3730A3")

    private const val DEFAULT_ANDROID_UA =
        "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

    private val photoClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(6, TimeUnit.SECONDS)
            .readTimeout(10, TimeUnit.SECONDS)
            .callTimeout(14, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    fun generatePortfolioPdf(
        context: Context,
        rawData: StudentPortfolioData,
        rawOptions: StudentPortfolioOptions
    ): File? {
        val options = rawOptions.copy(includeStudentData = true) // Mandatory lock
        val data = rawData.filteredByPeriod(options.period)
        val lang = AppLanguageManager.getLanguage(context)
        val isEn = lang == AppLanguage.ENGLISH
        val locale = lang.locale
        val dateFmt = SimpleDateFormat("dd MMM yyyy", locale)
        val shortDateFmt = SimpleDateFormat("dd/MM/yy", locale)
        val dateTimeFmt = SimpleDateFormat("dd MMM yyyy, HH:mm", locale)
        val now = Date()
        val printDateStr = dateTimeFmt.format(now)
        val cityDateDefault = buildString {
            val city = data.schoolProfile.city.trim()
            if (city.isNotBlank()) append(city).append(", ")
            append(SimpleDateFormat("dd MMMM yyyy", locale).format(now))
        }
        val cityDateDisplay = options.cityDateLabel.trim().ifBlank { cityDateDefault }

        val document = PdfDocument()
        var logoKemensos: Bitmap? = null
        var logoSekolah: Bitmap? = null
        var logoSrCare: Bitmap? = null
        var studentPhoto: Bitmap? = null

        return try {
            logoKemensos = decodeRes(context, R.drawable.logo_kemensos)
            logoSekolah = decodeRes(context, R.drawable.logo_sekolah_rakyat)
            logoSrCare = decodeRes(context, R.drawable.logo_sr_care)
            studentPhoto = loadStudentPhotoBitmap(context, data.student)

            val writer = PortfolioCanvasWriter(
                document = document,
                schoolName = data.schoolProfile.schoolName.trim().ifBlank { "Sekolah Rakyat" },
                studentName = data.student.name.trim().ifBlank { "-" },
                printDate = dateFmt.format(now),
                isEn = isEn
            )

            writer.startFirstPage()

            // === OFFICIAL LETTERHEAD & COVER BANNER ===
            writer.drawOfficialHeader(
                schoolProfile = data.schoolProfile,
                logoKemensos = logoKemensos,
                logoSekolah = logoSekolah,
                logoSrCare = logoSrCare,
                periodLabel = options.period.label(isEn),
                printTimestamp = printDateStr
            )

            // === MANDATORY: DATA SISWA ===
            writer.drawSectionTitle(
                if (isEn) "1. STUDENT IDENTITY" else "DATA IDENTITAS SISWA",
                if (isEn) "Official Record" else "Wajib • Resmi"
            )
            writer.drawStudentIdentityCard(
                student = data.student,
                studentPhoto = studentPhoto,
                waliName = data.waliName,
                hideSensitiveIds = options.hideSensitiveIds,
                isEn = isEn
            )

            // === EXECUTIVE SUMMARY KPI STRIP ===
            if (options.includeSummary) {
                val kpis = buildKpiItems(data, options, isEn)
                if (kpis.isNotEmpty()) {
                    writer.drawSectionTitle(
                        if (isEn) "DEVELOPMENT SUMMARY" else "RINGKASAN PERKEMBANGAN",
                        options.period.label(isEn)
                    )
                    writer.drawKpiGrid(kpis)
                }
            }

            // === MEDICAL RECORDS ===
            if (options.includeMedical) {
                drawMedicalSection(writer, data.medicalRecords, shortDateFmt, isEn)
            }

            // === WORSHIP (AUTO-ADAPTS TO RELIGION) ===
            if (options.includeWorship && !data.medicalOnlyMode) {
                when {
                    data.isChristian -> drawChristianWorshipSection(writer, data.christianWorshipRecords, shortDateFmt, isEn)
                    data.isHindu -> drawHinduWorshipSection(writer, data.hinduWorshipRecords, shortDateFmt, isEn)
                    else -> {
                        drawMengajiSection(writer, data.mengajiRecords, shortDateFmt, isEn)
                        drawSholatSection(writer, data.sholatRecords, shortDateFmt, isEn)
                    }
                }
            }

            // === FASTING (ISLAM ONLY) ===
            if (options.includeFasting && data.isMuslim && !data.medicalOnlyMode) {
                drawFastingSection(writer, data.fastingRecords, shortDateFmt, isEn)
            }

            // === HAID (FEMALE & MUSLIM, PRIVACY OPT-IN) ===
            if (options.includeHaid && data.isMuslim && data.isFemale && !data.medicalOnlyMode) {
                drawHaidSection(writer, data.haidRecords, shortDateFmt, isEn)
            }

            // === ACTIVITY ATTENDANCE ===
            if (options.includeActivityAttendance && !data.medicalOnlyMode) {
                drawActivityAttendanceSection(writer, data.activityAttendanceRecords, shortDateFmt, isEn)
            }

            // === DISCIPLINE & APPRECIATION ===
            if (options.includeDiscipline && !data.medicalOnlyMode) {
                val visibleDiscipline = data.pelanggaranRecords.filter {
                    !it.isDeleted && (!options.hideConfidentialDiscipline || !it.isConfidential)
                }
                drawDisciplineSection(writer, visibleDiscipline, data.student, shortDateFmt, isEn)
            }

            // === COUNSELING (PRIVATE OPT-IN) ===
            if (options.includeCounseling && data.canAccessCounseling && !data.medicalOnlyMode) {
                drawCounselingSection(writer, data.konselingRecords, shortDateFmt, isEn)
            }

            // === PARENT VISITS ===
            if (options.includeParentVisits && !data.medicalOnlyMode) {
                drawParentVisitsSection(writer, data.visitRecords, shortDateFmt, isEn)
            }

            // === HOME VISITS ===
            if (options.includeHomeVisits && !data.medicalOnlyMode) {
                drawHomeVisitsSection(writer, data.homeVisitReports.filter { !it.isDeleted }, dateFmt, isEn)
            }

            // === STUDENT SAVINGS (PRIVATE) ===
            if (options.includeSavings && data.canAccessSavings && !data.medicalOnlyMode) {
                drawSavingsSection(writer, data.tabunganTransactions, shortDateFmt, isEn)
            }

            // === PARENT CONTACTS & EXPECTATIONS ===
            if (options.includeContactsAndExpectations && !data.medicalOnlyMode) {
                drawContactsAndExpectationsSection(
                    writer = writer,
                    student = data.student,
                    homeProfile = data.homeProfile,
                    expectations = data.parentExpectations,
                    dateFmt = dateFmt,
                    isEn = isEn
                )
            }

            // === CLOSING NOTE & SIGNATURES ===
            writer.drawClosingBlock(
                waliNote = options.waliNote.trim(),
                waliName = data.waliName.trim().ifBlank { "Wali Asuh" },
                principalName = options.principalName.trim().ifBlank {
                    data.schoolProfile.adminName.trim().ifBlank { "Kepala Sekolah" }
                },
                cityDateLabel = cityDateDisplay,
                isEn = isEn
            )

            writer.finishCurrentPage()

            val outDir = File(context.cacheDir, "student_portfolio_pdf").apply { mkdirs() }
            // Keep cache tidy by removing old temporary files > 24h
            val cutoff = System.currentTimeMillis() - 86_400_000L
            outDir.listFiles()?.forEach { f ->
                if (f.lastModified() < cutoff) f.delete()
            }
            val safeName = data.student.name
                .replace(Regex("[^A-Za-z0-9]+"), "_")
                .trim('_')
                .ifBlank { "Siswa" }
                .take(36)
            val stamp = SimpleDateFormat("yyyyMMdd_HHmm", Locale.US).format(now)
            val outputFile = File(outDir, "Portofolio_${safeName}_${stamp}.pdf")
            FileOutputStream(outputFile).use { fos ->
                document.writeTo(fos)
            }
            outputFile
        } catch (_: Exception) {
            null
        } finally {
            document.close()
            runCatching { logoKemensos?.recycle() }
            runCatching { logoSekolah?.recycle() }
            runCatching { logoSrCare?.recycle() }
            runCatching { studentPhoto?.recycle() }
        }
    }

    private fun buildKpiItems(
        data: StudentPortfolioData,
        options: StudentPortfolioOptions,
        isEn: Boolean
    ): List<KpiItem> {
        val list = mutableListOf<KpiItem>()
        if (options.includeMedical) {
            val totalMed = data.medicalRecords.size
            val completed = data.medicalRecords.count { it.status.equals("COMPLETED", ignoreCase = true) }
            list.add(
                KpiItem(
                    label = if (isEn) "Medical Visits" else "Riwayat Berobat",
                    value = "$totalMed",
                    sub = if (isEn) "$completed completed" else "$completed selesai",
                    accentColor = COLOR_INDIGO
                )
            )
        }
        if (options.includeWorship && !data.medicalOnlyMode) {
            when {
                data.isChristian -> {
                    val count = data.christianWorshipRecords.count { !it.isDeleted }
                    list.add(
                        KpiItem(
                            label = if (isEn) "Worship Logs" else "Ibadah Kristen",
                            value = "$count",
                            sub = if (isEn) "recorded sessions" else "kegiatan tercatat",
                            accentColor = COLOR_INDIGO
                        )
                    )
                }
                data.isHindu -> {
                    val count = data.hinduWorshipRecords.count { !it.isDeleted }
                    list.add(
                        KpiItem(
                            label = if (isEn) "Hindu Worship" else "Ibadah Hindu",
                            value = "$count",
                            sub = if (isEn) "recorded sessions" else "kegiatan tercatat",
                            accentColor = COLOR_AMBER
                        )
                    )
                }
                else -> {
                    val sholatTotal = data.sholatRecords.size
                    val jamaah = data.sholatRecords.count { it.status.equals(SholatStatus.JAMAAH.code, true) }
                    val pct = if (sholatTotal > 0) (jamaah * 100f / sholatTotal).roundToInt() else 0
                    list.add(
                        KpiItem(
                            label = if (isEn) "Congregational" else "Sholat Jamaah",
                            value = if (sholatTotal > 0) "$pct%" else "-",
                            sub = if (isEn) "$jamaah/$sholatTotal logs" else "$jamaah/$sholatTotal catatan",
                            accentColor = COLOR_EMERALD
                        )
                    )
                    val mengajiCount = data.mengajiRecords.size
                    val latestMengaji = data.mengajiRecords.maxByOrNull { it.sessionDate }
                    list.add(
                        KpiItem(
                            label = if (isEn) "Quran Reading" else "Sesi Mengaji",
                            value = "$mengajiCount",
                            sub = latestMengaji?.let { "${it.bookType} ${it.jilidOrJuz}".trim() }
                                ?: (if (isEn) "no logs" else "belum ada"),
                            accentColor = COLOR_TEAL
                        )
                    )
                }
            }
        }
        if (options.includeActivityAttendance && !data.medicalOnlyMode) {
            val active = data.activityAttendanceRecords.filter { !it.isDeleted }
            val hadir = active.count { it.status.equals(ActivityAttendanceStatus.HADIR.code, true) }
            val pct = if (active.isNotEmpty()) (hadir * 100f / active.size).roundToInt() else 0
            list.add(
                KpiItem(
                    label = if (isEn) "Attendance" else "Kehadiran",
                    value = if (active.isNotEmpty()) "$pct%" else "-",
                    sub = if (isEn) "$hadir/${active.size} present" else "$hadir/${active.size} hadir",
                    accentColor = COLOR_NAVY_SOFT
                )
            )
        }
        if (options.includeDiscipline && !data.medicalOnlyMode) {
            val visible = data.pelanggaranRecords.filter {
                !it.isDeleted && (!options.hideConfidentialDiscipline || !it.isConfidential)
            }
            val summary = PelanggaranHelper.computeStudentSummary(visible, data.student)
            list.add(
                KpiItem(
                    label = if (isEn) "Discipline Pts" else "Poin Disiplin",
                    value = "${summary.totalPoints}",
                    sub = if (isEn) "Reward +${summary.appreciationPoints}" else "Apresiasi +${summary.appreciationPoints}",
                    accentColor = if (summary.totalPoints == 0) COLOR_EMERALD else COLOR_AMBER
                )
            )
        }
        if (options.includeParentVisits && !data.medicalOnlyMode) {
            list.add(
                KpiItem(
                    label = if (isEn) "Parent Visits" else "Kunjungan Ortu",
                    value = "${data.visitRecords.size}",
                    sub = if (isEn) "recorded visits" else "kunjungan tercatat",
                    accentColor = COLOR_TEAL
                )
            )
        }
        if (options.includeSavings && data.canAccessSavings && !data.medicalOnlyMode) {
            val activeTx = data.tabunganTransactions.filter {
                it.status.equals(TabunganHelper.STATUS_ACTIVE, true)
            }
            val totalIn = activeTx.filter { it.transactionType.equals(TabunganHelper.TYPE_IN, true) }.sumOf { it.amount }
            val totalOut = activeTx.filter { it.transactionType.equals(TabunganHelper.TYPE_OUT, true) }.sumOf { it.amount }
            list.add(
                KpiItem(
                    label = if (isEn) "Savings Balance" else "Saldo Tabungan",
                    value = TabunganHelper.formatRupiah(totalIn - totalOut),
                    sub = if (isEn) "${activeTx.size} active tx" else "${activeTx.size} transaksi aktif",
                    accentColor = COLOR_EMERALD
                )
            )
        }
        return list.take(6)
    }

    private fun drawMedicalSection(
        writer: PortfolioCanvasWriter,
        records: List<MedicalRecord>,
        fmt: SimpleDateFormat,
        isEn: Boolean
    ) {
        val sorted = records.sortedByDescending { it.treatmentDate ?: it.planDate }
        val completed = sorted.count { it.status.equals("COMPLETED", true) }
        val inpatient = sorted.count { it.isInpatient }
        val control = sorted.count { it.needsControl && !it.isControlCompleted }

        writer.drawSectionTitle(
            if (isEn) "HEALTH & MEDICAL HISTORY" else "RIWAYAT KESEHATAN & BEROBAT",
            if (isEn) "${sorted.size} Records" else "${sorted.size} Catatan"
        )
        if (sorted.isEmpty()) {
            writer.drawEmptyNotice(if (isEn) "No medical visits recorded in this period." else "Tidak ada riwayat berobat pada periode ini.")
            return
        }
        writer.drawMiniSummaryStrip(
            listOf(
                (if (isEn) "Total" else "Total") to "${sorted.size}",
                (if (isEn) "Completed" else "Selesai") to "$completed",
                (if (isEn) "Inpatient" else "Rawat Inap") to "$inpatient",
                (if (isEn) "Follow-up" else "Perlu Kontrol") to "$control"
            )
        )
        val cols = listOf(
            TableCol(if (isEn) "Date" else "Tanggal", 56f),
            TableCol(if (isEn) "Clinic / Facility" else "Fasilitas Kesehatan", 104f),
            TableCol(if (isEn) "Complaint" else "Keluhan", 120f),
            TableCol(if (isEn) "Diagnosis / Actions" else "Diagnosa / Tindakan", 180f),
            TableCol("Status", 71f, Paint.Align.CENTER)
        )
        val maxRows = 18
        writer.drawTableHeader(cols)
        sorted.take(maxRows).forEachIndexed { idx, rec ->
            val dateStr = fmt.format(Date(rec.treatmentDate ?: rec.planDate))
            val diagParts = listOf(rec.diagnosis.trim(), rec.actionsTaken.trim(), rec.prescription.trim())
                .filter { it.isNotBlank() }
                .joinToString(" • ")
                .ifBlank { rec.notes.trim().ifBlank { "-" } }
            val statusLabel = when (rec.status.uppercase(Locale.ROOT)) {
                "COMPLETED" -> if (isEn) "Done" else "Selesai"
                "DEPARTED" -> if (isEn) "Active" else "Berobat"
                "CANCELLED" -> if (isEn) "Cancel" else "Batal"
                else -> if (isEn) "Planned" else "Rencana"
            }
            val pillColors = when (rec.status.uppercase(Locale.ROOT)) {
                "COMPLETED" -> COLOR_EMERALD_BG to COLOR_EMERALD
                "CANCELLED" -> COLOR_ROSE_BG to COLOR_ROSE
                else -> COLOR_AMBER_BG to COLOR_AMBER
            }
            writer.drawTableRow(
                cols = cols,
                values = listOf(dateStr, rec.faskes.ifBlank { "-" }, rec.complaint.ifBlank { "-" }, diagParts, statusLabel),
                isAlt = idx % 2 == 1,
                statusColIndex = 4,
                statusColors = pillColors
            )
        }
        if (sorted.size > maxRows) {
            writer.drawCaption(
                if (isEn) "Showing latest $maxRows of ${sorted.size} medical records." else "Menampilkan $maxRows riwayat terbaru dari total ${sorted.size} catatan berobat."
            )
        }
    }

    private fun drawMengajiSection(
        writer: PortfolioCanvasWriter,
        records: List<MengajiRecord>,
        fmt: SimpleDateFormat,
        isEn: Boolean
    ) {
        val sorted = records.sortedByDescending { it.sessionDate }
        val fluentCount = sorted.count { MengajiHelper.isFluent(it.fluencyStatus) }
        val pct = if (sorted.isNotEmpty()) (fluentCount * 100f / sorted.size).roundToInt() else 0

        writer.drawSectionTitle(
            if (isEn) "QURAN / MENGAJI PROGRESS" else "PERKEMBANGAN MENGAJI",
            if (isEn) "${sorted.size} Sessions" else "${sorted.size} Sesi"
        )
        if (sorted.isEmpty()) {
            writer.drawEmptyNotice(if (isEn) "No mengaji records in this period." else "Belum ada catatan mengaji pada periode ini.")
            return
        }
        val latest = sorted.first()
        writer.drawMiniSummaryStrip(
            listOf(
                (if (isEn) "Sessions" else "Total Sesi") to "${sorted.size}",
                (if (isEn) "Fluent Rate" else "Kelancaran") to "$pct%",
                (if (isEn) "Latest Book" else "Capaian Terakhir") to "${latest.bookType} ${latest.jilidOrJuz}".trim(),
                (if (isEn) "Page/Verse" else "Hal / Ayat") to latest.pageOrVerse.ifBlank { "-" }
            )
        )
        val cols = listOf(
            TableCol(if (isEn) "Date" else "Tanggal", 56f),
            TableCol(if (isEn) "Book" else "Kitab", 78f),
            TableCol(if (isEn) "Vol / Juz" else "Jilid / Juz", 68f),
            TableCol(if (isEn) "Page / Verse" else "Hal / Ayat", 72f),
            TableCol(if (isEn) "Notes / Mentor" else "Catatan / Pembimbing", 184f),
            TableCol(if (isEn) "Fluency" else "Hasil", 73f, Paint.Align.CENTER)
        )
        val maxRows = 16
        writer.drawTableHeader(cols)
        sorted.take(maxRows).forEachIndexed { idx, rec ->
            val isFluent = MengajiHelper.isFluent(rec.fluencyStatus)
            val note = listOf(rec.notes.trim(), rec.waliName.trim().takeIf { it.isNotBlank() }?.let { "($it)" }.orEmpty())
                .filter { it.isNotBlank() }
                .joinToString(" ")
                .ifBlank { "-" }
            writer.drawTableRow(
                cols = cols,
                values = listOf(
                    fmt.format(Date(rec.sessionDate)),
                    rec.bookType.ifBlank { "-" },
                    rec.jilidOrJuz.ifBlank { "-" },
                    rec.pageOrVerse.ifBlank { "-" },
                    note,
                    if (isFluent) (if (isEn) "Fluent" else "Lancar") else (if (isEn) "Repeat" else "Mengulang")
                ),
                isAlt = idx % 2 == 1,
                statusColIndex = 5,
                statusColors = if (isFluent) (COLOR_EMERALD_BG to COLOR_EMERALD) else (COLOR_AMBER_BG to COLOR_AMBER)
            )
        }
        if (sorted.size > maxRows) {
            writer.drawCaption(
                if (isEn) "Showing latest $maxRows of ${sorted.size} mengaji sessions." else "Menampilkan $maxRows sesi terbaru dari total ${sorted.size} catatan mengaji."
            )
        }
    }

    private fun drawSholatSection(
        writer: PortfolioCanvasWriter,
        records: List<SholatRecord>,
        fmt: SimpleDateFormat,
        isEn: Boolean
    ) {
        val sorted = records.sortedByDescending { it.dateMillis }
        writer.drawSectionTitle(
            if (isEn) "DAILY PRAYER (SHOLAT) TRACKING" else "PRESENSI & KEDISIPLINAN SHOLAT",
            if (isEn) "${sorted.size} Records" else "${sorted.size} Catatan"
        )
        if (sorted.isEmpty()) {
            writer.drawEmptyNotice(if (isEn) "No sholat records in this period." else "Belum ada catatan sholat pada periode ini.")
            return
        }
        val jamaah = sorted.count { it.status.equals(SholatStatus.JAMAAH.code, true) }
        val munfarid = sorted.count { it.status.equals(SholatStatus.MUNFARID.code, true) }
        val udzur = sorted.count {
            it.status.equals(SholatStatus.UDZUR_HAID.code, true) ||
                it.status.equals(SholatStatus.SAKIT.code, true) ||
                it.status.equals(SholatStatus.IZIN.code, true)
        }
        val alfa = sorted.count { it.status.equals(SholatStatus.ALFA.code, true) }
        val subuhJamaah = sorted.count {
            it.waktu.equals(SholatWaktu.SUBUH.code, true) && it.status.equals(SholatStatus.JAMAAH.code, true)
        }
        val pct = (jamaah * 100f / sorted.size).roundToInt()

        writer.drawMiniSummaryStrip(
            listOf(
                (if (isEn) "Jamaah" else "Jamaah") to "$jamaah ($pct%)",
                (if (isEn) "Fajr Jamaah" else "Subuh Jamaah") to "$subuhJamaah",
                "Munfarid" to "$munfarid",
                (if (isEn) "Excused" else "Udzur/Sakit/Izin") to "$udzur",
                "Alfa" to "$alfa"
            )
        )
        val cols = listOf(
            TableCol(if (isEn) "Date" else "Tanggal", 56f),
            TableCol(if (isEn) "Prayer" else "Waktu", 68f),
            TableCol(if (isEn) "Discipline / Notes" else "Keterangan / Catatan", 232f),
            TableCol(if (isEn) "Officer" else "Petugas", 98f),
            TableCol("Status", 77f, Paint.Align.CENTER)
        )
        val maxRows = 15
        writer.drawTableHeader(cols)
        sorted.take(maxRows).forEachIndexed { idx, rec ->
            val st = SholatStatus.fromCode(rec.status)
            val waktu = SholatWaktu.fromCode(rec.waktu)
            val note = listOf(rec.disciplineTag.replace('_', ' ').trim(), rec.notes.trim())
                .filter { it.isNotBlank() }
                .joinToString(" • ")
                .ifBlank { "-" }
            val colors = when (st) {
                SholatStatus.JAMAAH -> COLOR_EMERALD_BG to COLOR_EMERALD
                SholatStatus.ALFA -> COLOR_ROSE_BG to COLOR_ROSE
                SholatStatus.UDZUR_HAID -> COLOR_INDIGO_BG to COLOR_INDIGO
                else -> COLOR_AMBER_BG to COLOR_AMBER
            }
            writer.drawTableRow(
                cols = cols,
                values = listOf(fmt.format(Date(rec.dateMillis)), waktu.label(isEn), note, rec.recordedBy.ifBlank { "-" }, st.label(isEn)),
                isAlt = idx % 2 == 1,
                statusColIndex = 4,
                statusColors = colors
            )
        }
        if (sorted.size > maxRows) {
            writer.drawCaption(
                if (isEn) "Showing latest $maxRows of ${sorted.size} prayer logs." else "Menampilkan $maxRows log terbaru dari total ${sorted.size} catatan sholat."
            )
        }
    }

    private fun drawChristianWorshipSection(
        writer: PortfolioCanvasWriter,
        records: List<ChristianWorshipRecord>,
        fmt: SimpleDateFormat,
        isEn: Boolean
    ) {
        val sorted = records.filter { !it.isDeleted }.sortedByDescending { it.activityDate }
        writer.drawSectionTitle(
            if (isEn) "CHRISTIAN WORSHIP & DEVOTION" else "CATATAN IBADAH KRISTEN",
            if (isEn) "${sorted.size} Logs" else "${sorted.size} Catatan"
        )
        if (sorted.isEmpty()) {
            writer.drawEmptyNotice(if (isEn) "No Christian worship records in this period." else "Belum ada catatan ibadah Kristen pada periode ini.")
            return
        }
        val gereja = sorted.count { it.activityType == ChristianWorshipRecord.TYPE_KE_GEREJA }
        val doaPagi = sorted.count { it.activityType == ChristianWorshipRecord.TYPE_DOA_PAGI }
        val doaMalam = sorted.count { it.activityType == ChristianWorshipRecord.TYPE_DOA_MALAM }
        val extra = sorted.count { ChristianWorshipHelper.isExtraType(it.activityType) }
        writer.drawMiniSummaryStrip(
            listOf(
                (if (isEn) "Total" else "Total") to "${sorted.size}",
                (if (isEn) "Morning Prayer" else "Doa Pagi") to "$doaPagi",
                (if (isEn) "Evening Prayer" else "Doa Malam") to "$doaMalam",
                (if (isEn) "Church" else "Ke Gereja") to "$gereja",
                (if (isEn) "Reflection" else "Ayat/Doa") to "$extra"
            )
        )
        val cols = listOf(
            TableCol(if (isEn) "Date" else "Tanggal", 56f),
            TableCol(if (isEn) "Activity" else "Jenis Ibadah", 112f),
            TableCol(if (isEn) "Title & Notes" else "Judul & Catatan", 268f),
            TableCol(if (isEn) "Mentor" else "Pembimbing", 95f)
        )
        val maxRows = 16
        writer.drawTableHeader(cols)
        sorted.take(maxRows).forEachIndexed { idx, rec ->
            val desc = listOf(rec.title.trim(), rec.notes.trim()).filter { it.isNotBlank() }.joinToString(" — ").ifBlank { "-" }
            writer.drawTableRow(
                cols = cols,
                values = listOf(fmt.format(Date(rec.activityDate)), ChristianWorshipHelper.activityLabel(rec.activityType, isEn), desc, rec.waliName.ifBlank { "-" }),
                isAlt = idx % 2 == 1
            )
        }
        if (sorted.size > maxRows) {
            writer.drawCaption(if (isEn) "Showing latest $maxRows of ${sorted.size} worship logs." else "Menampilkan $maxRows log terbaru dari total ${sorted.size} catatan ibadah.")
        }
    }

    private fun drawHinduWorshipSection(
        writer: PortfolioCanvasWriter,
        records: List<HinduWorshipRecord>,
        fmt: SimpleDateFormat,
        isEn: Boolean
    ) {
        val sorted = records.filter { !it.isDeleted }.sortedByDescending { it.activityDate }
        writer.drawSectionTitle(
            if (isEn) "HINDU WORSHIP & DHARMA" else "CATATAN IBADAH HINDU",
            if (isEn) "${sorted.size} Logs" else "${sorted.size} Catatan"
        )
        if (sorted.isEmpty()) {
            writer.drawEmptyNotice(if (isEn) "No Hindu worship records in this period." else "Belum ada catatan ibadah Hindu pada periode ini.")
            return
        }
        val triSandhya = sorted.count { HinduWorshipHelper.isTriSandhya(it.activityType) }
        val pura = sorted.count { it.activityType == HinduWorshipRecord.TYPE_SEMBAHYANG_PURA }
        val extra = sorted.count { HinduWorshipHelper.isExtraType(it.activityType) }
        writer.drawMiniSummaryStrip(
            listOf(
                (if (isEn) "Total" else "Total") to "${sorted.size}",
                "Tri Sandhya" to "$triSandhya",
                (if (isEn) "Temple" else "Pura") to "$pura",
                (if (isEn) "Sloka & Seva" else "Sloka & Seva") to "$extra"
            )
        )
        val cols = listOf(
            TableCol(if (isEn) "Date" else "Tanggal", 56f),
            TableCol(if (isEn) "Activity" else "Jenis Ibadah", 116f),
            TableCol(if (isEn) "Title & Notes" else "Judul & Catatan", 264f),
            TableCol(if (isEn) "Mentor" else "Pembimbing", 95f)
        )
        val maxRows = 16
        writer.drawTableHeader(cols)
        sorted.take(maxRows).forEachIndexed { idx, rec ->
            val desc = listOf(rec.title.trim(), rec.notes.trim()).filter { it.isNotBlank() }.joinToString(" — ").ifBlank { "-" }
            writer.drawTableRow(
                cols = cols,
                values = listOf(fmt.format(Date(rec.activityDate)), HinduWorshipHelper.activityLabel(rec.activityType, isEn), desc, rec.waliName.ifBlank { "-" }),
                isAlt = idx % 2 == 1
            )
        }
        if (sorted.size > maxRows) {
            writer.drawCaption(if (isEn) "Showing latest $maxRows of ${sorted.size} worship logs." else "Menampilkan $maxRows log terbaru dari total ${sorted.size} catatan ibadah.")
        }
    }

    private fun drawFastingSection(
        writer: PortfolioCanvasWriter,
        records: List<FastingRecord>,
        fmt: SimpleDateFormat,
        isEn: Boolean
    ) {
        val sorted = records.sortedByDescending { if (it.sessionDate > 0L) it.sessionDate else it.createdAt }
        writer.drawSectionTitle(
            if (isEn) "FASTING RECORD (PUASA)" else "CATATAN IBADAH PUASA",
            if (isEn) "${sorted.size} Sessions" else "${sorted.size} Sesi"
        )
        if (sorted.isEmpty()) {
            writer.drawEmptyNotice(if (isEn) "No fasting sessions recorded in this period." else "Belum ada catatan puasa pada periode ini.")
            return
        }
        val sahur = sorted.count { it.isSahurChecked }
        val buka = sorted.count { it.isBukaChecked }
        val full = sorted.count { it.isSahurChecked && it.isBukaChecked }
        writer.drawMiniSummaryStrip(
            listOf(
                (if (isEn) "Sessions" else "Total Sesi") to "${sorted.size}",
                "Sahur" to "$sahur",
                (if (isEn) "Iftar" else "Buka") to "$buka",
                (if (isEn) "Full Day" else "Tuntas") to "$full"
            )
        )
        val cols = listOf(
            TableCol(if (isEn) "Date" else "Tanggal", 56f),
            TableCol(if (isEn) "Session" else "Nama Sesi", 170f),
            TableCol("Sahur", 58f, Paint.Align.CENTER),
            TableCol(if (isEn) "Iftar" else "Buka", 58f, Paint.Align.CENTER),
            TableCol(if (isEn) "Notes" else "Catatan", 189f)
        )
        val maxRows = 14
        writer.drawTableHeader(cols)
        sorted.take(maxRows).forEachIndexed { idx, rec ->
            val dt = if (rec.sessionDate > 0L) rec.sessionDate else rec.createdAt
            writer.drawTableRow(
                cols = cols,
                values = listOf(
                    fmt.format(Date(dt)),
                    rec.sessionTitle.ifBlank { if (isEn) "Fasting Session" else "Sesi Puasa" },
                    if (rec.isSahurChecked) "✓" else "-",
                    if (rec.isBukaChecked) "✓" else "-",
                    rec.notes.ifBlank { "-" }
                ),
                isAlt = idx % 2 == 1
            )
        }
        if (sorted.size > maxRows) {
            writer.drawCaption(if (isEn) "Showing latest $maxRows of ${sorted.size} fasting records." else "Menampilkan $maxRows sesi terbaru dari total ${sorted.size} catatan puasa.")
        }
    }

    private fun drawHaidSection(
        writer: PortfolioCanvasWriter,
        records: List<HaidRecord>,
        fmt: SimpleDateFormat,
        isEn: Boolean
    ) {
        val sorted = records.sortedByDescending { it.startDate }
        writer.drawSectionTitle(
            if (isEn) "MENSTRUATION / FIQH LOG" else "CATATAN FIQIH HAID (PRIVAT)",
            if (isEn) "Confidential • ${sorted.size}" else "Privat • ${sorted.size}"
        )
        if (sorted.isEmpty()) {
            writer.drawEmptyNotice(if (isEn) "No records in this period." else "Tidak ada catatan haid pada periode ini.")
            return
        }
        val cols = listOf(
            TableCol(if (isEn) "Start" else "Mulai", 62f),
            TableCol(if (isEn) "End / Pure" else "Selesai / Suci", 68f),
            TableCol(if (isEn) "Days" else "Durasi", 54f, Paint.Align.CENTER),
            TableCol(if (isEn) "Symptoms / Notes" else "Keluhan / Catatan", 268f),
            TableCol("Status", 79f, Paint.Align.CENTER)
        )
        writer.drawTableHeader(cols)
        sorted.take(12).forEachIndexed { idx, rec ->
            val endStr = rec.effectiveEndDate?.let { fmt.format(Date(it)) } ?: "-"
            val note = listOf(rec.symptoms.trim(), rec.notes.trim()).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { "-" }
            val statusStr = if (rec.isActive) (if (isEn) "Active" else "Aktif Haid") else (if (isEn) "Completed" else "Suci")
            writer.drawTableRow(
                cols = cols,
                values = listOf(fmt.format(Date(rec.startDate)), endStr, "${rec.durationDays} hr", note, statusStr),
                isAlt = idx % 2 == 1,
                statusColIndex = 4,
                statusColors = if (rec.isActive) (COLOR_ROSE_BG to COLOR_ROSE) else (COLOR_EMERALD_BG to COLOR_EMERALD)
            )
        }
    }

    private fun drawActivityAttendanceSection(
        writer: PortfolioCanvasWriter,
        records: List<ActivityAttendanceRecord>,
        fmt: SimpleDateFormat,
        isEn: Boolean
    ) {
        val sorted = records.filter { !it.isDeleted }.sortedByDescending { it.activityDate }
        writer.drawSectionTitle(
            if (isEn) "ACTIVITY ATTENDANCE" else "KEHADIRAN KEGIATAN",
            if (isEn) "${sorted.size} Records" else "${sorted.size} Catatan"
        )
        if (sorted.isEmpty()) {
            writer.drawEmptyNotice(if (isEn) "No activity attendance records in this period." else "Belum ada absensi kegiatan pada periode ini.")
            return
        }
        val hadir = sorted.count { it.status.equals(ActivityAttendanceStatus.HADIR.code, true) }
        val izin = sorted.count { it.status.equals(ActivityAttendanceStatus.IZIN.code, true) }
        val sakit = sorted.count { it.status.equals(ActivityAttendanceStatus.SAKIT.code, true) }
        val alfa = sorted.count { it.status.equals(ActivityAttendanceStatus.ALFA.code, true) }
        val pct = (hadir * 100f / sorted.size).roundToInt()

        writer.drawMiniSummaryStrip(
            listOf(
                (if (isEn) "Present" else "Hadir") to "$hadir ($pct%)",
                (if (isEn) "Excused" else "Izin") to "$izin",
                (if (isEn) "Sick" else "Sakit") to "$sakit",
                (if (isEn) "Absent" else "Alfa") to "$alfa"
            )
        )
        val cols = listOf(
            TableCol(if (isEn) "Date" else "Tanggal", 56f),
            TableCol(if (isEn) "Category" else "Kategori Kegiatan", 132f),
            TableCol(if (isEn) "Session / Notes" else "Sesi / Catatan", 268f),
            TableCol("Status", 75f, Paint.Align.CENTER)
        )
        val maxRows = 15
        writer.drawTableHeader(cols)
        sorted.take(maxRows).forEachIndexed { idx, rec ->
            val st = ActivityAttendanceStatus.fromCode(rec.status)
            val desc = listOf(rec.sessionTitle.trim(), rec.notes.trim()).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { "-" }
            val colors = when (st) {
                ActivityAttendanceStatus.HADIR -> COLOR_EMERALD_BG to COLOR_EMERALD
                ActivityAttendanceStatus.ALFA -> COLOR_ROSE_BG to COLOR_ROSE
                else -> COLOR_AMBER_BG to COLOR_AMBER
            }
            writer.drawTableRow(
                cols = cols,
                values = listOf(fmt.format(Date(rec.activityDate)), rec.categoryName.ifBlank { "-" }, desc, st.label(isEn)),
                isAlt = idx % 2 == 1,
                statusColIndex = 3,
                statusColors = colors
            )
        }
        if (sorted.size > maxRows) {
            writer.drawCaption(if (isEn) "Showing latest $maxRows of ${sorted.size} attendance logs." else "Menampilkan $maxRows log terbaru dari total ${sorted.size} absensi kegiatan.")
        }
    }

    private fun drawDisciplineSection(
        writer: PortfolioCanvasWriter,
        records: List<PelanggaranRecord>,
        student: ChildStudent,
        fmt: SimpleDateFormat,
        isEn: Boolean
    ) {
        val sorted = records.sortedByDescending { if (it.incidentDate > 0L) it.incidentDate else it.createdAt }
        writer.drawSectionTitle(
            if (isEn) "DISCIPLINE & APPRECIATION" else "KEDISIPLINAN & APRESIASI",
            if (isEn) "${sorted.size} Entries" else "${sorted.size} Catatan"
        )
        if (sorted.isEmpty()) {
            writer.drawEmptyNotice(if (isEn) "No discipline or reward records in this period. Great standing!" else "Tidak ada catatan pelanggaran pada periode ini. Kedisiplinan terjaga dengan baik.")
            return
        }
        val summary = PelanggaranHelper.computeStudentSummary(sorted, student)
        writer.drawMiniSummaryStrip(
            listOf(
                (if (isEn) "Net Points" else "Total Poin") to "${summary.totalPoints}",
                (if (isEn) "Appreciation" else "Poin Kebaikan") to "+${summary.appreciationPoints}",
                (if (isEn) "Stage" else "Tahap Pembinaan") to (if (isEn) summary.thresholdBand.titleEn else summary.thresholdBand.titleId).take(26)
            )
        )
        val cols = listOf(
            TableCol(if (isEn) "Date" else "Tanggal", 56f),
            TableCol(if (isEn) "Code" else "Kode", 44f, Paint.Align.CENTER),
            TableCol(if (isEn) "Description & Location" else "Uraian & Lokasi", 272f),
            TableCol(if (isEn) "Pts" else "Poin", 48f, Paint.Align.CENTER),
            TableCol(if (isEn) "Category" else "Kategori", 111f, Paint.Align.CENTER)
        )
        val maxRows = 16
        writer.drawTableHeader(cols)
        sorted.take(maxRows).forEachIndexed { idx, rec ->
            val cat = PedomanRiskCategory.fromCode(rec.riskCategory)
            val dt = if (rec.incidentDate > 0L) rec.incidentDate else rec.createdAt
            val desc = listOf(rec.title.trim(), rec.location.trim().takeIf { it.isNotBlank() }?.let { "($it)" }.orEmpty())
                .filter { it.isNotBlank() }
                .joinToString(" ")
                .ifBlank { rec.chronology.ifBlank { "-" } }
            val ptsStr = if (cat.isReward) "+${kotlin.math.abs(rec.points)}" else "${rec.points}"
            val catLabel = if (isEn) cat.labelEn else cat.labelId
            val colors = when (cat) {
                PedomanRiskCategory.REWARD -> COLOR_TEAL_BG to COLOR_TEAL
                PedomanRiskCategory.BERAT -> COLOR_ROSE_BG to COLOR_ROSE
                PedomanRiskCategory.SEDANG -> COLOR_AMBER_BG to COLOR_AMBER
                PedomanRiskCategory.RINGAN -> COLOR_EMERALD_BG to COLOR_EMERALD
            }
            writer.drawTableRow(
                cols = cols,
                values = listOf(fmt.format(Date(dt)), rec.ruleCode.ifBlank { "-" }, desc, ptsStr, catLabel),
                isAlt = idx % 2 == 1,
                statusColIndex = 4,
                statusColors = colors
            )
        }
        if (sorted.size > maxRows) {
            writer.drawCaption(if (isEn) "Showing latest $maxRows of ${sorted.size} entries." else "Menampilkan $maxRows catatan terbaru dari total ${sorted.size} riwayat kedisiplinan.")
        }
    }

    private fun drawCounselingSection(
        writer: PortfolioCanvasWriter,
        records: List<KonselingRecord>,
        fmt: SimpleDateFormat,
        isEn: Boolean
    ) {
        val sorted = records.sortedByDescending { it.sessionDate }
        writer.drawSectionTitle(
            if (isEn) "COUNSELING & GROWTH (PRIVATE)" else "CATATAN KONSELING & PEMBINAAN (PRIVAT)",
            if (isEn) "Owner Only • ${sorted.size}" else "Privat • ${sorted.size}"
        )
        if (sorted.isEmpty()) {
            writer.drawEmptyNotice(if (isEn) "No counseling notes recorded in this period." else "Belum ada catatan konseling pada periode ini.")
            return
        }
        val cols = listOf(
            TableCol(if (isEn) "Date" else "Tanggal", 56f),
            TableCol(if (isEn) "Topic" else "Topik", 84f),
            TableCol(if (isEn) "Summary & Follow-Up" else "Ringkasan & Tindak Lanjut", 316f),
            TableCol("Status", 75f, Paint.Align.CENTER)
        )
        sorted.take(12).forEachIndexed { idx, rec ->
            if (idx == 0) writer.drawTableHeader(cols)
            val isDone = KonselingHelper.isCompleted(rec.status)
            val desc = listOf(rec.title.trim(), rec.summary.trim(), rec.followUpPlan.trim().takeIf { it.isNotBlank() }?.let { "TL: $it" }.orEmpty())
                .filter { it.isNotBlank() }
                .joinToString(" • ")
                .ifBlank { "-" }
            writer.drawTableRow(
                cols = cols,
                values = listOf(
                    fmt.format(Date(rec.sessionDate)),
                    rec.topic.lowercase(Locale.ROOT).replaceFirstChar { it.uppercase() },
                    desc,
                    if (isDone) (if (isEn) "Done" else "Selesai") else (if (isEn) "Monitored" else "Dipantau")
                ),
                isAlt = idx % 2 == 1,
                statusColIndex = 3,
                statusColors = if (isDone) (COLOR_EMERALD_BG to COLOR_EMERALD) else (COLOR_INDIGO_BG to COLOR_INDIGO)
            )
        }
    }

    private fun drawParentVisitsSection(
        writer: PortfolioCanvasWriter,
        records: List<VisitRecord>,
        fmt: SimpleDateFormat,
        isEn: Boolean
    ) {
        val sorted = records.sortedByDescending { it.visitDate }
        writer.drawSectionTitle(
            if (isEn) "PARENT VISIT HISTORY" else "RIWAYAT KUNJUNGAN ORANG TUA",
            if (isEn) "${sorted.size} Visits" else "${sorted.size} Kunjungan"
        )
        if (sorted.isEmpty()) {
            writer.drawEmptyNotice(if (isEn) "No parent visits recorded in this period." else "Belum ada riwayat kunjungan orang tua pada periode ini.")
            return
        }
        val cols = listOf(
            TableCol(if (isEn) "Date" else "Tanggal", 56f),
            TableCol(if (isEn) "Visit Session" else "Sesi Kunjungan", 140f),
            TableCol(if (isEn) "Visitor / Relation" else "Pengunjung / Hubungan", 145f),
            TableCol(if (isEn) "Notes" else "Catatan", 190f)
        )
        val maxRows = 12
        writer.drawTableHeader(cols)
        sorted.take(maxRows).forEachIndexed { idx, rec ->
            val visitor = listOf(rec.visitorName.trim(), rec.visitorRelation.trim().takeIf { it.isNotBlank() }?.let { "($it)" }.orEmpty())
                .filter { it.isNotBlank() }
                .joinToString(" ")
                .ifBlank { "-" }
            writer.drawTableRow(
                cols = cols,
                values = listOf(
                    fmt.format(Date(rec.visitDate)),
                    rec.sessionTitle.ifBlank { if (isEn) "Parent Visit" else "Kunjungan" },
                    visitor,
                    rec.notes.ifBlank { "-" }
                ),
                isAlt = idx % 2 == 1
            )
        }
        if (sorted.size > maxRows) {
            writer.drawCaption(if (isEn) "Showing latest $maxRows of ${sorted.size} visits." else "Menampilkan $maxRows kunjungan terbaru dari total ${sorted.size} riwayat.")
        }
    }

    private fun drawHomeVisitsSection(
        writer: PortfolioCanvasWriter,
        reports: List<HomeVisitReport>,
        fmt: SimpleDateFormat,
        isEn: Boolean
    ) {
        val sorted = reports.sortedByDescending { it.visitDate }
        writer.drawSectionTitle(
            if (isEn) "HOME VISIT REPORTS" else "LAPORAN HOME VISIT",
            if (isEn) "${sorted.size} Reports" else "${sorted.size} Laporan"
        )
        if (sorted.isEmpty()) {
            writer.drawEmptyNotice(if (isEn) "No home visit reports in this period." else "Belum ada laporan home visit pada periode ini.")
            return
        }
        sorted.take(6).forEach { rep ->
            val header = "${rep.sessionTitle.ifBlank { if (isEn) "Home Visit" else "Home Visit" }} • ${fmt.format(Date(rep.visitDate))}"
            val meta = listOf(
                rep.parentName.trim().takeIf { it.isNotBlank() }?.let { (if (isEn) "Parent: " else "Ortu: ") + it }.orEmpty(),
                rep.officerName.trim().takeIf { it.isNotBlank() }?.let { (if (isEn) "Officer: " else "Petugas: ") + it }.orEmpty(),
                rep.studentAddress.trim()
            ).filter { it.isNotBlank() }.joinToString("  |  ")
            writer.drawInfoCard(
                title = header,
                subtitle = meta,
                body = rep.reportText.trim().ifBlank { "-" }
            )
        }
    }

    private fun drawSavingsSection(
        writer: PortfolioCanvasWriter,
        transactions: List<TabunganTransaction>,
        fmt: SimpleDateFormat,
        isEn: Boolean
    ) {
        val sorted = transactions.sortedByDescending { it.transactionDate }
        writer.drawSectionTitle(
            if (isEn) "STUDENT SAVINGS (PRIVATE)" else "RINGKASAN TABUNGAN SISWA",
            if (isEn) "${sorted.size} Transactions" else "${sorted.size} Transaksi"
        )
        if (sorted.isEmpty()) {
            writer.drawEmptyNotice(if (isEn) "No savings transactions recorded in this period." else "Belum ada transaksi tabungan pada periode ini.")
            return
        }
        val active = sorted.filter { it.status.equals(TabunganHelper.STATUS_ACTIVE, true) }
        val totalIn = active.filter { it.transactionType.equals(TabunganHelper.TYPE_IN, true) }.sumOf { it.amount }
        val totalOut = active.filter { it.transactionType.equals(TabunganHelper.TYPE_OUT, true) }.sumOf { it.amount }
        writer.drawMiniSummaryStrip(
            listOf(
                (if (isEn) "Total Deposit" else "Total Setor") to TabunganHelper.formatRupiah(totalIn),
                (if (isEn) "Total Withdraw" else "Total Tarik") to TabunganHelper.formatRupiah(totalOut),
                (if (isEn) "Net Balance" else "Saldo Periode") to TabunganHelper.formatRupiah(totalIn - totalOut)
            )
        )
        val cols = listOf(
            TableCol(if (isEn) "Date" else "Tanggal", 56f),
            TableCol(if (isEn) "Description" else "Keterangan", 252f),
            TableCol(if (isEn) "Type" else "Jenis", 74f, Paint.Align.CENTER),
            TableCol(if (isEn) "Amount" else "Nominal", 149f, Paint.Align.RIGHT)
        )
        val maxRows = 12
        writer.drawTableHeader(cols)
        sorted.take(maxRows).forEachIndexed { idx, tx ->
            val isIn = tx.transactionType.equals(TabunganHelper.TYPE_IN, true)
            val isCancelled = tx.status.equals(TabunganHelper.STATUS_CANCELLED, true)
            val desc = listOf(tx.title.trim(), tx.notes.trim()).filter { it.isNotBlank() }.joinToString(" — ").ifBlank { "-" }
            val typeLabel = when {
                isCancelled -> if (isEn) "Cancelled" else "Batal"
                isIn -> if (isEn) "Deposit" else "Setor"
                else -> if (isEn) "Withdraw" else "Tarik"
            }
            val colors = when {
                isCancelled -> COLOR_ROSE_BG to COLOR_ROSE
                isIn -> COLOR_EMERALD_BG to COLOR_EMERALD
                else -> COLOR_AMBER_BG to COLOR_AMBER
            }
            val sign = if (isCancelled) "" else if (isIn) "+ " else "- "
            writer.drawTableRow(
                cols = cols,
                values = listOf(fmt.format(Date(tx.transactionDate)), desc, typeLabel, "$sign${TabunganHelper.formatRupiah(tx.amount)}"),
                isAlt = idx % 2 == 1,
                statusColIndex = 2,
                statusColors = colors
            )
        }
        if (sorted.size > maxRows) {
            writer.drawCaption(if (isEn) "Showing latest $maxRows of ${sorted.size} transactions." else "Menampilkan $maxRows transaksi terbaru dari total ${sorted.size} transaksi.")
        }
    }

    private fun drawContactsAndExpectationsSection(
        writer: PortfolioCanvasWriter,
        student: ChildStudent,
        homeProfile: StudentHomeProfile?,
        expectations: List<ParentExpectation>,
        dateFmt: SimpleDateFormat,
        isEn: Boolean
    ) {
        writer.drawSectionTitle(
            if (isEn) "PARENT CONTACTS & EXPECTATIONS" else "KONTAK ORANG TUA & HARAPAN KELUARGA",
            ""
        )
        val phones = buildList {
            if (student.parentPhone.isNotBlank()) add((if (isEn) "Primary" else "Utama") + ": " + student.parentPhone.trim())
            homeProfile?.phones.orEmpty().forEach { p ->
                val line = "${p.label.ifBlank { if (isEn) "Phone" else "Kontak" }}: ${p.phone.trim()}"
                if (p.phone.isNotBlank() && none { it.contains(p.phone.trim()) }) add(line)
            }
            if (student.emergencyContact.isNotBlank() && none { it.contains(student.emergencyContact.trim()) }) {
                add((if (isEn) "Emergency" else "Darurat") + ": " + student.emergencyContact.trim())
            }
        }
        if (phones.isNotEmpty()) {
            writer.drawInfoCard(
                title = if (isEn) "Family Contact Directory" else "Daftar Kontak Orang Tua / Wali",
                subtitle = if (student.motherName.isNotBlank()) (if (isEn) "Mother: ${student.motherName}" else "Ibu Kandung: ${student.motherName}") else "",
                body = phones.joinToString("   •   ")
            )
        }
        val sortedExp = expectations.sortedByDescending { it.createdAt }
        if (sortedExp.isEmpty() && phones.isEmpty()) {
            writer.drawEmptyNotice(if (isEn) "No saved parent contacts or expectations yet." else "Belum ada kontak tambahan atau harapan orang tua yang tercatat.")
            return
        }
        sortedExp.take(3).forEach { exp ->
            val focuses = ParentExpectationHelper.parseFocusList(exp.characterFocusCsv)
                .map { ParentExpectationHelper.displayFocusLabel(it, isEn) }
                .joinToString(", ")
            val bodyParts = buildList {
                if (focuses.isNotBlank()) add((if (isEn) "Character Focus: " else "Fokus Karakter: ") + focuses)
                if (exp.characterExpectation.isNotBlank()) add((if (isEn) "Expectation: " else "Harapan: ") + exp.characterExpectation.trim())
                if (exp.parentPrayerMessage.isNotBlank()) add((if (isEn) "Prayer & Message: " else "Doa & Pesan: ") + exp.parentPrayerMessage.trim())
                if (exp.waliFollowUpNote.isNotBlank()) add((if (isEn) "Wali Note: " else "Tindak Lanjut Wali: ") + exp.waliFollowUpNote.trim())
            }
            writer.drawInfoCard(
                title = (if (isEn) "Parent Expectation" else "Harapan Orang Tua") +
                    if (exp.parentName.isNotBlank()) " — ${exp.parentName}" else "",
                subtitle = dateFmt.format(Date(exp.createdAt)),
                body = bodyParts.joinToString("\n").ifBlank { "-" }
            )
        }
    }

    private fun maskSensitiveId(raw: String, hide: Boolean): String {
        val clean = raw.trim()
        if (clean.isBlank()) return "-"
        if (!hide) return clean
        if (clean.length <= 6) return "••••••"
        return clean.take(4) + "••••••••" + clean.takeLast(4)
    }

    private fun decodeRes(context: Context, resId: Int): Bitmap? {
        return runCatching { BitmapFactory.decodeResource(context.resources, resId) }.getOrNull()
    }

    private fun loadStudentPhotoBitmap(context: Context, student: ChildStudent): Bitmap? {
        // 1. Check local cached student photo if any URL is a local path
        val candidates = linkedSetOf<String>()
        val primary = student.photoUrl.trim()
        val fallback = student.photoFallbackUrl.trim()
        if (primary.isNotBlank()) candidates.add(primary)
        if (fallback.isNotBlank()) candidates.add(fallback)

        // Try R2 -> PocketBase fallback rewrite if applicable
        val pbBase = PocketBaseConfig.getBaseUrl(context).trimEnd('/')
        if (primary.contains(".r2.dev", ignoreCase = true) || primary.contains("/students/", ignoreCase = true)) {
            if (fallback.isBlank() && pbBase.isNotBlank()) {
                primary.toHttpUrlOrNull()?.let { http ->
                    val segs = http.pathSegments
                    if (segs.size >= 2) {
                        val fileName = segs.last()
                        val alt = "$pbBase/api/files/students/${fileName}"
                        // Only valid if actual PocketBase URL provided in fallback; keeping safe
                        if (alt.startsWith("http")) Unit
                    }
                }
            }
        }

        for (src in candidates) {
            // Local file
            if (!src.startsWith("http://", true) && !src.startsWith("https://", true)) {
                val f = File(src)
                if (f.exists() && f.length() > 0L) {
                    val bmp = decodeSampledBitmap(f.readBytes())
                    if (bmp != null) return bmp
                }
                continue
            }
            // Remote URL with clean Android UA
            val bmp = runCatching {
                val req = Request.Builder()
                    .url(src)
                    .header("User-Agent", DEFAULT_ANDROID_UA)
                    .build()
                photoClient.newCall(req).execute().use { resp ->
                    if (!resp.isSuccessful) return@use null
                    val bytes = resp.body?.bytes() ?: return@use null
                    decodeSampledBitmap(bytes)
                }
            }.getOrNull()
            if (bmp != null) return bmp
        }
        return null
    }

    private fun decodeSampledBitmap(bytes: ByteArray, reqWidth: Int = 360, reqHeight: Int = 460): Bitmap? {
        if (bytes.isEmpty()) return null
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null
        var sample = 1
        while (bounds.outWidth / sample > reqWidth * 2 || bounds.outHeight / sample > reqHeight * 2) {
            sample *= 2
        }
        val opts = BitmapFactory.Options().apply { inSampleSize = sample }
        return runCatching { BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts) }.getOrNull()
    }

    fun openPortfolioPdf(context: Context, pdfFile: File) {
        val isEn = AppLanguageManager.getLanguage(context) == AppLanguage.ENGLISH
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", pdfFile)
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, "application/pdf")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(
                Intent.createChooser(intent, if (isEn) "Open Student Portfolio PDF" else "Buka Portofolio Siswa (PDF)")
            )
        } catch (e: Exception) {
            Toast.makeText(
                context,
                if (isEn) "No PDF viewer found: ${e.message}" else "Tidak ditemukan aplikasi pembuka PDF: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    fun printPortfolioPdf(context: Context, pdfFile: File, studentName: String) {
        val isEn = AppLanguageManager.getLanguage(context) == AppLanguage.ENGLISH
        try {
            val printManager = context.getSystemService(Context.PRINT_SERVICE) as? PrintManager
            if (printManager == null) {
                openPortfolioPdf(context, pdfFile)
                return
            }
            val jobName = (if (isEn) "Student Portfolio - " else "Portofolio Siswa - ") + studentName
            val adapter = object : PrintDocumentAdapter() {
                override fun onLayout(
                    oldAttributes: PrintAttributes?,
                    newAttributes: PrintAttributes?,
                    cancellationSignal: CancellationSignal?,
                    callback: LayoutResultCallback?,
                    extras: Bundle?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback?.onLayoutCancelled()
                        return
                    }
                    val info = PrintDocumentInfo.Builder(pdfFile.name)
                        .setContentType(PrintDocumentInfo.CONTENT_TYPE_DOCUMENT)
                        .setPageCount(PrintDocumentInfo.PAGE_COUNT_UNKNOWN)
                        .build()
                    callback?.onLayoutFinished(info, true)
                }

                override fun onWrite(
                    pages: Array<out PageRange>?,
                    destination: ParcelFileDescriptor?,
                    cancellationSignal: CancellationSignal?,
                    callback: WriteResultCallback?
                ) {
                    if (cancellationSignal?.isCanceled == true) {
                        callback?.onWriteCancelled()
                        return
                    }
                    try {
                        val destFd = destination ?: run {
                            callback?.onWriteFailed(if (isEn) "Print target unavailable" else "Tujuan cetak tidak tersedia")
                            return
                        }
                        FileInputStream(pdfFile).use { input ->
                            FileOutputStream(destFd.fileDescriptor).use { output ->
                                input.copyTo(output)
                            }
                        }
                        callback?.onWriteFinished(arrayOf(PageRange.ALL_PAGES))
                    } catch (e: Exception) {
                        callback?.onWriteFailed(e.message ?: "Gagal menulis dokumen cetak")
                    }
                }
            }
            val attrs = PrintAttributes.Builder()
                .setMediaSize(PrintAttributes.MediaSize.ISO_A4)
                .setColorMode(PrintAttributes.COLOR_MODE_COLOR)
                .build()
            printManager.print(jobName, adapter, attrs)
        } catch (e: Exception) {
            openPortfolioPdf(context, pdfFile)
        }
    }

    fun sharePortfolioPdf(context: Context, pdfFile: File, studentName: String, schoolName: String) {
        val isEn = AppLanguageManager.getLanguage(context) == AppLanguage.ENGLISH
        try {
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", pdfFile)
            val cleanSchool = schoolName.ifBlank { "Sekolah Rakyat" }
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "application/pdf"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(
                    Intent.EXTRA_SUBJECT,
                    if (isEn) "Student Portfolio - $studentName ($cleanSchool)" else "Portofolio Siswa - $studentName ($cleanSchool)"
                )
                putExtra(
                    Intent.EXTRA_TEXT,
                    if (isEn) {
                        "Official Student Development Portfolio PDF for $studentName from $cleanSchool."
                    } else {
                        "Dokumen Resmi Portofolio Perkembangan Siswa atas nama $studentName dari $cleanSchool."
                    }
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(
                Intent.createChooser(intent, if (isEn) "Share Portfolio PDF" else "Bagikan Portofolio PDF")
            )
        } catch (e: Exception) {
            Toast.makeText(
                context,
                if (isEn) "Failed to share PDF: ${e.message}" else "Gagal membagikan PDF: ${e.message}",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    private data class TableCol(
        val title: String,
        val width: Float,
        val align: Paint.Align = Paint.Align.LEFT
    )

    private data class KpiItem(
        val label: String,
        val value: String,
        val sub: String,
        val accentColor: Int
    )

    private class PortfolioCanvasWriter(
        private val document: PdfDocument,
        private val schoolName: String,
        private val studentName: String,
        private val printDate: String,
        private val isEn: Boolean
    ) {
        private var currentPage: PdfDocument.Page? = null
        private var canvas: Canvas = Canvas()
        private var pageNumber = 0
        var y = MARGIN_TOP

        private val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG)
        private val strokePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 0.7f
        }
        private val textPaint = TextPaint(Paint.ANTI_ALIAS_FLAG)

        fun startFirstPage() {
            newPage(drawRunningHeader = false)
        }

        private fun newPage(drawRunningHeader: Boolean) {
            currentPage?.let {
                drawFooter(it.canvas, pageNumber)
                document.finishPage(it)
            }
            pageNumber += 1
            val info = PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create()
            val page = document.startPage(info)
            currentPage = page
            canvas = page.canvas
            canvas.drawColor(Color.WHITE)

            if (drawRunningHeader) {
                // Subtle slim official top bar on pages 2+
                fillPaint.color = COLOR_NAVY
                canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 4f, fillPaint)
                fillPaint.color = COLOR_TEAL
                canvas.drawRect(0f, 4f, PAGE_WIDTH.toFloat(), 6f, fillPaint)

                textPaint.apply {
                    color = COLOR_NAVY
                    textSize = 8f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = Paint.Align.LEFT
                }
                canvas.drawText(
                    ellipsize(if (isEn) "STUDENT PORTFOLIO  •  $studentName" else "PORTOFOLIO SISWA  •  $studentName", 340f),
                    MARGIN_L,
                    22f,
                    textPaint
                )
                textPaint.apply {
                    color = COLOR_TEXT_LIGHT
                    textSize = 7.5f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    textAlign = Paint.Align.RIGHT
                }
                canvas.drawText(ellipsize(schoolName, 180f), PAGE_WIDTH - MARGIN_R, 22f, textPaint)

                strokePaint.color = COLOR_HAIRLINE
                canvas.drawLine(MARGIN_L, 28f, PAGE_WIDTH - MARGIN_R, 28f, strokePaint)
                y = 40f
            } else {
                y = MARGIN_TOP
            }
        }

        private fun drawFooter(c: Canvas, pNum: Int) {
            val fy = PAGE_HEIGHT - 22f
            strokePaint.color = COLOR_HAIRLINE
            strokePaint.strokeWidth = 0.6f
            c.drawLine(MARGIN_L, fy - 10f, PAGE_WIDTH - MARGIN_R, fy - 10f, strokePaint)

            textPaint.apply {
                color = COLOR_TEXT_LIGHT
                textSize = 7f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                textAlign = Paint.Align.LEFT
            }
            val leftText = if (isEn) {
                "Official Student Portfolio • $schoolName • Printed $printDate"
            } else {
                "Dokumen Resmi Portofolio Siswa • $schoolName • Dicetak $printDate"
            }
            c.drawText(ellipsize(leftText, 410f), MARGIN_L, fy, textPaint)

            textPaint.apply {
                color = COLOR_NAVY
                textSize = 7.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
            }
            c.drawText(if (isEn) "Page $pNum" else "Halaman $pNum", PAGE_WIDTH - MARGIN_R, fy, textPaint)
        }

        fun ensureSpace(neededHeight: Float) {
            if (y + neededHeight > MAX_Y) {
                newPage(drawRunningHeader = true)
            }
        }

        fun finishCurrentPage() {
            currentPage?.let {
                drawFooter(it.canvas, pageNumber)
                document.finishPage(it)
            }
            currentPage = null
        }

        fun drawOfficialHeader(
            schoolProfile: SchoolProfile,
            logoKemensos: Bitmap?,
            logoSekolah: Bitmap?,
            logoSrCare: Bitmap?,
            periodLabel: String,
            printTimestamp: String
        ) {
            // Top official accent stripe
            fillPaint.color = COLOR_NAVY
            canvas.drawRect(0f, 0f, PAGE_WIDTH.toFloat(), 7f, fillPaint)
            fillPaint.color = COLOR_TEAL
            canvas.drawRect(0f, 7f, PAGE_WIDTH.toFloat(), 10f, fillPaint)

            val headerTop = 22f
            val logoSize = 36f
            // Left logo
            logoKemensos?.let { drawBitmapFit(it, RectF(MARGIN_L, headerTop, MARGIN_L + logoSize, headerTop + logoSize)) }
            // Right logos
            if (logoSekolah != null) {
                drawBitmapFit(logoSekolah, RectF(PAGE_WIDTH - MARGIN_R - logoSize, headerTop, PAGE_WIDTH - MARGIN_R, headerTop + logoSize))
            } else if (logoSrCare != null) {
                drawBitmapFit(logoSrCare, RectF(PAGE_WIDTH - MARGIN_R - logoSize, headerTop, PAGE_WIDTH - MARGIN_R, headerTop + logoSize))
            }

            // Centered letterhead
            val centerX = PAGE_WIDTH / 2f
            textPaint.apply {
                color = COLOR_TEAL
                textSize = 7.2f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(
                if (isEn) "MINISTRY OF SOCIAL AFFAIRS  •  SEKOLAH RAKYAT" else "KEMENTERIAN SOSIAL RI  •  PROGRAM SEKOLAH RAKYAT",
                centerX,
                headerTop + 9f,
                textPaint
            )
            textPaint.apply {
                color = COLOR_NAVY
                textSize = 12.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(
                ellipsize(schoolProfile.schoolName.trim().ifBlank { "Sekolah Rakyat" }.uppercase(Locale.ROOT), CONTENT_W - 104f),
                centerX,
                headerTop + 23f,
                textPaint
            )
            val addrLine = listOf(schoolProfile.address.trim(), schoolProfile.city.trim())
                .filter { it.isNotBlank() }
                .joinToString(" • ")
                .ifBlank { "Kode Satuan: ${schoolProfile.tenantCode.ifBlank { "-" }}" }
            textPaint.apply {
                color = COLOR_TEXT_MUTED
                textSize = 7.2f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(ellipsize(addrLine, CONTENT_W - 104f), centerX, headerTop + 34f, textPaint)

            // Double divider rule
            strokePaint.color = COLOR_NAVY
            strokePaint.strokeWidth = 1.4f
            canvas.drawLine(MARGIN_L, headerTop + 44f, PAGE_WIDTH - MARGIN_R, headerTop + 44f, strokePaint)
            strokePaint.color = COLOR_TEAL
            strokePaint.strokeWidth = 0.6f
            canvas.drawLine(MARGIN_L, headerTop + 46.5f, PAGE_WIDTH - MARGIN_R, headerTop + 46.5f, strokePaint)

            // Title Banner
            val bannerTop = headerTop + 55f
            val bannerH = 44f
            val bannerRect = RectF(MARGIN_L, bannerTop, PAGE_WIDTH - MARGIN_R, bannerTop + bannerH)
            fillPaint.color = COLOR_NAVY
            canvas.drawRoundRect(bannerRect, 6f, 6f, fillPaint)
            // Decorative teal side accent on banner
            fillPaint.color = COLOR_TEAL
            canvas.drawRoundRect(RectF(MARGIN_L, bannerTop, MARGIN_L + 6f, bannerTop + bannerH), 3f, 3f, fillPaint)

            textPaint.apply {
                color = Color.WHITE
                textSize = 13.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.LEFT
            }
            canvas.drawText(
                if (isEn) "STUDENT DEVELOPMENT PORTFOLIO" else "PORTOFOLIO PERKEMBANGAN SISWA",
                MARGIN_L + 16f,
                bannerTop + 19f,
                textPaint
            )
            textPaint.apply {
                color = Color.parseColor("#CBD5E1")
                textSize = 7.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                textAlign = Paint.Align.LEFT
            }
            val subText = if (isEn) {
                "Period: $periodLabel   •   Printed: $printTimestamp"
            } else {
                "Periode Laporan: $periodLabel   •   Dicetak: $printTimestamp"
            }
            canvas.drawText(subText, MARGIN_L + 16f, bannerTop + 33f, textPaint)

            // Small sr_care badge inside banner right
            logoSrCare?.let {
                drawBitmapFit(it, RectF(PAGE_WIDTH - MARGIN_R - 36f, bannerTop + 7f, PAGE_WIDTH - MARGIN_R - 10f, bannerTop + 37f))
            }

            y = bannerTop + bannerH + 14f
        }

        fun drawSectionTitle(title: String, badge: String) {
            ensureSpace(34f)
            // Accent bar
            fillPaint.color = COLOR_TEAL
            canvas.drawRoundRect(RectF(MARGIN_L, y, MARGIN_L + 3.5f, y + 13f), 1.5f, 1.5f, fillPaint)

            textPaint.apply {
                color = COLOR_NAVY
                textSize = 9.2f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.LEFT
            }
            canvas.drawText(title, MARGIN_L + 9f, y + 10f, textPaint)

            if (badge.isNotBlank()) {
                textPaint.apply {
                    textSize = 6.8f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = Paint.Align.RIGHT
                    color = COLOR_TEAL
                }
                val bw = textPaint.measureText(badge) + 12f
                val badgeRect = RectF(PAGE_WIDTH - MARGIN_R - bw, y - 0.5f, PAGE_WIDTH - MARGIN_R, y + 13.5f)
                fillPaint.color = COLOR_TEAL_BG
                canvas.drawRoundRect(badgeRect, 4f, 4f, fillPaint)
                strokePaint.color = Color.parseColor("#99F6E4")
                strokePaint.strokeWidth = 0.6f
                canvas.drawRoundRect(badgeRect, 4f, 4f, strokePaint)
                canvas.drawText(badge, PAGE_WIDTH - MARGIN_R - 6f, y + 9.2f, textPaint)
            }

            strokePaint.color = COLOR_HAIRLINE
            strokePaint.strokeWidth = 0.7f
            canvas.drawLine(MARGIN_L, y + 16.5f, PAGE_WIDTH - MARGIN_R, y + 16.5f, strokePaint)
            y += 23f
        }

        fun drawStudentIdentityCard(
            student: ChildStudent,
            studentPhoto: Bitmap?,
            waliName: String,
            hideSensitiveIds: Boolean,
            isEn: Boolean
        ) {
            val cardH = 148f
            ensureSpace(cardH + 12f)

            val cardRect = RectF(MARGIN_L, y, PAGE_WIDTH - MARGIN_R, y + cardH)
            fillPaint.color = COLOR_SLATE_BG
            canvas.drawRoundRect(cardRect, 7f, 7f, fillPaint)
            strokePaint.color = COLOR_BORDER
            strokePaint.strokeWidth = 0.8f
            canvas.drawRoundRect(cardRect, 7f, 7f, strokePaint)

            // Photo frame
            val photoX = MARGIN_L + 12f
            val photoY = y + 12f
            val photoW = 74f
            val photoH = 96f
            val photoRect = RectF(photoX, photoY, photoX + photoW, photoY + photoH)
            fillPaint.color = Color.WHITE
            canvas.drawRoundRect(photoRect, 6f, 6f, fillPaint)
            if (studentPhoto != null) {
                canvas.save()
                val clipPath = Path().apply { addRoundRect(photoRect, 6f, 6f, Path.Direction.CW) }
                canvas.clipPath(clipPath)
                drawBitmapCenterCrop(studentPhoto, photoRect)
                canvas.restore()
            } else {
                fillPaint.color = COLOR_INDIGO_BG
                canvas.drawRoundRect(photoRect, 6f, 6f, fillPaint)
                val initials = student.name.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
                    .take(2).joinToString("") { it.first().uppercaseChar().toString() }.ifBlank { "S" }
                textPaint.apply {
                    color = COLOR_NAVY
                    textSize = 22f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(initials, photoRect.centerX(), photoRect.centerY() + 8f, textPaint)
            }
            strokePaint.color = COLOR_NAVY
            strokePaint.strokeWidth = 1f
            canvas.drawRoundRect(photoRect, 6f, 6f, strokePaint)

            // Small badge under photo
            val jenjang = FastingJenjangHelper.resolveJenjang(student).ifBlank { "-" }
            val badgeRect = RectF(photoX, photoY + photoH + 6f, photoX + photoW, photoY + photoH + 22f)
            fillPaint.color = COLOR_NAVY
            canvas.drawRoundRect(badgeRect, 4f, 4f, fillPaint)
            textPaint.apply {
                color = Color.WHITE
                textSize = 7f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(ellipsize("${student.classGrade.ifBlank { "-" }} • $jenjang", photoW - 6f), badgeRect.centerX(), badgeRect.centerY() + 2.5f, textPaint)

            // Right identity fields
            val infoX = photoX + photoW + 14f
            val infoW = PAGE_WIDTH - MARGIN_R - 12f - infoX

            textPaint.apply {
                color = COLOR_NAVY
                textSize = 12f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.LEFT
            }
            canvas.drawText(ellipsize(student.name.trim().ifBlank { "-" }.uppercase(Locale.ROOT), infoW), infoX, y + 23f, textPaint)

            val genderStr = if (student.gender.equals("P", true) || student.gender.contains("Perempuan", true) || student.gender.contains("Putri", true)) {
                if (isEn) "Female (Putri)" else "Perempuan (Putri)"
            } else {
                if (isEn) "Male (Putra)" else "Laki-laki (Putra)"
            }
            val religionStr = student.religion.trim().ifBlank { "Islam" }
            val birthStr = listOf(student.birthPlace.trim(), student.birthDate.trim()).filter { it.isNotBlank() }.joinToString(", ").ifBlank { "-" }
            val dormRoom = listOf(student.dormitory.trim(), student.roomNumber.trim().takeIf { it.isNotBlank() }?.let { "Kamar $it" }.orEmpty())
                .filter { it.isNotBlank() }.joinToString(" • ").ifBlank { "-" }
            val addrStr = listOf(student.address.trim(), student.district.trim().takeIf { it.isNotBlank() }?.let { "Kec. $it" }.orEmpty())
                .filter { it.isNotBlank() }.joinToString(", ").ifBlank { "-" }
            val healthStr = listOf(
                student.bloodType.trim().takeIf { it.isNotBlank() }?.let { "Gol. $it" }.orEmpty(),
                student.allergies.trim().takeIf { it.isNotBlank() }?.let { (if (isEn) "Allergy: " else "Alergi: ") + it }.orEmpty()
            ).filter { it.isNotBlank() }.joinToString(" • ").ifBlank { if (isEn) "None recorded" else "Tidak ada catatan" }

            val pairs = listOf(
                (if (isEn) "NIS / NISN" else "NIS / NISN") to student.nis.ifBlank { "-" },
                (if (isEn) "Gender / Age" else "JK / Usia") to "$genderStr (${student.age} th)",
                (if (isEn) "Dormitory / Room" else "Asrama / Kamar") to dormRoom,
                (if (isEn) "Religion" else "Agama") to religionStr,
                (if (isEn) "Birth Place/Date" else "Tempat, Tgl Lahir") to birthStr,
                (if (isEn) "Mother's Name" else "Nama Ibu") to student.motherName.ifBlank { "-" },
                "NIK" to maskSensitiveId(student.nik, hideSensitiveIds),
                "No. KK" to maskSensitiveId(student.noKk, hideSensitiveIds),
                (if (isEn) "Wali Asuh" else "Wali Asuh") to student.assignedWaliName.ifBlank { waliName.ifBlank { "-" } },
                (if (isEn) "Blood / Allergy" else "Darah / Alergi") to healthStr
            )

            val colGap = 12f
            val colW = (infoW - colGap) / 2f
            var rowY = y + 38f
            pairs.chunked(2).forEach { rowPairs ->
                rowPairs.forEachIndexed { cIdx, (label, value) ->
                    val cx = infoX + cIdx * (colW + colGap)
                    textPaint.apply {
                        color = COLOR_TEXT_LIGHT
                        textSize = 6.3f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        textAlign = Paint.Align.LEFT
                    }
                    canvas.drawText(label.uppercase(Locale.ROOT), cx, rowY, textPaint)
                    textPaint.apply {
                        color = COLOR_TEXT
                        textSize = 7.7f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                        textAlign = Paint.Align.LEFT
                    }
                    canvas.drawText(ellipsize(value, colW), cx, rowY + 9.2f, textPaint)
                }
                rowY += 18.5f
            }
            // Full width address line
            textPaint.apply {
                color = COLOR_TEXT_LIGHT
                textSize = 6.3f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.LEFT
            }
            canvas.drawText(if (isEn) "HOME ADDRESS" else "ALAMAT RUMAH", infoX, rowY + 1f, textPaint)
            textPaint.apply {
                color = COLOR_TEXT
                textSize = 7.6f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                textAlign = Paint.Align.LEFT
            }
            canvas.drawText(ellipsize(addrStr, infoW), infoX, rowY + 10.5f, textPaint)

            y += cardH + 14f
        }

        fun drawKpiGrid(items: List<KpiItem>) {
            if (items.isEmpty()) return
            val cols = min(items.size, 3)
            val gap = 8f
            val boxW = (CONTENT_W - gap * (cols - 1)) / cols
            val boxH = 44f
            items.chunked(cols).forEach { rowItems ->
                ensureSpace(boxH + 8f)
                rowItems.forEachIndexed { idx, item ->
                    val bx = MARGIN_L + idx * (boxW + gap)
                    val rect = RectF(bx, y, bx + boxW, y + boxH)
                    fillPaint.color = Color.WHITE
                    canvas.drawRoundRect(rect, 6f, 6f, fillPaint)
                    strokePaint.color = COLOR_BORDER
                    strokePaint.strokeWidth = 0.65f
                    canvas.drawRoundRect(rect, 6f, 6f, strokePaint)
                    // Top accent line
                    fillPaint.color = item.accentColor
                    canvas.drawRoundRect(RectF(bx, y, bx + boxW, y + 3.2f), 2f, 2f, fillPaint)

                    textPaint.apply {
                        color = COLOR_TEXT_LIGHT
                        textSize = 6.6f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        textAlign = Paint.Align.LEFT
                    }
                    canvas.drawText(ellipsize(item.label.uppercase(Locale.ROOT), boxW - 14f), bx + 8f, y + 14f, textPaint)

                    textPaint.apply {
                        color = COLOR_NAVY
                        textSize = 11.5f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        textAlign = Paint.Align.LEFT
                    }
                    canvas.drawText(ellipsize(item.value, boxW - 14f), bx + 8f, y + 28f, textPaint)

                    textPaint.apply {
                        color = COLOR_TEXT_MUTED
                        textSize = 6.7f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                        textAlign = Paint.Align.LEFT
                    }
                    canvas.drawText(ellipsize(item.sub, boxW - 14f), bx + 8f, y + 38.5f, textPaint)
                }
                y += boxH + 7f
            }
            y += 6f
        }

        fun drawMiniSummaryStrip(pairs: List<Pair<String, String>>) {
            if (pairs.isEmpty()) return
            val stripH = 26f
            ensureSpace(stripH + 8f)
            val rect = RectF(MARGIN_L, y, PAGE_WIDTH - MARGIN_R, y + stripH)
            fillPaint.color = COLOR_TEAL_BG
            canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
            strokePaint.color = Color.parseColor("#99F6E4")
            strokePaint.strokeWidth = 0.6f
            canvas.drawRoundRect(rect, 5f, 5f, strokePaint)

            val segW = CONTENT_W / pairs.size
            pairs.forEachIndexed { idx, (label, value) ->
                val sx = MARGIN_L + idx * segW
                if (idx > 0) {
                    strokePaint.color = Color.parseColor("#99F6E4")
                    canvas.drawLine(sx, y + 5f, sx, y + stripH - 5f, strokePaint)
                }
                textPaint.apply {
                    color = COLOR_TEAL
                    textSize = 6.1f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(ellipsize(label.uppercase(Locale.ROOT), segW - 8f), sx + segW / 2f, y + 10f, textPaint)
                textPaint.apply {
                    color = COLOR_NAVY
                    textSize = 7.8f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = Paint.Align.CENTER
                }
                canvas.drawText(ellipsize(value, segW - 8f), sx + segW / 2f, y + 20.5f, textPaint)
            }
            y += stripH + 6f
        }

        fun drawTableHeader(cols: List<TableCol>) {
            val h = 19f
            ensureSpace(h + 22f)
            fillPaint.color = COLOR_NAVY
            canvas.drawRoundRect(RectF(MARGIN_L, y, PAGE_WIDTH - MARGIN_R, y + h), 3.5f, 3.5f, fillPaint)

            var cx = MARGIN_L
            cols.forEach { col ->
                textPaint.apply {
                    color = Color.WHITE
                    textSize = 6.8f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                    textAlign = col.align
                }
                val tx = when (col.align) {
                    Paint.Align.CENTER -> cx + col.width / 2f
                    Paint.Align.RIGHT -> cx + col.width - 5f
                    else -> cx + 5f
                }
                canvas.drawText(ellipsize(col.title.uppercase(Locale.ROOT), col.width - 8f), tx, y + 12.2f, textPaint)
                cx += col.width
            }
            y += h
        }

        fun drawTableRow(
            cols: List<TableCol>,
            values: List<String>,
            isAlt: Boolean,
            statusColIndex: Int = -1,
            statusColors: Pair<Int, Int>? = null
        ) {
            val baseRowH = 19f
            ensureSpace(baseRowH + 4f)
            // Compute wrapped height for text columns (skip status pill)
            var maxLines = 1
            val layouts = cols.mapIndexed { idx, col ->
                if (idx == statusColIndex) null else {
                    val tp = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                        color = COLOR_TEXT
                        textSize = 7.0f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    }
                    val availW = (col.width - 9f).toInt().coerceAtLeast(16)
                    val text = values.getOrElse(idx) { "-" }
                    val layout = StaticLayout.Builder.obtain(text, 0, text.length, tp, availW)
                        .setAlignment(
                            when (col.align) {
                                Paint.Align.CENTER -> Layout.Alignment.ALIGN_CENTER
                                Paint.Align.RIGHT -> Layout.Alignment.ALIGN_OPPOSITE
                                else -> Layout.Alignment.ALIGN_NORMAL
                            }
                        )
                        .setMaxLines(3)
                        .setEllipsize(TextUtils.TruncateAt.END)
                        .build()
                    if (layout.lineCount > maxLines) maxLines = layout.lineCount
                    layout
                }
            }
            val rowH = (maxLines * 9.5f + 8f).coerceAtLeast(baseRowH)
            if (y + rowH > MAX_Y) {
                newPage(drawRunningHeader = true)
                drawTableHeader(cols)
            }

            if (isAlt) {
                fillPaint.color = COLOR_ALT_ROW
                canvas.drawRect(MARGIN_L, y, PAGE_WIDTH - MARGIN_R, y + rowH, fillPaint)
            }
            var cx = MARGIN_L
            cols.forEachIndexed { idx, col ->
                if (idx == statusColIndex && statusColors != null) {
                    val pillText = ellipsize(values.getOrElse(idx) { "-" }, col.width - 12f)
                    val pillW = (col.width - 8f).coerceAtLeast(24f)
                    val pillH = 12.5f
                    val px = cx + (col.width - pillW) / 2f
                    val py = y + (rowH - pillH) / 2f
                    fillPaint.color = statusColors.first
                    canvas.drawRoundRect(RectF(px, py, px + pillW, py + pillH), 4f, 4f, fillPaint)
                    textPaint.apply {
                        color = statusColors.second
                        textSize = 6.2f
                        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                        textAlign = Paint.Align.CENTER
                    }
                    canvas.drawText(pillText, cx + col.width / 2f, py + 8.6f, textPaint)
                } else {
                    val layout = layouts[idx]
                    if (layout != null) {
                        val ty = y + (rowH - layout.height) / 2f
                        canvas.save()
                        canvas.translate(cx + 4.5f, ty)
                        layout.draw(canvas)
                        canvas.restore()
                    }
                }
                cx += col.width
            }
            strokePaint.color = COLOR_HAIRLINE
            strokePaint.strokeWidth = 0.5f
            canvas.drawLine(MARGIN_L, y + rowH, PAGE_WIDTH - MARGIN_R, y + rowH, strokePaint)
            y += rowH
        }

        fun drawEmptyNotice(msg: String) {
            val h = 24f
            ensureSpace(h + 8f)
            val rect = RectF(MARGIN_L, y, PAGE_WIDTH - MARGIN_R, y + h)
            fillPaint.color = COLOR_SLATE_BG
            canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
            strokePaint.color = COLOR_HAIRLINE
            strokePaint.strokeWidth = 0.6f
            canvas.drawRoundRect(rect, 5f, 5f, strokePaint)
            textPaint.apply {
                color = COLOR_TEXT_LIGHT
                textSize = 7.4f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(msg, rect.centerX(), rect.centerY() + 2.5f, textPaint)
            y += h + 12f
        }

        fun drawCaption(msg: String) {
            ensureSpace(14f)
            textPaint.apply {
                color = COLOR_TEXT_LIGHT
                textSize = 6.6f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.ITALIC)
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(msg, PAGE_WIDTH - MARGIN_R, y + 9f, textPaint)
            y += 16f
        }

        fun drawInfoCard(title: String, subtitle: String, body: String) {
            val bodyPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                color = COLOR_TEXT
                textSize = 7.4f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
            }
            val bodyLayout = StaticLayout.Builder.obtain(body, 0, body.length, bodyPaint, (CONTENT_W - 22f).toInt())
                .setLineSpacing(1.5f, 1f)
                .setMaxLines(8)
                .setEllipsize(TextUtils.TruncateAt.END)
                .build()
            val headerH = if (subtitle.isNotBlank()) 24f else 15f
            val cardH = headerH + bodyLayout.height + 14f
            ensureSpace(cardH + 8f)

            val rect = RectF(MARGIN_L, y, PAGE_WIDTH - MARGIN_R, y + cardH)
            fillPaint.color = COLOR_SLATE_BG
            canvas.drawRoundRect(rect, 5f, 5f, fillPaint)
            strokePaint.color = COLOR_BORDER
            strokePaint.strokeWidth = 0.6f
            canvas.drawRoundRect(rect, 5f, 5f, strokePaint)
            fillPaint.color = COLOR_NAVY_SOFT
            canvas.drawRoundRect(RectF(MARGIN_L, y, MARGIN_L + 3f, y + cardH), 1.5f, 1.5f, fillPaint)

            textPaint.apply {
                color = COLOR_NAVY
                textSize = 7.9f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.LEFT
            }
            canvas.drawText(ellipsize(title, CONTENT_W - 22f), MARGIN_L + 11f, y + 12.5f, textPaint)
            if (subtitle.isNotBlank()) {
                textPaint.apply {
                    color = COLOR_TEXT_LIGHT
                    textSize = 6.7f
                    typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                    textAlign = Paint.Align.LEFT
                }
                canvas.drawText(ellipsize(subtitle, CONTENT_W - 22f), MARGIN_L + 11f, y + 21.5f, textPaint)
            }
            canvas.save()
            canvas.translate(MARGIN_L + 11f, y + headerH + 3f)
            bodyLayout.draw(canvas)
            canvas.restore()

            y += cardH + 8f
        }

        fun drawClosingBlock(
            waliNote: String,
            waliName: String,
            principalName: String,
            cityDateLabel: String,
            isEn: Boolean
        ) {
            y += 6f
            if (waliNote.isNotBlank()) {
                drawSectionTitle(
                    if (isEn) "WALI ASUH EVALUATION NOTE" else "CATATAN & KESIMPULAN WALI ASUH",
                    ""
                )
                drawInfoCard(
                    title = if (isEn) "Summary Note" else "Catatan Perkembangan Siswa",
                    subtitle = "",
                    body = waliNote
                )
            }

            // Two-column official signature block
            val sigH = 92f
            ensureSpace(sigH + 12f)
            y += 10f
            textPaint.apply {
                color = COLOR_TEXT_MUTED
                textSize = 7.8f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                textAlign = Paint.Align.RIGHT
            }
            canvas.drawText(cityDateLabel, PAGE_WIDTH - MARGIN_R, y + 10f, textPaint)
            y += 22f

            val leftCenterX = MARGIN_L + CONTENT_W * 0.24f
            val rightCenterX = MARGIN_L + CONTENT_W * 0.76f

            textPaint.apply {
                color = COLOR_TEXT_MUTED
                textSize = 7.6f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.NORMAL)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(if (isEn) "Wali Asuh / Mentor" else "Wali Asuh Pendamping,", leftCenterX, y, textPaint)
            canvas.drawText(if (isEn) "Acknowledged by Principal," else "Mengetahui, Kepala Sekolah,", rightCenterX, y, textPaint)

            val lineY = y + 48f
            strokePaint.color = COLOR_NAVY
            strokePaint.strokeWidth = 0.8f
            canvas.drawLine(leftCenterX - 75f, lineY, leftCenterX + 75f, lineY, strokePaint)
            canvas.drawLine(rightCenterX - 75f, lineY, rightCenterX + 75f, lineY, strokePaint)

            textPaint.apply {
                color = COLOR_NAVY
                textSize = 8.2f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(ellipsize(waliName, 160f), leftCenterX, lineY + 12f, textPaint)
            canvas.drawText(ellipsize(principalName, 160f), rightCenterX, lineY + 12f, textPaint)

            y = lineY + 20f
        }

        private fun ellipsize(text: String, maxWidth: Float): String {
            return TextUtils.ellipsize(text, textPaint, maxWidth.coerceAtLeast(10f), TextUtils.TruncateAt.END).toString()
        }

        private fun drawBitmapFit(bmp: Bitmap, dest: RectF) {
            val scale = min(dest.width() / bmp.width, dest.height() / bmp.height)
            val w = bmp.width * scale
            val h = bmp.height * scale
            val left = dest.centerX() - w / 2f
            val top = dest.centerY() - h / 2f
            canvas.drawBitmap(bmp, null, RectF(left, top, left + w, top + h), Paint(Paint.FILTER_BITMAP_FLAG))
        }

        private fun drawBitmapCenterCrop(bmp: Bitmap, dest: RectF) {
            val destRatio = dest.width() / dest.height()
            val bmpRatio = bmp.width.toFloat() / bmp.height.toFloat()
            val src = if (bmpRatio > destRatio) {
                val cropW = (bmp.height * destRatio).roundToInt()
                val left = (bmp.width - cropW) / 2
                Rect(left, 0, left + cropW, bmp.height)
            } else {
                val cropH = (bmp.width / destRatio).roundToInt()
                val top = (bmp.height - cropH) / 2
                Rect(0, top, bmp.width, top + cropH)
            }
            canvas.drawBitmap(bmp, src, dest, Paint(Paint.FILTER_BITMAP_FLAG))
        }
    }
}
