@file:OptIn(androidx.compose.foundation.layout.ExperimentalLayoutApi::class)

package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.DirectionsRun
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Healing
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.MedicalServices
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ActivityAttendanceHelper
import com.example.data.model.ActivityAttendanceRecord
import com.example.data.model.ActivityCategory
import com.example.data.model.ChildStudent
import com.example.data.model.ChristianWorshipHelper
import com.example.data.model.ChristianWorshipRecord
import com.example.data.model.DashboardBannerActionType
import com.example.data.model.DashboardBannerFeatureTarget
import com.example.data.model.DashboardBannerItem
import com.example.data.model.DashboardIconKey
import com.example.data.model.HinduWorshipHelper
import com.example.data.model.HinduWorshipRecord
import com.example.data.model.KonselingHelper
import com.example.data.model.MedicalRecord
import com.example.data.model.PelanggaranHelper
import com.example.data.model.SchoolCalendarHelper
import com.example.data.model.ShiftMessage
import com.example.data.model.SholatHelper
import com.example.data.model.SholatWaktu
import com.example.data.model.StudentReligionHelper
import com.example.data.model.TabunganHelper
import com.example.data.model.WaliGalleryHelper
import com.example.data.model.WaliScheduleEntry
import com.example.data.model.WaliScheduleHelper
import com.example.data.model.WaliShiftCode
import com.example.ui.HealthViewModel
import com.example.ui.UserRole
import com.example.ui.components.CategoryHubOverlay
import com.example.ui.components.DashboardBannerCarousel
import com.example.ui.components.DashboardCategoryHub
import com.example.ui.components.DashboardModalState
import com.example.ui.components.DashboardTopHeroPager
import com.example.ui.components.DashboardTourOverlay
import com.example.ui.components.FaskesBadge
import com.example.ui.components.InpatientStudentsStrip
import com.example.ui.components.QuickMenuTiles
import com.example.ui.components.ShiftMessageDetailSheet
import com.example.ui.components.StatusBadge
import com.example.ui.components.StudentAvatar
import com.example.ui.components.TodayShiftMessagesStrip
import com.example.ui.components.TourCoordinateRegistry
import com.example.ui.components.UpcomingCalendarAgendaStrip
import com.example.ui.components.TourTargetId
import com.example.ui.components.buildDashboardTourSteps
import com.example.ui.components.buildTwoRowCarouselColumns
import com.example.ui.components.rememberDashboardModalState
import com.example.ui.components.tourTarget
import com.example.ui.dialogs.AddStudentDialog
import com.example.ui.dialogs.ChecklistPuasaSheet
import com.example.ui.dialogs.ChristianWorshipReportSheet
import com.example.ui.dialogs.ClaimChristianStudentsSheet
import com.example.ui.dialogs.ClaimHinduStudentsSheet
import com.example.ui.dialogs.CreateFastingSessionDialog
import com.example.ui.dialogs.CreateInfoPentingDialog
import com.example.ui.dialogs.CreatePlanDialog
import com.example.ui.dialogs.CreateShiftMessageDialog
import com.example.ui.dialogs.CreateVisitSessionDialog
import com.example.ui.dialogs.DaftarHaidSheet
import com.example.ui.dialogs.DaftarHadirKunjunganSheet
import com.example.ui.dialogs.DaftarKodeSopSheet
import com.example.ui.dialogs.DaftarPuasaSheet
import com.example.ui.dialogs.DaftarSuciSheet
import com.example.ui.dialogs.DashboardBannerEditorSheet
import com.example.ui.dialogs.DashboardLayoutEditorSheet
import com.example.ui.dialogs.DepartReferralDialog
import com.example.ui.dialogs.DirectTreatmentDialog
import com.example.ui.dialogs.EdaranOrangTuaKunjunganSheet
import com.example.ui.dialogs.EditJadwalSelDialog
import com.example.ui.dialogs.FaskesReferralSheet
import com.example.ui.dialogs.FiqihHaidDialog
import com.example.ui.dialogs.HarapanOrangTuaSheet
import com.example.ui.dialogs.HinduScriptureSheet
import com.example.ui.dialogs.HinduWorshipReportSheet
import com.example.ui.dialogs.ImportJadwalMatriksDialog
import com.example.ui.dialogs.InfoPentingFeedSheet
import com.example.ui.dialogs.InputChristianWorshipDialog
import com.example.ui.dialogs.InputHaidDialog
import com.example.ui.dialogs.InputHinduWorshipDialog
import com.example.ui.dialogs.InputKonselingDialog
import com.example.ui.dialogs.InputMengajiDialog
import com.example.ui.dialogs.InputPuasaDialog
import com.example.ui.dialogs.InputTabunganDialog
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.LocalHospital
import com.example.ui.dialogs.InputTreatmentResultDialog
import com.example.ui.dialogs.JadwalKunjunganSheet
import com.example.ui.dialogs.JadwalMatriksSheet
import com.example.ui.dialogs.SerahTerimaShiftSheet
import com.example.ui.dialogs.JadwalPersonalSheet
import com.example.ui.dialogs.KartuAksesOrangTuaSheet
import com.example.ui.dialogs.KartuMengajiSheet
import com.example.ui.dialogs.KonselingFollowUpSheet
import com.example.ui.dialogs.KonselingGuideDialog
import com.example.ui.dialogs.KonselingHistoryLogsSheet
import com.example.ui.dialogs.KonselingStudentDetailSheet
import com.example.ui.dialogs.LaporanKunjunganSheet
import com.example.ui.dialogs.ManageShiftCodesDialog
import com.example.ui.dialogs.PenyematanTugasSheet
import com.example.ui.dialogs.PesanOrangTuaSheet
import com.example.ui.dialogs.PetugasJamIniDialog
import com.example.ui.dialogs.PilihAnakAsuhSheet
import com.example.ui.dialogs.PilihanAksesOrangTuaSheet
import com.example.ui.dialogs.PrintPdfDialog
import com.example.ui.dialogs.RankingPuasaSheet
import com.example.ui.dialogs.RekapIzinJadwalSheet
import com.example.ui.dialogs.RiwayatMengajiSheet
import com.example.ui.dialogs.ShareWhatsAppDialog
import com.example.ui.dialogs.ShiftHistorySheet
import com.example.ui.dialogs.ShiftMessagesSheet
import com.example.ui.dialogs.SholatAttendanceSheet
import com.example.ui.dialogs.SiswaPerKecamatanSheet
import com.example.ui.dialogs.StudentDetailDialog
import com.example.ui.dialogs.SundayChurchScheduleSheet
import com.example.ui.dialogs.AddTabunganGuestStudentSheet
import com.example.ui.dialogs.RemoveTabunganGuestStudentDialog
import com.example.ui.dialogs.TabunganHistoryLogsSheet
import com.example.ui.dialogs.TabunganStudentDetailSheet
import com.example.ui.dialogs.TabunganStudentListSheet
import com.example.ui.dialogs.TreatmentPlanDetailBottomSheet
import com.example.ui.dialogs.WaliGallerySheet
import com.example.ui.theme.LavenderHeaderDarkEnd
import com.example.ui.theme.LavenderHeaderDarkMid
import com.example.ui.theme.LavenderHeaderDarkStart
import com.example.ui.theme.LavenderHeaderEnd
import com.example.ui.theme.LavenderHeaderMid
import com.example.ui.theme.LavenderHeaderStart
import com.example.ui.theme.StatusDeparted
import com.example.ui.theme.WaliPrimary
import com.example.util.DateUtils
import com.example.util.PdfReportGenerator
import com.example.util.TopOnAdManager
import com.example.util.i18n.LocalAppStrings
import java.io.File
import java.util.Calendar
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.BottomSheetDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.ui.text.style.TextOverflow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: HealthViewModel,
    waliName: String,
    activePlans: List<MedicalRecord>,
    students: List<ChildStudent>,
    onNavigateToPlan: () -> Unit,
    onNavigateToRecords: () -> Unit,
    onNavigateToStudents: () -> Unit,
    onNavigateToProfile: () -> Unit,
    modifier: Modifier = Modifier,
    modalState: DashboardModalState = rememberDashboardModalState(),
    renderInlineCategoryHub: Boolean = true,
    renderInlineBibleSheet: Boolean = true,
    renderInlineQuranSheet: Boolean = true,
    renderInlineAlatModals: Boolean = true
) {
    val context = LocalContext.current
    val s = LocalAppStrings.current
    val isEn = s.isEnglish
    val coroutineScope = rememberCoroutineScope()
    val schoolProfile by viewModel.schoolProfile.collectAsStateWithLifecycle()
    val shiftMessages by viewModel.shiftMessages.collectAsStateWithLifecycle()
    val waliAccounts by viewModel.waliAccounts.collectAsStateWithLifecycle()
    val currentWaliAccount by viewModel.currentWaliAccount.collectAsStateWithLifecycle()
    val activeHaidRecords by viewModel.activeHaidRecords.collectAsStateWithLifecycle()
    val suciRecords by viewModel.suciRecords.collectAsStateWithLifecycle()
    val allRecords by viewModel.allRecords.collectAsStateWithLifecycle()
    val fastingSessions by viewModel.fastingSessions.collectAsStateWithLifecycle()
    val fastingRecords by viewModel.fastingRecords.collectAsStateWithLifecycle()
    val mengajiRecords by viewModel.mengajiRecords.collectAsStateWithLifecycle()
    val sholatRecords by viewModel.sholatRecords.collectAsStateWithLifecycle()
    val christianWorshipRecords by viewModel.christianWorshipRecords.collectAsStateWithLifecycle()
    val isSavingChristianWorship by viewModel.isSavingChristianWorship.collectAsStateWithLifecycle()
    val hinduWorshipRecords by viewModel.hinduWorshipRecords.collectAsStateWithLifecycle()
    val isSavingHinduWorship by viewModel.isSavingHinduWorship.collectAsStateWithLifecycle()
    val visitSessions by viewModel.waliVisibleVisitSessions.collectAsStateWithLifecycle()
    val visitRecords by viewModel.visitRecords.collectAsStateWithLifecycle()
    val visitSessionSwaps by viewModel.visitSessionSwaps.collectAsStateWithLifecycle()
    val parentAccessLinks by viewModel.parentAccessLinks.collectAsStateWithLifecycle()
    val parentMessages by viewModel.parentMessages.collectAsStateWithLifecycle()
    val parentExpectations by viewModel.parentExpectations.collectAsStateWithLifecycle()
    val tabunganTransactions by viewModel.tabunganTransactions.collectAsStateWithLifecycle()
    val tabunganLogs by viewModel.tabunganLogs.collectAsStateWithLifecycle()
    val tabunganGuestStudents by viewModel.tabunganGuestStudents.collectAsStateWithLifecycle()
    val konselingRecords by viewModel.konselingRecords.collectAsStateWithLifecycle()
    val konselingLogs by viewModel.konselingLogs.collectAsStateWithLifecycle()
    val pelanggaranRecords by viewModel.pelanggaranRecords.collectAsStateWithLifecycle()
    val pelanggaranLogs by viewModel.pelanggaranLogs.collectAsStateWithLifecycle()
    val activePelanggaranRuleSpecs by viewModel.activePelanggaranRuleSpecs.collectAsStateWithLifecycle()
    val activityCategories by viewModel.activityCategories.collectAsStateWithLifecycle()
    val activityAttendanceRecords by viewModel.activityAttendanceRecords.collectAsStateWithLifecycle()
    val checklistSessions by viewModel.checklistSessions.collectAsStateWithLifecycle()
    val checklistRecords by viewModel.checklistRecords.collectAsStateWithLifecycle()
    val homeVisitSessions by viewModel.homeVisitSessions.collectAsStateWithLifecycle()
    val homeVisitReports by viewModel.homeVisitReports.collectAsStateWithLifecycle()
    val camScanRecords by viewModel.camScanRecords.collectAsStateWithLifecycle()
    val incomingTandemBundles by viewModel.incomingTandemRequestBundles.collectAsStateWithLifecycle()
    val schoolShiftCodes by viewModel.schoolShiftCodes.collectAsStateWithLifecycle()
    val schoolScheduleEntries by viewModel.schoolScheduleEntries.collectAsStateWithLifecycle()
    val shiftHandovers by viewModel.shiftHandovers.collectAsStateWithLifecycle()
    val shiftHandoverDraftCount = remember(shiftHandovers) {
        shiftHandovers.count {
            it.status.equals(com.example.data.model.ShiftHandoverHelper.STATUS_DRAFT, ignoreCase = true)
        }
    }
    val currentUserRole by viewModel.currentUserRole.collectAsStateWithLifecycle()
    val currentUsername by viewModel.currentUsername.collectAsStateWithLifecycle()
    val isAnakSuperAdmin by viewModel.isAnakSuperAdmin.collectAsStateWithLifecycle()
    val isAnakAdminSekolah by viewModel.isAnakAdminSekolah.collectAsStateWithLifecycle()
    val isAnakAdminPenyematan by viewModel.isAnakAdminPenyematan.collectAsStateWithLifecycle()
    val dashboardIconOrder by viewModel.dashboardIconOrder.collectAsStateWithLifecycle()
    val isSavingDashboardLayout by viewModel.isSavingDashboardLayout.collectAsStateWithLifecycle()
    val dashboardBannerConfig by viewModel.dashboardBannerConfig.collectAsStateWithLifecycle()
    val isSavingDashboardBanner by viewModel.isSavingDashboardBanner.collectAsStateWithLifecycle()
    val isUploadingBannerImage by viewModel.isUploadingBannerImage.collectAsStateWithLifecycle()
    val showDashboardTour by viewModel.showDashboardTour.collectAsStateWithLifecycle()
    val infoPentingPosts by viewModel.infoPentingPosts.collectAsStateWithLifecycle()
    val infoPentingReactions by viewModel.infoPentingReactions.collectAsStateWithLifecycle()
    val infoPentingComments by viewModel.infoPentingComments.collectAsStateWithLifecycle()
    val unreadInfoPentingCount by viewModel.unreadInfoPentingCount.collectAsStateWithLifecycle()
    val isPublishingInfoPenting by viewModel.isPublishingInfoPenting.collectAsStateWithLifecycle()
    val bibleBookmarks by viewModel.bibleBookmarks.collectAsStateWithLifecycle()
    val bibleNotes by viewModel.bibleNotes.collectAsStateWithLifecycle()
    val sharedJournalNotes by viewModel.sharedJournalNotes.collectAsStateWithLifecycle()
    val kesepakatanCategories by viewModel.kesepakatanCategories.collectAsStateWithLifecycle()
    val canManageKesepakatanBersama by viewModel.canManageKesepakatanBersama.collectAsStateWithLifecycle()
    val schoolCalendarNotes by viewModel.schoolCalendarNotes.collectAsStateWithLifecycle()
    val isUploadingStudentPhoto by viewModel.isUploadingStudentPhoto.collectAsStateWithLifecycle()
    val waliGalleryPosts by viewModel.waliGalleryPosts.collectAsStateWithLifecycle()
    val isPublishingGalleryPost by viewModel.isPublishingGalleryPost.collectAsStateWithLifecycle()
    val chatMediaLocalSaves by viewModel.chatMediaLocalSaves.collectAsStateWithLifecycle()
    val chatAutoSaveMediaEnabled by viewModel.chatAutoSaveMediaEnabled.collectAsStateWithLifecycle()
    val isSendingChatPhoto by viewModel.isSendingChatPhoto.collectAsStateWithLifecycle()
    val isSavingChatMedia by viewModel.isSavingChatMedia.collectAsStateWithLifecycle()
    val chatLocalSavesByMsgId = remember(chatMediaLocalSaves) {
        chatMediaLocalSaves.associateBy { it.messageId }
    }
    val isAdminUser = currentUserRole == com.example.ui.UserRole.ADMIN || currentUserRole == com.example.ui.UserRole.SUPERADMIN
    val canManageSchedule = isAdminUser || isAnakSuperAdmin || isAnakAdminSekolah
    val canPinScheduleTasks = canManageSchedule || isAnakAdminPenyematan

    LaunchedEffect(Unit) {
        viewModel.syncDashboardIconLayoutNow()
        viewModel.syncDashboardBannersNow()
        viewModel.syncInfoPentingChannelNow()
    }
    LaunchedEffect(modalState.showInfoPentingSheet) {
        if (modalState.showInfoPentingSheet) {
            viewModel.syncInfoPentingChannelNow()
            viewModel.markInfoPentingRead()
        }
    }
    LaunchedEffect(modalState.showAbsenSholatSheet) {
        if (modalState.showAbsenSholatSheet) {
            viewModel.syncSholatOnlineQuietly()
        }
    }
    LaunchedEffect(modalState.showBibleSheet) {
        if (modalState.showBibleSheet) {
            viewModel.syncBibleOnlineQuietly()
        }
    }
    LaunchedEffect(modalState.showSharedJournalSheet) {
        if (modalState.showSharedJournalSheet) {
            viewModel.syncSharedJournalNotesOnlineQuietly()
        }
    }
    LaunchedEffect(modalState.showKesepakatanBersamaSheet) {
        if (modalState.showKesepakatanBersamaSheet) {
            viewModel.syncKesepakatanBersamaOnlineQuietly()
        }
    }
    LaunchedEffect(modalState.showSchoolCalendarSheet) {
        if (modalState.showSchoolCalendarSheet) {
            viewModel.syncSchoolCalendarNotesOnlineQuietly()
        }
    }
    LaunchedEffect(currentUserRole) {
        if (currentUserRole == com.example.ui.UserRole.WALI) {
            viewModel.maybeStartDashboardTourOnWaliEntry()
        }
    }
    LaunchedEffect(
        modalState.activeCategoryHub,
        modalState.showInputTabunganDialog,
        modalState.showTabunganStudentListSheet,
        modalState.showTabunganHistoryLogsSheet,
        modalState.tabunganStudentForDetail
    ) {
        if (modalState.activeCategoryHub == DashboardCategoryHub.TABUNGAN ||
            modalState.showInputTabunganDialog ||
            modalState.showTabunganStudentListSheet ||
            modalState.showTabunganHistoryLogsSheet ||
            modalState.tabunganStudentForDetail != null
        ) {
            viewModel.syncTabunganOnlineQuietly()
        }
    }
    LaunchedEffect(
        modalState.activeCategoryHub,
        modalState.showInputKonselingDialog,
        modalState.showKonselingFollowUpSheet,
        modalState.showKonselingHistoryLogsSheet,
        modalState.konselingStudentForDetail
    ) {
        if (modalState.activeCategoryHub == DashboardCategoryHub.KONSELING ||
            modalState.showInputKonselingDialog ||
            modalState.showKonselingFollowUpSheet ||
            modalState.showKonselingHistoryLogsSheet ||
            modalState.konselingStudentForDetail != null
        ) {
            viewModel.syncKonselingOnlineQuietly()
        }
    }
    LaunchedEffect(
        modalState.activeCategoryHub,
        modalState.showJadwalMatriksSheet,
        modalState.showDaftarKodeSopSheet,
        modalState.showManageShiftCodesDialog,
        modalState.showImportJadwalMatriksDialog,
        modalState.showSerahTerimaShiftSheet,
        modalState.showTukarShiftSheet,
        schoolProfile.tenantCode
    ) {
        if (modalState.activeCategoryHub == DashboardCategoryHub.JADWAL_WALI ||
            modalState.showJadwalMatriksSheet ||
            modalState.showDaftarKodeSopSheet ||
            modalState.showManageShiftCodesDialog ||
            modalState.showImportJadwalMatriksDialog ||
            modalState.showSerahTerimaShiftSheet ||
            modalState.showTukarShiftSheet
        ) {
            viewModel.ensureSchoolShiftCodesSeeded(schoolProfile.tenantCode)
            viewModel.syncShiftHandoversOnlineQuietly()
            viewModel.syncSharedJournalNotesOnlineQuietly()
        }
    }
    LaunchedEffect(
        modalState.activeCategoryHub,
        modalState.showAbsenSholatSheet
    ) {
        if (modalState.activeCategoryHub == DashboardCategoryHub.SHOLAT ||
            modalState.showAbsenSholatSheet
        ) {
            viewModel.syncSholatOnlineQuietly()
        }
    }
    LaunchedEffect(
        modalState.activeCategoryHub,
        modalState.showWaliGallerySheet
    ) {
        if (modalState.activeCategoryHub == DashboardCategoryHub.ORANG_TUA ||
            modalState.showWaliGallerySheet
        ) {
            viewModel.syncWaliGalleryOnlineQuietly()
        }
    }
    LaunchedEffect(
        modalState.activeCategoryHub,
        modalState.showClaimChristianSheet,
        modalState.showInputChristianWorshipDialog,
        modalState.showChristianReportSheet,
        modalState.showSundayChurchSheet
    ) {
        if (modalState.activeCategoryHub == DashboardCategoryHub.KRISTEN ||
            modalState.showClaimChristianSheet ||
            modalState.showInputChristianWorshipDialog ||
            modalState.showChristianReportSheet ||
            modalState.showSundayChurchSheet
        ) {
            viewModel.syncChristianWorshipOnlineQuietly()
        }
    }
    LaunchedEffect(
        modalState.activeCategoryHub,
        modalState.showClaimHinduSheet,
        modalState.showInputHinduWorshipDialog,
        modalState.showHinduReportSheet
    ) {
        if (modalState.activeCategoryHub == DashboardCategoryHub.HINDU ||
            modalState.showClaimHinduSheet ||
            modalState.showInputHinduWorshipDialog ||
            modalState.showHinduReportSheet
        ) {
            viewModel.syncHinduWorshipOnlineQuietly()
        }
    }
    val tabunganTotals = remember(tabunganTransactions) {
        TabunganHelper.computeAggregateTotals(tabunganTransactions)
    }
    val konselingStats = remember(konselingRecords) {
        KonselingHelper.computeAggregateStats(konselingRecords)
    }
    val pelanggaranStats = remember(pelanggaranRecords) {
        PelanggaranHelper.computeSchoolStats(pelanggaranRecords)
    }
    val presensiTodayCount = remember(activityAttendanceRecords) {
        val todayKey = ActivityAttendanceHelper.todayDateKey()
        activityAttendanceRecords.count { !it.isDeleted && it.dateKey == todayKey }
    }
    val checklistActiveCount = remember(checklistSessions) {
        checklistSessions.count { it.isActive }
    }
    val myFosterStudents = remember(students, waliName, currentUsername) {
        students.filter { viewModel.isStudentClaimedByCurrentWali(it) }
    }
    val myFosterStudentIds = remember(myFosterStudents) {
        myFosterStudents.map { it.id }.toSet()
    }
    val myFosterStudentsCount = myFosterStudents.size
    val myFosterParentMessages = remember(parentMessages, myFosterStudentIds) {
        parentMessages.filter { it.studentId in myFosterStudentIds }
    }
    val myFosterParentExpectations = remember(parentExpectations, myFosterStudentIds, isAdminUser) {
        if (isAdminUser && myFosterStudentIds.isEmpty()) parentExpectations
        else parentExpectations.filter { it.studentId in myFosterStudentIds }
    }
    val myWaliGalleryPostsCount = remember(waliGalleryPosts, currentUsername, waliName, isAdminUser) {
        waliGalleryPosts.count { post ->
            !post.isDeleted && (
                isAdminUser || WaliGalleryHelper.matchesWaliOwner(
                    post = post,
                    waliUsername = currentUsername.orEmpty(),
                    waliName = waliName
                )
            )
        }
    }
    val unreadParentMessagesCount = remember(myFosterParentMessages) {
        myFosterParentMessages.count { !it.isReadByWali && it.senderRole.equals("PARENT", ignoreCase = true) }
    }
    var recordToRefer by remember { mutableStateOf<MedicalRecord?>(null) }
    var recordToDiagnose by remember { mutableStateOf<MedicalRecord?>(null) }
    var recordPlanToEdit by remember { mutableStateOf<MedicalRecord?>(null) }
    var selectedPlanForDetail by remember { mutableStateOf<MedicalRecord?>(null) }
    var recordTreatmentToEdit by remember { mutableStateOf<MedicalRecord?>(null) }
    var selectedInpatientRecordForDetail by remember { mutableStateOf<MedicalRecord?>(null) }
    var inpatientPickerForFaskes by remember { mutableStateOf<Pair<String, List<MedicalRecord>>?>(null) }
    var recordToShare by remember { mutableStateOf<MedicalRecord?>(null) }
    var studentForPdfPrint by remember { mutableStateOf<ChildStudent?>(null) }
    var readyTabunganSummaryPdf by remember { mutableStateOf<File?>(null) }
    var readyKonselingSummaryPdf by remember { mutableStateOf<File?>(null) }
    var isGeneratingKonselingPdf by remember { mutableStateOf(false) }
    var readyJadwalPdf by remember { mutableStateOf<File?>(null) }
    val todayMonthKey = remember { WaliScheduleHelper.currentMonthKey() }
    val todayDayOfMonth = remember { WaliScheduleHelper.currentDayOfMonth() }
    val todayMyShiftBadge = remember(schoolScheduleEntries, currentUsername, waliName, todayMonthKey, todayDayOfMonth) {
        val todayEntry = schoolScheduleEntries
            .filter { it.monthKey == todayMonthKey }
            .firstOrNull { WaliScheduleHelper.matchesWaliEntry(it, currentUsername, waliName) }
        val raw = todayEntry?.let { WaliScheduleHelper.parseDayCodes(it.dayCodesJson)[todayDayOfMonth] }.orEmpty()
        WaliScheduleHelper.normalizeCode(raw).takeIf { it.isNotBlank() }
    }
    var showGridTiles by remember { mutableStateOf(true) }
    var showLayoutEditorSheet by remember { mutableStateOf(false) }
    var showBannerEditorSheet by remember { mutableStateOf(false) }
    var selectedTodayShiftMessageId by remember { mutableStateOf<Long?>(null) }

    val dashboardListState = rememberLazyListState()
    val quickMenuRowState = rememberLazyListState()
    val tourRegistry = remember { TourCoordinateRegistry() }
    val tourSteps = remember(isEn) { buildDashboardTourSteps(isEn) }
    var tourStepIndex by remember { mutableIntStateOf(0) }

    LaunchedEffect(showDashboardTour) {
        if (showDashboardTour) {
            tourStepIndex = 0
            showGridTiles = true
            modalState.activeCategoryHub = null
        }
    }

    LaunchedEffect(showDashboardTour, tourStepIndex, dashboardIconOrder, tourSteps) {
        if (showDashboardTour && tourSteps.isNotEmpty()) {
            val step = tourSteps[tourStepIndex.coerceIn(0, tourSteps.lastIndex)]
            when {
                step.targetId == TourTargetId.HERO_CARE -> {
                    dashboardListState.animateScrollToItem(0)
                }
                step.targetId == TourTargetId.TOUR_REPLAY_BUTTON -> {
                    dashboardListState.animateScrollToItem(1)
                }
                step.dashboardIconKey != null -> {
                    showGridTiles = true
                    dashboardListState.animateScrollToItem(1)
                    val ordered = DashboardIconKey.normalizeOrder(dashboardIconOrder.map { it.key })
                    val cols = buildTwoRowCarouselColumns(ordered)
                    val colIdx = cols.indexOfFirst { it.top == step.dashboardIconKey || it.bottom == step.dashboardIconKey }
                    if (colIdx >= 0) {
                        quickMenuRowState.animateScrollToItem(colIdx)
                    }
                }
            }
        }
    }

    fun handleBannerItemClick(banner: DashboardBannerItem) {
        TopOnAdManager.onUserActionClick(context)
        when (banner.actionType) {
            DashboardBannerActionType.NONE -> Unit
            DashboardBannerActionType.EXTERNAL_LINK -> {
                val rawUrl = banner.actionTarget.trim()
                if (rawUrl.isBlank()) return
                val normalizedUrl = if (rawUrl.startsWith("http://", ignoreCase = true) ||
                    rawUrl.startsWith("https://", ignoreCase = true)
                ) {
                    rawUrl
                } else {
                    "https://$rawUrl"
                }
                val opened = runCatching {
                    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalizedUrl)).apply {
                        addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                    }
                    context.startActivity(intent)
                }.isSuccess
                if (!opened) {
                    Toast.makeText(
                        context,
                        if (isEn) "Unable to open link: $normalizedUrl" else "Tidak dapat membuka tautan: $normalizedUrl",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            }
            DashboardBannerActionType.INTERNAL_FEATURE -> {
                when (DashboardBannerFeatureTarget.fromKey(banner.actionTarget)) {
                    DashboardBannerFeatureTarget.FEATURE_FASKES_INFO -> modalState.showPuskesmasInfoSheet = true
                    DashboardBannerFeatureTarget.FEATURE_BEROBAT_HUB -> modalState.activeCategoryHub = DashboardCategoryHub.BEROBAT
                    DashboardBannerFeatureTarget.FEATURE_CREATE_PLAN -> modalState.showCreateDialog = true
                    DashboardBannerFeatureTarget.FEATURE_DIRECT_TREATMENT -> modalState.showDirectTreatmentDialog = true
                    DashboardBannerFeatureTarget.FEATURE_PLAN_PAGE -> onNavigateToPlan()
                    DashboardBannerFeatureTarget.FEATURE_RECORDS_PAGE -> onNavigateToRecords()

                    DashboardBannerFeatureTarget.FEATURE_PUASA_HUB -> modalState.activeCategoryHub = DashboardCategoryHub.PUASA
                    DashboardBannerFeatureTarget.FEATURE_INPUT_PUASA -> modalState.showInputPuasaDialog = true
                    DashboardBannerFeatureTarget.FEATURE_CREATE_PUASA_SESSION -> modalState.showCreatePuasaSessionDialog = true
                    DashboardBannerFeatureTarget.FEATURE_DAFTAR_PUASA -> modalState.showDaftarPuasaSheet = true
                    DashboardBannerFeatureTarget.FEATURE_CHECKLIST_PUASA -> modalState.showChecklistPuasaSheet = true
                    DashboardBannerFeatureTarget.FEATURE_RANKING_PUASA -> modalState.showRankingPuasaSheet = true

                    DashboardBannerFeatureTarget.FEATURE_HAID_HUB -> modalState.activeCategoryHub = DashboardCategoryHub.HAID
                    DashboardBannerFeatureTarget.FEATURE_INPUT_HAID -> modalState.showInputHaidDialog = true
                    DashboardBannerFeatureTarget.FEATURE_DAFTAR_HAID -> modalState.showDaftarHaidSheet = true
                    DashboardBannerFeatureTarget.FEATURE_DAFTAR_SUCI -> modalState.showDaftarSuciSheet = true
                    DashboardBannerFeatureTarget.FEATURE_FIQIH_HAID -> modalState.showFiqihHaidDialog = true

                    DashboardBannerFeatureTarget.FEATURE_MENGAJI_HUB -> modalState.activeCategoryHub = DashboardCategoryHub.MENGAJI
                    DashboardBannerFeatureTarget.FEATURE_INPUT_MENGAJI -> {
                        modalState.mengajiTargetStudent = null
                        modalState.mengajiRecordToEdit = null
                        modalState.showInputMengajiDialog = true
                    }
                    DashboardBannerFeatureTarget.FEATURE_RIWAYAT_MENGAJI -> modalState.showRiwayatMengajiSheet = true
                    DashboardBannerFeatureTarget.FEATURE_KARTU_MENGAJI -> {
                        modalState.mengajiTargetStudent = null
                        modalState.showKartuMengajiSheet = true
                    }

                    DashboardBannerFeatureTarget.FEATURE_PESAN_HUB -> modalState.activeCategoryHub = DashboardCategoryHub.PESAN
                    DashboardBannerFeatureTarget.FEATURE_DAFTAR_PESAN -> modalState.showShiftMessagesSheet = true
                    DashboardBannerFeatureTarget.FEATURE_BUAT_PESAN -> modalState.showCreateShiftMessageDialog = true
                    DashboardBannerFeatureTarget.FEATURE_RIWAYAT_PESAN -> modalState.showShiftHistorySheet = true

                    DashboardBannerFeatureTarget.FEATURE_ORTU_HUB -> modalState.activeCategoryHub = DashboardCategoryHub.ORANG_TUA
                    DashboardBannerFeatureTarget.FEATURE_PILIH_ANAK_ASUH -> modalState.showPilihAnakAsuhSheet = true
                    DashboardBannerFeatureTarget.FEATURE_KARTU_AKSES_ORTU -> modalState.showKartuAksesOrtuSheet = true
                    DashboardBannerFeatureTarget.FEATURE_PILIHAN_AKSES_ORTU -> modalState.showPilihanAksesOrtuSheet = true
                    DashboardBannerFeatureTarget.FEATURE_CHAT_ORTU -> modalState.showPesanOrtuSheet = true
                    DashboardBannerFeatureTarget.FEATURE_HARAPAN_ORTU -> modalState.showHarapanOrtuSheet = true

                    DashboardBannerFeatureTarget.FEATURE_KUNJUNGAN_HUB -> modalState.activeCategoryHub = DashboardCategoryHub.KUNJUNGAN
                    DashboardBannerFeatureTarget.FEATURE_JADWAL_KUNJUNGAN -> modalState.showJadwalKunjunganSheet = true
                    DashboardBannerFeatureTarget.FEATURE_DAFTAR_HADIR_KUNJUNGAN -> {
                        modalState.daftarHadirKunjunganInitialTab = 0
                        modalState.showDaftarHadirKunjunganSheet = true
                    }
                    DashboardBannerFeatureTarget.FEATURE_LAPORAN_KUNJUNGAN -> modalState.showLaporanKunjunganSheet = true
                    DashboardBannerFeatureTarget.FEATURE_SISWA_PER_KECAMATAN -> modalState.showSiswaPerKecamatanSheet = true
                    DashboardBannerFeatureTarget.FEATURE_TABUNGAN_HUB -> modalState.activeCategoryHub = DashboardCategoryHub.TABUNGAN
                    DashboardBannerFeatureTarget.FEATURE_KONSELING_HUB -> modalState.activeCategoryHub = DashboardCategoryHub.KONSELING
                    DashboardBannerFeatureTarget.FEATURE_JADWAL_WALI_HUB -> modalState.activeCategoryHub = DashboardCategoryHub.JADWAL_WALI
                    DashboardBannerFeatureTarget.FEATURE_JADWAL_MATRIKS -> modalState.showJadwalMatriksSheet = true

                    DashboardBannerFeatureTarget.FEATURE_STUDENTS_PAGE -> onNavigateToStudents()
                    DashboardBannerFeatureTarget.FEATURE_PROFILE_PAGE -> onNavigateToProfile()
                    DashboardBannerFeatureTarget.FEATURE_INFO_PENTING -> modalState.showInfoPentingSheet = true
                    DashboardBannerFeatureTarget.FEATURE_ABSEN_SHOLAT -> {
                        modalState.activeCategoryHub = DashboardCategoryHub.SHOLAT
                    }
                    DashboardBannerFeatureTarget.FEATURE_KRISTEN_HUB -> {
                        modalState.activeCategoryHub = DashboardCategoryHub.KRISTEN
                    }
                    DashboardBannerFeatureTarget.FEATURE_KLAIM_KRISTEN -> {
                        modalState.showClaimChristianSheet = true
                    }
                    DashboardBannerFeatureTarget.FEATURE_INPUT_IBADAH_KRISTEN -> {
                        modalState.christianInputInitialTab = 0
                        modalState.christianInputDefaultType = ChristianWorshipRecord.TYPE_DOA_PAGI
                        modalState.christianInputTargetStudent = null
                        modalState.showInputChristianWorshipDialog = true
                    }
                    DashboardBannerFeatureTarget.FEATURE_HINDU_HUB -> {
                        modalState.activeCategoryHub = DashboardCategoryHub.HINDU
                    }
                    DashboardBannerFeatureTarget.FEATURE_KLAIM_HINDU -> {
                        modalState.showClaimHinduSheet = true
                    }
                    DashboardBannerFeatureTarget.FEATURE_INPUT_IBADAH_HINDU -> {
                        modalState.hinduInputInitialTab = 0
                        modalState.hinduInputDefaultType = HinduWorshipRecord.TYPE_TRI_SANDHYA_PAGI
                        modalState.hinduInputTargetStudent = null
                        modalState.showInputHinduWorshipDialog = true
                    }
                    DashboardBannerFeatureTarget.FEATURE_PELANGGARAN_HUB -> {
                        modalState.activeCategoryHub = DashboardCategoryHub.PELANGGARAN
                    }
                    DashboardBannerFeatureTarget.FEATURE_PRESENSI_KEGIATAN_HUB -> {
                        modalState.activeCategoryHub = DashboardCategoryHub.PRESENSI_KEGIATAN
                    }
                    null -> modalState.showPuskesmasInfoSheet = true
                }
            }
        }
    }

    val todayDateFormatted = remember(s.language) {
        DateUtils.formatFullDate(Calendar.getInstance().timeInMillis)
    }
    val todayShortFormatted = remember(s.language) {
        DateUtils.formatShortDate(Calendar.getInstance().timeInMillis, s.language)
    }

    val todayShiftMessages = remember(shiftMessages) {
        shiftMessages
            .filter { DateUtils.isToday(it.followUpDate) }
            .sortedWith(
                compareBy<ShiftMessage> { it.isCompleted }
                    .thenBy {
                        when (it.priority) {
                            "URGENT" -> 0
                            "SEDANG" -> 1
                            else -> 2
                        }
                    }
                    .thenByDescending { it.createdAt }
            )
    }
    val selectedTodayShiftMessage = remember(todayShiftMessages, shiftMessages, selectedTodayShiftMessageId) {
        val targetId = selectedTodayShiftMessageId ?: return@remember null
        shiftMessages.firstOrNull { it.id == targetId }
            ?: todayShiftMessages.firstOrNull { it.id == targetId }
    }

    val agendaNowMillis = remember(schoolCalendarNotes, todayDateFormatted) {
        System.currentTimeMillis()
    }
    val upcomingCalendarAgenda = remember(schoolCalendarNotes, agendaNowMillis) {
        SchoolCalendarHelper.upcomingAgendaNotes(
            notes = schoolCalendarNotes,
            nowMillis = agendaNowMillis,
            daysAhead = 7
        )
    }

    val todayPlans = remember(activePlans) {
        activePlans.filter { DateUtils.isToday(it.planDate) }
    }
    val upcomingPlans = remember(activePlans) {
        activePlans.filter { !DateUtils.isToday(it.planDate) }
    }
    val inpatientRecords = remember(allRecords) {
        allRecords
            .filter { it.isInpatient && it.status != "CANCELLED" }
            .sortedByDescending { it.treatmentDate ?: it.planDate }
    }
    var selectedPlanFilter by remember { mutableStateOf("Hari Ini") }

    val allFaskes = schoolProfile.getAllFaskes()
    val totalToday = todayPlans.size
    val totalSchoolStudents = students.size
    val progressRatio = (totalToday.toFloat() / 20f).coerceIn(0f, 1f)

    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f

    Box(
        modifier = modifier
            .fillMaxSize()
            .onGloballyPositioned { tourRegistry.updateRoot(it) }
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = if (isDarkSurface) MaterialTheme.colorScheme.background else Color(0xFFF8F6FD),
            contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0)
        ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter
        ) {
            // Seamless lavender-purple header extension behind the top half of the hero card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(82.dp)
                    .background(
                        Brush.horizontalGradient(
                            if (isDarkSurface) {
                                listOf(LavenderHeaderDarkStart, LavenderHeaderDarkMid, LavenderHeaderDarkEnd)
                            } else {
                                listOf(LavenderHeaderStart, LavenderHeaderMid, LavenderHeaderEnd)
                            }
                        )
                    )
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colorStops = arrayOf(
                                    0.0f to Color.Transparent,
                                    0.65f to Color.Transparent,
                                    1.0f to (if (isDarkSurface) MaterialTheme.colorScheme.background else Color(0xFFF8F6FD))
                                )
                            )
                        )
                )
            }

            LazyColumn(
                state = dashboardListState,
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = 640.dp)
                    .testTag("dashboard_lazy_list"),
                contentPadding = PaddingValues(start = 12.dp, end = 12.dp, top = 6.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Compact Gojek-Style Top Faskes Notification Strip Card
                item {
                    val customFaskesInpatients = remember(allFaskes, inpatientRecords, isEn) {
                        inpatientRecords.filter { rec ->
                            allFaskes.none { f -> rec.faskes.contains(f, ignoreCase = true) }
                        }.groupBy { it.faskes.ifBlank { if (isEn) "Referral Faskes" else "Faskes Rujukan" } }
                    }
                    val sortedFaskesEntries = remember(allFaskes, todayPlans, inpatientRecords) {
                        allFaskes.map { faskesName ->
                            val count = todayPlans.count { it.faskes.contains(faskesName, ignoreCase = true) }
                            val faskesInpatients = inpatientRecords.filter {
                                it.faskes.contains(faskesName, ignoreCase = true)
                            }
                            Triple(faskesName, count, faskesInpatients)
                        }.sortedWith(
                            compareByDescending<Triple<String, Int, List<MedicalRecord>>> { it.third.isNotEmpty() }
                                .thenByDescending { it.second > 0 }
                        )
                    }

                    DashboardTopHeroPager(
                        todayShortFormatted = todayShortFormatted,
                        waliName = waliName,
                        currentWaliAccount = currentWaliAccount,
                        schoolCityName = schoolProfile.city,
                        sortedFaskesEntries = sortedFaskesEntries,
                        customFaskesInpatients = customFaskesInpatients,
                        totalToday = totalToday,
                        totalSchoolStudents = totalSchoolStudents,
                        upcomingCount = upcomingPlans.size,
                        progressRatio = progressRatio,
                        isEn = isEn,
                        tourRegistry = tourRegistry,
                        onNavigateToProfile = onNavigateToProfile,
                        onAddPlan = {
                            TopOnAdManager.onUserActionClick(context)
                            modalState.showCreateDialog = true
                        },
                        onSelectInpatientRecord = { rec ->
                            TopOnAdManager.onUserActionClick(context)
                            selectedInpatientRecordForDetail = rec
                        },
                        onOpenInpatientPicker = { faskesName, list ->
                            TopOnAdManager.onUserActionClick(context)
                            inpatientPickerForFaskes = faskesName to list
                        },
                        onOpenAbsenSholat = {
                            TopOnAdManager.onUserActionClick(context)
                            modalState.absenSholatInitialTab = 0
                            modalState.absenSholatAutoOpenScanner = false
                            modalState.absenSholatInitialScope = "ALL"
                            modalState.absenSholatInitialStudent = null
                            modalState.showAbsenSholatSheet = true
                        },
                        onOpenCalendar = {
                            TopOnAdManager.onUserActionClick(context)
                            modalState.showSchoolCalendarSheet = true
                        },
                        onOpenHiburan = {
                            TopOnAdManager.onUserActionClick(context)
                            modalState.showHiburanSheet = true
                        }
                    )
                }

                // Super-App Hub Grid (Kategori & Layanan)
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp, vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isEn) "Categories & Services" else "Kategori & Layanan",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isAnakSuperAdmin) {
                                Row(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(WaliPrimary.copy(alpha = 0.12f))
                                        .clickable {
                                            TopOnAdManager.onUserActionClick(context)
                                            showLayoutEditorSheet = true
                                        }
                                        .padding(horizontal = 9.dp, vertical = 5.dp)
                                        .testTag("btn_customize_dashboard_layout"),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Tune,
                                        contentDescription = if (isEn) "Arrange dashboard icons" else "Atur tata letak ikon",
                                        tint = WaliPrimary,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = if (isEn) "Arrange" else "Atur Ikon",
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold,
                                        color = WaliPrimary
                                    )
                                }
                            }
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFFE0F2FE))
                                    .border(1.dp, Color(0xFFBAE6FD), RoundedCornerShape(10.dp))
                                    .clickable {
                                        TopOnAdManager.onUserActionClick(context)
                                        viewModel.startDashboardTour()
                                    }
                                    .padding(horizontal = 9.dp, vertical = 5.dp)
                                    .tourTarget(tourRegistry, TourTargetId.TOUR_REPLAY_BUTTON)
                                    .testTag("btn_dashboard_tour"),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.HelpOutline,
                                    contentDescription = if (isEn) "Interactive Feature Tour" else "Tur Panduan Fitur",
                                    tint = Color(0xFF0284C7),
                                    modifier = Modifier.size(15.dp)
                                )
                                Text(
                                    text = if (isEn) "Tour" else "Tur",
                                    fontSize = 11.5.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF0369A1)
                                )
                            }
                            IconButton(
                                onClick = {
                                    TopOnAdManager.onUserActionClick(context)
                                    showGridTiles = !showGridTiles
                                },
                                modifier = Modifier.size(30.dp)
                            ) {
                                Icon(
                                    imageVector = if (showGridTiles) Icons.AutoMirrored.Filled.ViewList else Icons.Default.GridView,
                                    contentDescription = "Toggle Grid Menu",
                                    tint = WaliPrimary,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
                        }
                    }
                }

                if (showGridTiles) {
                    item {
                        DashboardQuickMenuTilesHost(
                            viewModel = viewModel,
                            modalState = modalState,
                            onNavigateToPlan = onNavigateToPlan,
                            onNavigateToRecords = onNavigateToRecords,
                            onNavigateToStudents = onNavigateToStudents,
                            totalToday = totalToday,
                            inpatientCount = inpatientRecords.size,
                            students = students,
                            shiftMessages = shiftMessages,
                            activeHaidRecords = activeHaidRecords,
                            suciRecords = suciRecords,
                            fastingSessions = fastingSessions,
                            fastingRecords = fastingRecords,
                            mengajiRecords = mengajiRecords,
                            sholatRecords = sholatRecords,
                            visitSessions = visitSessions,
                            visitRecords = visitRecords,
                            unreadParentMessagesCount = unreadParentMessagesCount,
                            myFosterStudentsCount = myFosterStudentsCount,
                            tabunganTotalBalance = tabunganTotals.totalBalance,
                            tabunganHoldersCount = tabunganTotals.holdersCount,
                            konselingFollowUpCount = konselingStats.followUpCount,
                            konselingTotalCount = konselingStats.totalEntries,
                            pelanggaranActiveCount = pelanggaranStats.activeCases,
                            pelanggaranUrgentSlaCount = pelanggaranStats.overdueSlaCount,
                            presensiTodayCount = presensiTodayCount,
                            checklistActiveCount = checklistActiveCount,
                            unreadInfoPentingCount = unreadInfoPentingCount,
                            bibleSavedCount = bibleBookmarks.size + bibleNotes.size,
                            sharedJournalCount = sharedJournalNotes.size,
                            kesepakatanCount = kesepakatanCategories.size,
                            christianWorshipRecords = christianWorshipRecords,
                            hinduWorshipRecords = hinduWorshipRecords,
                            camScanCount = camScanRecords.size,
                            todayMyShiftBadge = todayMyShiftBadge,
                            schoolProfile = schoolProfile,
                            quickMenuRowState = quickMenuRowState,
                            tourRegistry = tourRegistry
                        )
                    }
                    item {
                        DashboardBannerCarousel(
                            config = dashboardBannerConfig,
                            faskesDefaultSubtitle = schoolProfile.getReferralFaskesSummary(),
                            isAnakSuperAdmin = isAnakSuperAdmin,
                            onBannerClick = { banner -> handleBannerItemClick(banner) },
                            onManageBannersClick = {
                                TopOnAdManager.onUserActionClick(context)
                                showBannerEditorSheet = true
                            }
                        )
                    }
                }

                if (inpatientRecords.isNotEmpty()) {
                    item {
                        InpatientStudentsStrip(
                            records = inpatientRecords,
                            onRecordClick = { rec ->
                                TopOnAdManager.onUserActionClick(context)
                                selectedInpatientRecordForDetail = rec
                            },
                            onOpenAllInpatients = {
                                TopOnAdManager.onUserActionClick(context)
                                if (inpatientRecords.size == 1) {
                                    selectedInpatientRecordForDetail = inpatientRecords.first()
                                } else {
                                    inpatientPickerForFaskes = (if (isEn) "All Facilities" else "Semua Faskes") to inpatientRecords
                                }
                            }
                        )
                    }
                }

                if (todayShiftMessages.isNotEmpty()) {
                    item {
                        TodayShiftMessagesStrip(
                            messages = todayShiftMessages,
                            onMessageClick = { msg ->
                                TopOnAdManager.onUserActionClick(context)
                                selectedTodayShiftMessageId = msg.id
                            },
                            onOpenAllMessages = {
                                TopOnAdManager.onUserActionClick(context)
                                modalState.showShiftMessagesSheet = true
                            }
                        )
                    }
                }

                // Strip Agenda Kalender Sekolah & Asrama (Hari Ini s.d. 7 Hari ke Depan)
                if (upcomingCalendarAgenda.isNotEmpty()) {
                    item(key = "upcoming_calendar_agenda_strip") {
                        UpcomingCalendarAgendaStrip(
                            notes = upcomingCalendarAgenda,
                            nowMillis = agendaNowMillis,
                            onOpenCalendar = {
                                TopOnAdManager.onUserActionClick(context)
                                modalState.showSchoolCalendarSheet = true
                            }
                        )
                    }
                }

                // Section Header: Daftar Rencana Berobat ke Faskes
                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 2.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (isEn) "Treatment Plan List" else "Daftar Rencana Berobat",
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = todayDateFormatted,
                                fontSize = 10.5.sp,
                                fontWeight = FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }

                        // Filter Chips: Hari Ini, Mendatang, Semua
                        val warmChipColors = FilterChipDefaults.filterChipColors(
                            containerColor = if (isDarkSurface) MaterialTheme.colorScheme.surface else Color.White,
                            labelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            selectedContainerColor = if (isDarkSurface) Color(0xFF78350F).copy(alpha = 0.65f) else Color(0xFFFEF3C7),
                            selectedLabelColor = if (isDarkSurface) Color(0xFFFDE68A) else Color(0xFF92400E)
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            FilterChip(
                                selected = selectedPlanFilter == "Hari Ini",
                                onClick = {
                                    TopOnAdManager.onUserActionClick(context)
                                    selectedPlanFilter = "Hari Ini"
                                },
                                label = { Text(if (isEn) "Today (${todayPlans.size})" else "Hari Ini (${todayPlans.size})", fontSize = 11.sp) },
                                colors = warmChipColors,
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedPlanFilter == "Hari Ini",
                                    borderColor = if (isDarkSurface) MaterialTheme.colorScheme.outlineVariant else Color(0xFFE2E8F0),
                                    selectedBorderColor = if (isDarkSurface) Color(0xFFF59E0B) else Color(0xFFFCD34D)
                                ),
                                modifier = Modifier
                                    .height(28.dp)
                                    .testTag("chip_filter_today_plans")
                            )
                            FilterChip(
                                selected = selectedPlanFilter == "Mendatang",
                                onClick = {
                                    TopOnAdManager.onUserActionClick(context)
                                    selectedPlanFilter = "Mendatang"
                                },
                                label = { Text(if (isEn) "Upcoming (${upcomingPlans.size})" else "Mendatang (${upcomingPlans.size})", fontSize = 11.sp) },
                                colors = warmChipColors,
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedPlanFilter == "Mendatang",
                                    borderColor = if (isDarkSurface) MaterialTheme.colorScheme.outlineVariant else Color(0xFFE2E8F0),
                                    selectedBorderColor = if (isDarkSurface) Color(0xFFF59E0B) else Color(0xFFFCD34D)
                                ),
                                modifier = Modifier
                                    .height(28.dp)
                                    .testTag("chip_filter_upcoming_plans")
                            )
                            FilterChip(
                                selected = selectedPlanFilter == "Semua",
                                onClick = {
                                    TopOnAdManager.onUserActionClick(context)
                                    selectedPlanFilter = "Semua"
                                },
                                label = { Text(if (isEn) "All (${activePlans.size})" else "Semua (${activePlans.size})", fontSize = 11.sp) },
                                colors = warmChipColors,
                                border = FilterChipDefaults.filterChipBorder(
                                    enabled = true,
                                    selected = selectedPlanFilter == "Semua",
                                    borderColor = if (isDarkSurface) MaterialTheme.colorScheme.outlineVariant else Color(0xFFE2E8F0),
                                    selectedBorderColor = if (isDarkSurface) Color(0xFFF59E0B) else Color(0xFFFCD34D)
                                ),
                                modifier = Modifier
                                    .height(28.dp)
                                    .testTag("chip_filter_all_plans")
                            )
                        }
                    }
                }

                val displayedPlans = when (selectedPlanFilter) {
                    "Hari Ini" -> todayPlans
                    "Mendatang" -> upcomingPlans
                    else -> activePlans
                }

                if (displayedPlans.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(
                                1.dp,
                                if (isDarkSurface) MaterialTheme.colorScheme.outlineVariant else Color(0xFFFDE68A).copy(alpha = 0.75f)
                            ),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(20.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = if (isEn) {
                                        when (selectedPlanFilter) {
                                            "Hari Ini" -> if (upcomingPlans.isNotEmpty()) {
                                                "No students scheduled for treatment today. There are ${upcomingPlans.size} plans under 'Upcoming'."
                                            } else {
                                                "No students scheduled for treatment today."
                                            }
                                            "Mendatang" -> "No upcoming treatment plans yet."
                                            else -> "No active treatment plans yet."
                                        }
                                    } else {
                                        when (selectedPlanFilter) {
                                            "Hari Ini" -> if (upcomingPlans.isNotEmpty()) {
                                                "Alhamdulillah, tidak ada anak yang dijadwalkan berobat hari ini. Terdapat ${upcomingPlans.size} rencana di jadwal 'Mendatang'."
                                            } else {
                                                "Alhamdulillah, tidak ada anak yang dijadwalkan berobat hari ini."
                                            }
                                            "Mendatang" -> "Belum ada rencana berobat untuk tanggal mendatang."
                                            else -> "Alhamdulillah, belum ada rencana berobat aktif."
                                        }
                                    },
                                    fontSize = 12.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                } else {
                    itemsIndexed(displayedPlans, key = { _, record -> record.id }) { index, record ->
                        CompactPlanCardItem(
                            record = record,
                            number = index + 1,
                            onClick = {
                                TopOnAdManager.onUserActionClick(context)
                                selectedPlanForDetail = record
                            }
                        )
                    }
                }
            }
        }
    }

        // Fallback inline overlay bila DashboardScreen dipanggil langsung tanpa MainActivity wrapper
        if (renderInlineCategoryHub) {
            DashboardInlineCategoryHubHost(
                viewModel = viewModel,
                modalState = modalState,
                waliName = waliName,
                currentUsername = currentUsername,
                currentUserRole = currentUserRole,
                isAdminUser = isAdminUser,
                isAnakSuperAdmin = isAnakSuperAdmin,
                isAnakAdminSekolah = isAnakAdminSekolah,
                canManageSchedule = canManageSchedule,
                canPinScheduleTasks = canPinScheduleTasks,
                isAnakAdminPenyematan = isAnakAdminPenyematan,
                schoolProfile = schoolProfile,
                activePlans = activePlans,
                inpatientCount = inpatientRecords.size,
                students = students,
                myFosterStudents = myFosterStudents,
                myFosterStudentsCount = myFosterStudentsCount,
                myWaliGalleryPostsCount = myWaliGalleryPostsCount,
                shiftHandoverDraftCount = shiftHandoverDraftCount,
                onNavigateToPlan = onNavigateToPlan,
                onNavigateToRecords = onNavigateToRecords,
                isGeneratingKonselingPdf = isGeneratingKonselingPdf,
                onSetGeneratingKonselingPdf = { isGeneratingKonselingPdf = it },
                onSetReadyTabunganSummaryPdf = { readyTabunganSummaryPdf = it },
                onSetReadyKonselingSummaryPdf = { readyKonselingSummaryPdf = it },
                onSetReadyJadwalPdf = { readyJadwalPdf = it }
            )
        }

        DashboardTourOverlay(
            visible = showDashboardTour && modalState.activeCategoryHub == null,
            steps = tourSteps,
            currentStepIndex = tourStepIndex,
            registry = tourRegistry,
            isEn = isEn,
            onPrev = {
                if (tourStepIndex > 0) tourStepIndex--
            },
            onNext = {
                if (tourStepIndex < tourSteps.lastIndex) {
                    tourStepIndex++
                } else {
                    viewModel.dismissDashboardTour(markCompleted = true)
                }
            },
            onSkip = {
                viewModel.dismissDashboardTour(markCompleted = true)
            }
        )
    }

    DashboardMedicalAndShiftModalsHost(
        viewModel = viewModel,
        modalState = modalState,
        schoolProfile = schoolProfile,
        students = students,
        allRecords = allRecords,
        waliName = waliName,
        currentUsername = currentUsername,
        selectedTodayShiftMessage = selectedTodayShiftMessage,
        onClearSelectedTodayShiftMessage = { selectedTodayShiftMessageId = null },
        recordPlanToEdit = recordPlanToEdit,
        onSetRecordPlanToEdit = { recordPlanToEdit = it },
        selectedPlanForDetail = selectedPlanForDetail,
        onSetSelectedPlanForDetail = { selectedPlanForDetail = it },
        recordToRefer = recordToRefer,
        onSetRecordToRefer = { recordToRefer = it },
        recordToDiagnose = recordToDiagnose,
        onSetRecordToDiagnose = { recordToDiagnose = it },
        recordTreatmentToEdit = recordTreatmentToEdit,
        onSetRecordTreatmentToEdit = { recordTreatmentToEdit = it },
        inpatientPickerForFaskes = inpatientPickerForFaskes,
        onSetInpatientPickerForFaskes = { inpatientPickerForFaskes = it },
        selectedInpatientRecordForDetail = selectedInpatientRecordForDetail,
        onSetSelectedInpatientRecordForDetail = { selectedInpatientRecordForDetail = it },
        recordToShare = recordToShare,
        onSetRecordToShare = { recordToShare = it },
        studentForPdfPrint = studentForPdfPrint,
        onSetStudentForPdfPrint = { studentForPdfPrint = it }
    )

    DashboardHaidPuasaMengajiModalsHost(
        viewModel = viewModel,
        modalState = modalState,
        schoolProfile = schoolProfile,
        students = students,
        waliName = waliName,
        currentUsername = currentUsername
    )

    DashboardVisitAndParentModalsHost(
        viewModel = viewModel,
        modalState = modalState,
        waliName = waliName,
        currentUsername = currentUsername,
        isAdminUser = isAdminUser,
        currentUserRole = currentUserRole,
        isAnakSuperAdmin = isAnakSuperAdmin,
        isAnakAdminSekolah = isAnakAdminSekolah,
        schoolProfile = schoolProfile,
        students = students,
        myFosterStudents = myFosterStudents,
        allRecords = allRecords,
        mengajiRecords = mengajiRecords,
        christianWorshipRecords = christianWorshipRecords,
        hinduWorshipRecords = hinduWorshipRecords,
        fastingRecords = fastingRecords,
        sholatRecords = sholatRecords,
        activeHaidRecords = activeHaidRecords,
        suciRecords = suciRecords,
        pelanggaranRecords = pelanggaranRecords,
        pelanggaranLogs = pelanggaranLogs,
        showLayoutEditorSheet = showLayoutEditorSheet,
        onDismissLayoutEditor = { showLayoutEditorSheet = false },
        showBannerEditorSheet = showBannerEditorSheet,
        onDismissBannerEditor = { showBannerEditorSheet = false }
    )

    DashboardTabunganModalsHost(
        viewModel = viewModel,
        modalState = modalState,
        waliName = waliName,
        isAnakSuperAdmin = isAnakSuperAdmin,
        schoolProfile = schoolProfile,
        students = students,
        myFosterStudents = myFosterStudents,
        readyTabunganSummaryPdf = readyTabunganSummaryPdf,
        onClearReadyTabunganSummaryPdf = { readyTabunganSummaryPdf = null }
    )

    DashboardKonselingAndSholatModalsHost(
        viewModel = viewModel,
        modalState = modalState,
        waliName = waliName,
        currentUsername = currentUsername,
        schoolProfile = schoolProfile,
        students = students,
        myFosterStudents = myFosterStudents,
        konselingRecords = konselingRecords,
        konselingLogs = konselingLogs,
        sholatRecords = sholatRecords,
        activeHaidRecords = activeHaidRecords,
        suciRecords = suciRecords,
        readyKonselingSummaryPdf = readyKonselingSummaryPdf,
        onClearReadyKonselingSummaryPdf = { readyKonselingSummaryPdf = null }
    )

    DashboardPelanggaranModalsHost(
        viewModel = viewModel,
        modalState = modalState,
        waliName = waliName,
        currentUsername = currentUsername,
        currentUserRole = currentUserRole,
        isAdminUser = isAdminUser,
        isAnakAdminSekolah = isAnakAdminSekolah,
        schoolProfile = schoolProfile,
        students = students,
        allRecords = allRecords,
        mengajiRecords = mengajiRecords,
        christianWorshipRecords = christianWorshipRecords,
        hinduWorshipRecords = hinduWorshipRecords,
        fastingRecords = fastingRecords,
        sholatRecords = sholatRecords,
        haidRecords = activeHaidRecords + suciRecords,
        pelanggaranRecords = pelanggaranRecords,
        pelanggaranLogs = pelanggaranLogs
    )

    DashboardPresensiModalsHost(
        viewModel = viewModel,
        modalState = modalState,
        waliName = waliName,
        isAdminUser = isAdminUser,
        isAnakAdminSekolah = isAnakAdminSekolah,
        isAnakSuperAdmin = isAnakSuperAdmin,
        schoolProfile = schoolProfile,
        students = students,
        allRecords = allRecords,
        haidRecords = activeHaidRecords + suciRecords,
        activityCategories = activityCategories,
        activityAttendanceRecords = activityAttendanceRecords
    )

    DashboardChecklistModalsHost(
        viewModel = viewModel,
        modalState = modalState,
        waliName = waliName,
        isAdminUser = isAdminUser,
        isAnakAdminSekolah = isAnakAdminSekolah,
        isAnakSuperAdmin = isAnakSuperAdmin,
        schoolProfile = schoolProfile,
        students = students,
        checklistSessions = checklistSessions,
        checklistRecords = checklistRecords
    )

    DashboardHomeVisitModalsHost(
        viewModel = viewModel,
        modalState = modalState,
        waliName = waliName,
        currentUsername = currentUsername,
        isAdminUser = isAdminUser,
        isAnakAdminSekolah = isAnakAdminSekolah,
        isAnakSuperAdmin = isAnakSuperAdmin,
        schoolProfile = schoolProfile,
        students = students,
        homeVisitSessions = homeVisitSessions,
        homeVisitReports = homeVisitReports
    )

    DashboardJadwalAndInfoModalsHost(
        viewModel = viewModel,
        modalState = modalState,
        waliName = waliName,
        currentUsername = currentUsername,
        schoolProfile = schoolProfile,
        waliAccounts = waliAccounts,
        schoolShiftCodes = schoolShiftCodes,
        schoolScheduleEntries = schoolScheduleEntries,
        shiftHandovers = shiftHandovers,
        students = students,
        allRecords = allRecords,
        fastingRecords = fastingRecords,
        shiftMessages = shiftMessages,
        canManageSchedule = canManageSchedule,
        canPinScheduleTasks = canPinScheduleTasks,
        isAnakSuperAdmin = isAnakSuperAdmin,
        infoPentingPosts = infoPentingPosts,
        infoPentingReactions = infoPentingReactions,
        infoPentingComments = infoPentingComments,
        isPublishingInfoPenting = isPublishingInfoPenting,
        readyJadwalPdf = readyJadwalPdf,
        onClearReadyJadwalPdf = { readyJadwalPdf = null }
    )

    DashboardChristianModalsHost(
        viewModel = viewModel,
        modalState = modalState,
        currentUsername = currentUsername,
        waliName = waliName,
        isAdminUser = isAdminUser,
        schoolProfile = schoolProfile,
        students = students,
        christianWorshipRecords = christianWorshipRecords,
        isSavingChristianWorship = isSavingChristianWorship
    )

    DashboardHinduModalsHost(
        viewModel = viewModel,
        modalState = modalState,
        currentUsername = currentUsername,
        waliName = waliName,
        isAdminUser = isAdminUser,
        schoolProfile = schoolProfile,
        students = students,
        hinduWorshipRecords = hinduWorshipRecords,
        isSavingHinduWorship = isSavingHinduWorship
    )

    if (renderInlineBibleSheet) {
        DashboardBibleModalsHost(
            viewModel = viewModel,
            modalState = modalState,
            isEn = isEn,
            useDialogWindow = true
        )
        DashboardHinduScriptureModalsHost(
            viewModel = viewModel,
            modalState = modalState,
            isEn = isEn,
            useDialogWindow = true
        )
    }

    if (renderInlineQuranSheet) {
        DashboardQuranModalsHost(
            modalState = modalState,
            isEn = isEn
        )
    }

    if (renderInlineAlatModals) {
        DashboardAlatModalsHost(
            viewModel = viewModel,
            modalState = modalState,
            waliName = waliName,
            isEn = isEn
        )
    }

    DashboardJournalAndCalendarModalsHost(
        viewModel = viewModel,
        modalState = modalState,
        schoolProfile = schoolProfile,
        waliName = waliName,
        currentUsername = currentUsername,
        isAdminUser = isAdminUser,
        isAnakSuperAdmin = isAnakSuperAdmin,
        isAnakAdminSekolah = isAnakAdminSekolah
    )
}

@Composable
private fun DashboardQuickMenuTilesHost(
    viewModel: HealthViewModel,
    modalState: DashboardModalState,
    onNavigateToPlan: () -> Unit,
    onNavigateToRecords: () -> Unit,
    onNavigateToStudents: () -> Unit,
    totalToday: Int,
    inpatientCount: Int,
    students: List<ChildStudent>,
    shiftMessages: List<ShiftMessage>,
    activeHaidRecords: List<com.example.data.model.HaidRecord>,
    suciRecords: List<com.example.data.model.HaidRecord>,
    fastingSessions: List<com.example.data.model.FastingSession>,
    fastingRecords: List<com.example.data.model.FastingRecord>,
    mengajiRecords: List<com.example.data.model.MengajiRecord>,
    sholatRecords: List<com.example.data.model.SholatRecord>,
    visitSessions: List<com.example.data.model.VisitSession>,
    visitRecords: List<com.example.data.model.VisitRecord>,
    unreadParentMessagesCount: Int,
    myFosterStudentsCount: Int,
    tabunganTotalBalance: Long,
    tabunganHoldersCount: Int,
    konselingFollowUpCount: Int,
    konselingTotalCount: Int,
    pelanggaranActiveCount: Int,
    pelanggaranUrgentSlaCount: Int,
    presensiTodayCount: Int,
    checklistActiveCount: Int = 0,
    unreadInfoPentingCount: Int,
    bibleSavedCount: Int,
    sharedJournalCount: Int,
    kesepakatanCount: Int,
    christianWorshipRecords: List<ChristianWorshipRecord>,
    hinduWorshipRecords: List<HinduWorshipRecord>,
    camScanCount: Int,
    todayMyShiftBadge: String?,
    schoolProfile: com.example.data.model.SchoolProfile,
    quickMenuRowState: androidx.compose.foundation.lazy.LazyListState,
    tourRegistry: TourCoordinateRegistry
) {
    val context = LocalContext.current
    val dashboardIconOrder by viewModel.dashboardIconOrder.collectAsStateWithLifecycle()
    QuickMenuTiles(
        onOpenCategoryHub = { category ->
            TopOnAdManager.onUserActionClick(context)
            modalState.activeCategoryHub = category
        },
        onNavigateToPlan = onNavigateToPlan,
        onNavigateToDirectTreatment = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showDirectTreatmentDialog = true
        },
        onNavigateToRecords = onNavigateToRecords,
        onNavigateToStudents = onNavigateToStudents,
        onShowPuskesmasInfo = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showPuskesmasInfoSheet = true
        },
        onOpenShiftMessages = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showShiftMessagesSheet = true
        },
        onOpenCreateShiftMessage = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showCreateShiftMessageDialog = true
        },
        onOpenShiftHistory = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showShiftHistorySheet = true
        },
        onOpenInputHaid = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showInputHaidDialog = true
        },
        onOpenDaftarHaid = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showDaftarHaidSheet = true
        },
        onOpenDaftarSuci = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showDaftarSuciSheet = true
        },
        onOpenFiqihHaid = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showFiqihHaidDialog = true
        },
        onOpenInputPuasa = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showInputPuasaDialog = true
        },
        onOpenDaftarPuasa = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showDaftarPuasaSheet = true
        },
        onOpenChecklistPuasa = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showChecklistPuasaSheet = true
        },
        onOpenRankingPuasa = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showRankingPuasaSheet = true
        },
        onOpenInputMengaji = {
            TopOnAdManager.onUserActionClick(context)
            modalState.mengajiTargetStudent = null
            modalState.mengajiRecordToEdit = null
            modalState.showInputMengajiDialog = true
        },
        onOpenPilihAnakAsuh = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showPilihAnakAsuhSheet = true
        },
        onOpenInfoPenting = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showInfoPentingSheet = true
        },
        onOpenAbsenSholat = {
            TopOnAdManager.onUserActionClick(context)
            modalState.activeCategoryHub = DashboardCategoryHub.SHOLAT
        },
        onOpenBible = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showBibleSheet = true
        },
        onOpenSharedJournal = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showSharedJournalSheet = true
        },
        onOpenKesepakatanBersama = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showKesepakatanBersamaSheet = true
        },
        onOpenHiburan = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showHiburanSheet = true
        },
        todayPlansCount = totalToday,
        inpatientCount = inpatientCount,
        studentsCount = students.size,
        activeShiftMessagesCount = shiftMessages.count { !it.isCompleted && DateUtils.isToday(it.followUpDate) },
        urgentShiftMessagesCount = shiftMessages.count { it.priority == "URGENT" && !it.isCompleted && DateUtils.isToday(it.followUpDate) },
        pastShiftMessagesCount = shiftMessages.count { DateUtils.isBeforeToday(it.followUpDate) },
        uncompletedPastShiftCount = shiftMessages.count { !it.isCompleted && DateUtils.isBeforeToday(it.followUpDate) },
        activeHaidCount = activeHaidRecords.size,
        suciCount = suciRecords.size,
        istihadhahCount = activeHaidRecords.count { it.isIstihadhahWarning },
        fastingSessionsCount = fastingSessions.size,
        todayFastingCount = run {
            val latestSession = fastingSessions.firstOrNull { it.isActive } ?: fastingSessions.firstOrNull()
            if (latestSession == null) 0 else fastingRecords.count { it.sessionId == latestSession.id }
        },
        mengajiTodayCount = mengajiRecords.count { DateUtils.isToday(it.sessionDate) },
        mengajiTotalCount = mengajiRecords.size,
        sholatTodayCount = run {
            val todayKey = SholatHelper.todayDateKey()
            val activeWaktu = SholatHelper.detectActiveWaktu()
            sholatRecords.count { it.dateKey == todayKey && it.waktu == activeWaktu.code }
        },
        activeSholatWaktuLabel = SholatHelper.detectActiveWaktu().shortCode,
        visitSessionsCount = visitSessions.size,
        todayVisitsCount = visitRecords.count { DateUtils.isToday(it.visitDate) },
        unreadParentMessagesCount = unreadParentMessagesCount,
        myFosterStudentsCount = myFosterStudentsCount,
        tabunganTotalBalance = tabunganTotalBalance,
        tabunganHoldersCount = tabunganHoldersCount,
        konselingFollowUpCount = konselingFollowUpCount,
        konselingTotalCount = konselingTotalCount,
        pelanggaranActiveCount = pelanggaranActiveCount,
        pelanggaranUrgentSlaCount = pelanggaranUrgentSlaCount,
        presensiTodayCount = presensiTodayCount,
        checklistActiveCount = checklistActiveCount,
        unreadInfoPentingCount = unreadInfoPentingCount,
        bibleSavedCount = bibleSavedCount,
        sharedJournalCount = sharedJournalCount,
        kesepakatanCount = kesepakatanCount,
        christianStudentsCount = students.count { StudentReligionHelper.isChristian(it) },
        christianWorshipTodayCount = run {
            val todayKey = ChristianWorshipHelper.todayDateKey()
            christianWorshipRecords.count { !it.isDeleted && (it.dateKey == todayKey || DateUtils.isToday(it.activityDate)) }
        },
        hinduStudentsCount = students.count { StudentReligionHelper.isHindu(it) },
        hinduWorshipTodayCount = run {
            val todayKey = HinduWorshipHelper.todayDateKey()
            hinduWorshipRecords.count { !it.isDeleted && (it.dateKey == todayKey || DateUtils.isToday(it.activityDate)) }
        },
        camScanCount = camScanCount,
        todayMyShiftBadge = todayMyShiftBadge,
        schoolShortName = schoolProfile.schoolName.ifBlank { schoolProfile.shortName },
        faskesBannerSubtitle = schoolProfile.getReferralFaskesSummary(),
        iconOrder = dashboardIconOrder,
        showPuskesmasCard = false,
        lazyRowState = quickMenuRowState,
        tourRegistry = tourRegistry
    )
}

@Composable
private fun DashboardInlineCategoryHubHost(
    viewModel: HealthViewModel,
    modalState: DashboardModalState,
    waliName: String,
    currentUsername: String?,
    currentUserRole: UserRole,
    isAdminUser: Boolean,
    isAnakSuperAdmin: Boolean,
    isAnakAdminSekolah: Boolean,
    canManageSchedule: Boolean,
    canPinScheduleTasks: Boolean,
    isAnakAdminPenyematan: Boolean,
    schoolProfile: com.example.data.model.SchoolProfile,
    activePlans: List<MedicalRecord>,
    inpatientCount: Int,
    students: List<ChildStudent>,
    myFosterStudents: List<ChildStudent>,
    myFosterStudentsCount: Int,
    myWaliGalleryPostsCount: Int,
    shiftHandoverDraftCount: Int,
    onNavigateToPlan: () -> Unit,
    onNavigateToRecords: () -> Unit,
    isGeneratingKonselingPdf: Boolean,
    onSetGeneratingKonselingPdf: (Boolean) -> Unit,
    onSetReadyTabunganSummaryPdf: (File?) -> Unit,
    onSetReadyKonselingSummaryPdf: (File?) -> Unit,
    onSetReadyJadwalPdf: (File?) -> Unit
) {
    val context = LocalContext.current
    val isEn = LocalAppStrings.current.isEnglish
    val coroutineScope = rememberCoroutineScope()
    val waliAccounts by viewModel.waliAccounts.collectAsStateWithLifecycle()
    val shiftMessages by viewModel.shiftMessages.collectAsStateWithLifecycle()
    val activeHaidRecords by viewModel.activeHaidRecords.collectAsStateWithLifecycle()
    val suciRecords by viewModel.suciRecords.collectAsStateWithLifecycle()
    val fastingSessions by viewModel.fastingSessions.collectAsStateWithLifecycle()
    val fastingRecords by viewModel.fastingRecords.collectAsStateWithLifecycle()
    val mengajiRecords by viewModel.mengajiRecords.collectAsStateWithLifecycle()
    val sholatRecords by viewModel.sholatRecords.collectAsStateWithLifecycle()
    val christianWorshipRecords by viewModel.christianWorshipRecords.collectAsStateWithLifecycle()
    val hinduWorshipRecords by viewModel.hinduWorshipRecords.collectAsStateWithLifecycle()
    val visitSessions by viewModel.waliVisibleVisitSessions.collectAsStateWithLifecycle()
    val visitRecords by viewModel.visitRecords.collectAsStateWithLifecycle()
    val visitSessionSwaps by viewModel.visitSessionSwaps.collectAsStateWithLifecycle()
    val parentAccessLinks by viewModel.parentAccessLinks.collectAsStateWithLifecycle()
    val parentMessages by viewModel.parentMessages.collectAsStateWithLifecycle()
    val parentExpectations by viewModel.parentExpectations.collectAsStateWithLifecycle()
    val incomingTandemBundles by viewModel.incomingTandemRequestBundles.collectAsStateWithLifecycle()
    val tabunganTransactions by viewModel.tabunganTransactions.collectAsStateWithLifecycle()
    val tabunganLogs by viewModel.tabunganLogs.collectAsStateWithLifecycle()
    val tabunganGuestStudents by viewModel.tabunganGuestStudents.collectAsStateWithLifecycle()
    val konselingRecords by viewModel.konselingRecords.collectAsStateWithLifecycle()
    val konselingLogs by viewModel.konselingLogs.collectAsStateWithLifecycle()
    val pelanggaranRecords by viewModel.pelanggaranRecords.collectAsStateWithLifecycle()
    val activePelanggaranRuleSpecs by viewModel.activePelanggaranRuleSpecs.collectAsStateWithLifecycle()
    val activityCategories by viewModel.activityCategories.collectAsStateWithLifecycle()
    val activityAttendanceRecords by viewModel.activityAttendanceRecords.collectAsStateWithLifecycle()
    val checklistSessions by viewModel.checklistSessions.collectAsStateWithLifecycle()
    val checklistRecords by viewModel.checklistRecords.collectAsStateWithLifecycle()
    val homeVisitSessions by viewModel.homeVisitSessions.collectAsStateWithLifecycle()
    val homeVisitReports by viewModel.homeVisitReports.collectAsStateWithLifecycle()
    val camScanRecords by viewModel.camScanRecords.collectAsStateWithLifecycle()
    val schoolShiftCodes by viewModel.schoolShiftCodes.collectAsStateWithLifecycle()
    val schoolScheduleEntries by viewModel.schoolScheduleEntries.collectAsStateWithLifecycle()
    val myFosterStudentIds = remember(myFosterStudents) { myFosterStudents.map { it.id }.toSet() }
    val myFosterParentMessages = remember(parentMessages, myFosterStudentIds) {
        parentMessages.filter { it.studentId in myFosterStudentIds }
    }
    val myFosterParentExpectations = remember(parentExpectations, myFosterStudentIds, isAdminUser) {
        if (isAdminUser && myFosterStudentIds.isEmpty()) parentExpectations
        else parentExpectations.filter { it.studentId in myFosterStudentIds }
    }

    CategoryHubOverlay(
        category = modalState.activeCategoryHub,
        schoolProfile = schoolProfile,
        activePlans = activePlans,
        inpatientCount = inpatientCount,
        fastingSessions = fastingSessions,
        fastingRecords = fastingRecords,
        activeHaidRecords = activeHaidRecords,
        suciRecords = suciRecords,
        shiftMessages = shiftMessages,
        mengajiRecords = mengajiRecords,
        students = students,
        visitSessions = visitSessions,
        visitRecords = visitRecords,
        visitSessionSwaps = visitSessionSwaps,
        parentAccessLinks = parentAccessLinks,
        parentMessages = myFosterParentMessages,
        parentExpectations = myFosterParentExpectations,
        myFosterStudentsCount = myFosterStudentsCount,
        isAdmin = isAdminUser,
        onDismiss = { modalState.activeCategoryHub = null },
        onNavigateToPlan = {
            modalState.activeCategoryHub = null
            onNavigateToPlan()
        },
        onNavigateToRecords = {
            modalState.activeCategoryHub = null
            onNavigateToRecords()
        },
        onOpenCreatePlan = { modalState.showCreateDialog = true },
        onOpenDirectTreatment = { modalState.showDirectTreatmentDialog = true },
        onOpenFaskesInfo = { modalState.showPuskesmasInfoSheet = true },
        onOpenInputPuasa = { modalState.showInputPuasaDialog = true },
        onOpenDaftarPuasa = { modalState.showDaftarPuasaSheet = true },
        onOpenChecklistPuasa = { modalState.showChecklistPuasaSheet = true },
        onOpenRankingPuasa = { modalState.showRankingPuasaSheet = true },
        onOpenCreatePuasaSession = { modalState.showCreatePuasaSessionDialog = true },
        onOpenInputHaid = { modalState.showInputHaidDialog = true },
        onOpenDaftarHaid = { modalState.showDaftarHaidSheet = true },
        onOpenDaftarSuci = { modalState.showDaftarSuciSheet = true },
        onOpenFiqihHaid = { modalState.showFiqihHaidDialog = true },
        onOpenShiftMessages = { modalState.showShiftMessagesSheet = true },
        onOpenCreateShiftMessage = { modalState.showCreateShiftMessageDialog = true },
        onOpenShiftHistory = { modalState.showShiftHistorySheet = true },
        onOpenInputMengaji = {
            modalState.mengajiTargetStudent = null
            modalState.mengajiRecordToEdit = null
            modalState.showInputMengajiDialog = true
        },
        onOpenRiwayatMengaji = {
            modalState.riwayatMengajiInitialTab = 0
            modalState.showRiwayatMengajiSheet = true
        },
        onOpenKartuMengaji = {
            modalState.mengajiTargetStudent = null
            modalState.showKartuMengajiSheet = true
        },
        onOpenRekapMengaji = {
            modalState.riwayatMengajiInitialTab = 1
            modalState.showRiwayatMengajiSheet = true
        },
        onOpenQuranFromMengaji = {
            modalState.showQuranSheet = true
        },
        onOpenJadwalKunjungan = { modalState.showJadwalKunjunganSheet = true },
        onOpenDaftarHadirKunjungan = { tabIdx ->
            modalState.daftarHadirKunjunganInitialTab = tabIdx
            modalState.showDaftarHadirKunjunganSheet = true
        },
        onOpenLaporanKunjungan = { modalState.showLaporanKunjunganSheet = true },
        onOpenSiswaPerKecamatan = { modalState.showSiswaPerKecamatanSheet = true },
        onOpenEdaranOrangTua = { modalState.showEdaranOrangTuaSheet = true },
        onOpenCreateVisitSession = {
            modalState.visitSessionToEdit = null
            modalState.showCreateVisitSessionDialog = true
        },
        onOpenPilihAnakAsuh = { modalState.showPilihAnakAsuhSheet = true },
        incomingTandemRequestCount = incomingTandemBundles.size,
        onOpenKartuAksesOrtu = { modalState.showKartuAksesOrtuSheet = true },
        onOpenPilihanAksesOrtu = { modalState.showPilihanAksesOrtuSheet = true },
        onOpenPesanOrtu = {
            modalState.selectedParentChatStudent = null
            modalState.showPesanOrtuSheet = true
        },
        onOpenHarapanOrtu = { modalState.showHarapanOrtuSheet = true },
        waliGalleryPostsCount = myWaliGalleryPostsCount,
        onOpenWaliGallery = { modalState.showWaliGallerySheet = true },
        tabunganTransactions = tabunganTransactions,
        tabunganLogs = tabunganLogs,
        claimedFosterStudents = myFosterStudents,
        tabunganGuestStudents = tabunganGuestStudents,
        isAnakSuperAdmin = isAnakSuperAdmin,
        onOpenInputTabungan = { defaultType, targetStudent ->
            modalState.tabunganTxToEdit = null
            modalState.inputTabunganDefaultType = defaultType
            modalState.inputTabunganTargetStudent = targetStudent
            modalState.showInputTabunganDialog = true
        },
        onOpenTabunganStudentList = { modalState.showTabunganStudentListSheet = true },
        onOpenTabunganStudentDetail = { student -> modalState.tabunganStudentForDetail = student },
        onOpenTabunganHistory = {
            modalState.tabunganHistoryInitialTab = 0
            modalState.showTabunganHistoryLogsSheet = true
        },
        onOpenTabunganPdfSummary = {
            val summaryStudents = TabunganHelper.buildSummaryStudents(
                myFosterStudents = myFosterStudents,
                allStudents = students,
                transactions = tabunganTransactions,
                guestStudents = tabunganGuestStudents
            )
            val pdf = PdfReportGenerator.generateTabunganSummaryPdf(
                context = context,
                students = summaryStudents,
                transactions = tabunganTransactions,
                waliName = waliName,
                schoolProfile = schoolProfile
            )
            if (pdf != null) {
                onSetReadyTabunganSummaryPdf(pdf)
            } else {
                Toast.makeText(
                    context,
                    if (isEn) "Failed to generate savings recap PDF." else "Gagal membuat PDF rekap tabungan.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        },
        onOpenAddTabunganGuestStudent = { modalState.showAddTabunganGuestStudentSheet = true },
        onRequestRemoveTabunganGuestStudent = { student ->
            modalState.tabunganGuestStudentToRemove = student
        },
        konselingRecords = konselingRecords,
        konselingLogs = konselingLogs,
        onOpenInputKonseling = { defaultEntryType, targetStudent ->
            modalState.konselingRecordToEdit = null
            modalState.inputKonselingDefaultEntryType = defaultEntryType
            modalState.inputKonselingTargetStudent = targetStudent
            modalState.showInputKonselingDialog = true
        },
        onOpenKonselingFollowUp = { modalState.showKonselingFollowUpSheet = true },
        onOpenKonselingStudentDetail = { student -> modalState.konselingStudentForDetail = student },
        onOpenKonselingHistory = { initialTab ->
            modalState.konselingHistoryInitialTab = initialTab
            modalState.showKonselingHistoryLogsSheet = true
        },
        onOpenKonselingGuide = { modalState.showKonselingGuideDialog = true },
        onOpenKonselingPdfSummary = {
            if (!isGeneratingKonselingPdf) {
                onSetGeneratingKonselingPdf(true)
                Toast.makeText(
                    context,
                    if (isEn) "Preparing counseling PDF with photos..." else "Menyiapkan PDF konseling beserta foto...",
                    Toast.LENGTH_SHORT
                ).show()
                coroutineScope.launch {
                    val pdf = PdfReportGenerator.generateKonselingSummaryPdfWithPhotos(
                        context = context,
                        students = myFosterStudents,
                        records = konselingRecords,
                        waliName = waliName,
                        schoolProfile = schoolProfile
                    )
                    onSetGeneratingKonselingPdf(false)
                    if (pdf != null) {
                        onSetReadyKonselingSummaryPdf(pdf)
                    } else {
                        Toast.makeText(
                            context,
                            if (isEn) "Failed to generate confidential counseling PDF." else "Gagal membuat PDF rekap konseling rahasia.",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        },
        jadwalMonthKey = modalState.jadwalSelectedMonthKey,
        jadwalSelectedDay = modalState.jadwalSelectedDay,
        shiftCodes = schoolShiftCodes,
        scheduleEntries = schoolScheduleEntries,
        canManageSchedule = canManageSchedule,
        isAnakAdminSekolah = isAnakAdminSekolah,
        canPinScheduleTasks = canPinScheduleTasks,
        isAnakAdminPenyematan = isAnakAdminPenyematan,
        scheduleWaliAccounts = waliAccounts,
        currentUsername = currentUsername,
        currentWaliName = waliName,
        onChangeJadwalMonth = { newMonth ->
            modalState.jadwalSelectedMonthKey = newMonth
            val maxD = WaliScheduleHelper.daysInMonth(newMonth)
            if (modalState.jadwalSelectedDay > maxD) {
                modalState.jadwalSelectedDay = maxD
            }
        },
        onChangeJadwalDay = { newDay ->
            modalState.jadwalSelectedDay = newDay
        },
        onOpenJadwalMatriks = { modalState.showJadwalMatriksSheet = true },
        onOpenJadwalPersonal = { entry ->
            modalState.jadwalPersonalTargetEntry = entry
            modalState.showJadwalPersonalSheet = true
        },
        onOpenPetugasJamIni = { modalState.showPetugasJamIniDialog = true },
        onOpenRekapIzinJadwal = { modalState.showRekapIzinJadwalSheet = true },
        onOpenKodeSopJadwal = { modalState.showDaftarKodeSopSheet = true },
        onOpenPinTugasJadwal = { modalState.showPenyematanTugasSheet = true },
        onOpenManageShiftCodes = {
            if (canManageSchedule) {
                modalState.showManageShiftCodesDialog = true
            } else {
                Toast.makeText(
                    context,
                    if (isEn) "Only school admin can edit shift codes." else "Hanya admin sekolah yang dapat mengatur daftar kode shift.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        },
        onOpenImportJadwalMatriks = {
            if (canManageSchedule) {
                modalState.importJadwalInitialTab = 0
                modalState.showImportJadwalMatriksDialog = true
            } else {
                Toast.makeText(
                    context,
                    if (isEn) "Only school admin can manage the roster." else "Hanya admin sekolah yang dapat mengatur jadwal.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        },
        onOpenUploadJadwalCsv = {
            if (canManageSchedule) {
                modalState.importJadwalInitialTab = 2
                modalState.showImportJadwalMatriksDialog = true
            } else {
                Toast.makeText(
                    context,
                    if (isEn) "Only school admin can manage the roster." else "Hanya admin sekolah yang dapat mengatur jadwal.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        },
        onEditScheduleCell = { entry, day ->
            if (canManageSchedule || canPinScheduleTasks) {
                modalState.editingScheduleCellTarget = entry to day
            } else {
                Toast.makeText(
                    context,
                    if (isEn) "Schedule is managed by the school admin." else "Jadwal hanya dapat diubah oleh Admin Sekolah.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        },
        onShareJadwalWhatsapp = {
            val waText = WaliScheduleHelper.buildDailyWhatsappSummary(
                monthKey = modalState.jadwalSelectedMonthKey,
                day = modalState.jadwalSelectedDay,
                schoolName = schoolProfile.schoolName.ifBlank { schoolProfile.shortName },
                entries = schoolScheduleEntries.filter { it.monthKey == modalState.jadwalSelectedMonthKey },
                shiftMap = WaliScheduleHelper.buildShiftMap(schoolShiftCodes, schoolProfile.tenantCode),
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
                        if (isEn) "Share Daily Roster" else "Bagikan Jadwal Harian"
                    ).apply { addFlags(Intent.FLAG_ACTIVITY_NEW_TASK) }
                )
            }
        },
        onExportJadwalMatriksPdf = {
            val monthEntries = schoolScheduleEntries.filter { it.monthKey == modalState.jadwalSelectedMonthKey }
            val pdf = PdfReportGenerator.generateJadwalMatriksPdf(
                context = context,
                monthKey = modalState.jadwalSelectedMonthKey,
                entries = monthEntries,
                shiftCodes = schoolShiftCodes,
                waliName = waliName,
                schoolProfile = schoolProfile
            )
            if (pdf != null) {
                onSetReadyJadwalPdf(pdf)
            } else {
                Toast.makeText(
                    context,
                    if (isEn) "Failed to generate duty roster PDF." else "Gagal membuat PDF matriks jadwal.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        },
        shiftHandoverDraftCount = shiftHandoverDraftCount,
        onOpenSerahTerimaShift = { modalState.showSerahTerimaShiftSheet = true },
        onOpenTukarShift = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showTukarShiftSheet = true
        },
        sholatRecords = sholatRecords,
        onOpenAbsenSholatSheet = { tabIdx, autoScan, scopeFilter, targetStudent ->
            TopOnAdManager.onUserActionClick(context)
            modalState.absenSholatInitialTab = tabIdx
            modalState.absenSholatAutoOpenScanner = autoScan
            modalState.absenSholatInitialScope = scopeFilter
            modalState.absenSholatInitialStudent = targetStudent
            modalState.showAbsenSholatSheet = true
        },
        christianWorshipRecords = christianWorshipRecords,
        canManageChristianClaim = isAdminUser,
        onOpenClaimChristianStudents = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showClaimChristianSheet = true
        },
        onOpenInputChristianWorship = { initialTab, defaultType, targetStudent ->
            TopOnAdManager.onUserActionClick(context)
            modalState.christianInputInitialTab = initialTab
            modalState.christianInputDefaultType = defaultType
            modalState.christianInputTargetStudent = targetStudent
            modalState.showInputChristianWorshipDialog = true
        },
        onOpenChristianReport = { initialTab ->
            TopOnAdManager.onUserActionClick(context)
            modalState.christianReportInitialTab = initialTab
            modalState.showChristianReportSheet = true
        },
        onOpenBibleFromKristen = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showBibleSheet = true
        },
        onOpenSundayChurch = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showSundayChurchSheet = true
        },
        hinduWorshipRecords = hinduWorshipRecords,
        canManageHinduClaim = isAdminUser,
        onOpenClaimHinduStudents = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showClaimHinduSheet = true
        },
        onOpenInputHinduWorship = { initialTab, defaultType, targetStudent ->
            TopOnAdManager.onUserActionClick(context)
            modalState.hinduInputInitialTab = initialTab
            modalState.hinduInputDefaultType = defaultType
            modalState.hinduInputTargetStudent = targetStudent
            modalState.showInputHinduWorshipDialog = true
        },
        onOpenHinduReport = { initialTab ->
            TopOnAdManager.onUserActionClick(context)
            modalState.hinduReportInitialTab = initialTab
            modalState.showHinduReportSheet = true
        },
        onOpenHinduScripture = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showHinduScriptureSheet = true
        },
        pelanggaranRecords = pelanggaranRecords,
        pelanggaranRuleSpecs = activePelanggaranRuleSpecs,
        currentUserRole = currentUserRole,
        onOpenInputPelanggaran = { targetStudent, preselectedCode ->
            TopOnAdManager.onUserActionClick(context)
            modalState.pelanggaranRecordToEdit = null
            modalState.pelanggaranInputTargetStudent = targetStudent
            modalState.pelanggaranPreselectedRuleCode = preselectedCode
            modalState.showPelanggaranInputDialog = true
        },
        onOpenPelanggaranRekamAnak = { filter ->
            TopOnAdManager.onUserActionClick(context)
            modalState.pelanggaranRekamFilter = filter
            modalState.showPelanggaranRekamAnakSheet = true
        },
        onOpenPelanggaranTindakLanjut = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showPelanggaranTindakLanjutSheet = true
        },
        onOpenPelanggaranPedoman = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showPelanggaranPedomanSheet = true
        },
        onOpenPelanggaranRekap = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showPelanggaranRekapSheet = true
        },
        onOpenPelanggaranStudentDetail = { student ->
            TopOnAdManager.onUserActionClick(context)
            modalState.pelanggaranStudentForDetail = student
        },
        activityCategories = activityCategories,
        activityAttendanceRecords = activityAttendanceRecords,
        canManageActivityCategories = isAdminUser || isAnakSuperAdmin || isAnakAdminSekolah,
        onOpenInputPresensiKegiatan = { catId, dateKey, autoScanner ->
            TopOnAdManager.onUserActionClick(context)
            modalState.activityInputPreselectedCategoryId = catId
            modalState.activityInputInitialDateKey = dateKey
            modalState.activityInputAutoOpenScanner = autoScanner
            modalState.showActivityInputSheet = true
        },
        onOpenPresensiHariIni = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showActivityTodaySheet = true
        },
        onOpenPresensiRekap = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showActivityRecapCalendarSheet = true
        },
        onOpenPresensiKategori = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showActivityCategoryManagerSheet = true
        },
        checklistSessions = checklistSessions,
        checklistRecords = checklistRecords,
        canManageChecklistSessions = isAdminUser || isAnakSuperAdmin || isAnakAdminSekolah,
        onOpenChecklistActive = { sessionId ->
            TopOnAdManager.onUserActionClick(context)
            modalState.checklistSelectedSessionId = sessionId
            modalState.showChecklistActiveSheet = true
        },
        onOpenChecklistSessions = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showChecklistSessionsSheet = true
        },
        onOpenChecklistGuide = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showChecklistGuideSheet = true
        },
        homeVisitSessions = homeVisitSessions,
        homeVisitReports = homeVisitReports,
        canManageHomeVisitSessions = isAdminUser || isAnakSuperAdmin || isAnakAdminSekolah,
        onOpenHomeVisitInput = {
            TopOnAdManager.onUserActionClick(context)
            modalState.homeVisitEditingReport = null
            modalState.showHomeVisitInputSheet = true
        },
        onOpenHomeVisitHistory = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showHomeVisitHistorySheet = true
        },
        onOpenHomeVisitGuide = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showHomeVisitGuideSheet = true
        },
        onOpenHomeVisitDetail = { report ->
            TopOnAdManager.onUserActionClick(context)
            modalState.homeVisitDetailReport = report
        },
        camScanRecords = camScanRecords,
        onOpenCamScanner = { autoLaunch ->
            TopOnAdManager.onUserActionClick(context)
            modalState.camScannerAutoLaunch = autoLaunch
            modalState.showCamScannerSheet = true
        },
        onOpenPdfMerger = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showPdfMergerSheet = true
        },
        onOpenPdfCompress = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showPdfCompressSheet = true
        },
        onOpenPdfSplit = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showPdfSplitSheet = true
        },
        onOpenPdfToImages = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showPdfToImagesSheet = true
        },
        onOpenImagesToPdf = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showImagesToPdfSheet = true
        },
        onOpenPdfSign = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showPdfSignSheet = true
        },
        onOpenTimestampPhoto = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showTimestampPhotoSheet = true
        },
        onOpenPhotoCollage = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showPhotoCollageSheet = true
        },
        onOpenPhotoCompress = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showPhotoCompressSheet = true
        },
        onOpenOcrText = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showOcrTextSheet = true
        },
        onOpenQrUtility = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showQrUtilitySheet = true
        },
        onOpenAgeBmiCalc = {
            TopOnAdManager.onUserActionClick(context)
            modalState.showAgeBmiCalcSheet = true
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardMedicalAndShiftModalsHost(
    viewModel: HealthViewModel,
    modalState: DashboardModalState,
    schoolProfile: com.example.data.model.SchoolProfile,
    students: List<ChildStudent>,
    allRecords: List<MedicalRecord>,
    waliName: String,
    currentUsername: String?,
    selectedTodayShiftMessage: ShiftMessage?,
    onClearSelectedTodayShiftMessage: () -> Unit,
    recordPlanToEdit: MedicalRecord?,
    onSetRecordPlanToEdit: (MedicalRecord?) -> Unit,
    selectedPlanForDetail: MedicalRecord?,
    onSetSelectedPlanForDetail: (MedicalRecord?) -> Unit,
    recordToRefer: MedicalRecord?,
    onSetRecordToRefer: (MedicalRecord?) -> Unit,
    recordToDiagnose: MedicalRecord?,
    onSetRecordToDiagnose: (MedicalRecord?) -> Unit,
    recordTreatmentToEdit: MedicalRecord?,
    onSetRecordTreatmentToEdit: (MedicalRecord?) -> Unit,
    inpatientPickerForFaskes: Pair<String, List<MedicalRecord>>?,
    onSetInpatientPickerForFaskes: (Pair<String, List<MedicalRecord>>?) -> Unit,
    selectedInpatientRecordForDetail: MedicalRecord?,
    onSetSelectedInpatientRecordForDetail: (MedicalRecord?) -> Unit,
    recordToShare: MedicalRecord?,
    onSetRecordToShare: (MedicalRecord?) -> Unit,
    studentForPdfPrint: ChildStudent?,
    onSetStudentForPdfPrint: (ChildStudent?) -> Unit
) {
    val context = LocalContext.current
    val isEn = LocalAppStrings.current.isEnglish
    val shiftMessages by viewModel.shiftMessages.collectAsStateWithLifecycle()
    val waliAccounts by viewModel.waliAccounts.collectAsStateWithLifecycle()

    if (modalState.showCreateDialog) {
        CreatePlanDialog(
            students = students,
            primaryFaskesName = schoolProfile.primaryFaskesName,
            secondaryFaskesName = schoolProfile.secondaryFaskesName,
            allFaskesList = schoolProfile.getAllFaskes(),
            currentUsername = currentUsername,
            currentWaliName = waliName,
            onDismiss = { modalState.showCreateDialog = false },
            onConfirmWithDocs = { student, faskes, complaint, planDate, time, escort, notes, docPaths, docUrls ->
                TopOnAdManager.onUserActionClick(context)
                viewModel.createTreatmentPlan(
                    student = student,
                    faskes = faskes,
                    complaint = complaint,
                    planDate = planDate,
                    departureTime = time,
                    escortName = escort,
                    notes = notes,
                    controlDocLocalPaths = docPaths,
                    controlDocUrls = docUrls
                )
                modalState.showCreateDialog = false
            }
        )
    }

    selectedPlanForDetail?.let { detailRecord ->
        val livePlanRecord = allRecords.firstOrNull { it.id == detailRecord.id } ?: detailRecord
        TreatmentPlanDetailBottomSheet(
            record = livePlanRecord,
            onDismiss = { onSetSelectedPlanForDetail(null) },
            onTreatHere = {
                TopOnAdManager.onUserActionClick(context)
                onSetSelectedPlanForDetail(null)
                val uksFaskes = schoolProfile.primaryFaskesName.ifBlank { "UKS Sekolah" }
                onSetRecordToDiagnose(
                    livePlanRecord.copy(
                        faskes = if (livePlanRecord.faskes.contains("UKS", ignoreCase = true)) livePlanRecord.faskes else uksFaskes
                    )
                )
            },
            onDepart = {
                TopOnAdManager.onUserActionClick(context)
                onSetSelectedPlanForDetail(null)
                onSetRecordToRefer(livePlanRecord)
            },
            onDiagnose = {
                TopOnAdManager.onUserActionClick(context)
                onSetSelectedPlanForDetail(null)
                onSetRecordToDiagnose(livePlanRecord)
            },
            onEdit = {
                TopOnAdManager.onUserActionClick(context)
                onSetSelectedPlanForDetail(null)
                onSetRecordPlanToEdit(livePlanRecord)
            },
            onDelete = {
                TopOnAdManager.onUserActionClick(context)
                onSetSelectedPlanForDetail(null)
                viewModel.deleteRecord(livePlanRecord)
            },
            onUpdateControlDocs = { docPaths, docUrls ->
                viewModel.updateMedicalControlDocuments(
                    record = livePlanRecord,
                    controlDocLocalPaths = docPaths,
                    controlDocUrls = docUrls
                )
            }
        )
    }

    recordPlanToEdit?.let { editingRecord ->
        CreatePlanDialog(
            students = students,
            primaryFaskesName = schoolProfile.primaryFaskesName,
            secondaryFaskesName = schoolProfile.secondaryFaskesName,
            allFaskesList = schoolProfile.getAllFaskes(),
            existingRecord = editingRecord,
            currentUsername = currentUsername,
            currentWaliName = waliName,
            onDismiss = { onSetRecordPlanToEdit(null) },
            onConfirmWithDocs = { student, faskes, complaint, planDate, time, escort, notes, docPaths, docUrls ->
                TopOnAdManager.onUserActionClick(context)
                viewModel.editTreatmentPlan(
                    existingRecord = editingRecord,
                    student = student,
                    faskes = faskes,
                    complaint = complaint,
                    planDate = planDate,
                    departureTime = time,
                    escortName = escort,
                    notes = notes,
                    controlDocLocalPaths = docPaths,
                    controlDocUrls = docUrls
                )
                onSetRecordPlanToEdit(null)
            }
        )
    }

    recordToRefer?.let { record ->
        DepartReferralDialog(
            record = record,
            allFaskesList = schoolProfile.getAllFaskes(),
            defaultEscortName = record.escortName.ifBlank { waliName },
            onDismiss = { onSetRecordToRefer(null) },
            onConfirmDeparture = { targetFaskes, escortName ->
                TopOnAdManager.onUserActionClick(context)
                viewModel.markDepartedToFaskes(record.id, targetFaskes, escortName)
                onSetRecordToRefer(null)
            },
            onDirectDiagnose = { targetFaskes, escortName ->
                TopOnAdManager.onUserActionClick(context)
                viewModel.markDepartedToFaskes(record.id, targetFaskes, escortName)
                onSetRecordToDiagnose(record.copy(faskes = targetFaskes, escortName = escortName, status = "DEPARTED"))
                onSetRecordToRefer(null)
            }
        )
    }

    recordToDiagnose?.let { record ->
        InputTreatmentResultDialog(
            record = record,
            onDismiss = { onSetRecordToDiagnose(null) },
            onConfirm = { diagnosis, actionsTaken, prescription, needsControl, controlDate, notes, isInpatient, inpatientRoom ->
                TopOnAdManager.onUserActionClick(context)
                viewModel.submitTreatmentResult(
                    record = record,
                    diagnosis = diagnosis,
                    actionsTaken = actionsTaken,
                    prescription = prescription,
                    needsControl = needsControl,
                    controlDate = controlDate,
                    additionalNotes = notes,
                    isInpatient = isInpatient,
                    inpatientRoom = inpatientRoom
                )
                onSetRecordToDiagnose(null)
            }
        )
    }

    if (modalState.showDirectTreatmentDialog) {
        DirectTreatmentDialog(
            students = students,
            primaryFaskesName = schoolProfile.primaryFaskesName,
            secondaryFaskesName = schoolProfile.secondaryFaskesName,
            allFaskesList = schoolProfile.getAllFaskes(),
            currentUsername = currentUsername,
            currentWaliName = waliName,
            onDismiss = { modalState.showDirectTreatmentDialog = false },
            onConfirm = { student, faskes, complaint, diagnosis, actions, prescription, needsCtrl, ctrlDate, escort, notes, isInpatient, inpatientRoom ->
                TopOnAdManager.onUserActionClick(context)
                viewModel.recordDirectTreatment(
                    student = student,
                    faskes = faskes,
                    complaint = complaint,
                    diagnosis = diagnosis,
                    actionsTaken = actions,
                    prescription = prescription,
                    needsControl = needsCtrl,
                    controlDate = ctrlDate,
                    escortName = escort,
                    notes = notes,
                    isInpatient = isInpatient,
                    inpatientRoom = inpatientRoom
                )
                modalState.showDirectTreatmentDialog = false
            }
        )
    }

    recordTreatmentToEdit?.let { editingRecord ->
        DirectTreatmentDialog(
            students = students,
            primaryFaskesName = schoolProfile.primaryFaskesName,
            secondaryFaskesName = schoolProfile.secondaryFaskesName,
            allFaskesList = schoolProfile.getAllFaskes(),
            existingRecord = editingRecord,
            currentUsername = currentUsername,
            currentWaliName = waliName,
            onDismiss = { onSetRecordTreatmentToEdit(null) },
            onConfirm = { student, faskes, complaint, diagnosis, actions, prescription, needsCtrl, ctrlDate, escort, notes, isInpatient, inpatientRoom ->
                TopOnAdManager.onUserActionClick(context)
                viewModel.editCompletedTreatment(
                    existingRecord = editingRecord,
                    student = student,
                    faskes = faskes,
                    complaint = complaint,
                    diagnosis = diagnosis,
                    actionsTaken = actions,
                    prescription = prescription,
                    needsControl = needsCtrl,
                    controlDate = ctrlDate,
                    escortName = escort,
                    notes = notes,
                    isInpatient = isInpatient,
                    inpatientRoom = inpatientRoom
                )
                onSetRecordTreatmentToEdit(null)
            }
        )
    }

    // Picker bila ada >1 anak rawat inap di faskes yang sama
    inpatientPickerForFaskes?.let { (faskesTitle, records) ->
        ModalBottomSheet(
            onDismissRequest = { onSetInpatientPickerForFaskes(null) },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
            dragHandle = { BottomSheetDefaults.DragHandle() },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp)
                    .padding(bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Default.LocalHospital,
                        contentDescription = null,
                        tint = Color(0xFFDC2626),
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = if (isEn) "Currently Inpatient" else "Anak Sedang Rawat Inap",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = if (isEn) "$faskesTitle • Tap a student to open action card" else "$faskesTitle • Ketuk anak untuk membuka kartu tindakan",
                            fontSize = 11.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                records.forEach { rec ->
                    Card(
                        colors = CardDefaults.cardColors(
                            containerColor = Color(0xFFDC2626).copy(alpha = 0.06f)
                        ),
                        border = BorderStroke(1.dp, Color(0xFFDC2626).copy(alpha = 0.25f)),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onSetInpatientPickerForFaskes(null)
                                onSetSelectedInpatientRecordForDetail(rec)
                            }
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = rec.studentName,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = buildString {
                                        if (rec.faskes.isNotBlank()) {
                                            append(rec.faskes)
                                            append(" • ")
                                        }
                                        if (rec.inpatientRoom.isNotBlank()) {
                                            append(if (isEn) "Room ${rec.inpatientRoom}" else "Kamar ${rec.inpatientRoom}")
                                            append(" • ")
                                        }
                                        append(rec.diagnosis.ifBlank { rec.complaint })
                                    },
                                    fontSize = 11.5.sp,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = if (isEn) "Open Action Card" else "Buka Kartu Tindakan",
                                tint = Color(0xFFDC2626)
                            )
                        }
                    }
                }
            }
        }
    }

    // Kartu Detail Tindakan langsung saat notif Rawat Inap di Dashboard diklik
    selectedInpatientRecordForDetail?.let { record ->
        val student = students.find { it.id == record.studentId }
        val allStudentRecords = allRecords.filter { it.studentId == record.studentId }
            .sortedByDescending { it.treatmentDate ?: it.planDate }
        val calNow = Calendar.getInstance()
        val curM = calNow.get(Calendar.MONTH)
        val curY = calNow.get(Calendar.YEAR)
        val thisMonthCount = allStudentRecords.count { rec ->
            val cal = Calendar.getInstance().apply { timeInMillis = rec.treatmentDate ?: rec.planDate }
            cal.get(Calendar.MONTH) == curM && cal.get(Calendar.YEAR) == curY
        }

        MedicalRecordDetailSheet(
            record = record,
            student = student,
            allStudentRecords = allStudentRecords,
            thisMonthCount = thisMonthCount,
            onDismiss = { onSetSelectedInpatientRecordForDetail(null) },
            onPrintPdf = {
                TopOnAdManager.onUserActionClick(context)
                student?.let { onSetStudentForPdfPrint(it) }
            },
            onShare = {
                TopOnAdManager.onUserActionClick(context)
                onSetSelectedInpatientRecordForDetail(null)
                onSetRecordToShare(record)
            },
            onEdit = {
                TopOnAdManager.onUserActionClick(context)
                onSetSelectedInpatientRecordForDetail(null)
                onSetRecordTreatmentToEdit(record)
            },
            onDelete = {
                TopOnAdManager.onUserActionClick(context)
                viewModel.deleteRecord(record)
                onSetSelectedInpatientRecordForDetail(null)
            },
            onDischargeInpatient = { updDiagnosis, updPrescription, needsCtrl, ctrlDate, dischargeNotes, docPaths, docUrls ->
                TopOnAdManager.onUserActionClick(context)
                viewModel.dischargeInpatient(
                    record = record,
                    updatedDiagnosis = updDiagnosis,
                    updatedPrescription = updPrescription,
                    needsControl = needsCtrl,
                    controlDate = ctrlDate,
                    dischargeNotes = dischargeNotes,
                    controlDocLocalPaths = docPaths,
                    controlDocUrls = docUrls
                )
                Toast.makeText(
                    context,
                    if (isEn) "${record.studentName} marked as discharged" else "${record.studentName} ditandai sudah pulang rawat inap",
                    Toast.LENGTH_SHORT
                ).show()
                onSetSelectedInpatientRecordForDetail(null)
            },
            onUpdateControlDocs = { docPaths, docUrls ->
                viewModel.updateMedicalControlDocuments(
                    record = record,
                    controlDocLocalPaths = docPaths,
                    controlDocUrls = docUrls
                )
            }
        )
    }

    recordToShare?.let { record ->
        ShareWhatsAppDialog(
            record = record,
            schoolProfile = schoolProfile,
            onDismiss = { onSetRecordToShare(null) }
        )
    }

    studentForPdfPrint?.let { student ->
        PrintPdfDialog(
            student = student,
            allRecords = allRecords,
            waliName = waliName,
            schoolProfile = schoolProfile,
            onDismiss = { onSetStudentForPdfPrint(null) }
        )
    }

    if (modalState.showPuskesmasInfoSheet) {
        FaskesReferralSheet(
            schoolProfile = schoolProfile,
            title = if (isEn) "Referral Faskes & Puskesmas" else "Faskes & Puskesmas Rujukan",
            onDismiss = { modalState.showPuskesmasInfoSheet = false }
        )
    }

    // Sinkronkan pesan & centang operan shift online setiap kali sheet pesan/riwayat dibuka
    LaunchedEffect(modalState.showShiftMessagesSheet, modalState.showShiftHistorySheet) {
        if (modalState.showShiftMessagesSheet || modalState.showShiftHistorySheet) {
            viewModel.syncShiftMessagesOnlineQuietly()
        }
    }

    // Modal Bottom Sheet: Pesan Shift Berikutnya (Daftar Kartu Operan Jaga)
    if (modalState.showShiftMessagesSheet) {
        ShiftMessagesSheet(
            viewModel = viewModel,
            messages = shiftMessages,
            waliAccounts = waliAccounts,
            onDismiss = { modalState.showShiftMessagesSheet = false }
        )
    }

    // Modal Bottom Sheet: Form Tinggalkan Pesan Shift
    if (modalState.showCreateShiftMessageDialog) {
        CreateShiftMessageDialog(
            viewModel = viewModel,
            waliAccounts = waliAccounts,
            onDismiss = { modalState.showCreateShiftMessageDialog = false }
        )
    }

    // Modal Bottom Sheet: Riwayat Operan (Arsip Pesan Lewat Hari Ini)
    if (modalState.showShiftHistorySheet) {
        ShiftHistorySheet(
            viewModel = viewModel,
            messages = shiftMessages,
            onDismiss = { modalState.showShiftHistorySheet = false }
        )
    }

    selectedTodayShiftMessage?.let { msgDetail ->
        ShiftMessageDetailSheet(
            message = msgDetail,
            onToggleComplete = {
                TopOnAdManager.onUserActionClick(context)
                viewModel.toggleShiftMessageCompleted(msgDetail)
            },
            onOpenAllMessages = {
                modalState.showShiftMessagesSheet = true
            },
            onDismiss = onClearSelectedTodayShiftMessage
        )
    }
}

@Composable
private fun DashboardHaidPuasaMengajiModalsHost(
    viewModel: HealthViewModel,
    modalState: DashboardModalState,
    schoolProfile: com.example.data.model.SchoolProfile,
    students: List<ChildStudent>,
    waliName: String,
    currentUsername: String?
) {
    val context = LocalContext.current
    val isEn = LocalAppStrings.current.isEnglish
    val activeHaidRecords by viewModel.activeHaidRecords.collectAsStateWithLifecycle()
    val suciRecords by viewModel.suciRecords.collectAsStateWithLifecycle()
    val fastingSessions by viewModel.fastingSessions.collectAsStateWithLifecycle()
    val fastingRecords by viewModel.fastingRecords.collectAsStateWithLifecycle()
    val mengajiRecords by viewModel.mengajiRecords.collectAsStateWithLifecycle()

    var preselectedHaidStudent by remember { mutableStateOf<com.example.data.model.ChildStudent?>(null) }
    var preselectedTissueVerified by remember { mutableStateOf(false) }

    // Modal Bottom Sheet: Pendataan Haid Siswi (Scan Barcode Kartu Siswa)
    if (modalState.showInputHaidDialog) {
        InputHaidDialog(
            students = students,
            activeHaidRecords = activeHaidRecords,
            suciRecords = suciRecords,
            waliName = waliName,
            schoolId = schoolProfile.tenantCode,
            currentUsername = currentUsername,
            initialStudent = preselectedHaidStudent,
            initialTissueVerified = preselectedTissueVerified,
            onSaveHaid = { record ->
                viewModel.saveHaidRecord(record)
            },
            onCheckInHaid = { id ->
                viewModel.checkInHaidRecord(id)
            },
            onCompleteHaid = { id ->
                viewModel.completeHaidRecord(id)
            },
            onDismiss = {
                modalState.showInputHaidDialog = false
                preselectedHaidStudent = null
                preselectedTissueVerified = false
            }
        )
    }

    // Modal Bottom Sheet: Daftar Siswi Sedang Haid
    if (modalState.showDaftarHaidSheet) {
        DaftarHaidSheet(
            activeHaidRecords = activeHaidRecords,
            schoolProfile = schoolProfile,
            waliName = waliName,
            onCheckInHaid = { id ->
                viewModel.checkInHaidRecord(id)
            },
            onCompleteHaid = { id ->
                viewModel.completeHaidRecord(id)
            },
            onUpdateRecord = { rec ->
                viewModel.updateHaidRecord(rec)
            },
            onDeleteRecord = { rec ->
                viewModel.deleteHaidRecord(rec)
            },
            onOpenInputHaid = {
                modalState.showDaftarHaidSheet = false
                preselectedHaidStudent = null
                preselectedTissueVerified = false
                modalState.showInputHaidDialog = true
            },
            onDismiss = { modalState.showDaftarHaidSheet = false }
        )
    }

    // Modal Bottom Sheet: Daftar Siswi Suci & Timeline Masa Suci
    if (modalState.showDaftarSuciSheet) {
        DaftarSuciSheet(
            suciRecords = suciRecords,
            activeHaidRecords = activeHaidRecords,
            onDeleteRecord = { rec ->
                viewModel.deleteHaidRecord(rec)
            },
            onMoveToHaid = { rec ->
                val matchedStudent = students.firstOrNull {
                    (rec.studentId > 0L && it.id == rec.studentId) ||
                        (rec.studentNik.isNotBlank() && it.nik.equals(rec.studentNik, ignoreCase = true)) ||
                        (rec.studentNis.isNotBlank() && it.nis.equals(rec.studentNis, ignoreCase = true))
                } ?: com.example.data.model.ChildStudent(
                    id = rec.studentId,
                    name = rec.studentName,
                    nis = rec.studentNis,
                    gender = "P",
                    age = 15,
                    dormitory = rec.studentDorm,
                    classGrade = rec.studentClass,
                    nik = rec.studentNik,
                    schoolId = rec.schoolId
                )
                preselectedHaidStudent = matchedStudent
                preselectedTissueVerified = true
                modalState.showDaftarSuciSheet = false
                modalState.showInputHaidDialog = true
            },
            onDismiss = { modalState.showDaftarSuciSheet = false }
        )
    }

    // Modal Bottom Sheet: Panduan Aplikasi & Fiqih Haid Wanita
    if (modalState.showFiqihHaidDialog) {
        FiqihHaidDialog(
            onDismiss = { modalState.showFiqihHaidDialog = false }
        )
    }

    // Sinkronkan sesi & checklist sahur/berbuka puasa serta kunjungan online setiap kali modul dibuka
    LaunchedEffect(
        modalState.showInputPuasaDialog,
        modalState.showDaftarPuasaSheet,
        modalState.showChecklistPuasaSheet,
        modalState.showRankingPuasaSheet,
        modalState.showJadwalKunjunganSheet,
        modalState.showDaftarHadirKunjunganSheet,
        modalState.showLaporanKunjunganSheet,
        modalState.showSiswaPerKecamatanSheet,
        modalState.showEdaranOrangTuaSheet,
        modalState.activeCategoryHub
    ) {
        if (modalState.showInputPuasaDialog || modalState.showDaftarPuasaSheet ||
            modalState.showChecklistPuasaSheet || modalState.showRankingPuasaSheet ||
            modalState.activeCategoryHub == DashboardCategoryHub.PUASA
        ) {
            viewModel.syncFastingOnlineQuietly()
        }
        if (modalState.activeCategoryHub == DashboardCategoryHub.PESAN) {
            viewModel.syncShiftMessagesOnlineQuietly()
        }
        if (modalState.showJadwalKunjunganSheet || modalState.showDaftarHadirKunjunganSheet ||
            modalState.showLaporanKunjunganSheet || modalState.showSiswaPerKecamatanSheet ||
            modalState.showEdaranOrangTuaSheet ||
            modalState.activeCategoryHub == DashboardCategoryHub.KUNJUNGAN
        ) {
            viewModel.syncVisitsOnlineQuietly()
        }
    }

    // Modal Bottom Sheet 1 (Puasa): Input Puasa (Sesi, Scan Barcode & Cari Siswa)
    if (modalState.showInputPuasaDialog) {
        InputPuasaDialog(
            sessions = fastingSessions,
            students = students,
            fastingRecords = fastingRecords,
            onRegisterStudent = { session, student, onResult ->
                viewModel.registerStudentForFasting(session, student, onResult)
            },
            onCreateSession = { title, dateMillis, description, onCreated ->
                viewModel.createFastingSession(
                    title = title,
                    sessionDate = dateMillis,
                    description = description,
                    onComplete = onCreated
                )
            },
            onScannerClosed = { viewModel.syncFastingOnlineQuietly() },
            onDismiss = { modalState.showInputPuasaDialog = false }
        )
    }

    if (modalState.showCreatePuasaSessionDialog) {
        CreateFastingSessionDialog(
            onDismiss = { modalState.showCreatePuasaSessionDialog = false },
            onConfirm = { title, dateMillis, description ->
                viewModel.createFastingSession(
                    title = title,
                    sessionDate = dateMillis,
                    description = description
                ) { created ->
                    if (created != null) {
                        Toast.makeText(
                            context,
                            if (isEn) {
                                "Puasa session \"${created.title}\" created!"
                            } else {
                                "Sesi puasa \"${created.title}\" berhasil dibuat!"
                            },
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        Toast.makeText(
                            context,
                            if (isEn) {
                                "Please log in first to create a Puasa session."
                            } else {
                                "Silakan login terlebih dahulu untuk membuat sesi puasa."
                            },
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
                modalState.showCreatePuasaSessionDialog = false
            }
        )
    }

    // Modal Bottom Sheet 2 (Puasa): Daftar Siswa Puasa (SD/SMP/SMA + Total & PDF)
    if (modalState.showDaftarPuasaSheet) {
        DaftarPuasaSheet(
            sessions = fastingSessions,
            fastingRecords = fastingRecords,
            schoolProfile = schoolProfile,
            waliName = waliName,
            onDeleteRecord = { rec ->
                viewModel.deleteFastingRecord(rec)
            },
            onDismiss = { modalState.showDaftarPuasaSheet = false }
        )
    }

    // Modal Bottom Sheet 3 (Puasa): Checklist Sahur & Berbuka + PDF
    if (modalState.showChecklistPuasaSheet) {
        ChecklistPuasaSheet(
            sessions = fastingSessions,
            fastingRecords = fastingRecords,
            schoolProfile = schoolProfile,
            waliName = waliName,
            onToggleSahur = { rec ->
                viewModel.toggleFastingSahur(rec)
            },
            onToggleBuka = { rec ->
                viewModel.toggleFastingBuka(rec)
            },
            onDismiss = { modalState.showChecklistPuasaSheet = false }
        )
    }

    // Modal Bottom Sheet 4 (Puasa): Ranking Siswa & History Sesi Puasa
    if (modalState.showRankingPuasaSheet) {
        RankingPuasaSheet(
            sessions = fastingSessions,
            fastingRecords = fastingRecords,
            onDismiss = { modalState.showRankingPuasaSheet = false }
        )
    }

    // Modal Bottom Sheet 1 (Mengaji): Input Mengaji Berkelanjutan
    if (modalState.showInputMengajiDialog) {
        InputMengajiDialog(
            students = students,
            mengajiRecords = mengajiRecords,
            initialStudent = modalState.mengajiTargetStudent,
            recordToEdit = modalState.mengajiRecordToEdit,
            onSave = { student, dateMillis, bookType, jilidOrJuz, pageOrVerse, fluencyStatus, notes, existingId ->
                viewModel.saveMengajiRecord(
                    student = student,
                    sessionDate = dateMillis,
                    bookType = bookType,
                    jilidOrJuz = jilidOrJuz,
                    pageOrVerse = pageOrVerse,
                    fluencyStatus = fluencyStatus,
                    notes = notes,
                    existingRecordId = existingId
                ) { _, _ ->
                    Toast.makeText(
                        context,
                        if (isEn) {
                            "Mengaji saved for ${student.name}: $jilidOrJuz • $pageOrVerse"
                        } else {
                            "Setoran mengaji ${student.name} tersimpan: $jilidOrJuz • $pageOrVerse"
                        },
                        Toast.LENGTH_SHORT
                    ).show()
                }
                modalState.showInputMengajiDialog = false
                modalState.mengajiTargetStudent = null
                modalState.mengajiRecordToEdit = null
            },
            onDismiss = {
                modalState.showInputMengajiDialog = false
                modalState.mengajiTargetStudent = null
                modalState.mengajiRecordToEdit = null
            }
        )
    }

    // Modal Bottom Sheet 2 (Mengaji): Cetak Kartu Mengaji Bulanan & PDF
    if (modalState.showKartuMengajiSheet) {
        KartuMengajiSheet(
            students = students,
            mengajiRecords = mengajiRecords,
            schoolProfile = schoolProfile,
            waliName = waliName,
            initialStudent = modalState.mengajiTargetStudent,
            onOpenInputForStudent = { st ->
                modalState.showKartuMengajiSheet = false
                modalState.mengajiTargetStudent = st
                modalState.mengajiRecordToEdit = null
                modalState.showInputMengajiDialog = true
            },
            onDismiss = {
                modalState.showKartuMengajiSheet = false
                modalState.mengajiTargetStudent = null
            }
        )
    }

    // Modal Bottom Sheet 3 (Mengaji): Riwayat Harian & Rekap Jilid Anak
    if (modalState.showRiwayatMengajiSheet) {
        RiwayatMengajiSheet(
            students = students,
            mengajiRecords = mengajiRecords,
            initialTab = modalState.riwayatMengajiInitialTab,
            onContinueStudent = { st ->
                modalState.showRiwayatMengajiSheet = false
                modalState.mengajiTargetStudent = st
                modalState.mengajiRecordToEdit = null
                modalState.showInputMengajiDialog = true
            },
            onOpenKartuForStudent = { st ->
                modalState.showRiwayatMengajiSheet = false
                modalState.mengajiTargetStudent = st
                modalState.showKartuMengajiSheet = true
            },
            onEditRecord = { rec ->
                modalState.showRiwayatMengajiSheet = false
                modalState.mengajiRecordToEdit = rec
                modalState.mengajiTargetStudent = null
                modalState.showInputMengajiDialog = true
            },
            onDeleteRecord = { rec ->
                viewModel.deleteMengajiRecord(rec)
                Toast.makeText(
                    context,
                    if (isEn) "Mengaji record deleted." else "Catatan mengaji dihapus.",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onDismiss = { modalState.showRiwayatMengajiSheet = false }
        )
    }
}

@Composable
private fun DashboardJournalAndCalendarModalsHost(
    viewModel: HealthViewModel,
    modalState: DashboardModalState,
    schoolProfile: com.example.data.model.SchoolProfile,
    waliName: String,
    currentUsername: String?,
    isAdminUser: Boolean,
    isAnakSuperAdmin: Boolean,
    isAnakAdminSekolah: Boolean
) {
    val context = LocalContext.current
    val sharedJournalNotes by viewModel.sharedJournalNotes.collectAsStateWithLifecycle()
    val kesepakatanCategories by viewModel.kesepakatanCategories.collectAsStateWithLifecycle()
    val canManageKesepakatanBersama by viewModel.canManageKesepakatanBersama.collectAsStateWithLifecycle()
    val schoolCalendarNotes by viewModel.schoolCalendarNotes.collectAsStateWithLifecycle()

    if (modalState.showSharedJournalSheet) {
        com.example.ui.dialogs.SharedJournalSheet(
            notes = sharedJournalNotes,
            currentUsername = currentUsername,
            currentWaliName = waliName,
            isAdmin = isAdminUser,
            isAnakSuperAdmin = isAnakSuperAdmin,
            isAnakAdminSekolah = isAnakAdminSekolah,
            onPrepareImageUri = { uri ->
                viewModel.prepareLocalJournalImageAttachment(uri)
            },
            onSaveNote = { existing, category, title, content, checklistJson, imageUrlsJson, isPinned, silent, onResult ->
                viewModel.saveSharedJournalNote(
                    existingNote = existing,
                    category = category,
                    title = title,
                    content = content,
                    checklistJson = checklistJson,
                    imageUrlsJson = imageUrlsJson,
                    isPinned = isPinned,
                    silent = silent,
                    onResult = onResult
                )
            },
            onTogglePin = { note, onResult ->
                viewModel.toggleSharedJournalNotePin(note, onResult)
            },
            onDeleteNote = { note, onResult ->
                viewModel.deleteSharedJournalNote(note, onResult)
            },
            onDismiss = {
                modalState.showSharedJournalSheet = false
            },
            onShowMessage = { msg ->
                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (modalState.showKesepakatanBersamaSheet) {
        com.example.ui.dialogs.KesepakatanBersamaSheet(
            categories = kesepakatanCategories,
            canManage = canManageKesepakatanBersama,
            schoolName = schoolProfile.schoolName.ifBlank { schoolProfile.shortName },
            onRefresh = { viewModel.syncKesepakatanBersamaOnlineQuietly() },
            onSaveCategory = { existing, name, desc, onResult ->
                viewModel.saveKesepakatanCategory(
                    existingCategory = existing,
                    name = name,
                    description = desc,
                    onResult = onResult
                )
            },
            onDeleteCategory = { category, onResult ->
                viewModel.deleteKesepakatanCategory(category, onResult)
            },
            onSaveClause = { category, existing, numberLabel, title, content, babId, points, onResult ->
                viewModel.saveKesepakatanClause(
                    category = category,
                    existingClause = existing,
                    numberLabel = numberLabel,
                    title = title,
                    content = content,
                    babId = babId,
                    points = points,
                    onResult = onResult
                )
            },
            onDeleteClause = { category, clauseId, onResult ->
                viewModel.deleteKesepakatanClause(category, clauseId, onResult)
            },
            onDismiss = {
                modalState.showKesepakatanBersamaSheet = false
            },
            schoolProfile = schoolProfile,
            signerName = waliName,
            onSaveBab = { category, existing, numberLabel, title, onResult ->
                viewModel.saveKesepakatanBab(
                    category = category,
                    existingBab = existing,
                    numberLabel = numberLabel,
                    title = title,
                    onResult = onResult
                )
            },
            onDeleteBab = { category, babId, onResult ->
                viewModel.deleteKesepakatanBab(category, babId, onResult)
            }
        )
    }

    if (modalState.showHiburanSheet) {
        com.example.ui.dialogs.HiburanCatalogSheet(
            onDismiss = {
                modalState.showHiburanSheet = false
            }
        )
    }

    if (modalState.showSchoolCalendarSheet) {
        com.example.ui.dialogs.SchoolCalendarSheet(
            schoolProfile = schoolProfile,
            calendarNotes = schoolCalendarNotes,
            currentUsername = currentUsername,
            currentWaliName = waliName,
            isAdmin = isAdminUser,
            isAnakSuperAdmin = isAnakSuperAdmin,
            isAnakAdminSekolah = isAnakAdminSekolah,
            onSaveNote = { existing, dateKey, dateMillis, category, title, desc, onResult ->
                viewModel.saveSchoolCalendarNote(
                    existingNote = existing,
                    dateKey = dateKey,
                    dateMillis = dateMillis,
                    category = category,
                    title = title,
                    description = desc,
                    onResult = onResult
                )
            },
            onDeleteNote = { note, onResult ->
                viewModel.deleteSchoolCalendarNote(note, onResult)
            },
            onDismiss = {
                modalState.showSchoolCalendarSheet = false
            }
        )
    }
}

@Composable
private fun DashboardVisitAndParentModalsHost(
    viewModel: HealthViewModel,
    modalState: DashboardModalState,
    waliName: String,
    currentUsername: String?,
    isAdminUser: Boolean,
    currentUserRole: UserRole = UserRole.WALI,
    isAnakSuperAdmin: Boolean,
    isAnakAdminSekolah: Boolean = false,
    schoolProfile: com.example.data.model.SchoolProfile,
    students: List<ChildStudent>,
    myFosterStudents: List<ChildStudent>,
    allRecords: List<MedicalRecord>,
    mengajiRecords: List<com.example.data.model.MengajiRecord>,
    christianWorshipRecords: List<ChristianWorshipRecord>,
    hinduWorshipRecords: List<HinduWorshipRecord> = emptyList(),
    fastingRecords: List<com.example.data.model.FastingRecord>,
    sholatRecords: List<com.example.data.model.SholatRecord>,
    activeHaidRecords: List<com.example.data.model.HaidRecord>,
    suciRecords: List<com.example.data.model.HaidRecord>,
    pelanggaranRecords: List<com.example.data.model.PelanggaranRecord> = emptyList(),
    pelanggaranLogs: List<com.example.data.model.PelanggaranLog> = emptyList(),
    showLayoutEditorSheet: Boolean,
    onDismissLayoutEditor: () -> Unit,
    showBannerEditorSheet: Boolean,
    onDismissBannerEditor: () -> Unit
) {
    val context = LocalContext.current
    val isEn = LocalAppStrings.current.isEnglish
    val allVisitSessions by viewModel.visitSessions.collectAsStateWithLifecycle()
    val visitSessions by viewModel.waliVisibleVisitSessions.collectAsStateWithLifecycle()
    val visitRecords by viewModel.visitRecords.collectAsStateWithLifecycle()
    val visitConfirmations by viewModel.visitConfirmations.collectAsStateWithLifecycle()
    val visitSessionSwaps by viewModel.visitSessionSwaps.collectAsStateWithLifecycle()
    val isUploadingStudentPhoto by viewModel.isUploadingStudentPhoto.collectAsStateWithLifecycle()
    val studentHomeProfiles by viewModel.studentHomeProfiles.collectAsStateWithLifecycle()
    val studentBaselineAssessments by viewModel.studentBaselineAssessments.collectAsStateWithLifecycle()
    val incomingTandemBundles by viewModel.incomingTandemRequestBundles.collectAsStateWithLifecycle()
    val waliAccounts by viewModel.waliAccounts.collectAsStateWithLifecycle()
    val parentAccessLinks by viewModel.parentAccessLinks.collectAsStateWithLifecycle()
    val parentMessages by viewModel.parentMessages.collectAsStateWithLifecycle()
    val parentExpectations by viewModel.parentExpectations.collectAsStateWithLifecycle()
    val chatMediaLocalSaves by viewModel.chatMediaLocalSaves.collectAsStateWithLifecycle()
    val chatAutoSaveMediaEnabled by viewModel.chatAutoSaveMediaEnabled.collectAsStateWithLifecycle()
    val isSendingChatPhoto by viewModel.isSendingChatPhoto.collectAsStateWithLifecycle()
    val isSavingChatMedia by viewModel.isSavingChatMedia.collectAsStateWithLifecycle()
    val chatLocalSavesByMsgId = remember(chatMediaLocalSaves) {
        chatMediaLocalSaves.associateBy { it.messageId }
    }
    val waliGalleryPosts by viewModel.waliGalleryPosts.collectAsStateWithLifecycle()
    val allPelanggaranRuleSpecsForLookup by viewModel.allPelanggaranRuleSpecsForLookup.collectAsStateWithLifecycle()
    val isPublishingGalleryPost by viewModel.isPublishingGalleryPost.collectAsStateWithLifecycle()
    val galleryUploadProgress by viewModel.galleryUploadProgress.collectAsStateWithLifecycle()
    val dashboardIconOrder by viewModel.dashboardIconOrder.collectAsStateWithLifecycle()
    val isSavingDashboardLayout by viewModel.isSavingDashboardLayout.collectAsStateWithLifecycle()
    val dashboardBannerConfig by viewModel.dashboardBannerConfig.collectAsStateWithLifecycle()
    val isSavingDashboardBanner by viewModel.isSavingDashboardBanner.collectAsStateWithLifecycle()
    val isUploadingBannerImage by viewModel.isUploadingBannerImage.collectAsStateWithLifecycle()

    val canManageVisits = isAdminUser || isAnakAdminSekolah

    if (modalState.showJadwalKunjunganSheet) {
        JadwalKunjunganSheet(
            sessions = visitSessions,
            students = students,
            visitRecords = visitRecords,
            visitSessionSwaps = visitSessionSwaps,
            isAdmin = isAdminUser,
            currentUsername = currentUsername.orEmpty(),
            waliName = waliName,
            isAnakSuperAdmin = isAnakSuperAdmin,
            isAnakAdminSekolah = isAnakAdminSekolah,
            onOpenDaftarHadir = {
                modalState.daftarHadirKunjunganInitialTab = 0
                modalState.showDaftarHadirKunjunganSheet = true
            },
            onOpenLaporan = { modalState.showLaporanKunjunganSheet = true },
            onSwapStudentSession = { student, fromSess, targetSess, reason, clearPriorCheckIn ->
                viewModel.swapStudentVisitSession(
                    student = student,
                    fromSession = fromSess,
                    targetSession = targetSess,
                    reason = reason,
                    clearPriorCheckIn = clearPriorCheckIn
                ) { _, msg, _ ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onRevertSessionSwap = { swap ->
                viewModel.revertVisitSessionSwap(swap) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onEditSession = if (canManageVisits) { sess ->
                modalState.visitSessionToEdit = sess
                modalState.showCreateVisitSessionDialog = true
            } else null,
            onCreateSession = if (canManageVisits) {
                {
                    modalState.visitSessionToEdit = null
                    modalState.showCreateVisitSessionDialog = true
                }
            } else null,
            onLaunchToWali = if (canManageVisits) { sess, launched ->
                viewModel.setVisitSessionWaliLaunch(sess, launched) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            } else null,
            onLaunchToParent = if (canManageVisits) { sess, launched ->
                viewModel.setVisitSessionParentLaunch(sess, launched) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            } else null,
            onDeleteSession = if (canManageVisits) { sess ->
                viewModel.deleteVisitSession(sess) {
                    Toast.makeText(
                        context,
                        if (isEn) "Visit session deleted." else "Sesi kunjungan dihapus.",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            } else null,
            onDismiss = { modalState.showJadwalKunjunganSheet = false }
        )
    }

    if (modalState.showDaftarHadirKunjunganSheet) {
        DaftarHadirKunjunganSheet(
            sessions = visitSessions,
            students = students,
            visitRecords = visitRecords,
            visitConfirmations = visitConfirmations,
            visitSessionSwaps = visitSessionSwaps,
            schoolProfile = schoolProfile,
            waliName = waliName,
            isAdmin = isAdminUser,
            currentUsername = currentUsername.orEmpty(),
            isAnakSuperAdmin = isAnakSuperAdmin,
            isAnakAdminSekolah = isAnakAdminSekolah,
            initialTab = modalState.daftarHadirKunjunganInitialTab,
            onRecordVisitCheckIn = { sess, st, visitDate, relation, vName, method, onResult ->
                viewModel.recordStudentVisitCheckIn(
                    session = sess,
                    student = st,
                    visitDate = visitDate,
                    visitorRelation = relation,
                    visitorName = vName,
                    checkInMethod = method,
                    onResult = onResult
                )
            },
            onDeleteVisitRecord = { rec ->
                viewModel.deleteVisitRecord(rec)
                Toast.makeText(
                    context,
                    if (isEn) "Visit check-in removed." else "Data kehadiran kunjungan dihapus.",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onSwapStudentSession = { student, fromSess, targetSess, reason, clearPriorCheckIn ->
                viewModel.swapStudentVisitSession(
                    student = student,
                    fromSession = fromSess,
                    targetSession = targetSess,
                    reason = reason,
                    clearPriorCheckIn = clearPriorCheckIn
                ) { _, msg, _ ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onRevertSessionSwap = { swap ->
                viewModel.revertVisitSessionSwap(swap) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { modalState.showDaftarHadirKunjunganSheet = false }
        )
    }

    if (modalState.showLaporanKunjunganSheet) {
        LaporanKunjunganSheet(
            sessions = visitSessions,
            students = students,
            visitRecords = visitRecords,
            visitSessionSwaps = visitSessionSwaps,
            schoolProfile = schoolProfile,
            waliName = waliName,
            onQuickMarkManual = { sess, st, targetDate ->
                viewModel.recordStudentVisitCheckIn(
                    session = sess,
                    student = st,
                    visitDate = targetDate,
                    visitorRelation = "Orang Tua / Wali",
                    checkInMethod = com.example.data.model.VisitRecord.METHOD_MANUAL
                ) { _, msg, _ ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { modalState.showLaporanKunjunganSheet = false }
        )
    }

    if (modalState.showSiswaPerKecamatanSheet) {
        SiswaPerKecamatanSheet(
            students = students,
            visitSessions = visitSessions,
            onStudentClick = { st -> modalState.visitStudentForDetail = st },
            onDismiss = { modalState.showSiswaPerKecamatanSheet = false }
        )
    }

    if (modalState.showEdaranOrangTuaSheet) {
        EdaranOrangTuaKunjunganSheet(
            sessions = visitSessions,
            students = students,
            myFosterStudents = myFosterStudents,
            visitSessionSwaps = visitSessionSwaps,
            schoolProfile = schoolProfile,
            defaultSignerName = schoolProfile.adminName.ifBlank { waliName.ifBlank { if (isEn) "School Admin" else "Admin Sekolah" } },
            onDismiss = { modalState.showEdaranOrangTuaSheet = false }
        )
    }

    if (modalState.showCreateVisitSessionDialog && canManageVisits) {
        CreateVisitSessionDialog(
            students = students,
            initialSession = modalState.visitSessionToEdit,
            existingSessions = allVisitSessions,
            onDismiss = {
                modalState.showCreateVisitSessionDialog = false
                modalState.visitSessionToEdit = null
            },
            onConfirmBatch = { drafts ->
                viewModel.createVisitSessionsBatch(drafts) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
                modalState.showCreateVisitSessionDialog = false
                modalState.visitSessionToEdit = null
            },
            onConfirm = { title, monthYear, dates, districts, desc, visitTimeRange ->
                val editing = modalState.visitSessionToEdit
                if (editing != null) {
                    viewModel.updateVisitSession(editing, title, monthYear, dates, districts, desc, visitTimeRange) { updated ->
                        if (updated != null) {
                            Toast.makeText(
                                context,
                                if (isEn) "Visit session updated!" else "Sesi kunjungan diperbarui!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                } else {
                    viewModel.createVisitSession(title, monthYear, dates, districts, desc, visitTimeRange) { created ->
                        if (created != null) {
                            Toast.makeText(
                                context,
                                if (isEn) "Visit session created!" else "Sesi kunjungan \"${created.title}\" dibuat!",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
                modalState.showCreateVisitSessionDialog = false
                modalState.visitSessionToEdit = null
            }
        )
    }

    modalState.visitStudentForDetail?.let { selected ->
        val detailStudent = students.firstOrNull { it.id == selected.id } ?: selected
        val canEditDetailStudent = remember(detailStudent, isAdminUser, isAnakAdminSekolah, currentUsername, waliName) {
            viewModel.canCurrentUserEditStudent(detailStudent)
        }
        val stRecords = allRecords.filter { it.studentId == detailStudent.id }
        StudentDetailDialog(
            student = detailStudent,
            studentRecords = stRecords,
            schoolProfile = schoolProfile,
            waliName = waliName,
            mengajiRecords = mengajiRecords,
            christianWorshipRecords = christianWorshipRecords,
            hinduWorshipRecords = hinduWorshipRecords,
            fastingRecords = fastingRecords,
            sholatRecords = sholatRecords,
            haidRecords = activeHaidRecords + suciRecords,
            pelanggaranRecords = pelanggaranRecords,
            pelanggaranLogs = pelanggaranLogs,
            pelanggaranRuleSpecs = allPelanggaranRuleSpecsForLookup,
            currentUsername = currentUsername,
            isAdminUser = isAdminUser,
            userRole = currentUserRole,
            isAnakAdminSekolah = isAnakAdminSekolah,
            studentHomeProfile = studentHomeProfiles[detailStudent.id],
            onSaveStudentHomeProfile = { updated, cb -> viewModel.saveStudentHomeProfile(updated, cb) },
            studentBaselineAssessment = studentBaselineAssessments[detailStudent.id],
            onToggleStudentBaselineAccess = { stId, unlocked, cb -> viewModel.setStudentBaselineAccess(stId, unlocked, cb) },
            onSaveStudentBaselineRisk = { stId, lvl, note, cb -> viewModel.saveStudentBaselineRisk(stId, lvl, note, cb) },
            portfolioDataProvider = { target -> viewModel.buildStudentPortfolioData(target) },
            onEditStudent = if (!canEditDetailStudent) null else { target ->
                modalState.visitStudentForDetail = null
                modalState.studentToEditParentPhone = target
            },
            onInputChristianWorship = { target ->
                modalState.visitStudentForDetail = null
                modalState.christianInputTargetStudent = target
                modalState.christianInputInitialTab = 0
                modalState.christianInputDefaultType = ChristianWorshipRecord.TYPE_DOA_PAGI
                modalState.showInputChristianWorshipDialog = true
            },
            onInputHinduWorship = { target ->
                modalState.visitStudentForDetail = null
                modalState.hinduInputTargetStudent = target
                modalState.hinduInputInitialTab = 0
                modalState.hinduInputDefaultType = HinduWorshipRecord.TYPE_TRI_SANDHYA_PAGI
                modalState.showInputHinduWorshipDialog = true
            },
            onInputSholat = { target ->
                modalState.visitStudentForDetail = null
                modalState.absenSholatInitialStudent = target
                modalState.showAbsenSholatSheet = true
            },
            onInputPelanggaran = { target ->
                modalState.visitStudentForDetail = null
                modalState.pelanggaranRecordToEdit = null
                modalState.pelanggaranPreselectedRuleCode = null
                modalState.pelanggaranInputTargetStudent = target
                modalState.showPelanggaranInputDialog = true
            },
            onInputReward = { target ->
                modalState.visitStudentForDetail = null
                modalState.pelanggaranRecordToEdit = null
                modalState.pelanggaranPreselectedRuleCode = "K-01"
                modalState.pelanggaranInputTargetStudent = target
                modalState.showPelanggaranInputDialog = true
            },
            onOpenPelanggaranFollowUp = { _ ->
                modalState.visitStudentForDetail = null
                modalState.showPelanggaranTindakLanjutSheet = true
            },
            onEditPelanggaranRecord = { rec ->
                modalState.visitStudentForDetail = null
                modalState.pelanggaranRecordToEdit = rec
                modalState.pelanggaranInputTargetStudent = detailStudent
                modalState.showPelanggaranInputDialog = true
            },
            onDeleteMengajiRecord = { rec -> viewModel.deleteMengajiRecord(rec) },
            onDeleteChristianWorshipRecord = { rec -> viewModel.deleteChristianWorshipRecord(rec) },
            onDeleteHinduWorshipRecord = { rec -> viewModel.deleteHinduWorshipRecord(rec) },
            onDeleteMedicalRecord = { rec -> viewModel.deleteRecord(rec) },
            onDeleteFastingRecord = { rec -> viewModel.deleteFastingRecord(rec) },
            onDeleteSholatRecord = { rec -> viewModel.deleteSholatRecord(rec) },
            onDeletePelanggaranRecord = { rec ->
                viewModel.deletePelanggaranRecord(rec) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onLinkPelanggaranToKonseling = { rec ->
                viewModel.linkPelanggaranToKonseling(rec) { _, msg, _ ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            isUploadingPhoto = isUploadingStudentPhoto,
            onUploadStudentPhoto = if (!canEditDetailStudent) null else { target, uri, cb ->
                viewModel.uploadStudentProfilePhoto(target, uri, cb)
            },
            onRemoveStudentPhoto = if (!canEditDetailStudent) null else { target, cb ->
                viewModel.removeStudentProfilePhoto(target, cb)
            },
            onDismiss = { modalState.visitStudentForDetail = null }
        )
    }

    if (modalState.showPilihAnakAsuhSheet) {
        PilihAnakAsuhSheet(
            students = students,
            currentWaliDisplayName = waliName,
            isStudentClaimedByCurrentWali = { viewModel.isStudentClaimedByCurrentWali(it) },
            isStudentClaimedByOtherWali = { viewModel.isStudentClaimedByOtherWali(it) },
            canReleaseStudent = { viewModel.canCurrentUserReleaseStudent(it) },
            onClaimStudents = { selectedList ->
                viewModel.claimStudentsForCurrentWali(selectedList) { claimed, skipped ->
                    val msg = if (isEn) {
                        "Claimed $claimed student(s)" + if (skipped > 0) ", $skipped already assigned." else "!"
                    } else {
                        "$claimed anak asuh dipilih & kartu akses dibuat!" + if (skipped > 0) " ($skipped sudah memiliki Wali Utama)" else ""
                    }
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onReleaseStudent = { st ->
                viewModel.releaseStudentClaim(st) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { modalState.showPilihAnakAsuhSheet = false },
            incomingTandemBundles = incomingTandemBundles,
            waliAccounts = waliAccounts,
            currentUsername = currentUsername,
            isStudentPrimaryWali = { viewModel.isStudentPrimaryWali(it) },
            isStudentTandemWali = { viewModel.isStudentTandemWali(it) },
            hasPendingTandemRequest = { viewModel.hasPendingTandemRequestByCurrentWali(it) },
            onRequestTandemJoin = { selectedList ->
                viewModel.requestTandemJoinForStudents(selectedList) { _, _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }
            },
            onCancelTandemRequest = { st ->
                viewModel.cancelTandemRequest(st) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onApproveTandemBundle = { reqUser, reqName, approvedIds, allIds ->
                viewModel.approveTandemRequestBundle(
                    requesterUsername = reqUser,
                    requesterName = reqName,
                    approvedStudentIds = approvedIds,
                    allBundleStudentIds = allIds
                ) { _, _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }
            },
            onRejectTandemBundle = { reqUser, reqName, allIds ->
                viewModel.rejectTandemRequestBundle(
                    requesterUsername = reqUser,
                    requesterName = reqName,
                    studentIds = allIds
                ) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onInviteTandemWaliBatch = { targetWali, targetStudents ->
                viewModel.inviteTandemWaliBatch(
                    targetWali = targetWali,
                    studentsList = targetStudents
                ) { _, _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }
            },
            onRemoveTandemMember = { st, memberUser, memberName ->
                viewModel.removeTandemMember(st, memberUser, memberName) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onPromoteTandemToPrimary = { st, memberUser, memberName ->
                viewModel.promoteTandemToPrimary(st, memberUser, memberName) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }
            }
        )
    }

    if (modalState.showKartuAksesOrtuSheet) {
        KartuAksesOrangTuaSheet(
            students = students,
            parentAccessLinks = parentAccessLinks,
            schoolProfile = schoolProfile,
            isStudentClaimedByCurrentWali = { viewModel.isStudentClaimedByCurrentWali(it) },
            isPrimaryWaliForStudent = { viewModel.isStudentPrimaryWali(it) },
            isAdmin = isAdminUser || isAnakAdminSekolah,
            onOpenPilihAnakAsuh = {
                modalState.showKartuAksesOrtuSheet = false
                modalState.showPilihAnakAsuhSheet = true
            },
            onGenerateAccessCard = { st ->
                viewModel.ensureParentAccessLinkForStudent(st) {
                    Toast.makeText(
                        context,
                        if (isEn) "Parent access card ready for ${st.name}!" else "Kartu akses orang tua untuk ${st.name} siap!",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onResetPassword = { link ->
                viewModel.resetParentAccessPassword(link) { newPass ->
                    Toast.makeText(
                        context,
                        if (isEn) "New password generated: $newPass" else "Password baru dibuat: $newPass",
                        Toast.LENGTH_SHORT
                    ).show()
                }
            },
            onEditStudentProfile = { st ->
                modalState.studentToEditParentPhone = st
            },
            onApproveDeleteParentAccount = { link ->
                viewModel.approveAndDeleteParentAccount(link) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                }
            },
            onRejectDeleteParentAccount = { link ->
                viewModel.rejectParentAccountDeletion(link) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { modalState.showKartuAksesOrtuSheet = false }
        )
    }

    if (modalState.showPilihanAksesOrtuSheet) {
        PilihanAksesOrangTuaSheet(
            students = students,
            parentAccessLinks = parentAccessLinks,
            isStudentClaimedByCurrentWali = { viewModel.isStudentClaimedByCurrentWali(it) },
            isAdmin = isAdminUser,
            onOpenPilihAnakAsuh = {
                modalState.showPilihanAksesOrtuSheet = false
                modalState.showPilihAnakAsuhSheet = true
            },
            onEnsureAccessLink = { st ->
                viewModel.ensureParentAccessLinkForStudent(st)
            },
            onUpdatePermissions = { link, canMengaji, canMedical, canFasting, canHaid, canProfile, canTabungan, canSholat ->
                viewModel.updateParentAccessPermissions(
                    link = link,
                    canMengaji = canMengaji,
                    canMedical = canMedical,
                    canFasting = canFasting,
                    canHaid = canHaid,
                    canProfile = canProfile,
                    canTabungan = canTabungan,
                    canSholat = canSholat
                )
            },
            baselineAssessments = studentBaselineAssessments,
            onToggleBaselineAccess = { stId, unlocked ->
                viewModel.setStudentBaselineAccess(stId, unlocked) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onBulkToggleBaselineAccess = { ids, unlocked ->
                viewModel.setBulkStudentBaselineAccess(ids, unlocked) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { modalState.showPilihanAksesOrtuSheet = false }
        )
    }

    if (modalState.showPesanOrtuSheet) {
        LaunchedEffect(Unit) {
            viewModel.syncParentRelationsQuietly()
        }
        PesanOrangTuaSheet(
            students = students,
            parentMessages = parentMessages,
            isStudentClaimedByCurrentWali = { viewModel.isStudentClaimedByCurrentWali(it) },
            isAdmin = isAdminUser,
            initialSelectedStudent = modalState.selectedParentChatStudent,
            onOpenPilihAnakAsuh = {
                modalState.showPesanOrtuSheet = false
                modalState.showPilihAnakAsuhSheet = true
            },
            onSendMessage = { st, content ->
                viewModel.sendParentMessage(st, content, "WALI")
            },
            onMarkRead = { stId ->
                viewModel.markParentMessagesAsRead(stId, "WALI")
            },
            onDeleteMessage = { msg ->
                viewModel.deleteParentMessage(msg)
            },
            localSavesByMessageId = chatLocalSavesByMsgId,
            autoSaveMediaEnabled = chatAutoSaveMediaEnabled,
            isSendingPhoto = isSendingChatPhoto,
            isSavingMedia = isSavingChatMedia,
            onToggleAutoSaveMedia = { enabled ->
                viewModel.setChatAutoSaveMediaEnabled(enabled)
            },
            onSendPhotoMessage = { st, uri, caption ->
                viewModel.sendParentMessageWithPhoto(st, uri, caption, "WALI") { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onSavePhotoToGallery = { msg, silent ->
                viewModel.saveChatPhotoToDevice(msg, "WALI", silentAuto = silent) { _, feedback ->
                    if (!silent) {
                        Toast.makeText(context, feedback, Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onPurgeServerMedia = { msg ->
                viewModel.purgeChatPhotoServerMediaNow(msg) { _, feedback ->
                    Toast.makeText(context, feedback, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = {
                modalState.showPesanOrtuSheet = false
                modalState.selectedParentChatStudent = null
            }
        )
    }

    if (modalState.showHarapanOrtuSheet) {
        LaunchedEffect(Unit) {
            viewModel.syncParentRelationsQuietly()
        }
        HarapanOrangTuaSheet(
            students = students,
            parentExpectations = parentExpectations,
            isStudentClaimedByCurrentWali = { viewModel.isStudentClaimedByCurrentWali(it) },
            isAdmin = isAdminUser,
            onOpenPilihAnakAsuh = {
                modalState.showHarapanOrtuSheet = false
                modalState.showPilihAnakAsuhSheet = true
            },
            onMarkReadByWali = { stId ->
                viewModel.markParentExpectationsReadByWali(stId)
            },
            onSaveFollowUpNote = { expectation, note ->
                viewModel.saveWaliExpectationFollowUp(expectation, note) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onOpenChatWithStudent = { st ->
                modalState.showHarapanOrtuSheet = false
                modalState.selectedParentChatStudent = st
                modalState.showPesanOrtuSheet = true
            },
            onDismiss = { modalState.showHarapanOrtuSheet = false }
        )
    }

    if (modalState.showWaliGallerySheet) {
        val canManageSchoolGallery = isAdminUser || isAnakAdminSekolah
        val targetStudentsForGallery = remember(myFosterStudents, students, canManageSchoolGallery) {
            if (canManageSchoolGallery && myFosterStudents.isEmpty()) students else myFosterStudents
        }
        WaliGallerySheet(
            posts = waliGalleryPosts,
            myStudents = targetStudentsForGallery,
            currentWaliUsername = currentUsername.orEmpty(),
            currentWaliName = waliName,
            isAdminOrSuper = canManageSchoolGallery,
            isPublishing = isPublishingGalleryPost,
            uploadProgress = galleryUploadProgress,
            onPublishPosts = { imageUris, caption, activityTag, targetScope, selectedStudentIds, retentionDays, onDone ->
                viewModel.publishWaliGalleryPosts(
                    imageUris = imageUris,
                    caption = caption,
                    activityTag = activityTag,
                    targetScope = targetScope,
                    selectedStudentIds = selectedStudentIds,
                    retentionDays = retentionDays,
                    onResult = onDone
                )
            },
            onPurgeServerMedia = { post, onDone ->
                viewModel.purgeWaliGalleryServerMediaNow(post, onDone)
            },
            onDeletePost = { post, onDone ->
                viewModel.deleteWaliGalleryPost(post, onDone)
            },
            onDismiss = { modalState.showWaliGallerySheet = false }
        )
    }

    modalState.studentToEditParentPhone?.let { editingStudent ->
        AddStudentDialog(
            initialStudent = editingStudent,
            activeSchoolId = schoolProfile.tenantCode.ifBlank { "SRT1-KDR" },
            onDismiss = { modalState.studentToEditParentPhone = null },
            onConfirmStudentWithPhoto = { updated, pickedPhotoUri, removePhoto ->
                viewModel.updateStudent(updated) {
                    Toast.makeText(
                        context,
                        if (isEn) "Profile & parent phone updated!" else "Profil & No. HP orang tua diperbarui!",
                        Toast.LENGTH_SHORT
                    ).show()
                    when {
                        pickedPhotoUri != null -> {
                            viewModel.uploadStudentProfilePhoto(updated, pickedPhotoUri) { _, msg ->
                                Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                            }
                        }
                        removePhoto -> {
                            viewModel.removeStudentProfilePhoto(updated)
                        }
                    }
                }
                modalState.studentToEditParentPhone = null
            }
        )
    }

    if (showLayoutEditorSheet && isAnakSuperAdmin) {
        DashboardLayoutEditorSheet(
            currentOrder = dashboardIconOrder,
            isSaving = isSavingDashboardLayout,
            onDismiss = onDismissLayoutEditor,
            onSave = { newOrder ->
                viewModel.saveDashboardIconOrder(newOrder) { success, message ->
                    Toast.makeText(
                        context,
                        message,
                        if (success) Toast.LENGTH_SHORT else Toast.LENGTH_LONG
                    ).show()
                    if (success) {
                        onDismissLayoutEditor()
                    }
                }
            },
            onResetDefault = {
                viewModel.resetDashboardIconOrder { success, message ->
                    Toast.makeText(
                        context,
                        message,
                        if (success) Toast.LENGTH_SHORT else Toast.LENGTH_LONG
                    ).show()
                }
            }
        )
    }

    if (showBannerEditorSheet && isAnakSuperAdmin) {
        DashboardBannerEditorSheet(
            currentConfig = dashboardBannerConfig,
            isSaving = isSavingDashboardBanner,
            isUploadingImage = isUploadingBannerImage,
            onUploadImage = { uri, bannerId, title, onResult ->
                viewModel.uploadBannerImageToCloud(uri, bannerId, title, onResult)
            },
            onDismiss = onDismissBannerEditor,
            onSave = { newConfig ->
                viewModel.saveDashboardBannerConfig(newConfig) { success, message ->
                    Toast.makeText(
                        context,
                        message,
                        if (success) Toast.LENGTH_SHORT else Toast.LENGTH_LONG
                    ).show()
                    if (success) {
                        onDismissBannerEditor()
                    }
                }
            }
        )
    }
}

@Composable
private fun DashboardTabunganModalsHost(
    viewModel: HealthViewModel,
    modalState: DashboardModalState,
    waliName: String,
    isAnakSuperAdmin: Boolean,
    schoolProfile: com.example.data.model.SchoolProfile,
    students: List<ChildStudent>,
    myFosterStudents: List<ChildStudent>,
    readyTabunganSummaryPdf: File?,
    onClearReadyTabunganSummaryPdf: () -> Unit
) {
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()
    val isEn = LocalAppStrings.current.isEnglish
    val tabunganTransactions by viewModel.tabunganTransactions.collectAsStateWithLifecycle()
    val tabunganLogs by viewModel.tabunganLogs.collectAsStateWithLifecycle()
    val tabunganGuestStudents by viewModel.tabunganGuestStudents.collectAsStateWithLifecycle()

    if (modalState.showInputTabunganDialog) {
        InputTabunganDialog(
            claimedStudents = myFosterStudents,
            allStudents = students,
            guestStudents = tabunganGuestStudents,
            transactions = tabunganTransactions,
            defaultType = modalState.inputTabunganDefaultType,
            initialStudent = modalState.inputTabunganTargetStudent,
            txToEdit = modalState.tabunganTxToEdit,
            isAnakSuperAdmin = isAnakSuperAdmin,
            onOpenPilihAnakAsuh = { modalState.showPilihAnakAsuhSheet = true },
            onSaveWithProof = { targetStudent, txType, amount, title, notes, transactionDate, existingTx, proofPath, clearProof, shareToWa ->
                var savedTransaction: com.example.data.model.TabunganTransaction? = null
                val onDone: (Boolean, String) -> Unit = { ok, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    if (ok) {
                        modalState.showInputTabunganDialog = false
                        modalState.inputTabunganTargetStudent = null
                        modalState.tabunganTxToEdit = null
                        val txForShare = savedTransaction
                        if (shareToWa && txForShare != null) {
                            coroutineScope.launch {
                                val updatedList = tabunganTransactions
                                    .filter { com.example.data.model.TabunganHelper.matchesStudent(it, targetStudent) }
                                    .let { list ->
                                        if (list.any { it.id == txForShare.id }) {
                                            list.map { if (it.id == txForShare.id) txForShare else it }
                                        } else {
                                            list + txForShare
                                        }
                                    }
                                val newBalance = com.example.data.model.TabunganHelper
                                    .computeSummaryForStudent(updatedList, targetStudent)
                                    .balance
                                val okWa = com.example.util.TabunganProofHelper.shareTransactionToWhatsApp(
                                    context = context,
                                    tx = txForShare,
                                    currentBalance = newBalance,
                                    schoolName = schoolProfile.schoolName,
                                    parentContactHint = targetStudent.parentPhone.ifBlank { targetStudent.emergencyContact },
                                    isEn = isEn
                                )
                                if (!okWa) {
                                    Toast.makeText(
                                        context,
                                        if (isEn) "WhatsApp not found on device" else "Aplikasi WhatsApp / berbagi tidak ditemukan",
                                        Toast.LENGTH_SHORT
                                    ).show()
                                }
                            }
                        }
                    }
                }
                if (existingTx != null) {
                    viewModel.editTabunganTransaction(
                        existingTx = existingTx,
                        transactionType = txType,
                        amount = amount,
                        title = title,
                        notes = notes,
                        transactionDate = transactionDate,
                        proofPhotoLocalPath = proofPath,
                        clearProofPhoto = clearProof,
                        onSavedTx = { savedTransaction = it },
                        onResult = onDone
                    )
                } else {
                    viewModel.saveTabunganTransaction(
                        student = targetStudent,
                        transactionType = txType,
                        amount = amount,
                        title = title,
                        notes = notes,
                        transactionDate = transactionDate,
                        proofPhotoLocalPath = proofPath,
                        onSavedTx = { savedTransaction = it },
                        onResult = onDone
                    )
                }
            },
            onDismiss = {
                modalState.showInputTabunganDialog = false
                modalState.inputTabunganTargetStudent = null
                modalState.tabunganTxToEdit = null
            }
        )
    }

    if (modalState.showTabunganStudentListSheet) {
        TabunganStudentListSheet(
            claimedStudents = myFosterStudents,
            allStudents = students,
            transactions = tabunganTransactions,
            isAnakSuperAdmin = isAnakSuperAdmin,
            onSelectStudent = { selectedSt ->
                modalState.showTabunganStudentListSheet = false
                modalState.tabunganStudentForDetail = selectedSt
            },
            onQuickDeposit = { selectedSt ->
                modalState.tabunganTxToEdit = null
                modalState.inputTabunganDefaultType = TabunganHelper.TYPE_IN
                modalState.inputTabunganTargetStudent = selectedSt
                modalState.showInputTabunganDialog = true
            },
            onOpenPilihAnakAsuh = { modalState.showPilihAnakAsuhSheet = true },
            onDismiss = { modalState.showTabunganStudentListSheet = false },
            guestStudents = tabunganGuestStudents,
            onOpenAddGuestStudent = {
                modalState.showAddTabunganGuestStudentSheet = true
            },
            onRequestRemoveGuestStudent = { guestSt ->
                modalState.tabunganGuestStudentToRemove = guestSt
            }
        )
    }

    modalState.tabunganStudentForDetail?.let { detailStudent ->
        val studentTxs = remember(tabunganTransactions, detailStudent) {
            tabunganTransactions.filter { TabunganHelper.matchesStudent(it, detailStudent) }
        }
        val studentTxIds = remember(studentTxs) { studentTxs.map { it.id }.toSet() }
        val studentLogs = remember(tabunganLogs, detailStudent, studentTxIds) {
            tabunganLogs.filter { log ->
                (detailStudent.id > 0L && log.studentId == detailStudent.id) ||
                    (log.transactionId > 0L && log.transactionId in studentTxIds) ||
                    (log.studentId <= 0L && log.studentName.equals(detailStudent.name, ignoreCase = true))
            }
        }
        TabunganStudentDetailSheet(
            student = detailStudent,
            studentTransactions = studentTxs,
            studentLogs = studentLogs,
            waliName = waliName,
            schoolProfile = schoolProfile,
            onQuickInput = { type ->
                modalState.tabunganTxToEdit = null
                modalState.inputTabunganDefaultType = type
                modalState.inputTabunganTargetStudent = detailStudent
                modalState.showInputTabunganDialog = true
            },
            onEditTransaction = { tx ->
                modalState.tabunganTxToEdit = tx
                modalState.inputTabunganDefaultType = tx.transactionType
                modalState.inputTabunganTargetStudent = detailStudent
                modalState.showInputTabunganDialog = true
            },
            onCancelTransaction = { tx, reason ->
                viewModel.cancelTabunganTransaction(tx, reason) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDeleteTransaction = { tx ->
                viewModel.deleteTabunganTransaction(tx) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { modalState.tabunganStudentForDetail = null }
        )
    }

    if (modalState.showTabunganHistoryLogsSheet) {
        val summaryStudents = remember(myFosterStudents, tabunganGuestStudents, students, tabunganTransactions) {
            TabunganHelper.buildSummaryStudents(
                myFosterStudents = myFosterStudents,
                allStudents = students,
                transactions = tabunganTransactions,
                guestStudents = tabunganGuestStudents
            )
        }
        TabunganHistoryLogsSheet(
            transactions = tabunganTransactions,
            logs = tabunganLogs,
            studentsForSummary = summaryStudents,
            waliName = waliName,
            schoolProfile = schoolProfile,
            initialTab = modalState.tabunganHistoryInitialTab,
            onOpenStudentById = { studentId ->
                val target = TabunganHelper.resolveStudentByIdOrFallback(
                    studentId = studentId,
                    myFosterStudents = myFosterStudents,
                    allStudents = students,
                    transactions = tabunganTransactions,
                    logs = tabunganLogs
                )
                if (target != null) {
                    modalState.showTabunganHistoryLogsSheet = false
                    modalState.tabunganStudentForDetail = target
                }
            },
            onEditTransaction = { tx ->
                val target = TabunganHelper.resolveStudentByIdOrFallback(
                    studentId = tx.studentId,
                    myFosterStudents = myFosterStudents,
                    allStudents = students,
                    transactions = tabunganTransactions,
                    logs = tabunganLogs
                )
                modalState.tabunganTxToEdit = tx
                modalState.inputTabunganDefaultType = tx.transactionType
                modalState.inputTabunganTargetStudent = target
                modalState.showInputTabunganDialog = true
            },
            onCancelTransaction = { tx, reason ->
                viewModel.cancelTabunganTransaction(tx, reason) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDeleteTransaction = { tx ->
                viewModel.deleteTabunganTransaction(tx) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { modalState.showTabunganHistoryLogsSheet = false }
        )
    }

    readyTabunganSummaryPdf?.let { file ->
        AlertDialog(
            onDismissRequest = onClearReadyTabunganSummaryPdf,
            title = { Text(if (isEn) "Savings Recap PDF Ready" else "PDF Rekap Tabungan Siap") },
            text = {
                Text(
                    if (isEn) "Choose to open the private savings recap PDF or share it."
                    else "Pilih untuk membuka atau membagikan laporan PDF saldo tabungan anak binaan."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearReadyTabunganSummaryPdf()
                        PdfReportGenerator.openPdfFile(context, file)
                    }
                ) {
                    Text(if (isEn) "Open PDF" else "Buka PDF")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onClearReadyTabunganSummaryPdf()
                        PdfReportGenerator.shareFastingPdf(
                            context = context,
                            pdfFile = file,
                            subject = if (isEn) "Private Savings Recap" else "Rekap Tabungan Anak Binaan",
                            text = if (isEn) "Attached is the private student savings balance recap PDF." else "Terlampir rekap saldo tabungan pribadi wali asuh."
                        )
                    }
                ) {
                    Text(if (isEn) "Share PDF" else "Bagikan")
                }
            }
        )
    }

    if (modalState.showAddTabunganGuestStudentSheet) {
        AddTabunganGuestStudentSheet(
            allStudents = students,
            claimedStudents = myFosterStudents,
            guestStudents = tabunganGuestStudents,
            onAddGuestStudent = { pickedStudent ->
                viewModel.addTabunganGuestSaver(pickedStudent)
                modalState.showAddTabunganGuestStudentSheet = false
                Toast.makeText(
                    context,
                    if (isEn) {
                        "${pickedStudent.name} added to your savings participants."
                    } else {
                        "${pickedStudent.name} ditambahkan ke daftar penabung titipan."
                    },
                    Toast.LENGTH_SHORT
                ).show()
            },
            onDismiss = { modalState.showAddTabunganGuestStudentSheet = false }
        )
    }

    modalState.tabunganGuestStudentToRemove?.let { guestToRemove ->
        RemoveTabunganGuestStudentDialog(
            student = guestToRemove,
            transactions = tabunganTransactions,
            onConfirmRemove = { st ->
                viewModel.removeTabunganGuestSaver(st)
                modalState.tabunganGuestStudentToRemove = null
                Toast.makeText(
                    context,
                    if (isEn) {
                        "${st.name} removed from your savings participants."
                    } else {
                        "${st.name} dihapus dari daftar penabung titipan."
                    },
                    Toast.LENGTH_SHORT
                ).show()
            },
            onOpenWithdrawToZero = { st ->
                modalState.tabunganGuestStudentToRemove = null
                modalState.tabunganTxToEdit = null
                modalState.inputTabunganDefaultType = TabunganHelper.TYPE_OUT
                modalState.inputTabunganTargetStudent = st
                modalState.showInputTabunganDialog = true
            },
            onDismiss = { modalState.tabunganGuestStudentToRemove = null }
        )
    }
}

@Composable
private fun DashboardChristianModalsHost(
    viewModel: HealthViewModel,
    modalState: DashboardModalState,
    currentUsername: String?,
    waliName: String,
    isAdminUser: Boolean,
    schoolProfile: com.example.data.model.SchoolProfile,
    students: List<ChildStudent>,
    christianWorshipRecords: List<ChristianWorshipRecord>,
    isSavingChristianWorship: Boolean
) {
    val context = LocalContext.current
    val christianStudents = remember(students) {
        students.filter { StudentReligionHelper.isChristian(it) }
            .distinctBy { it.id }
    }

    if (modalState.showClaimChristianSheet) {
        ClaimChristianStudentsSheet(
            students = students,
            canManageClaim = isAdminUser,
            currentUsername = currentUsername,
            currentWaliName = waliName,
            onClaimStudents = { picked, markChristian ->
                viewModel.claimStudentsChristianReligion(picked, markChristian) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { modalState.showClaimChristianSheet = false }
        )
    }

    if (modalState.showInputChristianWorshipDialog) {
        InputChristianWorshipDialog(
            christianStudents = christianStudents,
            initialTab = modalState.christianInputInitialTab,
            defaultActivityType = modalState.christianInputDefaultType,
            targetStudent = modalState.christianInputTargetStudent,
            isSaving = isSavingChristianWorship,
            canManageClaim = isAdminUser,
            onOpenClaimChristian = {
                modalState.showInputChristianWorshipDialog = false
                modalState.showClaimChristianSheet = true
            },
            onSaveTaggedPhotos = { pickedStudents, activityType, activityDate, title, notes, imageUris ->
                viewModel.saveChristianWorshipActivities(
                    students = pickedStudents,
                    activityType = activityType,
                    activityDate = activityDate,
                    title = title,
                    notes = notes,
                    imageUris = imageUris
                ) { ok, msg, _ ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    if (ok) modalState.showInputChristianWorshipDialog = false
                }
            },
            onSaveBatch = { pickedStudents, activityType, activityDate, title, notes ->
                viewModel.saveChristianWorshipBatch(
                    students = pickedStudents,
                    activityType = activityType,
                    activityDate = activityDate,
                    title = title,
                    notes = notes
                ) { savedCount, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    if (savedCount > 0) modalState.showInputChristianWorshipDialog = false
                }
            },
            onDismiss = {
                modalState.showInputChristianWorshipDialog = false
                modalState.christianInputTargetStudent = null
            }
        )
    }

    if (modalState.showChristianReportSheet) {
        ChristianWorshipReportSheet(
            christianStudents = christianStudents,
            records = christianWorshipRecords,
            schoolProfile = schoolProfile,
            waliName = waliName,
            initialTab = modalState.christianReportInitialTab,
            onDeleteRecord = { record ->
                viewModel.deleteChristianWorshipRecord(record) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { modalState.showChristianReportSheet = false }
        )
    }

    if (modalState.showSundayChurchSheet) {
        SundayChurchScheduleSheet(
            christianStudents = christianStudents,
            records = christianWorshipRecords,
            waliName = waliName,
            onQuickMarkChurch = { student, churchName, notes ->
                viewModel.saveChristianWorshipActivity(
                    student = student,
                    activityType = ChristianWorshipRecord.TYPE_KE_GEREJA,
                    activityDate = System.currentTimeMillis(),
                    title = churchName,
                    notes = notes,
                    imageUri = null
                ) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { modalState.showSundayChurchSheet = false }
        )
    }
}

@Composable
internal fun DashboardBibleModalsHost(
    viewModel: HealthViewModel,
    modalState: DashboardModalState,
    isEn: Boolean,
    useDialogWindow: Boolean = false
) {
    if (!modalState.showBibleSheet) return
    val bibleBookmarks by viewModel.bibleBookmarks.collectAsStateWithLifecycle()
    val bibleNotes by viewModel.bibleNotes.collectAsStateWithLifecycle()
    com.example.ui.dialogs.BibleReaderSheet(
        bookmarks = bibleBookmarks,
        notes = bibleNotes,
        initialEnglish = isEn,
        useDialogWindow = useDialogWindow,
        onSyncRequested = { viewModel.syncBibleOnlineQuietly() },
        onToggleBookmark = { bookId, chapter, verse, textId, textEn, color, onResult ->
            viewModel.toggleBibleBookmark(
                bookId = bookId,
                chapter = chapter,
                verse = verse,
                verseTextId = textId,
                verseTextEn = textEn,
                highlightColor = color,
                onResult = onResult
            )
        },
        onDeleteBookmark = { bm, onResult ->
            viewModel.deleteBibleBookmark(bm, onResult)
        },
        onSaveNote = { existingNote, bookId, chapter, verse, title, content, tag, onResult ->
            viewModel.saveBibleNote(
                existingNote = existingNote,
                bookId = bookId,
                chapter = chapter,
                verse = verse,
                title = title,
                content = content,
                categoryTag = tag,
                onResult = onResult
            )
        },
        onDeleteNote = { note, onResult ->
            viewModel.deleteBibleNote(note, onResult)
        },
        onDismiss = { modalState.showBibleSheet = false }
    )
}

@Composable
private fun DashboardHinduModalsHost(
    viewModel: HealthViewModel,
    modalState: DashboardModalState,
    currentUsername: String?,
    waliName: String,
    isAdminUser: Boolean,
    schoolProfile: com.example.data.model.SchoolProfile,
    students: List<ChildStudent>,
    hinduWorshipRecords: List<HinduWorshipRecord>,
    isSavingHinduWorship: Boolean
) {
    val context = LocalContext.current
    val hinduStudents = remember(students) {
        students.filter { StudentReligionHelper.isHindu(it) }
            .distinctBy { it.id }
    }

    if (modalState.showClaimHinduSheet) {
        ClaimHinduStudentsSheet(
            students = students,
            canManageClaim = isAdminUser,
            currentUsername = currentUsername,
            currentWaliName = waliName,
            onClaimStudents = { picked, markHindu ->
                viewModel.claimStudentsHinduReligion(picked, markHindu) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { modalState.showClaimHinduSheet = false }
        )
    }

    if (modalState.showInputHinduWorshipDialog) {
        InputHinduWorshipDialog(
            hinduStudents = hinduStudents,
            initialTab = modalState.hinduInputInitialTab,
            defaultActivityType = modalState.hinduInputDefaultType,
            targetStudent = modalState.hinduInputTargetStudent,
            isSaving = isSavingHinduWorship,
            canManageClaim = isAdminUser,
            onOpenClaimHindu = {
                modalState.showInputHinduWorshipDialog = false
                modalState.showClaimHinduSheet = true
            },
            onOpenScripture = {
                modalState.showHinduScriptureSheet = true
            },
            onSaveTaggedPhotos = { pickedStudents, activityType, activityDate, title, notes, imageUris ->
                viewModel.saveHinduWorshipActivities(
                    students = pickedStudents,
                    activityType = activityType,
                    activityDate = activityDate,
                    title = title,
                    notes = notes,
                    imageUris = imageUris
                ) { ok, msg, _ ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    if (ok) modalState.showInputHinduWorshipDialog = false
                }
            },
            onSaveBatch = { pickedStudents, activityType, activityDate, title, notes ->
                viewModel.saveHinduWorshipBatch(
                    students = pickedStudents,
                    activityType = activityType,
                    activityDate = activityDate,
                    title = title,
                    notes = notes
                ) { savedCount, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    if (savedCount > 0) modalState.showInputHinduWorshipDialog = false
                }
            },
            onDismiss = {
                modalState.showInputHinduWorshipDialog = false
                modalState.hinduInputTargetStudent = null
            }
        )
    }

    if (modalState.showHinduReportSheet) {
        HinduWorshipReportSheet(
            hinduStudents = hinduStudents,
            records = hinduWorshipRecords,
            schoolProfile = schoolProfile,
            waliName = waliName,
            initialTab = modalState.hinduReportInitialTab,
            onDeleteRecord = { record ->
                viewModel.deleteHinduWorshipRecord(record) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { modalState.showHinduReportSheet = false }
        )
    }
}

@Composable
internal fun DashboardHinduScriptureModalsHost(
    viewModel: HealthViewModel,
    modalState: DashboardModalState,
    isEn: Boolean,
    useDialogWindow: Boolean = false
) {
    if (!modalState.showHinduScriptureSheet) return
    val bookmarks by viewModel.hinduBookmarks.collectAsStateWithLifecycle()
    val notes by viewModel.hinduNotes.collectAsStateWithLifecycle()
    HinduScriptureSheet(
        bookmarks = bookmarks,
        notes = notes,
        initialEnglish = isEn,
        useDialogWindow = useDialogWindow,
        onToggleBookmark = { sectionKey, chapterNumber, slokaNumber, title, sanskritText, translationId, translationEn, onResult ->
            viewModel.toggleHinduBookmark(
                sectionKey = sectionKey,
                chapterNumber = chapterNumber,
                slokaNumber = slokaNumber,
                title = title,
                sanskritText = sanskritText,
                translationId = translationId,
                translationEn = translationEn,
                onResult = onResult
            )
        },
        onDeleteBookmark = { bm, onResult ->
            viewModel.deleteHinduBookmark(bm, onResult)
        },
        onSaveNote = { existingNote, referenceLabel, title, content, categoryTag, onResult ->
            viewModel.saveHinduNote(
                existingNote = existingNote,
                referenceLabel = referenceLabel,
                title = title,
                content = content,
                categoryTag = categoryTag,
                onResult = onResult
            )
        },
        onDeleteNote = { note, onResult ->
            viewModel.deleteHinduNote(note, onResult)
        },
        onDismiss = { modalState.showHinduScriptureSheet = false }
    )
}

@Composable
internal fun DashboardQuranModalsHost(
    modalState: DashboardModalState,
    isEn: Boolean
) {
    if (!modalState.showQuranSheet) return
    val context = LocalContext.current
    com.example.ui.dialogs.QuranReaderSheet(
        initialEnglish = isEn,
        onRecordToMengaji = { surah, ayah ->
            modalState.showQuranSheet = false
            modalState.mengajiTargetStudent = null
            modalState.mengajiRecordToEdit = null
            modalState.showInputMengajiDialog = true
            Toast.makeText(
                context,
                if (isEn) {
                    "Ready to record Mengaji for ${surah.nameLatin} Ayah $ayah"
                } else {
                    "Siap mencatat setoran ${surah.nameLatin} Ayat $ayah"
                },
                Toast.LENGTH_SHORT
            ).show()
        },
        onDismiss = { modalState.showQuranSheet = false }
    )
}

@Composable
internal fun DashboardAlatModalsHost(
    viewModel: HealthViewModel,
    modalState: DashboardModalState,
    waliName: String,
    isEn: Boolean
) {
    if (!modalState.showCamScannerSheet &&
        !modalState.showPdfMergerSheet &&
        !modalState.showPdfCompressSheet &&
        !modalState.showPdfSplitSheet &&
        !modalState.showPdfToImagesSheet &&
        !modalState.showImagesToPdfSheet &&
        !modalState.showPdfSignSheet &&
        !modalState.showTimestampPhotoSheet &&
        !modalState.showPhotoCollageSheet &&
        !modalState.showPhotoCompressSheet &&
        !modalState.showOcrTextSheet &&
        !modalState.showQrUtilitySheet &&
        !modalState.showAgeBmiCalcSheet
    ) return
    val camScanRecords by viewModel.camScanRecords.collectAsStateWithLifecycle()
    if (modalState.showCamScannerSheet) {
        com.example.ui.dialogs.CamScannerSheet(
            records = camScanRecords,
            ownerRole = com.example.data.model.CamScanRecord.ROLE_WALI,
            ownerLabel = waliName.ifBlank { "Wali Asuh" },
            isEn = isEn,
            autoLaunchCamera = modalState.camScannerAutoLaunch,
            onSaveNewScan = { title, imageUris, mlkitPdfUri, role, label, onResult ->
                viewModel.saveNewCamScan(
                    title = title,
                    imageUris = imageUris,
                    mlkitPdfUri = mlkitPdfUri,
                    ownerRole = role,
                    ownerLabel = label,
                    onResult = onResult
                )
            },
            onAppendPages = { record, newUris, onResult ->
                viewModel.appendPagesToCamScan(record, newUris, onResult)
            },
            onRenameScan = { record, newTitle, onResult ->
                viewModel.renameCamScan(record, newTitle, onResult)
            },
            onRemovePage = { record, pageIdx, onResult ->
                viewModel.removePageFromCamScan(record, pageIdx, onResult)
            },
            onDeleteScan = { record, onResult ->
                viewModel.deleteCamScan(record, onResult)
            },
            onDismiss = {
                modalState.camScannerAutoLaunch = false
                modalState.showCamScannerSheet = false
            }
        )
    }
    if (modalState.showPdfMergerSheet) {
        com.example.ui.dialogs.PdfMergerSheet(
            camScanRecords = camScanRecords,
            isEn = isEn,
            onDismiss = { modalState.showPdfMergerSheet = false }
        )
    }
    if (modalState.showPdfCompressSheet) {
        com.example.ui.dialogs.PdfCompressSheet(
            camScanRecords = camScanRecords,
            isEn = isEn,
            onDismiss = { modalState.showPdfCompressSheet = false }
        )
    }
    if (modalState.showPdfSplitSheet) {
        com.example.ui.dialogs.PdfSplitOrganizeSheet(
            camScanRecords = camScanRecords,
            isEn = isEn,
            onDismiss = { modalState.showPdfSplitSheet = false }
        )
    }
    if (modalState.showPdfToImagesSheet) {
        com.example.ui.dialogs.PdfToImagesSheet(
            camScanRecords = camScanRecords,
            isEn = isEn,
            onDismiss = { modalState.showPdfToImagesSheet = false }
        )
    }
    if (modalState.showImagesToPdfSheet) {
        com.example.ui.dialogs.ImagesToPdfSheet(
            isEn = isEn,
            onDismiss = { modalState.showImagesToPdfSheet = false }
        )
    }
    if (modalState.showPdfSignSheet) {
        com.example.ui.dialogs.PdfSignSheet(
            camScanRecords = camScanRecords,
            defaultSignerName = waliName.ifBlank { "Wali Asuh" },
            isEn = isEn,
            onDismiss = { modalState.showPdfSignSheet = false }
        )
    }
    if (modalState.showTimestampPhotoSheet) {
        com.example.ui.dialogs.TimestampPhotoSheet(
            defaultLocationLabel = waliName.ifBlank { "Wali Asuh" },
            isEn = isEn,
            onDismiss = { modalState.showTimestampPhotoSheet = false }
        )
    }
    if (modalState.showPhotoCollageSheet) {
        com.example.ui.dialogs.PhotoCollageSheet(
            isEn = isEn,
            onDismiss = { modalState.showPhotoCollageSheet = false }
        )
    }
    if (modalState.showPhotoCompressSheet) {
        com.example.ui.dialogs.PhotoCompressSheet(
            isEn = isEn,
            onDismiss = { modalState.showPhotoCompressSheet = false }
        )
    }
    if (modalState.showOcrTextSheet) {
        com.example.ui.dialogs.OcrTextExtractorSheet(
            isEn = isEn,
            onDismiss = { modalState.showOcrTextSheet = false }
        )
    }
    if (modalState.showQrUtilitySheet) {
        com.example.ui.dialogs.QrUtilitySheet(
            isEn = isEn,
            onDismiss = { modalState.showQrUtilitySheet = false }
        )
    }
    if (modalState.showAgeBmiCalcSheet) {
        com.example.ui.dialogs.AgeBmiCalculatorSheet(
            isEn = isEn,
            onDismiss = { modalState.showAgeBmiCalcSheet = false }
        )
    }
}

@Composable
private fun DashboardKonselingAndSholatModalsHost(
    viewModel: HealthViewModel,
    modalState: DashboardModalState,
    waliName: String,
    currentUsername: String?,
    schoolProfile: com.example.data.model.SchoolProfile,
    students: List<ChildStudent>,
    myFosterStudents: List<ChildStudent>,
    konselingRecords: List<com.example.data.model.KonselingRecord>,
    konselingLogs: List<com.example.data.model.KonselingLog>,
    sholatRecords: List<com.example.data.model.SholatRecord>,
    activeHaidRecords: List<com.example.data.model.HaidRecord>,
    suciRecords: List<com.example.data.model.HaidRecord>,
    readyKonselingSummaryPdf: File?,
    onClearReadyKonselingSummaryPdf: () -> Unit
) {
    val context = LocalContext.current
    val isEn = LocalAppStrings.current.isEnglish

    // =====================================================================
    // MODUL KONSELING RAHASIA WALI ASUH (HANYA DILIHAT WALI BERSANGKUTAN)
    // =====================================================================
    if (modalState.showInputKonselingDialog) {
        InputKonselingDialog(
            claimedStudents = myFosterStudents,
            defaultEntryType = modalState.inputKonselingDefaultEntryType,
            initialStudent = modalState.inputKonselingTargetStudent,
            recordToEdit = modalState.konselingRecordToEdit,
            onOpenPilihAnakAsuh = {
                modalState.showInputKonselingDialog = false
                modalState.showPilihAnakAsuhSheet = true
            },
            onSave = { student, entryType, topic, urgencyLevel, moodLevel, title, summary, intervention, followUpPlan, followUpDate, sessionDate, markCompleted, photoPaths, photoUrls, existingRecord ->
                TopOnAdManager.onUserActionClick(context)
                if (existingRecord == null) {
                    viewModel.saveKonselingRecord(
                        student = student,
                        entryType = entryType,
                        topic = topic,
                        urgencyLevel = urgencyLevel,
                        moodLevel = moodLevel,
                        title = title,
                        summary = summary,
                        intervention = intervention,
                        followUpPlan = followUpPlan,
                        followUpDate = followUpDate,
                        sessionDate = sessionDate,
                        markCompleted = markCompleted,
                        photoPaths = photoPaths,
                        photoUrls = photoUrls
                    ) { ok, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        if (ok) {
                            modalState.showInputKonselingDialog = false
                            modalState.konselingRecordToEdit = null
                            modalState.inputKonselingTargetStudent = null
                        }
                    }
                } else {
                    viewModel.editKonselingRecord(
                        existingRecord = existingRecord,
                        entryType = entryType,
                        topic = topic,
                        urgencyLevel = urgencyLevel,
                        moodLevel = moodLevel,
                        title = title,
                        summary = summary,
                        intervention = intervention,
                        followUpPlan = followUpPlan,
                        followUpDate = followUpDate,
                        sessionDate = sessionDate,
                        markCompleted = markCompleted,
                        photoPaths = photoPaths,
                        photoUrls = photoUrls
                    ) { ok, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        if (ok) {
                            modalState.showInputKonselingDialog = false
                            modalState.konselingRecordToEdit = null
                            modalState.inputKonselingTargetStudent = null
                        }
                    }
                }
            },
            onSaveWithShare = { student, entryType, topic, urgencyLevel, moodLevel, title, summary, intervention, followUpPlan, followUpDate, sessionDate, markCompleted, photoPaths, photoUrls, shareWithTandem, existingRecord ->
                TopOnAdManager.onUserActionClick(context)
                if (existingRecord == null) {
                    viewModel.saveKonselingRecord(
                        student = student,
                        entryType = entryType,
                        topic = topic,
                        urgencyLevel = urgencyLevel,
                        moodLevel = moodLevel,
                        title = title,
                        summary = summary,
                        intervention = intervention,
                        followUpPlan = followUpPlan,
                        followUpDate = followUpDate,
                        sessionDate = sessionDate,
                        markCompleted = markCompleted,
                        photoPaths = photoPaths,
                        photoUrls = photoUrls,
                        shareWithTandem = shareWithTandem
                    ) { ok, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        if (ok) {
                            modalState.showInputKonselingDialog = false
                            modalState.konselingRecordToEdit = null
                            modalState.inputKonselingTargetStudent = null
                        }
                    }
                } else {
                    viewModel.editKonselingRecord(
                        existingRecord = existingRecord,
                        entryType = entryType,
                        topic = topic,
                        urgencyLevel = urgencyLevel,
                        moodLevel = moodLevel,
                        title = title,
                        summary = summary,
                        intervention = intervention,
                        followUpPlan = followUpPlan,
                        followUpDate = followUpDate,
                        sessionDate = sessionDate,
                        markCompleted = markCompleted,
                        photoPaths = photoPaths,
                        photoUrls = photoUrls,
                        shareWithTandem = shareWithTandem
                    ) { ok, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        if (ok) {
                            modalState.showInputKonselingDialog = false
                            modalState.konselingRecordToEdit = null
                            modalState.inputKonselingTargetStudent = null
                        }
                    }
                }
            },
            onDismiss = {
                modalState.showInputKonselingDialog = false
                modalState.konselingRecordToEdit = null
                modalState.inputKonselingTargetStudent = null
            }
        )
    }

    modalState.konselingStudentForDetail?.let { detailStudent ->
        val studentRecs = remember(konselingRecords, detailStudent) {
            konselingRecords.filter { KonselingHelper.matchesStudent(it, detailStudent) }
        }
        val studentRecIds = remember(studentRecs) { studentRecs.map { it.id }.toSet() }
        val studentLogItems = remember(konselingLogs, detailStudent, studentRecIds) {
            konselingLogs.filter {
                (detailStudent.id > 0L && it.studentId == detailStudent.id) ||
                    (it.recordId > 0L && it.recordId in studentRecIds) ||
                    (it.studentId <= 0L && it.studentName.equals(detailStudent.name, ignoreCase = true))
            }
        }
        KonselingStudentDetailSheet(
            student = detailStudent,
            studentRecords = studentRecs,
            studentLogs = studentLogItems,
            waliName = waliName,
            schoolProfile = schoolProfile,
            isRecordOwnedByCurrentWali = { rec ->
                com.example.data.model.KonselingHelper.matchesOwnerOnly(
                    ownerUsername = rec.ownerWaliUsername,
                    ownerName = rec.ownerWaliName,
                    currentUsername = currentUsername,
                    currentWaliName = waliName
                )
            },
            onQuickInput = { entryType ->
                modalState.konselingRecordToEdit = null
                modalState.inputKonselingDefaultEntryType = entryType
                modalState.inputKonselingTargetStudent = detailStudent
                modalState.showInputKonselingDialog = true
            },
            onEditRecord = { rec ->
                modalState.konselingRecordToEdit = rec
                modalState.inputKonselingDefaultEntryType = rec.entryType
                modalState.inputKonselingTargetStudent = detailStudent
                modalState.showInputKonselingDialog = true
            },
            onToggleStatus = { rec ->
                viewModel.toggleKonselingStatus(rec) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDeleteRecord = { rec ->
                viewModel.deleteKonselingRecord(rec) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { modalState.konselingStudentForDetail = null }
        )
    }

    if (modalState.showKonselingFollowUpSheet) {
        KonselingFollowUpSheet(
            records = konselingRecords,
            onOpenStudentById = { studentId ->
                val target = KonselingHelper.resolveStudentByIdOrFallback(
                    studentId = studentId,
                    myFosterStudents = myFosterStudents,
                    records = konselingRecords,
                    logs = konselingLogs
                )
                if (target != null) {
                    modalState.showKonselingFollowUpSheet = false
                    modalState.konselingStudentForDetail = target
                }
            },
            onToggleStatus = { rec ->
                viewModel.toggleKonselingStatus(rec) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { modalState.showKonselingFollowUpSheet = false }
        )
    }

    if (modalState.showKonselingHistoryLogsSheet) {
        KonselingHistoryLogsSheet(
            records = konselingRecords,
            logs = konselingLogs,
            studentsForSummary = myFosterStudents,
            waliName = waliName,
            schoolProfile = schoolProfile,
            initialTab = modalState.konselingHistoryInitialTab,
            isRecordOwnedByCurrentWali = { rec ->
                com.example.data.model.KonselingHelper.matchesOwnerOnly(
                    ownerUsername = rec.ownerWaliUsername,
                    ownerName = rec.ownerWaliName,
                    currentUsername = currentUsername,
                    currentWaliName = waliName
                )
            },
            onOpenStudentById = { studentId ->
                val target = KonselingHelper.resolveStudentByIdOrFallback(
                    studentId = studentId,
                    myFosterStudents = myFosterStudents,
                    records = konselingRecords,
                    logs = konselingLogs
                )
                if (target != null) {
                    modalState.showKonselingHistoryLogsSheet = false
                    modalState.konselingStudentForDetail = target
                }
            },
            onEditRecord = { rec ->
                val target = KonselingHelper.resolveStudentByIdOrFallback(
                    studentId = rec.studentId,
                    myFosterStudents = myFosterStudents,
                    records = konselingRecords,
                    logs = konselingLogs
                )
                modalState.konselingRecordToEdit = rec
                modalState.inputKonselingDefaultEntryType = rec.entryType
                modalState.inputKonselingTargetStudent = target
                modalState.showInputKonselingDialog = true
            },
            onToggleStatus = { rec ->
                viewModel.toggleKonselingStatus(rec) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDeleteRecord = { rec ->
                viewModel.deleteKonselingRecord(rec) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = { modalState.showKonselingHistoryLogsSheet = false }
        )
    }

    if (modalState.showKonselingGuideDialog) {
        KonselingGuideDialog(
            onDismiss = { modalState.showKonselingGuideDialog = false }
        )
    }

    readyKonselingSummaryPdf?.let { file ->
        AlertDialog(
            onDismissRequest = onClearReadyKonselingSummaryPdf,
            title = { Text(if (isEn) "Confidential Counseling PDF Ready" else "PDF Rekap Konseling Rahasia Siap") },
            text = {
                Text(
                    if (isEn) {
                        "Strictly confidential for your Wali Asuh account only. Choose to open or share carefully."
                    } else {
                        "Dokumen bersifat RAHASIA dan hanya untuk Wali Asuh bersangkutan. Pilih untuk membuka atau membagikan secara terbatas."
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearReadyKonselingSummaryPdf()
                        PdfReportGenerator.openPdfFile(context, file)
                    }
                ) {
                    Text(if (isEn) "Open PDF" else "Buka PDF")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onClearReadyKonselingSummaryPdf()
                        PdfReportGenerator.shareFastingPdf(
                            context = context,
                            pdfFile = file,
                            subject = if (isEn) "Confidential Counseling Recap" else "Rekap Konseling Rahasia Wali Asuh",
                            text = if (isEn) "Attached is the confidential foster student counseling recap PDF." else "Terlampir rekap konseling rahasia anak binaan Wali Asuh."
                        )
                    }
                ) {
                    Text(if (isEn) "Share PDF" else "Bagikan")
                }
            }
        )
    }

    if (modalState.showAbsenSholatSheet) {
        SholatAttendanceSheet(
            students = students,
            sholatRecords = sholatRecords,
            haidRecords = activeHaidRecords + suciRecords,
            currentWaliUsername = currentUsername.orEmpty(),
            currentWaliName = waliName,
            schoolProfile = schoolProfile,
            initialStudent = modalState.absenSholatInitialStudent,
            initialTab = modalState.absenSholatInitialTab,
            initialScope = modalState.absenSholatInitialScope,
            autoOpenScanner = modalState.absenSholatAutoOpenScanner,
            onSaveRecord = { st, dateKey, waktu, status, disciplineTag, notes, inputMethod ->
                viewModel.saveSholatRecord(
                    student = st,
                    dateKey = dateKey,
                    waktu = waktu,
                    status = status,
                    disciplineTag = disciplineTag,
                    notes = notes,
                    inputMethod = inputMethod
                )
            },
            onBulkMarkJamaah = { targets, dateKey, waktu, onResult ->
                viewModel.markUnmarkedSholatAsJamaah(
                    students = targets,
                    dateKey = dateKey,
                    waktu = waktu,
                    onComplete = onResult
                )
            },
            onDeleteRecord = { rec -> viewModel.deleteSholatRecord(rec) },
            onScannerClosed = { viewModel.syncSholatOnlineQuietly() },
            onDismiss = {
                modalState.showAbsenSholatSheet = false
                modalState.absenSholatInitialStudent = null
                modalState.absenSholatInitialTab = 0
                modalState.absenSholatInitialScope = "ALL"
                modalState.absenSholatAutoOpenScanner = false
            }
        )
    }
}

@Composable
private fun DashboardJadwalAndInfoModalsHost(
    viewModel: HealthViewModel,
    modalState: DashboardModalState,
    waliName: String,
    currentUsername: String?,
    schoolProfile: com.example.data.model.SchoolProfile,
    waliAccounts: List<com.example.data.model.WaliAccount>,
    schoolShiftCodes: List<WaliShiftCode>,
    schoolScheduleEntries: List<WaliScheduleEntry>,
    shiftHandovers: List<com.example.data.model.ShiftHandoverReport>,
    students: List<ChildStudent>,
    allRecords: List<MedicalRecord>,
    fastingRecords: List<com.example.data.model.FastingRecord>,
    shiftMessages: List<com.example.data.model.ShiftMessage>,
    canManageSchedule: Boolean,
    canPinScheduleTasks: Boolean = canManageSchedule,
    isAnakSuperAdmin: Boolean,
    infoPentingPosts: List<com.example.data.model.InfoPentingPost>,
    infoPentingReactions: List<com.example.data.model.InfoPentingReaction>,
    infoPentingComments: List<com.example.data.model.InfoPentingComment>,
    isPublishingInfoPenting: Boolean,
    readyJadwalPdf: File?,
    onClearReadyJadwalPdf: () -> Unit
) {
    val context = LocalContext.current
    val isEn = LocalAppStrings.current.isEnglish

    // =====================================================================
    // MODUL JADWAL KERJA WALI ASUH (DIATUR ADMIN SEKOLAH, TANPA NOTIF)
    // =====================================================================
    val jadwalMonthEntries = remember(schoolScheduleEntries, modalState.jadwalSelectedMonthKey) {
        schoolScheduleEntries.filter { it.monthKey == modalState.jadwalSelectedMonthKey }
    }

    if (modalState.showJadwalMatriksSheet) {
        JadwalMatriksSheet(
            monthKey = modalState.jadwalSelectedMonthKey,
            entries = jadwalMonthEntries,
            shiftCodes = schoolShiftCodes,
            schoolProfile = schoolProfile,
            canManageSchedule = canManageSchedule,
            canPinTasks = canPinScheduleTasks,
            actorName = waliName,
            onChangeMonth = { newMonth ->
                modalState.jadwalSelectedMonthKey = newMonth
                val maxD = WaliScheduleHelper.daysInMonth(newMonth)
                if (modalState.jadwalSelectedDay > maxD) {
                    modalState.jadwalSelectedDay = maxD
                }
            },
            onSelectCellToEdit = { entry, day ->
                if (canManageSchedule || canPinScheduleTasks) {
                    modalState.editingScheduleCellTarget = entry to day
                }
            },
            onOpenPersonal = { entry ->
                modalState.jadwalPersonalTargetEntry = entry
                modalState.showJadwalPersonalSheet = true
            },
            onOpenImportDialog = if (canManageSchedule) {
                {
                    modalState.importJadwalInitialTab = 0
                    modalState.showImportJadwalMatriksDialog = true
                }
            } else null,
            onDismiss = { modalState.showJadwalMatriksSheet = false }
        )
    }

    if (modalState.showJadwalPersonalSheet) {
        val rawTarget = modalState.jadwalPersonalTargetEntry
        val liveEntry = remember(rawTarget, jadwalMonthEntries, currentUsername, waliName) {
            when {
                rawTarget != null -> jadwalMonthEntries.firstOrNull { it.id == rawTarget.id } ?: rawTarget
                else -> jadwalMonthEntries.firstOrNull {
                    WaliScheduleHelper.matchesWaliEntry(it, currentUsername, waliName)
                }
            }
        }
        if (liveEntry != null) {
            JadwalPersonalSheet(
                entry = liveEntry,
                monthKey = modalState.jadwalSelectedMonthKey,
                shiftCodes = schoolShiftCodes,
                schoolProfile = schoolProfile,
                canManageSchedule = canManageSchedule,
                canPinTasks = canPinScheduleTasks,
                onEditDay = { day ->
                    if (canManageSchedule || canPinScheduleTasks) {
                        modalState.editingScheduleCellTarget = liveEntry to day
                    }
                },
                onDismiss = {
                    modalState.showJadwalPersonalSheet = false
                    modalState.jadwalPersonalTargetEntry = null
                }
            )
        } else {
            modalState.showJadwalPersonalSheet = false
        }
    }

    if (modalState.showPetugasJamIniDialog) {
        PetugasJamIniDialog(
            monthKey = modalState.jadwalSelectedMonthKey,
            day = modalState.jadwalSelectedDay,
            entries = jadwalMonthEntries,
            shiftCodes = schoolShiftCodes,
            schoolProfile = schoolProfile,
            onDismiss = { modalState.showPetugasJamIniDialog = false }
        )
    }

    if (modalState.showRekapIzinJadwalSheet) {
        RekapIzinJadwalSheet(
            monthKey = modalState.jadwalSelectedMonthKey,
            entries = jadwalMonthEntries,
            canManageSchedule = canManageSchedule,
            onEditCell = { entry, day ->
                if (canManageSchedule) {
                    modalState.editingScheduleCellTarget = entry to day
                }
            },
            onDismiss = { modalState.showRekapIzinJadwalSheet = false }
        )
    }

    if (modalState.showDaftarKodeSopSheet) {
        DaftarKodeSopSheet(
            shiftCodes = schoolShiftCodes,
            schoolProfile = schoolProfile,
            canManageSchedule = canManageSchedule,
            onOpenManageShiftCodes = {
                if (canManageSchedule) {
                    modalState.showManageShiftCodesDialog = true
                }
            },
            onDismiss = { modalState.showDaftarKodeSopSheet = false }
        )
    }

    if (modalState.showSerahTerimaShiftSheet) {
        val haidRecords by viewModel.allHaidRecords.collectAsStateWithLifecycle()
        SerahTerimaShiftSheet(
            isEn = isEn,
            reports = shiftHandovers,
            schoolProfile = schoolProfile,
            initialMonthKey = modalState.jadwalSelectedMonthKey,
            initialDay = modalState.jadwalSelectedDay,
            allScheduleEntries = schoolScheduleEntries,
            shiftCodes = schoolShiftCodes,
            students = students,
            medicalRecords = allRecords,
            fastingRecords = fastingRecords,
            haidRecords = haidRecords,
            shiftMessages = shiftMessages,
            waliAccounts = waliAccounts,
            currentUsername = currentUsername,
            currentWaliName = waliName,
            onSyncOnline = { onDone ->
                viewModel.syncShiftHandoversOnlineQuietly(onDone)
            },
            onSaveReport = { existing, mKey, dayVal, hType, st, titleStr, sName, sUnit, dLabel, hTime, fromLbl, toLbl, tot, pres, sickC, fastC, payloadObj, cb ->
                viewModel.saveShiftHandover(
                    existing = existing,
                    monthKey = mKey,
                    day = dayVal,
                    handoverType = hType,
                    status = st,
                    title = titleStr,
                    schoolName = sName,
                    serviceUnit = sUnit,
                    dateLabel = dLabel,
                    handoverTime = hTime,
                    fromShiftLabel = fromLbl,
                    toShiftLabel = toLbl,
                    totalStudents = tot,
                    presentStudents = pres,
                    sickStudentsCount = sickC,
                    fastingStudentsCount = fastC,
                    payload = payloadObj,
                    onResult = cb
                )
            },
            onDeleteReport = { report, cb ->
                viewModel.deleteShiftHandover(report, cb)
            },
            onDismiss = { modalState.showSerahTerimaShiftSheet = false }
        )
    }

    if (modalState.showTukarShiftSheet) {
        val waliShiftSwapLogs by viewModel.waliShiftSwapLogs.collectAsStateWithLifecycle()
        com.example.ui.dialogs.TukarShiftWaliSheet(
            isEn = isEn,
            schoolProfile = schoolProfile,
            initialMonthKey = modalState.jadwalSelectedMonthKey,
            initialDay = modalState.jadwalSelectedDay,
            allScheduleEntries = schoolScheduleEntries,
            shiftCodes = schoolShiftCodes,
            swapLogs = waliShiftSwapLogs,
            canManageSchedule = canManageSchedule,
            onExecuteSwap = { leftEntry, leftDay, rightEntry, rightDay, movePins, reason, onDone ->
                viewModel.executeWaliShiftSwap(
                    leftEntry = leftEntry,
                    leftDay = leftDay,
                    rightEntry = rightEntry,
                    rightDay = rightDay,
                    movePinnedTasks = movePins,
                    reason = reason
                ) { ok, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    onDone(ok)
                }
            },
            onUndoSwap = { log, onDone ->
                viewModel.undoWaliShiftSwap(log) { ok, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    onDone(ok)
                }
            },
            onDismiss = { modalState.showTukarShiftSheet = false }
        )
    }

    if (modalState.showPenyematanTugasSheet) {
        PenyematanTugasSheet(
            monthKey = modalState.jadwalSelectedMonthKey,
            selectedDay = modalState.jadwalSelectedDay,
            entries = jadwalMonthEntries,
            shiftCodes = schoolShiftCodes,
            schoolProfile = schoolProfile,
            canManageSchedule = canManageSchedule,
            canPinTasks = canPinScheduleTasks,
            onEditCell = { entry, day ->
                if (canManageSchedule || canPinScheduleTasks) {
                    modalState.editingScheduleCellTarget = entry to day
                }
            },
            onOpenRosterSetup = {
                if (canManageSchedule) {
                    modalState.importJadwalInitialTab = 0
                    modalState.showImportJadwalMatriksDialog = true
                }
            },
            onDismiss = { modalState.showPenyematanTugasSheet = false }
        )
    }

    if (canManageSchedule || canPinScheduleTasks) {
        modalState.editingScheduleCellTarget?.let { (rawEntry, targetDay) ->
            val liveEntry = jadwalMonthEntries.firstOrNull { it.id == rawEntry.id } ?: rawEntry
            EditJadwalSelDialog(
                entry = liveEntry,
                day = targetDay,
                monthKey = modalState.jadwalSelectedMonthKey,
                shiftCodes = schoolShiftCodes,
                schoolProfile = schoolProfile,
                pinOnlyMode = !canManageSchedule,
                onSave = { code, pins, leave ->
                    viewModel.updateWaliScheduleDayCell(
                        entry = liveEntry,
                        day = targetDay,
                        shiftCode = code,
                        pinsForDay = pins,
                        leaveForDay = leave
                    ) { ok, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        if (ok) modalState.editingScheduleCellTarget = null
                    }
                },
                onOpenPatternEditor = if (canManageSchedule) {
                    {
                        modalState.editingScheduleCellTarget = null
                        modalState.importJadwalInitialTab = 1
                        modalState.showImportJadwalMatriksDialog = true
                    }
                } else null,
                onDismiss = { modalState.editingScheduleCellTarget = null }
            )
        }
    }

    if (canManageSchedule) {

        if (modalState.showManageShiftCodesDialog) {
            ManageShiftCodesDialog(
                shiftCodes = schoolShiftCodes,
                schoolProfile = schoolProfile,
                onSaveCode = { existing, code, name, group, zone, timeRange, startH, endH, workH, hex, sop ->
                    viewModel.saveWaliShiftCode(
                        existing = existing,
                        code = code,
                        name = name,
                        shiftGroup = group,
                        zoneLabel = zone,
                        timeRange = timeRange,
                        startHour = startH,
                        endHour = endH,
                        workHours = workH,
                        colorHex = hex,
                        sopNotes = sop
                    ) { _, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                },
                onDeleteCode = { sc ->
                    viewModel.deleteWaliShiftCode(sc) { _, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                },
                onResetDefault = {
                    viewModel.resetSchoolShiftCodesToDefault { _, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                },
                onDismiss = { modalState.showManageShiftCodesDialog = false }
            )
        }

        if (modalState.showImportJadwalMatriksDialog) {
            ImportJadwalMatriksDialog(
                monthKey = modalState.jadwalSelectedMonthKey,
                entries = jadwalMonthEntries,
                shiftCodes = schoolShiftCodes,
                schoolProfile = schoolProfile,
                waliAccounts = waliAccounts,
                initialTab = modalState.importJadwalInitialTab,
                onSyncWaliAccounts = {
                    viewModel.syncScheduleMembersFromWaliAccounts(modalState.jadwalSelectedMonthKey) { _, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                },
                onAddManualMember = { name, code ->
                    viewModel.addWaliScheduleMember(
                        monthKey = modalState.jadwalSelectedMonthKey,
                        waliName = name,
                        waliCode = code
                    ) { _, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                },
                onDeleteMember = { entry ->
                    viewModel.deleteWaliScheduleMember(entry) { _, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                },
                onApplyPattern = { entry, startDay, pattern, repeat ->
                    viewModel.applyShiftPatternToRow(
                        entry = entry,
                        startDay = startDay,
                        patternCodes = pattern,
                        repeatUntilEndOfMonth = repeat
                    ) { _, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                },
                onImportCsv = { csv ->
                    viewModel.importScheduleMatrixCsv(modalState.jadwalSelectedMonthKey, csv) { ok, msg ->
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        if (ok) modalState.showImportJadwalMatriksDialog = false
                    }
                },
                onDismiss = { modalState.showImportJadwalMatriksDialog = false }
            )
        }
    }

    readyJadwalPdf?.let { file ->
        AlertDialog(
            onDismissRequest = onClearReadyJadwalPdf,
            title = { Text(if (isEn) "Duty Roster Matrix PDF Ready" else "PDF Matriks Jadwal Siap") },
            text = {
                Text(
                    if (isEn) "Choose to open the monthly landscape duty roster PDF or share it."
                    else "Pilih untuk membuka atau membagikan dokumen PDF matriks jadwal resmi bulanan."
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onClearReadyJadwalPdf()
                        PdfReportGenerator.openPdfFile(context, file)
                    }
                ) {
                    Text(if (isEn) "Open PDF" else "Buka PDF")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        onClearReadyJadwalPdf()
                        PdfReportGenerator.shareJadwalPdf(
                            context = context,
                            pdfFile = file,
                            subject = if (isEn) "Wali Asuh Duty Roster" else "Jadwal Resmi Wali Asuh",
                            text = if (isEn) "Attached is the official monthly duty roster matrix PDF." else "Terlampir PDF matriks jadwal kerja Wali Asuh."
                        )
                    }
                ) {
                    Text(if (isEn) "Share PDF" else "Bagikan")
                }
            }
        )
    }

    if (modalState.showInfoPentingSheet) {
        InfoPentingFeedSheet(
            posts = infoPentingPosts,
            reactions = infoPentingReactions,
            comments = infoPentingComments,
            currentUserKey = viewModel.currentInfoPentingUserKey(),
            isAnakSuperAdmin = isAnakSuperAdmin,
            onOpenCreatePost = {
                TopOnAdManager.onUserActionClick(context)
                modalState.showCreateInfoPentingDialog = true
            },
            onRefreshSync = {
                viewModel.syncInfoPentingChannelNow()
            },
            onTogglePinPost = { post ->
                viewModel.togglePinInfoPentingPost(post) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDeletePost = { post ->
                viewModel.deleteInfoPentingPost(post) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onToggleReaction = { post, reactionType ->
                viewModel.toggleInfoPentingReaction(post, reactionType)
            },
            onSendComment = { post, commentText, replyTarget ->
                viewModel.addInfoPentingComment(post, commentText, replyTarget) { ok, msg ->
                    if (!ok) {
                        Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onDeleteOwnComment = { comment ->
                viewModel.deleteOwnInfoPentingComment(comment) { _, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                }
            },
            onDismiss = {
                modalState.showInfoPentingSheet = false
            }
        )
    }

    if (modalState.showCreateInfoPentingDialog && isAnakSuperAdmin) {
        CreateInfoPentingDialog(
            isPublishing = isPublishingInfoPenting,
            onPublish = { title, body, category, mediaType, uri, mediaName, link, isPinned ->
                viewModel.publishInfoPentingPost(
                    title = title,
                    content = body,
                    category = category,
                    mediaType = mediaType,
                    selectedMediaUri = uri,
                    mediaName = mediaName,
                    externalLink = link,
                    isPinned = isPinned
                ) { ok, msg ->
                    Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                    if (ok) {
                        modalState.showCreateInfoPentingDialog = false
                        viewModel.markInfoPentingRead()
                    }
                }
            },
            onDismiss = {
                if (!isPublishingInfoPenting) {
                    modalState.showCreateInfoPentingDialog = false
                }
            }
        )
    }
}

@Composable
fun DashboardSickChildItem(
    number: Int,
    record: MedicalRecord,
    onTreatHere: () -> Unit,
    onDepart: () -> Unit,
    onDiagnose: () -> Unit,
    onEdit: () -> Unit = {},
    onDelete: () -> Unit
) {
    val isEn = LocalAppStrings.current.isEnglish
    val isDarkSurface = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    val accentColor = if (record.faskes.contains("Wates", ignoreCase = true)) Color(0xFFB45309) else Color(0xFFD97706)
    val isToday = DateUtils.isToday(record.planDate)

    ElevatedCard(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sick_child_item_${record.id}"),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.elevatedCardElevation(defaultElevation = 1.5.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Left Accent Color Stripe
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .fillMaxHeight()
                    .background(accentColor)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 10.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                // Baris 1: Nama + Asrama di kiri, Status + Edit/Hapus di kanan
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "$number. ${record.studentName}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.5.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = record.studentDormitory,
                            fontSize = 10.5.sp,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Spacer(modifier = Modifier.width(6.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        StatusBadge(status = record.status)
                        IconButton(
                            onClick = onEdit,
                            modifier = Modifier
                                .size(30.dp)
                                .testTag("btn_edit_plan_${record.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = if (isEn) "Edit Plan" else "Edit Rencana",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                        IconButton(
                            onClick = onDelete,
                            modifier = Modifier.size(30.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = if (isEn) "Delete" else "Hapus",
                                tint = MaterialTheme.colorScheme.outline,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                // Baris 2: Strip Jadwal & Tujuan Faskes sejajar (1 baris ringkas tanpa pengulangan tanggal)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(
                            if (isToday) {
                                if (isDarkSurface) Color(0xFF78350F).copy(alpha = 0.28f) else Color(0xFFFEF3C7).copy(alpha = 0.72f)
                            } else {
                                accentColor.copy(alpha = 0.09f)
                            }
                        )
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.CalendarToday,
                            contentDescription = if (isEn) "Faskes Schedule" else "Jadwal ke Faskes",
                            tint = accentColor,
                            modifier = Modifier.size(12.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        val scheduleLabel = buildString {
                            append(DateUtils.getRelativeDateLabel(record.planDate))
                            if (record.departureTime.isNotBlank()) {
                                append(" • ${record.departureTime} WIB")
                            }
                        }
                        Text(
                            text = scheduleLabel,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.width(6.dp))
                    FaskesBadge(faskes = record.faskes)
                }

                // Baris 3: Keluhan
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(6.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.35f))
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                ) {
                    Text(
                        text = buildAnnotatedString {
                            withStyle(
                                SpanStyle(
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            ) {
                                append(if (isEn) "Complaint: " else "Keluhan: ")
                            }
                            withStyle(
                                SpanStyle(
                                    fontWeight = FontWeight.Medium,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            ) {
                                append(record.complaint.ifBlank { "-" })
                            }
                        },
                        fontSize = 11.5.sp,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Baris 4: Info Pendamping & Penginput sejajar rapi (tidak terjepit tombol)
                val escortLabel = record.escortName.trim()
                val creatorLabel = record.createdBy.ifBlank { escortLabel.ifBlank { "-" } }
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (escortLabel.isNotBlank()) "👤 $escortLabel" else "",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Input: $creatorLabel",
                        fontSize = 10.sp,
                        color = MaterialTheme.colorScheme.outline,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Baris 5: Tombol Aksi seimbang memanfaatkan ruang penuh
                if (record.status == "PLANNED" || record.status == "MENUNGGU" || record.status == "SIAP JALAN") {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Button(
                            onClick = onTreatHere,
                            colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF00796B)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .testTag("btn_treat_here_${record.id}"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Healing,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isEn) "Treat Here" else "Dirawat di Sini",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Button(
                            onClick = onDepart,
                            colors = ButtonDefaults.buttonColors(containerColor = StatusDeparted),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier
                                .weight(1f)
                                .height(34.dp)
                                .testTag("btn_depart_${record.id}"),
                            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.DirectionsRun,
                                contentDescription = null,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (isEn) "Depart" else "Berangkatkan",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                } else if (record.status == "DEPARTED" || record.status == "DIANTER") {
                    Button(
                        onClick = onDiagnose,
                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .testTag("btn_input_result_${record.id}"),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 2.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MedicalServices,
                            contentDescription = null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(if (isEn) "Log Diagnosis" else "Input Diagnosa", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
