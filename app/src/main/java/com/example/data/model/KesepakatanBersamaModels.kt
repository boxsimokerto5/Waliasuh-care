package com.example.data.model

import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

/**
 * Satu poin/ayat di dalam Pasal, misalnya:
 * (1) Fleksibilitas Kerja sebagaimana dimaksud dalam Pasal 9 dilaksanakan dengan mempertimbangkan:
 *     a. karakteristik tugas Pegawai ASN; dan/atau
 *     b. keadaan khusus Pegawai ASN.
 */
data class KesepakatanClausePoint(
    val id: String = UUID.randomUUID().toString().take(12),
    val numberLabel: String = "(1)",
    val content: String = "",
    val sortOrder: Int = 0
)

/**
 * Satu BAB di dalam kategori Kesepakatan Bersama (misal: "BAB III" — "FLEKSIBILITAS KERJA").
 * Bersifat opsional: pasal lama atau kategori sederhana boleh tetap tanpa BAB (babId = "").
 */
data class KesepakatanBab(
    val id: String = UUID.randomUUID().toString().take(12),
    val numberLabel: String = "BAB I",
    val title: String = "",
    val sortOrder: Int = 0,
    val createdAt: Long = System.currentTimeMillis(),
    val createdByName: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
    val updatedByName: String = ""
) {
    val displayHeader: String
        get() = buildString {
            append(numberLabel.trim().ifBlank { "BAB" })
            if (title.isNotBlank()) {
                append(" — ").append(title.trim())
            }
        }
}

/**
 * Kelompok tampilan hasil pengelompokan pasal berdasarkan BAB.
 * Jika [bab] == null berarti kelompok pasal umum / belum dimasukkan ke BAB.
 */
data class KesepakatanBabGroup(
    val bab: KesepakatanBab?,
    val clauses: List<KesepakatanClause>
)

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
    val changedByName: String = "",
    val previousBabLabel: String = "",
    val previousPoints: List<KesepakatanClausePoint> = emptyList()
)

/**
 * Satu pasal di dalam kategori Kesepakatan Bersama, lengkap dengan tautan BAB opsional,
 * daftar poin/ayat (1), (2), (3)..., serta seluruh riwayat revisinya.
 *
 * Mode isi yang didukung:
 * - Pasal tanpa ayat (mis. Pasal 9): `content` berisi paragraf langsung, `points` kosong.
 * - Pasal ber-ayat (mis. Pasal 10): `content` opsional sebagai pengantar, `points` berisi (1), (2), (3)...
 */
data class KesepakatanClause(
    val id: String = UUID.randomUUID().toString().take(12),
    val babId: String = "",
    val numberLabel: String = "Pasal 1",
    val title: String = "",
    val content: String = "",
    val points: List<KesepakatanClausePoint> = emptyList(),
    val sortOrder: Int = 0,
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

    val hasPoints: Boolean
        get() = points.isNotEmpty()

    /**
     * Teks gabungan lengkap (isi langsung / pengantar + seluruh poin ayat) untuk pencarian,
     * salin/bagikan, atau fallback kompatibilitas versi aplikasi lama.
     */
    val effectivePlainText: String
        get() = KesepakatanBersamaHelper.buildClausePlainText(content, points)
}

/**
 * Satu kategori Kesepakatan Bersama (misal: Peraturan Disiplin, Peminjaman HP, Jam Malam)
 * yang memuat jenjang opsional: BAB -> Pasal -> Poin/Ayat (1), (2), (3)...
 * Tersinkron per sekolah lewat mirror SharedJournalNote (tanpa perlu migrasi tabel server baru).
 */
data class KesepakatanCategory(
    val id: Long = 0L,
    val schoolId: String = "SRT1-KDR",
    val name: String = "",
    val description: String = "",
    val sortOrder: Int = 0,
    val babs: List<KesepakatanBab> = emptyList(),
    val deletedBabIds: List<String> = emptyList(),
    val clauses: List<KesepakatanClause> = emptyList(),
    val deletedClauseIds: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val createdByName: String = "",
    val updatedAt: Long = System.currentTimeMillis(),
    val updatedByName: String = ""
) {
    val totalRevisionsCount: Int
        get() = clauses.sumOf { it.editCount }

    val totalPointsCount: Int
        get() = clauses.sumOf { it.points.size }

    val babsCount: Int
        get() = babs.size
}

object KesepakatanBersamaHelper {

    const val SCHEMA_VERSION = 3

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

    fun toRoman(value: Int): String {
        if (value <= 0) return value.toString()
        val pairs = listOf(
            1000 to "M", 900 to "CM", 500 to "D", 400 to "CD",
            100 to "C", 90 to "XC", 50 to "L", 40 to "XL",
            10 to "X", 9 to "IX", 5 to "V", 4 to "IV", 1 to "I"
        )
        var remaining = value
        val sb = StringBuilder()
        for ((num, sym) in pairs) {
            while (remaining >= num) {
                sb.append(sym)
                remaining -= num
            }
        }
        return sb.toString()
    }

    private fun fromRoman(raw: String): Int? {
        val clean = raw.trim().uppercase(Locale.US)
        if (clean.isEmpty() || !clean.all { it in "IVXLCDM" }) return null
        val values = mapOf(
            'I' to 1, 'V' to 5, 'X' to 10,
            'L' to 50, 'C' to 100, 'D' to 500, 'M' to 1000
        )
        var total = 0
        var prev = 0
        for (i in clean.length - 1 downTo 0) {
            val v = values[clean[i]] ?: return null
            if (v < prev) total -= v else {
                total += v
                prev = v
            }
        }
        return total.takeIf { it > 0 }
    }

    fun parseBabNumber(label: String): Int? {
        val trimmed = label.trim()
        if (trimmed.isBlank()) return null
        Regex("\\d+").find(trimmed)?.value?.toIntOrNull()?.let { return it }
        val tokens = trimmed.split(Regex("\\s+"))
        for (tok in tokens.asReversed()) {
            fromRoman(tok)?.let { return it }
        }
        return null
    }

    fun parseClauseNumber(label: String): Int? {
        return Regex("\\d+").find(label.trim())?.value?.toIntOrNull()
    }

    fun normalizePoints(points: List<KesepakatanClausePoint>): List<KesepakatanClausePoint> {
        return points
            .map { it.copy(numberLabel = it.numberLabel.trim(), content = it.content.trim()) }
            .filter { it.content.isNotBlank() }
            .mapIndexed { idx, pt ->
                pt.copy(
                    id = pt.id.trim().ifBlank { "pt_${idx}_${UUID.randomUUID().toString().take(6)}" },
                    numberLabel = pt.numberLabel.ifBlank { "(${idx + 1})" },
                    sortOrder = idx
                )
            }
    }

    fun buildPointsPlainText(points: List<KesepakatanClausePoint>): String {
        return points
            .filter { it.content.isNotBlank() }
            .joinToString("\n") { pt ->
                val label = pt.numberLabel.trim()
                if (label.isNotBlank()) "$label ${pt.content.trim()}" else pt.content.trim()
            }
    }

    fun buildClausePlainText(content: String, points: List<KesepakatanClausePoint>): String {
        val cleanContent = content.trim()
        val pointsText = buildPointsPlainText(points)
        return when {
            cleanContent.isNotBlank() && pointsText.isNotBlank() -> "$cleanContent\n$pointsText"
            pointsText.isNotBlank() -> pointsText
            else -> cleanContent
        }
    }

    fun sortBabs(babs: List<KesepakatanBab>): List<KesepakatanBab> {
        return babs.sortedWith(
            compareBy<KesepakatanBab>(
                { it.sortOrder },
                { parseBabNumber(it.numberLabel) ?: Int.MAX_VALUE },
                { it.createdAt }
            )
        )
    }

    fun sortClauses(clauses: List<KesepakatanClause>): List<KesepakatanClause> {
        return clauses.sortedWith(
            compareBy<KesepakatanClause>(
                { parseClauseNumber(it.numberLabel) ?: Int.MAX_VALUE },
                { it.sortOrder },
                { it.createdAt }
            )
        )
    }

    /**
     * Mengelompokkan pasal ke dalam BAB masing-masing secara terurut.
     * - Jika kategori belum punya BAB sama sekali, mengembalikan 1 group dengan `bab = null`
     *   berisi seluruh pasal terurut (tampilan bersih seperti sebelumnya).
     * - Jika kategori punya BAB, setiap BAB muncul berurutan meskipun belum ada pasalnya,
     *   dan pasal lama yang belum punya `babId` dikelompokkan dalam 1 group `bab = null` di atas.
     */
    fun groupClausesByBab(
        babs: List<KesepakatanBab>,
        clauses: List<KesepakatanClause>
    ): List<KesepakatanBabGroup> {
        val orderedBabs = sortBabs(babs)
        val validBabIds = orderedBabs.map { it.id }.toSet()
        if (orderedBabs.isEmpty()) {
            return if (clauses.isEmpty()) emptyList()
            else listOf(KesepakatanBabGroup(bab = null, clauses = sortClauses(clauses)))
        }
        val ungrouped = sortClauses(clauses.filter { it.babId.isBlank() || it.babId !in validBabIds })
        return buildList {
            if (ungrouped.isNotEmpty()) {
                add(KesepakatanBabGroup(bab = null, clauses = ungrouped))
            }
            orderedBabs.forEach { bab ->
                val babClauses = sortClauses(clauses.filter { it.babId == bab.id })
                add(KesepakatanBabGroup(bab = bab, clauses = babClauses))
            }
        }
    }

    fun groupClausesByBab(category: KesepakatanCategory): List<KesepakatanBabGroup> =
        groupClausesByBab(category.babs, category.clauses)

    fun nextSuggestedBabLabel(existingBabs: List<KesepakatanBab>, isEn: Boolean): String {
        val prefix = if (isEn) "CHAPTER" else "BAB"
        val maxNum = existingBabs.mapNotNull { parseBabNumber(it.numberLabel) }.maxOrNull() ?: existingBabs.size
        return "$prefix ${toRoman(maxNum + 1)}"
    }

    fun nextSuggestedClauseLabel(existingClauses: List<KesepakatanClause>, isEn: Boolean): String {
        val prefix = if (isEn) "Article" else "Pasal"
        val maxNum = existingClauses.mapNotNull { parseClauseNumber(it.numberLabel) }.maxOrNull() ?: existingClauses.size
        return "$prefix ${maxNum + 1}"
    }

    fun nextSuggestedPointLabel(existingPoints: List<KesepakatanClausePoint>): String {
        val maxNum = existingPoints.mapNotNull { pt ->
            Regex("\\d+").find(pt.numberLabel)?.value?.toIntOrNull()
        }.maxOrNull() ?: existingPoints.size
        return "(${maxNum + 1})"
    }

    private fun pointsSignature(points: List<KesepakatanClausePoint>): String {
        return points.joinToString("\u001E") { "${it.numberLabel.trim()}\u001F${it.content.trim()}" }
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
        now: Long = System.currentTimeMillis(),
        newBabId: String = existing.babId,
        newPoints: List<KesepakatanClausePoint> = existing.points,
        babLabelById: Map<String, String> = emptyMap()
    ): KesepakatanClause {
        val cleanBabId = newBabId.trim()
        val cleanNumber = newNumberLabel.trim().ifBlank { existing.numberLabel }
        val cleanTitle = newTitle.trim()
        val cleanContent = newContent.trim()
        val cleanPoints = normalizePoints(newPoints)
        val cleanEditor = editorName.trim().ifBlank { "Admin Sekolah" }

        val existingCleanPoints = normalizePoints(existing.points)
        val isMeaningfulChange =
            cleanBabId != existing.babId.trim() ||
                cleanNumber != existing.numberLabel.trim() ||
                cleanTitle != existing.title.trim() ||
                cleanContent != existing.content.trim() ||
                pointsSignature(cleanPoints) != pointsSignature(existingCleanPoints)

        if (!isMeaningfulChange) {
            return existing
        }

        val previousPlainContent = buildClausePlainText(existing.content, existingCleanPoints)
        val snapshot = KesepakatanClauseRevision(
            revisionNumber = existing.revisions.size + 1,
            previousNumberLabel = existing.numberLabel.trim(),
            previousTitle = existing.title.trim(),
            previousContent = previousPlainContent,
            changedAt = now,
            changedByName = cleanEditor,
            previousBabLabel = babLabelById[existing.babId].orEmpty(),
            previousPoints = existingCleanPoints
        )

        return existing.copy(
            babId = cleanBabId,
            numberLabel = cleanNumber,
            title = cleanTitle,
            content = cleanContent,
            points = cleanPoints,
            updatedAt = maxOf(now, existing.updatedAt + 1L),
            updatedByName = cleanEditor,
            revisions = existing.revisions + snapshot
        )
    }

    private fun serializePoints(points: List<KesepakatanClausePoint>): JSONArray {
        val arr = JSONArray()
        points.forEachIndexed { idx, pt ->
            arr.put(
                JSONObject()
                    .put("id", pt.id)
                    .put("n", pt.numberLabel)
                    .put("c", pt.content)
                    .put("s", idx)
            )
        }
        return arr
    }

    private fun parsePoints(arr: JSONArray?): List<KesepakatanClausePoint> {
        if (arr == null || arr.length() == 0) return emptyList()
        return buildList {
            for (i in 0 until arr.length()) {
                val obj = arr.optJSONObject(i) ?: continue
                val content = obj.optString("c", obj.optString("content", "")).trim()
                if (content.isBlank()) continue
                val label = obj.optString("n", obj.optString("numberLabel", "(${i + 1})")).trim()
                    .ifBlank { "(${i + 1})" }
                add(
                    KesepakatanClausePoint(
                        id = obj.optString("id", "").ifBlank { "pt_${i}_${label.hashCode()}" },
                        numberLabel = label,
                        content = content,
                        sortOrder = obj.optInt("s", obj.optInt("sortOrder", i))
                    )
                )
            }
        }.sortedBy { it.sortOrder }
    }

    fun serializeCategoryPayload(category: KesepakatanCategory): String {
        val babsArr = JSONArray()
        sortBabs(category.babs).forEachIndexed { idx, bab ->
            babsArr.put(
                JSONObject()
                    .put("id", bab.id)
                    .put("numberLabel", bab.numberLabel)
                    .put("title", bab.title)
                    .put("sortOrder", if (bab.sortOrder > 0) bab.sortOrder else idx + 1)
                    .put("createdAt", bab.createdAt)
                    .put("createdByName", bab.createdByName)
                    .put("updatedAt", bab.updatedAt)
                    .put("updatedByName", bab.updatedByName)
            )
        }

        val deletedBabsArr = JSONArray()
        category.deletedBabIds.map { it.trim() }.filter { it.isNotBlank() }.distinct().forEach {
            deletedBabsArr.put(it)
        }

        val clausesArr = JSONArray()
        category.clauses.forEach { clause ->
            val revArr = JSONArray()
            clause.revisions.forEach { rev ->
                val revObj = JSONObject()
                    .put("revisionNumber", rev.revisionNumber)
                    .put("previousNumberLabel", rev.previousNumberLabel)
                    .put("previousTitle", rev.previousTitle)
                    .put("previousContent", rev.previousContent)
                    .put("changedAt", rev.changedAt)
                    .put("changedByName", rev.changedByName)
                if (rev.previousBabLabel.isNotBlank()) {
                    revObj.put("previousBabLabel", rev.previousBabLabel)
                }
                if (rev.previousPoints.isNotEmpty()) {
                    revObj.put("previousPoints", serializePoints(rev.previousPoints))
                }
                revArr.put(revObj)
            }

            val cleanPoints = normalizePoints(clause.points)
            val contentIsComposed = clause.content.isBlank() && cleanPoints.isNotEmpty()
            val serializedContent = if (contentIsComposed) {
                buildPointsPlainText(cleanPoints)
            } else {
                clause.content
            }

            val clauseObj = JSONObject()
                .put("id", clause.id)
                .put("numberLabel", clause.numberLabel)
                .put("title", clause.title)
                .put("content", serializedContent)
                .put("createdAt", clause.createdAt)
                .put("createdByName", clause.createdByName)
                .put("updatedAt", clause.updatedAt)
                .put("updatedByName", clause.updatedByName)
                .put("revisions", revArr)

            if (clause.babId.isNotBlank()) {
                clauseObj.put("babId", clause.babId)
            }
            if (clause.sortOrder > 0) {
                clauseObj.put("sortOrder", clause.sortOrder)
            }
            if (cleanPoints.isNotEmpty()) {
                clauseObj.put("points", serializePoints(cleanPoints))
                if (contentIsComposed) {
                    clauseObj.put("contentIsComposed", true)
                }
            }
            clausesArr.put(clauseObj)
        }

        val deletedArr = JSONArray()
        category.deletedClauseIds.map { it.trim() }.filter { it.isNotBlank() }.distinct().forEach {
            deletedArr.put(it)
        }

        val root = JSONObject()
            .put("schemaVersion", SCHEMA_VERSION)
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

        if (babsArr.length() > 0) {
            root.put("babs", babsArr)
        }
        if (deletedBabsArr.length() > 0) {
            root.put("deletedBabIds", deletedBabsArr)
        }
        return root.toString()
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

            val deletedBabArr = obj.optJSONArray("deletedBabIds") ?: JSONArray()
            val deletedBabIds = buildList {
                for (d in 0 until deletedBabArr.length()) {
                    val did = deletedBabArr.optString(d, "").trim()
                    if (did.isNotBlank()) add(did)
                }
            }.distinct()
            val deletedBabSet = deletedBabIds.toSet()

            val babsArr = obj.optJSONArray("babs") ?: JSONArray()
            val babs = buildList {
                for (i in 0 until babsArr.length()) {
                    val bObj = babsArr.optJSONObject(i) ?: continue
                    val id = bObj.optString("id", "").trim().ifBlank { "bab_${note.id}_$i" }
                    if (id in deletedBabSet) continue
                    add(
                        KesepakatanBab(
                            id = id,
                            numberLabel = bObj.optString("numberLabel", "BAB ${toRoman(i + 1)}").trim()
                                .ifBlank { "BAB ${toRoman(i + 1)}" },
                            title = bObj.optString("title", "").trim(),
                            sortOrder = bObj.optInt("sortOrder", i + 1),
                            createdAt = bObj.optLong("createdAt", note.createdAt),
                            createdByName = bObj.optString("createdByName", note.authorName),
                            updatedAt = bObj.optLong("updatedAt", note.updatedAt),
                            updatedByName = bObj.optString("updatedByName", note.authorName)
                        )
                    )
                }
            }
            val validBabIds = babs.map { it.id }.toSet()

            val clausesArr = obj.optJSONArray("clauses") ?: JSONArray()
            val clauses = buildList {
                for (i in 0 until clausesArr.length()) {
                    val cObj = clausesArr.optJSONObject(i) ?: continue
                    val points = parsePoints(cObj.optJSONArray("points"))
                    val contentIsComposed = cObj.optBoolean("contentIsComposed", false) && points.isNotEmpty()
                    val rawContent = if (contentIsComposed) "" else cObj.optString("content", "")

                    val revArr = cObj.optJSONArray("revisions") ?: JSONArray()
                    val revisions = buildList {
                        for (r in 0 until revArr.length()) {
                            val rObj = revArr.optJSONObject(r) ?: continue
                            val prevPoints = parsePoints(rObj.optJSONArray("previousPoints"))
                            val prevContent = rObj.optString("previousContent", "")
                            if (prevContent.isBlank() && rObj.optString("previousTitle", "").isBlank() && prevPoints.isEmpty()) {
                                continue
                            }
                            add(
                                KesepakatanClauseRevision(
                                    revisionNumber = rObj.optInt("revisionNumber", r + 1),
                                    previousNumberLabel = rObj.optString("previousNumberLabel", "Pasal ${i + 1}"),
                                    previousTitle = rObj.optString("previousTitle", ""),
                                    previousContent = prevContent,
                                    changedAt = rObj.optLong("changedAt", note.updatedAt),
                                    changedByName = rObj.optString("changedByName", ""),
                                    previousBabLabel = rObj.optString("previousBabLabel", ""),
                                    previousPoints = prevPoints
                                )
                            )
                        }
                    }

                    val rawBabId = cObj.optString("babId", "").trim()
                    val safeBabId = if (rawBabId.isNotBlank() && rawBabId in validBabIds) rawBabId else ""

                    add(
                        KesepakatanClause(
                            id = cObj.optString("id", "").ifBlank { "clause_${note.id}_$i" },
                            babId = safeBabId,
                            numberLabel = cObj.optString("numberLabel", "Pasal ${i + 1}").ifBlank { "Pasal ${i + 1}" },
                            title = cObj.optString("title", ""),
                            content = rawContent,
                            points = points,
                            sortOrder = cObj.optInt("sortOrder", i + 1),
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
                babs = sortBabs(babs),
                deletedBabIds = deletedBabIds,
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
     * Menggabungkan dua versi kategori Kesepakatan Bersama pada level:
     * BAB -> PASAL -> POIN/AYAT & RIWAYAT REVISI.
     * Menjamin penambahan/edit berbeda di dua perangkat tidak saling menimpa,
     * sambil menghormati penghapusan (tombstone `deletedBabIds` & `deletedClauseIds`).
     * Jika sebuah BAB dihapus, pasal di dalamnya otomatis tetap aman di "Tanpa BAB".
     */
    fun mergeCategories(
        local: KesepakatanCategory,
        remote: KesepakatanCategory
    ): KesepakatanCategory {
        // 1. Merge BAB & tombstone BAB
        val mergedDeletedBabIds = (local.deletedBabIds + remote.deletedBabIds)
            .map { it.trim() }
            .filter { it.isNotBlank() }
            .distinct()
        val deletedBabSet = mergedDeletedBabIds.toSet()

        val localBabsById = local.babs.associateBy { it.id }
        val remoteBabsById = remote.babs.associateBy { it.id }
        val allBabIds = (local.babs.map { it.id } + remote.babs.map { it.id }).distinct()

        val mergedBabs = sortBabs(
            buildList {
                for (bid in allBabIds) {
                    if (bid in deletedBabSet) continue
                    val loc = localBabsById[bid]
                    val rem = remoteBabsById[bid]
                    when {
                        loc != null && rem == null -> add(loc)
                        rem != null && loc == null -> add(rem)
                        loc != null && rem != null -> {
                            val winner = if (rem.updatedAt > loc.updatedAt) rem else loc
                            add(
                                winner.copy(
                                    createdAt = minOf(loc.createdAt, rem.createdAt),
                                    createdByName = loc.createdByName.ifBlank { rem.createdByName }
                                )
                            )
                        }
                    }
                }
            }
        )
        val validBabIds = mergedBabs.map { it.id }.toSet()

        // 2. Merge Pasal, Poin/Ayat & tombstone Pasal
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
                val resolved = when {
                    loc != null && rem == null -> loc
                    rem != null && loc == null -> rem
                    loc != null && rem != null -> {
                        val winner = if (rem.updatedAt > loc.updatedAt) rem else loc
                        val mergedRevisions = (loc.revisions + rem.revisions)
                            .distinctBy {
                                "${it.changedAt}|${it.previousBabLabel.trim()}|${it.previousNumberLabel.trim()}|${it.previousTitle.trim()}|${it.previousContent.trim()}|${pointsSignature(it.previousPoints)}"
                            }
                            .sortedBy { it.changedAt }
                            .mapIndexed { idx, rev -> rev.copy(revisionNumber = idx + 1) }
                        winner.copy(
                            createdAt = minOf(loc.createdAt, rem.createdAt),
                            createdByName = loc.createdByName.ifBlank { rem.createdByName },
                            revisions = mergedRevisions
                        )
                    }
                    else -> null
                } ?: continue
                // Jika BAB yang dirujuk sudah dihapus di perangkat lain, jangan hilangkan pasalnya
                val safeBabId = if (resolved.babId.isNotBlank() && resolved.babId in validBabIds) resolved.babId else ""
                add(resolved.copy(babId = safeBabId))
            }
        }.sortedWith(compareBy({ parseClauseNumber(it.numberLabel) ?: Int.MAX_VALUE }, { it.sortOrder }, { it.createdAt }))

        val metaWinner = if (remote.updatedAt > local.updatedAt) remote else local
        return metaWinner.copy(
            id = if (local.id > 0L) local.id else remote.id,
            schoolId = metaWinner.schoolId.ifBlank { local.schoolId.ifBlank { remote.schoolId } },
            babs = mergedBabs,
            deletedBabIds = mergedDeletedBabIds,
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

        val groups = groupClausesByBab(category)
        val hasBabs = category.babs.isNotEmpty()
        var clauseCounter = 0

        groups.forEach { group ->
            if (hasBabs) {
                val bab = group.bab
                if (bab != null) {
                    sb.append("*").append(bab.numberLabel.trim().uppercase(Locale.getDefault())).append("*\n")
                    if (bab.title.isNotBlank()) {
                        sb.append("*").append(bab.title.trim().uppercase(Locale.getDefault())).append("*\n")
                    }
                    sb.append("\n")
                } else if (group.clauses.isNotEmpty()) {
                    sb.append("*").append(if (isEn) "GENERAL PROVISIONS" else "KETENTUAN UMUM").append("*\n\n")
                }
            }

            group.clauses.forEach { clause ->
                clauseCounter++
                val header = buildString {
                    append("*").append(clause.numberLabel.ifBlank { if (isEn) "Article $clauseCounter" else "Pasal $clauseCounter" }).append("*")
                    if (clause.title.isNotBlank()) {
                        append(" — ").append(clause.title.trim())
                    }
                }
                sb.append(header).append("\n")
                val body = clause.effectivePlainText
                if (body.isNotBlank()) {
                    sb.append(body).append("\n")
                }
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
        }
        return sb.toString().trim()
    }
}
