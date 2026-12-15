package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudSync
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.FileDownload
import androidx.compose.material.icons.filled.FileUpload
import androidx.compose.material.icons.filled.GroupAdd
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.ChildStudent
import com.example.data.model.SchoolProfile
import com.example.ui.theme.WaliPrimary

private val AdminLavenderAccent = Color(0xFF7C3AED)
private val AdminLavenderDeep = Color(0xFF5B21B6)

@Composable
fun AdminHeroSummaryCard(
    schoolProfile: SchoolProfile,
    activeSchoolCode: String,
    studentsCount: Int,
    waliCount: Int,
    jadwalCount: Int,
    sessionsCount: Int,
    isSyncing: Boolean,
    isEn: Boolean,
    onSyncCloud: () -> Unit,
    onEditSchool: () -> Unit,
    onSelectMetricTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val cardBorder = if (isDark) Color(0xFF3E3063) else Color(0xFFE9D5FF)
    val heroGradient = if (isDark) {
        Brush.verticalGradient(
            listOf(
                Color(0xFF2B2147),
                Color(0xFF1F1835)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                Color(0xFFF6F0FF),
                Color(0xFFFAF7FF),
                Color.White
            )
        )
    }

    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .border(1.dp, cardBorder, RoundedCornerShape(22.dp))
            .testTag("card_admin_hero"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = if (isDark) Color(0xFF211A36) else Color.White
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(heroGradient)
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .shadow(
                            elevation = if (isDark) 1.dp else 2.dp,
                            shape = RoundedCornerShape(14.dp),
                            spotColor = Color(0xFFC4B5FD)
                        )
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White)
                        .border(
                            width = 1.dp,
                            color = if (isDark) Color(0xFF7C3AED) else Color(0xFFDDD6FE),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { onEditSchool() },
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.admin_school_icon_1797321750763),
                        contentDescription = if (isEn) "School Profile" else "Profil Sekolah",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(11.dp))
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = schoolProfile.schoolName.ifBlank { schoolProfile.shortName },
                            fontSize = 14.5.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isDark) Color(0xFFF5F3FF) else Color(0xFF231942),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = if (isDark) Color(0xFF3B2868) else Color(0xFFEDE9FE),
                            border = BorderStroke(
                                0.8.dp,
                                if (isDark) Color(0xFF6D28D9) else Color(0xFFD8B4FE)
                            )
                        ) {
                            Text(
                                text = activeSchoolCode,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isDark) Color(0xFFDDD6FE) else AdminLavenderDeep,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }
                    Text(
                        text = schoolProfile.address.ifBlank {
                            schoolProfile.city.ifBlank {
                                if (isEn) "Tap icon to edit school profile" else "Ketuk ikon untuk atur profil sekolah"
                            }
                        },
                        fontSize = 11.sp,
                        color = if (isDark) Color(0xFFC4B5FD) else Color(0xFF6B5B8A),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Button(
                    onClick = onSyncCloud,
                    enabled = !isSyncing,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AdminLavenderAccent,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_admin_sync_cloud")
                ) {
                    if (isSyncing) {
                        CircularProgressIndicator(
                            color = Color.White,
                            modifier = Modifier.size(15.dp),
                            strokeWidth = 2.dp
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = if (isEn) "Sync..." else "Sinkron...",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Default.CloudSync,
                            contentDescription = if (isEn) "Sync Cloud" else "Sinkron Cloud",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isEn) "Cloud" else "Sinkron",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // 4 Metric Quick-Jump Pills (Pastel Lavender Harmonized)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                AdminMetricPill(
                    label = if (isEn) "Students" else "Siswa",
                    value = "$studentsCount",
                    bgColor = if (isDark) Color(0xFF33265A) else Color(0xFFF3E8FF),
                    borderColor = if (isDark) Color(0xFF5B21B6) else Color(0xFFDDD6FE),
                    textColor = if (isDark) Color(0xFFE9D5FF) else Color(0xFF6D28D9),
                    onClick = { onSelectMetricTab(0) },
                    modifier = Modifier.weight(1f)
                )
                AdminMetricPill(
                    label = if (isEn) "Wali" else "Wali",
                    value = "$waliCount",
                    bgColor = if (isDark) Color(0xFF252A59) else Color(0xFFEEF2FF),
                    borderColor = if (isDark) Color(0xFF4338CA) else Color(0xFFC7D2FE),
                    textColor = if (isDark) Color(0xFFC7D2FE) else Color(0xFF4338CA),
                    onClick = { onSelectMetricTab(1) },
                    modifier = Modifier.weight(1f)
                )
                AdminMetricPill(
                    label = if (isEn) "Roster" else "Jadwal",
                    value = "$jadwalCount",
                    bgColor = if (isDark) Color(0xFF173B47) else Color(0xFFECFDF5),
                    borderColor = if (isDark) Color(0xFF0F766E) else Color(0xFFA7F3D0),
                    textColor = if (isDark) Color(0xFF99F6E4) else Color(0xFF0F766E),
                    onClick = { onSelectMetricTab(4) },
                    modifier = Modifier.weight(1f)
                )
                AdminMetricPill(
                    label = if (isEn) "Sessions" else "Sesi",
                    value = "$sessionsCount",
                    bgColor = if (isDark) Color(0xFF422C1A) else Color(0xFFFFFBEB),
                    borderColor = if (isDark) Color(0xFFB45309) else Color(0xFFFDE68A),
                    textColor = if (isDark) Color(0xFFFDE68A) else Color(0xFFB45309),
                    onClick = { onSelectMetricTab(2) },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun AdminMetricPill(
    label: String,
    value: String,
    bgColor: Color,
    borderColor: Color,
    textColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(11.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = modifier
            .clip(RoundedCornerShape(11.dp))
            .clickable { onClick() }
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = value,
                fontSize = 14.sp,
                fontWeight = FontWeight.ExtraBold,
                color = textColor,
                maxLines = 1
            )
            Text(
                text = label,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold,
                color = textColor.copy(alpha = 0.9f),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

private data class AdminMenuTileSpec(
    val title: String,
    val imageRes: Int,
    val tileBg: Color,
    val tileBorder: Color,
    val activeAccent: Color,
    val badgeText: String,
    val badgeBg: Color,
    val isActive: Boolean,
    val testTag: String,
    val onClick: () -> Unit
)

@Composable
fun AdminQuickMenuGridCard(
    selectedTab: Int? = null,
    studentsCount: Int,
    waliCount: Int,
    jadwalCount: Int,
    activeFastingCount: Int,
    activeVisitCount: Int,
    christianCount: Int = 0,
    hinduCount: Int = 0,
    pelanggaranRulesCount: Int = 52,
    kesepakatanCount: Int = 0,
    activityCategoriesCount: Int = 0,
    isEn: Boolean,
    onSelectTab: (Int) -> Unit,
    onOpenClaimChristian: () -> Unit = {},
    onOpenClaimHindu: () -> Unit = {},
    onOpenKelolaPasalPelanggaran: () -> Unit = {},
    onOpenKesepakatanBersama: () -> Unit = {},
    onOpenKelolaKategoriKegiatan: () -> Unit = {},
    onOpenSchoolProfile: () -> Unit,
    onOpenCsvBackupSheet: () -> Unit,
    onOpenSecuritySheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val menuRows = listOf(
        listOf(
            AdminMenuTileSpec(
                title = if (isEn) "Students" else "Data Siswa",
                imageRes = R.drawable.img_menu_anak_asuh,
                tileBg = Color(0xFFF5EEFF),
                tileBorder = Color(0xFFDDD6FE),
                activeAccent = Color(0xFF7C3AED),
                badgeText = "$studentsCount",
                badgeBg = Color(0xFF7C3AED),
                isActive = selectedTab == 0,
                testTag = "tile_admin_hub_students",
                onClick = { onSelectTab(0) }
            ),
            AdminMenuTileSpec(
                title = if (isEn) "Wali Acct" else "Akun Wali",
                imageRes = R.drawable.admin_wali_icon_1797321750571,
                tileBg = Color(0xFFEEF2FF),
                tileBorder = Color(0xFFC7D2FE),
                activeAccent = Color(0xFF4338CA),
                badgeText = "$waliCount",
                badgeBg = Color(0xFF4338CA),
                isActive = selectedTab == 1,
                testTag = "tile_admin_hub_wali",
                onClick = { onSelectTab(1) }
            ),
            AdminMenuTileSpec(
                title = if (isEn) "Roster" else "Jadwal",
                imageRes = R.drawable.img_menu_jadwal,
                tileBg = Color(0xFFF0F9FF),
                tileBorder = Color(0xFFBAE6FD),
                activeAccent = Color(0xFF0284C7),
                badgeText = "$jadwalCount",
                badgeBg = Color(0xFF0284C7),
                isActive = selectedTab == 4,
                testTag = "tile_admin_hub_jadwal",
                onClick = { onSelectTab(4) }
            )
        ),
        listOf(
            AdminMenuTileSpec(
                title = if (isEn) "Puasa" else "Sesi Puasa",
                imageRes = R.drawable.img_menu_input_puasa,
                tileBg = Color(0xFFFFFBE6),
                tileBorder = Color(0xFFFDE68A),
                activeAccent = Color(0xFF047857),
                badgeText = if (activeFastingCount > 0) "$activeFastingCount Aktif" else "Sesi",
                badgeBg = Color(0xFF047857),
                isActive = selectedTab == 2,
                testTag = "tile_admin_hub_fasting",
                onClick = { onSelectTab(2) }
            ),
            AdminMenuTileSpec(
                title = if (isEn) "Visits" else "Kunjungan",
                imageRes = R.drawable.img_menu_kunjungan,
                tileBg = Color(0xFFEFF6FF),
                tileBorder = Color(0xFFBFDBFE),
                activeAccent = Color(0xFF1D4ED8),
                badgeText = if (activeVisitCount > 0) "$activeVisitCount Aktif" else "Sesi",
                badgeBg = Color(0xFF1D4ED8),
                isActive = selectedTab == 3,
                testTag = "tile_admin_hub_visit",
                onClick = { onSelectTab(3) }
            ),
            AdminMenuTileSpec(
                title = if (isEn) "Christian" else "Anak Kristen",
                imageRes = R.drawable.img_menu_kristen,
                tileBg = Color(0xFFF3E8FF),
                tileBorder = Color(0xFFD8B4FE),
                activeAccent = Color(0xFF6D28D9),
                badgeText = "$christianCount/$studentsCount",
                badgeBg = Color(0xFF6D28D9),
                isActive = false,
                testTag = "tile_admin_hub_christian",
                onClick = onOpenClaimChristian
            )
        ),
        listOf(
            AdminMenuTileSpec(
                title = if (isEn) "School Info" else "Profil & Kop",
                imageRes = R.drawable.admin_school_icon_1797321750763,
                tileBg = Color(0xFFF6EEFF),
                tileBorder = Color(0xFFE9D5FF),
                activeAccent = Color(0xFF7E22CE),
                badgeText = if (isEn) "Edit" else "Atur",
                badgeBg = Color(0xFF7E22CE),
                isActive = false,
                testTag = "btn_edit_school_profile",
                onClick = onOpenSchoolProfile
            ),
            AdminMenuTileSpec(
                title = if (isEn) "CSV Backup" else "Impor/Ekspor",
                imageRes = R.drawable.admin_csv_icon_1797321751542,
                tileBg = Color(0xFFFFFBEB),
                tileBorder = Color(0xFFFDE68A),
                activeAccent = Color(0xFFD97706),
                badgeText = "CSV",
                badgeBg = Color(0xFFD97706),
                isActive = false,
                testTag = "tile_admin_hub_csv",
                onClick = onOpenCsvBackupSheet
            ),
            AdminMenuTileSpec(
                title = if (isEn) "Security" else "Keamanan",
                imageRes = R.drawable.admin_security_icon_1797321750208,
                tileBg = Color(0xFFFFF0F6),
                tileBorder = Color(0xFFFBCFE8),
                activeAccent = Color(0xFFBE185D),
                badgeText = if (isEn) "Admin" else "Reset",
                badgeBg = Color(0xFFBE185D),
                isActive = false,
                testTag = "tile_admin_hub_security",
                onClick = onOpenSecuritySheet
            )
        ),
        listOf(
            AdminMenuTileSpec(
                title = if (isEn) "Hindu Kids" else "Anak Hindu",
                imageRes = R.drawable.img_menu_hindu,
                tileBg = Color(0xFFFFF7ED),
                tileBorder = Color(0xFFFED7AA),
                activeAccent = Color(0xFFB45309),
                badgeText = "$hinduCount/$studentsCount",
                badgeBg = Color(0xFFB45309),
                isActive = false,
                testTag = "tile_admin_hub_hindu",
                onClick = onOpenClaimHindu
            ),
            AdminMenuTileSpec(
                title = if (isEn) "Rule Points" else "Pasal & Poin",
                imageRes = R.drawable.img_menu_tindakan,
                tileBg = Color(0xFFFFF1F2),
                tileBorder = Color(0xFFFECDD3),
                activeAccent = Color(0xFFDC2626),
                badgeText = "$pelanggaranRulesCount Pasal",
                badgeBg = Color(0xFFDC2626),
                isActive = false,
                testTag = "tile_admin_hub_pelanggaran_rules",
                onClick = onOpenKelolaPasalPelanggaran
            ),
            AdminMenuTileSpec(
                title = if (isEn) "Agreements" else "Kesepakatan",
                imageRes = R.drawable.kesepakatan_icon_1797329993473,
                tileBg = Color(0xFFF5F0FF),
                tileBorder = Color(0xFFDDD6FE),
                activeAccent = Color(0xFF7C3AED),
                badgeText = if (kesepakatanCount > 0) "$kesepakatanCount Topik" else (if (isEn) "Rules" else "Pasal"),
                badgeBg = Color(0xFF7C3AED),
                isActive = false,
                testTag = "tile_admin_hub_kesepakatan",
                onClick = onOpenKesepakatanBersama
            )
        ),
        listOf(
            AdminMenuTileSpec(
                title = if (isEn) "Activities" else "Kategori Giat",
                imageRes = R.drawable.img_menu_presensi_kegiatan_1797351041124,
                tileBg = Color(0xFFF0FDFA),
                tileBorder = Color(0xFF99F6E4),
                activeAccent = Color(0xFF0F766E),
                badgeText = if (activityCategoriesCount > 0) "$activityCategoriesCount ${if (isEn) "Cats" else "Jenis"}" else (if (isEn) "Manage" else "Kelola"),
                badgeBg = Color(0xFF0F766E),
                isActive = false,
                testTag = "tile_admin_hub_activity_categories",
                onClick = onOpenKelolaKategoriKegiatan
            )
        )
    )

    ElevatedCard(
        modifier = modifier
            .fillMaxWidth()
            .border(
                width = 1.dp,
                color = if (isDark) Color(0xFF3E3063) else Color(0xFFEDE9FE),
                shape = RoundedCornerShape(22.dp)
            )
            .testTag("card_admin_menu_hub"),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 2.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isDark) Color(0xFF3B2868) else Color(0xFFEDE9FE)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AdminPanelSettings,
                            contentDescription = null,
                            tint = if (isDark) Color(0xFFDDD6FE) else AdminLavenderAccent,
                            modifier = Modifier.size(15.dp)
                        )
                    }
                    Text(
                        text = if (isEn) "School Admin Menu" else "Menu Pengelola Sekolah",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = if (isDark) Color(0xFFF5F3FF) else Color(0xFF231942)
                    )
                }
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (isDark) Color(0xFF33265A) else Color(0xFFF5F0FF),
                    border = BorderStroke(
                        0.8.dp,
                        if (isDark) Color(0xFF5B21B6) else Color(0xFFE9D5FF)
                    )
                ) {
                    Text(
                        text = if (isEn) "Open menu" else "Buka menu",
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = if (isDark) Color(0xFFDDD6FE) else AdminLavenderAccent,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            menuRows.forEach { rowSpecs ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    rowSpecs.forEach { spec ->
                        AdminSuperAppTile(
                            spec = spec,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    repeat((3 - rowSpecs.size).coerceAtLeast(0)) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminSuperAppTile(
    spec: AdminMenuTileSpec,
    modifier: Modifier = Modifier
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val isDarkTile = surfaceColor.luminance() < 0.5f
    val cardFill = if (isDarkTile) {
        Brush.verticalGradient(
            listOf(
                Color(0xFF282040),
                Color(0xFF211A36)
            )
        )
    } else {
        Brush.verticalGradient(
            listOf(
                spec.tileBg.copy(alpha = 0.72f),
                spec.tileBg
            )
        )
    }
    val cardBorderWidth = if (spec.isActive) 2.dp else 1.dp
    val cardBorderColor = when {
        spec.isActive -> spec.activeAccent
        isDarkTile -> spec.tileBorder.copy(alpha = 0.30f)
        else -> spec.tileBorder
    }

    Box(
        modifier = modifier
            .height(98.dp)
            .minimumInteractiveComponentSize()
            .shadow(
                elevation = if (isDarkTile) 1.dp else 1.5.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = spec.tileBorder
            )
            .clip(RoundedCornerShape(16.dp))
            .background(cardFill)
            .border(cardBorderWidth, cardBorderColor, RoundedCornerShape(16.dp))
            .clickable { spec.onClick() }
            .testTag(spec.testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(top = 14.dp, bottom = 7.dp, start = 6.dp, end = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .shadow(2.dp, RoundedCornerShape(14.dp), spotColor = spec.tileBorder)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .border(1.dp, Color.White.copy(alpha = 0.92f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = spec.imageRes),
                    contentDescription = spec.title,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(11.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Text(
                text = spec.title,
                fontSize = 10.5.sp,
                lineHeight = 12.5.sp,
                fontWeight = FontWeight.Bold,
                color = when {
                    spec.isActive && !isDarkTile -> spec.activeAccent
                    isDarkTile -> Color(0xFFF5F3FF)
                    else -> Color(0xFF231942)
                },
                textAlign = TextAlign.Center,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        if (spec.badgeText.isNotBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 5.dp, top = 5.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(spec.badgeBg)
                    .border(1.dp, Color.White.copy(alpha = 0.92f), RoundedCornerShape(7.dp))
                    .padding(horizontal = 5.5.dp, vertical = 1.5.dp)
            ) {
                Text(
                    text = spec.badgeText,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminCsvBackupSheet(
    studentsCount: Int,
    waliCount: Int,
    isEn: Boolean,
    onImportStudents: () -> Unit,
    onExportStudents: () -> Unit,
    onImportWali: () -> Unit,
    onExportWali: () -> Unit,
    onOpenSchoolProfile: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp)
                    .testTag("sheet_admin_csv_backup"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEn) "Import, Export CSV & Profile" else "Impor, Ekspor CSV & Profil",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isEn) {
                                "Bulk manage student & Wali Asuh records via CSV files."
                            } else {
                                "Kelola data anak asuh & akun wali asuh secara massal lewat file CSV."
                            },
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("btn_close_admin_csv_backup")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = if (isEn) "Close" else "Tutup")
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                // Siswa CSV Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFF0FDF4),
                    border = BorderStroke(1.dp, Color(0xFFBBF7D0)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isEn) "Student Master Data (CSV)" else "Master Data Siswa (CSV)",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF166534)
                            )
                            Text(
                                text = if (isEn) "$studentsCount Registered" else "$studentsCount Terdaftar",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF15803D)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onDismiss()
                                    onImportStudents()
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_import_students_csv")
                            ) {
                                Icon(Icons.Default.FileUpload, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEn) "Import Students" else "Import Siswa", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    onExportStudents()
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color(0xFF16A34A)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_export_students_csv")
                            ) {
                                Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF15803D))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEn) "Export (.csv)" else "Export (.csv)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF15803D))
                            }
                        }
                    }
                }

                // Wali CSV Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color(0xFFEFF6FF),
                    border = BorderStroke(1.dp, Color(0xFFBFDBFE)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isEn) "Wali Asuh Accounts (CSV)" else "Akun Wali Asuh (CSV)",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1E40AF)
                            )
                            Text(
                                text = if (isEn) "$waliCount Accounts" else "$waliCount Akun",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color(0xFF1D4ED8)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    onDismiss()
                                    onImportWali()
                                },
                                shape = RoundedCornerShape(10.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF2563EB)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_import_wali_csv")
                            ) {
                                Icon(Icons.Default.GroupAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEn) "Import Wali" else "Import Wali", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                            OutlinedButton(
                                onClick = {
                                    onDismiss()
                                    onExportWali()
                                },
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, Color(0xFF2563EB)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("btn_export_wali_csv")
                            ) {
                                Icon(Icons.Default.FileDownload, contentDescription = null, modifier = Modifier.size(16.dp), tint = Color(0xFF1D4ED8))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(if (isEn) "Export (.csv)" else "Export (.csv)", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Color(0xFF1D4ED8))
                            }
                        }
                    }
                }

                OutlinedButton(
                    onClick = {
                        onDismiss()
                        onOpenSchoolProfile()
                    },
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Default.Business, contentDescription = null, modifier = Modifier.size(17.dp), tint = WaliPrimary)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isEn) "Edit School Name, Address & Referral Facility" else "Atur Profil Sekolah, Kop Surat & Faskes",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = WaliPrimary
                    )
                }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminSecurityMaintenanceSheet(
    schoolName: String,
    activeSchoolCode: String,
    isEn: Boolean,
    onChangePassword: () -> Unit,
    onClearSchoolData: () -> Unit,
    onDeleteSchoolAccount: () -> Unit,
    onDismiss: () -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
        dragHandle = { BottomSheetDefaults.DragHandle() },
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 600.dp)
                    .navigationBarsPadding()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 20.dp)
                    .testTag("sheet_admin_security"),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (isEn) "Security & Data Maintenance" else "Keamanan & Pemeliharaan Data",
                            fontSize = 17.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "$schoolName ($activeSchoolCode)",
                            fontSize = 12.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    IconButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("btn_close_admin_security")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = if (isEn) "Close" else "Tutup")
                    }
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f, fill = false)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                // Change Admin Password
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFF8FAFC)),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = if (isEn) "School Admin Credentials" else "Keamanan Akun Admin",
                            fontSize = 13.5.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isEn) {
                                "Update the Administrator login password regularly to protect student and caregiver access."
                            } else {
                                "Perbarui password login Admin Sekolah secara berkala agar akses data siswa & wali tetap aman."
                            },
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onChangePassword()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("btn_admin_change_password"),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.LockReset, contentDescription = null, modifier = Modifier.size(17.dp), tint = WaliPrimary)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (isEn) "Change School Admin Password" else "Ganti Password Admin Sekolah",
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = WaliPrimary
                            )
                        }
                    }
                }

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))

                // Danger Zone
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(14.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF1F2)),
                    border = BorderStroke(1.dp, Color(0xFFFECDD3))
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Warning,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = if (isEn) "Danger Zone" else "Zona Berbahaya (Tindakan Permanen)",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                onDismiss()
                                onClearSchoolData()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("btn_clear_school_data"),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f)),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = null, modifier = Modifier.size(17.dp), tint = MaterialTheme.colorScheme.error)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isEn) "Clear School Students & Wali Data (Reset to 0)" else "Bersihkan Data Siswa & Wali (Reset ke 0)",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        Button(
                            onClick = {
                                onDismiss()
                                onDeleteSchoolAccount()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 48.dp)
                                .testTag("btn_delete_admin_school_account"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = MaterialTheme.colorScheme.error,
                                contentColor = Color.White
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteForever,
                                contentDescription = if (isEn) "Delete School Admin Account Permanently" else "Hapus Akun Admin Sekolah Permanen",
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (isEn) "Permanently Delete Admin & School Data" else "Hapus Akun Admin & Data Sekolah Permanen",
                                fontSize = 12.sp,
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

@Composable
fun AdminChristianClaimMenuCard(
    christianStudents: List<ChildStudent>,
    totalStudentsCount: Int,
    isEn: Boolean,
    onOpenClaimChristian: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val cardBg = if (isDark) Color(0xFF1E1B4B).copy(alpha = 0.72f) else Color(0xFFEEF2FF)
    val borderColor = if (isDark) Color(0xFF4F46E5) else Color(0xFFA5B4FC)
    val titleColor = if (isDark) Color(0xFFE0E7FF) else Color(0xFF312E81)
    val subColor = if (isDark) Color(0xFFC7D2FE) else Color(0xFF4338CA)

    ElevatedCard(
        onClick = onOpenClaimChristian,
        modifier = modifier
            .fillMaxWidth()
            .testTag("card_admin_christian_claim"),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = cardBg),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.5.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(16.dp))
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.White)
                        .border(1.5.dp, Color(0xFF6366F1), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.img_menu_kristen),
                        contentDescription = if (isEn) "Christian Students Claim" else "Klaim Agama Kristen",
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape),
                        contentScale = ContentScale.Crop
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(3.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = Color(0xFF4338CA)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Lock,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(10.dp)
                                )
                                Text(
                                    text = if (isEn) "ADMIN ONLY" else "KHUSUS ADMIN",
                                    fontSize = 9.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Color.White
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = if (isDark) Color(0xFF312E81) else Color(0xFFE0E7FF)
                        ) {
                            Text(
                                text = if (isEn) {
                                    "${christianStudents.size}/$totalStudentsCount Students"
                                } else {
                                    "${christianStudents.size}/$totalStudentsCount Anak"
                                },
                                fontSize = 9.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = subColor,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    Text(
                        text = if (isEn) "Christian Student Religion Claims" else "Klaim Anak Agama Kristen",
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = titleColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (isEn) {
                            "Locked from Wali Asuh. Auto-updates Parent Portal & excludes Sholat/Mengaji."
                        } else {
                            "Dikunci dari Wali Asuh. Otomatis ubah Portal Ortu & kecualikan Sholat/Mengaji."
                        },
                        fontSize = 10.5.sp,
                        lineHeight = 14.sp,
                        color = subColor
                    )
                }

                Button(
                    onClick = onOpenClaimChristian,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF4338CA),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 0.dp),
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("btn_admin_open_claim_christian")
                ) {
                    Text(
                        text = if (isEn) "Manage" else "Kelola",
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (christianStudents.isNotEmpty()) {
                val previewNames = christianStudents.take(3).joinToString(", ") { it.name } +
                    if (christianStudents.size > 3) " +${christianStudents.size - 3}" else ""
                Text(
                    text = if (isEn) "Claimed: $previewNames" else "Terdaftar Kristen: $previewNames",
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    color = titleColor.copy(alpha = 0.9f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun AdminHomeFooterBrandingAndScenic(
    isEn: Boolean,
    modifier: Modifier = Modifier
) {
    val bgColor = MaterialTheme.colorScheme.background
    val isDarkTheme = bgColor.luminance() < 0.5f
    val colorFilter = remember(isDarkTheme, bgColor) {
        if (isDarkTheme) {
            ColorFilter.colorMatrix(
                ColorMatrix(
                    floatArrayOf(
                        -0.38f, 0f, 0f, 0f, 112f,
                        0f, -0.36f, 0f, 0f, 114f,
                        0f, 0f, -0.34f, 0f, 118f,
                        0f, 0f, 0f, 0.85f, 0f
                    )
                )
            )
        } else {
            ColorFilter.tint(bgColor, BlendMode.Multiply)
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .testTag("admin_home_branding_logos"),
            horizontalArrangement = Arrangement.spacedBy(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                modifier = Modifier.size(50.dp),
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                shadowElevation = 1.dp
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_kemensos),
                    contentDescription = "Logo Kementerian Sosial RI",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(6.dp)
                )
            }

            Image(
                painter = painterResource(id = R.drawable.logo_sr_care),
                contentDescription = "Logo Wali Asuh Care",
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(54.dp)
                    .clip(CircleShape)
            )

            Surface(
                modifier = Modifier.size(50.dp),
                shape = RoundedCornerShape(14.dp),
                color = Color.White,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f)),
                shadowElevation = 1.dp
            ) {
                Image(
                    painter = painterResource(id = R.drawable.logo_sekolah_rakyat),
                    contentDescription = "Logo Sekolah Rakyat",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(5.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .layout { measurable, constraints ->
                    val sidePad = 12.dp.roundToPx()
                    val fullWidth = (constraints.maxWidth + sidePad * 2).coerceAtLeast(constraints.maxWidth)
                    val placeable = measurable.measure(
                        constraints.copy(minWidth = fullWidth, maxWidth = fullWidth)
                    )
                    layout(constraints.maxWidth, placeable.height) {
                        placeable.place(-sidePad, 0)
                    }
                }
                .height(175.dp)
                .testTag("admin_home_scenic_footer")
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_admin_home_mountain_school),
                contentDescription = if (isEn) {
                    "Mountain scenery silhouette with school teachers and students"
                } else {
                    "Ilustrasi siluet pegunungan dengan pembina sekolah dan anak-anak asuh"
                },
                contentScale = ContentScale.Crop,
                alignment = Alignment.BottomCenter,
                colorFilter = colorFilter,
                alpha = if (isDarkTheme) 0.88f else 0.94f,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .align(Alignment.TopCenter)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(bgColor, bgColor.copy(alpha = 0f))
                        )
                    )
            )
        }
    }
}

