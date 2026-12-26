package com.example.data.model

import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Satu jejak riwayat perubahan pasal sebelum diedit.
 * Disimpan secara permanen dan kronologis (tidak pernah ditimpa saat ada revisi berikutnya).
 */
data class KesepakatanClauseRevision(
    val revisionNumber: Int,
    val previousNumberLabel: String,
    val previousTitle: String = "",
    val previousContent: String,
    val changedAt: Long,
    val changedByName: String = ""
)

/**
 * Satu pasal di dalam kategori Kesepakatan Bersama, lengkap dengan seluruh riwayat revisinya.
 */
data class KesepakatanClause(
    val id: String = UUID.randomUUID().toString().take(12),
    val numberLabel: String = "Pasal 1",
    val title: String = "",
    val content: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val createdByName: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
    val updatedByName: String = "",
    val revisions: List<KesepakatanClauseRevision> = emptyList()
) {
    val editCount: Int
        get() = revisions.size

    val hasBeenEdited: Boolean
        get() = revisions.isNotEmpty()
}

/**
 * Satu kategori Kesepakatan Bersama (misal: Peminjaman HP, Jam Malam, Izin Keluar)
 * yang memuat daftar Pasal 1, Pasal 2, dst. Tersinkron per sekolah lewat mirror SharedJournalNote.
 */
data class KesepakatanCategory(
    val id: Long = 0L,
    val schoolId: String = "SRT1-KDR",
    val name: String = "",
    val description: String = "",
    val sortOrder: Int = 0,
    val clauses: List<KesepakatanClause> = emptyList(),
    val deletedClauseIds: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val createdByName: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
    val updatedByName: String = ""
) {
    val totalRevisionsCount: Int
        get() = clauses.sumOf { it.editCount }
}

object KesepakatanBersamaHelper {

    /**
     * Hak input/kelola Kesepakatan Bersama:
     * - Admin Sekolah (UserRole.ADMIN) / Super Admin
     * - Wali Asuh yang dijadikan Anak Admin Utama (isAnakAdminSekolah / isAnakSuperAdmin)
     */
    fun canManageKesepakatan(
        isSchoolAdminOrSuper: Boolean,
        isAnakSuperAdmin: Boolean,
        isAnakAdminSekolah: Boolean
    ): Boolean {
        return isSchoolAdminOrSuper || isAnakSuperAdmin || isAnakAdminSekolah
    }

    /**
     * Terapkan perubahan pada pasal yang sudah ada dengan menyimpan versi sebelumnya
     * secara permanen di daftar `revisions` (meski diubah 4x atau lebih, semua versi tetap melekat).
     */
    fun applyClauseEdit(
        existing: KesepakatanClause,
        newNumberLabel: String,
        newTitle: String,
        newContent: String,
        editorName: String,
        now: Long = System.currentTimeMillis()
    ): KesepakatanClause {
        val cleanNumber = newNumberLabel.trim().ifBlank { existing.numberLabel }
        val cleanTitle = newTitle.trim()
        val cleanContent = newContent.trim()
        val cleanEditor = editorName.trim().ifBlank { "Admin Sekolah" }

        val isMeaningfulChange =
            cleanNumber != existing.numberLabel.trim() ||
                cleanTitle != existing.title.trim() ||
                cleanContent != existing.content.trim()

        if (!isMeaningfulChange) {
            return existing
        }

        val snapshot = KesepakatanClauseRevision(
            revisionNumber = existing.revisions.size + 1,
            previousNumberLabel = existing.numberLabel.trim(),
            previousTitle = existing.title.trim(),
            previousContent = existing.content.trim(),
            changedAt = now,
            changedByName = cleanEditor
        )

        return existing.copy(
            numberLabel = cleanNumber,
            title = cleanTitle,
            content = cleanContent,
            updatedAt = maxOf(now, existing.updatedAt + 1L),
            updatedByName = cleanEditor,
            revisions = existing.revisions + snapshot
        )
    }

    fun nextSuggestedClauseLabel(existingClauses: List<KesepakatanClause>, isEn: Boolean): String {
        val prefix = if (isEn) "Article" else "Pasal"
        val maxNum = existingClauses.mapNotNull { clause ->
            Regex("\\d+").find(clause.numberLabel)?.value?.toIntOrNull()
        }.maxOrNull() ?: existingClauses.size
        return "$prefix ${maxNum + 1}"
    }

    fun serializeCategoryPayload(category: KesepakatanCategory): String {
        val clausesArr = JSONArray()
        category.clauses.forEach { clause ->
            val revArr = JSONArray()
            clause.revisions.forEach { rev ->
                revArr.put(
                    JSONObject()
                        .put("revisionNumber", rev.revisionNumber)
                        .put("previousNumberLabel", rev.previousNumberLabel)
                        .put("previousTitle", rev.previousTitle)
                        .put("previousContent", rev.previousContent)
                        .put("changedAt", rev.changedAt)
                        .put("changedByName", rev.changedByName)
                )
            }
            clausesArr.put(
                JSONObject()
                    .put("id", clause.id)
                    .put("numberLabel", clause.numberLabel)
                    .put("title", clause.title)
                    .put("content", clause.content)
                    .put("createdAt", clause.createdAt)
                    .put("createdByName", clause.createdByName)
                    .put("updatedAt", clause.updatedAt)
                    .put("updatedByName", clause.updatedByName)
                    .put("revisions", revArr)
            )
        }

        val deletedArr = JSONArray()
        category.deletedClauseIds.map { it.trim() }.filter { it.isNotBlank() }.distinct().forEach {
            deletedArr.put(it)
        }

        return JSONObject()
            .put("schemaVersion", 2)
            .put("schoolId", category.schoolId)
            .put("name", category.name)
            .put("description", category.description)
            .put("sortOrder", category.sortOrder)
            .put("createdAt", category.createdAt)
            .put("createdByName", category.createdByName)
            .put("updatedAt", category.updatedAt)
            .put("updatedByName", category.updatedByName)
            .put("clauses", clausesArr)
            .put("deletedClauseIds", deletedArr)
            .toString()
    }

    fun toMirrorNote(
        category: KesepakatanCategory,
        authorUsername: String,
        isDeleted: Boolean = false
    ): SharedJournalNote {
        return SharedJournalNote(
            id = category.id,
            schoolId = category.schoolId.trim().ifBlank { "SRT1-KDR" },
            category = SharedJournalHelper.CATEGORY_KESEPAKATAN_MIRROR,
            title = category.name.trim(),
            content = serializeCategoryPayload(category),
            checklistJson = "",
            imageUrlsJson = "",
            isPinned = false,
            authorUsername = authorUsername.trim(),
            authorName = category.updatedByName.ifBlank { category.createdByName.ifBlank { "Admin Sekolah" } },
            isDeleted = isDeleted,
            createdAt = category.createdAt,
            updatedAt = category.updatedAt
        )
    }

    fun fromMirrorNote(note: SharedJournalNote): KesepakatanCategory? {
        if (note.isDeleted) return null
        if (!note.category.trim().equals(SharedJournalHelper.CATEGORY_KESEPAKATAN_MIRROR, ignoreCase = true)) {
            return null
        }
        val raw = note.content.trim()
        if (raw.isBlank()) return null
        return runCatching {
            val obj = JSONObject(raw)
            val clausesArr = obj.optJSONArray("clauses") ?: JSONArray()
            val clauses = buildList {
                for (i in 0 until clausesArr.length()) {
                    val cObj = clausesArr.optJSONObject(i) ?: continue
                    val revArr = cObj.optJSONArray("revisions") ?: JSONArray()
                    val revisions = buildList {
                        for (r in 0 until revArr.length()) {
                            val rObj = revArr.optJSONObject(r) ?: continue
                            val prevContent = rObj.optString("previousContent", "")
                            if (prevContent.isBlank() && rObj.optString("previousTitle", "").isBlank()) continue
                            add(
                                KesepakatanClauseRevision(
                                    revisionNumber = rObj.optInt("revisionNumber", r + 1),
                                    previousNumberLabel = rObj.optString("previousNumberLabel", "Pasal ${i + 1}"),
                                    previousTitle = rObj.optString("previousTitle", ""),
                                    previousContent = prevContent,
                                    changedAt = rObj.optLong("changedAt", note.updatedAt),
                                    changedByName = rObj.optString("changedByName", "")
                                )
                            )
                        }
                    }
                    add(
                        KesepakatanClause(
                            id = cObj.optString("id", "").ifBlank { "clause_${note.id}_$i" },
                            numberLabel = cObj.optString("numberLabel", "Pasal ${i + 1}").ifBlank { "Pasal ${i + 1}" },
                            title = cObj.optString("title", ""),
                            content = cObj.optString("content", ""),
                            createdAt = cObj.optLong("createdAt", note.createdAt),
                            createdByName = cObj.optString("createdByName", note.authorName),
                            updatedAt = cObj.optLong("updatedAt", note.updatedAt),
                            updatedByName = cObj.optString("updatedByName", note.authorName),
                            revisions = revisions
                        )
                    )
                }
            }
            val deletedArr = obj.optJSONArray("deletedClauseIds") ?: JSONArray()
            val deletedClauseIds = buildList {
                for (d in 0 until deletedArr.length()) {
                    val did = deletedArr.optString(d, "").trim()
                    if (did.isNotBlank()) add(did)
                }
            }.distinct()
            val deletedSet = deletedClauseIds.toSet()
            KesepakatanCategory(
                id = note.id,
                schoolId = obj.optString("schoolId", note.schoolId).ifBlank { note.schoolId },
                name = obj.optString("name", note.title).ifBlank { note.title },
                description = obj.optString("description", ""),
                sortOrder = obj.optInt("sortOrder", 0),
                clauses = clauses.filterNot { it.id in deletedSet },
                deletedClauseIds = deletedClauseIds,
                createdAt = obj.optLong("createdAt", note.createdAt),
                createdByName = obj.optString("createdByName", note.authorName),
                updatedAt = maxOf(obj.optLong("updatedAt", note.updatedAt), note.updatedAt),
                updatedByName = obj.optString("updatedByName", note.authorName)
            )
        }.getOrNull()
    }

    /**
     * Menggabungkan dua versi kategori Kesepakatan Bersama pada level PASAL & RIWAYAT REVISI.
     * Menjamin penambahan pasal berbeda di dua perangkat tidak saling menimpa,
     * sambil tetap menghormati pasal yang memang sengaja dihapus (tombstone `deletedClauseIds`).
     */
    fun mergeCategories(
        local: KesepakatanCategory,
        remote: KesepakatanCategory
    ): KesepakatanCategory {
        val mergedDeletedIds = (local.deletedClauseIds + remote.deletedClauseIds)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
        val deletedSet = mergedDeletedIds.toSet()

        val localById = local.clauses.associateBy { it.id }
        val remoteById = remote.clauses.associateBy { it.id }
        val allIds = (local.clauses.map { it.id } + remote.clauses.map { it.id }).distinct()

        val mergedClauses = buildList {
            for (cid in allIds) {
                if (cid in deletedSet) continue
                val loc = localById[cid]
                val rem = remoteById[cid]
                when {
                    loc != null && rem == null -> add(loc)
                    rem != null && loc == null -> add(rem)
                    loc != null && rem != null -> {
                        val winner = if (rem.updatedAt > loc.updatedAt) rem else loc
                        val mergedRevisions = (loc.revisions + rem.revisions)
                            .distinctBy { "${it.changedAt}|${it.previousNumberLabel.trim()}|${it.previousTitle.trim()}|${it.previousContent.trim()}" }
                            .sortedBy { it.changedAt }
                            .mapIndexed { idx, rev -> rev.copy(revisionNumber = idx + 1) }
                        add(
                            winner.copy(
                                createdAt = minOf(loc.createdAt, rem.createdAt),
                                createdByName = loc.createdByName.ifBlank { rem.createdByName },
                                revisions = mergedRevisions
                            )
                        )
                    }
                }
            }
        }.sortedBy { it.createdAt }

        val metaWinner = if (remote.updatedAt > local.updatedAt) remote else local
        return metaWinner.copy(
            id = if (local.id > 0L) local.id else remote.id,
            schoolId = metaWinner.schoolId.ifBlank { local.schoolId.ifBlank { remote.schoolId } },
            clauses = mergedClauses,
            deletedClauseIds = mergedDeletedIds,
            createdAt = minOf(local.createdAt, remote.createdAt),
            createdByName = local.createdByName.ifBlank { remote.createdByName },
            updatedAt = maxOf(local.updatedAt, remote.updatedAt)
        )
    }

    /**
     * Menggabungkan dua mirror SharedJournalNote untuk KESEPAKATAN_BERSAMA_MIRROR.
     * Mengembalikan null jika bukan mirror kesepakatan atau salah satu payload gagal dibaca.
     */
    fun mergeMirrorNotes(
        local: SharedJournalNote,
        remote: SharedJournalNote
    ): SharedJournalNote? {
        val cat = SharedJournalHelper.CATEGORY_KESEPAKATAN_MIRROR
        if (!local.category.trim().equals(cat, ignoreCase = true) ||
            !remote.category.trim().equals(cat, ignoreCase = true)
        ) {
            return null
        }
        // Hormati penghapusan kategori jika timestamp hapus lebih baru
        if (local.isDeleted && local.updatedAt >= remote.updatedAt) return local
        if (remote.isDeleted && remote.updatedAt >= local.updatedAt) return remote
        if (local.isDeleted && !remote.isDeleted) return remote
        if (remote.isDeleted && !local.isDeleted) return local

        val locCat = fromMirrorNote(local) ?: return null
        val remCat = fromMirrorNote(remote) ?: return null
        val merged = mergeCategories(locCat, remCat)
        val authorWinner = if (remote.updatedAt > local.updatedAt) remote.authorUsername else local.authorUsername
        return toMirrorNote(
            category = merged,
            authorUsername = authorWinner.ifBlank { local.authorUsername.ifBlank { remote.authorUsername } },
            isDeleted = false
        )
    }

    fun formatShortDate(timestamp: Long, isEn: Boolean): String {
        if (timestamp <= 0L) return "-"
        val locale = if (isEn) Locale.ENGLISH else Locale("id", "ID")
        return SimpleDateFormat("dd MMM yyyy", locale).format(Date(timestamp))
    }

    fun formatDateTime(timestamp: Long, isEn: Boolean): String {
        if (timestamp <= 0L) return "-"
        val locale = if (isEn) Locale.ENGLISH else Locale("id", "ID")
        return SimpleDateFormat("dd MMM yyyy, HH:mm", locale).format(Date(timestamp))
    }

    fun buildShareText(category: KesepakatanCategory, schoolName: String, isEn: Boolean): String {
        val sb = StringBuilder()
        sb.append(if (isEn) "*JOINT AGREEMENT*" else "*KESEPAKATAN BERSAMA*").append("\n")
        if (schoolName.isNotBlank()) {
            sb.append("_").append(schoolName.trim()).append("_\n")
        }
        sb.append("*").append(category.name.trim()).append("*\n")
        if (category.description.isNotBlank()) {
            sb.append(category.description.trim()).append("\n")
        }
        sb.append("\n")
        category.clauses.forEachIndexed { idx, clause ->
            val header = buildString {
                append("*").append(clause.numberLabel.ifBlank { "Pasal ${idx + 1}" }).append("*")
                if (clause.title.isNotBlank()) {
                    append(" — ").append(clause.title.trim())
                }
            }
            sb.append(header).append("\n")
            sb.append(clause.content.trim()).append("\n")
            if (clause.hasBeenEdited) {
                val revLabel = if (isEn) {
                    "(Edited ${clause.editCount}x • Last: ${formatShortDate(clause.updatedAt, true)})"
                } else {
                    "(Diubah ${clause.editCount}x • Terakhir: ${formatShortDate(clause.updatedAt, false)})"
                }
                sb.append("_").append(revLabel).append("_\n")
            }
            sb.append("\n")
        }
        return sb.toString().trim()
    }
}
