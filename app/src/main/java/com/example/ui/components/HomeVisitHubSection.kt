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
import androidx.compose.material.icons.filled.HomeWork
import androidx.compose.material.icons.filled.PhotoLibrary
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
import com.example.data.model.HomeVisitHelper
import com.example.data.model.HomeVisitReport
import com.example.data.model.HomeVisitSession

internal fun LazyListScope.homeVisitCategoryItems(
    isEn: Boolean,
    sessions: List<HomeVisitSession>,
    reports: List<HomeVisitReport>,
    canManageSessions: Boolean,
    onOpenInput: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenGuide: () -> Unit,
    onOpenReportDetail: (HomeVisitReport) -> Unit
) {
    val activeSessionsCount = sessions.count { it.isActive }
    val currentMonthKey = HomeVisitHelper.monthKey(System.currentTimeMillis())
    val thisMonthReportsCount = reports.count { HomeVisitHelper.monthKey(it.visitDate) == currentMonthKey }

    item(key = "hub_hv_kpis") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            HubStatTile(
                value = "$activeSessionsCount",
                label = if (isEn) "Active Ses." else "Sesi Aktif",
                bg = Color(0xFFECFDF5),
                fg = Color(0xFF047857),
                modifier = Modifier.weight(1f)
            )
            HubStatTile(
                value = "${reports.size}",
                label = if (isEn) "Reports" else "Laporan",
                bg = Color(0xFFEFF6FF),
                fg = Color(0xFF1D4ED8),
                modifier = Modifier.weight(1f)
            )
            HubStatTile(
                value = "$thisMonthReportsCount",
                label = if (isEn) "This Month" else "Bulan Ini",
                bg = Color(0xFFF0FDFA),
                fg = Color(0xFF0F766E),
                modifier = Modifier.weight(1f)
            )
            HubStatTile(
                value = if (canManageSessions) "Admin" else "Staf",
                label = if (isEn) "Access" else "Akses",
                bg = if (canManageSessions) Color(0xFFFEF3C7) else Color(0xFFF1F5F9),
                fg = if (canManageSessions) Color(0xFFB45309) else Color(0xFF475569),
                modifier = Modifier.weight(1f)
            )
        }
    }

    item(key = "hub_hv_grid") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CartoonMenuCard(
                    title = if (isEn) "Input Home Visit" else "Input Home Visit",
                    subtitle = if (isEn) "Voice-to-text & 2–4 photos" else "Suara ke teks & 2–4 foto",
                    imageRes = R.drawable.img_menu_hv_input_1797766991420,
                    badgeText = if (isEn) "Input" else "Input",
                    badgeBg = Color(0xFFD1FAE5),
                    badgeColor = Color(0xFF047857),
                    bgGradient = listOf(Color(0xFFECFDF5), Color(0xFFD1FAE5).copy(alpha = 0.6f)),
                    borderColor = Color(0xFFA7F3D0),
                    onClick = onOpenInput,
                    testTag = "hub_hv_input",
                    modifier = Modifier.weight(1f)
                )
                CartoonMenuCard(
                    title = if (isEn) "History" else "Riwayat",
                    subtitle = if (canManageSessions) {
                        if (isEn) "Filter, sessions (+) & PDF" else "Filter, sesi (+) & PDF"
                    } else {
                        if (isEn) "All school reports & PDF" else "Semua laporan & PDF"
                    },
                    imageRes = R.drawable.img_menu_hv_riwayat_1797766991517,
                    badgeText = if (reports.isNotEmpty()) "${reports.size}" else if (isEn) "Open" else "Buka",
                    badgeBg = Color(0xFFDBEAFE),
                    badgeColor = Color(0xFF1D4ED8),
                    bgGradient = listOf(Color(0xFFEFF6FF), Color(0xFFDBEAFE).copy(alpha = 0.6f)),
                    borderColor = Color(0xFFBFDBFE),
                    onClick = onOpenHistory,
                    testTag = "hub_hv_history",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CartoonMenuCard(
                    title = if (isEn) "Guide" else "Panduan",
                    subtitle = if (isEn) "Form, voice, photos & rules" else "Alur isi, foto & hak akses",
                    imageRes = R.drawable.img_menu_hv_panduan_1797766991924,
                    badgeText = if (isEn) "Info" else "Panduan",
                    badgeBg = Color(0xFFFEF3C7),
                    badgeColor = Color(0xFFB45309),
                    bgGradient = listOf(Color(0xFFFFFBEB), Color(0xFFFEF3C7).copy(alpha = 0.6f)),
                    borderColor = Color(0xFFFDE68A),
                    onClick = onOpenGuide,
                    testTag = "hub_hv_guide",
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }

    if (reports.isNotEmpty()) {
        item(key = "hub_hv_recent_header") {
            Text(
                text = if (isEn) "Recent Reports (${reports.size})" else "Laporan Terbaru (${reports.size})",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(top = 6.dp)
            )
        }
        reports.take(4).forEach { report ->
            item(key = "hub_hv_recent_${report.id}") {
                HomeVisitQuickReportRow(
                    report = report,
                    isEn = isEn,
                    onClick = { onOpenReportDetail(report) }
                )
            }
        }
    } else {
        item(key = "hub_hv_empty_hint") {
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = Color(0xFFF8FAFC),
                border = BorderStroke(1.dp, Color(0xFFE2E8F0)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clickable(onClick = onOpenInput)
                    .testTag("hub_hv_empty_start")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.HomeWork,
                        contentDescription = null,
                        tint = Color(0xFF0F766E),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = if (isEn) {
                            "No Home Visit reports yet. Tap to submit the first visit with 2–4 photos."
                        } else {
                            "Belum ada laporan Home Visit. Ketuk untuk membuat laporan pertama dengan 2–4 foto."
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
private fun HomeVisitQuickReportRow(
    report: HomeVisitReport,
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
            .testTag("hub_hv_quick_report_${report.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Icon(
                imageVector = Icons.Default.PhotoLibrary,
                contentDescription = null,
                tint = Color(0xFF0F766E),
                modifier = Modifier.size(22.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = report.studentName,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                val meta = buildString {
                    if (report.studentClass.isNotBlank()) append("${report.studentClass} • ")
                    append(HomeVisitHelper.formatShortDate(report.visitDate, isEn))
                    append(" • ${report.photos.size} ${if (isEn) "photos" else "foto"}")
                }
                Text(
                    text = meta,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = if (isEn) "Open report" else "Buka laporan",
                tint = Color(0xFF0F766E)
            )
        }
    }
}
