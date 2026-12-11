package com.example

import android.app.Application
import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.AppDatabase
import com.example.data.model.SchoolRegistration
import com.example.data.remote.pocketbase.PocketBaseConfig
import com.example.ui.HealthViewModel
import com.example.ui.SchoolCodeGenerator
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34])
class SchoolRegistrationUniquenessAndTombstoneRobolectricTest {

    private fun clearPrefs(app: Application) {
        app.getSharedPreferences("waliasuh_prefs", Context.MODE_PRIVATE).edit().clear().commit()
        app.getSharedPreferences("pocketbase_config_prefs", Context.MODE_PRIVATE).edit().clear().commit()
    }

    @Test
    fun `SchoolCodeGenerator extracts city prefix and skips used or deleted 4-digit codes`() {
        assertEquals("BLI", SchoolCodeGenerator.extractCityPrefix("Kabupaten Blitar"))
        assertEquals("BLI", SchoolCodeGenerator.extractCityPrefix("Kota Blitar"))
        assertEquals("BLI", SchoolCodeGenerator.extractCityPrefix("Kab. Blitar"))
        assertEquals("KOT", SchoolCodeGenerator.extractCityPrefix("Kotabaru"))
        assertEquals("REG", SchoolCodeGenerator.extractCityPrefix("   "))

        val usedCodes = (1000..9998).map { "SRT-BLI$it" }.toSet()
        val onlyAvailableCode = SchoolCodeGenerator.generateUnusedSchoolCode("Kabupaten Blitar", usedCodes)
        assertEquals("SRT-BLI9999", onlyAvailableCode)

        val usedUsernames = (1000..9998).map { "admin_srblitar_$it" }.toSet()
        val onlyAvailableUsername = SchoolCodeGenerator.generateUnusedAdminUsername("SR Blitar", usedUsernames)
        assertEquals("admin_srblitar_9999", onlyAvailableUsername)
    }

    @Test
    fun `multiple registrations in same city get unique unused 4-digit codes and deleting old school never wipes new registration`() = runBlocking {
        val app = ApplicationProvider.getApplicationContext<Application>()
        clearPrefs(app)
        val db = AppDatabase.getDatabase(app)
        val vm = HealthViewModel(app)

        // 1. Submit and approve first Blitar school
        var firstSaved: SchoolRegistration? = null
        vm.submitSchoolRegistration(
            schoolName = "Sekolah Rakyat Blitar 1",
            address = "Jl. Merdeka No. 1",
            city = "Kabupaten Blitar",
            estimatedWaliCount = 8,
            picName = "Budi Santoso",
            picEmail = "budi@blitar.sch.id",
            picPhone = "081234567890"
        ) { saved -> firstSaved = saved }
        for (i in 1..100) {
            ShadowLooper.idleMainLooper()
            if (firstSaved != null) break
            delay(30)
        }
        assertTrue(firstSaved != null)
        assertTrue(firstSaved!!.id in PocketBaseConfig.getPendingSchoolRegistrationUploadIds(app))

        var firstApproved: SchoolRegistration? = null
        vm.approveSchoolRegistration(firstSaved!!) { approved -> firstApproved = approved }
        for (i in 1..100) {
            ShadowLooper.idleMainLooper()
            if (firstApproved != null) break
            delay(30)
        }
        assertTrue(firstApproved != null)
        val firstCode = firstApproved!!.generatedSchoolCode
        val firstUser = firstApproved!!.generatedAdminUsername
        assertTrue("Expected 4-digit SRT-BLI code, got $firstCode", Regex("^SRT-BLI[1-9]\\d{3}$").matches(firstCode))
        assertTrue("Expected 4-digit admin username, got $firstUser", Regex("^admin_sekolahrak_[1-9]\\d{3}$").matches(firstUser))

        // 2. Delete the first Blitar school -> tombstone records exact ID/sig & deleted code
        var deletedDone = false
        vm.deleteSchoolRegistration(firstApproved!!) { deletedDone = true }
        for (i in 1..100) {
            ShadowLooper.idleMainLooper()
            if (deletedDone) break
            delay(30)
        }
        assertTrue(deletedDone)
        assertTrue(PocketBaseConfig.isSchoolRegistrationDeleted(app, firstApproved!!))
        assertTrue(firstCode in PocketBaseConfig.getDeletedSchoolCodes(app))
        assertFalse(firstApproved!!.id in PocketBaseConfig.getPendingSchoolRegistrationUploadIds(app))

        // Even if another unrelated record somehow carried the old code, isSchoolRegistrationDeleted must NOT match by code alone
        val unrelatedSameCode = SchoolRegistration(
            id = firstApproved!!.id + 12345L,
            schoolName = "Sekolah Rakyat Blitar Baru",
            address = "Jl. Sudirman 10",
            city = "Kabupaten Blitar",
            estimatedWaliCount = 6,
            picName = "Siti Aminah",
            picEmail = "",
            picPhone = "089876543210",
            submissionDate = firstApproved!!.submissionDate + 5000L,
            status = "APPROVED",
            generatedSchoolCode = firstCode
        )
        assertFalse(PocketBaseConfig.isSchoolRegistrationDeleted(app, unrelatedSameCode))

        // 3. Submit and approve a NEW Blitar school -> must NOT be marked deleted and must NOT reuse firstCode
        var secondSaved: SchoolRegistration? = null
        vm.submitSchoolRegistration(
            schoolName = "Sekolah Rakyat Blitar 2",
            address = "Jl. Ahmad Yani No. 5",
            city = "Kota Blitar",
            estimatedWaliCount = 10,
            picName = "Siti Rahayu",
            picEmail = "siti@blitar.sch.id",
            picPhone = "085611223344"
        ) { saved -> secondSaved = saved }
        for (i in 1..100) {
            ShadowLooper.idleMainLooper()
            if (secondSaved != null) break
            delay(30)
        }
        assertTrue(secondSaved != null)
        assertFalse(PocketBaseConfig.isSchoolRegistrationDeleted(app, secondSaved!!))

        var secondApproved: SchoolRegistration? = null
        vm.approveSchoolRegistration(secondSaved!!) { approved -> secondApproved = approved }
        for (i in 1..100) {
            ShadowLooper.idleMainLooper()
            if (secondApproved != null) break
            delay(30)
        }
        assertTrue(secondApproved != null)
        val secondCode = secondApproved!!.generatedSchoolCode
        val secondUser = secondApproved!!.generatedAdminUsername
        assertTrue("Expected 4-digit SRT-BLI code, got $secondCode", Regex("^SRT-BLI[1-9]\\d{3}$").matches(secondCode))
        assertTrue("Expected 4-digit admin username, got $secondUser", Regex("^admin_sekolahrak_[1-9]\\d{3}$").matches(secondUser))
        assertNotEquals(firstCode, secondCode)
        assertNotEquals(firstUser, secondUser)
        assertFalse(PocketBaseConfig.isSchoolRegistrationDeleted(app, secondApproved!!))

        // Verify pending upload queue can be cleared cleanly on upload success
        PocketBaseConfig.clearSchoolRegistrationPendingUpload(app, secondApproved!!.id)
        assertFalse(secondApproved!!.id in PocketBaseConfig.getPendingSchoolRegistrationUploadIds(app))
        assertTrue(db.schoolRegistrationDao().getBySchoolCode(secondCode) != null)
    }
}
