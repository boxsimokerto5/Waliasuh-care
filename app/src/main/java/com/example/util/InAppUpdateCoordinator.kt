package com.example.util

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.util.Log
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.IntentSenderRequest
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Downloading
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SystemUpdate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.i18n.LocalAppStrings
import com.google.android.play.core.appupdate.AppUpdateInfo
import com.google.android.play.core.appupdate.AppUpdateManager
import com.google.android.play.core.appupdate.AppUpdateManagerFactory
import com.google.android.play.core.appupdate.AppUpdateOptions
import com.google.android.play.core.install.InstallState
import com.google.android.play.core.install.InstallStateUpdatedListener
import com.google.android.play.core.install.model.AppUpdateType
import com.google.android.play.core.install.model.InstallStatus
import com.google.android.play.core.install.model.UpdateAvailability
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class FlexibleUpdateUiState(
    val isDownloading: Boolean = false,
    val downloadProgress: Float? = null,
    val isDownloadedReadyToInstall: Boolean = false,
    val isBannerDismissed: Boolean = false,
    val isImmediateUpdateRequired: Boolean = false,
    val availableVersionCode: Int? = null
)

class InAppUpdateCoordinator(private val context: Context) {

    private val appUpdateManager: AppUpdateManager? = runCatching {
        AppUpdateManagerFactory.create(context.applicationContext)
    }.onFailure { err ->
        Log.w(TAG, "Play In-App Update unavailable: ${err.message}")
    }.getOrNull()

    private val _uiState = MutableStateFlow(FlexibleUpdateUiState())
    val uiState: StateFlow<FlexibleUpdateUiState> = _uiState.asStateFlow()

    private var activeUpdateType: Int? = null
    private var isLaunchInFlight = false
    private var userCancelledImmediateInSession = false
    private var isListenerRegistered = false

    private val installStateListener = InstallStateUpdatedListener { state ->
        handleInstallState(state)
    }

    fun registerListener() {
        val manager = appUpdateManager ?: return
        if (isListenerRegistered) return
        runCatching {
            manager.registerListener(installStateListener)
            isListenerRegistered = true
        }.onFailure { err ->
            Log.w(TAG, "Failed to register in-app update listener: ${err.message}")
        }
    }

    /**
     * Memeriksa pembaruan Play Store dengan mode WAJIB / PAKSA (IMMEDIATE).
     * Jika pengguna menekan kembali/menolak dialog Play Store, layar pemblokiran
     * wajib update akan muncul sampai aplikasi diperbarui.
     */
    fun checkForImmediateUpdate(
        updateLauncher: ActivityResultLauncher<IntentSenderRequest>,
        forceRelaunch: Boolean = false
    ) {
        val manager = appUpdateManager ?: return
        if (forceRelaunch) {
            userCancelledImmediateInSession = false
        }
        runCatching {
            manager.appUpdateInfo
                .addOnSuccessListener { appUpdateInfo ->
                    handleAppUpdateInfo(
                        manager = manager,
                        appUpdateInfo = appUpdateInfo,
                        updateLauncher = updateLauncher,
                        forceRelaunch = forceRelaunch
                    )
                }
                .addOnFailureListener { err ->
                    // Expected when app is sideloaded or Play Store is unavailable
                    Log.d(TAG, "In-app update check skipped: ${err.message}")
                }
        }
    }

    fun checkForFlexibleUpdate(updateLauncher: ActivityResultLauncher<IntentSenderRequest>) {
        checkForImmediateUpdate(updateLauncher = updateLauncher, forceRelaunch = false)
    }

    fun checkUpdateOnResume(updateLauncher: ActivityResultLauncher<IntentSenderRequest>) {
        val manager = appUpdateManager ?: return
        runCatching {
            manager.appUpdateInfo
                .addOnSuccessListener { appUpdateInfo ->
                    if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                        _uiState.update {
                            it.copy(
                                isDownloading = false,
                                downloadProgress = 1f,
                                isDownloadedReadyToInstall = true,
                                isBannerDismissed = false
                            )
                        }
                        if (activeUpdateType == AppUpdateType.IMMEDIATE) {
                            completeUpdate()
                        }
                        return@addOnSuccessListener
                    }

                    val availability = appUpdateInfo.updateAvailability()
                    when (availability) {
                        UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS -> {
                            if (!isLaunchInFlight && appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) {
                                launchUpdateFlow(manager, appUpdateInfo, updateLauncher, AppUpdateType.IMMEDIATE)
                            }
                        }

                        UpdateAvailability.UPDATE_AVAILABLE -> {
                            if (appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) {
                                _uiState.update {
                                    it.copy(
                                        isImmediateUpdateRequired = true,
                                        availableVersionCode = appUpdateInfo.availableVersionCode()
                                    )
                                }
                                if (!userCancelledImmediateInSession && !isLaunchInFlight) {
                                    launchUpdateFlow(manager, appUpdateInfo, updateLauncher, AppUpdateType.IMMEDIATE)
                                }
                            } else if (!userCancelledImmediateInSession &&
                                !isLaunchInFlight &&
                                appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)
                            ) {
                                launchUpdateFlow(manager, appUpdateInfo, updateLauncher, AppUpdateType.FLEXIBLE)
                            }
                        }

                        else -> {
                            _uiState.update {
                                it.copy(
                                    isImmediateUpdateRequired = false,
                                    availableVersionCode = null
                                )
                            }
                        }
                    }
                }
                .addOnFailureListener { err ->
                    Log.d(TAG, "In-app update resume check skipped: ${err.message}")
                }
        }
    }

    fun checkDownloadedUpdateOnResume() {
        val manager = appUpdateManager ?: return
        runCatching {
            manager.appUpdateInfo
                .addOnSuccessListener { appUpdateInfo ->
                    if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
                        _uiState.update {
                            it.copy(
                                isDownloading = false,
                                downloadProgress = 1f,
                                isDownloadedReadyToInstall = true,
                                isBannerDismissed = false
                            )
                        }
                    }
                }
        }
    }

    private fun handleAppUpdateInfo(
        manager: AppUpdateManager,
        appUpdateInfo: AppUpdateInfo,
        updateLauncher: ActivityResultLauncher<IntentSenderRequest>,
        forceRelaunch: Boolean
    ) {
        if (appUpdateInfo.installStatus() == InstallStatus.DOWNLOADED) {
            _uiState.update {
                it.copy(
                    isDownloading = false,
                    downloadProgress = 1f,
                    isDownloadedReadyToInstall = true,
                    isBannerDismissed = false
                )
            }
            if (activeUpdateType == AppUpdateType.IMMEDIATE) {
                completeUpdate()
            }
            return
        }

        val availability = appUpdateInfo.updateAvailability()
        if (availability == UpdateAvailability.DEVELOPER_TRIGGERED_UPDATE_IN_PROGRESS &&
            appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)
        ) {
            launchUpdateFlow(manager, appUpdateInfo, updateLauncher, AppUpdateType.IMMEDIATE)
            return
        }

        if (availability == UpdateAvailability.UPDATE_AVAILABLE) {
            if (appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.IMMEDIATE)) {
                _uiState.update {
                    it.copy(
                        isImmediateUpdateRequired = true,
                        availableVersionCode = appUpdateInfo.availableVersionCode()
                    )
                }
                if (forceRelaunch || (!userCancelledImmediateInSession && !isLaunchInFlight)) {
                    launchUpdateFlow(manager, appUpdateInfo, updateLauncher, AppUpdateType.IMMEDIATE)
                }
            } else if (appUpdateInfo.isUpdateTypeAllowed(AppUpdateType.FLEXIBLE)) {
                launchUpdateFlow(manager, appUpdateInfo, updateLauncher, AppUpdateType.FLEXIBLE)
            }
        } else {
            _uiState.update {
                it.copy(
                    isImmediateUpdateRequired = false,
                    availableVersionCode = null
                )
            }
        }
    }

    private fun launchUpdateFlow(
        manager: AppUpdateManager,
        appUpdateInfo: AppUpdateInfo,
        updateLauncher: ActivityResultLauncher<IntentSenderRequest>,
        updateType: Int
    ) {
        activeUpdateType = updateType
        isLaunchInFlight = true
        runCatching {
            val started = manager.startUpdateFlowForResult(
                appUpdateInfo,
                updateLauncher,
                AppUpdateOptions.newBuilder(updateType).build()
            )
            if (!started) {
                isLaunchInFlight = false
            }
        }.onFailure { err ->
            isLaunchInFlight = false
            Log.w(TAG, "Unable to launch in-app update flow (type=$updateType): ${err.message}")
        }
    }

    fun onUpdateFlowResult(resultCode: Int) {
        isLaunchInFlight = false
        if (resultCode == Activity.RESULT_OK) {
            userCancelledImmediateInSession = false
            return
        }
        // Jika pengguna menekan tombol kembali / batal pada update paksa (IMMEDIATE),
        // tampilkan layar blokir wajib update agar versi lama tidak bisa terus dipakai.
        if (activeUpdateType == AppUpdateType.IMMEDIATE) {
            userCancelledImmediateInSession = true
            _uiState.update {
                it.copy(
                    isDownloading = false,
                    isImmediateUpdateRequired = true
                )
            }
        } else {
            _uiState.update { it.copy(isDownloading = false) }
        }
    }

    fun setImmediateUpdateRequiredForTest(required: Boolean, versionCode: Int? = null) {
        _uiState.update {
            it.copy(
                isImmediateUpdateRequired = required,
                availableVersionCode = versionCode
            )
        }
    }

    fun openPlayStoreListing() {
        val pkg = context.packageName
        val marketIntent = Intent(Intent.ACTION_VIEW, Uri.parse("market://details?id=$pkg")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        val webIntent = Intent(
            Intent.ACTION_VIEW,
            Uri.parse("https://play.google.com/store/apps/details?id=$pkg")
        ).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        runCatching {
            context.startActivity(marketIntent)
        }.onFailure {
            runCatching { context.startActivity(webIntent) }
        }
    }

    fun completeUpdate() {
        val manager = appUpdateManager ?: return
        runCatching {
            manager.completeUpdate()
        }.onFailure { err ->
            Log.w(TAG, "Failed to complete in-app update: ${err.message}")
        }
    }

    fun dismissBanner() {
        _uiState.update { it.copy(isBannerDismissed = true) }
    }

    fun unregisterListener() {
        val manager = appUpdateManager ?: return
        if (!isListenerRegistered) return
        runCatching {
            manager.unregisterListener(installStateListener)
        }
        isListenerRegistered = false
    }

    internal fun handleInstallState(state: InstallState) {
        handleInstallStatus(
            status = state.installStatus(),
            bytesDownloaded = state.bytesDownloaded(),
            totalBytesToDownload = state.totalBytesToDownload()
        )
    }

    internal fun handleInstallStatus(
        status: Int,
        bytesDownloaded: Long = 0L,
        totalBytesToDownload: Long = 0L
    ) {
        when (status) {
            InstallStatus.PENDING,
            InstallStatus.DOWNLOADING -> {
                val progress = if (totalBytesToDownload > 0L) {
                    (bytesDownloaded.toFloat() / totalBytesToDownload.toFloat()).coerceIn(0f, 1f)
                } else {
                    null
                }
                _uiState.update {
                    it.copy(
                        isDownloading = true,
                        downloadProgress = progress,
                        isDownloadedReadyToInstall = false
                    )
                }
            }

            InstallStatus.DOWNLOADED -> {
                _uiState.update {
                    it.copy(
                        isDownloading = false,
                        downloadProgress = 1f,
                        isDownloadedReadyToInstall = true,
                        isBannerDismissed = false
                    )
                }
            }

            InstallStatus.INSTALLED,
            InstallStatus.CANCELED,
            InstallStatus.FAILED -> {
                _uiState.update {
                    it.copy(
                        isDownloading = false,
                        downloadProgress = null,
                        isDownloadedReadyToInstall = false,
                        isImmediateUpdateRequired = if (status == InstallStatus.INSTALLED) false else it.isImmediateUpdateRequired
                    )
                }
            }
        }
    }

    companion object {
        private const val TAG = "InAppUpdateCoordinator"
    }
}

@Composable
fun ForceUpdateBlockingOverlay(
    state: FlexibleUpdateUiState,
    onRetryUpdateClick: () -> Unit,
    onOpenPlayStoreClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEn = LocalAppStrings.current.isEnglish
    AnimatedVisibility(
        visible = state.isImmediateUpdateRequired,
        enter = fadeIn(),
        exit = fadeOut(),
        modifier = modifier
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFF0F172A).copy(alpha = 0.94f),
                            Color(0xFF1E3A8A).copy(alpha = 0.96f)
                        )
                    )
                )
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                    onClick = {}
                )
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(24.dp)
                .testTag("overlay_force_in_app_update"),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 8.dp,
                shadowElevation = 16.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 420.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 28.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFDBEAFE),
                        modifier = Modifier.size(68.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.SystemUpdate,
                                contentDescription = if (isEn) "Mandatory App Update" else "Pembaruan Wajib Aplikasi",
                                tint = Color(0xFF1D4ED8),
                                modifier = Modifier.size(34.dp)
                            )
                        }
                    }

                    Text(
                        text = if (isEn) "Update Required" else "Pembaruan Wajib Tersedia",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = if (isEn) {
                            "A newer version of Waliasuh Care is available on Google Play Store. Please update now to continue using the app safely and stay synced."
                        } else {
                            "Versi terbaru Waliasuh Care sudah tersedia di Google Play Store. Silakan perbarui aplikasi terlebih dahulu untuk melanjutkan pemakaian dan menjaga sinkronisasi data."
                        },
                        fontSize = 13.5.sp,
                        lineHeight = 19.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Button(
                        onClick = onRetryUpdateClick,
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1D4ED8),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("btn_force_update_now")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = if (isEn) "Update Now" else "Perbarui Sekarang",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = onOpenPlayStoreClick,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_force_update_playstore")
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = if (isEn) "Open Google Play Store" else "Buka Google Play Store",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun FlexibleUpdatePromptBanner(
    state: FlexibleUpdateUiState,
    onRestartClick: () -> Unit,
    onDismissClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEn = LocalAppStrings.current.isEnglish
    val showBanner = (state.isDownloadedReadyToInstall || state.isDownloading) && !state.isBannerDismissed

    AnimatedVisibility(
        visible = showBanner,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        val isReady = state.isDownloadedReadyToInstall
        val accentTeal = Color(0xFF0F766E)
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 6.dp,
            shadowElevation = 8.dp,
            border = BorderStroke(1.dp, accentTeal.copy(alpha = 0.28f)),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 540.dp)
                .testTag("banner_flexible_in_app_update")
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 14.dp, vertical = 12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = accentTeal.copy(alpha = 0.12f),
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (isReady) Icons.Default.SystemUpdate else Icons.Default.Downloading,
                                contentDescription = if (isEn) "App Update" else "Pembaruan Aplikasi",
                                tint = accentTeal,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = when {
                                isReady && isEn -> "App update ready to install"
                                isReady -> "Pembaruan aplikasi siap dipasang"
                                isEn -> "Downloading app update..."
                                else -> "Mengunduh pembaruan aplikasi..."
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = when {
                                isReady && isEn -> "Restart the app to apply the latest Play Store version."
                                isReady -> "Muat ulang aplikasi untuk memakai versi terbaru."
                                isEn -> "You can keep using the app while it downloads."
                                else -> "Anda tetap bisa memakai aplikasi selama unduhan berjalan."
                            },
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 15.sp
                        )
                    }

                    if (isReady) {
                        Button(
                            onClick = onRestartClick,
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = accentTeal,
                                contentColor = Color.White
                            ),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_flexible_update_restart")
                        ) {
                            Text(
                                text = if (isEn) "Restart" else "Pasang",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismissClick,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_flexible_update_dismiss")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = if (isEn) "Dismiss update notice" else "Tutup pemberitahuan update",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (!isReady && state.isDownloading) {
                    Spacer(modifier = Modifier.height(8.dp))
                    val progress = state.downloadProgress
                    if (progress != null) {
                        LinearProgressIndicator(
                            progress = { progress },
                            color = accentTeal,
                            trackColor = accentTeal.copy(alpha = 0.16f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .testTag("progress_flexible_update_download")
                        )
                    } else {
                        LinearProgressIndicator(
                            color = accentTeal,
                            trackColor = accentTeal.copy(alpha = 0.16f),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .testTag("progress_flexible_update_download")
                        )
                    }
                }
            }
        }
    }
}
