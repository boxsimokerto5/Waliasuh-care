@file:OptIn(androidx.compose.material3.ExperimentalMaterial3Api::class)

package com.example.ui.dialogs

import android.widget.Toast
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
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.ListAlt
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.LaunchedEffect
import com.example.data.model.ChildStudent
import com.example.data.model.SchoolProfile
import com.example.data.model.TandemWaliHelper
import com.example.data.model.VisitConfirmation
import com.example.data.model.VisitHelper
import com.example.data.model.VisitRecord
import com.example.data.model.VisitSession
import com.example.data.model.VisitSessionSwap
import com.example.ui.components.VisitMonthSessionFilterRow
import com.example.ui.components.VisitSheetGradientHeader
import com.example.util.DateUtils
import com.example.util.PdfReportGenerator
import com.example.util.StudentClassifier
import com.example.util.TopOnAdManager
import com.example.util.i18n.LocalAppStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private enum class VisitPdfExportAction {
    PRINT,
    OPEN,
    SHARE
}

@Composable
fun DaftarHadirKunjunganSheet(
    sessions: List<VisitSession>,
    students: List<ChildStudent>,
    visitRecords: List<VisitRecord>,
    visitConfirmations: List<VisitConfirmation> = emptyList(),
    visitSessionSwaps: List<VisitSessionSwap> = emptyList(),
    schoolProfile: SchoolProfile,
    waliName: String,
    isAdmin: Boolean = false,
    currentUsername: String = "",
    isAnakSuperAdmin: Boolean = false,
    isAnakAdminSekolah: Boolean = false,
    initialTab: Int = 0,
    onRecordVisitCheckIn: (
        session: VisitSession,
        student: ChildStudent,
        visitDate: Long,
        visitorRelation: String,
        visitorName: String,
        checkInMethod: String,
        onResult: (added: Boolean, message: String, record: VisitRecord?) -> Unit
    ) -> Unit,
    onDeleteVisitRecord: (VisitRecord) -> Unit,
    onSwapStudentSession: ((student: ChildStudent, fromSession: VisitSession, targetSession: VisitSession, reason: String, clearPriorCheckIn: Boolean) -> Unit)? = null,
    onRevertSessionSwap: ((VisitSessionSwap) -> Unit)? = null,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val isEn = s.isEnglish
    val locale = s.language.locale

    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val tealPrimary = Color(0xFF0F766E)
    val tealLight = Color(0xFFCCFBF1)
    val indigoPrimary = Color(0xFF1D4ED8)
    val indigoLight = Color(0xFFDBEAFE)
    val sheetBg = if (isLight) Color(0xFFF2FBF7) else MaterialTheme.colorScheme.surface

    val sortedSessions = remember(sessions) {
        sessions.sortedWith(
            compareByDescending<VisitSession> { it.isActive }
                .thenByDescending { it.monthYear }
                .thenBy { it.getVisitDatesList().firstOrNull() ?: Long.MAX_VALUE }
                .thenByDescending { it.createdAt }
        )
    }

    val availableMonths = remember(sortedSessions) {
        sortedSessions.map { it.monthYear }
            .filter { it.isNotBlank() }
            .distinct()
            .sortedDescending()
    }
    var selectedMonth by remember(availableMonths, sortedSessions) {
        mutableStateOf(sortedSessions.firstOrNull()?.monthYear?.takeIf { it.isNotBlank() } ?: availableMonths.firstOrNull() ?: "ALL")
    }
    val sessionsInMonth = remember(sortedSessions, selectedMonth) {
        if (selectedMonth == "ALL" || availableMonths.isEmpty()) sortedSessions
        else sortedSessions.filter { it.monthYear.equals(selectedMonth, ignoreCase = true) }.ifEmpty { sortedSessions }
    }

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    var selectedSessionId by remember(sortedSessions) { mutableStateOf(sortedSessions.firstOrNull()?.id) }
    LaunchedEffect(selectedMonth, sessionsInMonth) {
        if (sessionsInMonth.none { it.id == selectedSessionId }) {
            selectedSessionId = sessionsInMonth.firstOrNull()?.id
        }
    }
    val selectedSession = sessionsInMonth.firstOrNull { it.id == selectedSessionId } ?: sessionsInMonth.firstOrNull()

    val dateSlots = remember(selectedSession) {
        val today = VisitHelper.normalizeDayStart(System.currentTimeMillis())
        val base = selectedSession?.getVisitDatesList().orEmpty()
        base.ifEmpty { listOf(today) }
    }
    var selectedVisitDateMillis by remember(selectedSession?.id, dateSlots) {
        val today = VisitHelper.normalizeDayStart(System.currentTimeMillis())
        val sessionDates = selectedSession?.getVisitDatesList().orEmpty()
        val best = sessionDates.firstOrNull { it == today } ?: sessionDates.firstOrNull() ?: today
        mutableStateOf(best)
    }

    var searchQuery by remember { mutableStateOf("") }
    var selectedDistrictFilter by remember(selectedSession?.id) { mutableStateOf("Semua") }

    var showBarcodeScanner by remember { mutableStateOf(false) }
    var scannerFeedback by remember { mutableStateOf<ScannerFloatingFeedback?>(null) }
    var rejectedSessionNotice by remember { mutableStateOf<Pair<String, String>?>(null) }
    var pendingPdfAction by remember { mutableStateOf<VisitPdfExportAction?>(null) }
    var swapTargetStudent by remember { mutableStateOf<ChildStudent?>(null) }

    val shortDateFmt = remember(locale) { SimpleDateFormat("EEE, d MMM", locale) }
    val timeFmt = remember(locale) { SimpleDateFormat("HH:mm", locale) }

    val sessionRecordsForDate = remember(visitRecords, selectedSession, selectedVisitDateMillis) {
        if (selectedSession == null) emptyList()
        else {
            val day = VisitHelper.normalizeDayStart(selectedVisitDateMillis)
            visitRecords
                .filter { it.sessionId == selectedSession.id && VisitHelper.normalizeDayStart(it.visitDate) == day }
                .sortedByDescending { it.checkedInAt }
        }
    }

    val scheduledStudents = remember(selectedSession, students, visitSessionSwaps, sortedSessions) {
        if (selectedSession == null) emptyList()
        else if (selectedSession.getDistrictsList().isEmpty() &&
            visitSessionSwaps.none { it.toSessionId == selectedSession.id }
        ) {
            TandemWaliHelper.sortStudentsClaimedFirst(students, currentUsername, waliName)
        } else {
            VisitHelper.effectiveScheduledStudentsForSession(
                session = selectedSession,
                allStudents = students,
                swaps = visitSessionSwaps,
                allSessions = sortedSessions
            )
        }
    }

    val swappedOutPairs = remember(selectedSession, students, visitSessionSwaps, sortedSessions) {
        if (selectedSession == null) emptyList()
        else VisitHelper.swappedOutFromSession(selectedSession, students, visitSessionSwaps, sortedSessions)
    }

    val filteredManualRoster = remember(scheduledStudents, selectedDistrictFilter, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.US)
        scheduledStudents.filter { st ->
            val key = VisitHelper.resolveStudentDistrictKey(st)
            val distMatch = selectedDistrictFilter == "Semua" || key.equals(selectedDistrictFilter, ignoreCase = true)
            val queryMatch = q.isEmpty() ||
                st.name.lowercase(Locale.US).contains(q) ||
                st.classGrade.lowercase(Locale.US).contains(q) ||
                st.nik.contains(q) ||
                st.nis.lowercase(Locale.US).contains(q) ||
                key.lowercase(Locale.US).contains(q)
            distMatch && queryMatch
        }
    }

    val scanSearchResults = remember(students, scheduledStudents, searchQuery) {
        val q = searchQuery.trim().lowercase(Locale.US)
        if (q.isEmpty()) scheduledStudents.take(8)
        else students.filter { st ->
            st.name.lowercase(Locale.US).contains(q) ||
                st.nik.contains(q) ||
                st.nis.lowercase(Locale.US).contains(q) ||
                st.classGrade.lowercase(Locale.US).contains(q) ||
                VisitHelper.normalizeDistrict(st.district).lowercase(Locale.US).contains(q)
        }.take(20)
    }

    fun formatSessionLabelWithDate(session: VisitSession): String {
        val firstDate = session.getVisitDatesList().firstOrNull()
        return if (firstDate != null && firstDate > 0L) {
            "${session.title} (${shortDateFmt.format(Date(firstDate))})"
        } else {
            session.title
        }
    }

    fun rejectOutOfSessionStudent(
        student: ChildStudent,
        customReason: String? = null
    ) {
        val sess = selectedSession ?: return
        val dist = VisitHelper.displayDistrict(VisitHelper.resolveStudentDistrictKey(student), isEn)
        val activePool = sortedSessions.filter { it.isActive }.ifEmpty { sortedSessions }
        val actualSessions = VisitHelper.findStudentScheduledSessions(student, activePool, visitSessionSwaps)
        val actualHint = if (actualSessions.isNotEmpty()) {
            val labels = actualSessions.joinToString(", ") { formatSessionLabelWithDate(it) }
            if (isEn) "Registered in: $labels" else "Terdaftar di: $labels"
        } else {
            if (isEn) "District $dist is not included in ${sess.title}" else "Kec. $dist tidak termasuk cakupan ${sess.title}"
        }
        val primaryMsg = customReason ?: if (isEn) {
            "Child named ${student.name} is not registered in this session (${sess.title})."
        } else {
            "Anak atas nama ${student.name} tidak terdaftar pada sesi ini (${sess.title})."
        }
        val fullMsg = "$primaryMsg\n$actualHint"
        Toast.makeText(context, "$primaryMsg $actualHint", Toast.LENGTH_LONG).show()
        scannerFeedback = ScannerFloatingFeedback(
            id = System.nanoTime(),
            status = ScannerFeedbackStatus.ERROR,
            title = customReason ?: if (isEn) {
                "Rejected: ${student.name} is not in this session"
            } else {
                "Ditolak: Anak atas nama ${student.name} tidak terdaftar pada sesi ini"
            },
            subtitle = actualHint
        )
        if (!showBarcodeScanner) {
            val dialogTitle = if (isEn) "Not Registered in This Session" else "Tidak Terdaftar pada Sesi Ini"
            rejectedSessionNotice = dialogTitle to fullMsg
        }
    }

    fun triggerCheckIn(
        student: ChildStudent,
        method: String,
        visitorRelationOverride: String? = null,
        visitorNameOverride: String? = null
    ) {
        val sess = selectedSession ?: return
        val isAllowed = VisitHelper.isStudentAllowedInSession(
            session = sess,
            student = student,
            swaps = visitSessionSwaps,
            allSessions = sortedSessions
        )
        if (!isAllowed) {
            rejectOutOfSessionStudent(student)
            return
        }
        val matchedConf = VisitHelper.findEffectiveConfirmationForSession(
            confirmations = visitConfirmations,
            session = sess,
            student = student,
            swaps = visitSessionSwaps,
            targetDayStart = selectedVisitDateMillis
        )
        val effectiveRelation = visitorRelationOverride?.takeIf { it.isNotBlank() }
            ?: matchedConf?.visitorRelation?.takeIf { it.isNotBlank() }
            ?: "Orang Tua / Wali"
        val effectiveName = visitorNameOverride?.takeIf { it.isNotBlank() }
            ?: matchedConf?.visitorName.orEmpty()
        onRecordVisitCheckIn(
            sess,
            student,
            selectedVisitDateMillis,
            effectiveRelation,
            effectiveName,
            method
        ) { added, message, _ ->
            Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            val dist = VisitHelper.displayDistrict(VisitHelper.resolveStudentDistrictKey(student), isEn)
            scannerFeedback = if (added) {
                ScannerFloatingFeedback(
                    id = System.nanoTime(),
                    status = ScannerFeedbackStatus.SUCCESS,
                    title = if (isEn) "Checked in: ${student.name}" else "Hadir Kunjungan: ${student.name}",
                    subtitle = "$dist • ${student.classGrade}" +
                        if (effectiveName.isNotBlank()) " • $effectiveRelation ($effectiveName)" else ""
                )
            } else {
                val isRejectedMsg = message.contains("tidak terdaftar", ignoreCase = true) ||
                    message.contains("not registered", ignoreCase = true)
                ScannerFloatingFeedback(
                    id = System.nanoTime(),
                    status = if (isRejectedMsg) ScannerFeedbackStatus.ERROR else ScannerFeedbackStatus.WARNING,
                    title = if (isRejectedMsg) {
                        if (isEn) "Rejected: Not in This Session" else "Ditolak: Tidak Terdaftar di Sesi Ini"
                    } else {
                        if (isEn) "Already checked in" else "Sudah tercatat hadir"
                    },
                    subtitle = message
                )
            }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        modifier = Modifier.windowInsetsPadding(
            WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal)
        ),
        shape = RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp),
        dragHandle = null,
        containerColor = sheetBg
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            VisitSheetGradientHeader(
                title = if (isEn) "Parent Visit Attendance" else "Daftar Hadir Kunjungan",
                subtitle = if (isEn) "Barcode Scan & Manual PDF Roster" else "Scan Barcode & List PDF Manual",
                icon = Icons.Default.HowToReg,
                iconTint = tealPrimary,
                gradientColors = listOf(Color(0xFF065F46), Color(0xFF0D9488), Color(0xFF14B8A6)),
                closeContentDescription = s.nav.close,
                closeTestTag = "btn_close_daftar_hadir_kunjungan",
                onDismiss = onDismiss,
                badgeText = if (selectedSession != null) {
                    "${sessionRecordsForDate.size} ${if (isEn) "Present" else "Hadir"}"
                } else null
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // 2 Kategori Tab bernuansa pastel lembut
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isLight) Color(0xFFE6F7F1) else MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, if (isLight) Color(0xFF99F6E4) else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    TabRow(
                        selectedTabIndex = selectedTab,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp)
                            .clip(RoundedCornerShape(10.dp)),
                        containerColor = Color.Transparent,
                        indicator = {},
                        divider = {}
                    ) {
                        Tab(
                            selected = selectedTab == 0,
                            onClick = { selectedTab = 0 },
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selectedTab == 0) {
                                        if (isLight) Color.White else tealPrimary.copy(alpha = 0.28f)
                                    } else Color.Transparent
                                )
                                .testTag("tab_visit_scan"),
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Icon(
                                        Icons.Default.QrCodeScanner,
                                        contentDescription = null,
                                        tint = if (selectedTab == 0) tealPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (isEn) "Barcode Scan" else "Scan Barcode",
                                        fontSize = 12.sp,
                                        fontWeight = if (selectedTab == 0) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selectedTab == 0) tealPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        )
                        Tab(
                            selected = selectedTab == 1,
                            onClick = { selectedTab = 1 },
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (selectedTab == 1) {
                                        if (isLight) Color.White else indigoPrimary.copy(alpha = 0.28f)
                                    } else Color.Transparent
                                )
                                .testTag("tab_visit_manual_pdf"),
                            text = {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                                    Icon(
                                        Icons.Default.ListAlt,
                                        contentDescription = null,
                                        tint = if (selectedTab == 1) indigoPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(15.dp)
                                    )
                                    Text(
                                        text = if (isEn) "List & Manual PDF" else "List & PDF Manual",
                                        fontSize = 12.sp,
                                        fontWeight = if (selectedTab == 1) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selectedTab == 1) indigoPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1
                                    )
                                }
                            }
                        )
                    }
                }

                if (sortedSessions.isEmpty()) {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f))
                    ) {
                        Text(
                            text = if (isEn) {
                                "No visit sessions exist yet. Ask School Admin to create a monthly visit session & pick districts in Admin → Visit tab."
                            } else {
                                "Belum ada sesi kunjungan. Admin Sekolah perlu membuat sesi kunjungan bulanan & memilih kecamatan di halaman Admin → Tab Kunjungan."
                            },
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(14.dp)
                        )
                    }
                } else {
                    // Dropdown Bulan -> Dropdown Sesi (scrollable ke bawah)
                    VisitMonthSessionFilterRow(
                        allSessions = sortedSessions,
                        selectedMonth = selectedMonth,
                        onSelectMonth = { monthKey -> selectedMonth = monthKey },
                        sessionsInMonth = sessionsInMonth,
                        selectedSessionId = selectedSession?.id,
                        onSelectSession = { sess -> if (sess != null) selectedSessionId = sess.id },
                        locale = locale,
                        isEn = isEn,
                        monthAccentColor = Color(0xFFB45309),
                        monthContainerColor = Color(0xFFFEF3C7),
                        monthBorderColor = Color(0xFFFDE68A),
                        sessionAccentColor = tealPrimary,
                        sessionContainerColor = Color(0xFFCCFBF1),
                        sessionBorderColor = Color(0xFF5EEAD4),
                        monthDropdownTag = "dropdown_visit_attendance_month",
                        monthOptionTagPrefix = "option_visit_attendance_month",
                        sessionDropdownTag = "dropdown_visit_attendance_session",
                        sessionOptionTagPrefix = "option_visit_attendance_session"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isEn) "Date:" else "Tgl:",
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        dateSlots.forEach { slotMillis ->
                            val isSel = VisitHelper.normalizeDayStart(selectedVisitDateMillis) == VisitHelper.normalizeDayStart(slotMillis)
                            val labelText = buildString {
                                append(shortDateFmt.format(Date(slotMillis)))
                                if (DateUtils.isToday(slotMillis)) append(if (isEn) " (Today)" else " (Hari Ini)")
                            }
                            FilterChip(
                                selected = isSel,
                                onClick = { selectedVisitDateMillis = slotMillis },
                                label = { Text(labelText, fontSize = 10.5.sp) },
                                leadingIcon = {
                                    Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(12.dp))
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = tealLight,
                                    selectedLabelColor = tealPrimary,
                                    selectedLeadingIconColor = tealPrimary
                                )
                            )
                        }
                        selectedSession?.let { sess ->
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFFEF3C7),
                                border = BorderStroke(1.dp, Color(0xFFFDE68A))
                            ) {
                                Text(
                                    text = sess.displayTimeRange(),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF92400E),
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    if (selectedTab == 0) {
                        // ==========================================
                        // KATEGORI 1: BARCODE SCAN CHECK-IN
                        // ==========================================
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .testTag("list_visit_barcode_tab"),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            item(key = "scan_visitor_controls") {
                                Button(
                                    onClick = { showBarcodeScanner = true },
                                    shape = RoundedCornerShape(12.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = tealPrimary),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_open_visit_scanner")
                                ) {
                                    Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = if (isEn) "Scan Student Barcode Now" else "Scan Barcode Kartu Siswa",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }

                            item(key = "scan_search_box") {
                                CompactVisitInputField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = if (isEn) "Search name / NIK / district..." else "Cari nama / NIK / kecamatan...",
                                    leadingIcon = Icons.Default.Search,
                                    clearDescription = s.nav.close,
                                    containerColor = if (isLight) Color.White else MaterialTheme.colorScheme.surfaceContainer,
                                    borderColor = if (isLight) Color(0xFF99F6E4) else MaterialTheme.colorScheme.outlineVariant
                                )
                            }

                            item(key = "checked_in_hdr") {
                                Text(
                                    text = if (isEn) {
                                        "Checked-in on Selected Date (${sessionRecordsForDate.size} Students)"
                                    } else {
                                        "Sudah Hadir Tanggal Ini (${sessionRecordsForDate.size} Siswa)"
                                    },
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isLight) Color(0xFF15803D) else Color(0xFF86EFAC)
                                )
                            }

                            if (sessionRecordsForDate.isNotEmpty()) {
                                itemsIndexed(sessionRecordsForDate, key = { _, rec -> "visit_checked_${rec.id}" }) { idx, rec ->
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(
                                            containerColor = if (isLight) Color(0xFFECFDF5) else Color(0xFF102A22)
                                        ),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isLight) Color(0xFF86EFAC) else Color(0xFF16A34A).copy(alpha = 0.5f)
                                        )
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 7.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "${idx + 1}.",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isLight) Color(0xFF15803D) else Color(0xFF86EFAC)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(rec.studentName, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                val dist = VisitHelper.displayDistrict(rec.studentDistrict, isEn)
                                                val visitorDesc = listOf(rec.visitorRelation, rec.visitorName).filter { it.isNotBlank() }.joinToString(": ")
                                                Text(
                                                    text = "$dist • ${timeFmt.format(Date(rec.checkedInAt))} WIB • $visitorDesc (${rec.checkInMethod})",
                                                    fontSize = 10.5.sp,
                                                    color = if (isLight) Color(0xFF166534) else Color(0xFFBBF7D0),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            val matchedStudent = scheduledStudents.firstOrNull { VisitHelper.matchesRecordToStudent(rec, it) }
                                                ?: students.firstOrNull { VisitHelper.matchesRecordToStudent(rec, it) }
                                            val canSwapCheckedIn = matchedStudent != null &&
                                                selectedSession != null &&
                                                onSwapStudentSession != null &&
                                                VisitHelper.canWaliSwapStudent(
                                                    student = matchedStudent,
                                                    isAdmin = isAdmin,
                                                    currentUsername = currentUsername,
                                                    currentWaliName = waliName,
                                                    isAnakSuperAdmin = isAnakSuperAdmin,
                                                    isAnakAdminSekolah = isAnakAdminSekolah
                                                )
                                            if (canSwapCheckedIn && matchedStudent != null) {
                                                IconButton(
                                                    onClick = { swapTargetStudent = matchedStudent },
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .testTag("btn_swap_visit_session_${matchedStudent.id}")
                                                ) {
                                                    Icon(
                                                        Icons.Default.SwapHoriz,
                                                        contentDescription = if (isEn) "Swap Session" else "Tukar Sesi",
                                                        tint = indigoPrimary,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            IconButton(
                                                onClick = { onDeleteVisitRecord(rec) },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    Icons.Default.DeleteOutline,
                                                    contentDescription = if (isEn) "Remove Check-in" else "Hapus Kehadiran",
                                                    tint = MaterialTheme.colorScheme.error,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "quick_pick_students_hdr") {
                                Text(
                                    text = if (isEn) "Quick Tap Student Check-in:" else "Pilih Cepat Siswa untuk Catat Hadir:",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }

                            itemsIndexed(scanSearchResults, key = { _, st -> "visit_quick_${st.id}" }) { idx, st ->
                                val existingRec = VisitHelper.findVisitForStudent(sessionRecordsForDate, st, selectedVisitDateMillis)
                                val isAllowedInSelectedSession = selectedSession?.let { sess ->
                                    VisitHelper.isStudentAllowedInSession(sess, st, visitSessionSwaps, sortedSessions)
                                } ?: true
                                val confRec = selectedSession?.let { sess ->
                                    if (isAllowedInSelectedSession) {
                                        VisitHelper.findEffectiveConfirmationForSession(visitConfirmations, sess, st, visitSessionSwaps, selectedVisitDateMillis)
                                    } else null
                                }
                                val dist = VisitHelper.displayDistrict(VisitHelper.resolveStudentDistrictKey(st), isEn)
                                val cardBg = when {
                                    existingRec != null -> if (isLight) Color(0xFFECFDF5) else Color(0xFF102A22)
                                    !isAllowedInSelectedSession -> if (isLight) Color(0xFFFEF2F2) else Color(0xFF2D1215)
                                    idx % 2 == 0 -> if (isLight) Color(0xFFFFFFFF) else MaterialTheme.colorScheme.surfaceContainerLow
                                    else -> if (isLight) Color(0xFFF0F9FF) else MaterialTheme.colorScheme.surfaceContainerLow
                                }
                                val cardBorder = when {
                                    existingRec != null -> if (isLight) Color(0xFF86EFAC) else Color(0xFF16A34A).copy(alpha = 0.5f)
                                    !isAllowedInSelectedSession -> if (isLight) Color(0xFFFCA5A5) else Color(0xFFDC2626).copy(alpha = 0.5f)
                                    idx % 2 == 0 -> if (isLight) Color(0xFF99F6E4) else MaterialTheme.colorScheme.outlineVariant
                                    else -> if (isLight) Color(0xFFBAE6FD) else MaterialTheme.colorScheme.outlineVariant
                                }
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = cardBg),
                                    border = BorderStroke(1.dp, cardBorder)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                            Text(st.name, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                            Text(
                                                text = "$dist • ${st.classGrade.ifBlank { "-" }} • ${st.dormitory.ifBlank { "-" }}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            if (!isAllowedInSelectedSession) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = Color(0xFFFEE2E2),
                                                    modifier = Modifier.testTag("badge_visit_wrong_session_${st.id}")
                                                ) {
                                                    Text(
                                                        text = if (isEn) "Not Registered in This Session" else "Bukan Sesi Ini",
                                                        fontSize = 9.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFFB91C1C),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            if (confRec != null && existingRec == null) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = if (confRec.isHadir) Color(0xFFDCFCE7) else Color(0xFFFEF3C7),
                                                    modifier = Modifier.testTag("badge_visit_scan_confirmed_${st.id}")
                                                ) {
                                                    Text(
                                                        text = if (confRec.isHadir) {
                                                            val who = listOf(confRec.visitorRelation, confRec.visitorName).filter { it.isNotBlank() }.joinToString(": ")
                                                            if (isEn) "RSVP Confirmed • $who" else "Sudah Konfirmasi Hadir • $who"
                                                        } else {
                                                            if (isEn) "RSVP: Unable to Attend" else "Konfirmasi Berhalangan"
                                                        },
                                                        fontSize = 9.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (confRec.isHadir) Color(0xFF15803D) else Color(0xFFB45309),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        if (existingRec != null) {
                                            Icon(Icons.Default.CheckCircle, contentDescription = null, tint = Color(0xFF16A34A), modifier = Modifier.size(18.dp))
                                        } else {
                                            Surface(
                                                onClick = { triggerCheckIn(st, VisitRecord.METHOD_BARCODE) },
                                                shape = RoundedCornerShape(8.dp),
                                                color = if (isAllowedInSelectedSession) {
                                                    tealLight.copy(alpha = 0.7f)
                                                } else {
                                                    Color(0xFFFEE2E2)
                                                },
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("btn_scan_quick_checkin_${st.id}")
                                            ) {
                                                Box(
                                                    contentAlignment = Alignment.Center,
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                ) {
                                                    Text(
                                                        text = if (!isAllowedInSelectedSession) {
                                                            if (isEn) "Wrong Session" else "Ditolak"
                                                        } else {
                                                            if (isEn) "+ Check in" else "+ Hadir"
                                                        },
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isAllowedInSelectedSession) tealPrimary else Color(0xFFB91C1C)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // ==========================================
                        // KATEGORI 2: LIST & CETAK PDF MANUAL
                        // ==========================================
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxWidth()
                                .weight(1f, fill = false)
                                .testTag("list_visit_manual_tab"),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            item(key = "manual_pdf_actions") {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFEFF6FF)),
                                    border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = if (isEn) {
                                                "Printable Manual Attendance Roster (Includes District & Signature Columns)"
                                            } else {
                                                "Cetak PDF Daftar Hadir Manual (Lengkap Kolom Jam & Tanda Tangan)"
                                            },
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = indigoPrimary
                                        )
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Button(
                                                onClick = { pendingPdfAction = VisitPdfExportAction.PRINT },
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = indigoPrimary),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("btn_print_visit_manual_pdf")
                                            ) {
                                                Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (isEn) "Print" else "Cetak PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                            }
                                            Button(
                                                onClick = { pendingPdfAction = VisitPdfExportAction.OPEN },
                                                shape = RoundedCornerShape(10.dp),
                                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("btn_open_visit_manual_pdf")
                                            ) {
                                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (isEn) "Download" else "Unduh PDF", fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                            }
                                            OutlinedButton(
                                                onClick = { pendingPdfAction = VisitPdfExportAction.SHARE },
                                                shape = RoundedCornerShape(10.dp),
                                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                                modifier = Modifier
                                                    .weight(0.95f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("btn_share_visit_manual_pdf")
                                            ) {
                                                Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(15.dp), tint = indigoPrimary)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (isEn) "Share" else "Bagikan", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = indigoPrimary, maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            }

                            selectedSession?.let { sess ->
                                val distList = sess.getDistrictsList()
                                if (distList.isNotEmpty()) {
                                    item(key = "manual_dist_filter") {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .horizontalScroll(rememberScrollState()),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            FilterChip(
                                                selected = selectedDistrictFilter == "Semua",
                                                onClick = { selectedDistrictFilter = "Semua" },
                                                label = { Text(if (isEn) "All (${scheduledStudents.size})" else "Semua (${scheduledStudents.size})", fontSize = 11.sp) },
                                                modifier = Modifier.testTag("chip_visit_dist_filter_all")
                                            )
                                            distList.forEach { dKey ->
                                                val isSel = selectedDistrictFilter.equals(dKey, ignoreCase = true)
                                                val distCount = scheduledStudents.count {
                                                    VisitHelper.resolveStudentDistrictKey(it).equals(dKey, ignoreCase = true)
                                                }
                                                FilterChip(
                                                    selected = isSel,
                                                    onClick = { selectedDistrictFilter = if (isSel) "Semua" else dKey },
                                                    label = { Text("${VisitHelper.displayDistrict(dKey, isEn)} ($distCount)", fontSize = 11.sp) },
                                                    modifier = Modifier.testTag("chip_visit_dist_filter_$dKey")
                                                )
                                            }
                                        }
                                    }
                                }
                            }

                            item(key = "manual_search") {
                                CompactVisitInputField(
                                    value = searchQuery,
                                    onValueChange = { searchQuery = it },
                                    placeholder = if (isEn) "Filter roster list..." else "Cari nama / kecamatan di daftar...",
                                    leadingIcon = Icons.Default.Search,
                                    clearDescription = s.nav.close,
                                    containerColor = if (isLight) Color.White else MaterialTheme.colorScheme.surfaceContainer,
                                    borderColor = if (isLight) Color(0xFF99F6E4) else MaterialTheme.colorScheme.outlineVariant
                                )
                            }

                            itemsIndexed(filteredManualRoster, key = { _, st -> "manual_row_${st.id}" }) { idx, st ->
                                val matchedRec = VisitHelper.findVisitForStudent(sessionRecordsForDate, st, selectedVisitDateMillis)
                                val matchedConf = selectedSession?.let { sess ->
                                    VisitHelper.findEffectiveConfirmationForSession(visitConfirmations, sess, st, visitSessionSwaps, selectedVisitDateMillis)
                                }
                                val incomingSwap = selectedSession?.let { sess ->
                                    VisitHelper.findIncomingSwapToSession(sess.id, st, visitSessionSwaps)
                                }
                                val canSwap = selectedSession != null && onSwapStudentSession != null &&
                                    VisitHelper.canWaliSwapStudent(
                                        student = st,
                                        isAdmin = isAdmin,
                                        currentUsername = currentUsername,
                                        currentWaliName = waliName,
                                        isAnakSuperAdmin = isAnakSuperAdmin,
                                        isAnakAdminSekolah = isAnakAdminSekolah
                                    )
                                val distLabel = VisitHelper.displayDistrict(VisitHelper.resolveStudentDistrictKey(st), isEn)
                                val rowBg = when {
                                    matchedRec != null -> if (isLight) Color(0xFFECFDF5) else Color(0xFF102A22)
                                    matchedConf?.isHadir == true -> if (isLight) Color(0xFFF0FDFA) else Color(0xFF112A2A)
                                    idx % 3 == 0 -> if (isLight) Color(0xFFFFFFFF) else MaterialTheme.colorScheme.surfaceContainerLow
                                    idx % 3 == 1 -> if (isLight) Color(0xFFF5F3FF) else MaterialTheme.colorScheme.surfaceContainerLow
                                    else -> if (isLight) Color(0xFFFFFBEB) else MaterialTheme.colorScheme.surfaceContainerLow
                                }
                                val rowBorder = when {
                                    matchedRec != null -> if (isLight) Color(0xFF86EFAC) else Color(0xFF16A34A).copy(alpha = 0.5f)
                                    matchedConf?.isHadir == true -> if (isLight) Color(0xFF5EEAD4) else Color(0xFF0D9488).copy(alpha = 0.5f)
                                    idx % 3 == 0 -> if (isLight) Color(0xFF99F6E4) else MaterialTheme.colorScheme.outlineVariant
                                    idx % 3 == 1 -> if (isLight) Color(0xFFDDD6FE) else MaterialTheme.colorScheme.outlineVariant
                                    else -> if (isLight) Color(0xFFFDE68A) else MaterialTheme.colorScheme.outlineVariant
                                }
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = rowBg),
                                    border = BorderStroke(1.dp, rowBorder)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = "${idx + 1}.",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = indigoPrimary
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(st.name, fontSize = 13.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(
                                                    text = "$distLabel • ${st.classGrade.ifBlank { "-" }} • ${st.dormitory.ifBlank { "-" }}",
                                                    fontSize = 10.5.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                if (incomingSwap != null) {
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = Color(0xFFEDE9FE),
                                                        modifier = Modifier.testTag("badge_manual_swapped_in_${st.id}")
                                                    ) {
                                                        Text(
                                                            text = if (isEn) {
                                                                "Moved from ${incomingSwap.fromSessionTitle}"
                                                            } else {
                                                                "Pindahan dari ${incomingSwap.fromSessionTitle}"
                                                            },
                                                            fontSize = 9.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF6D28D9),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                                if (matchedConf != null) {
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = if (matchedConf.isHadir) Color(0xFFDCFCE7) else Color(0xFFFEF3C7),
                                                        modifier = Modifier.testTag("badge_visit_confirmed_${st.id}")
                                                    ) {
                                                        val who = listOf(matchedConf.visitorRelation, matchedConf.visitorName)
                                                            .filter { it.isNotBlank() }
                                                            .joinToString(": ")
                                                        val etaSuffix = matchedConf.estimatedArrivalTime.takeIf { it.isNotBlank() }
                                                            ?.let { " • $it" }
                                                            .orEmpty()
                                                        Text(
                                                            text = if (matchedConf.isHadir) {
                                                                if (isEn) "Confirmed Hadir ($who$etaSuffix)" else "Sudah Konfirmasi Hadir ($who$etaSuffix)"
                                                            } else {
                                                                if (isEn) "Unable to Attend" else "Konfirmasi Berhalangan"
                                                            },
                                                            fontSize = 9.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (matchedConf.isHadir) Color(0xFF15803D) else Color(0xFFB45309),
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            if (canSwap) {
                                                OutlinedButton(
                                                    onClick = { swapTargetStudent = st },
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("btn_manual_swap_${st.id}")
                                                ) {
                                                    Icon(
                                                        Icons.Default.SwapHoriz,
                                                        contentDescription = if (isEn) "Swap Session" else "Tukar Sesi",
                                                        tint = indigoPrimary,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Text(
                                                        text = if (isEn) "Swap" else "Tukar",
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = indigoPrimary
                                                    )
                                                }
                                            }
                                            if (matchedRec != null) {
                                                Surface(
                                                    onClick = { onDeleteVisitRecord(matchedRec) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = Color(0xFFDCFCE7),
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                ) {
                                                    Box(
                                                        contentAlignment = Alignment.Center,
                                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                                    ) {
                                                        Text(
                                                            text = "✓ ${timeFmt.format(Date(matchedRec.checkedInAt))}",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF15803D)
                                                        )
                                                    }
                                                }
                                            } else {
                                                OutlinedButton(
                                                    onClick = { triggerCheckIn(st, VisitRecord.METHOD_MANUAL) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                    modifier = Modifier.heightIn(min = 48.dp)
                                                ) {
                                                    Text(
                                                        text = if (isEn) "Mark Present" else "Hadir Manual",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = tealPrimary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }

                            if (swappedOutPairs.isNotEmpty()) {
                                item(key = "manual_swapped_out_hdr") {
                                    Text(
                                        text = if (isEn) {
                                            "Moved to Another Session (${swappedOutPairs.size}):"
                                        } else {
                                            "Dipindah ke Sesi Lain (${swappedOutPairs.size}):"
                                        },
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF6D28D9),
                                        modifier = Modifier.padding(top = 6.dp)
                                    )
                                }
                                itemsIndexed(swappedOutPairs, key = { _, pair -> "manual_out_${pair.first.id}" }) { _, pair ->
                                    val st = pair.first
                                    val swap = pair.second
                                    val canRevert = onRevertSessionSwap != null && VisitHelper.canWaliSwapStudent(
                                        student = st,
                                        isAdmin = isAdmin,
                                        currentUsername = currentUsername,
                                        currentWaliName = waliName,
                                        isAnakSuperAdmin = isAnakSuperAdmin,
                                        isAnakAdminSekolah = isAnakAdminSekolah
                                    )
                                    Card(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("card_manual_swapped_out_${st.id}"),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFF5F3FF)),
                                        border = BorderStroke(1.dp, Color(0xFFDDD6FE))
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 10.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                                Text(st.name, fontSize = 12.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                                Text(
                                                    text = if (isEn) {
                                                        "→ ${swap.toSessionTitle}" + if (swap.reason.isNotBlank()) " • ${swap.reason}" else ""
                                                    } else {
                                                        "→ Dipindah ke: ${swap.toSessionTitle}" + if (swap.reason.isNotBlank()) " • ${swap.reason}" else ""
                                                    },
                                                    fontSize = 10.5.sp,
                                                    color = Color(0xFF5B21B6),
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                            if (canRevert) {
                                                OutlinedButton(
                                                    onClick = { onRevertSessionSwap?.invoke(swap) },
                                                    shape = RoundedCornerShape(8.dp),
                                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("btn_manual_revert_swap_${st.id}")
                                                ) {
                                                    Icon(Icons.Default.Restore, contentDescription = null, tint = Color(0xFF6D28D9), modifier = Modifier.size(14.dp))
                                                    Spacer(modifier = Modifier.width(4.dp))
                                                    Text(if (isEn) "Restore" else "Kembalikan", fontSize = 10.5.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6D28D9))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showBarcodeScanner && selectedSession != null) {
        BarcodeScannerDialog(
            femaleStudents = students,
            onScanned = { scannedCode ->
                val visitQr = VisitHelper.parseVisitBarcodePayload(scannedCode)
                if (visitQr != null) {
                    val matchedStudent = students.firstOrNull { st ->
                        (visitQr.studentId > 0L && st.id == visitQr.studentId) ||
                            (visitQr.studentNik.isNotBlank() && com.example.util.StudentCsvParser.cleanDigitsOnly(st.nik) == visitQr.studentNik)
                    }
                    if (matchedStudent == null) {
                        scannerFeedback = ScannerFloatingFeedback(
                            id = System.nanoTime(),
                            status = ScannerFeedbackStatus.ERROR,
                            title = if (isEn) "Visit Pass Student Not Found" else "Barcode Kunjungan Tidak Cocok",
                            subtitle = if (isEn) "Code \"$scannedCode\" does not match any student" else "Kode \"$scannedCode\" tidak cocok dengan data siswa sekolah ini"
                        )
                    } else {
                        val isAllowed = VisitHelper.isStudentAllowedInSession(
                            session = selectedSession,
                            student = matchedStudent,
                            swaps = visitSessionSwaps,
                            allSessions = sortedSessions
                        )
                        if (!isAllowed) {
                            rejectOutOfSessionStudent(matchedStudent)
                        } else if (visitQr.sessionId > 0L && visitQr.sessionId != selectedSession.id) {
                            val qrSessTitle = sortedSessions.firstOrNull { it.id == visitQr.sessionId }?.title
                            val reasonMsg = if (isEn) {
                                "QR pass belongs to ${qrSessTitle ?: "another session"}, not ${selectedSession.title}. Please show the latest barcode in Parent Portal."
                            } else {
                                "Barcode QR ini berasal dari ${qrSessTitle ?: "sesi lain"}, bukan untuk ${selectedSession.title}. Gunakan barcode terbaru di Portal Orang Tua."
                            }
                            rejectOutOfSessionStudent(matchedStudent, customReason = reasonMsg)
                        } else {
                            val conf = VisitHelper.findEffectiveConfirmationForSession(
                                confirmations = visitConfirmations,
                                session = selectedSession,
                                student = matchedStudent,
                                swaps = visitSessionSwaps,
                                targetDayStart = selectedVisitDateMillis
                            ) ?: visitConfirmations.firstOrNull {
                                it.sessionId == visitQr.sessionId && it.studentId == matchedStudent.id
                            }
                            val confRel = conf?.visitorRelation?.takeIf { it.isNotBlank() }
                            val confName = conf?.visitorName?.takeIf { it.isNotBlank() }
                            triggerCheckIn(
                                student = matchedStudent,
                                method = VisitRecord.METHOD_BARCODE,
                                visitorRelationOverride = confRel,
                                visitorNameOverride = confName
                            )
                        }
                    }
                } else {
                    val matched = StudentClassifier.findMatchingStudent(students, scannedCode)
                    if (matched == null) {
                        scannerFeedback = ScannerFloatingFeedback(
                            id = System.nanoTime(),
                            status = ScannerFeedbackStatus.ERROR,
                            title = if (isEn) "Card Not Found" else "Kartu Tidak Dikenal",
                            subtitle = if (isEn) "Code \"$scannedCode\" is not registered in this school" else "Kode \"$scannedCode\" tidak ditemukan di data sekolah"
                        )
                    } else {
                        triggerCheckIn(matched, VisitRecord.METHOD_BARCODE)
                    }
                }
            },
            onDismiss = {
                showBarcodeScanner = false
                scannerFeedback = null
            },
            dialogTitle = if (isEn) "Scan Parent Visit Check-in" else "Scan Barcode Kehadiran Kunjungan",
            dialogSubtitle = if (isEn) {
                "Session: ${selectedSession.title} • Camera stays active"
            } else {
                "Sesi: ${selectedSession.title} • Kamera tetap aktif untuk antrean tamu"
            },
            quickPickTitle = if (isEn) "Quick Pick Student (${students.size}):" else "Pilih Cepat Siswa (${students.size}):",
            searchPlaceholder = if (isEn) "Search name, class, district, or NIK..." else "Cari nama, kelas, kecamatan, atau NIK...",
            emptyListMessage = if (isEn) "No students registered in this school yet." else "Belum ada data siswa terdaftar.",
            accentColor = tealPrimary,
            accentBgColor = tealLight,
            cardBgColor = Color(0xFFF0FDFA),
            avatarBgColor = Color(0xFF99F6E4),
            avatarTextColor = tealPrimary,
            titleTextColor = Color(0xFF134E4A),
            continuousScan = true,
            sessionParticipantCount = sessionRecordsForDate.size,
            floatingFeedback = scannerFeedback
        )
    }

    rejectedSessionNotice?.let { (noticeTitle, noticeBody) ->
        AlertDialog(
            onDismissRequest = { rejectedSessionNotice = null },
            modifier = Modifier.testTag("dialog_visit_session_rejected"),
            icon = { Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFDC2626)) },
            title = {
                Text(
                    text = noticeTitle,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF991B1B)
                )
            },
            text = {
                Text(text = noticeBody)
            },
            confirmButton = {
                Button(
                    onClick = { rejectedSessionNotice = null },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_dismiss_visit_session_rejected")
                ) {
                    Text(if (isEn) "Understood" else "Mengerti", fontWeight = FontWeight.Bold)
                }
            }
        )
    }

    pendingPdfAction?.let { action ->
        val sess = selectedSession
        if (sess != null) {
            RewardAdDeclarationDialog(
                title = if (isEn) "Manual Visit Attendance PDF" else "PDF Daftar Hadir Kunjungan",
                actionDescription = if (isEn) {
                    "generate the Manual Attendance Sheet PDF for ${sess.title}"
                } else {
                    "membuat PDF Daftar Hadir Manual Kunjungan untuk ${sess.title}"
                },
                confirmButtonText = if (isEn) "Watch & Generate PDF" else "Tonton & Buat PDF",
                onConfirmWatchAd = {
                    pendingPdfAction = null
                    TopOnAdManager.showRewardAdForPdfReport(context) {
                        val file = PdfReportGenerator.generateVisitManualRosterPdf(
                            context = context,
                            session = sess,
                            scheduledStudents = filteredManualRoster,
                            existingRecords = sessionRecordsForDate,
                            targetDateMillis = selectedVisitDateMillis,
                            waliName = waliName,
                            schoolProfile = schoolProfile,
                            selectedDistrictFilter = selectedDistrictFilter,
                            visitConfirmations = visitConfirmations
                        )
                        if (file == null) {
                            Toast.makeText(
                                context,
                                if (isEn) "Failed to generate PDF roster." else "Gagal membuat PDF daftar hadir.",
                                Toast.LENGTH_SHORT
                            ).show()
                        } else {
                            when (action) {
                                VisitPdfExportAction.PRINT -> {
                                    PdfReportGenerator.printPdfWithSystemPrintManager(
                                        context = context,
                                        pdfFile = file,
                                        jobName = "Daftar Hadir Kunjungan - ${sess.title}"
                                    )
                                }
                                VisitPdfExportAction.OPEN -> {
                                    PdfReportGenerator.openPdfFile(context, file)
                                }
                                VisitPdfExportAction.SHARE -> {
                                    PdfReportGenerator.shareFastingPdf(
                                        context = context,
                                        pdfFile = file,
                                        subject = "Daftar Hadir Kunjungan - ${sess.title}",
                                        text = if (isEn) {
                                            "Attached is the Parent Visit Manual Attendance Roster (${sess.title}, ${filteredManualRoster.size} students)."
                                        } else {
                                            "Terlampir Daftar Hadir Manual Kunjungan Orang Tua (${sess.title}, ${filteredManualRoster.size} siswa)."
                                        }
                                    )
                                }
                            }
                        }
                    }
                },
                onDismiss = { pendingPdfAction = null }
            )
        } else {
            pendingPdfAction = null
        }
    }

    val swapStudent = swapTargetStudent
    val activeSess = selectedSession
    if (swapStudent != null && activeSess != null && onSwapStudentSession != null) {
        val priorRec = visitRecords
            .filter { it.sessionId == activeSess.id }
            .let { VisitHelper.findVisitForStudent(it, swapStudent) }
        val existingIncoming = VisitHelper.findIncomingSwapToSession(activeSess.id, swapStudent, visitSessionSwaps)
        VisitSessionSwapDialog(
            student = swapStudent,
            currentSession = activeSess,
            allSessions = sortedSessions,
            priorRecordInCurrentSession = priorRec,
            existingIncomingSwap = existingIncoming,
            onConfirmSwap = { targetSession, reason, clearPrior ->
                swapTargetStudent = null
                onSwapStudentSession(swapStudent, activeSess, targetSession, reason, clearPrior)
            },
            onRevertSwap = if (onRevertSessionSwap != null) {
                { swap ->
                    swapTargetStudent = null
                    onRevertSessionSwap(swap)
                }
            } else null,
            onDismiss = { swapTargetStudent = null }
        )
    }
}
