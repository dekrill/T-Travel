package ru.ttravel.app.ui.trips

import ru.ttravel.app.data.model.TripDto
import ru.ttravel.app.data.model.TripMemberDto

/**
 * Простая кроссплатформенная дата (без JVM-зависимого java.time) для календаря и расчёта длительности.
 */
data class CalendarDate(
    val year: Int,
    val month: Int,
    val day: Int
) : Comparable<CalendarDate> {

    override fun compareTo(other: CalendarDate): Int {
        return compareValuesBy(this, other, { it.year }, { it.month }, { it.day })
    }

    fun toIso(): String =
        "${year.toString().padStart(4, '0')}-${month.toString().padStart(2, '0')}-${day.toString().padStart(2, '0')}"

    fun toShortDisplay(): String {
        val yy = (year % 100).toString().padStart(2, '0')
        return "${day.toString().padStart(2, '0')}.${month.toString().padStart(2, '0')}.$yy"
    }

    fun toDayMonthGenitive(includeYear: Boolean = false): String {
        val monthName = MonthNamesGenitive.getOrElse(month - 1) { "" }
        return if (includeYear) "$day $monthName $year" else "$day $monthName"
    }

    /**
     * Количество дней с начала эпохи (алгоритм Говарда Хиннанта).
     */
    fun toEpochDay(): Long {
        val y = if (month <= 2) year - 1L else year.toLong()
        val m = if (month <= 2) month + 9 else month - 3
        val era = (if (y >= 0) y else y - 399) / 400
        val yoe = y - era * 400
        val doy = (153L * m + 2) / 5 + day - 1
        val doe = yoe * 365 + yoe / 4 - yoe / 100 + doy
        return era * 146097 + doe - 719468
    }

    companion object {
        val MonthNamesNominative = listOf(
            "Январь", "Февраль", "Март", "Апрель", "Май", "Июнь",
            "Июль", "Август", "Сентябрь", "Октябрь", "Ноябрь", "Декабрь"
        )

        val MonthNamesGenitive = listOf(
            "января", "февраля", "марта", "апреля", "мая", "июня",
            "июля", "августа", "сентября", "октября", "ноября", "декабря"
        )

        fun parseIsoOrNull(iso: String): CalendarDate? {
            val parts = iso.trim().split("-")
            if (parts.size != 3) return null
            val y = parts[0].toIntOrNull() ?: return null
            val m = parts[1].toIntOrNull() ?: return null
            val d = parts[2].toIntOrNull() ?: return null
            if (m !in 1..12) return null
            val maxD = daysInMonth(y, m)
            if (d !in 1..maxD) return null
            return CalendarDate(y, m, d)
        }

        fun isLeapYear(year: Int): Boolean =
            year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)

        fun daysInMonth(year: Int, month: Int): Int = when (month) {
            1, 3, 5, 7, 8, 10, 12 -> 31
            4, 6, 9, 11 -> 30
            2 -> if (isLeapYear(year)) 29 else 28
            else -> 30
        }

        /**
         * День недели (0 = ПН, 1 = ВТ, ..., 6 = ВС).
         */
        fun firstDayOfWeekMondayZero(year: Int, month: Int): Int {
            // 1970-01-01 был четвергом (индекс 3 при ПН = 0)
            val epochDay = CalendarDate(year, month, 1).toEpochDay()
            return (((epochDay + 3) % 7 + 7) % 7).toInt()
        }

        fun buildMonthCells(year: Int, month: Int): List<Int?> {
            val leadingNulls = firstDayOfWeekMondayZero(year, month)
            val totalDays = daysInMonth(year, month)
            val cells = MutableList<Int?>(leadingNulls) { null }
            for (d in 1..totalDays) {
                cells.add(d)
            }
            while (cells.size % 7 != 0) {
                cells.add(null)
            }
            return cells
        }

        fun daysInclusive(start: CalendarDate, end: CalendarDate): Int =
            ((end.toEpochDay() - start.toEpochDay()) + 1L).coerceAtLeast(1L).toInt()
    }
}

fun formatDurationDaysRu(startDate: String, endDate: String): String {
    val start = CalendarDate.parseIsoOrNull(startDate) ?: return "10 дней"
    val end = CalendarDate.parseIsoOrNull(endDate) ?: return "10 дней"
    val days = CalendarDate.daysInclusive(start, end)
    val mod100 = days % 100
    val mod10 = days % 10
    val word = when {
        mod100 in 11..14 -> "дней"
        mod10 == 1 -> "день"
        mod10 in 2..4 -> "дня"
        else -> "дней"
    }
    return "$days $word"
}

/**
 * Выбирает ближайшую к [todayEpochDay] поездку:
 * 1) текущая (идёт прямо сейчас),
 * 2) ближайшая будущая,
 * 3) самая недавняя прошедшая.
 */
fun selectNearestTrip(trips: List<TripDto>, todayEpochDay: Long): TripDto? {
    if (trips.isEmpty()) return null

    val parsed = trips.map { trip ->
        val start = CalendarDate.parseIsoOrNull(trip.startDate)?.toEpochDay()
        val end = CalendarDate.parseIsoOrNull(trip.endDate)?.toEpochDay() ?: start
        Triple(trip, start, end)
    }

    val ongoing = parsed
        .filter { (_, start, end) -> start != null && end != null && todayEpochDay in start..end }
        .minByOrNull { (_, _, end) -> end!! }
    if (ongoing != null) return ongoing.first

    val upcoming = parsed
        .filter { (_, start, _) -> start != null && start > todayEpochDay }
        .minByOrNull { (_, start, _) -> start!! }
    if (upcoming != null) return upcoming.first

    val recentPast = parsed
        .filter { (_, _, end) -> end != null && end < todayEpochDay }
        .maxByOrNull { (_, _, end) -> end!! }
    return recentPast?.first ?: trips.firstOrNull()
}

fun resolveMyTripRoleText(
    trip: TripDto,
    membership: TripMemberDto?,
    currentUserId: String?
): String {
    val isOwner = !currentUserId.isNullOrBlank() && trip.createdBy == currentUserId
    return when {
        membership?.systemRole == "organizer" || isOwner -> "Моя роль: Организатор"
        membership != null && membership.travelRole.isNotBlank() && membership.travelRole != "Участник" ->
            "Моя роль: ${membership.travelRole}"
        else -> "Моя роль: Участник"
    }
}
