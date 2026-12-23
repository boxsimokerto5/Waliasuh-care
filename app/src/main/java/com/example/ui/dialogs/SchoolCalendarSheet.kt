package com.example.ui.dialogs

import android.widget.Toast
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.KeyboardDoubleArrowLeft
import androidx.compose.material.icons.filled.KeyboardDoubleArrowRight
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.BiasAlignment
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
import com.example.util.i18n.LocalAppStrings
import kotlinx.coroutines.launch

@Composable
fun SchoolCalendarSheet(
    schoolProfile: SchoolProfile,
    calendarNotes: List<SchoolCalendarNote>,
    currentUsername: String?,
    currentWaliName: String?,
    isAdmin: Boolean,
    isAnakSuperAdmin: Boolean,
    isAnakAdminSekolah: Boolean = false,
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

    val pageBg = if (isDarkSurface) MaterialTheme.colorScheme.background else Color(0xFFF3F8F5)
    val cardBg = if (isDarkSurface) MaterialTheme.colorScheme.surfaceContainerLow else Color.White
    val borderSubtle = if (isDarkSurface) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.42f) else Color(0xFFDFEAE3)
    val headerForestGreen = Color(0xFF065F46)
    val emeraldAccent = if (isDarkSurface) Color(0xFF34D399) else Color(0xFF047857)
    val blueAccent = if (isDarkSurface) Color(0xFF60A5FA) else Color(0xFF2563EB)
    val violetAccent = if (isDarkSurface) Color(0xFFC084FC) else Color(0xFF7C3AED)
    val emeraldPillBg = if (isDarkSurface) Color(0xFF064E3B).copy(alpha = 0.85f) else Color(0xFFDCFCE7)
    val emeraldPillBorder = if (isDarkSurface) Color(0xFF34D399).copy(alpha = 0.50f) else Color(0xFF86EFAC)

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
                    contentPadding = PaddingValues(bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    // 1. Compact Header Banner + Action Pills
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_calendar_students_banner),
                                contentDescription = null,
                                contentScale = ContentScale.Crop,
                                alignment = BiasAlignment(0f, 0.22f),
                                modifier = Modifier
                                    .matchParentSize()
                                    .alpha(if (isDarkSurface) 0.28f else 0.52f)
                            )
                            Box(
                                modifier = Modifier
                                    .matchParentSize()
                                    .background(
                                        Brush.verticalGradient(
                                            colors = if (isDarkSurface) {
                                                listOf(
                                                    pageBg.copy(alpha = 0.34f),
                                                    pageBg.copy(alpha = 0.58f),
                                                    pageBg.copy(alpha = 0.86f),
                                                    pageBg
                                                )
                                            } else {
                                                listOf(
                                                    pageBg.copy(alpha = 0.14f),
                                                    pageBg.copy(alpha = 0.36f),
                                                    pageBg.copy(alpha = 0.72f),
                                                    pageBg
                                                )
                                            }
                                        )
                                    )
                            )

                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .windowInsetsPadding(safeInsets.only(WindowInsetsSides.Top))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                // Top Bar: Hari Ini | KALENDER SEKOLAH & JAWA | + <-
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
                                        shape = RoundedCornerShape(18.dp),
                                        color = cardBg.copy(alpha = 0.95f),
                                        border = BorderStroke(1.dp, borderSubtle),
                                        shadowElevation = 1.dp,
                                        modifier = Modifier
                                            .defaultMinSize(minHeight = 34.dp)
                                            .testTag("btn_calendar_today")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.CalendarMonth,
                                                contentDescription = null,
                                                tint = emeraldAccent,
                                                modifier = Modifier.size(14.dp)
                                            )
                                            Text(
                                                text = if (isEn) "Today" else "Hari Ini",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                        }
                                    }

                                    Text(
                                        text = if (isEn) "SCHOOL & JAVANESE CALENDAR" else "KALENDER SEKOLAH & JAWA",
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.8.sp,
                                        color = emeraldAccent,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .weight(1f)
                                            .padding(horizontal = 6.dp),
                                        textAlign = TextAlign.Center
                                    )

                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(
                                            onClick = {
                                                editingNote = null
                                                showNoteEditorDialog = true
                                            },
                                            shape = CircleShape,
                                            color = emeraldAccent,
                                            shadowElevation = 1.dp,
                                            modifier = Modifier
                                                .size(34.dp)
                                                .testTag("btn_calendar_add_note")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Default.Add,
                                                    contentDescription = if (isEn) "Add School Note" else "Tambah Agenda Sekolah",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        Surface(
                                            onClick = onDismiss,
                                            shape = CircleShape,
                                            color = cardBg.copy(alpha = 0.95f),
                                            border = BorderStroke(1.dp, borderSubtle),
                                            shadowElevation = 1.dp,
                                            modifier = Modifier
                                                .size(34.dp)
                                                .testTag("btn_calendar_close")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                                    contentDescription = if (isEn) "Close Calendar" else "Tutup Kalender",
                                                    tint = MaterialTheme.colorScheme.onSurface,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(3.dp))

                                Text(
                                    text = IndonesianCalendarHelper.formatFullGregorianHeader(
                                        selectedParsed.first,
                                        selectedParsed.second,
                                        selectedParsed.third,
                                        isEn = isEn
                                    ),
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("text_calendar_selected_date")
                                )

                                Spacer(modifier = Modifier.height(3.dp))

                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = emeraldPillBg,
                                    border = BorderStroke(0.9.dp, emeraldPillBorder)
                                ) {
                                    Text(
                                        text = "${selectedDateInfo.combinedHeaderBadge}  •  ${selectedDateInfo.hijriBadgeLabel}",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isDarkSurface) Color(0xFFA7F3D0) else Color(0xFF065F46),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                        modifier = Modifier
                                            .padding(horizontal = 10.dp, vertical = 2.5.dp)
                                            .testTag("text_calendar_jawa_hijri_badge")
                                    )
                                }

                                Spacer(modifier = Modifier.height(2.dp))

                                Text(
                                    text = activeSchoolDisplayName.uppercase(),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.82f),
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.testTag("text_calendar_school_name")
                                )

                                Spacer(modifier = Modifier.height(6.dp))

                                // Dual Pill Action Buttons: Agenda Bulan (N) + Libur <Year>
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Surface(
                                        onClick = { showMonthlyAgendaDialog = true },
                                        shape = RoundedCornerShape(18.dp),
                                        color = if (isDarkSurface) Color(0xFF065F46) else headerForestGreen,
                                        shadowElevation = 1.5.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 36.dp)
                                            .testTag("btn_calendar_monthly_agenda")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.EventNote,
                                                contentDescription = null,
                                                tint = Color(0xFFFDE68A),
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = if (isEn) "Month Agenda (${monthNotes.size})"
                                                else "Agenda Bulan (${monthNotes.size})",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Surface(
                                        onClick = { showYearHolidaysDialog = true },
                                        shape = RoundedCornerShape(18.dp),
                                        color = if (isDarkSurface) Color(0xFF2B2412) else Color(0xFFFFFBEB),
                                        border = BorderStroke(
                                            1.dp,
                                            if (isDarkSurface) Color(0xFFF59E0B).copy(alpha = 0.45f) else Color(0xFFFCD34D)
                                        ),
                                        shadowElevation = 1.dp,
                                        modifier = Modifier
                                            .weight(1f)
                                            .defaultMinSize(minHeight = 36.dp)
                                            .testTag("btn_calendar_year_holidays")
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                            horizontalArrangement = Arrangement.Center,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Star,
                                                contentDescription = null,
                                                tint = Color(0xFFD97706),
                                                modifier = Modifier.size(15.dp)
                                            )
                                            Spacer(modifier = Modifier.width(5.dp))
                                            Text(
                                                text = if (isEn) "Holidays $viewedYear" else "Libur $viewedYear",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDarkSurface) Color(0xFFFDE68A) else Color(0xFF92400E),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Compact Month & Year Navigation Bar
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = cardBg,
                            border = BorderStroke(1.dp, borderSubtle),
                            shadowElevation = 1.dp
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 4.dp, vertical = 3.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    IconButton(
                                        onClick = { viewedYear = (viewedYear - 1).coerceAtLeast(1950) },
                                        modifier = Modifier
                                            .size(32.dp)
                                            .testTag("btn_calendar_prev_year")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardDoubleArrowLeft,
                                            contentDescription = if (isEn) "Previous Year" else "Tahun Sebelumnya",
                                            tint = blueAccent,
                                            modifier = Modifier.size(16.dp)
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
                                            .size(32.dp)
                                            .testTag("btn_calendar_prev_month")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                            contentDescription = if (isEn) "Previous Month" else "Bulan Sebelumnya",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }

                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Text(
                                        text = IndonesianCalendarHelper.formatMonthYearTitle(viewedYear, viewedMonth, isEn),
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = IndonesianCalendarHelper.formatJavaneseMonthSpan(viewedYear, viewedMonth),
                                        fontSize = 10.5.sp,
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
                                            .size(32.dp)
                                            .testTag("btn_calendar_next_month")
                                    ) {
                                        Icon(
                                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                            contentDescription = if (isEn) "Next Month" else "Bulan Berikutnya",
                                            tint = MaterialTheme.colorScheme.onSurface,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { viewedYear = (viewedYear + 1).coerceAtMost(2100) },
                                        modifier = Modifier
                                            .size(32.dp)
                                            .testTag("btn_calendar_next_year")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.KeyboardDoubleArrowRight,
                                            contentDescription = if (isEn) "Next Year" else "Tahun Berikutnya",
                                            tint = blueAccent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 3. Tight 7-Column Calendar Grid Card (fits comfortably in single frame)
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            shape = RoundedCornerShape(18.dp),
                            color = cardBg,
                            border = BorderStroke(1.dp, borderSubtle),
                            shadowElevation = 1.5.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 8.dp, vertical = 7.dp),
                                verticalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                val dayShorts = if (isEn) {
                                    IndonesianCalendarHelper.DAY_SHORTS_EN
                                } else {
                                    IndonesianCalendarHelper.DAY_SHORTS_ID
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    dayShorts.forEachIndexed { idx, label ->
                                        val pillBg = when (idx) {
                                            0 -> Color(0xFFDC2626)
                                            5 -> Color(0xFF059669)
                                            6 -> Color(0xFF2563EB)
                                            else -> if (isDarkSurface) Color(0xFF334155) else Color(0xFF334155)
                                        }
                                        Surface(
                                            modifier = Modifier.weight(1f),
                                            shape = RoundedCornerShape(8.dp),
                                            color = pillBg
                                        ) {
                                            Text(
                                                text = label,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color.White,
                                                textAlign = TextAlign.Center,
                                                maxLines = 1,
                                                modifier = Modifier.padding(vertical = 4.dp)
                                            )
                                        }
                                    }
                                }

                                val weeks = gridCells.chunked(7)
                                weeks.forEach { week ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                                    ) {
                                        week.forEach { cell ->
                                            val dayNotes = notesByDateKey[cell.dateKey].orEmpty()
                                            val isSelected = cell.dateKey == selectedDateKey
                                            CompactCalendarDayCell(
                                                cell = cell,
                                                dayNotes = dayNotes,
                                                isSelected = isSelected,
                                                isDarkSurface = isDarkSurface,
                                                onClick = {
                                                    selectedDateKey = cell.dateKey
                                                    if (!cell.isCurrentMonth) {
                                                        viewedYear = cell.year
                                                        viewedMonth = cell.month
                                                    }
                                                    editingNote = null
                                                    showNoteEditorDialog = true
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 4. Compact Info Hari & Libur Nasional Card
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = cardBg,
                            border = BorderStroke(1.dp, borderSubtle),
                            shadowElevation = 1.dp
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalArrangement = Arrangement.spacedBy(5.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(
                                        modifier = Modifier.weight(1f),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = if (isEn) "Holidays & Info" else "Info Hari & Libur",
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = emeraldPillBg,
                                            border = BorderStroke(0.7.dp, emeraldPillBorder)
                                        ) {
                                            Text(
                                                text = if (hasRemoteHolidayCache) {
                                                    if (isEn) "Synced $viewedYear" else "Sinkron $viewedYear"
                                                } else {
                                                    if (isEn) "Saved" else "Lokal"
                                                },
                                                fontSize = 9.5.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (isDarkSurface) Color(0xFFA7F3D0) else Color(0xFF047857),
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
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
                                            .size(32.dp)
                                            .testTag("btn_calendar_refresh_holidays")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            if (isRefreshingHolidays) {
                                                CircularProgressIndicator(
                                                    modifier = Modifier.size(14.dp),
                                                    strokeWidth = 2.dp,
                                                    color = emeraldAccent
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Default.Refresh,
                                                    contentDescription = if (isEn) "Refresh Holidays" else "Segarkan Info Libur",
                                                    tint = emeraldAccent,
                                                    modifier = Modifier.size(16.dp)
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
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(vertical = 2.dp)
                                    )
                                } else {
                                    monthHolidays.forEach { holiday ->
                                        val hStyle = CalendarPalette.forHolidayType(holiday.type, isDarkSurface)
                                        Surface(
                                            onClick = {
                                                selectedDateKey = holiday.dateKey
                                                editingNote = null
                                                showNoteEditorDialog = true
                                            },
                                            shape = RoundedCornerShape(10.dp),
                                            color = hStyle.container.copy(alpha = 0.65f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = hStyle.accent.copy(alpha = 0.16f),
                                                    modifier = Modifier.size(28.dp)
                                                ) {
                                                    Box(contentAlignment = Alignment.Center) {
                                                        Text(
                                                            text = holiday.day.toString(),
                                                            fontSize = 12.sp,
                                                            fontWeight = FontWeight.ExtraBold,
                                                            color = hStyle.badgeText
                                                        )
                                                    }
                                                }
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = holiday.title,
                                                        fontSize = 12.sp,
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = holiday.typeLabel(isEn),
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Medium,
                                                        color = hStyle.badgeText
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 5. Compact Multi-Color Catatan & Agenda Bulan Section
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 2.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(1f),
                                    verticalArrangement = Arrangement.spacedBy(1.dp)
                                ) {
                                    val monthTitle = IndonesianCalendarHelper.formatMonthYearTitle(viewedYear, viewedMonth, isEn)
                                    Text(
                                        text = if (isEn) "Notes $monthTitle" else "Catatan $monthTitle",
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isEn) {
                                            "Tap any date cell to slide up & add an agenda"
                                        } else {
                                            "Ketuk tanggal di kalender untuk langsung tambah agenda"
                                        },
                                        fontSize = 11.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Surface(
                                    onClick = {
                                        editingNote = null
                                        showNoteEditorDialog = true
                                    },
                                    shape = RoundedCornerShape(16.dp),
                                    color = if (isDarkSurface) Color(0xFF4C1D95).copy(alpha = 0.45f) else Color(0xFFF5F3FF),
                                    border = BorderStroke(1.dp, violetAccent.copy(alpha = 0.45f)),
                                    modifier = Modifier
                                        .defaultMinSize(minHeight = 34.dp)
                                        .testTag("btn_calendar_add_catatan")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Add,
                                            contentDescription = null,
                                            tint = violetAccent,
                                            modifier = Modifier.size(15.dp)
                                        )
                                        Text(
                                            text = if (isEn) "Note" else "Catatan",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = violetAccent
                                        )
                                    }
                                }
                            }

                            if (monthNotes.isEmpty()) {
                                Surface(
                                    modifier = Modifier.fillMaxWidth(),
                                    shape = RoundedCornerShape(14.dp),
                                    color = cardBg,
                                    border = BorderStroke(1.dp, borderSubtle)
                                ) {
                                    Text(
                                        text = if (isEn) {
                                            "No school agenda or notes yet for this month. Tap any date or + Note."
                                        } else {
                                            "Belum ada agenda di bulan ini. Ketuk tanggal pada kalender atau + Catatan."
                                        },
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp)
                                    )
                                }
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    monthNotes.forEach { note ->
                                        val style = CalendarPalette.forNoteCategory(note.category, isDarkSurface)
                                        val isNoteSelectedDate = note.dateKey == selectedDateKey
                                        val canManage = SchoolCalendarHelper.canManageNote(
                                            note = note,
                                            currentUsername = currentUsername,
                                            currentWaliName = currentWaliName,
                                            isAdmin = isAdmin,
                                            isAnakSuperAdmin = isAnakSuperAdmin,
                                            isAnakAdminSekolah = isAnakAdminSekolah
                                        )
                                        Surface(
                                            onClick = {
                                                selectedDateKey = note.dateKey
                                                if (canManage) {
                                                    editingNote = note
                                                    showNoteEditorDialog = true
                                                }
                                            },
                                            shape = RoundedCornerShape(14.dp),
                                            color = style.container,
                                            border = BorderStroke(
                                                if (isNoteSelectedDate) 1.5.dp else 1.dp,
                                                if (isNoteSelectedDate) style.accent else style.border
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .testTag("card_calendar_note_${note.id}")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(9.dp)
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .width(4.dp)
                                                        .height(34.dp)
                                                        .clip(CircleShape)
                                                        .background(style.accent)
                                                )
                                                Column(
                                                    modifier = Modifier.weight(1f),
                                                    verticalArrangement = Arrangement.spacedBy(2.dp)
                                                ) {
                                                    Row(
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        Surface(
                                                            shape = RoundedCornerShape(8.dp),
                                                            color = style.accent.copy(alpha = 0.14f)
                                                        ) {
                                                            Text(
                                                                text = SchoolCalendarHelper.categoryLabel(note.category, isEn),
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.Bold,
                                                                color = style.badgeText,
                                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 1.5.dp)
                                                            )
                                                        }
                                                        Text(
                                                            text = IndonesianCalendarHelper.formatCompactDateId(note.dateKey, isEn),
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Medium,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                    Text(
                                                        text = note.title,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaterialTheme.colorScheme.onSurface,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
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
                                                            .size(34.dp)
                                                            .testTag("btn_delete_calendar_note_${note.id}")
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Default.DeleteOutline,
                                                            contentDescription = if (isEn) "Delete Note" else "Hapus Catatan",
                                                            tint = Color(0xFFEF4444),
                                                            modifier = Modifier.size(17.dp)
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

                // All Pop-Ups Slide Smoothly Up From The Bottom
                SchoolCalendarAgendaBottomSheet(
                    visible = showNoteEditorDialog,
                    safeInsets = safeInsets,
                    initialDateKey = editingNote?.dateKey ?: selectedDateKey,
                    existingNote = editingNote,
                    notesByDateKey = notesByDateKey,
                    holidaysByDateKey = holidaysForGridMap,
                    currentUsername = currentUsername,
                    currentWaliName = currentWaliName,
                    isAdmin = isAdmin,
                    isAnakSuperAdmin = isAnakSuperAdmin,
                    isAnakAdminSekolah = isAnakAdminSekolah,
                    isEn = isEn,
                    onEditExistingNote = { note -> editingNote = note },
                    onDeleteExistingNote = { note ->
                        onDeleteNote(note) { _, msg ->
                            if (msg.isNotBlank()) {
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    },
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

                MonthlyAgendaBottomSheet(
                    visible = showMonthlyAgendaDialog,
                    safeInsets = safeInsets,
                    monthTitle = IndonesianCalendarHelper.formatMonthYearTitle(viewedYear, viewedMonth, isEn),
                    notes = monthNotes,
                    isEn = isEn,
                    onSelectNote = { note ->
                        selectedDateKey = note.dateKey
                        showMonthlyAgendaDialog = false
                        val canManage = SchoolCalendarHelper.canManageNote(
                            note = note,
                            currentUsername = currentUsername,
                            currentWaliName = currentWaliName,
                            isAdmin = isAdmin,
                            isAnakSuperAdmin = isAnakSuperAdmin,
                            isAnakAdminSekolah = isAnakAdminSekolah
                        )
                        editingNote = if (canManage) note else null
                        showNoteEditorDialog = true
                    },
                    onAddNote = {
                        showMonthlyAgendaDialog = false
                        editingNote = null
                        showNoteEditorDialog = true
                    },
                    onDismiss = { showMonthlyAgendaDialog = false }
                )

                YearHolidaysBottomSheet(
                    visible = showYearHolidaysDialog,
                    safeInsets = safeInsets,
                    year = viewedYear,
                    holidays = yearHolidays,
                    isEn = isEn,
                    onSelectHoliday = { holiday ->
                        viewedYear = holiday.year
                        viewedMonth = holiday.month
                        selectedDateKey = holiday.dateKey
                        showYearHolidaysDialog = false
                        editingNote = null
                        showNoteEditorDialog = true
                    },
                    onDismiss = { showYearHolidaysDialog = false }
                )
            }
        }
    }
}

@Composable
private fun CompactCalendarDayCell(
    cell: CalendarDayCell,
    dayNotes: List<SchoolCalendarNote>,
    isSelected: Boolean,
    isDarkSurface: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isHolidayOrSunday = cell.isSunday || cell.hasNationalHoliday
    val isPeringatanOnly = !cell.hasNationalHoliday && cell.hasCommemorativeDay
    val primaryNote = dayNotes.firstOrNull()
    val hasSchoolNotes = dayNotes.isNotEmpty()
    val primaryNoteStyle = primaryNote?.let { CalendarPalette.forNoteCategory(it.category, isDarkSurface) }

    val cellBg = when {
        !cell.isCurrentMonth -> Color.Transparent
        cell.hasNationalHoliday -> if (isDarkSurface) Color(0xFF7F1D1D).copy(alpha = 0.28f) else Color(0xFFFEF2F2)
        isPeringatanOnly -> if (isDarkSurface) Color(0xFF581C87).copy(alpha = 0.28f) else Color(0xFFFAF5FF)
        primaryNoteStyle != null -> primaryNoteStyle.container
        else -> Color.Transparent
    }

    val borderStroke: BorderStroke? = when {
        isSelected -> {
            val selectedBorderColor = when {
                isHolidayOrSunday -> Color(0xFFDC2626)
                cell.isSaturday -> Color(0xFF2563EB)
                primaryNoteStyle != null -> primaryNoteStyle.accent
                else -> Color(0xFF059669)
            }
            BorderStroke(1.8.dp, selectedBorderColor)
        }
        cell.isToday && cell.isCurrentMonth -> {
            BorderStroke(1.2.dp, Color(0xFF10B981))
        }
        else -> null
    }

    val dayTextColor = when {
        !cell.isCurrentMonth -> when {
            isHolidayOrSunday -> Color(0xFFEF4444).copy(alpha = 0.36f)
            cell.isFriday -> Color(0xFF16A34A).copy(alpha = 0.36f)
            cell.isSaturday -> Color(0xFF2563EB).copy(alpha = 0.36f)
            else -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.30f)
        }
        isHolidayOrSunday -> if (isDarkSurface) Color(0xFFFCA5A5) else Color(0xFFDC2626)
        isPeringatanOnly -> if (isDarkSurface) Color(0xFFE9D5FF) else Color(0xFF9333EA)
        cell.isFriday -> if (isDarkSurface) Color(0xFF6EE7B7) else Color(0xFF059669)
        cell.isSaturday -> if (isDarkSurface) Color(0xFF93C5FD) else Color(0xFF2563EB)
        else -> MaterialTheme.colorScheme.onSurface
    }

    val pasaranTextColor = when {
        !cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.40f)
        isHolidayOrSunday || isPeringatanOnly || cell.isFriday || cell.isSaturday -> dayTextColor.copy(alpha = 0.85f)
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(9.dp),
        color = cellBg,
        border = borderStroke,
        modifier = modifier
            .defaultMinSize(minHeight = 37.dp)
            .testTag("calendar_cell_${cell.dateKey}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 2.dp, horizontal = 1.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(0.5.dp)
        ) {
            Text(
                text = cell.day.toString(),
                fontSize = 12.5.sp,
                fontWeight = if (cell.isToday || isSelected || cell.hasNationalHoliday) FontWeight.Bold else FontWeight.Medium,
                color = dayTextColor,
                maxLines = 1
            )
            Text(
                text = cell.info.shortCellLabel,
                fontSize = 7.5.sp,
                fontWeight = FontWeight.Medium,
                color = pasaranTextColor,
                maxLines = 1,
                overflow = TextOverflow.Clip
            )
            Row(
                modifier = Modifier.height(5.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (cell.isCurrentMonth && cell.hasNationalHoliday) {
                    val hasCuti = cell.holidays.any { it.type == HolidayType.CUTI_BERSAMA }
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(if (hasCuti && cell.holidays.none { it.type == HolidayType.LIBUR_NASIONAL }) Color(0xFFF59E0B) else Color(0xFFEF4444))
                    )
                }
                if (cell.isCurrentMonth && cell.hasCommemorativeDay) {
                    Box(
                        modifier = Modifier
                            .size(4.dp)
                            .clip(CircleShape)
                            .background(Color(0xFFA855F7))
                    )
                }
                if (cell.isCurrentMonth && hasSchoolNotes) {
                    dayNotes
                        .map { SchoolCalendarHelper.normalizeCategory(it.category) }
                        .distinct()
                        .take(3)
                        .forEach { cat ->
                            val dotColor = CalendarPalette.forNoteCategory(cat, isDarkSurface).accent
                            Box(
                                modifier = Modifier
                                    .size(4.dp)
                                    .clip(CircleShape)
                                    .background(dotColor)
                            )
                        }
                }
            }
        }
    }
}
