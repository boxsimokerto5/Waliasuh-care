package com.example.ui.screens

import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.ChildStudent
import com.example.data.model.ChristianWorshipRecord
import com.example.data.model.FastingRecord
import com.example.data.model.HaidRecord
import com.example.data.model.HinduWorshipRecord
import com.example.data.model.MedicalRecord
import com.example.data.model.MengajiRecord
import com.example.data.model.PelanggaranHelper
import com.example.data.model.PelanggaranLog
import com.example.data.model.PelanggaranRecord
import com.example.data.model.SchoolProfile
import com.example.data.model.SholatRecord
import com.example.ui.HealthViewModel
import com.example.ui.UserRole
import com.example.ui.components.DashboardCategoryHub
import com.example.ui.components.DashboardModalState
import com.example.ui.dialogs.PelanggaranInputSheet
import com.example.ui.dialogs.PelanggaranPedomanSheet
import com.example.ui.dialogs.PelanggaranRekamAnakSheet
import com.example.ui.dialogs.PelanggaranRekapSheet
import com.example.ui.dialogs.PelanggaranTindakLanjutSheet
import com.example.ui.dialogs.StudentDetailDialog
import com.example.ui.dialogs.StudentDetailTab
import com.example.util.PdfReportGenerator
import com.example.util.PelanggaranPdfHelper
import com.example.util.TopOnAdManager
import com.example.util.i18n.LocalAppStrings

@Composable
fun DashboardPelanggaranModalsHost(
    viewModel: HealthViewModel,
    modalState: DashboardModalState,
    waliName: String,
    currentUsername: String?,
    currentUserRole: UserRole,
    isAdminUser: Boolean,
    isAnakAdminSekolah: Boolean = false,
    schoolProfile: SchoolProfile,
    students: List<ChildStudent>,
    allRecords: List<MedicalRecord>,
    mengajiRecords: List<MengajiRecord>,
    christianWorshipRecords: List<ChristianWorshipRecord>,
    hinduWorshipRecords: List<HinduWorshipRecord> = emptyList(),
    fastingRecords: List<FastingRecord>,
    sholatRecords: List<SholatRecord>,
    haidRecords: List<HaidRecord>,
    pelanggaranRecords: List<PelanggaranRecord>,
    pelanggaranLogs: List<PelanggaranLog>
) {
    val context = LocalContext.current
    val isEn = LocalAppStrings.current.isEnglish
    val activePelanggaranRuleSpecs by viewModel.activePelanggaranRuleSpecs.collectAsStateWithLifecycle()
    val allPelanggaranRuleSpecsForLookup by viewModel.allPelanggaranRuleSpecsForLookup.collectAsStateWithLifecycle()

    LaunchedEffect(
        modalState.activeCategoryHub,
        modalState.showPelanggaranInputDialog,
        modalState.showPelanggaranPedomanSheet,
        modalState.showPelanggaranRekamAnakSheet,
        modalState.showPelanggaranTindakLanjutSheet,
        modalState.showPelanggaranRekapSheet,
        modalState.pelanggaranStudentForDetail
    ) {
        if (modalState.activeCategoryHub == DashboardCategoryHub.PELANGGARAN ||
            modalState.showPelanggaranInputDialog ||
            modalState.showPelanggaranPedomanSheet ||
            modalState.showPelanggaranRekamAnakSheet ||
            modalState.showPelanggaranTindakLanjutSheet ||
            modalState.showPelanggaranRekapSheet ||
            modalState.pelanggaranStudentForDetail != null
        ) {
            viewModel.ensureSchoolPelanggaranRulesSeeded(schoolProfile.tenantCode)
            viewModel.syncPelanggaranOnlineQuietly()
        }
    }

    if (modalState.showPelanggaranInputDialog) {
        PelanggaranInputSheet(
            students = students,
            existingRecords = pelanggaranRecords,
            initialStudent = modalState.pelanggaranInputTargetStudent,
            recordToEdit = modalState.pelanggaranRecordToEdit,
            preselectedRuleCode = modalState.pelanggaranPreselectedRuleCode,
            currentUsername = currentUsername,
            currentWaliName = waliName,
            availableRules = activePelanggaranRuleSpecs,
            allRulesForLookup = allPelanggaranRuleSpecsForLookup,
            onDismiss = {
                modalState.showPelanggaranInputDialog = false
                modalState.pelanggaranInputTargetStudent = null
                modalState.pelanggaranRecordToEdit = null
                modalState.pelanggaranPreselectedRuleCode = null
            },
            onSaveWithCustomPoints = { student, ruleCode, title, chronology, location, witnesses, evidenceUri, initialHandling, followUp, incidentDate, isConf, escalateNow, parentNotified, existing, customPts ->
                TopOnAdManager.onUserActionClick(context)
                viewModel.savePelanggaranRecord(
                    student = student,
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
                        modalState.showPelanggaranInputDialog = false
                        modalState.pelanggaranInputTargetStudent = null
                        modalState.pelanggaranRecordToEdit = null
                        modalState.pelanggaranPreselectedRuleCode = null
                    }
                }
            }
        )
    }

    if (modalState.showPelanggaranRekamAnakSheet) {
        PelanggaranRekamAnakSheet(
            students = students,
            records = pelanggaranRecords,
            initialBandFilter = modalState.pelanggaranRekamFilter,
            onDismiss = { modalState.showPelanggaranRekamAnakSheet = false },
            onOpenStudentHistory = { st ->
                modalState.showPelanggaranRekamAnakSheet = false
                modalState.pelanggaranStudentForDetail = st
            },
            onInputForStudent = { st ->
                modalState.showPelanggaranRekamAnakSheet = false
                modalState.pelanggaranRecordToEdit = null
                modalState.pelanggaranInputTargetStudent = st
                modalState.showPelanggaranInputDialog = true
            }
        )
    }

    if (modalState.showPelanggaranTindakLanjutSheet) {
        PelanggaranTindakLanjutSheet(
            records = pelanggaranRecords,
            currentUsername = currentUsername,
            currentWaliName = waliName,
            isAdminUser = isAdminUser,
            userRole = currentUserRole,
            isAnakAdminSekolah = isAnakAdminSekolah,
            onDismiss = { modalState.showPelanggaranTindakLanjutSheet = false },
            onUpdateFollowUpWithReduction = { rec, newStatus, actions, parentNotified, escalate, grantReduction, reductionPts ->
                TopOnAdManager.onUserActionClick(context)
                viewModel.updatePelanggaranFollowUp(
                    record = rec,
                    newStatus = newStatus,
                    followUpActions = actions,
                    parentNotified = parentNotified,
                    escalateToSatgasPusat = escalate,
                    grantPunishmentReduction = grantReduction,
                    reductionPoints = reductionPts
                ) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onEditPelanggaranRecord = { rec ->
                modalState.showPelanggaranTindakLanjutSheet = false
                modalState.pelanggaranRecordToEdit = rec
                modalState.pelanggaranInputTargetStudent = students.firstOrNull { PelanggaranHelper.matchesStudent(rec, it) }
                modalState.showPelanggaranInputDialog = true
            },
            onDeletePelanggaranRecord = { rec ->
                viewModel.deletePelanggaranRecord(rec) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onLinkToKonseling = { rec ->
                TopOnAdManager.onUserActionClick(context)
                viewModel.linkPelanggaranToKonseling(rec) { _, msg, _ ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onExportBeritaAcaraPdf = { rec ->
                TopOnAdManager.onUserActionClick(context)
                val targetStudent = students.firstOrNull { PelanggaranHelper.matchesStudent(rec, it) }
                val summary = targetStudent?.let { PelanggaranHelper.computeStudentSummary(pelanggaranRecords, it) }
                val pdf = PelanggaranPdfHelper.generateBeritaAcaraPelanggaranPdf(
                    context = context,
                    record = rec,
                    cumulativePoints = summary?.totalPoints ?: rec.points,
                    thresholdBand = summary?.thresholdBand
                        ?: com.example.data.model.PedomanPelanggaranCatalog.evaluateCumulativeStage(
                            rec.points,
                            rec.escalatedToSatgasPusat
                        ),
                    reporterName = rec.reportedByName.ifBlank { waliName },
                    schoolProfile = schoolProfile,
                    ruleSpecs = allPelanggaranRuleSpecsForLookup
                )
                if (pdf != null) {
                    modalState.pelanggaranReadyPdfTitle = "Berita Acara ${rec.ruleCode} — ${rec.studentName}"
                    modalState.pelanggaranReadyPdf = pdf
                } else {
                    Toast.makeText(
                        context,
                        if (isEn) "Failed to generate Berita Acara PDF." else "Gagal membuat PDF Berita Acara.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
        )
    }

    if (modalState.showPelanggaranPedomanSheet) {
        PelanggaranPedomanSheet(
            rules = activePelanggaranRuleSpecs,
            onDismiss = { modalState.showPelanggaranPedomanSheet = false },
            onSelectRuleToReport = { rule ->
                modalState.showPelanggaranPedomanSheet = false
                modalState.pelanggaranRecordToEdit = null
                modalState.pelanggaranInputTargetStudent = null
                modalState.pelanggaranPreselectedRuleCode = rule.code
                modalState.showPelanggaranInputDialog = true
            }
        )
    }

    if (modalState.showPelanggaranRekapSheet) {
        PelanggaranRekapSheet(
            records = pelanggaranRecords,
            students = students,
            currentUsername = currentUsername,
            currentWaliName = waliName,
            isAdminUser = isAdminUser,
            userRole = currentUserRole,
            ruleSpecs = allPelanggaranRuleSpecsForLookup,
            onDismiss = { modalState.showPelanggaranRekapSheet = false },
            onExportSchoolRecapPdf = {
                TopOnAdManager.onUserActionClick(context)
                val pdf = PelanggaranPdfHelper.generatePelanggaranRecapPdf(
                    context = context,
                    records = pelanggaranRecords,
                    students = students,
                    waliName = waliName,
                    schoolProfile = schoolProfile
                )
                if (pdf != null) {
                    modalState.pelanggaranReadyPdfTitle = if (isEn) "School Violation Recap PDF" else "Rekap Pelanggaran Sekolah"
                    modalState.pelanggaranReadyPdf = pdf
                } else {
                    Toast.makeText(
                        context,
                        if (isEn) "Failed to generate recap PDF." else "Gagal membuat PDF rekap pelanggaran.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onExportBeritaAcaraPdf = { rec ->
                TopOnAdManager.onUserActionClick(context)
                val targetStudent = students.firstOrNull { PelanggaranHelper.matchesStudent(rec, it) }
                val summary = targetStudent?.let { PelanggaranHelper.computeStudentSummary(pelanggaranRecords, it) }
                val pdf = PelanggaranPdfHelper.generateBeritaAcaraPelanggaranPdf(
                    context = context,
                    record = rec,
                    cumulativePoints = summary?.totalPoints ?: rec.points,
                    thresholdBand = summary?.thresholdBand
                        ?: com.example.data.model.PedomanPelanggaranCatalog.evaluateCumulativeStage(
                            rec.points,
                            rec.escalatedToSatgasPusat
                        ),
                    reporterName = rec.reportedByName.ifBlank { waliName },
                    schoolProfile = schoolProfile,
                    ruleSpecs = allPelanggaranRuleSpecsForLookup
                )
                if (pdf != null) {
                    modalState.pelanggaranReadyPdfTitle = "Berita Acara ${rec.ruleCode} — ${rec.studentName}"
                    modalState.pelanggaranReadyPdf = pdf
                }
            }
        )
    }

    val studentHomeProfiles by viewModel.studentHomeProfiles.collectAsStateWithLifecycle()
    val studentBaselineAssessments by viewModel.studentBaselineAssessments.collectAsStateWithLifecycle()
    modalState.pelanggaranStudentForDetail?.let { selected ->
        val detailStudent = students.firstOrNull { it.id == selected.id } ?: selected
        val stRecords = allRecords.filter { it.studentId == detailStudent.id }
        StudentDetailDialog(
            student = detailStudent,
            studentRecords = stRecords,
            schoolProfile = schoolProfile,
            waliName = waliName,
            mengajiRecords = mengajiRecords,
            christianWorshipRecords = christianWorshipRecords,
            hinduWorshipRecords = hinduWorshipRecords,
            fastingRecords = fastingRecords,
            sholatRecords = sholatRecords,
            haidRecords = haidRecords,
            pelanggaranRecords = pelanggaranRecords,
            pelanggaranLogs = pelanggaranLogs,
            pelanggaranRuleSpecs = allPelanggaranRuleSpecsForLookup,
            currentUsername = currentUsername,
            isAdminUser = isAdminUser,
            userRole = currentUserRole,
            studentHomeProfile = studentHomeProfiles[detailStudent.id],
            onSaveStudentHomeProfile = { updated, cb -> viewModel.saveStudentHomeProfile(updated, cb) },
            studentBaselineAssessment = studentBaselineAssessments[detailStudent.id],
            onToggleStudentBaselineAccess = { stId, unlocked, cb -> viewModel.setStudentBaselineAccess(stId, unlocked, cb) },
            onSaveStudentBaselineRisk = { stId, lvl, note, cb -> viewModel.saveStudentBaselineRisk(stId, lvl, note, cb) },
            portfolioDataProvider = { target -> viewModel.buildStudentPortfolioData(target) },
            isAnakAdminSekolah = isAnakAdminSekolah,
            initialTab = StudentDetailTab.PELANGGARAN,
            onInputPelanggaran = { st ->
                modalState.pelanggaranStudentForDetail = null
                modalState.pelanggaranRecordToEdit = null
                modalState.pelanggaranPreselectedRuleCode = null
                modalState.pelanggaranInputTargetStudent = st
                modalState.showPelanggaranInputDialog = true
            },
            onInputReward = { st ->
                modalState.pelanggaranStudentForDetail = null
                modalState.pelanggaranRecordToEdit = null
                modalState.pelanggaranPreselectedRuleCode = "K-01"
                modalState.pelanggaranInputTargetStudent = st
                modalState.showPelanggaranInputDialog = true
            },
            onOpenPelanggaranFollowUp = { _ ->
                modalState.pelanggaranStudentForDetail = null
                modalState.showPelanggaranTindakLanjutSheet = true
            },
            onEditPelanggaranRecord = { rec ->
                modalState.pelanggaranStudentForDetail = null
                modalState.pelanggaranRecordToEdit = rec
                modalState.pelanggaranInputTargetStudent = detailStudent
                modalState.showPelanggaranInputDialog = true
            },
            onDeletePelanggaranRecord = { rec ->
                viewModel.deletePelanggaranRecord(rec) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onLinkPelanggaranToKonseling = { rec ->
                viewModel.linkPelanggaranToKonseling(rec) { _, msg, _ ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onExportBeritaAcaraPdf = { rec ->
                val summary = PelanggaranHelper.computeStudentSummary(pelanggaranRecords, detailStudent)
                val pdf = PelanggaranPdfHelper.generateBeritaAcaraPelanggaranPdf(
                    context = context,
                    record = rec,
                    cumulativePoints = summary.totalPoints,
                    thresholdBand = summary.thresholdBand,
                    reporterName = rec.reportedByName.ifBlank { waliName },
                    schoolProfile = schoolProfile,
                    ruleSpecs = allPelanggaranRuleSpecsForLookup
                )
                if (pdf != null) {
                    modalState.pelanggaranReadyPdfTitle = "Berita Acara ${rec.ruleCode} — ${detailStudent.name}"
                    modalState.pelanggaranReadyPdf = pdf
                }
            },
            onDismiss = { modalState.pelanggaranStudentForDetail = null }
        )
    }

    modalState.pelanggaranReadyPdf?.let { pdfFile ->
        AlertDialog(
            onDismissRequest = { modalState.pelanggaranReadyPdf = null },
            title = { Text(if (isEn) "Conduct PDF Ready" else "Dokumen PDF Siap") },
            text = {
                Text(
                    modalState.pelanggaranReadyPdfTitle.ifBlank {
                        if (isEn) "Choose to open or share this PDF report." else "Pilih untuk membuka atau membagikan laporan PDF."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        modalState.pelanggaranReadyPdf = null
                        PdfReportGenerator.openPdfFile(context, pdfFile)
                    }
                ) {
                    Text(if (isEn) "Open PDF" else "Buka PDF")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        val subj = modalState.pelanggaranReadyPdfTitle.ifBlank { "Catatan Pelanggaran Siswa" }
                        modalState.pelanggaranReadyPdf = null
                        PdfReportGenerator.shareDocumentPdf(
                            context = context,
                            pdfFile = pdfFile,
                            subject = subj,
                            text = "Terlampir dokumen resmi Satgas Sekolah Rakyat: $subj"
                        )
                    }
                ) {
                    Text(if (isEn) "Share PDF" else "Bagikan")
                }
            }
        )
    }
}
