package com.nhom3.wordstep.reminder

import android.content.Context

interface ReminderStore {
    fun load(): ReminderSettings
    fun save(settings: ReminderSettings)
}

class SharedPrefsReminderStore(context: Context) : ReminderStore {

    private val prefs = context.applicationContext
        .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    override fun load(): ReminderSettings {
        val hour = prefs.getInt(KEY_HOUR, ReminderSettings.DEFAULT_HOUR)
        val minute = prefs.getInt(KEY_MINUTE, ReminderSettings.DEFAULT_MINUTE)
        // Dữ liệu hỏng thì quay về giờ mặc định thay vì làm app lỗi.
        if (!ReminderTime.isValid(hour, minute)) return ReminderSettings()
        return ReminderSettings(prefs.getBoolean(KEY_ENABLED, false), hour, minute)
    }

    override fun save(settings: ReminderSettings) {
        prefs.edit()
            .putBoolean(KEY_ENABLED, settings.enabled)
            .putInt(KEY_HOUR, settings.hour)
            .putInt(KEY_MINUTE, settings.minute)
            .apply()
    }

    private companion object {
        const val PREFS_NAME = "wordstep_reminder"
        const val KEY_ENABLED = "enabled"
        const val KEY_HOUR = "hour"
        const val KEY_MINUTE = "minute"
    }
}
