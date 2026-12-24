package com.example

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.togetherWith
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import coil.Coil
import com.example.util.AppImageLoader
import com.example.util.NotificationHelper
import com.example.util.TopOnAdManager
import com.example.util.i18n.AppLanguageManager
import com.example.util.i18n.LocalAppStrings
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import com.example.util.FlexibleUpdatePromptBanner
import com.example.util.ForceUpdateBlockingOverlay
import com.example.util.InAppUpdateCoordinator
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.HealthViewModel
import com.example.ui.UserRole
import com.example.ui.components.CategoryHubOverlay
import com.example.ui.components.WaliTopBar
import com.example.ui.components.rememberDashboardModalState
import com.example.ui.screens.AdminScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.ForcePasswordChangeScreen
import com.example.ui.screens.JadwalQuickScreen
import com.example.ui.screens.LoginScreen
import com.example.ui.screens.MedicalRecordScreen
import com.example.ui.screens.ParentPortalScreen
import com.example.ui.screens.PlanScreen
import com.example.ui.screens.ProfileScreen
import com.example.ui.screens.SplashScreen
import com.example.ui.screens.StudentsScreen
import com.example.ui.screens.SuperAdminScreen
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.WaliPrimary
import com.example.util.DateUtils

enum class WaliNavScreen(val title: String) {
    DASHBOARD("Dashboard"),
    RENCANA("Rencana"),
    JADWAL("Jadwal"),
    TINDAKAN("Tindakan"),
    ANAK_ASUH("Anak Asuh"),
    PROFIL("Profil")
}

class MainActivity : ComponentActivity() {
    private lateinit var inAppUpdateCoordinator: InAppUpdateCoordinator
    private var deepLinkParentTabState by mutableStateOf<String?>(null)
    private var deepLinkOpenParentNotifsState by mutableStateOf(false)
    private var deepLinkOpenWaliNotifsState by mutableStateOf(false)
    private var deepLinkOpenInfoPentingState by mutableStateOf(false)
    private var deepLinkWaliCategoryState by mutableStateOf<String?>(null)
    private var deepLinkNonceState by mutableLongStateOf(0L)

    private val flexibleUpdateLauncher = registerForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (::inAppUpdateCoordinator.isInitialized) {
            inAppUpdateCoordinator.onUpdateFlowResult(result.resultCode)
        }
    }

    private fun applyIntentExtras(incomingIntent: Intent?) {
        val tabKey = incomingIntent?.getStringExtra(NotificationHelper.EXTRA_PARENT_TAB)
        val openSheet = incomingIntent?.getBooleanExtra(NotificationHelper.EXTRA_OPEN_PARENT_NOTIFS, false) == true
        val openWaliNotifs = incomingIntent?.getBooleanExtra(NotificationHelper.EXTRA_WALI_OPEN_NOTIFS, false) == true
        val openInfoPenting = incomingIntent?.getBooleanExtra(NotificationHelper.EXTRA_OPEN_INFO_PENTING, false) == true
        val waliCategory = incomingIntent?.getStringExtra(NotificationHelper.EXTRA_WALI_NOTIF_CATEGORY)
        if (!tabKey.isNullOrBlank() || openSheet || openWaliNotifs || openInfoPenting) {
            deepLinkParentTabState = tabKey
            deepLinkOpenParentNotifsState = openSheet
            deepLinkOpenWaliNotifsState = openWaliNotifs
            deepLinkOpenInfoPentingState = openInfoPenting
            deepLinkWaliCategoryState = waliCategory
            deepLinkNonceState = System.currentTimeMillis()
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        applyIntentExtras(intent)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        Coil.setImageLoader { AppImageLoader.get(applicationContext) }
        AppImageLoader.registerNetworkCallback(applicationContext)
        AppLanguageManager.init(applicationContext)
        NotificationHelper.createNotificationChannel(applicationContext)
        NotificationHelper.createParentNotificationChannel(applicationContext)
        NotificationHelper.createWaliNotificationChannel(applicationContext)
        NotificationHelper.createInfoPentingNotificationChannel(applicationContext)
        com.example.util.InfoPentingSyncScheduler.schedule(applicationContext)
        com.example.util.DownloadNotificationHelper.ensureChannel(applicationContext)
        window.decorView.postDelayed({
            if (!isFinishing && !isDestroyed) {
                TopOnAdManager.init(applicationContext)
            }
        }, 800L)
        inAppUpdateCoordinator = InAppUpdateCoordinator(applicationContext).also { coordinator ->
            coordinator.registerListener()
            coordinator.checkForImmediateUpdate(flexibleUpdateLauncher)
        }
        val targetScreen = intent?.getStringExtra("EXTRA_NAV_SCREEN")
        applyIntentExtras(intent)

        setContent {
            var isDarkTheme by rememberSaveable { mutableStateOf(false) }
            val viewModel: HealthViewModel = viewModel()
            val lifecycleOwner = LocalLifecycleOwner.current
            DisposableEffect(lifecycleOwner, viewModel) {
                val observer = LifecycleEventObserver { _, event ->
                    if (event == Lifecycle.Event.ON_RESUME) {
                        AppImageLoader.notifyRetryNeeded()
                        viewModel.onAppForegrounded()
                    }
                }
                lifecycleOwner.lifecycle.addObserver(observer)
                onDispose {
                    lifecycleOwner.lifecycle.removeObserver(observer)
                }
            }
            val userRole by viewModel.currentUserRole.collectAsStateWithLifecycle()
            val forcedPasswordState by viewModel.forcedPasswordChangeState.collectAsStateWithLifecycle()
            val appLanguage by viewModel.appLanguage.collectAsStateWithLifecycle()
            val flexibleUpdateState by inAppUpdateCoordinator.uiState.collectAsStateWithLifecycle()
            val baseContext = LocalContext.current
            val localizedContext = remember(baseContext, appLanguage) {
                AppLanguageManager.createLocalizedContext(baseContext, appLanguage)
            }
            val appStrings = remember(appLanguage) {
                AppLanguageManager.stringsFor(appLanguage)
            }
            var showSplashScreen by rememberSaveable { mutableStateOf(deepLinkNonceState == 0L) }
            LaunchedEffect(deepLinkNonceState) {
                if (deepLinkNonceState > 0L) {
                    showSplashScreen = false
                }
            }

            CompositionLocalProvider(
                LocalContext provides localizedContext,
                LocalConfiguration provides localizedContext.resources.configuration,
                LocalAppStrings provides appStrings
            ) {
                MyApplicationTheme(darkTheme = isDarkTheme) {
                    Box(modifier = Modifier.fillMaxSize()) {
                        AnimatedContent(
                            targetState = showSplashScreen,
                            transitionSpec = {
                                (fadeIn(animationSpec = tween(360)) + scaleIn(initialScale = 0.98f, animationSpec = tween(360)))
                                    .togetherWith(fadeOut(animationSpec = tween(220)))
                            },
                            label = "splash_to_app_transition"
                        ) { isSplashVisible ->
                            if (isSplashVisible) {
                                SplashScreen(
                                    onFinish = { showSplashScreen = false }
                                )
                            } else {
                                when {
                                userRole == UserRole.NOT_LOGGED_IN -> {
                                    LoginScreen(
                                        viewModel = viewModel,
                                        onLoginSuccessAdmin = {},
                                        onLoginSuccessWali = { _ -> },
                                        onLoginSuccessSuperAdmin = {}
                                    )
                                }
                                forcedPasswordState.required -> {
                                    ForcePasswordChangeScreen(
                                        state = forcedPasswordState,
                                        viewModel = viewModel,
                                        onLogout = { viewModel.logout() }
                                    )
                                }
                                userRole == UserRole.SUPERADMIN -> {
                                    SuperAdminScreen(
                                        viewModel = viewModel,
                                        onLogout = { viewModel.logout() }
                                    )
                                }
                                userRole == UserRole.ADMIN -> {
                                    AdminScreen(
                                        viewModel = viewModel,
                                        onLogout = { viewModel.logout() }
                                    )
                                }
                                userRole == UserRole.PARENT -> {
                                    ParentPortalScreen(
                                        viewModel = viewModel,
                                        onLogout = { viewModel.logout() },
                                        deepLinkTabKey = deepLinkParentTabState,
                                        deepLinkOpenNotificationsSheet = deepLinkOpenParentNotifsState,
                                        deepLinkNonce = deepLinkNonceState,
                                        onConsumeDeepLink = {
                                            deepLinkParentTabState = null
                                            deepLinkOpenParentNotifsState = false
                                            deepLinkNonceState = 0L
                                        }
                                    )
                                }
                                userRole == UserRole.GURU_NGAJI -> {
                                    com.example.ui.screens.GuruNgajiScreen(
                                        viewModel = viewModel,
                                        onLogout = { viewModel.logout() }
                                    )
                                }
                                userRole == UserRole.PETUGAS_KESEHATAN -> {
                                    com.example.ui.screens.PetugasKesehatanScreen(
                                        viewModel = viewModel,
                                        onLogout = { viewModel.logout() }
                                    )
                                }
                                else -> {
                                    WaliAsuhCareApp(
                                        isDarkTheme = isDarkTheme,
                                        onToggleTheme = { isDarkTheme = !isDarkTheme },
                                        initialScreen = if (targetScreen == "TINDAKAN") WaliNavScreen.TINDAKAN else WaliNavScreen.DASHBOARD,
                                        viewModel = viewModel,
                                        deepLinkOpenNotificationsSheet = deepLinkOpenWaliNotifsState,
                                        deepLinkOpenInfoPenting = deepLinkOpenInfoPentingState,
                                        deepLinkCategoryKey = deepLinkWaliCategoryState,
                                        deepLinkNonce = deepLinkNonceState,
                                        onConsumeDeepLink = {
                                            deepLinkOpenWaliNotifsState = false
                                            deepLinkOpenInfoPentingState = false
                                            deepLinkWaliCategoryState = null
                                            deepLinkNonceState = 0L
                                        },
                                        onLogout = {
                                            viewModel.logout()
                                        }
                                    )
                                }
                            }
                            }
                        }

                        if (!flexibleUpdateState.isImmediateUpdateRequired) {
                            FlexibleUpdatePromptBanner(
                                state = flexibleUpdateState,
                                onRestartClick = { inAppUpdateCoordinator.completeUpdate() },
                                onDismissClick = { inAppUpdateCoordinator.dismissBanner() },
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .navigationBarsPadding()
                                    .padding(horizontal = 16.dp, vertical = 14.dp)
                            )
                        }

                        ForceUpdateBlockingOverlay(
                            state = flexibleUpdateState,
                            onRetryUpdateClick = {
                                inAppUpdateCoordinator.checkForImmediateUpdate(
                                    updateLauncher = flexibleUpdateLauncher,
                                    forceRelaunch = true
                                )
                            },
                            onOpenPlayStoreClick = { inAppUpdateCoordinator.openPlayStoreListing() }
                        )
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::inAppUpdateCoordinator.isInitialized) {
            inAppUpdateCoordinator.checkUpdateOnResume(flexibleUpdateLauncher)
        }
    }

    override fun onDestroy() {
        if (::inAppUpdateCoordinator.isInitialized) {
            inAppUpdateCoordinator.unregisterListener()
        }
        super.onDestroy()
    }
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun WaliAsuhCareApp(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    initialScreen: WaliNavScreen = WaliNavScreen.DASHBOARD,
    viewModel: HealthViewModel = viewModel(),
    deepLinkOpenNotificationsSheet: Boolean = false,
    deepLinkOpenInfoPenting: Boolean = false,
    deepLinkCategoryKey: String? = null,
    deepLinkNonce: Long = 0L,
    onConsumeDeepLink: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    WaliAsuhCareAppContent(
        isDarkTheme = isDarkTheme,
        onToggleTheme = onToggleTheme,
        initialScreen = initialScreen,
        viewModel = viewModel,
        deepLinkOpenNotificationsSheet = deepLinkOpenNotificationsSheet,
        deepLinkOpenInfoPenting = deepLinkOpenInfoPenting,
        deepLinkCategoryKey = deepLinkCategoryKey,
        deepLinkNonce = deepLinkNonce,
        onConsumeDeepLink = onConsumeDeepLink,
        onLogout = onLogout
    )
}

@OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
private fun WaliAsuhCareAppContent(
    isDarkTheme: Boolean,
    onToggleTheme: () -> Unit,
    initialScreen: WaliNavScreen = WaliNavScreen.DASHBOARD,
    viewModel: HealthViewModel = viewModel(),
    deepLinkOpenNotificationsSheet: Boolean = false,
    deepLinkOpenInfoPenting: Boolean = false,
    deepLinkCategoryKey: String? = null,
    deepLinkNonce: Long = 0L,
    onConsumeDeepLink: () -> Unit = {},
    onLogout: () -> Unit = {}
) {
    var currentScreen by rememberSaveable { mutableStateOf(initialScreen) }
    var showNotifModal by remember { mutableStateOf(false) }
    var initialNotifCategoryFilter by remember {
        mutableStateOf<com.example.util.WaliNotifCategory?>(null)
    }
    val context = LocalContext.current
    val s = LocalAppStrings.current

    LaunchedEffect(deepLinkNonce, deepLinkOpenNotificationsSheet, deepLinkOpenInfoPenting, deepLinkCategoryKey) {
        if (deepLinkNonce > 0L && deepLinkOpenNotificationsSheet && !deepLinkOpenInfoPenting) {
            initialNotifCategoryFilter = com.example.util.WaliNotifCategory.fromKey(deepLinkCategoryKey)
            viewModel.evaluateWaliNotifications(triggerSystemNotification = false)
            showNotifModal = true
            onConsumeDeepLink()
        }
    }

    var hasSystemNotificationPermission by remember {
        mutableStateOf(
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
            } else {
                true
            }
        )
    }

    val notificationPermissionLauncher = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission()
        ) { granted ->
            hasSystemNotificationPermission = granted
        }
    } else {
        null
    }

    // Request POST_NOTIFICATIONS permission on Android 13+ (API 33+)
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        LaunchedEffect(Unit) {
            val permissionStatus = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            )
            hasSystemNotificationPermission = permissionStatus == PackageManager.PERMISSION_GRANTED
            if (!hasSystemNotificationPermission) {
                notificationPermissionLauncher?.launch(Manifest.permission.POST_NOTIFICATIONS)
            }
        }
    }

    // Collect Reactive StateFlows
    val schoolProfile by viewModel.schoolProfile.collectAsStateWithLifecycle()
    val students by viewModel.students.collectAsStateWithLifecycle()
    val activePlans by viewModel.activePlans.collectAsStateWithLifecycle()
    val completedRecords by viewModel.filteredCompletedRecords.collectAsStateWithLifecycle()
    val pendingControls by viewModel.pendingControlRecords.collectAsStateWithLifecycle()
    val allRecords by viewModel.allRecords.collectAsStateWithLifecycle()

    val waliName by viewModel.waliName.collectAsStateWithLifecycle()
    val historySearchQuery by viewModel.historySearchQuery.collectAsStateWithLifecycle()
    val studentSearchQuery by viewModel.studentSearchQuery.collectAsStateWithLifecycle()
    val shiftMessages by viewModel.shiftMessages.collectAsStateWithLifecycle()
    val activeHaidRecords by viewModel.activeHaidRecords.collectAsStateWithLifecycle()
    val suciRecords by viewModel.suciRecords.collectAsStateWithLifecycle()
    val fastingSessions by viewModel.fastingSessions.collectAsStateWithLifecycle()
    val fastingRecords by viewModel.fastingRecords.collectAsStateWithLifecycle()
    val mengajiRecords by viewModel.mengajiRecords.collectAsStateWithLifecycle()
    val visitSessions by viewModel.waliVisibleVisitSessions.collectAsStateWithLifecycle()
    val visitRecords by viewModel.visitRecords.collectAsStateWithLifecycle()
    val visitSessionSwaps by viewModel.visitSessionSwaps.collectAsStateWithLifecycle()
    val parentAccessLinks by viewModel.parentAccessLinks.collectAsStateWithLifecycle()
    val parentMessages by viewModel.parentMessages.collectAsStateWithLifecycle()
    val parentExpectations by viewModel.parentExpectations.collectAsStateWithLifecycle()
    val tabunganTransactions by viewModel.tabunganTransactions.collectAsStateWithLifecycle()
    val tabunganLogs by viewModel.tabunganLogs.collectAsStateWithLifecycle()
    val tabunganGuestStudents by viewModel.tabunganGuestStudents.collectAsStateWithLifecycle()
    val konselingRecords by viewModel.konselingRecords.collectAsStateWithLifecycle()
    val konselingLogs by viewModel.konselingLogs.collectAsStateWithLifecycle()
    val schoolShiftCodes by viewModel.schoolShiftCodes.collectAsStateWithLifecycle()
    val schoolScheduleEntries by viewModel.schoolScheduleEntries.collectAsStateWithLifecycle()
    val shiftHandovers by viewModel.shiftHandovers.collectAsStateWithLifecycle()
    val shiftHandoverDraftCount = remember(shiftHandovers) {
        shiftHandovers.count {
            it.status.equals(com.example.data.model.ShiftHandoverHelper.STATUS_DRAFT, ignoreCase = true)
        }
    }
    val sholatRecords by viewModel.sholatRecords.collectAsStateWithLifecycle()
    val christianWorshipRecords by viewModel.christianWorshipRecords.collectAsStateWithLifecycle()
    val hinduWorshipRecords by viewModel.hinduWorshipRecords.collectAsStateWithLifecycle()
    val pelanggaranRecords by viewModel.pelanggaranRecords.collectAsStateWithLifecycle()
    val activePelanggaranRuleSpecs by viewModel.activePelanggaranRuleSpecs.collectAsStateWithLifecycle()
    val activityCategories by viewModel.activityCategories.collectAsStateWithLifecycle()
    val activityAttendanceRecords by viewModel.activityAttendanceRecords.collectAsStateWithLifecycle()
    val checklistSessions by viewModel.checklistSessions.collectAsStateWithLifecycle()
    val checklistRecords by viewModel.checklistRecords.collectAsStateWithLifecycle()
    val homeVisitSessions by viewModel.homeVisitSessions.collectAsStateWithLifecycle()
    val homeVisitReports by viewModel.homeVisitReports.collectAsStateWithLifecycle()
    val camScanRecords by viewModel.camScanRecords.collectAsStateWithLifecycle()
    val waliGalleryPosts by viewModel.waliGalleryPosts.collectAsStateWithLifecycle()
    val deletionLogs by viewModel.deletionLogs.collectAsStateWithLifecycle()
    val unreadDeletionLogsCount by viewModel.unreadDeletionLogsCount.collectAsStateWithLifecycle()
    val waliNotifications by viewModel.waliNotifications.collectAsStateWithLifecycle()
    val waliUnreadNotificationCount by viewModel.waliUnreadNotificationCount.collectAsStateWithLifecycle()
    val waliSystemAlertsEnabled by viewModel.waliSystemAlertsEnabled.collectAsStateWithLifecycle()
    val currentUserRole by viewModel.currentUserRole.collectAsStateWithLifecycle()
    val currentUsername by viewModel.currentUsername.collectAsStateWithLifecycle()
    val waliAccounts by viewModel.waliAccounts.collectAsStateWithLifecycle()
    val currentWaliAccount by viewModel.currentWaliAccount.collectAsStateWithLifecycle()
    val isAnakSuperAdmin by viewModel.isAnakSuperAdmin.collectAsStateWithLifecycle()
    val isAnakAdminSekolah by viewModel.isAnakAdminSekolah.collectAsStateWithLifecycle()
    val isAnakAdminPenyematan by viewModel.isAnakAdminPenyematan.collectAsStateWithLifecycle()
    val canManageMainSchedule = currentUserRole == UserRole.ADMIN ||
        currentUserRole == UserRole.SUPERADMIN ||
        isAnakSuperAdmin ||
        isAnakAdminSekolah
    val canPinMainScheduleTasks = canManageMainSchedule || isAnakAdminPenyematan
    val mainCoroutineScope = rememberCoroutineScope()
    val dashboardModalState = rememberDashboardModalState()
    LaunchedEffect(deepLinkNonce, deepLinkOpenInfoPenting) {
        if (deepLinkNonce > 0L && deepLinkOpenInfoPenting) {
            currentScreen = WaliNavScreen.DASHBOARD
            showNotifModal = false
            dashboardModalState.activeCategoryHub = null
            viewModel.markInfoPentingRead()
            viewModel.syncInfoPentingChannelNow()
            dashboardModalState.showInfoPentingSheet = true
            onConsumeDeepLink()
        }
    }
    var readyMainTabunganSummaryPdf by remember { mutableStateOf<java.io.File?>(null) }
    var readyMainKonselingSummaryPdf by remember { mutableStateOf<java.io.File?>(null) }
    var isGeneratingMainKonselingPdf by remember { mutableStateOf(false) }
    var readyMainJadwalPdf by remember { mutableStateOf<java.io.File?>(null) }

    LaunchedEffect(
        dashboardModalState.activeCategoryHub,
        dashboardModalState.showInputTabunganDialog,
        dashboardModalState.showTabunganStudentListSheet,
        dashboardModalState.showTabunganHistoryLogsSheet,
        dashboardModalState.tabunganStudentForDetail
    ) {
        if (dashboardModalState.activeCategoryHub == com.example.ui.components.DashboardCategoryHub.TABUNGAN ||
            dashboardModalState.showInputTabunganDialog ||
            dashboardModalState.showTabunganStudentListSheet ||
            dashboardModalState.showTabunganHistoryLogsSheet ||
            dashboardModalState.tabunganStudentForDetail != null
        ) {
            viewModel.syncTabunganOnlineQuietly()
        }
    }
    LaunchedEffect(
        dashboardModalState.activeCategoryHub,
        dashboardModalState.showInputKonselingDialog,
        dashboardModalState.showKonselingFollowUpSheet,
        dashboardModalState.showKonselingHistoryLogsSheet,
        dashboardModalState.konselingStudentForDetail
    ) {
        if (dashboardModalState.activeCategoryHub == com.example.ui.components.DashboardCategoryHub.KONSELING ||
            dashboardModalState.showInputKonselingDialog ||
            dashboardModalState.showKonselingFollowUpSheet ||
            dashboardModalState.showKonselingHistoryLogsSheet ||
            dashboardModalState.konselingStudentForDetail != null
        ) {
            viewModel.syncKonselingOnlineQuietly()
        }
    }
    LaunchedEffect(
        currentScreen,
        dashboardModalState.activeCategoryHub,
        dashboardModalState.showJadwalMatriksSheet,
        dashboardModalState.showDaftarKodeSopSheet,
        dashboardModalState.showManageShiftCodesDialog,
        dashboardModalState.showImportJadwalMatriksDialog,
        dashboardModalState.showSerahTerimaShiftSheet,
        dashboardModalState.showTukarShiftSheet,
        schoolProfile.tenantCode
    ) {
        if (currentScreen == WaliNavScreen.JADWAL ||
            dashboardModalState.activeCategoryHub == com.example.ui.components.DashboardCategoryHub.JADWAL_WALI ||
            dashboardModalState.showJadwalMatriksSheet ||
            dashboardModalState.showDaftarKodeSopSheet ||
            dashboardModalState.showManageShiftCodesDialog ||
            dashboardModalState.showImportJadwalMatriksDialog ||
            dashboardModalState.showSerahTerimaShiftSheet ||
            dashboardModalState.showTukarShiftSheet
        ) {
            viewModel.ensureSchoolShiftCodesSeeded(schoolProfile.tenantCode)
            viewModel.syncShiftHandoversOnlineQuietly()
            viewModel.syncSharedJournalNotesOnlineQuietly()
        }
    }
    LaunchedEffect(
        dashboardModalState.activeCategoryHub,
        dashboardModalState.showAbsenSholatSheet
    ) {
        if (dashboardModalState.activeCategoryHub == com.example.ui.components.DashboardCategoryHub.SHOLAT ||
            dashboardModalState.showAbsenSholatSheet
        ) {
            viewModel.syncSholatOnlineQuietly()
        }
    }
    LaunchedEffect(
        dashboardModalState.activeCategoryHub,
        dashboardModalState.showWaliGallerySheet
    ) {
        if (dashboardModalState.activeCategoryHub == com.example.ui.components.DashboardCategoryHub.ORANG_TUA ||
            dashboardModalState.showWaliGallerySheet
        ) {
            viewModel.syncWaliGalleryOnlineQuietly()
        }
    }
    LaunchedEffect(
        dashboardModalState.activeCategoryHub,
        dashboardModalState.showClaimChristianSheet,
        dashboardModalState.showInputChristianWorshipDialog,
        dashboardModalState.showChristianReportSheet,
        dashboardModalState.showSundayChurchSheet
    ) {
        if (dashboardModalState.activeCategoryHub == com.example.ui.components.DashboardCategoryHub.KRISTEN ||
            dashboardModalState.showClaimChristianSheet ||
            dashboardModalState.showInputChristianWorshipDialog ||
            dashboardModalState.showChristianReportSheet ||
            dashboardModalState.showSundayChurchSheet
        ) {
            viewModel.syncChristianWorshipOnlineQuietly()
        }
    }
    LaunchedEffect(
        dashboardModalState.activeCategoryHub,
        dashboardModalState.showClaimHinduSheet,
        dashboardModalState.showInputHinduWorshipDialog,
        dashboardModalState.showHinduReportSheet
    ) {
        if (dashboardModalState.activeCategoryHub == com.example.ui.components.DashboardCategoryHub.HINDU ||
            dashboardModalState.showClaimHinduSheet ||
            dashboardModalState.showInputHinduWorshipDialog ||
            dashboardModalState.showHinduReportSheet
        ) {
            viewModel.syncHinduWorshipOnlineQuietly()
        }
    }
    val myFosterStudents = remember(students, waliName, currentUsername) {
        students.filter { viewModel.isStudentClaimedByCurrentWali(it) }
    }
    val myFosterStudentIds = remember(myFosterStudents) {
        myFosterStudents.map { it.id }.toSet()
    }
    val myFosterStudentsCount = myFosterStudents.size
    val myFosterParentMessages = remember(parentMessages, myFosterStudentIds) {
        parentMessages.filter { it.studentId in myFosterStudentIds }
    }
    val myFosterParentExpectations = remember(parentExpectations, myFosterStudentIds, currentUserRole) {
        val isAdminRole = currentUserRole == UserRole.ADMIN || currentUserRole == UserRole.SUPERADMIN
        if (isAdminRole && myFosterStudentIds.isEmpty()) parentExpectations
        else parentExpectations.filter { it.studentId in myFosterStudentIds }
    }
    val myWaliGalleryPostsCount = remember(waliGalleryPosts, currentUsername, waliName, currentUserRole) {
        val isAdminRole = currentUserRole == UserRole.ADMIN || currentUserRole == UserRole.SUPERADMIN
        waliGalleryPosts.count { post ->
            !post.isDeleted && (
                isAdminRole || com.example.data.model.WaliGalleryHelper.matchesWaliOwner(
                    post = post,
                    waliUsername = currentUsername.orEmpty(),
                    waliName = waliName
                )
            )
        }
    }
    val inpatientCount = remember(allRecords) {
        allRecords.count { it.isInpatient && it.status != "CANCELLED" }
    }

    // Handle back button for secondary screens -> return to Dashboard
    if (currentScreen != WaliNavScreen.DASHBOARD) {
        BackHandler {
            currentScreen = WaliNavScreen.DASHBOARD
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            WaliTopBar(
                notificationCount = waliUnreadNotificationCount.coerceAtLeast(
                    pendingControls.size + activePlans.size + unreadDeletionLogsCount
                ),
                onNotificationClick = {
                    TopOnAdManager.onUserActionClick(context)
                    initialNotifCategoryFilter = null
                    viewModel.evaluateWaliNotifications(triggerSystemNotification = false)
                    viewModel.markDeletionLogsRead()
                    showNotifModal = true
                },
                onProfileClick = {
                    TopOnAdManager.onUserActionClick(context)
                    currentScreen = WaliNavScreen.PROFIL
                },
                isDoctorIcon = currentScreen == WaliNavScreen.TINDAKAN,
                schoolName = schoolProfile.schoolName.ifBlank { schoolProfile.shortName },
                waliName = currentWaliAccount?.name?.ifBlank { waliName } ?: waliName,
                waliPhotoUrl = currentWaliAccount?.photoUrl.orEmpty(),
                waliPhotoFallbackUrl = currentWaliAccount?.photoFallbackUrl.orEmpty(),
                waliDormitory = currentWaliAccount?.dormitory.orEmpty()
            )
        },
        bottomBar = {
            val navItems = listOf(
                com.example.ui.components.LuxuryNavItem(
                    id = "DASHBOARD",
                    label = s.nav.navHome,
                    icon = Icons.Default.Home,
                    testTag = "nav_item_dashboard"
                ),
                com.example.ui.components.LuxuryNavItem(
                    id = "RENCANA",
                    label = s.nav.navPlans,
                    icon = Icons.Default.CalendarToday,
                    testTag = "nav_item_rencana"
                ),
                com.example.ui.components.LuxuryNavItem(
                    id = "JADWAL",
                    label = s.nav.navSchedule,
                    icon = Icons.Default.CalendarMonth,
                    testTag = "nav_item_jadwal"
                ),
                com.example.ui.components.LuxuryNavItem(
                    id = "ANAK_ASUH",
                    label = s.nav.navStudents,
                    icon = Icons.Default.People,
                    testTag = "nav_item_anak_asuh"
                ),
                com.example.ui.components.LuxuryNavItem(
                    id = "PROFIL",
                    label = s.nav.navProfile,
                    icon = Icons.Default.Person,
                    testTag = "nav_item_profil"
                )
            )
            val selectedNavIndex = when (currentScreen) {
                WaliNavScreen.DASHBOARD -> 0
                WaliNavScreen.RENCANA -> 1
                WaliNavScreen.JADWAL -> 2
                WaliNavScreen.ANAK_ASUH -> 3
                WaliNavScreen.PROFIL -> 4
                WaliNavScreen.TINDAKAN -> 0
            }
            com.example.ui.components.LuxuryCurvedCenterBottomBar(
                items = navItems,
                selectedIndex = selectedNavIndex,
                centerIndex = 2,
                onSelectIndex = { idx ->
                    TopOnAdManager.onUserActionClick(context)
                    currentScreen = when (idx) {
                        0 -> WaliNavScreen.DASHBOARD
                        1 -> WaliNavScreen.RENCANA
                        2 -> WaliNavScreen.JADWAL
                        3 -> WaliNavScreen.ANAK_ASUH
                        else -> WaliNavScreen.PROFIL
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            when (currentScreen) {
                WaliNavScreen.DASHBOARD -> {
                    DashboardScreen(
                        viewModel = viewModel,
                        waliName = waliName,
                        activePlans = activePlans,
                        students = students,
                        onNavigateToPlan = {
                            TopOnAdManager.onUserActionClick(context)
                            currentScreen = WaliNavScreen.RENCANA
                        },
                        onNavigateToRecords = {
                            TopOnAdManager.onUserActionClick(context)
                            currentScreen = WaliNavScreen.TINDAKAN
                        },
                        onNavigateToStudents = {
                            TopOnAdManager.onUserActionClick(context)
                            currentScreen = WaliNavScreen.ANAK_ASUH
                        },
                        onNavigateToProfile = {
                            TopOnAdManager.onUserActionClick(context)
                            currentScreen = WaliNavScreen.PROFIL
                        },
                        modalState = dashboardModalState,
                        renderInlineCategoryHub = false,
                        renderInlineBibleSheet = false,
                        renderInlineQuranSheet = false,
                        renderInlineAlatModals = false
                    )
                }
                WaliNavScreen.RENCANA -> {
                    PlanScreen(
                        viewModel = viewModel,
                        plans = activePlans,
                        pendingControls = pendingControls,
                        students = students
                    )
                }
                WaliNavScreen.JADWAL -> {
                    JadwalQuickScreen(
                        viewModel = viewModel,
                        schoolProfile = schoolProfile,
                        shiftCodes = schoolShiftCodes,
                        scheduleEntries = schoolScheduleEntries,
                        canManageSchedule = canManageMainSchedule,
                        canPinScheduleTasks = canPinMainScheduleTasks,
                        waliAccounts = waliAccounts,
                        currentUsername = currentUsername,
                        currentWaliName = waliName,
                        modalState = dashboardModalState
                    )
                }
                WaliNavScreen.TINDAKAN -> {
                    MedicalRecordScreen(
                        viewModel = viewModel,
                        waliName = waliName,
                        completedRecords = completedRecords,
                        allRecords = allRecords,
                        students = students,
                        searchQuery = historySearchQuery,
                        onNavigateToProfile = { currentScreen = WaliNavScreen.PROFIL }
                    )
                }
                WaliNavScreen.ANAK_ASUH -> {
                    StudentsScreen(
                        viewModel = viewModel,
                        students = students,
                        records = allRecords,
                        searchQuery = studentSearchQuery
                    )
                }
                WaliNavScreen.PROFIL -> {
                    ProfileScreen(
                        viewModel = viewModel,
                        waliName = waliName,
                        isDarkTheme = isDarkTheme,
                        onToggleTheme = onToggleTheme,
                        records = allRecords,
                        onLogout = onLogout,
                        onStartInteractiveTour = {
                            dashboardModalState.activeCategoryHub = null
                            currentScreen = WaliNavScreen.DASHBOARD
                            viewModel.startDashboardTour()
                        }
                    )
                }
            }
        }
        }

        // Halaman Sub-Kategori Full-Screen ala Gojek/GoFood (Slide dari kanan)
        if (currentScreen == WaliNavScreen.DASHBOARD) {
            CategoryHubOverlay(
                category = dashboardModalState.activeCategoryHub,
                schoolProfile = schoolProfile,
                activePlans = activePlans,
                inpatientCount = inpatientCount,
                fastingSessions = fastingSessions,
                fastingRecords = fastingRecords,
                activeHaidRecords = activeHaidRecords,
                suciRecords = suciRecords,
                shiftMessages = shiftMessages,
                mengajiRecords = mengajiRecords,
                students = students,
                visitSessions = visitSessions,
                visitRecords = visitRecords,
                visitSessionSwaps = visitSessionSwaps,
                parentAccessLinks = parentAccessLinks,
                parentMessages = myFosterParentMessages,
                parentExpectations = myFosterParentExpectations,
                myFosterStudentsCount = myFosterStudentsCount,
                isAdmin = (currentUserRole == com.example.ui.UserRole.ADMIN || currentUserRole == com.example.ui.UserRole.SUPERADMIN),
                onDismiss = { dashboardModalState.activeCategoryHub = null },
                onNavigateToPlan = {
                    dashboardModalState.activeCategoryHub = null
                    TopOnAdManager.onUserActionClick(context)
                    currentScreen = WaliNavScreen.RENCANA
                },
                onNavigateToRecords = {
                    dashboardModalState.activeCategoryHub = null
                    TopOnAdManager.onUserActionClick(context)
                    currentScreen = WaliNavScreen.TINDAKAN
                },
                onOpenCreatePlan = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showCreateDialog = true
                },
                onOpenDirectTreatment = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showDirectTreatmentDialog = true
                },
                onOpenFaskesInfo = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showPuskesmasInfoSheet = true
                },
                onOpenInputPuasa = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showInputPuasaDialog = true
                },
                onOpenDaftarPuasa = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showDaftarPuasaSheet = true
                },
                onOpenChecklistPuasa = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showChecklistPuasaSheet = true
                },
                onOpenRankingPuasa = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showRankingPuasaSheet = true
                },
                onOpenCreatePuasaSession = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showCreatePuasaSessionDialog = true
                },
                onOpenInputHaid = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showInputHaidDialog = true
                },
                onOpenDaftarHaid = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showDaftarHaidSheet = true
                },
                onOpenDaftarSuci = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showDaftarSuciSheet = true
                },
                onOpenFiqihHaid = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showFiqihHaidDialog = true
                },
                onOpenShiftMessages = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showShiftMessagesSheet = true
                },
                onOpenCreateShiftMessage = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showCreateShiftMessageDialog = true
                },
                onOpenShiftHistory = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showShiftHistorySheet = true
                },
                onOpenInputMengaji = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.mengajiTargetStudent = null
                    dashboardModalState.mengajiRecordToEdit = null
                    dashboardModalState.showInputMengajiDialog = true
                },
                onOpenRiwayatMengaji = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.riwayatMengajiInitialTab = 0
                    dashboardModalState.showRiwayatMengajiSheet = true
                },
                onOpenKartuMengaji = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.mengajiTargetStudent = null
                    dashboardModalState.showKartuMengajiSheet = true
                },
                onOpenRekapMengaji = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.riwayatMengajiInitialTab = 1
                    dashboardModalState.showRiwayatMengajiSheet = true
                },
                onOpenQuranFromMengaji = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showQuranSheet = true
                },
                onOpenJadwalKunjungan = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showJadwalKunjunganSheet = true
                },
                onOpenDaftarHadirKunjungan = { tabIdx ->
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.daftarHadirKunjunganInitialTab = tabIdx
                    dashboardModalState.showDaftarHadirKunjunganSheet = true
                },
                onOpenLaporanKunjungan = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showLaporanKunjunganSheet = true
                },
                onOpenSiswaPerKecamatan = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showSiswaPerKecamatanSheet = true
                },
                onOpenEdaranOrangTua = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showEdaranOrangTuaSheet = true
                },
                onOpenCreateVisitSession = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.visitSessionToEdit = null
                    dashboardModalState.showCreateVisitSessionDialog = true
                },
                onOpenPilihAnakAsuh = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showPilihAnakAsuhSheet = true
                },
                onOpenKartuAksesOrtu = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showKartuAksesOrtuSheet = true
                },
                onOpenPilihanAksesOrtu = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showPilihanAksesOrtuSheet = true
                },
                onOpenPesanOrtu = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.selectedParentChatStudent = null
                    dashboardModalState.showPesanOrtuSheet = true
                },
                onOpenHarapanOrtu = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showHarapanOrtuSheet = true
                },
                waliGalleryPostsCount = myWaliGalleryPostsCount,
                onOpenWaliGallery = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showWaliGallerySheet = true
                },
                tabunganTransactions = tabunganTransactions,
                tabunganLogs = tabunganLogs,
                claimedFosterStudents = myFosterStudents,
                tabunganGuestStudents = tabunganGuestStudents,
                isAnakSuperAdmin = isAnakSuperAdmin,
                onOpenInputTabungan = { defaultType, targetStudent ->
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.tabunganTxToEdit = null
                    dashboardModalState.inputTabunganDefaultType = defaultType
                    dashboardModalState.inputTabunganTargetStudent = targetStudent
                    dashboardModalState.showInputTabunganDialog = true
                },
                onOpenTabunganStudentList = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showTabunganStudentListSheet = true
                },
                onOpenTabunganStudentDetail = { student ->
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.tabunganStudentForDetail = student
                },
                onOpenTabunganHistory = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.tabunganHistoryInitialTab = 0
                    dashboardModalState.showTabunganHistoryLogsSheet = true
                },
                onOpenTabunganPdfSummary = {
                    TopOnAdManager.onUserActionClick(context)
                    val summaryStudents = com.example.data.model.TabunganHelper.buildSummaryStudents(
                        myFosterStudents = myFosterStudents,
                        allStudents = students,
                        transactions = tabunganTransactions,
                        guestStudents = tabunganGuestStudents
                    )
                    val pdf = com.example.util.PdfReportGenerator.generateTabunganSummaryPdf(
                        context = context,
                        students = summaryStudents,
                        transactions = tabunganTransactions,
                        waliName = waliName,
                        schoolProfile = schoolProfile
                    )
                    if (pdf != null) {
                        readyMainTabunganSummaryPdf = pdf
                    } else {
                        android.widget.Toast.makeText(
                            context,
                            if (s.isEnglish) "Failed to generate savings recap PDF." else "Gagal membuat PDF rekap tabungan.",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onOpenAddTabunganGuestStudent = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showAddTabunganGuestStudentSheet = true
                },
                onRequestRemoveTabunganGuestStudent = { student ->
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.tabunganGuestStudentToRemove = student
                },
                konselingRecords = konselingRecords,
                konselingLogs = konselingLogs,
                onOpenInputKonseling = { defaultEntryType, targetStudent ->
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.konselingRecordToEdit = null
                    dashboardModalState.inputKonselingDefaultEntryType = defaultEntryType
                    dashboardModalState.inputKonselingTargetStudent = targetStudent
                    dashboardModalState.showInputKonselingDialog = true
                },
                onOpenKonselingFollowUp = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showKonselingFollowUpSheet = true
                },
                onOpenKonselingStudentDetail = { student ->
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.konselingStudentForDetail = student
                },
                onOpenKonselingHistory = { initialTab ->
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.konselingHistoryInitialTab = initialTab
                    dashboardModalState.showKonselingHistoryLogsSheet = true
                },
                onOpenKonselingGuide = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showKonselingGuideDialog = true
                },
                onOpenKonselingPdfSummary = {
                    TopOnAdManager.onUserActionClick(context)
                    if (!isGeneratingMainKonselingPdf) {
                        isGeneratingMainKonselingPdf = true
                        android.widget.Toast.makeText(
                            context,
                            if (s.isEnglish) "Preparing counseling PDF with photos..." else "Menyiapkan PDF konseling beserta foto...",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                        mainCoroutineScope.launch {
                            val pdf = com.example.util.PdfReportGenerator.generateKonselingSummaryPdfWithPhotos(
                                context = context,
                                students = myFosterStudents,
                                records = konselingRecords,
                                waliName = waliName,
                                schoolProfile = schoolProfile
                            )
                            isGeneratingMainKonselingPdf = false
                            if (pdf != null) {
                                readyMainKonselingSummaryPdf = pdf
                            } else {
                                android.widget.Toast.makeText(
                                    context,
                                    if (s.isEnglish) "Failed to generate confidential counseling PDF." else "Gagal membuat PDF rekap konseling rahasia.",
                                    android.widget.Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    }
                },
                jadwalMonthKey = dashboardModalState.jadwalSelectedMonthKey,
                jadwalSelectedDay = dashboardModalState.jadwalSelectedDay,
                shiftCodes = schoolShiftCodes,
                scheduleEntries = schoolScheduleEntries,
                canManageSchedule = canManageMainSchedule,
                isAnakAdminSekolah = isAnakAdminSekolah,
                canPinScheduleTasks = canPinMainScheduleTasks,
                isAnakAdminPenyematan = isAnakAdminPenyematan,
                scheduleWaliAccounts = waliAccounts,
                currentUsername = currentUsername,
                currentWaliName = waliName,
                onChangeJadwalMonth = { newMonth ->
                    dashboardModalState.jadwalSelectedMonthKey = newMonth
                    val maxD = com.example.data.model.WaliScheduleHelper.daysInMonth(newMonth)
                    if (dashboardModalState.jadwalSelectedDay > maxD) {
                        dashboardModalState.jadwalSelectedDay = maxD
                    }
                },
                onChangeJadwalDay = { newDay ->
                    dashboardModalState.jadwalSelectedDay = newDay
                },
                onOpenJadwalMatriks = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showJadwalMatriksSheet = true
                },
                onOpenJadwalPersonal = { entry ->
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.jadwalPersonalTargetEntry = entry
                    dashboardModalState.showJadwalPersonalSheet = true
                },
                onOpenPetugasJamIni = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showPetugasJamIniDialog = true
                },
                onOpenRekapIzinJadwal = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showRekapIzinJadwalSheet = true
                },
                onOpenKodeSopJadwal = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showDaftarKodeSopSheet = true
                },
                onOpenPinTugasJadwal = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showPenyematanTugasSheet = true
                },
                onOpenManageShiftCodes = {
                    TopOnAdManager.onUserActionClick(context)
                    if (canManageMainSchedule) {
                        dashboardModalState.showManageShiftCodesDialog = true
                    } else {
                        android.widget.Toast.makeText(
                            context,
                            if (s.isEnglish) "Only school admin can edit shift codes." else "Hanya admin sekolah yang dapat mengatur daftar kode shift.",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onOpenImportJadwalMatriks = {
                    TopOnAdManager.onUserActionClick(context)
                    if (canManageMainSchedule) {
                        dashboardModalState.importJadwalInitialTab = 0
                        dashboardModalState.showImportJadwalMatriksDialog = true
                    } else {
                        android.widget.Toast.makeText(
                            context,
                            if (s.isEnglish) "Only school admin can manage the roster." else "Hanya admin sekolah yang dapat mengatur jadwal.",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onOpenUploadJadwalCsv = {
                    TopOnAdManager.onUserActionClick(context)
                    if (canManageMainSchedule) {
                        dashboardModalState.importJadwalInitialTab = 2
                        dashboardModalState.showImportJadwalMatriksDialog = true
                    } else {
                        android.widget.Toast.makeText(
                            context,
                            if (s.isEnglish) "Only school admin can manage the roster." else "Hanya admin sekolah yang dapat mengatur jadwal.",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onEditScheduleCell = { entry, day ->
                    TopOnAdManager.onUserActionClick(context)
                    if (canManageMainSchedule || canPinMainScheduleTasks) {
                        dashboardModalState.editingScheduleCellTarget = entry to day
                    } else {
                        android.widget.Toast.makeText(
                            context,
                            if (s.isEnglish) "Schedule is managed by the school admin." else "Jadwal hanya dapat diubah oleh Admin Sekolah.",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                onShareJadwalWhatsapp = {
                    TopOnAdManager.onUserActionClick(context)
                    val waText = com.example.data.model.WaliScheduleHelper.buildDailyWhatsappSummary(
                        monthKey = dashboardModalState.jadwalSelectedMonthKey,
                        day = dashboardModalState.jadwalSelectedDay,
                        schoolName = schoolProfile.schoolName.ifBlank { schoolProfile.shortName },
                        entries = schoolScheduleEntries.filter { it.monthKey == dashboardModalState.jadwalSelectedMonthKey },
                        shiftMap = com.example.data.model.WaliScheduleHelper.buildShiftMap(
                            schoolShiftCodes,
                            schoolProfile.tenantCode
                        ),
                        isEn = s.isEnglish
                    )
                    val sendIntent = android.content.Intent(android.content.Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(android.content.Intent.EXTRA_TEXT, waText)
                        addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    runCatching {
                        context.startActivity(
                            android.content.Intent.createChooser(
                                sendIntent,
                                if (s.isEnglish) "Share Daily Roster" else "Bagikan Jadwal Harian"
                            ).apply { addFlags(android.content.Intent.FLAG_ACTIVITY_NEW_TASK) }
                        )
                    }
                },
                onExportJadwalMatriksPdf = {
                    TopOnAdManager.onUserActionClick(context)
                    val monthEntries = schoolScheduleEntries.filter { it.monthKey == dashboardModalState.jadwalSelectedMonthKey }
                    val pdf = com.example.util.PdfReportGenerator.generateJadwalMatriksPdf(
                        context = context,
                        monthKey = dashboardModalState.jadwalSelectedMonthKey,
                        entries = monthEntries,
                        shiftCodes = schoolShiftCodes,
                        waliName = waliName,
                        schoolProfile = schoolProfile
                    )
                    if (pdf != null) {
                        readyMainJadwalPdf = pdf
                    } else {
                        android.widget.Toast.makeText(
                            context,
                            if (s.isEnglish) "Failed to generate duty roster PDF." else "Gagal membuat PDF matriks jadwal.",
                            android.widget.Toast.LENGTH_SHORT
                        ).show()
                    }
                },
                shiftHandoverDraftCount = shiftHandoverDraftCount,
                onOpenSerahTerimaShift = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showSerahTerimaShiftSheet = true
                },
                onOpenTukarShift = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showTukarShiftSheet = true
                },
                sholatRecords = sholatRecords,
                onOpenAbsenSholatSheet = { tabIdx, autoScan, scopeFilter, targetStudent ->
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.absenSholatInitialTab = tabIdx
                    dashboardModalState.absenSholatAutoOpenScanner = autoScan
                    dashboardModalState.absenSholatInitialScope = scopeFilter
                    dashboardModalState.absenSholatInitialStudent = targetStudent
                    dashboardModalState.showAbsenSholatSheet = true
                },
                christianWorshipRecords = christianWorshipRecords,
                onOpenClaimChristianStudents = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showClaimChristianSheet = true
                },
                onOpenInputChristianWorship = { initialTab, defaultType, targetStudent ->
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.christianInputInitialTab = initialTab
                    dashboardModalState.christianInputDefaultType = defaultType
                    dashboardModalState.christianInputTargetStudent = targetStudent
                    dashboardModalState.showInputChristianWorshipDialog = true
                },
                onOpenChristianReport = { initialTab ->
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.christianReportInitialTab = initialTab
                    dashboardModalState.showChristianReportSheet = true
                },
                onOpenBibleFromKristen = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showBibleSheet = true
                },
                onOpenSundayChurch = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showSundayChurchSheet = true
                },
                hinduWorshipRecords = hinduWorshipRecords,
                canManageHinduClaim = currentUserRole == UserRole.ADMIN || currentUserRole == UserRole.SUPERADMIN,
                onOpenClaimHinduStudents = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showClaimHinduSheet = true
                },
                onOpenInputHinduWorship = { initialTab, defaultType, targetStudent ->
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.hinduInputInitialTab = initialTab
                    dashboardModalState.hinduInputDefaultType = defaultType
                    dashboardModalState.hinduInputTargetStudent = targetStudent
                    dashboardModalState.showInputHinduWorshipDialog = true
                },
                onOpenHinduReport = { initialTab ->
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.hinduReportInitialTab = initialTab
                    dashboardModalState.showHinduReportSheet = true
                },
                onOpenHinduScripture = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showHinduScriptureSheet = true
                },
                pelanggaranRecords = pelanggaranRecords,
                pelanggaranRuleSpecs = activePelanggaranRuleSpecs,
                currentUserRole = currentUserRole,
                onOpenInputPelanggaran = { targetStudent, preselectedCode ->
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.pelanggaranRecordToEdit = null
                    dashboardModalState.pelanggaranInputTargetStudent = targetStudent
                    dashboardModalState.pelanggaranPreselectedRuleCode = preselectedCode
                    dashboardModalState.showPelanggaranInputDialog = true
                },
                onOpenPelanggaranRekamAnak = { filter ->
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.pelanggaranRekamFilter = filter
                    dashboardModalState.showPelanggaranRekamAnakSheet = true
                },
                onOpenPelanggaranTindakLanjut = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showPelanggaranTindakLanjutSheet = true
                },
                onOpenPelanggaranPedoman = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showPelanggaranPedomanSheet = true
                },
                onOpenPelanggaranRekap = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showPelanggaranRekapSheet = true
                },
                onOpenPelanggaranStudentDetail = { student ->
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.pelanggaranStudentForDetail = student
                },
                activityCategories = activityCategories,
                activityAttendanceRecords = activityAttendanceRecords,
                canManageActivityCategories = currentUserRole == UserRole.ADMIN ||
                    currentUserRole == UserRole.SUPERADMIN ||
                    isAnakSuperAdmin ||
                    isAnakAdminSekolah,
                onOpenInputPresensiKegiatan = { catId, dateKey, autoScanner ->
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.activityInputPreselectedCategoryId = catId
                    dashboardModalState.activityInputInitialDateKey = dateKey
                    dashboardModalState.activityInputAutoOpenScanner = autoScanner
                    dashboardModalState.showActivityInputSheet = true
                },
                onOpenPresensiHariIni = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showActivityTodaySheet = true
                },
                onOpenPresensiRekap = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showActivityRecapCalendarSheet = true
                },
                onOpenPresensiKategori = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showActivityCategoryManagerSheet = true
                },
                checklistSessions = checklistSessions,
                checklistRecords = checklistRecords,
                canManageChecklistSessions = currentUserRole == UserRole.ADMIN ||
                    currentUserRole == UserRole.SUPERADMIN ||
                    isAnakSuperAdmin ||
                    isAnakAdminSekolah,
                onOpenChecklistActive = { sessionId ->
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.checklistSelectedSessionId = sessionId
                    dashboardModalState.showChecklistActiveSheet = true
                },
                onOpenChecklistSessions = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showChecklistSessionsSheet = true
                },
                onOpenChecklistGuide = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showChecklistGuideSheet = true
                },
                homeVisitSessions = homeVisitSessions,
                homeVisitReports = homeVisitReports,
                canManageHomeVisitSessions = currentUserRole == UserRole.ADMIN ||
                    currentUserRole == UserRole.SUPERADMIN ||
                    isAnakSuperAdmin ||
                    isAnakAdminSekolah,
                onOpenHomeVisitInput = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.homeVisitEditingReport = null
                    dashboardModalState.showHomeVisitInputSheet = true
                },
                onOpenHomeVisitHistory = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showHomeVisitHistorySheet = true
                },
                onOpenHomeVisitGuide = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showHomeVisitGuideSheet = true
                },
                onOpenHomeVisitDetail = { report ->
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.homeVisitDetailReport = report
                },
                camScanRecords = camScanRecords,
                onOpenCamScanner = { autoLaunch ->
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.camScannerAutoLaunch = autoLaunch
                    dashboardModalState.showCamScannerSheet = true
                },
                onOpenPdfMerger = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showPdfMergerSheet = true
                },
                onOpenPdfCompress = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showPdfCompressSheet = true
                },
                onOpenPdfSplit = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showPdfSplitSheet = true
                },
                onOpenPdfToImages = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showPdfToImagesSheet = true
                },
                onOpenImagesToPdf = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showImagesToPdfSheet = true
                },
                onOpenPdfSign = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showPdfSignSheet = true
                },
                onOpenTimestampPhoto = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showTimestampPhotoSheet = true
                },
                onOpenPhotoCollage = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showPhotoCollageSheet = true
                },
                onOpenPhotoCompress = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showPhotoCompressSheet = true
                },
                onOpenOcrText = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showOcrTextSheet = true
                },
                onOpenQrUtility = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showQrUtilitySheet = true
                },
                onOpenAgeBmiCalc = {
                    TopOnAdManager.onUserActionClick(context)
                    dashboardModalState.showAgeBmiCalcSheet = true
                }
            )
        }

        if (currentScreen == WaliNavScreen.DASHBOARD) {
            com.example.ui.screens.DashboardBibleModalsHost(
                viewModel = viewModel,
                modalState = dashboardModalState,
                isEn = s.isEnglish,
                useDialogWindow = false
            )
            com.example.ui.screens.DashboardHinduScriptureModalsHost(
                viewModel = viewModel,
                modalState = dashboardModalState,
                isEn = s.isEnglish,
                useDialogWindow = false
            )
            com.example.ui.screens.DashboardQuranModalsHost(
                modalState = dashboardModalState,
                isEn = s.isEnglish
            )
            com.example.ui.screens.DashboardAlatModalsHost(
                viewModel = viewModel,
                modalState = dashboardModalState,
                waliName = waliName,
                isEn = s.isEnglish
            )
        }
    }

    readyMainTabunganSummaryPdf?.let { pdfFile ->
        AlertDialog(
            onDismissRequest = { readyMainTabunganSummaryPdf = null },
            title = { Text(if (s.isEnglish) "Savings Recap PDF Ready" else "PDF Rekap Tabungan Siap") },
            text = {
                Text(
                    if (s.isEnglish) "Choose to open the private savings recap PDF or share it."
                    else "Pilih untuk membuka atau membagikan laporan PDF saldo tabungan anak binaan."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        readyMainTabunganSummaryPdf = null
                        com.example.util.PdfReportGenerator.openPdfFile(context, pdfFile)
                    }
                ) {
                    Text(if (s.isEnglish) "Open PDF" else "Buka PDF")
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        readyMainTabunganSummaryPdf = null
                        com.example.util.PdfReportGenerator.shareFastingPdf(
                            context = context,
                            pdfFile = pdfFile,
                            subject = if (s.isEnglish) "Private Savings Recap" else "Rekap Tabungan Anak Binaan",
                            text = if (s.isEnglish) "Attached is the private student savings balance recap PDF." else "Terlampir rekap saldo tabungan pribadi wali asuh."
                        )
                    }
                ) {
                    Text(if (s.isEnglish) "Share PDF" else "Bagikan")
                }
            }
        )
    }

    readyMainKonselingSummaryPdf?.let { pdfFile ->
        AlertDialog(
            onDismissRequest = { readyMainKonselingSummaryPdf = null },
            title = { Text(if (s.isEnglish) "Confidential Counseling PDF Ready" else "PDF Rekap Konseling Rahasia Siap") },
            text = {
                Text(
                    if (s.isEnglish) {
                        "Strictly confidential for your Wali Asuh account only. Choose to open or share carefully."
                    } else {
                        "Dokumen bersifat RAHASIA dan hanya untuk Wali Asuh bersangkutan. Pilih untuk membuka atau membagikan secara terbatas."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        readyMainKonselingSummaryPdf = null
                        com.example.util.PdfReportGenerator.openPdfFile(context, pdfFile)
                    }
                ) {
                    Text(if (s.isEnglish) "Open PDF" else "Buka PDF")
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        readyMainKonselingSummaryPdf = null
                        com.example.util.PdfReportGenerator.shareFastingPdf(
                            context = context,
                            pdfFile = pdfFile,
                            subject = if (s.isEnglish) "Confidential Counseling Recap" else "Rekap Konseling Rahasia Wali Asuh",
                            text = if (s.isEnglish) "Attached is the confidential foster student counseling recap PDF." else "Terlampir rekap konseling rahasia anak binaan Wali Asuh."
                        )
                    }
                ) {
                    Text(if (s.isEnglish) "Share PDF" else "Bagikan")
                }
            }
        )
    }

    readyMainJadwalPdf?.let { pdfFile ->
        AlertDialog(
            onDismissRequest = { readyMainJadwalPdf = null },
            title = { Text(if (s.isEnglish) "Duty Roster Matrix PDF Ready" else "PDF Matriks Jadwal Siap") },
            text = {
                Text(
                    if (s.isEnglish) "Choose to open the monthly landscape duty roster PDF or share it."
                    else "Pilih untuk membuka atau membagikan dokumen PDF matriks jadwal resmi bulanan."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        readyMainJadwalPdf = null
                        com.example.util.PdfReportGenerator.openPdfFile(context, pdfFile)
                    }
                ) {
                    Text(if (s.isEnglish) "Open PDF" else "Buka PDF")
                }
            },
            dismissButton = {
                androidx.compose.material3.TextButton(
                    onClick = {
                        readyMainJadwalPdf = null
                        com.example.util.PdfReportGenerator.shareJadwalPdf(
                            context = context,
                            pdfFile = pdfFile,
                            subject = if (s.isEnglish) "Wali Asuh Duty Roster" else "Jadwal Resmi Wali Asuh",
                            text = if (s.isEnglish) "Attached is the official monthly duty roster matrix PDF." else "Terlampir PDF matriks jadwal kerja Wali Asuh."
                        )
                    }
                ) {
                    Text(if (s.isEnglish) "Share PDF" else "Bagikan")
                }
            }
        )
    }

    // Modal Pusat Notifikasi Terprioritas Wali Asuh saat klik Lonceng Atas
    if (showNotifModal) {
        com.example.ui.dialogs.WaliNotificationSheet(
            notifications = waliNotifications,
            unreadCount = waliUnreadNotificationCount,
            systemAlertsEnabled = waliSystemAlertsEnabled,
            hasSystemNotificationPermission = hasSystemNotificationPermission,
            initialCategoryFilter = initialNotifCategoryFilter,
            onRequestSystemNotificationPermission = {
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                    notificationPermissionLauncher?.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            },
            onToggleSystemAlerts = { enabled ->
                viewModel.setWaliSystemAlertsEnabled(enabled)
            },
            onNotificationClick = { item ->
                TopOnAdManager.onUserActionClick(context)
                viewModel.markWaliNotificationRead(item.key)
                showNotifModal = false
                dashboardModalState.activeCategoryHub = null
                when (item.category) {
                    com.example.util.WaliNotifCategory.PARENT_CHAT -> {
                        currentScreen = WaliNavScreen.DASHBOARD
                        dashboardModalState.selectedParentChatStudent =
                            students.firstOrNull { it.id == item.studentId }
                        dashboardModalState.showPesanOrtuSheet = true
                    }
                    com.example.util.WaliNotifCategory.PARENT_EXPECTATION -> {
                        currentScreen = WaliNavScreen.DASHBOARD
                        dashboardModalState.showHarapanOrtuSheet = true
                    }
                    com.example.util.WaliNotifCategory.SHIFT_MESSAGE -> {
                        currentScreen = WaliNavScreen.DASHBOARD
                        dashboardModalState.showShiftMessagesSheet = true
                    }
                    com.example.util.WaliNotifCategory.HAID_ISTIHADHAH -> {
                        currentScreen = WaliNavScreen.DASHBOARD
                        dashboardModalState.showDaftarHaidSheet = true
                    }
                    com.example.util.WaliNotifCategory.INFO_PENTING -> {
                        currentScreen = WaliNavScreen.DASHBOARD
                        viewModel.markInfoPentingRead()
                        dashboardModalState.showInfoPentingSheet = true
                    }
                    com.example.util.WaliNotifCategory.MEDICAL_URGENT -> {
                        currentScreen = WaliNavScreen.RENCANA
                    }
                    com.example.util.WaliNotifCategory.VISIT_SCHEDULE -> {
                        currentScreen = WaliNavScreen.DASHBOARD
                        if (item.key.startsWith("VISIT_CONF:") || item.key.startsWith("VISIT_SWAP:")) {
                            dashboardModalState.daftarHadirKunjunganInitialTab = 0
                            dashboardModalState.showDaftarHadirKunjunganSheet = true
                        } else {
                            dashboardModalState.showJadwalKunjunganSheet = true
                        }
                    }
                    com.example.util.WaliNotifCategory.SCHOOL_AGENDA -> {
                        currentScreen = WaliNavScreen.DASHBOARD
                        dashboardModalState.showSchoolCalendarSheet = true
                    }
                    com.example.util.WaliNotifCategory.BASELINE_ASSESSMENT -> {
                        currentScreen = WaliNavScreen.DASHBOARD
                        val targetStudent = students.firstOrNull { it.id == item.studentId }
                        if (targetStudent != null) {
                            dashboardModalState.visitStudentForDetail = targetStudent
                        }
                    }
                    com.example.util.WaliNotifCategory.TASK_PIN_HANDOVER -> {
                        if (item.key.startsWith("HANDOVER_DRAFT:")) {
                            currentScreen = WaliNavScreen.DASHBOARD
                            dashboardModalState.showSerahTerimaShiftSheet = true
                        } else {
                            currentScreen = WaliNavScreen.JADWAL
                        }
                    }
                    com.example.util.WaliNotifCategory.KONSELING_FOLLOWUP -> {
                        currentScreen = WaliNavScreen.DASHBOARD
                        val targetStudent = students.firstOrNull { it.id == item.studentId }
                        if (targetStudent != null) {
                            dashboardModalState.konselingStudentForDetail = targetStudent
                        } else {
                            dashboardModalState.showKonselingFollowUpSheet = true
                        }
                    }
                    com.example.util.WaliNotifCategory.DELETION_LOG -> {
                        viewModel.markDeletionLogsRead()
                    }
                    com.example.util.WaliNotifCategory.FASTING_SESSION -> {
                        currentScreen = WaliNavScreen.DASHBOARD
                        dashboardModalState.showChecklistPuasaSheet = true
                    }
                    com.example.util.WaliNotifCategory.SHOLAT_REMINDER -> {
                        currentScreen = WaliNavScreen.DASHBOARD
                        dashboardModalState.absenSholatInitialTab = 0
                        dashboardModalState.showAbsenSholatSheet = true
                    }
                    com.example.util.WaliNotifCategory.PELANGGARAN_SLA -> {
                        currentScreen = WaliNavScreen.DASHBOARD
                        val targetStudent = item.studentId?.let { sid ->
                            students.firstOrNull { it.id == sid }
                        }
                        if (targetStudent != null) {
                            dashboardModalState.pelanggaranStudentForDetail = targetStudent
                        } else {
                            dashboardModalState.showPelanggaranTindakLanjutSheet = true
                        }
                    }
                }
            },
            onMarkAllRead = {
                TopOnAdManager.onUserActionClick(context)
                viewModel.markAllWaliNotificationsRead()
            },
            onDismiss = {
                showNotifModal = false
            }
        )
    }
}
