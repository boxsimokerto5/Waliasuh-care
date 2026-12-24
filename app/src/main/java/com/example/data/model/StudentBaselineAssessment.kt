package com.example.data.model

import com.example.util.StudentClassifier
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class BaselineCompletionStats(
    val filledCount: Int = 0,
    val totalCount: Int = 37,
    val percent: Int = 0,
    val priorityDone: Int = 0,
    val priorityTotal: Int = 19,
    val completedSections: Set<String> = emptySet()
)

data class StudentBaselineAssessment(
    val noteId: Long = 0L,
    val studentId: Long = 0L,
    val schoolId: String = "SRT1-KDR",
    val status: String = StudentBaselineAssessmentHelper.STATUS_DRAFT,
    val sourceRole: String = "Orang Tua",
    val filledByName: String = "",
    val assessmentDate: String = "",
    val updatedAt: Long = System.currentTimeMillis(),

    // A. Identitas & Administrasi Awal (Prioritas Hari Ke-1)
    val a01FullName: String = "",
    val a01Nickname: String = "",
    val a02NikNisn: String = "",
    val a02PrevSchool: String = "",
    val a03GenderBirthRoom: String = "",
    val a04HandoverGuardian: String = "",
    val a05EmergencyPrimary: String = "",
    val a05EmergencyBackup: String = "",
    val a06Documents: List<String> = emptyList(),
    val a06Notes: String = "",

    // B. Latar Belakang Keluarga & Lingkungan Rumah (Lanjutan; B01 & B05 Sensitif)
    val b01FamilyStatus: String = "",
    val b02HouseholdMembers: String = "",
    val b03ParentOccupation: String = "",
    val b04EconomyFacilities: String = "",
    val b05MajorEvents: String = "",
    val b06CommunicationPattern: String = "",
    val b07AuthorizedPickup: String = "",

    // C. Kesehatan Fisik, Medis & Rujukan (Prioritas Hari Ke-1; C03 & C04 Pinned)
    val c01ChronicIllness: List<String> = emptyList(),
    val c01Notes: String = "",
    val c02HospitalSurgeryHistory: String = "",
    val c03Allergies: String = "",
    val c04RoutineMeds: String = "",
    val c05ImmunizationHealthInsurance: String = "",
    val c06SensoryMotorIssues: String = "",
    val c07StressFatigueSymptoms: String = "",

    // D. Pola Makan, Tidur & Kebersihan Diri / ADL (Prioritas Hari Ke-1; D03 Pinned; D06 khusus siswi)
    val d01EatingHabits: String = "",
    val d02SleepPatterns: String = "",
    val d03BedwettingFrequency: String = "",
    val d03NightProtectionNotes: String = "",
    val d04SelfCareScale: String = "",
    val d04SelfCareNotes: String = "",
    val d05ChoreScale: String = "",
    val d05ChoreNotes: String = "",
    val d06MenstruationStatus: String = "",
    val d06MenstruationNotes: String = "",

    // E. Psikologis, Emosi, Trauma & Relasi Sosial (Lanjutan; E02 Pinned; E03 & E04 Sensitif)
    val e01DominantTraits: List<String> = emptyList(),
    val e01Notes: String = "",
    val e02EmotionTriggerAndSoothing: String = "",
    val e03BullyingHistory: String = "",
    val e03BullyingNotes: String = "",
    val e04RiskBehaviorHistory: String = "",
    val e04RiskBehaviorNotes: String = "",
    val e05BoardingReadiness: String = "",
    val e05BoardingNotes: String = "",
    val e06DailyLanguageDialect: String = "",

    // F. Gawai, Media Sosial & Keuangan Pribadi (Lanjutan)
    val f01ScreenDuration: String = "",
    val f01PeakHours: String = "",
    val f02FavoriteAppsAddiction: String = "",
    val f03AllowanceHabit: String = "",
    val f03AllowanceNotes: String = "",
    val f04ValuablesNotes: String = "",

    // G. Akademik, Gaya Belajar, Ibadah & Minat (Lanjutan)
    val g01AcademicSummary: String = "",
    val g02LearningBarriers: List<String> = emptyList(),
    val g02Notes: String = "",
    val g03LearningStyle: String = "",
    val g03HomeworkHabit: String = "",
    val g04WorshipHabit: String = "",
    val g04WorshipNotes: String = "",
    val g05TalentsHobbies: String = "",

    // H. Harapan, Persetujuan & Catatan Kritis Wali Asuh (H02 Sensitif; H03 Prioritas; H04 khusus Wali)
    val h01ParentHopes: String = "",
    val h02ConfidentialNotes: String = "",
    val h03AgreedRules: Boolean = false,
    val h03AgreedInspection: Boolean = false,
    val h03AgreedEmergency: Boolean = false,
    val h03ConsentSignedName: String = "",
    val h04RiskLevel: String = "",
    val h04RiskNote: String = "",
    val h04UpdatedBy: String = "",
    val h04UpdatedAt: Long = 0L,

    // Kontrol Akses Isi Orang Tua (default Terkunci; auto-kunci saat Orang Tua kirim)
    val isUnlockedForParent: Boolean = false,
    val lockUpdatedBy: String = "",
    val lockUpdatedAt: Long = 0L
)

object StudentBaselineAssessmentHelper {
    const val STATUS_DRAFT = "DRAFT"
    const val STATUS_SUBMITTED = "SUBMITTED"

    const val RISK_GREEN = "HIJAU"
    const val RISK_YELLOW = "KUNING"
    const val RISK_RED = "MERAH"

    val SECTION_KEYS = listOf("A", "B", "C", "D", "E", "F", "G", "H")
    val PRIORITY_SECTIONS = setOf("A", "C", "D")

    val DOC_OPTIONS = listOf("KIP", "SKTM", "BPJS/KIS", "Akta Kelahiran", "Kartu Keluarga")
    val FAMILY_STATUS_OPTIONS = listOf(
        "Orang tua lengkap",
        "Yatim",
        "Piatu",
        "Yatim piatu",
        "Broken home",
        "Perwalian"
    )
    val COMMUNICATION_OPTIONS = listOf(
        "Terbuka",
        "Kaku / jarang bicara",
        "Sering dimarahi",
        "Jarang bertemu"
    )
    val CHRONIC_ILLNESS_OPTIONS = listOf(
        "Tidak ada",
        "Asma",
        "Epilepsi",
        "Jantung",
        "Diabetes",
        "Maag / GERD",
        "TBC",
        "Lainnya"
    )
    val BEDWETTING_OPTIONS = listOf(
        "Tidak pernah",
        "Jarang (sesekali)",
        "Cukup sering (1-3x/minggu)",
        "Hampir setiap malam"
    )
    val INDEPENDENCE_SCALES = listOf("Mandiri", "Perlu Dibimbing", "Belum Bisa")
    val MENSTRUATION_OPTIONS = listOf(
        "Belum haid",
        "Sudah haid (teratur)",
        "Sudah haid (tidak teratur)"
    )
    val DOMINANT_TRAIT_OPTIONS = listOf(
        "Tenang",
        "Ceria",
        "Keras kepala",
        "Pemalu",
        "Mudah cemas",
        "Penyayang",
        "Aktif / enerjik",
        "Pendiam"
    )
    val YES_NO_OPTIONS = listOf("Tidak", "Ya")
    val BOARDING_READINESS_OPTIONS = listOf(
        "Antusias / Siap",
        "Ragu / Campur aduk",
        "Takut gelap / sendiri",
        "Belum pernah berpisah dengan ortu"
    )
    val SCREEN_TIME_OPTIONS = listOf(
        "Tidak pakai / < 1 jam",
        "1 - 2 jam / hari",
        "3 - 4 jam / hari",
        "> 4 jam / hari"
    )
    val ALLOWANCE_HABIT_OPTIONS = listOf(
        "Hemat / menabung",
        "Cepat habis",
        "Suka mentraktir",
        "Pernah berutang",
        "Mudah dimintai teman"
    )
    val LEARNING_BARRIER_OPTIONS = listOf(
        "Tidak ada hambatan khusus",
        "Sulit membaca",
        "Sulit berhitung",
        "Cepat bosan / sulit fokus",
        "Butuh pendampingan ekstra"
    )
    val LEARNING_STYLE_OPTIONS = listOf("Visual (gambar/bacaan)", "Auditori (mendengar)", "Kinestetik (praktik)")
    val WORSHIP_HABIT_OPTIONS = listOf(
        "Rutin mandiri",
        "Rutin perlu diingatkan",
        "Masih jarang / perlu dibimbing",
        "Menyesuaikan keyakinan siswa"
    )

    fun todayDateLabel(): String {
        return SimpleDateFormat("dd MMM yyyy", Locale("id", "ID")).format(Date())
    }

    fun prefillFromStudent(
        student: ChildStudent,
        existing: StudentBaselineAssessment? = null,
        filledByName: String = ""
    ): StudentBaselineAssessment {
        val base = existing ?: StudentBaselineAssessment(
            studentId = student.id,
            schoolId = student.schoolId.ifBlank { "SRT1-KDR" },
            sourceRole = "Orang Tua",
            filledByName = filledByName.ifBlank { "Orang Tua / Wali" },
            assessmentDate = todayDateLabel()
        )
        val birthInfo = buildString {
            val gender = student.gender.trim()
            if (gender.isNotBlank()) append(gender)
            val birth = listOf(student.birthPlace.trim(), student.birthDate.trim())
                .filter { it.isNotBlank() }
                .joinToString(", ")
            if (birth.isNotBlank()) {
                if (isNotEmpty()) append(" • ")
                append(birth)
            }
            if (student.roomNumber.isNotBlank()) {
                if (isNotEmpty()) append(" • ")
                append("Kamar ${student.roomNumber.trim()}")
            }
        }
        return base.copy(
            studentId = student.id,
            schoolId = student.schoolId.ifBlank { base.schoolId },
            assessmentDate = base.assessmentDate.ifBlank { todayDateLabel() },
            filledByName = base.filledByName.ifBlank { filledByName.ifBlank { "Orang Tua / Wali" } },
            a01FullName = base.a01FullName.ifBlank { student.name.trim() },
            a02NikNisn = base.a02NikNisn.ifBlank { student.nis.trim() },
            a03GenderBirthRoom = base.a03GenderBirthRoom.ifBlank { birthInfo },
            a05EmergencyPrimary = base.a05EmergencyPrimary.ifBlank {
                listOfNotNull(
                    student.emergencyContact.trim().takeIf { it.isNotBlank() },
                    student.parentPhone.trim().takeIf { it.isNotBlank() }
                ).distinct().joinToString(" • ")
            },
            c03Allergies = base.c03Allergies.ifBlank {
                val al = student.allergies.trim()
                if (al.equals("Tidak ada", true) || al == "-") "" else al
            }
        )
    }

    fun preserveWaliRisk(
        incoming: StudentBaselineAssessment,
        existing: StudentBaselineAssessment?
    ): StudentBaselineAssessment {
        if (existing == null) return incoming
        return incoming.copy(
            h04RiskLevel = existing.h04RiskLevel,
            h04RiskNote = existing.h04RiskNote,
            h04UpdatedBy = existing.h04UpdatedBy,
            h04UpdatedAt = existing.h04UpdatedAt
        )
    }

    private fun jsonArrayFrom(list: List<String>): JSONArray {
        val arr = JSONArray()
        list.map { it.trim() }.filter { it.isNotBlank() }.distinct().forEach { arr.put(it) }
        return arr
    }

    private fun listFromJsonArray(arr: JSONArray?): List<String> {
        if (arr == null) return emptyList()
        val out = mutableListOf<String>()
        for (i in 0 until arr.length()) {
            val s = arr.optString(i, "").trim()
            if (s.isNotBlank()) out.add(s)
        }
        return out
    }

    private fun trimTo(s: String, max: Int = 220): String = s.trim().take(max)

    /**
     * Splits JSON into `content` (meta + A-D) and `checklistJson` (E-H + H04 + status)
     * so each text column stays safely below PocketBase's 5000-char limit.
     */
    fun toMirrorNote(
        assessment: StudentBaselineAssessment,
        authorUsername: String = "",
        authorName: String = "Orang Tua"
    ): SharedJournalNote {
        val part1 = JSONObject().apply {
            put("type", "student_baseline_assessment")
            put("v", 1)
            put("studentId", assessment.studentId)
            put("sourceRole", trimTo(assessment.sourceRole, 40))
            put("filledByName", trimTo(assessment.filledByName, 80))
            put("assessmentDate", trimTo(assessment.assessmentDate, 40))

            put("a01Fn", trimTo(assessment.a01FullName, 100))
            put("a01Nn", trimTo(assessment.a01Nickname, 60))
            put("a02Nik", trimTo(assessment.a02NikNisn, 60))
            put("a02Ps", trimTo(assessment.a02PrevSchool, 100))
            put("a03Gbr", trimTo(assessment.a03GenderBirthRoom, 140))
            put("a04Hg", trimTo(assessment.a04HandoverGuardian, 140))
            put("a05Ep", trimTo(assessment.a05EmergencyPrimary, 180))
            put("a05Eb", trimTo(assessment.a05EmergencyBackup, 180))
            put("a06D", jsonArrayFrom(assessment.a06Documents))
            put("a06N", trimTo(assessment.a06Notes, 160))

            put("b01", trimTo(assessment.b01FamilyStatus, 60))
            put("b02", trimTo(assessment.b02HouseholdMembers, 180))
            put("b03", trimTo(assessment.b03ParentOccupation, 180))
            put("b04", trimTo(assessment.b04EconomyFacilities, 180))
            put("b05", trimTo(assessment.b05MajorEvents, 240))
            put("b06", trimTo(assessment.b06CommunicationPattern, 60))
            put("b07", trimTo(assessment.b07AuthorizedPickup, 180))

            put("c01", jsonArrayFrom(assessment.c01ChronicIllness))
            put("c01N", trimTo(assessment.c01Notes, 180))
            put("c02", trimTo(assessment.c02HospitalSurgeryHistory, 220))
            put("c03", trimTo(assessment.c03Allergies, 220))
            put("c04", trimTo(assessment.c04RoutineMeds, 220))
            put("c05", trimTo(assessment.c05ImmunizationHealthInsurance, 180))
            put("c06", trimTo(assessment.c06SensoryMotorIssues, 180))
            put("c07", trimTo(assessment.c07StressFatigueSymptoms, 180))

            put("d01", trimTo(assessment.d01EatingHabits, 200))
            put("d02", trimTo(assessment.d02SleepPatterns, 200))
            put("d03F", trimTo(assessment.d03BedwettingFrequency, 60))
            put("d03N", trimTo(assessment.d03NightProtectionNotes, 160))
            put("d04S", trimTo(assessment.d04SelfCareScale, 40))
            put("d04N", trimTo(assessment.d04SelfCareNotes, 140))
            put("d05S", trimTo(assessment.d05ChoreScale, 40))
            put("d05N", trimTo(assessment.d05ChoreNotes, 140))
            put("d06S", trimTo(assessment.d06MenstruationStatus, 60))
            put("d06N", trimTo(assessment.d06MenstruationNotes, 160))
        }

        val part2 = JSONObject().apply {
            put("st", if (assessment.status.equals(STATUS_SUBMITTED, true)) STATUS_SUBMITTED else STATUS_DRAFT)
            put("e01", jsonArrayFrom(assessment.e01DominantTraits))
            put("e01N", trimTo(assessment.e01Notes, 180))
            put("e02", trimTo(assessment.e02EmotionTriggerAndSoothing, 260))
            put("e03", trimTo(assessment.e03BullyingHistory, 20))
            put("e03N", trimTo(assessment.e03BullyingNotes, 220))
            put("e04", trimTo(assessment.e04RiskBehaviorHistory, 20))
            put("e04N", trimTo(assessment.e04RiskBehaviorNotes, 220))
            put("e05", trimTo(assessment.e05BoardingReadiness, 60))
            put("e05N", trimTo(assessment.e05BoardingNotes, 180))
            put("e06", trimTo(assessment.e06DailyLanguageDialect, 140))

            put("f01", trimTo(assessment.f01ScreenDuration, 60))
            put("f01P", trimTo(assessment.f01PeakHours, 120))
            put("f02", trimTo(assessment.f02FavoriteAppsAddiction, 200))
            put("f03", trimTo(assessment.f03AllowanceHabit, 60))
            put("f03N", trimTo(assessment.f03AllowanceNotes, 160))
            put("f04", trimTo(assessment.f04ValuablesNotes, 180))

            put("g01", trimTo(assessment.g01AcademicSummary, 220))
            put("g02", jsonArrayFrom(assessment.g02LearningBarriers))
            put("g02N", trimTo(assessment.g02Notes, 180))
            put("g03", trimTo(assessment.g03LearningStyle, 60))
            put("g03H", trimTo(assessment.g03HomeworkHabit, 160))
            put("g04", trimTo(assessment.g04WorshipHabit, 60))
            put("g04N", trimTo(assessment.g04WorshipNotes, 180))
            put("g05", trimTo(assessment.g05TalentsHobbies, 200))

            put("h01", trimTo(assessment.h01ParentHopes, 320))
            put("h02", trimTo(assessment.h02ConfidentialNotes, 320))
            put("h03R", assessment.h03AgreedRules)
            put("h03I", assessment.h03AgreedInspection)
            put("h03E", assessment.h03AgreedEmergency)
            put("h03S", trimTo(assessment.h03ConsentSignedName, 100))

            put("h04L", trimTo(assessment.h04RiskLevel, 20))
            put("h04N", trimTo(assessment.h04RiskNote, 360))
            put("h04B", trimTo(assessment.h04UpdatedBy, 80))
            put("h04T", assessment.h04UpdatedAt)

            put("ulp", assessment.isUnlockedForParent)
            put("lub", trimTo(assessment.lockUpdatedBy, 80))
            put("lut", assessment.lockUpdatedAt)
        }

        val now = maxOf(System.currentTimeMillis(), assessment.updatedAt)
        return SharedJournalNote(
            id = assessment.noteId,
            schoolId = assessment.schoolId.trim().ifBlank { "SRT1-KDR" },
            category = SharedJournalHelper.CATEGORY_STUDENT_BASELINE_MIRROR,
            title = "BASELINE_${assessment.studentId}",
            content = part1.toString(),
            checklistJson = part2.toString(),
            imageUrlsJson = "",
            isPinned = false,
            authorUsername = authorUsername.trim(),
            authorName = authorName.trim().ifBlank { "Orang Tua" },
            isDeleted = false,
            createdAt = if (assessment.updatedAt > 0L) assessment.updatedAt else now,
            updatedAt = now
        )
    }

    fun parseFromNote(note: SharedJournalNote): StudentBaselineAssessment? {
        if (!note.category.equals(SharedJournalHelper.CATEGORY_STUDENT_BASELINE_MIRROR, ignoreCase = true)) {
            return null
        }
        return runCatching {
            val p1 = if (note.content.isNotBlank()) JSONObject(note.content) else JSONObject()
            val p2 = if (note.checklistJson.isNotBlank()) JSONObject(note.checklistJson) else JSONObject()
            val studentId = p1.optLong("studentId", 0L).takeIf { it > 0L }
                ?: note.title.removePrefix("BASELINE_").toLongOrNull()
                ?: 0L
            if (studentId <= 0L) return null

            StudentBaselineAssessment(
                noteId = note.id,
                studentId = studentId,
                schoolId = note.schoolId.ifBlank { "SRT1-KDR" },
                status = p2.optString("st", STATUS_DRAFT).ifBlank { STATUS_DRAFT },
                sourceRole = p1.optString("sourceRole", "Orang Tua"),
                filledByName = p1.optString("filledByName", note.authorName),
                assessmentDate = p1.optString("assessmentDate", ""),
                updatedAt = note.updatedAt,

                a01FullName = p1.optString("a01Fn", ""),
                a01Nickname = p1.optString("a01Nn", ""),
                a02NikNisn = p1.optString("a02Nik", ""),
                a02PrevSchool = p1.optString("a02Ps", ""),
                a03GenderBirthRoom = p1.optString("a03Gbr", ""),
                a04HandoverGuardian = p1.optString("a04Hg", ""),
                a05EmergencyPrimary = p1.optString("a05Ep", ""),
                a05EmergencyBackup = p1.optString("a05Eb", ""),
                a06Documents = listFromJsonArray(p1.optJSONArray("a06D")),
                a06Notes = p1.optString("a06N", ""),

                b01FamilyStatus = p1.optString("b01", ""),
                b02HouseholdMembers = p1.optString("b02", ""),
                b03ParentOccupation = p1.optString("b03", ""),
                b04EconomyFacilities = p1.optString("b04", ""),
                b05MajorEvents = p1.optString("b05", ""),
                b06CommunicationPattern = p1.optString("b06", ""),
                b07AuthorizedPickup = p1.optString("b07", ""),

                c01ChronicIllness = listFromJsonArray(p1.optJSONArray("c01")),
                c01Notes = p1.optString("c01N", ""),
                c02HospitalSurgeryHistory = p1.optString("c02", ""),
                c03Allergies = p1.optString("c03", ""),
                c04RoutineMeds = p1.optString("c04", ""),
                c05ImmunizationHealthInsurance = p1.optString("c05", ""),
                c06SensoryMotorIssues = p1.optString("c06", ""),
                c07StressFatigueSymptoms = p1.optString("c07", ""),

                d01EatingHabits = p1.optString("d01", ""),
                d02SleepPatterns = p1.optString("d02", ""),
                d03BedwettingFrequency = p1.optString("d03F", ""),
                d03NightProtectionNotes = p1.optString("d03N", ""),
                d04SelfCareScale = p1.optString("d04S", ""),
                d04SelfCareNotes = p1.optString("d04N", ""),
                d05ChoreScale = p1.optString("d05S", ""),
                d05ChoreNotes = p1.optString("d05N", ""),
                d06MenstruationStatus = p1.optString("d06S", ""),
                d06MenstruationNotes = p1.optString("d06N", ""),

                e01DominantTraits = listFromJsonArray(p2.optJSONArray("e01")),
                e01Notes = p2.optString("e01N", ""),
                e02EmotionTriggerAndSoothing = p2.optString("e02", ""),
                e03BullyingHistory = p2.optString("e03", ""),
                e03BullyingNotes = p2.optString("e03N", ""),
                e04RiskBehaviorHistory = p2.optString("e04", ""),
                e04RiskBehaviorNotes = p2.optString("e04N", ""),
                e05BoardingReadiness = p2.optString("e05", ""),
                e05BoardingNotes = p2.optString("e05N", ""),
                e06DailyLanguageDialect = p2.optString("e06", ""),

                f01ScreenDuration = p2.optString("f01", ""),
                f01PeakHours = p2.optString("f01P", ""),
                f02FavoriteAppsAddiction = p2.optString("f02", ""),
                f03AllowanceHabit = p2.optString("f03", ""),
                f03AllowanceNotes = p2.optString("f03N", ""),
                f04ValuablesNotes = p2.optString("f04", ""),

                g01AcademicSummary = p2.optString("g01", ""),
                g02LearningBarriers = listFromJsonArray(p2.optJSONArray("g02")),
                g02Notes = p2.optString("g02N", ""),
                g03LearningStyle = p2.optString("g03", ""),
                g03HomeworkHabit = p2.optString("g03H", ""),
                g04WorshipHabit = p2.optString("g04", ""),
                g04WorshipNotes = p2.optString("g04N", ""),
                g05TalentsHobbies = p2.optString("g05", ""),

                h01ParentHopes = p2.optString("h01", ""),
                h02ConfidentialNotes = p2.optString("h02", ""),
                h03AgreedRules = p2.optBoolean("h03R", false),
                h03AgreedInspection = p2.optBoolean("h03I", false),
                h03AgreedEmergency = p2.optBoolean("h03E", false),
                h03ConsentSignedName = p2.optString("h03S", ""),
                h04RiskLevel = p2.optString("h04L", ""),
                h04RiskNote = p2.optString("h04N", ""),
                h04UpdatedBy = p2.optString("h04B", ""),
                h04UpdatedAt = p2.optLong("h04T", 0L),

                isUnlockedForParent = p2.optBoolean("ulp", false),
                lockUpdatedBy = p2.optString("lub", ""),
                lockUpdatedAt = p2.optLong("lut", 0L)
            )
        }.getOrNull()
    }

    fun isFemale(student: ChildStudent?): Boolean {
        return student != null && StudentClassifier.isFemaleStudent(student)
    }

    fun computeCompletion(
        assessment: StudentBaselineAssessment?,
        isFemale: Boolean
    ): BaselineCompletionStats {
        if (assessment == null) {
            val total = if (isFemale) 37 else 36
            val pTotal = if (isFemale) 20 else 19
            return BaselineCompletionStats(0, total, 0, 0, pTotal, emptySet())
        }
        val aChecks = listOf(
            assessment.a01FullName.isNotBlank(),
            assessment.a02NikNisn.isNotBlank() || assessment.a02PrevSchool.isNotBlank(),
            assessment.a03GenderBirthRoom.isNotBlank(),
            assessment.a04HandoverGuardian.isNotBlank(),
            assessment.a05EmergencyPrimary.isNotBlank(),
            assessment.a06Documents.isNotEmpty() || assessment.a06Notes.isNotBlank()
        )
        val bChecks = listOf(
            assessment.b01FamilyStatus.isNotBlank(),
            assessment.b02HouseholdMembers.isNotBlank(),
            assessment.b03ParentOccupation.isNotBlank(),
            assessment.b04EconomyFacilities.isNotBlank(),
            assessment.b05MajorEvents.isNotBlank(),
            assessment.b06CommunicationPattern.isNotBlank(),
            assessment.b07AuthorizedPickup.isNotBlank()
        )
        val cChecks = listOf(
            assessment.c01ChronicIllness.isNotEmpty() || assessment.c01Notes.isNotBlank(),
            assessment.c02HospitalSurgeryHistory.isNotBlank(),
            assessment.c03Allergies.isNotBlank(),
            assessment.c04RoutineMeds.isNotBlank(),
            assessment.c05ImmunizationHealthInsurance.isNotBlank(),
            assessment.c06SensoryMotorIssues.isNotBlank(),
            assessment.c07StressFatigueSymptoms.isNotBlank()
        )
        val dChecks = buildList {
            add(assessment.d01EatingHabits.isNotBlank())
            add(assessment.d02SleepPatterns.isNotBlank())
            add(assessment.d03BedwettingFrequency.isNotBlank())
            add(assessment.d04SelfCareScale.isNotBlank())
            add(assessment.d05ChoreScale.isNotBlank())
            if (isFemale) {
                add(assessment.d06MenstruationStatus.isNotBlank())
            }
        }
        val eChecks = listOf(
            assessment.e01DominantTraits.isNotEmpty() || assessment.e01Notes.isNotBlank(),
            assessment.e02EmotionTriggerAndSoothing.isNotBlank(),
            assessment.e03BullyingHistory.isNotBlank(),
            assessment.e04RiskBehaviorHistory.isNotBlank(),
            assessment.e05BoardingReadiness.isNotBlank(),
            assessment.e06DailyLanguageDialect.isNotBlank()
        )
        val fChecks = listOf(
            assessment.f01ScreenDuration.isNotBlank(),
            assessment.f02FavoriteAppsAddiction.isNotBlank(),
            assessment.f03AllowanceHabit.isNotBlank(),
            assessment.f04ValuablesNotes.isNotBlank()
        )
        val gChecks = listOf(
            assessment.g01AcademicSummary.isNotBlank(),
            assessment.g02LearningBarriers.isNotEmpty() || assessment.g02Notes.isNotBlank(),
            assessment.g03LearningStyle.isNotBlank(),
            assessment.g04WorshipHabit.isNotBlank(),
            assessment.g05TalentsHobbies.isNotBlank()
        )
        val h03Done = assessment.h03AgreedRules &&
            assessment.h03AgreedInspection &&
            assessment.h03AgreedEmergency &&
            assessment.h03ConsentSignedName.isNotBlank()
        val hChecks = listOf(
            assessment.h01ParentHopes.isNotBlank(),
            assessment.h02ConfidentialNotes.isNotBlank(),
            h03Done
        )

        val all = aChecks + bChecks + cChecks + dChecks + eChecks + fChecks + gChecks + hChecks
        val filled = all.count { it }
        val total = all.size
        val priorityList = aChecks + cChecks + dChecks + listOf(h03Done)
        val priorityDone = priorityList.count { it }
        val priorityTotal = priorityList.size

        val doneSections = buildSet {
            if (aChecks.count { it } >= 4) add("A")
            if (bChecks.count { it } >= 4) add("B")
            if (cChecks.count { it } >= 4) add("C")
            if (dChecks.count { it } >= 4) add("D")
            if (eChecks.count { it } >= 4) add("E")
            if (fChecks.count { it } >= 2) add("F")
            if (gChecks.count { it } >= 3) add("G")
            if (h03Done) add("H")
        }
        return BaselineCompletionStats(
            filledCount = filled,
            totalCount = total,
            percent = if (total > 0) ((filled * 100f) / total).toInt().coerceIn(0, 100) else 0,
            priorityDone = priorityDone,
            priorityTotal = priorityTotal,
            completedSections = doneSections
        )
    }

    fun hasPinnedSummaryData(assessment: StudentBaselineAssessment?): Boolean {
        if (assessment == null) return false
        return assessment.c03Allergies.isNotBlank() ||
            assessment.c04RoutineMeds.isNotBlank() ||
            (assessment.d03BedwettingFrequency.isNotBlank() &&
                !assessment.d03BedwettingFrequency.equals("Tidak pernah", true)) ||
            assessment.d03NightProtectionNotes.isNotBlank() ||
            assessment.e02EmotionTriggerAndSoothing.isNotBlank()
    }

    fun isConsentComplete(assessment: StudentBaselineAssessment): Boolean {
        return assessment.h03AgreedRules &&
            assessment.h03AgreedInspection &&
            assessment.h03AgreedEmergency &&
            assessment.h03ConsentSignedName.trim().isNotBlank()
    }

    fun sectionTitle(key: String, isEn: Boolean): String = when (key) {
        "A" -> if (isEn) "Identity & Admin" else "Identitas & Administrasi"
        "B" -> if (isEn) "Family Background" else "Latar Belakang Keluarga"
        "C" -> if (isEn) "Physical Health" else "Kesehatan Fisik & Medis"
        "D" -> if (isEn) "Eating, Sleep & ADL" else "Makan, Tidur & ADL"
        "E" -> if (isEn) "Psychology & Emotion" else "Psikologis & Emosi"
        "F" -> if (isEn) "Gadgets & Allowance" else "Gawai & Uang Saku"
        "G" -> if (isEn) "Academic & Worship" else "Akademik, Ibadah & Minat"
        "H" -> if (isEn) "Hopes & Consent" else "Harapan & Persetujuan"
        else -> key
    }

    fun sectionShortTitle(key: String, isEn: Boolean): String = when (key) {
        "A" -> if (isEn) "Identity" else "Identitas"
        "B" -> if (isEn) "Family" else "Keluarga"
        "C" -> if (isEn) "Health" else "Kesehatan"
        "D" -> if (isEn) "ADL" else "Pola ADL"
        "E" -> if (isEn) "Emotion" else "Emosi"
        "F" -> if (isEn) "Gadgets" else "Gawai"
        "G" -> if (isEn) "Study" else "Akademik"
        "H" -> if (isEn) "Consent" else "Persetujuan"
        else -> key
    }

    fun riskLabel(level: String, isEn: Boolean): String = when (level.trim().uppercase(Locale.ROOT)) {
        RISK_GREEN -> if (isEn) "GREEN • Safe" else "HIJAU • Aman"
        RISK_YELLOW -> if (isEn) "YELLOW • Monitor" else "KUNING • Pantau Ketat"
        RISK_RED -> if (isEn) "RED • Priority Referral" else "MERAH • Rujukan Prioritas"
        else -> if (isEn) "Not evaluated" else "Belum dievaluasi Wali"
    }
}
