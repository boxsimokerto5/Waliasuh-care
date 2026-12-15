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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CumulativeThresholdBand
import com.example.data.model.PedomanPelanggaranCatalog
import com.example.data.model.PedomanRiskCategory
import com.example.data.model.PelanggaranRuleSpec
import com.example.ui.components.PopupGradientHeader
import com.example.ui.components.PopupHeaderPalettes
import com.example.util.i18n.LocalAppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PelanggaranPedomanSheet(
    rules: List<PelanggaranRuleSpec> = PedomanPelanggaranCatalog.RULES,
    onDismiss: () -> Unit,
    onSelectRuleToReport: (PelanggaranRuleSpec) -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<PedomanRiskCategory?>(null) }

    val effectiveRules = remember(rules) {
        rules.ifEmpty { PedomanPelanggaranCatalog.RULES }
    }
    val ringanCount = remember(effectiveRules) {
        effectiveRules.count { it.category == PedomanRiskCategory.RINGAN }
    }
    val sedangCount = remember(effectiveRules) {
        effectiveRules.count { it.category == PedomanRiskCategory.SEDANG }
    }
    val beratCount = remember(effectiveRules) {
        effectiveRules.count { it.category == PedomanRiskCategory.BERAT }
    }
    val rewardCount = remember(effectiveRules) {
        effectiveRules.count { it.category == PedomanRiskCategory.REWARD }
    }

    val filteredRules = remember(effectiveRules, selectedCategory, searchQuery) {
        val q = searchQuery.trim()
        effectiveRules.filter { rule ->
            (selectedCategory == null || rule.category == selectedCategory) &&
                (q.isBlank() ||
                    rule.code.contains(q, ignoreCase = true) ||
                    rule.description.contains(q, ignoreCase = true) ||
                    rule.initialHandling.contains(q, ignoreCase = true))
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
                    .widthIn(max = 620.dp)
                    .navigationBarsPadding()
                    .testTag("pelanggaran_pedoman_sheet")
            ) {
                PopupGradientHeader(
                    title = if (isEn) "${effectiveRules.size}-Rule Conduct Guidelines" else "Pedoman Acuan ${effectiveRules.size} Pasal Pelanggaran",
                    subtitle = if (isEn) "$ringanCount Minor • $sedangCount Mod • $beratCount Severe • $rewardCount Reward" else "$ringanCount Ringan • $sedangCount Sedang • $beratCount Berat • $rewardCount Kebaikan",
                    icon = Icons.Default.MenuBook,
                    palette = PopupHeaderPalettes.AmberBronze,
                    onDismiss = onDismiss,
                    closeContentDescription = if (isEn) "Close" else "Tutup",
                    closeTestTag = "btn_close_pelanggaran_pedoman"
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 620.dp)
                        .testTag("list_pedoman_rules"),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // 4 Cumulative Threshold Bands horizontal scroll
                    item(key = "pedoman_threshold_bands") {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = if (isEn) "4 Cumulative Score Stages" else "4 Tahap Akumulasi Poin & Sanksi Pembinaan",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CumulativeThresholdBand.entries.forEach { band ->
                                    val accent = Color(band.accentHex)
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = Color(band.bgHex)),
                                        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f)),
                                        shape = RoundedCornerShape(12.dp),
                                        modifier = Modifier.width(230.dp)
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(10.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Surface(shape = RoundedCornerShape(6.dp), color = accent) {
                                                Text(
                                                    text = band.pointRangeLabel,
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    color = Color.White,
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                            Text(
                                                text = if (isEn) band.titleEn else band.titleId,
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(0xFF0F172A)
                                            )
                                            Text(
                                                text = if (isEn) band.guidanceEn else band.guidanceId,
                                                fontSize = 10.5.sp,
                                                lineHeight = 14.sp,
                                                color = Color(0xFF334155)
                                            )
                                        }
                                    }
                                }
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFCCFBF1)),
                                    border = BorderStroke(1.dp, Color(0xFF0D9488).copy(alpha = 0.4f)),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.width(245.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFF0D9488)) {
                                            Text(
                                                text = if (isEn) "★ Reward & Appreciation" else "★ Kebaikan & Apresiasi",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = if (isEn) "Never Negative → Appreciation" else "Tidak Minus → Jadi Apresiasi",
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F172A)
                                        )
                                        Text(
                                            text = if (isEn) {
                                                "Good deeds & completed punishments reduce points across all levels; surplus becomes Appreciation. Severe records & emergency Satgas handling stay intact."
                                            } else {
                                                "Kebaikan & penebusan hukuman mengurangi poin Ringan/Sedang/Berat (kelebihan jadi Poin Apresiasi). Catatan Berat & penanganan darurat tetap terjaga."
                                            },
                                            fontSize = 10.5.sp,
                                            lineHeight = 14.sp,
                                            color = Color(0xFF115E59)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Search & Filter Controls
                    item(key = "pedoman_search_filters") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                placeholder = { Text(if (isEn) "Search rule code or violation text..." else "Cari kode pasal atau uraian...") },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                singleLine = true,
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_search_pedoman")
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                FilterChip(
                                    selected = selectedCategory == null,
                                    onClick = { selectedCategory = null },
                                    label = { Text(if (isEn) "All (${effectiveRules.size})" else "Semua (${effectiveRules.size})", fontSize = 11.5.sp) }
                                )
                                PedomanRiskCategory.entries.forEach { cat ->
                                    val count = effectiveRules.count { it.category == cat }
                                    FilterChip(
                                        selected = selectedCategory == cat,
                                        onClick = { selectedCategory = cat },
                                        label = { Text("${if (isEn) cat.labelEn else cat.labelId} ($count)", fontSize = 11.5.sp) }
                                    )
                                }
                            }
                        }
                    }

                    items(filteredRules, key = { it.code }) { rule ->
                        val catColor = Color(rule.category.accentHex)
                        val isRewardRule = rule.category.isReward
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isRewardRule) Color(0xFFF0FDFA) else MaterialTheme.colorScheme.surface
                            ),
                            border = BorderStroke(
                                1.dp,
                                if (isRewardRule) Color(0xFF99F6E4) else MaterialTheme.colorScheme.outlineVariant
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("pedoman_rule_card_${rule.code}")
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
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Surface(shape = RoundedCornerShape(6.dp), color = catColor) {
                                            Text(
                                                text = rule.code,
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.ExtraBold,
                                                color = Color.White,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                        Surface(shape = RoundedCornerShape(6.dp), color = Color(rule.category.bgHex)) {
                                            val ptsPrefix = if (isRewardRule) "-" else "+"
                                            Text(
                                                text = "${if (isEn) rule.category.labelEn else rule.category.labelId} • $ptsPrefix${rule.defaultPoints} Poin",
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = catColor,
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (rule.isMandatorySensitive) {
                                            Surface(shape = RoundedCornerShape(6.dp), color = Color(0xFFEDE9FE)) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                                ) {
                                                    Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF6D28D9), modifier = Modifier.size(11.dp))
                                                    Text(
                                                        text = if (isEn) "Private" else "Rahasia",
                                                        fontSize = 9.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFF6D28D9)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                    Text(
                                        text = "#${rule.number}",
                                        fontSize = 10.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }

                                Text(
                                    text = rule.description,
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 17.sp
                                )

                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .background(Color(rule.category.bgHex).copy(alpha = 0.7f), RoundedCornerShape(8.dp))
                                        .padding(horizontal = 9.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = "${if (isRewardRule) (if (isEn) "Criteria" else "Keterangan") else (if (isEn) "Initial Handling" else "Penanganan Awal")}: ${rule.initialHandling}",
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp,
                                        color = Color(0xFF1E293B)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isEn) rule.category.slaLabelEn else rule.category.slaLabelId,
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = catColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = { onSelectRuleToReport(rule) },
                                        colors = ButtonDefaults.buttonColors(containerColor = catColor),
                                        shape = RoundedCornerShape(8.dp),
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                                        modifier = Modifier
                                            .heightIn(min = 48.dp)
                                            .testTag("btn_use_rule_${rule.code}")
                                    ) {
                                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = if (isRewardRule) (if (isEn) "Log Reward" else "Catat Kebaikan") else (if (isEn) "Use Rule" else "Catat Pasal"),
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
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
