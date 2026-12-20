package com.nhom3.wordstep.reminder

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ReminderUiState(
    val settings: ReminderSettings = ReminderSettings(),

    val needsPermission: Boolean = false,
    val message: String? = null,
    val isError: Boolean = false,
)

/**
 * State of the reminder settings screen (`ReminderSettingsScreen`, route `settings`).
 *
 * **State:** [ReminderUiState]: whether the daily reminder is on and at what time, whether the
 * notification permission is missing, and the last message or error for the user. Settings are
 * read from and saved to [ReminderStore]; [ReminderScheduler] sets the next alarm.
 *
 * **Why StateFlow and not LiveData:** the rest of the app already uses coroutines and Flow, and
 * Compose reads this state with `collectAsStateWithLifecycle` like every other screen. The course
 * brief (II.3) lists StateFlow. The state survives rotation because the ViewModel does.
 *
 * **Errors:** an invalid time or a scheduling failure becomes a message with `isError = true`
 * instead of a crash.
 */
class ReminderViewModel(
    private val store: ReminderStore,
    private val scheduler: ReminderScheduler,
) : ViewModel() {

    private val _uiState = MutableStateFlow(ReminderUiState(settings = store.load()))
    val uiState: StateFlow<ReminderUiState> = _uiState.asStateFlow()

    fun syncPermission(canNotify: Boolean) {
        val settings = _uiState.value.settings
        _uiState.update { state ->
            if (canNotify) {
                state.copy(
                    needsPermission = false,
                    message = if (state.needsPermission) null else state.message,
                    isError = if (state.needsPermission) false else state.isError,
                )
            } else {
                state.copy(needsPermission = settings.enabled || state.needsPermission)
            }
        }
        if (settings.enabled) {
            try {
                scheduler.schedule(settings.hour, settings.minute)
            } catch (e: Exception) {
                showError("Không thể hẹn lại nhắc học. Hãy tắt rồi bật lại.")
            }
        }
    }

    fun setEnabled(enabled: Boolean, canNotify: Boolean) {
        if (enabled && !canNotify) {
            showPermissionNeeded()
            return
        }
        val updated = _uiState.value.settings.copy(enabled = enabled)
        val message = if (enabled) "Đã bật nhắc học lúc ${updated.timeLabel} mỗi ngày." else "Đã tắt nhắc học."
        applySettings(updated, message)
    }

    fun setTime(hour: Int, minute: Int) {
        if (!ReminderTime.isValid(hour, minute)) {
            showError("Giờ nhắc không hợp lệ. Hãy chọn giờ từ 00:00 đến 23:59.")
            return
        }
        val updated = _uiState.value.settings.copy(hour = hour, minute = minute)
        val message = if (updated.enabled) "Sẽ nhắc bạn lúc ${updated.timeLabel} mỗi ngày."
        else "Đã chọn ${updated.timeLabel}. Bật nhắc học để nhận thông báo."
        applySettings(updated, message)
    }

    /** Kết quả hộp thoại xin quyền thông báo (Android 13+). */
    fun onPermissionResult(granted: Boolean) {
        if (granted) setEnabled(enabled = true, canNotify = true) else showPermissionNeeded()
    }

    fun onTestNotificationResult(shown: Boolean) {
        if (shown) _uiState.update { it.copy(message = "Đã gửi thông báo thử.", isError = false) }
        else showPermissionNeeded()
    }

    fun clearMessage() {
        _uiState.update { it.copy(message = null, isError = false) }
    }

    private fun applySettings(updated: ReminderSettings, successMessage: String) {
        try {
            if (updated.enabled) scheduler.schedule(updated.hour, updated.minute) else scheduler.cancel()
            store.save(updated)
            _uiState.update {
                it.copy(settings = updated, needsPermission = false, message = successMessage, isError = false)
            }
        } catch (e: Exception) {
            // Giữ nguyên cài đặt cũ để giao diện không báo sai trạng thái.
            showError("Không thể cập nhật nhắc học. Vui lòng thử lại.")
        }
    }

    private fun showPermissionNeeded() {
        _uiState.update {
            it.copy(
                needsPermission = true,
                message = "WordStep cần quyền gửi thông báo để nhắc bạn học.",
                isError = true,
            )
        }
    }

    private fun showError(message: String) {
        _uiState.update { it.copy(message = message, isError = true) }
    }

    class Factory(context: Context) : ViewModelProvider.Factory {
        private val appContext = context.applicationContext

        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T =
            ReminderViewModel(SharedPrefsReminderStore(appContext), AlarmReminderScheduler(appContext)) as T
    }
}
