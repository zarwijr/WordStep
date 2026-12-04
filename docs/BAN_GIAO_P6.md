# Bàn giao P6 – Nhắc học và kiểm thử

## Đã làm

Màn hình `settings` (nút ⚙ ở Trang chủ) nay là **Cài đặt nhắc học** thật:

- Bật/tắt nhắc học mỗi ngày, chọn giờ bằng ô nhập giờ hoặc 4 giờ gợi ý (07:00, 12:30, 20:00, 21:30).
- Đến giờ, app gửi thông báo với giọng “lầy”, mỗi ngày một câu khác (12 câu trong `ReminderMessages.kt`). Chạm vào thông báo để mở WordStep. Nút gửi thử chọn ngẫu nhiên một câu.
- Nút **Gửi thử thông báo** để kiểm tra ngay, không cần chờ đến giờ (dùng khi demo).
- Cài đặt được lưu bằng SharedPreferences, giữ lại sau khi tắt app. Mỗi lần chỉ hẹn một lần nhắc kế tiếp; khi thông báo hiện, app hẹn tiếp cho ngày hôm sau. Sau khi khởi động lại máy, cài lại app hoặc mở màn hình cài đặt, nhắc học được hẹn lại.
- Android 12+: nếu chưa cho phép “Báo thức và lời nhắc”, thông báo có thể trễ vài phút; màn hình có nút mở trang cho phép.
- Xử lý lỗi: Android 13+ hỏi quyền thông báo; nếu bị từ chối, app hiện cảnh báo kèm nút mở cài đặt thông báo. Giờ không hợp lệ hoặc lỗi hẹn giờ đều báo bằng chữ và giữ nguyên cài đặt cũ.

## Cấu trúc (MVVM)

| File (trong `reminder/` nếu không ghi đường dẫn) | Vai trò |
| --- | --- |
| `ReminderSettings.kt` | Dữ liệu cài đặt và hàm thuần tính giờ nhắc kế tiếp |
| `ReminderStore.kt` | Lưu/đọc cài đặt (SharedPreferences) |
| `ReminderScheduler.kt` | Hẹn/hủy nhắc bằng AlarmManager |
| `ReminderNotifier.kt` | Kênh thông báo, quyền, hiển thị thông báo |
| `ReminderMessages.kt` | 12 câu nhắc, mỗi ngày một câu |
| `ReminderReceivers.kt` | Nhận báo thức và hẹn lại sau khi khởi động máy |
| `ReminderViewModel.kt` | Trạng thái màn hình qua `StateFlow` |
| `ui/reminder/ReminderSettingsScreen.kt` | Giao diện Compose |

Thay đổi ngoài thư mục `reminder/`: route `settings` trong `WordStepApp.kt`, quyền và receiver trong `AndroidManifest.xml`, thư viện JUnit trong `app/build.gradle.kts`, icon `res/drawable/ic_reminder.xml`.

## Chạy unit test

Android Studio: chuột phải thư mục `app/src/test` → **Run 'Tests in ...'**. Hoặc chạy trong Terminal:

```
gradlew testDebugUnitTest
```

Có 20 test: `ReminderTimeTest` (tính giờ nhắc kế tiếp, qua ngày, qua năm, kiểm tra giờ hợp lệ), `ReminderViewModelTest` (bật/tắt, đổi giờ, thiếu quyền, lỗi hẹn giờ), `ReminderMessagesTest` (nội dung thông báo theo ngày) và `ReminderEventsTest` (hẹn lại sau khởi động máy, cập nhật app, đổi quyền báo thức). Các bạn P2–P5 có thể thêm test cho phần mình vào `app/src/test`.

## Checklist kiểm thử thủ công

Checklist toàn luồng có ghi thiết bị và bước tái hiện: [CHECKLIST_KIEM_THU_P6.md](CHECKLIST_KIEM_THU_P6.md). Phần dưới là các bước riêng cho nhắc học.

### Nhắc học

- [ ] Trang chủ → ⚙ → bật nhắc học. Android 13+ hiện hộp thoại xin quyền.
- [ ] Từ chối quyền → thấy cảnh báo và nút “Mở cài đặt thông báo”.
- [ ] Bấm “Gửi thử thông báo” → thông báo xuất hiện, chạm vào mở lại app.
- [ ] Chọn giờ cách hiện tại 2–3 phút, khóa máy, chờ thông báo. Đã cho phép nhắc đúng giờ thì thông báo đến đúng phút.
- [ ] Sau khi thông báo hiện, mở lại cài đặt nhắc học: vẫn đang bật (lần nhắc ngày mai đã được hẹn).
- [ ] Tắt app rồi mở lại → giờ và trạng thái bật vẫn giữ.
- [ ] Xoay ngang màn hình cài đặt và hộp thoại chọn giờ → không bị che nút.
- [ ] Luồng chính: 3 chủ đề → Danh sách từ → Flashcard → Quiz → Kết quả → Về trang chủ.
- [ ] Từ đã lưu, Tiến độ mở được và quay về Trang chủ.
- [ ] Chụp màn hình lỗi (nếu có) gửi nhóm kèm tên bước.
