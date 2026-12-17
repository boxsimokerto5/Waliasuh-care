package com.example.ui.dialogs

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.PictureAsPdf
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ui.components.PopupHeaderPalettes
import com.example.util.ImageToPdfPageMode
import com.example.util.ImageToPdfSourceItem
import com.example.util.PdfMergeOutputResult
import com.example.util.PdfMergerHelper
import com.example.util.PdfToolboxHelper
import kotlinx.coroutines.launch

@Composable
fun ImagesToPdfSheet(
    isEn: Boolean = false,
    initialImages: List<ImageToPdfSourceItem> = emptyList(),
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val accent = Color(0xFF5B21B6)

    var imageItems by remember { mutableStateOf(initialImages) }
    var pageMode by remember { mutableStateOf(ImageToPdfPageMode.A4_PORTRAIT) }
    var outputName by remember { mutableStateOf(PdfToolboxHelper.defaultToolFileName("Foto_ke_PDF")) }
    var isProcessing by remember { mutableStateOf(false) }
    var progressDone by remember { mutableIntStateOf(0) }
    var progressTotal by remember { mutableIntStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<PdfMergeOutputResult?>(null) }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 30)
    ) { uris: List<Uri> ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        scope.launch {
            errorMessage = null
            val added = uris.mapNotNull { uri ->
                PdfToolboxHelper.inspectImageUri(context, uri).getOrNull()
            }
            if (added.isNotEmpty()) {
                imageItems = imageItems + added
                result = null
            }
        }
    }

    val listState = rememberLazyListState()

    LaunchedEffect(result) {
        if (result != null) listState.animateScrollToItem(2)
    }

    PdfToolScaffoldDialog(
        title = if (isEn) "Images to PDF" else "Foto Galeri ke PDF",
        subtitle = if (isEn) "Convert Photos to 1 PDF • Local Only" else "Susun Foto Galeri Jadi PDF • Tanpa Database",
        icon = Icons.Default.PhotoLibrary,
        palette = PopupHeaderPalettes.PurpleViolet,
        sheetTestTag = "sheet_images_to_pdf",
        closeTestTag = "btn_close_images_to_pdf",
        closeContentDescription = if (isEn) "Close Images to PDF" else "Tutup Foto ke PDF",
        isBusy = isProcessing,
        listState = listState,
        onDismiss = onDismiss
    ) {
        item {
            PdfToolLocalOnlyBanner(
                isEn = isEn,
                accentColor = accent,
                bgColor = Color(0xFFF5F3FF),
                borderColor = Color(0xFFDDD6FE),
                descriptionId = "Foto galeri disusun langsung jadi PDF di perangkat ini & didownload ke Download/WaliAsuhCare tanpa masuk database.",
                descriptionEn = "Gallery photos are compiled directly to PDF on this device and downloaded to Download/WaliAsuhCare without database storage.",
                testTag = "banner_images_to_pdf_local_only"
            )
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
                    Button(
                        onClick = {
                            pickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isProcessing,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_img_to_pdf_pick"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEn) "Pick Photos from Gallery" else "Pilih Foto dari Galeri",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(
                            selected = pageMode == ImageToPdfPageMode.A4_PORTRAIT,
                            onClick = { pageMode = ImageToPdfPageMode.A4_PORTRAIT },
                            label = { Text(if (isEn) "Neat A4 Page" else "Kertas A4 Rapi", fontSize = 12.sp) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("chip_img_to_pdf_a4")
                        )
                        FilterChip(
                            selected = pageMode == ImageToPdfPageMode.FIT_IMAGE,
                            onClick = { pageMode = ImageToPdfPageMode.FIT_IMAGE },
                            label = { Text(if (isEn) "Original Ratio" else "Ukuran Asli Foto", fontSize = 12.sp) },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("chip_img_to_pdf_fit")
                        )
                    }

                    errorMessage?.let { err ->
                        Text(
                            text = err,
                            fontSize = 12.sp,
                            color = Color(0xFFDC2626),
                            modifier = Modifier.testTag("text_img_to_pdf_error")
                        )
                    }
                }
            }
        }

        result?.let { out ->
            item {
                PdfToolSuccessCard(
                    title = if (isEn) "PDF Created & Downloaded!" else "PDF Foto Berhasil Dibuat & Didownload!",
                    summaryText = "${out.totalPages} ${if (isEn) "pages" else "halaman"} • ${PdfMergerHelper.formatFileSize(out.outputSizeBytes)}",
                    savedLocationLabel = out.savedLocationLabel,
                    cachePdfFile = out.cachePdfFile,
                    fileNameForShare = out.fileName,
                    isEn = isEn,
                    cardTestTag = "card_img_to_pdf_success",
                    openTestTag = "btn_img_to_pdf_open",
                    shareTestTag = "btn_img_to_pdf_share",
                    onReset = {
                        imageItems = emptyList()
                        result = null
                        errorMessage = null
                        outputName = PdfToolboxHelper.defaultToolFileName("Foto_ke_PDF")
                    }
                )
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEn) "Selected Photos (${imageItems.size})" else "Urutan Foto (${imageItems.size})",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                if (imageItems.isNotEmpty() && !isProcessing) {
                    TextButton(
                        onClick = { imageItems = emptyList(); result = null },
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(if (isEn) "Clear" else "Bersihkan", color = Color(0xFFDC2626))
                    }
                }
            }
        }

        if (imageItems.isEmpty()) {
            item {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("empty_img_to_pdf"),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(22.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isEn) "No Photos Added Yet" else "Belum Ada Foto Dipilih",
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = if (isEn) "Pick 1 or more gallery photos above to compile into a PDF." else "Pilih 1 atau lebih foto dari Galeri untuk dijadikan file PDF.",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            itemsIndexed(imageItems, key = { _, it -> it.id }) { idx, img ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("card_img_to_pdf_item_$idx"),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, top = 8.dp, bottom = 8.dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFEDE9FE),
                            modifier = Modifier.size(30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text("${idx + 1}", fontWeight = FontWeight.ExtraBold, fontSize = 12.sp, color = accent)
                            }
                        }
                        AsyncImage(
                            model = ImageRequest.Builder(context).data(img.uri).crossfade(true).build(),
                            contentDescription = null,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = img.displayName,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (img.sizeBytes > 0L) PdfMergerHelper.formatFileSize(img.sizeBytes) else if (isEn) "Gallery Photo" else "Foto Galeri",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(
                            onClick = { imageItems = PdfMergerHelper.moveItem(imageItems, idx, idx - 1) },
                            enabled = !isProcessing && idx > 0,
                            modifier = Modifier.size(48.dp)
                        ) { Icon(Icons.Default.ArrowUpward, contentDescription = if (isEn) "Move up" else "Naik") }
                        IconButton(
                            onClick = { imageItems = PdfMergerHelper.moveItem(imageItems, idx, idx + 1) },
                            enabled = !isProcessing && idx < imageItems.lastIndex,
                            modifier = Modifier.size(48.dp)
                        ) { Icon(Icons.Default.ArrowDownward, contentDescription = if (isEn) "Move down" else "Turun") }
                        IconButton(
                            onClick = { imageItems = imageItems.filterNot { it.id == img.id } },
                            enabled = !isProcessing,
                            modifier = Modifier.size(48.dp)
                        ) { Icon(Icons.Default.DeleteOutline, contentDescription = if (isEn) "Remove" else "Hapus", tint = Color(0xFFDC2626)) }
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
                        label = { Text(if (isEn) "Output PDF Name" else "Nama File PDF Hasil") },
                        suffix = { Text(".pdf", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_img_to_pdf_filename")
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
                                progressTotal = imageItems.size
                                PdfToolboxHelper.convertImagesToPdfToDevice(
                                    context = context,
                                    images = imageItems,
                                    outputBaseName = outputName,
                                    pageMode = pageMode,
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
                        enabled = imageItems.isNotEmpty() && !isProcessing,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 50.dp)
                            .testTag("btn_img_to_pdf_execute"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(19.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (isEn) "Create & Download PDF" else "Buat & Download PDF",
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
