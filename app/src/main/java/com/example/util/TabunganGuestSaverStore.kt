package com.example.util

import android.content.Context
import com.example.data.model.ChildStudent
import org.json.JSONArray
import org.json.JSONObject

data class TabunganGuestSaverRef(
    val studentId: Long,
    val studentNis: String = "",
    val studentName: String = "",
    val studentClass: String = "",
    val studentDorm: String = "",
    val ownerWaliName: String = "",
    val addedAt: Long = System.currentTimeMillis()
) {
    fun matches(student: ChildStudent): Boolean {
        if (studentId > 0L && student.id > 0L && studentId == student.id) return true
        val cleanRefNis = studentNis.trim()
        val cleanStNis = student.nis.trim()
        if (cleanRefNis.isNotBlank() && cleanStNis.isNotBlank() &&
            cleanRefNis.equals(cleanStNis, ignoreCase = true)
        ) {
            return true
        }
        return false
    }
}

object TabunganGuestSaverStore {
    private const val PREFS_NAME = "waliasuh_tabungan_guest_savers_prefs"
    private const val KEY_PREFIX = "guest_savers"

    fun buildScopeKey(
        schoolId: String,
        username: String?,
        waliName: String
    ): String {
        val cleanSchool = schoolId.trim().uppercase().ifBlank { "SRT1-KDR" }
        val owner = username?.trim()?.takeIf { it.isNotBlank() }
            ?: waliName.trim().takeIf { it.isNotBlank() }
            ?: "wali_default"
        return "${KEY_PREFIX}::${cleanSchool}::${owner.lowercase()}"
    }

    @Synchronized
    fun load(context: Context, scopeKey: String): List<TabunganGuestSaverRef> {
        val prefs = context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString(scopeKey, null).orEmpty()
        if (raw.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val sid = obj.optLong("studentId", 0L)
                    val nis = obj.optString("studentNis", "").trim()
                    val name = obj.optString("studentName", "").trim()
                    if (sid <= 0L && nis.isBlank() && name.isBlank()) continue
                    add(
                        TabunganGuestSaverRef(
                            studentId = sid,
                            studentNis = nis,
                            studentName = name,
                            studentClass = obj.optString("studentClass", "").trim(),
                            studentDorm = obj.optString("studentDorm", "").trim(),
                            ownerWaliName = obj.optString("ownerWaliName", "").trim(),
                            addedAt = obj.optLong("addedAt", System.currentTimeMillis())
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    @Synchronized
    fun add(
        context: Context,
        scopeKey: String,
        student: ChildStudent
    ): List<TabunganGuestSaverRef> {
        val current = load(context, scopeKey).toMutableList()
        val existingIdx = current.indexOfFirst { it.matches(student) }
        val ref = TabunganGuestSaverRef(
            studentId = student.id,
            studentNis = student.nis.trim(),
            studentName = student.name.trim(),
            studentClass = student.classGrade.trim(),
            studentDorm = student.dormitory.trim(),
            ownerWaliName = student.assignedWaliName.trim(),
            addedAt = System.currentTimeMillis()
        )
        if (existingIdx >= 0) {
            current[existingIdx] = ref
        } else {
            current.add(ref)
        }
        save(context, scopeKey, current)
        return current
    }

    @Synchronized
    fun remove(
        context: Context,
        scopeKey: String,
        student: ChildStudent
    ): List<TabunganGuestSaverRef> {
        val current = load(context, scopeKey)
        val filtered = current.filterNot { it.matches(student) }
        save(context, scopeKey, filtered)
        return filtered
    }

    @Synchronized
    fun clear(context: Context, scopeKey: String) {
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .remove(scopeKey)
            .apply()
    }

    private fun save(context: Context, scopeKey: String, list: List<TabunganGuestSaverRef>) {
        val arr = JSONArray()
        list.forEach { ref ->
            arr.put(
                JSONObject().apply {
                    put("studentId", ref.studentId)
                    put("studentNis", ref.studentNis)
                    put("studentName", ref.studentName)
                    put("studentClass", ref.studentClass)
                    put("studentDorm", ref.studentDorm)
                    put("ownerWaliName", ref.ownerWaliName)
                    put("addedAt", ref.addedAt)
                }
            )
        }
        context.applicationContext
            .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putString(scopeKey, arr.toString())
            .apply()
    }
}
