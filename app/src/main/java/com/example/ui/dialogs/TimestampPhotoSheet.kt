package com.example.ui.dialogs

import android.Manifest
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.ui.components.PopupHeaderPalettes
import com.example.util.LocalFieldUtilitiesHelper
import com.example.util.LocalImageOutputResult
import com.example.util.TimestampPosition
import com.example.util.TimestampStyle
import kotlinx.coroutines.launch

@Composable
fun TimestampPhotoSheet(
    defaultLocationLabel: String = "",
    isEn: Boolean = false,
    initialPhotoUri: Uri? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val accent = Color(0xFF0F766E)
    val listState = rememberLazyListState()

    var selectedUri by remember { mutableStateOf(initialPhotoUri) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var dateTimeText by remember { mutableStateOf(LocalFieldUtilitiesHelper.formatCurrentTimestampLabel(isEn)) }
    var activityCaption by remember { mutableStateOf("") }
    var locationText by remember { mutableStateOf(defaultLocationLabel) }
    var position by remember { mutableStateOf(TimestampPosition.BOTTOM_LEFT) }
    var style by remember { mutableStateOf(TimestampStyle.DARK_BADGE) }
    var outputName by remember { mutableStateOf(LocalFieldUtilitiesHelper.defaultImageBaseName("Foto_Stempel")) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isProcessing by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var result by remember { mutableStateOf<LocalImageOutputResult?>(null) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            selectedUri = uri
            result = null
            errorMessage = null
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            selectedUri = uri
            dateTimeText = LocalFieldUtilitiesHelper.formatCurrentTimestampLabel(isEn)
            result = null
            errorMessage = null
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val (_, uri) = LocalFieldUtilitiesHelper.createTempCameraCaptureUri(context)
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        } else {
            errorMessage = if (isEn) {
                "Camera permission denied. You can still pick a photo from gallery."
            } else {
                "Izin kamera ditolak. Anda tetap bisa memilih foto dari galeri."
            }
        }
    }

    LaunchedEffect(selectedUri, dateTimeText, activityCaption, locationText, position, style) {
        val uri = selectedUri
        previewBitmap = if (uri != null) {
            LocalFieldUtilitiesHelper.renderTimestampPreviewBitmap(
                context = context,
                sourceUri = uri,
                dateTimeText = dateTimeText,
                activityCaption = activityCaption,
                locationLabel = locationText,
                position = position,
                style = style,
                maxSidePx = 960
            )
        } else {
            null
        }
    }

    LaunchedEffect(result) {
        if (result != null) listState.animateScrollToItem(2)
    }

    PdfToolScaffoldDialog(
        title = if (isEn) "Timestamp Photo" else "Foto Stempel Waktu",
        subtitle = if (isEn) "Date, Time & Activity Stamp • Local Only" else "Stempel Tanggal, Jam & Lokasi • Tanpa Database",
        icon = Icons.Default.Schedule,
        palette = PopupHeaderPalettes.TealOcean,
        sheetTestTag = "sheet_timestamp_photo",
        closeTestTag = "btn_close_timestamp_photo",
        closeContentDescription = if (isEn) "Close Timestamp Photo" else "Tutup Foto Stempel Waktu",
        isBusy = isProcessing,
        listState = listState,
        onDismiss = onDismiss
    ) {
        item {
            PdfToolLocalOnlyBanner(
                isEn = isEn,
                accentColor = accent,
                bgColor = Color(0xFFF0FDFA),
                borderColor = Color(0xFF99F6E4),
                descriptionId = "Foto langsung diberi stempel waktu & kegiatan di HP ini lalu disimpan ke Pictures/WaliAsuhCare tanpa masuk database.",
                descriptionEn = "Photos are stamped locally on your device and saved to Pictures/WaliAsuhCare with zero database storage.",
                testTag = "banner_timestamp_local_only"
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
                        text = if (isEn) "1. Capture or Pick Photo" else "1. Ambil Kamera atau Pilih Galeri",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.ExtraBold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                val granted = ContextCompat.checkSelfPermission(
                                    context,
                                    Manifest.permission.CAMERA
                                ) == PackageManager.PERMISSION_GRANTED
                                if (granted) {
                                    val (_, uri) = LocalFieldUtilitiesHelper.createTempCameraCaptureUri(context)
                                    pendingCameraUri = uri
                                    cameraLauncher.launch(uri)
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            enabled = !isProcessing,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_timestamp_camera"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White)
                        ) {
                            Icon(Icons.Default.CameraAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEn) "Camera" else "Kamera", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        }

                        OutlinedButton(
                            onClick = {
                                galleryLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            enabled = !isProcessing,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_timestamp_gallery"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, accent)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEn) "Gallery" else "Galeri HP", color = accent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        }
                    }

                    errorMessage?.let { err ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("text_timestamp_error"),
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
                    title = if (isEn) "Stamped Photo Saved!" else "Foto Stempel Tersimpan!",
                    summaryText = if (isEn) "Saved as JPG to your device gallery" else "Berhasil disimpan ke Galeri perangkat",
                    savedLocationLabel = out.savedLocationLabel,
                    cacheImageFiles = out.cacheImageFiles,
                    shareTitle = outputName,
                    isEn = isEn,
                    cardTestTag = "card_timestamp_success",
                    shareTestTag = "btn_timestamp_share",
                    onReset = {
                        selectedUri = null
                        result = null
                        previewBitmap = null
                        outputName = LocalFieldUtilitiesHelper.defaultImageBaseName("Foto_Stempel")
                    }
                )
            }
        }

        if (selectedUri != null) {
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
                            text = if (isEn) "2. Preview & Customize Stamp" else "2. Pratinjau & Isi Stempel",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.ExtraBold
                        )

                        val bmp = previewBitmap
                        val ratio = if (bmp != null && bmp.height > 0) {
                            (bmp.width.toFloat() / bmp.height.toFloat()).coerceIn(0.6f, 1.8f)
                        } else {
                            1.25f
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .aspectRatio(ratio)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0F172A))
                                .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            if (bmp != null) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = if (isEn) "Timestamp preview" else "Pratinjau foto stempel",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            OutlinedTextField(
                                value = dateTimeText,
                                onValueChange = { dateTimeText = it },
                                enabled = !isProcessing,
                                singleLine = true,
                                label = { Text(if (isEn) "Date & Time" else "Tanggal & Jam") },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.weight(1f)
                            )
                            IconButton(
                                onClick = { dateTimeText = LocalFieldUtilitiesHelper.formatCurrentTimestampLabel(isEn) },
                                enabled = !isProcessing,
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = if (isEn) "Refresh time" else "Perbarui waktu sekarang",
                                    tint = accent
                                )
                            }
                        }

                        val presets = if (isEn) {
                            listOf("Medical Check", "Item Handover", "Dorm Activity", "Visit Proof")
                        } else {
                            listOf("Kunjungan Berobat", "Serah Terima Barang", "Kegiatan Asrama", "Bukti Piket")
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            presets.forEach { preset ->
                                FilterChip(
                                    selected = activityCaption == preset,
                                    onClick = { activityCaption = if (activityCaption == preset) "" else preset },
                                    label = { Text(preset, fontSize = 11.5.sp) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }

                        OutlinedTextField(
                            value = activityCaption,
                            onValueChange = { activityCaption = it },
                            enabled = !isProcessing,
                            singleLine = true,
                            label = { Text(if (isEn) "Activity Label" else "Keterangan Kegiatan") },
                            placeholder = { Text(if (isEn) "e.g. Clinic Checkup" else "Misal: Kontrol Puskesmas") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_timestamp_caption")
                        )

                        OutlinedTextField(
                            value = locationText,
                            onValueChange = { locationText = it },
                            enabled = !isProcessing,
                            singleLine = true,
                            label = { Text(if (isEn) "Location / School" else "Lokasi / Nama Sekolah") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_timestamp_location")
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            FilterChip(
                                selected = position == TimestampPosition.BOTTOM_LEFT,
                                onClick = { position = TimestampPosition.BOTTOM_LEFT },
                                label = { Text(if (isEn) "Bottom Left" else "Kiri Bawah", fontSize = 11.5.sp) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            FilterChip(
                                selected = position == TimestampPosition.BOTTOM_RIGHT,
                                onClick = { position = TimestampPosition.BOTTOM_RIGHT },
                                label = { Text(if (isEn) "Bottom Right" else "Kanan Bawah", fontSize = 11.5.sp) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            FilterChip(
                                selected = position == TimestampPosition.TOP_LEFT,
                                onClick = { position = TimestampPosition.TOP_LEFT },
                                label = { Text(if (isEn) "Top Left" else "Kiri Atas", fontSize = 11.5.sp) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = style == TimestampStyle.DARK_BADGE,
                                onClick = { style = TimestampStyle.DARK_BADGE },
                                label = { Text(if (isEn) "Dark Badge" else "Pita Gelap", fontSize = 12.sp) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                            FilterChip(
                                selected = style == TimestampStyle.CLEAN_WHITE,
                                onClick = { style = TimestampStyle.CLEAN_WHITE },
                                label = { Text(if (isEn) "Clean White" else "Kartu Putih", fontSize = 12.sp) },
                                modifier = Modifier.heightIn(min = 48.dp)
                            )
                        }

                        Button(
                            onClick = {
                                val uri = selectedUri ?: return@Button
                                scope.launch {
                                    isProcessing = true
                                    errorMessage = null
                                    LocalFieldUtilitiesHelper.saveTimestampedPhotoToGallery(
                                        context = context,
                                        sourceUri = uri,
                                        dateTimeText = dateTimeText,
                                        activityCaption = activityCaption,
                                        locationLabel = locationText,
                                        position = position,
                                        style = style,
                                        outputBaseName = outputName,
                                        isEn = isEn
                                    ).onSuccess { out ->
                                        result = out
                                        showMainThreadToast(context, out.savedLocationLabel)
                                    }.onFailure { err ->
                                        errorMessage = err.message
                                    }
                                    isProcessing = false
                                }
                            },
                            enabled = !isProcessing,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("btn_timestamp_save"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(19.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isProcessing) {
                                    if (isEn) "Saving to Gallery..." else "Menyimpan ke Galeri..."
                                } else if (isEn) {
                                    "Save Stamped Photo to Gallery"
                                } else {
                                    "Simpan Foto Stempel ke Galeri"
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
