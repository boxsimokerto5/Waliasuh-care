package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "wali_accounts")
data class WaliAccount(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val name: String,
    val username: String,
    val password: String,
    val dormitory: String = "Asrama Putra", // Asrama Putra / Asrama Putri / Umum
    val phone: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val schoolId: String = "SRT1-KDR",
    val role: String = ROLE_WALI,
    val photoUrl: String = "",
    val photoFallbackUrl: String = "",
    val titlePosition: String = "",
    val employeeCode: String = "",
    val bio: String = "",
    val profileUpdatedAt: Long = 0L
) {
    fun isGuruNgaji(): Boolean = role.trim().equals(ROLE_GURU_NGAJI, ignoreCase = true)

    fun isPetugasKesehatan(): Boolean = role.trim().equals(ROLE_PETUGAS_KESEHATAN, ignoreCase = true)

    fun isSpecialPortalRole(): Boolean = isGuruNgaji() || isPetugasKesehatan()

    /** Anak Admin Utama: bisa ubah shift, pola rotasi, CSV, & penyematan tugas. */
    fun isAnakAdminSekolah(): Boolean = role.trim().equals(ROLE_WALI_ANAK_ADMIN, ignoreCase = true)

    /** Anak Admin Penyematan: hanya bisa menyematkan tugas tambahan & jaga RS/Faskes (shift terkunci). */
    fun isAnakAdminPenyematan(): Boolean = role.trim().equals(ROLE_WALI_ANAK_ADMIN_PIN, ignoreCase = true)

    fun hasAnyScheduleAdminRole(): Boolean = isAnakAdminSekolah() || isAnakAdminPenyematan()

    fun hasProfilePhoto(): Boolean = photoUrl.isNotBlank() || photoFallbackUrl.isNotBlank()

    fun effectiveTitle(isEnglish: Boolean = false): String =
        titlePosition.trim().ifBlank { roleLabel(isEnglish) }

    fun roleLabel(isEnglish: Boolean = false): String = when {
        isGuruNgaji() -> if (isEnglish) "Mengaji Teacher" else "Guru Ngaji"
        isPetugasKesehatan() -> if (isEnglish) "Health Officer" else "Petugas Kesehatan"
        isAnakAdminSekolah() -> if (isEnglish) "Wali Asuh • Main Schedule Sub-Admin" else "Wali Asuh • Anak Admin Utama"
        isAnakAdminPenyematan() -> if (isEnglish) "Wali Asuh • Task Pin Sub-Admin" else "Wali Asuh • Anak Admin Penyematan"
        else -> "Wali Asuh"
    }

    companion object {
        const val ROLE_WALI = "WALI"
        const val ROLE_WALI_ANAK_ADMIN = "WALI_ANAK_ADMIN"
        const val ROLE_WALI_ANAK_ADMIN_PIN = "WALI_ANAK_ADMIN_PIN"
        const val ROLE_GURU_NGAJI = "GURU_NGAJI"
        const val ROLE_PETUGAS_KESEHATAN = "PETUGAS_KESEHATAN"
        const val MAX_ANAK_ADMIN_PER_SCHOOL = Int.MAX_VALUE // Unlimited Main Sub-Admins
        const val MAX_ANAK_ADMIN_PIN_PER_SCHOOL = 7
    }
}
