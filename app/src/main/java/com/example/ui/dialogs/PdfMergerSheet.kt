package com.example.ui.dialogs

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.MergeType
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.CamScanRecord
import com.example.ui.components.ConfigureEdgeToEdgeDialogWindow
import com.example.ui.components.PopupGradientHeader
import com.example.ui.components.PopupHeaderPalettes
import com.example.ui.components.rememberEdgeToEdgeDialogSafeInsets
import com.example.util.CamScannerFileHelper
import com.example.util.PdfMergeOutputResult
import com.example.util.PdfMergeSourceItem
import com.example.util.PdfMergerHelper
import kotlinx.coroutines.launch
import java.io.File

@Composable
fun PdfMergerSheet(
    camScanRecords: List<CamScanRecord> = emptyList(),
    isEn: Boolean = false,
    initialItems: List<PdfMergeSourceItem> = emptyList(),
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var sourceItems by remember { mutableStateOf(initialItems) }
    var outputFileName by remember { mutableStateOf(PdfMergerHelper.defaultMergedFileName()) }
    var isInspecting by remember { mutableStateOf(false) }
    var isMerging by remember { mutableStateOf(false) }
    var progressProcessed by remember { mutableIntStateOf(0) }
    var progressTotal by remember { mutableIntStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var mergeResult by remember { mutableStateOf<PdfMergeOutputResult?>(null) }
    var showCamScannerPicker by remember { mutableStateOf(false) }

    val availableCamScanPdfs = remember(camScanRecords) {
        camScanRecords.filter { rec ->
            rec.pdfPath.isNotBlank() && File(rec.pdfPath).let { it.exists() && it.length() > 0L }
        }
    }

    val pdfPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        scope.launch {
            isInspecting = true
            errorMessage = null
            val added = mutableListOf<PdfMergeSourceItem>()
            val failures = mutableListOf<String>()
            uris.forEach { uri ->
                val result = PdfMergerHelper.inspectPdfUri(context, uri, isEn)
                result.onSuccess { item ->
                    added.add(item)
                }.onFailure { err ->
                    failures.add(
                        err.message ?: if (isEn) "Failed to inspect PDF." else "Gagal membaca file PDF."
                    )
                }
            }
            if (added.isNotEmpty()) {
                sourceItems = sourceItems + added
                mergeResult = null
            }
            if (failures.isNotEmpty()) {
                errorMessage = failures.first()
            }
            isInspecting = false
        }
    }

    val totalPages = remember(sourceItems) { sourceItems.sumOf { it.pageCount } }
    val totalSizeBytes = remember(sourceItems) { sourceItems.sumOf { it.sizeBytes } }

    Dialog(
        onDismissRequest = { if (!isMerging) onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        ConfigureEdgeToEdgeDialogWindow(lightStatusBars = false, adjustSoftInput = true)
        val safeInsets = rememberEdgeToEdgeDialogSafeInsets()
        val density = LocalDensity.current

        BackHandler {
            when {
                showCamScannerPicker -> showCamScannerPicker = false
                !isMerging -> onDismiss()
            }
        }

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("sheet_pdf_merger"),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets(0, 0, 0, 0))
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF991B1B))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(
                                WindowInsets(
                                    left = 0,
                                    top = safeInsets.getTop(density),
                                    right = 0,
                                    bottom = 0
                                )
                            )
                    ) {
                        PopupGradientHeader(
                            title = "PDF Merger",
                            subtitle = if (isEn) {
                                "Local PDF Merge • Saved Only to Device"
                            } else {
                                "Gabung PDF Lokal • Tanpa Simpan Database"
                            },
                            icon = Icons.Default.PictureAsPdf,
                            palette = PopupHeaderPalettes.CrimsonRed,
                            onDismiss = { if (!isMerging) onDismiss() },
                            closeContentDescription = if (isEn) "Close PDF Merger" else "Tutup PDF Merger",
                            closeTestTag = "btn_close_pdf_merger",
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
                                left = safeInsets.getLeft(density, LayoutDirection.Ltr),
                                top = 0,
                                right = safeInsets.getRight(density, LayoutDirection.Ltr),
                                bottom = safeInsets.getBottom(density)
                            )
                        ),
                    contentAlignment = Alignment.TopCenter
                ) {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 640.dp)
                            .testTag("list_pdf_merger_content"),
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("banner_pdf_merger_local_only"),
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFFFF1F2),
                                border = BorderStroke(1.dp, Color(0xFFFECACA))
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = CircleShape,
                                        color = Color(0xFFDC2626).copy(alpha = 0.12f),
                                        modifier = Modifier.size(36.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = Icons.Default.PhoneAndroid,
                                                contentDescription = null,
                                                tint = Color(0xFFB91C1C),
                                                modifier = Modifier.size(19.dp)
                                            )
                                        }
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isEn) "Device-Only Storage" else "Hanya Tersimpan di Perangkat",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF7F1D1D)
                                        )
                                        Text(
                                            text = if (isEn) {
                                                "Merged PDFs are downloaded directly to Download/WaliAsuhCare on this phone and never stored in any database."
                                            } else {
                                                "Hasil gabungan langsung didownload ke folder Download/WaliAsuhCare di HP masing-masing & tidak disimpan di database."
                                            },
                                            fontSize = 11.sp,
                                            lineHeight = 15.sp,
                                            color = Color(0xFF991B1B)
                                        )
                                    }
                                }
                            }
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = if (isEn) "Add PDF Files" else "Tambah File PDF",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Button(
                                            onClick = {
                                                pdfPickerLauncher.launch(arrayOf("application/pdf"))
                                            },
                                            enabled = !isMerging && !isInspecting,
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                                .testTag("btn_pdf_merger_pick_files"),
                                            shape = RoundedCornerShape(12.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = Color(0xFFDC2626),
                                                contentColor = Color.White
                                            )
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.FolderOpen,
                                                contentDescription = null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isEn) "Pick PDFs" else "Pilih PDF HP",
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }

                                        if (availableCamScanPdfs.isNotEmpty()) {
                                            OutlinedButton(
                                                onClick = { showCamScannerPicker = true },
                                                enabled = !isMerging && !isInspecting,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("btn_pdf_merger_pick_scan"),
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, Color(0xFF0F766E))
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DocumentScanner,
                                                    contentDescription = null,
                                                    tint = Color(0xFF0F766E),
                                                    modifier = Modifier.size(17.dp)
                                                )
                                                Spacer(modifier = Modifier.width(5.dp))
                                                Text(
                                                    text = if (isEn) "Cam Scanner" else "Cam Scanner",
                                                    color = Color(0xFF0F766E),
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }

                                    if (isInspecting) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(16.dp),
                                                strokeWidth = 2.dp
                                            )
                                            Text(
                                                text = if (isEn) "Reading selected PDF..." else "Membaca file PDF yang dipilih...",
                                                fontSize = 11.5.sp,
                                                color = Color(0xFFB91C1C)
                                            )
                                        }
                                    }

                                    errorMessage?.let { err ->
                                        Surface(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("text_pdf_merger_error"),
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFFFEF2F2),
                                            border = BorderStroke(1.dp, Color(0xFFFCA5A5))
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ErrorOutline,
                                                    contentDescription = null,
                                                    tint = Color(0xFFDC2626),
                                                    modifier = Modifier.size(18.dp)
                                                )
                                                Text(
                                                    text = err,
                                                    fontSize = 11.5.sp,
                                                    color = Color(0xFF991B1B),
                                                    modifier = Modifier.weight(1f)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        mergeResult?.let { result ->
                            item {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("card_pdf_merger_success"),
                                    shape = RoundedCornerShape(16.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
                                    border = BorderStroke(1.dp, Color(0xFF6EE7B7))
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = Color(0xFF059669),
                                                modifier = Modifier.size(38.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Icon(
                                                        imageVector = Icons.Default.CheckCircle,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(22.dp)
                                                    )
                                                }
                                            }
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = if (isEn) {
                                                        "Merged & Downloaded to Device!"
                                                    } else {
                                                        "PDF Berhasil Digabung & Didownload!"
                                                    },
                                                    fontSize = 13.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color(0xFF065F46)
                                                )
                                                Text(
                                                    text = if (isEn) {
                                                        "${result.totalFilesMerged} files • ${result.totalPages} pages • ${PdfMergerHelper.formatFileSize(result.outputSizeBytes)}"
                                                    } else {
                                                        "${result.totalFilesMerged} file • ${result.totalPages} halaman • ${PdfMergerHelper.formatFileSize(result.outputSizeBytes)}"
                                                    },
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF047857)
                                                )
                                            }
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color.White.copy(alpha = 0.8f),
                                            border = BorderStroke(1.dp, Color(0xFFA7F3D0))
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DownloadDone,
                                                    contentDescription = null,
                                                    tint = Color(0xFF047857),
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Text(
                                                    text = result.savedLocationLabel,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = Color(0xFF064E3B),
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Button(
                                                onClick = {
                                                    CamScannerFileHelper.openPdfPreview(
                                                        context = context,
                                                        pdfFile = result.cachePdfFile,
                                                        isEn = isEn
                                                    )
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("btn_pdf_merger_open_result"),
                                                shape = RoundedCornerShape(12.dp),
                                                colors = ButtonDefaults.buttonColors(
                                                    containerColor = Color(0xFF059669),
                                                    contentColor = Color.White
                                                )
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.PictureAsPdf,
                                                    contentDescription = null,
                                                    modifier = Modifier.size(17.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (isEn) "Open PDF" else "Buka PDF",
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }

                                            OutlinedButton(
                                                onClick = {
                                                    CamScannerFileHelper.launchSharePdf(
                                                        context = context,
                                                        pdfFile = result.cachePdfFile,
                                                        title = result.fileName.removeSuffix(".pdf"),
                                                        isEn = isEn
                                                    )
                                                },
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("btn_pdf_merger_share_result"),
                                                shape = RoundedCornerShape(12.dp),
                                                border = BorderStroke(1.dp, Color(0xFF059669))
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Share,
                                                    contentDescription = null,
                                                    tint = Color(0xFF047857),
                                                    modifier = Modifier.size(17.dp)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (isEn) "Share" else "Bagikan",
                                                    color = Color(0xFF047857),
                                                    fontSize = 12.5.sp,
                                                    fontWeight = FontWeight.Bold
                                                )
                                            }
                                        }

                                        TextButton(
                                            onClick = {
                                                sourceItems = emptyList()
                                                mergeResult = null
                                                errorMessage = null
                                                outputFileName = PdfMergerHelper.defaultMergedFileName()
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 48.dp)
                                                .testTag("btn_pdf_merger_reset")
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Refresh,
                                                contentDescription = null,
                                                tint = Color(0xFF047857),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isEn) "Merge Another Document" else "Gabung Dokumen Lain",
                                                color = Color(0xFF047857),
                                                fontWeight = FontWeight.SemiBold,
                                                fontSize = 12.sp
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    Text(
                                        text = if (isEn) {
                                            "Merge Order (${sourceItems.size})"
                                        } else {
                                            "Urutan Gabungan PDF (${sourceItems.size})"
                                        },
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    if (sourceItems.isNotEmpty()) {
                                        Text(
                                            text = if (isEn) {
                                                "$totalPages total page(s) • ${PdfMergerHelper.formatFileSize(totalSizeBytes)}"
                                            } else {
                                                "Total $totalPages halaman • ${PdfMergerHelper.formatFileSize(totalSizeBytes)}"
                                            },
                                            fontSize = 11.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }

                                if (sourceItems.isNotEmpty() && !isMerging) {
                                    TextButton(
                                        onClick = {
                                            sourceItems = emptyList()
                                            mergeResult = null
                                            errorMessage = null
                                        },
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("btn_pdf_merger_clear")
                                    ) {
                                        Text(
                                            text = if (isEn) "Clear" else "Bersihkan",
                                            color = Color(0xFFDC2626),
                                            fontWeight = FontWeight.SemiBold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                        }

                        if (sourceItems.isEmpty()) {
                            item {
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("empty_pdf_merger_queue"),
                                    shape = RoundedCornerShape(16.dp),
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
                                            color = Color(0xFFDC2626).copy(alpha = 0.10f),
                                            modifier = Modifier.size(54.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.MergeType,
                                                    contentDescription = null,
                                                    tint = Color(0xFFDC2626),
                                                    modifier = Modifier.size(28.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = if (isEn) "No PDF Files Selected" else "Belum Ada File PDF Dipilih",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Text(
                                            text = if (isEn) {
                                                "Tap Pick PDFs above to select 2 or more PDF files from your device, arrange the order, and download immediately."
                                            } else {
                                                "Ketuk tombol Pilih PDF HP di atas untuk memilih 2 atau lebih file PDF, atur urutannya, lalu gabungkan & download."
                                            },
                                            fontSize = 11.5.sp,
                                            lineHeight = 16.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        } else {
                            itemsIndexed(
                                items = sourceItems,
                                key = { _, item -> item.id }
                            ) { index, item ->
                                PdfMergeQueueItemCard(
                                    index = index,
                                    totalCount = sourceItems.size,
                                    item = item,
                                    isEn = isEn,
                                    enabled = !isMerging,
                                    onMoveUp = {
                                        sourceItems = PdfMergerHelper.moveItem(sourceItems, index, index - 1)
                                        mergeResult = null
                                    },
                                    onMoveDown = {
                                        sourceItems = PdfMergerHelper.moveItem(sourceItems, index, index + 1)
                                        mergeResult = null
                                    },
                                    onRemove = {
                                        sourceItems = sourceItems.filterNot { it.id == item.id }
                                        mergeResult = null
                                    }
                                )
                            }
                        }

                        item {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    OutlinedTextField(
                                        value = outputFileName,
                                        onValueChange = { outputFileName = it },
                                        enabled = !isMerging,
                                        singleLine = true,
                                        label = {
                                            Text(
                                                if (isEn) "Output File Name" else "Nama File Hasil PDF"
                                            )
                                        },
                                        suffix = {
                                            Text(
                                                text = ".pdf",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        },
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("input_pdf_merger_filename")
                                    )

                                    if (isMerging) {
                                        val fraction = if (progressTotal > 0) {
                                            (progressProcessed.toFloat() / progressTotal.toFloat()).coerceIn(0f, 1f)
                                        } else {
                                            0f
                                        }
                                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                            LinearProgressIndicator(
                                                progress = { fraction },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(6.dp)
                                                    .clip(RoundedCornerShape(4.dp)),
                                                color = Color(0xFFDC2626)
                                            )
                                            Text(
                                                text = if (isEn) {
                                                    "Merging page $progressProcessed of $progressTotal..."
                                                } else {
                                                    "Menggabungkan halaman $progressProcessed dari $progressTotal..."
                                                },
                                                fontSize = 11.5.sp,
                                                color = Color(0xFFB91C1C),
                                                fontWeight = FontWeight.SemiBold
                                            )
                                        }
                                    }

                                    if (sourceItems.size == 1 && !isMerging) {
                                        Text(
                                            text = if (isEn) {
                                                "Add at least 1 more PDF file to start merging."
                                            } else {
                                                "Tambahkan minimal 1 file PDF lagi untuk menggabungkan."
                                            },
                                            fontSize = 11.5.sp,
                                            color = Color(0xFFB45309),
                                            fontWeight = FontWeight.Medium
                                        )
                                    }

                                    Button(
                                        onClick = {
                                            scope.launch {
                                                isMerging = true
                                                errorMessage = null
                                                progressProcessed = 0
                                                progressTotal = sourceItems.sumOf { it.pageCount.coerceAtLeast(1) }
                                                val result = PdfMergerHelper.mergePdfsToDevice(
                                                    context = context,
                                                    sources = sourceItems,
                                                    outputBaseName = outputFileName,
                                                    isEn = isEn,
                                                    onProgress = { done, total ->
                                                        progressProcessed = done
                                                        progressTotal = total
                                                    }
                                                )
                                                result.onSuccess { merged ->
                                                    mergeResult = merged
                                                    Toast.makeText(
                                                        context,
                                                        if (isEn) {
                                                            "Downloaded: ${merged.savedLocationLabel}"
                                                        } else {
                                                            "Berhasil didownload: ${merged.savedLocationLabel}"
                                                        },
                                                        Toast.LENGTH_LONG
                                                    ).show()
                                                }.onFailure { err ->
                                                    errorMessage = err.message ?: if (isEn) {
                                                        "Failed to merge PDFs."
                                                    } else {
                                                        "Gagal menggabungkan file PDF."
                                                    }
                                                }
                                                isMerging = false
                                            }
                                        },
                                        enabled = sourceItems.size >= 2 && !isMerging && !isInspecting,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 50.dp)
                                            .testTag("btn_pdf_merger_execute"),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = Color(0xFFB91C1C),
                                            contentColor = Color.White
                                        )
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.MergeType,
                                            contentDescription = null,
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text(
                                            text = if (isMerging) {
                                                if (isEn) "Merging PDFs..." else "Menggabungkan PDF..."
                                            } else if (isEn) {
                                                "Merge & Download PDF"
                                            } else {
                                                "Gabungkan & Download PDF"
                                            },
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                    }
                                }
                            }
                        }

                        item { Spacer(modifier = Modifier.height(12.dp)) }
                    }
                }
            }
        }
    }

    if (showCamScannerPicker) {
        CamScannerPdfPickerDialog(
            records = availableCamScanPdfs,
            isEn = isEn,
            onSelectRecord = { record ->
                showCamScannerPicker = false
                scope.launch {
                    isInspecting = true
                    errorMessage = null
                    PdfMergerHelper.inspectLocalPdfFile(
                        file = File(record.pdfPath),
                        displayTitle = record.title.ifBlank { "Scan Dokumen" },
                        isFromCamScanner = true,
                        isEn = isEn
                    ).onSuccess { item ->
                        sourceItems = sourceItems + item
                        mergeResult = null
                    }.onFailure { err ->
                        errorMessage = err.message
                    }
                    isInspecting = false
                }
            },
            onDismiss = { showCamScannerPicker = false }
        )
    }
}

@Composable
private fun PdfMergeQueueItemCard(
    index: Int,
    totalCount: Int,
    item: PdfMergeSourceItem,
    isEn: Boolean,
    enabled: Boolean,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
    onRemove: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_pdf_merger_item_$index"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 12.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = Color(0xFFFEE2E2),
                modifier = Modifier.size(34.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${index + 1}",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFFB91C1C)
                    )
                }
            }

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.displayName,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (item.isFromCamScanner) Color(0xFFCCFBF1) else Color(0xFFE0E7FF)
                    ) {
                        Text(
                            text = if (item.isFromCamScanner) {
                                "Cam Scanner"
                            } else if (isEn) {
                                "Device PDF"
                            } else {
                                "PDF HP"
                            },
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (item.isFromCamScanner) Color(0xFF0F766E) else Color(0xFF3730A3),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = "${item.pageCount} ${if (isEn) "pg" else "Hal"} • ${PdfMergerHelper.formatFileSize(item.sizeBytes)}",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(
                    onClick = onMoveUp,
                    enabled = enabled && index > 0,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_pdf_merger_up_$index")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowUpward,
                        contentDescription = if (isEn) "Move up" else "Naikkan urutan",
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(
                    onClick = onMoveDown,
                    enabled = enabled && index < totalCount - 1,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_pdf_merger_down_$index")
                ) {
                    Icon(
                        imageVector = Icons.Default.ArrowDownward,
                        contentDescription = if (isEn) "Move down" else "Turunkan urutan",
                        modifier = Modifier.size(19.dp)
                    )
                }
                IconButton(
                    onClick = onRemove,
                    enabled = enabled,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_pdf_merger_remove_$index")
                ) {
                    Icon(
                        imageVector = Icons.Default.DeleteOutline,
                        contentDescription = if (isEn) "Remove PDF" else "Hapus PDF dari daftar",
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(19.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun CamScannerPdfPickerDialog(
    records: List<CamScanRecord>,
    isEn: Boolean,
    onSelectRecord: (CamScanRecord) -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEn) "Select Cam Scanner PDF" else "Pilih PDF dari Cam Scanner",
                fontWeight = FontWeight.ExtraBold,
                fontSize = 16.sp
            )
        },
        text = {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 320.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(records, key = { it.id }) { record ->
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onSelectRecord(record) }
                            .testTag("item_cam_scanner_pdf_${record.id}"),
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = null,
                                tint = Color(0xFF0F766E),
                                modifier = Modifier.size(20.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = record.title.ifBlank { "Scan Dokumen" },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${record.pageCount} ${if (isEn) "pages" else "halaman"} • ${PdfMergerHelper.formatFileSize(File(record.pdfPath).length())}",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = Color(0xFF0F766E),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Text(if (isEn) "Close" else "Tutup")
            }
        }
    )
}
