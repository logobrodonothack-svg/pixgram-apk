package com.example.data.model

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.floor

enum class HolidayCountdownKind {
    CHRISTMAS,
    NEW_YEAR,
    CHINESE_NEW_YEAR,
    ISLAMIC_NEW_YEAR
}

data class HolidayTargetDate(
    val year: Int,
    val monthOneBased: Int,
    val dayOfMonth: Int,
    val detailLabel: String
)

data class HolidayCountdownState(
    val kind: HolidayCountdownKind,
    val title: String,
    val badgeText: String,
    val emoji: String,
    val targetDateLabel: String,
    val detailLabel: String,
    val targetYear: Int,
    val targetMonthOneBased: Int,
    val targetDayOfMonth: Int,
    val targetEpochMillis: Long,
    val days: Long,
    val hours: Long,
    val minutes: Long,
    val seconds: Long,
    val isToday: Boolean,
    val progress: Float,
    val shareMessage: String,
    val storyCaption: String
)

private data class ChineseNewYearEntry(
    val monthOneBased: Int,
    val dayOfMonth: Int,
    val zodiacLabel: String
)

private val chineseNewYearLookup: Map<Int, ChineseNewYearEntry> = mapOf(
    2024 to ChineseNewYearEntry(2, 10, "Year of the Wood Dragon"),
    2025 to ChineseNewYearEntry(1, 29, "Year of the Wood Snake"),
    2026 to ChineseNewYearEntry(2, 17, "Year of the Fire Horse"),
    2027 to ChineseNewYearEntry(2, 6, "Year of the Fire Goat"),
    2028 to ChineseNewYearEntry(1, 26, "Year of the Earth Monkey"),
    2029 to ChineseNewYearEntry(2, 13, "Year of the Earth Rooster"),
    2030 to ChineseNewYearEntry(2, 3, "Year of the Metal Dog"),
    2031 to ChineseNewYearEntry(1, 23, "Year of the Metal Pig"),
    2032 to ChineseNewYearEntry(2, 11, "Year of the Water Rat"),
    2033 to ChineseNewYearEntry(1, 31, "Year of the Water Ox"),
    2034 to ChineseNewYearEntry(2, 19, "Year of the Wood Tiger"),
    2035 to ChineseNewYearEntry(2, 8, "Year of the Wood Rabbit"),
    2036 to ChineseNewYearEntry(1, 28, "Year of the Fire Dragon"),
    2037 to ChineseNewYearEntry(2, 15, "Year of the Fire Snake"),
    2038 to ChineseNewYearEntry(2, 4, "Year of the Earth Horse"),
    2039 to ChineseNewYearEntry(1, 24, "Year of the Earth Goat"),
    2040 to ChineseNewYearEntry(2, 12, "Year of the Metal Monkey"),
    2041 to ChineseNewYearEntry(2, 1, "Year of the Metal Rooster"),
    2042 to ChineseNewYearEntry(1, 22, "Year of the Water Dog"),
    2043 to ChineseNewYearEntry(2, 10, "Year of the Water Pig"),
    2044 to ChineseNewYearEntry(1, 30, "Year of the Wood Rat"),
    2045 to ChineseNewYearEntry(2, 17, "Year of the Wood Ox")
)

private val islamicNewYearLookup: Map<Int, Triple<Int, Int, Int>> = mapOf(
    1446 to Triple(2024, 7, 7),
    1447 to Triple(2025, 6, 26),
    1448 to Triple(2026, 6, 16),
    1449 to Triple(2027, 6, 6),
    1450 to Triple(2028, 5, 25),
    1451 to Triple(2029, 5, 14),
    1452 to Triple(2030, 5, 4),
    1453 to Triple(2031, 4, 23),
    1454 to Triple(2032, 4, 11),
    1455 to Triple(2033, 4, 1),
    1456 to Triple(2034, 3, 21),
    1457 to Triple(2035, 3, 11),
    1458 to Triple(2036, 2, 28),
    1459 to Triple(2037, 2, 16),
    1460 to Triple(2038, 2, 5),
    1461 to Triple(2039, 1, 26),
    1462 to Triple(2040, 1, 15),
    1463 to Triple(2041, 1, 3),
    1464 to Triple(2041, 12, 24),
    1465 to Triple(2042, 12, 13),
    1466 to Triple(2043, 12, 3),
    1467 to Triple(2044, 11, 21)
)

private val zodiacAnimals = listOf(
    "Rat", "Ox", "Tiger", "Rabbit", "Dragon", "Snake",
    "Horse", "Goat", "Monkey", "Rooster", "Dog", "Pig"
)

private val heavenlyElements = listOf(
    "Metal", "Metal", "Water", "Water", "Wood", "Wood",
    "Fire", "Fire", "Earth", "Earth"
)

fun chineseZodiacForYear(year: Int): String {
    val animal = zodiacAnimals[((year - 4) % 12 + 12) % 12]
    val element = heavenlyElements[(year % 10 + 10) % 10]
    return "Year of the $element $animal"
}

fun resolveChineseNewYearDate(gregorianYear: Int): HolidayTargetDate {
    val mapped = chineseNewYearLookup[gregorianYear]
    if (mapped != null) {
        return HolidayTargetDate(
            year = gregorianYear,
            monthOneBased = mapped.monthOneBased,
            dayOfMonth = mapped.dayOfMonth,
            detailLabel = mapped.zodiacLabel
        )
    }
    // Deterministic astronomical new-moon approximation near Jan 21 + 1 lunation window for out-of-range years
    val synodicMonth = 29.530588853
    val referenceJdn = 2460351.0 // 2024-02-10 approx noon UTC
    val estimatedYears = gregorianYear - 2024
    val approxLunations = kotlin.math.round(estimatedYears * 12.3685)
    val approxJdn = floor(referenceJdn + approxLunations * synodicMonth + 0.5).toInt()
    val (y, m, d) = julianDayToGregorian(approxJdn)
    return HolidayTargetDate(
        year = y,
        monthOneBased = m,
        dayOfMonth = d,
        detailLabel = chineseZodiacForYear(y)
    )
}

fun resolveIslamicNewYearForHijriYear(hijriYear: Int): HolidayTargetDate {
    val mapped = islamicNewYearLookup[hijriYear]
    if (mapped != null) {
        return HolidayTargetDate(
            year = mapped.first,
            monthOneBased = mapped.second,
            dayOfMonth = mapped.third,
            detailLabel = "1 Muharram $hijriYear AH"
        )
    }
    val jdn = tabularHijriFirstMuharramJdn(hijriYear)
    val (y, m, d) = julianDayToGregorian(jdn)
    return HolidayTargetDate(
        year = y,
        monthOneBased = m,
        dayOfMonth = d,
        detailLabel = "1 Muharram $hijriYear AH"
    )
}

private fun tabularHijriFirstMuharramJdn(hijriYear: Int): Int {
    // Kuwaiti / civil tabular Islamic calendar epoch (1 Muharram 1 AH = JDN 1948440)
    return 1948440 + (hijriYear - 1) * 354 + floor((3 + 11 * hijriYear) / 30.0).toInt()
}

private fun gregorianToJulianDay(year: Int, monthOneBased: Int, dayOfMonth: Int): Int {
    val a = (14 - monthOneBased) / 12
    val y = year + 4800 - a
    val m = monthOneBased + 12 * a - 3
    return dayOfMonth + (153 * m + 2) / 5 + 365 * y + y / 4 - y / 100 + y / 400 - 32045
}

private fun julianDayToGregorian(jdn: Int): Triple<Int, Int, Int> {
    val f = jdn + 1401 + (((4 * jdn + 274277) / 146097) * 3) / 4 - 38
    val e = 4 * f + 3
    val g = (e % 1461) / 4
    val h = 5 * g + 2
    val day = (h % 153) / 5 + 1
    val month = (h / 153 + 2) % 12 + 1
    val year = e / 1461 - 4716 + (12 + 2 - month) / 12
    return Triple(year, month, day)
}

private fun compareYmd(y1: Int, m1: Int, d1: Int, y2: Int, m2: Int, d2: Int): Int {
    if (y1 != y2) return y1.compareTo(y2)
    if (m1 != m2) return m1.compareTo(m2)
    return d1.compareTo(d2)
}

private fun startOfLocalDayMillis(
    year: Int,
    monthOneBased: Int,
    dayOfMonth: Int,
    timeZone: TimeZone
): Long {
    val cal = Calendar.getInstance(timeZone, Locale.US)
    cal.set(Calendar.YEAR, year)
    cal.set(Calendar.MONTH, monthOneBased - 1)
    cal.set(Calendar.DAY_OF_MONTH, dayOfMonth)
    cal.set(Calendar.HOUR_OF_DAY, 0)
    cal.set(Calendar.MINUTE, 0)
    cal.set(Calendar.SECOND, 0)
    cal.set(Calendar.MILLISECOND, 0)
    return cal.timeInMillis
}

private fun formatTargetDateLabel(
    year: Int,
    monthOneBased: Int,
    dayOfMonth: Int,
    timeZone: TimeZone
): String {
    val millis = startOfLocalDayMillis(year, monthOneBased, dayOfMonth, timeZone) + 12 * 3_600_000L
    val fmt = SimpleDateFormat("MMM d, yyyy", Locale.US)
    fmt.timeZone = timeZone
    return fmt.format(millis)
}

private fun resolveWindowTargets(
    kind: HolidayCountdownKind,
    nowYear: Int,
    nowMonthOneBased: Int,
    nowDay: Int
): Pair<HolidayTargetDate, HolidayTargetDate> {
    return when (kind) {
        HolidayCountdownKind.CHRISTMAS -> {
            val todayCmp = compareYmd(nowYear, nowMonthOneBased, nowDay, nowYear, 12, 25)
            val targetYear = if (todayCmp <= 0) nowYear else nowYear + 1
            val current = HolidayTargetDate(targetYear, 12, 25, "Christmas Day $targetYear")
            val previous = HolidayTargetDate(targetYear - 1, 12, 25, "Christmas Day ${targetYear - 1}")
            current to previous
        }
        HolidayCountdownKind.NEW_YEAR -> {
            val isJanFirst = nowMonthOneBased == 1 && nowDay == 1
            val targetYear = if (isJanFirst) nowYear else nowYear + 1
            val current = HolidayTargetDate(targetYear, 1, 1, "Welcome $targetYear")
            val previous = HolidayTargetDate(targetYear - 1, 1, 1, "Welcome ${targetYear - 1}")
            current to previous
        }
        HolidayCountdownKind.CHINESE_NEW_YEAR -> {
            val thisYearCny = resolveChineseNewYearDate(nowYear)
            val cmp = compareYmd(
                nowYear,
                nowMonthOneBased,
                nowDay,
                thisYearCny.year,
                thisYearCny.monthOneBased,
                thisYearCny.dayOfMonth
            )
            if (cmp <= 0) {
                thisYearCny to resolveChineseNewYearDate(nowYear - 1)
            } else {
                resolveChineseNewYearDate(nowYear + 1) to thisYearCny
            }
        }
        HolidayCountdownKind.ISLAMIC_NEW_YEAR -> {
            val approxHijriYear = (((nowYear - 622) * 365.2425) / 354.367).toInt().coerceAtLeast(1400)
            var candidateYear = (approxHijriYear - 2).coerceAtLeast(1)
            while (candidateYear < approxHijriYear + 5) {
                val candidate = resolveIslamicNewYearForHijriYear(candidateYear)
                val cmp = compareYmd(
                    nowYear,
                    nowMonthOneBased,
                    nowDay,
                    candidate.year,
                    candidate.monthOneBased,
                    candidate.dayOfMonth
                )
                if (cmp <= 0) {
                    val prev = resolveIslamicNewYearForHijriYear(candidateYear - 1)
                    return candidate to prev
                }
                candidateYear++
            }
            val fallbackCurr = resolveIslamicNewYearForHijriYear(approxHijriYear + 1)
            val fallbackPrev = resolveIslamicNewYearForHijriYear(approxHijriYear)
            fallbackCurr to fallbackPrev
        }
    }
}

fun computeHolidayCountdown(
    kind: HolidayCountdownKind,
    nowMillis: Long = System.currentTimeMillis(),
    timeZone: TimeZone = TimeZone.getDefault()
): HolidayCountdownState {
    val nowCal = Calendar.getInstance(timeZone, Locale.US).apply {
        timeInMillis = nowMillis
    }
    val nowYear = nowCal.get(Calendar.YEAR)
    val nowMonth = nowCal.get(Calendar.MONTH) + 1
    val nowDay = nowCal.get(Calendar.DAY_OF_MONTH)

    val (target, previous) = resolveWindowTargets(kind, nowYear, nowMonth, nowDay)
    val isToday = nowYear == target.year &&
        nowMonth == target.monthOneBased &&
        nowDay == target.dayOfMonth

    val targetEpochMillis = startOfLocalDayMillis(
        target.year,
        target.monthOneBased,
        target.dayOfMonth,
        timeZone
    )
    val previousEpochMillis = startOfLocalDayMillis(
        previous.year,
        previous.monthOneBased,
        previous.dayOfMonth,
        timeZone
    )

    val remainingMillis = if (isToday) 0L else (targetEpochMillis - nowMillis).coerceAtLeast(0L)
    val totalSeconds = remainingMillis / 1000L
    val days = totalSeconds / 86_400L
    val hours = (totalSeconds % 86_400L) / 3_600L
    val minutes = (totalSeconds % 3_600L) / 60L
    val seconds = totalSeconds % 60L

    val progress = if (isToday) {
        1f
    } else {
        val span = (targetEpochMillis - previousEpochMillis).coerceAtLeast(1L).toDouble()
        val elapsed = (nowMillis - previousEpochMillis).coerceAtLeast(0L).toDouble()
        (elapsed / span).toFloat().coerceIn(0f, 1f)
    }

    val targetDateLabel = formatTargetDateLabel(
        target.year,
        target.monthOneBased,
        target.dayOfMonth,
        timeZone
    )

    val title = when (kind) {
        HolidayCountdownKind.CHRISTMAS -> "Christmas Countdown"
        HolidayCountdownKind.NEW_YEAR -> "New Year Countdown"
        HolidayCountdownKind.CHINESE_NEW_YEAR -> "Chinese New Year Countdown"
        HolidayCountdownKind.ISLAMIC_NEW_YEAR -> "Islamic New Year Countdown"
    }
    val badgeText = when (kind) {
        HolidayCountdownKind.CHRISTMAS -> "CHRISTMAS"
        HolidayCountdownKind.NEW_YEAR -> "NEW YEAR"
        HolidayCountdownKind.CHINESE_NEW_YEAR -> "LUNAR NEW YEAR"
        HolidayCountdownKind.ISLAMIC_NEW_YEAR -> "HIJRI NEW YEAR"
    }
    val emoji = when (kind) {
        HolidayCountdownKind.CHRISTMAS -> "🎄"
        HolidayCountdownKind.NEW_YEAR -> "🎆"
        HolidayCountdownKind.CHINESE_NEW_YEAR -> "🏮"
        HolidayCountdownKind.ISLAMIC_NEW_YEAR -> "🌙"
    }

    val timePart = if (isToday) {
        "Today!"
    } else {
        "${days}d ${hours}h ${minutes}m ${seconds}s left"
    }

    val shareMessage = "$emoji $title • $timePart ($targetDateLabel — ${target.detailLabel})"
    val storyCaption = "$emoji $title: $timePart ($targetDateLabel)".take(155)

    return HolidayCountdownState(
        kind = kind,
        title = title,
        badgeText = badgeText,
        emoji = emoji,
        targetDateLabel = targetDateLabel,
        detailLabel = target.detailLabel,
        targetYear = target.year,
        targetMonthOneBased = target.monthOneBased,
        targetDayOfMonth = target.dayOfMonth,
        targetEpochMillis = targetEpochMillis,
        days = days,
        hours = hours,
        minutes = minutes,
        seconds = seconds,
        isToday = isToday,
        progress = progress,
        shareMessage = shareMessage,
        storyCaption = storyCaption
    )
}

fun computeAllHolidayCountdowns(
    nowMillis: Long = System.currentTimeMillis(),
    timeZone: TimeZone = TimeZone.getDefault()
): List<HolidayCountdownState> = HolidayCountdownKind.entries.map { kind ->
    computeHolidayCountdown(kind, nowMillis, timeZone)
}
