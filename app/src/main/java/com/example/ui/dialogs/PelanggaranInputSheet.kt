package com.example.ui.dialogs

import android.app.DatePickerDialog
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Warning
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
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.data.model.ChildStudent
import com.example.data.model.PedomanPelanggaranCatalog
import com.example.data.model.PedomanRiskCategory
import com.example.data.model.PelanggaranHelper
import com.example.data.model.PelanggaranRecord
import com.example.data.model.PelanggaranRuleSpec
import com.example.data.model.TandemWaliHelper
import com.example.ui.components.PopupGradientHeader
import com.example.ui.components.PopupHeaderPalettes
import com.example.util.DateUtils
import com.example.util.i18n.LocalAppStrings
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PelanggaranInputSheet(
    students: List<ChildStudent>,
    existingRecords: List<PelanggaranRecord>,
    initialStudent: ChildStudent? = null,
    recordToEdit: PelanggaranRecord? = null,
    preselectedRuleCode: String? = null,
    currentUsername: String? = null,
    currentWaliName: String = "",
    availableRules: List<PelanggaranRuleSpec> = PedomanPelanggaranCatalog.RULES,
    allRulesForLookup: List<PelanggaranRuleSpec> = availableRules,
    onDismiss: () -> Unit,
    onSave: (
        student: ChildStudent,
        ruleCode: String,
        title: String,
        chronology: String,
        location: String,
        witnesses: String,
        evidenceLocalUri: String,
        initialHandlingNote: String,
        followUpActions: String,
        incidentDate: Long,
        isConfidential: Boolean,
        escalateNow: Boolean,
        parentNotified: Boolean,
        existingRecord: PelanggaranRecord?
    ) -> Unit = { _, _, _, _, _, _, _, _, _, _, _, _, _, _ -> },
    onSaveWithCustomPoints: ((
        student: ChildStudent,
        ruleCode: String,
        title: String,
        chronology: String,
        location: String,
        witnesses: String,
        evidenceLocalUri: String,
        initialHandlingNote: String,
        followUpActions: String,
        incidentDate: Long,
        isConfidential: Boolean,
        escalateNow: Boolean,
        parentNotified: Boolean,
        existingRecord: PelanggaranRecord?,
        customPointsOverride: Int?
    ) -> Unit)? = null
) {
    val context = LocalContext.current
    val isEn = LocalAppStrings.current.isEnglish
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val effectiveAvailableRules = remember(availableRules) {
        availableRules.ifEmpty { PedomanPelanggaranCatalog.RULES }
    }
    val effectiveLookupRules = remember(allRulesForLookup, effectiveAvailableRules) {
        allRulesForLookup.ifEmpty { effectiveAvailableRules }
    }

    val hasIdentity = !currentUsername.isNullOrBlank() || currentWaliName.isNotBlank()
    val sortedStudents = remember(students, currentUsername, currentWaliName) {
        if (hasIdentity) {
            TandemWaliHelper.sortStudentsClaimedFirst(students, currentUsername, currentWaliName)
        } else {
            students
        }
    }
    var selectedStudent by remember(recordToEdit, initialStudent, sortedStudents) {
        mutableStateOf(
            when {
                recordToEdit != null -> sortedStudents.firstOrNull { PelanggaranHelper.matchesStudent(recordToEdit, it) }
                    ?: initialStudent
                    ?: sortedStudents.firstOrNull()
                initialStudent != null -> initialStudent
                else -> sortedStudents.firstOrNull()
            }
        )
    }
    var studentSearch by remember { mutableStateOf("") }
    var showStudentList by remember(recordToEdit, initialStudent) {
        mutableStateOf(recordToEdit == null && initialStudent == null)
    }

    val initialRule = remember(recordToEdit, preselectedRuleCode, effectiveLookupRules, effectiveAvailableRules) {
        val code = recordToEdit?.ruleCode ?: preselectedRuleCode
        if (!code.isNullOrBlank()) {
            effectiveLookupRules.firstOrNull { it.code.equals(code, ignoreCase = true) }
                ?: PedomanPelanggaranCatalog.findRule(code)
                ?: effectiveAvailableRules.first()
        } else {
            effectiveAvailableRules.first()
        }
    }
    var selectedRule by remember(initialRule) { mutableStateOf(initialRule) }
    var ruleCategoryFilter by remember(initialRule) { mutableStateOf<PedomanRiskCategory?>(initialRule.category) }
    var ruleSearch by remember { mutableStateOf("") }
    var customRewardPointsText by remember(recordToEdit, initialRule) {
        mutableStateOf((recordToEdit?.points?.takeIf { it > 0 } ?: initialRule.defaultPoints).toString())
    }

    var title by remember(recordToEdit, initialRule) {
        mutableStateOf(recordToEdit?.title ?: initialRule.description)
    }
    var chronology by remember(recordToEdit) { mutableStateOf(recordToEdit?.chronology.orEmpty()) }
    var location by remember(recordToEdit) {
        mutableStateOf(recordToEdit?.location?.ifBlank { PelanggaranHelper.LOCATIONS.first() } ?: PelanggaranHelper.LOCATIONS.first())
    }
    var witnesses by remember(recordToEdit) { mutableStateOf(recordToEdit?.witnesses.orEmpty()) }
    var initialHandlingNote by remember(recordToEdit, initialRule) {
        mutableStateOf(recordToEdit?.initialHandlingNote?.ifBlank { initialRule.initialHandling } ?: initialRule.initialHandling)
    }
    var followUpActions by remember(recordToEdit) { mutableStateOf(recordToEdit?.followUpActions.orEmpty()) }
    var incidentDate by remember(recordToEdit) {
        mutableLongStateOf(recordToEdit?.incidentDate?.takeIf { it > 0L } ?: System.currentTimeMillis())
    }
    var isConfidential by remember(recordToEdit, initialRule) {
        mutableStateOf(!initialRule.category.isReward && ((recordToEdit?.isConfidential == true) || (initialRule.isMandatorySensitive && initialRule.category == PedomanRiskCategory.BERAT)))
    }
    var escalateNow by remember(recordToEdit, initialRule) {
        mutableStateOf(!initialRule.category.isReward && ((recordToEdit?.escalatedToSatgasPusat == true) || initialRule.category == PedomanRiskCategory.BERAT))
    }
    var parentNotified by remember(recordToEdit) { mutableStateOf(recordToEdit?.parentNotified == true) }
    var evidenceUri by remember(recordToEdit) { mutableStateOf(recordToEdit?.evidenceLocalUri.orEmpty()) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            evidenceUri = uri.toString()
        }
    }

    val filteredStudents = remember(sortedStudents, studentSearch) {
        val q = studentSearch.trim()
        if (q.isBlank()) sortedStudents
        else sortedStudents.filter {
            it.name.contains(q, ignoreCase = true) ||
                it.classGrade.contains(q, ignoreCase = true) ||
                it.nis.contains(q, ignoreCase = true)
        }
    }

    val filteredRules = remember(effectiveAvailableRules, ruleCategoryFilter, ruleSearch) {
        val q = ruleSearch.trim()
        effectiveAvailableRules.filter { r ->
            (ruleCategoryFilter == null || r.category == ruleCategoryFilter) &&
                (q.isBlank() ||
                    r.code.contains(q, ignoreCase = true) ||
                    r.description.contains(q, ignoreCase = true) ||
                    r.initialHandling.contains(q, ignoreCase = true))
        }
    }

    val isRewardSelected = selectedRule.category.isReward
    val effectivePoints = if (isRewardSelected) {
        customRewardPointsText.trim().toIntOrNull()?.coerceIn(1, 100) ?: selectedRule.defaultPoints
    } else {
        selectedRule.defaultPoints
    }

    val studentStatsBefore = remember(selectedStudent, existingRecords, recordToEdit) {
        val st = selectedStudent ?: return@remember null
        val filtered = existingRecords.filter { recordToEdit == null || it.id != recordToEdit.id }
        PelanggaranHelper.computeStudentSummary(filtered, st)
    }
    val beforeGross = studentStatsBefore?.grossViolationPoints ?: 0
    val beforeReward = studentStatsBefore?.totalRewardPoints ?: 0
    val beforePoints = studentStatsBefore?.totalPoints ?: 0
    val beforeAppr = studentStatsBefore?.appreciationPoints ?: 0
    val projectedGross = if (isRewardSelected) beforeGross else beforeGross + effectivePoints
    val projectedReward = if (isRewardSelected) beforeReward + effectivePoints else beforeReward
    val projectedPoints = (projectedGross - projectedReward).coerceAtLeast(0)
    val projectedAppr = (projectedReward - projectedGross).coerceAtLeast(0)
    val projectedHasBerat = (studentStatsBefore?.hasBeratOrEscalated == true) ||
        (!isRewardSelected && (selectedRule.category == PedomanRiskCategory.BERAT || escalateNow))
    val projectedBand = PedomanPelanggaranCatalog.evaluateCumulativeStage(projectedPoints, projectedHasBerat)
    val mandatoryConfidential = !isRewardSelected && selectedRule.isMandatorySensitive && selectedRule.category == PedomanRiskCategory.BERAT
    val effectiveConfidential = !isRewardSelected && (isConfidential || mandatoryConfidential)

    fun selectRuleAndSyncFields(rule: PelanggaranRuleSpec) {
        val prevDesc = selectedRule.description
        val prevInit = selectedRule.initialHandling
        selectedRule = rule
        customRewardPointsText = rule.defaultPoints.toString()
        if (title.isBlank() || title == prevDesc) title = rule.description
        if (initialHandlingNote.isBlank() || initialHandlingNote == prevInit) {
            initialHandlingNote = rule.initialHandling
        }
        if (rule.category.isReward) {
            isConfidential = false
            escalateNow = false
        } else {
            if (rule.isMandatorySensitive && rule.category == PedomanRiskCategory.BERAT) {
                isConfidential = true
            }
            if (rule.category == PedomanRiskCategory.BERAT) {
                escalateNow = true
            }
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
                    .imePadding()
                    .testTag("pelanggaran_input_sheet")
            ) {
                PopupGradientHeader(
                    title = when {
                        recordToEdit != null && isRewardSelected -> if (isEn) "Edit Good Deed / Reward" else "Edit Catatan Kebaikan / Reward"
                        recordToEdit != null -> if (isEn) "Edit Violation Case" else "Edit Catatan Pelanggaran"
                        isRewardSelected -> if (isEn) "Log Good Deed / Reward" else "Catat Kebaikan & Pengurangan Poin"
                        else -> if (isEn) "Log Student Violation" else "Catat Pelanggaran & Pembinaan"
                    },
                    subtitle = if (isRewardSelected) {
                        if (isEn) "Reduces points (never negative) • Surplus becomes Appreciation" else "Kurangi poin (tidak minus) • Kelebihan jadi Poin Apresiasi"
                    } else if (isEn) {
                        "${effectiveAvailableRules.size}-Rule Pedoman Matrix • Auto SLA & Cumulative Points"
                    } else {
                        "Mengacu Pedoman ${effectiveAvailableRules.size} Pasal • Hitung Poin & SLA Otomatis"
                    },
                    icon = if (isRewardSelected) Icons.Default.Star else Icons.Default.Warning,
                    palette = if (isRewardSelected) PopupHeaderPalettes.TealOcean else PopupHeaderPalettes.CrimsonRed,
                    onDismiss = onDismiss,
                    closeContentDescription = if (isEn) "Close" else "Tutup",
                    closeTestTag = "btn_close_pelanggaran_input"
                )

                // Scrollable Form Body
                Column(
                    modifier = Modifier
                        .weight(1f, fill = false)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (recordToEdit == null) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (!isRewardSelected) Color(0xFFFEE2E2) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                border = BorderStroke(
                                    if (!isRewardSelected) 1.5.dp else 1.dp,
                                    if (!isRewardSelected) Color(0xFFDC2626) else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clickable {
                                        if (isRewardSelected) {
                                            val firstViolation = effectiveAvailableRules.firstOrNull { !it.category.isReward }
                                            if (firstViolation != null) {
                                                ruleCategoryFilter = firstViolation.category
                                                selectRuleAndSyncFields(firstViolation)
                                            }
                                        }
                                    }
                                    .testTag("btn_mode_pelanggaran")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = if (!isRewardSelected) Color(0xFFB91C1C) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isEn) "Violation (+Pts)" else "Pelanggaran (+Poin)",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (!isRewardSelected) Color(0xFFB91C1C) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (isRewardSelected) Color(0xFFCCFBF1) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                border = BorderStroke(
                                    if (isRewardSelected) 1.5.dp else 1.dp,
                                    if (isRewardSelected) Color(0xFF0D9488) else MaterialTheme.colorScheme.outlineVariant
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .clickable {
                                        if (!isRewardSelected) {
                                            val firstReward = effectiveAvailableRules.firstOrNull { it.category.isReward }
                                                ?: PedomanPelanggaranCatalog.DEFAULT_REWARD_RULES.first()
                                            ruleCategoryFilter = PedomanRiskCategory.REWARD
                                            selectRuleAndSyncFields(firstReward)
                                        }
                                    }
                                    .testTag("btn_mode_reward")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        Icons.Default.Star,
                                        contentDescription = null,
                                        tint = if (isRewardSelected) Color(0xFF0F766E) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = if (isEn) "Reward (-Pts)" else "Kebaikan (-Poin)",
                                        fontSize = 11.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isRewardSelected) Color(0xFF0F766E) else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }

                    // 1. Pilih Anak Asuh
                    Text(
                        text = if (isEn) "1. Student Subject" else "1. Anak Asuh Terkait",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    selectedStudent?.let { st ->
                        val summary = studentStatsBefore
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = recordToEdit == null) { showStudentList = !showStudentList }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(st.name, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                                    Text(
                                        text = "${st.classGrade.ifBlank { "-" }} • ${st.dormitory.ifBlank { "-" }}",
                                        fontSize = 11.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (summary != null) {
                                        Text(
                                            text = if (isEn) {
                                                "Current: ${summary.totalPoints} pts • Verbal ${summary.verbalWarningsCount.coerceAtMost(3)}/3"
                                            } else {
                                                "Poin saat ini: ${summary.totalPoints} poin • Teguran Lisan ${summary.verbalWarningsCount.coerceAtMost(3)}/3"
                                            },
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(summary.thresholdBand.accentHex)
                                        )
                                    }
                                }
                                if (recordToEdit == null) {
                                    Text(
                                        text = if (showStudentList) {
                                            if (isEn) "Hide" else "Tutup"
                                        } else {
                                            if (isEn) "Change" else "Ganti"
                                        },
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    if (showStudentList && recordToEdit == null) {
                        OutlinedTextField(
                            value = studentSearch,
                            onValueChange = { studentSearch = it },
                            placeholder = { Text(if (isEn) "Search student name or class..." else "Cari nama siswa / kelas...") },
                            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                            singleLine = true,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("input_pelanggaran_student_search")
                        )
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            filteredStudents.take(8).forEach { st ->
                                val stSum = PelanggaranHelper.computeStudentSummary(existingRecords, st)
                                val isSel = selectedStudent?.id == st.id
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isSel) Color(0xFFFEE2E2).copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, if (isSel) Color(0xFFDC2626) else MaterialTheme.colorScheme.outlineVariant),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedStudent = st
                                            showStudentList = false
                                        }
                                        .testTag("select_pelanggaran_student_${st.id}")
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(5.dp)
                                            ) {
                                                Text(
                                                    text = st.name,
                                                    fontSize = 13.sp,
                                                    fontWeight = FontWeight.Bold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.weight(1f, fill = false)
                                                )
                                                if (hasIdentity && TandemWaliHelper.isAssignedWali(st, currentUsername, currentWaliName)) {
                                                    Surface(
                                                        shape = RoundedCornerShape(4.dp),
                                                        color = Color(0xFFDCFCE7)
                                                    ) {
                                                        Text(
                                                            text = if (isEn) "Mine" else "Binaan Saya",
                                                            fontSize = 9.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFF15803D),
                                                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                "${st.classGrade.ifBlank { "-" }} • ${st.dormitory.ifBlank { "-" }}",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = Color(stSum.thresholdBand.bgHex)
                                        ) {
                                            Text(
                                                text = "${stSum.totalPoints} Poin",
                                                fontSize = 10.5.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Color(stSum.thresholdBand.accentHex),
                                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // 2. Proyeksi Akumulasi Poin Before -> After
                    val bandAccent = if (isRewardSelected && projectedPoints == 0 && !projectedHasBerat) {
                        Color(0xFF0D9488)
                    } else {
                        Color(projectedBand.accentHex)
                    }
                    val cardBg = if (isRewardSelected && projectedPoints == 0 && !projectedHasBerat) {
                        Color(0xFFCCFBF1)
                    } else {
                        Color(projectedBand.bgHex)
                    }
                    Card(
                        colors = CardDefaults.cardColors(containerColor = cardBg),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, bandAccent.copy(alpha = 0.4f))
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
                                Text(
                                    text = if (isRewardSelected) {
                                        if (isEn) "Projected Score & Appreciation" else "Proyeksi Poin & Apresiasi"
                                    } else if (isEn) {
                                        "Projected Cumulative Score"
                                    } else {
                                        "Proyeksi Skor Akumulasi Anak"
                                    },
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = bandAccent
                                )
                                Text(
                                    text = if (isRewardSelected) {
                                        "$beforePoints → $projectedPoints Poin (-$effectivePoints)"
                                    } else {
                                        "$beforePoints → $projectedPoints Poin (+$effectivePoints)"
                                    },
                                    fontSize = 12.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = bandAccent
                                )
                            }
                            LinearProgressIndicator(
                                progress = { (projectedPoints / 100f).coerceIn(0f, 1f) },
                                color = bandAccent,
                                trackColor = Color.White.copy(alpha = 0.7f),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(7.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Text(
                                text = "${projectedBand.pointRangeLabel} • ${if (isEn) projectedBand.titleEn else projectedBand.titleId}",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF1E293B)
                            )
                            if (beforeAppr > 0 || projectedAppr > 0) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFF0D9488).copy(alpha = 0.14f),
                                    modifier = Modifier.testTag("projected_appreciation_badge")
                                ) {
                                    Text(
                                        text = if (isEn) {
                                            "★ Appreciation Points: $beforeAppr → $projectedAppr pts (surplus never goes negative)"
                                        } else {
                                            "★ Poin Apresiasi: $beforeAppr → $projectedAppr Poin (kelebihan tidak minus)"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F766E),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            if (isRewardSelected && (studentStatsBefore?.hasBeratOrEscalated == true)) {
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = Color(0xFFFEE2E2)
                                ) {
                                    Text(
                                        text = if (isEn) {
                                            "Severe violation record & Satgas emergency escalation remain preserved."
                                        } else {
                                            "Catatan pelanggaran Berat & penanganan darurat Satgas tetap terjaga (tidak terhapus)."
                                        },
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFFB91C1C),
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }

                    // 3. Pilih Pasal Pedoman
                    Text(
                        text = if (isRewardSelected) {
                            if (isEn) "2. Choose Good Deed / Reward Rule" else "2. Pilih Pasal Kebaikan / Reward"
                        } else if (isEn) {
                            "2. Rule Code (${effectiveAvailableRules.size}-Rule Pedoman)"
                        } else {
                            "2. Pilih Pasal Pelanggaran (${effectiveAvailableRules.size} Pasal)"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = ruleCategoryFilter == null,
                            onClick = { ruleCategoryFilter = null },
                            label = { Text(if (isEn) "All (${effectiveAvailableRules.size})" else "Semua (${effectiveAvailableRules.size})", fontSize = 11.5.sp) },
                            modifier = Modifier.testTag("filter_rule_all")
                        )
                        PedomanRiskCategory.entries.forEach { cat ->
                            val count = effectiveAvailableRules.count { it.category == cat }
                            FilterChip(
                                selected = ruleCategoryFilter == cat,
                                onClick = { ruleCategoryFilter = cat },
                                label = { Text("${if (isEn) cat.labelEn else cat.labelId} ($count)", fontSize = 11.5.sp) },
                                modifier = Modifier.testTag("filter_rule_${cat.code.lowercase()}")
                            )
                        }
                    }

                    OutlinedTextField(
                        value = ruleSearch,
                        onValueChange = { ruleSearch = it },
                        placeholder = { Text(if (isEn) "Search code (R-01, S-09, B-08, K-01) or keyword..." else "Cari kode (R-01, S-09, B-08, K-01) atau kata kunci...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_search_pelanggaran_rule")
                    )

                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 210.dp)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        filteredRules.forEach { rule ->
                            val isSel = selectedRule.code == rule.code
                            val catColor = Color(rule.category.accentHex)
                            Surface(
                                shape = RoundedCornerShape(10.dp),
                                color = if (isSel) Color(rule.category.bgHex) else MaterialTheme.colorScheme.surface,
                                border = BorderStroke(if (isSel) 1.5.dp else 1.dp, if (isSel) catColor else MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { selectRuleAndSyncFields(rule) }
                                    .testTag("rule_option_${rule.code}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(6.dp),
                                        color = catColor
                                    ) {
                                        Text(
                                            text = rule.code,
                                            fontSize = 10.5.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White,
                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                        )
                                    }
                                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                        Text(rule.description, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold, lineHeight = 15.sp)
                                        Text(
                                            text = if (rule.category.isReward) {
                                                "-${rule.defaultPoints} Poin • ${if (isEn) "Point Reduction & Appreciation" else "Pengurangan Poin & Apresiasi"}"
                                            } else {
                                                "+${rule.defaultPoints} Poin • ${if (isEn) rule.category.slaLabelEn else rule.category.slaLabelId}"
                                            },
                                            fontSize = 10.sp,
                                            color = catColor,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    if (isSel) {
                                        Icon(Icons.Default.CheckCircle, contentDescription = null, tint = catColor, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }

                    if (isRewardSelected) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFF0FDFA)),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, Color(0xFF99F6E4))
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = if (isEn) "Point Reduction Value (Default -${selectedRule.defaultPoints})" else "Besaran Pengurangan Poin (Default -${selectedRule.defaultPoints})",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0F766E)
                                )
                                OutlinedTextField(
                                    value = customRewardPointsText,
                                    onValueChange = { input ->
                                        val digits = input.filter { it.isDigit() }.take(3)
                                        customRewardPointsText = digits
                                    },
                                    label = { Text(if (isEn) "Points Reduced (1–100)" else "Poin Dikurangi (1–100)") },
                                    singleLine = true,
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    shape = RoundedCornerShape(10.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_reward_points_override")
                                )
                                Row(
                                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    listOf(1, 2, 3, 5, 10).forEach { preset ->
                                        FilterChip(
                                            selected = effectivePoints == preset,
                                            onClick = { customRewardPointsText = preset.toString() },
                                            label = { Text("-$preset Poin", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // 4. Detail Kejadian & Kronologi
                    Text(
                        text = if (isRewardSelected) {
                            if (isEn) "3. Good Deed / Completion Details" else "3. Detail Kebaikan / Penebusan"
                        } else if (isEn) {
                            "3. Incident Details & Chronology"
                        } else {
                            "3. Detail Kejadian & Kronologi"
                        },
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedTextField(
                        value = title,
                        onValueChange = { title = it },
                        label = { Text(if (isRewardSelected) (if (isEn) "Good Deed Summary" else "Ringkasan Kebaikan / Reward") else (if (isEn) "Case Summary / Title" else "Ringkasan Kasus")) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_pelanggaran_title")
                    )

                    // Date selector row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                val cal = Calendar.getInstance().apply { timeInMillis = incidentDate }
                                DatePickerDialog(
                                    context,
                                    { _, y, m, d ->
                                        val picked = Calendar.getInstance().apply {
                                            timeInMillis = incidentDate
                                            set(Calendar.YEAR, y)
                                            set(Calendar.MONTH, m)
                                            set(Calendar.DAY_OF_MONTH, d)
                                        }
                                        incidentDate = picked.timeInMillis
                                    },
                                    cal.get(Calendar.YEAR),
                                    cal.get(Calendar.MONTH),
                                    cal.get(Calendar.DAY_OF_MONTH)
                                ).show()
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_pelanggaran_date_picker")
                        ) {
                            Icon(Icons.Default.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = DateUtils.formatShortDate(incidentDate),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        FilterChip(
                            selected = DateUtils.isToday(incidentDate),
                            onClick = { incidentDate = System.currentTimeMillis() },
                            label = { Text(if (isEn) "Today" else "Hari Ini", fontSize = 11.5.sp) }
                        )
                    }

                    // Location chips
                    Text(
                        text = if (isEn) "Incident Location" else "Lokasi Kejadian",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        PelanggaranHelper.LOCATIONS.forEach { loc ->
                            FilterChip(
                                selected = location.equals(loc, ignoreCase = true),
                                onClick = { location = loc },
                                label = { Text(loc, fontSize = 11.sp) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = chronology,
                        onValueChange = { chronology = it },
                        label = {
                            Text(
                                if (isRewardSelected) {
                                    if (isEn) "Good Deed / Completion Description" else "Uraian Kebaikan / Pelaksanaan Hukuman"
                                } else if (isEn) {
                                    "Detailed Chronology"
                                } else {
                                    "Kronologi Lengkap Kejadian"
                                }
                            )
                        },
                        placeholder = {
                            Text(
                                if (isRewardSelected) {
                                    if (isEn) "Describe the positive behavior or completed task..." else "Tuliskan detail kebaikan, puasa sunnah, atau pelaksanaan pembinaan..."
                                } else if (isEn) {
                                    "Describe who, what, when, and context factually..."
                                } else {
                                    "Tuliskan fakta kejadian, pemicu, dan konteks secara objektif..."
                                }
                            )
                        },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("input_pelanggaran_chronology")
                    )

                    OutlinedTextField(
                        value = witnesses,
                        onValueChange = { witnesses = it },
                        label = { Text(if (isRewardSelected) (if (isEn) "Verifier / Witness (Optional)" else "Saksi / Verifikator (Opsional)") else (if (isEn) "Witnesses (Optional)" else "Saksi / Pihak Terlibat (Opsional)")) },
                        singleLine = true,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = initialHandlingNote,
                        onValueChange = { initialHandlingNote = it },
                        label = { Text(if (isRewardSelected) (if (isEn) "Appreciation / Verification Note" else "Catatan Apresiasi / Verifikasi") else (if (isEn) "Initial Handling / Positive Discipline" else "Penanganan Awal / Pembinaan Positif")) },
                        minLines = 2,
                        maxLines = 4,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (!isRewardSelected) {
                        OutlinedTextField(
                            value = followUpActions,
                            onValueChange = { followUpActions = it },
                            label = { Text(if (isEn) "Sanction / Follow-Up Plan (Optional)" else "Tindak Lanjut / Sanksi Edukatif (Opsional)") },
                            minLines = 2,
                            maxLines = 3,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Evidence Photo (Zero-Permission Photo Picker)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("btn_pelanggaran_pick_photo")
                        ) {
                            Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (evidenceUri.isBlank()) {
                                    if (isEn) "Attach Evidence Photo" else "Lampirkan Foto Bukti"
                                } else {
                                    if (isEn) "Change Photo" else "Ganti Foto Bukti"
                                },
                                fontSize = 11.5.sp
                            )
                        }
                        if (evidenceUri.isNotBlank()) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Image(
                                    painter = rememberAsyncImagePainter(model = evidenceUri),
                                    contentDescription = if (isEn) "Evidence thumbnail" else "Foto bukti",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.matchParentSize()
                                )
                            }
                            IconButton(
                                onClick = { evidenceUri = "" },
                                modifier = Modifier.size(48.dp)
                            ) {
                                Icon(Icons.Default.Delete, contentDescription = if (isEn) "Remove photo" else "Hapus foto", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }

                    // Safeguard & Escalation Toggles
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (!isRewardSelected) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF7C3AED), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = if (isEn) "Confidential Case Mode" else "Mode Kasus Rahasia / Sensitif",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (mandatoryConfidential) {
                                                    if (isEn) "Mandatory lock for B-07..B-10 protection" else "Terkunci otomatis untuk perlindungan anak (B-07..B-10)"
                                                } else {
                                                    if (isEn) "Restrict details to reporter, caregiver & admin" else "Batasi detail hanya ke pelapor, wali pendamping & admin"
                                                },
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = effectiveConfidential,
                                        onCheckedChange = { if (!mandatoryConfidential) isConfidential = it },
                                        enabled = !mandatoryConfidential
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(modifier = Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically) {
                                        Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFDC2626), modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(
                                                text = if (isEn) "Escalate to Satgas Pusat" else "Eskalasi Wajib ke Satgas Pusat",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                            Text(
                                                text = if (isEn) "Auto-flagged for Berat or ≥ 80 pts" else "Aktif otomatis untuk kategori Berat atau ≥ 80 poin",
                                                fontSize = 10.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Switch(
                                        checked = escalateNow || selectedRule.category == PedomanRiskCategory.BERAT || projectedPoints >= 80,
                                        onCheckedChange = { escalateNow = it },
                                        enabled = selectedRule.category != PedomanRiskCategory.BERAT && projectedPoints < 80
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = if (isEn) "Parent / Guardian Notified" else "Orang Tua / Wali Sudah Dihubungi",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                Switch(checked = parentNotified, onCheckedChange = { parentNotified = it })
                            }
                        }
                    }
                }

                // Pinned Action Footer
                Surface(
                    tonalElevation = 4.dp,
                    shadowElevation = 6.dp,
                    color = MaterialTheme.colorScheme.surface
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(0.38f)
                                .heightIn(min = 48.dp)
                        ) {
                            Text(if (isEn) "Cancel" else "Batal", fontWeight = FontWeight.SemiBold)
                        }
                        Button(
                            onClick = {
                                val st = selectedStudent
                                if (st == null) {
                                    Toast.makeText(
                                        context,
                                        if (isEn) "Select a student first." else "Pilih anak asuh terlebih dahulu.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    return@Button
                                }
                                if (chronology.isBlank() && title.isBlank()) {
                                    Toast.makeText(
                                        context,
                                        if (isEn) "Enter chronology details." else "Isi kronologi kejadian terlebih dahulu.",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                    return@Button
                                }
                                val effectiveEscalate = !isRewardSelected && (escalateNow || selectedRule.category == PedomanRiskCategory.BERAT || projectedPoints >= 80)
                                val customPts = if (isRewardSelected) effectivePoints else null
                                if (onSaveWithCustomPoints != null) {
                                    onSaveWithCustomPoints(
                                        st,
                                        selectedRule.code,
                                        title,
                                        chronology.ifBlank { title },
                                        location,
                                        witnesses,
                                        evidenceUri,
                                        initialHandlingNote,
                                        if (isRewardSelected) "" else followUpActions,
                                        incidentDate,
                                        effectiveConfidential,
                                        effectiveEscalate,
                                        parentNotified,
                                        recordToEdit,
                                        customPts
                                    )
                                } else {
                                    onSave(
                                        st,
                                        selectedRule.code,
                                        title,
                                        chronology.ifBlank { title },
                                        location,
                                        witnesses,
                                        evidenceUri,
                                        initialHandlingNote,
                                        if (isRewardSelected) "" else followUpActions,
                                        incidentDate,
                                        effectiveConfidential,
                                        effectiveEscalate,
                                        parentNotified,
                                        recordToEdit
                                    )
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color(selectedRule.category.accentHex)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(0.62f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_save_pelanggaran")
                        ) {
                            Text(
                                text = when {
                                    recordToEdit != null && isRewardSelected -> if (isEn) "Update Reward" else "Perbarui Kebaikan"
                                    recordToEdit != null -> if (isEn) "Update Case" else "Perbarui Kasus"
                                    isRewardSelected -> if (isEn) "Save Reward (-$effectivePoints pts)" else "Simpan Kebaikan (-$effectivePoints Poin)"
                                    else -> if (isEn) "Save (+$effectivePoints pts)" else "Simpan (+$effectivePoints Poin)"
                                },
                                fontWeight = FontWeight.ExtraBold
                            )
                        }
                    }
                }
            }
        }
    }
}
