package com.example

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.AppDatabase
import com.example.data.model.ChildStudent
import com.example.data.model.KonselingHelper
import com.example.data.model.KonselingRecord
import com.example.data.model.PedomanRiskCategory
import com.example.data.model.PelanggaranHelper
import com.example.data.model.PelanggaranRecord
import com.example.data.model.SchoolCalendarNote
import com.example.data.model.SchoolProfile
import com.example.data.model.SharedJournalHelper
import com.example.data.model.SharedJournalNote
import com.example.data.model.VisitHelper
import com.example.data.model.VisitSession
import com.example.data.model.WaliAccount
import com.example.ui.HealthViewModel
import com.example.ui.UserRole
import com.example.ui.dialogs.PelanggaranTindakLanjutSheet
import com.example.ui.dialogs.StudentDetailDialog
import com.example.ui.dialogs.StudentDetailTab
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.AppLanguageManager
import com.example.util.i18n.LocalAppStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class AnakAdminUtamaRobolectricTest {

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

    private suspend fun seedAccountsAndStudent(
        db: AppDatabase,
        schoolId: String = "SRT1-KDR"
    ): ChildStudent {
        db.clearAllTables()
        db.waliAccountDao().insert(
            WaliAccount(
                name = "Anak Admin Utama",
                username = "anak_admin_utama",
                password = "Password1!",
                dormitory = "Semua",
                role = WaliAccount.ROLE_WALI_ANAK_ADMIN,
                schoolId = schoolId
            )
        )
        db.waliAccountDao().insert(
            WaliAccount(
                name = "Wali Pemilik",
                username = "wali_pemilik",
                password = "Password1!",
                dormitory = "Asrama A",
                role = WaliAccount.ROLE_WALI,
                schoolId = schoolId
            )
        )
        val studentId = db.childStudentDao().insert(
            ChildStudent(
                id = 9101L,
                name = "Fajar Pratama",
                nis = "9101",
                nik = "3506910100010001",
                gender = "L",
                age = 14,
                dormitory = "Asrama A",
                classGrade = "VIII-A",
                district = "Pare",
                assignedWaliUsername = "wali_pemilik",
                assignedWaliName = "Wali Pemilik",
                schoolId = schoolId
            )
        )
        return db.childStudentDao().getById(studentId)!!
    }

    @Test
    fun `anak admin utama can create launch delete visit sessions choose districts swap any foster student and edit any student profile`(): Unit = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val db = AppDatabase.getDatabase(app)
        val student = seedAccountsAndStudent(db)

        val vm = HealthViewModel(app)
        vm.updateSchoolProfile(SchoolProfile(schoolName = "SRT 1 Kediri", shortName = "SRT 1", tenantCode = "SRT1-KDR"))
        vm.executeLogin("anak_admin_utama", "Password1!", rememberMe = false)
        waitUntil { vm.isAnakAdminSekolah.value && vm.students.value.isNotEmpty() }

        assertTrue(vm.isAnakAdminSekolah.value)
        // Anak Admin Utama can edit students even when assigned to another Wali
        assertTrue(vm.canCurrentUserEditStudent(student))
        assertTrue(
            VisitHelper.canWaliSwapStudent(
                student = student,
                isAdmin = false,
                currentUsername = "anak_admin_utama",
                currentWaliName = "Anak Admin Utama",
                isAnakSuperAdmin = false,
                isAnakAdminSekolah = true
            )
        )

        val date1 = dayMillis(2026, Calendar.DECEMBER, 18)
        val date2 = dayMillis(2026, Calendar.DECEMBER, 25)
        var session1: VisitSession? = null
        var session2: VisitSession? = null

        vm.createVisitSession(
            title = "Kunjungan Kec. Pare & Kandat",
            monthYear = "2026-12",
            visitDates = listOf(date1),
            selectedDistricts = listOf("Pare", "Kandat"),
            description = "Sesi 1",
            visitTimeRange = "08:00 - 15:00"
        ) { created -> session1 = created }
        waitUntil { session1 != null }
        assertNotNull(session1)
        assertEquals(listOf("Pare", "Kandat"), session1!!.getDistrictsList())

        // Draft session is immediately visible to Anak Admin Utama in waliVisibleVisitSessions
        waitUntil { vm.waliVisibleVisitSessions.value.any { it.id == session1!!.id } }
        assertTrue(vm.waliVisibleVisitSessions.value.any { it.id == session1!!.id })

        // Update session districts & launch to Wali
        var updatedSess: VisitSession? = null
        vm.updateVisitSession(
            session = session1!!,
            title = "Kunjungan Kec. Pare",
            monthYear = "2026-12",
            visitDates = listOf(date1),
            selectedDistricts = listOf("Pare"),
            description = "Sesi 1 Update",
            visitTimeRange = "09:00 - 15:00"
        ) { updated -> updatedSess = updated }
        waitUntil { updatedSess != null }
        assertEquals(listOf("Pare"), updatedSess!!.getDistrictsList())

        vm.createVisitSession(
            title = "Kunjungan Kec. Wates",
            monthYear = "2026-12",
            visitDates = listOf(date2),
            selectedDistricts = listOf("Wates"),
            description = "Sesi 2",
            visitTimeRange = "08:00 - 15:00"
        ) { created -> session2 = created }
        waitUntil { session2 != null }

        // Swap student assigned to wali_pemilik across sessions as Anak Admin Utama
        var swapOk = false
        vm.swapStudentVisitSession(
            student = student,
            fromSession = updatedSess!!,
            targetSession = session2!!,
            reason = "Atur ulang rombongan kecamatan"
        ) { ok, _, _ -> swapOk = ok }
        waitUntil { swapOk }
        assertTrue(swapOk)
        assertTrue(vm.visitSessionSwaps.value.any { it.studentId == student.id && it.toSessionId == session2!!.id })

        // Revert the swap as Anak Admin Utama
        val activeSwap = vm.visitSessionSwaps.value.first { it.studentId == student.id }
        var revertOk = false
        vm.revertVisitSessionSwap(activeSwap) { ok, _ -> revertOk = ok }
        waitUntil { revertOk }
        assertTrue(revertOk)

        // Delete session2
        var deleteDone = false
        vm.deleteVisitSession(session2!!) { deleteDone = true }
        waitUntil { deleteDone }
        assertNull(db.visitSessionDao().getById(session2!!.id))

        // Regular Wali still cannot edit another Wali's student or create visit sessions
        vm.executeLogin("wali_pemilik", "Password1!", rememberMe = false)
        waitUntil { !vm.isAnakAdminSekolah.value && vm.currentUsername.value == "wali_pemilik" }
        var regularWaliCreated: VisitSession? = updatedSess
        vm.createVisitSession(
            title = "Seharusnya Gagal",
            monthYear = "2026-12",
            visitDates = listOf(date2),
            selectedDistricts = listOf("Wates")
        ) { created -> regularWaliCreated = created }
        delay(80)
        assertNull(regularWaliCreated)
        val otherStudent = student.copy(id = 9102L, assignedWaliUsername = "other_wali", assignedWaliName = "Other Wali")
        assertFalse(vm.canCurrentUserEditStudent(otherStudent))
    }

    @Test
    fun `anak admin utama can delete public notes calendar and normal violations and edit violations while counseling private notes and confidential violations remain strictly protected`(): Unit = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val db = AppDatabase.getDatabase(app)
        val student = seedAccountsAndStudent(db)
        val now = System.currentTimeMillis()

        val publicJournalId = db.sharedJournalNoteDao().insert(
            SharedJournalNote(
                id = 8101L,
                schoolId = "SRT1-KDR",
                category = SharedJournalHelper.CATEGORY_ATURAN,
                title = "Aturan Piket",
                content = "Aturan bersama asrama",
                authorUsername = "wali_pemilik",
                authorName = "Wali Pemilik",
                createdAt = now,
                updatedAt = now
            )
        )
        val privateJournalId = db.sharedJournalNoteDao().insert(
            SharedJournalNote(
                id = 8102L,
                schoolId = "SRT1-KDR",
                category = SharedJournalHelper.CATEGORY_PRIBADI,
                title = "Catatan Pribadi Wali",
                content = "Hanya untuk wali pemilik",
                authorUsername = "wali_pemilik",
                authorName = "Wali Pemilik",
                createdAt = now,
                updatedAt = now
            )
        )
        val calendarNoteId = db.schoolCalendarNoteDao().insert(
            SchoolCalendarNote(
                id = 8201L,
                schoolId = "SRT1-KDR",
                dateKey = "2026-12-20",
                dateMillis = dayMillis(2026, Calendar.DECEMBER, 20),
                title = "Agenda Wali Pemilik",
                description = "Rapat kamar",
                authorUsername = "wali_pemilik",
                authorName = "Wali Pemilik",
                createdAt = now,
                updatedAt = now
            )
        )
        val konselingId = db.konselingRecordDao().insert(
            KonselingRecord(
                id = 8301L,
                studentId = student.id,
                studentName = student.name,
                ownerWaliUsername = "wali_pemilik",
                ownerWaliName = "Wali Pemilik",
                isConfidential = true,
                title = "Sesi Konseling Rahasia",
                summary = "Curhat pribadi siswa",
                schoolId = "SRT1-KDR",
                createdAt = now,
                updatedAt = now
            )
        )
        val normalViolationId = db.pelanggaranRecordDao().insert(
            PelanggaranRecord(
                id = 8401L,
                schoolId = "SRT1-KDR",
                studentId = student.id,
                studentName = student.name,
                ruleCode = "R-01",
                riskCategory = PedomanRiskCategory.RINGAN.code,
                points = 5,
                title = "Terlambat piket pagi",
                chronology = "Terlambat 10 menit",
                isConfidential = false,
                reportedByUsername = "wali_pemilik",
                reportedByName = "Wali Pemilik",
                assignedWaliUsername = "wali_pemilik",
                createdAt = now,
                updatedAt = now
            )
        )
        val confidentialViolationId = db.pelanggaranRecordDao().insert(
            PelanggaranRecord(
                id = 8402L,
                schoolId = "SRT1-KDR",
                studentId = student.id,
                studentName = student.name,
                ruleCode = "B-08",
                riskCategory = PedomanRiskCategory.BERAT.code,
                points = 80,
                title = "Kasus Sensitif Pihak Lain",
                chronology = "Detail rahasia",
                isConfidential = true,
                reportedByUsername = "wali_pemilik",
                reportedByName = "Wali Pemilik",
                assignedWaliUsername = "wali_pemilik",
                createdAt = now,
                updatedAt = now
            )
        )

        val vm = HealthViewModel(app)
        vm.updateSchoolProfile(SchoolProfile(schoolName = "SRT 1 Kediri", shortName = "SRT 1", tenantCode = "SRT1-KDR"))
        vm.executeLogin("anak_admin_utama", "Password1!", rememberMe = false)
        waitUntil { vm.isAnakAdminSekolah.value && vm.pelanggaranRecords.value.size == 2 }

        // 1. Public SharedJournalNote -> CAN delete; Private note -> CANNOT see or delete
        val publicJournal = db.sharedJournalNoteDao().getAllNotesIncludingDeletedList().first { it.id == publicJournalId }
        val privateJournal = db.sharedJournalNoteDao().getAllNotesIncludingDeletedList().first { it.id == privateJournalId }
        assertTrue(vm.sharedJournalNotes.value.none { it.id == privateJournalId })
        assertFalse(
            SharedJournalHelper.canManageNote(
                note = privateJournal,
                currentUsername = "anak_admin_utama",
                currentWaliName = "Anak Admin Utama",
                isAdmin = false,
                isAnakSuperAdmin = false,
                isAnakAdminSekolah = true
            )
        )
        var deletePublicJournalOk = false
        vm.deleteSharedJournalNote(publicJournal) { ok, _ -> deletePublicJournalOk = ok }
        waitUntil { deletePublicJournalOk }
        assertTrue(db.sharedJournalNoteDao().getAllNotesIncludingDeletedList().first { it.id == publicJournalId }.isDeleted)

        var deletePrivateJournalOk = true
        vm.deleteSharedJournalNote(privateJournal) { ok, _ -> deletePrivateJournalOk = ok }
        delay(100)
        assertFalse(deletePrivateJournalOk)
        assertFalse(db.sharedJournalNoteDao().getAllNotesIncludingDeletedList().first { it.id == privateJournalId }.isDeleted)

        // 2. SchoolCalendarNote authored by another Wali -> CAN delete
        val calNote = db.schoolCalendarNoteDao().getAllNotesIncludingDeletedList().first { it.id == calendarNoteId }
        var deleteCalOk = false
        vm.deleteSchoolCalendarNote(calNote) { ok, _ -> deleteCalOk = ok }
        waitUntil { deleteCalOk }
        assertTrue(db.schoolCalendarNoteDao().getAllNotesIncludingDeletedList().first { it.id == calendarNoteId }.isDeleted)

        // 3. KonselingRecord authored by another Wali -> STRICTLY PROTECTED (cannot edit, toggle, or delete)
        val konselingRec = db.konselingRecordDao().getAllRecordsList().first { it.id == konselingId }
        var editKonselingOk = true
        vm.editKonselingRecord(
            existingRecord = konselingRec,
            entryType = KonselingHelper.ENTRY_SESI,
            topic = konselingRec.topic,
            urgencyLevel = konselingRec.urgencyLevel,
            moodLevel = konselingRec.moodLevel,
            title = "Diubah Pihak Lain",
            summary = "Seharusnya ditolak"
        ) { ok, _ -> editKonselingOk = ok }
        var toggleKonselingOk = true
        vm.toggleKonselingStatus(konselingRec) { ok, _ -> toggleKonselingOk = ok }
        var deleteKonselingOk = true
        vm.deleteKonselingRecord(konselingRec) { ok, _ -> deleteKonselingOk = ok }
        delay(150)
        assertFalse(editKonselingOk)
        assertFalse(toggleKonselingOk)
        assertFalse(deleteKonselingOk)
        assertNotNull(db.konselingRecordDao().getAllRecordsList().firstOrNull { it.id == konselingId })

        // 4. PelanggaranRecord: non-confidential CAN be edited & deleted; confidential CANNOT be edited or deleted
        val normalViolation = db.pelanggaranRecordDao().getRecordsBySchoolList("SRT1-KDR").first { it.id == normalViolationId }
        val confidentialViolation = db.pelanggaranRecordDao().getRecordsBySchoolList("SRT1-KDR").first { it.id == confidentialViolationId }

        var editNormalOk = false
        vm.savePelanggaranRecord(
            student = student,
            ruleCode = "R-02",
            title = "Diperbarui Anak Admin",
            chronology = "Kronologi diperbarui",
            location = "Asrama A",
            existingRecord = normalViolation
        ) { ok, _, _ -> editNormalOk = ok }
        waitUntil { editNormalOk }
        val updatedNormal = db.pelanggaranRecordDao().getRecordsBySchoolList("SRT1-KDR").first { it.id == normalViolationId }
        assertEquals("R-02", updatedNormal.ruleCode)
        assertEquals("Diperbarui Anak Admin", updatedNormal.title)

        var editConfidentialOk = true
        vm.savePelanggaranRecord(
            student = student,
            ruleCode = "B-08",
            title = "Coba Edit Rahasia",
            chronology = "Tidak boleh tembus",
            location = "Asrama A",
            isConfidential = true,
            existingRecord = confidentialViolation
        ) { ok, _, _ -> editConfidentialOk = ok }
        delay(100)
        assertFalse(editConfidentialOk)
        assertEquals("Kasus Sensitif Pihak Lain", db.pelanggaranRecordDao().getRecordsBySchoolList("SRT1-KDR").first { it.id == confidentialViolationId }.title)

        var deleteConfidentialOk = true
        vm.deletePelanggaranRecord(confidentialViolation) { ok, _ -> deleteConfidentialOk = ok }
        delay(100)
        assertFalse(deleteConfidentialOk)
        assertFalse(db.pelanggaranRecordDao().getAllRecordsIncludingDeletedList().first { it.id == confidentialViolationId }.isDeleted)

        var deleteNormalOk = false
        vm.deletePelanggaranRecord(updatedNormal) { ok, _ -> deleteNormalOk = ok }
        waitUntil { deleteNormalOk }
        assertTrue(db.pelanggaranRecordDao().getAllRecordsIncludingDeletedList().first { it.id == normalViolationId }.isDeleted)
    }

    @Test
    fun `UI exposes edit and delete buttons to anak admin utama for non-confidential violations only`() {
        val strings = AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
        val student = ChildStudent(
            id = 9201L,
            name = "Nadia Putri",
            nis = "9201",
            gender = "P",
            age = 15,
            dormitory = "Asrama Putri",
            classGrade = "IX-A",
            assignedWaliUsername = "wali_pemilik",
            schoolId = "SRT1-KDR"
        )
        val normalCase = PelanggaranRecord(
            id = 9301L,
            studentId = 9201L,
            studentName = "Nadia Putri",
            ruleCode = "R-01",
            riskCategory = PedomanRiskCategory.RINGAN.code,
            points = 5,
            title = "Kasus Biasa Milik Wali Lain",
            reportedByUsername = "wali_pemilik",
            assignedWaliUsername = "wali_pemilik",
            isConfidential = false,
            followUpStatus = PelanggaranHelper.STATUS_BARU,
            schoolId = "SRT1-KDR"
        )
        val confidentialCase = PelanggaranRecord(
            id = 9302L,
            studentId = 9201L,
            studentName = "Nadia Putri",
            ruleCode = "B-08",
            riskCategory = PedomanRiskCategory.BERAT.code,
            points = 80,
            title = "Kasus Rahasia Milik Wali Lain",
            reportedByUsername = "wali_pemilik",
            assignedWaliUsername = "wali_pemilik",
            isConfidential = true,
            followUpStatus = PelanggaranHelper.STATUS_BARU,
            schoolId = "SRT1-KDR"
        )

        var editedRecordId: Long? = null
        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides strings) {
                StudentDetailDialog(
                    student = student,
                    studentRecords = emptyList(),
                    pelanggaranRecords = listOf(normalCase, confidentialCase),
                    pelanggaranLogs = emptyList(),
                    currentUsername = "anak_admin_utama",
                    waliName = "Anak Admin Utama",
                    isAdminUser = false,
                    userRole = UserRole.WALI,
                    isAnakAdminSekolah = true,
                    initialTab = StudentDetailTab.PELANGGARAN,
                    onEditPelanggaranRecord = { editedRecordId = it.id },
                    onDeletePelanggaranRecord = {},
                    onDismiss = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("btn_edit_pelanggaran_9301").assertIsDisplayed().performClick()
        composeTestRule.onNodeWithTag("btn_delete_pelanggaran_9301").assertIsDisplayed()
        assertEquals(9301L, editedRecordId)

        composeTestRule.onNodeWithTag("btn_edit_pelanggaran_9302").assertDoesNotExist()
        composeTestRule.onNodeWithTag("btn_delete_pelanggaran_9302").assertDoesNotExist()
    }

    @Test
    fun `PelanggaranTindakLanjutSheet exposes edit and delete buttons to anak admin utama for normal cases only`() {
        val strings = AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
        val normalCase = PelanggaranRecord(
            id = 9401L,
            studentId = 9201L,
            studentName = "Nadia Putri",
            ruleCode = "S-01",
            riskCategory = PedomanRiskCategory.SEDANG.code,
            points = 25,
            title = "Kasus Sedang Wali Lain",
            reportedByUsername = "wali_pemilik",
            assignedWaliUsername = "wali_pemilik",
            isConfidential = false,
            followUpStatus = PelanggaranHelper.STATUS_PEMBINAAN,
            schoolId = "SRT1-KDR"
        )
        val confidentialCase = PelanggaranRecord(
            id = 9402L,
            studentId = 9201L,
            studentName = "Nadia Putri",
            ruleCode = "B-09",
            riskCategory = PedomanRiskCategory.BERAT.code,
            points = 80,
            title = "Kasus Rahasia B-09",
            reportedByUsername = "wali_pemilik",
            assignedWaliUsername = "wali_pemilik",
            isConfidential = true,
            followUpStatus = PelanggaranHelper.STATUS_ESKALASI_PUSAT,
            schoolId = "SRT1-KDR"
        )

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides strings) {
                PelanggaranTindakLanjutSheet(
                    records = listOf(normalCase, confidentialCase),
                    currentUsername = "anak_admin_utama",
                    currentWaliName = "Anak Admin Utama",
                    isAdminUser = false,
                    userRole = UserRole.WALI,
                    isAnakAdminSekolah = true,
                    onDismiss = {},
                    onUpdateFollowUp = { _, _, _, _, _ -> },
                    onEditPelanggaranRecord = {},
                    onDeletePelanggaranRecord = {},
                    onLinkToKonseling = {},
                    onExportBeritaAcaraPdf = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("btn_tl_edit_pelanggaran_9401").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_tl_delete_pelanggaran_9401").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_tl_edit_pelanggaran_9402").assertDoesNotExist()
        composeTestRule.onNodeWithTag("btn_tl_delete_pelanggaran_9402").assertDoesNotExist()
    }
}
