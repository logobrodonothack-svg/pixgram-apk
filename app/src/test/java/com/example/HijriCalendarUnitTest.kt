package com.example

import com.example.data.model.CivilCalendarSystem
import com.example.data.model.HijriCalendarConverter
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class HijriCalendarUnitTest {

    @Test
    fun requestedFirstOfMonthDates_julianHistoricalMatchExpectedHijriDates() {
        val months = HijriCalendarConverter.buildRequested0921To0922Months(CivilCalendarSystem.JULIAN)
        assertEquals(8, months.size)

        val expected = listOf(
            "1 Sept 0921" to "24 Rabi' al-Thani 309 AH",
            "1 Oct 0921" to "25 Jumada al-Ula 309 AH",
            "1 Nov 0921" to "26 Jumada al-Thani 309 AH",
            "1 Dec 0921" to "27 Rajab 309 AH",
            "1 Jan 0922" to "28 Sha'ban 309 AH",
            "1 Feb 0922" to "30 Ramadan 309 AH",
            "1 Mar 0922" to "28 Shawwal 309 AH",
            "1 Apr 0922" to "30 Dhu al-Qi'dah 309 AH"
        )

        expected.forEachIndexed { idx, (civilShort, hijriFull) ->
            val firstDay = months[idx].firstDay
            assertEquals(civilShort, firstDay.formatCivilShort())
            assertEquals(hijriFull, firstDay.hijriDate.formatFull())
        }
    }

    @Test
    fun requestedMonths_haveExpectedTitlesAndLengthsIncludingNonLeapFeb0922() {
        val months = HijriCalendarConverter.buildRequested0921To0922Months(CivilCalendarSystem.JULIAN)
        assertEquals("September 0921 Calendar", months[0].title)
        assertEquals(30, months[0].days.size)
        assertEquals("October 0921 Calendar", months[1].title)
        assertEquals(31, months[1].days.size)
        assertEquals("November 0921 Calendar", months[2].title)
        assertEquals(30, months[2].days.size)
        assertEquals("December 0921 Calendar", months[3].title)
        assertEquals(31, months[3].days.size)
        assertEquals("January 0922 Calendar", months[4].title)
        assertEquals(31, months[4].days.size)
        assertEquals("February 0922 Calendar", months[5].title)
        assertEquals(28, months[5].days.size)
        assertEquals("March 0922 Calendar", months[6].title)
        assertEquals(31, months[6].days.size)
        assertEquals("April 0922 Calendar", months[7].title)
        assertEquals(30, months[7].days.size)
    }

    @Test
    fun gregorianProlepticDiffersByFiveDaysInTenthCentury() {
        val julianJdn = HijriCalendarConverter.toJulianDay(921, 9, 1, CivilCalendarSystem.JULIAN)
        val gregorianJdn = HijriCalendarConverter.toJulianDay(921, 9, 1, CivilCalendarSystem.GREGORIAN)
        assertEquals(5, julianJdn - gregorianJdn)

        val gregFirst = HijriCalendarConverter.civilToHijri(921, 9, 1, CivilCalendarSystem.GREGORIAN)
        assertEquals("19 Rabi' al-Thani 309 AH", gregFirst.formatFull())
    }

    @Test
    fun occasionsAndEpochMatchExpectedIslamicDates() {
        // 1 Muharram 310 AH begins right after 29 Dhu al-Hijjah 309 AH
        val muharram310Jdn = HijriCalendarConverter.hijriYearStartJdn(310)
        val hijri = HijriCalendarConverter.julianDayToHijri(muharram310Jdn)
        assertEquals(310, hijri.year)
        assertEquals(1, hijri.monthOneBased)
        assertEquals(1, hijri.day)
        assertEquals("Islamic New Year", HijriCalendarConverter.occasionForHijriDate(hijri))

        val feb0922 = HijriCalendarConverter.buildMonthCalendar(922, 2, CivilCalendarSystem.JULIAN)
        assertTrue(feb0922.days.any { it.civilDay == 2 && it.occasionLabel == "Eid al-Fitr" })
    }

    @Test
    fun islamicYear309_has12MonthsAnd354DaysWithExactRoundTrip() {
        listOf(CivilCalendarSystem.JULIAN, CivilCalendarSystem.GREGORIAN).forEach { system ->
            val year = HijriCalendarConverter.buildHijriYearCalendar(309, system)
            assertEquals("309 AH Islamic Calendar", year.title)
            assertEquals(12, year.months.size)
            assertEquals(false, year.isLeapYear)
            assertEquals(354, year.totalDays)

            // Verify alternating 30/29 day lengths for common year 309 AH
            year.months.forEachIndexed { idx, month ->
                val expectedLen = if ((idx + 1) % 2 == 1) 30 else 29
                assertEquals(expectedLen, month.lengthDays)
                month.days.forEach { day ->
                    // Round-trip civil <-> JDN
                    val recomputedJdn = HijriCalendarConverter.toJulianDay(
                        day.civilYear,
                        day.civilMonthOneBased,
                        day.civilDay,
                        system
                    )
                    assertEquals(day.julianDayNumber, recomputedJdn)

                    // Round-trip Hijri <-> JDN
                    val recomputedHijri = HijriCalendarConverter.julianDayToHijri(day.julianDayNumber)
                    assertEquals(309, recomputedHijri.year)
                    assertEquals(day.hijriDate.monthOneBased, recomputedHijri.monthOneBased)
                    assertEquals(day.hijriDate.day, recomputedHijri.day)
                }
            }

            // Last day of 309 AH immediately precedes 1 Muharram 310 AH
            assertEquals(
                HijriCalendarConverter.hijriYearStartJdn(310) - 1,
                year.lastDay.julianDayNumber
            )
        }
    }

    @Test
    fun islamicYear309_julianDatesAlignWithRequested0921To0922Months() {
        val year = HijriCalendarConverter.buildHijriYearCalendar(309, CivilCalendarSystem.JULIAN)
        val rabiThani = year.months[3] // month 4
        assertEquals("Rabi' al-Thani 309 AH", rabiThani.title)
        assertEquals("1 Sept 0921", rabiThani.days[23].formatCivilShort()) // 24 Rabi' al-Thani 309 AH

        val ramadan = year.months[8] // month 9
        assertEquals("Ramadan 309 AH", ramadan.title)
        assertEquals("First Day of Ramadan", ramadan.days[0].occasionLabel)
        assertEquals("1 Feb 0922", ramadan.days[29].formatCivilShort()) // 30 Ramadan 309 AH

        val shawwal = year.months[9] // month 10
        assertEquals("Eid al-Fitr", shawwal.days[0].occasionLabel)
        assertEquals("2 Feb 0922", shawwal.days[0].formatCivilShort())

        val dhuHijjah = year.months[11] // month 12
        assertEquals("Eid al-Adha", dhuHijjah.days[9].occasionLabel)
    }
}
