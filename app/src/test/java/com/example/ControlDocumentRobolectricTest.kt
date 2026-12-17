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
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithText
import com.example.ui.dialogs.ControlScheduleDetailBottomSheet
import com.example.ui.dialogs.CreatePlanDialog
import com.example.ui.dialogs.TreatmentPlanDetailBottomSheet
import com.example.ui.screens.CompactControlCardItem
import com.example.ui.screens.CompactPlanCardItem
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

    @Test
    fun `CreatePlanDialog shows referral scan section enforces max 3 and saves packed docs`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val indonesianStrings = AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
        val student = ChildStudent(
            id = 602L,
            name = "ASIFA NADIN PUTRI",
            nis = "20260602",
            gender = "P",
            age = 16,
            dormitory = "Asrama Putri",
            classGrade = "X-2"
        )
        val doc1 = createTempSampleJpeg(context, "rujukan_1")
        val doc2 = createTempSampleJpeg(context, "rujukan_2")
        val doc3 = createTempSampleJpeg(context, "rujukan_3")
        val (packed3Paths, packed3Urls) = ControlDocumentHelper.packSlots(
            listOf(
                ControlDocSlot(localPath = doc1.absolutePath),
                ControlDocSlot(localPath = doc2.absolutePath),
                ControlDocSlot(localPath = doc3.absolutePath)
            )
        )
        val existingPlan = MedicalRecord(
            id = 910L,
            studentId = 602L,
            studentName = "ASIFA NADIN PUTRI",
            studentDormitory = "Asrama Putri",
            faskes = "Puskesmas KEDIRI",
            complaint = "Demam tinggi",
            planDate = System.currentTimeMillis(),
            status = "PLANNED",
            controlDocLocalPaths = packed3Paths,
            controlDocUrls = packed3Urls
        )

        var savedPaths: String? = null
        var savedUrls: String? = null

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides indonesianStrings) {
                CreatePlanDialog(
                    students = listOf(student),
                    existingRecord = existingPlan,
                    onDismiss = {},
                    onConfirmWithDocs = { _, _, _, _, _, _, _, docPaths, docUrls ->
                        savedPaths = docPaths
                        savedUrls = docUrls
                    }
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("section_control_doc_scan").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("Surat Rujukan / Lampiran Berkas (Opsional)", substring = false).assertIsDisplayed()
        composeTestRule.onNodeWithText("3/3").assertIsDisplayed()
        // At 3/3 max capacity, scan & gallery buttons hide until a slot is removed
        composeTestRule.onNodeWithTag("btn_scan_control_document").assertDoesNotExist()
        composeTestRule.onNodeWithTag("control_doc_preview_card_0").performScrollTo().assertIsDisplayed()

        // Remove 1 document -> 2/3 allows adding again and shows scan + gallery buttons
        composeTestRule.onNodeWithTag("btn_remove_control_doc_0").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("2/3").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_scan_control_document").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_pick_control_document").performScrollTo().assertIsDisplayed()

        // Save plan and verify remaining 2 documents are packed cleanly
        composeTestRule.onNodeWithTag("confirm_create_plan_button").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        val remaining = ControlDocumentHelper.extractSlots(savedPaths, savedUrls)
        assertEquals(2, remaining.size)
        assertEquals(doc2.absolutePath, remaining[0].localPath)
        assertEquals(doc3.absolutePath, remaining[1].localPath)
    }

    @Test
    fun `TreatmentPlanDetailBottomSheet and CompactPlanCardItem display referral docs`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val indonesianStrings = AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
        val doc1 = createTempSampleJpeg(context, "plan_detail_ref_1")
        val (packedPaths, packedUrls) = ControlDocumentHelper.packSlots(
            listOf(ControlDocSlot(localPath = doc1.absolutePath))
        )
        val planRecord = MedicalRecord(
            id = 911L,
            studentId = 602L,
            studentName = "ASIFA NADIN PUTRI",
            studentDormitory = "Asrama Putri",
            faskes = "Puskesmas KEDIRI",
            complaint = "Rujukan poli mata",
            planDate = System.currentTimeMillis(),
            status = "PLANNED",
            controlDocLocalPaths = packedPaths,
            controlDocUrls = packedUrls
        )

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides indonesianStrings) {
                androidx.compose.foundation.layout.Column {
                    CompactPlanCardItem(record = planRecord, number = 1, onClick = {})
                    TreatmentPlanDetailBottomSheet(
                        record = planRecord,
                        onDismiss = {},
                        onTreatHere = {},
                        onDepart = {},
                        onDiagnose = {},
                        onEdit = {},
                        onDelete = {},
                        onUpdateControlDocs = { _, _ -> }
                    )
                }
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("badge_plan_doc_count_911", useUnmergedTree = true).assertIsDisplayed()
        composeTestRule.onNodeWithTag("section_plan_detail_docs_911").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("card_control_doc_readonly").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_manage_plan_detail_docs_911").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("section_control_doc_scan").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `MedicalRecordDetailSheet displays referral docs even when needsControl is false`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val indonesianStrings = AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
        val student = ChildStudent(
            id = 603L,
            name = "ZAHRA AMELIA",
            nis = "20260603",
            gender = "P",
            age = 16,
            dormitory = "Asrama Putri",
            classGrade = "XI-1"
        )
        val doc1 = createTempSampleJpeg(context, "completed_referral_1")
        val (packedPaths, packedUrls) = ControlDocumentHelper.packSlots(
            listOf(ControlDocSlot(localPath = doc1.absolutePath))
        )
        val completedRecord = MedicalRecord(
            id = 912L,
            studentId = 603L,
            studentName = "ZAHRA AMELIA",
            studentDormitory = "Asrama Putri",
            faskes = "RSUD Kediri",
            complaint = "Demam berhari-hari",
            planDate = System.currentTimeMillis(),
            status = "COMPLETED",
            diagnosis = "ISPA ringan",
            needsControl = false,
            controlDocLocalPaths = packedPaths,
            controlDocUrls = packedUrls
        )

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides indonesianStrings) {
                MedicalRecordDetailSheet(
                    record = completedRecord,
                    student = student,
                    allStudentRecords = listOf(completedRecord),
                    thisMonthCount = 1,
                    onDismiss = {},
                    onShare = {},
                    onDelete = {}
                )
            }
        }
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("card_control_doc_readonly").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("control_doc_preview_card_0").performScrollTo().assertIsDisplayed()
    }
}
