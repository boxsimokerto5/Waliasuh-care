package com.example.ui.dialogs

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AssignmentInd
import androidx.compose.material.icons.filled.Bedtime
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.HealthAndSafety
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChildStudent
import com.example.data.model.SchoolProfile
import com.example.data.model.StudentBaselineAssessment
import com.example.data.model.StudentBaselineAssessmentHelper
import com.example.util.BaselineAssessmentPdfGenerator
import com.example.util.PdfReportGenerator
import com.example.util.i18n.LocalAppStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val PinTeal = Color(0xFF0F766E)
private val PinTealSoft = Color(0xFFF0FDFA)
private val PinRed = Color(0xFFDC2626)
private val PinRedSoft = Color(0xFFFEF2F2)
private val PinAmber = Color(0xFFD97706)
private val PinAmberSoft = Color(0xFFFFFBEB)
private val PinBlue = Color(0xFF2563EB)
private val PinBlueSoft = Color(0xFFEFF6FF)
private val PinPurple = Color(0xFF6D28D9)
private val PinPurpleSoft = Color(0xFFF5F3FF)

private fun riskColors(level: String): Pair<Color, Color> = when (level.trim().uppercase(Locale.ROOT)) {
    StudentBaselineAssessmentHelper.RISK_GREEN -> Color(0xFFECFDF5) to Color(0xFF059669)
    StudentBaselineAssessmentHelper.RISK_YELLOW -> Color(0xFFFEF3C7) to Color(0xFFD97706)
    StudentBaselineAssessmentHelper.RISK_RED -> Color(0xFFFEE2E2) to Color(0xFFDC2626)
    else -> Color(0xFFF1F5F9) to Color(0xFF475569)
}

@Composable
fun StudentBaselinePinnedSummaryCard(
    assessment: StudentBaselineAssessment?,
    modifier: Modifier = Modifier
) {
    if (!StudentBaselineAssessmentHelper.hasPinnedSummaryData(assessment) || assessment == null) return
    val isEn = LocalAppStrings.current.isEnglish

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("card_baseline_pinned_summary"),
        shape = RoundedCornerShape(16.dp),
        color = Color(0xFFFFFBF2),
        border = BorderStroke(1.2.dp, PinAmber.copy(alpha = 0.5f))
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Default.PushPin, contentDescription = null, tint = PinAmber, modifier = Modifier.size(16.dp))
                Text(
                    text = if (isEn) "Pinned Handover Summary" else "Ringkasan Tersemat Serah-Terima Shift",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF92400E)
                )
            }

            if (assessment.c03Allergies.isNotBlank()) {
                PinnedAlertItem("C03", if (isEn) "Allergies" else "Alergi", assessment.c03Allergies, Icons.Default.HealthAndSafety, PinRedSoft, PinRed)
            }
            if (assessment.c04RoutineMeds.isNotBlank()) {
                PinnedAlertItem("C04", if (isEn) "Routine Meds" else "Obat Rutin", assessment.c04RoutineMeds, Icons.Default.Medication, PinBlueSoft, PinBlue)
            }
            val nightNeeds = listOf(
                assessment.d03BedwettingFrequency.takeIf { it.isNotBlank() && !it.equals("Tidak pernah", true) },
                assessment.d03NightProtectionNotes.takeIf { it.isNotBlank() }
            ).filterNotNull().joinToString(" • ")
            if (nightNeeds.isNotBlank()) {
                PinnedAlertItem("D03", if (isEn) "Night Needs (Private)" else "Kebutuhan Malam (Privat)", nightNeeds, Icons.Default.Bedtime, PinPurpleSoft, PinPurple)
            }
            if (assessment.e02EmotionTriggerAndSoothing.isNotBlank()) {
                PinnedAlertItem("E02", if (isEn) "Emotion Trigger & Soothing" else "Trigger Emosi & Cara Menenangkan", assessment.e02EmotionTriggerAndSoothing, Icons.Default.Psychology, PinAmberSoft, PinAmber)
            }
        }
    }
}

@Composable
private fun PinnedAlertItem(
    code: String,
    label: String,
    value: String,
    icon: ImageVector,
    bg: Color,
    accent: Color
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = bg,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(16.dp).padding(top = 1.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$code • $label",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    color = accent
                )
                Text(
                    text = value,
                    fontSize = 12.sp,
                    color = Color(0xFF1E293B),
                    lineHeight = 16.sp
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StudentBaselineProfileSection(
    student: ChildStudent,
    schoolProfile: SchoolProfile,
    waliName: String,
    assessment: StudentBaselineAssessment?,
    canEditRisk: Boolean,
    showSensitiveFields: Boolean,
    onToggleAccess: ((Boolean, (Boolean, String) -> Unit) -> Unit)? = null,
    onSaveRisk: ((riskLevel: String, riskNote: String, (Boolean, String) -> Unit) -> Unit)? = null
) {
    val context = LocalContext.current
    val isEn = LocalAppStrings.current.isEnglish
    val isFemale = remember(student) { StudentBaselineAssessmentHelper.isFemale(student) }
    val completion = remember(assessment, isFemale) {
        StudentBaselineAssessmentHelper.computeCompletion(assessment, isFemale)
    }

    var showDetailSheet by remember { mutableStateOf(false) }
    var showRiskDialog by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, PinTeal.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("card_baseline_profile_section")
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Default.AssignmentInd, contentDescription = null, tint = PinTeal, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isEn) "Initial Baseline Assessment" else "Asesmen Awal Sebelum Asrama",
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.5.sp,
                        color = PinTeal
                    )
                }
                if (assessment != null) {
                    val isSub = assessment.status.equals(StudentBaselineAssessmentHelper.STATUS_SUBMITTED, true)
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = if (isSub) Color(0xFFECFDF5) else PinAmberSoft
                    ) {
                        Text(
                            text = if (isSub) (if (isEn) "Submitted" else "Terkirim") else (if (isEn) "Draft" else "Draf"),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isSub) Color(0xFF059669) else PinAmber,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))

            if (canEditRisk && onToggleAccess != null) {
                val isUnlocked = assessment?.isUnlockedForParent == true
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (isUnlocked) Color(0xFFECFDF5) else Color(0xFFF8FAFC),
                    border = BorderStroke(
                        1.dp,
                        if (isUnlocked) Color(0xFF10B981).copy(alpha = 0.45f)
                        else MaterialTheme.colorScheme.outlineVariant
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("row_baseline_access_toggle")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (isUnlocked) Icons.Default.LockOpen else Icons.Default.Lock,
                            contentDescription = null,
                            tint = if (isUnlocked) Color(0xFF059669) else Color(0xFF475569),
                            modifier = Modifier.size(18.dp)
                        )
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isUnlocked) {
                                    if (isEn) "Parent Access: Unlocked" else "Akses Isi Ortu: Dibuka"
                                } else {
                                    if (isEn) "Parent Access: Locked" else "Akses Isi Ortu: Dikunci"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isUnlocked) Color(0xFF065F46) else Color(0xFF334155)
                            )
                            Text(
                                text = if (isUnlocked) {
                                    if (isEn) "Auto-locks once parent submits the form."
                                    else "Otomatis terkunci kembali setelah ortu kirim."
                                } else {
                                    if (isEn) "Parents cannot edit until you turn this on."
                                    else "Ortu tidak bisa mengisi/mengubah sebelum dibuka."
                                },
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                lineHeight = 14.sp
                            )
                        }
                        Switch(
                            checked = isUnlocked,
                            onCheckedChange = { checked ->
                                onToggleAccess(checked) { _, msg ->
                                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                                }
                            },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = Color(0xFF059669)
                            ),
                            modifier = Modifier.testTag("switch_baseline_access_unlock")
                        )
                    }
                }
            }

            if (assessment == null) {
                Text(
                    text = if (isEn) "Parents have not filled out the baseline assessment in the Parent Portal yet."
                    else "Orang tua belum mengisi Instrumen Asesmen Awal melalui Portal Orang Tua.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    lineHeight = 16.sp
                )
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    val dateStr = remember(assessment.updatedAt) {
                        SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID")).format(Date(assessment.updatedAt))
                    }
                    Text(
                        text = "${completion.filledCount}/${completion.totalCount} (${completion.percent}%) • $dateStr",
                        fontSize = 11.5.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }
                LinearProgressIndicator(
                    progress = { completion.percent / 100f },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(999.dp)),
                    color = PinTeal,
                    trackColor = PinTealSoft
                )
            }

            // H04 Risk Box (Wali/Admin only visible to staff; editable only by canEditRisk)
            val (riskBg, riskFg) = riskColors(assessment?.h04RiskLevel.orEmpty())
            Surface(
                shape = RoundedCornerShape(10.dp),
                color = riskBg,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "H04 • ${StudentBaselineAssessmentHelper.riskLabel(assessment?.h04RiskLevel.orEmpty(), isEn)}",
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = riskFg
                        )
                        val note = assessment?.h04RiskNote.orEmpty()
                        if (note.isNotBlank()) {
                            Text(
                                text = note,
                                fontSize = 11.5.sp,
                                color = Color(0xFF1E293B),
                                lineHeight = 15.sp
                            )
                        }
                    }
                    if (canEditRisk && onSaveRisk != null) {
                        IconButton(
                            onClick = { showRiskDialog = true },
                            modifier = Modifier.testTag("btn_edit_baseline_h04")
                        ) {
                            Icon(Icons.Default.Edit, contentDescription = "Evaluasi H04", tint = riskFg, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }

            if (assessment != null) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { showDetailSheet = true },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_view_baseline_full"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, PinTeal)
                    ) {
                        Icon(Icons.Default.Visibility, contentDescription = null, tint = PinTeal, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isEn) "View Full (A–H)" else "Lihat Lengkap (A–H)",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = PinTeal,
                            maxLines = 1
                        )
                    }
                    OutlinedButton(
                        onClick = {
                            val file = BaselineAssessmentPdfGenerator.generatePdf(
                                context = context,
                                student = student,
                                assessment = assessment,
                                schoolProfile = schoolProfile,
                                waliName = waliName,
                                includeSensitive = showSensitiveFields
                            )
                            if (file != null) {
                                PdfReportGenerator.sharePdfFile(
                                    context = context,
                                    pdfFile = file,
                                    studentName = student.name,
                                    schoolName = schoolProfile.shortName.ifBlank { schoolProfile.schoolName }
                                )
                            } else {
                                Toast.makeText(
                                    context,
                                    if (isEn) "Failed to generate PDF." else "Gagal membuat file PDF.",
                                    Toast.LENGTH_SHORT
                                ).show()
                            }
                        },
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("btn_export_baseline_pdf"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, PinRed.copy(alpha = 0.6f))
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "Cetak PDF", tint = PinRed, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = PinRed)
                    }
                }
            }
        }
    }

    if (showRiskDialog && onSaveRisk != null) {
        RiskEvaluationDialog(
            initialLevel = assessment?.h04RiskLevel.orEmpty(),
            initialNote = assessment?.h04RiskNote.orEmpty(),
            isEn = isEn,
            onDismiss = { showRiskDialog = false },
            onSave = { lvl, note ->
                onSaveRisk(lvl, note) { ok, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    if (ok) showRiskDialog = false
                }
            }
        )
    }

    if (showDetailSheet && assessment != null) {
        val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
        ModalBottomSheet(
            onDismissRequest = { showDetailSheet = false },
            sheetState = sheetState
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEn) "Initial Baseline Assessment" else "Instrumen Asesmen Awal",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold,
                            color = PinTeal
                        )
                        Text(
                            text = "${student.name} • Diisi oleh ${assessment.filledByName.ifBlank { "Orang Tua" }}",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { showDetailSheet = false }) {
                        Icon(Icons.Default.Close, contentDescription = "Tutup")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 540.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StudentBaselinePinnedSummaryCard(assessment = assessment)

                    DetailSectionCard("A. Identitas & Administrasi Awal") {
                        DetailItem("A01", "Nama Lengkap & Panggilan", listOf(assessment.a01FullName, assessment.a01Nickname).filter { it.isNotBlank() }.joinToString(" • "))
                        DetailItem("A02", "NIK / NISN & Asal Sekolah", listOf(assessment.a02NikNisn, assessment.a02PrevSchool).filter { it.isNotBlank() }.joinToString(" • "))
                        DetailItem("A03", "JK, TTL & Kamar Usulan", assessment.a03GenderBirthRoom)
                        DetailItem("A04", "Wali yang Menyerahkan", assessment.a04HandoverGuardian)
                        DetailItem("A05", "Kontak Darurat Utama", assessment.a05EmergencyPrimary)
                        DetailItem("A05b", "Kontak Darurat Cadangan", assessment.a05EmergencyBackup)
                        DetailItem("A06", "Dokumen Pendukung", (assessment.a06Documents.joinToString(", ") + " " + assessment.a06Notes).trim())
                    }

                    DetailSectionCard("B. Latar Belakang Keluarga & Rumah") {
                        SensitiveItem("B01", "Status Keluarga", assessment.b01FamilyStatus, showSensitiveFields)
                        DetailItem("B02", "Anggota Serumah & Pengasuh Utama", assessment.b02HouseholdMembers)
                        DetailItem("B03", "Pekerjaan & Jam Kerja Orang Tua", assessment.b03ParentOccupation)
                        DetailItem("B04", "Kondisi Ekonomi & Fasilitas", assessment.b04EconomyFacilities)
                        SensitiveItem("B05", "Peristiwa Besar 1–3 Tahun Terakhir", assessment.b05MajorEvents, showSensitiveFields)
                        DetailItem("B06", "Pola Komunikasi di Rumah", assessment.b06CommunicationPattern)
                        DetailItem("B07", "Pihak yang Boleh Menjemput/Berkunjung", assessment.b07AuthorizedPickup)
                    }

                    DetailSectionCard("C. Kesehatan Fisik, Medis & Rujukan") {
                        DetailItem("C01", "Penyakit Kronis/Bawaan", (assessment.c01ChronicIllness.joinToString(", ") + " " + assessment.c01Notes).trim())
                        DetailItem("C02", "Rawat Inap / Operasi / Kecelakaan (3 Th)", assessment.c02HospitalSurgeryHistory)
                        DetailItem("C03", "Alergi & Gejala", assessment.c03Allergies)
                        DetailItem("C04", "Obat / Suplemen Rutin", assessment.c04RoutineMeds)
                        DetailItem("C05", "Imunisasi & Jaminan Kesehatan", assessment.c05ImmunizationHealthInsurance)
                        DetailItem("C06", "Penglihatan / Pendengaran / Motorik", assessment.c06SensoryMotorIssues)
                        DetailItem("C07", "Keluhan Saat Lelah / Stres", assessment.c07StressFatigueSymptoms)
                    }

                    DetailSectionCard("D. Pola Makan, Tidur & Kebersihan Diri (ADL)") {
                        DetailItem("D01", "Nafsu Makan & Pantangan", assessment.d01EatingHabits)
                        DetailItem("D02", "Jam Tidur & Kesulitan Tidur", assessment.d02SleepPatterns)
                        DetailItem("D03", "Mengompol & Kebutuhan Malam", listOf(assessment.d03BedwettingFrequency, assessment.d03NightProtectionNotes).filter { it.isNotBlank() }.joinToString(" • "))
                        DetailItem("D04", "Kemandirian Kebersihan Diri", listOf(assessment.d04SelfCareScale, assessment.d04SelfCareNotes).filter { it.isNotBlank() }.joinToString(" • "))
                        DetailItem("D05", "Kemandirian Cuci Baju & Merapikan", listOf(assessment.d05ChoreScale, assessment.d05ChoreNotes).filter { it.isNotBlank() }.joinToString(" • "))
                        if (isFemale) {
                            DetailItem("D06", "Kebersihan Menstruasi (Siswi)", listOf(assessment.d06MenstruationStatus, assessment.d06MenstruationNotes).filter { it.isNotBlank() }.joinToString(" • "))
                        }
                    }

                    DetailSectionCard("E. Psikologis, Emosi & Relasi Sosial") {
                        DetailItem("E01", "Karakter Dominan", (assessment.e01DominantTraits.joinToString(", ") + " " + assessment.e01Notes).trim())
                        DetailItem("E02", "Trigger Emosi & Cara Menenangkan", assessment.e02EmotionTriggerAndSoothing)
                        SensitiveItem("E03", "Riwayat Bullying / Relasi Sebaya", listOf(assessment.e03BullyingHistory, assessment.e03BullyingNotes).filter { it.isNotBlank() }.joinToString(" • "), showSensitiveFields)
                        SensitiveItem("E04", "Riwayat Perilaku Berisiko", listOf(assessment.e04RiskBehaviorHistory, assessment.e04RiskBehaviorNotes).filter { it.isNotBlank() }.joinToString(" • "), showSensitiveFields)
                        DetailItem("E05", "Kesiapan Mental di Asrama", listOf(assessment.e05BoardingReadiness, assessment.e05BoardingNotes).filter { it.isNotBlank() }.joinToString(" • "))
                        DetailItem("E06", "Bahasa & Dialek Sehari-hari", assessment.e06DailyLanguageDialect)
                    }

                    DetailSectionCard("F. Gawai, Media Sosial & Keuangan Pribadi") {
                        DetailItem("F01", "Durasi Gawai & Jam Puncak", listOf(assessment.f01ScreenDuration, assessment.f01PeakHours).filter { it.isNotBlank() }.joinToString(" • "))
                        DetailItem("F02", "Aplikasi Favorit & Kecanduan", assessment.f02FavoriteAppsAddiction)
                        DetailItem("F03", "Kebiasaan Uang Saku", listOf(assessment.f03AllowanceHabit, assessment.f03AllowanceNotes).filter { it.isNotBlank() }.joinToString(" • "))
                        DetailItem("F04", "Barang Berharga yang Dibawa/Hilang", assessment.f04ValuablesNotes)
                    }

                    DetailSectionCard("G. Akademik, Gaya Belajar, Ibadah & Minat") {
                        DetailItem("G01", "Capaian Akademik & Mapel", assessment.g01AcademicSummary)
                        DetailItem("G02", "Hambatan Belajar", (assessment.g02LearningBarriers.joinToString(", ") + " " + assessment.g02Notes).trim())
                        DetailItem("G03", "Gaya Belajar & Kebiasaan PR", listOf(assessment.g03LearningStyle, assessment.g03HomeworkHabit).filter { it.isNotBlank() }.joinToString(" • "))
                        DetailItem("G04", "Kebiasaan Ibadah Harian", listOf(assessment.g04WorshipHabit, assessment.g04WorshipNotes).filter { it.isNotBlank() }.joinToString(" • "))
                        DetailItem("G05", "Bakat, Hobi & Ekstrakurikuler", assessment.g05TalentsHobbies)
                    }

                    DetailSectionCard("H. Harapan, Persetujuan & Evaluasi H04") {
                        DetailItem("H01", "3 Harapan Utama Orang Tua", assessment.h01ParentHopes)
                        SensitiveItem("H02", "Informasi Rahasia untuk Wali Asuh", assessment.h02ConfidentialNotes, showSensitiveFields)
                        val consentSummary = buildString {
                            append(if (assessment.h03AgreedRules) "✓ Tata tertib  " else "✗ Tata tertib  ")
                            append(if (assessment.h03AgreedInspection) "✓ Pemeriksaan  " else "✗ Pemeriksaan  ")
                            append(if (assessment.h03AgreedEmergency) "✓ Rujukan darurat" else "✗ Rujukan darurat")
                            if (assessment.h03ConsentSignedName.isNotBlank()) {
                                append("\nDisetujui oleh: ${assessment.h03ConsentSignedName}")
                            }
                        }
                        DetailItem("H03", "Persetujuan Orang Tua / Wali", consentSummary)
                        DetailItem(
                            "H04",
                            "Ringkasan Risiko Awal (Wali Asuh)",
                            StudentBaselineAssessmentHelper.riskLabel(assessment.h04RiskLevel, isEn) +
                                (assessment.h04RiskNote.takeIf { it.isNotBlank() }?.let { "\n$it" } ?: "")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DetailSectionCard(title: String, content: @Composable () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = PinTeal)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
            content()
        }
    }
}

@Composable
private fun DetailItem(code: String, label: String, value: String) {
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text("$code • $label", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value.ifBlank { "-" }, fontSize = 12.5.sp, color = MaterialTheme.colorScheme.onSurface, lineHeight = 17.sp)
    }
}

@Composable
private fun SensitiveItem(code: String, label: String, value: String, showSensitive: Boolean) {
    Surface(shape = RoundedCornerShape(8.dp), color = PinPurpleSoft, modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Default.Lock, contentDescription = null, tint = PinPurple, modifier = Modifier.size(12.dp))
                Text("$code • $label (Akses Terbatas)", fontSize = 11.sp, fontWeight = FontWeight.Bold, color = PinPurple)
            }
            Text(
                text = if (showSensitive) value.ifBlank { "-" } else "Disembunyikan — hanya untuk Wali Asuh & Kepala Asrama.",
                fontSize = 12.sp,
                color = if (showSensitive) Color(0xFF1E293B) else PinPurple.copy(alpha = 0.85f),
                lineHeight = 16.sp
            )
        }
    }
}

@Composable
private fun RiskEvaluationDialog(
    initialLevel: String,
    initialNote: String,
    isEn: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String) -> Unit
) {
    var selectedLevel by remember { mutableStateOf(initialLevel.ifBlank { StudentBaselineAssessmentHelper.RISK_GREEN }) }
    var note by remember { mutableStateOf(initialNote) }
    val options = listOf(
        Triple(StudentBaselineAssessmentHelper.RISK_GREEN, if (isEn) "GREEN • Safe" else "HIJAU • Aman", Color(0xFF059669)),
        Triple(StudentBaselineAssessmentHelper.RISK_YELLOW, if (isEn) "YELLOW • Monitor closely" else "KUNING • Pantau ketat", Color(0xFFD97706)),
        Triple(StudentBaselineAssessmentHelper.RISK_RED, if (isEn) "RED • Priority referral" else "MERAH • Rujukan prioritas", Color(0xFFDC2626))
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (isEn) "Initial Risk Summary (H04)" else "Ringkasan Risiko Awal (H04)",
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = if (isEn) "Internal caregiver evaluation only — never shown to parents."
                    else "Khusus evaluasi internal Wali Asuh — tidak ditampilkan di Portal Orang Tua.",
                    fontSize = 12.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                options.forEach { (key, label, color) ->
                    val isSel = selectedLevel.equals(key, true)
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (isSel) color.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(if (isSel) 1.5.dp else 1.dp, if (isSel) color else MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { selectedLevel = key }
                    ) {
                        Box(modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)) {
                            Text(label, fontWeight = FontWeight.Bold, color = color, fontSize = 13.sp)
                        }
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text(if (isEn) "Caregiver Notes" else "Catatan Tindak Lanjut Wali Asuh") },
                    minLines = 3,
                    maxLines = 5,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(selectedLevel, note) },
                colors = ButtonDefaults.buttonColors(containerColor = PinTeal)
            ) {
                Text(if (isEn) "Save H04" else "Simpan H04")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text(if (isEn) "Cancel" else "Batal")
            }
        }
    )
}
