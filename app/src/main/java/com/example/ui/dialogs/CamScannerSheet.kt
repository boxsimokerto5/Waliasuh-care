package com.example.ui.dialogs

import android.app.Activity
import android.content.Context
import android.content.ContextWrapper
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.R
import com.example.data.model.CamScanHelper
import com.example.data.model.CamScanRecord
import com.example.ui.components.ConfigureEdgeToEdgeDialogWindow
import com.example.ui.components.PopupGradientHeader
import com.example.ui.components.PopupHeaderPalettes
import com.example.ui.components.rememberEdgeToEdgeDialogSafeInsets
import com.example.util.CamScannerFileHelper
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private tailrec fun Context.findHostActivity(): Activity? = when (this) {
    is Activity -> this
    is ContextWrapper -> baseContext.findHostActivity()
    else -> null
}

private data class PendingScanCapture(
    val pageUris: List<Uri>,
    val pdfUri: Uri?
)

@Composable
fun CamScannerSheet(
    records: List<CamScanRecord>,
    ownerRole: String,
    ownerLabel: String,
    isEn: Boolean,
    autoLaunchCamera: Boolean = false,
    onSaveNewScan: (
        title: String,
        imageUris: List<Uri>,
        mlkitPdfUri: Uri?,
        ownerRole: String,
        ownerLabel: String,
        onResult: (Boolean, String, CamScanRecord?) -> Unit
    ) -> Unit,
    onAppendPages: (
        record: CamScanRecord,
        newImageUris: List<Uri>,
        onResult: (Boolean, String, CamScanRecord?) -> Unit
    ) -> Unit,
    onRenameScan: (
        record: CamScanRecord,
        newTitle: String,
        onResult: (Boolean, String, CamScanRecord?) -> Unit
    ) -> Unit,
    onRemovePage: (
        record: CamScanRecord,
        pageIndex: Int,
        onResult: (Boolean, String, CamScanRecord?) -> Unit
    ) -> Unit,
    onDeleteScan: (
        record: CamScanRecord,
        onResult: (Boolean, String) -> Unit
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var selectedRecordId by remember { mutableStateOf<Long?>(null) }
    val selectedRecord = remember(records, selectedRecordId) {
        selectedRecordId?.let { id -> records.firstOrNull { it.id == id } }
    }
    var searchQuery by remember { mutableStateOf("") }
    var isSaving by remember { mutableStateOf(false) }
    var isSharingCard by remember { mutableStateOf(false) }
    var pendingCapture by remember { mutableStateOf<PendingScanCapture?>(null) }
    var appendTargetRecord by remember { mutableStateOf<CamScanRecord?>(null) }
    var renameTargetRecord by remember { mutableStateOf<CamScanRecord?>(null) }

    fun handleIncomingScanUris(pageUris: List<Uri>, pdfUri: Uri?) {
        if (pageUris.isEmpty()) return
        val target = appendTargetRecord
        if (target != null) {
            appendTargetRecord = null
            isSaving = true
            onAppendPages(target, pageUris) { _, msg, _ ->
                isSaving = false
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        } else {
            pendingCapture = PendingScanCapture(pageUris = pageUris, pdfUri = pdfUri)
        }
    }

    val galleryPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(20)
    ) { uris ->
        if (uris.isNotEmpty()) {
            handleIncomingScanUris(uris, null)
        } else {
            appendTargetRecord = null
        }
    }

    val mlkitScannerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val scanResult = GmsDocumentScanningResult.fromActivityResultIntent(result.data)
            val pageUris = scanResult?.pages?.mapNotNull { it.imageUri }.orEmpty()
            val pdfUri = scanResult?.pdf?.uri
            if (pageUris.isNotEmpty()) {
                handleIncomingScanUris(pageUris, pdfUri)
            } else {
                appendTargetRecord = null
            }
        } else {
            appendTargetRecord = null
        }
    }

    fun launchDocumentCameraScanner(forAppendRecord: CamScanRecord? = null) {
        appendTargetRecord = forAppendRecord
        val activity = context.findHostActivity()
        if (activity == null) {
            galleryPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
            return
        }
        runCatching {
            val options = GmsDocumentScannerOptions.Builder()
                .setGalleryImportAllowed(true)
                .setPageLimit(30)
                .setResultFormats(
                    GmsDocumentScannerOptions.RESULT_FORMAT_JPEG,
                    GmsDocumentScannerOptions.RESULT_FORMAT_PDF
                )
                .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
                .build()
            val scanner = GmsDocumentScanning.getClient(options)
            scanner.getStartScanIntent(activity)
                .addOnSuccessListener { intentSender ->
                    mlkitScannerLauncher.launch(IntentSenderRequest.Builder(intentSender).build())
                }
                .addOnFailureListener {
                    Toast.makeText(
                        context,
                        if (isEn) {
                            "Document scanner service unavailable on this device, opening Gallery"
                        } else {
                            "Layanan Kamera Scan Google belum tersedia di HP ini, membuka Galeri"
                        },
                        Toast.LENGTH_SHORT
                    ).show()
                    galleryPickerLauncher.launch(
                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                    )
                }
        }.onFailure {
            galleryPickerLauncher.launch(
                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
            )
        }
    }

    LaunchedEffect(autoLaunchCamera) {
        if (autoLaunchCamera) {
            launchDocumentCameraScanner(null)
        }
    }

    val filteredRecords = remember(records, searchQuery) {
        val q = searchQuery.trim()
        if (q.isBlank()) records
        else records.filter {
            it.title.contains(q, ignoreCase = true) ||
                it.ownerLabel.contains(q, ignoreCase = true)
        }
    }

    Dialog(
        onDismissRequest = {
            if (selectedRecord != null) selectedRecordId = null else onDismiss()
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        ConfigureEdgeToEdgeDialogWindow(lightStatusBars = false, adjustSoftInput = true)
        val safeInsets = rememberEdgeToEdgeDialogSafeInsets()

        BackHandler {
            if (selectedRecord != null) {
                selectedRecordId = null
            } else {
                onDismiss()
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("sheet_cam_scanner"),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets(0, 0, 0, 0))
            ) {
                // Header gradien penuh atas (edge-to-edge)
                val statusTopModifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF115E59))
                Box(modifier = statusTopModifier) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(
                                androidx.compose.foundation.layout.WindowInsets(
                                    left = 0,
                                    top = safeInsets.getTop(androidx.compose.ui.platform.LocalDensity.current),
                                    right = 0,
                                    bottom = 0
                                )
                            )
                    ) {
                        val totalSizeText = CamScanHelper.formatFileSize(records.sumOf { it.totalSizeBytes })
                        PopupGradientHeader(
                            title = "Cam Scanner",
                            subtitle = if (isEn) {
                                "${records.size} document(s) • $totalSizeText (HD JPG & PDF)"
                            } else {
                                "${records.size} dokumen • $totalSizeText (JPG HD & PDF)"
                            },
                            icon = Icons.Default.DocumentScanner,
                            palette = PopupHeaderPalettes.TealOcean,
                            onDismiss = onDismiss,
                            closeContentDescription = if (isEn) "Close Cam Scanner" else "Tutup Cam Scanner",
                            closeTestTag = "btn_close_cam_scanner",
                            showDragHandle = false
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .windowInsetsPadding(
                            WindowInsets(
                                left = safeInsets.getLeft(
                                    androidx.compose.ui.platform.LocalDensity.current,
                                    androidx.compose.ui.unit.LayoutDirection.Ltr
                                ),
                                top = 0,
                                right = safeInsets.getRight(
                                    androidx.compose.ui.platform.LocalDensity.current,
                                    androidx.compose.ui.unit.LayoutDirection.Ltr
                                ),
                                bottom = safeInsets.getBottom(androidx.compose.ui.platform.LocalDensity.current)
                            )
                        ),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 640.dp)
                    ) {
                        if (selectedRecord != null) {
                            CamScanDetailView(
                                record = selectedRecord,
                                isEn = isEn,
                                isBusy = isSaving,
                                onBack = { selectedRecordId = null },
                                onAddFromCamera = { launchDocumentCameraScanner(selectedRecord) },
                                onAddFromGallery = {
                                    appendTargetRecord = selectedRecord
                                    galleryPickerLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                onRename = { renameTargetRecord = selectedRecord },
                                onRemovePage = { pageIdx ->
                                    isSaving = true
                                    onRemovePage(selectedRecord, pageIdx) { _, msg, updated ->
                                        isSaving = false
                                        if (updated == null) {
                                            selectedRecordId = null
                                        }
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    }
                                },
                                onDeleteDocument = {
                                    isSaving = true
                                    onDeleteScan(selectedRecord) { _, msg ->
                                        isSaving = false
                                        selectedRecordId = null
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    }
                                }
                            )
                        } else {
                            LazyColumn(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .testTag("list_cam_scanner_history"),
                                contentPadding = PaddingValues(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Kartu Utama Kamera Scanner + Pilih Galeri
                                item {
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(16.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDFA)),
                                        border = BorderStroke(1.dp, Color(0xFF99F6E4))
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(14.dp),
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(56.dp)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(Color.White),
                                                    contentAlignment = Alignment.Center
                                                ) {
                                                    Image(
                                                        painter = painterResource(id = R.drawable.img_menu_cam_scanner_1797433111442),
                                                        contentDescription = "Cam Scanner",
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = if (isEn) "Scan New Document" else "Scan Dokumen Baru",
                                                        fontSize = 15.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color(0xFF134E4A)
                                                    )
                                                    Text(
                                                        text = if (isEn) {
                                                            "Auto edge-crop & crisp enhancement. Export to HD JPG or PDF."
                                                        } else {
                                                            "Deteksi tepi kertas & perjelas teks otomatis. Bisa share JPG HD atau PDF."
                                                        },
                                                        fontSize = 11.5.sp,
                                                        color = Color(0xFF0F766E),
                                                        lineHeight = 15.5.sp
                                                    )
                                                }
                                            }

                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Button(
                                                    onClick = { launchDocumentCameraScanner(null) },
                                                    enabled = !isSaving,
                                                    modifier = Modifier
                                                        .weight(1.3f)
                                                        .heightIn(min = 48.dp)
                                                        .testTag("btn_cam_scanner_camera"),
                                                    shape = RoundedCornerShape(12.dp),
                                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E))
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.CameraAlt,
                                                        contentDescription = if (isEn) "Camera Scanner" else "Kamera Scanner",
                                                        modifier = Modifier.size(19.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Text(
                                                        text = if (isEn) "Camera Scan" else "Kamera Scan",
                                                        fontWeight = FontWeight.Bold,
                                                        fontSize = 12.5.sp
                                                    )
                                                }

                                                OutlinedButton(
                                                    onClick = {
                                                        appendTargetRecord = null
                                                        galleryPickerLauncher.launch(
                                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                        )
                                                    },
                                                    enabled = !isSaving,
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .heightIn(min = 48.dp)
                                                        .testTag("btn_cam_scanner_gallery"),
                                                    shape = RoundedCornerShape(12.dp),
                                                    border = BorderStroke(1.dp, Color(0xFF0F766E))
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.PhotoLibrary,
                                                        contentDescription = null,
                                                        tint = Color(0xFF0F766E),
                                                        modifier = Modifier.size(17.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(5.dp))
                                                    Text(
                                                        text = if (isEn) "Gallery" else "Galeri",
                                                        color = Color(0xFF0F766E),
                                                        fontWeight = FontWeight.SemiBold,
                                                        fontSize = 12.sp
                                                    )
                                                }
                                            }

                                            if (isSaving || isSharingCard) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    CircularProgressIndicator(
                                                        modifier = Modifier.size(16.dp),
                                                        strokeWidth = 2.dp
                                                    )
                                                    Text(
                                                        text = if (isEn) "Processing HD file..." else "Memproses file kualitas HD...",
                                                        fontSize = 11.5.sp,
                                                        color = Color(0xFF0F766E)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Judul & Pencarian Riwayat Scan
                                item {
                                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = if (isEn) "Scan History" else "Riwayat Scan",
                                                fontSize = 14.5.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFFE0F2FE)
                                            ) {
                                                Text(
                                                    text = "${records.size} ${if (isEn) "Files" else "Dokumen"}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF0369A1),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                                )
                                            }
                                        }

                                        if (records.isNotEmpty()) {
                                            OutlinedTextField(
                                                value = searchQuery,
                                                onValueChange = { searchQuery = it },
                                                placeholder = {
                                                    Text(
                                                        if (isEn) "Search scanned document..." else "Cari nama dokumen hasil scan...",
                                                        fontSize = 13.sp
                                                    )
                                                },
                                                leadingIcon = {
                                                    Icon(Icons.Default.Search, contentDescription = null)
                                                },
                                                trailingIcon = {
                                                    if (searchQuery.isNotEmpty()) {
                                                        IconButton(
                                                            onClick = { searchQuery = "" },
                                                            modifier = Modifier.size(48.dp)
                                                        ) {
                                                            Icon(
                                                                Icons.Default.Clear,
                                                                contentDescription = if (isEn) "Clear search" else "Hapus pencarian"
                                                            )
                                                        }
                                                    }
                                                },
                                                singleLine = true,
                                                shape = RoundedCornerShape(12.dp),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("input_cam_scanner_search")
                                            )
                                        }
                                    }
                                }

                                if (filteredRecords.isEmpty()) {
                                    item {
                                        Card(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("empty_cam_scanner_history"),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                        ) {
                                            Column(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(24.dp),
                                                horizontalAlignment = Alignment.CenterHorizontally,
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Surface(
                                                    shape = CircleShape,
                                                    color = Color(0xFF0F766E).copy(alpha = 0.10f),
                                                    modifier = Modifier.size(56.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Icon(
                                                            imageVector = Icons.Default.DocumentScanner,
                                                            contentDescription = null,
                                                            tint = Color(0xFF0F766E),
                                                            modifier = Modifier.size(28.dp)
                                                        )
                                                    }
                                                }
                                                Text(
                                                    text = if (searchQuery.isNotBlank()) {
                                                        if (isEn) "No matching scan found" else "Tidak ada hasil scan yang cocok"
                                                    } else if (isEn) {
                                                        "No Scan History Yet"
                                                    } else {
                                                        "Belum Ada Riwayat Scan"
                                                    },
                                                    fontSize = 14.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Text(
                                                    text = if (isEn) {
                                                        "Tap Camera Scan above to capture letters, ID cards, receipts, or medical notes in HD."
                                                    } else {
                                                        "Tekan Kamera Scan di atas untuk memindai surat, KK/KTP, kuitansi, atau berkas kesehatan berkualitas HD."
                                                    },
                                                    fontSize = 11.5.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    lineHeight = 16.sp
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    items(filteredRecords, key = { it.id }) { item ->
                                        CamScanHistoryItemCard(
                                            record = item,
                                            isEn = isEn,
                                            isBusy = isSharingCard,
                                            onOpenDetail = { selectedRecordId = item.id },
                                            onQuickShareJpgHd = {
                                                scope.launch {
                                                    isSharingCard = true
                                                    try {
                                                        val pages = item.getPagePathsList()
                                                        val files = CamScannerFileHelper.prepareShareableJpgFiles(
                                                            context = context,
                                                            title = item.title,
                                                            pagePaths = pages
                                                        )
                                                        CamScannerFileHelper.launchShareJpgs(context, files, item.title, isEn)
                                                    } finally {
                                                        isSharingCard = false
                                                    }
                                                }
                                            },
                                            onQuickSharePdf = {
                                                scope.launch {
                                                    isSharingCard = true
                                                    try {
                                                        val pdfFile = CamScannerFileHelper.ensureOrBuildPdfFile(
                                                            context = context,
                                                            title = item.title,
                                                            pagePaths = item.getPagePathsList(),
                                                            existingPdfPath = item.pdfPath,
                                                            compactMode = false,
                                                            forShareCache = true
                                                        )
                                                        if (pdfFile != null) {
                                                            CamScannerFileHelper.launchSharePdf(context, pdfFile, item.title, isEn)
                                                        } else {
                                                            Toast.makeText(
                                                                context,
                                                                if (isEn) "Failed to build PDF" else "Gagal membuat PDF",
                                                                Toast.LENGTH_SHORT
                                                            ).show()
                                                        }
                                                    } finally {
                                                        isSharingCard = false
                                                    }
                                                }
                                            }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            pendingCapture?.let { capture ->
                val defaultTitle = remember(capture, isEn) {
                    val fmt = SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(Date())
                    if (isEn) "Scan $fmt" else "Scan Dokumen $fmt"
                }
                CamScanTitlePromptDialog(
                    initialTitle = defaultTitle,
                    pageCount = capture.pageUris.size,
                    isRenameMode = false,
                    isEn = isEn,
                    onConfirm = { chosenTitle ->
                        pendingCapture = null
                        isSaving = true
                        onSaveNewScan(
                            chosenTitle,
                            capture.pageUris,
                            capture.pdfUri,
                            ownerRole,
                            ownerLabel
                        ) { ok, msg, saved ->
                            isSaving = false
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            if (ok && saved != null) {
                                selectedRecordId = saved.id
                            }
                        }
                    },
                    onDismiss = { pendingCapture = null }
                )
            }

            renameTargetRecord?.let { target ->
                CamScanTitlePromptDialog(
                    initialTitle = target.title,
                    pageCount = target.pageCount,
                    isRenameMode = true,
                    isEn = isEn,
                    onConfirm = { newTitle ->
                        renameTargetRecord = null
                        onRenameScan(target, newTitle) { _, msg, _ ->
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }
                    },
                    onDismiss = { renameTargetRecord = null }
                )
            }
        }
    }

}

@Composable
private fun CamScanHistoryItemCard(
    record: CamScanRecord,
    isEn: Boolean,
    isBusy: Boolean,
    onOpenDetail: () -> Unit,
    onQuickShareJpgHd: () -> Unit,
    onQuickSharePdf: () -> Unit
) {
    val context = LocalContext.current
    val pages = remember(record.pagePathsJson) { record.getPagePathsList() }
    val thumbFile = remember(pages) { pages.firstOrNull()?.let { File(it) }?.takeIf { it.exists() } }
    val dateLabel = remember(record.updatedAt) {
        SimpleDateFormat("dd MMM yyyy • HH:mm", Locale.getDefault()).format(Date(record.updatedAt))
    }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
            .testTag("card_cam_scan_${record.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 58.dp, height = 74.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFFF1F5F9)),
                    contentAlignment = Alignment.Center
                ) {
                    if (thumbFile != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(context)
                                .data(thumbFile)
                                .crossfade(true)
                                .build(),
                            contentDescription = record.title,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.DocumentScanner,
                            contentDescription = null,
                            tint = Color(0xFF0F766E)
                        )
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = record.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFCCFBF1)
                        ) {
                            Text(
                                text = "${record.pageCount} ${if (isEn) "Pages" else "Hal"}",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F766E),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFE0F2FE)
                        ) {
                            Text(
                                text = CamScanHelper.formatFileSize(record.totalSizeBytes),
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0369A1),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = dateLabel,
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onQuickShareJpgHd,
                    enabled = pages.isNotEmpty() && !isBusy,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_card_share_jpg_${record.id}"),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    border = BorderStroke(1.dp, Color(0xFF0F766E).copy(alpha = 0.45f))
                ) {
                    Icon(
                        imageVector = Icons.Default.Image,
                        contentDescription = null,
                        tint = Color(0xFF0F766E),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Share JPG HD",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F766E),
                        maxLines = 1
                    )
                }

                OutlinedButton(
                    onClick = onQuickSharePdf,
                    enabled = pages.isNotEmpty() && !isBusy,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("btn_card_share_pdf_${record.id}"),
                    shape = RoundedCornerShape(10.dp),
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                    border = BorderStroke(1.dp, Color(0xFF0369A1).copy(alpha = 0.45f))
                ) {
                    Icon(
                        imageVector = Icons.Default.PictureAsPdf,
                        contentDescription = null,
                        tint = Color(0xFF0369A1),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = "Share PDF",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0369A1),
                        maxLines = 1
                    )
                }
            }
        }
    }
}
