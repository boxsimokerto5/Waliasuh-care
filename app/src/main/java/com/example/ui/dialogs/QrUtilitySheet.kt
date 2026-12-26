package com.example.ui.dialogs

import android.Manifest
import android.content.Intent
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
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.OpenInBrowser
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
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
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun QrUtilitySheet(
    isEn: Boolean = false,
    initialTab: Int = 0,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val accent = Color(0xFF6D28D9)
    val listState = rememberLazyListState()

    var activeTab by remember { mutableIntStateOf(initialTab.coerceIn(0, 1)) }

    // Tab 0: Scan state
    var isLiveCameraOpen by remember { mutableStateOf(false) }
    var isFlashOn by remember { mutableStateOf(false) }
    var hasFlash by remember { mutableStateOf(false) }
    var scannedValue by remember { mutableStateOf<String?>(null) }
    var scanError by remember { mutableStateOf<String?>(null) }

    // Tab 1: Generate state
    var qrContent by remember { mutableStateOf("") }
    var qrCaption by remember { mutableStateOf("") }
    var qrBitmap by remember { mutableStateOf<Bitmap?>(null) }
    var isSavingQr by remember { mutableStateOf(false) }
    var saveResult by remember { mutableStateOf<LocalImageOutputResult?>(null) }
    var genError by remember { mutableStateOf<String?>(null) }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            isLiveCameraOpen = true
            scanError = null
        } else {
            scanError = if (isEn) {
                "Camera permission denied. You can pick a QR photo from gallery."
            } else {
                "Izin kamera ditolak. Anda tetap dapat memilih gambar QR dari galeri."
            }
        }
    }

    val galleryQrLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri == null) return@rememberLauncherForActivityResult
        scope.launch {
            scanError = null
            LocalFieldUtilitiesHelper.decodeBarcodeFromImageUri(context, uri, isEn)
                .onSuccess { raw ->
                    scannedValue = raw
                    isLiveCameraOpen = false
                }
                .onFailure { err ->
                    scanError = err.message
                }
        }
    }

    LaunchedEffect(qrContent, qrCaption) {
        saveResult = null
        qrBitmap = withContext(Dispatchers.Default) {
            LocalFieldUtilitiesHelper.generateQrBitmap(qrContent, qrCaption, sizePx = 640)
        }
    }

    LaunchedEffect(saveResult) {
        if (saveResult != null) listState.animateScrollToItem(2)
    }

    PdfToolScaffoldDialog(
        title = if (isEn) "QR Scanner & Generator" else "Scan & Buat QR Code",
        subtitle = if (isEn) "Scan Barcodes or Create QR JPG • Local Only" else "Pindai QR/Barcode & Buat Gambar QR • Tanpa Database",
        icon = Icons.Default.QrCode2,
        palette = PopupHeaderPalettes.PurpleViolet,
        sheetTestTag = "sheet_qr_utility",
        closeTestTag = "btn_close_qr_utility",
        closeContentDescription = if (isEn) "Close QR Utility" else "Tutup Utilitas QR",
        isBusy = isSavingQr,
        listState = listState,
        onDismiss = onDismiss
    ) {
        item {
            PdfToolLocalOnlyBanner(
                isEn = isEn,
                accentColor = accent,
                bgColor = Color(0xFFF5F3FF),
                borderColor = Color(0xFFDDD6FE),
                descriptionId = "Pemindaian & pembuatan QR Code diproses lokal di HP, dan gambar QR langsung tersimpan ke Galeri tanpa masuk database.",
                descriptionEn = "QR scanning & generation runs locally on your phone; generated QR JPGs save straight to Gallery with no DB.",
                testTag = "banner_qr_local_only"
            )
        }

        item {
            Surface(
                shape = RoundedCornerShape(14.dp),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                TabRow(selectedTabIndex = activeTab) {
                    Tab(
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 },
                        text = { Text(if (isEn) "Scan QR" else "Scan QR / Barcode", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("tab_qr_scan")
                    )
                    Tab(
                        selected = activeTab == 1,
                        onClick = {
                            activeTab = 1
                            isLiveCameraOpen = false
                        },
                        text = { Text(if (isEn) "Create QR" else "Buat QR Code", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("tab_qr_create")
                    )
                }
            }
        }

        if (activeTab == 0) {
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
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    if (isLiveCameraOpen) {
                                        isLiveCameraOpen = false
                                    } else {
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.CAMERA
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) {
                                            isLiveCameraOpen = true
                                            scanError = null
                                        } else {
                                            cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                        }
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_qr_live_camera"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White)
                            ) {
                                Icon(
                                    imageVector = if (isLiveCameraOpen) Icons.Default.QrCodeScanner else Icons.Default.CameraAlt,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isLiveCameraOpen) {
                                        if (isEn) "Stop Camera" else "Tutup Kamera"
                                    } else if (isEn) {
                                        "Camera Scan"
                                    } else {
                                        "Scan Kamera"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 12.5.sp
                                )
                            }

                            OutlinedButton(
                                onClick = {
                                    galleryQrLauncher.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_qr_from_gallery"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, accent)
                            ) {
                                Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEn) "From Gallery" else "Dari Galeri", color = accent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            }
                        }

                        if (isLiveCameraOpen) {
                            val qrFeedbackPlayer = remember(context) { ScannerFeedbackPlayer(context) }
                            androidx.compose.runtime.DisposableEffect(qrFeedbackPlayer) {
                                onDispose { qrFeedbackPlayer.release() }
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .aspectRatio(1.1f)
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(Color.Black)
                            ) {
                                CameraBarcodePreview(
                                    isFlashOn = isFlashOn,
                                    onBarcodeDetected = { raw ->
                                        qrFeedbackPlayer.playDetectedTick()
                                        scannedValue = raw
                                        isLiveCameraOpen = false
                                    },
                                    onFlashAvailabilityChanged = { hasFlash = it },
                                    onCameraError = { err ->
                                        scanError = err
                                        isLiveCameraOpen = false
                                    },
                                    continuousScan = false,
                                    modifier = Modifier.fillMaxSize()
                                )
                                if (hasFlash) {
                                    IconButton(
                                        onClick = { isFlashOn = !isFlashOn },
                                        modifier = Modifier
                                            .align(Alignment.TopEnd)
                                            .padding(6.dp)
                                            .size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (isFlashOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                                            contentDescription = if (isEn) "Toggle flash" else "Nyalakan lampu flash",
                                            tint = Color.White
                                        )
                                    }
                                }
                            }
                        }

                        scanError?.let { err ->
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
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

            scannedValue?.let { value ->
                val isWebUrl = value.startsWith("http://", ignoreCase = true) || value.startsWith("https://", ignoreCase = true)
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("card_qr_scan_result"),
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
                            Text(
                                text = if (isEn) "Decoded Result" else "Hasil Pemindaian",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF065F46)
                            )
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = Color.White,
                                border = BorderStroke(1.dp, Color(0xFFA7F3D0))
                            ) {
                                Text(
                                    text = value,
                                    fontSize = 13.sp,
                                    color = Color(0xFF0F172A),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = {
                                        LocalFieldUtilitiesHelper.copyPlainTextToClipboard(context, "QR", value)
                                        showMainThreadToast(context, if (isEn) "Copied!" else "Hasil QR disalin!")
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_qr_copy_result"),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669), contentColor = Color.White)
                                ) {
                                    Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isEn) "Copy" else "Salin", fontWeight = FontWeight.Bold)
                                }
                                if (isWebUrl) {
                                    OutlinedButton(
                                        onClick = {
                                            runCatching {
                                                context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(value)))
                                            }
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, Color(0xFF059669))
                                    ) {
                                        Icon(Icons.Default.OpenInBrowser, contentDescription = null, tint = Color(0xFF047857), modifier = Modifier.size(17.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (isEn) "Open" else "Buka Link", color = Color(0xFF047857), fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = {
                                            LocalFieldUtilitiesHelper.sharePlainText(context, "QR Result", value)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp),
                                        shape = RoundedCornerShape(12.dp),
                                        border = BorderStroke(1.dp, Color(0xFF059669))
                                    ) {
                                        Icon(Icons.Default.Share, contentDescription = null, tint = Color(0xFF047857), modifier = Modifier.size(17.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (isEn) "Share" else "Bagikan", color = Color(0xFF047857), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        } else {
            saveResult?.let { out ->
                item {
                    ImageToolSuccessCard(
                        title = if (isEn) "QR Code Saved!" else "QR Code Tersimpan!",
                        summaryText = if (isEn) "Saved to Pictures/WaliAsuhCare" else "Berhasil disimpan ke Galeri",
                        savedLocationLabel = out.savedLocationLabel,
                        cacheImageFiles = out.cacheImageFiles,
                        shareTitle = qrCaption.ifBlank { "QR_Code" },
                        isEn = isEn,
                        cardTestTag = "card_qr_generate_success",
                        shareTestTag = "btn_qr_share_image",
                        onReset = {
                            saveResult = null
                            qrContent = ""
                            qrCaption = ""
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
                            value = qrContent,
                            onValueChange = { qrContent = it; genError = null },
                            minLines = 2,
                            maxLines = 4,
                            label = { Text(if (isEn) "Text, Link, or Contact Info" else "Teks, Tautan Web, atau Info Kontak") },
                            placeholder = { Text(if (isEn) "https://... or emergency contact note" else "Misal: https://... atau No. Darurat Asrama") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_qr_content")
                        )

                        OutlinedTextField(
                            value = qrCaption,
                            onValueChange = { qrCaption = it },
                            singleLine = true,
                            label = { Text(if (isEn) "Bottom Label (Optional)" else "Judul di Bawah QR (Opsional)") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_qr_caption")
                        )

                        qrBitmap?.let { bmp ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    bitmap = bmp.asImageBitmap(),
                                    contentDescription = if (isEn) "Generated QR Preview" else "Pratinjau QR Code",
                                    contentScale = ContentScale.Fit,
                                    modifier = Modifier
                                        .size(210.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                        .border(1.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(12.dp))
                                        .background(Color.White)
                                )
                            }
                        }

                        genError?.let { err ->
                            Text(err, color = Color(0xFFDC2626), fontSize = 12.sp)
                        }

                        Button(
                            onClick = {
                                scope.launch {
                                    isSavingQr = true
                                    genError = null
                                    LocalFieldUtilitiesHelper.saveQrBitmapToGallery(
                                        context = context,
                                        content = qrContent,
                                        caption = qrCaption,
                                        outputBaseName = qrCaption.ifBlank { "QR_WaliAsuh" },
                                        isEn = isEn
                                    ).onSuccess { out ->
                                        saveResult = out
                                        showMainThreadToast(context, out.savedLocationLabel)
                                    }.onFailure { err ->
                                        genError = err.message
                                    }
                                    isSavingQr = false
                                }
                            },
                            enabled = qrContent.isNotBlank() && !isSavingQr,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("btn_qr_save_gallery"),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White)
                        ) {
                            Icon(Icons.Default.QrCode2, contentDescription = null, modifier = Modifier.size(19.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isEn) "Save QR Image to Gallery" else "Simpan Gambar QR ke Galeri",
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
