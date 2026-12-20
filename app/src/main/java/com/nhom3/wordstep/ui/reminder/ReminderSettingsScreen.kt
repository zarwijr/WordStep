package com.nhom3.wordstep.ui.reminder

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimeInput
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelStoreOwner
import com.nhom3.wordstep.reminder.AlarmReminderScheduler
import com.nhom3.wordstep.reminder.ReminderMessages
import com.nhom3.wordstep.reminder.ReminderNotifier
import com.nhom3.wordstep.reminder.ReminderTime
import com.nhom3.wordstep.reminder.ReminderViewModel
import com.nhom3.wordstep.ui.ScreenHeader
import com.nhom3.wordstep.ui.WordStepCard
import com.nhom3.wordstep.ui.WordStepPrimaryButton
import com.nhom3.wordstep.ui.WordStepSecondaryButton
import com.nhom3.wordstep.ui.theme.WordStepSpacing

@Composable
internal fun ReminderSettingsRoute(owner: ViewModelStoreOwner, onBack: () -> Unit, onHome: () -> Unit) {
    val context = LocalContext.current.applicationContext
    val viewModel = remember(owner) {
        ViewModelProvider(owner, ReminderViewModel.Factory(context))[ReminderViewModel::class.java]
    }
    ReminderSettingsScreen(viewModel, onBack, onHome, lifecycleOwner = owner as? LifecycleOwner)
}

@Composable
internal fun ReminderSettingsScreen(
    viewModel: ReminderViewModel,
    onBack: () -> Unit,
    onHome: () -> Unit,
    lifecycleOwner: LifecycleOwner? = null,
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showTimeDialog by rememberSaveable { mutableStateOf(false) }
    var exactAlarmAllowed by remember { mutableStateOf(true) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted -> viewModel.onPermissionResult(granted) }

    val testPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission(),
    ) { granted ->
        viewModel.onTestNotificationResult(granted && ReminderNotifier.show(context, ReminderMessages.all.random()))
    }

    DisposableEffect(lifecycleOwner) {
        val refresh = {
            exactAlarmAllowed = AlarmReminderScheduler.canScheduleExact(context)
            viewModel.syncPermission(ReminderNotifier.canNotify(context))
        }
        val observer = LifecycleEventObserver { _, event -> if (event == Lifecycle.Event.ON_RESUME) refresh() }
        if (lifecycleOwner == null) refresh() else lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner?.lifecycle?.removeObserver(observer) }
    }

    fun turnOn() {
        if (ReminderNotifier.needsRuntimePermission(context)) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            viewModel.setEnabled(true, ReminderNotifier.canNotify(context))
        }
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(WordStepSpacing.screen),
        verticalArrangement = Arrangement.spacedBy(WordStepSpacing.regular),
    ) {
        ScreenHeader("Cài đặt nhắc học", onBack)
        Text("Chọn giờ để WordStep nhắc bạn ôn từ vựng mỗi ngày.", style = MaterialTheme.typography.bodyLarge)

        WordStepCard(emphasized = true) {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(WordStepSpacing.small),
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Nhắc học mỗi ngày", style = MaterialTheme.typography.titleMedium)
                    Text(
                        if (state.settings.enabled) "Đang bật lúc ${state.settings.timeLabel}" else "Đang tắt",
                        style = MaterialTheme.typography.bodyMedium,
                    )
                }
                Switch(
                    checked = state.settings.enabled,
                    onCheckedChange = { on -> if (on) turnOn() else viewModel.setEnabled(false, true) },
                    modifier = Modifier.semantics { contentDescription = "Bật nhắc học mỗi ngày" },
                )
            }
        }

        WordStepCard(onClick = { showTimeDialog = true }) {
            Text("Giờ nhắc", style = MaterialTheme.typography.titleMedium)
            Text(state.settings.timeLabel, style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary)
            Text("Chạm để chọn giờ khác", style = MaterialTheme.typography.bodyMedium)
        }

        Text("Giờ gợi ý", style = MaterialTheme.typography.titleMedium)
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(WordStepSpacing.small)) {
            ReminderTime.presets.forEach { (hour, minute) ->
                FilterChip(
                    selected = state.settings.hour == hour && state.settings.minute == minute,
                    onClick = { viewModel.setTime(hour, minute) },
                    label = { Text(ReminderTime.format(hour, minute)) },
                    modifier = Modifier.weight(1f),
                )
            }
        }

        val message = state.message
            ?: if (state.needsPermission) "Nhắc học đang bật nhưng WordStep chưa được phép gửi thông báo." else null
        if (message != null) {
            val isError = state.isError || state.needsPermission
            WordStepCard(
                modifier = Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                emphasized = !isError,
            ) {
                Text(message, color = if (isError) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onPrimaryContainer)
                if (state.needsPermission) {
                    WordStepSecondaryButton("Mở cài đặt thông báo", { openNotificationSettings(context) })
                }
            }
        }

        if (state.settings.enabled && !exactAlarmAllowed) {
            WordStepCard {
                Text("Thông báo có thể đến trễ vài phút. Để nhắc đúng giờ, hãy cho phép WordStep đặt báo thức và lời nhắc.")
                WordStepSecondaryButton("Cho phép nhắc đúng giờ", {
                    AlarmReminderScheduler.exactAlarmSettingsIntent(context)?.let { intent ->
                        try {
                            context.startActivity(intent)
                        } catch (e: ActivityNotFoundException) {
                        }
                    }
                })
            }
        }

        WordStepSecondaryButton("Gửi thử thông báo", {
            if (ReminderNotifier.needsRuntimePermission(context)) {
                testPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.onTestNotificationResult(ReminderNotifier.show(context, ReminderMessages.all.random()))
            }
        })
        WordStepPrimaryButton("Về trang chủ", onHome)
    }

    if (showTimeDialog) {
        ReminderTimeDialog(
            hour = state.settings.hour,
            minute = state.settings.minute,
            onDismiss = { showTimeDialog = false },
            onConfirm = { hour, minute ->
                showTimeDialog = false
                viewModel.setTime(hour, minute)
            },
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReminderTimeDialog(hour: Int, minute: Int, onDismiss: () -> Unit, onConfirm: (Int, Int) -> Unit) {
    val pickerState = rememberTimePickerState(initialHour = hour, initialMinute = minute, is24Hour = true)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Chọn giờ nhắc") },
        text = { TimeInput(state = pickerState) },
        confirmButton = { TextButton(onClick = { onConfirm(pickerState.hour, pickerState.minute) }) { Text("Lưu") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Hủy") } },
    )
}

private fun openNotificationSettings(context: Context) {
    try {
        context.startActivity(ReminderNotifier.notificationSettingsIntent(context))
    } catch (e: ActivityNotFoundException) {
        // Một số máy không có trang này; người dùng vẫn có thể bật thông báo trong Cài đặt hệ thống.
    }
}
