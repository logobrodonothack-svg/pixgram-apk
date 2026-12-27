package com.example.data.model

import kotlin.math.floor

enum class CivilCalendarSystem(val label: String, val shortLabel: String) {
    JULIAN("Julian (Historical)", "Julian"),
    GREGORIAN("Gregorian (Proleptic)", "Gregorian")
}

enum class HijriCalendarMode {
    ISLAMIC_309_AH,
    CIVIL_0921_0922
}

data class CivilDate(
    val year: Int,
    val monthOneBased: Int,
    val day: Int
)

data class HijriYearMonthCalendar(
    val hijriYear: Int,
    val hijriMonthOneBased: Int,
    val calendarSystem: CivilCalendarSystem,
    val days: List<HijriCalendarDay>,
    val leadingEmptyCells: Int
) {
    val meta: HijriMonthMeta get() = hijriMonthMeta(hijriMonthOneBased)
    val title: String get() = "${meta.englishName} $hijriYear AH"
    val arabicTitle: String get() = "${meta.arabicName} $hijriYear هـ"
    val chipLabel: String get() = "${meta.shortName}"
    val lengthDays: Int get() = days.size
    val firstDay: HijriCalendarDay get() = days.first()
    val lastDay: HijriCalendarDay get() = days.last()

    val civilSpanLabel: String
        get() = "${firstDay.formatCivilShort()} – ${lastDay.formatCivilShort()}"

    fun formatShareSummary(): String = buildString {
        appendLine("309 AH Islamic Calendar • $title (${meta.arabicName})")
        appendLine("Calendar: ${calendarSystem.label} • $lengthDays days")
        appendLine("Dates: $civilSpanLabel")
        appendLine("1st day: 1 ${meta.englishName} $hijriYear AH = ${firstDay.formatCivilShort()} (${firstDay.weekdayName})")
        val occasions = days.filter { it.occasionLabel != null }
        if (occasions.isNotEmpty()) {
            appendLine("Notable dates:")
            occasions.forEach { day ->
                appendLine("• ${day.hijriDate.formatFull()}: ${day.occasionLabel} (${day.formatCivilShort()})")
            }
        }
    }.trim()
}

data class HijriYearCalendar(
    val hijriYear: Int,
    val calendarSystem: CivilCalendarSystem,
    val isLeapYear: Boolean,
    val months: List<HijriYearMonthCalendar>
) {
    val title: String get() = "$hijriYear AH Islamic Calendar"
    val totalDays: Int get() = months.sumOf { it.lengthDays }
    val firstDay: HijriCalendarDay get() = months.first().firstDay
    val lastDay: HijriCalendarDay get() = months.last().lastDay
    val civilSpanLabel: String get() = "${firstDay.formatCivilShort()} – ${lastDay.formatCivilShort()}"

    fun formatShareReport(): String = buildString {
        appendLine("$title (${if (isLeapYear) "Leap" else "Common"} year • $totalDays days)")
        appendLine("Calendar: ${calendarSystem.label} • Civil tabular Islamic (Kuwaiti)")
        appendLine("Span: $civilSpanLabel")
        appendLine()
        months.forEach { month ->
            appendLine(
                "${month.hijriMonthOneBased}. ${month.meta.englishName} (${month.lengthDays}d): " +
                    "${month.firstDay.formatCivilShort()} – ${month.lastDay.formatCivilShort()}"
            )
        }
    }.trim()
}

data class HijriMonthMeta(
    val numberOneBased: Int,
    val englishName: String,
    val shortName: String,
    val arabicName: String
)

data class HijriDate(
    val year: Int,
    val monthOneBased: Int,
    val day: Int,
    val julianDayNumber: Int
) {
    private val meta: HijriMonthMeta
        get() = hijriMonthMeta(monthOneBased)

    val monthName: String get() = meta.englishName
    val monthShortName: String get() = meta.shortName
    val monthArabicName: String get() = meta.arabicName

    fun formatFull(): String = "$day $monthName $year AH"

    fun formatCompact(): String = "$day $monthShortName $year"

    fun formatArabicSubtitle(): String = "$day $monthArabicName $year هـ"
}

data class HijriCalendarDay(
    val civilYear: Int,
    val civilMonthOneBased: Int,
    val civilDay: Int,
    val dayOfWeekSunZero: Int,
    val julianDayNumber: Int,
    val hijriDate: HijriDate,
    val isHijriMonthStart: Boolean,
    val occasionLabel: String?
) {
    val weekdayName: String get() = weekdayNamesFull[dayOfWeekSunZero]
    val weekdayShort: String get() = weekdayNamesShort[dayOfWeekSunZero]

    fun formatCivilFull(): String {
        val monthName = civilMonthNamesFull[civilMonthOneBased - 1]
        val paddedYear = civilYear.toString().padStart(4, '0')
        return "$civilDay $monthName $paddedYear"
    }

    fun formatCivilShort(): String {
        val monthShort = civilMonthNamesShort[civilMonthOneBased - 1]
        val paddedYear = civilYear.toString().padStart(4, '0')
        return "$civilDay $monthShort $paddedYear"
    }
}

data class HijriMonthCalendar(
    val civilYear: Int,
    val civilMonthOneBased: Int,
    val calendarSystem: CivilCalendarSystem,
    val days: List<HijriCalendarDay>,
    val leadingEmptyCells: Int
) {
    val civilMonthName: String get() = civilMonthNamesFull[civilMonthOneBased - 1]
    val civilMonthShort: String get() = civilMonthNamesShort[civilMonthOneBased - 1]
    val paddedYear: String get() = civilYear.toString().padStart(4, '0')
    val title: String get() = "$civilMonthName $paddedYear Calendar"
    val chipLabel: String get() = "$civilMonthShort $paddedYear"
    val firstDay: HijriCalendarDay get() = days.first()
    val firstDayLabel: String get() = firstDay.formatCivilShort()

    val hijriSpanLabel: String
        get() {
            val start = days.first().hijriDate
            val end = days.last().hijriDate
            return when {
                start.year == end.year && start.monthOneBased == end.monthOneBased ->
                    "${start.monthName} ${start.year} AH"
                start.year == end.year ->
                    "${start.monthName} – ${end.monthName} ${start.year} AH"
                else ->
                    "${start.monthShortName} ${start.year} – ${end.monthShortName} ${end.year} AH"
            }
        }

    fun formatShareSummary(): String = buildString {
        appendLine("Hijri Date • $title (${calendarSystem.label})")
        appendLine("1st of month: ${firstDay.formatCivilShort()} = ${firstDay.hijriDate.formatFull()} (${firstDay.weekdayName})")
        appendLine("Hijri span: $hijriSpanLabel")
        val occasions = days.filter { it.occasionLabel != null }
        if (occasions.isNotEmpty()) {
            appendLine("Notable dates:")
            occasions.forEach { day ->
                appendLine("• ${day.formatCivilShort()}: ${day.occasionLabel} (${day.hijriDate.formatFull()})")
            }
        }
    }.trim()
}

private val hijriMonths = listOf(
    HijriMonthMeta(1, "Muharram", "Muh", "محرم"),
    HijriMonthMeta(2, "Safar", "Saf", "صفر"),
    HijriMonthMeta(3, "Rabi' al-Awwal", "Rab I", "ربيع الأول"),
    HijriMonthMeta(4, "Rabi' al-Thani", "Rab II", "ربيع الثاني"),
    HijriMonthMeta(5, "Jumada al-Ula", "Jum I", "جمادى الأولى"),
    HijriMonthMeta(6, "Jumada al-Thani", "Jum II", "جمادى الآخرة"),
    HijriMonthMeta(7, "Rajab", "Raj", "رجب"),
    HijriMonthMeta(8, "Sha'ban", "Sha", "شعبان"),
    HijriMonthMeta(9, "Ramadan", "Ram", "رمضان"),
    HijriMonthMeta(10, "Shawwal", "Shw", "شوال"),
    HijriMonthMeta(11, "Dhu al-Qi'dah", "Dhu Q", "ذو القعدة"),
    HijriMonthMeta(12, "Dhu al-Hijjah", "Dhu H", "ذو الحجة")
)

private val civilMonthNamesFull = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December"
)

private val civilMonthNamesShort = listOf(
    "Jan", "Feb", "Mar", "Apr", "May", "Jun",
    "Jul", "Aug", "Sept", "Oct", "Nov", "Dec"
)

private val weekdayNamesFull = listOf(
    "Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday"
)

private val weekdayNamesShort = listOf(
    "Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat"
)

val REQUESTED_HIJRI_MONTH_SPECS: List<Pair<Int, Int>> = listOf(
    921 to 9,
    921 to 10,
    921 to 11,
    921 to 12,
    922 to 1,
    922 to 2,
    922 to 3,
    922 to 4
)

fun hijriMonthMeta(monthOneBased: Int): HijriMonthMeta {
    val idx = (monthOneBased - 1).coerceIn(0, 11)
    return hijriMonths[idx]
}

object HijriCalendarConverter {
    // Kuwaiti / civil tabular Islamic calendar epoch matching HolidayCountdown.kt
    // (1 Muharram 1 AH = 16 July 622 CE Julian = JDN 1948440)
    private const val ISLAMIC_EPOCH_JDN = 1948440

    fun isLeapYear(year: Int, system: CivilCalendarSystem): Boolean = when (system) {
        CivilCalendarSystem.JULIAN -> year % 4 == 0
        CivilCalendarSystem.GREGORIAN -> (year % 4 == 0 && year % 100 != 0) || (year % 400 == 0)
    }

    fun daysInCivilMonth(year: Int, monthOneBased: Int, system: CivilCalendarSystem): Int {
        return when (monthOneBased) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isLeapYear(year, system)) 29 else 28
            else -> 30
        }
    }

    fun toJulianDay(
        year: Int,
        monthOneBased: Int,
        dayOfMonth: Int,
        system: CivilCalendarSystem
    ): Int {
        val a = (14 - monthOneBased) / 12
        val y = year + 4800 - a
        val m = monthOneBased + 12 * a - 3
        return when (system) {
            CivilCalendarSystem.JULIAN ->
                dayOfMonth + (153 * m + 2) / 5 + 365 * y + y / 4 - 32083
            CivilCalendarSystem.GREGORIAN ->
                dayOfMonth + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
        }
    }

    fun dayOfWeekSunZero(jdn: Int): Int {
        // JDN 0 is Monday; (jdn + 1) % 7 maps Sunday -> 0, Monday -> 1, ..., Saturday -> 6
        return ((jdn + 1) % 7 + 7) % 7
    }

    fun jdnToCivil(jdn: Int, system: CivilCalendarSystem): CivilDate {
        val b: Int
        val c: Int
        when (system) {
            CivilCalendarSystem.JULIAN -> {
                b = 0
                c = jdn + 32082
            }
            CivilCalendarSystem.GREGORIAN -> {
                val a = jdn + 32044
                b = (4 * a + 3) / 146097
                c = a - (146097 * b) / 4
            }
        }
        val d = (4 * c + 3) / 1461
        val e = c - (1461 * d) / 4
        val m = (5 * e + 2) / 153
        val day = e - (153 * m + 2) / 5 + 1
        val month = m + 3 - 12 * (m / 10)
        val year = 100 * b + d - 4800 + (m / 10)
        return CivilDate(year = year, monthOneBased = month, day = day)
    }

    fun hijriYearStartJdn(hijriYear: Int): Int {
        return ISLAMIC_EPOCH_JDN + (hijriYear - 1) * 354 + floor((3 + 11 * hijriYear) / 30.0).toInt()
    }

    fun isHijriLeapYear(hijriYear: Int): Boolean {
        return ((11 * hijriYear + 14) % 30 + 30) % 30 < 11
    }

    fun hijriMonthLength(hijriYear: Int, monthOneBased: Int): Int {
        return when {
            monthOneBased == 12 && isHijriLeapYear(hijriYear) -> 30
            monthOneBased % 2 == 1 -> 30
            else -> 29
        }
    }

    fun julianDayToHijri(jdn: Int): HijriDate {
        val daysSinceEpoch = jdn - ISLAMIC_EPOCH_JDN
        val cycleCount = floor(daysSinceEpoch / 10631.0).toInt()
        var approxYear = cycleCount * 30 + 1
        while (hijriYearStartJdn(approxYear + 1) <= jdn) {
            approxYear++
        }
        while (hijriYearStartJdn(approxYear) > jdn) {
            approxYear--
        }

        var remaining = jdn - hijriYearStartJdn(approxYear)
        var month = 1
        while (month < 12) {
            val len = hijriMonthLength(approxYear, month)
            if (remaining < len) break
            remaining -= len
            month++
        }
        val day = remaining + 1
        return HijriDate(
            year = approxYear,
            monthOneBased = month,
            day = day,
            julianDayNumber = jdn
        )
    }

    fun civilToHijri(
        year: Int,
        monthOneBased: Int,
        dayOfMonth: Int,
        system: CivilCalendarSystem = CivilCalendarSystem.JULIAN
    ): HijriDate {
        return julianDayToHijri(toJulianDay(year, monthOneBased, dayOfMonth, system))
    }

    fun occasionForHijriDate(date: HijriDate): String? = when (date.monthOneBased to date.day) {
        1 to 1 -> "Islamic New Year"
        1 to 10 -> "Day of Ashura"
        3 to 12 -> "Mawlid al-Nabi"
        7 to 27 -> "Isra' & Mi'raj"
        8 to 15 -> "Mid-Sha'ban"
        9 to 1 -> "First Day of Ramadan"
        9 to 27 -> "Laylat al-Qadr (obs.)"
        10 to 1 -> "Eid al-Fitr"
        12 to 9 -> "Day of Arafah"
        12 to 10 -> "Eid al-Adha"
        else -> null
    }

    fun buildMonthCalendar(
        civilYear: Int,
        civilMonthOneBased: Int,
        system: CivilCalendarSystem = CivilCalendarSystem.JULIAN
    ): HijriMonthCalendar {
        val totalDays = daysInCivilMonth(civilYear, civilMonthOneBased, system)
        val firstJdn = toJulianDay(civilYear, civilMonthOneBased, 1, system)
        val leadingEmpty = dayOfWeekSunZero(firstJdn)

        val days = (1..totalDays).map { dayOfMonth ->
            val jdn = firstJdn + (dayOfMonth - 1)
            val hijri = julianDayToHijri(jdn)
            HijriCalendarDay(
                civilYear = civilYear,
                civilMonthOneBased = civilMonthOneBased,
                civilDay = dayOfMonth,
                dayOfWeekSunZero = dayOfWeekSunZero(jdn),
                julianDayNumber = jdn,
                hijriDate = hijri,
                isHijriMonthStart = hijri.day == 1,
                occasionLabel = occasionForHijriDate(hijri)
            )
        }

        return HijriMonthCalendar(
            civilYear = civilYear,
            civilMonthOneBased = civilMonthOneBased,
            calendarSystem = system,
            days = days,
            leadingEmptyCells = leadingEmpty
        )
    }

    fun buildRequested0921To0922Months(
        system: CivilCalendarSystem = CivilCalendarSystem.JULIAN
    ): List<HijriMonthCalendar> = REQUESTED_HIJRI_MONTH_SPECS.map { (year, month) ->
        buildMonthCalendar(year, month, system)
    }

    fun buildHijriMonthCalendar(
        hijriYear: Int,
        hijriMonthOneBased: Int,
        system: CivilCalendarSystem = CivilCalendarSystem.JULIAN
    ): HijriYearMonthCalendar {
        val clampedMonth = hijriMonthOneBased.coerceIn(1, 12)
        val yearStartJdn = hijriYearStartJdn(hijriYear)
        var offsetDays = 0
        for (m in 1 until clampedMonth) {
            offsetDays += hijriMonthLength(hijriYear, m)
        }
        val monthStartJdn = yearStartJdn + offsetDays
        val length = hijriMonthLength(hijriYear, clampedMonth)
        val leadingEmpty = dayOfWeekSunZero(monthStartJdn)

        val days = (1..length).map { hijriDay ->
            val jdn = monthStartJdn + (hijriDay - 1)
            val civil = jdnToCivil(jdn, system)
            val hijri = HijriDate(
                year = hijriYear,
                monthOneBased = clampedMonth,
                day = hijriDay,
                julianDayNumber = jdn
            )
            HijriCalendarDay(
                civilYear = civil.year,
                civilMonthOneBased = civil.monthOneBased,
                civilDay = civil.day,
                dayOfWeekSunZero = dayOfWeekSunZero(jdn),
                julianDayNumber = jdn,
                hijriDate = hijri,
                isHijriMonthStart = hijriDay == 1,
                occasionLabel = occasionForHijriDate(hijri)
            )
        }

        return HijriYearMonthCalendar(
            hijriYear = hijriYear,
            hijriMonthOneBased = clampedMonth,
            calendarSystem = system,
            days = days,
            leadingEmptyCells = leadingEmpty
        )
    }

    fun buildHijriYearCalendar(
        hijriYear: Int = 309,
        system: CivilCalendarSystem = CivilCalendarSystem.JULIAN
    ): HijriYearCalendar {
        val months = (1..12).map { month ->
            buildHijriMonthCalendar(hijriYear, month, system)
        }
        return HijriYearCalendar(
            hijriYear = hijriYear,
            calendarSystem = system,
            isLeapYear = isHijriLeapYear(hijriYear),
            months = months
        )
    }

    fun formatIslamicYearReport(
        hijriYear: Int = 309,
        system: CivilCalendarSystem = CivilCalendarSystem.JULIAN
    ): String = buildHijriYearCalendar(hijriYear, system).formatShareReport()

    fun formatFullReport(system: CivilCalendarSystem = CivilCalendarSystem.JULIAN): String {
        val months = buildRequested0921To0922Months(system)
        return buildString {
            appendLine("Hijri Date Reference (Sep 0921 – Apr 0922)")
            appendLine("Calendar: ${system.label} • Civil tabular Islamic (Kuwaiti)")
            appendLine()
            months.forEach { month ->
                val d = month.firstDay
                appendLine("${d.formatCivilShort()} → ${d.hijriDate.formatFull()} (${d.weekdayName})")
            }
        }.trim()
    }
}
