package com.example.ui.dialogs

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.NotificationsOff
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.util.DateUtils
import com.example.util.WaliNotifCategory
import com.example.util.WaliNotifPriority
import com.example.util.WaliNotificationItem
import com.example.util.i18n.LocalAppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WaliNotificationSheet(
    notifications: List<WaliNotificationItem>,
    unreadCount: Int,
    systemAlertsEnabled: Boolean,
    hasSystemNotificationPermission: Boolean,
    initialCategoryFilter: WaliNotifCategory? = null,
    onRequestSystemNotificationPermission: () -> Unit,
    onToggleSystemAlerts: (Boolean) -> Unit,
    onNotificationClick: (WaliNotificationItem) -> Unit,
    onMarkAllRead: () -> Unit,
    onDismiss: () -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val accentBlue = Color(0xFF0284C7)

    var selectedPriorityFilter by remember(initialCategoryFilter) {
        mutableStateOf(initialCategoryFilter?.defaultPriority)
    }
    var showLegendGuide by remember { mutableStateOf(false) }

    val highCount = remember(notifications) {
        notifications.count { it.priority == WaliNotifPriority.HIGH && !it.isRead }
    }
    val mediumCount = remember(notifications) {
        notifications.count { it.priority == WaliNotifPriority.MEDIUM && !it.isRead }
    }
    val normalCount = remember(notifications) {
        notifications.count { it.priority == WaliNotifPriority.NORMAL && !it.isRead }
    }

    val filteredNotifications = remember(notifications, selectedPriorityFilter) {
        when (selectedPriorityFilter) {
            null -> notifications
            else -> notifications.filter { it.priority == selectedPriorityFilter }
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
                    .testTag("sheet_wali_notifications"),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isLight) Color(0xFFE0F2FE) else accentBlue.copy(alpha = 0.2f),
                            modifier = Modifier.size(42.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.NotificationsActive,
                                    contentDescription = null,
                                    tint = accentBlue,
                                    modifier = Modifier.size(22.dp)
                                )
                            }
                        }
                        Column {
                            Text(
                                text = if (isEn) "Caregiver Notification Center" else "Pusat Notifikasi Wali Asuh",
                                fontSize = 16.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (unreadCount > 0) {
                                    if (isEn) {
                                        "$unreadCount active alerts • $highCount High • $mediumCount Med • $normalCount Routine"
                                    } else {
                                        "$unreadCount belum dibaca • $highCount Tinggi • $mediumCount Menengah • $normalCount Rutin"
                                    }
                                } else {
                                    if (isEn) "All alerts have been reviewed" else "Semua notifikasi & pengingat sudah terbaca"
                                },
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    if (unreadCount > 0) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xFFDC2626)
                        ) {
                            Text(
                                text = if (unreadCount > 99) "99+" else unreadCount.toString(),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.dp)
                            )
                        }
                    }
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .testTag("list_wali_notifications"),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Permission Prompt on Android 13+
                    if (!hasSystemNotificationPermission) {
                        item(key = "perm_prompt") {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                                border = BorderStroke(1.dp, Color(0xFFF59E0B).copy(alpha = 0.5f)),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsOff,
                                contentDescription = null,
                                tint = Color(0xFFB45309),
                                modifier = Modifier.size(22.dp)
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isEn) "Android notification permission is off" else "Izin notifikasi Android belum aktif",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF78350F)
                                )
                                Text(
                                    text = if (isEn) {
                                        "Allow notifications so urgent alerts appear at the top of your phone."
                                    } else {
                                        "Izinkan agar chat ortu, shift urgent, haid H-15 & pengingat tampil di bilah atas HP."
                                    },
                                    fontSize = 11.sp,
                                    color = Color(0xFF92400E)
                                )
                            }
                            Button(
                                onClick = onRequestSystemNotificationPermission,
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_wali_enable_notif_perm")
                            ) {
                                Text(
                                    text = if (isEn) "Allow" else "Izinkan",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            }
                        }
                    }
                    }

                    // Toggle Top-Bar Push + Legend Toggle
                    item(key = "controls_legend") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isLight) Color(0xFFF3F8FF) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.42f),
                            border = BorderStroke(
                                1.dp,
                                if (isLight) Color(0xFFCCE3FD) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)
                            ),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                Text(
                                    text = if (isEn) "Real-Time Android Pop-Up Alerts" else "Notifikasi Real-Time Bilah Atas",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = if (isEn) {
                                        "Instant top-bar alerts as soon as new parent chats, urgent shifts, H-15 period alerts, or broadcasts arrive."
                                    } else {
                                        "Notifikasi langsung real-time di bilah atas HP saat ada pesan ortu, shift urgent, haid H-15 & info baru."
                                    },
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Switch(
                                checked = systemAlertsEnabled,
                                onCheckedChange = onToggleSystemAlerts,
                                colors = SwitchDefaults.colors(checkedTrackColor = accentBlue),
                                modifier = Modifier.testTag("switch_wali_system_notifs")
                            )
                        }

                        TextButton(
                            onClick = { showLegendGuide = !showLegendGuide },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("btn_toggle_wali_notif_legend")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Info,
                                contentDescription = null,
                                tint = accentBlue,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (showLegendGuide) {
                                    if (isEn) "Hide Alert Guide" else "Tutup Keterangan Fitur"
                                } else {
                                    if (isEn) "View All Alert Rules & Info" else "Lihat Keterangan Semua Notifikasi"
                                },
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = accentBlue
                            )
                        }

                        AnimatedVisibility(visible = showLegendGuide) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (isLight) Color.White else MaterialTheme.colorScheme.surface)
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = if (isEn) {
                                        "Active Notification Priority & Rules:"
                                    } else {
                                        "Skema Prioritas & Keterangan Notifikasi Wali Asuh:"
                                    },
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                WaliNotifCategory.entries.forEach { cat ->
                                    val (_, tint) = waliCategoryVisual(cat)
                                    val prioLabel = if (isEn) cat.defaultPriority.labelEn else cat.defaultPriority.labelId
                                    Row(
                                        verticalAlignment = Alignment.Top,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .padding(top = 5.dp)
                                                .size(7.dp)
                                                .clip(CircleShape)
                                                .background(tint)
                                        )
                                        Text(
                                            text = "${if (isEn) cat.labelEn else cat.labelId} ($prioLabel): ${if (isEn) cat.descriptionEn else cat.descriptionId}",
                                            fontSize = 10.5.sp,
                                            lineHeight = 14.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                            }
                        }
                    }
                    }

                    // Priority Filter Chips
                    item(key = "priority_chips") {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                    FilterChip(
                        selected = selectedPriorityFilter == null,
                        onClick = { selectedPriorityFilter = null },
                        label = {
                            Text(
                                text = if (isEn) "All (${notifications.size})" else "Semua (${notifications.size})",
                                fontSize = 11.5.sp,
                                fontWeight = if (selectedPriorityFilter == null) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        modifier = Modifier.testTag("chip_wali_notif_all")
                    )
                    FilterChip(
                        selected = selectedPriorityFilter == WaliNotifPriority.HIGH,
                        onClick = { selectedPriorityFilter = WaliNotifPriority.HIGH },
                        label = {
                            val totalHigh = notifications.count { it.priority == WaliNotifPriority.HIGH }
                            Text(
                                text = if (isEn) "High ($totalHigh)" else "Tinggi ($totalHigh)",
                                fontSize = 11.5.sp,
                                fontWeight = if (selectedPriorityFilter == WaliNotifPriority.HIGH) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFFEE2E2),
                            selectedLabelColor = Color(0xFFB91C1C)
                        ),
                        modifier = Modifier.testTag("chip_wali_notif_high")
                    )
                    FilterChip(
                        selected = selectedPriorityFilter == WaliNotifPriority.MEDIUM,
                        onClick = { selectedPriorityFilter = WaliNotifPriority.MEDIUM },
                        label = {
                            val totalMed = notifications.count { it.priority == WaliNotifPriority.MEDIUM }
                            Text(
                                text = if (isEn) "Medium ($totalMed)" else "Menengah ($totalMed)",
                                fontSize = 11.5.sp,
                                fontWeight = if (selectedPriorityFilter == WaliNotifPriority.MEDIUM) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFFEF3C7),
                            selectedLabelColor = Color(0xFFB45309)
                        ),
                        modifier = Modifier.testTag("chip_wali_notif_medium")
                    )
                    FilterChip(
                        selected = selectedPriorityFilter == WaliNotifPriority.NORMAL,
                        onClick = { selectedPriorityFilter = WaliNotifPriority.NORMAL },
                        label = {
                            val totalNorm = notifications.count { it.priority == WaliNotifPriority.NORMAL }
                            Text(
                                text = if (isEn) "Routine ($totalNorm)" else "Rutin ($totalNorm)",
                                fontSize = 11.5.sp,
                                fontWeight = if (selectedPriorityFilter == WaliNotifPriority.NORMAL) FontWeight.Bold else FontWeight.Medium
                            )
                        },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Color(0xFFE0F2FE),
                            selectedLabelColor = Color(0xFF0369A1)
                        ),
                            modifier = Modifier.testTag("chip_wali_notif_normal")
                        )
                        }
                    }

                    // Notification List or Empty State
                    if (filteredNotifications.isEmpty()) {
                        item(key = "empty_state") {
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (isLight) Color(0xFFF5FAFF) else accentBlue.copy(alpha = 0.08f),
                                border = BorderStroke(
                                    1.dp,
                                    if (isLight) Color(0xFFD6E9FE) else accentBlue.copy(alpha = 0.25f)
                                ),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.NotificationsActive,
                                        contentDescription = null,
                                        tint = accentBlue,
                                        modifier = Modifier.size(32.dp)
                                    )
                                    Text(
                                        text = if (isEn) "No alerts in this priority" else "Belum ada notifikasi pada kategori ini",
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = if (isEn) {
                                            "Alerts for parent chat, urgent shift handovers, Day 15 haid, official announcements, visits, counseling, duty pins, fasting, and prayer attendance will automatically appear here with full details."
                                        } else {
                                            "Setiap pesan orang tua, operan shift urgent, haid hari ke-15, Info Penting, jadwal kunjungan, konseling, tugas piket, puasa, maupun pengingat absen sholat akan tampil otomatis lengkap dengan keterangannya."
                                        },
                                        fontSize = 11.5.sp,
                                        lineHeight = 16.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredNotifications, key = { it.key }) { item ->
                            val (icon, tint) = waliCategoryVisual(item.category)
                            val (prioBg, prioFg) = priorityBadgeColors(item.priority, isLight)
                            Card(
                                shape = RoundedCornerShape(14.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (item.isRead) {
                                        MaterialTheme.colorScheme.surface
                                    } else {
                                        if (isLight) tint.copy(alpha = 0.06f) else tint.copy(alpha = 0.12f)
                                    }
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    if (item.isRead) MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.55f)
                                    else tint.copy(alpha = 0.35f)
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .clickable { onNotificationClick(item) }
                                    .testTag("card_wali_notif_${item.category.key.lowercase()}")
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(11.dp),
                                    verticalAlignment = Alignment.Top,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(10.dp),
                                        color = tint.copy(alpha = 0.14f),
                                        modifier = Modifier.size(38.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Icon(
                                                imageVector = icon,
                                                contentDescription = null,
                                                tint = tint,
                                                modifier = Modifier.size(20.dp)
                                            )
                                        }
                                    }

                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier.weight(1f)
                                            ) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = tint.copy(alpha = 0.14f)
                                                ) {
                                                    Text(
                                                        text = if (isEn) item.category.labelEn else item.category.labelId,
                                                        fontSize = 9.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = tint,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = prioBg
                                                ) {
                                                    Text(
                                                        text = if (isEn) item.priority.labelEn else item.priority.labelId,
                                                        fontSize = 9.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = prioFg,
                                                        maxLines = 1,
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Text(
                                                    text = DateUtils.formatDateTime(item.timestamp),
                                                    fontSize = 9.5.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                if (!item.isRead) {
                                                    Box(
                                                        modifier = Modifier
                                                            .size(8.dp)
                                                            .clip(CircleShape)
                                                            .background(Color(0xFFDC2626))
                                                    )
                                                }
                                            }
                                        }

                                        Text(
                                            text = if (isEn) item.titleEn else item.titleId,
                                            fontSize = 13.sp,
                                            fontWeight = if (item.isRead) FontWeight.SemiBold else FontWeight.ExtraBold,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        Text(
                                            text = if (isEn) item.bodyEn else item.bodyId,
                                            fontSize = 11.5.sp,
                                            lineHeight = 15.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 3,
                                            overflow = TextOverflow.Ellipsis
                                        )

                                        // Keterangan & Petunjuk Aksi
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isLight) Color(0xFFF8FAFC) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.38f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = if (isEn) item.detailHintEn else item.detailHintId,
                                                    fontSize = 10.5.sp,
                                                    lineHeight = 14.sp,
                                                    color = tint,
                                                    fontWeight = FontWeight.Medium,
                                                    modifier = Modifier.weight(1f)
                                                )
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                                    contentDescription = null,
                                                    tint = tint,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Footer Buttons (Always visible)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (unreadCount > 0) Arrangement.SpaceBetween else Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (unreadCount > 0) {
                        TextButton(
                            onClick = onMarkAllRead,
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_wali_mark_all_notifs_read")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DoneAll,
                                contentDescription = null,
                                tint = Color(0xFF047857),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isEn) "Mark All Read" else "Tandai Dibaca",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF047857)
                            )
                        }
                    }
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.heightIn(min = 48.dp)
                    ) {
                        Text(
                            text = if (isEn) "Close" else "Tutup",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }
        }
    }
}

private fun waliCategoryVisual(category: WaliNotifCategory): Pair<ImageVector, Color> {
    return when (category) {
        WaliNotifCategory.PARENT_CHAT -> Icons.Default.ChatBubbleOutline to Color(0xFF0284C7)
        WaliNotifCategory.PARENT_EXPECTATION -> Icons.Default.VolunteerActivism to Color(0xFF4F46E5)
        WaliNotifCategory.SHIFT_MESSAGE -> Icons.Default.SwapHoriz to Color(0xFFEA580C)
        WaliNotifCategory.HAID_ISTIHADHAH -> Icons.Default.Favorite to Color(0xFFDB2777)
        WaliNotifCategory.INFO_PENTING -> Icons.Default.Campaign to Color(0xFF0F766E)
        WaliNotifCategory.MEDICAL_URGENT -> Icons.Default.LocalHospital to Color(0xFFDC2626)
        WaliNotifCategory.PELANGGARAN_SLA -> Icons.Default.Warning to Color(0xFFDC2626)
        WaliNotifCategory.VISIT_SCHEDULE -> Icons.Default.EventAvailable to Color(0xFF0D9488)
        WaliNotifCategory.TASK_PIN_HANDOVER -> Icons.Default.AssignmentTurnedIn to Color(0xFF2563EB)
        WaliNotifCategory.KONSELING_FOLLOWUP -> Icons.Default.Psychology to Color(0xFF7C3AED)
        WaliNotifCategory.DELETION_LOG -> Icons.Default.DeleteSweep to Color(0xFFB45309)
        WaliNotifCategory.FASTING_SESSION -> Icons.Default.NightlightRound to Color(0xFF6D28D9)
        WaliNotifCategory.SHOLAT_REMINDER -> Icons.Default.SelfImprovement to Color(0xFF059669)
    }
}

private fun priorityBadgeColors(priority: WaliNotifPriority, isLight: Boolean): Pair<Color, Color> {
    return when (priority) {
        WaliNotifPriority.HIGH -> if (isLight) Color(0xFFFEE2E2) to Color(0xFFB91C1C) else Color(0xFF7F1D1D) to Color(0xFFFECACA)
        WaliNotifPriority.MEDIUM -> if (isLight) Color(0xFFFEF3C7) to Color(0xFFB45309) else Color(0xFF78350F) to Color(0xFFFDE68A)
        WaliNotifPriority.NORMAL -> if (isLight) Color(0xFFE0F2FE) to Color(0xFF0369A1) else Color(0xFF0C4A6E) to Color(0xFFBAE6FD)
    }
}
