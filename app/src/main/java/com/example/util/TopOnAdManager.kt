package com.example.util

import android.app.Activity
import android.content.Context
import android.content.SharedPreferences
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.util.Log
import android.widget.Toast
import com.secmtp.sdk.core.api.ATAdInfo
import com.secmtp.sdk.core.api.ATSDK
import com.secmtp.sdk.core.api.AdError
import com.secmtp.sdk.interstitial.api.ATInterstitial
import com.secmtp.sdk.interstitial.api.ATInterstitialListener
import com.secmtp.sdk.rewardvideo.api.ATRewardVideoAd
import com.secmtp.sdk.rewardvideo.api.ATRewardVideoListener
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.AppLanguageManager
import com.example.BuildConfig

object TopOnAdManager {
    private const val TAG = "TopOnAdManager"
    private const val PREFS_NAME = "topon_ads_prefs"
    private const val KEY_CLICK_COUNTER = "key_click_counter"
    private const val CLICKS_THRESHOLD = 15
    private const val MIN_RELOAD_INTERVAL_MS = 15_000L

    // Kredensial TopOn & Placement ID
    const val DEFAULT_APP_ID = "h6af3e64badfd8"
    const val DEFAULT_APP_KEY = "a760869481eae8041424abeb19ad8634c"
    const val DEFAULT_INTERSTITIAL_PLACEMENT_ID = "n6af3e7b1e288d"
    const val DEFAULT_REWARD_PLACEMENT_ID = "n6af3e88b080a6"

    private val mainHandler = Handler(Looper.getMainLooper())
    private val initLock = Any()

    @Volatile
    private var isInitialized = false
    @Volatile
    private var interstitialAd: ATInterstitial? = null
    @Volatile
    private var rewardVideoAd: ATRewardVideoAd? = null

    @Volatile
    private var isInterstitialLoading = false
    @Volatile
    private var isRewardLoading = false
    @Volatile
    private var lastInterstitialLoadAttemptMs = 0L
    @Volatile
    private var lastRewardLoadAttemptMs = 0L

    // Callback dinamis untuk Reward Video saat ini (dijamin hanya dipanggil maksimal 1 kali)
    @Volatile
    private var currentRewardCallback: (() -> Unit)? = null
    @Volatile
    private var currentActionLabel: String = "membuka laporan"
    @Volatile
    private var rewardEarnedForCurrentSession = false

    private fun runOnMain(block: () -> Unit) {
        if (Looper.myLooper() == Looper.getMainLooper()) {
            try {
                block()
            } catch (t: Throwable) {
                Log.w(TAG, "Error executing main-thread ad action", t)
            }
        } else {
            mainHandler.post {
                try {
                    block()
                } catch (t: Throwable) {
                    Log.w(TAG, "Error executing posted main-thread ad action", t)
                }
            }
        }
    }

    private fun isActivityUsable(activity: Activity?): Boolean {
        return activity != null && !activity.isFinishing && !activity.isDestroyed
    }

    private fun consumeRewardCallback(): (() -> Unit)? {
        val cb = currentRewardCallback
        currentRewardCallback = null
        return cb
    }

    private fun getPrefs(context: Context): SharedPreferences {
        return context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    }

    fun getAppId(): String {
        return try {
            val field = BuildConfig::class.java.getField("TOPON_APP_ID")
            val v = (field.get(null) as? String)?.trim() ?: ""
            if (v.isNotBlank()) v else DEFAULT_APP_ID
        } catch (_: Exception) {
            DEFAULT_APP_ID
        }
    }

    fun getAppKey(): String {
        return try {
            val field = BuildConfig::class.java.getField("TOPON_APP_KEY")
            val v = (field.get(null) as? String)?.trim() ?: ""
            if (v.isNotBlank()) v else DEFAULT_APP_KEY
        } catch (_: Exception) {
            DEFAULT_APP_KEY
        }
    }

    fun getInterstitialPlacementId(): String {
        return try {
            val field = BuildConfig::class.java.getField("TOPON_PLACEMENT_INTERSTITIAL")
            val v = (field.get(null) as? String)?.trim() ?: ""
            if (v.isNotBlank()) v else DEFAULT_INTERSTITIAL_PLACEMENT_ID
        } catch (_: Exception) {
            DEFAULT_INTERSTITIAL_PLACEMENT_ID
        }
    }

    fun getRewardPlacementId(): String {
        return try {
            val field = BuildConfig::class.java.getField("TOPON_PLACEMENT_REWARD")
            val v = (field.get(null) as? String)?.trim() ?: ""
            if (v.isNotBlank()) v else DEFAULT_REWARD_PLACEMENT_ID
        } catch (_: Exception) {
            DEFAULT_REWARD_PLACEMENT_ID
        }
    }

    /**
     * Inisialisasi TopOn SDK dan preload iklan Interstitial & Reward secara aman di semua perangkat.
     */
    fun init(context: Context) {
        if (isInitialized) return
        val appContext = context.applicationContext
        runOnMain {
            synchronized(initLock) {
                if (isInitialized) return@synchronized
                try {
                    val appId = getAppId()
                    val appKey = getAppKey()

                    Log.d(TAG, "Initializing TopOn SDK with AppID: $appId")
                    ATSDK.setNetworkLogDebug(BuildConfig.DEBUG)
                    ATSDK.init(appContext, appId, appKey)
                    if (BuildConfig.DEBUG) {
                        ATSDK.integrationChecking(appContext)
                    }
                    isInitialized = true

                    setupInterstitial(appContext)
                    setupRewardVideo(appContext)
                } catch (t: Throwable) {
                    Log.e(TAG, "Error initializing TopOn SDK", t)
                }
            }
        }
    }

    private fun safeLoadInterstitial(force: Boolean = false) {
        val ad = interstitialAd ?: return
        val now = SystemClock.elapsedRealtime()
        if (!force && (isInterstitialLoading || (now - lastInterstitialLoadAttemptMs) < MIN_RELOAD_INTERVAL_MS)) {
            return
        }
        try {
            if (ad.isAdReady()) {
                isInterstitialLoading = false
                return
            }
            isInterstitialLoading = true
            lastInterstitialLoadAttemptMs = now
            ad.load()
        } catch (t: Throwable) {
            isInterstitialLoading = false
            Log.w(TAG, "Failed to trigger interstitial load", t)
        }
    }

    private fun safeLoadRewardVideo(force: Boolean = false) {
        val ad = rewardVideoAd ?: return
        val now = SystemClock.elapsedRealtime()
        if (!force && (isRewardLoading || (now - lastRewardLoadAttemptMs) < MIN_RELOAD_INTERVAL_MS)) {
            return
        }
        try {
            if (ad.isAdReady()) {
                isRewardLoading = false
                return
            }
            isRewardLoading = true
            lastRewardLoadAttemptMs = now
            ad.load()
        } catch (t: Throwable) {
            isRewardLoading = false
            Log.w(TAG, "Failed to trigger reward video load", t)
        }
    }

    private fun setupInterstitial(context: Context) {
        try {
            val appContext = context.applicationContext
            val placementId = getInterstitialPlacementId()
            val ad = ATInterstitial(appContext, placementId)
            ad.setAdListener(object : ATInterstitialListener {
                override fun onInterstitialAdLoaded() {
                    isInterstitialLoading = false
                    Log.d(TAG, "TopOn Interstitial loaded successfully")
                }

                override fun onInterstitialAdLoadFail(adError: AdError?) {
                    isInterstitialLoading = false
                    Log.w(TAG, "TopOn Interstitial load failed: ${adError?.fullErrorInfo}")
                }

                override fun onInterstitialAdShow(entity: ATAdInfo?) {
                    Log.d(TAG, "TopOn Interstitial shown")
                }

                override fun onInterstitialAdClicked(entity: ATAdInfo?) {
                    Log.d(TAG, "TopOn Interstitial clicked")
                }

                override fun onInterstitialAdClose(entity: ATAdInfo?) {
                    Log.d(TAG, "TopOn Interstitial closed - reloading next ad")
                    runOnMain { safeLoadInterstitial(force = true) }
                }

                override fun onInterstitialAdVideoStart(entity: ATAdInfo?) {}
                override fun onInterstitialAdVideoEnd(entity: ATAdInfo?) {}
                override fun onInterstitialAdVideoError(adError: AdError?) {
                    isInterstitialLoading = false
                    Log.w(TAG, "TopOn Interstitial video error: ${adError?.fullErrorInfo}")
                    runOnMain { safeLoadInterstitial(force = false) }
                }
            })
            interstitialAd = ad
            safeLoadInterstitial(force = true)
        } catch (t: Throwable) {
            isInterstitialLoading = false
            Log.e(TAG, "Error setting up TopOn Interstitial", t)
        }
    }

    private fun setupRewardVideo(context: Context) {
        try {
            val appContext = context.applicationContext
            val placementId = getRewardPlacementId()
            val ad = ATRewardVideoAd(appContext, placementId)
            ad.setAdListener(object : ATRewardVideoListener {
                override fun onRewardedVideoAdLoaded() {
                    isRewardLoading = false
                    Log.d(TAG, "TopOn Rewarded Video loaded successfully")
                }

                override fun onRewardedVideoAdFailed(adError: AdError?) {
                    isRewardLoading = false
                    Log.w(TAG, "TopOn Rewarded Video load failed: ${adError?.fullErrorInfo}")
                }

                override fun onRewardedVideoAdPlayFailed(adError: AdError?, entity: ATAdInfo?) {
                    Log.w(TAG, "TopOn Rewarded Video play failed: ${adError?.fullErrorInfo}")
                    runOnMain {
                        val callback = consumeRewardCallback()
                        rewardEarnedForCurrentSession = false
                        isRewardLoading = false
                        safeLoadRewardVideo(force = false)
                        callback?.invoke()
                    }
                }

                override fun onRewardedVideoAdPlayStart(entity: ATAdInfo?) {
                    Log.d(TAG, "TopOn Rewarded Video playback started")
                    rewardEarnedForCurrentSession = false
                }

                override fun onRewardedVideoAdPlayEnd(entity: ATAdInfo?) {
                    Log.d(TAG, "TopOn Rewarded Video playback ended")
                }

                override fun onRewardedVideoAdClosed(entity: ATAdInfo?) {
                    Log.d(TAG, "TopOn Rewarded Video closed (rewardEarned=$rewardEarnedForCurrentSession)")
                    runOnMain {
                        val callback = consumeRewardCallback()
                        val earned = rewardEarnedForCurrentSession
                        val actionLabel = currentActionLabel
                        rewardEarnedForCurrentSession = false

                        // Reload untuk persiapan penggunaan berikutnya
                        safeLoadRewardVideo(force = true)

                        if (earned) {
                            callback?.invoke()
                        } else if (callback != null) {
                            val isEn = AppLanguageManager.getLanguage(appContext) == AppLanguage.ENGLISH
                            Toast.makeText(
                                appContext,
                                if (isEn) {
                                    "Watch the video ad until the end to $actionLabel."
                                } else {
                                    "Tonton video iklan hingga selesai untuk $actionLabel."
                                },
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }

                override fun onReward(entity: ATAdInfo?) {
                    Log.d(TAG, "TopOn Rewarded Video reward granted!")
                    rewardEarnedForCurrentSession = true
                }

                override fun onRewardedVideoAdPlayClicked(entity: ATAdInfo?) {
                    Log.d(TAG, "TopOn Rewarded Video clicked")
                }
            })
            rewardVideoAd = ad
            safeLoadRewardVideo(force = true)
        } catch (t: Throwable) {
            isRewardLoading = false
            Log.e(TAG, "Error setting up TopOn Rewarded Video", t)
        }
    }

    fun isRewardAdReady(): Boolean {
        return try {
            rewardVideoAd?.isAdReady() == true
        } catch (t: Throwable) {
            Log.w(TAG, "Error checking reward ad readiness", t)
            false
        }
    }

    /**
     * Mengambil jumlah klik tersimpan saat ini
     */
    fun getSavedClickCount(context: Context): Int {
        return try {
            getPrefs(context).getInt(KEY_CLICK_COUNTER, 0)
        } catch (_: Throwable) {
            0
        }
    }

    private fun Context.findActivity(): Activity? {
        var ctx: Context? = this
        while (ctx is android.content.ContextWrapper) {
            if (ctx is Activity) return ctx
            ctx = ctx.baseContext
        }
        return null
    }

    /**
     * Dipanggil setiap kali pengguna mengeklik navigasi/menu/kartu umum
     * (TIDAK dipanggil saat pengguna sedang mengisi form / menginput data).
     * Hitungan tersimpan secara persisten. Saat mencapai 15 kali, memicu iklan Interstitial
     * dan mereset hitungan kembali ke 0.
     */
    fun onUserActionClick(context: Context) {
        try {
            if (!isInitialized) {
                init(context)
            }
            val activity = context.findActivity()
            val prefs = getPrefs(context)
            val currentCount = prefs.getInt(KEY_CLICK_COUNTER, 0)
            val newCount = currentCount + 1

            Log.d(TAG, "User action click registered: $newCount / $CLICKS_THRESHOLD")

            if (newCount >= CLICKS_THRESHOLD) {
                // Reset hitungan ke 0
                prefs.edit().putInt(KEY_CLICK_COUNTER, 0).apply()

                val ad = interstitialAd
                val ready = try {
                    ad?.isAdReady() == true
                } catch (_: Throwable) {
                    false
                }

                if (isActivityUsable(activity) && ad != null && ready) {
                    Log.d(TAG, "Showing Interstitial Ad on ${CLICKS_THRESHOLD}th click")
                    runOnMain {
                        try {
                            if (isActivityUsable(activity)) {
                                ad.show(activity)
                            } else {
                                safeLoadInterstitial(force = false)
                            }
                        } catch (t: Throwable) {
                            Log.w(TAG, "Failed to show Interstitial Ad", t)
                            safeLoadInterstitial(force = false)
                        }
                    }
                } else {
                    Log.d(TAG, "Interstitial not ready yet on ${CLICKS_THRESHOLD}th click, reloading...")
                    safeLoadInterstitial(force = false)
                }
            } else {
                // Simpan hitungan terbaru
                prefs.edit().putInt(KEY_CLICK_COUNTER, newCount).apply()
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Error in onUserActionClick", t)
        }
    }

    /**
     * Menampilkan Iklan Reward untuk fitur Laporan Bulanan atau Unduh/Buka Laporan PDF.
     * Jika iklan siap, memutar video berhadiah dan memanggil [onProceed] tepat 1 kali setelah reward didapat.
     * Jika iklan belum siap/gagal dimuat, langsung menjalankan [onProceed] agar pengguna tidak terhambat.
     */
    fun showRewardAdForAction(
        context: Context,
        actionLabel: String = "mengunduh laporan",
        fallbackToast: String = "Memproses laporan...",
        onProceed: () -> Unit
    ) {
        val appContext = context.applicationContext
        val activity = context.findActivity()
        try {
            if (!isInitialized) {
                init(appContext)
            }
            val ad = rewardVideoAd
            val ready = try {
                ad?.isAdReady() == true
            } catch (_: Throwable) {
                false
            }

            if (isActivityUsable(activity) && ad != null && ready) {
                Log.d(TAG, "Showing Rewarded Video for: $actionLabel")
                runOnMain {
                    try {
                        if (!isActivityUsable(activity)) {
                            safeLoadRewardVideo(force = false)
                            Toast.makeText(appContext, fallbackToast, Toast.LENGTH_SHORT).show()
                            onProceed()
                            return@runOnMain
                        }
                        rewardEarnedForCurrentSession = false
                        currentActionLabel = actionLabel
                        currentRewardCallback = onProceed
                        ad.show(activity)
                    } catch (t: Throwable) {
                        Log.w(TAG, "Failed to show Rewarded Video, falling back to action", t)
                        val cb = consumeRewardCallback() ?: onProceed
                        rewardEarnedForCurrentSession = false
                        safeLoadRewardVideo(force = false)
                        Toast.makeText(appContext, fallbackToast, Toast.LENGTH_SHORT).show()
                        cb()
                    }
                }
            } else {
                Log.d(TAG, "Rewarded video not ready for $actionLabel, reloading and running fallback")
                safeLoadRewardVideo(force = false)
                runOnMain {
                    Toast.makeText(appContext, fallbackToast, Toast.LENGTH_SHORT).show()
                    onProceed()
                }
            }
        } catch (t: Throwable) {
            Log.w(TAG, "Unexpected error in showRewardAdForAction, running fallback", t)
            consumeRewardCallback()
            rewardEarnedForCurrentSession = false
            runOnMain {
                Toast.makeText(appContext, fallbackToast, Toast.LENGTH_SHORT).show()
                onProceed()
            }
        }
    }

    /**
     * Menampilkan Iklan Reward pada menu Laporan Bulanan (di halaman profil).
     */
    fun showRewardAdForMonthlyReport(
        context: Context,
        onProceedToReport: () -> Unit
    ) {
        val isEn = AppLanguageManager.getLanguage(context) == AppLanguage.ENGLISH
        showRewardAdForAction(
            context = context,
            actionLabel = if (isEn) "open Monthly Report" else "membuka Laporan Bulanan",
            fallbackToast = if (isEn) "Opening Monthly Report..." else "Membuka Laporan Bulanan...",
            onProceed = onProceedToReport
        )
    }

    /**
     * Menampilkan Iklan Reward sebelum membuat/mengunduh Laporan PDF.
     */
    fun showRewardAdForPdfReport(
        context: Context,
        onProceedToPdf: () -> Unit
    ) {
        val isEn = AppLanguageManager.getLanguage(context) == AppLanguage.ENGLISH
        showRewardAdForAction(
            context = context,
            actionLabel = if (isEn) "download PDF Report" else "mengunduh Laporan PDF",
            fallbackToast = if (isEn) "Preparing PDF Report..." else "Menyiapkan Laporan PDF...",
            onProceed = onProceedToPdf
        )
    }
}
