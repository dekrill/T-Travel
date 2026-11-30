package ru.ttravel.app.ui.trips

import kotlin.test.Test
import kotlin.test.assertEquals

class CalendarDateTest {

    @Test
    fun calculatesCrossMonthAndLeapYearDaysCorrectly() {
        val nov30 = CalendarDate(2026, 11, 30)
        val dec14 = CalendarDate(2026, 12, 14)
        assertEquals(15, CalendarDate.daysInclusive(nov30, dec14))

        assertEquals(29, CalendarDate.daysInMonth(2024, 2))
        assertEquals(28, CalendarDate.daysInMonth(2026, 2))
        // 2026-11-01 был воскресеньем (индекс 6 при ПН=0)
        assertEquals(6, CalendarDate.firstDayOfWeekMondayZero(2026, 11))
        // 2026-12-01 был вторником (индекс 1 при ПН=0)
        assertEquals(1, CalendarDate.firstDayOfWeekMondayZero(2026, 12))
    }

    @Test
    fun parsesAndFormatsIsoDates() {
        val parsed = CalendarDate.parseIsoOrNull("2026-12-05")
        assertEquals(CalendarDate(2026, 12, 5), parsed)
        assertEquals("05.12.26", parsed?.toShortDisplay())
        assertEquals("2026-12-05", parsed?.toIso())
        assertEquals(null, CalendarDate.parseIsoOrNull(""))
        assertEquals(null, CalendarDate.parseIsoOrNull("2026-02-30"))
    }
}
