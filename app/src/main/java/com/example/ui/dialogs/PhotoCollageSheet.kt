package com.example.ui.dialogs

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.asImageBitmap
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
import com.example.util.LocalFieldUtilitiesHelper
import com.example.util.LocalImageOutputResult
import com.example.util.LocalImageSourceItem
import com.example.util.PdfMergerHelper
import com.example.util.PhotoCollageLayout
import kotlinx.coroutines.launch

@Composable
fun PhotoCollageSheet(
    isEn: Boolean = false,
    initialPhotos: List<LocalImageSourceItem> = emptyList(),
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val accent = Color(0xFF0284C7)
    val listState = rememberLazyListState()

    var photoItems by remember { mutableStateOf(initialPhotos.take(4)) }
    var layout by remember { mutableStateOf(PhotoCollageLayout.STACK_VERTICAL_2) }
    var captionPreset by remember { mutableStateOf(0) } // 0=none, 1=Depan/Belakang, 2=Sebelum/Sesudah
    var addSpacing by remember { mutableStateOf(true) }
    var outputName by remember { mutableStateOf(LocalFieldUtilitiesHelper.defaultImageBaseName("Kolase_Foto")) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isProcessing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<LocalImageOutputResult?>(null) }

    val captionsForSelection = remember(captionPreset, photoItems.size, isEn) {
        when (captionPreset) {
            1 -> if (isEn) listOf("Front", "Back", "Page 3", "Page 4") else listOf("Depan", "Belakang", "Foto 3", "Foto 4")
            2 -> if (isEn) listOf("Before", "After", "Step 3", "Step 4") else listOf("Sebelum", "Sesudah", "Tahap 3", "Tahap 4")
            else -> emptyList()
        }
    }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 4)
    ) { uris: List<Uri> ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        scope.launch {
            errorMessage = null
            result = null
            val inspected = uris.mapNotNull { LocalFieldUtilitiesHelper.inspectImageSource(context, it).getOrNull() }
            if (inspected.isNotEmpty()) {
                photoItems = (photoItems + inspected).take(4)
                if (photoItems.size >= 3) layout = PhotoCollageLayout.GRID_2X2
            }
        }
    }

    LaunchedEffect(photoItems, layout, captionsForSelection, addSpacing) {
        previewBitmap = if (photoItems.size >= 2) {
            LocalFieldUtilitiesHelper.renderPhotoCollageBitmap(
                context = context,
                uris = photoItems.map { it.uri },
                layout = layout,
                captions = captionsForSelection,
                addSpacing = addSpacing,
                maxCanvasWidth = 960
            )
        } else {
            null
        }
    }

    LaunchedEffect(result) {
        if (result != null) listState.animateScrollToItem(2)
    }

    PdfToolScaffoldDialog(
        title = if (isEn) "2-in-1 Photo Collage" else "Kolase Foto 2-in-1",
        subtitle = if (isEn) "ID Cards, Before-After & Grids • Local Only" else "Gabung KTP/KK, Before-After & Grid • Tanpa Database",
        icon = Icons.Default.GridView,
        palette = PopupHeaderPalettes.SkyCyan,
        sheetTestTag = "sheet_photo_collage",
        closeTestTag = "btn_close_photo_collage",
        closeContentDescription = if (isEn) "Close Photo Collage" else "Tutup Kolase Foto",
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
                descriptionId = "Gabungkan 2–4 foto menjadi 1 gambar rapi langsung di perangkat, lalu simpan ke Galeri tanpa masuk database.",
                descriptionEn = "Combine 2–4 photos into one clean image locally on your device and save straight to Gallery with zero DB storage.",
                testTag = "banner_collage_local_only"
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
                    Text(
                        text = if (isEn) "1. Pick 2–4 Photos (${photoItems.size}/4)" else "1. Pilih 2–4 Foto (${photoItems.size}/4)",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

                    Button(
                        onClick = {
                            pickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        enabled = !isProcessing && photoItems.size < 4,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_collage_pick"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isEn) "Pick Photos from Gallery" else "Pilih Foto dari Galeri", fontWeight = FontWeight.Bold)
                    }

                    photoItems.forEachIndexed { idx, img ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                AsyncImage(
                                    model = ImageRequest.Builder(context).data(img.uri).crossfade(true).build(),
                                    contentDescription = img.displayName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${idx + 1}. ${img.displayName}",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (img.sizeBytes > 0L) {
                                        Text(
                                            text = PdfMergerHelper.formatFileSize(img.sizeBytes),
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(
                                    onClick = {
                                        photoItems = photoItems.toMutableList().apply { removeAt(idx) }
                                        result = null
                                    },
                                    enabled = !isProcessing,
                                    modifier = Modifier.size(48.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.DeleteOutline,
                                        contentDescription = if (isEn) "Remove photo" else "Hapus foto",
                                        tint = Color(0xFFDC2626)
                                    )
                                }
                            }
                        }
                    }

                    errorMessage?.let { err ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("text_collage_error"),
                            shape = RoundedCornerShape(10.dp),
                            color = Color(0xFFFEF2F2),
                            border = BorderStroke(1.dp, Color(0xFFFCA5A5))
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.ErrorOutline, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
                                Text(err, fontSize = 11.5.sp, color = Color(0xFF991B1B), modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
        }

        result?.let { out ->
            item {
                ImageToolSuccessCard(
                    title = if (isEn) "Collage Saved to Gallery!" else "Kolase Foto Tersimpan!",
                    summaryText = "${photoItems.size} ${if (isEn) "photos merged" else "foto digabung"} • ${PdfMergerHelper.formatFileSize(out.totalOutputBytes)}",
                    savedLocationLabel = out.savedLocationLabel,
                    cacheImageFiles = out.cacheImageFiles,
                    shareTitle = outputName,
                    isEn = isEn,
                    cardTestTag = "card_collage_success",
                    shareTestTag = "btn_collage_share",
                    onReset = {
                        photoItems = emptyList()
                        result = null
                        previewBitmap = null
                        outputName = LocalFieldUtilitiesHelper.defaultImageBaseName("Kolase_Foto")
                    }
                )
            }
        }

        if (photoItems.size >= 2) {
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
                            text = if (isEn) "2. Layout & Preview" else "2. Tata Letak & Pratinjau",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = layout == PhotoCollageLayout.STACK_VERTICAL_2,
                                onClick = { layout = PhotoCollageLayout.STACK_VERTICAL_2 },
                                label = { Text(if (isEn) "Top-Bottom (ID)" else "Atas–Bawah (KTP/KK)", fontSize = 11.sp) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            FilterChip(
                                selected = layout == PhotoCollageLayout.SIDE_BY_SIDE_2,
                                onClick = { layout = PhotoCollageLayout.SIDE_BY_SIDE_2 },
                                label = { Text(if (isEn) "Side-by-Side" else "Kiri–Kanan", fontSize = 11.sp) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            FilterChip(
                                selected = layout == PhotoCollageLayout.GRID_2X2,
                                onClick = { layout = PhotoCollageLayout.GRID_2X2 },
                                label = { Text("Grid 2x2", fontSize = 11.sp) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = captionPreset == 0,
                                onClick = { captionPreset = 0 },
                                label = { Text(if (isEn) "No Label" else "Tanpa Label", fontSize = 11.sp) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            FilterChip(
                                selected = captionPreset == 1,
                                onClick = { captionPreset = 1 },
                                label = { Text(if (isEn) "Front / Back" else "Depan / Belakang", fontSize = 11.sp) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            FilterChip(
                                selected = captionPreset == 2,
                                onClick = { captionPreset = 2 },
                                label = { Text(if (isEn) "Before / After" else "Sebelum / Sesudah", fontSize = 11.sp) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isEn) "White Border Spacing" else "Beri Bingkai & Jarak Putih",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Switch(checked = addSpacing, onCheckedChange = { addSpacing = it })
                        }

                        val bmp = previewBitmap
                        val ratio = if (bmp != null && bmp.height > 0) {
                            (bmp.width.toFloat() / bmp.height.toFloat()).coerceIn(0.65f, 1.5f)
                        } else {
                            0.95f
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(ratio)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White)
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = if (isEn) "Collage preview" else "Pratinjau kolase",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        OutlinedTextField(
                            value = outputName,
                            onValueChange = { outputName = it },
                            enabled = !isProcessing,
                            singleLine = true,
                            label = { Text(if (isEn) "Output File Name" else "Nama File JPG Hasil") },
                            suffix = { Text(".jpg", fontSize = 12.sp, fontWeight = FontWeight.Bold) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                scope.launch {
                                    isProcessing = true
                                    errorMessage = null
                                    LocalFieldUtilitiesHelper.savePhotoCollageToGallery(
                                        context = context,
                                        uris = photoItems.map { it.uri },
                                        layout = layout,
                                        captions = captionsForSelection,
                                        addSpacing = addSpacing,
                                        outputBaseName = outputName,
                                        isEn = isEn
                                    ).onSuccess { out ->
                                        result = out
                                        showMainThreadToast(context, out.savedLocationLabel)
                                    }.onFailure { err -> errorMessage = err.message }
                                    isProcessing = false
                                }
                            },
                            enabled = !isProcessing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("btn_collage_save"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(19.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isProcessing) {
                                    if (isEn) "Combining Photos..." else "Menggabungkan Foto..."
                                } else if (isEn) {
                                    "Save Collage to Gallery"
                                } else {
                                    "Simpan Kolase ke Galeri"
                                },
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
