package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.QrCode2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.platform.LocalContext
import com.example.util.TopOnAdManager
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.widget.Toast
import com.example.data.model.ChildStudent
import com.example.data.model.ChristianWorshipRecord
import com.example.data.model.HinduWorshipRecord
import com.example.data.model.MedicalRecord
import com.example.data.model.MengajiHelper
import com.example.data.model.PelanggaranRecord
import com.example.data.model.StudentReligionHelper
import com.example.data.model.TandemWaliHelper
import com.example.ui.HealthViewModel
import com.example.ui.dialogs.AddStudentDialog
import com.example.ui.dialogs.InputChristianWorshipDialog
import com.example.ui.dialogs.InputHinduWorshipDialog
import com.example.ui.dialogs.InputMengajiDialog
import com.example.ui.dialogs.KartuMengajiSheet
import com.example.ui.dialogs.StudentCardGeneratorSheet
import com.example.ui.dialogs.StudentDetailDialog
import com.example.util.StudentClassifier
import com.example.util.i18n.LocalAppStrings

@Composable
fun StudentsScreen(
    viewModel: HealthViewModel,
    students: List<ChildStudent>,
    records: List<MedicalRecord>,
    searchQuery: String,
    medicalOnlyMode: Boolean = false,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val isEn = LocalAppStrings.current.isEnglish
    val schoolProfile by viewModel.schoolProfile.collectAsStateWithLifecycle()
    val waliName by viewModel.waliName.collectAsStateWithLifecycle()
    val currentUserRole by viewModel.currentUserRole.collectAsStateWithLifecycle()
    val currentUsername by viewModel.currentUsername.collectAsStateWithLifecycle()
    val isAnakAdminSekolah by viewModel.isAnakAdminSekolah.collectAsStateWithLifecycle()
    val isPetugasKesehatan = currentUserRole == com.example.ui.UserRole.PETUGAS_KESEHATAN || medicalOnlyMode
    val canEditStudent: (ChildStudent) -> Boolean = remember(currentUserRole, currentUsername, waliName, medicalOnlyMode, isAnakAdminSekolah) {
        { target ->
            !medicalOnlyMode && viewModel.canCurrentUserEditStudent(target)
        }
    }
    val mengajiRecords by viewModel.mengajiRecords.collectAsStateWithLifecycle()
    val christianWorshipRecords by viewModel.christianWorshipRecords.collectAsStateWithLifecycle()
    val isSavingChristianWorship by viewModel.isSavingChristianWorship.collectAsStateWithLifecycle()
    val hinduWorshipRecords by viewModel.hinduWorshipRecords.collectAsStateWithLifecycle()
    val isSavingHinduWorship by viewModel.isSavingHinduWorship.collectAsStateWithLifecycle()
    val fastingRecords by viewModel.fastingRecords.collectAsStateWithLifecycle()
    val sholatRecords by viewModel.sholatRecords.collectAsStateWithLifecycle()
    val haidRecords by viewModel.allHaidRecords.collectAsStateWithLifecycle()
    val pelanggaranRecords by viewModel.pelanggaranRecords.collectAsStateWithLifecycle()
    val pelanggaranLogs by viewModel.pelanggaranLogs.collectAsStateWithLifecycle()
    val activePelanggaranRuleSpecs by viewModel.activePelanggaranRuleSpecs.collectAsStateWithLifecycle()
    val allPelanggaranRuleSpecsForLookup by viewModel.allPelanggaranRuleSpecsForLookup.collectAsStateWithLifecycle()
    val isUploadingStudentPhoto by viewModel.isUploadingStudentPhoto.collectAsStateWithLifecycle()
    val studentHomeProfiles by viewModel.studentHomeProfiles.collectAsStateWithLifecycle()
    val studentBaselineAssessments by viewModel.studentBaselineAssessments.collectAsStateWithLifecycle()
    var showAddStudentDialog by remember { mutableStateOf(false) }
    var showCardGeneratorSheet by remember { mutableStateOf(false) }
    var selectedStudentForDetail by remember { mutableStateOf<ChildStudent?>(null) }
    var studentToEdit by remember { mutableStateOf<ChildStudent?>(null) }
    var studentForMengajiInput by remember { mutableStateOf<ChildStudent?>(null) }
    var studentForChristianWorshipInput by remember { mutableStateOf<ChildStudent?>(null) }
    var studentForHinduWorshipInput by remember { mutableStateOf<ChildStudent?>(null) }
    var studentForKartuMengaji by remember { mutableStateOf<ChildStudent?>(null) }
    var studentForPelanggaranInput by remember { mutableStateOf<ChildStudent?>(null) }
    var pelanggaranRecordToEdit by remember { mutableStateOf<PelanggaranRecord?>(null) }
    var pelanggaranPreselectedRuleCode by remember { mutableStateOf<String?>(null) }

    val rawFilteredStudents = students.filter { student ->
        if (searchQuery.isBlank()) true
        else {
            student.name.contains(searchQuery, ignoreCase = true) ||
                    student.classGrade.contains(searchQuery, ignoreCase = true) ||
                    student.dormitory.contains(searchQuery, ignoreCase = true) ||
                    student.nis.contains(searchQuery, ignoreCase = true) ||
                    student.address.contains(searchQuery, ignoreCase = true) ||
                    student.district.contains(searchQuery, ignoreCase = true) ||
                    student.nik.contains(searchQuery, ignoreCase = true) ||
                    student.noKk.contains(searchQuery, ignoreCase = true) ||
                    student.motherName.contains(searchQuery, ignoreCase = true) ||
                    student.jenjang.contains(searchQuery, ignoreCase = true)
        }
    }
    val filteredStudents = remember(rawFilteredStudents, currentUserRole, currentUsername, waliName) {
        if (currentUserRole == com.example.ui.UserRole.WALI) {
            TandemWaliHelper.sortStudentsClaimedFirst(rawFilteredStudents, currentUsername, waliName)
        } else {
            rawFilteredStudents
        }
    }
    val claimedStudentIds = remember(filteredStudents, currentUserRole, currentUsername, waliName) {
        if (currentUserRole == com.example.ui.UserRole.WALI &&
            (!currentUsername.isNullOrBlank() || waliName.isNotBlank())
        ) {
            filteredStudents
                .filter { TandemWaliHelper.isAssignedWali(it, currentUsername, waliName) }
                .map { it.id }
                .toSet()
        } else {
            emptySet()
        }
    }
    val claimedFilteredStudents = remember(filteredStudents, claimedStudentIds) {
        if (claimedStudentIds.isEmpty()) emptyList()
        else filteredStudents.filter { it.id in claimedStudentIds }
    }
    val otherFilteredStudents = remember(filteredStudents, claimedStudentIds) {
        if (claimedStudentIds.isEmpty()) filteredStudents
        else filteredStudents.filter { it.id !in claimedStudentIds }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0),
        floatingActionButton = {
            if (!medicalOnlyMode) {
                FloatingActionButton(
                    onClick = {
                        TopOnAdManager.onUserActionClick(context)
                        showAddStudentDialog = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("fab_add_student")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = if (isEn) "Add Student" else "Tambah Siswa", modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(text = if (isEn) "Add Student" else "Tambah Anak Asuh", fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 680.dp)
            ) {
                // Search Bar (Compact, zero vertical clipping)
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp)
                        .height(42.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(start = 12.dp, end = if (searchQuery.isNotEmpty()) 0.dp else 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Search,
                            contentDescription = if (isEn) "Search" else "Cari",
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier.weight(1f),
                            contentAlignment = Alignment.CenterStart
                        ) {
                            if (searchQuery.isEmpty()) {
                                Text(
                                    text = if (isEn) "Search name, NIK, NISN, class, address..."
                                    else "Cari nama, NIK, NISN, kelas, alamat...",
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            BasicTextField(
                                value = searchQuery,
                                onValueChange = { viewModel.setStudentSearchQuery(it) },
                                singleLine = true,
                                textStyle = TextStyle(
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 12.5.sp,
                                    lineHeight = 16.sp,
                                    fontWeight = FontWeight.Medium
                                ),
                                cursorBrush = SolidColor(MaterialTheme.colorScheme.primary),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("input_student_search")
                            )
                        }
                        if (searchQuery.isNotEmpty()) {
                            IconButton(onClick = { viewModel.setStudentSearchQuery("") }) {
                                Icon(
                                    imageVector = Icons.Default.Clear,
                                    contentDescription = if (isEn) "Clear" else "Hapus",
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }

                // Info Count & Cetak Kartu QR Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEn) "Total: ${filteredStudents.size} Students" else "Total: ${filteredStudents.size} Anak Asuh",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = schoolProfile.shortName.ifBlank { if (isEn) "School" else "Sekolah" },
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (!medicalOnlyMode) {
                        FilledTonalButton(
                            onClick = {
                                TopOnAdManager.onUserActionClick(context)
                                showCardGeneratorSheet = true
                            },
                            enabled = students.isNotEmpty(),
                            shape = RoundedCornerShape(10.dp),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                            modifier = Modifier.testTag("btn_open_card_generator")
                        ) {
                            Icon(
                                imageVector = Icons.Default.QrCode2,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = if (isEn) "Print Cards" else "Cetak Kartu",
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (filteredStudents.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.People,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.4f),
                                modifier = Modifier.size(44.dp)
                            )
                            Text(
                                text = if (isEn) {
                                    if (searchQuery.isNotBlank()) "No students match that search." else "No students recorded yet."
                                } else {
                                    if (searchQuery.isNotBlank()) "Tidak ada anak asuh dengan nama tersebut." else "Belum ada data anak asuh."
                                },
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(start = 10.dp, end = 10.dp, top = 2.dp, bottom = 80.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val showSectionHeaders = claimedFilteredStudents.isNotEmpty() && otherFilteredStudents.isNotEmpty()
                        if (showSectionHeaders) {
                            item(key = "section_claimed_students_header") {
                                Text(
                                    text = if (isEn) {
                                        "My Foster Students (${claimedFilteredStudents.size})"
                                    } else {
                                        "Anak Asuh Saya (${claimedFilteredStudents.size})"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier
                                        .padding(horizontal = 4.dp, vertical = 2.dp)
                                        .testTag("header_claimed_students")
                                )
                            }
                        }
                        items(claimedFilteredStudents, key = { it.id }) { student ->
                            val studentRecordsCount = records.count { it.studentId == student.id }
                            val latestMengaji = remember(mengajiRecords, student) {
                                MengajiHelper.latestRecordForStudent(mengajiRecords, student)
                            }
                            val canEditRow = canEditStudent(student)
                            CompactStudentCardItem(
                                student = student,
                                treatmentCount = studentRecordsCount,
                                latestMengajiLabel = if (medicalOnlyMode) null else latestMengaji?.let { MengajiHelper.formatCompactPosition(it) },
                                isClaimedByMe = true,
                                onEditClick = if (!canEditRow) {
                                    null
                                } else {
                                    {
                                        TopOnAdManager.onUserActionClick(context)
                                        studentToEdit = student
                                    }
                                },
                                onClick = {
                                    TopOnAdManager.onUserActionClick(context)
                                    selectedStudentForDetail = student
                                }
                            )
                        }
                        if (showSectionHeaders) {
                            item(key = "section_other_students_header") {
                                Text(
                                    text = if (isEn) {
                                        "Other Students (${otherFilteredStudents.size})"
                                    } else {
                                        "Anak Asuh Lainnya (${otherFilteredStudents.size})"
                                    },
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier
                                        .padding(start = 4.dp, end = 4.dp, top = 6.dp, bottom = 2.dp)
                                        .testTag("header_other_students")
                                )
                            }
                        }
                        items(otherFilteredStudents, key = { it.id }) { student ->
                            val studentRecordsCount = records.count { it.studentId == student.id }
                            val latestMengaji = remember(mengajiRecords, student) {
                                MengajiHelper.latestRecordForStudent(mengajiRecords, student)
                            }
                            val canEditRow = canEditStudent(student)
                            CompactStudentCardItem(
                                student = student,
                                treatmentCount = studentRecordsCount,
                                latestMengajiLabel = if (medicalOnlyMode) null else latestMengaji?.let { MengajiHelper.formatCompactPosition(it) },
                                isClaimedByMe = false,
                                onEditClick = if (!canEditRow) {
                                    null
                                } else {
                                    {
                                        TopOnAdManager.onUserActionClick(context)
                                        studentToEdit = student
                                    }
                                },
                                onClick = {
                                    TopOnAdManager.onUserActionClick(context)
                                    selectedStudentForDetail = student
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showAddStudentDialog) {
        val activeSchoolCode = schoolProfile.tenantCode.ifBlank { "SRT1-KDR" }
        AddStudentDialog(
            activeSchoolId = activeSchoolCode,
            onDismiss = { showAddStudentDialog = false },
            onConfirmStudentWithPhoto = { newStudent, pickedPhotoUri, _ ->
                TopOnAdManager.onUserActionClick(context)
                viewModel.addStudent(
                    name = newStudent.name,
                    nis = newStudent.nis,
                    gender = newStudent.gender,
                    age = newStudent.age,
                    dormitory = newStudent.dormitory,
                    classGrade = newStudent.classGrade,
                    allergies = newStudent.allergies,
                    bloodType = newStudent.bloodType,
                    emergencyContact = newStudent.emergencyContact,
                    specialNotes = newStudent.specialNotes,
                    nik = newStudent.nik,
                    noKk = newStudent.noKk,
                    birthPlace = newStudent.birthPlace,
                    birthDate = newStudent.birthDate,
                    motherName = newStudent.motherName,
                    address = newStudent.address,
                    district = newStudent.district,
                    roomNumber = newStudent.roomNumber,
                    jenjang = newStudent.jenjang,
                    parentPhone = newStudent.parentPhone,
                    onCreated = { inserted ->
                        if (pickedPhotoUri != null) {
                            viewModel.uploadStudentProfilePhoto(inserted, pickedPhotoUri) { _, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                    }
                )
                showAddStudentDialog = false
            }
        )
    }

    studentToEdit?.let { editingStudent ->
        val activeSchoolCode = schoolProfile.tenantCode.ifBlank { "SRT1-KDR" }
        AddStudentDialog(
            initialStudent = editingStudent,
            activeSchoolId = activeSchoolCode,
            onDismiss = { studentToEdit = null },
            onConfirmStudentWithPhoto = { updated, pickedPhotoUri, removePhoto ->
                TopOnAdManager.onUserActionClick(context)
                viewModel.updateStudent(updated) {
                    Toast.makeText(
                        context,
                        if (isEn) "Profile for ${updated.name} updated!" else "Data ${updated.name} berhasil diperbarui!",
                        Toast.LENGTH_SHORT
                    ).show()
                    when {
                        pickedPhotoUri != null -> {
                            viewModel.uploadStudentProfilePhoto(updated, pickedPhotoUri) { _, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                        removePhoto -> {
                            viewModel.removeStudentProfilePhoto(updated)
                        }
                    }
                }
                studentToEdit = null
            }
        )
    }

    selectedStudentForDetail?.let { selected ->
        val student = students.firstOrNull { it.id == selected.id } ?: selected
        val canEditDetail = canEditStudent(student)
        val studentHistory = records.filter { it.studentId == student.id }
        val studentMengaji = MengajiHelper.recordsForStudent(mengajiRecords, student)
        StudentDetailDialog(
            student = student,
            studentRecords = studentHistory,
            schoolProfile = schoolProfile,
            waliName = waliName,
            mengajiRecords = if (medicalOnlyMode) emptyList() else studentMengaji,
            christianWorshipRecords = if (medicalOnlyMode) emptyList() else christianWorshipRecords,
            hinduWorshipRecords = if (medicalOnlyMode) emptyList() else hinduWorshipRecords,
            fastingRecords = if (medicalOnlyMode) emptyList() else fastingRecords,
            sholatRecords = if (medicalOnlyMode) emptyList() else sholatRecords,
            haidRecords = if (medicalOnlyMode) emptyList() else haidRecords,
            pelanggaranRecords = if (medicalOnlyMode) emptyList() else pelanggaranRecords,
            pelanggaranLogs = if (medicalOnlyMode) emptyList() else pelanggaranLogs,
            pelanggaranRuleSpecs = allPelanggaranRuleSpecsForLookup,
            currentUsername = currentUsername,
            isAdminUser = currentUserRole == com.example.ui.UserRole.ADMIN || currentUserRole == com.example.ui.UserRole.SUPERADMIN,
            userRole = currentUserRole,
            isAnakAdminSekolah = isAnakAdminSekolah,
            studentHomeProfile = studentHomeProfiles[student.id],
            onSaveStudentHomeProfile = { updated, cb -> viewModel.saveStudentHomeProfile(updated, cb) },
            studentBaselineAssessment = studentBaselineAssessments[student.id],
            onToggleStudentBaselineAccess = { stId, unlocked, cb -> viewModel.setStudentBaselineAccess(stId, unlocked, cb) },
            onSaveStudentBaselineRisk = { stId, lvl, note, cb -> viewModel.saveStudentBaselineRisk(stId, lvl, note, cb) },
            portfolioDataProvider = { target -> viewModel.buildStudentPortfolioData(target, medicalOnlyMode = medicalOnlyMode) },
            allowedTabs = if (medicalOnlyMode) {
                listOf(com.example.ui.dialogs.StudentDetailTab.BIODATA, com.example.ui.dialogs.StudentDetailTab.BEROBAT)
            } else {
                com.example.ui.dialogs.StudentDetailTab.entries
            },
            allowCardQr = !medicalOnlyMode,
            isPetugasKesehatan = isPetugasKesehatan,
            onInputMengaji = if (medicalOnlyMode) null else { target ->
                selectedStudentForDetail = null
                studentForMengajiInput = target
            },
            onInputChristianWorship = if (medicalOnlyMode) null else { target ->
                selectedStudentForDetail = null
                studentForChristianWorshipInput = target
            },
            onInputHinduWorship = if (medicalOnlyMode) null else { target ->
                selectedStudentForDetail = null
                studentForHinduWorshipInput = target
            },
            onPrintKartuMengaji = if (medicalOnlyMode) null else { target ->
                selectedStudentForDetail = null
                studentForKartuMengaji = target
            },
            onEditStudent = if (!canEditDetail) null else { toEdit ->
                selectedStudentForDetail = null
                studentToEdit = toEdit
            },
            onDeleteMengajiRecord = if (medicalOnlyMode) null else { rec -> viewModel.deleteMengajiRecord(rec) },
            onDeleteChristianWorshipRecord = if (medicalOnlyMode) null else { rec -> viewModel.deleteChristianWorshipRecord(rec) },
            onDeleteHinduWorshipRecord = if (medicalOnlyMode) null else { rec -> viewModel.deleteHinduWorshipRecord(rec) },
            onDeleteMedicalRecord = { rec -> viewModel.deleteRecord(rec) },
            onDeleteFastingRecord = if (medicalOnlyMode) null else { rec -> viewModel.deleteFastingRecord(rec) },
            onDeleteSholatRecord = if (medicalOnlyMode) null else { rec -> viewModel.deleteSholatRecord(rec) },
            onInputPelanggaran = if (medicalOnlyMode) null else { target ->
                selectedStudentForDetail = null
                pelanggaranRecordToEdit = null
                pelanggaranPreselectedRuleCode = null
                studentForPelanggaranInput = target
            },
            onInputReward = if (medicalOnlyMode) null else { target ->
                selectedStudentForDetail = null
                pelanggaranRecordToEdit = null
                pelanggaranPreselectedRuleCode = "K-01"
                studentForPelanggaranInput = target
            },
            onEditPelanggaranRecord = if (medicalOnlyMode) null else { rec ->
                selectedStudentForDetail = null
                pelanggaranRecordToEdit = rec
                pelanggaranPreselectedRuleCode = null
                studentForPelanggaranInput = student
            },
            onDeletePelanggaranRecord = if (medicalOnlyMode) null else { rec ->
                viewModel.deletePelanggaranRecord(rec) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onLinkPelanggaranToKonseling = if (medicalOnlyMode) null else { rec ->
                viewModel.linkPelanggaranToKonseling(rec) { _, msg, _ ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            isUploadingPhoto = isUploadingStudentPhoto,
            onUploadStudentPhoto = if (!canEditDetail) null else { target, uri, cb ->
                viewModel.uploadStudentProfilePhoto(target, uri, cb)
            },
            onRemoveStudentPhoto = if (!canEditDetail) null else { target, cb ->
                viewModel.removeStudentProfilePhoto(target, cb)
            },
            onDismiss = { selectedStudentForDetail = null }
        )
    }

    studentForPelanggaranInput?.let { target ->
        com.example.ui.dialogs.PelanggaranInputSheet(
            students = students,
            existingRecords = pelanggaranRecords,
            initialStudent = target,
            recordToEdit = pelanggaranRecordToEdit,
            preselectedRuleCode = pelanggaranPreselectedRuleCode,
            currentUsername = currentUsername,
            currentWaliName = waliName,
            availableRules = activePelanggaranRuleSpecs,
            allRulesForLookup = allPelanggaranRuleSpecsForLookup,
            onDismiss = {
                studentForPelanggaranInput = null
                pelanggaranRecordToEdit = null
                pelanggaranPreselectedRuleCode = null
            },
            onSaveWithCustomPoints = { st, ruleCode, title, chronology, location, witnesses, evidenceUri, initialHandling, followUp, incidentDate, isConf, escalateNow, parentNotified, existing, customPts ->
                viewModel.savePelanggaranRecord(
                    student = st,
                    ruleCode = ruleCode,
                    title = title,
                    chronology = chronology,
                    location = location,
                    witnesses = witnesses,
                    evidenceLocalUri = evidenceUri,
                    initialHandlingNote = initialHandling,
                    followUpActions = followUp,
                    incidentDate = incidentDate,
                    isConfidential = isConf,
                    escalateNow = escalateNow,
                    parentNotified = parentNotified,
                    existingRecord = existing,
                    customPointsOverride = customPts
                ) { ok, msg, _ ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    if (ok) {
                        studentForPelanggaranInput = null
                        pelanggaranRecordToEdit = null
                        pelanggaranPreselectedRuleCode = null
                    }
                }
            }
        )
    }

    studentForMengajiInput?.let { target ->
        InputMengajiDialog(
            students = students,
            mengajiRecords = mengajiRecords,
            initialStudent = target,
            onSave = { st, dateMillis, bookType, jilidOrJuz, pageOrVerse, fluencyStatus, notes, existingId ->
                viewModel.saveMengajiRecord(
                    student = st,
                    sessionDate = dateMillis,
                    bookType = bookType,
                    jilidOrJuz = jilidOrJuz,
                    pageOrVerse = pageOrVerse,
                    fluencyStatus = fluencyStatus,
                    notes = notes,
                    existingRecordId = existingId
                ) { _, _ ->
                    Toast.makeText(
                        context,
                        if (isEn) {
                            "Mengaji saved for ${st.name}: $jilidOrJuz • $pageOrVerse"
                        } else {
                            "Setoran mengaji ${st.name} tersimpan: $jilidOrJuz • $pageOrVerse"
                        },
                        Toast.LENGTH_SHORT
                    ).show()
                }
                studentForMengajiInput = null
            },
            onDismiss = { studentForMengajiInput = null }
        )
    }

    studentForKartuMengaji?.let { target ->
        KartuMengajiSheet(
            students = students,
            mengajiRecords = mengajiRecords,
            schoolProfile = schoolProfile,
            waliName = waliName,
            initialStudent = target,
            onOpenInputForStudent = { st ->
                studentForKartuMengaji = null
                studentForMengajiInput = st
            },
            onDismiss = { studentForKartuMengaji = null }
        )
    }

    studentForChristianWorshipInput?.let { target ->
        val christianStudentsList = remember(students, currentUserRole, currentUsername, waliName) {
            val base = students.filter { StudentReligionHelper.isChristian(it) }
                .distinctBy { it.id }
            if (currentUserRole == com.example.ui.UserRole.WALI) {
                TandemWaliHelper.sortStudentsClaimedFirst(base, currentUsername, waliName)
            } else {
                base
            }
        }
        val canManageClaim = currentUserRole == com.example.ui.UserRole.ADMIN ||
            currentUserRole == com.example.ui.UserRole.SUPERADMIN
        InputChristianWorshipDialog(
            christianStudents = christianStudentsList,
            initialTab = 0,
            defaultActivityType = ChristianWorshipRecord.TYPE_DOA_PAGI,
            targetStudent = target,
            isSaving = isSavingChristianWorship,
            canManageClaim = canManageClaim,
            onOpenClaimChristian = {},
            onSaveTaggedPhotos = { pickedStudents, activityType, activityDate, title, notes, imageUris ->
                viewModel.saveChristianWorshipActivities(
                    students = pickedStudents,
                    activityType = activityType,
                    activityDate = activityDate,
                    title = title,
                    notes = notes,
                    imageUris = imageUris
                ) { ok, msg, _ ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    if (ok) studentForChristianWorshipInput = null
                }
            },
            onSaveBatch = { pickedStudents, activityType, activityDate, title, notes ->
                viewModel.saveChristianWorshipBatch(
                    students = pickedStudents,
                    activityType = activityType,
                    activityDate = activityDate,
                    title = title,
                    notes = notes
                ) { savedCount, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    if (savedCount > 0) studentForChristianWorshipInput = null
                }
            },
            onDismiss = { studentForChristianWorshipInput = null }
        )
    }

    studentForHinduWorshipInput?.let { target ->
        val hinduStudentsList = remember(students, currentUserRole, currentUsername, waliName) {
            val base = students.filter { StudentReligionHelper.isHindu(it) }
                .distinctBy { it.id }
            if (currentUserRole == com.example.ui.UserRole.WALI) {
                TandemWaliHelper.sortStudentsClaimedFirst(base, currentUsername, waliName)
            } else {
                base
            }
        }
        val canManageClaim = currentUserRole == com.example.ui.UserRole.ADMIN ||
            currentUserRole == com.example.ui.UserRole.SUPERADMIN
        InputHinduWorshipDialog(
            hinduStudents = hinduStudentsList,
            initialTab = 0,
            defaultActivityType = HinduWorshipRecord.TYPE_TRI_SANDHYA_PAGI,
            targetStudent = target,
            isSaving = isSavingHinduWorship,
            canManageClaim = canManageClaim,
            onOpenClaimHindu = {},
            onSaveTaggedPhotos = { pickedStudents, activityType, activityDate, title, notes, imageUris ->
                viewModel.saveHinduWorshipActivities(
                    students = pickedStudents,
                    activityType = activityType,
                    activityDate = activityDate,
                    title = title,
                    notes = notes,
                    imageUris = imageUris
                ) { ok, msg, _ ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    if (ok) studentForHinduWorshipInput = null
                }
            },
            onSaveBatch = { pickedStudents, activityType, activityDate, title, notes ->
                viewModel.saveHinduWorshipBatch(
                    students = pickedStudents,
                    activityType = activityType,
                    activityDate = activityDate,
                    title = title,
                    notes = notes
                ) { savedCount, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    if (savedCount > 0) studentForHinduWorshipInput = null
                }
            },
            onDismiss = { studentForHinduWorshipInput = null }
        )
    }

    if (showCardGeneratorSheet) {
        StudentCardGeneratorSheet(
            students = students,
            schoolProfile = schoolProfile,
            onDismiss = { showCardGeneratorSheet = false }
        )
    }
}

@Composable
fun CompactStudentCardItem(
    student: ChildStudent,
    treatmentCount: Int,
    latestMengajiLabel: String? = null,
    isClaimedByMe: Boolean = false,
    onEditClick: (() -> Unit)? = null,
    onClick: () -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("card_student_${student.id}"),
        shape = RoundedCornerShape(10.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Student Portrait Avatar
            com.example.ui.components.StudentAvatar(
                name = student.name,
                gender = student.gender,
                size = 40.dp,
                photoUrl = student.photoUrl,
                photoFallbackUrl = student.photoFallbackUrl
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(end = 8.dp)
            ) {
                // Name & Gender Row - adaptive and flexible without squishing
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = student.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.5.sp,
                        lineHeight = 17.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    val isMale = StudentClassifier.isMaleStudent(student)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                if (isMale) Color(0xFFE0F2FE) else Color(0xFFFCE7F3)
                            )
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isMale) "Putra" else "Putri",
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isMale) Color(0xFF0284C7) else Color(0xFFDB2777),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = buildString {
                        if (student.jenjang.isNotBlank()) append("${student.jenjang} • ")
                        append("${student.classGrade} • ${student.dormitory}")
                        if (student.roomNumber.isNotBlank()) append(" (${student.roomNumber})")
                    },
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (student.nik.isNotBlank() || student.nis.isNotBlank()) {
                    Text(
                        text = buildString {
                            if (student.nik.isNotBlank()) append("NIK: ${student.nik}")
                            if (student.nik.isNotBlank() && student.nis.isNotBlank()) append(" • ")
                            if (student.nis.isNotBlank()) append("NISN: ${student.nis}")
                        },
                        fontSize = 10.sp,
                        fontFamily = androidx.compose.ui.text.font.FontFamily.Monospace,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                if (student.district.isNotBlank()) {
                    Text(
                        text = if (isEn) "District: Kec. ${student.district}" else "Kecamatan: ${student.district}",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 1.dp)
                    )
                }

                if (!latestMengajiLabel.isNullOrBlank()) {
                    Text(
                        text = if (isEn) "Mengaji: $latestMengajiLabel" else "Mengaji: $latestMengajiLabel",
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF047857),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(top = 1.dp)
                    )
                }

                if (student.allergies.isNotBlank() && !student.allergies.equals("Tidak ada", ignoreCase = true)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.error,
                            modifier = Modifier.size(11.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (isEn) "Allergy: ${student.allergies}" else "Alergi: ${student.allergies}",
                            fontSize = 10.sp,
                            color = MaterialTheme.colorScheme.error,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (onEditClick != null) {
                IconButton(
                    onClick = onEditClick,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("btn_edit_student_${student.id}")
                ) {
                    Icon(
                        imageVector = Icons.Default.Edit,
                        contentDescription = if (isEn) "Edit Student Data" else "Edit Data Anak Asuh",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Compact Counter Pill + Claimed Badge stacked slimly
            Column(
                modifier = Modifier.width(IntrinsicSize.Max),
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.08f))
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "$treatmentCount",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.primary
                        )
                        Text(
                            text = if (isEn) "Visits" else "Berobat",
                            fontSize = 9.sp,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
                if (isClaimedByMe) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFDCFCE7))
                            .padding(horizontal = 5.dp, vertical = 2.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (isEn) "Mine" else "Binaan Saya",
                            fontSize = 8.5.sp,
                            lineHeight = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF15803D),
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }
    }
}
