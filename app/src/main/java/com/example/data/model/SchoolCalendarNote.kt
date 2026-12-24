package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "school_calendar_notes")
data class SchoolCalendarNote(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val schoolId: String = "SRT1-KDR",
    val dateKey: String = "", // "yyyy-MM-dd"
    val dateMillis: Long = 0L,
    val category: String = SchoolCalendarHelper.CATEGORY_AGENDA_SEKOLAH,
    val title: String = "",
    val description: String = "",
    val authorUsername: String = "",
    val authorName: String = "Wali Asuh",
    val isDeleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

object SchoolCalendarHelper {
    const val CATEGORY_AGENDA_SEKOLAH = "AGENDA_SEKOLAH"
    const val CATEGORY_AGENDA_ASRAMA = "AGENDA_ASRAMA"
    const val CATEGORY_CATATAN = "CATATAN"

    val ALL_CATEGORIES = listOf(
        CATEGORY_AGENDA_SEKOLAH,
        CATEGORY_AGENDA_ASRAMA,
        CATEGORY_CATATAN
    )

    fun normalizeCategory(raw: String?): String {
        val clean = raw?.trim()?.uppercase().orEmpty()
        return when (clean) {
            CATEGORY_AGENDA_ASRAMA, "ASRAMA", "AGENDA ASRAMA" -> CATEGORY_AGENDA_ASRAMA
            CATEGORY_CATATAN, "NOTE", "NOTES", "CATATAN HARI" -> CATEGORY_CATATAN
            else -> CATEGORY_AGENDA_SEKOLAH
        }
    }

    fun categoryLabel(category: String, isEn: Boolean): String {
        return when (normalizeCategory(category)) {
            CATEGORY_AGENDA_ASRAMA -> if (isEn) "Dorm Agenda" else "Agenda Asrama"
            CATEGORY_CATATAN -> if (isEn) "Day Note" else "Catatan Hari"
            else -> if (isEn) "School Agenda" else "Agenda Sekolah"
        }
    }

    fun monthPrefix(year: Int, month: Int): String =
        String.format(java.util.Locale.US, "%04d-%02d-", year, month)

    fun canManageNote(
        note: SchoolCalendarNote,
        currentUsername: String?,
        currentWaliName: String?,
        isAdmin: Boolean,
        isAnakSuperAdmin: Boolean,
        isAnakAdminSekolah: Boolean = false
    ): Boolean {
        if (isAdmin || isAnakSuperAdmin || isAnakAdminSekolah) return true
        val user = currentUsername?.trim().orEmpty()
        val authorUser = note.authorUsername.trim()
        if (user.isNotBlank() && authorUser.isNotBlank()) {
            return user.equals(authorUser, ignoreCase = true)
        }
        val wali = currentWaliName?.trim().orEmpty()
        val authorDisplay = note.authorName.trim()
        return wali.isNotBlank() && authorDisplay.isNotBlank() && wali.equals(authorDisplay, ignoreCase = true)
    }

    fun normalizeLocalDayStart(millis: Long): Long {
        val cal = java.util.Calendar.getInstance().apply {
            timeInMillis = millis
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun parseDateKeyToDayStartMillis(dateKey: String): Long? {
        val parts = dateKey.trim().split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        if (m !in 1..12 || d !in 1..31) return null
        val cal = java.util.Calendar.getInstance().apply {
            isLenient = false
            set(java.util.Calendar.YEAR, y)
            set(java.util.Calendar.MONTH, m - 1)
            set(java.util.Calendar.DAY_OF_MONTH, d)
            set(java.util.Calendar.HOUR_OF_DAY, 0)
            set(java.util.Calendar.MINUTE, 0)
            set(java.util.Calendar.SECOND, 0)
            set(java.util.Calendar.MILLISECOND, 0)
        }
        return runCatching { cal.timeInMillis }.getOrNull()
    }

    fun resolveNoteDayStartMillis(note: SchoolCalendarNote): Long? {
        return parseDateKeyToDayStartMillis(note.dateKey)
            ?: note.dateMillis.takeIf { it > 0L }?.let(::normalizeLocalDayStart)
    }

    fun daysFromToday(
        note: SchoolCalendarNote,
        nowMillis: Long = System.currentTimeMillis()
    ): Int? {
        val targetStart = resolveNoteDayStartMillis(note) ?: return null
        val todayStart = normalizeLocalDayStart(nowMillis)
        val diffMillis = targetStart - todayStart
        return kotlin.math.round(diffMillis / 86_400_000.0).toInt()
    }

    fun relativeDayLabel(
        note: SchoolCalendarNote,
        nowMillis: Long = System.currentTimeMillis(),
        isEn: Boolean = false
    ): String {
        val days = daysFromToday(note, nowMillis) ?: return shortDateDisplay(note, isEn)
        return when (days) {
            0 -> if (isEn) "Today" else "Hari Ini"
            1 -> if (isEn) "Tomorrow" else "Besok"
            else -> if (days > 1) {
                if (isEn) "In $days days" else "$days hari lagi"
            } else {
                shortDateDisplay(note, isEn)
            }
        }
    }

    fun shortDateDisplay(note: SchoolCalendarNote, isEn: Boolean = false): String {
        val dayStart = resolveNoteDayStartMillis(note) ?: return note.dateKey.ifBlank { "-" }
        val locale = if (isEn) java.util.Locale.ENGLISH else java.util.Locale("id", "ID")
        val fmt = java.text.SimpleDateFormat("d MMM yyyy", locale)
        return fmt.format(java.util.Date(dayStart))
    }

    /**
     * Mengembalikan daftar agenda kalender aktif (belum dihapus & memiliki judul)
     * mulai dari hari ini hingga [daysAhead] hari ke depan, diurutkan dari tanggal terdekat.
     */
    fun upcomingAgendaNotes(
        notes: List<SchoolCalendarNote>,
        nowMillis: Long = System.currentTimeMillis(),
        daysAhead: Int = 7
    ): List<SchoolCalendarNote> {
        if (notes.isEmpty()) return emptyList()
        val todayStart = normalizeLocalDayStart(nowMillis)
        val maxCal = java.util.Calendar.getInstance().apply {
            timeInMillis = todayStart
            add(java.util.Calendar.DAY_OF_YEAR, daysAhead.coerceAtLeast(0))
        }
        val maxDayStart = maxCal.timeInMillis
        return notes
            .asSequence()
            .filter { !it.isDeleted && it.title.isNotBlank() }
            .mapNotNull { note ->
                val dayStart = resolveNoteDayStartMillis(note) ?: return@mapNotNull null
                if (dayStart in todayStart..maxDayStart) note to dayStart else null
            }
            .distinctBy { (note, _) ->
                if (note.id > 0L) "id:${note.id}" else "k:${note.schoolId}|${note.dateKey}|${note.title.trim().lowercase()}"
            }
            .sortedWith(
                compareBy<Pair<SchoolCalendarNote, Long>> { it.second }
                    .thenBy { normalizeCategory(it.first.category) }
                    .thenBy { it.first.title.lowercase() }
            )
            .map { it.first }
            .toList()
    }
}
