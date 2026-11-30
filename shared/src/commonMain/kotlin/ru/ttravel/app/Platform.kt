package ru.ttravel.app

import ru.ttravel.app.ui.trips.CalendarDate

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform

expect fun currentCalendarDate(): CalendarDate