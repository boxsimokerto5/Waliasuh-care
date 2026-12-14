package com.example

import com.example.data.model.ChildStudent
import com.example.data.model.TabunganHelper
import com.example.data.model.TabunganTransaction
import com.example.data.remote.pocketbase.PbTabunganTransactionDto
import com.example.data.remote.pocketbase.PocketBaseSchemaProvider
import com.example.util.TabunganProofHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test

class TabunganProofUnitTest {

    @Test
    fun `retention constants enforce 180 days (6 months) for both IN and OUT transactions`() {
        assertEquals(180L, TabunganHelper.PROOF_RETENTION_DAYS)
        assertEquals(180L * 24L * 60L * 60L * 1000L, TabunganHelper.PROOF_RETENTION_MILLIS)

        val now = 1_750_000_000_000L
        val expectedExpiry = now + TabunganHelper.PROOF_RETENTION_MILLIS
        assertEquals(expectedExpiry, TabunganHelper.computeProofExpiresAt(now))

        val activeIn = TabunganTransaction(
            id = 1L,
            studentId = 10L,
            studentName = "Ahmad",
            ownerWaliUsername = "wali1",
            ownerWaliName = "Ustadz Budi",
            transactionType = TabunganHelper.TYPE_IN,
            amount = 100_000L,
            title = "Titip Masuk",
            proofPhotoLocalPath = "/data/user/0/app/files/tabungan_proofs/in.jpg",
            proofUploadedAt = now,
            proofExpiresAt = expectedExpiry,
            proofStatus = TabunganHelper.PROOF_STATUS_ACTIVE
        )
        val activeOut = activeIn.copy(
            id = 2L,
            transactionType = TabunganHelper.TYPE_OUT,
            amount = 35_000L,
            title = "Pengeluaran Buku"
        )
        val noPhotoOut = activeOut.copy(
            id = 3L,
            proofPhotoLocalPath = "",
            proofUploadedAt = null,
            proofExpiresAt = null,
            proofStatus = TabunganHelper.PROOF_STATUS_NONE
        )

        assertTrue(TabunganHelper.isProofActive(activeIn, now + 1000L))
        assertTrue(TabunganHelper.isProofActive(activeOut, now + 1000L))
        assertFalse(TabunganHelper.isProofExpired(activeIn, now + 1000L))
        assertEquals(180, TabunganHelper.remainingProofDays(activeIn, now))
        assertEquals(90, TabunganHelper.remainingProofDays(activeIn, now + 90L * 86_400_000L))

        // After 180 days -> expired
        val afterSixMonths = expectedExpiry + 1L
        assertTrue(TabunganHelper.isProofExpired(activeIn, afterSixMonths))
        assertTrue(TabunganHelper.isProofExpired(activeOut, afterSixMonths))
        assertFalse(TabunganHelper.isProofActive(activeIn, afterSixMonths))
        assertEquals(0, TabunganHelper.remainingProofDays(activeIn, afterSixMonths))

        // Transaction without photo stays NONE and has no active/expired proof
        assertFalse(TabunganHelper.hasAnyProofReference(noPhotoOut))
        assertFalse(TabunganHelper.isProofActive(noPhotoOut, now))
        assertFalse(TabunganHelper.isProofExpired(noPhotoOut, afterSixMonths))
        assertEquals(180, TabunganHelper.remainingProofDays(noPhotoOut, now))
    }

    @Test
    fun `financial summary and balance remain intact after proof media is purged`() {
        val student = ChildStudent(
            id = 42L,
            name = "Zahra",
            nis = "31900042",
            gender = "P",
            age = 14,
            dormitory = "Asrama Putri",
            classGrade = "VIII-A",
            schoolId = "SRT1-KDR"
        )
        val purgedDeposit = TabunganTransaction(
            id = 101L,
            studentId = student.id,
            studentName = student.name,
            studentNis = student.nis,
            ownerWaliUsername = "waliai",
            ownerWaliName = "Ustadzah Aini",
            transactionType = TabunganHelper.TYPE_IN,
            amount = 250_000L,
            title = "Titipan Awal",
            proofPhotoLocalPath = "",
            proofPhotoUrl = "",
            proofPhotoFallbackUrl = "",
            pbFilename = "",
            proofStatus = TabunganHelper.PROOF_STATUS_EXPIRED,
            isMediaPurgedFromServer = true,
            status = TabunganHelper.STATUS_ACTIVE,
            schoolId = "SRT1-KDR"
        )
        val activeExpense = TabunganTransaction(
            id = 102L,
            studentId = student.id,
            studentName = student.name,
            studentNis = student.nis,
            ownerWaliUsername = "waliai",
            ownerWaliName = "Ustadzah Aini",
            transactionType = TabunganHelper.TYPE_OUT,
            amount = 85_000L,
            title = "Kebutuhan Harian",
            proofPhotoUrl = "https://cdn.example.com/expense.jpg",
            proofStatus = TabunganHelper.PROOF_STATUS_ACTIVE,
            status = TabunganHelper.STATUS_ACTIVE,
            schoolId = "SRT1-KDR"
        )

        val summary = TabunganHelper.computeSummaryForStudent(
            listOf(purgedDeposit, activeExpense),
            student
        )
        assertEquals(250_000L, summary.totalIn)
        assertEquals(85_000L, summary.totalOut)
        assertEquals(165_000L, summary.balance)
        assertEquals(2, summary.activeCount)
    }

    @Test
    fun `PocketBase schema and DTO roundtrip handle active and expired proof metadata`() {
        val collection = PocketBaseSchemaProvider.COLLECTIONS.first {
            it.collectionName == "tabungan_transactions"
        }
        val fieldNames = collection.fields.map { it.name }.toSet()
        assertTrue(fieldNames.contains("proof_photo"))
        assertTrue(fieldNames.contains("proof_photo_url"))
        assertTrue(fieldNames.contains("proof_photo_fallback_url"))
        assertTrue(fieldNames.contains("pb_collection_id"))
        assertTrue(fieldNames.contains("pb_filename"))
        assertTrue(fieldNames.contains("proof_uploaded_at"))
        assertTrue(fieldNames.contains("proof_expires_at"))
        assertTrue(fieldNames.contains("proof_status"))
        assertTrue(fieldNames.contains("is_media_purged_from_server"))

        val now = System.currentTimeMillis()
        val futureExpiry = now + TabunganHelper.PROOF_RETENTION_MILLIS
        val activeTx = TabunganTransaction(
            id = 9001L,
            studentId = 55L,
            studentName = "Salman",
            ownerWaliUsername = "walia",
            ownerWaliName = "Ustadz Ali",
            transactionType = TabunganHelper.TYPE_IN,
            amount = 120_000L,
            title = "Transfer Orang Tua",
            proofPhotoUrl = "https://cdn.example.com/a.jpg",
            proofPhotoFallbackUrl = "https://pb.example.com/api/files/col/rec/a.jpg",
            pbCollectionId = "tabungan_transactions",
            pbFilename = "a.jpg",
            proofUploadedAt = now - 5_000L,
            proofExpiresAt = futureExpiry,
            proofStatus = TabunganHelper.PROOF_STATUS_ACTIVE,
            isMediaPurgedFromServer = false,
            schoolId = "SRT1-KDR"
        )

        val roundActive = PbTabunganTransactionDto.fromDomain(activeTx).toDomainModel("SRT1-KDR")
        assertEquals(activeTx.proofPhotoUrl, roundActive.proofPhotoUrl)
        assertEquals(activeTx.proofPhotoFallbackUrl, roundActive.proofPhotoFallbackUrl)
        assertEquals(activeTx.pbFilename, roundActive.pbFilename)
        assertEquals(TabunganHelper.PROOF_STATUS_ACTIVE, roundActive.proofStatus)

        val expiredTx = activeTx.copy(proofExpiresAt = now - 60_000L)
        val roundExpired = PbTabunganTransactionDto.fromDomain(expiredTx).toDomainModel("SRT1-KDR")
        assertEquals(TabunganHelper.PROOF_STATUS_EXPIRED, roundExpired.proofStatus)
    }

    @Test
    fun `WhatsApp caption formats IN and OUT transactions with balance and proof note`() {
        val now = System.currentTimeMillis()
        val txIn = TabunganTransaction(
            id = 501L,
            studentId = 12L,
            studentName = "Bagas",
            studentClass = "VII-A",
            ownerWaliUsername = "wali1",
            ownerWaliName = "Ustadz Faris",
            transactionType = TabunganHelper.TYPE_IN,
            amount = 200_000L,
            title = "Uang Saku Bulan Ini",
            proofPhotoUrl = "https://cdn.example.com/in.jpg",
            proofUploadedAt = now,
            proofExpiresAt = TabunganHelper.computeProofExpiresAt(now),
            proofStatus = TabunganHelper.PROOF_STATUS_ACTIVE,
            transactionDate = now
        )
        val captionIn = TabunganProofHelper.buildWhatsAppCaption(
            tx = txIn,
            currentBalance = 350_000L,
            schoolName = "SMP Wali Asuh",
            remotePhotoUrl = txIn.proofPhotoUrl,
            isEn = false
        )
        assertNotNull(captionIn)
        assertTrue(captionIn.contains("TITIP MASUK"))
        assertTrue(captionIn.contains("+Rp 200.000"))
        assertTrue(captionIn.contains("Rp 350.000"))
        assertTrue(captionIn.contains("galeri WhatsApp Orang Tua"))

        val txOut = txIn.copy(
            id = 502L,
            transactionType = TabunganHelper.TYPE_OUT,
            amount = 40_000L,
            title = "Beli Alat Tulis",
            proofPhotoUrl = "",
            proofUploadedAt = null,
            proofExpiresAt = null,
            proofStatus = TabunganHelper.PROOF_STATUS_NONE
        )
        val captionOut = TabunganProofHelper.buildWhatsAppCaption(
            tx = txOut,
            currentBalance = 310_000L,
            schoolName = "SMP Wali Asuh",
            remotePhotoUrl = null,
            isEn = false
        )
        assertTrue(captionOut.contains("PENGELUARAN"))
        assertTrue(captionOut.contains("-Rp 40.000"))
        assertTrue(captionOut.contains("Rp 310.000"))
    }
}
