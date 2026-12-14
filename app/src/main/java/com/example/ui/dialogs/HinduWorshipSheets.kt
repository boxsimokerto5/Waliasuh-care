package com.example.ui.dialogs

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.fillMaxSize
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Spa
import androidx.compose.material.icons.filled.VolunteerActivism
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.R
import com.example.data.model.ChildStudent
import com.example.data.model.HinduWorshipHelper
import com.example.data.model.HinduWorshipRecord
import com.example.data.model.StudentReligionHelper
import com.example.data.model.TandemWaliHelper
import com.example.ui.components.StudentAvatar
import com.example.util.i18n.LocalAppStrings

internal data class HinduActivityVisual(
    val accent: Color,
    val bgLight: Color,
    val bgDark: Color,
    val borderLight: Color,
    val icon: ImageVector
)

internal fun hinduActivityVisual(type: String): HinduActivityVisual {
    return when (HinduWorshipHelper.normalizeType(type)) {
        HinduWorshipRecord.TYPE_TRI_SANDHYA_PAGI -> HinduActivityVisual(
            accent = Color(0xFFD97706),
            bgLight = Color(0xFFFEF3C7),
            bgDark = Color(0xFF78350F).copy(alpha = 0.42f),
            borderLight = Color(0xFFFCD34D),
            icon = Icons.Default.WbSunny
        )
        HinduWorshipRecord.TYPE_TRI_SANDHYA_SIANG -> HinduActivityVisual(
            accent = Color(0xFFEA580C),
            bgLight = Color(0xFFFFEDD5),
            bgDark = Color(0xFF7C2D12).copy(alpha = 0.42f),
            borderLight = Color(0xFFFDBA74),
            icon = Icons.Default.SelfImprovement
        )
        HinduWorshipRecord.TYPE_TRI_SANDHYA_SORE -> HinduActivityVisual(
            accent = Color(0xFF9A3412),
            bgLight = Color(0xFFFEE2E2),
            bgDark = Color(0xFF7F1D1D).copy(alpha = 0.42f),
            borderLight = Color(0xFFFCA5A5),
            icon = Icons.Default.NightlightRound
        )
        HinduWorshipRecord.TYPE_SEMBAHYANG_PURA -> HinduActivityVisual(
            accent = Color(0xFF0F766E),
            bgLight = Color(0xFFCCFBF1),
            bgDark = Color(0xFF134E4A).copy(alpha = 0.45f),
            borderLight = Color(0xFF5EEAD4),
            icon = Icons.Default.AccountBalance
        )
        HinduWorshipRecord.TYPE_SLOKA_DHARMA -> HinduActivityVisual(
            accent = Color(0xFF7E22CE),
            bgLight = Color(0xFFF3E8FF),
            bgDark = Color(0xFF581C87).copy(alpha = 0.45f),
            borderLight = Color(0xFFD8B4FE),
            icon = Icons.AutoMirrored.Filled.MenuBook
        )
        HinduWorshipRecord.TYPE_SEVA_KEBAIKAN -> HinduActivityVisual(
            accent = Color(0xFF15803D),
            bgLight = Color(0xFFDCFCE7),
            bgDark = Color(0xFF14532D).copy(alpha = 0.45f),
            borderLight = Color(0xFF86EFAC),
            icon = Icons.Default.VolunteerActivism
        )
        else -> HinduActivityVisual(
            accent = Color(0xFF0369A1),
            bgLight = Color(0xFFE0F2FE),
            bgDark = Color(0xFF0C4A6E).copy(alpha = 0.45f),
            borderLight = Color(0xFF7DD3FC),
            icon = Icons.Default.EditNote
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClaimHinduStudentsSheet(
    students: List<ChildStudent>,
    canManageClaim: Boolean = false,
    currentUsername: String? = null,
    currentWaliName: String = "",
    onClaimStudents: (List<ChildStudent>, Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    var searchQuery by remember { mutableStateOf("") }
    var filterMode by remember { mutableStateOf("ALL") } // ALL | HINDU | BELUM
    val selectedIds = remember { mutableStateListOf<Long>() }
    var pendingClaimAction by remember { mutableStateOf<Pair<List<ChildStudent>, Boolean>?>(null) }

    val hasWaliIdentity = !currentUsername.isNullOrBlank() || currentWaliName.isNotBlank()
    val hinduCount = remember(students) { students.count { StudentReligionHelper.isHindu(it) } }
    val filtered = remember(students, searchQuery, filterMode, currentUsername, currentWaliName) {
        val q = searchQuery.trim().lowercase()
        students.filter { st ->
            val isHnd = StudentReligionHelper.isHindu(st)
            val matchSearch = q.isBlank() ||
                st.name.lowercase().contains(q) ||
                st.classGrade.lowercase().contains(q) ||
                st.dormitory.lowercase().contains(q)
            val matchFilter = when (filterMode) {
                "HINDU" -> isHnd
                "BELUM" -> !isHnd
                else -> true
            }
            matchSearch && matchFilter
        }.sortedWith(
            compareByDescending<ChildStudent> { StudentReligionHelper.isHindu(it) }
                .thenByDescending { hasWaliIdentity && TandemWaliHelper.isAssignedWali(it, currentUsername, currentWaliName) }
                .thenBy { it.name.lowercase() }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .testTag("sheet_claim_hindu"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
            ) {
                // Header Gradient Saffron/Amber/Maroon
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF9A3412), Color(0xFFB45309), Color(0xFFD97706))
                            )
                        )
                        .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.45f))
                        )
                    }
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
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(1.5.dp, Color(0xFFFDE68A), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_menu_hindu),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (canManageClaim) {
                                        if (isEn) "Claim Hindu Students" else "Klaim Anak Agama Hindu"
                                    } else {
                                        if (isEn) "Hindu Students List" else "Daftar Anak Agama Hindu"
                                    },
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (canManageClaim) {
                                        if (isEn) {
                                            "$hinduCount claimed • Auto-sync Parent Portal & skip Sholat"
                                        } else {
                                            "$hinduCount anak Hindu • Otomatis ke Portal Ortu & skip Sholat"
                                        }
                                    } else {
                                        if (isEn) {
                                            "$hinduCount Hindu student(s) • Managed by Admin"
                                        } else {
                                            "$hinduCount siswa Hindu • Ditetapkan oleh Admin Sekolah"
                                        }
                                    },
                                    fontSize = 10.5.sp,
                                    color = Color(0xFFFEF3C7),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = if (isEn) "Close" else "Tutup",
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (!canManageClaim) {
                        Card(
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDark) Color(0xFF78350F).copy(alpha = 0.4f) else Color(0xFFFEF3C7)
                            ),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 10.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = Color(0xFFB45309),
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = if (isEn) {
                                        "Hindu religion claim & removal can only be changed in the School Admin menu. Caregivers can view the student list and log daily Dharma activities."
                                    } else {
                                        "Penetapan & pelepasan status Agama Hindu hanya dapat diubah oleh Admin Sekolah. Wali Asuh tetap dapat melihat daftar & mencatat kegiatan harian Hindu."
                                    },
                                    fontSize = 11.sp,
                                    lineHeight = 15.sp,
                                    color = if (isDark) Color(0xFFFDE68A) else Color(0xFF78350F)
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = {
                            Text(if (isEn) "Search student, class, dorm..." else "Cari nama anak, kelas, asrama...", fontSize = 12.sp)
                        },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_search_claim_hindu")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = filterMode == "ALL",
                            onClick = { filterMode = "ALL" },
                            label = { Text(if (isEn) "All (${students.size})" else "Semua (${students.size})", fontSize = 11.sp) }
                        )
                        FilterChip(
                            selected = filterMode == "HINDU",
                            onClick = { filterMode = "HINDU" },
                            label = { Text("Hindu ($hinduCount)", fontSize = 11.sp) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFFEF3C7),
                                selectedLabelColor = Color(0xFF9A3412)
                            )
                        )
                        FilterChip(
                            selected = filterMode == "BELUM",
                            onClick = { filterMode = "BELUM" },
                            label = { Text(if (isEn) "Other (${students.size - hinduCount})" else "Lainnya (${students.size - hinduCount})", fontSize = 11.sp) }
                        )
                    }

                    if (canManageClaim && selectedIds.isNotEmpty()) {
                        val selectedStudents = students.filter { it.id in selectedIds }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { pendingClaimAction = selectedStudents to true },
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB45309)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_batch_claim_hindu")
                            ) {
                                Text(
                                    text = if (isEn) "Set Hindu (${selectedStudents.size})" else "Tetapkan Hindu (${selectedStudents.size})",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            OutlinedButton(
                                onClick = { pendingClaimAction = selectedStudents to false },
                                border = BorderStroke(1.dp, Color(0xFFDC2626)),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_batch_unclaim_hindu")
                            ) {
                                Text(
                                    text = if (isEn) "Remove (${selectedStudents.size})" else "Lepas Status (${selectedStudents.size})",
                                    fontSize = 11.5.sp,
                                    color = Color(0xFFDC2626),
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 200.dp, max = 380.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        items(filtered, key = { "claim_hnd_${it.id}" }) { student ->
                            val isHindu = StudentReligionHelper.isHindu(student)
                            val isChecked = student.id in selectedIds
                            val rowBg = when {
                                isHindu && isDark -> Color(0xFF78350F).copy(alpha = 0.35f)
                                isHindu -> Color(0xFFFEF3C7).copy(alpha = 0.7f)
                                else -> MaterialTheme.colorScheme.surface
                            }
                            val rowBorder = if (isHindu) Color(0xFFF59E0B) else MaterialTheme.colorScheme.outlineVariant
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .then(
                                        if (canManageClaim) {
                                            Modifier.clickable {
                                                if (isChecked) selectedIds.remove(student.id) else selectedIds.add(student.id)
                                            }
                                        } else {
                                            Modifier
                                        }
                                    )
                                    .testTag("row_claim_hindu_${student.id}"),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = rowBg),
                                border = BorderStroke(1.dp, rowBorder)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    if (canManageClaim) {
                                        Checkbox(
                                            checked = isChecked,
                                            onCheckedChange = { checked ->
                                                if (checked) {
                                                    if (student.id !in selectedIds) selectedIds.add(student.id)
                                                } else {
                                                    selectedIds.remove(student.id)
                                                }
                                            },
                                            colors = CheckboxDefaults.colors(checkedColor = Color(0xFFB45309)),
                                            modifier = Modifier.testTag("chk_claim_hindu_${student.id}")
                                        )
                                    }
                                    StudentAvatar(
                                        name = student.name,
                                        gender = student.gender,
                                        size = 32.dp,
                                        photoUrl = student.photoUrl,
                                        photoFallbackUrl = student.photoFallbackUrl
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = student.name,
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                        Text(
                                            text = "${student.classGrade.ifBlank { "-" }} • ${student.dormitory.ifBlank { "-" }}",
                                            fontSize = 10.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                    if (canManageClaim) {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isHindu) Color(0xFFB45309) else Color(0xFFE2E8F0),
                                            modifier = Modifier
                                                .heightIn(min = 38.dp)
                                                .clickable { pendingClaimAction = listOf(student) to !isHindu }
                                                .testTag("btn_toggle_hindu_${student.id}")
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Text(
                                                    text = if (isHindu) {
                                                        if (isEn) "Hindu ✓" else "Hindu ✓"
                                                    } else {
                                                        if (isEn) "+ Claim" else "+ Klaim"
                                                    },
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isHindu) Color.White else Color(0xFF334155),
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                                )
                                            }
                                        }
                                    } else {
                                        Surface(
                                            shape = RoundedCornerShape(8.dp),
                                            color = if (isHindu) Color(0xFFB45309) else Color(0xFFE2E8F0),
                                            modifier = Modifier.testTag("status_hindu_readonly_${student.id}")
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                if (isHindu) {
                                                    Icon(
                                                        imageVector = Icons.Default.Lock,
                                                        contentDescription = null,
                                                        tint = Color.White,
                                                        modifier = Modifier.size(11.dp)
                                                    )
                                                }
                                                Text(
                                                    text = if (isHindu) "Hindu" else if (isEn) "Regular" else "Reguler",
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = if (isHindu) Color.White else Color(0xFF475569)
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

    pendingClaimAction?.let { (targets, markAsHindu) ->
        val namesPreview = targets.take(4).joinToString(", ") { it.name } +
            if (targets.size > 4) {
                if (isEn) " (+${targets.size - 4} more)" else " (+${targets.size - 4} lainnya)"
            } else ""
        AlertDialog(
            onDismissRequest = { pendingClaimAction = null },
            modifier = Modifier.testTag("dialog_confirm_hindu_claim"),
            icon = {
                Icon(
                    imageVector = if (markAsHindu) Icons.Default.CheckCircle else Icons.Default.Warning,
                    contentDescription = null,
                    tint = if (markAsHindu) Color(0xFFB45309) else Color(0xFFDC2626),
                    modifier = Modifier.size(28.dp)
                )
            },
            title = {
                Text(
                    text = if (markAsHindu) {
                        if (isEn) "Confirm Hindu Status" else "Konfirmasi Klaim Agama Hindu"
                    } else {
                        if (isEn) "Remove Hindu Status?" else "Lepas Status Agama Hindu?"
                    },
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = if (isEn) {
                            "Target (${targets.size} student(s)): $namesPreview"
                        } else {
                            "Siswa terpilih (${targets.size} anak): $namesPreview"
                        },
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (markAsHindu) {
                            if (isEn) {
                                "• Student will appear in Hindu Dharma menu & reports.\n• Automatically excluded from Sholat & Mengaji lists (Fasting stays active).\n• Parent Portal automatically activates Hindu Dharma & Scriptures."
                            } else {
                                "• Siswa masuk daftar pembinaan & laporan Agama Hindu.\n• Otomatis dikecualikan dari absen Sholat & Mengaji (Puasa tetap ikut).\n• Portal Orang Tua otomatis menampilkan menu Agama Hindu & Pustaka Suci."
                            }
                        } else {
                            if (isEn) {
                                "Removing the Hindu status will return the student(s) to regular lists and disable the Hindu menu on their Parent Portal."
                            } else {
                                "Peringatan: Melepas status Hindu akan mengembalikan siswa ke daftar absen reguler dan menonaktifkan menu Agama Hindu di Portal Orang Tua."
                            }
                        },
                        fontSize = 12.sp,
                        lineHeight = 17.sp,
                        color = if (markAsHindu) MaterialTheme.colorScheme.onSurfaceVariant else Color(0xFFB91C1C)
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingClaimAction = null
                        onClaimStudents(targets, markAsHindu)
                        selectedIds.clear()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (markAsHindu) Color(0xFFB45309) else Color(0xFFDC2626)
                    ),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_confirm_hindu_action")
                ) {
                    Text(
                        text = if (markAsHindu) {
                            if (isEn) "Confirm Claim" else "Ya, Tetapkan Hindu"
                        } else {
                            if (isEn) "Yes, Remove" else "Ya, Lepas Klaim"
                        },
                        fontWeight = FontWeight.Bold
                    )
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { pendingClaimAction = null },
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_cancel_hindu_action")
                ) {
                    Text(if (isEn) "Cancel" else "Batal")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun InputHinduWorshipDialog(
    hinduStudents: List<ChildStudent>,
    initialTab: Int = 0,
    defaultActivityType: String = HinduWorshipRecord.TYPE_TRI_SANDHYA_PAGI,
    targetStudent: ChildStudent? = null,
    isSaving: Boolean = false,
    canManageClaim: Boolean = false,
    onOpenClaimHindu: () -> Unit,
    onOpenScripture: (() -> Unit)? = null,
    onSaveTaggedPhotos: (students: List<ChildStudent>, activityType: String, activityDate: Long, title: String, notes: String, imageUris: List<Uri>) -> Unit,
    onSaveBatch: (students: List<ChildStudent>, activityType: String, activityDate: Long, title: String, notes: String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val isEn = LocalAppStrings.current.isEnglish
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    var selectedType by remember(defaultActivityType) {
        mutableStateOf(HinduWorshipHelper.normalizeType(defaultActivityType))
    }
    val selectedStudentIds = remember(targetStudent, hinduStudents) {
        mutableStateListOf<Long>().apply {
            val initialStudent = targetStudent?.takeIf { StudentReligionHelper.isHindu(it) }
                ?: hinduStudents.firstOrNull()
            if (initialStudent != null) add(initialStudent.id)
        }
    }
    val batchSelectedIds = remember(hinduStudents) {
        mutableStateListOf<Long>().apply {
            if (targetStudent != null && StudentReligionHelper.isHindu(targetStudent)) {
                add(targetStudent.id)
            }
        }
    }
    var titleInput by remember(selectedType) {
        mutableStateOf(HinduWorshipHelper.activityLabel(selectedType, isEn))
    }
    var notesInput by remember { mutableStateOf("") }
    val selectedPhotoUris = remember { mutableStateListOf<Uri>() }
    var replaceAllOnNextPick by remember { mutableStateOf(false) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(
            maxItems = HinduWorshipHelper.MAX_PHOTOS_PER_ACTIVITY
        )
    ) { uris ->
        if (uris.isNotEmpty()) {
            val baseList = if (replaceAllOnNextPick) emptyList() else selectedPhotoUris.toList()
            val combined = (baseList + uris).distinct()
            val clipped = combined.size > HinduWorshipHelper.MAX_PHOTOS_PER_ACTIVITY
            selectedPhotoUris.clear()
            selectedPhotoUris.addAll(combined.take(HinduWorshipHelper.MAX_PHOTOS_PER_ACTIVITY))
            if (clipped) {
                Toast.makeText(
                    context,
                    if (isEn) "Maximum 2 photos per activity." else "Maksimal 2 foto per kegiatan.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
        replaceAllOnNextPick = false
    }

    val activeVisual = hinduActivityVisual(selectedType)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .testTag("sheet_input_hindu_worship"),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 580.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header Gradient
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF9A3412), Color(0xFFB45309), Color(0xFFD97706))
                            )
                        )
                        .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.45f))
                        )
                    }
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
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(1.5.dp, Color(0xFFFDE68A), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_menu_hindu),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isEn) "Log Hindu Daily Activity" else "Input Kegiatan Harian Hindu",
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isEn) {
                                        "Tri Sandhya, Temple, Sloka • Syncs to Parent Portal"
                                    } else {
                                        "Tri Sandhya, Pura & Sloka • Otomatis masuk Portal Ortu"
                                    },
                                    fontSize = 10.5.sp,
                                    color = Color(0xFFFEF3C7),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = if (isEn) "Close" else "Tutup",
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (hinduStudents.isEmpty()) {
                        Card(
                            shape = RoundedCornerShape(14.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = if (isDark) Color(0xFF78350F).copy(alpha = 0.4f) else Color(0xFFFEF3C7)
                            ),
                            border = BorderStroke(1.dp, Color(0xFFF59E0B))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (canManageClaim) {
                                        if (isEn) {
                                            "No students are marked Hindu yet. Claim Hindu students first."
                                        } else {
                                            "Belum ada siswa diklaim beragama Hindu. Silakan klaim terlebih dahulu."
                                        }
                                    } else {
                                        if (isEn) {
                                            "No students are marked Hindu yet. Please contact the School Admin to assign Hindu religion status."
                                        } else {
                                            "Belum ada siswa yang ditetapkan beragama Hindu. Silakan hubungi Admin Sekolah untuk menetapkan data agama siswa di Halaman Admin."
                                        }
                                    },
                                    fontSize = 12.sp,
                                    color = if (isDark) Color(0xFFFDE68A) else Color(0xFF78350F)
                                )
                                if (canManageClaim) {
                                    Button(
                                        onClick = onOpenClaimHindu,
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB45309)),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("btn_input_open_claim_hindu")
                                    ) {
                                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(if (isEn) "Claim Hindu Students" else "Klaim Anak Hindu", fontWeight = FontWeight.Bold)
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = onOpenClaimHindu,
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, Color(0xFFB45309)),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("btn_input_open_claim_hindu")
                                    ) {
                                        Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (isEn) "View Student List (Admin Only)" else "Lihat Daftar Siswa (Khusus Admin)",
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFFB45309)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        // Segmented Mode Toggle
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(if (isDark) Color(0xFF451A03).copy(alpha = 0.55f) else Color(0xFFFEF3C7))
                                .border(1.dp, if (isDark) Color(0xFFB45309) else Color(0xFFFCD34D), RoundedCornerShape(12.dp))
                                .padding(3.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            val singleSelected = selectedTab == 0
                            Button(
                                onClick = { selectedTab = 0 },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (singleSelected) Color(0xFFB45309) else Color.Transparent,
                                    contentColor = if (singleSelected) Color.White else if (isDark) Color(0xFFFDE68A) else Color(0xFF9A3412)
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                                shape = RoundedCornerShape(9.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 40.dp)
                                    .testTag("tab_hindu_input_single")
                            ) {
                                Text(
                                    text = if (isEn) "Tag + Photos" else "Tag Anak + Foto",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }

                            val batchSelected = selectedTab == 1
                            Button(
                                onClick = { selectedTab = 1 },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = if (batchSelected) Color(0xFF0F766E) else Color.Transparent,
                                    contentColor = if (batchSelected) Color.White else if (isDark) Color(0xFFFDE68A) else Color(0xFF9A3412)
                                ),
                                elevation = ButtonDefaults.buttonElevation(defaultElevation = 0.dp),
                                shape = RoundedCornerShape(9.dp),
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 40.dp)
                                    .testTag("tab_hindu_input_batch")
                            ) {
                                Text(
                                    text = if (isEn) "Quick Checklist" else "Checklist Cepat",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isEn) "Activity / Worship Type" else "Pilih Jenis Kegiatan Harian Hindu",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = activeVisual.accent
                            )
                            if (onOpenScripture != null) {
                                TextButton(
                                    onClick = onOpenScripture,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                    modifier = Modifier.heightIn(min = 36.dp)
                                ) {
                                    Icon(Icons.Default.Spa, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = if (isEn) "Read Mantra" else "Baca Mantra",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFFB45309)
                                    )
                                }
                            }
                        }

                        val activityRows = HinduWorshipHelper.ALL_TYPES.chunked(3)
                        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                            activityRows.forEach { rowTypes ->
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(5.dp)
                                ) {
                                    rowTypes.forEach { t ->
                                        val vis = hinduActivityVisual(t)
                                        val isPicked = selectedType == t
                                        val tileBg = when {
                                            isPicked -> vis.accent
                                            isDark -> vis.bgDark
                                            else -> vis.bgLight
                                        }
                                        val tileFg = if (isPicked) Color.White else if (isDark) Color.White else vis.accent
                                        Surface(
                                            shape = RoundedCornerShape(10.dp),
                                            color = tileBg,
                                            border = BorderStroke(
                                                if (isPicked) 1.5.dp else 1.dp,
                                                if (isPicked) vis.accent else vis.borderLight
                                            ),
                                            modifier = Modifier
                                                .weight(1f)
                                                .heightIn(min = 42.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .clickable {
                                                    selectedType = t
                                                    titleInput = HinduWorshipHelper.activityLabel(t, isEn)
                                                }
                                                .testTag("chip_hindu_type_$t")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 6.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.Center
                                            ) {
                                                Icon(
                                                    imageVector = vis.icon,
                                                    contentDescription = null,
                                                    tint = tileFg,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                                Text(
                                                    text = HinduWorshipHelper.activityShortLabel(t, isEn),
                                                    fontSize = 10.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = tileFg,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                            }
                                        }
                                    }
                                    repeat(3 - rowTypes.size) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                            }
                        }

                        if (selectedTab == 0) {
                            val allSingleSelected = hinduStudents.isNotEmpty() &&
                                hinduStudents.all { it.id in selectedStudentIds }
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isDark) Color(0xFF064E3B).copy(alpha = 0.25f) else Color(0xFFF0FDF4)
                                ),
                                border = BorderStroke(1.dp, if (isDark) Color(0xFF10B981).copy(alpha = 0.45f) else Color(0xFF86EFAC))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(7.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = if (isEn) {
                                                    "Tag Hindu Students (${selectedStudentIds.size}/${hinduStudents.size})"
                                                } else {
                                                    "Tandai Anak Asuh Hindu (${selectedStudentIds.size}/${hinduStudents.size})"
                                                },
                                                fontSize = 11.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDark) Color(0xFF6EE7B7) else Color(0xFF15803D)
                                            )
                                            Text(
                                                text = if (isEn) {
                                                    "Pick 1, several, or all • Syncs to tagged Parent Portals"
                                                } else {
                                                    "Bisa 1, beberapa, atau semua • Foto tampil di Portal Ortu terkait"
                                                },
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        TextButton(
                                            onClick = {
                                                if (allSingleSelected) {
                                                    selectedStudentIds.clear()
                                                } else {
                                                    selectedStudentIds.clear()
                                                    selectedStudentIds.addAll(hinduStudents.map { it.id })
                                                }
                                            },
                                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("btn_hindu_select_all_single")
                                        ) {
                                            Text(
                                                text = if (allSingleSelected) {
                                                    if (isEn) "Clear All" else "Batal Semua"
                                                } else {
                                                    if (isEn) "Select All" else "Pilih Semua"
                                                },
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDark) Color(0xFF6EE7B7) else Color(0xFF15803D)
                                            )
                                        }
                                    }

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(max = 148.dp)
                                            .verticalScroll(rememberScrollState())
                                    ) {
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            hinduStudents.forEach { st ->
                                                val isSt = st.id in selectedStudentIds
                                                FilterChip(
                                                    selected = isSt,
                                                    onClick = {
                                                        if (isSt) selectedStudentIds.remove(st.id) else selectedStudentIds.add(st.id)
                                                    },
                                                    leadingIcon = if (isSt) {
                                                        {
                                                            Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(14.dp))
                                                        }
                                                    } else null,
                                                    label = {
                                                        Text(
                                                            st.name,
                                                            fontSize = 11.sp,
                                                            fontWeight = if (isSt) FontWeight.Bold else FontWeight.Medium,
                                                            maxLines = 1,
                                                            overflow = TextOverflow.Ellipsis
                                                        )
                                                    },
                                                    colors = FilterChipDefaults.filterChipColors(
                                                        selectedContainerColor = Color(0xFF15803D),
                                                        selectedLabelColor = Color.White,
                                                        selectedLeadingIconColor = Color.White,
                                                        containerColor = MaterialTheme.colorScheme.surface
                                                    ),
                                                    modifier = Modifier.testTag("chip_hindu_student_${st.id}")
                                                )
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isEn) {
                                                "Activity Photos (${selectedPhotoUris.size}/2 • Kept 90d)"
                                            } else {
                                                "Foto Bukti Kegiatan (${selectedPhotoUris.size}/2 • 90 Hari)"
                                            },
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (isDark) Color(0xFF7DD3FC) else Color(0xFF0369A1)
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (isDark) Color(0xFF0C4A6E) else Color(0xFFE0F2FE)
                                        ) {
                                            Text(
                                                text = if (isEn) "Max 2 Photos" else "Maks 2 Foto",
                                                fontSize = 10.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isDark) Color(0xFFBAE6FD) else Color(0xFF0369A1),
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                    }

                                    if (selectedPhotoUris.isNotEmpty()) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            selectedPhotoUris.forEachIndexed { idx, uri ->
                                                Box(
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(106.dp)
                                                        .clip(RoundedCornerShape(10.dp))
                                                        .border(1.dp, Color(0xFFF59E0B), RoundedCornerShape(10.dp))
                                                ) {
                                                    Image(
                                                        painter = rememberAsyncImagePainter(uri),
                                                        contentDescription = if (isEn) "Selected photo ${idx + 1}" else "Foto terpilih ${idx + 1}",
                                                        contentScale = ContentScale.Crop,
                                                        modifier = Modifier.fillMaxSize()
                                                    )
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = Color.Black.copy(alpha = 0.65f),
                                                        modifier = Modifier
                                                            .align(Alignment.BottomStart)
                                                            .padding(5.dp)
                                                    ) {
                                                        Text(
                                                            text = if (isEn) "Photo ${idx + 1}" else "Foto ${idx + 1}",
                                                            fontSize = 9.5.sp,
                                                            color = Color.White,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                    IconButton(
                                                        onClick = {
                                                            if (idx in selectedPhotoUris.indices) {
                                                                selectedPhotoUris.removeAt(idx)
                                                            }
                                                        },
                                                        modifier = Modifier
                                                            .align(Alignment.TopEnd)
                                                            .size(48.dp)
                                                            .testTag("btn_remove_hindu_photo_$idx")
                                                    ) {
                                                        Box(
                                                            modifier = Modifier
                                                                .size(28.dp)
                                                                .clip(CircleShape)
                                                                .background(Color.Black.copy(alpha = 0.65f)),
                                                            contentAlignment = Alignment.Center
                                                        ) {
                                                            Icon(
                                                                Icons.Default.Close,
                                                                contentDescription = if (isEn) "Remove photo ${idx + 1}" else "Hapus foto ${idx + 1}",
                                                                tint = Color.White,
                                                                modifier = Modifier.size(16.dp)
                                                            )
                                                        }
                                                    }
                                                }
                                            }
                                            if (selectedPhotoUris.size == 1) {
                                                Surface(
                                                    onClick = {
                                                        replaceAllOnNextPick = false
                                                        photoPickerLauncher.launch(
                                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                        )
                                                    },
                                                    shape = RoundedCornerShape(10.dp),
                                                    color = if (isDark) Color(0xFF78350F).copy(alpha = 0.35f) else Color(0xFFFEF3C7),
                                                    border = BorderStroke(1.dp, Color(0xFFD97706)),
                                                    modifier = Modifier
                                                        .weight(1f)
                                                        .height(106.dp)
                                                        .testTag("btn_pick_hindu_photo")
                                                ) {
                                                    Column(
                                                        modifier = Modifier
                                                            .fillMaxSize()
                                                            .padding(8.dp),
                                                        verticalArrangement = Arrangement.Center,
                                                        horizontalAlignment = Alignment.CenterHorizontally
                                                    ) {
                                                        Icon(
                                                            Icons.Default.AddAPhoto,
                                                            contentDescription = null,
                                                            tint = if (isDark) Color(0xFFFDE68A) else Color(0xFFB45309),
                                                            modifier = Modifier.size(22.dp)
                                                        )
                                                        Spacer(modifier = Modifier.height(4.dp))
                                                        Text(
                                                            text = if (isEn) "Add Photo 2" else "+ Foto ke-2",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = if (isDark) Color(0xFFFDE68A) else Color(0xFFB45309)
                                                        )
                                                        Text(
                                                            text = if (isEn) "Optional" else "(Opsional)",
                                                            fontSize = 9.5.sp,
                                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }

                                    if (selectedPhotoUris.size != 1) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            OutlinedButton(
                                                onClick = {
                                                    replaceAllOnNextPick = selectedPhotoUris.size >= HinduWorshipHelper.MAX_PHOTOS_PER_ACTIVITY
                                                    photoPickerLauncher.launch(
                                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                                    )
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                border = BorderStroke(1.dp, Color(0xFFB45309)),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 48.dp)
                                                    .testTag("btn_pick_hindu_photo")
                                            ) {
                                                Icon(Icons.Default.AddAPhoto, contentDescription = null, tint = Color(0xFFB45309), modifier = Modifier.size(16.dp))
                                                Spacer(modifier = Modifier.width(6.dp))
                                                Text(
                                                    text = if (selectedPhotoUris.isEmpty()) {
                                                        if (isEn) "Pick 1–2 Photos (Optional)" else "Pilih 1–2 Foto Kegiatan (Opsional)"
                                                    } else {
                                                        if (isEn) "Replace Photos (2/2)" else "Ganti Foto (2/2 Terpilih)"
                                                    },
                                                    fontSize = 11.5.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    color = Color(0xFFB45309)
                                                )
                                            }
                                            if (selectedPhotoUris.isNotEmpty()) {
                                                OutlinedButton(
                                                    onClick = { selectedPhotoUris.clear() },
                                                    shape = RoundedCornerShape(10.dp),
                                                    border = BorderStroke(1.dp, Color(0xFFDC2626)),
                                                    modifier = Modifier
                                                        .heightIn(min = 48.dp)
                                                        .testTag("btn_clear_hindu_photos")
                                                ) {
                                                    Text(
                                                        text = if (isEn) "Clear" else "Kosongkan",
                                                        fontSize = 11.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFFDC2626)
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            // Batch checklist without photos
                            val allBatchSelected = hinduStudents.isNotEmpty() && hinduStudents.all { it.id in batchSelectedIds }
                            Card(
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isDark) Color(0xFF134E4A).copy(alpha = 0.25f) else Color(0xFFF0FDFA)
                                ),
                                border = BorderStroke(1.dp, Color(0xFF5EEAD4))
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 10.dp, vertical = 8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = if (isEn) "Checked: ${batchSelectedIds.size}/${hinduStudents.size}" else "Tercentang: ${batchSelectedIds.size}/${hinduStudents.size} Anak",
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = Color(0xFF0F766E)
                                        )
                                        TextButton(
                                            onClick = {
                                                if (allBatchSelected) {
                                                    batchSelectedIds.clear()
                                                } else {
                                                    batchSelectedIds.clear()
                                                    batchSelectedIds.addAll(hinduStudents.map { it.id })
                                                }
                                            },
                                            modifier = Modifier
                                                .heightIn(min = 48.dp)
                                                .testTag("btn_hindu_batch_select_all")
                                        ) {
                                            Text(
                                                text = if (allBatchSelected) {
                                                    if (isEn) "Uncheck All" else "Lepas Semua"
                                                } else {
                                                    if (isEn) "Check All" else "Pilih Semua"
                                                },
                                                fontSize = 11.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        hinduStudents.forEach { st ->
                                            val isPicked = st.id in batchSelectedIds
                                            Surface(
                                                onClick = {
                                                    if (isPicked) batchSelectedIds.remove(st.id) else batchSelectedIds.add(st.id)
                                                },
                                                shape = RoundedCornerShape(10.dp),
                                                color = if (isPicked) Color(0xFFCCFBF1) else MaterialTheme.colorScheme.surface,
                                                border = BorderStroke(1.dp, if (isPicked) Color(0xFF0F766E) else MaterialTheme.colorScheme.outlineVariant)
                                            ) {
                                                Row(
                                                    modifier = Modifier
                                                        .fillMaxWidth()
                                                        .padding(horizontal = 8.dp, vertical = 6.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Checkbox(
                                                        checked = isPicked,
                                                        onCheckedChange = { checked ->
                                                            if (checked) {
                                                                if (st.id !in batchSelectedIds) batchSelectedIds.add(st.id)
                                                            } else {
                                                                batchSelectedIds.remove(st.id)
                                                            }
                                                        },
                                                        colors = CheckboxDefaults.colors(checkedColor = Color(0xFF0F766E))
                                                    )
                                                    Spacer(modifier = Modifier.width(6.dp))
                                                    Column(modifier = Modifier.weight(1f)) {
                                                        Text(st.name, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                                                        Text("${st.classGrade} • ${st.dormitory}", fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                    }
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        OutlinedTextField(
                            value = titleInput,
                            onValueChange = { titleInput = it },
                            label = { Text(if (isEn) "Activity Title" else "Judul / Keterangan Singkat", fontSize = 12.sp) },
                            placeholder = {
                                Text(
                                    text = when (selectedType) {
                                        HinduWorshipRecord.TYPE_SLOKA_DHARMA -> if (isEn) "e.g. BG 2.47 / Sarasamuccaya 73" else "misal: Hafalan BG 2.47 / Tri Kaya Parisudha"
                                        HinduWorshipRecord.TYPE_SEMBAHYANG_PURA -> if (isEn) "e.g. Purnama Prayer at Padmasana" else "misal: Sembahyang Purnama di Padmasana"
                                        else -> HinduWorshipHelper.activityLabel(selectedType, isEn)
                                    },
                                    fontSize = 11.5.sp
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = activeVisual.accent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_hindu_title")
                        )

                        OutlinedTextField(
                            value = notesInput,
                            onValueChange = { notesInput = it },
                            label = { Text(if (isEn) "Notes / Caregiver Remarks (Optional)" else "Catatan Pembina / Detail Kegiatan (Opsional)", fontSize = 12.sp) },
                            minLines = 2,
                            maxLines = 4,
                            shape = RoundedCornerShape(10.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = activeVisual.accent
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_hindu_notes")
                        )

                        Button(
                            onClick = {
                                val now = System.currentTimeMillis()
                                val resolvedTitle = titleInput.trim().ifBlank {
                                    HinduWorshipHelper.activityLabel(selectedType, isEn)
                                }
                                if (selectedTab == 0) {
                                    val picked = hinduStudents.filter { it.id in selectedStudentIds }
                                    if (picked.isEmpty()) {
                                        Toast.makeText(
                                            context,
                                            if (isEn) "Select at least 1 Hindu student." else "Pilih minimal 1 anak asuh Hindu.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        return@Button
                                    }
                                    onSaveTaggedPhotos(
                                        picked,
                                        selectedType,
                                        now,
                                        resolvedTitle,
                                        notesInput.trim(),
                                        selectedPhotoUris.toList()
                                    )
                                } else {
                                    val picked = hinduStudents.filter { it.id in batchSelectedIds }
                                    if (picked.isEmpty()) {
                                        Toast.makeText(
                                            context,
                                            if (isEn) "Check at least 1 student." else "Centang minimal 1 anak asuh Hindu.",
                                            Toast.LENGTH_SHORT
                                        ).show()
                                        return@Button
                                    }
                                    onSaveBatch(
                                        picked,
                                        selectedType,
                                        now,
                                        resolvedTitle,
                                        notesInput.trim()
                                    )
                                }
                            },
                            enabled = !isSaving,
                            colors = ButtonDefaults.buttonColors(containerColor = activeVisual.accent),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 50.dp)
                                .testTag("btn_save_hindu_worship")
                        ) {
                            if (isSaving) {
                                CircularProgressIndicator(color = Color.White, strokeWidth = 2.dp, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(if (isEn) "Saving..." else "Menyimpan...", fontWeight = FontWeight.Bold)
                            } else {
                                Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = if (selectedTab == 0) {
                                        val count = selectedStudentIds.size
                                        if (isEn) "Save & Sync ($count Student(s))" else "Simpan & Kirim ke Portal ($count Anak)"
                                    } else {
                                        val count = batchSelectedIds.size
                                        if (isEn) "Save Checklist ($count Student(s))" else "Simpan Checklist ($count Anak)"
                                    },
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
