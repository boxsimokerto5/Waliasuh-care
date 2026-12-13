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
}
