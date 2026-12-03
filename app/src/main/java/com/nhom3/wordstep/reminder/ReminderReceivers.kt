package com.nhom3.wordstep.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/** Nhận báo thức hằng ngày từ AlarmManager và hiện thông báo nhắc học. */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ReminderNotifier.show(context)
    }
}

/** Android xóa mọi báo thức khi khởi động lại máy, nên hẹn lại nếu người dùng đang bật nhắc học. */
class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        val settings = SharedPrefsReminderStore(context).load()
        if (settings.enabled) AlarmReminderScheduler(context).schedule(settings.hour, settings.minute)
    }
}
