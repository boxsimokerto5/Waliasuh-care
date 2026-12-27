package com.example.ui.dialogs

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Print
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.model.KesepakatanCategory
import com.example.data.model.SchoolProfile
import com.example.util.KesepakatanPdfHelper
import com.example.util.KesepakatanPdfOptions
import com.example.util.PdfReportGenerator
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private enum class KesepakatanPdfAction {
    PRINT,
    OPEN,
    SHARE
}

@Composable
fun KesepakatanPdfExportDialog(
    categories: List<KesepakatanCategory>,
    selectedCategory: KesepakatanCategory?,
    schoolProfile: SchoolProfile,
    signerName: String,
    isEn: Boolean,
    onShowMessage: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val accentDeep = Color(0xFF6D28D9)
    val accentMid = Color(0xFF7C3AED)
    val tintBg = if (isDark) Color(0xFF2B2148) else Color(0xFFF6F2FF)
    val borderColor = if (isDark) Color(0xFF4C3A7A) else Color(0xFFE5DBFF)

    val canChooseSingle = selectedCategory != null && selectedCategory.clauses.isNotEmpty()
    var exportOnlySelectedCategory by remember(selectedCategory?.id) {
        mutableStateOf(canChooseSingle)
    }
    var includeRevisionHistory by remember { mutableStateOf(false) }
    var includeSignatureBlock by remember { mutableStateOf(true) }
    var isGenerating by remember { mutableStateOf(false) }

    val targetCategories = remember(categories, selectedCategory, exportOnlySelectedCategory) {
        if (exportOnlySelectedCategory && selectedCategory != null) {
            listOf(selectedCategory)
        } else {
            categories
        }
    }
    val totalTargetClauses = remember(targetCategories) { targetCategories.sumOf { it.clauses.size } }
    val totalTargetRevisions = remember(targetCategories) { targetCategories.sumOf { it.totalRevisionsCount } }

    fun executePdfAction(action: KesepakatanPdfAction) {
        if (isGenerating) return
        if (targetCategories.isEmpty()) {
            onShowMessage(
                if (isEn) "No agreement data available to print." else "Belum ada data kesepakatan untuk dicetak."
            )
            return
        }
        isGenerating = true
        scope.launch {
            val singleTitle = if (exportOnlySelectedCategory && selectedCategory != null) {
                selectedCategory.name
            } else {
                null
            }
            val file = withContext(Dispatchers.IO) {
                KesepakatanPdfHelper.generateKesepakatanRecapPdf(
                    context = context,
                    categories = targetCategories,
                    schoolProfile = schoolProfile,
                    signerName = signerName,
                    singleCategoryTitle = singleTitle,
                    options = KesepakatanPdfOptions(
                        includeRevisionHistory = includeRevisionHistory,
                        includeSignatureBlock = includeSignatureBlock
                    )
                )
            }
            isGenerating = false
            if (file == null) {
                onShowMessage(
                    if (isEn) "Failed to generate PDF document." else "Gagal membuat dokumen PDF kesepakatan."
                )
                return@launch
            }

            val docTitle = if (singleTitle != null) {
                if (isEn) "Joint Agreement - $singleTitle" else "Kesepakatan Bersama - $singleTitle"
            } else {
                if (isEn) "Joint Agreements Recap" else "Rekap Kesepakatan Bersama"
            }

            when (action) {
                KesepakatanPdfAction.PRINT -> {
                    PdfReportGenerator.printPdfWithSystemPrintManager(
                        context = context,
                        pdfFile = file,
                        jobName = docTitle
                    )
                }
                KesepakatanPdfAction.OPEN -> {
                    PdfReportGenerator.openPdfFile(context, file)
                }
                KesepakatanPdfAction.SHARE -> {
                    val body = if (isEn) {
                        "Attached is the official PDF documentation: $docTitle (${targetCategories.size} categories, $totalTargetClauses articles)."
                    } else {
                        "Terlampir dokumen resmi PDF: $docTitle (${targetCategories.size} kategori, $totalTargetClauses pasal)."
                    }
                    PdfReportGenerator.shareDocumentPdf(
                        context = context,
                        pdfFile = file,
                        subject = docTitle,
                        text = body
                    )
                }
            }
            onDismiss()
        }
    }

    Dialog(
        onDismissRequest = { if (!isGenerating) onDismiss() },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .testTag("dialog_kesepakatan_pdf_export"),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(tintBg),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PictureAsPdf,
                            contentDescription = null,
                            tint = accentMid,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEn) "Print Agreements PDF" else "Cetak Rekap Kesepakatan PDF",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isEn) {
                                "Official A4 document with school letterhead for archiving"
                            } else {
                                "Dokumen A4 resmi berkop sekolah untuk dokumentasi & arsip"
                            },
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                if (canChooseSingle && categories.size > 1) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = if (isEn) "Document Scope" else "Cakupan Dokumen",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color = accentDeep
                        )
                        ScopeOptionRow(
                            selected = exportOnlySelectedCategory,
                            title = if (isEn) "This Category Only" else "Kategori Ini Saja",
                            subtitle = buildString {
                                append(selectedCategory!!.name)
                                append(" (")
                                if (selectedCategory.babsCount > 0) {
                                    append("${selectedCategory.babsCount} BAB • ")
                                }
                                append("${selectedCategory.clauses.size} ${if (isEn) "Articles" else "Pasal"}")
                                if (selectedCategory.totalPointsCount > 0) {
                                    append(" • ${selectedCategory.totalPointsCount} ${if (isEn) "Points" else "Poin"}")
                                }
                                append(")")
                            },
                            accentMid = accentMid,
                            tintBg = tintBg,
                            borderColor = borderColor,
                            onClick = { if (!isGenerating) exportOnlySelectedCategory = true },
                            testTag = "radio_kesepakatan_pdf_single"
                        )
                        ScopeOptionRow(
                            selected = !exportOnlySelectedCategory,
                            title = if (isEn) "All Categories Recap" else "Rekap Semua Kategori",
                            subtitle = buildString {
                                append("${categories.size} ${if (isEn) "Categories" else "Kategori"}")
                                val allBabs = categories.sumOf { it.babsCount }
                                if (allBabs > 0) append(" • $allBabs BAB")
                                append(" • ${categories.sumOf { it.clauses.size }} ${if (isEn) "Articles" else "Pasal"}")
                            },
                            accentMid = accentMid,
                            tintBg = tintBg,
                            borderColor = borderColor,
                            onClick = { if (!isGenerating) exportOnlySelectedCategory = false },
                            testTag = "radio_kesepakatan_pdf_all"
                        )
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = tintBg,
                        border = BorderStroke(1.dp, borderColor),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (exportOnlySelectedCategory && selectedCategory != null) {
                                "${selectedCategory.name} • ${selectedCategory.clauses.size} ${if (isEn) "Articles" else "Pasal"}"
                            } else {
                                if (isEn) {
                                    "All Categories: ${categories.size} Categories • $totalTargetClauses Active Articles"
                                } else {
                                    "Seluruh Kesepakatan: ${categories.size} Kategori • $totalTargetClauses Pasal Aktif"
                                }
                            },
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isDark) Color(0xFFE9D5FF) else accentDeep,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)
                        )
                    }
                }

                HorizontalDivider(color = borderColor.copy(alpha = 0.7f))

                // Toggle: Riwayat Revisi
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = !isGenerating) {
                            includeRevisionHistory = !includeRevisionHistory
                        }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEn) "Include Revision History" else "Sertakan Riwayat Revisi Pasal",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (totalTargetRevisions > 0) {
                                if (isEn) {
                                    "Attach $totalTargetRevisions recorded edit trail(s) under each article"
                                } else {
                                    "Lampirkan $totalTargetRevisions jejak perubahan di bawah tiap pasal"
                                }
                            } else {
                                if (isEn) "No revisions recorded yet (only active articles shown)" else "Belum ada riwayat perubahan (hanya pasal aktif)"
                            },
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = includeRevisionHistory,
                        onCheckedChange = { if (!isGenerating) includeRevisionHistory = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accentMid),
                        modifier = Modifier.testTag("switch_kesepakatan_pdf_revisions")
                    )
                }

                // Toggle: Blok Pengesahan & QR
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(enabled = !isGenerating) {
                            includeSignatureBlock = !includeSignatureBlock
                        }
                        .padding(vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEn) "Include Approval & QR Block" else "Sertakan Kolom Pengesahan & QR",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = if (isEn) {
                                "Principal & creator signature lines with QR verification stamp"
                            } else {
                                "Blok tanda tangan Kepala Sekolah & penyusun dengan stempel QR"
                            },
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = includeSignatureBlock,
                        onCheckedChange = { if (!isGenerating) includeSignatureBlock = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = accentMid),
                        modifier = Modifier.testTag("switch_kesepakatan_pdf_signature")
                    )
                }

                if (isGenerating) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            strokeWidth = 2.4.dp,
                            color = accentMid
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = if (isEn) "Generating PDF document..." else "Menyusun dokumen PDF...",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                // Action Buttons
                Button(
                    onClick = { executePdfAction(KesepakatanPdfAction.PRINT) },
                    enabled = !isGenerating && totalTargetClauses >= 0,
                    colors = ButtonDefaults.buttonColors(containerColor = accentMid),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("btn_kesepakatan_pdf_print")
                ) {
                    Icon(Icons.Default.Print, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEn) "Print / Save as PDF" else "Cetak / Simpan PDF",
                        fontWeight = FontWeight.Bold
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { executePdfAction(KesepakatanPdfAction.OPEN) },
                        enabled = !isGenerating,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("btn_kesepakatan_pdf_open")
                    ) {
                        Icon(Icons.Default.Visibility, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isEn) "Preview" else "Buka PDF", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }

                    OutlinedButton(
                        onClick = { executePdfAction(KesepakatanPdfAction.SHARE) },
                        enabled = !isGenerating,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(48.dp)
                            .testTag("btn_kesepakatan_pdf_share")
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(17.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isEn) "Share PDF" else "Bagikan", maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                }

                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
                    TextButton(
                        onClick = onDismiss,
                        enabled = !isGenerating,
                        modifier = Modifier.height(48.dp)
                    ) {
                        Text(if (isEn) "Close" else "Tutup")
                    }
                }
            }
        }
    }
}

@Composable
private fun ScopeOptionRow(
    selected: Boolean,
    title: String,
    subtitle: String,
    accentMid: Color,
    tintBg: Color,
    borderColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(12.dp),
        color = if (selected) tintBg else MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (selected) 1.5.dp else 1.dp, if (selected) accentMid else borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RadioButton(
                selected = selected,
                onClick = null,
                colors = RadioButtonDefaults.colors(selectedColor = accentMid)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle,
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
