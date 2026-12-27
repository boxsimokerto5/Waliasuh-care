package com.example.ui

import android.app.Application
import android.content.Context
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.model.ActivityAttendanceHelper
import com.example.data.model.ActivityAttendanceRecord
import com.example.data.model.ActivityAttendanceStatus
import com.example.data.model.ActivityCategory
import com.example.data.model.ActivityTargetScope
import com.example.data.model.BibleBookmark
import com.example.data.model.BibleCatalog
import com.example.data.model.BibleNote
import com.example.data.model.CamScanHelper
import com.example.data.model.CamScanRecord
import com.example.data.model.ChecklistHelper
import com.example.data.model.ChecklistRecord
import com.example.data.model.ChecklistSession
import com.example.data.model.ChecklistStudentRow
import com.example.data.model.ChildStudent
import com.example.data.model.ChristianWorshipHelper
import com.example.data.model.ChristianWorshipLocalSave
import com.example.data.model.ChristianWorshipRecord
import com.example.data.model.DashboardBannerConfig
import com.example.data.model.StudentReligionHelper
import com.example.data.model.DashboardBannerItem
import com.example.data.model.DashboardIconKey
import com.example.data.model.DeletionLog
import com.example.data.model.FastingJenjangHelper
import com.example.data.model.FastingRecord
import com.example.data.model.FastingSession
import com.example.data.model.HaidRecord
import com.example.data.model.HinduScriptureBookmark
import com.example.data.model.HinduScriptureNote
import com.example.data.model.HinduWorshipHelper
import com.example.data.model.HinduWorshipLocalSave
import com.example.data.model.HinduWorshipRecord
import com.example.data.model.InfoPentingComment
import com.example.data.model.InfoPentingHelper
import com.example.data.model.InfoPentingPost
import com.example.data.model.InfoPentingReaction
import com.example.data.model.KesepakatanBab
import com.example.data.model.KesepakatanBersamaHelper
import com.example.data.model.KesepakatanCategory
import com.example.data.model.KesepakatanClause
import com.example.data.model.KesepakatanClausePoint
import com.example.data.model.KonselingHelper
import com.example.data.model.KonselingLog
import com.example.data.model.KonselingRecord
import com.example.data.model.MedicalRecord
import com.example.data.model.MengajiHelper
import com.example.data.model.MengajiRecord
import com.example.data.model.ChatMediaLocalSave
import com.example.data.model.ParentAccessLink
import com.example.data.model.ParentExpectation
import com.example.data.model.ParentExpectationHelper
import com.example.data.model.ParentMessage
import com.example.data.model.ParentMessageHelper
import com.example.data.model.PedomanPelanggaranCatalog
import com.example.data.model.PedomanRiskCategory
import com.example.data.model.PelanggaranHelper
import com.example.data.model.PelanggaranLog
import com.example.data.model.PelanggaranRecord
import com.example.data.model.PelanggaranRule
import com.example.data.model.PelanggaranRuleSpec
import com.example.data.model.SchoolProfile
import com.example.data.model.SchoolRegistration
import com.example.data.model.SchoolCalendarHelper
import com.example.data.model.SchoolCalendarNote
import com.example.data.model.JournalImageAttachment
import com.example.data.model.SharedJournalHelper
import com.example.data.model.SharedJournalNote
import com.example.data.model.ShiftHandoverHelper
import com.example.data.model.ShiftHandoverPayload
import com.example.data.model.ShiftHandoverReport
import com.example.data.model.ShiftMessage
import com.example.data.model.SholatDisciplineTag
import com.example.data.model.SholatHelper
import com.example.data.model.SholatRecord
import com.example.data.model.SholatStatus
import com.example.data.model.SholatWaktu
import com.example.data.model.TabunganHelper
import com.example.data.model.TabunganLog
import com.example.data.model.TabunganTransaction
import com.example.data.model.IncomingTandemRequestBundle
import com.example.data.model.TandemWaliHelper
import com.example.data.model.UploadedBannerMedia
import com.example.data.model.VisitConfirmation
import com.example.data.model.VisitHelper
import com.example.data.model.VisitRecord
import com.example.data.model.VisitSession
import com.example.data.model.VisitSessionDraft
import com.example.data.model.VisitSessionSwap
import com.example.data.model.WaliAccount
import com.example.data.model.WaliGalleryHelper
import com.example.data.model.WaliGalleryLocalSave
import com.example.data.model.WaliGalleryPost
import com.example.data.model.WaliScheduleEntry
import com.example.data.model.WaliScheduleHelper
import com.example.data.model.WaliShiftCode
import com.example.data.model.LeaveDayInfo
import com.example.data.model.PinnedTaskItem
import com.example.data.remote.pocketbase.ChecklistPocketBaseSync
import com.example.data.remote.pocketbase.PbSchoolProfileDto
import com.example.data.remote.pocketbase.PocketBaseConfig
import com.example.data.remote.pocketbase.PocketBaseIdCodec
import com.example.data.remote.pocketbase.PocketBaseRealtimeClient
import com.example.data.remote.pocketbase.PocketBaseSyncManager
import com.example.data.repository.HealthRepository
import com.example.util.CamScannerFileHelper
import com.example.util.DateUtils
import com.example.util.NotificationHelper
import com.example.util.ParentNotificationCenter
import com.example.util.ParentNotificationItem
import com.example.util.PasswordGenerator
import com.example.util.SavedLoginAccount
import com.example.util.SavedLoginAccountsStore
import com.example.util.TabunganGuestSaverStore
import com.example.util.WaliGalleryMediaHelper
import com.example.util.WaliNotificationCenter
import com.example.util.WaliNotificationItem
import com.example.util.WaliNotificationSnapshot
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.AppLanguageManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.merge
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import java.security.SecureRandom
import java.util.Locale

object SchoolCodeGenerator {
    private val secureRandom = SecureRandom()

    fun extractCityPrefix(city: String): String {
        val cleaned = city.trim()
            .replace(Regex("^(kabupaten\\s+|kota\\s+|administrasi\\s+|kab\\.\\s*|adm\\.\\s*)", RegexOption.IGNORE_CASE), "")
            .trim()
            .filter { it.isLetterOrDigit() }
            .take(3)
            .uppercase()
        return cleaned.ifBlank { "REG" }
    }

    fun generateUnusedSchoolCode(
        city: String,
        usedCodes: Set<String>
    ): String {
        val prefix = "SRT-${extractCityPrefix(city)}"
        val normalizedUsed = usedCodes.asSequence()
            .map { it.trim().uppercase() }
            .filter { it.isNotBlank() }
            .toHashSet()

        for (attempt in 0 until 600) {
            val digits = 1000 + secureRandom.nextInt(9000)
            val candidate = "$prefix$digits"
            if (candidate !in normalizedUsed) {
                return candidate
            }
        }
        val remainingFourDigit = (1000..9999)
            .map { "$prefix$it" }
            .filter { it !in normalizedUsed }
        if (remainingFourDigit.isNotEmpty()) {
            return remainingFourDigit[secureRandom.nextInt(remainingFourDigit.size)]
        }
        while (true) {
            val digits = 10000 + secureRandom.nextInt(90000)
            val candidate = "$prefix$digits"
            if (candidate !in normalizedUsed) return candidate
        }
    }

    fun generateUnusedAdminUsername(
        schoolName: String,
        usedUsernames: Set<String>
    ): String {
        val cleanSchool = schoolName.trim()
            .lowercase()
            .filter { it.isLetterOrDigit() }
            .take(10)
            .ifBlank { "sekolah" }
        val prefix = "admin_${cleanSchool}_"
        val normalizedUsed = usedUsernames.asSequence()
            .map { it.trim().lowercase() }
            .filter { it.isNotBlank() }
            .toHashSet()

        for (attempt in 0 until 600) {
            val digits = 1000 + secureRandom.nextInt(9000)
            val candidate = "$prefix$digits"
            if (candidate !in normalizedUsed) {
                return candidate
            }
        }
        val remainingFourDigit = (1000..9999)
            .map { "$prefix$it" }
            .filter { it !in normalizedUsed }
        if (remainingFourDigit.isNotEmpty()) {
            return remainingFourDigit[secureRandom.nextInt(remainingFourDigit.size)]
        }
        while (true) {
            val digits = 10000 + secureRandom.nextInt(90000)
            val candidate = "$prefix$digits"
            if (candidate !in normalizedUsed) return candidate
        }
    }
}

data class SwitchableSchoolOption(
    val tenantCode: String,
    val schoolName: String,
    val city: String,
    val isDefaultPilot: Boolean = false
)

enum class UserRole {
    NOT_LOGGED_IN,
    WALI,
    GURU_NGAJI,
    PETUGAS_KESEHATAN,
    ADMIN,
    SUPERADMIN,
    PARENT
}

sealed class LoginResult {
    object SuccessSuperAdmin : LoginResult()
    object SuccessAdmin : LoginResult()
    data class SuccessWali(val account: WaliAccount) : LoginResult()
    data class SuccessGuruNgaji(val account: WaliAccount) : LoginResult()
    data class SuccessPetugasKesehatan(val account: WaliAccount) : LoginResult()
    data class SuccessParent(val link: ParentAccessLink) : LoginResult()
    data class Error(val message: String) : LoginResult()
}

data class ForcedPasswordChangeState(
    val required: Boolean = false,
    val role: UserRole = UserRole.NOT_LOGGED_IN,
    val username: String = "",
    val displayName: String = "",
    val currentPassword: String = ""
)

class HealthViewModel(application: Application) : AndroidViewModel(application) {
    private val repository: HealthRepository
    private val authPrefs = application.getSharedPreferences("waliasuh_auth_prefs", Context.MODE_PRIVATE)
    private val notifPrefs = application.getSharedPreferences("waliasuh_notif_prefs", Context.MODE_PRIVATE)

    init {
        AppLanguageManager.init(application)
        val db = AppDatabase.getDatabase(application)
        repository = HealthRepository(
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
            db.hinduScriptureDao(),
            db.pelanggaranRuleDao(),
            db.activityCategoryDao(),
            db.activityAttendanceDao(),
            db.camScanDao(),
            db.checklistSessionDao(),
            db.checklistRecordDao()
        )
    }

    private val _appLanguage = MutableStateFlow(AppLanguageManager.init(application))
    val appLanguage: StateFlow<AppLanguage> = _appLanguage.asStateFlow()

    fun setAppLanguage(language: AppLanguage) {
        AppLanguageManager.setLanguage(getApplication(), language)
        _appLanguage.value = language
    }

    private fun isUnitTestEnvironment(): Boolean {
        return android.os.Build.FINGERPRINT.equals("robolectric", ignoreCase = true)
    }

    // Active User Role & Session
    private val _currentUserRole = MutableStateFlow(
        when (authPrefs.getString("saved_role", "NOT_LOGGED_IN")) {
            "SUPERADMIN" -> UserRole.SUPERADMIN
            "ADMIN" -> UserRole.ADMIN
            "WALI" -> UserRole.WALI
            "GURU_NGAJI" -> UserRole.GURU_NGAJI
            "PETUGAS_KESEHATAN" -> UserRole.PETUGAS_KESEHATAN
            "PARENT" -> UserRole.PARENT
            else -> UserRole.NOT_LOGGED_IN
        }
    )
    val currentUserRole: StateFlow<UserRole> = _currentUserRole.asStateFlow()

    private val _currentParentStudentId = MutableStateFlow(authPrefs.getLong("saved_parent_student_id", 0L))
    val currentParentStudentId: StateFlow<Long> = _currentParentStudentId.asStateFlow()

    @Volatile
    private var isParentInitialLoginSyncPending = false

    private val _parentNotifications = MutableStateFlow(
        if (_currentUserRole.value == UserRole.PARENT && _currentParentStudentId.value > 0L) {
            val savedSchool = application.getSharedPreferences("waliasuh_school_prefs", Context.MODE_PRIVATE)
                .getString("tenant_code", "SRT1-KDR")
                .orEmpty()
                .ifBlank { "SRT1-KDR" }
            ParentNotificationCenter.loadHistory(application, savedSchool, _currentParentStudentId.value)
        } else {
            emptyList()
        }
    )
    val parentNotifications: StateFlow<List<ParentNotificationItem>> = _parentNotifications.asStateFlow()

    val unreadParentNotificationsCount: StateFlow<Int> = _parentNotifications.map { list ->
        list.count { !it.isRead }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, _parentNotifications.value.count { !it.isRead })

    private val _parentBackgroundAlertsEnabled = MutableStateFlow(
        ParentNotificationCenter.isBackgroundAlertsEnabled(application)
    )
    val parentBackgroundAlertsEnabled: StateFlow<Boolean> = _parentBackgroundAlertsEnabled.asStateFlow()

    private val _waliNotifications = MutableStateFlow<List<WaliNotificationItem>>(emptyList())
    val waliNotifications: StateFlow<List<WaliNotificationItem>> = _waliNotifications.asStateFlow()

    val waliUnreadNotificationCount: StateFlow<Int> = _waliNotifications.map { list ->
        list.count { !it.isRead }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private val _waliSystemAlertsEnabled = MutableStateFlow(
        WaliNotificationCenter.isSystemAlertsEnabled(application)
    )
    val waliSystemAlertsEnabled: StateFlow<Boolean> = _waliSystemAlertsEnabled.asStateFlow()

    private val _deletionSeenVersion = MutableStateFlow(0L)

    private val _lastInfoPentingReadAt = MutableStateFlow(
        notifPrefs.getLong("info_penting_last_read_at", 0L)
    )

    // Active Wali Name (Loaded from preferences or active login)
    private val _waliName = MutableStateFlow(
        authPrefs.getString("saved_wali_name", null)?.takeIf { it.isNotBlank() } ?: "Wali Asuh"
    )
    val waliName: StateFlow<String> = _waliName.asStateFlow()

    fun setWaliName(name: String) {
        if (name.isNotBlank()) {
            _waliName.value = name.trim()
        }
    }

    // Active Username (Loaded from preferences or active login)
    private val _currentUsername = MutableStateFlow<String?>(authPrefs.getString("saved_username", null))
    val currentUsername: StateFlow<String?> = _currentUsername.asStateFlow()

    private val _sessionLoginCredentialHint = MutableStateFlow<Pair<String, String>?>(null)

    private val _savedLoginAccounts = MutableStateFlow(SavedLoginAccountsStore.loadAccounts(application))
    val savedLoginAccounts: StateFlow<List<SavedLoginAccount>> = _savedLoginAccounts.asStateFlow()

    private fun persistOrClearSavedLoginAccount(
        rememberMe: Boolean,
        username: String,
        password: String,
        displayName: String,
        roleLabel: String,
        schoolNameOverride: String = ""
    ) {
        val cleanUser = username.trim()
        if (cleanUser.isEmpty()) return
        if (rememberMe && password.isNotEmpty()) {
            val resolvedSchool = schoolNameOverride.trim().ifBlank {
                _schoolProfile.value.shortName.trim().ifBlank {
                    _schoolProfile.value.schoolName.trim().ifBlank {
                        _schoolProfile.value.tenantCode.trim()
                    }
                }
            }
            _savedLoginAccounts.value = SavedLoginAccountsStore.upsertAccount(
                getApplication(),
                SavedLoginAccount(
                    username = cleanUser,
                    password = password,
                    displayName = displayName.trim().ifBlank { cleanUser },
                    roleLabel = roleLabel,
                    schoolName = resolvedSchool,
                    lastUsedAt = System.currentTimeMillis()
                )
            )
        } else if (!rememberMe) {
            _savedLoginAccounts.value = SavedLoginAccountsStore.removeAccount(getApplication(), cleanUser)
        }
    }

    fun removeSavedLoginAccount(username: String) {
        _savedLoginAccounts.value = SavedLoginAccountsStore.removeAccount(getApplication(), username)
    }

    val isAnakSuperAdmin: StateFlow<Boolean> = combine(
        _currentUserRole,
        _currentUsername
    ) { role, username ->
        role == UserRole.WALI && username.equals("anaksuperadmin", ignoreCase = true)
    }.stateIn(
        viewModelScope,
        SharingStarted.Eagerly,
        _currentUserRole.value == UserRole.WALI &&
            _currentUsername.value.equals("anaksuperadmin", ignoreCase = true)
    )

    // Global Dashboard Icon Layout Preferences (Synced with PocketBase across all Wali Asuh)
    private val layoutPrefs = application.getSharedPreferences("waliasuh_dashboard_layout_prefs", Context.MODE_PRIVATE)
    private val _dashboardIconOrder = MutableStateFlow(loadSavedDashboardIconOrder())
    val dashboardIconOrder: StateFlow<List<DashboardIconKey>> = _dashboardIconOrder.asStateFlow()

    private val _isSavingDashboardLayout = MutableStateFlow(false)
    val isSavingDashboardLayout: StateFlow<Boolean> = _isSavingDashboardLayout.asStateFlow()

    // Interactive Coach Marks Tour State (Muncul otomatis sekali bagi Wali baru, bisa diputar ulang kapan saja)
    private val tourPrefs = application.getSharedPreferences("waliasuh_tour_prefs", Context.MODE_PRIVATE)
    private val _showDashboardTour = MutableStateFlow(false)
    val showDashboardTour: StateFlow<Boolean> = _showDashboardTour.asStateFlow()

    fun maybeStartDashboardTourOnWaliEntry() {
        if (isUnitTestEnvironment()) return
        if (_currentUserRole.value != UserRole.WALI) return
        if (!tourPrefs.getBoolean("dashboard_tour_v1_done", false)) {
            _showDashboardTour.value = true
        }
    }

    fun startDashboardTour() {
        _showDashboardTour.value = true
    }

    fun dismissDashboardTour(markCompleted: Boolean = true) {
        _showDashboardTour.value = false
        if (markCompleted) {
            tourPrefs.edit().putBoolean("dashboard_tour_v1_done", true).apply()
        }
    }

    fun isDashboardTourCompleted(): Boolean {
        return tourPrefs.getBoolean("dashboard_tour_v1_done", false)
    }

    private fun loadSavedDashboardIconOrder(): List<DashboardIconKey> {
        val raw = layoutPrefs.getString("icon_order_json", null)
        return DashboardIconKey.parseJson(raw) ?: DashboardIconKey.DEFAULT_ORDER
    }

    private fun getDashboardLayoutUpdatedAt(): Long {
        return layoutPrefs.getLong("icon_order_updated_at", 0L)
    }

    private fun persistDashboardIconOrder(order: List<DashboardIconKey>, updatedAt: Long) {
        val normalized = DashboardIconKey.normalizeOrder(order.map { it.key })
        _dashboardIconOrder.value = normalized
        layoutPrefs.edit()
            .putString("icon_order_json", DashboardIconKey.serializeJson(normalized))
            .putLong("icon_order_updated_at", updatedAt)
            .apply()
    }

    fun applyRemoteDashboardIconOrder(order: List<DashboardIconKey>, updatedAt: Long) {
        val localTs = getDashboardLayoutUpdatedAt()
        if (updatedAt >= localTs) {
            persistDashboardIconOrder(order, updatedAt)
        }
    }

    fun syncDashboardIconLayoutNow() {
        if (isUnitTestEnvironment() || !PocketBaseConfig.isConfigured(getApplication())) return
        viewModelScope.launch {
            PocketBaseSyncManager.syncDashboardIconLayoutQuietly(
                context = getApplication(),
                localOrder = _dashboardIconOrder.value,
                localUpdatedAt = getDashboardLayoutUpdatedAt(),
                allowPushToCloud = isAnakSuperAdmin.value,
                onRemoteLayoutUpdated = { remoteOrder, remoteTs ->
                    applyRemoteDashboardIconOrder(remoteOrder, remoteTs)
                }
            )
        }
    }

    fun saveDashboardIconOrder(
        newOrder: List<DashboardIconKey>,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!isAnakSuperAdmin.value) {
            onResult(
                false,
                if (isEn) {
                    "Only anaksuperadmin can change the dashboard icon layout."
                } else {
                    "Hanya akun anaksuperadmin yang dapat mengubah tata letak ikon dashboard."
                }
            )
            return
        }
        val normalized = DashboardIconKey.normalizeOrder(newOrder.map { it.key })
        val now = System.currentTimeMillis()
        persistDashboardIconOrder(normalized, now)

        if (isUnitTestEnvironment()) {
            onResult(
                true,
                if (isEn) "Dashboard icon layout saved!" else "Tata letak ikon dashboard berhasil disimpan!"
            )
            return
        }

        viewModelScope.launch {
            _isSavingDashboardLayout.value = true
            val res = PocketBaseSyncManager.uploadDashboardIconLayout(
                context = getApplication(),
                order = normalized,
                updatedAt = now
            )
            _isSavingDashboardLayout.value = false
            if (res.isSuccess) {
                onResult(
                    true,
                    if (isEn) {
                        "Layout saved & synced to PocketBase for all Wali Asuh!"
                    } else {
                        "Tata letak disimpan & disinkronkan ke PocketBase untuk semua Wali Asuh!"
                    }
                )
            } else {
                val errDetail = res.exceptionOrNull()?.message.orEmpty()
                onResult(
                    false,
                    if (isEn) {
                        "Saved locally, but PocketBase sync failed: $errDetail"
                    } else {
                        "Tersimpan di perangkat, namun sinkronisasi PocketBase gagal: $errDetail"
                    }
                )
            }
        }
    }

    fun resetDashboardIconOrder(onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        saveDashboardIconOrder(DashboardIconKey.DEFAULT_ORDER, onResult)
    }

    // Global Dashboard Banner Carousel Preferences (Synced via PocketBase + Cloudflare R2 CDN across all Wali Asuh)
    private val bannerPrefs = application.getSharedPreferences("waliasuh_dashboard_banner_prefs", Context.MODE_PRIVATE)
    private val _dashboardBannerConfig = MutableStateFlow(loadSavedDashboardBannerConfig())
    val dashboardBannerConfig: StateFlow<DashboardBannerConfig> = _dashboardBannerConfig.asStateFlow()

    private val _isSavingDashboardBanner = MutableStateFlow(false)
    val isSavingDashboardBanner: StateFlow<Boolean> = _isSavingDashboardBanner.asStateFlow()

    private val _isUploadingBannerImage = MutableStateFlow(false)
    val isUploadingBannerImage: StateFlow<Boolean> = _isUploadingBannerImage.asStateFlow()

    private fun loadSavedDashboardBannerConfig(): DashboardBannerConfig {
        val raw = bannerPrefs.getString("banner_config_json", null)
        return DashboardBannerConfig.fromJsonString(raw) ?: DashboardBannerConfig.defaultConfig()
    }

    private fun persistDashboardBannerConfig(config: DashboardBannerConfig) {
        val normalized = config.normalized()
        _dashboardBannerConfig.value = normalized
        bannerPrefs.edit()
            .putString("banner_config_json", normalized.toJsonString())
            .apply()
    }

    fun applyRemoteDashboardBannerConfig(remoteConfig: DashboardBannerConfig) {
        val localTs = _dashboardBannerConfig.value.updatedAt
        if (remoteConfig.updatedAt >= localTs) {
            persistDashboardBannerConfig(remoteConfig)
        }
    }

    fun syncDashboardBannersNow() {
        if (isUnitTestEnvironment() || !PocketBaseConfig.isConfigured(getApplication())) return
        viewModelScope.launch {
            PocketBaseSyncManager.syncDashboardBannerConfigQuietly(
                context = getApplication(),
                localConfig = _dashboardBannerConfig.value,
                allowPushToCloud = isAnakSuperAdmin.value,
                onRemoteBannerUpdated = { remoteConfig ->
                    applyRemoteDashboardBannerConfig(remoteConfig)
                }
            )
        }
    }

    fun uploadBannerImageToCloud(
        imageUri: Uri,
        bannerId: String,
        title: String,
        onResult: (Boolean, String, UploadedBannerMedia?) -> Unit
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!isAnakSuperAdmin.value) {
            onResult(
                false,
                if (isEn) {
                    "Only anaksuperadmin can upload banner images."
                } else {
                    "Hanya akun anaksuperadmin yang dapat mengunggah gambar banner."
                },
                null
            )
            return
        }
        if (isUnitTestEnvironment()) {
            val mockMedia = UploadedBannerMedia(
                pbRecordId = "testrecord00001",
                pbCollectionId = "dashboard_banners",
                pbFilename = "banner_test.jpg",
                cdnImageUrl = DashboardBannerItem.buildR2CdnUrl("dashboard_banners", "testrecord00001", "banner_test.jpg"),
                fallbackApiFileUrl = DashboardBannerItem.buildPbApiFileUrl(
                    DashboardBannerItem.DEFAULT_POCKETBASE_BASE_URL,
                    "dashboard_banners",
                    "testrecord00001",
                    "banner_test.jpg"
                )
            )
            onResult(true, "CDN Ready", mockMedia)
            return
        }
        viewModelScope.launch {
            _isUploadingBannerImage.value = true
            val res = PocketBaseSyncManager.uploadBannerImageToCloud(
                context = getApplication(),
                imageUri = imageUri,
                bannerId = bannerId,
                title = title
            )
            _isUploadingBannerImage.value = false
            if (res.isSuccess) {
                val media = res.getOrNull()
                val msg = when (media?.mediaType) {
                    "VIDEO" -> if (isEn) {
                        "Video uploaded to R2 CDN!"
                    } else {
                        "Video banner diunggah ke R2 CDN (${DashboardBannerItem.R2_CDN_BASE_URL})!"
                    }
                    "GIF" -> if (isEn) {
                        "Animated GIF uploaded to R2 CDN!"
                    } else {
                        "GIF animasi diunggah ke R2 CDN (${DashboardBannerItem.R2_CDN_BASE_URL})!"
                    }
                    else -> if (isEn) {
                        "Image uploaded to R2 CDN!"
                    } else {
                        "Gambar diunggah ke R2 CDN (${DashboardBannerItem.R2_CDN_BASE_URL})!"
                    }
                }
                onResult(true, msg, media)
            } else {
                onResult(
                    false,
                    res.exceptionOrNull()?.message
                        ?: if (isEn) "Failed to upload banner media." else "Gagal mengunggah media banner.",
                    null
                )
            }
        }
    }

    fun saveDashboardBannerConfig(
        newConfig: DashboardBannerConfig,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!isAnakSuperAdmin.value) {
            onResult(
                false,
                if (isEn) {
                    "Only anaksuperadmin can modify dashboard banners."
                } else {
                    "Hanya akun anaksuperadmin yang dapat mengatur banner dashboard."
                }
            )
            return
        }
        val stamped = newConfig.copy(updatedAt = System.currentTimeMillis()).normalized()
        persistDashboardBannerConfig(stamped)

        if (isUnitTestEnvironment()) {
            onResult(
                true,
                if (isEn) "Dashboard banners saved!" else "Pengaturan banner dashboard berhasil disimpan!"
            )
            return
        }

        viewModelScope.launch {
            _isSavingDashboardBanner.value = true
            val res = PocketBaseSyncManager.uploadDashboardBannerConfig(
                context = getApplication(),
                config = stamped
            )
            _isSavingDashboardBanner.value = false
            if (res.isSuccess) {
                onResult(
                    true,
                    if (isEn) {
                        "Global banners & timer synced via PocketBase!"
                    } else {
                        "Banner global & durasi geser disinkronkan ke semua Wali Asuh!"
                    }
                )
            } else {
                val errDetail = res.exceptionOrNull()?.message.orEmpty()
                onResult(
                    false,
                    if (isEn) {
                        "Saved locally, but PocketBase sync failed: $errDetail"
                    } else {
                        "Tersimpan di perangkat, namun sinkronisasi PocketBase gagal: $errDetail"
                    }
                )
            }
        }
    }

    // School Profile & Tenant Customization
    private val schoolPrefs = application.getSharedPreferences("waliasuh_school_prefs", Context.MODE_PRIVATE)
    private fun parseFaskesList(raw: String?): List<String> {
        if (raw == null) return listOf("Puskesmas Plosoklaten")
        if (raw.isBlank()) return emptyList()
        return raw.split("|||").map { it.trim() }.filter { it.isNotBlank() }
    }

    private val initialSchoolName = schoolPrefs.getString("school_name", "Sekolah Rakyat SRT 1 Kabupaten Kediri")
        ?: "Sekolah Rakyat SRT 1 Kabupaten Kediri"

    private val _schoolProfile = MutableStateFlow(
        SchoolProfile(
            schoolName = initialSchoolName,
            shortName = SchoolProfile.sanitizeShortName(
                schoolName = initialSchoolName,
                savedShortName = schoolPrefs.getString("short_name", "SRT 1 Kediri")
            ),
            adminName = schoolPrefs.getString("admin_name", "Admin Utama") ?: "Admin Utama",
            address = schoolPrefs.getString("school_address", "") ?: "",
            city = schoolPrefs.getString("city", "Kabupaten Kediri") ?: "Kabupaten Kediri",
            tenantCode = schoolPrefs.getString("tenant_code", "SRT1-KDR") ?: "SRT1-KDR",
            primaryFaskesName = schoolPrefs.getString("primary_faskes", "UKS Sekolah") ?: "UKS Sekolah",
            secondaryFaskesName = schoolPrefs.getString("secondary_faskes", "Puskesmas Wates") ?: "Puskesmas Wates",
            additionalFaskesList = parseFaskesList(schoolPrefs.getString("additional_faskes", null)),
            faskesContacts = SchoolProfile.parseFaskesContacts(schoolPrefs.getString("faskes_contacts", null))
        )
    )
    val schoolProfile: StateFlow<SchoolProfile> = _schoolProfile.asStateFlow()

    private suspend fun runUnifiedSchoolCloudSync(schoolId: String): Result<String> {
        val cleanSchoolId = schoolId.trim().ifBlank { "SRT1-KDR" }
        return PocketBaseSyncManager.syncAllSchoolData(
            context = getApplication(),
            schoolId = cleanSchoolId,
            repository = repository,
            localSchoolProfile = _schoolProfile.value,
            localProfileUpdatedAt = getProfileUpdatedAt(cleanSchoolId),
            onRemoteSchoolProfileUpdated = { remoteProfile, remoteTs ->
                applyRemoteSchoolProfile(remoteProfile, remoteTs)
            },
            localDashboardIconOrder = _dashboardIconOrder.value,
            localDashboardLayoutUpdatedAt = getDashboardLayoutUpdatedAt(),
            allowPushDashboardLayout = isAnakSuperAdmin.value,
            onRemoteDashboardLayoutUpdated = { remoteOrder, remoteTs ->
                applyRemoteDashboardIconOrder(remoteOrder, remoteTs)
            },
            localDashboardBannerConfig = _dashboardBannerConfig.value,
            allowPushDashboardBanners = isAnakSuperAdmin.value,
            onRemoteDashboardBannerUpdated = { remoteBannerConfig ->
                applyRemoteDashboardBannerConfig(remoteBannerConfig)
            },
            onNewRemoteMedicalRecords = { newRecords, schoolStudents, syncedSchoolId ->
                processIncomingRemoteMedicalRecords(newRecords, schoolStudents, syncedSchoolId)
            },
            onNewRemoteDeletionLogs = { newLogs, syncedSchoolId ->
                processIncomingRemoteDeletionLogs(newLogs, syncedSchoolId)
            }
        )
    }

    private val realtimeSyncQueue = Channel<String>(Channel.CONFLATED)

    private val realtimeClient = PocketBaseRealtimeClient(
        context = application,
        scope = viewModelScope,
        onConnectedCatchUp = {
            realtimeSyncQueue.trySend("CATCHUP")
        },
        onEventReceived = { evt ->
            realtimeSyncQueue.trySend(evt.collection.ifBlank { "CATCHUP" })
        }
    )
    val isRealtimeConnected: StateFlow<Boolean> = realtimeClient.isConnected

    init {
        viewModelScope.launch {
            sanitizeExistingIdentityDataInRoom()
            purgeExpiredShiftHandoversForSchool(_schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" })
        }
        if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(application)) {
            when (_currentUserRole.value) {
                UserRole.ADMIN, UserRole.WALI, UserRole.GURU_NGAJI, UserRole.PETUGAS_KESEHATAN -> {
                    val activeCode = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
                    viewModelScope.launch {
                        try {
                            PocketBaseSyncManager.syncAuthCatalogFromCloud(getApplication(), repository)
                            runUnifiedSchoolCloudSync(activeCode)
                            if (_currentUserRole.value == UserRole.WALI || _currentUserRole.value == UserRole.ADMIN) {
                                PocketBaseSyncManager.syncPelanggaranOnlineQuietly(
                                    getApplication(),
                                    activeCode,
                                    repository
                                )
                                PocketBaseSyncManager.syncActivityAttendanceOnlineQuietly(
                                    getApplication(),
                                    activeCode,
                                    repository
                                )
                            }
                            if (_currentUserRole.value == UserRole.WALI) {
                                PocketBaseSyncManager.syncInfoPentingChannelQuietly(getApplication(), repository)
                                PocketBaseSyncManager.syncSholatOnlineQuietly(getApplication(), activeCode, repository)
                                PocketBaseSyncManager.syncShiftHandoversOnlineQuietly(
                                    getApplication(),
                                    activeCode,
                                    repository
                                )
                            }
                        } catch (ce: kotlinx.coroutines.CancellationException) {
                            throw ce
                        } catch (e: Exception) {
                            android.util.Log.w("HealthViewModel", "Startup sync failed gracefully: ${e.message}")
                        }
                    }
                }
                UserRole.PARENT -> {
                    val activeCode = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
                    viewModelScope.launch {
                        try {
                            PocketBaseSyncManager.syncAuthCatalogFromCloud(getApplication(), repository)
                            runUnifiedSchoolCloudSync(activeCode)
                            PocketBaseSyncManager.syncWaliGalleryOnlineQuietly(getApplication(), activeCode, repository)
                            PocketBaseSyncManager.syncChristianWorshipOnlineQuietly(getApplication(), activeCode, repository)
                        } catch (ce: kotlinx.coroutines.CancellationException) {
                            throw ce
                        } catch (e: Exception) {
                            android.util.Log.w("HealthViewModel", "Parent startup sync failed gracefully: ${e.message}")
                        }
                    }
                }
                UserRole.SUPERADMIN -> {
                    viewModelScope.launch {
                        try {
                            PocketBaseSyncManager.syncAuthCatalogFromCloud(getApplication(), repository)
                            PocketBaseSyncManager.syncInfoPentingChannelQuietly(getApplication(), repository)
                        } catch (ce: kotlinx.coroutines.CancellationException) {
                            throw ce
                        } catch (e: Exception) {
                            android.util.Log.w("HealthViewModel", "Superadmin startup sync failed gracefully: ${e.message}")
                        }
                    }
                }
                else -> Unit
            }
            startRealtimeSyncEngine()
        }
        startParentNotificationObserver()
        startWaliNotificationObserver()
    }

    override fun onCleared() {
        realtimeClient.stop()
        super.onCleared()
    }

    private fun startParentNotificationObserver() {
        viewModelScope.launch {
            merge(
                repository.allRecords.map { Unit },
                repository.allMengajiRecords.map { Unit },
                repository.allSholatRecords.map { Unit },
                repository.allChristianWorshipRecords.map { Unit },
                repository.allHinduWorshipRecords.map { Unit },
                repository.allFastingRecords.map { Unit },
                repository.allHaidRecords.map { Unit },
                repository.allTabunganTransactions.map { Unit },
                repository.allVisitSessions.map { Unit },
                repository.allVisitRecords.map { Unit },
                repository.allWaliGalleryPosts.map { Unit },
                repository.allParentMessages.map { Unit },
                _currentUserRole.map { Unit },
                _currentParentStudentId.map { Unit }
            ).collectLatest {
                kotlinx.coroutines.delay(550L)
                if (_currentUserRole.value == UserRole.PARENT &&
                    _currentParentStudentId.value > 0L &&
                    !isParentInitialLoginSyncPending
                ) {
                    evaluateParentPortalNotifications(triggerSystemNotification = true)
                }
            }
        }
    }

    suspend fun evaluateParentPortalNotifications(triggerSystemNotification: Boolean = true) {
        if (_currentUserRole.value != UserRole.PARENT) return
        val studentId = _currentParentStudentId.value
        if (studentId <= 0L) return
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        val shortName = _schoolProfile.value.shortName
        val username = _currentUsername.value.orEmpty()
        val snapshot = withContext(Dispatchers.IO) {
            ParentNotificationCenter.fromRoomSnapshot(
                repository = repository,
                schoolId = activeSchool,
                studentId = studentId,
                username = username,
                schoolShortName = shortName
            )
        } ?: return
        val updatedHistory = ParentNotificationCenter.evaluateAndNotify(
            context = getApplication(),
            snapshot = snapshot,
            triggerSystemNotification = triggerSystemNotification
        )
        _parentNotifications.value = updatedHistory
    }

    fun markParentNotificationRead(key: String) {
        val studentId = _currentParentStudentId.value
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        _parentNotifications.value = ParentNotificationCenter.markAsRead(
            context = getApplication(),
            schoolId = activeSchool,
            studentId = studentId,
            key = key
        )
    }

    fun markAllParentNotificationsRead() {
        val studentId = _currentParentStudentId.value
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        _parentNotifications.value = ParentNotificationCenter.markAllAsRead(
            context = getApplication(),
            schoolId = activeSchool,
            studentId = studentId
        )
    }

    fun clearParentNotifications() {
        val studentId = _currentParentStudentId.value
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        _parentNotifications.value = ParentNotificationCenter.clearHistory(
            context = getApplication(),
            schoolId = activeSchool,
            studentId = studentId
        )
    }

    fun setParentBackgroundAlertsEnabled(enabled: Boolean) {
        ParentNotificationCenter.setBackgroundAlertsEnabled(getApplication(), enabled)
        _parentBackgroundAlertsEnabled.value = enabled
        if (enabled && _currentUserRole.value == UserRole.PARENT) {
            realtimeSyncQueue.trySend("CATCHUP")
        }
    }

    private fun startWaliNotificationObserver() {
        viewModelScope.launch {
            merge(
                repository.allStudents.map { Unit },
                repository.activePlans.map { Unit },
                repository.pendingControlRecords.map { Unit },
                repository.allShiftMessages.map { Unit },
                repository.activeHaidRecords.map { Unit },
                repository.allInfoPentingPosts.map { Unit },
                _lastInfoPentingReadAt.map { Unit },
                repository.allParentMessages.map { Unit },
                repository.allParentExpectations.map { Unit },
                repository.allVisitSessions.map { Unit },
                repository.allVisitConfirmations.map { Unit },
                repository.allVisitSessionSwaps.map { Unit },
                repository.allWaliScheduleEntries.map { Unit },
                repository.allShiftHandovers.map { Unit },
                repository.allKonselingRecords.map { Unit },
                repository.allDeletionLogs.map { Unit },
                _deletionSeenVersion.map { Unit },
                repository.allFastingSessions.map { Unit },
                repository.allSholatRecords.map { Unit },
                repository.allPelanggaranRecords.map { Unit },
                repository.allSchoolCalendarNotes.map { Unit },
                repository.allSharedJournalNotes.map { Unit },
                _currentUserRole.map { Unit },
                _currentUsername.map { Unit },
                _waliName.map { Unit },
                _schoolProfile.map { Unit }
            ).collectLatest {
                kotlinx.coroutines.delay(450L)
                if (_currentUserRole.value == UserRole.WALI) {
                    evaluateWaliNotifications(triggerSystemNotification = !isUnitTestEnvironment())
                }
            }
        }
    }

    fun evaluateWaliNotifications(triggerSystemNotification: Boolean = true): List<WaliNotificationItem> {
        val role = _currentUserRole.value
        if (role == UserRole.NOT_LOGGED_IN || role == UserRole.PARENT || role == UserRole.GURU_NGAJI) {
            _waliNotifications.value = emptyList()
            return emptyList()
        }
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        val shortName = _schoolProfile.value.shortName
        val username = _currentUsername.value.orEmpty()
        val waliDisplay = _waliName.value
        val seenDelIds = getSeenDeletionLogIds(activeSchool, username, waliDisplay)
        val snapshot = WaliNotificationSnapshot(
            schoolId = activeSchool,
            schoolShortName = shortName,
            userRole = role,
            username = username,
            waliName = waliDisplay,
            students = students.value,
            activePlans = activePlans.value,
            pendingControls = pendingControlRecords.value,
            shiftMessages = shiftMessages.value,
            activeHaidRecords = activeHaidRecords.value,
            infoPentingPosts = infoPentingPosts.value,
            lastInfoPentingReadAt = _lastInfoPentingReadAt.value,
            parentMessages = parentMessages.value,
            parentExpectations = parentExpectations.value,
            visitSessions = visitSessions.value,
            visitConfirmations = visitConfirmations.value,
            visitSessionSwaps = visitSessionSwaps.value,
            schoolScheduleEntries = schoolScheduleEntries.value,
            shiftHandovers = shiftHandovers.value,
            konselingRecords = konselingRecords.value,
            deletionLogs = deletionLogs.value,
            seenDeletionLogIds = seenDelIds,
            fastingSessions = fastingSessions.value,
            sholatRecords = sholatRecords.value,
            pelanggaranRecords = pelanggaranRecords.value,
            schoolCalendarNotes = schoolCalendarNotes.value,
            baselineAssessments = studentBaselineAssessments.value.values.toList()
        )
        val items = WaliNotificationCenter.evaluateAndNotify(
            context = getApplication(),
            snapshot = snapshot,
            triggerSystemNotification = triggerSystemNotification
        )
        _waliNotifications.value = items
        return items
    }

    fun markWaliNotificationRead(key: String) {
        if (key.isBlank()) return
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        val username = _currentUsername.value.orEmpty()
        val waliDisplay = _waliName.value
        WaliNotificationCenter.markAsRead(
            context = getApplication(),
            schoolId = activeSchool,
            username = username,
            waliName = waliDisplay,
            key = key
        )
        _waliNotifications.value = _waliNotifications.value.map { item ->
            if (item.key == key) item.copy(isRead = true) else item
        }
    }

    fun markAllWaliNotificationsRead() {
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        val username = _currentUsername.value.orEmpty()
        val waliDisplay = _waliName.value
        _waliNotifications.value = WaliNotificationCenter.markAllAsRead(
            context = getApplication(),
            schoolId = activeSchool,
            username = username,
            waliName = waliDisplay,
            items = _waliNotifications.value
        )
        markDeletionLogsRead()
    }

    fun setWaliSystemAlertsEnabled(enabled: Boolean) {
        WaliNotificationCenter.setSystemAlertsEnabled(getApplication(), enabled)
        _waliSystemAlertsEnabled.value = enabled
        if (enabled) {
            com.example.util.InfoPentingSyncScheduler.schedule(getApplication())
            if (_currentUserRole.value == UserRole.WALI) {
                evaluateWaliNotifications(triggerSystemNotification = !isUnitTestEnvironment())
            }
        } else {
            com.example.util.InfoPentingSyncScheduler.cancel(getApplication())
        }
    }

    fun onAppForegrounded() {
        if (isUnitTestEnvironment()) return
        if (_currentUserRole.value == UserRole.NOT_LOGGED_IN) return
        if (!PocketBaseConfig.isConfigured(getApplication())) return
        realtimeClient.reconnectIfNeeded()
    }

    fun refreshParentPortalQuietly() {
        if (_currentUserRole.value != UserRole.PARENT || _isSyncing.value) return
        if (isUnitTestEnvironment() || !PocketBaseConfig.isConfigured(getApplication())) return
        val activeCode = _schoolProfile.value.tenantCode.trim().ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            runCatching {
                runUnifiedSchoolCloudSync(activeCode)
                PocketBaseSyncManager.syncWaliGalleryOnlineQuietly(getApplication(), activeCode, repository)
                PocketBaseSyncManager.syncChristianWorshipOnlineQuietly(getApplication(), activeCode, repository)
                PocketBaseSyncManager.syncHinduWorshipOnlineQuietly(getApplication(), activeCode, repository)
            }
            evaluateParentPortalNotifications(triggerSystemNotification = true)
        }
    }

    private fun startRealtimeSyncEngine() {
        viewModelScope.launch {
            combine(_currentUserRole, _schoolProfile) { role, profile ->
                role to profile.tenantCode.trim().ifBlank { "SRT1-KDR" }
            }.distinctUntilChanged().collect { (role, schoolCode) ->
                if (role == UserRole.NOT_LOGGED_IN || !PocketBaseConfig.isConfigured(getApplication())) {
                    realtimeClient.stop()
                } else {
                    realtimeClient.start(
                        schoolId = schoolCode,
                        isSuperAdmin = role == UserRole.SUPERADMIN
                    )
                }
            }
        }

        viewModelScope.launch {
            for (trigger in realtimeSyncQueue) {
                // Coalesce rapid batch server writes (180ms) before syncing Room; NOT a periodic loop
                kotlinx.coroutines.delay(180L)
                val role = _currentUserRole.value
                if (role == UserRole.NOT_LOGGED_IN) continue
                if (!PocketBaseConfig.isConfigured(getApplication())) continue
                if (_isSyncing.value) {
                    kotlinx.coroutines.delay(350L)
                }
                val activeCode = _schoolProfile.value.tenantCode.trim().ifBlank { "SRT1-KDR" }
                runCatching {
                    when (role) {
                        UserRole.SUPERADMIN -> {
                            PocketBaseSyncManager.syncAuthCatalogFromCloud(getApplication(), repository)
                            PocketBaseSyncManager.syncInfoPentingChannelQuietly(getApplication(), repository)
                        }
                        UserRole.PARENT -> {
                            runUnifiedSchoolCloudSync(activeCode)
                            PocketBaseSyncManager.syncWaliGalleryOnlineQuietly(getApplication(), activeCode, repository)
                            PocketBaseSyncManager.syncChristianWorshipOnlineQuietly(getApplication(), activeCode, repository)
                            PocketBaseSyncManager.syncHinduWorshipOnlineQuietly(getApplication(), activeCode, repository)
                        }
                        else -> {
                            if (trigger == "pelanggaran_records" || trigger == "pelanggaran_logs" || trigger == "pelanggaran_rules") {
                                if (role == UserRole.WALI || role == UserRole.ADMIN) {
                                    PocketBaseSyncManager.syncPelanggaranOnlineQuietly(
                                        getApplication(),
                                        activeCode,
                                        repository
                                    )
                                }
                            } else if (trigger == "activity_categories" || trigger == "activity_attendance_records") {
                                if (role == UserRole.WALI || role == UserRole.ADMIN) {
                                    PocketBaseSyncManager.syncActivityAttendanceOnlineQuietly(
                                        getApplication(),
                                        activeCode,
                                        repository
                                    )
                                }
                            } else {
                                runUnifiedSchoolCloudSync(activeCode)
                                if (role == UserRole.WALI || role == UserRole.ADMIN) {
                                    PocketBaseSyncManager.syncPelanggaranOnlineQuietly(
                                        getApplication(),
                                        activeCode,
                                        repository
                                    )
                                    PocketBaseSyncManager.syncActivityAttendanceOnlineQuietly(
                                        getApplication(),
                                        activeCode,
                                        repository
                                    )
                                }
                                if (role == UserRole.WALI) {
                                    PocketBaseSyncManager.syncInfoPentingChannelQuietly(getApplication(), repository)
                                    PocketBaseSyncManager.syncSholatOnlineQuietly(getApplication(), activeCode, repository)
                                    PocketBaseSyncManager.syncShiftHandoversOnlineQuietly(
                                        getApplication(),
                                        activeCode,
                                        repository
                                    )
                                    if (trigger == "wali_gallery_posts") {
                                        PocketBaseSyncManager.syncWaliGalleryOnlineQuietly(
                                            getApplication(),
                                            activeCode,
                                            repository
                                        )
                                    } else if (trigger == "christian_worship_records") {
                                        PocketBaseSyncManager.syncChristianWorshipOnlineQuietly(
                                            getApplication(),
                                            activeCode,
                                            repository
                                        )
                                    } else if (trigger == "hindu_worship_records") {
                                        PocketBaseSyncManager.syncHinduWorshipOnlineQuietly(
                                            getApplication(),
                                            activeCode,
                                            repository
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    /**
     * Membersihkan data NIK / No. KK lama yang terlanjur menyimpan karakter sampah (misal â▯▯)
     * di database lokal Room, lalu menyinkronkan versi bersihnya kembali ke cloud bila aktif.
     */
    suspend fun sanitizeExistingIdentityDataInRoom() {
        val allStudents = repository.getAllStudentsList()
        val dirtyStudents = allStudents.mapNotNull { student ->
            val cleanNik = com.example.util.StudentCsvParser.cleanDigitsOnly(student.nik)
            val cleanKk = com.example.util.StudentCsvParser.cleanDigitsOnly(student.noKk)
            if (cleanNik != student.nik || cleanKk != student.noKk) {
                student.copy(nik = cleanNik, noKk = cleanKk)
            } else null
        }
        if (dirtyStudents.isNotEmpty()) {
            repository.insertAllStudents(dirtyStudents)
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadStudents(getApplication(), dirtyStudents)
            }
        }

        val allHaid = repository.getAllHaidRecordsList()
        val dirtyHaid = allHaid.mapNotNull { rec ->
            val cleanNik = com.example.util.StudentCsvParser.cleanDigitsOnly(rec.studentNik)
            if (cleanNik != rec.studentNik) rec.copy(studentNik = cleanNik) else null
        }
        if (dirtyHaid.isNotEmpty()) {
            repository.insertAllHaidRecords(dirtyHaid)
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                dirtyHaid.forEach { PocketBaseSyncManager.uploadSingleHaidRecord(getApplication(), it) }
            }
        }

        val allFasting = repository.getAllFastingRecordsList()
        val dirtyFasting = allFasting.mapNotNull { rec ->
            val cleanNik = com.example.util.StudentCsvParser.cleanDigitsOnly(rec.studentNik)
            if (cleanNik != rec.studentNik) rec.copy(studentNik = cleanNik) else null
        }
        if (dirtyFasting.isNotEmpty()) {
            repository.insertAllFastingRecords(dirtyFasting)
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                dirtyFasting.forEach { PocketBaseSyncManager.uploadSingleFastingRecord(getApplication(), it) }
            }
        }
    }

    private fun profileUpdatedAtKey(tenantCode: String): String {
        val clean = tenantCode.trim().uppercase().ifBlank { "SRT1-KDR" }
        return "profile_updated_at_$clean"
    }

    private fun getProfileUpdatedAt(tenantCode: String): Long {
        return schoolPrefs.getLong(profileUpdatedAtKey(tenantCode), 0L)
    }

    private val _remoteSchoolProfiles = MutableStateFlow<Map<String, Pair<SchoolProfile, Long>>>(emptyMap())
    private val _isSwitchingSchool = MutableStateFlow(false)
    val isSwitchingSchool: StateFlow<Boolean> = _isSwitchingSchool.asStateFlow()

    private fun applyRemoteSchoolProfile(profile: SchoolProfile, updatedAt: Long) {
        val codeUpper = profile.tenantCode.trim().uppercase()
        if (codeUpper.isNotBlank() &&
            codeUpper != PbSchoolProfileDto.GLOBAL_DASHBOARD_LAYOUT_SCHOOL_ID &&
            codeUpper != PbSchoolProfileDto.GLOBAL_DASHBOARD_BANNER_SCHOOL_ID
        ) {
            _remoteSchoolProfiles.value = _remoteSchoolProfiles.value.toMutableMap().apply {
                put(codeUpper, profile.copy(tenantCode = codeUpper) to updatedAt)
            }
        }
        persistSchoolProfile(profile, markCustomized = true, updatedAt = updatedAt)
    }

    private fun persistSchoolProfile(
        profile: SchoolProfile,
        markCustomized: Boolean,
        updatedAt: Long = getProfileUpdatedAt(profile.tenantCode)
    ) {
        _schoolProfile.value = profile
        schoolPrefs.edit().apply {
            putString("school_name", profile.schoolName)
            putString("short_name", profile.shortName)
            putString("admin_name", profile.adminName)
            putString("school_address", profile.address)
            putString("city", profile.city)
            putString("tenant_code", profile.tenantCode)
            putString("primary_faskes", profile.primaryFaskesName)
            putString("secondary_faskes", profile.secondaryFaskesName)
            putString("additional_faskes", profile.additionalFaskesList.joinToString("|||"))
            putString("faskes_contacts", SchoolProfile.serializeFaskesContacts(profile.faskesContacts))
            if (updatedAt > 0L) {
                putLong(profileUpdatedAtKey(profile.tenantCode), updatedAt)
            }
            if (markCustomized) {
                putString("customized_tenant", profile.tenantCode)
            }
        }.apply()
    }

    private fun buildProfileForSchool(reg: SchoolRegistration): SchoolProfile {
        val cleanSchoolName = reg.schoolName.trim().ifBlank { "Sekolah Rakyat" }
        val cleanCity = reg.city.trim().ifBlank { "Indonesia" }
        val cleanCode = reg.generatedSchoolCode.trim()
        val customizedTenant = schoolPrefs.getString("customized_tenant", "").orEmpty()
        val isCustomizedForThisTenant = customizedTenant.equals(cleanCode, ignoreCase = true) &&
            _schoolProfile.value.tenantCode.equals(cleanCode, ignoreCase = true)

        return if (isCustomizedForThisTenant) {
            val current = _schoolProfile.value
            val resolvedFullName = current.schoolName.ifBlank { cleanSchoolName }
            current.copy(
                schoolName = resolvedFullName,
                shortName = SchoolProfile.sanitizeShortName(resolvedFullName, current.shortName),
                adminName = current.adminName.ifBlank { reg.picName },
                address = current.address.ifBlank { reg.address.trim() },
                city = current.city.ifBlank { cleanCity },
                tenantCode = cleanCode
            )
        } else {
            val isDefaultKediri = cleanCode.equals("SRT1-KDR", ignoreCase = true)
            SchoolProfile(
                schoolName = cleanSchoolName,
                shortName = cleanSchoolName,
                adminName = reg.picName.trim().ifBlank { "Admin Sekolah" },
                address = reg.address.trim(),
                city = cleanCity,
                tenantCode = cleanCode,
                primaryFaskesName = "UKS Sekolah",
                secondaryFaskesName = if (isDefaultKediri) {
                    "Puskesmas Wates"
                } else {
                    val cityLabel = cleanCity.removePrefix("Kabupaten ").removePrefix("Kab. ").removePrefix("Kota ").trim()
                    if (cityLabel.isNotBlank()) "Puskesmas $cityLabel" else "Puskesmas Rujukan"
                },
                additionalFaskesList = if (isDefaultKediri) listOf("Puskesmas Plosoklaten") else emptyList(),
                faskesContacts = emptyMap()
            )
        }
    }

    fun updateSchoolProfile(profile: SchoolProfile, onComplete: () -> Unit = {}) {
        val now = System.currentTimeMillis()
        val cleanProfile = profile.copy(
            schoolName = profile.schoolName.trim(),
            shortName = SchoolProfile.sanitizeShortName(profile.schoolName, profile.shortName),
            adminName = profile.adminName.trim().ifBlank { "Admin Utama" },
            address = profile.address.trim(),
            city = profile.city.trim().ifBlank { "Indonesia" }
        )
        persistSchoolProfile(cleanProfile, markCustomized = true, updatedAt = now)
        if (_currentUserRole.value == UserRole.ADMIN && cleanProfile.adminName.isNotBlank()) {
            _waliName.value = cleanProfile.adminName
            if (authPrefs.getString("saved_role", "") == "ADMIN") {
                authPrefs.edit().putString("saved_wali_name", cleanProfile.adminName).apply()
            }
        }
        if (cleanProfile.tenantCode.isNotBlank()) {
            viewModelScope.launch {
                if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                    PocketBaseSyncManager.uploadSchoolProfile(getApplication(), cleanProfile, now)
                }
                val existingReg = repository.getSchoolByCode(cleanProfile.tenantCode)
                if (existingReg != null) {
                    val updatedReg = existingReg.copy(
                        schoolName = cleanProfile.schoolName,
                        address = cleanProfile.address.ifBlank { existingReg.address },
                        city = cleanProfile.city,
                        picName = cleanProfile.adminName
                    )
                    repository.updateSchoolRegistration(updatedReg)
                    PocketBaseConfig.markSchoolRegistrationPendingUpload(getApplication(), updatedReg.id)
                    if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                        PocketBaseSyncManager.uploadSingleSchoolRegistration(getApplication(), updatedReg)
                    }
                }
            }
        }
        onComplete()
    }

    val schoolRegistrations: StateFlow<List<SchoolRegistration>> = repository.allSchoolRegistrations
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val availableSchoolsForSwitch: StateFlow<List<SwitchableSchoolOption>> = combine(
        schoolRegistrations,
        _remoteSchoolProfiles,
        _schoolProfile
    ) { registrations, remoteProfiles, currentActiveProfile ->
        val blockedStatuses = setOf("PENDING", "REJECTED", "SUSPENDED")
        val blockedCodes = registrations
            .filter { it.status.uppercase() in blockedStatuses && it.generatedSchoolCode.isNotBlank() }
            .map { it.generatedSchoolCode.trim().uppercase() }
            .toSet()

        val optionsMap = linkedMapOf<String, SwitchableSchoolOption>()
        val activeUpper = currentActiveProfile.tenantCode.trim().uppercase().ifBlank { "SRT1-KDR" }

        // 1. Sekolah pilot default (SRT1-KDR) selalu tersedia sebagai opsi dasar
        val pilotRemote = remoteProfiles["SRT1-KDR"]?.first
        val pilotName = when {
            activeUpper == "SRT1-KDR" && currentActiveProfile.schoolName.isNotBlank() -> currentActiveProfile.schoolName
            pilotRemote != null && pilotRemote.schoolName.isNotBlank() -> pilotRemote.schoolName
            else -> "Sekolah Rakyat SRT 1 Kabupaten Kediri"
        }
        val pilotCity = when {
            activeUpper == "SRT1-KDR" && currentActiveProfile.city.isNotBlank() -> currentActiveProfile.city
            pilotRemote != null && pilotRemote.city.isNotBlank() -> pilotRemote.city
            else -> "Kabupaten Kediri"
        }
        optionsMap["SRT1-KDR"] = SwitchableSchoolOption(
            tenantCode = "SRT1-KDR",
            schoolName = pilotName,
            city = pilotCity,
            isDefaultPilot = true
        )

        // 2. Semua sekolah yang berstatus APPROVED dari pendaftaran
        registrations
            .filter {
                it.status.equals("APPROVED", ignoreCase = true) &&
                    it.generatedSchoolCode.isNotBlank() &&
                    !it.generatedSchoolCode.equals(PbSchoolProfileDto.GLOBAL_DASHBOARD_LAYOUT_SCHOOL_ID, ignoreCase = true) &&
                    !it.generatedSchoolCode.equals(PbSchoolProfileDto.GLOBAL_DASHBOARD_BANNER_SCHOOL_ID, ignoreCase = true)
            }
            .forEach { reg ->
                val codeUpper = reg.generatedSchoolCode.trim().uppercase()
                val remoteForCode = remoteProfiles[codeUpper]?.first
                val resolvedName = when {
                    activeUpper == codeUpper && currentActiveProfile.schoolName.isNotBlank() -> currentActiveProfile.schoolName
                    remoteForCode != null && remoteForCode.schoolName.isNotBlank() -> remoteForCode.schoolName
                    else -> reg.schoolName.trim().ifBlank { codeUpper }
                }
                val resolvedCity = when {
                    activeUpper == codeUpper && currentActiveProfile.city.isNotBlank() -> currentActiveProfile.city
                    remoteForCode != null && remoteForCode.city.isNotBlank() -> remoteForCode.city
                    else -> reg.city.trim().ifBlank { "Indonesia" }
                }
                optionsMap[codeUpper] = SwitchableSchoolOption(
                    tenantCode = codeUpper,
                    schoolName = resolvedName,
                    city = resolvedCity,
                    isDefaultPilot = codeUpper == "SRT1-KDR"
                )
            }

        // 3. Profil sekolah jarak jauh dari PocketBase yang mungkin belum ada di Room registrations
        remoteProfiles.forEach { (codeUpper, pair) ->
            if (codeUpper !in blockedCodes &&
                codeUpper != PbSchoolProfileDto.GLOBAL_DASHBOARD_LAYOUT_SCHOOL_ID &&
                codeUpper != PbSchoolProfileDto.GLOBAL_DASHBOARD_BANNER_SCHOOL_ID &&
                !optionsMap.containsKey(codeUpper)
            ) {
                val prof = pair.first
                optionsMap[codeUpper] = SwitchableSchoolOption(
                    tenantCode = codeUpper,
                    schoolName = prof.schoolName.ifBlank { codeUpper },
                    city = prof.city.ifBlank { "Indonesia" },
                    isDefaultPilot = codeUpper == "SRT1-KDR"
                )
            }
        }

        // 4. Pastikan sekolah aktif saat ini selalu masuk dalam opsi bila valid
        if (activeUpper !in blockedCodes &&
            activeUpper != PbSchoolProfileDto.GLOBAL_DASHBOARD_LAYOUT_SCHOOL_ID &&
            activeUpper != PbSchoolProfileDto.GLOBAL_DASHBOARD_BANNER_SCHOOL_ID &&
            !optionsMap.containsKey(activeUpper)
        ) {
            optionsMap[activeUpper] = SwitchableSchoolOption(
                tenantCode = activeUpper,
                schoolName = currentActiveProfile.schoolName.ifBlank { activeUpper },
                city = currentActiveProfile.city.ifBlank { "Indonesia" },
                isDefaultPilot = activeUpper == "SRT1-KDR"
            )
        }

        optionsMap.values.sortedWith(
            compareByDescending<SwitchableSchoolOption> { it.isDefaultPilot }
                .thenBy { it.schoolName.lowercase() }
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun refreshAvailableSchoolsForSwitch(onComplete: (Boolean) -> Unit = {}) {
        if (!isAnakSuperAdmin.value) {
            onComplete(false)
            return
        }
        if (isUnitTestEnvironment() || !PocketBaseConfig.isConfigured(getApplication())) {
            onComplete(true)
            return
        }
        viewModelScope.launch {
            _isSwitchingSchool.value = true
            try {
                PocketBaseSyncManager.syncAuthCatalogFromCloud(getApplication(), repository)
                val remoteList = PocketBaseSyncManager.fetchAllRemoteSchoolProfiles(getApplication())
                if (remoteList.isNotEmpty()) {
                    val updatedMap = _remoteSchoolProfiles.value.toMutableMap()
                    remoteList.forEach { (prof, ts) ->
                        val codeUpper = prof.tenantCode.trim().uppercase()
                        if (codeUpper.isNotBlank() &&
                            codeUpper != PbSchoolProfileDto.GLOBAL_DASHBOARD_LAYOUT_SCHOOL_ID &&
                            codeUpper != PbSchoolProfileDto.GLOBAL_DASHBOARD_BANNER_SCHOOL_ID
                        ) {
                            updatedMap[codeUpper] = prof.copy(tenantCode = codeUpper) to ts
                        }
                    }
                    _remoteSchoolProfiles.value = updatedMap
                }
                onComplete(true)
            } catch (_: Exception) {
                onComplete(false)
            } finally {
                _isSwitchingSchool.value = false
            }
        }
    }

    fun switchActiveSchoolForAnakSuperAdmin(
        targetSchoolCode: String,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!isAnakSuperAdmin.value) {
            onResult(
                false,
                if (isEn) {
                    "Only anaksuperadmin can switch active schools."
                } else {
                    "Hanya akun anaksuperadmin yang dapat berpindah sekolah aktif."
                }
            )
            return
        }
        val cleanCode = targetSchoolCode.trim().uppercase()
        if (cleanCode.isBlank() ||
            cleanCode == PbSchoolProfileDto.GLOBAL_DASHBOARD_LAYOUT_SCHOOL_ID ||
            cleanCode == PbSchoolProfileDto.GLOBAL_DASHBOARD_BANNER_SCHOOL_ID
        ) {
            onResult(
                false,
                if (isEn) "Invalid target school code." else "Kode sekolah tujuan tidak valid."
            )
            return
        }

        viewModelScope.launch {
            val matchingReg = repository.getSchoolByCode(cleanCode)
                ?: repository.getAllSchoolRegistrationsList().firstOrNull {
                    it.generatedSchoolCode.equals(cleanCode, ignoreCase = true)
                }

            if (matchingReg != null && !matchingReg.status.equals("APPROVED", ignoreCase = true)) {
                onResult(
                    false,
                    if (isEn) {
                        "School $cleanCode is not active (Status: ${matchingReg.status})."
                    } else {
                        "Sekolah $cleanCode belum berstatus aktif (Status: ${matchingReg.status})."
                    }
                )
                return@launch
            }

            val remotePair = _remoteSchoolProfiles.value[cleanCode]
            val current = _schoolProfile.value
            val (resolvedProfile, resolvedUpdatedAt) = when {
                current.tenantCode.equals(cleanCode, ignoreCase = true) -> {
                    current.copy(tenantCode = cleanCode) to getProfileUpdatedAt(cleanCode)
                }
                remotePair != null -> {
                    remotePair.first.copy(tenantCode = cleanCode) to maxOf(remotePair.second, getProfileUpdatedAt(cleanCode))
                }
                matchingReg != null -> {
                    buildProfileForSchool(matchingReg).copy(tenantCode = cleanCode) to getProfileUpdatedAt(cleanCode)
                }
                cleanCode == "SRT1-KDR" -> {
                    SchoolProfile() to getProfileUpdatedAt("SRT1-KDR")
                }
                else -> {
                    val option = availableSchoolsForSwitch.value.firstOrNull {
                        it.tenantCode.equals(cleanCode, ignoreCase = true)
                    }
                    SchoolProfile(
                        schoolName = option?.schoolName?.ifBlank { cleanCode } ?: cleanCode,
                        shortName = option?.schoolName?.ifBlank { cleanCode } ?: cleanCode,
                        city = option?.city?.ifBlank { "Indonesia" } ?: "Indonesia",
                        tenantCode = cleanCode
                    ) to getProfileUpdatedAt(cleanCode)
                }
            }

            persistSchoolProfile(resolvedProfile, markCustomized = false, updatedAt = resolvedUpdatedAt)

            if (isUnitTestEnvironment() || !PocketBaseConfig.isConfigured(getApplication())) {
                onResult(
                    true,
                    if (isEn) {
                        "Switched to ${resolvedProfile.schoolName} ($cleanCode). Student data & activities now follow this school."
                    } else {
                        "Beralih ke ${resolvedProfile.schoolName} ($cleanCode). Data siswa & aktivitas kini masuk ke sekolah ini."
                    }
                )
                return@launch
            }

            _isSwitchingSchool.value = true
            _isSyncing.value = true
            val syncRes = runUnifiedSchoolCloudSync(cleanCode)
            _isSyncing.value = false
            _isSwitchingSchool.value = false

            val syncedName = _schoolProfile.value.schoolName.ifBlank { resolvedProfile.schoolName }
            if (syncRes.isSuccess) {
                val msg = if (isEn) {
                    "Switched to $syncedName ($cleanCode) & synced with PocketBase!"
                } else {
                    "Berhasil masuk ke $syncedName ($cleanCode) & tersinkron PocketBase!"
                }
                _cloudSyncMessage.value = msg
                onResult(true, msg)
            } else {
                val msg = if (isEn) {
                    "Switched to $syncedName ($cleanCode) locally (cloud sync pending)."
                } else {
                    "Beralih ke $syncedName ($cleanCode) di perangkat (sinkronisasi cloud tertunda)."
                }
                onResult(true, msg)
            }
        }
    }

    // Raw global flows for SuperAdmin
    val allGlobalStudents: Flow<List<ChildStudent>> = repository.allStudents
    val allGlobalWaliAccounts: Flow<List<WaliAccount>> = repository.allWaliAccounts

    // Multi-tenant isolated students:
    // SuperAdmin -> melihat semua siswa secara global
    // Admin Sekolah / Wali Asuh -> hanya melihat siswa pada sekolah aktif (tenantCode)
    val students: StateFlow<List<ChildStudent>> = combine(
        repository.allStudents,
        _schoolProfile,
        _currentUserRole,
        _currentUsername,
        _waliName
    ) { studentList, profile, role, username, waliName ->
        val scoped = if (role == UserRole.SUPERADMIN) {
            studentList
        } else {
            val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
            studentList.filter { it.schoolId.equals(tenant, ignoreCase = true) }
        }
        if (role == UserRole.WALI) {
            TandemWaliHelper.sortStudentsClaimedFirst(scoped, username, waliName)
        } else {
            scoped.sortedBy { it.name.trim().lowercase(Locale.ROOT) }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Multi-tenant isolated wali accounts:
    // SuperAdmin -> melihat semua akun wali secara global
    // Admin Sekolah / Wali Asuh -> hanya melihat akun wali pada sekolah aktif (tenantCode)
    val waliAccounts: StateFlow<List<WaliAccount>> = combine(
        repository.allWaliAccounts,
        _schoolProfile,
        _currentUserRole
    ) { accounts, profile, role ->
        if (role == UserRole.SUPERADMIN) {
            accounts
        } else {
            val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
            accounts.filter { it.schoolId.equals(tenant, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Akun Wali Asuh yang sedang aktif login di sesi aplikasi saat ini (terisolasi per sekolah aktif)
    val currentWaliAccount: StateFlow<WaliAccount?> = combine(
        waliAccounts,
        _currentUsername,
        _waliName
    ) { accounts, username, name ->
        if (!username.isNullOrBlank()) {
            accounts.firstOrNull { it.username.equals(username, ignoreCase = true) }
        } else {
            accounts.firstOrNull { it.name.equals(name, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val isAnakAdminSekolah: StateFlow<Boolean> = combine(
        _currentUserRole,
        currentWaliAccount
    ) { role, account ->
        role == UserRole.WALI && account?.isAnakAdminSekolah() == true
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    val isAnakAdminPenyematan: StateFlow<Boolean> = combine(
        _currentUserRole,
        currentWaliAccount
    ) { role, account ->
        role == UserRole.WALI && account?.isAnakAdminPenyematan() == true
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    // Multi-tenant isolated medical records:
    val allRecords: StateFlow<List<MedicalRecord>> = combine(
        repository.allRecords,
        students,
        _currentUserRole
    ) { records, tenantStudents, role ->
        if (role == UserRole.SUPERADMIN) {
            records
        } else {
            val validStudentIds = tenantStudents.map { it.id }.toSet()
            records.filter { it.studentId in validStudentIds }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activePlans: StateFlow<List<MedicalRecord>> = combine(
        repository.activePlans,
        students,
        _currentUserRole
    ) { plans, tenantStudents, role ->
        if (role == UserRole.SUPERADMIN) {
            plans
        } else {
            val validStudentIds = tenantStudents.map { it.id }.toSet()
            plans.filter { it.studentId in validStudentIds }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val completedRecords: StateFlow<List<MedicalRecord>> = combine(
        repository.completedRecords,
        students,
        _currentUserRole
    ) { records, tenantStudents, role ->
        if (role == UserRole.SUPERADMIN) {
            records
        } else {
            val validStudentIds = tenantStudents.map { it.id }.toSet()
            records.filter { it.studentId in validStudentIds }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val pendingControlRecords: StateFlow<List<MedicalRecord>> = combine(
        repository.pendingControlRecords,
        students,
        _currentUserRole
    ) { records, tenantStudents, role ->
        if (role == UserRole.SUPERADMIN) {
            records
        } else {
            val validStudentIds = tenantStudents.map { it.id }.toSet()
            records.filter { it.studentId in validStudentIds }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Multi-tenant isolated shift messages (Operan Jaga Antar-Shift Wali Asuh):
    val shiftMessages: StateFlow<List<ShiftMessage>> = combine(
        repository.allShiftMessages,
        _schoolProfile,
        _currentUserRole
    ) { messages, profile, role ->
        if (role == UserRole.SUPERADMIN) {
            messages
        } else {
            val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
            messages.filter { it.schoolId.equals(tenant, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Multi-tenant isolated haid records (Pendataan Siklus & Fiqih Haid Siswi Asrama):
    val allHaidRecords: StateFlow<List<HaidRecord>> = combine(
        repository.allHaidRecords,
        _schoolProfile,
        _currentUserRole
    ) { records, profile, role ->
        if (role == UserRole.SUPERADMIN) {
            records
        } else {
            val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
            records.filter { it.schoolId.equals(tenant, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val autoCompletedHaidIds = java.util.Collections.synchronizedSet(mutableSetOf<Long>())

    val activeHaidRecords: StateFlow<List<HaidRecord>> = combine(
        allHaidRecords,
        students
    ) { records, _ ->
        val expiredRecords = records.filter { it.status == "HAID" && it.endDate == null && it.isAutoCompletedByLimit }
        if (expiredRecords.isNotEmpty()) {
            viewModelScope.launch {
                expiredRecords.forEach { rec ->
                    if (autoCompletedHaidIds.add(rec.id)) {
                        val autoEnd = rec.effectiveEndDate ?: System.currentTimeMillis()
                        repository.completeHaidRecord(rec.id, autoEnd, "SUCI_AUTO")
                        if (!isUnitTestEnvironment()) {
                            repository.getHaidRecordById(rec.id)?.let { updated ->
                                PocketBaseSyncManager.uploadSingleHaidRecord(getApplication(), updated)
                            }
                        }
                    }
                }
            }
        }
        records.filter { it.isActive }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val suciRecords: StateFlow<List<HaidRecord>> = combine(
        allHaidRecords,
        students
    ) { records, _ ->
        records
            .filter { !it.isActive }
            .sortedByDescending { it.effectiveEndDate ?: it.endDate ?: it.startDate }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun saveHaidRecord(record: HaidRecord, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            val activeSchool = record.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val assignedId = if (record.id > 0L) record.id else PocketBaseSyncManager.generateCloudSafeId()
            val now = System.currentTimeMillis()
            val stamped = record.copy(
                id = assignedId,
                schoolId = activeSchool,
                lastCheckedInAt = record.lastCheckedInAt ?: if (record.status == "HAID" && record.endDate == null) now else null,
                lastCheckInBy = record.lastCheckInBy.ifBlank { record.waliName.ifBlank { _waliName.value.ifBlank { "Wali Asuh" } } }
            )
            repository.insertHaidRecord(stamped)
            onComplete()
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleHaidRecord(getApplication(), stamped)
            }
        }
    }

    fun updateHaidRecord(record: HaidRecord, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            val updated = record.copy(updatedAt = System.currentTimeMillis())
            repository.updateHaidRecord(updated)
            onComplete()
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleHaidRecord(getApplication(), updated)
            }
        }
    }

    fun checkInHaidRecord(
        id: Long,
        checkedInBy: String = _waliName.value.ifBlank { "Wali Asuh" },
        checkedInAt: Long = System.currentTimeMillis(),
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val actor = checkedInBy.ifBlank { "Wali Asuh" }
            repository.checkInHaidRecord(id, checkedInAt, actor)
            onComplete()
            if (!isUnitTestEnvironment()) {
                repository.getHaidRecordById(id)?.let { updated ->
                    PocketBaseSyncManager.uploadSingleHaidRecord(getApplication(), updated)
                }
            }
        }
    }

    fun completeHaidRecord(id: Long, endDate: Long = System.currentTimeMillis(), onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.completeHaidRecord(id, endDate, "SUCI")
            onComplete()
            if (!isUnitTestEnvironment()) {
                repository.getHaidRecordById(id)?.let { updated ->
                    PocketBaseSyncManager.uploadSingleHaidRecord(getApplication(), updated)
                }
            }
        }
    }

    fun deleteHaidRecord(record: HaidRecord, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteHaidRecord(record)
            onComplete()
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.deleteRemoteHaidRecord(getApplication(), record.id)
            }
        }
    }

    // Multi-tenant isolated fasting sessions & records (Pendataan Puasa Siswa Asrama):
    val fastingSessions: StateFlow<List<FastingSession>> = combine(
        repository.allFastingSessions,
        _schoolProfile,
        _currentUserRole
    ) { sessions, profile, role ->
        if (role == UserRole.SUPERADMIN) {
            sessions
        } else {
            val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
            sessions.filter { it.schoolId.equals(tenant, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val fastingRecords: StateFlow<List<FastingRecord>> = combine(
        repository.allFastingRecords,
        _schoolProfile,
        _currentUserRole
    ) { records, profile, role ->
        if (role == UserRole.SUPERADMIN) {
            records
        } else {
            val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
            records.filter { it.schoolId.equals(tenant, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // Multi-tenant isolated Jadwal Kerja Wali Asuh (per sekolah masing-masing):
    val schoolShiftCodes: StateFlow<List<WaliShiftCode>> = combine(
        repository.allWaliShiftCodes,
        _schoolProfile
    ) { codes, profile ->
        val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
        val customForSchool = codes
            .filter { it.schoolId.equals(tenant, ignoreCase = true) }
            .sortedWith(compareByDescending<WaliShiftCode> { it.updatedAt }.thenBy { it.id })
            .distinctBy { WaliScheduleHelper.normalizeCode(it.code) }
        if (customForSchool.isNotEmpty()) {
            customForSchool.sortedWith(compareBy<WaliShiftCode> { it.sortOrder }.thenBy { it.code })
        } else {
            WaliScheduleHelper.defaultShiftCodes(tenant)
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val schoolScheduleEntries: StateFlow<List<WaliScheduleEntry>> = combine(
        repository.allWaliScheduleEntries,
        _schoolProfile
    ) { entries, profile ->
        val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
        entries
            .filter { it.schoolId.equals(tenant, ignoreCase = true) }
            .sortedWith(compareBy<WaliScheduleEntry> { it.sortOrder }.thenBy { it.waliName.lowercase() })
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun createFastingSession(
        title: String,
        sessionDate: Long,
        description: String = "",
        onComplete: (FastingSession?) -> Unit = {}
    ) {
        val role = _currentUserRole.value
        if (role == UserRole.NOT_LOGGED_IN) {
            onComplete(null)
            return
        }
        viewModelScope.launch {
            val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val now = System.currentTimeMillis()
            val creator = when (role) {
                UserRole.ADMIN, UserRole.SUPERADMIN ->
                    _schoolProfile.value.adminName.ifBlank { _waliName.value.ifBlank { "Admin Sekolah" } }
                UserRole.WALI, UserRole.GURU_NGAJI, UserRole.PETUGAS_KESEHATAN ->
                    _waliName.value.ifBlank { "Wali Asuh" }
                UserRole.PARENT, UserRole.NOT_LOGGED_IN -> "Wali Asuh"
            }
            val newSession = FastingSession(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                title = title.trim(),
                sessionDate = sessionDate,
                description = description.trim(),
                isActive = true,
                createdBy = creator,
                schoolId = activeSchool,
                createdAt = now,
                updatedAt = now
            )
            repository.insertFastingSession(newSession)
            onComplete(newSession)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleFastingSession(getApplication(), newSession)
            }
        }
    }

    fun toggleFastingSessionActive(session: FastingSession, onComplete: () -> Unit = {}) {
        if (_currentUserRole.value != UserRole.ADMIN && _currentUserRole.value != UserRole.SUPERADMIN) {
            onComplete()
            return
        }
        viewModelScope.launch {
            val updated = session.copy(
                isActive = !session.isActive,
                updatedAt = System.currentTimeMillis()
            )
            repository.updateFastingSession(updated)
            onComplete()
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleFastingSession(getApplication(), updated)
            }
        }
    }

    fun deleteFastingSession(session: FastingSession, onComplete: () -> Unit = {}) {
        if (_currentUserRole.value != UserRole.ADMIN && _currentUserRole.value != UserRole.SUPERADMIN) {
            onComplete()
            return
        }
        viewModelScope.launch {
            repository.deleteFastingSession(session)
            onComplete()
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.deleteRemoteFastingSession(getApplication(), session.id)
            }
        }
    }

    private val fastingRegisterMutex = kotlinx.coroutines.sync.Mutex()
    private val sholatSaveMutex = kotlinx.coroutines.sync.Mutex()

    fun registerStudentForFasting(
        session: FastingSession,
        student: ChildStudent,
        onResult: (added: Boolean, message: String) -> Unit
    ) {
        viewModelScope.launch {
            var createdRecord: FastingRecord? = null
            var resultMessage = ""
            fastingRegisterMutex.lock()
            try {
                val existingInSession = repository.getFastingRecordsBySessionList(session.id)
                val studentCleanNik = com.example.util.StudentCsvParser.cleanDigitsOnly(student.nik)
                val alreadyRegistered = existingInSession.any { rec ->
                    val recCleanNik = com.example.util.StudentCsvParser.cleanDigitsOnly(rec.studentNik)
                    (student.id > 0L && rec.studentId == student.id) ||
                        (studentCleanNik.isNotBlank() && recCleanNik == studentCleanNik) ||
                        (student.nis.isNotBlank() && rec.studentNis.equals(student.nis, ignoreCase = true))
                }
                val s = AppLanguageManager.getStrings(getApplication()).nav
                if (alreadyRegistered) {
                    resultMessage = s.vmFastingAlreadyRegistered(student.name, session.title)
                } else {
                    val activeSchool = session.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
                    val now = System.currentTimeMillis()
                    val resolvedJenjang = FastingJenjangHelper.resolveJenjang(student)
                    val record = FastingRecord(
                        id = PocketBaseSyncManager.generateCloudSafeId(),
                        sessionId = session.id,
                        sessionTitle = session.title,
                        sessionDate = session.sessionDate,
                        studentId = student.id,
                        studentName = student.name,
                        studentNik = studentCleanNik,
                        studentNis = student.nis,
                        studentClass = student.classGrade,
                        studentDorm = student.dormitory,
                        studentJenjang = resolvedJenjang,
                        isSahurChecked = false,
                        isBukaChecked = false,
                        waliName = _waliName.value.ifBlank { "Wali Asuh" },
                        schoolId = activeSchool,
                        createdAt = now,
                        updatedAt = now
                    )
                    repository.insertFastingRecord(record)
                    createdRecord = record
                    resultMessage = s.vmFastingRegisteredSuccess(student.name, resolvedJenjang)
                }
            } finally {
                fastingRegisterMutex.unlock()
            }
            val recToUpload = createdRecord
            if (recToUpload == null) {
                onResult(false, resultMessage)
                return@launch
            }
            onResult(true, resultMessage)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleFastingRecord(getApplication(), recToUpload)
            }
        }
    }

    fun toggleFastingSahur(record: FastingRecord) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val newState = !record.isSahurChecked
            val updated = record.copy(
                isSahurChecked = newState,
                sahurCheckedAt = if (newState) now else null,
                sahurCheckedBy = if (newState) _waliName.value.ifBlank { "Wali Asuh" } else "",
                updatedAt = now
            )
            repository.updateFastingRecord(updated)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleFastingRecord(getApplication(), updated)
            }
        }
    }

    fun toggleFastingBuka(record: FastingRecord) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val newState = !record.isBukaChecked
            val updated = record.copy(
                isBukaChecked = newState,
                bukaCheckedAt = if (newState) now else null,
                bukaCheckedBy = if (newState) _waliName.value.ifBlank { "Wali Asuh" } else "",
                updatedAt = now
            )
            repository.updateFastingRecord(updated)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleFastingRecord(getApplication(), updated)
            }
        }
    }

    fun deleteFastingRecord(record: FastingRecord) {
        viewModelScope.launch {
            val activeSchool = record.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val dateTs = record.sessionDate.takeIf { it > 0L } ?: record.createdAt
            val summary = "${record.sessionTitle.ifBlank { "Sesi Puasa" }} • ${DateUtils.formatShortDate(dateTs)}"
            val log = createAndRecordDeletionLog(
                category = DeletionLog.CATEGORY_PUASA,
                studentId = record.studentId,
                studentName = record.studentName,
                studentClass = record.studentClass,
                recordId = record.id,
                deletedSummary = summary,
                schoolId = activeSchool
            )
            repository.deleteFastingRecord(record)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.deleteRemoteFastingRecord(getApplication(), record.id)
                PocketBaseSyncManager.uploadSingleDeletionLog(getApplication(), log)
            }
        }
    }

    fun syncFastingOnlineQuietly() {
        if (isUnitTestEnvironment()) return
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            PocketBaseSyncManager.syncFastingOnlineQuietly(getApplication(), activeSchool, repository)
        }
    }

    // Multi-tenant isolated Mengaji Berkelanjutan records (melekat pada siswa):
    val mengajiRecords: StateFlow<List<MengajiRecord>> = combine(
        repository.allMengajiRecords,
        _schoolProfile,
        _currentUserRole
    ) { records, profile, role ->
        if (role == UserRole.SUPERADMIN) {
            records
        } else {
            val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
            records.filter { it.schoolId.equals(tenant, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun saveMengajiRecord(
        student: ChildStudent,
        sessionDate: Long,
        bookType: String,
        jilidOrJuz: String,
        pageOrVerse: String,
        fluencyStatus: String,
        notes: String = "",
        existingRecordId: Long? = null,
        onComplete: (Boolean, MengajiRecord?) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val activeSchool = student.schoolId.ifBlank {
                _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            }
            val cleanNik = com.example.util.StudentCsvParser.cleanDigitsOnly(student.nik)
            val resolvedJenjang = FastingJenjangHelper.resolveJenjang(student)
            val cleanPage = pageOrVerse.trim().ifBlank { "Hal. 1" }
            val parsedStart = MengajiHelper.extractStartingPageNumber(cleanPage)
            val parsedEnd = MengajiHelper.extractEndingPageNumber(cleanPage)
            val signerName = _waliName.value.trim().ifBlank {
                if (_currentUserRole.value == UserRole.GURU_NGAJI) "Guru Ngaji" else "Wali Asuh"
            }

            val record = if (existingRecordId != null && existingRecordId > 0L) {
                val existing = repository.getAllMengajiRecordsList().firstOrNull { it.id == existingRecordId }
                MengajiRecord(
                    id = existingRecordId,
                    studentId = student.id,
                    studentName = student.name,
                    studentNik = cleanNik,
                    studentNis = student.nis,
                    studentClass = student.classGrade,
                    studentDorm = student.dormitory,
                    studentJenjang = resolvedJenjang,
                    sessionDate = sessionDate,
                    bookType = bookType.trim().ifBlank { "Iqro'" },
                    jilidOrJuz = jilidOrJuz.trim().ifBlank { "Jilid 1" },
                    pageOrVerse = cleanPage,
                    startPage = parsedStart,
                    endPage = parsedEnd,
                    fluencyStatus = fluencyStatus,
                    notes = notes.trim(),
                    waliName = signerName,
                    schoolId = existing?.schoolId?.ifBlank { activeSchool } ?: activeSchool,
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = now
                )
            } else {
                MengajiRecord(
                    id = PocketBaseSyncManager.generateCloudSafeId(),
                    studentId = student.id,
                    studentName = student.name,
                    studentNik = cleanNik,
                    studentNis = student.nis,
                    studentClass = student.classGrade,
                    studentDorm = student.dormitory,
                    studentJenjang = resolvedJenjang,
                    sessionDate = sessionDate,
                    bookType = bookType.trim().ifBlank { "Iqro'" },
                    jilidOrJuz = jilidOrJuz.trim().ifBlank { "Jilid 1" },
                    pageOrVerse = cleanPage,
                    startPage = parsedStart,
                    endPage = parsedEnd,
                    fluencyStatus = fluencyStatus,
                    notes = notes.trim(),
                    waliName = signerName,
                    schoolId = activeSchool,
                    createdAt = now,
                    updatedAt = now
                )
            }

            repository.insertMengajiRecord(record)
            onComplete(true, record)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleMengajiRecord(getApplication(), record)
            }
        }
    }

    fun deleteMengajiRecord(record: MengajiRecord) {
        if (_currentUserRole.value == UserRole.GURU_NGAJI || _currentUserRole.value == UserRole.PARENT) {
            return
        }
        viewModelScope.launch {
            val activeSchool = record.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val summary = "${MengajiHelper.formatCompactPosition(record)} (${MengajiHelper.fluencyLabel(record.fluencyStatus, false)}, ${DateUtils.formatShortDate(record.sessionDate)})"
            val log = createAndRecordDeletionLog(
                category = DeletionLog.CATEGORY_MENGAJI,
                studentId = record.studentId,
                studentName = record.studentName,
                studentClass = record.studentClass,
                recordId = record.id,
                deletedSummary = summary,
                schoolId = activeSchool
            )
            repository.deleteMengajiRecord(record)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.deleteRemoteMengajiRecord(getApplication(), record.id)
                PocketBaseSyncManager.uploadSingleDeletionLog(getApplication(), log)
            }
        }
    }

    // Multi-tenant isolated Absen Sholat 5 Waktu records:
    val sholatRecords: StateFlow<List<SholatRecord>> = combine(
        repository.allSholatRecords,
        _schoolProfile,
        _currentUserRole
    ) { records, profile, role ->
        if (role == UserRole.SUPERADMIN) {
            records
        } else {
            val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
            records.filter { it.schoolId.equals(tenant, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun syncSholatOnlineQuietly() {
        if (isUnitTestEnvironment()) return
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            PocketBaseSyncManager.syncSholatOnlineQuietly(getApplication(), activeSchool, repository)
        }
    }

    fun saveSholatRecord(
        student: ChildStudent,
        dateKey: String,
        waktu: SholatWaktu,
        status: SholatStatus,
        disciplineTag: SholatDisciplineTag = SholatDisciplineTag.NONE,
        notes: String = "",
        inputMethod: String = SholatHelper.METHOD_MANUAL,
        onComplete: (Boolean, SholatRecord?) -> Unit = { _, _ -> }
    ) {
        if (_currentUserRole.value == UserRole.PARENT || _currentUserRole.value == UserRole.NOT_LOGGED_IN) {
            onComplete(false, null)
            return
        }
        viewModelScope.launch {
            val savedRecord: SholatRecord
            sholatSaveMutex.lock()
            try {
                val now = System.currentTimeMillis()
                val activeSchool = student.schoolId.ifBlank {
                    _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
                }
                val cleanDateKey = dateKey.trim().ifBlank { SholatHelper.todayDateKey(now) }
                val existing = repository.getSholatRecordByStudentDateWaktu(student.id, cleanDateKey, waktu.code)
                val recordId = SholatHelper.deterministicId(activeSchool, student.id, cleanDateKey, waktu)
                val cleanNik = com.example.util.StudentCsvParser.cleanDigitsOnly(student.nik)
                val resolvedJenjang = FastingJenjangHelper.resolveJenjang(student)
                val signerName = _waliName.value.trim().ifBlank { "Wali Asuh" }
                val signerUser = _currentUsername.value.orEmpty().trim()
                val safeDiscipline = if (status == SholatStatus.JAMAAH) disciplineTag.code else ""

                val record = SholatRecord(
                    id = recordId,
                    dateKey = cleanDateKey,
                    dateMillis = SholatHelper.startOfDayMillis(cleanDateKey),
                    waktu = waktu.code,
                    status = status.code,
                    disciplineTag = safeDiscipline,
                    studentId = student.id,
                    studentName = student.name,
                    studentNik = cleanNik,
                    studentNis = student.nis,
                    studentClass = student.classGrade,
                    studentDorm = student.dormitory,
                    studentJenjang = resolvedJenjang,
                    notes = notes.trim(),
                    inputMethod = inputMethod.ifBlank { SholatHelper.METHOD_MANUAL },
                    recordedBy = signerName,
                    recordedByUsername = signerUser,
                    schoolId = activeSchool,
                    createdAt = existing?.createdAt ?: now,
                    updatedAt = now
                )
                repository.insertSholatRecord(record)
                savedRecord = record
            } finally {
                sholatSaveMutex.unlock()
            }
            onComplete(true, savedRecord)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleSholatRecord(getApplication(), savedRecord)
            }
        }
    }

    fun markUnmarkedSholatAsJamaah(
        students: List<ChildStudent>,
        dateKey: String,
        waktu: SholatWaktu,
        autoApplyUdzurHaidForActiveFemale: Boolean = true,
        notes: String = "",
        onComplete: (jamaahSavedCount: Int, autoHaidCount: Int) -> Unit = { _, _ -> }
    ) {
        if (_currentUserRole.value == UserRole.PARENT || _currentUserRole.value == UserRole.NOT_LOGGED_IN) {
            onComplete(0, 0)
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val cleanDateKey = dateKey.trim().ifBlank { SholatHelper.todayDateKey(now) }
            val activeSchoolDefault = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val existingForSchool = repository.getSholatRecordsBySchoolList(activeSchoolDefault)
            val existingMatrix = SholatHelper.buildDailyMatrix(existingForSchool, cleanDateKey)
            val haidForSchool = if (autoApplyUdzurHaidForActiveFemale) {
                repository.getHaidRecordsBySchoolList(activeSchoolDefault)
            } else {
                emptyList()
            }

            val signerName = _waliName.value.trim().ifBlank { "Wali Asuh" }
            val signerUser = _currentUsername.value.orEmpty().trim()
            val dayMillis = SholatHelper.startOfDayMillis(cleanDateKey)

            val batch = mutableListOf<SholatRecord>()
            var jamaahCount = 0
            var haidCount = 0

            students.filter { !StudentReligionHelper.isNonMuslimWorship(it) }.forEach { st ->
                val already = existingMatrix[st.id]?.get(waktu)
                if (already == null) {
                    val activeSchool = st.schoolId.ifBlank { activeSchoolDefault }
                    val activeHaid = if (autoApplyUdzurHaidForActiveFemale) {
                        SholatHelper.findActiveHaidOnDate(st, haidForSchool, cleanDateKey)
                    } else {
                        null
                    }
                    val targetStatus = if (activeHaid != null) {
                        haidCount++
                        SholatStatus.UDZUR_HAID
                    } else {
                        jamaahCount++
                        SholatStatus.JAMAAH
                    }
                    val method = if (activeHaid != null) SholatHelper.METHOD_AUTO_HAID else SholatHelper.METHOD_BULK_JAMAAH
                    val recordId = SholatHelper.deterministicId(activeSchool, st.id, cleanDateKey, waktu)
                    batch.add(
                        SholatRecord(
                            id = recordId,
                            dateKey = cleanDateKey,
                            dateMillis = dayMillis,
                            waktu = waktu.code,
                            status = targetStatus.code,
                            disciplineTag = "",
                            studentId = st.id,
                            studentName = st.name,
                            studentNik = com.example.util.StudentCsvParser.cleanDigitsOnly(st.nik),
                            studentNis = st.nis,
                            studentClass = st.classGrade,
                            studentDorm = st.dormitory,
                            studentJenjang = FastingJenjangHelper.resolveJenjang(st),
                            notes = notes.trim(),
                            inputMethod = method,
                            recordedBy = signerName,
                            recordedByUsername = signerUser,
                            schoolId = activeSchool,
                            createdAt = now,
                            updatedAt = now
                        )
                    )
                }
            }

            if (batch.isNotEmpty()) {
                repository.insertAllSholatRecords(batch)
            }
            onComplete(jamaahCount, haidCount)
            if (batch.isNotEmpty() && !isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSholatRecords(getApplication(), batch)
            }
        }
    }

    fun deleteSholatRecord(record: SholatRecord) {
        if (_currentUserRole.value == UserRole.PARENT || _currentUserRole.value == UserRole.NOT_LOGGED_IN) {
            return
        }
        viewModelScope.launch {
            val activeSchool = record.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val waktuLabel = SholatWaktu.fromCode(record.waktu).label(false)
            val statusLabel = SholatStatus.fromCode(record.status).label(false)
            val summary = "$waktuLabel • $statusLabel (${record.dateKey})"
            val log = createAndRecordDeletionLog(
                category = DeletionLog.CATEGORY_SHOLAT,
                studentId = record.studentId,
                studentName = record.studentName,
                studentClass = record.studentClass,
                recordId = record.id,
                deletedSummary = summary,
                schoolId = activeSchool
            )
            repository.deleteSholatRecord(record)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.deleteRemoteSholatRecord(getApplication(), record.id)
                PocketBaseSyncManager.uploadSingleDeletionLog(getApplication(), log)
            }
        }
    }

    fun syncShiftMessagesOnlineQuietly() {
        if (isUnitTestEnvironment()) return
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            PocketBaseSyncManager.syncShiftMessagesOnlineQuietly(getApplication(), activeSchool, repository)
        }
    }

    // Multi-tenant isolated Parent Visit (Kunjungan Orang Tua) sessions & attendance records:
    val visitSessions: StateFlow<List<VisitSession>> = combine(
        repository.allVisitSessions,
        _schoolProfile,
        _currentUserRole
    ) { sessions, profile, role ->
        if (role == UserRole.SUPERADMIN) {
            sessions
        } else {
            val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
            sessions.filter { it.schoolId.equals(tenant, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val waliVisibleVisitSessions: StateFlow<List<VisitSession>> = combine(
        visitSessions,
        _currentUserRole,
        isAnakAdminSekolah
    ) { sessions, role, isAnakAdmin ->
        if (role == UserRole.ADMIN || role == UserRole.SUPERADMIN || isAnakAdmin) {
            sessions
        } else {
            sessions.filter { it.publishedToWali || it.publishedToParent }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val parentVisibleVisitSessions: StateFlow<List<VisitSession>> = combine(
        visitSessions,
        _currentUserRole
    ) { sessions, _ ->
        sessions.filter { it.publishedToParent }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val visitRecords: StateFlow<List<VisitRecord>> = combine(
        repository.allVisitRecords,
        _schoolProfile,
        _currentUserRole
    ) { records, profile, role ->
        if (role == UserRole.SUPERADMIN) {
            records
        } else {
            val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
            records.filter { it.schoolId.equals(tenant, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val visitConfirmations: StateFlow<List<VisitConfirmation>> = combine(
        repository.allVisitConfirmations,
        _schoolProfile,
        _currentUserRole
    ) { confirmations, profile, role ->
        if (role == UserRole.SUPERADMIN) {
            confirmations
        } else {
            val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
            confirmations.filter { it.schoolId.equals(tenant, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val visitSessionSwaps: StateFlow<List<VisitSessionSwap>> = combine(
        repository.allVisitSessionSwaps,
        _schoolProfile,
        _currentUserRole
    ) { swaps, profile, role ->
        if (role == UserRole.SUPERADMIN) {
            swaps
        } else {
            val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
            swaps.filter { it.schoolId.equals(tenant, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    // ==========================================
    // HUBUNGAN ORANG TUA (ANAK BINAAN, KARTU AKSES, IZIN & CHAT 2 ARAH)
    // ==========================================
    val parentAccessLinks: StateFlow<List<ParentAccessLink>> = combine(
        repository.allParentAccessLinks,
        _schoolProfile,
        _currentUserRole
    ) { links, profile, role ->
        if (role == UserRole.SUPERADMIN) {
            links
        } else {
            val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
            links.filter { it.schoolId.equals(tenant, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val parentMessages: StateFlow<List<ParentMessage>> = combine(
        repository.allParentMessages,
        _schoolProfile,
        _currentUserRole
    ) { messages, profile, role ->
        if (role == UserRole.SUPERADMIN) {
            messages
        } else {
            val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
            messages.filter { it.schoolId.equals(tenant, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val parentExpectations: StateFlow<List<ParentExpectation>> = combine(
        repository.allParentExpectations,
        _schoolProfile,
        _currentUserRole
    ) { expectations, profile, role ->
        if (role == UserRole.SUPERADMIN) {
            expectations
        } else {
            val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
            expectations.filter { it.schoolId.equals(tenant, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeParentAccessLink: StateFlow<ParentAccessLink?> = combine(
        parentAccessLinks,
        _currentUserRole,
        _currentUsername,
        _currentParentStudentId
    ) { links, role, username, studentId ->
        if (role != UserRole.PARENT) {
            null
        } else {
            links.firstOrNull { studentId > 0L && it.studentId == studentId }
                ?: links.firstOrNull { !username.isNullOrBlank() && it.username.equals(username.trim(), ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val forcedPasswordChangeState: StateFlow<ForcedPasswordChangeState> = combine(
        combine(
            _currentUserRole,
            _currentUsername,
            _waliName,
            _sessionLoginCredentialHint
        ) { role, username, displayName, hint ->
            listOf(role, username.orEmpty(), displayName, hint)
        },
        combine(schoolRegistrations, _schoolProfile) { regs, profile -> regs to profile },
        currentWaliAccount,
        activeParentAccessLink
    ) { meta, schoolPair, waliAccount, parentLink ->
        val role = meta[0] as UserRole
        val cleanUsername = (meta[1] as String).trim()
        val displayName = (meta[2] as String).trim()
        @Suppress("UNCHECKED_CAST")
        val hint = meta[3] as? Pair<String, String>
        val regs = schoolPair.first
        val profile = schoolPair.second

        if (role == UserRole.NOT_LOGGED_IN ||
            role == UserRole.SUPERADMIN ||
            cleanUsername.equals("superadmin", ignoreCase = true) ||
            cleanUsername.equals("anaksuperadmin", ignoreCase = true)
        ) {
            ForcedPasswordChangeState(required = false)
        } else {
            val hintedPass = hint?.let { (u, p) ->
                if (u.equals(cleanUsername, ignoreCase = true) ||
                    (waliAccount != null && (u.equals(waliAccount.name.trim(), ignoreCase = true) ||
                        (waliAccount.phone.isNotBlank() && u.equals(waliAccount.phone.trim(), ignoreCase = true))))
                ) {
                    p
                } else {
                    null
                }
            }

            val resolvedPassword: String
            val resolvedUsername: String
            val resolvedDisplayName: String

            when (role) {
                UserRole.ADMIN -> {
                    val matchedReg = regs.firstOrNull {
                        cleanUsername.isNotBlank() && it.generatedAdminUsername.equals(cleanUsername, ignoreCase = true)
                    } ?: regs.firstOrNull {
                        profile.tenantCode.isNotBlank() && it.generatedSchoolCode.equals(profile.tenantCode, ignoreCase = true)
                    }
                    resolvedUsername = matchedReg?.generatedAdminUsername?.ifBlank { cleanUsername } ?: cleanUsername
                    resolvedDisplayName = matchedReg?.picName?.takeIf { it.isNotBlank() }
                        ?: displayName.ifBlank { resolvedUsername }
                    resolvedPassword = matchedReg?.generatedAdminPassword?.takeIf { it.isNotBlank() }
                        ?: if (resolvedUsername.equals("ekowahyudiadmin", ignoreCase = true)) {
                            "Woyowoyo12@"
                        } else {
                            hintedPass.orEmpty()
                        }
                }
                UserRole.PARENT -> {
                    resolvedUsername = parentLink?.username?.ifBlank { cleanUsername } ?: cleanUsername
                    resolvedDisplayName = parentLink?.parentName?.takeIf { it.isNotBlank() }
                        ?: displayName.ifBlank { resolvedUsername }
                    resolvedPassword = parentLink?.password?.takeIf { it.isNotBlank() }
                        ?: hintedPass.orEmpty()
                }
                else -> {
                    resolvedUsername = waliAccount?.username?.ifBlank { cleanUsername } ?: cleanUsername
                    resolvedDisplayName = waliAccount?.name?.takeIf { it.isNotBlank() }
                        ?: displayName.ifBlank { resolvedUsername }
                    resolvedPassword = waliAccount?.password?.takeIf { it.isNotBlank() }
                        ?: hintedPass.orEmpty()
                }
            }

            val mustChange = PasswordGenerator.isSystemGeneratedPassword(resolvedPassword)
            ForcedPasswordChangeState(
                required = mustChange,
                role = role,
                username = resolvedUsername,
                displayName = resolvedDisplayName,
                currentPassword = resolvedPassword
            )
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, ForcedPasswordChangeState())

    fun submitForcedPasswordChange(
        newPassword: String,
        confirmPassword: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        val cleanNew = newPassword.trim()
        val cleanConfirm = confirmPassword.trim()
        val currentState = forcedPasswordChangeState.value

        if (cleanNew.length < 6) {
            onResult(
                false,
                if (isEn) "New password must be at least 6 characters." else "Password baru minimal 6 karakter."
            )
            return
        }
        if (cleanNew != cleanConfirm) {
            onResult(
                false,
                if (isEn) "Password confirmation does not match." else "Konfirmasi password baru tidak cocok."
            )
            return
        }
        if ((currentState.currentPassword.isNotBlank() && cleanNew == currentState.currentPassword.trim()) ||
            PasswordGenerator.isSystemGeneratedPassword(cleanNew)
        ) {
            onResult(
                false,
                if (isEn) {
                    "Please choose a personal password different from the system default."
                } else {
                    "Gunakan password pribadi yang berbeda dari password bawaan sistem."
                }
            )
            return
        }

        when (_currentUserRole.value) {
            UserRole.ADMIN -> updateAdminSelfPassword(cleanNew) { ok, msg ->
                if (ok) _sessionLoginCredentialHint.value = null
                onResult(ok, msg)
            }
            UserRole.WALI, UserRole.GURU_NGAJI, UserRole.PETUGAS_KESEHATAN -> {
                updateWaliSelfPassword(
                    newName = _waliName.value,
                    newPassword = cleanNew
                ) { ok, msg ->
                    if (ok) _sessionLoginCredentialHint.value = null
                    onResult(ok, msg)
                }
            }
            UserRole.PARENT -> updateParentSelfPassword(cleanNew) { ok, msg ->
                if (ok) _sessionLoginCredentialHint.value = null
                onResult(ok, msg)
            }
            else -> onResult(
                false,
                if (isEn) "Active account session not found." else "Sesi akun aktif tidak ditemukan."
            )
        }
    }

    private fun currentActorIdentity(): Pair<String, String> {
        val display = _waliName.value.trim().ifBlank { "Wali Asuh" }
        val user = _currentUsername.value?.trim().orEmpty().ifBlank {
            display.lowercase().replace(" ", "")
        }
        return user to display
    }

    fun isStudentPrimaryWali(student: ChildStudent): Boolean {
        return TandemWaliHelper.isPrimaryWali(student, _currentUsername.value, _waliName.value)
    }

    fun isStudentTandemWali(student: ChildStudent): Boolean {
        return TandemWaliHelper.isTandemMember(student, _currentUsername.value, _waliName.value)
    }

    fun hasPendingTandemRequestByCurrentWali(student: ChildStudent): Boolean {
        return TandemWaliHelper.hasPendingRequest(student, _currentUsername.value, _waliName.value)
    }

    fun isStudentClaimedByOtherWali(student: ChildStudent): Boolean {
        if (!TandemWaliHelper.hasPrimaryWali(student)) return false
        val role = _currentUserRole.value
        if (role == UserRole.ADMIN || role == UserRole.SUPERADMIN) return false
        return !TandemWaliHelper.isAssignedWali(student, _currentUsername.value, _waliName.value)
    }

    fun isStudentClaimedByCurrentWali(student: ChildStudent): Boolean {
        return TandemWaliHelper.isAssignedWali(student, _currentUsername.value, _waliName.value)
    }

    fun canCurrentUserReleaseStudent(student: ChildStudent): Boolean {
        if (!TandemWaliHelper.hasPrimaryWali(student)) return false
        val role = _currentUserRole.value
        if (role == UserRole.ADMIN || role == UserRole.SUPERADMIN) return true
        return isStudentClaimedByCurrentWali(student)
    }

    fun canCurrentUserEditStudent(student: ChildStudent): Boolean {
        return when (_currentUserRole.value) {
            UserRole.ADMIN, UserRole.SUPERADMIN -> true
            UserRole.WALI -> isAnakAdminSekolah.value || isStudentClaimedByCurrentWali(student)
            UserRole.PETUGAS_KESEHATAN,
            UserRole.PARENT,
            UserRole.GURU_NGAJI,
            UserRole.NOT_LOGGED_IN -> false
        }
    }

    val incomingTandemRequestBundles: StateFlow<List<IncomingTandemRequestBundle>> = combine(
        students,
        _currentUsername,
        _waliName
    ) { allStudents, curUser, curName ->
        TandemWaliHelper.groupIncomingRequestsForPrimary(
            students = allStudents,
            primaryUsername = curUser,
            primaryName = curName
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private fun buildParentAccessUsername(student: ChildStudent, existingUsernames: Set<String>): String {
        val nameSlug = student.name.trim().lowercase()
            .replace(Regex("[^a-z0-9]"), "")
            .take(8)
            .ifBlank { "siswa" }
        val codeSuffix = student.nis.filter { it.isLetterOrDigit() }.takeLast(4)
            .ifBlank { (student.id % 10000L).toString() }
        var candidate = "ortu_${nameSlug}_$codeSuffix"
        var attempt = 1
        while (candidate.lowercase() in existingUsernames) {
            attempt++
            candidate = "ortu_${nameSlug}_${codeSuffix}_$attempt"
        }
        return candidate
    }

    private suspend fun createOrSyncParentLinkForStudent(
        student: ChildStudent,
        assignedWaliUser: String = student.assignedWaliUsername,
        assignedWaliDisplay: String = student.assignedWaliName
    ): ParentAccessLink {
        val activeSchool = student.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
        val existing = repository.getParentAccessLinkByStudentId(student.id, activeSchool)
        val now = System.currentTimeMillis()
        val cleanPhone = com.example.util.StudentCsvParser.cleanPhoneNumber(student.parentPhone)
        val resolvedParentName = student.motherName.trim().ifBlank {
            existing?.parentName?.trim().orEmpty().ifBlank { "Orang Tua ${student.name}" }
        }
        val link = if (existing != null) {
            existing.copy(
                studentName = student.name,
                studentNis = student.nis,
                studentClass = student.classGrade,
                studentDorm = student.dormitory,
                parentName = resolvedParentName,
                parentPhone = cleanPhone.ifBlank { existing.parentPhone },
                assignedWaliUsername = assignedWaliUser.ifBlank { existing.assignedWaliUsername },
                assignedWaliName = assignedWaliDisplay.ifBlank { existing.assignedWaliName },
                tandemWalisJson = student.tandemWalisJson,
                schoolId = activeSchool,
                studentReligion = StudentReligionHelper.normalize(student.religion),
                studentPhotoUrl = student.photoUrl.ifBlank { existing.studentPhotoUrl },
                studentPhotoFallbackUrl = student.photoFallbackUrl.ifBlank { existing.studentPhotoFallbackUrl },
                studentDistrict = VisitHelper.normalizeDistrict(student.district).ifBlank { existing.studentDistrict },
                updatedAt = now
            )
        } else {
            val allUsernames = repository.getAllParentAccessLinksList().map { it.username.lowercase() }.toSet()
            ParentAccessLink(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                studentId = student.id,
                studentName = student.name,
                studentNis = student.nis,
                studentClass = student.classGrade,
                studentDorm = student.dormitory,
                parentName = resolvedParentName,
                parentPhone = cleanPhone,
                username = buildParentAccessUsername(student, allUsernames),
                password = PasswordGenerator.generateRandomPassword(),
                assignedWaliUsername = assignedWaliUser,
                assignedWaliName = assignedWaliDisplay,
                tandemWalisJson = student.tandemWalisJson,
                canViewMengaji = true,
                canViewMedical = true,
                canViewFasting = true,
                canViewHaid = true,
                canViewProfile = true,
                canViewSholat = true,
                schoolId = activeSchool,
                studentReligion = StudentReligionHelper.normalize(student.religion),
                studentDistrict = VisitHelper.normalizeDistrict(student.district),
                studentPhotoUrl = student.photoUrl,
                studentPhotoFallbackUrl = student.photoFallbackUrl,
                createdAt = now,
                updatedAt = now
            )
        }
        repository.insertParentAccessLink(link)
        if (!isUnitTestEnvironment()) {
            PocketBaseSyncManager.uploadSingleParentAccessLink(getApplication(), link)
        }
        return link
    }

    private suspend fun syncParentLinkTandemSnapshot(student: ChildStudent) {
        val activeSchool = student.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
        repository.getParentAccessLinkByStudentId(student.id, activeSchool)?.let { existingLink ->
            val updatedLink = existingLink.copy(
                assignedWaliUsername = student.assignedWaliUsername,
                assignedWaliName = student.assignedWaliName,
                tandemWalisJson = student.tandemWalisJson,
                updatedAt = System.currentTimeMillis()
            )
            repository.updateParentAccessLink(updatedLink)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleParentAccessLink(getApplication(), updatedLink)
            }
        }
    }

    fun claimStudentsForCurrentWali(
        selectedStudents: List<ChildStudent>,
        onResult: (claimedCount: Int, skippedCount: Int) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val (waliUser, waliDisplay) = currentActorIdentity()
            var claimedCount = 0
            var skippedCount = 0
            selectedStudents.forEach { st ->
                val latest = repository.getStudentById(st.id) ?: st
                if (TandemWaliHelper.hasPrimaryWali(latest) && !isStudentPrimaryWali(latest)) {
                    skippedCount++
                } else {
                    val cleanedRequests = TandemWaliHelper.pendingRequests(latest).filterNot { req ->
                        TandemWaliHelper.matchesIdentity(req.username, req.name, waliUser, waliDisplay)
                    }
                    val updatedStudent = latest.copy(
                        assignedWaliUsername = waliUser,
                        assignedWaliName = waliDisplay,
                        tandemRequestsJson = TandemWaliHelper.serializeRequests(cleanedRequests)
                    )
                    repository.updateStudent(updatedStudent)
                    if (!isUnitTestEnvironment()) {
                        PocketBaseSyncManager.uploadSingleStudent(getApplication(), updatedStudent)
                    }
                    createOrSyncParentLinkForStudent(updatedStudent, waliUser, waliDisplay)
                    claimedCount++
                }
            }
            onResult(claimedCount, skippedCount)
        }
    }

    fun requestTandemJoinForStudents(
        selectedStudents: List<ChildStudent>,
        onResult: (requestedCount: Int, skippedCount: Int, message: String) -> Unit = { _, _, _ -> }
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            val (waliUser, waliDisplay) = currentActorIdentity()
            val now = System.currentTimeMillis()
            var requestedCount = 0
            var skippedCount = 0
            val updatedStudents = mutableListOf<ChildStudent>()

            selectedStudents.forEach { st ->
                val latest = repository.getStudentById(st.id) ?: st
                if (TandemWaliHelper.canRequestTandemJoin(latest, waliUser, waliDisplay)) {
                    val updated = TandemWaliHelper.withAddedRequest(latest, waliUser, waliDisplay, now)
                    repository.updateStudent(updated)
                    updatedStudents.add(updated)
                    requestedCount++
                } else {
                    skippedCount++
                }
            }
            if (!isUnitTestEnvironment() && updatedStudents.isNotEmpty()) {
                PocketBaseSyncManager.uploadStudents(getApplication(), updatedStudents)
            }
            val msg = when {
                requestedCount > 0 && skippedCount > 0 -> if (isEn) {
                    "Sent tandem request for $requestedCount student(s) ($skippedCount skipped: slot full or pending)."
                } else {
                    "Permintaan gabung tandem dikirim untuk $requestedCount anak ($skippedCount dilewati karena slot penuh/sudah diajukan)."
                }
                requestedCount > 0 -> if (isEn) {
                    "Tandem request sent for $requestedCount student(s). Waiting for Lead Caregiver approval."
                } else {
                    "Permintaan gabung tandem berhasil dikirim untuk $requestedCount anak. Menunggu persetujuan Wali Utama."
                }
                else -> if (isEn) {
                    "No eligible students for tandem request (slots full or already requested)."
                } else {
                    "Tidak ada siswa yang dapat diajukan tandem (slot maksimal 3 wali penuh atau sudah diajukan)."
                }
            }
            onResult(requestedCount, skippedCount, msg)
        }
    }

    fun cancelTandemRequest(
        student: ChildStudent,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            val (waliUser, waliDisplay) = currentActorIdentity()
            val latest = repository.getStudentById(student.id) ?: student
            val updated = TandemWaliHelper.withCancelledRequest(latest, waliUser, waliDisplay)
            repository.updateStudent(updated)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleStudent(getApplication(), updated)
            }
            onResult(
                true,
                if (isEn) "Tandem request cancelled for ${latest.name}." else "Permintaan tandem untuk ${latest.name} dibatalkan."
            )
        }
    }

    fun approveTandemRequestBundle(
        requesterUsername: String,
        requesterName: String,
        approvedStudentIds: Set<Long>,
        allBundleStudentIds: Set<Long>,
        onResult: (approvedCount: Int, rejectedCount: Int, message: String) -> Unit = { _, _, _ -> }
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            val role = _currentUserRole.value
            val isAdmin = role == UserRole.ADMIN || role == UserRole.SUPERADMIN
            val now = System.currentTimeMillis()
            var approvedCount = 0
            var rejectedCount = 0
            val changedStudents = mutableListOf<ChildStudent>()

            allBundleStudentIds.forEach { stId ->
                val latest = repository.getStudentById(stId) ?: return@forEach
                if (!isAdmin && !isStudentPrimaryWali(latest)) return@forEach
                val updated = if (stId in approvedStudentIds) {
                    val next = TandemWaliHelper.withApprovedRequest(latest, requesterUsername, requesterName, now)
                    if (TandemWaliHelper.isTandemMember(next, requesterUsername, requesterName)) {
                        approvedCount++
                    } else {
                        rejectedCount++
                    }
                    next
                } else {
                    rejectedCount++
                    TandemWaliHelper.withCancelledRequest(latest, requesterUsername, requesterName)
                }
                repository.updateStudent(updated)
                syncParentLinkTandemSnapshot(updated)
                changedStudents.add(updated)
            }
            if (!isUnitTestEnvironment() && changedStudents.isNotEmpty()) {
                PocketBaseSyncManager.uploadStudents(getApplication(), changedStudents)
            }
            val msg = if (approvedCount > 0) {
                if (isEn) {
                    "Approved $requesterName as Tandem Caregiver for $approvedCount student(s)."
                } else {
                    "$requesterName disetujui sebagai Wali Tandem untuk $approvedCount anak."
                }
            } else {
                if (isEn) {
                    "Tandem request from $requesterName was declined/cleared."
                } else {
                    "Permintaan tandem dari $requesterName ditolak."
                }
            }
            onResult(approvedCount, rejectedCount, msg)
        }
    }

    fun rejectTandemRequestBundle(
        requesterUsername: String,
        requesterName: String,
        studentIds: Set<Long>,
        onResult: (Int, String) -> Unit = { _, _ -> }
    ) {
        approveTandemRequestBundle(
            requesterUsername = requesterUsername,
            requesterName = requesterName,
            approvedStudentIds = emptySet(),
            allBundleStudentIds = studentIds
        ) { _, rejectedCount, message ->
            onResult(rejectedCount, message)
        }
    }

    fun inviteTandemWaliBatch(
        targetWali: WaliAccount,
        studentsList: List<ChildStudent>,
        onResult: (addedCount: Int, skippedCount: Int, message: String) -> Unit = { _, _, _ -> }
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            val role = _currentUserRole.value
            val isAdmin = role == UserRole.ADMIN || role == UserRole.SUPERADMIN
            val now = System.currentTimeMillis()
            var addedCount = 0
            var skippedCount = 0
            val changedStudents = mutableListOf<ChildStudent>()

            studentsList.forEach { st ->
                val latest = repository.getStudentById(st.id) ?: st
                val allowed = isAdmin || isStudentPrimaryWali(latest)
                if (!allowed ||
                    TandemWaliHelper.isAssignedWali(latest, targetWali.username, targetWali.name) ||
                    TandemWaliHelper.remainingTandemSlots(latest) <= 0
                ) {
                    skippedCount++
                } else {
                    val updated = TandemWaliHelper.withInvitedTandemMember(
                        student = latest,
                        targetUsername = targetWali.username,
                        targetName = targetWali.name,
                        nowMillis = now
                    )
                    repository.updateStudent(updated)
                    syncParentLinkTandemSnapshot(updated)
                    changedStudents.add(updated)
                    addedCount++
                }
            }
            if (!isUnitTestEnvironment() && changedStudents.isNotEmpty()) {
                PocketBaseSyncManager.uploadStudents(getApplication(), changedStudents)
            }
            val msg = if (addedCount > 0) {
                if (isEn) {
                    "Added ${targetWali.name} as Tandem Caregiver for $addedCount student(s)."
                } else {
                    "${targetWali.name} berhasil ditambahkan sebagai Wali Tandem untuk $addedCount anak."
                }
            } else {
                if (isEn) {
                    "Could not add ${targetWali.name} (slot full or already assigned)."
                } else {
                    "${targetWali.name} tidak dapat ditambahkan (slot penuh 3 wali atau sudah terhubung)."
                }
            }
            onResult(addedCount, skippedCount, msg)
        }
    }

    fun removeTandemMember(
        student: ChildStudent,
        memberUsername: String,
        memberName: String,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            val latest = repository.getStudentById(student.id) ?: student
            val role = _currentUserRole.value
            val isAdmin = role == UserRole.ADMIN || role == UserRole.SUPERADMIN
            val isSelf = TandemWaliHelper.matchesIdentity(memberUsername, memberName, _currentUsername.value, _waliName.value)
            if (!isAdmin && !isStudentPrimaryWali(latest) && !isSelf) {
                onResult(
                    false,
                    if (isEn) "Only Lead Caregiver or Admin can remove this tandem partner."
                    else "Hanya Wali Utama atau Admin Sekolah yang dapat melepas Wali Tandem."
                )
                return@launch
            }
            val updated = TandemWaliHelper.withRemovedTandemMember(latest, memberUsername, memberName)
            repository.updateStudent(updated)
            syncParentLinkTandemSnapshot(updated)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleStudent(getApplication(), updated)
            }
            onResult(
                true,
                if (isEn) "$memberName removed from ${latest.name}'s tandem team."
                else "$memberName dilepas dari tim tandem ${latest.name}."
            )
        }
    }

    fun promoteTandemToPrimary(
        student: ChildStudent,
        memberUsername: String,
        memberName: String,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            val latest = repository.getStudentById(student.id) ?: student
            val role = _currentUserRole.value
            val isAdmin = role == UserRole.ADMIN || role == UserRole.SUPERADMIN
            if (!isAdmin && !isStudentPrimaryWali(latest)) {
                onResult(
                    false,
                    if (isEn) "Only Lead Caregiver or School Admin can change the Lead role."
                    else "Hanya Wali Utama atau Admin Sekolah yang dapat menunjuk Wali Utama baru."
                )
                return@launch
            }
            val updated = TandemWaliHelper.withPromotedTandemToPrimary(latest, memberUsername, memberName)
            repository.updateStudent(updated)
            syncParentLinkTandemSnapshot(updated)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleStudent(getApplication(), updated)
            }
            onResult(
                true,
                if (isEn) "$memberName is now Lead Caregiver for ${latest.name}."
                else "$memberName sekarang menjadi Wali Utama untuk ${latest.name}."
            )
        }
    }

    fun adminAssignPrimaryAndTandems(
        student: ChildStudent,
        primaryWali: WaliAccount?,
        tandemWalis: List<WaliAccount>,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            val role = _currentUserRole.value
            if (role != UserRole.ADMIN && role != UserRole.SUPERADMIN) {
                onResult(
                    false,
                    if (isEn) "Only School Admin can override the caregiver team directly."
                    else "Hanya Admin Sekolah yang dapat menetapkan tim Wali Asuh secara langsung."
                )
                return@launch
            }
            val latest = repository.getStudentById(student.id) ?: student
            val updated = TandemWaliHelper.withAdminTeamAssignment(latest, primaryWali, tandemWalis)
            repository.updateStudent(updated)
            if (TandemWaliHelper.hasPrimaryWali(updated)) {
                createOrSyncParentLinkForStudent(updated, updated.assignedWaliUsername, updated.assignedWaliName)
            } else {
                syncParentLinkTandemSnapshot(updated)
            }
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleStudent(getApplication(), updated)
            }
            onResult(
                true,
                if (isEn) "Caregiver team updated for ${latest.name}."
                else "Tim Wali Asuh untuk ${latest.name} berhasil diperbarui."
            )
        }
    }

    fun releaseStudentClaim(
        student: ChildStudent,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            val latest = repository.getStudentById(student.id) ?: student
            if (!canCurrentUserReleaseStudent(latest)) {
                onResult(
                    false,
                    if (isEn) {
                        "Only School Admin or the assigned Wali Asuh can release this student."
                    } else {
                        "Hanya Admin Sekolah atau Wali Asuh pembina bersangkutan yang dapat melepas siswa ini."
                    }
                )
                return@launch
            }
            val role = _currentUserRole.value
            val isAdmin = role == UserRole.ADMIN || role == UserRole.SUPERADMIN
            val releasedStudent = TandemWaliHelper.withReleasedActor(
                student = latest,
                actorUsername = _currentUsername.value,
                actorName = _waliName.value,
                isAdmin = isAdmin
            )
            repository.updateStudent(releasedStudent)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleStudent(getApplication(), releasedStudent)
            }
            syncParentLinkTandemSnapshot(releasedStudent)
            onResult(
                true,
                if (isEn) "${latest.name} has been released." else "${latest.name} berhasil dilepas dari binaan."
            )
        }
    }

    fun ensureParentAccessLinkForStudent(
        student: ChildStudent,
        onReady: (ParentAccessLink) -> Unit = {}
    ) {
        viewModelScope.launch {
            val link = createOrSyncParentLinkForStudent(student)
            onReady(link)
        }
    }

    fun resetParentAccessPassword(
        link: ParentAccessLink,
        onComplete: (String) -> Unit = {}
    ) {
        viewModelScope.launch {
            val newPass = PasswordGenerator.generateRandomPassword()
            val updated = link.copy(
                password = newPass,
                updatedAt = System.currentTimeMillis()
            )
            repository.updateParentAccessLink(updated)
            onComplete(newPass)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleParentAccessLink(getApplication(), updated)
            }
        }
    }

    fun updateParentAccessIdentity(
        link: ParentAccessLink,
        parentName: String,
        parentPhone: String,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val cleanName = parentName.trim().ifBlank { link.parentName }
            val cleanPhone = com.example.util.StudentCsvParser.cleanPhoneNumber(parentPhone)
            val updatedLink = link.copy(
                parentName = cleanName,
                parentPhone = cleanPhone,
                updatedAt = System.currentTimeMillis()
            )
            repository.updateParentAccessLink(updatedLink)
            repository.getStudentById(link.studentId)?.let { student ->
                val updatedStudent = student.copy(
                    motherName = if (cleanName.isNotBlank() && !cleanName.startsWith("Orang Tua ", ignoreCase = true)) cleanName else student.motherName,
                    parentPhone = cleanPhone
                )
                repository.updateStudent(updatedStudent)
                if (!isUnitTestEnvironment()) {
                    PocketBaseSyncManager.uploadSingleStudent(getApplication(), updatedStudent)
                }
            }
            onComplete()
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleParentAccessLink(getApplication(), updatedLink)
            }
        }
    }

    fun updateParentAccessPermissions(
        link: ParentAccessLink,
        canMengaji: Boolean,
        canMedical: Boolean,
        canFasting: Boolean,
        canHaid: Boolean = link.canViewHaid,
        canProfile: Boolean = link.canViewProfile,
        canTabungan: Boolean = link.canViewTabungan,
        canSholat: Boolean = link.canViewSholat,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val updated = link.copy(
                canViewMengaji = canMengaji,
                canViewMedical = canMedical,
                canViewFasting = canFasting,
                canViewHaid = canHaid,
                canViewProfile = canProfile,
                canViewTabungan = canTabungan,
                canViewSholat = canSholat,
                updatedAt = System.currentTimeMillis()
            )
            repository.updateParentAccessLink(updated)
            onComplete()
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleParentAccessLink(getApplication(), updated)
            }
        }
    }

    // --- Ganti Password Mandiri oleh Orang Tua (Tanpa verifikasi password lama, username dikunci, tersinkron ke PocketBase) ---
    fun updateParentSelfPassword(
        newPassword: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            val cleanPass = newPassword.trim()
            if (cleanPass.length < 6) {
                onResult(
                    false,
                    if (isEn) "New password must be at least 6 characters." else "Password baru minimal 6 karakter."
                )
                return@launch
            }

            val targetStudentId = _currentParentStudentId.value
            val activeUsername = _currentUsername.value?.trim().orEmpty()
            val allLinks = repository.getAllParentAccessLinksList()

            val existingLink = activeParentAccessLink.value?.let { current ->
                allLinks.firstOrNull { it.id == current.id } ?: current
            } ?: allLinks.firstOrNull { targetStudentId > 0L && it.studentId == targetStudentId }
                ?: allLinks.firstOrNull {
                    activeUsername.isNotBlank() && it.username.equals(activeUsername, ignoreCase = true)
                }
                ?: activeUsername.takeIf { it.isNotBlank() }?.let {
                    repository.getParentAccessLinkByUsername(it)
                }

            if (existingLink == null) {
                onResult(
                    false,
                    if (isEn) {
                        "Parent account data not found. Please sync your data first."
                    } else {
                        "Data akun orang tua tidak ditemukan. Silakan sinkronkan data terlebih dahulu."
                    }
                )
                return@launch
            }

            val updated = existingLink.copy(
                password = cleanPass,
                updatedAt = System.currentTimeMillis()
            )
            repository.updateParentAccessLink(updated)
            _currentUsername.value = updated.username
            _currentParentStudentId.value = updated.studentId
            _sessionLoginCredentialHint.value = null
            _savedLoginAccounts.value = SavedLoginAccountsStore.updatePasswordIfSaved(
                getApplication(),
                updated.username,
                cleanPass
            )
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleParentAccessLink(getApplication(), updated)
            }
            onResult(
                true,
                if (isEn) {
                    "Parent portal password updated & synced!"
                } else {
                    "Password portal orang tua berhasil diperbarui & tersinkron!"
                }
            )
        }
    }

    val isCurrentParentAccountDeleted: StateFlow<Boolean> = combine(
        repository.allDeletionLogs,
        _currentUserRole,
        _currentParentStudentId,
        _currentUsername,
        activeParentAccessLink
    ) { logs, role, studentId, username, activeLink ->
        if (role != UserRole.PARENT || activeLink != null) {
            false
        } else {
            val cleanUser = username?.trim().orEmpty()
            logs.any { log ->
                log.category == DeletionLog.CATEGORY_PARENT_ACCESS && (
                    (studentId > 0L && log.studentId == studentId) ||
                        (cleanUser.isNotBlank() && log.deletedSummary.contains(cleanUser, ignoreCase = true))
                    )
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private suspend fun resolveActiveParentLinkForCurrentSession(): ParentAccessLink? {
        val targetStudentId = _currentParentStudentId.value
        val activeUsername = _currentUsername.value?.trim().orEmpty()
        val allLinks = repository.getAllParentAccessLinksList()
        return activeParentAccessLink.value?.let { current ->
            allLinks.firstOrNull { it.id == current.id } ?: current
        } ?: allLinks.firstOrNull { targetStudentId > 0L && it.studentId == targetStudentId }
            ?: allLinks.firstOrNull {
                activeUsername.isNotBlank() && it.username.equals(activeUsername, ignoreCase = true)
            }
            ?: activeUsername.takeIf { it.isNotBlank() }?.let {
                repository.getParentAccessLinkByUsername(it)
            }
    }

    // --- Pengajuan Hapus Akun oleh Orang Tua (Menunggu Persetujuan Wali Asuh) ---
    fun requestParentAccountDeletion(
        reason: String = "",
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            val existingLink = resolveActiveParentLinkForCurrentSession()
            if (existingLink == null) {
                onResult(
                    false,
                    if (isEn) {
                        "Parent account data not found. Please sync your data first."
                    } else {
                        "Data akun orang tua tidak ditemukan. Silakan sinkronkan data terlebih dahulu."
                    }
                )
                return@launch
            }
            val now = System.currentTimeMillis()
            val updated = existingLink.copy(
                deletionRequested = true,
                deletionReason = reason.trim(),
                deletionRequestedAt = now,
                updatedAt = now
            )
            repository.updateParentAccessLink(updated)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleParentAccessLink(getApplication(), updated)
            }
            onResult(
                true,
                if (isEn) {
                    "Account deletion request sent. Waiting for Wali Asuh approval."
                } else {
                    "Pengajuan hapus akun terkirim. Menunggu persetujuan Wali Asuh."
                }
            )
        }
    }

    fun cancelParentAccountDeletionRequest(
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            val existingLink = resolveActiveParentLinkForCurrentSession()
            if (existingLink == null) {
                onResult(
                    false,
                    if (isEn) {
                        "Parent account data not found."
                    } else {
                        "Data akun orang tua tidak ditemukan."
                    }
                )
                return@launch
            }
            val now = System.currentTimeMillis()
            val updated = existingLink.copy(
                deletionRequested = false,
                deletionReason = "",
                deletionRequestedAt = 0L,
                updatedAt = now
            )
            repository.updateParentAccessLink(updated)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleParentAccessLink(getApplication(), updated)
            }
            onResult(
                true,
                if (isEn) {
                    "Account deletion request cancelled."
                } else {
                    "Pengajuan hapus akun dibatalkan."
                }
            )
        }
    }

    // --- Persetujuan atau Penolakan Hapus Akun Orang Tua oleh Wali Utama atau Admin ---
    private suspend fun isAuthorizedForParentDeletion(studentId: Long): Boolean {
        val role = _currentUserRole.value
        if (role == UserRole.ADMIN || role == UserRole.SUPERADMIN) return true
        val student = repository.getStudentById(studentId) ?: return true
        if (!TandemWaliHelper.hasPrimaryWali(student)) return true
        return TandemWaliHelper.isPrimaryWali(student, _currentUsername.value, _waliName.value)
    }

    fun rejectParentAccountDeletion(
        link: ParentAccessLink,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            if (!isAuthorizedForParentDeletion(link.studentId)) {
                onResult(
                    false,
                    if (isEn) "Only Lead Caregiver or School Admin can process parent account deletion requests."
                    else "Hanya Wali Utama atau Admin Sekolah yang berhak memproses pengajuan hapus akun orang tua."
                )
                return@launch
            }
            val now = System.currentTimeMillis()
            val updated = link.copy(
                deletionRequested = false,
                deletionReason = "",
                deletionRequestedAt = 0L,
                updatedAt = now
            )
            repository.updateParentAccessLink(updated)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleParentAccessLink(getApplication(), updated)
            }
            onResult(
                true,
                if (isEn) {
                    "Account deletion request for ${link.studentName}'s parent was declined."
                } else {
                    "Pengajuan hapus akun orang tua ${link.studentName} ditolak."
                }
            )
        }
    }

    fun approveAndDeleteParentAccount(
        link: ParentAccessLink,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            if (!isAuthorizedForParentDeletion(link.studentId)) {
                onResult(
                    false,
                    if (isEn) "Only Lead Caregiver or School Admin can approve parent account deletion."
                    else "Hanya Wali Utama atau Admin Sekolah yang berhak menyetujui hapus akun orang tua."
                )
                return@launch
            }
            if (!link.deletionRequested) {
                onResult(
                    false,
                    if (isEn) {
                        "This account has no pending deletion request from the parent."
                    } else {
                        "Akun ini belum memiliki pengajuan hapus dari orang tua."
                    }
                )
                return@launch
            }
            val activeSchool = link.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val deletionLog = createAndRecordDeletionLog(
                category = DeletionLog.CATEGORY_PARENT_ACCESS,
                studentId = link.studentId,
                studentName = link.studentName,
                studentClass = link.studentClass,
                recordId = link.id,
                deletedSummary = "Akun orang tua ${link.username} (${link.studentName}) dihapus atas persetujuan Wali Utama",
                schoolId = activeSchool
            )
            repository.deleteParentAccessLink(link)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleDeletionLog(getApplication(), deletionLog)
                PocketBaseSyncManager.deleteRemoteParentAccessLink(getApplication(), link.id)
            }
            onResult(
                true,
                if (isEn) {
                    "Parent account '${link.username}' has been permanently deleted."
                } else {
                    "Akun orang tua '${link.username}' telah disetujui dan dihapus permanen."
                }
            )
        }
    }

    // ==========================================
    // TABUNGAN PRIBADI WALI ASUH (PENITIPAN UANG SISWA - ISOLASI PRIVAT)
    // Hanya terlihat oleh Wali Asuh pemiliknya & anaksuperadmin (serta Portal Ortu jika dicentang)
    // ==========================================
    val tabunganTransactions: StateFlow<List<TabunganTransaction>> = combine(
        repository.allTabunganTransactions,
        _schoolProfile,
        _currentUserRole,
        combine(_currentUsername, _waliName, isAnakSuperAdmin) { u, w, superW -> Triple(u, w, superW) }
    ) { allTxs, profile, role, actorTriple ->
        val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
        TabunganHelper.filterPrivateTransactions(
            allTransactions = allTxs,
            schoolId = tenant,
            role = role,
            isAnakSuperAdmin = actorTriple.third,
            currentUsername = actorTriple.first,
            currentWaliName = actorTriple.second
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val tabunganLogs: StateFlow<List<TabunganLog>> = combine(
        repository.allTabunganLogs,
        _schoolProfile,
        _currentUserRole,
        combine(_currentUsername, _waliName, isAnakSuperAdmin) { u, w, superW -> Triple(u, w, superW) }
    ) { allLogs, profile, role, actorTriple ->
        val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
        TabunganHelper.filterPrivateLogs(
            allLogs = allLogs,
            schoolId = tenant,
            role = role,
            isAnakSuperAdmin = actorTriple.third,
            currentUsername = actorTriple.first,
            currentWaliName = actorTriple.second
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val parentTabunganTransactions: StateFlow<List<TabunganTransaction>> = combine(
        repository.allTabunganTransactions,
        activeParentAccessLink,
        _currentUserRole
    ) { allTxs, parentLink, role ->
        if (role != UserRole.PARENT || parentLink == null || !parentLink.canViewTabungan) {
            emptyList()
        } else {
            allTxs.filter { tx ->
                tx.schoolId.equals(parentLink.schoolId, ignoreCase = true) &&
                    TabunganHelper.matchesStudentIdOrNis(tx, parentLink.studentId, parentLink.studentNis) &&
                    TabunganHelper.isActive(tx.status)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun syncParentRelationsOnlineQuietly() {
        if (isUnitTestEnvironment()) return
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            PocketBaseSyncManager.syncParentRelationsOnlineQuietly(getApplication(), activeSchool, repository)
        }
    }

    private val _tabunganGuestSaverRevision = MutableStateFlow(0L)

    private fun currentTabunganGuestScopeKey(
        profile: SchoolProfile = _schoolProfile.value,
        username: String? = _currentUsername.value,
        waliName: String = _waliName.value
    ): String {
        val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
        return TabunganGuestSaverStore.buildScopeKey(tenant, username, waliName)
    }

    val tabunganGuestStudents: StateFlow<List<ChildStudent>> = combine(
        students,
        tabunganTransactions,
        combine(_schoolProfile, _currentUsername, _waliName, _tabunganGuestSaverRevision) { profile, user, wali, _ ->
            Triple(profile, user, wali)
        }
    ) { allStudents, txs, actor ->
        val scopeKey = currentTabunganGuestScopeKey(actor.first, actor.second, actor.third)
        val guestRefs = TabunganGuestSaverStore.load(getApplication(), scopeKey)
        val claimed = allStudents.filter {
            TandemWaliHelper.isAssignedWali(it, actor.second, actor.third)
        }
        TabunganHelper.resolveGuestSavers(
            guestRefs = guestRefs,
            allStudents = allStudents,
            claimedStudents = claimed,
            transactions = txs
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun addTabunganGuestSaver(student: ChildStudent) {
        val scopeKey = currentTabunganGuestScopeKey()
        TabunganGuestSaverStore.add(getApplication(), scopeKey, student)
        _tabunganGuestSaverRevision.value = _tabunganGuestSaverRevision.value + 1L
    }

    fun removeTabunganGuestSaver(student: ChildStudent) {
        val scopeKey = currentTabunganGuestScopeKey()
        TabunganGuestSaverStore.remove(getApplication(), scopeKey, student)
        _tabunganGuestSaverRevision.value = _tabunganGuestSaverRevision.value + 1L
    }

    fun syncTabunganOnlineQuietly() {
        if (isUnitTestEnvironment()) return
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            PocketBaseSyncManager.syncTabunganOnlineQuietly(getApplication(), activeSchool, repository)
        }
    }

    fun saveTabunganTransaction(
        student: ChildStudent,
        transactionType: String,
        amount: Long,
        title: String,
        notes: String = "",
        transactionDate: Long = System.currentTimeMillis(),
        proofPhotoLocalPath: String = "",
        onSavedTx: (TabunganTransaction) -> Unit = {},
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (amount <= 0L) {
            onResult(false, if (isEn) "Nominal must be greater than Rp 0." else "Nominal harus lebih dari Rp 0.")
            return
        }
        val cleanType = if (TabunganHelper.isIncome(transactionType)) TabunganHelper.TYPE_IN else TabunganHelper.TYPE_OUT
        viewModelScope.launch {
            val activeSchool = student.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val currentUser = _currentUsername.value?.trim().orEmpty()
            val currentName = _waliName.value.trim().ifBlank { "Wali Asuh" }
            val ownerUser = currentUser.ifBlank { student.assignedWaliUsername.trim() }
            val ownerName = _waliName.value.trim().ifBlank {
                student.assignedWaliName.trim().ifBlank { currentName }
            }

            val existingForStudent = repository.getTabunganTransactionsBySchoolList(activeSchool)
                .filter {
                    TabunganHelper.matchesStudentIdOrNis(it, student.id, student.nis) &&
                        TabunganHelper.matchesPrivateOwner(
                            ownerUsername = it.ownerWaliUsername,
                            ownerName = it.ownerWaliName,
                            currentUsername = ownerUser,
                            currentWaliName = ownerName
                        )
                }
            val summaryBefore = TabunganHelper.computeSummaryByStudentId(existingForStudent, student.id, student.nis)
            if (cleanType == TabunganHelper.TYPE_OUT && amount > summaryBefore.balance) {
                onResult(
                    false,
                    if (isEn) {
                        "Insufficient balance (${TabunganHelper.formatRupiah(summaryBefore.balance)})."
                    } else {
                        "Saldo ${student.name} tidak mencukupi (tersedia ${TabunganHelper.formatRupiah(summaryBefore.balance)})."
                    }
                )
                return@launch
            }

            val now = System.currentTimeMillis()
            val txId = PocketBaseSyncManager.generateCloudSafeId()
            val resolvedTitle = title.trim().ifBlank {
                if (cleanType == TabunganHelper.TYPE_IN) "Titip Uang Saku" else "Pengeluaran Kebutuhan"
            }
            val cleanProofPath = proofPhotoLocalPath.trim()
            val hasProof = cleanProofPath.isNotBlank()
            val newTx = TabunganTransaction(
                id = txId,
                studentId = student.id,
                studentName = student.name,
                studentNis = student.nis,
                studentClass = student.classGrade,
                studentDorm = student.dormitory,
                ownerWaliUsername = ownerUser,
                ownerWaliName = ownerName,
                isPrivate = true,
                transactionType = cleanType,
                amount = amount,
                title = resolvedTitle,
                notes = notes.trim(),
                transactionDate = transactionDate,
                status = TabunganHelper.STATUS_ACTIVE,
                schoolId = activeSchool,
                createdAt = now,
                updatedAt = now,
                proofPhotoLocalPath = cleanProofPath,
                proofUploadedAt = if (hasProof) now else null,
                proofExpiresAt = if (hasProof) TabunganHelper.computeProofExpiresAt(now) else null,
                proofStatus = if (hasProof) TabunganHelper.PROOF_STATUS_ACTIVE else TabunganHelper.PROOF_STATUS_NONE,
                isMediaPurgedFromServer = false
            )
            repository.insertTabunganTransaction(newTx)

            val balanceAfter = if (cleanType == TabunganHelper.TYPE_IN) {
                summaryBefore.balance + amount
            } else {
                (summaryBefore.balance - amount).coerceAtLeast(0L)
            }
            val logEntry = TabunganLog(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                transactionId = newTx.id,
                studentId = student.id,
                studentName = student.name,
                studentClass = student.classGrade,
                ownerWaliUsername = ownerUser,
                ownerWaliName = ownerName,
                isPrivate = true,
                actionType = if (cleanType == TabunganHelper.TYPE_IN) TabunganHelper.LOG_INPUT_IN else TabunganHelper.LOG_INPUT_OUT,
                amount = amount,
                balanceBefore = summaryBefore.balance,
                balanceAfter = balanceAfter,
                summary = buildString {
                    append(resolvedTitle)
                    if (hasProof) append(" • [Bukti Foto]")
                    if (notes.isNotBlank()) append(" • ${notes.trim()}")
                },
                actorName = currentName,
                actorUsername = currentUser,
                schoolId = activeSchool,
                createdAt = now
            )
            repository.insertTabunganLog(logEntry)
            onSavedTx(newTx)
            onResult(
                true,
                when {
                    hasProof && isEn -> "Saved with photo proof (6-month retention)."
                    hasProof -> "Transaksi & bukti foto tersimpan (retensi 6 bulan)."
                    isEn -> "Savings transaction saved & synced."
                    else -> "Transaksi tabungan berhasil dicatat (privat)."
                }
            )
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleTabunganTransaction(getApplication(), newTx, repository)
                PocketBaseSyncManager.uploadSingleTabunganLog(getApplication(), logEntry)
            }
        }
    }

    fun editTabunganTransaction(
        existingTx: TabunganTransaction,
        transactionType: String,
        amount: Long,
        title: String,
        notes: String = "",
        transactionDate: Long = existingTx.transactionDate,
        proofPhotoLocalPath: String = existingTx.proofPhotoLocalPath,
        clearProofPhoto: Boolean = false,
        onSavedTx: (TabunganTransaction) -> Unit = {},
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!TabunganHelper.isActive(existingTx.status)) {
            onResult(false, if (isEn) "Cancelled transactions cannot be edited." else "Transaksi yang sudah dibatalkan tidak dapat diubah.")
            return
        }
        if (amount <= 0L) {
            onResult(false, if (isEn) "Nominal must be greater than Rp 0." else "Nominal harus lebih dari Rp 0.")
            return
        }
        val cleanType = if (TabunganHelper.isIncome(transactionType)) TabunganHelper.TYPE_IN else TabunganHelper.TYPE_OUT
        viewModelScope.launch {
            val activeSchool = existingTx.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val currentUser = _currentUsername.value?.trim().orEmpty()
            val currentName = _waliName.value.trim().ifBlank { "Wali Asuh" }
            val now = System.currentTimeMillis()
            val resolvedTitle = title.trim().ifBlank {
                if (cleanType == TabunganHelper.TYPE_IN) "Titip Uang Saku" else "Pengeluaran Kebutuhan"
            }

            val existingForStudent = repository.getTabunganTransactionsBySchoolList(activeSchool)
                .filter {
                    TabunganHelper.matchesStudentIdOrNis(it, existingTx.studentId, existingTx.studentNis) &&
                        TabunganHelper.matchesPrivateOwner(
                            ownerUsername = it.ownerWaliUsername,
                            ownerName = it.ownerWaliName,
                            currentUsername = existingTx.ownerWaliUsername,
                            currentWaliName = existingTx.ownerWaliName
                        )
                }
            val balanceBefore = TabunganHelper.computeSummaryByStudentId(
                existingForStudent,
                existingTx.studentId,
                existingTx.studentNis
            ).balance

            val cleanNewPath = proofPhotoLocalPath.trim()
            val isReplacedPhoto = !clearProofPhoto &&
                cleanNewPath.isNotBlank() &&
                cleanNewPath != existingTx.proofPhotoLocalPath.trim()

            val updatedTx = when {
                clearProofPhoto -> {
                    existingTx.copy(
                        transactionType = cleanType,
                        amount = amount,
                        title = resolvedTitle,
                        notes = notes.trim(),
                        transactionDate = transactionDate,
                        updatedAt = now,
                        proofPhotoLocalPath = "",
                        proofPhotoUrl = "",
                        proofPhotoFallbackUrl = "",
                        pbCollectionId = "",
                        pbFilename = "",
                        proofUploadedAt = null,
                        proofExpiresAt = null,
                        proofStatus = TabunganHelper.PROOF_STATUS_NONE,
                        isMediaPurgedFromServer = false
                    )
                }
                isReplacedPhoto -> {
                    existingTx.copy(
                        transactionType = cleanType,
                        amount = amount,
                        title = resolvedTitle,
                        notes = notes.trim(),
                        transactionDate = transactionDate,
                        updatedAt = now,
                        proofPhotoLocalPath = cleanNewPath,
                        proofPhotoUrl = "",
                        proofPhotoFallbackUrl = "",
                        pbCollectionId = "",
                        pbFilename = "",
                        proofUploadedAt = now,
                        proofExpiresAt = TabunganHelper.computeProofExpiresAt(now),
                        proofStatus = TabunganHelper.PROOF_STATUS_ACTIVE,
                        isMediaPurgedFromServer = false
                    )
                }
                else -> {
                    existingTx.copy(
                        transactionType = cleanType,
                        amount = amount,
                        title = resolvedTitle,
                        notes = notes.trim(),
                        transactionDate = transactionDate,
                        updatedAt = now
                    )
                }
            }
            val simulatedList = existingForStudent.map { if (it.id == existingTx.id) updatedTx else it }
            val rawNetAfter = TabunganHelper.computeRawNetBalance(simulatedList)
            if (rawNetAfter < 0L) {
                val deficit = kotlin.math.abs(rawNetAfter)
                onResult(
                    false,
                    if (isEn) {
                        "Edit rejected: resulting balance would be negative (-${TabunganHelper.formatRupiah(deficit)})."
                    } else {
                        "Perubahan ditolak: saldo ${existingTx.studentName} akan menjadi minus (-${TabunganHelper.formatRupiah(deficit)})."
                    }
                )
                return@launch
            }

            if ((clearProofPhoto || isReplacedPhoto) && existingTx.proofPhotoLocalPath.isNotBlank()) {
                com.example.util.TabunganProofHelper.deleteLocalProofFile(existingTx.proofPhotoLocalPath)
            }
            repository.updateTabunganTransaction(updatedTx)
            val logEntry = TabunganLog(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                transactionId = updatedTx.id,
                studentId = updatedTx.studentId,
                studentName = updatedTx.studentName,
                studentClass = updatedTx.studentClass,
                ownerWaliUsername = updatedTx.ownerWaliUsername,
                ownerWaliName = updatedTx.ownerWaliName,
                isPrivate = true,
                actionType = TabunganHelper.LOG_EDIT,
                amount = amount,
                balanceBefore = balanceBefore,
                balanceAfter = rawNetAfter.coerceAtLeast(0L),
                summary = buildString {
                    append("Edit: $resolvedTitle (${TabunganHelper.formatRupiah(existingTx.amount)} → ${TabunganHelper.formatRupiah(amount)})")
                    if (isReplacedPhoto) append(" • [Bukti Foto Diperbarui]")
                    if (clearProofPhoto) append(" • [Bukti Foto Dihapus]")
                    if (notes.isNotBlank()) append(" • ${notes.trim()}")
                },
                actorName = currentName,
                actorUsername = currentUser,
                schoolId = activeSchool,
                createdAt = now
            )
            repository.insertTabunganLog(logEntry)
            onSavedTx(updatedTx)
            onResult(true, if (isEn) "Transaction updated & synced." else "Transaksi tabungan berhasil diperbarui.")
            if (!isUnitTestEnvironment()) {
                if (clearProofPhoto && existingTx.pbFilename.isNotBlank()) {
                    PocketBaseSyncManager.purgeTabunganTransactionServerMedia(getApplication(), updatedTx)
                }
                PocketBaseSyncManager.uploadSingleTabunganTransaction(getApplication(), updatedTx, repository)
                PocketBaseSyncManager.uploadSingleTabunganLog(getApplication(), logEntry)
            }
        }
    }

    fun cancelTabunganTransaction(
        tx: TabunganTransaction,
        reason: String = "",
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!TabunganHelper.isActive(tx.status)) {
            onResult(false, if (isEn) "Transaction is already cancelled." else "Transaksi ini sudah dibatalkan.")
            return
        }
        viewModelScope.launch {
            val activeSchool = tx.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val currentUser = _currentUsername.value?.trim().orEmpty()
            val currentName = _waliName.value.trim().ifBlank { "Wali Asuh" }
            val now = System.currentTimeMillis()
            val cleanReason = reason.trim().ifBlank { "Dibatalkan oleh Wali Asuh" }

            val existingForStudent = repository.getTabunganTransactionsBySchoolList(activeSchool)
                .filter {
                    TabunganHelper.matchesStudentIdOrNis(it, tx.studentId, tx.studentNis) &&
                        TabunganHelper.matchesPrivateOwner(
                            ownerUsername = it.ownerWaliUsername,
                            ownerName = it.ownerWaliName,
                            currentUsername = tx.ownerWaliUsername,
                            currentWaliName = tx.ownerWaliName
                        )
                }
            val balanceBefore = TabunganHelper.computeSummaryByStudentId(existingForStudent, tx.studentId, tx.studentNis).balance
            val updatedTx = tx.copy(
                status = TabunganHelper.STATUS_CANCELLED,
                cancelledBy = currentName,
                cancelledReason = cleanReason,
                cancelledAt = now,
                updatedAt = now
            )
            val updatedList = existingForStudent.map { if (it.id == tx.id) updatedTx else it }
            val rawNetAfter = TabunganHelper.computeRawNetBalance(updatedList)
            if (rawNetAfter < 0L) {
                val deficit = kotlin.math.abs(rawNetAfter)
                onResult(
                    false,
                    if (isEn) {
                        "Cannot cancel deposit: balance would become negative (-${TabunganHelper.formatRupiah(deficit)}). Cancel or delete related expense(s) first."
                    } else {
                        "Titipan tidak bisa dibatalkan karena saldo akan minus (-${TabunganHelper.formatRupiah(deficit)}). Batalkan/hapus pengeluaran terkait terlebih dahulu."
                    }
                )
                return@launch
            }

            repository.updateTabunganTransaction(updatedTx)
            val balanceAfter = rawNetAfter.coerceAtLeast(0L)

            val logEntry = TabunganLog(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                transactionId = tx.id,
                studentId = tx.studentId,
                studentName = tx.studentName,
                studentClass = tx.studentClass,
                ownerWaliUsername = tx.ownerWaliUsername,
                ownerWaliName = tx.ownerWaliName,
                isPrivate = true,
                actionType = TabunganHelper.LOG_CANCEL,
                amount = tx.amount,
                balanceBefore = balanceBefore,
                balanceAfter = balanceAfter,
                summary = "Batalkan: ${tx.title.ifBlank { tx.transactionType }} ($cleanReason)",
                actorName = currentName,
                actorUsername = currentUser,
                schoolId = activeSchool,
                createdAt = now
            )
            repository.insertTabunganLog(logEntry)
            onResult(true, if (isEn) "Transaction cancelled." else "Transaksi dibatalkan & tercatat di log tabungan.")
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleTabunganTransaction(getApplication(), updatedTx, repository)
                PocketBaseSyncManager.uploadSingleTabunganLog(getApplication(), logEntry)
            }
        }
    }

    fun deleteTabunganTransaction(
        tx: TabunganTransaction,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        viewModelScope.launch {
            val activeSchool = tx.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val currentUser = _currentUsername.value?.trim().orEmpty()
            val currentName = _waliName.value.trim().ifBlank { "Wali Asuh" }
            val now = System.currentTimeMillis()

            val existingForStudent = repository.getTabunganTransactionsBySchoolList(activeSchool)
                .filter {
                    TabunganHelper.matchesStudentIdOrNis(it, tx.studentId, tx.studentNis) &&
                        TabunganHelper.matchesPrivateOwner(
                            ownerUsername = it.ownerWaliUsername,
                            ownerName = it.ownerWaliName,
                            currentUsername = tx.ownerWaliUsername,
                            currentWaliName = tx.ownerWaliName
                        )
                }
            val balanceBefore = TabunganHelper.computeSummaryByStudentId(existingForStudent, tx.studentId, tx.studentNis).balance
            val afterList = existingForStudent.filterNot { it.id == tx.id }
            val rawNetAfter = TabunganHelper.computeRawNetBalance(afterList)
            if (rawNetAfter < 0L) {
                val deficit = kotlin.math.abs(rawNetAfter)
                onResult(
                    false,
                    if (isEn) {
                        "Cannot delete deposit: balance would become negative (-${TabunganHelper.formatRupiah(deficit)}). Cancel or delete related expense(s) first."
                    } else {
                        "Titipan tidak bisa dihapus karena saldo akan minus (-${TabunganHelper.formatRupiah(deficit)}). Hapus/batalkan pengeluaran terkait terlebih dahulu."
                    }
                )
                return@launch
            }

            if (tx.proofPhotoLocalPath.isNotBlank()) {
                com.example.util.TabunganProofHelper.deleteLocalProofFile(tx.proofPhotoLocalPath)
            }
            repository.deleteTabunganTransaction(tx)
            val balanceAfter = rawNetAfter.coerceAtLeast(0L)

            // Catat log privat internal Tabungan SAJA — TIDAK menerbitkan DeletionLog publik sekolah
            val logEntry = TabunganLog(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                transactionId = tx.id,
                studentId = tx.studentId,
                studentName = tx.studentName,
                studentClass = tx.studentClass,
                ownerWaliUsername = tx.ownerWaliUsername,
                ownerWaliName = tx.ownerWaliName,
                isPrivate = true,
                actionType = TabunganHelper.LOG_DELETE,
                amount = tx.amount,
                balanceBefore = balanceBefore,
                balanceAfter = balanceAfter,
                summary = "Hapus permanen: ${tx.title.ifBlank { tx.transactionType }} (${TabunganHelper.formatRupiah(tx.amount)})",
                actorName = currentName,
                actorUsername = currentUser,
                schoolId = activeSchool,
                createdAt = now
            )
            repository.insertTabunganLog(logEntry)
            onResult(true, if (isEn) "Transaction deleted." else "Transaksi dihapus permanen (tercatat di log pribadi).")
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.deleteRemoteTabunganTransaction(getApplication(), tx.id)
                PocketBaseSyncManager.uploadSingleTabunganLog(getApplication(), logEntry)
            }
        }
    }

    suspend fun purgeExpiredTabunganProofsForSchool(
        schoolId: String,
        now: Long = System.currentTimeMillis()
    ): Int {
        val cleanSchool = schoolId.trim().ifBlank { "SRT1-KDR" }
        val txs = repository.getTabunganTransactionsBySchoolList(cleanSchool)
        var purgedCount = 0
        for (tx in txs) {
            val exp = tx.proofExpiresAt
            val expiredByTime = exp != null && exp > 0L && now >= exp
            if ((expiredByTime || tx.proofStatus.equals(TabunganHelper.PROOF_STATUS_EXPIRED, ignoreCase = true)) &&
                (!tx.isMediaPurgedFromServer || TabunganHelper.hasAnyProofReference(tx))
            ) {
                if (tx.proofPhotoLocalPath.isNotBlank()) {
                    com.example.util.TabunganProofHelper.deleteLocalProofFile(tx.proofPhotoLocalPath)
                }
                val purged = tx.copy(
                    proofPhotoLocalPath = "",
                    proofPhotoUrl = "",
                    proofPhotoFallbackUrl = "",
                    pbFilename = "",
                    proofStatus = TabunganHelper.PROOF_STATUS_EXPIRED,
                    isMediaPurgedFromServer = true,
                    updatedAt = maxOf(now, tx.updatedAt + 1L)
                )
                repository.updateTabunganTransaction(purged)
                purgedCount++
            }
        }
        return purgedCount
    }

    // ==========================================
    // KONSELING RAHASIA WALI ASUH (PRIVASI MUTLAK)
    // HANYA dilihat & dikelola oleh Wali Asuh bersangkutan (pemilik catatan)
    // Tidak dapat dilihat Admin Sekolah, Guru Ngaji, Wali lain, Portal Ortu, maupun lintas akun
    // ==========================================
    val konselingRecords: StateFlow<List<KonselingRecord>> = combine(
        repository.allKonselingRecords,
        repository.allStudents,
        _schoolProfile,
        _currentUserRole,
        combine(_currentUsername, _waliName) { u, w -> u to w }
    ) { allRecs, allStudents, profile, role, actorPair ->
        val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
        KonselingHelper.filterPrivateRecords(
            allRecords = allRecs,
            schoolId = tenant,
            role = role,
            currentUsername = actorPair.first,
            currentWaliName = actorPair.second,
            students = allStudents
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val konselingLogs: StateFlow<List<KonselingLog>> = combine(
        repository.allKonselingLogs,
        _schoolProfile,
        _currentUserRole,
        combine(_currentUsername, _waliName) { u, w -> u to w }
    ) { allLogs, profile, role, actorPair ->
        val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
        KonselingHelper.filterPrivateLogs(
            allLogs = allLogs,
            schoolId = tenant,
            role = role,
            currentUsername = actorPair.first,
            currentWaliName = actorPair.second
        )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun syncKonselingOnlineQuietly() {
        if (isUnitTestEnvironment()) return
        if (_currentUserRole.value != UserRole.WALI) return
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            PocketBaseSyncManager.syncKonselingOnlineQuietly(getApplication(), activeSchool, repository)
        }
    }

    fun saveKonselingRecord(
        student: ChildStudent,
        entryType: String,
        topic: String,
        urgencyLevel: String,
        moodLevel: String,
        title: String,
        summary: String,
        intervention: String = "",
        followUpPlan: String = "",
        followUpDate: Long? = null,
        sessionDate: Long = System.currentTimeMillis(),
        markCompleted: Boolean = false,
        photoPaths: String = "",
        photoUrls: String = "",
        shareWithTandem: Boolean = false,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (_currentUserRole.value != UserRole.WALI) {
            onResult(false, if (isEn) "Only the owning Wali Asuh can manage private counseling notes." else "Hanya Wali Asuh bersangkutan yang dapat mencatat konseling rahasia.")
            return
        }
        val cleanSummary = summary.trim()
        val cleanTitle = title.trim()
        if (cleanSummary.isBlank() && cleanTitle.isBlank()) {
            onResult(false, if (isEn) "Please fill in the counseling summary or title." else "Isi judul atau ringkasan catatan konseling terlebih dahulu.")
            return
        }
        val cleanEntryType = if (KonselingHelper.isGrowthEntry(entryType)) {
            KonselingHelper.ENTRY_PERKEMBANGAN
        } else {
            KonselingHelper.ENTRY_SESI
        }
        val resolvedTitle = cleanTitle.ifBlank {
            KonselingHelper.formatTopicLabel(topic, isEn)
        }
        val resolvedStatus = if (markCompleted) KonselingHelper.STATUS_SELESAI else KonselingHelper.STATUS_DIPANTAU

        viewModelScope.launch {
            val activeSchool = student.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val currentUser = _currentUsername.value?.trim().orEmpty()
            val currentName = _waliName.value.trim().ifBlank { "Wali Asuh" }
            val ownerUser = currentUser.ifBlank { student.assignedWaliUsername.trim() }
            val ownerName = currentName
            val now = System.currentTimeMillis()
            val recId = PocketBaseSyncManager.generateCloudSafeId()

            val newRecord = KonselingRecord(
                id = recId,
                studentId = student.id,
                studentName = student.name,
                studentNis = student.nis,
                studentClass = student.classGrade,
                studentDorm = student.dormitory,
                ownerWaliUsername = ownerUser,
                ownerWaliName = ownerName,
                isConfidential = true,
                shareWithTandem = shareWithTandem,
                entryType = cleanEntryType,
                topic = topic.trim().ifBlank { KonselingHelper.TOPIC_ADAPTASI },
                urgencyLevel = urgencyLevel.trim().ifBlank { KonselingHelper.URGENCY_RINGAN },
                moodLevel = moodLevel.trim().ifBlank { KonselingHelper.MOOD_NETRAL },
                title = resolvedTitle,
                summary = cleanSummary,
                intervention = intervention.trim(),
                followUpPlan = followUpPlan.trim(),
                followUpDate = followUpDate,
                status = resolvedStatus,
                sessionDate = sessionDate,
                photoPaths = photoPaths,
                photoUrls = photoUrls,
                schoolId = activeSchool,
                createdAt = now,
                updatedAt = now
            )
            repository.insertKonselingRecord(newRecord)

            val logEntry = KonselingLog(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                recordId = newRecord.id,
                studentId = student.id,
                studentName = student.name,
                studentClass = student.classGrade,
                ownerWaliUsername = ownerUser,
                ownerWaliName = ownerName,
                isConfidential = true,
                actionType = if (cleanEntryType == KonselingHelper.ENTRY_PERKEMBANGAN) {
                    KonselingHelper.LOG_INPUT_GROWTH
                } else {
                    KonselingHelper.LOG_INPUT_SESI
                },
                summary = buildString {
                    append(resolvedTitle)
                    append(" • ")
                    append(KonselingHelper.formatTopicLabel(newRecord.topic, false))
                },
                actorName = currentName,
                actorUsername = currentUser,
                schoolId = activeSchool,
                createdAt = now
            )
            repository.insertKonselingLog(logEntry)
            onResult(
                true,
                if (shareWithTandem) {
                    if (isEn) "Counseling note saved (shared read-only with Tandem team)." else "Catatan konseling tersimpan & dibagikan (baca-saja) ke rekan tandem."
                } else {
                    if (isEn) "Private counseling note saved (owner-only)." else "Catatan konseling rahasia berhasil disimpan (khusus Anda)."
                }
            )
            if (!isUnitTestEnvironment()) {
                val synced = PocketBaseSyncManager.uploadSingleKonselingRecordWithPhotos(getApplication(), newRecord)
                if (synced.photoUrls != newRecord.photoUrls) {
                    repository.updateKonselingRecord(synced)
                }
                PocketBaseSyncManager.uploadSingleKonselingLog(getApplication(), logEntry)
            }
        }
    }

    fun editKonselingRecord(
        existingRecord: KonselingRecord,
        entryType: String,
        topic: String,
        urgencyLevel: String,
        moodLevel: String,
        title: String,
        summary: String,
        intervention: String = "",
        followUpPlan: String = "",
        followUpDate: Long? = existingRecord.followUpDate,
        sessionDate: Long = existingRecord.sessionDate,
        markCompleted: Boolean = KonselingHelper.isCompleted(existingRecord.status),
        photoPaths: String = existingRecord.photoPaths,
        photoUrls: String = existingRecord.photoUrls,
        shareWithTandem: Boolean = existingRecord.shareWithTandem,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        val currentUser = _currentUsername.value?.trim().orEmpty()
        val currentName = _waliName.value.trim().ifBlank { "Wali Asuh" }
        if (_currentUserRole.value != UserRole.WALI ||
            !KonselingHelper.matchesOwnerOnly(
                ownerUsername = existingRecord.ownerWaliUsername,
                ownerName = existingRecord.ownerWaliName,
                currentUsername = currentUser,
                currentWaliName = currentName
            )
        ) {
            onResult(false, if (isEn) "Access denied: confidential record belongs to another caregiver." else "Akses ditolak: catatan rahasia ini bukan milik akun Anda.")
            return
        }
        val cleanSummary = summary.trim()
        val cleanTitle = title.trim()
        if (cleanSummary.isBlank() && cleanTitle.isBlank()) {
            onResult(false, if (isEn) "Please fill in the counseling summary or title." else "Isi judul atau ringkasan catatan konseling.")
            return
        }
        val cleanEntryType = if (KonselingHelper.isGrowthEntry(entryType)) {
            KonselingHelper.ENTRY_PERKEMBANGAN
        } else {
            KonselingHelper.ENTRY_SESI
        }
        val resolvedTitle = cleanTitle.ifBlank { KonselingHelper.formatTopicLabel(topic, isEn) }
        val resolvedStatus = if (markCompleted) KonselingHelper.STATUS_SELESAI else KonselingHelper.STATUS_DIPANTAU

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val activeSchool = existingRecord.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val updated = existingRecord.copy(
                isConfidential = true,
                shareWithTandem = shareWithTandem,
                entryType = cleanEntryType,
                topic = topic.trim().ifBlank { KonselingHelper.TOPIC_ADAPTASI },
                urgencyLevel = urgencyLevel.trim().ifBlank { KonselingHelper.URGENCY_RINGAN },
                moodLevel = moodLevel.trim().ifBlank { KonselingHelper.MOOD_NETRAL },
                title = resolvedTitle,
                summary = cleanSummary,
                intervention = intervention.trim(),
                followUpPlan = followUpPlan.trim(),
                followUpDate = followUpDate,
                status = resolvedStatus,
                sessionDate = sessionDate,
                photoPaths = photoPaths,
                photoUrls = photoUrls,
                updatedAt = now
            )
            repository.updateKonselingRecord(updated)
            com.example.util.KonselingPhotoHelper.deleteRemovedLocalPhotos(
                oldRecord = existingRecord,
                newSlots = com.example.util.KonselingPhotoHelper.extractSlots(updated)
            )

            val logEntry = KonselingLog(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                recordId = updated.id,
                studentId = updated.studentId,
                studentName = updated.studentName,
                studentClass = updated.studentClass,
                ownerWaliUsername = updated.ownerWaliUsername,
                ownerWaliName = updated.ownerWaliName,
                isConfidential = true,
                actionType = KonselingHelper.LOG_EDIT,
                summary = "Edit: $resolvedTitle",
                actorName = currentName,
                actorUsername = currentUser,
                schoolId = activeSchool,
                createdAt = now
            )
            repository.insertKonselingLog(logEntry)
            onResult(true, if (isEn) "Counseling note updated." else "Catatan konseling rahasia berhasil diperbarui.")
            if (!isUnitTestEnvironment()) {
                val synced = PocketBaseSyncManager.uploadSingleKonselingRecordWithPhotos(getApplication(), updated)
                if (synced.photoUrls != updated.photoUrls) {
                    repository.updateKonselingRecord(synced)
                }
                PocketBaseSyncManager.uploadSingleKonselingLog(getApplication(), logEntry)
            }
        }
    }

    fun toggleKonselingStatus(
        record: KonselingRecord,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        val currentUser = _currentUsername.value?.trim().orEmpty()
        val currentName = _waliName.value.trim().ifBlank { "Wali Asuh" }
        if (_currentUserRole.value != UserRole.WALI ||
            !KonselingHelper.matchesOwnerOnly(
                ownerUsername = record.ownerWaliUsername,
                ownerName = record.ownerWaliName,
                currentUsername = currentUser,
                currentWaliName = currentName
            )
        ) {
            onResult(false, if (isEn) "Access denied." else "Akses ditolak.")
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val activeSchool = record.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val currentlyCompleted = KonselingHelper.isCompleted(record.status)
            val nextStatus = if (currentlyCompleted) KonselingHelper.STATUS_DIPANTAU else KonselingHelper.STATUS_SELESAI
            val updated = record.copy(status = nextStatus, updatedAt = now)
            repository.updateKonselingRecord(updated)

            val logEntry = KonselingLog(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                recordId = record.id,
                studentId = record.studentId,
                studentName = record.studentName,
                studentClass = record.studentClass,
                ownerWaliUsername = record.ownerWaliUsername,
                ownerWaliName = record.ownerWaliName,
                isConfidential = true,
                actionType = if (currentlyCompleted) KonselingHelper.LOG_REOPEN else KonselingHelper.LOG_COMPLETE,
                summary = if (currentlyCompleted) {
                    "Pantau kembali: ${record.title}"
                } else {
                    "Dituntaskan / Membaik: ${record.title}"
                },
                actorName = currentName,
                actorUsername = currentUser,
                schoolId = activeSchool,
                createdAt = now
            )
            repository.insertKonselingLog(logEntry)
            onResult(
                true,
                if (currentlyCompleted) {
                    if (isEn) "Reopened for follow-up." else "Status diubah ke Perlu Tindak Lanjut."
                } else {
                    if (isEn) "Marked as resolved." else "Catatan ditandai Selesai / Membaik."
                }
            )
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleKonselingRecord(getApplication(), updated)
                PocketBaseSyncManager.uploadSingleKonselingLog(getApplication(), logEntry)
            }
        }
    }

    fun deleteKonselingRecord(
        record: KonselingRecord,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        val currentUser = _currentUsername.value?.trim().orEmpty()
        val currentName = _waliName.value.trim().ifBlank { "Wali Asuh" }
        if (_currentUserRole.value != UserRole.WALI ||
            !KonselingHelper.matchesOwnerOnly(
                ownerUsername = record.ownerWaliUsername,
                ownerName = record.ownerWaliName,
                currentUsername = currentUser,
                currentWaliName = currentName
            )
        ) {
            onResult(false, if (isEn) "Access denied." else "Akses ditolak.")
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val activeSchool = record.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            repository.deleteKonselingRecord(record)
            com.example.util.KonselingPhotoHelper.extractSlots(record).forEach { slot ->
                com.example.util.KonselingPhotoHelper.deleteLocalPhotoFile(slot.localPath)
            }

            // Log audit PRIVAT internal konseling SAJA — TIDAK pernah mengirim DeletionLog publik sekolah
            val logEntry = KonselingLog(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                recordId = record.id,
                studentId = record.studentId,
                studentName = record.studentName,
                studentClass = record.studentClass,
                ownerWaliUsername = record.ownerWaliUsername,
                ownerWaliName = record.ownerWaliName,
                isConfidential = true,
                actionType = KonselingHelper.LOG_DELETE,
                summary = "Hapus permanen: ${record.title.ifBlank { KonselingHelper.formatTopicLabel(record.topic, false) }}",
                actorName = currentName,
                actorUsername = currentUser,
                schoolId = activeSchool,
                createdAt = now
            )
            repository.insertKonselingLog(logEntry)
            onResult(true, if (isEn) "Counseling note deleted privately." else "Catatan konseling dihapus (tercatat di log privat Anda).")
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.deleteRemoteKonselingRecord(getApplication(), record.id)
                PocketBaseSyncManager.uploadSingleKonselingLog(getApplication(), logEntry)
            }
        }
    }

    // =========================================================================
    // JADWAL KERJA WALI ASUH (DIATUR ADMIN SEKOLAH & ANAK ADMIN — TANPA NOTIF)
    // =========================================================================
    fun canManageSchoolSchedule(): Boolean {
        val role = _currentUserRole.value
        return role == UserRole.ADMIN ||
            role == UserRole.SUPERADMIN ||
            isAnakSuperAdmin.value ||
            isAnakAdminSekolah.value
    }

    fun canPinScheduleTasks(): Boolean = canManageSchoolSchedule() || isAnakAdminPenyematan.value

    private fun scheduleActorName(): String {
        val profile = _schoolProfile.value
        return when (_currentUserRole.value) {
            UserRole.ADMIN -> profile.adminName.ifBlank { "Admin Sekolah" }
            UserRole.SUPERADMIN -> "SuperAdmin"
            UserRole.WALI -> _waliName.value.ifBlank {
                when {
                    isAnakAdminSekolah.value -> "Anak Admin Utama"
                    isAnakAdminPenyematan.value -> "Anak Admin Penyematan"
                    else -> "Wali Asuh"
                }
            }
            else -> _waliName.value.ifBlank { "Admin Sekolah" }
        }
    }

    fun ensureSchoolShiftCodesSeeded(schoolId: String = _schoolProfile.value.tenantCode) {
        val tenant = schoolId.trim().ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            val existing = repository.getWaliShiftCodesBySchoolList(tenant)
            if (existing.isEmpty()) {
                val seeded = WaliScheduleHelper.defaultShiftCodes(tenant).map { sc ->
                    val deterministicId = PocketBaseIdCodec.stablePositiveHash(
                        "shift_code:${tenant.uppercase()}:${WaliScheduleHelper.normalizeCode(sc.code)}"
                    )
                    sc.copy(id = deterministicId)
                }
                repository.insertAllWaliShiftCodes(seeded)
                if (!isUnitTestEnvironment()) {
                    PocketBaseSyncManager.uploadWaliShiftCodes(getApplication(), seeded)
                }
            } else {
                // Bersihkan duplikat kode shift lama jika pernah ter-seed ganda lintas perangkat
                val grouped = existing.groupBy { WaliScheduleHelper.normalizeCode(it.code) }
                grouped.values.forEach { dupList ->
                    if (dupList.size > 1) {
                        val keep = dupList.maxWithOrNull(compareBy<WaliShiftCode> { it.updatedAt }.thenBy { it.id })
                        dupList.filter { it.id != keep?.id }.forEach { extra ->
                            repository.deleteWaliShiftCode(extra)
                        }
                    }
                }
            }
        }
    }

    fun saveWaliShiftCode(
        existing: WaliShiftCode?,
        code: String,
        name: String,
        shiftGroup: String,
        zoneLabel: String,
        timeRange: String,
        startHour: Int,
        endHour: Int,
        workHours: Int,
        colorHex: String,
        sopNotes: String,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!canManageSchoolSchedule()) {
            onResult(false, if (isEn) "Only school admin can edit shift codes." else "Hanya admin sekolah yang boleh mengatur daftar kode shift.")
            return
        }
        val cleanCode = code.trim().uppercase()
        val cleanName = name.trim()
        if (cleanCode.isBlank() || cleanName.isBlank()) {
            onResult(false, if (isEn) "Shift code and name are required." else "Kode dan nama shift wajib diisi.")
            return
        }
        viewModelScope.launch {
            val tenant = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            var currentList = repository.getWaliShiftCodesBySchoolList(tenant)
            if (currentList.isEmpty()) {
                val seeded = WaliScheduleHelper.defaultShiftCodes(tenant).map {
                    it.copy(id = PocketBaseSyncManager.generateCloudSafeId())
                }
                repository.insertAllWaliShiftCodes(seeded)
                currentList = seeded
            }
            val now = System.currentTimeMillis()
            val duplicate = currentList.firstOrNull {
                it.code.equals(cleanCode, ignoreCase = true) && it.id != (existing?.id ?: -1L)
            }
            val targetId = when {
                existing != null && existing.id > 0L -> existing.id
                duplicate != null && duplicate.id > 0L -> duplicate.id
                else -> PocketBaseSyncManager.generateCloudSafeId()
            }
            val model = WaliShiftCode(
                id = targetId,
                schoolId = tenant,
                code = cleanCode,
                name = cleanName,
                shiftGroup = shiftGroup.trim().uppercase().ifBlank { WaliScheduleHelper.GROUP_PAGI },
                zoneLabel = zoneLabel.trim(),
                timeRange = timeRange.trim(),
                startHour = startHour.coerceIn(0, 23),
                endHour = endHour.coerceIn(0, 23),
                workHours = workHours.coerceAtLeast(0),
                colorHex = colorHex.trim().ifBlank { "#0284C7" },
                sopNotes = sopNotes.trim(),
                sortOrder = existing?.sortOrder ?: duplicate?.sortOrder ?: (currentList.size + 1),
                isActive = true,
                createdAt = existing?.createdAt ?: duplicate?.createdAt ?: now,
                updatedAt = now
            )
            repository.insertWaliShiftCode(model)
            onResult(true, if (isEn) "Shift code $cleanCode saved." else "Kode shift $cleanCode berhasil disimpan.")
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleWaliShiftCode(getApplication(), model)
            }
        }
    }

    fun deleteWaliShiftCode(
        shiftCode: WaliShiftCode,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!canManageSchoolSchedule()) {
            onResult(false, if (isEn) "Only school admin can delete shift codes." else "Hanya admin sekolah yang boleh menghapus kode shift.")
            return
        }
        viewModelScope.launch {
            val tenant = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val currentList = repository.getWaliShiftCodesBySchoolList(tenant)
            if (currentList.isEmpty()) {
                // Jika masih memakai default virtual, materialize dulu lalu hapus kode terpilih
                val seeded = WaliScheduleHelper.defaultShiftCodes(tenant)
                    .filterNot { it.code.equals(shiftCode.code, ignoreCase = true) }
                    .map { it.copy(id = PocketBaseSyncManager.generateCloudSafeId()) }
                repository.insertAllWaliShiftCodes(seeded)
                onResult(true, if (isEn) "Shift code ${shiftCode.code} removed." else "Kode shift ${shiftCode.code} dihapus.")
                if (!isUnitTestEnvironment()) {
                    PocketBaseSyncManager.uploadWaliShiftCodes(getApplication(), seeded)
                }
            } else {
                repository.deleteWaliShiftCode(shiftCode)
                onResult(true, if (isEn) "Shift code ${shiftCode.code} deleted." else "Kode shift ${shiftCode.code} dihapus.")
                if (!isUnitTestEnvironment() && shiftCode.id > 0L) {
                    PocketBaseSyncManager.deleteRemoteWaliShiftCode(getApplication(), shiftCode.id)
                }
            }
        }
    }

    fun resetSchoolShiftCodesToDefault(onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!canManageSchoolSchedule()) {
            onResult(false, if (isEn) "Only school admin can reset shift codes." else "Hanya admin sekolah yang boleh mengatur kode shift.")
            return
        }
        viewModelScope.launch {
            val tenant = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val existing = repository.getWaliShiftCodesBySchoolList(tenant)
            repository.deleteWaliShiftCodesBySchool(tenant)
            val defaults = WaliScheduleHelper.defaultShiftCodes(tenant).map {
                it.copy(id = PocketBaseSyncManager.generateCloudSafeId())
            }
            repository.insertAllWaliShiftCodes(defaults)
            onResult(true, if (isEn) "Default official shift codes restored." else "Daftar kode shift resmi berhasil dipulihkan.")
            if (!isUnitTestEnvironment()) {
                existing.forEach { old ->
                    if (old.id > 0L) PocketBaseSyncManager.deleteRemoteWaliShiftCode(getApplication(), old.id)
                }
                PocketBaseSyncManager.uploadWaliShiftCodes(getApplication(), defaults)
            }
        }
    }

    fun syncScheduleMembersFromWaliAccounts(
        monthKey: String,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!canManageSchoolSchedule()) {
            onResult(false, if (isEn) "Only school admin can manage the roster." else "Hanya admin sekolah yang boleh mengatur anggota jadwal.")
            return
        }
        viewModelScope.launch {
            val tenant = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val accounts = repository.getWaliAccountsBySchoolList(tenant)
                .filter { !it.isSpecialPortalRole() }
                .sortedBy { it.name.lowercase() }
            if (accounts.isEmpty()) {
                onResult(false, if (isEn) "No registered Wali Asuh accounts in this school yet." else "Belum ada akun Wali Asuh terdaftar di sekolah ini.")
                return@launch
            }
            val existing = repository.getWaliScheduleEntriesBySchoolAndMonthList(tenant, monthKey)
            val now = System.currentTimeMillis()
            val actor = scheduleActorName()
            val maxSort = existing.maxOfOrNull { it.sortOrder } ?: 0
            var nextSort = maxSort + 1
            val toInsert = mutableListOf<WaliScheduleEntry>()

            accounts.forEach { acc ->
                val alreadyExists = existing.any { entry ->
                    (acc.username.isNotBlank() && entry.waliUsername.equals(acc.username, ignoreCase = true)) ||
                        entry.waliName.equals(acc.name, ignoreCase = true)
                }
                if (!alreadyExists) {
                    toInsert.add(
                        WaliScheduleEntry(
                            id = PocketBaseSyncManager.generateCloudSafeId(),
                            schoolId = tenant,
                            monthKey = monthKey,
                            waliAccountId = acc.id,
                            waliUsername = acc.username,
                            waliName = acc.name,
                            waliCode = acc.dormitory.take(1).uppercase(),
                            sortOrder = nextSort++,
                            updatedBy = actor,
                            createdAt = now,
                            updatedAt = now
                        )
                    )
                }
            }

            if (toInsert.isEmpty()) {
                onResult(true, if (isEn) "All Wali Asuh are already listed in $monthKey." else "Semua akun Wali Asuh sudah ada di jadwal bulan ini.")
                return@launch
            }
            repository.insertAllWaliScheduleEntries(toInsert)
            onResult(true, if (isEn) "Added ${toInsert.size} Wali Asuh to schedule." else "${toInsert.size} Wali Asuh ditambahkan ke jadwal.")
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadWaliScheduleEntries(getApplication(), toInsert)
            }
        }
    }

    fun addWaliScheduleMember(
        monthKey: String,
        waliName: String,
        waliCode: String = "",
        waliUsername: String = "",
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!canManageSchoolSchedule()) {
            onResult(false, if (isEn) "Only school admin can add schedule members." else "Hanya admin sekolah yang boleh menambah personel jadwal.")
            return
        }
        val cleanName = waliName.trim()
        if (cleanName.isBlank()) {
            onResult(false, if (isEn) "Caregiver name is required." else "Nama Wali Asuh wajib diisi.")
            return
        }
        viewModelScope.launch {
            val tenant = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val existing = repository.getWaliScheduleEntriesBySchoolAndMonthList(tenant, monthKey)
            val matchedAcc = repository.getWaliAccountsBySchoolList(tenant).firstOrNull { acc ->
                (waliUsername.isNotBlank() && acc.username.equals(waliUsername, ignoreCase = true)) ||
                    acc.name.equals(cleanName, ignoreCase = true)
            }
            val now = System.currentTimeMillis()
            val entry = WaliScheduleEntry(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                schoolId = tenant,
                monthKey = monthKey,
                waliAccountId = matchedAcc?.id ?: 0L,
                waliUsername = waliUsername.trim().ifBlank { matchedAcc?.username.orEmpty() },
                waliName = cleanName,
                waliCode = waliCode.trim().uppercase(),
                sortOrder = (existing.maxOfOrNull { it.sortOrder } ?: 0) + 1,
                updatedBy = scheduleActorName(),
                createdAt = now,
                updatedAt = now
            )
            repository.insertWaliScheduleEntry(entry)
            onResult(true, if (isEn) "$cleanName added to schedule." else "$cleanName berhasil ditambahkan ke jadwal.")
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleWaliScheduleEntry(getApplication(), entry)
            }
        }
    }

    fun deleteWaliScheduleMember(
        entry: WaliScheduleEntry,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!canManageSchoolSchedule()) {
            onResult(false, if (isEn) "Only school admin can remove schedule rows." else "Hanya admin sekolah yang boleh menghapus baris jadwal.")
            return
        }
        viewModelScope.launch {
            repository.deleteWaliScheduleEntry(entry)
            onResult(true, if (isEn) "${entry.waliName} removed from month roster." else "${entry.waliName} dihapus dari jadwal bulan ini.")
            if (!isUnitTestEnvironment() && entry.id > 0L) {
                PocketBaseSyncManager.deleteRemoteWaliScheduleEntry(getApplication(), entry.id)
            }
        }
    }

    fun updateWaliScheduleDayCell(
        entry: WaliScheduleEntry,
        day: Int,
        shiftCode: String,
        pinsForDay: List<PinnedTaskItem>,
        leaveForDay: LeaveDayInfo?,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        val canFullEdit = canManageSchoolSchedule()
        val canPinOnly = !canFullEdit && canPinScheduleTasks()
        if (!canFullEdit && !canPinOnly) {
            onResult(false, if (isEn) "Only school admin can edit schedules or pin tasks." else "Hanya admin sekolah yang boleh mengubah jadwal, menyematkan tugas, atau input izin.")
            return
        }
        val maxDay = WaliScheduleHelper.daysInMonth(entry.monthKey)
        if (day !in 1..maxDay) {
            onResult(false, if (isEn) "Invalid day for this month." else "Tanggal tidak valid pada bulan ini.")
            return
        }
        viewModelScope.launch {
            val dayPins = WaliScheduleHelper.parseDayPins(entry.dayPinsJson).toMutableMap()
            val cleanPins = pinsForDay.filter { it.label.isNotBlank() }
            if (cleanPins.isEmpty()) dayPins.remove(day) else dayPins[day] = cleanPins

            val updated = if (canPinOnly) {
                // Anak Admin Penyematan hanya boleh mengubah penyematan tugas & jaga RS/Faskes; shift & izin tetap terkunci.
                entry.copy(
                    dayPinsJson = WaliScheduleHelper.serializeDayPins(dayPins),
                    updatedBy = scheduleActorName(),
                    updatedAt = System.currentTimeMillis()
                )
            } else {
                val dayCodes = WaliScheduleHelper.parseDayCodes(entry.dayCodesJson).toMutableMap()
                val cleanCode = shiftCode.trim().uppercase()
                if (cleanCode.isBlank()) dayCodes.remove(day) else dayCodes[day] = cleanCode

                val dayLeaves = WaliScheduleHelper.parseDayLeaves(entry.dayLeaveJson).toMutableMap()
                if (leaveForDay == null || leaveForDay.status.isBlank()) {
                    dayLeaves.remove(day)
                } else {
                    dayLeaves[day] = leaveForDay
                }

                entry.copy(
                    dayCodesJson = WaliScheduleHelper.serializeDayCodes(dayCodes),
                    dayPinsJson = WaliScheduleHelper.serializeDayPins(dayPins),
                    dayLeaveJson = WaliScheduleHelper.serializeDayLeaves(dayLeaves),
                    updatedBy = scheduleActorName(),
                    updatedAt = System.currentTimeMillis()
                )
            }
            repository.updateWaliScheduleEntry(updated)
            val successMsg = if (canPinOnly) {
                if (isEn) "Pinned tasks on Day $day saved for ${entry.waliName}."
                else "Penyematan tugas Tgl $day untuk ${entry.waliName} disimpan."
            } else {
                if (isEn) "Day $day updated for ${entry.waliName}."
                else "Jadwal Tgl $day untuk ${entry.waliName} disimpan."
            }
            onResult(true, successMsg)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleWaliScheduleEntry(getApplication(), updated)
            }
        }
    }

    fun applyShiftPatternToRow(
        entry: WaliScheduleEntry,
        startDay: Int,
        patternCodes: List<String>,
        repeatUntilEndOfMonth: Boolean = true,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!canManageSchoolSchedule()) {
            onResult(false, if (isEn) "Only school admin can edit schedules." else "Hanya admin sekolah yang boleh mengubah jadwal.")
            return
        }
        val cleanPattern = patternCodes.map { it.trim().uppercase() }.filter { it.isNotBlank() }
        if (cleanPattern.isEmpty()) {
            onResult(false, if (isEn) "Select at least one shift code." else "Pilih minimal satu kode shift untuk pola rotasi.")
            return
        }
        viewModelScope.launch {
            val maxDay = WaliScheduleHelper.daysInMonth(entry.monthKey)
            val safeStart = startDay.coerceIn(1, maxDay)
            val dayCodes = WaliScheduleHelper.parseDayCodes(entry.dayCodesJson).toMutableMap()
            if (repeatUntilEndOfMonth) {
                var idx = 0
                for (d in safeStart..maxDay) {
                    dayCodes[d] = cleanPattern[idx % cleanPattern.size]
                    idx++
                }
            } else {
                cleanPattern.forEachIndexed { idx, code ->
                    val d = safeStart + idx
                    if (d <= maxDay) dayCodes[d] = code
                }
            }
            val updated = entry.copy(
                dayCodesJson = WaliScheduleHelper.serializeDayCodes(dayCodes),
                updatedBy = scheduleActorName(),
                updatedAt = System.currentTimeMillis()
            )
            repository.updateWaliScheduleEntry(updated)
            onResult(true, if (isEn) "Pattern applied to ${entry.waliName}." else "Pola rotasi berhasil diterapkan ke ${entry.waliName}.")
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleWaliScheduleEntry(getApplication(), updated)
            }
        }
    }

    fun importScheduleMatrixCsv(
        monthKey: String,
        csvText: String,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!canManageSchoolSchedule()) {
            onResult(false, if (isEn) "Only school admin can import schedules." else "Hanya admin sekolah yang boleh mengimpor matriks jadwal.")
            return
        }
        viewModelScope.launch {
            val tenant = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val existing = repository.getWaliScheduleEntriesBySchoolAndMonthList(tenant, monthKey)
            val accounts = repository.getWaliAccountsBySchoolList(tenant)
            val parsed = WaliScheduleHelper.parseMatrixCsv(
                rawText = csvText,
                monthKey = monthKey,
                schoolId = tenant,
                existingEntries = existing,
                waliAccounts = accounts,
                updatedBy = scheduleActorName()
            ).map { entry ->
                if (entry.id > 0L) entry else entry.copy(id = PocketBaseSyncManager.generateCloudSafeId())
            }
            if (parsed.isEmpty()) {
                onResult(false, if (isEn) "No valid schedule rows found in text/CSV." else "Tidak ditemukan baris jadwal valid. Pastikan format tabel memuat Nama dan kode shift harian.")
                return@launch
            }
            repository.insertAllWaliScheduleEntries(parsed)
            onResult(true, if (isEn) "Imported ${parsed.size} caregiver schedules for $monthKey!" else "Berhasil mengimpor ${parsed.size} jadwal Wali Asuh untuk $monthKey!")
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadWaliScheduleEntries(getApplication(), parsed)
            }
        }
    }

    fun sendParentMessage(
        student: ChildStudent,
        messageContent: String,
        senderRole: String,
        onComplete: () -> Unit = {}
    ) {
        val cleanText = messageContent.trim()
        if (cleanText.isBlank()) return
        viewModelScope.launch {
            val activeSchool = student.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val existingLink = repository.getParentAccessLinkByStudentId(student.id, activeSchool)
            val isParentSender = senderRole.equals("PARENT", ignoreCase = true)
            val senderDisplay = if (isParentSender) {
                existingLink?.parentName?.ifBlank { student.motherName.ifBlank { "Orang Tua ${student.name}" } }
                    ?: student.motherName.ifBlank { "Orang Tua ${student.name}" }
            } else {
                _waliName.value.trim().ifBlank { "Wali Asuh" }
            }
            val waliUser = student.assignedWaliUsername.ifBlank {
                if (!isParentSender) _currentUsername.value.orEmpty() else existingLink?.assignedWaliUsername.orEmpty()
            }
            val waliDisplay = student.assignedWaliName.ifBlank {
                if (!isParentSender) _waliName.value else existingLink?.assignedWaliName.orEmpty()
            }
            val now = System.currentTimeMillis()
            val msg = ParentMessage(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                studentId = student.id,
                studentName = student.name,
                parentName = existingLink?.parentName?.ifBlank { student.motherName } ?: student.motherName,
                waliUsername = waliUser,
                waliName = waliDisplay,
                senderRole = if (isParentSender) "PARENT" else "WALI",
                senderName = senderDisplay,
                messageContent = cleanText,
                isReadByWali = !isParentSender,
                isReadByParent = isParentSender,
                schoolId = activeSchool,
                createdAt = now,
                updatedAt = now
            )
            repository.insertParentMessage(msg)
            onComplete()
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleParentMessage(getApplication(), msg)
            }
        }
    }

    fun markParentMessagesAsRead(studentId: Long, readerRole: String) {
        viewModelScope.launch {
            val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            if (readerRole.equals("PARENT", ignoreCase = true)) {
                repository.markParentMessagesReadByParent(studentId, activeSchool)
            } else {
                repository.markParentMessagesReadByWali(studentId, activeSchool)
            }
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.syncParentRelationsOnlineQuietly(getApplication(), activeSchool, repository)
            }
        }
    }

    fun deleteParentMessage(
        message: ParentMessage,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val activeSchool = message.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val deletionLog = DeletionLog(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                category = DeletionLog.CATEGORY_PARENT_MESSAGE,
                studentId = message.studentId,
                studentName = message.studentName,
                studentClass = "",
                recordId = message.id,
                deletedSummary = ParentMessageHelper.displayPreviewText(message, false).take(60),
                deletedBy = _waliName.value.ifBlank { message.senderName },
                deletedByUsername = _currentUsername.value.orEmpty(),
                schoolId = activeSchool,
                createdAt = System.currentTimeMillis()
            )
            repository.insertDeletionLog(deletionLog)
            repository.deleteParentMessageById(message.id)
            repository.deleteChatMediaLocalSave(message.id)
            onComplete()
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleDeletionLog(getApplication(), deletionLog)
                PocketBaseSyncManager.deleteRemoteParentMessage(getApplication(), message.id)
            }
        }
    }

    fun syncParentRelationsQuietly() {
        if (isUnitTestEnvironment()) return
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            PocketBaseSyncManager.syncParentRelationsOnlineQuietly(getApplication(), activeSchool, repository)
        }
    }

    fun saveParentExpectation(
        student: ChildStudent,
        focusTags: List<String>,
        characterExpectation: String,
        adviceFocusNotes: String = "",
        parentPrayerMessage: String = "",
        existingExpectation: ParentExpectation? = null,
        onComplete: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        val cleanExpectation = characterExpectation.trim()
        if (cleanExpectation.isBlank()) {
            onComplete(
                false,
                if (isEn) {
                    "Please write your character expectation for your child first."
                } else {
                    "Mohon tuliskan harapan karakter ananda terlebih dahulu."
                }
            )
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val activeSchool = student.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val existingLink = repository.getParentAccessLinkByStudentId(student.id, activeSchool)
            val resolvedParentName = existingLink?.parentName?.ifBlank { student.motherName }
                ?: student.motherName.ifBlank { _waliName.value.ifBlank { "Orang Tua ${student.name}" } }
            val resolvedWaliUser = student.assignedWaliUsername.ifBlank {
                existingLink?.assignedWaliUsername.orEmpty()
            }
            val resolvedWaliName = student.assignedWaliName.ifBlank {
                existingLink?.assignedWaliName.orEmpty()
            }
            val item = if (existingExpectation != null) {
                existingExpectation.copy(
                    studentId = student.id,
                    studentName = student.name,
                    studentNis = student.nis,
                    studentClass = student.classGrade,
                    studentDorm = student.dormitory,
                    parentName = resolvedParentName,
                    waliUsername = resolvedWaliUser,
                    waliName = resolvedWaliName,
                    characterFocusCsv = ParentExpectationHelper.formatFocusCsv(focusTags),
                    characterExpectation = cleanExpectation,
                    adviceFocusNotes = adviceFocusNotes.trim(),
                    parentPrayerMessage = parentPrayerMessage.trim(),
                    isReadByWali = false,
                    schoolId = activeSchool,
                    updatedAt = now
                )
            } else {
                ParentExpectation(
                    id = PocketBaseSyncManager.generateCloudSafeId(),
                    studentId = student.id,
                    studentName = student.name,
                    studentNis = student.nis,
                    studentClass = student.classGrade,
                    studentDorm = student.dormitory,
                    parentName = resolvedParentName,
                    waliUsername = resolvedWaliUser,
                    waliName = resolvedWaliName,
                    characterFocusCsv = ParentExpectationHelper.formatFocusCsv(focusTags),
                    characterExpectation = cleanExpectation,
                    adviceFocusNotes = adviceFocusNotes.trim(),
                    parentPrayerMessage = parentPrayerMessage.trim(),
                    isReadByWali = false,
                    waliFollowUpNote = "",
                    waliRespondedAt = 0L,
                    schoolId = activeSchool,
                    createdAt = now,
                    updatedAt = now
                )
            }
            repository.insertParentExpectation(item)
            onComplete(
                true,
                if (isEn) {
                    "Character expectations saved! Wali Asuh will review and nurture this together."
                } else {
                    "Harapan karakter tersimpan! Wali Asuh akan membacanya untuk ikhtiar bersama."
                }
            )
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleParentExpectation(getApplication(), item)
            }
        }
    }

    fun deleteParentExpectation(
        expectation: ParentExpectation,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            repository.deleteParentExpectation(expectation)
            onComplete()
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.deleteRemoteParentExpectation(getApplication(), expectation.id)
            }
        }
    }

    fun markParentExpectationsReadByWali(studentId: Long) {
        if (studentId <= 0L) return
        viewModelScope.launch {
            val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val now = System.currentTimeMillis()
            val unreadItems = repository.getParentExpectationsForStudentList(studentId, activeSchool)
                .filter { !it.isReadByWali }
            if (unreadItems.isEmpty()) return@launch
            repository.markParentExpectationsReadByWali(studentId, activeSchool, now)
            if (!isUnitTestEnvironment()) {
                unreadItems.forEach { item ->
                    PocketBaseSyncManager.uploadSingleParentExpectation(
                        getApplication(),
                        item.copy(isReadByWali = true, updatedAt = now)
                    )
                }
            }
        }
    }

    fun saveWaliExpectationFollowUp(
        expectation: ParentExpectation,
        followUpNote: String,
        onComplete: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        val cleanNote = followUpNote.trim()
        if (cleanNote.isBlank()) {
            onComplete(
                false,
                if (isEn) "Please enter a brief advice/mentoring note first." else "Mohon isi catatan nasehat / ikhtiar terlebih dahulu."
            )
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val updated = expectation.copy(
                isReadByWali = true,
                waliFollowUpNote = cleanNote,
                waliRespondedAt = now,
                waliUsername = expectation.waliUsername.ifBlank { _currentUsername.value.orEmpty() },
                waliName = expectation.waliName.ifBlank { _waliName.value.trim() },
                updatedAt = now
            )
            repository.insertParentExpectation(updated)
            onComplete(
                true,
                if (isEn) {
                    "Caregiver mentoring note saved & shared with parent."
                } else {
                    "Catatan nasehat Wali Asuh tersimpan & dapat dilihat orang tua."
                }
            )
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleParentExpectation(getApplication(), updated)
            }
        }
    }

    private fun canManageVisitSessions(): Boolean {
        val role = _currentUserRole.value
        return role == UserRole.ADMIN || role == UserRole.SUPERADMIN || isAnakAdminSekolah.value
    }

    private fun resolveVisitSessionCreatorName(): String {
        return if (_currentUserRole.value == UserRole.ADMIN || _currentUserRole.value == UserRole.SUPERADMIN) {
            _schoolProfile.value.adminName.ifBlank { _waliName.value.ifBlank { "Admin Sekolah" } }
        } else {
            _waliName.value.ifBlank { _schoolProfile.value.adminName.ifBlank { "Anak Admin Utama" } }
        }
    }

    fun createVisitSession(
        title: String,
        monthYear: String,
        visitDates: List<Long>,
        selectedDistricts: List<String>,
        description: String = "",
        visitTimeRange: String = VisitHelper.DEFAULT_VISIT_TIME_RANGE,
        onComplete: (VisitSession?) -> Unit = {}
    ) {
        if (!canManageVisitSessions()) {
            onComplete(null)
            return
        }
        viewModelScope.launch {
            val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val now = System.currentTimeMillis()
            val creator = resolveVisitSessionCreatorName()
            val newSession = VisitSession(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                title = title.trim(),
                monthYear = monthYear.trim().ifBlank { VisitHelper.buildDefaultMonthYear(now) },
                sessionDatesCsv = VisitHelper.formatDatesCsv(visitDates),
                selectedDistrictsCsv = VisitHelper.formatDistrictsCsv(selectedDistricts),
                description = description.trim(),
                visitTimeRange = VisitHelper.normalizeTimeRange(visitTimeRange),
                isActive = true,
                publishedToWali = false,
                publishedToParent = false,
                waliLaunchedAt = 0L,
                parentLaunchedAt = 0L,
                updatedNoticeAfterParentLaunch = false,
                createdBy = creator,
                schoolId = activeSchool,
                createdAt = now,
                updatedAt = now
            )
            repository.insertVisitSession(newSession)
            onComplete(newSession)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleVisitSession(getApplication(), newSession)
            }
        }
    }

    fun createVisitSessionsBatch(
        drafts: List<VisitSessionDraft>,
        onComplete: (created: List<VisitSession>, message: String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!canManageVisitSessions()) {
            onComplete(
                emptyList(),
                if (isEn) "Only School Admin or Main Sub-Admin can create visit sessions." else "Hanya Admin Sekolah atau Anak Admin Utama yang dapat membuat sesi kunjungan."
            )
            return
        }
        val limitedDrafts = drafts.take(4)
        if (limitedDrafts.isEmpty()) {
            onComplete(
                emptyList(),
                if (isEn) "At least 1 visit session is required." else "Minimal harus ada 1 sesi kunjungan."
            )
            return
        }
        val normalizedDates = limitedDrafts.map { VisitHelper.normalizeDayStart(it.visitDateMillis) }
        if (normalizedDates.any { it <= 0L } || normalizedDates.distinct().size != normalizedDates.size) {
            onComplete(
                emptyList(),
                if (isEn) {
                    "Each session must have a distinct visit date."
                } else {
                    "Setiap sesi wajib memiliki tanggal kunjungan yang berbeda."
                }
            )
            return
        }
        // Enforce strict disjointness of districts across batch drafts
        val seenDistrictsLower = mutableSetOf<String>()
        limitedDrafts.forEach { d ->
            d.selectedDistricts.forEach { rawDist ->
                val lower = rawDist.trim().lowercase(java.util.Locale.US)
                if (lower.isNotBlank() && !seenDistrictsLower.add(lower)) {
                    onComplete(
                        emptyList(),
                        if (isEn) {
                            "A district (${VisitHelper.displayDistrict(rawDist, true)}) cannot appear in more than one session."
                        } else {
                            "Kecamatan ${VisitHelper.displayDistrict(rawDist, false)} tidak dapat dipilih di lebih dari satu sesi."
                        }
                    )
                    return
                }
            }
        }

        viewModelScope.launch {
            val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val creator = resolveVisitSessionCreatorName()
            val createdList = mutableListOf<VisitSession>()
            limitedDrafts.forEachIndexed { idx, draft ->
                val now = System.currentTimeMillis() + idx
                val dayStart = VisitHelper.normalizeDayStart(draft.visitDateMillis)
                val resolvedMonthYear = draft.monthYear.trim().ifBlank {
                    VisitHelper.buildDefaultMonthYear(dayStart)
                }
                val newSession = VisitSession(
                    id = PocketBaseSyncManager.generateCloudSafeId() + idx,
                    title = draft.title.trim().ifBlank {
                        VisitHelper.defaultSessionTitleForMonthYear(
                            resolvedMonthYear,
                            AppLanguageManager.getLanguage(getApplication()).locale,
                            isEn
                        ) + " - Sesi ${idx + 1}"
                    },
                    monthYear = resolvedMonthYear,
                    sessionDatesCsv = VisitHelper.formatDatesCsv(listOf(dayStart)),
                    selectedDistrictsCsv = VisitHelper.formatDistrictsCsv(draft.selectedDistricts),
                    description = draft.description.trim(),
                    visitTimeRange = VisitHelper.normalizeTimeRange(draft.visitTimeRange),
                    isActive = true,
                    publishedToWali = false,
                    publishedToParent = false,
                    waliLaunchedAt = 0L,
                    parentLaunchedAt = 0L,
                    updatedNoticeAfterParentLaunch = false,
                    createdBy = creator,
                    schoolId = activeSchool,
                    createdAt = now,
                    updatedAt = now
                )
                repository.insertVisitSession(newSession)
                createdList.add(newSession)
            }
            val msg = if (isEn) {
                "${createdList.size} visit session(s) saved as draft! Launch to Wali Asuh or Parents when ready."
            } else {
                "${createdList.size} sesi kunjungan tersimpan sebagai Draf! Silakan luncurkan saat jadwal sudah pasti."
            }
            onComplete(createdList, msg)
            if (!isUnitTestEnvironment()) {
                createdList.forEach { sess ->
                    PocketBaseSyncManager.uploadSingleVisitSession(getApplication(), sess)
                }
            }
        }
    }

    fun updateVisitSession(
        session: VisitSession,
        title: String,
        monthYear: String,
        visitDates: List<Long>,
        selectedDistricts: List<String>,
        description: String = "",
        visitTimeRange: String = session.displayTimeRange(),
        onComplete: (VisitSession?) -> Unit = {}
    ) {
        if (!canManageVisitSessions()) {
            onComplete(null)
            return
        }
        viewModelScope.launch {
            val resolvedTitle = title.trim()
            val resolvedMonth = monthYear.trim().ifBlank { session.monthYear }
            val resolvedDatesCsv = VisitHelper.formatDatesCsv(visitDates)
            val resolvedDistrictsCsv = VisitHelper.formatDistrictsCsv(selectedDistricts)
            val resolvedTimeRange = VisitHelper.normalizeTimeRange(visitTimeRange)
            val scheduleChanged = resolvedTitle != session.title ||
                resolvedMonth != session.monthYear ||
                resolvedDatesCsv != session.sessionDatesCsv ||
                resolvedDistrictsCsv != session.selectedDistrictsCsv ||
                resolvedTimeRange != session.displayTimeRange()
            val updated = session.copy(
                title = resolvedTitle,
                monthYear = resolvedMonth,
                sessionDatesCsv = resolvedDatesCsv,
                selectedDistrictsCsv = resolvedDistrictsCsv,
                description = description.trim(),
                visitTimeRange = resolvedTimeRange,
                updatedNoticeAfterParentLaunch = session.updatedNoticeAfterParentLaunch ||
                    (session.publishedToParent && scheduleChanged),
                updatedAt = System.currentTimeMillis()
            )
            repository.updateVisitSession(updated)
            onComplete(updated)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleVisitSession(getApplication(), updated)
            }
        }
    }

    fun setVisitSessionWaliLaunch(
        session: VisitSession,
        launched: Boolean,
        onComplete: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!canManageVisitSessions()) {
            onComplete(false, if (isEn) "Admin access required." else "Hanya Admin Sekolah atau Anak Admin Utama yang dapat mengatur peluncuran.")
            return
        }
        if (!launched && session.publishedToParent) {
            onComplete(
                false,
                if (isEn) {
                    "Pull schedule from Parents first before pulling from Wali Asuh."
                } else {
                    "Tarik jadwal dari Wali Siswa/Orang Tua dahulu sebelum menarik dari Wali Asuh."
                }
            )
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val updated = session.copy(
                publishedToWali = launched,
                waliLaunchedAt = if (launched) (if (session.waliLaunchedAt > 0L) session.waliLaunchedAt else now) else 0L,
                updatedAt = now
            )
            repository.updateVisitSession(updated)
            val msg = if (launched) {
                if (isEn) "\"${session.title}\" launched to Wali Asuh (Preview)." else "\"${session.title}\" diluncurkan ke Wali Asuh."
            } else {
                if (isEn) "\"${session.title}\" pulled back to Draft." else "\"${session.title}\" ditarik kembali menjadi Draf."
            }
            onComplete(true, msg)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleVisitSession(getApplication(), updated)
            }
        }
    }

    fun setVisitSessionParentLaunch(
        session: VisitSession,
        launched: Boolean,
        onComplete: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!canManageVisitSessions()) {
            onComplete(false, if (isEn) "Admin access required." else "Hanya Admin Sekolah atau Anak Admin Utama yang dapat meluncurkan ke Wali Siswa.")
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val updated = session.copy(
                publishedToParent = launched,
                publishedToWali = if (launched) true else session.publishedToWali,
                waliLaunchedAt = if (launched && session.waliLaunchedAt <= 0L) now else session.waliLaunchedAt,
                parentLaunchedAt = if (launched) now else 0L,
                updatedNoticeAfterParentLaunch = false,
                updatedAt = now
            )
            repository.updateVisitSession(updated)
            val msg = if (launched) {
                if (isEn) "\"${session.title}\" is now LIVE to Parents!" else "\"${session.title}\" resmi DILUNCURKAN ke Wali Siswa / Orang Tua!"
            } else {
                if (isEn) "\"${session.title}\" pulled from Parent Portal." else "\"${session.title}\" ditarik dari Portal Wali Siswa / Orang Tua."
            }
            onComplete(true, msg)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleVisitSession(getApplication(), updated)
            }
        }
    }

    fun bulkLaunchMonthVisitSessions(
        monthYear: String,
        target: String, // "WALI" or "PARENT"
        onComplete: (Int, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!canManageVisitSessions()) {
            onComplete(0, if (isEn) "Admin access required." else "Hanya Admin Sekolah atau Anak Admin Utama yang dapat meluncurkan jadwal.")
            return
        }
        viewModelScope.launch {
            val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val cleanMonth = monthYear.trim()
            val candidates = repository.getVisitSessionsBySchoolList(activeSchool).filter { sess ->
                sess.isActive &&
                    (cleanMonth.isBlank() || cleanMonth == "ALL" || sess.monthYear.equals(cleanMonth, ignoreCase = true)) &&
                    if (target == "WALI") !sess.publishedToWali else !sess.publishedToParent
            }
            if (candidates.isEmpty()) {
                onComplete(
                    0,
                    if (isEn) "No draft/pending sessions found for this action." else "Semua sesi aktif pada pilihan ini sudah diluncurkan."
                )
                return@launch
            }
            val now = System.currentTimeMillis()
            val updatedList = candidates.mapIndexed { idx, sess ->
                val ts = now + idx
                if (target == "WALI") {
                    sess.copy(
                        publishedToWali = true,
                        waliLaunchedAt = if (sess.waliLaunchedAt > 0L) sess.waliLaunchedAt else ts,
                        updatedAt = ts
                    )
                } else {
                    sess.copy(
                        publishedToWali = true,
                        publishedToParent = true,
                        waliLaunchedAt = if (sess.waliLaunchedAt > 0L) sess.waliLaunchedAt else ts,
                        parentLaunchedAt = ts,
                        updatedNoticeAfterParentLaunch = false,
                        updatedAt = ts
                    )
                }
            }
            updatedList.forEach { repository.updateVisitSession(it) }
            val msg = if (target == "WALI") {
                if (isEn) "${updatedList.size} visit session(s) launched to Wali Asuh." else "${updatedList.size} sesi kunjungan diluncurkan ke Wali Asuh!"
            } else {
                if (isEn) "${updatedList.size} visit session(s) launched live to Parents!" else "${updatedList.size} sesi kunjungan resmi live ke Wali Siswa / Orang Tua!"
            }
            onComplete(updatedList.size, msg)
            if (!isUnitTestEnvironment()) {
                updatedList.forEach { sess ->
                    PocketBaseSyncManager.uploadSingleVisitSession(getApplication(), sess)
                }
            }
        }
    }

    fun toggleVisitSessionActive(session: VisitSession, onComplete: () -> Unit = {}) {
        if (!canManageVisitSessions()) {
            onComplete()
            return
        }
        viewModelScope.launch {
            val updated = session.copy(
                isActive = !session.isActive,
                updatedAt = System.currentTimeMillis()
            )
            repository.updateVisitSession(updated)
            onComplete()
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleVisitSession(getApplication(), updated)
            }
        }
    }

    fun deleteVisitSession(session: VisitSession, onComplete: () -> Unit = {}) {
        if (!canManageVisitSessions()) {
            return
        }
        viewModelScope.launch {
            val activeSchool = session.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val deletionLog = DeletionLog(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                category = DeletionLog.CATEGORY_VISIT_SESSION,
                studentId = 0L,
                studentName = session.title.ifBlank { "Sesi Kunjungan" },
                studentClass = "",
                recordId = session.id,
                deletedSummary = session.monthYear,
                deletedBy = resolveVisitSessionCreatorName(),
                deletedByUsername = _currentUsername.value.orEmpty(),
                schoolId = activeSchool,
                createdAt = System.currentTimeMillis()
            )
            repository.insertDeletionLog(deletionLog)
            repository.deleteVisitSession(session)
            onComplete()
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleDeletionLog(getApplication(), deletionLog)
                PocketBaseSyncManager.deleteRemoteVisitSession(getApplication(), session.id)
            }
        }
    }

    fun recordStudentVisitCheckIn(
        session: VisitSession,
        student: ChildStudent,
        visitDate: Long = System.currentTimeMillis(),
        visitorRelation: String = "Orang Tua / Wali",
        visitorName: String = "",
        checkInMethod: String = VisitRecord.METHOD_BARCODE,
        notes: String = "",
        onResult: (added: Boolean, message: String, record: VisitRecord?) -> Unit = { _, _, _ -> }
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            val normalizedDay = VisitHelper.normalizeDayStart(visitDate)
            val existingInSession = repository.getVisitRecordsBySessionList(session.id)
            val duplicate = VisitHelper.findVisitForStudent(
                sessionRecords = existingInSession,
                student = student,
                targetDayStart = normalizedDay
            )
            if (duplicate != null) {
                val dateFmt = java.text.SimpleDateFormat("d MMM yyyy", java.util.Locale.getDefault())
                val msg = if (isEn) {
                    "${student.name} already checked in on ${dateFmt.format(java.util.Date(normalizedDay))} (${session.title})."
                } else {
                    "${student.name} sudah tercatat hadir kunjungan pada ${dateFmt.format(java.util.Date(normalizedDay))} (${session.title})."
                }
                onResult(false, msg, duplicate)
                return@launch
            }

            val now = System.currentTimeMillis()
            val activeSchool = session.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val studentCleanNik = com.example.util.StudentCsvParser.cleanDigitsOnly(student.nik)
            val cleanDistrict = VisitHelper.normalizeDistrict(student.district)
            val currentSwaps = visitSessionSwaps.value
            val allSess = visitSessions.value
            val isAllowed = VisitHelper.isStudentAllowedInSession(session, student, currentSwaps, allSess)
            if (!isAllowed) {
                val activePool = allSess.filter { it.isActive }.ifEmpty { allSess }
                val actualSessions = VisitHelper.findStudentScheduledSessions(student, activePool, currentSwaps)
                val distLabel = VisitHelper.displayDistrict(VisitHelper.resolveStudentDistrictKey(student), isEn)
                val hint = if (actualSessions.isNotEmpty()) {
                    val titles = actualSessions.joinToString(", ") { it.title }
                    if (isEn) "Registered in: $titles." else "Terdaftar di: $titles."
                } else {
                    if (isEn) "District $distLabel is not scheduled in ${session.title}." else "Kec. $distLabel tidak termasuk cakupan ${session.title}."
                }
                val rejectMsg = if (isEn) {
                    "Child named ${student.name} is not registered in this session (${session.title}). $hint"
                } else {
                    "Anak atas nama ${student.name} tidak terdaftar pada sesi ini (${session.title}). $hint"
                }
                onResult(false, rejectMsg, null)
                return@launch
            }

            val record = VisitRecord(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                sessionId = session.id,
                sessionTitle = session.title,
                visitDate = normalizedDay,
                checkedInAt = now,
                studentId = student.id,
                studentName = student.name,
                studentNik = studentCleanNik,
                studentNis = student.nis,
                studentClass = student.classGrade,
                studentDorm = student.dormitory,
                studentDistrict = cleanDistrict,
                visitorName = visitorName.trim(),
                visitorRelation = visitorRelation.trim().ifBlank { "Orang Tua / Wali" },
                checkInMethod = checkInMethod,
                isOutOfScheduleDistrict = false,
                waliName = _waliName.value.ifBlank { "Wali Asuh" },
                notes = notes.trim(),
                schoolId = activeSchool,
                createdAt = now,
                updatedAt = now
            )
            repository.insertVisitRecord(record)
            val successMsg = if (isEn) {
                "Visit check-in recorded for ${student.name}."
            } else {
                "Kehadiran kunjungan ${student.name} berhasil dicatat."
            }
            onResult(true, successMsg, record)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleVisitRecord(getApplication(), record)
            }
        }
    }

    fun deleteVisitRecord(record: VisitRecord, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteVisitRecord(record)
            onComplete()
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.deleteRemoteVisitRecord(getApplication(), record.id)
            }
        }
    }

    fun saveVisitConfirmation(
        session: VisitSession,
        student: ChildStudent,
        visitDate: Long = session.getVisitDatesList().firstOrNull() ?: System.currentTimeMillis(),
        visitorName: String = "",
        visitorRelation: String = "Orang Tua / Wali",
        attendanceStatus: String = VisitConfirmation.STATUS_HADIR,
        estimatedArrivalTime: String = "",
        notes: String = "",
        parentUsername: String = _currentUsername.value.orEmpty(),
        onResult: (VisitConfirmation?, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            val now = System.currentTimeMillis()
            val normalizedDate = VisitHelper.normalizeDayStart(visitDate)
            val existing = repository.getVisitConfirmationBySessionAndStudent(session.id, student.id)
            val activeSchool = session.schoolId.ifBlank {
                student.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            }
            val resolvedToken = existing?.barcodeToken?.takeIf { it.isNotBlank() }
                ?: VisitHelper.buildBarcodeToken(session.id, student.id)
            val cleanNik = com.example.util.StudentCsvParser.cleanDigitsOnly(student.nik)
            val cleanDistrict = VisitHelper.normalizeDistrict(student.district)
            val confirmation = VisitConfirmation(
                id = existing?.id?.takeIf { it > 0L } ?: PocketBaseSyncManager.generateCloudSafeId(),
                sessionId = session.id,
                sessionTitle = session.title,
                visitDate = normalizedDate,
                studentId = student.id,
                studentName = student.name,
                studentNik = cleanNik,
                studentNis = student.nis,
                studentClass = student.classGrade,
                studentDorm = student.dormitory,
                studentDistrict = cleanDistrict,
                parentUsername = parentUsername.trim().ifBlank { existing?.parentUsername.orEmpty() },
                visitorName = visitorName.trim(),
                visitorRelation = visitorRelation.trim().ifBlank { "Orang Tua / Wali" },
                attendanceStatus = if (attendanceStatus.equals(VisitConfirmation.STATUS_BERHALANGAN, ignoreCase = true)) {
                    VisitConfirmation.STATUS_BERHALANGAN
                } else {
                    VisitConfirmation.STATUS_HADIR
                },
                estimatedArrivalTime = estimatedArrivalTime.trim(),
                notes = notes.trim(),
                barcodeToken = resolvedToken,
                schoolId = activeSchool,
                confirmedAt = existing?.confirmedAt?.takeIf { it > 0L } ?: now,
                updatedAt = now
            )
            repository.insertVisitConfirmation(confirmation)
            val msg = if (confirmation.isHadir) {
                if (isEn) {
                    "Visit attendance confirmed! Barcode pass is ready."
                } else {
                    "Konfirmasi hadir tersimpan! Barcode kunjungan siap digunakan."
                }
            } else {
                if (isEn) {
                    "Absence notice recorded."
                } else {
                    "Pemberitahuan berhalangan hadir tersimpan."
                }
            }
            onResult(confirmation, msg)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleVisitConfirmation(getApplication(), confirmation)
            }
        }
    }

    fun deleteVisitConfirmation(confirmation: VisitConfirmation, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteVisitConfirmation(confirmation)
            onComplete()
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.deleteRemoteVisitConfirmation(getApplication(), confirmation.id)
            }
        }
    }

    fun swapStudentVisitSession(
        student: ChildStudent,
        fromSession: VisitSession,
        targetSession: VisitSession,
        reason: String = "",
        clearPriorCheckIn: Boolean = true,
        onComplete: (success: Boolean, message: String, swap: VisitSessionSwap?) -> Unit = { _, _, _ -> }
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            if (fromSession.id == targetSession.id) {
                val msg = if (isEn) "Select a different target session." else "Pilih sesi tujuan yang berbeda dari sesi asal."
                onComplete(false, msg, null)
                return@launch
            }
            val role = _currentUserRole.value
            val isAdminRole = role == UserRole.ADMIN || role == UserRole.SUPERADMIN
            val actorUsername = _currentUsername.value.orEmpty().trim()
            val actorName = _waliName.value.ifBlank { if (isAdminRole) "Admin Sekolah" else "Wali Asuh" }
            if (!VisitHelper.canWaliSwapStudent(
                    student = student,
                    isAdmin = isAdminRole,
                    currentUsername = actorUsername,
                    currentWaliName = actorName,
                    isAnakSuperAdmin = isAnakSuperAdmin.value,
                    isAnakAdminSekolah = isAnakAdminSekolah.value
                )
            ) {
                val msg = if (isEn) {
                    "Only this child's assigned Wali Asuh (or Tandem Wali) is authorized to swap visit sessions."
                } else {
                    "Hanya Wali Asuh anak binaan ini (atau Wali Tandemnya) yang berwenang menukar sesi kunjungannya."
                }
                onComplete(false, msg, null)
                return@launch
            }

            val now = System.currentTimeMillis()
            val activeSchool = targetSession.schoolId.ifBlank {
                fromSession.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            }

            // Tetap izinkan pindah walaupun orang tua sudah terlanjur check-in di sesi asal (antisipasi kelalaian orang tua)
            val fromRecords = repository.getVisitRecordsBySessionList(fromSession.id)
                .filter { VisitHelper.matchesRecordToStudent(it, student) }
            val latestPriorRecord = fromRecords.maxByOrNull { it.checkedInAt }
            if (clearPriorCheckIn && fromRecords.isNotEmpty()) {
                fromRecords.forEach { rec ->
                    repository.deleteVisitRecord(rec)
                    if (!isUnitTestEnvironment()) {
                        PocketBaseSyncManager.deleteRemoteVisitRecord(getApplication(), rec.id)
                    }
                }
            }

            val schoolSwaps = repository.getVisitSessionSwapsBySchoolList(activeSchool)
            val incomingToFrom = VisitHelper.findIncomingSwapToSession(fromSession.id, student, schoolSwaps)
            val existingOutgoing = VisitHelper.findOutgoingSwapFromSession(fromSession.id, student, schoolSwaps)

            // Sinkronkan konfirmasi / QR orang tua agar langsung berubah ke sesi tujuan (mempertahankan ID agar sync multi-device aman)
            val candidateSessionIds = listOfNotNull(
                fromSession.id,
                incomingToFrom?.fromSessionId?.takeIf { it != fromSession.id && it != targetSession.id }
            ).distinct()
            val fromConfirmations = candidateSessionIds
                .flatMap { sid -> repository.getVisitConfirmationsBySessionList(sid) }
                .filter { VisitHelper.matchesConfirmationToStudent(it, student) }
                .distinctBy { it.id }
                .sortedByDescending { it.updatedAt }
            val existingTargetConfirmation = repository.getVisitConfirmationBySessionAndStudent(targetSession.id, student.id)
            val targetDefaultDate = targetSession.getVisitDatesList().firstOrNull() ?: targetSession.createdAt
            var migratedConfirmation: VisitConfirmation? = null

            fromConfirmations.forEach { oldConf ->
                if (oldConf.isHadir && existingTargetConfirmation == null && migratedConfirmation == null) {
                    migratedConfirmation = oldConf.copy(
                        sessionId = targetSession.id,
                        sessionTitle = targetSession.title,
                        visitDate = VisitHelper.normalizeDayStart(targetDefaultDate),
                        studentId = student.id,
                        studentName = student.name,
                        studentNik = com.example.util.StudentCsvParser.cleanDigitsOnly(student.nik),
                        studentNis = student.nis,
                        studentClass = student.classGrade,
                        studentDorm = student.dormitory,
                        studentDistrict = VisitHelper.normalizeDistrict(student.district),
                        barcodeToken = VisitHelper.buildBarcodeToken(targetSession.id, student.id),
                        schoolId = activeSchool,
                        updatedAt = now
                    )
                } else {
                    repository.deleteVisitConfirmation(oldConf)
                    if (!isUnitTestEnvironment()) {
                        PocketBaseSyncManager.deleteRemoteVisitConfirmation(getApplication(), oldConf.id)
                    }
                }
            }
            if (migratedConfirmation == null && existingTargetConfirmation != null) {
                val normalizedExisting = VisitHelper.normalizeConfirmationForSession(existingTargetConfirmation, targetSession, student)
                if (normalizedExisting != existingTargetConfirmation) {
                    migratedConfirmation = normalizedExisting.copy(updatedAt = now)
                }
            }
            migratedConfirmation?.let { conf ->
                repository.insertVisitConfirmation(conf)
                if (!isUnitTestEnvironment()) {
                    PocketBaseSyncManager.uploadSingleVisitConfirmation(getApplication(), conf)
                }
            }

            if (incomingToFrom != null && targetSession.id == incomingToFrom.fromSessionId) {
                // Dikembalikan ke sesi asal semula -> hapus record swap
                repository.deleteVisitSessionSwap(incomingToFrom)
                val restoredMsg = if (isEn) {
                    "${student.name}'s schedule restored to ${targetSession.title}."
                } else {
                    "Jadwal kunjungan ${student.name} dikembalikan ke ${targetSession.title}."
                }
                onComplete(true, restoredMsg, null)
                if (!isUnitTestEnvironment()) {
                    PocketBaseSyncManager.deleteRemoteVisitSessionSwap(getApplication(), incomingToFrom.id)
                }
                return@launch
            }

            val originalFromSessionId = incomingToFrom?.fromSessionId ?: fromSession.id
            val originalFromSessionTitle = incomingToFrom?.fromSessionTitle?.takeIf { it.isNotBlank() } ?: fromSession.title
            val swapId = incomingToFrom?.id ?: existingOutgoing?.id ?: PocketBaseSyncManager.generateCloudSafeId()
            val prevHadCheckIn = incomingToFrom?.hadPriorCheckIn ?: existingOutgoing?.hadPriorCheckIn ?: false
            val prevCheckInAt = incomingToFrom?.priorCheckInAt ?: existingOutgoing?.priorCheckInAt ?: 0L

            val cleanNik = com.example.util.StudentCsvParser.cleanDigitsOnly(student.nik)
            val cleanDistrict = VisitHelper.normalizeDistrict(student.district)
            val swap = VisitSessionSwap(
                id = swapId,
                schoolId = activeSchool,
                monthYear = targetSession.monthYear.ifBlank { fromSession.monthYear },
                fromSessionId = originalFromSessionId,
                fromSessionTitle = originalFromSessionTitle,
                toSessionId = targetSession.id,
                toSessionTitle = targetSession.title,
                studentId = student.id,
                studentName = student.name,
                studentNik = cleanNik,
                studentNis = student.nis,
                studentClass = student.classGrade,
                studentDorm = student.dormitory,
                studentDistrict = cleanDistrict,
                reason = reason.trim(),
                hadPriorCheckIn = prevHadCheckIn || (latestPriorRecord != null),
                priorCheckInAt = latestPriorRecord?.checkedInAt ?: prevCheckInAt,
                swappedByUsername = actorUsername,
                swappedByName = actorName,
                createdAt = incomingToFrom?.createdAt ?: existingOutgoing?.createdAt ?: now,
                updatedAt = now
            )
            repository.insertVisitSessionSwap(swap)
            val msg = if (isEn) {
                val clearedHint = if (latestPriorRecord != null && clearPriorCheckIn) " (prior check-in cleared)" else ""
                "${student.name} moved to ${targetSession.title}$clearedHint."
            } else {
                val clearedHint = if (latestPriorRecord != null && clearPriorCheckIn) " (check-in lama di sesi asal dibersihkan)" else ""
                "Jadwal ${student.name} berhasil dipindah ke ${targetSession.title}$clearedHint."
            }
            onComplete(true, msg, swap)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleVisitSessionSwap(getApplication(), swap)
            }
        }
    }

    fun revertVisitSessionSwap(
        swap: VisitSessionSwap,
        onComplete: (success: Boolean, message: String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            val matchedStudent = students.value.firstOrNull { VisitHelper.matchesSwapToStudent(swap, it) }
            val role = _currentUserRole.value
            val isAdminRole = role == UserRole.ADMIN || role == UserRole.SUPERADMIN
            if (matchedStudent != null && !VisitHelper.canWaliSwapStudent(
                    student = matchedStudent,
                    isAdmin = isAdminRole,
                    currentUsername = _currentUsername.value.orEmpty().trim(),
                    currentWaliName = _waliName.value,
                    isAnakSuperAdmin = isAnakSuperAdmin.value,
                    isAnakAdminSekolah = isAnakAdminSekolah.value
                )
            ) {
                val msg = if (isEn) {
                    "Only this child's assigned Wali Asuh (or Tandem Wali) is authorized to restore this visit schedule."
                } else {
                    "Hanya Wali Asuh anak binaan ini (atau Wali Tandemnya) yang berwenang mengembalikan jadwal."
                }
                onComplete(false, msg)
                return@launch
            }

            // Bersihkan check-in atau konfirmasi di sesi tujuan (toSessionId) agar kembali rapi ke sesi asal
            if (matchedStudent != null) {
                val toRecords = repository.getVisitRecordsBySessionList(swap.toSessionId)
                    .filter { VisitHelper.matchesRecordToStudent(it, matchedStudent) }
                toRecords.forEach { rec ->
                    repository.deleteVisitRecord(rec)
                    if (!isUnitTestEnvironment()) {
                        PocketBaseSyncManager.deleteRemoteVisitRecord(getApplication(), rec.id)
                    }
                }
                val toConfs = repository.getVisitConfirmationsBySessionList(swap.toSessionId)
                    .filter { VisitHelper.matchesConfirmationToStudent(it, matchedStudent) }
                    .sortedByDescending { it.updatedAt }
                val originSession = visitSessions.value.firstOrNull { it.id == swap.fromSessionId }
                val existingOriginConf = repository.getVisitConfirmationBySessionAndStudent(swap.fromSessionId, matchedStudent.id)
                var restoredConf: VisitConfirmation? = null
                val revertNow = System.currentTimeMillis()
                toConfs.forEach { oldConf ->
                    if (oldConf.isHadir && originSession != null && existingOriginConf == null && restoredConf == null) {
                        val originDate = originSession.getVisitDatesList().firstOrNull() ?: originSession.createdAt
                        restoredConf = oldConf.copy(
                            sessionId = originSession.id,
                            sessionTitle = originSession.title,
                            visitDate = VisitHelper.normalizeDayStart(originDate),
                            studentId = matchedStudent.id,
                            studentName = matchedStudent.name,
                            studentNik = com.example.util.StudentCsvParser.cleanDigitsOnly(matchedStudent.nik),
                            studentNis = matchedStudent.nis,
                            studentClass = matchedStudent.classGrade,
                            studentDorm = matchedStudent.dormitory,
                            studentDistrict = VisitHelper.normalizeDistrict(matchedStudent.district),
                            barcodeToken = VisitHelper.buildBarcodeToken(originSession.id, matchedStudent.id),
                            schoolId = swap.schoolId,
                            updatedAt = revertNow
                        )
                    } else {
                        repository.deleteVisitConfirmation(oldConf)
                        if (!isUnitTestEnvironment()) {
                            PocketBaseSyncManager.deleteRemoteVisitConfirmation(getApplication(), oldConf.id)
                        }
                    }
                }
                if (restoredConf == null && existingOriginConf != null && originSession != null) {
                    val normalizedOrigin = VisitHelper.normalizeConfirmationForSession(existingOriginConf, originSession, matchedStudent)
                    if (normalizedOrigin != existingOriginConf) {
                        restoredConf = normalizedOrigin.copy(updatedAt = revertNow)
                    }
                }
                restoredConf?.let { conf ->
                    repository.insertVisitConfirmation(conf)
                    if (!isUnitTestEnvironment()) {
                        PocketBaseSyncManager.uploadSingleVisitConfirmation(getApplication(), conf)
                    }
                }
            }

            repository.deleteVisitSessionSwap(swap)
            val msg = if (isEn) {
                "${swap.studentName} restored to ${swap.fromSessionTitle.ifBlank { "original session" }}."
            } else {
                "Jadwal ${swap.studentName} dikembalikan ke ${swap.fromSessionTitle.ifBlank { "sesi asal" }}."
            }
            onComplete(true, msg)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.deleteRemoteVisitSessionSwap(getApplication(), swap.id)
            }
        }
    }

    fun syncVisitsOnlineQuietly() {
        if (isUnitTestEnvironment()) return
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            PocketBaseSyncManager.syncVisitsOnlineQuietly(getApplication(), activeSchool, repository)
        }
    }

    fun deleteHaidRecordById(id: Long, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteHaidRecordById(id)
            onComplete()
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.deleteRemoteHaidRecord(getApplication(), id)
            }
        }
    }

    fun findStudentByCode(code: String): ChildStudent? {
        val q = code.trim()
        if (q.isEmpty()) return null
        val qDigits = com.example.util.StudentCsvParser.cleanDigitsOnly(q)
        return students.value.firstOrNull { student ->
            val cleanNik = com.example.util.StudentCsvParser.cleanDigitsOnly(student.nik)
            (cleanNik.isNotBlank() && (cleanNik.equals(q, ignoreCase = true) || (qDigits.length >= 6 && cleanNik == qDigits))) ||
                (student.nis.isNotBlank() && student.nis.trim().equals(q, ignoreCase = true)) ||
                student.id.toString() == q
        }
    }

    fun cleanAllStudentsAndWaliData(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            val activeCode = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            repository.deleteAllStudents()
            repository.deleteAllWaliAccounts()
            repository.deleteAllRecords()
            repository.deleteShiftMessagesBySchool(activeCode)
            onComplete()
        }
    }

    fun clearSchoolData(schoolId: String, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            val targetId = schoolId.trim().ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            repository.deleteStudentsBySchool(targetId)
            repository.deleteWaliAccountsBySchool(targetId)
            repository.deleteShiftMessagesBySchool(targetId)
            repository.deleteHaidRecordsBySchool(targetId)
            repository.deleteVisitSessionSwapsBySchool(targetId)
            repository.deleteVisitConfirmationsBySchool(targetId)
            repository.deleteVisitRecordsBySchool(targetId)
            repository.deleteVisitSessionsBySchool(targetId)
            onComplete()
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.deleteStudentsBySchool(getApplication(), targetId)
                PocketBaseSyncManager.deleteWaliAccountsBySchool(getApplication(), targetId)
                PocketBaseSyncManager.deleteShiftMessagesBySchool(getApplication(), targetId)
            }
        }
    }

    fun saveImportedStudents(
        studentList: List<ChildStudent>,
        replace: Boolean,
        schoolId: String? = null,
        onComplete: (Int) -> Unit
    ) {
        viewModelScope.launch {
            val targetSchoolId = schoolId?.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
                ?: _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val existingList = if (replace) {
                repository.deleteStudentsBySchool(targetSchoolId)
                emptyList()
            } else {
                repository.getStudentsBySchoolList(targetSchoolId)
            }

            val existingByNik = existingList
                .mapNotNull { st ->
                    com.example.util.StudentCsvParser.cleanDigitsOnly(st.nik)
                        .takeIf { it.isNotBlank() }
                        ?.let { it to st }
                }
                .toMap()
            val existingByNis = existingList.filter { it.nis.isNotBlank() }.associateBy { it.nis.trim() }
            val existingByName = existingList.groupBy { it.name.trim().lowercase() }

            val stampedStudents = studentList.map { rawImported ->
                val imported = rawImported.copy(
                    nik = com.example.util.StudentCsvParser.cleanDigitsOnly(rawImported.nik),
                    noKk = com.example.util.StudentCsvParser.cleanDigitsOnly(rawImported.noKk)
                )
                val matchedExisting = if (!replace) {
                    (imported.nik.takeIf { it.isNotBlank() }?.let { existingByNik[it] })
                        ?: (imported.nis.takeIf { it.isNotBlank() }?.let { existingByNis[it.trim()] })
                        ?: existingByName[imported.name.trim().lowercase()]?.firstOrNull()
                } else null

                if (matchedExisting != null) {
                    val isImportedGenericDorm = imported.dormitory == "Asrama Putra" || imported.dormitory == "Asrama Putri"
                    val existingHasCustomDorm = matchedExisting.dormitory.isNotBlank() &&
                        matchedExisting.dormitory != "Asrama Putra" &&
                        matchedExisting.dormitory != "Asrama Putri"
                    val sameGenderGroup = com.example.util.StudentClassifier.isFemaleStudent(matchedExisting) ==
                        (imported.gender == "P")
                    val resolvedDormitory = if (isImportedGenericDorm && existingHasCustomDorm && sameGenderGroup) {
                        matchedExisting.dormitory
                    } else {
                        imported.dormitory
                    }
                    imported.copy(
                        id = matchedExisting.id,
                        schoolId = targetSchoolId,
                        dormitory = resolvedDormitory,
                        nis = imported.nis.ifBlank { matchedExisting.nis },
                        nik = imported.nik.ifBlank { com.example.util.StudentCsvParser.cleanDigitsOnly(matchedExisting.nik) },
                        noKk = imported.noKk.ifBlank { com.example.util.StudentCsvParser.cleanDigitsOnly(matchedExisting.noKk) },
                        birthPlace = imported.birthPlace.ifBlank { matchedExisting.birthPlace },
                        birthDate = imported.birthDate.ifBlank { matchedExisting.birthDate },
                        motherName = imported.motherName.ifBlank { matchedExisting.motherName },
                        address = imported.address.ifBlank { matchedExisting.address },
                        district = imported.district.ifBlank { matchedExisting.district },
                        roomNumber = imported.roomNumber.ifBlank { matchedExisting.roomNumber },
                        jenjang = imported.jenjang.ifBlank { matchedExisting.jenjang },
                        allergies = if (imported.allergies == "Tidak ada" && matchedExisting.allergies != "Tidak ada" && matchedExisting.allergies.isNotBlank()) {
                            matchedExisting.allergies
                        } else {
                            imported.allergies
                        },
                        bloodType = if (imported.bloodType == "-" && matchedExisting.bloodType != "-" && matchedExisting.bloodType.isNotBlank()) {
                            matchedExisting.bloodType
                        } else {
                            imported.bloodType
                        },
                        specialNotes = imported.specialNotes.ifBlank { matchedExisting.specialNotes }
                    )
                } else {
                    val assignedId = if (imported.id > 0L) imported.id else PocketBaseSyncManager.generateCloudSafeId()
                    imported.copy(id = assignedId, schoolId = targetSchoolId)
                }
            }
            repository.insertAllStudents(stampedStudents)
            onComplete(stampedStudents.size)

            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                viewModelScope.launch {
                    if (replace) {
                        PocketBaseSyncManager.deleteStudentsBySchool(getApplication(), targetSchoolId)
                    }
                    PocketBaseSyncManager.uploadStudents(getApplication(), stampedStudents)
                }
            }
        }
    }

    fun loadDefaultKediriStudents(onComplete: (Int) -> Unit) {
        viewModelScope.launch {
            val defaultStudents = AppDatabase.loadStudentsFromAssets(getApplication())
            if (defaultStudents.isNotEmpty()) {
                repository.deleteStudentsBySchool("SRT1-KDR")
                val stamped = defaultStudents.map {
                    val assignedId = if (it.id > 0L) it.id else PocketBaseSyncManager.generateCloudSafeId()
                    it.copy(id = assignedId, schoolId = "SRT1-KDR")
                }
                repository.insertAllStudents(stamped)
                if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                    viewModelScope.launch {
                        PocketBaseSyncManager.deleteStudentsBySchool(getApplication(), "SRT1-KDR")
                        PocketBaseSyncManager.uploadStudents(getApplication(), stamped)
                    }
                }
            }
            onComplete(defaultStudents.size)
        }
    }

    fun saveImportedWaliAccounts(
        accountList: List<WaliAccount>,
        replace: Boolean,
        schoolId: String? = null,
        onComplete: (Int) -> Unit
    ) {
        viewModelScope.launch {
            val targetSchoolId = schoolId?.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
                ?: _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            if (replace) {
                repository.deleteWaliAccountsBySchool(targetSchoolId)
            }
            val existingAccounts = if (replace) emptyList() else repository.getWaliAccountsBySchoolList(targetSchoolId)
            val existingByUsername = existingAccounts
                .filter { it.username.isNotBlank() }
                .associateBy { it.username.trim().lowercase() }
            val existingByName = existingAccounts
                .groupBy { it.name.trim().lowercase() }
            var pinSlotsUsed = existingAccounts.count { it.isAnakAdminPenyematan() }
            val stampedAccounts = accountList.map { acc ->
                val matchedExisting = if (!replace) {
                    (acc.username.trim().takeIf { it.isNotBlank() }?.lowercase()?.let { existingByUsername[it] })
                        ?: existingByName[acc.name.trim().lowercase()]?.firstOrNull()
                } else null

                val assignedId = when {
                    matchedExisting != null -> matchedExisting.id
                    acc.id > 0L -> acc.id
                    else -> PocketBaseSyncManager.generateCloudSafeId()
                }
                val normalizedRole = when {
                    acc.role.trim().equals(WaliAccount.ROLE_GURU_NGAJI, ignoreCase = true) -> WaliAccount.ROLE_GURU_NGAJI
                    acc.role.trim().equals(WaliAccount.ROLE_PETUGAS_KESEHATAN, ignoreCase = true) -> WaliAccount.ROLE_PETUGAS_KESEHATAN
                    acc.role.trim().equals(WaliAccount.ROLE_WALI_ANAK_ADMIN, ignoreCase = true) -> WaliAccount.ROLE_WALI_ANAK_ADMIN
                    acc.role.trim().equals(WaliAccount.ROLE_WALI_ANAK_ADMIN_PIN, ignoreCase = true) -> {
                        if (matchedExisting?.isAnakAdminPenyematan() == true) {
                            WaliAccount.ROLE_WALI_ANAK_ADMIN_PIN
                        } else if (pinSlotsUsed < WaliAccount.MAX_ANAK_ADMIN_PIN_PER_SCHOOL) {
                            pinSlotsUsed++
                            WaliAccount.ROLE_WALI_ANAK_ADMIN_PIN
                        } else {
                            WaliAccount.ROLE_WALI
                        }
                    }
                    else -> WaliAccount.ROLE_WALI
                }
                if (matchedExisting != null) {
                    acc.copy(
                        id = assignedId,
                        schoolId = targetSchoolId,
                        role = normalizedRole,
                        phone = acc.phone.ifBlank { matchedExisting.phone },
                        createdAt = matchedExisting.createdAt,
                        photoUrl = matchedExisting.photoUrl,
                        photoFallbackUrl = matchedExisting.photoFallbackUrl,
                        titlePosition = matchedExisting.titlePosition,
                        employeeCode = matchedExisting.employeeCode,
                        bio = matchedExisting.bio,
                        profileUpdatedAt = matchedExisting.profileUpdatedAt
                    )
                } else {
                    acc.copy(id = assignedId, schoolId = targetSchoolId, role = normalizedRole)
                }
            }
            repository.insertAllWaliAccounts(stampedAccounts)
            onComplete(stampedAccounts.size)

            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                viewModelScope.launch {
                    if (replace) {
                        PocketBaseSyncManager.deleteWaliAccountsBySchool(getApplication(), targetSchoolId)
                    }
                    PocketBaseSyncManager.uploadWaliAccounts(getApplication(), stampedAccounts)
                }
            }
        }
    }

    // UI state filters
    private val _selectedFaskesFilter = MutableStateFlow("Semua")
    val selectedFaskesFilter: StateFlow<String> = _selectedFaskesFilter.asStateFlow()

    private val _historySearchQuery = MutableStateFlow("")
    val historySearchQuery: StateFlow<String> = _historySearchQuery.asStateFlow()

    private val _studentSearchQuery = MutableStateFlow("")
    val studentSearchQuery: StateFlow<String> = _studentSearchQuery.asStateFlow()

    fun setFaskesFilter(filter: String) {
        _selectedFaskesFilter.value = filter
    }

    fun setHistorySearchQuery(query: String) {
        _historySearchQuery.value = query
    }

    fun setStudentSearchQuery(query: String) {
        _studentSearchQuery.value = query
    }

    // Filtered Completed Records (Pasca Puskesmas / Rekam Medis)
    val filteredCompletedRecords: StateFlow<List<MedicalRecord>> = combine(
        completedRecords,
        _selectedFaskesFilter,
        _historySearchQuery
    ) { records, faskes, query ->
        records.filter { record ->
            val matchFaskes = if (faskes == "Semua") true else record.faskes.contains(faskes, ignoreCase = true)
            val matchQuery = if (query.isBlank()) true else {
                record.studentName.contains(query, ignoreCase = true) ||
                        record.diagnosis.contains(query, ignoreCase = true) ||
                        record.prescription.contains(query, ignoreCase = true) ||
                        record.complaint.contains(query, ignoreCase = true) ||
                        record.actionsTaken.contains(query, ignoreCase = true)
            }
            matchFaskes && matchQuery
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private fun notifHistoryKey(schoolId: String): String {
        val clean = schoolId.trim().uppercase().ifBlank { "SRT1-KDR" }
        return "notified_plan_ids_$clean"
    }

    private fun hasPlanBeenNotified(schoolId: String, recordId: Long): Boolean {
        val raw = notifPrefs.getString(notifHistoryKey(schoolId), "").orEmpty()
        if (raw.isBlank()) return false
        return raw.split(",").any { it == recordId.toString() }
    }

    private fun markPlanNotified(schoolId: String, recordId: Long) {
        if (recordId <= 0L) return
        val key = notifHistoryKey(schoolId)
        val existing = notifPrefs.getString(key, "").orEmpty()
            .split(",")
            .filter { it.isNotBlank() }
            .toMutableList()
        val idStr = recordId.toString()
        if (!existing.contains(idStr)) {
            existing.add(idStr)
            val trimmed = if (existing.size > 300) existing.takeLast(300) else existing
            notifPrefs.edit().putString(key, trimmed.joinToString(",")).apply()
        }
    }

    private data class DeletionActorContext(
        val role: UserRole,
        val username: String?,
        val waliName: String,
        val seenVersion: Long
    )

    val deletionLogs: StateFlow<List<DeletionLog>> = combine(
        repository.allDeletionLogs,
        _schoolProfile,
        _currentUserRole
    ) { logs, profile, role ->
        val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
        val auditOnly = logs.filter {
            !it.category.equals(DeletionLog.CATEGORY_PARENT_MESSAGE, ignoreCase = true) &&
                !it.category.equals(DeletionLog.CATEGORY_VISIT_SESSION, ignoreCase = true)
        }
        val filtered = if (role == UserRole.SUPERADMIN) {
            auditOnly
        } else {
            auditOnly.filter { it.schoolId.equals(tenant, ignoreCase = true) }
        }
        filtered.sortedByDescending { it.createdAt }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    private val deletionActorContextFlow = combine(
        _currentUserRole,
        _currentUsername,
        _waliName,
        _deletionSeenVersion
    ) { role, username, wali, version ->
        DeletionActorContext(role, username, wali, version)
    }

    val unreadDeletionLogsCount: StateFlow<Int> = combine(
        deletionLogs,
        _schoolProfile,
        deletionActorContextFlow
    ) { logs, profile, ctx ->
        if (ctx.role == UserRole.NOT_LOGGED_IN || ctx.role == UserRole.PARENT) {
            0
        } else {
            val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
            val seenIds = getSeenDeletionLogIds(tenant, ctx.username, ctx.waliName)
            logs.count { log ->
                log.id !in seenIds && !isDeletionLogByCurrentUser(log, ctx.username, ctx.waliName)
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private fun seenDeletionKey(schoolId: String, username: String?, waliDisplayName: String): String {
        val cleanSchool = schoolId.trim().uppercase().ifBlank { "SRT1-KDR" }
        val actorToken = username?.trim()?.lowercase()?.takeIf { it.isNotBlank() }
            ?: waliDisplayName.trim().lowercase().replace(Regex("[^a-z0-9]"), "_").ifBlank { "wali" }
        return "seen_deletion_log_ids_${cleanSchool}_$actorToken"
    }

    private fun getSeenDeletionLogIds(
        schoolId: String,
        username: String? = _currentUsername.value,
        waliDisplayName: String = _waliName.value
    ): Set<Long> {
        val raw = notifPrefs.getString(seenDeletionKey(schoolId, username, waliDisplayName), "").orEmpty()
        if (raw.isBlank()) return emptySet()
        return raw.split(",").mapNotNull { it.toLongOrNull() }.toSet()
    }

    private fun markDeletionLogIdsSeen(
        schoolId: String,
        ids: List<Long>,
        username: String? = _currentUsername.value,
        waliDisplayName: String = _waliName.value
    ) {
        val validIds = ids.filter { it > 0L }
        if (validIds.isEmpty()) return
        val key = seenDeletionKey(schoolId, username, waliDisplayName)
        val existing = notifPrefs.getString(key, "").orEmpty()
            .split(",")
            .filter { it.isNotBlank() }
            .toMutableList()
        var changed = false
        validIds.forEach { id ->
            val str = id.toString()
            if (!existing.contains(str)) {
                existing.add(str)
                changed = true
            }
        }
        if (changed) {
            val trimmed = if (existing.size > 500) existing.takeLast(500) else existing
            notifPrefs.edit().putString(key, trimmed.joinToString(",")).apply()
        }
        _deletionSeenVersion.value = _deletionSeenVersion.value + 1L
    }

    fun isDeletionLogByCurrentUser(
        log: DeletionLog,
        username: String? = _currentUsername.value,
        waliDisplayName: String = _waliName.value
    ): Boolean {
        val cleanUser = username?.trim().orEmpty()
        val logUser = log.deletedByUsername.trim()
        if (cleanUser.isNotBlank() && logUser.isNotBlank()) {
            return cleanUser.equals(logUser, ignoreCase = true)
        }
        val cleanWali = waliDisplayName.trim()
        val logActor = log.deletedBy.trim()
        return cleanWali.isNotBlank() &&
            !cleanWali.equals("Wali Asuh", ignoreCase = true) &&
            cleanWali.equals(logActor, ignoreCase = true)
    }

    fun markDeletionLogsRead() {
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        val currentIds = deletionLogs.value.map { it.id }
        markDeletionLogIdsSeen(activeSchool, currentIds)
    }

    private suspend fun createAndRecordDeletionLog(
        category: String,
        studentId: Long,
        studentName: String,
        studentClass: String,
        recordId: Long,
        deletedSummary: String,
        schoolId: String
    ): DeletionLog {
        val cleanSchool = schoolId.trim().ifBlank { "SRT1-KDR" }
        val actorDisplayName = _waliName.value.trim().ifBlank { "Wali Asuh" }
        val actorUsername = _currentUsername.value?.trim().orEmpty()
        val newId = PocketBaseSyncManager.generateCloudSafeId()
        val log = DeletionLog(
            id = newId,
            category = category,
            studentId = studentId,
            studentName = studentName,
            studentClass = studentClass,
            recordId = recordId,
            deletedSummary = deletedSummary,
            deletedBy = actorDisplayName,
            deletedByUsername = actorUsername,
            schoolId = cleanSchool,
            createdAt = System.currentTimeMillis()
        )
        // Tandai langsung sebagai sudah dilihat oleh penghapus agar badge loncengnya tetap 0
        markDeletionLogIdsSeen(cleanSchool, listOf(newId), actorUsername, actorDisplayName)
        repository.insertDeletionLog(log)
        return log
    }

    private fun deletionPushNotifKey(schoolId: String): String {
        val clean = schoolId.trim().uppercase().ifBlank { "SRT1-KDR" }
        return "notified_deletion_log_ids_$clean"
    }

    fun processIncomingRemoteDeletionLogs(
        newLogs: List<DeletionLog>,
        syncedSchoolId: String
    ): Int {
        if (_currentUserRole.value == UserRole.NOT_LOGGED_IN ||
            _currentUserRole.value == UserRole.PARENT ||
            _currentUserRole.value == UserRole.GURU_NGAJI
        ) return 0
        val cleanSchool = syncedSchoolId.trim().ifBlank { "SRT1-KDR" }
        if (!shouldTriggerNotificationForStudent(cleanSchool)) return 0

        val pushKey = deletionPushNotifKey(cleanSchool)
        val alreadyPushed = notifPrefs.getString(pushKey, "").orEmpty()
            .split(",")
            .mapNotNull { it.toLongOrNull() }
            .toMutableSet()

        val peerLogs = newLogs.filter { log ->
            log.id > 0L &&
                !log.category.equals(DeletionLog.CATEGORY_PARENT_MESSAGE, ignoreCase = true) &&
                !log.category.equals(DeletionLog.CATEGORY_VISIT_SESSION, ignoreCase = true) &&
                log.id !in alreadyPushed &&
                !isDeletionLogByCurrentUser(log)
        }
        if (peerLogs.isEmpty()) return 0

        peerLogs.forEach { alreadyPushed.add(it.id) }
        val trimmed = alreadyPushed.toList().let { if (it.size > 400) it.takeLast(400) else it }
        notifPrefs.edit().putString(pushKey, trimmed.joinToString(",")).apply()

        NotificationHelper.showDeletionAlertNotification(
            context = getApplication(),
            logs = peerLogs.sortedByDescending { it.createdAt },
            schoolName = _schoolProfile.value.shortName
        )
        return peerLogs.size
    }

    /**
     * Memverifikasi apakah notifikasi boleh dimunculkan untuk siswa tertentu.
     * Dalam arsitektur Multi-Tenant:
     * - Pengguna yang belum login TIDAK menerima notifikasi.
     * - Pengguna SuperAdmin menerima notifikasi seluruh sekolah.
     * - Pengguna Admin / Wali Asuh HANYA menerima notifikasi jika terdaftar & login di sekolah yang sama dengan siswa.
     */
    fun shouldTriggerNotificationForStudent(studentSchoolId: String): Boolean {
        if (_currentUserRole.value == UserRole.NOT_LOGGED_IN) return false
        if (_currentUserRole.value == UserRole.SUPERADMIN) return true

        val activeSchoolCode = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        val targetSchoolCode = studentSchoolId.ifBlank { "SRT1-KDR" }
        return activeSchoolCode.equals(targetSchoolCode, ignoreCase = true)
    }

    /**
     * Filter ketat notifikasi rencana berobat baru yang datang dari sinkronisasi PocketBase perangkat lain.
     * User di Sekolah B atau yang belum login tidak akan pernah menerima notifikasi dari Sekolah A.
     */
    fun shouldNotifyIncomingSyncedPlan(
        record: MedicalRecord,
        studentSchoolId: String,
        syncedSchoolId: String
    ): Boolean {
        if (_currentUserRole.value == UserRole.NOT_LOGGED_IN ||
            _currentUserRole.value == UserRole.PARENT ||
            _currentUserRole.value == UserRole.GURU_NGAJI
        ) return false
        val targetSyncedSchool = syncedSchoolId.trim().ifBlank { "SRT1-KDR" }
        val targetStudentSchool = studentSchoolId.trim().ifBlank { targetSyncedSchool }
        if (!shouldTriggerNotificationForStudent(targetSyncedSchool)) return false
        if (!shouldTriggerNotificationForStudent(targetStudentSchool)) return false
        if (!record.status.equals("PLANNED", ignoreCase = true) || record.isDirectTreatment) return false
        return !hasPlanBeenNotified(targetSyncedSchool, record.id)
    }

    fun processIncomingRemoteMedicalRecords(
        newRecords: List<MedicalRecord>,
        schoolStudents: List<ChildStudent>,
        syncedSchoolId: String
    ): Int {
        if (_currentUserRole.value == UserRole.NOT_LOGGED_IN) return 0
        val studentsById = schoolStudents.associateBy { it.id }
        var notifiedCount = 0
        newRecords.forEach { rec ->
            val matchedStudent = studentsById[rec.studentId]
            val studentSchool = matchedStudent?.schoolId?.ifBlank { syncedSchoolId } ?: syncedSchoolId
            if (shouldNotifyIncomingSyncedPlan(rec, studentSchool, syncedSchoolId)) {
                markPlanNotified(syncedSchoolId, rec.id)
                NotificationHelper.showSickStudentNotification(
                    context = getApplication(),
                    studentName = matchedStudent?.name ?: rec.studentName,
                    className = matchedStudent?.classGrade ?: "",
                    roomNumber = matchedStudent?.roomNumber?.ifBlank { matchedStudent.dormitory }
                        ?: rec.studentDormitory,
                    complaint = rec.complaint,
                    faskes = rec.faskes,
                    schoolName = _schoolProfile.value.shortName,
                    notificationId = ((rec.id % 100000L).toInt()).coerceAtLeast(1)
                )
                notifiedCount++
            }
        }
        return notifiedCount
    }

    // Create Treatment Plan
    fun createTreatmentPlan(
        student: ChildStudent,
        faskes: String,
        complaint: String,
        planDate: Long,
        departureTime: String = "08:30",
        escortName: String = _waliName.value,
        notes: String = "",
        controlDocLocalPaths: String = "",
        controlDocUrls: String = ""
    ) {
        viewModelScope.launch {
            val activeSchool = student.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val activeWali = _waliName.value.ifBlank { escortName.ifBlank { "Wali Asuh" } }
            val record = MedicalRecord(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                studentId = student.id,
                studentName = student.name,
                studentDormitory = student.dormitory,
                faskes = faskes,
                complaint = complaint,
                isDirectTreatment = false,
                planDate = planDate,
                departureTime = departureTime,
                status = "PLANNED",
                escortName = if (escortName.isBlank()) _waliName.value else escortName,
                notes = notes,
                controlDocLocalPaths = controlDocLocalPaths,
                controlDocUrls = controlDocUrls,
                createdBy = activeWali
            )
            val newId = repository.insertRecord(record)
            val recordWithId = record.copy(id = newId)
            markPlanNotified(activeSchool, newId)
            // Multi-tenant filter: Hanya kirim notifikasi resmi sistem Android jika user login di sekolah yang sama atau SuperAdmin
            if (shouldTriggerNotificationForStudent(activeSchool)) {
                NotificationHelper.showSickStudentNotification(
                    context = getApplication(),
                    studentName = student.name,
                    className = student.classGrade,
                    roomNumber = student.roomNumber.ifBlank { student.dormitory },
                    complaint = complaint,
                    faskes = faskes,
                    schoolName = _schoolProfile.value.shortName,
                    notificationId = (newId % 100000).toInt()
                )
            }
            // Sinkronisasi latar belakang ke PocketBase Cloud (termasuk berkas surat rujukan jika ada)
            if (!isUnitTestEnvironment()) {
                val hasPendingDocs = com.example.util.ControlDocumentHelper.extractSlots(recordWithId)
                    .any { it.localPath.isNotBlank() && it.remoteUrl.isBlank() }
                if (hasPendingDocs) {
                    val synced = PocketBaseSyncManager.uploadPendingMedicalControlDocsAndSync(
                        getApplication(),
                        recordWithId,
                        activeSchool
                    )
                    if (synced.controlDocUrls != recordWithId.controlDocUrls ||
                        synced.controlDocLocalPaths != recordWithId.controlDocLocalPaths
                    ) {
                        repository.updateRecord(synced)
                    }
                } else {
                    PocketBaseSyncManager.uploadSingleRecord(getApplication(), recordWithId, activeSchool)
                }
            }
        }
    }

    // Mark departed (Dianter / Siap Jalan)
    fun markDeparted(recordId: Long) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val existing = repository.getRecordById(recordId).firstOrNull()
            if (existing != null) {
                val updated = existing.copy(status = "DEPARTED", editedAt = now)
                repository.updateRecord(updated)
                if (!isUnitTestEnvironment()) {
                    val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
                    PocketBaseSyncManager.uploadSingleRecord(getApplication(), updated, activeSchool)
                }
            } else {
                repository.updateStatus(recordId, "DEPARTED")
            }
        }
    }

    // Mark departed with specific referral faskes and escort
    fun markDepartedToFaskes(recordId: Long, targetFaskes: String, escortName: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val existing = repository.getRecordById(recordId).firstOrNull()
            if (existing != null) {
                val updated = existing.copy(
                    status = "DEPARTED",
                    faskes = targetFaskes,
                    escortName = escortName,
                    editedAt = now
                )
                repository.updateRecord(updated)
                if (!isUnitTestEnvironment()) {
                    val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
                    PocketBaseSyncManager.uploadSingleRecord(getApplication(), updated, activeSchool)
                }
            } else {
                repository.updateDepartureWithFaskes(recordId, "DEPARTED", targetFaskes, escortName)
            }
        }
    }

    fun updateRecord(record: MedicalRecord) {
        viewModelScope.launch {
            val updated = record.copy(editedAt = System.currentTimeMillis())
            repository.updateRecord(updated)
            if (!isUnitTestEnvironment()) {
                val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
                PocketBaseSyncManager.uploadSingleRecord(getApplication(), updated, activeSchool)
            }
        }
    }

    // Update custom status
    fun updateStatus(recordId: Long, status: String) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val existing = repository.getRecordById(recordId).firstOrNull()
            if (existing != null) {
                val updated = existing.copy(status = status, editedAt = now)
                repository.updateRecord(updated)
                if (!isUnitTestEnvironment()) {
                    val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
                    PocketBaseSyncManager.uploadSingleRecord(getApplication(), updated, activeSchool)
                }
            } else {
                repository.updateStatus(recordId, status)
            }
        }
    }

    // Submit Treatment Result (Rekam medis nakes/puskesmas)
    fun submitTreatmentResult(
        record: MedicalRecord,
        diagnosis: String,
        actionsTaken: String,
        prescription: String,
        needsControl: Boolean,
        controlDate: Long?,
        additionalNotes: String,
        isInpatient: Boolean = false,
        inpatientRoom: String = ""
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val updated = record.copy(
                status = "COMPLETED",
                treatmentDate = now,
                diagnosis = diagnosis,
                actionsTaken = actionsTaken,
                prescription = prescription,
                needsControl = needsControl,
                controlDate = if (needsControl) controlDate else null,
                isControlCompleted = false,
                isInpatient = isInpatient,
                inpatientRoom = if (isInpatient) inpatientRoom.trim() else "",
                dischargeDate = if (isInpatient) null else record.dischargeDate,
                createdBy = record.createdBy.ifBlank { _waliName.value.ifBlank { record.escortName } },
                editedAt = now,
                notes = if (additionalNotes.isNotBlank()) "${record.notes}\n$additionalNotes".trim() else record.notes
            )
            repository.updateRecord(updated)
            // Sinkronisasi latar belakang ke PocketBase Cloud
            if (!isUnitTestEnvironment()) {
                val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
                PocketBaseSyncManager.uploadSingleRecord(getApplication(), updated, activeSchool)
            }
        }
    }

    // Direct Treatment
    fun recordDirectTreatment(
        student: ChildStudent,
        faskes: String,
        complaint: String,
        diagnosis: String,
        actionsTaken: String,
        prescription: String,
        needsControl: Boolean,
        controlDate: Long?,
        escortName: String = _waliName.value,
        notes: String = "",
        isInpatient: Boolean = false,
        inpatientRoom: String = ""
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val activeSchool = student.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val activeWali = _waliName.value.ifBlank { escortName.ifBlank { "Wali Asuh" } }
            val record = MedicalRecord(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                studentId = student.id,
                studentName = student.name,
                studentDormitory = student.dormitory,
                faskes = faskes,
                complaint = complaint,
                isDirectTreatment = true,
                planDate = now,
                departureTime = "09:00",
                status = "COMPLETED",
                treatmentDate = now,
                diagnosis = diagnosis,
                actionsTaken = actionsTaken,
                prescription = prescription,
                needsControl = needsControl,
                controlDate = if (needsControl) controlDate else null,
                isControlCompleted = false,
                escortName = if (escortName.isBlank()) _waliName.value else escortName,
                notes = notes,
                isInpatient = isInpatient,
                inpatientRoom = if (isInpatient) inpatientRoom.trim() else "",
                dischargeDate = null,
                createdBy = activeWali
            )
            val newId = repository.insertRecord(record)
            val recordWithId = record.copy(id = newId)
            // Multi-tenant filter: Hanya kirim notifikasi resmi sistem Android jika user login di sekolah yang sama atau SuperAdmin
            if (shouldTriggerNotificationForStudent(student.schoolId)) {
                NotificationHelper.showSickStudentNotification(
                    context = getApplication(),
                    studentName = student.name,
                    className = student.classGrade,
                    roomNumber = student.roomNumber.ifBlank { student.dormitory },
                    complaint = complaint.ifBlank { diagnosis },
                    faskes = faskes,
                    schoolName = _schoolProfile.value.shortName,
                    notificationId = (newId % 100000).toInt()
                )
            }
            // Sinkronisasi latar belakang ke PocketBase Cloud
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleRecord(getApplication(), recordWithId, activeSchool)
            }
        }
    }

    // Edit Rencana Berobat (Terbuka untuk siapapun wali asuh/admin, mencatat editor terakhir)
    fun editTreatmentPlan(
        existingRecord: MedicalRecord,
        student: ChildStudent,
        faskes: String,
        complaint: String,
        planDate: Long,
        departureTime: String,
        escortName: String,
        notes: String,
        controlDocLocalPaths: String = existingRecord.controlDocLocalPaths,
        controlDocUrls: String = existingRecord.controlDocUrls
    ) {
        viewModelScope.launch {
            val editor = _waliName.value.ifBlank { escortName.ifBlank { "Wali Asuh" } }
            val newSlots = com.example.util.ControlDocumentHelper.extractSlots(controlDocLocalPaths, controlDocUrls)
            com.example.util.ControlDocumentHelper.deleteRemovedLocalDocs(existingRecord, newSlots)
            val updated = existingRecord.copy(
                studentId = student.id,
                studentName = student.name,
                studentDormitory = student.dormitory,
                faskes = faskes,
                complaint = complaint,
                planDate = planDate,
                departureTime = departureTime,
                escortName = escortName,
                notes = notes,
                controlDocLocalPaths = controlDocLocalPaths,
                controlDocUrls = controlDocUrls,
                createdBy = existingRecord.createdBy.ifBlank { existingRecord.escortName },
                editedBy = editor,
                editedAt = System.currentTimeMillis()
            )
            repository.updateRecord(updated)
            if (!isUnitTestEnvironment()) {
                val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
                val hasPendingDocs = newSlots.any { it.localPath.isNotBlank() && it.remoteUrl.isBlank() }
                if (hasPendingDocs) {
                    val synced = PocketBaseSyncManager.uploadPendingMedicalControlDocsAndSync(
                        getApplication(),
                        updated,
                        activeSchool
                    )
                    if (synced.controlDocUrls != updated.controlDocUrls ||
                        synced.controlDocLocalPaths != updated.controlDocLocalPaths
                    ) {
                        repository.updateRecord(synced)
                    }
                } else {
                    PocketBaseSyncManager.uploadSingleRecord(getApplication(), updated, activeSchool)
                }
            }
        }
    }

    // Edit Rekam Tindakan / Pengobatan (Terbuka untuk siapapun wali asuh/admin, mencatat editor terakhir)
    fun editCompletedTreatment(
        existingRecord: MedicalRecord,
        student: ChildStudent,
        faskes: String,
        complaint: String,
        diagnosis: String,
        actionsTaken: String,
        prescription: String,
        needsControl: Boolean,
        controlDate: Long?,
        escortName: String,
        notes: String,
        isInpatient: Boolean,
        inpatientRoom: String
    ) {
        viewModelScope.launch {
            val editor = _waliName.value.ifBlank { escortName.ifBlank { "Wali Asuh" } }
            val updated = existingRecord.copy(
                studentId = student.id,
                studentName = student.name,
                studentDormitory = student.dormitory,
                faskes = faskes,
                complaint = complaint,
                diagnosis = diagnosis,
                actionsTaken = actionsTaken,
                prescription = prescription,
                needsControl = needsControl,
                controlDate = if (needsControl) controlDate else null,
                escortName = if (escortName.isBlank()) existingRecord.escortName else escortName,
                notes = notes,
                isInpatient = isInpatient,
                inpatientRoom = if (isInpatient) inpatientRoom.trim() else "",
                dischargeDate = if (isInpatient) null else existingRecord.dischargeDate,
                createdBy = existingRecord.createdBy.ifBlank { existingRecord.escortName },
                editedBy = editor,
                editedAt = System.currentTimeMillis()
            )
            repository.updateRecord(updated)
            if (!isUnitTestEnvironment()) {
                val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
                PocketBaseSyncManager.uploadSingleRecord(getApplication(), updated, activeSchool)
            }
        }
    }

    // Tandai anak asuh sudah pulang / selesai rawat inap
    fun dischargeInpatient(
        record: MedicalRecord,
        updatedDiagnosis: String,
        updatedPrescription: String,
        needsControl: Boolean,
        controlDate: Long?,
        dischargeNotes: String = "",
        controlDocLocalPaths: String = record.controlDocLocalPaths,
        controlDocUrls: String = record.controlDocUrls
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val editor = _waliName.value.ifBlank { record.escortName.ifBlank { "Wali Asuh" } }
            val mergedNotes = listOf(record.notes.trim(), dischargeNotes.trim())
                .filter { it.isNotBlank() }
                .joinToString("\n")
            val finalLocalPaths = if (needsControl) controlDocLocalPaths else ""
            val finalDocUrls = if (needsControl) controlDocUrls else ""
            val newSlots = com.example.util.ControlDocumentHelper.extractSlots(finalLocalPaths, finalDocUrls)
            com.example.util.ControlDocumentHelper.deleteRemovedLocalDocs(record, newSlots)

            val updated = record.copy(
                isInpatient = false,
                dischargeDate = now,
                diagnosis = updatedDiagnosis.trim().ifBlank { record.diagnosis },
                prescription = updatedPrescription.trim().ifBlank { record.prescription },
                needsControl = needsControl,
                controlDate = if (needsControl) controlDate else null,
                controlDocLocalPaths = finalLocalPaths,
                controlDocUrls = finalDocUrls,
                notes = mergedNotes,
                createdBy = record.createdBy.ifBlank { record.escortName },
                editedBy = editor,
                editedAt = now
            )
            repository.updateRecord(updated)
            if (!isUnitTestEnvironment()) {
                val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
                val synced = PocketBaseSyncManager.uploadPendingMedicalControlDocsAndSync(
                    getApplication(),
                    updated,
                    activeSchool
                )
                if (synced.controlDocUrls != updated.controlDocUrls || synced.controlDocLocalPaths != updated.controlDocLocalPaths) {
                    repository.updateRecord(synced)
                }
            }
        }
    }

    // Tambah / perbarui berkas scan kontrol ulang secara menyusul dari Detail Rekam Medis
    fun updateMedicalControlDocuments(
        record: MedicalRecord,
        controlDocLocalPaths: String,
        controlDocUrls: String
    ) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val editor = _waliName.value.ifBlank { record.escortName.ifBlank { "Wali Asuh" } }
            val newSlots = com.example.util.ControlDocumentHelper.extractSlots(controlDocLocalPaths, controlDocUrls)
            com.example.util.ControlDocumentHelper.deleteRemovedLocalDocs(record, newSlots)
            val updated = record.copy(
                controlDocLocalPaths = controlDocLocalPaths,
                controlDocUrls = controlDocUrls,
                editedBy = editor,
                editedAt = now
            )
            repository.updateRecord(updated)
            if (!isUnitTestEnvironment()) {
                val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
                val synced = PocketBaseSyncManager.uploadPendingMedicalControlDocsAndSync(
                    getApplication(),
                    updated,
                    activeSchool
                )
                if (synced.controlDocUrls != updated.controlDocUrls || synced.controlDocLocalPaths != updated.controlDocLocalPaths) {
                    repository.updateRecord(synced)
                }
            }
        }
    }

    // Kirim notifikasi tes untuk memverifikasi fitur di perangkat pengguna (terikat tenant aktif)
    fun sendTestNotification() {
        if (_currentUserRole.value == UserRole.NOT_LOGGED_IN) return
        NotificationHelper.showTestNotification(
            context = getApplication(),
            schoolName = _schoolProfile.value.shortName
        )
    }

    // Mark Control Visit as completed
    fun markControlCompleted(recordId: Long) {
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val existing = repository.getRecordById(recordId).firstOrNull()
            if (existing != null) {
                val updated = existing.copy(isControlCompleted = true, editedAt = now)
                repository.updateRecord(updated)
                if (!isUnitTestEnvironment()) {
                    val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
                    PocketBaseSyncManager.uploadSingleRecord(getApplication(), updated, activeSchool)
                }
            } else {
                repository.updateControlCompleted(recordId, true)
            }
        }
    }

    // Delete record
    fun deleteRecord(record: MedicalRecord) {
        viewModelScope.launch {
            val student = if (record.studentId > 0L) repository.getStudentById(record.studentId) else null
            val activeSchool = student?.schoolId?.ifBlank { null }
                ?: _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val dateTs = record.treatmentDate ?: record.planDate
            val detail = record.complaint.ifBlank { record.diagnosis }.ifBlank { "Rekam Medis" }
            val summary = "${record.faskes.ifBlank { "Faskes" }} • $detail (${DateUtils.formatShortDate(dateTs)})"
            val log = createAndRecordDeletionLog(
                category = DeletionLog.CATEGORY_BEROBAT,
                studentId = record.studentId,
                studentName = student?.name?.ifBlank { null } ?: record.studentName,
                studentClass = student?.classGrade.orEmpty(),
                recordId = record.id,
                deletedSummary = summary,
                schoolId = activeSchool
            )
            com.example.util.ControlDocumentHelper.extractSlots(record).forEach { slot ->
                com.example.util.ControlDocumentHelper.deleteLocalDocFile(slot.localPath)
            }
            repository.deleteRecord(record)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.deleteRemoteRecord(getApplication(), record.id)
                PocketBaseSyncManager.uploadSingleDeletionLog(getApplication(), log)
            }
        }
    }

    private val _isUploadingStudentPhoto = MutableStateFlow(false)
    val isUploadingStudentPhoto: StateFlow<Boolean> = _isUploadingStudentPhoto.asStateFlow()

    private val _isUploadingWaliPhoto = MutableStateFlow(false)
    val isUploadingWaliPhoto: StateFlow<Boolean> = _isUploadingWaliPhoto.asStateFlow()

    // Add student
    fun addStudent(
        name: String,
        nis: String,
        gender: String,
        age: Int,
        dormitory: String,
        classGrade: String,
        allergies: String,
        bloodType: String,
        emergencyContact: String,
        specialNotes: String,
        nik: String = "",
        noKk: String = "",
        birthPlace: String = "",
        birthDate: String = "",
        motherName: String = "",
        address: String = "",
        district: String = "",
        roomNumber: String = "",
        jenjang: String = "",
        parentPhone: String = "",
        onCreated: ((ChildStudent) -> Unit)? = null
    ) {
        viewModelScope.launch {
            val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val resolvedJenjang = jenjang.trim().ifBlank {
                com.example.util.StudentCsvParser.deriveJenjang(classGrade)
            }
            val isWaliCreator = _currentUserRole.value == UserRole.WALI
            val (actorUsername, actorDisplayName) = currentActorIdentity()
            val student = ChildStudent(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                name = name.trim(),
                nis = nis.trim(),
                gender = gender,
                age = age,
                dormitory = dormitory.trim(),
                classGrade = classGrade.trim(),
                allergies = if (allergies.isBlank()) "Tidak ada" else allergies.trim(),
                bloodType = if (bloodType.isBlank()) "-" else bloodType.trim(),
                emergencyContact = emergencyContact.trim(),
                specialNotes = specialNotes.trim(),
                nik = com.example.util.StudentCsvParser.cleanDigitsOnly(nik),
                noKk = com.example.util.StudentCsvParser.cleanDigitsOnly(noKk),
                birthPlace = birthPlace.trim(),
                birthDate = birthDate.trim(),
                motherName = motherName.trim(),
                address = address.trim(),
                district = district.trim(),
                roomNumber = roomNumber.trim(),
                jenjang = resolvedJenjang,
                parentPhone = com.example.util.StudentCsvParser.cleanPhoneNumber(parentPhone),
                assignedWaliUsername = if (isWaliCreator) actorUsername else "",
                assignedWaliName = if (isWaliCreator) actorDisplayName else "",
                schoolId = activeSchool
            )
            val newId = repository.insertStudent(student)
            val inserted = student.copy(id = newId)
            onCreated?.invoke(inserted)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleStudent(getApplication(), inserted)
            }
        }
    }

    fun updateStudent(student: ChildStudent, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            val existingStudent = repository.getStudentById(student.id) ?: student
            if (_currentUserRole.value == UserRole.WALI && !isStudentClaimedByCurrentWali(existingStudent)) {
                return@launch
            }
            val cleanParentPhone = com.example.util.StudentCsvParser.cleanPhoneNumber(student.parentPhone)
            val sanitizedStudent = student.copy(
                name = student.name.trim(),
                nis = student.nis.trim(),
                dormitory = student.dormitory.trim(),
                classGrade = student.classGrade.trim(),
                birthPlace = student.birthPlace.trim(),
                birthDate = student.birthDate.trim(),
                motherName = student.motherName.trim(),
                address = student.address.trim(),
                district = student.district.trim(),
                roomNumber = student.roomNumber.trim(),
                jenjang = student.jenjang.trim(),
                nik = com.example.util.StudentCsvParser.cleanDigitsOnly(student.nik),
                noKk = com.example.util.StudentCsvParser.cleanDigitsOnly(student.noKk),
                parentPhone = cleanParentPhone,
                photoUrl = student.photoUrl.trim(),
                photoFallbackUrl = student.photoFallbackUrl.trim()
            )
            repository.updateStudent(sanitizedStudent)
            val activeSchool = sanitizedStudent.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val existingLink = repository.getParentAccessLinkByStudentId(sanitizedStudent.id, activeSchool)
            if (existingLink != null) {
                val syncedLink = existingLink.copy(
                    studentName = sanitizedStudent.name,
                    studentNis = sanitizedStudent.nis,
                    studentClass = sanitizedStudent.classGrade,
                    studentDorm = sanitizedStudent.dormitory,
                    parentName = sanitizedStudent.motherName.ifBlank { existingLink.parentName },
                    parentPhone = cleanParentPhone,
                    assignedWaliUsername = sanitizedStudent.assignedWaliUsername,
                    assignedWaliName = sanitizedStudent.assignedWaliName,
                    studentPhotoUrl = sanitizedStudent.photoUrl,
                    studentPhotoFallbackUrl = sanitizedStudent.photoFallbackUrl,
                    updatedAt = System.currentTimeMillis()
                )
                repository.updateParentAccessLink(syncedLink)
                if (!isUnitTestEnvironment()) {
                    PocketBaseSyncManager.uploadSingleParentAccessLink(getApplication(), syncedLink)
                }
            }
            onComplete()
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleStudent(getApplication(), sanitizedStudent)
            }
        }
    }

    fun uploadStudentProfilePhoto(
        student: ChildStudent,
        imageUri: android.net.Uri,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val context = getApplication<Application>()
            val isEn = AppLanguageManager.getStrings(context).isEnglish
            val latestStudent = repository.getStudentById(student.id) ?: student
            if (_currentUserRole.value == UserRole.WALI && !isStudentClaimedByCurrentWali(latestStudent)) {
                onResult(
                    false,
                    if (isEn) {
                        "You can only edit profile photos of your claimed students."
                    } else {
                        "Hanya bisa mengubah foto profil anak asuh yang sudah Anda klaim."
                    }
                )
                return@launch
            }
            _isUploadingStudentPhoto.value = true
            try {
                val resolvedPair: Pair<String, String>? = if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(context)) {
                    val cloudRes = PocketBaseSyncManager.uploadStudentProfilePhotoToCloud(
                        context = context,
                        student = latestStudent,
                        imageUri = imageUri
                    )
                    if (cloudRes.isFailure) {
                        val msg = cloudRes.exceptionOrNull()?.message ?: if (isEn) {
                            "Failed to upload student profile photo."
                        } else {
                            "Gagal mengunggah foto profil siswa."
                        }
                        onResult(false, msg)
                        return@launch
                    }
                    val uploaded = cloudRes.getOrNull()!!
                    uploaded.cdnUrl to uploaded.fallbackUrl
                } else {
                    val bytes = withContext(Dispatchers.IO) {
                        PocketBaseSyncManager.compressStudentPhotoBytes(context, imageUri)
                            ?: runCatching {
                                context.contentResolver.openInputStream(imageUri)?.use { it.readBytes() }
                            }.getOrNull()
                    }
                    if (bytes == null || bytes.isEmpty()) {
                        onResult(
                            false,
                            if (isEn) "Unable to read selected photo." else "Gagal membaca foto yang dipilih."
                        )
                        return@launch
                    }
                    val localPath = withContext(Dispatchers.IO) {
                        PocketBaseSyncManager.saveStudentPhotoLocally(context, latestStudent.id, bytes)
                    } ?: imageUri.toString()
                    localPath to localPath
                }

                if (resolvedPair == null) {
                    onResult(false, if (isEn) "Failed to save photo." else "Gagal menyimpan foto.")
                    return@launch
                }
                val (primaryUrl, fallbackUrl) = resolvedPair
                val updatedStudent = latestStudent.copy(
                    photoUrl = primaryUrl,
                    photoFallbackUrl = fallbackUrl
                )
                repository.updateStudent(updatedStudent)

                val activeSchool = updatedStudent.schoolId.ifBlank {
                    _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
                }
                repository.getParentAccessLinkByStudentId(updatedStudent.id, activeSchool)?.let { link ->
                    val syncedLink = link.copy(
                        studentPhotoUrl = primaryUrl,
                        studentPhotoFallbackUrl = fallbackUrl,
                        updatedAt = System.currentTimeMillis()
                    )
                    repository.updateParentAccessLink(syncedLink)
                    if (!isUnitTestEnvironment()) {
                        PocketBaseSyncManager.uploadSingleParentAccessLink(context, syncedLink)
                    }
                }

                onResult(
                    true,
                    if (isEn) {
                        "Profile photo for ${updatedStudent.name} updated & synced!"
                    } else {
                        "Foto profil ${updatedStudent.name} berhasil diunggah & disinkronkan!"
                    }
                )
            } finally {
                _isUploadingStudentPhoto.value = false
            }
        }
    }

    fun removeStudentProfilePhoto(
        student: ChildStudent,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val context = getApplication<Application>()
            val isEn = AppLanguageManager.getStrings(context).isEnglish
            val latestStudent = repository.getStudentById(student.id) ?: student
            if (_currentUserRole.value == UserRole.WALI && !isStudentClaimedByCurrentWali(latestStudent)) {
                onResult(
                    false,
                    if (isEn) {
                        "You can only remove profile photos of your claimed students."
                    } else {
                        "Hanya bisa menghapus foto profil anak asuh yang sudah Anda klaim."
                    }
                )
                return@launch
            }
            val updatedStudent = latestStudent.copy(
                photoUrl = "",
                photoFallbackUrl = ""
            )
            repository.updateStudent(updatedStudent)
            withContext(Dispatchers.IO) {
                PocketBaseSyncManager.clearLocalStudentPhotos(context, updatedStudent.id)
            }
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleStudent(context, updatedStudent)
            }
            val activeSchool = updatedStudent.schoolId.ifBlank {
                _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            }
            repository.getParentAccessLinkByStudentId(updatedStudent.id, activeSchool)?.let { link ->
                val syncedLink = link.copy(
                    studentPhotoUrl = "",
                    studentPhotoFallbackUrl = "",
                    updatedAt = System.currentTimeMillis()
                )
                repository.updateParentAccessLink(syncedLink)
                if (!isUnitTestEnvironment()) {
                    PocketBaseSyncManager.uploadSingleParentAccessLink(context, syncedLink)
                }
            }
            onResult(
                true,
                if (isEn) {
                    "Profile photo for ${updatedStudent.name} removed."
                } else {
                    "Foto profil ${updatedStudent.name} berhasil dihapus."
                }
            )
        }
    }

    fun deleteStudent(student: ChildStudent) {
        viewModelScope.launch {
            repository.deleteStudent(student)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.deleteRemoteStudent(getApplication(), student.id)
            }
        }
    }

    // ==========================================
    // POCKETBASE CLOUD DATABASE SYNC & MANAGEMENT
    // ==========================================
    private val _isCloudConfigured = MutableStateFlow(PocketBaseConfig.isConfigured(application))
    val isCloudConfigured: StateFlow<Boolean> = _isCloudConfigured.asStateFlow()

    private val _isSyncing = MutableStateFlow(false)
    val isSyncing: StateFlow<Boolean> = _isSyncing.asStateFlow()

    private val _cloudSyncMessage = MutableStateFlow<String?>(null)
    val cloudSyncMessage: StateFlow<String?> = _cloudSyncMessage.asStateFlow()

    fun refreshCloudConfig() {
        _isCloudConfigured.value = PocketBaseConfig.isConfigured(getApplication())
    }

    fun testCloudConnection(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            _isSyncing.value = true
            val result = PocketBaseSyncManager.testConnection(getApplication())
            _isSyncing.value = false
            refreshCloudConfig()
            if (result.isSuccess) {
                val msg = result.getOrNull() ?: if (isEn) "PocketBase connection succeeded!" else "Koneksi PocketBase Berhasil!"
                _cloudSyncMessage.value = msg
                onResult(true, msg)
            } else {
                val err = result.exceptionOrNull()?.message ?: if (isEn) "Failed to connect to PocketBase server." else "Gagal terhubung ke server PocketBase."
                _cloudSyncMessage.value = err
                onResult(false, err)
            }
        }
    }

    fun syncAllWithCloud(onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            _isSyncing.value = true
            val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            PocketBaseSyncManager.syncAuthCatalogFromCloud(getApplication(), repository)
            val result = runUnifiedSchoolCloudSync(activeSchool)
            _isSyncing.value = false
            refreshCloudConfig()
            if (result.isSuccess) {
                val msg = result.getOrNull() ?: if (isEn) "Sync succeeded!" else "Sinkronisasi Berhasil!"
                _cloudSyncMessage.value = msg
                onResult(true, msg)
            } else {
                val err = result.exceptionOrNull()?.message ?: if (isEn) "Failed to sync with PocketBase." else "Gagal sinkronisasi dengan PocketBase."
                _cloudSyncMessage.value = err
                onResult(false, err)
            }
        }
    }

    fun refreshSuperadminCloudData(onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            if (!PocketBaseConfig.isConfigured(getApplication())) {
                onResult(false, if (isEn) "PocketBase server is not configured yet." else "Server PocketBase belum terkonfigurasi.")
                return@launch
            }
            _isSyncing.value = true
            try {
                PocketBaseSyncManager.syncAuthCatalogFromCloud(getApplication(), repository)
                _isSyncing.value = false
                onResult(
                    true,
                    if (isEn) {
                        "Latest school, admin & Wali Asuh data loaded from PocketBase."
                    } else {
                        "Data sekolah, akun admin, & wali terbaru berhasil dimuat dari PocketBase."
                    }
                )
            } catch (e: Exception) {
                _isSyncing.value = false
                onResult(
                    false,
                    if (isEn) {
                        "Failed to load data from PocketBase: ${e.localizedMessage}"
                    } else {
                        "Gagal memuat data dari PocketBase: ${e.localizedMessage}"
                    }
                )
            }
        }
    }

    fun uploadAllStudentsToCloud(onResult: (Boolean, String) -> Unit) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            _isSyncing.value = true
            val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val studentList = students.value
            val result = PocketBaseSyncManager.uploadStudents(getApplication(), studentList)
            if (result.isSuccess) {
                PocketBaseSyncManager.uploadWaliAccounts(getApplication(), waliAccounts.value)
                PocketBaseSyncManager.uploadSchoolProfile(
                    getApplication(),
                    _schoolProfile.value,
                    getProfileUpdatedAt(activeSchool).takeIf { it > 0L } ?: System.currentTimeMillis()
                )
                val count = result.getOrNull() ?: 0
                val msg = if (isEn) {
                    "Successfully uploaded $count student records ($activeSchool) to PocketBase!"
                } else {
                    "Berhasil mengunggah $count data siswa ($activeSchool) ke PocketBase!"
                }
                _isSyncing.value = false
                _cloudSyncMessage.value = msg
                onResult(true, msg)
            } else {
                _isSyncing.value = false
                val err = result.exceptionOrNull()?.message ?: if (isEn) {
                    "Failed to upload student data to PocketBase."
                } else {
                    "Gagal upload data siswa ke PocketBase."
                }
                _cloudSyncMessage.value = err
                onResult(false, err)
            }
        }
    }

    // --- Authentication & Role Management ---
    suspend fun executeLogin(user: String, pass: String, rememberMe: Boolean = false): LoginResult {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        val cleanUser = user.trim()
        val cleanPass = pass.trim()

        if (cleanUser.isEmpty() || cleanPass.isEmpty()) {
            return LoginResult.Error(
                if (isEn) "Username and password are required." else "Username dan password wajib diisi."
            )
        }

        // 0. Cek Kredensial Superadmin Resmi
        if (cleanUser.equals("superadmin", ignoreCase = true) && cleanPass == "Woyowoyo12@") {
            _currentUserRole.value = UserRole.SUPERADMIN
            _currentUsername.value = "superadmin"
            if (rememberMe) {
                authPrefs.edit()
                    .putString("saved_role", "SUPERADMIN")
                    .putString("saved_username", "superadmin")
                    .apply()
            }
            persistOrClearSavedLoginAccount(
                rememberMe = rememberMe,
                username = "superadmin",
                password = cleanPass,
                displayName = "Superadmin",
                roleLabel = "SUPERADMIN",
                schoolNameOverride = "Sistem Pusat"
            )
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                viewModelScope.launch {
                    PocketBaseSyncManager.syncAuthCatalogFromCloud(getApplication(), repository)
                }
            }
            return LoginResult.SuccessSuperAdmin
        }

        // 1. Cek Kredensial Administrator Resmi (ekowahyudiadmin / SRT1-KDR)
        if (cleanUser.equals("ekowahyudiadmin", ignoreCase = true)) {
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                val existingPilotLocal = repository.getSchoolByAdminUsername("ekowahyudiadmin")
                    ?: repository.getSchoolByCode("SRT1-KDR")
                if (existingPilotLocal == null) {
                    PocketBaseSyncManager.syncAuthCatalogFromCloud(getApplication(), repository)
                }
            }
            val pilotOverride = repository.getSchoolByAdminUsername("ekowahyudiadmin")
                ?: repository.getAllSchoolRegistrationsList().firstOrNull {
                    it.generatedAdminUsername.equals("ekowahyudiadmin", ignoreCase = true) ||
                        it.generatedSchoolCode.equals("SRT1-KDR", ignoreCase = true)
                }

            val expectedPilotPassword = pilotOverride?.generatedAdminPassword?.takeIf { it.isNotBlank() }
                ?: "Woyowoyo12@"

            if (pilotOverride?.status == "SUSPENDED") {
                return LoginResult.Error(
                    if (isEn) {
                        "Sorry, this account is currently suspended by the admin."
                    } else {
                        "Maaf akun sedang disuspend oleh admin"
                    }
                )
            }

            if (cleanPass == expectedPilotPassword) {
                _currentUserRole.value = UserRole.ADMIN
                _currentUsername.value = "ekowahyudiadmin"
                if (!_schoolProfile.value.tenantCode.equals("SRT1-KDR", ignoreCase = true)) {
                    persistSchoolProfile(SchoolProfile(), markCustomized = false)
                }
                val pilotDisplayName = pilotOverride?.picName?.trim()?.takeIf { it.isNotBlank() }
                    ?: _schoolProfile.value.adminName.trim().takeIf { it.isNotBlank() }
                    ?: "Eko Wahyudi"
                _waliName.value = pilotDisplayName
                if (rememberMe) {
                    authPrefs.edit()
                        .putString("saved_role", "ADMIN")
                        .putString("saved_username", "ekowahyudiadmin")
                        .putString("saved_wali_name", pilotDisplayName)
                        .apply()
                }
                persistOrClearSavedLoginAccount(
                    rememberMe = rememberMe,
                    username = "ekowahyudiadmin",
                    password = cleanPass,
                    displayName = pilotDisplayName,
                    roleLabel = "ADMIN"
                )
                if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                    val activeCode = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
                    viewModelScope.launch {
                        runUnifiedSchoolCloudSync(activeCode)
                    }
                }
                _sessionLoginCredentialHint.value = "ekowahyudiadmin" to cleanPass
                return LoginResult.SuccessAdmin
            }
            return LoginResult.Error(
                if (isEn) {
                    "Incorrect password for Admin 'ekowahyudiadmin'. Please check again."
                } else {
                    "Password untuk Admin 'ekowahyudiadmin' salah. Silakan periksa kembali."
                }
            )
        }

        // 1b. Cek Kredensial Khusus Anak Superadmin (Masuk sebagai Wali Asuh + Hak Atur Tata Letak Dashboard)
        if (cleanUser.equals("anaksuperadmin", ignoreCase = true)) {
            if (cleanPass != "Woyowoyo12@") {
                return LoginResult.Error(
                    if (isEn) {
                        "Incorrect password for 'anaksuperadmin'. Please check again."
                    } else {
                        "Password untuk akun 'anaksuperadmin' salah. Silakan periksa kembali."
                    }
                )
            }
            val displayName = "Anak Superadmin"
            val activeSchoolCode = _schoolProfile.value.tenantCode.trim().ifBlank { "SRT1-KDR" }
            _currentUserRole.value = UserRole.WALI
            _currentUsername.value = "anaksuperadmin"
            _waliName.value = displayName
            if (rememberMe) {
                authPrefs.edit()
                    .putString("saved_role", "WALI")
                    .putString("saved_username", "anaksuperadmin")
                    .putString("saved_wali_name", displayName)
                    .apply()
            }
            persistOrClearSavedLoginAccount(
                rememberMe = rememberMe,
                username = "anaksuperadmin",
                password = cleanPass,
                displayName = displayName,
                roleLabel = "WALI"
            )
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                viewModelScope.launch {
                    PocketBaseSyncManager.syncAuthCatalogFromCloud(getApplication(), repository)
                    val remoteList = PocketBaseSyncManager.fetchAllRemoteSchoolProfiles(getApplication())
                    if (remoteList.isNotEmpty()) {
                        val updatedMap = _remoteSchoolProfiles.value.toMutableMap()
                        remoteList.forEach { (prof, ts) ->
                            val codeUpper = prof.tenantCode.trim().uppercase()
                            if (codeUpper.isNotBlank() &&
                                codeUpper != PbSchoolProfileDto.GLOBAL_DASHBOARD_LAYOUT_SCHOOL_ID &&
                                codeUpper != PbSchoolProfileDto.GLOBAL_DASHBOARD_BANNER_SCHOOL_ID
                            ) {
                                updatedMap[codeUpper] = prof.copy(tenantCode = codeUpper) to ts
                            }
                        }
                        _remoteSchoolProfiles.value = updatedMap
                    }
                    runUnifiedSchoolCloudSync(activeSchoolCode)
                }
            }
            val specialAccount = WaliAccount(
                id = 0L,
                name = displayName,
                username = "anaksuperadmin",
                password = "",
                dormitory = "Semua Asrama",
                schoolId = activeSchoolCode
            )
            return LoginResult.SuccessWali(specialAccount)
        }

        // Helper mencari admin sekolah & akun wali di database lokal
        suspend fun findLocalSchoolAdmin(username: String): SchoolRegistration? {
            return repository.getSchoolByAdminUsername(username)
                ?: repository.getAllSchoolRegistrationsList().firstOrNull {
                    it.generatedAdminUsername.equals(username, ignoreCase = true)
                }
        }

        suspend fun findLocalWali(username: String, password: String): WaliAccount? {
            val all = repository.getAllWaliAccountsList()
            val candidates = all.filter {
                it.username.trim().equals(username, ignoreCase = true) ||
                    it.username.trim().replace(" ", "").equals(username.replace(" ", ""), ignoreCase = true) ||
                    it.name.trim().equals(username, ignoreCase = true) ||
                    it.name.trim().replace(" ", "").equals(username.replace(" ", ""), ignoreCase = true) ||
                    (it.phone.isNotBlank() && it.phone.trim().equals(username, ignoreCase = true))
            }
            return candidates.firstOrNull { it.password.trim() == password }
                ?: candidates.firstOrNull()
                ?: repository.getWaliAccountByUsername(username)
        }

        suspend fun findLocalParentLink(username: String, password: String): ParentAccessLink? {
            val all = repository.getAllParentAccessLinksList()
            val candidates = all.filter {
                it.username.trim().equals(username, ignoreCase = true) ||
                    it.username.trim().replace(" ", "").equals(username.replace(" ", ""), ignoreCase = true)
            }
            return candidates.firstOrNull { it.password.trim() == password }
                ?: candidates.firstOrNull()
                ?: repository.getParentAccessLinkByUsername(username)
        }

        // Jika belum ditemukan di lokal (misal HP baru diinstal) atau password lokal berbeda (barangkali baru direset admin),
        // lakukan pencarian langsung per username ke server (ringan, cepat, & mendeteksi error koneksi secara jujur).
        var matchedSchool = findLocalSchoolAdmin(cleanUser)
        var account = if (matchedSchool == null) findLocalWali(cleanUser, cleanPass) else null
        var parentLink = if (matchedSchool == null && account == null) findLocalParentLink(cleanUser, cleanPass) else null
        val localPasswordMismatch = (matchedSchool != null && matchedSchool.generatedAdminPassword != cleanPass) ||
            (account != null && account.password.trim() != cleanPass) ||
            (parentLink != null && parentLink.password.trim() != cleanPass)
        var cloudLookupError: String? = null
        if ((matchedSchool == null && account == null && parentLink == null || localPasswordMismatch) &&
            !isUnitTestEnvironment() &&
            PocketBaseConfig.isConfigured(getApplication())
        ) {
            val lookupRes = PocketBaseSyncManager.lookupAuthAccountFromCloud(getApplication(), repository, cleanUser)
            cloudLookupError = lookupRes.networkError
            matchedSchool = findLocalSchoolAdmin(cleanUser)
            if (matchedSchool == null) {
                account = findLocalWali(cleanUser, cleanPass)
            }
            if (matchedSchool == null && account == null) {
                parentLink = findLocalParentLink(cleanUser, cleanPass)
            }
        }

        // 2. Cek Akun Admin Sekolah Terdaftar / Baru
        if (matchedSchool != null && matchedSchool.generatedAdminPassword == cleanPass) {
            if (matchedSchool.status == "SUSPENDED") {
                return LoginResult.Error(
                    if (isEn) {
                        "Sorry, this account is currently suspended by the admin."
                    } else {
                        "Maaf akun sedang disuspend oleh admin"
                    }
                )
            }
            if (matchedSchool.status != "APPROVED") {
                return LoginResult.Error(
                    if (isEn) {
                        "This school registration has not been approved yet (Status: ${matchedSchool.status})."
                    } else {
                        "Pengajuan pendaftaran sekolah ini belum disetujui (Status: ${matchedSchool.status})."
                    }
                )
            }
            _currentUserRole.value = UserRole.ADMIN
            _currentUsername.value = matchedSchool.generatedAdminUsername
            persistSchoolProfile(buildProfileForSchool(matchedSchool), markCustomized = false)
            val adminDisplayName = _schoolProfile.value.adminName.trim()
                .ifBlank { matchedSchool.picName.trim().ifBlank { matchedSchool.generatedAdminUsername } }
            _waliName.value = adminDisplayName
            if (rememberMe) {
                authPrefs.edit()
                    .putString("saved_role", "ADMIN")
                    .putString("saved_username", matchedSchool.generatedAdminUsername)
                    .putString("saved_wali_name", adminDisplayName)
                    .apply()
            }
            persistOrClearSavedLoginAccount(
                rememberMe = rememberMe,
                username = matchedSchool.generatedAdminUsername,
                password = cleanPass,
                displayName = adminDisplayName,
                roleLabel = "ADMIN",
                schoolNameOverride = matchedSchool.schoolName
            )
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                viewModelScope.launch {
                    runUnifiedSchoolCloudSync(matchedSchool.generatedSchoolCode)
                }
            }
            _sessionLoginCredentialHint.value = matchedSchool.generatedAdminUsername to cleanPass
            return LoginResult.SuccessAdmin
        }

        // 3. Cek Akun Wali Asuh
        if (account != null) {
            if (account.password.trim() != cleanPass) {
                return LoginResult.Error(
                    if (isEn) {
                        "Incorrect password for '${account.name}'. Please check capitalization and try again."
                    } else {
                        "Password untuk akun '${account.name}' salah. Silakan periksa kembali huruf besar/kecil."
                    }
                )
            }

            // Cek apakah sekolah akun wali asuh ini sedang disuspend
            val matchedSchoolWali = repository.getSchoolByCode(account.schoolId)
                ?: repository.getAllSchoolRegistrationsList().firstOrNull {
                    it.generatedSchoolCode.equals(account.schoolId, ignoreCase = true)
                }
            if (matchedSchoolWali != null && matchedSchoolWali.status == "SUSPENDED") {
                return LoginResult.Error(
                    if (isEn) {
                        "Sorry, this account is currently suspended by the admin."
                    } else {
                        "Maaf akun sedang disuspend oleh admin"
                    }
                )
            }

            val resolvedRole = when {
                account.isGuruNgaji() -> UserRole.GURU_NGAJI
                account.isPetugasKesehatan() -> UserRole.PETUGAS_KESEHATAN
                else -> UserRole.WALI
            }
            _currentUserRole.value = resolvedRole
            _waliName.value = account.name
            _currentUsername.value = account.username

            // Sinkronkan tenant aktif sesuai sekolah akun Wali Asuh / Guru Ngaji / Petugas Kesehatan
            val activeSchoolCode = when {
                matchedSchoolWali != null -> {
                    persistSchoolProfile(buildProfileForSchool(matchedSchoolWali), markCustomized = false)
                    matchedSchoolWali.generatedSchoolCode
                }
                account.schoolId.isNotBlank() -> {
                    val cleanCode = account.schoolId.trim()
                    if (!_schoolProfile.value.tenantCode.equals(cleanCode, ignoreCase = true)) {
                        persistSchoolProfile(
                            if (cleanCode.equals("SRT1-KDR", ignoreCase = true)) {
                                SchoolProfile()
                            } else {
                                SchoolProfile(
                                    schoolName = cleanCode,
                                    shortName = cleanCode,
                                    tenantCode = cleanCode
                                )
                            },
                            markCustomized = false
                        )
                    }
                    cleanCode
                }
                else -> _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            }

            val savedRoleStr = when (resolvedRole) {
                UserRole.GURU_NGAJI -> "GURU_NGAJI"
                UserRole.PETUGAS_KESEHATAN -> "PETUGAS_KESEHATAN"
                else -> "WALI"
            }
            if (rememberMe) {
                authPrefs.edit()
                    .putString("saved_role", savedRoleStr)
                    .putString("saved_wali_name", account.name)
                    .putString("saved_username", account.username)
                    .apply()
            }
            persistOrClearSavedLoginAccount(
                rememberMe = rememberMe,
                username = account.username,
                password = cleanPass,
                displayName = account.name,
                roleLabel = savedRoleStr
            )

            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                viewModelScope.launch {
                    runUnifiedSchoolCloudSync(activeSchoolCode)
                }
            }
            _sessionLoginCredentialHint.value = account.username to cleanPass
            return when (resolvedRole) {
                UserRole.GURU_NGAJI -> LoginResult.SuccessGuruNgaji(account)
                UserRole.PETUGAS_KESEHATAN -> LoginResult.SuccessPetugasKesehatan(account)
                else -> LoginResult.SuccessWali(account)
            }
        }

        // 4. Cek Akun Orang Tua (Kartu Akses Orang Tua)
        if (parentLink != null) {
            if (parentLink.password.trim() != cleanPass) {
                return LoginResult.Error(
                    if (isEn) {
                        "Incorrect password for parent account '${parentLink.username}'. Please check capitalization and try again."
                    } else {
                        "Password untuk akun orang tua '${parentLink.username}' salah. Silakan periksa kembali huruf besar/kecil."
                    }
                )
            }

            val matchedSchoolParent = repository.getSchoolByCode(parentLink.schoolId)
                ?: repository.getAllSchoolRegistrationsList().firstOrNull {
                    it.generatedSchoolCode.equals(parentLink.schoolId, ignoreCase = true)
                }
            if (matchedSchoolParent != null && matchedSchoolParent.status == "SUSPENDED") {
                return LoginResult.Error(
                    if (isEn) {
                        "Sorry, this school account is currently suspended by the admin."
                    } else {
                        "Maaf akun sekolah sedang disuspend oleh admin"
                    }
                )
            }

            val displayParentName = parentLink.parentName.trim().ifBlank { "Orang Tua ${parentLink.studentName}" }
            _currentUserRole.value = UserRole.PARENT
            _waliName.value = displayParentName
            _currentUsername.value = parentLink.username
            _currentParentStudentId.value = parentLink.studentId

            val activeSchoolCode = when {
                matchedSchoolParent != null -> {
                    persistSchoolProfile(buildProfileForSchool(matchedSchoolParent), markCustomized = false)
                    matchedSchoolParent.generatedSchoolCode
                }
                parentLink.schoolId.isNotBlank() -> {
                    val cleanCode = parentLink.schoolId.trim()
                    if (!_schoolProfile.value.tenantCode.equals(cleanCode, ignoreCase = true)) {
                        persistSchoolProfile(
                            if (cleanCode.equals("SRT1-KDR", ignoreCase = true)) {
                                SchoolProfile()
                            } else {
                                SchoolProfile(
                                    schoolName = cleanCode,
                                    shortName = cleanCode,
                                    tenantCode = cleanCode
                                )
                            },
                            markCustomized = false
                        )
                    }
                    cleanCode
                }
                else -> _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            }

            if (rememberMe) {
                authPrefs.edit()
                    .putString("saved_role", "PARENT")
                    .putString("saved_wali_name", displayParentName)
                    .putString("saved_username", parentLink.username)
                    .putLong("saved_parent_student_id", parentLink.studentId)
                    .apply()
            }
            persistOrClearSavedLoginAccount(
                rememberMe = rememberMe,
                username = parentLink.username,
                password = cleanPass,
                displayName = displayParentName,
                roleLabel = "PARENT"
            )

            _parentNotifications.value = ParentNotificationCenter.loadHistory(
                getApplication(),
                activeSchoolCode,
                parentLink.studentId
            )

            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                isParentInitialLoginSyncPending = true
                viewModelScope.launch {
                    try {
                        runUnifiedSchoolCloudSync(activeSchoolCode)
                        PocketBaseSyncManager.syncWaliGalleryOnlineQuietly(getApplication(), activeSchoolCode, repository)
                        PocketBaseSyncManager.syncChristianWorshipOnlineQuietly(getApplication(), activeSchoolCode, repository)
                        PocketBaseSyncManager.syncHinduWorshipOnlineQuietly(getApplication(), activeSchoolCode, repository)
                    } finally {
                        isParentInitialLoginSyncPending = false
                        evaluateParentPortalNotifications(triggerSystemNotification = false)
                    }
                }
            } else {
                viewModelScope.launch {
                    evaluateParentPortalNotifications(triggerSystemNotification = false)
                }
            }
            _sessionLoginCredentialHint.value = parentLink.username to cleanPass
            return LoginResult.SuccessParent(parentLink)
        }

        if (!cloudLookupError.isNullOrBlank()) {
            return LoginResult.Error(
                if (isEn) {
                    "Unable to reach the server to verify '$cleanUser'. Please check your internet connection (or disable VPN / Private DNS) and try again."
                } else {
                    "Tidak dapat terhubung ke server untuk memverifikasi akun '$cleanUser'. Periksa koneksi internet (atau matikan VPN / DNS Pribadi sementara) lalu coba lagi."
                }
            )
        }

        return LoginResult.Error(
            if (isEn) {
                "Username '$cleanUser' was not found. Make sure the account has been registered by an Administrator or Wali Asuh."
            } else {
                "Username '$cleanUser' tidak ditemukan. Pastikan akun telah terdaftar di Administrator atau Wali Asuh."
            }
        )
    }

    fun login(user: String, pass: String, rememberMe: Boolean = false, onResult: (LoginResult) -> Unit) {
        viewModelScope.launch {
            val result = executeLogin(user, pass, rememberMe)
            onResult(result)
        }
    }

    // --- Manajemen Pendaftaran Sekolah (Superadmin & Publik) ---

    fun submitSchoolRegistration(
        schoolName: String,
        address: String,
        city: String,
        estimatedWaliCount: Int,
        picName: String,
        picEmail: String,
        picPhone: String,
        onComplete: (SchoolRegistration) -> Unit = {}
    ) {
        viewModelScope.launch {
            val reg = SchoolRegistration(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                schoolName = schoolName.trim(),
                address = address.trim(),
                city = city.trim(),
                estimatedWaliCount = estimatedWaliCount,
                picName = picName.trim(),
                picEmail = picEmail.trim(),
                picPhone = picPhone.trim(),
                submissionDate = System.currentTimeMillis(),
                status = "PENDING"
            )
            val newId = repository.insertSchoolRegistration(reg)
            val saved = reg.copy(id = newId)
            PocketBaseConfig.clearSchoolRegistrationDeletedTokens(getApplication(), saved)
            PocketBaseConfig.markSchoolRegistrationPendingUpload(getApplication(), saved.id)
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                val uploadJob = viewModelScope.launch {
                    PocketBaseSyncManager.uploadSingleSchoolRegistration(getApplication(), saved)
                }
                withTimeoutOrNull(4500L) {
                    uploadJob.join()
                }
            }
            onComplete(saved)
        }
    }

    fun approveSchoolRegistration(
        registration: SchoolRegistration,
        onApproved: (SchoolRegistration) -> Unit = {}
    ) {
        viewModelScope.launch {
            val localRegs = repository.getAllSchoolRegistrationsList()
            val usedCodes = linkedSetOf("SRT1-KDR")
            val usedUsernames = linkedSetOf("ekowahyudiadmin", "superadmin", "anaksuperadmin")
            _schoolProfile.value.tenantCode.trim().uppercase().takeIf { it.isNotBlank() }?.let {
                usedCodes.add(it)
            }
            usedCodes.addAll(
                _remoteSchoolProfiles.value.keys
                    .map { it.trim().uppercase() }
                    .filter { it.isNotBlank() }
            )
            usedCodes.addAll(PocketBaseConfig.getDeletedSchoolCodes(getApplication()))
            localRegs.forEach { existing ->
                existing.generatedSchoolCode.trim().uppercase().takeIf { it.isNotBlank() }?.let {
                    usedCodes.add(it)
                }
                existing.generatedAdminUsername.trim().lowercase().takeIf { it.isNotBlank() }?.let {
                    usedUsernames.add(it)
                }
            }
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                val remoteUsed = withTimeoutOrNull(3000L) {
                    PocketBaseSyncManager.fetchUsedSchoolCodesAndUsernames(getApplication())
                }
                if (remoteUsed != null) {
                    usedCodes.addAll(remoteUsed.first)
                    usedUsernames.addAll(remoteUsed.second)
                }
            }

            val schoolCode = SchoolCodeGenerator.generateUnusedSchoolCode(
                city = registration.city,
                usedCodes = usedCodes
            )
            val adminUsername = SchoolCodeGenerator.generateUnusedAdminUsername(
                schoolName = registration.schoolName,
                usedUsernames = usedUsernames
            )
            val adminPassword = PasswordGenerator.generateRandomPassword()

            val updated = registration.copy(
                status = "APPROVED",
                rejectionReason = "",
                generatedSchoolCode = schoolCode,
                generatedAdminUsername = adminUsername,
                generatedAdminPassword = adminPassword,
                approvedDate = System.currentTimeMillis()
            )
            PocketBaseConfig.clearSchoolRegistrationDeletedTokens(getApplication(), updated)
            PocketBaseConfig.clearSchoolCodeDeletedToken(getApplication(), updated.generatedSchoolCode)
            PocketBaseConfig.markSchoolRegistrationPendingUpload(getApplication(), updated.id)
            repository.updateSchoolRegistration(updated)
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                val uploadJob = viewModelScope.launch {
                    PocketBaseSyncManager.uploadSingleSchoolRegistration(getApplication(), updated)
                }
                withTimeoutOrNull(3500L) {
                    uploadJob.join()
                }
            }
            onApproved(updated)
        }
    }

    fun rejectSchoolRegistration(
        registration: SchoolRegistration,
        reason: String,
        onComplete: (SchoolRegistration) -> Unit = {}
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            val updated = registration.copy(
                status = "REJECTED",
                rejectionReason = reason.trim().ifBlank {
                    if (isEn) {
                        "Registration data does not meet document requirements."
                    } else {
                        "Data pendaftaran belum memenuhi kelengkapan berkas."
                    }
                }
            )
            PocketBaseConfig.markSchoolRegistrationPendingUpload(getApplication(), updated.id)
            repository.updateSchoolRegistration(updated)
            onComplete(updated)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleSchoolRegistration(getApplication(), updated)
            }
        }
    }

    fun suspendSchool(
        registration: SchoolRegistration,
        onComplete: (SchoolRegistration) -> Unit = {}
    ) {
        viewModelScope.launch {
            val updated = registration.copy(status = "SUSPENDED")
            PocketBaseConfig.markSchoolRegistrationPendingUpload(getApplication(), updated.id)
            repository.updateSchoolRegistration(updated)
            onComplete(updated)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleSchoolRegistration(getApplication(), updated)
            }
        }
    }

    fun unsuspendSchool(
        registration: SchoolRegistration,
        onComplete: (SchoolRegistration) -> Unit = {}
    ) {
        viewModelScope.launch {
            val updated = registration.copy(status = "APPROVED")
            PocketBaseConfig.clearSchoolRegistrationDeletedTokens(getApplication(), updated)
            PocketBaseConfig.clearSchoolCodeDeletedToken(getApplication(), updated.generatedSchoolCode)
            PocketBaseConfig.markSchoolRegistrationPendingUpload(getApplication(), updated.id)
            repository.updateSchoolRegistration(updated)
            onComplete(updated)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleSchoolRegistration(getApplication(), updated)
            }
        }
    }

    fun deleteSchoolRegistration(
        registration: SchoolRegistration,
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            PocketBaseConfig.clearSchoolRegistrationPendingUpload(getApplication(), registration.id)
            PocketBaseConfig.markSchoolRegistrationDeleted(getApplication(), registration)
            if (registration.generatedSchoolCode.isNotBlank()) {
                repository.deleteStudentsBySchool(registration.generatedSchoolCode)
                repository.deleteWaliAccountsBySchool(registration.generatedSchoolCode)
                repository.deleteTabunganTransactionsBySchool(registration.generatedSchoolCode)
                repository.deleteTabunganLogsBySchool(registration.generatedSchoolCode)
                repository.deleteKonselingRecordsBySchool(registration.generatedSchoolCode)
                repository.deleteKonselingLogsBySchool(registration.generatedSchoolCode)
                repository.deleteChristianWorshipRecordsBySchool(registration.generatedSchoolCode)
                repository.deleteHinduWorshipRecordsBySchool(registration.generatedSchoolCode)
                repository.deleteSchoolRegistrationsByCode(registration.generatedSchoolCode)
            }
            if (registration.id > 0L) {
                repository.deleteSchoolRegistrationById(registration.id)
            }
            repository.deleteSchoolRegistration(registration)
            onComplete()
            if (!isUnitTestEnvironment()) {
                if (registration.generatedSchoolCode.isNotBlank()) {
                    PocketBaseSyncManager.deleteAllSchoolData(getApplication(), registration.generatedSchoolCode)
                }
                PocketBaseSyncManager.deleteRemoteSchoolRegistration(getApplication(), registration)
            }
        }
    }

    // --- Ganti Password Mandiri oleh Admin Sekolah (Username Dikunci, Tersinkron ke Superadmin) ---
    fun updateAdminSelfPassword(
        newPassword: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            val cleanPass = newPassword.trim()
            if (cleanPass.length < 6) {
                onResult(
                    false,
                    if (isEn) "New password must be at least 6 characters." else "Password baru minimal 6 karakter."
                )
                return@launch
            }

            val activeUsername = _currentUsername.value?.trim().orEmpty()
            val activeTenantCode = _schoolProfile.value.tenantCode.trim().ifBlank { "SRT1-KDR" }

            val allRegistrations = repository.getAllSchoolRegistrationsList()
            val existingReg = when {
                activeUsername.isNotBlank() -> {
                    repository.getSchoolByAdminUsername(activeUsername)
                        ?: allRegistrations.firstOrNull {
                            it.generatedAdminUsername.equals(activeUsername, ignoreCase = true)
                        }
                }
                else -> null
            } ?: repository.getSchoolByCode(activeTenantCode)
                ?: allRegistrations.firstOrNull {
                    it.generatedSchoolCode.equals(activeTenantCode, ignoreCase = true)
                }

            if (existingReg != null) {
                val lockedUsername = existingReg.generatedAdminUsername.ifBlank {
                    activeUsername.ifBlank { "admin_${activeTenantCode.lowercase()}" }
                }
                val updated = existingReg.copy(
                    generatedAdminUsername = lockedUsername,
                    generatedAdminPassword = cleanPass
                )
                repository.updateSchoolRegistration(updated)
                PocketBaseConfig.markSchoolRegistrationPendingUpload(getApplication(), updated.id)
                _currentUsername.value = lockedUsername
                _sessionLoginCredentialHint.value = null
                _savedLoginAccounts.value = SavedLoginAccountsStore.updatePasswordIfSaved(
                    getApplication(),
                    lockedUsername,
                    cleanPass
                )
                if (!isUnitTestEnvironment()) {
                    PocketBaseSyncManager.uploadSingleSchoolRegistration(getApplication(), updated)
                }
                onResult(
                    true,
                    if (isEn) {
                        "Admin password updated & synced to Superadmin!"
                    } else {
                        "Password admin berhasil diperbarui & tersinkron ke Superadmin!"
                    }
                )
            } else if (activeUsername.equals("ekowahyudiadmin", ignoreCase = true) ||
                activeTenantCode.equals("SRT1-KDR", ignoreCase = true)
            ) {
                val profile = _schoolProfile.value
                val lockedUsername = "ekowahyudiadmin"
                val pilotReg = SchoolRegistration(
                    id = PocketBaseSyncManager.generateCloudSafeId(),
                    schoolName = profile.schoolName.ifBlank { "Sekolah Rakyat SRT 1 Kabupaten Kediri" },
                    address = profile.address.ifBlank { profile.city.ifBlank { "Kabupaten Kediri" } },
                    city = profile.city.ifBlank { "Kabupaten Kediri" },
                    estimatedWaliCount = waliAccounts.value.count {
                        it.schoolId.equals("SRT1-KDR", ignoreCase = true)
                    },
                    picName = profile.adminName.ifBlank { "Admin Utama" },
                    picEmail = "",
                    picPhone = "-",
                    submissionDate = System.currentTimeMillis(),
                    status = "APPROVED",
                    rejectionReason = "",
                    generatedSchoolCode = "SRT1-KDR",
                    generatedAdminUsername = lockedUsername,
                    generatedAdminPassword = cleanPass,
                    approvedDate = System.currentTimeMillis()
                )
                val insertedId = repository.insertSchoolRegistration(pilotReg)
                val saved = pilotReg.copy(id = insertedId)
                PocketBaseConfig.markSchoolRegistrationPendingUpload(getApplication(), saved.id)
                _currentUsername.value = lockedUsername
                _sessionLoginCredentialHint.value = null
                _savedLoginAccounts.value = SavedLoginAccountsStore.updatePasswordIfSaved(
                    getApplication(),
                    lockedUsername,
                    cleanPass
                )
                if (!isUnitTestEnvironment()) {
                    PocketBaseSyncManager.uploadSingleSchoolRegistration(getApplication(), saved)
                }
                onResult(
                    true,
                    if (isEn) {
                        "Admin password updated & synced to Superadmin!"
                    } else {
                        "Password admin berhasil diperbarui & tersinkron ke Superadmin!"
                    }
                )
            } else {
                onResult(
                    false,
                    if (isEn) {
                        "School admin account data not found. Please sync your data first."
                    } else {
                        "Data akun admin sekolah tidak ditemukan. Silakan sinkronkan data terlebih dahulu."
                    }
                )
            }
        }
    }

    fun cleanLegacyPilotData(onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteStudentsBySchool("SRT1-KDR")
            repository.deleteStudentsBySchool("SRT-KED03")
            repository.deleteWaliAccountsBySchool("SRT1-KDR")
            repository.deleteWaliAccountsBySchool("SRT-KED03")
            onComplete()
        }
    }

    fun logout() {
        val prevRole = _currentUserRole.value
        val prevStudentId = _currentParentStudentId.value
        val prevSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        val prevUsername = _currentUsername.value.orEmpty()
        val prevWaliName = _waliName.value
        _currentUserRole.value = UserRole.NOT_LOGGED_IN
        _currentUsername.value = null
        _currentParentStudentId.value = 0L
        _sessionLoginCredentialHint.value = null
        _parentNotifications.value = emptyList()
        _waliNotifications.value = emptyList()
        isParentInitialLoginSyncPending = false
        authPrefs.edit().clear().apply()
        if (prevRole == UserRole.PARENT && prevStudentId > 0L) {
            ParentNotificationCenter.resetBaseline(getApplication(), prevSchool, prevStudentId)
        }
        if (prevRole == UserRole.WALI) {
            WaliNotificationCenter.resetPushBaseline(getApplication(), prevSchool, prevUsername, prevWaliName)
        }
        realtimeClient.stop()
        NotificationHelper.cancelAllNotifications(getApplication())
    }

    fun switchRoleToAdmin() {
        _currentUserRole.value = UserRole.ADMIN
    }

    fun switchRoleToWali() {
        _currentUserRole.value = UserRole.WALI
    }

    // --- Manajemen Akun Wali Asuh (Khusus Administrator) ---

    fun addWaliAccount(
        name: String,
        username: String = "",
        dormitory: String,
        phone: String,
        customPassword: String? = null,
        role: String = WaliAccount.ROLE_WALI,
        onError: (String) -> Unit = {},
        onComplete: (WaliAccount) -> Unit = {}
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            val tenant = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val trimmedRole = role.trim()
            val normalizedRole = when {
                trimmedRole.equals(WaliAccount.ROLE_GURU_NGAJI, ignoreCase = true) -> WaliAccount.ROLE_GURU_NGAJI
                trimmedRole.equals(WaliAccount.ROLE_PETUGAS_KESEHATAN, ignoreCase = true) -> WaliAccount.ROLE_PETUGAS_KESEHATAN
                trimmedRole.equals(WaliAccount.ROLE_WALI_ANAK_ADMIN, ignoreCase = true) -> WaliAccount.ROLE_WALI_ANAK_ADMIN
                trimmedRole.equals(WaliAccount.ROLE_WALI_ANAK_ADMIN_PIN, ignoreCase = true) -> WaliAccount.ROLE_WALI_ANAK_ADMIN_PIN
                else -> WaliAccount.ROLE_WALI
            }
            if (normalizedRole == WaliAccount.ROLE_WALI_ANAK_ADMIN_PIN) {
                val existingPinAdmins = repository.getWaliAccountsBySchoolList(tenant)
                    .count { it.isAnakAdminPenyematan() }
                if (existingPinAdmins >= WaliAccount.MAX_ANAK_ADMIN_PIN_PER_SCHOOL) {
                    onError(
                        if (isEn) {
                            "Task Pin Sub-Admin quota is full (max ${WaliAccount.MAX_ANAK_ADMIN_PIN_PER_SCHOOL} per school). Unpin one first."
                        } else {
                            "Kuota Anak Admin Penyematan penuh (maksimal ${WaliAccount.MAX_ANAK_ADMIN_PIN_PER_SCHOOL} Wali Asuh per sekolah). Cabut salah satu terlebih dahulu."
                        }
                    )
                    return@launch
                }
            }

            val password = if (!customPassword.isNullOrBlank()) {
                customPassword.trim()
            } else {
                PasswordGenerator.generateRandomPassword()
            }

            val finalUsername = username.trim().ifBlank {
                name.trim().lowercase().replace(" ", "").filter { it.isLetterOrDigit() }.ifBlank { "wali${System.currentTimeMillis() % 1000}" }
            }

            val newAccount = WaliAccount(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                name = name.trim(),
                username = finalUsername,
                password = password,
                dormitory = dormitory.ifBlank { "Asrama Putra" },
                phone = phone.trim(),
                schoolId = tenant,
                role = normalizedRole
            )

            val id = repository.insertWaliAccount(newAccount)
            val saved = newAccount.copy(id = id)
            onComplete(saved)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadWaliAccounts(getApplication(), listOf(saved))
            }
        }
    }

    fun resetWaliPassword(account: WaliAccount, onComplete: (String) -> Unit = {}) {
        viewModelScope.launch {
            val newPass = PasswordGenerator.generateRandomPassword()
            val updated = account.copy(password = newPass)
            repository.updateWaliAccount(updated)
            onComplete(newPass)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadWaliAccounts(getApplication(), listOf(updated))
            }
        }
    }

    fun deleteWaliAccount(account: WaliAccount, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteWaliAccount(account)
            onComplete()
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.deleteRemoteWaliAccount(getApplication(), account.id)
            }
        }
    }

    fun updateWaliAccount(
        account: WaliAccount,
        onError: (String) -> Unit = {},
        onComplete: () -> Unit = {}
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            val tenant = account.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val normalizedRole = when {
                account.role.trim().equals(WaliAccount.ROLE_GURU_NGAJI, ignoreCase = true) -> WaliAccount.ROLE_GURU_NGAJI
                account.role.trim().equals(WaliAccount.ROLE_PETUGAS_KESEHATAN, ignoreCase = true) -> WaliAccount.ROLE_PETUGAS_KESEHATAN
                account.role.trim().equals(WaliAccount.ROLE_WALI_ANAK_ADMIN, ignoreCase = true) -> WaliAccount.ROLE_WALI_ANAK_ADMIN
                account.role.trim().equals(WaliAccount.ROLE_WALI_ANAK_ADMIN_PIN, ignoreCase = true) -> WaliAccount.ROLE_WALI_ANAK_ADMIN_PIN
                else -> WaliAccount.ROLE_WALI
            }
            if (normalizedRole == WaliAccount.ROLE_WALI_ANAK_ADMIN_PIN) {
                val otherPinAdmins = repository.getWaliAccountsBySchoolList(tenant)
                    .count { it.isAnakAdminPenyematan() && it.id != account.id }
                if (otherPinAdmins >= WaliAccount.MAX_ANAK_ADMIN_PIN_PER_SCHOOL) {
                    onError(
                        if (isEn) {
                            "Task Pin Sub-Admin quota is full (max ${WaliAccount.MAX_ANAK_ADMIN_PIN_PER_SCHOOL} per school). Unpin another Wali Asuh first."
                        } else {
                            "Kuota Anak Admin Penyematan penuh (maksimal ${WaliAccount.MAX_ANAK_ADMIN_PIN_PER_SCHOOL} Wali Asuh per sekolah). Cabut sematan akun lain dulu."
                        }
                    )
                    return@launch
                }
            }
            val cleaned = account.copy(role = normalizedRole, schoolId = tenant)
            repository.updateWaliAccount(cleaned)
            onComplete()
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadWaliAccounts(getApplication(), listOf(cleaned))
            }
        }
    }

    fun setWaliAnakAdminStatus(
        account: WaliAccount,
        enableAnakAdmin: Boolean,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val targetRole = if (enableAnakAdmin) WaliAccount.ROLE_WALI_ANAK_ADMIN else WaliAccount.ROLE_WALI
        setWaliAnakAdminRole(account, targetRole, onResult)
    }

    fun setWaliAnakAdminRole(
        account: WaliAccount,
        targetRole: String,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            if (account.isSpecialPortalRole()) {
                onResult(
                    false,
                    if (isEn) "Special portal accounts (Mengaji Teacher / Health Officer) cannot be assigned as Schedule Sub-Admin."
                    else "Akun portal khusus (Guru Ngaji / Petugas Kesehatan) tidak dapat disematkan sebagai Anak Admin Jadwal."
                )
                return@launch
            }
            val normalizedTarget = when {
                targetRole.trim().equals(WaliAccount.ROLE_WALI_ANAK_ADMIN, ignoreCase = true) -> WaliAccount.ROLE_WALI_ANAK_ADMIN
                targetRole.trim().equals(WaliAccount.ROLE_WALI_ANAK_ADMIN_PIN, ignoreCase = true) -> WaliAccount.ROLE_WALI_ANAK_ADMIN_PIN
                else -> WaliAccount.ROLE_WALI
            }
            val tenant = account.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val schoolAccounts = repository.getWaliAccountsBySchoolList(tenant)
            if (normalizedTarget == WaliAccount.ROLE_WALI_ANAK_ADMIN_PIN) {
                val otherPin = schoolAccounts.count { it.isAnakAdminPenyematan() && it.id != account.id }
                if (otherPin >= WaliAccount.MAX_ANAK_ADMIN_PIN_PER_SCHOOL) {
                    onResult(
                        false,
                        if (isEn) {
                            "Task Pin Sub-Admin quota reached (${WaliAccount.MAX_ANAK_ADMIN_PIN_PER_SCHOOL}/${WaliAccount.MAX_ANAK_ADMIN_PIN_PER_SCHOOL}). Unpin one first."
                        } else {
                            "Kuota Anak Admin Penyematan penuh (${WaliAccount.MAX_ANAK_ADMIN_PIN_PER_SCHOOL}/${WaliAccount.MAX_ANAK_ADMIN_PIN_PER_SCHOOL}). Cabut salah satu terlebih dahulu."
                        }
                    )
                    return@launch
                }
            }

            val updated = account.copy(role = normalizedTarget)
            repository.updateWaliAccount(updated)
            val refreshed = repository.getWaliAccountsBySchoolList(tenant)
            val totalUtamaNow = refreshed.count { it.isAnakAdminSekolah() }
            val totalPinNow = refreshed.count { it.isAnakAdminPenyematan() }
            val msg = when (normalizedTarget) {
                WaliAccount.ROLE_WALI_ANAK_ADMIN -> if (isEn) {
                    "${account.name} pinned as Main Sub-Admin ($totalUtamaNow active)."
                } else {
                    "Fitur Anak Admin Utama disematkan ke ${account.name} ($totalUtamaNow aktif)."
                }
                WaliAccount.ROLE_WALI_ANAK_ADMIN_PIN -> if (isEn) {
                    "${account.name} pinned as Task Pin Sub-Admin ($totalPinNow/${WaliAccount.MAX_ANAK_ADMIN_PIN_PER_SCHOOL})."
                } else {
                    "Fitur Anak Admin Penyematan disematkan ke ${account.name} ($totalPinNow/${WaliAccount.MAX_ANAK_ADMIN_PIN_PER_SCHOOL})."
                }
                else -> if (isEn) {
                    "Sub-Admin role removed from ${account.name}."
                } else {
                    "Hak Anak Admin untuk ${account.name} dicabut."
                }
            }
            onResult(true, msg)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadWaliAccounts(getApplication(), listOf(updated))
            }
        }
    }

    private suspend fun resolveCurrentWaliAccountForSession(): WaliAccount? {
        val username = _currentUsername.value?.trim().orEmpty()
        var account: WaliAccount? = currentWaliAccount.value
        if (account == null && username.isNotBlank()) {
            account = repository.getWaliAccountByUsername(username)
        }
        if (account == null) {
            val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val all = repository.getWaliAccountsBySchoolList(activeSchool)
                .ifEmpty { repository.getAllWaliAccountsList() }
            account = all.firstOrNull {
                (username.isNotBlank() && it.username.equals(username, ignoreCase = true)) ||
                    it.name.equals(_waliName.value, ignoreCase = true) ||
                    it.username.equals(_waliName.value, ignoreCase = true)
            }
        }
        return account
    }

    private suspend fun propagateWaliNameUpdate(
        oldName: String,
        account: WaliAccount
    ) {
        val newName = account.name.trim()
        if (newName.isBlank() || newName == oldName.trim()) return
        val schoolId = account.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }

        val schoolStudents = repository.getStudentsBySchoolList(schoolId)
        val affectedStudents = schoolStudents.mapNotNull { st ->
            TandemWaliHelper.applyWaliRename(st, oldName, account)
        }
        if (affectedStudents.isNotEmpty()) {
            repository.insertAllStudents(affectedStudents)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadStudents(getApplication(), affectedStudents)
            }
        }

        val links = repository.getParentAccessLinksBySchoolList(schoolId)
        val now = System.currentTimeMillis()
        val affectedLinks = links.mapNotNull { lk ->
            TandemWaliHelper.applyWaliRename(lk, oldName, account, now)
        }
        if (affectedLinks.isNotEmpty()) {
            repository.insertAllParentAccessLinks(affectedLinks)
            if (!isUnitTestEnvironment()) {
                affectedLinks.forEach { PocketBaseSyncManager.uploadSingleParentAccessLink(getApplication(), it) }
            }
        }
    }

    // --- Edit Profil & Ganti Password Mandiri oleh Wali Asuh (Tersinkronisasi ke Admin & Portal Orang Tua) ---
    fun updateWaliSelfProfile(
        newName: String,
        newPhone: String = "",
        newTitlePosition: String = "",
        newEmployeeCode: String = "",
        newBio: String = "",
        newPassword: String? = null,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            if (_currentUsername.value.equals("anaksuperadmin", ignoreCase = true)) {
                onResult(
                    false,
                    if (isEn) {
                        "System account 'anaksuperadmin' credentials cannot be changed from profile."
                    } else {
                        "Kredensial akun khusus 'anaksuperadmin' dikelola sistem dan tidak dapat diubah dari profil."
                    }
                )
                return@launch
            }
            val s = AppLanguageManager.getStrings(getApplication()).nav
            val cleanPass = newPassword?.trim()
            if (!cleanPass.isNullOrEmpty() && cleanPass.length < 6) {
                onResult(false, s.vmPasswordMinError)
                return@launch
            }

            val cleanName = newName.trim().ifBlank { _waliName.value }
            val cleanPhone = newPhone.trim()
            val cleanTitle = newTitlePosition.trim()
            val cleanEmployeeCode = newEmployeeCode.trim()
            val cleanBio = newBio.trim()
            val now = System.currentTimeMillis()

            val account = resolveCurrentWaliAccountForSession()

            if (account != null) {
                val oldName = account.name
                val resolvedPass = if (!cleanPass.isNullOrEmpty()) cleanPass else account.password
                val updated = account.copy(
                    name = cleanName,
                    phone = cleanPhone,
                    titlePosition = cleanTitle,
                    employeeCode = cleanEmployeeCode,
                    bio = cleanBio,
                    password = resolvedPass,
                    profileUpdatedAt = now
                )
                repository.updateWaliAccount(updated)
                _waliName.value = cleanName
                _currentUsername.value = updated.username
                if (!cleanPass.isNullOrEmpty()) {
                    _sessionLoginCredentialHint.value = null
                    _savedLoginAccounts.value = SavedLoginAccountsStore.updatePasswordIfSaved(
                        getApplication(),
                        updated.username,
                        cleanPass,
                        cleanName
                    )
                }
                val savedRole = authPrefs.getString("saved_role", "")
                if (savedRole == "WALI" || savedRole == "GURU_NGAJI" || savedRole == "PETUGAS_KESEHATAN") {
                    authPrefs.edit()
                        .putString("saved_wali_name", cleanName)
                        .putString("saved_username", updated.username)
                        .apply()
                }
                propagateWaliNameUpdate(oldName, updated)
                val successMsg = if (!cleanPass.isNullOrEmpty()) {
                    if (isEn) "Profile & password updated and synced!" else "Profil & kata sandi berhasil diperbarui dan disinkronkan!"
                } else {
                    if (isEn) "Caregiver profile updated & synced to Admin and Parent Portal!" else "Profil pembina berhasil diperbarui & tersinkron ke Admin serta Portal Orang Tua!"
                }
                onResult(true, successMsg)
                if (!isUnitTestEnvironment()) {
                    PocketBaseSyncManager.uploadWaliAccounts(getApplication(), listOf(updated))
                }
            } else {
                val resolvedPass = if (!cleanPass.isNullOrEmpty()) cleanPass else {
                    onResult(false, s.vmPasswordMinError)
                    return@launch
                }
                val defaultSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
                val generatedUser = cleanName.lowercase().replace(" ", "").filter { it.isLetterOrDigit() }.ifBlank { "wali" }
                val newAcc = WaliAccount(
                    id = PocketBaseSyncManager.generateCloudSafeId(),
                    name = cleanName,
                    username = generatedUser,
                    password = resolvedPass,
                    dormitory = "Asrama Putra",
                    phone = cleanPhone,
                    schoolId = defaultSchool,
                    titlePosition = cleanTitle,
                    employeeCode = cleanEmployeeCode,
                    bio = cleanBio,
                    profileUpdatedAt = now
                )
                val insertedId = repository.insertWaliAccount(newAcc)
                _waliName.value = cleanName
                _currentUsername.value = newAcc.username
                _savedLoginAccounts.value = SavedLoginAccountsStore.updatePasswordIfSaved(
                    getApplication(),
                    newAcc.username,
                    resolvedPass,
                    cleanName
                )
                if (authPrefs.getString("saved_role", "") == "WALI") {
                    authPrefs.edit()
                        .putString("saved_wali_name", cleanName)
                        .putString("saved_username", newAcc.username)
                        .apply()
                }
                onResult(true, s.vmPasswordCreatedSuccess)
                if (!isUnitTestEnvironment()) {
                    PocketBaseSyncManager.uploadWaliAccounts(getApplication(), listOf(newAcc.copy(id = insertedId)))
                }
            }
        }
    }

    // --- Ganti Password Mandiri oleh Wali Asuh (Tersinkronisasi ke Admin Sekolah) ---
    fun updateWaliSelfPassword(
        newName: String,
        newPassword: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val existing = resolveCurrentWaliAccountForSession()
            val cleanPass = newPassword.trim()
            val s = AppLanguageManager.getStrings(getApplication()).nav
            if (cleanPass.length < 6) {
                onResult(false, s.vmPasswordMinError)
                return@launch
            }
            updateWaliSelfProfile(
                newName = newName,
                newPhone = existing?.phone.orEmpty(),
                newTitlePosition = existing?.titlePosition.orEmpty(),
                newEmployeeCode = existing?.employeeCode.orEmpty(),
                newBio = existing?.bio.orEmpty(),
                newPassword = cleanPass,
                onResult = onResult
            )
        }
    }

    fun uploadWaliProfilePhoto(
        imageUri: android.net.Uri,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val context = getApplication<Application>()
            val isEn = AppLanguageManager.getStrings(context).isEnglish
            val account = resolveCurrentWaliAccountForSession()
            if (account == null) {
                onResult(
                    false,
                    if (isEn) "Wali account not found for active session." else "Akun Wali Asuh aktif tidak ditemukan."
                )
                return@launch
            }
            _isUploadingWaliPhoto.value = true
            try {
                val resolvedPair: Pair<String, String>? = if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(context)) {
                    val cloudRes = PocketBaseSyncManager.uploadWaliProfilePhotoToCloud(
                        context = context,
                        account = account,
                        imageUri = imageUri
                    )
                    if (cloudRes.isFailure) {
                        val msg = cloudRes.exceptionOrNull()?.message ?: if (isEn) {
                            "Failed to upload caregiver profile photo."
                        } else {
                            "Gagal mengunggah foto profil Wali Asuh."
                        }
                        onResult(false, msg)
                        return@launch
                    }
                    val uploaded = cloudRes.getOrNull()!!
                    uploaded.cdnUrl to uploaded.fallbackUrl
                } else {
                    val bytes = withContext(Dispatchers.IO) {
                        PocketBaseSyncManager.compressStudentPhotoBytes(context, imageUri)
                            ?: runCatching {
                                context.contentResolver.openInputStream(imageUri)?.use { it.readBytes() }
                            }.getOrNull()
                    }
                    if (bytes == null || bytes.isEmpty()) {
                        onResult(
                            false,
                            if (isEn) "Unable to read selected photo." else "Gagal membaca foto yang dipilih."
                        )
                        return@launch
                    }
                    val localPath = withContext(Dispatchers.IO) {
                        PocketBaseSyncManager.saveWaliPhotoLocally(context, account.id, bytes)
                    } ?: imageUri.toString()
                    localPath to localPath
                }

                if (resolvedPair == null) {
                    onResult(false, if (isEn) "Failed to save photo." else "Gagal menyimpan foto.")
                    return@launch
                }
                val (primaryUrl, fallbackUrl) = resolvedPair
                val updated = account.copy(
                    photoUrl = primaryUrl,
                    photoFallbackUrl = fallbackUrl,
                    profileUpdatedAt = System.currentTimeMillis()
                )
                repository.updateWaliAccount(updated)
                if (!isUnitTestEnvironment()) {
                    PocketBaseSyncManager.uploadWaliAccounts(context, listOf(updated))
                }
                onResult(
                    true,
                    if (isEn) {
                        "Caregiver photo updated & synced to Admin and Parent Portal!"
                    } else {
                        "Foto profil berhasil diunggah & tampil di Portal Orang Tua!"
                    }
                )
            } finally {
                _isUploadingWaliPhoto.value = false
            }
        }
    }

    fun removeWaliProfilePhoto(
        targetAccount: WaliAccount? = null,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            val context = getApplication<Application>()
            val isEn = AppLanguageManager.getStrings(context).isEnglish
            val account = targetAccount ?: resolveCurrentWaliAccountForSession()
            if (account == null) {
                onResult(false, if (isEn) "Wali account not found." else "Akun Wali Asuh tidak ditemukan.")
                return@launch
            }
            val updated = account.copy(
                photoUrl = "",
                photoFallbackUrl = "",
                profileUpdatedAt = System.currentTimeMillis()
            )
            repository.updateWaliAccount(updated)
            withContext(Dispatchers.IO) {
                PocketBaseSyncManager.clearLocalWaliPhotos(context, updated.id)
            }
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadWaliAccounts(context, listOf(updated))
            }
            onResult(
                true,
                if (isEn) "Profile photo removed." else "Foto profil berhasil dihapus."
            )
        }
    }

    /**
     * Hapus akun pribadi Wali Asuh yang sedang login (lokal Room + PocketBase).
     * Data siswa & catatan sekolah tetap aman terjaga untuk Admin & Wali lain.
     */
    fun deleteCurrentWaliAccount(
        passwordConfirmation: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            if (_currentUsername.value.equals("anaksuperadmin", ignoreCase = true)) {
                onResult(
                    false,
                    if (isEn) {
                        "System account 'anaksuperadmin' cannot be deleted."
                    } else {
                        "Akun khusus 'anaksuperadmin' tidak dapat dihapus."
                    }
                )
                return@launch
            }
            val s = AppLanguageManager.getStrings(getApplication()).nav
            val cleanPass = passwordConfirmation.trim()
            if (cleanPass.isBlank()) {
                onResult(false, s.vmDeletePassRequired)
                return@launch
            }

            val username = _currentUsername.value?.trim().orEmpty()
            var account: WaliAccount? = currentWaliAccount.value
            if (account == null && username.isNotBlank()) {
                account = repository.getWaliAccountByUsername(username)
            }
            if (account == null) {
                val all = repository.getAllWaliAccountsList()
                account = all.firstOrNull {
                    (username.isNotBlank() && it.username.equals(username, ignoreCase = true)) ||
                        it.name.equals(_waliName.value, ignoreCase = true) ||
                        it.username.equals(_waliName.value, ignoreCase = true)
                }
            }

            if (account != null) {
                if (account.password.trim() != cleanPass) {
                    onResult(false, s.vmDeletePassMismatch)
                    return@launch
                }
                val targetSchool = account.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
                val targetUser = account.username.ifBlank { username }
                if (targetUser.isNotBlank()) {
                    repository.deleteBibleBookmarksByOwner(targetSchool, targetUser)
                    repository.deleteBibleNotesByOwner(targetSchool, targetUser)
                    if (!isUnitTestEnvironment()) {
                        PocketBaseSyncManager.deleteRemoteBibleDataByOwner(getApplication(), targetSchool, targetUser)
                    }
                }
                repository.deleteWaliAccount(account)
                if (!isUnitTestEnvironment()) {
                    PocketBaseSyncManager.deleteRemoteWaliAccount(getApplication(), account.id)
                }
            }

            _waliName.value = "Wali Asuh"
            logout()
            onResult(true, s.vmDeleteSuccess)
        }
    }

    /**
     * Hapus akun Admin Sekolah & seluruh data tenant sekolah yang sedang aktif (lokal Room + PocketBase).
     */
    fun deleteCurrentSchoolAdminAccount(
        passwordConfirmation: String,
        onResult: (Boolean, String) -> Unit
    ) {
        viewModelScope.launch {
            val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
            val cleanPass = passwordConfirmation.trim()
            if (cleanPass.isBlank()) {
                onResult(
                    false,
                    if (isEn) {
                        "Enter the School Admin password to confirm."
                    } else {
                        "Masukkan password Admin Sekolah untuk konfirmasi."
                    }
                )
                return@launch
            }

            val activeUsername = _currentUsername.value?.trim().orEmpty()
            val activeTenantCode = _schoolProfile.value.tenantCode.trim().ifBlank { "SRT1-KDR" }

            val allRegistrations = repository.getAllSchoolRegistrationsList()
            val existingReg = when {
                activeUsername.isNotBlank() -> {
                    repository.getSchoolByAdminUsername(activeUsername)
                        ?: allRegistrations.firstOrNull {
                            it.generatedAdminUsername.equals(activeUsername, ignoreCase = true)
                        }
                }
                else -> null
            } ?: repository.getSchoolByCode(activeTenantCode)
                ?: allRegistrations.firstOrNull {
                    it.generatedSchoolCode.equals(activeTenantCode, ignoreCase = true)
                }

            val isPilotAdmin = activeUsername.equals("ekowahyudiadmin", ignoreCase = true) ||
                activeTenantCode.equals("SRT1-KDR", ignoreCase = true)

            if (existingReg == null && !isPilotAdmin) {
                onResult(
                    false,
                    if (isEn) "School admin account data not found." else "Data akun admin sekolah tidak ditemukan."
                )
                return@launch
            }

            val expectedPassword = existingReg?.generatedAdminPassword?.takeIf { it.isNotBlank() }
                ?: if (isPilotAdmin) "Woyowoyo12@" else ""

            if (expectedPassword.isNotBlank() && cleanPass != expectedPassword) {
                onResult(
                    false,
                    if (isEn) {
                        "Incorrect School Admin password. Account deletion cancelled."
                    } else {
                        "Password Admin Sekolah salah. Penghapusan akun dibatalkan."
                    }
                )
                return@launch
            }

            val targetSchoolId = existingReg?.generatedSchoolCode?.takeIf { it.isNotBlank() }
                ?: activeTenantCode

            // 1. Bersihkan seluruh data sekolah di Room lokal (students cascade ke medical_records)
            if (targetSchoolId.isNotBlank()) {
                repository.deleteKonselingLogsBySchool(targetSchoolId)
                repository.deleteKonselingRecordsBySchool(targetSchoolId)
                repository.deleteTabunganLogsBySchool(targetSchoolId)
                repository.deleteTabunganTransactionsBySchool(targetSchoolId)
                repository.deleteDeletionLogsBySchool(targetSchoolId)
                repository.deleteParentExpectationsBySchool(targetSchoolId)
                repository.deleteParentMessagesBySchool(targetSchoolId)
                repository.deleteParentAccessLinksBySchool(targetSchoolId)
                repository.deleteFastingRecordsBySchool(targetSchoolId)
                repository.deleteFastingSessionsBySchool(targetSchoolId)
                repository.deleteVisitSessionSwapsBySchool(targetSchoolId)
                repository.deleteVisitConfirmationsBySchool(targetSchoolId)
                repository.deleteVisitRecordsBySchool(targetSchoolId)
                repository.deleteVisitSessionsBySchool(targetSchoolId)
                repository.deleteMengajiRecordsBySchool(targetSchoolId)
                repository.deleteHaidRecordsBySchool(targetSchoolId)
                repository.deleteChristianWorshipRecordsBySchool(targetSchoolId)
                repository.deleteHinduWorshipRecordsBySchool(targetSchoolId)
                repository.deleteBibleBookmarksBySchool(targetSchoolId)
                repository.deleteBibleNotesBySchool(targetSchoolId)
                repository.deleteShiftMessagesBySchool(targetSchoolId)
                repository.deleteSharedJournalNotesBySchool(targetSchoolId)
                repository.deleteShiftHandoversBySchool(targetSchoolId)
                repository.deleteSchoolCalendarNotesBySchool(targetSchoolId)
                repository.deleteStudentsBySchool(targetSchoolId)
                repository.deleteWaliAccountsBySchool(targetSchoolId)
            }

            // 2. Bersihkan seluruh data sekolah + registrasi akun admin di PocketBase
            if (existingReg != null) {
                PocketBaseConfig.markSchoolRegistrationDeleted(getApplication(), existingReg)
            }
            if (!isUnitTestEnvironment()) {
                if (targetSchoolId.isNotBlank()) {
                    PocketBaseSyncManager.deleteAllSchoolData(getApplication(), targetSchoolId)
                }
                if (existingReg != null) {
                    PocketBaseSyncManager.deleteRemoteSchoolRegistration(getApplication(), existingReg)
                }
            }

            // 3. Hapus entri pendaftaran sekolah dari Room lokal
            if (targetSchoolId.isNotBlank()) {
                repository.deleteSchoolRegistrationsByCode(targetSchoolId)
            }
            if (existingReg != null) {
                repository.deleteSchoolRegistration(existingReg)
            }

            // 4. Reset preferensi profil sekolah & sesi login
            schoolPrefs.edit().clear().apply()
            _schoolProfile.value = SchoolProfile()
            _waliName.value = "Wali Asuh"
            logout()
            onResult(
                true,
                if (isEn) {
                    "School Admin account and all school data permanently deleted."
                } else {
                    "Akun Admin Sekolah dan seluruh data sekolah berhasil dihapus permanen."
                }
            )
        }
    }

    // --- Layanan Pesan Shift Berikutnya (Handover Jaga Asrama) ---

    fun addShiftMessage(
        title: String,
        followUpDate: Long,
        shift: String,
        targetWali: String,
        content: String,
        priority: String,
        photoUris: List<Uri> = emptyList(),
        onComplete: (ShiftMessage) -> Unit = {}
    ) {
        viewModelScope.launch {
            val tenant = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val safeId = PocketBaseSyncManager.generateCloudSafeId()
            val now = System.currentTimeMillis()
            val cleanUris = photoUris.take(com.example.data.model.ShiftMessagePhotoHelper.MAX_PHOTOS)
            val savedFiles = if (cleanUris.isNotEmpty() && !isUnitTestEnvironment()) {
                cleanUris.mapIndexedNotNull { idx, uri ->
                    com.example.util.ShiftMessageMediaHelper.compressAndSavePhoto(
                        context = getApplication(),
                        sourceUri = uri,
                        idHint = safeId,
                        indexHint = idx
                    )
                }
            } else {
                emptyList()
            }
            val encodedLocalPaths = com.example.data.model.ShiftMessagePhotoHelper.encodePhotoValues(
                savedFiles.map { it.absolutePath }
            )
            val hasPhotos = savedFiles.isNotEmpty()
            val newMsg = ShiftMessage(
                id = safeId,
                title = title.trim(),
                followUpDate = followUpDate,
                shift = shift.trim().ifBlank { "Semua Shift" },
                targetWali = targetWali.trim().ifBlank { "Semua Wali Asuh" },
                messageContent = content.trim(),
                priority = priority.uppercase().ifBlank { "BIASA" },
                senderName = _waliName.value,
                createdAt = now,
                isCompleted = false,
                schoolId = tenant,
                localPhotoPath = encodedLocalPaths,
                photoUploadedAt = if (hasPhotos) now else null,
                photoExpiresAt = if (hasPhotos) {
                    com.example.data.model.ShiftMessagePhotoHelper.computeExpiresAt(now)
                } else null
            )
            val newId = repository.insertShiftMessage(newMsg)
            val saved = newMsg.copy(id = newId)
            onComplete(saved)
            if (!isUnitTestEnvironment()) {
                if (savedFiles.isNotEmpty()) {
                    PocketBaseSyncManager.uploadShiftMessageWithPhotos(getApplication(), saved, savedFiles)
                        .onSuccess { synced ->
                            if (synced.photoUrl.isNotBlank() || synced.pbFilename.isNotBlank()) {
                                repository.updateShiftMessage(synced.copy(localPhotoPath = saved.localPhotoPath))
                            }
                        }
                } else {
                    PocketBaseSyncManager.uploadSingleShiftMessage(getApplication(), saved)
                }
            }
        }
    }

    fun toggleShiftMessageCompleted(message: ShiftMessage, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            val newStatus = !message.isCompleted
            val completedBy = if (newStatus) _waliName.value else ""
            val completedAt = System.currentTimeMillis()
            repository.updateShiftMessageCompleted(message.id, newStatus, completedBy, completedAt)
            onComplete()
            if (!isUnitTestEnvironment()) {
                repository.getShiftMessageById(message.id)?.let { updated ->
                    PocketBaseSyncManager.uploadSingleShiftMessage(getApplication(), updated)
                }
            }
        }
    }

    fun deleteShiftMessage(message: ShiftMessage, onComplete: () -> Unit = {}) {
        viewModelScope.launch {
            com.example.util.ShiftMessageMediaHelper.deleteLocalPhotoFiles(message.localPhotoPath)
            repository.deleteShiftMessage(message)
            onComplete()
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.deleteRemoteShiftMessage(getApplication(), message.id)
            }
        }
    }

    // --- Channel Info-Info Penting (Global Lintas Semua Sekolah) ---

    val infoPentingPosts: StateFlow<List<InfoPentingPost>> = repository.allInfoPentingPosts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val infoPentingReactions: StateFlow<List<InfoPentingReaction>> = repository.allInfoPentingReactions
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val infoPentingComments: StateFlow<List<InfoPentingComment>> = repository.allInfoPentingComments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadInfoPentingCount: StateFlow<Int> = combine(
        infoPentingPosts,
        _lastInfoPentingReadAt
    ) { posts, lastReadAt ->
        InfoPentingHelper.countUnreadPosts(posts, lastReadAt)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, 0)

    private val _isPublishingInfoPenting = MutableStateFlow(false)
    val isPublishingInfoPenting: StateFlow<Boolean> = _isPublishingInfoPenting.asStateFlow()

    fun currentInfoPentingUserKey(): String {
        val profile = _schoolProfile.value
        val schoolId = profile.tenantCode.ifBlank { "SRT1-KDR" }
        val role = _currentUserRole.value
        val fallbackName = when (role) {
            UserRole.ADMIN -> profile.adminName.ifBlank { "Admin Sekolah" }
            UserRole.SUPERADMIN -> "Superadmin Pusat"
            else -> _waliName.value
        }
        return InfoPentingHelper.buildUserKey(
            schoolId = schoolId,
            username = _currentUsername.value,
            fallbackName = fallbackName,
            roleTag = role.name
        )
    }

    fun markInfoPentingRead() {
        val latestCreated = infoPentingPosts.value.maxOfOrNull { it.createdAt } ?: System.currentTimeMillis()
        val markAt = maxOf(System.currentTimeMillis(), latestCreated)
        _lastInfoPentingReadAt.value = markAt
        notifPrefs.edit().putLong("info_penting_last_read_at", markAt).apply()
    }

    fun syncInfoPentingChannelNow() {
        if (isUnitTestEnvironment()) return
        viewModelScope.launch {
            PocketBaseSyncManager.syncInfoPentingChannelQuietly(getApplication(), repository)
        }
    }

    fun publishInfoPentingPost(
        title: String,
        content: String,
        category: String,
        mediaType: String,
        selectedMediaUri: Uri? = null,
        mediaName: String = "",
        externalLink: String = "",
        isPinned: Boolean = false,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        if (!isAnakSuperAdmin.value) {
            onResult(
                false,
                if (isEn) "Only anaksuperadmin can publish to Important Info Channel."
                else "Hanya anaksuperadmin yang diizinkan memposting di Info-Info Penting."
            )
            return
        }
        val cleanTitle = title.trim()
        val cleanContent = content.trim()
        val cleanLink = InfoPentingHelper.normalizeExternalLink(externalLink)
        if (cleanTitle.isBlank() && cleanContent.isBlank() && selectedMediaUri == null && cleanLink.isBlank()) {
            onResult(
                false,
                if (isEn) "Please write a message or attach media/link first."
                else "Isi pesan atau lampirkan foto/video/dokumen/tautan terlebih dahulu."
            )
            return
        }

        viewModelScope.launch {
            _isPublishingInfoPenting.value = true
            try {
                val now = System.currentTimeMillis()
                val newPostId = PocketBaseSyncManager.generateCloudSafeId()
                var resolvedMediaType = mediaType.uppercase().ifBlank { InfoPentingHelper.MEDIA_NONE }
                var resolvedPrimaryUrl = ""
                var resolvedFallbackUrl = ""
                var pbRecId = ""
                var pbColId = ""
                var pbFilename = ""
                var resolvedMediaName = mediaName.trim()
                var resolvedSize = 0L

                if (selectedMediaUri != null) {
                    if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                        val uploadRes = PocketBaseSyncManager.uploadInfoPentingMediaToCloud(
                            context = getApplication(),
                            mediaUri = selectedMediaUri,
                            postId = newPostId,
                            title = cleanTitle.ifBlank { cleanContent.take(60) },
                            preferredMediaType = resolvedMediaType
                        )
                        if (uploadRes.isSuccess) {
                            val uploaded = uploadRes.getOrThrow()
                            pbRecId = uploaded.pbRecordId
                            pbColId = uploaded.pbCollectionId
                            pbFilename = uploaded.pbFilename
                            resolvedPrimaryUrl = uploaded.cdnUrl
                            resolvedFallbackUrl = uploaded.fallbackApiFileUrl
                            resolvedMediaType = uploaded.mediaType
                            resolvedMediaName = uploaded.fileName.ifBlank { resolvedMediaName }
                            resolvedSize = uploaded.fileSizeBytes
                        } else {
                            val errMsg = uploadRes.exceptionOrNull()?.message
                                ?: if (isEn) "Media upload failed." else "Gagal mengunggah lampiran ke server."
                            onResult(false, errMsg)
                            return@launch
                        }
                    } else {
                        resolvedPrimaryUrl = selectedMediaUri.toString()
                        resolvedMediaType = InfoPentingHelper.inferMediaType(
                            listOf(resolvedPrimaryUrl, resolvedMediaName),
                            explicitType = resolvedMediaType
                        )
                    }
                } else if (cleanLink.isNotBlank() && resolvedMediaType == InfoPentingHelper.MEDIA_NONE) {
                    resolvedMediaType = InfoPentingHelper.MEDIA_LINK
                }

                val post = InfoPentingPost(
                    id = newPostId,
                    schoolId = InfoPentingHelper.GLOBAL_SCHOOL_ID,
                    title = cleanTitle,
                    content = cleanContent,
                    category = category.uppercase().ifBlank { InfoPentingHelper.CATEGORY_PENGUMUMAN },
                    mediaType = resolvedMediaType,
                    mediaUrl = resolvedPrimaryUrl,
                    fallbackMediaUrl = resolvedFallbackUrl,
                    pbRecordId = pbRecId,
                    pbCollectionId = pbColId,
                    pbFilename = pbFilename,
                    mediaName = resolvedMediaName,
                    mediaSizeBytes = resolvedSize,
                    externalLink = cleanLink,
                    authorDisplayName = InfoPentingHelper.PUBLIC_AUTHOR_NAME,
                    authorSchoolName = "",
                    isPinned = isPinned,
                    isDeleted = false,
                    createdAt = now,
                    updatedAt = now
                )
                repository.insertInfoPentingPost(post)
                if (!isUnitTestEnvironment()) {
                    PocketBaseSyncManager.uploadSingleInfoPentingPost(getApplication(), post)
                }
                onResult(
                    true,
                    if (isEn) "Important info posted globally as Superadmin!"
                    else "Info Penting berhasil diposting ke seluruh sekolah sebagai Superadmin!"
                )
            } catch (e: Exception) {
                onResult(
                    false,
                    e.message ?: if (isEn) "Failed to publish post." else "Gagal memposting info."
                )
            } finally {
                _isPublishingInfoPenting.value = false
            }
        }
    }

    fun togglePinInfoPentingPost(post: InfoPentingPost, onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        if (!isAnakSuperAdmin.value) {
            onResult(false, if (isEn) "Not authorized." else "Hanya anaksuperadmin yang dapat menyematkan info.")
            return
        }
        viewModelScope.launch {
            val updated = post.copy(
                isPinned = !post.isPinned,
                updatedAt = System.currentTimeMillis()
            )
            repository.updateInfoPentingPost(updated)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleInfoPentingPost(getApplication(), updated)
            }
            onResult(
                true,
                if (updated.isPinned) {
                    if (isEn) "Post pinned to top." else "Postingan disematkan di paling atas."
                } else {
                    if (isEn) "Post unpinned." else "Sematkan postingan dilepas."
                }
            )
        }
    }

    fun deleteInfoPentingPost(post: InfoPentingPost, onResult: (Boolean, String) -> Unit = { _, _ -> }) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        if (!InfoPentingHelper.canDeletePost(post, isAnakSuperAdmin.value)) {
            onResult(false, if (isEn) "Only anaksuperadmin can delete channel posts." else "Hanya anaksuperadmin yang dapat menghapus postingan saluran.")
            return
        }
        viewModelScope.launch {
            val deletedPost = post.copy(
                isDeleted = true,
                updatedAt = System.currentTimeMillis()
            )
            repository.updateInfoPentingPost(deletedPost)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleInfoPentingPost(getApplication(), deletedPost)
            }
            onResult(true, if (isEn) "Post deleted." else "Postingan dihapus.")
        }
    }

    fun toggleInfoPentingReaction(post: InfoPentingPost, targetType: String) {
        val normalizedTarget = targetType.trim().uppercase()
        if (normalizedTarget != InfoPentingHelper.REACTION_LIKE &&
            normalizedTarget != InfoPentingHelper.REACTION_DISLIKE
        ) return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val userKey = currentInfoPentingUserKey()
            val profile = _schoolProfile.value
            val existing = repository.getInfoPentingReactionByPostAndUser(post.id, userKey)
            val nextReactionType = if (existing?.reactionType.equals(normalizedTarget, ignoreCase = true)) {
                InfoPentingHelper.REACTION_NONE
            } else {
                normalizedTarget
            }
            val reactionId = existing?.id ?: PocketBaseIdCodec.stablePositiveHash("info_react:${post.id}:$userKey")
            val displayUserName = InfoPentingHelper.resolveCommentAuthorDisplay(
                rawAuthorName = when (_currentUserRole.value) {
                    UserRole.ADMIN -> profile.adminName.ifBlank { "Admin Sekolah" }
                    UserRole.SUPERADMIN -> "Superadmin"
                    else -> _waliName.value
                },
                username = _currentUsername.value
            )
            val updated = InfoPentingReaction(
                id = reactionId,
                schoolId = InfoPentingHelper.GLOBAL_SCHOOL_ID,
                postId = post.id,
                userKey = userKey,
                userName = displayUserName,
                userSchoolId = profile.tenantCode.ifBlank { "SRT1-KDR" },
                reactionType = nextReactionType,
                createdAt = existing?.createdAt ?: now,
                updatedAt = now
            )
            repository.insertInfoPentingReaction(updated)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleInfoPentingReaction(getApplication(), updated)
            }
        }
    }

    fun addInfoPentingComment(
        post: InfoPentingPost,
        content: String,
        replyToComment: InfoPentingComment? = null,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        val cleanContent = content.trim()
        if (cleanContent.isBlank()) {
            onResult(false, if (isEn) "Comment cannot be empty." else "Komentar tidak boleh kosong.")
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val profile = _schoolProfile.value
            val schoolId = profile.tenantCode.ifBlank { "SRT1-KDR" }
            val schoolLabel = if (isAnakSuperAdmin.value) {
                ""
            } else {
                profile.shortName.ifBlank { profile.schoolName }.ifBlank { schoolId }
            }
            val authorDisplay = InfoPentingHelper.resolveCommentAuthorDisplay(
                rawAuthorName = when (_currentUserRole.value) {
                    UserRole.ADMIN -> profile.adminName.ifBlank { "Admin Sekolah" }
                    UserRole.SUPERADMIN -> "Superadmin"
                    else -> _waliName.value
                },
                username = _currentUsername.value
            )
            val comment = InfoPentingComment(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                schoolId = InfoPentingHelper.GLOBAL_SCHOOL_ID,
                postId = post.id,
                parentCommentId = replyToComment?.id ?: 0L,
                replyToAuthorName = replyToComment?.authorName.orEmpty(),
                authorKey = currentInfoPentingUserKey(),
                authorName = authorDisplay,
                authorSchoolId = schoolId,
                authorSchoolName = schoolLabel,
                content = cleanContent,
                isDeleted = false,
                createdAt = now,
                updatedAt = now
            )
            repository.insertInfoPentingComment(comment)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleInfoPentingComment(getApplication(), comment)
            }
            onResult(true, if (isEn) "Comment sent!" else "Komentar terkirim!")
        }
    }

    fun deleteOwnInfoPentingComment(
        comment: InfoPentingComment,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        val currentKey = currentInfoPentingUserKey()
        if (!InfoPentingHelper.canDeleteComment(comment, currentKey)) {
            onResult(false, if (isEn) "You can only delete your own comments." else "Anda hanya dapat menghapus komentar Anda sendiri.")
            return
        }
        viewModelScope.launch {
            val deleted = comment.copy(
                isDeleted = true,
                updatedAt = System.currentTimeMillis()
            )
            repository.updateInfoPentingComment(deleted)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.uploadSingleInfoPentingComment(getApplication(), deleted)
            }
            onResult(true, if (isEn) "Comment deleted." else "Komentar dihapus.")
        }
    }

    // --- Galeri Wali Asuh (Relay PocketBase + Cloudflare R2 Sementara -> Galeri HP Orang Tua) ---

    private val galleryPrefs = application.getSharedPreferences("waliasuh_gallery_prefs", Context.MODE_PRIVATE)
    private val _parentGalleryAutoSaveEnabled = MutableStateFlow(
        galleryPrefs.getBoolean("parent_auto_save_gallery", true)
    )
    val parentGalleryAutoSaveEnabled: StateFlow<Boolean> = _parentGalleryAutoSaveEnabled.asStateFlow()

    fun setParentGalleryAutoSaveEnabled(enabled: Boolean) {
        _parentGalleryAutoSaveEnabled.value = enabled
        galleryPrefs.edit().putBoolean("parent_auto_save_gallery", enabled).apply()
    }

    private val _isPublishingGalleryPost = MutableStateFlow(false)
    val isPublishingGalleryPost: StateFlow<Boolean> = _isPublishingGalleryPost.asStateFlow()

    private val _galleryUploadProgress = MutableStateFlow<Pair<Int, Int>?>(null)
    val galleryUploadProgress: StateFlow<Pair<Int, Int>?> = _galleryUploadProgress.asStateFlow()

    private val _isSavingGalleryMedia = MutableStateFlow(false)
    val isSavingGalleryMedia: StateFlow<Boolean> = _isSavingGalleryMedia.asStateFlow()

    val waliGalleryPosts: StateFlow<List<WaliGalleryPost>> = combine(
        repository.allWaliGalleryPosts,
        _schoolProfile,
        _currentUserRole
    ) { posts, profile, role ->
        val active = posts.filter { !it.isDeleted }
        if (role == UserRole.SUPERADMIN) {
            active
        } else {
            val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
            active.filter { it.schoolId.equals(tenant, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val waliGalleryLocalSaves: StateFlow<List<WaliGalleryLocalSave>> =
        repository.allWaliGalleryLocalSaves
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun syncWaliGalleryOnlineQuietly() {
        if (isUnitTestEnvironment()) return
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            PocketBaseSyncManager.syncWaliGalleryOnlineQuietly(getApplication(), activeSchool, repository)
        }
    }

    fun publishWaliGalleryPost(
        imageUri: Uri,
        caption: String,
        activityTag: String = WaliGalleryHelper.TAG_KEGIATAN,
        targetScope: String = WaliGalleryHelper.SCOPE_ALL_MY_STUDENTS,
        selectedStudentIds: Set<Long> = emptySet(),
        retentionDays: Int = WaliGalleryHelper.DEFAULT_RETENTION_DAYS,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        publishWaliGalleryPosts(
            imageUris = listOf(imageUri),
            caption = caption,
            activityTag = activityTag,
            targetScope = targetScope,
            selectedStudentIds = selectedStudentIds,
            retentionDays = retentionDays,
            onResult = onResult
        )
    }

    fun publishWaliGalleryPosts(
        imageUris: List<Uri>,
        caption: String,
        activityTag: String = WaliGalleryHelper.TAG_KEGIATAN,
        targetScope: String = WaliGalleryHelper.SCOPE_ALL_MY_STUDENTS,
        selectedStudentIds: Set<Long> = emptySet(),
        retentionDays: Int = WaliGalleryHelper.DEFAULT_RETENTION_DAYS,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        val cleanUris = imageUris.distinct().take(WaliGalleryHelper.MAX_BATCH_PHOTOS)
        if (cleanUris.isEmpty()) {
            onResult(
                false,
                if (isEn) "Select at least 1 photo first." else "Pilih minimal 1 foto terlebih dahulu."
            )
            return
        }

        val cleanScope = if (targetScope.equals(WaliGalleryHelper.SCOPE_SPECIFIC_STUDENTS, ignoreCase = true)) {
            WaliGalleryHelper.SCOPE_SPECIFIC_STUDENTS
        } else {
            WaliGalleryHelper.SCOPE_ALL_MY_STUDENTS
        }
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        val currentUsername = _currentUsername.value?.trim().orEmpty()
        val currentWaliName = when (_currentUserRole.value) {
            UserRole.ADMIN -> _schoolProfile.value.adminName.ifBlank { "Admin Sekolah" }
            UserRole.SUPERADMIN -> "Superadmin"
            else -> _waliName.value.trim().ifBlank { "Wali Asuh" }
        }

        val myStudents = students.value.filter { isStudentClaimedByCurrentWali(it) }
        val targetIds = if (cleanScope == WaliGalleryHelper.SCOPE_SPECIFIC_STUDENTS) {
            selectedStudentIds.filter { it > 0L }.toSet()
        } else {
            myStudents.map { it.id }.filter { it > 0L }.toSet()
        }

        if (cleanScope == WaliGalleryHelper.SCOPE_SPECIFIC_STUDENTS && targetIds.isEmpty()) {
            onResult(
                false,
                if (isEn) "Select at least 1 foster student first." else "Pilih minimal 1 siswa terlebih dahulu."
            )
            return
        }

        val linksByStudent = parentAccessLinks.value
            .filter { it.schoolId.equals(activeSchool, ignoreCase = true) }
            .associateBy { it.studentId }
        val activeParentRecipients = targetIds.count { sid -> linksByStudent.containsKey(sid) }
        val expectedRecipients = if (activeParentRecipients > 0) activeParentRecipients else targetIds.size

        viewModelScope.launch {
            _isPublishingGalleryPost.value = true
            _galleryUploadProgress.value = 1 to cleanUris.size
            try {
                val baseNow = System.currentTimeMillis()
                val safeDays = retentionDays.coerceIn(1, 90)
                val cleanCaption = caption.trim()
                val cleanTag = activityTag.trim().uppercase().ifBlank { WaliGalleryHelper.TAG_KEGIATAN }
                val targetCsv = WaliGalleryHelper.formatIdCsv(targetIds)

                var successCount = 0
                var lastError: String? = null

                cleanUris.forEachIndexed { index, uri ->
                    _galleryUploadProgress.value = (index + 1) to cleanUris.size
                    val itemNow = baseNow + index
                    val postId = PocketBaseSyncManager.generateCloudSafeId()
                    val draftPost = WaliGalleryPost(
                        id = postId,
                        schoolId = activeSchool,
                        waliUsername = currentUsername,
                        waliName = currentWaliName,
                        caption = cleanCaption,
                        activityTag = cleanTag,
                        targetScope = cleanScope,
                        targetStudentIdsCsv = targetCsv,
                        retentionDays = safeDays,
                        expiresAt = itemNow + safeDays * WaliGalleryHelper.DAY_MILLIS,
                        expectedRecipientCount = expectedRecipients,
                        downloadedByCsv = "",
                        isMediaPurgedFromServer = false,
                        isDeleted = false,
                        createdAt = itemNow,
                        updatedAt = itemNow
                    )

                    val finalPost = if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                        val uploadRes = PocketBaseSyncManager.uploadWaliGalleryPostWithPhoto(
                            context = getApplication(),
                            draftPost = draftPost,
                            imageUri = uri
                        )
                        if (uploadRes.isFailure) {
                            lastError = uploadRes.exceptionOrNull()?.message
                            return@forEachIndexed
                        }
                        uploadRes.getOrThrow()
                    } else {
                        draftPost.copy(
                            photoUrl = uri.toString(),
                            pbRecordId = PocketBaseIdCodec.toPbId(postId),
                            pbCollectionId = "wali_gallery_posts"
                        )
                    }

                    repository.insertWaliGalleryPost(finalPost)
                    successCount++
                }

                when {
                    successCount == cleanUris.size -> {
                        val msg = if (cleanUris.size == 1) {
                            if (isEn) {
                                "Photo posted! Parents with matching foster caregiver can auto-save it to their phone gallery."
                            } else {
                                "Foto berhasil diposting ke Galeri Wali Asuh! Orang tua terkait akan langsung menerimanya."
                            }
                        } else {
                            if (isEn) {
                                "$successCount photos posted! Parents with matching foster caregiver can auto-save them."
                            } else {
                                "$successCount foto berhasil diposting ke Galeri Wali Asuh! Orang tua terkait akan langsung menerimanya."
                            }
                        }
                        onResult(true, msg)
                    }
                    successCount > 0 -> {
                        val failedCount = cleanUris.size - successCount
                        val msg = if (isEn) {
                            "$successCount of ${cleanUris.size} photos posted ($failedCount failed)."
                        } else {
                            "$successCount dari ${cleanUris.size} foto berhasil diposting ($failedCount gagal)."
                        }
                        onResult(true, msg)
                    }
                    else -> {
                        onResult(
                            false,
                            lastError ?: if (isEn) "Failed to upload photo." else "Gagal mengunggah foto ke server."
                        )
                    }
                }
            } catch (e: Exception) {
                onResult(false, e.message ?: if (isEn) "Failed to post photo." else "Gagal memposting foto.")
            } finally {
                _galleryUploadProgress.value = null
                _isPublishingGalleryPost.value = false
            }
        }
    }

    fun purgeWaliGalleryServerMediaNow(
        post: WaliGalleryPost,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        viewModelScope.launch {
            val res = if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.purgeWaliGalleryServerMedia(getApplication(), post)
            } else {
                Result.success(
                    post.copy(
                        photoUrl = "",
                        photoFallbackUrl = "",
                        pbFilename = "",
                        isMediaPurgedFromServer = true,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
            if (res.isSuccess) {
                repository.updateWaliGalleryPost(res.getOrThrow())
                onResult(
                    true,
                    if (isEn) "Temporary server/R2 photo file cleared to save quota."
                    else "File foto sementara di PocketBase/R2 berhasil dibersihkan untuk menghemat penyimpanan."
                )
            } else {
                onResult(
                    false,
                    res.exceptionOrNull()?.message
                        ?: if (isEn) "Failed to clean server file." else "Gagal membersihkan file server."
                )
            }
        }
    }

    fun deleteWaliGalleryPost(
        post: WaliGalleryPost,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        viewModelScope.launch {
            val deleted = post.copy(
                photoUrl = "",
                photoFallbackUrl = "",
                pbFilename = "",
                isMediaPurgedFromServer = true,
                isDeleted = true,
                updatedAt = System.currentTimeMillis()
            )
            repository.updateWaliGalleryPost(deleted)
            repository.deleteWaliGalleryLocalSave(post.id)
            if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.deleteRemoteWaliGalleryPost(getApplication(), post)
            }
            onResult(true, if (isEn) "Gallery post deleted." else "Postingan galeri dihapus.")
        }
    }

    fun saveGalleryPostToParentDevice(
        post: WaliGalleryPost,
        recipientKey: String,
        silentAuto: Boolean = false,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        if (post.isMediaPurgedFromServer || (post.photoUrl.isBlank() && post.photoFallbackUrl.isBlank())) {
            if (!silentAuto) {
                onResult(
                    false,
                    if (isEn) "Media is no longer stored on server." else "Foto sementara di server sudah dibersihkan."
                )
            }
            return
        }
        viewModelScope.launch {
            val existingSave = repository.getWaliGalleryLocalSave(post.id)
            if (existingSave != null && WaliGalleryMediaHelper.isLocalSaveAccessible(getApplication(), existingSave.localGalleryUri)) {
                if (!silentAuto) {
                    onResult(true, if (isEn) "Already saved in phone gallery." else "Foto sudah tersimpan di Galeri HP Anda.")
                }
                return@launch
            }

            if (!silentAuto) _isSavingGalleryMedia.value = true
            try {
                val saveRes = WaliGalleryMediaHelper.savePostPhotoToParentGallery(getApplication(), post)
                if (saveRes.isFailure) {
                    if (!silentAuto) {
                        onResult(
                            false,
                            saveRes.exceptionOrNull()?.message
                                ?: if (isEn) "Failed to save to phone gallery." else "Gagal menyimpan ke Galeri HP."
                        )
                    }
                    return@launch
                }

                val saved = saveRes.getOrThrow()
                repository.upsertWaliGalleryLocalSave(saved)

                val latestPost = repository.getWaliGalleryPostById(post.id) ?: post
                val nextCsv = WaliGalleryHelper.mergeDownloadedRecipient(latestPost.downloadedByCsv, recipientKey)
                val now = System.currentTimeMillis()
                var updatedPost = latestPost.copy(
                    downloadedByCsv = nextCsv,
                    updatedAt = maxOf(now, latestPost.updatedAt + 1L)
                )
                repository.updateWaliGalleryPost(updatedPost)

                if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                    PocketBaseSyncManager.uploadSingleWaliGalleryPost(getApplication(), updatedPost)
                    if (WaliGalleryHelper.shouldAutoPurgeServerMedia(updatedPost, now)) {
                        val purged = PocketBaseSyncManager.purgeWaliGalleryServerMedia(getApplication(), updatedPost).getOrNull()
                        if (purged != null) {
                            updatedPost = purged
                            repository.updateWaliGalleryPost(purged)
                        }
                    }
                }

                if (!silentAuto) {
                    onResult(
                        true,
                        if (isEn) "Saved permanently to Pictures/WaliAsuhCare!"
                        else "Foto tersimpan permanen di Galeri HP (Pictures/WaliAsuhCare)!"
                    )
                }
            } finally {
                if (!silentAuto) _isSavingGalleryMedia.value = false
            }
        }
    }

    fun saveAllPendingGalleryPostsToDevice(
        posts: List<WaliGalleryPost>,
        recipientKey: String,
        onResult: (Int, Int) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            _isSavingGalleryMedia.value = true
            var savedCount = 0
            var failCount = 0
            try {
                for (post in posts) {
                    if (post.isMediaPurgedFromServer || (post.photoUrl.isBlank() && post.photoFallbackUrl.isBlank())) {
                        continue
                    }
                    val existing = repository.getWaliGalleryLocalSave(post.id)
                    if (existing != null && WaliGalleryMediaHelper.isLocalSaveAccessible(getApplication(), existing.localGalleryUri)) {
                        continue
                    }
                    val saveRes = WaliGalleryMediaHelper.savePostPhotoToParentGallery(getApplication(), post)
                    if (saveRes.isSuccess) {
                        savedCount++
                        repository.upsertWaliGalleryLocalSave(saveRes.getOrThrow())
                        val latestPost = repository.getWaliGalleryPostById(post.id) ?: post
                        val now = System.currentTimeMillis()
                        var updatedPost = latestPost.copy(
                            downloadedByCsv = WaliGalleryHelper.mergeDownloadedRecipient(latestPost.downloadedByCsv, recipientKey),
                            updatedAt = maxOf(now, latestPost.updatedAt + 1L)
                        )
                        repository.updateWaliGalleryPost(updatedPost)
                        if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                            PocketBaseSyncManager.uploadSingleWaliGalleryPost(getApplication(), updatedPost)
                            if (WaliGalleryHelper.shouldAutoPurgeServerMedia(updatedPost, now)) {
                                PocketBaseSyncManager.purgeWaliGalleryServerMedia(getApplication(), updatedPost).getOrNull()?.let { purged ->
                                    updatedPost = purged
                                    repository.updateWaliGalleryPost(purged)
                                }
                            }
                        }
                    } else {
                        failCount++
                    }
                }
                onResult(savedCount, failCount)
            } finally {
                _isSavingGalleryMedia.value = false
            }
        }
    }

    // --- Foto Chat 2 Arah (Wali Asuh <-> Orang Tua, Estafet PocketBase + R2 -> Galeri HP) ---

    private val _chatAutoSaveMediaEnabled = MutableStateFlow(
        galleryPrefs.getBoolean("chat_auto_save_media", true)
    )
    val chatAutoSaveMediaEnabled: StateFlow<Boolean> = _chatAutoSaveMediaEnabled.asStateFlow()

    fun setChatAutoSaveMediaEnabled(enabled: Boolean) {
        _chatAutoSaveMediaEnabled.value = enabled
        galleryPrefs.edit().putBoolean("chat_auto_save_media", enabled).apply()
    }

    private val _isSendingChatPhoto = MutableStateFlow(false)
    val isSendingChatPhoto: StateFlow<Boolean> = _isSendingChatPhoto.asStateFlow()

    private val _isSavingChatMedia = MutableStateFlow(false)
    val isSavingChatMedia: StateFlow<Boolean> = _isSavingChatMedia.asStateFlow()

    val chatMediaLocalSaves: StateFlow<List<ChatMediaLocalSave>> =
        repository.allChatMediaLocalSaves
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun sendParentMessageWithPhoto(
        student: ChildStudent,
        imageUri: Uri,
        captionText: String,
        senderRole: String,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        viewModelScope.launch {
            _isSendingChatPhoto.value = true
            try {
                val activeSchool = student.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
                val existingLink = repository.getParentAccessLinkByStudentId(student.id, activeSchool)
                val isParentSender = senderRole.equals("PARENT", ignoreCase = true)
                val senderDisplay = if (isParentSender) {
                    existingLink?.parentName?.ifBlank { student.motherName.ifBlank { "Orang Tua ${student.name}" } }
                        ?: student.motherName.ifBlank { "Orang Tua ${student.name}" }
                } else {
                    _waliName.value.trim().ifBlank { "Wali Asuh" }
                }
                val waliUser = student.assignedWaliUsername.ifBlank {
                    if (!isParentSender) _currentUsername.value.orEmpty() else existingLink?.assignedWaliUsername.orEmpty()
                }
                val waliDisplay = student.assignedWaliName.ifBlank {
                    if (!isParentSender) _waliName.value else existingLink?.assignedWaliName.orEmpty()
                }

                val compressed = if (!isUnitTestEnvironment()) {
                    WaliGalleryMediaHelper.compressGalleryPhotoBytes(getApplication(), imageUri)
                        ?: run {
                            onResult(
                                false,
                                if (isEn) "Unable to read selected image." else "Gagal membaca foto yang dipilih."
                            )
                            return@launch
                        }
                } else {
                    WaliGalleryMediaHelper.compressGalleryPhotoBytes(getApplication(), imageUri)
                        ?: byteArrayOf(1, 2, 3)
                }

                val now = System.currentTimeMillis()
                val msgId = PocketBaseSyncManager.generateCloudSafeId()
                val draftMsg = ParentMessage(
                    id = msgId,
                    studentId = student.id,
                    studentName = student.name,
                    parentName = existingLink?.parentName?.ifBlank { student.motherName } ?: student.motherName,
                    waliUsername = waliUser,
                    waliName = waliDisplay,
                    senderRole = if (isParentSender) "PARENT" else "WALI",
                    senderName = senderDisplay,
                    messageContent = captionText.trim(),
                    isReadByWali = !isParentSender,
                    isReadByParent = isParentSender,
                    schoolId = activeSchool,
                    createdAt = now,
                    isDownloadedByRecipient = false,
                    isMediaPurgedFromServer = false,
                    updatedAt = now
                )

                val finalMsg = if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                    val uploadRes = PocketBaseSyncManager.uploadParentMessageWithPhoto(
                        context = getApplication(),
                        draftMessage = draftMsg,
                        compressedBytes = compressed
                    )
                    if (uploadRes.isFailure) {
                        onResult(
                            false,
                            uploadRes.exceptionOrNull()?.message
                                ?: if (isEn) "Failed to upload chat photo." else "Gagal mengunggah foto chat."
                        )
                        return@launch
                    }
                    uploadRes.getOrThrow()
                } else {
                    draftMsg.copy(
                        photoUrl = imageUri.toString(),
                        pbRecordId = PocketBaseIdCodec.toPbId(msgId),
                        pbCollectionId = "parent_messages"
                    )
                }

                // Simpan salinan lokal untuk pengirim agar foto tetap tersedia meski R2 dibersihkan setelah penerima mengunduh
                WaliGalleryMediaHelper.saveCompressedChatBytesToLocalGallery(
                    context = getApplication(),
                    messageId = finalMsg.id,
                    senderName = senderDisplay,
                    bytes = compressed
                ).getOrNull()?.let { senderLocalSave ->
                    repository.upsertChatMediaLocalSave(senderLocalSave)
                }

                repository.insertParentMessage(finalMsg)
                onResult(
                    true,
                    if (isEn) "Photo sent! Recipient can auto-save it to phone gallery."
                    else "Foto terkirim via R2! Penerima dapat langsung menyimpannya ke Galeri HP."
                )
            } catch (e: Exception) {
                onResult(false, e.message ?: if (isEn) "Failed to send photo." else "Gagal mengirim foto.")
            } finally {
                _isSendingChatPhoto.value = false
            }
        }
    }

    fun saveChatPhotoToDevice(
        message: ParentMessage,
        readerRole: String,
        silentAuto: Boolean = false,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        val isRecipientReader = !readerRole.equals(message.senderRole, ignoreCase = true)
        viewModelScope.launch {
            val existingSave = repository.getChatMediaLocalSave(message.id)
            if (existingSave != null && WaliGalleryMediaHelper.isLocalSaveAccessible(getApplication(), existingSave.localGalleryUri)) {
                if (isRecipientReader && !message.isDownloadedByRecipient) {
                    val now = System.currentTimeMillis()
                    var updated = (repository.getParentMessageById(message.id) ?: message).copy(
                        isDownloadedByRecipient = true,
                        updatedAt = maxOf(now, message.updatedAt + 1L)
                    )
                    repository.updateParentMessage(updated)
                    if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                        PocketBaseSyncManager.uploadSingleParentMessage(getApplication(), updated)
                        if (ParentMessageHelper.shouldAutoPurgeServerMedia(updated, now)) {
                            PocketBaseSyncManager.purgeParentMessageServerMedia(getApplication(), updated).getOrNull()?.let { purged ->
                                updated = purged
                                repository.updateParentMessage(purged)
                            }
                        }
                    }
                }
                if (!silentAuto) {
                    onResult(true, if (isEn) "Already saved in phone gallery." else "Foto sudah tersimpan di Galeri HP.")
                }
                return@launch
            }

            if (!ParentMessageHelper.hasServerMedia(message)) {
                if (!silentAuto) {
                    onResult(
                        false,
                        if (isEn) "Server photo was already cleared." else "Foto sementara di server sudah dibersihkan."
                    )
                }
                return@launch
            }

            if (!silentAuto) _isSavingChatMedia.value = true
            try {
                val saveRes = WaliGalleryMediaHelper.saveChatPhotoToDeviceGallery(getApplication(), message)
                if (saveRes.isFailure) {
                    if (!silentAuto) {
                        onResult(
                            false,
                            saveRes.exceptionOrNull()?.message
                                ?: if (isEn) "Failed to save photo." else "Gagal menyimpan foto ke Galeri HP."
                        )
                    }
                    return@launch
                }

                val saved = saveRes.getOrThrow()
                repository.upsertChatMediaLocalSave(saved)

                if (isRecipientReader) {
                    val latest = repository.getParentMessageById(message.id) ?: message
                    val now = System.currentTimeMillis()
                    var updated = latest.copy(
                        isDownloadedByRecipient = true,
                        updatedAt = maxOf(now, latest.updatedAt + 1L)
                    )
                    repository.updateParentMessage(updated)
                    if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                        PocketBaseSyncManager.uploadSingleParentMessage(getApplication(), updated)
                        if (ParentMessageHelper.shouldAutoPurgeServerMedia(updated, now)) {
                            PocketBaseSyncManager.purgeParentMessageServerMedia(getApplication(), updated).getOrNull()?.let { purged ->
                                updated = purged
                                repository.updateParentMessage(purged)
                            }
                        }
                    }
                }

                if (!silentAuto) {
                    onResult(
                        true,
                        if (isEn) "Saved permanently to Pictures/WaliAsuhCare!"
                        else "Foto tersimpan permanen di Galeri HP (Pictures/WaliAsuhCare)!"
                    )
                }
            } finally {
                if (!silentAuto) _isSavingChatMedia.value = false
            }
        }
    }

    fun purgeChatPhotoServerMediaNow(
        message: ParentMessage,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        viewModelScope.launch {
            val res = if (!isUnitTestEnvironment()) {
                PocketBaseSyncManager.purgeParentMessageServerMedia(getApplication(), message)
            } else {
                Result.success(
                    message.copy(
                        photoUrl = "",
                        photoFallbackUrl = "",
                        pbFilename = "",
                        isMediaPurgedFromServer = true,
                        updatedAt = System.currentTimeMillis()
                    )
                )
            }
            if (res.isSuccess) {
                repository.updateParentMessage(res.getOrThrow())
                onResult(
                    true,
                    if (isEn) "Temporary R2/PocketBase chat photo cleared."
                    else "File foto sementara di R2/PocketBase berhasil dibersihkan."
                )
            } else {
                onResult(
                    false,
                    res.exceptionOrNull()?.message
                        ?: if (isEn) "Failed to clean server file." else "Gagal membersihkan file server."
                )
            }
        }
    }

    // --- Modul Agama Kristen (Klaim Agama Kristen & Kegiatan Ibadah 90 Hari DB + Auto-Galeri Ortu) ---

    private val _christianWorshipAutoSaveEnabled = MutableStateFlow(
        galleryPrefs.getBoolean("christian_auto_save_media", true)
    )
    val christianWorshipAutoSaveEnabled: StateFlow<Boolean> = _christianWorshipAutoSaveEnabled.asStateFlow()

    fun setChristianWorshipAutoSaveEnabled(enabled: Boolean) {
        _christianWorshipAutoSaveEnabled.value = enabled
        galleryPrefs.edit().putBoolean("christian_auto_save_media", enabled).apply()
    }

    private val _isSavingChristianWorship = MutableStateFlow(false)
    val isSavingChristianWorship: StateFlow<Boolean> = _isSavingChristianWorship.asStateFlow()

    private val _isSavingChristianMedia = MutableStateFlow(false)
    val isSavingChristianMedia: StateFlow<Boolean> = _isSavingChristianMedia.asStateFlow()

    val christianWorshipRecords: StateFlow<List<ChristianWorshipRecord>> = combine(
        repository.allChristianWorshipRecords,
        _schoolProfile,
        _currentUserRole
    ) { records, profile, role ->
        val active = records.filter { !it.isDeleted }
        if (role == UserRole.SUPERADMIN) {
            active
        } else {
            val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
            active.filter { it.schoolId.equals(tenant, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val christianWorshipLocalSaves: StateFlow<List<ChristianWorshipLocalSave>> =
        repository.allChristianWorshipLocalSaves
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun syncChristianWorshipOnlineQuietly() {
        if (isUnitTestEnvironment()) return
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            PocketBaseSyncManager.syncChristianWorshipOnlineQuietly(getApplication(), activeSchool, repository)
        }
    }

    fun claimStudentsChristianReligion(
        selectedStudents: List<ChildStudent>,
        markAsChristian: Boolean,
        onResult: (Int, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        val isAdmin = _currentUserRole.value == UserRole.ADMIN || _currentUserRole.value == UserRole.SUPERADMIN
        if (!isAdmin) {
            onResult(
                0,
                if (isEn) {
                    "Only School Admins can establish or remove Christian religion claims."
                } else {
                    "Hanya Admin Sekolah yang berhak menetapkan atau melepas klaim agama Kristen."
                }
            )
            return
        }
        if (selectedStudents.isEmpty()) {
            onResult(0, if (isEn) "Select at least 1 student first." else "Pilih minimal 1 anak asuh terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            val targetReligion = if (markAsChristian) StudentReligionHelper.RELIGION_KRISTEN else ""
            val updatedStudents = mutableListOf<ChildStudent>()
            val updatedLinks = mutableListOf<ParentAccessLink>()
            val now = System.currentTimeMillis()
            selectedStudents.forEach { st ->
                val cleanStudent = st.copy(religion = targetReligion)
                repository.updateStudent(cleanStudent)
                updatedStudents.add(cleanStudent)

                val school = cleanStudent.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
                val existingLink = repository.getParentAccessLinkByStudentId(cleanStudent.id, school)
                if (existingLink != null) {
                    val syncedLink = existingLink.copy(
                        studentReligion = targetReligion,
                        updatedAt = maxOf(now, existingLink.updatedAt + 1L)
                    )
                    repository.insertParentAccessLink(syncedLink)
                    updatedLinks.add(syncedLink)
                }
            }
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                if (updatedStudents.isNotEmpty()) {
                    PocketBaseSyncManager.uploadStudents(getApplication(), updatedStudents)
                }
                updatedLinks.forEach { link ->
                    PocketBaseSyncManager.uploadSingleParentAccessLink(getApplication(), link)
                }
            }
            val msg = if (markAsChristian) {
                if (isEn) "${updatedStudents.size} student(s) marked as Christian."
                else "${updatedStudents.size} anak berhasil diklaim sebagai Agama Kristen."
            } else {
                if (isEn) "${updatedStudents.size} student(s) removed from Christian list."
                else "${updatedStudents.size} anak dihapus dari daftar Agama Kristen."
            }
            onResult(updatedStudents.size, msg)
        }
    }

    fun saveChristianWorshipActivities(
        students: List<ChildStudent>,
        activityType: String,
        activityDate: Long,
        title: String,
        notes: String,
        imageUris: List<Uri> = emptyList(),
        onResult: (Boolean, String, Int) -> Unit = { _, _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        val christianTargets = students.filter { StudentReligionHelper.isChristian(it) }.distinctBy { it.id }
        if (christianTargets.isEmpty()) {
            onResult(
                false,
                if (isEn) "Select at least 1 Christian student first."
                else "Pilih minimal 1 anak Agama Kristen terlebih dahulu.",
                0
            )
            return
        }
        val cleanUris = imageUris.distinct().take(ChristianWorshipHelper.MAX_PHOTOS_PER_ACTIVITY)
        viewModelScope.launch {
            _isSavingChristianWorship.value = true
            try {
                val now = System.currentTimeMillis()
                val cleanType = ChristianWorshipHelper.normalizeType(activityType)
                val cleanDate = activityDate.takeIf { it > 0L } ?: now
                val dateKey = ChristianWorshipHelper.dateKeyFromMillis(cleanDate)
                val waliUser = _currentUsername.value?.trim().orEmpty()
                val waliDisplay = when (_currentUserRole.value) {
                    UserRole.ADMIN -> _schoolProfile.value.adminName.ifBlank { "Admin Sekolah" }
                    UserRole.SUPERADMIN -> "Superadmin"
                    else -> _waliName.value.trim().ifBlank { "Wali Asuh" }
                }
                val resolvedTitle = title.trim().ifBlank { ChristianWorshipHelper.activityLabel(cleanType, isEn) }
                val hasPhotos = cleanUris.isNotEmpty()
                val baseId = PocketBaseSyncManager.generateCloudSafeId()

                val draftRecords = christianTargets.mapIndexed { idx, student ->
                    val activeSchool = student.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
                    val recordId = baseId + idx.toLong()
                    ChristianWorshipRecord(
                        id = recordId,
                        schoolId = activeSchool,
                        studentId = student.id,
                        studentName = student.name,
                        studentNik = com.example.util.StudentCsvParser.cleanDigitsOnly(student.nik),
                        studentNis = student.nis,
                        studentClass = student.classGrade,
                        studentDorm = student.dormitory,
                        activityType = cleanType,
                        activityDate = cleanDate,
                        dateKey = dateKey,
                        title = resolvedTitle,
                        notes = notes.trim(),
                        waliUsername = waliUser,
                        waliName = waliDisplay,
                        pbRecordId = PocketBaseIdCodec.toPbId(recordId),
                        pbCollectionId = "christian_worship_records",
                        proofUploadedAt = if (hasPhotos) now else null,
                        proofExpiresAt = if (hasPhotos) ChristianWorshipHelper.computeExpiresAt(now) else null,
                        proofStatus = if (hasPhotos) ChristianWorshipRecord.PROOF_STATUS_ACTIVE else ChristianWorshipRecord.PROOF_STATUS_NONE,
                        isMediaPurgedFromServer = false,
                        isDeleted = false,
                        createdAt = now + idx,
                        updatedAt = now + idx
                    )
                }

                val finalRecords = if (hasPhotos) {
                    if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                        val uploadRes = PocketBaseSyncManager.uploadChristianWorshipWithPhotos(
                            context = getApplication(),
                            draftRecords = draftRecords,
                            imageUris = cleanUris
                        )
                        if (uploadRes.isFailure) {
                            onResult(
                                false,
                                uploadRes.exceptionOrNull()?.message
                                    ?: if (isEn) "Failed to upload activity photo(s)." else "Gagal mengunggah foto kegiatan.",
                                0
                            )
                            return@launch
                        }
                        val localPathStr = ChristianWorshipHelper.encodePhotoValues(cleanUris.map { it.toString() })
                        uploadRes.getOrThrow().map { it.copy(localPhotoPath = localPathStr) }
                    } else {
                        val encodedUris = ChristianWorshipHelper.encodePhotoValues(cleanUris.map { it.toString() })
                        draftRecords.map { rec ->
                            rec.copy(
                                photoUrl = encodedUris,
                                localPhotoPath = encodedUris
                            )
                        }
                    }
                } else {
                    if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                        PocketBaseSyncManager.uploadChristianWorshipWithPhotos(
                            context = getApplication(),
                            draftRecords = draftRecords,
                            imageUris = emptyList()
                        )
                    }
                    draftRecords
                }

                repository.insertAllChristianWorshipRecords(finalRecords)
                val studentCount = finalRecords.size
                val photoCount = cleanUris.size
                val msg = when {
                    photoCount > 0 && studentCount > 1 -> {
                        if (isEn) "Saved for $studentCount students with $photoCount shared photo(s)!"
                        else "Tersimpan untuk $studentCount anak + $photoCount foto bersama (masuk ke semua Portal Ortu)!"
                    }
                    photoCount > 0 -> {
                        if (isEn) "Saved with $photoCount photo(s)! Kept for 90 days & synced to Parent Gallery."
                        else "Tersimpan dengan $photoCount foto! Disimpan 90 hari & masuk Galeri Orang Tua."
                    }
                    studentCount > 1 -> {
                        if (isEn) "$studentCount Christian worship log(s) saved."
                        else "$studentCount catatan ${ChristianWorshipHelper.activityLabel(cleanType, false)} berhasil disimpan!"
                    }
                    else -> {
                        if (isEn) "Worship activity saved!" else "Kegiatan ibadah berhasil dicatat!"
                    }
                }
                onResult(true, msg, studentCount)
            } catch (e: Exception) {
                onResult(
                    false,
                    e.message ?: if (isEn) "Failed to save worship activity." else "Gagal menyimpan kegiatan ibadah.",
                    0
                )
            } finally {
                _isSavingChristianWorship.value = false
            }
        }
    }

    fun saveChristianWorshipActivity(
        student: ChildStudent,
        activityType: String,
        activityDate: Long,
        title: String,
        notes: String,
        imageUri: Uri? = null,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        if (!StudentReligionHelper.isChristian(student)) {
            onResult(
                false,
                if (isEn) "This student is not registered under Christian religion yet."
                else "Anak ini belum diklaim pada daftar Agama Kristen."
            )
            return
        }
        saveChristianWorshipActivities(
            students = listOf(student),
            activityType = activityType,
            activityDate = activityDate,
            title = title,
            notes = notes,
            imageUris = listOfNotNull(imageUri),
            onResult = { ok, msg, _ -> onResult(ok, msg) }
        )
    }

    fun saveChristianWorshipBatch(
        students: List<ChildStudent>,
        activityType: String,
        activityDate: Long,
        title: String,
        notes: String,
        onResult: (Int, String) -> Unit = { _, _ -> }
    ) {
        saveChristianWorshipActivities(
            students = students,
            activityType = activityType,
            activityDate = activityDate,
            title = title,
            notes = notes,
            imageUris = emptyList(),
            onResult = { _, msg, count -> onResult(count, msg) }
        )
    }

    fun deleteChristianWorshipRecord(
        record: ChristianWorshipRecord,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        viewModelScope.launch {
            val activeSchool = record.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val stillSharedWithOthers = repository.getChristianWorshipRecordsBySchoolList(activeSchool).any { other ->
                !other.isDeleted &&
                    other.id != record.id &&
                    ChristianWorshipHelper.sharesRemotePhotoWith(other, record)
            }
            val deleted = record.copy(
                photoUrl = "",
                photoFallbackUrl = "",
                localPhotoPath = "",
                pbFilename = "",
                isMediaPurgedFromServer = true,
                isDeleted = true,
                updatedAt = maxOf(System.currentTimeMillis(), record.updatedAt + 1L)
            )
            repository.updateChristianWorshipRecord(deleted)
            repository.deleteChristianWorshipLocalSave(record.id)
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSingleChristianWorshipRecord(getApplication(), deleted)
                if (!stillSharedWithOthers) {
                    PocketBaseSyncManager.deleteRemoteChristianWorshipRecord(getApplication(), record)
                }
            }
            onResult(true, if (isEn) "Worship activity deleted." else "Catatan kegiatan ibadah dihapus.")
        }
    }

    fun saveChristianWorshipPhotoToParentDevice(
        record: ChristianWorshipRecord,
        silentAuto: Boolean = false,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        if (!ChristianWorshipHelper.isProofActive(record)) {
            if (!silentAuto) {
                onResult(
                    false,
                    if (isEn) "Photo is no longer stored on server (90-day retention ended)."
                    else "Foto sudah melewati masa simpan 90 hari di server."
                )
            }
            return
        }
        viewModelScope.launch {
            val existingSave = repository.getChristianWorshipLocalSave(record.id)
            if (existingSave != null &&
                ChristianWorshipHelper.hasSavedAllPhotosLocally(record, existingSave) &&
                WaliGalleryMediaHelper.isLocalSaveAccessible(getApplication(), existingSave.localGalleryUri)
            ) {
                if (!silentAuto) {
                    onResult(true, if (isEn) "Already saved in phone gallery." else "Foto sudah tersimpan di Galeri HP Anda.")
                }
                return@launch
            }
            if (!silentAuto) _isSavingChristianMedia.value = true
            try {
                val saveRes = WaliGalleryMediaHelper.saveChristianWorshipPhotoToParentGallery(getApplication(), record)
                if (saveRes.isFailure) {
                    if (!silentAuto) {
                        onResult(
                            false,
                            saveRes.exceptionOrNull()?.message
                                ?: if (isEn) "Failed to save to phone gallery." else "Gagal menyimpan foto ke Galeri HP."
                        )
                    }
                    return@launch
                }
                val saved = saveRes.getOrThrow()
                repository.upsertChristianWorshipLocalSave(saved)
                val savedTotal = ChristianWorshipHelper.decodePhotoValues(saved.localGalleryUri).size
                if (!silentAuto) {
                    onResult(
                        true,
                        if (savedTotal > 1) {
                            if (isEn) "$savedTotal photos saved permanently to Pictures/WaliAsuhCare!"
                            else "$savedTotal foto tersimpan permanen di Galeri HP (Pictures/WaliAsuhCare)!"
                        } else {
                            if (isEn) "Saved permanently to Pictures/WaliAsuhCare!"
                            else "Foto tersimpan permanen di Galeri HP (Pictures/WaliAsuhCare)!"
                        }
                    )
                }
            } finally {
                if (!silentAuto) _isSavingChristianMedia.value = false
            }
        }
    }

    fun saveAllPendingChristianPhotosToDevice(
        records: List<ChristianWorshipRecord>,
        onResult: (Int, Int) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            _isSavingChristianMedia.value = true
            var savedCount = 0
            var failCount = 0
            try {
                for (rec in records) {
                    if (!ChristianWorshipHelper.isProofActive(rec)) continue
                    val existing = repository.getChristianWorshipLocalSave(rec.id)
                    if (existing != null &&
                        ChristianWorshipHelper.hasSavedAllPhotosLocally(rec, existing) &&
                        WaliGalleryMediaHelper.isLocalSaveAccessible(getApplication(), existing.localGalleryUri)
                    ) {
                        continue
                    }
                    val saveRes = WaliGalleryMediaHelper.saveChristianWorshipPhotoToParentGallery(getApplication(), rec)
                    if (saveRes.isSuccess) {
                        savedCount++
                        repository.upsertChristianWorshipLocalSave(saveRes.getOrThrow())
                    } else {
                        failCount++
                    }
                }
                onResult(savedCount, failCount)
            } finally {
                _isSavingChristianMedia.value = false
            }
        }
    }

    // ==================== MODUL ALKITAB DIGITAL & CATATAN PRIBADI ====================
    private fun activeBibleOwnerUsername(schoolId: String): String {
        val rawUsername = _currentUsername.value?.trim().orEmpty()
        if (rawUsername.isNotBlank()) return rawUsername.lowercase()
        val cleanName = _waliName.value.trim().lowercase().replace(Regex("[^a-z0-9]"), "")
        return if (cleanName.isNotBlank()) cleanName else "user_${schoolId.lowercase()}"
    }

    val bibleBookmarks: StateFlow<List<BibleBookmark>> = combine(
        repository.allBibleBookmarks,
        _schoolProfile,
        _currentUsername,
        _waliName
    ) { list, profile, _, _ ->
        val activeSchool = profile.tenantCode.trim().ifBlank { "SRT1-KDR" }
        val activeOwner = activeBibleOwnerUsername(activeSchool)
        list.filter { item ->
            !item.isDeleted &&
                item.schoolId.equals(activeSchool, ignoreCase = true) &&
                (item.ownerWaliUsername.equals(activeOwner, ignoreCase = true) ||
                    (item.ownerWaliUsername.isBlank() && item.ownerWaliName.equals(_waliName.value, ignoreCase = true)))
        }.sortedByDescending { it.createdAt }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bibleNotes: StateFlow<List<BibleNote>> = combine(
        repository.allBibleNotes,
        _schoolProfile,
        _currentUsername,
        _waliName
    ) { list, profile, _, _ ->
        val activeSchool = profile.tenantCode.trim().ifBlank { "SRT1-KDR" }
        val activeOwner = activeBibleOwnerUsername(activeSchool)
        list.filter { item ->
            !item.isDeleted &&
                item.schoolId.equals(activeSchool, ignoreCase = true) &&
                (item.ownerWaliUsername.equals(activeOwner, ignoreCase = true) ||
                    (item.ownerWaliUsername.isBlank() && item.ownerWaliName.equals(_waliName.value, ignoreCase = true)))
        }.sortedByDescending { it.updatedAt }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun syncBibleOnlineQuietly() {
        val schoolId = _schoolProfile.value.tenantCode.trim().ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.syncBibleOnlineQuietly(
                    context = getApplication(),
                    schoolId = schoolId,
                    repository = repository
                )
            }
        }
    }

    fun toggleBibleBookmark(
        bookId: String,
        chapter: Int,
        verse: Int,
        verseTextId: String,
        verseTextEn: String,
        highlightColor: String = "GOLD",
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        val schoolId = _schoolProfile.value.tenantCode.trim().ifBlank { "SRT1-KDR" }
        val ownerUsername = activeBibleOwnerUsername(schoolId)
        val ownerName = _waliName.value.ifBlank { "Wali Asuh" }
        val book = BibleCatalog.findBook(bookId)
        viewModelScope.launch {
            val allLocal = repository.getAllBibleBookmarksIncludingDeletedList()
            val existing = allLocal.firstOrNull {
                it.schoolId.equals(schoolId, ignoreCase = true) &&
                    it.ownerWaliUsername.equals(ownerUsername, ignoreCase = true) &&
                    it.bookId.equals(book.id, ignoreCase = true) &&
                    it.chapter == chapter &&
                    it.verse == verse
            }
            val now = System.currentTimeMillis()
            val updatedItem = if (existing != null) {
                val toggledDeleted = !existing.isDeleted
                val updated = existing.copy(
                    verseTextId = verseTextId.ifBlank { existing.verseTextId },
                    verseTextEn = verseTextEn.ifBlank { existing.verseTextEn },
                    highlightColor = highlightColor,
                    isDeleted = toggledDeleted,
                    updatedAt = maxOf(now, existing.updatedAt + 1L)
                )
                repository.updateBibleBookmark(updated)
                updated
            } else {
                val deterministicId = PocketBaseIdCodec.stablePositiveHash(
                    "bible_bm:$schoolId:$ownerUsername:${book.id}:$chapter:$verse"
                )
                val created = BibleBookmark(
                    id = deterministicId,
                    schoolId = schoolId,
                    ownerWaliUsername = ownerUsername,
                    ownerWaliName = ownerName,
                    bookId = book.id,
                    bookNameId = book.nameId,
                    bookNameEn = book.nameEn,
                    chapter = chapter,
                    verse = verse,
                    verseTextId = verseTextId,
                    verseTextEn = verseTextEn,
                    highlightColor = highlightColor,
                    isDeleted = false,
                    createdAt = now,
                    updatedAt = now
                )
                repository.insertBibleBookmark(created)
                created
            }

            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSingleBibleBookmark(getApplication(), updatedItem)
            }
            val msg = if (updatedItem.isDeleted) {
                if (isEn) "Bookmark removed." else "Bookmark ayat dihapus."
            } else {
                if (isEn) "Verse bookmarked & synced." else "Ayat ditandai & disinkronkan."
            }
            onResult(!updatedItem.isDeleted, msg)
        }
    }

    fun deleteBibleBookmark(bookmark: BibleBookmark, onResult: (String) -> Unit = {}) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val deleted = bookmark.copy(
                isDeleted = true,
                updatedAt = maxOf(now, bookmark.updatedAt + 1L)
            )
            repository.updateBibleBookmark(deleted)
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSingleBibleBookmark(getApplication(), deleted)
            }
            onResult(if (isEn) "Bookmark removed." else "Bookmark dihapus.")
        }
    }

    fun saveBibleNote(
        existingNote: BibleNote? = null,
        bookId: String,
        chapter: Int,
        verse: Int,
        title: String,
        content: String,
        categoryTag: String = "RENUNGAN",
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        val cleanContent = content.trim()
        if (cleanContent.isBlank()) {
            onResult(
                false,
                if (isEn) "Please write your reflection note first." else "Isi catatan pribadi belum boleh kosong."
            )
            return
        }
        val schoolId = _schoolProfile.value.tenantCode.trim().ifBlank { "SRT1-KDR" }
        val ownerUsername = activeBibleOwnerUsername(schoolId)
        val ownerName = _waliName.value.ifBlank { "Wali Asuh" }
        val book = BibleCatalog.findBook(bookId)
        val cleanTitle = title.trim().ifBlank {
            "${if (isEn) book.nameEn else book.nameId} $chapter" + if (verse > 0) ":$verse" else ""
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val saved = if (existingNote != null) {
                val updated = existingNote.copy(
                    bookId = book.id,
                    bookNameId = book.nameId,
                    bookNameEn = book.nameEn,
                    chapter = chapter,
                    verse = verse,
                    title = cleanTitle,
                    content = cleanContent,
                    categoryTag = categoryTag,
                    isDeleted = false,
                    updatedAt = maxOf(now, existingNote.updatedAt + 1L)
                )
                repository.updateBibleNote(updated)
                updated
            } else {
                val deterministicId = PocketBaseIdCodec.stablePositiveHash(
                    "bible_note:$schoolId:$ownerUsername:$now:${cleanTitle.hashCode()}"
                )
                val inserted = BibleNote(
                    id = deterministicId,
                    schoolId = schoolId,
                    ownerWaliUsername = ownerUsername,
                    ownerWaliName = ownerName,
                    bookId = book.id,
                    bookNameId = book.nameId,
                    bookNameEn = book.nameEn,
                    chapter = chapter,
                    verse = verse,
                    title = cleanTitle,
                    content = cleanContent,
                    categoryTag = categoryTag,
                    isDeleted = false,
                    createdAt = now,
                    updatedAt = now
                )
                repository.insertBibleNote(inserted)
                inserted
            }
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSingleBibleNote(getApplication(), saved)
            }
            onResult(
                true,
                if (isEn) "Personal note saved & synced." else "Catatan pribadi tersimpan & disinkronkan."
            )
        }
    }

    fun deleteBibleNote(note: BibleNote, onResult: (String) -> Unit = {}) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val deleted = note.copy(
                isDeleted = true,
                updatedAt = maxOf(now, note.updatedAt + 1L)
            )
            repository.updateBibleNote(deleted)
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSingleBibleNote(getApplication(), deleted)
            }
            onResult(if (isEn) "Note deleted." else "Catatan dihapus.")
        }
    }

    // ==================== MODUL AGAMA HINDU & PUSTAKA SUCI DHARMA ====================

    private val _hinduWorshipAutoSaveEnabled = MutableStateFlow(
        galleryPrefs.getBoolean("hindu_auto_save_media", true)
    )
    val hinduWorshipAutoSaveEnabled: StateFlow<Boolean> = _hinduWorshipAutoSaveEnabled.asStateFlow()

    fun setHinduWorshipAutoSaveEnabled(enabled: Boolean) {
        _hinduWorshipAutoSaveEnabled.value = enabled
        galleryPrefs.edit().putBoolean("hindu_auto_save_media", enabled).apply()
    }

    private val _isSavingHinduWorship = MutableStateFlow(false)
    val isSavingHinduWorship: StateFlow<Boolean> = _isSavingHinduWorship.asStateFlow()

    private val _isSavingHinduMedia = MutableStateFlow(false)
    val isSavingHinduMedia: StateFlow<Boolean> = _isSavingHinduMedia.asStateFlow()

    val hinduWorshipRecords: StateFlow<List<HinduWorshipRecord>> = combine(
        repository.allHinduWorshipRecords,
        _schoolProfile,
        _currentUserRole
    ) { records, profile, role ->
        val active = records.filter { !it.isDeleted }
        if (role == UserRole.SUPERADMIN) {
            active
        } else {
            val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
            active.filter { it.schoolId.equals(tenant, ignoreCase = true) }
        }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val hinduWorshipLocalSaves: StateFlow<List<HinduWorshipLocalSave>> =
        repository.allHinduWorshipLocalSaves
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val hinduBookmarks: StateFlow<List<HinduScriptureBookmark>> = combine(
        repository.allHinduScriptureBookmarks,
        _schoolProfile,
        _currentUsername,
        _waliName
    ) { list, profile, _, _ ->
        val activeSchool = profile.tenantCode.trim().ifBlank { "SRT1-KDR" }
        val activeOwner = activeBibleOwnerUsername(activeSchool)
        list.filter { item ->
            (item.schoolId.isBlank() || item.schoolId.equals(activeSchool, ignoreCase = true)) &&
                (item.ownerUsername.isBlank() || item.ownerUsername.equals(activeOwner, ignoreCase = true))
        }.sortedByDescending { it.createdAt }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val hinduNotes: StateFlow<List<HinduScriptureNote>> = combine(
        repository.allHinduScriptureNotes,
        _schoolProfile,
        _currentUsername,
        _waliName
    ) { list, profile, _, _ ->
        val activeSchool = profile.tenantCode.trim().ifBlank { "SRT1-KDR" }
        val activeOwner = activeBibleOwnerUsername(activeSchool)
        list.filter { item ->
            (item.schoolId.isBlank() || item.schoolId.equals(activeSchool, ignoreCase = true)) &&
                (item.ownerUsername.isBlank() || item.ownerUsername.equals(activeOwner, ignoreCase = true))
        }.sortedByDescending { it.updatedAt }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun syncHinduWorshipOnlineQuietly() {
        if (isUnitTestEnvironment()) return
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            PocketBaseSyncManager.syncHinduWorshipOnlineQuietly(getApplication(), activeSchool, repository)
        }
    }

    fun claimStudentsHinduReligion(
        selectedStudents: List<ChildStudent>,
        markAsHindu: Boolean,
        onResult: (Int, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        val isAdmin = _currentUserRole.value == UserRole.ADMIN || _currentUserRole.value == UserRole.SUPERADMIN
        if (!isAdmin) {
            onResult(
                0,
                if (isEn) {
                    "Only School Admins can assign or remove Hindu religion status."
                } else {
                    "Hanya Admin Sekolah yang berhak menetapkan atau melepas klaim Agama Hindu."
                }
            )
            return
        }
        if (selectedStudents.isEmpty()) {
            onResult(0, if (isEn) "Select at least 1 student first." else "Pilih minimal 1 anak asuh terlebih dahulu.")
            return
        }
        viewModelScope.launch {
            val targetReligion = if (markAsHindu) StudentReligionHelper.RELIGION_HINDU else ""
            val updatedStudents = mutableListOf<ChildStudent>()
            val updatedLinks = mutableListOf<ParentAccessLink>()
            val now = System.currentTimeMillis()
            selectedStudents.forEach { st ->
                val cleanStudent = st.copy(religion = targetReligion)
                repository.updateStudent(cleanStudent)
                updatedStudents.add(cleanStudent)

                val school = cleanStudent.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
                val existingLink = repository.getParentAccessLinkByStudentId(cleanStudent.id, school)
                if (existingLink != null) {
                    val syncedLink = existingLink.copy(
                        studentReligion = targetReligion,
                        updatedAt = maxOf(now, existingLink.updatedAt + 1L)
                    )
                    repository.insertParentAccessLink(syncedLink)
                    updatedLinks.add(syncedLink)
                }
            }
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                if (updatedStudents.isNotEmpty()) {
                    PocketBaseSyncManager.uploadStudents(getApplication(), updatedStudents)
                }
                updatedLinks.forEach { link ->
                    PocketBaseSyncManager.uploadSingleParentAccessLink(getApplication(), link)
                }
            }
            val msg = if (markAsHindu) {
                if (isEn) "${updatedStudents.size} student(s) marked as Hindu."
                else "${updatedStudents.size} anak berhasil diklaim sebagai Agama Hindu."
            } else {
                if (isEn) "${updatedStudents.size} student(s) removed from Hindu list."
                else "${updatedStudents.size} anak dihapus dari daftar Agama Hindu."
            }
            onResult(updatedStudents.size, msg)
        }
    }

    fun saveHinduWorshipActivities(
        students: List<ChildStudent>,
        activityType: String,
        activityDate: Long,
        title: String,
        notes: String,
        imageUris: List<Uri> = emptyList(),
        onResult: (Boolean, String, Int) -> Unit = { _, _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        val hinduTargets = students.filter { StudentReligionHelper.isHindu(it) }.distinctBy { it.id }
        if (hinduTargets.isEmpty()) {
            onResult(
                false,
                if (isEn) "Select at least 1 Hindu student first."
                else "Pilih minimal 1 anak Agama Hindu terlebih dahulu.",
                0
            )
            return
        }
        val cleanUris = imageUris.distinct().take(HinduWorshipHelper.MAX_PHOTOS_PER_ACTIVITY)
        viewModelScope.launch {
            _isSavingHinduWorship.value = true
            try {
                val now = System.currentTimeMillis()
                val cleanType = HinduWorshipHelper.normalizeType(activityType)
                val cleanDate = activityDate.takeIf { it > 0L } ?: now
                val dateKey = HinduWorshipHelper.dateKeyFromMillis(cleanDate)
                val waliUser = _currentUsername.value?.trim().orEmpty()
                val waliDisplay = when (_currentUserRole.value) {
                    UserRole.ADMIN -> _schoolProfile.value.adminName.ifBlank { "Admin Sekolah" }
                    UserRole.SUPERADMIN -> "Superadmin"
                    else -> _waliName.value.trim().ifBlank { "Wali Asuh" }
                }
                val resolvedTitle = title.trim().ifBlank { HinduWorshipHelper.activityLabel(cleanType, isEn) }
                val hasPhotos = cleanUris.isNotEmpty()
                val baseId = PocketBaseSyncManager.generateCloudSafeId()

                val draftRecords = hinduTargets.mapIndexed { idx, student ->
                    val activeSchool = student.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
                    val recordId = baseId + idx.toLong()
                    HinduWorshipRecord(
                        id = recordId,
                        schoolId = activeSchool,
                        studentId = student.id,
                        studentName = student.name,
                        studentNik = com.example.util.StudentCsvParser.cleanDigitsOnly(student.nik),
                        studentNis = student.nis,
                        studentClass = student.classGrade,
                        studentDorm = student.dormitory,
                        activityType = cleanType,
                        activityDate = cleanDate,
                        dateKey = dateKey,
                        title = resolvedTitle,
                        notes = notes.trim(),
                        waliUsername = waliUser,
                        waliName = waliDisplay,
                        pbRecordId = PocketBaseIdCodec.toPbId(recordId),
                        pbCollectionId = "hindu_worship_records",
                        proofUploadedAt = if (hasPhotos) now else null,
                        proofExpiresAt = if (hasPhotos) HinduWorshipHelper.computeExpiresAt(now) else null,
                        proofStatus = if (hasPhotos) HinduWorshipRecord.PROOF_STATUS_ACTIVE else HinduWorshipRecord.PROOF_STATUS_NONE,
                        isMediaPurgedFromServer = false,
                        isDeleted = false,
                        createdAt = now + idx,
                        updatedAt = now + idx
                    )
                }

                val finalRecords = if (hasPhotos) {
                    if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                        val uploadRes = PocketBaseSyncManager.uploadHinduWorshipWithPhotos(
                            context = getApplication(),
                            draftRecords = draftRecords,
                            imageUris = cleanUris
                        )
                        if (uploadRes.isFailure) {
                            onResult(
                                false,
                                uploadRes.exceptionOrNull()?.message
                                    ?: if (isEn) "Failed to upload activity photo(s)." else "Gagal mengunggah foto kegiatan.",
                                0
                            )
                            return@launch
                        }
                        val localPathStr = HinduWorshipHelper.encodePhotoValues(cleanUris.map { it.toString() })
                        uploadRes.getOrThrow().map { it.copy(localPhotoPath = localPathStr) }
                    } else {
                        val encodedUris = HinduWorshipHelper.encodePhotoValues(cleanUris.map { it.toString() })
                        draftRecords.map { rec ->
                            rec.copy(
                                photoUrl = encodedUris,
                                localPhotoPath = encodedUris
                            )
                        }
                    }
                } else {
                    if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                        PocketBaseSyncManager.uploadHinduWorshipWithPhotos(
                            context = getApplication(),
                            draftRecords = draftRecords,
                            imageUris = emptyList()
                        )
                    }
                    draftRecords
                }

                repository.insertAllHinduWorshipRecords(finalRecords)
                val studentCount = finalRecords.size
                val photoCount = cleanUris.size
                val msg = when {
                    photoCount > 0 && studentCount > 1 -> {
                        if (isEn) "Saved for $studentCount students with $photoCount shared photo(s)!"
                        else "Tersimpan untuk $studentCount anak + $photoCount foto bersama (masuk ke semua Portal Ortu)!"
                    }
                    photoCount > 0 -> {
                        if (isEn) "Saved with $photoCount photo(s)! Kept for 90 days & synced to Parent Gallery."
                        else "Tersimpan dengan $photoCount foto! Disimpan 90 hari & masuk Galeri Orang Tua."
                    }
                    studentCount > 1 -> {
                        if (isEn) "$studentCount Hindu activity log(s) saved."
                        else "$studentCount catatan ${HinduWorshipHelper.activityLabel(cleanType, false)} berhasil disimpan!"
                    }
                    else -> {
                        if (isEn) "Hindu activity saved!" else "Kegiatan ibadah Hindu berhasil dicatat!"
                    }
                }
                onResult(true, msg, studentCount)
            } catch (e: Exception) {
                onResult(
                    false,
                    e.message ?: if (isEn) "Failed to save Hindu activity." else "Gagal menyimpan kegiatan Hindu.",
                    0
                )
            } finally {
                _isSavingHinduWorship.value = false
            }
        }
    }

    fun saveHinduWorshipActivity(
        student: ChildStudent,
        activityType: String,
        activityDate: Long,
        title: String,
        notes: String,
        imageUri: Uri? = null,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        if (!StudentReligionHelper.isHindu(student)) {
            onResult(
                false,
                if (isEn) "This student is not registered under Hindu religion yet."
                else "Anak ini belum diklaim pada daftar Agama Hindu."
            )
            return
        }
        saveHinduWorshipActivities(
            students = listOf(student),
            activityType = activityType,
            activityDate = activityDate,
            title = title,
            notes = notes,
            imageUris = listOfNotNull(imageUri),
            onResult = { ok, msg, _ -> onResult(ok, msg) }
        )
    }

    fun saveHinduWorshipBatch(
        students: List<ChildStudent>,
        activityType: String,
        activityDate: Long,
        title: String,
        notes: String,
        onResult: (Int, String) -> Unit = { _, _ -> }
    ) {
        saveHinduWorshipActivities(
            students = students,
            activityType = activityType,
            activityDate = activityDate,
            title = title,
            notes = notes,
            imageUris = emptyList(),
            onResult = { _, msg, count -> onResult(count, msg) }
        )
    }

    fun deleteHinduWorshipRecord(
        record: HinduWorshipRecord,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        viewModelScope.launch {
            val activeSchool = record.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val stillSharedWithOthers = repository.getHinduWorshipRecordsBySchoolList(activeSchool).any { other ->
                !other.isDeleted &&
                    other.id != record.id &&
                    HinduWorshipHelper.sharesRemotePhotoWith(other, record)
            }
            val deleted = record.copy(
                photoUrl = "",
                photoFallbackUrl = "",
                localPhotoPath = "",
                pbFilename = "",
                isMediaPurgedFromServer = true,
                isDeleted = true,
                updatedAt = maxOf(System.currentTimeMillis(), record.updatedAt + 1L)
            )
            repository.updateHinduWorshipRecord(deleted)
            repository.deleteHinduWorshipLocalSave(record.id)
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSingleHinduWorshipRecord(getApplication(), deleted)
                if (!stillSharedWithOthers) {
                    PocketBaseSyncManager.deleteRemoteHinduWorshipRecord(getApplication(), record)
                }
            }
            onResult(true, if (isEn) "Hindu activity deleted." else "Catatan kegiatan Hindu dihapus.")
        }
    }

    fun saveHinduWorshipPhotoToParentDevice(
        record: HinduWorshipRecord,
        silentAuto: Boolean = false,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        if (!HinduWorshipHelper.isProofActive(record)) {
            if (!silentAuto) {
                onResult(
                    false,
                    if (isEn) "Photo is no longer stored on server (90-day retention ended)."
                    else "Foto sudah melewati masa simpan 90 hari di server."
                )
            }
            return
        }
        viewModelScope.launch {
            val existingSave = repository.getHinduWorshipLocalSave(record.id)
            if (existingSave != null &&
                HinduWorshipHelper.hasSavedAllPhotosLocally(record, existingSave) &&
                WaliGalleryMediaHelper.isLocalSaveAccessible(getApplication(), existingSave.localGalleryUri)
            ) {
                if (!silentAuto) {
                    onResult(true, if (isEn) "Already saved in phone gallery." else "Foto sudah tersimpan di Galeri HP Anda.")
                }
                return@launch
            }
            if (!silentAuto) _isSavingHinduMedia.value = true
            try {
                val saveRes = WaliGalleryMediaHelper.saveHinduWorshipPhotoToParentGallery(getApplication(), record)
                if (saveRes.isFailure) {
                    if (!silentAuto) {
                        onResult(
                            false,
                            saveRes.exceptionOrNull()?.message
                                ?: if (isEn) "Failed to save to phone gallery." else "Gagal menyimpan foto ke Galeri HP."
                        )
                    }
                    return@launch
                }
                val saved = saveRes.getOrThrow()
                repository.upsertHinduWorshipLocalSave(saved)
                val savedTotal = HinduWorshipHelper.decodePhotoValues(saved.localGalleryUri).size
                if (!silentAuto) {
                    onResult(
                        true,
                        if (savedTotal > 1) {
                            if (isEn) "$savedTotal photos saved permanently to Pictures/WaliAsuhCare!"
                            else "$savedTotal foto tersimpan permanen di Galeri HP (Pictures/WaliAsuhCare)!"
                        } else {
                            if (isEn) "Saved permanently to Pictures/WaliAsuhCare!"
                            else "Foto tersimpan permanen di Galeri HP (Pictures/WaliAsuhCare)!"
                        }
                    )
                }
            } finally {
                if (!silentAuto) _isSavingHinduMedia.value = false
            }
        }
    }

    fun saveAllPendingHinduPhotosToDevice(
        records: List<HinduWorshipRecord>,
        onResult: (Int, Int) -> Unit = { _, _ -> }
    ) {
        viewModelScope.launch {
            _isSavingHinduMedia.value = true
            var savedCount = 0
            var failCount = 0
            try {
                for (rec in records) {
                    if (!HinduWorshipHelper.isProofActive(rec)) continue
                    val existing = repository.getHinduWorshipLocalSave(rec.id)
                    if (existing != null &&
                        HinduWorshipHelper.hasSavedAllPhotosLocally(rec, existing) &&
                        WaliGalleryMediaHelper.isLocalSaveAccessible(getApplication(), existing.localGalleryUri)
                    ) {
                        continue
                    }
                    val saveRes = WaliGalleryMediaHelper.saveHinduWorshipPhotoToParentGallery(getApplication(), rec)
                    if (saveRes.isSuccess) {
                        savedCount++
                        repository.upsertHinduWorshipLocalSave(saveRes.getOrThrow())
                    } else {
                        failCount++
                    }
                }
                onResult(savedCount, failCount)
            } finally {
                _isSavingHinduMedia.value = false
            }
        }
    }

    fun toggleHinduBookmark(
        sectionKey: String,
        chapterNumber: Int,
        slokaNumber: Int,
        title: String,
        sanskritText: String,
        translationId: String,
        translationEn: String,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        val schoolId = _schoolProfile.value.tenantCode.trim().ifBlank { "SRT1-KDR" }
        val ownerUsername = activeBibleOwnerUsername(schoolId)
        viewModelScope.launch {
            val existing = hinduBookmarks.value.firstOrNull {
                it.sectionKey.equals(sectionKey, ignoreCase = true) &&
                    it.chapterNumber == chapterNumber &&
                    it.slokaNumber == slokaNumber
            }
            if (existing != null) {
                repository.deleteHinduBookmark(existing)
                onResult(false, if (isEn) "Sloka bookmark removed." else "Bookmark sloka dihapus.")
            } else {
                val deterministicId = PocketBaseIdCodec.stablePositiveHash(
                    "hindu_bm:$schoolId:$ownerUsername:$sectionKey:$chapterNumber:$slokaNumber"
                )
                repository.insertHinduBookmark(
                    HinduScriptureBookmark(
                        id = deterministicId,
                        ownerUsername = ownerUsername,
                        schoolId = schoolId,
                        sectionKey = sectionKey,
                        chapterNumber = chapterNumber,
                        slokaNumber = slokaNumber,
                        title = title,
                        sanskritText = sanskritText,
                        translationId = translationId,
                        translationEn = translationEn,
                        createdAt = System.currentTimeMillis()
                    )
                )
                onResult(true, if (isEn) "Sloka bookmarked." else "Sloka ditandai ke favorit.")
            }
        }
    }

    fun deleteHinduBookmark(bookmark: HinduScriptureBookmark, onResult: (String) -> Unit = {}) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        viewModelScope.launch {
            repository.deleteHinduBookmark(bookmark)
            onResult(if (isEn) "Bookmark removed." else "Bookmark dihapus.")
        }
    }

    fun saveHinduNote(
        existingNote: HinduScriptureNote? = null,
        referenceLabel: String,
        title: String,
        content: String,
        categoryTag: String = "Dharma",
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        val cleanContent = content.trim()
        if (cleanContent.isBlank()) {
            onResult(
                false,
                if (isEn) "Please write your Dharma note first." else "Isi catatan Dharma belum boleh kosong."
            )
            return
        }
        val schoolId = _schoolProfile.value.tenantCode.trim().ifBlank { "SRT1-KDR" }
        val ownerUsername = activeBibleOwnerUsername(schoolId)
        val cleanTitle = title.trim().ifBlank { referenceLabel.ifBlank { "Catatan Dharma" } }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val noteId = existingNote?.id?.takeIf { it > 0L } ?: PocketBaseIdCodec.stablePositiveHash(
                "hindu_note:$schoolId:$ownerUsername:$now:${cleanTitle.hashCode()}"
            )
            repository.insertHinduNote(
                HinduScriptureNote(
                    id = noteId,
                    ownerUsername = ownerUsername,
                    schoolId = schoolId,
                    referenceLabel = referenceLabel.ifBlank { "Pustaka Suci Hindu" },
                    title = cleanTitle,
                    content = cleanContent,
                    categoryTag = categoryTag.ifBlank { "Dharma" },
                    updatedAt = now
                )
            )
            onResult(
                true,
                if (isEn) "Dharma reflection saved." else "Catatan Dharma tersimpan."
            )
        }
    }

    fun deleteHinduNote(note: HinduScriptureNote, onResult: (String) -> Unit = {}) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        viewModelScope.launch {
            repository.deleteHinduNote(note)
            onResult(if (isEn) "Note deleted." else "Catatan dihapus.")
        }
    }

    // --- Catatan Jurnal & Aturan Bersama (Sinkron Antar Wali Asuh per Sekolah) ---

    val sharedJournalNotes: StateFlow<List<SharedJournalNote>> = combine(
        repository.allSharedJournalNotes,
        _schoolProfile,
        _currentUsername,
        _waliName
    ) { list, profile, username, wali ->
        val activeSchool = profile.tenantCode.trim().ifBlank { "SRT1-KDR" }
        list.filter { item ->
            !item.isDeleted &&
                !SharedJournalHelper.isShiftHandoverMirror(item) &&
                item.schoolId.equals(activeSchool, ignoreCase = true) &&
                SharedJournalHelper.isVisibleToUser(item, username, wali)
        }.sortedWith(
            compareByDescending<SharedJournalNote> { it.isPinned }
                .thenByDescending { it.updatedAt }
                .thenByDescending { it.createdAt }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun syncSharedJournalNotesOnlineQuietly() {
        val schoolId = _schoolProfile.value.tenantCode.trim().ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.syncSharedJournalNotesOnlineQuietly(
                    context = getApplication(),
                    schoolId = schoolId,
                    repository = repository
                )
            }
        }
    }

    // --- Kesepakatan Bersama (Kategori -> Pasal 1, 2, dst. + Riwayat Perubahan Permanen per Sekolah) ---

    val kesepakatanCategories: StateFlow<List<KesepakatanCategory>> = combine(
        repository.allSharedJournalNotes,
        _schoolProfile
    ) { notes, profile ->
        val activeSchool = profile.tenantCode.trim().ifBlank { "SRT1-KDR" }
        notes.asSequence()
            .filter { item ->
                !item.isDeleted &&
                    item.schoolId.equals(activeSchool, ignoreCase = true) &&
                    item.category.trim().equals(SharedJournalHelper.CATEGORY_KESEPAKATAN_MIRROR, ignoreCase = true)
            }
            .mapNotNull { KesepakatanBersamaHelper.fromMirrorNote(it) }
            .sortedWith(
                compareBy<KesepakatanCategory> { it.sortOrder }
                    .thenBy { it.createdAt }
                    .thenBy { it.name.lowercase() }
            )
            .toList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val canManageKesepakatanBersama: StateFlow<Boolean> = combine(
        _currentUserRole,
        isAnakSuperAdmin,
        isAnakAdminSekolah
    ) { role, anakSuper, anakAdminUtama ->
        KesepakatanBersamaHelper.canManageKesepakatan(
            isSchoolAdminOrSuper = role == UserRole.ADMIN || role == UserRole.SUPERADMIN,
            isAnakSuperAdmin = anakSuper,
            isAnakAdminSekolah = anakAdminUtama
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    private fun isCurrentUserAllowedToManageKesepakatan(): Boolean {
        val role = _currentUserRole.value
        return KesepakatanBersamaHelper.canManageKesepakatan(
            isSchoolAdminOrSuper = role == UserRole.ADMIN || role == UserRole.SUPERADMIN,
            isAnakSuperAdmin = isAnakSuperAdmin.value,
            isAnakAdminSekolah = isAnakAdminSekolah.value
        )
    }

    private fun currentKesepakatanEditorDisplayName(): String {
        val role = _currentUserRole.value
        val display = _waliName.value.trim()
        return when {
            role == UserRole.ADMIN -> _schoolProfile.value.adminName.trim().ifBlank {
                display.ifBlank { "Admin Sekolah" }
            }
            role == UserRole.SUPERADMIN -> display.ifBlank { "Super Admin" }
            display.isNotBlank() -> display
            else -> "Admin Utama"
        }
    }

    fun syncKesepakatanBersamaOnlineQuietly() {
        syncSharedJournalNotesOnlineQuietly()
    }

    private fun formatKesepakatanSyncWarning(errDetail: String, isEn: Boolean): String {
        val lower = errDetail.lowercase()
        return when {
            lower.contains("validation_max_text_constraint") || lower.contains("too long") || lower.contains("cannot exceed") || lower.contains("must be at most") -> {
                if (isEn) "Saved locally, but category exceeded server text limit (5,000 chars). Split into a new category or update PocketBase schema."
                else "Tersimpan di perangkat, tetapi isi kategori melebihi batas teks server (5.000 karakter). Pisahkan ke kategori baru atau perbarui skema PocketBase."
            }
            lower.contains("http 403") || lower.contains("http 401") -> {
                if (isEn) "Saved locally, but server denied access. Check PocketBase API rules."
                else "Tersimpan di perangkat, tetapi akses ke server ditolak. Periksa izin API PocketBase."
            }
            else -> {
                if (isEn) "Saved locally, failed to sync to server. Will auto-retry on next sync."
                else "Tersimpan di perangkat, tetapi gagal sinkron ke server. Akan otomatis dikirim ulang saat sinkronisasi."
            }
        }
    }

    private suspend fun loadLatestKesepakatanCategoryFromDb(fallback: KesepakatanCategory): KesepakatanCategory {
        val fromDb = repository.getSharedJournalNoteById(fallback.id)
            ?.let { KesepakatanBersamaHelper.fromMirrorNote(it) }
        return fromDb ?: kesepakatanCategories.value.firstOrNull { it.id == fallback.id } ?: fallback
    }

    fun saveKesepakatanCategory(
        existingCategory: KesepakatanCategory? = null,
        name: String,
        description: String = "",
        onResult: (Boolean, String, Long?) -> Unit = { _, _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        if (!isCurrentUserAllowedToManageKesepakatan()) {
            onResult(
                false,
                if (isEn) "Only School Admin or Main Sub-Admin Wali can edit agreements."
                else "Hanya Admin Sekolah atau Wali Asuh Admin Utama yang dapat mengelola kesepakatan.",
                null
            )
            return
        }
        val cleanName = name.trim()
        val cleanDesc = description.trim()
        if (cleanName.isBlank()) {
            onResult(
                false,
                if (isEn) "Category name is required." else "Nama kategori kesepakatan wajib diisi.",
                null
            )
            return
        }

        val schoolId = _schoolProfile.value.tenantCode.trim().ifBlank { "SRT1-KDR" }
        val authorUser = _currentUsername.value?.trim().orEmpty()
        val editorName = currentKesepakatanEditorDisplayName()
        val nextOrder = (kesepakatanCategories.value.maxOfOrNull { it.sortOrder } ?: 0) + 1

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val updatedCategory = if (existingCategory != null) {
                val latest = loadLatestKesepakatanCategoryFromDb(existingCategory)
                latest.copy(
                    name = cleanName,
                    description = cleanDesc,
                    updatedAt = maxOf(now, latest.updatedAt + 1L),
                    updatedByName = editorName
                )
            } else {
                val deterministicId = PocketBaseIdCodec.stablePositiveHash(
                    "kesepakatan_cat:$schoolId:$authorUser:$now:${cleanName.lowercase()}"
                )
                KesepakatanCategory(
                    id = deterministicId,
                    schoolId = schoolId,
                    name = cleanName,
                    description = cleanDesc,
                    sortOrder = nextOrder,
                    clauses = emptyList(),
                    deletedClauseIds = emptyList(),
                    createdAt = now,
                    createdByName = editorName,
                    updatedAt = now,
                    updatedByName = editorName
                )
            }
            val mirrorNote = KesepakatanBersamaHelper.toMirrorNote(
                category = updatedCategory,
                authorUsername = authorUser,
                isDeleted = false
            )
            repository.insertSharedJournalNote(mirrorNote)

            var syncWarning: String? = null
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                val (uploaded, errDetail) = PocketBaseSyncManager.uploadSingleSharedJournalNoteWithDetail(
                    getApplication(),
                    mirrorNote
                )
                if (!uploaded) {
                    syncWarning = formatKesepakatanSyncWarning(errDetail, isEn)
                }
            }
            onResult(
                true,
                syncWarning ?: if (existingCategory != null) {
                    if (isEn) "Agreement category updated!" else "Kategori kesepakatan berhasil diperbarui!"
                } else {
                    if (isEn) "Agreement category created!" else "Kategori kesepakatan berhasil ditambahkan!"
                },
                updatedCategory.id
            )
        }
    }

    fun deleteKesepakatanCategory(
        category: KesepakatanCategory,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        if (!isCurrentUserAllowedToManageKesepakatan()) {
            onResult(
                false,
                if (isEn) "Only School Admin or Main Sub-Admin Wali can delete agreements."
                else "Hanya Admin Sekolah atau Wali Asuh Admin Utama yang dapat menghapus kategori."
            )
            return
        }
        val authorUser = _currentUsername.value?.trim().orEmpty()
        val editorName = currentKesepakatanEditorDisplayName()
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val latest = loadLatestKesepakatanCategoryFromDb(category)
            val deletedCategory = latest.copy(
                updatedAt = maxOf(now, latest.updatedAt + 1L),
                updatedByName = editorName
            )
            val mirrorNote = KesepakatanBersamaHelper.toMirrorNote(
                category = deletedCategory,
                authorUsername = authorUser,
                isDeleted = true
            )
            repository.insertSharedJournalNote(mirrorNote)

            var syncWarning: String? = null
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                val (uploaded, errDetail) = PocketBaseSyncManager.uploadSingleSharedJournalNoteWithDetail(
                    getApplication(),
                    mirrorNote
                )
                if (!uploaded) {
                    syncWarning = formatKesepakatanSyncWarning(errDetail, isEn)
                }
            }
            onResult(
                true,
                syncWarning ?: if (isEn) "Category deleted." else "Kategori kesepakatan dihapus."
            )
        }
    }

    fun saveKesepakatanBab(
        category: KesepakatanCategory,
        existingBab: KesepakatanBab? = null,
        numberLabel: String,
        title: String,
        onResult: (Boolean, String, String?) -> Unit = { _, _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        if (!isCurrentUserAllowedToManageKesepakatan()) {
            onResult(
                false,
                if (isEn) "Only School Admin or Main Sub-Admin Wali can manage chapters."
                else "Hanya Admin Sekolah atau Wali Asuh Admin Utama yang dapat mengelola BAB.",
                null
            )
            return
        }
        val cleanTitle = title.trim()
        val authorUser = _currentUsername.value?.trim().orEmpty()
        val editorName = currentKesepakatanEditorDisplayName()

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val latestCategory = loadLatestKesepakatanCategoryFromDb(category)
            val cleanNumber = numberLabel.trim().ifBlank {
                existingBab?.numberLabel
                    ?: KesepakatanBersamaHelper.nextSuggestedBabLabel(latestCategory.babs, isEn)
            }
            if (cleanNumber.isBlank() && cleanTitle.isBlank()) {
                onResult(
                    false,
                    if (isEn) "Chapter number or title is required." else "Nomor atau judul BAB wajib diisi.",
                    null
                )
                return@launch
            }
            val parsedOrder = KesepakatanBersamaHelper.parseBabNumber(cleanNumber)
            val nextOrder = parsedOrder ?: ((latestCategory.babs.maxOfOrNull { it.sortOrder } ?: 0) + 1)

            val savedBabId: String
            val updatedBabs = if (existingBab != null) {
                savedBabId = existingBab.id
                var matched = false
                val mapped = latestCategory.babs.map { item ->
                    if (item.id == existingBab.id) {
                        matched = true
                        item.copy(
                            numberLabel = cleanNumber,
                            title = cleanTitle,
                            sortOrder = nextOrder,
                            updatedAt = maxOf(now, item.updatedAt + 1L),
                            updatedByName = editorName
                        )
                    } else item
                }
                if (matched) mapped else mapped + existingBab.copy(
                    numberLabel = cleanNumber,
                    title = cleanTitle,
                    sortOrder = nextOrder,
                    updatedAt = maxOf(now, existingBab.updatedAt + 1L),
                    updatedByName = editorName
                )
            } else {
                val newBab = KesepakatanBab(
                    id = "bab_${now}_${java.util.UUID.randomUUID().toString().take(6)}",
                    numberLabel = cleanNumber,
                    title = cleanTitle,
                    sortOrder = nextOrder,
                    createdAt = now,
                    createdByName = editorName,
                    updatedAt = now,
                    updatedByName = editorName
                )
                savedBabId = newBab.id
                latestCategory.babs + newBab
            }

            val updatedCategory = latestCategory.copy(
                babs = KesepakatanBersamaHelper.sortBabs(updatedBabs),
                updatedAt = maxOf(now, latestCategory.updatedAt + 1L),
                updatedByName = editorName
            )
            val mirrorNote = KesepakatanBersamaHelper.toMirrorNote(
                category = updatedCategory,
                authorUsername = authorUser,
                isDeleted = false
            )
            repository.insertSharedJournalNote(mirrorNote)

            var syncWarning: String? = null
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                val (uploaded, errDetail) = PocketBaseSyncManager.uploadSingleSharedJournalNoteWithDetail(
                    getApplication(),
                    mirrorNote
                )
                if (!uploaded) {
                    syncWarning = formatKesepakatanSyncWarning(errDetail, isEn)
                }
            }
            onResult(
                true,
                syncWarning ?: if (existingBab != null) {
                    if (isEn) "Chapter updated!" else "BAB berhasil diperbarui!"
                } else {
                    if (isEn) "New chapter added!" else "BAB baru berhasil ditambahkan!"
                },
                savedBabId
            )
        }
    }

    fun deleteKesepakatanBab(
        category: KesepakatanCategory,
        babId: String,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        if (!isCurrentUserAllowedToManageKesepakatan()) {
            onResult(
                false,
                if (isEn) "Only School Admin or Main Sub-Admin Wali can delete chapters."
                else "Hanya Admin Sekolah atau Wali Asuh Admin Utama yang dapat menghapus BAB."
            )
            return
        }
        val authorUser = _currentUsername.value?.trim().orEmpty()
        val editorName = currentKesepakatanEditorDisplayName()

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val latestCategory = loadLatestKesepakatanCategoryFromDb(category)
            val updatedDeletedBabIds = (latestCategory.deletedBabIds + babId).distinct()
            val detachedClauses = latestCategory.clauses.map { clause ->
                if (clause.babId == babId) {
                    clause.copy(
                        babId = "",
                        updatedAt = maxOf(now, clause.updatedAt + 1L),
                        updatedByName = editorName
                    )
                } else clause
            }
            val updatedCategory = latestCategory.copy(
                babs = latestCategory.babs.filterNot { it.id == babId },
                deletedBabIds = updatedDeletedBabIds,
                clauses = detachedClauses,
                updatedAt = maxOf(now, latestCategory.updatedAt + 1L),
                updatedByName = editorName
            )
            val mirrorNote = KesepakatanBersamaHelper.toMirrorNote(
                category = updatedCategory,
                authorUsername = authorUser,
                isDeleted = false
            )
            repository.insertSharedJournalNote(mirrorNote)

            var syncWarning: String? = null
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                val (uploaded, errDetail) = PocketBaseSyncManager.uploadSingleSharedJournalNoteWithDetail(
                    getApplication(),
                    mirrorNote
                )
                if (!uploaded) {
                    syncWarning = formatKesepakatanSyncWarning(errDetail, isEn)
                }
            }
            onResult(
                true,
                syncWarning ?: if (isEn) "Chapter deleted. Articles remain safe under General."
                else "BAB dihapus. Pasal di dalamnya tetap aman di bagian Ketentuan Umum."
            )
        }
    }

    fun saveKesepakatanClause(
        category: KesepakatanCategory,
        existingClause: KesepakatanClause? = null,
        numberLabel: String,
        title: String = "",
        content: String,
        babId: String = existingClause?.babId.orEmpty(),
        points: List<KesepakatanClausePoint> = existingClause?.points.orEmpty(),
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        if (!isCurrentUserAllowedToManageKesepakatan()) {
            onResult(
                false,
                if (isEn) "Only School Admin or Main Sub-Admin Wali can edit articles."
                else "Hanya Admin Sekolah atau Wali Asuh Admin Utama yang dapat mengubah pasal."
            )
            return
        }
        val cleanContent = content.trim()
        val cleanPoints = KesepakatanBersamaHelper.normalizePoints(points)
        if (cleanContent.isBlank() && cleanPoints.isEmpty()) {
            onResult(
                false,
                if (isEn) "Article content or at least one point (1) is required."
                else "Isi pasal atau minimal 1 poin/ayat wajib ditulis."
            )
            return
        }
        val cleanTitle = title.trim()
        val cleanBabId = babId.trim()
        val authorUser = _currentUsername.value?.trim().orEmpty()
        val editorName = currentKesepakatanEditorDisplayName()

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val latestCategory = loadLatestKesepakatanCategoryFromDb(category)
            val validBabIds = latestCategory.babs.map { it.id }.toSet()
            val safeBabId = if (cleanBabId.isNotBlank() && cleanBabId in validBabIds) cleanBabId else ""
            val babLabelById = latestCategory.babs.associate { it.id to it.displayHeader }
            val cleanNumber = numberLabel.trim().ifBlank {
                existingClause?.numberLabel
                    ?: KesepakatanBersamaHelper.nextSuggestedClauseLabel(latestCategory.clauses, isEn)
            }
            val parsedClauseOrder = KesepakatanBersamaHelper.parseClauseNumber(cleanNumber)
                ?: ((latestCategory.clauses.maxOfOrNull { it.sortOrder } ?: 0) + 1)
            val updatedClauses = if (existingClause != null) {
                var matched = false
                val mapped = latestCategory.clauses.map { item ->
                    if (item.id == existingClause.id) {
                        matched = true
                        KesepakatanBersamaHelper.applyClauseEdit(
                            existing = item,
                            newNumberLabel = cleanNumber,
                            newTitle = cleanTitle,
                            newContent = cleanContent,
                            editorName = editorName,
                            now = now,
                            newBabId = safeBabId,
                            newPoints = cleanPoints,
                            babLabelById = babLabelById
                        ).copy(sortOrder = parsedClauseOrder)
                    } else {
                        item
                    }
                }
                if (matched) mapped else mapped + KesepakatanBersamaHelper.applyClauseEdit(
                    existing = existingClause,
                    newNumberLabel = cleanNumber,
                    newTitle = cleanTitle,
                    newContent = cleanContent,
                    editorName = editorName,
                    now = now,
                    newBabId = safeBabId,
                    newPoints = cleanPoints,
                    babLabelById = babLabelById
                ).copy(sortOrder = parsedClauseOrder)
            } else {
                val newClause = KesepakatanClause(
                    id = "cls_${now}_${java.util.UUID.randomUUID().toString().take(6)}",
                    babId = safeBabId,
                    numberLabel = cleanNumber,
                    title = cleanTitle,
                    content = cleanContent,
                    points = cleanPoints,
                    sortOrder = parsedClauseOrder,
                    createdAt = now,
                    createdByName = editorName,
                    updatedAt = now,
                    updatedByName = editorName,
                    revisions = emptyList()
                )
                latestCategory.clauses + newClause
            }

            val updatedCategory = latestCategory.copy(
                clauses = KesepakatanBersamaHelper.sortClauses(updatedClauses),
                updatedAt = maxOf(now, latestCategory.updatedAt + 1L),
                updatedByName = editorName
            )
            val mirrorNote = KesepakatanBersamaHelper.toMirrorNote(
                category = updatedCategory,
                authorUsername = authorUser,
                isDeleted = false
            )
            repository.insertSharedJournalNote(mirrorNote)

            var syncWarning: String? = null
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                val (uploaded, errDetail) = PocketBaseSyncManager.uploadSingleSharedJournalNoteWithDetail(
                    getApplication(),
                    mirrorNote
                )
                if (!uploaded) {
                    syncWarning = formatKesepakatanSyncWarning(errDetail, isEn)
                }
            }
            onResult(
                true,
                syncWarning ?: if (existingClause != null) {
                    if (isEn) "Article updated & previous version saved to history!"
                    else "Pasal diperbarui & versi sebelumnya tersimpan di riwayat!"
                } else {
                    if (isEn) "Article added!" else "Pasal baru berhasil ditambahkan!"
                }
            )
        }
    }

    fun deleteKesepakatanClause(
        category: KesepakatanCategory,
        clauseId: String,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        if (!isCurrentUserAllowedToManageKesepakatan()) {
            onResult(
                false,
                if (isEn) "Only School Admin or Main Sub-Admin Wali can delete articles."
                else "Hanya Admin Sekolah atau Wali Asuh Admin Utama yang dapat menghapus pasal."
            )
            return
        }
        val authorUser = _currentUsername.value?.trim().orEmpty()
        val editorName = currentKesepakatanEditorDisplayName()

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val latestCategory = loadLatestKesepakatanCategoryFromDb(category)
            val updatedDeletedIds = (latestCategory.deletedClauseIds + clauseId).distinct()
            val updatedCategory = latestCategory.copy(
                clauses = latestCategory.clauses.filterNot { it.id == clauseId },
                deletedClauseIds = updatedDeletedIds,
                updatedAt = maxOf(now, latestCategory.updatedAt + 1L),
                updatedByName = editorName
            )
            val mirrorNote = KesepakatanBersamaHelper.toMirrorNote(
                category = updatedCategory,
                authorUsername = authorUser,
                isDeleted = false
            )
            repository.insertSharedJournalNote(mirrorNote)

            var syncWarning: String? = null
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                val (uploaded, errDetail) = PocketBaseSyncManager.uploadSingleSharedJournalNoteWithDetail(
                    getApplication(),
                    mirrorNote
                )
                if (!uploaded) {
                    syncWarning = formatKesepakatanSyncWarning(errDetail, isEn)
                }
            }
            onResult(
                true,
                syncWarning ?: if (isEn) "Article deleted." else "Pasal dihapus."
            )
        }
    }

    suspend fun prepareLocalJournalImageAttachment(uri: Uri): JournalImageAttachment? =
        withContext(Dispatchers.IO) {
            val appContext = getApplication<Application>()
            val bytes = WaliGalleryMediaHelper.compressGalleryPhotoBytes(appContext, uri)
                ?: return@withContext null
            val dir = java.io.File(appContext.filesDir, "journal_images").apply { mkdirs() }
            val fileName = "jrn_${System.currentTimeMillis()}_${java.util.UUID.randomUUID().toString().take(6)}.webp"
            val target = java.io.File(dir, fileName)
            target.writeBytes(bytes)
            JournalImageAttachment(
                localPath = target.absolutePath
            )
        }

    fun saveSharedJournalNote(
        existingNote: SharedJournalNote? = null,
        category: String = SharedJournalHelper.CATEGORY_JURNAL,
        title: String,
        content: String,
        checklistJson: String = "",
        imageUrlsJson: String = "",
        isPinned: Boolean = false,
        silent: Boolean = false,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        val cleanTitle = title.trim()
        val cleanContent = content.trim()
        val cleanChecklist = SharedJournalHelper.serializeChecklist(
            SharedJournalHelper.parseChecklist(checklistJson).filter { it.text.isNotBlank() }
        )
        val cleanImages = SharedJournalHelper.serializeImages(
            SharedJournalHelper.parseImages(imageUrlsJson)
        )
        val hasChecklistContent = SharedJournalHelper.parseChecklist(cleanChecklist).isNotEmpty()
        val hasImageContent = SharedJournalHelper.parseImages(cleanImages).isNotEmpty()

        if (cleanTitle.isBlank() && cleanContent.isBlank() && !hasChecklistContent && !hasImageContent) {
            onResult(
                false,
                if (isEn) "Write a title, note, checklist, or attach a photo first."
                else "Isi judul, catatan, daftar centang, atau unggah gambar terlebih dahulu."
            )
            return
        }

        val isAdminUser = _currentUserRole.value == UserRole.ADMIN || _currentUserRole.value == UserRole.SUPERADMIN
        if (existingNote != null && !SharedJournalHelper.canManageNote(
                note = existingNote,
                currentUsername = _currentUsername.value,
                currentWaliName = _waliName.value,
                isAdmin = isAdminUser,
                isAnakSuperAdmin = isAnakSuperAdmin.value,
                isAnakAdminSekolah = isAnakAdminSekolah.value
            )
        ) {
            onResult(
                false,
                if (isEn) "Only the author or Admin can edit this entry."
                else "Hanya pembuat catatan atau Admin yang dapat mengubah data ini."
            )
            return
        }

        val schoolId = _schoolProfile.value.tenantCode.trim().ifBlank { "SRT1-KDR" }
        val authorUser = _currentUsername.value?.trim().orEmpty()
        val authorDisplay = _waliName.value.trim().ifBlank { "Wali Asuh" }
        val normalizedCategory = SharedJournalHelper.normalizeCategory(category)

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val saved = if (existingNote != null) {
                val updated = existingNote.copy(
                    category = normalizedCategory,
                    title = cleanTitle,
                    content = cleanContent,
                    checklistJson = cleanChecklist,
                    imageUrlsJson = cleanImages,
                    isPinned = isPinned,
                    isDeleted = false,
                    updatedAt = maxOf(now, existingNote.updatedAt + 1L)
                )
                repository.updateSharedJournalNote(updated)
                updated
            } else {
                val deterministicId = PocketBaseIdCodec.stablePositiveHash(
                    "shared_journal:$schoolId:$authorUser:$now:${cleanTitle.hashCode()}:${cleanContent.hashCode()}"
                )
                val inserted = SharedJournalNote(
                    id = deterministicId,
                    schoolId = schoolId,
                    category = normalizedCategory,
                    title = cleanTitle,
                    content = cleanContent,
                    checklistJson = cleanChecklist,
                    imageUrlsJson = cleanImages,
                    isPinned = isPinned,
                    authorUsername = authorUser,
                    authorName = authorDisplay,
                    isDeleted = false,
                    createdAt = now,
                    updatedAt = now
                )
                repository.insertSharedJournalNote(inserted)
                inserted
            }

            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                val withUploadedImages = PocketBaseSyncManager.uploadPendingSharedJournalImages(getApplication(), saved)
                val finalToSync = if (withUploadedImages != null && withUploadedImages.imageUrlsJson != saved.imageUrlsJson) {
                    repository.updateSharedJournalNote(withUploadedImages)
                    withUploadedImages
                } else {
                    saved
                }
                PocketBaseSyncManager.uploadSingleSharedJournalNote(getApplication(), finalToSync)
            }
            onResult(
                true,
                if (silent) ""
                else if (normalizedCategory == SharedJournalHelper.CATEGORY_PRIBADI) {
                    if (isEn) "Private note saved!" else "Catatan pribadi tersimpan!"
                } else {
                    if (isEn) "Journal note & rule saved!" else "Catatan jurnal & aturan tersimpan!"
                }
            )
        }
    }

    fun toggleSharedJournalChecklistItem(
        note: SharedJournalNote,
        itemId: String,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        val isAdminUser = _currentUserRole.value == UserRole.ADMIN || _currentUserRole.value == UserRole.SUPERADMIN
        if (!SharedJournalHelper.canManageNote(
                note = note,
                currentUsername = _currentUsername.value,
                currentWaliName = _waliName.value,
                isAdmin = isAdminUser,
                isAnakSuperAdmin = isAnakSuperAdmin.value,
                isAnakAdminSekolah = isAnakAdminSekolah.value
            )
        ) {
            onResult(
                false,
                if (isEn) "Only the author or Admin can update checklist items."
                else "Hanya pembuat catatan atau Admin yang dapat mencentang item."
            )
            return
        }
        val items = SharedJournalHelper.parseChecklist(note.checklistJson)
        if (items.none { it.id == itemId }) return
        val updatedItems = items.map { item ->
            if (item.id == itemId) item.copy(isChecked = !item.isChecked) else item
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val updated = note.copy(
                checklistJson = SharedJournalHelper.serializeChecklist(updatedItems),
                updatedAt = maxOf(now, note.updatedAt + 1L)
            )
            repository.updateSharedJournalNote(updated)
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSingleSharedJournalNote(getApplication(), updated)
            }
            onResult(true, "")
        }
    }

    fun toggleSharedJournalNotePin(
        note: SharedJournalNote,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        val isAdminUser = _currentUserRole.value == UserRole.ADMIN || _currentUserRole.value == UserRole.SUPERADMIN
        if (!SharedJournalHelper.canManageNote(
                note = note,
                currentUsername = _currentUsername.value,
                currentWaliName = _waliName.value,
                isAdmin = isAdminUser,
                isAnakSuperAdmin = isAnakSuperAdmin.value,
                isAnakAdminSekolah = isAnakAdminSekolah.value
            )
        ) {
            onResult(
                false,
                if (isEn) "Only the author or Admin can pin/unpin."
                else "Hanya pembuat catatan atau Admin yang dapat menyematkan."
            )
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val updated = note.copy(
                isPinned = !note.isPinned,
                updatedAt = maxOf(now, note.updatedAt + 1L)
            )
            repository.updateSharedJournalNote(updated)
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSingleSharedJournalNote(getApplication(), updated)
            }
            val msg = if (updated.isPinned) {
                if (isEn) "Pinned to top." else "Disematkan di paling atas."
            } else {
                if (isEn) "Unpinned." else "Semat dilepas."
            }
            onResult(true, msg)
        }
    }

    fun deleteSharedJournalNote(
        note: SharedJournalNote,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        val isAdminUser = _currentUserRole.value == UserRole.ADMIN || _currentUserRole.value == UserRole.SUPERADMIN
        if (!SharedJournalHelper.canManageNote(
                note = note,
                currentUsername = _currentUsername.value,
                currentWaliName = _waliName.value,
                isAdmin = isAdminUser,
                isAnakSuperAdmin = isAnakSuperAdmin.value,
                isAnakAdminSekolah = isAnakAdminSekolah.value
            )
        ) {
            onResult(
                false,
                if (isEn) "Only the author or Admin can delete."
                else "Hanya pembuat catatan atau Admin yang dapat menghapus."
            )
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val deleted = note.copy(
                isDeleted = true,
                updatedAt = maxOf(now, note.updatedAt + 1L)
            )
            repository.updateSharedJournalNote(deleted)
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSingleSharedJournalNote(getApplication(), deleted)
            }
            onResult(
                true,
                if (isEn) "Entry deleted." else "Catatan berhasil dihapus."
            )
        }
    }

    // --- Serah Terima Shift Wali Asuh (Draft & Laporan Sinkron Antar Perangkat) ---

    val shiftHandovers: StateFlow<List<ShiftHandoverReport>> = combine(
        repository.allShiftHandovers,
        _schoolProfile
    ) { list, profile ->
        val activeSchool = profile.tenantCode.trim().ifBlank { "SRT1-KDR" }
        list.filter { item ->
            !item.isDeleted && item.schoolId.equals(activeSchool, ignoreCase = true)
        }.sortedWith(
            compareByDescending<ShiftHandoverReport> { it.reportDateMillis }
                .thenByDescending { it.updatedAt }
                .thenByDescending { it.createdAt }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private suspend fun purgeExpiredShiftHandoversForSchool(
        schoolId: String,
        nowMillis: Long = System.currentTimeMillis()
    ) {
        val cleanSchoolId = schoolId.trim().ifBlank { "SRT1-KDR" }
        val expiredIds = repository.getAllShiftHandoversIncludingDeletedList()
            .filter {
                it.schoolId.equals(cleanSchoolId, ignoreCase = true) &&
                    ShiftHandoverHelper.isExpiredForRetention(it, nowMillis)
            }
            .map { it.id }
        if (expiredIds.isNotEmpty()) {
            repository.deleteShiftHandoversByIds(expiredIds)
        }
        if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
            PocketBaseSyncManager.purgeExpiredShiftHandovers(
                context = getApplication(),
                schoolId = cleanSchoolId,
                repository = repository,
                nowMillis = nowMillis
            )
        }
    }

    fun syncShiftHandoversOnlineQuietly(onComplete: () -> Unit = {}) {
        val schoolId = _schoolProfile.value.tenantCode.trim().ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            purgeExpiredShiftHandoversForSchool(schoolId)
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.syncShiftHandoversOnlineQuietly(
                    context = getApplication(),
                    schoolId = schoolId,
                    repository = repository
                )
            }
            onComplete()
        }
    }

    fun saveShiftHandover(
        existing: ShiftHandoverReport? = null,
        monthKey: String,
        day: Int,
        handoverType: String,
        status: String,
        title: String,
        schoolName: String,
        serviceUnit: String,
        dateLabel: String,
        handoverTime: String,
        fromShiftLabel: String,
        toShiftLabel: String,
        totalStudents: Int,
        presentStudents: Int,
        sickStudentsCount: Int,
        fastingStudentsCount: Int,
        payload: ShiftHandoverPayload,
        silent: Boolean = false,
        onResult: (Boolean, String, ShiftHandoverReport?) -> Unit = { _, _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        val schoolId = _schoolProfile.value.tenantCode.trim().ifBlank { "SRT1-KDR" }
        val maxDay = WaliScheduleHelper.daysInMonth(monthKey)
        val safeDay = day.coerceIn(1, maxDay)
        val cleanType = ShiftHandoverHelper.normalizeType(handoverType)
        val cleanStatus = ShiftHandoverHelper.normalizeStatus(status)
        val cleanTitle = title.trim().ifBlank { ShiftHandoverHelper.defaultTitleForType(cleanType) }
        val cleanSchool = schoolName.trim().ifBlank {
            _schoolProfile.value.schoolName.ifBlank { _schoolProfile.value.shortName }.uppercase()
        }
        val cleanUnit = serviceUnit.trim().ifBlank { "Pelayanan Wali Asuh" }
        val cleanDate = dateLabel.trim().ifBlank { ShiftHandoverHelper.formatFullIndonesianDate(monthKey, safeDay) }
        val cleanTime = handoverTime.trim().ifBlank { ShiftHandoverHelper.defaultTimeForType(cleanType) }
        val actorUser = _currentUsername.value?.trim().orEmpty()
        val actorName = _waliName.value.trim().ifBlank {
            if (_currentUserRole.value == UserRole.ADMIN) _schoolProfile.value.adminName.ifBlank { "Admin Sekolah" }
            else "Wali Asuh"
        }

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val reportMillis = ShiftHandoverHelper.dateMillisFor(monthKey, safeDay)
            val cleanFollowUp = payload.followUpNotes.trim()
            var effectivePayload = payload
            var syncedShiftMsgSaved = false

            if (payload.autoSyncShiftMessage && cleanFollowUp.isNotBlank()) {
                val targetShift = ShiftHandoverHelper.resolveTargetShiftMessageLabel(cleanType, toShiftLabel)
                val msgTitle = "Tindak Lanjut: $cleanTitle"
                val existingMsg = payload.syncedShiftMessageId
                    .takeIf { it > 0L }
                    ?.let { repository.getShiftMessageById(it) }

                val savedShiftMsg = if (existingMsg != null) {
                    val updatedMsg = existingMsg.copy(
                        title = msgTitle,
                        followUpDate = reportMillis,
                        shift = targetShift,
                        targetWali = "Semua Wali Asuh",
                        messageContent = cleanFollowUp,
                        senderName = actorName
                    )
                    repository.updateShiftMessage(updatedMsg)
                    updatedMsg
                } else {
                    val newMsgId = payload.syncedShiftMessageId.takeIf { it > 0L }
                        ?: PocketBaseSyncManager.generateCloudSafeId()
                    val newMsg = ShiftMessage(
                        id = newMsgId,
                        title = msgTitle,
                        followUpDate = reportMillis,
                        shift = targetShift,
                        targetWali = "Semua Wali Asuh",
                        messageContent = cleanFollowUp,
                        priority = "SEDANG",
                        senderName = actorName,
                        createdAt = now,
                        isCompleted = false,
                        schoolId = schoolId
                    )
                    val insertedMsgId = repository.insertShiftMessage(newMsg)
                    newMsg.copy(id = insertedMsgId)
                }

                if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                    PocketBaseSyncManager.uploadSingleShiftMessage(getApplication(), savedShiftMsg)
                }
                effectivePayload = payload.copy(syncedShiftMessageId = savedShiftMsg.id)
                syncedShiftMsgSaved = true
            }

            val serializedPayload = ShiftHandoverHelper.serializePayload(effectivePayload)
            val saved = if (existing != null) {
                val updated = existing.copy(
                    monthKey = monthKey,
                    day = safeDay,
                    reportDateMillis = reportMillis,
                    handoverType = cleanType,
                    status = cleanStatus,
                    title = cleanTitle,
                    schoolName = cleanSchool,
                    serviceUnit = cleanUnit,
                    dateLabel = cleanDate,
                    handoverTime = cleanTime,
                    fromShiftLabel = fromShiftLabel.trim(),
                    toShiftLabel = toShiftLabel.trim(),
                    totalStudents = totalStudents.coerceAtLeast(0),
                    presentStudents = presentStudents.coerceAtLeast(0),
                    sickStudentsCount = sickStudentsCount.coerceAtLeast(0),
                    fastingStudentsCount = fastingStudentsCount.coerceAtLeast(0),
                    payloadJson = serializedPayload,
                    lastEditedBy = actorName,
                    isDeleted = false,
                    updatedAt = maxOf(now, existing.updatedAt + 1L)
                )
                repository.updateShiftHandover(updated)
                updated
            } else {
                val deterministicId = PocketBaseIdCodec.stablePositiveHash(
                    "shift_handover:$schoolId:$monthKey:$safeDay:$cleanType:$actorUser:$now"
                )
                val inserted = ShiftHandoverReport(
                    id = deterministicId,
                    schoolId = schoolId,
                    monthKey = monthKey,
                    day = safeDay,
                    reportDateMillis = reportMillis,
                    handoverType = cleanType,
                    status = cleanStatus,
                    title = cleanTitle,
                    schoolName = cleanSchool,
                    serviceUnit = cleanUnit,
                    dateLabel = cleanDate,
                    handoverTime = cleanTime,
                    fromShiftLabel = fromShiftLabel.trim(),
                    toShiftLabel = toShiftLabel.trim(),
                    totalStudents = totalStudents.coerceAtLeast(0),
                    presentStudents = presentStudents.coerceAtLeast(0),
                    sickStudentsCount = sickStudentsCount.coerceAtLeast(0),
                    fastingStudentsCount = fastingStudentsCount.coerceAtLeast(0),
                    payloadJson = serializedPayload,
                    authorUsername = actorUser,
                    authorName = actorName,
                    lastEditedBy = actorName,
                    isDeleted = false,
                    createdAt = now,
                    updatedAt = now
                )
                repository.insertShiftHandover(inserted)
                inserted
            }

            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSingleShiftHandover(getApplication(), saved)
            }
            val msg = when {
                silent -> ""
                cleanStatus == ShiftHandoverHelper.STATUS_FINAL -> {
                    if (syncedShiftMsgSaved) {
                        if (isEn) "Handover finalized & saved to Next Shift Messages!"
                        else "Laporan selesai & catatan tersimpan ke Pesan Shift Berikutnya!"
                    } else {
                        if (isEn) "Shift handover report finalized & synced!"
                        else "Laporan serah terima shift selesai & tersinkron!"
                    }
                }
                else -> {
                    if (syncedShiftMsgSaved) {
                        if (isEn) "Draft saved & follow-up sent to Next Shift Messages!"
                        else "Draft tersimpan & catatan dikirim ke Pesan Shift Berikutnya!"
                    } else {
                        if (isEn) "Draft saved & synced to cloud!"
                        else "Draft serah terima tersimpan & disinkronkan!"
                    }
                }
            }
            onResult(true, msg, saved)
        }
    }

    fun deleteShiftHandover(
        report: ShiftHandoverReport,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val deleted = report.copy(
                isDeleted = true,
                updatedAt = maxOf(now, report.updatedAt + 1L)
            )
            repository.updateShiftHandover(deleted)
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSingleShiftHandover(getApplication(), deleted)
            }
            onResult(
                true,
                if (isEn) "Handover report deleted." else "Laporan serah terima berhasil dihapus."
            )
        }
    }

    // --- Kalender Akademik & Agenda Sekolah (Libur Nasional + Kalender Jawa/Hijriyah + Catatan Sekolah) ---

    val schoolCalendarNotes: StateFlow<List<SchoolCalendarNote>> = combine(
        repository.allSchoolCalendarNotes,
        _schoolProfile
    ) { list, profile ->
        val activeSchool = profile.tenantCode.trim().ifBlank { "SRT1-KDR" }
        list.filter { item ->
            !item.isDeleted && item.schoolId.equals(activeSchool, ignoreCase = true)
        }.sortedWith(
            compareBy<SchoolCalendarNote> { it.dateKey }
                .thenByDescending { it.updatedAt }
                .thenByDescending { it.createdAt }
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun syncSchoolCalendarNotesOnlineQuietly() {
        val schoolId = _schoolProfile.value.tenantCode.trim().ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.syncSchoolCalendarNotesOnlineQuietly(
                    context = getApplication(),
                    schoolId = schoolId,
                    repository = repository
                )
            }
        }
    }

    fun saveSchoolCalendarNote(
        existingNote: SchoolCalendarNote? = null,
        dateKey: String,
        dateMillis: Long,
        category: String = SchoolCalendarHelper.CATEGORY_AGENDA_SEKOLAH,
        title: String,
        description: String,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        val cleanDateKey = dateKey.trim()
        val cleanTitle = title.trim()
        val cleanDescription = description.trim()
        if (cleanDateKey.isBlank()) {
            onResult(
                false,
                if (isEn) "Please choose a calendar date." else "Pilih tanggal kalender terlebih dahulu."
            )
            return
        }
        if (cleanTitle.isBlank() && cleanDescription.isBlank()) {
            onResult(
                false,
                if (isEn) "Please enter a title or note description."
                else "Isi judul atau keterangan agenda/catatan terlebih dahulu."
            )
            return
        }
        val isAdminUser = _currentUserRole.value == UserRole.ADMIN || _currentUserRole.value == UserRole.SUPERADMIN
        if (existingNote != null && !SchoolCalendarHelper.canManageNote(
                note = existingNote,
                currentUsername = _currentUsername.value,
                currentWaliName = _waliName.value,
                isAdmin = isAdminUser,
                isAnakSuperAdmin = isAnakSuperAdmin.value,
                isAnakAdminSekolah = isAnakAdminSekolah.value
            )
        ) {
            onResult(
                false,
                if (isEn) "Only the author or Admin can edit this agenda."
                else "Hanya pembuat catatan atau Admin yang dapat mengubah agenda ini."
            )
            return
        }

        val effectiveTitle = cleanTitle.ifBlank { cleanDescription.take(48) }
        val effectiveDescription = cleanDescription.ifBlank { cleanTitle }
        val schoolId = _schoolProfile.value.tenantCode.trim().ifBlank { "SRT1-KDR" }
        val authorUser = _currentUsername.value?.trim().orEmpty()
        val authorDisplay = _waliName.value.trim().ifBlank {
            if (_currentUserRole.value == UserRole.ADMIN) _schoolProfile.value.adminName.ifBlank { "Admin Sekolah" }
            else "Wali Asuh"
        }
        val normalizedCategory = SchoolCalendarHelper.normalizeCategory(category)

        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val saved = if (existingNote != null) {
                val updated = existingNote.copy(
                    dateKey = cleanDateKey,
                    dateMillis = dateMillis,
                    category = normalizedCategory,
                    title = effectiveTitle,
                    description = effectiveDescription,
                    isDeleted = false,
                    updatedAt = maxOf(now, existingNote.updatedAt + 1L)
                )
                repository.updateSchoolCalendarNote(updated)
                updated
            } else {
                val deterministicId = PocketBaseIdCodec.stablePositiveHash(
                    "school_cal:$schoolId:$cleanDateKey:$authorUser:$now:${effectiveTitle.hashCode()}"
                )
                val inserted = SchoolCalendarNote(
                    id = deterministicId,
                    schoolId = schoolId,
                    dateKey = cleanDateKey,
                    dateMillis = dateMillis,
                    category = normalizedCategory,
                    title = effectiveTitle,
                    description = effectiveDescription,
                    authorUsername = authorUser,
                    authorName = authorDisplay,
                    isDeleted = false,
                    createdAt = now,
                    updatedAt = now
                )
                repository.insertSchoolCalendarNote(inserted)
                inserted
            }

            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSingleSchoolCalendarNote(getApplication(), saved)
            }
            onResult(
                true,
                if (isEn) "Calendar agenda saved!" else "Agenda & catatan kalender tersimpan!"
            )
        }
    }

    fun deleteSchoolCalendarNote(
        note: SchoolCalendarNote,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = _appLanguage.value == AppLanguage.ENGLISH
        val isAdminUser = _currentUserRole.value == UserRole.ADMIN || _currentUserRole.value == UserRole.SUPERADMIN
        if (!SchoolCalendarHelper.canManageNote(
                note = note,
                currentUsername = _currentUsername.value,
                currentWaliName = _waliName.value,
                isAdmin = isAdminUser,
                isAnakSuperAdmin = isAnakSuperAdmin.value,
                isAnakAdminSekolah = isAnakAdminSekolah.value
            )
        ) {
            onResult(
                false,
                if (isEn) "Only the author or Admin can delete this agenda."
                else "Hanya pembuat catatan atau Admin yang dapat menghapus agenda ini."
            )
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val deleted = note.copy(
                isDeleted = true,
                updatedAt = maxOf(now, note.updatedAt + 1L)
            )
            repository.updateSchoolCalendarNote(deleted)
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSingleSchoolCalendarNote(getApplication(), deleted)
            }
            onResult(
                true,
                if (isEn) "Calendar note deleted." else "Catatan kalender dihapus."
            )
        }
    }

    // =====================================================================
    // MODUL CATATAN PELANGGARAN SISWA & PEDOMAN 52 PASAL
    // =====================================================================

    val pelanggaranRecords: StateFlow<List<PelanggaranRecord>> = combine(
        repository.allPelanggaranRecords,
        _schoolProfile
    ) { allRecs, profile ->
        val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
        allRecs
            .filter { !it.isDeleted && it.schoolId.equals(tenant, ignoreCase = true) }
            .sortedWith(
                compareByDescending<PelanggaranRecord> { it.incidentDate.takeIf { d -> d > 0L } ?: it.createdAt }
                    .thenByDescending { it.updatedAt }
            )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val pelanggaranLogs: StateFlow<List<PelanggaranLog>> = combine(
        repository.allPelanggaranLogs,
        _schoolProfile
    ) { allLogs, profile ->
        val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
        allLogs
            .filter { it.schoolId.equals(tenant, ignoreCase = true) }
            .sortedByDescending { it.createdAt }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val pelanggaranRules: StateFlow<List<PelanggaranRule>> = combine(
        repository.allPelanggaranRules,
        _schoolProfile
    ) { allRules, profile ->
        val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
        allRules
            .filter { !it.isDeleted && it.schoolId.equals(tenant, ignoreCase = true) }
            .sortedWith(
                compareBy<PelanggaranRule> { PedomanRiskCategory.fromCode(it.riskCategory).ordinal }
                    .thenBy { it.sortOrder }
                    .thenBy { it.code.uppercase() }
            )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activePelanggaranRuleSpecs: StateFlow<List<PelanggaranRuleSpec>> = combine(
        pelanggaranRules,
        _schoolProfile
    ) { rules, profile ->
        val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
        PedomanPelanggaranCatalog.resolveRulesForSchool(rules, tenant, includeInactive = false)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, PedomanPelanggaranCatalog.RULES)

    val allPelanggaranRuleSpecsForLookup: StateFlow<List<PelanggaranRuleSpec>> = combine(
        pelanggaranRules,
        _schoolProfile
    ) { rules, profile ->
        val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
        PedomanPelanggaranCatalog.resolveRulesForSchool(rules, tenant, includeInactive = true)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, PedomanPelanggaranCatalog.RULES)

    fun canManagePelanggaranRules(): Boolean {
        val role = _currentUserRole.value
        return role == UserRole.ADMIN || role == UserRole.SUPERADMIN || isAnakSuperAdmin.value
    }

    fun ensureSchoolPelanggaranRulesSeeded(schoolId: String = _schoolProfile.value.tenantCode) {
        val tenant = schoolId.trim().ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            val existingAll = repository.getAllPelanggaranRulesIncludingDeletedList()
                .filter { it.schoolId.equals(tenant, ignoreCase = true) }
            if (existingAll.isEmpty()) {
                val now = System.currentTimeMillis()
                val seeded = PedomanPelanggaranCatalog.defaultSchoolRules(
                    schoolId = tenant,
                    updatedBy = "Sistem",
                    nowMillis = now
                ).map { rule ->
                    rule.copy(
                        id = com.example.data.remote.pocketbase.PbPelanggaranRuleDto.deterministicId(tenant, rule.code)
                    )
                }
                repository.insertAllPelanggaranRules(seeded)
            } else {
                // Pastikan pasal bawaan Kebaikan / Reward (K-01..K-08) ikut ter-seed pada sekolah lama
                // hanya bila sekolah belum memiliki satu pun pasal kategori REWARD (termasuk yang dihapus).
                val hasAnyRewardRule = existingAll.any { PedomanRiskCategory.fromCode(it.riskCategory).isReward }
                if (!hasAnyRewardRule) {
                    val now = System.currentTimeMillis()
                    val existingCodes = existingAll.map { it.code.trim().uppercase() }.toSet()
                    val rewardSeeded = PedomanPelanggaranCatalog.defaultRewardRules(
                        schoolId = tenant,
                        updatedBy = "Sistem",
                        nowMillis = now
                    ).filter { it.code.trim().uppercase() !in existingCodes }
                        .map { rule ->
                            rule.copy(
                                id = com.example.data.remote.pocketbase.PbPelanggaranRuleDto.deterministicId(tenant, rule.code)
                            )
                        }
                    if (rewardSeeded.isNotEmpty()) {
                        repository.insertAllPelanggaranRules(rewardSeeded)
                    }
                }
                // Bersihkan duplikat kode pasal jika pernah ter-seed ganda lintas perangkat
                val grouped = existingAll.filter { !it.isDeleted }.groupBy { it.code.trim().uppercase() }
                grouped.values.forEach { dupList ->
                    if (dupList.size > 1) {
                        val keep = dupList.maxWithOrNull(compareBy<PelanggaranRule> { it.updatedAt }.thenBy { it.id })
                        dupList.filter { it.id != keep?.id }.forEach { extra ->
                            repository.deletePelanggaranRuleById(extra.id)
                        }
                    }
                }
            }
        }
    }

    private suspend fun materializeDefaultRulesIfNeeded(tenant: String): List<PelanggaranRule> {
        val existingAll = repository.getAllPelanggaranRulesIncludingDeletedList()
            .filter { it.schoolId.equals(tenant, ignoreCase = true) }
        if (existingAll.isNotEmpty()) {
            val hasAnyRewardRule = existingAll.any { PedomanRiskCategory.fromCode(it.riskCategory).isReward }
            if (!hasAnyRewardRule) {
                val now = System.currentTimeMillis()
                val existingCodes = existingAll.map { it.code.trim().uppercase() }.toSet()
                val rewardSeeded = PedomanPelanggaranCatalog.defaultRewardRules(
                    schoolId = tenant,
                    updatedBy = _waliName.value.trim().ifBlank { "Admin Sekolah" },
                    nowMillis = now
                ).filter { it.code.trim().uppercase() !in existingCodes }
                    .map { rule ->
                        rule.copy(
                            id = com.example.data.remote.pocketbase.PbPelanggaranRuleDto.deterministicId(tenant, rule.code)
                        )
                    }
                if (rewardSeeded.isNotEmpty()) {
                    repository.insertAllPelanggaranRules(rewardSeeded)
                    if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                        PocketBaseSyncManager.uploadPelanggaranRules(getApplication(), rewardSeeded)
                    }
                    return existingAll + rewardSeeded
                }
            }
            return existingAll
        }
        val now = System.currentTimeMillis()
        val seeded = PedomanPelanggaranCatalog.defaultSchoolRules(
            schoolId = tenant,
            updatedBy = _waliName.value.trim().ifBlank { "Admin Sekolah" },
            nowMillis = now
        ).map { rule ->
            rule.copy(
                id = com.example.data.remote.pocketbase.PbPelanggaranRuleDto.deterministicId(tenant, rule.code)
            )
        }
        repository.insertAllPelanggaranRules(seeded)
        if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
            PocketBaseSyncManager.uploadPelanggaranRules(getApplication(), seeded)
        }
        return seeded
    }

    fun savePelanggaranRule(
        existing: PelanggaranRule?,
        code: String,
        category: PedomanRiskCategory,
        description: String,
        defaultPoints: Int,
        initialHandling: String,
        isMandatorySensitive: Boolean,
        isActive: Boolean = true,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!canManagePelanggaranRules()) {
            onResult(
                false,
                if (isEn) "Only School Admin can manage violation rules & points."
                else "Hanya Admin Sekolah utama yang dapat mengatur pasal dan poin pelanggaran."
            )
            return
        }
        val cleanCode = code.trim().uppercase()
        val cleanDesc = description.trim()
        val cleanHandling = initialHandling.trim().ifBlank { category.slaLabelId }
        if (cleanCode.isBlank()) {
            onResult(false, if (isEn) "Rule code is required." else "Kode pasal wajib diisi.")
            return
        }
        if (cleanDesc.isBlank()) {
            onResult(false, if (isEn) "Violation description is required." else "Uraian pasal pelanggaran wajib diisi.")
            return
        }
        if (defaultPoints < 0) {
            onResult(false, if (isEn) "Points cannot be negative." else "Bobot poin tidak boleh kurang dari 0.")
            return
        }

        viewModelScope.launch {
            val tenant = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val currentAll = materializeDefaultRulesIfNeeded(tenant)
            val duplicate = currentAll.firstOrNull {
                !it.isDeleted &&
                    it.code.trim().equals(cleanCode, ignoreCase = true) &&
                    it.id != (existing?.id ?: -1L)
            }
            if (duplicate != null) {
                onResult(
                    false,
                    if (isEn) "Rule code $cleanCode already exists."
                    else "Kode pasal $cleanCode sudah digunakan. Gunakan kode lain atau edit pasal tersebut."
                )
                return@launch
            }
            val now = System.currentTimeMillis()
            val actorName = _waliName.value.trim().ifBlank { "Admin Sekolah" }
            val nextSort = existing?.sortOrder
                ?: ((currentAll.filter { !it.isDeleted }.maxOfOrNull { it.sortOrder } ?: PedomanPelanggaranCatalog.RULES.size) + 1)
            val targetId = existing?.id?.takeIf { it > 0L }
                ?: com.example.data.remote.pocketbase.PbPelanggaranRuleDto.deterministicId(tenant, cleanCode)
            val savedRule = PelanggaranRule(
                id = targetId,
                schoolId = tenant,
                sortOrder = nextSort,
                code = cleanCode,
                riskCategory = category.code,
                description = cleanDesc,
                defaultPoints = defaultPoints.coerceIn(0, 500),
                initialHandling = cleanHandling,
                isMandatorySensitive = if (category.isReward) false else isMandatorySensitive,
                isActive = isActive,
                isDeleted = false,
                updatedBy = actorName,
                createdAt = existing?.createdAt?.takeIf { it > 0L } ?: now,
                updatedAt = maxOf(now, (existing?.updatedAt ?: 0L) + 1L)
            )
            repository.insertPelanggaranRule(savedRule)
            val ptsPrefix = if (category.isReward) "-" else "+"
            onResult(
                true,
                if (existing != null) {
                    if (isEn) "Rule $cleanCode updated (${ptsPrefix}${savedRule.defaultPoints} pts)."
                    else "Pasal $cleanCode diperbarui (${ptsPrefix}${savedRule.defaultPoints} poin)."
                } else {
                    if (isEn) "Rule $cleanCode added (${ptsPrefix}${savedRule.defaultPoints} pts)."
                    else "Pasal baru $cleanCode ditambahkan (${ptsPrefix}${savedRule.defaultPoints} poin)."
                }
            )
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSinglePelanggaranRule(getApplication(), savedRule)
            }
        }
    }

    fun togglePelanggaranRuleActive(
        rule: PelanggaranRule,
        isActive: Boolean,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!canManagePelanggaranRules()) {
            onResult(
                false,
                if (isEn) "Only School Admin can change rule status."
                else "Hanya Admin Sekolah utama yang dapat mengaktifkan atau menonaktifkan pasal."
            )
            return
        }
        viewModelScope.launch {
            val tenant = rule.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            materializeDefaultRulesIfNeeded(tenant)
            val now = System.currentTimeMillis()
            val actorName = _waliName.value.trim().ifBlank { "Admin Sekolah" }
            val updated = rule.copy(
                id = rule.id.takeIf { it > 0L }
                    ?: com.example.data.remote.pocketbase.PbPelanggaranRuleDto.deterministicId(tenant, rule.code),
                schoolId = tenant,
                isActive = isActive,
                updatedBy = actorName,
                createdAt = rule.createdAt.takeIf { it > 0L } ?: now,
                updatedAt = maxOf(now, rule.updatedAt + 1L)
            )
            repository.insertPelanggaranRule(updated)
            onResult(
                true,
                if (isActive) {
                    if (isEn) "Rule ${updated.code} activated." else "Pasal ${updated.code} diaktifkan."
                } else {
                    if (isEn) "Rule ${updated.code} deactivated." else "Pasal ${updated.code} dinonaktifkan."
                }
            )
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSinglePelanggaranRule(getApplication(), updated)
            }
        }
    }

    fun deletePelanggaranRule(
        rule: PelanggaranRule,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!canManagePelanggaranRules()) {
            onResult(
                false,
                if (isEn) "Only School Admin can delete rules."
                else "Hanya Admin Sekolah utama yang dapat menghapus pasal pelanggaran."
            )
            return
        }
        viewModelScope.launch {
            val tenant = rule.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            materializeDefaultRulesIfNeeded(tenant)
            val now = System.currentTimeMillis()
            val actorName = _waliName.value.trim().ifBlank { "Admin Sekolah" }
            val deleted = rule.copy(
                id = rule.id.takeIf { it > 0L }
                    ?: com.example.data.remote.pocketbase.PbPelanggaranRuleDto.deterministicId(tenant, rule.code),
                schoolId = tenant,
                isActive = false,
                isDeleted = true,
                updatedBy = actorName,
                createdAt = rule.createdAt.takeIf { it > 0L } ?: now,
                updatedAt = maxOf(now, rule.updatedAt + 1L)
            )
            repository.insertPelanggaranRule(deleted)
            onResult(
                true,
                if (isEn) "Rule ${deleted.code} deleted." else "Pasal ${deleted.code} dihapus dari pedoman aktif."
            )
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSinglePelanggaranRule(getApplication(), deleted)
            }
        }
    }

    fun resetSchoolPelanggaranRulesToDefault(
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!canManagePelanggaranRules()) {
            onResult(
                false,
                if (isEn) "Only School Admin can reset violation rules."
                else "Hanya Admin Sekolah utama yang dapat mereset pedoman 52 pasal."
            )
            return
        }
        viewModelScope.launch {
            val tenant = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val now = System.currentTimeMillis()
            val actorName = _waliName.value.trim().ifBlank { "Admin Sekolah" }
            val existingAll = repository.getAllPelanggaranRulesIncludingDeletedList()
                .filter { it.schoolId.equals(tenant, ignoreCase = true) }
            val defaultCodes = PedomanPelanggaranCatalog.RULES.map { it.code.uppercase() }.toSet()
            val softDeletedCustoms = existingAll
                .filter { !it.isDeleted && it.code.trim().uppercase() !in defaultCodes }
                .map { old ->
                    old.copy(
                        isActive = false,
                        isDeleted = true,
                        updatedBy = actorName,
                        updatedAt = maxOf(now, old.updatedAt + 1L)
                    )
                }
            val restoredDefaults = PedomanPelanggaranCatalog.defaultSchoolRules(
                schoolId = tenant,
                updatedBy = actorName,
                nowMillis = now
            ).map { defRule ->
                val detId = com.example.data.remote.pocketbase.PbPelanggaranRuleDto.deterministicId(tenant, defRule.code)
                val prev = existingAll.firstOrNull { it.id == detId || it.code.equals(defRule.code, ignoreCase = true) }
                defRule.copy(
                    id = prev?.id?.takeIf { it > 0L } ?: detId,
                    createdAt = prev?.createdAt?.takeIf { it > 0L } ?: now,
                    updatedAt = maxOf(now, (prev?.updatedAt ?: 0L) + 1L)
                )
            }
            val batch = softDeletedCustoms + restoredDefaults
            repository.insertAllPelanggaranRules(batch)
            val totalDefaultCount = PedomanPelanggaranCatalog.RULES.size
            onResult(
                true,
                if (isEn) "$totalDefaultCount default violation & reward rules restored."
                else "Pedoman $totalDefaultCount pasal pelanggaran & kebaikan resmi berhasil dipulihkan."
            )
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadPelanggaranRules(getApplication(), batch)
            }
        }
    }

    fun syncPelanggaranOnlineQuietly() {
        if (isUnitTestEnvironment()) return
        val role = _currentUserRole.value
        if (role == UserRole.NOT_LOGGED_IN || role == UserRole.PARENT) return
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            PocketBaseSyncManager.syncPelanggaranOnlineQuietly(getApplication(), activeSchool, repository)
        }
    }

    fun savePelanggaranRecord(
        student: ChildStudent,
        ruleCode: String,
        title: String,
        chronology: String,
        location: String,
        witnesses: String = "",
        evidenceLocalUri: String = "",
        initialHandlingNote: String = "",
        followUpActions: String = "",
        incidentDate: Long = System.currentTimeMillis(),
        isConfidential: Boolean = false,
        escalateNow: Boolean = false,
        parentNotified: Boolean = false,
        existingRecord: PelanggaranRecord? = null,
        customPointsOverride: Int? = null,
        onResult: (Boolean, String, PelanggaranRecord?) -> Unit = { _, _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        val role = _currentUserRole.value
        if (role == UserRole.PARENT || role == UserRole.NOT_LOGGED_IN) {
            onResult(false, if (isEn) "Unauthorized role." else "Hanya Wali Asuh atau Admin yang dapat mencatat pelanggaran atau kebaikan.", null)
            return
        }
        val isAdminUser = role == UserRole.ADMIN || role == UserRole.SUPERADMIN || isAnakSuperAdmin.value
        if (existingRecord != null && !PelanggaranHelper.canManageRecord(
                record = existingRecord,
                currentUsername = _currentUsername.value,
                currentWaliName = _waliName.value,
                isAdmin = isAdminUser,
                userRole = role,
                isAnakAdminSekolah = isAnakAdminSekolah.value
            )
        ) {
            onResult(
                false,
                if (isEn) "Only the reporter or School Admin can edit this record."
                else "Hanya pelapor atau Admin Sekolah yang dapat mengubah catatan ini.",
                null
            )
            return
        }
        val cleanChronology = chronology.trim()
        val activeSchoolHint = student.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
        val currentRules = pelanggaranRules.value
        val ruleSpec = PedomanPelanggaranCatalog.findRule(ruleCode, currentRules, activeSchoolHint)
            ?: PedomanPelanggaranCatalog.RULES.first()
        val resolvedTitle = title.trim().ifBlank { ruleSpec.description }
        if (cleanChronology.isBlank() && title.trim().isBlank()) {
            onResult(
                false,
                if (isEn) "Please fill in the chronology or summary." else "Isi kronologi atau uraian catatan terlebih dahulu.",
                null
            )
            return
        }

        viewModelScope.launch {
            val activeSchool = student.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val currentUser = _currentUsername.value?.trim().orEmpty()
            val currentName = _waliName.value.trim().ifBlank {
                if (role == UserRole.ADMIN || role == UserRole.SUPERADMIN) "Admin Sekolah" else "Wali Asuh"
            }
            val now = System.currentTimeMillis()
            val category = ruleSpec.category
            val isReward = category.isReward
            val pts = (customPointsOverride ?: ruleSpec.defaultPoints).coerceIn(0, 500)

            val existingForStudent = repository.getAllPelanggaranRecordsIncludingDeletedList()
                .filter { !it.isDeleted && it.schoolId.equals(activeSchool, ignoreCase = true) && PelanggaranHelper.matchesStudent(it, student) }

            val otherRecords = existingForStudent.filter { existingRecord == null || it.id != existingRecord.id }
            val recId = existingRecord?.id ?: PocketBaseSyncManager.generateCloudSafeId()
            val resolvedInitialNote = initialHandlingNote.trim().ifBlank { ruleSpec.initialHandling }

            val isBerat = category == PedomanRiskCategory.BERAT
            val preliminaryRecord = PelanggaranRecord(
                id = recId,
                schoolId = activeSchool,
                studentId = student.id,
                studentName = student.name,
                studentNis = student.nis,
                studentNik = student.nik,
                studentClass = student.classGrade,
                studentDorm = student.dormitory,
                studentJenjang = student.jenjang,
                ruleCode = ruleSpec.code,
                riskCategory = category.code,
                points = pts,
                title = resolvedTitle,
                chronology = cleanChronology.ifBlank { resolvedTitle },
                location = location.trim().ifBlank { "Kelas" },
                witnesses = witnesses.trim(),
                evidenceLocalUri = evidenceLocalUri.trim(),
                evidenceUrl = existingRecord?.evidenceUrl.orEmpty(),
                incidentDate = incidentDate,
                slaDeadlineAt = 0L,
                initialHandlingNote = resolvedInitialNote,
                followUpActions = followUpActions.trim(),
                followUpStatus = PelanggaranHelper.STATUS_SELESAI,
                isDeleted = false,
                createdAt = existingRecord?.createdAt ?: now,
                updatedAt = maxOf(now, (existingRecord?.updatedAt ?: 0L) + 1L)
            )
            val projectedSummary = PelanggaranHelper.computeStudentSummary(otherRecords + preliminaryRecord, student, now)
            val projectedTotal = projectedSummary.totalPoints
            val projectedAppreciation = projectedSummary.appreciationPoints

            val shouldEscalate = !isReward && (escalateNow || isBerat || projectedTotal >= 80)
            val confidentialFinal = !isReward && (isConfidential || ruleSpec.isMandatorySensitive)
            val warningOrder = when {
                isReward -> 0
                existingRecord != null && existingRecord.riskCategory == PedomanRiskCategory.RINGAN.code -> existingRecord.verbalWarningOrder
                category == PedomanRiskCategory.RINGAN -> PelanggaranHelper.nextVerbalWarningOrder(existingForStudent)
                else -> 0
            }
            val resolvedStatus = when {
                isReward -> PelanggaranHelper.STATUS_SELESAI
                existingRecord?.followUpStatus == PelanggaranHelper.STATUS_SELESAI -> PelanggaranHelper.STATUS_SELESAI
                shouldEscalate -> PelanggaranHelper.STATUS_ESKALASI_PUSAT
                projectedTotal >= 50 -> PelanggaranHelper.STATUS_CASE_CONFERENCE
                followUpActions.isNotBlank() || category == PedomanRiskCategory.RINGAN -> PelanggaranHelper.STATUS_PEMBINAAN
                else -> existingRecord?.followUpStatus ?: PelanggaranHelper.STATUS_BARU
            }
            val slaDeadline = when {
                isReward -> 0L
                existingRecord != null && existingRecord.ruleCode == ruleSpec.code && existingRecord.incidentDate == incidentDate -> existingRecord.slaDeadlineAt
                else -> PelanggaranHelper.computeSlaDeadline(incidentDate, category)
            }
            val record = preliminaryRecord.copy(
                slaDeadlineAt = slaDeadline,
                followUpStatus = resolvedStatus,
                verbalWarningOrder = warningOrder,
                parentNotified = parentNotified || (existingRecord?.parentNotified == true),
                parentNotifiedAt = when {
                    parentNotified && existingRecord?.parentNotifiedAt ?: 0L == 0L -> now
                    else -> existingRecord?.parentNotifiedAt ?: 0L
                },
                linkedKonselingId = if (isReward) 0L else (existingRecord?.linkedKonselingId ?: 0L),
                isConfidential = confidentialFinal,
                escalatedToSatgasPusat = if (isReward) false else (shouldEscalate || (existingRecord?.escalatedToSatgasPusat == true)),
                escalatedAt = when {
                    isReward -> 0L
                    shouldEscalate && (existingRecord?.escalatedAt ?: 0L) == 0L -> now
                    else -> existingRecord?.escalatedAt ?: 0L
                },
                resolvedAt = if (isReward) (existingRecord?.resolvedAt?.takeIf { it > 0L } ?: now) else (existingRecord?.resolvedAt ?: 0L),
                resolvedBy = if (isReward) (existingRecord?.resolvedBy?.ifBlank { currentName } ?: currentName) else existingRecord?.resolvedBy.orEmpty(),
                reportedByName = existingRecord?.reportedByName?.ifBlank { currentName } ?: currentName,
                reportedByUsername = existingRecord?.reportedByUsername?.ifBlank { currentUser } ?: currentUser,
                assignedWaliUsername = existingRecord?.assignedWaliUsername?.ifBlank { student.assignedWaliUsername }
                    ?: student.assignedWaliUsername
            )
            if (existingRecord == null) {
                repository.insertPelanggaranRecord(record)
            } else {
                repository.updatePelanggaranRecord(record)
            }

            val signedNew = if (isReward) -pts else pts
            val signedOld = if (existingRecord == null) 0 else if (PelanggaranHelper.isRewardRecord(existingRecord)) -existingRecord.points else existingRecord.points
            val logEntry = PelanggaranLog(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                schoolId = activeSchool,
                recordId = record.id,
                studentId = student.id,
                studentName = student.name,
                studentClass = student.classGrade,
                actionType = when {
                    existingRecord != null -> PelanggaranHelper.LOG_EDIT
                    isReward -> PelanggaranHelper.LOG_REWARD
                    shouldEscalate -> PelanggaranHelper.LOG_ESCALATE
                    else -> PelanggaranHelper.LOG_INPUT
                },
                ruleCode = ruleSpec.code,
                pointsDelta = signedNew - signedOld,
                summary = buildString {
                    if (isReward) {
                        append("${ruleSpec.code} (Kebaikan/Reward, -$pts poin) • Poin aktif: $projectedTotal")
                        if (projectedAppreciation > 0) append(" • Apresiasi: +$projectedAppreciation")
                    } else {
                        append("${ruleSpec.code} (${category.labelId}, +$pts poin)")
                        if (warningOrder in 1..3 && category == PedomanRiskCategory.RINGAN) {
                            append(" • Teguran Lisan $warningOrder/3")
                        }
                        if (shouldEscalate) append(" • Eskalasi Satgas Pusat")
                    }
                },
                actorName = currentName,
                actorUsername = currentUser,
                createdAt = now
            )
            repository.insertPelanggaranLog(logEntry)

            val successMsg = if (existingRecord == null) {
                if (isReward) {
                    if (isEn) {
                        buildString {
                            append("Reward ${ruleSpec.code} saved (-$pts pts). Active score: $projectedTotal pts")
                            if (projectedAppreciation > 0) append(" • Appreciation: +$projectedAppreciation")
                        }
                    } else {
                        buildString {
                            append("Kebaikan ${ruleSpec.code} tersimpan (-$pts poin). Poin pelanggaran: $projectedTotal")
                            if (projectedAppreciation > 0) append(" • Apresiasi: +$projectedAppreciation")
                        }
                    }
                } else {
                    if (isEn) {
                        "Violation ${ruleSpec.code} logged (+${pts} pts). Active score: $projectedTotal pts."
                    } else {
                        "Catatan ${ruleSpec.code} tersimpan (+$pts poin). Poin aktif: $projectedTotal poin."
                    }
                }
            } else {
                if (isReward) {
                    if (isEn) "Reward record updated." else "Catatan kebaikan/reward diperbarui."
                } else {
                    if (isEn) "Violation record updated." else "Catatan pelanggaran diperbarui."
                }
            }
            onResult(true, successMsg, record)

            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSinglePelanggaranRecord(getApplication(), record)
                PocketBaseSyncManager.uploadSinglePelanggaranLog(getApplication(), logEntry)
            }
        }
    }

    fun updatePelanggaranFollowUp(
        record: PelanggaranRecord,
        newStatus: String,
        followUpActions: String,
        parentNotified: Boolean = record.parentNotified,
        escalateToSatgasPusat: Boolean = record.escalatedToSatgasPusat,
        grantPunishmentReduction: Boolean = false,
        reductionPoints: Int = 0,
        reductionNote: String = "",
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        val role = _currentUserRole.value
        if (role == UserRole.PARENT || role == UserRole.NOT_LOGGED_IN) {
            onResult(false, if (isEn) "Unauthorized role." else "Akses ditolak.")
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val currentUser = _currentUsername.value?.trim().orEmpty()
            val currentName = _waliName.value.trim().ifBlank { "Wali Asuh" }
            val resolvedEscalate = escalateToSatgasPusat || newStatus == PelanggaranHelper.STATUS_ESKALASI_PUSAT
            val isResolved = newStatus == PelanggaranHelper.STATUS_SELESAI
            val updated = record.copy(
                followUpStatus = newStatus,
                followUpActions = followUpActions.trim(),
                parentNotified = parentNotified,
                parentNotifiedAt = if (parentNotified && record.parentNotifiedAt == 0L) now else record.parentNotifiedAt,
                escalatedToSatgasPusat = resolvedEscalate,
                escalatedAt = if (resolvedEscalate && record.escalatedAt == 0L) now else record.escalatedAt,
                resolvedAt = if (isResolved) (record.resolvedAt.takeIf { it > 0L } ?: now) else 0L,
                resolvedBy = if (isResolved) currentName else "",
                updatedAt = maxOf(now, record.updatedAt + 1L)
            )
            repository.updatePelanggaranRecord(updated)

            val actionType = when {
                isResolved -> PelanggaranHelper.LOG_RESOLVED
                resolvedEscalate && !record.escalatedToSatgasPusat -> PelanggaranHelper.LOG_ESCALATE
                parentNotified && !record.parentNotified -> PelanggaranHelper.LOG_PARENT_NOTIFIED
                else -> PelanggaranHelper.LOG_FOLLOW_UP
            }
            val logEntry = PelanggaranLog(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                schoolId = updated.schoolId,
                recordId = updated.id,
                studentId = updated.studentId,
                studentName = updated.studentName,
                studentClass = updated.studentClass,
                actionType = actionType,
                ruleCode = updated.ruleCode,
                pointsDelta = 0,
                summary = buildString {
                    append("${updated.ruleCode} -> ${PelanggaranHelper.statusLabel(newStatus, false)}")
                    if (followUpActions.isNotBlank()) {
                        append(" • ${followUpActions.trim().take(120)}")
                    }
                },
                actorName = currentName,
                actorUsername = currentUser,
                createdAt = now
            )
            repository.insertPelanggaranLog(logEntry)

            var rewardRecToSync: PelanggaranRecord? = null
            var rewardLogToSync: PelanggaranLog? = null
            val cleanReductionPts = reductionPoints.coerceIn(0, 500)
            val shouldGrantReduction = isResolved &&
                grantPunishmentReduction &&
                cleanReductionPts > 0 &&
                !PelanggaranHelper.isRewardRecord(record)

            if (shouldGrantReduction) {
                val isOriginBerat = PedomanRiskCategory.fromCode(record.riskCategory) == PedomanRiskCategory.BERAT
                val rewardId = PocketBaseSyncManager.generateCloudSafeId()
                val rewardRecord = PelanggaranRecord(
                    id = rewardId,
                    schoolId = updated.schoolId,
                    studentId = updated.studentId,
                    studentName = updated.studentName,
                    studentNis = updated.studentNis,
                    studentNik = updated.studentNik,
                    studentClass = updated.studentClass,
                    studentDorm = updated.studentDorm,
                    studentJenjang = updated.studentJenjang,
                    ruleCode = "K-02",
                    riskCategory = PedomanRiskCategory.REWARD.code,
                    points = cleanReductionPts,
                    title = if (isEn) {
                        "Completed Sanction / Coaching (${record.ruleCode})"
                    } else {
                        "Pelaksanaan Hukuman / Pembinaan (${record.ruleCode})"
                    },
                    chronology = reductionNote.trim().ifBlank {
                        buildString {
                            append("Siswa telah menyelesaikan hukuman/pembinaan atas kasus ${record.ruleCode} (${record.title}).")
                            if (followUpActions.isNotBlank()) append(" Catatan: ${followUpActions.trim()}")
                        }
                    },
                    location = updated.location.ifBlank { "Asrama / Kamar" },
                    incidentDate = now,
                    slaDeadlineAt = 0L,
                    initialHandlingNote = if (isOriginBerat) {
                        "Pengurangan poin atas pelaksanaan pembinaan. Catatan pelanggaran Berat & penanganan darurat Satgas tetap tercatat permanen."
                    } else {
                        "Pengurangan poin atas pelaksanaan hukuman/pembinaan edukatif yang telah tuntas."
                    },
                    followUpActions = "",
                    followUpStatus = PelanggaranHelper.STATUS_SELESAI,
                    verbalWarningOrder = 0,
                    parentNotified = parentNotified,
                    parentNotifiedAt = if (parentNotified) now else 0L,
                    linkedKonselingId = 0L,
                    isConfidential = false,
                    escalatedToSatgasPusat = false,
                    escalatedAt = 0L,
                    resolvedAt = now,
                    resolvedBy = currentName,
                    reportedByName = currentName,
                    reportedByUsername = currentUser,
                    assignedWaliUsername = updated.assignedWaliUsername,
                    isDeleted = false,
                    createdAt = now + 1L,
                    updatedAt = now + 1L
                )
                repository.insertPelanggaranRecord(rewardRecord)
                val rewardLog = PelanggaranLog(
                    id = PocketBaseSyncManager.generateCloudSafeId(),
                    schoolId = updated.schoolId,
                    recordId = rewardId,
                    studentId = updated.studentId,
                    studentName = updated.studentName,
                    studentClass = updated.studentClass,
                    actionType = PelanggaranHelper.LOG_PUNISHMENT_REDUCTION,
                    ruleCode = "K-02",
                    pointsDelta = -cleanReductionPts,
                    summary = "Penebusan hukuman ${record.ruleCode} (-$cleanReductionPts poin)${if (isOriginBerat) " • Rekam Berat & darurat tetap terjaga" else ""}",
                    actorName = currentName,
                    actorUsername = currentUser,
                    createdAt = now + 1L
                )
                repository.insertPelanggaranLog(rewardLog)
                rewardRecToSync = rewardRecord
                rewardLogToSync = rewardLog
            }

            onResult(
                true,
                if (shouldGrantReduction) {
                    if (isEn) "Follow-up saved & -$cleanReductionPts pts reduction recorded."
                    else "Pembinaan selesai & pengurangan -$cleanReductionPts poin tercatat di histori siswa."
                } else {
                    if (isEn) "Follow-up status updated." else "Tindak lanjut pelanggaran disimpan."
                }
            )
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSinglePelanggaranRecord(getApplication(), updated)
                PocketBaseSyncManager.uploadSinglePelanggaranLog(getApplication(), logEntry)
                rewardRecToSync?.let { PocketBaseSyncManager.uploadSinglePelanggaranRecord(getApplication(), it) }
                rewardLogToSync?.let { PocketBaseSyncManager.uploadSinglePelanggaranLog(getApplication(), it) }
            }
        }
    }

    fun deletePelanggaranRecord(
        record: PelanggaranRecord,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        val role = _currentUserRole.value
        val currentUser = _currentUsername.value?.trim().orEmpty()
        val currentName = _waliName.value.trim().ifBlank { "Wali Asuh" }
        val isAdminUser = role == UserRole.ADMIN || role == UserRole.SUPERADMIN || isAnakSuperAdmin.value
        if (!PelanggaranHelper.canManageRecord(
                record = record,
                currentUsername = currentUser,
                currentWaliName = currentName,
                isAdmin = isAdminUser,
                userRole = role,
                isAnakAdminSekolah = isAnakAdminSekolah.value
            )
        ) {
            onResult(
                false,
                if (isEn) "Only the reporter or School Admin can delete this record."
                else "Hanya pelapor atau Admin Sekolah yang dapat menghapus catatan ini."
            )
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val isReward = PelanggaranHelper.isRewardRecord(record)
            val deleted = record.copy(
                isDeleted = true,
                updatedAt = maxOf(now, record.updatedAt + 1L)
            )
            repository.updatePelanggaranRecord(deleted)
            val logEntry = PelanggaranLog(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                schoolId = record.schoolId,
                recordId = record.id,
                studentId = record.studentId,
                studentName = record.studentName,
                studentClass = record.studentClass,
                actionType = PelanggaranHelper.LOG_DELETE,
                ruleCode = record.ruleCode,
                pointsDelta = if (isReward) record.points else -record.points,
                summary = "Hapus catatan ${record.ruleCode} (${record.title})",
                actorName = currentName,
                actorUsername = currentUser,
                createdAt = now
            )
            repository.insertPelanggaranLog(logEntry)
            onResult(
                true,
                if (isReward) {
                    if (isEn) "Reward record deleted." else "Catatan kebaikan/reward dihapus."
                } else {
                    if (isEn) "Violation record deleted." else "Catatan pelanggaran dihapus."
                }
            )
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSinglePelanggaranRecord(getApplication(), deleted)
                PocketBaseSyncManager.uploadSinglePelanggaranLog(getApplication(), logEntry)
            }
        }
    }

    fun linkPelanggaranToKonseling(
        record: PelanggaranRecord,
        onResult: (Boolean, String, Long?) -> Unit = { _, _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (record.linkedKonselingId > 0L) {
            onResult(
                true,
                if (isEn) "Already linked to private counseling." else "Kasus ini sudah tertaut ke Konseling Rahasia.",
                record.linkedKonselingId
            )
            return
        }
        if (_currentUserRole.value != UserRole.WALI) {
            onResult(
                false,
                if (isEn) "Switch to a Wali Asuh account to create an owner-private counseling note."
                else "Tautan ke Konseling Rahasia hanya dapat dibuat oleh akun Wali Asuh pemilik pendampingan.",
                null
            )
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val currentUser = _currentUsername.value?.trim().orEmpty()
            val currentName = _waliName.value.trim().ifBlank { "Wali Asuh" }
            val activeSchool = record.schoolId.ifBlank { _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" } }
            val cat = PedomanRiskCategory.fromCode(record.riskCategory)
            val konselingId = PocketBaseSyncManager.generateCloudSafeId()
            val konselingRec = KonselingRecord(
                id = konselingId,
                studentId = record.studentId,
                studentName = record.studentName,
                studentNis = record.studentNis,
                studentClass = record.studentClass,
                studentDorm = record.studentDorm,
                ownerWaliUsername = currentUser.ifBlank { record.assignedWaliUsername },
                ownerWaliName = currentName,
                isConfidential = true,
                shareWithTandem = false,
                entryType = KonselingHelper.ENTRY_SESI,
                topic = KonselingHelper.TOPIC_EMOSI,
                urgencyLevel = when (cat) {
                    PedomanRiskCategory.BERAT -> KonselingHelper.URGENCY_PRIORITAS
                    PedomanRiskCategory.SEDANG -> KonselingHelper.URGENCY_PANTAU
                    PedomanRiskCategory.RINGAN, PedomanRiskCategory.REWARD -> KonselingHelper.URGENCY_RINGAN
                },
                moodLevel = KonselingHelper.MOOD_TERTEKAN,
                title = "Pendampingan Kasus ${record.ruleCode}: ${record.title.take(60)}",
                summary = record.chronology.ifBlank { record.title },
                intervention = record.initialHandlingNote,
                followUpPlan = record.followUpActions.ifBlank { cat.slaLabelId },
                followUpDate = record.slaDeadlineAt.takeIf { it > 0L },
                status = if (record.followUpStatus == PelanggaranHelper.STATUS_SELESAI) {
                    KonselingHelper.STATUS_SELESAI
                } else {
                    KonselingHelper.STATUS_DIPANTAU
                },
                sessionDate = now,
                schoolId = activeSchool,
                createdAt = now,
                updatedAt = now
            )
            repository.insertKonselingRecord(konselingRec)

            val kLog = KonselingLog(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                recordId = konselingId,
                studentId = record.studentId,
                studentName = record.studentName,
                studentClass = record.studentClass,
                ownerWaliUsername = konselingRec.ownerWaliUsername,
                ownerWaliName = currentName,
                isConfidential = true,
                actionType = KonselingHelper.LOG_INPUT_SESI,
                summary = "Tautan Pelanggaran ${record.ruleCode} (+${record.points} poin)",
                actorName = currentName,
                actorUsername = currentUser,
                schoolId = activeSchool,
                createdAt = now
            )
            repository.insertKonselingLog(kLog)

            val updatedRecord = record.copy(
                linkedKonselingId = konselingId,
                followUpStatus = if (record.followUpStatus == PelanggaranHelper.STATUS_BARU) {
                    PelanggaranHelper.STATUS_PEMBINAAN
                } else {
                    record.followUpStatus
                },
                updatedAt = maxOf(now, record.updatedAt + 1L)
            )
            repository.updatePelanggaranRecord(updatedRecord)

            val pLog = PelanggaranLog(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                schoolId = activeSchool,
                recordId = record.id,
                studentId = record.studentId,
                studentName = record.studentName,
                studentClass = record.studentClass,
                actionType = PelanggaranHelper.LOG_LINK_KONSELING,
                ruleCode = record.ruleCode,
                pointsDelta = 0,
                summary = "Kasus ${record.ruleCode} ditautkan ke Konseling Rahasia",
                actorName = currentName,
                actorUsername = currentUser,
                createdAt = now
            )
            repository.insertPelanggaranLog(pLog)

            onResult(
                true,
                if (isEn) "Linked to Private Counseling." else "Berhasil ditautkan ke Konseling Rahasia.",
                konselingId
            )

            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSingleKonselingRecordWithPhotos(getApplication(), konselingRec)
                PocketBaseSyncManager.uploadSingleKonselingLog(getApplication(), kLog)
                PocketBaseSyncManager.uploadSinglePelanggaranRecord(getApplication(), updatedRecord)
                PocketBaseSyncManager.uploadSinglePelanggaranLog(getApplication(), pLog)
            }
        }
    }

    // =====================================================================
    // MODUL PRESENSI KEGIATAN (KATEGORI ADMIN + INPUT + REKAP KALENDER)
    // =====================================================================

    val activityCategories: StateFlow<List<ActivityCategory>> = combine(
        repository.allActivityCategories,
        _schoolProfile
    ) { allCats, profile ->
        val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
        allCats
            .filter { !it.isDeleted && it.schoolId.equals(tenant, ignoreCase = true) }
            .sortedWith(
                compareBy<ActivityCategory> { !it.isActive }
                    .thenBy { it.sortOrder }
                    .thenBy { it.name.lowercase() }
            )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activeActivityCategories: StateFlow<List<ActivityCategory>> = combine(
        activityCategories
    ) { arr ->
        arr[0].filter { it.isActive }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val activityAttendanceRecords: StateFlow<List<ActivityAttendanceRecord>> = combine(
        repository.allActivityAttendanceRecords,
        _schoolProfile
    ) { allRecs, profile ->
        val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
        allRecs
            .filter { !it.isDeleted && it.schoolId.equals(tenant, ignoreCase = true) }
            .sortedWith(
                compareByDescending<ActivityAttendanceRecord> { it.dateKey }
                    .thenByDescending { it.updatedAt }
                    .thenBy { it.studentName.lowercase() }
            )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun canManageActivityCategories(): Boolean {
        val role = _currentUserRole.value
        return role == UserRole.ADMIN ||
            role == UserRole.SUPERADMIN ||
            isAnakAdminSekolah.value ||
            isAnakSuperAdmin.value
    }

    fun ensureActivityCategoriesSeeded(schoolId: String = _schoolProfile.value.tenantCode) {
        val tenant = schoolId.trim().ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            val existing = repository.getActivityCategoriesBySchoolList(tenant)
            if (existing.isEmpty()) {
                val now = System.currentTimeMillis()
                val seeded = ActivityAttendanceHelper.defaultCategoriesForSchool(
                    schoolId = tenant,
                    actorName = _waliName.value.trim().ifBlank { "Admin Sekolah" },
                    nowMillis = now
                ).map { cat ->
                    cat.copy(
                        id = com.example.data.remote.pocketbase.PbActivityCategoryDto.deterministicId(
                            tenant,
                            cat.name
                        )
                    )
                }
                repository.insertAllActivityCategories(seeded)
                if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                    PocketBaseSyncManager.uploadActivityCategories(getApplication(), seeded)
                }
            }
        }
    }

    fun saveActivityCategory(
        existing: ActivityCategory?,
        name: String,
        description: String,
        targetScope: ActivityTargetScope,
        accentHex: String,
        isActive: Boolean = true,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!canManageActivityCategories()) {
            onResult(
                false,
                if (isEn) "Only School Admin or Main Admin can add or edit activity categories."
                else "Hanya Admin Sekolah dan Admin Utama yang dapat menambahkan atau mengubah kategori kegiatan."
            )
            return
        }
        val cleanName = name.trim()
        if (cleanName.isBlank()) {
            onResult(
                false,
                if (isEn) "Category name is required." else "Nama kategori kegiatan wajib diisi."
            )
            return
        }
        val cleanDesc = description.trim()
        val cleanHex = accentHex.trim().ifBlank { "#0F766E" }

        viewModelScope.launch {
            val tenant = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val currentAll = repository.getActivityCategoriesBySchoolList(tenant)
            val duplicate = currentAll.firstOrNull {
                !it.isDeleted &&
                    it.name.trim().equals(cleanName, ignoreCase = true) &&
                    it.id != (existing?.id ?: -1L)
            }
            if (duplicate != null) {
                onResult(
                    false,
                    if (isEn) "Category \"$cleanName\" already exists."
                    else "Kategori \"$cleanName\" sudah ada. Gunakan nama lain atau edit kategori tersebut."
                )
                return@launch
            }
            val now = System.currentTimeMillis()
            val actorName = _waliName.value.trim().ifBlank { "Admin Sekolah" }
            val nextSort = existing?.sortOrder
                ?: ((currentAll.filter { !it.isDeleted }.maxOfOrNull { it.sortOrder } ?: 0) + 1)
            val targetId = existing?.id?.takeIf { it > 0L }
                ?: com.example.data.remote.pocketbase.PbActivityCategoryDto.deterministicId(tenant, cleanName)
            val saved = ActivityCategory(
                id = targetId,
                schoolId = tenant,
                name = cleanName,
                description = cleanDesc,
                targetScope = targetScope.code,
                accentHex = cleanHex,
                sortOrder = nextSort,
                isActive = isActive,
                isDefault = existing?.isDefault ?: false,
                createdBy = existing?.createdBy?.ifBlank { actorName } ?: actorName,
                updatedBy = actorName,
                isDeleted = false,
                createdAt = existing?.createdAt?.takeIf { it > 0L } ?: now,
                updatedAt = maxOf(now, (existing?.updatedAt ?: 0L) + 1L)
            )
            repository.insertActivityCategory(saved)
            onResult(
                true,
                if (existing != null) {
                    if (isEn) "Category \"$cleanName\" updated." else "Kategori \"$cleanName\" diperbarui."
                } else {
                    if (isEn) "Category \"$cleanName\" added." else "Kategori kegiatan \"$cleanName\" ditambahkan."
                }
            )
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSingleActivityCategory(getApplication(), saved)
            }
        }
    }

    fun toggleActivityCategoryActive(
        category: ActivityCategory,
        isActive: Boolean,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!canManageActivityCategories()) {
            onResult(
                false,
                if (isEn) "Only School Admin or Main Admin can change categories."
                else "Hanya Admin Sekolah dan Admin Utama yang dapat mengubah status kategori."
            )
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val actorName = _waliName.value.trim().ifBlank { "Admin Sekolah" }
            val updated = category.copy(
                isActive = isActive,
                updatedBy = actorName,
                updatedAt = maxOf(now, category.updatedAt + 1L)
            )
            repository.insertActivityCategory(updated)
            onResult(
                true,
                if (isActive) {
                    if (isEn) "\"${category.name}\" enabled." else "Kategori \"${category.name}\" diaktifkan."
                } else {
                    if (isEn) "\"${category.name}\" disabled." else "Kategori \"${category.name}\" dinonaktifkan."
                }
            )
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSingleActivityCategory(getApplication(), updated)
            }
        }
    }

    fun deleteActivityCategory(
        category: ActivityCategory,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!canManageActivityCategories()) {
            onResult(
                false,
                if (isEn) "Only School Admin or Main Admin can delete categories."
                else "Hanya Admin Sekolah dan Admin Utama yang dapat menghapus kategori kegiatan."
            )
            return
        }
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val actorName = _waliName.value.trim().ifBlank { "Admin Sekolah" }
            val deleted = category.copy(
                isDeleted = true,
                isActive = false,
                updatedBy = actorName,
                updatedAt = maxOf(now, category.updatedAt + 1L)
            )
            repository.insertActivityCategory(deleted)
            onResult(
                true,
                if (isEn) "Category \"${category.name}\" removed."
                else "Kategori \"${category.name}\" dihapus."
            )
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSingleActivityCategory(getApplication(), deleted)
            }
        }
    }

    fun saveBatchActivityAttendance(
        category: ActivityCategory,
        dateKey: String,
        sessionTitle: String,
        students: List<ChildStudent>,
        statusByStudentKey: Map<String, ActivityAttendanceStatus>,
        notesByStudentKey: Map<String, String> = emptyMap(),
        inputMethod: String = ActivityAttendanceHelper.METHOD_MANUAL,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        val entriesToSave = students.mapNotNull { st ->
            val key = ActivityAttendanceHelper.studentMatchKey(st)
            val stStatus = statusByStudentKey[key] ?: return@mapNotNull null
            Triple(st, stStatus, notesByStudentKey[key].orEmpty().trim())
        }
        if (entriesToSave.isEmpty()) {
            onResult(
                false,
                if (isEn) "Mark at least one student first." else "Pilih status presensi minimal 1 siswa terlebih dahulu."
            )
            return
        }

        viewModelScope.launch {
            val tenant = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
            val cleanDateKey = dateKey.trim().ifBlank { ActivityAttendanceHelper.todayDateKey() }
            val dateMillis = ActivityAttendanceHelper.startOfDayMillis(cleanDateKey)
            val now = System.currentTimeMillis()
            val actorName = _waliName.value.trim().ifBlank { "Wali Asuh" }
            val actorUsername = _currentUsername.value.orEmpty().trim()
            val existingDayCat = repository.getActivityAttendanceRecordsBySchoolList(tenant)
                .filter { it.categoryId == category.id && it.dateKey == cleanDateKey }

            val savedList = entriesToSave.map { (st, stStatus, noteText) ->
                val studentKey = ActivityAttendanceHelper.studentMatchKey(st)
                val existing = existingDayCat.firstOrNull { ActivityAttendanceHelper.matchesStudent(it, st) }
                val recId = existing?.id?.takeIf { it > 0L }
                    ?: com.example.data.remote.pocketbase.PbActivityAttendanceRecordDto.deterministicId(
                        schoolId = tenant,
                        categoryId = category.id,
                        dateKey = cleanDateKey,
                        studentKey = studentKey
                    )
                ActivityAttendanceRecord(
                    id = recId,
                    schoolId = tenant,
                    categoryId = category.id,
                    categoryName = category.name,
                    dateKey = cleanDateKey,
                    activityDate = dateMillis,
                    sessionTitle = sessionTitle.trim(),
                    studentId = st.id,
                    studentName = st.name,
                    studentNik = com.example.util.StudentCsvParser.cleanDigitsOnly(st.nik),
                    studentNis = st.nis,
                    studentClass = st.classGrade,
                    studentDorm = st.dormitory,
                    studentJenjang = ActivityAttendanceHelper.detectStudentJenjang(st),
                    studentGender = st.gender.ifBlank { "L" },
                    status = stStatus.code,
                    notes = noteText,
                    inputMethod = inputMethod,
                    recordedByUsername = actorUsername,
                    recordedByName = actorName,
                    isDeleted = false,
                    createdAt = existing?.createdAt?.takeIf { it > 0L } ?: now,
                    updatedAt = maxOf(now, (existing?.updatedAt ?: 0L) + 1L)
                )
            }
            repository.insertAllActivityAttendanceRecords(savedList)
            onResult(
                true,
                if (isEn) "${savedList.size} activity attendance records saved."
                else "${savedList.size} presensi ${category.name} tersimpan."
            )
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadActivityAttendanceRecords(getApplication(), savedList)
            }
        }
    }

    fun saveSingleActivityAttendance(
        category: ActivityCategory,
        dateKey: String,
        sessionTitle: String,
        student: ChildStudent,
        status: ActivityAttendanceStatus,
        notes: String = "",
        inputMethod: String = ActivityAttendanceHelper.METHOD_MANUAL,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val key = ActivityAttendanceHelper.studentMatchKey(student)
        saveBatchActivityAttendance(
            category = category,
            dateKey = dateKey,
            sessionTitle = sessionTitle,
            students = listOf(student),
            statusByStudentKey = mapOf(key to status),
            notesByStudentKey = mapOf(key to notes),
            inputMethod = inputMethod,
            onResult = onResult
        )
    }

    fun deleteActivityAttendanceRecord(
        record: ActivityAttendanceRecord,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val deleted = record.copy(
                isDeleted = true,
                updatedAt = maxOf(now, record.updatedAt + 1L)
            )
            repository.insertActivityAttendanceRecord(deleted)
            onResult(
                true,
                if (isEn) "Attendance record removed." else "Catatan presensi dihapus."
            )
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                PocketBaseSyncManager.uploadSingleActivityAttendanceRecord(getApplication(), deleted)
            }
        }
    }

    fun syncActivityAttendanceOnlineQuietly() {
        if (isUnitTestEnvironment() || !PocketBaseConfig.isConfigured(getApplication())) return
        val activeSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            PocketBaseSyncManager.syncActivityAttendanceOnlineQuietly(
                getApplication(),
                activeSchool,
                repository
            )
        }
    }

    // =========================================================================
    // MODUL ALAT: CAM SCANNER (SIMPAN HD JPG & PDF LOKAL PERANGKAT)
    // =========================================================================
    val camScanRecords: StateFlow<List<CamScanRecord>> = repository.allCamScanRecords
        .stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun saveNewCamScan(
        title: String,
        imageUris: List<Uri>,
        mlkitPdfUri: Uri? = null,
        ownerRole: String = if (_currentUserRole.value == UserRole.PARENT) CamScanRecord.ROLE_PARENT else CamScanRecord.ROLE_WALI,
        ownerLabel: String = "",
        onResult: (Boolean, String, CamScanRecord?) -> Unit = { _, _, _ -> }
    ) {
        val context = getApplication<Application>()
        val isEn = AppLanguageManager.getStrings(context).isEnglish
        if (imageUris.isEmpty()) {
            onResult(
                false,
                if (isEn) "No scanned pages selected." else "Belum ada halaman hasil scan.",
                null
            )
            return
        }
        viewModelScope.launch {
            val savedPaths = CamScannerFileHelper.savePageUrisToHdJpgs(context, imageUris)
            if (savedPaths.isEmpty()) {
                onResult(
                    false,
                    if (isEn) "Failed to save scanned images." else "Gagal menyimpan hasil scan ke perangkat.",
                    null
                )
                return@launch
            }
            val now = System.currentTimeMillis()
            val cleanTitle = title.trim().ifBlank {
                val fmt = java.text.SimpleDateFormat("dd MMM HH:mm", Locale.getDefault())
                if (isEn) "Document ${fmt.format(java.util.Date(now))}" else "Scan Dokumen ${fmt.format(java.util.Date(now))}"
            }
            val savedPdfPath = if (mlkitPdfUri != null) {
                CamScannerFileHelper.saveMlKitPdfToInternal(context, mlkitPdfUri, cleanTitle)
            } else {
                ""
            }
            val resolvedLabel = ownerLabel.trim().ifBlank {
                if (ownerRole == CamScanRecord.ROLE_PARENT) {
                    if (isEn) "Parent Portal" else "Orang Tua"
                } else {
                    _waliName.value.ifBlank { "Wali Asuh" }
                }
            }
            val record = CamScanRecord(
                title = cleanTitle,
                ownerRole = ownerRole,
                ownerLabel = resolvedLabel,
                pagePathsJson = CamScanHelper.serializePagePaths(savedPaths),
                pdfPath = savedPdfPath,
                pageCount = savedPaths.size,
                totalSizeBytes = CamScanHelper.computeTotalBytes(savedPaths),
                createdAt = now,
                updatedAt = now
            )
            val newId = repository.insertCamScanRecord(record)
            val saved = record.copy(id = newId)
            onResult(
                true,
                if (isEn) "Scan saved (${savedPaths.size} HD page(s))." else "Hasil scan tersimpan (${savedPaths.size} halaman HD).",
                saved
            )
        }
    }

    fun appendPagesToCamScan(
        record: CamScanRecord,
        newImageUris: List<Uri>,
        onResult: (Boolean, String, CamScanRecord?) -> Unit = { _, _, _ -> }
    ) {
        val context = getApplication<Application>()
        val isEn = AppLanguageManager.getStrings(context).isEnglish
        if (newImageUris.isEmpty()) {
            onResult(false, if (isEn) "No pages selected." else "Tidak ada halaman dipilih.", record)
            return
        }
        viewModelScope.launch {
            val extraPaths = CamScannerFileHelper.savePageUrisToHdJpgs(context, newImageUris)
            if (extraPaths.isEmpty()) {
                onResult(false, if (isEn) "Failed to add pages." else "Gagal menambahkan halaman.", record)
                return@launch
            }
            val mergedPaths = record.getPagePathsList() + extraPaths
            // Hapus PDF lama yang hanya memuat halaman sebelumnya agar nanti di-generate ulang lengkap
            if (record.pdfPath.isNotBlank()) {
                CamScannerFileHelper.deleteLocalFiles(emptyList(), record.pdfPath)
            }
            val updated = record.copy(
                pagePathsJson = CamScanHelper.serializePagePaths(mergedPaths),
                pdfPath = "",
                pageCount = mergedPaths.size,
                totalSizeBytes = CamScanHelper.computeTotalBytes(mergedPaths),
                updatedAt = System.currentTimeMillis()
            )
            repository.updateCamScanRecord(updated)
            onResult(
                true,
                if (isEn) "Added ${extraPaths.size} page(s)." else "${extraPaths.size} halaman berhasil ditambahkan.",
                updated
            )
        }
    }

    fun renameCamScan(
        record: CamScanRecord,
        newTitle: String,
        onResult: (Boolean, String, CamScanRecord?) -> Unit = { _, _, _ -> }
    ) {
        val context = getApplication<Application>()
        val isEn = AppLanguageManager.getStrings(context).isEnglish
        val clean = newTitle.trim()
        if (clean.isBlank()) {
            onResult(false, if (isEn) "Title cannot be empty." else "Judul dokumen tidak boleh kosong.", record)
            return
        }
        viewModelScope.launch {
            val updated = record.copy(
                title = clean,
                updatedAt = System.currentTimeMillis()
            )
            repository.updateCamScanRecord(updated)
            onResult(
                true,
                if (isEn) "Document renamed." else "Nama dokumen diperbarui.",
                updated
            )
        }
    }

    fun removePageFromCamScan(
        record: CamScanRecord,
        pageIndex: Int,
        onResult: (Boolean, String, CamScanRecord?) -> Unit = { _, _, _ -> }
    ) {
        val context = getApplication<Application>()
        val isEn = AppLanguageManager.getStrings(context).isEnglish
        val existing = record.getPagePathsList()
        if (pageIndex !in existing.indices) {
            onResult(false, if (isEn) "Page not found." else "Halaman tidak ditemukan.", record)
            return
        }
        viewModelScope.launch {
            val removedPath = existing[pageIndex]
            val remaining = existing.filterIndexed { idx, _ -> idx != pageIndex }
            CamScannerFileHelper.deleteLocalFiles(listOf(removedPath), record.pdfPath)
            if (remaining.isEmpty()) {
                repository.deleteCamScanRecordById(record.id)
                onResult(
                    true,
                    if (isEn) "Last page removed; document deleted." else "Halaman terakhir dihapus; dokumen dihapus dari riwayat.",
                    null
                )
            } else {
                val updated = record.copy(
                    pagePathsJson = CamScanHelper.serializePagePaths(remaining),
                    pdfPath = "",
                    pageCount = remaining.size,
                    totalSizeBytes = CamScanHelper.computeTotalBytes(remaining),
                    updatedAt = System.currentTimeMillis()
                )
                repository.updateCamScanRecord(updated)
                onResult(
                    true,
                    if (isEn) "Page removed." else "Halaman dihapus.",
                    updated
                )
            }
        }
    }

    fun deleteCamScan(
        record: CamScanRecord,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val context = getApplication<Application>()
        val isEn = AppLanguageManager.getStrings(context).isEnglish
        viewModelScope.launch {
            CamScannerFileHelper.deleteLocalFiles(record.getPagePathsList(), record.pdfPath)
            repository.deleteCamScanRecordById(record.id)
            onResult(
                true,
                if (isEn) "Scan deleted from history." else "Riwayat scan berhasil dihapus."
            )
        }
    }

    // =====================================================================
    // MODUL CHECKLIST (SESI ADMIN UTAMA + CENTANG WALI ASUH + HISTORI)
    // =====================================================================

    val checklistSessions: StateFlow<List<ChecklistSession>> = combine(
        repository.allChecklistSessions,
        _schoolProfile
    ) { allSessions, profile ->
        val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
        allSessions
            .filter { !it.isDeleted && it.schoolId.equals(tenant, ignoreCase = true) }
            .sortedWith(
                compareByDescending<ChecklistSession> { it.isActive }
                    .thenByDescending { it.sessionDate }
                    .thenByDescending { it.updatedAt }
            )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val checklistRecords: StateFlow<List<ChecklistRecord>> = combine(
        repository.allChecklistRecords,
        _schoolProfile
    ) { allRecs, profile ->
        val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
        allRecs
            .filter { !it.isDeleted && it.schoolId.equals(tenant, ignoreCase = true) }
            .sortedByDescending { it.updatedAt }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun canManageChecklistSessions(): Boolean {
        val role = _currentUserRole.value
        return role == UserRole.ADMIN ||
            role == UserRole.SUPERADMIN ||
            isAnakAdminSekolah.value ||
            isAnakSuperAdmin.value
    }

    fun currentActorDisplayName(): String {
        return _waliName.value.trim().ifBlank {
            when (_currentUserRole.value) {
                UserRole.ADMIN -> "Admin Utama"
                UserRole.SUPERADMIN -> "Superadmin"
                else -> "Wali Asuh"
            }
        }
    }

    fun currentActorIdentifier(): String {
        return _currentUsername.value.orEmpty().trim().ifBlank {
            currentActorDisplayName().lowercase().replace(Regex("\\s+"), "_")
        }
    }

    fun syncChecklistOnlineQuietly(schoolId: String = _schoolProfile.value.tenantCode) {
        if (isUnitTestEnvironment()) return
        val tenant = schoolId.trim().ifBlank { "SRT1-KDR" }
        viewModelScope.launch {
            ChecklistPocketBaseSync.syncChecklistOnlineQuietly(
                context = getApplication(),
                schoolId = tenant,
                repository = repository
            )
        }
    }

    fun createChecklistSession(
        title: String,
        description: String = "",
        targetJenjang: String = ChecklistHelper.JENJANG_ALL,
        isActive: Boolean = true,
        onResult: (Boolean, String, ChecklistSession?) -> Unit = { _, _, _ -> }
    ) {
        val context = getApplication<Application>()
        val isEn = AppLanguageManager.getStrings(context).isEnglish
        if (!canManageChecklistSessions()) {
            onResult(
                false,
                if (isEn) "Only main Admin can create checklist sessions."
                else "Hanya Admin Utama yang dapat membuat sesi checklist.",
                null
            )
            return
        }
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) {
            onResult(
                false,
                if (isEn) "Session title is required." else "Judul sesi wajib diisi.",
                null
            )
            return
        }
        val tenant = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        val now = System.currentTimeMillis()
        val sessionId = PocketBaseSyncManager.generateCloudSafeId()
        val session = ChecklistSession(
            id = sessionId,
            title = cleanTitle,
            description = description.trim(),
            targetJenjang = ChecklistHelper.normalizeJenjangTarget(targetJenjang),
            isActive = isActive,
            createdBy = currentActorDisplayName(),
            createdById = currentActorIdentifier(),
            schoolId = tenant,
            sessionDate = now,
            isDeleted = false,
            createdAt = now,
            updatedAt = now
        )
        viewModelScope.launch {
            repository.insertChecklistSession(session)
            if (!isUnitTestEnvironment()) {
                launch {
                    ChecklistPocketBaseSync.uploadSingleSession(getApplication(), session)
                }
            }
            onResult(
                true,
                if (isEn) "Checklist session created." else "Sesi checklist berhasil dibuat.",
                session
            )
        }
    }

    fun setChecklistSessionActive(
        session: ChecklistSession,
        active: Boolean,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val context = getApplication<Application>()
        val isEn = AppLanguageManager.getStrings(context).isEnglish
        if (!canManageChecklistSessions()) {
            onResult(
                false,
                if (isEn) "Only main Admin can change session status."
                else "Hanya Admin Utama yang dapat mengubah status aktif sesi."
            )
            return
        }
        val updated = session.copy(
            isActive = active,
            updatedAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.updateChecklistSession(updated)
            if (!isUnitTestEnvironment()) {
                launch {
                    ChecklistPocketBaseSync.uploadSingleSession(getApplication(), updated)
                }
            }
            onResult(
                true,
                if (active) {
                    if (isEn) "Session activated." else "Sesi diaktifkan dan tampil di menu Checklist."
                } else {
                    if (isEn) "Session moved to history (read-only)."
                    else "Sesi dinonaktifkan dan dipindah ke Histori (hanya lihat)."
                }
            )
        }
    }

    fun deleteChecklistSession(
        session: ChecklistSession,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val context = getApplication<Application>()
        val isEn = AppLanguageManager.getStrings(context).isEnglish
        if (!canManageChecklistSessions()) {
            onResult(
                false,
                if (isEn) "Only main Admin can delete sessions."
                else "Hanya Admin Utama yang dapat menghapus sesi."
            )
            return
        }
        val deleted = session.copy(
            isActive = false,
            isDeleted = true,
            updatedAt = System.currentTimeMillis()
        )
        viewModelScope.launch {
            repository.updateChecklistSession(deleted)
            if (!isUnitTestEnvironment()) {
                launch {
                    ChecklistPocketBaseSync.uploadSingleSession(getApplication(), deleted)
                }
            }
            onResult(
                true,
                if (isEn) "Session deleted." else "Sesi checklist dihapus."
            )
        }
    }

    /**
     * Mencatat atau membatalkan centang seorang siswa dalam sesi aktif.
     * Jika Wali Asuh lain membatalkan centang, riwayat pencatat (ID, nama, waktu)
     * otomatis DIGANTIKAN oleh Wali Asuh yang membatalkan tersebut.
     */
    fun toggleChecklistRecord(
        session: ChecklistSession,
        row: ChecklistStudentRow,
        checked: Boolean,
        notes: String? = null,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val context = getApplication<Application>()
        val isEn = AppLanguageManager.getStrings(context).isEnglish
        if (!session.isActive) {
            onResult(
                false,
                if (isEn) "This session is inactive (read-only history)."
                else "Sesi ini sudah nonaktif (hanya bisa dilihat di histori)."
            )
            return
        }
        val now = System.currentTimeMillis()
        val actorName = currentActorDisplayName()
        val actorId = currentActorIdentifier()
        val tenant = _schoolProfile.value.tenantCode.ifBlank { session.schoolId.ifBlank { "SRT1-KDR" } }

        viewModelScope.launch {
            val existing = row.record ?: repository.getChecklistRecordBySessionAndStudent(
                sessionId = session.id,
                studentId = row.studentId
            )
            val saved = if (existing != null) {
                existing.copy(
                    isChecked = checked,
                    checkedAt = now,
                    checkedById = actorId,
                    checkedByName = actorName,
                    notes = notes?.trim() ?: existing.notes,
                    updatedAt = now
                ).also { repository.updateChecklistRecord(it) }
            } else {
                ChecklistRecord(
                    id = PocketBaseSyncManager.generateCloudSafeId(),
                    sessionId = session.id,
                    studentId = row.studentId,
                    studentName = row.studentName,
                    studentNis = row.studentNis,
                    studentClass = row.studentClass,
                    studentDorm = row.studentDorm,
                    studentJenjang = row.studentJenjang,
                    isChecked = checked,
                    checkedAt = now,
                    checkedById = actorId,
                    checkedByName = actorName,
                    notes = notes?.trim().orEmpty(),
                    schoolId = tenant,
                    isDeleted = false,
                    createdAt = now,
                    updatedAt = now
                ).also { repository.insertChecklistRecord(it) }
            }
            if (!isUnitTestEnvironment()) {
                launch {
                    ChecklistPocketBaseSync.uploadSingleRecord(getApplication(), saved)
                }
            }
            onResult(
                true,
                if (checked) {
                    if (isEn) "Checked by $actorName" else "Ditandai oleh $actorName"
                } else {
                    if (isEn) "Unchecked by $actorName" else "Dibatalkan oleh $actorName"
                }
            )
        }
    }

    // =====================================================================
    // MODUL HOME VISIT (MIRROR DI shared_journal_notes + MULTI-FOTO WEBP)
    // =====================================================================

    val homeVisitSessions: StateFlow<List<com.example.data.model.HomeVisitSession>> = combine(
        repository.allSharedJournalNotes,
        _schoolProfile
    ) { allNotes, profile ->
        val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
        allNotes
            .filter {
                !it.isDeleted &&
                    it.schoolId.equals(tenant, ignoreCase = true) &&
                    it.category.equals(SharedJournalHelper.CATEGORY_HOME_VISIT_SESSION_MIRROR, ignoreCase = true)
            }
            .mapNotNull { com.example.data.model.HomeVisitHelper.parseSessionFromNote(it) }
            .sortedWith(
                compareByDescending<com.example.data.model.HomeVisitSession> { it.isActive }
                    .thenByDescending { it.sessionDate }
                    .thenByDescending { it.updatedAt }
            )
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val homeVisitReports: StateFlow<List<com.example.data.model.HomeVisitReport>> = combine(
        repository.allSharedJournalNotes,
        _schoolProfile
    ) { allNotes, profile ->
        val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
        allNotes
            .filter {
                !it.isDeleted &&
                    it.schoolId.equals(tenant, ignoreCase = true) &&
                    it.category.equals(SharedJournalHelper.CATEGORY_HOME_VISIT_REPORT_MIRROR, ignoreCase = true)
            }
            .mapNotNull { com.example.data.model.HomeVisitHelper.parseReportFromNote(it) }
            .sortedByDescending { it.visitDate }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    fun canManageHomeVisitSessions(): Boolean = canManageChecklistSessions()

    fun createHomeVisitSession(
        title: String,
        description: String = "",
        isActive: Boolean = true,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val context = getApplication<Application>()
        val isEn = AppLanguageManager.getStrings(context).isEnglish
        if (!canManageHomeVisitSessions()) {
            onResult(
                false,
                if (isEn) "Only main Admin can create Home Visit sessions."
                else "Hanya Admin Utama yang dapat membuat sesi Home Visit."
            )
            return
        }
        val cleanTitle = title.trim()
        if (cleanTitle.isBlank()) {
            onResult(false, if (isEn) "Session title is required." else "Nama sesi wajib diisi.")
            return
        }
        val tenant = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        val now = System.currentTimeMillis()
        val session = com.example.data.model.HomeVisitSession(
            id = PocketBaseSyncManager.generateCloudSafeId(),
            schoolId = tenant,
            title = cleanTitle,
            description = description.trim(),
            isActive = isActive,
            sessionDate = now,
            createdBy = currentActorDisplayName(),
            createdById = currentActorIdentifier(),
            isDeleted = false,
            createdAt = now,
            updatedAt = now
        )
        val mirror = com.example.data.model.HomeVisitHelper.sessionToMirrorNote(session)
        viewModelScope.launch {
            repository.insertSharedJournalNote(mirror)
            if (!isUnitTestEnvironment()) {
                launch(Dispatchers.IO) {
                    PocketBaseSyncManager.uploadSingleSharedJournalNote(getApplication(), mirror)
                }
            }
            onResult(
                true,
                if (isEn) "Home Visit session created." else "Sesi Home Visit berhasil dibuat."
            )
        }
    }

    fun setHomeVisitSessionActive(
        session: com.example.data.model.HomeVisitSession,
        active: Boolean,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val context = getApplication<Application>()
        val isEn = AppLanguageManager.getStrings(context).isEnglish
        if (!canManageHomeVisitSessions()) {
            onResult(false, if (isEn) "Only main Admin can update sessions." else "Hanya Admin Utama yang dapat mengubah status sesi.")
            return
        }
        val updated = session.copy(
            isActive = active,
            updatedAt = maxOf(System.currentTimeMillis(), session.updatedAt + 1L)
        )
        val mirror = com.example.data.model.HomeVisitHelper.sessionToMirrorNote(updated)
        viewModelScope.launch {
            repository.updateSharedJournalNote(mirror)
            if (!isUnitTestEnvironment()) {
                launch(Dispatchers.IO) {
                    PocketBaseSyncManager.uploadSingleSharedJournalNote(getApplication(), mirror)
                }
            }
            onResult(
                true,
                if (active) {
                    if (isEn) "Session activated." else "Sesi diaktifkan."
                } else {
                    if (isEn) "Session closed." else "Sesi dinonaktifkan."
                }
            )
        }
    }

    fun deleteHomeVisitSession(
        session: com.example.data.model.HomeVisitSession,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val context = getApplication<Application>()
        val isEn = AppLanguageManager.getStrings(context).isEnglish
        if (!canManageHomeVisitSessions()) {
            onResult(false, if (isEn) "Only main Admin can delete sessions." else "Hanya Admin Utama yang dapat menghapus sesi.")
            return
        }
        val deleted = session.copy(
            isDeleted = true,
            updatedAt = maxOf(System.currentTimeMillis(), session.updatedAt + 1L)
        )
        val mirror = com.example.data.model.HomeVisitHelper.sessionToMirrorNote(deleted)
        viewModelScope.launch {
            repository.updateSharedJournalNote(mirror)
            if (!isUnitTestEnvironment()) {
                launch(Dispatchers.IO) {
                    PocketBaseSyncManager.uploadSingleSharedJournalNote(getApplication(), mirror)
                }
            }
            onResult(true, if (isEn) "Session deleted." else "Sesi berhasil dihapus.")
        }
    }

    fun saveHomeVisitReport(
        existing: com.example.data.model.HomeVisitReport? = null,
        sessionId: Long,
        sessionTitle: String,
        studentId: Long,
        studentName: String,
        studentClass: String,
        studentAddress: String,
        parentName: String,
        visitDate: Long,
        officerName: String,
        reportText: String,
        photos: List<JournalImageAttachment>,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val context = getApplication<Application>()
        val isEn = AppLanguageManager.getStrings(context).isEnglish
        val isAdmin = canManageHomeVisitSessions()
        if (existing != null && !com.example.data.model.HomeVisitHelper.canEditReport(
                report = existing,
                currentUsername = _currentUsername.value,
                currentWaliName = _waliName.value,
                isAdmin = isAdmin
            )
        ) {
            onResult(
                false,
                if (isEn) "Only the author or Main Admin can edit this report."
                else "Hanya penginput laporan atau Admin Utama yang dapat mengedit laporan ini."
            )
            return
        }
        if (studentName.isBlank()) {
            onResult(false, if (isEn) "Student name is required." else "Nama siswa wajib diisi.")
            return
        }
        if (reportText.isBlank()) {
            onResult(false, if (isEn) "Visit report notes are required." else "Laporan kunjungan wajib diisi.")
            return
        }
        if (photos.size !in com.example.data.model.HomeVisitHelper.MIN_PHOTOS..com.example.data.model.HomeVisitHelper.MAX_PHOTOS) {
            onResult(
                false,
                if (isEn) "Please attach between 2 and 4 documentation photos."
                else "Wajib melampirkan 2 sampai 4 foto dokumentasi."
            )
            return
        }
        val tenant = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        val now = System.currentTimeMillis()
        val report = if (existing != null) {
            existing.copy(
                sessionId = sessionId,
                sessionTitle = sessionTitle.trim(),
                studentId = studentId,
                studentName = studentName.trim(),
                studentClass = studentClass.trim(),
                studentAddress = studentAddress.trim(),
                parentName = parentName.trim(),
                visitDate = visitDate,
                officerName = officerName.trim().ifBlank { existing.officerName },
                reportText = reportText.trim(),
                photos = photos.take(com.example.data.model.HomeVisitHelper.MAX_PHOTOS),
                isDeleted = false,
                updatedAt = maxOf(now, existing.updatedAt + 1L)
            )
        } else {
            com.example.data.model.HomeVisitReport(
                id = PocketBaseSyncManager.generateCloudSafeId(),
                schoolId = tenant,
                sessionId = sessionId,
                sessionTitle = sessionTitle.trim(),
                studentId = studentId,
                studentName = studentName.trim(),
                studentClass = studentClass.trim(),
                studentAddress = studentAddress.trim(),
                parentName = parentName.trim(),
                visitDate = visitDate,
                officerName = officerName.trim().ifBlank { currentActorDisplayName() },
                officerUsername = currentActorIdentifier(),
                reportText = reportText.trim(),
                photos = photos.take(com.example.data.model.HomeVisitHelper.MAX_PHOTOS),
                isDeleted = false,
                createdAt = now,
                updatedAt = now
            )
        }
        val mirror = com.example.data.model.HomeVisitHelper.reportToMirrorNote(report)
        viewModelScope.launch {
            if (existing != null) {
                repository.updateSharedJournalNote(mirror)
            } else {
                repository.insertSharedJournalNote(mirror)
            }
            if (!isUnitTestEnvironment()) {
                launch(Dispatchers.IO) {
                    val uploaded = PocketBaseSyncManager.uploadPendingSharedJournalImages(getApplication(), mirror)
                    val finalToSync = if (uploaded != null && uploaded.imageUrlsJson != mirror.imageUrlsJson) {
                        repository.updateSharedJournalNote(uploaded)
                        uploaded
                    } else {
                        mirror
                    }
                    PocketBaseSyncManager.uploadSingleSharedJournalNote(getApplication(), finalToSync)
                }
            }
            onResult(
                true,
                if (existing != null) {
                    if (isEn) "Home Visit report updated." else "Laporan Home Visit berhasil diperbarui."
                } else {
                    if (isEn) "Home Visit report saved." else "Laporan Home Visit berhasil disimpan."
                }
            )
        }
    }

    fun deleteHomeVisitReport(
        report: com.example.data.model.HomeVisitReport,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val context = getApplication<Application>()
        val isEn = AppLanguageManager.getStrings(context).isEnglish
        if (!canManageHomeVisitSessions()) {
            onResult(
                false,
                if (isEn) "Only Main Admin can delete Home Visit reports."
                else "Hanya Admin Utama yang dapat menghapus laporan Home Visit."
            )
            return
        }
        val deleted = report.copy(
            isDeleted = true,
            updatedAt = maxOf(System.currentTimeMillis(), report.updatedAt + 1L)
        )
        val mirror = com.example.data.model.HomeVisitHelper.reportToMirrorNote(deleted)
        viewModelScope.launch {
            repository.updateSharedJournalNote(mirror)
            if (!isUnitTestEnvironment()) {
                launch(Dispatchers.IO) {
                    PocketBaseSyncManager.uploadSingleSharedJournalNote(getApplication(), mirror)
                }
            }
            onResult(true, if (isEn) "Report deleted." else "Laporan berhasil dihapus.")
        }
    }

    // =====================================================================
    // PROFIL RUMAH & MULTI NO. HP ORANG TUA (MIRROR DI shared_journal_notes)
    // =====================================================================

    val studentHomeProfiles: StateFlow<Map<Long, com.example.data.model.StudentHomeProfile>> = combine(
        repository.allSharedJournalNotes,
        _schoolProfile
    ) { allNotes, profile ->
        val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
        allNotes
            .filter {
                !it.isDeleted &&
                    it.schoolId.equals(tenant, ignoreCase = true) &&
                    it.category.equals(SharedJournalHelper.CATEGORY_STUDENT_HOME_PROFILE_MIRROR, ignoreCase = true)
            }
            .mapNotNull { com.example.data.model.StudentHomeProfileHelper.parseFromNote(it) }
            .sortedByDescending { it.updatedAt }
            .associateBy { it.studentId }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    fun saveStudentHomeProfile(
        profile: com.example.data.model.StudentHomeProfile,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val context = getApplication<Application>()
        val isEn = AppLanguageManager.getStrings(context).isEnglish
        if (profile.studentId <= 0L) {
            onResult(false, if (isEn) "Invalid student ID." else "ID siswa tidak valid.")
            return
        }
        val targetStudent = students.value.firstOrNull { it.id == profile.studentId }
        if (targetStudent == null || !canCurrentUserEditStudent(targetStudent)) {
            onResult(
                false,
                if (isEn) "Only the claiming caregiver, tandem, or Main Admin can edit contact & home location."
                else "Hanya Wali Asuh yang mengklaim, tandem, atau Admin Utama yang dapat mengubah kontak & lokasi rumah."
            )
            return
        }
        val tenant = _schoolProfile.value.tenantCode.ifBlank { profile.schoolId.ifBlank { "SRT1-KDR" } }
        val existingNoteId = studentHomeProfiles.value[profile.studentId]?.noteId ?: profile.noteId
        val noteId = if (existingNoteId > 0L) existingNoteId else PocketBaseSyncManager.generateCloudSafeId()
        val finalProfile = profile.copy(
            noteId = noteId,
            schoolId = tenant,
            phones = profile.phones.filter { it.phone.isNotBlank() }.take(com.example.data.model.StudentHomeProfileHelper.MAX_PHONES),
            mapLink = profile.mapLink.trim(),
            homePhotos = profile.homePhotos.take(com.example.data.model.StudentHomeProfileHelper.MAX_HOME_PHOTOS),
            updatedAt = System.currentTimeMillis()
        )
        val mirror = com.example.data.model.StudentHomeProfileHelper.toMirrorNote(
            profile = finalProfile,
            authorUsername = currentActorIdentifier(),
            authorName = currentActorDisplayName()
        )
        viewModelScope.launch {
            if (existingNoteId > 0L) {
                repository.updateSharedJournalNote(mirror)
            } else {
                repository.insertSharedJournalNote(mirror)
            }
            if (!isUnitTestEnvironment()) {
                launch(Dispatchers.IO) {
                    val uploaded = PocketBaseSyncManager.uploadPendingSharedJournalImages(getApplication(), mirror)
                    val finalToSync = if (uploaded != null && uploaded.imageUrlsJson != mirror.imageUrlsJson) {
                        repository.updateSharedJournalNote(uploaded)
                        uploaded
                    } else {
                        mirror
                    }
                    PocketBaseSyncManager.uploadSingleSharedJournalNote(getApplication(), finalToSync)
                }
            }
            onResult(
                true,
                if (isEn) "Home & contact profile saved." else "Kontak & lokasi rumah berhasil disimpan."
            )
        }
    }

    // =====================================================================
    // INSTRUMEN ASESMEN AWAL SISWA (BASELINE ASSESSMENT MIRROR)
    // =====================================================================

    val studentBaselineAssessments: StateFlow<Map<Long, com.example.data.model.StudentBaselineAssessment>> = combine(
        repository.allSharedJournalNotes,
        _schoolProfile
    ) { allNotes, profile ->
        val tenant = profile.tenantCode.ifBlank { "SRT1-KDR" }
        allNotes
            .filter {
                !it.isDeleted &&
                    it.schoolId.equals(tenant, ignoreCase = true) &&
                    it.category.equals(SharedJournalHelper.CATEGORY_STUDENT_BASELINE_MIRROR, ignoreCase = true)
            }
            .mapNotNull { com.example.data.model.StudentBaselineAssessmentHelper.parseFromNote(it) }
            .sortedByDescending { it.updatedAt }
            .associateBy { it.studentId }
    }.stateIn(viewModelScope, SharingStarted.Eagerly, emptyMap())

    fun saveStudentBaselineAssessment(
        assessment: com.example.data.model.StudentBaselineAssessment,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val context = getApplication<Application>()
        val isEn = AppLanguageManager.getStrings(context).isEnglish
        if (assessment.studentId <= 0L) {
            onResult(false, if (isEn) "Invalid student ID." else "ID siswa tidak valid.")
            return
        }
        val role = _currentUserRole.value
        val activeParentStudentId = activeParentAccessLink.value?.studentId ?: _currentParentStudentId.value
        val allowed = when (role) {
            UserRole.PARENT -> activeParentStudentId == assessment.studentId
            UserRole.ADMIN, UserRole.SUPERADMIN -> true
            UserRole.WALI -> {
                val targetStudent = students.value.firstOrNull { it.id == assessment.studentId }
                isAnakAdminSekolah.value || (targetStudent != null && canCurrentUserEditStudent(targetStudent))
            }
            else -> false
        }
        if (!allowed) {
            onResult(
                false,
                if (isEn) "You do not have permission to edit this baseline assessment."
                else "Anda tidak memiliki izin untuk mengubah asesmen awal siswa ini."
            )
            return
        }

        val tenant = _schoolProfile.value.tenantCode.ifBlank { assessment.schoolId.ifBlank { "SRT1-KDR" } }
        val existing = studentBaselineAssessments.value[assessment.studentId]
        val isSubmitIncoming = assessment.status.equals(
            com.example.data.model.StudentBaselineAssessmentHelper.STATUS_SUBMITTED,
            ignoreCase = true
        )
        if (role == UserRole.PARENT && existing?.isUnlockedForParent != true) {
            onResult(
                false,
                if (isEn) "Baseline assessment editing is currently locked by the caregiver."
                else "Akses pengisian Asesmen Awal sedang dikunci oleh Wali Asuh."
            )
            return
        }
        val existingNoteId = existing?.noteId ?: assessment.noteId
        val noteId = if (existingNoteId > 0L) existingNoteId else PocketBaseSyncManager.generateCloudSafeId()
        val sanitized = if (role == UserRole.PARENT) {
            com.example.data.model.StudentBaselineAssessmentHelper.preserveWaliRisk(assessment, existing).copy(
                // Auto-lock once parent submits; keep unlocked while still saving draft
                isUnlockedForParent = !isSubmitIncoming,
                lockUpdatedBy = if (isSubmitIncoming) "Sistem (Otomatis setelah kirim)" else existing?.lockUpdatedBy.orEmpty(),
                lockUpdatedAt = if (isSubmitIncoming) System.currentTimeMillis() else (existing?.lockUpdatedAt ?: 0L)
            )
        } else {
            assessment.copy(
                isUnlockedForParent = existing?.isUnlockedForParent ?: assessment.isUnlockedForParent,
                lockUpdatedBy = existing?.lockUpdatedBy ?: assessment.lockUpdatedBy,
                lockUpdatedAt = existing?.lockUpdatedAt ?: assessment.lockUpdatedAt
            )
        }
        val actorDisplay = if (role == UserRole.PARENT) {
            assessment.filledByName.trim().ifBlank { "Orang Tua / Wali" }
        } else {
            currentActorDisplayName()
        }
        val actorUser = if (role == UserRole.PARENT) {
            activeParentAccessLink.value?.username?.trim().orEmpty().ifBlank { "parent_${assessment.studentId}" }
        } else {
            currentActorIdentifier()
        }
        val finalAssessment = sanitized.copy(
            noteId = noteId,
            schoolId = tenant,
            sourceRole = sanitized.sourceRole.ifBlank { if (role == UserRole.PARENT) "Orang Tua" else "Wali Asuh" },
            filledByName = actorDisplay,
            assessmentDate = sanitized.assessmentDate.ifBlank {
                com.example.data.model.StudentBaselineAssessmentHelper.todayDateLabel()
            },
            updatedAt = System.currentTimeMillis()
        )
        val mirror = com.example.data.model.StudentBaselineAssessmentHelper.toMirrorNote(
            assessment = finalAssessment,
            authorUsername = actorUser,
            authorName = actorDisplay
        )
        val isSubmit = finalAssessment.status.equals(
            com.example.data.model.StudentBaselineAssessmentHelper.STATUS_SUBMITTED,
            ignoreCase = true
        )
        viewModelScope.launch {
            if (existingNoteId > 0L) {
                repository.updateSharedJournalNote(mirror)
            } else {
                repository.insertSharedJournalNote(mirror)
            }
            if (!isUnitTestEnvironment()) {
                launch(Dispatchers.IO) {
                    PocketBaseSyncManager.uploadSingleSharedJournalNote(getApplication(), mirror)
                }
            }
            val msg = when {
                isSubmit && isEn -> "Baseline assessment sent & automatically locked."
                isSubmit -> "Asesmen awal berhasil dikirim & otomatis dikunci."
                isEn -> "Baseline assessment draft saved."
                else -> "Draf asesmen awal berhasil disimpan."
            }
            onResult(true, msg)
        }
    }

    fun setStudentBaselineAccess(
        studentId: Long,
        unlocked: Boolean,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val context = getApplication<Application>()
        val isEn = AppLanguageManager.getStrings(context).isEnglish
        val role = _currentUserRole.value
        val allowed = role == UserRole.ADMIN || role == UserRole.SUPERADMIN || role == UserRole.WALI
        if (!allowed || studentId <= 0L) {
            onResult(
                false,
                if (isEn) "Only Caregivers or Admins can unlock/lock baseline assessment access."
                else "Hanya Wali Asuh atau Admin yang dapat membuka/mengunci akses Asesmen Awal."
            )
            return
        }
        val targetStudent = students.value.firstOrNull { it.id == studentId }
        val existing = studentBaselineAssessments.value[studentId]
            ?: targetStudent?.let { com.example.data.model.StudentBaselineAssessmentHelper.prefillFromStudent(it) }
            ?: com.example.data.model.StudentBaselineAssessment(studentId = studentId)
        val tenant = _schoolProfile.value.tenantCode.ifBlank { existing.schoolId.ifBlank { "SRT1-KDR" } }
        val existingNoteId = studentBaselineAssessments.value[studentId]?.noteId ?: 0L
        val noteId = if (existingNoteId > 0L) existingNoteId else PocketBaseSyncManager.generateCloudSafeId()
        val now = System.currentTimeMillis()
        val updated = existing.copy(
            noteId = noteId,
            schoolId = tenant,
            isUnlockedForParent = unlocked,
            lockUpdatedBy = currentActorDisplayName(),
            lockUpdatedAt = now,
            updatedAt = now
        )
        val mirror = com.example.data.model.StudentBaselineAssessmentHelper.toMirrorNote(
            assessment = updated,
            authorUsername = currentActorIdentifier(),
            authorName = updated.filledByName.ifBlank { currentActorDisplayName() }
        )
        viewModelScope.launch {
            if (existingNoteId > 0L) {
                repository.updateSharedJournalNote(mirror)
            } else {
                repository.insertSharedJournalNote(mirror)
            }
            if (!isUnitTestEnvironment()) {
                launch(Dispatchers.IO) {
                    PocketBaseSyncManager.uploadSingleSharedJournalNote(getApplication(), mirror)
                }
            }
            onResult(
                true,
                if (unlocked) {
                    if (isEn) "Baseline assessment unlocked for parents."
                    else "Akses pengisian Asesmen Awal dibuka untuk orang tua."
                } else {
                    if (isEn) "Baseline assessment locked."
                    else "Akses pengisian Asesmen Awal dikunci."
                }
            )
        }
    }

    fun setBulkStudentBaselineAccess(
        studentIds: List<Long>,
        unlocked: Boolean,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val context = getApplication<Application>()
        val isEn = AppLanguageManager.getStrings(context).isEnglish
        val role = _currentUserRole.value
        val allowed = role == UserRole.ADMIN || role == UserRole.SUPERADMIN || role == UserRole.WALI
        val cleanIds = studentIds.filter { it > 0L }.distinct()
        if (!allowed || cleanIds.isEmpty()) {
            onResult(false, if (isEn) "No valid students selected." else "Tidak ada siswa valid.")
            return
        }
        val tenant = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        val actorName = currentActorDisplayName()
        val actorUser = currentActorIdentifier()
        val now = System.currentTimeMillis()
        viewModelScope.launch {
            val mirrorsToSync = mutableListOf<SharedJournalNote>()
            cleanIds.forEach { stId ->
                val targetStudent = students.value.firstOrNull { it.id == stId }
                val existing = studentBaselineAssessments.value[stId]
                    ?: targetStudent?.let { com.example.data.model.StudentBaselineAssessmentHelper.prefillFromStudent(it) }
                    ?: com.example.data.model.StudentBaselineAssessment(studentId = stId)
                val existingNoteId = studentBaselineAssessments.value[stId]?.noteId ?: 0L
                val noteId = if (existingNoteId > 0L) existingNoteId else PocketBaseSyncManager.generateCloudSafeId()
                val updated = existing.copy(
                    noteId = noteId,
                    schoolId = tenant,
                    isUnlockedForParent = unlocked,
                    lockUpdatedBy = actorName,
                    lockUpdatedAt = now,
                    updatedAt = now
                )
                val mirror = com.example.data.model.StudentBaselineAssessmentHelper.toMirrorNote(
                    assessment = updated,
                    authorUsername = actorUser,
                    authorName = updated.filledByName.ifBlank { actorName }
                )
                if (existingNoteId > 0L) {
                    repository.updateSharedJournalNote(mirror)
                } else {
                    repository.insertSharedJournalNote(mirror)
                }
                mirrorsToSync.add(mirror)
            }
            if (!isUnitTestEnvironment()) {
                launch(Dispatchers.IO) {
                    mirrorsToSync.forEach { mirror ->
                        PocketBaseSyncManager.uploadSingleSharedJournalNote(getApplication(), mirror)
                    }
                }
            }
            onResult(
                true,
                if (unlocked) {
                    if (isEn) "Unlocked for ${cleanIds.size} students."
                    else "Asesmen Awal dibuka untuk ${cleanIds.size} siswa."
                } else {
                    if (isEn) "Locked for ${cleanIds.size} students."
                    else "Asesmen Awal dikunci untuk ${cleanIds.size} siswa."
                }
            )
        }
    }

    fun saveStudentBaselineRisk(
        studentId: Long,
        riskLevel: String,
        riskNote: String,
        onResult: (Boolean, String) -> Unit = { _, _ -> }
    ) {
        val context = getApplication<Application>()
        val isEn = AppLanguageManager.getStrings(context).isEnglish
        val role = _currentUserRole.value
        val allowed = role == UserRole.ADMIN || role == UserRole.SUPERADMIN || role == UserRole.WALI
        if (!allowed) {
            onResult(
                false,
                if (isEn) "Only Caregivers or Admins can set the initial risk level (H04)."
                else "Hanya Wali Asuh atau Admin yang dapat mengisi Ringkasan Risiko Awal (H04)."
            )
            return
        }
        val targetStudent = students.value.firstOrNull { it.id == studentId }
        val existing = studentBaselineAssessments.value[studentId]
            ?: targetStudent?.let { com.example.data.model.StudentBaselineAssessmentHelper.prefillFromStudent(it) }
            ?: com.example.data.model.StudentBaselineAssessment(studentId = studentId)
        val updated = existing.copy(
            h04RiskLevel = riskLevel.trim().uppercase(java.util.Locale.ROOT),
            h04RiskNote = riskNote.trim(),
            h04UpdatedBy = currentActorDisplayName(),
            h04UpdatedAt = System.currentTimeMillis(),
            updatedAt = System.currentTimeMillis()
        )
        val tenant = _schoolProfile.value.tenantCode.ifBlank { existing.schoolId.ifBlank { "SRT1-KDR" } }
        val existingNoteId = studentBaselineAssessments.value[studentId]?.noteId ?: 0L
        val noteId = if (existingNoteId > 0L) existingNoteId else PocketBaseSyncManager.generateCloudSafeId()
        val finalObj = updated.copy(noteId = noteId, schoolId = tenant)
        val mirror = com.example.data.model.StudentBaselineAssessmentHelper.toMirrorNote(
            assessment = finalObj,
            authorUsername = currentActorIdentifier(),
            authorName = finalObj.filledByName.ifBlank { currentActorDisplayName() }
        )
        viewModelScope.launch {
            if (existingNoteId > 0L) {
                repository.updateSharedJournalNote(mirror)
            } else {
                repository.insertSharedJournalNote(mirror)
            }
            if (!isUnitTestEnvironment()) {
                launch(Dispatchers.IO) {
                    PocketBaseSyncManager.uploadSingleSharedJournalNote(getApplication(), mirror)
                }
            }
            onResult(
                true,
                if (isEn) "Initial risk summary (H04) saved."
                else "Ringkasan Risiko Awal (H04) berhasil disimpan."
            )
        }
    }

    // --- Tukar Shift Wali Asuh (1 Tanggal & Beda Tanggal, Sinkron via Mirror Shared Journal) ---

    val waliShiftSwapLogs: StateFlow<List<com.example.data.model.WaliShiftSwapLog>> = combine(
        repository.allSharedJournalNotes,
        _schoolProfile
    ) { notes, profile ->
        val activeSchool = profile.tenantCode.trim().ifBlank { "SRT1-KDR" }
        notes.asSequence()
            .filter { !it.isDeleted && it.schoolId.equals(activeSchool, ignoreCase = true) }
            .filter { it.category.equals(com.example.data.model.SharedJournalHelper.CATEGORY_WALI_SHIFT_SWAP_MIRROR, ignoreCase = true) }
            .mapNotNull { com.example.data.model.WaliShiftSwapHelper.parseFromNote(it) }
            .sortedWith(
                compareByDescending<com.example.data.model.WaliShiftSwapLog> { it.createdAt }
                    .thenByDescending { it.updatedAt }
            )
            .toList()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun executeWaliShiftSwap(
        leftEntry: WaliScheduleEntry,
        leftDay: Int,
        rightEntry: WaliScheduleEntry,
        rightDay: Int,
        movePinnedTasks: Boolean,
        reason: String,
        onResult: (Boolean, String) -> Unit
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!canManageSchoolSchedule()) {
            onResult(
                false,
                if (isEn) "Only the main admin can swap shifts." else "Hanya Admin Utama yang dapat menukar shift."
            )
            return
        }
        val maxLeftDay = WaliScheduleHelper.daysInMonth(leftEntry.monthKey)
        val maxRightDay = WaliScheduleHelper.daysInMonth(rightEntry.monthKey)
        val safeLeftDay = leftDay.coerceIn(1, maxLeftDay)
        val safeRightDay = rightDay.coerceIn(1, maxRightDay)

        val isSameEntry = leftEntry.id == rightEntry.id
        if (isSameEntry && safeLeftDay == safeRightDay) {
            onResult(
                false,
                if (isEn) "Choose two different caregivers or different dates." else "Pilih 2 Wali Asuh berbeda atau tanggal berbeda."
            )
            return
        }

        val now = System.currentTimeMillis()
        val actor = scheduleActorName()
        val actorUser = currentActorIdentifier()
        val tenant = _schoolProfile.value.tenantCode.trim().ifBlank { leftEntry.schoolId.ifBlank { "SRT1-KDR" } }
        val isCrossDate = leftEntry.monthKey != rightEntry.monthKey || safeLeftDay != safeRightDay

        val leftCodes = WaliScheduleHelper.parseDayCodes(leftEntry.dayCodesJson).toMutableMap()
        val rightCodes = if (isSameEntry) leftCodes else WaliScheduleHelper.parseDayCodes(rightEntry.dayCodesJson).toMutableMap()
        val leftOldShift = leftCodes[safeLeftDay].orEmpty().trim().uppercase()
        val rightOldShift = rightCodes[safeRightDay].orEmpty().trim().uppercase()

        val leftPinsMap = WaliScheduleHelper.parseDayPins(leftEntry.dayPinsJson).toMutableMap()
        val rightPinsMap = if (isSameEntry) leftPinsMap else WaliScheduleHelper.parseDayPins(rightEntry.dayPinsJson).toMutableMap()
        val leftOldPins = leftPinsMap[safeLeftDay].orEmpty()
        val rightOldPins = rightPinsMap[safeRightDay].orEmpty()

        val leftLeave = WaliScheduleHelper.parseDayLeaves(leftEntry.dayLeaveJson)[safeLeftDay]?.status.orEmpty()
        val rightLeave = WaliScheduleHelper.parseDayLeaves(rightEntry.dayLeaveJson)[safeRightDay]?.status.orEmpty()

        if (rightOldShift.isBlank()) leftCodes.remove(safeLeftDay) else leftCodes[safeLeftDay] = rightOldShift
        if (leftOldShift.isBlank()) rightCodes.remove(safeRightDay) else rightCodes[safeRightDay] = leftOldShift

        if (movePinnedTasks) {
            if (rightOldPins.isEmpty()) leftPinsMap.remove(safeLeftDay) else leftPinsMap[safeLeftDay] = rightOldPins
            if (leftOldPins.isEmpty()) rightPinsMap.remove(safeRightDay) else rightPinsMap[safeRightDay] = leftOldPins
        }

        val updatedEntries = if (isSameEntry) {
            listOf(
                leftEntry.copy(
                    dayCodesJson = WaliScheduleHelper.serializeDayCodes(leftCodes),
                    dayPinsJson = if (movePinnedTasks) WaliScheduleHelper.serializeDayPins(leftPinsMap) else leftEntry.dayPinsJson,
                    updatedBy = actor,
                    updatedAt = now
                )
            )
        } else {
            listOf(
                leftEntry.copy(
                    dayCodesJson = WaliScheduleHelper.serializeDayCodes(leftCodes),
                    dayPinsJson = if (movePinnedTasks) WaliScheduleHelper.serializeDayPins(leftPinsMap) else leftEntry.dayPinsJson,
                    updatedBy = actor,
                    updatedAt = now
                ),
                rightEntry.copy(
                    dayCodesJson = WaliScheduleHelper.serializeDayCodes(rightCodes),
                    dayPinsJson = if (movePinnedTasks) WaliScheduleHelper.serializeDayPins(rightPinsMap) else rightEntry.dayPinsJson,
                    updatedBy = actor,
                    updatedAt = now
                )
            )
        }

        val log = com.example.data.model.WaliShiftSwapLog(
            noteId = PocketBaseSyncManager.generateCloudSafeId(),
            schoolId = tenant,
            isCrossDate = isCrossDate,
            leftMonthKey = leftEntry.monthKey,
            leftDay = safeLeftDay,
            leftEntryId = leftEntry.id,
            leftWaliUsername = leftEntry.waliUsername,
            leftWaliName = leftEntry.waliName,
            leftWaliCode = leftEntry.waliCode,
            leftOldShift = leftOldShift,
            leftNewShift = rightOldShift,
            leftOldPinsJson = com.example.data.model.WaliShiftSwapHelper.serializePinsForDay(leftOldPins),
            leftLeaveStatus = leftLeave,
            rightMonthKey = rightEntry.monthKey,
            rightDay = safeRightDay,
            rightEntryId = rightEntry.id,
            rightWaliUsername = rightEntry.waliUsername,
            rightWaliName = rightEntry.waliName,
            rightWaliCode = rightEntry.waliCode,
            rightOldShift = rightOldShift,
            rightNewShift = leftOldShift,
            rightOldPinsJson = com.example.data.model.WaliShiftSwapHelper.serializePinsForDay(rightOldPins),
            rightLeaveStatus = rightLeave,
            movePinnedTasks = movePinnedTasks,
            reason = reason.trim(),
            actorUsername = actorUser,
            actorName = actor,
            status = com.example.data.model.WaliShiftSwapHelper.STATUS_ACTIVE,
            createdAt = now,
            updatedAt = now
        )
        val mirror = com.example.data.model.WaliShiftSwapHelper.toMirrorNote(log)

        viewModelScope.launch {
            updatedEntries.forEach { repository.updateWaliScheduleEntry(it) }
            repository.insertSharedJournalNote(mirror)
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                launch(Dispatchers.IO) {
                    PocketBaseSyncManager.uploadWaliScheduleEntries(getApplication(), updatedEntries)
                    PocketBaseSyncManager.uploadSingleSharedJournalNote(getApplication(), mirror)
                }
            }
            onResult(
                true,
                if (isEn) {
                    "Shift swapped: ${leftEntry.waliName} ↔ ${rightEntry.waliName}"
                } else {
                    "Shift berhasil ditukar: ${leftEntry.waliName} ↔ ${rightEntry.waliName}"
                }
            )
        }
    }

    fun undoWaliShiftSwap(
        log: com.example.data.model.WaliShiftSwapLog,
        onResult: (Boolean, String) -> Unit
    ) {
        val isEn = AppLanguageManager.getStrings(getApplication()).isEnglish
        if (!canManageSchoolSchedule()) {
            onResult(
                false,
                if (isEn) "Only the main admin can undo swaps." else "Hanya Admin Utama yang dapat membatalkan tukar shift."
            )
            return
        }
        if (log.status.equals(com.example.data.model.WaliShiftSwapHelper.STATUS_CANCELLED, ignoreCase = true)) {
            onResult(
                false,
                if (isEn) "This swap was already cancelled." else "Riwayat tukar ini sudah dibatalkan sebelumnya."
            )
            return
        }
        val allEntries = schoolScheduleEntries.value
        val leftEntry = allEntries.firstOrNull { it.id == log.leftEntryId && it.monthKey == log.leftMonthKey }
            ?: allEntries.firstOrNull {
                it.monthKey == log.leftMonthKey &&
                    WaliScheduleHelper.matchesWaliEntry(it, log.leftWaliUsername.ifBlank { null }, log.leftWaliName)
            }
        val rightEntry = allEntries.firstOrNull { it.id == log.rightEntryId && it.monthKey == log.rightMonthKey }
            ?: allEntries.firstOrNull {
                it.monthKey == log.rightMonthKey &&
                    WaliScheduleHelper.matchesWaliEntry(it, log.rightWaliUsername.ifBlank { null }, log.rightWaliName)
            }

        if (leftEntry == null || rightEntry == null) {
            onResult(
                false,
                if (isEn) "Matching schedule rows were not found." else "Data jadwal asli tidak ditemukan untuk dibatalkan."
            )
            return
        }

        val now = System.currentTimeMillis()
        val actor = scheduleActorName()
        val isSameEntry = leftEntry.id == rightEntry.id
        val safeLeftDay = log.leftDay.coerceIn(1, WaliScheduleHelper.daysInMonth(leftEntry.monthKey))
        val safeRightDay = log.rightDay.coerceIn(1, WaliScheduleHelper.daysInMonth(rightEntry.monthKey))

        val leftCodes = WaliScheduleHelper.parseDayCodes(leftEntry.dayCodesJson).toMutableMap()
        val rightCodes = if (isSameEntry) leftCodes else WaliScheduleHelper.parseDayCodes(rightEntry.dayCodesJson).toMutableMap()

        if (log.leftOldShift.isBlank()) leftCodes.remove(safeLeftDay) else leftCodes[safeLeftDay] = log.leftOldShift.trim().uppercase()
        if (log.rightOldShift.isBlank()) rightCodes.remove(safeRightDay) else rightCodes[safeRightDay] = log.rightOldShift.trim().uppercase()

        val leftPinsMap = WaliScheduleHelper.parseDayPins(leftEntry.dayPinsJson).toMutableMap()
        val rightPinsMap = if (isSameEntry) leftPinsMap else WaliScheduleHelper.parseDayPins(rightEntry.dayPinsJson).toMutableMap()
        if (log.movePinnedTasks) {
            val origLeftPins = com.example.data.model.WaliShiftSwapHelper.parsePinsForDay(log.leftOldPinsJson)
            val origRightPins = com.example.data.model.WaliShiftSwapHelper.parsePinsForDay(log.rightOldPinsJson)
            if (origLeftPins.isEmpty()) leftPinsMap.remove(safeLeftDay) else leftPinsMap[safeLeftDay] = origLeftPins
            if (origRightPins.isEmpty()) rightPinsMap.remove(safeRightDay) else rightPinsMap[safeRightDay] = origRightPins
        }

        val updatedEntries = if (isSameEntry) {
            listOf(
                leftEntry.copy(
                    dayCodesJson = WaliScheduleHelper.serializeDayCodes(leftCodes),
                    dayPinsJson = if (log.movePinnedTasks) WaliScheduleHelper.serializeDayPins(leftPinsMap) else leftEntry.dayPinsJson,
                    updatedBy = actor,
                    updatedAt = now
                )
            )
        } else {
            listOf(
                leftEntry.copy(
                    dayCodesJson = WaliScheduleHelper.serializeDayCodes(leftCodes),
                    dayPinsJson = if (log.movePinnedTasks) WaliScheduleHelper.serializeDayPins(leftPinsMap) else leftEntry.dayPinsJson,
                    updatedBy = actor,
                    updatedAt = now
                ),
                rightEntry.copy(
                    dayCodesJson = WaliScheduleHelper.serializeDayCodes(rightCodes),
                    dayPinsJson = if (log.movePinnedTasks) WaliScheduleHelper.serializeDayPins(rightPinsMap) else rightEntry.dayPinsJson,
                    updatedBy = actor,
                    updatedAt = now
                )
            )
        }

        val cancelledLog = log.copy(
            status = com.example.data.model.WaliShiftSwapHelper.STATUS_CANCELLED,
            cancelledBy = actor,
            cancelledAt = now,
            updatedAt = now
        )
        val updatedMirror = com.example.data.model.WaliShiftSwapHelper.toMirrorNote(cancelledLog)

        viewModelScope.launch {
            updatedEntries.forEach { repository.updateWaliScheduleEntry(it) }
            repository.updateSharedJournalNote(updatedMirror)
            if (!isUnitTestEnvironment() && PocketBaseConfig.isConfigured(getApplication())) {
                launch(Dispatchers.IO) {
                    PocketBaseSyncManager.uploadWaliScheduleEntries(getApplication(), updatedEntries)
                    PocketBaseSyncManager.uploadSingleSharedJournalNote(getApplication(), updatedMirror)
                }
            }
            onResult(
                true,
                if (isEn) "Swap cancelled and original shifts restored." else "Tukar shift dibatalkan, jadwal dikembalikan seperti semula."
            )
        }
    }

    fun buildStudentPortfolioData(
        student: ChildStudent,
        medicalOnlyMode: Boolean = false
    ): com.example.util.StudentPortfolioData {
        val cleanSchool = _schoolProfile.value.tenantCode.ifBlank { "SRT1-KDR" }
        val role = _currentUserRole.value
        val curUser = _currentUsername.value
        val curWali = _waliName.value.ifBlank { "Wali Asuh" }
        val isSuperAnak = isAnakSuperAdmin.value
        val schoolStudents = students.value

        val cleanNis = student.nis.trim()
        val cleanName = student.name.trim()

        fun matchesBasicStudent(id: Long, nis: String, name: String): Boolean {
            if (student.id > 0L && id == student.id) return true
            if (cleanNis.isNotBlank() && nis.isNotBlank() && nis.trim().equals(cleanNis, ignoreCase = true)) return true
            return cleanName.isNotBlank() && name.isNotBlank() && name.trim().equals(cleanName, ignoreCase = true)
        }

        val medical = allRecords.value.filter { it.studentId == student.id }
        val mengaji = if (medicalOnlyMode) emptyList() else MengajiHelper.recordsForStudent(mengajiRecords.value, student)
        val sholat = if (medicalOnlyMode) emptyList() else SholatHelper.recordsForStudent(sholatRecords.value, student)
        val christian = if (medicalOnlyMode) emptyList() else ChristianWorshipHelper.recordsForStudent(christianWorshipRecords.value, student)
        val hindu = if (medicalOnlyMode) emptyList() else HinduWorshipHelper.recordsForStudent(hinduWorshipRecords.value, student)
        val fasting = if (medicalOnlyMode) emptyList() else fastingRecords.value.filter {
            matchesBasicStudent(it.studentId, it.studentNis, it.studentName)
        }
        val haid = if (medicalOnlyMode) emptyList() else allHaidRecords.value.filter {
            matchesBasicStudent(it.studentId, it.studentNis, it.studentName)
        }
        val attendance = if (medicalOnlyMode) emptyList() else activityAttendanceRecords.value.filter {
            !it.isDeleted && com.example.data.model.ActivityAttendanceHelper.matchesStudent(it, student)
        }
        val discipline = if (medicalOnlyMode) emptyList() else PelanggaranHelper.recordsForStudent(pelanggaranRecords.value, student)
        val ruleSpecs = allPelanggaranRuleSpecsForLookup.value

        val canAccessCounseling = !medicalOnlyMode && role == UserRole.WALI
        val konseling = if (canAccessCounseling) {
            KonselingHelper.filterPrivateRecords(
                allRecords = konselingRecords.value,
                schoolId = cleanSchool,
                role = role,
                currentUsername = curUser,
                currentWaliName = curWali,
                students = schoolStudents
            ).filter { KonselingHelper.matchesStudent(it, student) }
        } else {
            emptyList()
        }

        val canAccessSavings = !medicalOnlyMode && (isSuperAnak || role == UserRole.WALI)
        val savings = if (canAccessSavings) {
            TabunganHelper.filterPrivateTransactions(
                allTransactions = tabunganTransactions.value,
                schoolId = cleanSchool,
                role = role,
                isAnakSuperAdmin = isSuperAnak,
                currentUsername = curUser,
                currentWaliName = curWali
            ).filter { TabunganHelper.matchesStudent(it, student) }
        } else {
            emptyList()
        }

        val visits = if (medicalOnlyMode) emptyList() else visitRecords.value.filter {
            matchesBasicStudent(it.studentId, it.studentNis, it.studentName)
        }
        val homeVisits = if (medicalOnlyMode) emptyList() else homeVisitReports.value.filter {
            !it.isDeleted && matchesBasicStudent(it.studentId, "", it.studentName)
        }
        val expectations = if (medicalOnlyMode) emptyList() else parentExpectations.value.filter {
            ParentExpectationHelper.matchesStudent(it, student)
        }

        return com.example.util.StudentPortfolioData(
            student = student,
            schoolProfile = _schoolProfile.value,
            waliName = student.assignedWaliName.trim().ifBlank { curWali },
            homeProfile = studentHomeProfiles.value[student.id],
            medicalRecords = medical,
            mengajiRecords = mengaji,
            sholatRecords = sholat,
            christianWorshipRecords = christian,
            hinduWorshipRecords = hindu,
            fastingRecords = fasting,
            haidRecords = haid,
            activityAttendanceRecords = attendance,
            pelanggaranRecords = discipline,
            pelanggaranRuleSpecs = ruleSpecs,
            konselingRecords = konseling,
            visitRecords = visits,
            homeVisitReports = homeVisits,
            tabunganTransactions = savings,
            parentExpectations = expectations,
            canAccessCounseling = canAccessCounseling,
            canAccessSavings = canAccessSavings,
            medicalOnlyMode = medicalOnlyMode
        )
    }
}





