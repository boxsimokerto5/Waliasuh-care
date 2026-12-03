package com.example.data.remote.pocketbase

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.os.Build
import android.util.Log
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull
import okhttp3.Call
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.Locale
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicReference

data class PocketBaseRealtimeEvent(
    val collection: String,
    val action: String,
    val recordId: String = "",
    val localId: Long = 0L,
    val schoolId: String = ""
)

/**
 * Klien SSE Real-Time resmi PocketBase (/api/realtime).
 * Menerima event create/update/delete seketika (< 1 detik) tanpa polling atau jadwal berkala.
 */
class PocketBaseRealtimeClient(
    private val context: Context,
    private val scope: CoroutineScope,
    private val onConnectedCatchUp: () -> Unit,
    private val onEventReceived: (PocketBaseRealtimeEvent) -> Unit
) {
    private val _isConnected = MutableStateFlow(false)
    val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

    @Volatile
    private var activeSchoolId: String = "SRT1-KDR"

    @Volatile
    private var isSuperAdminSession: Boolean = false

    @Volatile
    private var isStarted: Boolean = false

    private var streamJob: Job? = null
    private val activeCallRef = AtomicReference<Call?>(null)
    private var networkCallback: ConnectivityManager.NetworkCallback? = null

    private val reconnectSignal = MutableSharedFlow<Unit>(
        replay = 0,
        extraBufferCapacity = 4,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )

    private val sseHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .connectTimeout(15, TimeUnit.SECONDS)
            .readTimeout(0, TimeUnit.MILLISECONDS) // Wajib 0 agar stream SSE tetap terbuka real-time
            .writeTimeout(15, TimeUnit.SECONDS)
            .retryOnConnectionFailure(true)
            .build()
    }

    fun updateSession(schoolId: String, isSuperAdmin: Boolean) {
        val clean = schoolId.trim().ifBlank { "SRT1-KDR" }
        val changed = !clean.equals(activeSchoolId, ignoreCase = true) || isSuperAdminSession != isSuperAdmin
        activeSchoolId = clean
        isSuperAdminSession = isSuperAdmin
        if (changed && isStarted) {
            if (_isConnected.value) {
                onConnectedCatchUp()
            } else {
                reconnectSignal.tryEmit(Unit)
            }
        }
    }

    fun start(schoolId: String, isSuperAdmin: Boolean) {
        activeSchoolId = schoolId.trim().ifBlank { "SRT1-KDR" }
        isSuperAdminSession = isSuperAdmin
        if (Build.FINGERPRINT.equals("robolectric", ignoreCase = true)) {
            return
        }
        if (isStarted && streamJob?.isActive == true) {
            updateSession(activeSchoolId, isSuperAdminSession)
            return
        }
        isStarted = true
        registerNetworkCallbackIfNeeded()
        streamJob?.cancel()
        streamJob = scope.launch(Dispatchers.IO) {
            var backoffMs = 1_500L
            while (isActive && isStarted) {
                val baseUrl = PocketBaseConfig.getBaseUrl(context)
                if (baseUrl.isBlank() || !baseUrl.startsWith("http")) {
                    _isConnected.value = false
                    withTimeoutOrNull(10_000L) {
                        reconnectSignal.first()
                    }
                    continue
                }

                val connectedCleanly = runCatching {
                    runSseSession(baseUrl)
                }.onFailure { err ->
                    if (err !is CancellationException) {
                        Log.w(TAG, "Realtime SSE disconnected: ${err.message}")
                    }
                }.getOrDefault(false)

                _isConnected.value = false
                if (!isActive || !isStarted) break

                backoffMs = if (connectedCleanly) 1_500L else (backoffMs * 2).coerceAtMost(15_000L)
                val wokenEarly = withTimeoutOrNull(backoffMs) {
                    reconnectSignal.first()
                    true
                } ?: false
                if (wokenEarly) {
                    backoffMs = 1_500L
                }
            }
        }
    }

    fun reconnectIfNeeded() {
        if (!isStarted) return
        if (_isConnected.value) {
            onConnectedCatchUp()
        } else {
            reconnectSignal.tryEmit(Unit)
        }
    }

    fun stop() {
        isStarted = false
        _isConnected.value = false
        runCatching { activeCallRef.getAndSet(null)?.cancel() }
        streamJob?.cancel()
        streamJob = null
        unregisterNetworkCallback()
    }

    private fun runSseSession(baseUrl: String): Boolean {
        val cleanBase = baseUrl.trimEnd('/')
        val request = Request.Builder()
            .url("$cleanBase/api/realtime")
            .header("Accept", "text/event-stream")
            .header("Cache-Control", "no-cache")
            .get()
            .build()

        val call = sseHttpClient.newCall(request)
        activeCallRef.set(call)
        var wasSubscribed = false

        call.execute().use { response ->
            if (!response.isSuccessful) {
                Log.w(TAG, "Realtime SSE HTTP ${response.code}")
                return false
            }
            val body = response.body ?: return false
            val source = body.source()

            var currentEvent = ""
            var currentId = ""
            val dataLines = mutableListOf<String>()

            fun flushEvent() {
                if (currentEvent.isBlank() && dataLines.isEmpty()) return
                val payload = dataLines.joinToString("\n").trim()
                val evtName = currentEvent.trim()
                val evtId = currentId.trim()
                currentEvent = ""
                currentId = ""
                dataLines.clear()

                if (evtName == "PB_CONNECT") {
                    val parsedClientId = runCatching {
                        if (payload.isNotBlank()) JSONObject(payload).optString("clientId", "") else ""
                    }.getOrDefault("").ifBlank { evtId }
                    if (parsedClientId.isNotBlank()) {
                        val subscribed = subscribeCollections(cleanBase, parsedClientId)
                        _isConnected.value = subscribed
                        if (subscribed) {
                            wasSubscribed = true
                            onConnectedCatchUp()
                        }
                    }
                    return
                }

                val parsed = parseSsePayload(evtName, payload) ?: return
                if (shouldProcessEventForSession(parsed, activeSchoolId, isSuperAdminSession)) {
                    onEventReceived(parsed)
                }
            }

            while (isStarted) {
                val line = source.readUtf8Line() ?: break
                when {
                    line.isEmpty() -> flushEvent()
                    line.startsWith(":") -> Unit // Keep-alive comment
                    line.startsWith("event:") -> currentEvent = line.removePrefix("event:").trim()
                    line.startsWith("id:") -> currentId = line.removePrefix("id:").trim()
                    line.startsWith("data:") -> dataLines.add(line.removePrefix("data:").trimStart())
                }
            }
        }
        activeCallRef.compareAndSet(call, null)
        return wasSubscribed
    }

    private fun subscribeCollections(cleanBase: String, clientId: String): Boolean {
        val subscriptions = JSONArray().apply {
            PocketBaseSchemaProvider.COLLECTIONS.forEach { schema ->
                put(schema.collectionName)
            }
        }
        val bodyJson = JSONObject().apply {
            put("clientId", clientId)
            put("subscriptions", subscriptions)
        }.toString()

        val req = Request.Builder()
            .url("$cleanBase/api/realtime")
            .post(bodyJson.toRequestBody("application/json; charset=utf-8".toMediaType()))
            .build()

        return runCatching {
            sseHttpClient.newCall(req).execute().use { resp ->
                if (!resp.isSuccessful) {
                    Log.w(TAG, "Realtime subscription HTTP ${resp.code}")
                }
                resp.isSuccessful
            }
        }.getOrDefault(false)
    }

    private fun registerNetworkCallbackIfNeeded() {
        if (networkCallback != null) return
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.N) return
        runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
                ?: return
            val cb = object : ConnectivityManager.NetworkCallback() {
                override fun onAvailable(network: Network) {
                    if (isStarted && !_isConnected.value) {
                        reconnectSignal.tryEmit(Unit)
                    }
                }
            }
            cm.registerDefaultNetworkCallback(cb)
            networkCallback = cb
        }
    }

    private fun unregisterNetworkCallback() {
        val cb = networkCallback ?: return
        networkCallback = null
        runCatching {
            val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            cm?.unregisterNetworkCallback(cb)
        }
    }

    companion object {
        private const val TAG = "PocketBaseRealtime"

        private val GLOBAL_SCHOOL_MARKERS = setOf(
            PbSchoolProfileDto.GLOBAL_DASHBOARD_LAYOUT_SCHOOL_ID,
            PbSchoolProfileDto.GLOBAL_DASHBOARD_BANNER_SCHOOL_ID,
            "GLOBAL_ALL",
            "ALL",
            "PUBLIC"
        )

        private val GLOBAL_COLLECTIONS = setOf(
            "school_registrations",
            "school_profiles",
            "dashboard_banners"
        )

        fun parseSsePayload(eventName: String, rawJson: String): PocketBaseRealtimeEvent? {
            val cleanCollection = eventName.trim().substringBefore('/').trim()
            if (cleanCollection.isBlank() || cleanCollection == "PB_CONNECT") return null
            if (rawJson.isBlank()) {
                return PocketBaseRealtimeEvent(collection = cleanCollection, action = "update")
            }
            return runCatching {
                val obj = JSONObject(rawJson)
                val action = obj.optString("action", "update")
                    .trim()
                    .lowercase(Locale.ROOT)
                    .ifBlank { "update" }
                val rec = obj.optJSONObject("record")
                val recordId = rec?.optString("id", "").orEmpty().trim()
                val localId = rec?.optLong("local_id", 0L) ?: 0L
                val schoolId = rec?.optString("school_id", "").orEmpty().trim()
                PocketBaseRealtimeEvent(
                    collection = cleanCollection,
                    action = action,
                    recordId = recordId,
                    localId = localId,
                    schoolId = schoolId
                )
            }.getOrNull() ?: PocketBaseRealtimeEvent(collection = cleanCollection, action = "update")
        }

        fun shouldProcessEventForSession(
            event: PocketBaseRealtimeEvent,
            activeSchoolId: String,
            isSuperAdmin: Boolean
        ): Boolean {
            if (isSuperAdmin) return true
            if (event.collection in GLOBAL_COLLECTIONS) return true
            val eventSchool = event.schoolId.trim()
            if (eventSchool.isBlank()) return true
            if (GLOBAL_SCHOOL_MARKERS.any { it.equals(eventSchool, ignoreCase = true) }) return true
            val targetSchool = activeSchoolId.trim()
            if (targetSchool.isBlank()) return true
            return eventSchool.equals(targetSchool, ignoreCase = true)
        }
    }
}
