package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlin.math.max

@Entity(tableName = "shift_messages")
data class ShiftMessage(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val followUpDate: Long,
    val shift: String = "Semua Shift",
    val targetWali: String = "Semua Wali Asuh",
    val messageContent: String,
    val priority: String = "BIASA", // URGENT, SEDANG, BIASA
    val senderName: String,
    val createdAt: Long = System.currentTimeMillis(),
    val isCompleted: Boolean = false,
    val completedBy: String = "",
    val completedAt: Long = 0L,
    val schoolId: String = "SRT1-KDR",
    val photoUrl: String = "",
    val photoFallbackUrl: String = "",
    val localPhotoPath: String = "",
    val pbRecordId: String = "",
    val pbCollectionId: String = "",
    val pbFilename: String = "",
    val photoUploadedAt: Long? = null,
    val photoExpiresAt: Long? = null,
    val isMediaPurgedFromServer: Boolean = false
)

data class ShiftMessagePhotoItem(
    val primaryModel: String,
    val remoteUrl: String,
    val fallbackUrl: String,
    val localPath: String
)

object ShiftMessagePhotoHelper {
    const val MAX_PHOTOS = 2
    const val RETENTION_DAYS = 90L
    const val DAY_MILLIS = 86_400_000L
    const val RETENTION_MILLIS = RETENTION_DAYS * DAY_MILLIS
    private const val MULTI_VALUE_SEPARATOR = "\n"

    fun computeExpiresAt(uploadedAt: Long): Long = uploadedAt + RETENTION_MILLIS

    fun encodePhotoValues(
        values: List<String>,
        maxItems: Int = MAX_PHOTOS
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
            .take(MAX_PHOTOS)
            .toList()
    }

    fun isPhotoExpired(msg: ShiftMessage, nowMillis: Long = System.currentTimeMillis()): Boolean {
        val hasMeta = msg.photoUrl.isNotBlank() || msg.photoFallbackUrl.isNotBlank() ||
            msg.localPhotoPath.isNotBlank() || msg.pbFilename.isNotBlank()
        if (!hasMeta) return false
        val expires = msg.photoExpiresAt ?: return false
        return expires > 0L && nowMillis > expires
    }

    fun remainingDays(msg: ShiftMessage, nowMillis: Long = System.currentTimeMillis()): Long {
        val expires = msg.photoExpiresAt ?: return RETENTION_DAYS
        if (expires <= nowMillis) return 0L
        return ((expires - nowMillis) + DAY_MILLIS - 1L) / DAY_MILLIS
    }

    fun hasAnyPhoto(msg: ShiftMessage, nowMillis: Long = System.currentTimeMillis()): Boolean {
        if (isPhotoExpired(msg, nowMillis)) return false
        return extractPhotoEntries(msg).isNotEmpty()
    }

    fun extractPhotoEntries(msg: ShiftMessage): List<ShiftMessagePhotoItem> {
        val localPaths = decodePhotoValues(msg.localPhotoPath)
        val remoteUrls = if (msg.isMediaPurgedFromServer) emptyList() else decodePhotoValues(msg.photoUrl)
        val fallbackUrls = if (msg.isMediaPurgedFromServer) emptyList() else decodePhotoValues(msg.photoFallbackUrl)
        val total = max(localPaths.size, max(remoteUrls.size, fallbackUrls.size)).coerceAtMost(MAX_PHOTOS)
        if (total <= 0) return emptyList()

        return (0 until total).mapNotNull { idx ->
            val localPath = localPaths.getOrNull(idx).orEmpty()
            val remote = remoteUrls.getOrNull(idx).orEmpty()
            val fallback = fallbackUrls.getOrNull(idx).orEmpty()
            val primary = listOf(localPath, remote, fallback).firstOrNull { it.isNotBlank() }.orEmpty()
            if (primary.isBlank()) {
                null
            } else {
                ShiftMessagePhotoItem(
                    primaryModel = primary,
                    remoteUrl = remote,
                    fallbackUrl = fallback,
                    localPath = localPath
                )
            }
        }
    }
}
