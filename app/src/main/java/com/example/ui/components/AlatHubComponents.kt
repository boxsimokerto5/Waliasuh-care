package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DocumentScanner
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.CamScanHelper
import com.example.data.model.CamScanRecord
import com.example.util.i18n.LocalAppStrings

/**
 * Konten kategori "Alat" yang dapat digunakan di CategoryHubOverlay (Wali Asuh)
 * maupun AlatToolsHubOverlay (Portal Orang Tua).
 * Dirancang modular agar mudah ditambah alat utilitas lain di masa mendatang.
 */
fun LazyListScope.alatCategoryItems(
    isEn: Boolean,
    scanRecords: List<CamScanRecord>,
    onOpenCamScanner: (autoLaunchCamera: Boolean) -> Unit,
    onOpenPdfMerger: () -> Unit = {},
    onOpenPdfCompress: () -> Unit = {},
    onOpenPdfSplit: () -> Unit = {},
    onOpenPdfToImages: () -> Unit = {},
    onOpenImagesToPdf: () -> Unit = {},
    onOpenPdfSign: () -> Unit = {},
    onOpenTimestampPhoto: () -> Unit = {},
    onOpenPhotoCollage: () -> Unit = {},
    onOpenPhotoCompress: () -> Unit = {},
    onOpenOcrText: () -> Unit = {},
    onOpenQrUtility: () -> Unit = {},
    onOpenAgeBmiCalc: () -> Unit = {}
) {
    val totalDocs = scanRecords.size
    val totalBytes = scanRecords.sumOf { it.totalSizeBytes }

    item {
        Text(
            text = if (isEn) "Scanner & Camera" else "Pemindai Dokumen",
            fontSize = 13.sp,
            fontWeight = FontWeight.ExtraBold,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
        )
    }

    item {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CartoonMenuCard(
                title = "Cam Scanner",
                subtitle = if (isEn) "HD Camera, History, JPG & PDF" else "Kamera Scan, Riwayat, JPG HD & PDF",
                imageRes = R.drawable.img_menu_cam_scanner_1797459981161,
                badgeText = if (totalDocs > 0) {
                    if (isEn) "$totalDocs Scans" else "$totalDocs Riwayat"
                } else {
                    "HD JPG • PDF"
                },
                badgeBg = Color(0xFFCCFBF1),
                badgeColor = Color(0xFF0F766E),
                bgGradient = listOf(Color(0xFFF0FDFA), Color(0xFFE0F2FE)),
                borderColor = Color(0xFF99F6E4),
                onClick = { onOpenCamScanner(false) },
                testTag = "card_alat_cam_scanner",
                modifier = Modifier.weight(1f)
            )

            CartoonMenuCard(
                title = if (isEn) "Quick Camera Scan" else "Scan Cepat Kamera",
                subtitle = if (isEn) "Open edge-crop scanner now" else "Langsung buka kamera scanner",
                imageRes = R.drawable.img_menu_alat_1797459980182,
                badgeText = if (isEn) "Auto Crop" else "Deteksi Tepi",
                badgeBg = Color(0xFFE0E7FF),
                badgeColor = Color(0xFF3730A3),
                bgGradient = listOf(Color(0xFFEEF2FF), Color(0xFFF0F9FF)),
                borderColor = Color(0xFFC7D2FE),
                onClick = { onOpenCamScanner(true) },
                testTag = "card_alat_cam_scanner_quick",
                modifier = Modifier.weight(1f)
            )
        }
    }

    item {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp, start = 2.dp, end = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isEn) "Local PDF Utilities" else "Pengolah PDF Lokal",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFFEE2E2)
            ) {
                Text(
                    text = if (isEn) "Device Only • No DB" else "Di HP • Tanpa Database",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFFB91C1C),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }

    item {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CartoonMenuCard(
                title = "PDF Merger",
                subtitle = if (isEn) "Combine 2+ PDFs locally" else "Gabung 2+ file PDF",
                imageRes = R.drawable.img_menu_pdf_merger_1797463345762,
                badgeText = if (isEn) "Merge PDF" else "Gabung PDF",
                badgeBg = Color(0xFFFEE2E2),
                badgeColor = Color(0xFFB91C1C),
                bgGradient = listOf(Color(0xFFFFF1F2), Color(0xFFFFE4E6)),
                borderColor = Color(0xFFFECDD3),
                onClick = onOpenPdfMerger,
                testTag = "card_alat_pdf_merger",
                modifier = Modifier.weight(1f)
            )

            CartoonMenuCard(
                title = if (isEn) "Compress PDF" else "Kompres PDF",
                subtitle = if (isEn) "Shrink size for WA & portal" else "Perkecil ukuran MB file",
                imageRes = R.drawable.menu_pdf_compress_1797475367238,
                badgeText = if (isEn) "Reduce MB" else "Hemat Kuota",
                badgeBg = Color(0xFFFEF3C7),
                badgeColor = Color(0xFFB45309),
                bgGradient = listOf(Color(0xFFFFFBEB), Color(0xFFFEF3C7)),
                borderColor = Color(0xFFFDE68A),
                onClick = onOpenPdfCompress,
                testTag = "card_alat_pdf_compress",
                modifier = Modifier.weight(1f)
            )
        }
    }

    item {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CartoonMenuCard(
                title = if (isEn) "Split & Arrange" else "Pisah & Atur PDF",
                subtitle = if (isEn) "Pick, delete & rotate pages" else "Pilih, hapus & putar halaman",
                imageRes = R.drawable.menu_pdf_split_1797475367206,
                badgeText = if (isEn) "Split & Rotate" else "Pisah Halaman",
                badgeBg = Color(0xFFE0F2FE),
                badgeColor = Color(0xFF0369A1),
                bgGradient = listOf(Color(0xFFF0F9FF), Color(0xFFE0F2FE)),
                borderColor = Color(0xFFBAE6FD),
                onClick = onOpenPdfSplit,
                testTag = "card_alat_pdf_split",
                modifier = Modifier.weight(1f)
            )

            CartoonMenuCard(
                title = if (isEn) "PDF to Images" else "PDF ke Gambar",
                subtitle = if (isEn) "Save pages as JPG to gallery" else "Ekspor halaman ke Galeri",
                imageRes = R.drawable.menu_pdf_images_1797475369262,
                badgeText = "JPG Galeri",
                badgeBg = Color(0xFFD1FAE5),
                badgeColor = Color(0xFF047857),
                bgGradient = listOf(Color(0xFFECFDF5), Color(0xFFD1FAE5)),
                borderColor = Color(0xFFA7F3D0),
                onClick = onOpenPdfToImages,
                testTag = "card_alat_pdf_to_img",
                modifier = Modifier.weight(1f)
            )
        }
    }

    item {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CartoonMenuCard(
                title = if (isEn) "Images to PDF" else "Foto ke PDF",
                subtitle = if (isEn) "Convert gallery photos to PDF" else "Susun foto galeri jadi PDF",
                imageRes = R.drawable.menu_images_pdf_1797475368096,
                badgeText = if (isEn) "Gallery -> PDF" else "Galeri -> PDF",
                badgeBg = Color(0xFFEDE9FE),
                badgeColor = Color(0xFF5B21B6),
                bgGradient = listOf(Color(0xFFF5F3FF), Color(0xFFEDE9FE)),
                borderColor = Color(0xFFDDD6FE),
                onClick = onOpenImagesToPdf,
                testTag = "card_alat_img_to_pdf",
                modifier = Modifier.weight(1f)
            )

            CartoonMenuCard(
                title = if (isEn) "Sign PDF" else "Tanda Tangan PDF",
                subtitle = if (isEn) "Draw signature & stamp page" else "Tanda tangan & stempel HP",
                imageRes = R.drawable.menu_pdf_sign_1797475367952,
                badgeText = if (isEn) "Sign & Stamp" else "TTD & Stempel",
                badgeBg = Color(0xFFDBEAFE),
                badgeColor = Color(0xFF1D4ED8),
                bgGradient = listOf(Color(0xFFEFF6FF), Color(0xFFDBEAFE)),
                borderColor = Color(0xFFBFDBFE),
                onClick = onOpenPdfSign,
                testTag = "card_alat_pdf_sign",
                modifier = Modifier.weight(1f)
            )
        }
    }

    item {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 6.dp, start = 2.dp, end = 2.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isEn) "Photo, Text & Field Tools" else "Utilitas Foto, Teks & Lapangan",
                fontSize = 13.sp,
                fontWeight = FontWeight.ExtraBold,
                color = MaterialTheme.colorScheme.onBackground
            )
            Surface(
                shape = RoundedCornerShape(8.dp),
                color = Color(0xFFCCFBF1)
            ) {
                Text(
                    text = if (isEn) "Offline • No DB" else "Lokal • Offline",
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF0F766E),
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                )
            }
        }
    }

    item {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CartoonMenuCard(
                title = if (isEn) "Timestamp Photo" else "Foto Stempel Waktu",
                subtitle = if (isEn) "Date, time & activity badge" else "Tanggal, jam & lokasi bukti",
                imageRes = R.drawable.img_menu_timestamp_photo_1797478829720,
                badgeText = if (isEn) "Evidence JPG" else "Bukti Lapangan",
                badgeBg = Color(0xFFCCFBF1),
                badgeColor = Color(0xFF0F766E),
                bgGradient = listOf(Color(0xFFF0FDFA), Color(0xFFCCFBF1)),
                borderColor = Color(0xFF99F6E4),
                onClick = onOpenTimestampPhoto,
                testTag = "card_alat_timestamp_photo",
                modifier = Modifier.weight(1f)
            )

            CartoonMenuCard(
                title = if (isEn) "2-in-1 Collage" else "Kolase Foto 2-in-1",
                subtitle = if (isEn) "KTP+KK & Before-After" else "Gabung KTP/KK & Before-After",
                imageRes = R.drawable.img_menu_photo_collage_1797478826758,
                badgeText = if (isEn) "2–4 Photos" else "Kolase JPG",
                badgeBg = Color(0xFFE0F2FE),
                badgeColor = Color(0xFF0369A1),
                bgGradient = listOf(Color(0xFFF0F9FF), Color(0xFFE0F2FE)),
                borderColor = Color(0xFFBAE6FD),
                onClick = onOpenPhotoCollage,
                testTag = "card_alat_photo_collage",
                modifier = Modifier.weight(1f)
            )
        }
    }

    item {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CartoonMenuCard(
                title = if (isEn) "Compress Photos" else "Kompres Foto Massal",
                subtitle = if (isEn) "Shrink photos for WA chat" else "Perkecil MB banyak foto",
                imageRes = R.drawable.img_menu_photo_compress_1797478826125,
                badgeText = if (isEn) "Batch JPG" else "Hemat Kuota",
                badgeBg = Color(0xFFFFEDD5),
                badgeColor = Color(0xFFC2410C),
                bgGradient = listOf(Color(0xFFFFF7ED), Color(0xFFFFEDD5)),
                borderColor = Color(0xFFFED7AA),
                onClick = onOpenPhotoCompress,
                testTag = "card_alat_photo_compress",
                modifier = Modifier.weight(1f)
            )

            CartoonMenuCard(
                title = if (isEn) "OCR Photo Text" else "OCR Foto ke Teks",
                subtitle = if (isEn) "Copy text off photos offline" else "Salin teks dari foto surat",
                imageRes = R.drawable.img_menu_ocr_text_1797478827803,
                badgeText = if (isEn) "Offline OCR" else "Salin Teks",
                badgeBg = Color(0xFFE0E7FF),
                badgeColor = Color(0xFF4338CA),
                bgGradient = listOf(Color(0xFFEEF2FF), Color(0xFFE0E7FF)),
                borderColor = Color(0xFFC7D2FE),
                onClick = onOpenOcrText,
                testTag = "card_alat_ocr_text",
                modifier = Modifier.weight(1f)
            )
        }
    }

    item {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            CartoonMenuCard(
                title = if (isEn) "QR Scan & Maker" else "Scan & Buat QR",
                subtitle = if (isEn) "Read barcodes or export QR" else "Pindai QR & buat gambar QR",
                imageRes = R.drawable.img_menu_qr_tool_1797478827403,
                badgeText = "QR • Barcode",
                badgeBg = Color(0xFFEDE9FE),
                badgeColor = Color(0xFF6D28D9),
                bgGradient = listOf(Color(0xFFF5F3FF), Color(0xFFEDE9FE)),
                borderColor = Color(0xFFDDD6FE),
                onClick = onOpenQrUtility,
                testTag = "card_alat_qr_utility",
                modifier = Modifier.weight(1f)
            )

            CartoonMenuCard(
                title = if (isEn) "Age & BMI Calc" else "Hitung Umur & IMT",
                subtitle = if (isEn) "Exact age & nutrition check" else "Umur akurat & cek gizi anak",
                imageRes = R.drawable.img_doctor_panda,
                badgeText = if (isEn) "Quick Calc" else "Kalkulator Anak",
                badgeBg = Color(0xFFD1FAE5),
                badgeColor = Color(0xFF047857),
                bgGradient = listOf(Color(0xFFECFDF5), Color(0xFFD1FAE5)),
                borderColor = Color(0xFFA7F3D0),
                onClick = onOpenAgeBmiCalc,
                testTag = "card_alat_age_bmi",
                modifier = Modifier.weight(1f)
            )
        }
    }

    item {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, Color(0xFFCBD5E1))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        shape = CircleShape,
                        color = Color(0xFF0F766E).copy(alpha = 0.12f),
                        modifier = Modifier.size(34.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Default.DocumentScanner,
                                contentDescription = null,
                                tint = Color(0xFF0F766E),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEn) "Cam Scanner Capabilities" else "Ringkasan Fitur Cam Scanner",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (totalDocs > 0) {
                                if (isEn) {
                                    "$totalDocs saved document(s) • ${CamScanHelper.formatFileSize(totalBytes)} on device"
                                } else {
                                    "$totalDocs dokumen tersimpan • ${CamScanHelper.formatFileSize(totalBytes)} di perangkat"
                                }
                            } else {
                                if (isEn) "No saved scans yet on this device" else "Belum ada riwayat scan tersimpan di HP ini"
                            },
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    AlatFeatureBadge(
                        icon = Icons.Default.CameraAlt,
                        label = if (isEn) "Auto Straighten" else "Crop & Lurus Otomatis",
                        color = Color(0xFF0F766E),
                        modifier = Modifier.weight(1f)
                    )
                    AlatFeatureBadge(
                        icon = Icons.Default.PictureAsPdf,
                        label = if (isEn) "Share HD JPG & PDF" else "Share JPG HD & PDF",
                        color = Color(0xFF0369A1),
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }

    item {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
            ),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = Color(0xFF4338CA).copy(alpha = 0.12f),
                    modifier = Modifier.size(34.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Build,
                            contentDescription = null,
                            tint = Color(0xFF4338CA),
                            modifier = Modifier.size(17.dp)
                        )
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isEn) "Local Utilities Hub" else "Pusat Alat & Pengolah PDF",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (isEn) {
                            "All PDF tools process offline on your phone and download straight to device storage without saving to any database."
                        } else {
                            "Seluruh alat pengolah PDF diproses lokal di HP dan hasilnya langsung didownload ke perangkat tanpa disimpan ke database."
                        },
                        fontSize = 11.sp,
                        lineHeight = 15.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
private fun AlatFeatureBadge(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(10.dp),
        color = color.copy(alpha = 0.08f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(15.dp)
            )
            Text(
                text = label,
                fontSize = 10.5.sp,
                fontWeight = FontWeight.SemiBold,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

/**
 * Overlay Hub "Alat" khusus Portal Orang Tua agar konsisten dengan CategoryHubOverlay pada Wali Asuh.
 */
@Composable
fun ParentAlatHubOverlay(
    visible: Boolean,
    contextPillText: String,
    scanRecords: List<CamScanRecord>,
    onDismiss: () -> Unit,
    onOpenCamScanner: (autoLaunchCamera: Boolean) -> Unit,
    onOpenPdfMerger: () -> Unit = {},
    onOpenPdfCompress: () -> Unit = {},
    onOpenPdfSplit: () -> Unit = {},
    onOpenPdfToImages: () -> Unit = {},
    onOpenImagesToPdf: () -> Unit = {},
    onOpenPdfSign: () -> Unit = {},
    onOpenTimestampPhoto: () -> Unit = {},
    onOpenPhotoCollage: () -> Unit = {},
    onOpenPhotoCompress: () -> Unit = {},
    onOpenOcrText: () -> Unit = {},
    onOpenQrUtility: () -> Unit = {},
    onOpenAgeBmiCalc: () -> Unit = {}
) {
    if (visible) {
        BackHandler { onDismiss() }
    }

    AnimatedVisibility(
        visible = visible,
        enter = slideInHorizontally(animationSpec = tween(260)) { fullWidth -> fullWidth } + fadeIn(animationSpec = tween(200)),
        exit = slideOutHorizontally(animationSpec = tween(220)) { fullWidth -> fullWidth } + fadeOut(animationSpec = tween(180))
    ) {
        val s = LocalAppStrings.current
        val isEn = s.isEnglish
        val gradientColors = listOf(Color(0xFF0F766E), Color(0xFF0369A1))
        val shieldInteraction = remember { MutableInteractionSource() }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.horizontalGradient(gradientColors))
                .testTag("parent_alat_hub_overlay")
        ) {
            Box(
                modifier = Modifier
                    .matchParentSize()
                    .clickable(interactionSource = shieldInteraction, indication = null, onClick = {})
            )
            Column(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(start = 14.dp, end = 14.dp, top = 10.dp, bottom = 18.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = 640.dp)
                            .align(Alignment.Center),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = Color.White,
                                    shadowElevation = 4.dp,
                                    modifier = Modifier
                                        .size(48.dp)
                                        .clip(CircleShape)
                                        .clickable(onClick = onDismiss)
                                        .testTag("btn_close_parent_alat_hub")
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.Close,
                                            contentDescription = s.nav.close,
                                            tint = Color(0xFF0F172A),
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                }

                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .background(Color.Black.copy(alpha = 0.28f))
                                        .padding(horizontal = 12.dp, vertical = 7.dp)
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Icon(
                                            imageVector = Icons.Default.LocationOn,
                                            contentDescription = null,
                                            tint = Color.White,
                                            modifier = Modifier.size(14.dp)
                                        )
                                        Spacer(modifier = Modifier.width(5.dp))
                                        Text(
                                            text = contextPillText.ifBlank { "Portal Orang Tua" },
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = Color.White,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                shadowElevation = 4.dp,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(CircleShape)
                                    .clickable { onOpenCamScanner(true) }
                                    .testTag("btn_quick_action_parent_alat_hub")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Default.DocumentScanner,
                                        contentDescription = if (isEn) "Open Camera Scanner" else "Buka Kamera Scanner",
                                        tint = gradientColors.first(),
                                        modifier = Modifier.size(21.dp)
                                    )
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(54.dp)
                                    .shadow(4.dp, CircleShape)
                                    .clip(CircleShape)
                                    .background(Color.White),
                                contentAlignment = Alignment.Center
                            ) {
                                Image(
                                    painter = painterResource(id = R.drawable.img_menu_alat_1797459980182),
                                    contentDescription = if (isEn) "Tools" else "Alat",
                                    modifier = Modifier.size(50.dp),
                                    contentScale = ContentScale.Crop
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isEn) "Tools & Utilities" else "Alat & Utilitas",
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                val subtitle = if (scanRecords.isNotEmpty()) {
                                    if (isEn) {
                                        "Cam Scanner (${scanRecords.size}) & Local PDF Merger"
                                    } else {
                                        "Cam Scanner (${scanRecords.size}) & PDF Merger Lokal"
                                    }
                                } else {
                                    if (isEn) {
                                        "Cam Scanner & Local PDF Merger"
                                    } else {
                                        "Cam Scanner & PDF Merger Lokal"
                                    }
                                }
                                Text(
                                    text = subtitle,
                                    fontSize = 12.sp,
                                    color = Color.White.copy(alpha = 0.9f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }

                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    shape = RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp),
                    color = MaterialTheme.colorScheme.background,
                    tonalElevation = 0.dp
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        LazyColumn(
                            modifier = Modifier
                                .fillMaxSize()
                                .widthIn(max = 640.dp)
                                .navigationBarsPadding()
                                .testTag("list_parent_alat_hub_content"),
                            contentPadding = PaddingValues(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 28.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            alatCategoryItems(
                                isEn = isEn,
                                scanRecords = scanRecords,
                                onOpenCamScanner = onOpenCamScanner,
                                onOpenPdfMerger = onOpenPdfMerger,
                                onOpenPdfCompress = onOpenPdfCompress,
                                onOpenPdfSplit = onOpenPdfSplit,
                                onOpenPdfToImages = onOpenPdfToImages,
                                onOpenImagesToPdf = onOpenImagesToPdf,
                                onOpenPdfSign = onOpenPdfSign,
                                onOpenTimestampPhoto = onOpenTimestampPhoto,
                                onOpenPhotoCollage = onOpenPhotoCollage,
                                onOpenPhotoCompress = onOpenPhotoCompress,
                                onOpenOcrText = onOpenOcrText,
                                onOpenQrUtility = onOpenQrUtility,
                                onOpenAgeBmiCalc = onOpenAgeBmiCalc
                            )
                        }
                    }
                }
            }
        }
    }
}
