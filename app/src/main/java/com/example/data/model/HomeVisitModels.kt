package com.example.data.model

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.os.Build
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

data class HomeVisitSession(
    val id: Long = 0L,
    val schoolId: String = "SRT1-KDR",
    val title: String = "",
    val description: String = "",
    val isActive: Boolean = true,
    val sessionDate: Long = System.currentTimeMillis(),
    val createdBy: String = "",
    val createdById: String = "",
    val isDeleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class HomeVisitReport(
    val id: Long = 0L,
    val schoolId: String = "SRT1-KDR",
    val sessionId: Long = 0L,
    val sessionTitle: String = "",
    val studentId: Long = 0L,
    val studentName: String = "",
    val studentClass: String = "",
    val studentAddress: String = "",
    val parentName: String = "",
    val visitDate: Long = System.currentTimeMillis(),
    val officerName: String = "",
    val officerUsername: String = "",
    val reportText: String = "",
    val photos: List<JournalImageAttachment> = emptyList(),
    val isDeleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

object HomeVisitHelper {
    const val MIN_PHOTOS = 2
    const val MAX_PHOTOS = 4
    const val MONTH_ALL = "ALL"

    fun sessionToMirrorNote(session: HomeVisitSession): SharedJournalNote {
        val meta = JSONObject()
            .put("type", "home_visit_session")
            .put("description", session.description.trim())
            .put("isActive", session.isActive)
            .put("sessionDate", session.sessionDate)
            .put("createdBy", session.createdBy.trim())
            .put("createdById", session.createdById.trim())
        return SharedJournalNote(
            id = session.id,
            schoolId = session.schoolId.trim().ifBlank { "SRT1-KDR" },
            category = SharedJournalHelper.CATEGORY_HOME_VISIT_SESSION_MIRROR,
            title = session.title.trim(),
            content = meta.toString(),
            checklistJson = "",
            imageUrlsJson = "",
            isPinned = session.isActive,
            authorUsername = session.createdById.trim(),
            authorName = session.createdBy.trim().ifBlank { "Admin Utama" },
            isDeleted = session.isDeleted,
            createdAt = session.createdAt,
            updatedAt = session.updatedAt
        )
    }

    fun parseSessionFromNote(note: SharedJournalNote): HomeVisitSession? {
        if (!note.category.equals(SharedJournalHelper.CATEGORY_HOME_VISIT_SESSION_MIRROR, ignoreCase = true)) {
            return null
        }
        return runCatching {
            val json = if (note.content.isNotBlank()) JSONObject(note.content) else JSONObject()
            HomeVisitSession(
                id = note.id,
                schoolId = note.schoolId.ifBlank { "SRT1-KDR" },
                title = note.title.trim().ifBlank { json.optString("title", "Sesi Home Visit") },
                description = json.optString("description", ""),
                isActive = json.optBoolean("isActive", note.isPinned),
                sessionDate = json.optLong("sessionDate", note.createdAt),
                createdBy = json.optString("createdBy", note.authorName).ifBlank { note.authorName },
                createdById = json.optString("createdById", note.authorUsername).ifBlank { note.authorUsername },
                isDeleted = note.isDeleted,
                createdAt = note.createdAt,
                updatedAt = note.updatedAt
            )
        }.getOrNull()
    }

    fun reportToMirrorNote(report: HomeVisitReport): SharedJournalNote {
        val meta = JSONObject()
            .put("type", "home_visit_report")
            .put("sessionId", report.sessionId)
            .put("sessionTitle", report.sessionTitle.trim())
            .put("studentId", report.studentId)
            .put("studentName", report.studentName.trim())
            .put("studentClass", report.studentClass.trim())
            .put("studentAddress", report.studentAddress.trim())
            .put("parentName", report.parentName.trim())
            .put("visitDate", report.visitDate)
            .put("officerName", report.officerName.trim())
            .put("officerUsername", report.officerUsername.trim())
            .put("reportText", report.reportText.trim())
        return SharedJournalNote(
            id = report.id,
            schoolId = report.schoolId.trim().ifBlank { "SRT1-KDR" },
            category = SharedJournalHelper.CATEGORY_HOME_VISIT_REPORT_MIRROR,
            title = report.studentName.trim().ifBlank { "Laporan Home Visit" },
            content = meta.toString(),
            checklistJson = "",
            imageUrlsJson = SharedJournalHelper.serializeImages(report.photos),
            isPinned = false,
            authorUsername = report.officerUsername.trim(),
            authorName = report.officerName.trim().ifBlank { "Petugas" },
            isDeleted = report.isDeleted,
            createdAt = report.createdAt,
            updatedAt = report.updatedAt
        )
    }

    fun parseReportFromNote(note: SharedJournalNote): HomeVisitReport? {
        if (!note.category.equals(SharedJournalHelper.CATEGORY_HOME_VISIT_REPORT_MIRROR, ignoreCase = true)) {
            return null
        }
        return runCatching {
            val json = if (note.content.isNotBlank()) JSONObject(note.content) else JSONObject()
            HomeVisitReport(
                id = note.id,
                schoolId = note.schoolId.ifBlank { "SRT1-KDR" },
                sessionId = json.optLong("sessionId", 0L),
                sessionTitle = json.optString("sessionTitle", ""),
                studentId = json.optLong("studentId", 0L),
                studentName = json.optString("studentName", note.title).ifBlank { note.title },
                studentClass = json.optString("studentClass", ""),
                studentAddress = json.optString("studentAddress", ""),
                parentName = json.optString("parentName", ""),
                visitDate = json.optLong("visitDate", note.createdAt),
                officerName = json.optString("officerName", note.authorName).ifBlank { note.authorName },
                officerUsername = json.optString("officerUsername", note.authorUsername).ifBlank { note.authorUsername },
                reportText = json.optString("reportText", ""),
                photos = SharedJournalHelper.parseImages(note.imageUrlsJson),
                isDeleted = note.isDeleted,
                createdAt = note.createdAt,
                updatedAt = note.updatedAt
            )
        }.getOrNull()
    }

    fun canEditReport(
        report: HomeVisitReport,
        currentUsername: String?,
        currentWaliName: String?,
        isAdmin: Boolean
    ): Boolean {
        if (isAdmin) return true
        val user = currentUsername?.trim().orEmpty()
        val ownerUser = report.officerUsername.trim()
        if (user.isNotBlank() && ownerUser.isNotBlank()) {
            return user.equals(ownerUser, ignoreCase = true)
        }
        val wali = currentWaliName?.trim().orEmpty()
        val ownerName = report.officerName.trim()
        return wali.isNotBlank() && ownerName.isNotBlank() && wali.equals(ownerName, ignoreCase = true)
    }

    fun resolveParentName(student: ChildStudent): String {
        val rawEmergency = student.emergencyContact.trim()
            .replace(Regex("^(Ibu|Ayah|Wali|Orang Tua|Ortu)\\s*[:\\-]\\s*", RegexOption.IGNORE_CASE), "")
            .trim()
        return when {
            student.motherName.isNotBlank() -> student.motherName.trim()
            rawEmergency.isNotBlank() -> rawEmergency
            else -> ""
        }
    }

    fun resolveFullAddress(student: ChildStudent): String {
        val addr = student.address.trim()
        val kec = student.district.trim()
        return when {
            addr.isNotBlank() -> addr
            kec.isNotBlank() -> kec
            else -> ""
        }
    }

    fun monthKey(millis: Long): String {
        return SimpleDateFormat("yyyy-MM", Locale.US).format(Date(millis))
    }

    fun formatMonthLabel(monthKey: String, isEn: Boolean, short: Boolean = false): String {
        if (monthKey == MONTH_ALL) {
            return if (isEn) {
                if (short) "All Months" else "All Months"
            } else {
                if (short) "Semua Bln" else "Semua Bulan"
            }
        }
        return try {
            val parsed = SimpleDateFormat("yyyy-MM", Locale.US).parse(monthKey) ?: return monthKey
            val locale = if (isEn) Locale.ENGLISH else Locale("id", "ID")
            val pattern = if (short) "MMM yyyy" else "MMMM yyyy"
            SimpleDateFormat(pattern, locale).format(parsed)
        } catch (_: Exception) {
            monthKey
        }
    }

    fun formatDayDate(millis: Long, isEn: Boolean): String {
        val locale = if (isEn) Locale.ENGLISH else Locale("id", "ID")
        return SimpleDateFormat("EEEE, d MMMM yyyy", locale).format(Date(millis))
    }

    fun formatShortDate(millis: Long, isEn: Boolean): String {
        val locale = if (isEn) Locale.ENGLISH else Locale("id", "ID")
        return SimpleDateFormat("d MMM yyyy", locale).format(Date(millis))
    }

    fun formatVeryShortDate(millis: Long, isEn: Boolean): String {
        val locale = if (isEn) Locale.ENGLISH else Locale("id", "ID")
        return SimpleDateFormat("d MMM", locale).format(Date(millis))
    }

    /**
     * Save picked/captured Uri into internal storage as compressed WebP (max 1280px)
     * so PocketBase multipart upload & PDF rendering are fast and reliable.
     */
    fun saveUriAsCompressedPhoto(context: Context, uri: Uri): JournalImageAttachment? {
        return runCatching {
            val resolver = context.contentResolver
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return null

            val maxDim = 1280
            var sampleSize = 1
            while (boundsOpts.outWidth / sampleSize > maxDim * 2 || boundsOpts.outHeight / sampleSize > maxDim * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val rawBitmap = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val scaled = scaleBitmapDown(rawBitmap, maxDim)
            val rotated = applyExifRotationIfNeeded(context, uri, scaled)

            val dir = File(context.filesDir, "home_visit_photos").apply { mkdirs() }
            val filename = "hv_${System.currentTimeMillis()}_${UUID.randomUUID().toString().take(6)}.webp"
            val outFile = File(dir, filename)
            val webpFormat = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                Bitmap.CompressFormat.WEBP_LOSSY
            } else {
                @Suppress("DEPRECATION")
                Bitmap.CompressFormat.WEBP
            }
            FileOutputStream(outFile).use { fos ->
                rotated.compress(webpFormat, 78, fos)
            }
            if (rotated !== scaled) rotated.recycle()
            if (scaled !== rawBitmap) scaled.recycle()
            rawBitmap.recycle()

            if (!outFile.exists() || outFile.length() == 0L) return null
            JournalImageAttachment(
                id = UUID.randomUUID().toString().take(10),
                url = "",
                fallbackUrl = "",
                localPath = outFile.absolutePath
            )
        }.getOrNull()
    }

    private fun scaleBitmapDown(src: Bitmap, maxDim: Int): Bitmap {
        val w = src.width
        val h = src.height
        val longest = maxOf(w, h)
        if (longest <= maxDim) return src
        val ratio = maxDim.toFloat() / longest.toFloat()
        val newW = (w * ratio).toInt().coerceAtLeast(1)
        val newH = (h * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(src, newW, newH, true)
    }

    private fun applyExifRotationIfNeeded(context: Context, uri: Uri, bitmap: Bitmap): Bitmap {
        return runCatching {
            val exifStream = context.contentResolver.openInputStream(uri) ?: return bitmap
            val orientation = exifStream.use {
                android.media.ExifInterface(it)
                    .getAttributeInt(
                        android.media.ExifInterface.TAG_ORIENTATION,
                        android.media.ExifInterface.ORIENTATION_NORMAL
                    )
            }
            val degrees = when (orientation) {
                android.media.ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                android.media.ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                android.media.ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
            if (degrees == 0f) bitmap else {
                val matrix = Matrix().apply { postRotate(degrees) }
                Bitmap.createBitmap(bitmap, 0, 0, bitmap.width, bitmap.height, matrix, true)
            }
        }.getOrDefault(bitmap)
    }
}
