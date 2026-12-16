package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.util.DateUtils
import com.example.util.StudentClassifier
import com.example.util.StudentCsvParser
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class ActivityAttendanceStatus(
    val code: String,
    val labelId: String,
    val labelEn: String,
    val shortCode: String
) {
    HADIR("HADIR", "Hadir", "Present", "H"),
    IZIN("IZIN", "Izin", "Excused", "I"),
    SAKIT("SAKIT", "Sakit", "Sick", "S"),
    ALFA("ALFA", "Alfa", "Absent", "A");

    fun label(isEn: Boolean): String = if (isEn) labelEn else labelId

    companion object {
        fun fromCode(raw: String?): ActivityAttendanceStatus {
            val clean = raw?.trim()?.uppercase().orEmpty()
            return entries.firstOrNull { it.code == clean } ?: HADIR
        }
    }
}

enum class ActivityTargetScope(
    val code: String,
    val labelId: String,
    val labelEn: String
) {
    ALL("ALL", "Semua Siswa", "All Students"),
    PUTRA("PUTRA", "Putra Saja", "Boys Only"),
    PUTRI("PUTRI", "Putri Saja", "Girls Only"),
    SD("SD", "Jenjang SD", "Elementary (SD)"),
    SMP("SMP", "Jenjang SMP", "Junior High (SMP)"),
    SMA("SMA", "Jenjang SMA", "Senior High (SMA)");

    fun label(isEn: Boolean): String = if (isEn) labelEn else labelId

    companion object {
        fun fromCode(raw: String?): ActivityTargetScope {
            val clean = raw?.trim()?.uppercase().orEmpty()
            return entries.firstOrNull { it.code == clean } ?: ALL
        }
    }
}

@Entity(tableName = "activity_categories")
data class ActivityCategory(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val schoolId: String = "SRT1-KDR",
    val name: String,
    val description: String = "",
    val targetScope: String = ActivityTargetScope.ALL.code,
    val accentHex: String = "#0F766E",
    val sortOrder: Int = 1,
    val isActive: Boolean = true,
    val isDefault: Boolean = false,
    val createdBy: String = "Admin Sekolah",
    val updatedBy: String = "Admin Sekolah",
    val isDeleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "activity_attendance_records")
data class ActivityAttendanceRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val schoolId: String = "SRT1-KDR",
    val categoryId: Long = 0L,
    val categoryName: String,
    val dateKey: String, // "yyyy-MM-dd"
    val activityDate: Long = System.currentTimeMillis(),
    val sessionTitle: String = "",
    val studentId: Long = 0L,
    val studentName: String,
    val studentNik: String = "",
    val studentNis: String = "",
    val studentClass: String = "",
    val studentDorm: String = "",
    val studentJenjang: String = "",
    val studentGender: String = "L",
    val status: String = ActivityAttendanceStatus.HADIR.code,
    val notes: String = "",
    val inputMethod: String = "MANUAL", // MANUAL, BULK_HADIR, BARCODE
    val recordedByUsername: String = "",
    val recordedByName: String = "Wali Asuh",
    val isDeleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class DefaultActivityCategoryTemplate(
    val slug: String,
    val name: String,
    val description: String,
    val targetScope: ActivityTargetScope,
    val accentHex: String,
    val sortOrder: Int
)

data class ActivityCategoryDaySummary(
    val categoryId: Long,
    val categoryName: String,
    val sessionTitles: List<String>,
    val totalCount: Int,
    val hadirCount: Int,
    val izinCount: Int,
    val sakitCount: Int,
    val alfaCount: Int,
    val recorders: List<String>,
    val records: List<ActivityAttendanceRecord>,
    val issueRecords: List<ActivityAttendanceRecord> = emptyList()
) {
    val hadirPercent: Int
        get() = if (totalCount <= 0) 0 else ((hadirCount * 100.0) / totalCount).toInt()
}

data class ActivityMonthDayMeta(
    val day: Int,
    val dateKey: String,
    val dowLabel: String,
    val isToday: Boolean
)

data class ActivityDailySummary(
    val dateKey: String,
    val totalCount: Int,
    val hadirCount: Int,
    val izinCount: Int,
    val sakitCount: Int,
    val alfaCount: Int,
    val categoriesHeld: List<ActivityCategoryDaySummary>
) {
    val hadirPercent: Int
        get() = if (totalCount <= 0) 0 else ((hadirCount * 100.0) / totalCount).toInt()
}

data class ActivityDayMarker(
    val day: Int,
    val totalCount: Int,
    val hadirCount: Int,
    val issueCount: Int, // Izin + Sakit + Alfa
    val categoryCount: Int
)

data class ActivityStudentMonthlyStat(
    val student: ChildStudent,
    val totalLogged: Int,
    val hadirCount: Int,
    val izinCount: Int,
    val sakitCount: Int,
    val alfaCount: Int,
    val attendancePercent: Int
)

object ActivityAttendanceHelper {
    const val METHOD_MANUAL = "MANUAL"
    const val METHOD_BULK_HADIR = "BULK_HADIR"
    const val METHOD_BARCODE = "BARCODE"

    val ACCENT_PALETTE = listOf(
        "#0F766E",
        "#0284C7",
        "#059669",
        "#7C3AED",
        "#D97706",
        "#DB2777",
        "#4338CA",
        "#DC2626"
    )

    val DEFAULT_CATEGORY_TEMPLATES = listOf(
        DefaultActivityCategoryTemplate(
            slug = "apel_upacara",
            name = "Apel & Upacara",
            description = "Apel pagi asrama, upacara bendera, dan pengarahan harian",
            targetScope = ActivityTargetScope.ALL,
            accentHex = "#0F766E",
            sortOrder = 1
        ),
        DefaultActivityCategoryTemplate(
            slug = "senam_olahraga",
            name = "Senam & Olahraga Pagi",
            description = "Senam kebugaran jasmani dan aktivitas olahraga bersama",
            targetScope = ActivityTargetScope.ALL,
            accentHex = "#0284C7",
            sortOrder = 2
        ),
        DefaultActivityCategoryTemplate(
            slug = "kerja_bakti",
            name = "Kerja Bakti & Kebersihan",
            description = "Piket kebersihan kamar, kelas, dan lingkungan sekolah",
            targetScope = ActivityTargetScope.ALL,
            accentHex = "#059669",
            sortOrder = 3
        ),
        DefaultActivityCategoryTemplate(
            slug = "ekstrakurikuler",
            name = "Ekstrakurikuler & Bakat",
            description = "Pramuka, seni, olahraga prestasi, dan klub bakat minat",
            targetScope = ActivityTargetScope.ALL,
            accentHex = "#7C3AED",
            sortOrder = 4
        ),
        DefaultActivityCategoryTemplate(
            slug = "pembinaan_karakter",
            name = "Kajian & Pembinaan Karakter",
            description = "Pembinaan disiplin, literasi, dan pertemuan umum siswa",
            targetScope = ActivityTargetScope.ALL,
            accentHex = "#D97706",
            sortOrder = 5
        )
    )

    fun defaultCategoriesForSchool(
        schoolId: String,
        actorName: String = "Admin Sekolah",
        nowMillis: Long = System.currentTimeMillis()
    ): List<ActivityCategory> {
        val cleanSchool = schoolId.trim().ifBlank { "SRT1-KDR" }
        return DEFAULT_CATEGORY_TEMPLATES.map { tpl ->
            ActivityCategory(
                id = 0L,
                schoolId = cleanSchool,
                name = tpl.name,
                description = tpl.description,
                targetScope = tpl.targetScope.code,
                accentHex = tpl.accentHex,
                sortOrder = tpl.sortOrder,
                isActive = true,
                isDefault = true,
                createdBy = actorName,
                updatedBy = actorName,
                isDeleted = false,
                createdAt = nowMillis,
                updatedAt = nowMillis
            )
        }
    }

    fun todayDateKey(nowMillis: Long = System.currentTimeMillis()): String =
        dateKeyFromMillis(nowMillis)

    fun dateKeyFromMillis(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date(millis))
    }

    fun currentMonthKey(nowMillis: Long = System.currentTimeMillis()): String =
        todayDateKey(nowMillis).substring(0, 7)

    fun currentDayOfMonth(nowMillis: Long = System.currentTimeMillis()): Int {
        return Calendar.getInstance().apply { timeInMillis = nowMillis }.get(Calendar.DAY_OF_MONTH)
    }

    fun monthKeyFromDateKey(dateKey: String): String {
        return if (dateKey.length >= 7) dateKey.substring(0, 7) else currentMonthKey()
    }

    fun dayOfMonthFromDateKey(dateKey: String): Int {
        return dateKey.split("-").getOrNull(2)?.toIntOrNull()?.coerceIn(1, 31) ?: 1
    }

    fun daysInMonth(monthKey: String): Int {
        return try {
            val dash = monthKey.indexOf('-')
            if (dash <= 0) return 30
            val year = monthKey.substring(0, dash).toInt()
            val month = monthKey.substring(dash + 1).take(2).toInt()
            when (month) {
                1, 3, 5, 7, 8, 10, 12 -> 31
                4, 6, 9, 11 -> 30
                2 -> if ((year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)) 29 else 28
                else -> 30
            }
        } catch (_: Exception) {
            30
        }
    }

    fun dateKeyForDay(monthKey: String, day: Int): String {
        val cleanMonth = if (monthKey.length >= 7) monthKey.substring(0, 7) else currentMonthKey()
        val safeDay = day.coerceIn(1, daysInMonth(cleanMonth))
        return "$cleanMonth-${safeDay.toString().padStart(2, '0')}"
    }

    fun buildMonthDayMetas(
        monthKey: String,
        todayKey: String,
        isEn: Boolean
    ): List<ActivityMonthDayMeta> {
        val cleanMonth = if (monthKey.length >= 7) monthKey.substring(0, 7) else currentMonthKey()
        val totalDays = daysInMonth(cleanMonth)
        val firstDow = try {
            val parts = cleanMonth.split("-")
            Calendar.getInstance().apply {
                set(Calendar.YEAR, parts[0].toInt())
                set(Calendar.MONTH, parts[1].toInt() - 1)
                set(Calendar.DAY_OF_MONTH, 1)
            }.get(Calendar.DAY_OF_WEEK) // 1 = Sun .. 7 = Sat
        } catch (_: Exception) {
            Calendar.MONDAY
        }
        val labels = if (isEn) {
            arrayOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
        } else {
            arrayOf("Min", "Sen", "Sel", "Rab", "Kam", "Jum", "Sab")
        }
        val baseOffset = (firstDow - Calendar.SUNDAY).coerceIn(0, 6)
        return List(totalDays) { idx ->
            val day = idx + 1
            val dateKey = "$cleanMonth-${day.toString().padStart(2, '0')}"
            val dowLabel = labels[(baseOffset + idx) % 7]
            ActivityMonthDayMeta(
                day = day,
                dateKey = dateKey,
                dowLabel = dowLabel,
                isToday = dateKey == todayKey
            )
        }
    }

    fun shiftMonthKey(monthKey: String, deltaMonths: Int): String {
        return try {
            val parts = monthKey.split("-")
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, parts[0].toInt())
                set(Calendar.MONTH, parts[1].toInt() - 1)
                set(Calendar.DAY_OF_MONTH, 1)
                add(Calendar.MONTH, deltaMonths)
            }
            SimpleDateFormat("yyyy-MM", Locale.US).format(cal.time)
        } catch (_: Exception) {
            currentMonthKey()
        }
    }

    fun startOfDayMillis(dateKey: String): Long {
        return try {
            val parts = dateKey.split("-")
            if (parts.size == 3) {
                Calendar.getInstance().apply {
                    set(Calendar.YEAR, parts[0].toInt())
                    set(Calendar.MONTH, parts[1].toInt() - 1)
                    set(Calendar.DAY_OF_MONTH, parts[2].toInt())
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.timeInMillis
            } else {
                System.currentTimeMillis()
            }
        } catch (_: Exception) {
            System.currentTimeMillis()
        }
    }

    fun formatMonthTitle(monthKey: String, isEn: Boolean): String {
        return try {
            val parts = monthKey.split("-")
            val year = parts[0].toInt()
            val monthIdx = (parts[1].toInt() - 1).coerceIn(0, 11)
            val monthsId = listOf(
                "Januari", "Februari", "Maret", "April", "Mei", "Juni",
                "Juli", "Agustus", "September", "Oktober", "November", "Desember"
            )
            val monthsEn = listOf(
                "January", "February", "March", "April", "May", "June",
                "July", "August", "September", "October", "November", "December"
            )
            val mName = if (isEn) monthsEn[monthIdx] else monthsId[monthIdx]
            "$mName $year"
        } catch (_: Exception) {
            monthKey
        }
    }

    fun shortDayOfWeekLabel(monthKey: String, day: Int, isEn: Boolean): String {
        return try {
            val parts = monthKey.split("-")
            val cal = Calendar.getInstance().apply {
                set(Calendar.YEAR, parts[0].toInt())
                set(Calendar.MONTH, parts[1].toInt() - 1)
                set(Calendar.DAY_OF_MONTH, day.coerceIn(1, 31))
            }
            when (cal.get(Calendar.DAY_OF_WEEK)) {
                Calendar.SUNDAY -> if (isEn) "Sun" else "Min"
                Calendar.MONDAY -> if (isEn) "Mon" else "Sen"
                Calendar.TUESDAY -> if (isEn) "Tue" else "Sel"
                Calendar.WEDNESDAY -> if (isEn) "Wed" else "Rab"
                Calendar.THURSDAY -> if (isEn) "Thu" else "Kam"
                Calendar.FRIDAY -> if (isEn) "Fri" else "Jum"
                Calendar.SATURDAY -> if (isEn) "Sat" else "Sab"
                else -> ""
            }
        } catch (_: Exception) {
            ""
        }
    }

    fun formatDateReadable(dateKey: String, isEn: Boolean): String {
        return try {
            val parts = dateKey.split("-")
            val year = parts[0]
            val monthKey = "${parts[0]}-${parts[1]}"
            val day = parts[2].toInt()
            val dow = shortDayOfWeekLabel(monthKey, day, isEn)
            val monthName = formatMonthTitle(monthKey, isEn).substringBefore(" $year")
            if (isEn) "$dow, $monthName $day, $year" else "$dow, $day $monthName $year"
        } catch (_: Exception) {
            dateKey
        }
    }

    fun detectStudentJenjang(student: ChildStudent): String {
        val explicit = student.jenjang.trim().uppercase()
        if (explicit.contains("SMA") || explicit.contains("MA") || explicit.contains("SMK")) return "SMA"
        if (explicit.contains("SMP") || explicit.contains("MTS")) return "SMP"
        if (explicit.contains("SD") || explicit.contains("MI")) return "SD"
        val gradeNum = Regex("\\d+").find(student.classGrade)?.value?.toIntOrNull()
        return when {
            gradeNum != null && gradeNum >= 10 -> "SMA"
            gradeNum != null && gradeNum >= 7 -> "SMP"
            gradeNum != null && gradeNum in 1..6 -> "SD"
            else -> explicit
        }
    }

    fun matchesScope(student: ChildStudent, scopeCode: String): Boolean {
        return when (ActivityTargetScope.fromCode(scopeCode)) {
            ActivityTargetScope.ALL -> true
            ActivityTargetScope.PUTRA -> StudentClassifier.isMaleStudent(student)
            ActivityTargetScope.PUTRI -> StudentClassifier.isFemaleStudent(student)
            ActivityTargetScope.SD -> detectStudentJenjang(student) == "SD"
            ActivityTargetScope.SMP -> detectStudentJenjang(student) == "SMP"
            ActivityTargetScope.SMA -> detectStudentJenjang(student) == "SMA"
        }
    }

    fun matchesStudent(record: ActivityAttendanceRecord, student: ChildStudent): Boolean {
        if (record.studentId > 0L && student.id > 0L && record.studentId == student.id) return true
        val rNik = StudentCsvParser.cleanDigitsOnly(record.studentNik)
        val sNik = StudentCsvParser.cleanDigitsOnly(student.nik)
        if (rNik.isNotBlank() && sNik.isNotBlank() && rNik == sNik) return true
        val rNis = record.studentNis.trim()
        val sNis = student.nis.trim()
        if (rNis.isNotBlank() && sNis.isNotBlank() && rNis.equals(sNis, ignoreCase = true)) return true
        return record.studentName.trim().equals(student.name.trim(), ignoreCase = true) &&
            record.studentClass.trim().equals(student.classGrade.trim(), ignoreCase = true)
    }

    fun studentMatchKey(record: ActivityAttendanceRecord): String {
        val cleanNik = StudentCsvParser.cleanDigitsOnly(record.studentNik)
        return when {
            record.studentId > 0L -> "ID:${record.studentId}"
            cleanNik.isNotBlank() -> "NIK:$cleanNik"
            record.studentNis.isNotBlank() -> "NIS:${record.studentNis.trim().uppercase()}"
            else -> "NAME:${record.studentName.trim().uppercase()}|${record.studentClass.trim().uppercase()}"
        }
    }

    fun studentMatchKey(student: ChildStudent): String {
        val cleanNik = StudentCsvParser.cleanDigitsOnly(student.nik)
        return when {
            student.id > 0L -> "ID:${student.id}"
            cleanNik.isNotBlank() -> "NIK:$cleanNik"
            student.nis.isNotBlank() -> "NIS:${student.nis.trim().uppercase()}"
            else -> "NAME:${student.name.trim().uppercase()}|${student.classGrade.trim().uppercase()}"
        }
    }

    fun hasActiveMedicalOrInpatientToday(
        student: ChildStudent,
        medicalRecords: List<MedicalRecord>
    ): MedicalRecord? {
        return medicalRecords.firstOrNull { med ->
            med.studentId == student.id &&
                med.status != "CANCELLED" &&
                (med.isInpatient || DateUtils.isToday(med.planDate) || (med.treatmentDate != null && DateUtils.isToday(med.treatmentDate)))
        }
    }

    fun hasActiveHaidToday(
        student: ChildStudent,
        haidRecords: List<HaidRecord>
    ): HaidRecord? {
        if (!StudentClassifier.isFemaleStudent(student)) return null
        return haidRecords.firstOrNull { rec ->
            !rec.status.equals("SUCI", ignoreCase = true) &&
                (rec.studentId == student.id ||
                    (student.nik.isNotBlank() && rec.studentNik == StudentCsvParser.cleanDigitsOnly(student.nik)))
        }
    }

    private class DailyCatBucket(
        val categoryId: Long,
        val categoryName: String
    ) {
        val records = ArrayList<ActivityAttendanceRecord>(64)
        val issueRecords = ArrayList<ActivityAttendanceRecord>(8)
        val sessionTitles = LinkedHashSet<String>()
        val recorders = LinkedHashSet<String>()
        var hadirCount = 0
        var izinCount = 0
        var sakitCount = 0
        var alfaCount = 0
    }

    fun computeDailySummary(
        records: List<ActivityAttendanceRecord>,
        dateKey: String,
        categoryIdFilter: Long? = null
    ): ActivityDailySummary {
        val buckets = LinkedHashMap<Pair<Long, String>, DailyCatBucket>()
        var totalAll = 0
        var hadirAll = 0
        var izinAll = 0
        var sakitAll = 0
        var alfaAll = 0

        for (rec in records) {
            if (rec.isDeleted || rec.dateKey != dateKey) continue
            if (categoryIdFilter != null && rec.categoryId != categoryIdFilter) continue

            val catName = rec.categoryName.ifBlank { "Kegiatan" }
            val key = rec.categoryId to catName
            val bucket = buckets.getOrPut(key) { DailyCatBucket(rec.categoryId, catName) }
            bucket.records.add(rec)

            val session = rec.sessionTitle.trim()
            if (session.isNotEmpty()) bucket.sessionTitles.add(session)
            val recorder = rec.recordedByName.trim()
            if (recorder.isNotEmpty()) bucket.recorders.add(recorder)

            totalAll++
            when (ActivityAttendanceStatus.fromCode(rec.status)) {
                ActivityAttendanceStatus.HADIR -> {
                    bucket.hadirCount++
                    hadirAll++
                }
                ActivityAttendanceStatus.IZIN -> {
                    bucket.izinCount++
                    izinAll++
                    bucket.issueRecords.add(rec)
                }
                ActivityAttendanceStatus.SAKIT -> {
                    bucket.sakitCount++
                    sakitAll++
                    bucket.issueRecords.add(rec)
                }
                ActivityAttendanceStatus.ALFA -> {
                    bucket.alfaCount++
                    alfaAll++
                    bucket.issueRecords.add(rec)
                }
            }
        }

        val nameComparator = compareBy<ActivityAttendanceRecord> { it.studentName.lowercase() }
        val categorySummaries = buckets.values.map { b ->
            b.records.sortWith(nameComparator)
            b.issueRecords.sortWith(nameComparator)
            ActivityCategoryDaySummary(
                categoryId = b.categoryId,
                categoryName = b.categoryName,
                sessionTitles = b.sessionTitles.toList(),
                totalCount = b.records.size,
                hadirCount = b.hadirCount,
                izinCount = b.izinCount,
                sakitCount = b.sakitCount,
                alfaCount = b.alfaCount,
                recorders = b.recorders.toList(),
                records = b.records,
                issueRecords = b.issueRecords
            )
        }.sortedBy { it.categoryName.lowercase() }

        return ActivityDailySummary(
            dateKey = dateKey,
            totalCount = totalAll,
            hadirCount = hadirAll,
            izinCount = izinAll,
            sakitCount = sakitAll,
            alfaCount = alfaAll,
            categoriesHeld = categorySummaries
        )
    }

    private class DayMarkerBucket {
        var total = 0
        var hadir = 0
        var issue = 0
        val categoryIds = HashSet<Long>(8)
    }

    fun computeDayMarkersForMonth(
        records: List<ActivityAttendanceRecord>,
        monthKey: String,
        categoryIdFilter: Long? = null
    ): Map<Int, ActivityDayMarker> {
        val monthPrefix = "$monthKey-"
        val buckets = HashMap<Int, DayMarkerBucket>(32)

        for (rec in records) {
            if (rec.isDeleted || !rec.dateKey.startsWith(monthPrefix)) continue
            if (categoryIdFilter != null && rec.categoryId != categoryIdFilter) continue

            val day = dayOfMonthFromDateKey(rec.dateKey)
            val bucket = buckets.getOrPut(day) { DayMarkerBucket() }
            bucket.total++
            if (ActivityAttendanceStatus.fromCode(rec.status) == ActivityAttendanceStatus.HADIR) {
                bucket.hadir++
            } else {
                bucket.issue++
            }
            bucket.categoryIds.add(rec.categoryId)
        }

        if (buckets.isEmpty()) return emptyMap()
        val result = HashMap<Int, ActivityDayMarker>(buckets.size)
        for ((day, b) in buckets) {
            result[day] = ActivityDayMarker(
                day = day,
                totalCount = b.total,
                hadirCount = b.hadir,
                issueCount = b.issue,
                categoryCount = b.categoryIds.size
            )
        }
        return result
    }

    fun computeMonthlyLeaderboard(
        students: List<ChildStudent>,
        records: List<ActivityAttendanceRecord>,
        monthKey: String,
        categoryIdFilter: Long? = null
    ): List<ActivityStudentMonthlyStat> {
        if (students.isEmpty() || records.isEmpty()) return emptyList()
        val monthPrefix = "$monthKey-"

        val n = students.size
        val byId = HashMap<Long, Int>(n * 2)
        val byNik = HashMap<String, Int>(n * 2)
        val byNis = HashMap<String, Int>(n * 2)
        val byNameClass = HashMap<String, Int>(n * 2)

        for (i in 0 until n) {
            val st = students[i]
            if (st.id > 0L) byId.putIfAbsent(st.id, i)
            if (st.nik.isNotBlank()) {
                val cleanNik = StudentCsvParser.cleanDigitsOnly(st.nik)
                if (cleanNik.isNotBlank()) byNik.putIfAbsent(cleanNik, i)
            }
            val cleanNis = st.nis.trim().lowercase()
            if (cleanNis.isNotEmpty()) byNis.putIfAbsent(cleanNis, i)
            val nameClassKey = "${st.name.trim().lowercase()}|${st.classGrade.trim().lowercase()}"
            byNameClass.putIfAbsent(nameClassKey, i)
        }

        val totalArr = IntArray(n)
        val hadirArr = IntArray(n)
        val izinArr = IntArray(n)
        val sakitArr = IntArray(n)
        val alfaArr = IntArray(n)
        var anyMatched = false

        for (rec in records) {
            if (rec.isDeleted || !rec.dateKey.startsWith(monthPrefix)) continue
            if (categoryIdFilter != null && rec.categoryId != categoryIdFilter) continue

            var idx: Int? = if (rec.studentId > 0L) byId[rec.studentId] else null
            if (idx == null && rec.studentNik.isNotBlank()) {
                val cleanRecNik = StudentCsvParser.cleanDigitsOnly(rec.studentNik)
                if (cleanRecNik.isNotBlank()) idx = byNik[cleanRecNik]
            }
            if (idx == null && rec.studentNis.isNotBlank()) {
                idx = byNis[rec.studentNis.trim().lowercase()]
            }
            if (idx == null) {
                val nameClassKey = "${rec.studentName.trim().lowercase()}|${rec.studentClass.trim().lowercase()}"
                idx = byNameClass[nameClassKey]
            }

            if (idx != null) {
                anyMatched = true
                totalArr[idx]++
                when (ActivityAttendanceStatus.fromCode(rec.status)) {
                    ActivityAttendanceStatus.HADIR -> hadirArr[idx]++
                    ActivityAttendanceStatus.IZIN -> izinArr[idx]++
                    ActivityAttendanceStatus.SAKIT -> sakitArr[idx]++
                    ActivityAttendanceStatus.ALFA -> alfaArr[idx]++
                }
            }
        }

        if (!anyMatched) return emptyList()

        val result = ArrayList<ActivityStudentMonthlyStat>(n)
        for (i in 0 until n) {
            val total = totalArr[i]
            if (total <= 0) continue
            val hadir = hadirArr[i]
            val pct = ((hadir * 100.0) / total).toInt()
            result.add(
                ActivityStudentMonthlyStat(
                    student = students[i],
                    totalLogged = total,
                    hadirCount = hadir,
                    izinCount = izinArr[i],
                    sakitCount = sakitArr[i],
                    alfaCount = alfaArr[i],
                    attendancePercent = pct
                )
            )
        }

        result.sortWith(
            compareByDescending<ActivityStudentMonthlyStat> { it.alfaCount }
                .thenBy { it.attendancePercent }
                .thenBy { it.student.name.lowercase() }
        )
        return result
    }
}
