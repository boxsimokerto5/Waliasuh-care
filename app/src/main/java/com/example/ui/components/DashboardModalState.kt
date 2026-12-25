package com.example.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue

import com.example.data.model.ActivityAttendanceHelper
import com.example.data.model.ChildStudent
import com.example.data.model.KonselingHelper
import com.example.data.model.KonselingRecord
import com.example.data.model.MengajiRecord
import com.example.data.model.PelanggaranRecord
import com.example.data.model.TabunganHelper
import com.example.data.model.TabunganTransaction
import com.example.data.model.VisitSession
import com.example.data.model.WaliScheduleEntry
import com.example.data.model.WaliScheduleHelper
import java.io.File

enum class DashboardCategoryHub {
    BEROBAT,
    KUNJUNGAN,
    PUASA,
    HAID,
    PESAN,
    MENGAJI,
    ORANG_TUA,
    TABUNGAN,
    KONSELING,
    PELANGGARAN,
    PRESENSI_KEGIATAN,
    CHECKLIST,
    HOME_VISIT,
    JADWAL_WALI,
    SHOLAT,
    KRISTEN,
    HINDU,
    ALAT
}

@Stable
class DashboardModalState {
    var activeCategoryHub by mutableStateOf<DashboardCategoryHub?>(null)
    var showCreateDialog by mutableStateOf(false)
    var showDirectTreatmentDialog by mutableStateOf(false)
    var showPuskesmasInfoSheet by mutableStateOf(false)
    var showShiftMessagesSheet by mutableStateOf(false)
    var showCreateShiftMessageDialog by mutableStateOf(false)
    var showShiftHistorySheet by mutableStateOf(false)
    var showInputHaidDialog by mutableStateOf(false)
    var showDaftarHaidSheet by mutableStateOf(false)
    var showDaftarSuciSheet by mutableStateOf(false)
    var showFiqihHaidDialog by mutableStateOf(false)
    var showInputPuasaDialog by mutableStateOf(false)
    var showCreatePuasaSessionDialog by mutableStateOf(false)
    var showDaftarPuasaSheet by mutableStateOf(false)
    var showChecklistPuasaSheet by mutableStateOf(false)
    var showRankingPuasaSheet by mutableStateOf(false)
    var showInputMengajiDialog by mutableStateOf(false)
    var showRiwayatMengajiSheet by mutableStateOf(false)
    var riwayatMengajiInitialTab by mutableStateOf(0)
    var showKartuMengajiSheet by mutableStateOf(false)
    var mengajiTargetStudent by mutableStateOf<ChildStudent?>(null)
    var mengajiRecordToEdit by mutableStateOf<MengajiRecord?>(null)

    // Modul Kunjungan Orang Tua / Wali
    var showJadwalKunjunganSheet by mutableStateOf(false)
    var showDaftarHadirKunjunganSheet by mutableStateOf(false)
    var daftarHadirKunjunganInitialTab by mutableStateOf(0)
    var showLaporanKunjunganSheet by mutableStateOf(false)
    var showSiswaPerKecamatanSheet by mutableStateOf(false)
    var showEdaranOrangTuaSheet by mutableStateOf(false)
    var showCreateVisitSessionDialog by mutableStateOf(false)
    var visitSessionToEdit by mutableStateOf<VisitSession?>(null)
    var visitStudentForDetail by mutableStateOf<ChildStudent?>(null)

    // Modul Hubungan Orang Tua
    var showPilihAnakAsuhSheet by mutableStateOf(false)
    var showKartuAksesOrtuSheet by mutableStateOf(false)
    var showPilihanAksesOrtuSheet by mutableStateOf(false)
    var showPesanOrtuSheet by mutableStateOf(false)
    var showHarapanOrtuSheet by mutableStateOf(false)
    var showWaliGallerySheet by mutableStateOf(false)
    var selectedParentChatStudent by mutableStateOf<ChildStudent?>(null)
    var studentToEditParentPhone by mutableStateOf<ChildStudent?>(null)

    // Modul Tabungan Pribadi Wali Asuh
    var showInputTabunganDialog by mutableStateOf(false)
    var inputTabunganDefaultType by mutableStateOf(TabunganHelper.TYPE_IN)
    var inputTabunganTargetStudent by mutableStateOf<ChildStudent?>(null)
    var tabunganTxToEdit by mutableStateOf<TabunganTransaction?>(null)
    var showTabunganStudentListSheet by mutableStateOf(false)
    var showTabunganHistoryLogsSheet by mutableStateOf(false)
    var tabunganHistoryInitialTab by mutableStateOf(0)
    var tabunganStudentForDetail by mutableStateOf<ChildStudent?>(null)
    var showAddTabunganGuestStudentSheet by mutableStateOf(false)
    var tabunganGuestStudentToRemove by mutableStateOf<ChildStudent?>(null)

    // Modul Konseling Rahasia Wali Asuh (Hanya dilihat Wali Asuh bersangkutan)
    var showInputKonselingDialog by mutableStateOf(false)
    var inputKonselingDefaultEntryType by mutableStateOf(KonselingHelper.ENTRY_SESI)
    var inputKonselingTargetStudent by mutableStateOf<ChildStudent?>(null)
    var konselingRecordToEdit by mutableStateOf<KonselingRecord?>(null)
    var konselingStudentForDetail by mutableStateOf<ChildStudent?>(null)
    var showKonselingFollowUpSheet by mutableStateOf(false)
    var showKonselingHistoryLogsSheet by mutableStateOf(false)
    var konselingHistoryInitialTab by mutableStateOf(0)
    var showKonselingGuideDialog by mutableStateOf(false)

    // Modul Jadwal Kerja Wali Asuh (Tanpa notifikasi, dikelola Admin Sekolah)
    var jadwalSelectedMonthKey by mutableStateOf(WaliScheduleHelper.currentMonthKey())
    var jadwalSelectedDay by mutableStateOf(WaliScheduleHelper.currentDayOfMonth())
    var showJadwalMatriksSheet by mutableStateOf(false)
    var showJadwalPersonalSheet by mutableStateOf(false)
    var jadwalPersonalTargetEntry by mutableStateOf<WaliScheduleEntry?>(null)
    var showPetugasJamIniDialog by mutableStateOf(false)
    var showRekapIzinJadwalSheet by mutableStateOf(false)
    var showDaftarKodeSopSheet by mutableStateOf(false)
    var showPenyematanTugasSheet by mutableStateOf(false)
    var showManageShiftCodesDialog by mutableStateOf(false)
    var showImportJadwalMatriksDialog by mutableStateOf(false)
    var importJadwalInitialTab by mutableIntStateOf(0)
    var editingScheduleCellTarget by mutableStateOf<Pair<WaliScheduleEntry, Int>?>(null)
    var showSerahTerimaShiftSheet by mutableStateOf(false)
    var showTukarShiftSheet by mutableStateOf(false)

    // Saluran Info-Info Penting (Global Lintas Sekolah)
    var showInfoPentingSheet by mutableStateOf(false)
    var showCreateInfoPentingDialog by mutableStateOf(false)

    // Modul Absen Sholat 5 Waktu
    var showAbsenSholatSheet by mutableStateOf(false)
    var absenSholatInitialStudent by mutableStateOf<ChildStudent?>(null)
    var absenSholatInitialTab by mutableIntStateOf(0)
    var absenSholatInitialScope by mutableStateOf("ALL")
    var absenSholatAutoOpenScanner by mutableStateOf(false)

    // Modul Alkitab Digital & Catatan Pribadi
    var showBibleSheet by mutableStateOf(false)

    // Modul Catatan Jurnal & Aturan Bersama
    var showSharedJournalSheet by mutableStateOf(false)

    // Modul Kesepakatan Bersama (Kategori & Pasal dengan Riwayat Perubahan Permanen)
    var showKesepakatanBersamaSheet by mutableStateOf(false)

    // Modul Hiburan (Katalog Game HTML5)
    var showHiburanSheet by mutableStateOf(false)

    // Modul Al-Qur'an Digital Berbingkai Kaligrafi (di Hub Mengaji)
    var showQuranSheet by mutableStateOf(false)

    // Modul Agama Kristen (Klaim Siswa Kristen, Ibadah Pagi/Malam/Gereja, Pembinaan & Laporan)
    var showClaimChristianSheet by mutableStateOf(false)
    var showInputChristianWorshipDialog by mutableStateOf(false)
    var christianInputInitialTab by mutableIntStateOf(0)
    var christianInputDefaultType by mutableStateOf("DOA_PAGI")
    var christianInputTargetStudent by mutableStateOf<ChildStudent?>(null)
    var showChristianReportSheet by mutableStateOf(false)
    var christianReportInitialTab by mutableIntStateOf(0)
    var showSundayChurchSheet by mutableStateOf(false)

    // Modul Agama Hindu (Klaim Siswa Hindu, Tri Sandhya, Sembahyang Pura, Sloka/Seva, Pustaka Suci & Laporan)
    var showClaimHinduSheet by mutableStateOf(false)
    var showInputHinduWorshipDialog by mutableStateOf(false)
    var hinduInputInitialTab by mutableIntStateOf(0)
    var hinduInputDefaultType by mutableStateOf("TRI_SANDHYA_PAGI")
    var hinduInputTargetStudent by mutableStateOf<ChildStudent?>(null)
    var showHinduReportSheet by mutableStateOf(false)
    var hinduReportInitialTab by mutableIntStateOf(0)
    var showHinduScriptureSheet by mutableStateOf(false)

    // Modul Kalender Sekolah & Jawa (Libur Nasional, Pasaran/Hijriyah & Agenda Sekolah)
    var showSchoolCalendarSheet by mutableStateOf(false)

    // Modul Catatan Pelanggaran Siswa & Pedoman 52 Pasal
    var showPelanggaranInputDialog by mutableStateOf(false)
    var pelanggaranInputTargetStudent by mutableStateOf<ChildStudent?>(null)
    var pelanggaranRecordToEdit by mutableStateOf<PelanggaranRecord?>(null)
    var pelanggaranPreselectedRuleCode by mutableStateOf<String?>(null)
    var showPelanggaranRekamAnakSheet by mutableStateOf(false)
    var pelanggaranRekamFilter by mutableStateOf("ALL")
    var showPelanggaranTindakLanjutSheet by mutableStateOf(false)
    var showPelanggaranPedomanSheet by mutableStateOf(false)
    var showPelanggaranRekapSheet by mutableStateOf(false)
    var pelanggaranStudentForDetail by mutableStateOf<ChildStudent?>(null)
    var pelanggaranReadyPdf by mutableStateOf<File?>(null)
    var pelanggaranReadyPdfTitle by mutableStateOf("")

    // Modul Presensi Kegiatan Siswa (Kategori Kegiatan, Input + Scan QR, Hari Ini & Rekap Kalender)
    var showActivityInputSheet by mutableStateOf(false)
    var activityInputPreselectedCategoryId by mutableStateOf<Long?>(null)
    var activityInputInitialDateKey by mutableStateOf(ActivityAttendanceHelper.todayDateKey())
    var activityInputAutoOpenScanner by mutableStateOf(false)
    var showActivityTodaySheet by mutableStateOf(false)
    var showActivityRecapCalendarSheet by mutableStateOf(false)
    var showActivityCategoryManagerSheet by mutableStateOf(false)
    var activitySelectedDateKey by mutableStateOf(ActivityAttendanceHelper.todayDateKey())
    var activitySelectedMonthKey by mutableStateOf(ActivityAttendanceHelper.currentMonthKey())
    var activityReadyPdf by mutableStateOf<File?>(null)
    var activityReadyPdfTitle by mutableStateOf("")

    // Modul Checklist Sesi (Admin Utama buat sesi & toggle aktif, Wali Asuh centang/batal dengan riwayat pengganti, Rekap PDF)
    var showChecklistActiveSheet by mutableStateOf(false)
    var showChecklistSessionsSheet by mutableStateOf(false)
    var showCreateChecklistSessionDialog by mutableStateOf(false)
    var showChecklistGuideSheet by mutableStateOf(false)
    var checklistSelectedSessionId by mutableStateOf<Long?>(null)
    var checklistReadyPdf by mutableStateOf<File?>(null)
    var checklistReadyPdfTitle by mutableStateOf("")

    // Modul Home Visit (Laporan Supervisi Pembelajaran Mandiri, Voice-to-Text, Wajib 2-4 Foto, Sesi Admin & PDF)
    var showHomeVisitInputSheet by mutableStateOf(false)
    var showHomeVisitHistorySheet by mutableStateOf(false)
    var showHomeVisitSessionsSheet by mutableStateOf(false)
    var showCreateHomeVisitSessionDialog by mutableStateOf(false)
    var showHomeVisitGuideSheet by mutableStateOf(false)
    var homeVisitEditingReport by mutableStateOf<com.example.data.model.HomeVisitReport?>(null)
    var homeVisitDetailReport by mutableStateOf<com.example.data.model.HomeVisitReport?>(null)
    var homeVisitReadyPdf by mutableStateOf<File?>(null)
    var homeVisitReadyPdfTitle by mutableStateOf("")

    // Modul Alat & Pengolah PDF Lokal
    var showCamScannerSheet by mutableStateOf(false)
    var camScannerAutoLaunch by mutableStateOf(false)
    var showPdfMergerSheet by mutableStateOf(false)
    var showPdfCompressSheet by mutableStateOf(false)
    var showPdfSplitSheet by mutableStateOf(false)
    var showPdfToImagesSheet by mutableStateOf(false)
    var showImagesToPdfSheet by mutableStateOf(false)
    var showPdfSignSheet by mutableStateOf(false)
    var showTimestampPhotoSheet by mutableStateOf(false)
    var showPhotoCollageSheet by mutableStateOf(false)
    var showPhotoCompressSheet by mutableStateOf(false)
    var showOcrTextSheet by mutableStateOf(false)
    var showQrUtilitySheet by mutableStateOf(false)
    var showAgeBmiCalcSheet by mutableStateOf(false)
}

@Composable
fun rememberDashboardModalState(): DashboardModalState = remember { DashboardModalState() }
