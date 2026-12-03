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
import com.example.data.model.ChildStudent
import com.example.data.model.DeletionLog
import com.example.data.model.MedicalRecord
import com.example.data.remote.pocketbase.PocketBaseConfig
import com.example.data.remote.pocketbase.PocketBaseSyncManager
import com.example.data.repository.HealthRepository
import com.example.ui.UserRole
import java.util.Locale
import java.util.concurrent.TimeUnit

class WaliPortalSyncWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        return try {
            val shouldSyncRemote = PocketBaseConfig.isConfigured(applicationContext)
            WaliBackgroundSyncRunner.run(
                context = applicationContext,
                syncRemote = shouldSyncRemote
            )
            Result.success()
        } catch (e: Exception) {
            Log.w(TAG, "Wali background sync failed (attempt $runAttemptCount): ${e.message}")
            if (runAttemptCount < 2) Result.retry() else Result.success()
        }
    }

    companion object {
        private const val TAG = "WaliPortalSyncWorker"
    }
}

object WaliBackgroundSyncRunner {

    suspend fun run(
        context: Context,
        syncRemote: Boolean = PocketBaseConfig.isConfigured(context),
        nowMillis: Long = System.currentTimeMillis()
    ): List<WaliNotificationItem> {
        val authPrefs = context.getSharedPreferences("waliasuh_auth_prefs", Context.MODE_PRIVATE)
        val savedRole = authPrefs.getString("saved_role", "NOT_LOGGED_IN").orEmpty()
        if (!savedRole.equals("WALI", ignoreCase = true)) {
            return emptyList()
        }
        if (!WaliNotificationCenter.isSystemAlertsEnabled(context)) {
            return emptyList()
        }

        val savedUsername = authPrefs.getString("saved_username", "").orEmpty()
        val savedWaliName = authPrefs.getString("saved_wali_name", "Wali Asuh").orEmpty()
            .ifBlank { "Wali Asuh" }

        val schoolPrefs = context.getSharedPreferences("waliasuh_school_prefs", Context.MODE_PRIVATE)
        val cleanSchoolId = schoolPrefs.getString("tenant_code", "SRT1-KDR")
            .orEmpty()
            .trim()
            .ifBlank { "SRT1-KDR" }
        val schoolShortName = schoolPrefs.getString("short_name", "").orEmpty().trim()

        val db = AppDatabase.getDatabase(context)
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
            db.shiftHandoverDao()
        )

        if (syncRemote && PocketBaseConfig.isConfigured(context)) {
            runCatching {
                PocketBaseSyncManager.syncAllSchoolData(
                    context = context,
                    schoolId = cleanSchoolId,
                    repository = repository,
                    onNewRemoteMedicalRecords = { newRecords, schoolStudents, syncedSchoolId ->
                        notifyNewRemoteMedicalPlans(
                            context = context,
                            newRecords = newRecords,
                            schoolStudents = schoolStudents,
                            syncedSchoolId = syncedSchoolId,
                            activeSchoolId = cleanSchoolId,
                            schoolShortName = schoolShortName
                        )
                    },
                    onNewRemoteDeletionLogs = { newLogs, syncedSchoolId ->
                        notifyNewPeerDeletionLogs(
                            context = context,
                            newLogs = newLogs,
                            syncedSchoolId = syncedSchoolId,
                            activeSchoolId = cleanSchoolId,
                            schoolShortName = schoolShortName,
                            currentUsername = savedUsername,
                            currentWaliName = savedWaliName
                        )
                    }
                )
            }
            runCatching {
                PocketBaseSyncManager.syncInfoPentingChannelQuietly(context, repository)
            }
            runCatching {
                PocketBaseSyncManager.syncSholatOnlineQuietly(context, cleanSchoolId, repository)
            }
            runCatching {
                PocketBaseSyncManager.syncShiftHandoversOnlineQuietly(context, cleanSchoolId, repository)
            }
        }

        val snapshot = WaliNotificationCenter.fromRoomSnapshot(
            context = context,
            repository = repository,
            schoolId = cleanSchoolId,
            schoolShortName = schoolShortName,
            username = savedUsername,
            waliName = savedWaliName,
            userRole = UserRole.WALI,
            nowMillis = nowMillis
        )
        return WaliNotificationCenter.evaluateAndNotify(
            context = context,
            snapshot = snapshot,
            triggerSystemNotification = true
        )
    }

    private fun notifyNewRemoteMedicalPlans(
        context: Context,
        newRecords: List<MedicalRecord>,
        schoolStudents: List<ChildStudent>,
        syncedSchoolId: String,
        activeSchoolId: String,
        schoolShortName: String
    ) {
        val targetSchool = syncedSchoolId.trim().ifBlank { activeSchoolId }
        if (!targetSchool.equals(activeSchoolId, ignoreCase = true)) return

        val schoolUpper = targetSchool.uppercase(Locale.ROOT)
        val notifPrefs = context.getSharedPreferences("waliasuh_notif_prefs", Context.MODE_PRIVATE)
        val historyKey = "notified_plan_ids_$schoolUpper"
        val notifiedList = notifPrefs.getString(historyKey, "").orEmpty()
            .split(",")
            .filter { it.isNotBlank() }
            .toMutableList()

        val studentsById = schoolStudents.associateBy { it.id }
        var changed = false
        newRecords.forEach { rec ->
            if (!rec.status.equals("PLANNED", ignoreCase = true) || rec.isDirectTreatment) return@forEach
            val matchedStudent = studentsById[rec.studentId]
            val studentSchool = matchedStudent?.schoolId?.ifBlank { targetSchool } ?: targetSchool
            if (!studentSchool.equals(activeSchoolId, ignoreCase = true)) return@forEach
            val idStr = rec.id.toString()
            if (rec.id <= 0L || notifiedList.contains(idStr)) return@forEach

            notifiedList.add(idStr)
            changed = true
            NotificationHelper.showSickStudentNotification(
                context = context,
                studentName = matchedStudent?.name ?: rec.studentName,
                className = matchedStudent?.classGrade ?: "",
                roomNumber = matchedStudent?.roomNumber?.ifBlank { matchedStudent.dormitory }
                    ?: rec.studentDormitory,
                complaint = rec.complaint,
                faskes = rec.faskes,
                schoolName = schoolShortName,
                notificationId = ((rec.id % 100000L).toInt()).coerceAtLeast(1)
            )
        }
        if (changed) {
            val trimmed = if (notifiedList.size > 300) notifiedList.takeLast(300) else notifiedList
            notifPrefs.edit().putString(historyKey, trimmed.joinToString(",")).apply()
        }
    }

    private fun notifyNewPeerDeletionLogs(
        context: Context,
        newLogs: List<DeletionLog>,
        syncedSchoolId: String,
        activeSchoolId: String,
        schoolShortName: String,
        currentUsername: String,
        currentWaliName: String
    ) {
        val targetSchool = syncedSchoolId.trim().ifBlank { activeSchoolId }
        if (!targetSchool.equals(activeSchoolId, ignoreCase = true)) return

        val schoolUpper = targetSchool.uppercase(Locale.ROOT)
        val notifPrefs = context.getSharedPreferences("waliasuh_notif_prefs", Context.MODE_PRIVATE)
        val pushKey = "notified_deletion_log_ids_$schoolUpper"
        val alreadyPushed = notifPrefs.getString(pushKey, "").orEmpty()
            .split(",")
            .mapNotNull { it.toLongOrNull() }
            .toMutableSet()

        val peerLogs = newLogs.filter { log ->
            val isOwnUser = if (currentUsername.isNotBlank() && log.deletedByUsername.isNotBlank()) {
                currentUsername.trim().equals(log.deletedByUsername.trim(), ignoreCase = true)
            } else {
                currentWaliName.isNotBlank() &&
                    log.deletedBy.isNotBlank() &&
                    currentWaliName.trim().equals(log.deletedBy.trim(), ignoreCase = true)
            }
            log.id > 0L &&
                !log.category.equals(DeletionLog.CATEGORY_PARENT_MESSAGE, ignoreCase = true) &&
                log.id !in alreadyPushed &&
                !isOwnUser
        }
        if (peerLogs.isEmpty()) return

        peerLogs.forEach { alreadyPushed.add(it.id) }
        val trimmed = alreadyPushed.toList().let { if (it.size > 400) it.takeLast(400) else it }
        notifPrefs.edit().putString(pushKey, trimmed.joinToString(",")).apply()

        NotificationHelper.showDeletionAlertNotification(
            context = context,
            logs = peerLogs.sortedByDescending { it.createdAt },
            schoolName = schoolShortName
        )
    }
}

object WaliSyncNotificationScheduler {
    private const val WORK_NAME = "wali_portal_periodic_sync"
    private const val TAG = "WaliSyncScheduler"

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
            val workRequest = PeriodicWorkRequestBuilder<WaliPortalSyncWorker>(15, TimeUnit.MINUTES)
                .setConstraints(constraints)
                .build()
            WorkManager.getInstance(context.applicationContext).enqueueUniquePeriodicWork(
                WORK_NAME,
                ExistingPeriodicWorkPolicy.KEEP,
                workRequest
            )
        }.onFailure { err ->
            Log.w(TAG, "Unable to schedule wali background sync: ${err.message}")
        }
    }

    fun cancel(context: Context) {
        if (isRobolectric()) return
        runCatching {
            WorkManager.getInstance(context.applicationContext).cancelUniqueWork(WORK_NAME)
        }.onFailure { err ->
            Log.w(TAG, "Unable to cancel wali background sync: ${err.message}")
        }
    }
}
