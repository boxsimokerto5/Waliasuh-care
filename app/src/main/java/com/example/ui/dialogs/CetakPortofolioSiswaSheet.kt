package com.example.ui.dialogs

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContactPhone
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.NightlightRound
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.FastingJenjangHelper
import com.example.ui.components.ConfigureEdgeToEdgeDialogWindow
import com.example.ui.components.StudentAvatar
import com.example.ui.components.rememberEdgeToEdgeDialogSafeInsets
import com.example.util.PortfolioPeriod
import com.example.util.StudentPortfolioData
import com.example.util.StudentPortfolioOptions
import com.example.util.StudentPortfolioPdfGenerator
import com.example.util.i18n.LocalAppStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class PortfolioExportAction {
    PREVIEW,
    PRINT,
    SHARE
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CetakPortofolioSiswaSheet(
    portfolioData: StudentPortfolioData,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val isEn = s.isEnglish
    val scope = rememberCoroutineScope()
    val safeInsets = rememberEdgeToEdgeDialogSafeInsets()

    val student = portfolioData.student
    val navyColor = Color(0xFF0F2A4A)
    val tealColor = Color(0xFF0F766E)
    val isMedicalOnly = portfolioData.medicalOnlyMode

    var selectedPeriod by remember { mutableStateOf(PortfolioPeriod.SEMESTER) }
    var includeSummary by remember { mutableStateOf(true) }
    var includeMedical by remember { mutableStateOf(true) }
    var includeWorship by remember { mutableStateOf(!isMedicalOnly) }
    var includeFasting by remember { mutableStateOf(!isMedicalOnly && portfolioData.isMuslim) }
    var includeHaid by remember { mutableStateOf(false) }
    var includeActivityAttendance by remember { mutableStateOf(!isMedicalOnly) }
    var includeDiscipline by remember { mutableStateOf(!isMedicalOnly) }
    var includeCounseling by remember { mutableStateOf(false) }
    var includeParentVisits by remember { mutableStateOf(!isMedicalOnly) }
    var includeHomeVisits by remember { mutableStateOf(!isMedicalOnly) }
    var includeSavings by remember { mutableStateOf(!isMedicalOnly && portfolioData.canAccessSavings) }
    var includeContacts by remember { mutableStateOf(!isMedicalOnly) }

    var hideSensitiveIds by remember { mutableStateOf(true) }
    var hideConfidentialDiscipline by remember { mutableStateOf(true) }
    var waliNote by remember { mutableStateOf("") }
    var principalName by remember {
        mutableStateOf(portfolioData.schoolProfile.adminName.trim().ifBlank { "" })
    }
    var activeExport by remember { mutableStateOf<PortfolioExportAction?>(null) }

    val filteredPreview = remember(portfolioData, selectedPeriod) {
        portfolioData.filteredByPeriod(selectedPeriod)
    }

    val selectedCount = remember(
        includeSummary,
        includeMedical,
        includeWorship,
        includeFasting,
        includeHaid,
        includeActivityAttendance,
        includeDiscipline,
        includeCounseling,
        includeParentVisits,
        includeHomeVisits,
        includeSavings,
        includeContacts,
        isMedicalOnly,
        portfolioData
    ) {
        var count = 1 // Mandatory Data Siswa
        if (includeSummary) count++
        if (includeMedical) count++
        if (!isMedicalOnly) {
            if (includeWorship) count++
            if (portfolioData.isMuslim && includeFasting) count++
            if (portfolioData.isMuslim && portfolioData.isFemale && includeHaid) count++
            if (includeActivityAttendance) count++
            if (includeDiscipline) count++
            if (portfolioData.canAccessCounseling && includeCounseling) count++
            if (includeParentVisits) count++
            if (includeHomeVisits) count++
            if (portfolioData.canAccessSavings && includeSavings) count++
            if (includeContacts) count++
        }
        count
    }

    fun buildOptions(): StudentPortfolioOptions = StudentPortfolioOptions(
        includeStudentData = true,
        includeSummary = includeSummary,
        includeMedical = includeMedical,
        includeWorship = !isMedicalOnly && includeWorship,
        includeFasting = !isMedicalOnly && portfolioData.isMuslim && includeFasting,
        includeHaid = !isMedicalOnly && portfolioData.isMuslim && portfolioData.isFemale && includeHaid,
        includeActivityAttendance = !isMedicalOnly && includeActivityAttendance,
        includeDiscipline = !isMedicalOnly && includeDiscipline,
        includeCounseling = !isMedicalOnly && portfolioData.canAccessCounseling && includeCounseling,
        includeParentVisits = !isMedicalOnly && includeParentVisits,
        includeHomeVisits = !isMedicalOnly && includeHomeVisits,
        includeSavings = !isMedicalOnly && portfolioData.canAccessSavings && includeSavings,
        includeContactsAndExpectations = !isMedicalOnly && includeContacts,
        hideSensitiveIds = hideSensitiveIds,
        hideConfidentialDiscipline = hideConfidentialDiscipline,
        period = selectedPeriod,
        waliNote = waliNote.trim(),
        principalName = principalName.trim()
    )

    fun exportPdf(action: PortfolioExportAction) {
        if (activeExport != null) return
        activeExport = action
        val options = buildOptions()
        scope.launch {
            val file = withContext(Dispatchers.IO) {
                StudentPortfolioPdfGenerator.generatePortfolioPdf(context, portfolioData, options)
            }
            activeExport = null
            if (file == null || !file.exists()) {
                Toast.makeText(
                    context,
                    if (isEn) "Failed to generate portfolio PDF." else "Gagal membuat file PDF portofolio.",
                    Toast.LENGTH_SHORT
                ).show()
                return@launch
            }
            when (action) {
                PortfolioExportAction.PREVIEW -> StudentPortfolioPdfGenerator.openPortfolioPdf(context, file)
                PortfolioExportAction.PRINT -> StudentPortfolioPdfGenerator.printPortfolioPdf(context, file, student.name)
                PortfolioExportAction.SHARE -> StudentPortfolioPdfGenerator.sharePortfolioPdf(
                    context,
                    file,
                    student.name,
                    portfolioData.schoolProfile.schoolName
                )
            }
        }
    }

    Dialog(
        onDismissRequest = { if (activeExport == null) onDismiss() },
        properties = DialogProperties(
            usePlatformDefaultWidth = false,
            decorFitsSystemWindows = false
        )
    ) {
        ConfigureEdgeToEdgeDialogWindow(
            lightStatusBars = false,
            lightNavigationBars = true,
            adjustSoftInput = true
        )

        Surface(
            modifier = Modifier.fillMaxSize(),
            color = MaterialTheme.colorScheme.background
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Navy App Bar
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                listOf(navyColor, Color(0xFF163A63), tealColor)
                            )
                        )
                        .windowInsetsPadding(safeInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))
                ) {
                    TopAppBar(
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = Color.Transparent,
                            titleContentColor = Color.White,
                            navigationIconContentColor = Color.White
                        ),
                        navigationIcon = {
                            IconButton(
                                onClick = { if (activeExport == null) onDismiss() },
                                modifier = Modifier.testTag("btn_portfolio_close")
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = if (isEn) "Back" else "Kembali"
                                )
                            }
                        },
                        title = {
                            Column {
                                Text(
                                    text = if (isEn) "Print Student Portfolio" else "Cetak Portofolio Siswa",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isEn) "Official A4 PDF • $selectedCount sections selected" else "PDF Resmi A4 • $selectedCount bagian dipilih",
                                    fontSize = 11.5.sp,
                                    color = Color.White.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    )
                }

                // Body
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .windowInsetsPadding(safeInsets.only(WindowInsetsSides.Horizontal)),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Compact Student Banner Card
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 600.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                StudentAvatar(
                                    name = student.name,
                                    gender = student.gender,
                                    size = 50.dp,
                                    photoUrl = student.photoUrl,
                                    photoFallbackUrl = student.photoFallbackUrl
                                )
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = student.name,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    val jenjang = FastingJenjangHelper.resolveJenjang(student)
                                    val meta = listOf(
                                        student.classGrade.ifBlank { "" },
                                        jenjang.ifBlank { "" },
                                        student.religion.ifBlank { "Islam" }
                                    ).filter { it.isNotBlank() }.joinToString(" • ")
                                    Text(
                                        text = meta,
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "NIS: ${student.nis.ifBlank { "-" }} • ${student.dormitory.ifBlank { "-" }}",
                                        fontSize = 11.sp,
                                        color = tealColor,
                                        fontWeight = FontWeight.Medium,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = navyColor.copy(alpha = 0.08f)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PictureAsPdf,
                                        contentDescription = null,
                                        tint = navyColor,
                                        modifier = Modifier
                                            .padding(10.dp)
                                            .size(22.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Period Selector
                    item {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 600.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = if (isEn) "Report Period" else "Periode Data Portofolio",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                PortfolioPeriod.entries.forEach { period ->
                                    val selected = period == selectedPeriod
                                    FilterChip(
                                        selected = selected,
                                        onClick = { selectedPeriod = period },
                                        label = {
                                            Text(
                                                text = period.label(isEn),
                                                fontSize = 12.sp,
                                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = navyColor,
                                            selectedLabelColor = Color.White
                                        ),
                                        modifier = Modifier.testTag("chip_portfolio_period_${period.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }

                    // Section Selection Header + Quick Presets
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 600.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (isEn) "Sections to Print" else "Pilih Bagian yang Dicetak",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            if (!isMedicalOnly) {
                                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = tealColor.copy(alpha = 0.12f),
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                includeSummary = true
                                                includeMedical = true
                                                includeWorship = true
                                                includeFasting = portfolioData.isMuslim
                                                includeActivityAttendance = true
                                                includeDiscipline = true
                                                includeParentVisits = true
                                                includeHomeVisits = true
                                                includeSavings = portfolioData.canAccessSavings
                                                includeContacts = true
                                            }
                                            .testTag("btn_portfolio_select_all")
                                    ) {
                                        Text(
                                            text = if (isEn) "Select All" else "Pilih Semua",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = tealColor,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.surfaceVariant,
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable {
                                                includeSummary = false
                                                includeMedical = false
                                                includeWorship = false
                                                includeFasting = false
                                                includeHaid = false
                                                includeActivityAttendance = false
                                                includeDiscipline = false
                                                includeCounseling = false
                                                includeParentVisits = false
                                                includeHomeVisits = false
                                                includeSavings = false
                                                includeContacts = false
                                            }
                                            .testTag("btn_portfolio_select_minimal")
                                    ) {
                                        Text(
                                            text = if (isEn) "Minimal" else "Minimal",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Checklist Card
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 600.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(modifier = Modifier.padding(vertical = 4.dp)) {
                                // MANDATORY LOCKED: DATA SISWA
                                PortfolioCheckRow(
                                    icon = Icons.Default.Person,
                                    iconTint = navyColor,
                                    title = if (isEn) "Student Identity Data" else "Data Identitas Siswa",
                                    subtitle = if (isEn) "Photo, full name, NIS, class, dorm, birth & family info" else "Foto, nama lengkap, NIS, kelas, asrama, TTL & data dasar",
                                    countBadge = if (isEn) "Required" else "Wajib",
                                    checked = true,
                                    locked = true,
                                    testTag = "chk_portfolio_student_data",
                                    onCheckedChange = {}
                                )
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                                PortfolioCheckRow(
                                    icon = Icons.Default.Insights,
                                    iconTint = Color(0xFF0284C7),
                                    title = if (isEn) "Development Summary (KPI)" else "Ringkasan Perkembangan (KPI)",
                                    subtitle = if (isEn) "Snapshot cards at the top of page 1" else "Kartu statistik ringkas di halaman utama",
                                    countBadge = null,
                                    checked = includeSummary,
                                    testTag = "chk_portfolio_summary",
                                    onCheckedChange = { includeSummary = it }
                                )
                                HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

                                PortfolioCheckRow(
                                    icon = Icons.Default.MedicalServices,
                                    iconTint = Color(0xFFDC2626),
                                    title = if (isEn) "Health & Medical History" else "Riwayat Kesehatan & Berobat",
                                    subtitle = if (isEn) "Clinic visits, diagnosis, treatment & follow-up" else "Kunjungan faskes, keluhan, diagnosa & status",
                                    countBadge = "${filteredPreview.medicalRecords.size} data",
                                    checked = includeMedical,
                                    testTag = "chk_portfolio_medical",
                                    onCheckedChange = { includeMedical = it }
                                )

                                if (!isMedicalOnly) {
                                    HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                    val worshipTitle = when {
                                        portfolioData.isChristian -> if (isEn) "Christian Worship & Devotion" else "Catatan Ibadah Kristen"
                                        portfolioData.isHindu -> if (isEn) "Hindu Worship & Dharma" else "Catatan Ibadah Hindu"
                                        else -> if (isEn) "Quran Reading & Prayer (Sholat)" else "Mengaji & Presensi Sholat"
                                    }
                                    val worshipSub = when {
                                        portfolioData.isChristian -> if (isEn) "Morning/evening prayer, church & verses" else "Doa pagi/malam, ke gereja, ayat hafalan"
                                        portfolioData.isHindu -> if (isEn) "Tri Sandhya, temple prayer, sloka & seva" else "Tri Sandhya, pura, sloka & seva"
                                        else -> if (isEn) "Book/juz fluency & 5 daily prayers" else "Capaian jilid/juz & disiplin sholat 5 waktu"
                                    }
                                    PortfolioCheckRow(
                                        icon = Icons.Default.MenuBook,
                                        iconTint = tealColor,
                                        title = worshipTitle,
                                        subtitle = worshipSub,
                                        countBadge = "${filteredPreview.worshipRecordCount} data",
                                        checked = includeWorship,
                                        testTag = "chk_portfolio_worship",
                                        onCheckedChange = { includeWorship = it }
                                    )

                                    if (portfolioData.isMuslim) {
                                        HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                        PortfolioCheckRow(
                                            icon = Icons.Default.NightlightRound,
                                            iconTint = Color(0xFFD97706),
                                            title = if (isEn) "Fasting Record (Puasa)" else "Catatan Ibadah Puasa",
                                            subtitle = if (isEn) "Sahur, iftar & full-day tracking" else "Rekap sahur, buka & ketuntasan puasa",
                                            countBadge = "${filteredPreview.fastingRecords.size} data",
                                            checked = includeFasting,
                                            testTag = "chk_portfolio_fasting",
                                            onCheckedChange = { includeFasting = it }
                                        )
                                    }

                                    if (portfolioData.isMuslim && portfolioData.isFemale) {
                                        HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                        PortfolioCheckRow(
                                            icon = Icons.Default.Favorite,
                                            iconTint = Color(0xFFBE185D),
                                            title = if (isEn) "Fiqh Haid Log (Private)" else "Catatan Fiqih Haid (Privat)",
                                            subtitle = if (isEn) "Off by default for privacy" else "Nonaktif secara default demi privasi siswi",
                                            countBadge = "${filteredPreview.haidRecords.size} data",
                                            checked = includeHaid,
                                            isPrivateBadge = true,
                                            testTag = "chk_portfolio_haid",
                                            onCheckedChange = { includeHaid = it }
                                        )
                                    }

                                    HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                    PortfolioCheckRow(
                                        icon = Icons.Default.EventAvailable,
                                        iconTint = Color(0xFF2563EB),
                                        title = if (isEn) "Activity Attendance" else "Kehadiran Kegiatan",
                                        subtitle = if (isEn) "Present, excused, sick & absent logs" else "Rekap hadir, izin, sakit & alfa kegiatan",
                                        countBadge = "${filteredPreview.activityAttendanceRecords.count { !it.isDeleted }} data",
                                        checked = includeActivityAttendance,
                                        testTag = "chk_portfolio_attendance",
                                        onCheckedChange = { includeActivityAttendance = it }
                                    )

                                    HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                    val discCount = filteredPreview.pelanggaranRecords.count {
                                        !it.isDeleted && (!hideConfidentialDiscipline || !it.isConfidential)
                                    }
                                    PortfolioCheckRow(
                                        icon = Icons.Default.Gavel,
                                        iconTint = Color(0xFF7C3AED),
                                        title = if (isEn) "Discipline & Appreciation" else "Kedisiplinan & Apresiasi",
                                        subtitle = if (isEn) "Violation points, rewards & coaching stage" else "Poin pelanggaran, kebaikan & tahap pembinaan",
                                        countBadge = "$discCount data",
                                        checked = includeDiscipline,
                                        testTag = "chk_portfolio_discipline",
                                        onCheckedChange = { includeDiscipline = it }
                                    )

                                    if (portfolioData.canAccessCounseling) {
                                        HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                        PortfolioCheckRow(
                                            icon = Icons.Default.Psychology,
                                            iconTint = Color(0xFF4F46E5),
                                            title = if (isEn) "Counseling Notes (Private)" else "Catatan Konseling (Privat)",
                                            subtitle = if (isEn) "Owner-only counseling & growth records" else "Catatan bimbingan khusus milik Wali Asuh",
                                            countBadge = "${filteredPreview.konselingRecords.size} data",
                                            checked = includeCounseling,
                                            isPrivateBadge = true,
                                            testTag = "chk_portfolio_counseling",
                                            onCheckedChange = { includeCounseling = it }
                                        )
                                    }

                                    HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                    PortfolioCheckRow(
                                        icon = Icons.Default.People,
                                        iconTint = Color(0xFF0D9488),
                                        title = if (isEn) "Parent Visit History" else "Riwayat Kunjungan Orang Tua",
                                        subtitle = if (isEn) "Check-in dates, visitor name & notes" else "Tanggal hadir, pengunjung & catatan kunjungan",
                                        countBadge = "${filteredPreview.visitRecords.size} data",
                                        checked = includeParentVisits,
                                        testTag = "chk_portfolio_visits",
                                        onCheckedChange = { includeParentVisits = it }
                                    )

                                    HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                    PortfolioCheckRow(
                                        icon = Icons.Default.Home,
                                        iconTint = Color(0xFF059669),
                                        title = if (isEn) "Home Visit Reports" else "Laporan Home Visit",
                                        subtitle = if (isEn) "Summary reports from family home visits" else "Ringkasan laporan kunjungan ke rumah siswa",
                                        countBadge = "${filteredPreview.homeVisitReports.count { !it.isDeleted }} data",
                                        checked = includeHomeVisits,
                                        testTag = "chk_portfolio_home_visits",
                                        onCheckedChange = { includeHomeVisits = it }
                                    )

                                    if (portfolioData.canAccessSavings) {
                                        HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                        PortfolioCheckRow(
                                            icon = Icons.Default.AccountBalanceWallet,
                                            iconTint = Color(0xFF15803D),
                                            title = if (isEn) "Student Savings Summary" else "Ringkasan Tabungan Siswa",
                                            subtitle = if (isEn) "Deposits, withdrawals & balance" else "Total setor, tarik & transaksi tabungan",
                                            countBadge = "${filteredPreview.tabunganTransactions.size} data",
                                            checked = includeSavings,
                                            testTag = "chk_portfolio_savings",
                                            onCheckedChange = { includeSavings = it }
                                        )
                                    }

                                    HorizontalDivider(modifier = Modifier.padding(horizontal = 14.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))
                                    PortfolioCheckRow(
                                        icon = Icons.Default.ContactPhone,
                                        iconTint = Color(0xFF334155),
                                        title = if (isEn) "Parent Contacts & Expectations" else "Kontak Ortu & Harapan Keluarga",
                                        subtitle = if (isEn) "Saved family contacts & character focus" else "Nomor kontak orang tua & harapan karakter",
                                        countBadge = "${filteredPreview.parentExpectations.size} harapan",
                                        checked = includeContacts,
                                        testTag = "chk_portfolio_contacts",
                                        onCheckedChange = { includeContacts = it }
                                    )
                                }
                            }
                        }
                    }

                    // Privacy Controls
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 600.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Shield,
                                        contentDescription = null,
                                        tint = tealColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (isEn) "Privacy Protection" else "Pengaturan Privasi Dokumen",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                        Text(
                                            text = if (isEn) "Mask NIK & Family Card (No. KK)" else "Sensor NIK & No. KK",
                                            fontSize = 12.5.sp,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = if (isEn) "Recommended when sharing PDF externally" else "Disarankan aktif jika file dibagikan keluar",
                                            fontSize = 11.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Switch(
                                        checked = hideSensitiveIds,
                                        onCheckedChange = { hideSensitiveIds = it },
                                        colors = SwitchDefaults.colors(checkedTrackColor = tealColor),
                                        modifier = Modifier.testTag("switch_portfolio_mask_ids")
                                    )
                                }
                                if (!isMedicalOnly) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f).padding(end = 8.dp)) {
                                            Text(
                                                text = if (isEn) "Hide Confidential Discipline Logs" else "Sembunyikan Pelanggaran Rahasia",
                                                fontSize = 12.5.sp,
                                                fontWeight = FontWeight.SemiBold
                                            )
                                            Text(
                                                text = if (isEn) "Exclude records marked confidential" else "Kecualikan catatan bertanda rahasia",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                        Switch(
                                            checked = hideConfidentialDiscipline,
                                            onCheckedChange = { hideConfidentialDiscipline = it },
                                            colors = SwitchDefaults.colors(checkedTrackColor = tealColor),
                                            modifier = Modifier.testTag("switch_portfolio_hide_conf_disc")
                                        )
                                    }
                                }
                            }
                        }
                    }

                    // Optional Official Notes & Principal Name
                    item {
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 600.dp),
                            shape = RoundedCornerShape(16.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Description,
                                        contentDescription = null,
                                        tint = navyColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (isEn) "Closing Note & Signature (Optional)" else "Catatan & Pengesahan (Opsional)",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                OutlinedTextField(
                                    value = waliNote,
                                    onValueChange = { if (it.length <= 500) waliNote = it },
                                    label = {
                                        Text(if (isEn) "Wali Asuh Evaluation Note" else "Catatan / Kesimpulan Wali Asuh")
                                    },
                                    placeholder = {
                                        Text(if (isEn) "Write strengths, progress or recommendations..." else "Tulis perkembangan menonjol atau saran pembinaan...")
                                    },
                                    minLines = 2,
                                    maxLines = 4,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_portfolio_wali_note")
                                )
                                OutlinedTextField(
                                    value = principalName,
                                    onValueChange = { if (it.length <= 80) principalName = it },
                                    label = {
                                        Text(if (isEn) "Principal / Head of School Name" else "Nama Kepala Sekolah / Pengesah")
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("input_portfolio_principal_name")
                                )
                            }
                        }
                    }

                    item { Spacer(modifier = Modifier.height(6.dp)) }
                }

                // Sticky Bottom Action Bar
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    color = MaterialTheme.colorScheme.surface,
                    shadowElevation = 8.dp,
                    border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .windowInsetsPadding(safeInsets.only(WindowInsetsSides.Bottom + WindowInsetsSides.Horizontal))
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = 600.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedButton(
                                onClick = { exportPdf(PortfolioExportAction.PREVIEW) },
                                enabled = activeExport == null,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_portfolio_preview_pdf")
                            ) {
                                if (activeExport == PortfolioExportAction.PREVIEW) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(if (isEn) "View" else "Lihat", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                }
                            }
                            OutlinedButton(
                                onClick = { exportPdf(PortfolioExportAction.SHARE) },
                                enabled = activeExport == null,
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("btn_portfolio_share_pdf")
                            ) {
                                if (activeExport == PortfolioExportAction.SHARE) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(5.dp))
                                    Text(if (isEn) "Share" else "Bagikan", fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
                                }
                            }
                            Button(
                                onClick = { exportPdf(PortfolioExportAction.PRINT) },
                                enabled = activeExport == null,
                                shape = RoundedCornerShape(12.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = navyColor, contentColor = Color.White),
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
                                modifier = Modifier
                                    .weight(1.35f)
                                    .testTag("btn_portfolio_print_pdf")
                            ) {
                                if (activeExport == PortfolioExportAction.PRINT) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(16.dp),
                                        strokeWidth = 2.dp,
                                        color = Color.White
                                    )
                                } else {
                                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(17.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        if (isEn) "Print PDF" else "Cetak PDF",
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1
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

@Composable
private fun PortfolioCheckRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    countBadge: String?,
    checked: Boolean,
    locked: Boolean = false,
    isPrivateBadge: Boolean = false,
    testTag: String,
    onCheckedChange: (Boolean) -> Unit
) {
    val navyColor = Color(0xFF0F2A4A)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !locked) { onCheckedChange(!checked) }
            .padding(horizontal = 12.dp, vertical = 9.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(iconTint.copy(alpha = 0.12f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(18.dp)
            )
        }
        Column(modifier = Modifier.weight(1f)) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                if (locked) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = navyColor
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(10.dp)
                            )
                            Text(
                                text = countBadge ?: "Wajib",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                } else if (countBadge != null) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isPrivateBadge) Color(0xFFFDF2F8) else MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = countBadge,
                            fontSize = 9.5.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isPrivateBadge) Color(0xFFBE185D) else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
            Text(
                text = subtitle,
                fontSize = 11.sp,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        if (locked) {
            Box(
                modifier = Modifier.size(48.dp),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = "Wajib dicetak",
                    tint = navyColor,
                    modifier = Modifier.size(22.dp)
                )
            }
        } else {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(checkedColor = navyColor)
            )
        }
    }
}
