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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Search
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
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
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
import com.example.data.model.ActivityAttendanceRecord
import com.example.data.model.ActivityAttendanceStatus
import com.example.data.model.ActivityCategory
import com.example.data.model.ActivityTargetScope
import com.example.data.model.ChildStudent
import com.example.data.model.HaidRecord
import com.example.data.model.MedicalRecord
import com.example.ui.components.PopupGradientHeader
import com.example.ui.components.PopupHeaderPalettes
import com.example.ui.components.StudentAvatar
import com.example.util.StudentClassifier
import com.example.util.i18n.LocalAppStrings
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActivityAttendanceInputSheet(
    categories: List<ActivityCategory>,
    students: List<ChildStudent>,
    existingRecords: List<ActivityAttendanceRecord>,
    medicalRecords: List<MedicalRecord>,
    haidRecords: List<HaidRecord>,
    initialCategoryId: Long? = null,
    initialDateKey: String = ActivityAttendanceHelper.todayDateKey(),
    autoOpenScanner: Boolean = false,
    onSaveBatch: (
        category: ActivityCategory,
        dateKey: String,
        sessionTitle: String,
        eligibleStudents: List<ChildStudent>,
        statusByStudentKey: Map<String, ActivityAttendanceStatus>,
        notesByStudentKey: Map<String, String>,
        inputMethod: String
    ) -> Unit,
    onQrCheckInStudent: (
        category: ActivityCategory,
        dateKey: String,
        sessionTitle: String,
        student: ChildStudent
    ) -> Unit,
    onDismiss: () -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val activeCategories = remember(categories) {
        categories.filter { !it.isDeleted && it.isActive }.sortedBy { it.sortOrder }
    }

    var selectedCategoryId by remember(activeCategories, initialCategoryId) {
        val initial = initialCategoryId?.takeIf { id -> activeCategories.any { it.id == id } }
            ?: activeCategories.firstOrNull()?.id ?: 0L
        mutableStateOf(initial)
    }
    val selectedCategory = activeCategories.firstOrNull { it.id == selectedCategoryId } ?: activeCategories.firstOrNull()

    var selectedDateKey by remember(initialDateKey) { mutableStateOf(initialDateKey) }
    var sessionTitle by remember { mutableStateOf("") }
    var searchQuery by remember { mutableStateOf("") }
    var genderFilter by remember { mutableStateOf("ALL") } // ALL, PUTRA, PUTRI
    var showScanner by remember { mutableStateOf(autoOpenScanner) }
    var scannerFeedback by remember { mutableStateOf<ScannerFloatingFeedback?>(null) }
    var editingNoteForStudentKey by remember { mutableStateOf<String?>(null) }

    val statusMap = remember { mutableStateMapOf<String, ActivityAttendanceStatus>() }
    val notesMap = remember { mutableStateMapOf<String, String>() }

    // Preload existing statuses & notes whenever category or date changes
    LaunchedEffect(selectedCategory?.id, selectedDateKey, existingRecords) {
        statusMap.clear()
        notesMap.clear()
        val cat = selectedCategory ?: return@LaunchedEffect
        val dayCatRecords = existingRecords.filter {
            !it.isDeleted && it.categoryId == cat.id && it.dateKey == selectedDateKey
        }
        val firstSession = dayCatRecords.firstOrNull { it.sessionTitle.isNotBlank() }?.sessionTitle
        if (!firstSession.isNullOrBlank() && sessionTitle.isBlank()) {
            sessionTitle = firstSession
        }
        dayCatRecords.forEach { rec ->
            val matched = students.firstOrNull { ActivityAttendanceHelper.matchesStudent(rec, it) }
            val key = if (matched != null) ActivityAttendanceHelper.studentMatchKey(matched) else ActivityAttendanceHelper.studentMatchKey(rec)
            statusMap[key] = ActivityAttendanceStatus.fromCode(rec.status)
            if (rec.notes.isNotBlank()) {
                notesMap[key] = rec.notes
            }
        }
    }

    val scopedStudents = remember(students, selectedCategory?.targetScope) {
        val scope = selectedCategory?.targetScope ?: ActivityTargetScope.ALL.code
        students.filter { ActivityAttendanceHelper.matchesScope(it, scope) }
            .sortedBy { it.name.lowercase() }
    }

    val filteredStudents = remember(scopedStudents, searchQuery, genderFilter) {
        val q = searchQuery.trim().lowercase()
        scopedStudents.filter { st ->
            val genderOk = when (genderFilter) {
                "PUTRA" -> StudentClassifier.isMaleStudent(st)
                "PUTRI" -> StudentClassifier.isFemaleStudent(st)
                else -> true
            }
            val queryOk = q.isBlank() ||
                st.name.lowercase().contains(q) ||
                st.classGrade.lowercase().contains(q) ||
                st.dormitory.lowercase().contains(q) ||
                st.nis.lowercase().contains(q)
            genderOk && queryOk
        }
    }

    val markedCount = remember(statusMap.size, statusMap.entries.toList()) { statusMap.size }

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
                    .testTag("sheet_activity_attendance_input")
            ) {
                PopupGradientHeader(
                    title = if (isEn) "Activity Attendance Input" else "Input Presensi Kegiatan",
                    subtitle = ActivityAttendanceHelper.formatDateReadable(selectedDateKey, isEn),
                    icon = Icons.Default.EventAvailable,
                    palette = PopupHeaderPalettes.TealOcean,
                    onDismiss = onDismiss,
                    closeTestTag = "btn_close_activity_input"
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Date Switcher + Category Picker
                    item(key = "input_date_and_category") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = MaterialTheme.colorScheme.surfaceContainerLow,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    IconButton(
                                        onClick = { selectedDateKey = shiftDateKey(selectedDateKey, -1) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous day")
                                    }
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        modifier = Modifier
                                            .weight(1f)
                                            .clickable { selectedDateKey = ActivityAttendanceHelper.todayDateKey() }
                                    ) {
                                        Text(
                                            text = ActivityAttendanceHelper.formatDateReadable(selectedDateKey, isEn),
                                            fontSize = 13.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                        if (selectedDateKey != ActivityAttendanceHelper.todayDateKey()) {
                                            Text(
                                                text = if (isEn) "Tap to jump to Today" else "Ketuk untuk kembali ke Hari Ini",
                                                fontSize = 10.sp,
                                                color = Color(0xFF0F766E)
                                            )
                                        }
                                    }
                                    IconButton(
                                        onClick = { selectedDateKey = shiftDateKey(selectedDateKey, 1) },
                                        modifier = Modifier.size(48.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next day")
                                    }
                                }
                            }

                            if (activeCategories.isEmpty()) {
                                Card(
                                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF3C7)),
                                    border = BorderStroke(1.dp, Color(0xFFFDE68A))
                                ) {
                                    Text(
                                        text = if (isEn) {
                                            "No active activity categories yet. Ask School Admin to add one."
                                        } else {
                                            "Belum ada kategori kegiatan aktif. Hubungi Admin Sekolah untuk menambah kategori."
                                        },
                                        fontSize = 12.sp,
                                        color = Color(0xFF92400E),
                                        modifier = Modifier.padding(12.dp)
                                    )
                                }
                            } else {
                                Text(
                                    text = if (isEn) "Activity Category" else "Pilih Kategori Kegiatan",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .horizontalScroll(rememberScrollState()),
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    activeCategories.forEach { cat ->
                                        val isSelected = selectedCategory?.id == cat.id
                                        FilterChip(
                                            selected = isSelected,
                                            onClick = { selectedCategoryId = cat.id },
                                            label = {
                                                Text(
                                                    text = cat.name,
                                                    fontSize = 11.5.sp,
                                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
                                                )
                                            },
                                            modifier = Modifier.testTag("chip_cat_${cat.id}")
                                        )
                                    }
                                }
                                selectedCategory?.let { cat ->
                                    val scopeLabel = ActivityTargetScope.fromCode(cat.targetScope).label(isEn)
                                    Text(
                                        text = "${cat.description.ifBlank { cat.name }} • $scopeLabel (${scopedStudents.size} ${if (isEn) "students" else "siswa"})",
                                        fontSize = 11.sp,
                                        color = Color(0xFF0F766E)
                                    )
                                }
                            }

                            OutlinedTextField(
                                value = sessionTitle,
                                onValueChange = { sessionTitle = it },
                                label = { Text(if (isEn) "Session / Topic Note (Optional)" else "Judul / Keterangan Sesi (Opsional)") },
                                placeholder = { Text(if (isEn) "e.g., Morning Roll Call" else "Misal: Apel Pagi Lapangan Utama") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_activity_session_title")
                            )
                        }
                    }

                    // Search, Gender Filter & Quick Actions ("Hadir Semua" + "Scan QR")
                    item(key = "input_filters_and_quick_actions") {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedTextField(
                                value = searchQuery,
                                onValueChange = { searchQuery = it },
                                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                                placeholder = { Text(if (isEn) "Search name, class, room..." else "Cari nama siswa, kelas, asrama...") },
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_activity_search_student")
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                listOf(
                                    "ALL" to (if (isEn) "All" else "Semua"),
                                    "PUTRA" to "Putra",
                                    "PUTRI" to "Putri"
                                ).forEach { (code, lbl) ->
                                    FilterChip(
                                        selected = genderFilter == code,
                                        onClick = { genderFilter = code },
                                        label = { Text(lbl, fontSize = 11.5.sp) }
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                OutlinedButton(
                                    onClick = {
                                        filteredStudents.forEach { st ->
                                            val key = ActivityAttendanceHelper.studentMatchKey(st)
                                            statusMap[key] = ActivityAttendanceStatus.HADIR
                                        }
                                    },
                                    enabled = selectedCategory != null && filteredStudents.isNotEmpty(),
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, Color(0xFF0F766E)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_activity_hadir_semua")
                                ) {
                                    Icon(Icons.Default.DoneAll, contentDescription = null, tint = Color(0xFF0F766E), modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = if (isEn) "All Present" else "Hadir Semua",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = Color(0xFF0F766E)
                                    )
                                }
                                Button(
                                    onClick = { showScanner = true },
                                    enabled = selectedCategory != null,
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0284C7)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("btn_activity_scan_qr")
                                ) {
                                    Icon(Icons.Default.QrCodeScanner, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(
                                        text = if (isEn) "Scan QR" else "Scan Kartu QR",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    if (filteredStudents.isEmpty()) {
                        item(key = "input_empty_students") {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow)
                            ) {
                                Text(
                                    text = if (isEn) "No matching students in this activity scope." else "Tidak ada siswa yang sesuai dengan filter & cakupan kegiatan.",
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.padding(16.dp)
                                )
                            }
                        }
                    } else {
                        items(filteredStudents, key = { "input_st_${it.id}_${it.nik}_${it.name}" }) { student ->
                            val stKey = ActivityAttendanceHelper.studentMatchKey(student)
                            val currentStatus = statusMap[stKey]
                            val activeMed = remember(student.id, medicalRecords) {
                                ActivityAttendanceHelper.hasActiveMedicalOrInpatientToday(student, medicalRecords)
                            }
                            val activeHaid = remember(student.id, haidRecords) {
                                ActivityAttendanceHelper.hasActiveHaidToday(student, haidRecords)
                            }
                            val currentNote = notesMap[stKey].orEmpty()
                            val isEditingNote = editingNoteForStudentKey == stKey

                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("card_activity_student_${student.id}"),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(
                                    1.dp,
                                    when (currentStatus) {
                                        ActivityAttendanceStatus.HADIR -> Color(0xFF86EFAC)
                                        ActivityAttendanceStatus.IZIN -> Color(0xFF7DD3FC)
                                        ActivityAttendanceStatus.SAKIT -> Color(0xFFFCD34D)
                                        ActivityAttendanceStatus.ALFA -> Color(0xFFFCA5A5)
                                        null -> MaterialTheme.colorScheme.outlineVariant
                                    }
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(10.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        StudentAvatar(
                                            name = student.name,
                                            gender = student.gender,
                                            size = 40.dp,
                                            photoUrl = student.photoUrl,
                                            photoFallbackUrl = student.photoFallbackUrl
                                        )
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
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                        IconButton(
                                            onClick = {
                                                editingNoteForStudentKey = if (isEditingNote) null else stKey
                                            },
                                            modifier = Modifier.size(48.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.EditNote,
                                                contentDescription = if (isEn) "Add Note" else "Catatan",
                                                tint = if (currentNote.isNotBlank()) Color(0xFF0F766E) else MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }

                                    if (activeMed != null || activeHaid != null) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (activeMed != null) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = Color(0xFFFFF7ED),
                                                    border = BorderStroke(1.dp, Color(0xFFFED7AA))
                                                ) {
                                                    Row(
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                                        verticalAlignment = Alignment.CenterVertically,
                                                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                    ) {
                                                        Icon(Icons.Default.LocalHospital, contentDescription = null, tint = Color(0xFFC2410C), modifier = Modifier.size(12.dp))
                                                        Text(
                                                            text = if (activeMed.isInpatient) "Rawat Inap" else "Berobat Hari Ini",
                                                            fontSize = 10.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = Color(0xFFC2410C)
                                                        )
                                                    }
                                                }
                                            }
                                            if (activeHaid != null) {
                                                Surface(
                                                    shape = RoundedCornerShape(6.dp),
                                                    color = Color(0xFFFDF2F8),
                                                    border = BorderStroke(1.dp, Color(0xFFFBCFE8))
                                                ) {
                                                    Text(
                                                        text = "Udzur Haid H-${activeHaid.durationDays}",
                                                        fontSize = 10.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = Color(0xFFBE185D),
                                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                                                    )
                                                }
                                            }
                                        }
                                    }

                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        ActivityAttendanceStatus.entries.forEach { stOpt ->
                                            val selected = currentStatus == stOpt
                                            val pillColor = statusAccentColor(stOpt)
                                            Box(
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 42.dp)
                                                    .clip(RoundedCornerShape(8.dp))
                                                    .background(if (selected) pillColor else MaterialTheme.colorScheme.surfaceContainerLow)
                                                    .border(
                                                        width = 1.dp,
                                                        color = if (selected) pillColor else MaterialTheme.colorScheme.outlineVariant,
                                                        shape = RoundedCornerShape(8.dp)
                                                    )
                                                    .clickable {
                                                        if (selected) {
                                                            statusMap.remove(stKey)
                                                        } else {
                                                            statusMap[stKey] = stOpt
                                                        }
                                                    },
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Text(
                                                    text = stOpt.label(isEn),
                                                    fontSize = 11.5.sp,
                                                    fontWeight = if (selected) FontWeight.ExtraBold else FontWeight.Medium,
                                                    color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }

                                    if (isEditingNote || currentNote.isNotBlank()) {
                                        OutlinedTextField(
                                            value = currentNote,
                                            onValueChange = { notesMap[stKey] = it },
                                            label = { Text(if (isEn) "Note (optional)" else "Keterangan (opsional)") },
                                            singleLine = true,
                                            modifier = Modifier.fillMaxWidth()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Button(
                        onClick = {
                            val cat = selectedCategory ?: return@Button
                            onSaveBatch(
                                cat,
                                selectedDateKey,
                                sessionTitle,
                                scopedStudents,
                                statusMap.toMap(),
                                notesMap.toMap(),
                                ActivityAttendanceHelper.METHOD_MANUAL
                            )
                        },
                        enabled = selectedCategory != null && markedCount > 0,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0F766E)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_save_activity_attendance")
                    ) {
                        Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEn) {
                                "Save Attendance ($markedCount Students)"
                            } else {
                                "Simpan Presensi ($markedCount Siswa)"
                            },
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showScanner && selectedCategory != null) {
        val scopedStudentIndex = remember(scopedStudents) {
            StudentClassifier.buildIndex(scopedStudents)
        }
        val allStudentIndex = remember(students) {
            StudentClassifier.buildIndex(students)
        }
        BarcodeScannerDialog(
            femaleStudents = scopedStudents,
            dialogTitle = if (isEn) "Scan Activity Attendance" else "Scan Presensi ${selectedCategory.name}",
            dialogSubtitle = if (isEn) "Scan Student Card QR (NIK/NIS)" else "Arahkan QR Kartu Anak Asuh (NIK/NIS)",
            quickPickTitle = if (isEn) "Quick Pick Eligible Student" else "Pilih Cepat Siswa (${scopedStudents.size})",
            searchPlaceholder = if (isEn) "Search name, class, NIK..." else "Cari nama, kelas, atau NIK...",
            emptyListMessage = if (isEn) "No eligible students." else "Tidak ada siswa sesuai cakupan kategori.",
            accentColor = Color(0xFF0F766E),
            accentBgColor = Color(0xFFCCFBF1),
            cardBgColor = Color(0xFFF0FDFA),
            avatarBgColor = Color(0xFF99F6E4),
            avatarTextColor = Color(0xFF115E59),
            titleTextColor = Color(0xFF134E4A),
            continuousScan = true,
            sessionParticipantCount = statusMap.count { it.value == ActivityAttendanceStatus.HADIR },
            floatingFeedback = scannerFeedback,
            onScanned = { rawCode ->
                val matched = scopedStudentIndex.find(rawCode)
                if (matched != null) {
                    val key = ActivityAttendanceHelper.studentMatchKey(matched)
                    statusMap[key] = ActivityAttendanceStatus.HADIR
                    onQrCheckInStudent(selectedCategory, selectedDateKey, sessionTitle, matched)
                    scannerFeedback = ScannerFloatingFeedback(
                        id = System.currentTimeMillis(),
                        status = ScannerFeedbackStatus.SUCCESS,
                        title = matched.name,
                        subtitle = "${selectedCategory.name} • HADIR (${matched.classGrade.ifBlank { "-" }})"
                    )
                } else {
                    val outside = allStudentIndex.find(rawCode)
                    scannerFeedback = if (outside != null) {
                        val scopeLbl = ActivityTargetScope.fromCode(selectedCategory.targetScope).label(isEn)
                        ScannerFloatingFeedback(
                            id = System.currentTimeMillis(),
                            status = ScannerFeedbackStatus.WARNING,
                            title = outside.name,
                            subtitle = if (isEn) "Outside category scope ($scopeLbl)" else "Di luar cakupan kategori ($scopeLbl)"
                        )
                    } else {
                        ScannerFloatingFeedback(
                            id = System.currentTimeMillis(),
                            status = ScannerFeedbackStatus.ERROR,
                            title = if (isEn) "Unrecognized Card" else "Kartu Tidak Dikenali",
                            subtitle = rawCode.take(36)
                        )
                    }
                }
            },
            onDismiss = { showScanner = false }
        )
    }
}

internal fun statusAccentColor(status: ActivityAttendanceStatus): Color = when (status) {
    ActivityAttendanceStatus.HADIR -> Color(0xFF059669)
    ActivityAttendanceStatus.IZIN -> Color(0xFF0284C7)
    ActivityAttendanceStatus.SAKIT -> Color(0xFFD97706)
    ActivityAttendanceStatus.ALFA -> Color(0xFFDC2626)
}

internal fun shiftDateKey(dateKey: String, deltaDays: Int): String {
    return try {
        val parts = dateKey.split("-")
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, parts[0].toInt())
            set(Calendar.MONTH, parts[1].toInt() - 1)
            set(Calendar.DAY_OF_MONTH, parts[2].toInt())
            add(Calendar.DAY_OF_MONTH, deltaDays)
        }
        ActivityAttendanceHelper.dateKeyFromMillis(cal.timeInMillis)
    } catch (_: Exception) {
        ActivityAttendanceHelper.todayDateKey()
    }
}
