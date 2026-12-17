package com.example

import android.content.Context
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextReplacement
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.ChildStudent
import com.example.data.model.SchoolProfile
import com.example.data.model.TabunganHelper
import com.example.data.model.TabunganTransaction
import com.example.ui.components.CategoryHubOverlay
import com.example.ui.components.DashboardCategoryHub
import com.example.ui.dialogs.AddTabunganGuestStudentSheet
import com.example.ui.dialogs.InputTabunganDialog
import com.example.ui.dialogs.RemoveTabunganGuestStudentDialog
import com.example.util.TabunganGuestSaverStore
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.AppLanguageManager
import com.example.util.i18n.LocalAppStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp")
class TabunganGuestSaverRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun sampleStudent(
        id: Long,
        name: String,
        nis: String,
        waliUser: String,
        waliName: String,
        classGrade: String = "VII A",
        dorm: String = "Asrama 1"
    ) = ChildStudent(
        id = id,
        name = name,
        nis = nis,
        gender = "L",
        age = 13,
        dormitory = dorm,
        classGrade = classGrade,
        assignedWaliUsername = waliUser,
        assignedWaliName = waliName,
        schoolId = "SRT1-KDR"
    )

    @Test
    fun `guest saver store persists per caregiver scope and helper resolves zero vs active balance`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val scopeA = TabunganGuestSaverStore.buildScopeKey("SRT1-KDR", "wali_a", "Ustadz A")
        val scopeB = TabunganGuestSaverStore.buildScopeKey("SRT1-KDR", "wali_b", "Ustadz B")
        TabunganGuestSaverStore.clear(context, scopeA)
        TabunganGuestSaverStore.clear(context, scopeB)

        val claimed = sampleStudent(1L, "Ahmad Binaan", "1001", "wali_a", "Ustadz A")
        val guestZero = sampleStudent(2L, "Budi Titipan", "1002", "wali_b", "Ustadz B")
        val guestWithBal = sampleStudent(3L, "Candra Saldo", "1003", "wali_b", "Ustadz B")
        val all = listOf(claimed, guestZero, guestWithBal)

        // Adding claimed & guest
        TabunganGuestSaverStore.add(context, scopeA, claimed)
        TabunganGuestSaverStore.add(context, scopeA, guestZero)
        assertTrue(TabunganGuestSaverStore.load(context, scopeB).isEmpty())

        val txActive = TabunganTransaction(
            id = 90L,
            studentId = 3L,
            studentName = "Candra Saldo",
            studentNis = "1003",
            ownerWaliUsername = "wali_a",
            ownerWaliName = "Ustadz A",
            transactionType = TabunganHelper.TYPE_IN,
            amount = 25000L,
            schoolId = "SRT1-KDR"
        )

        val resolved = TabunganHelper.resolveGuestSavers(
            guestRefs = TabunganGuestSaverStore.load(context, scopeA),
            allStudents = all,
            claimedStudents = listOf(claimed),
            transactions = listOf(txActive)
        )
        // Claimed never appears in guest list; guestZero + positive-balance guestWithBal appear
        assertFalse(resolved.any { it.id == claimed.id })
        assertTrue(resolved.any { it.id == guestZero.id })
        assertTrue(resolved.any { it.id == guestWithBal.id })

        // Removing zero-balance guest drops it cleanly while positive-balance remains protected
        val afterRemove = TabunganGuestSaverStore.remove(context, scopeA, guestZero)
        val resolvedAfterRemove = TabunganHelper.resolveGuestSavers(
            guestRefs = afterRemove,
            allStudents = all,
            claimedStudents = listOf(claimed),
            transactions = listOf(txActive)
        )
        assertFalse(resolvedAfterRemove.any { it.id == guestZero.id })
        assertTrue(resolvedAfterRemove.any { it.id == guestWithBal.id })
    }

    @Test
    fun `tabungan hub shows floating plus button and trash icon only on guest student card`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        AppLanguageManager.setLanguage(context, AppLanguage.INDONESIAN)
        val strings = AppLanguageManager.getStrings(context)

        val claimed = sampleStudent(11L, "Zainal Binaan", "2001", "wali_a", "Ustadz A")
        val guest = sampleStudent(12L, "Fajar Titipan", "2002", "wali_b", "Ustadz B")
        var addGuestClicked = false
        var removeRequestedFor: ChildStudent? = null

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides strings) {
                CategoryHubOverlay(
                    category = DashboardCategoryHub.TABUNGAN,
                    schoolProfile = SchoolProfile(schoolName = "SRT 1", tenantCode = "SRT1-KDR"),
                    activePlans = emptyList(),
                    inpatientCount = 0,
                    fastingSessions = emptyList(),
                    fastingRecords = emptyList(),
                    activeHaidRecords = emptyList(),
                    suciRecords = emptyList(),
                    shiftMessages = emptyList(),
                    students = listOf(claimed, guest),
                    claimedFosterStudents = listOf(claimed),
                    tabunganGuestStudents = listOf(guest),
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
                    onOpenAddTabunganGuestStudent = { addGuestClicked = true },
                    onRequestRemoveTabunganGuestStudent = { removeRequestedFor = it }
                )
            }
        }

        // Floating + button is displayed and clickable
        composeTestRule.onNodeWithTag("fab_tabungan_add_guest_student").assertIsDisplayed().performClick()
        assertTrue(addGuestClicked)

        // Claimed student does NOT have trash icon; scroll LazyColumn to guest student and verify trash icon + click
        composeTestRule.onNodeWithTag("list_category_hub_content")
            .performScrollToNode(hasTestTag("card_tabungan_student_${claimed.id}"))
        composeTestRule.onAllNodesWithTag("btn_remove_guest_tabungan_student_${claimed.id}").assertCountEquals(0)
        composeTestRule.onNodeWithTag("list_category_hub_content")
            .performScrollToNode(hasTestTag("btn_remove_guest_tabungan_student_${guest.id}"))
        composeTestRule.onNodeWithTag("btn_remove_guest_tabungan_student_${guest.id}").assertIsDisplayed().performClick()
        assertEquals(guest.id, removeRequestedFor?.id)
    }

    @Test
    fun `add guest student sheet filters eligible students and triggers selection`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        AppLanguageManager.setLanguage(context, AppLanguage.INDONESIAN)
        val strings = AppLanguageManager.getStrings(context)

        val claimed = sampleStudent(21L, "Anak Sendiri", "3001", "wali_a", "Ustadz A")
        val existingGuest = sampleStudent(22L, "Titipan Lama", "3002", "wali_b", "Ustadz B")
        val candidate = sampleStudent(23L, "Rizky Lintas", "3003", "wali_c", "Ustadz C")
        var picked: ChildStudent? = null

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides strings) {
                AddTabunganGuestStudentSheet(
                    allStudents = listOf(claimed, existingGuest, candidate),
                    claimedStudents = listOf(claimed),
                    guestStudents = listOf(existingGuest),
                    onAddGuestStudent = { picked = it },
                    onDismiss = {}
                )
            }
        }

        // Claimed and existing guest are filtered out; candidate appears
        composeTestRule.onAllNodesWithTag("card_add_guest_tabungan_student_${claimed.id}").assertCountEquals(0)
        composeTestRule.onAllNodesWithTag("card_add_guest_tabungan_student_${existingGuest.id}").assertCountEquals(0)
        composeTestRule.onNodeWithTag("input_search_guest_tabungan_student").performTextReplacement("Rizky")
        composeTestRule.onNodeWithTag("btn_add_guest_tabungan_student_${candidate.id}").assertIsDisplayed().performClick()
        assertEquals(candidate.id, picked?.id)
    }

    @Test
    fun `remove guest student dialog enforces zero balance or allows removal when balance is zero`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        AppLanguageManager.setLanguage(context, AppLanguage.INDONESIAN)
        val strings = AppLanguageManager.getStrings(context)

        val guest = sampleStudent(31L, "Daffa Titipan", "4001", "wali_b", "Ustadz B")
        val txPositive = TabunganTransaction(
            id = 501L,
            studentId = 31L,
            studentName = "Daffa Titipan",
            studentNis = "4001",
            ownerWaliUsername = "wali_a",
            ownerWaliName = "Ustadz A",
            transactionType = TabunganHelper.TYPE_IN,
            amount = 15000L,
            schoolId = "SRT1-KDR"
        )
        var withdrawTriggered = false
        var removeConfirmed = false

        // Case 1: balance > 0 -> prompts to withdraw to zero first
        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides strings) {
                RemoveTabunganGuestStudentDialog(
                    student = guest,
                    transactions = listOf(txPositive),
                    onConfirmRemove = { removeConfirmed = true },
                    onOpenWithdrawToZero = { withdrawTriggered = true },
                    onDismiss = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("btn_guest_withdraw_before_remove").assertIsDisplayed().performClick()
        assertTrue(withdrawTriggered)
        assertFalse(removeConfirmed)
    }

    @Test
    fun `remove guest student dialog confirms removal when balance is zero`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        AppLanguageManager.setLanguage(context, AppLanguage.INDONESIAN)
        val strings = AppLanguageManager.getStrings(context)

        val guest = sampleStudent(32L, "Hendra Selesai", "4002", "wali_b", "Ustadz B")
        var removeConfirmed = false

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides strings) {
                RemoveTabunganGuestStudentDialog(
                    student = guest,
                    transactions = emptyList(),
                    onConfirmRemove = { removeConfirmed = true },
                    onOpenWithdrawToZero = {},
                    onDismiss = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("btn_confirm_remove_guest_student").assertIsDisplayed().performClick()
        assertTrue(removeConfirmed)
    }

    @Test
    fun `input tabungan dialog includes guest students even when claimed list is empty`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        AppLanguageManager.setLanguage(context, AppLanguage.INDONESIAN)
        val strings = AppLanguageManager.getStrings(context)

        val guest = sampleStudent(41L, "Salsa Titipan", "5001", "wali_b", "Ustadz B")

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides strings) {
                InputTabunganDialog(
                    claimedStudents = emptyList(),
                    allStudents = listOf(guest),
                    guestStudents = listOf(guest),
                    transactions = emptyList(),
                    onOpenPilihAnakAsuh = {},
                    onDismiss = {}
                )
            }
        }

        // Single guest student is auto-selected and form is available (not blocked by empty claimed state)
        composeTestRule.onAllNodesWithTag("empty_input_tabungan_no_claimed").assertCountEquals(0)
        composeTestRule.onNodeWithText("Salsa Titipan").assertIsDisplayed()
    }
}
