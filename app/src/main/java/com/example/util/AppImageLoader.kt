package com.example.util

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.os.Build
import android.util.Log
import coil.ImageLoader
import coil.decode.GifDecoder
import coil.decode.ImageDecoderDecoder
import coil.decode.SvgDecoder
import coil.disk.DiskCache
import coil.memory.MemoryCache
import com.example.data.model.DashboardBannerItem
import com.example.data.remote.pocketbase.PocketBaseConfig
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.Response
import java.io.File
import java.io.IOException
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicBoolean

/**
 * Single process-wide Coil ImageLoader shared across the entire app.
 *
 * Fixes:
 * 1. Prevents multiple ImageLoader instances from fighting over the same DiskLruCache directory.
 * 2. Isolates disk cache in a fresh `image_cache_v2` folder and cleans up the legacy contended folder once.
 * 3. Transparently falls back from Cloudflare R2 CDN URLs to PocketBase `/api/files/...` on 403/404/429/5xx or IO error.
 * 4. Sends a clean Android User-Agent and retries once on transient failures.
 * 5. Publishes [retryEpoch] on app resume / network recovery so failed image frames automatically reload.
 */
object AppImageLoader {
    private const val TAG = "AppImageLoader"
    private const val DISK_CACHE_DIR_V2 = "image_cache_v2"
    private const val LEGACY_DISK_CACHE_DIR = "image_cache"
    private const val DISK_CACHE_MAX_BYTES = 80L * 1024L * 1024L // 80 MB
    private const val DEFAULT_ANDROID_UA =
        "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 (KHTML, like Gecko) Chrome/126.0.0.0 Mobile Safari/537.36"

    @Volatile
    private var instance: ImageLoader? = null

    private val networkCallbackRegistered = AtomicBoolean(false)
    private val legacyCacheCleaned = AtomicBoolean(false)

    private val _retryEpoch = MutableStateFlow(0)
    val retryEpoch: StateFlow<Int> = _retryEpoch.asStateFlow()

    fun notifyRetryNeeded() {
        _retryEpoch.value = _retryEpoch.value + 1
    }

    fun get(context: Context): ImageLoader {
        val appContext = context.applicationContext ?: context
        instance?.let { return it }
        return synchronized(this) {
            instance ?: buildImageLoader(appContext).also {
                instance = it
                cleanupLegacyCacheOnce(appContext)
            }
        }
    }

    fun registerNetworkCallback(context: Context) {
        if (!networkCallbackRegistered.compareAndSet(false, true)) return
        val appContext = context.applicationContext ?: context
        runCatching {
            val cm = appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return
            val request = NetworkRequest.Builder()
                .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                .build()
            cm.registerNetworkCallback(
                request,
                object : ConnectivityManager.NetworkCallback() {
                    override fun onAvailable(network: Network) {
                        notifyRetryNeeded()
                    }
                }
            )
        }.onFailure {
            networkCallbackRegistered.set(false)
            Log.w(TAG, "Unable to register image retry network callback", it)
        }
    }

    private fun cleanupLegacyCacheOnce(appContext: Context) {
        if (!legacyCacheCleaned.compareAndSet(false, true)) return
        Thread {
            runCatching {
                val legacyDir = File(appContext.cacheDir, LEGACY_DISK_CACHE_DIR)
                if (legacyDir.exists()) {
                    legacyDir.deleteRecursively()
                }
            }
        }.apply {
            isDaemon = true
            name = "coil-legacy-cache-cleanup"
            start()
        }
    }

    private fun buildImageLoader(appContext: Context): ImageLoader {
        val okHttpClient = OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(25, TimeUnit.SECONDS)
            .writeTimeout(15, TimeUnit.SECONDS)
            .callTimeout(35, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .addInterceptor(UserAgentInterceptor())
            .addInterceptor(R2FallbackAndRetryInterceptor(appContext))
            .build()

        return ImageLoader.Builder(appContext)
            .okHttpClient(okHttpClient)
            .memoryCache {
                MemoryCache.Builder(appContext)
                    .maxSizePercent(0.25)
                    .strongReferencesEnabled(true)
                    .build()
            }
            .diskCache {
                DiskCache.Builder()
                    .directory(File(appContext.cacheDir, DISK_CACHE_DIR_V2))
                    .maxSizeBytes(DISK_CACHE_MAX_BYTES)
                    .build()
            }
            .components {
                add(SvgDecoder.Factory())
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                    add(ImageDecoderDecoder.Factory())
                } else {
                    add(GifDecoder.Factory())
                }
            }
            .respectCacheHeaders(false)
            .crossfade(true)
            .build()
    }

    private class UserAgentInterceptor : Interceptor {
        override fun intercept(chain: Interceptor.Chain): Response {
            val req = chain.request()
            val updated = if (req.header("User-Agent").isNullOrBlank()) {
                req.newBuilder()
                    .header("User-Agent", DEFAULT_ANDROID_UA)
                    .header("Accept", "image/svg+xml,image/webp,image/avif,image/apng,image/*,*/*;q=0.8")
                    .build()
            } else {
                req
            }
            return chain.proceed(updated)
        }
    }

    private class R2FallbackAndRetryInterceptor(
        private val appContext: Context
    ) : Interceptor {
        private val r2Host = DashboardBannerItem.R2_CDN_BASE_URL.toHttpUrlOrNull()?.host.orEmpty()

        override fun intercept(chain: Interceptor.Chain): Response {
            val original = chain.request()
            val isR2Url = r2Host.isNotBlank() && original.url.host.equals(r2Host, ignoreCase = true)

            val firstResponse: Response? = try {
                chain.proceed(original)
            } catch (io: IOException) {
                if (isR2Url) {
                    val fallbackUrl = buildPocketBaseFallbackUrl(original.url.encodedPath)
                    if (fallbackUrl != null) {
                        val fallbackReq = original.newBuilder().url(fallbackUrl).build()
                        return chain.proceed(fallbackReq)
                    }
                }
                // One quick retry on transient IO error
                return chain.proceed(original)
            }

            if (firstResponse != null) {
                if (firstResponse.isSuccessful) return firstResponse

                val code = firstResponse.code
                val shouldFallback = isR2Url && (code == 403 || code == 404 || code == 429 || code in 500..599)
                if (shouldFallback) {
                    val fallbackUrl = buildPocketBaseFallbackUrl(original.url.encodedPath)
                    if (fallbackUrl != null) {
                        firstResponse.close()
                        val fallbackReq = original.newBuilder().url(fallbackUrl).build()
                        return chain.proceed(fallbackReq)
                    }
                }

                val shouldTransientRetry = code == 429 || code == 502 || code == 503 || code == 504
                if (shouldTransientRetry) {
                    firstResponse.close()
                    return chain.proceed(original)
                }

                return firstResponse
            }

            return chain.proceed(original)
        }

        private fun buildPocketBaseFallbackUrl(encodedPath: String): okhttp3.HttpUrl? {
            val segments = encodedPath.trimStart('/').split('/').filter { it.isNotBlank() }
            if (segments.size < 3) return null
            val col = segments[0]
            val rec = segments[1]
            val file = segments.drop(2).joinToString("/")
            val pbBase = PocketBaseConfig.getBaseUrl(appContext)
                .ifBlank { DashboardBannerItem.DEFAULT_POCKETBASE_BASE_URL }
                .trimEnd('/')
            return "$pbBase/api/files/$col/$rec/$file".toHttpUrlOrNull()
        }
    }
}
