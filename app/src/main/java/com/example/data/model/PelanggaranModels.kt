package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.ui.UserRole
import com.example.util.StudentCsvParser
import java.util.Locale
import kotlin.math.abs

enum class PedomanRiskCategory(
    val code: String,
    val labelId: String,
    val labelEn: String,
    val riskLevelId: String,
    val slaHours: Int,
    val slaLabelId: String,
    val slaLabelEn: String,
    val accentHex: Long,
    val bgHex: Long
) {
    RINGAN(
        code = "RINGAN",
        labelId = "Ringan",
        labelEn = "Minor",
        riskLevelId = "Risiko Rendah",
        slaHours = 0,
        slaLabelId = "Pembinaan Langsung (Maks 3x Teguran Lisan)",
        slaLabelEn = "Direct Coaching (Max 3 Verbal Warnings)",
        accentHex = 0xFF047857,
        bgHex = 0xFFECFDF5
    ),
    SEDANG(
        code = "SEDANG",
        labelId = "Sedang",
        labelEn = "Moderate",
        riskLevelId = "Risiko Sedang",
        slaHours = 48,
        slaLabelId = "Penanganan Awal ≤ 2 × 24 Jam",
        slaLabelEn = "Initial Action ≤ 48 Hours",
        accentHex = 0xFFD97706,
        bgHex = 0xFFFFFBEB
    ),
    BERAT(
        code = "BERAT",
        labelId = "Berat / Kompleks",
        labelEn = "Severe / Critical",
        riskLevelId = "Risiko Tinggi / Kritis",
        slaHours = 24,
        slaLabelId = "Penanganan Awal ≤ 1 × 24 Jam • Eskalasi Satgas Pusat",
        slaLabelEn = "Initial Action ≤ 24 Hours • Central Task Force",
        accentHex = 0xFFDC2626,
        bgHex = 0xFFFEF2F2
    ),
    REWARD(
        code = "REWARD",
        labelId = "Kebaikan / Reward",
        labelEn = "Good Deeds / Reward",
        riskLevelId = "Pengurangan Poin & Apresiasi",
        slaHours = 0,
        slaLabelId = "Pengurangan Poin Pelanggaran & Apresiasi",
        slaLabelEn = "Point Reduction & Appreciation",
        accentHex = 0xFF0D9488,
        bgHex = 0xFFCCFBF1
    );

    val isReward: Boolean
        get() = this == REWARD

    companion object {
        fun fromCode(raw: String?): PedomanRiskCategory {
            val clean = raw?.trim()?.uppercase(Locale.ROOT).orEmpty()
            return entries.firstOrNull { it.code == clean } ?: RINGAN
        }
    }
}

enum class CumulativeThresholdBand(
    val code: String,
    val pointRangeLabel: String,
    val titleId: String,
    val titleEn: String,
    val guidanceId: String,
    val guidanceEn: String,
    val accentHex: Long,
    val bgHex: Long
) {
    PEMBINAAN_DASAR(
        code = "PEMBINAAN_DASAR",
        pointRangeLabel = "0 – 15 Poin",
        titleId = "Tahap Pembinaan Dasar",
        titleEn = "Basic Character Coaching",
        guidanceId = "Teguran lisan tertutup, klarifikasi empatik, refleksi, dan penguatan adab (maks. 3x sebelum peringatan tertulis).",
        guidanceEn = "Closed verbal guidance, empathetic clarification, reflection, and habit reinforcement (max 3x before written warning).",
        accentHex = 0xFF047857,
        bgHex = 0xFFECFDF5
    ),
    PERINGATAN_INTENSIF(
        code = "PERINGATAN_INTENSIF",
        pointRangeLabel = "20 – 45 Poin",
        titleId = "Peringatan & Pendampingan Intensif",
        titleEn = "Warning & Intensive Mentoring",
        guidanceId = "Penanganan awal ≤ 2×24 jam, konseling intensif, pendampingan psikososial, keterlibatan orang tua/wali, & koordinasi Satgas SR.",
        guidanceEn = "Initial response ≤ 48h, intensive counseling, psychosocial mentoring, parent involvement, & Satgas SR coordination.",
        accentHex = 0xFFD97706,
        bgHex = 0xFFFFFBEB
    ),
    KONFERENSI_KASUS(
        code = "KONFERENSI_KASUS",
        pointRangeLabel = "50 – 75 Poin",
        titleId = "Tahap Konferensi Kasus (Case Conference)",
        titleEn = "Case Conference Stage",
        guidanceId = "Konferensi kasus oleh Satgas SR dan Kepala Sekolah, penyusunan rencana pembinaan & pemulihan terstruktur.",
        guidanceEn = "Formal case conference by Satgas SR and Principal with structured recovery & coaching plan.",
        accentHex = 0xFFEA580C,
        bgHex = 0xFFFFF7ED
    ),
    ESKALASI_MAKSIMAL(
        code = "ESKALASI_MAKSIMAL",
        pointRangeLabel = "80 – 100+ Poin / Kritis",
        titleId = "Batas Maksimal / Eskalasi Satgas Pusat",
        titleEn = "Maximum Threshold / Central Escalation",
        guidanceId = "Penanganan awal ≤ 1×24 jam, perlindungan segera, eskalasi wajib ke Satgas Pusat, serta rujukan medis/psikologis/rehabilitasi/UPT PPA.",
        guidanceEn = "Initial response ≤ 24h, immediate protection, mandatory escalation to Central Task Force & professional referral.",
        accentHex = 0xFFDC2626,
        bgHex = 0xFFFEF2F2
    )
}

data class PelanggaranRuleSpec(
    val number: Int,
    val code: String,
    val category: PedomanRiskCategory,
    val description: String,
    val defaultPoints: Int,
    val initialHandling: String,
    val isMandatorySensitive: Boolean = false
) {
    val slaHours: Int get() = category.slaHours
}

@Entity(tableName = "pelanggaran_rules")
data class PelanggaranRule(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val schoolId: String = "SRT1-KDR",
    val sortOrder: Int = 1,
    val code: String = "R-01",
    val riskCategory: String = PedomanRiskCategory.RINGAN.code,
    val description: String = "",
    val defaultPoints: Int = 5,
    val initialHandling: String = "",
    val isMandatorySensitive: Boolean = false,
    val isActive: Boolean = true,
    val isDeleted: Boolean = false,
    val updatedBy: String = "Admin Sekolah",
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
) {
    fun toRuleSpec(): PelanggaranRuleSpec {
        return PelanggaranRuleSpec(
            number = sortOrder.coerceAtLeast(1),
            code = code.trim().uppercase(Locale.ROOT),
            category = PedomanRiskCategory.fromCode(riskCategory),
            description = description.trim(),
            defaultPoints = defaultPoints.coerceAtLeast(0),
            initialHandling = initialHandling.trim(),
            isMandatorySensitive = isMandatorySensitive
        )
    }
}

@Entity(tableName = "pelanggaran_records")
data class PelanggaranRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val schoolId: String = "SRT1-KDR",
    val studentId: Long = 0,
    val studentName: String = "",
    val studentNis: String = "",
    val studentNik: String = "",
    val studentClass: String = "",
    val studentDorm: String = "",
    val studentJenjang: String = "",
    val ruleCode: String = "R-01",
    val riskCategory: String = PedomanRiskCategory.RINGAN.code,
    val points: Int = 5,
    val title: String = "",
    val chronology: String = "",
    val location: String = "Kelas",
    val witnesses: String = "",
    val evidenceLocalUri: String = "",
    val evidenceUrl: String = "",
    val incidentDate: Long = 0L,
    val slaDeadlineAt: Long = 0L,
    val initialHandlingNote: String = "",
    val followUpActions: String = "",
    val followUpStatus: String = "BARU",
    val verbalWarningOrder: Int = 0,
    val parentNotified: Boolean = false,
    val parentNotifiedAt: Long = 0L,
    val linkedKonselingId: Long = 0L,
    val isConfidential: Boolean = false,
    val escalatedToSatgasPusat: Boolean = false,
    val escalatedAt: Long = 0L,
    val resolvedAt: Long = 0L,
    val resolvedBy: String = "",
    val reportedByName: String = "Wali Asuh",
    val reportedByUsername: String = "",
    val assignedWaliUsername: String = "",
    val isDeleted: Boolean = false,
    val createdAt: Long = 0L,
    val updatedAt: Long = 0L
)

@Entity(tableName = "pelanggaran_logs")
data class PelanggaranLog(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val schoolId: String = "SRT1-KDR",
    val recordId: Long = 0,
    val studentId: Long = 0,
    val studentName: String = "",
    val studentClass: String = "",
    val actionType: String = "INPUT_KASUS",
    val ruleCode: String = "",
    val pointsDelta: Int = 0,
    val summary: String = "",
    val actorName: String = "Wali Asuh",
    val actorUsername: String = "",
    val createdAt: Long = 0L
)

data class StudentDisciplineSummary(
    val student: ChildStudent,
    val totalPoints: Int,
    val ringanCount: Int,
    val sedangCount: Int,
    val beratCount: Int,
    val verbalWarningsCount: Int,
    val openCasesCount: Int,
    val overdueSlaCount: Int,
    val hasBeratOrEscalated: Boolean,
    val thresholdBand: CumulativeThresholdBand,
    val latestRecord: PelanggaranRecord?,
    val grossViolationPoints: Int = totalPoints,
    val totalRewardPoints: Int = 0,
    val appreciationPoints: Int = 0,
    val rewardCount: Int = 0
)

data class SchoolPelanggaranStats(
    val totalCases: Int,
    val activeCases: Int,
    val ringanCount: Int,
    val sedangCount: Int,
    val beratCount: Int,
    val overdueSlaCount: Int,
    val escalatedCount: Int,
    val studentsWithPointsCount: Int,
    val rewardRecordsCount: Int = 0,
    val totalRewardPointsAwarded: Int = 0
)

object PedomanPelanggaranCatalog {

    val VIOLATION_RULES: List<PelanggaranRuleSpec> = listOf(
        // RINGAN (R-01 .. R-24) — 24 Pasal
        PelanggaranRuleSpec(1, "R-01", PedomanRiskCategory.RINGAN, "Terlambat masuk ruang kelas tanpa alasan sah.", 5, "Teguran lisan tertutup, klarifikasi alasan keterlambatan, dan refleksi disiplin waktu."),
        PelanggaranRuleSpec(2, "R-02", PedomanRiskCategory.RINGAN, "Terlambat mengikuti apel pagi, upacara bendera, atau kegiatan pembinaan rutin.", 5, "Teguran lisan tertutup serta pembinaan kesadaran tata tertib kegiatan bersama."),
        PelanggaranRuleSpec(3, "R-03", PedomanRiskCategory.RINGAN, "Terlambat kembali ke kamar atau asrama melewati batas jam malam asrama.", 10, "Teguran lisan, pengecekan keberadaan anak, dan pengingat disiplin jam malam asrama."),
        PelanggaranRuleSpec(4, "R-04", PedomanRiskCategory.RINGAN, "Tidak masuk kelas atau pembelajaran secara sporadis tanpa keterangan jelas.", 10, "Klarifikasi kondisi siswa dan pencatatan presensi belajar serta koordinasi wali kelas."),
        PelanggaranRuleSpec(5, "R-05", PedomanRiskCategory.RINGAN, "Tidak membawa buku pelajaran, modul ajar, atau perlengkapan belajar.", 5, "Teguran mendidik dan pendampingan persiapan perlengkapan belajar di asrama."),
        PelanggaranRuleSpec(6, "R-06", PedomanRiskCategory.RINGAN, "Tidak mengenakan seragam sekolah atau atribut seragam sesuai ketentuan hari.", 5, "Pembinaan kerapian dan pengecekan ketersediaan perlengkapan seragam siswa."),
        PelanggaranRuleSpec(7, "R-07", PedomanRiskCategory.RINGAN, "Berpakaian tidak rapi, kurang sopan, atau menyalahi aturan berpakaian.", 5, "Teguran lisan tertutup dengan edukasi etika berpakaian rapi dan sopan."),
        PelanggaranRuleSpec(8, "R-08", PedomanRiskCategory.RINGAN, "Tidak mengerjakan atau menunda tugas kelas/rumah tanpa alasan sah.", 10, "Pendampingan belajar mandiri dan penyusunan target penyelesaian tugas."),
        PelanggaranRuleSpec(9, "R-09", PedomanRiskCategory.RINGAN, "Tidak mengikuti jadwal belajar mandiri atau pendampingan belajar asrama tanpa izin.", 10, "Teguran lisan dan pembinaan komitmen mengikuti jadwal belajar sore/malam asrama."),
        PelanggaranRuleSpec(10, "R-10", PedomanRiskCategory.RINGAN, "Membuat keributan, mengobrol berlebihan, atau mengganggu konsentrasi belajar di kelas.", 10, "Teguran lisan, pengalihan fokus positif, dan kesepakatan adab ruang kelas."),
        PelanggaranRuleSpec(11, "R-11", PedomanRiskCategory.RINGAN, "Menggunakan gawai atau perangkat elektronik di luar waktu dan aturan yang ditetapkan.", 10, "Penitipan sementara perangkat sesuai aturan dan edukasi penggunaan gawai sehat."),
        PelanggaranRuleSpec(12, "R-12", PedomanRiskCategory.RINGAN, "Membuang sampah sembarangan di area kelas, halaman sekolah, koridor, atau asrama.", 5, "Teguran lisan dan tindakan restoratif langsung membersihkan area sekitar."),
        PelanggaranRuleSpec(13, "R-13", PedomanRiskCategory.RINGAN, "Tidak melaksanakan tugas piket kebersihan kelas, kamar, atau area bersama.", 10, "Pembinaan tanggung jawab komunal dan penjadwalan penggantian tugas piket."),
        PelanggaranRuleSpec(14, "R-14", PedomanRiskCategory.RINGAN, "Menumpuk pakaian kotor, sisa makanan, atau barang pribadi tidak higienis di kamar/loker.", 10, "Pendampingan tata kelola kamar bersih, sehat, dan rapi oleh wali asrama/wali asuh."),
        PelanggaranRuleSpec(15, "R-15", PedomanRiskCategory.RINGAN, "Mengabaikan jadwal makan, waktu istirahat, ibadah, atau pembinaan harian asrama secara sporadis.", 10, "Klarifikasi kebutuhan siswa dan pembinaan rutinitas harian berasrama."),
        PelanggaranRuleSpec(16, "R-16", PedomanRiskCategory.RINGAN, "Keluar-masuk kamar atau area asrama saat jam istirahat/malam tanpa izin yang jelas.", 10, "Teguran lisan, konfirmasi keperluan, dan penegasan izin keluar-masuk kamar."),
        PelanggaranRuleSpec(17, "R-17", PedomanRiskCategory.RINGAN, "Menggunakan fasilitas belajar, perpustakaan, laboratorium, atau ruang ibadah tidak sesuai aturan.", 10, "Edukasi penggunaan fasilitas bersama secara tertib dan tanggung jawab."),
        PelanggaranRuleSpec(18, "R-18", PedomanRiskCategory.RINGAN, "Melakukan kerusakan ringan pada meja, kursi, pintu, jendela, atau fasilitas sekolah/asrama karena kelalaian.", 15, "Klarifikasi kejadian dan pembinaan tanggung jawab merawat sarana (perbaikan restoratif)."),
        PelanggaranRuleSpec(19, "R-19", PedomanRiskCategory.RINGAN, "Mengucapkan kata-kata kasar, umpatan, atau berbahasa tidak sopan tanpa unsur kekerasan berat.", 15, "Teguran empatik, refleksi komunikasi santun, dan pembinaan adab bertutur kata."),
        PelanggaranRuleSpec(20, "R-20", PedomanRiskCategory.RINGAN, "Melakukan catcalling ringan (siulan, godaan verbal, atau komentar bernuansa seksual sesaat).", 15, "Teguran tegas tertutup, edukasi batas penghargaan diri/orang lain, dan pantau pengulangan."),
        PelanggaranRuleSpec(21, "R-21", PedomanRiskCategory.RINGAN, "Mengejek, menyindir, atau memberi julukan merendahkan kepada teman secara terbatas/awal.", 10, "Mediasi ringan, edukasi anti-perundungan, dan ajakan meminta maaf tulus."),
        PelanggaranRuleSpec(22, "R-22", PedomanRiskCategory.RINGAN, "Terlibat adu mulut atau konflik ringan antarpeserta didik tanpa kontak fisik berat.", 10, "Pemisahan sementara, mediasi damai, dan klarifikasi pemicu konflik."),
        PelanggaranRuleSpec(23, "R-23", PedomanRiskCategory.RINGAN, "Berbohong atau memberikan keterangan tidak jujur pada hal kecil yang belum berdampak serius.", 10, "Dialog reflektif menumbuhkan keberanian jujur tanpa mempermalukan siswa."),
        PelanggaranRuleSpec(24, "R-24", PedomanRiskCategory.RINGAN, "Mengalami kesulitan awal adaptasi terhadap lingkungan sekolah, asrama, atau relasi sosial ringan.", 5, "Pendampingan hangat wali asuh, pengenalan teman sebaya, dan pemantauan kenyamanan anak."),

        // SEDANG (S-01 .. S-16) — 16 Pasal
        PelanggaranRuleSpec(25, "S-01", PedomanRiskCategory.SEDANG, "Merokok atau menggunakan rokok tembakau maupun rokok elektrik/vape di lingkungan sekolah/asrama.", 30, "Penanganan awal ≤ 2×24 jam, konseling edukasi kesehatan, libatkan orang tua/wali, & koordinasi Satgas SR."),
        PelanggaranRuleSpec(26, "S-02", PedomanRiskCategory.SEDANG, "Menawarkan, membagikan, atau mengajak peserta didik lain merokok atau memakai vape.", 35, "Penanganan awal ≤ 2×24 jam, konseling intensif, keterlibatan orang tua/wali, & evaluasi lingkungan kamar."),
        PelanggaranRuleSpec(27, "S-03", PedomanRiskCategory.SEDANG, "Membuang pembalut, tisu basah, popok, atau sampah padat ke dalam kloset/toilet/saluran hingga menyumbat.", 25, "Penanganan awal ≤ 2×24 jam, edukasi sanitasi & kesehatan reproduksi privat, serta tanggung jawab perbaikan."),
        PelanggaranRuleSpec(28, "S-04", PedomanRiskCategory.SEDANG, "Meninggalkan kotoran, noda cairan tubuh, atau limbah yang mencemari kamar mandi/toilet secara berulang.", 25, "Penanganan awal ≤ 2×24 jam, edukasi kebersihan diri privat tanpa stigma, & cek kesehatan bila perlu."),
        PelanggaranRuleSpec(29, "S-05", PedomanRiskCategory.SEDANG, "Meninggalkan lingkungan sekolah atau asrama tanpa izin resmi dari guru, wali asuh, atau wali asrama.", 25, "Penanganan awal ≤ 2×24 jam, penelusuran keselamatan anak, koordinasi orang tua, & konseling."),
        PelanggaranRuleSpec(30, "S-06", PedomanRiskCategory.SEDANG, "Pulang ke rumah tanpa izin atau kabur dari asrama yang memicu risiko keselamatan atau putus sekolah.", 40, "Penanganan awal ≤ 2×24 jam, penjangkauan anak & keluarga, asesmen kerentanan, & laporan Satgas SR."),
        PelanggaranRuleSpec(31, "S-07", PedomanRiskCategory.SEDANG, "Tidak masuk sekolah atau tidak mengikuti kegiatan wajib secara berulang/kronis tanpa alasan sah.", 30, "Penanganan awal ≤ 2×24 jam, penelusuran akar masalah (akademik/sosial/keluarga) & rencana pendampingan."),
        PelanggaranRuleSpec(32, "S-08", PedomanRiskCategory.SEDANG, "Melakukan pelanggaran tata tertib secara berulang atau memicu konflik berulang dengan teman, guru, atau staf.", 25, "Penanganan awal ≤ 2×24 jam, mediasi terstruktur, pembinaan intensif, & koordinasi wali kelas/asrama."),
        PelanggaranRuleSpec(33, "S-09", PedomanRiskCategory.SEDANG, "Melakukan perundungan (bullying) berulang secara verbal, sosial, atau fisik ringan, termasuk catcalling berulang.", 40, "Penanganan awal ≤ 2×24 jam, perlindungan korban, konseling pelaku & korban, libatkan orang tua, & Satgas SR.", isMandatorySensitive = true),
        PelanggaranRuleSpec(34, "S-10", PedomanRiskCategory.SEDANG, "Menunjukkan indikasi awal kekerasan fisik ringan, kekerasan emosional, pengucilan sosial, atau pengabaian.", 30, "Penanganan awal ≤ 2×24 jam, asesmen perlindungan anak, konseling psikososial, & koordinasi Satgas SR.", isMandatorySensitive = true),
        PelanggaranRuleSpec(35, "S-11", PedomanRiskCategory.SEDANG, "Menunjukkan gejala kecemasan, stres, depresi tingkat sedang, atau penurunan motivasi belajar signifikan.", 25, "Penanganan awal ≤ 2×24 jam, sesi konseling empatik, pendampingan psikososial berkala, & rujukan bila perlu.", isMandatorySensitive = true),
        PelanggaranRuleSpec(36, "S-12", PedomanRiskCategory.SEDANG, "Menjalin kedekatan romantis atau berpacaran dengan perilaku yang melanggar batas kepatutan dan tata tertib.", 20, "Penanganan awal ≤ 2×24 jam, bimbingan batas relasi sehat & etika pergaulan berasrama."),
        PelanggaranRuleSpec(37, "S-13", PedomanRiskCategory.SEDANG, "Melakukan perilaku intoleransi, diskriminasi, atau penghinaan terhadap suku, agama, latar belakang, maupun disabilitas.", 35, "Penanganan awal ≤ 2×24 jam, mediasi pemulihan martabat korban, edukasi kebinekaan, & koordinasi Satgas SR."),
        PelanggaranRuleSpec(38, "S-14", PedomanRiskCategory.SEDANG, "Melakukan kecurangan akademik atau menyontek secara terstruktur atau berulang.", 20, "Penanganan awal ≤ 2×24 jam, pembinaan integritas akademik, dan evaluasi ulang tugas oleh guru."),
        PelanggaranRuleSpec(39, "S-15", PedomanRiskCategory.SEDANG, "Mengambil, meminjam tanpa izin, atau menghilangkan barang milik teman, guru, atau inventaris asrama.", 30, "Penanganan awal ≤ 2×24 jam, klarifikasi tertutup, pemulihan/penggantian barang secara restoratif, & konseling."),
        PelanggaranRuleSpec(40, "S-16", PedomanRiskCategory.SEDANG, "Berbohong atau memalsukan keterangan/dokumen yang berdampak pada pembinaan atau ketertiban sekolah/asrama.", 25, "Penanganan awal ≤ 2×24 jam, verifikasi dokumen/izin bersama orang tua/wali, & pembinaan kejujuran."),

        // BERAT / KOMPLEKS (B-01 .. B-12) — 12 Pasal
        PelanggaranRuleSpec(41, "B-01", PedomanRiskCategory.BERAT, "Terlibat perkelahian fisik antarpeserta didik atau pengeroyokan yang menimbulkan luka berat, disabilitas, atau kerugian material.", 75, "Penanganan awal ≤ 1×24 jam: pertolongan medis segera, pisahkan pihak, amankan korban, wajib eskalasi Satgas Pusat."),
        PelanggaranRuleSpec(42, "B-02", PedomanRiskCategory.BERAT, "Melakukan pemerasan, pemalakan, atau ancaman kekerasan/intimidasi terhadap siswa lain (termasuk memakai benda tumpul/alat).", 75, "Penanganan awal ≤ 1×24 jam: amankan benda/ancaman, lindungi korban, panggil orang tua, wajib eskalasi Satgas Pusat."),
        PelanggaranRuleSpec(43, "B-03", PedomanRiskCategory.BERAT, "Melakukan perlawanan fisik atau tindakan kekerasan terhadap guru, wali asuh, wali asrama, atau tenaga kependidikan.", 80, "Penanganan awal ≤ 1×24 jam: amankan situasi tanpa kekerasan balik, dokumentasi faktual, wajib eskalasi Satgas Pusat."),
        PelanggaranRuleSpec(44, "B-04", PedomanRiskCategory.BERAT, "Melakukan kekerasan fisik atau psikis berat yang mengancam keselamatan, kesehatan mental, atau martabat peserta didik.", 85, "Penanganan awal ≤ 1×24 jam: perlindungan korban segera, layanan psikologis/medis, & wajib eskalasi Satgas Pusat."),
        PelanggaranRuleSpec(45, "B-05", PedomanRiskCategory.BERAT, "Menyimpan, mengonsumsi, atau mengedarkan minuman beralkohol, narkotika, psikotropika, dan zat terlarang lainnya.", 90, "Penanganan awal ≤ 1×24 jam: amankan barang bukti, pemeriksaan medis/rehab sosial, wajib eskalasi Satgas Pusat."),
        PelanggaranRuleSpec(46, "B-06", PedomanRiskCategory.BERAT, "Membawa, menyimpan, menyembunyikan, atau menggunakan senjata tajam, senjata api, bahan peledak, atau benda berbahaya.", 90, "Penanganan awal ≤ 1×24 jam: amankan benda berbahaya secara aman, asesmen ancaman, wajib eskalasi Satgas Pusat."),
        PelanggaranRuleSpec(47, "B-07", PedomanRiskCategory.BERAT, "Mengakses, menyimpan, menonton, atau menyebarkan konten pornografi/asusila maupun melakukan pornoaksi.", 75, "Penanganan awal ≤ 1×24 jam (RAHASIA): amankan perangkat/konten, cegah penyebaran, wajib eskalasi Satgas Pusat.", isMandatorySensitive = true),
        PelanggaranRuleSpec(48, "B-08", PedomanRiskCategory.BERAT, "Melakukan pelecehan seksual, grooming, perbuatan asusila, atau kekerasan seksual.", 100, "Penanganan awal ≤ 1×24 jam (SANGAT RAHASIA): perlindungan & visum/medis korban, rujukan UPT PPA/psikolog, wajib eskalasi Satgas Pusat.", isMandatorySensitive = true),
        PelanggaranRuleSpec(49, "B-09", PedomanRiskCategory.BERAT, "Mengalami atau terlibat eksploitasi maupun perdagangan anak, penelantaran berat, kehamilan, atau kondisi darurat perlindungan anak.", 100, "Penanganan awal ≤ 1×24 jam (SANGAT RAHASIA): aktivasi darurat perlindungan anak, layanan medis/UPT PPA, wajib eskalasi Satgas Pusat.", isMandatorySensitive = true),
        PelanggaranRuleSpec(50, "B-10", PedomanRiskCategory.BERAT, "Melakukan tindakan atau ancaman menyakiti diri sendiri (self-harm), risiko/percobaan bunuh diri, atau gangguan mental berat.", 100, "Penanganan awal ≤ 1×24 jam (DARURAT RAHASIA): pendampingan 24 jam tanpa ditinggal sendiri, rujukan psikiater/RS, wajib eskalasi Satgas Pusat.", isMandatorySensitive = true),
        PelanggaranRuleSpec(51, "B-11", PedomanRiskCategory.BERAT, "Melakukan tindak pidana, berhadapan dengan hukum, atau kasus dengan ancaman tinggi dan perhatian publik.", 90, "Penanganan awal ≤ 1×24 jam: koordinasi Kepala Sekolah, Dinas Sosial/UPT PPA, pendampingan hukum anak, wajib eskalasi Satgas Pusat."),
        PelanggaranRuleSpec(52, "B-12", PedomanRiskCategory.BERAT, "Merusak, membongkar, atau menghilangkan sarana-prasarana secara berat maupun memicu bahaya kebakaran/keselamatan.", 75, "Penanganan awal ≤ 1×24 jam: mitigasi bahaya/api/listrik, pengamanan area, laporan Kepala Sekolah & wajib eskalasi Satgas Pusat.")
    )

    val DEFAULT_REWARD_RULES: List<PelanggaranRuleSpec> = listOf(
        // KEBAIKAN / REWARD (K-01 .. K-08) — 8 Pasal Pengurangan Poin & Apresiasi
        PelanggaranRuleSpec(53, "K-01", PedomanRiskCategory.REWARD, "Melaksanakan puasa sunnah (Senin-Kamis / Ayyamul Bidh / Daud) secara tertib dan penuh.", 2, "Verifikasi Wali Asuh pada catatan puasa sunnah. Mengurangi poin pelanggaran atau menjadi poin apresiasi."),
        PelanggaranRuleSpec(54, "K-02", PedomanRiskCategory.REWARD, "Menyelesaikan hukuman edukatif, sanksi pembinaan, atau tugas restoratif dengan tuntas dan bertanggung jawab.", 5, "Verifikasi Wali Asuh/Satgas SR. Mengurangi skor poin tanpa menghapus catatan pelanggaran berat atau penanganan darurat."),
        PelanggaranRuleSpec(55, "K-03", PedomanRiskCategory.REWARD, "Menjaga ketertiban ibadah berjamaah, doa rutin, atau kegiatan keagamaan penuh tanpa absen.", 2, "Apresiasi kedisiplinan spiritual harian yang konsisten di sekolah dan asrama."),
        PelanggaranRuleSpec(56, "K-04", PedomanRiskCategory.REWARD, "Membantu menjaga kebersihan, kerapian, dan ketertiban kamar, kelas, atau area asrama secara sukarela.", 3, "Apresiasi inisiatif kepedulian kebersihan dan tanggung jawab lingkungan bersama."),
        PelanggaranRuleSpec(57, "K-05", PedomanRiskCategory.REWARD, "Menunjukkan sikap tolong-menolong, jujur, atau kepedulian sosial positif kepada teman dan warga asrama.", 3, "Apresiasi karakter mulia, empati, dan keteladanan pergaulan positif."),
        PelanggaranRuleSpec(58, "K-06", PedomanRiskCategory.REWARD, "Meraih prestasi akademik, hafalan, lomba, atau karya positif yang membanggakan sekolah/asrama.", 5, "Dokumentasikan capaian prestasi siswa dan berikan pengakuan apresiasi di hadapan teman sebaya."),
        PelanggaranRuleSpec(59, "K-07", PedomanRiskCategory.REWARD, "Menunjukkan keteladanan disiplin, kerapian, dan adab sopan santun penuh selama sepekan tanpa pelanggaran.", 4, "Evaluasi mingguan Wali Asuh sebagai penguatan perilaku positif (positive reinforcement)."),
        PelanggaranRuleSpec(60, "K-08", PedomanRiskCategory.REWARD, "Menjalankan tugas pengabdian sosial, piket ekstra, atau bakti asrama secara amanah.", 5, "Verifikasi pembina kegiatan atas komitmen pengabdian restoratif siswa.")
    )

    val RULES: List<PelanggaranRuleSpec> = VIOLATION_RULES + DEFAULT_REWARD_RULES

    private val byCodeMap: Map<String, PelanggaranRuleSpec> =
        RULES.associateBy { it.code.uppercase(Locale.ROOT) }

    val SENSITIVE_RULE_CODES: Set<String> =
        VIOLATION_RULES.filter { it.isMandatorySensitive && it.category == PedomanRiskCategory.BERAT }
            .map { it.code }
            .toSet()

    fun findRule(code: String?): PelanggaranRuleSpec? {
        val clean = code?.trim()?.uppercase(Locale.ROOT).orEmpty()
        return byCodeMap[clean]
    }

    fun findRule(
        code: String?,
        schoolRules: List<PelanggaranRule>,
        schoolId: String = ""
    ): PelanggaranRuleSpec? {
        val clean = code?.trim()?.uppercase(Locale.ROOT).orEmpty()
        if (clean.isBlank()) return null
        val customMatch = schoolRules
            .filter { !it.isDeleted && (schoolId.isBlank() || it.schoolId.equals(schoolId, ignoreCase = true)) }
            .firstOrNull { it.code.trim().uppercase(Locale.ROOT) == clean }
        return customMatch?.toRuleSpec() ?: byCodeMap[clean]
    }

    fun defaultSchoolRules(
        schoolId: String,
        updatedBy: String = "Sistem",
        nowMillis: Long = 0L
    ): List<PelanggaranRule> {
        val cleanSchool = schoolId.trim().ifBlank { "SRT1-KDR" }
        return RULES.map { spec ->
            PelanggaranRule(
                id = 0L,
                schoolId = cleanSchool,
                sortOrder = spec.number,
                code = spec.code,
                riskCategory = spec.category.code,
                description = spec.description,
                defaultPoints = spec.defaultPoints,
                initialHandling = spec.initialHandling,
                isMandatorySensitive = spec.isMandatorySensitive,
                isActive = true,
                isDeleted = false,
                updatedBy = updatedBy,
                createdAt = nowMillis,
                updatedAt = nowMillis
            )
        }
    }

    fun defaultRewardRules(
        schoolId: String,
        updatedBy: String = "Sistem",
        nowMillis: Long = 0L
    ): List<PelanggaranRule> {
        val cleanSchool = schoolId.trim().ifBlank { "SRT1-KDR" }
        return DEFAULT_REWARD_RULES.map { spec ->
            PelanggaranRule(
                id = 0L,
                schoolId = cleanSchool,
                sortOrder = spec.number,
                code = spec.code,
                riskCategory = spec.category.code,
                description = spec.description,
                defaultPoints = spec.defaultPoints,
                initialHandling = spec.initialHandling,
                isMandatorySensitive = false,
                isActive = true,
                isDeleted = false,
                updatedBy = updatedBy,
                createdAt = nowMillis,
                updatedAt = nowMillis
            )
        }
    }

    fun resolveRulesForSchool(
        schoolRules: List<PelanggaranRule>,
        schoolId: String = "",
        includeInactive: Boolean = false
    ): List<PelanggaranRuleSpec> {
        val activeScoped = schoolRules
            .filter { !it.isDeleted && (schoolId.isBlank() || it.schoolId.equals(schoolId, ignoreCase = true)) }
        if (activeScoped.isEmpty()) return RULES
        return activeScoped
            .filter { includeInactive || it.isActive }
            .sortedWith(
                compareBy<PelanggaranRule> { PedomanRiskCategory.fromCode(it.riskCategory).ordinal }
                    .thenBy { it.sortOrder }
                    .thenBy { it.code.uppercase(Locale.ROOT) }
            )
            .mapIndexed { idx, rule ->
                rule.toRuleSpec().let { spec ->
                    if (spec.number <= 0) spec.copy(number = idx + 1) else spec
                }
            }
    }

    fun suggestNextCode(
        existingRules: List<PelanggaranRule>,
        category: PedomanRiskCategory
    ): String {
        val prefix = when (category) {
            PedomanRiskCategory.RINGAN -> "R"
            PedomanRiskCategory.SEDANG -> "S"
            PedomanRiskCategory.BERAT -> "B"
            PedomanRiskCategory.REWARD -> "K"
        }
        val existingNums = existingRules
            .filter { !it.isDeleted }
            .mapNotNull { rule ->
                val clean = rule.code.trim().uppercase(Locale.ROOT)
                if (!clean.startsWith("$prefix-")) null
                else clean.removePrefix("$prefix-").toIntOrNull()
            }
        val nextNum = (existingNums.maxOrNull() ?: 0) + 1
        return "$prefix-${nextNum.toString().padStart(2, '0')}"
    }

    fun rulesByCategory(category: PedomanRiskCategory?): List<PelanggaranRuleSpec> {
        return if (category == null) RULES else RULES.filter { it.category == category }
    }

    fun evaluateCumulativeStage(totalPoints: Int, hasBeratOrEscalated: Boolean): CumulativeThresholdBand {
        return when {
            hasBeratOrEscalated || totalPoints >= 80 -> CumulativeThresholdBand.ESKALASI_MAKSIMAL
            totalPoints >= 50 -> CumulativeThresholdBand.KONFERENSI_KASUS
            totalPoints >= 20 -> CumulativeThresholdBand.PERINGATAN_INTENSIF
            else -> CumulativeThresholdBand.PEMBINAAN_DASAR
        }
    }
}

object PelanggaranHelper {
    const val STATUS_BARU = "BARU"
    const val STATUS_PEMBINAAN = "PEMBINAAN"
    const val STATUS_CASE_CONFERENCE = "CASE_CONFERENCE"
    const val STATUS_ESKALASI_PUSAT = "ESKALASI_PUSAT"
    const val STATUS_SELESAI = "SELESAI"

    const val LOG_INPUT = "INPUT_KASUS"
    const val LOG_EDIT = "EDIT_KASUS"
    const val LOG_FOLLOW_UP = "TINDAK_LANJUT"
    const val LOG_ESCALATE = "ESKALASI_PUSAT"
    const val LOG_LINK_KONSELING = "TAUT_KONSELING"
    const val LOG_PARENT_NOTIFIED = "KABAR_ORTU"
    const val LOG_RESOLVED = "SELESAI_PEMBINAAN"
    const val LOG_DELETE = "HAPUS_KASUS"
    const val LOG_REWARD = "REWARD_KEBAIKAN"
    const val LOG_PUNISHMENT_REDUCTION = "PENEBUSAN_HUKUMAN"

    fun isRewardRecord(record: PelanggaranRecord): Boolean {
        return PedomanRiskCategory.fromCode(record.riskCategory).isReward
    }

    val LOCATIONS: List<String> = listOf(
        "Kelas",
        "Asrama / Kamar",
        "Toilet / Sanitasi",
        "Area Sekolah",
        "Luar Sekolah"
    )

    val FOLLOW_UP_STATUSES: List<String> = listOf(
        STATUS_BARU,
        STATUS_PEMBINAAN,
        STATUS_CASE_CONFERENCE,
        STATUS_ESKALASI_PUSAT,
        STATUS_SELESAI
    )

    fun statusLabel(status: String, isEn: Boolean): String {
        return when (status.trim().uppercase(Locale.ROOT)) {
            STATUS_BARU -> if (isEn) "New Report" else "Laporan Baru"
            STATUS_PEMBINAAN -> if (isEn) "Coaching Active" else "Dalam Pembinaan"
            STATUS_CASE_CONFERENCE -> if (isEn) "Case Conference" else "Konferensi Kasus"
            STATUS_ESKALASI_PUSAT -> if (isEn) "Central Satgas Escalated" else "Eskalasi Satgas Pusat"
            STATUS_SELESAI -> if (isEn) "Resolved" else "Selesai Pembinaan"
            else -> if (isEn) "In Progress" else "Diproses"
        }
    }

    fun matchesStudent(record: PelanggaranRecord, student: ChildStudent): Boolean {
        val sameSchool = record.schoolId.isBlank() || student.schoolId.isBlank() ||
            record.schoolId.equals(student.schoolId, ignoreCase = true)
        if (!sameSchool) return false

        val cleanRecNik = StudentCsvParser.cleanDigitsOnly(record.studentNik)
        val cleanStNik = StudentCsvParser.cleanDigitsOnly(student.nik)
        return (student.id > 0L && record.studentId == student.id) ||
            (cleanStNik.isNotBlank() && cleanRecNik == cleanStNik) ||
            (student.nis.isNotBlank() && record.studentNis.equals(student.nis, ignoreCase = true)) ||
            (record.studentName.isNotBlank() && record.studentName.equals(student.name, ignoreCase = true))
    }

    fun recordsForStudent(records: List<PelanggaranRecord>, student: ChildStudent): List<PelanggaranRecord> {
        return records
            .filter { !it.isDeleted && matchesStudent(it, student) }
            .sortedWith(
                compareByDescending<PelanggaranRecord> { it.incidentDate.takeIf { d -> d > 0L } ?: it.createdAt }
                    .thenByDescending { it.updatedAt }
            )
    }

    fun logsForStudent(logs: List<PelanggaranLog>, student: ChildStudent, recordIds: Set<Long>): List<PelanggaranLog> {
        return logs
            .filter { log ->
                (student.id > 0L && log.studentId == student.id) ||
                    (log.recordId > 0L && log.recordId in recordIds) ||
                    (log.studentName.isNotBlank() && log.studentName.equals(student.name, ignoreCase = true))
            }
            .sortedByDescending { it.createdAt }
    }

    fun computeSlaDeadline(incidentMillis: Long, category: PedomanRiskCategory): Long {
        if (category.slaHours <= 0) return 0L
        val base = if (incidentMillis > 0L) incidentMillis else System.currentTimeMillis()
        return base + category.slaHours * 3_600_000L
    }

    fun isSlaOverdue(record: PelanggaranRecord, nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (record.isDeleted) return false
        if (isRewardRecord(record)) return false
        if (record.followUpStatus == STATUS_SELESAI) return false
        if (record.slaDeadlineAt <= 0L) return false
        return nowMillis > record.slaDeadlineAt
    }

    fun formatSlaCountdown(
        record: PelanggaranRecord,
        nowMillis: Long = System.currentTimeMillis(),
        isEn: Boolean = false
    ): String {
        val cat = PedomanRiskCategory.fromCode(record.riskCategory)
        if (cat.isReward) {
            return if (isEn) "Point Reduction & Appreciation" else "Pengurangan Poin & Apresiasi"
        }
        if (record.followUpStatus == STATUS_SELESAI) {
            return if (isEn) "SLA Met / Closed" else "Penanganan Selesai"
        }
        if (cat == PedomanRiskCategory.RINGAN || record.slaDeadlineAt <= 0L) {
            val warningLabel = if (record.verbalWarningOrder in 1..3) {
                if (isEn) "Verbal Warning ${record.verbalWarningOrder}/3" else "Teguran Lisan ke-${record.verbalWarningOrder}/3"
            } else {
                if (isEn) "Direct Coaching" else "Pembinaan Langsung"
            }
            return warningLabel
        }
        val diff = record.slaDeadlineAt - nowMillis
        val absHours = (abs(diff) / 3_600_000L).toInt()
        val remMins = ((abs(diff) % 3_600_000L) / 60_000L).toInt()
        return if (diff < 0L) {
            if (isEn) "Overdue ${absHours}h ${remMins}m" else "Lewat Batas ${absHours}j ${remMins}m"
        } else {
            if (isEn) "${absHours}h ${remMins}m left" else "Sisa ${absHours}j ${remMins}m"
        }
    }

    fun isRecordConfidential(record: PelanggaranRecord): Boolean {
        return record.isConfidential || record.ruleCode.uppercase(Locale.ROOT) in PedomanPelanggaranCatalog.SENSITIVE_RULE_CODES
    }

    /**
     * Aturan kerahasiaan kasus sensitif (B-07 s/d B-10 atau ditandai Rahasia):
     * hanya dapat dilihat pelapor, Wali Asuh pendamping siswa terkait, Admin Sekolah/Satgas SR, atau Superadmin.
     * Orang tua/wali maupun staf luar sekolah tidak pernah diberi akses detail kasus sensitif.
     */
    fun canViewSensitiveDetails(
        record: PelanggaranRecord,
        currentUsername: String?,
        currentWaliName: String,
        isAdmin: Boolean,
        userRole: UserRole
    ): Boolean {
        if (userRole == UserRole.PARENT || userRole == UserRole.NOT_LOGGED_IN) return false
        if (!isRecordConfidential(record)) return true
        if (isAdmin || userRole == UserRole.ADMIN || userRole == UserRole.SUPERADMIN) return true

        val cleanUser = currentUsername.orEmpty().trim()
        val cleanWali = currentWaliName.trim()
        if (cleanUser.isNotBlank()) {
            if (record.reportedByUsername.equals(cleanUser, ignoreCase = true)) return true
            if (record.assignedWaliUsername.equals(cleanUser, ignoreCase = true)) return true
        }
        if (cleanWali.isNotBlank() && record.reportedByName.equals(cleanWali, ignoreCase = true)) {
            return true
        }
        return false
    }

    /**
     * Hak edit dan hapus catatan pelanggaran:
     * - Admin Sekolah / Superadmin: penuh.
     * - Pelapor asli catatan: dapat mengedit/menghapus catatannya sendiri.
     * - Anak Admin Utama (`isAnakAdminSekolah`): dapat mengedit dan menghapus catatan pelanggaran siapa pun,
     *   tetapi tetap dibatasi dari kasus rahasia pihak lain yang tidak boleh ia lihat (`!canViewSensitiveDetails`).
     */
    fun canManageRecord(
        record: PelanggaranRecord,
        currentUsername: String?,
        currentWaliName: String,
        isAdmin: Boolean,
        userRole: UserRole,
        isAnakAdminSekolah: Boolean = false
    ): Boolean {
        if (userRole == UserRole.PARENT || userRole == UserRole.NOT_LOGGED_IN) return false
        if (isAdmin || userRole == UserRole.ADMIN || userRole == UserRole.SUPERADMIN) return true

        val cleanUser = currentUsername.orEmpty().trim()
        val cleanWali = currentWaliName.trim()
        val isOwner = (cleanUser.isNotBlank() && record.reportedByUsername.equals(cleanUser, ignoreCase = true)) ||
            (cleanWali.isNotBlank() && record.reportedByName.equals(cleanWali, ignoreCase = true))
        if (isOwner) return true

        if (isAnakAdminSekolah) {
            return !isRecordConfidential(record) || canViewSensitiveDetails(
                record = record,
                currentUsername = currentUsername,
                currentWaliName = currentWaliName,
                isAdmin = false,
                userRole = userRole
            )
        }
        return false
    }

    fun computeStudentSummary(
        records: List<PelanggaranRecord>,
        student: ChildStudent,
        nowMillis: Long = System.currentTimeMillis()
    ): StudentDisciplineSummary {
        val stRecs = recordsForStudent(records, student)
        val violationRecs = stRecs.filter { !isRewardRecord(it) }
        val rewardRecs = stRecs.filter { isRewardRecord(it) }
        val grossViolationPts = violationRecs.sumOf { it.points.coerceAtLeast(0) }
        val totalRewardPts = rewardRecs.sumOf { it.points.coerceAtLeast(0) }
        // Poin pelanggaran tidak pernah minus; kelebihan poin kebaikan otomatis berubah menjadi Poin Apresiasi.
        val netViolationPts = (grossViolationPts - totalRewardPts).coerceAtLeast(0)
        val appreciationPts = (totalRewardPts - grossViolationPts).coerceAtLeast(0)
        val ringan = violationRecs.count { PedomanRiskCategory.fromCode(it.riskCategory) == PedomanRiskCategory.RINGAN }
        val sedang = violationRecs.count { PedomanRiskCategory.fromCode(it.riskCategory) == PedomanRiskCategory.SEDANG }
        val berat = violationRecs.count { PedomanRiskCategory.fromCode(it.riskCategory) == PedomanRiskCategory.BERAT }
        val openCases = violationRecs.count { it.followUpStatus != STATUS_SELESAI }
        val overdue = violationRecs.count { isSlaOverdue(it, nowMillis) }
        // Untuk pelanggaran Berat, catatan pelanggaran & status penanganan darurat tetap utuh meski poin berkurang.
        val hasBerat = berat > 0 || violationRecs.any { it.escalatedToSatgasPusat }
        return StudentDisciplineSummary(
            student = student,
            totalPoints = netViolationPts,
            ringanCount = ringan,
            sedangCount = sedang,
            beratCount = berat,
            verbalWarningsCount = ringan,
            openCasesCount = openCases,
            overdueSlaCount = overdue,
            hasBeratOrEscalated = hasBerat,
            thresholdBand = PedomanPelanggaranCatalog.evaluateCumulativeStage(netViolationPts, hasBerat),
            latestRecord = stRecs.firstOrNull(),
            grossViolationPoints = grossViolationPts,
            totalRewardPoints = totalRewardPts,
            appreciationPoints = appreciationPts,
            rewardCount = rewardRecs.size
        )
    }

    fun computeSchoolStats(
        records: List<PelanggaranRecord>,
        nowMillis: Long = System.currentTimeMillis()
    ): SchoolPelanggaranStats {
        val activeAll = records.filter { !it.isDeleted }
        val activeViolations = activeAll.filter { !isRewardRecord(it) }
        val activeRewards = activeAll.filter { isRewardRecord(it) }
        return SchoolPelanggaranStats(
            totalCases = activeViolations.size,
            activeCases = activeViolations.count { it.followUpStatus != STATUS_SELESAI },
            ringanCount = activeViolations.count { PedomanRiskCategory.fromCode(it.riskCategory) == PedomanRiskCategory.RINGAN },
            sedangCount = activeViolations.count { PedomanRiskCategory.fromCode(it.riskCategory) == PedomanRiskCategory.SEDANG },
            beratCount = activeViolations.count { PedomanRiskCategory.fromCode(it.riskCategory) == PedomanRiskCategory.BERAT },
            overdueSlaCount = activeViolations.count { isSlaOverdue(it, nowMillis) },
            escalatedCount = activeViolations.count { it.escalatedToSatgasPusat || it.followUpStatus == STATUS_ESKALASI_PUSAT },
            studentsWithPointsCount = activeViolations.map { it.studentId.takeIf { id -> id > 0L } ?: it.studentName.lowercase(Locale.ROOT) }.distinct().size,
            rewardRecordsCount = activeRewards.size,
            totalRewardPointsAwarded = activeRewards.sumOf { it.points.coerceAtLeast(0) }
        )
    }

    fun nextVerbalWarningOrder(existingStudentRecords: List<PelanggaranRecord>): Int {
        val priorRingan = existingStudentRecords.count {
            !it.isDeleted && PedomanRiskCategory.fromCode(it.riskCategory) == PedomanRiskCategory.RINGAN
        }
        return (priorRingan + 1).coerceAtLeast(1)
    }
}
