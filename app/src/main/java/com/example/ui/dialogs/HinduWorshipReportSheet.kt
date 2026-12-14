package com.example.ui.dialogs

import android.content.Intent
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectTransformGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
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
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.ZoomIn
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.rememberAsyncImagePainter
import com.example.R
import com.example.data.model.ChildStudent
import com.example.data.model.HinduWorshipHelper
import com.example.data.model.HinduWorshipRecord
import com.example.data.model.SchoolProfile
import com.example.util.DateUtils
import com.example.util.HinduWorshipPhotoLoader
import com.example.util.PdfReportGenerator
import com.example.util.i18n.LocalAppStrings
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HinduWorshipReportSheet(
    hinduStudents: List<ChildStudent>,
    records: List<HinduWorshipRecord>,
    schoolProfile: SchoolProfile,
    waliName: String,
    initialTab: Int = 0,
    onDeleteRecord: (HinduWorshipRecord) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val isEn = s.isEnglish
    val lang = s.language
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    val coroutineScope = rememberCoroutineScope()
    var selectedTypeFilter by remember(initialTab) { mutableStateOf("ALL") }
    var selectedStudentId by remember { mutableStateOf<Long?>(null) }
    var previewState by remember { mutableStateOf<Pair<HinduWorshipRecord, Int>?>(null) }
    var readyPdfFile by remember { mutableStateOf<File?>(null) }
    var isGeneratingPdf by remember { mutableStateOf(false) }

    val filteredRecords = remember(records, selectedTypeFilter, selectedStudentId) {
        records.filter { rec ->
            !rec.isDeleted &&
                (selectedTypeFilter == "ALL" || HinduWorshipHelper.normalizeType(rec.activityType) == selectedTypeFilter) &&
                (selectedStudentId == null || rec.studentId == selectedStudentId)
        }.sortedWith(compareByDescending<HinduWorshipRecord> { it.activityDate }.thenByDescending { it.createdAt })
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = null,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .testTag("sheet_hindu_worship_report")
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF9A3412), Color(0xFFB45309), Color(0xFFD97706))
                            )
                        )
                        .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 6.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .width(36.dp)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.45f))
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color.White)
                                    .border(1.5.dp, Color(0xFFFDE68A), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_menu_hindu),
                                    contentDescription = null,
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(CircleShape),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isEn) "Hindu Dharma Reports" else "Laporan & Galeri Agama Hindu",
                                    fontSize = 15.5.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (isEn) {
                                        "${filteredRecords.size} records • PDF Print & WhatsApp Share"
                                    } else {
                                        "${filteredRecords.size} catatan • Cetak PDF & Bagikan WA"
                                    },
                                    fontSize = 10.5.sp,
                                    color = Color(0xFFFEF3C7),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        IconButton(
                            onClick = onDismiss,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    Icons.Default.Close,
                                    contentDescription = if (isEn) "Close" else "Tutup",
                                    tint = Color.White,
                                    modifier = Modifier.size(17.dp)
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                if (isGeneratingPdf) return@Button
                                isGeneratingPdf = true
                                val snapshotRecords = filteredRecords
                                val filterSummary = selectedStudentId?.let { id ->
                                    hinduStudents.firstOrNull { it.id == id }?.name
                                } ?: HinduWorshipHelper.activityLabel(selectedTypeFilter, isEn)
                                    .takeIf { selectedTypeFilter != "ALL" }
                                    .orEmpty()
                                coroutineScope.launch {
                                    try {
                                        val preloaded = HinduWorshipPhotoLoader.preloadPhotosForPdfRecords(
                                            context = context,
                                            records = snapshotRecords
                                        )
                                        val pdf = withContext(Dispatchers.IO) {
                                            PdfReportGenerator.generateHinduWorshipPdf(
                                                context = context,
                                                records = snapshotRecords,
                                                students = hinduStudents,
                                                schoolProfile = schoolProfile,
                                                filterTitle = filterSummary,
                                                waliName = waliName,
                                                preloadedPhotos = preloaded
                                            )
                                        }
                                        if (pdf != null) {
                                            readyPdfFile = pdf
                                        } else {
                                            Toast.makeText(
                                                context,
                                                if (isEn) "Failed to generate PDF report." else "Gagal membuat PDF laporan Hindu.",
                                                Toast.LENGTH_SHORT
                                            ).show()
                                        }
                                    } finally {
                                        isGeneratingPdf = false
                                    }
                                }
                            },
                            enabled = !isGeneratingPdf,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB45309)),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_hindu_export_pdf")
                        ) {
                            if (isGeneratingPdf) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    strokeWidth = 2.dp,
                                    color = Color.White
                                )
                            } else {
                                Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isGeneratingPdf) {
                                    if (isEn) "Preparing PDF..." else "Menyiapkan PDF..."
                                } else {
                                    if (isEn) "Print PDF" else "Cetak PDF"
                                },
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                val waText = HinduWorshipHelper.buildDailyWhatsappSummary(
                                    records = filteredRecords,
                                    students = hinduStudents,
                                    filterTitle = if (isEn) "Hindu Dharma Worship Log" else "Rekap Kegiatan Harian Hindu",
                                    waliName = waliName,
                                    isEn = isEn
                                )
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, waText)
                                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                                }
                                runCatching {
                                    context.startActivity(
                                        Intent.createChooser(
                                            sendIntent,
                                            if (isEn) "Share Report" else "Bagikan Laporan Hindu"
                                        ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                                    )
                                }
                            },
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = if (isDark) Color(0xFF064E3B).copy(alpha = 0.3f) else Color(0xFFF0FDF4)
                            ),
                            border = BorderStroke(1.dp, Color(0xFF16A34A)),
                            modifier = Modifier
                                .weight(1f)
                                .heightIn(min = 48.dp)
                                .testTag("btn_hindu_share_wa")
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, tint = Color(0xFF15803D), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (isEn) "Share WA" else "Bagikan WA", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        FilterChip(
                            selected = selectedTypeFilter == "ALL",
                            onClick = { selectedTypeFilter = "ALL" },
                            label = { Text(if (isEn) "All Types" else "Semua", fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Color(0xFFFEF3C7),
                                selectedLabelColor = Color(0xFF9A3412)
                            )
                        )
                        HinduWorshipHelper.ALL_TYPES.forEach { t ->
                            val vis = hinduActivityVisual(t)
                            FilterChip(
                                selected = selectedTypeFilter == t,
                                onClick = { selectedTypeFilter = t },
                                label = { Text(HinduWorshipHelper.activityShortLabel(t, isEn), fontSize = 11.sp, fontWeight = FontWeight.SemiBold) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = if (isDark) vis.bgDark else vis.bgLight,
                                    selectedLabelColor = if (isDark) Color.White else vis.accent
                                )
                            )
                        }
                    }

                    if (hinduStudents.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(5.dp)
                        ) {
                            FilterChip(
                                selected = selectedStudentId == null,
                                onClick = { selectedStudentId = null },
                                label = { Text(if (isEn) "All Students" else "Semua Anak", fontSize = 11.sp) }
                            )
                            hinduStudents.forEach { st ->
                                FilterChip(
                                    selected = selectedStudentId == st.id,
                                    onClick = { selectedStudentId = st.id },
                                    label = { Text(st.name, fontSize = 11.sp) }
                                )
                            }
                        }
                    }

                    LazyColumn(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f, fill = false)
                            .heightIn(min = 200.dp, max = 410.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp)
                    ) {
                        if (filteredRecords.isEmpty()) {
                            item {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 28.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = if (isEn) "No Hindu worship records match this filter." else "Belum ada catatan kegiatan Hindu untuk filter ini.",
                                        fontSize = 12.5.sp,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        } else {
                            items(filteredRecords, key = { "rep_hnd_${it.id}" }) { rec ->
                                val hasPhoto = HinduWorshipHelper.hasAnyPhoto(rec)
                                val remDays = HinduWorshipHelper.remainingDays(rec)
                                val vis = hinduActivityVisual(rec.activityType)
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("card_hindu_record_${rec.id}"),
                                    shape = RoundedCornerShape(13.dp),
                                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                    border = BorderStroke(1.dp, vis.borderLight.copy(alpha = 0.7f))
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(IntrinsicSize.Min)
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .width(4.dp)
                                                .fillMaxHeight()
                                                .background(vis.accent)
                                        )
                                        Column(
                                            modifier = Modifier
                                                .weight(1f)
                                                .padding(horizontal = 11.dp, vertical = 9.dp),
                                            verticalArrangement = Arrangement.spacedBy(5.dp)
                                        ) {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.SpaceBetween,
                                                verticalAlignment = Alignment.CenterVertically
                                            ) {
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(rec.studentName, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                                                    Surface(
                                                        shape = RoundedCornerShape(6.dp),
                                                        color = if (isDark) vis.bgDark else vis.bgLight,
                                                        modifier = Modifier.padding(top = 2.dp)
                                                    ) {
                                                        Text(
                                                            text = "${HinduWorshipHelper.activityLabel(rec.activityType, isEn)} • ${DateUtils.formatShortDate(rec.activityDate, lang)}",
                                                            fontSize = 10.sp,
                                                            color = if (isDark) Color.White else vis.accent,
                                                            fontWeight = FontWeight.Bold,
                                                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                                        )
                                                    }
                                                }
                                                IconButton(
                                                    onClick = { onDeleteRecord(rec) },
                                                    modifier = Modifier
                                                        .size(48.dp)
                                                        .testTag("btn_delete_hindu_record_${rec.id}")
                                                ) {
                                                    Icon(
                                                        Icons.Default.Delete,
                                                        contentDescription = if (isEn) "Delete" else "Hapus",
                                                        tint = MaterialTheme.colorScheme.error,
                                                        modifier = Modifier.size(18.dp)
                                                    )
                                                }
                                            }

                                            if (rec.title.isNotBlank()) {
                                                Text(rec.title, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                            }
                                            if (rec.notes.isNotBlank()) {
                                                Text(rec.notes, fontSize = 11.5.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }

                                            val photoEntries = HinduWorshipHelper.extractPhotoEntries(rec)
                                            if (hasPhoto && !HinduWorshipHelper.isProofExpired(rec) && photoEntries.isNotEmpty()) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                                ) {
                                                    photoEntries.forEachIndexed { idx, photoItem ->
                                                        Box(
                                                            modifier = Modifier
                                                                .weight(1f)
                                                                .height(if (photoEntries.size == 1) 130.dp else 118.dp)
                                                                .clip(RoundedCornerShape(10.dp))
                                                                .clickable { previewState = rec to idx }
                                                                .testTag("img_hindu_report_photo_${rec.id}_$idx")
                                                        ) {
                                                            Image(
                                                                painter = rememberAsyncImagePainter(photoItem.primaryModel),
                                                                contentDescription = rec.title.ifBlank { rec.studentName },
                                                                contentScale = ContentScale.Crop,
                                                                modifier = Modifier.fillMaxSize()
                                                            )
                                                            Surface(
                                                                shape = RoundedCornerShape(8.dp),
                                                                color = Color.Black.copy(alpha = 0.6f),
                                                                modifier = Modifier
                                                                    .align(Alignment.BottomEnd)
                                                                    .padding(6.dp)
                                                            ) {
                                                                Row(
                                                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp),
                                                                    verticalAlignment = Alignment.CenterVertically,
                                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                                ) {
                                                                    Icon(Icons.Default.ZoomIn, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                                                                    val label = when {
                                                                        photoEntries.size > 1 -> "${idx + 1}/${photoEntries.size}"
                                                                        remDays > 0 -> "${remDays}h"
                                                                        else -> "Foto"
                                                                    }
                                                                    Text(
                                                                        text = label,
                                                                        fontSize = 10.sp,
                                                                        color = Color.White,
                                                                        fontWeight = FontWeight.Bold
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
                            }
                        }
                    }
                }
            }
        }
    }

    // Zoomable Photo Preview BottomSheet
    previewState?.let { (rec, initialIdx) ->
        val entries = HinduWorshipHelper.extractPhotoEntries(rec)
        var activeIdx by remember(rec.id, initialIdx) {
            mutableStateOf(initialIdx.coerceIn(0, (entries.size - 1).coerceAtLeast(0)))
        }
        val activeModel = entries.getOrNull(activeIdx)?.primaryModel
            ?: rec.photoUrl.ifBlank { rec.photoFallbackUrl.ifBlank { rec.localPhotoPath } }
        ModalBottomSheet(
            onDismissRequest = { previewState = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            dragHandle = null,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(rec.studentName, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Text(
                            text = HinduWorshipHelper.activityLabel(rec.activityType, isEn),
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(onClick = { previewState = null }, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Default.Close, contentDescription = if (isEn) "Close" else "Tutup")
                    }
                }
                if (entries.size > 1) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        entries.forEachIndexed { idx, _ ->
                            FilterChip(
                                selected = activeIdx == idx,
                                onClick = { activeIdx = idx },
                                label = { Text(if (isEn) "Photo ${idx + 1}" else "Foto ${idx + 1}", fontWeight = FontWeight.Bold) }
                            )
                        }
                    }
                }
                var scale by remember(activeModel) { mutableFloatStateOf(1f) }
                var offset by remember(activeModel) { mutableStateOf(Offset.Zero) }
                var boxSize by remember { mutableStateOf(IntSize.Zero) }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.Black)
                        .clipToBounds()
                        .onSizeChanged { boxSize = it }
                        .pointerInput(activeModel) {
                            detectTapGestures(onDoubleTap = {
                                if (scale > 1.05f) {
                                    scale = 1f
                                    offset = Offset.Zero
                                } else {
                                    scale = 2.4f
                                }
                            })
                        }
                        .pointerInput(activeModel) {
                            detectTransformGestures { _, pan, zoom, _ ->
                                val newScale = (scale * zoom).coerceIn(1f, 4f)
                                scale = newScale
                                if (newScale > 1f) {
                                    val maxX = ((boxSize.width * (newScale - 1f)) / 2f).coerceAtLeast(0f)
                                    val maxY = ((boxSize.height * (newScale - 1f)) / 2f).coerceAtLeast(0f)
                                    offset = Offset(
                                        (offset.x + pan.x).coerceIn(-maxX, maxX),
                                        (offset.y + pan.y).coerceIn(-maxY, maxY)
                                    )
                                } else {
                                    offset = Offset.Zero
                                }
                            }
                        }
                ) {
                    Image(
                        painter = rememberAsyncImagePainter(activeModel),
                        contentDescription = rec.title.ifBlank { rec.studentName },
                        contentScale = ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer(
                                scaleX = scale,
                                scaleY = scale,
                                translationX = offset.x,
                                translationY = offset.y
                            )
                    )
                }
                Button(
                    onClick = { previewState = null },
                    modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
                ) {
                    Text(if (isEn) "Close" else "Tutup")
                }
            }
        }
    }

    // PDF Share Sheet
    readyPdfFile?.let { file ->
        ModalBottomSheet(
            onDismissRequest = { readyPdfFile = null },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            dragHandle = null,
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (isEn) "Hindu Dharma PDF Ready" else "PDF Kegiatan Hindu Siap",
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = if (isEn) "Share or open this Hindu Dharma daily activity PDF report." else "Bagikan atau buka laporan PDF kegiatan harian Agama Hindu ini.",
                    fontSize = 12.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { readyPdfFile = null },
                        modifier = Modifier.weight(0.8f).heightIn(min = 48.dp)
                    ) {
                        Text(if (isEn) "Close" else "Tutup")
                    }
                    Button(
                        onClick = {
                            PdfReportGenerator.shareHinduWorshipPdf(
                                context = context,
                                pdfFile = file,
                                subject = if (isEn) "Hindu Dharma Activity Report" else "Rekap Kegiatan Harian Hindu",
                                text = HinduWorshipHelper.buildDailyWhatsappSummary(
                                    records = filteredRecords,
                                    students = hinduStudents,
                                    filterTitle = "",
                                    waliName = waliName,
                                    isEn = isEn
                                )
                            )
                            readyPdfFile = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB45309)),
                        modifier = Modifier.weight(1.4f).heightIn(min = 48.dp)
                    ) {
                        Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (isEn) "Share PDF" else "Bagikan PDF", fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
