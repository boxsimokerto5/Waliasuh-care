package com.example.util

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import android.util.Base64
import org.json.JSONArray
import org.json.JSONObject
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

data class SavedLoginAccount(
    val username: String,
    val password: String,
    val displayName: String,
    val roleLabel: String,
    val schoolName: String,
    val lastUsedAt: Long = System.currentTimeMillis()
)

/**
 * Penyimpanan kredensial "Ingat akun saya di perangkat ini" yang terpisah dari sesi aktif
 * (`waliasuh_auth_prefs`), sehingga akun yang pernah login tetap muncul sebagai pilihan
 * cepat pada halaman Login setelah pengguna melakukan Logout.
 *
 * Kredensial dienkripsi dengan Android KeyStore AES-256-GCM bila tersedia di perangkat,
 * dengan fallback aman MODE_PRIVATE pada lingkungan pengujian JVM/Robolectric.
 */
object SavedLoginAccountsStore {
    private const val PREFS_NAME = "waliasuh_saved_accounts_prefs"
    private const val KEY_ACCOUNTS_BLOB = "saved_accounts_blob_v1"
    private const val KEYSTORE_PROVIDER = "AndroidKeyStore"
    private const val KEY_ALIAS = "waliasuh_saved_login_key_v1"
    private const val TRANSFORMATION = "AES/GCM/NoPadding"
    private const val GCM_TAG_BITS = 128
    private const val MAX_SAVED_ACCOUNTS = 10
    private const val PREFIX_AES = "v1:"
    private const val PREFIX_FALLBACK = "raw:"

    @Synchronized
    fun loadAccounts(context: Context): List<SavedLoginAccount> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val blob = prefs.getString(KEY_ACCOUNTS_BLOB, null).orEmpty()
        if (blob.isBlank()) return emptyList()

        val jsonText = decodeBlob(blob) ?: return emptyList()
        return parseAccountsJson(jsonText).sortedByDescending { it.lastUsedAt }
    }

    @Synchronized
    fun upsertAccount(context: Context, account: SavedLoginAccount): List<SavedLoginAccount> {
        val cleanUser = account.username.trim()
        val cleanPass = account.password
        if (cleanUser.isEmpty() || cleanPass.isEmpty()) {
            return loadAccounts(context)
        }

        val normalized = account.copy(
            username = cleanUser,
            displayName = account.displayName.trim().ifBlank { cleanUser },
            roleLabel = account.roleLabel.trim().ifBlank { "WALI" },
            schoolName = account.schoolName.trim()
        )
        val current = loadAccounts(context)
            .filterNot { it.username.equals(cleanUser, ignoreCase = true) }
        val updated = (listOf(normalized) + current)
            .sortedByDescending { it.lastUsedAt }
            .take(MAX_SAVED_ACCOUNTS)

        saveAccounts(context, updated)
        return updated
    }

    @Synchronized
    fun removeAccount(context: Context, username: String): List<SavedLoginAccount> {
        val cleanUser = username.trim()
        if (cleanUser.isEmpty()) return loadAccounts(context)

        val updated = loadAccounts(context)
            .filterNot { it.username.equals(cleanUser, ignoreCase = true) }
        saveAccounts(context, updated)
        return updated
    }

    @Synchronized
    fun updatePasswordIfSaved(
        context: Context,
        username: String,
        newPassword: String,
        newDisplayName: String? = null
    ): List<SavedLoginAccount> {
        val cleanUser = username.trim()
        val cleanPass = newPassword.trim()
        if (cleanUser.isEmpty() || cleanPass.isEmpty()) return loadAccounts(context)

        val current = loadAccounts(context)
        val hasMatch = current.any { it.username.equals(cleanUser, ignoreCase = true) }
        if (!hasMatch) return current

        val now = System.currentTimeMillis()
        val updated = current.map { item ->
            if (item.username.equals(cleanUser, ignoreCase = true)) {
                item.copy(
                    password = cleanPass,
                    displayName = newDisplayName?.trim()?.takeIf { it.isNotBlank() } ?: item.displayName,
                    lastUsedAt = now
                )
            } else {
                item
            }
        }.sortedByDescending { it.lastUsedAt }

        saveAccounts(context, updated)
        return updated
    }

    @Synchronized
    fun clearAll(context: Context): List<SavedLoginAccount> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_ACCOUNTS_BLOB).apply()
        return emptyList()
    }

    private fun saveAccounts(context: Context, accounts: List<SavedLoginAccount>) {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        if (accounts.isEmpty()) {
            prefs.edit().remove(KEY_ACCOUNTS_BLOB).apply()
            return
        }
        val jsonText = serializeAccountsJson(accounts)
        val encoded = encodeBlob(jsonText)
        prefs.edit().putString(KEY_ACCOUNTS_BLOB, encoded).apply()
    }

    private fun serializeAccountsJson(accounts: List<SavedLoginAccount>): String {
        val arr = JSONArray()
        accounts.forEach { account ->
            val obj = JSONObject()
            obj.put("u", account.username)
            obj.put("p", account.password)
            obj.put("n", account.displayName)
            obj.put("r", account.roleLabel)
            obj.put("s", account.schoolName)
            obj.put("t", account.lastUsedAt)
            arr.put(obj)
        }
        return arr.toString()
    }

    private fun parseAccountsJson(jsonText: String): List<SavedLoginAccount> {
        return runCatching {
            val arr = JSONArray(jsonText)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val u = obj.optString("u", "").trim()
                    val p = obj.optString("p", "")
                    if (u.isEmpty() || p.isEmpty()) continue
                    add(
                        SavedLoginAccount(
                            username = u,
                            password = p,
                            displayName = obj.optString("n", u).ifBlank { u },
                            roleLabel = obj.optString("r", "WALI").ifBlank { "WALI" },
                            schoolName = obj.optString("s", ""),
                            lastUsedAt = obj.optLong("t", 0L)
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun encodeBlob(plainJson: String): String {
        val encrypted = runCatching {
            val key = getOrCreateAesKey() ?: return@runCatching null
            val cipher = Cipher.getInstance(TRANSFORMATION)
            cipher.init(Cipher.ENCRYPT_MODE, key)
            val ivB64 = Base64.encodeToString(cipher.iv, Base64.NO_WRAP)
            val dataB64 = Base64.encodeToString(cipher.doFinal(plainJson.toByteArray(Charsets.UTF_8)), Base64.NO_WRAP)
            "$PREFIX_AES$ivB64:$dataB64"
        }.getOrNull()

        if (!encrypted.isNullOrBlank()) return encrypted

        val fallbackB64 = Base64.encodeToString(plainJson.toByteArray(Charsets.UTF_8), Base64.NO_WRAP)
        return "$PREFIX_FALLBACK$fallbackB64"
    }

    private fun decodeBlob(blob: String): String? {
        return when {
            blob.startsWith(PREFIX_AES) -> runCatching {
                val payload = blob.removePrefix(PREFIX_AES)
                val sepIdx = payload.indexOf(':')
                if (sepIdx <= 0) return@runCatching null
                val iv = Base64.decode(payload.substring(0, sepIdx), Base64.NO_WRAP)
                val encryptedBytes = Base64.decode(payload.substring(sepIdx + 1), Base64.NO_WRAP)
                val key = getExistingAesKey() ?: return@runCatching null
                val cipher = Cipher.getInstance(TRANSFORMATION)
                cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(GCM_TAG_BITS, iv))
                String(cipher.doFinal(encryptedBytes), Charsets.UTF_8)
            }.getOrNull()
            blob.startsWith(PREFIX_FALLBACK) -> runCatching {
                val rawB64 = blob.removePrefix(PREFIX_FALLBACK)
                String(Base64.decode(rawB64, Base64.NO_WRAP), Charsets.UTF_8)
            }.getOrNull()
            else -> null
        }
    }

    private fun getExistingAesKey(): SecretKey? {
        return runCatching {
            val keyStore = KeyStore.getInstance(KEYSTORE_PROVIDER)
            keyStore.load(null)
            (keyStore.getKey(KEY_ALIAS, null) as? SecretKey)
        }.getOrNull()
    }

    private fun getOrCreateAesKey(): SecretKey? {
        getExistingAesKey()?.let { return it }
        return runCatching {
            val keyGenerator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE_PROVIDER)
            val spec = KeyGenParameterSpec.Builder(
                KEY_ALIAS,
                KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
            )
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build()
            keyGenerator.init(spec)
            keyGenerator.generateKey()
        }.getOrNull()
    }
}
