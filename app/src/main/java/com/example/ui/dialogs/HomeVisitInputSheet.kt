package com.example.ui.dialogs

import android.Manifest
import android.app.Activity
import android.app.DatePickerDialog
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.speech.RecognizerIntent
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PersonSearch
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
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
import com.example.data.model.HomeVisitReport
import com.example.data.model.HomeVisitSession
import com.example.data.model.JournalImageAttachment
import com.example.ui.components.ConfigureEdgeToEdgeDialogWindow
import com.example.ui.components.rememberEdgeToEdgeDialogSafeInsets
import com.example.ui.components.PopupGradientHeader
import com.example.ui.components.PopupHeaderPalettes
import com.example.util.i18n.LocalAppStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeVisitInputSheet(
    sessions: List<HomeVisitSession>,
    students: List<ChildStudent>,
    defaultOfficerName: String,
    isAdmin: Boolean,
    editingReport: HomeVisitReport? = null,
    onSaveReport: (
        existing: HomeVisitReport?,
        sessionId: Long,
        sessionTitle: String,
        studentId: Long,
        studentName: String,
        studentClass: String,
        studentAddress: String,
        parentName: String,
        visitDate: Long,
        officerName: String,
        reportText: String,
        photos: List<JournalImageAttachment>
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isEn = LocalAppStrings.current.isEnglish
    val scope = rememberCoroutineScope()

    val selectableSessions = remember(sessions, editingReport) {
        val actives = sessions.filter { it.isActive }
        val editing = editingReport?.let { rep -> sessions.firstOrNull { it.id == rep.sessionId } }
        when {
            editing != null && actives.none { it.id == editing.id } -> listOf(editing) + actives
            actives.isNotEmpty() -> actives
            else -> sessions
        }
    }

    var selectedSessionId by remember(editingReport, selectableSessions) {
        mutableLongStateOf(
            editingReport?.sessionId?.takeIf { it > 0L }
                ?: selectableSessions.firstOrNull()?.id
                ?: 0L
        )
    }
    val selectedSession = selectableSessions.firstOrNull { it.id == selectedSessionId }

    var selectedStudentId by remember(editingReport) { mutableLongStateOf(editingReport?.studentId ?: 0L) }
    var studentName by remember(editingReport) { mutableStateOf(editingReport?.studentName.orEmpty()) }
    var studentClass by remember(editingReport) { mutableStateOf(editingReport?.studentClass.orEmpty()) }
    var studentAddress by remember(editingReport) { mutableStateOf(editingReport?.studentAddress.orEmpty()) }
    var parentName by remember(editingReport) { mutableStateOf(editingReport?.parentName.orEmpty()) }
    var visitDate by remember(editingReport) { mutableLongStateOf(editingReport?.visitDate ?: System.currentTimeMillis()) }
    var officerName by remember(editingReport, defaultOfficerName) {
        mutableStateOf(editingReport?.officerName?.ifBlank { defaultOfficerName } ?: defaultOfficerName)
    }
    var reportText by remember(editingReport) { mutableStateOf(editingReport?.reportText.orEmpty()) }
    var photos by remember(editingReport) { mutableStateOf(editingReport?.photos.orEmpty()) }
    var isProcessingPhoto by remember { mutableStateOf(false) }

    var showStudentPicker by remember { mutableStateOf(false) }
    var sessionMenuExpanded by remember { mutableStateOf(false) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val voiceLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val spoken = result.data
                ?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
                ?.firstOrNull()
                ?.trim()
                .orEmpty()
            if (spoken.isNotBlank()) {
                reportText = if (reportText.isBlank()) spoken else "${reportText.trim()} $spoken"
            }
        }
    }

    val startVoiceInput: () -> Unit = {
        val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
            putExtra(RecognizerIntent.EXTRA_LANGUAGE, if (isEn) "en-US" else "id-ID")
            putExtra(RecognizerIntent.EXTRA_LANGUAGE_PREFERENCE, if (isEn) "en-US" else "id-ID")
            putExtra(
                RecognizerIntent.EXTRA_PROMPT,
                if (isEn) "Speak your home visit notes..." else "Ucapkan uraian laporan kunjungan..."
            )
            putExtra(RecognizerIntent.EXTRA_MAX_RESULTS, 1)
        }
        runCatching { voiceLauncher.launch(intent) }.onFailure {
            Toast.makeText(
                context,
                if (isEn) "Voice recognition is unavailable on this device." else "Fitur suara ke teks belum tersedia di perangkat ini.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val appendUris: (List<Uri>) -> Unit = { uris ->
        val roomLeft = (HomeVisitHelper.MAX_PHOTOS - photos.size).coerceAtLeast(0)
        if (roomLeft == 0) {
            Toast.makeText(
                context,
                if (isEn) "Maximum ${HomeVisitHelper.MAX_PHOTOS} photos allowed."
                else "Maksimal ${HomeVisitHelper.MAX_PHOTOS} foto dokumentasi.",
                Toast.LENGTH_SHORT
            ).show()
        } else {
            val toProcess = uris.take(roomLeft)
            scope.launch {
                isProcessingPhoto = true
                val added = withContext(Dispatchers.IO) {
                    toProcess.mapNotNull { uri -> HomeVisitHelper.saveUriAsCompressedPhoto(context, uri) }
                }
                if (added.isNotEmpty()) {
                    photos = (photos + added).take(HomeVisitHelper.MAX_PHOTOS)
                } else {
                    Toast.makeText(
                        context,
                        if (isEn) "Failed to load selected photo(s)." else "Gagal memproses foto yang dipilih.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
                isProcessingPhoto = false
            }
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(HomeVisitHelper.MAX_PHOTOS)
    ) { uris ->
        if (uris.isNotEmpty()) appendUris(uris)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        val uri = pendingCameraUri
        pendingCameraUri = null
        if (success && uri != null) {
            appendUris(listOf(uri))
        }
    }

    val launchCamera: () -> Unit = {
        runCatching {
            val tempDir = File(context.cacheDir, "reports").apply { mkdirs() }
            val tempFile = File(tempDir, "hv_cam_${System.currentTimeMillis()}.jpg")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.provider", tempFile)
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
        if (granted) launchCamera()
        else Toast.makeText(
            context,
            if (isEn) "Camera permission is required to take visit photos."
            else "Izin kamera diperlukan untuk mengambil foto kunjungan.",
            Toast.LENGTH_SHORT
        ).show()
    }

    val openDatePicker: () -> Unit = {
        val cal = Calendar.getInstance().apply { timeInMillis = visitDate }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                val picked = Calendar.getInstance().apply {
                    set(year, month, dayOfMonth, 9, 0, 0)
                    set(Calendar.MILLISECOND, 0)
                }
                visitDate = picked.timeInMillis
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    val canSubmit = studentName.isNotBlank() &&
        reportText.isNotBlank() &&
        photos.size in HomeVisitHelper.MIN_PHOTOS..HomeVisitHelper.MAX_PHOTOS &&
        !isProcessingPhoto

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        ConfigureEdgeToEdgeDialogWindow(lightStatusBars = false, adjustSoftInput = true)
        val safeInsets = rememberEdgeToEdgeDialogSafeInsets()
        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(
                        safeInsets.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.horizontalGradient(PopupHeaderPalettes.TealOcean.gradientColors))
                        .windowInsetsPadding(
                            safeInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                        )
                ) {
                    PopupGradientHeader(
                        title = if (editingReport != null) {
                            if (isEn) "Edit Home Visit" else "Edit Home Visit"
                        } else {
                            if (isEn) "Input Home Visit" else "Input Home Visit"
                        },
                        subtitle = if (isEn) "Independent Learning Supervision Report" else "Laporan Supervisi Pembelajaran Mandiri",
                        icon = Icons.Default.HomeWork,
                        palette = PopupHeaderPalettes.TealOcean,
                        onDismiss = onDismiss,
                        closeTestTag = "btn_close_hv_input_sheet",
                        showDragHandle = false
                    )
                }

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Session selector
                    if (selectableSessions.isNotEmpty()) {
                        Box(modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = Color(0xFFCCFBF1),
                                border = BorderStroke(1.dp, Color(0xFF5EEAD4)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 52.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { sessionMenuExpanded = true }
                                    .testTag("btn_hv_input_select_session")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isEn) "Visit Session" else "Sesi Home Visit",
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF115E59)
                                        )
                                        Text(
                                            text = selectedSession?.title
                                                ?: (if (isEn) "Select session" else "Pilih sesi"),
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F766E),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.Default.ArrowDropDown,
                                        contentDescription = null,
                                        tint = Color(0xFF0F766E)
                                    )
                                }
                            }
                            DropdownMenu(
                                expanded = sessionMenuExpanded,
                                onDismissRequest = { sessionMenuExpanded = false },
                                modifier = Modifier.widthIn(min = 260.dp, max = 340.dp)
                            ) {
                                selectableSessions.forEach { ses ->
                                    DropdownMenuItem(
                                        text = {
                                            Column {
                                                Text(
                                                    text = ses.title,
                                                    fontWeight = if (ses.id == selectedSessionId) FontWeight.Bold else FontWeight.Medium,
                                                    color = if (ses.id == selectedSessionId) Color(0xFF0F766E) else MaterialTheme.colorScheme.onSurface
                                                )
                                                Text(
                                                    text = HomeVisitHelper.formatShortDate(ses.sessionDate, isEn) +
                                                        if (ses.isActive) "" else " • Arsip",
                                                    fontSize = 11.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        },
                                        onClick = {
                                            selectedSessionId = ses.id
                                            sessionMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFEF3C7),
                            border = BorderStroke(1.dp, Color(0xFFFCD34D)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (isEn) {
                                        "No session created by Admin yet. You can still save this report as general visit."
                                    } else {
                                        "Belum ada sesi dari Admin. Laporan tetap bisa disimpan sebagai kunjungan umum."
                                    },
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF92400E)
                                )
                            }
                        }
                    }

                    // Pick student button
                    OutlinedButton(
                        onClick = { showStudentPicker = true },
                        shape = RoundedCornerShape(14.dp),
                        border = BorderStroke(1.2.dp, Color(0xFF0F766E)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_hv_pick_student")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PersonSearch,
                            contentDescription = null,
                            tint = Color(0xFF0F766E),
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (studentName.isBlank()) {
                                if (isEn) "Pick Student (Auto-Fill Form)" else "Pilih Siswa (Isi Otomatis)"
                            } else {
                                if (isEn) "Change Student: $studentName" else "Ganti Siswa: $studentName"
                            },
                            color = Color(0xFF0F766E),
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    // Fields matching official template
                    OutlinedTextField(
                        value = studentName,
                        onValueChange = { studentName = it },
                        label = { Text(if (isEn) "Student Name *" else "Nama Siswa *") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_hv_student_name")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = studentClass,
                            onValueChange = { studentClass = it },
                            label = { Text(if (isEn) "Class" else "Kelas") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(0.4f)
                                .testTag("input_hv_student_class")
                        )
                        OutlinedTextField(
                            value = parentName,
                            onValueChange = { parentName = it },
                            label = { Text(if (isEn) "Parent / Guardian" else "Nama Ortu/Wali") },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(0.6f)
                                .testTag("input_hv_parent_name")
                        )
                    }

                    OutlinedTextField(
                        value = studentAddress,
                        onValueChange = { studentAddress = it },
                        label = { Text(if (isEn) "Student Address" else "Alamat Siswa") },
                        maxLines = 2,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_hv_student_address")
                    )

                    // Date picker row
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(onClick = openDatePicker)
                            .testTag("btn_hv_pick_date")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = Color(0xFF0F766E)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isEn) "Day, Date" else "Hari, Tanggal",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = HomeVisitHelper.formatDayDate(visitDate, isEn),
                                    fontSize = 13.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = officerName,
                        onValueChange = { if (isAdmin) officerName = it },
                        readOnly = !isAdmin,
                        label = { Text(if (isEn) "Officer" else "Petugas") },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_hv_officer")
                    )

                    // Visit narrative + Voice-to-Text button
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isEn) "Visit Report *" else "Laporan Kunjungan *",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Surface(
                                onClick = startVoiceInput,
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFCCFBF1),
                                border = BorderStroke(1.dp, Color(0xFF5EEAD4)),
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("btn_hv_voice_to_text")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Mic,
                                        contentDescription = if (isEn) "Voice to text" else "Suara ke teks",
                                        tint = Color(0xFF0F766E),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isEn) "Voice Input" else "Dikte Suara",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F766E)
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = reportText,
                            onValueChange = { reportText = it },
                            placeholder = {
                                Text(
                                    if (isEn) "Write or dictate visit observations, independent learning progress, and parent notes..."
                                    else "Ketik atau gunakan Dikte Suara untuk mengisi hasil kunjungan, pembelajaran mandiri, dan catatan orang tua..."
                                )
                            },
                            minLines = 4,
                            maxLines = 8,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_hv_report_text")
                        )
                    }

                    // Documentation Photos (MANDATORY 2-4 photos)
                    val photoCountValid = photos.size in HomeVisitHelper.MIN_PHOTOS..HomeVisitHelper.MAX_PHOTOS
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = if (photoCountValid) Color(0xFFF0FDFA) else Color(0xFFFFFBEB)
                        ),
                        border = BorderStroke(
                            1.dp,
                            if (photoCountValid) Color(0xFF99F6E4) else Color(0xFFFCD34D)
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (isEn) "Visit Documentation Photos *" else "Dokumentasi Kunjungan *",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = if (photoCountValid) Color(0xFFDCFCE7) else Color(0xFFFEF3C7)
                                ) {
                                    Text(
                                        text = "${photos.size}/${HomeVisitHelper.MAX_PHOTOS} " +
                                            if (isEn) "(Min ${HomeVisitHelper.MIN_PHOTOS})" else "(Min ${HomeVisitHelper.MIN_PHOTOS})",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (photoCountValid) Color(0xFF15803D) else Color(0xFFB45309),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }

                            Text(
                                text = if (photoCountValid) {
                                    if (isEn) "Photo requirement met (${photos.size} photos attached)."
                                    else "Syarat foto terpenuhi (${photos.size} foto terlampir)."
                                } else {
                                    if (isEn) "Required: attach at least 2 photos (up to 4) before saving."
                                    else "Wajib melampirkan minimal 2 foto (maksimal 4 foto) sebelum menyimpan."
                                },
                                fontSize = 11.5.sp,
                                color = if (photoCountValid) Color(0xFF0F766E) else Color(0xFF92400E)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        if (photos.size >= HomeVisitHelper.MAX_PHOTOS) {
                                            Toast.makeText(
                                                context,
                                                if (isEn) "Max 4 photos reached." else "Maksimal 4 foto sudah tercapai.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            return@OutlinedButton
                                        }
                                        val granted = ContextCompat.checkSelfPermission(
                                            context,
                                            Manifest.permission.CAMERA
                                        ) == PackageManager.PERMISSION_GRANTED
                                        if (granted) launchCamera() else cameraPermLauncher.launch(Manifest.permission.CAMERA)
                                    },
                                    enabled = !isProcessingPhoto && photos.size < HomeVisitHelper.MAX_PHOTOS,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_hv_add_photo_camera")
                                ) {
                                    Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isEn) "Camera" else "Kamera", fontWeight = FontWeight.SemiBold)
                                }

                                OutlinedButton(
                                    onClick = {
                                        if (photos.size >= HomeVisitHelper.MAX_PHOTOS) {
                                            Toast.makeText(
                                                context,
                                                if (isEn) "Max 4 photos reached." else "Maksimal 4 foto sudah tercapai.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                            return@OutlinedButton
                                        }
                                        galleryLauncher.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                        )
                                    },
                                    enabled = !isProcessingPhoto && photos.size < HomeVisitHelper.MAX_PHOTOS,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_hv_add_photo_gallery")
                                ) {
                                    Icon(Icons.Default.PhotoLibrary, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(if (isEn) "Gallery" else "Galeri", fontWeight = FontWeight.SemiBold)
                                }
                            }

                            if (isProcessingPhoto) {
                                Text(
                                    text = if (isEn) "Compressing photo..." else "Memproses & mengompresi foto...",
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF0F766E)
                                )
                            }

                            if (photos.isNotEmpty()) {
                                val rows = photos.chunked(2)
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    rows.forEachIndexed { rowIdx, pair ->
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            pair.forEachIndexed { colIdx, att ->
                                                val globalIdx = rowIdx * 2 + colIdx
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .aspectRatio(4f / 3f)
                                                        .clip(RoundedCornerShape(12.dp))
                                                        .background(Color(0xFFE2E8F0))
                                                ) {
                                                    AsyncImage(
                                                        model = att.preferredDisplaySource(),
                                                        contentDescription = "Foto ${globalIdx + 1}",
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = Color.Black.copy(alpha = 0.55f),
                                                        modifier = Modifier
                                                            .align(Alignment.BottomStart)
                                                            .padding(6.dp)
                                                    ) {
                                                        Text(
                                                            text = "Foto ${globalIdx + 1}",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color.White,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .minimumInteractiveComponentSize()
                                                            .clickable {
                                                                photos = photos.filterNot { it.id == att.id }
                                                            }
                                                            .testTag("btn_hv_remove_photo_$globalIdx")
                                                    ) {
                                                        Surface(
                                                            shape = CircleShape,
                                                            color = Color(0xFFDC2626),
                                                            modifier = Modifier.size(24.dp)
                                                        ) {
                                                            Box(contentAlignment = Alignment.Center) {
                                                                Icon(
                                                                    imageVector = Icons.Default.Close,
                                                                    contentDescription = if (isEn) "Remove photo" else "Hapus foto",
                                                                    tint = Color.White,
                                                                    modifier = Modifier.size(14.dp)
                                                                )
                                                            }
                                                        }
                                                    }
                                                }
                                            }
                                            if (pair.size == 1) {
                                                Spacer(modifier = Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Action buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(0.38f)
                                .heightIn(min = 50.dp)
                                .testTag("btn_hv_input_cancel")
                        ) {
                            Text(if (isEn) "Cancel" else "Batal")
                        }
                        Button(
                            onClick = {
                                if (studentName.isBlank()) {
                                    Toast.makeText(
                                        context,
                                        if (isEn) "Please fill student name." else "Nama siswa wajib diisi.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    return@Button
                                }
                                if (reportText.isBlank()) {
                                    Toast.makeText(
                                        context,
                                        if (isEn) "Please fill visit report notes." else "Laporan kunjungan wajib diisi.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    return@Button
                                }
                                if (photos.size < HomeVisitHelper.MIN_PHOTOS) {
                                    Toast.makeText(
                                        context,
                                        if (isEn) "Minimum 2 documentation photos required."
                                        else "Wajib melampirkan minimal 2 foto dokumentasi.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    return@Button
                                }
                                onSaveReport(
                                    editingReport,
                                    selectedSession?.id ?: 0L,
                                    selectedSession?.title.orEmpty(),
                                    selectedStudentId,
                                    studentName.trim(),
                                    studentClass.trim(),
                                    studentAddress.trim(),
                                    parentName.trim(),
                                    visitDate,
                                    officerName.trim().ifBlank { defaultOfficerName },
                                    reportText.trim(),
                                    photos
                                )
                            },
                            enabled = canSubmit,
                            shape = RoundedCornerShape(14.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                            modifier = Modifier
                                .weight(0.62f)
                                .heightIn(min = 50.dp)
                                .testTag("btn_hv_input_save")
                        ) {
                            Text(
                                text = if (editingReport != null) {
                                    if (isEn) "Save Changes" else "Simpan Perubahan"
                                } else {
                                    if (isEn) "Save Report" else "Simpan Laporan"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))
                }
            }
        }
    }

    if (showStudentPicker) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        var query by remember { mutableStateOf("") }
        val filteredStudents = remember(students, query) {
            val q = query.trim().lowercase()
            students
                .filter {
                    q.isBlank() ||
                        it.name.lowercase().contains(q) ||
                        it.classGrade.lowercase().contains(q) ||
                        it.district.lowercase().contains(q)
                }
                .sortedBy { it.name.lowercase() }
        }
        ModalBottomSheet(
            onDismissRequest = { showStudentPicker = false },
            sheetState = sheetState,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isEn) "Select Student" else "Pilih Siswa",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    placeholder = { Text(if (isEn) "Search name, class, district..." else "Cari nama, kelas, kecamatan...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                ) {
                    items(filteredStudents, key = { it.id }) { st ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    selectedStudentId = st.id
                                    studentName = st.name
                                    studentClass = st.classGrade
                                    studentAddress = HomeVisitHelper.resolveFullAddress(st)
                                    parentName = HomeVisitHelper.resolveParentName(st)
                                    showStudentPicker = false
                                }
                                .padding(vertical = 10.dp, horizontal = 4.dp)
                        ) {
                            Text(st.name, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                            Text(
                                text = listOf(st.classGrade, st.district, HomeVisitHelper.resolveParentName(st))
                                    .filter { it.isNotBlank() }
                                    .joinToString(" • "),
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
            }
        }
    }
}
