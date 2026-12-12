package com.nhom3.wordstep.reminder

import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderTimeTest {

    private val vietnam = TimeZone.getTimeZone("Asia/Ho_Chi_Minh")

    private fun millis(year: Int, month: Int, day: Int, hour: Int, minute: Int): Long =
        Calendar.getInstance(vietnam).apply {
            clear()
            set(year, month - 1, day, hour, minute, 0)
        }.timeInMillis

    @Test
    fun nextTrigger_laterToday_staysToday() {
        val now = millis(2026, 12, 2, 15, 43)
        val next = ReminderTime.nextTriggerMillis(now, 20, 0, vietnam)
        assertEquals(millis(2026, 12, 2, 20, 0), next)
    }

    @Test
    fun nextTrigger_timeAlreadyPassed_movesToTomorrow() {
        val now = millis(2026, 12, 2, 21, 0)
        val next = ReminderTime.nextTriggerMillis(now, 20, 0, vietnam)
        assertEquals(millis(2026, 12, 3, 20, 0), next)
    }

    @Test
    fun nextTrigger_exactlyNow_movesToTomorrow() {
        val now = millis(2026, 12, 2, 20, 0)
        val next = ReminderTime.nextTriggerMillis(now, 20, 0, vietnam)
        assertEquals(millis(2026, 12, 3, 20, 0), next)
    }

    @Test
    fun nextTrigger_lastDayOfYear_rollsToNewYear() {
        val now = millis(2026, 12, 31, 22, 0)
        val next = ReminderTime.nextTriggerMillis(now, 7, 0, vietnam)
        assertEquals(millis(2027, 1, 1, 7, 0), next)
    }

    @Test
    fun isValid_acceptsOnlyRealClockTimes() {
        assertTrue(ReminderTime.isValid(0, 0))
        assertTrue(ReminderTime.isValid(23, 59))
        assertFalse(ReminderTime.isValid(24, 0))
        assertFalse(ReminderTime.isValid(-1, 30))
        assertFalse(ReminderTime.isValid(12, 60))
    }

    @Test
    fun format_padsWithZero() {
        assertEquals("07:05", ReminderTime.format(7, 5))
        assertEquals("20:00", ReminderSettings(hour = 20, minute = 0).timeLabel)
    }
}
