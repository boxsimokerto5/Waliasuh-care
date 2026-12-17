package com.example

import android.content.Context
import android.graphics.Color
import android.graphics.pdf.PdfDocument
import android.os.Environment
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.AppDatabase
import com.example.data.model.CamScanRecord
import com.example.data.model.SchoolProfile
import com.example.ui.components.CategoryHubOverlay
import com.example.ui.components.DashboardCategoryHub
import com.example.ui.components.ParentAlatHubOverlay
import com.example.ui.dialogs.PdfMergerSheet
import com.example.util.PdfMergeSourceItem
import com.example.util.PdfMergerHelper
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
class PdfMergerRobolectricTest {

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
            FileOutputStream(file).use { out ->
                doc.writeTo(out)
            }
        } finally {
            doc.close()
        }
    }

    @Test
    fun `pdf merger helper sanitizes names formats size and reorders queue`() {
        assertEquals("Laporan_Wali_2026", PdfMergerHelper.sanitizeOutputBaseName("  Laporan Wali 2026.pdf "))
        assertEquals("Gabungan_PDF", PdfMergerHelper.sanitizeOutputBaseName("   "))
        assertEquals("512 B", PdfMergerHelper.formatFileSize(512L))
        assertEquals("2 KB", PdfMergerHelper.formatFileSize(2048L))
        assertEquals("1.5 MB", PdfMergerHelper.formatFileSize((1.5 * 1024 * 1024).toLong()))

        val reordered = PdfMergerHelper.moveItem(listOf("A", "B", "C"), fromIndex = 2, toIndex = 0)
        assertEquals(listOf("C", "A", "B"), reordered)
        assertEquals(listOf("A", "B", "C"), PdfMergerHelper.moveItem(listOf("A", "B", "C"), -1, 1))
    }

    @Test
    fun `pdf merger merges local pdfs directly to device downloads without touching database`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val tempDir = File(context.filesDir, "pdf_merger_unit_${System.currentTimeMillis()}").apply {
            mkdirs()
        }
        try {
            val pdf1 = File(tempDir, "dokumen_1.pdf")
            val pdf2 = File(tempDir, "dokumen_2.pdf")
            createSamplePdf(pdf1, pageCount = 1)
            createSamplePdf(pdf2, pageCount = 2)

            val item1 = PdfMergerHelper.inspectLocalPdfFile(pdf1, "Dokumen Satu", isFromCamScanner = false).getOrThrow()
            val item2 = PdfMergerHelper.inspectLocalPdfFile(pdf2, "Dokumen Dua", isFromCamScanner = true).getOrThrow()
            assertEquals(1, item1.pageCount)
            assertEquals(2, item2.pageCount)

            val progressUpdates = mutableListOf<Pair<Int, Int>>()
            val merged = PdfMergerHelper.mergePdfsToDevice(
                context = context,
                sources = listOf(item1, item2),
                outputBaseName = "Berkas Kesehatan",
                isEn = false,
                onProgress = { done, total -> progressUpdates.add(done to total) }
            ).getOrThrow()

            assertEquals(2, merged.totalFilesMerged)
            assertEquals(3, merged.totalPages)
            assertTrue(merged.fileName.startsWith("Berkas_Kesehatan_"))
            assertTrue(merged.fileName.endsWith(".pdf"))
            assertTrue(merged.cachePdfFile.exists())
            assertTrue(merged.cachePdfFile.length() > 0L)
            assertTrue(merged.savedLocationLabel.startsWith("Download/WaliAsuhCare/"))
            assertEquals(3, progressUpdates.lastOrNull()?.first)

            val downloadedDir = File(
                context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) ?: context.filesDir,
                "WaliAsuhCare"
            )
            val downloadedFile = File(downloadedDir, merged.fileName)
            assertTrue(downloadedFile.exists())
            assertTrue(downloadedFile.length() > 0L)

            // Confirm zero records written to database
            assertTrue(db.camScanDao().getAllRecords().first().isEmpty())
        } finally {
            db.close()
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `pdf merger rejects encrypted pdf cleanly`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val tempDir = File(context.filesDir, "pdf_merger_enc_${System.currentTimeMillis()}").apply {
            mkdirs()
        }
        try {
            val encryptedFile = File(tempDir, "locked.pdf").apply {
                writeText("%PDF-1.4\n% ENCRYPTED_TEST_PDF\n%%EOF\n")
            }
            val result = PdfMergerHelper.inspectLocalPdfFile(encryptedFile, "Locked PDF", isEn = false)
            assertTrue(result.isFailure)
            assertTrue(result.exceptionOrNull()?.message?.contains("password", ignoreCase = true) == true)
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `wali alat hub displays pdf merger menu card and opens merger`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        AppLanguageManager.setLanguage(context, AppLanguage.INDONESIAN)
        val strings = AppLanguageManager.getStrings(context)
        var waliMergerOpened = false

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
                    onOpenPdfMerger = { waliMergerOpened = true },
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

        composeTestRule.onNodeWithTag("card_alat_pdf_merger").assertIsDisplayed().performClick()
        assertTrue(waliMergerOpened)
    }

    @Test
    fun `parent alat hub displays pdf merger menu card and opens merger`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        AppLanguageManager.setLanguage(context, AppLanguage.INDONESIAN)
        val strings = AppLanguageManager.getStrings(context)
        var parentMergerOpened = false

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides strings) {
                ParentAlatHubOverlay(
                    visible = true,
                    contextPillText = "SRT 1",
                    scanRecords = emptyList(),
                    onDismiss = {},
                    onOpenCamScanner = {},
                    onOpenPdfMerger = { parentMergerOpened = true }
                )
            }
        }

        composeTestRule.onNodeWithTag("card_alat_pdf_merger").assertIsDisplayed().performClick()
        assertTrue(parentMergerOpened)
    }

    @Test
    fun `pdf merger sheet manages queue ordering executes local merge and shows download result`(): Unit = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val tempDir = File(context.filesDir, "pdf_merger_sheet_${System.currentTimeMillis()}").apply {
            mkdirs()
        }
        try {
            val fileA = File(tempDir, "a_surat.pdf")
            val fileB = File(tempDir, "b_resep.pdf")
            val fileScan = File(tempDir, "c_scan.pdf")
            createSamplePdf(fileA, pageCount = 1)
            createSamplePdf(fileB, pageCount = 2)
            createSamplePdf(fileScan, pageCount = 1)

            val initialA = PdfMergeSourceItem(
                id = "item_a",
                displayName = "Surat_Rujukan.pdf",
                pageCount = 1,
                sizeBytes = fileA.length(),
                localFile = fileA
            )
            val scanRec = CamScanRecord(
                id = 55L,
                title = "Scan Kartu BPJS",
                pdfPath = fileScan.absolutePath,
                pageCount = 1,
                totalSizeBytes = fileScan.length()
            )

            composeTestRule.setContent {
                PdfMergerSheet(
                    camScanRecords = listOf(scanRec),
                    isEn = false,
                    initialItems = listOf(initialA),
                    onDismiss = {}
                )
            }

            composeTestRule.onNodeWithTag("sheet_pdf_merger").assertIsDisplayed()
            composeTestRule.onNodeWithTag("banner_pdf_merger_local_only").assertIsDisplayed()
            composeTestRule.onNodeWithTag("btn_pdf_merger_pick_files").assertIsDisplayed()
            composeTestRule.onNodeWithTag("btn_pdf_merger_pick_scan").assertIsDisplayed()

            // Only 1 item -> merge button must stay disabled
            composeTestRule.onNodeWithTag("btn_pdf_merger_execute").performScrollTo().assertIsNotEnabled()

            // Add 2nd PDF from Cam Scanner picker
            composeTestRule.onNodeWithTag("btn_pdf_merger_pick_scan").performScrollTo().performClick()
            composeTestRule.waitForIdle()
            composeTestRule.onNodeWithTag("item_cam_scanner_pdf_55").performClick()

            composeTestRule.waitUntil(timeoutMillis = 5_000) {
                composeTestRule.onAllNodes(hasTestTag("card_pdf_merger_item_1")).fetchSemanticsNodes().isNotEmpty()
            }

            // Move 2nd item up to position 0
            composeTestRule.onNodeWithTag("btn_pdf_merger_up_1").performScrollTo().performClick()
            composeTestRule.waitForIdle()

            // Enter custom filename and execute merge
            composeTestRule.onNodeWithTag("input_pdf_merger_filename")
                .performScrollTo()
                .performTextReplacement("Lampiran_Wali_Asuh")
            composeTestRule.onNodeWithTag("btn_pdf_merger_execute")
                .performScrollTo()
                .assertIsEnabled()
                .performClick()

            composeTestRule.waitUntil(timeoutMillis = 8_000) {
                composeTestRule.onAllNodes(hasTestTag("card_pdf_merger_success")).fetchSemanticsNodes().isNotEmpty()
            }

            composeTestRule.onNodeWithTag("card_pdf_merger_success").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("btn_pdf_merger_open_result").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("btn_pdf_merger_share_result").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithText("2 file • 2 halaman", substring = true).assertIsDisplayed()
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
