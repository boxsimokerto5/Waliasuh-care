package com.example.util

import android.content.Context
import android.util.Log
import com.example.data.model.ChildStudent
import com.example.data.model.DeletionLog
import com.example.data.model.FastingSession
import com.example.data.model.HaidRecord
import com.example.data.model.InfoPentingHelper
import com.example.data.model.InfoPentingPost
import com.example.data.model.KonselingHelper
import com.example.data.model.KonselingRecord
import com.example.data.model.MedicalRecord
import com.example.data.model.ParentExpectation
import com.example.data.model.ParentExpectationHelper
import com.example.data.model.ParentMessage
import com.example.data.model.ParentMessageHelper
import com.example.data.model.PedomanPelanggaranCatalog
import com.example.data.model.PedomanRiskCategory
import com.example.data.model.PelanggaranHelper
import com.example.data.model.PelanggaranRecord
import com.example.data.model.PinnedTaskItem
import com.example.data.model.SchoolCalendarHelper
import com.example.data.model.SchoolCalendarNote
import com.example.data.model.ShiftHandoverHelper
import com.example.data.model.ShiftHandoverReport
import com.example.data.model.ShiftMessage
import com.example.data.model.SholatHelper
import com.example.data.model.SholatRecord
import com.example.data.model.StudentBaselineAssessment
import com.example.data.model.StudentBaselineAssessmentHelper
import com.example.data.model.StudentReligionHelper
import com.example.data.model.TandemWaliHelper
import com.example.data.model.VisitConfirmation
import com.example.data.model.VisitHelper
import com.example.data.model.VisitSession
import com.example.data.model.VisitSessionSwap
import com.example.data.model.WaliScheduleEntry
import com.example.data.model.WaliScheduleHelper
import com.example.data.repository.HealthRepository
import com.example.ui.UserRole
import org.json.JSONArray
import java.util.Calendar
import java.util.Locale

enum class WaliNotifPriority(
    val rank: Int,
    val labelId: String,
    val labelEn: String
) {
    HIGH(0, "Prioritas Tinggi", "High Priority"),
    MEDIUM(1, "Menengah", "Medium"),
    NORMAL(2, "Rutin", "Routine")
}

enum class WaliNotifCategory(
    val key: String,
    val defaultPriority: WaliNotifPriority,
    val labelId: String,
    val labelEn: String,
    val descriptionId: String,
    val descriptionEn: String
) {
    PARENT_CHAT(
        key = "PARENT_CHAT",
        defaultPriority = WaliNotifPriority.HIGH,
        labelId = "Chat Orang Tua",
        labelEn = "Parent Chat",
        descriptionId = "Pesan atau foto baru dari orang tua santri asuhan yang belum dibaca.",
        descriptionEn = "Unread messages or photos sent by foster students' parents."
    ),
    PARENT_EXPECTATION(
        key = "PARENT_EXPECTATION",
        defaultPriority = WaliNotifPriority.HIGH,
        labelId = "Harapan Orang Tua",
        labelEn = "Parent Expectations",
        descriptionId = "Pesan doa dan fokus pembinaan karakter baru dari orang tua.",
        descriptionEn = "New character guidance notes and prayers from parents."
    ),
    SHIFT_MESSAGE(
        key = "SHIFT_MESSAGE",
        defaultPriority = WaliNotifPriority.HIGH,
        labelId = "Operan Shift",
        labelEn = "Shift Handover",
        descriptionId = "Pesan operan tugas jaga hari ini, terutama yang bertanda URGENT.",
        descriptionEn = "Today's active shift handover notes, especially URGENT alerts."
    ),
    HAID_ISTIHADHAH(
        key = "HAID_ISTIHADHAH",
        defaultPriority = WaliNotifPriority.HIGH,
        labelId = "Haid Hari ke-15",
        labelEn = "Day 15 Haid",
        descriptionId = "Santriwati aktif haid yang mencapai hari ke-15 (indikasi Istihadhah).",
        descriptionEn = "Female students reaching Day 15 of active menstruation (Istihadhah alert)."
    ),
    INFO_PENTING(
        key = "INFO_PENTING",
        defaultPriority = WaliNotifPriority.HIGH,
        labelId = "Info-Info Penting",
        labelEn = "Important Info",
        descriptionId = "Pengumuman resmi, edaran, atau dokumen baru dari saluran pusat.",
        descriptionEn = "New official announcements or documents from the central channel."
    ),
    MEDICAL_URGENT(
        key = "MEDICAL_URGENT",
        defaultPriority = WaliNotifPriority.HIGH,
        labelId = "Berobat & Kontrol",
        labelEn = "Medical & Follow-up",
        descriptionId = "Rencana berobat aktif dan jadwal kontrol ulang siswa ke fasilitas kesehatan.",
        descriptionEn = "Active student medical plans and scheduled clinic follow-ups."
    ),
    PELANGGARAN_SLA(
        key = "PELANGGARAN_SLA",
        defaultPriority = WaliNotifPriority.HIGH,
        labelId = "SLA & Poin Pelanggaran",
        labelEn = "Violation SLA & Points",
        descriptionId = "Kasus pelanggaran Sedang/Berat yang memerlukan tindak lanjut SLA ≤24-48 jam atau ambang poin pembinaan.",
        descriptionEn = "Moderate/Severe violation cases requiring ≤24-48h SLA action or cumulative threshold review."
    ),
    VISIT_SCHEDULE(
        key = "VISIT_SCHEDULE",
        defaultPriority = WaliNotifPriority.MEDIUM,
        labelId = "Kunjungan Ortu",
        labelEn = "Parent Visits",
        descriptionId = "Sesi kunjungan aktif hari ini/besok, konfirmasi hadir orang tua, & tukar sesi.",
        descriptionEn = "Today/tomorrow parent visit sessions, attendance confirmations, & swaps."
    ),
    SCHOOL_AGENDA(
        key = "SCHOOL_AGENDA",
        defaultPriority = WaliNotifPriority.MEDIUM,
        labelId = "Agenda Kalender",
        labelEn = "Calendar Agenda",
        descriptionId = "Agenda sekolah, asrama, & catatan kalender hari ini hingga 7 hari ke depan.",
        descriptionEn = "School, dorm, and calendar notes from today through the next 7 days."
    ),
    BASELINE_ASSESSMENT(
        key = "BASELINE_ASSESSMENT",
        defaultPriority = WaliNotifPriority.HIGH,
        labelId = "Asesmen Awal",
        labelEn = "Baseline Assessment",
        descriptionId = "Formulir asesmen awal siswa sebelum masuk asrama yang diisi orang tua melalui portal.",
        descriptionEn = "Pre-boarding baseline assessment submitted by parents through the portal."
    ),
    TASK_PIN_HANDOVER(
        key = "TASK_PIN_HANDOVER",
        defaultPriority = WaliNotifPriority.MEDIUM,
        labelId = "Tugas & Piket Shift",
        labelEn = "Pinned Tasks & Roster",
        descriptionId = "Penyematan tugas piket hari ini (asrama/Faskes) & draf serah terima shift.",
        descriptionEn = "Today's pinned duty tasks and pending shift handover drafts."
    ),
    KONSELING_FOLLOWUP(
        key = "KONSELING_FOLLOWUP",
        defaultPriority = WaliNotifPriority.MEDIUM,
        labelId = "Pantau Konseling",
        labelEn = "Counseling Follow-up",
        descriptionId = "Catatan bimbingan konseling santri yang masih berstatus Perlu Dipantau.",
        descriptionEn = "Confidential counseling records still marked as needs follow-up."
    ),
    DELETION_LOG(
        key = "DELETION_LOG",
        defaultPriority = WaliNotifPriority.MEDIUM,
        labelId = "Hapus Riwayat",
        labelEn = "Deleted History",
        descriptionId = "Informasi ketika rekan wali asuh menghapus riwayat Mengaji, Puasa, Sholat, atau Berobat.",
        descriptionEn = "Alerts when a colleague deletes Mengaji, Fasting, Prayer, or Medical logs."
    ),
    FASTING_SESSION(
        key = "FASTING_SESSION",
        defaultPriority = WaliNotifPriority.NORMAL,
        labelId = "Sesi Puasa Sunnah",
        labelEn = "Fasting Session",
        descriptionId = "Pengingat sesi puasa aktif hari ini untuk pendataan sahur dan berbuka santri.",
        descriptionEn = "Reminder for today's active fasting session for sahur & iftar checklists."
    ),
    SHOLAT_REMINDER(
        key = "SHOLAT_REMINDER",
        defaultPriority = WaliNotifPriority.NORMAL,
        labelId = "Absen Sholat",
        labelEn = "Prayer Attendance",
        descriptionId = "Pengingat waktu sholat berjamaah aktif bila belum ada absensi tercatat.",
        descriptionEn = "Reminder for the active congregational prayer window if attendance is empty."
    );

    companion object {
        fun fromKey(raw: String?): WaliNotifCategory? {
            val clean = raw?.trim()?.uppercase(Locale.ROOT).orEmpty()
            return entries.firstOrNull { it.key == clean }
        }
    }
}

data class WaliNotificationItem(
    val key: String,
    val category: WaliNotifCategory,
    val priority: WaliNotifPriority,
    val titleId: String,
    val titleEn: String,
    val bodyId: String,
    val bodyEn: String,
    val detailHintId: String,
    val detailHintEn: String,
    val timestamp: Long,
    val studentId: Long = 0L,
    val isRead: Boolean = false
)

data class WaliNotificationSnapshot(
    val schoolId: String,
    val schoolShortName: String,
    val userRole: UserRole,
    val username: String,
    val waliName: String,
    val students: List<ChildStudent>,
    val activePlans: List<MedicalRecord>,
    val pendingControls: List<MedicalRecord>,
    val shiftMessages: List<ShiftMessage>,
    val activeHaidRecords: List<HaidRecord>,
    val infoPentingPosts: List<InfoPentingPost>,
    val lastInfoPentingReadAt: Long,
    val parentMessages: List<ParentMessage>,
    val parentExpectations: List<ParentExpectation>,
    val visitSessions: List<VisitSession>,
    val visitConfirmations: List<VisitConfirmation>,
    val visitSessionSwaps: List<VisitSessionSwap>,
    val schoolScheduleEntries: List<WaliScheduleEntry>,
    val shiftHandovers: List<ShiftHandoverReport>,
    val konselingRecords: List<KonselingRecord>,
    val deletionLogs: List<DeletionLog>,
    val seenDeletionLogIds: Set<Long>,
    val fastingSessions: List<FastingSession>,
    val sholatRecords: List<SholatRecord>,
    val pelanggaranRecords: List<PelanggaranRecord> = emptyList(),
    val schoolCalendarNotes: List<SchoolCalendarNote> = emptyList(),
    val baselineAssessments: List<StudentBaselineAssessment> = emptyList(),
    val nowMillis: Long = System.currentTimeMillis()
)

object WaliNotificationCenter {

    private const val PREFS_NAME = "waliasuh_wali_notif_prefs"
    private const val KEY_SYSTEM_ALERTS_ENABLED = "wali_system_alerts_enabled"
    private const val MAX_STORED_KEYS = 1500
    private const val TAG = "WaliNotificationCenter"

    fun isSystemAlertsEnabled(context: Context): Boolean {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getBoolean(KEY_SYSTEM_ALERTS_ENABLED, true)
    }

    fun setSystemAlertsEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SYSTEM_ALERTS_ENABLED, enabled)
            .apply()
    }

    fun scopeKey(schoolId: String, username: String, waliName: String): String {
        val cleanSchool = schoolId.trim().ifBlank { "SRT1-KDR" }.uppercase(Locale.ROOT)
        val cleanUser = username.trim().ifBlank { waliName.trim().ifBlank { "wali" } }.lowercase(Locale.ROOT)
        return "${cleanSchool}_$cleanUser"
    }

    fun resetPushBaseline(context: Context, schoolId: String, username: String, waliName: String) {
        val scope = scopeKey(schoolId, username, waliName)
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove("push_baseline_ready_$scope")
            .remove("pushed_keys_$scope")
            .apply()
    }

    fun markAsRead(
        context: Context,
        schoolId: String,
        username: String,
        waliName: String,
        key: String
    ) {
        if (key.isBlank()) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val scope = scopeKey(schoolId, username, waliName)
        val readKey = "read_keys_$scope"
        val current = loadStringSet(prefs.getString(readKey, null)).toMutableSet()
        current.add(key)
        saveStringSet(prefs, readKey, current)
    }

    fun markAllAsRead(
        context: Context,
        schoolId: String,
        username: String,
        waliName: String,
        items: List<WaliNotificationItem>
    ): List<WaliNotificationItem> {
        if (items.isEmpty()) return emptyList()
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val scope = scopeKey(schoolId, username, waliName)
        val readKey = "read_keys_$scope"
        val current = loadStringSet(prefs.getString(readKey, null)).toMutableSet()
        items.forEach { current.add(it.key) }
        saveStringSet(prefs, readKey, current)
        return items.map { it.copy(isRead = true) }
    }

    fun evaluateAndNotify(
        context: Context,
        snapshot: WaliNotificationSnapshot,
        triggerSystemNotification: Boolean
    ): List<WaliNotificationItem> {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val scope = scopeKey(snapshot.schoolId, snapshot.username, snapshot.waliName)
        val readKeysKey = "read_keys_$scope"
        val pushedKeysKey = "pushed_keys_$scope"
        val baselineReadyKey = "push_baseline_ready_$scope"

        val candidates = buildCandidates(snapshot)
        val readKeys = loadStringSet(prefs.getString(readKeysKey, null))

        // Filter push-eligible categories (medical plan & deletion log already have dedicated NotificationHelper triggers)
        val pushCandidates = candidates.filter { item ->
            item.category != WaliNotifCategory.DELETION_LOG &&
                !(item.category == WaliNotifCategory.MEDICAL_URGENT && item.key.startsWith("MED_PLAN:"))
        }

        val pushedKeys = loadStringSet(prefs.getString(pushedKeysKey, null))
        if (!prefs.getBoolean(baselineReadyKey, false)) {
            val seeded = pushedKeys.toMutableSet().apply {
                pushCandidates.forEach { add(it.key) }
            }
            saveStringSet(prefs, pushedKeysKey, seeded)
            prefs.edit().putBoolean(baselineReadyKey, true).apply()
        } else {
            val brandNewForPush = pushCandidates.filter { it.key !in pushedKeys }
            if (brandNewForPush.isNotEmpty()) {
                val updatedPushed = pushedKeys.toMutableSet().apply {
                    brandNewForPush.forEach { add(it.key) }
                }
                saveStringSet(prefs, pushedKeysKey, updatedPushed)

                if (triggerSystemNotification && isSystemAlertsEnabled(context)) {
                    val newInfoPenting = brandNewForPush.filter { it.category == WaliNotifCategory.INFO_PENTING }
                    val otherNewAlerts = brandNewForPush.filter { it.category != WaliNotifCategory.INFO_PENTING }
                    if (newInfoPenting.isNotEmpty()) {
                        NotificationHelper.showInfoPentingHighPriorityNotification(
                            context = context,
                            schoolName = snapshot.schoolShortName,
                            items = newInfoPenting
                        )
                    }
                    if (otherNewAlerts.isNotEmpty()) {
                        NotificationHelper.showWaliPortalUpdateNotification(
                            context = context,
                            schoolName = snapshot.schoolShortName,
                            items = otherNewAlerts
                        )
                    }
                }
            }
        }

        return candidates.map { item ->
            val persistedRead = item.key in readKeys
            item.copy(isRead = item.isRead || persistedRead)
        }.sortedWith(
            compareBy<WaliNotificationItem> { it.isRead }
                .thenBy { it.priority.rank }
                .thenByDescending { it.timestamp }
        )
    }

    /**
     * Evaluasi ringan khusus postingan Info-Info Penting (untuk sinkronisasi latar belakang WorkManager).
     * Berbagi state `pushed_keys_$scope` dengan `evaluateAndNotify` agar tidak terjadi notifikasi ganda.
     */
    fun evaluateInfoPentingOnlyAndNotify(
        context: Context,
        schoolId: String,
        schoolShortName: String,
        username: String,
        waliName: String,
        infoPentingPosts: List<InfoPentingPost>,
        lastInfoPentingReadAt: Long
    ) {
        if (!isSystemAlertsEnabled(context)) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val scope = scopeKey(schoolId, username, waliName)
        val pushedKeysKey = "pushed_keys_$scope"
        val baselineReadyKey = "push_baseline_ready_$scope"

        val candidates = infoPentingPosts
            .filter { !it.isDeleted && it.createdAt > lastInfoPentingReadAt }
            .sortedByDescending { it.createdAt }
            .map { post ->
                val headline = post.title.ifBlank { post.content.take(48) }.ifBlank { "Siaran Baru" }
                val excerpt = post.content.ifBlank { "Lampiran media / tautan resmi" }
                WaliNotificationItem(
                    key = "INFO:${post.id}",
                    category = WaliNotifCategory.INFO_PENTING,
                    priority = WaliNotifPriority.HIGH,
                    titleId = "Info Penting [${post.category}]: $headline",
                    titleEn = "Important Info [${post.category}]: $headline",
                    bodyId = "${post.authorDisplayName} • $excerpt",
                    bodyEn = "${post.authorDisplayName} • $excerpt",
                    detailHintId = "Keterangan: Pengumuman resmi saluran pusat belum dibaca. Ketuk untuk membaca lengkap.",
                    detailHintEn = "Info: Unread central channel broadcast. Tap to read full post.",
                    timestamp = post.createdAt
                )
            }

        if (candidates.isEmpty()) return
        val pushedKeys = loadStringSet(prefs.getString(pushedKeysKey, null))
        if (!prefs.getBoolean(baselineReadyKey, false)) {
            val seeded = pushedKeys.toMutableSet().apply {
                candidates.forEach { add(it.key) }
            }
            saveStringSet(prefs, pushedKeysKey, seeded)
            prefs.edit().putBoolean(baselineReadyKey, true).apply()
            return
        }

        val brandNew = candidates.filter { it.key !in pushedKeys }
        if (brandNew.isNotEmpty()) {
            val updatedPushed = pushedKeys.toMutableSet().apply {
                brandNew.forEach { add(it.key) }
            }
            saveStringSet(prefs, pushedKeysKey, updatedPushed)
            NotificationHelper.showInfoPentingHighPriorityNotification(
                context = context,
                schoolName = schoolShortName,
                items = brandNew
            )
        }
    }

    fun buildCandidates(snapshot: WaliNotificationSnapshot): List<WaliNotificationItem> {
        val items = mutableListOf<WaliNotificationItem>()
        val now = snapshot.nowMillis
        val isAdminRole = snapshot.userRole == UserRole.ADMIN || snapshot.userRole == UserRole.SUPERADMIN

        val fosterStudents = snapshot.students.filter { student ->
            TandemWaliHelper.isAssignedWali(student, snapshot.username, snapshot.waliName)
        }
        val fosterStudentIds = fosterStudents.mapTo(HashSet()) { it.id }

        // ============================================================
        // 1. PRIORITAS TINGGI (HIGH)
        // ============================================================

        // 1A. Chat Orang Tua Belum Dibaca
        snapshot.parentMessages
            .filter { msg ->
                !msg.isReadByWali &&
                    msg.senderRole.equals("PARENT", ignoreCase = true) &&
                    (msg.studentId in fosterStudentIds || (isAdminRole && fosterStudentIds.isEmpty()))
            }
            .sortedByDescending { it.createdAt }
            .forEach { msg ->
                val studentDisplay = msg.studentName.ifBlank { "Siswa Asuhan" }
                val senderDisplay = msg.parentName.ifBlank { msg.senderName.ifBlank { "Orang Tua" } }
                val previewId = ParentMessageHelper.displayPreviewText(msg, isEn = false).ifBlank { "Pesan baru masuk" }
                val previewEn = ParentMessageHelper.displayPreviewText(msg, isEn = true).ifBlank { "New message received" }
                items.add(
                    WaliNotificationItem(
                        key = "CHAT:${msg.id}",
                        category = WaliNotifCategory.PARENT_CHAT,
                        priority = WaliNotifPriority.HIGH,
                        titleId = "Chat Ortu • $studentDisplay",
                        titleEn = "Parent Chat • $studentDisplay",
                        bodyId = "$senderDisplay: $previewId",
                        bodyEn = "$senderDisplay: $previewEn",
                        detailHintId = "Keterangan: Ketuk untuk membalas pesan orang tua $studentDisplay.",
                        detailHintEn = "Info: Tap to open parent chat for $studentDisplay and reply.",
                        timestamp = msg.createdAt,
                        studentId = msg.studentId
                    )
                )
            }

        // 1B. Harapan & Doa Orang Tua Belum Dibaca
        snapshot.parentExpectations
            .filter { exp ->
                !exp.isReadByWali &&
                    (exp.studentId in fosterStudentIds || (isAdminRole && fosterStudentIds.isEmpty()))
            }
            .sortedByDescending { it.createdAt }
            .forEach { exp ->
                val studentDisplay = exp.studentName.ifBlank { "Siswa Asuhan" }
                val focusText = ParentExpectationHelper.parseFocusList(exp.characterFocusCsv)
                    .take(2)
                    .joinToString(", ")
                    .ifBlank { "Pembinaan Karakter" }
                val snippet = exp.characterExpectation.ifBlank { exp.parentPrayerMessage }.trim()
                items.add(
                    WaliNotificationItem(
                        key = "EXPECT:${exp.id}:${exp.updatedAt}",
                        category = WaliNotifCategory.PARENT_EXPECTATION,
                        priority = WaliNotifPriority.HIGH,
                        titleId = "Harapan Orang Tua • $studentDisplay",
                        titleEn = "Parent Expectation • $studentDisplay",
                        bodyId = if (snippet.isNotBlank()) "$focusText: $snippet" else "Fokus: $focusText",
                        bodyEn = if (snippet.isNotBlank()) "$focusText: $snippet" else "Focus: $focusText",
                        detailHintId = "Keterangan: Harapan & doa orang tua menunggu dibaca dan ditindaklanjuti.",
                        detailHintEn = "Info: Parent guidance request awaiting your review.",
                        timestamp = maxOf(exp.createdAt, exp.updatedAt),
                        studentId = exp.studentId
                    )
                )
            }

        // 1C. Pesan Shift / Operan Hari Ini (URGENT diprioritaskan paling atas)
        snapshot.shiftMessages
            .filter { !it.isCompleted && DateUtils.isToday(it.followUpDate) }
            .forEach { msg ->
                val isUrgent = msg.priority.equals("URGENT", ignoreCase = true)
                val priority = if (isUrgent) WaliNotifPriority.HIGH else WaliNotifPriority.MEDIUM
                val urgentTagId = if (isUrgent) "[URGENT] " else ""
                val urgentTagEn = if (isUrgent) "[URGENT] " else ""
                items.add(
                    WaliNotificationItem(
                        key = "SHIFT:${msg.id}",
                        category = WaliNotifCategory.SHIFT_MESSAGE,
                        priority = priority,
                        titleId = "${urgentTagId}Operan Shift: ${msg.title}",
                        titleEn = "${urgentTagEn}Shift Note: ${msg.title}",
                        bodyId = "${msg.shift} • Untuk: ${msg.targetWali} • ${msg.messageContent}",
                        bodyEn = "${msg.shift} • To: ${msg.targetWali} • ${msg.messageContent}",
                        detailHintId = "Keterangan: Dikirim oleh ${msg.senderName}. Ketuk untuk lihat detail & tandai tuntas.",
                        detailHintEn = "Info: Sent by ${msg.senderName}. Tap to review and mark done.",
                        timestamp = msg.createdAt
                    )
                )
            }

        // 1D. Peringatan Haid Hari ke-15 (Indikasi Istihadhah)
        snapshot.activeHaidRecords
            .filter { it.isIstihadhahWarning }
            .forEach { haid ->
                val cls = haid.studentClass.takeIf { it.isNotBlank() }?.let { " ($it)" } ?: ""
                val dorm = haid.studentDorm.takeIf { it.isNotBlank() } ?: "Asrama Putri"
                items.add(
                    WaliNotificationItem(
                        key = "HAID15:${haid.id}:${haid.durationDays}",
                        category = WaliNotifCategory.HAID_ISTIHADHAH,
                        priority = WaliNotifPriority.HIGH,
                        titleId = "Haid Hari ke-${haid.durationDays} • ${haid.studentName}$cls",
                        titleEn = "Day ${haid.durationDays} Menstruation • ${haid.studentName}$cls",
                        bodyId = "$dorm • Mencapai batas 15 hari haid (indikasi Istihadhah). Segera cek kondisi & konfirmasi suci.",
                        bodyEn = "$dorm • Reached the 15-day threshold (possible Istihadhah). Please check and follow up.",
                        detailHintId = "Keterangan: Besok hari ke-16 otomatis masuk Daftar Suci. Ketuk untuk buka Daftar Haid.",
                        detailHintEn = "Info: Automatically moves to Pure list on Day 16. Tap to open Haid List.",
                        timestamp = maxOf(haid.updatedAt, haid.startDate),
                        studentId = haid.studentId
                    )
                )
            }

        // 1E. Info-Info Penting Belum Dibaca
        snapshot.infoPentingPosts
            .filter { !it.isDeleted && it.createdAt > snapshot.lastInfoPentingReadAt }
            .sortedByDescending { it.createdAt }
            .forEach { post ->
                val headline = post.title.ifBlank { post.content.take(48) }.ifBlank { "Siaran Baru" }
                val excerpt = post.content.ifBlank { "Lampiran media / tautan resmi" }
                items.add(
                    WaliNotificationItem(
                        key = "INFO:${post.id}",
                        category = WaliNotifCategory.INFO_PENTING,
                        priority = WaliNotifPriority.HIGH,
                        titleId = "Info Penting [${post.category}]: $headline",
                        titleEn = "Important Info [${post.category}]: $headline",
                        bodyId = "${post.authorDisplayName} • $excerpt",
                        bodyEn = "${post.authorDisplayName} • $excerpt",
                        detailHintId = "Keterangan: Pengumuman resmi saluran pusat belum dibaca. Ketuk untuk membaca lengkap.",
                        detailHintEn = "Info: Unread central channel broadcast. Tap to read full post.",
                        timestamp = post.createdAt
                    )
                )
            }

        // 1F. Rencana Berobat Aktif & Jadwal Kontrol Kembali
        snapshot.pendingControls.forEach { rec ->
            val ctrlTs = rec.controlDate ?: rec.treatmentDate ?: rec.planDate
            val dateLabel = DateUtils.getRelativeDateLabel(ctrlTs)
            items.add(
                WaliNotificationItem(
                    key = "MED_CTRL:${rec.id}:$ctrlTs",
                    category = WaliNotifCategory.MEDICAL_URGENT,
                    priority = WaliNotifPriority.HIGH,
                    titleId = "Jadwal Kontrol • ${rec.studentName}",
                    titleEn = "Follow-up Checkup • ${rec.studentName}",
                    bodyId = "${rec.faskes} ($dateLabel)${rec.diagnosis.takeIf { it.isNotBlank() }?.let { " • Diagnosa: $it" } ?: ""}",
                    bodyEn = "${rec.faskes} ($dateLabel)${rec.diagnosis.takeIf { it.isNotBlank() }?.let { " • Diagnosis: $it" } ?: ""}",
                    detailHintId = "Keterangan: Pastikan anak asuh sarapan & bawa identitas/BPJS sebelum berangkat kontrol.",
                    detailHintEn = "Info: Ensure student has breakfast and carries ID/BPJS before departure.",
                    timestamp = ctrlTs,
                    studentId = rec.studentId
                )
            )
        }

        snapshot.activePlans.forEach { rec ->
            val isToday = DateUtils.isToday(rec.planDate)
            val dateText = DateUtils.getRelativeDateLabel(rec.planDate)
            val timeSuffix = rec.departureTime.takeIf { it.isNotBlank() }?.let { " pukul $it WIB" } ?: ""
            items.add(
                WaliNotificationItem(
                    key = "MED_PLAN:${rec.id}:${rec.status}",
                    category = WaliNotifCategory.MEDICAL_URGENT,
                    priority = if (isToday) WaliNotifPriority.HIGH else WaliNotifPriority.MEDIUM,
                    titleId = if (isToday) "Berobat Hari Ini • ${rec.studentName}" else "Rencana Berobat • ${rec.studentName}",
                    titleEn = if (isToday) "Medical Today • ${rec.studentName}" else "Medical Plan • ${rec.studentName}",
                    bodyId = "${rec.faskes} ($dateText$timeSuffix) • Keluhan: ${rec.complaint.ifBlank { "-" }}",
                    bodyEn = "${rec.faskes} ($dateText$timeSuffix) • Complaint: ${rec.complaint.ifBlank { "-" }}",
                    detailHintId = "Keterangan: Status ${rec.status}. Ketuk untuk buka halaman Rencana Berobat.",
                    detailHintEn = "Info: Status ${rec.status}. Tap to open Treatment Plan screen.",
                    timestamp = rec.planDate,
                    studentId = rec.studentId
                )
            )
        }

        // ============================================================
        // 2. PRIORITAS MENENGAH (MEDIUM)
        // ============================================================

        // 2A. Jadwal Kunjungan Orang Tua (Hari-H / H-1 / Konfirmasi Baru / Tukar Sesi)
        val todayStart = VisitHelper.normalizeDayStart(now)
        val tomorrowStart = todayStart + 86_400_000L
        snapshot.visitSessions
            .filter { it.isActive && it.publishedToWali }
            .forEach { session ->
                val dates = session.getVisitDatesList()
                val isTodayVisit = dates.any { VisitHelper.normalizeDayStart(it) == todayStart }
                val isTomorrowVisit = dates.any { VisitHelper.normalizeDayStart(it) == tomorrowStart }
                if (isTodayVisit || isTomorrowVisit || session.updatedNoticeAfterParentLaunch) {
                    val whenLabelId = when {
                        isTodayVisit -> "Hari Ini"
                        isTomorrowVisit -> "Besok (H-1)"
                        else -> "Perubahan Jadwal"
                    }
                    val whenLabelEn = when {
                        isTodayVisit -> "Today"
                        isTomorrowVisit -> "Tomorrow (D-1)"
                        else -> "Schedule Updated"
                    }
                    val districts = session.getDistrictsList().take(3).joinToString(", ").ifBlank { "Semua Kecamatan" }
                    items.add(
                        WaliNotificationItem(
                            key = "VISIT_SESS:${session.id}:$todayStart:${session.updatedNoticeAfterParentLaunch}",
                            category = WaliNotifCategory.VISIT_SCHEDULE,
                            priority = WaliNotifPriority.MEDIUM,
                            titleId = "Kunjungan $whenLabelId • ${session.title}",
                            titleEn = "Visit $whenLabelEn • ${session.title}",
                            bodyId = "${session.displayTimeRange()} • Kecamatan: $districts",
                            bodyEn = "${session.displayTimeRange()} • Districts: $districts",
                            detailHintId = "Keterangan: Ketuk untuk membuka Jadwal Kunjungan & Daftar Hadir orang tua.",
                            detailHintEn = "Info: Tap to open Parent Visit Schedule & Attendance list.",
                            timestamp = maxOf(session.updatedAt, session.createdAt)
                        )
                    )
                }
            }

        val activeVisitSessionIds = snapshot.visitSessions
            .filter { it.isActive && it.publishedToWali }
            .mapTo(HashSet()) { it.id }

        snapshot.visitConfirmations
            .filter { conf ->
                conf.sessionId in activeVisitSessionIds &&
                    (conf.studentId in fosterStudentIds || isAdminRole || fosterStudentIds.isEmpty())
            }
            .sortedByDescending { it.confirmedAt }
            .take(10)
            .forEach { conf ->
                val visitor = conf.visitorName.ifBlank { conf.visitorRelation }
                val statusId = if (conf.isHadir) "Akan Hadir" else "Berhalangan"
                val statusEn = if (conf.isHadir) "Attending" else "Unable to Attend"
                items.add(
                    WaliNotificationItem(
                        key = "VISIT_CONF:${conf.id}:${conf.attendanceStatus}:${conf.updatedAt}",
                        category = WaliNotifCategory.VISIT_SCHEDULE,
                        priority = WaliNotifPriority.MEDIUM,
                        titleId = "Konfirmasi Kunjungan ($statusId) • ${conf.studentName}",
                        titleEn = "Visit RSVP ($statusEn) • ${conf.studentName}",
                        bodyId = "${conf.sessionTitle.ifBlank { "Sesi Kunjungan" }} • Pengunjung: $visitor",
                        bodyEn = "${conf.sessionTitle.ifBlank { "Visit Session" }} • Visitor: $visitor",
                        detailHintId = "Keterangan: Orang tua telah mengisi konfirmasi kehadiran kunjungan.",
                        detailHintEn = "Info: Parent has submitted visit attendance confirmation.",
                        timestamp = maxOf(conf.updatedAt, conf.confirmedAt),
                        studentId = conf.studentId
                    )
                )
            }

        snapshot.visitSessionSwaps
            .filter { it.toSessionId in activeVisitSessionIds || it.fromSessionId in activeVisitSessionIds }
            .sortedByDescending { it.createdAt }
            .take(5)
            .forEach { swap ->
                items.add(
                    WaliNotificationItem(
                        key = "VISIT_SWAP:${swap.id}",
                        category = WaliNotifCategory.VISIT_SCHEDULE,
                        priority = WaliNotifPriority.MEDIUM,
                        titleId = "Tukar Sesi Kunjungan • ${swap.studentName}",
                        titleEn = "Visit Session Swap • ${swap.studentName}",
                        bodyId = "${swap.fromSessionTitle} -> ${swap.toSessionTitle}${swap.reason.takeIf { it.isNotBlank() }?.let { " (${it})" } ?: ""}",
                        bodyEn = "${swap.fromSessionTitle} -> ${swap.toSessionTitle}${swap.reason.takeIf { it.isNotBlank() }?.let { " (${it})" } ?: ""}",
                        detailHintId = "Keterangan: Dicatat oleh ${swap.swappedByName}. Ketuk untuk lihat detail kunjungan.",
                        detailHintEn = "Info: Logged by ${swap.swappedByName}. Tap to open visit details.",
                        timestamp = swap.createdAt,
                        studentId = swap.studentId
                    )
                )
            }

        // 2A-2. Agenda Kalender Sekolah & Asrama (Hari Ini s.d. 7 Hari ke Depan)
        SchoolCalendarHelper.upcomingAgendaNotes(
            notes = snapshot.schoolCalendarNotes,
            nowMillis = now,
            daysAhead = 7
        ).forEach { note ->
            val daysAway = SchoolCalendarHelper.daysFromToday(note, now) ?: return@forEach
            val bucket = when (daysAway) {
                0 -> "TODAY"
                1 -> "TMRW"
                else -> "UPCOMING"
            }
            val priority = when (daysAway) {
                0 -> WaliNotifPriority.HIGH
                1 -> WaliNotifPriority.MEDIUM
                else -> WaliNotifPriority.NORMAL
            }
            val catId = SchoolCalendarHelper.categoryLabel(note.category, isEn = false)
            val catEn = SchoolCalendarHelper.categoryLabel(note.category, isEn = true)
            val dateId = SchoolCalendarHelper.shortDateDisplay(note, isEn = false)
            val dateEn = SchoolCalendarHelper.shortDateDisplay(note, isEn = true)
            val titlePrefixId = when (daysAway) {
                0 -> "Agenda Hari Ini"
                1 -> "Besok (H-1)"
                else -> "Agenda $daysAway hari lagi"
            }
            val titlePrefixEn = when (daysAway) {
                0 -> "Agenda Today"
                1 -> "Tomorrow (D-1)"
                else -> "Agenda in $daysAway days"
            }
            val descClean = note.description.trim()
            val bodyId = buildString {
                append("$catId ($dateId)")
                if (descClean.isNotBlank()) append(" • $descClean")
            }
            val bodyEn = buildString {
                append("$catEn ($dateEn)")
                if (descClean.isNotBlank()) append(" • $descClean")
            }
            val authorDisplay = note.authorName.trim().ifBlank { "Wali Asuh" }
            val noteTs = SchoolCalendarHelper.resolveNoteDayStartMillis(note) ?: note.updatedAt
            items.add(
                WaliNotificationItem(
                    key = "CAL_AGENDA:${note.id}:${note.dateKey}:${note.updatedAt}:$bucket",
                    category = WaliNotifCategory.SCHOOL_AGENDA,
                    priority = priority,
                    titleId = "$titlePrefixId • ${note.title.trim()}",
                    titleEn = "$titlePrefixEn • ${note.title.trim()}",
                    bodyId = bodyId,
                    bodyEn = bodyEn,
                    detailHintId = "Dicatat oleh $authorDisplay. Ketuk untuk membuka Kalender Sekolah.",
                    detailHintEn = "Added by $authorDisplay. Tap to open School Calendar.",
                    timestamp = noteTs
                )
            )
        }

        // 2A2. Asesmen Awal Siswa dari Portal Orang Tua
        snapshot.baselineAssessments
            .filter { it.status.equals(StudentBaselineAssessmentHelper.STATUS_SUBMITTED, ignoreCase = true) }
            .forEach { assessment ->
                val student = snapshot.students.firstOrNull { it.id == assessment.studentId }
                if (student != null) {
                    val isRiskUnset = assessment.h04RiskLevel.isBlank()
                    val isRedRisk = assessment.h04RiskLevel.equals(StudentBaselineAssessmentHelper.RISK_RED, true)
                    val priority = if (isRiskUnset || isRedRisk) WaliNotifPriority.HIGH else WaliNotifPriority.MEDIUM
                    val completion = StudentBaselineAssessmentHelper.computeCompletion(
                        assessment = assessment,
                        isFemale = StudentBaselineAssessmentHelper.isFemale(student)
                    )
                    val filler = assessment.filledByName.trim().ifBlank { "Orang Tua" }
                    val riskTextId = if (isRiskUnset) {
                        "Perlu evaluasi risiko awal (H04) Wali Asuh"
                    } else {
                        "Risiko H04: ${StudentBaselineAssessmentHelper.riskLabel(assessment.h04RiskLevel, false)}"
                    }
                    val riskTextEn = if (isRiskUnset) {
                        "Pending caregiver risk evaluation (H04)"
                    } else {
                        "H04 Risk: ${StudentBaselineAssessmentHelper.riskLabel(assessment.h04RiskLevel, true)}"
                    }
                    val criticalFlags = buildList {
                        if (assessment.c03Allergies.isNotBlank()) add("Alergi")
                        if (assessment.c04RoutineMeds.isNotBlank()) add("Obat rutin")
                        if (assessment.e02EmotionTriggerAndSoothing.isNotBlank()) add("Trigger emosi")
                    }
                    val flagSuffix = if (criticalFlags.isNotEmpty()) " • Catatan: ${criticalFlags.joinToString(", ")}" else ""
                    items.add(
                        WaliNotificationItem(
                            key = "BASELINE:${assessment.studentId}:${assessment.updatedAt}",
                            category = WaliNotifCategory.BASELINE_ASSESSMENT,
                            priority = priority,
                            titleId = "Asesmen Awal Masuk • ${student.name}",
                            titleEn = "Baseline Assessment • ${student.name}",
                            bodyId = "Diisi $filler (${completion.percent}% lengkap)$flagSuffix • $riskTextId",
                            bodyEn = "Submitted by $filler (${completion.percent}% complete)$flagSuffix • $riskTextEn",
                            detailHintId = "Ketuk untuk membuka profil siswa dan meninjau instrumen A–H serta H04.",
                            detailHintEn = "Tap to open student profile and review sections A–H & H04.",
                            timestamp = assessment.updatedAt,
                            studentId = student.id
                        )
                    )
                }
            }

        // 2B. Penyematan Tugas Hari Ini & Draf Serah Terima Shift
        val todayMonthKey = WaliScheduleHelper.currentMonthKey(now)
        val todayDay = WaliScheduleHelper.currentDayOfMonth(now)
        snapshot.schoolScheduleEntries
            .filter { it.monthKey == todayMonthKey && WaliScheduleHelper.matchesWaliEntry(it, snapshot.username, snapshot.waliName) }
            .forEach { entry ->
                val pinsToday: List<PinnedTaskItem> = WaliScheduleHelper.parseDayPins(entry.dayPinsJson)[todayDay].orEmpty()
                pinsToday.forEach { pin ->
                    val isFaskes = pin.category.equals(WaliScheduleHelper.PIN_FASKES, ignoreCase = true)
                    items.add(
                        WaliNotificationItem(
                            key = "PIN_TASK:${entry.id}:$todayMonthKey:$todayDay:${pin.label}",
                            category = WaliNotifCategory.TASK_PIN_HANDOVER,
                            priority = if (isFaskes) WaliNotifPriority.HIGH else WaliNotifPriority.MEDIUM,
                            titleId = "Tugas Disematkan Hari Ini: ${pin.label}",
                            titleEn = "Pinned Task Today: ${pin.label}",
                            bodyId = buildString {
                                append(if (isFaskes) "Kategori: Jaga Faskes / RS" else "Kategori: Tugas Khusus Asrama")
                                if (pin.note.isNotBlank()) append(" • Catatan: ${pin.note}")
                            },
                            bodyEn = buildString {
                                append(if (isFaskes) "Category: Health Facility Duty" else "Category: Special Dorm Duty")
                                if (pin.note.isNotBlank()) append(" • Note: ${pin.note}")
                            },
                            detailHintId = "Keterangan: Tugas ini disematkan pada jadwal piket Anda hari ini.",
                            detailHintEn = "Info: This task is pinned to your duty roster today.",
                            timestamp = entry.updatedAt
                        )
                    )
                }
            }

        snapshot.shiftHandovers
            .filter { it.status.equals(ShiftHandoverHelper.STATUS_DRAFT, ignoreCase = true) }
            .sortedByDescending { it.updatedAt }
            .forEach { report ->
                items.add(
                    WaliNotificationItem(
                        key = "HANDOVER_DRAFT:${report.id}:${report.updatedAt}",
                        category = WaliNotifCategory.TASK_PIN_HANDOVER,
                        priority = WaliNotifPriority.MEDIUM,
                        titleId = "Draf Serah Terima Shift Belum Diselesaikan",
                        titleEn = "Pending Shift Handover Draft",
                        bodyId = "${report.handoverType} • Dibuat oleh ${report.authorName.ifBlank { "Wali Asuh" }}",
                        bodyEn = "${report.handoverType} • Created by ${report.authorName.ifBlank { "Caregiver" }}",
                        detailHintId = "Keterangan: Ketuk untuk melengkapi dan memfinalisasi berita acara serah terima.",
                        detailHintEn = "Info: Tap to review and finalize the shift handover report.",
                        timestamp = maxOf(report.updatedAt, report.createdAt)
                    )
                )
            }

        // 2C. Tindak Lanjut Konseling (Berstatus Perlu Dipantau)
        snapshot.konselingRecords
            .filter { rec ->
                !KonselingHelper.isCompleted(rec.status) &&
                    snapshot.userRole == UserRole.WALI &&
                    KonselingHelper.canWaliViewRecord(rec, snapshot.username, snapshot.waliName, snapshot.students)
            }
            .sortedByDescending { it.updatedAt }
            .forEach { rec ->
                val isHigh = KonselingHelper.isHighPriority(rec.urgencyLevel)
                val followUpSuffix = rec.followUpDate?.let { " • Target: ${DateUtils.getRelativeDateLabel(it)}" } ?: ""
                items.add(
                    WaliNotificationItem(
                        key = "KONSELING:${rec.id}:${rec.updatedAt}",
                        category = WaliNotifCategory.KONSELING_FOLLOWUP,
                        priority = if (isHigh) WaliNotifPriority.HIGH else WaliNotifPriority.MEDIUM,
                        titleId = "Pantau Konseling • ${rec.studentName}",
                        titleEn = "Counseling Follow-up • ${rec.studentName}",
                        bodyId = "${rec.title.ifBlank { rec.topic }} (${rec.urgencyLevel})$followUpSuffix",
                        bodyEn = "${rec.title.ifBlank { rec.topic }} (${rec.urgencyLevel})$followUpSuffix",
                        detailHintId = "Keterangan: ${rec.followUpPlan.ifBlank { "Memerlukan pemantauan lanjutan wali asuh." }}",
                        detailHintEn = "Info: ${rec.followUpPlan.ifBlank { "Requires caregiver follow-up monitoring." }}",
                        timestamp = maxOf(rec.updatedAt, rec.sessionDate),
                        studentId = rec.studentId
                    )
                )
            }

        // 2D. Log Penghapusan Riwayat Siswa
        snapshot.deletionLogs
            .take(15)
            .forEach { log ->
                val catLabel = when (log.category.uppercase(Locale.ROOT)) {
                    DeletionLog.CATEGORY_MENGAJI -> "Mengaji"
                    DeletionLog.CATEGORY_PUASA -> "Puasa"
                    DeletionLog.CATEGORY_SHOLAT -> "Absen Sholat"
                    else -> "Berobat"
                }
                val isLogRead = log.id in snapshot.seenDeletionLogIds
                items.add(
                    WaliNotificationItem(
                        key = "DEL:${log.id}",
                        category = WaliNotifCategory.DELETION_LOG,
                        priority = WaliNotifPriority.MEDIUM,
                        titleId = "Riwayat $catLabel Dihapus • ${log.studentName}",
                        titleEn = "$catLabel History Deleted • ${log.studentName}",
                        bodyId = listOfNotNull(
                            log.deletedSummary.takeIf { it.isNotBlank() },
                            "Oleh: ${log.deletedBy}"
                        ).joinToString(" • "),
                        bodyEn = listOfNotNull(
                            log.deletedSummary.takeIf { it.isNotBlank() },
                            "By: ${log.deletedBy}"
                        ).joinToString(" • "),
                        detailHintId = "Keterangan: Log audit transparansi penghapusan data siswa.",
                        detailHintEn = "Info: Transparency audit log for deleted student history.",
                        timestamp = log.createdAt,
                        studentId = log.studentId,
                        isRead = isLogRead
                    )
                )
            }

        // 1G / 2E. SLA & Kasus Pelanggaran Aktif (Sedang ≤48j / Berat ≤24j) + Ambang Poin Siswa
        val activeViolations = snapshot.pelanggaranRecords.filter { !it.isDeleted }
        activeViolations
            .filter { rec ->
                val cat = PedomanRiskCategory.fromCode(rec.riskCategory)
                rec.followUpStatus != PelanggaranHelper.STATUS_SELESAI &&
                    cat != PedomanRiskCategory.RINGAN &&
                    !cat.isReward
            }
            .sortedWith(
                compareByDescending<PelanggaranRecord> { PelanggaranHelper.isSlaOverdue(it, now) }
                    .thenBy { it.slaDeadlineAt.takeIf { d -> d > 0L } ?: Long.MAX_VALUE }
            )
            .take(15)
            .forEach { rec ->
                val cat = PedomanRiskCategory.fromCode(rec.riskCategory)
                val isOverdue = PelanggaranHelper.isSlaOverdue(rec, now)
                val isSensitive = PelanggaranHelper.isRecordConfidential(rec)
                val maskedTitleId = if (isSensitive) {
                    "Kasus Sensitif Terproteksi (${rec.ruleCode})"
                } else {
                    "${rec.studentName} • ${rec.ruleCode} (${cat.labelId})"
                }
                val maskedTitleEn = if (isSensitive) {
                    "Protected Sensitive Case (${rec.ruleCode})"
                } else {
                    "${rec.studentName} • ${rec.ruleCode} (${cat.labelEn})"
                }
                val countdownId = PelanggaranHelper.formatSlaCountdown(rec, now, isEn = false)
                val countdownEn = PelanggaranHelper.formatSlaCountdown(rec, now, isEn = true)
                val maskedBodyId = if (isSensitive) {
                    "Kasus Sensitif Terproteksi (Buka aplikasi) • $countdownId"
                } else {
                    "${rec.title.ifBlank { cat.labelId }} • ${rec.points} poin • $countdownId"
                }
                val maskedBodyEn = if (isSensitive) {
                    "Protected Sensitive Case (Open app) • $countdownEn"
                } else {
                    "${rec.title.ifBlank { cat.labelEn }} • ${rec.points} pts • $countdownEn"
                }
                items.add(
                    WaliNotificationItem(
                        key = "PELANGGARAN:${rec.id}:${rec.updatedAt}:${if (isOverdue) "LATE" else "OPEN"}",
                        category = WaliNotifCategory.PELANGGARAN_SLA,
                        priority = if (cat == PedomanRiskCategory.BERAT || isOverdue) WaliNotifPriority.HIGH else WaliNotifPriority.MEDIUM,
                        titleId = if (isOverdue) "SLA Terlewat: $maskedTitleId" else "Tindak Lanjut: $maskedTitleId",
                        titleEn = if (isOverdue) "SLA Overdue: $maskedTitleEn" else "Follow-up: $maskedTitleEn",
                        bodyId = maskedBodyId,
                        bodyEn = maskedBodyEn,
                        detailHintId = if (isSensitive) {
                            "Keterangan: Detail dilindungi. Ketuk untuk membuka di aplikasi."
                        } else {
                            "Keterangan: ${cat.slaLabelId}. Ketuk untuk membuka Tindak Lanjut Pelanggaran."
                        },
                        detailHintEn = if (isSensitive) {
                            "Info: Details protected. Tap to open inside the app."
                        } else {
                            "Info: ${cat.slaLabelEn}. Tap to open Violation Follow-up."
                        },
                        timestamp = maxOf(rec.updatedAt, rec.incidentDate),
                        studentId = rec.studentId
                    )
                )
            }

        snapshot.students.forEach { st ->
            val stSummary = PelanggaranHelper.computeStudentSummary(activeViolations, st, now)
            val summary = stSummary.thresholdBand
            val stRecs = PelanggaranHelper.recordsForStudent(activeViolations, st).filter { !PelanggaranHelper.isRewardRecord(it) }
            val totalPts = stSummary.totalPoints
            val hasConfidentialOnly = stRecs.any { PelanggaranHelper.isRecordConfidential(it) }
            if ((totalPts >= 20 || stSummary.hasBeratOrEscalated) && stSummary.openCasesCount > 0) {
                val latestTs = stRecs.maxOfOrNull { maxOf(it.updatedAt, it.incidentDate) } ?: now
                items.add(
                    WaliNotificationItem(
                        key = "PELANGGARAN_STAGE:${st.id}:${summary.code}:$totalPts",
                        category = WaliNotifCategory.PELANGGARAN_SLA,
                        priority = if (totalPts >= 50 || stSummary.hasBeratOrEscalated) WaliNotifPriority.HIGH else WaliNotifPriority.MEDIUM,
                        titleId = if (hasConfidentialOnly) {
                            "Ambang Pembinaan Siswa (${summary.pointRangeLabel})"
                        } else {
                            "${st.name}: $totalPts Poin (${summary.titleId})"
                        },
                        titleEn = if (hasConfidentialOnly) {
                            "Student Threshold Alert (${summary.pointRangeLabel})"
                        } else {
                            "${st.name}: $totalPts Pts (${summary.titleEn})"
                        },
                        bodyId = if (hasConfidentialOnly) {
                            "Kasus Sensitif Terproteksi (Buka aplikasi untuk melihat detail tindak lanjut)."
                        } else {
                            summary.guidanceId
                        },
                        bodyEn = if (hasConfidentialOnly) {
                            "Protected Sensitive Case (Open app to inspect follow-up details)."
                        } else {
                            summary.guidanceEn
                        },
                        detailHintId = "Ketuk untuk melihat Rekam Pelanggaran anak & langkah pembinaan.",
                        detailHintEn = "Tap to open student violation history & coaching steps.",
                        timestamp = latestTs,
                        studentId = st.id
                    )
                )
            }
        }

        // ============================================================
        // 3. PRIORITAS RUTIN / OPSIONAL (NORMAL)
        // ============================================================

        // 3A. Sesi Puasa Sunnah Aktif Hari Ini
        snapshot.fastingSessions
            .filter { it.isActive && DateUtils.isToday(it.sessionDate) }
            .forEach { session ->
                items.add(
                    WaliNotificationItem(
                        key = "PUASA:${session.id}:${session.updatedAt}",
                        category = WaliNotifCategory.FASTING_SESSION,
                        priority = WaliNotifPriority.NORMAL,
                        titleId = "Sesi Puasa Hari Ini: ${session.title}",
                        titleEn = "Fasting Session Today: ${session.title}",
                        bodyId = session.description.ifBlank { "Jangan lupa isi checklist sahur & berbuka anak asuh." },
                        bodyEn = session.description.ifBlank { "Remember to record sahur & iftar attendance." },
                        detailHintId = "Keterangan: Ketuk untuk langsung membuka Checklist Puasa hari ini.",
                        detailHintEn = "Info: Tap to open today's Fasting Checklist.",
                        timestamp = maxOf(session.updatedAt, session.sessionDate)
                    )
                )
            }

        // 3B. Pengingat Absen Sholat Berjamaah Aktif (bila belum ada absensi tercatat)
        val muslimStudentsCount = snapshot.students.count { !StudentReligionHelper.isNonMuslimWorship(it) }
        if (muslimStudentsCount > 0) {
            val calNow = Calendar.getInstance().apply { timeInMillis = now }
            val activeWaktu = SholatHelper.detectActiveWaktu(calNow)
            val todayKey = SholatHelper.todayDateKey(now)
            val activeCount = snapshot.sholatRecords.count {
                it.dateKey == todayKey && it.waktu.equals(activeWaktu.code, ignoreCase = true)
            }
            if (activeCount == 0) {
                val windowText = String.format(Locale.US, "%02d:00-%02d:00", activeWaktu.startHour, activeWaktu.endHour)
                items.add(
                    WaliNotificationItem(
                        key = "SHOLAT:$todayKey:${activeWaktu.code}",
                        category = WaliNotifCategory.SHOLAT_REMINDER,
                        priority = WaliNotifPriority.NORMAL,
                        titleId = "Pengingat Absen ${activeWaktu.labelId}",
                        titleEn = "${activeWaktu.labelEn} Attendance Reminder",
                        bodyId = "Belum ada absensi ${activeWaktu.labelId} ($windowText) hari ini untuk $muslimStudentsCount santri.",
                        bodyEn = "No ${activeWaktu.labelEn} attendance ($windowText) logged yet today for $muslimStudentsCount students.",
                        detailHintId = "Keterangan: Ketuk untuk buka Absen Sholat & scan kartu santri.",
                        detailHintEn = "Info: Tap to open Prayer Attendance & scan student cards.",
                        timestamp = now
                    )
                )
            }
        }

        return items
    }

    suspend fun fromRoomSnapshot(
        context: Context,
        repository: HealthRepository,
        schoolId: String,
        schoolShortName: String,
        username: String,
        waliName: String,
        userRole: UserRole = UserRole.WALI,
        nowMillis: Long = System.currentTimeMillis()
    ): WaliNotificationSnapshot {
        val cleanSchool = schoolId.trim().ifBlank { "SRT1-KDR" }
        val schoolUpper = cleanSchool.uppercase(Locale.ROOT)
        val students = repository.getStudentsBySchoolList(cleanSchool)
        val validStudentIds = students.mapTo(HashSet()) { it.id }

        val allRecords = repository.getAllRecordsList()
        val activePlans = allRecords.filter { rec ->
            rec.studentId in validStudentIds &&
                (rec.status.equals("PLANNED", ignoreCase = true) ||
                    rec.status.equals("DEPARTED", ignoreCase = true))
        }.sortedBy { it.planDate }

        val pendingControls = allRecords.filter { rec ->
            rec.studentId in validStudentIds &&
                rec.needsControl &&
                !rec.isControlCompleted
        }.sortedBy { it.controlDate ?: it.planDate }

        val notifPrefs = context.getSharedPreferences("waliasuh_notif_prefs", Context.MODE_PRIVATE)
        val lastInfoReadAt = notifPrefs.getLong("info_penting_last_read_at", 0L)
        val actorToken = username.trim().lowercase(Locale.ROOT).takeIf { it.isNotBlank() }
            ?: waliName.trim().lowercase(Locale.ROOT).replace(Regex("[^a-z0-9]"), "_").ifBlank { "wali" }
        val seenDelKey = "seen_deletion_log_ids_${schoolUpper}_$actorToken"
        val seenDeletionIds = notifPrefs.getString(seenDelKey, "").orEmpty()
            .split(",")
            .mapNotNull { it.trim().toLongOrNull() }
            .toSet()

        return WaliNotificationSnapshot(
            schoolId = cleanSchool,
            schoolShortName = schoolShortName,
            userRole = userRole,
            username = username,
            waliName = waliName,
            students = students,
            activePlans = activePlans,
            pendingControls = pendingControls,
            shiftMessages = repository.getShiftMessagesBySchoolList(cleanSchool),
            activeHaidRecords = repository.getHaidRecordsBySchoolList(cleanSchool).filter { it.isActive },
            infoPentingPosts = repository.getAllInfoPentingPostsIncludingDeletedList().filter { !it.isDeleted },
            lastInfoPentingReadAt = lastInfoReadAt,
            parentMessages = repository.getParentMessagesBySchoolList(cleanSchool),
            parentExpectations = repository.getParentExpectationsBySchoolList(cleanSchool),
            visitSessions = repository.getVisitSessionsBySchoolList(cleanSchool),
            visitConfirmations = repository.getVisitConfirmationsBySchoolList(cleanSchool),
            visitSessionSwaps = repository.getVisitSessionSwapsBySchoolList(cleanSchool),
            schoolScheduleEntries = repository.getWaliScheduleEntriesBySchoolList(cleanSchool),
            shiftHandovers = repository.getShiftHandoversBySchoolList(cleanSchool).filter { !it.isDeleted },
            konselingRecords = repository.getKonselingRecordsBySchoolList(cleanSchool),
            deletionLogs = repository.getDeletionLogsBySchoolList(cleanSchool),
            seenDeletionLogIds = seenDeletionIds,
            fastingSessions = repository.getFastingSessionsBySchoolList(cleanSchool),
            sholatRecords = repository.getSholatRecordsBySchoolList(cleanSchool),
            pelanggaranRecords = repository.getPelanggaranRecordsBySchoolList(cleanSchool),
            schoolCalendarNotes = repository.getSchoolCalendarNotesBySchoolList(cleanSchool),
            nowMillis = nowMillis
        )
    }

    private fun loadStringSet(raw: String?): Set<String> {
        if (raw.isNullOrBlank()) return emptySet()
        return try {
            val arr = JSONArray(raw)
            val result = LinkedHashSet<String>(arr.length())
            for (i in 0 until arr.length()) {
                val value = arr.optString(i, "").trim()
                if (value.isNotBlank()) result.add(value)
            }
            result
        } catch (err: Exception) {
            Log.w(TAG, "Failed parsing wali notif keys: ${err.message}")
            emptySet()
        }
    }

    private fun saveStringSet(
        prefs: android.content.SharedPreferences,
        key: String,
        values: Set<String>
    ) {
        val trimmed = if (values.size > MAX_STORED_KEYS) {
            values.toList().takeLast(MAX_STORED_KEYS)
        } else {
            values.toList()
        }
        val arr = JSONArray()
        trimmed.forEach { arr.put(it) }
        prefs.edit().putString(key, arr.toString()).apply()
    }
}
