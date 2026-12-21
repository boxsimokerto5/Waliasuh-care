package com.example.ui.dialogs

import android.Manifest
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
import com.example.data.model.ChildStudent
import com.example.data.model.HomeVisitHelper
import com.example.data.model.JournalImageAttachment
import com.example.data.model.StudentHomeProfile
import com.example.data.model.StudentHomeProfileHelper
import com.example.data.model.StudentParentPhoneItem
import com.example.ui.components.ConfigureEdgeToEdgeDialogWindow
import com.example.ui.components.rememberEdgeToEdgeDialogSafeInsets
import com.example.ui.components.PopupGradientHeader
import com.example.ui.components.PopupHeaderPalettes
import com.example.util.i18n.LocalAppStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@Composable
internal fun StudentParentPhonesSection(
    student: ChildStudent,
    homeProfile: StudentHomeProfile?,
    canEdit: Boolean,
    onSaveProfile: ((StudentHomeProfile) -> Unit)?
) {
    val context = LocalContext.current
    val isEn = LocalAppStrings.current.isEnglish
    val phones = remember(student, homeProfile) {
        StudentHomeProfileHelper.mergedPhones(student, homeProfile)
    }
    var showEditPhones by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = if (isEn) "Parent Phone / WhatsApp (${phones.size}/${StudentHomeProfileHelper.MAX_PHONES})"
                else "No. HP Orang Tua (${phones.size}/${StudentHomeProfileHelper.MAX_PHONES})",
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (canEdit && onSaveProfile != null) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primary.copy(alpha = 0.1f),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { showEditPhones = true }
                        .testTag("btn_edit_student_parent_phones")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = if (phones.size < StudentHomeProfileHelper.MAX_PHONES) Icons.Default.Add else Icons.Default.Edit,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(12.dp)
                        )
                        Text(
                            text = if (phones.isEmpty()) {
                                if (isEn) "Add" else "Tambah"
                            } else {
                                if (isEn) "Edit" else "Kelola"
                            },
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
        }

        if (phones.isEmpty()) {
            Text(
                text = if (isEn) "No phone number recorded yet." else "-",
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 2.dp)
            )
        } else {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                phones.forEachIndexed { idx, item ->
                    val waDigits = StudentHomeProfileHelper.normalizeWhatsAppDigits(item.phone)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 8.dp, end = 4.dp, top = 2.dp, bottom = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = Color(0xFFE0E7FF)
                            ) {
                                Text(
                                    text = item.label.ifBlank { StudentHomeProfileHelper.DEFAULT_PHONE_LABELS.getOrElse(idx) { "HP" } },
                                    fontSize = 9.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF3730A3),
                                    maxLines = 1,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                            Text(
                                text = item.phone,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable {
                                        copyPlainText(context, "No. HP ${item.label}", item.phone, isEn)
                                    }
                                    .testTag("btn_student_copy_phone_$idx")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = if (isEn) "Copy phone" else "Salin nomor",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            if (waDigits.length >= 9) {
                                Surface(
                                    onClick = {
                                        runCatching {
                                            context.startActivity(
                                                Intent(Intent.ACTION_VIEW, Uri.parse("https://api.whatsapp.com/send?phone=$waDigits"))
                                            )
                                        }.onFailure {
                                            Toast.makeText(
                                                context,
                                                if (isEn) "Cannot open WhatsApp" else "Tidak dapat membuka WhatsApp",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    },
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFDCFCE7),
                                    border = BorderStroke(1.dp, Color(0xFF86EFAC)),
                                    modifier = Modifier
                                        .minimumInteractiveComponentSize()
                                        .testTag("btn_student_open_wa_$idx")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.Chat,
                                            contentDescription = if (isEn) "Chat on WhatsApp" else "Hubungi via WhatsApp",
                                            tint = Color(0xFF15803D),
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = "WA",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF15803D)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditPhones && onSaveProfile != null) {
        EditStudentParentPhonesSheet(
            studentName = student.name,
            initialPhones = phones,
            onSave = { updatedPhones ->
                val base = homeProfile ?: StudentHomeProfile(
                    studentId = student.id,
                    schoolId = student.schoolId.ifBlank { "SRT1-KDR" }
                )
                onSaveProfile(
                    base.copy(
                        studentId = student.id,
                        phones = updatedPhones.take(StudentHomeProfileHelper.MAX_PHONES),
                        updatedAt = System.currentTimeMillis()
                    )
                )
                showEditPhones = false
            },
            onDismiss = { showEditPhones = false }
        )
    }
}

@Composable
internal fun StudentHomeLocationCard(
    student: ChildStudent,
    homeProfile: StudentHomeProfile?,
    canEdit: Boolean,
    onSaveProfile: ((StudentHomeProfile) -> Unit)?
) {
    val context = LocalContext.current
    val isEn = LocalAppStrings.current.isEnglish
    val scope = rememberCoroutineScope()

    val mapLink = homeProfile?.mapLink.orEmpty().trim()
    val photos = homeProfile?.homePhotos.orEmpty().take(StudentHomeProfileHelper.MAX_HOME_PHOTOS)

    var showEditMapDialog by remember { mutableStateOf(false) }
    var showPhotoSourceSlot by remember { mutableStateOf<Int?>(null) }
    var fullscreenPhotoIndex by remember { mutableStateOf<Int?>(null) }
    var pendingCameraSlot by remember { mutableStateOf<Int?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }
    var isProcessingPhoto by remember { mutableStateOf(false) }

    val saveUpdatedPhotos: (List<JournalImageAttachment>) -> Unit = { newPhotos ->
        if (onSaveProfile != null) {
            val base = homeProfile ?: StudentHomeProfile(
                studentId = student.id,
                schoolId = student.schoolId.ifBlank { "SRT1-KDR" },
                phones = StudentHomeProfileHelper.mergedPhones(student, null)
            )
            onSaveProfile(
                base.copy(
                    studentId = student.id,
                    homePhotos = newPhotos.take(StudentHomeProfileHelper.MAX_HOME_PHOTOS),
                    updatedAt = System.currentTimeMillis()
                )
            )
        }
    }

    val applyPhotoUri: (Uri, Int?) -> Unit = { uri, targetSlot ->
        scope.launch {
            isProcessingPhoto = true
            val att = withContext(Dispatchers.IO) {
                HomeVisitHelper.saveUriAsCompressedPhoto(context, uri)
            }
            isProcessingPhoto = false
            if (att != null) {
                val mutable = photos.toMutableList()
                if (targetSlot != null && targetSlot < mutable.size) {
                    mutable[targetSlot] = att
                } else if (mutable.size < StudentHomeProfileHelper.MAX_HOME_PHOTOS) {
                    mutable.add(att)
                }
                saveUpdatedPhotos(mutable)
            } else {
                Toast.makeText(
                    context,
                    if (isEn) "Failed to process selected photo." else "Gagal memproses foto yang dipilih.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        val slot = pendingCameraSlot
        pendingCameraSlot = null
        if (uri != null) applyPhotoUri(uri, slot)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        val slot = pendingCameraSlot
        pendingCameraUri = null
        pendingCameraSlot = null
        if (success && uri != null) applyPhotoUri(uri, slot)
    }

    val launchCamera: (Int) -> Unit = { slot ->
        runCatching {
            val tempDir = File(context.cacheDir, "reports").apply { mkdirs() }
            val tempFile = File(tempDir, "home_photo_${student.id}_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", tempFile)
            pendingCameraSlot = slot
            pendingCameraUri = uri
            cameraLauncher.launch(uri)
        }.onFailure {
            Toast.makeText(
                context,
                if (isEn) "Cannot open camera." else "Tidak dapat membuka kamera.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val cameraPermLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        val slot = pendingCameraSlot ?: photos.size
        if (granted) launchCamera(slot)
        else Toast.makeText(
            context,
            if (isEn) "Camera permission is required." else "Izin kamera diperlukan untuk mengambil foto rumah.",
            Toast.LENGTH_SHORT
        ).show()
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Home,
                        contentDescription = null,
                        tint = Color(0xFF0F766E),
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = if (isEn) "Home & Location" else "Rumah & Lokasi",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F766E)
                    )
                }
                if (canEdit && onSaveProfile != null) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFCCFBF1),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { showEditMapDialog = true }
                            .testTag("btn_edit_student_home_map")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = null, tint = Color(0xFF0F766E), modifier = Modifier.size(12.dp))
                            Text(
                                text = if (mapLink.isBlank()) (if (isEn) "Add Link" else "Isi Link") else (if (isEn) "Edit" else "Edit"),
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F766E)
                            )
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

            // Map Link Row + Copy + Open Map buttons
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = if (isEn) "Location Map Link" else "Link Lokasi (Google Maps)",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (mapLink.isNotBlank()) Color(0xFFF0FDFA) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                    border = BorderStroke(
                        1.dp,
                        if (mapLink.isNotBlank()) Color(0xFF99F6E4) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 10.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocationOn,
                            contentDescription = null,
                            tint = if (mapLink.isNotBlank()) Color(0xFF0F766E) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = mapLink.ifBlank {
                                if (isEn) "No map link added yet" else "Belum ada link lokasi rumah"
                            },
                            fontSize = 11.5.sp,
                            fontWeight = if (mapLink.isNotBlank()) FontWeight.SemiBold else FontWeight.Normal,
                            color = if (mapLink.isNotBlank()) Color(0xFF0F766E) else MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        if (mapLink.isNotBlank()) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable {
                                        copyPlainText(context, if (isEn) "Map link" else "Link lokasi", mapLink, isEn)
                                    }
                                    .testTag("btn_student_home_copy_map")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ContentCopy,
                                    contentDescription = if (isEn) "Copy link" else "Salin link",
                                    tint = Color(0xFF0F766E),
                                    modifier = Modifier.size(15.dp)
                                )
                            }
                            Surface(
                                onClick = {
                                    val uri = StudentHomeProfileHelper.buildMapsUri(mapLink)
                                    if (uri != null) {
                                        runCatching {
                                            context.startActivity(Intent(Intent.ACTION_VIEW, uri))
                                        }.onFailure {
                                            Toast.makeText(
                                                context,
                                                if (isEn) "Cannot open Maps app." else "Tidak dapat membuka aplikasi peta.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    } else {
                                        Toast.makeText(
                                            context,
                                            if (isEn) "Invalid map link format." else "Format link lokasi tidak valid.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF0F766E),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_student_home_open_map")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Filled.OpenInNew,
                                        contentDescription = if (isEn) "Open map" else "Buka peta",
                                        tint = Color.White,
                                        modifier = Modifier.size(12.dp)
                                    )
                                    Text(
                                        text = if (isEn) "Open" else "Buka",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3 compact side-by-side home photos
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = if (isEn) "House Photos (${photos.size}/${StudentHomeProfileHelper.MAX_HOME_PHOTOS})"
                        else "Foto Rumah (${photos.size}/${StudentHomeProfileHelper.MAX_HOME_PHOTOS})",
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isProcessingPhoto) {
                        Text(
                            text = if (isEn) "Processing..." else "Memproses foto...",
                            fontSize = 10.5.sp,
                            color = Color(0xFF0F766E),
                            fontWeight = FontWeight.SemiBold
                        )
                    } else if (photos.isNotEmpty()) {
                        Text(
                            text = if (isEn) "Tap photo to zoom" else "Ketuk foto untuk zoom",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    for (slot in 0 until StudentHomeProfileHelper.MAX_HOME_PHOTOS) {
                        val att = photos.getOrNull(slot)
                        if (att != null) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFE2E8F0))
                                    .clickable { fullscreenPhotoIndex = slot }
                                    .testTag("img_student_home_photo_$slot")
                            ) {
                                AsyncImage(
                                    model = att.preferredDisplaySource(),
                                    contentDescription = if (isEn) "House photo ${slot + 1}" else "Foto rumah ${slot + 1}",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                Surface(
                                    shape = RoundedCornerShape(5.dp),
                                    color = Color.Black.copy(alpha = 0.55f),
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(4.dp)
                                ) {
                                    Text(
                                        text = "${slot + 1}",
                                        fontSize = 9.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            }
                        } else {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable(enabled = canEdit && onSaveProfile != null && !isProcessingPhoto) {
                                        showPhotoSourceSlot = slot
                                    }
                                    .testTag("slot_student_home_photo_empty_$slot")
                            ) {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.Center,
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AddAPhoto,
                                        contentDescription = if (isEn) "Add house photo" else "Tambah foto rumah",
                                        tint = if (canEdit && onSaveProfile != null) Color(0xFF0F766E) else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(modifier = Modifier.height(3.dp))
                                    Text(
                                        text = if (canEdit && onSaveProfile != null) {
                                            if (isEn) "Photo ${slot + 1}" else "Foto ${slot + 1}"
                                        } else "-",
                                        fontSize = 10.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditMapDialog && onSaveProfile != null) {
        var inputLink by remember(mapLink) { mutableStateOf(mapLink) }
        AlertDialog(
            onDismissRequest = { showEditMapDialog = false },
            title = { Text(if (isEn) "Home Map Link" else "Link Lokasi Rumah") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isEn) "Paste a Google Maps link or coordinates (lat, lng)."
                        else "Tempel link Google Maps (maps.app.goo.gl / google.com/maps) atau koordinat lokasi.",
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = inputLink,
                        onValueChange = { inputLink = it },
                        placeholder = { Text("https://maps.app.goo.gl/...") },
                        maxLines = 3,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_student_home_map_link")
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val base = homeProfile ?: StudentHomeProfile(
                            studentId = student.id,
                            schoolId = student.schoolId.ifBlank { "SRT1-KDR" },
                            phones = StudentHomeProfileHelper.mergedPhones(student, null)
                        )
                        onSaveProfile(
                            base.copy(
                                studentId = student.id,
                                mapLink = inputLink.trim(),
                                updatedAt = System.currentTimeMillis()
                            )
                        )
                        showEditMapDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E))
                ) {
                    Text(if (isEn) "Save" else "Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showEditMapDialog = false }) {
                    Text(if (isEn) "Cancel" else "Batal")
                }
            }
        )
    }

    val srcSlot = showPhotoSourceSlot
    if (srcSlot != null) {
        AlertDialog(
            onDismissRequest = { showPhotoSourceSlot = null },
            title = { Text(if (isEn) "House Photo ${srcSlot + 1}" else "Pilih Foto Rumah ${srcSlot + 1}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = {
                            showPhotoSourceSlot = null
                            val granted = ContextCompat.checkSelfPermission(
                                context,
                                Manifest.permission.CAMERA
                            ) == PackageManager.PERMISSION_GRANTED
                            if (granted) launchCamera(srcSlot) else {
                                pendingCameraSlot = srcSlot
                                cameraPermLauncher.launch(Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isEn) "Take Photo (Camera)" else "Ambil dari Kamera")
                    }
                    OutlinedButton(
                        onClick = {
                            showPhotoSourceSlot = null
                            pendingCameraSlot = srcSlot
                            galleryLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (isEn) "Pick from Gallery" else "Pilih dari Galeri")
                    }
                }
            },
            confirmButton = {},
            dismissButton = {
                TextButton(onClick = { showPhotoSourceSlot = null }) {
                    Text(if (isEn) "Cancel" else "Batal")
                }
            }
        )
    }

    val viewerIdx = fullscreenPhotoIndex
    if (viewerIdx != null && photos.isNotEmpty()) {
        val safeIdx = viewerIdx.coerceIn(0, photos.lastIndex)
        HomePhotoFullscreenZoomDialog(
            photos = photos,
            initialIndex = safeIdx,
            canEdit = canEdit && onSaveProfile != null,
            isEn = isEn,
            onReplacePhoto = { idx ->
                fullscreenPhotoIndex = null
                showPhotoSourceSlot = idx
            },
            onDeletePhoto = { idx ->
                val remaining = photos.toMutableList().apply { removeAt(idx) }
                saveUpdatedPhotos(remaining)
                fullscreenPhotoIndex = null
            },
            onDismiss = { fullscreenPhotoIndex = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun EditStudentParentPhonesSheet(
    studentName: String,
    initialPhones: List<StudentParentPhoneItem>,
    onSave: (List<StudentParentPhoneItem>) -> Unit,
    onDismiss: () -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    var rows by remember(initialPhones) {
        mutableStateOf(
            if (initialPhones.isEmpty()) {
                listOf(StudentParentPhoneItem(label = "Utama", phone = ""))
            } else {
                initialPhones.take(StudentHomeProfileHelper.MAX_PHONES)
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        dragHandle = null,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                    .background(Brush.horizontalGradient(PopupHeaderPalettes.TealOcean.gradientColors))
            ) {
                PopupGradientHeader(
                    title = if (isEn) "Parent Phone Numbers" else "No. HP Orang Tua / Wali",
                    subtitle = studentName,
                    icon = Icons.AutoMirrored.Filled.Chat,
                    palette = PopupHeaderPalettes.TealOcean,
                    onDismiss = onDismiss,
                    closeTestTag = "btn_close_edit_phones_sheet",
                    showDragHandle = true
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isEn) "Add up to 4 parent/guardian phone numbers."
                    else "Simpan hingga 4 nomor HP orang tua/wali. Nomor akan sinkron otomatis ke semua perangkat.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                rows.forEachIndexed { idx, item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        OutlinedTextField(
                            value = item.label,
                            onValueChange = { next ->
                                rows = rows.toMutableList().apply { this[idx] = item.copy(label = next) }
                            },
                            label = { Text(if (isEn) "Label" else "Label") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(0.34f)
                        )
                        OutlinedTextField(
                            value = item.phone,
                            onValueChange = { next ->
                                rows = rows.toMutableList().apply { this[idx] = item.copy(phone = next) }
                            },
                            label = { Text(if (isEn) "Phone ${idx + 1}" else "No. HP ${idx + 1}") },
                            placeholder = { Text("08...") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.weight(0.66f)
                        )
                        if (rows.size > 1) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .clip(CircleShape)
                                    .clickable {
                                        rows = rows.toMutableList().apply { removeAt(idx) }
                                    }
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = if (isEn) "Remove" else "Hapus",
                                    tint = Color(0xFFDC2626),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                if (rows.size < StudentHomeProfileHelper.MAX_PHONES) {
                    OutlinedButton(
                        onClick = {
                            val nextLabel = StudentHomeProfileHelper.DEFAULT_PHONE_LABELS
                                .getOrElse(rows.size) { "HP ${rows.size + 1}" }
                            rows = rows + StudentParentPhoneItem(label = nextLabel, phone = "")
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_add_phone_slot")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isEn) "Add Another Number" else "Tambah Nomor HP (${rows.size}/${StudentHomeProfileHelper.MAX_PHONES})")
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.weight(0.38f).heightIn(min = 48.dp)
                    ) {
                        Text(if (isEn) "Cancel" else "Batal")
                    }
                    Button(
                        onClick = {
                            onSave(rows.filter { it.phone.isNotBlank() })
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                        modifier = Modifier
                            .weight(0.62f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_save_student_phones")
                    ) {
                        Text(if (isEn) "Save Numbers" else "Simpan Nomor", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
private fun HomePhotoFullscreenZoomDialog(
    photos: List<JournalImageAttachment>,
    initialIndex: Int,
    canEdit: Boolean,
    isEn: Boolean,
    onReplacePhoto: (Int) -> Unit,
    onDeletePhoto: (Int) -> Unit,
    onDismiss: () -> Unit
) {
    var currentIndex by remember(initialIndex) { mutableIntStateOf(initialIndex.coerceIn(0, photos.lastIndex)) }
    var scale by remember(currentIndex) { mutableFloatStateOf(1f) }
    var offset by remember(currentIndex) { mutableStateOf(Offset.Zero) }
    var confirmDelete by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        ConfigureEdgeToEdgeDialogWindow(lightStatusBars = false, adjustSoftInput = false)
        val safeInsets = rememberEdgeToEdgeDialogSafeInsets()
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black)
        ) {
            val activePhoto = photos[currentIndex.coerceIn(0, photos.lastIndex)]
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(currentIndex) {
                        detectTapGestures(
                            onDoubleTap = {
                                if (scale > 1.2f) {
                                    scale = 1f
                                    offset = Offset.Zero
                                } else {
                                    scale = 2.5f
                                }
                            }
                        )
                    }
                    .pointerInput(currentIndex) {
                        detectTransformGestures { _, pan, zoom, _ ->
                            val newScale = (scale * zoom).coerceIn(1f, 5f)
                            scale = newScale
                            offset = if (newScale > 1.02f) {
                                val maxX = (size.width * (newScale - 1f)) / 2f
                                val maxY = (size.height * (newScale - 1f)) / 2f
                                Offset(
                                    x = (offset.x + pan.x).coerceIn(-maxX, maxX),
                                    y = (offset.y + pan.y).coerceIn(-maxY, maxY)
                                )
                            } else {
                                Offset.Zero
                            }
                        }
                    }
            ) {
                AsyncImage(
                    model = activePhoto.preferredDisplaySource(),
                    contentDescription = if (isEn) "Zoomable house photo" else "Foto rumah layar penuh",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                        }
                        .testTag("img_home_photo_fullscreen_zoom")
                )
            }

            // Top overlay bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        safeInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp)
                    .align(Alignment.TopCenter),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(shape = RoundedCornerShape(999.dp), color = Color.Black.copy(alpha = 0.6f)) {
                    Text(
                        text = if (isEn) "Photo ${currentIndex + 1} / ${photos.size}" else "Foto ${currentIndex + 1} / ${photos.size}",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    if (canEdit) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.6f),
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .clickable { onReplacePhoto(currentIndex) }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Edit, contentDescription = if (isEn) "Replace photo" else "Ganti foto", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = Color(0xFFDC2626).copy(alpha = 0.85f),
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .clickable { confirmDelete = true }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Default.Delete, contentDescription = if (isEn) "Delete photo" else "Hapus foto", tint = Color.White, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.6f),
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .clickable(onClick = onDismiss)
                            .testTag("btn_close_home_photo_fullscreen")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Close, contentDescription = if (isEn) "Close" else "Tutup", tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                    }
                }
            }

            // Bottom controls (Prev / Next / Reset Zoom / Hint)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        safeInsets.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                    )
                    .padding(bottom = 18.dp, start = 16.dp, end = 16.dp)
                    .align(Alignment.BottomCenter),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (photos.size > 1) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.65f),
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .clickable {
                                    currentIndex = if (currentIndex == 0) photos.lastIndex else currentIndex - 1
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Sebelumnya", tint = Color.White)
                            }
                        }
                    }
                    if (scale > 1.05f) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color.White.copy(alpha = 0.9f),
                            modifier = Modifier
                                .heightIn(min = 40.dp)
                                .clip(RoundedCornerShape(999.dp))
                                .clickable {
                                    scale = 1f
                                    offset = Offset.Zero
                                }
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = null, tint = Color.Black, modifier = Modifier.size(16.dp))
                                Text(
                                    text = "${(scale * 100).toInt()}% • Reset",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.Black
                                )
                            }
                        }
                    }
                    if (photos.size > 1) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.65f),
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .clickable {
                                    currentIndex = if (currentIndex == photos.lastIndex) 0 else currentIndex + 1
                                }
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Berikutnya", tint = Color.White)
                            }
                        }
                    }
                }
                Text(
                    text = if (isEn) "Pinch with 2 fingers or double-tap to zoom"
                    else "Cubit 2 jari atau ketuk 2x untuk zoom",
                    color = Color.White.copy(alpha = 0.8f),
                    fontSize = 11.5.sp
                )
            }
        }
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(if (isEn) "Delete Photo?" else "Hapus Foto Rumah?") },
            text = { Text(if (isEn) "Remove photo ${currentIndex + 1}?" else "Hapus foto rumah ${currentIndex + 1}?") },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDelete = false
                        onDeletePhoto(currentIndex)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text(if (isEn) "Delete" else "Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { confirmDelete = false }) {
                    Text(if (isEn) "Cancel" else "Batal")
                }
            }
        )
    }
}

private fun copyPlainText(context: Context, label: String, text: String, isEn: Boolean) {
    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
    cm.setPrimaryClip(ClipData.newPlainText(label, text))
    Toast.makeText(
        context,
        if (isEn) "$label copied" else "$label disalin",
        Toast.LENGTH_SHORT
    ).show()
}
