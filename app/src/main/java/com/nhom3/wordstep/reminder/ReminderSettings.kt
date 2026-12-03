package com.nhom3.wordstep.reminder

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

data class ReminderSettings(
    val enabled: Boolean = false,
    val hour: Int = DEFAULT_HOUR,
    val minute: Int = DEFAULT_MINUTE,
) {
    val timeLabel: String get() = ReminderTime.format(hour, minute)

    companion object {
        const val DEFAULT_HOUR = 20
        const val DEFAULT_MINUTE = 0
    }
}

object ReminderTime {

    val presets: List<Pair<Int, Int>> = listOf(7 to 0, 12 to 30, 20 to 0, 21 to 30)

    fun isValid(hour: Int, minute: Int): Boolean = hour in 0..23 && minute in 0..59

    fun format(hour: Int, minute: Int): String = String.format(Locale.ROOT, "%02d:%02d", hour, minute)


    fun nextTriggerMillis(
        nowMillis: Long,
        hour: Int,
        minute: Int,
        timeZone: TimeZone = TimeZone.getDefault(),
    ): Long {
        require(isValid(hour, minute)) { "Giờ nhắc không hợp lệ: $hour:$minute" }
        val calendar = Calendar.getInstance(timeZone).apply {
            timeInMillis = nowMillis
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        if (calendar.timeInMillis <= nowMillis) calendar.add(Calendar.DAY_OF_YEAR, 1)
        return calendar.timeInMillis
    }
}
