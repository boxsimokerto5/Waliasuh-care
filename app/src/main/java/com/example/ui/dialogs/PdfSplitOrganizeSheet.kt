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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.CheckBoxOutlineBlank
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.RotateRight
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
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
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CamScanRecord
import com.example.ui.components.PopupHeaderPalettes
import com.example.util.PdfMergeOutputResult
import com.example.util.PdfMergeSourceItem
import com.example.util.PdfMergerHelper
import com.example.util.PdfOrganizerPageSpec
import com.example.util.PdfSplitBatchResult
import com.example.util.PdfToolboxHelper
import kotlinx.coroutines.launch

private data class EditablePdfPageItem(
    val originalZeroIndex: Int,
    val selected: Boolean = true,
    val rotationDegrees: Int = 0
)

@Composable
fun PdfSplitOrganizeSheet(
    camScanRecords: List<CamScanRecord> = emptyList(),
    isEn: Boolean = false,
    initialSource: PdfMergeSourceItem? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val accent = Color(0xFF0284C7)

    var selectedSource by remember { mutableStateOf(initialSource) }
    var pageItems by remember {
        mutableStateOf<List<EditablePdfPageItem>>(
            initialSource?.let { src ->
                (0 until src.pageCount).map { EditablePdfPageItem(originalZeroIndex = it) }
            } ?: emptyList()
        )
    }
    var thumbnails by remember { mutableStateOf<List<Bitmap?>>(emptyList()) }
    var rangeText by remember { mutableStateOf("") }
    var outputName by remember { mutableStateOf(PdfToolboxHelper.defaultToolFileName("Pisah_PDF")) }
    var isProcessing by remember { mutableStateOf(false) }
    var progressDone by remember { mutableIntStateOf(0) }
    var progressTotal by remember { mutableIntStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var singleResult by remember { mutableStateOf<PdfMergeOutputResult?>(null) }
    var batchResult by remember { mutableStateOf<PdfSplitBatchResult?>(null) }

    LaunchedEffect(selectedSource) {
        val src = selectedSource
        if (src != null) {
            thumbnails = PdfToolboxHelper.renderPdfThumbnails(context, src)
        } else {
            thumbnails = emptyList()
        }
    }

    val selectedCount = remember(pageItems) { pageItems.count { it.selected } }
    val listState = rememberLazyListState()

    LaunchedEffect(singleResult, batchResult) {
        if (singleResult != null || batchResult != null) {
            listState.animateScrollToItem(2)
        }
    }

    PdfToolScaffoldDialog(
        title = if (isEn) "Split & Organize PDF" else "Pisah & Atur PDF",
        subtitle = if (isEn) "Pick Pages, Rotate, Reorder • Local Only" else "Pilih Halaman, Putar & Urutkan • Tanpa Database",
        icon = Icons.Default.ContentCut,
        palette = PopupHeaderPalettes.SkyCyan,
        sheetTestTag = "sheet_pdf_split",
        closeTestTag = "btn_close_pdf_split",
        closeContentDescription = if (isEn) "Close Split PDF" else "Tutup Pisah PDF",
        isBusy = isProcessing,
        listState = listState,
        onDismiss = onDismiss
    ) {
        item {
            PdfToolLocalOnlyBanner(
                isEn = isEn,
                accentColor = accent,
                bgColor = Color(0xFFF0F9FF),
                borderColor = Color(0xFFBAE6FD),
                testTag = "banner_pdf_split_local_only"
            )
        }

        item {
            SinglePdfSourcePickerCard(
                selectedSource = selectedSource,
                camScanRecords = camScanRecords,
                isEn = isEn,
                isBusy = isProcessing,
                accentColor = accent,
                pickButtonTestTag = "btn_pdf_split_pick",
                pickScanTestTag = "btn_pdf_split_pick_scan",
                errorTextTestTag = "text_pdf_split_error",
                errorMessage = errorMessage,
                onSourcePicked = { item ->
                    selectedSource = item
                    pageItems = (0 until item.pageCount).map { EditablePdfPageItem(originalZeroIndex = it) }
                    rangeText = ""
                    singleResult = null
                    batchResult = null
                    errorMessage = null
                    outputName = "${item.displayName.removeSuffix(".pdf")}_Edit"
                },
                onError = { errorMessage = it }
            )
        }

        singleResult?.let { out ->
            item {
                PdfToolSuccessCard(
                    title = if (isEn) "Edited PDF Downloaded!" else "PDF Baru Berhasil Didownload!",
                    summaryText = "${out.totalPages} ${if (isEn) "pages" else "halaman"} • ${PdfMergerHelper.formatFileSize(out.outputSizeBytes)}",
                    savedLocationLabel = out.savedLocationLabel,
                    cachePdfFile = out.cachePdfFile,
                    fileNameForShare = out.fileName,
                    isEn = isEn,
                    cardTestTag = "card_pdf_split_success",
                    openTestTag = "btn_pdf_split_open",
                    shareTestTag = "btn_pdf_split_share",
                    onReset = {
                        selectedSource = null
                        pageItems = emptyList()
                        singleResult = null
                        batchResult = null
                        outputName = PdfToolboxHelper.defaultToolFileName("Pisah_PDF")
                    }
                )
            }
        }

        batchResult?.let { batch ->
            item {
                PdfToolSuccessCard(
                    title = if (isEn) "Pages Split Into Separate PDFs!" else "Halaman Berhasil Dipisah!",
                    summaryText = if (isEn) {
                        "${batch.totalPagesExported} separate PDF file(s) saved"
                    } else {
                        "${batch.totalPagesExported} file PDF terpisah didownload"
                    },
                    savedLocationLabel = batch.savedLocationLabels.firstOrNull() ?: "Download/WaliAsuhCare",
                    cachePdfFile = batch.cachePdfFiles.firstOrNull(),
                    fileNameForShare = batch.cachePdfFiles.firstOrNull()?.name ?: "Split.pdf",
                    isEn = isEn,
                    cardTestTag = "card_pdf_split_batch_success",
                    openTestTag = "btn_pdf_split_batch_open",
                    shareTestTag = "btn_pdf_split_batch_share",
                    onReset = {
                        selectedSource = null
                        pageItems = emptyList()
                        singleResult = null
                        batchResult = null
                        outputName = PdfToolboxHelper.defaultToolFileName("Pisah_PDF")
                    }
                )
            }
        }

        if (pageItems.isNotEmpty()) {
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
                                text = if (isEn) "Pages ($selectedCount/${pageItems.size})" else "Daftar Halaman ($selectedCount/${pageItems.size})",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                TextButton(
                                    onClick = { pageItems = pageItems.map { it.copy(selected = true) } },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(if (isEn) "All" else "Semua", fontSize = 12.sp)
                                }
                                TextButton(
                                    onClick = { pageItems = pageItems.map { it.copy(selected = false) } },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                ) {
                                    Text(if (isEn) "None" else "Kosong", fontSize = 12.sp)
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = rangeText,
                                onValueChange = { rangeText = it },
                                singleLine = true,
                                label = { Text(if (isEn) "Quick range (e.g. 1, 3-4)" else "Pilih cepat (misal: 1, 3-4)") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("input_pdf_split_range")
                            )
                            OutlinedButton(
                                onClick = {
                                    val total = selectedSource?.pageCount ?: pageItems.size
                                    val chosen = PdfToolboxHelper.parsePageRangeSelection(rangeText, total)
                                    if (chosen.isNotEmpty()) {
                                        pageItems = pageItems.map {
                                            it.copy(selected = it.originalZeroIndex in chosen)
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_pdf_split_apply_range"),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text(if (isEn) "Apply" else "Terapkan", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            itemsIndexed(pageItems, key = { _, item -> item.originalZeroIndex }) { idx, page ->
                val thumb = thumbnails.getOrNull(page.originalZeroIndex)
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_pdf_split_page_$idx"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = if (page.selected) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                    ),
                    border = BorderStroke(1.dp, if (page.selected) accent.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        IconButton(
                            onClick = {
                                pageItems = pageItems.mapIndexed { i, it ->
                                    if (i == idx) it.copy(selected = !it.selected) else it
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_pdf_split_toggle_$idx")
                        ) {
                            Icon(
                                imageVector = if (page.selected) Icons.Default.CheckBox else Icons.Default.CheckBoxOutlineBlank,
                                contentDescription = if (isEn) "Toggle page" else "Pilih halaman",
                                tint = if (page.selected) accent else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(width = 46.dp, height = 60.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFF1F5F9))
                                .clickable {
                                    pageItems = pageItems.mapIndexed { i, it ->
                                        if (i == idx) it.copy(selected = !it.selected) else it
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (thumb != null) {
                                Image(
                                    bitmap = thumb.asImageBitmap(),
                                    contentDescription = null,
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .graphicsLayer { rotationZ = page.rotationDegrees.toFloat() }
                                )
                            } else {
                                Text(
                                    text = "${page.originalZeroIndex + 1}",
                                    fontWeight = FontWeight.ExtraBold,
                                    color = accent
                                )
                            }
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEn) "Page ${page.originalZeroIndex + 1}" else "Halaman ${page.originalZeroIndex + 1}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = if (page.rotationDegrees == 0) {
                                    if (page.selected) (if (isEn) "Included" else "Dipilih") else (if (isEn) "Skipped" else "Dilewati")
                                } else {
                                    if (isEn) "Rotated ${page.rotationDegrees}°" else "Putar ${page.rotationDegrees}°"
                                },
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = {
                                pageItems = pageItems.mapIndexed { i, it ->
                                    if (i == idx) it.copy(rotationDegrees = PdfToolboxHelper.rotateClockwise(it.rotationDegrees)) else it
                                }
                            },
                            enabled = !isProcessing,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_pdf_split_rotate_$idx")
                        ) {
                            Icon(Icons.Default.RotateRight, contentDescription = if (isEn) "Rotate 90°" else "Putar 90°", tint = accent)
                        }

                        IconButton(
                            onClick = { pageItems = PdfMergerHelper.moveItem(pageItems, idx, idx - 1) },
                            enabled = !isProcessing && idx > 0,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_pdf_split_up_$idx")
                        ) {
                            Icon(Icons.Default.ArrowUpward, contentDescription = if (isEn) "Move up" else "Naik")
                        }

                        IconButton(
                            onClick = { pageItems = PdfMergerHelper.moveItem(pageItems, idx, idx + 1) },
                            enabled = !isProcessing && idx < pageItems.lastIndex,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_pdf_split_down_$idx")
                        ) {
                            Icon(Icons.Default.ArrowDownward, contentDescription = if (isEn) "Move down" else "Turun")
                        }

                        if (pageItems.size > 1) {
                            IconButton(
                                onClick = { pageItems = pageItems.filterIndexed { i, _ -> i != idx } },
                                enabled = !isProcessing,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_pdf_split_delete_$idx")
                            ) {
                                Icon(
                                    Icons.Default.DeleteOutline,
                                    contentDescription = if (isEn) "Remove page" else "Hapus halaman",
                                    tint = Color(0xFFDC2626)
                                )
                            }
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
                        OutlinedTextField(
                            value = outputName,
                            onValueChange = { outputName = it },
                            enabled = !isProcessing,
                            singleLine = true,
                            label = { Text(if (isEn) "Output File Name" else "Nama File Hasil") },
                            suffix = { Text(".pdf", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_pdf_split_filename")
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
                                val src = selectedSource ?: return@Button
                                val specs = pageItems.filter { it.selected }.map {
                                    PdfOrganizerPageSpec(it.originalZeroIndex, it.rotationDegrees)
                                }
                                scope.launch {
                                    isProcessing = true
                                    errorMessage = null
                                    singleResult = null
                                    batchResult = null
                                    progressDone = 0
                                    progressTotal = specs.size
                                    PdfToolboxHelper.buildOrganizedPdfToDevice(
                                        context = context,
                                        source = src,
                                        pageSpecs = specs,
                                        outputBaseName = outputName,
                                        isEn = isEn,
                                        onProgress = { d, t ->
                                            progressDone = d
                                            progressTotal = t
                                        }
                                    ).onSuccess {
                                        singleResult = it
                                        showMainThreadToast(context, it.savedLocationLabel)
                                    }.onFailure { err -> errorMessage = err.message }
                                    isProcessing = false
                                }
                            },
                            enabled = selectedCount > 0 && !isProcessing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("btn_pdf_split_save_one"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White)
                        ) {
                            Text(
                                text = if (isEn) "Save Selected as 1 PDF" else "Simpan Halaman Terpilih Jadi 1 PDF",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 13.sp
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                val src = selectedSource ?: return@OutlinedButton
                                val specs = pageItems.filter { it.selected }.map {
                                    PdfOrganizerPageSpec(it.originalZeroIndex, it.rotationDegrees)
                                }
                                scope.launch {
                                    isProcessing = true
                                    errorMessage = null
                                    singleResult = null
                                    batchResult = null
                                    progressDone = 0
                                    progressTotal = specs.size
                                    PdfToolboxHelper.splitEachSelectedPageToDevice(
                                        context = context,
                                        source = src,
                                        pageSpecs = specs,
                                        outputBaseName = outputName,
                                        isEn = isEn,
                                        onProgress = { d, t ->
                                            progressDone = d
                                            progressTotal = t
                                        }
                                    ).onSuccess {
                                        batchResult = it
                                        showMainThreadToast(
                                            context,
                                            if (isEn) "${it.totalPagesExported} PDFs saved" else "${it.totalPagesExported} PDF terpisah didownload"
                                        )
                                    }.onFailure { err -> errorMessage = err.message }
                                    isProcessing = false
                                }
                            },
                            enabled = selectedCount > 0 && !isProcessing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("btn_pdf_split_save_each"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, accent)
                        ) {
                            Text(
                                text = if (isEn) "Split Each Page to Separate PDFs" else "Pisah Tiap Halaman Jadi File Terpisah",
                                color = accent,
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.5.sp
                            )
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
