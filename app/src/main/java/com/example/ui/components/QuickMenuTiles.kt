package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.model.DashboardIconKey
import com.example.ui.theme.WaliPrimary
import com.example.util.i18n.LocalAppStrings

data class DashboardIconUiMeta(
    val key: DashboardIconKey,
    val title: String,
    val imageRes: Int,
    val tileBg: Color,
    val tileBorder: Color = Color(0xFFE9D5FF)
)

fun dashboardIconUiMeta(key: DashboardIconKey, isEn: Boolean): DashboardIconUiMeta {
    return when (key) {
        DashboardIconKey.BEROBAT -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Treatment" else "Berobat",
            imageRes = R.drawable.img_menu_rencana,
            tileBg = Color(0xFFEDF2FF),
            tileBorder = Color(0xFFC7D2FE)
        )
        DashboardIconKey.KUNJUNGAN -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Visits" else "Kunjungan",
            imageRes = R.drawable.img_menu_kunjungan,
            tileBg = Color(0xFFEFF6FF),
            tileBorder = Color(0xFFBFDBFE)
        )
        DashboardIconKey.ORANG_TUA -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Parents" else "Hubungan Ortu",
            imageRes = R.drawable.img_menu_orang_tua,
            tileBg = Color(0xFFFFF2EA),
            tileBorder = Color(0xFFFED7AA)
        )
        DashboardIconKey.ANAK_ASUH -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Students" else "Anak Asuh",
            imageRes = R.drawable.img_menu_anak_asuh,
            tileBg = Color(0xFFF5EEFF),
            tileBorder = Color(0xFFDDD6FE)
        )
        DashboardIconKey.PUASA -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Fasting" else "Puasa",
            imageRes = R.drawable.img_menu_input_puasa,
            tileBg = Color(0xFFFFFBE6),
            tileBorder = Color(0xFFFDE68A)
        )
        DashboardIconKey.HAID -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Period" else "Haid",
            imageRes = R.drawable.img_menu_daftar_haid,
            tileBg = Color(0xFFFFF0F6),
            tileBorder = Color(0xFFFBCFE8)
        )
        DashboardIconKey.PESAN -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Shift Notes" else "Pesan Shift",
            imageRes = R.drawable.img_menu_pesan_shift,
            tileBg = Color(0xFFFEFCE8),
            tileBorder = Color(0xFFFEF08A)
        )
        DashboardIconKey.MENGAJI -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Recitation" else "Mengaji",
            imageRes = R.drawable.img_menu_mengaji,
            tileBg = Color(0xFFECFDF5),
            tileBorder = Color(0xFFA7F3D0)
        )
        DashboardIconKey.SHOLAT -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "5 Prayers" else "Absen Sholat",
            imageRes = R.drawable.img_menu_sholat,
            tileBg = Color(0xFFECFDF5),
            tileBorder = Color(0xFFA7F3D0)
        )
        DashboardIconKey.TABUNGAN -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Savings" else "Tabungan",
            imageRes = R.drawable.img_menu_tabungan,
            tileBg = Color(0xFFFFFBEB),
            tileBorder = Color(0xFFFDE68A)
        )
        DashboardIconKey.KONSELING -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Counseling" else "Konseling",
            imageRes = R.drawable.img_menu_konseling,
            tileBg = Color(0xFFF5F3FF),
            tileBorder = Color(0xFFDDD6FE)
        )
        DashboardIconKey.PELANGGARAN -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Violations" else "Pelanggaran",
            imageRes = R.drawable.img_menu_tindakan,
            tileBg = Color(0xFFFFF1F2),
            tileBorder = Color(0xFFFECDD3)
        )
        DashboardIconKey.PRESENSI_KEGIATAN -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Activities" else "Presensi Kegiatan",
            imageRes = R.drawable.img_menu_presensi_kegiatan_1797351041124,
            tileBg = Color(0xFFF0FDFA),
            tileBorder = Color(0xFF99F6E4)
        )
        DashboardIconKey.CHECKLIST -> DashboardIconUiMeta(
            key = key,
            title = "Checklist",
            imageRes = R.drawable.img_menu_checklist_1797723003496,
            tileBg = Color(0xFFF0FDFA),
            tileBorder = Color(0xFF99F6E4)
        )
        DashboardIconKey.HOME_VISIT -> DashboardIconUiMeta(
            key = key,
            title = "Home Visit",
            imageRes = R.drawable.img_menu_home_visit_1797766990444,
            tileBg = Color(0xFFECFDF5),
            tileBorder = Color(0xFFA7F3D0)
        )
        DashboardIconKey.JADWAL_WALI -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Duty Roster" else "Jadwal",
            imageRes = R.drawable.img_menu_jadwal,
            tileBg = Color(0xFFF0F9FF),
            tileBorder = Color(0xFFBAE6FD)
        )
        DashboardIconKey.KLAIM_ANAK_ASUH -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Claim Foster" else "Klaim Anak Asuh",
            imageRes = R.drawable.img_menu_klaim_anak_asuh,
            tileBg = Color(0xFFF6EEFF),
            tileBorder = Color(0xFFE9D5FF)
        )
        DashboardIconKey.INFO_PENTING -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Info Channel" else "Info Penting",
            imageRes = R.drawable.img_menu_info_penting,
            tileBg = Color(0xFFF0FDFA),
            tileBorder = Color(0xFF99F6E4)
        )
        DashboardIconKey.JURNAL_ATURAN -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Journal & Rules" else "Jurnal & Aturan",
            imageRes = R.drawable.img_menu_jurnal_aturan,
            tileBg = Color(0xFFFFF7ED),
            tileBorder = Color(0xFFFED7AA)
        )
        DashboardIconKey.BIBLE -> DashboardIconUiMeta(
            key = key,
            title = "Bible",
            imageRes = R.drawable.img_menu_bible,
            tileBg = Color(0xFFFFFBEB),
            tileBorder = Color(0xFFFDE68A)
        )
        DashboardIconKey.KRISTEN -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Christian" else "Agama Kristen",
            imageRes = R.drawable.img_menu_kristen,
            tileBg = Color(0xFFEEF2FF),
            tileBorder = Color(0xFFC7D2FE)
        )
        DashboardIconKey.HINDU -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Hindu Dharma" else "Agama Hindu",
            imageRes = R.drawable.img_menu_hindu,
            tileBg = Color(0xFFFFF7ED),
            tileBorder = Color(0xFFFED7AA)
        )
        DashboardIconKey.KESEPAKATAN_BERSAMA -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Agreements" else "Kesepakatan",
            imageRes = R.drawable.kesepakatan_icon_1797329993473,
            tileBg = Color(0xFFF5F0FF),
            tileBorder = Color(0xFFDDD6FE)
        )
        DashboardIconKey.ALAT -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Tools" else "Alat",
            imageRes = R.drawable.img_menu_alat_1797459980182,
            tileBg = Color(0xFFF0FDFA),
            tileBorder = Color(0xFF99F6E4)
        )
        DashboardIconKey.HIBURAN -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Games" else "Hiburan",
            imageRes = R.drawable.img_menu_hiburan_1798183523551,
            tileBg = Color(0xFFF5F3FF),
            tileBorder = Color(0xFFDDD6FE)
        )
    }
}

private data class GridTileSpec(
    val meta: DashboardIconUiMeta,
    val badgeText: String?,
    val badgeBg: Color,
    val testTag: String,
    val onClick: () -> Unit
)

internal data class TwoRowGridColumn<T>(
    val top: T,
    val bottom: T?
)

/**
 * Menyusun daftar menu menjadi kolom-kolom 2 baris (atas & bawah) untuk LazyRow geser horizontal.
 * 8 menu pertama mempertahankan tata letak 2x4 standar (baris atas indeks 0..3, baris bawah 4..7),
 * sementara menu ke-9, ke-10, dst. otomatis berpasangan vertikal (atas-bawah) per kolom baru
 * sehingga ketika digeser sedikit-sedikit layar tetap terisi penuh 2x4 tanpa halaman kosong.
 */
internal fun <T> buildTwoRowCarouselColumns(items: List<T>): List<TwoRowGridColumn<T>> {
    if (items.isEmpty()) return emptyList()
    val result = mutableListOf<TwoRowGridColumn<T>>()
    val head = items.take(8)
    val topCount = minOf(4, head.size)
    for (col in 0 until topCount) {
        val bottomItem = head.getOrNull(col + 4)
        result.add(TwoRowGridColumn(top = head[col], bottom = bottomItem))
    }
    if (items.size > 8) {
        items.drop(8).chunked(2).forEach { pair ->
            result.add(TwoRowGridColumn(top = pair[0], bottom = pair.getOrNull(1)))
        }
    }
    return result
}

@Composable
fun QuickMenuTiles(
    onOpenCategoryHub: (DashboardCategoryHub) -> Unit = {},
    onNavigateToPlan: () -> Unit,
    onNavigateToDirectTreatment: () -> Unit,
    onNavigateToRecords: () -> Unit,
    onNavigateToStudents: () -> Unit,
    onShowPuskesmasInfo: () -> Unit,
    onOpenShiftMessages: () -> Unit = {},
    onOpenCreateShiftMessage: () -> Unit = {},
    onOpenShiftHistory: () -> Unit = {},
    onOpenInputHaid: () -> Unit = {},
    onOpenDaftarHaid: () -> Unit = {},
    onOpenDaftarSuci: () -> Unit = {},
    onOpenFiqihHaid: () -> Unit = {},
    onOpenInputPuasa: () -> Unit = {},
    onOpenDaftarPuasa: () -> Unit = {},
    onOpenChecklistPuasa: () -> Unit = {},
    onOpenRankingPuasa: () -> Unit = {},
    onOpenInputMengaji: () -> Unit = {},
    onOpenPilihAnakAsuh: () -> Unit = {},
    onOpenInfoPenting: () -> Unit = {},
    onOpenAbsenSholat: () -> Unit = {},
    onOpenBible: () -> Unit = {},
    onOpenSharedJournal: () -> Unit = {},
    onOpenKesepakatanBersama: () -> Unit = {},
    onOpenHiburan: () -> Unit = {},
    todayPlansCount: Int = 0,
    inpatientCount: Int = 0,
    studentsCount: Int = 0,
    activeShiftMessagesCount: Int = 0,
    urgentShiftMessagesCount: Int = 0,
    pastShiftMessagesCount: Int = 0,
    uncompletedPastShiftCount: Int = 0,
    activeHaidCount: Int = 0,
    suciCount: Int = 0,
    istihadhahCount: Int = 0,
    fastingSessionsCount: Int = 0,
    todayFastingCount: Int = 0,
    mengajiTodayCount: Int = 0,
    mengajiTotalCount: Int = 0,
    sholatTodayCount: Int = 0,
    activeSholatWaktuLabel: String = "",
    visitSessionsCount: Int = 0,
    todayVisitsCount: Int = 0,
    unreadParentMessagesCount: Int = 0,
    myFosterStudentsCount: Int = 0,
    tabunganTotalBalance: Long = 0L,
    tabunganHoldersCount: Int = 0,
    konselingFollowUpCount: Int = 0,
    konselingTotalCount: Int = 0,
    pelanggaranActiveCount: Int = 0,
    pelanggaranUrgentSlaCount: Int = 0,
    presensiTodayCount: Int = 0,
    checklistActiveCount: Int = 0,
    unreadInfoPentingCount: Int = 0,
    bibleSavedCount: Int = 0,
    sharedJournalCount: Int = 0,
    kesepakatanCount: Int = 0,
    christianStudentsCount: Int = 0,
    christianWorshipTodayCount: Int = 0,
    hinduStudentsCount: Int = 0,
    hinduWorshipTodayCount: Int = 0,
    camScanCount: Int = 0,
    todayMyShiftBadge: String? = null,
    schoolShortName: String = "",
    faskesBannerSubtitle: String = "",
    iconOrder: List<DashboardIconKey> = DashboardIconKey.DEFAULT_ORDER,
    showPuskesmasCard: Boolean = true,
    lazyRowState: LazyListState = rememberLazyListState(),
    tourRegistry: TourCoordinateRegistry? = null,
    modifier: Modifier = Modifier
) {
    val isEn = LocalAppStrings.current.isEnglish
    val normalizedOrder = DashboardIconKey.normalizeOrder(iconOrder.map { it.key })
        .filter { it != DashboardIconKey.BIBLE }

    val orderedSpecs = normalizedOrder.map { key ->
        val meta = dashboardIconUiMeta(key, isEn)
        when (key) {
            DashboardIconKey.BEROBAT -> {
                val berobatBadge = when {
                    inpatientCount > 0 -> "$inpatientCount Inap"
                    todayPlansCount > 0 -> "$todayPlansCount"
                    else -> if (isEn) "Hub" else "Menu"
                }
                val berobatBadgeBg = if (inpatientCount > 0) Color(0xFFDC2626) else Color(0xFF0284C7)
                GridTileSpec(
                    meta = meta,
                    badgeText = berobatBadge,
                    badgeBg = berobatBadgeBg,
                    testTag = "category_berobat",
                    onClick = { onOpenCategoryHub(DashboardCategoryHub.BEROBAT) }
                )
            }
            DashboardIconKey.KUNJUNGAN -> {
                val kunjunganBadge = when {
                    todayVisitsCount > 0 -> "$todayVisitsCount"
                    visitSessionsCount > 0 -> "$visitSessionsCount Sesi"
                    else -> if (isEn) "Hub" else "Menu"
                }
                GridTileSpec(
                    meta = meta,
                    badgeText = kunjunganBadge,
                    badgeBg = Color(0xFF1D4ED8),
                    testTag = "category_kunjungan",
                    onClick = { onOpenCategoryHub(DashboardCategoryHub.KUNJUNGAN) }
                )
            }
            DashboardIconKey.ORANG_TUA -> {
                val ortuBadge = when {
                    unreadParentMessagesCount > 0 -> "$unreadParentMessagesCount Chat"
                    myFosterStudentsCount > 0 -> "$myFosterStudentsCount"
                    else -> if (isEn) "Hub" else "Menu"
                }
                val ortuBadgeBg = if (unreadParentMessagesCount > 0) Color(0xFFDC2626) else Color(0xFF4F46E5)
                GridTileSpec(
                    meta = meta,
                    badgeText = ortuBadge,
                    badgeBg = ortuBadgeBg,
                    testTag = "category_orang_tua",
                    onClick = { onOpenCategoryHub(DashboardCategoryHub.ORANG_TUA) }
                )
            }
            DashboardIconKey.ANAK_ASUH -> {
                GridTileSpec(
                    meta = meta,
                    badgeText = if (studentsCount > 0) "$studentsCount" else null,
                    badgeBg = Color(0xFF7E22CE),
                    testTag = "tile_anak_asuh",
                    onClick = onNavigateToStudents
                )
            }
            DashboardIconKey.PUASA -> {
                val puasaBadge = when {
                    todayFastingCount > 0 -> "$todayFastingCount"
                    fastingSessionsCount > 0 -> "$fastingSessionsCount Sesi"
                    else -> if (isEn) "Hub" else "Menu"
                }
                GridTileSpec(
                    meta = meta,
                    badgeText = puasaBadge,
                    badgeBg = Color(0xFF0F766E),
                    testTag = "category_puasa",
                    onClick = { onOpenCategoryHub(DashboardCategoryHub.PUASA) }
                )
            }
            DashboardIconKey.HAID -> {
                val haidBadge = when {
                    istihadhahCount > 0 -> "H15 ($istihadhahCount)"
                    activeHaidCount > 0 -> "$activeHaidCount"
                    else -> "Fiqih"
                }
                val haidBadgeBg = if (istihadhahCount > 0) Color(0xFFDC2626) else Color(0xFFDB2777)
                GridTileSpec(
                    meta = meta,
                    badgeText = haidBadge,
                    badgeBg = haidBadgeBg,
                    testTag = "category_haid",
                    onClick = { onOpenCategoryHub(DashboardCategoryHub.HAID) }
                )
            }
            DashboardIconKey.PESAN -> {
                val pesanBadge = when {
                    urgentShiftMessagesCount > 0 -> "${urgentShiftMessagesCount}!"
                    activeShiftMessagesCount > 0 -> "$activeShiftMessagesCount"
                    uncompletedPastShiftCount > 0 -> "$uncompletedPastShiftCount"
                    else -> null
                }
                val pesanBadgeBg = when {
                    urgentShiftMessagesCount > 0 -> Color(0xFFDC2626)
                    activeShiftMessagesCount > 0 -> Color(0xFFB45309)
                    else -> Color(0xFF475569)
                }
                GridTileSpec(
                    meta = meta,
                    badgeText = pesanBadge,
                    badgeBg = pesanBadgeBg,
                    testTag = "category_pesan",
                    onClick = { onOpenCategoryHub(DashboardCategoryHub.PESAN) }
                )
            }
            DashboardIconKey.MENGAJI -> {
                val mengajiBadge = when {
                    mengajiTodayCount > 0 -> "$mengajiTodayCount"
                    mengajiTotalCount > 0 -> "$mengajiTotalCount Log"
                    else -> if (isEn) "Hub" else "Menu"
                }
                GridTileSpec(
                    meta = meta,
                    badgeText = mengajiBadge,
                    badgeBg = Color(0xFF047857),
                    testTag = "category_mengaji",
                    onClick = { onOpenCategoryHub(DashboardCategoryHub.MENGAJI) }
                )
            }
            DashboardIconKey.SHOLAT -> {
                val sholatBadge = when {
                    sholatTodayCount > 0 && activeSholatWaktuLabel.isNotBlank() -> "$activeSholatWaktuLabel • $sholatTodayCount"
                    sholatTodayCount > 0 -> "$sholatTodayCount"
                    activeSholatWaktuLabel.isNotBlank() -> activeSholatWaktuLabel
                    else -> "5 Waktu"
                }
                GridTileSpec(
                    meta = meta,
                    badgeText = sholatBadge,
                    badgeBg = Color(0xFF059669),
                    testTag = "tile_absen_sholat",
                    onClick = onOpenAbsenSholat
                )
            }
            DashboardIconKey.TABUNGAN -> {
                val tabunganBadge = when {
                    tabunganHoldersCount > 0 -> "$tabunganHoldersCount ${if (isEn) "Kids" else "Anak"}"
                    tabunganTotalBalance > 0L -> if (isEn) "Active" else "Aktif"
                    else -> if (isEn) "Private" else "Privat"
                }
                GridTileSpec(
                    meta = meta,
                    badgeText = tabunganBadge,
                    badgeBg = Color(0xFFD97706),
                    testTag = "category_tabungan",
                    onClick = { onOpenCategoryHub(DashboardCategoryHub.TABUNGAN) }
                )
            }
            DashboardIconKey.KONSELING -> {
                val konselingBadge = when {
                    konselingFollowUpCount > 0 -> "$konselingFollowUpCount ${if (isEn) "Monitor" else "Pantau"}"
                    konselingTotalCount > 0 -> "$konselingTotalCount Log"
                    else -> if (isEn) "Private" else "Rahasia"
                }
                GridTileSpec(
                    meta = meta,
                    badgeText = konselingBadge,
                    badgeBg = if (konselingFollowUpCount > 0) Color(0xFF7C3AED) else Color(0xFF6D28D9),
                    testTag = "category_konseling",
                    onClick = { onOpenCategoryHub(DashboardCategoryHub.KONSELING) }
                )
            }
            DashboardIconKey.PELANGGARAN -> {
                val pelanggaranBadge = when {
                    pelanggaranUrgentSlaCount > 0 -> "$pelanggaranUrgentSlaCount SLA"
                    pelanggaranActiveCount > 0 -> "$pelanggaranActiveCount ${if (isEn) "Cases" else "Kasus"}"
                    else -> if (isEn) "52 Rules" else "52 Pasal"
                }
                val pelanggaranBadgeBg = when {
                    pelanggaranUrgentSlaCount > 0 -> Color(0xFFDC2626)
                    pelanggaranActiveCount > 0 -> Color(0xFFEA580C)
                    else -> Color(0xFFB91C1C)
                }
                GridTileSpec(
                    meta = meta,
                    badgeText = pelanggaranBadge,
                    badgeBg = pelanggaranBadgeBg,
                    testTag = "category_pelanggaran",
                    onClick = { onOpenCategoryHub(DashboardCategoryHub.PELANGGARAN) }
                )
            }
            DashboardIconKey.PRESENSI_KEGIATAN -> {
                val presensiBadge = when {
                    presensiTodayCount > 0 -> "$presensiTodayCount ${if (isEn) "Today" else "Hari Ini"}"
                    else -> if (isEn) "Activity" else "Kegiatan"
                }
                GridTileSpec(
                    meta = meta,
                    badgeText = presensiBadge,
                    badgeBg = Color(0xFF0F766E),
                    testTag = "category_presensi_kegiatan",
                    onClick = { onOpenCategoryHub(DashboardCategoryHub.PRESENSI_KEGIATAN) }
                )
            }
            DashboardIconKey.CHECKLIST -> {
                val checklistBadge = when {
                    checklistActiveCount > 0 -> "$checklistActiveCount ${if (isEn) "Active" else "Aktif"}"
                    else -> "Checklist"
                }
                GridTileSpec(
                    meta = meta,
                    badgeText = checklistBadge,
                    badgeBg = if (checklistActiveCount > 0) Color(0xFF059669) else Color(0xFF0284C7),
                    testTag = "category_checklist",
                    onClick = { onOpenCategoryHub(DashboardCategoryHub.CHECKLIST) }
                )
            }
            DashboardIconKey.HOME_VISIT -> {
                GridTileSpec(
                    meta = meta,
                    badgeText = "Visit",
                    badgeBg = Color(0xFF0F766E),
                    testTag = "category_home_visit",
                    onClick = { onOpenCategoryHub(DashboardCategoryHub.HOME_VISIT) }
                )
            }
            DashboardIconKey.JADWAL_WALI -> {
                val jadwalBadge = todayMyShiftBadge?.takeIf { it.isNotBlank() } ?: "Shift"
                GridTileSpec(
                    meta = meta,
                    badgeText = jadwalBadge,
                    badgeBg = Color(0xFF0369A1),
                    testTag = "category_jadwal_wali",
                    onClick = { onOpenCategoryHub(DashboardCategoryHub.JADWAL_WALI) }
                )
            }
            DashboardIconKey.KLAIM_ANAK_ASUH -> {
                val klaimBadge = if (myFosterStudentsCount > 0) {
                    "$myFosterStudentsCount ${if (isEn) "Kids" else "Anak"}"
                } else {
                    if (isEn) "Claim" else "Klaim"
                }
                GridTileSpec(
                    meta = meta,
                    badgeText = klaimBadge,
                    badgeBg = Color(0xFF4338CA),
                    testTag = "tile_klaim_anak_asuh",
                    onClick = onOpenPilihAnakAsuh
                )
            }
            DashboardIconKey.INFO_PENTING -> {
                val infoBadge = if (unreadInfoPentingCount > 0) {
                    if (isEn) "$unreadInfoPentingCount New" else "$unreadInfoPentingCount Baru"
                } else {
                    "Channel"
                }
                val infoBadgeBg = if (unreadInfoPentingCount > 0) Color(0xFFDC2626) else Color(0xFF0F766E)
                GridTileSpec(
                    meta = meta,
                    badgeText = infoBadge,
                    badgeBg = infoBadgeBg,
                    testTag = "tile_info_penting",
                    onClick = onOpenInfoPenting
                )
            }
            DashboardIconKey.JURNAL_ATURAN -> {
                val journalBadge = if (sharedJournalCount > 0) {
                    "$sharedJournalCount"
                } else {
                    if (isEn) "Notes" else "Catatan"
                }
                GridTileSpec(
                    meta = meta,
                    badgeText = journalBadge,
                    badgeBg = Color(0xFFD97706),
                    testTag = "tile_jurnal_aturan",
                    onClick = onOpenSharedJournal
                )
            }
            DashboardIconKey.BIBLE -> {
                val bibleBadge = if (bibleSavedCount > 0) {
                    "$bibleSavedCount"
                } else {
                    "IND/ENG"
                }
                GridTileSpec(
                    meta = meta,
                    badgeText = bibleBadge,
                    badgeBg = Color(0xFFB45309),
                    testTag = "tile_bible",
                    onClick = onOpenBible
                )
            }
            DashboardIconKey.KRISTEN -> {
                val kristenBadge = when {
                    christianWorshipTodayCount > 0 -> "$christianWorshipTodayCount ${if (isEn) "Log" else "Giat"}"
                    christianStudentsCount > 0 -> "$christianStudentsCount ${if (isEn) "Kids" else "Anak"}"
                    else -> if (isEn) "Faith" else "Kristen"
                }
                GridTileSpec(
                    meta = meta,
                    badgeText = kristenBadge,
                    badgeBg = Color(0xFF4338CA),
                    testTag = "category_kristen",
                    onClick = { onOpenCategoryHub(DashboardCategoryHub.KRISTEN) }
                )
            }
            DashboardIconKey.HINDU -> {
                val hinduBadge = when {
                    hinduWorshipTodayCount > 0 -> "$hinduWorshipTodayCount ${if (isEn) "Log" else "Giat"}"
                    hinduStudentsCount > 0 -> "$hinduStudentsCount ${if (isEn) "Kids" else "Anak"}"
                    else -> if (isEn) "Dharma" else "Hindu"
                }
                GridTileSpec(
                    meta = meta,
                    badgeText = hinduBadge,
                    badgeBg = Color(0xFFD97706),
                    testTag = "category_hindu",
                    onClick = { onOpenCategoryHub(DashboardCategoryHub.HINDU) }
                )
            }
            DashboardIconKey.KESEPAKATAN_BERSAMA -> {
                val kesepakatanBadge = if (kesepakatanCount > 0) {
                    "$kesepakatanCount ${if (isEn) "Topics" else "Topik"}"
                } else {
                    if (isEn) "Rules" else "Pasal"
                }
                GridTileSpec(
                    meta = meta,
                    badgeText = kesepakatanBadge,
                    badgeBg = Color(0xFF7C3AED),
                    testTag = "tile_kesepakatan_bersama",
                    onClick = onOpenKesepakatanBersama
                )
            }
            DashboardIconKey.ALAT -> {
                val alatBadge = if (camScanCount > 0) {
                    "$camScanCount Scan"
                } else {
                    "Cam Scan"
                }
                GridTileSpec(
                    meta = meta,
                    badgeText = alatBadge,
                    badgeBg = Color(0xFF0F766E),
                    testTag = "category_alat",
                    onClick = { onOpenCategoryHub(DashboardCategoryHub.ALAT) }
                )
            }
            DashboardIconKey.HIBURAN -> {
                GridTileSpec(
                    meta = meta,
                    badgeText = if (isEn) "Games" else "Game",
                    badgeBg = Color(0xFF6D28D9),
                    testTag = "tile_hiburan",
                    onClick = onOpenHiburan
                )
            }
        }
    }

    val carouselColumns = remember(orderedSpecs) {
        buildTwoRowCarouselColumns(orderedSpecs)
    }
    val canScrollBackward by remember { derivedStateOf { lazyRowState.canScrollBackward } }
    val canScrollForward by remember { derivedStateOf { lazyRowState.canScrollForward } }
    val showScrollIndicator by remember {
        derivedStateOf { canScrollBackward || canScrollForward || carouselColumns.size > 4 }
    }
    val scrollProgress by remember {
        derivedStateOf {
            val layoutInfo = lazyRowState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            if (totalItems <= 1) {
                0f
            } else {
                val viewportWidth = (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset).coerceAtLeast(1)
                val firstItem = layoutInfo.visibleItemsInfo.firstOrNull()
                val itemStep = ((firstItem?.size ?: 1) + layoutInfo.mainAxisItemSpacing).coerceAtLeast(1)
                val totalContentWidth = totalItems * itemStep - layoutInfo.mainAxisItemSpacing +
                    layoutInfo.beforeContentPadding + layoutInfo.afterContentPadding
                val maxScroll = (totalContentWidth - viewportWidth).coerceAtLeast(1)
                val currentScroll = lazyRowState.firstVisibleItemIndex * itemStep +
                    lazyRowState.firstVisibleItemScrollOffset
                (currentScroll.toFloat() / maxScroll.toFloat()).coerceIn(0f, 1f)
            }
        }
    }
    val thumbFraction by remember {
        derivedStateOf {
            val layoutInfo = lazyRowState.layoutInfo
            val totalItems = layoutInfo.totalItemsCount
            if (totalItems <= 0) {
                1f
            } else {
                val viewportWidth = (layoutInfo.viewportEndOffset - layoutInfo.viewportStartOffset).coerceAtLeast(1)
                val firstItem = layoutInfo.visibleItemsInfo.firstOrNull()
                val itemStep = ((firstItem?.size ?: 1) + layoutInfo.mainAxisItemSpacing).coerceAtLeast(1)
                val totalContentWidth = (totalItems * itemStep - layoutInfo.mainAxisItemSpacing +
                    layoutInfo.beforeContentPadding + layoutInfo.afterContentPadding).coerceAtLeast(viewportWidth)
                (viewportWidth.toFloat() / totalContentWidth.toFloat()).coerceIn(0.28f, 0.85f)
            }
        }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Super-App 2-Baris Geser Mulus Per Kolom dengan Bingkai Kartu Pastel Lembut
        val containerCardBg = MaterialTheme.colorScheme.surface
        val isDarkContainer = containerCardBg.red * 0.299f + containerCardBg.green * 0.587f + containerCardBg.blue * 0.114f < 0.5f
        ElevatedCard(
            modifier = Modifier
                .fillMaxWidth()
                .border(
                    width = 1.dp,
                    color = if (isDarkContainer) Color(0xFF3E3063) else Color(0xFFEDE9FE),
                    shape = RoundedCornerShape(22.dp)
                ),
            shape = RoundedCornerShape(22.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = containerCardBg),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
        ) {
            val cardBg = containerCardBg
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = if (showScrollIndicator) 10.dp else 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val horizontalPadding = 10.dp
                    val itemSpacing = 8.dp
                    val innerWidth = (maxWidth - horizontalPadding * 2).coerceAtLeast(240.dp)
                    // 3.55 kolom terlihat pada ponsel agar kartu ke-4 mengintip manis seperti referensi
                    val columnWidth = ((innerWidth - itemSpacing * 3) / 3.55f).coerceIn(78.dp, 112.dp)

                    Box(modifier = Modifier.fillMaxWidth()) {
                        LazyRow(
                            state = lazyRowState,
                            contentPadding = PaddingValues(horizontal = horizontalPadding),
                            horizontalArrangement = Arrangement.spacedBy(itemSpacing),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("quick_menu_carousel_row")
                        ) {
                            itemsIndexed(
                                items = carouselColumns,
                                key = { _, col -> col.top.testTag }
                            ) { _, col ->
                                Column(
                                    modifier = Modifier.width(columnWidth),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SuperAppGridItem(
                                        title = col.top.meta.title,
                                        imageRes = col.top.meta.imageRes,
                                        tileBg = col.top.meta.tileBg,
                                        tileBorder = col.top.meta.tileBorder,
                                        badgeText = col.top.badgeText,
                                        badgeBg = col.top.badgeBg,
                                        onClick = col.top.onClick,
                                        testTag = col.top.testTag,
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .tourTarget(tourRegistry, col.top.meta.key.toTourTargetId())
                                    )
                                    val bottom = col.bottom
                                    if (bottom != null) {
                                        SuperAppGridItem(
                                            title = bottom.meta.title,
                                            imageRes = bottom.meta.imageRes,
                                            tileBg = bottom.meta.tileBg,
                                            tileBorder = bottom.meta.tileBorder,
                                            badgeText = bottom.badgeText,
                                            badgeBg = bottom.badgeBg,
                                            onClick = bottom.onClick,
                                            testTag = bottom.testTag,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .tourTarget(tourRegistry, bottom.meta.key.toTourTargetId())
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.height(106.dp))
                                    }
                                }
                            }
                        }

                        if (canScrollBackward) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .width(12.dp)
                                    .height(220.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(cardBg.copy(alpha = 0.90f), Color.Transparent)
                                        )
                                    )
                            )
                        }
                        if (canScrollForward) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .width(16.dp)
                                    .height(220.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color.Transparent, cardBg.copy(alpha = 0.92f))
                                        )
                                    )
                            )
                        }
                    }
                }

                if (showScrollIndicator) {
                    val trackWidth = 60.dp
                    val thumbWidth = trackWidth * thumbFraction
                    Box(
                        modifier = Modifier
                            .width(trackWidth)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(if (isDarkContainer) Color(0xFF3B2E5C) else Color(0xFFE5E0F5))
                            .testTag("quick_menu_scroll_indicator")
                    ) {
                        Box(
                            modifier = Modifier
                                .offset(x = (trackWidth - thumbWidth) * scrollProgress)
                                .width(thumbWidth)
                                .height(4.dp)
                                .clip(CircleShape)
                                .background(WaliPrimary)
                        )
                    }
                }
            }
        }

        // Baris 3: Puskesmas Rujukan (Banner Horisontal Cantik — opsional bila digantikan Carousel)
        if (showPuskesmasCard) {
            PuskesmasWideCard(
                faskesSubtitle = faskesBannerSubtitle,
                onClick = onShowPuskesmasInfo,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
fun SuperAppGridItem(
    title: String,
    imageRes: Int,
    tileBg: Color,
    badgeText: String? = null,
    badgeBg: Color = WaliPrimary,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier,
    tileBorder: Color = Color(0xFFE9D5FF)
) {
    val surfaceColor = MaterialTheme.colorScheme.surface
    val isDarkTile = surfaceColor.red * 0.299f + surfaceColor.green * 0.587f + surfaceColor.blue * 0.114f < 0.5f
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
                tileBg.copy(alpha = 0.72f),
                tileBg
            )
        )
    }
    val cardBorderColor = if (isDarkTile) tileBorder.copy(alpha = 0.30f) else tileBorder

    Box(
        modifier = modifier
            .height(106.dp)
            .shadow(
                elevation = if (isDarkTile) 1.dp else 1.5.dp,
                shape = RoundedCornerShape(16.dp),
                spotColor = tileBorder
            )
            .clip(RoundedCornerShape(16.dp))
            .background(cardFill)
            .border(1.dp, cardBorderColor, RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 12.dp, bottom = 7.dp, start = 5.dp, end = 5.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            // Crisp white soft-rounded icon container showcasing the 3D pastel clay icon
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .shadow(2.dp, RoundedCornerShape(14.dp), spotColor = tileBorder)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .border(1.dp, Color.White.copy(alpha = 0.9f), RoundedCornerShape(14.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = title,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(11.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.height(5.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 28.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = title,
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    color = if (isDarkTile) Color(0xFFF5F3FF) else Color(0xFF231942),
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    lineHeight = 12.5.sp,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        if (!badgeText.isNullOrBlank()) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 5.dp, top = 5.dp)
                    .clip(RoundedCornerShape(7.dp))
                    .background(badgeBg)
                    .border(1.dp, Color.White.copy(alpha = 0.92f), RoundedCornerShape(7.dp))
                    .padding(horizontal = 5.5.dp, vertical = 1.5.dp)
            ) {
                Text(
                    text = badgeText,
                    fontSize = 8.5.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color.White,
                    maxLines = 1
                )
            }
        }
    }
}

@Composable
fun CartoonMenuCard(
    title: String,
    subtitle: String,
    imageRes: Int,
    badgeText: String,
    badgeBg: Color,
    badgeColor: Color,
    bgGradient: List<Color>,
    borderColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    ElevatedCard(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag(testTag),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(bgGradient))
                .border(1.dp, borderColor, RoundedCornerShape(14.dp))
                .padding(horizontal = 10.dp, vertical = 9.dp)
        ) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(54.dp)
                        .shadow(4.dp, CircleShape, spotColor = WaliPrimary.copy(alpha = 0.25f))
                        .clip(CircleShape)
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = imageRes),
                        contentDescription = title,
                        modifier = Modifier.size(52.dp),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = title,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = subtitle,
                    fontSize = 10.5.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(modifier = Modifier.height(4.dp))

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(badgeBg)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = badgeText,
                        fontSize = 9.5.sp,
                        fontWeight = FontWeight.Bold,
                        color = badgeColor,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun PuskesmasWideCard(
    faskesSubtitle: String = "",
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isEn = LocalAppStrings.current.isEnglish
    ElevatedCard(
        modifier = modifier
            .clickable(onClick = onClick)
            .testTag("tile_puskesmas_info"),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.elevatedCardColors(
            containerColor = MaterialTheme.colorScheme.surface
        ),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.horizontalGradient(
                        listOf(Color(0xFFFFFBEB), Color(0xFFFFF7ED), Color(0xFFFFFFFF))
                    )
                )
                .border(1.dp, Color(0xFFFDE68A), RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .shadow(3.dp, CircleShape, spotColor = Color(0xFFD97706).copy(alpha = 0.2f))
                    .clip(CircleShape)
                    .background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_menu_puskesmas),
                    contentDescription = if (isEn) "Referral Puskesmas" else "Puskesmas Rujukan",
                    modifier = Modifier.size(46.dp),
                    contentScale = ContentScale.Crop
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = if (isEn) "Referral Faskes & Puskesmas" else "Faskes & Puskesmas Rujukan",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(Color(0xFFFFEDD5))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = if (isEn) "24h ER" else "UGD 24 Jam",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFC2410C)
                        )
                    }
                }
                Text(
                    text = faskesSubtitle.ifBlank {
                        if (isEn) "View health facilities directory & emergency SOP" else "Lihat daftar fasilitas kesehatan & SOP darurat"
                    },
                    fontSize = 11.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}
