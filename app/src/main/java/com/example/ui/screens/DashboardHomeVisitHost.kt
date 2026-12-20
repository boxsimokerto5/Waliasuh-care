package com.example.ui.screens

import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.example.data.model.ChildStudent
import com.example.data.model.HomeVisitHelper
import com.example.data.model.HomeVisitReport
import com.example.data.model.HomeVisitSession
import com.example.data.model.SchoolProfile
import com.example.ui.HealthViewModel
import com.example.ui.components.DashboardCategoryHub
import com.example.ui.components.DashboardModalState
import com.example.ui.dialogs.CreateHomeVisitSessionSheet
import com.example.ui.dialogs.HomeVisitDetailSheet
import com.example.ui.dialogs.HomeVisitGuideSheet
import com.example.ui.dialogs.HomeVisitHistorySheet
import com.example.ui.dialogs.HomeVisitInputSheet
import com.example.ui.dialogs.HomeVisitSessionsManagerSheet
import com.example.util.HomeVisitPdfHelper
import com.example.util.PdfReportGenerator
import com.example.util.TopOnAdManager
import com.example.util.i18n.LocalAppStrings
import kotlinx.coroutines.launch

@Composable
fun DashboardHomeVisitModalsHost(
    viewModel: HealthViewModel,
    modalState: DashboardModalState,
    waliName: String,
    currentUsername: String?,
    isAdminUser: Boolean,
    isAnakAdminSekolah: Boolean,
    isAnakSuperAdmin: Boolean,
    schoolProfile: SchoolProfile,
    students: List<ChildStudent>,
    homeVisitSessions: List<HomeVisitSession>,
    homeVisitReports: List<HomeVisitReport>
) {
    val context = LocalContext.current
    val isEn = LocalAppStrings.current.isEnglish
    val scope = rememberCoroutineScope()
    val isAdmin = viewModel.canManageHomeVisitSessions() ||
        isAdminUser ||
        isAnakAdminSekolah ||
        isAnakSuperAdmin

    LaunchedEffect(
        modalState.activeCategoryHub,
        modalState.showHomeVisitHistorySheet,
        modalState.showHomeVisitInputSheet,
        modalState.showHomeVisitSessionsSheet,
        schoolProfile.tenantCode
    ) {
        if (modalState.activeCategoryHub == DashboardCategoryHub.HOME_VISIT ||
            modalState.showHomeVisitHistorySheet ||
            modalState.showHomeVisitInputSheet ||
            modalState.showHomeVisitSessionsSheet
        ) {
            viewModel.syncSharedJournalNotesOnlineQuietly()
        }
    }

    val exportReportPdf: (HomeVisitReport) -> Unit = { report ->
        TopOnAdManager.onUserActionClick(context)
        Toast.makeText(
            context,
            if (isEn) "Preparing Home Visit PDF..." else "Menyiapkan PDF Home Visit...",
            Toast.LENGTH_SHORT
        ).show()
        scope.launch {
            val pdf = HomeVisitPdfHelper.generateReportPdf(
                context = context,
                report = report,
                schoolProfile = schoolProfile
            )
            if (pdf != null) {
                modalState.homeVisitReadyPdfTitle = "Home Visit • ${report.studentName}"
                modalState.homeVisitReadyPdf = pdf
            } else {
                Toast.makeText(
                    context,
                    if (isEn) "Failed to generate Home Visit PDF." else "Gagal membuat PDF Home Visit.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        }
    }

    if (modalState.showHomeVisitInputSheet) {
        HomeVisitInputSheet(
            sessions = homeVisitSessions,
            students = students,
            defaultOfficerName = waliName.ifBlank { viewModel.currentActorDisplayName() },
            isAdmin = isAdmin,
            editingReport = modalState.homeVisitEditingReport,
            onSaveReport = { existing, sessionId, sessionTitle, studentId, studentName, studentClass, studentAddress, parentName, visitDate, officerName, reportText, photos ->
                viewModel.saveHomeVisitReport(
                    existing = existing,
                    sessionId = sessionId,
                    sessionTitle = sessionTitle,
                    studentId = studentId,
                    studentName = studentName,
                    studentClass = studentClass,
                    studentAddress = studentAddress,
                    parentName = parentName,
                    visitDate = visitDate,
                    officerName = officerName,
                    reportText = reportText,
                    photos = photos
                ) { ok, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    if (ok) {
                        modalState.homeVisitEditingReport = null
                        modalState.showHomeVisitInputSheet = false
                    }
                }
            },
            onDismiss = {
                modalState.homeVisitEditingReport = null
                modalState.showHomeVisitInputSheet = false
            }
        )
    }

    if (modalState.showHomeVisitHistorySheet) {
        HomeVisitHistorySheet(
            sessions = homeVisitSessions,
            reports = homeVisitReports,
            currentUsername = currentUsername,
            currentWaliName = waliName,
            isAdmin = isAdmin,
            onOpenDetail = { report ->
                modalState.homeVisitDetailReport = report
            },
            onEditReport = { report ->
                modalState.homeVisitEditingReport = report
                modalState.showHomeVisitInputSheet = true
            },
            onDeleteReport = { report ->
                viewModel.deleteHomeVisitReport(report) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onExportPdf = exportReportPdf,
            onOpenCreateReport = {
                modalState.homeVisitEditingReport = null
                modalState.showHomeVisitInputSheet = true
            },
            onOpenCreateSession = {
                modalState.showCreateHomeVisitSessionDialog = true
            },
            onOpenManageSessions = {
                modalState.showHomeVisitSessionsSheet = true
            },
            onDismiss = { modalState.showHomeVisitHistorySheet = false }
        )
    }

    val detail = modalState.homeVisitDetailReport
    if (detail != null) {
        val canEdit = HomeVisitHelper.canEditReport(detail, currentUsername, waliName, isAdmin)
        HomeVisitDetailSheet(
            report = detail,
            canEdit = canEdit,
            canDelete = isAdmin,
            onEdit = {
                modalState.homeVisitDetailReport = null
                modalState.homeVisitEditingReport = detail
                modalState.showHomeVisitInputSheet = true
            },
            onDelete = {
                modalState.homeVisitDetailReport = null
                viewModel.deleteHomeVisitReport(detail) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onExportPdf = { exportReportPdf(detail) },
            onDismiss = { modalState.homeVisitDetailReport = null }
        )
    }

    if (modalState.showHomeVisitSessionsSheet) {
        HomeVisitSessionsManagerSheet(
            sessions = homeVisitSessions,
            reports = homeVisitReports,
            onCreateClick = { modalState.showCreateHomeVisitSessionDialog = true },
            onToggleActive = { session, active ->
                viewModel.setHomeVisitSessionActive(session, active) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDeleteSession = { session ->
                viewModel.deleteHomeVisitSession(session) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { modalState.showHomeVisitSessionsSheet = false }
        )
    }

    if (modalState.showCreateHomeVisitSessionDialog) {
        CreateHomeVisitSessionSheet(
            onConfirm = { title, desc, isActive ->
                viewModel.createHomeVisitSession(
                    title = title,
                    description = desc,
                    isActive = isActive
                ) { ok, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    if (ok) {
                        modalState.showCreateHomeVisitSessionDialog = false
                    }
                }
            },
            onDismiss = { modalState.showCreateHomeVisitSessionDialog = false }
        )
    }

    if (modalState.showHomeVisitGuideSheet) {
        HomeVisitGuideSheet(
            onDismiss = { modalState.showHomeVisitGuideSheet = false }
        )
    }

    val readyPdf = modalState.homeVisitReadyPdf
    if (readyPdf != null) {
        AlertDialog(
            onDismissRequest = { modalState.homeVisitReadyPdf = null },
            title = { Text(if (isEn) "Home Visit PDF Ready" else "PDF Home Visit Siap") },
            text = {
                Text(
                    modalState.homeVisitReadyPdfTitle.ifBlank {
                        if (isEn) "Open or share this Home Visit supervision PDF."
                        else "Pilih untuk membuka atau membagikan laporan Home Visit PDF."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        modalState.homeVisitReadyPdf = null
                        PdfReportGenerator.openPdfFile(context, readyPdf)
                    },
                    modifier = Modifier.testTag("btn_open_hv_pdf")
                ) {
                    Text(if (isEn) "Open PDF" else "Buka PDF")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        val subj = modalState.homeVisitReadyPdfTitle.ifBlank { "Laporan Home Visit" }
                        modalState.homeVisitReadyPdf = null
                        PdfReportGenerator.shareDocumentPdf(
                            context = context,
                            pdfFile = readyPdf,
                            subject = subj,
                            text = "Terlampir laporan supervisi pembelajaran mandiri (Home Visit): $subj"
                        )
                    },
                    modifier = Modifier.testTag("btn_share_hv_pdf")
                ) {
                    Text(if (isEn) "Share PDF" else "Bagikan")
                }
            }
        )
    }
}
