package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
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

private const val HV_SESSION_ALL = -1L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeVisitHistorySheet(
    sessions: List<HomeVisitSession>,
    reports: List<HomeVisitReport>,
    currentUsername: String?,
    currentWaliName: String?,
    isAdmin: Boolean,
    onOpenDetail: (HomeVisitReport) -> Unit,
    onEditReport: (HomeVisitReport) -> Unit,
    onDeleteReport: (HomeVisitReport) -> Unit,
    onExportPdf: (HomeVisitReport) -> Unit,
    onOpenCreateReport: () -> Unit,
    onOpenCreateSession: () -> Unit,
    onOpenManageSessions: () -> Unit,
    onDismiss: () -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    var selectedMonthKey by remember { mutableStateOf(HomeVisitHelper.MONTH_ALL) }
    var selectedSessionId by remember { mutableLongStateOf(HV_SESSION_ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var pendingDelete by remember { mutableStateOf<HomeVisitReport?>(null) }
    var showAdminFabMenu by remember { mutableStateOf(false) }

    val availableMonths = remember(reports, sessions) {
        (reports.map { HomeVisitHelper.monthKey(it.visitDate) } +
            sessions.map { HomeVisitHelper.monthKey(it.sessionDate) })
            .distinct()
            .sortedDescending()
    }
    val monthReportCounts = remember(reports) {
        reports.groupingBy { HomeVisitHelper.monthKey(it.visitDate) }.eachCount()
    }
    LaunchedEffect(availableMonths) {
        if (selectedMonthKey != HomeVisitHelper.MONTH_ALL && selectedMonthKey !in availableMonths) {
            selectedMonthKey = HomeVisitHelper.MONTH_ALL
        }
    }

    val monthSessions = remember(sessions, selectedMonthKey) {
        if (selectedMonthKey == HomeVisitHelper.MONTH_ALL) {
            sessions
        } else {
            sessions.filter { HomeVisitHelper.monthKey(it.sessionDate) == selectedMonthKey }
        }
    }
    LaunchedEffect(monthSessions) {
        if (selectedSessionId != HV_SESSION_ALL && monthSessions.none { it.id == selectedSessionId }) {
            selectedSessionId = HV_SESSION_ALL
        }
    }

    val sessionReportCounts = remember(reports, selectedMonthKey) {
        val monthScoped = if (selectedMonthKey == HomeVisitHelper.MONTH_ALL) {
            reports
        } else {
            reports.filter { HomeVisitHelper.monthKey(it.visitDate) == selectedMonthKey }
        }
        monthScoped.groupingBy { it.sessionId }.eachCount()
    }

    val filteredReports = remember(reports, selectedMonthKey, selectedSessionId, searchQuery) {
        val q = searchQuery.trim().lowercase()
        reports.filter { rep ->
            val matchMonth = selectedMonthKey == HomeVisitHelper.MONTH_ALL ||
                HomeVisitHelper.monthKey(rep.visitDate) == selectedMonthKey
            val matchSession = selectedSessionId == HV_SESSION_ALL || rep.sessionId == selectedSessionId
            val matchQuery = q.isBlank() ||
                rep.studentName.lowercase().contains(q) ||
                rep.studentClass.lowercase().contains(q) ||
                rep.studentAddress.lowercase().contains(q) ||
                rep.officerName.lowercase().contains(q) ||
                rep.parentName.lowercase().contains(q)
            matchMonth && matchSession && matchQuery
        }.sortedByDescending { it.visitDate }
    }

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
                            title = if (isEn) "Home Visit History" else "Riwayat Home Visit",
                            subtitle = if (isAdmin) {
                                if (isEn) "All reports • Admin can edit, delete & manage sessions"
                                else "Semua laporan • Admin bisa kelola sesi & data"
                            } else {
                                if (isEn) "All school reports • Edit your own submissions"
                                else "Semua laporan • Edit khusus laporan milik sendiri"
                            },
                            icon = Icons.Default.History,
                            palette = PopupHeaderPalettes.SkyCyan,
                            onDismiss = onDismiss,
                            closeTestTag = "btn_close_hv_history_sheet",
                            showDragHandle = false
                        )
                    }

                    // Side-by-side Month/Year & Session filter bar (Daftar Hadir Kunjungan style)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        HvMonthDropdownPill(
                            selectedMonthKey = selectedMonthKey,
                            availableMonths = availableMonths,
                            monthCounts = monthReportCounts,
                            totalCount = reports.size,
                            isEn = isEn,
                            onSelectMonth = { selectedMonthKey = it },
                            modifier = Modifier.weight(0.42f)
                        )
                        HvSessionDropdownPill(
                            selectedSessionId = selectedSessionId,
                            sessions = monthSessions,
                            sessionCounts = sessionReportCounts,
                            totalCount = if (selectedMonthKey == HomeVisitHelper.MONTH_ALL) reports.size
                            else monthReportCounts[selectedMonthKey] ?: 0,
                            isEn = isEn,
                            onSelectSession = { selectedSessionId = it },
                            modifier = Modifier.weight(0.58f)
                        )
                    }

                    // Compact search bar
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(
                                if (isEn) "Search student, class, officer..." else "Cari siswa, kelas, petugas...",
                                fontSize = 13.sp
                            )
                        },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp)
                            .testTag("input_hv_history_search")
                    )

                    Spacer(modifier = Modifier.height(6.dp))

                    if (filteredReports.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.HomeWork,
                                    contentDescription = null,
                                    tint = Color(0xFF0284C7),
                                    modifier = Modifier.size(46.dp)
                                )
                                Text(
                                    text = if (reports.isEmpty()) {
                                        if (isEn) "No Home Visit reports yet" else "Belum ada laporan Home Visit"
                                    } else {
                                        if (isEn) "No reports match this filter" else "Tidak ada laporan sesuai filter"
                                    },
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = if (reports.isEmpty()) {
                                        if (isEn) "Create a report from Input Home Visit (minimum 2 photos)."
                                        else "Silakan isi laporan pertama di menu Input Home Visit (min. 2 foto)."
                                    } else {
                                        if (isEn) "Try selecting All Months or All Sessions."
                                        else "Coba ubah filter ke Semua Bulan atau Semua Sesi."
                                    },
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                if (reports.isNotEmpty()) {
                                    OutlinedButton(
                                        onClick = {
                                            selectedMonthKey = HomeVisitHelper.MONTH_ALL
                                            selectedSessionId = HV_SESSION_ALL
                                            searchQuery = ""
                                        }
                                    ) {
                                        Text(if (isEn) "Reset Filter" else "Reset Filter")
                                    }
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(
                                start = 14.dp,
                                end = 14.dp,
                                top = 4.dp,
                                bottom = if (isAdmin) 92.dp else 24.dp
                            ),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(filteredReports, key = { it.id }) { report ->
                                val canEdit = HomeVisitHelper.canEditReport(
                                    report = report,
                                    currentUsername = currentUsername,
                                    currentWaliName = currentWaliName,
                                    isAdmin = isAdmin
                                )
                                HomeVisitHistoryCard(
                                    report = report,
                                    canEdit = canEdit,
                                    canDelete = isAdmin,
                                    isEn = isEn,
                                    onOpenDetail = { onOpenDetail(report) },
                                    onEdit = { onEditReport(report) },
                                    onDelete = { pendingDelete = report },
                                    onExportPdf = { onExportPdf(report) }
                                )
                            }
                        }
                    }
                }

                // Floating '+' button for Admin Utama to create sessions / manage sessions / add report
                if (isAdmin) {
                    FloatingActionButton(
                        onClick = { showAdminFabMenu = true },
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
                            .testTag("fab_hv_admin_actions")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = if (isEn) "Admin Home Visit Actions" else "Aksi Admin Home Visit",
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }

    if (showAdminFabMenu) {
        ModalBottomSheet(
            onDismissRequest = { showAdminFabMenu = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = if (isEn) "Admin Home Visit Actions" else "Kelola Home Visit (Admin)",
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.padding(bottom = 4.dp)
                )
                AdminActionRow(
                    icon = Icons.Default.EventNote,
                    title = if (isEn) "Create New Session" else "Buat Sesi Home Visit Baru",
                    subtitle = if (isEn) "Add a session for officers to select when submitting" else "Buat sesi baru agar petugas bisa memilih saat input",
                    tint = Color(0xFF0F766E),
                    testTag = "btn_hv_fab_create_session",
                    onClick = {
                        showAdminFabMenu = false
                        onOpenCreateSession()
                    }
                )
                AdminActionRow(
                    icon = Icons.Default.Settings,
                    title = if (isEn) "Manage Sessions (${sessions.size})" else "Kelola Daftar Sesi (${sessions.size})",
                    subtitle = if (isEn) "Activate, close, or delete Home Visit sessions" else "Aktifkan, tutup, atau hapus sesi yang sudah ada",
                    tint = Color(0xFF0284C7),
                    testTag = "btn_hv_fab_manage_sessions",
                    onClick = {
                        showAdminFabMenu = false
                        onOpenManageSessions()
                    }
                )
                AdminActionRow(
                    icon = Icons.Default.HomeWork,
                    title = if (isEn) "Add Home Visit Report" else "Tambah Laporan Home Visit",
                    subtitle = if (isEn) "Input a new visit report directly" else "Input laporan kunjungan siswa baru sekarang",
                    tint = Color(0xFF059669),
                    testTag = "btn_hv_fab_add_report",
                    onClick = {
                        showAdminFabMenu = false
                        onOpenCreateReport()
                    }
                )
                Spacer(modifier = Modifier.height(10.dp))
            }
        }
    }

    val toDelete = pendingDelete
    if (toDelete != null) {
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(if (isEn) "Delete Report?" else "Hapus Laporan?") },
            text = {
                Text(
                    if (isEn) "Delete Home Visit report for ${toDelete.studentName}?"
                    else "Hapus laporan Home Visit atas nama ${toDelete.studentName}?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingDelete = null
                        onDeleteReport(toDelete)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text(if (isEn) "Delete" else "Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(if (isEn) "Cancel" else "Batal")
                }
            }
        )
    }
}

@Composable
private fun AdminActionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = tint.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, tint.copy(alpha = 0.25f)),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(shape = CircleShape, color = tint.copy(alpha = 0.15f), modifier = Modifier.size(38.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(title, fontWeight = FontWeight.Bold, fontSize = 13.5.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(subtitle, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

@Composable
private fun HomeVisitHistoryCard(
    report: HomeVisitReport,
    canEdit: Boolean,
    canDelete: Boolean,
    isEn: Boolean,
    onOpenDetail: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onExportPdf: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onOpenDetail)
            .testTag("card_hv_report_${report.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = report.studentName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                if (report.studentClass.isNotBlank()) {
                    Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFDBEAFE)) {
                        Text(
                            text = report.studentClass,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF1D4ED8),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (canEdit) Color(0xFFDCFCE7) else Color(0xFFF1F5F9)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (!canEdit) {
                            Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF64748B), modifier = Modifier.size(10.dp))
                        }
                        Text(
                            text = if (canEdit) {
                                if (isEn) "Editable" else "Bisa Edit"
                            } else {
                                if (isEn) "View" else "Lihat"
                            },
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (canEdit) Color(0xFF15803D) else Color(0xFF64748B)
                        )
                    }
                }
            }

            val metaLine = buildString {
                append(HomeVisitHelper.formatShortDate(report.visitDate, isEn))
                append(" • ${report.officerName}")
                if (report.sessionTitle.isNotBlank()) append(" • ${report.sessionTitle}")
            }
            Text(
                text = metaLine,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            if (report.reportText.isNotBlank()) {
                Text(
                    text = report.reportText.replace("\n", " "),
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (report.photos.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    report.photos.take(4).forEachIndexed { idx, att ->
                        AsyncImage(
                            model = att.preferredDisplaySource(),
                            contentDescription = "Foto ${idx + 1}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(52.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFFE2E8F0))
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onExportPdf,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier
                        .heightIn(min = 40.dp)
                        .testTag("btn_hv_card_pdf_${report.id}")
                ) {
                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("PDF", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                }
                if (canEdit) {
                    OutlinedButton(
                        onClick = onEdit,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .testTag("btn_hv_card_edit_${report.id}")
                    ) {
                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isEn) "Edit" else "Edit", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
                if (canDelete) {
                    OutlinedButton(
                        onClick = onDelete,
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, Color(0xFFFCA5A5)),
                        modifier = Modifier
                            .heightIn(min = 40.dp)
                            .testTag("btn_hv_card_delete_${report.id}")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = if (isEn) "Delete" else "Hapus", tint = Color(0xFFDC2626), modifier = Modifier.size(15.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun HvMonthDropdownPill(
    selectedMonthKey: String,
    availableMonths: List<String>,
    monthCounts: Map<String, Int>,
    totalCount: Int,
    isEn: Boolean,
    onSelectMonth: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFFEF3C7),
            border = BorderStroke(1.dp, Color(0xFFFCD34D)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable { expanded = true }
                .testTag("btn_hv_history_month_filter")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(Icons.Default.CalendarMonth, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(17.dp))
                Text(
                    text = HomeVisitHelper.formatMonthLabel(selectedMonthKey, isEn, short = true),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF92400E),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(18.dp))
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.widthIn(min = 190.dp, max = 260.dp)
        ) {
            val allSelected = selectedMonthKey == HomeVisitHelper.MONTH_ALL
            DropdownMenuItem(
                text = {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = HomeVisitHelper.formatMonthLabel(HomeVisitHelper.MONTH_ALL, isEn, short = false),
                            fontWeight = if (allSelected) FontWeight.Bold else FontWeight.Medium
                        )
                        Text(totalCount.toString(), fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                    }
                },
                onClick = {
                    onSelectMonth(HomeVisitHelper.MONTH_ALL)
                    expanded = false
                }
            )
            if (availableMonths.isNotEmpty()) HorizontalDivider()
            availableMonths.forEach { mk ->
                val sel = selectedMonthKey == mk
                DropdownMenuItem(
                    text = {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(
                                text = HomeVisitHelper.formatMonthLabel(mk, isEn, short = false),
                                fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                color = if (sel) Color(0xFF92400E) else MaterialTheme.colorScheme.onSurface
                            )
                            Text((monthCounts[mk] ?: 0).toString(), fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                        }
                    },
                    onClick = {
                        onSelectMonth(mk)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
private fun HvSessionDropdownPill(
    selectedSessionId: Long,
    sessions: List<HomeVisitSession>,
    sessionCounts: Map<Long, Int>,
    totalCount: Int,
    isEn: Boolean,
    onSelectSession: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedSession = sessions.firstOrNull { it.id == selectedSessionId }
    val displayTitle = selectedSession?.title ?: if (isEn) "All Sessions" else "Semua Sesi"
    val displayCount = if (selectedSession == null) totalCount else sessionCounts[selectedSession.id] ?: 0

    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFCCFBF1),
            border = BorderStroke(1.dp, Color(0xFF5EEAD4)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable { expanded = true }
                .testTag("btn_hv_history_session_filter")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.EventNote, contentDescription = null, tint = Color(0xFF0F766E), modifier = Modifier.size(17.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = displayTitle,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F766E),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (selectedSession != null) HomeVisitHelper.formatVeryShortDate(selectedSession.sessionDate, isEn)
                        else if (isEn) "${sessions.size} session(s)" else "${sessions.size} sesi tersedia",
                        fontSize = 10.sp,
                        color = Color(0xFF115E59).copy(alpha = 0.85f),
                        maxLines = 1
                    )
                }
                Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFF99F6E4)) {
                    Text(
                        text = displayCount.toString(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F766E),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Icon(Icons.Default.ArrowDropDown, contentDescription = null, tint = Color(0xFF0F766E), modifier = Modifier.size(18.dp))
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.widthIn(min = 230.dp, max = 330.dp)
        ) {
            val allSel = selectedSessionId == HV_SESSION_ALL
            DropdownMenuItem(
                text = {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(
                            text = if (isEn) "All Sessions" else "Semua Sesi",
                            fontWeight = if (allSel) FontWeight.Bold else FontWeight.Medium,
                            color = if (allSel) Color(0xFF0F766E) else MaterialTheme.colorScheme.onSurface
                        )
                        Text(totalCount.toString(), fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                    }
                },
                onClick = {
                    onSelectSession(HV_SESSION_ALL)
                    expanded = false
                }
            )
            if (sessions.isNotEmpty()) HorizontalDivider()
            sessions.forEach { ses ->
                val sel = selectedSessionId == ses.id
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ses.title,
                                    fontWeight = if (sel) FontWeight.Bold else FontWeight.Medium,
                                    color = if (sel) Color(0xFF0F766E) else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = HomeVisitHelper.formatShortDate(ses.sessionDate, isEn) +
                                        if (ses.isActive) "" else " • Tutup",
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Text((sessionCounts[ses.id] ?: 0).toString(), fontWeight = FontWeight.Bold, fontSize = 11.5.sp)
                        }
                    },
                    onClick = {
                        onSelectSession(ses.id)
                        expanded = false
                    }
                )
            }
        }
    }
}
