package com.example.ui.components

import android.util.Base64
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlin.random.Random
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.data.model.GameCatalog
import com.example.data.model.GameItem
import com.example.data.model.HiburanCatalogRepository
import com.example.ui.screens.GamePlayerActivity
import com.example.util.AppImageLoader

/**
 * Compact swipeable horizontal game catalog strip embedded inside the top dashboard hero card.
 * Styled as clean rounded-square cards with dual-tone titles above vivid thumbnail artwork.
 */
@Composable
fun DashboardHeroGameStrip(
    isEn: Boolean,
    isDarkSurface: Boolean,
    onOpenAllGames: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val currentVersionCode = remember { HiburanCatalogRepository.getCurrentAppVersionCode(context) }
    var catalog by remember { mutableStateOf<GameCatalog?>(HiburanCatalogRepository.loadCachedCatalog(context)) }
    val listState = rememberLazyListState()
    var shuffleSeed by remember { mutableLongStateOf(Random.nextLong()) }
    var avoidFirstId by remember { mutableStateOf(HiburanCatalogRepository.getLastFirstGameId(context, isHeroStrip = true)) }

    DisposableEffect(lifecycleOwner) {
        var leftScreen = false
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> leftScreen = true
                Lifecycle.Event.ON_RESUME -> {
                    if (leftScreen) {
                        leftScreen = false
                        avoidFirstId = HiburanCatalogRepository.getLastFirstGameId(context, isHeroStrip = true)
                        shuffleSeed = Random.nextLong()
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(Unit) {
        HiburanCatalogRepository.fetchCatalog(context).onSuccess { fetched ->
            catalog = fetched
        }
    }

    val enabledGames = remember(catalog, shuffleSeed, avoidFirstId) {
        val active = catalog?.games.orEmpty().filter { it.enabled }
        HiburanCatalogRepository.shuffleGamesForVisit(
            games = active,
            seed = shuffleSeed,
            avoidFirstGameId = avoidFirstId
        )
    }

    LaunchedEffect(enabledGames.firstOrNull()?.id, shuffleSeed) {
        val firstId = enabledGames.firstOrNull()?.id.orEmpty()
        if (firstId.isNotBlank()) {
            HiburanCatalogRepository.saveLastFirstGameId(context, isHeroStrip = true, gameId = firstId)
        }
        if (listState.firstVisibleItemIndex != 0 || listState.firstVisibleItemScrollOffset != 0) {
            listState.scrollToItem(0)
        }
    }
    val baseUrl = catalog?.baseUrl.orEmpty()
    val resolvedCatalogUrl = remember(catalog) {
        HiburanCatalogRepository.getResolvedCatalogUrl(context)
    }

    fun launchGame(item: GameItem) {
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

    LazyRow(
        state = listState,
        contentPadding = PaddingValues(horizontal = 2.dp, vertical = 1.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("row_dashboard_hero_games")
    ) {
        if (enabledGames.isNotEmpty()) {
            items(enabledGames, key = { "hero_game_${it.id}" }) { game ->
                HeroGameSquircleCard(
                    game = game,
                    baseUrl = baseUrl,
                    resolvedCatalogUrl = resolvedCatalogUrl,
                    isDarkSurface = isDarkSurface,
                    onClick = { launchGame(game) }
                )
            }
        }
        item(key = "hero_game_all_tile") {
            HeroAllGamesSquircleCard(
                isEn = isEn,
                isDarkSurface = isDarkSurface,
                hasGames = enabledGames.isNotEmpty(),
                onClick = onOpenAllGames
            )
        }
    }
}

@Composable
private fun HeroGameSquircleCard(
    game: GameItem,
    baseUrl: String,
    resolvedCatalogUrl: String,
    isDarkSurface: Boolean,
    onClick: () -> Unit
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
    var candidateIndex by remember(candidates) { mutableIntStateOf(0) }
    val activeSource = candidates.getOrNull(candidateIndex)
    val modelData: Any? = remember(activeSource) {
        when {
            activeSource.isNullOrBlank() -> null
            activeSource.startsWith("data:", ignoreCase = true) -> decodeInlineDataUri(activeSource)
            else -> activeSource
        }
    }

    val (topLine, bottomLine) = remember(game.title) { splitDualToneTitle(game.title) }
    val cardBg = if (isDarkSurface) Color(0xFF1F1634) else Color.White
    val borderColor = if (isDarkSurface) Color(0xFFA78BFA).copy(alpha = 0.35f) else Color(0xFFE9D5FF)
    val topTextColor = if (isDarkSurface) Color(0xFFF5F3FF) else Color(0xFF1E1B4B)
    val accentTextColor = if (isDarkSurface) Color(0xFFC4B5FD) else Color(0xFF7C3AED)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 1.dp,
        modifier = Modifier
            .width(92.dp)
            .height(102.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("card_hero_game_${game.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 5.dp, end = 5.dp, top = 7.dp, bottom = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(27.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (topLine.isNotBlank()) {
                    Text(
                        text = topLine,
                        fontSize = 9.5.sp,
                        lineHeight = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = topTextColor,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Text(
                    text = bottomLine,
                    fontSize = 10.sp,
                    lineHeight = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentTextColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            if (isDarkSurface) {
                                listOf(Color(0xFF3B2466), Color(0xFF1F4E5B))
                            } else {
                                listOf(Color(0xFFEDE9FE), Color(0xFFCCFBF1))
                            }
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                if (modelData != null) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(modelData)
                            .crossfade(true)
                            .build(),
                        imageLoader = imageLoader,
                        contentDescription = game.title,
                        contentScale = ContentScale.Crop,
                        onError = {
                            if (candidateIndex + 1 < candidates.size) {
                                candidateIndex++
                            } else {
                                candidateIndex = candidates.size
                            }
                        },
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.SportsEsports,
                        contentDescription = game.title,
                        tint = accentTextColor,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroAllGamesSquircleCard(
    isEn: Boolean,
    isDarkSurface: Boolean,
    hasGames: Boolean,
    onClick: () -> Unit
) {
    val cardBg = if (isDarkSurface) Color(0xFF281C44) else Color(0xFFFAF7FF)
    val borderColor = if (isDarkSurface) Color(0xFFC4B5FD).copy(alpha = 0.42f) else Color(0xFFDDD6FE)
    val topTextColor = if (isDarkSurface) Color(0xFFF5F3FF) else Color(0xFF1E1B4B)
    val accentTextColor = if (isDarkSurface) Color(0xFFC4B5FD) else Color(0xFF7C3AED)

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cardBg,
        border = BorderStroke(1.dp, borderColor),
        shadowElevation = 1.dp,
        modifier = Modifier
            .width(92.dp)
            .height(102.dp)
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("card_hero_all_games")
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 5.dp, end = 5.dp, top = 7.dp, bottom = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(27.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = if (hasGames) {
                        if (isEn) "Browse" else "Lihat"
                    } else {
                        if (isEn) "Open" else "Buka"
                    },
                    fontSize = 9.5.sp,
                    lineHeight = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = topTextColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1
                )
                Text(
                    text = if (isEn) "All Games" else "Semua Game",
                    fontSize = 9.8.sp,
                    lineHeight = 11.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = accentTextColor,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .background(
                        Brush.linearGradient(
                            listOf(Color(0xFF7C3AED), Color(0xFF0D9488))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.SportsEsports,
                    contentDescription = if (isEn) "Open game catalog" else "Buka katalog game",
                    tint = Color.White,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

private fun splitDualToneTitle(rawTitle: String): Pair<String, String> {
    val words = rawTitle.trim().split(Regex("\\s+")).filter { it.isNotBlank() }
    return when {
        words.isEmpty() -> "" to "Game"
        words.size == 1 -> "" to words[0]
        words.size == 2 -> words[0] to words[1]
        words.size == 3 -> words[0] to "${words[1]} ${words[2]}"
        else -> {
            val mid = (words.size + 1) / 2
            words.take(mid).joinToString(" ") to words.drop(mid).joinToString(" ")
        }
    }
}

private fun decodeInlineDataUri(dataUri: String): ByteArray? {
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
