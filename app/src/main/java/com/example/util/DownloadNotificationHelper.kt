package com.example.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.ClipData
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import com.example.MainActivity
import com.example.R
import java.io.File
import java.util.concurrent.atomic.AtomicInteger

/**
 * Menampilkan progres dan status selesai download ke bilah notifikasi Android
 * untuk seluruh fitur utilitas lokal di Menu Alat (Cam Scanner, PDF Tools, dan Foto/QR).
 */
object DownloadNotificationHelper {

    const val CHANNEL_ID_LOCAL_DOWNLOADS = "channel_local_downloads"
    private const val MIN_PROGRESS_INTERVAL_MS = 220L
    private const val BASE_NOTIFICATION_ID = 9200
    private const val MAX_NOTIFICATION_OFFSET = 600

    private val nextIdOffset = AtomicInteger(0)

    fun ensureChannel(context: Context, isEn: Boolean = false) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
        val name = if (isEn) "Tools & Utilities Downloads" else "Unduhan Alat & Utilitas"
        val desc = if (isEn) {
            "Live download progress and completion alerts for PDF, photo, and scanner files."
        } else {
            "Notifikasi progres dan hasil download file PDF, foto, dan hasil scan di perangkat."
        }
        val channel = NotificationChannel(
            CHANNEL_ID_LOCAL_DOWNLOADS,
            name,
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = desc
            enableLights(true)
            lightColor = Color.parseColor("#0F766E")
            setShowBadge(false)
        }
        manager.createNotificationChannel(channel)
    }

    fun hasNotificationPermission(context: Context): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
    }

    fun begin(
        context: Context,
        taskTitle: String,
        isEn: Boolean = false,
        initialTotalSteps: Int = 0
    ): DownloadNotificationSession {
        val appContext = context.applicationContext
        val offset = Math.floorMod(nextIdOffset.getAndIncrement(), MAX_NOTIFICATION_OFFSET)
        val notificationId = BASE_NOTIFICATION_ID + offset
        val session = DownloadNotificationSession(
            context = appContext,
            notificationId = notificationId,
            taskTitle = taskTitle,
            isEn = isEn
        )
        session.start(initialTotalSteps)
        return session
    }

    private fun buildOpenFilePendingIntent(
        context: Context,
        notificationId: Int,
        previewFile: File?,
        mimeType: String
    ): PendingIntent {
        val flags = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        } else {
            PendingIntent.FLAG_UPDATE_CURRENT
        }

        if (previewFile != null && previewFile.exists() && previewFile.length() > 0L) {
            val viewIntent = runCatching {
                val authority = "${context.packageName}.provider"
                val uri = FileProvider.getUriForFile(context, authority, previewFile)
                Intent(Intent.ACTION_VIEW).apply {
                    setDataAndType(uri, mimeType)
                    clipData = ClipData.newRawUri(previewFile.name, uri)
                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
                }
            }.getOrNull()

            if (viewIntent != null) {
                return PendingIntent.getActivity(context, notificationId, viewIntent, flags)
            }
        }

        val fallbackIntent = Intent(context, MainActivity::class.java).apply {
            this.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        return PendingIntent.getActivity(context, notificationId, fallbackIntent, flags)
    }

    class DownloadNotificationSession internal constructor(
        private val context: Context,
        val notificationId: Int,
        private val taskTitle: String,
        private val isEn: Boolean
    ) {
        @Volatile
        private var lastNotifyMs: Long = 0L

        @Volatile
        private var lastPercent: Int = -1

        @Volatile
        private var isFinished: Boolean = false

        internal fun start(initialTotalSteps: Int) {
            if (!canPost()) return
            val indeterminate = initialTotalSteps <= 0
            val contentText = if (indeterminate) {
                if (isEn) "Preparing file on device..." else "Menyiapkan file di perangkat..."
            } else {
                if (isEn) "0 / $initialTotalSteps • 0%" else "0 / $initialTotalSteps • 0%"
            }
            val builder = baseBuilder()
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle(if (isEn) "Downloading • $taskTitle" else "Memproses • $taskTitle")
                .setContentText(contentText)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setCategory(NotificationCompat.CATEGORY_PROGRESS)
                .setProgress(initialTotalSteps.coerceAtLeast(100), 0, indeterminate)

            postSafe(builder)
            lastNotifyMs = System.currentTimeMillis()
            lastPercent = 0
        }

        fun updateProgress(done: Int, total: Int, unitLabel: String? = null) {
            if (isFinished || !canPost()) return
            val safeTotal = total.coerceAtLeast(1)
            val safeDone = done.coerceIn(0, safeTotal)
            val pct = ((safeDone * 100f) / safeTotal.toFloat()).toInt().coerceIn(0, 100)
            val now = System.currentTimeMillis()

            val shouldThrottle = (now - lastNotifyMs) < MIN_PROGRESS_INTERVAL_MS &&
                pct < 100 &&
                (pct - lastPercent) < 12
            if (shouldThrottle) return

            val unitSuffix = unitLabel?.takeIf { it.isNotBlank() }?.let { " $it" } ?: ""
            val statusLine = "$safeDone / $safeTotal$unitSuffix • $pct%"
            val builder = baseBuilder()
                .setSmallIcon(android.R.drawable.stat_sys_download)
                .setContentTitle(if (isEn) "Downloading • $taskTitle" else "Memproses • $taskTitle")
                .setContentText(statusLine)
                .setOngoing(true)
                .setOnlyAlertOnce(true)
                .setSilent(true)
                .setPriority(NotificationCompat.PRIORITY_LOW)
                .setCategory(NotificationCompat.CATEGORY_PROGRESS)
                .setProgress(100, pct, false)

            postSafe(builder)
            lastNotifyMs = now
            lastPercent = pct
        }

        fun complete(
            fileName: String,
            savedLocationLabel: String,
            previewFile: File? = null,
            mimeType: String = "application/pdf",
            extraSummary: String? = null
        ) {
            if (isFinished) return
            isFinished = true
            if (!canPost()) return

            val tapIntent = buildOpenFilePendingIntent(
                context = context,
                notificationId = notificationId,
                previewFile = previewFile,
                mimeType = mimeType
            )
            val shortText = "$fileName • $savedLocationLabel"
            val expanded = buildString {
                append(fileName).append("\n")
                append(if (isEn) "Saved to: " else "Tersimpan di: ").append(savedLocationLabel)
                extraSummary?.takeIf { it.isNotBlank() }?.let {
                    append("\n").append(it)
                }
                if (previewFile != null && previewFile.exists()) {
                    append("\n").append(if (isEn) "Tap to open file" else "Ketuk untuk membuka file")
                }
            }

            val largeIcon = runCatching {
                BitmapFactory.decodeResource(context.resources, R.drawable.logo_sr_care)
            }.getOrNull()

            val builder = baseBuilder()
                .setSmallIcon(android.R.drawable.stat_sys_download_done)
                .apply { if (largeIcon != null) setLargeIcon(largeIcon) }
                .setContentTitle(if (isEn) "Download Complete • $taskTitle" else "Download Selesai • $taskTitle")
                .setContentText(shortText)
                .setStyle(NotificationCompat.BigTextStyle().bigText(expanded))
                .setOngoing(false)
                .setAutoCancel(true)
                .setOnlyAlertOnce(true)
                .setSilent(false)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setCategory(NotificationCompat.CATEGORY_STATUS)
                .setProgress(0, 0, false)
                .setContentIntent(tapIntent)

            postSafe(builder)
        }

        fun fail(errorMessage: String?) {
            if (isFinished) return
            isFinished = true
            if (!canPost()) return

            val msg = errorMessage?.takeIf { it.isNotBlank() }
                ?: if (isEn) "Unable to save file to device." else "Gagal menyimpan file ke perangkat."

            val builder = baseBuilder()
                .setSmallIcon(android.R.drawable.stat_notify_error)
                .setContentTitle(if (isEn) "Download Failed • $taskTitle" else "Download Gagal • $taskTitle")
                .setContentText(msg)
                .setStyle(NotificationCompat.BigTextStyle().bigText(msg))
                .setOngoing(false)
                .setAutoCancel(true)
                .setSilent(false)
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setProgress(0, 0, false)

            postSafe(builder)
        }

        private fun canPost(): Boolean {
            ensureChannel(context, isEn)
            return hasNotificationPermission(context)
        }

        private fun baseBuilder(): NotificationCompat.Builder {
            return NotificationCompat.Builder(context, CHANNEL_ID_LOCAL_DOWNLOADS)
                .setColor(0xFF0F766E.toInt())
                .setSubText(context.getString(R.string.app_name))
        }

        private fun postSafe(builder: NotificationCompat.Builder) {
            try {
                NotificationManagerCompat.from(context).notify(notificationId, builder.build())
            } catch (sec: SecurityException) {
                Log.w("DownloadNotifHelper", "Notification permission missing: ${sec.message}")
            } catch (e: Exception) {
                Log.w("DownloadNotifHelper", "Failed to post download notification: ${e.message}")
            }
        }
    }
}
