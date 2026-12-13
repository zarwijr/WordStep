package com.nhom3.wordstep.reminder

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

/**
 * Nhận báo thức từ AlarmManager, hiện thông báo nhắc học rồi hẹn lần nhắc của ngày hôm sau.
 * AlarmReminderScheduler chỉ hẹn một lần, nên bước hẹn lại ở đây giữ cho nhắc học lặp mỗi ngày.
 */
class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        ReminderNotifier.show(context)
        rescheduleIfEnabled(context)
    }
}

/**
 * Android xóa báo thức của app khi khởi động lại máy hoặc khi cài lại/cập nhật app
 * (kể cả khi bấm Run trong Android Studio). Receiver này hẹn lại nếu người dùng đang bật nhắc học.
 */
class ReminderBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (ReminderEvents.shouldReschedule(intent.action)) rescheduleIfEnabled(context)
    }
}

/** Các sự kiện hệ thống làm mất báo thức, cần hẹn lại nhắc học. */
object ReminderEvents {
    const val ACTION_BOOT_COMPLETED = "android.intent.action.BOOT_COMPLETED"
    const val ACTION_MY_PACKAGE_REPLACED = "android.intent.action.MY_PACKAGE_REPLACED"
    const val ACTION_EXACT_ALARM_PERMISSION_CHANGED =
        "android.app.action.SCHEDULE_EXACT_ALARM_PERMISSION_STATE_CHANGED"

    private val rescheduleActions = setOf(
        ACTION_BOOT_COMPLETED,
        ACTION_MY_PACKAGE_REPLACED,
        ACTION_EXACT_ALARM_PERMISSION_CHANGED,
    )

    fun shouldReschedule(action: String?): Boolean = action in rescheduleActions
}

private fun rescheduleIfEnabled(context: Context) {
    val settings = SharedPrefsReminderStore(context).load()
    if (settings.enabled) AlarmReminderScheduler(context).schedule(settings.hour, settings.minute)
}
