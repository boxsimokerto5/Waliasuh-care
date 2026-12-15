package com.example.ui.screens

import android.content.Intent
import android.widget.Toast
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.platform.LocalContext
import com.example.data.model.ActivityAttendanceHelper
import com.example.data.model.ActivityAttendanceRecord
import com.example.data.model.ActivityCategory
import com.example.data.model.ActivityDailySummary
import com.example.data.model.ChildStudent
import com.example.data.model.HaidRecord
import com.example.data.model.MedicalRecord
import com.example.data.model.SchoolProfile
import com.example.ui.HealthViewModel
import com.example.ui.components.DashboardCategoryHub
import com.example.ui.components.DashboardModalState
import com.example.ui.dialogs.ActivityAttendanceInputSheet
import com.example.ui.dialogs.ActivityCategoryManagerSheet
import com.example.ui.dialogs.ActivityRecapCalendarSheet
import com.example.ui.dialogs.ActivityTodaySheet
import com.example.util.ActivityAttendancePdfHelper
import com.example.util.PdfReportGenerator
import com.example.util.TopOnAdManager
import com.example.util.i18n.LocalAppStrings

@Composable
fun DashboardPresensiModalsHost(
    viewModel: HealthViewModel,
    modalState: DashboardModalState,
    waliName: String,
    isAdminUser: Boolean,
    isAnakAdminSekolah: Boolean,
    isAnakSuperAdmin: Boolean,
    schoolProfile: SchoolProfile,
    students: List<ChildStudent>,
    allRecords: List<MedicalRecord>,
    haidRecords: List<HaidRecord>,
    activityCategories: List<ActivityCategory>,
    activityAttendanceRecords: List<ActivityAttendanceRecord>
) {
    val context = LocalContext.current
    val isEn = LocalAppStrings.current.isEnglish
    val canManageCategories = viewModel.canManageActivityCategories() ||
        isAdminUser ||
        isAnakAdminSekolah ||
        isAnakSuperAdmin

    LaunchedEffect(
        modalState.activeCategoryHub,
        modalState.showActivityInputSheet,
        modalState.showActivityTodaySheet,
        modalState.showActivityRecapCalendarSheet,
        modalState.showActivityCategoryManagerSheet,
        schoolProfile.tenantCode
    ) {
        if (modalState.activeCategoryHub == DashboardCategoryHub.PRESENSI_KEGIATAN ||
            modalState.showActivityInputSheet ||
            modalState.showActivityTodaySheet ||
            modalState.showActivityRecapCalendarSheet ||
            modalState.showActivityCategoryManagerSheet
        ) {
            viewModel.ensureActivityCategoriesSeeded(schoolProfile.tenantCode)
            viewModel.syncActivityAttendanceOnlineQuietly()
        }
    }

    val shareDailyWhatsapp: (String, ActivityDailySummary) -> Unit = { dateKey, summary ->
        TopOnAdManager.onUserActionClick(context)
        val message = ActivityAttendancePdfHelper.buildDailyWhatsappSummary(
            dateKey = dateKey,
            schoolName = schoolProfile.schoolName.ifBlank { schoolProfile.shortName },
            summary = summary,
            isEn = isEn
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, message)
        }
        context.startActivity(
            Intent.createChooser(
                sendIntent,
                if (isEn) "Share Daily Activity Recap" else "Bagikan Rekap Presensi Kegiatan"
            )
        )
    }

    val exportDailyPdf: (String, ActivityDailySummary) -> Unit = { dateKey, summary ->
        TopOnAdManager.onUserActionClick(context)
        val pdf = ActivityAttendancePdfHelper.generateDailyActivityRecapPdf(
            context = context,
            dateKey = dateKey,
            summary = summary,
            schoolProfile = schoolProfile,
            waliName = waliName
        )
        if (pdf != null) {
            modalState.activityReadyPdfTitle = if (isEn) {
                "Daily Activity Attendance (${ActivityAttendanceHelper.formatDateReadable(dateKey, true)})"
            } else {
                "Rekap Presensi Kegiatan (${ActivityAttendanceHelper.formatDateReadable(dateKey, false)})"
            }
            modalState.activityReadyPdf = pdf
        } else {
            Toast.makeText(
                context,
                if (isEn) "Failed to generate daily activity PDF." else "Gagal membuat PDF rekap presensi harian.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    val exportMonthlyPdf: (String) -> Unit = { monthKey ->
        TopOnAdManager.onUserActionClick(context)
        val pdf = ActivityAttendancePdfHelper.generateMonthlyActivityRecapPdf(
            context = context,
            monthKey = monthKey,
            records = activityAttendanceRecords,
            students = students,
            categories = activityCategories,
            schoolProfile = schoolProfile,
            waliName = waliName
        )
        if (pdf != null) {
            modalState.activityReadyPdfTitle = if (isEn) {
                "Monthly Activity Report (${ActivityAttendanceHelper.formatMonthTitle(monthKey, true)})"
            } else {
                "Laporan Bulanan Kegiatan (${ActivityAttendanceHelper.formatMonthTitle(monthKey, false)})"
            }
            modalState.activityReadyPdf = pdf
        } else {
            Toast.makeText(
                context,
                if (isEn) "Failed to generate monthly activity PDF." else "Gagal membuat PDF laporan bulanan kegiatan.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    if (modalState.showActivityInputSheet) {
        ActivityAttendanceInputSheet(
            categories = activityCategories,
            students = students,
            existingRecords = activityAttendanceRecords,
            medicalRecords = allRecords,
            haidRecords = haidRecords,
            initialCategoryId = modalState.activityInputPreselectedCategoryId,
            initialDateKey = modalState.activityInputInitialDateKey,
            autoOpenScanner = modalState.activityInputAutoOpenScanner,
            onSaveBatch = { category, dateKey, sessionTitle, eligibleStudents, statusByKey, notesByKey, inputMethod ->
                TopOnAdManager.onUserActionClick(context)
                viewModel.saveBatchActivityAttendance(
                    category = category,
                    dateKey = dateKey,
                    sessionTitle = sessionTitle,
                    students = eligibleStudents,
                    statusByStudentKey = statusByKey,
                    notesByStudentKey = notesByKey,
                    inputMethod = inputMethod
                ) { ok, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    if (ok) {
                        modalState.activitySelectedDateKey = dateKey
                        modalState.activitySelectedMonthKey = ActivityAttendanceHelper.monthKeyFromDateKey(dateKey)
                        modalState.showActivityInputSheet = false
                        modalState.activityInputAutoOpenScanner = false
                    }
                }
            },
            onQrCheckInStudent = { category, dateKey, sessionTitle, student ->
                viewModel.saveSingleActivityAttendance(
                    category = category,
                    dateKey = dateKey,
                    sessionTitle = sessionTitle,
                    student = student,
                    status = com.example.data.model.ActivityAttendanceStatus.HADIR,
                    notes = "",
                    inputMethod = ActivityAttendanceHelper.METHOD_BARCODE
                ) { _, _ -> }
            },
            onDismiss = {
                modalState.showActivityInputSheet = false
                modalState.activityInputAutoOpenScanner = false
            }
        )
    }

    if (modalState.showActivityTodaySheet) {
        ActivityTodaySheet(
            categories = activityCategories,
            records = activityAttendanceRecords,
            students = students,
            initialDateKey = ActivityAttendanceHelper.todayDateKey(),
            onOpenInputForCategory = { catId, dateKey ->
                modalState.showActivityTodaySheet = false
                modalState.activityInputPreselectedCategoryId = catId
                modalState.activityInputInitialDateKey = dateKey
                modalState.activityInputAutoOpenScanner = false
                modalState.showActivityInputSheet = true
            },
            onQuickUpdateStatus = { rec, newStatus ->
                val targetStudent = students.firstOrNull { ActivityAttendanceHelper.matchesStudent(rec, it) }
                val targetCategory = activityCategories.firstOrNull { it.id == rec.categoryId }
                if (targetStudent != null && targetCategory != null) {
                    viewModel.saveSingleActivityAttendance(
                        category = targetCategory,
                        dateKey = rec.dateKey,
                        sessionTitle = rec.sessionTitle,
                        student = targetStudent,
                        status = newStatus,
                        notes = rec.notes,
                        inputMethod = ActivityAttendanceHelper.METHOD_MANUAL
                    ) { _, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onDeleteRecord = { rec ->
                viewModel.deleteActivityAttendanceRecord(rec) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onExportDailyPdf = exportDailyPdf,
            onShareDailyWhatsapp = shareDailyWhatsapp,
            onDismiss = { modalState.showActivityTodaySheet = false }
        )
    }

    if (modalState.showActivityRecapCalendarSheet) {
        ActivityRecapCalendarSheet(
            categories = activityCategories,
            records = activityAttendanceRecords,
            students = students,
            initialMonthKey = modalState.activitySelectedMonthKey,
            initialDateKey = modalState.activitySelectedDateKey,
            onOpenInputForDate = { dateKey, catId ->
                modalState.showActivityRecapCalendarSheet = false
                modalState.activityInputPreselectedCategoryId = catId
                modalState.activityInputInitialDateKey = dateKey
                modalState.activityInputAutoOpenScanner = false
                modalState.showActivityInputSheet = true
            },
            onExportDailyPdf = exportDailyPdf,
            onExportMonthlyPdf = exportMonthlyPdf,
            onShareDailyWhatsapp = shareDailyWhatsapp,
            onDismiss = { modalState.showActivityRecapCalendarSheet = false }
        )
    }

    if (modalState.showActivityCategoryManagerSheet) {
        ActivityCategoryManagerSheet(
            categories = activityCategories,
            canManageCategories = canManageCategories,
            onSaveCategory = { existing, name, description, targetScope, accentHex, isActive ->
                TopOnAdManager.onUserActionClick(context)
                viewModel.saveActivityCategory(
                    existing = existing,
                    name = name,
                    description = description,
                    targetScope = targetScope,
                    accentHex = accentHex,
                    isActive = isActive
                ) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onToggleActive = { category, active ->
                viewModel.toggleActivityCategoryActive(category, active) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDeleteCategory = { category ->
                viewModel.deleteActivityCategory(category) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { modalState.showActivityCategoryManagerSheet = false }
        )
    }

    modalState.activityReadyPdf?.let { pdfFile ->
        AlertDialog(
            onDismissRequest = { modalState.activityReadyPdf = null },
            title = { Text(if (isEn) "Activity Report PDF Ready" else "PDF Rekap Kegiatan Siap") },
            text = {
                Text(
                    modalState.activityReadyPdfTitle.ifBlank {
                        if (isEn) "Open or share this PDF attendance report."
                        else "Pilih untuk membuka atau membagikan laporan presensi kegiatan PDF."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        modalState.activityReadyPdf = null
                        PdfReportGenerator.openPdfFile(context, pdfFile)
                    }
                ) {
                    Text(if (isEn) "Open PDF" else "Buka PDF")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        val subj = modalState.activityReadyPdfTitle.ifBlank { "Rekap Presensi Kegiatan Siswa" }
                        modalState.activityReadyPdf = null
                        PdfReportGenerator.shareDocumentPdf(
                            context = context,
                            pdfFile = pdfFile,
                            subject = subj,
                            text = "Terlampir laporan presensi kegiatan siswa: $subj"
                        )
                    }
                ) {
                    Text(if (isEn) "Share PDF" else "Bagikan")
                }
            }
        )
    }
}
