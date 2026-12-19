package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Entity(tableName = "checklist_sessions")
data class ChecklistSession(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val description: String = "",
    val targetJenjang: String = ChecklistHelper.JENJANG_ALL,
    val isActive: Boolean = true,
    val createdBy: String = "Admin Utama",
    val createdById: String = "",
    val schoolId: String = "SRT1-KDR",
    val sessionDate: Long = System.currentTimeMillis(),
    val isDeleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "checklist_records")
data class ChecklistRecord(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val studentId: Long = 0L,
    val studentName: String,
    val studentNis: String = "",
    val studentClass: String = "",
    val studentDorm: String = "",
    val studentJenjang: String = "",
    val isChecked: Boolean = false,
    val checkedAt: Long? = null,
    val checkedById: String = "",
    val checkedByName: String = "",
    val notes: String = "",
    val schoolId: String = "SRT1-KDR",
    val isDeleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class ChecklistSessionStats(
    val totalStudents: Int,
    val checkedCount: Int,
    val uncheckedCount: Int,
    val progressFraction: Float
)

data class ChecklistStudentRow(
    val studentId: Long,
    val studentName: String,
    val studentNis: String,
    val studentClass: String,
    val studentDorm: String,
    val studentJenjang: String,
    val record: ChecklistRecord?
) {
    val isChecked: Boolean get() = record?.isChecked == true
    val lastActorId: String get() = record?.checkedById.orEmpty()
    val lastActorName: String get() = record?.checkedByName.orEmpty()
    val lastActionAt: Long? get() = record?.checkedAt
}

object ChecklistHelper {
    const val JENJANG_ALL = "SEMUA"
    const val JENJANG_SD = FastingJenjangHelper.JENJANG_SD
    const val JENJANG_SMP = FastingJenjangHelper.JENJANG_SMP
    const val JENJANG_SMA = FastingJenjangHelper.JENJANG_SMA
    const val JENJANG_LAINNYA = FastingJenjangHelper.JENJANG_LAINNYA

    /**
     * Menghasilkan opsi jenjang secara dinamis berdasarkan data siswa di sekolah aktif.
     * Contoh: jika sekolah hanya memiliki siswa SMA, hasil hanya ["SMA", "SEMUA"].
     */
    fun availableJenjangOptions(students: List<ChildStudent>): List<String> {
        val detected = students
            .map { FastingJenjangHelper.resolveJenjang(it) }
            .filter { it.isNotBlank() }
            .toSet()

        val order = listOf(JENJANG_SD, JENJANG_SMP, JENJANG_SMA, JENJANG_LAINNYA)
        val sorted = order.filter { it in detected }.toMutableList()
        if (sorted.isEmpty()) {
            sorted.addAll(listOf(JENJANG_SD, JENJANG_SMP, JENJANG_SMA))
        }
        sorted.add(JENJANG_ALL)
        return sorted
    }

    fun normalizeJenjangTarget(raw: String?): String {
        val clean = raw?.trim()?.uppercase().orEmpty()
        return when {
            clean.isBlank() || clean == JENJANG_ALL || clean == "ALL" -> JENJANG_ALL
            clean == JENJANG_SD -> JENJANG_SD
            clean == JENJANG_SMP -> JENJANG_SMP
            clean == JENJANG_SMA -> JENJANG_SMA
            clean == "LAINNYA" -> JENJANG_LAINNYA
            else -> JENJANG_ALL
        }
    }

    fun formatJenjangLabel(targetJenjang: String, isEn: Boolean): String {
        return when (normalizeJenjangTarget(targetJenjang)) {
            JENJANG_ALL -> if (isEn) "All Levels" else "Semua"
            JENJANG_SD -> "SD"
            JENJANG_SMP -> "SMP"
            JENJANG_SMA -> "SMA"
            JENJANG_LAINNYA -> if (isEn) "Other" else "Lainnya"
            else -> if (isEn) "All Levels" else "Semua"
        }
    }

    fun filterStudentsForSession(
        students: List<ChildStudent>,
        session: ChecklistSession
    ): List<ChildStudent> {
        val target = normalizeJenjangTarget(session.targetJenjang)
        return students
            .filter { student ->
                target == JENJANG_ALL || FastingJenjangHelper.resolveJenjang(student) == target
            }
            .sortedWith(
                compareBy<ChildStudent>(
                    { FastingJenjangHelper.resolveJenjang(it) },
                    { it.classGrade.lowercase(Locale.ROOT) },
                    { it.name.lowercase(Locale.ROOT) }
                )
            )
    }

    fun buildRowsForSession(
        students: List<ChildStudent>,
        session: ChecklistSession,
        records: List<ChecklistRecord>
    ): List<ChecklistStudentRow> {
        val sessionRecords = records.filter { !it.isDeleted && it.sessionId == session.id }
        val byStudentId = sessionRecords.associateBy { it.studentId }
        val matchedIds = mutableSetOf<Long>()

        val targetStudents = filterStudentsForSession(students, session)
        val rows = targetStudents.map { student ->
            val rec = byStudentId[student.id]
            if (rec != null) matchedIds.add(rec.studentId)
            ChecklistStudentRow(
                studentId = student.id,
                studentName = student.name,
                studentNis = student.nis,
                studentClass = student.classGrade,
                studentDorm = student.dormitory,
                studentJenjang = FastingJenjangHelper.resolveJenjang(student),
                record = rec
            )
        }.toMutableList()

        // Sertakan siswa yang sudah tercatat di histori sesi meski tidak ada di daftar aktif sekarang
        sessionRecords
            .filter { it.studentId !in matchedIds }
            .sortedBy { it.studentName.lowercase(Locale.ROOT) }
            .forEach { rec ->
                rows.add(
                    ChecklistStudentRow(
                        studentId = rec.studentId,
                        studentName = rec.studentName,
                        studentNis = rec.studentNis,
                        studentClass = rec.studentClass,
                        studentDorm = rec.studentDorm,
                        studentJenjang = rec.studentJenjang.ifBlank {
                            FastingJenjangHelper.resolveJenjang("", rec.studentClass)
                        },
                        record = rec
                    )
                )
            }

        return rows
    }

    fun computeSessionStats(
        students: List<ChildStudent>,
        session: ChecklistSession,
        records: List<ChecklistRecord>
    ): ChecklistSessionStats {
        val rows = buildRowsForSession(students, session, records)
        val total = rows.size
        val checked = rows.count { it.isChecked }
        val unchecked = (total - checked).coerceAtLeast(0)
        val fraction = if (total > 0) checked.toFloat() / total.toFloat() else 0f
        return ChecklistSessionStats(
            totalStudents = total,
            checkedCount = checked,
            uncheckedCount = unchecked,
            progressFraction = fraction
        )
    }

    fun formatDate(timestamp: Long, isEn: Boolean): String {
        val locale = if (isEn) Locale.ENGLISH else Locale("id", "ID")
        return SimpleDateFormat("dd MMM yyyy", locale).format(Date(timestamp))
    }

    fun formatDateTime(timestamp: Long?, isEn: Boolean): String {
        if (timestamp == null || timestamp <= 0L) return "-"
        val locale = if (isEn) Locale.ENGLISH else Locale("id", "ID")
        return SimpleDateFormat("dd MMM yyyy, HH:mm", locale).format(Date(timestamp))
    }

    fun formatActorBadge(actorName: String, actorId: String): String {
        val cleanName = actorName.trim()
        val cleanId = actorId.trim()
        return when {
            cleanName.isNotBlank() && cleanId.isNotBlank() && !cleanName.equals(cleanId, ignoreCase = true) ->
                "$cleanName ($cleanId)"
            cleanName.isNotBlank() -> cleanName
            cleanId.isNotBlank() -> cleanId
            else -> "-"
        }
    }
}
