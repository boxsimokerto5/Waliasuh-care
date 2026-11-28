package com.example.ui.dialogs

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.ExpandLess
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.ChildStudent
import com.example.data.model.FastingRecord
import com.example.data.model.HaidRecord
import com.example.data.model.MedicalRecord
import com.example.data.model.SchoolProfile
import com.example.data.model.ShiftHandoverHelper
import com.example.data.model.ShiftHandoverPayload
import com.example.data.model.ShiftHandoverReport
import com.example.data.model.ShiftMessage
import com.example.data.model.WaliAccount
import com.example.data.model.WaliScheduleEntry
import com.example.data.model.WaliScheduleHelper
import com.example.data.model.WaliShiftCode
import com.example.ui.components.ConfigureEdgeToEdgeDialogWindow
import com.example.ui.components.rememberEdgeToEdgeDialogSafeInsets
import com.example.util.TopOnAdManager
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SerahTerimaShiftSheet(
    isEn: Boolean,
    reports: List<ShiftHandoverReport>,
    schoolProfile: SchoolProfile,
    initialMonthKey: String,
    initialDay: Int,
    allScheduleEntries: List<WaliScheduleEntry>,
    shiftCodes: List<WaliShiftCode>,
    students: List<ChildStudent>,
    medicalRecords: List<MedicalRecord>,
    fastingRecords: List<FastingRecord>,
    haidRecords: List<HaidRecord> = emptyList(),
    shiftMessages: List<ShiftMessage>,
    waliAccounts: List<WaliAccount>,
    currentUsername: String?,
    currentWaliName: String,
    onSyncOnline: (() -> Unit) -> Unit,
    onSaveReport: (
        existing: ShiftHandoverReport?,
        monthKey: String,
        day: Int,
        handoverType: String,
        status: String,
        title: String,
        schoolName: String,
        serviceUnit: String,
        dateLabel: String,
        handoverTime: String,
        fromShiftLabel: String,
        toShiftLabel: String,
        totalStudents: Int,
        presentStudents: Int,
        sickStudentsCount: Int,
        fastingStudentsCount: Int,
        payload: ShiftHandoverPayload,
        onDone: (Boolean, String, ShiftHandoverReport?) -> Unit
    ) -> Unit,
    onDeleteReport: (ShiftHandoverReport, (Boolean, String) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var editingExistingId by rememberSaveable { mutableStateOf<Long?>(null) }
    var newDraftCandidate by remember { mutableStateOf<ShiftHandoverReport?>(null) }
    var createMonthKey by rememberSaveable { mutableStateOf(initialMonthKey) }
    var createDay by rememberSaveable {
        mutableIntStateOf(initialDay.coerceIn(1, WaliScheduleHelper.daysInMonth(initialMonthKey)))
    }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var statusFilter by rememberSaveable { mutableStateOf("ALL") } // ALL, DRAFT, FINAL
    var isSyncingNow by remember { mutableStateOf(false) }
    var pendingDeleteReport by remember { mutableStateOf<ShiftHandoverReport?>(null) }

    val liveEditingReport = remember(editingExistingId, reports) {
        editingExistingId?.let { targetId -> reports.firstOrNull { it.id == targetId } }
    }
    if (editingExistingId != null && liveEditingReport == null) {
        editingExistingId = null
    }

    Dialog(
        onDismissRequest = {
            if (liveEditingReport != null || newDraftCandidate != null) {
                editingExistingId = null
                newDraftCandidate = null
            } else {
                onDismiss()
            }
        },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f
        ConfigureEdgeToEdgeDialogWindow(
            lightStatusBars = false,
            lightNavigationBars = isLight,
            adjustSoftInput = true
        )

        val editorReport = liveEditingReport ?: newDraftCandidate
        if (editorReport != null) {
            SerahTerimaShiftEditor(
                initialReport = editorReport,
                isExistingRecord = liveEditingReport != null,
                isEn = isEn,
                schoolProfile = schoolProfile,
                allScheduleEntries = allScheduleEntries,
                shiftCodes = shiftCodes,
                students = students,
                medicalRecords = medicalRecords,
                fastingRecords = fastingRecords,
                haidRecords = haidRecords,
                shiftMessages = shiftMessages,
                waliAccounts = waliAccounts,
                currentUsername = currentUsername,
                currentWaliName = currentWaliName,
                onSaveReport = { existing, mKey, dayVal, hType, st, titleStr, sName, sUnit, dLabel, hTime, fromLbl, toLbl, tot, pres, sickC, fastC, payloadObj, cb ->
                    onSaveReport(
                        existing,
                        mKey,
                        dayVal,
                        hType,
                        st,
                        titleStr,
                        sName,
                        sUnit,
                        dLabel,
                        hTime,
                        fromLbl,
                        toLbl,
                        tot,
                        pres,
                        sickC,
                        fastC,
                        payloadObj
                    ) { ok, msg, saved ->
                        if (ok && saved != null) {
                            editingExistingId = saved.id
                            newDraftCandidate = null
                        }
                        cb(ok, msg, saved)
                    }
                },
                onBack = {
                    editingExistingId = null
                    newDraftCandidate = null
                }
            )
            return@Dialog
        }

        BackHandler { onDismiss() }

        val safeInsets = rememberEdgeToEdgeDialogSafeInsets()
        val draftReports = remember(reports) {
            reports.filter { it.status.equals(ShiftHandoverHelper.STATUS_DRAFT, ignoreCase = true) }
        }
        val finalReports = remember(reports) {
            reports.filter { it.status.equals(ShiftHandoverHelper.STATUS_FINAL, ignoreCase = true) }
        }
        val filteredReports = remember(reports, searchQuery, statusFilter) {
            val q = searchQuery.trim().lowercase()
            reports.filter { item ->
                val matchesFilter = when (statusFilter) {
                    ShiftHandoverHelper.STATUS_DRAFT -> item.status.equals(ShiftHandoverHelper.STATUS_DRAFT, ignoreCase = true)
                    ShiftHandoverHelper.STATUS_FINAL -> item.status.equals(ShiftHandoverHelper.STATUS_FINAL, ignoreCase = true)
                    else -> true
                }
                if (!matchesFilter) return@filter false
                if (q.isBlank()) return@filter true
                item.title.lowercase().contains(q) ||
                    item.dateLabel.lowercase().contains(q) ||
                    item.fromShiftLabel.lowercase().contains(q) ||
                    item.toShiftLabel.lowercase().contains(q) ||
                    item.authorName.lowercase().contains(q) ||
                    item.lastEditedBy.lowercase().contains(q) ||
                    item.payloadJson.lowercase().contains(q)
            }
        }
        val suggestedType = remember { ShiftHandoverHelper.suggestHandoverTypeForHour() }
        val createMaxDays = remember(createMonthKey) { WaliScheduleHelper.daysInMonth(createMonthKey) }
        val safeCreateDay = createDay.coerceIn(1, createMaxDays)

        fun launchNewDraft(type: String) {
            TopOnAdManager.onUserActionClick(context)
            val (draftReport, _) = ShiftHandoverHelper.buildAutoPopulatedDraft(
                schoolProfile = schoolProfile,
                monthKey = createMonthKey,
                day = safeCreateDay,
                handoverType = type,
                allScheduleEntries = allScheduleEntries,
                shiftCodes = shiftCodes,
                students = students,
                medicalRecords = medicalRecords,
                fastingRecords = fastingRecords,
                shiftMessages = shiftMessages,
                authorUsername = currentUsername.orEmpty(),
                authorName = currentWaliName,
                haidRecords = haidRecords
            )
            editingExistingId = null
            newDraftCandidate = draftReport
        }

        val pageBg = if (isLight) Color(0xFFF3FAF9) else MaterialTheme.colorScheme.background
        val headerBrush = if (isLight) {
            Brush.horizontalGradient(listOf(Color(0xFF0F766E), Color(0xFF0284C7), Color(0xFF4338CA)))
        } else {
            Brush.horizontalGradient(listOf(Color(0xFF115E59), Color(0xFF075985), Color(0xFF312E81)))
        }
        val searchBg = if (isLight) Color(0xFFE6FFFA) else MaterialTheme.colorScheme.surfaceVariant
        val searchBorder = if (isLight) Color(0xFF99F6E4) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)

        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = pageBg,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(headerBrush),
                    contentAlignment = Alignment.Center
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 680.dp)
                            .windowInsetsPadding(safeInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                            .padding(start = 12.dp, end = 6.dp, top = 8.dp, bottom = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = Color.White,
                            border = BorderStroke(1.5.dp, Color(0xFF99F6E4)),
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.SwapHoriz,
                                    contentDescription = null,
                                    tint = Color(0xFF0F766E),
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEn) "Shift Handover Report" else "Serah Terima Shift",
                                fontSize = 17.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = buildString {
                                    append(schoolProfile.shortName.ifBlank { schoolProfile.schoolName })
                                    append(" • ")
                                    append(if (isEn) "${reports.size} reports" else "${reports.size} laporan")
                                    if (draftReports.isNotEmpty()) {
                                        append(" • ${draftReports.size} draft")
                                    }
                                },
                                fontSize = 11.sp,
                                color = Color(0xFFCCFBF1),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        IconButton(
                            onClick = {
                                if (!isSyncingNow) {
                                    isSyncingNow = true
                                    onSyncOnline {
                                        isSyncingNow = false
                                        Toast.makeText(
                                            context,
                                            if (isEn) "Handover reports synced." else "Laporan serah terima tersinkron.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                    }
                                }
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_handover_sync_pocketbase")
                        ) {
                            if (isSyncingNow) {
                                CircularProgressIndicator(
                                    color = Color.White,
                                    modifier = Modifier.size(20.dp),
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.CloudSync,
                                    contentDescription = if (isEn) "Sync PocketBase" else "Sinkronkan PocketBase",
                                    tint = Color.White
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_close_serah_terima_shift")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = if (isEn) "Close" else "Tutup",
                                tint = Color.White
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .windowInsetsPadding(safeInsets.only(WindowInsetsSides.Horizontal)),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 680.dp)
                        .testTag("list_serah_terima_shift"),
                    contentPadding = PaddingValues(
                        start = 12.dp,
                        end = 12.dp,
                        top = 8.dp,
                        bottom = 20.dp
                    ),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Quick Resume Draft Banner (jika ada draft yg belum diselesaikan)
                    if (draftReports.isNotEmpty()) {
                        val latestDraft = draftReports.maxByOrNull { it.updatedAt } ?: draftReports.first()
                        item(key = "resume_draft_banner") {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isLight) Color(0xFFFFFBEB) else MaterialTheme.colorScheme.surfaceVariant,
                                border = BorderStroke(1.dp, Color(0xFFFCD34D)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("card_resume_latest_handover_draft")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(9.dp),
                                        color = Color(0xFFF59E0B).copy(alpha = 0.18f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.EditNote,
                                            contentDescription = null,
                                            tint = Color(0xFFB45309),
                                            modifier = Modifier
                                                .padding(7.dp)
                                                .size(20.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isEn) {
                                                "${draftReports.size} Draft Waiting"
                                            } else {
                                                "${draftReports.size} Draft Belum Selesai"
                                            },
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isLight) Color(0xFF92400E) else Color(0xFFFCD34D)
                                        )
                                        Text(
                                            text = "${latestDraft.title} • ${latestDraft.dateLabel}",
                                            fontSize = 11.sp,
                                            color = if (isLight) Color(0xFF78350F) else MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Button(
                                        onClick = {
                                            TopOnAdManager.onUserActionClick(context)
                                            newDraftCandidate = null
                                            editingExistingId = latestDraft.id
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                                        shape = RoundedCornerShape(9.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("btn_resume_latest_draft")
                                    ) {
                                        Text(
                                            text = if (isEn) "Resume" else "Lanjutkan",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Quick Create Card (ringkas & bernuansa pastel teal)
                    item(key = "quick_create_card") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isLight) Color(0xFFF0FDFA) else MaterialTheme.colorScheme.surface,
                            border = BorderStroke(
                                1.dp,
                                if (isLight) Color(0xFF99F6E4) else Color(0xFF0F766E).copy(alpha = 0.4f)
                            ),
                            shadowElevation = 1.dp,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(7.dp),
                                        color = Color(0xFF0F766E).copy(alpha = 0.14f)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            tint = Color(0xFF0F766E),
                                            modifier = Modifier
                                                .padding(4.dp)
                                                .size(16.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isEn) {
                                                "Create Handover (Auto-Fill)"
                                            } else {
                                                "Buat Serah Terima (Otomatis)"
                                            },
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isLight) Color(0xFF0F766E) else Color(0xFF5EEAD4)
                                        )
                                        Text(
                                            text = if (isEn) {
                                                "Pulls shift roster, sick/UKS, leave, RS duty & follow-ups."
                                            } else {
                                                "Tarik petugas, siswa sakit/UKS, izin, jaga RS & pesan shift."
                                            },
                                            fontSize = 10.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }

                                // Target Date Switcher
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isLight) Color.White else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                    border = BorderStroke(
                                        1.dp,
                                        if (isLight) Color(0xFFCCFBF1) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f)
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        IconButton(
                                            onClick = {
                                                if (safeCreateDay > 1) {
                                                    createDay = safeCreateDay - 1
                                                } else {
                                                    val prevMonth = WaliScheduleHelper.shiftMonth(createMonthKey, -1)
                                                    createMonthKey = prevMonth
                                                    createDay = WaliScheduleHelper.daysInMonth(prevMonth)
                                                }
                                            },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("btn_handover_create_prev_day")
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                                contentDescription = if (isEn) "Previous Date" else "Tanggal Sebelumnya",
                                                tint = Color(0xFF0F766E)
                                            )
                                        }
                                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                            Text(
                                                text = if (isEn) "Report Date" else "Tanggal Laporan",
                                                fontSize = 9.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = ShiftHandoverHelper.formatFullIndonesianDate(createMonthKey, safeCreateDay),
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                if (safeCreateDay < createMaxDays) {
                                                    createDay = safeCreateDay + 1
                                                } else {
                                                    val nextMonth = WaliScheduleHelper.shiftMonth(createMonthKey, 1)
                                                    createMonthKey = nextMonth
                                                    createDay = 1
                                                }
                                            },
                                            modifier = Modifier
                                                .size(48.dp)
                                                .testTag("btn_handover_create_next_day")
                                        ) {
                                            Icon(
                                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                contentDescription = if (isEn) "Next Date" else "Tanggal Berikutnya",
                                                tint = Color(0xFF0F766E)
                                            )
                                        }
                                    }
                                }

                                // 4 Quick Transition Buttons (urutan siklus harian: Malam -> Pagi, Pagi -> Sore, Sore -> Malam, Custom)
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        HandoverPresetButton(
                                            label = if (isEn) "Night → Morning" else "Malam → Pagi",
                                            subLabel = "07:00 WIB",
                                            highlighted = suggestedType == ShiftHandoverHelper.TYPE_MALAM_KE_PAGI,
                                            accent = Color(0xFF4338CA),
                                            testTag = "btn_create_handover_malam_pagi",
                                            onClick = { launchNewDraft(ShiftHandoverHelper.TYPE_MALAM_KE_PAGI) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        HandoverPresetButton(
                                            label = if (isEn) "Morning → Afternoon" else "Pagi → Sore",
                                            subLabel = "15:00 WIB",
                                            highlighted = suggestedType == ShiftHandoverHelper.TYPE_PAGI_KE_SORE,
                                            accent = Color(0xFF0F766E),
                                            testTag = "btn_create_handover_pagi_sore",
                                            onClick = { launchNewDraft(ShiftHandoverHelper.TYPE_PAGI_KE_SORE) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        HandoverPresetButton(
                                            label = if (isEn) "Afternoon → Night" else "Sore → Malam",
                                            subLabel = "23:00 WIB",
                                            highlighted = suggestedType == ShiftHandoverHelper.TYPE_SORE_KE_MALAM,
                                            accent = Color(0xFF0284C7),
                                            testTag = "btn_create_handover_sore_malam",
                                            onClick = { launchNewDraft(ShiftHandoverHelper.TYPE_SORE_KE_MALAM) },
                                            modifier = Modifier.weight(1f)
                                        )
                                        HandoverPresetButton(
                                            label = "Custom Shift",
                                            subLabel = if (isEn) "Manual edit" else "Judul & jam bebas",
                                            highlighted = false,
                                            accent = Color(0xFF6D28D9),
                                            testTag = "btn_create_handover_custom",
                                            onClick = { launchNewDraft(ShiftHandoverHelper.TYPE_CUSTOM) },
                                            modifier = Modifier.weight(1f)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Pill Search Bar & Filter Chips (ala Catatan Jurnal & Aturan)
                    item(key = "handover_search_filter") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = RoundedCornerShape(24.dp),
                                color = searchBg,
                                border = BorderStroke(1.dp, searchBorder),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 44.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = if (isLight) Color(0xFF0F766E) else Color(0xFF5EEAD4),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Box(modifier = Modifier.weight(1f)) {
                                        if (searchQuery.isEmpty()) {
                                            Text(
                                                text = if (isEn) {
                                                    "Search title, date, staff, notes..."
                                                } else {
                                                    "Cari judul, tanggal, petugas, atau catatan..."
                                                },
                                                fontSize = 12.5.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.78f),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        BasicTextField(
                                            value = searchQuery,
                                            onValueChange = { searchQuery = it },
                                            singleLine = true,
                                            textStyle = TextStyle(
                                                fontSize = 12.5.sp,
                                                color = MaterialTheme.colorScheme.onSurface
                                            ),
                                            cursorBrush = SolidColor(Color(0xFF0F766E)),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("input_search_handover_reports")
                                        )
                                    }
                                    if (searchQuery.isNotBlank()) {
                                        IconButton(
                                            onClick = { searchQuery = "" },
                                            modifier = Modifier.size(28.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = if (isEn) "Clear search" else "Hapus pencarian",
                                                modifier = Modifier.size(16.dp)
                                            )
                                        }
                                    }
                                }
                            }

                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                FilterChip(
                                    selected = statusFilter == "ALL",
                                    onClick = { statusFilter = "ALL" },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFFCCFBF1),
                                        selectedLabelColor = Color(0xFF0F766E)
                                    ),
                                    label = {
                                        Text(
                                            text = if (isEn) "All (${reports.size})" else "Semua (${reports.size})",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    modifier = Modifier.testTag("chip_handover_filter_all")
                                )
                                FilterChip(
                                    selected = statusFilter == ShiftHandoverHelper.STATUS_DRAFT,
                                    onClick = { statusFilter = ShiftHandoverHelper.STATUS_DRAFT },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFFFEF3C7),
                                        selectedLabelColor = Color(0xFFB45309)
                                    ),
                                    label = {
                                        Text(
                                            text = "Draft (${draftReports.size})",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    modifier = Modifier.testTag("chip_handover_filter_draft")
                                )
                                FilterChip(
                                    selected = statusFilter == ShiftHandoverHelper.STATUS_FINAL,
                                    onClick = { statusFilter = ShiftHandoverHelper.STATUS_FINAL },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFFD1FAE5),
                                        selectedLabelColor = Color(0xFF065F46)
                                    ),
                                    label = {
                                        Text(
                                            text = if (isEn) "Final (${finalReports.size})" else "Selesai (${finalReports.size})",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    },
                                    modifier = Modifier.testTag("chip_handover_filter_final")
                                )
                            }
                        }
                    }

                    // List of Reports or Empty State
                    if (filteredReports.isEmpty()) {
                        item(key = "handover_empty_state") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Schedule,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Text(
                                        text = if (reports.isEmpty()) {
                                            if (isEn) "No shift handover reports yet" else "Belum ada laporan serah terima shift"
                                        } else {
                                            if (isEn) "No matching reports found" else "Tidak ada laporan yang cocok"
                                        },
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.5.sp
                                    )
                                    Text(
                                        text = if (isEn) {
                                            "Tap any shift transition preset above to auto-fill student, leave, and duty roster data."
                                        } else {
                                            "Pilih salah satu tombol pergantian shift di atas untuk membuat laporan otomatis dan siap dibagikan ke WhatsApp."
                                        },
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredReports, key = { it.id }) { report ->
                            ShiftHandoverCard(
                                report = report,
                                haidRecords = haidRecords,
                                isEn = isEn,
                                onEdit = {
                                    TopOnAdManager.onUserActionClick(context)
                                    newDraftCandidate = null
                                    editingExistingId = report.id
                                },
                                onShareWa = {
                                    TopOnAdManager.onUserActionClick(context)
                                    val text = ShiftHandoverHelper.formatWhatsAppReport(
                                        report = report,
                                        allScheduleEntries = allScheduleEntries,
                                        shiftCodes = shiftCodes,
                                        haidRecords = haidRecords
                                    )
                                    shareHandoverToWhatsApp(context, text, isEn)
                                },
                                onCopy = {
                                    val text = ShiftHandoverHelper.formatWhatsAppReport(
                                        report = report,
                                        allScheduleEntries = allScheduleEntries,
                                        shiftCodes = shiftCodes,
                                        haidRecords = haidRecords
                                    )
                                    copyHandoverText(context, text, isEn)
                                },
                                onDelete = { pendingDeleteReport = report }
                            )
                        }
                    }

                    item(key = "handover_bottom_safe_spacer") {
                        Spacer(
                            modifier = Modifier.windowInsetsPadding(
                                safeInsets.only(WindowInsetsSides.Bottom)
                            )
                        )
                    }
                }
            }
        }

        pendingDeleteReport?.let { toDelete ->
            AlertDialog(
                onDismissRequest = { pendingDeleteReport = null },
                title = {
                    Text(
                        text = if (isEn) "Delete Handover Report?" else "Hapus Laporan Serah Terima?",
                        fontWeight = FontWeight.Bold
                    )
                },
                text = {
                    Text(
                        text = if (isEn) {
                            "Remove \"${toDelete.title}\" (${toDelete.dateLabel}) across devices?"
                        } else {
                            "Hapus laporan \"${toDelete.title}\" (${toDelete.dateLabel})? Perubahan akan disinkronkan ke server PocketBase."
                        },
                        fontSize = 13.sp
                    )
                },
                confirmButton = {
                    Button(
                        onClick = {
                            onDeleteReport(toDelete) { _, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                            pendingDeleteReport = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.testTag("btn_confirm_delete_handover")
                    ) {
                        Text(if (isEn) "Delete" else "Hapus")
                    }
                },
                dismissButton = {
                    TextButton(onClick = { pendingDeleteReport = null }) {
                        Text(if (isEn) "Cancel" else "Batal")
                    }
                }
            )
        }
    }
}

@Composable
private fun HandoverPresetButton(
    label: String,
    subLabel: String,
    highlighted: Boolean,
    accent: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(11.dp),
        color = if (highlighted) accent else if (isLight) Color.White else accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, if (highlighted) accent else accent.copy(alpha = 0.38f)),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = label,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = if (highlighted) Color.White else accent,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subLabel,
                fontSize = 10.sp,
                color = if (highlighted) Color.White.copy(alpha = 0.9f) else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ShiftHandoverCard(
    report: ShiftHandoverReport,
    haidRecords: List<HaidRecord>,
    isEn: Boolean,
    onEdit: () -> Unit,
    onShareWa: () -> Unit,
    onCopy: () -> Unit,
    onDelete: () -> Unit
) {
    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val isDraft = report.status.equals(ShiftHandoverHelper.STATUS_DRAFT, ignoreCase = true)
    var isExpanded by remember(report.id) { mutableStateOf(false) }
    val payload = remember(report.id, report.payloadJson) {
        ShiftHandoverHelper.parsePayload(report.payloadJson)
    }
    val effectiveHaidCount = remember(payload.haidStudentsCount, haidRecords, report.monthKey, report.day) {
        payload.haidStudentsCount ?: ShiftHandoverHelper.countActiveHaidForDate(
            haidRecords = haidRecords,
            monthKey = report.monthKey,
            day = report.day
        )
    }
    val updatedLabel = remember(report.updatedAt) {
        runCatching {
            SimpleDateFormat("dd MMM • HH:mm", Locale("id", "ID")).format(Date(report.updatedAt))
        }.getOrDefault("")
    }
    val normalizedType = remember(report.handoverType) {
        ShiftHandoverHelper.normalizeType(report.handoverType)
    }
    val compactTitle = remember(normalizedType, report.title, isEn) {
        when (normalizedType) {
            ShiftHandoverHelper.TYPE_MALAM_KE_PAGI -> if (isEn) "Night → Morning" else "Malam → Pagi"
            ShiftHandoverHelper.TYPE_PAGI_KE_SORE -> if (isEn) "Morning → Afternoon" else "Pagi → Sore"
            ShiftHandoverHelper.TYPE_SORE_KE_MALAM -> if (isEn) "Afternoon → Night" else "Sore → Malam"
            else -> report.title
        }
    }
    val typeAccent = when (normalizedType) {
        ShiftHandoverHelper.TYPE_MALAM_KE_PAGI -> Color(0xFF4338CA)
        ShiftHandoverHelper.TYPE_PAGI_KE_SORE -> Color(0xFF0F766E)
        ShiftHandoverHelper.TYPE_SORE_KE_MALAM -> Color(0xFF0284C7)
        else -> Color(0xFF6D28D9)
    }
    val cardContainerColor = when {
        !isLight -> MaterialTheme.colorScheme.surface
        isDraft -> Color(0xFFFFFBEB)
        normalizedType == ShiftHandoverHelper.TYPE_MALAM_KE_PAGI -> Color(0xFFF5F7FF)
        normalizedType == ShiftHandoverHelper.TYPE_SORE_KE_MALAM -> Color(0xFFF0F9FF)
        else -> Color(0xFFF2FBF8)
    }
    val cardBorderColor = when {
        isDraft -> Color(0xFFFCD34D)
        isLight -> typeAccent.copy(alpha = 0.28f)
        else -> typeAccent.copy(alpha = 0.45f)
    }

    Surface(
        shape = RoundedCornerShape(13.dp),
        color = cardContainerColor,
        border = BorderStroke(1.dp, cardBorderColor),
        shadowElevation = 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_handover_report_${report.id}")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Header super ringkas — klik di mana saja pada header untuk buka/tutup detail
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clickable { isExpanded = !isExpanded }
                    .padding(horizontal = 10.dp, vertical = 8.dp)
                    .testTag("header_handover_report_${report.id}"),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isDraft) Color(0xFFFEF3C7) else Color(0xFFD1FAE5)
                    ) {
                        Text(
                            text = if (isDraft) "DRAFT" else if (isEn) "FINAL" else "SELESAI",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = if (isDraft) Color(0xFFB45309) else Color(0xFF065F46),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    Text(
                        text = compactTitle,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isLight) typeAccent else Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = report.handoverTime,
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = typeAccent
                    )
                    Icon(
                        imageVector = if (isExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = if (isExpanded) {
                            if (isEn) "Collapse handover detail" else "Tutup detail serah terima"
                        } else {
                            if (isEn) "Expand handover detail" else "Buka detail serah terima"
                        },
                        tint = typeAccent,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Text(
                    text = "${report.dateLabel} • ${report.authorName.ifBlank { "Wali Asuh" }}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            AnimatedVisibility(
                visible = isExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 12.dp, end = 12.dp, bottom = 12.dp)
                        .testTag("card_handover_detail_${report.id}"),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                    Text(
                        text = report.title,
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = "${report.dateLabel} • ${report.fromShiftLabel} → ${report.toShiftLabel}",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatPill("Total ${report.totalStudents}", Color(0xFF334155))
                        StatPill("Hadir ${report.presentStudents}", Color(0xFF0F766E))
                        StatPill("Sakit ${report.sickStudentsCount}", Color(0xFFDC2626))
                        StatPill("Puasa ${report.fastingStudentsCount}", Color(0xFF0369A1))
                        StatPill("Haid $effectiveHaidCount", Color(0xFFBE185D))
                        if (payload.leaveEntries.isNotEmpty()) {
                            StatPill("Izin Wali ${payload.leaveEntries.size}", Color(0xFFB45309))
                        }
                        if (payload.outsideDutyStaff.isNotEmpty()) {
                            StatPill("Jaga RS ${payload.outsideDutyStaff.size}", Color(0xFF4338CA))
                        }
                    }

                    if (payload.followUpNotes.isNotBlank()) {
                        Text(
                            text = "📝 ${payload.followUpNotes.trim()}",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 3,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = buildString {
                            append(if (isEn) "Author: " else "Penyusun: ")
                            append(report.authorName.ifBlank { "Wali Asuh" })
                            if (report.lastEditedBy.isNotBlank() && report.lastEditedBy != report.authorName) {
                                append(" • ")
                                append(if (isEn) "Edited: " else "Edit: ")
                                append(report.lastEditedBy)
                            }
                            if (updatedLabel.isNotBlank()) {
                                append(" ($updatedLabel)")
                            }
                        },
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onEdit,
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isDraft) Color(0xFFD97706) else Color(0xFF0F766E)
                            ),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_edit_handover_${report.id}")
                        ) {
                            Icon(Icons.Default.EditNote, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isDraft) {
                                    if (isEn) "Continue Draft" else "Lanjutkan Draft"
                                } else {
                                    if (isEn) "Edit" else "Edit"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        OutlinedButton(
                            onClick = onShareWa,
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_share_wa_handover_${report.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                tint = Color(0xFF15803D),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "WA",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF15803D)
                            )
                        }

                        IconButton(
                            onClick = onCopy,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_copy_handover_${report.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = if (isEn) "Copy report" else "Salin teks laporan",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("btn_delete_handover_${report.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = if (isEn) "Delete report" else "Hapus laporan",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatPill(text: String, color: Color) {
    Surface(
        shape = RoundedCornerShape(7.dp),
        color = color.copy(alpha = 0.1f)
    ) {
        Text(
            text = text,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            color = color,
            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
        )
    }
}
