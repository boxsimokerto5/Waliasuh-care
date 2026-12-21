package com.example.ui.components

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ui.theme.WaliPrimary
import com.example.util.ControlDocSlot
import com.example.util.ControlDocumentHelper
import com.example.util.i18n.LocalAppStrings
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import kotlinx.coroutines.launch

private tailrec fun Context.findActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findActivity()
    else -> null
}

/**
 * Bagian opsional untuk scan berkas surat kontrol ulang menggunakan Google ML Kit Document Scanner
 * (deteksi tepi kertas presisi + pelurusan otomatis) serta pratinjau, layar penuh, dan unduhan.
 */
@Composable
fun ControlDocumentScanSection(
    slots: List<ControlDocSlot>,
    studentName: String,
    recordIdHint: Long,
    isEn: Boolean,
    onSlotsChanged: (List<ControlDocSlot>) -> Unit,
    modifier: Modifier = Modifier,
    titleOverride: String? = null,
    subtitleOverride: String? = null,
    limitReachedMessageOverride: String? = null,
    fullscreenTitlePrefixOverride: String? = null,
    fullscreenDownloadLabelOverride: String? = null
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var isProcessingScan by remember { mutableStateOf(false) }
    var fullscreenInitialIndex by remember { mutableStateOf<Int?>(null) }
    var downloadingIndex by remember { mutableStateOf<Int?>(null) }

    fun importScannedUris(uris: List<android.net.Uri>) {
        if (uris.isEmpty()) return
        val remaining = (ControlDocumentHelper.MAX_DOCS - slots.size).coerceAtLeast(0)
        if (remaining <= 0) {
            Toast.makeText(
                context,
                limitReachedMessageOverride
                    ?: if (isEn) "Maximum ${ControlDocumentHelper.MAX_DOCS} pages attached" else "Maksimal ${ControlDocumentHelper.MAX_DOCS} lembar berkas kontrol",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        scope.launch {
            isProcessingScan = true
            try {
                val added = uris.take(remaining).mapNotNull { uri ->
                    ControlDocumentHelper.saveScannedUriToLocal(context, uri, recordIdHint)?.let { file ->
                        ControlDocSlot(localPath = file.absolutePath, remoteUrl = "")
                    }
                }
                if (added.isNotEmpty()) {
                    onSlotsChanged((slots + added).take(ControlDocumentHelper.MAX_DOCS))
                } else {
                    Toast.makeText(
                        context,
                        if (isEn) "Failed to save scanned document" else "Gagal memproses gambar hasil scan",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } finally {
                isProcessingScan = false
            }
        }
    }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(ControlDocumentHelper.MAX_DOCS)
    ) { uris ->
        importScannedUris(uris)
    }

    val scannerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val scanResult = GmsDocumentScanningResult.fromActivityResultIntent(result.data)
            val pageUris = scanResult?.pages?.mapNotNull { it.imageUri }.orEmpty()
            if (pageUris.isNotEmpty()) {
                importScannedUris(pageUris)
            }
        }
    }

    fun launchGoogleScanner() {
        val remaining = (ControlDocumentHelper.MAX_DOCS - slots.size).coerceAtLeast(0)
        if (remaining <= 0) {
            Toast.makeText(
                context,
                limitReachedMessageOverride
                    ?: if (isEn) "Maximum ${ControlDocumentHelper.MAX_DOCS} pages attached" else "Maksimal ${ControlDocumentHelper.MAX_DOCS} lembar berkas kontrol",
                Toast.LENGTH_SHORT
            ).show()
            return
        }
        val activity = context.findActivity()
        if (activity == null) {
            photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
            return
        }
        runCatching {
            val options = GmsDocumentScannerOptions.Builder()
                .setGalleryImportAllowed(true)
                .setPageLimit(remaining)
                .setResultFormats(GmsDocumentScannerOptions.RESULT_FORMAT_JPEG)
                .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
                .build()
            val scanner = GmsDocumentScanning.getClient(options)
            scanner.getStartScanIntent(activity)
                .addOnSuccessListener { intentSender ->
                    scannerLauncher.launch(IntentSenderRequest.Builder(intentSender).build())
                }
                .addOnFailureListener {
                    Toast.makeText(
                        context,
                        if (isEn) "Google Scanner unavailable on this device, opening Gallery"
                        else "Kamera Scan Google belum tersedia di perangkat ini, membuka Galeri",
                        Toast.LENGTH_SHORT
                    ).show()
                    photoPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
        }.onFailure {
            photoPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("section_control_doc_scan"),
        shape = RoundedCornerShape(12.dp),
        color = Color(0xFFF5F3FF),
        border = BorderStroke(1.dp, Color(0xFFDDD6FE))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(
                        imageVector = Icons.Default.DocumentScanner,
                        contentDescription = null,
                        tint = WaliPrimary,
                        modifier = Modifier.size(16.dp)
                    )
                    Column {
                        Text(
                            text = titleOverride
                                ?: if (isEn) "Follow-Up Document (Optional)" else "Berkas Kontrol Ulang (Opsional)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF4C1D95)
                        )
                        Text(
                            text = subtitleOverride ?: if (isEn) {
                                "Google precision auto-crop scan (max ${ControlDocumentHelper.MAX_DOCS} pages)"
                            } else {
                                "Scan presisi Google otomatis rapi (maks. ${ControlDocumentHelper.MAX_DOCS} lembar)"
                            },
                            fontSize = 10.sp,
                            color = Color(0xFF6D28D9)
                        )
                    }
                }
                if (slots.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = WaliPrimary.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "${slots.size}/${ControlDocumentHelper.MAX_DOCS}",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF5B21B6),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            if (slots.size < ControlDocumentHelper.MAX_DOCS) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = { launchGoogleScanner() },
                        enabled = !isProcessingScan,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WaliPrimary,
                            contentColor = Color.White
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_scan_control_document")
                    ) {
                        if (isProcessingScan) {
                            CircularProgressIndicator(
                                color = Color.White,
                                strokeWidth = 2.dp,
                                modifier = Modifier.size(15.dp)
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Default.DocumentScanner,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "Scan with Google Camera" else "Scan Berkas (Google)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isProcessingScan,
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFFC4B5FD)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_pick_control_document")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = if (isEn) "Pick from gallery" else "Pilih dari galeri",
                            tint = Color(0xFF6D28D9),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isEn) "Gallery" else "Galeri",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFF6D28D9)
                        )
                    }
                }
            }

            if (slots.isNotEmpty()) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("list_control_doc_previews")
                ) {
                    itemsIndexed(slots) { idx, slot ->
                        ControlDocThumbnailCard(
                            slot = slot,
                            index = idx,
                            isDownloading = downloadingIndex == idx,
                            isEn = isEn,
                            onPreviewFullscreen = { fullscreenInitialIndex = idx },
                            onDownload = {
                                if (downloadingIndex != null) return@ControlDocThumbnailCard
                                scope.launch {
                                    downloadingIndex = idx
                                    val res = ControlDocumentHelper.downloadDocToDevice(
                                        context = context,
                                        slot = slot,
                                        studentName = studentName,
                                        pageIndex = idx,
                                        cacheKey = "${recordIdHint}_$idx"
                                    )
                                    downloadingIndex = null
                                    res.onSuccess {
                                        Toast.makeText(
                                            context,
                                            if (isEn) "Saved to Pictures/WaliAsuhCare" else "Berkas disimpan ke Galeri (Pictures/WaliAsuhCare)",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }.onFailure {
                                        Toast.makeText(
                                            context,
                                            if (isEn) "Failed to download file" else "Gagal mengunduh berkas",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            },
                            onRemove = {
                                val updated = slots.filterIndexed { i, _ -> i != idx }
                                onSlotsChanged(updated)
                            }
                        )
                    }
                }
                Text(
                    text = if (isEn) "Tap preview for full screen & download" else "Ketuk pratinjau untuk layar penuh atau unduh berkas",
                    fontSize = 10.sp,
                    color = Color(0xFF6D28D9)
                )
            }
        }
    }

    fullscreenInitialIndex?.let { startIndex ->
        ControlDocumentFullscreenDialog(
            slots = slots,
            initialIndex = startIndex,
            studentName = studentName,
            recordIdHint = recordIdHint,
            isEn = isEn,
            titlePrefixOverride = fullscreenTitlePrefixOverride,
            downloadLabelOverride = fullscreenDownloadLabelOverride,
            onDismiss = { fullscreenInitialIndex = null }
        )
    }
}

/**
 * Kartu pratinjau baca-saja (klik untuk layar penuh + tombol download) di Detail Rekam Medis & Portal Orang Tua.
 */
@Composable
fun ControlDocumentReadOnlyPreviewCard(
    slots: List<ControlDocSlot>,
    studentName: String,
    recordIdHint: Long,
    isEn: Boolean,
    modifier: Modifier = Modifier,
    titleOverride: String? = null,
    fullscreenTitlePrefixOverride: String? = null,
    fullscreenDownloadLabelOverride: String? = null
) {
    if (slots.isEmpty()) return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var fullscreenInitialIndex by remember { mutableStateOf<Int?>(null) }
    var downloadingIndex by remember { mutableStateOf<Int?>(null) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .testTag("card_control_doc_readonly"),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = titleOverride ?: if (isEn) {
                "Attached Control Document (${slots.size} page)"
            } else {
                "Berkas Surat Kontrol Terlampir (${slots.size} lembar)"
            },
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF6D28D9)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            itemsIndexed(slots) { idx, slot ->
                ControlDocThumbnailCard(
                    slot = slot,
                    index = idx,
                    isDownloading = downloadingIndex == idx,
                    isEn = isEn,
                    onPreviewFullscreen = { fullscreenInitialIndex = idx },
                    onDownload = {
                        if (downloadingIndex != null) return@ControlDocThumbnailCard
                        scope.launch {
                            downloadingIndex = idx
                            val res = ControlDocumentHelper.downloadDocToDevice(
                                context = context,
                                slot = slot,
                                studentName = studentName,
                                pageIndex = idx,
                                cacheKey = "${recordIdHint}_$idx"
                            )
                            downloadingIndex = null
                            res.onSuccess {
                                Toast.makeText(
                                    context,
                                    if (isEn) "Saved to Pictures/WaliAsuhCare" else "Berkas disimpan ke Galeri (Pictures/WaliAsuhCare)",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }.onFailure {
                                Toast.makeText(
                                    context,
                                    if (isEn) "Failed to download file" else "Gagal mengunduh berkas",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        }
                    },
                    onRemove = null
                )
            }
        }
    }

    fullscreenInitialIndex?.let { startIndex ->
        ControlDocumentFullscreenDialog(
            slots = slots,
            initialIndex = startIndex,
            studentName = studentName,
            recordIdHint = recordIdHint,
            isEn = isEn,
            titlePrefixOverride = fullscreenTitlePrefixOverride,
            downloadLabelOverride = fullscreenDownloadLabelOverride,
            onDismiss = { fullscreenInitialIndex = null }
        )
    }
}

@Composable
private fun ControlDocThumbnailCard(
    slot: ControlDocSlot,
    index: Int,
    isDownloading: Boolean,
    isEn: Boolean,
    onPreviewFullscreen: () -> Unit,
    onDownload: () -> Unit,
    onRemove: (() -> Unit)?
) {
    val context = LocalContext.current
    val model = remember(slot) { slot.displayModel() }

    Card(
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, Color(0xFFDDD6FE)),
        modifier = Modifier
            .width(114.dp)
            .testTag("control_doc_preview_card_$index")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .clickable(onClick = onPreviewFullscreen)
                    .testTag("btn_open_fullscreen_control_doc_$index")
            ) {
                AsyncImage(
                    model = ImageRequest.Builder(context)
                        .data(model)
                        .crossfade(true)
                        .build(),
                    contentDescription = if (isEn) "Control document page ${index + 1}" else "Berkas kontrol halaman ${index + 1}",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = Color.Black.copy(alpha = 0.62f),
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(5.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.ZoomIn,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = if (isEn) "P.${index + 1}" else "Hal ${index + 1}",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    }
                }

                if (onRemove != null) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .minimumInteractiveComponentSize()
                            .padding(4.dp)
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFDC2626).copy(alpha = 0.90f))
                            .clickable(onClick = onRemove)
                            .testTag("btn_remove_control_doc_$index"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = if (isEn) "Remove" else "Hapus",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                }
            }

            Surface(
                color = Color(0xFFF5F3FF),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(enabled = !isDownloading, onClick = onDownload)
                    .testTag("btn_download_control_doc_$index")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isDownloading) {
                        CircularProgressIndicator(
                            color = WaliPrimary,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(13.dp)
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = if (isEn) "Download" else "Download",
                            tint = WaliPrimary,
                            modifier = Modifier.size(14.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text = if (isEn) "Download" else "Download",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF5B21B6),
                        maxLines = 1
                    )
                }
            }
        }
    }
}

/**
 * Penampil layar penuh interaktif (pinch-to-zoom, 2x tap, geser multi-halaman, + tombol Download).
 */
@Composable
fun ControlDocumentFullscreenDialog(
    slots: List<ControlDocSlot>,
    initialIndex: Int,
    studentName: String,
    recordIdHint: Long,
    isEn: Boolean,
    onDismiss: () -> Unit,
    titlePrefixOverride: String? = null,
    downloadLabelOverride: String? = null
) {
    if (slots.isEmpty()) return
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val safeStart = initialIndex.coerceIn(0, slots.lastIndex)
    val pagerState = rememberPagerState(initialPage = safeStart, pageCount = { slots.size })
    var isDownloading by remember { mutableStateOf(false) }

    var scale by remember(pagerState.currentPage) { mutableFloatStateOf(1f) }
    var offset by remember(pagerState.currentPage) { mutableStateOf(Offset.Zero) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        ConfigureEdgeToEdgeDialogWindow(
            lightStatusBars = false,
            lightNavigationBars = false
        )
        val safeInsets = rememberEdgeToEdgeDialogSafeInsets()
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("dialog_fullscreen_control_doc"),
            color = Color.Black
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                HorizontalPager(
                    state = pagerState,
                    userScrollEnabled = scale <= 1.05f,
                    modifier = Modifier.fillMaxSize()
                ) { page ->
                    val slot = slots[page]
                    val model = remember(slot) { slot.displayModel() }
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .onSizeChanged { containerSize = it }
                            .pointerInput(page) {
                                detectTransformGestures { _, pan, zoom, _ ->
                                    val newScale = (scale * zoom).coerceIn(1f, 5f)
                                    scale = newScale
                                    if (newScale <= 1.01f) {
                                        offset = Offset.Zero
                                    } else {
                                        val maxX = (containerSize.width * (newScale - 1f)) / 2f
                                        val maxY = (containerSize.height * (newScale - 1f)) / 2f
                                        offset = Offset(
                                            x = (offset.x + pan.x).coerceIn(-maxX, maxX),
                                            y = (offset.y + pan.y).coerceIn(-maxY, maxY)
                                        )
                                    }
                                }
                            }
                            .pointerInput(page) {
                                detectTapGestures(
                                    onDoubleTap = {
                                        if (scale > 1.2f) {
                                            scale = 1f
                                            offset = Offset.Zero
                                        } else {
                                            scale = 2.5f
                                            offset = Offset.Zero
                                        }
                                    }
                                )
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(model)
                                .crossfade(true)
                                .build(),
                            contentDescription = if (isEn) {
                                "Control document page ${page + 1}"
                            } else {
                                "Berkas kontrol halaman ${page + 1}"
                            },
                            contentScale = ContentScale.Fit,
                            modifier = Modifier
                                .fillMaxSize()
                                .graphicsLayer {
                                    if (page == pagerState.currentPage) {
                                        scaleX = scale
                                        scaleY = scale
                                        translationX = offset.x
                                        translationY = offset.y
                                    }
                                }
                                .testTag("fullscreen_control_doc_image_$page")
                        )
                    }
                }

                // Header Bar: Judul, Download IconButton, Tutup IconButton
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.62f))
                        .windowInsetsPadding(
                            safeInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${titlePrefixOverride ?: if (isEn) "Control Document" else "Berkas Kontrol"} • ${studentName.ifBlank { if (isEn) "Student" else "Siswa" }}",
                            color = Color.White,
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = if (isEn) "Page ${pagerState.currentPage + 1} of ${slots.size}"
                            else "Halaman ${pagerState.currentPage + 1} dari ${slots.size}",
                            color = Color(0xFFDDD6FE),
                            fontSize = 11.sp
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                if (isDownloading) return@IconButton
                                val currentIdx = pagerState.currentPage
                                scope.launch {
                                    isDownloading = true
                                    val res = ControlDocumentHelper.downloadDocToDevice(
                                        context = context,
                                        slot = slots[currentIdx],
                                        studentName = studentName,
                                        pageIndex = currentIdx,
                                        cacheKey = "${recordIdHint}_$currentIdx"
                                    )
                                    isDownloading = false
                                    res.onSuccess {
                                        Toast.makeText(
                                            context,
                                            if (isEn) "Saved to Pictures/WaliAsuhCare" else "Berkas disimpan ke Galeri (Pictures/WaliAsuhCare)",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }.onFailure {
                                        Toast.makeText(
                                            context,
                                            if (isEn) "Failed to download file" else "Gagal mengunduh berkas",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            },
                            modifier = Modifier.testTag("btn_fullscreen_download_control_doc")
                        ) {
                            if (isDownloading) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    strokeWidth = 2.dp,
                                    modifier = Modifier.size(20.dp)
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = if (isEn) "Download" else "Download",
                                    tint = Color.White
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("btn_fullscreen_close_control_doc")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = if (isEn) "Close" else "Tutup",
                                tint = Color.White
                            )
                        }
                    }
                }

                // Footer Bar: Petunjuk zoom / reset + Tombol Download mencolok
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(Color.Black.copy(alpha = 0.55f))
                        .windowInsetsPadding(
                            safeInsets.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                        )
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = Color.White.copy(alpha = 0.14f),
                        modifier = Modifier
                            .clip(RoundedCornerShape(999.dp))
                            .clickable(enabled = scale > 1.05f) {
                                scale = 1f
                                offset = Offset.Zero
                            }
                            .testTag("btn_fullscreen_reset_zoom_control_doc")
                    ) {
                        Text(
                            text = if (scale > 1.05f) {
                                if (isEn) "${(scale * 100).toInt()}% • Tap to Reset Zoom"
                                else "${(scale * 100).toInt()}% • Ketuk untuk Reset Zoom"
                            } else {
                                if (isEn) "Pinch with 2 fingers or double-tap to zoom"
                                else "Cubit 2 jari atau ketuk 2x untuk memperbesar"
                            },
                            color = Color.White,
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                        )
                    }

                    Button(
                        onClick = {
                            if (isDownloading) return@Button
                            val currentIdx = pagerState.currentPage
                            scope.launch {
                                isDownloading = true
                                val res = ControlDocumentHelper.downloadDocToDevice(
                                    context = context,
                                    slot = slots[currentIdx],
                                    studentName = studentName,
                                    pageIndex = currentIdx,
                                    cacheKey = "${recordIdHint}_$currentIdx"
                                )
                                isDownloading = false
                                res.onSuccess {
                                    Toast.makeText(
                                        context,
                                        if (isEn) "Saved to Pictures/WaliAsuhCare" else "Berkas disimpan ke Galeri (Pictures/WaliAsuhCare)",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }.onFailure {
                                    Toast.makeText(
                                        context,
                                        if (isEn) "Failed to download file" else "Gagal mengunduh berkas",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                        enabled = !isDownloading,
                        shape = RoundedCornerShape(999.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = WaliPrimary,
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_fullscreen_download_control_doc_pill")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isDownloading) {
                                if (isEn) "Downloading..." else "Menyimpan..."
                            } else {
                                downloadLabelOverride
                                    ?: if (isEn) "Download Control Document" else "Download Berkas Kontrol"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}
