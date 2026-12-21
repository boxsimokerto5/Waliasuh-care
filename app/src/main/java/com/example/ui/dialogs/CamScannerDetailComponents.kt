package com.example.ui.dialogs

import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import com.example.ui.components.ConfigureEdgeToEdgeDialogWindow
import com.example.ui.components.rememberEdgeToEdgeDialogSafeInsets
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.OpenInNew
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.data.model.CamScanHelper
import com.example.data.model.CamScanRecord
import com.example.util.CamScannerFileHelper
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CamScanTitlePromptDialog(
    initialTitle: String,
    pageCount: Int,
    isRenameMode: Boolean = false,
    isEn: Boolean,
    onConfirm: (String) -> Unit,
    onDismiss: () -> Unit
) {
    var titleText by remember(initialTitle) { mutableStateOf(initialTitle) }
    val presets = remember(isEn) {
        if (isEn) {
            listOf("Letter", "ID / Family Card", "Receipt", "Medical Note", "Report Card")
        } else {
            listOf("Surat", "KK / KTP", "Kuitansi", "Rujukan Medis", "Rapor")
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        modifier = Modifier.testTag("dialog_cam_scan_title"),
        title = {
            Text(
                text = when {
                    isRenameMode && isEn -> "Rename Document"
                    isRenameMode -> "Ubah Nama Dokumen"
                    isEn -> "Save Scanned Document ($pageCount page)"
                    else -> "Simpan Hasil Scan ($pageCount Halaman)"
                },
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = titleText,
                    onValueChange = { titleText = it },
                    label = { Text(if (isEn) "Document name" else "Nama dokumen") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_cam_scan_title")
                )
                if (!isRenameMode) {
                    Text(
                        text = if (isEn) "Quick label presets:" else "Pilihan label cepat:",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        presets.forEach { preset ->
                            FilterChip(
                                selected = titleText.startsWith(preset, ignoreCase = true),
                                onClick = {
                                    val stamp = SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(Date())
                                    titleText = "$preset - $stamp"
                                },
                                label = { Text(preset, fontSize = 11.sp) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(titleText) },
                enabled = titleText.isNotBlank(),
                modifier = Modifier.testTag("btn_confirm_cam_scan_title")
            ) {
                Text(if (isEn) "Save" else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isEn) "Cancel" else "Batal")
            }
        }
    )
}

@Composable
fun CamScanDetailView(
    record: CamScanRecord,
    isEn: Boolean,
    isBusy: Boolean,
    onBack: () -> Unit,
    onAddFromCamera: () -> Unit,
    onAddFromGallery: () -> Unit,
    onRename: () -> Unit,
    onRemovePage: (Int) -> Unit,
    onDeleteDocument: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val pagePaths = remember(record.pagePathsJson) { record.getPagePathsList() }
    var selectedPageIdx by remember(record.id, pagePaths.size) {
        mutableIntStateOf(0.coerceAtMost((pagePaths.size - 1).coerceAtLeast(0)))
    }
    var fullscreenZoomIndex by remember { mutableStateOf<Int?>(null) }
    var isExporting by remember { mutableStateOf(false) }
    var confirmDeleteDoc by remember { mutableStateOf(false) }
    var confirmDeletePageIdx by remember { mutableStateOf<Int?>(null) }

    val dateLabel = remember(record.updatedAt) {
        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(record.updatedAt))
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("cam_scan_detail_view"),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Bar atas kembali + judul + aksi ubah nama & hapus
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color(0xFFCBD5E1))
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_cam_scan_detail_back")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = if (isEn) "Back to history" else "Kembali ke riwayat"
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = record.title,
                            fontSize = 15.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${pagePaths.size} ${if (isEn) "pages" else "halaman"} • ${CamScanHelper.formatFileSize(record.totalSizeBytes)} • $dateLabel",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onRename,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_cam_scan_rename")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = if (isEn) "Rename" else "Ubah nama",
                            tint = Color(0xFF0F766E)
                        )
                    }
                    IconButton(
                        onClick = { confirmDeleteDoc = true },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_cam_scan_delete")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = if (isEn) "Delete document" else "Hapus dokumen",
                            tint = Color(0xFFDC2626)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onAddFromCamera,
                        enabled = !isBusy && !isExporting,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_cam_scan_add_camera"),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddAPhoto,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "Add Page (Cam)" else "Tambah (Kamera)",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    OutlinedButton(
                        onClick = onAddFromGallery,
                        enabled = !isBusy && !isExporting,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_cam_scan_add_gallery"),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "Add Gallery" else "Tambah Galeri",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }

        // Daftar Halaman Scan (Ketuk untuk Zoom HD)
        if (pagePaths.isNotEmpty()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0))
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isEn) {
                            "Scanned Pages (Tap to zoom HD)"
                        } else {
                            "Halaman Dokumen (Ketuk untuk perbesar HD)"
                        },
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        contentPadding = PaddingValues(vertical = 2.dp)
                    ) {
                        itemsIndexed(pagePaths) { idx, path ->
                            val file = File(path)
                            val sizeLabel = CamScanHelper.formatFileSize(if (file.exists()) file.length() else 0L)
                            val isSelected = idx == selectedPageIdx
                            Box(
                                modifier = Modifier
                                    .width(126.dp)
                                    .height(172.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .border(
                                        width = if (isSelected) 2.dp else 1.dp,
                                        color = if (isSelected) Color(0xFF0F766E) else Color(0xFFCBD5E1),
                                        shape = RoundedCornerShape(12.dp)
                                    )
                                    .background(Color(0xFFF8FAFC))
                                    .clickable {
                                        selectedPageIdx = idx
                                        fullscreenZoomIndex = idx
                                    }
                                    .testTag("cam_scan_page_thumb_$idx")
                            ) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context)
                                        .data(file)
                                        .crossfade(true)
                                        .build(),
                                    contentDescription = "Halaman ${idx + 1}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .fillMaxWidth()
                                        .background(Color.Black.copy(alpha = 0.62f))
                                        .padding(horizontal = 6.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = "Hal ${idx + 1} • $sizeLabel",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        maxLines = 1
                                    )
                                }
                                Surface(
                                    shape = CircleShape,
                                    color = Color(0xFF0F172A).copy(alpha = 0.72f),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(5.dp)
                                        .size(26.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.ZoomIn,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                    }
                                }
                                Box(
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .minimumInteractiveComponentSize()
                                        .size(32.dp)
                                        .padding(4.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFDC2626).copy(alpha = 0.9f))
                                        .clickable { confirmDeletePageIdx = idx }
                                        .testTag("btn_remove_cam_page_$idx"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = if (isEn) "Remove page ${idx + 1}" else "Hapus halaman ${idx + 1}",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Panel Bagikan JPG Kualitas HD & PDF + Simpan ke HP
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color(0xFF99F6E4))
        ) {
            Column(
                modifier = Modifier.padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        tint = Color(0xFF0F766E),
                        modifier = Modifier.size(19.dp)
                    )
                    Text(
                        text = if (isEn) "Share & Export Options" else "Pilihan Share & Simpan Dokumen",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    if (isExporting) {
                        Spacer(modifier = Modifier.weight(1f))
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    }
                }

                // Share JPG Kualitas HD
                Button(
                    onClick = {
                        scope.launch {
                            isExporting = true
                            try {
                                val files = CamScannerFileHelper.prepareShareableJpgFiles(
                                    context = context,
                                    title = record.title,
                                    pagePaths = pagePaths,
                                    singlePageIndex = null
                                )
                                CamScannerFileHelper.launchShareJpgs(context, files, record.title, isEn)
                            } finally {
                                isExporting = false
                            }
                        }
                    },
                    enabled = pagePaths.isNotEmpty() && !isExporting,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_share_cam_jpg_hd"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E))
                ) {
                    Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    val sizeText = CamScanHelper.formatFileSize(record.totalSizeBytes)
                    Text(
                        text = if (pagePaths.size > 1) {
                            if (isEn) "Share All HD JPG (${pagePaths.size} pages • $sizeText)"
                            else "Share JPG Kualitas HD (${pagePaths.size} Hal • $sizeText)"
                        } else {
                            if (isEn) "Share HD JPG ($sizeText)" else "Share JPG Kualitas HD ($sizeText)"
                        },
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp
                    )
                }

                if (pagePaths.size > 1) {
                    val curFile = File(pagePaths[selectedPageIdx])
                    val curSize = CamScanHelper.formatFileSize(if (curFile.exists()) curFile.length() else 0L)
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                isExporting = true
                                try {
                                    val files = CamScannerFileHelper.prepareShareableJpgFiles(
                                        context = context,
                                        title = record.title,
                                        pagePaths = pagePaths,
                                        singlePageIndex = selectedPageIdx
                                    )
                                    CamScannerFileHelper.launchShareJpgs(context, files, record.title, isEn)
                                } finally {
                                    isExporting = false
                                }
                            }
                        },
                        enabled = !isExporting,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_share_cam_jpg_single"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEn) {
                                "Share Page ${selectedPageIdx + 1} Only (HD JPG • $curSize)"
                            } else {
                                "Share Halaman ${selectedPageIdx + 1} Saja (JPG HD • $curSize)"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                HorizontalDivider()

                // Share PDF HD & Ringkas
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            scope.launch {
                                isExporting = true
                                try {
                                    val pdfFile = CamScannerFileHelper.ensureOrBuildPdfFile(
                                        context = context,
                                        title = record.title,
                                        pagePaths = pagePaths,
                                        existingPdfPath = record.pdfPath,
                                        compactMode = false,
                                        forShareCache = true
                                    )
                                    if (pdfFile != null) {
                                        CamScannerFileHelper.launchSharePdf(context, pdfFile, record.title, isEn)
                                    } else {
                                        Toast.makeText(
                                            context,
                                            if (isEn) "Failed to build PDF" else "Gagal membuat file PDF",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                } finally {
                                    isExporting = false
                                }
                            }
                        },
                        enabled = pagePaths.isNotEmpty() && !isExporting,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_share_cam_pdf_hd"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0369A1)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "Share PDF (HD)" else "Share PDF HD",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                isExporting = true
                                try {
                                    val pdfFile = CamScannerFileHelper.ensureOrBuildPdfFile(
                                        context = context,
                                        title = record.title,
                                        pagePaths = pagePaths,
                                        existingPdfPath = "",
                                        compactMode = true,
                                        forShareCache = true
                                    )
                                    if (pdfFile != null) {
                                        CamScannerFileHelper.launchSharePdf(context, pdfFile, "${record.title}_Ringkas", isEn)
                                    } else {
                                        Toast.makeText(
                                            context,
                                            if (isEn) "Failed to build compact PDF" else "Gagal membuat PDF ringkas",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                } finally {
                                    isExporting = false
                                }
                            }
                        },
                        enabled = pagePaths.isNotEmpty() && !isExporting,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_share_cam_pdf_compact"),
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                    ) {
                        Icon(Icons.Default.Compress, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "Compact PDF" else "PDF Ringkas",
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp
                        )
                    }
                }

                // Buka PDF + Simpan ke Galeri / Download
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                isExporting = true
                                try {
                                    val res = CamScannerFileHelper.saveJpgsToGallery(
                                        context = context,
                                        title = record.title,
                                        pagePaths = pagePaths,
                                        isEn = isEn
                                    )
                                    val msg = res.fold(
                                        onSuccess = { count ->
                                            if (isEn) "Saved $count HD JPG(s) to Pictures/WaliAsuhCare"
                                            else "$count JPG HD disimpan ke Galeri (Pictures/WaliAsuhCare)"
                                        },
                                        onFailure = { err ->
                                            if (isEn) "Save failed: ${err.message}" else "Gagal simpan JPG: ${err.message}"
                                        }
                                    )
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                } finally {
                                    isExporting = false
                                }
                            }
                        },
                        enabled = pagePaths.isNotEmpty() && !isExporting,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_save_cam_jpg_gallery"),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isEn) "Save JPG" else "Simpan Galeri",
                            fontSize = 11.5.sp,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = {
                            scope.launch {
                                isExporting = true
                                try {
                                    val pdfFile = CamScannerFileHelper.ensureOrBuildPdfFile(
                                        context = context,
                                        title = record.title,
                                        pagePaths = pagePaths,
                                        existingPdfPath = record.pdfPath,
                                        compactMode = false,
                                        forShareCache = true
                                    )
                                    if (pdfFile != null) {
                                        val res = CamScannerFileHelper.savePdfToDownloads(context, record.title, pdfFile, isEn = isEn)
                                        val msg = res.fold(
                                            onSuccess = { path ->
                                                if (isEn) "PDF saved: $path" else "PDF disimpan ke $path"
                                            },
                                            onFailure = { err ->
                                                if (isEn) "Failed: ${err.message}" else "Gagal simpan PDF: ${err.message}"
                                            }
                                        )
                                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                    }
                                } finally {
                                    isExporting = false
                                }
                            }
                        },
                        enabled = pagePaths.isNotEmpty() && !isExporting,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_save_cam_pdf_downloads"),
                        shape = RoundedCornerShape(10.dp),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isEn) "Save PDF" else "Simpan PDF",
                            fontSize = 11.5.sp,
                            maxLines = 1
                        )
                    }

                    IconButton(
                        onClick = {
                            scope.launch {
                                isExporting = true
                                try {
                                    val pdfFile = CamScannerFileHelper.ensureOrBuildPdfFile(
                                        context = context,
                                        title = record.title,
                                        pagePaths = pagePaths,
                                        existingPdfPath = record.pdfPath,
                                        compactMode = false,
                                        forShareCache = true
                                    )
                                    if (pdfFile != null) {
                                        CamScannerFileHelper.openPdfPreview(context, pdfFile, isEn)
                                    }
                                } finally {
                                    isExporting = false
                                }
                            }
                        },
                        enabled = pagePaths.isNotEmpty() && !isExporting,
                        modifier = Modifier
                            .size(48.dp)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
                            .testTag("btn_open_cam_pdf_preview")
                    ) {
                        Icon(
                            imageVector = Icons.Default.OpenInNew,
                            contentDescription = if (isEn) "Open PDF Preview" else "Buka Pratinjau PDF",
                            tint = Color(0xFF0369A1)
                        )
                    }
                }
            }
        }
    }

    if (confirmDeleteDoc) {
        AlertDialog(
            onDismissRequest = { confirmDeleteDoc = false },
            title = { Text(if (isEn) "Delete Scan?" else "Hapus Riwayat Scan?") },
            text = {
                Text(
                    if (isEn) {
                        "Delete \"${record.title}\" and all scanned pages on this device?"
                    } else {
                        "Hapus dokumen \"${record.title}\" beserta seluruh halamannya dari perangkat ini?"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDeleteDoc = false
                        onDeleteDocument()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text(if (isEn) "Delete" else "Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeleteDoc = false }) {
                    Text(if (isEn) "Cancel" else "Batal")
                }
            }
        )
    }

    confirmDeletePageIdx?.let { pageIdx ->
        AlertDialog(
            onDismissRequest = { confirmDeletePageIdx = null },
            title = { Text(if (isEn) "Remove Page ${pageIdx + 1}?" else "Hapus Halaman ${pageIdx + 1}?") },
            text = {
                Text(
                    if (isEn) "Remove this page from the document?" else "Hapus halaman ini dari dokumen?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDeletePageIdx = null
                        onRemovePage(pageIdx)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text(if (isEn) "Remove" else "Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDeletePageIdx = null }) {
                    Text(if (isEn) "Cancel" else "Batal")
                }
            }
        )
    }

    fullscreenZoomIndex?.let { initialIdx ->
        CamScanFullscreenZoomDialog(
            title = record.title,
            pagePaths = pagePaths,
            initialIndex = initialIdx,
            isEn = isEn,
            onDismiss = { fullscreenZoomIndex = null }
        )
    }
}

@Composable
private fun CamScanFullscreenZoomDialog(
    title: String,
    pagePaths: List<String>,
    initialIndex: Int,
    isEn: Boolean,
    onDismiss: () -> Unit
) {
    if (pagePaths.isEmpty()) return
    val context = LocalContext.current
    val safeStart = initialIndex.coerceIn(0, pagePaths.lastIndex)
    val pagerState = rememberPagerState(initialPage = safeStart, pageCount = { pagePaths.size })

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        ConfigureEdgeToEdgeDialogWindow(
            lightStatusBars = false,
            lightNavigationBars = false
        )
        val safeInsets = rememberEdgeToEdgeDialogSafeInsets()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
                .windowInsetsPadding(safeInsets)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.fillMaxSize()
            ) { pageIdx ->
                var scale by remember(pageIdx) { mutableFloatStateOf(1f) }
                var offset by remember(pageIdx) { mutableStateOf(Offset.Zero) }
                var containerSize by remember(pageIdx) { mutableStateOf(IntSize.Zero) }

                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .onSizeChanged { containerSize = it }
                        .pointerInput(pageIdx) {
                            detectTapGestures(
                                onDoubleTap = {
                                    if (scale > 1.1f) {
                                        scale = 1f
                                        offset = Offset.Zero
                                    } else {
                                        scale = 2.4f
                                    }
                                }
                            )
                        }
                        .pointerInput(pageIdx) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = (scale * zoom).coerceIn(1f, 4.5f)
                                scale = newScale
                                if (newScale <= 1.02f) {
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
                        },
                    contentAlignment = Alignment.Center
                ) {
                    AsyncImage(
                        model = ImageRequest.Builder(context)
                            .data(File(pagePaths[pageIdx]))
                            .build(),
                        contentDescription = "$title - ${pageIdx + 1}",
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y
                            )
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(Alignment.TopCenter)
                    .background(Color.Black.copy(alpha = 0.55f))
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isEn) {
                            "Page ${pagerState.currentPage + 1} / ${pagePaths.size} • Double-tap or pinch to zoom"
                        } else {
                            "Halaman ${pagerState.currentPage + 1} / ${pagePaths.size} • Cubit atau ketuk 2x untuk zoom"
                        },
                        color = Color.White.copy(alpha = 0.8f),
                        fontSize = 11.sp
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.size(48.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = if (isEn) "Close preview" else "Tutup pratinjau",
                        tint = Color.White
                    )
                }
            }
        }
    }
}
