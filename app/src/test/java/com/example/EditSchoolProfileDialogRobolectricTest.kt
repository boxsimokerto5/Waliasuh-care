package com.example

import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.unit.dp
import com.example.data.model.FaskesContactInfo
import com.example.data.model.SchoolProfile
import com.example.ui.dialogs.EditSchoolProfileDialog
import com.example.ui.theme.MyApplicationTheme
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

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class EditSchoolProfileDialogRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `EditSchoolProfileDialog renders compact colorful sections keeps tenant locked and saves faskes edits`() {
        val initial = SchoolProfile(
            schoolName = "SEKOLAH RAKYAT KABUPATEN KEDIRI",
            shortName = "SRT Kediri",
            adminName = "sholehudin",
            address = "ploso kidul, plosoklaten, kediri",
            city = "KEDIRI",
            tenantCode = "SRT-KED00",
            primaryFaskesName = "UKS Sekolah",
            secondaryFaskesName = "Puskesmas Plosoklaten",
            faskesContacts = mapOf(
                "UKS Sekolah" to FaskesContactInfo("UKS Sekolah", "Asrama Utama", "0811111111"),
                "Puskesmas Plosoklaten" to FaskesContactInfo("Puskesmas Plosoklaten", "Jl. Raya Plosoklaten", "0354-441012")
            )
        )
        var savedProfile: SchoolProfile? = null
        var dismissed = false

        composeTestRule.setContent {
            CompositionLocalProvider(
                LocalAppStrings provides AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
            ) {
                MyApplicationTheme {
                    EditSchoolProfileDialog(
                        currentProfile = initial,
                        onDismiss = { dismissed = true },
                        onSave = { savedProfile = it }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("btn_close_school_profile_dialog")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
        composeTestRule.onNodeWithTag("save_school_profile_button")
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)

        composeTestRule.onNodeWithTag("tenant_code_input")
            .assertIsDisplayed()
            .assertIsNotEnabled()
            .assertTextContains("SRT-KED00")

        composeTestRule.onNodeWithTag("short_name_input")
            .performTextReplacement("SRT 1 Kediri")
        composeTestRule.onNodeWithTag("primary_faskes_input")
            .performScrollTo()
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("secondary_faskes_input")
            .performScrollTo()
            .assertIsDisplayed()

        // Add Faskes 3 & fill its name
        composeTestRule.onNodeWithTag("btn_add_faskes_field")
            .performScrollTo()
            .assertHeightIsAtLeast(48.dp)
            .performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("additional_faskes_input_0")
            .performScrollTo()
            .performTextReplacement("RSUD SLG Kediri")
        composeTestRule.onNodeWithTag("additional_faskes_phone_input_0")
            .performScrollTo()
            .performTextReplacement("(0354) 555123")

        // Save button stays pinned & clickable even after scrolling
        composeTestRule.onNodeWithTag("save_school_profile_button").performClick()
        composeTestRule.waitForIdle()

        val result = savedProfile
        assertNotNull(result)
        assertEquals("SRT 1 Kediri", result?.shortName)
        assertEquals("SRT-KED00", result?.tenantCode)
        assertEquals(listOf("RSUD SLG Kediri"), result?.additionalFaskesList)
        assertEquals("(0354) 555123", result?.getFaskesContact("RSUD SLG Kediri")?.phone)

        composeTestRule.onNodeWithTag("btn_close_school_profile_dialog").performClick()
        composeTestRule.waitForIdle()
        assertTrue(dismissed)
    }
}
