package ru.ttravel.app.ui.trips

import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import ru.ttravel.app.data.model.TripDto
import ru.ttravel.app.data.model.TripMemberDto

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

    @Test
    fun formatsRussianDurationDays() {
        assertEquals("1 день", formatDurationDaysRu("2026-12-01", "2026-12-01"))
        assertEquals("3 дня", formatDurationDaysRu("2026-12-01", "2026-12-03"))
        assertEquals("11 дней", formatDurationDaysRu("2026-12-01", "2026-12-11"))
        assertEquals("21 день", formatDurationDaysRu("2026-12-01", "2026-12-21"))
    }

    @Test
    fun selectsNearestTripPrioritizingOngoingThenClosestUpcomingThenRecentPast() {
        val today = CalendarDate(2026, 11, 30).toEpochDay()
        assertNull(selectNearestTrip(emptyList(), today))

        val pastTrip = TripDto(
            id = "past",
            title = "Прошлая",
            countryCode = "BY",
            startDate = "2026-10-01",
            endDate = "2026-10-08",
            createdBy = "u1"
        )
        val farFutureTrip = TripDto(
            id = "far",
            title = "Дальняя",
            countryCode = "CN",
            startDate = "2027-02-01",
            endDate = "2027-02-14",
            createdBy = "u1"
        )
        val nearFutureTrip = TripDto(
            id = "near",
            title = "Ближайшая",
            countryCode = "JP",
            startDate = "2026-12-05",
            endDate = "2026-12-15",
            createdBy = "u1"
        )
        val ongoingTrip = TripDto(
            id = "ongoing",
            title = "Текущая",
            countryCode = "AM",
            startDate = "2026-11-28",
            endDate = "2026-12-02",
            createdBy = "u1"
        )

        assertEquals(pastTrip, selectNearestTrip(listOf(pastTrip), today))
        assertEquals(nearFutureTrip, selectNearestTrip(listOf(pastTrip, farFutureTrip, nearFutureTrip), today))
        assertEquals(ongoingTrip, selectNearestTrip(listOf(pastTrip, nearFutureTrip, ongoingTrip), today))
    }

    @Test
    fun resolvesTripRoleForOrganizerAndParticipant() {
        val trip = TripDto(
            id = "t1",
            title = "test",
            countryCode = "JP",
            startDate = "2026-12-01",
            endDate = "2026-12-10",
            createdBy = "owner-uid"
        )
        assertEquals("Моя роль: Организатор", resolveMyTripRoleText(trip, null, "owner-uid"))
        assertEquals(
            "Моя роль: Организатор",
            resolveMyTripRoleText(
                trip,
                TripMemberDto(tripId = "t1", userId = "other-uid", systemRole = "organizer"),
                "other-uid"
            )
        )
        assertEquals(
            "Моя роль: Переводчик",
            resolveMyTripRoleText(
                trip,
                TripMemberDto(tripId = "t1", userId = "other-uid", systemRole = "participant", travelRole = "Переводчик"),
                "other-uid"
            )
        )
        assertEquals(
            "Моя роль: Участник",
            resolveMyTripRoleText(
                trip,
                TripMemberDto(tripId = "t1", userId = "other-uid", systemRole = "participant", travelRole = "Участник"),
                "other-uid"
            )
        )
        assertEquals("Моя роль: Участник", resolveMyTripRoleText(trip, null, "other-uid"))
        assertEquals("Моя роль: Участник", resolveMyTripRoleText(trip, null, null))
    }
}
