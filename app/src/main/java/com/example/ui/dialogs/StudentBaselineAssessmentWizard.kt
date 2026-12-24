package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AssignmentInd
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChildStudent
import com.example.data.model.StudentBaselineAssessment
import com.example.data.model.StudentBaselineAssessmentHelper
import com.example.util.i18n.LocalAppStrings

private val TealPrimary = Color(0xFF0F766E)
private val TealDark = Color(0xFF115E59)
private val TealSoft = Color(0xFFF0FDFA)
private val AmberAccent = Color(0xFFD97706)
private val AmberSoft = Color(0xFFFEF3C7)
private val GreenDone = Color(0xFF059669)
private val PurpleLock = Color(0xFF6D28D9)
private val PurpleSoft = Color(0xFFF5F3FF)

private val LocalBaselineEditable = compositionLocalOf { true }

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudentBaselineAssessmentWizard(
    student: ChildStudent?,
    existingAssessment: StudentBaselineAssessment?,
    parentDisplayName: String,
    isUnlocked: Boolean = existingAssessment?.isUnlockedForParent == true,
    onSaveAssessment: (StudentBaselineAssessment, (Boolean, String) -> Unit) -> Unit,
    onSavedFeedback: (String) -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    val isFemale = remember(student) { StudentBaselineAssessmentHelper.isFemale(student) }

    if (student == null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (isEn) "Student profile not linked yet." else "Data siswa belum terhubung.",
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        return
    }

    var draft by remember(student.id, existingAssessment?.updatedAt) {
        mutableStateOf(
            StudentBaselineAssessmentHelper.prefillFromStudent(
                student = student,
                existing = existingAssessment,
                filledByName = parentDisplayName
            )
        )
    }
    var stepIndex by rememberSaveable(student.id) { mutableIntStateOf(0) }
    var isSaving by remember { mutableStateOf(false) }

    val scrollState = rememberScrollState()
    LaunchedEffect(stepIndex) {
        scrollState.scrollTo(0)
    }

    val sections = StudentBaselineAssessmentHelper.SECTION_KEYS
    val currentKey = sections.getOrElse(stepIndex) { "A" }
    val completion = remember(draft, isFemale) {
        StudentBaselineAssessmentHelper.computeCompletion(draft, isFemale)
    }
    val isSubmitted = draft.status.equals(StudentBaselineAssessmentHelper.STATUS_SUBMITTED, true)
    val canSubmit = StudentBaselineAssessmentHelper.isConsentComplete(draft)
    val canEdit = isUnlocked

    CompositionLocalProvider(LocalBaselineEditable provides canEdit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .testTag("parent_baseline_wizard_root")
    ) {
        // Compact Sticky Progress Header (saves huge vertical space for form)
        Surface(
            color = MaterialTheme.colorScheme.surface,
            tonalElevation = 1.dp,
            shadowElevation = 2.dp,
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp, bottom = 4.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isSubmitted) Color(0xFFECFDF5) else AmberSoft
                    ) {
                        Text(
                            text = if (isSubmitted) {
                                if (isEn) "Sent" else "Terkirim"
                            } else {
                                if (isEn) "Draft" else "Draf"
                            },
                            color = if (isSubmitted) GreenDone else Color(0xFF92400E),
                            fontSize = 10.5.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = "${completion.percent}% • ${completion.filledCount}/${completion.totalCount} " +
                            (if (isEn) "items" else "butir"),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    if (canEdit) {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = TealSoft,
                            border = BorderStroke(1.dp, TealPrimary.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(999.dp))
                                .clickable(enabled = !isSaving) {
                                    isSaving = true
                                    val toSave = draft.copy(
                                        status = if (isSubmitted) StudentBaselineAssessmentHelper.STATUS_SUBMITTED
                                        else StudentBaselineAssessmentHelper.STATUS_DRAFT
                                    )
                                    onSaveAssessment(toSave) { ok, msg ->
                                        isSaving = false
                                        if (ok) draft = toSave
                                        onSavedFeedback(msg)
                                    }
                                }
                                .testTag("baseline_save_draft_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Save,
                                    contentDescription = if (isEn) "Save Draft" else "Simpan Draf",
                                    tint = TealPrimary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isEn) "Save" else "Simpan",
                                    color = TealDark,
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = Color(0xFFF1F5F9),
                            border = BorderStroke(1.dp, Color(0xFFCBD5E1))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = Color(0xFF475569),
                                    modifier = Modifier.size(13.dp)
                                )
                                Text(
                                    text = if (isEn) "Locked" else "Terkunci",
                                    color = Color(0xFF475569),
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }
                }

                LinearProgressIndicator(
                    progress = { completion.percent / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = TealPrimary,
                    trackColor = TealSoft
                )

                // Slim Step Chips A..H
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    sections.forEachIndexed { idx, key ->
                        val isSelected = idx == stepIndex
                        val isDone = key in completion.completedSections
                        val isPriority = key in StudentBaselineAssessmentHelper.PRIORITY_SECTIONS || key == "H"
                        Surface(
                            shape = RoundedCornerShape(999.dp),
                            color = when {
                                isSelected -> TealPrimary
                                isDone -> Color(0xFFECFDF5)
                                else -> MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                width = if (isSelected) 1.2.dp else 1.dp,
                                color = when {
                                    isSelected -> TealDark
                                    isDone -> GreenDone.copy(alpha = 0.55f)
                                    isPriority -> AmberAccent.copy(alpha = 0.5f)
                                    else -> MaterialTheme.colorScheme.outlineVariant
                                }
                            ),
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(999.dp))
                                .clickable { stepIndex = idx }
                                .testTag("baseline_step_chip_$key")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                if (isDone && !isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = GreenDone,
                                        modifier = Modifier.size(13.dp)
                                    )
                                } else {
                                    Text(
                                        text = key,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = if (isSelected) Color.White else TealDark
                                    )
                                }
                                Text(
                                    text = StudentBaselineAssessmentHelper.sectionShortTitle(key, isEn),
                                    fontSize = 11.5.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                    color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    softWrap = false
                                )
                                if (isPriority && !isDone && !isSelected) {
                                    Icon(
                                        imageVector = Icons.Default.PriorityHigh,
                                        contentDescription = if (isEn) "Priority" else "Prioritas",
                                        tint = AmberAccent,
                                        modifier = Modifier.size(12.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Spacious Form Body
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(scrollState)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!canEdit) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSubmitted) Color(0xFFECFDF5) else Color(0xFFF8FAFC),
                    border = BorderStroke(
                        1.dp,
                        if (isSubmitted) Color(0xFF10B981).copy(alpha = 0.45f)
                        else Color(0xFFCBD5E1)
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("banner_baseline_locked")
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = if (isSubmitted) Icons.Default.CheckCircle else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (isSubmitted) GreenDone else Color(0xFF475569),
                            modifier = Modifier.size(20.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isSubmitted) {
                                    if (isEn) "Assessment Submitted & Locked" else "Asesmen Terkirim & Terkunci Otomatis"
                                } else {
                                    if (isEn) "Editing Locked by Caregiver" else "Pengisian Dikunci oleh Wali Asuh"
                                },
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isSubmitted) Color(0xFF065F46) else Color(0xFF1E293B)
                            )
                            Text(
                                text = if (isSubmitted) {
                                    if (isEn) "Thank you! You can review your answers below. Contact the caregiver if revisions are needed."
                                    else "Terima kasih! Anda tetap dapat melihat data di bawah. Hubungi Wali Asuh bila perlu revisi."
                                } else {
                                    if (isEn) "Please wait until the caregiver enables access in the school settings."
                                    else "Formulir belum dibuka untuk diisi. Silakan hubungi Wali Asuh jika Anda siap mengisi."
                                },
                                fontSize = 11.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 15.5.sp
                            )
                        }
                    }
                }
            }

            SectionIntroBanner(
                sectionKey = currentKey,
                isEn = isEn
            )

            when (currentKey) {
                "A" -> SectionAFields(draft = draft, isEn = isEn) { draft = it }
                "B" -> SectionBFields(draft = draft, isEn = isEn) { draft = it }
                "C" -> SectionCFields(draft = draft, isEn = isEn) { draft = it }
                "D" -> SectionDFields(draft = draft, isFemale = isFemale, isEn = isEn) { draft = it }
                "E" -> SectionEFields(draft = draft, isEn = isEn) { draft = it }
                "F" -> SectionFFields(draft = draft, isEn = isEn) { draft = it }
                "G" -> SectionGFields(draft = draft, isEn = isEn) { draft = it }
                "H" -> SectionHFields(draft = draft, parentDisplayName = parentDisplayName, isEn = isEn) { draft = it }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }

        // Spacious 2-Button Bottom Bar (Zero truncation on all screen sizes)
        Surface(
            tonalElevation = 2.dp,
            shadowElevation = 6.dp,
            color = MaterialTheme.colorScheme.surface,
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = { if (stepIndex > 0) stepIndex-- },
                    enabled = stepIndex > 0 && !isSaving,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = 48.dp)
                        .testTag("baseline_prev_button"),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isEn) "Previous" else "Sebelumnya",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        softWrap = false
                    )
                }

                if (stepIndex < sections.lastIndex) {
                    Button(
                        onClick = { stepIndex++ },
                        enabled = !isSaving,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("baseline_next_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = TealPrimary)
                    ) {
                        Text(
                            text = if (isEn) "Next" else "Lanjut",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowForward,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                } else if (canEdit) {
                    Button(
                        onClick = {
                            if (!canSubmit) {
                                onSavedFeedback(
                                    if (isEn) "Please check all 3 agreements & type parent name in H03 first."
                                    else "Mohon centang semua persetujuan & isi nama orang tua di H03 terlebih dahulu."
                                )
                                return@Button
                            }
                            isSaving = true
                            val toSubmit = draft.copy(
                                status = StudentBaselineAssessmentHelper.STATUS_SUBMITTED,
                                filledByName = draft.h03ConsentSignedName.trim().ifBlank { parentDisplayName }
                            )
                            onSaveAssessment(toSubmit) { ok, msg ->
                                isSaving = false
                                if (ok) {
                                    draft = toSubmit.copy(isUnlockedForParent = false)
                                }
                                onSavedFeedback(msg)
                            }
                        },
                        enabled = !isSaving,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("baseline_submit_button"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (canSubmit) GreenDone else MaterialTheme.colorScheme.outline
                        )
                    ) {
                        Icon(
                            Icons.AutoMirrored.Filled.Send,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "Submit Form" else "Kirim Asesmen",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                } else {
                    Button(
                        onClick = {
                            onSavedFeedback(
                                if (isEn) "Locked by caregiver." else "Akses pengisian sedang dikunci oleh Wali Asuh."
                            )
                        },
                        enabled = false,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("baseline_submit_locked_button"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            Icons.Default.Lock,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "Locked" else "Terkunci",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
    }
}

@Composable
private fun SectionIntroBanner(sectionKey: String, isEn: Boolean) {
    val isPriority = sectionKey in StudentBaselineAssessmentHelper.PRIORITY_SECTIONS || sectionKey == "H"
    val hint = when (sectionKey) {
        "A" -> if (isEn) "Priority Day 1: Verify identity, emergency numbers & documents." else "Prioritas Hari Ke-1: Pastikan identitas, 2 kontak darurat aktif & kelengkapan berkas."
        "B" -> if (isEn) "Follow-up (Days 1–7). Items B01 & B05 are kept strictly confidential for caregivers." else "Lanjutan (1–7 hari pertama). Butir B01 & B05 bersifat sensitif & akses terbatas untuk Wali Asuh."
        "C" -> if (isEn) "Priority Day 1: C03 (Allergy) & C04 (Routine meds) will be pinned in the student profile." else "Prioritas Hari Ke-1: C03 (Alergi) & C04 (Obat Rutin) akan disematkan di atas profil siswa."
        "D" -> if (isEn) "Priority Day 1: D03 (Night needs) is handled privately to protect student dignity." else "Prioritas Hari Ke-1: D03 (Kebutuhan malam) dijaga privasinya agar aman dari perundungan."
        "E" -> if (isEn) "E02 (Emotion trigger) is pinned for shift handovers. E03 & E04 are restricted." else "E02 (Trigger emosi) disematkan untuk serah terima shift. E03 & E04 berstatus Akses Terbatas."
        "F" -> if (isEn) "Helps caregivers anticipate gadget withdrawal & guide healthy allowance habits." else "Membantu Wali Asuh memahami kebiasaan gawai & mengelola buku kas/uang saku anak."
        "G" -> if (isEn) "Helps place the student in the right study, worship, and extracurricular groups." else "Acuan pemetaan kelompok belajar malam, halaqah/ibadah & penyaluran bakat."
        "H" -> if (isEn) "Complete parent hopes & H03 consent checklist. Risk evaluation (H04) is filled by caregivers only." else "Lengkapi harapan & persetujuan H03. Ringkasan Risiko Awal (H04) hanya diisi oleh Wali Asuh."
        else -> ""
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isPriority) AmberSoft else TealSoft,
        border = BorderStroke(1.dp, if (isPriority) AmberAccent.copy(alpha = 0.4f) else TealPrimary.copy(alpha = 0.3f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "$sectionKey. ${StudentBaselineAssessmentHelper.sectionTitle(sectionKey, isEn)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = if (isPriority) Color(0xFF92400E) else TealDark,
                    modifier = Modifier.weight(1f)
                )
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isPriority) AmberAccent else TealPrimary
                ) {
                    Text(
                        text = if (isPriority) (if (isEn) "Priority" else "Prioritas") else (if (isEn) "Follow-up" else "Lanjutan"),
                        color = Color.White,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
            }
            Text(
                text = hint,
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun BaselineFieldCard(
    code: String,
    title: String,
    helper: String = "",
    isSensitive: Boolean = false,
    isPinned: Boolean = false,
    content: @Composable () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = 1.dp,
            color = when {
                isSensitive -> PurpleLock.copy(alpha = 0.35f)
                isPinned -> TealPrimary.copy(alpha = 0.45f)
                else -> MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.7f)
            }
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(6.dp),
                    color = if (isSensitive) PurpleSoft else TealSoft
                ) {
                    Text(
                        text = code,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = if (isSensitive) PurpleLock else TealDark,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                    )
                }
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
            }
            if (isSensitive || isPinned) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    if (isSensitive) {
                        Surface(shape = RoundedCornerShape(999.dp), color = PurpleSoft) {
                            Row(
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Default.Lock, contentDescription = null, tint = PurpleLock, modifier = Modifier.size(11.dp))
                                Text("Rahasia • Akses Terbatas", fontSize = 10.sp, fontWeight = FontWeight.Bold, color = PurpleLock)
                            }
                        }
                    }
                    if (isPinned) {
                        Surface(shape = RoundedCornerShape(999.dp), color = AmberSoft) {
                            Text(
                                text = "Disematkan di Profil Siswa",
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF92400E),
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                }
            }
            if (helper.isNotBlank()) {
                Text(
                    text = helper,
                    fontSize = 11.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 15.sp
                )
            }
            content()
        }
    }
}

@Composable
private fun BaselineTextInput(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    minLines: Int = 1,
    tag: String
) {
    val editable = LocalBaselineEditable.current
    OutlinedTextField(
        value = value,
        onValueChange = { if (editable) onValueChange(it) },
        enabled = editable,
        readOnly = !editable,
        placeholder = { Text(placeholder, fontSize = 12.5.sp) },
        minLines = minLines,
        maxLines = if (minLines > 1) 4 else 2,
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(tag)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SingleChoiceChips(
    options: List<String>,
    selected: String,
    onSelect: (String) -> Unit
) {
    val editable = LocalBaselineEditable.current
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        options.forEach { option ->
            val isSelected = selected.equals(option, ignoreCase = true)
            FilterChip(
                selected = isSelected,
                enabled = editable,
                onClick = { if (editable) onSelect(if (isSelected) "" else option) },
                label = { Text(option, fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = TealSoft,
                    selectedLabelColor = TealDark
                ),
                modifier = Modifier.minimumInteractiveComponentSize()
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun MultiChoiceChips(
    options: List<String>,
    selected: List<String>,
    onToggle: (String) -> Unit
) {
    val editable = LocalBaselineEditable.current
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp),
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        options.forEach { option ->
            val isSelected = selected.any { it.equals(option, ignoreCase = true) }
            FilterChip(
                selected = isSelected,
                enabled = editable,
                onClick = { if (editable) onToggle(option) },
                label = { Text(option, fontSize = 12.sp) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = TealSoft,
                    selectedLabelColor = TealDark
                ),
                modifier = Modifier.minimumInteractiveComponentSize()
            )
        }
    }
}

private fun toggleListItem(list: List<String>, item: String, exclusiveNone: String? = null): List<String> {
    val exists = list.any { it.equals(item, ignoreCase = true) }
    if (exists) return list.filterNot { it.equals(item, ignoreCase = true) }
    if (exclusiveNone != null && item.equals(exclusiveNone, ignoreCase = true)) {
        return listOf(item)
    }
    return list.filterNot { exclusiveNone != null && it.equals(exclusiveNone, ignoreCase = true) } + item
}

@Composable
private fun SectionAFields(
    draft: StudentBaselineAssessment,
    isEn: Boolean,
    onChange: (StudentBaselineAssessment) -> Unit
) {
    BaselineFieldCard("A01", "Nama lengkap siswa (sesuai KK/ijazah) & nama panggilan", "Hindari salah panggil saat hari pertama.") {
        BaselineTextInput(draft.a01FullName, { onChange(draft.copy(a01FullName = it)) }, "Nama lengkap siswa", tag = "input_a01_fullname")
        BaselineTextInput(draft.a01Nickname, { onChange(draft.copy(a01Nickname = it)) }, "Nama panggilan sehari-hari", tag = "input_a01_nickname")
    }
    BaselineFieldCard("A02", "NIK / NISN & asal sekolah sebelumnya") {
        BaselineTextInput(draft.a02NikNisn, { onChange(draft.copy(a02NikNisn = it)) }, "NIK / NISN", tag = "input_a02_nik")
        BaselineTextInput(draft.a02PrevSchool, { onChange(draft.copy(a02PrevSchool = it)) }, "Nama sekolah asal (SD/MI/SMP/MTs)", tag = "input_a02_prevschool")
    }
    BaselineFieldCard("A03", "Jenis kelamin, tempat/tanggal lahir & usulan kamar") {
        BaselineTextInput(draft.a03GenderBirthRoom, { onChange(draft.copy(a03GenderBirthRoom = it)) }, "Contoh: Laki-laki • Kediri, 12 Mei 2013", tag = "input_a03")
    }
    BaselineFieldCard("A04", "Identitas wali yang menyerahkan siswa", "Mempermudah verifikasi kunjungan pertama.") {
        BaselineTextInput(draft.a04HandoverGuardian, { onChange(draft.copy(a04HandoverGuardian = it)) }, "Nama lengkap & hubungan (cth: Ibu Kandung - Siti)", tag = "input_a04")
    }
    BaselineFieldCard("A05", "Kontak darurat utama & cadangan (min. 2 nomor aktif)") {
        BaselineTextInput(draft.a05EmergencyPrimary, { onChange(draft.copy(a05EmergencyPrimary = it)) }, "Utama: Nama, hubungan, No. WA aktif, alamat", minLines = 2, tag = "input_a05_primary")
        BaselineTextInput(draft.a05EmergencyBackup, { onChange(draft.copy(a05EmergencyBackup = it)) }, "Cadangan: Nama, hubungan, No. WA aktif, alamat", minLines = 2, tag = "input_a05_backup")
    }
    BaselineFieldCard("A06", "Riwayat surat keterangan / dokumen pendukung") {
        MultiChoiceChips(
            options = StudentBaselineAssessmentHelper.DOC_OPTIONS,
            selected = draft.a06Documents,
            onToggle = { item -> onChange(draft.copy(a06Documents = toggleListItem(draft.a06Documents, item))) }
        )
        BaselineTextInput(draft.a06Notes, { onChange(draft.copy(a06Notes = it)) }, "Catatan kelengkapan berkas (opsional)", tag = "input_a06_notes")
    }
}

@Composable
private fun SectionBFields(
    draft: StudentBaselineAssessment,
    isEn: Boolean,
    onChange: (StudentBaselineAssessment) -> Unit
) {
    BaselineFieldCard("B01", "Status keluarga", "Data sensitif — ditangani privat oleh Wali Asuh.", isSensitive = true) {
        SingleChoiceChips(
            options = StudentBaselineAssessmentHelper.FAMILY_STATUS_OPTIONS,
            selected = draft.b01FamilyStatus,
            onSelect = { onChange(draft.copy(b01FamilyStatus = it)) }
        )
    }
    BaselineFieldCard("B02", "Siapa yang tinggal serumah & pengasuh utama selama ini?") {
        BaselineTextInput(draft.b02HouseholdMembers, { onChange(draft.copy(b02HouseholdMembers = it)) }, "Contoh: Ibu, nenek, dan 2 adik. Diasuh ibu & nenek.", minLines = 2, tag = "input_b02")
    }
    BaselineFieldCard("B03", "Pekerjaan & jam kerja orang tua/wali", "Sertakan apakah anak ikut membantu mencari nafkah.") {
        BaselineTextInput(draft.b03ParentOccupation, { onChange(draft.copy(b03ParentOccupation = it)) }, "Contoh: Buruh harian 07.00-17.00. Anak tidak bekerja.", minLines = 2, tag = "input_b03")
    }
    BaselineFieldCard("B04", "Kondisi ekonomi & akses fasilitas di rumah") {
        BaselineTextInput(draft.b04EconomyFacilities, { onChange(draft.copy(b04EconomyFacilities = it)) }, "Listrik, air bersih, ketersediaan meja/ruang belajar", minLines = 2, tag = "input_b04")
    }
    BaselineFieldCard("B05", "Peristiwa besar 1–3 tahun terakhir", "Kehilangan, perceraian, PHK, pindah domisili, bencana.", isSensitive = true) {
        BaselineTextInput(draft.b05MajorEvents, { onChange(draft.copy(b05MajorEvents = it)) }, "Tulis jika ada, atau ketik 'Tidak ada'", minLines = 2, tag = "input_b05")
    }
    BaselineFieldCard("B06", "Pola komunikasi di rumah") {
        SingleChoiceChips(
            options = StudentBaselineAssessmentHelper.COMMUNICATION_OPTIONS,
            selected = draft.b06CommunicationPattern,
            onSelect = { onChange(draft.copy(b06CommunicationPattern = it)) }
        )
    }
    BaselineFieldCard("B07", "Pihak yang boleh menjemput / berkunjung selain orang tua kandung") {
        BaselineTextInput(draft.b07AuthorizedPickup, { onChange(draft.copy(b07AuthorizedPickup = it)) }, "Nama, hubungan & no. HP (atau 'Hanya orang tua kandung')", minLines = 2, tag = "input_b07")
    }
}

@Composable
private fun SectionCFields(
    draft: StudentBaselineAssessment,
    isEn: Boolean,
    onChange: (StudentBaselineAssessment) -> Unit
) {
    BaselineFieldCard("C01", "Penyakit kronis / bawaan") {
        MultiChoiceChips(
            options = StudentBaselineAssessmentHelper.CHRONIC_ILLNESS_OPTIONS,
            selected = draft.c01ChronicIllness,
            onToggle = { item ->
                onChange(draft.copy(c01ChronicIllness = toggleListItem(draft.c01ChronicIllness, item, exclusiveNone = "Tidak ada")))
            }
        )
        BaselineTextInput(draft.c01Notes, { onChange(draft.copy(c01Notes = it)) }, "Uraian gejala / tahun terdiagnosis (jika ada)", minLines = 2, tag = "input_c01_notes")
    }
    BaselineFieldCard("C02", "Riwayat rawat inap, operasi, atau kecelakaan berat (3 tahun terakhir)") {
        BaselineTextInput(draft.c02HospitalSurgeryHistory, { onChange(draft.copy(c02HospitalSurgeryHistory = it)) }, "Jelaskan singkat atau ketik 'Tidak ada'", minLines = 2, tag = "input_c02")
    }
    BaselineFieldCard("C03", "Alergi & gejalanya", "Makanan, obat, debu, gigitan serangga, suhu dingin/panas.", isPinned = true) {
        BaselineTextInput(draft.c03Allergies, { onChange(draft.copy(c03Allergies = it)) }, "Contoh: Udang (gatal/bentol), Amoxicillin, debu. Atau 'Tidak ada'", minLines = 2, tag = "input_c03")
    }
    BaselineFieldCard("C04", "Obat / suplemen rutin", "Nama obat, dosis, jam minum & siapa yang menyimpan.", isPinned = true) {
        BaselineTextInput(draft.c04RoutineMeds, { onChange(draft.copy(c04RoutineMeds = it)) }, "Contoh: Inhaler Salbutamol bila sesak. Atau 'Tidak ada'", minLines = 2, tag = "input_c04")
    }
    BaselineFieldCard("C05", "Status imunisasi & jaminan kesehatan (BPJS/KIS/lainnya)") {
        BaselineTextInput(draft.c05ImmunizationHealthInsurance, { onChange(draft.copy(c05ImmunizationHealthInsurance = it)) }, "Contoh: Imunisasi dasar lengkap • BPJS Aktif / Faskes Puskesmas ...", minLines = 2, tag = "input_c05")
    }
    BaselineFieldCard("C06", "Gangguan penglihatan, pendengaran, bicara, atau motorik") {
        BaselineTextInput(draft.c06SensoryMotorIssues, { onChange(draft.copy(c06SensoryMotorIssues = it)) }, "Minus/silinder, pakai kacamata?, dll. Atau 'Normal'", minLines = 2, tag = "input_c06")
    }
    BaselineFieldCard("C07", "Keluhan khas saat kelelahan / stres") {
        BaselineTextInput(draft.c07StressFatigueSymptoms, { onChange(draft.copy(c07StressFatigueSymptoms = it)) }, "Contoh: Sakit kepala, nyeri perut, sesak, mimisan", minLines = 2, tag = "input_c07")
    }
}

@Composable
private fun SectionDFields(
    draft: StudentBaselineAssessment,
    isFemale: Boolean,
    isEn: Boolean,
    onChange: (StudentBaselineAssessment) -> Unit
) {
    BaselineFieldCard("D01", "Nafsu makan, picky eater & makanan/bumbu yang mutlak dihindari") {
        BaselineTextInput(draft.d01EatingHabits, { onChange(draft.copy(d01EatingHabits = it)) }, "Contoh: Nafsu makan baik, tidak suka pedas & ikan asin", minLines = 2, tag = "input_d01")
    }
    BaselineFieldCard("D02", "Jam tidur & bangun di rumah; kesulitan tidur") {
        BaselineTextInput(draft.d02SleepPatterns, { onChange(draft.copy(d02SleepPatterns = it)) }, "Contoh: Tidur 21.30, bangun 04.45. Kadang mengigau", minLines = 2, tag = "input_d02")
    }
    BaselineFieldCard("D03", "Kebiasaan mengompol & kebutuhan perlindungan malam", "Privasi tinggi — hanya terlihat oleh petugas asrama.", isPinned = true) {
        SingleChoiceChips(
            options = StudentBaselineAssessmentHelper.BEDWETTING_OPTIONS,
            selected = draft.d03BedwettingFrequency,
            onSelect = { onChange(draft.copy(d03BedwettingFrequency = it)) }
        )
        BaselineTextInput(draft.d03NightProtectionNotes, { onChange(draft.copy(d03NightProtectionNotes = it)) }, "Pemicu / kebutuhan popok atau perlak malam (jika perlu)", tag = "input_d03_notes")
    }
    BaselineFieldCard("D04", "Kemandirian mandi, sikat gigi, keramas & potong kuku") {
        SingleChoiceChips(
            options = StudentBaselineAssessmentHelper.INDEPENDENCE_SCALES,
            selected = draft.d04SelfCareScale,
            onSelect = { onChange(draft.copy(d04SelfCareScale = it)) }
        )
        BaselineTextInput(draft.d04SelfCareNotes, { onChange(draft.copy(d04SelfCareNotes = it)) }, "Catatan tambahan (opsional)", tag = "input_d04_notes")
    }
    BaselineFieldCard("D05", "Kemampuan mencuci baju, menjemur, melipat & merapikan ranjang/lemari") {
        SingleChoiceChips(
            options = StudentBaselineAssessmentHelper.INDEPENDENCE_SCALES,
            selected = draft.d05ChoreScale,
            onSelect = { onChange(draft.copy(d05ChoreScale = it)) }
        )
        BaselineTextInput(draft.d05ChoreNotes, { onChange(draft.copy(d05ChoreNotes = it)) }, "Catatan tambahan (opsional)", tag = "input_d05_notes")
    }
    if (isFemale) {
        BaselineFieldCard("D06", "Kebersihan menstruasi (khusus siswi)", "Membantu menyiapkan stok & edukasi awal yang nyaman.") {
            SingleChoiceChips(
                options = StudentBaselineAssessmentHelper.MENSTRUATION_OPTIONS,
                selected = draft.d06MenstruationStatus,
                onSelect = { onChange(draft.copy(d06MenstruationStatus = it)) }
            )
            BaselineTextInput(draft.d06MenstruationNotes, { onChange(draft.copy(d06MenstruationNotes = it)) }, "Siklus, nyeri haid, kebutuhan pembalut khusus", minLines = 2, tag = "input_d06_notes")
        }
    }
}

@Composable
private fun SectionEFields(
    draft: StudentBaselineAssessment,
    isEn: Boolean,
    onChange: (StudentBaselineAssessment) -> Unit
) {
    BaselineFieldCard("E01", "Gambaran karakter dominan di rumah") {
        MultiChoiceChips(
            options = StudentBaselineAssessmentHelper.DOMINANT_TRAIT_OPTIONS,
            selected = draft.e01DominantTraits,
            onToggle = { item -> onChange(draft.copy(e01DominantTraits = toggleListItem(draft.e01DominantTraits, item))) }
        )
        BaselineTextInput(draft.e01Notes, { onChange(draft.copy(e01Notes = it)) }, "Uraian karakter tambahan", tag = "input_e01_notes")
    }
    BaselineFieldCard("E02", "Trigger emosi & cara menenangkan paling efektif", "Panduan de-eskalasi konflik saat pergantian shift.", isPinned = true) {
        BaselineTextInput(draft.e02EmotionTriggerAndSoothing, { onChange(draft.copy(e02EmotionTriggerAndSoothing = it)) }, "Contoh: Mudah menangis jika dibentak; tenang bila diajak bicara pelan & dipeluk", minLines = 3, tag = "input_e02")
    }
    BaselineFieldCard("E03", "Riwayat relasi sebaya (bullying / dikucilkan)", "Akses terbatas untuk Wali Asuh & Kepala Asrama.", isSensitive = true) {
        SingleChoiceChips(
            options = StudentBaselineAssessmentHelper.YES_NO_OPTIONS,
            selected = draft.e03BullyingHistory,
            onSelect = { onChange(draft.copy(e03BullyingHistory = it)) }
        )
        BaselineTextInput(draft.e03BullyingNotes, { onChange(draft.copy(e03BullyingNotes = it)) }, "Uraian singkat jika menjawab Ya", minLines = 2, tag = "input_e03_notes")
    }
    BaselineFieldCard("E04", "Riwayat perilaku berisiko", "Kabur, mencuri, merokok/zat, kekerasan, atau menyakiti diri.", isSensitive = true) {
        SingleChoiceChips(
            options = StudentBaselineAssessmentHelper.YES_NO_OPTIONS,
            selected = draft.e04RiskBehaviorHistory,
            onSelect = { onChange(draft.copy(e04RiskBehaviorHistory = it)) }
        )
        BaselineTextInput(draft.e04RiskBehaviorNotes, { onChange(draft.copy(e04RiskBehaviorNotes = it)) }, "Uraian singkat jika menjawab Ya", minLines = 2, tag = "input_e04_notes")
    }
    BaselineFieldCard("E05", "Kesiapan mental tinggal di asrama") {
        SingleChoiceChips(
            options = StudentBaselineAssessmentHelper.BOARDING_READINESS_OPTIONS,
            selected = draft.e05BoardingReadiness,
            onSelect = { onChange(draft.copy(e05BoardingReadiness = it)) }
        )
        BaselineTextInput(draft.e05BoardingNotes, { onChange(draft.copy(e05BoardingNotes = it)) }, "Catatan adaptasi 2 minggu pertama", tag = "input_e05_notes")
    }
    BaselineFieldCard("E06", "Bahasa sehari-hari & dialek paling nyaman digunakan siswa") {
        BaselineTextInput(draft.e06DailyLanguageDialect, { onChange(draft.copy(e06DailyLanguageDialect = it)) }, "Contoh: Bahasa Indonesia & Jawa halus", tag = "input_e06")
    }
}

@Composable
private fun SectionFFields(
    draft: StudentBaselineAssessment,
    isEn: Boolean,
    onChange: (StudentBaselineAssessment) -> Unit
) {
    BaselineFieldCard("F01", "Durasi penggunaan HP / TV / game per hari sebelum masuk") {
        SingleChoiceChips(
            options = StudentBaselineAssessmentHelper.SCREEN_TIME_OPTIONS,
            selected = draft.f01ScreenDuration,
            onSelect = { onChange(draft.copy(f01ScreenDuration = it)) }
        )
        BaselineTextInput(draft.f01PeakHours, { onChange(draft.copy(f01PeakHours = it)) }, "Jam puncak pemakaian (cth: Sore & malam sebelum tidur)", tag = "input_f01_peak")
    }
    BaselineFieldCard("F02", "Jenis aplikasi / game / konten favorit & riwayat kecanduan gawai") {
        BaselineTextInput(draft.f02FavoriteAppsAddiction, { onChange(draft.copy(f02FavoriteAppsAddiction = it)) }, "Contoh: YouTube, TikTok, Free Fire. Mudah marah bila HP diambil", minLines = 2, tag = "input_f02")
    }
    BaselineFieldCard("F03", "Kebiasaan uang saku") {
        SingleChoiceChips(
            options = StudentBaselineAssessmentHelper.ALLOWANCE_HABIT_OPTIONS,
            selected = draft.f03AllowanceHabit,
            onSelect = { onChange(draft.copy(f03AllowanceHabit = it)) }
        )
        BaselineTextInput(draft.f03AllowanceNotes, { onChange(draft.copy(f03AllowanceNotes = it)) }, "Catatan pengelolaan uang saku (opsional)", tag = "input_f03_notes")
    }
    BaselineFieldCard("F04", "Barang berharga yang sering dibawa / hilang") {
        BaselineTextInput(draft.f04ValuablesNotes, { onChange(draft.copy(f04ValuablesNotes = it)) }, "Contoh: Jam tangan, uang tunai, aksesoris, mainan", minLines = 2, tag = "input_f04")
    }
}

@Composable
private fun SectionGFields(
    draft: StudentBaselineAssessment,
    isEn: Boolean,
    onChange: (StudentBaselineAssessment) -> Unit
) {
    BaselineFieldCard("G01", "Capaian akademik umum, mapel favorit & mapel paling menyulitkan") {
        BaselineTextInput(draft.g01AcademicSummary, { onChange(draft.copy(g01AcademicSummary = it)) }, "Contoh: Nilai rata-rata baik. Suka IPA & olahraga, kesulitan Matematika", minLines = 2, tag = "input_g01")
    }
    BaselineFieldCard("G02", "Hambatan belajar khusus") {
        MultiChoiceChips(
            options = StudentBaselineAssessmentHelper.LEARNING_BARRIER_OPTIONS,
            selected = draft.g02LearningBarriers,
            onToggle = { item ->
                onChange(draft.copy(g02LearningBarriers = toggleListItem(draft.g02LearningBarriers, item, exclusiveNone = "Tidak ada hambatan khusus")))
            }
        )
        BaselineTextInput(draft.g02Notes, { onChange(draft.copy(g02Notes = it)) }, "Catatan guru / pendampingan yang pernah berhasil", tag = "input_g02_notes")
    }
    BaselineFieldCard("G03", "Gaya belajar dominan & kebiasaan mengerjakan PR") {
        SingleChoiceChips(
            options = StudentBaselineAssessmentHelper.LEARNING_STYLE_OPTIONS,
            selected = draft.g03LearningStyle,
            onSelect = { onChange(draft.copy(g03LearningStyle = it)) }
        )
        BaselineTextInput(draft.g03HomeworkHabit, { onChange(draft.copy(g03HomeworkHabit = it)) }, "Contoh: Dikerjakan sore dengan didampingi ibu", tag = "input_g03_hw")
    }
    BaselineFieldCard("G04", "Kebiasaan ibadah harian (shalat/ibadah wajib, puasa, mengaji/kitab suci)") {
        SingleChoiceChips(
            options = StudentBaselineAssessmentHelper.WORSHIP_HABIT_OPTIONS,
            selected = draft.g04WorshipHabit,
            onSelect = { onChange(draft.copy(g04WorshipHabit = it)) }
        )
        BaselineTextInput(draft.g04WorshipNotes, { onChange(draft.copy(g04WorshipNotes = it)) }, "Contoh: Iqro jilid 4 / sudah hafal Juz 30 sebagian", tag = "input_g04_notes")
    }
    BaselineFieldCard("G05", "Bakat, hobi, olahraga, atau ekstrakurikuler yang diminati") {
        BaselineTextInput(draft.g05TalentsHobbies, { onChange(draft.copy(g05TalentsHobbies = it)) }, "Contoh: Futsal, menggambar, pramuka, hadroh", minLines = 2, tag = "input_g05")
    }
}

@Composable
private fun SectionHFields(
    draft: StudentBaselineAssessment,
    parentDisplayName: String,
    isEn: Boolean,
    onChange: (StudentBaselineAssessment) -> Unit
) {
    BaselineFieldCard("H01", "3 harapan utama orang tua/wali selama siswa di Sekolah Rakyat") {
        BaselineTextInput(draft.h01ParentHopes, { onChange(draft.copy(h01ParentHopes = it)) }, "1. ...\n2. ...\n3. ...", minLines = 3, tag = "input_h01")
    }
    BaselineFieldCard("H02", "Informasi rahasia / sensitif yang wajib diketahui Wali Asuh", "Tidak untuk disebarluaskan. Hanya diakses Wali Asuh & Kepala Asrama.", isSensitive = true) {
        BaselineTextInput(draft.h02ConfidentialNotes, { onChange(draft.copy(h02ConfidentialNotes = it)) }, "Tuliskan pesan khusus secara jujur demi keamanan & kenyamanan anak", minLines = 3, tag = "input_h02")
    }
    BaselineFieldCard("H03", "Persetujuan Tata Tertib & Alur Rujukan Darurat", "Wajib dicentang sebelum mengirim asesmen awal.") {
        ConsentCheckRow(
            checked = draft.h03AgreedRules,
            text = "Saya menyetujui tata tertib asrama Sekolah Rakyat yang berlaku.",
            onCheckedChange = { onChange(draft.copy(h03AgreedRules = it)) },
            tag = "check_h03_rules"
        )
        ConsentCheckRow(
            checked = draft.h03AgreedInspection,
            text = "Saya mengizinkan pemeriksaan barang bawaan & kesehatan rutin demi keamanan bersama.",
            onCheckedChange = { onChange(draft.copy(h03AgreedInspection = it)) },
            tag = "check_h03_inspection"
        )
        ConsentCheckRow(
            checked = draft.h03AgreedEmergency,
            text = "Saya menyetujui alur rujukan medis darurat ke UKS / Puskesmas / RS bila diperlukan.",
            onCheckedChange = { onChange(draft.copy(h03AgreedEmergency = it)) },
            tag = "check_h03_emergency"
        )
        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
        BaselineTextInput(
            value = draft.h03ConsentSignedName,
            onValueChange = { onChange(draft.copy(h03ConsentSignedName = it)) },
            placeholder = if (parentDisplayName.isNotBlank()) "Nama lengkap penyetuju (cth: $parentDisplayName)" else "Nama lengkap Orang Tua / Wali penyetuju",
            tag = "input_h03_signature"
        )
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(Icons.Default.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
            Text(
                text = if (isEn) "Section H04 (Initial Risk Summary) is evaluated exclusively by Caregivers / School Admins after receiving this form."
                else "Catatan H04 (Ringkasan Risiko Awal) akan dievaluasi secara internal oleh Wali Asuh setelah formulir ini dikirim.",
                fontSize = 11.5.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun ConsentCheckRow(
    checked: Boolean,
    text: String,
    onCheckedChange: (Boolean) -> Unit,
    tag: String
) {
    val editable = LocalBaselineEditable.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(10.dp))
            .clickable(enabled = editable) { onCheckedChange(!checked) }
            .padding(vertical = 2.dp)
            .testTag(tag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Checkbox(
            checked = checked,
            enabled = editable,
            onCheckedChange = { if (editable) onCheckedChange(it) },
            colors = CheckboxDefaults.colors(checkedColor = TealPrimary)
        )
        Text(
            text = text,
            fontSize = 12.5.sp,
            color = MaterialTheme.colorScheme.onSurface,
            lineHeight = 17.sp,
            modifier = Modifier.weight(1f)
        )
    }
}
