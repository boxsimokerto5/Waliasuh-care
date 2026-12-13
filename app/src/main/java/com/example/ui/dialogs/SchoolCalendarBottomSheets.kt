package com.example.ui.dialogs

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SchoolCalendarHelper
import com.example.data.model.SchoolCalendarNote
import com.example.util.HolidayType
import com.example.util.IndonesianCalendarHelper
import com.example.util.IndonesianHoliday

internal data class CalendarAccentStyle(
    val accent: Color,
    val container: Color,
    val border: Color,
    val badgeText: Color,
    val icon: ImageVector
)

internal object CalendarPalette {
    fun forNoteCategory(category: String, isDark: Boolean): CalendarAccentStyle {
        return when (SchoolCalendarHelper.normalizeCategory(category)) {
            SchoolCalendarHelper.CATEGORY_AGENDA_ASRAMA -> CalendarAccentStyle(
                accent = if (isDark) Color(0xFF60A5FA) else Color(0xFF2563EB),
                container = if (isDark) Color(0xFF1E3A8A).copy(alpha = 0.36f) else Color(0xFFEFF6FF),
                border = if (isDark) Color(0xFF60A5FA).copy(alpha = 0.45f) else Color(0xFFBFDBFE),
                badgeText = if (isDark) Color(0xFFBFDBFE) else Color(0xFF1D4ED8),
                icon = Icons.Default.Home
            )
            SchoolCalendarHelper.CATEGORY_CATATAN -> CalendarAccentStyle(
                accent = if (isDark) Color(0xFFC084FC) else Color(0xFF7C3AED),
                container = if (isDark) Color(0xFF4C1D95).copy(alpha = 0.38f) else Color(0xFFF5F3FF),
                border = if (isDark) Color(0xFFC084FC).copy(alpha = 0.45f) else Color(0xFFDDD6FE),
                badgeText = if (isDark) Color(0xFFE9D5FF) else Color(0xFF6D28D9),
                icon = Icons.Default.Edit
            )
            else -> CalendarAccentStyle(
                accent = if (isDark) Color(0xFF34D399) else Color(0xFF059669),
                container = if (isDark) Color(0xFF064E3B).copy(alpha = 0.40f) else Color(0xFFECFDF5),
                border = if (isDark) Color(0xFF34D399).copy(alpha = 0.45f) else Color(0xFFA7F3D0),
                badgeText = if (isDark) Color(0xFFA7F3D0) else Color(0xFF047857),
                icon = Icons.Default.School
            )
        }
    }

    fun forHolidayType(type: HolidayType, isDark: Boolean): CalendarAccentStyle {
        return when (type) {
            HolidayType.CUTI_BERSAMA -> CalendarAccentStyle(
                accent = if (isDark) Color(0xFFFBBF24) else Color(0xFFD97706),
                container = if (isDark) Color(0xFF78350F).copy(alpha = 0.40f) else Color(0xFFFFFBEB),
                border = if (isDark) Color(0xFFFBBF24).copy(alpha = 0.45f) else Color(0xFFFDE68A),
                badgeText = if (isDark) Color(0xFFFDE68A) else Color(0xFFB45309),
                icon = Icons.Default.Star
            )
            HolidayType.PERINGATAN -> CalendarAccentStyle(
                accent = if (isDark) Color(0xFFE879F9) else Color(0xFF9333EA),
                container = if (isDark) Color(0xFF581C87).copy(alpha = 0.40f) else Color(0xFFFAF5FF),
                border = if (isDark) Color(0xFFE879F9).copy(alpha = 0.45f) else Color(0xFFE9D5FF),
                badgeText = if (isDark) Color(0xFFF5D0FE) else Color(0xFF7E22CE),
                icon = Icons.Default.EventNote
            )
            HolidayType.LIBUR_NASIONAL -> CalendarAccentStyle(
                accent = if (isDark) Color(0xFFF87171) else Color(0xFFDC2626),
                container = if (isDark) Color(0xFF7F1D1D).copy(alpha = 0.42f) else Color(0xFFFEF2F2),
                border = if (isDark) Color(0xFFF87171).copy(alpha = 0.45f) else Color(0xFFFECACA),
                badgeText = if (isDark) Color(0xFFFECACA) else Color(0xFFB91C1C),
                icon = Icons.Default.Star
            )
        }
    }
}

@Composable
internal fun SlideUpCalendarBottomSheetShell(
    visible: Boolean,
    safeInsets: WindowInsets,
    sheetTestTag: String,
    accentGradient: List<Color>,
    onDismiss: () -> Unit,
    content: @Composable ColumnScope.() -> Unit
) {
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val sheetBg = if (isDarkSurface) MaterialTheme.colorScheme.surfaceContainerLow else Color.White
    val handleColor = if (isDarkSurface) Color.White.copy(alpha = 0.28f) else Color(0xFFCBD5E1)

    BackHandler(enabled = visible) {
        onDismiss()
    }

    AnimatedVisibility(
        visible = visible,
        enter = fadeIn(animationSpec = tween(220)),
        exit = fadeOut(animationSpec = tween(180))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(Color.Black.copy(alpha = if (isDarkSurface) 0.62f else 0.45f)),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss
                    )
            )

            Surface(
                shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp),
                color = sheetBg,
                shadowElevation = 14.dp,
                border = BorderStroke(
                    1.dp,
                    if (isDarkSurface) Color.White.copy(alpha = 0.12f) else Color(0xFFE2E8F0)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .imePadding()
                    .windowInsetsPadding(
                        safeInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom)
                    )
                    .animateEnterExit(
                        enter = slideInVertically(
                            animationSpec = spring(
                                dampingRatio = 0.86f,
                                stiffness = Spring.StiffnessMediumLow
                            )
                        ) { fullHeight -> fullHeight },
                        exit = slideOutVertically(
                            animationSpec = tween(200)
                        ) { fullHeight -> fullHeight }
                    )
                    .testTag(sheetTestTag)
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    // Colorful top gradient accent strip
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(4.dp)
                            .background(Brush.horizontalGradient(accentGradient))
                    )
                    // Drag Handle
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 4.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(42.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(handleColor)
                        )
                    }
                    content()
                }
            }
        }
    }
}

@Composable
internal fun SchoolCalendarAgendaBottomSheet(
    visible: Boolean,
    safeInsets: WindowInsets,
    initialDateKey: String,
    existingNote: SchoolCalendarNote?,
    notesByDateKey: Map<String, List<SchoolCalendarNote>>,
    holidaysByDateKey: Map<String, List<IndonesianHoliday>>,
    currentUsername: String?,
    currentWaliName: String?,
    isAdmin: Boolean,
    isAnakSuperAdmin: Boolean,
    isAnakAdminSekolah: Boolean = false,
    isEn: Boolean,
    onEditExistingNote: (SchoolCalendarNote) -> Unit,
    onDeleteExistingNote: (SchoolCalendarNote) -> Unit,
    onDismiss: () -> Unit,
    onConfirmSave: (
        dateKey: String,
        dateMillis: Long,
        category: String,
        title: String,
        description: String
    ) -> Unit
) {
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    var selectedDateKey by remember(initialDateKey, existingNote?.id, visible) {
        mutableStateOf(existingNote?.dateKey ?: initialDateKey)
    }
    var category by remember(existingNote?.id, initialDateKey, visible) {
        mutableStateOf(existingNote?.category ?: SchoolCalendarHelper.CATEGORY_AGENDA_SEKOLAH)
    }
    var title by remember(existingNote?.id, initialDateKey, visible) {
        mutableStateOf(existingNote?.title.orEmpty())
    }
    var description by remember(existingNote?.id, initialDateKey, visible) {
        mutableStateOf(existingNote?.description.orEmpty())
    }
    var showDateChooserSheet by remember(visible) { mutableStateOf(false) }

    val parsedDate = remember(selectedDateKey) {
        IndonesianCalendarHelper.parseDateKey(selectedDateKey) ?: IndonesianCalendarHelper.todayTriple()
    }
    val selectedDateInfo = remember(parsedDate) {
        IndonesianCalendarHelper.computeDateInfo(parsedDate.first, parsedDate.second, parsedDate.third)
    }
    val dateMillis = remember(parsedDate) {
        IndonesianCalendarHelper.dateMillisFor(parsedDate.first, parsedDate.second, parsedDate.third)
    }

    val dayNotes = notesByDateKey[selectedDateKey].orEmpty()
    val dayHolidays = holidaysByDateKey[selectedDateKey].orEmpty()
    val activeCategoryStyle = CalendarPalette.forNoteCategory(category, isDarkSurface)

    SlideUpCalendarBottomSheetShell(
        visible = visible,
        safeInsets = safeInsets,
        sheetTestTag = "sheet_calendar_note_editor",
        accentGradient = listOf(
            Color(0xFF059669),
            Color(0xFF2563EB),
            Color(0xFF7C3AED),
            Color(0xFFF59E0B)
        ),
        onDismiss = {
            if (showDateChooserSheet) {
                showDateChooserSheet = false
            } else {
                onDismiss()
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 620.dp)
                .padding(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Sheet Header Row (pinned)
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = when {
                            existingNote != null && isEn -> "Edit Agenda"
                            existingNote != null -> "Ubah Agenda"
                            isEn -> "Add Date Agenda"
                            else -> "Tambah Agenda"
                        },
                        fontSize = 17.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isEn) "Tap category color & write school or dorm plans"
                        else "Pilih warna kategori lalu tulis agenda sekolah atau asrama",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(38.dp)
                        .testTag("btn_close_agenda_sheet")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = if (isEn) "Close" else "Tutup",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
            // Colorful Date Banner (clickable -> slide-up date chooser)
            Surface(
                onClick = { showDateChooserSheet = true },
                shape = RoundedCornerShape(16.dp),
                color = activeCategoryStyle.container,
                border = BorderStroke(1.2.dp, activeCategoryStyle.border),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("btn_calendar_change_date")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Text(
                            text = IndonesianCalendarHelper.formatFullGregorianHeader(
                                parsedDate.first,
                                parsedDate.second,
                                parsedDate.third,
                                isEn
                            ),
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.testTag("text_sheet_selected_date")
                        )
                        Text(
                            text = "${selectedDateInfo.combinedHeaderBadge} • ${selectedDateInfo.hijriBadgeLabel}",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = activeCategoryStyle.badgeText
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = activeCategoryStyle.accent.copy(alpha = 0.14f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = if (isEn) "Change Date" else "Ganti Tanggal",
                                tint = activeCategoryStyle.accent,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = if (isEn) "Date" else "Ganti",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = activeCategoryStyle.accent
                            )
                        }
                    }
                }
            }

            // National Holidays / Commemorative Day Badges on this Date
            if (dayHolidays.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    dayHolidays.forEach { holiday ->
                        val hStyle = CalendarPalette.forHolidayType(holiday.type, isDarkSurface)
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = hStyle.container,
                            border = BorderStroke(1.dp, hStyle.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = hStyle.icon,
                                    contentDescription = null,
                                    tint = hStyle.accent,
                                    modifier = Modifier.size(16.dp)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = holiday.title,
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = holiday.typeLabel(isEn),
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = hStyle.badgeText
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Existing Agendas on this Date (quick preview, edit, delete)
            if (existingNote == null && dayNotes.isNotEmpty()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text(
                        text = if (isEn) "Agendas on this date (${dayNotes.size})"
                        else "Agenda pada tanggal ini (${dayNotes.size})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    dayNotes.forEach { note ->
                        val style = CalendarPalette.forNoteCategory(note.category, isDarkSurface)
                        val canManage = SchoolCalendarHelper.canManageNote(
                            note = note,
                            currentUsername = currentUsername,
                            currentWaliName = currentWaliName,
                            isAdmin = isAdmin,
                            isAnakSuperAdmin = isAnakSuperAdmin,
                            isAnakAdminSekolah = isAnakAdminSekolah
                        )
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = style.container,
                            border = BorderStroke(1.dp, style.border),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .width(4.dp)
                                        .height(30.dp)
                                        .clip(CircleShape)
                                        .background(style.accent)
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = SchoolCalendarHelper.categoryLabel(note.category, isEn),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = style.badgeText
                                    )
                                    Text(
                                        text = note.title,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (note.description.isNotBlank() && !note.description.equals(note.title, ignoreCase = true)) {
                                        Text(
                                            text = note.description,
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                if (canManage) {
                                    IconButton(
                                        onClick = { onEditExistingNote(note) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = if (isEn) "Edit" else "Ubah",
                                            tint = style.accent,
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                    IconButton(
                                        onClick = { onDeleteExistingNote(note) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = if (isEn) "Delete" else "Hapus",
                                            tint = Color(0xFFEF4444),
                                            modifier = Modifier.size(16.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                }
            }

            // Multi-Color Category Selector Pills
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SchoolCalendarHelper.ALL_CATEGORIES.forEach { cat ->
                    val style = CalendarPalette.forNoteCategory(cat, isDarkSurface)
                    val selected = SchoolCalendarHelper.normalizeCategory(category) == cat
                    Surface(
                        onClick = { category = cat },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) style.accent else style.container,
                        border = BorderStroke(1.dp, if (selected) style.accent else style.border),
                        modifier = Modifier
                            .defaultMinSize(minHeight = 36.dp)
                            .testTag("chip_calendar_category_${cat.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = style.icon,
                                contentDescription = null,
                                tint = if (selected) Color.White else style.accent,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = SchoolCalendarHelper.categoryLabel(cat, isEn),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (selected) Color.White else style.badgeText
                            )
                        }
                    }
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
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = activeCategoryStyle.accent,
                    focusedLabelColor = activeCategoryStyle.accent
                ),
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
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = activeCategoryStyle.accent,
                    focusedLabelColor = activeCategoryStyle.accent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("input_calendar_note_desc")
            )
            }

            // Bottom Action Row (pinned)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 2.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 46.dp)
                        .testTag("btn_cancel_calendar_note")
                ) {
                    Text(if (isEn) "Cancel" else "Batal", fontWeight = FontWeight.SemiBold)
                }
                Button(
                    onClick = {
                        onConfirmSave(selectedDateKey, dateMillis, category, title, description)
                    },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = activeCategoryStyle.accent,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1.35f)
                        .defaultMinSize(minHeight = 46.dp)
                        .testTag("btn_save_calendar_note")
                ) {
                    Text(
                        text = if (existingNote != null) {
                            if (isEn) "Update Agenda" else "Simpan Perubahan"
                        } else {
                            if (isEn) "Save Agenda" else "Simpan Agenda"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    // Slide-Up Date Chooser Sheet (replaces centered DatePickerDialog)
    SlideUpDatePickerSheet(
        visible = visible && showDateChooserSheet,
        safeInsets = safeInsets,
        currentDateKey = selectedDateKey,
        isEn = isEn,
        onSelectDateKey = { picked ->
            selectedDateKey = picked
            showDateChooserSheet = false
        },
        onDismiss = { showDateChooserSheet = false }
    )
}

@Composable
internal fun SlideUpDatePickerSheet(
    visible: Boolean,
    safeInsets: WindowInsets,
    currentDateKey: String,
    isEn: Boolean,
    onSelectDateKey: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val initialTriple = remember(currentDateKey, visible) {
        IndonesianCalendarHelper.parseDateKey(currentDateKey) ?: IndonesianCalendarHelper.todayTriple()
    }
    var pickerYear by remember(initialTriple, visible) { mutableIntStateOf(initialTriple.first) }
    var pickerMonth by remember(initialTriple, visible) { mutableIntStateOf(initialTriple.second) }
    var pickedKey by remember(currentDateKey, visible) { mutableStateOf(currentDateKey) }
    val todayTriple = remember { IndonesianCalendarHelper.todayTriple() }

    val gridCells = remember(pickerYear, pickerMonth, todayTriple) {
        IndonesianCalendarHelper.buildMonthGridCells(
            year = pickerYear,
            month = pickerMonth,
            today = todayTriple,
            holidaysForGrid = emptyMap()
        )
    }

    SlideUpCalendarBottomSheetShell(
        visible = visible,
        safeInsets = safeInsets,
        sheetTestTag = "sheet_calendar_date_picker",
        accentGradient = listOf(Color(0xFF2563EB), Color(0xFF059669)),
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = if (isEn) "Pick Agenda Date" else "Pilih Tanggal Agenda",
                    fontSize = 15.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                TextButton(
                    onClick = {
                        pickerYear = todayTriple.first
                        pickerMonth = todayTriple.second
                        pickedKey = IndonesianCalendarHelper.dateKey(
                            todayTriple.first,
                            todayTriple.second,
                            todayTriple.third
                        )
                    }
                ) {
                    Text(if (isEn) "Today" else "Hari Ini", fontWeight = FontWeight.Bold)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                IconButton(
                    onClick = {
                        if (pickerMonth == 1) {
                            pickerYear = (pickerYear - 1).coerceAtLeast(1950)
                            pickerMonth = 12
                        } else {
                            pickerMonth--
                        }
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = if (isEn) "Previous Month" else "Bulan Sebelumnya"
                    )
                }
                Text(
                    text = IndonesianCalendarHelper.formatMonthYearTitle(pickerYear, pickerMonth, isEn),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                IconButton(
                    onClick = {
                        if (pickerMonth == 12) {
                            pickerYear = (pickerYear + 1).coerceAtMost(2100)
                            pickerMonth = 1
                        } else {
                            pickerMonth++
                        }
                    },
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = if (isEn) "Next Month" else "Bulan Berikutnya"
                    )
                }
            }

            val dayShorts = if (isEn) IndonesianCalendarHelper.DAY_SHORTS_EN else IndonesianCalendarHelper.DAY_SHORTS_ID
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                dayShorts.forEach { label ->
                    Text(
                        text = label,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            gridCells.chunked(7).forEach { week ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    week.forEach { cell ->
                        val isPicked = cell.dateKey == pickedKey
                        val bg = when {
                            isPicked -> Color(0xFF059669)
                            cell.isToday -> if (isDarkSurface) Color(0xFF064E3B).copy(alpha = 0.5f) else Color(0xFFDCFCE7)
                            else -> Color.Transparent
                        }
                        val fg = when {
                            isPicked -> Color.White
                            !cell.isCurrentMonth -> MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f)
                            cell.isSunday -> if (isDarkSurface) Color(0xFFFCA5A5) else Color(0xFFDC2626)
                            else -> MaterialTheme.colorScheme.onSurface
                        }
                        Surface(
                            onClick = {
                                pickedKey = cell.dateKey
                                if (!cell.isCurrentMonth) {
                                    pickerYear = cell.year
                                    pickerMonth = cell.month
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            color = bg,
                            modifier = Modifier
                                .weight(1f)
                                .defaultMinSize(minHeight = 36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = cell.day.toString(),
                                    fontSize = 12.5.sp,
                                    fontWeight = if (isPicked || cell.isToday) FontWeight.Bold else FontWeight.Medium,
                                    color = fg
                                )
                            }
                        }
                    }
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("btn_cancel_date_picker")
                ) {
                    Text(if (isEn) "Cancel" else "Batal")
                }
                Button(
                    onClick = { onSelectDateKey(pickedKey) },
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                    modifier = Modifier
                        .weight(1.2f)
                        .defaultMinSize(minHeight = 44.dp)
                ) {
                    Text(if (isEn) "Choose" else "Pilih Tanggal", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun MonthlyAgendaBottomSheet(
    visible: Boolean,
    safeInsets: WindowInsets,
    monthTitle: String,
    notes: List<SchoolCalendarNote>,
    isEn: Boolean,
    onSelectNote: (SchoolCalendarNote) -> Unit,
    onAddNote: () -> Unit,
    onDismiss: () -> Unit
) {
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    var selectedCategoryFilter by remember(visible) { mutableStateOf<String?>(null) }

    val filteredNotes = remember(notes, selectedCategoryFilter) {
        if (selectedCategoryFilter == null) notes
        else notes.filter { SchoolCalendarHelper.normalizeCategory(it.category) == selectedCategoryFilter }
    }

    SlideUpCalendarBottomSheetShell(
        visible = visible,
        safeInsets = safeInsets,
        sheetTestTag = "sheet_calendar_monthly_agenda",
        accentGradient = listOf(Color(0xFF059669), Color(0xFF2563EB), Color(0xFF7C3AED)),
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEn) "Agenda • $monthTitle" else "Agenda Bulan • $monthTitle",
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isEn) "${notes.size} recorded agendas & notes"
                        else "${notes.size} agenda & catatan tercatat",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = if (isEn) "Close" else "Tutup",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Colorful Category Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val allSelected = selectedCategoryFilter == null
                Surface(
                    onClick = { selectedCategoryFilter = null },
                    shape = RoundedCornerShape(12.dp),
                    color = if (allSelected) Color(0xFF0F766E) else MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.defaultMinSize(minHeight = 32.dp)
                ) {
                    Text(
                        text = if (isEn) "All (${notes.size})" else "Semua (${notes.size})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (allSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                SchoolCalendarHelper.ALL_CATEGORIES.forEach { cat ->
                    val count = notes.count { SchoolCalendarHelper.normalizeCategory(it.category) == cat }
                    val style = CalendarPalette.forNoteCategory(cat, isDarkSurface)
                    val selected = selectedCategoryFilter == cat
                    Surface(
                        onClick = { selectedCategoryFilter = cat },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) style.accent else style.container,
                        border = BorderStroke(1.dp, if (selected) style.accent else style.border),
                        modifier = Modifier.defaultMinSize(minHeight = 32.dp)
                    ) {
                        Text(
                            text = "${SchoolCalendarHelper.categoryLabel(cat, isEn)} ($count)",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else style.badgeText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            if (filteredNotes.isEmpty()) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.55f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isEn) "No school agenda saved in $monthTitle yet."
                        else "Belum ada agenda tersimpan di $monthTitle.",
                        fontSize = 12.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .heightIn(min = 100.dp, max = 330.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredNotes, key = { it.id }) { note ->
                        val style = CalendarPalette.forNoteCategory(note.category, isDarkSurface)
                        Surface(
                            onClick = { onSelectNote(note) },
                            shape = RoundedCornerShape(14.dp),
                            color = style.container,
                            border = BorderStroke(1.dp, style.border)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 9.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                                    Text(
                                        text = "${IndonesianCalendarHelper.formatCompactDateId(note.dateKey, isEn)} • ${SchoolCalendarHelper.categoryLabel(note.category, isEn)}",
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = style.badgeText
                                    )
                                    Text(
                                        text = note.title,
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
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
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = onDismiss,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("btn_close_monthly_agenda")
                ) {
                    Text(if (isEn) "Close" else "Tutup")
                }
                Button(
                    onClick = onAddNote,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                    modifier = Modifier
                        .weight(1.3f)
                        .defaultMinSize(minHeight = 44.dp)
                        .testTag("btn_monthly_sheet_add_agenda")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color.White)
                    Spacer(Modifier.width(4.dp))
                    Text(if (isEn) "Add Agenda" else "Tambah Agenda", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@Composable
internal fun YearHolidaysBottomSheet(
    visible: Boolean,
    safeInsets: WindowInsets,
    year: Int,
    holidays: List<IndonesianHoliday>,
    isEn: Boolean,
    onSelectHoliday: (IndonesianHoliday) -> Unit,
    onDismiss: () -> Unit
) {
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    var filterType by remember(visible) { mutableStateOf<HolidayType?>(null) }
    val filtered = remember(holidays, filterType) {
        if (filterType == null) holidays else holidays.filter { it.type == filterType }
    }

    SlideUpCalendarBottomSheetShell(
        visible = visible,
        safeInsets = safeInsets,
        sheetTestTag = "sheet_calendar_year_holidays",
        accentGradient = listOf(Color(0xFFDC2626), Color(0xFFF59E0B), Color(0xFF9333EA)),
        onDismiss = onDismiss
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEn) "National Holidays $year" else "Daftar Libur & Peringatan $year",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isEn) "Tap any date to jump to calendar & add agenda"
                        else "Ketuk tanggal untuk menuju kalender & tambah agenda",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss, modifier = Modifier.size(38.dp)) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = if (isEn) "Close" else "Tutup",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                val allSelected = filterType == null
                Surface(
                    onClick = { filterType = null },
                    shape = RoundedCornerShape(12.dp),
                    color = if (allSelected) Color(0xFF334155) else MaterialTheme.colorScheme.surfaceContainerHigh,
                    modifier = Modifier.defaultMinSize(minHeight = 32.dp)
                ) {
                    Text(
                        text = if (isEn) "All (${holidays.size})" else "Semua (${holidays.size})",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (allSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
                listOf(
                    HolidayType.LIBUR_NASIONAL to (if (isEn) "National" else "Libur Nasional"),
                    HolidayType.CUTI_BERSAMA to (if (isEn) "Joint Leave" else "Cuti Bersama"),
                    HolidayType.PERINGATAN to (if (isEn) "Commemorative" else "Peringatan")
                ).forEach { (type, label) ->
                    val style = CalendarPalette.forHolidayType(type, isDarkSurface)
                    val selected = filterType == type
                    Surface(
                        onClick = { filterType = type },
                        shape = RoundedCornerShape(12.dp),
                        color = if (selected) style.accent else style.container,
                        border = BorderStroke(1.dp, if (selected) style.accent else style.border),
                        modifier = Modifier.defaultMinSize(minHeight = 32.dp)
                    ) {
                        Text(
                            text = label,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) Color.White else style.badgeText,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .heightIn(min = 120.dp, max = 350.dp),
                verticalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                items(filtered, key = { "${it.dateKey}_${it.title}" }) { item ->
                    val style = CalendarPalette.forHolidayType(item.type, isDarkSurface)
                    Surface(
                        onClick = { onSelectHoliday(item) },
                        shape = RoundedCornerShape(14.dp),
                        color = style.container,
                        border = BorderStroke(0.9.dp, style.border)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = style.accent.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = IndonesianCalendarHelper.formatCompactDateId(item.dateKey, isEn),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = style.badgeText,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = item.title,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = item.typeLabel(isEn),
                                    fontSize = 10.5.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = style.badgeText
                                )
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onDismiss,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 6.dp)
                    .defaultMinSize(minHeight = 44.dp)
            ) {
                Text(if (isEn) "Close" else "Tutup", fontWeight = FontWeight.SemiBold)
            }
        }
    }
}
