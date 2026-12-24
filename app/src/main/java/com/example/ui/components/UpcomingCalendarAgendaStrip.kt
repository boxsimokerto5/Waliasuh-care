package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.SchoolCalendarHelper
import com.example.data.model.SchoolCalendarNote
import com.example.util.i18n.LocalAppStrings

private data class AgendaAccentPalette(
    val bgLight: Color,
    val bgDark: Color,
    val borderLight: Color,
    val borderDark: Color,
    val accent: Color,
    val badgeBgLight: Color,
    val badgeBgDark: Color,
    val badgeTextLight: Color,
    val badgeTextDark: Color
)

private fun agendaPaletteFor(category: String): AgendaAccentPalette = when (
    SchoolCalendarHelper.normalizeCategory(category)
) {
    SchoolCalendarHelper.CATEGORY_AGENDA_ASRAMA -> AgendaAccentPalette(
        bgLight = Color(0xFFF3E8FF),
        bgDark = Color(0xFF3B0764).copy(alpha = 0.62f),
        borderLight = Color(0xFFD8B4FE),
        borderDark = Color(0xFF9333EA).copy(alpha = 0.55f),
        accent = Color(0xFF7E22CE),
        badgeBgLight = Color(0xFFE9D5FF),
        badgeBgDark = Color(0xFF581C87),
        badgeTextLight = Color(0xFF6B21A8),
        badgeTextDark = Color(0xFFE9D5FF)
    )
    SchoolCalendarHelper.CATEGORY_CATATAN -> AgendaAccentPalette(
        bgLight = Color(0xFFF5F3FF),
        bgDark = Color(0xFF2E1065).copy(alpha = 0.58f),
        borderLight = Color(0xFFC4B5FD),
        borderDark = Color(0xFF7C3AED).copy(alpha = 0.52f),
        accent = Color(0xFF5B21B6),
        badgeBgLight = Color(0xFFEDE9FE),
        badgeBgDark = Color(0xFF4C1D95),
        badgeTextLight = Color(0xFF4C1D95),
        badgeTextDark = Color(0xFFDDD6FE)
    )
    else -> AgendaAccentPalette(
        bgLight = Color(0xFFF5F3FF),
        bgDark = Color(0xFF2E1065).copy(alpha = 0.60f),
        borderLight = Color(0xFFDDD6FE),
        borderDark = Color(0xFF7C3AED).copy(alpha = 0.55f),
        accent = Color(0xFF6D28D9),
        badgeBgLight = Color(0xFFEDE9FE),
        badgeBgDark = Color(0xFF4C1D95),
        badgeTextLight = Color(0xFF5B21B6),
        badgeTextDark = Color(0xFFDDD6FE)
    )
}

@Composable
fun UpcomingCalendarAgendaStrip(
    notes: List<SchoolCalendarNote>,
    nowMillis: Long,
    onOpenCalendar: () -> Unit,
    modifier: Modifier = Modifier
) {
    if (notes.isEmpty()) return

    val isEn = LocalAppStrings.current.isEnglish
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val listState = rememberLazyListState()
    val snapBehavior = rememberSnapFlingBehavior(lazyListState = listState)

    Column(
        modifier = modifier
            .fillMaxWidth()
            .testTag("upcoming_calendar_agenda_strip"),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(22.dp)
                        .clip(CircleShape)
                        .background(if (isDarkSurface) Color(0xFF4C1D95) else Color(0xFFEDE9FE)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = if (isDarkSurface) Color(0xFFDDD6FE) else Color(0xFF6D28D9),
                        modifier = Modifier.size(13.dp)
                    )
                }
                Text(
                    text = if (isEn) "Upcoming Agenda" else "Agenda Kalender",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isDarkSurface) Color(0xFF4C1D95) else Color(0xFFEDE9FE)
                ) {
                    Text(
                        text = "${notes.size}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDarkSurface) Color(0xFFEDE9FE) else Color(0xFF5B21B6),
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onOpenCalendar)
                    .heightIn(min = 36.dp)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
                    .testTag("btn_upcoming_agenda_open_calendar")
            ) {
                Text(
                    text = if (isEn) "Calendar" else "Kalender",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDarkSurface) Color(0xFFC4B5FD) else Color(0xFF6D28D9)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = if (isEn) "Open School Calendar" else "Buka Kalender Sekolah",
                    tint = if (isDarkSurface) Color(0xFFC4B5FD) else Color(0xFF6D28D9),
                    modifier = Modifier.size(16.dp)
                )
            }
        }

        if (notes.size == 1) {
            UpcomingAgendaCard(
                note = notes.first(),
                nowMillis = nowMillis,
                isEn = isEn,
                isDarkSurface = isDarkSurface,
                onClick = onOpenCalendar,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            LazyRow(
                state = listState,
                flingBehavior = snapBehavior,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(end = 4.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                items(
                    items = notes,
                    key = { "dash_agenda_${it.id}_${it.dateKey}" }
                ) { note ->
                    UpcomingAgendaCard(
                        note = note,
                        nowMillis = nowMillis,
                        isEn = isEn,
                        isDarkSurface = isDarkSurface,
                        onClick = onOpenCalendar,
                        modifier = Modifier.width(268.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun UpcomingAgendaCard(
    note: SchoolCalendarNote,
    nowMillis: Long,
    isEn: Boolean,
    isDarkSurface: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val palette = agendaPaletteFor(note.category)
    val daysAway = SchoolCalendarHelper.daysFromToday(note, nowMillis) ?: 99
    val relLabel = SchoolCalendarHelper.relativeDayLabel(note, nowMillis, isEn)
    val shortDate = SchoolCalendarHelper.shortDateDisplay(note, isEn)
    val catLabel = SchoolCalendarHelper.categoryLabel(note.category, isEn)

    val relBg = when (daysAway) {
        0 -> if (isDarkSurface) Color(0xFF991B1B) else Color(0xFFFEE2E2)
        1 -> if (isDarkSurface) Color(0xFF92400E) else Color(0xFFFEF3C7)
        else -> if (isDarkSurface) palette.badgeBgDark else palette.badgeBgLight
    }
    val relFg = when (daysAway) {
        0 -> if (isDarkSurface) Color(0xFFFECACA) else Color(0xFFB91C1C)
        1 -> if (isDarkSurface) Color(0xFFFDE68A) else Color(0xFF92400E)
        else -> if (isDarkSurface) palette.badgeTextDark else palette.badgeTextLight
    }

    Card(
        modifier = modifier
            .heightIn(min = 68.dp)
            .clickable(onClick = onClick)
            .testTag("card_upcoming_agenda_${note.id}"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isDarkSurface) palette.bgDark else palette.bgLight
        ),
        border = BorderStroke(
            width = 1.dp,
            color = if (isDarkSurface) palette.borderDark else palette.borderLight
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 11.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(3.5.dp)
                    .height(42.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(palette.accent)
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = relBg
                    ) {
                        Text(
                            text = relLabel,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = relFg,
                            maxLines = 1,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isDarkSurface) palette.badgeBgDark else palette.badgeBgLight
                    ) {
                        Text(
                            text = catLabel,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDarkSurface) palette.badgeTextDark else palette.badgeTextLight,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.5.dp)
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Text(
                        text = shortDate,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1
                    )
                }
                Text(
                    text = note.title.trim(),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (note.description.isNotBlank()) {
                    Text(
                        text = note.description.trim(),
                        fontSize = 11.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}
