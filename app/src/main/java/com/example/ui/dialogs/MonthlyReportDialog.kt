package com.example.ui.dialogs

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.PrimaryTabRow
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ChildStudent
import com.example.data.model.MedicalRecord
import com.example.data.model.SchoolProfile
import com.example.ui.components.PopupGradientHeader
import com.example.ui.components.PopupHeaderPalettes
import com.example.ui.theme.WaliPrimary
import com.example.util.DateUtils
import com.example.util.PdfReportGenerator
import com.example.util.TopOnAdManager
import com.example.util.i18n.LocalAppStrings
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyReportDialog(
    records: List<MedicalRecord>,
    students: List<ChildStudent>,
    waliName: String,
    schoolProfile: SchoolProfile = SchoolProfile(),
    onDismiss: () -> Unit
) {
    val s = LocalAppStrings.current
    val isEn = s.isEnglish
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val sheetSubtitle = schoolProfile.schoolName.trim().ifBlank {
        "Wali Asuh Care"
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
                    .widthIn(max = 640.dp)
            ) {
                PopupGradientHeader(
                    title = if (isEn) "Monthly Health Report" else "Laporan Bulanan Kesehatan",
                    subtitle = sheetSubtitle,
                    icon = Icons.Default.Assessment,
                    palette = PopupHeaderPalettes.WarmOrange,
                    onDismiss = onDismiss,
                    closeContentDescription = s.close,
                    closeTestTag = "btn_close_monthly_report"
                )
                MonthlyReportContent(
                    records = records,
                    students = students,
                    waliName = waliName,
                    schoolProfile = schoolProfile,
                    showCloseButton = true,
                    showHeader = false,
                    fillAvailableHeight = false,
                    onDismiss = onDismiss,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp)
                        .padding(top = 10.dp, bottom = 20.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthlyReportContent(
    records: List<MedicalRecord>,
    students: List<ChildStudent>,
    waliName: String,
    schoolProfile: SchoolProfile = SchoolProfile(),
    isPetugasKesehatan: Boolean = false,
    showCloseButton: Boolean = false,
    showHeader: Boolean = true,
    fillAvailableHeight: Boolean = true,
    onDismiss: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val isEn = s.isEnglish
    val currentCal = remember { Calendar.getInstance() }
    var selectedMonth by remember { mutableIntStateOf(currentCal.get(Calendar.MONTH)) }
    var selectedYear by remember { mutableIntStateOf(currentCal.get(Calendar.YEAR)) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showMonthlyPdfRewardDialog by remember { mutableStateOf(false) }

    val monthNames = remember(s.language) {
        if (isEn) {
            listOf(
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
            )
        } else {
            listOf(
                "Januari", "Februari", "Maret", "April", "Mei", "Juni",
                "Juli", "Agustus", "September", "Oktober", "November", "Desember"
            )
        }
    }

    val periodLabel = "${monthNames[selectedMonth]} $selectedYear"

    // Filter records for the selected month and year
    val monthRecords = remember(records, selectedMonth, selectedYear) {
        records.filter { record ->
            val timestamp = record.treatmentDate ?: record.planDate
            val cal = Calendar.getInstance().apply { timeInMillis = timestamp }
            cal.get(Calendar.MONTH) == selectedMonth && cal.get(Calendar.YEAR) == selectedYear
        }.sortedByDescending { it.treatmentDate ?: it.planDate }
    }

    // Key Statistics
    val totalStudents = students.size
    val totalVisits = monthRecords.size
    val uniqueSickStudents = monthRecords.map { it.studentId }.distinct().size
    val maleCount = monthRecords.count { it.studentDormitory.contains("Putra", ignoreCase = true) }
    val femaleCount = monthRecords.count { it.studentDormitory.contains("Putri", ignoreCase = true) }
    val tuntasCount = monthRecords.count { !it.needsControl }
    val kontrolCount = monthRecords.count { it.needsControl }

    val configuredFaskes = remember(schoolProfile) { schoolProfile.getAllFaskes() }
    val faskesCounts = remember(monthRecords, configuredFaskes) {
        configuredFaskes.map { faskesName ->
            faskesName to monthRecords.count {
                it.faskes.equals(faskesName, ignoreCase = true) || it.faskes.contains(faskesName, ignoreCase = true)
            }
        }
    }
    val matchedOtherCount = remember(monthRecords, configuredFaskes) {
        monthRecords.count { rec ->
            configuredFaskes.none { f -> rec.faskes.equals(f, ignoreCase = true) || rec.faskes.contains(f, ignoreCase = true) }
        }
    }

    val shiftPagiCount = monthRecords.count { it.escortName.contains("Pagi", ignoreCase = true) }
    val shiftSoreCount = monthRecords.count { it.escortName.contains("Sore", ignoreCase = true) }
    val shiftMalamCount = monthRecords.count { it.escortName.contains("Malam", ignoreCase = true) }

    val morbidityPct = if (totalStudents > 0) (uniqueSickStudents.toFloat() / totalStudents * 100).toInt() else 0

    // Top 5 Diagnoses
    val topDiagnoses = remember(monthRecords, s.language) {
        val countMap = mutableMapOf<String, Int>()
        monthRecords.forEach { r ->
            val raw = if (r.diagnosis.isNotBlank() && r.diagnosis != "-") r.diagnosis else r.complaint
            val clean = raw.split(",", ";", "/").firstOrNull()?.trim() ?: raw.trim()
            val key = if (clean.isBlank()) {
                if (isEn) "General Examination" else "Pemeriksaan Umum"
            } else {
                clean
            }
            countMap[key] = (countMap[key] ?: 0) + 1
        }
        countMap.entries.sortedByDescending { it.value }.take(5)
    }

    val activeSchoolTitle = schoolProfile.schoolName.trim().ifBlank {
        if (isPetugasKesehatan) {
            if (isEn) "School Health Unit" else "Unit Kesehatan Sekolah"
        } else {
            "Wali Asuh Care"
        }
    }

    // Text for WhatsApp Share
    val whatsappReportText = remember(monthRecords, periodLabel, waliName, totalStudents, schoolProfile, isPetugasKesehatan, s.language) {
        buildString {
            if (isEn) {
                appendLine("📋 *MONTHLY HEALTH RECAPITULATION REPORT*")
                if (isPetugasKesehatan) {
                    appendLine("*SCHOOL HEALTH UNIT — $activeSchoolTitle*")
                } else {
                    appendLine("*$activeSchoolTitle*")
                }
                appendLine("*Period:* $periodLabel")
                appendLine("━━━━━━━━━━━━━━━━━━━━━")
                appendLine("📊 *STATISTICS SUMMARY:*")
                appendLine("• Total Treatment Visits: $totalVisits Times")
                appendLine("• Sick Students: $uniqueSickStudents Students ($morbidityPct% of $totalStudents foster students)")
                appendLine("• Distribution: Asrama Putra: $maleCount | Asrama Putri: $femaleCount")
                appendLine("• Status: Recovered/Cleared: $tuntasCount | Needs Control: $kontrolCount")
                appendLine("")
                appendLine("🏥 *REFERRAL FASKES:*")
                faskesCounts.forEach { (name, count) ->
                    appendLine("• $name: $count visits/referrals")
                }
                if (matchedOtherCount > 0) {
                    appendLine("• Other Faskes: $matchedOtherCount referrals")
                }
                appendLine("")
                appendLine("🚗 *ESCORT OFFICER (SHIFT):*")
                appendLine("• Shift Pagi: $shiftPagiCount | Shift Sore: $shiftSoreCount | Shift Malam: $shiftMalamCount")
                appendLine("")
                if (topDiagnoses.isNotEmpty()) {
                    appendLine("🩺 *TOP DIAGNOSES:*")
                    topDiagnoses.forEachIndexed { i, entry ->
                        appendLine("${i + 1}. ${entry.key}: ${entry.value} cases")
                    }
                    appendLine("")
                }
                if (monthRecords.isNotEmpty()) {
                    appendLine("📝 *SICK STUDENTS LIST:*")
                    monthRecords.take(10).forEachIndexed { i, r ->
                        val tgl = r.treatmentDate?.let { DateUtils.formatShortDate(it) } ?: DateUtils.formatShortDate(r.planDate)
                        val diag = if (r.diagnosis.isNotBlank() && r.diagnosis != "-") r.diagnosis else r.complaint
                        appendLine("${i + 1}. $tgl - ${r.studentName} (${r.studentDormitory}): $diag")
                    }
                    if (monthRecords.size > 10) {
                        appendLine("... and ${monthRecords.size - 10} more visits recorded in the app.")
                    }
                    appendLine("")
                }
                val effectiveSigner = waliName.ifBlank { if (isPetugasKesehatan) "Health Officer" else "Wali Asuh" }
                if (isPetugasKesehatan) {
                    appendLine("👤 *Health Officer:* $effectiveSigner")
                } else {
                    appendLine("👤 *Person in Charge / Wali Asuh:* $effectiveSigner")
                }
                appendLine("🕒 *Printed Date:* ${DateUtils.formatFullDate(System.currentTimeMillis())}")
            } else {
                appendLine("📋 *LAPORAN REKAPITULASI KESEHATAN BULANAN*")
                if (isPetugasKesehatan) {
                    appendLine("*UNIT KESEHATAN SEKOLAH — $activeSchoolTitle*")
                } else {
                    appendLine("*$activeSchoolTitle*")
                }
                appendLine("*Periode:* $periodLabel")
                appendLine("━━━━━━━━━━━━━━━━━━━━━")
                appendLine("📊 *RINGKASAN STATISTIK:*")
                appendLine("• Total Kunjungan Berobat: $totalVisits Kali")
                appendLine("• Jumlah Siswa Sakit: $uniqueSickStudents Anak ($morbidityPct% dari $totalStudents anak asuh)")
                appendLine("• Distribusi: Asrama Putra: $maleCount | Asrama Putri: $femaleCount")
                appendLine("• Status: Sembuh/Tuntas: $tuntasCount | Perlu Kontrol: $kontrolCount")
                appendLine("")
                appendLine("🏥 *FASKES RUJUKAN:*")
                faskesCounts.forEach { (name, count) ->
                    appendLine("• $name: $count kunjungan/rujukan")
                }
                if (matchedOtherCount > 0) {
                    appendLine("• Faskes Lainnya: $matchedOtherCount rujukan")
                }
                appendLine("")
                appendLine("🚗 *PETUGAS PENGANTAR (SHIFT):*")
                appendLine("• Shift Pagi: $shiftPagiCount | Shift Sore: $shiftSoreCount | Shift Malam: $shiftMalamCount")
                appendLine("")
                if (topDiagnoses.isNotEmpty()) {
                    appendLine("🩺 *DIAGNOSA TERBANYAK:*")
                    topDiagnoses.forEachIndexed { i, entry ->
                        appendLine("${i + 1}. ${entry.key}: ${entry.value} kasus")
                    }
                    appendLine("")
                }
                if (monthRecords.isNotEmpty()) {
                    appendLine("📝 *DAFTAR ANAK SAKIT:*")
                    monthRecords.take(10).forEachIndexed { i, r ->
                        val tgl = r.treatmentDate?.let { DateUtils.formatShortDate(it) } ?: DateUtils.formatShortDate(r.planDate)
                        val diag = if (r.diagnosis.isNotBlank() && r.diagnosis != "-") r.diagnosis else r.complaint
                        appendLine("${i + 1}. $tgl - ${r.studentName} (${r.studentDormitory}): $diag")
                    }
                    if (monthRecords.size > 10) {
                        appendLine("... dan ${monthRecords.size - 10} kunjungan lainnya tercatat di aplikasi.")
                    }
                    appendLine("")
                }
                val effectiveSigner = waliName.ifBlank { if (isPetugasKesehatan) "Petugas Kesehatan" else "Wali Asuh" }
                if (isPetugasKesehatan) {
                    appendLine("👤 *Petugas Kesehatan:* $effectiveSigner")
                } else {
                    appendLine("👤 *Penanggung Jawab / Wali Asuh:* $effectiveSigner")
                }
                appendLine("🕒 *Tanggal Cetak:* ${DateUtils.formatFullDate(System.currentTimeMillis())}")
            }
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
                if (showHeader) {
                    // Header
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier.weight(1f).padding(end = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Assessment,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isEn) "Monthly Health Report" else "Laporan Bulanan Kesehatan",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = activeSchoolTitle,
                                    fontSize = 11.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        if (showCloseButton) {
                            IconButton(
                                onClick = onDismiss,
                                modifier = Modifier.size(48.dp).testTag("btn_close_monthly_report")
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = s.close,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                // Month / Year Selector Bar
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                    ),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = {
                                TopOnAdManager.onUserActionClick(context)
                                if (selectedMonth == 0) {
                                    selectedMonth = 11
                                    selectedYear--
                                } else {
                                    selectedMonth--
                                }
                            },
                            modifier = Modifier.size(32.dp).testTag("btn_prev_month")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = if (isEn) "Previous Month" else "Bulan Sebelumnya",
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                text = periodLabel,
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = if (isEn) {
                                    "${monthRecords.size} treatment visit records"
                                } else {
                                    "${monthRecords.size} catatan kunjungan berobat"
                                },
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }

                        IconButton(
                            onClick = {
                                TopOnAdManager.onUserActionClick(context)
                                if (selectedMonth == 11) {
                                    selectedMonth = 0
                                    selectedYear++
                                } else {
                                    selectedMonth++
                                }
                            },
                            modifier = Modifier.size(32.dp).testTag("btn_next_month")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                contentDescription = if (isEn) "Next Month" else "Bulan Berikutnya",
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Primary Tab Row
                PrimaryTabRow(
                    selectedTabIndex = selectedTab,
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    Tab(
                        selected = selectedTab == 0,
                        onClick = {
                            TopOnAdManager.onUserActionClick(context)
                            selectedTab = 0
                        },
                        text = { Text(if (isEn) "Summary" else "Ringkasan", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 1,
                        onClick = {
                            TopOnAdManager.onUserActionClick(context)
                            selectedTab = 1
                        },
                        text = { Text(if (isEn) "Cases (${monthRecords.size})" else "Daftar Kasus (${monthRecords.size})", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    )
                    Tab(
                        selected = selectedTab == 2,
                        onClick = {
                            TopOnAdManager.onUserActionClick(context)
                            selectedTab = 2
                        },
                        text = { Text(if (isEn) "WhatsApp Format" else "Format WhatsApp", fontSize = 12.sp, fontWeight = FontWeight.Bold) }
                    )
                }

                // Tab Content
                Box(
                    modifier = if (fillAvailableHeight) {
                        Modifier.fillMaxWidth().weight(1f)
                    } else {
                        Modifier.weight(1f, fill = false).heightIn(min = 200.dp, max = 400.dp)
                    }
                ) {
                    when (selectedTab) {
                        0 -> {
                            // Ringkasan & Statistik
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // 4 Key Metric Cards
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MetricBox(
                                        title = if (isEn) "Total Visits" else "Total Berobat",
                                        value = if (isEn) "$totalVisits Times" else "$totalVisits Kali",
                                        subtitle = if (isEn) "During $periodLabel" else "Selama $periodLabel",
                                        color = WaliPrimary,
                                        modifier = Modifier.weight(1f)
                                    )
                                    MetricBox(
                                        title = if (isEn) "Sick Students" else "Anak Sakit",
                                        value = if (isEn) "$uniqueSickStudents Students" else "$uniqueSickStudents Anak",
                                        subtitle = if (isEn) "$morbidityPct% of $totalStudents students" else "$morbidityPct% dari $totalStudents siswa",
                                        color = Color(0xFFEA580C),
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    MetricBox(
                                        title = "Asrama",
                                        value = "$maleCount Pa / $femaleCount Pi",
                                        subtitle = "Putra vs Putri",
                                        color = Color(0xFF2563EB),
                                        modifier = Modifier.weight(1f)
                                    )
                                    MetricBox(
                                        title = if (isEn) "Case Status" else "Status Kasus",
                                        value = if (isEn) "$tuntasCount Recovered" else "$tuntasCount Sembuh",
                                        subtitle = if (isEn) "$kontrolCount need control" else "$kontrolCount wajib kontrol",
                                        color = Color(0xFF16A34A),
                                        modifier = Modifier.weight(1f)
                                    )
                                }

                                // Top 5 Diagnoses
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = if (isEn) "🩺 Top Diagnoses / Complaints" else "🩺 Diagnosa / Keluhan Terbanyak",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )

                                        if (topDiagnoses.isEmpty()) {
                                            Text(
                                                text = if (isEn) "No illness complaints recorded this month." else "Tidak ada keluhan sakit tercatat di bulan ini.",
                                                fontSize = 11.sp,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        } else {
                                            topDiagnoses.forEach { entry ->
                                                val pct = if (totalVisits > 0) (entry.value.toFloat() / totalVisits) else 0f
                                                Column(modifier = Modifier.fillMaxWidth()) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween
                                                    ) {
                                                        Text(text = entry.key, fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                                                        Text(
                                                            text = if (isEn) "${entry.value} cases (${(pct * 100).toInt()}%)" else "${entry.value} kasus (${(pct * 100).toInt()}%)",
                                                            fontSize = 11.sp,
                                                            fontWeight = FontWeight.Bold,
                                                            color = MaterialTheme.colorScheme.primary
                                                        )
                                                    }
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    LinearProgressIndicator(
                                                        progress = { pct },
                                                        modifier = Modifier.fillMaxWidth().height(4.dp).clip(RoundedCornerShape(2.dp)),
                                                        color = MaterialTheme.colorScheme.primary,
                                                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }

                                // Faskes & Shift Breakdown
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Column(
                                        modifier = Modifier.padding(10.dp),
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = if (isEn) "🏥 Faskes & Escort Officer Distribution" else "🏥 Distribusi Faskes & Petugas Pengantar",
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.5.sp,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        val faskesText = buildString {
                                            append("• Faskes: ")
                                            append(faskesCounts.joinToString(" • ") { (name, cnt) -> "$name ($cnt)" })
                                            if (matchedOtherCount > 0) {
                                                append(if (isEn) " • Other ($matchedOtherCount)" else " • Lainnya ($matchedOtherCount)")
                                            }
                                        }
                                        Text(
                                            text = faskesText,
                                            fontSize = 11.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Text(
                                            text = if (isEn) {
                                                "• Escort Shift: Pagi ($shiftPagiCount) • Sore ($shiftSoreCount) • Malam ($shiftMalamCount)"
                                            } else {
                                                "• Shift Pengantar: Pagi ($shiftPagiCount) • Sore ($shiftSoreCount) • Malam ($shiftMalamCount)"
                                            },
                                            fontSize = 11.5.sp,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        1 -> {
                            // Daftar Kasus
                            if (monthRecords.isEmpty()) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(32.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isEn) {
                                            "Zero Cases: No foster students visited treatment this month."
                                        } else {
                                            "Kondisi Nihil: Tidak ada anak asuh yang berobat pada bulan ini."
                                        },
                                        fontSize = 12.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            } else {
                                LazyColumn(
                                    modifier = Modifier.fillMaxSize(),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    items(monthRecords, key = { it.id }) { r ->
                                        val dateStr = r.treatmentDate?.let { DateUtils.formatFullDate(it) }
                                            ?: DateUtils.formatFullDate(r.planDate)
                                        Card(
                                            colors = CardDefaults.cardColors(
                                                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f)
                                            ),
                                            shape = RoundedCornerShape(8.dp),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween
                                                ) {
                                                    Text(text = r.studentName, fontWeight = FontWeight.Bold, fontSize = 12.5.sp)
                                                    Text(
                                                        text = if (r.needsControl) {
                                                            if (isEn) "Needs Control" else "Perlu Kontrol"
                                                        } else {
                                                            if (isEn) "Cleared" else "Tuntas"
                                                        },
                                                        fontSize = 10.5.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        color = if (r.needsControl) MaterialTheme.colorScheme.error else Color(0xFF16A34A)
                                                    )
                                                }
                                                Text(
                                                    text = "$dateStr • ${r.studentDormitory} • ${r.faskes}",
                                                    fontSize = 10.5.sp,
                                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                                )
                                                Text(
                                                    text = if (isEn) {
                                                        "Complaint: ${r.complaint}${if (r.diagnosis.isNotBlank() && r.diagnosis != "-") " | Diagnosis: ${r.diagnosis}" else ""}"
                                                    } else {
                                                        "Keluhan: ${r.complaint}${if (r.diagnosis.isNotBlank() && r.diagnosis != "-") " | Diagnosa: ${r.diagnosis}" else ""}"
                                                    },
                                                    fontSize = 11.sp,
                                                    fontWeight = FontWeight.Medium
                                                )
                                                if (r.prescription.isNotBlank() && r.prescription != "-") {
                                                    Text(
                                                        text = if (isEn) "Medicine: ${r.prescription}" else "Obat: ${r.prescription}",
                                                        fontSize = 10.5.sp,
                                                        color = MaterialTheme.colorScheme.primary
                                                    )
                                                }
                                                if (r.escortName.isNotBlank()) {
                                                    Text(
                                                        text = if (isEn) "Escort: ${r.escortName}" else "Pengantar: ${r.escortName}",
                                                        fontSize = 10.sp,
                                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        2 -> {
                            // Format WhatsApp
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .verticalScroll(rememberScrollState()),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Card(
                                    colors = CardDefaults.cardColors(
                                        containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                                    ),
                                    shape = RoundedCornerShape(10.dp)
                                ) {
                                    Text(
                                        text = whatsappReportText,
                                        fontSize = 11.sp,
                                        fontFamily = FontFamily.Monospace,
                                        lineHeight = 15.sp,
                                        modifier = Modifier.padding(10.dp)
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                            clipboard.setPrimaryClip(
                                                ClipData.newPlainText(
                                                    if (isEn) "Monthly Report" else "Laporan Bulanan",
                                                    whatsappReportText
                                                )
                                            )
                                            Toast.makeText(
                                                context,
                                                if (isEn) "Report copied to clipboard!" else "Laporan disalin ke papan klip!",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(imageVector = Icons.Default.ContentCopy, contentDescription = null, modifier = Modifier.size(14.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isEn) "Copy Text" else "Salin Teks", fontSize = 11.5.sp)
                                    }

                                    Button(
                                        onClick = {
                                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                                type = "text/plain"
                                                putExtra(Intent.EXTRA_TEXT, whatsappReportText)
                                            }
                                            context.startActivity(
                                                Intent.createChooser(
                                                    shareIntent,
                                                    if (isEn) "Share to WhatsApp" else "Bagikan ke WhatsApp"
                                                )
                                            )
                                        },
                                        shape = RoundedCornerShape(8.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                                        modifier = Modifier.weight(1f)
                                    ) {
                                        Icon(imageVector = Icons.Default.Share, contentDescription = null, modifier = Modifier.size(14.dp), tint = Color.White)
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(if (isEn) "Send WA" else "Kirim WA", fontSize = 11.5.sp, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }

                HorizontalDivider()

                // Action Buttons Bottom
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    fun exportMonthlyAggregatePdf() {
                        val pdfFile = PdfReportGenerator.generateMonthlyAggregatePdf(
                            context = context,
                            records = monthRecords,
                            totalStudentsCount = totalStudents,
                            monthYearLabel = periodLabel,
                            waliName = waliName,
                            schoolProfile = schoolProfile,
                            isPetugasKesehatan = isPetugasKesehatan
                        )
                        if (pdfFile != null) {
                            PdfReportGenerator.openPdfFile(context, pdfFile)
                        } else {
                            Toast.makeText(
                                context,
                                if (isEn) "Failed to create PDF document" else "Gagal membuat dokumen PDF",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }

                    RewardAdDeclarationHint(
                        text = if (isEn) {
                            "Watch a short video ad to print/open the Monthly Health PDF"
                        } else {
                            "Tonton iklan video singkat untuk mencetak PDF Laporan Bulanan"
                        },
                        accentColor = WaliPrimary,
                        compact = true
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (TopOnAdManager.isRewardAdReady()) {
                                    showMonthlyPdfRewardDialog = true
                                } else {
                                    TopOnAdManager.showRewardAdForPdfReport(context) {
                                        exportMonthlyAggregatePdf()
                                    }
                                }
                            },
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_export_monthly_pdf")
                        ) {
                            Icon(
                                imageVector = Icons.Default.PictureAsPdf,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEn) "Print PDF" else "Cetak PDF", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = {
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, whatsappReportText)
                                }
                                context.startActivity(
                                    Intent.createChooser(
                                        shareIntent,
                                        if (isEn) "Share Monthly Report" else "Bagikan Laporan Bulanan"
                                    )
                                )
                            },
                            shape = RoundedCornerShape(10.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF25D366)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("btn_share_monthly_wa")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Share,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp),
                                tint = Color.White
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEn) "Share WA" else "Bagikan WA", fontSize = 12.sp, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }

                    if (showCloseButton) {
                        OutlinedButton(
                            onClick = onDismiss,
                            shape = RoundedCornerShape(10.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("btn_close_monthly_report_bottom")
                        ) {
                            Text(s.close, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                if (showMonthlyPdfRewardDialog) {
                    RewardAdDeclarationDialog(
                        title = if (isEn) "Print Monthly Health PDF" else "Cetak PDF Laporan Bulanan",
                        actionDescription = if (isEn) {
                            "generate and open the Monthly Health Report PDF ($periodLabel)"
                        } else {
                            "membuat dan membuka PDF Laporan Kesehatan Bulanan ($periodLabel)"
                        },
                        confirmButtonText = if (isEn) "Watch & Print PDF" else "Tonton & Cetak PDF",
                        onConfirmWatchAd = {
                            showMonthlyPdfRewardDialog = false
                            TopOnAdManager.showRewardAdForPdfReport(context) {
                                val pdfFile = PdfReportGenerator.generateMonthlyAggregatePdf(
                                    context = context,
                                    records = monthRecords,
                                    totalStudentsCount = totalStudents,
                                    monthYearLabel = periodLabel,
                                    waliName = waliName,
                                    schoolProfile = schoolProfile,
                                    isPetugasKesehatan = isPetugasKesehatan
                                )
                                if (pdfFile != null) {
                                    PdfReportGenerator.openPdfFile(context, pdfFile)
                                } else {
                                    Toast.makeText(
                                        context,
                                        if (isEn) "Failed to create PDF document" else "Gagal membuat dokumen PDF",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        },
                        onDismiss = { showMonthlyPdfRewardDialog = false }
                    )
                }
    }
}

@Composable
private fun MetricBox(
    title: String,
    value: String,
    subtitle: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = color.copy(alpha = 0.12f)),
        shape = RoundedCornerShape(10.dp)
    ) {
        Column(modifier = Modifier.padding(8.dp)) {
            Text(text = title, fontSize = 10.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = value, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = color)
            Text(text = subtitle, fontSize = 9.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
