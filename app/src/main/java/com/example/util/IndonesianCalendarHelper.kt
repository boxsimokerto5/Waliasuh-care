package com.example.util

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import java.util.Calendar
import java.util.Locale
import java.util.concurrent.TimeUnit

enum class HolidayType {
    LIBUR_NASIONAL,
    CUTI_BERSAMA,
    PERINGATAN
}

data class IndonesianHoliday(
    val dateKey: String, // "yyyy-MM-dd"
    val year: Int,
    val month: Int, // 1..12
    val day: Int,
    val title: String,
    val type: HolidayType
) {
    fun typeLabel(isEn: Boolean): String = when (type) {
        HolidayType.LIBUR_NASIONAL -> if (isEn) "National Holiday" else "Libur Nasional"
        HolidayType.CUTI_BERSAMA -> if (isEn) "Joint Leave" else "Cuti Bersama"
        HolidayType.PERINGATAN -> if (isEn) "Commemorative Day" else "Hari Peringatan"
    }
}

data class JavaneseHijriDate(
    val gregorianYear: Int,
    val gregorianMonth: Int, // 1..12
    val gregorianDay: Int,
    val dayOfWeekIndex: Int, // 0 = Minggu .. 6 = Sabtu
    val pasaranIndex: Int, // 0 = Legi .. 4 = Kliwon
    val hijriYear: Int,
    val javaneseYear: Int,
    val lunarMonth: Int, // 1..12
    val lunarDay: Int // 1..30
) {
    val dayOfWeekNameId: String
        get() = IndonesianCalendarHelper.DAY_NAMES_ID[dayOfWeekIndex]

    val dayOfWeekShortId: String
        get() = IndonesianCalendarHelper.DAY_SHORTS_ID[dayOfWeekIndex]

    val pasaranName: String
        get() = IndonesianCalendarHelper.PASARAN_NAMES[pasaranIndex]

    val javaneseMonthName: String
        get() = IndonesianCalendarHelper.JAVANESE_MONTHS[lunarMonth - 1]

    val hijriMonthName: String
        get() = IndonesianCalendarHelper.HIJRI_MONTHS[lunarMonth - 1]

    val shortCellLabel: String
        get() = "$lunarDay $pasaranName"

    val javaneseBadgeLabel: String
        get() = "$lunarDay $javaneseMonthName $javaneseYear"

    val hijriBadgeLabel: String
        get() = "$lunarDay $hijriMonthName $hijriYear H"

    val combinedHeaderBadge: String
        get() = "$lunarDay $javaneseMonthName $javaneseYear • $pasaranName"
}

data class CalendarDayCell(
    val dateKey: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val isCurrentMonth: Boolean,
    val isToday: Boolean,
    val info: JavaneseHijriDate,
    val holidays: List<IndonesianHoliday>
) {
    val isSunday: Boolean get() = info.dayOfWeekIndex == 0
    val isFriday: Boolean get() = info.dayOfWeekIndex == 5
    val isSaturday: Boolean get() = info.dayOfWeekIndex == 6
    val hasNationalHoliday: Boolean
        get() = holidays.any { it.type == HolidayType.LIBUR_NASIONAL || it.type == HolidayType.CUTI_BERSAMA }
    val hasCommemorativeDay: Boolean
        get() = holidays.any { it.type == HolidayType.PERINGATAN }
}

object IndonesianCalendarHelper {
    val DAY_NAMES_ID = listOf("MINGGU", "SENIN", "SELASA", "RABU", "KAMIS", "JUMAT", "SABTU")
    val DAY_NAMES_EN = listOf("SUNDAY", "MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY")
    val DAY_SHORTS_ID = listOf("MIN", "SEN", "SEL", "RAB", "KAM", "JUM", "SAB")
    val DAY_SHORTS_EN = listOf("SUN", "MON", "TUE", "WED", "THU", "FRI", "SAT")

    val MONTH_NAMES_ID = listOf(
        "JANUARI", "FEBRUARI", "MARET", "APRIL", "MEI", "JUNI",
        "JULI", "AGUSTUS", "SEPTEMBER", "OKTOBER", "NOVEMBER", "DESEMBER"
    )
    val MONTH_NAMES_EN = listOf(
        "JANUARY", "FEBRUARY", "MARCH", "APRIL", "MAY", "JUNE",
        "JULY", "AUGUST", "SEPTEMBER", "OCTOBER", "NOVEMBER", "DECEMBER"
    )
    val MONTH_SHORT_ID = listOf(
        "Jan", "Feb", "Mar", "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep", "Okt", "Nov", "Des"
    )

    val PASARAN_NAMES = listOf("Legi", "Pahing", "Pon", "Wage", "Kliwon")

    val JAVANESE_MONTHS = listOf(
        "Sura",
        "Sapar",
        "Mulud",
        "Bakda Mulud",
        "Jumadilawal",
        "Jumadilakir",
        "Rejeb",
        "Ruwah",
        "Pasa",
        "Sawal",
        "Dulkangidah",
        "Besar"
    )

    val HIJRI_MONTHS = listOf(
        "Muharram",
        "Safar",
        "Rabiulawal",
        "Rabiulakhir",
        "Jumadilawal",
        "Jumadilakhir",
        "Rajab",
        "Syaban",
        "Ramadhan",
        "Syawal",
        "Zulkaidah",
        "Zulhijah"
    )

    // 1 Sura 1960 AJ / 1 Muharram 1448 H = Rabu Pahing, 17 Juni 2026 M
    private const val ANCHOR_HIJRI_YEAR = 1448
    private val ANCHOR_EPOCH_DAY: Long = daysFromCivil(2026, 6, 17)
    private val LEAP_POSITIONS_30_CYCLE = setOf(2, 5, 7, 10, 13, 16, 18, 21, 24, 26, 29)

    private const val PREF_NAME = "indonesian_calendar_holiday_cache"
    private const val KEY_YEAR_PREFIX = "holidays_year_"
    private const val KEY_UPDATED_PREFIX = "holidays_updated_"

    fun dateKey(year: Int, month: Int, day: Int): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

    fun parseDateKey(key: String): Triple<Int, Int, Int>? {
        val parts = key.trim().split("-")
        if (parts.size != 3) return null
        val y = parts[0].toIntOrNull() ?: return null
        val m = parts[1].toIntOrNull() ?: return null
        val d = parts[2].toIntOrNull() ?: return null
        if (m !in 1..12) return null
        val maxD = daysInGregorianMonth(y, m)
        if (d !in 1..maxD) return null
        return Triple(y, m, d)
    }

    fun todayTriple(): Triple<Int, Int, Int> {
        val cal = Calendar.getInstance()
        return Triple(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun dateMillisFor(year: Int, month: Int, day: Int): Long {
        val cal = Calendar.getInstance().apply {
            set(Calendar.YEAR, year)
            set(Calendar.MONTH, (month - 1).coerceIn(0, 11))
            set(Calendar.DAY_OF_MONTH, day.coerceIn(1, daysInGregorianMonth(year, month)))
            set(Calendar.HOUR_OF_DAY, 8)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        return cal.timeInMillis
    }

    fun isGregorianLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)

    fun daysInGregorianMonth(year: Int, month: Int): Int = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        2 -> if (isGregorianLeapYear(year)) 29 else 28
        else -> 30
    }

    /**
     * Howard Hinnant civil-from-days / days-from-civil (1970-01-01 == 0).
     */
    fun daysFromCivil(year: Int, month: Int, day: Int): Long {
        var y = year.toLong()
        val m = month.toLong()
        val d = day.toLong()
        y -= if (m <= 2L) 1L else 0L
        val era = (if (y >= 0L) y else y - 399L) / 400L
        val yoe = y - era * 400L
        val doy = (153L * (m + if (m > 2L) -3L else 9L) + 2L) / 5L + d - 1L
        val doe = yoe * 365L + yoe / 4L - yoe / 100L + doy
        return era * 146097L + doe - 719468L
    }

    fun civilFromDays(epochDay: Long): Triple<Int, Int, Int> {
        val z = epochDay + 719468L
        val era = (if (z >= 0L) z else z - 146096L) / 146097L
        val doe = z - era * 146097L
        val yoe = (doe - doe / 1460L + doe / 36524L - doe / 146096L) / 365L
        var y = yoe + era * 400L
        val doy = doe - (365L * yoe + yoe / 4L - yoe / 100L)
        val mp = (5L * doy + 2L) / 153L
        val d = doy - (153L * mp + 2L) / 5L + 1L
        val m = mp + if (mp < 10L) 3L else -9L
        y += if (m <= 2L) 1L else 0L
        return Triple(y.toInt(), m.toInt(), d.toInt())
    }

    fun isHijriLeapYear(hijriYear: Int): Boolean {
        val pos = (((hijriYear - 1) % 30) + 30) % 30 + 1
        return pos in LEAP_POSITIONS_30_CYCLE
    }

    fun daysInHijriYear(hijriYear: Int): Int =
        if (isHijriLeapYear(hijriYear)) 355 else 354

    fun daysInHijriMonth(hijriYear: Int, month: Int): Int = when {
        month == 12 && isHijriLeapYear(hijriYear) -> 30
        month % 2 == 1 -> 30
        else -> 29
    }

    fun computeDateInfo(year: Int, month: Int, day: Int): JavaneseHijriDate {
        val safeMonth = month.coerceIn(1, 12)
        val safeDay = day.coerceIn(1, daysInGregorianMonth(year, safeMonth))
        val epochDay = daysFromCivil(year, safeMonth, safeDay)
        val dayOfWeekIdx = (((epochDay + 4L) % 7L + 7L) % 7L).toInt()
        val pasaranIdx = (((epochDay + 3L) % 5L + 5L) % 5L).toInt()

        var hijriYear = ANCHOR_HIJRI_YEAR
        var yearStartEpoch = ANCHOR_EPOCH_DAY
        if (epochDay >= yearStartEpoch) {
            while (epochDay >= yearStartEpoch + daysInHijriYear(hijriYear)) {
                yearStartEpoch += daysInHijriYear(hijriYear)
                hijriYear++
            }
        } else {
            while (epochDay < yearStartEpoch) {
                hijriYear--
                yearStartEpoch -= daysInHijriYear(hijriYear)
            }
        }

        var remaining = (epochDay - yearStartEpoch).toInt()
        var lunarMonth = 1
        while (lunarMonth < 12) {
            val mLen = daysInHijriMonth(hijriYear, lunarMonth)
            if (remaining < mLen) break
            remaining -= mLen
            lunarMonth++
        }
        val lunarDay = remaining + 1

        return JavaneseHijriDate(
            gregorianYear = year,
            gregorianMonth = safeMonth,
            gregorianDay = safeDay,
            dayOfWeekIndex = dayOfWeekIdx,
            pasaranIndex = pasaranIdx,
            hijriYear = hijriYear,
            javaneseYear = hijriYear + 512,
            lunarMonth = lunarMonth,
            lunarDay = lunarDay
        )
    }

    fun formatFullGregorianHeader(year: Int, month: Int, day: Int, isEn: Boolean): String {
        val info = computeDateInfo(year, month, day)
        val dayName = if (isEn) DAY_NAMES_EN[info.dayOfWeekIndex] else DAY_NAMES_ID[info.dayOfWeekIndex]
        val monthName = if (isEn) MONTH_NAMES_EN[month - 1] else MONTH_NAMES_ID[month - 1]
        return "$dayName, $day $monthName $year"
    }

    fun formatCompactDateId(dateKey: String, isEn: Boolean = false): String {
        val (y, m, d) = parseDateKey(dateKey) ?: return dateKey
        val mShort = MONTH_SHORT_ID.getOrElse(m - 1) { m.toString() }
        return if (isEn) {
            val enMonths = listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")
            "$d ${enMonths[m - 1]} $y"
        } else {
            "$d $mShort $y"
        }
    }

    fun formatMonthYearTitle(year: Int, month: Int, isEn: Boolean): String {
        val name = if (isEn) MONTH_NAMES_EN[month - 1] else MONTH_NAMES_ID[month - 1]
        return "$name $year"
    }

    fun formatJavaneseMonthSpan(year: Int, month: Int): String {
        val first = computeDateInfo(year, month, 1)
        val lastDay = daysInGregorianMonth(year, month)
        val last = computeDateInfo(year, month, lastDay)
        return when {
            first.javaneseYear == last.javaneseYear && first.lunarMonth == last.lunarMonth ->
                "${first.javaneseMonthName} ${first.javaneseYear}"
            first.javaneseYear == last.javaneseYear ->
                "${first.javaneseMonthName} - ${last.javaneseMonthName} ${last.javaneseYear}"
            else ->
                "${first.javaneseMonthName} ${first.javaneseYear} - ${last.javaneseMonthName} ${last.javaneseYear}"
        }
    }

    fun formatHijriMonthSpan(year: Int, month: Int): String {
        val first = computeDateInfo(year, month, 1)
        val lastDay = daysInGregorianMonth(year, month)
        val last = computeDateInfo(year, month, lastDay)
        return when {
            first.hijriYear == last.hijriYear && first.lunarMonth == last.lunarMonth ->
                "${first.hijriMonthName} ${first.hijriYear} H"
            first.hijriYear == last.hijriYear ->
                "${first.hijriMonthName} - ${last.hijriMonthName} ${last.hijriYear} H"
            else ->
                "${first.hijriMonthName} ${first.hijriYear} - ${last.hijriMonthName} ${last.hijriYear} H"
        }
    }

    fun buildMonthGridCells(
        year: Int,
        month: Int,
        today: Triple<Int, Int, Int>,
        holidaysForGrid: Map<String, List<IndonesianHoliday>>
    ): List<CalendarDayCell> {
        val firstInfo = computeDateInfo(year, month, 1)
        val leadingDays = firstInfo.dayOfWeekIndex // 0 = Minggu
        val daysInCurrent = daysInGregorianMonth(year, month)

        val prevYear = if (month == 1) year - 1 else year
        val prevMonth = if (month == 1) 12 else month - 1
        val daysInPrev = daysInGregorianMonth(prevYear, prevMonth)

        val nextYear = if (month == 12) year + 1 else year
        val nextMonth = if (month == 12) 1 else month + 1

        val totalCells = if (leadingDays + daysInCurrent > 35) 42 else 35
        val cells = ArrayList<CalendarDayCell>(totalCells)

        for (slot in 0 until totalCells) {
            val (cellY, cellM, cellD, inCur) = when {
                slot < leadingDays -> {
                    val d = daysInPrev - leadingDays + slot + 1
                    Quad(prevYear, prevMonth, d, false)
                }
                slot < leadingDays + daysInCurrent -> {
                    val d = slot - leadingDays + 1
                    Quad(year, month, d, true)
                }
                else -> {
                    val d = slot - (leadingDays + daysInCurrent) + 1
                    Quad(nextYear, nextMonth, d, false)
                }
            }
            val key = dateKey(cellY, cellM, cellD)
            val info = computeDateInfo(cellY, cellM, cellD)
            val isToday = cellY == today.first && cellM == today.second && cellD == today.third
            cells.add(
                CalendarDayCell(
                    dateKey = key,
                    year = cellY,
                    month = cellM,
                    day = cellD,
                    isCurrentMonth = inCur,
                    isToday = isToday,
                    info = info,
                    holidays = holidaysForGrid[key].orEmpty()
                )
            )
        }
        return cells
    }

    private data class Quad(val y: Int, val m: Int, val d: Int, val inCur: Boolean)

    fun holidaysForYear(context: Context?, year: Int): List<IndonesianHoliday> {
        val cachedRemote = if (context != null) loadCachedRemoteHolidays(context, year) else emptyList()
        val builtIn = builtInHolidaysForYear(year)
        val mergedByKeyTitle = LinkedHashMap<String, IndonesianHoliday>()

        if (cachedRemote.isNotEmpty()) {
            cachedRemote.forEach { h ->
                mergedByKeyTitle["${h.dateKey}|${h.title.lowercase(Locale.ROOT)}"] = h
            }
        }
        builtIn.forEach { h ->
            val key = "${h.dateKey}|${h.title.lowercase(Locale.ROOT)}"
            if (!mergedByKeyTitle.containsKey(key)) {
                // Keep peringatan + SKB overrides cleanly without duplicating the same holiday date/type
                val sameDateHoliday = mergedByKeyTitle.values.any {
                    it.dateKey == h.dateKey && it.type == h.type && h.type != HolidayType.PERINGATAN
                }
                if (!sameDateHoliday) {
                    mergedByKeyTitle[key] = h
                }
            }
        }

        return mergedByKeyTitle.values.sortedWith(
            compareBy<IndonesianHoliday> { it.dateKey }.thenBy { it.type.ordinal }
        )
    }

    fun holidaysForMonth(context: Context?, year: Int, month: Int): List<IndonesianHoliday> {
        return holidaysForYear(context, year).filter { it.month == month }
    }

    fun hasCachedRemoteHolidays(context: Context, year: Int): Boolean {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        return !prefs.getString("$KEY_YEAR_PREFIX$year", null).isNullOrBlank()
    }

    private fun loadCachedRemoteHolidays(context: Context, year: Int): List<IndonesianHoliday> {
        val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
        val raw = prefs.getString("$KEY_YEAR_PREFIX$year", null) ?: return emptyList()
        return parseHolidayJsonArray(raw, year)
    }

    suspend fun refreshRemoteHolidaysForYear(context: Context, year: Int): Result<Int> =
        withContext(Dispatchers.IO) {
            runCatching {
                val client = OkHttpClient.Builder()
                    .connectTimeout(10, TimeUnit.SECONDS)
                    .readTimeout(12, TimeUnit.SECONDS)
                    .build()

                val urls = listOf(
                    "https://api-harilibur.vercel.app/api?year=$year",
                    "https://dayoffapi.vercel.app/api?year=$year"
                )
                var parsedList: List<IndonesianHoliday> = emptyList()
                var rawPayload = ""

                for (url in urls) {
                    val req = Request.Builder().url(url).get().build()
                    val attempt = runCatching {
                        client.newCall(req).execute().use { resp ->
                            if (!resp.isSuccessful) return@use null
                            resp.body?.string().orEmpty()
                        }
                    }.getOrNull()
                    if (!attempt.isNullOrBlank()) {
                        val candidate = parseExternalApiJson(attempt, year)
                        if (candidate.isNotEmpty()) {
                            parsedList = candidate
                            rawPayload = serializeHolidayList(candidate)
                            break
                        }
                    }
                }

                if (parsedList.isEmpty()) {
                    // Fallback aman ke database lokal built-in jika sedang offline/API tidak terjangkau
                    return@runCatching builtInHolidaysForYear(year).size
                }

                val prefs = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)
                prefs.edit()
                    .putString("$KEY_YEAR_PREFIX$year", rawPayload)
                    .putLong("$KEY_UPDATED_PREFIX$year", System.currentTimeMillis())
                    .apply()
                parsedList.size
            }
        }

    private fun serializeHolidayList(list: List<IndonesianHoliday>): String {
        val arr = JSONArray()
        list.forEach { item ->
            arr.put(
                org.json.JSONObject()
                    .put("dateKey", item.dateKey)
                    .put("title", item.title)
                    .put("type", item.type.name)
            )
        }
        return arr.toString()
    }

    private fun parseHolidayJsonArray(raw: String, expectedYear: Int): List<IndonesianHoliday> {
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val key = obj.optString("dateKey", "").trim()
                    val (y, m, d) = parseDateKey(key) ?: continue
                    if (y != expectedYear) continue
                    val title = obj.optString("title", "").trim()
                    if (title.isBlank()) continue
                    val type = runCatching {
                        HolidayType.valueOf(obj.optString("type", HolidayType.LIBUR_NASIONAL.name))
                    }.getOrDefault(HolidayType.LIBUR_NASIONAL)
                    add(IndonesianHoliday(dateKey = key, year = y, month = m, day = d, title = title, type = type))
                }
            }
        }.getOrDefault(emptyList())
    }

    private fun parseExternalApiJson(raw: String, expectedYear: Int): List<IndonesianHoliday> {
        return runCatching {
            val arr = JSONArray(raw)
            buildList {
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    val rawDate = obj.optString("holiday_date", obj.optString("tanggal", "")).trim()
                    val title = obj.optString("holiday_name", obj.optString("keterangan", "")).trim()
                    if (rawDate.isBlank() || title.isBlank()) continue
                    val normParts = rawDate.split("-")
                    if (normParts.size != 3) continue
                    val y = normParts[0].toIntOrNull() ?: continue
                    val m = normParts[1].toIntOrNull() ?: continue
                    val d = normParts[2].toIntOrNull() ?: continue
                    if (y != expectedYear || m !in 1..12 || d !in 1..31) continue
                    val isNational = obj.optBoolean("is_national_holiday", !obj.optBoolean("is_cuti", false))
                    val type = when {
                        title.contains("cuti bersama", ignoreCase = true) || obj.optBoolean("is_cuti", false) ->
                            HolidayType.CUTI_BERSAMA
                        isNational -> HolidayType.LIBUR_NASIONAL
                        else -> HolidayType.PERINGATAN
                    }
                    add(
                        IndonesianHoliday(
                            dateKey = dateKey(y, m, d),
                            year = y,
                            month = m,
                            day = d,
                            title = title,
                            type = type
                        )
                    )
                }
            }
        }.getOrDefault(emptyList())
    }

    fun builtInHolidaysForYear(year: Int): List<IndonesianHoliday> {
        val list = mutableListOf<IndonesianHoliday>()
        fun add(m: Int, d: Int, title: String, type: HolidayType) {
            if (m in 1..12 && d in 1..daysInGregorianMonth(year, m)) {
                list.add(
                    IndonesianHoliday(
                        dateKey = dateKey(year, m, d),
                        year = year,
                        month = m,
                        day = d,
                        title = title,
                        type = type
                    )
                )
            }
        }

        // Hari Libur Nasional Tetap (Fixed Gregorian dates)
        add(1, 1, "Tahun Baru Masehi $year", HolidayType.LIBUR_NASIONAL)
        add(5, 1, "Hari Buruh Internasional", HolidayType.LIBUR_NASIONAL)
        add(6, 1, "Hari Lahir Pancasila", HolidayType.LIBUR_NASIONAL)
        add(8, 17, "Hari Kemerdekaan RI", HolidayType.LIBUR_NASIONAL)
        add(12, 25, "Hari Raya Natal", HolidayType.LIBUR_NASIONAL)

        // Hari Peringatan Nasional (Edukasi & Kebangsaan)
        add(4, 21, "Hari Kartini", HolidayType.PERINGATAN)
        add(5, 2, "Hari Pendidikan Nasional", HolidayType.PERINGATAN)
        add(5, 20, "Hari Kebangkitan Nasional", HolidayType.PERINGATAN)
        add(7, 23, "Hari Anak Nasional", HolidayType.PERINGATAN)
        add(10, 1, "Hari Kesaktian Pancasila", HolidayType.PERINGATAN)
        add(10, 2, "Hari Batik Nasional", HolidayType.PERINGATAN)
        add(10, 22, "Hari Santri Nasional", HolidayType.PERINGATAN)
        add(10, 28, "Hari Sumpah Pemuda", HolidayType.PERINGATAN)
        add(11, 10, "Hari Pahlawan", HolidayType.PERINGATAN)
        add(11, 25, "Hari Guru Nasional", HolidayType.PERINGATAN)
        add(12, 22, "Hari Ibu Nasional", HolidayType.PERINGATAN)

        // Kalender SKB 3 Menteri Resmi (2024 - 2028)
        when (year) {
            2024 -> {
                add(2, 8, "Isra Mikraj Nabi Muhammad SAW", HolidayType.LIBUR_NASIONAL)
                add(2, 9, "Cuti Bersama Tahun Baru Imlek", HolidayType.CUTI_BERSAMA)
                add(2, 10, "Tahun Baru Imlek 2575 Kongzili", HolidayType.LIBUR_NASIONAL)
                add(3, 11, "Hari Suci Nyepi Tahun Baru Saka 1946", HolidayType.LIBUR_NASIONAL)
                add(3, 12, "Cuti Bersama Hari Suci Nyepi", HolidayType.CUTI_BERSAMA)
                add(3, 29, "Wafat Yesus Kristus", HolidayType.LIBUR_NASIONAL)
                add(3, 31, "Kebangkitan Yesus Kristus (Paskah)", HolidayType.LIBUR_NASIONAL)
                add(4, 8, "Cuti Bersama Hari Raya Idulfitri 1445 H", HolidayType.CUTI_BERSAMA)
                add(4, 9, "Cuti Bersama Hari Raya Idulfitri 1445 H", HolidayType.CUTI_BERSAMA)
                add(4, 10, "Hari Raya Idulfitri 1445 H", HolidayType.LIBUR_NASIONAL)
                add(4, 11, "Hari Raya Idulfitri 1445 H", HolidayType.LIBUR_NASIONAL)
                add(4, 12, "Cuti Bersama Hari Raya Idulfitri 1445 H", HolidayType.CUTI_BERSAMA)
                add(4, 15, "Cuti Bersama Hari Raya Idulfitri 1445 H", HolidayType.CUTI_BERSAMA)
                add(5, 9, "Kenaikan Yesus Kristus", HolidayType.LIBUR_NASIONAL)
                add(5, 10, "Cuti Bersama Kenaikan Yesus Kristus", HolidayType.CUTI_BERSAMA)
                add(5, 23, "Hari Raya Waisak 2568 BE", HolidayType.LIBUR_NASIONAL)
                add(5, 24, "Cuti Bersama Hari Raya Waisak", HolidayType.CUTI_BERSAMA)
                add(6, 17, "Hari Raya Iduladha 1445 H", HolidayType.LIBUR_NASIONAL)
                add(6, 18, "Cuti Bersama Hari Raya Iduladha 1445 H", HolidayType.CUTI_BERSAMA)
                add(7, 7, "1 Muharram Tahun Baru Islam 1446 H", HolidayType.LIBUR_NASIONAL)
                add(9, 16, "Maulid Nabi Muhammad SAW", HolidayType.LIBUR_NASIONAL)
                add(12, 26, "Cuti Bersama Hari Raya Natal", HolidayType.CUTI_BERSAMA)
            }
            2025 -> {
                add(1, 27, "Isra Mikraj Nabi Muhammad SAW", HolidayType.LIBUR_NASIONAL)
                add(1, 28, "Cuti Bersama Tahun Baru Imlek 2576", HolidayType.CUTI_BERSAMA)
                add(1, 29, "Tahun Baru Imlek 2576 Kongzili", HolidayType.LIBUR_NASIONAL)
                add(3, 28, "Cuti Bersama Hari Suci Nyepi", HolidayType.CUTI_BERSAMA)
                add(3, 29, "Hari Suci Nyepi Tahun Baru Saka 1947", HolidayType.LIBUR_NASIONAL)
                add(3, 31, "Hari Raya Idulfitri 1446 H", HolidayType.LIBUR_NASIONAL)
                add(4, 1, "Hari Raya Idulfitri 1446 H", HolidayType.LIBUR_NASIONAL)
                add(4, 2, "Cuti Bersama Idulfitri 1446 H", HolidayType.CUTI_BERSAMA)
                add(4, 3, "Cuti Bersama Idulfitri 1446 H", HolidayType.CUTI_BERSAMA)
                add(4, 4, "Cuti Bersama Idulfitri 1446 H", HolidayType.CUTI_BERSAMA)
                add(4, 7, "Cuti Bersama Idulfitri 1446 H", HolidayType.CUTI_BERSAMA)
                add(4, 18, "Wafat Yesus Kristus", HolidayType.LIBUR_NASIONAL)
                add(4, 20, "Kebangkitan Yesus Kristus (Paskah)", HolidayType.LIBUR_NASIONAL)
                add(5, 12, "Hari Raya Waisak 2569 BE", HolidayType.LIBUR_NASIONAL)
                add(5, 13, "Cuti Bersama Hari Raya Waisak", HolidayType.CUTI_BERSAMA)
                add(5, 29, "Kenaikan Yesus Kristus", HolidayType.LIBUR_NASIONAL)
                add(5, 30, "Cuti Bersama Kenaikan Yesus Kristus", HolidayType.CUTI_BERSAMA)
                add(6, 6, "Hari Raya Iduladha 1446 H", HolidayType.LIBUR_NASIONAL)
                add(6, 9, "Cuti Bersama Iduladha 1446 H", HolidayType.CUTI_BERSAMA)
                add(6, 27, "1 Muharram Tahun Baru Islam 1447 H", HolidayType.LIBUR_NASIONAL)
                add(9, 5, "Maulid Nabi Muhammad SAW", HolidayType.LIBUR_NASIONAL)
                add(12, 26, "Cuti Bersama Hari Raya Natal", HolidayType.CUTI_BERSAMA)
            }
            2026 -> {
                add(1, 16, "Isra Mikraj Nabi Muhammad SAW", HolidayType.LIBUR_NASIONAL)
                add(2, 16, "Cuti Bersama Tahun Baru Imlek 2577", HolidayType.CUTI_BERSAMA)
                add(2, 17, "Tahun Baru Imlek 2577 Kongzili", HolidayType.LIBUR_NASIONAL)
                add(3, 18, "Cuti Bersama Hari Suci Nyepi", HolidayType.CUTI_BERSAMA)
                add(3, 19, "Hari Suci Nyepi Tahun Baru Saka 1948", HolidayType.LIBUR_NASIONAL)
                add(3, 20, "Cuti Bersama Idulfitri 1447 H", HolidayType.CUTI_BERSAMA)
                add(3, 21, "Hari Raya Idulfitri 1447 H", HolidayType.LIBUR_NASIONAL)
                add(3, 22, "Hari Raya Idulfitri 1447 H", HolidayType.LIBUR_NASIONAL)
                add(3, 23, "Cuti Bersama Idulfitri 1447 H", HolidayType.CUTI_BERSAMA)
                add(3, 24, "Cuti Bersama Idulfitri 1447 H", HolidayType.CUTI_BERSAMA)
                add(4, 3, "Wafat Yesus Kristus", HolidayType.LIBUR_NASIONAL)
                add(4, 5, "Kebangkitan Yesus Kristus (Paskah)", HolidayType.LIBUR_NASIONAL)
                add(5, 14, "Kenaikan Yesus Kristus", HolidayType.LIBUR_NASIONAL)
                add(5, 15, "Cuti Bersama Kenaikan Yesus Kristus", HolidayType.CUTI_BERSAMA)
                add(5, 27, "Hari Raya Iduladha 1447 H", HolidayType.LIBUR_NASIONAL)
                add(5, 28, "Cuti Bersama Iduladha 1447 H", HolidayType.CUTI_BERSAMA)
                add(5, 31, "Hari Raya Waisak 2570 BE", HolidayType.LIBUR_NASIONAL)
                add(6, 16, "1 Muharram Tahun Baru Islam 1448 H", HolidayType.LIBUR_NASIONAL)
                add(8, 25, "Maulid Nabi Muhammad SAW", HolidayType.LIBUR_NASIONAL)
                add(12, 24, "Cuti Bersama Hari Raya Natal", HolidayType.CUTI_BERSAMA)
            }
            2027 -> {
                add(1, 5, "Isra Mikraj Nabi Muhammad SAW", HolidayType.LIBUR_NASIONAL)
                add(2, 6, "Tahun Baru Imlek 2578 Kongzili", HolidayType.LIBUR_NASIONAL)
                add(3, 8, "Hari Suci Nyepi Tahun Baru Saka 1949", HolidayType.LIBUR_NASIONAL)
                add(3, 10, "Hari Raya Idulfitri 1448 H", HolidayType.LIBUR_NASIONAL)
                add(3, 11, "Hari Raya Idulfitri 1448 H", HolidayType.LIBUR_NASIONAL)
                add(3, 26, "Wafat Yesus Kristus", HolidayType.LIBUR_NASIONAL)
                add(3, 28, "Kebangkitan Yesus Kristus (Paskah)", HolidayType.LIBUR_NASIONAL)
                add(5, 6, "Kenaikan Yesus Kristus", HolidayType.LIBUR_NASIONAL)
                add(5, 17, "Hari Raya Iduladha 1448 H", HolidayType.LIBUR_NASIONAL)
                add(5, 20, "Hari Raya Waisak 2571 BE", HolidayType.LIBUR_NASIONAL)
                add(6, 6, "1 Muharram Tahun Baru Islam 1449 H", HolidayType.LIBUR_NASIONAL)
                add(8, 15, "Maulid Nabi Muhammad SAW", HolidayType.LIBUR_NASIONAL)
            }
            2028 -> {
                add(1, 26, "Tahun Baru Imlek 2579 Kongzili", HolidayType.LIBUR_NASIONAL)
                add(2, 27, "Hari Raya Idulfitri 1449 H", HolidayType.LIBUR_NASIONAL)
                add(2, 28, "Hari Raya Idulfitri 1449 H", HolidayType.LIBUR_NASIONAL)
                add(3, 26, "Hari Suci Nyepi Tahun Baru Saka 1950", HolidayType.LIBUR_NASIONAL)
                add(4, 14, "Wafat Yesus Kristus", HolidayType.LIBUR_NASIONAL)
                add(4, 16, "Kebangkitan Yesus Kristus (Paskah)", HolidayType.LIBUR_NASIONAL)
                add(5, 5, "Hari Raya Iduladha 1449 H", HolidayType.LIBUR_NASIONAL)
                add(5, 9, "Hari Raya Waisak 2572 BE", HolidayType.LIBUR_NASIONAL)
                add(5, 25, "1 Muharram Tahun Baru Islam 1450 H", HolidayType.LIBUR_NASIONAL)
                add(5, 25, "Kenaikan Yesus Kristus", HolidayType.LIBUR_NASIONAL)
                add(8, 3, "Maulid Nabi Muhammad SAW", HolidayType.LIBUR_NASIONAL)
                add(12, 14, "Isra Mikraj Nabi Muhammad SAW", HolidayType.LIBUR_NASIONAL)
            }
            else -> {
                // Untuk tahun lain di luar 2024-2028, tambahkan hari besar Islam & Paskah hasil perhitungan astronomis/kalender
                addDynamicLunarAndEasterHolidays(year, ::add)
            }
        }

        return list.sortedWith(compareBy<IndonesianHoliday> { it.dateKey }.thenBy { it.type.ordinal })
    }

    private fun addDynamicLunarAndEasterHolidays(
        year: Int,
        add: (Int, Int, String, HolidayType) -> Unit
    ) {
        // Hitung Paskah (Anonymous Gregorian algorithm) -> Wafat & Kenaikan Yesus Kristus
        val a = year % 19
        val b = year / 100
        val c = year % 100
        val d = b / 4
        val e = b % 4
        val f = (b + 8) / 25
        val g = (b - f + 1) / 3
        val h = (19 * a + b - d - g + 15) % 30
        val i = c / 4
        val k = c % 4
        val l = (32 + 2 * e + 2 * i - h - k) % 7
        val m = (a + 11 * h + 22 * l) / 451
        val easterMonth = (h + l - 7 * m + 114) / 31
        val easterDay = ((h + l - 7 * m + 114) % 31) + 1
        val easterEpoch = daysFromCivil(year, easterMonth, easterDay)
        val (gfY, gfM, gfD) = civilFromDays(easterEpoch - 2L)
        if (gfY == year) add(gfM, gfD, "Wafat Yesus Kristus", HolidayType.LIBUR_NASIONAL)
        add(easterMonth, easterDay, "Kebangkitan Yesus Kristus (Paskah)", HolidayType.LIBUR_NASIONAL)
        val (ascY, ascM, ascD) = civilFromDays(easterEpoch + 39L)
        if (ascY == year) add(ascM, ascD, "Kenaikan Yesus Kristus", HolidayType.LIBUR_NASIONAL)

        // Hari besar Islam dari perhitungan Hijriyah/Jawa di tahun Masehi ini
        val startEpoch = daysFromCivil(year, 1, 1)
        val endEpoch = daysFromCivil(year, 12, 31)
        var cursor = startEpoch
        while (cursor <= endEpoch) {
            val (gy, gm, gd) = civilFromDays(cursor)
            val info = computeDateInfo(gy, gm, gd)
            when {
                info.lunarMonth == 1 && info.lunarDay == 1 ->
                    add(gm, gd, "1 Muharram Tahun Baru Islam ${info.hijriYear} H", HolidayType.LIBUR_NASIONAL)
                info.lunarMonth == 3 && info.lunarDay == 12 ->
                    add(gm, gd, "Maulid Nabi Muhammad SAW", HolidayType.LIBUR_NASIONAL)
                info.lunarMonth == 7 && info.lunarDay == 27 ->
                    add(gm, gd, "Isra Mikraj Nabi Muhammad SAW", HolidayType.LIBUR_NASIONAL)
                info.lunarMonth == 10 && info.lunarDay == 1 ->
                    add(gm, gd, "Hari Raya Idulfitri ${info.hijriYear} H", HolidayType.LIBUR_NASIONAL)
                info.lunarMonth == 10 && info.lunarDay == 2 ->
                    add(gm, gd, "Hari Raya Idulfitri ${info.hijriYear} H", HolidayType.LIBUR_NASIONAL)
                info.lunarMonth == 12 && info.lunarDay == 10 ->
                    add(gm, gd, "Hari Raya Iduladha ${info.hijriYear} H", HolidayType.LIBUR_NASIONAL)
            }
            cursor++
        }
    }
}
