package com.nhom3.wordstep.reminder

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

private class FakeStore(var saved: ReminderSettings = ReminderSettings()) : ReminderStore {
    override fun load() = saved
    override fun save(settings: ReminderSettings) { saved = settings }
}

private class FakeScheduler(var failOnSchedule: Boolean = false) : ReminderScheduler {
    var scheduledAt: Pair<Int, Int>? = null
    var cancelCount = 0

    override fun schedule(hour: Int, minute: Int) {
        if (failOnSchedule) throw IllegalStateException("AlarmManager unavailable")
        scheduledAt = hour to minute
    }

    override fun cancel() {
        scheduledAt = null
        cancelCount++
    }
}

class ReminderViewModelTest {

    @Test
    fun init_loadsSavedSettings() {
        val store = FakeStore(ReminderSettings(enabled = true, hour = 7, minute = 30))
        val viewModel = ReminderViewModel(store, FakeScheduler())
        assertEquals(ReminderSettings(true, 7, 30), viewModel.uiState.value.settings)
    }

    @Test
    fun enable_withPermission_savesAndSchedules() {
        val store = FakeStore()
        val scheduler = FakeScheduler()
        val viewModel = ReminderViewModel(store, scheduler)

        viewModel.setEnabled(enabled = true, canNotify = true)

        assertTrue(viewModel.uiState.value.settings.enabled)
        assertTrue(store.saved.enabled)
        assertEquals(20 to 0, scheduler.scheduledAt)
        assertFalse(viewModel.uiState.value.isError)
    }

    @Test
    fun enable_withoutPermission_doesNotSchedule() {
        val store = FakeStore()
        val scheduler = FakeScheduler()
        val viewModel = ReminderViewModel(store, scheduler)

        viewModel.setEnabled(enabled = true, canNotify = false)

        assertFalse(viewModel.uiState.value.settings.enabled)
        assertTrue(viewModel.uiState.value.needsPermission)
        assertFalse(store.saved.enabled)
        assertNull(scheduler.scheduledAt)
    }

    @Test
    fun disable_cancelsReminder() {
        val store = FakeStore(ReminderSettings(enabled = true))
        val scheduler = FakeScheduler()
        val viewModel = ReminderViewModel(store, scheduler)

        viewModel.setEnabled(enabled = false, canNotify = true)

        assertFalse(store.saved.enabled)
        assertEquals(1, scheduler.cancelCount)
    }

    @Test
    fun changeTime_whileEnabled_reschedulesAtNewTime() {
        val store = FakeStore(ReminderSettings(enabled = true, hour = 20, minute = 0))
        val scheduler = FakeScheduler()
        val viewModel = ReminderViewModel(store, scheduler)

        viewModel.setTime(21, 30)

        assertEquals(21 to 30, scheduler.scheduledAt)
        assertEquals("21:30", store.saved.timeLabel)
    }

    @Test
    fun invalidTime_isRejectedAndNotSaved() {
        val store = FakeStore()
        val viewModel = ReminderViewModel(store, FakeScheduler())

        viewModel.setTime(25, 0)

        assertTrue(viewModel.uiState.value.isError)
        assertEquals(ReminderSettings(), store.saved)
    }

    @Test
    fun schedulerFailure_showsErrorAndKeepsOldSettings() {
        val store = FakeStore()
        val viewModel = ReminderViewModel(store, FakeScheduler(failOnSchedule = true))

        viewModel.setEnabled(enabled = true, canNotify = true)

        assertTrue(viewModel.uiState.value.isError)
        assertFalse(viewModel.uiState.value.settings.enabled)
        assertFalse(store.saved.enabled)
    }

    @Test
    fun openingScreen_reschedulesEnabledReminder() {
        val scheduler = FakeScheduler()
        val viewModel = ReminderViewModel(FakeStore(ReminderSettings(enabled = true, hour = 7, minute = 0)), scheduler)

        viewModel.syncPermission(canNotify = true)

        assertEquals(7 to 0, scheduler.scheduledAt)
        assertFalse(viewModel.uiState.value.needsPermission)
    }

    @Test
    fun permissionGranted_turnsReminderOn() {
        val scheduler = FakeScheduler()
        val viewModel = ReminderViewModel(FakeStore(), scheduler)

        viewModel.onPermissionResult(granted = true)

        assertTrue(viewModel.uiState.value.settings.enabled)
        assertEquals(20 to 0, scheduler.scheduledAt)
    }

    @Test
    fun permissionDenied_thenSyncPermissionFalse_keepsNeedsPermissionForSettingsButton() {
        val scheduler = FakeScheduler()
        val viewModel = ReminderViewModel(FakeStore(), scheduler)

        viewModel.onPermissionResult(granted = false)
        viewModel.syncPermission(canNotify = false)

        assertFalse(viewModel.uiState.value.settings.enabled)
        assertTrue(viewModel.uiState.value.needsPermission)
        assertTrue(viewModel.uiState.value.isError)
        assertNull(scheduler.scheduledAt)
    }

    @Test
    fun testNotificationDenied_thenSyncPermissionFalse_keepsNeedsPermissionAndReminderOff() {
        val scheduler = FakeScheduler()
        val viewModel = ReminderViewModel(FakeStore(), scheduler)

        viewModel.onTestNotificationResult(shown = false)
        viewModel.syncPermission(canNotify = false)

        assertFalse(viewModel.uiState.value.settings.enabled)
        assertTrue(viewModel.uiState.value.needsPermission)
        assertTrue(viewModel.uiState.value.isError)
        assertNull(scheduler.scheduledAt)
    }

    @Test
    fun permissionDenied_thenGrantedInSettings_clearsNeedsPermissionAndError() {
        val viewModel = ReminderViewModel(FakeStore(), FakeScheduler())

        viewModel.onPermissionResult(granted = false)
        viewModel.syncPermission(canNotify = false)
        viewModel.syncPermission(canNotify = true)

        assertFalse(viewModel.uiState.value.needsPermission)
        assertFalse(viewModel.uiState.value.isError)
        assertNull(viewModel.uiState.value.message)
    }

    @Test
    fun restoredPermission_whenReschedulingFails_keepsSchedulingError() {
        val scheduler = FakeScheduler()
        val viewModel = ReminderViewModel(FakeStore(ReminderSettings(enabled = true)), scheduler)

        viewModel.syncPermission(canNotify = false)
        assertTrue(viewModel.uiState.value.needsPermission)

        scheduler.failOnSchedule = true
        viewModel.syncPermission(canNotify = true)

        val state = viewModel.uiState.value
        assertFalse(state.needsPermission)
        assertTrue(state.settings.enabled)
        assertEquals("Không thể hẹn lại nhắc học. Hãy tắt rồi bật lại.", state.message)
        assertTrue(state.isError)
    }
}
