package com.nhom3.wordstep.reminder

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings

/** Hẹn và hủy nhắc học hằng ngày. Tách interface để unit test dùng bản giả. */
interface ReminderScheduler {
    fun schedule(hour: Int, minute: Int)
    fun cancel()
}

/**
 * Hẹn MỘT lần nhắc kế tiếp bằng AlarmManager. Khi báo thức chạy, [ReminderReceiver] hiện thông báo
 * rồi hẹn tiếp cho ngày hôm sau.
 *
 * Không dùng setInexactRepeating vì với lịch lặp hằng ngày, Android có thể dời thông báo nhiều giờ.
 * Nếu được phép báo thức chính xác thì thông báo đến đúng giờ; nếu không, có thể trễ vài phút.
 * Cả hai cách đều chạy được khi máy đang ở chế độ tiết kiệm pin (Doze).
 */
class AlarmReminderScheduler(context: Context) : ReminderScheduler {

    private val appContext = context.applicationContext
    private val alarmManager = appContext.getSystemService(AlarmManager::class.java)

    override fun schedule(hour: Int, minute: Int) {
        val trigger = ReminderTime.nextTriggerMillis(System.currentTimeMillis(), hour, minute)
        val intent = reminderIntent()
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S || alarmManager.canScheduleExactAlarms()) {
            try {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, intent)
                return
            } catch (e: SecurityException) {
                // Quyền báo thức chính xác vừa bị thu hồi: dùng cách không chính xác bên dưới.
            }
        }
        alarmManager.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, trigger, intent)
    }

    override fun cancel() {
        alarmManager.cancel(reminderIntent())
    }

    private fun reminderIntent(): PendingIntent = PendingIntent.getBroadcast(
        appContext,
        REQUEST_CODE,
        Intent(appContext, ReminderReceiver::class.java),
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
    )

    companion object {
        private const val REQUEST_CODE = 3001

        /** Android 12+ cần người dùng cho phép "Báo thức và lời nhắc" để thông báo đến đúng giờ. */
        fun canScheduleExact(context: Context): Boolean =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.S ||
                context.getSystemService(AlarmManager::class.java).canScheduleExactAlarms()

        /** Mở trang cho phép báo thức chính xác (chỉ có từ Android 12). */
        fun exactAlarmSettingsIntent(context: Context): Intent? =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM, Uri.fromParts("package", context.packageName, null))
            } else {
                null
            }
    }
}
