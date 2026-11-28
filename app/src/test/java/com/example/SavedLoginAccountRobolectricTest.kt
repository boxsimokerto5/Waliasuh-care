package com.example

import android.app.Application
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertHeightIsAtLeast
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.unit.dp
import androidx.test.core.app.ApplicationProvider
import com.example.data.database.AppDatabase
import com.example.data.model.ChildStudent
import com.example.data.model.ParentAccessLink
import com.example.data.model.SchoolRegistration
import com.example.data.model.WaliAccount
import com.example.ui.HealthViewModel
import com.example.ui.LoginResult
import com.example.ui.UserRole
import com.example.ui.screens.LoginScreen
import com.example.util.SavedLoginAccount
import com.example.util.SavedLoginAccountsStore
import com.example.util.i18n.AppLanguage
import com.example.util.i18n.AppLanguageManager
import com.example.util.i18n.LocalAppStrings
import kotlinx.coroutines.delay
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import org.robolectric.shadows.ShadowLooper

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [34], qualifiers = "w411dp-h915dp")
class SavedLoginAccountRobolectricTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private lateinit var app: Application

    @Before
    fun setUp() {
        app = ApplicationProvider.getApplicationContext()
        SavedLoginAccountsStore.clearAll(app)
        app.getSharedPreferences("waliasuh_auth_prefs", Application.MODE_PRIVATE).edit().clear().apply()
    }

    @Test
    fun `executeLogin with rememberMe preserves credentials across logout and removes when disabled`() = runBlocking {
        val db = AppDatabase.getDatabase(app)
        val wali = WaliAccount(
            id = 8801L,
            name = "Ustadz Ahmad",
            username = "ahmadwali",
            password = "secret123",
            dormitory = "Asrama A",
            schoolId = "SRT1-KDR"
        )
        db.waliAccountDao().insert(wali)

        val vm = HealthViewModel(app)
        val loginRes = vm.executeLogin("ahmadwali", "secret123", rememberMe = true)
        assertTrue(loginRes is LoginResult.SuccessWali)
        assertEquals(1, vm.savedLoginAccounts.value.size)
        assertEquals("ahmadwali", vm.savedLoginAccounts.value.first().username)
        assertEquals("secret123", vm.savedLoginAccounts.value.first().password)

        // Logout membersihkan sesi aktif tetapi tetap mempertahankan akun tersimpan di perangkat
        vm.logout()
        assertEquals(UserRole.NOT_LOGGED_IN, vm.currentUserRole.value)
        assertEquals(1, vm.savedLoginAccounts.value.size)

        // Simulasi buka ulang aplikasi -> akun tersimpan tetap termuat
        val vmReopened = HealthViewModel(app)
        assertEquals(UserRole.NOT_LOGGED_IN, vmReopened.currentUserRole.value)
        assertEquals(1, vmReopened.savedLoginAccounts.value.size)
        assertEquals("ahmadwali", vmReopened.savedLoginAccounts.value.first().username)
        assertEquals("secret123", vmReopened.savedLoginAccounts.value.first().password)

        // Login ulang dengan rememberMe = false menghapus akun tersebut dari daftar tersimpan
        val secondRes = vmReopened.executeLogin("ahmadwali", "secret123", rememberMe = false)
        assertTrue(secondRes is LoginResult.SuccessWali)
        assertTrue(vmReopened.savedLoginAccounts.value.isEmpty())
    }

    @Test
    fun `self password updates sync saved account credentials for Wali, Admin, and Parent`() = runBlocking {
        val db = AppDatabase.getDatabase(app)
        db.waliAccountDao().insert(
            WaliAccount(
                id = 8802L,
                name = "Ibu Siti",
                username = "sitiwali",
                password = "oldpass123",
                dormitory = "Asrama B",
                schoolId = "SRT1-KDR"
            )
        )
        db.schoolRegistrationDao().insert(
            SchoolRegistration(
                id = 8803L,
                schoolName = "SRT 2 Malang",
                address = "Jl. Raya Malang No. 2",
                city = "Malang",
                estimatedWaliCount = 5,
                picName = "Admin Malang",
                picEmail = "admin@mlg.id",
                picPhone = "08123456789",
                status = "APPROVED",
                generatedSchoolCode = "SRT-MLG03",
                generatedAdminUsername = "admin_mlg",
                generatedAdminPassword = "adminold123"
            )
        )
        val studentId = 8804L
        db.childStudentDao().insertAll(
            listOf(
                ChildStudent(
                    id = studentId,
                    name = "Budi Santoso",
                    nis = "8804",
                    gender = "L",
                    age = 13,
                    dormitory = "Asrama A",
                    classGrade = "VII-A",
                    assignedWaliName = "Ibu Siti",
                    schoolId = "SRT1-KDR"
                )
            )
        )
        db.parentAccessLinkDao().insert(
            ParentAccessLink(
                id = 8805L,
                studentId = studentId,
                studentName = "Budi Santoso",
                parentName = "Pak Joko",
                username = "ortu_budi",
                password = "parentold123",
                schoolId = "SRT1-KDR"
            )
        )

        val vm = HealthViewModel(app)

        // 1. Wali self password sync
        assertTrue(vm.executeLogin("sitiwali", "oldpass123", rememberMe = true) is LoginResult.SuccessWali)
        var waliOk = false
        vm.updateWaliSelfPassword("Ibu Siti", "newpass456") { ok, _ -> waliOk = ok }
        for (i in 1..30) {
            ShadowLooper.idleMainLooper()
            if (waliOk) break
            delay(30)
        }
        assertTrue(waliOk)
        assertEquals(
            "newpass456",
            vm.savedLoginAccounts.value.first { it.username == "sitiwali" }.password
        )

        // 2. Admin self password sync
        assertTrue(vm.executeLogin("admin_mlg", "adminold123", rememberMe = true) is LoginResult.SuccessAdmin)
        var adminOk = false
        vm.updateAdminSelfPassword("adminnew456") { ok, _ -> adminOk = ok }
        for (i in 1..30) {
            ShadowLooper.idleMainLooper()
            if (adminOk) break
            delay(30)
        }
        assertTrue(adminOk)
        assertEquals(
            "adminnew456",
            vm.savedLoginAccounts.value.first { it.username == "admin_mlg" }.password
        )

        // 3. Parent self password sync
        assertTrue(vm.executeLogin("ortu_budi", "parentold123", rememberMe = true) is LoginResult.SuccessParent)
        var parentOk = false
        vm.updateParentSelfPassword("parentnew456") { ok, _ -> parentOk = ok }
        for (i in 1..30) {
            ShadowLooper.idleMainLooper()
            if (parentOk) break
            delay(30)
        }
        assertTrue(parentOk)
        assertEquals(
            "parentnew456",
            vm.savedLoginAccounts.value.first { it.username == "ortu_budi" }.password
        )
    }

    @Test
    fun `LoginScreen prefills latest saved account, switches on tap, logs in, and removes saved account`() = runBlocking {
        val db = AppDatabase.getDatabase(app)
        db.waliAccountDao().insert(
            WaliAccount(
                id = 8806L,
                name = "Pembina Pertama",
                username = "wali_satu",
                password = "pass_satu_123",
                dormitory = "Asrama Putra",
                schoolId = "SRT1-KDR"
            )
        )
        db.waliAccountDao().insert(
            WaliAccount(
                id = 8807L,
                name = "Pembina Kedua",
                username = "wali_dua",
                password = "pass_dua_456",
                dormitory = "Asrama Putri",
                schoolId = "SRT1-KDR"
            )
        )

        SavedLoginAccountsStore.upsertAccount(
            app,
            SavedLoginAccount(
                username = "wali_satu",
                password = "pass_satu_123",
                displayName = "Pembina Pertama",
                roleLabel = "WALI",
                schoolName = "SRT 1 Kediri",
                lastUsedAt = 1_700_000_001_000L
            )
        )
        SavedLoginAccountsStore.upsertAccount(
            app,
            SavedLoginAccount(
                username = "wali_dua",
                password = "pass_dua_456",
                displayName = "Pembina Kedua",
                roleLabel = "WALI",
                schoolName = "SRT 1 Kediri",
                lastUsedAt = 1_700_000_002_000L
            )
        )

        val vm = HealthViewModel(app)
        var loggedInWaliName: String? = null

        composeTestRule.setContent {
            CompositionLocalProvider(
                LocalAppStrings provides AppLanguageManager.stringsFor(AppLanguage.INDONESIAN)
            ) {
                LoginScreen(
                    viewModel = vm,
                    onLoginSuccessAdmin = {},
                    onLoginSuccessWali = { name -> loggedInWaliName = name }
                )
            }
        }
        composeTestRule.waitForIdle()

        // Akun terbaru ("wali_dua") otomatis terisi di form login
        composeTestRule.onNodeWithTag("card_saved_accounts_section").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("login_input_username").performScrollTo().assertTextContains("wali_dua")

        // Pastikan touch target pilihan akun & tombol hapus >= 48dp
        composeTestRule.onNodeWithTag("btn_select_saved_account_wali_satu")
            .performScrollTo()
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)
        composeTestRule.onNodeWithTag("btn_remove_saved_account_wali_dua")
            .performScrollTo()
            .assertIsDisplayed()
            .assertHeightIsAtLeast(48.dp)

        // Pilih akun "wali_satu" -> form berganti menjadi "wali_satu" & password-nya siap masuk
        composeTestRule.onNodeWithTag("btn_select_saved_account_wali_satu").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("login_input_username").performScrollTo().assertTextContains("wali_satu")

        // Hapus akun "wali_dua" dari daftar tersimpan
        composeTestRule.onNodeWithTag("btn_remove_saved_account_wali_dua").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("card_saved_account_wali_dua").assertDoesNotExist()
        assertFalse(vm.savedLoginAccounts.value.any { it.username == "wali_dua" })

        // Tekan tombol Masuk -> harus berhasil login sebagai Pembina Pertama dengan password tersimpan
        composeTestRule.onNodeWithTag("btn_login_submit").performScrollTo().performClick()
        for (i in 1..40) {
            ShadowLooper.idleMainLooper()
            composeTestRule.waitForIdle()
            if (loggedInWaliName != null) break
            delay(30)
        }
        assertEquals("Pembina Pertama", loggedInWaliName)
    }
}
