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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.AlertDialog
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
fun ActivityTodaySheet(
    categories: List<ActivityCategory>,
    records: List<ActivityAttendanceRecord>,
    students: List<ChildStudent>,
    initialDateKey: String = ActivityAttendanceHelper.todayDateKey(),
    onOpenInputForCategory: (categoryId: Long?, dateKey: String) -> Unit,
    onQuickUpdateStatus: (ActivityAttendanceRecord, ActivityAttendanceStatus) -> Unit,
    onDeleteRecord: (ActivityAttendanceRecord) -> Unit,
    onExportDailyPdf: (dateKey: String, summary: ActivityDailySummary) -> Unit,
    onShareDailyWhatsapp: (dateKey: String, summary: ActivityDailySummary) -> Unit,
    onDismiss: () -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedDateKey by remember(initialDateKey) { mutableStateOf(initialDateKey) }
    var selectedCategoryFilterId by remember { mutableStateOf<Long?>(null) }
    var selectedStatusFilter by remember { mutableStateOf<String>("ALL") } // ALL, HADIR, IZIN, SAKIT, ALFA
    var pendingDeleteRecord by remember { mutableStateOf<ActivityAttendanceRecord?>(null) }

    val summary = remember(records, selectedDateKey, selectedCategoryFilterId) {
        ActivityAttendanceHelper.computeDailySummary(
            records = records,
            dateKey = selectedDateKey,
            categoryIdFilter = selectedCategoryFilterId
        )
    }

    val activeCats = remember(categories) {
        categories.filter { !it.isDeleted && it.isActive }.sortedBy { it.sortOrder }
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
                    .testTag("sheet_activity_today")
            ) {
                PopupGradientHeader(
                    title = if (isEn) "Today's Activity Attendance" else "Presensi Kegiatan Hari Ini",
                    subtitle = ActivityAttendanceHelper.formatDateReadable(selectedDateKey, isEn),
                    icon = Icons.Default.CheckCircle,
                    palette = PopupHeaderPalettes.EmeraldGreen,
                    onDismiss = onDismiss,
                    closeTestTag = "btn_close_activity_today"
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Date Switcher + KPI Strip + Export Actions
                    item(key = "today_kpi_and_controls") {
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
                                        onClick = { selectedDateKey = shiftDateKey(selectedDateKey, -1) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Prev")
                                    }
                                    Text(
                                        text = ActivityAttendanceHelper.formatDateReadable(selectedDateKey, isEn),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    IconButton(
                                        onClick = { selectedDateKey = shiftDateKey(selectedDateKey, 1) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next")
                                    }
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                HubStatTile("${summary.totalCount}", if (isEn) "Total" else "Tercatat", Color(0xFFF1F5F9), Color(0xFF334155), Modifier.weight(1f))
                                HubStatTile("${summary.hadirCount}", if (isEn) "Present" else "Hadir", Color(0xFFDCFCE7), Color(0xFF15803D), Modifier.weight(1f))
                                HubStatTile("${summary.izinCount}", if (isEn) "Excused" else "Izin", Color(0xFFE0F2FE), Color(0xFF0369A1), Modifier.weight(1f))
                                HubStatTile("${summary.sakitCount}", if (isEn) "Sick" else "Sakit", Color(0xFFFEF3C7), Color(0xFFB45309), Modifier.weight(1f))
                                HubStatTile("${summary.alfaCount}", if (isEn) "Absent" else "Alfa", Color(0xFFFEE2E2), Color(0xFFB91C1C), Modifier.weight(1f))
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
                                activeCats.forEach { cat ->
                                    FilterChip(
                                        selected = selectedCategoryFilterId == cat.id,
                                        onClick = { selectedCategoryFilterId = cat.id },
                                        label = { Text(cat.name, fontSize = 11.5.sp) }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    "ALL" to (if (isEn) "All Status" else "Semua"),
                                    "HADIR" to (if (isEn) "Present" else "Hadir"),
                                    "IZIN" to (if (isEn) "Excused" else "Izin"),
                                    "SAKIT" to (if (isEn) "Sick" else "Sakit"),
                                    "ALFA" to (if (isEn) "Absent" else "Alfa")
                                ).forEach { (code, lbl) ->
                                    FilterChip(
                                        selected = selectedStatusFilter == code,
                                        onClick = { selectedStatusFilter = code },
                                        label = { Text(lbl, fontSize = 11.5.sp) }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = { onExportDailyPdf(selectedDateKey, summary) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                OutlinedButton(
                                    onClick = { onShareDailyWhatsapp(selectedDateKey, summary) },
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                                Button(
                                    onClick = { onOpenInputForCategory(selectedCategoryFilterId, selectedDateKey) },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF047857)),
                                    modifier = Modifier
                                        .weight(1.2f)
                                        .heightIn(min = 48.dp)
                                ) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (isEn) "Add" else "Input", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }

                    if (summary.categoriesHeld.isEmpty()) {
                        item(key = "today_empty_state") {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("empty_activity_today"),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (isEn) "No Attendance Logged Yet" else "Belum Ada Presensi Kegiatan",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (isEn) {
                                            "Tap Input below to record student attendance or scan QR cards."
                                        } else {
                                            "Ketuk tombol Input di bawah untuk mencatat kehadiran atau scan QR kartu anak asuh."
                                        },
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Button(
                                        onClick = { onOpenInputForCategory(selectedCategoryFilterId, selectedDateKey) },
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF047857)),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Text(if (isEn) "Record Activity Now" else "Catat Presensi Sekarang", fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    } else {
                        summary.categoriesHeld.forEach { catSum ->
                            val visibleRecs = if (selectedStatusFilter == "ALL") {
                                catSum.records
                            } else {
                                catSum.records.filter { it.status.equals(selectedStatusFilter, ignoreCase = true) }
                            }
                            if (visibleRecs.isNotEmpty() || selectedStatusFilter == "ALL") {
                                item(key = "today_cat_hdr_${catSum.categoryId}_${catSum.categoryName}") {
                                    val matchingCat = activeCats.firstOrNull { it.id == catSum.categoryId }
                                    val eligibleTotal = if (matchingCat != null) {
                                        students.count { ActivityAttendanceHelper.matchesScope(it, matchingCat.targetScope) }
                                    } else {
                                        students.size
                                    }
                                    val unmarkedCount = (eligibleTotal - catSum.totalCount).coerceAtLeast(0)
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(12.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
                                        border = BorderStroke(1.dp, Color(0xFFA7F3D0))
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
                                                        color = Color(0xFF065F46)
                                                    )
                                                    val meta = buildString {
                                                        catSum.sessionTitles.firstOrNull()?.let { append("$it • ") }
                                                        append("${catSum.hadirPercent}% Hadir")
                                                        if (unmarkedCount > 0) {
                                                            append(" • $unmarkedCount belum diabsen")
                                                        }
                                                    }
                                                    Text(meta, fontSize = 11.sp, color = Color(0xFF047857))
                                                }
                                                TextButton(
                                                    onClick = { onOpenInputForCategory(catSum.categoryId, selectedDateKey) }
                                                ) {
                                                    Text(if (isEn) "+ Edit" else "+ Lengkapi", fontSize = 11.5.sp, fontWeight = FontWeight.Bold)
                                                }
                                            }
                                            LinearProgressIndicator(
                                                progress = { (catSum.hadirPercent / 100f).coerceIn(0f, 1f) },
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(5.dp)
                                                    .clip(RoundedCornerShape(3.dp)),
                                                color = Color(0xFF059669),
                                                trackColor = Color(0xFFD1FAE5)
                                            )
                                            Text(
                                                text = "H: ${catSum.hadirCount} • I: ${catSum.izinCount} • S: ${catSum.sakitCount} • A: ${catSum.alfaCount}" +
                                                    if (catSum.recorders.isNotEmpty()) "  |  Oleh: ${catSum.recorders.joinToString(", ")}" else "",
                                                fontSize = 10.5.sp,
                                                color = Color(0xFF065F46)
                                            )
                                        }
                                    }
                                }

                                items(visibleRecs, key = { "today_rec_${it.id}_${it.studentName}" }) { rec ->
                                    val stStatus = ActivityAttendanceStatus.fromCode(rec.status)
                                    Card(
                                        modifier = Modifier.fillMaxWidth(),
                                        shape = RoundedCornerShape(10.dp),
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = rec.studentName,
                                                        fontSize = 13.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                    Text(
                                                        text = "${rec.studentClass.ifBlank { "-" }} • ${rec.studentDorm.ifBlank { "-" }}" +
                                                            if (rec.notes.isNotBlank()) " • ${rec.notes}" else "",
                                                        fontSize = 11.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                        maxLines = 2,
                                                        overflow = TextOverflow.Ellipsis
                                                    )
                                                }
                                                IconButton(
                                                    onClick = { pendingDeleteRecord = rec },
                                                    modifier = Modifier.size(48.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.DeleteOutline,
                                                        contentDescription = if (isEn) "Delete" else "Hapus",
                                                        tint = Color(0xFFDC2626),
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                ActivityAttendanceStatus.entries.forEach { opt ->
                                                    val isCurrent = stStatus == opt
                                                    val col = statusAccentColor(opt)
                                                    Box(
                                                        modifier = Modifier
                                                            .weight(1f)
                                                            .heightIn(min = 38.dp)
                                                            .clip(RoundedCornerShape(7.dp))
                                                            .background(if (isCurrent) col else MaterialTheme.colorScheme.surfaceContainerLow)
                                                            .border(
                                                                1.dp,
                                                                if (isCurrent) col else MaterialTheme.colorScheme.outlineVariant,
                                                                RoundedCornerShape(7.dp)
                                                            )
                                                            .clickable {
                                                                if (!isCurrent) onQuickUpdateStatus(rec, opt)
                                                            },
                                                        contentAlignment = Alignment.Center
                                                    ) {
                                                        Text(
                                                            text = opt.label(isEn),
                                                            fontSize = 11.sp,
                                                            fontWeight = if (isCurrent) FontWeight.ExtraBold else FontWeight.Medium,
                                                            color = if (isCurrent) Color.White else MaterialTheme.colorScheme.onSurface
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

    pendingDeleteRecord?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteRecord = null },
            title = { Text(if (isEn) "Delete Attendance Record?" else "Hapus Catatan Presensi?") },
            text = {
                Text(
                    if (isEn) {
                        "Remove ${target.studentName} from ${target.categoryName}?"
                    } else {
                        "Hapus presensi ${target.studentName} untuk kegiatan ${target.categoryName}?"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteRecord(target)
                        pendingDeleteRecord = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text(if (isEn) "Delete" else "Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteRecord = null }) {
                    Text(if (isEn) "Cancel" else "Batal")
                }
            }
        )
    }
}
