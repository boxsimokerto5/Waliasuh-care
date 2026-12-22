package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.ChecklistHelper
import com.example.data.model.ChecklistRecord
import com.example.data.model.ChecklistSession
import com.example.data.model.ChecklistStudentRow
import com.example.data.model.ChildStudent
import com.example.ui.components.ConfigureEdgeToEdgeDialogWindow
import com.example.ui.components.rememberEdgeToEdgeDialogSafeInsets
import com.example.ui.components.PopupGradientHeader
import com.example.ui.components.PopupHeaderPalettes
import com.example.util.i18n.LocalAppStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun ChecklistActiveSheet(
    sessions: List<ChecklistSession>,
    records: List<ChecklistRecord>,
    students: List<ChildStudent>,
    initialSessionId: Long? = null,
    onToggleCheck: (ChecklistSession, ChecklistStudentRow, Boolean) -> Unit,
    onExportPdf: (ChecklistSession) -> Unit,
    onOpenSessionsManager: () -> Unit,
    onDismiss: () -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    val activeSessions = remember(sessions) { sessions.filter { it.isActive } }
    val historySessions = remember(sessions) { sessions.filter { !it.isActive } }

    var selectedTab by remember {
        val startHistory = initialSessionId != null &&
            historySessions.any { it.id == initialSessionId } &&
            activeSessions.none { it.id == initialSessionId }
        mutableIntStateOf(if (startHistory) 1 else 0)
    }

    val currentList = if (selectedTab == 0) activeSessions else historySessions
    var selectedMonthKey by remember { mutableStateOf(CHECKLIST_MONTH_ALL) }
    val availableMonths = remember(currentList) {
        currentList
            .map { sessionMonthKey(it.sessionDate) }
            .distinct()
            .sortedDescending()
    }
    val monthSessionCounts = remember(currentList) {
        currentList.groupingBy { sessionMonthKey(it.sessionDate) }.eachCount()
    }
    LaunchedEffect(selectedTab, availableMonths) {
        if (selectedMonthKey != CHECKLIST_MONTH_ALL && selectedMonthKey !in availableMonths) {
            selectedMonthKey = CHECKLIST_MONTH_ALL
        }
    }
    val monthFilteredSessions = remember(currentList, selectedMonthKey) {
        if (selectedMonthKey == CHECKLIST_MONTH_ALL) {
            currentList
        } else {
            currentList.filter { sessionMonthKey(it.sessionDate) == selectedMonthKey }
        }
    }
    val sessionStatsMap = remember(students, monthFilteredSessions, records) {
        monthFilteredSessions.associate { session ->
            session.id to ChecklistHelper.computeSessionStats(students, session, records)
        }
    }

    var selectedSessionId by remember { mutableStateOf(initialSessionId) }
    LaunchedEffect(selectedTab, monthFilteredSessions) {
        if (monthFilteredSessions.none { it.id == selectedSessionId }) {
            selectedSessionId = monthFilteredSessions.firstOrNull()?.id
        }
    }
    val activeSession = monthFilteredSessions.firstOrNull { it.id == selectedSessionId }
        ?: monthFilteredSessions.firstOrNull()

    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf("ALL") } // ALL, CHECKED, PENDING

    val activeAllRows = remember(students, activeSession, records) {
        if (activeSession != null) {
            ChecklistHelper.buildRowsForSession(students, activeSession, records)
        } else {
            emptyList()
        }
    }
    val activeStats = remember(activeAllRows) {
        val total = activeAllRows.size
        val checked = activeAllRows.count { it.isChecked }
        Triple(total, checked, (total - checked).coerceAtLeast(0))
    }
    val activeProgressFraction = if (activeStats.first > 0) {
        activeStats.second.toFloat() / activeStats.first.toFloat()
    } else 0f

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
                        title = if (isEn) "Student Checklist" else "Checklist Siswa",
                        subtitle = if (activeSession != null) {
                            val jenjang = ChecklistHelper.formatJenjangLabel(activeSession.targetJenjang, isEn)
                            val pct = (activeProgressFraction * 100f).toInt()
                            if (activeSession.isActive) {
                                "$jenjang • ${activeStats.second}/${activeStats.first} ($pct%)"
                            } else {
                                if (isEn) "$jenjang • History • ${activeStats.second}/${activeStats.first}"
                                else "$jenjang • Histori • ${activeStats.second}/${activeStats.first}"
                            }
                        } else if (selectedTab == 0) {
                            if (isEn) "Active sessions ready to mark" else "Sesi aktif siap dicentang"
                        } else {
                            if (isEn) "Read-only history" else "Histori sesi nonaktif"
                        },
                        icon = Icons.Default.Checklist,
                        palette = PopupHeaderPalettes.TealOcean,
                        onDismiss = onDismiss,
                        closeTestTag = "btn_close_checklist_active_sheet",
                        showDragHandle = false,
                        trailingContent = if (activeSession != null) {
                            {
                                IconButton(
                                    onClick = { onExportPdf(activeSession) },
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("btn_checklist_export_pdf")
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(34.dp)
                                            .clip(CircleShape)
                                            .background(Color.White.copy(alpha = 0.22f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.PictureAsPdf,
                                            contentDescription = if (isEn) "PDF Recap" else "Rekap PDF",
                                            tint = Color.White,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        } else null
                    )
                }

                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = {
                            Text(
                                text = if (isEn) "Active (${activeSessions.size})" else "Aktif (${activeSessions.size})",
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        },
                        modifier = Modifier.testTag("tab_checklist_active")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = {
                            Text(
                                text = if (isEn) "History (${historySessions.size})" else "Histori (${historySessions.size})",
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1
                            )
                        },
                        modifier = Modifier.testTag("tab_checklist_history")
                    )
                }

                if (activeSession != null) {
                    LinearProgressIndicator(
                        progress = { activeProgressFraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(3.5.dp),
                        color = if (activeSession.isActive) Color(0xFF059669) else Color(0xFF64748B),
                        trackColor = Color(0xFFE2E8F0)
                    )
                }

                if (currentList.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = Color(0xFFCCFBF1),
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = if (selectedTab == 0) Icons.Default.Checklist else Icons.Default.History,
                                        contentDescription = null,
                                        tint = Color(0xFF0F766E),
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                            Text(
                                text = if (selectedTab == 0) {
                                    if (isEn) "No active checklist sessions" else "Belum ada sesi checklist aktif"
                                } else {
                                    if (isEn) "No inactive history sessions yet" else "Belum ada histori sesi nonaktif"
                                },
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (selectedTab == 0) {
                                    if (isEn) "Ask the main Admin to create or activate a session from Sessions & History."
                                    else "Admin Utama dapat membuat atau mengaktifkan sesi di menu Buat Sesi & Histori."
                                } else {
                                    if (isEn) "Deactivated sessions appear here as read-only archives."
                                    else "Sesi yang dinonaktifkan Admin Utama akan tampil di sini sebagai arsip."
                                },
                                fontSize = 12.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            OutlinedButton(
                                onClick = onOpenSessionsManager,
                                modifier = Modifier.testTag("btn_open_sessions_from_empty")
                            ) {
                                Text(if (isEn) "Open Sessions & History" else "Buka Buat Sesi & Histori")
                            }
                        }
                    }
                } else {
                    val filteredRows = remember(activeAllRows, searchQuery, statusFilter) {
                        val q = searchQuery.trim().lowercase()
                        activeAllRows.filter { row ->
                            val matchStatus = when (statusFilter) {
                                "CHECKED" -> row.isChecked
                                "PENDING" -> !row.isChecked
                                else -> true
                            }
                            val matchQuery = q.isBlank() ||
                                row.studentName.lowercase().contains(q) ||
                                row.studentClass.lowercase().contains(q) ||
                                row.studentNis.lowercase().contains(q) ||
                                row.lastActorName.lowercase().contains(q)
                            matchStatus && matchQuery
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        // Collapsible top controls: scroll away smoothly so the list fills the screen
                        item(key = "checklist_month_session_selectors") {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 2.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ChecklistMonthDropdownPill(
                                    selectedMonthKey = selectedMonthKey,
                                    availableMonths = availableMonths,
                                    monthCounts = monthSessionCounts,
                                    totalCount = currentList.size,
                                    isEn = isEn,
                                    onSelectMonth = { selectedMonthKey = it },
                                    buttonTestTag = "btn_checklist_month_filter",
                                    modifier = Modifier.weight(0.40f)
                                )

                                ChecklistSessionDropdownPill(
                                    sessions = monthFilteredSessions,
                                    selectedSession = activeSession,
                                    statsMap = sessionStatsMap,
                                    isEn = isEn,
                                    onSelectSession = { selectedSessionId = it.id },
                                    buttonTestTag = "btn_checklist_session_dropdown",
                                    modifier = Modifier.weight(0.60f)
                                )
                            }
                        }

                        if (activeSession != null && !activeSession.isActive) {
                            item(key = "checklist_locked_notice") {
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = Color(0xFFF1F5F9),
                                    border = BorderStroke(1.dp, Color(0xFFCBD5E1)),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Lock,
                                            contentDescription = null,
                                            tint = Color(0xFF64748B),
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Text(
                                            text = if (isEn) {
                                                "Locked by Admin • View & PDF only"
                                            } else {
                                                "Sesi dinonaktifkan Admin • Hanya lihat & PDF"
                                            },
                                            fontSize = 11.sp,
                                            color = Color(0xFF475569),
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }

                        if (activeSession != null) {
                            item(key = "checklist_search_bar") {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(start = 12.dp, end = if (searchQuery.isNotBlank()) 0.dp else 12.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Search,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.size(19.dp)
                                        )
                                        Box(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(vertical = 12.dp),
                                            contentAlignment = Alignment.CenterStart
                                        ) {
                                            if (searchQuery.isEmpty()) {
                                                Text(
                                                    text = if (isEn) "Search student, class, or marker..."
                                                    else "Cari siswa, kelas, atau pencatat...",
                                                    fontSize = 13.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            BasicTextField(
                                                value = searchQuery,
                                                onValueChange = { searchQuery = it },
                                                singleLine = true,
                                                textStyle = TextStyle(
                                                    fontSize = 13.sp,
                                                    color = MaterialTheme.colorScheme.onSurface
                                                ),
                                                cursorBrush = SolidColor(Color(0xFF0F766E)),
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .testTag("input_checklist_search")
                                            )
                                        }
                                        if (searchQuery.isNotBlank()) {
                                            IconButton(
                                                onClick = { searchQuery = "" },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.Close,
                                                    contentDescription = if (isEn) "Clear" else "Hapus",
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "checklist_filter_chips") {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    listOf(
                                        "ALL" to (if (isEn) "All (${activeAllRows.size})" else "Semua (${activeAllRows.size})"),
                                        "CHECKED" to (if (isEn) "Checked (${activeStats.second})" else "Sudah (${activeStats.second})"),
                                        "PENDING" to (if (isEn) "Pending (${activeStats.third})" else "Belum (${activeStats.third})")
                                    ).forEach { (key, label) ->
                                        FilterChip(
                                            selected = statusFilter == key,
                                            onClick = { statusFilter = key },
                                            label = {
                                                Text(
                                                    text = label,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = if (statusFilter == key) FontWeight.Bold else FontWeight.Medium,
                                                    maxLines = 1
                                                )
                                            },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = Color(0xFFCCFBF1),
                                                selectedLabelColor = Color(0xFF0F766E)
                                            )
                                        )
                                    }
                                }
                            }

                            if (filteredRows.isEmpty()) {
                                item(key = "checklist_empty_filtered") {
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(vertical = 36.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = if (isEn) "No matching students found"
                                            else "Tidak ada siswa yang sesuai pencarian/filter",
                                            fontSize = 13.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                items(filteredRows, key = { "${activeSession.id}_${it.studentId}" }) { row ->
                                    ChecklistStudentItemCard(
                                        row = row,
                                        isEditable = activeSession.isActive,
                                        isEn = isEn,
                                        onToggle = { nextChecked ->
                                            onToggleCheck(activeSession, row, nextChecked)
                                        }
                                    )
                                }
                            }
                            item(key = "checklist_bottom_spacer") { Spacer(modifier = Modifier.height(24.dp)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChecklistStudentItemCard(
    row: ChecklistStudentRow,
    isEditable: Boolean,
    isEn: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val hasHistory = row.lastActorName.isNotBlank() || row.lastActorId.isNotBlank()
    val containerColor = when {
        row.isChecked -> Color(0xFFF0FDF4)
        hasHistory -> Color(0xFFFFFBEB)
        else -> MaterialTheme.colorScheme.surface
    }
    val borderColor = when {
        row.isChecked -> Color(0xFF86EFAC)
        hasHistory -> Color(0xFFFDE68A)
        else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
    }

    Surface(
        shape = RoundedCornerShape(14.dp),
        color = containerColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .then(
                if (isEditable) {
                    Modifier.clickable { onToggle(!row.isChecked) }
                } else {
                    Modifier
                }
            )
            .testTag("checklist_student_row_${row.studentId}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (row.isChecked) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                    contentDescription = if (row.isChecked) {
                        if (isEn) "Checked" else "Sudah dicentang"
                    } else {
                        if (isEn) "Not checked" else "Belum dicentang"
                    },
                    tint = if (row.isChecked) Color(0xFF059669) else Color(0xFF94A3B8),
                    modifier = Modifier.size(26.dp)
                )
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(1.dp)
            ) {
                Text(
                    text = row.studentName,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.5.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = buildList {
                        if (row.studentClass.isNotBlank()) add(row.studentClass)
                        if (row.studentJenjang.isNotBlank()) add(row.studentJenjang)
                        if (row.studentDorm.isNotBlank()) add(row.studentDorm)
                    }.joinToString(" • ").ifBlank { "-" },
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (hasHistory) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = if (row.isChecked) Icons.Default.Person else Icons.Default.Undo,
                            contentDescription = null,
                            tint = if (row.isChecked) Color(0xFF047857) else Color(0xFFB45309),
                            modifier = Modifier.size(13.dp)
                        )
                        val actionVerb = if (row.isChecked) {
                            if (isEn) "Marked by" else "Ditandai:"
                        } else {
                            if (isEn) "Unchecked by" else "Dibatalkan:"
                        }
                        Text(
                            text = "$actionVerb ${ChecklistHelper.formatActorBadge(row.lastActorName, row.lastActorId)} • ${ChecklistHelper.formatDateTime(row.lastActionAt, isEn)}",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Medium,
                            color = if (row.isChecked) Color(0xFF047857) else Color(0xFFB45309),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChecklistSessionsManagerSheet(
    sessions: List<ChecklistSession>,
    records: List<ChecklistRecord>,
    students: List<ChildStudent>,
    canManageSessions: Boolean,
    onCreateSessionClick: () -> Unit,
    onToggleActive: (ChecklistSession, Boolean) -> Unit,
    onOpenSessionChecklist: (ChecklistSession) -> Unit,
    onExportPdf: (ChecklistSession) -> Unit,
    onDeleteSession: (ChecklistSession) -> Unit,
    onDismiss: () -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    var pendingDelete by remember { mutableStateOf<ChecklistSession?>(null) }
    var selectedMonthKey by remember { mutableStateOf(CHECKLIST_MONTH_ALL) }
    val availableMonths = remember(sessions) {
        sessions
            .map { sessionMonthKey(it.sessionDate) }
            .distinct()
            .sortedDescending()
    }
    val monthSessionCounts = remember(sessions) {
        sessions.groupingBy { sessionMonthKey(it.sessionDate) }.eachCount()
    }
    LaunchedEffect(availableMonths) {
        if (selectedMonthKey != CHECKLIST_MONTH_ALL && selectedMonthKey !in availableMonths) {
            selectedMonthKey = CHECKLIST_MONTH_ALL
        }
    }
    val filteredSessions = remember(sessions, selectedMonthKey) {
        if (selectedMonthKey == CHECKLIST_MONTH_ALL) {
            sessions
        } else {
            sessions.filter { sessionMonthKey(it.sessionDate) == selectedMonthKey }
        }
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
                            title = if (isEn) "Sessions & History" else "Buat Sesi & Histori",
                            subtitle = if (canManageSessions) {
                                if (isEn) "Manage active sessions & PDF recaps"
                                else "Kelola sesi aktif, histori & cetak PDF"
                            } else {
                                if (isEn) "View history & download PDF recaps"
                                else "Lihat histori sesi & unduh ulang PDF"
                            },
                            icon = Icons.Default.History,
                            palette = PopupHeaderPalettes.SkyCyan,
                            onDismiss = onDismiss,
                            closeTestTag = "btn_close_checklist_sessions_sheet",
                            showDragHandle = false
                        )
                    }

                    if (!canManageSessions) {
                        Surface(
                            color = Color(0xFFEFF6FF),
                            border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF1D4ED8), modifier = Modifier.size(18.dp))
                                Text(
                                    text = if (isEn) {
                                        "Only main Admin can create or toggle active sessions. You can view history and download PDF."
                                    } else {
                                        "Hanya Admin Utama yang dapat membuat atau mengatur centang aktif. Anda tetap bisa melihat histori dan mengunduh ulang PDF."
                                    },
                                    fontSize = 11.5.sp,
                                    color = Color(0xFF1E3A8A)
                                )
                            }
                        }
                    }

                    if (sessions.isEmpty()) {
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
                                    imageVector = Icons.Default.Checklist,
                                    contentDescription = null,
                                    tint = Color(0xFF0284C7),
                                    modifier = Modifier.size(48.dp)
                                )
                                Text(
                                    text = if (isEn) "No checklist sessions yet" else "Belum ada sesi checklist",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = if (canManageSessions) {
                                        if (isEn) "Tap the + button below to create your first session (e.g., Report Card Day)."
                                        else "Tekan tombol + di kanan bawah untuk membuat sesi pertama (contoh: Pembagian Raport)."
                                    } else {
                                        if (isEn) "Sessions created by main Admin will appear here."
                                        else "Sesi yang dibuat Admin Utama akan muncul di sini."
                                    },
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    } else {
                        val activeCount = remember(filteredSessions) { filteredSessions.count { it.isActive } }
                        val historyCount = (filteredSessions.size - activeCount).coerceAtLeast(0)

                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            ChecklistMonthDropdownPill(
                                selectedMonthKey = selectedMonthKey,
                                availableMonths = availableMonths,
                                monthCounts = monthSessionCounts,
                                totalCount = sessions.size,
                                isEn = isEn,
                                onSelectMonth = { selectedMonthKey = it },
                                buttonTestTag = "btn_manager_month_filter",
                                modifier = Modifier.widthIn(min = 148.dp, max = 186.dp)
                            )
                            Text(
                                text = if (isEn) {
                                    "${filteredSessions.size} sessions • $activeCount active • $historyCount history"
                                } else {
                                    "${filteredSessions.size} sesi • $activeCount aktif • $historyCount histori"
                                },
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                        }

                        if (filteredSessions.isEmpty()) {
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
                                    Text(
                                        text = if (isEn) "No sessions in this month" else "Tidak ada sesi di bulan ini",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    OutlinedButton(
                                        onClick = { selectedMonthKey = CHECKLIST_MONTH_ALL },
                                        modifier = Modifier.testTag("btn_manager_reset_month_filter")
                                    ) {
                                        Text(if (isEn) "Show All Months" else "Tampilkan Semua Bulan")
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
                                    top = 2.dp,
                                    bottom = if (canManageSessions) 92.dp else 24.dp
                                ),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                items(filteredSessions, key = { it.id }) { session ->
                                    val stats = remember(students, session, records) {
                                        ChecklistHelper.computeSessionStats(students, session, records)
                                    }
                                    ChecklistSessionCard(
                                        session = session,
                                        totalStudents = stats.totalStudents,
                                        checkedCount = stats.checkedCount,
                                        canManageSessions = canManageSessions,
                                        isEn = isEn,
                                        onToggleActive = { active -> onToggleActive(session, active) },
                                        onOpenChecklist = { onOpenSessionChecklist(session) },
                                        onExportPdf = { onExportPdf(session) },
                                        onRequestDelete = { pendingDelete = session }
                                    )
                                }
                            }
                        }
                    }
                }

                if (canManageSessions) {
                    FloatingActionButton(
                        onClick = onCreateSessionClick,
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
                            .testTag("fab_create_checklist_session")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = if (isEn) "Create checklist session" else "Buat sesi checklist",
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }
        }
    }

    if (pendingDelete != null) {
        val target = pendingDelete!!
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(if (isEn) "Delete Session?" else "Hapus Sesi?") },
            text = {
                Text(
                    if (isEn) "Delete \"${target.title}\" from the session list?"
                    else "Hapus sesi \"${target.title}\" dari daftar sesi checklist?"
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteSession(target)
                        pendingDelete = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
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
private fun ChecklistSessionCard(
    session: ChecklistSession,
    totalStudents: Int,
    checkedCount: Int,
    canManageSessions: Boolean,
    isEn: Boolean,
    onToggleActive: (Boolean) -> Unit,
    onOpenChecklist: () -> Unit,
    onExportPdf: () -> Unit,
    onRequestDelete: () -> Unit
) {
    val bgBrush = if (session.isActive) {
        Brush.horizontalGradient(listOf(Color(0xFFF0FDFA), Color(0xFFFFFFFF)))
    } else {
        Brush.horizontalGradient(listOf(Color(0xFFF8FAFC), Color(0xFFFFFFFF)))
    }
    val borderColor = if (session.isActive) Color(0xFF5EEAD4) else Color(0xFFCBD5E1)
    val accentColor = if (session.isActive) Color(0xFF059669) else Color(0xFF64748B)
    val fraction = if (totalStudents > 0) checkedCount.toFloat() / totalStudents else 0f

    Card(
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, borderColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onOpenChecklist() }
            .testTag("card_checklist_session_${session.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(bgBrush)
                .padding(start = 10.dp, end = 4.dp, top = 2.dp, bottom = 2.dp)
        ) {
            // Baris atas: info lengkap + progress tipis di kiri, ikon hapus 48dp di kanan
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(top = 6.dp, bottom = 2.dp, end = if (canManageSessions) 2.dp else 6.dp),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = accentColor
                        ) {
                            Text(
                                text = if (session.isActive) {
                                    if (isEn) "ACTIVE" else "AKTIF"
                                } else {
                                    if (isEn) "HISTORY" else "HISTORI"
                                },
                                fontSize = 8.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(4.dp),
                            color = Color(0xFFE0F2FE)
                        ) {
                            Text(
                                text = ChecklistHelper.formatJenjangLabel(session.targetJenjang, isEn),
                                fontSize = 8.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF0369A1),
                                maxLines = 1,
                                modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                            )
                        }
                        Text(
                            text = session.title,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp,
                            color = Color(0xFF0F172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "${ChecklistHelper.formatDate(session.sessionDate, isEn)} • ${session.createdBy}",
                            fontSize = 9.5.sp,
                            color = Color(0xFF64748B),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "$checkedCount/$totalStudents",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentColor,
                            maxLines = 1
                        )
                    }

                    LinearProgressIndicator(
                        progress = { fraction },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(2.dp)),
                        color = accentColor,
                        trackColor = Color(0xFFE2E8F0)
                    )
                }

                if (canManageSessions) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(CircleShape)
                            .clickable(onClick = onRequestDelete)
                            .testTag("btn_delete_checklist_session_${session.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = if (isEn) "Delete session" else "Hapus sesi",
                            tint = Color(0xFFEF4444),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }

            // Baris bawah: tombol aksi ramping (visual 28dp di dalam area sentuh 48dp)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (canManageSessions) {
                    Box(
                        contentAlignment = Alignment.CenterStart,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onToggleActive(!session.isActive) }
                            .testTag("checkbox_checklist_active_${session.id}")
                    ) {
                        Surface(
                            shape = RoundedCornerShape(7.dp),
                            color = if (session.isActive) Color(0xFFD1FAE5) else Color(0xFFF1F5F9),
                            border = BorderStroke(
                                1.dp,
                                if (session.isActive) Color(0xFF6EE7B7) else Color(0xFFCBD5E1)
                            ),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (session.isActive) Icons.Default.CheckCircle else Icons.Default.RadioButtonUnchecked,
                                    contentDescription = if (isEn) "Toggle active" else "Ubah status aktif",
                                    tint = if (session.isActive) Color(0xFF047857) else Color(0xFF64748B),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (session.isActive) {
                                        if (isEn) "Active" else "Aktif"
                                    } else {
                                        if (isEn) "Off" else "Nonaktif"
                                    },
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = if (session.isActive) Color(0xFF065F46) else Color(0xFF475569),
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenChecklist)
                        .testTag("btn_open_checklist_session_${session.id}")
                ) {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = Color.White,
                        border = BorderStroke(1.dp, Color(0xFF94A3B8)),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = if (session.isActive) Icons.Default.Checklist else Icons.Default.History,
                                contentDescription = null,
                                tint = Color(0xFF334155),
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (session.isActive) {
                                    if (isEn) "Open" else "Buka"
                                } else {
                                    if (isEn) "View" else "Histori"
                                },
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF0F172A),
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }

                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onExportPdf)
                        .testTag("btn_pdf_checklist_session_${session.id}")
                ) {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = Color(0xFF0F766E),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = "PDF",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color.White,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateChecklistSessionDialog(
    students: List<ChildStudent>,
    onConfirm: (title: String, description: String, targetJenjang: String, isActive: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    val jenjangOptions = remember(students) { ChecklistHelper.availableJenjangOptions(students) }
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedJenjang by remember(jenjangOptions) {
        mutableStateOf(jenjangOptions.lastOrNull() ?: ChecklistHelper.JENJANG_ALL)
    }
    var isActive by remember { mutableStateOf(true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
        ) {
            PopupGradientHeader(
                title = if (isEn) "New Checklist Session" else "Buat Sesi Checklist Baru",
                subtitle = if (isEn) {
                    "Pick target level & activate for Wali Asuh"
                } else {
                    "Pilih jenjang & aktifkan agar siap dicentang Wali Asuh"
                },
                icon = Icons.Default.Checklist,
                palette = PopupHeaderPalettes.TealOcean,
                onDismiss = onDismiss,
                closeTestTag = "btn_close_create_checklist_session",
                showDragHandle = true
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = title,
                    onValueChange = {
                        title = it
                        errorMsg = null
                    },
                    label = { Text(if (isEn) "Session Title" else "Judul Sesi") },
                    placeholder = { Text(if (isEn) "e.g., Report Card Day" else "Contoh: Pembagian Raport") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    isError = errorMsg != null,
                    supportingText = errorMsg?.let { { Text(it) } },
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_checklist_session_title")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(if (isEn) "Notes (Optional)" else "Keterangan (Opsional)") },
                    placeholder = { Text(if (isEn) "Short description for Wali Asuh..." else "Catatan singkat untuk Wali Asuh...") },
                    maxLines = 2,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_checklist_session_desc")
                )

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF0F9FF),
                    border = BorderStroke(1.dp, Color(0xFFBAE6FD)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = if (isEn) {
                                "Target Level (auto-detected from school)"
                            } else {
                                "Pilihan Jenjang (sesuai data sekolah)"
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF0369A1)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            jenjangOptions.forEach { option ->
                                FilterChip(
                                    selected = selectedJenjang == option,
                                    onClick = { selectedJenjang = option },
                                    label = {
                                        Text(
                                            text = ChecklistHelper.formatJenjangLabel(option, isEn),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFF0F766E),
                                        selectedLabelColor = Color.White,
                                        containerColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("chip_jenjang_${option.lowercase()}")
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isActive) Color(0xFFECFDF5) else Color(0xFFF8FAFC),
                    border = BorderStroke(
                        1.dp,
                        if (isActive) Color(0xFF6EE7B7) else Color(0xFFE2E8F0)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { isActive = !isActive }
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEn) "Activate immediately" else "Langsung aktifkan sesi ini",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF0F172A)
                            )
                            Text(
                                text = if (isActive) {
                                    if (isEn) "Visible for Wali Asuh to check right away"
                                    else "Langsung tampil & bisa dicentang Wali Asuh"
                                } else {
                                    if (isEn) "Saved as read-only history until enabled"
                                    else "Disimpan di histori sampai diaktifkan"
                                },
                                fontSize = 11.sp,
                                color = Color(0xFF64748B)
                            )
                        }
                        Switch(
                            checked = isActive,
                            onCheckedChange = { isActive = it },
                            colors = SwitchDefaults.colors(checkedTrackColor = Color(0xFF0F766E)),
                            modifier = Modifier.testTag("checkbox_new_session_active")
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(0.4f)
                            .height(48.dp)
                    ) {
                        Text(if (isEn) "Cancel" else "Batal")
                    }
                    Button(
                        onClick = {
                            if (title.trim().isBlank()) {
                                errorMsg = if (isEn) "Session title is required" else "Judul sesi wajib diisi"
                            } else {
                                onConfirm(title.trim(), description.trim(), selectedJenjang, isActive)
                            }
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                        modifier = Modifier
                            .weight(0.6f)
                            .height(48.dp)
                            .testTag("btn_save_checklist_session")
                    ) {
                        Text(
                            text = if (isEn) "Save Session" else "Simpan Sesi",
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun ChecklistGuideSheet(onDismiss: () -> Unit) {
    val isEn = LocalAppStrings.current.isEnglish
    val steps = if (isEn) {
        listOf(
            "1. Create Session (Main Admin)" to "Open Sessions & History, tap the floating + button, enter a title (e.g., Report Card Day), and pick the target level. Levels adjust automatically to the students in your school (e.g., only SMA and All if your school only has SMA).",
            "2. Activate / Deactivate Session" to "Only checked/active sessions appear in the Checklist menu for Wali Asuh to mark. Unchecking Active moves the session to History as read-only.",
            "3. Marking & Unchecking History" to "Every check records the Wali Asuh name, ID, and timestamp. Other Wali Asuh may uncheck an item while the session is active, and the recorded history is automatically replaced by the Wali Asuh who unchecked it.",
            "4. History & PDF Recap" to "Even after a session is deactivated, all Wali Asuh can still view the read-only history and download the PDF recap report anytime."
        )
    } else {
        listOf(
            "1. Buat Sesi (Admin Utama)" to "Buka menu Buat Sesi & Histori lalu tekan tombol mengambang (+). Isi judul sesi (contoh: Pembagian Raport) dan pilih jenjang. Pilihan jenjang otomatis menyesuaikan data siswa sekolah (misal jika hanya SMA, pilihannya hanya SMA dan Semua).",
            "2. Atur Centang Aktif Sesi" to "Hanya sesi yang dicentang Aktif yang akan muncul di menu Checklist untuk diisi oleh Wali Asuh lain. Jika centang Aktif dimatikan, sesi langsung berpindah ke Histori (terkunci / hanya lihat).",
            "3. Centang & Pembatalan Wali Asuh" to "Setiap tanda centang otomatis mencatat ID, nama Wali Asuh, dan waktunya. Wali Asuh lain boleh membatalkan centang selama sesi masih aktif—riwayat pencatat otomatis digantikan oleh Wali Asuh yang membatalkan.",
            "4. Histori & Rekap PDF" to "Walaupun sesi sudah nonaktif, Wali Asuh lain tetap dapat melihat isi histori dan mengunduh ulang laporan Rekap PDF kapan saja. Admin Utama dapat mengaktifkan kembali sesi bila diperlukan."
        )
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
                        title = if (isEn) "Checklist Guide" else "Panduan Checklist",
                        subtitle = if (isEn) "Workflow for Main Admin & Wali Asuh" else "Alur penggunaan Admin Utama & Wali Asuh",
                        icon = Icons.Default.MenuBook,
                        palette = PopupHeaderPalettes.AmberBronze,
                        onDismiss = onDismiss,
                        closeTestTag = "btn_close_checklist_guide_sheet",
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
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = heading,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp,
                                    color = Color(0xFF0F766E)
                                )
                                Text(
                                    text = body,
                                    fontSize = 13.sp,
                                    lineHeight = 19.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                    Button(
                        onClick = onDismiss,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_checklist_guide_done")
                    ) {
                        Text(if (isEn) "Got It" else "Mengerti")
                    }
                }
            }
        }
    }
}

private const val CHECKLIST_MONTH_ALL = "ALL"

private fun sessionMonthKey(millis: Long): String {
    return SimpleDateFormat("yyyy-MM", Locale.US).format(Date(millis))
}

private fun formatChecklistMonthLabel(monthKey: String, isEn: Boolean, short: Boolean = false): String {
    if (monthKey == CHECKLIST_MONTH_ALL) {
        return if (isEn) {
            if (short) "All Months" else "All Months"
        } else {
            if (short) "Semua Bln" else "Semua Bulan"
        }
    }
    return try {
        val parsed = SimpleDateFormat("yyyy-MM", Locale.US).parse(monthKey) ?: return monthKey
        val locale = if (isEn) Locale.ENGLISH else Locale("id", "ID")
        val pattern = if (short) "MMM yyyy" else "MMMM yyyy"
        SimpleDateFormat(pattern, locale).format(parsed)
    } catch (_: Exception) {
        monthKey
    }
}

private fun formatChecklistShortDate(millis: Long, isEn: Boolean): String {
    val locale = if (isEn) Locale.ENGLISH else Locale("id", "ID")
    return SimpleDateFormat("d MMM", locale).format(Date(millis))
}

@Composable
private fun ChecklistMonthDropdownPill(
    selectedMonthKey: String,
    availableMonths: List<String>,
    monthCounts: Map<String, Int>,
    totalCount: Int,
    isEn: Boolean,
    onSelectMonth: (String) -> Unit,
    buttonTestTag: String,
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
                .testTag(buttonTestTag)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.CalendarMonth,
                    contentDescription = if (isEn) "Filter month and year" else "Filter bulan dan tahun",
                    tint = Color(0xFFB45309),
                    modifier = Modifier.size(18.dp)
                )
                Text(
                    text = formatChecklistMonthLabel(selectedMonthKey, isEn, short = true),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF92400E),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = Color(0xFFB45309),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .widthIn(min = 190.dp, max = 260.dp)
                .heightIn(max = 320.dp)
        ) {
            val allSelected = selectedMonthKey == CHECKLIST_MONTH_ALL
            DropdownMenuItem(
                text = {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatChecklistMonthLabel(CHECKLIST_MONTH_ALL, isEn, short = false),
                            fontWeight = if (allSelected) FontWeight.Bold else FontWeight.Medium,
                            fontSize = 13.5.sp,
                            color = if (allSelected) Color(0xFF92400E) else MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (allSelected) Color(0xFFFDE68A) else MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = totalCount.toString(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (allSelected) Color(0xFF92400E) else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                },
                onClick = {
                    onSelectMonth(CHECKLIST_MONTH_ALL)
                    expanded = false
                },
                modifier = Modifier
                    .background(if (allSelected) Color(0xFFFFFBEB) else Color.Transparent)
                    .testTag("menu_item_checklist_month_all")
            )

            if (availableMonths.isNotEmpty()) {
                HorizontalDivider(modifier = Modifier.padding(vertical = 2.dp))
            }

            availableMonths.forEach { monthKey ->
                val isSelected = selectedMonthKey == monthKey
                val count = monthCounts[monthKey] ?: 0
                DropdownMenuItem(
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = formatChecklistMonthLabel(monthKey, isEn, short = false),
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                fontSize = 13.5.sp,
                                color = if (isSelected) Color(0xFF92400E) else MaterialTheme.colorScheme.onSurface
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (isSelected) Color(0xFFFDE68A) else MaterialTheme.colorScheme.surfaceVariant
                            ) {
                                Text(
                                    text = count.toString(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) Color(0xFF92400E) else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    },
                    onClick = {
                        onSelectMonth(monthKey)
                        expanded = false
                    },
                    modifier = Modifier
                        .background(if (isSelected) Color(0xFFFFFBEB) else Color.Transparent)
                        .testTag("menu_item_checklist_month_$monthKey")
                )
            }
        }
    }
}

@Composable
private fun ChecklistSessionDropdownPill(
    sessions: List<ChecklistSession>,
    selectedSession: ChecklistSession?,
    statsMap: Map<Long, com.example.data.model.ChecklistSessionStats>,
    isEn: Boolean,
    onSelectSession: (ChecklistSession) -> Unit,
    buttonTestTag: String,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    val selectedStats = selectedSession?.let { statsMap[it.id] }
    val subtitleText = if (selectedSession != null) {
        val jenjang = ChecklistHelper.formatJenjangLabel(selectedSession.targetJenjang, isEn)
        val date = formatChecklistShortDate(selectedSession.sessionDate, isEn)
        if (selectedStats != null) {
            "$jenjang • $date • ${selectedStats.checkedCount}/${selectedStats.totalStudents}"
        } else {
            "$jenjang • $date"
        }
    } else {
        if (isEn) "No session" else "Belum ada sesi"
    }

    Box(modifier = modifier) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = Color(0xFFCCFBF1),
            border = BorderStroke(1.dp, Color(0xFF5EEAD4)),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 52.dp)
                .clip(RoundedCornerShape(14.dp))
                .clickable(enabled = sessions.isNotEmpty()) { expanded = true }
                .testTag(buttonTestTag)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 7.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                Icon(
                    imageVector = if (selectedSession?.isActive == false) Icons.Default.Lock else Icons.Default.Checklist,
                    contentDescription = if (isEn) "Select checklist session" else "Pilih sesi checklist",
                    tint = Color(0xFF0F766E),
                    modifier = Modifier.size(18.dp)
                )
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = selectedSession?.title ?: (if (isEn) "Select session" else "Pilih sesi"),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F766E),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = subtitleText,
                        fontSize = 10.5.sp,
                        color = Color(0xFF115E59).copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = Color(0xFF99F6E4)
                ) {
                    Text(
                        text = sessions.size.toString(),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF0F766E),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Default.ArrowDropDown,
                    contentDescription = null,
                    tint = Color(0xFF0F766E),
                    modifier = Modifier.size(20.dp)
                )
            }
        }

        DropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier
                .widthIn(min = 240.dp, max = 330.dp)
                .heightIn(max = 360.dp)
        ) {
            sessions.forEach { session ->
                val isSelected = session.id == selectedSession?.id
                val stats = statsMap[session.id]
                val jenjang = ChecklistHelper.formatJenjangLabel(session.targetJenjang, isEn)
                val date = ChecklistHelper.formatDate(session.sessionDate, isEn)
                DropdownMenuItem(
                    leadingIcon = {
                        Icon(
                            imageVector = if (session.isActive) Icons.Default.Checklist else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (session.isActive) Color(0xFF0F766E) else Color(0xFF64748B),
                            modifier = Modifier.size(18.dp)
                        )
                    },
                    text = {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = session.title,
                                    fontSize = 13.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                                    color = if (isSelected) Color(0xFF0F766E) else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "$jenjang • $date",
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (stats != null) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = if (isSelected) Color(0xFF99F6E4) else MaterialTheme.colorScheme.surfaceVariant
                                ) {
                                    Text(
                                        text = "${stats.checkedCount}/${stats.totalStudents}",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isSelected) Color(0xFF0F766E) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                    )
                                }
                            }
                        }
                    },
                    onClick = {
                        onSelectSession(session)
                        expanded = false
                    },
                    modifier = Modifier
                        .background(if (isSelected) Color(0xFFF0FDFA) else Color.Transparent)
                        .testTag("menu_item_checklist_session_${session.id}")
                )
            }
        }
    }
}

