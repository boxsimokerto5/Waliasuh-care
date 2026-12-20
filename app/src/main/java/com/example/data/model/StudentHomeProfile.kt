package com.example.data.model

import android.net.Uri
import org.json.JSONArray
import org.json.JSONObject

data class StudentParentPhoneItem(
    val label: String = "Utama",
    val phone: String = ""
)

data class StudentHomeProfile(
    val noteId: Long = 0L,
    val studentId: Long = 0L,
    val schoolId: String = "SRT1-KDR",
    val phones: List<StudentParentPhoneItem> = emptyList(),
    val mapLink: String = "",
    val homePhotos: List<JournalImageAttachment> = emptyList(),
    val updatedAt: Long = System.currentTimeMillis()
)

object StudentHomeProfileHelper {
    const val MAX_PHONES = 4
    const val MAX_HOME_PHOTOS = 3
    val DEFAULT_PHONE_LABELS = listOf("Utama", "Ibu", "Ayah", "Wali")

    fun toMirrorNote(
        profile: StudentHomeProfile,
        authorUsername: String = "",
        authorName: String = "Wali Asuh"
    ): SharedJournalNote {
        val phonesArr = JSONArray()
        profile.phones
            .filter { it.phone.trim().isNotBlank() }
            .take(MAX_PHONES)
            .forEachIndexed { idx, item ->
                phonesArr.put(
                    JSONObject()
                        .put("label", item.label.trim().ifBlank { DEFAULT_PHONE_LABELS.getOrElse(idx) { "Lainnya" } })
                        .put("phone", item.phone.trim())
                )
            }
        val meta = JSONObject()
            .put("type", "student_home_profile")
            .put("studentId", profile.studentId)
            .put("mapLink", profile.mapLink.trim())
            .put("phones", phonesArr)
        val now = maxOf(System.currentTimeMillis(), profile.updatedAt)
        return SharedJournalNote(
            id = profile.noteId,
            schoolId = profile.schoolId.trim().ifBlank { "SRT1-KDR" },
            category = SharedJournalHelper.CATEGORY_STUDENT_HOME_PROFILE_MIRROR,
            title = "HOME_PROFILE_${profile.studentId}",
            content = meta.toString(),
            checklistJson = "",
            imageUrlsJson = SharedJournalHelper.serializeImages(profile.homePhotos.take(MAX_HOME_PHOTOS)),
            isPinned = false,
            authorUsername = authorUsername.trim(),
            authorName = authorName.trim().ifBlank { "Wali Asuh" },
            isDeleted = false,
            createdAt = if (profile.updatedAt > 0L) profile.updatedAt else now,
            updatedAt = now
        )
    }

    fun parseFromNote(note: SharedJournalNote): StudentHomeProfile? {
        if (!note.category.equals(SharedJournalHelper.CATEGORY_STUDENT_HOME_PROFILE_MIRROR, ignoreCase = true)) {
            return null
        }
        return runCatching {
            val json = if (note.content.isNotBlank()) JSONObject(note.content) else JSONObject()
            val studentId = json.optLong("studentId", 0L).takeIf { it > 0L }
                ?: note.title.removePrefix("HOME_PROFILE_").toLongOrNull()
                ?: 0L
            if (studentId <= 0L) return null

            val phonesList = mutableListOf<StudentParentPhoneItem>()
            val arr = json.optJSONArray("phones")
            if (arr != null) {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val phone = obj.optString("phone", "").trim()
                    if (phone.isNotBlank()) {
                        val label = obj.optString("label", "")
                            .trim()
                            .ifBlank { DEFAULT_PHONE_LABELS.getOrElse(i) { "Lainnya" } }
                        phonesList.add(StudentParentPhoneItem(label = label, phone = phone))
                    }
                }
            }

            StudentHomeProfile(
                noteId = note.id,
                studentId = studentId,
                schoolId = note.schoolId.ifBlank { "SRT1-KDR" },
                phones = phonesList.take(MAX_PHONES),
                mapLink = json.optString("mapLink", "").trim(),
                homePhotos = SharedJournalHelper.parseImages(note.imageUrlsJson).take(MAX_HOME_PHOTOS),
                updatedAt = note.updatedAt
            )
        }.getOrNull()
    }

    fun mergedPhones(student: ChildStudent, profile: StudentHomeProfile?): List<StudentParentPhoneItem> {
        val saved = profile?.phones?.filter { it.phone.isNotBlank() }.orEmpty()
        if (saved.isNotEmpty()) return saved.take(MAX_PHONES)
        val primary = student.parentPhone.trim()
        return if (primary.isNotBlank()) {
            listOf(StudentParentPhoneItem(label = "Utama", phone = primary))
        } else {
            emptyList()
        }
    }

    fun normalizeWhatsAppDigits(rawPhone: String): String {
        val digits = rawPhone.filter { it.isDigit() }
        return when {
            digits.isEmpty() -> ""
            digits.startsWith("0") -> "62" + digits.substring(1)
            digits.startsWith("8") -> "62$digits"
            else -> digits
        }
    }

    fun buildMapsUri(rawInput: String): Uri? {
        val clean = rawInput.trim()
        if (clean.isBlank()) return null
        val lower = clean.lowercase()
        return when {
            lower.startsWith("http://") || lower.startsWith("https://") || lower.startsWith("geo:") -> {
                runCatching { Uri.parse(clean) }.getOrNull()
            }
            lower.startsWith("maps.app.goo.gl") ||
                lower.startsWith("goo.gl/maps") ||
                lower.startsWith("maps.google.") ||
                lower.startsWith("www.google.com/maps") ||
                lower.startsWith("google.com/maps") -> {
                runCatching { Uri.parse("https://$clean") }.getOrNull()
            }
            Regex("^-?\\d{1,3}(\\.\\d+)?\\s*,\\s*-?\\d{1,3}(\\.\\d+)?$").matches(clean) -> {
                val encoded = Uri.encode(clean.replace("\\s+".toRegex(), ""))
                runCatching { Uri.parse("https://www.google.com/maps/search/?api=1&query=$encoded") }.getOrNull()
            }
            else -> null
        }
    }
}
