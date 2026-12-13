package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Female
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChildStudent
import com.example.data.model.HaidDateCalculator
import com.example.data.model.HaidRecord
import com.example.data.model.TandemWaliHelper
import com.example.util.StudentClassifier
import com.example.util.i18n.LocalAppStrings
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private fun matchHaidRecordToStudent(record: HaidRecord, student: ChildStudent): Boolean {
    val recNik = com.example.util.StudentCsvParser.cleanDigitsOnly(record.studentNik)
    val stuNik = com.example.util.StudentCsvParser.cleanDigitsOnly(student.nik)
    return (student.id > 0L && record.studentId == student.id) ||
        (recNik.isNotBlank() && stuNik.isNotBlank() && recNik == stuNik) ||
        (record.studentNis.isNotBlank() && student.nis.isNotBlank() && record.studentNis.equals(student.nis, ignoreCase = true))
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun InputHaidDialog(
    students: List<ChildStudent>,
    activeHaidRecords: List<HaidRecord>,
    suciRecords: List<HaidRecord> = emptyList(),
    waliName: String,
    schoolId: String,
    currentUsername: String? = null,
    initialStudent: ChildStudent? = null,
    initialTissueVerified: Boolean = false,
    onSaveHaid: (HaidRecord) -> Unit,
    onCheckInHaid: (Long) -> Unit = {},
    onCompleteHaid: (Long) -> Unit = {},
    onDismiss: () -> Unit
) {
    val appStrings = LocalAppStrings.current
    val isEn = appStrings.isEnglish
    val femaleStudents = remember(students, currentUsername, waliName) {
        val base = students.filter { StudentClassifier.isFemaleStudent(it) }
        if (!currentUsername.isNullOrBlank() || waliName.isNotBlank()) {
            TandemWaliHelper.sortStudentsClaimedFirst(base, currentUsername, waliName)
        } else {
            base
        }
    }

    var selectedStudent by remember { mutableStateOf(initialStudent) }
    var selectedHaidDay by remember { mutableIntStateOf(1) }
    var notesInput by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf("") }
    var sessionCheckInFeedback by remember { mutableStateOf<String?>(null) }

    var showScannerDialog by remember { mutableStateOf(false) }
    var showManualSearchDialog by remember { mutableStateOf(false) }

    // Pop-up verifikasi jika siswi terdeteksi masih berada di Daftar Suci (< 15 hari)
    var pendingTissueVerification by remember { mutableStateOf<Pair<ChildStudent, HaidRecord>?>(null) }
    var verifiedFromSuciDay by remember { mutableStateOf<Int?>(null) }

    // Pop-up jika siswi sudah tercatat masih haid aktif di Daftar Haid
    var pendingAlreadyActiveHaid by remember { mutableStateOf<Pair<ChildStudent, HaidRecord>?>(null) }

    val dateFormat = remember(appStrings.language) {
        SimpleDateFormat("EEEE, dd MMMM yyyy", appStrings.locale)
    }
    val timeFormat = remember(appStrings.language) {
        SimpleDateFormat("HH:mm", appStrings.locale)
    }

    fun findLatestSuciRecord(student: ChildStudent): HaidRecord? {
        return suciRecords
            .filter { matchHaidRecordToStudent(it, student) }
            .maxByOrNull { it.effectiveEndDate ?: it.endDate ?: it.startDate }
    }

    fun handleStudentChosen(student: ChildStudent, bypassTissueCheck: Boolean = false) {
        errorMessage = ""
        val activeMatch = activeHaidRecords.firstOrNull { matchHaidRecordToStudent(it, student) }
        if (activeMatch != null) {
            pendingAlreadyActiveHaid = student to activeMatch
            return
        }

        val latestSuci = findLatestSuciRecord(student)
        if (!bypassTissueCheck && latestSuci != null && latestSuci.isInMinimumSuciPeriod) {
            pendingTissueVerification = student to latestSuci
            return
        }

        selectedStudent = student
        verifiedFromSuciDay = if (bypassTissueCheck && latestSuci != null && latestSuci.isInMinimumSuciPeriod) {
            latestSuci.suciDayCount
        } else {
            null
        }
    }

    LaunchedEffect(initialStudent, initialTissueVerified) {
        if (initialStudent != null) {
            handleStudentChosen(initialStudent, bypassTissueCheck = initialTissueVerified)
        }
    }

    val latestSuciForSelected = remember(selectedStudent, suciRecords, activeHaidRecords) {
        selectedStudent?.let { s ->
            val isActive = activeHaidRecords.any { matchHaidRecordToStudent(it, s) }
            if (isActive) null else findLatestSuciRecord(s)
        }
    }

    val calculatedStartMillis = remember(selectedHaidDay) {
        HaidDateCalculator.calculateStartDateForHaidDay(selectedHaidDay)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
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
                    .widthIn(max = 600.dp)
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 28.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                // Header
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFCE7F3)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Female,
                                contentDescription = null,
                                tint = Color(0xFFDB2777),
                                modifier = Modifier.size(24.dp)
                            )
                        }
                        Column {
                            Text(
                                text = if (isEn) "Input Haid Record" else "Input Pendataan Haid",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = if (isEn) "Select student, set Haid day, & add notes" else "Pilih siswi, tentukan hari haid ke-..., & catatan",
                                fontSize = 11.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("btn_close_input_haid")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = appStrings.nav.close,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                sessionCheckInFeedback?.let { feedback ->
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 10.dp)
                            .testTag("banner_checkin_haid_feedback"),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFECFDF5)),
                        border = BorderStroke(1.dp, Color(0xFFA7F3D0))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = Color(0xFF059669),
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = feedback,
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFF065F46),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Action Buttons: Scan Barcode or Search
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = { showScannerDialog = true },
                        modifier = Modifier
                            .weight(1.3f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_open_barcode_scanner"),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDB2777))
                    ) {
                        Icon(
                            imageVector = Icons.Default.QrCodeScanner,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isEn) "Scan Student Card" else "Scan Kartu Siswa", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }

                    OutlinedButton(
                        onClick = { showManualSearchDialog = true },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_search_female_student"),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isEn) "Select Student" else "Pilih Siswi", fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Card Siswi Terpilih
                if (selectedStudent == null) {
                    val emptyPromptText = when {
                        students.isEmpty() -> if (isEn) {
                            "No student data in this school yet. Admin needs to upload CSV or add students first."
                        } else {
                            "Belum ada data siswa di sekolah ini. Admin perlu mengunggah CSV atau menambah siswa terlebih dahulu."
                        }
                        femaleStudents.isEmpty() -> if (isEn) {
                            "No female student data in this school yet. Ensure Gender is 'P / Perempuan' or Asrama Putri."
                        } else {
                            "Belum ada data siswi putri di sekolah ini. Pastikan kolom Jenis Kelamin bernilai 'P / Perempuan' atau Asrama Putri."
                        }
                        else -> if (isEn) {
                            "Please scan Student Card Barcode or Select Student first (${femaleStudents.size} female students available)"
                        } else {
                            "Silakan Scan Barcode Kartu Siswa atau Pilih Siswi terlebih dahulu (${femaleStudents.size} siswi tersedia)"
                        }
                    }
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .border(1.dp, Color(0xFFFBCFE8), RoundedCornerShape(14.dp))
                            .background(Color(0xFFFDF2F8))
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = emptyPromptText,
                            fontSize = 11.5.sp,
                            color = Color(0xFF9D174D),
                            fontWeight = FontWeight.Medium
                        )
                    }
                } else {
                    val s = selectedStudent!!
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF2F8)),
                        border = BorderStroke(1.dp, Color(0xFFF472B6))
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(42.dp)
                                        .clip(CircleShape)
                                        .background(Color(0xFFFBCFE8)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = s.name.take(1).uppercase(),
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp,
                                        color = Color(0xFF9D174D)
                                    )
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = s.name,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp,
                                        color = Color(0xFF831843)
                                    )
                                    Text(
                                        text = "${s.classGrade} • ${s.dormitory}",
                                        fontSize = 11.sp,
                                        color = Color(0xFF9D174D)
                                    )
                                    val cleanHaidNik = com.example.util.StudentCsvParser.cleanDigitsOnly(s.nik)
                                    Text(
                                        text = "NIK: ${cleanHaidNik.ifBlank { s.nis.ifBlank { "ID #" + s.id } }}",
                                        fontSize = 10.5.sp,
                                        fontFamily = FontFamily.Monospace,
                                        color = Color(0xFFBE185D)
                                    )
                                }
                            }

                            if (verifiedFromSuciDay != null) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFFEF3C7))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.VerifiedUser,
                                        contentDescription = null,
                                        tint = Color(0xFFD97706),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isEn) {
                                            "Tissue test verified (previously in Daftar Suci Day $verifiedFromSuciDay)"
                                        } else {
                                            "Terverifikasi tes tisu (sebelumnya di Daftar Suci Hari ke-${verifiedFromSuciDay})"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.SemiBold,
                                        color = Color(0xFF92400E)
                                    )
                                }
                            } else if (latestSuciForSelected != null && !latestSuciForSelected.isInMinimumSuciPeriod) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFFDCFCE7))
                                        .padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.CheckCircle,
                                        contentDescription = null,
                                        tint = Color(0xFF16A34A),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isEn) {
                                            "Latest record: Suci Day ${latestSuciForSelected.suciDayCount} (minimum ≥ 15 days met)"
                                        } else {
                                            "Riwayat terakhir: Suci Hari ke-${latestSuciForSelected.suciDayCount} (masa minimal ≥ 15 hari terpenuhi)"
                                        },
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color(0xFF166534)
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Fitur Utama: Pilih Haid Hari ke-...
                Text(
                    text = if (isEn) "Haid Day..." else "Haid Hari ke-...",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = if (isEn) {
                        "Timeline advances automatically every day and moves to Daftar Suci after day 15."
                    } else {
                        "Timeline berjalan otomatis setiap hari dan berpindah ke Daftar Suci setelah hari ke-15."
                    },
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(8.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFDF2F8)),
                    border = BorderStroke(1.dp, Color(0xFFFBCFE8))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilledTonalIconButton(
                                onClick = { if (selectedHaidDay > 1) selectedHaidDay-- },
                                enabled = selectedHaidDay > 1,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_decrease_haid_day")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Remove,
                                    contentDescription = if (isEn) "Decrease Haid Day" else "Kurangi Hari Haid"
                                )
                            }

                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = appStrings.haidFasting.daftarHaidDayBadge(selectedHaidDay),
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = if (selectedHaidDay == HaidDateCalculator.MAX_HAID_DAYS) {
                                        Color(0xFFDC2626)
                                    } else {
                                        Color(0xFFDB2777)
                                    },
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "${if (isEn) "Day 1 Start" else "Mulai Hari ke-1"}: ${dateFormat.format(Date(calculatedStartMillis))}",
                                    fontSize = 11.sp,
                                    color = Color(0xFF9D174D),
                                    fontWeight = FontWeight.Medium,
                                    textAlign = TextAlign.Center
                                )
                            }

                            FilledTonalIconButton(
                                onClick = {
                                    if (selectedHaidDay < HaidDateCalculator.MAX_HAID_DAYS) selectedHaidDay++
                                },
                                enabled = selectedHaidDay < HaidDateCalculator.MAX_HAID_DAYS,
                                modifier = Modifier
                                    .size(48.dp)
                                    .testTag("btn_increase_haid_day")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Add,
                                    contentDescription = if (isEn) "Increase Haid Day" else "Tambah Hari Haid"
                                )
                            }
                        }

                        // Pilihan Cepat Hari ke-1 s.d. 15
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            listOf(1, 2, 3, 4, 5, 6, 7, 10, 14, 15).forEach { dayOption ->
                                val isSelected = selectedHaidDay == dayOption
                                FilterChip(
                                    selected = isSelected,
                                    onClick = { selectedHaidDay = dayOption },
                                    label = {
                                        Text(
                                            text = "H-$dayOption",
                                            fontSize = 11.sp,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                        )
                                    },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = Color(0xFFDB2777),
                                        selectedLabelColor = Color.White
                                    ),
                                    modifier = Modifier.testTag("chip_haid_day_$dayOption")
                                )
                            }
                        }

                        // Preview Timeline Berjalan
                        HaidTimelineBar(currentDay = selectedHaidDay)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Tambah Catatan Saja
                OutlinedTextField(
                    value = notesInput,
                    onValueChange = { notesInput = it },
                    label = { Text(if (isEn) "Add Notes (Optional)" else "Tambah Catatan (Opsional)", fontSize = 12.sp) },
                    placeholder = {
                        Text(
                            if (isEn) "e.g., Reported on day 2, or special Asrama note"
                            else "Misal: Lapor hari ke-2, atau keterangan khusus asrama",
                            fontSize = 11.sp
                        )
                    },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("input_haid_notes"),
                    shape = RoundedCornerShape(12.dp)
                )

                if (errorMessage.isNotBlank()) {
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium
                    )
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Submit Button
                Button(
                    onClick = {
                        val student = selectedStudent
                        if (student == null) {
                            errorMessage = if (isEn) {
                                "Select or scan a female student card first!"
                            } else {
                                "Pilih atau scan kartu siswi terlebih dahulu!"
                            }
                            return@Button
                        }

                        val finalNotes = buildString {
                            if (verifiedFromSuciDay != null) {
                                append(
                                    if (isEn) "[Tissue-test verified from Daftar Suci Day $verifiedFromSuciDay]"
                                    else "[Terverifikasi tes tisu dari Daftar Suci Hari ke-${verifiedFromSuciDay}]"
                                )
                                if (notesInput.isNotBlank()) append(" ")
                            }
                            if (notesInput.isNotBlank()) {
                                append(notesInput.trim())
                            }
                        }

                        val nowMillis = System.currentTimeMillis()
                        val record = HaidRecord(
                            studentId = student.id,
                            studentName = student.name,
                            studentNik = com.example.util.StudentCsvParser.cleanDigitsOnly(student.nik),
                            studentNis = student.nis,
                            studentClass = student.classGrade,
                            studentDorm = student.dormitory,
                            startDate = calculatedStartMillis,
                            endDate = null,
                            status = "HAID",
                            symptoms = "Normal",
                            notes = finalNotes.trim(),
                            waliName = waliName,
                            schoolId = schoolId.ifBlank { "SRT1-KDR" },
                            lastCheckedInAt = nowMillis,
                            lastCheckInBy = waliName.ifBlank { "Wali Asuh" }
                        )

                        onSaveHaid(record)
                        onDismiss()
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_save_haid_record"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDB2777))
                ) {
                    Icon(imageVector = Icons.Default.Healing, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        if (isEn) "Save Haid Day $selectedHaidDay" else "Simpan Haid Hari ke-$selectedHaidDay",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }

    // Barcode Scanner Bottom Sheet
    if (showScannerDialog) {
        BarcodeScannerDialog(
            femaleStudents = femaleStudents,
            onScanned = { code ->
                val matched = StudentClassifier.findMatchingFemaleStudent(femaleStudents, code)
                showScannerDialog = false
                if (matched != null) {
                    handleStudentChosen(matched)
                } else {
                    selectedStudent = null
                    verifiedFromSuciDay = null
                    errorMessage = if (isEn) {
                        "NIK/NIS card '$code' not found in the female student database."
                    } else {
                        "Kartu NIK/NIS '$code' tidak ditemukan di database siswi putri."
                    }
                }
            },
            onDismiss = { showScannerDialog = false }
        )
    }

    // Manual Search Student Bottom Sheet
    if (showManualSearchDialog) {
        SearchStudentDialog(
            students = femaleStudents,
            selectedStudent = selectedStudent,
            currentUsername = currentUsername,
            currentWaliName = waliName,
            onSelect = { chosen ->
                showManualSearchDialog = false
                handleStudentChosen(chosen)
            },
            onDismiss = { showManualSearchDialog = false }
        )
    }

    // Pop-up Peringatan & Verifikasi Tes Tisu jika siswi masih berada di Daftar Suci (< 15 hari)
    pendingTissueVerification?.let { (student, suciRec) ->
        SuciTissueVerificationSheet(
            studentName = student.name,
            suciRecord = suciRec,
            onCancelStaySuci = {
                pendingTissueVerification = null
                if (selectedStudent?.id == student.id) {
                    selectedStudent = null
                }
                errorMessage = if (isEn) {
                    "Cancelled: ${student.name} remains in Daftar Suci (Day ${suciRec.suciDayCount})."
                } else {
                    "Dibatalkan: ${student.name} tetap di Daftar Suci (Hari ke-${suciRec.suciDayCount})."
                }
            },
            onConfirmMoveToHaid = {
                pendingTissueVerification = null
                selectedStudent = student
                verifiedFromSuciDay = suciRec.suciDayCount
                errorMessage = ""
            }
        )
    }

    // Pop-up Informasi & Check-In Harian jika siswi yang di-scan masih tercatat HAID AKTIF di Daftar Haid
    pendingAlreadyActiveHaid?.let { (student, activeRec) ->
        val alreadyCheckedToday = activeRec.isCheckedInToday
        val checkInTimeText = activeRec.lastCheckedInAt?.let { timeFormat.format(Date(it)) }.orEmpty()
        ModalBottomSheet(
            onDismissRequest = { pendingAlreadyActiveHaid = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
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
                        .widthIn(max = 540.dp)
                        .padding(horizontal = 20.dp)
                        .padding(bottom = 28.dp)
                        .testTag("sheet_active_haid_checkin"),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(CircleShape)
                                .background(Color(0xFFFCE7F3)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (alreadyCheckedToday) Icons.Default.VerifiedUser else Icons.Default.Warning,
                                contentDescription = null,
                                tint = if (alreadyCheckedToday) Color(0xFF059669) else Color(0xFFD97706),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (isEn) "Student Still in Daftar Haid" else "Siswi Masih di Daftar Haid",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${student.name} • ${if (isEn) "Haid Day ${activeRec.durationDays}" else "Haid Hari ke-${activeRec.durationDays}"}",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Color(0xFFDB2777)
                            )
                        }
                    }

                    // Status Check-In Hari Ini
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (alreadyCheckedToday) Color(0xFFECFDF5) else Color(0xFFFFFBEB))
                            .border(
                                1.dp,
                                if (alreadyCheckedToday) Color(0xFFA7F3D0) else Color(0xFFFDE68A),
                                RoundedCornerShape(10.dp)
                            )
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (alreadyCheckedToday) Icons.Default.CheckCircle else Icons.Default.Warning,
                            contentDescription = null,
                            tint = if (alreadyCheckedToday) Color(0xFF059669) else Color(0xFFD97706),
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = if (alreadyCheckedToday) {
                                if (isEn) "Already checked-in today ($checkInTimeText)"
                                else "Sudah Check-In Masih Haid hari ini ($checkInTimeText)"
                            } else {
                                if (isEn) "Not checked-in today — tap Check-In if still on Haid for prayer roll call"
                                else "Belum Check-In hari ini — tekan Check-In jika antre/lapor masih haid saat mau sholat"
                            },
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (alreadyCheckedToday) Color(0xFF065F46) else Color(0xFF92400E)
                        )
                    }

                    Text(
                        text = if (isEn) {
                            "${student.name} is currently active in Daftar Haid (Day ${activeRec.durationDays} of max 15 days). Tap Check-In if she is confirming today's prayer exemption, or move her to Daftar Suci if completed."
                        } else {
                            "${student.name} saat ini tercatat aktif di Daftar Haid (Hari ke-${activeRec.durationDays} dari maks 15 hari). Pilih Check-In jika hari ini masih haid saat absen sholat, atau pindahkan ke Daftar Suci bila sudah suci."
                        },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        lineHeight = 17.sp
                    )

                    // Tombol Utama: Check-In Masih Haid Hari Ini (siap lanjut scan siswi berikutnya!)
                    Button(
                        onClick = {
                            onCheckInHaid(activeRec.id)
                            pendingAlreadyActiveHaid = null
                            selectedStudent = null
                            sessionCheckInFeedback = if (isEn) {
                                "✓ ${student.name} checked in as still Haid (Day ${activeRec.durationDays}). Ready to scan next student."
                            } else {
                                "✓ ${student.name} berhasil Check-In Masih Haid (Hari ke-${activeRec.durationDays}). Siap scan siswi berikutnya."
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDB2777)),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_checkin_active_haid")
                    ) {
                        Icon(
                            imageVector = Icons.Default.VerifiedUser,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (alreadyCheckedToday) {
                                if (isEn) "Update Today's Haid Check-In" else "Perbarui Check-In Masih Haid"
                            } else {
                                if (isEn) "Check-In: Still on Haid Today" else "Check-In: Masih Haid Hari Ini"
                            },
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { pendingAlreadyActiveHaid = null },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_dismiss_active_haid_popup")
                        ) {
                            Text(appStrings.nav.close)
                        }
                        Button(
                            onClick = {
                                onCompleteHaid(activeRec.id)
                                pendingAlreadyActiveHaid = null
                                onDismiss()
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF059669)),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                            modifier = Modifier
                                .weight(1.4f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_move_suci_from_active")
                        ) {
                            Text(
                                if (isEn) "Move to Daftar Suci" else "Pindahkan ke Daftar Suci",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
