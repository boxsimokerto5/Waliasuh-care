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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDatePickerState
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.SchoolProfile
import com.example.data.model.WaliScheduleEntry
import com.example.data.model.WaliScheduleHelper
import com.example.data.model.WaliShiftCode
import com.example.data.model.WaliShiftSwapHelper
import com.example.data.model.WaliShiftSwapLog
import com.example.ui.components.ConfigureEdgeToEdgeDialogWindow
import com.example.ui.components.rememberEdgeToEdgeDialogSafeInsets
import com.example.util.DateUtils
import com.example.util.i18n.LocalAppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TukarShiftWaliSheet(
    isEn: Boolean,
    schoolProfile: SchoolProfile,
    initialMonthKey: String,
    initialDay: Int,
    allScheduleEntries: List<WaliScheduleEntry>,
    shiftCodes: List<WaliShiftCode>,
    swapLogs: List<WaliShiftSwapLog>,
    canManageSchedule: Boolean,
    onExecuteSwap: (
        leftEntry: WaliScheduleEntry,
        leftDay: Int,
        rightEntry: WaliScheduleEntry,
        rightDay: Int,
        movePinnedTasks: Boolean,
        reason: String,
        onDone: (Boolean) -> Unit
    ) -> Unit,
    onUndoSwap: (WaliShiftSwapLog, onDone: (Boolean) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val effectiveCodes = remember(shiftCodes, schoolProfile.tenantCode) {
        shiftCodes.ifEmpty { WaliScheduleHelper.defaultShiftCodes(schoolProfile.tenantCode) }
    }
    val shiftMap = remember(effectiveCodes, schoolProfile.tenantCode) {
        WaliScheduleHelper.buildShiftMap(effectiveCodes, schoolProfile.tenantCode)
    }

    var isCrossDate by remember { mutableStateOf(false) }
    var leftMonthKey by remember(initialMonthKey) { mutableStateOf(initialMonthKey) }
    var leftDay by remember(initialMonthKey, initialDay) {
        mutableIntStateOf(initialDay.coerceIn(1, WaliScheduleHelper.daysInMonth(initialMonthKey)))
    }
    var rightMonthKey by remember(initialMonthKey) { mutableStateOf(initialMonthKey) }
    var rightDay by remember(initialMonthKey, initialDay) {
        mutableIntStateOf(initialDay.coerceIn(1, WaliScheduleHelper.daysInMonth(initialMonthKey)))
    }

    val effectiveRightMonthKey = if (isCrossDate) rightMonthKey else leftMonthKey
    val effectiveRightDay = if (isCrossDate) rightDay else leftDay

    val leftMonthEntries = remember(allScheduleEntries, leftMonthKey) {
        allScheduleEntries.filter { it.monthKey == leftMonthKey }
            .sortedWith(compareBy<WaliScheduleEntry> { it.sortOrder }.thenBy { it.waliName.lowercase() })
    }
    val rightMonthEntries = remember(allScheduleEntries, effectiveRightMonthKey) {
        allScheduleEntries.filter { it.monthKey == effectiveRightMonthKey }
            .sortedWith(compareBy<WaliScheduleEntry> { it.sortOrder }.thenBy { it.waliName.lowercase() })
    }

    var leftSelectedEntryId by remember { mutableStateOf<Long?>(null) }
    var rightSelectedEntryId by remember { mutableStateOf<Long?>(null) }

    val leftEntry = remember(leftMonthEntries, leftSelectedEntryId) {
        leftMonthEntries.firstOrNull { it.id == leftSelectedEntryId }
    }
    val rightEntry = remember(rightMonthEntries, rightSelectedEntryId) {
        rightMonthEntries.firstOrNull { it.id == rightSelectedEntryId }
    }

    var movePinnedTasks by remember { mutableStateOf(false) }
    var reasonText by remember { mutableStateOf("") }
    var pickerTarget by remember { mutableStateOf<String?>(null) } // "LEFT" | "RIGHT"
    var datePickerTarget by remember { mutableStateOf<String?>(null) } // "LEFT" | "RIGHT"
    var showConfirmSwapDialog by remember { mutableStateOf(false) }
    var pendingUndoLog by remember { mutableStateOf<WaliShiftSwapLog?>(null) }

    // History filter state
    var historySearch by remember { mutableStateOf("") }
    var historyMonthFilter by remember { mutableStateOf("ALL") }

    val availableHistoryMonths = remember(swapLogs, initialMonthKey) {
        (swapLogs.map { it.leftMonthKey } + swapLogs.map { it.rightMonthKey } + initialMonthKey)
            .filter { it.isNotBlank() }
            .distinct()
            .sortedDescending()
    }

    val filteredHistory = remember(swapLogs, historySearch, historyMonthFilter) {
        val q = historySearch.trim().lowercase()
        swapLogs.filter { log ->
            val matchMonth = historyMonthFilter == "ALL" ||
                log.leftMonthKey == historyMonthFilter ||
                log.rightMonthKey == historyMonthFilter
            val matchQuery = q.isBlank() ||
                log.leftWaliName.lowercase().contains(q) ||
                log.rightWaliName.lowercase().contains(q) ||
                log.leftOldShift.lowercase().contains(q) ||
                log.rightOldShift.lowercase().contains(q) ||
                log.reason.lowercase().contains(q) ||
                log.actorName.lowercase().contains(q)
            matchMonth && matchQuery
        }
    }

    val leftShiftCode = remember(leftEntry, leftDay) {
        leftEntry?.let { WaliScheduleHelper.parseDayCodes(it.dayCodesJson)[leftDay].orEmpty().trim().uppercase() }.orEmpty()
    }
    val rightShiftCode = remember(rightEntry, effectiveRightDay) {
        rightEntry?.let { WaliScheduleHelper.parseDayCodes(it.dayCodesJson)[effectiveRightDay].orEmpty().trim().uppercase() }.orEmpty()
    }
    val leftLeave = remember(leftEntry, leftDay) {
        leftEntry?.let { WaliScheduleHelper.parseDayLeaves(it.dayLeaveJson)[leftDay] }
    }
    val rightLeave = remember(rightEntry, effectiveRightDay) {
        rightEntry?.let { WaliScheduleHelper.parseDayLeaves(it.dayLeaveJson)[effectiveRightDay] }
    }
    val leftPins = remember(leftEntry, leftDay) {
        leftEntry?.let { WaliScheduleHelper.parseDayPins(it.dayPinsJson)[leftDay].orEmpty() }.orEmpty()
    }
    val rightPins = remember(rightEntry, effectiveRightDay) {
        rightEntry?.let { WaliScheduleHelper.parseDayPins(it.dayPinsJson)[effectiveRightDay].orEmpty() }.orEmpty()
    }

    val isSamePersonAndSameDate = leftEntry != null && rightEntry != null &&
        leftEntry.id == rightEntry.id &&
        leftMonthKey == effectiveRightMonthKey &&
        leftDay == effectiveRightDay

    val warnings = remember(
        leftEntry,
        rightEntry,
        leftMonthKey,
        leftDay,
        effectiveRightMonthKey,
        effectiveRightDay,
        leftShiftCode,
        rightShiftCode,
        leftLeave,
        rightLeave,
        allScheduleEntries,
        shiftMap,
        isEn
    ) {
        val list = mutableListOf<String>()
        if (leftEntry != null && rightEntry != null && !isSamePersonAndSameDate) {
            if (leftShiftCode.equals(rightShiftCode, ignoreCase = true)) {
                list.add(
                    if (isEn) "Both selected shifts are identical (${leftShiftCode.ifBlank { "-" }})."
                    else "Kedua shift yang dipilih sama persis (${leftShiftCode.ifBlank { "-" }})."
                )
            }
            if (leftLeave != null) {
                list.add(
                    if (isEn) "${leftEntry.waliName} has status ${leftLeave.status} on this date."
                    else "${leftEntry.waliName} sedang berstatus ${leftLeave.status} pada tanggal ini."
                )
            }
            if (rightLeave != null) {
                list.add(
                    if (isEn) "${rightEntry.waliName} has status ${rightLeave.status} on this date."
                    else "${rightEntry.waliName} sedang berstatus ${rightLeave.status} pada tanggal ini."
                )
            }
            val leftFatigue = WaliShiftSwapHelper.hasNightToMorningTurnaround(
                allEntries = allScheduleEntries,
                entry = leftEntry,
                monthKey = leftMonthKey,
                day = leftDay,
                newCode = rightShiftCode,
                shiftMap = shiftMap
            )
            if (leftFatigue) {
                list.add(
                    if (isEn) "${leftEntry.waliName} may get a Night → Morning turnaround."
                    else "Peringatan istirahat: ${leftEntry.waliName} berpotensi kena shift Malam lanjut Pagi."
                )
            }
            val rightFatigue = WaliShiftSwapHelper.hasNightToMorningTurnaround(
                allEntries = allScheduleEntries,
                entry = rightEntry,
                monthKey = effectiveRightMonthKey,
                day = effectiveRightDay,
                newCode = leftShiftCode,
                shiftMap = shiftMap
            )
            if (rightFatigue) {
                list.add(
                    if (isEn) "${rightEntry.waliName} may get a Night → Morning turnaround."
                    else "Peringatan istirahat: ${rightEntry.waliName} berpotensi kena shift Malam lanjut Pagi."
                )
            }
        }
        list
    }

    val canSubmitSwap = canManageSchedule && leftEntry != null && rightEntry != null && !isSamePersonAndSameDate

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        ConfigureEdgeToEdgeDialogWindow(
            lightStatusBars = false,
            lightNavigationBars = true,
            adjustSoftInput = true
        )
        val safeInsets = rememberEdgeToEdgeDialogSafeInsets()

        Scaffold(
            modifier = Modifier
                .fillMaxSize()
                .testTag("screen_tukar_shift_wali"),
            containerColor = Color(0xFFF6F7FB),
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                TopAppBar(
                    windowInsets = safeInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal),
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = Color(0xFF3730A3),
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("btn_back_tukar_shift")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isEn) "Back" else "Kembali",
                                tint = Color.White
                            )
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = if (isEn) "Swap Caregiver Shift" else "Tukar Shift Wali Asuh",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (canManageSchedule) {
                                    if (isEn) "Main Admin • Same-day & cross-date swap"
                                    else "Admin Utama • Tukar 1 tanggal & beda tanggal"
                                } else {
                                    if (isEn) "Read-only swap history"
                                    else "Riwayat tukar jadwal (khusus lihat)"
                                },
                                fontSize = 11.sp,
                                color = Color.White.copy(alpha = 0.86f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    },
                    actions = {
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.testTag("btn_close_tukar_shift")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = if (isEn) "Close" else "Tutup",
                                tint = Color.White
                            )
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .windowInsetsPadding(
                        safeInsets.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal)
                    ),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp)
                        .testTag("list_tukar_shift_content"),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (canManageSchedule) {
                        // 1. Mode Switch + Date Selector(s)
                        item(key = "swap_mode_and_dates") {
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        SwapModeButton(
                                            label = if (isEn) "Same Date" else "1 Tanggal",
                                            selected = !isCrossDate,
                                            icon = Icons.Default.SwapHoriz,
                                            onClick = { isCrossDate = false },
                                            testTag = "btn_swap_mode_same_date",
                                            modifier = Modifier.weight(1f)
                                        )
                                        SwapModeButton(
                                            label = if (isEn) "Different Dates" else "Beda Tanggal",
                                            selected = isCrossDate,
                                            icon = Icons.Default.EventRepeat,
                                            onClick = { isCrossDate = true },
                                            testTag = "btn_swap_mode_cross_date",
                                            modifier = Modifier.weight(1f)
                                        )
                                    }

                                    if (!isCrossDate) {
                                        SwapDateStepperCard(
                                            title = if (isEn) "Swap Date" else "Pilih Tanggal Tukar",
                                            monthKey = leftMonthKey,
                                            day = leftDay,
                                            isEn = isEn,
                                            onStep = { delta ->
                                                val next = WaliShiftSwapHelper.shiftDate(leftMonthKey, leftDay, delta)
                                                leftMonthKey = next.first
                                                leftDay = next.second
                                            },
                                            onOpenCalendar = { datePickerTarget = "LEFT" },
                                            testTagPrefix = "swap_date_single"
                                        )
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            SwapDateStepperCard(
                                                title = if (isEn) "Date A (Left)" else "Tanggal Kiri",
                                                monthKey = leftMonthKey,
                                                day = leftDay,
                                                isEn = isEn,
                                                compact = true,
                                                onStep = { delta ->
                                                    val next = WaliShiftSwapHelper.shiftDate(leftMonthKey, leftDay, delta)
                                                    leftMonthKey = next.first
                                                    leftDay = next.second
                                                },
                                                onOpenCalendar = { datePickerTarget = "LEFT" },
                                                testTagPrefix = "swap_date_left",
                                                modifier = Modifier.weight(1f)
                                            )
                                            SwapDateStepperCard(
                                                title = if (isEn) "Date B (Right)" else "Tanggal Kanan",
                                                monthKey = rightMonthKey,
                                                day = rightDay,
                                                isEn = isEn,
                                                compact = true,
                                                onStep = { delta ->
                                                    val next = WaliShiftSwapHelper.shiftDate(rightMonthKey, rightDay, delta)
                                                    rightMonthKey = next.first
                                                    rightDay = next.second
                                                },
                                                onOpenCalendar = { datePickerTarget = "RIGHT" },
                                                testTagPrefix = "swap_date_right",
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // 2. Left Caregiver <-> Swap <-> Right Caregiver
                        item(key = "swap_side_by_side_cards") {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                SwapWaliCard(
                                    sideTitle = if (isEn) "Left • Wali A" else "Kiri • Wali A",
                                    dateLabel = WaliShiftSwapHelper.formatShortDate(leftMonthKey, leftDay, isEn),
                                    entry = leftEntry,
                                    shiftCode = leftShiftCode,
                                    shiftMap = shiftMap,
                                    leaveStatus = leftLeave?.status.orEmpty(),
                                    pinsCount = leftPins.size,
                                    isEn = isEn,
                                    onClick = { pickerTarget = "LEFT" },
                                    testTag = "card_swap_pick_left",
                                    modifier = Modifier.weight(1f)
                                )

                                Surface(
                                    onClick = {
                                        val tmpEntry = leftSelectedEntryId
                                        leftSelectedEntryId = rightSelectedEntryId
                                        rightSelectedEntryId = tmpEntry
                                    },
                                    shape = CircleShape,
                                    color = Color(0xFF4338CA),
                                    shadowElevation = 3.dp,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .testTag("btn_swap_flip_sides")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.SwapHoriz,
                                            contentDescription = if (isEn) "Flip left and right" else "Tukar posisi kiri dan kanan",
                                            tint = Color.White,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                SwapWaliCard(
                                    sideTitle = if (isEn) "Right • Wali B" else "Kanan • Wali B",
                                    dateLabel = WaliShiftSwapHelper.formatShortDate(effectiveRightMonthKey, effectiveRightDay, isEn),
                                    entry = rightEntry,
                                    shiftCode = rightShiftCode,
                                    shiftMap = shiftMap,
                                    leaveStatus = rightLeave?.status.orEmpty(),
                                    pinsCount = rightPins.size,
                                    isEn = isEn,
                                    onClick = { pickerTarget = "RIGHT" },
                                    testTag = "card_swap_pick_right",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }

                        // 3. Preview, Warnings, Reason & Submit
                        item(key = "swap_preview_and_submit") {
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    if (leftEntry != null && rightEntry != null) {
                                        if (isSamePersonAndSameDate) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = Color(0xFFFEE2E2),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Text(
                                                    text = if (isEn) {
                                                        "Cannot swap the same caregiver on the exact same date. Switch to 'Different Dates' or pick another caregiver."
                                                    } else {
                                                        "Tidak bisa menukar Wali Asuh yang sama di tanggal yang sama. Aktifkan mode 'Beda Tanggal' atau pilih Wali Asuh lain."
                                                    },
                                                    fontSize = 11.5.sp,
                                                    color = Color(0xFF991B1B),
                                                    fontWeight = FontWeight.SemiBold,
                                                    modifier = Modifier.padding(10.dp)
                                                )
                                            }
                                        } else {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = Color(0xFFEEF2FF),
                                                border = BorderStroke(1.dp, Color(0xFFC7D2FE)),
                                                modifier = Modifier.fillMaxWidth()
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(10.dp),
                                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Text(
                                                        text = if (isEn) "Swap Preview" else "Pratinjau Hasil Tukar",
                                                        fontSize = 11.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF3730A3)
                                                    )
                                                    Text(
                                                        text = "• ${leftEntry.waliName} (${leftDay}/${leftMonthKey.takeLast(2)}): ${leftShiftCode.ifBlank { "-" }} → ${rightShiftCode.ifBlank { "-" }}",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Color(0xFF1E293B)
                                                    )
                                                    Text(
                                                        text = "• ${rightEntry.waliName} (${effectiveRightDay}/${effectiveRightMonthKey.takeLast(2)}): ${rightShiftCode.ifBlank { "-" }} → ${leftShiftCode.ifBlank { "-" }}",
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = Color(0xFF1E293B)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    if (warnings.isNotEmpty()) {
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFFFFFBEB),
                                            border = BorderStroke(1.dp, Color(0xFFFCD34D)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.WarningAmber,
                                                        contentDescription = null,
                                                        tint = Color(0xFFD97706),
                                                        modifier = Modifier.size(16.dp)
                                                    )
                                                    Text(
                                                        text = if (isEn) "Attention" else "Catatan Peringatan",
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF92400E)
                                                    )
                                                }
                                                warnings.forEach { w ->
                                                    Text(
                                                        text = "• $w",
                                                        fontSize = 11.5.sp,
                                                        color = Color(0xFF78350F)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    OutlinedTextField(
                                        value = reasonText,
                                        onValueChange = { reasonText = it },
                                        label = {
                                            Text(
                                                text = if (isEn) "Reason / Note (optional)" else "Alasan / Catatan Tukar (opsional)",
                                                fontSize = 12.sp
                                            )
                                        },
                                        placeholder = {
                                            Text(
                                                text = if (isEn) "e.g. Family errand, emergency cover" else "Misal: Keperluan keluarga, ganti mendadak",
                                                fontSize = 12.sp
                                            )
                                        },
                                        maxLines = 2,
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("input_swap_reason")
                                    )

                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { movePinnedTasks = !movePinnedTasks }
                                            .padding(vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Checkbox(
                                            checked = movePinnedTasks,
                                            onCheckedChange = { movePinnedTasks = it },
                                            modifier = Modifier.testTag("checkbox_swap_move_pins")
                                        )
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isEn) "Also swap pinned tasks (RS/Faskes/Duty)" else "Ikut pindahkan Pin Tugas (RS/Faskes/Tugas)",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            if (leftPins.isNotEmpty() || rightPins.isNotEmpty()) {
                                                Text(
                                                    text = if (isEn) "Left: ${leftPins.size} pin • Right: ${rightPins.size} pin"
                                                    else "Kiri: ${leftPins.size} pin • Kanan: ${rightPins.size} pin",
                                                    fontSize = 10.5.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                            }
                                        }
                                    }

                                    Button(
                                        onClick = { showConfirmSwapDialog = true },
                                        enabled = canSubmitSwap,
                                        shape = RoundedCornerShape(12.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("btn_execute_shift_swap")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.SwapHoriz,
                                            contentDescription = null,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isEn) "Confirm & Swap Shift" else "Tukar Shift Sekarang",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 13.5.sp
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        item(key = "swap_readonly_notice") {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = Color(0xFFEEF2FF),
                                border = BorderStroke(1.dp, Color(0xFFC7D2FE)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Info,
                                        contentDescription = null,
                                        tint = Color(0xFF3730A3),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (isEn) {
                                            "Only Main Admin can swap caregiver shifts. You can review all swap records below."
                                        } else {
                                            "Hanya Admin Utama yang dapat menukar jadwal. Anda tetap dapat melihat seluruh riwayat tukar di bawah ini."
                                        },
                                        fontSize = 12.sp,
                                        color = Color(0xFF312E81)
                                    )
                                }
                            }
                        }
                    }

                    // 4. Informative Swap History Header + Filters
                    item(key = "swap_history_header") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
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
                                        imageVector = Icons.Default.History,
                                        contentDescription = null,
                                        tint = Color(0xFF3730A3),
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (isEn) "Swap History (${filteredHistory.size})" else "Riwayat Tukar (${filteredHistory.size})",
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = historySearch,
                                onValueChange = { historySearch = it },
                                placeholder = {
                                    Text(
                                        text = if (isEn) "Search caregiver, shift, or reason..." else "Cari nama wali, shift, atau alasan...",
                                        fontSize = 12.sp
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                trailingIcon = {
                                    if (historySearch.isNotBlank()) {
                                        IconButton(onClick = { historySearch = "" }) {
                                            Icon(
                                                imageVector = Icons.Default.Close,
                                                contentDescription = if (isEn) "Clear search" else "Hapus pencarian",
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_search_swap_history")
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = historyMonthFilter == "ALL",
                                    onClick = { historyMonthFilter = "ALL" },
                                    label = { Text(if (isEn) "All Months" else "Semua Bulan", fontSize = 11.5.sp) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFF3730A3).copy(alpha = 0.14f),
                                        selectedLabelColor = Color(0xFF3730A3)
                                    ),
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                                availableHistoryMonths.forEach { mKey ->
                                    FilterChip(
                                        selected = historyMonthFilter == mKey,
                                        onClick = { historyMonthFilter = mKey },
                                        label = {
                                            Text(
                                                text = WaliScheduleHelper.formatMonthTitle(mKey, isEn),
                                                fontSize = 11.5.sp
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = Color(0xFF3730A3).copy(alpha = 0.14f),
                                            selectedLabelColor = Color(0xFF3730A3)
                                        ),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    )
                                }
                            }
                        }
                    }

                    if (filteredHistory.isEmpty()) {
                        item(key = "swap_history_empty") {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 28.dp, horizontal = 16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.SwapHoriz,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.5f),
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Text(
                                        text = if (isEn) "No shift swaps recorded yet." else "Belum ada riwayat tukar shift.",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredHistory, key = { "swap_log_${it.noteId}_${it.updatedAt}" }) { log ->
                            SwapHistoryCard(
                                log = log,
                                isEn = isEn,
                                lang = s.language,
                                canManageSchedule = canManageSchedule,
                                onUndoClick = { pendingUndoLog = log }
                            )
                        }
                    }

                    item(key = "swap_bottom_spacer") {
                        Spacer(modifier = Modifier.height(16.dp))
                    }
                }
            }
        }
    }

    // Caregiver Picker Modal Sheet
    pickerTarget?.let { side ->
        val candidates = if (side == "LEFT") leftMonthEntries else rightMonthEntries
        val dayForSide = if (side == "LEFT") leftDay else effectiveRightDay
        val monthForSide = if (side == "LEFT") leftMonthKey else effectiveRightMonthKey
        WaliSwapPickerSheet(
            title = if (side == "LEFT") {
                if (isEn) "Select Left Caregiver (Wali A)" else "Pilih Wali Asuh Kiri (Wali A)"
            } else {
                if (isEn) "Select Right Caregiver (Wali B)" else "Pilih Wali Asuh Kanan (Wali B)"
            },
            dateLabel = WaliShiftSwapHelper.formatShortDate(monthForSide, dayForSide, isEn),
            entries = candidates,
            day = dayForSide,
            shiftMap = shiftMap,
            isEn = isEn,
            onSelect = { chosen ->
                if (side == "LEFT") leftSelectedEntryId = chosen.id
                else rightSelectedEntryId = chosen.id
                pickerTarget = null
            },
            onDismiss = { pickerTarget = null }
        )
    }

    // Date Picker Dialog (for Left / Single or Right Cross-Date)
    datePickerTarget?.let { target ->
        val currentMonthKey = if (target == "LEFT") leftMonthKey else rightMonthKey
        val currentDay = if (target == "LEFT") leftDay else rightDay
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = WaliShiftSwapHelper.toUtcDatePickerMillis(currentMonthKey, currentDay)
        )
        DatePickerDialog(
            onDismissRequest = { datePickerTarget = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { ms ->
                            val (mKey, d) = WaliShiftSwapHelper.parseUtcDatePickerMillis(ms)
                            if (target == "LEFT") {
                                leftMonthKey = mKey
                                leftDay = d
                            } else {
                                rightMonthKey = mKey
                                rightDay = d
                            }
                        }
                        datePickerTarget = null
                    }
                ) {
                    Text(if (isEn) "Select" else "Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { datePickerTarget = null }) {
                    Text(if (isEn) "Cancel" else "Batal")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    // Confirm Execute Swap Dialog
    if (showConfirmSwapDialog && leftEntry != null && rightEntry != null && !isSamePersonAndSameDate) {
        AlertDialog(
            onDismissRequest = { showConfirmSwapDialog = false },
            title = {
                Text(
                    text = if (isEn) "Confirm Shift Swap?" else "Konfirmasi Tukar Shift?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isEn) "Please verify the shift changes below:" else "Pastikan perubahan jadwal berikut sudah benar:",
                        fontSize = 13.sp
                    )
                    Text(
                        text = "• ${leftEntry.waliName} (${WaliShiftSwapHelper.formatShortDate(leftMonthKey, leftDay, isEn)}): ${leftShiftCode.ifBlank { "-" }} → ${rightShiftCode.ifBlank { "-" }}",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "• ${rightEntry.waliName} (${WaliShiftSwapHelper.formatShortDate(effectiveRightMonthKey, effectiveRightDay, isEn)}): ${rightShiftCode.ifBlank { "-" }} → ${leftShiftCode.ifBlank { "-" }}",
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    if (movePinnedTasks) {
                        Text(
                            text = if (isEn) "• Pinned tasks will also be swapped." else "• Pin Tugas pada tanggal tersebut ikut ditukar.",
                            fontSize = 12.sp,
                            color = Color(0xFF0F766E)
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showConfirmSwapDialog = false
                        onExecuteSwap(
                            leftEntry,
                            leftDay,
                            rightEntry,
                            effectiveRightDay,
                            movePinnedTasks,
                            reasonText
                        ) { ok ->
                            if (ok) {
                                reasonText = ""
                                movePinnedTasks = false
                                leftSelectedEntryId = null
                                rightSelectedEntryId = null
                            }
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E))
                ) {
                    Text(if (isEn) "Yes, Swap" else "Ya, Tukar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showConfirmSwapDialog = false }) {
                    Text(if (isEn) "Cancel" else "Batal")
                }
            }
        )
    }

    // Confirm Undo Swap Dialog
    pendingUndoLog?.let { log ->
        AlertDialog(
            onDismissRequest = { pendingUndoLog = null },
            title = {
                Text(
                    text = if (isEn) "Undo This Shift Swap?" else "Batalkan Tukar Shift Ini?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isEn) {
                        "Restore original shifts for ${log.leftWaliName} (${log.leftOldShift.ifBlank { "-" }}) and ${log.rightWaliName} (${log.rightOldShift.ifBlank { "-" }})?"
                    } else {
                        "Kembalikan jadwal awal ${log.leftWaliName} (${log.leftOldShift.ifBlank { "-" }}) dan ${log.rightWaliName} (${log.rightOldShift.ifBlank { "-" }})?"
                    },
                    fontSize = 13.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val target = log
                        pendingUndoLog = null
                        onUndoSwap(target) {}
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text(if (isEn) "Restore Schedule" else "Ya, Kembalikan")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingUndoLog = null }) {
                    Text(if (isEn) "Close" else "Tutup")
                }
            }
        )
    }
}

@Composable
private fun SwapModeButton(
    label: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        color = if (selected) Color(0xFF3730A3) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
        modifier = modifier
            .heightIn(min = 48.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SwapDateStepperCard(
    title: String,
    monthKey: String,
    day: Int,
    isEn: Boolean,
    compact: Boolean = false,
    onStep: (Int) -> Unit,
    onOpenCalendar: () -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(11.dp),
        color = Color(0xFFF8FAFC),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)),
        modifier = modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = title,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3730A3),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = { onStep(-1) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${testTagPrefix}_prev")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = if (isEn) "Previous day" else "Hari sebelumnya"
                    )
                }
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenCalendar)
                        .padding(vertical = 4.dp)
                        .testTag("${testTagPrefix}_calendar")
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        if (!compact) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = Color(0xFF0F766E),
                                modifier = Modifier.size(15.dp)
                            )
                        }
                        Text(
                            text = WaliShiftSwapHelper.formatShortDate(monthKey, day, isEn),
                            fontSize = if (compact) 11.sp else 12.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF0F172A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                    Text(
                        text = if (isEn) "Tap to pick" else "Ketuk ganti tgl",
                        fontSize = 9.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = { onStep(1) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("${testTagPrefix}_next")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = if (isEn) "Next day" else "Hari berikutnya"
                    )
                }
            }
        }
    }
}

@Composable
private fun SwapWaliCard(
    sideTitle: String,
    dateLabel: String,
    entry: WaliScheduleEntry?,
    shiftCode: String,
    shiftMap: Map<String, WaliShiftCode>,
    leaveStatus: String,
    pinsCount: Int,
    isEn: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val shiftDef = shiftMap[shiftCode]
    val shiftColor = remember(shiftDef) {
        if (shiftDef != null) Color(WaliShiftSwapHelper.parseHexColorArgb(shiftDef.colorHex)) else Color(0xFF64748B)
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(
            width = if (entry != null) 1.3.dp else 1.dp,
            color = if (entry != null) Color(0xFF4338CA).copy(alpha = 0.55f) else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .heightIn(min = 128.dp)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = sideTitle,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3730A3),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (entry == null) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFFEEF2FF)
                ) {
                    Icon(
                        imageVector = Icons.Default.Person,
                        contentDescription = null,
                        tint = Color(0xFF4338CA),
                        modifier = Modifier
                            .padding(8.dp)
                            .size(20.dp)
                    )
                }
                Text(
                    text = if (isEn) "Tap to select" else "Pilih Wali",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF4338CA),
                    textAlign = TextAlign.Center
                )
            } else {
                Text(
                    text = entry.waliName,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center
                )
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = shiftColor.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, shiftColor.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = shiftCode.ifBlank { "-" },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = shiftColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                    )
                }
                if (shiftDef != null && shiftDef.name.isNotBlank()) {
                    Text(
                        text = shiftDef.name,
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
                if (leaveStatus.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = Color(0xFFFEF3C7)
                    ) {
                        Text(
                            text = leaveStatus,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF92400E),
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                if (pinsCount > 0) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.PushPin,
                            contentDescription = null,
                            tint = Color(0xFF0F766E),
                            modifier = Modifier.size(11.dp)
                        )
                        Text(
                            text = "$pinsCount pin",
                            fontSize = 9.5.sp,
                            color = Color(0xFF0F766E),
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
            Text(
                text = dateLabel,
                fontSize = 9.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun SwapHistoryCard(
    log: WaliShiftSwapLog,
    isEn: Boolean,
    lang: com.example.util.i18n.AppLanguage,
    canManageSchedule: Boolean,
    onUndoClick: () -> Unit
) {
    val isCancelled = log.status.equals(WaliShiftSwapHelper.STATUS_CANCELLED, ignoreCase = true)
    val leftDateStr = WaliShiftSwapHelper.formatShortDate(log.leftMonthKey, log.leftDay, isEn)
    val rightDateStr = WaliShiftSwapHelper.formatShortDate(log.rightMonthKey, log.rightDay, isEn)

    Card(
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isCancelled) Color(0xFFF8FAFC) else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isCancelled) Color(0xFFCBD5E1) else Color(0xFFC7D2FE)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_swap_history_${log.noteId}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.weight(1f)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isCancelled) Color(0xFFE2E8F0) else Color(0xFFDCFCE7)
                    ) {
                        Text(
                            text = if (isCancelled) {
                                if (isEn) "Cancelled" else "Dibatalkan"
                            } else {
                                if (isEn) "Active" else "Aktif"
                            },
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isCancelled) Color(0xFF475569) else Color(0xFF166534),
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }
                    if (log.isCrossDate) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFFEF3C7)
                        ) {
                            Text(
                                text = if (isEn) "Cross-Date" else "Beda Tgl",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF92400E),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    if (log.movePinnedTasks) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFCCFBF1)
                        ) {
                            Text(
                                text = if (isEn) "Pins Moved" else "+ Pin",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF0F766E),
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
                Text(
                    text = DateUtils.formatDateTime(log.createdAt, lang),
                    fontSize = 10.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Text(
                text = if (log.isCrossDate) "$leftDateStr ⇄ $rightDateStr" else leftDateStr,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF3730A3)
            )

            Surface(
                shape = RoundedCornerShape(10.dp),
                color = Color(0xFFF8FAFC),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(9.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "${log.leftWaliName}: ${log.leftOldShift.ifBlank { "-" }} → ${log.leftNewShift.ifBlank { "-" }}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isCancelled) Color(0xFF64748B) else Color(0xFF0F172A)
                    )
                    Text(
                        text = "${log.rightWaliName}: ${log.rightOldShift.ifBlank { "-" }} → ${log.rightNewShift.ifBlank { "-" }}",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isCancelled) Color(0xFF64748B) else Color(0xFF0F172A)
                    )
                }
            }

            if (log.reason.isNotBlank()) {
                Text(
                    text = "${if (isEn) "Reason" else "Alasan"}: ${log.reason}",
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${if (isEn) "By" else "Oleh"}: ${log.actorName}",
                        fontSize = 10.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (isCancelled && log.cancelledBy.isNotBlank()) {
                        Text(
                            text = "${if (isEn) "Undone by" else "Dibatalkan oleh"}: ${log.cancelledBy} (${DateUtils.formatDateTime(log.cancelledAt, lang)})",
                            fontSize = 10.sp,
                            color = Color(0xFFB91C1C)
                        )
                    }
                }
                if (canManageSchedule && !isCancelled) {
                    OutlinedButton(
                        onClick = onUndoClick,
                        shape = RoundedCornerShape(9.dp),
                        border = BorderStroke(1.dp, Color(0xFFDC2626).copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color(0xFFDC2626)),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_undo_swap_${log.noteId}")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.Undo,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isEn) "Undo" else "Batalkan",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun WaliSwapPickerSheet(
    title: String,
    dateLabel: String,
    entries: List<WaliScheduleEntry>,
    day: Int,
    shiftMap: Map<String, WaliShiftCode>,
    isEn: Boolean,
    onSelect: (WaliScheduleEntry) -> Unit,
    onDismiss: () -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(entries, query) {
        val q = query.trim().lowercase()
        if (q.isBlank()) entries
        else entries.filter {
            it.waliName.lowercase().contains(q) ||
                it.waliCode.lowercase().contains(q) ||
                it.waliUsername.lowercase().contains(q)
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 540.dp)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Column {
                Text(text = title, fontWeight = FontWeight.ExtraBold, fontSize = 15.5.sp)
                Text(text = dateLabel, fontSize = 11.5.sp, color = Color(0xFF0F766E), fontWeight = FontWeight.SemiBold)
            }
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(if (isEn) "Search caregiver name..." else "Cari nama Wali Asuh...", fontSize = 12.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_search_swap_wali_picker")
            )
            if (filtered.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (isEn) "No schedule entries found for this month." else "Belum ada daftar jadwal Wali Asuh di bulan ini.",
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(6.dp),
                    contentPadding = PaddingValues(bottom = 20.dp),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    items(filtered, key = { "pick_swap_${it.id}" }) { entry ->
                        val code = WaliScheduleHelper.parseDayCodes(entry.dayCodesJson)[day].orEmpty().trim().uppercase()
                        val def = shiftMap[code]
                        val leave = WaliScheduleHelper.parseDayLeaves(entry.dayLeaveJson)[day]?.status.orEmpty()
                        val color = if (def != null) Color(WaliShiftSwapHelper.parseHexColorArgb(def.colorHex)) else Color(0xFF64748B)
                        Surface(
                            onClick = { onSelect(entry) },
                            shape = RoundedCornerShape(11.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.waliName,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val sub = buildString {
                                        if (entry.waliCode.isNotBlank()) append(entry.waliCode)
                                        if (def != null && def.name.isNotBlank()) {
                                            if (isNotEmpty()) append(" • ")
                                            append(def.name)
                                        }
                                        if (leave.isNotBlank()) {
                                            if (isNotEmpty()) append(" • ")
                                            append(leave)
                                        }
                                    }
                                    if (sub.isNotBlank()) {
                                        Text(
                                            text = sub,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = color.copy(alpha = 0.16f),
                                    border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
                                ) {
                                    Text(
                                        text = code.ifBlank { "-" },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = color,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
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
