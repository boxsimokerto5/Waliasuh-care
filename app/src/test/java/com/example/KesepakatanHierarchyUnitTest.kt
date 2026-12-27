package com.example

import com.example.data.model.KesepakatanBab
import com.example.data.model.KesepakatanBersamaHelper
import com.example.data.model.KesepakatanCategory
import com.example.data.model.KesepakatanClause
import com.example.data.model.KesepakatanClausePoint
import com.example.data.model.SharedJournalHelper
import com.example.data.model.SharedJournalNote
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class KesepakatanHierarchyUnitTest {

    @Test
    fun romanAndSuggestionHelpers_workCorrectly() {
        assertEquals("I", KesepakatanBersamaHelper.toRoman(1))
        assertEquals("III", KesepakatanBersamaHelper.toRoman(3))
        assertEquals("IV", KesepakatanBersamaHelper.toRoman(4))
        assertEquals("IX", KesepakatanBersamaHelper.toRoman(9))
        assertEquals("XIV", KesepakatanBersamaHelper.toRoman(14))

        assertEquals(3, KesepakatanBersamaHelper.parseBabNumber("BAB III"))
        assertEquals(4, KesepakatanBersamaHelper.parseBabNumber("BAB 4"))

        val babs = listOf(
            KesepakatanBab(id = "b1", numberLabel = "BAB I", title = "UMUM", sortOrder = 1),
            KesepakatanBab(id = "b2", numberLabel = "BAB II", title = "KEHADIRAN", sortOrder = 2)
        )
        assertEquals("BAB III", KesepakatanBersamaHelper.nextSuggestedBabLabel(babs, isEn = false))
        assertEquals("CHAPTER III", KesepakatanBersamaHelper.nextSuggestedBabLabel(babs, isEn = true))

        val clauses = listOf(
            KesepakatanClause(id = "c1", babId = "b2", numberLabel = "Pasal 8"),
            KesepakatanClause(id = "c2", babId = "b2", numberLabel = "Pasal 9")
        )
        assertEquals("Pasal 10", KesepakatanBersamaHelper.nextSuggestedClauseLabel(clauses, isEn = false))

        val points = listOf(
            KesepakatanClausePoint(id = "p1", numberLabel = "(1)", content = "Ayat satu"),
            KesepakatanClausePoint(id = "p2", numberLabel = "(2)", content = "Ayat dua")
        )
        assertEquals("(3)", KesepakatanBersamaHelper.nextSuggestedPointLabel(points))
    }

    @Test
    fun mirrorSerialization_roundTripsBabPasalAndPoints_withoutDuplicatingContent() {
        val bab3 = KesepakatanBab(
            id = "bab_3",
            numberLabel = "BAB III",
            title = "FLEKSIBILITAS KERJA",
            sortOrder = 3,
            createdAt = 1000L,
            updatedAt = 1000L
        )
        val pasal9 = KesepakatanClause(
            id = "p9",
            babId = bab3.id,
            numberLabel = "Pasal 9",
            title = "",
            content = "Fleksibilitas Kerja dilakukan untuk meningkatkan kinerja.",
            points = emptyList(),
            sortOrder = 9,
            createdAt = 1100L,
            updatedAt = 1100L
        )
        val pasal10 = KesepakatanClause(
            id = "p10",
            babId = bab3.id,
            numberLabel = "Pasal 10",
            title = "",
            content = "",
            points = listOf(
                KesepakatanClausePoint(
                    id = "pt1",
                    numberLabel = "(1)",
                    content = "Dilaksanakan dengan mempertimbangkan:\na. karakteristik tugas;\nb. keadaan khusus.",
                    sortOrder = 0
                ),
                KesepakatanClausePoint(
                    id = "pt2",
                    numberLabel = "(2)",
                    content = "Selain ketentuan ayat (1), mempertimbangkan predikat kinerja.",
                    sortOrder = 1
                )
            ),
            sortOrder = 10,
            createdAt = 1200L,
            updatedAt = 1200L
        )
        val category = KesepakatanCategory(
            id = 99L,
            schoolId = "SRT1-KDR",
            name = "Peraturan Kerja",
            babs = listOf(bab3),
            clauses = listOf(pasal9, pasal10),
            createdAt = 1000L,
            updatedAt = 1200L
        )

        val mirror = KesepakatanBersamaHelper.toMirrorNote(category, "admin")
        assertTrue(mirror.content.contains("BAB III"))
        // Fallback text for older app versions must include (1) and (2)
        assertTrue(mirror.content.contains("(1) Dilaksanakan"))
        assertTrue(mirror.content.contains("(2) Selain ketentuan"))

        val parsed = KesepakatanBersamaHelper.fromMirrorNote(mirror)
        assertNotNull(parsed)
        parsed!!
        assertEquals(1, parsed.babs.size)
        assertEquals("BAB III", parsed.babs.first().numberLabel)
        assertEquals(2, parsed.clauses.size)

        val parsedP9 = parsed.clauses.first { it.id == "p9" }
        assertTrue(parsedP9.points.isEmpty())
        assertEquals("Fleksibilitas Kerja dilakukan untuk meningkatkan kinerja.", parsedP9.content)

        val parsedP10 = parsed.clauses.first { it.id == "p10" }
        assertEquals("", parsedP10.content) // Must NOT duplicate composed points text into content!
        assertEquals(2, parsedP10.points.size)
        assertEquals("(1)", parsedP10.points[0].numberLabel)
        assertTrue(parsedP10.points[0].content.contains("a. karakteristik tugas;"))

        val share = KesepakatanBersamaHelper.buildShareText(parsed, "SR Kediri", isEn = false)
        assertTrue(share.contains("*BAB III*"))
        assertTrue(share.contains("*FLEKSIBILITAS KERJA*"))
        assertTrue(share.contains("*Pasal 10*"))
        assertTrue(share.contains("(2) Selain ketentuan"))
    }

    @Test
    fun legacySchemaV2Payload_loadsCleanlyWithoutBabsOrPoints() {
        val legacyJson = """
            {
              "schemaVersion": 2,
              "schoolId": "SRT1-KDR",
              "name": "Peminjaman HP",
              "description": "Aturan lama",
              "clauses": [
                {
                  "id": "old_1",
                  "numberLabel": "Pasal 1",
                  "title": "Jadwal",
                  "content": "HP dikumpulkan pukul 21.00",
                  "createdAt": 500,
                  "updatedAt": 500,
                  "revisions": []
                }
              ],
              "deletedClauseIds": []
            }
        """.trimIndent()
        val note = SharedJournalNote(
            id = 42L,
            schoolId = "SRT1-KDR",
            category = SharedJournalHelper.CATEGORY_KESEPAKATAN_MIRROR,
            title = "Peminjaman HP",
            content = legacyJson,
            createdAt = 500L,
            updatedAt = 500L
        )
        val parsed = KesepakatanBersamaHelper.fromMirrorNote(note)
        assertNotNull(parsed)
        assertEquals(0, parsed!!.babs.size)
        assertEquals(1, parsed.clauses.size)
        assertEquals("", parsed.clauses[0].babId)
        assertTrue(parsed.clauses[0].points.isEmpty())
    }

    @Test
    fun mergeCategories_mergesBabsAndPointsAndDetachesDeletedBabSafely() {
        val bab1 = KesepakatanBab(id = "bab_1", numberLabel = "BAB I", title = "UMUM", sortOrder = 1, updatedAt = 100L)
        val bab2 = KesepakatanBab(id = "bab_2", numberLabel = "BAB II", title = "BARU", sortOrder = 2, updatedAt = 200L)

        val local = KesepakatanCategory(
            id = 7L,
            name = "Tata Tertib",
            babs = listOf(bab2),
            deletedBabIds = listOf("bab_1"),
            clauses = listOf(
                KesepakatanClause(id = "c1", babId = "", numberLabel = "Pasal 1", content = "Umum", updatedAt = 300L)
            ),
            updatedAt = 300L
        )

        val remote = KesepakatanCategory(
            id = 7L,
            name = "Tata Tertib",
            babs = listOf(bab1),
            clauses = listOf(
                KesepakatanClause(id = "c1", babId = "bab_1", numberLabel = "Pasal 1", content = "Lama", updatedAt = 150L),
                KesepakatanClause(
                    id = "c2",
                    babId = "bab_1",
                    numberLabel = "Pasal 2",
                    points = listOf(KesepakatanClausePoint(id = "pt1", numberLabel = "(1)", content = "Isi ayat")),
                    updatedAt = 250L
                )
            ),
            updatedAt = 250L
        )

        val merged = KesepakatanBersamaHelper.mergeCategories(local, remote)
        // bab_1 deleted via tombstone, bab_2 preserved
        assertEquals(listOf("bab_2"), merged.babs.map { it.id })
        // c2 MUST NOT be lost when bab_1 was deleted; it safely detaches to babId=""
        assertEquals(2, merged.clauses.size)
        val mergedC2 = merged.clauses.first { it.id == "c2" }
        assertEquals("", mergedC2.babId)
        assertEquals(1, mergedC2.points.size)
    }

    @Test
    fun applyClauseEdit_archivesPreviousPointsAndBabLabel() {
        val original = KesepakatanClause(
            id = "c10",
            babId = "b3",
            numberLabel = "Pasal 10",
            points = listOf(KesepakatanClausePoint(id = "p1", numberLabel = "(1)", content = "Versi awal")),
            createdAt = 100L,
            updatedAt = 100L
        )
        val edited = KesepakatanBersamaHelper.applyClauseEdit(
            existing = original,
            newNumberLabel = "Pasal 10",
            newTitle = "Fleksibilitas",
            newContent = "",
            editorName = "Admin A",
            now = 500L,
            newBabId = "b3",
            newPoints = listOf(
                KesepakatanClausePoint(id = "p1", numberLabel = "(1)", content = "Versi revisi"),
                KesepakatanClausePoint(id = "p2", numberLabel = "(2)", content = "Ayat tambahan")
            ),
            babLabelById = mapOf("b3" to "BAB III — FLEKSIBILITAS KERJA")
        )
        assertEquals(1, edited.revisions.size)
        assertEquals("BAB III — FLEKSIBILITAS KERJA", edited.revisions[0].previousBabLabel)
        assertEquals("(1) Versi awal", edited.revisions[0].previousContent)
        assertEquals(1, edited.revisions[0].previousPoints.size)
        assertEquals(2, edited.points.size)
    }
}
