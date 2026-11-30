package ru.ttravel.app

import android.os.Build
import java.util.Calendar
import ru.ttravel.app.ui.trips.CalendarDate

class AndroidPlatform : Platform {
    override val name: String = "Android ${Build.VERSION.SDK_INT}"
}

actual fun getPlatform(): Platform = AndroidPlatform()

actual fun currentCalendarDate(): CalendarDate {
    val cal = Calendar.getInstance()
    return CalendarDate(
        year = cal.get(Calendar.YEAR),
        month = cal.get(Calendar.MONTH) + 1,
        day = cal.get(Calendar.DAY_OF_MONTH)
    )
}