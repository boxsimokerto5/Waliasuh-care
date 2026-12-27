package com.example

import android.Manifest
import android.app.Application
import android.app.Notification
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.pdf.PdfDocument
import android.net.Uri
import androidx.test.core.app.ApplicationProvider
import com.example.util.CamScannerFileHelper
import com.example.util.DownloadNotificationHelper
import com.example.util.LocalFieldUtilitiesHelper
import com.example.util.PdfMergeSourceItem
import com.example.util.PdfMergerHelper
import com.example.util.TimestampPosition
import com.example.util.TimestampStyle
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.Shadows
import org.robolectric.annotation.Config
import java.io.File
import java.io.FileOutputStream

@RunWith(RobolectricTestRunner::class)
@Config(
    sdk = [36],
    shadows = [ShadowPdfDocument::class, ShadowPdfRenderer::class, ShadowPdfRendererPage::class]
)
class DownloadNotificationRobolectricTest {

    private fun createSamplePdf(file: File, pageCount: Int = 2) {
        val doc = PdfDocument()
        try {
            val paint = Paint().apply {
                color = Color.BLACK
                textSize = 24f
            }
            for (i in 1..pageCount) {
                val info = PdfDocument.PageInfo.Builder(300, 400, i).create()
                val page = doc.startPage(info)
                page.canvas.drawColor(Color.WHITE)
                page.canvas.drawText("Halaman $i", 30f, 80f, paint)
                doc.finishPage(page)
            }
            FileOutputStream(file).use { doc.writeTo(it) }
        } finally {
            doc.close()
        }
    }

    private fun createSampleJpg(file: File) {
        val bmp = Bitmap.createBitmap(480, 360, Bitmap.Config.ARGB_8888)
        Canvas(bmp).drawColor(Color.CYAN)
        FileOutputStream(file).use { out ->
            bmp.compress(Bitmap.CompressFormat.JPEG, 92, out)
        }
        bmp.recycle()
    }

    @Test
    fun `progress updates and completion post ongoing then finished notification with tap intent`() {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val shadowManager = Shadows.shadowOf(manager)
        manager.cancelAll()

        val tempDir = File(app.cacheDir, "pdfs").apply { mkdirs() }
        val sampleFile = File(tempDir, "notif_test.pdf")
        try {
            createSamplePdf(sampleFile, 2)
            val session = DownloadNotificationHelper.begin(
                context = app,
                taskTitle = "Gabung PDF",
                isEn = false,
                initialTotalSteps = 4
            )

            val initial = shadowManager.getNotification(session.notificationId)
            assertNotNull(initial)
            assertTrue((initial.flags and Notification.FLAG_ONGOING_EVENT) != 0)
            assertEquals("channel_local_downloads", initial.channelId)

            session.updateProgress(done = 2, total = 4, unitLabel = "hal")
            val mid = shadowManager.getNotification(session.notificationId)
            assertNotNull(mid)
            assertEquals(50, mid.extras.getInt(Notification.EXTRA_PROGRESS))
            assertTrue(mid.extras.getString(Notification.EXTRA_TEXT)?.contains("50%") == true)

            session.complete(
                fileName = "notif_test.pdf",
                savedLocationLabel = "Download/WaliAsuhCare/notif_test.pdf",
                previewFile = sampleFile,
                mimeType = "application/pdf",
                extraSummary = "2 halaman"
            )

            val done = shadowManager.getNotification(session.notificationId)
            assertNotNull(done)
            assertFalse((done.flags and Notification.FLAG_ONGOING_EVENT) != 0)
            assertNotNull(done.contentIntent)
            assertTrue(done.extras.getString(Notification.EXTRA_TITLE)?.contains("Download Selesai") == true)
            assertTrue(done.extras.getString(Notification.EXTRA_TEXT)?.contains("notif_test.pdf") == true)
        } finally {
            sampleFile.delete()
        }
    }

    @Test
    fun `alat helpers post completion notifications for pdf merger cam scanner and timestamp photo`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).grantPermissions(Manifest.permission.POST_NOTIFICATIONS)
        val manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val shadowManager = Shadows.shadowOf(manager)
        manager.cancelAll()

        val tempDir = File(app.filesDir, "notif_helpers_${System.currentTimeMillis()}").apply { mkdirs() }
        try {
            val pdf1 = File(tempDir, "a.pdf").also { createSamplePdf(it, 1) }
            val pdf2 = File(tempDir, "b.pdf").also { createSamplePdf(it, 1) }
            val merged = PdfMergerHelper.mergePdfsToDevice(
                context = app,
                sources = listOf(
                    PdfMergeSourceItem(displayName = "a.pdf", pageCount = 1, sizeBytes = pdf1.length(), localFile = pdf1),
                    PdfMergeSourceItem(displayName = "b.pdf", pageCount = 1, sizeBytes = pdf2.length(), localFile = pdf2)
                ),
                outputBaseName = "Gabung_Notif"
            ).getOrThrow()
            assertTrue(merged.cachePdfFile.exists())

            val jpg = File(tempDir, "foto.jpg").also { createSampleJpg(it) }
            LocalFieldUtilitiesHelper.saveTimestampedPhotoToGallery(
                context = app,
                sourceUri = Uri.fromFile(jpg),
                dateTimeText = "17 Des 2026 • 03:50",
                activityCaption = "Piket Asrama",
                locationLabel = "Asrama Putra",
                position = TimestampPosition.BOTTOM_LEFT,
                style = TimestampStyle.DARK_BADGE,
                outputBaseName = "Stempel_Notif"
            ).getOrThrow()

            CamScannerFileHelper.savePdfToDownloads(app, "Scan_Notif", pdf1).getOrThrow()

            val posted = shadowManager.allNotifications
            assertTrue("Expected >= 3 download notifications, found ${posted.size}", posted.size >= 3)
            assertTrue(posted.all { it.channelId == DownloadNotificationHelper.CHANNEL_ID_LOCAL_DOWNLOADS })
            assertTrue(posted.all { (it.flags and Notification.FLAG_ONGOING_EVENT) == 0 })
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `downloads succeed safely without notification permission on Android 13 plus`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        Shadows.shadowOf(app).denyPermissions(Manifest.permission.POST_NOTIFICATIONS)
        assertEquals(
            PackageManager.PERMISSION_DENIED,
            app.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS)
        )
        val manager = app.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        val shadowManager = Shadows.shadowOf(manager)
        manager.cancelAll()

        val tempDir = File(app.filesDir, "notif_denied_${System.currentTimeMillis()}").apply { mkdirs() }
        try {
            val pdf1 = File(tempDir, "x.pdf").also { createSamplePdf(it, 1) }
            val savedPath = CamScannerFileHelper.savePdfToDownloads(app, "TanpaIzinNotif", pdf1).getOrThrow()
            assertTrue(savedPath.isNotBlank())
            assertTrue(shadowManager.allNotifications.isEmpty())
        } finally {
            tempDir.deleteRecursively()
        }
    }

    @Test
    fun `play store upgrade metadata preserves applicationId and bumps versionCode`() {
        assertEquals("com.waliasuhcare.gecckocreator", BuildConfig.APPLICATION_ID)
        assertTrue("versionCode must be >= 6 for Play Store update", BuildConfig.VERSION_CODE >= 6)
        assertEquals("1.5", BuildConfig.VERSION_NAME)
    }
}
