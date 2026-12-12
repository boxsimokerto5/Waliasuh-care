package com.example.ui.dialogs

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.KeyboardDoubleArrowLeft
import androidx.compose.material.icons.filled.KeyboardDoubleArrowRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.R
import com.example.data.model.SchoolCalendarHelper
import com.example.data.model.SchoolCalendarNote
import com.example.data.model.SchoolProfile
import com.example.ui.components.ConfigureEdgeToEdgeDialogWindow
import com.example.ui.components.rememberEdgeToEdgeDialogSafeInsets
import com.example.util.CalendarDayCell
import com.example.util.HolidayType
import com.example.util.IndonesianCalendarHelper
import com.example.util.IndonesianHoliday
import com.example.util.i18n.LocalAppStrings
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.TimeZone

@Composable
fun SchoolCalendarSheet(
    schoolProfile: SchoolProfile,
    calendarNotes: List<SchoolCalendarNote>,
    currentUsername: String?,
    currentWaliName: String?,
    isAdmin: Boolean,
    isAnakSuperAdmin: Boolean,
    initialYear: Int? = null,
    initialMonth: Int? = null,
    initialSelectedDay: Int? = null,
    onSaveNote: (
        existingNote: SchoolCalendarNote?,
        dateKey: String,
        dateMillis: Long,
        category: String,
        title: String,
        description: String,
        onResult: (Boolean, String) -> Unit
    ) -> Unit,
    onDeleteNote: (SchoolCalendarNote, (Boolean, String) -> Unit) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isEn = LocalAppStrings.current.isEnglish
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val todayTriple = remember { IndonesianCalendarHelper.todayTriple() }
    val startYear = initialYear ?: todayTriple.first
    val startMonth = (initialMonth ?: todayTriple.second).coerceIn(1, 12)
    val startDay = (initialSelectedDay ?: todayTriple.third)
        .coerceIn(1, IndonesianCalendarHelper.daysInGregorianMonth(startYear, startMonth))

    var viewedYear by remember { mutableIntStateOf(startYear) }
    var viewedMonth by remember { mutableIntStateOf(startMonth) }
    var selectedDateKey by remember {
        mutableStateOf(IndonesianCalendarHelper.dateKey(startYear, startMonth, startDay))
    }
    var holidayRefreshVersion by remember { mutableIntStateOf(0) }
    var isRefreshingHolidays by remember { mutableStateOf(false) }

    var showNoteEditorDialog by remember { mutableStateOf(false) }
    var editingNote by remember { mutableStateOf<SchoolCalendarNote?>(null) }
    var showMonthlyAgendaDialog by remember { mutableStateOf(false) }
    var showYearHolidaysDialog by remember { mutableStateOf(false) }

    val selectedParsed = remember(selectedDateKey) {
        IndonesianCalendarHelper.parseDateKey(selectedDateKey) ?: todayTriple
    }
    val selectedDateInfo = remember(selectedParsed) {
        IndonesianCalendarHelper.computeDateInfo(
            selectedParsed.first,
            selectedParsed.second,
            selectedParsed.third
        )
    }

    val holidaysForGridMap = remember(viewedYear, viewedMonth, holidayRefreshVersion) {
        val prevYear = if (viewedMonth == 1) viewedYear - 1 else viewedYear
        val nextYear = if (viewedMonth == 12) viewedYear + 1 else viewedYear
        buildList {
            if (prevYear != viewedYear) addAll(IndonesianCalendarHelper.holidaysForYear(context, prevYear))
            addAll(IndonesianCalendarHelper.holidaysForYear(context, viewedYear))
            if (nextYear != viewedYear) addAll(IndonesianCalendarHelper.holidaysForYear(context, nextYear))
        }.groupBy { it.dateKey }
    }

    val yearHolidays = remember(viewedYear, holidayRefreshVersion) {
        IndonesianCalendarHelper.holidaysForYear(context, viewedYear)
    }
    val monthHolidays = remember(yearHolidays, viewedMonth) {
        yearHolidays.filter { it.month == viewedMonth }
    }
    val hasRemoteHolidayCache = remember(viewedYear, holidayRefreshVersion) {
        IndonesianCalendarHelper.hasCachedRemoteHolidays(context, viewedYear)
    }

    val monthPrefix = remember(viewedYear, viewedMonth) {
        SchoolCalendarHelper.monthPrefix(viewedYear, viewedMonth)
    }
    val notesByDateKey = remember(calendarNotes) {
        calendarNotes.groupBy { it.dateKey }
    }
    val monthNotes = remember(calendarNotes, monthPrefix) {
        calendarNotes.filter { it.dateKey.startsWith(monthPrefix) }
            .sortedWith(compareBy<SchoolCalendarNote> { it.dateKey }.thenByDescending { it.updatedAt })
    }

    val gridCells = remember(viewedYear, viewedMonth, todayTriple, holidaysForGridMap) {
        IndonesianCalendarHelper.buildMonthGridCells(
            year = viewedYear,
            month = viewedMonth,
            today = todayTriple,
            holidaysForGrid = holidaysForGridMap
        )
    }

    val activeSchoolDisplayName = remember(schoolProfile) {
        schoolProfile.schoolName.trim()
            .ifBlank { schoolProfile.shortName.trim() }
            .ifBlank { "Sekolah Rakyat" }
    }

    val pageBg = if (isDarkSurface) MaterialTheme.colorScheme.background else Color(0xFFF4F8F5)
    val cardBg = if (isDarkSurface) MaterialTheme.colorScheme.surfaceContainerLow else Color.White
    val borderSubtle = if (isDarkSurface) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f) else Color(0xFFE2EBE4)
    val headerForestGreen = Color(0xFF0B5336)
    val emeraldAccent = if (isDarkSurface) Color(0xFF34D399) else Color(0xFF047857)
    val emeraldPillBg = if (isDarkSurface) Color(0xFF064E3B).copy(alpha = 0.85f) else Color(0xFFDCFCE7)
    val emeraldPillBorder = if (isDarkSurface) Color(0xFF34D399).copy(alpha = 0.55f) else Color(0xFF86EFAC)

    val safeInsets = rememberEdgeToEdgeDialogSafeInsets()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        ConfigureEdgeToEdgeDialogWindow(
            lightStatusBars = !isDarkSurface,
            lightNavigationBars = !isDarkSurface,
            adjustSoftInput = true
        )
        BackHandler(enabled = !showNoteEditorDialog && !showMonthlyAgendaDialog && !showYearHolidaysDialog) {
            onDismiss()
        }

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .testTag("school_calendar_sheet"),
            color = pageBg
        ) {
            Box(
                modifier = Modifier.fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 640.dp)
                        .windowInsetsPadding(
                            safeInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                        ),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 1. Header Banner + Action Pills (adaptif per nama sekolah)
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_admin_home_mountain_school),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .matchParentSize()
                                    .alpha(if (isDarkSurface) 0.14f else 0.24f)
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                pageBg.copy(alpha = 0.28f),
                                                pageBg.copy(alpha = 0.62f),
                                                pageBg
                                            )
                                        )
                                    )
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .windowInsetsPadding(safeInsets.only(WindowInsetsSides.Top))
                                    .padding(horizontal = 14.dp, vertical = 10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Top bar: Hari Ini | (+ Add) (Back <-)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        onClick = {
                                            viewedYear = todayTriple.first
                                            viewedMonth = todayTriple.second
                                            selectedDateKey = IndonesianCalendarHelper.dateKey(
                                                todayTriple.first,
                                                todayTriple.second,
                                                todayTriple.third
                                            )
                                        },
                                        shape = RoundedCornerShape(20.dp),
                                        color = cardBg.copy(alpha = 0.94f),
                                        border = BorderStroke(1.dp, borderSubtle),
                                        shadowElevation = 1.dp,
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 40.dp)
                                            .testTag("btn_calendar_today")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CalendarMonth,
                                                contentDescription = null,
                                                tint = emeraldAccent,
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Text(
                                                text = if (isEn) "Today" else "Hari Ini",
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            onClick = {
                                                editingNote = null
                                                showNoteEditorDialog = true
                                            },
                                            shape = CircleShape,
                                            color = cardBg.copy(alpha = 0.94f),
                                            border = BorderStroke(1.dp, borderSubtle),
                                            shadowElevation = 1.dp,
                                            modifier = Modifier
                                                .size(40.dp)
                                                .testTag("btn_calendar_add_note")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = if (isEn) "Add School Note" else "Tambah Agenda Sekolah",
                                                    tint = emeraldAccent,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                        Surface(
                                            onClick = onDismiss,
                                            shape = CircleShape,
                                            color = cardBg.copy(alpha = 0.94f),
                                            border = BorderStroke(1.dp, borderSubtle),
                                            shadowElevation = 1.dp,
                                            modifier = Modifier
                                                .size(40.dp)
                                                .testTag("btn_calendar_close")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                    contentDescription = if (isEn) "Close Calendar" else "Tutup Kalender",
                                                    tint = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.size(20.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(6.dp))

                                Text(
                                    text = if (isEn) "SCHOOL & JAVANESE CALENDAR" else "KALENDER SEKOLAH & JAWA",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    letterSpacing = 1.1.sp,
                                    color = emeraldAccent
                                )
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = IndonesianCalendarHelper.formatFullGregorianHeader(
                                        selectedParsed.first,
                                        selectedParsed.second,
                                        selectedParsed.third,
                                        isEn = isEn
                                    ),
                                    fontSize = 20.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.testTag("text_calendar_selected_date")
                                )
                                Spacer(modifier = Modifier.height(5.dp))
                                Surface(
                                    shape = RoundedCornerShape(14.dp),
                                    color = emeraldPillBg,
                                    border = BorderStroke(1.dp, emeraldPillBorder)
                                ) {
                                    Text(
                                        text = "${selectedDateInfo.combinedHeaderBadge}  •  ${selectedDateInfo.hijriBadgeLabel}",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDarkSurface) Color(0xFFA7F3D0) else Color(0xFF065F46),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .padding(horizontal = 12.dp, vertical = 4.dp)
                                            .testTag("text_calendar_jawa_hijri_badge")
                                    )
                                }
                                Spacer(modifier = Modifier.height(5.dp))
                                Text(
                                    text = activeSchoolDisplayName.uppercase(),
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("text_calendar_school_name")
                                )

                                Spacer(modifier = Modifier.height(10.dp))

                                // 2 Pill Action Buttons: Agenda Bulan (N) + Libur <Year>
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        onClick = { showMonthlyAgendaDialog = true },
                                        shape = RoundedCornerShape(22.dp),
                                        color = if (isDarkSurface) Color(0xFF065F46) else headerForestGreen,
                                        shadowElevation = 2.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 42.dp)
                                            .testTag("btn_calendar_monthly_agenda")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.EventNote,
                                                contentDescription = null,
                                                tint = Color(0xFFFDE68A),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isEn) "Month Agenda (${monthNotes.size})"
                                                else "Agenda Bulan (${monthNotes.size})",
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Surface(
                                        onClick = { showYearHolidaysDialog = true },
                                        shape = RoundedCornerShape(22.dp),
                                        color = if (isDarkSurface) Color(0xFF2B2412) else Color(0xFFFFFBEB),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isDarkSurface) Color(0xFFF59E0B).copy(alpha = 0.45f) else Color(0xFFFDE68A)
                                        ),
                                        shadowElevation = 1.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 42.dp)
                                            .testTag("btn_calendar_year_holidays")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = Color(0xFFD97706),
                                                modifier = Modifier.size(16.dp)
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = if (isEn) "Holidays $viewedYear" else "Libur $viewedYear",
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDarkSurface) Color(0xFFFDE68A) else Color(0xFF1F2937),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Month & Year Navigation Bar
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            shape = RoundedCornerShape(22.dp),
                            color = cardBg,
                            border = BorderStroke(1.dp, borderSubtle),
                            shadowElevation = 1.5.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { viewedYear = (viewedYear - 1).coerceAtLeast(1950) },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .testTag("btn_calendar_prev_year")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardDoubleArrowLeft,
                                            contentDescription = if (isEn) "Previous Year" else "Tahun Sebelumnya",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            if (viewedMonth == 1) {
                                                viewedYear = (viewedYear - 1).coerceAtLeast(1950)
                                                viewedMonth = 12
                                            } else {
                                                viewedMonth--
                                            }
                                        },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .testTag("btn_calendar_prev_month")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                            contentDescription = if (isEn) "Previous Month" else "Bulan Sebelumnya",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = IndonesianCalendarHelper.formatMonthYearTitle(viewedYear, viewedMonth, isEn),
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = IndonesianCalendarHelper.formatJavaneseMonthSpan(viewedYear, viewedMonth),
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = emeraldAccent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = {
                                            if (viewedMonth == 12) {
                                                viewedYear = (viewedYear + 1).coerceAtMost(2100)
                                                viewedMonth = 1
                                            } else {
                                                viewedMonth++
                                            }
                                        },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .testTag("btn_calendar_next_month")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = if (isEn) "Next Month" else "Bulan Berikutnya",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewedYear = (viewedYear + 1).coerceAtMost(2100) },
                                        modifier = Modifier
                                            .size(36.dp)
                                            .testTag("btn_calendar_next_year")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardDoubleArrowRight,
                                            contentDescription = if (isEn) "Next Year" else "Tahun Berikutnya",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Compact 7-Column Calendar Grid Card
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            shape = RoundedCornerShape(22.dp),
                            color = cardBg,
                            border = BorderStroke(1.dp, borderSubtle),
                            shadowElevation = 2.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                // Weekday Headers
                                val dayShorts = if (isEn) {
                                    IndonesianCalendarHelper.DAY_SHORTS_EN
                                } else {
                                    IndonesianCalendarHelper.DAY_SHORTS_ID
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    dayShorts.forEachIndexed { idx, label ->
                                        val pillBg = when (idx) {
                                            0 -> Color(0xFFB91C1C)
                                            5 -> Color(0xFF15803D)
                                            6 -> Color(0xFF1D4ED8)
                                            else -> if (isDarkSurface) Color(0xFF334155) else Color(0xFF2E3B4E)
                                        }
                                        Surface(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(10.dp),
                                            color = pillBg
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                modifier = Modifier.padding(vertical = 6.dp)
                                            )
                                        }
                                    }
                                }

                                // Calendar Weeks (5 or 6 rows)
                                val weeks = gridCells.chunked(7)
                                weeks.forEach { week ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        week.forEach { cell ->
                                            val dayNotes = notesByDateKey[cell.dateKey].orEmpty()
                                            val isSelected = cell.dateKey == selectedDateKey
                                            CompactCalendarDayCell(
                                                cell = cell,
                                                hasSchoolNotes = dayNotes.isNotEmpty(),
                                                isSelected = isSelected,
                                                isDarkSurface = isDarkSurface,
                                                onClick = {
                                                    selectedDateKey = cell.dateKey
                                                    if (!cell.isCurrentMonth) {
                                                        viewedYear = cell.year
                                                        viewedMonth = cell.month
                                                    }
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Info Hari & Libur Nasional Card
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            shape = RoundedCornerShape(20.dp),
                            color = cardBg,
                            border = BorderStroke(1.dp, borderSubtle),
                            shadowElevation = 1.5.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        Text(
                                            text = if (isEn) "Holidays & National Days" else "Info Hari & Libur Nasional",
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = emeraldPillBg,
                                            border = BorderStroke(0.8.dp, emeraldPillBorder)
                                        ) {
                                            Text(
                                                text = if (hasRemoteHolidayCache) {
                                                    if (isEn) "Indonesia Database (Synced $viewedYear)"
                                                    else "Database Indonesia (Tersinkron $viewedYear)"
                                                } else {
                                                    if (isEn) "Indonesia Database (Saved)"
                                                    else "Database Indonesia (Tersimpan)"
                                                },
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isDarkSurface) Color(0xFFA7F3D0) else Color(0xFF047857),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    Surface(
                                        onClick = {
                                            if (!isRefreshingHolidays) {
                                                isRefreshingHolidays = true
                                                scope.launch {
                                                    val res = IndonesianCalendarHelper.refreshRemoteHolidaysForYear(
                                                        context,
                                                        viewedYear
                                                    )
                                                    isRefreshingHolidays = false
                                                    holidayRefreshVersion++
                                                    val msg = res.fold(
                                                        onSuccess = { count ->
                                                            if (isEn) "Holiday data for $viewedYear refreshed ($count items)."
                                                            else "Info libur $viewedYear diperbarui ($count entri)."
                                                        },
                                                        onFailure = {
                                                            if (isEn) "Using offline Indonesia holiday database."
                                                            else "Menggunakan database libur nasional offline."
                                                        }
                                                    )
                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                }
                                            }
                                        },
                                        shape = CircleShape,
                                        color = if (isDarkSurface) Color(0xFF064E3B).copy(alpha = 0.55f) else Color(0xFFF1F5F9),
                                        modifier = Modifier
                                            .size(38.dp)
                                            .testTag("btn_calendar_refresh_holidays")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (isRefreshingHolidays) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(16.dp),
                                                    strokeWidth = 2.dp,
                                                    color = emeraldAccent
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Default.Refresh,
                                                    contentDescription = if (isEn) "Refresh Holidays" else "Segarkan Info Libur",
                                                    tint = emeraldAccent,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(color = borderSubtle)

                                if (monthHolidays.isEmpty()) {
                                    Text(
                                        text = if (isEn) "No national holidays recorded in this month."
                                        else "Tidak ada hari libur nasional / peringatan di bulan ini.",
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(vertical = 4.dp)
                                    )
                                } else {
                                    monthHolidays.forEach { holiday ->
                                        val isPeringatan = holiday.type == HolidayType.PERINGATAN
                                        val badgeBg = when {
                                            isDarkSurface && isPeringatan -> Color(0xFF4C1D95).copy(alpha = 0.55f)
                                            isDarkSurface -> Color(0xFF7F1D1D).copy(alpha = 0.55f)
                                            isPeringatan -> Color(0xFFFCE7F3)
                                            else -> Color(0xFFFEE2E2)
                                        }
                                        val badgeAccent = when {
                                            isDarkSurface && isPeringatan -> Color(0xFFE9D5FF)
                                            isDarkSurface -> Color(0xFFFCA5A5)
                                            isPeringatan -> Color(0xFF9333EA)
                                            else -> Color(0xFFDC2626)
                                        }
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { selectedDateKey = holiday.dateKey }
                                                .padding(vertical = 3.dp, horizontal = 2.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(10.dp),
                                                color = badgeBg,
                                                modifier = Modifier.size(36.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = holiday.day.toString(),
                                                        fontSize = 13.5.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = badgeAccent
                                                    )
                                                }
                                            }
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(1.dp)
                                            ) {
                                                Text(
                                                    text = holiday.title,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 2,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = holiday.typeLabel(isEn),
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Medium,
                                                    color = badgeAccent
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 5. Catatan <BULAN> <TAHUN> (Catatan/Agenda Sekolah)
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 2.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    val monthTitle = IndonesianCalendarHelper.formatMonthYearTitle(viewedYear, viewedMonth, isEn)
                                    Text(
                                        text = if (isEn) "Notes $monthTitle" else "Catatan $monthTitle",
                                        fontSize = 14.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isEn) {
                                            "Tap any calendar date to write a school agenda"
                                        } else {
                                            "Ketuk tanggal pada kalender untuk menulis catatan sekolah"
                                        },
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Surface(
                                    onClick = {
                                        editingNote = null
                                        showNoteEditorDialog = true
                                    },
                                    shape = RoundedCornerShape(18.dp),
                                    color = cardBg,
                                    border = BorderStroke(1.dp, borderSubtle),
                                    shadowElevation = 1.dp,
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 38.dp)
                                        .testTag("btn_calendar_add_catatan")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            tint = emeraldAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = if (isEn) "Note" else "Catatan",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = emeraldAccent
                                        )
                                    }
                                }
                            }

                            if (monthNotes.isEmpty()) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(16.dp),
                                    color = cardBg,
                                    border = BorderStroke(1.dp, borderSubtle)
                                ) {
                                    Text(
                                        text = if (isEn) {
                                            "No school agenda or notes yet for this month. Tap + Note to add one."
                                        } else {
                                            "Belum ada agenda atau catatan sekolah di bulan ini. Tekan + Catatan untuk menambahkan."
                                        },
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 14.dp)
                                    )
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    monthNotes.forEach { note ->
                                        val isNoteSelectedDate = note.dateKey == selectedDateKey
                                        val canManage = SchoolCalendarHelper.canManageNote(
                                            note = note,
                                            currentUsername = currentUsername,
                                            currentWaliName = currentWaliName,
                                            isAdmin = isAdmin,
                                            isAnakSuperAdmin = isAnakSuperAdmin
                                        )
                                        val noteBg = when {
                                            isDarkSurface && isNoteSelectedDate -> Color(0xFF064E3B).copy(alpha = 0.55f)
                                            isDarkSurface -> MaterialTheme.colorScheme.surfaceContainerLow
                                            isNoteSelectedDate -> Color(0xFFE6FBF0)
                                            else -> Color(0xFFF2FDF6)
                                        }
                                        val noteBorder = when {
                                            isNoteSelectedDate -> emeraldAccent
                                            isDarkSurface -> MaterialTheme.colorScheme.outlineVariant
                                            else -> Color(0xFFBCEBD0)
                                        }
                                        Surface(
                                            onClick = {
                                                selectedDateKey = note.dateKey
                                                if (canManage) {
                                                    editingNote = note
                                                    showNoteEditorDialog = true
                                                }
                                            },
                                            shape = RoundedCornerShape(16.dp),
                                            color = noteBg,
                                            border = BorderStroke(if (isNoteSelectedDate) 1.4.dp else 1.dp, noteBorder),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("card_calendar_note_${note.id}")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(20.dp)
                                                        .clip(CircleShape)
                                                        .border(2.2.dp, emeraldAccent, CircleShape)
                                                )
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                    ) {
                                                        Surface(
                                                            shape = RoundedCornerShape(10.dp),
                                                            color = emeraldPillBg
                                                        ) {
                                                            Text(
                                                                text = SchoolCalendarHelper.categoryLabel(note.category, isEn),
                                                                fontSize = 10.5.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = if (isDarkSurface) Color(0xFFA7F3D0) else Color(0xFF047857),
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                            )
                                                        }
                                                        Text(
                                                            text = IndonesianCalendarHelper.formatCompactDateId(note.dateKey, isEn),
                                                            fontSize = 11.5.sp,
                                                            fontWeight = FontWeight.Medium,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                    Text(
                                                        text = note.title,
                                                        fontSize = 13.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    if (note.description.isNotBlank() && !note.description.equals(note.title, ignoreCase = true)) {
                                                        Text(
                                                            text = note.description,
                                                            fontSize = 12.sp,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            maxLines = 3,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    }
                                                }
                                                if (canManage) {
                                                    IconButton(
                                                        onClick = {
                                                            onDeleteNote(note) { _, msg ->
                                                                if (msg.isNotBlank()) {
                                                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                                                }
                                                            }
                                                        },
                                                        modifier = Modifier
                                                            .size(36.dp)
                                                            .testTag("btn_delete_calendar_note_${note.id}")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.DeleteOutline,
                                                            contentDescription = if (isEn) "Delete Note" else "Hapus Catatan",
                                                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                            modifier = Modifier.size(18.dp)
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
        }
    }

    if (showNoteEditorDialog) {
        SchoolCalendarNoteEditorDialog(
            initialDateKey = editingNote?.dateKey ?: selectedDateKey,
            existingNote = editingNote,
            isEn = isEn,
            onDismiss = {
                showNoteEditorDialog = false
                editingNote = null
            },
            onConfirmSave = { targetDateKey, targetMillis, category, title, desc ->
                onSaveNote(editingNote, targetDateKey, targetMillis, category, title, desc) { ok, msg ->
                    if (msg.isNotBlank()) {
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                    if (ok) {
                        IndonesianCalendarHelper.parseDateKey(targetDateKey)?.let { (y, m, _) ->
                            viewedYear = y
                            viewedMonth = m
                            selectedDateKey = targetDateKey
                        }
                        showNoteEditorDialog = false
                        editingNote = null
                    }
                }
            }
        )
    }

    if (showMonthlyAgendaDialog) {
        MonthlyAgendaSummaryDialog(
            monthTitle = IndonesianCalendarHelper.formatMonthYearTitle(viewedYear, viewedMonth, isEn),
            notes = monthNotes,
            isEn = isEn,
            onSelectNote = { note ->
                selectedDateKey = note.dateKey
                showMonthlyAgendaDialog = false
            },
            onAddNote = {
                showMonthlyAgendaDialog = false
                editingNote = null
                showNoteEditorDialog = true
            },
            onDismiss = { showMonthlyAgendaDialog = false }
        )
    }

    if (showYearHolidaysDialog) {
        YearHolidaysDialog(
            year = viewedYear,
            holidays = yearHolidays,
            isEn = isEn,
            onSelectHoliday = { holiday ->
                viewedYear = holiday.year
                viewedMonth = holiday.month
                selectedDateKey = holiday.dateKey
                showYearHolidaysDialog = false
            },
            onDismiss = { showYearHolidaysDialog = false }
        )
    }
}

@Composable
private fun CompactCalendarDayCell(
    cell: CalendarDayCell,
    hasSchoolNotes: Boolean,
    isSelected: Boolean,
    isDarkSurface: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isHolidayOrSunday = cell.isSunday || cell.hasNationalHoliday
    val isPeringatanOnly = !cell.hasNationalHoliday && cell.hasCommemorativeDay

    val cellBg = when {
        !cell.isCurrentMonth -> Color.Transparent
        cell.hasNationalHoliday -> if (isDarkSurface) Color(0xFF7F1D1D).copy(alpha = 0.28f) else Color(0xFFFEF2F2)
        isPeringatanOnly -> if (isDarkSurface) Color(0xFF581C87).copy(alpha = 0.28f) else Color(0xFFFDF2F8)
        hasSchoolNotes -> if (isDarkSurface) Color(0xFF064E3B).copy(alpha = 0.34f) else Color(0xFFF0FDF4)
        else -> Color.Transparent
    }

    val borderStroke: BorderStroke? = when {
        isSelected -> {
            val selectedBorderColor = when {
                isHolidayOrSunday -> Color(0xFFDC2626)
                cell.isSaturday -> Color(0xFF1D4ED8)
                else -> Color(0xFF065F46)
            }
            BorderStroke(2.dp, selectedBorderColor)
        }
        cell.isToday && cell.isCurrentMonth -> {
            BorderStroke(1.2.dp, Color(0xFF10B981))
        }
        else -> null
    }

    val dayTextColor = when {
        !cell.isCurrentMonth -> when {
            isHolidayOrSunday -> Color(0xFFEF4444).copy(alpha = 0.38f)
            cell.isFriday -> Color(0xFF16A34A).copy(alpha = 0.38f)
            cell.isSaturday -> Color(0xFF2563EB).copy(alpha = 0.38f)
            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.32f)
        }
        isHolidayOrSunday -> if (isDarkSurface) Color(0xFFFCA5A5) else Color(0xFFDC2626)
        isPeringatanOnly -> if (isDarkSurface) Color(0xFFE9D5FF) else Color(0xFF9333EA)
        cell.isFriday -> if (isDarkSurface) Color(0xFF6EE7B7) else Color(0xFF15803D)
        cell.isSaturday -> if (isDarkSurface) Color(0xFF93C5FD) else Color(0xFF1D4ED8)
        else -> MaterialTheme.colorScheme.onSurface
    }

    val pasaranTextColor = when {
        !cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.42f)
        isHolidayOrSunday -> dayTextColor.copy(alpha = 0.85f)
        isPeringatanOnly -> dayTextColor.copy(alpha = 0.85f)
        cell.isFriday || cell.isSaturday -> dayTextColor.copy(alpha = 0.88f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(11.dp),
        color = cellBg,
        border = borderStroke,
        modifier = modifier
            .defaultMinSize(minHeight = 46.dp)
            .testTag("calendar_cell_${cell.dateKey}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp, horizontal = 1.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(1.dp)
        ) {
            Text(
                text = cell.day.toString(),
                fontSize = 13.5.sp,
                fontWeight = if (cell.isToday || isSelected || cell.hasNationalHoliday) FontWeight.Bold else FontWeight.Medium,
                color = dayTextColor,
                maxLines = 1
            )
            Text(
                text = cell.info.shortCellLabel,
                fontSize = 8.sp,
                fontWeight = FontWeight.Medium,
                color = pasaranTextColor,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
            Row(
                modifier = Modifier.height(6.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (cell.isCurrentMonth && cell.hasNationalHoliday) {
                    Box(
                        modifier = Modifier
                            .size(4.5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFEF4444))
                    )
                }
                if (cell.isCurrentMonth && cell.hasCommemorativeDay) {
                    Box(
                        modifier = Modifier
                            .size(4.5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFA855F7))
                    )
                }
                if (cell.isCurrentMonth && hasSchoolNotes) {
                    Box(
                        modifier = Modifier
                            .size(4.5.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF059669))
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SchoolCalendarNoteEditorDialog(
    initialDateKey: String,
    existingNote: SchoolCalendarNote?,
    isEn: Boolean,
    onDismiss: () -> Unit,
    onConfirmSave: (
        dateKey: String,
        dateMillis: Long,
        category: String,
        title: String,
        description: String
    ) -> Unit
) {
    var selectedDateKey by remember(initialDateKey) { mutableStateOf(initialDateKey) }
    var category by remember(existingNote) {
        mutableStateOf(existingNote?.category ?: SchoolCalendarHelper.CATEGORY_AGENDA_SEKOLAH)
    }
    var title by remember(existingNote) { mutableStateOf(existingNote?.title.orEmpty()) }
    var description by remember(existingNote) { mutableStateOf(existingNote?.description.orEmpty()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val parsedDate = remember(selectedDateKey) {
        IndonesianCalendarHelper.parseDateKey(selectedDateKey) ?: IndonesianCalendarHelper.todayTriple()
    }
    val dateMillis = remember(parsedDate) {
        IndonesianCalendarHelper.dateMillisFor(parsedDate.first, parsedDate.second, parsedDate.third)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = when {
                    existingNote != null && isEn -> "Edit School Agenda"
                    existingNote != null -> "Ubah Agenda Sekolah"
                    isEn -> "Add School Agenda / Note"
                    else -> "Tambah Agenda / Catatan Sekolah"
                },
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    onClick = { showDatePicker = true },
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = if (isEn) "Selected Date" else "Tanggal Agenda",
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = IndonesianCalendarHelper.formatFullGregorianHeader(
                                    parsedDate.first,
                                    parsedDate.second,
                                    parsedDate.third,
                                    isEn
                                ),
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SchoolCalendarHelper.ALL_CATEGORIES.forEach { cat ->
                        val selected = category == cat
                        FilterChip(
                            selected = selected,
                            onClick = { category = cat },
                            label = {
                                Text(
                                    text = SchoolCalendarHelper.categoryLabel(cat, isEn),
                                    fontSize = 11.5.sp
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFF047857),
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text(if (isEn) "Agenda Title" else "Judul Agenda / Kegiatan") },
                    placeholder = {
                        Text(if (isEn) "e.g. Exam Week, Eksebisi" else "Contoh: Penilaian Akhir, Eksebisi")
                    },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_calendar_note_title")
                )

                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text(if (isEn) "Description / Notes" else "Keterangan / Catatan") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_calendar_note_desc")
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmSave(selectedDateKey, dateMillis, category, title, description)
                },
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF047857)),
                modifier = Modifier.testTag("btn_save_calendar_note")
            ) {
                Text(if (isEn) "Save" else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isEn) "Cancel" else "Batal")
            }
        }
    )

    if (showDatePicker) {
        val utcInitMillis = remember(parsedDate) {
            Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                set(Calendar.YEAR, parsedDate.first)
                set(Calendar.MONTH, parsedDate.second - 1)
                set(Calendar.DAY_OF_MONTH, parsedDate.third)
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = utcInitMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { picked ->
                            val utc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
                                timeInMillis = picked
                            }
                            selectedDateKey = IndonesianCalendarHelper.dateKey(
                                utc.get(Calendar.YEAR),
                                utc.get(Calendar.MONTH) + 1,
                                utc.get(Calendar.DAY_OF_MONTH)
                            )
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(if (isEn) "Choose" else "Pilih")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(if (isEn) "Cancel" else "Batal")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun MonthlyAgendaSummaryDialog(
    monthTitle: String,
    notes: List<SchoolCalendarNote>,
    isEn: Boolean,
    onSelectNote: (SchoolCalendarNote) -> Unit,
    onAddNote: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEn) "Agenda • $monthTitle" else "Agenda Bulan • $monthTitle",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            if (notes.isEmpty()) {
                Text(
                    text = if (isEn) "No school agenda saved in $monthTitle yet."
                    else "Belum ada agenda sekolah tersimpan di $monthTitle.",
                    fontSize = 13.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((notes.size * 68).coerceIn(120, 340).dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(notes, key = { it.id }) { note ->
                        Surface(
                            onClick = { onSelectNote(note) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = "${IndonesianCalendarHelper.formatCompactDateId(note.dateKey, isEn)} • ${SchoolCalendarHelper.categoryLabel(note.category, isEn)}",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF047857)
                                )
                                Text(
                                    text = note.title,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                if (note.description.isNotBlank() && !note.description.equals(note.title, ignoreCase = true)) {
                                    Text(
                                        text = note.description,
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onAddNote,
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF047857))
            ) {
                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text(if (isEn) "Add Agenda" else "Tambah Agenda")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isEn) "Close" else "Tutup")
            }
        }
    )
}

@Composable
private fun YearHolidaysDialog(
    year: Int,
    holidays: List<IndonesianHoliday>,
    isEn: Boolean,
    onSelectHoliday: (IndonesianHoliday) -> Unit,
    onDismiss: () -> Unit
) {
    var filterType by remember { mutableStateOf<HolidayType?>(null) }
    val filtered = remember(holidays, filterType) {
        if (filterType == null) holidays else holidays.filter { it.type == filterType }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEn) "National Holidays $year" else "Daftar Libur & Peringatan $year",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = filterType == null,
                        onClick = { filterType = null },
                        label = { Text(if (isEn) "All (${holidays.size})" else "Semua (${holidays.size})", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = filterType == HolidayType.LIBUR_NASIONAL,
                        onClick = { filterType = HolidayType.LIBUR_NASIONAL },
                        label = { Text(if (isEn) "National" else "Libur Nasional", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = filterType == HolidayType.CUTI_BERSAMA,
                        onClick = { filterType = HolidayType.CUTI_BERSAMA },
                        label = { Text(if (isEn) "Joint Leave" else "Cuti Bersama", fontSize = 11.sp) }
                    )
                    FilterChip(
                        selected = filterType == HolidayType.PERINGATAN,
                        onClick = { filterType = HolidayType.PERINGATAN },
                        label = { Text(if (isEn) "Commemorative" else "Peringatan", fontSize = 11.sp) }
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(filtered, key = { "${it.dateKey}_${it.title}" }) { item ->
                        val isPeringatan = item.type == HolidayType.PERINGATAN
                        val accent = if (isPeringatan) Color(0xFF9333EA) else Color(0xFFDC2626)
                        Surface(
                            onClick = { onSelectHoliday(item) },
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            border = BorderStroke(0.8.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = IndonesianCalendarHelper.formatCompactDateId(item.dateKey, isEn),
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = accent,
                                    modifier = Modifier.width(82.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.title,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = item.typeLabel(isEn),
                                        fontSize = 10.5.sp,
                                        color = accent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            OutlinedButton(onClick = onDismiss) {
                Text(if (isEn) "Close" else "Tutup")
            }
        }
    )
}
