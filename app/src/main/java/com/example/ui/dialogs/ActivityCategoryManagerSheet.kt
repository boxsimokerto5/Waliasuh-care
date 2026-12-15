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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Lock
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
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import com.example.data.model.ActivityCategory
import com.example.data.model.ActivityTargetScope
import com.example.ui.components.PopupGradientHeader
import com.example.ui.components.PopupHeaderPalettes
import com.example.util.i18n.LocalAppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityCategoryManagerSheet(
    categories: List<ActivityCategory>,
    canManageCategories: Boolean,
    onSaveCategory: (
        existing: ActivityCategory?,
        name: String,
        description: String,
        targetScope: ActivityTargetScope,
        accentHex: String,
        isActive: Boolean
    ) -> Unit,
    onToggleActive: (ActivityCategory, Boolean) -> Unit,
    onDeleteCategory: (ActivityCategory) -> Unit,
    onDismiss: () -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val visibleCategories = remember(categories) {
        categories.filter { !it.isDeleted }.sortedBy { it.sortOrder }
    }

    var editorDialogState by remember { mutableStateOf<Pair<Boolean, ActivityCategory?>>(false to null) }
    var pendingDeleteCategory by remember { mutableStateOf<ActivityCategory?>(null) }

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
                    .testTag("sheet_activity_category_manager")
            ) {
                PopupGradientHeader(
                    title = if (isEn) "Activity Categories" else "Kategori Kegiatan Sekolah",
                    subtitle = if (canManageCategories) {
                        if (isEn) "Managed by School Admin & Main Admin" else "Dikelola Admin Sekolah & Admin Utama"
                    } else {
                        if (isEn) "View Only (Admin Access Required)" else "Mode Baca (Khusus Admin Sekolah & Admin Utama)"
                    },
                    icon = Icons.Default.Category,
                    palette = PopupHeaderPalettes.IndigoNavy,
                    onDismiss = onDismiss,
                    closeTestTag = "btn_close_activity_categories"
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    if (!canManageCategories) {
                        item(key = "cat_role_gate_banner") {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("banner_activity_category_locked"),
                                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                                border = BorderStroke(1.dp, Color(0xFFFDE68A))
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFFB45309))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = if (isEn) "Admin Permission Required" else "Hak Akses Khusus Admin",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color(0xFF92400E)
                                        )
                                        Text(
                                            text = if (isEn) {
                                                "Only School Admin or Main Admin can add, edit, or delete activity categories."
                                            } else {
                                                "Hanya Admin Sekolah dan Admin Utama yang dapat menambah, mengubah, atau menghapus kategori kegiatan."
                                            },
                                            fontSize = 11.5.sp,
                                            color = Color(0xFF78350F)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        item(key = "cat_add_button") {
                            Button(
                                onClick = { editorDialogState = true to null },
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4338CA)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_add_activity_category")
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (isEn) "Add Activity Category" else "Tambah Kategori Kegiatan",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    items(visibleCategories, key = { "cat_item_${it.id}_${it.name}" }) { cat ->
                        val accent = parseHexColorSafe(cat.accentHex, Color(0xFF0F766E))
                        val scopeLbl = ActivityTargetScope.fromCode(cat.targetScope).label(isEn)
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("card_activity_category_${cat.id}"),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (cat.isActive) MaterialTheme.colorScheme.surface else MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            border = BorderStroke(1.dp, if (cat.isActive) accent.copy(alpha = 0.35f) else MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(accent)
                                )
                                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                    Text(
                                        text = cat.name,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (cat.description.isNotBlank()) {
                                        Text(
                                            text = cat.description,
                                            fontSize = 11.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 2,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = accent.copy(alpha = 0.12f)
                                        ) {
                                            Text(
                                                text = scopeLbl,
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = accent,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (!cat.isActive) {
                                            Surface(
                                                shape = RoundedCornerShape(6.dp),
                                                color = Color(0xFFF1F5F9)
                                            ) {
                                                Text(
                                                    text = if (isEn) "Inactive" else "Nonaktif",
                                                    fontSize = 10.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFF64748B),
                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                if (canManageCategories) {
                                    Switch(
                                        checked = cat.isActive,
                                        onCheckedChange = { checked -> onToggleActive(cat, checked) },
                                        modifier = Modifier.testTag("switch_cat_active_${cat.id}")
                                    )
                                    IconButton(
                                        onClick = { editorDialogState = true to cat },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.Default.Edit, contentDescription = if (isEn) "Edit" else "Ubah")
                                    }
                                    IconButton(
                                        onClick = { pendingDeleteCategory = cat },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DeleteOutline,
                                            contentDescription = if (isEn) "Delete" else "Hapus",
                                            tint = Color(0xFFDC2626)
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

    if (editorDialogState.first && canManageCategories) {
        val editing = editorDialogState.second
        var nameInput by remember(editing) { mutableStateOf(editing?.name.orEmpty()) }
        var descInput by remember(editing) { mutableStateOf(editing?.description.orEmpty()) }
        var scopeInput by remember(editing) {
            mutableStateOf(ActivityTargetScope.fromCode(editing?.targetScope))
        }
        var accentInput by remember(editing) {
            mutableStateOf(editing?.accentHex?.takeIf { it.isNotBlank() } ?: ActivityAttendanceHelper.ACCENT_PALETTE.first())
        }
        var isActiveInput by remember(editing) { mutableStateOf(editing?.isActive ?: true) }

        AlertDialog(
            onDismissRequest = { editorDialogState = false to null },
            title = {
                Text(
                    if (editing != null) {
                        if (isEn) "Edit Activity Category" else "Ubah Kategori Kegiatan"
                    } else {
                        if (isEn) "New Activity Category" else "Tambah Kategori Kegiatan"
                    }
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = nameInput,
                        onValueChange = { nameInput = it },
                        label = { Text(if (isEn) "Category Name" else "Nama Kegiatan") },
                        placeholder = { Text(if (isEn) "e.g., Pramuka Wajib" else "Misal: Pramuka Wajib") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_cat_name")
                    )
                    OutlinedTextField(
                        value = descInput,
                        onValueChange = { descInput = it },
                        label = { Text(if (isEn) "Description (Optional)" else "Deskripsi Singkat") },
                        maxLines = 2,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = if (isEn) "Target Participants" else "Sasaran Peserta",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ActivityTargetScope.entries.forEach { sc ->
                            FilterChip(
                                selected = scopeInput == sc,
                                onClick = { scopeInput = sc },
                                label = { Text(sc.label(isEn), fontSize = 11.sp) }
                            )
                        }
                    }
                    Text(
                        text = if (isEn) "Accent Color" else "Warna Penanda",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ActivityAttendanceHelper.ACCENT_PALETTE.forEach { hex ->
                            val c = parseHexColorSafe(hex, Color(0xFF0F766E))
                            val chosen = accentInput.equals(hex, ignoreCase = true)
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(CircleShape)
                                    .background(c)
                                    .border(
                                        width = if (chosen) 3.dp else 1.dp,
                                        color = if (chosen) MaterialTheme.colorScheme.onSurface else Color.White,
                                        shape = CircleShape
                                    )
                                    .clickable { accentInput = hex }
                            )
                        }
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onSaveCategory(editing, nameInput, descInput, scopeInput, accentInput, isActiveInput)
                        editorDialogState = false to null
                    },
                    enabled = nameInput.trim().isNotBlank(),
                    modifier = Modifier.testTag("btn_confirm_save_cat")
                ) {
                    Text(if (isEn) "Save" else "Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { editorDialogState = false to null }) {
                    Text(if (isEn) "Cancel" else "Batal")
                }
            }
        )
    }

    pendingDeleteCategory?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteCategory = null },
            title = { Text(if (isEn) "Delete Category?" else "Hapus Kategori?") },
            text = {
                Text(
                    if (isEn) {
                        "Delete \"${target.name}\"? Existing historical attendance logs remain intact."
                    } else {
                        "Hapus kategori \"${target.name}\"? Riwayat presensi lama tetap tersimpan di rekap."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCategory(target)
                        pendingDeleteCategory = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text(if (isEn) "Delete" else "Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteCategory = null }) {
                    Text(if (isEn) "Cancel" else "Batal")
                }
            }
        )
    }
}

private fun parseHexColorSafe(hex: String, fallback: Color): Color {
    return try {
        Color(android.graphics.Color.parseColor(hex.trim()))
    } catch (_: Exception) {
        fallback
    }
}
