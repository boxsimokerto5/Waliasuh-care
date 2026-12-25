package com.example.data.model

import android.content.Context
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

data class GameCatalog(
    val schemaVersion: Int,
    val updatedAt: String,
    val name: String,
    val baseUrl: String,
    val sdkUrl: String,
    val minAppVersion: Int,
    val allowedDomains: List<String>,
    val games: List<GameItem>,
)

data class GameItem(
    val id: String,
    val title: String,
    val description: String,
    val url: String,
    val thumbnail: String,
    val category: String,
    val orientation: String,
    val version: String,
    val minAppVersion: Int,
    val enabled: Boolean,
    val featured: Boolean,
    val sortOrder: Int,
) {
    companion object {
        fun fromJson(obj: JSONObject): GameItem = GameItem(
            id = obj.getString("id"),
            title = obj.getString("title"),
            description = obj.optString("description", ""),
            url = obj.getString("url"),
            thumbnail = obj.optString("thumbnail", ""),
            category = obj.optString("category", "casual"),
            orientation = obj.optString("orientation", "portrait"),
            version = obj.optString("version", "1.0.0"),
            minAppVersion = obj.optInt("minAppVersion", 1),
            enabled = obj.optBoolean("enabled", true),
            featured = obj.optBoolean("featured", false),
            sortOrder = obj.optInt("sortOrder", 0),
        )
    }
}

object CatalogParser {
    fun parse(rawJson: String): GameCatalog {
        val root = JSONObject(rawJson)
        val domainsArr = root.optJSONArray("allowedDomains")
        val domains = buildList {
            if (domainsArr != null) {
                for (i in 0 until domainsArr.length()) {
                    val domain = domainsArr.optString(i, "").trim().lowercase()
                    if (domain.isNotBlank()) add(domain)
                }
            }
        }
        val gamesArr = root.getJSONArray("games")
        val games = buildList {
            for (i in 0 until gamesArr.length()) {
                val obj = gamesArr.optJSONObject(i) ?: continue
                if (obj.optString("id").isNotBlank() && obj.optString("url").isNotBlank()) {
                    add(GameItem.fromJson(obj))
                }
            }
        }.sortedBy { it.sortOrder }

        return GameCatalog(
            schemaVersion = root.optInt("schemaVersion", 1),
            updatedAt = root.optString("updatedAt", ""),
            name = root.optString("name", "Katalog Hiburan"),
            baseUrl = root.optString("baseUrl", ""),
            sdkUrl = root.optString("sdkUrl", ""),
            minAppVersion = root.optInt("minAppVersion", 1),
            allowedDomains = domains,
            games = games,
        )
    }
}

object HiburanCatalogRepository {
    const val CATALOG_URL = "https://catalogjson.eccko-w9.workers.dev"
    private const val PREFS_NAME = "hiburan_catalog_prefs"
    private const val KEY_RAW_JSON = "cached_catalog_json"
    private const val KEY_FETCHED_AT = "cached_catalog_fetched_at"

    fun resolveUrl(baseUrl: String, pathOrUrl: String): String {
        val raw = pathOrUrl.trim()
        if (raw.isBlank()) return ""
        if (raw.startsWith("https://", ignoreCase = true) || raw.startsWith("http://", ignoreCase = true)) {
            return raw
        }
        val base = baseUrl.trim().trimEnd('/')
        if (base.isBlank()) return raw
        val normalizedBase = if (base.startsWith("http://", true) || base.startsWith("https://", true)) {
            base
        } else {
            "https://$base"
        }
        return if (raw.startsWith("/")) "$normalizedBase$raw" else "$normalizedBase/$raw"
    }

    fun isUrlAllowed(urlString: String, allowedDomains: List<String>, fallbackBaseUrl: String = ""): Boolean {
        val uri = runCatching { Uri.parse(urlString.trim()) }.getOrNull() ?: return false
        val scheme = uri.scheme?.lowercase().orEmpty()
        if (scheme != "https") return false
        val host = uri.host?.lowercase()?.trim().orEmpty()
        if (host.isBlank()) return false

        val effectiveDomains = buildSet {
            allowedDomains.forEach { d ->
                val clean = d.trim().lowercase()
                    .removePrefix("https://")
                    .removePrefix("http://")
                    .substringBefore('/')
                    .substringBefore(':')
                if (clean.isNotBlank()) add(clean)
            }
            if (isEmpty() && fallbackBaseUrl.isNotBlank()) {
                val baseHost = runCatching {
                    val normalized = if (fallbackBaseUrl.startsWith("http", true)) fallbackBaseUrl else "https://$fallbackBaseUrl"
                    Uri.parse(normalized).host?.lowercase()?.trim().orEmpty()
                }.getOrDefault("")
                if (baseHost.isNotBlank()) add(baseHost)
            }
        }
        if (effectiveDomains.isEmpty()) return false
        return effectiveDomains.any { allowed ->
            host == allowed || host.endsWith(".$allowed")
        }
    }

    fun getCurrentAppVersionCode(context: Context): Int {
        return runCatching {
            val pkgInfo = context.packageManager.getPackageInfo(context.packageName, 0)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                pkgInfo.longVersionCode.toInt()
            } else {
                @Suppress("DEPRECATION")
                pkgInfo.versionCode
            }
        }.getOrDefault(1)
    }

    fun loadCachedCatalog(context: Context): GameCatalog? {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_RAW_JSON, null)?.takeIf { it.isNotBlank() } ?: return null
        return runCatching { CatalogParser.parse(raw) }.getOrNull()
    }

    fun getLastFetchedAt(context: Context): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getLong(KEY_FETCHED_AT, 0L)
    }

    suspend fun fetchCatalog(context: Context): Result<GameCatalog> = withContext(Dispatchers.IO) {
        runCatching {
            var currentUrl = CATALOG_URL
            var redirects = 0
            var rawJson = ""
            while (redirects < 4) {
                val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 10_000
                    readTimeout = 12_000
                    instanceFollowRedirects = true
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("User-Agent", "WaliAsuhCare/Android")
                }
                try {
                    val code = conn.responseCode
                    if (code in 300..399) {
                        val loc = conn.getHeaderField("Location").orEmpty()
                        if (loc.isBlank()) error("Redirect tanpa tujuan (HTTP $code)")
                        currentUrl = if (loc.startsWith("http", true)) loc else resolveUrl(currentUrl, loc)
                        redirects++
                        continue
                    }
                    if (code !in 200..299) {
                        error("Gagal memuat katalog (HTTP $code)")
                    }
                    rawJson = BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
                    break
                } finally {
                    conn.disconnect()
                }
            }
            if (rawJson.isBlank()) error("Respons katalog kosong")
            val parsed = CatalogParser.parse(rawJson)
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .edit()
                .putString(KEY_RAW_JSON, rawJson)
                .putLong(KEY_FETCHED_AT, System.currentTimeMillis())
                .apply()
            parsed
        }
    }

    fun categoryLabel(raw: String, isEn: Boolean): String {
        return when (raw.trim().lowercase()) {
            "all" -> if (isEn) "All" else "Semua"
            "casual" -> if (isEn) "Casual" else "Santai"
            "puzzle" -> "Puzzle"
            "arcade" -> "Arcade"
            "action" -> if (isEn) "Action" else "Aksi"
            "racing" -> if (isEn) "Racing" else "Balap"
            "sports" -> if (isEn) "Sports" else "Olahraga"
            "board" -> if (isEn) "Board" else "Papan"
            "card" -> if (isEn) "Card" else "Kartu"
            "quiz", "trivia" -> if (isEn) "Quiz" else "Kuis"
            "education", "edu" -> if (isEn) "Education" else "Edukasi"
            "strategy" -> if (isEn) "Strategy" else "Strategi"
            "word" -> if (isEn) "Word" else "Kata"
            "kids" -> if (isEn) "Kids" else "Anak"
            else -> raw.trim().replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
                .ifBlank { if (isEn) "Casual" else "Santai" }
        }
    }
}
