package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import com.example.ui.components.PopupGradientHeader
import com.example.ui.components.PopupHeaderPalettes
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChildStudent
import com.example.data.model.CumulativeThresholdBand
import com.example.data.model.PedomanPelanggaranCatalog
import com.example.data.model.PedomanRiskCategory
import com.example.data.model.PelanggaranHelper
import com.example.data.model.PelanggaranRecord
import com.example.ui.UserRole
import com.example.util.DateUtils
import com.example.util.i18n.LocalAppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PelanggaranRekamAnakSheet(
    students: List<ChildStudent>,
    records: List<PelanggaranRecord>,
    initialBandFilter: String = "ALL",
    onDismiss: () -> Unit,
    onOpenStudentHistory: (ChildStudent) -> Unit,
    onInputForStudent: (ChildStudent) -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var search by remember { mutableStateOf("") }
    var bandFilter by remember(initialBandFilter) { mutableStateOf(initialBandFilter) }

    val summaries = remember(students, records, search, bandFilter) {
        val q = search.trim()
        students.map { PelanggaranHelper.computeStudentSummary(records, it) }
            .filter { sum ->
                val matchesSearch = q.isBlank() ||
                    sum.student.name.contains(q, ignoreCase = true) ||
                    sum.student.classGrade.contains(q, ignoreCase = true)
                val matchesBand = when (bandFilter) {
                    "0-15" -> sum.thresholdBand == CumulativeThresholdBand.PEMBINAAN_DASAR && sum.totalPoints > 0
                    "20-45" -> sum.thresholdBand == CumulativeThresholdBand.PERINGATAN_INTENSIF
                    "50-75" -> sum.thresholdBand == CumulativeThresholdBand.KONFERENSI_KASUS
                    "80-100" -> sum.thresholdBand == CumulativeThresholdBand.ESKALASI_MAKSIMAL
                    "APRESIASI" -> sum.appreciationPoints > 0
                    "ACTIVE" -> sum.totalPoints > 0 || sum.openCasesCount > 0 || sum.appreciationPoints > 0
                    else -> true
                }
                matchesSearch && matchesBand
            }
            .sortedWith(
                compareByDescending<com.example.data.model.StudentDisciplineSummary> { it.totalPoints }
                    .thenByDescending { it.appreciationPoints }
                    .thenByDescending { it.openCasesCount }
                    .thenBy { it.student.name.lowercase() }
            )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .navigationBarsPadding()
                    .testTag("pelanggaran_rekam_anak_sheet")
            ) {
                PopupGradientHeader(
                    title = if (isEn) "Student Conduct Records" else "Rekam Pelanggaran & Poin Anak",
                    subtitle = if (isEn) "Tap any student to open full attached discipline history" else "Ketuk anak untuk melihat riwayat poin & kasus melekat",
                    icon = Icons.Default.Search,
                    palette = PopupHeaderPalettes.CrimsonRed,
                    onDismiss = onDismiss,
                    closeContentDescription = if (isEn) "Close" else "Tutup"
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 580.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item(key = "rekam_filters") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = search,
                                onValueChange = { search = it },
                                placeholder = { Text(if (isEn) "Search student..." else "Cari nama anak / kelas...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    "ALL" to (if (isEn) "All" else "Semua"),
                                    "ACTIVE" to (if (isEn) "Has Points" else "Ada Poin"),
                                    "APRESIASI" to (if (isEn) "★ Appreciation" else "★ Apresiasi"),
                                    "80-100" to "80-100+",
                                    "50-75" to "50-75",
                                    "20-45" to "20-45",
                                    "0-15" to "0-15"
                                ).forEach { (key, label) ->
                                    FilterChip(
                                        selected = bandFilter == key,
                                        onClick = { bandFilter = key },
                                        label = { Text(label, fontSize = 11.sp) }
                                    )
                                }
                            }
                        }
                    }

                    items(summaries, key = { "rekam_st_${it.student.id}" }) { sum ->
                        val bandColor = Color(sum.thresholdBand.accentHex)
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(
                                1.dp,
                                if (sum.totalPoints >= 50) bandColor.copy(alpha = 0.6f) else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onOpenStudentHistory(sum.student) }
                                .testTag("card_rekam_anak_${sum.student.id}")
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
                                        Text(sum.student.name, fontSize = 13.5.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                        Text(
                                            text = "${sum.student.classGrade.ifBlank { "-" }} • ${sum.student.dormitory.ifBlank { "-" }}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                        if (sum.appreciationPoints > 0) {
                                            Surface(shape = RoundedCornerShape(8.dp), color = Color(0xFFCCFBF1)) {
                                                Text(
                                                    text = "★ +${sum.appreciationPoints}",
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color(0xFF0F766E),
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                                )
                                            }
                                        }
                                        Surface(shape = RoundedCornerShape(8.dp), color = Color(sum.thresholdBand.bgHex)) {
                                            Text(
                                                text = "${sum.totalPoints} Poin",
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = bandColor,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                        IconButton(
                                            onClick = { onInputForStudent(sum.student) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(Icons.Default.Add, contentDescription = if (isEn) "Log violation or reward" else "Catat pelanggaran atau kebaikan", tint = Color(0xFFB91C1C))
                                        }
                                    }
                                }
                                LinearProgressIndicator(
                                    progress = { (sum.totalPoints / 100f).coerceIn(0f, 1f) },
                                    color = bandColor,
                                    trackColor = MaterialTheme.colorScheme.surfaceVariant,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(5.dp)
                                        .clip(RoundedCornerShape(3.dp))
                                )
                                val rewardSuffix = if (sum.rewardCount > 0) {
                                    " • -${sum.totalRewardPoints} Kebaikan (${sum.rewardCount}x)"
                                } else {
                                    ""
                                }
                                Text(
                                    text = "${if (isEn) sum.thresholdBand.titleEn else sum.thresholdBand.titleId} • ${sum.ringanCount}R / ${sum.sedangCount}S / ${sum.beratCount}B$rewardSuffix",
                                    fontSize = 10.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PelanggaranTindakLanjutSheet(
    records: List<PelanggaranRecord>,
    currentUsername: String?,
    currentWaliName: String,
    isAdminUser: Boolean,
    userRole: UserRole,
    isAnakAdminSekolah: Boolean = false,
    onDismiss: () -> Unit,
    onUpdateFollowUp: (
        record: PelanggaranRecord,
        newStatus: String,
        followUpActions: String,
        parentNotified: Boolean,
        escalate: Boolean
    ) -> Unit = { _, _, _, _, _ -> },
    onUpdateFollowUpWithReduction: ((
        record: PelanggaranRecord,
        newStatus: String,
        followUpActions: String,
        parentNotified: Boolean,
        escalate: Boolean,
        grantPunishmentReduction: Boolean,
        reductionPoints: Int
    ) -> Unit)? = null,
    onEditPelanggaranRecord: ((PelanggaranRecord) -> Unit)? = null,
    onDeletePelanggaranRecord: ((PelanggaranRecord) -> Unit)? = null,
    onLinkToKonseling: (PelanggaranRecord) -> Unit,
    onExportBeritaAcaraPdf: (PelanggaranRecord) -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var tabFilter by remember { mutableStateOf("ACTIVE") }
    var editingId by remember { mutableStateOf<Long?>(null) }
    var draftStatus by remember { mutableStateOf(PelanggaranHelper.STATUS_PEMBINAAN) }
    var draftActions by remember { mutableStateOf("") }
    var draftParentNotified by remember { mutableStateOf(false) }
    var draftEscalate by remember { mutableStateOf(false) }
    var draftGrantReduction by remember { mutableStateOf(false) }
    var draftReductionPointsText by remember { mutableStateOf("5") }
    var pendingDeleteRecord by remember { mutableStateOf<PelanggaranRecord?>(null) }

    val filtered = remember(records, tabFilter) {
        val now = System.currentTimeMillis()
        records.filter { !it.isDeleted && !PelanggaranHelper.isRewardRecord(it) }
            .filter { rec ->
                when (tabFilter) {
                    "SLA" -> rec.followUpStatus != PelanggaranHelper.STATUS_SELESAI && rec.slaDeadlineAt > 0L
                    "DONE" -> rec.followUpStatus == PelanggaranHelper.STATUS_SELESAI
                    else -> rec.followUpStatus != PelanggaranHelper.STATUS_SELESAI
                }
            }
            .sortedWith(
                compareByDescending<PelanggaranRecord> { PelanggaranHelper.isSlaOverdue(it, now) }
                    .thenByDescending { PedomanRiskCategory.fromCode(it.riskCategory) == PedomanRiskCategory.BERAT }
                    .thenByDescending { PedomanRiskCategory.fromCode(it.riskCategory) == PedomanRiskCategory.SEDANG }
                    .thenBy { if (it.slaDeadlineAt > 0L) it.slaDeadlineAt else Long.MAX_VALUE }
            )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .navigationBarsPadding()
                    .testTag("pelanggaran_tindak_lanjut_sheet")
            ) {
                PopupGradientHeader(
                    title = if (isEn) "Follow-Up, SLA & Sanctions" else "Tindak Lanjut, SLA & Sanksi",
                    subtitle = if (isEn) "24h Severe / 48h Moderate SLA Queue & Case Actions" else "Antrean SLA ≤24j / ≤48j, Pembinaan & Eskalasi",
                    icon = Icons.Default.Psychology,
                    palette = PopupHeaderPalettes.PurpleViolet,
                    onDismiss = onDismiss,
                    closeContentDescription = if (isEn) "Close" else "Tutup"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp)
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    FilterChip(
                        selected = tabFilter == "ACTIVE",
                        onClick = { tabFilter = "ACTIVE" },
                        label = { Text(if (isEn) "Active Queue" else "Kasus Aktif", fontSize = 11.5.sp) }
                    )
                    FilterChip(
                        selected = tabFilter == "SLA",
                        onClick = { tabFilter = "SLA" },
                        label = { Text("SLA ≤24-48j", fontSize = 11.5.sp) }
                    )
                    FilterChip(
                        selected = tabFilter == "DONE",
                        onClick = { tabFilter = "DONE" },
                        label = { Text(if (isEn) "Resolved" else "Selesai", fontSize = 11.5.sp) }
                    )
                }

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 560.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(filtered, key = { "tl_${it.id}" }) { rec ->
                        val cat = PedomanRiskCategory.fromCode(rec.riskCategory)
                        val catColor = Color(cat.accentHex)
                        val canView = PelanggaranHelper.canViewSensitiveDetails(
                            record = rec,
                            currentUsername = currentUsername,
                            currentWaliName = currentWaliName,
                            isAdmin = isAdminUser,
                            userRole = userRole
                        )
                        val canManage = PelanggaranHelper.canManageRecord(
                            record = rec,
                            currentUsername = currentUsername,
                            currentWaliName = currentWaliName,
                            isAdmin = isAdminUser,
                            userRole = userRole,
                            isAnakAdminSekolah = isAnakAdminSekolah
                        )
                        val isOverdue = PelanggaranHelper.isSlaOverdue(rec)
                        val isEditing = editingId == rec.id

                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                            border = BorderStroke(1.dp, if (isOverdue) Color(0xFFDC2626) else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("card_tindak_lanjut_${rec.id}")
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
                                        Text(rec.studentName, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                        Text(
                                            text = "${rec.ruleCode} • +${rec.points} Poin • ${DateUtils.formatShortDate(rec.incidentDate)}",
                                            fontSize = 11.sp,
                                            color = catColor,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = if (isOverdue) Color(0xFFFEE2E2) else Color(cat.bgHex)
                                    ) {
                                        Text(
                                            text = PelanggaranHelper.formatSlaCountdown(rec, isEn = isEn),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = if (isOverdue) Color(0xFFDC2626) else catColor,
                                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                        )
                                    }
                                }

                                if (canView) {
                                    Text(rec.title, fontSize = 12.sp, fontWeight = FontWeight.Medium)
                                    if (rec.followUpActions.isNotBlank()) {
                                        Text(
                                            text = "${if (isEn) "Follow-up" else "Tindak Lanjut"}: ${rec.followUpActions}",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                } else {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(Color(0xFFEDE9FE), RoundedCornerShape(8.dp))
                                            .padding(8.dp)
                                    ) {
                                        Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF6D28D9), modifier = Modifier.size(15.dp))
                                        Text(
                                            text = if (isEn) "Confidential case restricted to reporter & Satgas Admin" else "Kasus sensitif terproteksi (khusus pelapor & Admin Satgas)",
                                            fontSize = 11.sp,
                                            color = Color(0xFF5B21B6),
                                            fontWeight = FontWeight.SemiBold
                                        )
                                    }
                                }

                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    if (canView) {
                                        OutlinedButton(
                                            onClick = {
                                                if (isEditing) {
                                                    editingId = null
                                                } else {
                                                    editingId = rec.id
                                                    draftStatus = rec.followUpStatus
                                                    draftActions = rec.followUpActions
                                                    draftParentNotified = rec.parentNotified
                                                    draftEscalate = rec.escalatedToSatgasPusat
                                                    draftGrantReduction = false
                                                    draftReductionPointsText = rec.points.coerceAtMost(5).coerceAtLeast(1).toString()
                                                }
                                            },
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text(if (isEditing) (if (isEn) "Close Editor" else "Tutup") else (if (isEn) "Update Status" else "Kelola Sanksi"), fontSize = 11.sp)
                                        }
                                        if (rec.linkedKonselingId <= 0L && userRole == UserRole.WALI) {
                                            OutlinedButton(
                                                onClick = { onLinkToKonseling(rec) },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("btn_link_konseling_${rec.id}")
                                            ) {
                                                Icon(Icons.Default.Psychology, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFF6D28D9))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (isEn) "Link Counseling" else "Tautkan Konseling", fontSize = 11.sp, color = Color(0xFF6D28D9))
                                            }
                                        }
                                        OutlinedButton(
                                            onClick = { onExportBeritaAcaraPdf(rec) },
                                            shape = RoundedCornerShape(8.dp),
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("btn_berita_acara_${rec.id}")
                                        ) {
                                            Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFFB91C1C))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Berita Acara PDF", fontSize = 11.sp, color = Color(0xFFB91C1C))
                                        }
                                        if (canManage && onEditPelanggaranRecord != null) {
                                            OutlinedButton(
                                                onClick = { onEditPelanggaranRecord(rec) },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("btn_tl_edit_pelanggaran_${rec.id}")
                                            ) {
                                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.primary)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (isEn) "Edit" else "Edit", fontSize = 11.sp)
                                            }
                                        }
                                        if (canManage && onDeletePelanggaranRecord != null) {
                                            OutlinedButton(
                                                onClick = { pendingDeleteRecord = rec },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("btn_tl_delete_pelanggaran_${rec.id}")
                                            ) {
                                                Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.error)
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (isEn) "Delete" else "Hapus", fontSize = 11.sp, color = MaterialTheme.colorScheme.error)
                                            }
                                        }
                                    }
                                }

                                if (isEditing && canView) {
                                    HorizontalDivider()
                                    FlowRow(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        PelanggaranHelper.FOLLOW_UP_STATUSES.forEach { stCode ->
                                            FilterChip(
                                                selected = draftStatus == stCode,
                                                onClick = { draftStatus = stCode },
                                                label = { Text(PelanggaranHelper.statusLabel(stCode, isEn), fontSize = 10.5.sp) }
                                            )
                                        }
                                    }
                                    OutlinedTextField(
                                        value = draftActions,
                                        onValueChange = { draftActions = it },
                                        label = { Text(if (isEn) "Action & Coaching Notes" else "Catatan Pembinaan / Sanksi") },
                                        minLines = 2,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(if (isEn) "Parent Notified" else "Kabari Ortu", fontSize = 11.5.sp)
                                        Switch(checked = draftParentNotified, onCheckedChange = { draftParentNotified = it })
                                    }
                                    if (draftStatus == PelanggaranHelper.STATUS_SELESAI) {
                                        val parsedReduction = draftReductionPointsText.trim().toIntOrNull()?.coerceIn(1, 100) ?: 5
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = Color(0xFFF0FDFA),
                                            border = BorderStroke(1.dp, Color(0xFF99F6E4)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(10.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(
                                                            text = if (isEn) "Reduce Points (Punishment Completed)" else "Kurangi Poin (Hukuman / Pembinaan Selesai)",
                                                            fontSize = 11.5.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF0F766E)
                                                        )
                                                        Text(
                                                            text = if (isEn) {
                                                                "Logged in student history; surplus turns into Appreciation."
                                                            } else {
                                                                "Tercatat di histori siswa; kelebihan jadi Poin Apresiasi."
                                                            },
                                                            fontSize = 10.sp,
                                                            color = Color(0xFF115E59)
                                                        )
                                                    }
                                                    Switch(
                                                        checked = draftGrantReduction,
                                                        onCheckedChange = { draftGrantReduction = it },
                                                        modifier = Modifier.testTag("switch_grant_punishment_reduction")
                                                    )
                                                }
                                                if (draftGrantReduction) {
                                                    OutlinedTextField(
                                                        value = draftReductionPointsText,
                                                        onValueChange = { input ->
                                                            draftReductionPointsText = input.filter { it.isDigit() }.take(3)
                                                        },
                                                        label = { Text(if (isEn) "Points Reduced" else "Poin Dikurangi") },
                                                        singleLine = true,
                                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                                        shape = RoundedCornerShape(8.dp),
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .testTag("input_punishment_reduction_points")
                                                    )
                                                    Row(
                                                        modifier = Modifier.horizontalScroll(rememberScrollState()),
                                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                    ) {
                                                        listOf(2, 3, 5, rec.points.coerceAtLeast(1)).distinct().sorted().forEach { preset ->
                                                            FilterChip(
                                                                selected = parsedReduction == preset,
                                                                onClick = { draftReductionPointsText = preset.toString() },
                                                                label = { Text("-$preset Poin", fontSize = 10.5.sp, fontWeight = FontWeight.Bold) }
                                                            )
                                                        }
                                                    }
                                                    if (cat == PedomanRiskCategory.BERAT) {
                                                        Surface(
                                                            shape = RoundedCornerShape(8.dp),
                                                            color = Color(0xFFFEE2E2)
                                                        ) {
                                                            Text(
                                                                text = if (isEn) {
                                                                    "Severe violation record & Satgas emergency escalation remain preserved."
                                                                } else {
                                                                    "Catatan pelanggaran Berat & penanganan darurat Satgas tetap terjaga (hanya skor poin yang berkurang)."
                                                                },
                                                                fontSize = 10.sp,
                                                                fontWeight = FontWeight.SemiBold,
                                                                color = Color(0xFFB91C1C),
                                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    Button(
                                        onClick = {
                                            val applyReduction = draftStatus == PelanggaranHelper.STATUS_SELESAI && draftGrantReduction
                                            val reductionPts = if (applyReduction) {
                                                draftReductionPointsText.trim().toIntOrNull()?.coerceIn(1, 100) ?: 5
                                            } else {
                                                0
                                            }
                                            if (onUpdateFollowUpWithReduction != null) {
                                                onUpdateFollowUpWithReduction(
                                                    rec,
                                                    draftStatus,
                                                    draftActions,
                                                    draftParentNotified,
                                                    draftEscalate,
                                                    applyReduction,
                                                    reductionPts
                                                )
                                            } else {
                                                onUpdateFollowUp(rec, draftStatus, draftActions, draftParentNotified, draftEscalate)
                                            }
                                            editingId = null
                                        },
                                        colors = ButtonDefaults.buttonColors(containerColor = catColor),
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("btn_save_tindak_lanjut_${rec.id}")
                                    ) {
                                        Text(if (isEn) "Save Follow-Up" else "Simpan Tindak Lanjut", fontWeight = FontWeight.Bold)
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
            title = { Text(if (isEn) "Delete Violation Case?" else "Hapus Catatan Pelanggaran?") },
            text = {
                Text(
                    if (isEn) {
                        "Are you sure you want to delete ${target.ruleCode} for ${target.studentName}?"
                    } else {
                        "Yakin ingin menghapus catatan ${target.ruleCode} milik ${target.studentName}?"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeletePelanggaranRecord?.invoke(target)
                        pendingDeleteRecord = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                    modifier = Modifier.testTag("btn_confirm_delete_tl_pelanggaran")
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PelanggaranRekapSheet(
    records: List<PelanggaranRecord>,
    students: List<ChildStudent>,
    currentUsername: String?,
    currentWaliName: String,
    isAdminUser: Boolean,
    userRole: UserRole,
    ruleSpecs: List<com.example.data.model.PelanggaranRuleSpec> = PedomanPelanggaranCatalog.RULES,
    onDismiss: () -> Unit,
    onExportSchoolRecapPdf: () -> Unit,
    onExportBeritaAcaraPdf: (PelanggaranRecord) -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val stats = remember(records) { PelanggaranHelper.computeSchoolStats(records) }
    val topCodes = remember(records) {
        records.filter { !it.isDeleted }
            .groupBy { it.ruleCode }
            .entries
            .sortedByDescending { it.value.size }
            .take(5)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 620.dp)
                    .navigationBarsPadding()
                    .testTag("pelanggaran_rekap_sheet")
            ) {
                PopupGradientHeader(
                    title = if (isEn) "Violation Recap & Official PDF" else "Rekapitulasi & Berita Acara PDF",
                    subtitle = if (isEn) "${students.size} students monitored • School Satgas SR Report" else "${students.size} siswa dipantau • Laporan Resmi Satgas SR",
                    icon = Icons.Default.PictureAsPdf,
                    palette = PopupHeaderPalettes.RoyalBlue,
                    onDismiss = onDismiss,
                    closeContentDescription = if (isEn) "Close" else "Tutup"
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 580.dp),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "rekap_kpi_btn") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RekapStatBox("${stats.totalCases}", if (isEn) "Total Cases" else "Total Kasus", Color(0xFFFEE2E2), Color(0xFFB91C1C), Modifier.weight(1f))
                                RekapStatBox("${stats.activeCases}", if (isEn) "Active" else "Kasus Aktif", Color(0xFFFFEDD5), Color(0xFFC2410C), Modifier.weight(1f))
                                RekapStatBox("${stats.overdueSlaCount}", if (isEn) "Overdue SLA" else "Lewat SLA", Color(0xFFFEF2F2), Color(0xFFDC2626), Modifier.weight(1f))
                                RekapStatBox("${stats.escalatedCount}", if (isEn) "Escalated" else "Eskalasi", Color(0xFFEDE9FE), Color(0xFF6D28D9), Modifier.weight(1f))
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                RekapStatBox("${stats.ringanCount}", "Ringan", Color(0xFFECFDF5), Color(0xFF047857), Modifier.weight(1f))
                                RekapStatBox("${stats.sedangCount}", "Sedang", Color(0xFFFFFBEB), Color(0xFFD97706), Modifier.weight(1f))
                                RekapStatBox("${stats.beratCount}", "Berat", Color(0xFFFEF2F2), Color(0xFFDC2626), Modifier.weight(1f))
                                RekapStatBox("${stats.rewardRecordsCount}", if (isEn) "Reward" else "Kebaikan", Color(0xFFCCFBF1), Color(0xFF0F766E), Modifier.weight(1f))
                            }
                            Button(
                                onClick = onExportSchoolRecapPdf,
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB91C1C)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_export_pelanggaran_recap_pdf")
                            ) {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEn) "Export School Recap PDF" else "Cetak PDF Rekap Sekolah (A4)", fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (topCodes.isNotEmpty()) {
                        item(key = "rekap_top_codes") {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (isEn) "Top Rule Codes" else "Pasal Paling Sering Muncul",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                    topCodes.forEach { (code, list) ->
                                        val spec = ruleSpecs.firstOrNull { it.code.equals(code, ignoreCase = true) }
                                            ?: PedomanPelanggaranCatalog.findRule(code)
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = "$code — ${spec?.description?.take(48) ?: ""}",
                                                fontSize = 11.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                                modifier = Modifier.weight(1f)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text("${list.size}x", fontSize = 11.5.sp, fontWeight = FontWeight.ExtraBold)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    items(records.filter { !it.isDeleted }.take(15), key = { "rekap_ba_${it.id}" }) { rec ->
                        val isReward = PelanggaranHelper.isRewardRecord(rec)
                        val canView = PelanggaranHelper.canViewSensitiveDetails(
                            record = rec,
                            currentUsername = currentUsername,
                            currentWaliName = currentWaliName,
                            isAdmin = isAdminUser,
                            userRole = userRole
                        )
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (isReward) Color(0xFF99F6E4) else MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 9.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rec.studentName, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                    val ptsSign = if (isReward) "-" else "+"
                                    Text(
                                        text = if (canView) "${rec.ruleCode} ($ptsSign${rec.points} Poin) • ${rec.title}" else "${rec.ruleCode} • Kasus Sensitif",
                                        fontSize = 11.sp,
                                        color = if (isReward) Color(0xFF0F766E) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                if (canView && !isReward) {
                                    OutlinedButton(
                                        onClick = { onExportBeritaAcaraPdf(rec) },
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color(0xFFB91C1C))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Berita Acara", fontSize = 11.sp, color = Color(0xFFB91C1C))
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

@Composable
private fun RekapStatBox(
    value: String,
    label: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(bg)
            .padding(vertical = 8.dp, horizontal = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(value, fontSize = 15.sp, fontWeight = FontWeight.ExtraBold, color = fg, maxLines = 1)
        Text(label, fontSize = 10.sp, fontWeight = FontWeight.SemiBold, color = fg, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}
