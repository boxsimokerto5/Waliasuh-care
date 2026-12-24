package com.example.util

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.work.Constraints
import androidx.work.CoroutineWorker
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.example.data.database.AppDatabase
import com.example.data.remote.pocketbase.PocketBaseConfig
import com.example.data.remote.pocketbase.PocketBaseSyncManager
import com.example.data.repository.HealthRepository
import java.util.concurrent.TimeUnit

/**
 * Worker latar belakang berkala untuk mengecek pesan baru di saluran Info-Info Penting
 * bagi akun Wali Asuh, Admin, dan Superadmin, lalu menampilkan notifikasi heads-up prioritas tinggi.
 */
class InfoPentingSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val authPrefs = applicationContext.getSharedPreferences("waliasuh_auth_prefs", Context.MODE_PRIVATE)
        val savedRole = authPrefs.getString("saved_role", "NOT_LOGGED_IN").orEmpty()
        if (savedRole !in ELIGIBLE_ROLES) {
            return Result.success()
        }
        if (!WaliNotificationCenter.isSystemAlertsEnabled(applicationContext)) {
            return Result.success()
        }
        if (!PocketBaseConfig.isConfigured(applicationContext)) {
            return Result.success()
        }

        val schoolPrefs = applicationContext.getSharedPreferences("waliasuh_school_prefs", Context.MODE_PRIVATE)
        val cleanSchoolId = schoolPrefs.getString("tenant_code", "SRT1-KDR")
            .orEmpty()
            .trim()
            .ifBlank { "SRT1-KDR" }
        val schoolShortName = schoolPrefs.getString("short_name", "").orEmpty().trim()
        val username = authPrefs.getString("saved_username", "").orEmpty()
        val waliName = authPrefs.getString("saved_wali_name", null)?.takeIf { it.isNotBlank() } ?: "Wali Asuh"
        val notifPrefs = applicationContext.getSharedPreferences("waliasuh_notif_prefs", Context.MODE_PRIVATE)
        val lastInfoReadAt = notifPrefs.getLong("info_penting_last_read_at", 0L)

        return try {
            val db = AppDatabase.getDatabase(applicationContext)
            val repository = HealthRepository(
                db.childStudentDao(),
                db.medicalRecordDao(),
                db.waliAccountDao(),
                db.schoolRegistrationDao(),
                db.shiftMessageDao(),
                db.haidRecordDao(),
                db.fastingSessionDao(),
                db.fastingRecordDao(),
                db.mengajiRecordDao(),
                db.visitSessionDao(),
                db.visitRecordDao(),
                db.parentAccessLinkDao(),
                db.parentMessageDao(),
                db.deletionLogDao(),
                db.tabunganTransactionDao(),
                db.tabunganLogDao(),
                db.konselingRecordDao(),
                db.konselingLogDao(),
                db.waliShiftCodeDao(),
                db.waliScheduleEntryDao(),
                db.infoPentingPostDao(),
                db.infoPentingReactionDao(),
                db.infoPentingCommentDao(),
                db.parentExpectationDao(),
                db.sholatRecordDao(),
                db.waliGalleryPostDao(),
                db.waliGalleryLocalSaveDao(),
                db.chatMediaLocalSaveDao(),
                db.christianWorshipDao(),
                db.christianWorshipLocalSaveDao(),
                db.bibleBookmarkDao(),
                db.bibleNoteDao(),
                db.visitConfirmationDao(),
                db.visitSessionSwapDao(),
                db.sharedJournalNoteDao(),
                db.shiftHandoverDao(),
                db.schoolCalendarNoteDao(),
                db.pelanggaranRecordDao(),
                db.pelanggaranLogDao(),
                db.hinduWorshipDao(),
                db.hinduWorshipLocalSaveDao(),
                db.hinduScriptureDao()
            )

            PocketBaseSyncManager.syncInfoPentingChannelQuietly(applicationContext, repository)
            val posts = repository.getAllInfoPentingPostsIncludingDeletedList()
            WaliNotificationCenter.evaluateInfoPentingOnlyAndNotify(
                context = applicationContext,
                schoolId = cleanSchoolId,
                schoolShortName = schoolShortName,
                username = username,
                waliName = waliName,
                infoPentingPosts = posts,
                lastInfoPentingReadAt = lastInfoReadAt
            )
            Result.success()
        } catch (e: Exception) {
            Log.w(TAG, "Info Penting background sync failed (attempt $runAttemptCount): ${e.message}")
            if (runAttemptCount < 2) Result.retry() else Result.success()
        }
    }

    companion object {
        private const val TAG = "InfoPentingSyncWorker"
        private val ELIGIBLE_ROLES = setOf("WALI", "ADMIN", "SUPERADMIN")
    }
}

object InfoPentingSyncScheduler {
    private const val WORK_NAME = "info_penting_periodic_sync"
    private const val TAG = "InfoPentingScheduler"

    private fun isRobolectric(): Boolean {
        return Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
    }

    fun schedule(context: Context) {
        if (isRobolectric()) return
        if (!WaliNotificationCenter.isSystemAlertsEnabled(context)) {
            cancel(context)
            return
        }
        runCatching {
            val constraints = Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build()
            val workRequest = PeriodicWorkRequestBuilder<InfoPentingSyncWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        }.onFailure { err ->
            Log.w(TAG, "Unable to schedule Info Penting background sync: ${err.message}")
        }
    }

    fun cancel(context: Context) {
        if (isRobolectric()) return
        runCatching {
            WorkManager.getInstance(context.applicationContext).cancelUniqueWork(WORK_NAME)
        }.onFailure { err ->
            Log.w(TAG, "Unable to cancel Info Penting background sync: ${err.message}")
        }
    }
}
