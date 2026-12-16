package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import org.json.JSONArray
import java.io.File

@Entity(tableName = "cam_scan_records")
data class CamScanRecord(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val ownerRole: String = ROLE_WALI,
    val ownerLabel: String = "",
    val pagePathsJson: String = "[]",
    val pdfPath: String = "",
    val pageCount: Int = 0,
    val totalSizeBytes: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    companion object {
        const val ROLE_WALI = "WALI"
        const val ROLE_PARENT = "PARENT"
    }

    fun getPagePathsList(): List<String> = CamScanHelper.parsePagePaths(pagePathsJson)
}

object CamScanHelper {
    fun parsePagePaths(rawJson: String?): List<String> {
        val clean = rawJson?.trim().orEmpty()
        if (clean.isBlank()) return emptyList()
        return runCatching {
            val arr = JSONArray(clean)
            buildList {
                for (i in 0 until arr.length()) {
                    val p = arr.optString(i, "").trim()
                    if (p.isNotBlank()) add(p)
                }
            }
        }.getOrDefault(emptyList())
    }

    fun serializePagePaths(paths: List<String>): String {
        val arr = JSONArray()
        paths.map { it.trim() }.filter { it.isNotBlank() }.forEach { arr.put(it) }
        return arr.toString()
    }

    fun computeTotalBytes(paths: List<String>): Long {
        return paths.sumOf { path ->
            runCatching {
                val f = File(path)
                if (f.exists()) f.length() else 0L
            }.getOrDefault(0L)
        }
    }

    fun formatFileSize(bytes: Long): String {
        if (bytes <= 0L) return "0 KB"
        val kb = bytes / 1024.0
        return if (kb < 1024.0) {
            "${kb.toInt().coerceAtLeast(1)} KB"
        } else {
            val mb = kb / 1024.0
            String.format(java.util.Locale.US, "%.1f MB", mb)
        }
    }

    fun sanitizeFileName(raw: String, fallback: String = "Dokumen_Scan"): String {
        val cleaned = raw.trim()
            .replace(Regex("[^A-Za-z0-9._-]+"), "_")
            .trim('_')
            .take(42)
        return cleaned.ifBlank { fallback }
    }
}
