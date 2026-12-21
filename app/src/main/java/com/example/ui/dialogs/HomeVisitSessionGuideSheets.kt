package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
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
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.model.HomeVisitHelper
import com.example.data.model.HomeVisitReport
import com.example.data.model.HomeVisitSession
import com.example.ui.components.ConfigureEdgeToEdgeDialogWindow
import com.example.ui.components.rememberEdgeToEdgeDialogSafeInsets
import com.example.ui.components.PopupGradientHeader
import com.example.ui.components.PopupHeaderPalettes
import com.example.util.i18n.LocalAppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateHomeVisitSessionSheet(
    onConfirm: (title: String, description: String, isActive: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var isActive by remember { mutableStateOf(true) }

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
                    title = if (isEn) "Create Home Visit Session" else "Buat Sesi Home Visit",
                    subtitle = if (isEn) "Group supervision reports by period or wave" else "Kelompokkan laporan kunjungan per periode / gelombang",
                    icon = Icons.Default.EventNote,
                    palette = PopupHeaderPalettes.TealOcean,
                    onDismiss = onDismiss,
                    closeTestTag = "btn_close_create_hv_session",
                    showDragHandle = true
                )
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isEn) "Session Title *" else "Nama Sesi *") },
                    placeholder = { Text(if (isEn) "e.g. Semester 1 Visit Wave 1" else "Contoh: Home Visit Gelombang 1 Des 2026") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_hv_session_title")
                )
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(if (isEn) "Notes (Optional)" else "Keterangan (Opsional)") },
                    maxLines = 3,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF0FDFA),
                    border = BorderStroke(1.dp, Color(0xFF99F6E4))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEn) "Activate immediately" else "Aktifkan sesi sekarang",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF0F766E)
                            )
                            Text(
                                text = if (isEn) "Visible in the Input Home Visit session picker"
                                else "Langsung muncul di pilihan sesi saat input",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = isActive,
                            onCheckedChange = { isActive = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF0F766E))
                        )
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(0.4f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text(if (isEn) "Cancel" else "Batal")
                    }
                    Button(
                        onClick = { onConfirm(title.trim(), description.trim(), isActive) },
                        enabled = title.isNotBlank(),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                        modifier = Modifier
                            .weight(0.6f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_save_hv_session")
                    ) {
                        Text(if (isEn) "Save Session" else "Simpan Sesi", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}

@Composable
fun HomeVisitSessionsManagerSheet(
    sessions: List<HomeVisitSession>,
    reports: List<HomeVisitReport>,
    onCreateClick: () -> Unit,
    onToggleActive: (HomeVisitSession, Boolean) -> Unit,
    onDeleteSession: (HomeVisitSession) -> Unit,
    onDismiss: () -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    var pendingDelete by remember { mutableStateOf<HomeVisitSession?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        ConfigureEdgeToEdgeDialogWindow(lightStatusBars = false, adjustSoftInput = true)
        val safeInsets = rememberEdgeToEdgeDialogSafeInsets()
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(modifier = Modifier.fillMaxSize()) {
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
                            .background(Brush.horizontalGradient(PopupHeaderPalettes.SkyCyan.gradientColors))
                            .windowInsetsPadding(
                                safeInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                            )
                    ) {
                        PopupGradientHeader(
                            title = if (isEn) "Home Visit Sessions" else "Kelola Sesi Home Visit",
                            subtitle = if (isEn) "Create, activate, or close sessions" else "Buat, aktifkan, atau tutup sesi kunjungan",
                            icon = Icons.Default.EventNote,
                            palette = PopupHeaderPalettes.SkyCyan,
                            onDismiss = onDismiss,
                            closeTestTag = "btn_close_hv_sessions_sheet",
                            showDragHandle = false
                        )
                    }

                    if (sessions.isEmpty()) {
                        Box(modifier = Modifier.weight(1f).fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                            Text(
                                text = if (isEn) "No sessions yet. Tap + below to create one."
                                else "Belum ada sesi. Tekan tombol + di kanan bawah untuk membuat sesi.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier.weight(1f).fillMaxWidth(),
                            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 92.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(sessions, key = { it.id }) { ses ->
                                val reportCount = reports.count { it.sessionId == ses.id }
                                Card(
                                    shape = RoundedCornerShape(14.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(
                                        1.dp,
                                        if (ses.isActive) Color(0xFF99F6E4) else Color(0xFFCBD5E1)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth().padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(ses.title, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                                            Text(
                                                text = "${HomeVisitHelper.formatShortDate(ses.sessionDate, isEn)} • $reportCount ${if (isEn) "reports" else "laporan"}",
                                                fontSize = 11.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            if (ses.description.isNotBlank()) {
                                                Text(ses.description, fontSize = 11.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2)
                                            }
                                        }
                                        Switch(
                                            checked = ses.isActive,
                                            onCheckedChange = { onToggleActive(ses, it) },
                                            colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF0F766E))
                                        )
                                        OutlinedButton(
                                            onClick = { pendingDelete = ses },
                                            contentPadding = PaddingValues(horizontal = 8.dp),
                                            border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                                            modifier = Modifier.heightIn(min = 40.dp)
                                        ) {
                                            Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                FloatingActionButton(
                    onClick = onCreateClick,
                    shape = CircleShape,
                    containerColor = Color(0xFF0F766E),
                    contentColor = Color.White,
                    elevation = FloatingActionButtonDefaults.elevation(defaultElevation = 6.dp),
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .windowInsetsPadding(
                            safeInsets.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                        )
                        .padding(end = 20.dp, bottom = 20.dp)
                        .testTag("fab_hv_sessions_create")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(26.dp))
                }
            }
        }
    }

    val del = pendingDelete
    if (del != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(if (isEn) "Delete Session?" else "Hapus Sesi?") },
            text = { Text(if (isEn) "Delete session \"${del.title}\"? Existing reports stay intact." else "Hapus sesi \"${del.title}\"? Laporan yang sudah ada tetap aman.") },
            confirmButton = {
                Button(
                    onClick = {
                        pendingDelete = null
                        onDeleteSession(del)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) { Text(if (isEn) "Delete" else "Hapus") }
            },
            dismissButton = { TextButton(onClick = { pendingDelete = null }) { Text(if (isEn) "Cancel" else "Batal") } }
        )
    }
}

@Composable
fun HomeVisitDetailSheet(
    report: HomeVisitReport,
    canEdit: Boolean,
    canDelete: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onExportPdf: () -> Unit,
    onDismiss: () -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    var zoomedPhotoUrl by remember { mutableStateOf<String?>(null) }
    var confirmDelete by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        ConfigureEdgeToEdgeDialogWindow(lightStatusBars = false, adjustSoftInput = true)
        val safeInsets = rememberEdgeToEdgeDialogSafeInsets()
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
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
                        title = if (isEn) "Home Visit Report" else "Detail Home Visit",
                        subtitle = report.studentName,
                        icon = Icons.Default.HomeWork,
                        palette = PopupHeaderPalettes.TealOcean,
                        onDismiss = onDismiss,
                        closeTestTag = "btn_close_hv_detail",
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
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "LAPORAN SUPERVISI PEMBELAJARAN MANDIRI",
                                fontWeight = FontWeight.ExtraBold,
                                fontSize = 12.sp,
                                color = Color(0xFF0F766E)
                            )
                            HorizontalDivider()
                            HvDetailLine("Nama Siswa", report.studentName)
                            HvDetailLine("Kelas", report.studentClass.ifBlank { "-" })
                            HvDetailLine("Alamat Siswa", report.studentAddress.ifBlank { "-" })
                            HvDetailLine("Nama Ortu/Wali", report.parentName.ifBlank { "-" })
                            HvDetailLine("Hari, Tanggal", HomeVisitHelper.formatDayDate(report.visitDate, isEn))
                            HvDetailLine("Petugas", report.officerName)
                            if (report.sessionTitle.isNotBlank()) {
                                HvDetailLine("Sesi", report.sessionTitle)
                            }
                        }
                    }

                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (isEn) "Visit Report" else "Laporan Kunjungan",
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                color = Color(0xFF0F766E)
                            )
                            Text(
                                text = report.reportText.ifBlank { "-" },
                                fontSize = 13.5.sp,
                                lineHeight = 20.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    if (report.photos.isNotEmpty()) {
                        Text(
                            text = if (isEn) "Documentation Photos (${report.photos.size})" else "Dokumentasi Kunjungan (${report.photos.size} foto)",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp
                        )
                        val rows = report.photos.mapIndexed { idx, att -> idx to att }.chunked(2)
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            rows.forEach { rowItems ->
                                if (rowItems.size == 1) {
                                    val (_, att) = rowItems[0]
                                    val src = att.preferredDisplaySource()
                                    var aspect by remember(src) { mutableFloatStateOf(4f / 3f) }
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        AsyncImage(
                                            model = src,
                                            contentDescription = "Foto kunjungan",
                                            contentScale = ContentScale.Fit,
                                            onSuccess = { state ->
                                                val sz = state.painter.intrinsicSize
                                                if (sz.width > 0f && sz.height > 0f) {
                                                    aspect = (sz.width / sz.height).coerceIn(0.45f, 2.5f)
                                                }
                                            },
                                            modifier = Modifier
                                                .fillMaxWidth(if (aspect < 0.9f) 0.65f else 1f)
                                                .aspectRatio(aspect)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(Color(0xFFF1F5F9))
                                                .clickable { zoomedPhotoUrl = src }
                                        )
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        rowItems.forEach { (_, att) ->
                                            val src = att.preferredDisplaySource()
                                            var aspect by remember(src) { mutableFloatStateOf(4f / 3f) }
                                            val weightFactor = aspect.coerceIn(0.55f, 1.85f)
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier
                                                    .weight(weightFactor)
                                                    .aspectRatio(aspect)
                                                    .clip(RoundedCornerShape(12.dp))
                                                    .background(Color(0xFFF1F5F9))
                                                    .clickable { zoomedPhotoUrl = src }
                                            ) {
                                                AsyncImage(
                                                    model = src,
                                                    contentDescription = "Foto kunjungan",
                                                    contentScale = ContentScale.Fit,
                                                    onSuccess = { state ->
                                                        val sz = state.painter.intrinsicSize
                                                        if (sz.width > 0f && sz.height > 0f) {
                                                            aspect = (sz.width / sz.height).coerceIn(0.45f, 2.5f)
                                                        }
                                                    },
                                                    modifier = Modifier.fillMaxSize()
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = onExportPdf,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f).heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEn) "Print / Share PDF" else "Cetak / PDF", fontWeight = FontWeight.Bold)
                        }
                        if (canEdit) {
                            OutlinedButton(
                                onClick = onEdit,
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Edit")
                            }
                        }
                        if (canDelete) {
                            OutlinedButton(
                                onClick = { confirmDelete = true },
                                shape = RoundedCornerShape(14.dp),
                                border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }

    val zUrl = zoomedPhotoUrl
    if (zUrl != null && report.photos.isNotEmpty()) {
        val sources = remember(report.photos) { report.photos.map { it.preferredDisplaySource() } }
        val startIdx = sources.indexOf(zUrl).coerceAtLeast(0)
        HvFullscreenZoomPhotoDialog(
            sources = sources,
            initialIndex = startIdx,
            isEn = isEn,
            onDismiss = { zoomedPhotoUrl = null }
        )
    }

    if (confirmDelete) {
        AlertDialog(
            onDismissRequest = { confirmDelete = false },
            title = { Text(if (isEn) "Delete Report?" else "Hapus Laporan?") },
            text = { Text(if (isEn) "Delete report for ${report.studentName}?" else "Hapus laporan atas nama ${report.studentName}?") },
            confirmButton = {
                Button(
                    onClick = {
                        confirmDelete = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) { Text(if (isEn) "Delete" else "Hapus") }
            },
            dismissButton = { TextButton(onClick = { confirmDelete = false }) { Text(if (isEn) "Cancel" else "Batal") } }
        )
    }
}

@Composable
private fun HvDetailLine(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Text(label, fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(108.dp))
        Text(":", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(horizontal = 4.dp))
        Text(value, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
    }
}

@Composable
fun HomeVisitGuideSheet(onDismiss: () -> Unit) {
    val isEn = LocalAppStrings.current.isEnglish
    val steps = if (isEn) {
        listOf(
            "1. Create Sessions (Admin)" to "Main Admin can open History and tap the floating + button to create or manage Home Visit sessions.",
            "2. Submit Home Visit" to "Open Input Home Visit, pick a session and student (auto-fills name, class, address & parent), then fill the report notes using typing or Voice Input.",
            "3. Attach 2–4 Photos" to "At least 2 documentation photos (up to 4) are required via Camera or Gallery before saving. Photos are auto-compressed for fast sync.",
            "4. History & Edit Permissions" to "All school staff can view reports and export PDFs. Officers can edit only their own reports. Main Admin can add, edit, and delete any report.",
            "5. Official PDF Export" to "Each report can be printed or shared as an official supervision PDF complete with the 2–4 documentation photos."
        )
    } else {
        listOf(
            "1. Buat Sesi Kunjungan (Admin)" to "Admin Utama membuka menu Riwayat lalu menekan tombol + mengambang untuk membuat atau mengelola sesi Home Visit.",
            "2. Input Laporan & Isi Otomatis" to "Pilih sesi dan siswa dari daftar agar Nama Siswa, Kelas, Alamat, dan Nama Ortu/Wali terisi otomatis. Hari/Tanggal dan Petugas juga terisi otomatis.",
            "3. Dikte Suara (Voice-to-Text)" to "Tekan tombol Dikte Suara di atas kolom Laporan Kunjungan untuk mengubah ucapan langsung menjadi teks Bahasa Indonesia.",
            "4. Dokumentasi Wajib 2–4 Foto" to "Wajib melampirkan minimal 2 foto (maksimal 4 foto) dari Kamera atau Galeri sebelum laporan dapat disimpan. Foto otomatis dikompresi agar ringan & cepat sinkron.",
            "5. Hak Akses Riwayat" to "Semua warga sekolah dapat melihat seluruh laporan dan mengunduh PDF. Penginput dapat mengedit laporannya sendiri. Admin Utama dapat menambah, mengedit, dan menghapus laporan siapa saja.",
            "6. Cetak / Bagikan PDF Resmi" to "Setiap laporan dapat langsung dicetak atau dibagikan menjadi dokumen PDF resmi Laporan Supervisi Pembelajaran Mandiri lengkap dengan grid foto dokumentasi."
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        ConfigureEdgeToEdgeDialogWindow(lightStatusBars = false, adjustSoftInput = true)
        val safeInsets = rememberEdgeToEdgeDialogSafeInsets()
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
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
                        .background(Brush.horizontalGradient(PopupHeaderPalettes.AmberBronze.gradientColors))
                        .windowInsetsPadding(
                            safeInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                        )
                ) {
                    PopupGradientHeader(
                        title = if (isEn) "Home Visit Guide" else "Panduan Home Visit",
                        subtitle = if (isEn) "Workflow, voice input, photos & permissions" else "Alur pengisian, dikte suara, foto & hak akses",
                        icon = Icons.Default.MenuBook,
                        palette = PopupHeaderPalettes.AmberBronze,
                        onDismiss = onDismiss,
                        closeTestTag = "btn_close_hv_guide_sheet",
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
                    steps.forEach { (heading, body) ->
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(heading, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Color(0xFF0F766E))
                                Text(body, fontSize = 13.sp, lineHeight = 19.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                        modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                    ) {
                        Text(if (isEn) "Got It" else "Mengerti")
                    }
                }
            }
        }
    }
}

@Composable
private fun HvFullscreenZoomPhotoDialog(
    sources: List<String>,
    initialIndex: Int,
    isEn: Boolean,
    onDismiss: () -> Unit
) {
    var currentIndex by remember(initialIndex, sources) {
        mutableIntStateOf(initialIndex.coerceIn(0, (sources.size - 1).coerceAtLeast(0)))
    }
    var scale by remember(currentIndex) { mutableFloatStateOf(1f) }
    var offset by remember(currentIndex) { mutableStateOf(Offset.Zero) }
    val activeSource = sources.getOrNull(currentIndex).orEmpty()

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
                    model = activeSource,
                    contentDescription = if (isEn) "Home Visit photo fullscreen" else "Foto kunjungan layar penuh",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                            translationX = offset.x
                            translationY = offset.y
                        }
                )
            }

            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .windowInsetsPadding(
                        safeInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Black.copy(alpha = 0.55f)
                ) {
                    Text(
                        text = "${currentIndex + 1} / ${sources.size}",
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (scale > 1.05f) {
                        Surface(
                            shape = CircleShape,
                            color = Color.Black.copy(alpha = 0.55f),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(CircleShape)
                                .clickable {
                                    scale = 1f
                                    offset = Offset.Zero
                                }
                                .testTag("btn_hv_zoom_reset")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.size(40.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Refresh,
                                    contentDescription = if (isEn) "Reset zoom" else "Reset zoom",
                                    tint = Color.White,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = 0.55f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(onClick = onDismiss)
                            .testTag("btn_hv_zoom_close")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = if (isEn) "Close" else "Tutup",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            // Bottom prev/next controls
            if (sources.size > 1) {
                Row(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(
                            safeInsets.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                        )
                        .padding(bottom = 20.dp),
                    horizontalArrangement = Arrangement.spacedBy(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = if (currentIndex > 0) 0.65f else 0.25f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(enabled = currentIndex > 0) {
                                if (currentIndex > 0) currentIndex -= 1
                            }
                            .testTag("btn_hv_zoom_prev")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(44.dp)) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = if (isEn) "Previous photo" else "Foto sebelumnya",
                                tint = Color.White.copy(alpha = if (currentIndex > 0) 1f else 0.4f),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.Black.copy(alpha = 0.55f)
                    ) {
                        Text(
                            text = if (isEn) "Pinch or double-tap to zoom" else "Cubit 2 jari / ketuk 2x untuk zoom",
                            color = Color.White.copy(alpha = 0.9f),
                            fontSize = 11.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Surface(
                        shape = CircleShape,
                        color = Color.Black.copy(alpha = if (currentIndex < sources.lastIndex) 0.65f else 0.25f),
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(enabled = currentIndex < sources.lastIndex) {
                                if (currentIndex < sources.lastIndex) currentIndex += 1
                            }
                            .testTag("btn_hv_zoom_next")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.size(44.dp)) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = if (isEn) "Next photo" else "Foto berikutnya",
                                tint = Color.White.copy(alpha = if (currentIndex < sources.lastIndex) 1f else 0.4f),
                                modifier = Modifier.size(26.dp)
                            )
                        }
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = Color.Black.copy(alpha = 0.55f),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .windowInsetsPadding(
                            safeInsets.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                        )
                        .padding(bottom = 20.dp)
                ) {
                    Text(
                        text = if (isEn) "Pinch or double-tap to zoom" else "Cubit 2 jari / ketuk 2x untuk zoom",
                        color = Color.White.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        }
    }
}
