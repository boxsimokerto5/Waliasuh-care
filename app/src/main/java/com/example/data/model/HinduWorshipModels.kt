package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.data.remote.pocketbase.PocketBaseIdCodec
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

@Entity(tableName = "hindu_worship_records")
data class HinduWorshipRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val schoolId: String = "SRT1-KDR",
    val studentId: Long = 0L,
    val studentName: String,
    val studentNik: String = "",
    val studentNis: String = "",
    val studentClass: String = "",
    val studentDorm: String = "",
    val activityType: String = TYPE_TRI_SANDHYA_PAGI,
    val activityDate: Long = System.currentTimeMillis(),
    val dateKey: String = "",
    val title: String = "",
    val notes: String = "",
    val waliUsername: String = "",
    val waliName: String = "Wali Asuh",
    val photoUrl: String = "",
    val photoFallbackUrl: String = "",
    val localPhotoPath: String = "",
    val pbRecordId: String = "",
    val pbCollectionId: String = "",
    val pbFilename: String = "",
    val proofUploadedAt: Long? = null,
    val proofExpiresAt: Long? = null,
    val proofStatus: String = PROOF_STATUS_NONE,
    val isMediaPurgedFromServer: Boolean = false,
    val isDeleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val TYPE_TRI_SANDHYA_PAGI = "TRI_SANDHYA_PAGI"
        const val TYPE_TRI_SANDHYA_SIANG = "TRI_SANDHYA_SIANG"
        const val TYPE_TRI_SANDHYA_SORE = "TRI_SANDHYA_SORE"
        const val TYPE_SEMBAHYANG_PURA = "SEMBAHYANG_PURA"
        const val TYPE_SLOKA_DHARMA = "SLOKA_DHARMA"
        const val TYPE_SEVA_KEBAIKAN = "SEVA_KEBAIKAN"
        const val TYPE_IZIN_IBADAH = "IZIN_IBADAH"

        const val PROOF_STATUS_NONE = "NONE"
        const val PROOF_STATUS_ACTIVE = "ACTIVE"
        const val PROOF_STATUS_EXPIRED = "EXPIRED"
    }
}

@Entity(tableName = "hindu_worship_local_saves")
data class HinduWorshipLocalSave(
    @PrimaryKey
    val recordId: Long,
    val localGalleryUri: String,
    val displayFileName: String = "",
    val savedAt: Long = System.currentTimeMillis()
)

data class HinduPhotoItem(
    val primaryModel: String,
    val remoteUrl: String,
    val fallbackUrl: String,
    val localPath: String,
    val galleryUri: String
)

object HinduWorshipHelper {
    const val RETENTION_DAYS = 90L
    const val DAY_MILLIS = 86_400_000L
    const val RETENTION_MILLIS = RETENTION_DAYS * DAY_MILLIS
    const val MAX_PHOTOS_PER_ACTIVITY = 2
    private const val MULTI_VALUE_SEPARATOR = "\n"

    val CORE_TYPES = listOf(
        HinduWorshipRecord.TYPE_TRI_SANDHYA_PAGI,
        HinduWorshipRecord.TYPE_TRI_SANDHYA_SIANG,
        HinduWorshipRecord.TYPE_TRI_SANDHYA_SORE,
        HinduWorshipRecord.TYPE_SEMBAHYANG_PURA
    )

    val EXTRA_TYPES = listOf(
        HinduWorshipRecord.TYPE_SLOKA_DHARMA,
        HinduWorshipRecord.TYPE_SEVA_KEBAIKAN,
        HinduWorshipRecord.TYPE_IZIN_IBADAH
    )

    val ALL_TYPES = CORE_TYPES + EXTRA_TYPES

    fun computeExpiresAt(uploadedAt: Long): Long = uploadedAt + RETENTION_MILLIS

    fun encodePhotoValues(
        values: List<String>,
        maxItems: Int = MAX_PHOTOS_PER_ACTIVITY
    ): String {
        return values.asSequence()
            .flatMap { it.split('\n', '\r') }
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(maxItems.coerceAtLeast(1))
            .joinToString(MULTI_VALUE_SEPARATOR)
    }

    fun decodePhotoValues(raw: String?): List<String> {
        if (raw.isNullOrBlank()) return emptyList()
        return raw.split('\n', '\r')
            .asSequence()
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .take(MAX_PHOTOS_PER_ACTIVITY)
            .toList()
    }

    fun extractPhotoEntries(
        record: HinduWorshipRecord,
        localSave: HinduWorshipLocalSave? = null
    ): List<HinduPhotoItem> {
        if (record.isMediaPurgedFromServer) {
            val savedOnly = decodePhotoValues(localSave?.localGalleryUri)
            return savedOnly.map { uri ->
                HinduPhotoItem(
                    primaryModel = uri,
                    remoteUrl = "",
                    fallbackUrl = "",
                    localPath = "",
                    galleryUri = uri
                )
            }
        }
        val galleryUris = decodePhotoValues(localSave?.localGalleryUri)
        val localPaths = decodePhotoValues(record.localPhotoPath)
        val remoteUrls = decodePhotoValues(record.photoUrl)
        val fallbackUrls = decodePhotoValues(record.photoFallbackUrl)
        val slotCount = maxOf(
            galleryUris.size,
            localPaths.size,
            remoteUrls.size,
            fallbackUrls.size
        ).coerceAtMost(MAX_PHOTOS_PER_ACTIVITY)

        val result = ArrayList<HinduPhotoItem>(slotCount)
        for (idx in 0 until slotCount) {
            val gallery = galleryUris.getOrNull(idx).orEmpty()
            val local = localPaths.getOrNull(idx).orEmpty()
            val remote = remoteUrls.getOrNull(idx).orEmpty()
            val fallback = fallbackUrls.getOrNull(idx).orEmpty()
            val primary = gallery.ifBlank { local.ifBlank { remote.ifBlank { fallback } } }
            if (primary.isNotBlank()) {
                result.add(
                    HinduPhotoItem(
                        primaryModel = primary,
                        remoteUrl = remote,
                        fallbackUrl = fallback,
                        localPath = local,
                        galleryUri = gallery
                    )
                )
            }
        }
        return result
    }

    fun photoCount(
        record: HinduWorshipRecord,
        localSave: HinduWorshipLocalSave? = null
    ): Int = extractPhotoEntries(record, localSave).size

    fun remotePhotoCount(record: HinduWorshipRecord): Int {
        if (record.isMediaPurgedFromServer) return 0
        val remoteCount = decodePhotoValues(record.photoUrl).size
        val fallbackCount = decodePhotoValues(record.photoFallbackUrl).size
        return maxOf(remoteCount, fallbackCount).coerceAtMost(MAX_PHOTOS_PER_ACTIVITY)
    }

    fun hasSavedAllPhotosLocally(
        record: HinduWorshipRecord,
        localSave: HinduWorshipLocalSave?
    ): Boolean {
        if (localSave == null) return false
        val savedCount = decodePhotoValues(localSave.localGalleryUri).size
        if (savedCount <= 0) return false
        val expectedCount = maxOf(remotePhotoCount(record), decodePhotoValues(record.localPhotoPath).size, 1)
        return savedCount >= expectedCount
    }

    fun sharesRemotePhotoWith(
        first: HinduWorshipRecord,
        second: HinduWorshipRecord
    ): Boolean {
        val urlsA = (decodePhotoValues(first.photoUrl) + decodePhotoValues(first.photoFallbackUrl)).toSet()
        if (urlsA.isEmpty()) return false
        val urlsB = decodePhotoValues(second.photoUrl) + decodePhotoValues(second.photoFallbackUrl)
        return urlsB.any { it in urlsA }
    }

    fun normalizeType(raw: String?): String {
        return when (raw?.trim()?.uppercase()) {
            HinduWorshipRecord.TYPE_TRI_SANDHYA_SIANG, "SIANG", "SANDHYA_SIANG" -> HinduWorshipRecord.TYPE_TRI_SANDHYA_SIANG
            HinduWorshipRecord.TYPE_TRI_SANDHYA_SORE, "SORE", "SANDHYA_SORE", "SANDHYA_MALAM" -> HinduWorshipRecord.TYPE_TRI_SANDHYA_SORE
            HinduWorshipRecord.TYPE_SEMBAHYANG_PURA, "PURA", "PURNAMA", "TILEM", "SEMBAHYANG" -> HinduWorshipRecord.TYPE_SEMBAHYANG_PURA
            HinduWorshipRecord.TYPE_SLOKA_DHARMA, "SLOKA", "GITA", "DHARMA", "DHARMA_WACANA" -> HinduWorshipRecord.TYPE_SLOKA_DHARMA
            HinduWorshipRecord.TYPE_SEVA_KEBAIKAN, "SEVA", "YAJNA", "BAKTI", "PUNIA" -> HinduWorshipRecord.TYPE_SEVA_KEBAIKAN
            HinduWorshipRecord.TYPE_IZIN_IBADAH, "IZIN", "SAKIT", "CUNTAKA" -> HinduWorshipRecord.TYPE_IZIN_IBADAH
            else -> HinduWorshipRecord.TYPE_TRI_SANDHYA_PAGI
        }
    }

    fun isTriSandhya(type: String): Boolean {
        val norm = normalizeType(type)
        return norm == HinduWorshipRecord.TYPE_TRI_SANDHYA_PAGI ||
            norm == HinduWorshipRecord.TYPE_TRI_SANDHYA_SIANG ||
            norm == HinduWorshipRecord.TYPE_TRI_SANDHYA_SORE
    }

    fun isExtraType(type: String): Boolean = normalizeType(type) in EXTRA_TYPES

    fun activityLabel(type: String, isEn: Boolean): String {
        return when (normalizeType(type)) {
            HinduWorshipRecord.TYPE_TRI_SANDHYA_PAGI -> if (isEn) "Morning Tri Sandhya (06:00)" else "Tri Sandhya Pagi"
            HinduWorshipRecord.TYPE_TRI_SANDHYA_SIANG -> if (isEn) "Midday Tri Sandhya (12:00)" else "Tri Sandhya Siang"
            HinduWorshipRecord.TYPE_TRI_SANDHYA_SORE -> if (isEn) "Evening Tri Sandhya (18:00)" else "Tri Sandhya Sore"
            HinduWorshipRecord.TYPE_SEMBAHYANG_PURA -> if (isEn) "Temple / Purnama Prayer" else "Sembahyang Pura / Purnama"
            HinduWorshipRecord.TYPE_SLOKA_DHARMA -> if (isEn) "Sloka Memorization & Dharma" else "Hafalan Sloka & Dharma"
            HinduWorshipRecord.TYPE_SEVA_KEBAIKAN -> if (isEn) "Seva / Yajna & Good Deeds" else "Seva / Bakti & Etika"
            HinduWorshipRecord.TYPE_IZIN_IBADAH -> if (isEn) "Sick / Cuntaka / Leave" else "Sakit / Cuntaka / Izin"
            else -> if (isEn) "Hindu Daily Activity" else "Kegiatan Harian Hindu"
        }
    }

    fun activityShortLabel(type: String, isEn: Boolean): String {
        return when (normalizeType(type)) {
            HinduWorshipRecord.TYPE_TRI_SANDHYA_PAGI -> if (isEn) "Morning" else "TS Pagi"
            HinduWorshipRecord.TYPE_TRI_SANDHYA_SIANG -> if (isEn) "Midday" else "TS Siang"
            HinduWorshipRecord.TYPE_TRI_SANDHYA_SORE -> if (isEn) "Evening" else "TS Sore"
            HinduWorshipRecord.TYPE_SEMBAHYANG_PURA -> if (isEn) "Temple" else "Pura/Hari Suci"
            HinduWorshipRecord.TYPE_SLOKA_DHARMA -> if (isEn) "Sloka" else "Sloka/Gita"
            HinduWorshipRecord.TYPE_SEVA_KEBAIKAN -> if (isEn) "Seva" else "Seva/Bakti"
            HinduWorshipRecord.TYPE_IZIN_IBADAH -> if (isEn) "Leave" else "Sakit/Izin"
            else -> if (isEn) "Hindu" else "Hindu"
        }
    }

    fun buildDailyWhatsappSummary(
        records: List<HinduWorshipRecord>,
        students: List<ChildStudent>,
        filterTitle: String,
        waliName: String,
        isEn: Boolean = false
    ): String {
        val active = records.filter { !it.isDeleted }
            .sortedWith(compareByDescending<HinduWorshipRecord> { it.activityDate }.thenByDescending { it.createdAt })
        val triSandhya = active.count { isTriSandhya(it.activityType) }
        val pura = active.count { normalizeType(it.activityType) == HinduWorshipRecord.TYPE_SEMBAHYANG_PURA }
        val pembinaan = active.count { isExtraType(it.activityType) }
        val dateFmt = SimpleDateFormat("dd MMM", if (isEn) Locale.ENGLISH else Locale("id", "ID"))

        return buildString {
            appendLine(if (isEn) "*HINDU DHARMA DAILY WORSHIP REPORT*" else "*LAPORAN KEGIATAN HARIAN AGAMA HINDU*")
            if (filterTitle.isNotBlank()) appendLine("_${filterTitle}_")
            appendLine(if (isEn) "Caregiver: *$waliName*" else "Wali Asuh: *$waliName*")
            appendLine(if (isEn) "Hindu Students: *${students.size}* • Total Logs: *${active.size}*" else "Siswa Hindu: *${students.size}* • Total Catatan: *${active.size}*")
            appendLine("• ${if (isEn) "Tri Sandhya (Morning/Noon/Evening)" else "Puja Tri Sandhya"}: *$triSandhya*")
            appendLine("• ${activityShortLabel(HinduWorshipRecord.TYPE_SEMBAHYANG_PURA, isEn)}: *$pura*")
            appendLine("• ${if (isEn) "Sloka/Seva/Leave" else "Sloka/Seva/Izin"}: *$pembinaan*")
            if (active.isNotEmpty()) {
                appendLine()
                appendLine(if (isEn) "*Recent Records:*" else "*Catatan Terbaru:*")
                active.take(15).forEachIndexed { idx, rec ->
                    val dStr = dateFmt.format(Date(rec.activityDate))
                    val typeLbl = activityShortLabel(rec.activityType, isEn)
                    val titlePart = rec.title.takeIf { it.isNotBlank() }?.let { " — $it" }.orEmpty()
                    val count = photoCount(rec)
                    val photoSuffix = if (count > 0) " [📷 $count]" else ""
                    appendLine("${idx + 1}. [$dStr] *${rec.studentName}* ($typeLbl)$titlePart$photoSuffix")
                }
            }
        }
    }

    fun todayDateKey(): String = dateKeyFromMillis(System.currentTimeMillis())

    fun dateKeyFromMillis(millis: Long): String {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.US)
        return sdf.format(Date(millis))
    }

    fun monthKeyFromRecord(record: HinduWorshipRecord): String {
        val key = record.dateKey.ifBlank { dateKeyFromMillis(record.activityDate) }
        return if (key.length >= 7) key.substring(0, 7) else dateKeyFromMillis(record.activityDate).substring(0, 7)
    }

    fun resolveRecordPbId(record: HinduWorshipRecord): String {
        val existing = record.pbRecordId.trim()
        if (existing.length == 15) return existing
        return PocketBaseIdCodec.toPbId(record.id)
    }

    fun hasRemotePhoto(record: HinduWorshipRecord): Boolean {
        return !record.isMediaPurgedFromServer &&
            (decodePhotoValues(record.photoUrl).isNotEmpty() || decodePhotoValues(record.photoFallbackUrl).isNotEmpty())
    }

    fun hasAnyPhoto(record: HinduWorshipRecord): Boolean {
        return !record.isMediaPurgedFromServer &&
            (decodePhotoValues(record.photoUrl).isNotEmpty() ||
                decodePhotoValues(record.photoFallbackUrl).isNotEmpty() ||
                decodePhotoValues(record.localPhotoPath).isNotEmpty())
    }

    fun isProofExpired(record: HinduWorshipRecord, now: Long = System.currentTimeMillis()): Boolean {
        if (record.isMediaPurgedFromServer || record.proofStatus == HinduWorshipRecord.PROOF_STATUS_EXPIRED) {
            return true
        }
        val exp = record.proofExpiresAt ?: return false
        return exp <= now
    }

    fun isProofActive(record: HinduWorshipRecord, now: Long = System.currentTimeMillis()): Boolean {
        if (isProofExpired(record, now)) return false
        return hasAnyPhoto(record)
    }

    fun remainingDays(record: HinduWorshipRecord, now: Long = System.currentTimeMillis()): Long {
        val exp = record.proofExpiresAt ?: return 0L
        val diff = exp - now
        if (diff <= 0L) return 0L
        return max(1L, (diff + DAY_MILLIS - 1L) / DAY_MILLIS)
    }

    fun matchesStudent(record: HinduWorshipRecord, student: ChildStudent): Boolean {
        if (record.studentId > 0L && student.id > 0L && record.studentId == student.id) return true
        val rNik = record.studentNik.trim()
        val sNik = student.nik.trim()
        if (rNik.isNotBlank() && sNik.isNotBlank() && rNik == sNik) return true
        val rNis = record.studentNis.trim()
        val sNis = student.nis.trim()
        if (rNis.isNotBlank() && sNis.isNotBlank() && rNis == sNis) return true
        return record.studentName.trim().equals(student.name.trim(), ignoreCase = true)
    }

    fun recordsForStudent(records: List<HinduWorshipRecord>, student: ChildStudent): List<HinduWorshipRecord> {
        return records.filter { !it.isDeleted && matchesStudent(it, student) }
            .sortedWith(compareByDescending<HinduWorshipRecord> { it.activityDate }.thenByDescending { it.createdAt })
    }
}
