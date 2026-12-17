package com.example.ui.dialogs

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Compress
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import com.example.util.ImageCompressionPreset
import com.example.util.LocalFieldUtilitiesHelper
import com.example.util.LocalImageOutputResult
import com.example.util.LocalImageSourceItem
import com.example.util.PdfMergerHelper
import kotlinx.coroutines.launch

@Composable
fun PhotoCompressSheet(
    isEn: Boolean = false,
    initialPhotos: List<LocalImageSourceItem> = emptyList(),
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val accent = Color(0xFFEA580C)
    val listState = rememberLazyListState()

    var photoItems by remember { mutableStateOf(initialPhotos) }
    var preset by remember { mutableStateOf(ImageCompressionPreset.BALANCED) }
    var outputName by remember { mutableStateOf(LocalFieldUtilitiesHelper.defaultImageBaseName("Foto_Hemat")) }
    var isProcessing by remember { mutableStateOf(false) }
    var progressDone by remember { mutableIntStateOf(0) }
    var progressTotal by remember { mutableIntStateOf(0) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<LocalImageOutputResult?>(null) }

    val pickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 20)
    ) { uris: List<Uri> ->
        if (uris.isEmpty()) return@rememberLauncherForActivityResult
        scope.launch {
            errorMessage = null
            result = null
            val inspected = uris.mapNotNull { LocalFieldUtilitiesHelper.inspectImageSource(context, it).getOrNull() }
            if (inspected.isNotEmpty()) {
                photoItems = photoItems + inspected
            }
        }
    }

    LaunchedEffect(result) {
        if (result != null) listState.animateScrollToItem(2)
    }

    PdfToolScaffoldDialog(
        title = if (isEn) "Batch Photo Compressor" else "Kompres Foto Massal",
        subtitle = if (isEn) "Shrink Photo Sizes for Chat • Local Only" else "Perkecil Ukuran Banyak Foto • Tanpa Database",
        icon = Icons.Default.Compress,
        palette = PopupHeaderPalettes.WarmOrange,
        sheetTestTag = "sheet_photo_compress",
        closeTestTag = "btn_close_photo_compress",
        closeContentDescription = if (isEn) "Close Photo Compressor" else "Tutup Kompres Foto",
        isBusy = isProcessing,
        listState = listState,
        onDismiss = onDismiss
    ) {
        item {
            PdfToolLocalOnlyBanner(
                isEn = isEn,
                accentColor = accent,
                bgColor = Color(0xFFFFF7ED),
                borderColor = Color(0xFFFED7AA),
                descriptionId = "Foto dikompres langsung di perangkat menjadi JPG ringan ke Pictures/WaliAsuhCare tanpa masuk database.",
                descriptionEn = "Photos are compressed locally on this device to Pictures/WaliAsuhCare with zero database storage.",
                testTag = "banner_photo_compress_local_only"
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
                        text = if (isEn) "1. Select Gallery Photos (${photoItems.size})" else "1. Pilih Foto Galeri (${photoItems.size})",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )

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
                            .testTag("btn_photo_compress_pick"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White)
                    ) {
                        Icon(Icons.Default.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isEn) "Add Gallery Photos" else "Pilih Foto dari Galeri", fontWeight = FontWeight.Bold)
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
                                    Text(
                                        text = PdfMergerHelper.formatFileSize(img.sizeBytes),
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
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
                                .testTag("text_photo_compress_error"),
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
                val savedPct = if (out.totalInputBytes > 0L && out.totalOutputBytes < out.totalInputBytes) {
                    (((out.totalInputBytes - out.totalOutputBytes) * 100L) / out.totalInputBytes).toInt()
                } else {
                    0
                }
                val summary = if (savedPct > 0) {
                    "${PdfMergerHelper.formatFileSize(out.totalInputBytes)} -> ${PdfMergerHelper.formatFileSize(out.totalOutputBytes)} (${if (isEn) "Saved" else "Hemat"} $savedPct%)"
                } else {
                    "${out.cacheImageFiles.size} JPG • ${PdfMergerHelper.formatFileSize(out.totalOutputBytes)}"
                }
                ImageToolSuccessCard(
                    title = if (isEn) "Photos Compressed!" else "Foto Selesai Dikompres!",
                    summaryText = summary,
                    savedLocationLabel = out.savedLocationLabel,
                    cacheImageFiles = out.cacheImageFiles,
                    shareTitle = outputName,
                    isEn = isEn,
                    cardTestTag = "card_photo_compress_success",
                    shareTestTag = "btn_photo_compress_share",
                    onReset = {
                        photoItems = emptyList()
                        result = null
                        outputName = LocalFieldUtilitiesHelper.defaultImageBaseName("Foto_Hemat")
                    }
                )
            }
        }

        if (photoItems.isNotEmpty()) {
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
                            text = if (isEn) "2. Compression Preset & Output" else "2. Kualitas Kompresi",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        listOf(
                            Triple(
                                ImageCompressionPreset.LIGHT,
                                if (isEn) "Light (High Detail)" else "Ringan (Jernih)",
                                if (isEn) "Max 1600px • 85% JPG" else "Maks 1600px • Kualitas 85%"
                            ),
                            Triple(
                                ImageCompressionPreset.BALANCED,
                                if (isEn) "Balanced (Recommended)" else "Sedang (Direkomendasikan)",
                                if (isEn) "Max 1280px • 72% JPG" else "Maks 1280px • Kualitas 72%"
                            ),
                            Triple(
                                ImageCompressionPreset.WHATSAPP_SAVER,
                                if (isEn) "WhatsApp Data Saver" else "Hemat Kuota WA",
                                if (isEn) "Max 960px • 55% JPG" else "Maks 960px • Kualitas 55%"
                            )
                        ).forEach { (itemPreset, title, desc) ->
                            val selected = preset == itemPreset
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable(enabled = !isProcessing) { preset = itemPreset },
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) accent.copy(alpha = 0.08f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                border = BorderStroke(1.dp, if (selected) accent else MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    RadioButton(
                                        selected = selected,
                                        onClick = { preset = itemPreset },
                                        colors = RadioButtonDefaults.colors(selectedColor = accent)
                                    )
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(title, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                        Text(desc, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = outputName,
                            onValueChange = { outputName = it },
                            enabled = !isProcessing,
                            singleLine = true,
                            label = { Text(if (isEn) "File Name Prefix" else "Awalan Nama File") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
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
                                text = if (isEn) "Compressing $progressDone / $progressTotal..." else "Mengompres $progressDone / $progressTotal foto...",
                                fontSize = 11.5.sp,
                                color = accent
                            )
                        }

                        Button(
                            onClick = {
                                scope.launch {
                                    isProcessing = true
                                    errorMessage = null
                                    progressDone = 0
                                    progressTotal = photoItems.size
                                    LocalFieldUtilitiesHelper.compressImagesBatchToGallery(
                                        context = context,
                                        items = photoItems,
                                        preset = preset,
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
                            enabled = !isProcessing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("btn_photo_compress_execute"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White)
                        ) {
                            Icon(Icons.Default.Compress, contentDescription = null, modifier = Modifier.size(19.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isEn) "Compress & Save JPGs" else "Kompres & Simpan ke Galeri",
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
