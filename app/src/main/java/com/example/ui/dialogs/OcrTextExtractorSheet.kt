package com.example.ui.dialogs

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.ui.components.PopupHeaderPalettes
import com.example.util.LocalFieldUtilitiesHelper
import kotlinx.coroutines.launch

@Composable
fun OcrTextExtractorSheet(
    isEn: Boolean = false,
    initialText: String = "",
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val accent = Color(0xFF4338CA)

    var selectedUri by remember { mutableStateOf<Uri?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var extractedText by remember { mutableStateOf(initialText) }
    var hasProcessedOnce by remember { mutableStateOf(initialText.isNotEmpty()) }
    var isScanning by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    fun runOcr(uri: Uri) {
        selectedUri = uri
        errorMessage = null
        scope.launch {
            isScanning = true
            LocalFieldUtilitiesHelper.extractTextFromImageUri(context, uri, isEn)
                .onSuccess { text ->
                    extractedText = text
                    hasProcessedOnce = true
                    if (text.isBlank()) {
                        errorMessage = if (isEn) {
                            "No readable text detected in this photo. Try a sharper, well-lit image."
                        } else {
                            "Tidak ada teks terbaca pada foto ini. Pastikan tulisan jelas & cukup cahaya."
                        }
                    }
                }
                .onFailure { err ->
                    errorMessage = err.message ?: if (isEn) "Failed to read text." else "Gagal membaca teks dari foto."
                }
            isScanning = false
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) runOcr(uri)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) runOcr(uri)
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
                "Izin kamera ditolak. Anda tetap dapat memilih foto dari galeri."
            }
        }
    }

    PdfToolScaffoldDialog(
        title = if (isEn) "OCR Photo to Text" else "OCR Foto ke Teks",
        subtitle = if (isEn) "Copy Text from Documents • Offline Local" else "Salin Teks dari Foto/Surat • 100% Offline",
        icon = Icons.Default.DocumentScanner,
        palette = PopupHeaderPalettes.IndigoNavy,
        sheetTestTag = "sheet_ocr_text",
        closeTestTag = "btn_close_ocr_text",
        closeContentDescription = if (isEn) "Close OCR" else "Tutup OCR Foto ke Teks",
        isBusy = isScanning,
        onDismiss = onDismiss
    ) {
        item {
            PdfToolLocalOnlyBanner(
                isEn = isEn,
                accentColor = accent,
                bgColor = Color(0xFFEEF2FF),
                borderColor = Color(0xFFC7D2FE),
                descriptionId = "Pembacaan teks berjalan langsung offline di HP tanpa internet dan tanpa disimpan ke database.",
                descriptionEn = "Text recognition runs completely offline on this phone without internet or database storage.",
                testTag = "banner_ocr_local_only"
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
                        text = if (isEn) "1. Pick or Snap Document Photo" else "1. Foto Surat / Dokumen",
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
                            enabled = !isScanning,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_ocr_camera"),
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
                            enabled = !isScanning,
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_ocr_gallery"),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, accent)
                        ) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null, tint = accent, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEn) "Gallery" else "Galeri HP", color = accent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                        }
                    }

                    selectedUri?.let { uri ->
                        AsyncImage(
                            model = ImageRequest.Builder(context).data(uri).crossfade(true).build(),
                            contentDescription = if (isEn) "OCR photo preview" else "Foto yang dipindai",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                    }

                    if (isScanning) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = accent)
                            Text(
                                text = if (isEn) "Reading text from photo..." else "Membaca teks dari foto...",
                                fontSize = 12.sp,
                                color = accent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }

                    errorMessage?.let { err ->
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("text_ocr_error"),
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

        if (hasProcessedOnce || extractedText.isNotBlank()) {
            item {
                val wordsCount = extractedText.trim().split(Regex("\\s+")).count { it.isNotBlank() }
                val linesCount = extractedText.lines().count { it.isNotBlank() }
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
                                text = if (isEn) "2. Extracted Text (Editable)" else "2. Hasil Teks (Bisa Diedit)",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                            Text(
                                text = "$wordsCount ${if (isEn) "words" else "kata"} • $linesCount ${if (isEn) "lines" else "baris"}",
                                fontSize = 11.sp,
                                color = accent,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        OutlinedTextField(
                            value = extractedText,
                            onValueChange = { extractedText = it },
                            minLines = 5,
                            maxLines = 12,
                            label = { Text(if (isEn) "Recognized Text" else "Teks Hasil Pemindaian") },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_ocr_result")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    LocalFieldUtilitiesHelper.copyPlainTextToClipboard(
                                        context = context,
                                        label = "OCR Text",
                                        text = extractedText
                                    )
                                    showMainThreadToast(
                                        context,
                                        if (isEn) "Text copied to clipboard" else "Teks berhasil disalin!"
                                    )
                                },
                                enabled = extractedText.isNotBlank(),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_ocr_copy"),
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = accent, contentColor = Color.White)
                            ) {
                                Icon(Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEn) "Copy Text" else "Salin Teks", fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            }

                            OutlinedButton(
                                onClick = {
                                    LocalFieldUtilitiesHelper.sharePlainText(
                                        context = context,
                                        title = if (isEn) "Extracted Text" else "Teks Hasil OCR",
                                        text = extractedText
                                    )
                                },
                                enabled = extractedText.isNotBlank(),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_ocr_share"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, accent)
                            ) {
                                Icon(Icons.Default.Share, contentDescription = null, tint = accent, modifier = Modifier.size(17.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEn) "Share" else "Bagikan", color = accent, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(12.dp)) }
    }
}
