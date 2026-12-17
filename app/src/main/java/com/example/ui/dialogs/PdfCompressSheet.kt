package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CamScanRecord
import com.example.ui.components.PopupHeaderPalettes
import com.example.util.PdfCompressionLevel
import com.example.util.PdfCompressionOutputResult
import com.example.util.PdfMergeSourceItem
import com.example.util.PdfMergerHelper
import com.example.util.PdfToolboxHelper
import kotlinx.coroutines.launch

@Composable
fun PdfCompressSheet(
    camScanRecords: List<CamScanRecord> = emptyList(),
    isEn: Boolean = false,
    initialSource: PdfMergeSourceItem? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val accent = Color(0xFFB45309)

    var selectedSource by remember { mutableStateOf(initialSource) }
    var selectedLevel by remember { mutableStateOf(PdfCompressionLevel.MEDIUM) }
    var outputName by remember { mutableStateOf(PdfToolboxHelper.defaultToolFileName("Kompres_PDF")) }
    var isProcessing by remember { mutableStateOf(false) }
    var progressDone by remember { mutableIntStateOf(0) }
    var progressTotal by remember { mutableIntStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<PdfCompressionOutputResult?>(null) }
    val listState = rememberLazyListState()

    LaunchedEffect(result) {
        if (result != null) listState.animateScrollToItem(2)
    }

    PdfToolScaffoldDialog(
        title = if (isEn) "Compress PDF" else "Kompres PDF",
        subtitle = if (isEn) "Shrink File Size Locally • No Database" else "Perkecil Ukuran PDF • Tanpa Database",
        icon = Icons.Default.Compress,
        palette = PopupHeaderPalettes.AmberBronze,
        sheetTestTag = "sheet_pdf_compress",
        closeTestTag = "btn_close_pdf_compress",
        closeContentDescription = if (isEn) "Close Compress PDF" else "Tutup Kompres PDF",
        isBusy = isProcessing,
        listState = listState,
        onDismiss = onDismiss
    ) {
        item {
            PdfToolLocalOnlyBanner(
                isEn = isEn,
                accentColor = accent,
                bgColor = Color(0xFFFFFBEB),
                borderColor = Color(0xFFFDE68A),
                descriptionId = "PDF hasil kompresi langsung didownload ke Download/WaliAsuhCare di HP ini dan tidak disimpan ke database.",
                descriptionEn = "Compressed PDF is downloaded directly to Download/WaliAsuhCare on this phone without database storage.",
                testTag = "banner_pdf_compress_local_only"
            )
        }

        item {
            SinglePdfSourcePickerCard(
                selectedSource = selectedSource,
                camScanRecords = camScanRecords,
                isEn = isEn,
                isBusy = isProcessing,
                accentColor = accent,
                pickButtonTestTag = "btn_pdf_compress_pick",
                pickScanTestTag = "btn_pdf_compress_pick_scan",
                errorTextTestTag = "text_pdf_compress_error",
                errorMessage = errorMessage,
                onSourcePicked = { item ->
                    selectedSource = item
                    result = null
                    errorMessage = null
                    outputName = "${item.displayName.removeSuffix(".pdf")}_Kompres"
                },
                onError = { errorMessage = it }
            )
        }

        result?.let { out ->
            item {
                val savingsNote = if (out.savedPercent > 0) {
                    if (isEn) "Saved ${out.savedPercent}%" else "Hemat ${out.savedPercent}%"
                } else {
                    if (isEn) "Ready" else "Siap"
                }
                PdfToolSuccessCard(
                    title = if (isEn) "PDF Compressed & Downloaded!" else "PDF Berhasil Dikompres & Didownload!",
                    summaryText = "${PdfMergerHelper.formatFileSize(out.originalSizeBytes)} -> ${PdfMergerHelper.formatFileSize(out.compressedSizeBytes)} ($savingsNote • ${out.totalPages} hal)",
                    savedLocationLabel = out.savedLocationLabel,
                    cachePdfFile = out.cachePdfFile,
                    fileNameForShare = out.fileName,
                    isEn = isEn,
                    cardTestTag = "card_pdf_compress_success",
                    openTestTag = "btn_pdf_compress_open",
                    shareTestTag = "btn_pdf_compress_share",
                    onReset = {
                        selectedSource = null
                        result = null
                        errorMessage = null
                        outputName = PdfToolboxHelper.defaultToolFileName("Kompres_PDF")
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
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = if (isEn) "Compression Level" else "Tingkat Kompresi",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    CompressionPresetOption(
                        title = if (isEn) "Light (High Clarity)" else "Ringan (Teks Sangat Tajam)",
                        desc = if (isEn) "Best for official letters & detailed reports" else "Cocok untuk surat resmi & berkas detail",
                        selected = selectedLevel == PdfCompressionLevel.LIGHT,
                        enabled = !isProcessing,
                        accent = accent,
                        testTag = "opt_compress_light",
                        onClick = { selectedLevel = PdfCompressionLevel.LIGHT }
                    )
                    CompressionPresetOption(
                        title = if (isEn) "Medium (Balanced • Recommended)" else "Sedang (Seimbang • Disarankan)",
                        desc = if (isEn) "Great balance of clarity & smaller size" else "Ukuran ringkas namun tulisan tetap jelas terbaca",
                        selected = selectedLevel == PdfCompressionLevel.MEDIUM,
                        enabled = !isProcessing,
                        accent = accent,
                        testTag = "opt_compress_medium",
                        onClick = { selectedLevel = PdfCompressionLevel.MEDIUM }
                    )
                    CompressionPresetOption(
                        title = if (isEn) "Extreme (Smallest Size)" else "Hemat Maksimal (Ukuran Terkecil)",
                        desc = if (isEn) "Best when upload limit is very tight (<1 MB)" else "Cocok saat kuota upload/WhatsApp sangat terbatas",
                        selected = selectedLevel == PdfCompressionLevel.EXTREME,
                        enabled = !isProcessing,
                        accent = accent,
                        testTag = "opt_compress_extreme",
                        onClick = { selectedLevel = PdfCompressionLevel.EXTREME }
                    )

                    Spacer(modifier = Modifier.height(4.dp))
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
                            .testTag("input_pdf_compress_filename")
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
                        Text(
                            text = if (isEn) "Compressing page $progressDone of $progressTotal..." else "Mengompres halaman $progressDone dari $progressTotal...",
                            fontSize = 11.5.sp,
                            color = accent
                        )
                    }

                    Button(
                        onClick = {
                            val src = selectedSource ?: return@Button
                            scope.launch {
                                isProcessing = true
                                errorMessage = null
                                progressDone = 0
                                progressTotal = src.pageCount
                                PdfToolboxHelper.compressPdfToDevice(
                                    context = context,
                                    source = src,
                                    level = selectedLevel,
                                    outputBaseName = outputName,
                                    isEn = isEn,
                                    onProgress = { d, t ->
                                        progressDone = d
                                        progressTotal = t
                                    }
                                ).onSuccess { out ->
                                    result = out
                                    showMainThreadToast(
                                        context,
                                        if (isEn) "Saved: ${out.savedLocationLabel}" else "Tersimpan: ${out.savedLocationLabel}"
                                    )
                                }.onFailure { err ->
                                    errorMessage = err.message
                                }
                                isProcessing = false
                            }
                        },
                        enabled = selectedSource != null && !isProcessing,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("btn_pdf_compress_execute"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = accent,
                            contentColor = Color.White
                        )
                    ) {
                        Icon(Icons.Default.Compress, contentDescription = null, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isProcessing) {
                                if (isEn) "Compressing..." else "Mengompres PDF..."
                            } else if (isEn) {
                                "Compress & Download PDF"
                            } else {
                                "Kompres & Download PDF"
                            },
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 13.5.sp
                        )
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}

@Composable
private fun CompressionPresetOption(
    title: String,
    desc: String,
    selected: Boolean,
    enabled: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(12.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accent.copy(alpha = 0.09f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
        border = BorderStroke(1.dp, if (selected) accent else MaterialTheme.colorScheme.outlineVariant)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            RadioButton(
                selected = selected,
                onClick = if (enabled) onClick else null,
                colors = RadioButtonDefaults.colors(selectedColor = accent)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = desc,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
