package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ChecklistHelper
import com.example.data.model.ChecklistRecord
import com.example.data.model.ChecklistSession
import com.example.data.model.ChildStudent

/**
 * Konten Hub Checklist:
 * 1. KPI ringkas (Sesi Aktif, Histori, Total Centang, Peran)
 * 2. 3 Submenu utama bergaya CartoonMenuCard:
 *    - Checklist (isi & pantau sesi aktif / histori read-only)
 *    - Buat Sesi & Histori (Admin Utama punya FAB '+', toggle Aktif/Nonaktif & cetak PDF)
 *    - Panduan (alur Admin Utama & Wali Asuh)
 * 3. Pintasan daftar sesi aktif saat ini (bila ada)
 */
internal fun LazyListScope.checklistCategoryItems(
    isEn: Boolean,
    sessions: List<ChecklistSession>,
    records: List<ChecklistRecord>,
    students: List<ChildStudent>,
    canManageSessions: Boolean,
    onOpenChecklistActive: (sessionId: Long?) -> Unit,
    onOpenChecklistSessions: () -> Unit,
    onOpenChecklistGuide: () -> Unit
) {
    val activeSessions = sessions.filter { it.isActive }
    val historySessions = sessions.filter { !it.isActive }
    val checkedTodayCount = records.count { it.isChecked }

    item(key = "hub_checklist_kpis") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            HubStatTile(
                value = "${activeSessions.size}",
                label = if (isEn) "Active" else "Sesi Aktif",
                bg = Color(0xFFECFDF5),
                fg = Color(0xFF047857),
                modifier = Modifier.weight(1f)
            )
            HubStatTile(
                value = "${historySessions.size}",
                label = if (isEn) "History" else "Histori",
                bg = Color(0xFFEFF6FF),
                fg = Color(0xFF1D4ED8),
                modifier = Modifier.weight(1f)
            )
            HubStatTile(
                value = "$checkedTodayCount",
                label = if (isEn) "Checked" else "Tercatat",
                bg = Color(0xFFF0FDFA),
                fg = Color(0xFF0F766E),
                modifier = Modifier.weight(1f)
            )
            HubStatTile(
                value = if (canManageSessions) "Admin" else "Wali",
                label = if (isEn) "Access" else "Akses",
                bg = if (canManageSessions) Color(0xFFFEF3C7) else Color(0xFFF1F5F9),
                fg = if (canManageSessions) Color(0xFFB45309) else Color(0xFF475569),
                modifier = Modifier.weight(1f)
            )
        }
    }

    item(key = "hub_checklist_grid") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CartoonMenuCard(
                    title = if (isEn) "Checklist" else "Checklist",
                    subtitle = if (activeSessions.isNotEmpty()) {
                        if (isEn) "${activeSessions.size} active session(s) ready"
                        else "${activeSessions.size} sesi aktif siap dicentang"
                    } else {
                        if (isEn) "Active & read-only history"
                        else "Sesi aktif & histori baca"
                    },
                    imageRes = R.drawable.img_menu_checklist_isi_1797723003739,
                    badgeText = if (activeSessions.isNotEmpty()) {
                        "${activeSessions.size} ${if (isEn) "Active" else "Aktif"}"
                    } else {
                        if (isEn) "Open" else "Buka"
                    },
                    badgeBg = Color(0xFFD1FAE5),
                    badgeColor = Color(0xFF047857),
                    bgGradient = listOf(Color(0xFFECFDF5), Color(0xFFD1FAE5).copy(alpha = 0.6f)),
                    borderColor = Color(0xFFA7F3D0),
                    onClick = { onOpenChecklistActive(null) },
                    testTag = "hub_checklist_active",
                    modifier = Modifier.weight(1f)
                )
                CartoonMenuCard(
                    title = if (isEn) "Sessions & History" else "Buat Sesi & Histori",
                    subtitle = if (canManageSessions) {
                        if (isEn) "Create (+), toggle active & PDF"
                        else "Buat (+), aktifkan & PDF"
                    } else {
                        if (isEn) "View history & re-download PDF"
                        else "Lihat histori & unduh PDF"
                    },
                    imageRes = R.drawable.img_menu_checklist_sesi_1797723002396,
                    badgeText = if (canManageSessions) {
                        if (isEn) "Admin +" else "Admin +"
                    } else if (historySessions.isNotEmpty()) {
                        "${historySessions.size} ${if (isEn) "Hist" else "Histori"}"
                    } else {
                        if (isEn) "History" else "Histori"
                    },
                    badgeBg = Color(0xFFDBEAFE),
                    badgeColor = Color(0xFF1D4ED8),
                    bgGradient = listOf(Color(0xFFEFF6FF), Color(0xFFDBEAFE).copy(alpha = 0.6f)),
                    borderColor = Color(0xFFBFDBFE),
                    onClick = onOpenChecklistSessions,
                    testTag = "hub_checklist_sessions",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CartoonMenuCard(
                    title = if (isEn) "Guide" else "Panduan",
                    subtitle = if (isEn) "Workflow, uncheck log & PDF" else "Alur sesi, batal centang & PDF",
                    imageRes = R.drawable.img_menu_checklist_panduan_1797723004541,
                    badgeText = if (isEn) "Info" else "Panduan",
                    badgeBg = Color(0xFFFEF3C7),
                    badgeColor = Color(0xFFB45309),
                    bgGradient = listOf(Color(0xFFFFFBEB), Color(0xFFFEF3C7).copy(alpha = 0.6f)),
                    borderColor = Color(0xFFFDE68A),
                    onClick = onOpenChecklistGuide,
                    testTag = "hub_checklist_guide",
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }

    if (activeSessions.isNotEmpty()) {
        item(key = "hub_checklist_active_header") {
            Text(
                text = if (isEn) "Active Sessions (${activeSessions.size})" else "Sesi Aktif Saat Ini (${activeSessions.size})",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        activeSessions.take(5).forEach { session ->
            val stats = ChecklistHelper.computeSessionStats(students, session, records)
            item(key = "hub_checklist_session_${session.id}") {
                ChecklistQuickSessionRow(
                    session = session,
                    checkedCount = stats.checkedCount,
                    totalCount = stats.totalStudents,
                    isEn = isEn,
                    onClick = { onOpenChecklistActive(session.id) }
                )
            }
        }
    } else if (historySessions.isNotEmpty()) {
        item(key = "hub_checklist_empty_active_hint") {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onOpenChecklistSessions)
                    .testTag("hub_checklist_view_history_hint")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.History,
                        contentDescription = null,
                        tint = Color(0xFF0284C7),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isEn) {
                            "No active session right now. Tap to view ${historySessions.size} history session(s) & PDF."
                        } else {
                            "Belum ada sesi aktif. Ketuk untuk melihat ${historySessions.size} histori sesi & unduh PDF."
                        },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ChecklistQuickSessionRow(
    session: ChecklistSession,
    checkedCount: Int,
    totalCount: Int,
    isEn: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, Color(0xFFA7F3D0)),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick)
            .testTag("hub_checklist_quick_session_${session.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.CheckCircle,
                contentDescription = null,
                tint = Color(0xFF059669),
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = session.title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${ChecklistHelper.formatJenjangLabel(session.targetJenjang, isEn)} • $checkedCount/$totalCount ${if (isEn) "checked" else "dicentang"}",
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = if (isEn) "Open session" else "Buka sesi",
                tint = Color(0xFF0F766E)
            )
        }
    }
}
