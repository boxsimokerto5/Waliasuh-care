package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.LocalHospital
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.Medication
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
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
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.MedicalRecord
import com.example.ui.components.ControlDocumentReadOnlyPreviewCard
import com.example.ui.components.ControlDocumentScanSection
import com.example.ui.components.FaskesBadge
import com.example.ui.components.PopupGradientHeader
import com.example.ui.components.PopupHeaderPalettes
import com.example.ui.components.StatusBadge
import com.example.ui.theme.StatusDeparted
import com.example.ui.theme.StatusNeedControl
import com.example.util.ControlDocumentHelper
import com.example.util.DateUtils
import com.example.util.i18n.LocalAppStrings

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TreatmentPlanDetailBottomSheet(
    record: MedicalRecord,
    onDismiss: () -> Unit,
    onTreatHere: () -> Unit,
    onDepart: () -> Unit,
    onDiagnose: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onUpdateControlDocs: ((controlDocLocalPaths: String, controlDocUrls: String) -> Unit)? = null
) {
    val isEn = LocalAppStrings.current.isEnglish
    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var livePlanDocs by remember(
        record.id,
        record.controlDocLocalPaths,
        record.controlDocUrls
    ) {
        mutableStateOf(ControlDocumentHelper.extractSlots(record))
    }
    var showManagePlanDocs by remember(record.id) { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("sheet_plan_detail_${record.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            PopupGradientHeader(
                title = record.studentName,
                subtitle = buildString {
                    append(record.studentDormitory.ifBlank { if (isEn) "Dormitory" else "Asrama" })
                    if (record.faskes.isNotBlank()) {
                        append(" • ${record.faskes}")
                    }
                },
                icon = Icons.Default.MedicalServices,
                palette = PopupHeaderPalettes.LavenderCare,
                onDismiss = onDismiss,
                closeContentDescription = if (isEn) "Close" else "Tutup",
                closeTestTag = "btn_close_plan_detail"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Status & Faskes Badges Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isEn) "Status" else "Status",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        StatusBadge(status = record.status)
                    }
                    FaskesBadge(faskes = record.faskes)
                }

                // Jadwal Berobat
                val dateText = buildString {
                    append(DateUtils.formatFullDate(record.planDate))
                    val rel = DateUtils.getRelativeDateLabel(record.planDate)
                    if (rel.isNotBlank()) append(" ($rel)")
                    if (record.departureTime.isNotBlank()) {
                        append("\n${if (isEn) "Time" else "Jam"}: ${record.departureTime} WIB")
                    }
                }
                DetailInfoCard(
                    icon = Icons.Default.CalendarToday,
                    label = if (isEn) "Treatment Schedule" else "Jadwal Berobat",
                    value = dateText,
                    isLight = isLight
                )

                // Keluhan Lengkap
                DetailInfoCard(
                    icon = Icons.Default.Description,
                    label = if (isEn) "Complaint / Symptoms" else "Keluhan Siswa",
                    value = record.complaint.ifBlank { "-" },
                    isLight = isLight
                )

                // Pendamping / Shift & Wali Penginput
                val escortText = record.escortName.trim().ifBlank { "-" }
                val creatorText = record.createdBy.trim().ifBlank { escortText }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isLight) Color(0xFFF8F5FF) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(
                        1.dp,
                        if (isLight) Color(0xFFE9D5FF) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Person,
                                    contentDescription = null,
                                    tint = Color(0xFF7C3AED),
                                    modifier = Modifier.size(14.dp)
                                )
                                Text(
                                    text = if (isEn) "Escort / Shift" else "Pendamping / Shift",
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                text = escortText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = if (isEn) "Recorded By" else "Diinput Oleh",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = creatorText,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (record.notes.isNotBlank()) {
                    DetailInfoCard(
                        icon = Icons.Default.LocalHospital,
                        label = if (isEn) "Additional Notes" else "Catatan Tambahan",
                        value = record.notes,
                        isLight = isLight
                    )
                }

                // Surat Rujukan / Lampiran Berkas Awal Berobat (maks. 3 lembar)
                if (livePlanDocs.isNotEmpty() || onUpdateControlDocs != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isLight) Color(0xFFF8F5FF) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(
                            1.dp,
                            if (isLight) Color(0xFFE9D5FF) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("section_plan_detail_docs_${record.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (livePlanDocs.isNotEmpty() && !showManagePlanDocs) {
                                ControlDocumentReadOnlyPreviewCard(
                                    slots = livePlanDocs,
                                    studentName = record.studentName,
                                    recordIdHint = record.id,
                                    isEn = isEn,
                                    modifier = Modifier.padding(top = 0.dp),
                                    titleOverride = if (isEn) {
                                        "Referral Letter / Attachments (${livePlanDocs.size} page)"
                                    } else {
                                        "Surat Rujukan / Lampiran (${livePlanDocs.size} lembar)"
                                    },
                                    fullscreenTitlePrefixOverride = if (isEn) "Referral Document" else "Surat Rujukan",
                                    fullscreenDownloadLabelOverride = if (isEn) "Download Document" else "Download Berkas"
                                )
                            }

                            if (onUpdateControlDocs != null) {
                                if (showManagePlanDocs) {
                                    ControlDocumentScanSection(
                                        slots = livePlanDocs,
                                        studentName = record.studentName,
                                        recordIdHint = record.id,
                                        isEn = isEn,
                                        onSlotsChanged = { updated ->
                                            livePlanDocs = updated
                                            val (packedPaths, packedUrls) = ControlDocumentHelper.packSlots(updated)
                                            onUpdateControlDocs(packedPaths, packedUrls)
                                        },
                                        titleOverride = if (isEn) {
                                            "Referral Letter / Documents (Optional)"
                                        } else {
                                            "Surat Rujukan / Lampiran Berkas (Opsional)"
                                        },
                                        subtitleOverride = if (isEn) {
                                            "Upload gallery photo or Google Camera Scan (max ${ControlDocumentHelper.MAX_DOCS} pages)"
                                        } else {
                                            "Upload foto galeri atau Scan Kamera Google (maks. ${ControlDocumentHelper.MAX_DOCS} lembar)"
                                        },
                                        limitReachedMessageOverride = if (isEn) {
                                            "Maximum ${ControlDocumentHelper.MAX_DOCS} referral pages attached"
                                        } else {
                                            "Maksimal ${ControlDocumentHelper.MAX_DOCS} lembar lampiran surat rujukan"
                                        },
                                        fullscreenTitlePrefixOverride = if (isEn) "Referral Document" else "Surat Rujukan",
                                        fullscreenDownloadLabelOverride = if (isEn) "Download Document" else "Download Berkas"
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(
                                            onClick = { showManagePlanDocs = false },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text(
                                                text = if (isEn) "Done" else "Selesai",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { showManagePlanDocs = true },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, Color(0xFF7C3AED).copy(alpha = 0.45f)),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("btn_manage_plan_detail_docs_${record.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DocumentScanner,
                                            contentDescription = null,
                                            tint = Color(0xFF7C3AED),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (livePlanDocs.isEmpty()) {
                                                if (isEn) "Upload / Scan Referral Letter (Optional)" else "Upload / Scan Surat Rujukan (Opsional)"
                                            } else {
                                                if (isEn) "Manage / Add Referral Letter (${livePlanDocs.size}/${ControlDocumentHelper.MAX_DOCS})" else "Kelola / Tambah Surat Rujukan (${livePlanDocs.size}/${ControlDocumentHelper.MAX_DOCS})"
                                            },
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF6D28D9)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(
                color = if (isLight) Color(0xFFEDE9FE) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            )

            // Footer Actions
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (record.status == "PLANNED" || record.status == "MENUNGGU" || record.status == "SIAP JALAN") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Button(
                            onClick = onTreatHere,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF0D9488)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_treat_here_${record.id}"),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Healing,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isEn) "Treat Here" else "Dirawat di Sini",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        Button(
                            onClick = onDepart,
                            colors = ButtonDefaults.buttonColors(containerColor = StatusDeparted),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_depart_${record.id}"),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.DirectionsRun,
                                contentDescription = null,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isEn) "Depart" else "Berangkatkan",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else if (record.status == "DEPARTED" || record.status == "DIANTER") {
                    Button(
                        onClick = onDiagnose,
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_input_result_${record.id}"),
                        contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MedicalServices,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "Log Diagnosis & Result" else "Input Diagnosa & Hasil",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onEdit,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, if (isLight) Color(0xFFDDD6FE) else MaterialTheme.colorScheme.outline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (isLight) Color(0xFF6D28D9) else MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_edit_plan_${record.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Edit,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "Edit Plan" else "Edit Rencana",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, Color(0xFFFECACA)),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = Color(0xFFDC2626)
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("btn_delete_plan_${record.id}")
                    ) {
                        Icon(
                            imageVector = Icons.Default.DeleteOutline,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "Delete" else "Hapus",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = {
                Text(
                    text = if (isEn) "Delete Treatment Plan?" else "Hapus Rencana Berobat?",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (isEn) {
                        "Are you sure you want to delete the treatment plan for ${record.studentName}?"
                    } else {
                        "Yakin ingin menghapus rencana berobat untuk ${record.studentName}?"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text(if (isEn) "Delete" else "Hapus", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text(if (isEn) "Cancel" else "Batal")
                }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ControlScheduleDetailBottomSheet(
    record: MedicalRecord,
    onDismiss: () -> Unit,
    onCompleteControl: () -> Unit,
    onUpdateControlDocs: ((controlDocLocalPaths: String, controlDocUrls: String) -> Unit)? = null
) {
    val isEn = LocalAppStrings.current.isEnglish
    val isLight = MaterialTheme.colorScheme.surface.luminance() > 0.5f
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var liveControlSlots by remember(
        record.id,
        record.controlDocLocalPaths,
        record.controlDocUrls
    ) {
        mutableStateOf(ControlDocumentHelper.extractSlots(record))
    }
    var showManageControlDocs by remember(record.id) { mutableStateOf(false) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        dragHandle = null,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        containerColor = MaterialTheme.colorScheme.surface,
        modifier = Modifier.testTag("sheet_control_detail_${record.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
        ) {
            PopupGradientHeader(
                title = record.studentName,
                subtitle = buildString {
                    append(record.studentDormitory.ifBlank { if (isEn) "Dormitory" else "Asrama" })
                    if (record.faskes.isNotBlank()) {
                        append(" • ${record.faskes}")
                    }
                },
                icon = Icons.Default.EventRepeat,
                palette = PopupHeaderPalettes.LavenderCare,
                onDismiss = onDismiss,
                closeContentDescription = if (isEn) "Close" else "Tutup",
                closeTestTag = "btn_close_control_detail"
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Control Status & Faskes Row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (isLight) Color(0xFFFFF1F2) else StatusNeedControl.copy(alpha = 0.22f),
                        border = BorderStroke(1.dp, StatusNeedControl.copy(alpha = 0.35f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.NotificationsActive,
                                contentDescription = null,
                                tint = StatusNeedControl,
                                modifier = Modifier.size(13.dp)
                            )
                            Text(
                                text = if (isEn) "Follow-up Control" else "Jadwal Kontrol Kembali",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = StatusNeedControl
                            )
                        }
                    }
                    FaskesBadge(faskes = record.faskes)
                }

                // Control Date
                val controlDateLabel = record.controlDate?.let {
                    "${DateUtils.formatFullDate(it)} (${DateUtils.getRelativeDateLabel(it)})"
                } ?: if (isEn) "Follow-up schedule" else "Jadwal kontrol"
                DetailInfoCard(
                    icon = Icons.Default.CalendarToday,
                    label = if (isEn) "Control Date" else "Tanggal Kontrol",
                    value = controlDateLabel,
                    isLight = isLight,
                    accentTint = StatusNeedControl
                )

                if (record.diagnosis.isNotBlank()) {
                    DetailInfoCard(
                        icon = Icons.Default.MedicalServices,
                        label = if (isEn) "Previous Diagnosis" else "Diagnosa Sebelumnya",
                        value = record.diagnosis,
                        isLight = isLight
                    )
                }

                if (record.complaint.isNotBlank()) {
                    DetailInfoCard(
                        icon = Icons.Default.Description,
                        label = if (isEn) "Initial Complaint" else "Keluhan Awal",
                        value = record.complaint,
                        isLight = isLight
                    )
                }

                if (record.actionsTaken.isNotBlank()) {
                    DetailInfoCard(
                        icon = Icons.Default.Healing,
                        label = if (isEn) "Actions Taken" else "Tindakan Medis",
                        value = record.actionsTaken,
                        isLight = isLight
                    )
                }

                if (record.prescription.isNotBlank()) {
                    DetailInfoCard(
                        icon = Icons.Default.Medication,
                        label = if (isEn) "Prescription" else "Resep / Obat",
                        value = record.prescription,
                        isLight = isLight
                    )
                }

                if (record.notes.isNotBlank()) {
                    DetailInfoCard(
                        icon = Icons.Default.LocalHospital,
                        label = if (isEn) "Notes" else "Catatan Tambahan",
                        value = record.notes,
                        isLight = isLight
                    )
                }

                // Berkas Kontrol Ulang (Preview -> Fullscreen + Download, serta Scan/Upload Opsional)
                if (liveControlSlots.isNotEmpty() || onUpdateControlDocs != null) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isLight) Color(0xFFF8F5FF) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                        border = BorderStroke(
                            1.dp,
                            if (isLight) Color(0xFFE9D5FF) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("section_control_sheet_docs_${record.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (liveControlSlots.isNotEmpty() && !showManageControlDocs) {
                                ControlDocumentReadOnlyPreviewCard(
                                    slots = liveControlSlots,
                                    studentName = record.studentName,
                                    recordIdHint = record.id,
                                    isEn = isEn,
                                    modifier = Modifier.padding(top = 0.dp)
                                )
                            }

                            if (onUpdateControlDocs != null) {
                                if (showManageControlDocs) {
                                    ControlDocumentScanSection(
                                        slots = liveControlSlots,
                                        studentName = record.studentName,
                                        recordIdHint = record.id,
                                        isEn = isEn,
                                        onSlotsChanged = { updated ->
                                            liveControlSlots = updated
                                            val (packedPaths, packedUrls) = ControlDocumentHelper.packSlots(updated)
                                            onUpdateControlDocs(packedPaths, packedUrls)
                                        }
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(
                                            onClick = { showManageControlDocs = false },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text(
                                                text = if (isEn) "Done" else "Selesai",
                                                fontSize = 12.sp,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                } else {
                                    OutlinedButton(
                                        onClick = { showManageControlDocs = true },
                                        shape = RoundedCornerShape(10.dp),
                                        border = BorderStroke(1.dp, Color(0xFFC4B5FD)),
                                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .testTag("btn_manage_control_sheet_docs_${record.id}")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.DocumentScanner,
                                            contentDescription = null,
                                            tint = Color(0xFF7C3AED),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = if (liveControlSlots.isEmpty()) {
                                                if (isEn) "Scan Control Document (Optional)" else "Scan / Upload Berkas Kontrol (Opsional)"
                                            } else {
                                                if (isEn) "Manage / Add Control Documents" else "Kelola / Tambah Berkas Kontrol"
                                            },
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color(0xFF6D28D9)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(
                color = if (isLight) Color(0xFFEDE9FE) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f)
            )

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Button(
                    onClick = onCompleteControl,
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF7C3AED)),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                        .testTag("btn_complete_control_${record.id}"),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isEn) "Complete Follow-up Control" else "Tandai Tuntas Kontrol",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
private fun DetailInfoCard(
    icon: ImageVector,
    label: String,
    value: String,
    isLight: Boolean,
    accentTint: Color = Color(0xFF7C3AED)
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (isLight) Color(0xFFF8F5FF) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(
            1.dp,
            if (isLight) Color(0xFFE9D5FF) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = accentTint,
                    modifier = Modifier.size(15.dp)
                )
                Text(
                    text = label,
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(
                text = value,
                fontSize = 13.sp,
                lineHeight = 18.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
