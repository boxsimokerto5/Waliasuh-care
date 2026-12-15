package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

data class PopupHeaderPalette(
    val gradientColors: List<Color>,
    val iconTint: Color,
    val iconBorderColor: Color,
    val contentColor: Color = Color.White
)

object PopupHeaderPalettes {
    /** Ungu / Royal Violet — Konseling, Pesan Shift, Akses */
    val PurpleViolet = PopupHeaderPalette(
        gradientColors = listOf(Color(0xFF3730A3), Color(0xFF5B21B6), Color(0xFF7C3AED)),
        iconTint = Color(0xFF5B21B6),
        iconBorderColor = Color(0xFFDDD6FE)
    )

    /** Ungu Lavender Lembut — Detail Rencana Berobat & Jadwal Kontrol */
    val LavenderCare = PopupHeaderPalette(
        gradientColors = listOf(Color(0xFF6D28D9), Color(0xFF8B5CF6), Color(0xFFA78BFA)),
        iconTint = Color(0xFF7C3AED),
        iconBorderColor = Color(0xFFEDE9FE)
    )

    /** Hijau Emerald — Sholat, Mengaji, Tabungan */
    val EmeraldGreen = PopupHeaderPalette(
        gradientColors = listOf(Color(0xFF065F46), Color(0xFF047857), Color(0xFF10B981)),
        iconTint = Color(0xFF047857),
        iconBorderColor = Color(0xFFA7F3D0)
    )

    /** Hijau Toska / Teal — Galeri Wali Asuh, Daftar Suci, Daftar Hadir */
    val TealOcean = PopupHeaderPalette(
        gradientColors = listOf(Color(0xFF115E59), Color(0xFF0F766E), Color(0xFF14B8A6)),
        iconTint = Color(0xFF0F766E),
        iconBorderColor = Color(0xFF99F6E4)
    )

    /** Merah Crimson–Coral — Pelanggaran, Hapus Akun, Peringatan */
    val CrimsonRed = PopupHeaderPalette(
        gradientColors = listOf(Color(0xFF991B1B), Color(0xFFDC2626), Color(0xFFF43F5E)),
        iconTint = Color(0xFFDC2626),
        iconBorderColor = Color(0xFFFECACA)
    )

    /** Kuning Emas / Golden Amber — Puasa, Ranking, Jurnal/Aturan */
    val GoldenYellow = PopupHeaderPalette(
        gradientColors = listOf(Color(0xFFD97706), Color(0xFFF59E0B), Color(0xFFFACC15)),
        iconTint = Color(0xFFB45309),
        iconBorderColor = Color(0xFFFEF08A),
        contentColor = Color(0xFF422006)
    )

    /** Amber Hangat (teks putih kontras) — Kalender, Catatan, Pedoman */
    val AmberBronze = PopupHeaderPalette(
        gradientColors = listOf(Color(0xFF92400E), Color(0xFFB45309), Color(0xFFD97706)),
        iconTint = Color(0xFFB45309),
        iconBorderColor = Color(0xFFFDE68A)
    )

    /** Biru Royal — Kunjungan, Tambah/Edit Siswa, Detail Siswa */
    val RoyalBlue = PopupHeaderPalette(
        gradientColors = listOf(Color(0xFF1E3A8A), Color(0xFF1D4ED8), Color(0xFF3B82F6)),
        iconTint = Color(0xFF1D4ED8),
        iconBorderColor = Color(0xFFBFDBFE)
    )

    /** Biru Langit / Cyan — Jadwal Wali, Notifikasi, Pencarian Siswa */
    val SkyCyan = PopupHeaderPalette(
        gradientColors = listOf(Color(0xFF075985), Color(0xFF0284C7), Color(0xFF06B6D4)),
        iconTint = Color(0xFF0284C7),
        iconBorderColor = Color(0xFFBAE6FD)
    )

    /** Pink / Rose — Catatan Haid, Daftar Haid, Fiqih Haid */
    val RosePink = PopupHeaderPalette(
        gradientColors = listOf(Color(0xFF9D174D), Color(0xFFDB2777), Color(0xFFF472B6)),
        iconTint = Color(0xFFBE185D),
        iconBorderColor = Color(0xFFFBCFE8)
    )

    /** Oranye Coral — Berobat, Hasil Medis, Laporan Bulanan */
    val WarmOrange = PopupHeaderPalette(
        gradientColors = listOf(Color(0xFF9A3412), Color(0xFFEA580C), Color(0xFFFB923C)),
        iconTint = Color(0xFFEA580C),
        iconBorderColor = Color(0xFFFED7AA)
    )

    /** Indigo — Pilih Anak Asuh, Cetak Kartu/PDF, Harapan & Pesan Ortu */
    val IndigoNavy = PopupHeaderPalette(
        gradientColors = listOf(Color(0xFF312E81), Color(0xFF4338CA), Color(0xFF6366F1)),
        iconTint = Color(0xFF4338CA),
        iconBorderColor = Color(0xFFC7D2FE)
    )

    /** Magenta Plum — Riwayat & Kartu Mengaji, Pengaturan Tampilan */
    val PlumMagenta = PopupHeaderPalette(
        gradientColors = listOf(Color(0xFF701A75), Color(0xFFA21CAF), Color(0xFFD946EF)),
        iconTint = Color(0xFFA21CAF),
        iconBorderColor = Color(0xFFF5D0FE)
    )

    /** Slate Teal — Pengaturan Admin, Import CSV, Ubah Password, Server */
    val SlateTeal = PopupHeaderPalette(
        gradientColors = listOf(Color(0xFF1E293B), Color(0xFF0F766E), Color(0xFF0284C7)),
        iconTint = Color(0xFF0F766E),
        iconBorderColor = Color(0xFF99F6E4)
    )
}

@Composable
fun PopupGradientHeader(
    title: String,
    subtitle: String? = null,
    icon: ImageVector,
    palette: PopupHeaderPalette,
    onDismiss: (() -> Unit)? = null,
    closeContentDescription: String = "Tutup",
    closeTestTag: String? = null,
    showDragHandle: Boolean = true,
    trailingContent: (@Composable RowScope.() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val isDarkContent = palette.contentColor != Color.White
    val handleAlpha = if (isDarkContent) 0.25f else 0.45f
    val subtitleColor = palette.contentColor.copy(alpha = if (isDarkContent) 0.80f else 0.88f)
    val closeBgColor = if (isDarkContent) {
        palette.contentColor.copy(alpha = 0.14f)
    } else {
        Color.White.copy(alpha = 0.20f)
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(Brush.horizontalGradient(palette.gradientColors))
            .padding(
                start = 16.dp,
                end = if (onDismiss != null) 8.dp else 16.dp,
                top = if (showDragHandle) 8.dp else 14.dp,
                bottom = 14.dp
            )
    ) {
        if (showDragHandle) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp),
                contentAlignment = Alignment.Center
            ) {
                Box(
                    modifier = Modifier
                        .width(38.dp)
                        .height(4.dp)
                        .clip(CircleShape)
                        .background(palette.contentColor.copy(alpha = handleAlpha))
                )
            }
        }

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
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.5.dp, palette.iconBorderColor, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = palette.iconTint,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        fontSize = 16.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = palette.contentColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    if (!subtitle.isNullOrBlank()) {
                        Text(
                            text = subtitle,
                            fontSize = 11.5.sp,
                            color = subtitleColor,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            if (trailingContent != null) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    content = trailingContent
                )
            }

            if (onDismiss != null) {
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier
                        .size(48.dp)
                        .let { if (closeTestTag != null) it.testTag(closeTestTag) else it }
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(closeBgColor),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = closeContentDescription,
                            tint = palette.contentColor,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}
