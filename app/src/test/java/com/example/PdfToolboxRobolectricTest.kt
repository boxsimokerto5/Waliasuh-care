package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.os.Environment
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.AppDatabase
import com.example.data.model.SchoolProfile
import com.example.ui.components.CategoryHubOverlay
import com.example.ui.components.DashboardCategoryHub
import com.example.ui.components.ParentAlatHubOverlay
import com.example.ui.dialogs.ImagesToPdfSheet
import com.example.ui.dialogs.PdfCompressSheet
import com.example.ui.dialogs.PdfSignSheet
import com.example.ui.dialogs.PdfSplitOrganizeSheet
import com.example.ui.dialogs.PdfToImagesSheet
import com.example.util.ImageToPdfPageMode
import com.example.util.ImageToPdfSourceItem
import com.example.util.PdfCompressionLevel
import com.example.util.PdfMergeSourceItem
import com.example.util.PdfOrganizerPageSpec
import com.example.util.PdfSignaturePlacement
import com.example.util.PdfToolboxHelper
import com.example.util.SignatureStroke
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.AppLanguageManager
import com.example.util.i18n.LocalAppStrings
import kotlinx.coroutines.flow.first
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
@Config(
    sdk = [36],
    qualifiers = "w411dp-h915dp",
    shadows = [ShadowPdfDocument::class, ShadowPdfRenderer::class, ShadowPdfRendererPage::class]
)
class PdfToolboxRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private fun createSamplePdf(file: File, pageCount: Int) {
        val doc = PdfDocument()
        try {
            for (idx in 1..pageCount) {
                val info = PdfDocument.PageInfo.Builder(595, 842, idx).create()
                val page = doc.startPage(info)
                page.canvas.drawColor(Color.WHITE)
                doc.finishPage(page)
            }
            FileOutputStream(file).use { out -> doc.writeTo(out) }
        } finally {
            doc.close()
        }
    }

    private fun createSampleJpg(file: File, width: Int = 120, height: Int = 160) {
        val bmp = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bmp.eraseColor(Color.BLUE)
        FileOutputStream(file).use { out -> bmp.compress(Bitmap.CompressFormat.JPEG, 92, out) }
        bmp.recycle()
    }

    @Test
    fun `page range parser and rotation helpers work cleanly`() {
        assertEquals(setOf(0, 2, 3, 4), PdfToolboxHelper.parsePageRangeSelection("1, 3-5", totalPages = 6))
        assertEquals(setOf(1, 2, 3), PdfToolboxHelper.parsePageRangeSelection("4-2", totalPages = 5))
        assertEquals(emptySet<Int>(), PdfToolboxHelper.parsePageRangeSelection("", totalPages = 5))

        assertEquals(90, PdfToolboxHelper.rotateClockwise(0))
        assertEquals(180, PdfToolboxHelper.rotateClockwise(90))
        assertEquals(270, PdfToolboxHelper.rotateClockwise(180))
        assertEquals(0, PdfToolboxHelper.rotateClockwise(270))
    }

    @Test
    fun `all five pdf utilities process locally to device folders without touching database`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val tempDir = File(context.filesDir, "pdf_toolbox_unit_${System.currentTimeMillis()}").apply { mkdirs() }
        try {
            val srcPdf = File(tempDir, "source_3p.pdf")
            createSamplePdf(srcPdf, pageCount = 3)
            val sourceItem = PdfMergeSourceItem(
                displayName = "Rujukan_BPJS.pdf",
                pageCount = 3,
                sizeBytes = srcPdf.length(),
                localFile = srcPdf
            )

            // 1. Compress
            val compressed = PdfToolboxHelper.compressPdfToDevice(
                context = context,
                source = sourceItem,
                level = PdfCompressionLevel.EXTREME,
                outputBaseName = "Rujukan_Kompres"
            ).getOrThrow()
            assertEquals(3, compressed.totalPages)
            assertTrue(compressed.cachePdfFile.exists())
            assertTrue(compressed.savedLocationLabel.startsWith("Download/WaliAsuhCare/"))

            // 2. Organize single PDF & Split individual pages
            val organized = PdfToolboxHelper.buildOrganizedPdfToDevice(
                context = context,
                source = sourceItem,
                pageSpecs = listOf(PdfOrganizerPageSpec(2, 90), PdfOrganizerPageSpec(0, 0)),
                outputBaseName = "Rujukan_Pilihan"
            ).getOrThrow()
            assertEquals(2, organized.totalPages)
            assertTrue(organized.cachePdfFile.exists())

            val splitBatch = PdfToolboxHelper.splitEachSelectedPageToDevice(
                context = context,
                source = sourceItem,
                pageSpecs = listOf(PdfOrganizerPageSpec(0), PdfOrganizerPageSpec(1)),
                outputBaseName = "Rujukan_Pisah"
            ).getOrThrow()
            assertEquals(2, splitBatch.totalPagesExported)
            assertEquals(2, splitBatch.cachePdfFiles.size)

            // 3. PDF to Images
            val exportedImgs = PdfToolboxHelper.exportPdfPagesToGallery(
                context = context,
                source = sourceItem,
                selectedZeroIndices = listOf(0, 2),
                outputBaseName = "Rujukan_Img",
                highQuality = false
            ).getOrThrow()
            assertEquals(2, exportedImgs.savedCount)
            assertTrue(exportedImgs.cacheImageFiles.all { it.exists() && it.length() > 0L })

            // 4. Images to PDF
            val jpg1 = File(tempDir, "foto_1.jpg").also { createSampleJpg(it) }
            val jpg2 = File(tempDir, "foto_2.jpg").also { createSampleJpg(it, 200, 140) }
            val imgPdf = PdfToolboxHelper.convertImagesToPdfToDevice(
                context = context,
                images = listOf(
                    ImageToPdfSourceItem(uri = Uri.fromFile(jpg1), displayName = "foto_1.jpg", sizeBytes = jpg1.length()),
                    ImageToPdfSourceItem(uri = Uri.fromFile(jpg2), displayName = "foto_2.jpg", sizeBytes = jpg2.length())
                ),
                outputBaseName = "Lampiran_Foto",
                pageMode = ImageToPdfPageMode.A4_PORTRAIT
            ).getOrThrow()
            assertEquals(2, imgPdf.totalPages)
            assertTrue(imgPdf.cachePdfFile.exists())

            // 5. Sign PDF
            val signed = PdfToolboxHelper.signPdfToDevice(
                context = context,
                source = sourceItem,
                strokes = listOf(
                    SignatureStroke(
                        normalizedPoints = listOf(0.1f to 0.7f, 0.4f to 0.3f, 0.8f to 0.6f),
                        colorInt = Color.BLUE
                    )
                ),
                placement = PdfSignaturePlacement(
                    targetZeroBasedPage = 2,
                    stampCaption = "Wali Asuh • 16 Des 2026"
                ),
                outputBaseName = "Rujukan_TTD"
            ).getOrThrow()
            assertEquals(3, signed.totalPages)
            assertTrue(signed.cachePdfFile.exists())

            val downloadDir = File(
                context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir,
                "WaliAsuhCare"
            )
            assertTrue(File(downloadDir, signed.fileName).exists())
            assertTrue(db.camScanDao().getAllRecords().first().isEmpty())
        } finally {
            db.close()
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `wali alat hub displays all six local pdf tool cards and triggers callbacks`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        AppLanguageManager.setLanguage(context, AppLanguage.INDONESIAN)
        val strings = AppLanguageManager.getStrings(context)
        val clicked = mutableSetOf<String>()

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
                    onOpenPdfMerger = { clicked.add("merger") },
                    onOpenPdfCompress = { clicked.add("compress") },
                    onOpenPdfSplit = { clicked.add("split") },
                    onOpenPdfToImages = { clicked.add("to_img") },
                    onOpenImagesToPdf = { clicked.add("from_img") },
                    onOpenPdfSign = { clicked.add("sign") },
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
                    onOpenShiftHistory = {}
                )
            }
        }

        listOf(
            "card_alat_pdf_merger",
            "card_alat_pdf_compress",
            "card_alat_pdf_split",
            "card_alat_pdf_to_img",
            "card_alat_img_to_pdf",
            "card_alat_pdf_sign"
        ).forEach { tag ->
            composeTestRule.onNodeWithTag(tag).performScrollTo().assertIsDisplayed().performClick()
        }
        assertEquals(setOf("merger", "compress", "split", "to_img", "from_img", "sign"), clicked)
    }

    @Test
    fun `parent alat hub displays new pdf utility cards`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        AppLanguageManager.setLanguage(context, AppLanguage.INDONESIAN)
        val strings = AppLanguageManager.getStrings(context)
        var openedSign = false

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides strings) {
                ParentAlatHubOverlay(
                    visible = true,
                    contextPillText = "SRT 1",
                    scanRecords = emptyList(),
                    onDismiss = {},
                    onOpenCamScanner = {},
                    onOpenPdfSign = { openedSign = true }
                )
            }
        }

        composeTestRule.onNodeWithTag("card_alat_pdf_compress").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("card_alat_pdf_sign").performScrollTo().performClick()
        assertTrue(openedSign)
    }

    @Test
    fun `pdf compress sheet executes compression and shows download card`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val tempDir = File(context.filesDir, "ui_comp_${System.currentTimeMillis()}").apply { mkdirs() }
        try {
            val file = File(tempDir, "doc.pdf")
            createSamplePdf(file, 2)
            val src = PdfMergeSourceItem(displayName = "Rapor.pdf", pageCount = 2, sizeBytes = file.length(), localFile = file)

            composeTestRule.setContent {
                PdfCompressSheet(initialSource = src, onDismiss = {})
            }

            composeTestRule.onNodeWithTag("sheet_pdf_compress").assertIsDisplayed()
            composeTestRule.onNodeWithTag("opt_compress_extreme").performScrollTo().performClick()
            composeTestRule.onNodeWithTag("btn_pdf_compress_execute").performScrollTo().assertIsEnabled().performClick()

            composeTestRule.waitUntil(timeoutMillis = 8_000) {
                composeTestRule.onAllNodes(hasTestTag("card_pdf_compress_success")).fetchSemanticsNodes().isNotEmpty()
            }
            composeTestRule.onNodeWithTag("card_pdf_compress_success").performScrollTo().assertIsDisplayed()
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `pdf split organize sheet saves selected pages as one pdf`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val tempDir = File(context.filesDir, "ui_split_${System.currentTimeMillis()}").apply { mkdirs() }
        try {
            val file = File(tempDir, "split.pdf")
            createSamplePdf(file, 2)
            val src = PdfMergeSourceItem(displayName = "Lampiran.pdf", pageCount = 2, sizeBytes = file.length(), localFile = file)

            composeTestRule.setContent {
                PdfSplitOrganizeSheet(initialSource = src, onDismiss = {})
            }

            composeTestRule.onNodeWithTag("sheet_pdf_split").assertIsDisplayed()
            composeTestRule.onNodeWithTag("btn_pdf_split_rotate_0").performScrollTo().performClick()
            composeTestRule.onNodeWithTag("btn_pdf_split_save_one").performScrollTo().assertIsEnabled().performClick()

            composeTestRule.waitUntil(timeoutMillis = 8_000) {
                composeTestRule.onAllNodes(hasTestTag("card_pdf_split_success")).fetchSemanticsNodes().isNotEmpty()
            }
            composeTestRule.onNodeWithTag("card_pdf_split_success").performScrollTo().assertIsDisplayed()
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `pdf to images sheet exports jpgs to gallery`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val tempDir = File(context.filesDir, "ui_img_${System.currentTimeMillis()}").apply { mkdirs() }
        try {
            val file = File(tempDir, "edaran.pdf")
            createSamplePdf(file, 1)
            val src = PdfMergeSourceItem(displayName = "Edaran.pdf", pageCount = 1, sizeBytes = file.length(), localFile = file)

            composeTestRule.setContent {
                PdfToImagesSheet(initialSource = src, onDismiss = {})
            }

            composeTestRule.onNodeWithTag("sheet_pdf_to_images").assertIsDisplayed()
            composeTestRule.onNodeWithTag("btn_pdf_to_img_execute").performScrollTo().assertIsEnabled().performClick()

            composeTestRule.waitUntil(timeoutMillis = 8_000) {
                composeTestRule.onAllNodes(hasTestTag("card_pdf_to_img_success")).fetchSemanticsNodes().isNotEmpty()
            }
            composeTestRule.onNodeWithTag("card_pdf_to_img_success").performScrollTo().assertIsDisplayed()
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `images to pdf sheet creates pdf from selected images`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val tempDir = File(context.filesDir, "ui_img2pdf_${System.currentTimeMillis()}").apply { mkdirs() }
        try {
            val jpg = File(tempDir, "bukti.jpg").also { createSampleJpg(it) }
            val img = ImageToPdfSourceItem(uri = Uri.fromFile(jpg), displayName = "bukti.jpg", sizeBytes = jpg.length())

            composeTestRule.setContent {
                ImagesToPdfSheet(initialImages = listOf(img), onDismiss = {})
            }

            composeTestRule.onNodeWithTag("sheet_images_to_pdf").assertIsDisplayed()
            composeTestRule.onNodeWithTag("btn_img_to_pdf_execute").performScrollTo().assertIsEnabled().performClick()

            composeTestRule.waitUntil(timeoutMillis = 8_000) {
                composeTestRule.onAllNodes(hasTestTag("card_img_to_pdf_success")).fetchSemanticsNodes().isNotEmpty()
            }
            composeTestRule.onNodeWithTag("card_img_to_pdf_success").performScrollTo().assertIsDisplayed()
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `pdf sign sheet renders signature and stamp onto pdf`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val tempDir = File(context.filesDir, "ui_sign_${System.currentTimeMillis()}").apply { mkdirs() }
        try {
            val file = File(tempDir, "surat.pdf")
            createSamplePdf(file, 1)
            val src = PdfMergeSourceItem(displayName = "Surat_Izin.pdf", pageCount = 1, sizeBytes = file.length(), localFile = file)
            val stroke = SignatureStroke(listOf(0.2f to 0.7f, 0.8f to 0.3f), Color.BLUE)

            composeTestRule.setContent {
                PdfSignSheet(
                    defaultSignerName = "Ust. Ahmad",
                    initialSource = src,
                    initialStrokes = listOf(stroke),
                    onDismiss = {}
                )
            }

            composeTestRule.onNodeWithTag("sheet_pdf_sign").assertIsDisplayed()
            composeTestRule.onNodeWithTag("btn_pdf_sign_execute").performScrollTo().assertIsEnabled().performClick()

            composeTestRule.waitUntil(timeoutMillis = 8_000) {
                composeTestRule.onAllNodes(hasTestTag("card_pdf_sign_success")).fetchSemanticsNodes().isNotEmpty()
            }
            composeTestRule.onNodeWithTag("card_pdf_sign_success").performScrollTo().assertIsDisplayed()
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
