package com.example

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.AppDatabase
import com.example.data.model.ChildStudent
import com.example.ui.HealthViewModel
import com.example.ui.dialogs.ImportStudentsCsvDialog
import com.example.util.StudentCsvParser
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.AppLanguageManager
import com.example.util.i18n.LocalAppStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class CsvImportFeatureRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `ImportStudentsCsvDialog displays dorm badges and unclear gender warning`() {
        val sampleCsv = """
            No,Nama,Kelas,Jenjang,Alamat,Jenis Kelamin,NIK,NO KK,TEMPAT LAHIR,TANGGAL LAHIR,NAMA IBU,NISN,KECAMATAN,NO HP ORANG TUA
            1,Ahmad Putra,VII-1,SMP,Kediri,L,3506010101120001,3506010101120009,Kediri,01-01-2013,Siti,0123456781,Semen,081234567801
            2,Aisyah Putri,VII-2,SMP,Kediri,P,3506010101120002,3506010101120009,Kediri,02-01-2013,Aminah,0123456782,Semen,081234567802
            3,Siswa KosongJK,VII-3,SMP,Kediri,,3506010101120003,3506010101120009,Kediri,03-01-2013,Fatimah,0123456783,Semen,081234567803
        """.trimIndent()

        composeTestRule.setContent {
            CompositionLocalProvider(
                LocalAppStrings provides AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
            ) {
                ImportStudentsCsvDialog(
                    currentSchoolId = "SRT1-KDR",
                    schoolName = "Sekolah Rakyat SRT 1 Kediri",
                    onDismiss = {},
                    onImportConfirm = { _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithTag("csv_text_input").performTextReplacement(sampleCsv)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("csv_unclear_gender_warning").performScrollTo().assertIsDisplayed()
        composeTestRule.onAllNodesWithText("Asrama Putra (L)").onFirst().performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Asrama Putri (P)").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("JK kosong → default L").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `saveImportedStudents preserves custom dorm when same gender and updates dorm when gender changes`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val db = AppDatabase.getDatabase(app)
        db.childStudentDao().deleteAll()

        val customMaleId = 888001L
        val wrongGenderId = 888002L
        db.childStudentDao().insertAll(
            listOf(
                ChildStudent(
                    id = customMaleId,
                    name = "Budi Santoso",
                    nis = "111001",
                    gender = "L",
                    age = 13,
                    dormitory = "Asrama Putra B",
                    classGrade = "VII-1",
                    schoolId = "SRT-TEST1"
                ),
                ChildStudent(
                    id = wrongGenderId,
                    name = "Siti Aisyah",
                    nis = "111002",
                    gender = "L",
                    age = 13,
                    dormitory = "Asrama Putra",
                    classGrade = "VII-2",
                    schoolId = "SRT-TEST1"
                )
            )
        )

        val reimportCsv = """
            No,Nama,Kelas,Jenjang,Alamat,Jenis Kelamin,NIK,NO KK,TEMPAT LAHIR,TANGGAL LAHIR,NAMA IBU,NISN,KECAMATAN,NO HP ORANG TUA
            1,Budi Santoso,VII-1,SMP,Kediri,L,3506010101120001,3506010101120009,Kediri,01-01-2013,Ibu Budi,111001,Semen,081234567801
            2,Siti Aisyah,VII-2,SMP,Kediri,P,3506010101120002,3506010101120009,Kediri,02-01-2013,Ibu Siti,111002,Semen,081234567802
        """.trimIndent()
        val parsed = StudentCsvParser.parseCsv(reimportCsv, "SRT-TEST1")

        val vm = HealthViewModel(app)
        var doneCount = 0
        vm.saveImportedStudents(parsed, replace = false, schoolId = "SRT-TEST1") { doneCount = it }
        var ticks = 0
        while (doneCount == 0 && ticks < 20) {
            ShadowLooper.idleMainLooper()
            delay(50)
            ticks++
        }
        ShadowLooper.idleMainLooper()

        val saved = db.childStudentDao().getStudentsBySchool("SRT-TEST1").first()
        assertEquals(2, saved.size)
        val budi = saved.first { it.id == customMaleId }
        val siti = saved.first { it.id == wrongGenderId }

        assertEquals("Asrama Putra B", budi.dormitory)
        assertEquals("P", siti.gender)
        assertEquals("Asrama Putri", siti.dormitory)
    }

    @Test
    fun `ImportWaliCsvDialog parses semicolon Excel CSV without stacking and renders preview cards`() {
        val semicolonCsv = """
            Nama Lengkap;Asrama;No WhatsApp;Username;Password
            Abd.Rahman;Asrama Putra;085851305078;abdrahman;C3rdasBersama
            Sari Dewi;Asrama Putri;081234567891;saridevi;Sari#7294
        """.trimIndent()

        composeTestRule.setContent {
            CompositionLocalProvider(
                LocalAppStrings provides AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
            ) {
                com.example.ui.dialogs.ImportWaliCsvDialog(
                    currentSchoolId = "SRT-BWY",
                    schoolName = "SRT 1 Kab. Banyuwangi",
                    onDismiss = {},
                    onImportConfirm = { _, _ -> }
                )
            }
        }

        composeTestRule.onNodeWithTag("csv_wali_input").performTextReplacement(semicolonCsv)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("wali_preview_card_0").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Abd.Rahman").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Username: abdrahman • Password: C3rdasBersama").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Sari Dewi").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Pemisah terdeteksi: Titik koma (;) • ID Sekolah: SRT-BWY").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `saveImportedWaliAccounts updates existing account by username and preserves profile metadata`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val db = AppDatabase.getDatabase(app)
        db.waliAccountDao().deleteAll()

        val existingId = 999001L
        db.waliAccountDao().insert(
            com.example.data.model.WaliAccount(
                id = existingId,
                name = "Abd.Rahman",
                username = "abdrahman",
                password = "OldPassword",
                dormitory = "Asrama Putra",
                phone = "085851305078",
                schoolId = "SRT-BWY",
                photoUrl = "https://example.com/photo.jpg",
                bio = "Koordinator Putra"
            )
        )

        val reimportCsv = """
            Nama Lengkap;Asrama;No WhatsApp;Username;Password
            Abd. Rahman;Asrama Putra;085851305078;abdrahman;NewPass#2026
            Sari Dewi;Asrama Putri;081234567891;saridevi;Sari#7294
        """.trimIndent()
        val parsed = StudentCsvParser.parseWaliCsv(reimportCsv, "SRT-BWY").accounts

        val vm = HealthViewModel(app)
        var doneCount = 0
        vm.saveImportedWaliAccounts(parsed, replace = false, schoolId = "SRT-BWY") { doneCount = it }
        var ticks = 0
        while (doneCount == 0 && ticks < 20) {
            ShadowLooper.idleMainLooper()
            delay(50)
            ticks++
        }
        ShadowLooper.idleMainLooper()

        val saved = db.waliAccountDao().getAccountsBySchoolList("SRT-BWY")
        assertEquals(2, saved.size)
        val rahman = saved.first { it.username == "abdrahman" }
        assertEquals(existingId, rahman.id)
        assertEquals("Abd. Rahman", rahman.name)
        assertEquals("NewPass#2026", rahman.password)
        assertEquals("https://example.com/photo.jpg", rahman.photoUrl)
        assertEquals("Koordinator Putra", rahman.bio)
    }
}
