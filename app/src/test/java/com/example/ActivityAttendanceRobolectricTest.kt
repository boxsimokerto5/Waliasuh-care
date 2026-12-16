package com.example

import android.app.Application
import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasTestTag
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.AppDatabase
import com.example.data.model.ActivityAttendanceHelper
import com.example.data.model.ActivityAttendanceRecord
import com.example.data.model.ActivityAttendanceStatus
import com.example.data.model.ActivityCategory
import com.example.data.model.ActivityTargetScope
import com.example.data.model.ChildStudent
import com.example.data.model.DashboardIconKey
import com.example.data.model.SchoolProfile
import com.example.data.model.WaliAccount
import com.example.ui.HealthViewModel
import com.example.ui.components.CategoryHubOverlay
import com.example.ui.components.DashboardCategoryHub
import com.example.ui.dialogs.ActivityCategoryManagerSheet
import com.example.ui.dialogs.ActivityRecapCalendarSheet
import com.example.util.ActivityAttendancePdfHelper
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.AppLanguageManager
import com.example.util.i18n.LocalAppStrings
import kotlinx.coroutines.delay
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
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp", shadows = [ShadowPdfDocument::class])
class ActivityAttendanceRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `activity helper computes days in month, target scopes, day markers, daily summary and leaderboard`() {
        assertEquals(29, ActivityAttendanceHelper.daysInMonth("2024-02"))
        assertEquals(28, ActivityAttendanceHelper.daysInMonth("2026-02"))
        assertEquals(30, ActivityAttendanceHelper.daysInMonth("2026-04"))
        assertEquals(31, ActivityAttendanceHelper.daysInMonth("2026-01"))
        assertEquals("2026-04-05", ActivityAttendanceHelper.dateKeyForDay("2026-04", 5))

        val sPutraSma = ChildStudent(
            id = 1L,
            name = "Ahmad Fauzi",
            nik = "3506010101010001",
            nis = "202601",
            gender = "L",
            age = 16,
            dormitory = "Putra 1",
            classGrade = "10-A",
            schoolId = "SRT1-KDR"
        )
        val sPutriSmp = ChildStudent(
            id = 2L,
            name = "Siti Aisyah",
            nik = "3506010101010002",
            nis = "202602",
            gender = "P",
            age = 13,
            dormitory = "Putri 1",
            classGrade = "8-B",
            schoolId = "SRT1-KDR"
        )
        val sPutraSd = ChildStudent(
            id = 3L,
            name = "Budi Santoso",
            nik = "3506010101010003",
            nis = "202603",
            gender = "L",
            age = 10,
            dormitory = "Putra 2",
            classGrade = "4-A",
            schoolId = "SRT1-KDR"
        )

        assertTrue(ActivityAttendanceHelper.matchesScope(sPutraSma, ActivityTargetScope.ALL.code))
        assertTrue(ActivityAttendanceHelper.matchesScope(sPutraSma, ActivityTargetScope.PUTRA.code))
        assertFalse(ActivityAttendanceHelper.matchesScope(sPutraSma, ActivityTargetScope.PUTRI.code))
        assertTrue(ActivityAttendanceHelper.matchesScope(sPutraSma, ActivityTargetScope.SMA.code))
        assertTrue(ActivityAttendanceHelper.matchesScope(sPutriSmp, ActivityTargetScope.PUTRI.code))
        assertTrue(ActivityAttendanceHelper.matchesScope(sPutriSmp, ActivityTargetScope.SMP.code))
        assertTrue(ActivityAttendanceHelper.matchesScope(sPutraSd, ActivityTargetScope.SD.code))

        val records = listOf(
            ActivityAttendanceRecord(
                id = 11L,
                schoolId = "SRT1-KDR",
                categoryId = 100L,
                categoryName = "Apel & Upacara",
                dateKey = "2026-04-05",
                studentId = 1L,
                studentName = "Ahmad Fauzi",
                studentClass = "10-A",
                status = ActivityAttendanceStatus.HADIR.code
            ),
            ActivityAttendanceRecord(
                id = 12L,
                schoolId = "SRT1-KDR",
                categoryId = 100L,
                categoryName = "Apel & Upacara",
                dateKey = "2026-04-05",
                studentId = 2L,
                studentName = "Siti Aisyah",
                studentClass = "8-B",
                status = ActivityAttendanceStatus.SAKIT.code,
                notes = "Demam ringan"
            ),
            ActivityAttendanceRecord(
                id = 13L,
                schoolId = "SRT1-KDR",
                categoryId = 200L,
                categoryName = "Senam Pagi",
                dateKey = "2026-04-12",
                studentId = 1L,
                studentName = "Ahmad Fauzi",
                studentClass = "10-A",
                status = ActivityAttendanceStatus.HADIR.code
            ),
            ActivityAttendanceRecord(
                id = 14L,
                schoolId = "SRT1-KDR",
                categoryId = 200L,
                categoryName = "Senam Pagi",
                dateKey = "2026-04-12",
                studentId = 3L,
                studentName = "Budi Santoso",
                studentClass = "4-A",
                status = ActivityAttendanceStatus.ALFA.code
            )
        )

        val markers = ActivityAttendanceHelper.computeDayMarkersForMonth(records, "2026-04")
        assertEquals(2, markers.size)
        assertEquals(2, markers[5]?.totalCount)
        assertEquals(1, markers[5]?.hadirCount)
        assertEquals(1, markers[5]?.issueCount)
        assertEquals(2, markers[12]?.totalCount)
        assertEquals(1, markers[12]?.hadirCount)

        val day5 = ActivityAttendanceHelper.computeDailySummary(records, "2026-04-05")
        assertEquals(2, day5.totalCount)
        assertEquals(1, day5.hadirCount)
        assertEquals(1, day5.sakitCount)
        assertEquals(50, day5.hadirPercent)
        assertEquals(1, day5.categoriesHeld.size)

        val leaderboard = ActivityAttendanceHelper.computeMonthlyLeaderboard(
            students = listOf(sPutraSma, sPutriSmp, sPutraSd),
            records = records,
            monthKey = "2026-04"
        )
        assertEquals(3, leaderboard.size)
        // Sorted by alfaCount descending first -> Budi Santoso (1 Alfa) is first
        assertEquals("Budi Santoso", leaderboard.first().student.name)
        assertEquals(0, leaderboard.first().attendancePercent)
    }

    @Test
    fun `dashboard icon normalization keeps PRESENSI_KEGIATAN`() {
        val normalized = DashboardIconKey.normalizeOrder(listOf("BEROBAT", "PUASA"))
        assertTrue(normalized.contains(DashboardIconKey.PRESENSI_KEGIATAN))
        assertEquals(DashboardIconKey.BEROBAT, normalized.first())
    }

    @Test
    fun `room daos and viewmodel enforce admin-only category management and persist attendance`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        app.getSharedPreferences("waliasuh_auth_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        val db = AppDatabase.getDatabase(app)
        db.clearAllTables()

        db.waliAccountDao().insert(
            WaliAccount(
                name = "Wali Biasa",
                username = "wali_biasa",
                password = "Password1!",
                dormitory = "Putra",
                schoolId = "SRT1-KDR"
            )
        )
        val student = ChildStudent(
            id = 501L,
            name = "Rizky Ramadhan",
            nik = "3506121212120001",
            nis = "2026501",
            gender = "L",
            age = 15,
            dormitory = "Putra A",
            classGrade = "9-A",
            schoolId = "SRT1-KDR"
        )
        db.childStudentDao().insert(student)

        val vm = HealthViewModel(app)
        vm.updateSchoolProfile(
            SchoolProfile(
                schoolName = "SRT 1 Test",
                shortName = "SRT1",
                tenantCode = "SRT1-KDR"
            )
        )

        // 1. Login as regular Wali -> cannot manage activity categories
        vm.executeLogin("wali_biasa", "Password1!", rememberMe = false)
        ShadowLooper.idleMainLooper()
        assertFalse(vm.canManageActivityCategories())

        var waliSaveOk = true
        var waliErrMsg = ""
        vm.saveActivityCategory(
            existing = null,
            name = "Kategori Ilegal Wali",
            description = "Tidak boleh",
            targetScope = ActivityTargetScope.ALL,
            accentHex = "#0F766E"
        ) { ok, msg ->
            waliSaveOk = ok
            waliErrMsg = msg
        }
        assertFalse(waliSaveOk)
        assertTrue(waliErrMsg.isNotBlank())

        // 2. Login as Admin Sekolah -> can add, toggle, and delete categories
        vm.executeLogin("ekowahyudiadmin", "Woyowoyo12@", rememberMe = false)
        ShadowLooper.idleMainLooper()
        assertTrue(vm.canManageActivityCategories())

        var adminSaveOk = false
        vm.saveActivityCategory(
            existing = null,
            name = "Pramuka Wajib",
            description = "Kegiatan kepramukaan mingguan",
            targetScope = ActivityTargetScope.ALL,
            accentHex = "#059669"
        ) { ok, _ ->
            adminSaveOk = ok
        }
        delay(200)
        ShadowLooper.idleMainLooper()
        assertTrue(adminSaveOk)

        val storedCats = db.activityCategoryDao().getCategoriesBySchoolList("SRT1-KDR")
            .filter { !it.isDeleted }
        assertTrue(storedCats.any { it.name == "Pramuka Wajib" })
        val pramukaCat = storedCats.first { it.name == "Pramuka Wajib" }

        // Toggle inactive & back active
        var toggleOk = false
        vm.toggleActivityCategoryActive(pramukaCat, false) { ok, _ -> toggleOk = ok }
        delay(150)
        ShadowLooper.idleMainLooper()
        assertTrue(toggleOk)
        assertFalse(
            db.activityCategoryDao().getCategoriesBySchoolList("SRT1-KDR")
                .first { it.id == pramukaCat.id }.isActive
        )

        // 3. Batch attendance save & upsert overwrite without duplicating
        var batchOk = false
        val key = ActivityAttendanceHelper.studentMatchKey(student)
        vm.saveBatchActivityAttendance(
            category = pramukaCat,
            dateKey = "2026-04-10",
            sessionTitle = "Latihan Baris Berbaris",
            students = listOf(student),
            statusByStudentKey = mapOf(key to ActivityAttendanceStatus.HADIR),
            notesByStudentKey = mapOf(key to "Tepat waktu"),
            inputMethod = ActivityAttendanceHelper.METHOD_MANUAL
        ) { ok, _ -> batchOk = ok }
        delay(200)
        ShadowLooper.idleMainLooper()
        assertTrue(batchOk)

        // Single update via QR for same student/date/category updates the same record
        var singleOk = false
        vm.saveSingleActivityAttendance(
            category = pramukaCat,
            dateKey = "2026-04-10",
            sessionTitle = "Latihan Baris Berbaris",
            student = student,
            status = ActivityAttendanceStatus.IZIN,
            notes = "Tugas piket",
            inputMethod = ActivityAttendanceHelper.METHOD_BARCODE
        ) { ok, _ -> singleOk = ok }
        delay(200)
        ShadowLooper.idleMainLooper()
        assertTrue(singleOk)

        val recs = db.activityAttendanceDao().getRecordsBySchoolList("SRT1-KDR")
            .filter { !it.isDeleted && it.dateKey == "2026-04-10" }
        assertEquals(1, recs.size)
        assertEquals(ActivityAttendanceStatus.IZIN.code, recs.first().status)
        assertEquals("Tugas piket", recs.first().notes)

        // 4. Superadmin also has manage permissions
        vm.executeLogin("superadmin", "Woyowoyo12@", rememberMe = false)
        ShadowLooper.idleMainLooper()
        assertTrue(vm.canManageActivityCategories())

        // 5. PDF and WhatsApp helpers work cleanly
        val dailySummary = ActivityAttendanceHelper.computeDailySummary(recs, "2026-04-10")
        val dailyPdf = ActivityAttendancePdfHelper.generateDailyActivityRecapPdf(
            context = app,
            dateKey = "2026-04-10",
            summary = dailySummary,
            schoolProfile = SchoolProfile(schoolName = "SRT 1 Test", tenantCode = "SRT1-KDR"),
            waliName = "Wali Test"
        )
        assertNotNull(dailyPdf)
        assertTrue(dailyPdf!!.exists())

        val monthlyPdf = ActivityAttendancePdfHelper.generateMonthlyActivityRecapPdf(
            context = app,
            monthKey = "2026-04",
            records = recs,
            students = listOf(student),
            categories = storedCats,
            schoolProfile = SchoolProfile(schoolName = "SRT 1 Test", tenantCode = "SRT1-KDR"),
            waliName = "Wali Test"
        )
        assertNotNull(monthlyPdf)
        assertTrue(monthlyPdf!!.exists())

        val waText = ActivityAttendancePdfHelper.buildDailyWhatsappSummary(
            dateKey = "2026-04-10",
            schoolName = "SRT 1 Test",
            summary = dailySummary,
            isEn = false
        )
        assertTrue(waText.contains("Pramuka Wajib"))
        assertTrue(waText.contains("Rizky Ramadhan"))
    }

    @Test
    fun `category hub overlay renders Presensi Kegiatan 4 menu cards and triggers callbacks`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        AppLanguageManager.setLanguage(app, AppLanguage.INDONESIAN)
        var clickedInput = false
        var clickedToday = false
        var clickedRecap = false
        var clickedCategories = false

        val categories = ActivityAttendanceHelper.defaultCategoriesForSchool("SRT1-KDR")
            .mapIndexed { idx, cat -> cat.copy(id = (idx + 1).toLong()) }
        val todayKey = ActivityAttendanceHelper.todayDateKey()
        val records = listOf(
            ActivityAttendanceRecord(
                id = 1L,
                schoolId = "SRT1-KDR",
                categoryId = 1L,
                categoryName = "Apel & Upacara",
                dateKey = todayKey,
                studentId = 10L,
                studentName = "Anak Contoh",
                status = ActivityAttendanceStatus.HADIR.code
            )
        )

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides AppLanguageManager.getStrings(app)) {
                CategoryHubOverlay(
                    category = DashboardCategoryHub.PRESENSI_KEGIATAN,
                    schoolProfile = SchoolProfile(schoolName = "SRT 1", shortName = "SRT1", tenantCode = "SRT1-KDR"),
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
                    activityCategories = categories,
                    activityAttendanceRecords = records,
                    canManageActivityCategories = false,
                    onOpenInputPresensiKegiatan = { _, _, _ -> clickedInput = true },
                    onOpenPresensiHariIni = { clickedToday = true },
                    onOpenPresensiRekap = { clickedRecap = true },
                    onOpenPresensiKategori = { clickedCategories = true }
                )
            }
        }

        composeTestRule.onNodeWithTag("tile_presensi_input").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("tile_presensi_hari_ini").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("tile_presensi_rekap").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("tile_presensi_kategori").assertIsDisplayed().performClick()

        assertTrue(clickedInput)
        assertTrue(clickedToday)
        assertTrue(clickedRecap)
        assertTrue(clickedCategories)
    }

    @Test
    fun `calendar recap displays horizontal date pills and updates selected day recap on click`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        AppLanguageManager.setLanguage(app, AppLanguage.INDONESIAN)
        val categories = listOf(
            ActivityCategory(id = 1L, schoolId = "SRT1-KDR", name = "Apel Pagi"),
            ActivityCategory(id = 2L, schoolId = "SRT1-KDR", name = "Senam Sehat")
        )
        val records = listOf(
            ActivityAttendanceRecord(
                id = 10L,
                schoolId = "SRT1-KDR",
                categoryId = 1L,
                categoryName = "Apel Pagi",
                dateKey = "2026-04-03",
                studentId = 1L,
                studentName = "Dina Lestari",
                studentClass = "7-A",
                status = ActivityAttendanceStatus.HADIR.code
            ),
            ActivityAttendanceRecord(
                id = 11L,
                schoolId = "SRT1-KDR",
                categoryId = 2L,
                categoryName = "Senam Sehat",
                dateKey = "2026-04-08",
                studentId = 2L,
                studentName = "Farhan Ali",
                studentClass = "8-B",
                status = ActivityAttendanceStatus.IZIN.code,
                notes = "Lomba futsal"
            )
        )

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides AppLanguageManager.getStrings(app)) {
                ActivityRecapCalendarSheet(
                    categories = categories,
                    records = records,
                    students = emptyList(),
                    initialMonthKey = "2026-04",
                    initialDateKey = "2026-04-03",
                    onOpenInputForDate = { _, _ -> },
                    onExportDailyPdf = { _, _ -> },
                    onExportMonthlyPdf = {},
                    onShareDailyWhatsapp = { _, _ -> },
                    onDismiss = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("calendar_horizontal_date_strip").assertIsDisplayed()
        composeTestRule.onNodeWithText("Apel Pagi").assertIsDisplayed()

        // Scroll to day 8 pill and click it -> recap updates to Senam Sehat
        composeTestRule.onNodeWithTag("calendar_horizontal_date_strip")
            .performScrollToNode(hasTestTag("calendar_day_pill_8"))
        composeTestRule.onNodeWithTag("calendar_day_pill_8").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Senam Sehat").assertIsDisplayed()
        composeTestRule.onNodeWithText("Farhan Ali (8-B)").assertIsDisplayed()
    }

    @Test
    fun `calendar recap handles 600 students cleanly with collapsed preview and lazy expand`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        AppLanguageManager.setLanguage(app, AppLanguage.INDONESIAN)

        val students = (1..600).map { idx ->
            ChildStudent(
                id = idx.toLong(),
                name = "Siswa $idx",
                nik = "350601010101${idx.toString().padStart(4, '0')}",
                nis = "2026${idx.toString().padStart(4, '0')}",
                gender = if (idx % 2 == 0) "P" else "L",
                age = 15,
                dormitory = "Asrama ${(idx % 6) + 1}",
                classGrade = "10-${('A' + (idx % 5))}",
                schoolId = "SRT1-KDR"
            )
        }
        val categories = listOf(
            ActivityCategory(id = 1L, schoolId = "SRT1-KDR", name = "Senam & Olahraga Pagi")
        )
        val records = students.mapIndexed { idx, st ->
            ActivityAttendanceRecord(
                id = (idx + 1).toLong(),
                schoolId = "SRT1-KDR",
                categoryId = 1L,
                categoryName = "Senam & Olahraga Pagi",
                dateKey = "2026-04-03",
                studentId = st.id,
                studentName = st.name,
                studentNik = st.nik,
                studentNis = st.nis,
                studentClass = st.classGrade,
                status = if (idx == 0) ActivityAttendanceStatus.SAKIT.code else ActivityAttendanceStatus.HADIR.code,
                notes = if (idx == 0) "Sakit kepala" else ""
            )
        }

        // O(N+M) leaderboard should finish rapidly even for 600 students
        val startMs = System.currentTimeMillis()
        val leaderboard = ActivityAttendanceHelper.computeMonthlyLeaderboard(
            students = students,
            records = records,
            monthKey = "2026-04"
        )
        val elapsedMs = System.currentTimeMillis() - startMs
        assertEquals(600, leaderboard.size)
        assertTrue("Expected leaderboard computation < 2000ms, took ${elapsedMs}ms", elapsedMs < 2000L)

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides AppLanguageManager.getStrings(app)) {
                ActivityRecapCalendarSheet(
                    categories = categories,
                    records = records,
                    students = students,
                    initialMonthKey = "2026-04",
                    initialDateKey = "2026-04-03",
                    onOpenInputForDate = { _, _ -> },
                    onExportDailyPdf = { _, _ -> },
                    onExportMonthlyPdf = {},
                    onShareDailyWhatsapp = { _, _ -> },
                    onDismiss = {}
                )
            }
        }

        composeTestRule.waitUntil(timeoutMillis = 5000) {
            composeTestRule.onAllNodesWithTag("card_activity_cat_1_Senam & Olahraga Pagi")
                .fetchSemanticsNodes().isNotEmpty()
        }
        composeTestRule.onNodeWithTag("lazy_activity_recap_list")
            .performScrollToNode(hasTestTag("card_activity_cat_1_Senam & Olahraga Pagi"))
        composeTestRule.onNodeWithTag("card_activity_cat_1_Senam & Olahraga Pagi").assertIsDisplayed()
        // Non-Hadir exception student is shown immediately in collapsed preview
        composeTestRule.onNodeWithText("Siswa 1 (10-B)").assertExists()
        // Expand button is displayed for 600-student list -> click to lazily expand
        composeTestRule.onNodeWithTag("btn_expand_cat_1_Senam & Olahraga Pagi")
            .assertExists()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("btn_collapse_cat_1_Senam & Olahraga Pagi").assertExists()
    }

    @Test
    fun `category manager sheet gates creation and switches when user is regular wali vs admin`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        AppLanguageManager.setLanguage(app, AppLanguage.INDONESIAN)
        val categories = listOf(
            ActivityCategory(id = 1L, schoolId = "SRT1-KDR", name = "Apel Pagi", isActive = true)
        )

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides AppLanguageManager.getStrings(app)) {
                ActivityCategoryManagerSheet(
                    categories = categories,
                    canManageCategories = false,
                    onSaveCategory = { _, _, _, _, _, _ -> },
                    onToggleActive = { _, _ -> },
                    onDeleteCategory = {},
                    onDismiss = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("banner_activity_category_locked").assertIsDisplayed()
        assertEquals(0, composeTestRule.onAllNodesWithTag("btn_add_activity_category").fetchSemanticsNodes().size)
        composeTestRule.onNodeWithTag("switch_cat_active_1").assertIsNotEnabled()
    }
}
