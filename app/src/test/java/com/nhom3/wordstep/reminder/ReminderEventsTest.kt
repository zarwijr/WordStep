package com.nhom3.wordstep.reminder

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ReminderEventsTest {

    @Test
    fun bootAndAppUpdate_triggerReschedule() {
        assertTrue(ReminderEvents.shouldReschedule(ReminderEvents.ACTION_BOOT_COMPLETED))
        assertTrue(ReminderEvents.shouldReschedule(ReminderEvents.ACTION_MY_PACKAGE_REPLACED))
        assertTrue(ReminderEvents.shouldReschedule(ReminderEvents.ACTION_EXACT_ALARM_PERMISSION_CHANGED))
    }

    @Test
    fun otherOrMissingAction_isIgnored() {
        assertFalse(ReminderEvents.shouldReschedule("android.intent.action.SCREEN_ON"))
        assertFalse(ReminderEvents.shouldReschedule(null))
    }
}
