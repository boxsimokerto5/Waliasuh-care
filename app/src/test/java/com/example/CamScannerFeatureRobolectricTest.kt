package com.example

import android.content.Context
import android.graphics.Bitmap
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.AppDatabase
import com.example.data.model.CamScanHelper
import com.example.data.model.CamScanRecord
import com.example.data.model.DashboardIconKey
import com.example.data.model.SchoolProfile
import com.example.ui.components.CategoryHubOverlay
import com.example.ui.components.DashboardCategoryHub
import com.example.ui.components.ParentAlatHubOverlay
import com.example.ui.dialogs.CamScannerSheet
import com.example.util.CamScannerFileHelper
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.AppLanguageManager
import com.example.util.i18n.LocalAppStrings
import kotlinx.coroutines.flow.first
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
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36], qualifiers = "w411dp-h915dp", shadows = [ShadowPdfDocument::class])
class CamScannerFeatureRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun `cam scan helper serializes parses and formats file sizes accurately`() {
        val paths = listOf("/tmp/page_1.jpg", "/tmp/page_2.jpg")
        val json = CamScanHelper.serializePagePaths(paths)
        assertEquals(paths, CamScanHelper.parsePagePaths(json))
        assertEquals(emptyList<String>(), CamScanHelper.parsePagePaths(""))

        assertEquals("0 KB", CamScanHelper.formatFileSize(0L))
        assertEquals("1 KB", CamScanHelper.formatFileSize(512L))
        assertEquals("500 KB", CamScanHelper.formatFileSize(500 * 1024L))
        assertEquals("1.5 MB", CamScanHelper.formatFileSize((1.5 * 1024 * 1024).toLong()))

        assertEquals("Surat_Izin_2026", CamScanHelper.sanitizeFileName("  Surat Izin/2026! "))
        assertEquals("Dokumen_Scan", CamScanHelper.sanitizeFileName("   "))
    }

    @Test
    fun `cam scan dao inserts queries updates and deletes records in room database`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, AppDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val dao = db.camScanDao()
            val insertedId = dao.insert(
                CamScanRecord(
                    title = "KTP Wali Siswa",
                    ownerRole = CamScanRecord.ROLE_PARENT,
                    ownerLabel = "Ahmad Fauzi",
                    pagePathsJson = CamScanHelper.serializePagePaths(listOf("/data/p1.jpg", "/data/p2.jpg")),
                    pdfPath = "/data/ktp.pdf",
                    pageCount = 2,
                    totalSizeBytes = 245_000L
                )
            )
            assertTrue(insertedId > 0L)

            val fetched = dao.getById(insertedId)
            assertNotNull(fetched)
            assertEquals("KTP Wali Siswa", fetched?.title)
            assertEquals(2, fetched?.getPagePathsList()?.size)

            val updated = fetched!!.copy(title = "KK & KTP Terbaru")
            dao.update(updated)
            val allAfterUpdate = dao.getAllRecords().first()
            assertEquals(1, allAfterUpdate.size)
            assertEquals("KK & KTP Terbaru", allAfterUpdate.first().title)

            dao.deleteById(insertedId)
            val allAfterDelete = dao.getAllRecords().first()
            assertTrue(allAfterDelete.isEmpty())
        } finally {
            db.close()
        }
    }

    @Test
    fun `dashboard icon layout includes alat key cleanly`() {
        assertTrue(DashboardIconKey.ALAT in DashboardIconKey.DEFAULT_ORDER)
        val normalized = DashboardIconKey.normalizeOrder(listOf("BEROBAT", "ALAT"))
        assertEquals(DashboardIconKey.BEROBAT, normalized[0])
        assertEquals(DashboardIconKey.ALAT, normalized[1])
        assertEquals(DashboardIconKey.DEFAULT_ORDER.size, normalized.size)
    }

    @Test
    fun `cam scanner file helper builds hd and compact pdfs and prepares shareable jpgs`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val tempDir = File(context.filesDir, "cam_scanner_test_${System.currentTimeMillis()}").apply {
            mkdirs()
        }
        try {
            val pageFile = File(tempDir, "sample_page.jpg")
            val bmp = Bitmap.createBitmap(120, 160, Bitmap.Config.ARGB_8888)
            FileOutputStream(pageFile).use { out ->
                bmp.compress(Bitmap.CompressFormat.JPEG, 95, out)
            }
            bmp.recycle()

            val record = CamScanRecord(
                id = 99L,
                title = "Surat Keterangan",
                ownerRole = CamScanRecord.ROLE_WALI,
                ownerLabel = "Ust. Hasan",
                pagePathsJson = CamScanHelper.serializePagePaths(listOf(pageFile.absolutePath)),
                pageCount = 1,
                totalSizeBytes = pageFile.length()
            )
            val pages = record.getPagePathsList()

            val hdPdf = CamScannerFileHelper.ensureOrBuildPdfFile(
                context = context,
                title = record.title,
                pagePaths = pages,
                existingPdfPath = record.pdfPath,
                compactMode = false,
                forShareCache = true
            )
            assertNotNull(hdPdf)
            assertTrue(hdPdf!!.exists())

            val compactPdf = CamScannerFileHelper.ensureOrBuildPdfFile(
                context = context,
                title = record.title,
                pagePaths = pages,
                existingPdfPath = record.pdfPath,
                compactMode = true,
                forShareCache = true
            )
            assertNotNull(compactPdf)
            assertTrue(compactPdf!!.exists())

            val shareJpgs = CamScannerFileHelper.prepareShareableJpgFiles(
                context = context,
                title = record.title,
                pagePaths = pages,
                singlePageIndex = null
            )
            assertEquals(1, shareJpgs.size)
            assertTrue(shareJpgs.first().exists())
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `wali alat category hub displays cam scanner cards and triggers callbacks`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        AppLanguageManager.setLanguage(context, AppLanguage.INDONESIAN)
        val strings = AppLanguageManager.getStrings(context)
        var openedAutoCamera: Boolean? = null
        val sampleRecord = CamScanRecord(
            id = 1L,
            title = "Surat Izin",
            pageCount = 2,
            totalSizeBytes = 1024L
        )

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
                    camScanRecords = listOf(sampleRecord),
                    onOpenCamScanner = { autoLaunch -> openedAutoCamera = autoLaunch },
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

        composeTestRule.onNodeWithTag("category_hub_overlay_alat").assertIsDisplayed()
        composeTestRule.onNodeWithTag("card_alat_cam_scanner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("card_alat_cam_scanner_quick").assertIsDisplayed()

        composeTestRule.onNodeWithTag("card_alat_cam_scanner").performClick()
        assertEquals(false, openedAutoCamera)

        composeTestRule.onNodeWithTag("card_alat_cam_scanner_quick").performClick()
        assertEquals(true, openedAutoCamera)
    }

    @Test
    fun `parent alat hub overlay displays cam scanner and close action`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        AppLanguageManager.setLanguage(context, AppLanguage.INDONESIAN)
        val strings = AppLanguageManager.getStrings(context)
        var dismissed = false
        var openedAutoCamera: Boolean? = null

        composeTestRule.setContent {
            CompositionLocalProvider(LocalAppStrings provides strings) {
                ParentAlatHubOverlay(
                    visible = true,
                    contextPillText = "SRT 1 Kediri",
                    scanRecords = emptyList(),
                    onDismiss = { dismissed = true },
                    onOpenCamScanner = { autoLaunch -> openedAutoCamera = autoLaunch }
                )
            }
        }

        composeTestRule.onNodeWithTag("parent_alat_hub_overlay").assertIsDisplayed()
        composeTestRule.onNodeWithTag("card_alat_cam_scanner").assertIsDisplayed()
        composeTestRule.onNodeWithTag("btn_quick_action_parent_alat_hub").performClick()
        assertEquals(true, openedAutoCamera)

        composeTestRule.onNodeWithTag("btn_close_parent_alat_hub").performClick()
        assertTrue(dismissed)
    }

    @Test
    fun `cam scanner sheet shows history search and opens detail actions`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val tempDir = File(context.filesDir, "cam_scanner_ui_test_${System.currentTimeMillis()}").apply {
            mkdirs()
        }
        val pageFile = File(tempDir, "doc_page_1.jpg")
        val bmp = Bitmap.createBitmap(80, 100, Bitmap.Config.ARGB_8888)
        FileOutputStream(pageFile).use { out ->
            bmp.compress(Bitmap.CompressFormat.JPEG, 90, out)
        }
        bmp.recycle()

        try {
            val rec1 = CamScanRecord(
                id = 10L,
                title = "Raport Semester",
                ownerRole = CamScanRecord.ROLE_PARENT,
                ownerLabel = "Ahmad",
                pagePathsJson = CamScanHelper.serializePagePaths(listOf(pageFile.absolutePath)),
                pageCount = 1,
                totalSizeBytes = pageFile.length()
            )
            val rec2 = CamScanRecord(
                id = 11L,
                title = "Resep Dokter",
                ownerRole = CamScanRecord.ROLE_WALI,
                ownerLabel = "Wali Asuh",
                pagePathsJson = CamScanHelper.serializePagePaths(listOf(pageFile.absolutePath)),
                pageCount = 1,
                totalSizeBytes = pageFile.length()
            )
            var deletedRecordId: Long? = null
            var renamedTo: String? = null

            composeTestRule.setContent {
                CamScannerSheet(
                    records = listOf(rec1, rec2),
                    ownerRole = CamScanRecord.ROLE_WALI,
                    ownerLabel = "Wali Asuh",
                    isEn = false,
                    autoLaunchCamera = false,
                    onSaveNewScan = { _, _, _, _, _, cb -> cb(true, "OK", null) },
                    onAppendPages = { _, _, cb -> cb(true, "OK", null) },
                    onRenameScan = { _, newTitle, cb ->
                        renamedTo = newTitle
                        cb(true, "OK", null)
                    },
                    onRemovePage = { _, _, cb -> cb(true, "OK", null) },
                    onDeleteScan = { r, cb ->
                        deletedRecordId = r.id
                        cb(true, "OK")
                    },
                    onDismiss = {}
                )
            }

            composeTestRule.onNodeWithTag("sheet_cam_scanner").assertIsDisplayed()
            composeTestRule.onNodeWithTag("btn_cam_scanner_camera").assertIsDisplayed()
            composeTestRule.onNodeWithTag("btn_cam_scanner_gallery").assertIsDisplayed()
            composeTestRule.onNodeWithTag("card_cam_scan_10").assertIsDisplayed()
            composeTestRule.onNodeWithTag("card_cam_scan_11").assertIsDisplayed()

            // Filter history list by title
            composeTestRule.onNodeWithTag("input_cam_scanner_search").performTextInput("Raport")
            composeTestRule.onNodeWithTag("card_cam_scan_10").assertIsDisplayed()
            assertFalse(
                composeTestRule.onAllNodes(hasTestTag("card_cam_scan_11")).fetchSemanticsNodes().isNotEmpty()
            )

            // Open detail view
            composeTestRule.onNodeWithTag("card_cam_scan_10").performClick()
            composeTestRule.onNodeWithTag("cam_scan_detail_view").assertIsDisplayed()
            composeTestRule.onNodeWithTag("btn_share_cam_jpg_hd").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("btn_share_cam_pdf_hd").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("btn_share_cam_pdf_compact").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("btn_save_cam_jpg_gallery").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("btn_save_cam_pdf_downloads").performScrollTo().assertIsDisplayed()
            composeTestRule.onNodeWithTag("btn_open_cam_pdf_preview").performScrollTo().assertIsDisplayed()

            // Test rename prompt
            composeTestRule.onNodeWithTag("btn_cam_scan_rename").performScrollTo().performClick()
            composeTestRule.onNodeWithTag("dialog_cam_scan_title").assertIsDisplayed()
            composeTestRule.onNodeWithTag("input_cam_scan_title").performTextInput(" Baru")
            composeTestRule.onNodeWithTag("btn_confirm_cam_scan_title").performClick()
            assertEquals("Raport Semester Baru", renamedTo)

            // Test delete confirmation
            composeTestRule.onNodeWithTag("btn_cam_scan_delete").performScrollTo().performClick()
            composeTestRule.onNodeWithText("Hapus").performClick()
            assertEquals(10L, deletedRecordId)
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
