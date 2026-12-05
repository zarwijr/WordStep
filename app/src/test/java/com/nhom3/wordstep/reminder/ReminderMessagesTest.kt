package com.nhom3.wordstep.reminder

import java.util.Calendar
import java.util.TimeZone
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderMessagesTest {

    private val vietnam = TimeZone.getTimeZone("Asia/Ho_Chi_Minh")

    private fun millis(day: Int, hour: Int): Long = Calendar.getInstance(vietnam).apply {
        clear()
        set(2026, Calendar.DECEMBER, day, hour, 0, 0)
    }.timeInMillis

    @Test
    fun allMessages_haveTitleAndBody() {
        assertTrue(ReminderMessages.all.size >= 7)
        ReminderMessages.all.forEach {
            assertTrue(it.title.isNotBlank())
            assertTrue(it.body.isNotBlank())
        }
    }

    @Test
    fun sameDay_getsSameMessage() {
        assertEquals(ReminderMessages.forDay(millis(2, 7), vietnam), ReminderMessages.forDay(millis(2, 21), vietnam))
    }

    @Test
    fun nextDay_getsDifferentMessage() {
        assertNotEquals(ReminderMessages.forDay(millis(2, 20), vietnam), ReminderMessages.forDay(millis(3, 20), vietnam))
    }
}
