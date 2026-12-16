package com.example

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.ChildStudent
import com.example.data.model.MedicalRecord
import com.example.ui.components.ControlDocumentReadOnlyPreviewCard
import com.example.ui.components.ControlDocumentScanSection
import com.example.ui.dialogs.ControlScheduleDetailBottomSheet
import com.example.ui.screens.CompactControlCardItem
import com.example.ui.screens.MedicalRecordDetailSheet
import com.example.util.ControlDocSlot
import com.example.util.ControlDocumentHelper
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.AppLanguageManager
import com.example.util.i18n.LocalAppStrings
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class ControlDocumentRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun createTempSampleJpeg(context: Context, name: String): File {
        val dir = File(context.cacheDir, "test_docs").apply { mkdirs() }
        val file = File(dir, "$name.jpg")
        val bmp = Bitmap.createBitmap(120, 160, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(android.graphics.Color.WHITE)
        FileOutputStream(file).use { out ->
            bmp.compress(Bitmap.CompressFormat.JPEG, 90, out)
        }
        bmp.recycle()
        return file
    }

    @Test
    fun `pack and extract slots roundtrip and download saves file`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val imgFile = createTempSampleJpeg(context, "surat_kontrol_1")

        val inputSlots = listOf(
            ControlDocSlot(localPath = imgFile.absolutePath, remoteUrl = "https://example.com/doc1.jpg")
        )
        val (packedPaths, packedUrls) = ControlDocumentHelper.packSlots(inputSlots)
        val extracted = ControlDocumentHelper.extractSlots(packedPaths, packedUrls)

        assertEquals(1, extracted.size)
        assertEquals(imgFile.absolutePath, extracted[0].localPath)
        assertEquals("https://example.com/doc1.jpg", extracted[0].remoteUrl)

        val downloadResult = ControlDocumentHelper.downloadDocToDevice(
            context = context,
            slot = extracted[0],
            studentName = "YASMIN OKTAVIA",
            pageIndex = 0
        )
        assertTrue(downloadResult.isSuccess)
        val savedPath = downloadResult.getOrNull().orEmpty()
        assertTrue(savedPath.isNotBlank())
        assertTrue(File(savedPath).exists())
        assertTrue(File(savedPath).length() > 0L)
    }

    @Test
    fun `discharge dialog shows optional google scan section and allows skipping`() {
        val indonesianStrings = AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
        val student = ChildStudent(
            id = 601L,
            name = "YASMIN OKTAVIA",
            nis = "20260601",
            gender = "P",
            age = 17,
            dormitory = "Asrama Putri",
            classGrade = "XI-2 (IPS)"
        )
        val inpatientRecord = MedicalRecord(
            id = 701L,
            studentId = 601L,
            studentName = "YASMIN OKTAVIA",
            studentDormitory = "Asrama Putri",
            faskes = "PKM WATES",
            complaint = "Demam",
            planDate = System.currentTimeMillis(),
            status = "COMPLETED",
            diagnosis = "Sakit",
            prescription = "",
            isInpatient = true,
            needsControl = false,
            controlDate = null
        )

        var capturedPaths: String? = null
        var capturedUrls: String? = null
        var capturedNeedsControl: Boolean? = null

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
                    onDischargeInpatient = { _, _, needsControl, _, _, docPaths, docUrls ->
                        capturedNeedsControl = needsControl
                        capturedPaths = docPaths
                        capturedUrls = docUrls
                    }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("btn_discharge_inpatient").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("discharge_switch_needs_control").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("section_control_doc_scan").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_scan_control_document").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_pick_control_document").performScrollTo().assertIsDisplayed()

        // Confirm discharge without scanning any doc (strictly optional)
        composeTestRule.onNodeWithTag("confirm_discharge_inpatient_button").performClick()
        composeTestRule.waitForIdle()

        assertEquals(true, capturedNeedsControl)
        assertEquals("", capturedPaths)
        assertEquals("", capturedUrls)
    }

    @Test
    fun `preview thumbnail opens fullscreen viewer with download button`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val indonesianStrings = AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
        val imgFile = createTempSampleJpeg(context, "preview_doc")
        val slots = listOf(ControlDocSlot(localPath = imgFile.absolutePath, remoteUrl = ""))

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides indonesianStrings) {
                ControlDocumentReadOnlyPreviewCard(
                    slots = slots,
                    studentName = "YASMIN OKTAVIA",
                    recordIdHint = 701L,
                    isEn = false
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("card_control_doc_readonly").assertIsDisplayed()
        composeTestRule.onNodeWithTag("control_doc_preview_card_0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_download_control_doc_0").assertIsDisplayed()

        // Clicking thumbnail opens fullscreen viewer
        composeTestRule.onNodeWithTag("btn_open_fullscreen_control_doc_0").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("dialog_fullscreen_control_doc").assertIsDisplayed()
        composeTestRule.onNodeWithTag("fullscreen_control_doc_image_0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_fullscreen_download_control_doc").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_fullscreen_download_control_doc_pill").assertIsDisplayed()

        // Close fullscreen viewer
        composeTestRule.onNodeWithTag("btn_fullscreen_close_control_doc").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dialog_fullscreen_control_doc").assertDoesNotExist()
    }

    @Test
    fun `scan section displays preview cards and download action when slots present`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val indonesianStrings = AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
        val imgFile = createTempSampleJpeg(context, "scan_slot")
        val slots = listOf(ControlDocSlot(localPath = imgFile.absolutePath, remoteUrl = ""))

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides indonesianStrings) {
                ControlDocumentScanSection(
                    slots = slots,
                    studentName = "YASMIN OKTAVIA",
                    recordIdHint = 702L,
                    isEn = false,
                    onSlotsChanged = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("list_control_doc_previews").assertIsDisplayed()
        composeTestRule.onNodeWithTag("control_doc_preview_card_0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_download_control_doc_0").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_remove_control_doc_0").assertIsDisplayed()
    }

    @Test
    fun `control schedule detail sheet displays attached doc preview fullscreen and scanner manager`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val indonesianStrings = AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
        val imgFile = createTempSampleJpeg(context, "control_sheet_doc")
        val (packedPaths, packedUrls) = ControlDocumentHelper.packSlots(
            listOf(ControlDocSlot(localPath = imgFile.absolutePath, remoteUrl = ""))
        )
        val controlRecord = MedicalRecord(
            id = 808L,
            studentId = 601L,
            studentName = "YASMIN OKTAVIA",
            studentDormitory = "Asrama Putri",
            faskes = "PKM WATES",
            complaint = "mual muntah",
            planDate = System.currentTimeMillis(),
            status = "COMPLETED",
            diagnosis = "Sakit",
            needsControl = true,
            controlDate = System.currentTimeMillis() + 86_400_000L,
            controlDocLocalPaths = packedPaths,
            controlDocUrls = packedUrls
        )

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides indonesianStrings) {
                ControlScheduleDetailBottomSheet(
                    record = controlRecord,
                    onDismiss = {},
                    onCompleteControl = {},
                    onUpdateControlDocs = { _, _ -> }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("section_control_sheet_docs_808").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("card_control_doc_readonly").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("control_doc_preview_card_0").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_download_control_doc_0").performScrollTo().assertIsDisplayed()

        // Tap thumbnail -> opens fullscreen viewer with download button
        composeTestRule.onNodeWithTag("btn_open_fullscreen_control_doc_0").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("dialog_fullscreen_control_doc").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_fullscreen_download_control_doc_pill").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_fullscreen_close_control_doc").performClick()
        composeTestRule.waitForIdle()

        // Tap manage button -> shows Google scan section
        composeTestRule.onNodeWithTag("btn_manage_control_sheet_docs_808").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("section_control_doc_scan").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `compact control card item shows attachment count badge when docs exist`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val indonesianStrings = AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
        val imgFile = createTempSampleJpeg(context, "compact_badge_doc")
        val (packedPaths, packedUrls) = ControlDocumentHelper.packSlots(
            listOf(ControlDocSlot(localPath = imgFile.absolutePath, remoteUrl = ""))
        )
        val controlRecord = MedicalRecord(
            id = 909L,
            studentId = 601L,
            studentName = "YASMIN OKTAVIA",
            studentDormitory = "Asrama Putri",
            faskes = "PKM WATES",
            complaint = "Demam",
            planDate = System.currentTimeMillis(),
            status = "COMPLETED",
            needsControl = true,
            controlDate = System.currentTimeMillis() + 86_400_000L,
            controlDocLocalPaths = packedPaths,
            controlDocUrls = packedUrls
        )

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides indonesianStrings) {
                CompactControlCardItem(record = controlRecord, onClick = {})
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("card_control_909").assertIsDisplayed()
        val badgeNode = composeTestRule.onNodeWithTag("badge_control_doc_count_909", useUnmergedTree = true)
            .fetchSemanticsNode()
        org.junit.Assert.assertTrue(
            "Expected badge width/height > 0, was boundsInRoot=${badgeNode.boundsInRoot}, boundsInWindow=${badgeNode.boundsInWindow}",
            badgeNode.boundsInRoot.width > 0f && badgeNode.boundsInRoot.height > 0f
        )
        composeTestRule.onNodeWithTag("badge_control_doc_count_909", useUnmergedTree = true).assertIsDisplayed()
    }
}
