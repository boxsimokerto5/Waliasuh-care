package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActivityAttendanceHelper
import com.example.data.model.ActivityAttendanceRecord
import com.example.data.model.ActivityAttendanceStatus
import com.example.data.model.ActivityCategory
import com.example.data.model.ActivityDailySummary
import com.example.data.model.ChildStudent
import com.example.ui.components.HubStatTile
import com.example.ui.components.PopupGradientHeader
import com.example.ui.components.PopupHeaderPalettes
import com.example.util.i18n.LocalAppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityRecapCalendarSheet(
    categories: List<ActivityCategory>,
    records: List<ActivityAttendanceRecord>,
    students: List<ChildStudent>,
    initialMonthKey: String = ActivityAttendanceHelper.currentMonthKey(),
    initialDateKey: String = ActivityAttendanceHelper.todayDateKey(),
    onOpenInputForDate: (dateKey: String, categoryId: Long?) -> Unit,
    onExportDailyPdf: (dateKey: String, summary: ActivityDailySummary) -> Unit,
    onExportMonthlyPdf: (monthKey: String) -> Unit,
    onShareDailyWhatsapp: (dateKey: String, summary: ActivityDailySummary) -> Unit,
    onDismiss: () -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Kalender Harian, 1 = Statistik Bulanan
    var selectedMonthKey by remember(initialMonthKey) { mutableStateOf(initialMonthKey) }
    var selectedDay by remember(initialDateKey) {
        mutableIntStateOf(ActivityAttendanceHelper.dayOfMonthFromDateKey(initialDateKey))
    }
    var selectedCategoryFilterId by remember { mutableStateOf<Long?>(null) }
    var monthlySearchQuery by remember { mutableStateOf("") }

    val daysCount = remember(selectedMonthKey) { ActivityAttendanceHelper.daysInMonth(selectedMonthKey) }
    val clampedDay = selectedDay.coerceIn(1, daysCount)
    val selectedDateKey = remember(selectedMonthKey, clampedDay) {
        ActivityAttendanceHelper.dateKeyForDay(selectedMonthKey, clampedDay)
    }
    val todayKey = ActivityAttendanceHelper.todayDateKey()

    val dayMarkers = remember(records, selectedMonthKey, selectedCategoryFilterId) {
        ActivityAttendanceHelper.computeDayMarkersForMonth(
            records = records,
            monthKey = selectedMonthKey,
            categoryIdFilter = selectedCategoryFilterId
        )
    }

    val dailySummary = remember(records, selectedDateKey, selectedCategoryFilterId) {
        ActivityAttendanceHelper.computeDailySummary(
            records = records,
            dateKey = selectedDateKey,
            categoryIdFilter = selectedCategoryFilterId
        )
    }

    val leaderboard = remember(students, records, selectedMonthKey, selectedCategoryFilterId, monthlySearchQuery) {
        val base = ActivityAttendanceHelper.computeMonthlyLeaderboard(
            students = students,
            records = records,
            monthKey = selectedMonthKey,
            categoryIdFilter = selectedCategoryFilterId
        )
        val q = monthlySearchQuery.trim().lowercase()
        if (q.isBlank()) base
        else base.filter {
            it.student.name.lowercase().contains(q) ||
                it.student.classGrade.lowercase().contains(q)
        }
    }

    val activeCategories = remember(categories) {
        categories.filter { !it.isDeleted }.sortedBy { it.sortOrder }
    }

    val stripState = rememberLazyListState()
    LaunchedEffect(selectedMonthKey, clampedDay) {
        val targetIndex = (clampedDay - 1).coerceAtLeast(0)
        stripState.animateScrollToItem((targetIndex - 2).coerceAtLeast(0))
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding(),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .testTag("sheet_activity_recap_calendar")
            ) {
                PopupGradientHeader(
                    title = if (isEn) "Activity Recap & Calendar" else "Rekap & Kalender Kegiatan",
                    subtitle = ActivityAttendanceHelper.formatMonthTitle(selectedMonthKey, isEn),
                    icon = Icons.Default.CalendarMonth,
                    palette = PopupHeaderPalettes.RoyalBlue,
                    onDismiss = onDismiss,
                    closeTestTag = "btn_close_activity_recap"
                )

                TabRow(selectedTabIndex = selectedTab) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        text = { Text(if (isEn) "Daily Calendar" else "Kalender Harian", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("tab_activity_calendar_daily")
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        text = { Text(if (isEn) "Monthly Stats" else "Statistik Bulanan", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.testTag("tab_activity_calendar_monthly")
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Month/Year Navigator + Category filter
                    item(key = "recap_month_and_category") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = {
                                            selectedMonthKey = ActivityAttendanceHelper.shiftMonthKey(selectedMonthKey, -1)
                                            selectedDay = 1
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Prev month")
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable {
                                                selectedMonthKey = ActivityAttendanceHelper.currentMonthKey()
                                                selectedDay = ActivityAttendanceHelper.currentDayOfMonth()
                                            }
                                    ) {
                                        Text(
                                            text = ActivityAttendanceHelper.formatMonthTitle(selectedMonthKey, isEn),
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.ExtraBold
                                        )
                                        Text(
                                            text = if (isEn) "Tap to jump to current month" else "Ketuk untuk ke bulan ini",
                                            fontSize = 10.sp,
                                            color = Color(0xFF1D4ED8)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            selectedMonthKey = ActivityAttendanceHelper.shiftMonthKey(selectedMonthKey, 1)
                                            selectedDay = 1
                                        },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = selectedCategoryFilterId == null,
                                    onClick = { selectedCategoryFilterId = null },
                                    label = { Text(if (isEn) "All Categories" else "Semua Kategori", fontSize = 11.5.sp) }
                                )
                                activeCategories.forEach { cat ->
                                    FilterChip(
                                        selected = selectedCategoryFilterId == cat.id,
                                        onClick = { selectedCategoryFilterId = cat.id },
                                        label = { Text(cat.name, fontSize = 11.5.sp) }
                                    )
                                }
                            }
                        }
                    }

                    if (selectedTab == 0) {
                        // Elongated Horizontal Numeric Calendar Strip (1..daysInMonth)
                        item(key = "recap_horizontal_date_strip") {
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Text(
                                    text = if (isEn) "Select Date (1–$daysCount)" else "Pilih Tanggal (1–$daysCount) • Geser ke Samping",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                LazyRow(
                                    state = stripState,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("calendar_horizontal_date_strip")
                                ) {
                                    items((1..daysCount).toList(), key = { dayNum -> "day_$dayNum" }) { dayNum ->
                                        val isSelected = dayNum == clampedDay
                                        val dateKeyForPill = ActivityAttendanceHelper.dateKeyForDay(selectedMonthKey, dayNum)
                                        val isToday = dateKeyForPill == todayKey
                                        val marker = dayMarkers[dayNum]
                                        val dow = ActivityAttendanceHelper.shortDayOfWeekLabel(selectedMonthKey, dayNum, isEn)

                                        val bgColor = when {
                                            isSelected -> Color(0xFF1D4ED8)
                                            isToday -> Color(0xFFDBEAFE)
                                            marker != null -> Color(0xFFF0FDF4)
                                            else -> MaterialTheme.colorScheme.surfaceContainerLow
                                        }
                                        val borderColor = when {
                                            isSelected -> Color(0xFF1E40AF)
                                            isToday -> Color(0xFF3B82F6)
                                            marker != null -> Color(0xFF86EFAC)
                                            else -> MaterialTheme.colorScheme.outlineVariant
                                        }
                                        val fgColor = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface

                                        Column(
                                            modifier = Modifier
                                                .width(50.dp)
                                                .heightIn(min = 66.dp)
                                                .clip(RoundedCornerShape(12.dp))
                                                .background(bgColor)
                                                .border(1.2.dp, borderColor, RoundedCornerShape(12.dp))
                                                .clickable { selectedDay = dayNum }
                                                .padding(vertical = 6.dp, horizontal = 4.dp)
                                                .testTag("calendar_day_pill_$dayNum"),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = dow,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isSelected) Color(0xFFDBEAFE) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = "$dayNum",
                                                fontSize = 16.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = fgColor
                                            )
                                            if (marker != null) {
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(6.dp)
                                                            .clip(CircleShape)
                                                            .background(
                                                                when {
                                                                    isSelected -> Color.White
                                                                    marker.issueCount > 0 -> Color(0xFFD97706)
                                                                    else -> Color(0xFF059669)
                                                                }
                                                            )
                                                    )
                                                    Text(
                                                        text = "${marker.categoryCount}k",
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (isSelected) Color.White else Color(0xFF047857)
                                                    )
                                                }
                                            } else {
                                                Spacer(modifier = Modifier.height(10.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Selected Date Recap Card & Actions
                        item(key = "recap_selected_day_summary") {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("card_recap_selected_day"),
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = ActivityAttendanceHelper.formatDateReadable(selectedDateKey, isEn),
                                                fontSize = 13.5.sp,
                                                fontWeight = FontWeight.ExtraBold
                                            )
                                            Text(
                                                text = "${dailySummary.categoriesHeld.size} ${if (isEn) "activities" else "kegiatan"} • ${dailySummary.hadirPercent}% ${if (isEn) "Present" else "Hadir"}",
                                                fontSize = 11.sp,
                                                color = Color(0xFF1D4ED8)
                                            )
                                        }
                                        Button(
                                            onClick = { onOpenInputForDate(selectedDateKey, selectedCategoryFilterId) },
                                            shape = RoundedCornerShape(10.dp),
                                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1D4ED8)),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.heightIn(min = 40.dp)
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(15.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(if (isEn) "Log" else "Isi", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        HubStatTile("${dailySummary.totalCount}", if (isEn) "Total" else "Semua", Color(0xFFF1F5F9), Color(0xFF334155), Modifier.weight(1f))
                                        HubStatTile("${dailySummary.hadirCount}", if (isEn) "Present" else "Hadir", Color(0xFFDCFCE7), Color(0xFF15803D), Modifier.weight(1f))
                                        HubStatTile("${dailySummary.izinCount}", if (isEn) "Excused" else "Izin", Color(0xFFE0F2FE), Color(0xFF0369A1), Modifier.weight(1f))
                                        HubStatTile("${dailySummary.sakitCount}", if (isEn) "Sick" else "Sakit", Color(0xFFFEF3C7), Color(0xFFB45309), Modifier.weight(1f))
                                        HubStatTile("${dailySummary.alfaCount}", if (isEn) "Absent" else "Alfa", Color(0xFFFEE2E2), Color(0xFFB91C1C), Modifier.weight(1f))
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedButton(
                                            onClick = { onExportDailyPdf(selectedDateKey, dailySummary) },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(if (isEn) "Daily PDF" else "PDF Harian", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = { onShareDailyWhatsapp(selectedDateKey, dailySummary) },
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(if (isEn) "Share WA" else "Kirim WA", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                        }
                                    }
                                }
                            }
                        }

                        if (dailySummary.categoriesHeld.isEmpty()) {
                            item(key = "recap_day_empty") {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                                ) {
                                    Text(
                                        text = if (isEn) {
                                            "No activity attendance recorded on $selectedDateKey."
                                        } else {
                                            "Belum ada catatan presensi kegiatan pada tanggal $selectedDateKey."
                                        },
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        } else {
                            items(dailySummary.categoriesHeld, key = { "day_cat_${it.categoryId}_${it.categoryName}" }) { catSum ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, Color(0xFFBFDBFE))
                                ) {
                                    Column(
                                        modifier = Modifier.padding(12.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = catSum.categoryName,
                                                    fontSize = 13.5.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color(0xFF1E3A8A)
                                                )
                                                if (catSum.sessionTitles.isNotEmpty() || catSum.recorders.isNotEmpty()) {
                                                    Text(
                                                        text = (catSum.sessionTitles + catSum.recorders.map { "Oleh: $it" }).joinToString(" • "),
                                                        fontSize = 11.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = Color(0xFFDBEAFE)
                                            ) {
                                                Text(
                                                    text = "${catSum.hadirPercent}% Hadir",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF1D4ED8),
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        LinearProgressIndicator(
                                            progress = { (catSum.hadirPercent / 100f).coerceIn(0f, 1f) },
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(5.dp)
                                                .clip(RoundedCornerShape(3.dp)),
                                            color = Color(0xFF1D4ED8),
                                            trackColor = Color(0xFFDBEAFE)
                                        )
                                        Text(
                                            text = "Hadir: ${catSum.hadirCount} • Izin: ${catSum.izinCount} • Sakit: ${catSum.sakitCount} • Alfa: ${catSum.alfaCount}",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF334155)
                                        )

                                        catSum.records.forEach { rec ->
                                            val stStatus = ActivityAttendanceStatus.fromCode(rec.status)
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(top = 2.dp),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Text(
                                                    text = "${rec.studentName} (${rec.studentClass.ifBlank { "-" }})" +
                                                        if (rec.notes.isNotBlank()) " — ${rec.notes}" else "",
                                                    fontSize = 11.5.sp,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = stStatus.label(isEn),
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = statusAccentColor(stStatus)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        // Monthly Stats & Leaderboard Tab
                        item(key = "recap_monthly_header") {
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedButton(
                                    onClick = { onExportMonthlyPdf(selectedMonthKey) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_export_monthly_activity_pdf")
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isEn) "Export Monthly Recap PDF" else "Ekspor PDF Rekap Bulanan",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }

                                OutlinedTextField(
                                    value = monthlySearchQuery,
                                    onValueChange = { monthlySearchQuery = it },
                                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                    placeholder = { Text(if (isEn) "Search student in monthly recap..." else "Cari siswa di statistik bulanan...") },
                                    singleLine = true,
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                        }

                        if (leaderboard.isEmpty()) {
                            item(key = "recap_monthly_empty") {
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                                ) {
                                    Text(
                                        text = if (isEn) "No monthly statistics yet." else "Belum ada statistik presensi kegiatan di bulan ini.",
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(16.dp)
                                    )
                                }
                            }
                        } else {
                            items(leaderboard, key = { "monthly_stat_${it.student.id}_${it.student.name}" }) { item ->
                                Card(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(10.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(
                                        1.dp,
                                        if (item.alfaCount > 0) Color(0xFFFCA5A5) else MaterialTheme.colorScheme.outlineVariant
                                    )
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = item.student.name,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = "${item.student.classGrade.ifBlank { "-" }} • H:${item.hadirCount} I:${item.izinCount} S:${item.sakitCount} A:${item.alfaCount} (${item.totalLogged} sesi)",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (item.alfaCount > 0) Color(0xFFFEE2E2) else Color(0xFFDCFCE7)
                                        ) {
                                            Text(
                                                text = "${item.attendancePercent}%",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = if (item.alfaCount > 0) Color(0xFFB91C1C) else Color(0xFF15803D),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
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
    }
}
