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
        private fun optNonBlankString(obj: JSONObject, vararg keys: String): String {
            for (key in keys) {
                if (obj.isNull(key)) continue
                val value = obj.optString(key, "").trim()
                if (value.isNotBlank() && !value.equals("null", ignoreCase = true)) {
                    return value
                }
            }
            return ""
        }

        fun fromJson(obj: JSONObject): GameItem = GameItem(
            id = obj.getString("id"),
            title = obj.getString("title"),
            description = optNonBlankString(obj, "description"),
            url = obj.getString("url"),
            thumbnail = optNonBlankString(obj, "thumbnail", "thumb", "image", "icon", "cover"),
            category = optNonBlankString(obj, "category").ifBlank { "casual" },
            orientation = optNonBlankString(obj, "orientation").ifBlank { "portrait" },
            version = optNonBlankString(obj, "version").ifBlank { "1.0.0" },
            minAppVersion = obj.optInt("minAppVersion", 1),
            enabled = obj.optBoolean("enabled", true),
            featured = obj.optBoolean("featured", false),
            sortOrder = obj.optInt("sortOrder", 0),
        )
    }
}

data class ThumbnailProbeResult(
    val url: String,
    val httpCode: Int,
    val contentType: String,
    val summaryId: String,
    val summaryEn: String,
    val isImage: Boolean,
)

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
    private const val KEY_CUSTOM_URL = "custom_catalog_url"
    private const val KEY_RESOLVED_URL = "resolved_catalog_url"
    private const val KEY_LAST_HERO_FIRST_ID = "last_hero_first_game_id"
    private const val KEY_LAST_SHEET_FIRST_ID = "last_sheet_first_game_id"

    fun getLastFirstGameId(context: Context, isHeroStrip: Boolean): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = if (isHeroStrip) KEY_LAST_HERO_FIRST_ID else KEY_LAST_SHEET_FIRST_ID
        return prefs.getString(key, "").orEmpty()
    }

    fun saveLastFirstGameId(context: Context, isHeroStrip: Boolean, gameId: String) {
        if (gameId.isBlank()) return
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val key = if (isHeroStrip) KEY_LAST_HERO_FIRST_ID else KEY_LAST_SHEET_FIRST_ID
        prefs.edit().putString(key, gameId).apply()
    }

    /**
     * Shuffles games deterministically for a given visit seed so cards stay stable while browsing
     * or when background catalog fetch finishes, while rotating freshly on every reopen.
     * Featured games remain ahead of non-featured games, each shuffled within its group.
     */
    fun shuffleGamesForVisit(
        games: List<GameItem>,
        seed: Long,
        avoidFirstGameId: String = ""
    ): List<GameItem> {
        if (games.size <= 1) return games

        fun buildOrder(attemptSeed: Long): List<GameItem> {
            val rng = kotlin.random.Random(attemptSeed)
            val featured = games.filter { it.featured }.sortedBy { it.id }.shuffled(rng)
            val regular = games.filterNot { it.featured }.sortedBy { it.id }.shuffled(rng)
            return featured + regular
        }

        val firstGroupSize = games.count { it.featured }.takeIf { it > 0 } ?: games.size
        var candidate = buildOrder(seed)
        if (avoidFirstGameId.isNotBlank() && firstGroupSize > 1) {
            var attempt = 1
            while (candidate.firstOrNull()?.id == avoidFirstGameId && attempt <= 8) {
                candidate = buildOrder(seed + attempt * 7919L)
                attempt++
            }
        }
        return candidate
    }

    fun getConfiguredUrl(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(KEY_CUSTOM_URL, null)?.trim().orEmpty()
        return if (raw.isNotBlank()) normalizeCatalogUrl(raw) else CATALOG_URL
    }

    fun setConfiguredUrl(context: Context, rawUrl: String) {
        val clean = rawUrl.trim()
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (clean.isBlank()) {
            prefs.edit().remove(KEY_CUSTOM_URL).remove(KEY_RESOLVED_URL).apply()
        } else {
            prefs.edit()
                .putString(KEY_CUSTOM_URL, normalizeCatalogUrl(clean))
                .remove(KEY_RESOLVED_URL)
                .apply()
        }
    }

    fun normalizeCatalogUrl(raw: String): String {
        val trimmed = raw.trim()
        if (trimmed.isBlank()) return CATALOG_URL
        return when {
            trimmed.startsWith("https://", ignoreCase = true) -> trimmed
            trimmed.startsWith("http://", ignoreCase = true) -> "https://" + trimmed.removePrefix("http://").removePrefix("HTTP://")
            else -> "https://$trimmed"
        }
    }

    fun extractHost(urlString: String): String {
        return runCatching {
            val normalized = normalizeCatalogUrl(urlString)
            Uri.parse(normalized).host?.lowercase()?.trim().orEmpty()
        }.getOrDefault("")
    }

    fun getResolvedCatalogUrl(context: Context): String {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getString(KEY_RESOLVED_URL, null)?.takeIf { it.isNotBlank() }
            ?: getConfiguredUrl(context)
    }

    fun resolveUrl(baseUrl: String, pathOrUrl: String): String {
        val raw = pathOrUrl.trim()
        if (raw.isBlank()) return ""
        if (raw.startsWith("data:", ignoreCase = true)) return raw
        if (raw.startsWith("https://", ignoreCase = true) || raw.startsWith("http://", ignoreCase = true)) {
            return raw
        }
        val base = baseUrl.trim()
        if (base.isBlank()) return raw
        val normalizedBase = if (base.startsWith("http://", true) || base.startsWith("https://", true)) {
            base
        } else {
            "https://$base"
        }
        return runCatching {
            val pathPart = normalizedBase.substringAfter("://").substringAfter('/', "")
            val hasFileExt = pathPart.substringAfterLast('/').contains('.')
            val uriBase = if (normalizedBase.endsWith("/") || pathPart.isEmpty() || !hasFileExt) {
                java.net.URI("${normalizedBase.trimEnd('/')}/")
            } else {
                java.net.URI(normalizedBase)
            }
            uriBase.resolve(raw).toString()
        }.getOrElse {
            val cleanBase = normalizedBase.trimEnd('/')
            val cleanRaw = raw.removePrefix("./")
            if (cleanRaw.startsWith("/")) "$cleanBase$cleanRaw" else "$cleanBase/$cleanRaw"
        }
    }

    fun buildThumbnailCandidates(
        baseUrl: String,
        resolvedCatalogUrl: String,
        gameUrl: String,
        rawThumbnail: String
    ): List<String> {
        val raw = rawThumbnail.trim()
        if (raw.isBlank() || raw.equals("null", ignoreCase = true)) return emptyList()
        if (raw.startsWith("data:", ignoreCase = true)) return listOf(raw)

        val candidates = linkedSetOf<String>()

        fun addCandidate(url: String) {
            val clean = url.trim()
            if (clean.isBlank()) return
            if (clean.startsWith("http://", ignoreCase = true)) {
                candidates.add("https://" + clean.substringAfter("://"))
            }
            candidates.add(clean)
        }

        fun addExtensionFallbacks(primaryUrl: String) {
            val clean = primaryUrl.trim()
            val queryOrHashIdx = clean.indexOfFirst { it == '?' || it == '#' }
            val pathOnly = if (queryOrHashIdx >= 0) clean.substring(0, queryOrHashIdx) else clean
            val suffix = if (queryOrHashIdx >= 0) clean.substring(queryOrHashIdx) else ""
            val lowerPath = pathOnly.lowercase()
            val currentExt = listOf(".jpg", ".jpeg", ".png", ".webp", ".svg").firstOrNull { lowerPath.endsWith(it) }
                ?: return
            val stem = pathOnly.dropLast(currentExt.length)
            listOf(".png", ".webp", ".jpeg", ".jpg", ".svg")
                .filter { it != currentExt }
                .forEach { ext -> addCandidate("$stem$ext$suffix") }
        }

        if (raw.startsWith("https://", ignoreCase = true) || raw.startsWith("http://", ignoreCase = true)) {
            addCandidate(raw)
            addExtensionFallbacks(raw)
        } else {
            val resolvedGame = resolveUrl(baseUrl, gameUrl)
            // 1. Relative to baseUrl (e.g. https://host/base/thumb.png or /thumbs/...)
            if (baseUrl.isNotBlank()) {
                val fromBase = resolveUrl(baseUrl, raw)
                addCandidate(fromBase)
                addExtensionFallbacks(fromBase)
                val baseOrigin = extractOrigin(baseUrl)
                if (baseOrigin.isNotBlank()) {
                    addCandidate(resolveUrl(baseOrigin, raw))
                }
            }
            // 2. Relative to the game's own directory (common for HTML5 catalogs)
            if (resolvedGame.isNotBlank()) {
                val gameDir = if (resolvedGame.endsWith("/")) {
                    resolvedGame
                } else {
                    val lastSlash = resolvedGame.lastIndexOf('/')
                    val protoEnd = resolvedGame.indexOf("://") + 2
                    if (lastSlash > protoEnd) resolvedGame.substring(0, lastSlash + 1) else "$resolvedGame/"
                }
                addCandidate(resolveUrl(gameDir, raw))
                val gameOrigin = extractOrigin(resolvedGame)
                if (gameOrigin.isNotBlank()) {
                    addCandidate(resolveUrl(gameOrigin, raw))
                }
            }
            // 3. Relative to the resolved catalog JSON URL / origin
            if (resolvedCatalogUrl.isNotBlank()) {
                addCandidate(resolveUrl(resolvedCatalogUrl, raw))
                val catOrigin = extractOrigin(resolvedCatalogUrl)
                if (catOrigin.isNotBlank()) {
                    addCandidate(resolveUrl(catOrigin, raw))
                }
            }
        }

        return candidates.toList()
    }

    suspend fun probeThumbnailUrl(urlString: String): ThumbnailProbeResult = withContext(Dispatchers.IO) {
        val target = urlString.trim()
        if (target.isBlank()) {
            return@withContext ThumbnailProbeResult(
                url = target,
                httpCode = 0,
                contentType = "",
                summaryId = "URL thumbnail kosong di JSON katalog.",
                summaryEn = "Thumbnail URL is empty in catalog JSON.",
                isImage = false
            )
        }
        var conn: HttpURLConnection? = null
        try {
            conn = (URL(target).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 7_000
                readTimeout = 7_000
                instanceFollowRedirects = true
                setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14; Mobile) AppleWebKit/537.36 Chrome/126.0.0.0 Mobile Safari/537.36")
                setRequestProperty("Accept", "image/svg+xml,image/webp,image/avif,image/*,*/*;q=0.8")
                setRequestProperty("Range", "bytes=0-255")
            }
            val code = conn.responseCode
            val contentType = conn.contentType.orEmpty().substringBefore(';').trim().lowercase()
            val stream = if (code in 200..299) conn.inputStream else conn.errorStream
            val sampleBytes = ByteArray(256)
            val bytesRead = stream?.use { it.read(sampleBytes) } ?: 0
            val sampleText = if (bytesRead > 0) String(sampleBytes, 0, bytesRead, Charsets.UTF_8).trimStart('\uFEFF', ' ', '\r', '\n', '\t').lowercase() else ""
            val isHtml = contentType.contains("text/html") || sampleText.startsWith("<!doctype") || sampleText.startsWith("<html")
            val isJson = contentType.contains("application/json") || sampleText.startsWith("{")
            val isImageMagic = bytesRead >= 3 && (
                (sampleBytes[0] == 0xFF.toByte() && sampleBytes[1] == 0xD8.toByte()) || // JPEG
                (sampleBytes[0] == 0x89.toByte() && sampleBytes[1] == 0x50.toByte()) || // PNG
                (sampleText.startsWith("gif8")) ||
                (sampleText.startsWith("riff")) || // WebP
                (sampleText.startsWith("<svg") || sampleText.contains("<svg"))
            )
            val looksLikeImage = code in 200..299 && (contentType.startsWith("image/") || isImageMagic)

            when {
                looksLikeImage -> ThumbnailProbeResult(
                    url = target,
                    httpCode = code,
                    contentType = contentType.ifBlank { "image" },
                    summaryId = "File gambar valid terdeteksi (HTTP $code, ${contentType.ifBlank { "image" }}).",
                    summaryEn = "Valid image detected (HTTP $code, ${contentType.ifBlank { "image" }}).",
                    isImage = true
                )
                code == 404 -> ThumbnailProbeResult(
                    url = target,
                    httpCode = code,
                    contentType = contentType,
                    summaryId = "File thumbnail tidak ditemukan di server (HTTP 404).",
                    summaryEn = "Thumbnail file not found on server (HTTP 404).",
                    isImage = false
                )
                code == 403 -> ThumbnailProbeResult(
                    url = target,
                    httpCode = code,
                    contentType = contentType,
                    summaryId = "Akses thumbnail ditolak oleh server (HTTP 403).",
                    summaryEn = "Thumbnail access forbidden by server (HTTP 403).",
                    isImage = false
                )
                code in 200..299 && isHtml -> ThumbnailProbeResult(
                    url = target,
                    httpCode = code,
                    contentType = contentType.ifBlank { "text/html" },
                    summaryId = "Server mengembalikan halaman web (HTML), bukan file gambar.",
                    summaryEn = "Server returned an HTML page instead of an image file.",
                    isImage = false
                )
                code in 200..299 && isJson -> ThumbnailProbeResult(
                    url = target,
                    httpCode = code,
                    contentType = contentType.ifBlank { "application/json" },
                    summaryId = "Server mengembalikan data JSON, bukan file gambar.",
                    summaryEn = "Server returned JSON data instead of an image file.",
                    isImage = false
                )
                code in 200..299 && bytesRead <= 0 -> ThumbnailProbeResult(
                    url = target,
                    httpCode = code,
                    contentType = contentType,
                    summaryId = "Server merespons HTTP $code tetapi isi file kosong.",
                    summaryEn = "Server responded HTTP $code with an empty body.",
                    isImage = false
                )
                else -> ThumbnailProbeResult(
                    url = target,
                    httpCode = code,
                    contentType = contentType,
                    summaryId = "Gagal memuat gambar (HTTP $code${if (contentType.isNotBlank()) ", $contentType" else ""}).",
                    summaryEn = "Failed to load image (HTTP $code${if (contentType.isNotBlank()) ", $contentType" else ""}).",
                    isImage = false
                )
            }
        } catch (e: Exception) {
            ThumbnailProbeResult(
                url = target,
                httpCode = 0,
                contentType = "",
                summaryId = "Gagal terhubung ke URL gambar: ${e.javaClass.simpleName} ${e.message.orEmpty().take(80)}".trim(),
                summaryEn = "Could not reach image URL: ${e.javaClass.simpleName} ${e.message.orEmpty().take(80)}".trim(),
                isImage = false
            )
        } finally {
            conn?.disconnect()
        }
    }

    private fun extractOrigin(urlString: String): String {
        return runCatching {
            val normalized = normalizeCatalogUrl(urlString)
            val uri = Uri.parse(normalized)
            val host = uri.host.orEmpty()
            if (host.isBlank()) "" else "https://$host"
        }.getOrDefault("")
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
                val baseHost = extractHost(fallbackBaseUrl)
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
        return runCatching { CatalogParser.parse(stripBom(raw)) }.getOrNull()
    }

    fun getLastFetchedAt(context: Context): Long {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        return prefs.getLong(KEY_FETCHED_AT, 0L)
    }

    private fun stripBom(input: String): String {
        return input.trimStart('\uFEFF', ' ', '\t', '\r', '\n').trimEnd()
    }

    private fun looksLikeHtml(body: String): Boolean {
        val head = body.take(120).lowercase()
        return head.startsWith("<!doctype") || head.startsWith("<html") || head.contains("<head") || head.contains("<body")
    }

    private fun fetchRawBody(urlString: String): Pair<Int, String> {
        var currentUrl = urlString
        var redirects = 0
        while (redirects < 4) {
            val conn = (URL(currentUrl).openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = 9_000
                readTimeout = 10_000
                instanceFollowRedirects = true
                setRequestProperty("Accept", "application/json, text/plain, */*")
                setRequestProperty("User-Agent", "Mozilla/5.0 (Linux; Android 14) WaliAsuhCare/${com.example.BuildConfig.VERSION_NAME}")
                setRequestProperty("Cache-Control", "no-cache")
            }
            try {
                val code = conn.responseCode
                if (code in 300..399) {
                    val loc = conn.getHeaderField("Location").orEmpty()
                    if (loc.isBlank()) return code to ""
                    currentUrl = if (loc.startsWith("http", true)) loc else resolveUrl(currentUrl, loc)
                    redirects++
                    continue
                }
                val stream = if (code in 200..299) conn.inputStream else conn.errorStream
                val text = stream?.let { BufferedReader(InputStreamReader(it, Charsets.UTF_8)).use { r -> r.readText() } }.orEmpty()
                return code to text
            } finally {
                conn.disconnect()
            }
        }
        return 0 to ""
    }

    private fun extractJsonUrlsFromHtml(baseUrl: String, html: String): List<String> {
        val regex = Regex("""["'`]((?:https?://[^"'`\s]+|/[^"'`\s]+|[A-Za-z0-9._/-]+)\.json(?:\?[^"'`\s]*)?)["'`]""", RegexOption.IGNORE_CASE)
        return regex.findAll(html)
            .map { it.groupValues[1].trim() }
            .filter { it.isNotBlank() && !it.endsWith("manifest.json", ignoreCase = true) }
            .map { candidate -> resolveUrl(baseUrl, candidate) }
            .distinct()
            .take(5)
            .toList()
    }

    private fun tryParseCatalog(raw: String): GameCatalog? {
        val cleaned = stripBom(raw)
        if (!cleaned.startsWith("{")) return null
        return runCatching { CatalogParser.parse(cleaned) }.getOrNull()
    }

    private fun buildCandidateUrls(configuredUrl: String, cachedResolvedUrl: String?): List<String> {
        val normalized = normalizeCatalogUrl(configuredUrl).trimEnd('/')
        val uri = runCatching { Uri.parse(normalized) }.getOrNull()
        val hasPath = !uri?.path.isNullOrBlank() && uri?.path != "/"
        val origin = if (uri != null && !uri.host.isNullOrBlank()) {
            "${uri.scheme ?: "https"}://${uri.host}"
        } else {
            normalized
        }

        return buildList {
            if (!cachedResolvedUrl.isNullOrBlank()) add(cachedResolvedUrl)
            add(normalized)
            if (!hasPath) {
                add("$origin/catalog.json")
                add("$origin/games.json")
                add("$origin/index.json")
                add("$origin/api/catalog")
                add("$origin/api/games")
            } else if (!normalized.endsWith(".json", ignoreCase = true)) {
                add("$normalized/catalog.json")
                add("$normalized.json")
            }
        }.distinct()
    }

    suspend fun fetchCatalog(context: Context): Result<GameCatalog> = withContext(Dispatchers.IO) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val configuredUrl = getConfiguredUrl(context)
        val lastResolved = prefs.getString(KEY_RESOLVED_URL, null)
        val candidates = buildCandidateUrls(configuredUrl, lastResolved)

        var sawHtml = false
        var lastHttpCode = 0
        var lastError: String? = null
        val discoveredFromHtml = mutableListOf<String>()

        for (candidate in candidates) {
            try {
                val (code, body) = fetchRawBody(candidate)
                lastHttpCode = code
                if (code !in 200..299 || body.isBlank()) continue
                val parsed = tryParseCatalog(body)
                if (parsed != null) {
                    val cleaned = stripBom(body)
                    prefs.edit()
                        .putString(KEY_RAW_JSON, cleaned)
                        .putString(KEY_RESOLVED_URL, candidate)
                        .putLong(KEY_FETCHED_AT, System.currentTimeMillis())
                        .apply()
                    return@withContext Result.success(parsed)
                }
                if (looksLikeHtml(body)) {
                    sawHtml = true
                    discoveredFromHtml.addAll(extractJsonUrlsFromHtml(candidate, body))
                }
            } catch (e: Exception) {
                lastError = e.message
            }
        }

        // Try any .json URL referenced inside the HTML page
        for (discovered in discoveredFromHtml.distinct()) {
            if (discovered in candidates) continue
            try {
                val (code, body) = fetchRawBody(discovered)
                if (code !in 200..299 || body.isBlank()) continue
                val parsed = tryParseCatalog(body)
                if (parsed != null) {
                    val cleaned = stripBom(body)
                    prefs.edit()
                        .putString(KEY_RAW_JSON, cleaned)
                        .putString(KEY_RESOLVED_URL, discovered)
                        .putLong(KEY_FETCHED_AT, System.currentTimeMillis())
                        .apply()
                    return@withContext Result.success(parsed)
                }
            } catch (e: Exception) {
                lastError = e.message
            }
        }

        val friendlyMessage = when {
            sawHtml -> "Tautan yang dikirim membuka halaman web (HTML), bukan file data JSON katalog game. Anda bisa langsung membukanya lewat tombol \"Buka Halaman Web\" di bawah atau mengatur path file JSON-nya."
            lastHttpCode in 400..599 -> "Server katalog belum merespons data (HTTP $lastHttpCode). Coba lagi beberapa saat atau periksa URL JSON."
            !lastError.isNullOrBlank() -> "Koneksi ke server katalog gagal: $lastError"
            else -> "Data katalog JSON tidak ditemukan pada tautan tersebut."
        }
        Result.failure(IllegalStateException(friendlyMessage))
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
