package com.example

import com.example.data.model.ShiftMessage
import com.example.data.model.ShiftMessagePhotoHelper
import com.example.data.remote.pocketbase.PbFlexFileList
import com.example.data.remote.pocketbase.PbShiftMessageDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ShiftMessagePhotoUnitTest {

    @Test
    fun `shift message photo helper encodes max 2 photos and enforces 90 day retention`() {
        val now = 1_760_000_000_000L
        val expiresAt = ShiftMessagePhotoHelper.computeExpiresAt(now)
        assertEquals(90L, ShiftMessagePhotoHelper.RETENTION_DAYS)
        assertEquals(now + 90L * 86_400_000L, expiresAt)

        val encoded = ShiftMessagePhotoHelper.encodePhotoValues(
            listOf("https://cdn.example/1.jpg", "https://cdn.example/2.jpg", "https://cdn.example/3.jpg")
        )
        assertEquals(listOf("https://cdn.example/1.jpg", "https://cdn.example/2.jpg"), ShiftMessagePhotoHelper.decodePhotoValues(encoded))

        val activeMsg = ShiftMessage(
            id = 55L,
            title = "Barang Titipan di Ruang Piket",
            followUpDate = now,
            messageContent = "Tas ransel hijau diletakkan di loker kiri",
            senderName = "Pak Made",
            photoUrl = encoded,
            photoUploadedAt = now,
            photoExpiresAt = expiresAt
        )
        assertTrue(ShiftMessagePhotoHelper.hasAnyPhoto(activeMsg, now + 1000L))
        assertFalse(ShiftMessagePhotoHelper.isPhotoExpired(activeMsg, now + 1000L))
        assertEquals(2, ShiftMessagePhotoHelper.extractPhotoEntries(activeMsg).size)

        assertTrue(ShiftMessagePhotoHelper.isPhotoExpired(activeMsg, expiresAt + 1L))
        assertFalse(ShiftMessagePhotoHelper.hasAnyPhoto(activeMsg, expiresAt + 1L))
    }

    @Test
    fun `pb shift message dto round trip resolves R2 CDN and PocketBase fallback URLs`() {
        val now = System.currentTimeMillis()
        val dto = PbShiftMessageDto(
            id = "shiftmsg0000001",
            collectionId = "shift_messages",
            localId = 801L,
            schoolId = "SRT1-KDR",
            title = "Kunci Gudang Olahraga",
            followUpDate = now,
            shift = "Shift Sore",
            targetWali = "Pak Budi",
            messageContent = "Disimpan di kotak P3K meja piket",
            priority = "URGENT",
            senderName = "Ibu Sari",
            createdAt = now,
            photoFile = PbFlexFileList(listOf("tempat_1.jpg", "tempat_2.jpg")),
            photoUploadedAt = now,
            photoExpiresAt = now + ShiftMessagePhotoHelper.RETENTION_MILLIS
        )

        val model = dto.toDomainModel("SRT1-KDR", "https://pb.example.com")
        assertEquals("Kunci Gudang Olahraga", model.title)
        assertTrue(ShiftMessagePhotoHelper.hasAnyPhoto(model, now))
        val entries = ShiftMessagePhotoHelper.extractPhotoEntries(model)
        assertEquals(2, entries.size)
        assertTrue(entries[0].remoteUrl.contains("shift_messages/shiftmsg0000001/tempat_1.jpg"))
        assertTrue(entries[0].fallbackUrl.contains("https://pb.example.com/api/files/shift_messages/shiftmsg0000001/tempat_1.jpg"))

        val backToDto = PbShiftMessageDto.fromDomain(model)
        assertEquals("shiftmsg0000001", backToDto.id)
        assertEquals(2, ShiftMessagePhotoHelper.decodePhotoValues(backToDto.pbFilename).size)
    }
}
