package com.example.data.model

import org.json.JSONObject
import java.util.Calendar
import java.util.Locale

data class WaliShiftSwapLog(
    val noteId: Long = 0L,
    val schoolId: String = "SRT1-KDR",
    val isCrossDate: Boolean = false,
    val leftMonthKey: String = "",
    val leftDay: Int = 1,
    val leftEntryId: Long = 0L,
    val leftWaliUsername: String = "",
    val leftWaliName: String = "",
    val leftWaliCode: String = "",
    val leftOldShift: String = "",
    val leftNewShift: String = "",
    val leftOldPinsJson: String = "[]",
    val leftLeaveStatus: String = "",
    val rightMonthKey: String = "",
    val rightDay: Int = 1,
    val rightEntryId: Long = 0L,
    val rightWaliUsername: String = "",
    val rightWaliName: String = "",
    val rightWaliCode: String = "",
    val rightOldShift: String = "",
    val rightNewShift: String = "",
    val rightOldPinsJson: String = "[]",
    val rightLeaveStatus: String = "",
    val movePinnedTasks: Boolean = false,
    val reason: String = "",
    val actorUsername: String = "",
    val actorName: String = "Admin Sekolah",
    val status: String = WaliShiftSwapHelper.STATUS_ACTIVE,
    val cancelledBy: String = "",
    val cancelledAt: Long = 0L,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

object WaliShiftSwapHelper {
    const val STATUS_ACTIVE = "ACTIVE"
    const val STATUS_CANCELLED = "CANCELLED"

    fun toMirrorNote(log: WaliShiftSwapLog): SharedJournalNote {
        val meta = JSONObject()
            .put("type", "wali_shift_swap_log")
            .put("isCrossDate", log.isCrossDate)
            .put("leftMonthKey", log.leftMonthKey)
            .put("leftDay", log.leftDay)
            .put("leftEntryId", log.leftEntryId)
            .put("leftWaliUsername", log.leftWaliUsername)
            .put("leftWaliName", log.leftWaliName)
            .put("leftWaliCode", log.leftWaliCode)
            .put("leftOldShift", log.leftOldShift)
            .put("leftNewShift", log.leftNewShift)
            .put("leftOldPinsJson", log.leftOldPinsJson)
            .put("leftLeaveStatus", log.leftLeaveStatus)
            .put("rightMonthKey", log.rightMonthKey)
            .put("rightDay", log.rightDay)
            .put("rightEntryId", log.rightEntryId)
            .put("rightWaliUsername", log.rightWaliUsername)
            .put("rightWaliName", log.rightWaliName)
            .put("rightWaliCode", log.rightWaliCode)
            .put("rightOldShift", log.rightOldShift)
            .put("rightNewShift", log.rightNewShift)
            .put("rightOldPinsJson", log.rightOldPinsJson)
            .put("rightLeaveStatus", log.rightLeaveStatus)
            .put("movePinnedTasks", log.movePinnedTasks)
            .put("reason", log.reason.trim())
            .put("actorUsername", log.actorUsername.trim())
            .put("actorName", log.actorName.trim().ifBlank { "Admin Sekolah" })
            .put("status", log.status.ifBlank { STATUS_ACTIVE })
            .put("cancelledBy", log.cancelledBy.trim())
            .put("cancelledAt", log.cancelledAt)
        val now = maxOf(System.currentTimeMillis(), log.updatedAt)
        return SharedJournalNote(
            id = log.noteId,
            schoolId = log.schoolId.trim().ifBlank { "SRT1-KDR" },
            category = SharedJournalHelper.CATEGORY_WALI_SHIFT_SWAP_MIRROR,
            title = "SWAP_${log.leftMonthKey}_${log.leftDay}_${log.leftWaliName}_vs_${log.rightWaliName}".take(120),
            content = meta.toString(),
            checklistJson = "",
            imageUrlsJson = "",
            isPinned = false,
            authorUsername = log.actorUsername.trim(),
            authorName = log.actorName.trim().ifBlank { "Admin Sekolah" },
            isDeleted = false,
            createdAt = if (log.createdAt > 0L) log.createdAt else now,
            updatedAt = now
        )
    }

    fun parseFromNote(note: SharedJournalNote): WaliShiftSwapLog? {
        if (!note.category.equals(SharedJournalHelper.CATEGORY_WALI_SHIFT_SWAP_MIRROR, ignoreCase = true)) {
            return null
        }
        return runCatching {
            val json = JSONObject(note.content)
            val leftMonth = json.optString("leftMonthKey", "")
            val leftName = json.optString("leftWaliName", "")
            val rightName = json.optString("rightWaliName", "")
            if (leftMonth.isBlank() || leftName.isBlank() || rightName.isBlank()) return null
            WaliShiftSwapLog(
                noteId = note.id,
                schoolId = note.schoolId.ifBlank { "SRT1-KDR" },
                isCrossDate = json.optBoolean("isCrossDate", false),
                leftMonthKey = leftMonth,
                leftDay = json.optInt("leftDay", 1).coerceAtLeast(1),
                leftEntryId = json.optLong("leftEntryId", 0L),
                leftWaliUsername = json.optString("leftWaliUsername", ""),
                leftWaliName = leftName,
                leftWaliCode = json.optString("leftWaliCode", ""),
                leftOldShift = json.optString("leftOldShift", ""),
                leftNewShift = json.optString("leftNewShift", ""),
                leftOldPinsJson = json.optString("leftOldPinsJson", "[]"),
                leftLeaveStatus = json.optString("leftLeaveStatus", ""),
                rightMonthKey = json.optString("rightMonthKey", leftMonth).ifBlank { leftMonth },
                rightDay = json.optInt("rightDay", json.optInt("leftDay", 1)).coerceAtLeast(1),
                rightEntryId = json.optLong("rightEntryId", 0L),
                rightWaliUsername = json.optString("rightWaliUsername", ""),
                rightWaliName = rightName,
                rightWaliCode = json.optString("rightWaliCode", ""),
                rightOldShift = json.optString("rightOldShift", ""),
                rightNewShift = json.optString("rightNewShift", ""),
                rightOldPinsJson = json.optString("rightOldPinsJson", "[]"),
                rightLeaveStatus = json.optString("rightLeaveStatus", ""),
                movePinnedTasks = json.optBoolean("movePinnedTasks", false),
                reason = json.optString("reason", ""),
                actorUsername = json.optString("actorUsername", note.authorUsername),
                actorName = json.optString("actorName", note.authorName).ifBlank { "Admin Sekolah" },
                status = json.optString("status", STATUS_ACTIVE).ifBlank { STATUS_ACTIVE },
                cancelledBy = json.optString("cancelledBy", ""),
                cancelledAt = json.optLong("cancelledAt", 0L),
                createdAt = note.createdAt,
                updatedAt = note.updatedAt
            )
        }.getOrNull()
    }

    fun formatShortDate(monthKey: String, day: Int, isEn: Boolean): String {
        val parts = monthKey.split("-")
        val year = parts.getOrNull(0)?.toIntOrNull() ?: return "Tgl $day"
        val month = parts.getOrNull(1)?.toIntOrNull() ?: return "Tgl $day"
        val monthNamesId = listOf(
            "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
            "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
        )
        val monthNamesEn = listOf(
            "Jan", "Feb", "Mar", "Apr", "May", "Jun",
            "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
        )
        val names = if (isEn) monthNamesEn else monthNamesId
        val mLabel = names.getOrNull(month - 1) ?: month.toString()
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, (month - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, day.coerceIn(1, getActualMaximum(Calendar.DAY_OF_MONTH)))
        }
        val dayName = when (cal.get(Calendar.DAY_OF_WEEK)) {
            Calendar.SUNDAY -> if (isEn) "Sun" else "Min"
            Calendar.MONDAY -> if (isEn) "Mon" else "Sen"
            Calendar.TUESDAY -> if (isEn) "Tue" else "Sel"
            Calendar.WEDNESDAY -> if (isEn) "Wed" else "Rab"
            Calendar.THURSDAY -> if (isEn) "Thu" else "Kam"
            Calendar.FRIDAY -> if (isEn) "Fri" else "Jum"
            Calendar.SATURDAY -> if (isEn) "Sat" else "Sab"
            else -> ""
        }
        return "$dayName, $day $mLabel $year"
    }

    fun formatDateMillis(millis: Long): Pair<String, Int> {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d", y, m) to d
    }

    fun toUtcDatePickerMillis(monthKey: String, day: Int): Long {
        val parts = monthKey.split("-")
        val y = parts.getOrNull(0)?.toIntOrNull() ?: 2026
        val m = (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1
        val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            set(Calendar.YEAR, y)
            set(Calendar.MONTH, m.coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, day.coerceIn(1, getActualMaximum(Calendar.DAY_OF_MONTH)))
            set(Calendar.HOUR_OF_DAY, 12)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun parseUtcDatePickerMillis(millis: Long): Pair<String, Int> {
        val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            timeInMillis = millis
        }
        val y = cal.get(Calendar.YEAR)
        val m = cal.get(Calendar.MONTH) + 1
        val d = cal.get(Calendar.DAY_OF_MONTH)
        return String.format(Locale.US, "%04d-%02d", y, m) to d
    }

    fun shiftDate(monthKey: String, day: Int, deltaDays: Int): Pair<String, Int> {
        val parts = monthKey.split("-")
        val y = parts.getOrNull(0)?.toIntOrNull() ?: 2026
        val m = (parts.getOrNull(1)?.toIntOrNull() ?: 1) - 1
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, y)
            set(Calendar.MONTH, m.coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, day.coerceIn(1, getActualMaximum(Calendar.DAY_OF_MONTH)))
            add(Calendar.DAY_OF_MONTH, deltaDays)
        }
        return String.format(
            Locale.US,
            "%04d-%02d",
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1
        ) to cal.get(Calendar.DAY_OF_MONTH)
    }

    fun shiftDisplayLabel(code: String, shiftMap: Map<String, WaliShiftCode>): String {
        val clean = code.trim().uppercase()
        if (clean.isBlank()) return "-"
        val def = shiftMap[clean]
        return if (def != null && def.name.isNotBlank()) "$clean (${def.name})" else clean
    }

    fun isNightGroup(code: String, shiftMap: Map<String, WaliShiftCode>): Boolean {
        val clean = code.trim().uppercase()
        if (clean.isBlank()) return false
        return WaliScheduleHelper.resolveShiftGroup(clean, shiftMap) == WaliScheduleHelper.GROUP_MALAM
    }

    fun isMorningGroup(code: String, shiftMap: Map<String, WaliShiftCode>): Boolean {
        val clean = code.trim().uppercase()
        if (clean.isBlank()) return false
        return WaliScheduleHelper.resolveShiftGroup(clean, shiftMap) == WaliScheduleHelper.GROUP_PAGI
    }

    fun parseHexColorArgb(hex: String?, fallback: Int = 0xFF64748B.toInt()): Int {
        val clean = hex?.trim().orEmpty()
        if (clean.isBlank()) return fallback
        val normalized = if (clean.startsWith("#")) clean else "#$clean"
        return runCatching { android.graphics.Color.parseColor(normalized) }.getOrDefault(fallback)
    }

    /**
     * Checks if assigning [newCode] on [monthKey]/[day] to [entry] creates a Night→Morning turnaround
     * (either Night on previous day → Morning today, or Night today → Morning next day).
     */
    fun hasNightToMorningTurnaround(
        allEntries: List<WaliScheduleEntry>,
        entry: WaliScheduleEntry,
        monthKey: String,
        day: Int,
        newCode: String,
        shiftMap: Map<String, WaliShiftCode>
    ): Boolean {
        val prev = shiftDate(monthKey, day, -1)
        val next = shiftDate(monthKey, day, +1)

        fun codeOn(mKey: String, d: Int): String {
            val e = if (mKey == entry.monthKey) entry else allEntries.firstOrNull {
                it.monthKey == mKey &&
                    WaliScheduleHelper.matchesWaliEntry(it, entry.waliUsername.ifBlank { null }, entry.waliName)
            } ?: return ""
            return WaliScheduleHelper.parseDayCodes(e.dayCodesJson)[d].orEmpty()
        }

        val prevCode = codeOn(prev.first, prev.second)
        val nextCode = codeOn(next.first, next.second)
        return (isNightGroup(prevCode, shiftMap) && isMorningGroup(newCode, shiftMap)) ||
            (isNightGroup(newCode, shiftMap) && isMorningGroup(nextCode, shiftMap))
    }

    fun serializePinsForDay(pins: List<PinnedTaskItem>): String {
        return if (pins.isEmpty()) "[]"
        else WaliScheduleHelper.serializeDayPins(mapOf(1 to pins))
    }

    fun parsePinsForDay(raw: String): List<PinnedTaskItem> {
        if (raw.isBlank() || raw == "[]") return emptyList()
        return runCatching {
            WaliScheduleHelper.parseDayPins(raw)[1].orEmpty()
        }.getOrDefault(emptyList())
    }
}
