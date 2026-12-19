package com.example.ui.screens

import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import com.example.data.model.ChecklistRecord
import com.example.data.model.ChecklistSession
import com.example.data.model.ChildStudent
import com.example.data.model.SchoolProfile
import com.example.ui.HealthViewModel
import com.example.ui.components.DashboardCategoryHub
import com.example.ui.components.DashboardModalState
import com.example.ui.dialogs.ChecklistActiveSheet
import com.example.ui.dialogs.ChecklistGuideSheet
import com.example.ui.dialogs.ChecklistSessionsManagerSheet
import com.example.ui.dialogs.CreateChecklistSessionDialog
import com.example.util.ChecklistPdfHelper
import com.example.util.PdfReportGenerator
import com.example.util.TopOnAdManager
import com.example.util.i18n.LocalAppStrings

@Composable
fun DashboardChecklistModalsHost(
    viewModel: HealthViewModel,
    modalState: DashboardModalState,
    waliName: String,
    isAdminUser: Boolean,
    isAnakAdminSekolah: Boolean,
    isAnakSuperAdmin: Boolean,
    schoolProfile: SchoolProfile,
    students: List<ChildStudent>,
    checklistSessions: List<ChecklistSession>,
    checklistRecords: List<ChecklistRecord>
) {
    val context = LocalContext.current
    val isEn = LocalAppStrings.current.isEnglish
    val canManageSessions = viewModel.canManageChecklistSessions() ||
        isAdminUser ||
        isAnakAdminSekolah ||
        isAnakSuperAdmin

    LaunchedEffect(
        modalState.activeCategoryHub,
        modalState.showChecklistActiveSheet,
        modalState.showChecklistSessionsSheet,
        modalState.showCreateChecklistSessionDialog,
        schoolProfile.tenantCode
    ) {
        if (modalState.activeCategoryHub == DashboardCategoryHub.CHECKLIST ||
            modalState.showChecklistActiveSheet ||
            modalState.showChecklistSessionsSheet ||
            modalState.showCreateChecklistSessionDialog
        ) {
            viewModel.syncChecklistOnlineQuietly(schoolProfile.tenantCode)
        }
    }

    val exportSessionPdf: (ChecklistSession) -> Unit = { session ->
        TopOnAdManager.onUserActionClick(context)
        val pdf = ChecklistPdfHelper.generateSessionRecapPdf(
            context = context,
            session = session,
            students = students,
            records = checklistRecords,
            schoolProfile = schoolProfile,
            printerName = waliName.ifBlank { viewModel.currentActorDisplayName() }
        )
        if (pdf != null) {
            modalState.checklistReadyPdfTitle = if (isEn) {
                "Checklist Recap • ${session.title}"
            } else {
                "Rekap Checklist • ${session.title}"
            }
            modalState.checklistReadyPdf = pdf
        } else {
            Toast.makeText(
                context,
                if (isEn) "Failed to generate checklist PDF." else "Gagal membuat PDF rekap checklist.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    if (modalState.showChecklistActiveSheet) {
        ChecklistActiveSheet(
            sessions = checklistSessions,
            records = checklistRecords,
            students = students,
            initialSessionId = modalState.checklistSelectedSessionId,
            onToggleCheck = { session, row, nextChecked ->
                viewModel.toggleChecklistRecord(session, row, nextChecked) { ok, msg ->
                    if (!ok) {
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onExportPdf = exportSessionPdf,
            onOpenSessionsManager = {
                modalState.showChecklistActiveSheet = false
                modalState.showChecklistSessionsSheet = true
            },
            onDismiss = { modalState.showChecklistActiveSheet = false }
        )
    }

    if (modalState.showChecklistSessionsSheet) {
        ChecklistSessionsManagerSheet(
            sessions = checklistSessions,
            records = checklistRecords,
            students = students,
            canManageSessions = canManageSessions,
            onCreateSessionClick = {
                modalState.showCreateChecklistSessionDialog = true
            },
            onToggleActive = { session, active ->
                viewModel.setChecklistSessionActive(session, active) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onOpenSessionChecklist = { session ->
                modalState.checklistSelectedSessionId = session.id
                modalState.showChecklistSessionsSheet = false
                modalState.showChecklistActiveSheet = true
            },
            onExportPdf = exportSessionPdf,
            onDeleteSession = { session ->
                viewModel.deleteChecklistSession(session) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { modalState.showChecklistSessionsSheet = false }
        )
    }

    if (modalState.showCreateChecklistSessionDialog) {
        CreateChecklistSessionDialog(
            students = students,
            onConfirm = { title, desc, targetJenjang, isActive ->
                viewModel.createChecklistSession(
                    title = title,
                    description = desc,
                    targetJenjang = targetJenjang,
                    isActive = isActive
                ) { ok, msg, created ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    if (ok && created != null) {
                        modalState.checklistSelectedSessionId = created.id
                        modalState.showCreateChecklistSessionDialog = false
                    }
                }
            },
            onDismiss = { modalState.showCreateChecklistSessionDialog = false }
        )
    }

    if (modalState.showChecklistGuideSheet) {
        ChecklistGuideSheet(
            onDismiss = { modalState.showChecklistGuideSheet = false }
        )
    }

    val readyPdf = modalState.checklistReadyPdf
    if (readyPdf != null) {
        AlertDialog(
            onDismissRequest = { modalState.checklistReadyPdf = null },
            title = { Text(if (isEn) "Checklist Recap PDF Ready" else "PDF Rekap Checklist Siap") },
            text = {
                Text(
                    modalState.checklistReadyPdfTitle.ifBlank {
                        if (isEn) "Open or share this checklist PDF recap."
                        else "Pilih untuk membuka atau membagikan laporan rekap checklist PDF."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        modalState.checklistReadyPdf = null
                        PdfReportGenerator.openPdfFile(context, readyPdf)
                    },
                    modifier = Modifier.testTag("btn_open_checklist_pdf")
                ) {
                    Text(if (isEn) "Open PDF" else "Buka PDF")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        val subj = modalState.checklistReadyPdfTitle.ifBlank { "Rekap Checklist Siswa" }
                        modalState.checklistReadyPdf = null
                        PdfReportGenerator.shareDocumentPdf(
                            context = context,
                            pdfFile = readyPdf,
                            subject = subj,
                            text = "Terlampir laporan rekap checklist siswa: $subj"
                        )
                    },
                    modifier = Modifier.testTag("btn_share_checklist_pdf")
                ) {
                    Text(if (isEn) "Share PDF" else "Bagikan")
                }
            }
        )
    }
}
