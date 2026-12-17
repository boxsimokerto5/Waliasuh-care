package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.net.Uri
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.model.SchoolProfile
import com.example.ui.components.CategoryHubOverlay
import com.example.ui.components.DashboardCategoryHub
import com.example.ui.components.ParentAlatHubOverlay
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.AppLanguageManager
import com.example.util.i18n.LocalAppStrings
import com.example.ui.dialogs.AgeBmiCalculatorSheet
import com.example.ui.dialogs.OcrTextExtractorSheet
import com.example.ui.dialogs.PhotoCollageSheet
import com.example.ui.dialogs.PhotoCompressSheet
import com.example.ui.dialogs.QrUtilitySheet
import com.example.ui.dialogs.TimestampPhotoSheet
import com.example.util.BmiCategory
import com.example.util.ImageCompressionPreset
import com.example.util.LocalFieldUtilitiesHelper
import com.example.util.LocalImageSourceItem
import com.example.util.PhotoCollageLayout
import com.example.util.TimestampPosition
import com.example.util.TimestampStyle
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LocalFieldUtilitiesRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun scrollToTag(tag: String) {
        composeTestRule.onNode(hasScrollToNodeAction()).performScrollToNode(hasTestTag(tag))
        composeTestRule.onNodeWithTag(tag).performScrollTo()
    }

    private fun createSampleJpg(file: File, width: Int = 640, height: Int = 480, color: Int = Color.CYAN) {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)
        canvas.drawColor(color)
        val paint = Paint().apply {
            this.color = Color.DKGRAY
            textSize = 36f
        }
        canvas.drawText("WALI ASUH TEST", 40f, height / 2f, paint)
        FileOutputStream(file).use { out ->
            bmp.compress(Bitmap.CompressFormat.JPEG, 96, out)
        }
        bmp.recycle()
    }

    @Test
    fun `timestamp collage compress and qr helpers process locally without database`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val tempDir = File(context.filesDir, "field_utils_test_${System.currentTimeMillis()}").apply { mkdirs() }
        try {
            val img1 = File(tempDir, "foto1.jpg").also { createSampleJpg(it, 1200, 900, Color.LTGRAY) }
            val img2 = File(tempDir, "foto2.jpg").also { createSampleJpg(it, 1200, 900, Color.YELLOW) }
            val uri1 = Uri.fromFile(img1)
            val uri2 = Uri.fromFile(img2)

            val stampOut = LocalFieldUtilitiesHelper.saveTimestampedPhotoToGallery(
                context = context,
                sourceUri = uri1,
                dateTimeText = "16 Des 2026 • 19:45",
                activityCaption = "Kunjungan Berobat",
                locationLabel = "SDN Simokerto",
                position = TimestampPosition.BOTTOM_LEFT,
                style = TimestampStyle.DARK_BADGE,
                outputBaseName = "Bukti_Berobat"
            ).getOrThrow()
            assertTrue(stampOut.cacheImageFiles.first().exists())
            assertTrue(stampOut.savedLocationLabel.startsWith("Pictures/WaliAsuhCare/"))

            val collageOut = LocalFieldUtilitiesHelper.savePhotoCollageToGallery(
                context = context,
                uris = listOf(uri1, uri2),
                layout = PhotoCollageLayout.SIDE_BY_SIDE_2,
                captions = listOf("Sebelum", "Sesudah"),
                addSpacing = true,
                outputBaseName = "Kolase_Test"
            ).getOrThrow()
            assertTrue(collageOut.cacheImageFiles.first().exists())
            assertTrue(collageOut.totalOutputBytes > 0L)

            val compressOut = LocalFieldUtilitiesHelper.compressImagesBatchToGallery(
                context = context,
                items = listOf(
                    LocalImageSourceItem(uri1, "foto1.jpg", img1.length()),
                    LocalImageSourceItem(uri2, "foto2.jpg", img2.length())
                ),
                preset = ImageCompressionPreset.WHATSAPP_SAVER,
                outputBaseName = "Hemat_Test"
            ).getOrThrow()
            assertEquals(2, compressOut.cacheImageFiles.size)
            assertTrue(compressOut.totalOutputBytes > 0L)

            val qrBmp = LocalFieldUtilitiesHelper.generateQrBitmap("https://waliasuh.id", "Info Asrama")
            assertNotNull(qrBmp)
            qrBmp?.recycle()

            val qrOut = LocalFieldUtilitiesHelper.saveQrBitmapToGallery(
                context = context,
                content = "https://waliasuh.id",
                caption = "Kontak Darurat",
                outputBaseName = "QR_Darurat"
            ).getOrThrow()
            assertTrue(qrOut.cacheImageFiles.first().exists())
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `age and bmi calculators compute accurate values and reject invalid input`() {
        val age = LocalFieldUtilitiesHelper.calculateExactAge(
            birthYear = 2012,
            birthMonth1To12 = 12,
            birthDay = 20,
            refYear = 2026,
            refMonth1To12 = 12,
            refDay = 16
        ).getOrThrow()
        assertEquals(13, age.years)
        assertEquals(11, age.months)
        assertEquals(26, age.days)
        assertEquals(4L, age.daysUntilNextBirthday)

        val invalidFuture = LocalFieldUtilitiesHelper.calculateExactAge(2030, 1, 1, 2026, 12, 16)
        assertTrue(invalidFuture.isFailure)

        val normalBmi = LocalFieldUtilitiesHelper.calculateBmi(50f, 160f).getOrThrow()
        assertEquals(BmiCategory.NORMAL, normalBmi.category)

        val underBmi = LocalFieldUtilitiesHelper.calculateBmi(35f, 155f).getOrThrow()
        assertEquals(BmiCategory.UNDERWEIGHT, underBmi.category)

        val overBmi = LocalFieldUtilitiesHelper.calculateBmi(72f, 165f).getOrThrow()
        assertEquals(BmiCategory.OVERWEIGHT, overBmi.category)
    }

    @Test
    fun `wali and parent alat hubs render all six field utility cards and trigger callbacks`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        AppLanguageManager.setLanguage(context, AppLanguage.INDONESIAN)
        val strings = AppLanguageManager.getStrings(context)
        var openedTool = ""
        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides strings) {
                CategoryHubOverlay(
                    category = DashboardCategoryHub.ALAT,
                    schoolProfile = SchoolProfile(shortName = "SRT 1", schoolName = "Sekolah Rakyat"),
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
                    onOpenTimestampPhoto = { openedTool = "timestamp" },
                    onOpenPhotoCollage = { openedTool = "collage" },
                    onOpenPhotoCompress = { openedTool = "compress" },
                    onOpenOcrText = { openedTool = "ocr" },
                    onOpenQrUtility = { openedTool = "qr" },
                    onOpenAgeBmiCalc = { openedTool = "age_bmi" }
                )
            }
        }

        val tagsAndExpected = listOf(
            "card_alat_timestamp_photo" to "timestamp",
            "card_alat_photo_collage" to "collage",
            "card_alat_photo_compress" to "compress",
            "card_alat_ocr_text" to "ocr",
            "card_alat_qr_utility" to "qr",
            "card_alat_age_bmi" to "age_bmi"
        )
        tagsAndExpected.forEach { (tag, expected) ->
            scrollToTag(tag)
            composeTestRule.onNodeWithTag(tag).assertIsDisplayed().performClick()
            assertEquals(expected, openedTool)
        }
    }

    @Test
    fun `parent alat hub displays new field utility cards`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        AppLanguageManager.setLanguage(context, AppLanguage.INDONESIAN)
        val strings = AppLanguageManager.getStrings(context)
        var clickedQr = false
        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides strings) {
                ParentAlatHubOverlay(
                    visible = true,
                    contextPillText = "Sekolah Rakyat",
                    scanRecords = emptyList(),
                    onDismiss = {},
                    onOpenCamScanner = {},
                    onOpenQrUtility = { clickedQr = true }
                )
            }
        }
        scrollToTag("card_alat_timestamp_photo")
        composeTestRule.onNodeWithTag("card_alat_timestamp_photo").assertIsDisplayed()
        scrollToTag("card_alat_qr_utility")
        composeTestRule.onNodeWithTag("card_alat_qr_utility").assertIsDisplayed().performClick()
        assertTrue(clickedQr)
    }

    @Test
    fun `timestamp photo sheet saves stamped image and shows success card`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val tempDir = File(context.filesDir, "ui_ts_${System.currentTimeMillis()}").apply { mkdirs() }
        try {
            val jpg = File(tempDir, "lapangan.jpg").also { createSampleJpg(it) }
            composeTestRule.setContent {
                TimestampPhotoSheet(
                    defaultLocationLabel = "Asrama Putra",
                    initialPhotoUri = Uri.fromFile(jpg),
                    onDismiss = {}
                )
            }
            composeTestRule.onNodeWithTag("sheet_timestamp_photo").assertIsDisplayed()
            scrollToTag("btn_timestamp_save")
            composeTestRule.onNodeWithTag("btn_timestamp_save").assertIsEnabled().performClick()
            composeTestRule.waitUntil(timeoutMillis = 8_000) {
                composeTestRule.onAllNodes(hasTestTag("card_timestamp_success")).fetchSemanticsNodes().isNotEmpty()
            }
            scrollToTag("card_timestamp_success")
            composeTestRule.onNodeWithTag("card_timestamp_success").assertIsDisplayed()
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `photo collage sheet combines two photos and shows success card`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val tempDir = File(context.filesDir, "ui_col_${System.currentTimeMillis()}").apply { mkdirs() }
        try {
            val f1 = File(tempDir, "a.jpg").also { createSampleJpg(it) }
            val f2 = File(tempDir, "b.jpg").also { createSampleJpg(it) }
            composeTestRule.setContent {
                PhotoCollageSheet(
                    initialPhotos = listOf(
                        LocalImageSourceItem(Uri.fromFile(f1), "a.jpg", f1.length()),
                        LocalImageSourceItem(Uri.fromFile(f2), "b.jpg", f2.length())
                    ),
                    onDismiss = {}
                )
            }
            composeTestRule.onNodeWithTag("sheet_photo_collage").assertIsDisplayed()
            scrollToTag("btn_collage_save")
            composeTestRule.onNodeWithTag("btn_collage_save").assertIsEnabled().performClick()
            composeTestRule.waitUntil(timeoutMillis = 8_000) {
                composeTestRule.onAllNodes(hasTestTag("card_collage_success")).fetchSemanticsNodes().isNotEmpty()
            }
            scrollToTag("card_collage_success")
            composeTestRule.onNodeWithTag("card_collage_success").assertIsDisplayed()
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `photo compress sheet compresses photo and shows success card`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val tempDir = File(context.filesDir, "ui_cmp_${System.currentTimeMillis()}").apply { mkdirs() }
        try {
            val f1 = File(tempDir, "big.jpg").also { createSampleJpg(it, 1000, 800) }
            composeTestRule.setContent {
                PhotoCompressSheet(
                    initialPhotos = listOf(LocalImageSourceItem(Uri.fromFile(f1), "big.jpg", f1.length())),
                    onDismiss = {}
                )
            }
            composeTestRule.onNodeWithTag("sheet_photo_compress").assertIsDisplayed()
            scrollToTag("btn_photo_compress_execute")
            composeTestRule.onNodeWithTag("btn_photo_compress_execute").assertIsEnabled().performClick()
            composeTestRule.waitUntil(timeoutMillis = 8_000) {
                composeTestRule.onAllNodes(hasTestTag("card_photo_compress_success")).fetchSemanticsNodes().isNotEmpty()
            }
            scrollToTag("card_photo_compress_success")
            composeTestRule.onNodeWithTag("card_photo_compress_success").assertIsDisplayed()
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `ocr qr and age bmi calculator sheets function cleanly`(): Unit = runBlocking {
        composeTestRule.setContent {
            OcrTextExtractorSheet(
                initialText = "Surat Keterangan Sehat",
                onDismiss = {}
            )
        }
        scrollToTag("input_ocr_result")
        composeTestRule.onNodeWithTag("input_ocr_result").assertIsDisplayed()
        scrollToTag("btn_ocr_copy")
        composeTestRule.onNodeWithTag("btn_ocr_copy").assertIsEnabled()
    }

    @Test
    fun `qr generator tab creates and saves qr image`(): Unit = runBlocking {
        composeTestRule.setContent {
            QrUtilitySheet(initialTab = 1, onDismiss = {})
        }
        scrollToTag("input_qr_content")
        composeTestRule.onNodeWithTag("input_qr_content").performTextInput("Wali Asuh Shift Pagi")
        scrollToTag("btn_qr_save_gallery")
        composeTestRule.onNodeWithTag("btn_qr_save_gallery").assertIsEnabled().performClick()
        composeTestRule.waitUntil(timeoutMillis = 8_000) {
            composeTestRule.onAllNodes(hasTestTag("card_qr_generate_success")).fetchSemanticsNodes().isNotEmpty()
        }
        scrollToTag("card_qr_generate_success")
        composeTestRule.onNodeWithTag("card_qr_generate_success").assertIsDisplayed()
    }

    @Test
    fun `age and bmi calculator sheet computes exact age and bmi in ui`() {
        composeTestRule.setContent {
            AgeBmiCalculatorSheet(isEn = false, onDismiss = {})
        }
        scrollToTag("input_age_day")
        composeTestRule.onNodeWithTag("input_age_day").performTextInput("15")
        composeTestRule.onNodeWithTag("input_age_month").performTextInput("6")
        composeTestRule.onNodeWithTag("input_age_year").performTextInput("2015")
        scrollToTag("btn_calc_age_execute")
        composeTestRule.onNodeWithTag("btn_calc_age_execute").performClick()
        scrollToTag("card_age_result")
        composeTestRule.onNodeWithTag("card_age_result").assertIsDisplayed()

        scrollToTag("tab_calc_bmi")
        composeTestRule.onNodeWithTag("tab_calc_bmi").performClick()
        scrollToTag("input_bmi_weight")
        composeTestRule.onNodeWithTag("input_bmi_weight").performTextInput("48")
        composeTestRule.onNodeWithTag("input_bmi_height")
        composeTestRule.onNodeWithTag("input_bmi_height").performTextInput("155")
        scrollToTag("btn_calc_bmi_execute")
        composeTestRule.onNodeWithTag("btn_calc_bmi_execute").performClick()
        scrollToTag("card_bmi_result")
        composeTestRule.onNodeWithTag("card_bmi_result").assertIsDisplayed()
        composeTestRule.onNodeWithText("IMT: 20.0", substring = true).assertIsDisplayed()
    }
}
