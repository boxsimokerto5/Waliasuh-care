package com.example.ui.dialogs

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Collections
import androidx.compose.material.icons.filled.DownloadDone
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CamScanRecord
import com.example.ui.components.PopupHeaderPalettes
import com.example.util.CamScannerFileHelper
import com.example.util.PdfMergeSourceItem
import com.example.util.PdfToImagesOutputResult
import com.example.util.PdfToolboxHelper
import kotlinx.coroutines.launch

@Composable
fun PdfToImagesSheet(
    camScanRecords: List<CamScanRecord> = emptyList(),
    isEn: Boolean = false,
    initialSource: PdfMergeSourceItem? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val accent = Color(0xFF047857)

    var selectedSource by remember { mutableStateOf(initialSource) }
    var selectedIndices by remember {
        mutableStateOf(
            initialSource?.let { (0 until it.pageCount).toSet() } ?: emptySet()
        )
    }
    var thumbnails by remember { mutableStateOf<List<Bitmap?>>(emptyList()) }
    var highQuality by remember { mutableStateOf(true) }
    var baseName by remember { mutableStateOf(PdfToolboxHelper.defaultToolFileName("Halaman_PDF")) }
    var isProcessing by remember { mutableStateOf(false) }
    var progressDone by remember { mutableIntStateOf(0) }
    var progressTotal by remember { mutableIntStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<PdfToImagesOutputResult?>(null) }

    val listState = rememberLazyListState()

    LaunchedEffect(selectedSource) {
        val src = selectedSource
        thumbnails = if (src != null) PdfToolboxHelper.renderPdfThumbnails(context, src) else emptyList()
    }

    LaunchedEffect(result) {
        if (result != null) listState.animateScrollToItem(2)
    }

    PdfToolScaffoldDialog(
        title = if (isEn) "PDF to Images" else "PDF ke Gambar JPG",
        subtitle = if (isEn) "Export PDF Pages to Gallery • Local Only" else "Simpan Halaman PDF ke Galeri • Tanpa Database",
        icon = Icons.Default.Collections,
        palette = PopupHeaderPalettes.EmeraldGreen,
        sheetTestTag = "sheet_pdf_to_images",
        closeTestTag = "btn_close_pdf_to_images",
        closeContentDescription = if (isEn) "Close PDF to Images" else "Tutup PDF ke Gambar",
        isBusy = isProcessing,
        listState = listState,
        onDismiss = onDismiss
    ) {
        item {
            PdfToolLocalOnlyBanner(
                isEn = isEn,
                accentColor = accent,
                bgColor = Color(0xFFECFDF5),
                borderColor = Color(0xFFA7F3D0),
                descriptionId = "Halaman PDF diekspor menjadi file JPG langsung ke Galeri (Pictures/WaliAsuhCare) tanpa masuk database.",
                descriptionEn = "PDF pages are exported as JPGs directly to your Gallery (Pictures/WaliAsuhCare) with no database saved.",
                testTag = "banner_pdf_to_images_local_only"
            )
        }

        item {
            SinglePdfSourcePickerCard(
                selectedSource = selectedSource,
                camScanRecords = camScanRecords,
                isEn = isEn,
                isBusy = isProcessing,
                accentColor = accent,
                pickButtonTestTag = "btn_pdf_to_img_pick",
                pickScanTestTag = "btn_pdf_to_img_pick_scan",
                errorTextTestTag = "text_pdf_to_img_error",
                errorMessage = errorMessage,
                onSourcePicked = { item ->
                    selectedSource = item
                    selectedIndices = (0 until item.pageCount).toSet()
                    result = null
                    errorMessage = null
                    baseName = item.displayName.removeSuffix(".pdf")
                },
                onError = { errorMessage = it }
            )
        }

        result?.let { out ->
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_pdf_to_img_success"),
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
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color.White, modifier = Modifier.size(22.dp))
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isEn) "Saved to Device Gallery!" else "Gambar Berhasil Disimpan ke Galeri!",
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color(0xFF065F46)
                                )
                                Text(
                                    text = out.savedLocationLabel,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF047857)
                                )
                            }
                        }

                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = Color.White.copy(alpha = 0.85f),
                            border = BorderStroke(1.dp, Color(0xFFA7F3D0))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.DownloadDone, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                                Text(
                                    text = if (isEn) "${out.savedCount} JPG file(s) ready to view & share" else "${out.savedCount} file JPG siap dilihat di Galeri atau dibagikan",
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF064E3B)
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                CamScannerFileHelper.launchShareJpgs(
                                    context = context,
                                    files = out.cacheImageFiles,
                                    title = baseName,
                                    isEn = isEn
                                )
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("btn_pdf_to_img_share"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, accent)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isEn) "Share JPG Files" else "Bagikan Gambar JPG",
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }

                        TextButton(
                            onClick = {
                                selectedSource = null
                                selectedIndices = emptySet()
                                result = null
                                baseName = PdfToolboxHelper.defaultToolFileName("Halaman_PDF")
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEn) "Convert Another PDF" else "Ekspor PDF Lain", color = accent, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
        }

        val src = selectedSource
        if (src != null) {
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
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isEn) "Select Pages (${selectedIndices.size}/${src.pageCount})" else "Pilih Halaman (${selectedIndices.size}/${src.pageCount})",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Row {
                                TextButton(
                                    onClick = { selectedIndices = (0 until src.pageCount).toSet() },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) { Text(if (isEn) "All" else "Semua", fontSize = 12.sp) }
                                TextButton(
                                    onClick = { selectedIndices = emptySet() },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) { Text(if (isEn) "None" else "Kosong", fontSize = 12.sp) }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = highQuality,
                                onClick = { highQuality = true },
                                label = { Text(if (isEn) "HD Quality" else "Kualitas HD", fontSize = 12.sp) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            FilterChip(
                                selected = !highQuality,
                                onClick = { highQuality = false },
                                label = { Text(if (isEn) "Compact JPG" else "Ringan (Cepat)", fontSize = 12.sp) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }
                    }
                }
            }

            itemsIndexed((0 until src.pageCount).toList()) { _, pageIdx ->
                val isChecked = pageIdx in selectedIndices
                val thumb = thumbnails.getOrNull(pageIdx)
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 56.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable(enabled = !isProcessing) {
                            selectedIndices = if (isChecked) selectedIndices - pageIdx else selectedIndices + pageIdx
                        }
                        .testTag("row_pdf_to_img_page_$pageIdx"),
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, if (isChecked) accent.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        IconButton(
                            onClick = {
                                selectedIndices = if (isChecked) selectedIndices - pageIdx else selectedIndices + pageIdx
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (isChecked) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                contentDescription = null,
                                tint = if (isChecked) accent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(width = 42.dp, height = 54.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF1F5F9)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (thumb != null) {
                                Image(bitmap = thumb.asImageBitmap(), contentDescription = null, contentScale = ContentScale.Fit)
                            } else {
                                Text("${pageIdx + 1}", fontWeight = FontWeight.Bold, color = accent)
                            }
                        }
                        Text(
                            text = if (isEn) "Page ${pageIdx + 1} -> JPG" else "Halaman ${pageIdx + 1} -> JPG",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.weight(1f)
                        )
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
                        OutlinedTextField(
                            value = baseName,
                            onValueChange = { baseName = it },
                            enabled = !isProcessing,
                            singleLine = true,
                            label = { Text(if (isEn) "Image File Prefix" else "Awalan Nama Gambar") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_pdf_to_img_filename")
                        )

                        if (isProcessing) {
                            val frac = if (progressTotal > 0) (progressDone.toFloat() / progressTotal.toFloat()).coerceIn(0f, 1f) else 0f
                            LinearProgressIndicator(
                                progress = { frac },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(4.dp)),
                                color = accent
                            )
                        }

                        Button(
                            onClick = {
                                val sorted = selectedIndices.sorted()
                                scope.launch {
                                    isProcessing = true
                                    errorMessage = null
                                    progressDone = 0
                                    progressTotal = sorted.size
                                    PdfToolboxHelper.exportPdfPagesToGallery(
                                        context = context,
                                        source = src,
                                        selectedZeroIndices = sorted,
                                        outputBaseName = baseName,
                                        highQuality = highQuality,
                                        isEn = isEn,
                                        onProgress = { d, t ->
                                            progressDone = d
                                            progressTotal = t
                                        }
                                    ).onSuccess { out ->
                                        result = out
                                        showMainThreadToast(context, out.savedLocationLabel)
                                    }.onFailure { err -> errorMessage = err.message }
                                    isProcessing = false
                                }
                            },
                            enabled = selectedIndices.isNotEmpty() && !isProcessing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("btn_pdf_to_img_execute"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(19.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isEn) "Export to Gallery (JPG)" else "Simpan ke Galeri (JPG)",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.5.sp
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
