package com.example

import android.app.Application
import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.printToString
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.AppDatabase
import com.example.data.model.SchoolCalendarHelper
import com.example.data.model.SchoolCalendarNote
import com.example.data.model.SchoolProfile
import com.example.data.model.SharedJournalHelper
import com.example.data.remote.pocketbase.PbSchoolCalendarNoteDto
import com.example.ui.HealthViewModel
import com.example.ui.components.DashboardTopHeroPager
import com.example.ui.components.TourCoordinateRegistry
import com.example.ui.dialogs.SchoolCalendarSheet
import com.example.util.HolidayType
import com.example.util.IndonesianCalendarHelper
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
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class SchoolCalendarRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `javanese pasaran hijriyah and indonesia holidays match reference calendar accuracy`() {
        val dec12 = IndonesianCalendarHelper.computeDateInfo(2026, 12, 12)
        assertEquals("SABTU", dec12.dayOfWeekNameId)
        assertEquals("Pon", dec12.pasaranName)
        assertEquals(2, dec12.lunarDay)
        assertEquals("Rejeb", dec12.javaneseMonthName)
        assertEquals("Rajab", dec12.hijriMonthName)
        assertEquals(1960, dec12.javaneseYear)
        assertEquals(1448, dec12.hijriYear)
        assertEquals("2 Rejeb 1960 • Pon", dec12.combinedHeaderBadge)

        val dec1 = IndonesianCalendarHelper.computeDateInfo(2026, 12, 1)
        assertEquals("Pahing", dec1.pasaranName)
        assertEquals(20, dec1.lunarDay)
        assertEquals("Jumadilakir", dec1.javaneseMonthName)

        val dec11 = IndonesianCalendarHelper.computeDateInfo(2026, 12, 11)
        assertEquals("Pahing", dec11.pasaranName)
        assertEquals(1, dec11.lunarDay)
        assertEquals("Rejeb", dec11.javaneseMonthName)

        val dec25 = IndonesianCalendarHelper.computeDateInfo(2026, 12, 25)
        assertEquals("Legi", dec25.pasaranName)
        assertEquals(15, dec25.lunarDay)

        assertEquals(
            "Jumadilakir - Rejeb 1960",
            IndonesianCalendarHelper.formatJavaneseMonthSpan(2026, 12)
        )

        val decHolidays = IndonesianCalendarHelper.holidaysForMonth(null, 2026, 12)
        assertTrue(decHolidays.any { it.day == 22 && it.title.contains("Hari Ibu Nasional") && it.type == HolidayType.PERINGATAN })
        assertTrue(decHolidays.any { it.day == 24 && it.title.contains("Cuti Bersama") && it.type == HolidayType.CUTI_BERSAMA })
        assertTrue(decHolidays.any { it.day == 25 && it.title.contains("Hari Raya Natal") && it.type == HolidayType.LIBUR_NASIONAL })
    }

    @Test
    fun `pbSchoolCalendarNoteDto roundtrip and mirror filtering keep shared journal clean`() {
        val original = SchoolCalendarNote(
            id = 8800123L,
            schoolId = "SRT2-BLT",
            dateKey = "2026-12-16",
            dateMillis = IndonesianCalendarHelper.dateMillisFor(2026, 12, 16),
            category = SchoolCalendarHelper.CATEGORY_AGENDA_SEKOLAH,
            title = "Eksebisi Karya Siswa",
            description = "Pameran karya semester ganjil di aula utama",
            authorUsername = "wali_blitar",
            authorName = "Ust. Budi",
            isDeleted = false,
            createdAt = 1790000000000L,
            updatedAt = 1790000100000L
        )

        val pbDto = PbSchoolCalendarNoteDto.fromDomain(original)
        val restored = pbDto.toDomainModel("SRT2-BLT")
        assertEquals(original.id, restored.id)
        assertEquals("SRT2-BLT", restored.schoolId)
        assertEquals("2026-12-16", restored.dateKey)
        assertEquals(SchoolCalendarHelper.CATEGORY_AGENDA_SEKOLAH, restored.category)
        assertEquals("Eksebisi Karya Siswa", restored.title)

        val mirrorDto = PbSchoolCalendarNoteDto.toMirrorJournalDto(original)
        val restoredMirror = PbSchoolCalendarNoteDto.fromMirrorJournalDto(mirrorDto, "SRT2-BLT")
        assertNotNull(restoredMirror)
        assertEquals(original.id, restoredMirror!!.id)
        assertEquals("Eksebisi Karya Siswa", restoredMirror.title)

        // Ensure mirror DTO when converted to SharedJournalNote is excluded from SharedJournal UI
        val asJournalNote = mirrorDto.toDomainModel("SRT2-BLT")
        assertTrue(SharedJournalHelper.isSchoolCalendarMirror(asJournalNote))
        assertTrue(SharedJournalHelper.isShiftHandoverMirror(asJournalNote))
    }

    @Test
    fun `dashboard hero calendar button opens sheet with dynamic school name and saves school notes`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        val db = AppDatabase.getDatabase(app)
        runBlocking(kotlinx.coroutines.Dispatchers.IO) {
            db.clearAllTables()
        }
        val prefs = app.getSharedPreferences("waliasuh_auth_prefs", Context.MODE_PRIVATE)
        prefs.edit().clear().commit()

        val vm = HealthViewModel(app)
        val blitarProfile = SchoolProfile(
            schoolName = "Sekolah Rakyat Terintegrasi 2 Blitar",
            shortName = "SRT 2 Blitar",
            adminName = "Admin Blitar",
            city = "Kota Blitar",
            tenantCode = "SRT2-BLT"
        )
        vm.updateSchoolProfile(blitarProfile)
        ShadowLooper.idleMainLooper()

        var calendarOpenedFromHero = false
        val strings = AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)

        composeTestRule.setContent {
            val calendarNotes by vm.schoolCalendarNotes.collectAsStateWithLifecycle()
            var showCalendar by remember { mutableStateOf(false) }

            CompositionLocalProvider(LocalAppStrings provides strings) {
                val tourRegistry = remember { TourCoordinateRegistry() }
                DashboardTopHeroPager(
                    todayShortFormatted = "12 Des 2026",
                    waliName = "Wali Blitar",
                    currentWaliAccount = null,
                    schoolCityName = blitarProfile.city,
                    sortedFaskesEntries = listOf(Triple("UKS Sekolah", 1, emptyList())),
                    customFaskesInpatients = emptyMap(),
                    totalToday = 1,
                    totalSchoolStudents = 40,
                    upcomingCount = 2,
                    progressRatio = 0.25f,
                    isEn = false,
                    tourRegistry = tourRegistry,
                    onNavigateToProfile = {},
                    onAddPlan = {},
                    onSelectInpatientRecord = {},
                    onOpenInpatientPicker = { _, _ -> },
                    onOpenAbsenSholat = {},
                    onOpenCalendar = {
                        calendarOpenedFromHero = true
                        showCalendar = true
                    }
                )

                if (showCalendar) {
                    SchoolCalendarSheet(
                        schoolProfile = blitarProfile,
                        calendarNotes = calendarNotes,
                        currentUsername = "wali_blitar",
                        currentWaliName = "Wali Blitar",
                        isAdmin = true,
                        isAnakSuperAdmin = false,
                        initialYear = 2026,
                        initialMonth = 12,
                        initialSelectedDay = 12,
                        onSaveNote = { existing, dateKey, dateMillis, category, title, desc, onResult ->
                            vm.saveSchoolCalendarNote(existing, dateKey, dateMillis, category, title, desc, onResult)
                        },
                        onDeleteNote = { note, onResult ->
                            vm.deleteSchoolCalendarNote(note, onResult)
                        },
                        onDismiss = { showCalendar = false }
                    )
                }
            }
        }

        // Verify the Kalender button exists on TodayCareHeroCard and opens SchoolCalendarSheet
        composeTestRule.onNodeWithTag("btn_dashboard_care_calendar").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        assertTrue(calendarOpenedFromHero)

        // Verify dynamic school name, date header, and Jawa/Hijri badge
        composeTestRule.onNodeWithTag("school_calendar_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithTag("text_calendar_selected_date").assertIsDisplayed()
        composeTestRule.onNodeWithText("SABTU, 12 DESEMBER 2026").assertIsDisplayed()
        composeTestRule.onNodeWithText("2 Rejeb 1960 • Pon  •  2 Rajab 1448 H").assertIsDisplayed()
        composeTestRule.onNodeWithTag("text_calendar_school_name").assertIsDisplayed()
        composeTestRule.onNodeWithText("SEKOLAH RAKYAT TERINTEGRASI 2 BLITAR").assertIsDisplayed()

        // Tapping a date cell selects the date AND immediately slides up the agenda bottom sheet
        composeTestRule.onNodeWithTag("calendar_cell_2026-12-16").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("sheet_calendar_note_editor").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_calendar_change_date").assertIsDisplayed()
        composeTestRule.onNodeWithTag("text_sheet_selected_date", useUnmergedTree = true)
            .assertIsDisplayed()
            .assert(hasText("RABU, 16 DESEMBER 2026"))

        // Tapping the date banner opens the slide-up date chooser sheet (not DatePickerDialog)
        composeTestRule.onNodeWithTag("btn_calendar_change_date").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("sheet_calendar_date_picker").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_cancel_date_picker").performClick()
        composeTestRule.waitForIdle()

        // Pick colorful Agenda Asrama category, enter title & description, then save
        composeTestRule.onNodeWithTag("chip_calendar_category_agenda_asrama").performScrollTo().performClick()
        composeTestRule.onNodeWithTag("input_calendar_note_title").performScrollTo().performTextInput("Eksebisi")
        composeTestRule.onNodeWithTag("input_calendar_note_desc").performScrollTo().performTextInput("Pameran Karya Siswa")
        composeTestRule.onNodeWithTag("btn_save_calendar_note").assertIsDisplayed().performClick()

        composeTestRule.waitUntil(timeoutMillis = 3_000L) {
            ShadowLooper.idleMainLooper()
            runBlocking(kotlinx.coroutines.Dispatchers.IO) {
                db.schoolCalendarNoteDao().getNotesBySchoolList("SRT2-BLT").isNotEmpty()
            }
        }
        ShadowLooper.idleMainLooper()
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.advanceTimeBy(400L)
        composeTestRule.waitForIdle()

        // Verify note appears in Room strictly under SRT2-BLT and monthly agenda slide-up sheet works
        composeTestRule.onNodeWithTag("btn_calendar_monthly_agenda").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("sheet_calendar_monthly_agenda").assertIsDisplayed()
        composeTestRule.onNode(
            hasText("Eksebisi") and hasAnyAncestor(hasTestTag("sheet_calendar_monthly_agenda"))
        ).assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_close_monthly_agenda").performClick()
        composeTestRule.mainClock.advanceTimeBy(400L)
        composeTestRule.waitForIdle()

        // Verify year holidays slide-up sheet works
        composeTestRule.onNodeWithTag("btn_calendar_year_holidays").performScrollTo().assertIsDisplayed().performClick()
        composeTestRule.mainClock.advanceTimeBy(400L)
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("sheet_calendar_year_holidays").assertIsDisplayed()

        val savedNotes = runBlocking(kotlinx.coroutines.Dispatchers.IO) {
            db.schoolCalendarNoteDao().getNotesBySchoolList("SRT2-BLT")
        }
        assertEquals(1, savedNotes.size)
        assertEquals("2026-12-16", savedNotes.first().dateKey)
        assertEquals(SchoolCalendarHelper.CATEGORY_AGENDA_ASRAMA, savedNotes.first().category)
        assertEquals("Eksebisi", savedNotes.first().title)
        assertFalse(savedNotes.first().isDeleted)

        // Delete the note via ViewModel and confirm soft delete
        vm.deleteSchoolCalendarNote(savedNotes.first())
        runBlocking { delay(250L) }
        val activeAfterDelete = runBlocking(kotlinx.coroutines.Dispatchers.IO) {
            db.schoolCalendarNoteDao().getNotesBySchoolList("SRT2-BLT")
        }
        assertEquals(0, activeAfterDelete.size)
    }
}
