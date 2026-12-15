package com.example

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.AppDatabase
import com.example.data.model.ChildStudent
import com.example.data.model.ParentAccessLink
import com.example.data.model.SchoolProfile
import com.example.data.model.TandemWaliHelper
import com.example.data.model.TandemWaliMember
import com.example.data.model.VisitConfirmation
import com.example.data.model.VisitHelper
import com.example.data.model.VisitRecord
import com.example.data.model.VisitSession
import com.example.data.model.VisitSessionSwap
import com.example.data.model.WaliAccount
import com.example.data.remote.pocketbase.PbVisitSessionSwapDto
import com.example.ui.HealthViewModel
import com.example.ui.LoginResult
import com.example.ui.dialogs.DaftarHadirKunjunganSheet
import com.example.ui.screens.ParentPortalScreen
import com.example.util.ParentPortalPdfHelper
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
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class VisitSessionSwapRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun dayMillis(year: Int, monthZeroBased: Int, day: Int): Long {
        return Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, monthZeroBased)
            set(Calendar.DAY_OF_MONTH, day)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
    }

    private suspend fun waitUntil(maxTicks: Int = 150, condition: () -> Boolean) {
        var ticks = 0
        while (ticks < maxTicks && !condition()) {
            ShadowLooper.idleMainLooper()
            delay(35)
            ticks++
        }
    }

    @Test
    fun `VisitHelper authorization and PbVisitSessionSwapDto round-trip work accurately`() {
        val tandemJson = TandemWaliHelper.serializeMembers(
            listOf(TandemWaliMember(username = "ustzah_siti", name = "Ustadzah Siti"))
        )
        val student = ChildStudent(
            id = 5101L,
            name = "Ahmad Fauzi",
            nis = "5101",
            nik = "3506510100010001",
            gender = "L",
            age = 13,
            dormitory = "Asrama Putra",
            classGrade = "VII-A",
            district = "Wates",
            assignedWaliUsername = "ust_budi",
            assignedWaliName = "Ustadz Budi",
            tandemWalisJson = tandemJson
        )

        val unclaimedStudent = student.copy(
            id = 5102L,
            assignedWaliUsername = "",
            assignedWaliName = "",
            tandemWalisJson = ""
        )

        assertTrue(VisitHelper.canWaliSwapStudent(student, false, "ust_budi", "Ustadz Budi"))
        assertTrue(VisitHelper.canWaliSwapStudent(student, false, "ustzah_siti", "Ustadzah Siti"))
        assertFalse(VisitHelper.canWaliSwapStudent(student, true, "admin1", "Admin"))
        assertFalse(VisitHelper.canWaliSwapStudent(student, false, "other", "Other", isAnakSuperAdmin = true))
        assertFalse(VisitHelper.canWaliSwapStudent(student, false, "ust_lain", "Ustadz Lain"))
        assertFalse(VisitHelper.canWaliSwapStudent(unclaimedStudent, false, "ust_budi", "Ustadz Budi"))

        val swap = VisitSessionSwap(
            id = 701L,
            schoolId = "SRT1-KDR",
            monthYear = "2026-12",
            fromSessionId = 801L,
            fromSessionTitle = "Sesi 1 Tgl 18",
            toSessionId = 802L,
            toSessionTitle = "Sesi 2 Tgl 25",
            studentId = 5101L,
            studentName = "Ahmad Fauzi",
            studentNik = "3506510100010001",
            studentNis = "5101",
            studentClass = "VII-A",
            studentDorm = "Asrama Putra",
            studentDistrict = "Wates",
            reason = "Orang tua bisanya ikut sesi tgl 25",
            hadPriorCheckIn = true,
            priorCheckInAt = 1797584400000L,
            swappedByUsername = "ust_budi",
            swappedByName = "Ustadz Budi"
        )
        val dto = PbVisitSessionSwapDto.fromDomain(swap)
        val restored = dto.toDomainModel()
        assertEquals(swap.id, restored.id)
        assertEquals(swap.fromSessionId, restored.fromSessionId)
        assertEquals(swap.toSessionId, restored.toSessionId)
        assertEquals(swap.reason, restored.reason)
        assertTrue(restored.hadPriorCheckIn)
        assertEquals(1797584400000L, restored.priorCheckInAt)
    }

    @Test
    fun `swapStudentVisitSession allows moving already checked-in student chains cleanly migrates confirmation and reverts`(): Unit = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = HealthViewModel(app)
        val db = AppDatabase.getDatabase(app)
        val schoolId = "SRT1-KDR"
        val date1 = dayMillis(2026, Calendar.DECEMBER, 18)
        val date2 = dayMillis(2026, Calendar.DECEMBER, 25)
        val date3 = dayMillis(2026, Calendar.DECEMBER, 27)

        val waliAccount = WaliAccount(
            id = 5501L,
            username = "ust_swap_test",
            password = "Pass#Swap1",
            name = "Ustadz Swap",
            dormitory = "Asrama Putra",
            schoolId = schoolId
        )
        val studentWates = ChildStudent(
            id = 5511L,
            name = "Budi Wates",
            nis = "5511",
            nik = "3506551100010001",
            gender = "L",
            age = 13,
            dormitory = "Asrama Putra",
            classGrade = "VII-A",
            district = "Wates",
            assignedWaliUsername = "ust_swap_test",
            assignedWaliName = "Ustadz Swap",
            schoolId = schoolId
        )
        val studentPare = ChildStudent(
            id = 5512L,
            name = "Citra Pare",
            nis = "5512",
            nik = "3506551200010002",
            gender = "P",
            age = 14,
            dormitory = "Asrama Putri",
            classGrade = "VIII-B",
            district = "Pare",
            assignedWaliUsername = "ust_swap_test",
            assignedWaliName = "Ustadz Swap",
            schoolId = schoolId
        )
        val session1 = VisitSession(
            id = 5601L,
            title = "Kunjungan Sesi 1 (18 Des)",
            monthYear = "2026-12",
            sessionDatesCsv = date1.toString(),
            selectedDistrictsCsv = "Wates",
            visitTimeRange = "08.00 - 11.00 WIB",
            isActive = true,
            publishedToWali = true,
            publishedToParent = true,
            schoolId = schoolId
        )
        val session2 = VisitSession(
            id = 5602L,
            title = "Kunjungan Sesi 2 (25 Des)",
            monthYear = "2026-12",
            sessionDatesCsv = date2.toString(),
            selectedDistrictsCsv = "Pare",
            visitTimeRange = "08.00 - 11.00 WIB",
            isActive = true,
            publishedToWali = true,
            publishedToParent = true,
            schoolId = schoolId
        )
        val session3 = VisitSession(
            id = 5603L,
            title = "Kunjungan Sesi 3 (27 Des)",
            monthYear = "2026-12",
            sessionDatesCsv = date3.toString(),
            selectedDistrictsCsv = "Ngancar",
            visitTimeRange = "09.00 - 12.00 WIB",
            isActive = true,
            publishedToWali = true,
            publishedToParent = true,
            schoolId = schoolId
        )

        db.waliAccountDao().insert(waliAccount)
        db.childStudentDao().insert(studentWates)
        db.childStudentDao().insert(studentPare)
        db.visitSessionDao().insert(session1)
        db.visitSessionDao().insert(session2)
        db.visitSessionDao().insert(session3)

        assertTrue(vm.executeLogin("ust_swap_test", "Pass#Swap1") is LoginResult.SuccessWali)
        waitUntil { vm.visitSessions.value.any { it.id == 5601L } }

        // 1. Parent confirms HADIR & gets accidentally checked in on Session 1 (tgl 18)
        var confSaved = false
        vm.saveVisitConfirmation(
            session = session1,
            student = studentWates,
            visitDate = date1,
            visitorName = "Pak Joko",
            visitorRelation = "Ayah",
            attendanceStatus = VisitConfirmation.STATUS_HADIR,
            estimatedArrivalTime = "09:00 WIB",
            notes = "Siap datang"
        ) { _, _ -> confSaved = true }
        waitUntil { confSaved && vm.visitConfirmations.value.any { it.sessionId == 5601L && it.studentId == 5511L } }

        var checkedIn = false
        vm.recordStudentVisitCheckIn(
            session = session1,
            student = studentWates,
            visitDate = date1,
            visitorRelation = "Ayah",
            visitorName = "Pak Joko"
        ) { ok, _, _ -> checkedIn = ok }
        waitUntil { checkedIn && vm.visitRecords.value.any { it.sessionId == 5601L && it.studentId == 5511L } }

        // 2. Swap already-checked-in student from Session 1 -> Session 2 (must succeed!)
        var swapMsg = ""
        vm.swapStudentVisitSession(
            student = studentWates,
            fromSession = session1,
            targetSession = session2,
            reason = "Bisanya ikut sesi tanggal 25",
            clearPriorCheckIn = true
        ) { _, msg, _ -> swapMsg = msg }
        waitUntil { vm.visitSessionSwaps.value.any { it.studentId == 5511L && it.toSessionId == 5602L } }

        assertTrue("Expected non-empty feedback", swapMsg.isNotBlank())
        val activeSwap = vm.visitSessionSwaps.value.first { it.studentId == 5511L }
        assertEquals(5601L, activeSwap.fromSessionId)
        assertEquals(5602L, activeSwap.toSessionId)
        assertTrue("Audit flag must capture prior check-in", activeSwap.hadPriorCheckIn)
        assertTrue(activeSwap.priorCheckInAt > 0L)

        // Prior check-in in Session 1 must be cleared cleanly
        waitUntil { vm.visitRecords.value.none { it.sessionId == 5601L && it.studentId == 5511L } }
        assertTrue(vm.visitRecords.value.none { it.sessionId == 5601L && it.studentId == 5511L })

        // HADIR confirmation must migrate to Session 2 with updated session QR token
        val migratedConf = vm.visitConfirmations.value.firstOrNull { it.studentId == 5511L && it.sessionId == 5602L }
        assertNotNull("Confirmation should migrate to target Session 2", migratedConf)
        assertEquals(VisitHelper.buildBarcodeToken(5602L, 5511L), migratedConf!!.barcodeToken)
        assertTrue(vm.visitConfirmations.value.none { it.studentId == 5511L && it.sessionId == 5601L })

        // Effective schedules reflect swap
        val sess1Effective = VisitHelper.effectiveScheduledStudentsForSession(
            session1, listOf(studentWates, studentPare), vm.visitSessionSwaps.value, listOf(session1, session2, session3)
        )
        val sess2Effective = VisitHelper.effectiveScheduledStudentsForSession(
            session2, listOf(studentWates, studentPare), vm.visitSessionSwaps.value, listOf(session1, session2, session3)
        )
        assertTrue(sess1Effective.none { it.id == 5511L })
        assertTrue(sess2Effective.any { it.id == 5511L })

        // Checking in on Session 2 must NOT flag isOutOfScheduleDistrict
        var sess2CheckInOk = false
        var sess2Record: VisitRecord? = null
        vm.recordStudentVisitCheckIn(
            session = session2,
            student = studentWates,
            visitDate = date2,
            visitorRelation = "Ayah",
            visitorName = "Pak Joko"
        ) { ok, _, rec ->
            sess2CheckInOk = ok
            sess2Record = rec
        }
        waitUntil { sess2CheckInOk && sess2Record != null }
        assertFalse("Swapped-in student must not be flagged out-of-schedule", sess2Record!!.isOutOfScheduleDistrict)

        // 3. Chained swap Session 2 -> Session 3 keeps original fromSessionId == 5601L
        vm.swapStudentVisitSession(
            student = studentWates,
            fromSession = session2,
            targetSession = session3,
            reason = "Pindah lagi ke sesi 3",
            clearPriorCheckIn = true
        ) { _, _, _ -> }
        waitUntil { vm.visitSessionSwaps.value.firstOrNull { it.studentId == 5511L }?.toSessionId == 5603L }
        val chained = vm.visitSessionSwaps.value.first { it.studentId == 5511L }
        assertEquals(5601L, chained.fromSessionId)
        assertEquals(5603L, chained.toSessionId)

        // 4. Moving back to origin Session 1 deletes the swap cleanly and moves confirmation back
        vm.swapStudentVisitSession(
            student = studentWates,
            fromSession = session3,
            targetSession = session1,
            reason = "",
            clearPriorCheckIn = true
        ) { _, _, _ -> }
        waitUntil { vm.visitSessionSwaps.value.none { it.studentId == 5511L } }
        assertTrue(vm.visitConfirmations.value.any { it.studentId == 5511L && it.sessionId == 5601L })

        vm.logout()
        db.visitConfirmationDao().deleteBySchoolId(schoolId)
        db.visitRecordDao().deleteBySchoolId(schoolId)
        db.visitSessionSwapDao().deleteBySchoolId(schoolId)
        db.visitSessionDao().deleteById(5601L)
        db.visitSessionDao().deleteById(5602L)
        db.visitSessionDao().deleteById(5603L)
        db.childStudentDao().delete(studentWates)
        db.childStudentDao().delete(studentPare)
        db.waliAccountDao().delete(waliAccount)
    }

    @Test
    fun `DaftarHadirKunjunganSheet supports swapping checked-in child with prior check-in warning`(): Unit = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = HealthViewModel(app)
        val db = AppDatabase.getDatabase(app)
        val schoolId = "SRT1-KDR"
        val date1 = dayMillis(2026, Calendar.DECEMBER, 18)
        val date2 = dayMillis(2026, Calendar.DECEMBER, 25)

        val student = ChildStudent(
            id = 5701L,
            name = "Zahra Aulia",
            nis = "5701",
            nik = "3506570100010001",
            gender = "P",
            age = 14,
            dormitory = "Asrama Putri",
            classGrade = "VIII-A",
            district = "Wates",
            assignedWaliUsername = "ust_ui_swap",
            assignedWaliName = "Ustadz UI",
            schoolId = schoolId
        )
        val session1 = VisitSession(
            id = 5801L,
            title = "Kunjungan Sesi 1 (18 Des)",
            monthYear = "2026-12",
            sessionDatesCsv = date1.toString(),
            selectedDistrictsCsv = "Wates",
            visitTimeRange = "08.00 - 11.00 WIB",
            isActive = true,
            publishedToWali = true,
            publishedToParent = true,
            schoolId = schoolId
        )
        val session2 = VisitSession(
            id = 5802L,
            title = "Kunjungan Sesi 2 (25 Des)",
            monthYear = "2026-12",
            sessionDatesCsv = date2.toString(),
            selectedDistrictsCsv = "Pare",
            visitTimeRange = "09.00 - 12.00 WIB",
            isActive = true,
            publishedToWali = true,
            publishedToParent = true,
            schoolId = schoolId
        )
        val priorCheckIn = VisitRecord(
            id = 5901L,
            sessionId = 5801L,
            visitDate = date1,
            studentId = 5701L,
            studentName = student.name,
            studentNik = student.nik,
            studentNis = student.nis,
            studentClass = student.classGrade,
            studentDorm = student.dormitory,
            studentDistrict = "Wates",
            visitorRelation = "Ibu",
            visitorName = "Ibu Zahra",
            schoolId = schoolId
        )
        val waliAccount = WaliAccount(
            id = 5961L,
            username = "ust_ui_swap",
            password = "Pass#SwapUi",
            name = "Ustadz UI",
            dormitory = "Asrama Putri",
            schoolId = schoolId
        )

        db.childStudentDao().insert(student)
        db.visitSessionDao().insert(session1)
        db.visitSessionDao().insert(session2)
        db.visitRecordDao().insert(priorCheckIn)
        db.waliAccountDao().insert(waliAccount)

        assertTrue(vm.executeLogin("ust_ui_swap", "Pass#SwapUi") is LoginResult.SuccessWali)
        waitUntil { vm.visitRecords.value.any { it.id == 5901L } }

        val strings = AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides strings) {
                DaftarHadirKunjunganSheet(
                    sessions = listOf(session1, session2),
                    students = listOf(student),
                    visitRecords = listOf(priorCheckIn),
                    visitSessionSwaps = emptyList(),
                    schoolProfile = SchoolProfile(schoolName = "SRT 1 Kediri", tenantCode = schoolId),
                    waliName = "Ustadz UI",
                    currentUsername = "ust_ui_swap",
                    initialTab = 1,
                    onRecordVisitCheckIn = { _, _, _, _, _, _, _ -> },
                    onDeleteVisitRecord = {},
                    onSwapStudentSession = { st, fromSess, toSess, reason, clearPrior ->
                        vm.swapStudentVisitSession(st, fromSess, toSess, reason, clearPrior)
                    },
                    onDismiss = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Swap button on Manual tab must still be visible and >= 48dp even though Zahra already checked in
        composeTestRule.onNodeWithTag("list_visit_manual_tab")
            .performScrollToNode(hasTestTag("btn_manual_swap_5701"))
        composeTestRule.onNodeWithTag("btn_manual_swap_5701")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeTestRule.waitForIdle()

        // Dialog shows prior check-in warning & checkbox + target session selector
        composeTestRule.onNodeWithTag("dialog_visit_session_swap").assertIsDisplayed()
        composeTestRule.onNodeWithTag("banner_swap_prior_checkin_warning").assertIsDisplayed()
        composeTestRule.onNodeWithTag("checkbox_clear_prior_checkin").assertIsDisplayed()
        composeTestRule.onNodeWithTag("option_swap_target_5802").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("input_swap_reason").performScrollTo().performTextReplacement("Ortu hadir tgl 25")
        composeTestRule.onNodeWithTag("btn_confirm_visit_swap")
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        waitUntil { vm.visitSessionSwaps.value.any { it.studentId == 5701L && it.toSessionId == 5802L } }

        val savedSwap = vm.visitSessionSwaps.value.first { it.studentId == 5701L }
        assertEquals(5801L, savedSwap.fromSessionId)
        assertEquals(5802L, savedSwap.toSessionId)
        assertTrue(savedSwap.hadPriorCheckIn)
        assertEquals("Ortu hadir tgl 25", savedSwap.reason)

        vm.logout()
        db.visitSessionSwapDao().deleteBySchoolId(schoolId)
        db.visitRecordDao().deleteBySchoolId(schoolId)
        db.visitSessionDao().deleteById(5801L)
        db.visitSessionDao().deleteById(5802L)
        db.childStudentDao().delete(student)
        db.waliAccountDao().delete(waliAccount)
    }

    @Test
    fun `ParentPortalScreen reflects swapped visit session and displays swap notice banner`(): Unit = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = HealthViewModel(app)
        val db = AppDatabase.getDatabase(app)
        val schoolId = "SRT1-KDR"
        val date1 = dayMillis(2026, Calendar.DECEMBER, 18)
        val date2 = dayMillis(2026, Calendar.DECEMBER, 25)

        val student = ChildStudent(
            id = 5702L,
            name = "Nisa Maharani",
            nis = "5702",
            nik = "3506570200010002",
            gender = "P",
            age = 14,
            dormitory = "Asrama Putri",
            classGrade = "VIII-B",
            district = "Wates",
            assignedWaliUsername = "ust_ui_swap2",
            assignedWaliName = "Ustadz UI 2",
            schoolId = schoolId
        )
        val session1 = VisitSession(
            id = 5811L,
            title = "Kunjungan Sesi 1 (18 Des)",
            monthYear = "2026-12",
            sessionDatesCsv = date1.toString(),
            selectedDistrictsCsv = "Wates",
            visitTimeRange = "08.00 - 11.00 WIB",
            isActive = true,
            publishedToWali = true,
            publishedToParent = true,
            schoolId = schoolId
        )
        val session2 = VisitSession(
            id = 5812L,
            title = "Kunjungan Sesi 2 (25 Des)",
            monthYear = "2026-12",
            sessionDatesCsv = date2.toString(),
            selectedDistrictsCsv = "Pare",
            visitTimeRange = "09.00 - 12.00 WIB",
            isActive = true,
            publishedToWali = true,
            publishedToParent = true,
            schoolId = schoolId
        )
        val swap = VisitSessionSwap(
            id = 5899L,
            schoolId = schoolId,
            monthYear = "2026-12",
            fromSessionId = 5811L,
            fromSessionTitle = session1.title,
            toSessionId = 5812L,
            toSessionTitle = session2.title,
            studentId = 5702L,
            studentName = student.name,
            studentNik = student.nik,
            studentNis = student.nis,
            studentClass = student.classGrade,
            studentDorm = student.dormitory,
            studentDistrict = "Wates",
            reason = "Ortu hadir tgl 25",
            swappedByUsername = "ust_ui_swap2",
            swappedByName = "Ustadz UI 2"
        )
        val parentLink = ParentAccessLink(
            id = 5952L,
            username = "ortu_nisa_5702",
            password = "Pass#5702",
            studentId = 5702L,
            studentName = student.name,
            studentNis = student.nis,
            studentClass = student.classGrade,
            studentDorm = student.dormitory,
            studentDistrict = "Wates",
            parentName = "Ibu Nisa",
            assignedWaliUsername = "ust_ui_swap2",
            assignedWaliName = "Ustadz UI 2",
            schoolId = schoolId
        )

        db.childStudentDao().insert(student)
        db.visitSessionDao().insert(session1)
        db.visitSessionDao().insert(session2)
        db.visitSessionSwapDao().insert(swap)
        db.parentAccessLinkDao().insert(parentLink)

        assertTrue(vm.executeLogin("ortu_nisa_5702", "Pass#5702") is LoginResult.SuccessParent)
        waitUntil {
            vm.activeParentAccessLink.value != null &&
                vm.visitSessionSwaps.value.any { it.studentId == 5702L && it.toSessionId == 5812L }
        }

        val strings = AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides strings) {
                ParentPortalScreen(viewModel = vm, onLogout = {})
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("banner_parent_home_visit_schedule")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Jadwal Dipindah", substring = true).onFirst().assertIsDisplayed()
        composeTestRule.onNodeWithTag("card_parent_summary_visit").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("card_parent_visit_session_5811").assertDoesNotExist()
        composeTestRule.onNodeWithTag("parent_visit_matched_sessions_list")
            .performScrollToNode(hasTestTag("card_parent_visit_session_5812"))
        composeTestRule.onNodeWithTag("card_parent_visit_session_5812")
            .assertIsDisplayed()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("sheet_parent_visit_detail_5812").assertIsDisplayed()
        composeTestRule.onNodeWithTag("banner_parent_visit_swapped_5812")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains("Ortu hadir tgl 25", substring = true)
        composeTestRule.onNodeWithTag("btn_parent_visit_sheet_close").performClick()
        composeTestRule.waitForIdle()

        vm.logout()
        db.visitSessionSwapDao().deleteBySchoolId(schoolId)
        db.visitSessionDao().deleteById(5811L)
        db.visitSessionDao().deleteById(5812L)
        db.parentAccessLinkDao().delete(parentLink)
        db.childStudentDao().delete(student)
    }

    @Test
    fun `Option B shows swap button only for own foster child while keeping district rosters intact`() {
        val strings = AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
        val date1 = dayMillis(2026, Calendar.DECEMBER, 18)
        val session = VisitSession(
            id = 5851L,
            title = "Kunjungan Wates Sesi 1",
            monthYear = "2026-12",
            sessionDatesCsv = date1.toString(),
            selectedDistrictsCsv = "Wates",
            visitTimeRange = "08.00 - 11.00 WIB",
            isActive = true,
            publishedToWali = true,
            publishedToParent = true,
            schoolId = "SRT1-KDR"
        )
        val myKid = ChildStudent(
            id = 5861L,
            name = "Binaanku Satu",
            nis = "5861",
            gender = "L",
            age = 13,
            classGrade = "VII-A",
            dormitory = "Asrama Putra",
            district = "Wates",
            assignedWaliUsername = "ust_budi",
            assignedWaliName = "Ustadz Budi",
            schoolId = "SRT1-KDR"
        )
        val otherWaliKid = ChildStudent(
            id = 5862L,
            name = "Binaan Wali Lain",
            nis = "5862",
            gender = "L",
            age = 13,
            classGrade = "VII-B",
            dormitory = "Asrama Putra",
            district = "Wates",
            assignedWaliUsername = "ust_andi",
            assignedWaliName = "Ustadz Andi",
            schoolId = "SRT1-KDR"
        )
        val unclaimedKid = ChildStudent(
            id = 5863L,
            name = "Siswa Belum Diklaim",
            nis = "5863",
            gender = "P",
            age = 14,
            classGrade = "VIII-A",
            dormitory = "Asrama Putri",
            district = "Wates",
            schoolId = "SRT1-KDR"
        )

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides strings) {
                com.example.ui.dialogs.JadwalKunjunganSheet(
                    sessions = listOf(session),
                    students = listOf(myKid, otherWaliKid, unclaimedKid),
                    visitRecords = emptyList(),
                    isAdmin = true,
                    currentUsername = "ust_budi",
                    waliName = "Ustadz Budi",
                    isAnakSuperAdmin = true,
                    onOpenDaftarHadir = {},
                    onOpenLaporan = {},
                    onSwapStudentSession = { _, _, _, _, _ -> },
                    onDismiss = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Semua siswa kecamatan Wates terlihat, namun tombol Tukar HANYA muncul untuk Binaanku Satu
        composeTestRule.onNodeWithTag("list_jadwal_kunjungan")
            .performScrollToNode(hasTestTag("btn_jadwal_swap_5861"))
        composeTestRule.onNodeWithTag("btn_jadwal_swap_5861")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
        composeTestRule.onNodeWithTag("badge_jadwal_my_foster_5861").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_jadwal_swap_5862").assertDoesNotExist()
        composeTestRule.onNodeWithTag("btn_jadwal_swap_5863").assertDoesNotExist()

        // Filter Binaan Saya menyembunyikan anak non-binaan dengan tetap menyediakan filter Semua Siswa
        composeTestRule.onNodeWithTag("list_jadwal_kunjungan")
            .performScrollToNode(hasTestTag("chip_jadwal_scope_foster"))
        composeTestRule.onNodeWithTag("chip_jadwal_scope_foster")
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("btn_jadwal_swap_5861").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Binaan Wali Lain", substring = false).fetchSemanticsNodes().let {
            assertEquals(0, it.size)
        }
        composeTestRule.onAllNodesWithText("Siswa Belum Diklaim", substring = false).fetchSemanticsNodes().let {
            assertEquals(0, it.size)
        }

        composeTestRule.onNodeWithTag("chip_jadwal_scope_all")
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("list_jadwal_kunjungan")
            .performScrollToNode(androidx.compose.ui.test.hasText("Siswa Belum Diklaim"))
    }

    @Test
    fun `DaftarHadirKunjunganSheet strictly rejects out-of-session check-in across scanner and quick-tap until swapped`(): Unit = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = HealthViewModel(app)
        val db = AppDatabase.getDatabase(app)
        val schoolId = "SRT1-KDR"
        val date1 = dayMillis(2026, Calendar.DECEMBER, 6)
        val date2 = dayMillis(2026, Calendar.DECEMBER, 13)

        val waliAccount = WaliAccount(
            id = 6191L,
            username = "ust_strict_visit",
            password = "Pass#Strict1",
            name = "Ustadz Strict",
            dormitory = "Asrama Putra",
            schoolId = schoolId
        )
        val studentWates = ChildStudent(
            id = 6101L,
            name = "Budi Wates",
            nis = "6101",
            nik = "3506610100010001",
            gender = "L",
            age = 13,
            dormitory = "Asrama Putra",
            classGrade = "VII-A",
            district = "Wates",
            assignedWaliUsername = "ust_strict_visit",
            assignedWaliName = "Ustadz Strict",
            schoolId = schoolId
        )
        val studentPare = ChildStudent(
            id = 6102L,
            name = "Citra Pare",
            nis = "6102",
            nik = "3506610200010002",
            gender = "P",
            age = 14,
            dormitory = "Asrama Putri",
            classGrade = "VIII-B",
            district = "Pare",
            assignedWaliUsername = "ust_strict_visit",
            assignedWaliName = "Ustadz Strict",
            schoolId = schoolId
        )
        val session1 = VisitSession(
            id = 6111L,
            title = "Kunjungan Sesi 1 (6 Des)",
            monthYear = "2026-12",
            sessionDatesCsv = date1.toString(),
            selectedDistrictsCsv = "Wates",
            visitTimeRange = "08.00 - 11.00 WIB",
            isActive = true,
            publishedToWali = true,
            publishedToParent = true,
            schoolId = schoolId
        )
        val session2 = VisitSession(
            id = 6112L,
            title = "Kunjungan Sesi 2 (13 Des)",
            monthYear = "2026-12",
            sessionDatesCsv = date2.toString(),
            selectedDistrictsCsv = "Pare",
            visitTimeRange = "09.00 - 12.00 WIB",
            isActive = true,
            publishedToWali = true,
            publishedToParent = true,
            schoolId = schoolId
        )

        db.waliAccountDao().insert(waliAccount)
        db.childStudentDao().insert(studentWates)
        db.childStudentDao().insert(studentPare)
        db.visitSessionDao().insert(session1)
        db.visitSessionDao().insert(session2)

        assertTrue(vm.executeLogin("ust_strict_visit", "Pass#Strict1") is LoginResult.SuccessWali)
        waitUntil { vm.visitSessions.value.any { it.id == 6112L } }

        val strings = AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
        composeTestRule.setContent {
            val swaps by vm.visitSessionSwaps.collectAsState()
            val records by vm.visitRecords.collectAsState()
            CompositionLocalProvider(LocalAppStrings provides strings) {
                DaftarHadirKunjunganSheet(
                    sessions = listOf(session1, session2),
                    students = listOf(studentWates, studentPare),
                    visitRecords = records,
                    visitSessionSwaps = swaps,
                    schoolProfile = SchoolProfile(schoolName = "SRT 1 Kediri", tenantCode = schoolId),
                    waliName = "Ustadz Strict",
                    currentUsername = "ust_strict_visit",
                    initialTab = 0,
                    onRecordVisitCheckIn = { sess, st, vDate, rel, vName, method, cb ->
                        vm.recordStudentVisitCheckIn(
                            session = sess,
                            student = st,
                            visitDate = vDate,
                            visitorRelation = rel,
                            visitorName = vName,
                            checkInMethod = method,
                            onResult = cb
                        )
                    },
                    onDeleteVisitRecord = {},
                    onDismiss = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        // Switch active session to Sesi 2 (Pare, 13 Des)
        composeTestRule.onNodeWithTag("dropdown_visit_attendance_session").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("option_visit_attendance_session_6112").performClick()
        composeTestRule.waitForIdle()

        // 1. Open camera scanner -> Manual picker -> enter Budi Wates' NIK -> must reject with clear banner
        composeTestRule.onNodeWithTag("btn_open_visit_scanner").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("scanner_fullscreen_root").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_open_manual_student_picker").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("input_manual_nik_haid").performTextReplacement(studentWates.nik)
        composeTestRule.onNodeWithTag("btn_confirm_manual_nik").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("manual_picker_feedback_banner")
            .assertIsDisplayed()
            .assertTextContains("tidak terdaftar pada sesi ini", substring = true)
            .assertTextContains("Budi Wates", substring = true)
        assertTrue(vm.visitRecords.value.none { it.sessionId == 6112L && it.studentId == 6101L })

        // Close manual picker & scanner
        composeTestRule.onNodeWithTag("btn_close_manual_picker_sheet").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("btn_close_scanner").performClick()
        composeTestRule.waitForIdle()

        // 2. Search Budi Wates on Scan tab -> shows "Bukan Sesi Ini" badge & tapping "Ditolak" opens strict notice dialog
        composeTestRule.onAllNodes(hasSetTextAction()).onFirst().performTextReplacement("Budi Wates")
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("list_visit_barcode_tab")
            .performScrollToNode(hasTestTag("btn_scan_quick_checkin_6101"))
        composeTestRule.onNodeWithTag("badge_visit_wrong_session_6101").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_scan_quick_checkin_6101")
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("dialog_visit_session_rejected").assertIsDisplayed()
        composeTestRule.onAllNodesWithText("tidak terdaftar pada sesi ini", substring = true).onFirst().assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_dismiss_visit_session_rejected")
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeTestRule.waitForIdle()
        assertTrue(vm.visitRecords.value.none { it.sessionId == 6112L && it.studentId == 6101L })

        // 3. Direct ViewModel call also rejects Sesi 2 before swap, and flips after Wali swaps Budi -> Sesi 2
        var beforeSwapDone = false
        var beforeSwapAdded = true
        var beforeSwapMsg = ""
        vm.recordStudentVisitCheckIn(session2, studentWates, date2, "Ayah", "Pak Budi") { ok, msg, _ ->
            beforeSwapAdded = ok
            beforeSwapMsg = msg
            beforeSwapDone = true
        }
        waitUntil { beforeSwapDone }
        assertFalse(beforeSwapAdded)
        assertTrue(beforeSwapMsg.contains("tidak terdaftar pada sesi ini", ignoreCase = true))

        vm.swapStudentVisitSession(studentWates, session1, session2, "Ortu bisanya tgl 13", clearPriorCheckIn = false)
        waitUntil { vm.visitSessionSwaps.value.any { it.studentId == 6101L && it.toSessionId == 6112L } }

        // After swap: Sesi 2 succeeds, and old Sesi 1 is now strictly rejected!
        var afterSwapDone = false
        var afterSwapAdded = false
        vm.recordStudentVisitCheckIn(session2, studentWates, date2, "Ayah", "Pak Budi") { ok, _, _ ->
            afterSwapAdded = ok
            afterSwapDone = true
        }
        waitUntil { afterSwapDone }
        assertTrue(afterSwapAdded)

        var oldSessionDone = false
        var oldSessionAdded = true
        vm.recordStudentVisitCheckIn(session1, studentWates, date1, "Ayah", "Pak Budi") { ok, _, _ ->
            oldSessionAdded = ok
            oldSessionDone = true
        }
        waitUntil { oldSessionDone }
        assertFalse(oldSessionAdded)

        vm.logout()
        db.visitRecordDao().deleteBySchoolId(schoolId)
        db.visitSessionSwapDao().deleteBySchoolId(schoolId)
        db.visitSessionDao().deleteById(6111L)
        db.visitSessionDao().deleteById(6112L)
        db.childStudentDao().delete(studentWates)
        db.childStudentDao().delete(studentPare)
        db.waliAccountDao().delete(waliAccount)
    }

    @Test
    fun `Swapping visit session updates confirmation in-place and updates Parent Portal QR barcode and PDF ticket`(): Unit = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val vm = HealthViewModel(app)
        val db = AppDatabase.getDatabase(app)
        val schoolId = "SRT1-KDR"
        val today = VisitHelper.normalizeDayStart(System.currentTimeMillis())
        val date1 = today + 3L * 24L * 60L * 60L * 1000L
        val date2 = today + 10L * 24L * 60L * 60L * 1000L

        val waliAccount = WaliAccount(
            id = 6291L,
            username = "ust_barcode_swap",
            password = "Pass#Barcode1",
            name = "Ustadz Barcode",
            dormitory = "Asrama Putri",
            schoolId = schoolId
        )
        val student = ChildStudent(
            id = 6211L,
            name = "Rania Putri",
            nis = "6211",
            nik = "3506621100010001",
            gender = "P",
            age = 14,
            dormitory = "Asrama Putri",
            classGrade = "VIII-A",
            district = "Wates",
            assignedWaliUsername = "ust_barcode_swap",
            assignedWaliName = "Ustadz Barcode",
            schoolId = schoolId
        )
        val session1 = VisitSession(
            id = 6201L,
            title = "Kunjungan Sesi 1 (Tgl 6)",
            monthYear = "2026-12",
            sessionDatesCsv = date1.toString(),
            selectedDistrictsCsv = "Wates",
            visitTimeRange = "08.00 - 11.00 WIB",
            isActive = true,
            publishedToWali = true,
            publishedToParent = true,
            schoolId = schoolId
        )
        val session2 = VisitSession(
            id = 6202L,
            title = "Kunjungan Sesi 2 (Tgl 13)",
            monthYear = "2026-12",
            sessionDatesCsv = date2.toString(),
            selectedDistrictsCsv = "Pare",
            visitTimeRange = "09.00 - 12.00 WIB",
            isActive = true,
            publishedToWali = true,
            publishedToParent = true,
            schoolId = schoolId
        )
        val parentLink = ParentAccessLink(
            id = 6281L,
            username = "ortu_rania_6211",
            password = "Pass#Rania6211",
            studentId = 6211L,
            studentName = student.name,
            studentNis = student.nis,
            studentClass = student.classGrade,
            studentDorm = student.dormitory,
            studentDistrict = "Wates",
            parentName = "Ibu Rania",
            assignedWaliUsername = "ust_barcode_swap",
            assignedWaliName = "Ustadz Barcode",
            schoolId = schoolId
        )

        db.waliAccountDao().insert(waliAccount)
        db.childStudentDao().insert(student)
        db.visitSessionDao().insert(session1)
        db.visitSessionDao().insert(session2)
        db.parentAccessLinkDao().insert(parentLink)

        // 1. Confirm HADIR on Sesi 1 & verify original token
        assertTrue(vm.executeLogin("ust_barcode_swap", "Pass#Barcode1") is LoginResult.SuccessWali)
        waitUntil { vm.visitSessions.value.any { it.id == 6202L } }

        var confSaved = false
        vm.saveVisitConfirmation(
            session = session1,
            student = student,
            visitDate = date1,
            visitorName = "Ibu Rania",
            visitorRelation = "Ibu",
            attendanceStatus = VisitConfirmation.STATUS_HADIR,
            estimatedArrivalTime = "08:30 WIB",
            notes = ""
        ) { _, _ -> confSaved = true }
        waitUntil { confSaved && vm.visitConfirmations.value.any { it.sessionId == 6201L && it.studentId == 6211L } }

        val originalConf = vm.visitConfirmations.value.first { it.sessionId == 6201L && it.studentId == 6211L }
        val originalToken = VisitHelper.buildBarcodeToken(6201L, 6211L)
        val expectedNewToken = VisitHelper.buildBarcodeToken(6202L, 6211L)
        assertEquals(originalToken, originalConf.barcodeToken)

        // 2. Wali swaps Sesi 1 -> Sesi 2: confirmation updates IN-PLACE (same ID!) to Sesi 2's barcode token
        vm.swapStudentVisitSession(student, session1, session2, "Ortu pindah ke Sesi 2", clearPriorCheckIn = false)
        waitUntil {
            vm.visitSessionSwaps.value.any { it.studentId == 6211L && it.toSessionId == 6202L } &&
                vm.visitConfirmations.value.any { it.id == originalConf.id && it.sessionId == 6202L }
        }
        val migratedConf = vm.visitConfirmations.value.first { it.id == originalConf.id }
        assertEquals(6202L, migratedConf.sessionId)
        assertEquals(date2, migratedConf.visitDate)
        assertEquals(expectedNewToken, migratedConf.barcodeToken)
        assertTrue(vm.visitConfirmations.value.none { it.sessionId == 6201L && it.studentId == 6211L })

        // 3. Even if confirmation had stale sessionId=6201L before sync finishes, ParentPortalPdfHelper resolves Sesi 2's token
        val unmigratedSnapshot = originalConf.copy(sessionId = 6201L, barcodeToken = originalToken)
        val activeSwap = vm.visitSessionSwaps.value.first { it.studentId == 6211L }
        val pdfTexts = mutableListOf<String>()
        val bitmaps = mutableListOf<Bitmap>()
        ParentPortalPdfHelper.renderStudentVisitPassPages(
            context = app,
            student = student,
            matchedSessions = listOf(session2),
            confirmations = listOf(unmigratedSnapshot),
            visitRecords = emptyList(),
            visitSessionSwaps = listOf(activeSwap),
            waliName = "Ustadz Barcode",
            schoolProfile = SchoolProfile(schoolName = "SRT 1 Kediri", shortName = "SRT 1", tenantCode = schoolId),
            startNewCanvas = {
                val bmp = Bitmap.createBitmap(595, 842, Bitmap.Config.ARGB_8888)
                bitmaps.add(bmp)
                object : Canvas(bmp) {
                    override fun drawText(text: String, x: Float, y: Float, paint: Paint) {
                        pdfTexts.add(text)
                        super.drawText(text, x, y, paint)
                    }
                }
            }
        )
        bitmaps.forEach { it.recycle() }
        val combinedPdfText = pdfTexts.joinToString(" | ")
        assertTrue(combinedPdfText.contains(expectedNewToken))
        assertFalse(combinedPdfText.contains(originalToken))

        // 4. Parent logs in & views ParentPortalScreen -> barcode token & QR card reflect Sesi 2!
        vm.logout()
        assertTrue(vm.executeLogin("ortu_rania_6211", "Pass#Rania6211") is LoginResult.SuccessParent)
        waitUntil {
            vm.activeParentAccessLink.value != null &&
                vm.visitSessionSwaps.value.any { it.studentId == 6211L && it.toSessionId == 6202L }
        }

        val strings = AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides strings) {
                ParentPortalScreen(viewModel = vm, onLogout = {})
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("card_parent_summary_visit").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("card_parent_visit_session_6201").assertDoesNotExist()
        composeTestRule.onNodeWithTag("parent_visit_matched_sessions_list")
            .performScrollToNode(hasTestTag("card_parent_visit_session_6202"))
        composeTestRule.onNodeWithTag("card_parent_visit_session_6202").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("sheet_parent_visit_detail_6202").assertIsDisplayed()
        composeTestRule.onNodeWithTag("card_parent_visit_barcode_6202").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("img_parent_visit_qrcode_6202").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("text_parent_visit_barcode_token_6202")
            .performScrollTo()
            .assertIsDisplayed()
            .assertTextContains(expectedNewToken, substring = true)

        vm.logout()
        db.visitConfirmationDao().deleteBySchoolId(schoolId)
        db.visitSessionSwapDao().deleteBySchoolId(schoolId)
        db.visitSessionDao().deleteById(6201L)
        db.visitSessionDao().deleteById(6202L)
        db.parentAccessLinkDao().delete(parentLink)
        db.childStudentDao().delete(student)
        db.waliAccountDao().delete(waliAccount)
    }
}
