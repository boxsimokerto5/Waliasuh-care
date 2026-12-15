package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.RestartAlt
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.PedomanPelanggaranCatalog
import com.example.data.model.PedomanRiskCategory
import com.example.data.model.PelanggaranRule
import com.example.ui.components.PopupGradientHeader
import com.example.ui.components.PopupHeaderPalettes
import com.example.util.i18n.LocalAppStrings
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun KelolaPasalPelanggaranSheet(
    rules: List<PelanggaranRule>,
    schoolId: String,
    usageCountsByCode: Map<String, Int> = emptyMap(),
    onDismiss: () -> Unit,
    onSaveRule: (
        existing: PelanggaranRule?,
        code: String,
        category: PedomanRiskCategory,
        description: String,
        defaultPoints: Int,
        initialHandling: String,
        isMandatorySensitive: Boolean,
        isActive: Boolean
    ) -> Unit,
    onToggleRuleActive: (PelanggaranRule, Boolean) -> Unit,
    onDeleteRule: (PelanggaranRule) -> Unit,
    onResetToDefault: () -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val effectiveRules = remember(rules, schoolId) {
        val scoped = rules.filter {
            !it.isDeleted && (schoolId.isBlank() || it.schoolId.equals(schoolId, ignoreCase = true))
        }
        val base = scoped.ifEmpty { PedomanPelanggaranCatalog.defaultSchoolRules(schoolId) }
        base.sortedWith(
            compareBy<PelanggaranRule> { PedomanRiskCategory.fromCode(it.riskCategory).ordinal }
                .thenBy { it.sortOrder }
                .thenBy { it.code.uppercase(Locale.ROOT) }
        )
    }

    var searchQuery by remember { mutableStateOf("") }
    var filterKey by remember { mutableStateOf("ALL") } // ALL, RINGAN, SEDANG, BERAT, REWARD, INACTIVE
    var showEditorFor by remember { mutableStateOf<Pair<Boolean, PelanggaranRule?>>(false to null) }
    var pendingDeleteRule by remember { mutableStateOf<PelanggaranRule?>(null) }
    var showResetConfirmDialog by remember { mutableStateOf(false) }

    val activeCount = remember(effectiveRules) { effectiveRules.count { it.isActive } }
    val inactiveCount = remember(effectiveRules) { effectiveRules.count { !it.isActive } }
    val ringanCount = remember(effectiveRules) {
        effectiveRules.count { it.isActive && PedomanRiskCategory.fromCode(it.riskCategory) == PedomanRiskCategory.RINGAN }
    }
    val sedangCount = remember(effectiveRules) {
        effectiveRules.count { it.isActive && PedomanRiskCategory.fromCode(it.riskCategory) == PedomanRiskCategory.SEDANG }
    }
    val beratCount = remember(effectiveRules) {
        effectiveRules.count { it.isActive && PedomanRiskCategory.fromCode(it.riskCategory) == PedomanRiskCategory.BERAT }
    }
    val rewardCount = remember(effectiveRules) {
        effectiveRules.count { it.isActive && PedomanRiskCategory.fromCode(it.riskCategory) == PedomanRiskCategory.REWARD }
    }

    val filteredRules = remember(effectiveRules, searchQuery, filterKey) {
        val q = searchQuery.trim()
        effectiveRules.filter { rule ->
            val matchesCat = when (filterKey) {
                "RINGAN" -> PedomanRiskCategory.fromCode(rule.riskCategory) == PedomanRiskCategory.RINGAN
                "SEDANG" -> PedomanRiskCategory.fromCode(rule.riskCategory) == PedomanRiskCategory.SEDANG
                "BERAT" -> PedomanRiskCategory.fromCode(rule.riskCategory) == PedomanRiskCategory.BERAT
                "REWARD" -> PedomanRiskCategory.fromCode(rule.riskCategory) == PedomanRiskCategory.REWARD
                "INACTIVE" -> !rule.isActive
                else -> true
            }
            val matchesQuery = q.isBlank() ||
                rule.code.contains(q, ignoreCase = true) ||
                rule.description.contains(q, ignoreCase = true) ||
                rule.initialHandling.contains(q, ignoreCase = true)
            matchesCat && matchesQuery
        }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 640.dp)
                    .navigationBarsPadding()
                    .testTag("kelola_pasal_pelanggaran_sheet")
            ) {
                PopupGradientHeader(
                    title = if (isEn) "Manage Violation & Reward Rules" else "Kelola Pasal Pelanggaran & Kebaikan",
                    subtitle = if (isEn) {
                        "$activeCount Active ($ringanCount Minor • $sedangCount Mod • $beratCount Severe • $rewardCount Reward)"
                    } else {
                        "$activeCount Pasal Aktif ($ringanCount Ringan • $sedangCount Sedang • $beratCount Berat • $rewardCount Kebaikan)"
                    },
                    icon = Icons.Default.Gavel,
                    palette = PopupHeaderPalettes.CrimsonRed,
                    onDismiss = onDismiss,
                    closeContentDescription = if (isEn) "Close" else "Tutup",
                    closeTestTag = "btn_close_kelola_pasal"
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 620.dp)
                        .testTag("list_manage_pelanggaran_rules"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item(key = "manage_pasal_info_banner") {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = Color(0xFFFFFBEB),
                            border = BorderStroke(1.dp, Color(0xFFFDE68A)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = null,
                                    tint = Color(0xFFB45309),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isEn) {
                                        "Point or rule updates sync automatically to all caregivers in this school and apply to new records (past student points remain unchanged)."
                                    } else {
                                        "Perubahan poin atau pasal otomatis tersinkron ke semua Wali Asuh sekolah ini dan berlaku untuk input baru (poin riwayat lama tetap terjaga)."
                                    },
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    color = Color(0xFF78350F)
                                )
                            }
                        }
                    }

                    item(key = "manage_pasal_actions") {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showEditorFor = true to null },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB91C1C)),
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_add_pelanggaran_rule")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isEn) "Add Rule" else "Tambah Pasal",
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedButton(
                                onClick = { showResetConfirmDialog = true },
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_reset_pelanggaran_rules")
                            ) {
                                Icon(Icons.Default.RestartAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = if (isEn) "Reset ${PedomanPelanggaranCatalog.RULES.size}" else "Reset ${PedomanPelanggaranCatalog.RULES.size} Pasal",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    item(key = "manage_pasal_search_filters") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = {
                                    Text(
                                        if (isEn) "Search rule code, text, or handling..."
                                        else "Cari kode pasal, uraian, atau penanganan..."
                                    )
                                },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_search_manage_pasal")
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = filterKey == "ALL",
                                    onClick = { filterKey = "ALL" },
                                    label = {
                                        Text(
                                            if (isEn) "All (${effectiveRules.size})" else "Semua (${effectiveRules.size})",
                                            fontSize = 11.5.sp
                                        )
                                    }
                                )
                                FilterChip(
                                    selected = filterKey == "RINGAN",
                                    onClick = { filterKey = "RINGAN" },
                                    label = {
                                        Text(
                                            if (isEn) "Minor ($ringanCount)" else "Ringan ($ringanCount)",
                                            fontSize = 11.5.sp
                                        )
                                    }
                                )
                                FilterChip(
                                    selected = filterKey == "SEDANG",
                                    onClick = { filterKey = "SEDANG" },
                                    label = {
                                        Text(
                                            if (isEn) "Moderate ($sedangCount)" else "Sedang ($sedangCount)",
                                            fontSize = 11.5.sp
                                        )
                                    }
                                )
                                FilterChip(
                                    selected = filterKey == "BERAT",
                                    onClick = { filterKey = "BERAT" },
                                    label = {
                                        Text(
                                            if (isEn) "Severe ($beratCount)" else "Berat ($beratCount)",
                                            fontSize = 11.5.sp
                                        )
                                    }
                                )
                                FilterChip(
                                    selected = filterKey == "REWARD",
                                    onClick = { filterKey = "REWARD" },
                                    label = {
                                        Text(
                                            if (isEn) "Reward ($rewardCount)" else "Kebaikan ($rewardCount)",
                                            fontSize = 11.5.sp
                                        )
                                    },
                                    modifier = Modifier.testTag("chip_manage_filter_reward")
                                )
                                if (inactiveCount > 0) {
                                    FilterChip(
                                        selected = filterKey == "INACTIVE",
                                        onClick = { filterKey = "INACTIVE" },
                                        label = {
                                            Text(
                                                if (isEn) "Inactive ($inactiveCount)" else "Nonaktif ($inactiveCount)",
                                                fontSize = 11.5.sp
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (filteredRules.isEmpty()) {
                        item(key = "manage_pasal_empty") {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(20.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Search,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    Text(
                                        text = if (isEn) "No matching violation rules found." else "Tidak ada pasal yang cocok dengan filter/pencarian.",
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        items(filteredRules, key = { "${it.code}_${it.id}" }) { rule ->
                            val category = PedomanRiskCategory.fromCode(rule.riskCategory)
                            val isRewardRule = category.isReward
                            val catColor = Color(category.accentHex)
                            val usageCount = usageCountsByCode[rule.code.trim().uppercase(Locale.ROOT)] ?: 0
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = when {
                                        !rule.isActive -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                        isRewardRule -> Color(0xFFF0FDFA)
                                        else -> MaterialTheme.colorScheme.surface
                                    }
                                ),
                                border = BorderStroke(
                                    1.dp,
                                    when {
                                        !rule.isActive -> Color(0xFF94A3B8)
                                        isRewardRule -> Color(0xFF99F6E4)
                                        else -> MaterialTheme.colorScheme.outlineVariant
                                    }
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("manage_rule_card_${rule.code}")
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
                                        Row(
                                            modifier = Modifier.weight(1f),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = if (rule.isActive) catColor else Color(0xFF64748B)
                                            ) {
                                                Text(
                                                    text = rule.code,
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = Color(category.bgHex)
                                            ) {
                                                val ptsPrefix = if (isRewardRule) "-" else "+"
                                                Text(
                                                    text = "${if (isEn) category.labelEn else category.labelId} • $ptsPrefix${rule.defaultPoints} Poin",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = catColor,
                                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                                )
                                            }
                                            if (rule.isMandatorySensitive) {
                                                Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFEDE9FE)) {
                                                    Icon(
                                                        imageVector = Icons.Default.Lock,
                                                        contentDescription = if (isEn) "Confidential rule" else "Pasal Rahasia",
                                                        tint = Color(0xFF6D28D9),
                                                        modifier = Modifier
                                                            .padding(horizontal = 5.dp, vertical = 3.dp)
                                                            .size(12.dp)
                                                    )
                                                }
                                            }
                                        }
                                        if (usageCount > 0) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = Color(0xFFE0F2FE)
                                            ) {
                                                Text(
                                                    text = if (isEn) "Used ${usageCount}x" else "Dipakai ${usageCount}x",
                                                    fontSize = 9.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF0369A1),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    Text(
                                        text = rule.description,
                                        fontSize = 12.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        lineHeight = 17.sp,
                                        color = if (rule.isActive) {
                                            MaterialTheme.colorScheme.onSurface
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )

                                    if (rule.initialHandling.isNotBlank()) {
                                        Box(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(
                                                    Color(category.bgHex).copy(alpha = if (rule.isActive) 0.7f else 0.35f),
                                                    RoundedCornerShape(8.dp)
                                                )
                                                .padding(horizontal = 9.dp, vertical = 6.dp)
                                        ) {
                                            Text(
                                                text = "${if (isRewardRule) (if (isEn) "Criteria" else "Keterangan") else (if (isEn) "Handling" else "Penanganan")}: ${rule.initialHandling}",
                                                fontSize = 10.8.sp,
                                                lineHeight = 14.5.sp,
                                                color = Color(0xFF334155),
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Switch(
                                                checked = rule.isActive,
                                                onCheckedChange = { active -> onToggleRuleActive(rule, active) },
                                                modifier = Modifier.testTag("switch_manage_rule_active_${rule.code}")
                                            )
                                            Text(
                                                text = if (rule.isActive) {
                                                    if (isEn) "Active" else "Aktif"
                                                } else {
                                                    if (isEn) "Inactive" else "Nonaktif"
                                                },
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = if (rule.isActive) Color(0xFF047857) else Color(0xFF64748B)
                                            )
                                        }

                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            OutlinedButton(
                                                onClick = { showEditorFor = true to rule },
                                                shape = RoundedCornerShape(8.dp),
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                                modifier = Modifier
                                                    .heightIn(min = 48.dp)
                                                    .testTag("btn_edit_pelanggaran_rule_${rule.code}")
                                            ) {
                                                Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(if (isEn) "Edit" else "Edit Poin/Pasal", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                            }
                                            IconButton(
                                                onClick = { pendingDeleteRule = rule },
                                                modifier = Modifier
                                                    .minimumInteractiveComponentSize()
                                                    .testTag("btn_delete_pelanggaran_rule_${rule.code}")
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.DeleteOutline,
                                                    contentDescription = if (isEn) "Delete Rule ${rule.code}" else "Hapus Pasal ${rule.code}",
                                                    tint = MaterialTheme.colorScheme.error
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

    if (showEditorFor.first) {
        PasalPelanggaranEditorDialog(
            existingRule = showEditorFor.second,
            existingRules = effectiveRules,
            onDismiss = { showEditorFor = false to null },
            onSave = { code, category, desc, points, handling, isSensitive, isActive ->
                onSaveRule(
                    showEditorFor.second,
                    code,
                    category,
                    desc,
                    points,
                    handling,
                    isSensitive,
                    isActive
                )
                showEditorFor = false to null
            }
        )
    }

    pendingDeleteRule?.let { target ->
        val usedCount = usageCountsByCode[target.code.trim().uppercase(Locale.ROOT)] ?: 0
        AlertDialog(
            onDismissRequest = { pendingDeleteRule = null },
            title = {
                Text(
                    text = if (isEn) "Remove Rule ${target.code}?" else "Hapus Pasal ${target.code}?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (usedCount > 0) {
                        if (isEn) {
                            "Rule ${target.code} has been used in $usedCount historical case(s). Deactivating it hides it from new reports while preserving history cleanly, or you can still permanently remove it from the active guide."
                        } else {
                            "Pasal ${target.code} sudah dipakai pada $usedCount riwayat pelanggaran siswa. Disarankan 'Nonaktifkan Saja' agar tidak muncul saat input baru namun arsip tetap rapi, atau pilih 'Tetap Hapus'."
                        }
                    } else {
                        if (isEn) {
                            "Are you sure you want to delete rule ${target.code} (${target.description})?"
                        } else {
                            "Yakin ingin menghapus pasal ${target.code} (${target.description}) dari daftar pedoman sekolah?"
                        }
                    },
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                if (usedCount > 0 && target.isActive) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TextButton(
                            onClick = {
                                onDeleteRule(target)
                                pendingDeleteRule = null
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_confirm_delete_pelanggaran_rule")
                        ) {
                            Text(
                                text = if (isEn) "Delete Anyway" else "Tetap Hapus",
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Button(
                            onClick = {
                                onToggleRuleActive(target, false)
                                pendingDeleteRule = null
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFD97706)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_deactivate_instead_delete")
                        ) {
                            Text(if (isEn) "Deactivate Only" else "Nonaktifkan Saja")
                        }
                    }
                } else {
                    Button(
                        onClick = {
                            onDeleteRule(target)
                            pendingDeleteRule = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_confirm_delete_pelanggaran_rule")
                    ) {
                        Text(if (isEn) "Delete" else "Hapus")
                    }
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingDeleteRule = null },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(if (isEn) "Cancel" else "Batal")
                }
            }
        )
    }

    if (showResetConfirmDialog) {
        val defaultCount = PedomanPelanggaranCatalog.RULES.size
        AlertDialog(
            onDismissRequest = { showResetConfirmDialog = false },
            title = {
                Text(
                    text = if (isEn) "Restore $defaultCount Official Rules?" else "Pulihkan $defaultCount Pasal Bawaan?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isEn) {
                        "This restores all $defaultCount standard rules (${PedomanPelanggaranCatalog.VIOLATION_RULES.size} violations & ${PedomanPelanggaranCatalog.DEFAULT_REWARD_RULES.size} good deeds/rewards) for this school and removes extra custom rules. Existing student history remains untouched."
                    } else {
                        "Semua $defaultCount pasal standar (${PedomanPelanggaranCatalog.VIOLATION_RULES.size} pelanggaran & ${PedomanPelanggaranCatalog.DEFAULT_REWARD_RULES.size} kebaikan/reward) akan dipulihkan untuk sekolah ini, serta pasal tambahan kustom akan dihapus. Riwayat poin siswa yang sudah tercatat tidak akan berubah."
                    },
                    fontSize = 13.sp,
                    lineHeight = 18.sp
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetToDefault()
                        showResetConfirmDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB91C1C)),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_confirm_reset_pelanggaran_rules")
                ) {
                    Text(if (isEn) "Restore Default" else "Pulihkan")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showResetConfirmDialog = false },
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Text(if (isEn) "Cancel" else "Batal")
                }
            }
        )
    }
}

@Composable
private fun PasalPelanggaranEditorDialog(
    existingRule: PelanggaranRule?,
    existingRules: List<PelanggaranRule>,
    onDismiss: () -> Unit,
    onSave: (
        code: String,
        category: PedomanRiskCategory,
        description: String,
        defaultPoints: Int,
        initialHandling: String,
        isMandatorySensitive: Boolean,
        isActive: Boolean
    ) -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    val initialCat = PedomanRiskCategory.fromCode(existingRule?.riskCategory)
    var category by remember(existingRule) { mutableStateOf(initialCat) }
    var codeText by remember(existingRule) {
        mutableStateOf(
            existingRule?.code ?: PedomanPelanggaranCatalog.suggestNextCode(existingRules, initialCat)
        )
    }
    var userEditedCode by remember(existingRule) { mutableStateOf(existingRule != null) }
    var pointsText by remember(existingRule) {
        mutableStateOf((existingRule?.defaultPoints ?: 10).toString())
    }
    var descriptionText by remember(existingRule) {
        mutableStateOf(existingRule?.description.orEmpty())
    }
    var handlingText by remember(existingRule) {
        mutableStateOf(
            existingRule?.initialHandling ?: initialCat.slaLabelId
        )
    }
    var userEditedHandling by remember(existingRule) { mutableStateOf(existingRule != null) }
    var isSensitive by remember(existingRule) {
        mutableStateOf(existingRule?.isMandatorySensitive == true)
    }
    var isActive by remember(existingRule) {
        mutableStateOf(existingRule?.isActive ?: true)
    }

    val parsedPoints = pointsText.filter { it.isDigit() }.toIntOrNull() ?: 0
    val isValid = codeText.isNotBlank() && descriptionText.isNotBlank() && pointsText.isNotBlank()

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 6.dp,
                shadowElevation = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 540.dp)
                    .heightIn(max = 680.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = if (existingRule != null) {
                            if (isEn) "Edit Rule ${existingRule.code}" else "Edit Pasal ${existingRule.code}"
                        } else {
                            if (isEn) "Add New Rule" else "Tambah Pasal Pelanggaran"
                        },
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Column(
                        modifier = Modifier
                            .weight(1f, fill = false)
                            .fillMaxWidth()
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                Text(
                    text = if (isEn) "Category (Violation or Reward)" else "Kategori (Pelanggaran atau Kebaikan)",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PedomanRiskCategory.entries.forEach { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = {
                                category = cat
                                if (cat.isReward) {
                                    isSensitive = false
                                }
                                if (!userEditedCode && existingRule == null) {
                                    codeText = PedomanPelanggaranCatalog.suggestNextCode(existingRules, cat)
                                }
                                if (!userEditedHandling && existingRule == null) {
                                    handlingText = cat.slaLabelId
                                }
                                if (existingRule == null) {
                                    val defaultPts = when (cat) {
                                        PedomanRiskCategory.RINGAN -> 10
                                        PedomanRiskCategory.SEDANG -> 25
                                        PedomanRiskCategory.BERAT -> 75
                                        PedomanRiskCategory.REWARD -> 2
                                    }
                                    pointsText = defaultPts.toString()
                                }
                            },
                            label = {
                                Text(
                                    text = if (isEn) cat.labelEn else cat.labelId,
                                    fontSize = 11.5.sp
                                )
                            },
                            modifier = Modifier.testTag("chip_editor_cat_${cat.code.lowercase()}")
                        )
                    }
                }
                Text(
                    text = if (isEn) category.slaLabelEn else category.slaLabelId,
                    fontSize = 10.5.sp,
                    color = Color(category.accentHex),
                    fontWeight = FontWeight.Medium
                )

                val isRewardCat = category.isReward
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = codeText,
                        onValueChange = {
                            userEditedCode = true
                            codeText = it.uppercase(Locale.ROOT).take(12)
                        },
                        label = { Text(if (isRewardCat) (if (isEn) "Reward Code" else "Kode Kebaikan") else (if (isEn) "Code" else "Kode Pasal")) },
                        placeholder = { Text(if (isRewardCat) "K-09" else "R-25") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_editor_rule_code")
                    )
                    OutlinedTextField(
                        value = pointsText,
                        onValueChange = { raw ->
                            pointsText = raw.filter { it.isDigit() }.take(3)
                        },
                        label = { Text(if (isRewardCat) (if (isEn) "Points Reduced" else "Pengurangan Poin") else (if (isEn) "Points" else "Bobot Poin")) },
                        placeholder = { Text(if (isRewardCat) "2" else "10") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("input_editor_rule_points")
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val presets = if (isRewardCat) listOf(1, 2, 3, 5, 10, 15, 20) else listOf(5, 10, 15, 20, 25, 30, 50, 75, 100)
                    presets.forEach { preset ->
                        FilterChip(
                            selected = parsedPoints == preset,
                            onClick = { pointsText = preset.toString() },
                            label = { Text(if (isRewardCat) "-$preset" else "+$preset", fontSize = 10.5.sp) }
                        )
                    }
                }

                OutlinedTextField(
                    value = descriptionText,
                    onValueChange = { descriptionText = it },
                    label = { Text(if (isRewardCat) (if (isEn) "Good Deed / Reward Description" else "Uraian Kebaikan / Reward") else (if (isEn) "Violation Description" else "Uraian Pelanggaran")) },
                    placeholder = {
                        Text(
                            if (isRewardCat) {
                                if (isEn) "e.g. Completing Sunnah fasting or restorative task..."
                                else "Misal: Melaksanakan puasa sunnah atau menyelesaikan pembinaan..."
                            } else if (isEn) {
                                "Describe the conduct rule clearly..."
                            } else {
                                "Tuliskan bunyi pasal pelanggaran secara jelas..."
                            }
                        )
                    },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_editor_rule_desc")
                )

                OutlinedTextField(
                    value = handlingText,
                    onValueChange = {
                        userEditedHandling = true
                        handlingText = it
                    },
                    label = { Text(if (isRewardCat) (if (isEn) "Verification / Appreciation Criteria" else "Kriteria Verifikasi / Keterangan") else (if (isEn) "Initial Handling Guidance" else "Panduan Penanganan Awal")) },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_editor_rule_handling")
                )

                if (!isRewardCat) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEn) "Mandatory Sensitive / Confidential" else "Mode Kasus Rahasia / Sensitif",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = if (isEn) "Restrict details to reporter & School Admin" else "Detail kasus otomatis dibatasi hanya pelapor & Admin",
                                fontSize = 10.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(checked = isSensitive, onCheckedChange = { isSensitive = it })
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (isEn) "Active in Caregiver Input List" else "Aktif di Pilihan Catat Wali Asuh",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(checked = isActive, onCheckedChange = { isActive = it })
                }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        TextButton(
                            onClick = onDismiss,
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Text(if (isEn) "Cancel" else "Batal")
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Button(
                            onClick = {
                                onSave(
                                    codeText.trim().uppercase(Locale.ROOT),
                                    category,
                                    descriptionText.trim(),
                                    parsedPoints.coerceIn(0, 500),
                                    handlingText.trim(),
                                    if (category.isReward) false else isSensitive,
                                    isActive
                                )
                            },
                            enabled = isValid,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(category.accentHex)),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_save_pelanggaran_rule_editor")
                        ) {
                            Text(if (isEn) "Save" else "Simpan")
                        }
                    }
                }
            }
        }
    }
}
