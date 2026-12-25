package com.example.ui.screens

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.os.Bundle
import android.view.ViewGroup
import android.webkit.WebChromeClient
import android.webkit.WebResourceError
import android.webkit.WebResourceRequest
import android.webkit.WebSettings
import android.webkit.WebView
import android.webkit.WebViewClient
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import com.example.data.model.HiburanCatalogRepository
import com.example.ui.theme.MyApplicationTheme
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.AppLanguageManager

/**
 * Activity layar penuh khusus untuk memainkan game HTML5 dari katalog Hiburan
 * dengan dukungan orientasi otomatis (portrait/landscape) dan pembatasan domain resmi.
 */
class GamePlayerActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val title = intent.getStringExtra(EXTRA_GAME_TITLE).orEmpty().ifBlank { "Game" }
        val gameUrl = intent.getStringExtra(EXTRA_GAME_URL).orEmpty()
        val baseUrl = intent.getStringExtra(EXTRA_BASE_URL).orEmpty()
        val orientation = intent.getStringExtra(EXTRA_ORIENTATION).orEmpty()
        val allowedDomains = intent.getStringArrayListExtra(EXTRA_ALLOWED_DOMAINS) ?: arrayListOf()

        requestedOrientation = when (orientation.trim().lowercase()) {
            "landscape" -> ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
            "portrait" -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
            else -> ActivityInfo.SCREEN_ORIENTATION_FULL_SENSOR
        }

        hideSystemBars()

        val isEn = AppLanguageManager.getLanguage(this) == AppLanguage.ENGLISH
        val urlAllowed = HiburanCatalogRepository.isUrlAllowed(
            urlString = gameUrl,
            allowedDomains = allowedDomains,
            fallbackBaseUrl = baseUrl
        )

        setContent {
            MyApplicationTheme(darkTheme = true) {
                GamePlayerScreen(
                    title = title,
                    initialUrl = gameUrl,
                    baseUrl = baseUrl,
                    allowedDomains = allowedDomains,
                    isInitialUrlAllowed = urlAllowed,
                    isEn = isEn,
                    onExit = { finish() }
                )
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    private fun hideSystemBars() {
        val controller = WindowCompat.getInsetsController(window, window.decorView)
        controller.systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller.hide(WindowInsetsCompat.Type.systemBars())
    }

    companion object {
        private const val EXTRA_GAME_TITLE = "EXTRA_GAME_TITLE"
        private const val EXTRA_GAME_URL = "EXTRA_GAME_URL"
        private const val EXTRA_BASE_URL = "EXTRA_BASE_URL"
        private const val EXTRA_ORIENTATION = "EXTRA_ORIENTATION"
        private const val EXTRA_ALLOWED_DOMAINS = "EXTRA_ALLOWED_DOMAINS"

        fun launch(
            context: Context,
            title: String,
            url: String,
            baseUrl: String,
            orientation: String,
            allowedDomains: List<String>
        ) {
            val intent = Intent(context, GamePlayerActivity::class.java).apply {
                putExtra(EXTRA_GAME_TITLE, title)
                putExtra(EXTRA_GAME_URL, url)
                putExtra(EXTRA_BASE_URL, baseUrl)
                putExtra(EXTRA_ORIENTATION, orientation)
                putStringArrayListExtra(EXTRA_ALLOWED_DOMAINS, ArrayList(allowedDomains))
            }
            context.startActivity(intent)
        }
    }
}

@SuppressLint("SetJavaScriptEnabled")
@Composable
private fun GamePlayerScreen(
    title: String,
    initialUrl: String,
    baseUrl: String,
    allowedDomains: List<String>,
    isInitialUrlAllowed: Boolean,
    isEn: Boolean,
    onExit: () -> Unit
) {
    val context = LocalContext.current
    var webViewRef by remember { mutableStateOf<WebView?>(null) }
    var progress by remember { mutableIntStateOf(0) }
    var isLoading by remember { mutableStateOf(isInitialUrlAllowed) }
    var hasError by remember { mutableStateOf(!isInitialUrlAllowed) }
    var errorMessage by remember {
        mutableStateOf(
            if (!isInitialUrlAllowed) {
                if (isEn) "Game domain is not in the authorized catalog list."
                else "Alamat game tidak terdaftar dalam domain resmi katalog."
            } else ""
        )
    }

    BackHandler {
        val wv = webViewRef
        if (wv != null && wv.canGoBack()) {
            wv.goBack()
        } else {
            onExit()
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            webViewRef?.apply {
                stopLoading()
                onPause()
                loadUrl("about:blank")
                destroy()
            }
            webViewRef = null
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF090D16))
    ) {
        if (isInitialUrlAllowed) {
            AndroidView(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("hiburan_game_webview"),
                factory = { ctx ->
                    WebView(ctx).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        setBackgroundColor(android.graphics.Color.parseColor("#090D16"))
                        settings.apply {
                            javaScriptEnabled = true
                            domStorageEnabled = true
                            mediaPlaybackRequiresUserGesture = false
                            useWideViewPort = true
                            loadWithOverviewMode = true
                            setSupportZoom(false)
                            builtInZoomControls = false
                            displayZoomControls = false
                            allowFileAccess = false
                            allowContentAccess = false
                            @Suppress("DEPRECATION")
                            allowFileAccessFromFileURLs = false
                            @Suppress("DEPRECATION")
                            allowUniversalAccessFromFileURLs = false
                            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW
                            cacheMode = WebSettings.LOAD_DEFAULT
                        }

                        webChromeClient = object : WebChromeClient() {
                            override fun onProgressChanged(view: WebView?, newProgress: Int) {
                                progress = newProgress
                                if (newProgress >= 95) {
                                    isLoading = false
                                }
                            }
                        }

                        webViewClient = object : WebViewClient() {
                            override fun shouldOverrideUrlLoading(
                                view: WebView?,
                                request: WebResourceRequest?
                            ): Boolean {
                                val targetUrl = request?.url?.toString().orEmpty()
                                val allowed = HiburanCatalogRepository.isUrlAllowed(
                                    urlString = targetUrl,
                                    allowedDomains = allowedDomains,
                                    fallbackBaseUrl = baseUrl
                                )
                                if (!allowed) {
                                    Toast.makeText(
                                        context,
                                        if (isEn) "Blocked external link outside catalog."
                                        else "Tautan luar di luar katalog diblokir.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                                return !allowed
                            }

                            override fun onPageStarted(view: WebView?, url: String?, favicon: Bitmap?) {
                                isLoading = true
                                hasError = false
                                errorMessage = ""
                            }

                            override fun onPageFinished(view: WebView?, url: String?) {
                                isLoading = false
                            }

                            override fun onReceivedError(
                                view: WebView?,
                                request: WebResourceRequest?,
                                error: WebResourceError?
                            ) {
                                if (request?.isForMainFrame == true) {
                                    isLoading = false
                                    hasError = true
                                    errorMessage = error?.description?.toString()
                                        ?: if (isEn) "Unable to load game." else "Gagal memuat game."
                                }
                            }
                        }

                        loadUrl(initialUrl)
                        webViewRef = this
                    }
                }
            )
        }

        // Loading overlay
        AnimatedVisibility(
            visible = isLoading && !hasError,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF1E1B4B), Color(0xFF0F172A))
                        )
                    ),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                    modifier = Modifier.padding(24.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF7C3AED).copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, Color(0xFFA78BFA).copy(alpha = 0.5f)),
                        modifier = Modifier.size(72.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.SportsEsports,
                                contentDescription = null,
                                tint = Color(0xFFDDD6FE),
                                modifier = Modifier.size(36.dp)
                            )
                        }
                    }
                    Text(
                        text = title,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    if (progress in 1..99) {
                        LinearProgressIndicator(
                            progress = { progress / 100f },
                            color = Color(0xFF2DD4BF),
                            trackColor = Color.White.copy(alpha = 0.16f),
                            modifier = Modifier
                                .widthIn(max = 220.dp)
                                .fillMaxWidth()
                                .height(6.dp)
                        )
                    } else {
                        CircularProgressIndicator(
                            color = Color(0xFF2DD4BF),
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                    Text(
                        text = if (isEn) "Loading game..." else "Menyiapkan permainan...",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 12.5.sp
                    )
                }
            }
        }

        // Error overlay
        if (hasError) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0F172A))
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.widthIn(max = 360.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF991B1B).copy(alpha = 0.25f),
                        modifier = Modifier.size(64.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.WifiOff,
                                contentDescription = null,
                                tint = Color(0xFFFCA5A5),
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    Text(
                        text = if (isEn) "Unable to Open Game" else "Game Belum Dapat Dibuka",
                        color = Color.White,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = errorMessage.ifBlank {
                            if (isEn) "Check your internet connection and try again."
                            else "Pastikan koneksi internet aktif lalu coba lagi."
                        },
                        color = Color.White.copy(alpha = 0.75f),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        if (isInitialUrlAllowed) {
                            Button(
                                onClick = {
                                    hasError = false
                                    isLoading = true
                                    webViewRef?.loadUrl(initialUrl)
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEn) "Retry" else "Coba Lagi")
                            }
                        }
                        Button(
                            onClick = onExit,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF334155)),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Text(if (isEn) "Close" else "Kembali")
                        }
                    }
                }
            }
        }

        // Floating minimal control pill (Reload + Close) — safe insets aware
        Row(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 8.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(999.dp),
                color = Color.Black.copy(alpha = 0.56f),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.2f))
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (isInitialUrlAllowed) {
                        IconButton(
                            onClick = {
                                hasError = false
                                isLoading = true
                                webViewRef?.reload()
                            },
                            modifier = Modifier.testTag("btn_game_reload")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Refresh,
                                contentDescription = if (isEn) "Reload game" else "Muat ulang game",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                    IconButton(
                        onClick = onExit,
                        modifier = Modifier.testTag("btn_game_close")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = if (isEn) "Close game" else "Tutup game",
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                }
            }
        }
    }
}
