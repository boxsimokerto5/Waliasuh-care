package com.example.ui.components

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material.icons.filled.SelfImprovement
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ChildStudent
import com.example.data.model.HinduWorshipHelper
import com.example.data.model.HinduWorshipRecord
import com.example.data.model.StudentReligionHelper
import com.example.util.DateUtils
import com.example.util.i18n.AppLanguage

internal fun LazyListScope.hinduCategoryItems(
    isEn: Boolean,
    lang: AppLanguage,
    allStudents: List<ChildStudent>,
    claimedStudents: List<ChildStudent>,
    hinduWorshipRecords: List<HinduWorshipRecord>,
    waliName: String,
    canManageHinduClaim: Boolean = false,
    onOpenClaimHinduStudents: () -> Unit,
    onOpenInputHinduWorship: (initialTab: Int, defaultType: String, targetStudent: ChildStudent?) -> Unit,
    onOpenHinduReport: (initialTab: Int) -> Unit,
    onOpenHinduScripture: () -> Unit
) {
    val hinduStudents = allStudents
        .filter { StudentReligionHelper.isHindu(it) }
        .distinctBy { it.id }

    val activeRecords = hinduWorshipRecords
        .filter { !it.isDeleted }
        .sortedWith(compareByDescending<HinduWorshipRecord> { it.activityDate }.thenByDescending { it.createdAt })

    val todayKey = HinduWorshipHelper.todayDateKey()
    val todayRecords = activeRecords.filter {
        it.dateKey == todayKey || DateUtils.isToday(it.activityDate)
    }
    val triSandhyaCount = activeRecords.count { HinduWorshipHelper.isTriSandhya(it.activityType) }
    val puraCount = activeRecords.count { HinduWorshipHelper.normalizeType(it.activityType) == HinduWorshipRecord.TYPE_SEMBAHYANG_PURA }
    val dharmaCount = activeRecords.count { HinduWorshipHelper.isExtraType(it.activityType) }

    // 1. Auto-Portal & Sholat/Mengaji Exclusion Policy Card
    item(key = "hub_hindu_info") {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("card_hindu_hub_info"),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = Color(0xFFFFFBEB)),
            border = BorderStroke(1.dp, Color(0xFFFCD34D))
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFFEF3C7)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.AutoAwesome,
                        contentDescription = if (isEn) "Hindu Dharma Sync" else "Sinkronisasi Agama Hindu",
                        tint = Color(0xFFB45309),
                        modifier = Modifier.size(18.dp)
                    )
                }
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFFB45309)
                        ) {
                            Text(
                                text = if (isEn) "AUTO PORTAL & FILTER" else "OTOMATIS PORTAL & FILTER",
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF0F766E)
                        ) {
                            Text(
                                text = if (isEn) "FASTING KEPT" else "PUASA TETAP IKUT",
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = if (isEn) {
                            "Students claimed as Hindu are automatically excluded from Muslim Sholat & Mengaji lists (Fasting stays active), and Hindu Dharma logs & Sacred Library automatically appear on their Parent Portal."
                        } else {
                            "Anak yang diklaim beragama Hindu otomatis tidak masuk daftar Absen Sholat & Mengaji (Puasa tetap ikut), serta otomatis mengaktifkan menu Agama Hindu, Pustaka Suci & laporannya di Portal Orang Tua."
                        },
                        fontSize = 11.sp,
                        lineHeight = 15.5.sp,
                        color = Color(0xFF78350F)
                    )
                }
            }
        }
    }

    // 2. KPI Summary
    item(key = "hub_hindu_stats") {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("card_hindu_stats"),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
        ) {
            Column(
                modifier = Modifier.padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    HubStatTile(
                        value = "${hinduStudents.size}",
                        label = if (isEn) "Hindu" else "Siswa Hindu",
                        bg = Color(0xFFFEF3C7),
                        fg = Color(0xFF9A3412),
                        modifier = Modifier.weight(1f)
                    )
                    HubStatTile(
                        value = "$triSandhyaCount",
                        label = "Tri Sandhya",
                        bg = Color(0xFFFFEDD5),
                        fg = Color(0xFFEA580C),
                        modifier = Modifier.weight(1f)
                    )
                    HubStatTile(
                        value = "$puraCount",
                        label = if (isEn) "Temple" else "Pura/Suci",
                        bg = Color(0xFFCCFBF1),
                        fg = Color(0xFF0F766E),
                        modifier = Modifier.weight(1f)
                    )
                    HubStatTile(
                        value = "$dharmaCount",
                        label = if (isEn) "Dharma" else "Sloka/Seva",
                        bg = Color(0xFFF3E8FF),
                        fg = Color(0xFF7E22CE),
                        modifier = Modifier.weight(1f)
                    )
                }
                val claimedNote = if (claimedStudents.isNotEmpty()) {
                    val myHindu = claimedStudents.count { StudentReligionHelper.isHindu(it) }
                    if (isEn) {
                        "$myHindu in your foster group • ${todayRecords.size} activity logs today"
                    } else {
                        "$myHindu di kelompok binaan Anda • ${todayRecords.size} kegiatan hari ini"
                    }
                } else {
                    if (isEn) "${todayRecords.size} activity logs recorded today"
                    else "${todayRecords.size} kegiatan Hindu tercatat hari ini"
                }
                Text(
                    text = claimedNote,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Medium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }

    // 3. 2x3 Grid Menu
    item(key = "hub_hindu_grid") {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CartoonMenuCard(
                    title = if (canManageHinduClaim) {
                        if (isEn) "Claim Students" else "Klaim Anak Hindu"
                    } else {
                        if (isEn) "Hindu Students" else "Daftar Anak Hindu"
                    },
                    subtitle = if (canManageHinduClaim) {
                        if (isEn) "Admin Only • Auto-Portal" else "Khusus Admin • Auto-Portal"
                    } else {
                        if (isEn) "Locked • Edit via Admin" else "Terkunci • Ubah via Admin"
                    },
                    imageRes = R.drawable.img_menu_klaim_anak_asuh,
                    badgeText = if (canManageHinduClaim) {
                        "${hinduStudents.size} ${if (isEn) "Kids" else "Anak"}"
                    } else {
                        "🔒 ${hinduStudents.size} ${if (isEn) "Kids" else "Anak"}"
                    },
                    badgeBg = if (canManageHinduClaim) Color(0xFFFEF3C7) else Color(0xFFF1F5F9),
                    badgeColor = if (canManageHinduClaim) Color(0xFF9A3412) else Color(0xFF475569),
                    bgGradient = listOf(Color(0xFFFFFBEB), Color(0xFFFEF3C7).copy(alpha = 0.65f)),
                    borderColor = Color(0xFFFCD34D),
                    onClick = onOpenClaimHinduStudents,
                    testTag = "tile_klaim_hindu",
                    modifier = Modifier.weight(1f)
                )
                CartoonMenuCard(
                    title = if (isEn) "Tri Sandhya Log" else "Input Ibadah Harian",
                    subtitle = if (isEn) "Morning, Noon, Evening + Photo" else "Tri Sandhya Pagi/Siang/Sore",
                    imageRes = R.drawable.img_menu_hindu,
                    badgeText = if (todayRecords.isNotEmpty()) "${todayRecords.size} Hari Ini" else "+ Input",
                    badgeBg = Color(0xFFDCFCE7),
                    badgeColor = Color(0xFF15803D),
                    bgGradient = listOf(Color(0xFFF0FDF4), Color(0xFFDCFCE7).copy(alpha = 0.65f)),
                    borderColor = Color(0xFFA7F3D0),
                    onClick = { onOpenInputHinduWorship(0, HinduWorshipRecord.TYPE_TRI_SANDHYA_PAGI, null) },
                    testTag = "tile_input_ibadah_hindu",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CartoonMenuCard(
                    title = if (isEn) "Sloka, Seva & Leave" else "Sloka, Seva & Izin",
                    subtitle = if (isEn) "Gita, Good Deeds & Leave" else "Hafalan Sloka, Bakti & Cuntaka",
                    imageRes = R.drawable.img_menu_konseling,
                    badgeText = if (isEn) "Dharma" else "Pembinaan",
                    badgeBg = Color(0xFFF3E8FF),
                    badgeColor = Color(0xFF7E22CE),
                    bgGradient = listOf(Color(0xFFFAF5FF), Color(0xFFF3E8FF).copy(alpha = 0.65f)),
                    borderColor = Color(0xFFE9D5FF),
                    onClick = { onOpenInputHinduWorship(0, HinduWorshipRecord.TYPE_SLOKA_DHARMA, null) },
                    testTag = "tile_pembinaan_hindu",
                    modifier = Modifier.weight(1f)
                )
                CartoonMenuCard(
                    title = if (isEn) "Reports & Gallery" else "Laporan & Galeri",
                    subtitle = if (isEn) "PDF, Photos & Share WA" else "Cetak PDF, Foto 90h & WA",
                    imageRes = R.drawable.img_menu_daftar_puasa,
                    badgeText = "${activeRecords.size} Log",
                    badgeBg = Color(0xFFE0F2FE),
                    badgeColor = Color(0xFF0369A1),
                    bgGradient = listOf(Color(0xFFF0F9FF), Color(0xFFE0F2FE).copy(alpha = 0.65f)),
                    borderColor = Color(0xFFBAE6FD),
                    onClick = { onOpenHinduReport(0) },
                    testTag = "tile_laporan_hindu",
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                CartoonMenuCard(
                    title = if (isEn) "Sacred Scriptures" else "Pustaka Suci Hindu",
                    subtitle = if (isEn) "Gita, Sarasamuccaya & Puja" else "Bhagavad Gita, Puja & Doa",
                    imageRes = R.drawable.img_menu_hindu_scripture,
                    badgeText = "18 Bab • Audio",
                    badgeBg = Color(0xFFFFEDD5),
                    badgeColor = Color(0xFF9A3412),
                    bgGradient = listOf(Color(0xFFFFF7ED), Color(0xFFFFEDD5).copy(alpha = 0.65f)),
                    borderColor = Color(0xFFFDBA74),
                    onClick = onOpenHinduScripture,
                    testTag = "tile_pustaka_hindu",
                    modifier = Modifier.weight(1f)
                )
                CartoonMenuCard(
                    title = if (isEn) "Temple & Purnama" else "Sembahyang Pura",
                    subtitle = if (isEn) "Purnama, Tilem & Galungan" else "Purnama, Tilem & Hari Suci",
                    imageRes = R.drawable.img_menu_kunjungan,
                    badgeText = if (isEn) "Pura" else "Panca Sembah",
                    badgeBg = Color(0xFFCCFBF1),
                    badgeColor = Color(0xFF0F766E),
                    bgGradient = listOf(Color(0xFFF0FDFA), Color(0xFFCCFBF1).copy(alpha = 0.65f)),
                    borderColor = Color(0xFF99F6E4),
                    onClick = { onOpenInputHinduWorship(0, HinduWorshipRecord.TYPE_SEMBAHYANG_PURA, null) },
                    testTag = "tile_sembahyang_pura",
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }

    // 4. WhatsApp Recap CTA
    if (hinduStudents.isNotEmpty()) {
        item(key = "hub_hindu_wa_cta") {
            val ctx = LocalContext.current
            OutlinedButton(
                onClick = {
                    val waText = HinduWorshipHelper.buildDailyWhatsappSummary(
                        records = activeRecords,
                        students = hinduStudents,
                        filterTitle = if (isEn) "Hindu Dharma Summary" else "Rekap Kegiatan Harian Agama Hindu",
                        waliName = waliName,
                        isEn = isEn
                    )
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, waText)
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    runCatching {
                        ctx.startActivity(
                            Intent.createChooser(
                                intent,
                                if (isEn) "Share Hindu Worship Recap" else "Bagikan Rekap Kegiatan Hindu"
                            ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                        )
                    }
                },
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, Color(0xFF16A34A)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .testTag("btn_hindu_share_wa_summary")
            ) {
                Icon(Icons.Default.Share, contentDescription = null, tint = Color(0xFF15803D), modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isEn) "Share Hindu Recap via WhatsApp" else "Bagikan Rekap Harian Hindu ke WhatsApp",
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF15803D)
                )
            }
        }
    }

    // 5. Hindu Student Quick-Log List
    item(key = "hub_hindu_students_hdr") {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = if (isEn) "Hindu Students (Tap to Log)" else "Daftar Anak Asuh Hindu (Ketuk untuk Catat)",
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text(
                text = "${hinduStudents.size} ${if (isEn) "Kids" else "Anak"}",
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFFB45309)
            )
        }
    }

    if (hinduStudents.isEmpty()) {
        item(key = "hub_hindu_empty") {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("empty_hindu_students"),
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.SelfImprovement,
                        contentDescription = null,
                        tint = Color(0xFFB45309),
                        modifier = Modifier.size(30.dp)
                    )
                    Text(
                        text = if (isEn) "No Hindu Students Claimed Yet" else "Belum Ada Anak Beragama Hindu Diklaim",
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isEn) {
                            "Claim Hindu students to track Tri Sandhya, temple prayers, sloka & seva, exclude them from Sholat/Mengaji, and auto-activate Hindu Dharma on their Parent Portal."
                        } else {
                            "Klaim anak asuh yang beragama Hindu untuk mencatat Tri Sandhya, sembahyang Pura, Sloka & Seva, mengecualikan dari absen Sholat/Mengaji, dan mengaktifkan Portal Orang Tua Agama Hindu."
                        },
                        fontSize = 12.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Button(
                        onClick = onOpenClaimHinduStudents,
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFB45309)),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("btn_hindu_empty_claim")
                    ) {
                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (isEn) "Claim Hindu Students Now" else "Klaim Anak Agama Hindu Sekarang",
                            fontSize = 12.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    } else {
        items(hinduStudents, key = { "hub_hindu_st_${it.id}" }) { student ->
            val stRecords = HinduWorshipHelper.recordsForStudent(activeRecords, student)
            val latest = stRecords.firstOrNull()
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable {
                        onOpenInputHinduWorship(0, HinduWorshipRecord.TYPE_TRI_SANDHYA_PAGI, student)
                    }
                    .testTag("card_hindu_student_${student.id}"),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, Color(0xFFFCD34D))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    StudentAvatar(
                        name = student.name,
                        gender = student.gender,
                        size = 40.dp,
                        photoUrl = student.photoUrl,
                        photoFallbackUrl = student.photoFallbackUrl
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Text(
                            text = student.name,
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${student.classGrade.ifBlank { "-" }} • ${student.dormitory.ifBlank { "-" }}",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (latest != null) {
                            Text(
                                text = "${HinduWorshipHelper.activityShortLabel(latest.activityType, isEn)}: ${latest.title.ifBlank { "-" }} (${DateUtils.formatShortDate(latest.activityDate, lang)})",
                                fontSize = 10.5.sp,
                                color = Color(0xFFB45309),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        } else {
                            Text(
                                text = if (isEn) "Tap to record Hindu activity" else "Ketuk untuk catat kegiatan harian Hindu",
                                fontSize = 10.5.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFFEF3C7)
                    ) {
                        Text(
                            text = "${stRecords.size} Log",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color(0xFF9A3412),
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }
        }
    }
}
