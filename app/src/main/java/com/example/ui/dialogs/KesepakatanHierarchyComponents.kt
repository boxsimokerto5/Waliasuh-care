package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.History
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.KesepakatanBab
import com.example.data.model.KesepakatanBersamaHelper
import com.example.data.model.KesepakatanCategory
import com.example.data.model.KesepakatanClause
import com.example.data.model.KesepakatanClausePoint
import com.example.ui.components.PopupGradientHeader
import com.example.ui.components.PopupHeaderPalettes
import java.util.Locale
import java.util.UUID

private val HierLavenderDeep = Color(0xFF6D28D9)
private val HierLavenderMid = Color(0xFF7C3AED)
private val HierLavenderTintLight = Color(0xFFF6F2FF)
private val HierLavenderBorderLight = Color(0xFFE5DBFF)

/**
 * Menampilkan daftar poin/ayat (1), (2), (3) dengan indentasi gantung yang rapi
 * menyerupai dokumen peraturan resmi (sub-poin a., b., c. di dalam teks ikut rapi).
 */
@Composable
internal fun KesepakatanPointsDisplay(
    points: List<KesepakatanClausePoint>,
    isDark: Boolean,
    fontSizeSp: Float = 13f,
    lineHeightSp: Float = 18.5f,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        points.forEachIndexed { idx, pt ->
            val label = pt.numberLabel.trim().ifBlank { "(${idx + 1})" }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = label,
                    fontSize = fontSizeSp.sp,
                    lineHeight = lineHeightSp.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDark) Color(0xFFC4B5FD) else HierLavenderDeep,
                    modifier = Modifier.widthIn(min = 26.dp)
                )
                Text(
                    text = pt.content.trim(),
                    fontSize = fontSizeSp.sp,
                    lineHeight = lineHeightSp.sp,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

/**
 * Header BAB bergaya dokumen resmi (mis. BAB III / FLEKSIBILITAS KERJA)
 * dengan pintasan Tambah Pasal, Edit BAB, dan Hapus BAB untuk pengelola.
 */
@Composable
internal fun KesepakatanBabBanner(
    bab: KesepakatanBab?,
    clauseCount: Int,
    canManage: Boolean,
    isDark: Boolean,
    isEn: Boolean,
    onAddClauseInBab: () -> Unit,
    onEditBab: () -> Unit,
    onDeleteBab: () -> Unit
) {
    val label = bab?.numberLabel?.trim()?.uppercase(Locale.getDefault())
        ?.ifBlank { if (isEn) "CHAPTER" else "BAB" }
        ?: if (isEn) "GENERAL PROVISIONS" else "KETENTUAN UMUM"
    val title = bab?.title?.trim()?.uppercase(Locale.getDefault()).orEmpty()

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp)
            .testTag(if (bab != null) "header_kesepakatan_bab_${bab.id}" else "header_kesepakatan_bab_general"),
        shape = RoundedCornerShape(14.dp),
        color = if (isDark) Color(0xFF281D46) else Color(0xFFF3E8FF),
        border = BorderStroke(1.2.dp, if (isDark) Color(0xFF6D28D9) else Color(0xFFD8B4FE))
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = 0.8.sp,
                color = if (isDark) Color(0xFFDDD6FE) else Color(0xFF5B21B6),
                textAlign = TextAlign.Center
            )
            if (title.isNotBlank()) {
                Text(
                    text = title,
                    fontSize = 13.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isDark) Color.White else Color(0xFF3B0764),
                    textAlign = TextAlign.Center
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (isEn) "$clauseCount Article(s)" else "$clauseCount Pasal",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = if (isDark) Color(0xFFC4B5FD) else HierLavenderDeep
                )

                if (canManage) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        TextButton(
                            onClick = onAddClauseInBab,
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag(
                                    if (bab != null) "btn_add_clause_in_bab_${bab.id}"
                                    else "btn_add_clause_in_bab_general"
                                )
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = if (isDark) Color(0xFFE9D5FF) else HierLavenderDeep,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = if (isEn) "Article" else "Pasal",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFFE9D5FF) else HierLavenderDeep
                            )
                        }
                        if (bab != null) {
                            IconButton(
                                onClick = onEditBab,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_edit_bab_${bab.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = if (isEn) "Edit Chapter" else "Edit BAB",
                                    tint = if (isDark) Color(0xFFD8B4FE) else HierLavenderMid,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            IconButton(
                                onClick = onDeleteBab,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_delete_bab_${bab.id}")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Delete,
                                    contentDescription = if (isEn) "Delete Chapter" else "Hapus BAB",
                                    tint = Color(0xFFDC2626),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dialog Tambah / Edit BAB di dalam kategori Kesepakatan Bersama.
 */
@Composable
internal fun KesepakatanBabEditorDialog(
    category: KesepakatanCategory,
    existing: KesepakatanBab?,
    isEn: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (numberLabel: String, title: String) -> Unit
) {
    val suggestedLabel = remember(category.babs, existing, isEn) {
        existing?.numberLabel ?: KesepakatanBersamaHelper.nextSuggestedBabLabel(category.babs, isEn)
    }
    var numberLabel by remember(existing, suggestedLabel) { mutableStateOf(suggestedLabel) }
    var title by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .testTag("dialog_kesepakatan_bab_editor"),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                PopupGradientHeader(
                    title = if (existing == null) {
                        if (isEn) "Add New Chapter" else "Tambah BAB Baru"
                    } else {
                        if (isEn) "Edit ${existing.numberLabel}" else "Edit ${existing.numberLabel}"
                    },
                    subtitle = category.name,
                    icon = Icons.Default.FolderOpen,
                    palette = PopupHeaderPalettes.LavenderCare,
                    onDismiss = onDismiss,
                    showDragHandle = false
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    OutlinedTextField(
                        value = numberLabel,
                        onValueChange = { numberLabel = it },
                        label = { Text(if (isEn) "Chapter Number *" else "Nomor BAB *") },
                        placeholder = { Text(if (isEn) "e.g., CHAPTER III" else "Misal: BAB III") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_kesepakatan_bab_number")
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(if (isEn) "Chapter Title" else "Judul BAB") },
                        placeholder = { Text(if (isEn) "e.g., WORK FLEXIBILITY" else "Misal: FLEKSIBILITAS KERJA") },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_kesepakatan_bab_title")
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                        ) {
                            Text(if (isEn) "Cancel" else "Batal")
                        }
                        Button(
                            onClick = { onConfirm(numberLabel, title) },
                            enabled = numberLabel.trim().isNotBlank() || title.trim().isNotBlank(),
                            colors = ButtonDefaults.buttonColors(containerColor = HierLavenderMid),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.3f)
                                .height(48.dp)
                                .testTag("btn_save_kesepakatan_bab")
                        ) {
                            Text(
                                text = if (existing == null) {
                                    if (isEn) "Save Chapter" else "Simpan BAB"
                                } else {
                                    if (isEn) "Update" else "Perbarui"
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

/**
 * Dialog Tambah / Edit Pasal lengkap dengan:
 * - Pilihan BAB (opsional)
 * - Nomor Pasal & Judul
 * - Isi langsung / pengantar (opsional jika menggunakan poin ayat)
 * - Pembuat daftar Poin / Ayat (1), (2), (3)... (bisa tambah, urutkan naik/turun, & hapus)
 */
@Composable
internal fun KesepakatanClauseEditorWithPointsDialog(
    category: KesepakatanCategory,
    existing: KesepakatanClause?,
    defaultBabId: String = "",
    isEn: Boolean,
    onDismiss: () -> Unit,
    onConfirm: (
        babId: String,
        numberLabel: String,
        title: String,
        content: String,
        points: List<KesepakatanClausePoint>
    ) -> Unit
) {
    val suggestedNumber = remember(category.clauses, existing, isEn) {
        existing?.numberLabel ?: KesepakatanBersamaHelper.nextSuggestedClauseLabel(category.clauses, isEn)
    }
    val orderedBabs = remember(category.babs) { KesepakatanBersamaHelper.sortBabs(category.babs) }
    var selectedBabId by remember(existing, defaultBabId) {
        val candidate = existing?.babId ?: defaultBabId
        mutableStateOf(if (orderedBabs.any { it.id == candidate }) candidate else "")
    }
    var numberLabel by remember(existing, suggestedNumber) { mutableStateOf(suggestedNumber) }
    var title by remember(existing) { mutableStateOf(existing?.title.orEmpty()) }
    var content by remember(existing) { mutableStateOf(existing?.content.orEmpty()) }

    val pointRows = remember(existing) {
        mutableStateListOf<KesepakatanClausePoint>().apply {
            if (existing != null && existing.points.isNotEmpty()) {
                addAll(existing.points)
            }
        }
    }

    val hasValidContent = content.trim().isNotBlank() || pointRows.any { it.content.trim().isNotBlank() }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp)
                .heightIn(max = 720.dp)
                .testTag("dialog_kesepakatan_clause_editor"),
            shape = RoundedCornerShape(22.dp),
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 4.dp
        ) {
            Column(modifier = Modifier.fillMaxWidth()) {
                PopupGradientHeader(
                    title = if (existing == null) {
                        if (isEn) "Add Article" else "Tambah Pasal Baru"
                    } else {
                        if (isEn) "Edit ${existing.numberLabel}" else "Ubah ${existing.numberLabel}"
                    },
                    subtitle = category.name,
                    icon = Icons.Default.Description,
                    palette = PopupHeaderPalettes.LavenderCare,
                    onDismiss = onDismiss,
                    showDragHandle = false
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState())
                        .padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (existing != null) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = HierLavenderTintLight,
                            border = BorderStroke(0.8.dp, Color(0xFFD8B4FE))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(7.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.History,
                                    contentDescription = null,
                                    tint = HierLavenderDeep,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (isEn) {
                                        "Previous wording & points are permanently archived in revision history."
                                    } else {
                                        "Isi & poin pasal sebelumnya otomatis tersimpan permanen di riwayat perubahan."
                                    },
                                    fontSize = 11.5.sp,
                                    lineHeight = 16.sp,
                                    color = HierLavenderDeep
                                )
                            }
                        }
                    }

                    // Pilih BAB (hanya muncul jika kategori sudah punya BAB)
                    if (orderedBabs.isNotEmpty()) {
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            Text(
                                text = if (isEn) "Chapter (BAB)" else "Pilih BAB",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = HierLavenderDeep
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                BabChoiceChip(
                                    selected = selectedBabId.isBlank(),
                                    label = if (isEn) "No Chapter" else "Tanpa BAB",
                                    onClick = { selectedBabId = "" },
                                    testTag = "chip_select_bab_none"
                                )
                                orderedBabs.forEach { bab ->
                                    BabChoiceChip(
                                        selected = selectedBabId == bab.id,
                                        label = bab.numberLabel.ifBlank { bab.title },
                                        onClick = { selectedBabId = bab.id },
                                        testTag = "chip_select_bab_${bab.id}"
                                    )
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedTextField(
                            value = numberLabel,
                            onValueChange = { numberLabel = it },
                            label = { Text(if (isEn) "Article *" else "Nomor Pasal *") },
                            placeholder = { Text(if (isEn) "Article 10" else "Pasal 10") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(0.95f)
                                .testTag("input_kesepakatan_clause_number")
                        )
                        OutlinedTextField(
                            value = title,
                            onValueChange = { title = it },
                            label = { Text(if (isEn) "Title (Optional)" else "Judul (Opsional)") },
                            placeholder = { Text(if (isEn) "e.g., Hours" else "Misal: Fleksibilitas") },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.35f)
                                .testTag("input_kesepakatan_clause_title")
                        )
                    }

                    OutlinedTextField(
                        value = content,
                        onValueChange = { content = it },
                        label = {
                            Text(
                                if (pointRows.isEmpty()) {
                                    if (isEn) "Article Content (or add points below)" else "Isi Pasal (atau isi poin ayat di bawah)"
                                } else {
                                    if (isEn) "Opening Text (Optional)" else "Kalimat Pengantar (Opsional)"
                                }
                            )
                        },
                        placeholder = {
                            Text(
                                if (isEn) {
                                    "For a single-paragraph article (like Article 9), write here."
                                } else {
                                    "Untuk pasal 1 paragraf (seperti Pasal 9), tulis di sini. Kosongkan jika langsung poin (1), (2)..."
                                }
                            )
                        },
                        minLines = if (pointRows.isEmpty()) 3 else 2,
                        maxLines = 6,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_kesepakatan_clause_content")
                    )

                    HorizontalDivider(color = HierLavenderBorderLight)

                    // Bagian Poin / Ayat (1), (2), (3)...
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.FormatListNumbered,
                                contentDescription = null,
                                tint = HierLavenderMid,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isEn) {
                                    "Points / Verses (${pointRows.size})"
                                } else {
                                    "Poin / Ayat (${pointRows.size})"
                                },
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                val nextLabel = KesepakatanBersamaHelper.nextSuggestedPointLabel(pointRows)
                                pointRows.add(
                                    KesepakatanClausePoint(
                                        id = "pt_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(5)}",
                                        numberLabel = nextLabel,
                                        content = "",
                                        sortOrder = pointRows.size
                                    )
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, HierLavenderMid),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_kesepakatan_add_point")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Add,
                                contentDescription = null,
                                tint = HierLavenderMid,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isEn) "Add Point" else "Tambah Poin",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = HierLavenderMid
                            )
                        }
                    }

                    if (pointRows.isEmpty()) {
                        Text(
                            text = if (isEn) {
                                "Tap \"Add Point\" to create structured points (1), (2), (3)... You can include sub-points a., b., c. on new lines."
                            } else {
                                "Ketuk \"Tambah Poin\" untuk membuat ayat (1), (2), (3)... Sub-poin a., b., c. dapat ditulis dengan baris baru (Enter)."
                            },
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            lineHeight = 16.sp
                        )
                    } else {
                        pointRows.forEachIndexed { idx, pt ->
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("editor_kesepakatan_point_$idx"),
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f),
                                border = BorderStroke(0.8.dp, HierLavenderBorderLight)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = pt.numberLabel,
                                            onValueChange = { updated ->
                                                pointRows[idx] = pt.copy(numberLabel = updated)
                                            },
                                            label = { Text(if (isEn) "No." else "Poin") },
                                            singleLine = true,
                                            shape = RoundedCornerShape(10.dp),
                                            modifier = Modifier.width(76.dp)
                                        )
                                        Spacer(modifier = Modifier.weight(1f))
                                        if (idx > 0) {
                                            IconButton(
                                                onClick = {
                                                    val prev = pointRows[idx - 1]
                                                    pointRows[idx - 1] = pointRows[idx]
                                                    pointRows[idx] = prev
                                                },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ArrowUpward,
                                                    contentDescription = if (isEn) "Move Up" else "Naik",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        if (idx < pointRows.lastIndex) {
                                            IconButton(
                                                onClick = {
                                                    val next = pointRows[idx + 1]
                                                    pointRows[idx + 1] = pointRows[idx]
                                                    pointRows[idx] = next
                                                },
                                                modifier = Modifier.size(48.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Default.ArrowDownward,
                                                    contentDescription = if (isEn) "Move Down" else "Turun",
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                        IconButton(
                                            onClick = { pointRows.removeAt(idx) },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Delete,
                                                contentDescription = if (isEn) "Remove Point" else "Hapus Poin",
                                                tint = Color(0xFFDC2626),
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }

                                    OutlinedTextField(
                                        value = pt.content,
                                        onValueChange = { updated ->
                                            pointRows[idx] = pt.copy(content = updated)
                                        },
                                        label = {
                                            Text(
                                                if (isEn) "Point Content (sub-points a, b, c allowed)"
                                                else "Isi Poin / Ayat (bisa Enter untuk a., b., c.)"
                                            )
                                        },
                                        minLines = 2,
                                        maxLines = 6,
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("input_kesepakatan_point_content_$idx")
                                    )
                                }
                            }
                        }
                    }
                }

                HorizontalDivider(color = HierLavenderBorderLight)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = onDismiss,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                    ) {
                        Text(if (isEn) "Cancel" else "Batal")
                    }
                    Button(
                        onClick = {
                            onConfirm(
                                selectedBabId,
                                numberLabel,
                                title,
                                content,
                                pointRows.toList()
                            )
                        },
                        enabled = hasValidContent,
                        colors = ButtonDefaults.buttonColors(containerColor = HierLavenderMid),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1.4f)
                            .height(48.dp)
                            .testTag("btn_save_kesepakatan_clause")
                    ) {
                        Text(
                            text = if (existing == null) {
                                if (isEn) "Save Article" else "Simpan Pasal"
                            } else {
                                if (isEn) "Save Revision" else "Simpan Perubahan"
                            },
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
internal fun BabChoiceChip(
    selected: Boolean,
    label: String,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        modifier = Modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(999.dp))
            .clickable(onClick = onClick)
            .border(
                width = if (selected) 1.5.dp else 1.dp,
                color = if (selected) HierLavenderMid else HierLavenderBorderLight,
                shape = RoundedCornerShape(999.dp)
            )
            .testTag(testTag),
        shape = RoundedCornerShape(999.dp),
        color = if (selected) HierLavenderMid else MaterialTheme.colorScheme.surface
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        ) {
            Text(
                text = label,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}
