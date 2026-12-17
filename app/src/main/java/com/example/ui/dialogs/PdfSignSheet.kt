package com.example.ui.dialogs

import android.graphics.Bitmap
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Draw
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CamScanRecord
import com.example.ui.components.PopupHeaderPalettes
import com.example.util.PdfMergeOutputResult
import com.example.util.PdfMergeSourceItem
import com.example.util.PdfMergerHelper
import com.example.util.PdfSignaturePlacement
import com.example.util.PdfToolboxHelper
import com.example.util.SignatureStroke
import kotlinx.coroutines.launch

@Composable
fun PdfSignSheet(
    camScanRecords: List<CamScanRecord> = emptyList(),
    defaultSignerName: String = "",
    isEn: Boolean = false,
    initialSource: PdfMergeSourceItem? = null,
    initialStrokes: List<SignatureStroke> = emptyList(),
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val accent = Color(0xFF1D4ED8)

    var selectedSource by remember { mutableStateOf(initialSource) }
    var targetPage by remember { mutableIntStateOf(0) }
    var pagePreview by remember { mutableStateOf<Bitmap?>(null) }

    val completedStrokes = remember { mutableStateListOf<SignatureStroke>().apply { addAll(initialStrokes) } }
    var activePoints by remember { mutableStateOf<List<Pair<Float, Float>>>(emptyList()) }
    var inkColorInt by remember { mutableIntStateOf(android.graphics.Color.parseColor("#1E3A8A")) }
    var padSize by remember { mutableStateOf(IntSize.Zero) }

    var centerX by remember { mutableFloatStateOf(0.74f) }
    var centerY by remember { mutableFloatStateOf(0.80f) }
    var widthRatio by remember { mutableFloatStateOf(0.34f) }
    var stampCaption by remember { mutableStateOf(defaultSignerName) }
    var outputName by remember { mutableStateOf(PdfToolboxHelper.defaultToolFileName("TTD_PDF")) }

    var isProcessing by remember { mutableStateOf(false) }
    var progressDone by remember { mutableIntStateOf(0) }
    var progressTotal by remember { mutableIntStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<PdfMergeOutputResult?>(null) }

    LaunchedEffect(selectedSource, targetPage) {
        val src = selectedSource
        pagePreview = if (src != null) {
            PdfToolboxHelper.renderSinglePagePreview(context, src, targetPage)
        } else {
            null
        }
    }

    val hasSignatureOrStamp = completedStrokes.any { it.normalizedPoints.size >= 2 } || stampCaption.isNotBlank()
    val listState = rememberLazyListState()

    LaunchedEffect(result) {
        if (result != null) listState.animateScrollToItem(2)
    }

    PdfToolScaffoldDialog(
        title = if (isEn) "Sign & Stamp PDF" else "Tanda Tangan & Stempel PDF",
        subtitle = if (isEn) "Draw Signature & Place on Page • Local Only" else "Tanda Tangan Layar & Stempel • Tanpa Database",
        icon = Icons.Default.Draw,
        palette = PopupHeaderPalettes.RoyalBlue,
        sheetTestTag = "sheet_pdf_sign",
        closeTestTag = "btn_close_pdf_sign",
        closeContentDescription = if (isEn) "Close Sign PDF" else "Tutup Tanda Tangan PDF",
        isBusy = isProcessing,
        listState = listState,
        onDismiss = onDismiss
    ) {
        item {
            PdfToolLocalOnlyBanner(
                isEn = isEn,
                accentColor = accent,
                bgColor = Color(0xFFEFF6FF),
                borderColor = Color(0xFFBFDBFE),
                descriptionId = "Tanda tangan & stempel diproses lokal pada PDF, lalu langsung didownload ke HP tanpa disimpan di database.",
                descriptionEn = "Signatures and stamps are embedded locally on your device and downloaded straight to your phone with no database storage.",
                testTag = "banner_pdf_sign_local_only"
            )
        }

        item {
            SinglePdfSourcePickerCard(
                selectedSource = selectedSource,
                camScanRecords = camScanRecords,
                isEn = isEn,
                isBusy = isProcessing,
                accentColor = accent,
                pickButtonTestTag = "btn_pdf_sign_pick",
                pickScanTestTag = "btn_pdf_sign_pick_scan",
                errorTextTestTag = "text_pdf_sign_error",
                errorMessage = errorMessage,
                onSourcePicked = { item ->
                    selectedSource = item
                    targetPage = (item.pageCount - 1).coerceAtLeast(0)
                    result = null
                    errorMessage = null
                    outputName = "${item.displayName.removeSuffix(".pdf")}_TTD"
                },
                onError = { errorMessage = it }
            )
        }

        result?.let { out ->
            item {
                PdfToolSuccessCard(
                    title = if (isEn) "Signed PDF Downloaded!" else "PDF Bertanda Tangan Didownload!",
                    summaryText = "${out.totalPages} ${if (isEn) "pages" else "halaman"} • ${PdfMergerHelper.formatFileSize(out.outputSizeBytes)}",
                    savedLocationLabel = out.savedLocationLabel,
                    cachePdfFile = out.cachePdfFile,
                    fileNameForShare = out.fileName,
                    isEn = isEn,
                    cardTestTag = "card_pdf_sign_success",
                    openTestTag = "btn_pdf_sign_open",
                    shareTestTag = "btn_pdf_sign_share",
                    onReset = {
                        selectedSource = null
                        result = null
                        errorMessage = null
                        outputName = PdfToolboxHelper.defaultToolFileName("TTD_PDF")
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isEn) "1. Draw Signature" else "1. Gambar Tanda Tangan",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf(
                                "#1E3A8A" to "Biru",
                                "#111827" to "Hitam",
                                "#B91C1C" to "Merah"
                            ).forEach { (hex, label) ->
                                val colorInt = android.graphics.Color.parseColor(hex)
                                val selected = inkColorInt == colorInt
                                Surface(
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable { inkColorInt = colorInt },
                                    color = Color.Transparent
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Box(
                                            modifier = Modifier
                                                .size(26.dp)
                                                .clip(CircleShape)
                                                .background(Color(colorInt))
                                                .border(
                                                    width = if (selected) 3.dp else 1.dp,
                                                    color = if (selected) Color(0xFF93C5FD) else Color.LightGray,
                                                    shape = CircleShape
                                                )
                                        )
                                    }
                                }
                            }
                            TextButton(
                                onClick = {
                                    completedStrokes.clear()
                                    activePoints = emptyList()
                                },
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_pdf_sign_clear_pad")
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (isEn) "Clear" else "Ulangi", fontSize = 12.sp)
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(150.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFFF8FAFC))
                            .border(1.5.dp, Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
                            .onSizeChanged { padSize = it }
                            .pointerInput(inkColorInt) {
                                detectDragGestures(
                                    onDragStart = { pos ->
                                        if (padSize.width > 0 && padSize.height > 0) {
                                            activePoints = listOf(
                                                (pos.x / padSize.width).coerceIn(0f, 1f) to
                                                    (pos.y / padSize.height).coerceIn(0f, 1f)
                                            )
                                        }
                                    },
                                    onDrag = { change, _ ->
                                        change.consume()
                                        if (padSize.width > 0 && padSize.height > 0) {
                                            val pt = (change.position.x / padSize.width).coerceIn(0f, 1f) to
                                                (change.position.y / padSize.height).coerceIn(0f, 1f)
                                            activePoints = activePoints + pt
                                        }
                                    },
                                    onDragEnd = {
                                        if (activePoints.size >= 2) {
                                            completedStrokes.add(
                                                SignatureStroke(
                                                    normalizedPoints = activePoints,
                                                    colorInt = inkColorInt
                                                )
                                            )
                                        }
                                        activePoints = emptyList()
                                    },
                                    onDragCancel = { activePoints = emptyList() }
                                )
                            }
                            .testTag("canvas_pdf_signature_pad")
                    ) {
                        if (completedStrokes.isEmpty() && activePoints.isEmpty()) {
                            Text(
                                text = if (isEn) "Draw your signature here" else "Goreskan tanda tangan di kotak ini",
                                fontSize = 12.sp,
                                color = Color(0xFF94A3B8),
                                modifier = Modifier.align(Alignment.Center)
                            )
                        }
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            completedStrokes.forEach { stroke ->
                                drawNormalizedStroke(stroke.normalizedPoints, Color(stroke.colorInt), 5.5f)
                            }
                            if (activePoints.size >= 2) {
                                drawNormalizedStroke(activePoints, Color(inkColorInt), 5.5f)
                            }
                        }
                    }

                    OutlinedTextField(
                        value = stampCaption,
                        onValueChange = { stampCaption = it },
                        enabled = !isProcessing,
                        singleLine = true,
                        label = { Text(if (isEn) "Optional Name / Date Stamp" else "Teks Stempel / Nama di Bawah TTD (Opsional)") },
                        placeholder = { Text(if (isEn) "e.g. Wali Asuh • 16 Des 2026" else "Misal: Wali Asuh • 16 Des 2026") },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_pdf_sign_stamp")
                    )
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
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isEn) "2. Target Page & Position" else "2. Halaman & Posisi TTD",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconButton(
                                    onClick = { if (targetPage > 0) targetPage-- },
                                    enabled = targetPage > 0 && !isProcessing,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.ChevronLeft, contentDescription = if (isEn) "Previous page" else "Halaman sebelumnya")
                                }
                                Text(
                                    text = "${targetPage + 1} / ${src.pageCount}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                )
                                IconButton(
                                    onClick = { if (targetPage < src.pageCount - 1) targetPage++ },
                                    enabled = targetPage < src.pageCount - 1 && !isProcessing,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(Icons.Default.ChevronRight, contentDescription = if (isEn) "Next page" else "Halaman berikutnya")
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = centerX > 0.6f && centerY > 0.6f,
                                onClick = { centerX = 0.74f; centerY = 0.80f },
                                label = { Text(if (isEn) "Bottom Right" else "Kanan Bawah", fontSize = 11.5.sp) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            FilterChip(
                                selected = centerX in 0.4f..0.6f && centerY > 0.6f,
                                onClick = { centerX = 0.50f; centerY = 0.80f },
                                label = { Text(if (isEn) "Bottom Center" else "Tengah Bawah", fontSize = 11.5.sp) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            FilterChip(
                                selected = centerX < 0.4f && centerY > 0.6f,
                                onClick = { centerX = 0.26f; centerY = 0.80f },
                                label = { Text(if (isEn) "Bottom Left" else "Kiri Bawah", fontSize = 11.5.sp) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }

                        val previewBmp = pagePreview
                        val ratio = if (previewBmp != null && previewBmp.height > 0) {
                            (previewBmp.width.toFloat() / previewBmp.height.toFloat()).coerceIn(0.55f, 1.5f)
                        } else {
                            0.71f
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(ratio)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .border(1.dp, Color(0xFFCBD5E1), RoundedCornerShape(12.dp))
                        ) {
                            if (previewBmp != null) {
                                Image(
                                    bitmap = previewBmp.asImageBitmap(),
                                    contentDescription = null,
                                    contentScale = ContentScale.FillBounds,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val boxW = size.width * widthRatio
                                val boxH = boxW * 0.50f
                                val left = (size.width * centerX - boxW / 2f).coerceIn(4f, (size.width - boxW - 4f).coerceAtLeast(4f))
                                val top = (size.height * centerY - boxH / 2f).coerceIn(4f, (size.height - boxH - 12f).coerceAtLeast(4f))
                                drawRect(
                                    color = Color(0xFF1D4ED8).copy(alpha = 0.10f),
                                    topLeft = Offset(left, top),
                                    size = androidx.compose.ui.geometry.Size(boxW, boxH)
                                )
                                drawRect(
                                    color = Color(0xFF1D4ED8),
                                    topLeft = Offset(left, top),
                                    size = androidx.compose.ui.geometry.Size(boxW, boxH),
                                    style = Stroke(width = 2.5f)
                                )
                                completedStrokes.forEach { stroke ->
                                    if (stroke.normalizedPoints.size >= 2) {
                                        val path = Path()
                                        stroke.normalizedPoints.forEachIndexed { idx, pt ->
                                            val px = left + pt.first * boxW
                                            val py = top + pt.second * boxH
                                            if (idx == 0) path.moveTo(px, py) else path.lineTo(px, py)
                                        }
                                        drawPath(
                                            path = path,
                                            color = Color(stroke.colorInt),
                                            style = Stroke(width = 3.2f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                                        )
                                    }
                                }
                            }
                        }

                        Column {
                            Text(
                                text = if (isEn) "Signature Size (${(widthRatio * 100).toInt()}%)" else "Ukuran Tanda Tangan (${(widthRatio * 100).toInt()}%)",
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Slider(
                                value = widthRatio,
                                onValueChange = { widthRatio = it },
                                valueRange = 0.18f..0.60f
                            )
                        }

                        OutlinedTextField(
                            value = outputName,
                            onValueChange = { outputName = it },
                            enabled = !isProcessing,
                            singleLine = true,
                            label = { Text(if (isEn) "Output File Name" else "Nama File PDF Hasil") },
                            suffix = { Text(".pdf", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_pdf_sign_filename")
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
                                scope.launch {
                                    isProcessing = true
                                    errorMessage = null
                                    progressDone = 0
                                    progressTotal = src.pageCount
                                    PdfToolboxHelper.signPdfToDevice(
                                        context = context,
                                        source = src,
                                        strokes = completedStrokes.toList(),
                                        placement = PdfSignaturePlacement(
                                            targetZeroBasedPage = targetPage,
                                            normalizedCenterX = centerX,
                                            normalizedCenterY = centerY,
                                            widthRatio = widthRatio,
                                            stampCaption = stampCaption
                                        ),
                                        outputBaseName = outputName,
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
                            enabled = hasSignatureOrStamp && !isProcessing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("btn_pdf_sign_execute"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White)
                        ) {
                            Icon(Icons.Default.Draw, contentDescription = null, modifier = Modifier.size(19.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isEn) "Apply & Download Signed PDF" else "Terapkan & Download PDF",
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

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawNormalizedStroke(
    points: List<Pair<Float, Float>>,
    color: Color,
    strokeWidthPx: Float
) {
    if (points.size < 2) return
    val path = Path()
    points.forEachIndexed { idx, pt ->
        val x = pt.first * size.width
        val y = pt.second * size.height
        if (idx == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    drawPath(
        path = path,
        color = color,
        style = Stroke(width = strokeWidthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
    )
}
