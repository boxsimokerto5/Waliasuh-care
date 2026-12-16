package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import com.example.data.model.ChildStudent
import com.example.data.model.MedicalRecord
import com.example.ui.screens.MedicalRecordDetailSheet
import com.example.util.DateUtils
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.AppLanguageManager
import com.example.util.i18n.LocalAppStrings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class InpatientDischargeControlDatePickerRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `inpatient discharge dialog supports custom control date picker and preview card`() {
        val indonesianStrings = AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
        val student = ChildStudent(
            id = 401L,
            name = "NELSA APRILIA",
            nis = "20260401",
            gender = "P",
            age = 17,
            dormitory = "Asrama Putri",
            classGrade = "XI-3 (IPS)"
        )
        val inpatientRecord = MedicalRecord(
            id = 501L,
            studentId = 401L,
            studentName = "NELSA APRILIA",
            studentDormitory = "Asrama Putri",
            faskes = "RSUD SLG",
            complaint = "Nyeri lambung",
            planDate = System.currentTimeMillis(),
            status = "COMPLETED",
            diagnosis = "gastritis erosiva",
            prescription = "L-bio dll",
            isInpatient = true,
            needsControl = false,
            controlDate = null
        )

        var capturedNeedsControl: Boolean? = null
        var capturedControlDate: Long? = null

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides indonesianStrings) {
                MedicalRecordDetailSheet(
                    record = inpatientRecord,
                    student = student,
                    allStudentRecords = listOf(inpatientRecord),
                    thisMonthCount = 1,
                    onDismiss = {},
                    onShare = {},
                    onDelete = {},
                    onDischargeInpatient = { _, _, needsControl, controlDate, _, _, _ ->
                        capturedNeedsControl = needsControl
                        capturedControlDate = controlDate
                    }
                )
            }
        }
        composeTestRule.waitForIdle()

        // Open Selesai Rawat Inap dialog
        composeTestRule.onNodeWithTag("btn_discharge_inpatient").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        // Enable Perlu Kontrol Ulang?
        composeTestRule.onNodeWithTag("discharge_switch_needs_control").performClick()
        composeTestRule.waitForIdle()

        // Verify all preset chips, custom date picker chip, and preview card exist and are displayed
        composeTestRule.onNodeWithTag("discharge_chip_control_3d").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("discharge_chip_control_5d").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("discharge_chip_control_7d").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("discharge_btn_pick_control_date").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("discharge_card_control_date_picker").performScrollTo().assertIsDisplayed()

        // Open custom DatePickerDialog via Pilih Tanggal chip
        composeTestRule.onNodeWithTag("discharge_btn_pick_control_date").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("discharge_btn_confirm_control_date_picker").assertIsDisplayed()
        composeTestRule.onNodeWithTag("discharge_btn_confirm_control_date_picker").performClick()
        composeTestRule.waitForIdle()

        // Switch to +5 Hari preset and confirm discharge
        composeTestRule.onNodeWithTag("discharge_chip_control_5d").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("confirm_discharge_inpatient_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(true, capturedNeedsControl)
        assertNotNull(capturedControlDate)

        val expectedIn5Days = Calendar.getInstance().apply {
            add(Calendar.DAY_OF_YEAR, 5)
        }.timeInMillis
        assertTrue(
            "Expected control date to match +5 days (${DateUtils.formatFullDate(expectedIn5Days)})",
            DateUtils.formatFullDate(capturedControlDate!!) == DateUtils.formatFullDate(expectedIn5Days)
        )
    }
}
