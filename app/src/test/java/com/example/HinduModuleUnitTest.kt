package com.example

import com.example.data.model.ChildStudent
import com.example.data.model.HinduScriptureCatalog
import com.example.data.model.HinduWorshipHelper
import com.example.data.model.HinduWorshipLocalSave
import com.example.data.model.HinduWorshipRecord
import com.example.data.model.ParentAccessLink
import com.example.data.model.SholatRecord
import com.example.data.model.StudentReligionHelper
import com.example.data.remote.pocketbase.PbHinduWorshipRecordDto
import com.example.util.ParentNotifCategory
import com.example.util.ParentNotificationCenter
import com.example.util.ParentStudentSnapshot
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class HinduModuleUnitTest {

    @Test
    fun `religion helper identifies Hindu students and guards Muslim worship`() {
        val hinduStudent = ChildStudent(
            id = 101L,
            name = "I Putu Arjuna",
            nis = "31900101",
            gender = "L",
            age = 13,
            dormitory = "Asrama Arjuna",
            classGrade = "8A",
            allergies = "-",
            bloodType = "O",
            emergencyContact = "08123456789",
            specialNotes = "",
            religion = StudentReligionHelper.RELIGION_HINDU
        )
        val muslimStudent = hinduStudent.copy(id = 102L, name = "Ahmad", religion = StudentReligionHelper.RELIGION_ISLAM)
        val hinduLink = ParentAccessLink(
            id = 1L,
            studentId = 101L,
            studentName = "I Putu Arjuna",
            parentName = "Wayan",
            parentPhone = "0812",
            username = "parent_putu",
            password = "abc",
            studentReligion = "hindu"
        )

        assertTrue(StudentReligionHelper.isHindu(hinduStudent))
        assertTrue(StudentReligionHelper.isNonMuslimWorship(hinduStudent))
        assertFalse(StudentReligionHelper.isChristian(hinduStudent))

        assertTrue(StudentReligionHelper.isHindu(null, hinduLink))
        assertEquals(StudentReligionHelper.RELIGION_HINDU, StudentReligionHelper.normalize("  Hindu Dharma  "))

        assertFalse(StudentReligionHelper.isHindu(muslimStudent))
        assertFalse(StudentReligionHelper.isNonMuslimWorship(muslimStudent))
    }

    @Test
    fun `hindu scripture catalog provides complete 18 gita chapters, tri sandhya 6 verses, panca sembah 5 steps, and sarasamuccaya`() {
        assertEquals(18, HinduScriptureCatalog.BHAGAVAD_GITA_CHAPTERS.size)
        assertEquals((1..18).toList(), HinduScriptureCatalog.BHAGAVAD_GITA_CHAPTERS.map { it.chapter })
        assertTrue(HinduScriptureCatalog.BHAGAVAD_GITA_CHAPTERS.all {
            it.slokas.isNotEmpty() && it.summaryId.isNotBlank() && it.summaryEn.isNotBlank()
        })

        assertTrue(HinduScriptureCatalog.SARASAMUCCAYA_SLOKAS.size >= 6)
        assertTrue(HinduScriptureCatalog.SACRED_DAYS_AND_VALUES.size >= 5)

        val triSandhya = HinduScriptureCatalog.PUJA_PRAYERS.firstOrNull { it.id == "tri_sandhya" }
        val pancaSembah = HinduScriptureCatalog.PUJA_PRAYERS.firstOrNull { it.id == "panca_sembah" }
        assertEquals(6, triSandhya?.mantras?.size)
        assertEquals(5, pancaSembah?.mantras?.size)
    }

    @Test
    fun `hindu worship helper encodes up to 2 photos, enforces 90 day proof expiry, and formats whatsapp summary`() {
        val now = 1_760_000_000_000L
        val expiresAt = HinduWorshipHelper.computeExpiresAt(now)
        assertEquals(90L, HinduWorshipHelper.RETENTION_DAYS)
        assertEquals(now + 90L * 86_400_000L, expiresAt)

        val encoded = HinduWorshipHelper.encodePhotoValues(listOf("https://a.jpg", "https://b.jpg", "https://c.jpg"))
        assertEquals(listOf("https://a.jpg", "https://b.jpg"), HinduWorshipHelper.decodePhotoValues(encoded))

        val rec = HinduWorshipRecord(
            id = 501L,
            studentId = 101L,
            studentName = "I Putu Arjuna",
            activityType = HinduWorshipRecord.TYPE_TRI_SANDHYA_PAGI,
            activityDate = now,
            title = "Tri Sandhya Bersama di Padmasana",
            photoUrl = encoded,
            proofUploadedAt = now,
            proofExpiresAt = expiresAt,
            proofStatus = HinduWorshipRecord.PROOF_STATUS_ACTIVE
        )

        assertTrue(HinduWorshipHelper.isTriSandhya(rec.activityType))
        assertTrue(HinduWorshipHelper.isProofActive(rec, now + 1000L))
        assertFalse(HinduWorshipHelper.isProofExpired(rec, now + 1000L))
        assertEquals(90L, HinduWorshipHelper.remainingDays(rec, now))
        assertTrue(HinduWorshipHelper.isProofExpired(rec, expiresAt + 1L))

        val partialSave = HinduWorshipLocalSave(recordId = 501L, localGalleryUri = "content://media/1")
        assertFalse(HinduWorshipHelper.hasSavedAllPhotosLocally(rec, partialSave))
        val fullSave = HinduWorshipLocalSave(recordId = 501L, localGalleryUri = "content://media/1\ncontent://media/2")
        assertTrue(HinduWorshipHelper.hasSavedAllPhotosLocally(rec, fullSave))

        val summary = HinduWorshipHelper.buildDailyWhatsappSummary(
            records = listOf(rec),
            students = listOf(ChildStudent(id = 101L, name = "I Putu Arjuna", nis = "31900101", gender = "L", age = 13, dormitory = "Asrama", classGrade = "8A", allergies = "-", bloodType = "O", emergencyContact = "0812", specialNotes = "", religion = "HINDU")),
            filterTitle = "Tri Sandhya Pagi",
            waliName = "Bpk. Made",
            isEn = false
        )
        assertTrue(summary.contains("LAPORAN KEGIATAN HARIAN AGAMA HINDU"))
        assertTrue(summary.contains("I Putu Arjuna"))
        assertTrue(summary.contains("[📷 2]"))
    }

    @Test
    fun `pb hindu worship dto round trip preserves activity metadata and proof URLs`() {
        val now = System.currentTimeMillis()
        val original = HinduWorshipRecord(
            id = 88L,
            schoolId = "SRT1-KDR",
            studentId = 101L,
            studentName = "Ni Luh Ayu",
            studentNik = "5102011234560001",
            studentNis = "31900101",
            studentClass = "7B",
            studentDorm = "Putri",
            activityType = HinduWorshipRecord.TYPE_SEMBAHYANG_PURA,
            activityDate = now,
            dateKey = "2025-10-09",
            title = "Purnama Kapat",
            notes = "Membawa canang sari dan Panca Sembah",
            waliUsername = "wali_made",
            waliName = "Ibu Made",
            photoUrl = "https://cdn.example/1.jpg\nhttps://cdn.example/2.jpg",
            photoFallbackUrl = "https://pb.example/1.jpg\nhttps://pb.example/2.jpg",
            pbRecordId = "hindurecord0088",
            pbCollectionId = "hindu_worship_records",
            pbFilename = "1.jpg\n2.jpg",
            proofUploadedAt = now,
            proofExpiresAt = now + 90L * 86_400_000L,
            proofStatus = HinduWorshipRecord.PROOF_STATUS_ACTIVE
        )

        val dto = PbHinduWorshipRecordDto.fromDomain(original)
        val restored = dto.toDomainModel()

        assertEquals(original.id, restored.id)
        assertEquals(HinduWorshipRecord.TYPE_SEMBAHYANG_PURA, restored.activityType)
        assertEquals("Purnama Kapat", restored.title)
        assertEquals(2, HinduWorshipHelper.decodePhotoValues(restored.photoUrl).size)
        assertEquals(HinduWorshipRecord.PROOF_STATUS_ACTIVE, restored.proofStatus)
    }

    @Test
    fun `parent notification center emits HINDU notifications and suppresses SHOLAT for Hindu students`() {
        val now = 1_760_000_000_000L
        val hinduStudent = ChildStudent(
            id = 201L,
            name = "Kadek Mahendra",
            nis = "31900201",
            gender = "L",
            age = 14,
            dormitory = "Asrama",
            classGrade = "9A",
            allergies = "-",
            bloodType = "A",
            emergencyContact = "0812",
            specialNotes = "",
            religion = StudentReligionHelper.RELIGION_HINDU
        )
        val hinduRecord = HinduWorshipRecord(
            id = 901L,
            studentId = 201L,
            studentName = "Kadek Mahendra",
            activityType = HinduWorshipRecord.TYPE_SLOKA_DHARMA,
            activityDate = now,
            title = "Hafalan Bhagavad Gita 2.47",
            waliName = "Pak Ketut",
            createdAt = now,
            updatedAt = now
        )
        val straySholat = SholatRecord(
            id = 902L,
            studentId = 201L,
            studentName = "Kadek Mahendra",
            dateKey = "2025-10-09",
            dateMillis = now,
            waktu = "SUBUH",
            status = "JAMAAH",
            updatedAt = now
        )

        val snapshot = ParentStudentSnapshot(
            schoolId = "SRT1-KDR",
            schoolShortName = "SRT1",
            studentId = 201L,
            studentName = "Kadek Mahendra",
            student = hinduStudent,
            link = ParentAccessLink(
                id = 10L,
                studentId = 201L,
                studentName = "Kadek Mahendra",
                parentName = "Ibu Nyoman",
                parentPhone = "0812",
                username = "parent_kadek",
                password = "pw",
                canViewSholat = true,
                studentReligion = StudentReligionHelper.RELIGION_HINDU
            ),
            medicalRecords = emptyList(),
            mengajiRecords = emptyList(),
            sholatRecords = listOf(straySholat),
            christianWorshipRecords = emptyList(),
            fastingRecords = emptyList(),
            haidRecords = emptyList(),
            tabunganTransactions = emptyList(),
            visitSessions = emptyList(),
            visitRecords = emptyList(),
            waliGalleryPosts = emptyList(),
            parentMessages = emptyList(),
            hinduWorshipRecords = listOf(hinduRecord)
        )

        val candidates = ParentNotificationCenter.buildNotificationCandidates(snapshot)
        assertTrue(candidates.any { it.category == ParentNotifCategory.HINDU })
        assertFalse(candidates.any { it.category == ParentNotifCategory.SHOLAT })
        assertFalse(candidates.any { it.category == ParentNotifCategory.MENGAJI })
    }

    @Test
    fun `hindu worship helper merges local path, gallery uri, and remote fallback entries cleanly for PDF photos`() {
        val now = 1_760_000_000_000L
        val rec = HinduWorshipRecord(
            id = 777L,
            studentId = 101L,
            studentName = "Ni Komang Devi",
            activityType = HinduWorshipRecord.TYPE_SEMBAHYANG_PURA,
            activityDate = now,
            title = "Galungan",
            localPhotoPath = "/tmp/local_1.jpg\n/tmp/local_2.jpg",
            photoUrl = "https://cdn.example/1.jpg\nhttps://cdn.example/2.jpg",
            photoFallbackUrl = "https://pb.example/1.jpg\nhttps://pb.example/2.jpg",
            proofUploadedAt = now,
            proofExpiresAt = now + 90L * 86_400_000L
        )
        val localSave = HinduWorshipLocalSave(
            recordId = 777L,
            localGalleryUri = "content://media/external/images/media/101\ncontent://media/external/images/media/102"
        )

        val entries = HinduWorshipHelper.extractPhotoEntries(rec, localSave)
        assertEquals(2, entries.size)
        assertEquals("/tmp/local_1.jpg", entries[0].localPath)
        assertEquals("https://cdn.example/1.jpg", entries[0].remoteUrl)
        assertEquals("https://pb.example/1.jpg", entries[0].fallbackUrl)
        assertEquals("content://media/external/images/media/101", entries[0].galleryUri)
        assertEquals("/tmp/local_2.jpg", entries[1].localPath)
        assertEquals("https://cdn.example/2.jpg", entries[1].remoteUrl)
        assertEquals("https://pb.example/2.jpg", entries[1].fallbackUrl)
        assertEquals("content://media/external/images/media/102", entries[1].galleryUri)
    }
}
