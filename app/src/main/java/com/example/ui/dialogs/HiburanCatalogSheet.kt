package com.example.ui.dialogs

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StayCurrentLandscape
import androidx.compose.material.icons.filled.StayCurrentPortrait
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import android.util.Base64
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.CachePolicy
import coil.request.ImageRequest
import com.example.data.model.GameCatalog
import com.example.data.model.GameItem
import com.example.data.model.HiburanCatalogRepository
import com.example.data.model.ThumbnailProbeResult
import com.example.ui.screens.GamePlayerActivity
import com.example.util.AppImageLoader
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.AppLanguageManager
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HiburanCatalogSheet(
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isEn = AppLanguageManager.getLanguage(context) == AppLanguage.ENGLISH
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val currentVersionCode = remember { HiburanCatalogRepository.getCurrentAppVersionCode(context) }

    var catalog by remember { mutableStateOf<GameCatalog?>(HiburanCatalogRepository.loadCachedCatalog(context)) }
    var isLoading by remember { mutableStateOf(catalog == null) }
    var isRefreshing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("all") }
    var configuredUrl by remember { mutableStateOf(HiburanCatalogRepository.getConfiguredUrl(context)) }
    var showUrlDialog by remember { mutableStateOf(false) }
    var refreshNonce by remember { mutableIntStateOf(0) }
    var failedThumbUrl by remember { mutableStateOf<String?>(null) }
    var failedThumbProbe by remember { mutableStateOf<ThumbnailProbeResult?>(null) }
    var showThumbDiagDialog by remember { mutableStateOf(false) }

    LaunchedEffect(failedThumbUrl, refreshNonce) {
        val urlToProbe = failedThumbUrl
        if (urlToProbe.isNullOrBlank()) {
            failedThumbProbe = null
            return@LaunchedEffect
        }
        failedThumbProbe = HiburanCatalogRepository.probeThumbnailUrl(urlToProbe)
    }

    fun openCatalogWebFallback() {
        val target = HiburanCatalogRepository.normalizeCatalogUrl(configuredUrl)
        val host = HiburanCatalogRepository.extractHost(target)
        val domains = buildList {
            if (host.isNotBlank()) add(host)
            val rootParts = host.split('.')
            if (rootParts.size >= 3) {
                add(rootParts.takeLast(3).joinToString("."))
            }
        }
        GamePlayerActivity.launch(
            context = context,
            title = if (isEn) "Game Catalog" else "Katalog Game",
            url = target,
            baseUrl = target,
            orientation = "auto",
            allowedDomains = domains
        )
    }

    fun refreshCatalog(showInlineSpinner: Boolean = true, bumpThumbnailRetry: Boolean = false) {
        scope.launch {
            if (showInlineSpinner && catalog == null) isLoading = true else isRefreshing = true
            errorMessage = null
            if (bumpThumbnailRetry) {
                failedThumbUrl = null
                failedThumbProbe = null
                refreshNonce++
            }
            HiburanCatalogRepository.fetchCatalog(context)
                .onSuccess { fetched ->
                    catalog = fetched
                    errorMessage = null
                }
                .onFailure { err ->
                    errorMessage = err.message ?: if (isEn) "Unable to load catalog." else "Gagal memuat katalog game."
                }
            isLoading = false
            isRefreshing = false
        }
    }

    LaunchedEffect(Unit) {
        refreshCatalog(showInlineSpinner = catalog == null)
    }

    fun openGame(item: GameItem) {
        val cat = catalog ?: return
        if (item.minAppVersion > currentVersionCode) {
            Toast.makeText(
                context,
                if (isEn) "Please update the app to play this game."
                else "Perbarui aplikasi terlebih dahulu untuk memainkan game ini.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        val resolvedUrl = HiburanCatalogRepository.resolveUrl(cat.baseUrl, item.url)
        val allowed = HiburanCatalogRepository.isUrlAllowed(
            urlString = resolvedUrl,
            allowedDomains = cat.allowedDomains,
            fallbackBaseUrl = cat.baseUrl
        )
        if (!allowed) {
            Toast.makeText(
                context,
                if (isEn) "Game URL is outside the catalog's authorized domain."
                else "Alamat game tidak berada dalam domain resmi katalog.",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        GamePlayerActivity.launch(
            context = context,
            title = item.title,
            url = resolvedUrl,
            baseUrl = cat.baseUrl,
            orientation = item.orientation,
            allowedDomains = cat.allowedDomains
        )
    }

    val enabledGames = remember(catalog) {
        catalog?.games.orEmpty()
            .filter { it.enabled }
            .sortedBy { it.sortOrder }
    }

    val categories = remember(enabledGames) {
        buildList {
            add("all")
            enabledGames
                .map { it.category.trim().lowercase().ifBlank { "casual" } }
                .distinct()
                .forEach { add(it) }
        }
    }

    val filteredGames = remember(enabledGames, searchQuery, selectedCategory) {
        val q = searchQuery.trim().lowercase()
        enabledGames.filter { game ->
            val catKey = game.category.trim().lowercase().ifBlank { "casual" }
            val matchCategory = selectedCategory == "all" || catKey == selectedCategory
            val matchQuery = q.isBlank() ||
                game.title.lowercase().contains(q) ||
                game.description.lowercase().contains(q) ||
                catKey.contains(q)
            matchCategory && matchQuery
        }
    }

    val featuredGames = remember(enabledGames) {
        enabledGames.filter { it.featured }
    }

    val showFeaturedStrip = selectedCategory == "all" && searchQuery.isBlank() && featuredGames.isNotEmpty()
    val gameRows = remember(filteredGames) { filteredGames.chunked(2) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        containerColor = MaterialTheme.colorScheme.background,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.94f)
                .navigationBarsPadding()
        ) {
            // Lavender-to-Teal Header Banner
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF5B21B6), Color(0xFF7C3AED), Color(0xFF0D9488))
                        )
                    )
                    .padding(horizontal = 16.dp, vertical = 14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = Color.White.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.35f)),
                        modifier = Modifier.size(46.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.SportsEsports,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEn) "Entertainment" else "Hiburan",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val subtitle = buildString {
                            append(catalog?.name?.ifBlank { null } ?: if (isEn) "Game Catalog" else "Katalog Game")
                            if (enabledGames.isNotEmpty()) {
                                append(" • ${enabledGames.size} Game")
                            }
                        }
                        Text(
                            text = subtitle,
                            color = Color.White.copy(alpha = 0.88f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = { showUrlDialog = true },
                        modifier = Modifier.testTag("btn_hiburan_url_settings")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Link,
                            contentDescription = if (isEn) "Catalog URL" else "Atur URL katalog",
                            tint = Color.White
                        )
                    }
                    IconButton(
                        onClick = { refreshCatalog(showInlineSpinner = false, bumpThumbnailRetry = true) },
                        enabled = !isRefreshing,
                        modifier = Modifier.testTag("btn_refresh_hiburan")
                    ) {
                        if (isRefreshing) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(20.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = if (isEn) "Refresh catalog" else "Muat ulang katalog",
                                tint = Color.White
                            )
                        }
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("btn_close_hiburan")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = if (isEn) "Close" else "Tutup",
                            tint = Color.White
                        )
                    }
                }
            }

            // Search + Category Filter Strip
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(top = 12.dp, bottom = 8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    placeholder = {
                        Text(
                            text = if (isEn) "Search games..." else "Cari game...",
                            fontSize = 13.sp
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    trailingIcon = {
                        if (searchQuery.isNotBlank()) {
                            IconButton(onClick = { searchQuery = "" }) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = if (isEn) "Clear search" else "Hapus pencarian",
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color(0xFF7C3AED),
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                        .testTag("input_search_hiburan")
                )

                if (categories.size > 1) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState())
                            .padding(horizontal = 14.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        categories.forEach { catKey ->
                            val selected = selectedCategory == catKey
                            FilterChip(
                                selected = selected,
                                onClick = { selectedCategory = catKey },
                                label = {
                                    Text(
                                        text = HiburanCatalogRepository.categoryLabel(catKey, isEn),
                                        fontSize = 12.sp,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                    )
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Color(0xFFEDE9FE),
                                    selectedLabelColor = Color(0xFF5B21B6)
                                ),
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selected,
                                    borderColor = MaterialTheme.colorScheme.outlineVariant,
                                    selectedBorderColor = Color(0xFF7C3AED)
                                )
                            )
                        }
                    }
                }
            }

            // Inline warning banner if offline refresh failed while showing cache
            if (errorMessage != null && catalog != null) {
                Surface(
                    color = Color(0xFFFEF3C7),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, Color(0xFFFCD34D))
                ) {
                    Text(
                        text = if (isEn) "Showing saved catalog. Pull/tap refresh when online."
                        else "Menampilkan katalog tersimpan. Ketuk muat ulang saat internet aktif.",
                        fontSize = 11.5.sp,
                        color = Color(0xFF92400E),
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            // Body Content
            when {
                isLoading && catalog == null -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            CircularProgressIndicator(color = Color(0xFF7C3AED))
                            Text(
                                text = if (isEn) "Loading game catalog..." else "Memuat katalog game...",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                errorMessage != null && catalog == null -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFEDE9FE),
                                modifier = Modifier.size(68.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.WifiOff,
                                        contentDescription = null,
                                        tint = Color(0xFF6D28D9),
                                        modifier = Modifier.size(32.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (isEn) "Catalog Unavailable" else "Katalog Belum Dapat Dimuat",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = errorMessage.orEmpty(),
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Button(
                                    onClick = { refreshCatalog(showInlineSpinner = true) },
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("btn_retry_hiburan_catalog")
                                ) {
                                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isEn) "Try Again" else "Coba Lagi")
                                }
                                OutlinedButton(
                                    onClick = { openCatalogWebFallback() },
                                    border = BorderStroke(1.dp, Color(0xFF7C3AED)),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("btn_open_hiburan_web")
                                ) {
                                    Icon(
                                        Icons.Default.OpenInBrowser,
                                        contentDescription = null,
                                        tint = Color(0xFF6D28D9),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isEn) "Open Web" else "Buka Web",
                                        color = Color(0xFF6D28D9)
                                    )
                                }
                            }
                            TextButton(
                                onClick = { showUrlDialog = true },
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("btn_edit_hiburan_url")
                            ) {
                                Icon(Icons.Default.Link, contentDescription = null, tint = Color(0xFF6D28D9), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isEn) "Set JSON Catalog URL" else "Atur URL JSON Katalog",
                                    color = Color(0xFF6D28D9),
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                filteredGames.isEmpty() -> {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.SportsEsports,
                                contentDescription = null,
                                tint = Color(0xFF7C3AED).copy(alpha = 0.6f),
                                modifier = Modifier.size(52.dp)
                            )
                            Text(
                                text = if (isEn) "No matching games" else "Tidak ada game yang cocok",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isEn) "Try another keyword or category."
                                else "Coba kata kunci atau kategori lain.",
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                else -> {
                    val baseUrl = catalog?.baseUrl.orEmpty()
                    val resolvedCatalogUrl = remember(catalog) {
                        HiburanCatalogRepository.getResolvedCatalogUrl(context)
                    }
                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .testTag("list_hiburan_games"),
                        contentPadding = PaddingValues(top = 12.dp, bottom = 24.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        if (showFeaturedStrip) {
                            item(key = "featured_header") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Star,
                                        contentDescription = null,
                                        tint = Color(0xFFD97706),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (isEn) "Featured Games" else "Game Unggulan",
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            item(key = "featured_strip") {
                                LazyRow(
                                    contentPadding = PaddingValues(horizontal = 14.dp),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    items(featuredGames, key = { "feat_${it.id}" }) { game ->
                                        FeaturedGameCard(
                                            game = game,
                                            baseUrl = baseUrl,
                                            resolvedCatalogUrl = resolvedCatalogUrl,
                                            refreshNonce = refreshNonce,
                                            isEn = isEn,
                                            onThumbnailFailed = { url ->
                                                if (failedThumbUrl == null) failedThumbUrl = url
                                            },
                                            onThumbnailLoaded = {
                                                // If at least one thumbnail loads, clear global error hint if matching
                                                val primary = HiburanCatalogRepository.buildThumbnailCandidates(baseUrl, resolvedCatalogUrl, game.url, game.thumbnail).firstOrNull()
                                                if (primary != null && primary == failedThumbUrl) {
                                                    failedThumbUrl = null
                                                    failedThumbProbe = null
                                                }
                                            },
                                            onPlay = { openGame(game) }
                                        )
                                    }
                                }
                            }
                        }

                        item(key = "all_games_header") {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = if (selectedCategory == "all") {
                                            if (isEn) "All Games (${filteredGames.size})" else "Semua Game (${filteredGames.size})"
                                        } else {
                                            "${HiburanCatalogRepository.categoryLabel(selectedCategory, isEn)} (${filteredGames.size})"
                                        },
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                if (failedThumbUrl != null) {
                                    val probe = failedThumbProbe
                                    val statusText = when {
                                        probe == null -> if (isEn) "Checking thumbnail status..." else "Memeriksa penyebab thumbnail..."
                                        isEn -> probe.summaryEn
                                        else -> probe.summaryId
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = Color(0xFFFFFBEB),
                                        border = BorderStroke(1.dp, Color(0xFFFCD34D)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { showThumbDiagDialog = true }
                                            .testTag("banner_hiburan_thumb_diag")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Info,
                                                contentDescription = null,
                                                tint = Color(0xFFB45309),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = statusText,
                                                fontSize = 11.sp,
                                                color = Color(0xFF92400E),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Text(
                                                text = if (isEn) "Detail" else "Detail",
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFFB45309)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        items(gameRows, key = { row -> row.joinToString("_") { it.id } }) { pair ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { game ->
                                    GameCatalogGridCard(
                                        game = game,
                                        baseUrl = baseUrl,
                                        resolvedCatalogUrl = resolvedCatalogUrl,
                                        refreshNonce = refreshNonce,
                                        isEn = isEn,
                                        onThumbnailFailed = { url ->
                                            if (failedThumbUrl == null) failedThumbUrl = url
                                        },
                                        onThumbnailLoaded = {
                                            val primary = HiburanCatalogRepository.buildThumbnailCandidates(baseUrl, resolvedCatalogUrl, game.url, game.thumbnail).firstOrNull()
                                            if (primary != null && primary == failedThumbUrl) {
                                                failedThumbUrl = null
                                                failedThumbProbe = null
                                            }
                                        },
                                        onPlay = { openGame(game) },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showUrlDialog) {
        var draftUrl by remember(configuredUrl) { mutableStateOf(configuredUrl) }
        AlertDialog(
            onDismissRequest = { showUrlDialog = false },
            title = {
                Text(
                    text = if (isEn) "Catalog JSON URL" else "URL JSON Katalog Game",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isEn) "Enter the direct HTTPS link to the game catalog JSON file (for example .../catalog.json)."
                        else "Masukkan tautan HTTPS langsung menuju file JSON katalog game (contoh: .../catalog.json).",
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = draftUrl,
                        onValueChange = { draftUrl = it },
                        singleLine = true,
                        placeholder = {
                            Text(
                                "https://catalogjson.eccko-w9.workers.dev/catalog.json",
                                fontSize = 11.5.sp
                            )
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_hiburan_url")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        HiburanCatalogRepository.setConfiguredUrl(context, draftUrl)
                        configuredUrl = HiburanCatalogRepository.getConfiguredUrl(context)
                        catalog = null
                        showUrlDialog = false
                        refreshCatalog(showInlineSpinner = true)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D28D9))
                ) {
                    Text(if (isEn) "Save & Load" else "Simpan & Muat")
                }
            },
            dismissButton = {
                TextButton(onClick = { showUrlDialog = false }) {
                    Text(if (isEn) "Cancel" else "Batal")
                }
            }
        )
    }

    if (showThumbDiagDialog && failedThumbUrl != null) {
        val probe = failedThumbProbe
        AlertDialog(
            onDismissRequest = { showThumbDiagDialog = false },
            title = {
                Text(
                    text = if (isEn) "Thumbnail Status" else "Info Thumbnail Gagal",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = when {
                            probe == null -> if (isEn) "Checking server response..." else "Sedang mengecek respons server..."
                            isEn -> probe.summaryEn
                            else -> probe.summaryId
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = failedThumbUrl.orEmpty(),
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (probe != null && (probe.httpCode > 0 || probe.contentType.isNotBlank())) {
                        Text(
                            text = "HTTP: ${probe.httpCode}  •  Type: ${probe.contentType.ifBlank { "-" }}",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = if (isEn) "Make sure the image file actually exists at that path on your server and returns an image Content-Type (JPG/PNG/WebP/SVG)."
                        else "Pastikan file gambar benar-benar tersedia di alamat tersebut pada server/Worker Anda dan mengirim file gambar (JPG/PNG/WebP/SVG), bukan halaman HTML/404.",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showThumbDiagDialog = false
                        failedThumbUrl = null
                        failedThumbProbe = null
                        refreshNonce++
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF6D28D9))
                ) {
                    Text(if (isEn) "Retry" else "Coba Lagi")
                }
            },
            dismissButton = {
                TextButton(onClick = { showThumbDiagDialog = false }) {
                    Text(if (isEn) "Close" else "Tutup")
                }
            }
        )
    }
}

@Composable
private fun GameThumbnailImage(
    game: GameItem,
    baseUrl: String,
    resolvedCatalogUrl: String,
    refreshNonce: Int,
    fallbackIconSize: Dp,
    onThumbnailFailed: (String) -> Unit = {},
    onThumbnailLoaded: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val imageLoader = remember(context) { AppImageLoader.get(context) }
    val candidates = remember(baseUrl, resolvedCatalogUrl, game.url, game.thumbnail) {
        HiburanCatalogRepository.buildThumbnailCandidates(
            baseUrl = baseUrl,
            resolvedCatalogUrl = resolvedCatalogUrl,
            gameUrl = game.url,
            rawThumbnail = game.thumbnail
        )
    }
    var candidateIndex by remember(candidates, refreshNonce) { mutableIntStateOf(0) }
    val activeSource = candidates.getOrNull(candidateIndex)

    LaunchedEffect(candidates, refreshNonce) {
        if (candidates.isEmpty() && game.thumbnail.isBlank()) {
            onThumbnailFailed("")
        }
    }

    val modelData: Any? = remember(activeSource) {
        when {
            activeSource.isNullOrBlank() -> null
            activeSource.startsWith("data:", ignoreCase = true) -> decodeDataUriToBytes(activeSource)
            else -> activeSource
        }
    }

    if (modelData != null) {
        val request = remember(context, modelData, refreshNonce) {
            ImageRequest.Builder(context)
                .data(modelData)
                .apply {
                    if (refreshNonce > 0) {
                        memoryCachePolicy(CachePolicy.WRITE_ONLY)
                        diskCachePolicy(CachePolicy.WRITE_ONLY)
                    }
                }
                .crossfade(true)
                .build()
        }
        AsyncImage(
            model = request,
            imageLoader = imageLoader,
            contentDescription = game.title,
            contentScale = ContentScale.Crop,
            onSuccess = {
                onThumbnailLoaded()
            },
            onError = { err ->
                Log.w("HiburanThumb", "Failed [${game.id}] #$candidateIndex ($activeSource): ${err.result.throwable.message}")
                if (candidateIndex + 1 < candidates.size) {
                    candidateIndex++
                } else {
                    candidateIndex = candidates.size
                    onThumbnailFailed(candidates.firstOrNull().orEmpty())
                }
            },
            modifier = modifier
        )
    } else {
        Box(modifier = modifier, contentAlignment = Alignment.Center) {
            Icon(
                imageVector = Icons.Default.SportsEsports,
                contentDescription = null,
                tint = Color.White.copy(alpha = 0.8f),
                modifier = Modifier.size(fallbackIconSize)
            )
        }
    }
}

private fun decodeDataUriToBytes(dataUri: String): ByteArray? {
    return runCatching {
        val commaIndex = dataUri.indexOf(',')
        if (commaIndex <= 0) return null
        val header = dataUri.substring(0, commaIndex)
        val payload = dataUri.substring(commaIndex + 1)
        if (header.contains(";base64", ignoreCase = true)) {
            Base64.decode(payload, Base64.DEFAULT)
        } else {
            java.net.URLDecoder.decode(payload, "UTF-8").toByteArray(Charsets.UTF_8)
        }
    }.getOrNull()
}

@Composable
private fun FeaturedGameCard(
    game: GameItem,
    baseUrl: String,
    resolvedCatalogUrl: String,
    refreshNonce: Int,
    isEn: Boolean,
    onThumbnailFailed: (String) -> Unit,
    onThumbnailLoaded: () -> Unit,
    onPlay: () -> Unit
) {
    ElevatedCard(
        modifier = Modifier
            .width(248.dp)
            .clickable(onClick = onPlay)
            .testTag("card_featured_game_${game.id}"),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 3.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(16f / 9f)
                .background(
                    Brush.linearGradient(
                        listOf(Color(0xFF4C1D95), Color(0xFF7C3AED), Color(0xFF0D9488))
                    )
                )
        ) {
            GameThumbnailImage(
                game = game,
                baseUrl = baseUrl,
                resolvedCatalogUrl = resolvedCatalogUrl,
                refreshNonce = refreshNonce,
                fallbackIconSize = 44.dp,
                onThumbnailFailed = onThumbnailFailed,
                onThumbnailLoaded = onThumbnailLoaded,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            0.0f to Color.Transparent,
                            0.55f to Color.Transparent,
                            1.0f to Color.Black.copy(alpha = 0.72f)
                        )
                    )
            )
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color(0xFFF59E0B),
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(8.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Star,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(11.dp)
                    )
                    Text(
                        text = if (isEn) "Featured" else "Unggulan",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
            Row(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = game.title,
                        color = Color.White,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = HiburanCatalogRepository.categoryLabel(game.category, isEn),
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 10.5.sp
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF7C3AED),
                    border = BorderStroke(1.dp, Color.White.copy(alpha = 0.45f)),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = if (isEn) "Play" else "Main",
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun GameCatalogGridCard(
    game: GameItem,
    baseUrl: String,
    resolvedCatalogUrl: String,
    refreshNonce: Int,
    isEn: Boolean,
    onThumbnailFailed: (String) -> Unit,
    onThumbnailLoaded: () -> Unit,
    onPlay: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLandscape = game.orientation.equals("landscape", ignoreCase = true)

    ElevatedCard(
        modifier = modifier
            .clickable(onClick = onPlay)
            .testTag("card_game_${game.id}"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(4f / 3f)
                    .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF6D28D9), Color(0xFF0F766E))
                        )
                    )
            ) {
                GameThumbnailImage(
                    game = game,
                    baseUrl = baseUrl,
                    resolvedCatalogUrl = resolvedCatalogUrl,
                    refreshNonce = refreshNonce,
                    fallbackIconSize = 36.dp,
                    onThumbnailFailed = onThumbnailFailed,
                    onThumbnailLoaded = onThumbnailLoaded,
                    modifier = Modifier.fillMaxSize()
                )
                if (game.featured) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFFF59E0B),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                            .size(22.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.Star,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                        }
                    }
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.56f),
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                ) {
                    Icon(
                        imageVector = if (isLandscape) Icons.Default.StayCurrentLandscape else Icons.Default.StayCurrentPortrait,
                        contentDescription = if (isLandscape) "Landscape" else "Portrait",
                        tint = Color.White,
                        modifier = Modifier
                            .padding(4.dp)
                            .size(13.dp)
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = game.title,
                    fontSize = 12.5.sp,
                    lineHeight = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (game.description.isNotBlank()) {
                    Text(
                        text = game.description,
                        fontSize = 11.sp,
                        lineHeight = 14.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFEDE9FE)
                    ) {
                        Text(
                            text = HiburanCatalogRepository.categoryLabel(game.category, isEn),
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF5B21B6),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "v${game.version}",
                        fontSize = 9.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.height(2.dp))
                Button(
                    onClick = onPlay,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF6D28D9),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 0.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_play_game_${game.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isEn) "Play" else "Main",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
