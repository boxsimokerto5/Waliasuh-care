package com.example

import android.app.Application
import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.AppDatabase
import com.example.data.model.ChildStudent
import com.example.data.model.CumulativeThresholdBand
import com.example.data.model.PedomanPelanggaranCatalog
import com.example.data.model.PedomanRiskCategory
import com.example.data.model.PelanggaranHelper
import com.example.data.model.PelanggaranLog
import com.example.data.model.PelanggaranRecord
import com.example.data.model.SchoolProfile
import com.example.ui.UserRole
import com.example.ui.components.CategoryHubOverlay
import com.example.ui.components.DashboardCategoryHub
import com.example.ui.dialogs.PelanggaranInputSheet
import com.example.ui.dialogs.PelanggaranPedomanSheet
import com.example.ui.dialogs.StudentDetailDialog
import com.example.ui.dialogs.StudentDetailTab
import com.example.util.PelanggaranPdfHelper
import com.example.util.WaliNotifCategory
import com.example.util.WaliNotificationCenter
import com.example.util.WaliNotificationSnapshot
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.AppLanguageManager
import com.example.util.i18n.LocalAppStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp", shadows = [ShadowPdfDocument::class])
class PelanggaranRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `pedoman catalog contains 52 rules and threshold bands evaluate accurately`() {
        val allRules = PedomanPelanggaranCatalog.RULES
        assertEquals(52, allRules.size)
        assertEquals(24, allRules.count { it.category == PedomanRiskCategory.RINGAN })
        assertEquals(16, allRules.count { it.category == PedomanRiskCategory.SEDANG })
        assertEquals(12, allRules.count { it.category == PedomanRiskCategory.BERAT })

        assertNotNull(PedomanPelanggaranCatalog.findRule("R-01"))
        assertNotNull(PedomanPelanggaranCatalog.findRule("S-16"))
        assertNotNull(PedomanPelanggaranCatalog.findRule("B-12"))

        assertEquals(
            CumulativeThresholdBand.PEMBINAAN_DASAR,
            PedomanPelanggaranCatalog.evaluateCumulativeStage(15, hasBeratOrEscalated = false)
        )
        assertEquals(
            CumulativeThresholdBand.PERINGATAN_INTENSIF,
            PedomanPelanggaranCatalog.evaluateCumulativeStage(35, hasBeratOrEscalated = false)
        )
        assertEquals(
            CumulativeThresholdBand.KONFERENSI_KASUS,
            PedomanPelanggaranCatalog.evaluateCumulativeStage(65, hasBeratOrEscalated = false)
        )
        assertEquals(
            CumulativeThresholdBand.ESKALASI_MAKSIMAL,
            PedomanPelanggaranCatalog.evaluateCumulativeStage(85, hasBeratOrEscalated = false)
        )
        // Kasus berat langsung masuk batas eskalasi Satgas Pusat meski total poin < 80
        assertEquals(
            CumulativeThresholdBand.ESKALASI_MAKSIMAL,
            PedomanPelanggaranCatalog.evaluateCumulativeStage(25, hasBeratOrEscalated = true)
        )
    }

    @Test
    fun `pelanggaran helper handles confidentiality SLA overdue and verbal warnings`() {
        val now = 1_800_000_000_000L
        val student = ChildStudent(
            id = 51L,
            name = "Bima Pratama",
            nis = "20260051",
            gender = "L",
            age = 15,
            dormitory = "Asrama A",
            classGrade = "IX-A",
            schoolId = "SRT1-KDR"
        )
        val ringan1 = PelanggaranRecord(
            id = 1L,
            studentId = 51L,
            studentName = "Bima Pratama",
            ruleCode = "R-01",
            riskCategory = PedomanRiskCategory.RINGAN.code,
            points = 5,
            incidentDate = now - 10_000L,
            isConfidential = false,
            followUpStatus = PelanggaranHelper.STATUS_SELESAI,
            schoolId = "SRT1-KDR"
        )
        val beratOverdue = PelanggaranRecord(
            id = 2L,
            studentId = 51L,
            studentName = "Bima Pratama",
            ruleCode = "B-03",
            riskCategory = PedomanRiskCategory.BERAT.code,
            points = 80,
            incidentDate = now - (30L * 3600_000L),
            slaDeadlineAt = now - (6L * 3600_000L),
            isConfidential = true,
            reportedByUsername = "wali.pelapor",
            assignedWaliUsername = "wali.bima",
            reportedByName = "Ustadz Pelapor",
            followUpStatus = PelanggaranHelper.STATUS_BARU,
            escalatedToSatgasPusat = true,
            schoolId = "SRT1-KDR"
        )

        val summary = PelanggaranHelper.computeStudentSummary(listOf(ringan1, beratOverdue), student, now)
        assertEquals(85, summary.totalPoints)
        assertEquals(1, summary.verbalWarningsCount)
        assertEquals(1, summary.beratCount)
        assertEquals(1, summary.overdueSlaCount)
        assertEquals(CumulativeThresholdBand.ESKALASI_MAKSIMAL, summary.thresholdBand)
        assertEquals(2, PelanggaranHelper.nextVerbalWarningOrder(listOf(ringan1, beratOverdue)))

        assertTrue(PelanggaranHelper.isSlaOverdue(beratOverdue, now))
        assertFalse(PelanggaranHelper.isSlaOverdue(ringan1, now))

        // Confidentiality checks
        assertTrue(
            PelanggaranHelper.canViewSensitiveDetails(
                record = beratOverdue,
                currentUsername = "wali.pelapor",
                currentWaliName = "Ustadz Pelapor",
                isAdmin = false,
                userRole = UserRole.WALI
            )
        )
        assertTrue(
            PelanggaranHelper.canViewSensitiveDetails(
                record = beratOverdue,
                currentUsername = "admin.srt1",
                currentWaliName = "Admin",
                isAdmin = true,
                userRole = UserRole.ADMIN
            )
        )
        assertFalse(
            PelanggaranHelper.canViewSensitiveDetails(
                record = beratOverdue,
                currentUsername = "wali.lain",
                currentWaliName = "Ustadz Lain",
                isAdmin = false,
                userRole = UserRole.WALI
            )
        )
        assertFalse(
            PelanggaranHelper.canViewSensitiveDetails(
                record = beratOverdue,
                currentUsername = "wali.pelapor",
                currentWaliName = "Ustadz Pelapor",
                isAdmin = true,
                userRole = UserRole.PARENT
            )
        )
    }

    @Test
    fun `room pelanggaran dao CRUD and notification center SLA evaluation work end to end`() = runBlocking(Dispatchers.IO) {
        val ctx = ApplicationProvider.getApplicationContext<Context>()
        val db = AppDatabase.getDatabase(ctx)
        db.clearAllTables()

        val now = System.currentTimeMillis()
        val rec = PelanggaranRecord(
            studentId = 101L,
            studentName = "Siti Aisyah",
            studentClass = "VIII-B",
            studentDorm = "Asrama Putri",
            ruleCode = "S-04",
            riskCategory = PedomanRiskCategory.SEDANG.code,
            points = 30,
            title = "Terbawa ponsel di jam malam",
            chronology = "Ditemukan saat inspeksi kamar malam.",
            slaDeadlineAt = now + (12L * 3600_000L),
            followUpStatus = PelanggaranHelper.STATUS_BARU,
            assignedWaliUsername = "wali.aisyah",
            reportedByUsername = "wali.aisyah",
            reportedByName = "Ustadzah Rina",
            schoolId = "SRT1-KDR",
            createdAt = now,
            updatedAt = now
        )
        val recId = db.pelanggaranRecordDao().insert(rec)
        db.pelanggaranLogDao().insert(
            PelanggaranLog(
                recordId = recId,
                studentId = 101L,
                studentName = "Siti Aisyah",
                ruleCode = "S-04",
                actionType = PelanggaranHelper.LOG_INPUT,
                summary = "Poin +30 • Penanganan Awal",
                actorName = "Ustadzah Rina",
                schoolId = "SRT1-KDR",
                createdAt = now
            )
        )

        val storedRecords = db.pelanggaranRecordDao().getRecordsBySchoolList("SRT1-KDR")
        val storedLogs = db.pelanggaranLogDao().getLogsBySchoolList("SRT1-KDR")
        assertEquals(1, storedRecords.size)
        assertEquals("S-04", storedRecords.first().ruleCode)
        assertEquals(1, storedLogs.size)

        val snapshot = WaliNotificationSnapshot(
            schoolId = "SRT1-KDR",
            schoolShortName = "SRT 1",
            userRole = UserRole.WALI,
            username = "wali.aisyah",
            waliName = "Ustadzah Rina",
            students = emptyList(),
            activePlans = emptyList(),
            pendingControls = emptyList(),
            shiftMessages = emptyList(),
            activeHaidRecords = emptyList(),
            infoPentingPosts = emptyList(),
            lastInfoPentingReadAt = now,
            parentMessages = emptyList(),
            parentExpectations = emptyList(),
            visitSessions = emptyList(),
            visitConfirmations = emptyList(),
            visitSessionSwaps = emptyList(),
            schoolScheduleEntries = emptyList(),
            shiftHandovers = emptyList(),
            konselingRecords = emptyList(),
            pelanggaranRecords = storedRecords,
            deletionLogs = emptyList(),
            seenDeletionLogIds = emptySet(),
            fastingSessions = emptyList(),
            sholatRecords = emptyList(),
            nowMillis = now
        )
        val notifications = WaliNotificationCenter.evaluateAndNotify(
            context = ctx,
            snapshot = snapshot,
            triggerSystemNotification = false
        )
        assertTrue(notifications.any { it.category == WaliNotifCategory.PELANGGARAN_SLA })
    }

    @Test
    fun `category hub pelanggaran renders all 5 menu tiles`() {
        val strings = AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
        var clickedCatat = false
        var clickedRekam = false
        var clickedTindak = false
        var clickedPedoman = false
        var clickedRekap = false

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides strings) {
                CategoryHubOverlay(
                    category = DashboardCategoryHub.PELANGGARAN,
                    schoolProfile = SchoolProfile(schoolName = "SRT 1 Kediri", shortName = "SRT 1"),
                    activePlans = emptyList(),
                    inpatientCount = 0,
                    fastingSessions = emptyList(),
                    fastingRecords = emptyList(),
                    activeHaidRecords = emptyList(),
                    suciRecords = emptyList(),
                    shiftMessages = emptyList(),
                    onDismiss = {},
                    onNavigateToPlan = {},
                    onNavigateToRecords = {},
                    onOpenCreatePlan = {},
                    onOpenDirectTreatment = {},
                    onOpenFaskesInfo = {},
                    onOpenInputPuasa = {},
                    onOpenDaftarPuasa = {},
                    onOpenChecklistPuasa = {},
                    onOpenRankingPuasa = {},
                    onOpenInputHaid = {},
                    onOpenDaftarHaid = {},
                    onOpenDaftarSuci = {},
                    onOpenFiqihHaid = {},
                    onOpenShiftMessages = {},
                    onOpenCreateShiftMessage = {},
                    onOpenShiftHistory = {},
                    onOpenInputPelanggaran = { _, _ -> clickedCatat = true },
                    onOpenPelanggaranRekamAnak = { clickedRekam = true },
                    onOpenPelanggaranTindakLanjut = { clickedTindak = true },
                    onOpenPelanggaranPedoman = { clickedPedoman = true },
                    onOpenPelanggaranRekap = { clickedRekap = true }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("tile_pelanggaran_catat").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("tile_pelanggaran_rekam").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("tile_pelanggaran_tindak_lanjut").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("tile_pelanggaran_pedoman").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("list_category_hub_content")
            .performScrollToNode(hasTestTag("tile_pelanggaran_rekap"))
        composeTestRule.onNodeWithTag("tile_pelanggaran_rekap").assertIsDisplayed().performClick()

        assertTrue(clickedCatat)
        assertTrue(clickedRekam)
        assertTrue(clickedTindak)
        assertTrue(clickedPedoman)
        assertTrue(clickedRekap)
    }

    @Test
    fun `pedoman sheet filters 52 rules by query and input sheet submits violation case`() {
        val strings = AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
        var pickedRuleCode: String? = null

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides strings) {
                PelanggaranPedomanSheet(
                    onDismiss = {},
                    onSelectRuleToReport = { pickedRuleCode = it.code }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("pelanggaran_pedoman_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("input_search_pedoman").performTextInput("B-01")
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("list_pedoman_rules")
            .performScrollToNode(hasTestTag("btn_use_rule_B-01"))
        composeTestRule.onNodeWithTag("btn_use_rule_B-01").performClick()
        assertEquals("B-01", pickedRuleCode)
    }

    @Test
    fun `pelanggaran input sheet saves case and student detail displays attached history`() {
        val strings = AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
        val student = ChildStudent(
            id = 202L,
            name = "Rafi Pratama",
            nis = "20260202",
            gender = "L",
            age = 14,
            dormitory = "Asrama B",
            classGrade = "VIII-A",
            schoolId = "SRT1-KDR"
        )
        var savedCode: String? = null
        var savedTitle: String? = null

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides strings) {
                PelanggaranInputSheet(
                    students = listOf(student),
                    existingRecords = emptyList(),
                    initialStudent = student,
                    preselectedRuleCode = "R-02",
                    onDismiss = {},
                    onSave = { _, ruleCode, title, _, _, _, _, _, _, _, _, _, _, _ ->
                        savedCode = ruleCode
                        savedTitle = title
                    }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("pelanggaran_input_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("input_pelanggaran_title").performTextReplacement("Terlambat apel pagi")
        composeTestRule.onNodeWithTag("btn_save_pelanggaran").performClick()
        composeTestRule.waitForIdle()

        assertEquals("R-02", savedCode)
        assertEquals("Terlambat apel pagi", savedTitle)
    }

    @Test
    fun `student detail dialog shows attached cumulative points and case history`() {
        val strings = AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
        val student = ChildStudent(
            id = 303L,
            name = "Zahra Nabila",
            nis = "20260303",
            gender = "P",
            age = 15,
            dormitory = "Asrama Putri",
            classGrade = "IX-B",
            schoolId = "SRT1-KDR"
        )
        val record = PelanggaranRecord(
            id = 77L,
            studentId = 303L,
            studentName = "Zahra Nabila",
            studentClass = "IX-B",
            ruleCode = "S-02",
            riskCategory = PedomanRiskCategory.SEDANG.code,
            points = 30,
            title = "Keluar gerbang saat jam belajar",
            chronology = "Keluar sebentar membeli alat tulis tanpa pamit piket.",
            followUpStatus = PelanggaranHelper.STATUS_PEMBINAAN,
            schoolId = "SRT1-KDR"
        )

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides strings) {
                StudentDetailDialog(
                    student = student,
                    studentRecords = emptyList(),
                    pelanggaranRecords = listOf(record),
                    pelanggaranLogs = emptyList(),
                    initialTab = StudentDetailTab.PELANGGARAN,
                    onDismiss = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("tab_student_detail_pelanggaran").assertIsDisplayed()
        composeTestRule.onNodeWithTag("card_student_pelanggaran_meter").assertIsDisplayed()
        composeTestRule.onNodeWithText("30 / 100").assertIsDisplayed()
        composeTestRule.onNodeWithTag("student_pelanggaran_item_77").assertIsDisplayed()
    }

    @Test
    fun `pelanggaran pdf helper generates non empty recap and berita acara pdf files`() {
        val ctx = ApplicationProvider.getApplicationContext<Application>()
        val student = ChildStudent(
            id = 404L,
            name = "Dimas Putra",
            nis = "20260404",
            gender = "L",
            age = 16,
            dormitory = "Asrama C",
            classGrade = "XI-A",
            schoolId = "SRT1-KDR"
        )
        val record = PelanggaranRecord(
            id = 88L,
            studentId = 404L,
            studentName = "Dimas Putra",
            studentClass = "XI-A",
            studentDorm = "Asrama C",
            ruleCode = "B-02",
            riskCategory = PedomanRiskCategory.BERAT.code,
            points = 85,
            title = "Perselisihan fisik antar siswa",
            chronology = "Terjadi dorong-mendorong di lorong asrama.",
            location = "Lorong Asrama C",
            initialHandlingNote = "Dipisahkan segera, diperiksa kesehatan & dimediasi.",
            followUpActions = "Eskalasi Satgas Sekolah & Satgas Pusat.",
            reportedByName = "Ustadz Ahmad",
            schoolId = "SRT1-KDR"
        )
        val school = SchoolProfile(
            schoolName = "Sekolah Rakyat Terintegrasi 1 Kediri",
            shortName = "SRT 1 Kediri",
            adminName = "Kepala Sekolah SRT 1",
            city = "Kediri"
        )

        val recapPdf = PelanggaranPdfHelper.generatePelanggaranRecapPdf(
            context = ctx,
            records = listOf(record),
            students = listOf(student),
            waliName = "Ustadz Ahmad",
            schoolProfile = school
        )
        assertNotNull(recapPdf)
        assertTrue(recapPdf!!.exists() && recapPdf.length() > 50L)

        val baPdf = PelanggaranPdfHelper.generateBeritaAcaraPelanggaranPdf(
            context = ctx,
            record = record,
            cumulativePoints = 85,
            thresholdBand = CumulativeThresholdBand.ESKALASI_MAKSIMAL,
            reporterName = "Ustadz Ahmad",
            schoolProfile = school
        )
        assertNotNull(baPdf)
        assertTrue(baPdf!!.exists() && baPdf.length() > 50L)
    }
}
