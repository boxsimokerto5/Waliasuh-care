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
    val tileBg: Color
)

fun dashboardIconUiMeta(key: DashboardIconKey, isEn: Boolean): DashboardIconUiMeta {
    return when (key) {
        DashboardIconKey.BEROBAT -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Treatment" else "Berobat",
            imageRes = R.drawable.img_menu_rencana,
            tileBg = Color(0xFFE0F2FE)
        )
        DashboardIconKey.KUNJUNGAN -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Visits" else "Kunjungan",
            imageRes = R.drawable.img_menu_kunjungan,
            tileBg = Color(0xFFDBEAFE)
        )
        DashboardIconKey.ORANG_TUA -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Parents" else "Hubungan Ortu",
            imageRes = R.drawable.img_menu_orang_tua,
            tileBg = Color(0xFFE0E7FF)
        )
        DashboardIconKey.ANAK_ASUH -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Students" else "Anak Asuh",
            imageRes = R.drawable.img_menu_anak_asuh,
            tileBg = Color(0xFFF3E8FF)
        )
        DashboardIconKey.PUASA -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Fasting" else "Puasa",
            imageRes = R.drawable.img_menu_input_puasa,
            tileBg = Color(0xFFCCFBF1)
        )
        DashboardIconKey.HAID -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Period" else "Haid",
            imageRes = R.drawable.img_menu_daftar_haid,
            tileBg = Color(0xFFFCE7F3)
        )
        DashboardIconKey.PESAN -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Shift Notes" else "Pesan Shift",
            imageRes = R.drawable.img_menu_pesan_shift,
            tileBg = Color(0xFFFEF3C7)
        )
        DashboardIconKey.MENGAJI -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Recitation" else "Mengaji",
            imageRes = R.drawable.img_menu_mengaji,
            tileBg = Color(0xFFD1FAE5)
        )
        DashboardIconKey.SHOLAT -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "5 Prayers" else "Absen Sholat",
            imageRes = R.drawable.img_menu_sholat,
            tileBg = Color(0xFFD1FAE5)
        )
        DashboardIconKey.TABUNGAN -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Savings" else "Tabungan",
            imageRes = R.drawable.img_menu_tabungan,
            tileBg = Color(0xFFFEF3C7)
        )
        DashboardIconKey.KONSELING -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Counseling" else "Konseling",
            imageRes = R.drawable.img_menu_konseling,
            tileBg = Color(0xFFEDE9FE)
        )
        DashboardIconKey.PELANGGARAN -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Violations" else "Pelanggaran",
            imageRes = R.drawable.img_menu_tindakan,
            tileBg = Color(0xFFFEE2E2)
        )
        DashboardIconKey.JADWAL_WALI -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Duty Roster" else "Jadwal",
            imageRes = R.drawable.img_menu_jadwal,
            tileBg = Color(0xFFE0F2FE)
        )
        DashboardIconKey.KLAIM_ANAK_ASUH -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Claim Foster" else "Klaim Anak Asuh",
            imageRes = R.drawable.img_menu_klaim_anak_asuh,
            tileBg = Color(0xFFE0E7FF)
        )
        DashboardIconKey.INFO_PENTING -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Info Channel" else "Info Penting",
            imageRes = R.drawable.img_menu_info_penting,
            tileBg = Color(0xFFCCFBF1)
        )
        DashboardIconKey.JURNAL_ATURAN -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Journal & Rules" else "Jurnal & Aturan",
            imageRes = R.drawable.img_menu_jurnal_aturan,
            tileBg = Color(0xFFFFEDD5)
        )
        DashboardIconKey.BIBLE -> DashboardIconUiMeta(
            key = key,
            title = "Bible",
            imageRes = R.drawable.img_menu_bible,
            tileBg = Color(0xFFFEF3C7)
        )
        DashboardIconKey.KRISTEN -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Christian" else "Agama Kristen",
            imageRes = R.drawable.img_menu_kristen,
            tileBg = Color(0xFFE0E7FF)
        )
        DashboardIconKey.HINDU -> DashboardIconUiMeta(
            key = key,
            title = if (isEn) "Hindu Dharma" else "Agama Hindu",
            imageRes = R.drawable.img_menu_hindu,
            tileBg = Color(0xFFFEF3C7)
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
    unreadInfoPentingCount: Int = 0,
    bibleSavedCount: Int = 0,
    sharedJournalCount: Int = 0,
    christianStudentsCount: Int = 0,
    christianWorshipTodayCount: Int = 0,
    hinduStudentsCount: Int = 0,
    hinduWorshipTodayCount: Int = 0,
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
        // Super-App 2-Baris Geser Mulus Per Kolom (tetap penuh saat menu bertambah)
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
            elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.5.dp)
        ) {
            val cardBg = MaterialTheme.colorScheme.surface
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 12.dp, bottom = if (showScrollIndicator) 9.dp else 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val horizontalPadding = 8.dp
                    val itemSpacing = 2.dp
                    val innerWidth = (maxWidth - horizontalPadding * 2).coerceAtLeast(240.dp)
                    // 3.65 kolom terlihat pada ponsel agar kolom ke-4 mengintip halus (mengajak geser sedikit-sedikit)
                    // dan tetap membuat seluruh 4 kolom awal mudah dijangkau tanpa halaman kosong saat menu > 8.
                    val columnWidth = ((innerWidth - itemSpacing * 3) / 3.65f).coerceIn(72.dp, 108.dp)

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
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    SuperAppGridItem(
                                        title = col.top.meta.title,
                                        imageRes = col.top.meta.imageRes,
                                        tileBg = col.top.meta.tileBg,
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
                                            badgeText = bottom.badgeText,
                                            badgeBg = bottom.badgeBg,
                                            onClick = bottom.onClick,
                                            testTag = bottom.testTag,
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .tourTarget(tourRegistry, bottom.meta.key.toTourTargetId())
                                        )
                                    } else {
                                        Spacer(modifier = Modifier.height(98.dp))
                                    }
                                }
                            }
                        }

                        if (canScrollBackward) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterStart)
                                    .width(14.dp)
                                    .height(206.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(cardBg.copy(alpha = 0.92f), Color.Transparent)
                                        )
                                    )
                            )
                        }
                        if (canScrollForward) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.CenterEnd)
                                    .width(18.dp)
                                    .height(206.dp)
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(Color.Transparent, cardBg.copy(alpha = 0.94f))
                                        )
                                    )
                            )
                        }
                    }
                }

                if (showScrollIndicator) {
                    val trackWidth = 56.dp
                    val thumbWidth = trackWidth * thumbFraction
                    Box(
                        modifier = Modifier
                            .width(trackWidth)
                            .height(4.dp)
                            .clip(CircleShape)
                            .background(MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.45f))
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
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp, horizontal = 2.dp)
            .heightIn(min = 48.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            contentAlignment = Alignment.TopCenter,
            modifier = Modifier.padding(top = 4.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(54.dp)
                    .shadow(2.dp, RoundedCornerShape(16.dp), spotColor = tileBg)
                    .clip(RoundedCornerShape(16.dp))
                    .background(tileBg)
                    .border(1.dp, Color.White.copy(alpha = 0.85f), RoundedCornerShape(16.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = imageRes),
                    contentDescription = title,
                    modifier = Modifier
                        .size(46.dp)
                        .clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            }

            if (!badgeText.isNullOrBlank()) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = (-4).dp, y = (-5).dp)
                        .clip(RoundedCornerShape(7.dp))
                        .background(badgeBg)
                        .border(1.dp, Color.White, RoundedCornerShape(7.dp))
                        .padding(horizontal = 5.dp, vertical = 1.dp)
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

        Spacer(modifier = Modifier.height(5.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 28.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Text(
                text = title,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 13.sp,
                overflow = TextOverflow.Ellipsis
            )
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
                        listOf(Color(0xFFE0F2FE), Color(0xFFF0FDF4), Color(0xFFFFFFFF))
                    )
                )
                .border(1.dp, Color(0xFFBAE6FD), RoundedCornerShape(14.dp))
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .shadow(3.dp, CircleShape, spotColor = Color(0xFF0284C7).copy(alpha = 0.2f))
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
                            .background(Color(0xFFDCFCE7))
                            .padding(horizontal = 5.dp, vertical = 1.dp)
                    ) {
                        Text(
                            text = if (isEn) "24h ER" else "UGD 24 Jam",
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF16A34A)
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
