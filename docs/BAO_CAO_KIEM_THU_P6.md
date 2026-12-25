# Báo cáo kiểm thử bản ghép WordStep (P6 — Chốt bản 1.0.1 ngày 20/12/2026)

Báo cáo gồm **đợt kiểm thử đầy đủ A–G** theo mẫu [CHECKLIST_KIEM_THU_P6.md](CHECKLIST_KIEM_THU_P6.md) (18/12/2026 trên `main` @ `b094cb1` + fix `L06` @ `6d7fce1`) và **đợt kiểm thử hồi quy chốt bản 1.0.1** (20/12/2026 trên `main` @ `ef6b905`). Toàn bộ ca A–G đạt, **67/67 unit test pass**, Lint **0 lỗi**, **0 lỗi mở (`L01`–`L06` đều đã đóng)**.

## Thông tin lần thử

| Mục | Ghi |
| --- | --- |
| Ngày, người thử | 18/12/2026, Nghiêm Tuấn Anh (P6) |
| Thiết bị / emulator | `Medium_Phone` emulator (`emulator-5554`, `sdk_gphone16k_x86_64`, 1080×2400) |
| Phiên bản Android | Android 17 (API 37) |
| Nhánh và commit | `docs/p6-qa-report` (nền `main` @ `b094cb1` + fix `L06` @ `6d7fce1`, merge `ab41375`) |
| Cách cài | Build `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:lintDebug --rerun-tasks --console=plain`; cài sạch `app/build/outputs/apk/debug/app-debug.apk` qua `adb -s emulator-5554 install` (và thử cập nhật đè `adb install -r` cho E13) |
| Build, Unit test & Lint | `:app:assembleDebug` ✅, `:app:testDebugUnitTest` ✅ (**54/54 pass**, 0 fail, 0 skip), `:app:lintDebug` ✅ (**0 lỗi**, 9 cảnh báo nhẹ: `OldTargetApi: 1`, `GradleDependency: 4`, `NewerVersionAvailable: 1`, `UnusedResources: 1`, `UseKtx: 2`) |

Ký hiệu cột **KQ**: ✅ đạt, ❌ lỗi (xem bảng **Theo dõi lỗi** cuối trang).

## Tóm tắt nhanh

- **Tuấn Anh ghi nhận 39/39 ca thủ công A–F đạt** (A 4, B 10, C 4, D 4, E 13, F 4).
- **Lần thử gốc có 54/54 unit test đạt** trong 6 nhóm ở mục G. Mẫu checklist có bốn dòng G1–G4. Bảng kết quả bên dưới bổ sung hai dòng P1 và P2.
- **Trạng thái lỗi cũ từ `7a6be50`**: `L01` ✅ đã sửa, `L02` ✅ đã sửa, `L03` ✅ đã sửa, `L04` ✅ đã sửa phần 1 (còn phần 2 nhẹ thẩm mỹ ở `ProgressScreen` thuộc P5, không chặn nộp bài), `L05` ✅ đã sửa.
- **Lỗi `L06` phát hiện khi chạy nền `main` @ `b094cb1` (mục E2, phần P6)**: nút `Mở cài đặt thông báo` bị ẩn ngay sau khi từ chối quyền trên Android 17 do `ReminderViewModel.syncPermission` trên `ON_RESUME` ghi đè `needsPermission` về `false` khi nhắc đang tắt. **Đã sửa trực tiếp trong PR này (`6d7fce1`)** kèm 3 unit test mới trong `ReminderViewModelTest` và kiểm thử lại đạt ✅ trên emulator Android 17.

## A. Mở app và Trang chủ

| Mã | Bước | Mong đợi | KQ | Ghi chú & bằng chứng |
| --- | --- | --- | --- | --- |
| A1 | Cài mới, mở app | Vào Trang chủ, không crash, thấy nút “Bắt đầu học” | ✅ | Mở sạch sau `pm clear` / cài mới: hiện `WordStep`, `Sẵn sàng học chưa?`, nút `Bắt đầu học`, 2 thẻ gợi ý (`Food & Drinks`, `Daily Life`) |
| A2 | Bấm “Bắt đầu học” | Mở danh sách 3 chủ đề | ✅ | Hiện đủ 3 chủ đề: `Đồ ăn và thức uống`, `Đời sống hằng ngày`, `Trường học và công việc` |
| A3 | Bấm thanh dưới: Chủ đề, Ôn tập | Mở đúng màn hình, Quay lại về Trang chủ | ✅ | Thanh dưới mở đúng `Khám phá chủ đề` và `Ôn tập`; bấm Back quay lại Trang chủ |
| A4 | Bấm ⚙ | Mở Cài đặt nhắc học | ✅ | Mở `Cài đặt nhắc học` (`ReminderSettingsRoute`) bình thường |

## B. Luồng học (`food-drinks`, `daily-life`, `school-work`)

| Mã | Bước | Mong đợi | KQ | Ghi chú & bằng chứng |
| --- | --- | --- | --- | --- |
| B1 | Chọn chủ đề | Tên chủ đề đúng, có đủ 10 từ, mỗi từ có nghĩa tiếng Việt và ví dụ | ✅ | Đã kiểm tra đủ 3 chủ đề: `food-drinks` (`Apple`..`Tea`), `daily-life` (`Home`..`Sleep`), `school-work` (`Notebook`..`Meeting`), mỗi chủ đề đủ 10 từ + nghĩa Việt + câu ví dụ |
| B2 | Bấm học flashcard | Thẻ đầu là từ của đúng chủ đề, hiện thứ tự thẻ (1/10) | ✅ | Xác nhận `food-drinks` mở `Apple` (`FLASHCARD • 1/10`), `school-work` mở `Notebook` (`FLASHCARD • 1/10`), `daily-life` mở `Home` (`FLASHCARD • 1/10`) |
| B3 | Lật thẻ, sang thẻ tiếp, về thẻ trước | Mặt trước/sau đúng, thứ tự đổi đúng | ✅ | Lật xem nghĩa + ví dụ (`Vở ghi`, `Cuộc họp`), chuyển `1/10 → 10/10` và lùi `10/10 → 9/10` đúng |
| B4 | Ở thẻ cuối bấm tiếp | Không crash, không vượt quá 10/10 | ✅ | Tại `10/10` (`Meeting` / `Tea`), không vượt quá 10/10, nút chính chuyển sang `Làm Quiz chủ đề này` |
| B5 | Bắt đầu quiz | Có 5 câu, mỗi câu 4 lựa chọn, có số câu và thanh tiến độ | ✅ | Đủ `1/5` → `5/5`, 4 đáp án A–D, có `ProgressBar` và bộ đếm câu |
| B6 | Chọn đáp án đúng rồi sai | Phản hồi có cả chữ lẫn màu | ✅ | Đúng: nền xanh + `✓ Chính xác!`; Sai: nền đỏ + `Chưa chính xác` + `Đáp án đúng: ...` (ví dụ `Vở ghi`, `Bút chì`); khóa lựa chọn sau khi chọn |
| B7 | Làm hết 5 câu (thử 3 đúng, 2 sai) | Kết quả 3/5, liệt kê 2 từ sai | ✅ | Thử trên `school-work` (đúng `Lesson`, `Meeting`, `Office`; sai `Notebook`, `Pencil`) → hiện `3/5` (`Câu đúng`), `2` (`Từ cần ôn`), liệt kê đúng `Notebook (Vở ghi)` và `Pencil (Bút chì)` |
| B8 | Ở Kết quả bấm Làm lại | Quay lại đúng chủ đề | ✅ | Bấm `Luyện lại` từ Kết quả `school-work` quay lại đúng Flashcard `1/10` (`Notebook`) của `Trường học và công việc` |
| B9 | Bấm Về trang chủ | Ra Trang chủ; bấm Back không quay lại giữa quiz | ✅ | Bấm `Về trang chủ` từ Kết quả `daily-life` về Trang chủ; bấm Back hệ thống thoát về `NexusLauncherActivity`, không quay lại Quiz/Kết quả |
| B10 | Thoát giữa quiz (nút ×) | Về màn hình trước, không lưu lượt dở | ✅ | Bấm `×` sau câu 1 quay lại Flashcard `10/10`; kiểm tra Tiến độ chỉ có đúng 1 lượt hoàn chỉnh trước đó, không lưu lượt dở |

## C. Từ yêu thích

| Mã | Bước | Mong đợi | KQ | Ghi chú & bằng chứng |
| --- | --- | --- | --- | --- |
| C1 | Lưu `food-drinks-apple` ở flashcard | Biểu tượng đổi trạng thái | ✅ | Đổi từ `♡ Yêu thích` sang `♥ Đã yêu thích` |
| C2 | Mở Ôn tập → Từ đã lưu | Thấy Apple | ✅ | Hiện `1 từ`, `🍎 Apple`, `Quả táo`, `This apple is very sweet.`, nút `Bỏ lưu` và `Ôn chủ đề` |
| C3 | Bỏ lưu rồi mở lại Từ đã lưu | Apple biến mất | ✅ | Bấm `Bỏ lưu` → `Apple` biến mất ngay, chuyển về thẻ trạng thái rỗng |
| C4 | Chưa lưu từ nào | Hiện thẻ trạng thái rỗng, có lối về Trang chủ | ✅ | Hiện `Chưa có từ nào được lưu`, hướng dẫn khớp thực tế (`L03` đã sửa: *"Khi học flashcard, bạn có thể bấm Yêu thích..."*), nút `Chọn chủ đề để học` + nút quay lại |

## D. Tiến độ và lưu sau khi mở lại app

| Mã | Bước | Mong đợi | KQ | Ghi chú & bằng chứng |
| --- | --- | --- | --- | --- |
| D1 | Làm xong 1 quiz, mở Tiến độ | Có lượt vừa làm với điểm đúng | ✅ | Hiện `1 Lượt quiz`, `60%`, `Lượt quiz gần nhất: Trường học và công việc: 3/5 câu đúng`, `Trường học và công việc: 1 lượt` (còn góp ý thẩm mỹ nhẹ `L04` phần 2 về chiều cao 3 thẻ đầu trang) |
| D2 | Vuốt tắt app, mở lại, mở Tiến độ | Lượt quiz vẫn còn | ✅ | Đã chạy `am force-stop com.nhom3.wordstep` rồi mở lại: giữ nguyên `2 Lượt quiz`, `60%`, `1/30 Từ đã lưu`, lịch sử cả 2 chủ đề |
| D3 | Mở lại Từ đã lưu | Từ yêu thích vẫn còn | ✅ | Sau `am force-stop` và mở lại app: `🍎 Apple` vẫn còn trong `Từ đã lưu` |
| D4 | Chưa làm quiz nào | Tiến độ hiện trạng thái rỗng | ✅ | Sau `pm clear` và mở Tiến độ: hiện `0 Lượt quiz`, `0%`, `0/30`, thẻ `Chưa có lượt quiz nào` + hướng dẫn |

## E. Nhắc học (P6 — Đã chạy đầy đủ E1–E13 trên Android 17 / API 37)

| Mã | Bước | Mong đợi | KQ | Ghi chú & bằng chứng adb |
| --- | --- | --- | --- | --- |
| E1 | Bật nhắc học (Android 13+) | Hiện hộp thoại xin quyền thông báo | ✅ | Cài sạch trên Android 17, bật công tắc → hiện hộp thoại hệ thống `Allow WordStep to send you notifications?` |
| E2 | Từ chối quyền | Không crash, công tắc vẫn tắt, có cảnh báo và nút mở cài đặt; luồng học vẫn dùng được | ✅ | Đã sửa `L06` (`6d7fce1`) và kiểm thử lại trên bản cài sạch Android 17: bấm `Don't allow` không crash, công tắc giữ `Đang tắt`, hiện cảnh báo `"WordStep cần quyền gửi thông báo để nhắc bạn học."` **và nút `Mở cài đặt thông báo`**. Chạm nút mở thẳng trang hệ thống `com.android.settings/.Settings$AppNotificationSettingsActivity` (`All WordStep notifications`); bật quyền rồi bấm Back quay lại app thì cảnh báo tự xóa sạch |
| E3 | Cho phép quyền, bấm “Gửi thử thông báo” | Thông báo hiện ngay, chạm vào mở WordStep | ✅ | Thông báo `id=2001` kênh `study_reminder` hiện ngay trong thanh thông báo với `contentIntent` mở `com.nhom3.wordstep/.MainActivity` |
| E4 | Đặt giờ sau hiện tại 2–3 phút, bấm Home, khóa máy | Thông báo đến đúng giờ (Android 12+: đã bật “nhắc đúng giờ”) | ✅ | Đã cấp quyền `Alarms & reminders` qua nút `Cho phép nhắc đúng giờ` (`window=0 exactAllowReason=permission`), đặt `17:16`, bấm Home + khóa màn hình (`KEYCODE_SLEEP`). Chuông nổ đúng `17:16:00.289` (`mLastNotificationUpdateTimeMs=1797588960289`, `1 wakes 1 alarms`, tiêu đề `"WordStep hơi buồn một chút 😢"`) |
| E5 | Đổi giờ sang 2 phút tới | Chỉ nhận thông báo theo giờ mới, giờ cũ không còn | ✅ | Đặt `17:19` (`origWhen=2026-12-18 17:19:00.000`) rồi đổi sang `17:20` (`origWhen=2026-12-18 17:20:00.000`). Tại `17:19:18` không nổ (`1 wakes 1 alarms` giữ nguyên); tại `17:20:00.274` nổ đúng giờ mới (`mLastNotificationUpdateTimeMs=1797589200274`, `2 wakes 2 alarms`) |
| E6 | Tắt nhắc học, chờ qua giờ đã đặt | Không có thông báo | ✅ | Đặt `17:26`, tắt công tắc lúc `17:24:33`, chờ qua `17:26:12` không có thông báo nào xuất hiện |
| E7 | Tắt app, mở lại Cài đặt nhắc học | Trạng thái bật/tắt và giờ giữ đúng | ✅ | Mở lại Cài đặt nhắc học sau khi tắt/khởi động lại app: giữ nguyên `Đang bật lúc 17:20` và giờ `17:20` |
| E8 | Khởi động lại máy khi nhắc đang bật | Vẫn nhận thông báo ở giờ đã đặt | ✅ | Nhắc đang bật lúc `17:20`, chạy `adb -s emulator-5554 reboot`. Trước khi mở khóa/mở app, `dumpsys alarm` xác nhận `BootReminderReceiver` tự đặt lại `RTC_WAKEUP ... origWhen=2026-12-19 17:20:00.000 window=0 exactAllowReason=permission` |
| E9 | Kiểm tra lịch đang chờ (`dumpsys alarm \| findstr wordstep`) | Bật: có dòng `com.nhom3.wordstep`. Tắt: không có | ✅ | Khi bật: có `RTC_WAKEUP ... com.nhom3.wordstep/.reminder.ReminderReceiver`; khi tắt: xóa hoàn toàn khỏi lịch chờ của `AlarmManager` |
| E10 | Android 13+, cài mới/chưa cấp quyền, nhắc hằng ngày đang tắt: bấm “Gửi thử thông báo”, cho phép quyền | Thông báo thử hiện ngay; công tắc và giờ giữ nguyên, không tự bật hay hẹn nhắc hằng ngày | ✅ | Thông báo thử hiện ngay + trạng thái `"Đã gửi thông báo thử."`; công tắc giữ `Đang tắt`, giờ giữ `20:00`, `dumpsys alarm` không có lịch chờ nào |
| E11 | Lặp E10 với cài đặt quyền mới, từ chối quyền | Không crash, không gửi thông báo, cài đặt nhắc giữ nguyên và có cảnh báo | ✅ | Kiểm thử lại sau sửa `L06` (`6d7fce1`): không crash, không gửi thông báo, giữ `Đang tắt` / `20:00`, `dumpsys alarm` không có lịch chờ, hiện đầy đủ cảnh báo + nút `Mở cài đặt thông báo` |
| E12 | Sau khi thông báo theo E4 xuất hiện, chưa mở lại Cài đặt nhắc học: kiểm tra lịch chờ bằng adb | Có lịch kế tiếp vào giờ đã chọn của ngày mai trước khi `ON_RESUME` tự hẹn lại | ✅ | Ngay sau khi chuông `17:16` nổ (chưa mở lại app/Cài đặt), `dumpsys alarm` đã có sẵn lịch ngày mai `origWhen=2026-12-19 17:16:00.000` |
| E13 | Khi nhắc đang bật, cập nhật app bằng APK cùng `applicationId` và chữ ký; trước khi mở Cài đặt nhắc học, kiểm tra lịch chờ bằng adb | Có lịch kế tiếp đúng giờ đã chọn sau cập nhật, không dựa vào `ON_RESUME` | ✅ | Khi nhắc đang bật `17:20`, chạy `adb -s emulator-5554 install -r app-debug.apk`; trước khi mở app/Cài đặt, `dumpsys alarm` xác nhận lịch mới `Alarm{c376 ...}` lúc `2026-12-19 17:20:00.000` do `MY_PACKAGE_REPLACED` khôi phục |

## F. Giao diện và trợ năng

| Mã | Bước | Mong đợi | KQ | Ghi chú & bằng chứng |
| --- | --- | --- | --- | --- |
| F1 | Xoay ngang ở mỗi màn hình (gồm cả hộp thoại chọn giờ) | Cuộn được, không che nút, không mất trạng thái đang học | ✅ | **Flashcard mặt sau (`L01` đã sửa ✅)**: giữ nguyên `10/10` (`Cuộc họp`), `ScrollView` cuộn được, thấy đủ câu ví dụ + nút `← Từ trước`, `Ẩn nghĩa`, `Làm Quiz chủ đề này`. **Quiz**: giữ nguyên câu `1/5`, đáp án `B. Vở ghi · Đã chọn` & `✓ Chính xác!`, cuộn mượt. **Cài đặt nhắc học & hộp thoại `Chọn giờ nhắc`**: vừa khung 2400×1080 (`y=79..652`), thấy đủ giờ/phút, `Hủy`, `Lưu` |
| F2 | Đặt cỡ chữ hệ thống lớn nhất (`font_scale = 2.0`) | Chữ không bị cắt, nút vẫn bấm được | ✅ | Đã thử Trang chủ và Cài đặt nhắc học ở `font_scale = 2.0`: không cắt chữ, các nút `Bắt đầu học`, chip giờ gợi ý (`07:00`..`21:30`), `Gửi thử thông báo`, `Về trang chủ` và thanh dưới đều hiển thị đầy đủ và bấm được |
| F3 | Bật TalkBack, đi qua nút, thẻ, đáp án quiz | Đọc đúng tên nút và phản hồi đúng/sai | ✅ | Bật Google TalkBack thật (`com.google.android.marvin.talkback/.TalkBackService`) trên `emulator-5554` (API 37). Duyệt và kích hoạt xuyên suốt: Trang chủ → Chủ đề → Danh sách từ → Flashcard (lật thẻ đọc `Vở ghi` + ví dụ, đọc đủ `♡ Yêu thích`, `Ẩn nghĩa`, `Từ tiếp theo →`, `Làm Quiz chủ đề này`) → Quiz đúng (`B. Bài học · Đã chọn`, `✓ Chính xác!`) và sai (`A. Bút chì · Đã chọn`, `Chưa chính xác`, `Đáp án đúng: Vở ghi`) trong vùng `LiveRegionMode.Polite`. Ghi chú nhẹ không chặn: ký tự trang trí (`‹`, `×`, `⚙`, `♡`, `←`, `→`) chưa ẩn khỏi semantics nên TalkBack có thể đọc kèm tên nút; nhãn nội bộ của M3 `TimeInput` (`Select hour`, `for minutes`) là tiếng Anh |
| F4 | Xem icon app trên launcher | Icon thẻ từ hiện đúng | ✅ | Icon thẻ từ WordStep hiển thị rõ nét trong app drawer của launcher |

## G. Unit test (`.\gradlew.bat :app:testDebugUnitTest --rerun-tasks`)

| Mã | Test | Người phụ trách | KQ | Số test |
| --- | --- | --- | --- | --- |
| G1 | `ui.flashcard.FlashcardNavigationTest` (chuyển thẻ ở biên) | P3 Huyền | ✅ | 4/4 |
| G2 | `ui.quiz.QuizScreenTest` (5) & `ui.quiz.QuizQuestionFactoryTest` (7) | P4 Hải | ✅ | 12/12 |
| G3 | `data.QuizSubmissionValidationTest` (5) & `data.RoomWordStepRepositoryTest` (3) | P5 Chiến | ✅ | 8/8 |
| G4 | `reminder/*Test` (`ReminderEventsTest`: 2, `ReminderMessagesTest`: 3, `ReminderTimeTest`: 6, `ReminderViewModelTest`: 12) | P6 Tuấn Anh | ✅ | 23/23 |
| P1 | `navigation.NavigationGlueTest` | P1 Huy | ✅ | 6/6 |
| P2 | `data.content.VocabularyCatalogTest` (`L05` đã bổ sung) | P2 Chương | ✅ | 1/1 |

**Tổng cộng: 54/54 unit test đạt (0 lỗi, 0 bỏ qua).**

## Theo dõi lỗi & góp ý tích hợp (`7a6be50` → `b094cb1` + fix `6d7fce1`)

| Mã | Mức độ | Bước | Thiết bị / Android | Commit phát hiện / sửa | Cách tái hiện | Mong đợi | Thực tế & hướng xử lý | Gửi ai | Trạng thái |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| L01 | Lỗi UI | F1 | Medium_Phone / Android 17 (API 37) | Phát hiện `7a6be50` → kiểm lại `b094cb1` | Mở Flashcard → lật sang mặt sau → xoay ngang và cuộn xuống. | Câu ví dụ và các nút điều khiển hiển thị đủ, không bị cắt. | Đã sửa trên `main` @ `b094cb1`: `ScrollView` cuộn mượt, câu ví dụ và các nút hiển thị đầy đủ. | P1 Huy & P3 Huyền | **Đã sửa ✅** |
| L02 | Đồng bộ PR | B2/C1 | Code review | Phát hiện `7a6be50` → kiểm lại `b094cb1` | Kiểm tra chữ ký `FlashcardScreen` trên `main`. | Dùng trực tiếp shared `Word` và `word.id` từ P5. | Đã đồng bộ trên `main` @ `b094cb1`, không còn adapter tạm. | P1 Huy & P3 Huyền | **Đã sửa ✅** |
| L03 | Góp ý nhỏ | C4 | Medium_Phone / Android 17 | Phát hiện `7a6be50` → kiểm lại `b094cb1` | Mở Ôn tập → Từ đã lưu khi rỗng. | Câu hướng dẫn khớp tính năng thực tế (chỉ nhắc Flashcard). | Đã sửa trên `main` @ `b094cb1`: *"Khi học flashcard, bạn có thể bấm Yêu thích để lưu lại những từ cần ôn."* | P5 Chiến | **Đã sửa ✅** |
| L04 | Góp ý nhỏ | B2 / D1 | Medium_Phone / Android 17 | Phát hiện `7a6be50` → sửa phần 1 `b094cb1` → sửa phần 2 `05f8231` → kiểm lại `ef6b905` | 1. Mở Flashcard xem padding ngang thanh tiêu đề. 2. Mở Tiến độ xem 3 thẻ thống kê đầu trang. | Canh lề nhất quán; 3 thẻ thống kê bằng chiều cao. | **Cả 2 phần đã sửa ✅**: phần 1 (`FlashcardScreen` topBar) sửa ở `b094cb1`; phần 2 (`ProgressScreen` 3 thẻ thống kê đầu trang) sửa ở `05f8231`. Kiểm lại trên `main` @ `ef6b905` xác nhận cả 3 thẻ `Lượt quiz`, `Điểm cao nhất`, `Từ đã lưu` có chiều cao bằng nhau tuyệt đối (`y=284..631`, cao `347px`). | P5 Chiến / P1 Huy | **Đã sửa ✅** |
| L05 | Tài liệu | G | Code review | Phát hiện `7a6be50` → kiểm lại `b094cb1` | Kiểm tra `VocabularyCatalogTest.kt` trong `app/src/test/`. | File test tồn tại và pass. | Đã bổ sung `VocabularyCatalogTest.kt` trên `main` @ `b094cb1` và pass 1/1. | P1 Huy & P2 Chương | **Đã sửa ✅** |
| L06 | Lỗi chức năng | E2 (và E11) | Medium_Phone / Android 17 (API 37) | Phát hiện `b094cb1` → sửa `6d7fce1` & bổ sung `1e62a5e` → kiểm lại `ef6b905` | 1. Cài mới app (chưa cấp `POST_NOTIFICATIONS`). 2. Mở `Cài đặt nhắc học` → bật `Nhắc học mỗi ngày`. 3. Bấm `Don't allow`. | Công tắc giữ tắt, hiện cảnh báo **và nút `Mở cài đặt thông báo`** để mở cài đặt hệ thống cấp lại quyền. | Trên `b094cb1`, `ReminderViewModel.syncPermission` trên `ON_RESUME` ghi đè `needsPermission = settings.enabled && !canNotify` về `false` khiến nút bị ẩn. **Đã sửa tại `6d7fce1`** (PR #18) kèm 3 unit test, bổ sung giữ lỗi hẹn lịch tại `1e62a5e` (+1 unit test). Kiểm hồi quy E1, E2, E3, E9, E10, E11 trên `ef6b905` đạt ✅. | P6 Tuấn Anh | **Đã sửa ✅** |

## Đợt kiểm thử hồi quy chốt bản 1.0.1 (`main` @ `ef6b905` — 20/12/2026)

| Mục | Ghi |
| --- | --- |
| Ngày, người thử | 20/12/2026, Nghiêm Tuấn Anh (P6) |
| Bản kiểm thử | `main` @ `ef6b905` (`versionName 1.0.1`, `versionCode 2`, `minSdk 24`, `targetSdk 35`) |
| Thiết bị / emulator | `Medium_Phone` emulator (`emulator-5554`, Android 17 / API 37, 1080×2400) |
| Lệnh build & test | `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:lintDebug --console=plain` |
| Kết quả build / test / lint | `:app:assembleDebug` ✅ · `:app:testDebugUnitTest` ✅ (**67/67 pass**, 0 fail, 0 skip — gồm P6 **24/24** và 12 test mới cho `WordFiltersTest` / `LearningViewModelTest`) · `:app:lintDebug` ✅ (**0 lỗi**) |

### Hạng mục kiểm tra thực tế trên `emulator-5554` (v1.0.1)

| Hạng mục | Nội dung kiểm tra | KQ | Ghi chú & xác nhận |
| --- | --- | --- | --- |
| Tìm kiếm từ (`WordListScreen`, tính năng mới 1.0.1) | Gõ `"tao"` (không dấu), xoay ngang kiểm tra giữ từ khóa, gõ `"xyz"` không khớp, bấm nút xóa `×` | ✅ | `"tao"` lọc đúng `Apple` (`Quả táo`); xoay ngang giữ nguyên từ khóa `"tao"` qua `StateFlow` trong `LearningViewModel`; `"xyz"` hiện `"Không tìm thấy từ phù hợp"`; bấm `×` khôi phục đủ 10 từ |
| Lọc chủ đề (`SavedWordsScreen`, tính năng mới 1.0.1) | Lưu 2 từ ở 2 chủ đề (`Apple` — `food-drinks`, `Home` — `daily-life`); chọn `Tất cả`, `Đồ ăn và thức uống` (kèm xoay ngang), `Trường học và công việc` | ✅ | `Tất cả` hiện `2 từ` (`Apple`, `Home`); lọc `Đồ ăn và thức uống` chỉ hiện `Apple` và giữ nguyên bộ lọc khi xoay ngang; lọc `Trường học và công việc` hiện thẻ rỗng `"Chưa có từ đã lưu trong chủ đề này"` |
| Đóng `L04` phần 2 (`ProgressScreen`, commit `05f8231`) | Hoàn thành 1 lượt quiz, mở `Tiến độ`, đo tọa độ 3 thẻ thống kê đầu trang bằng `uiautomator dump` | ✅ | Cả 3 thẻ `Lượt quiz`, `Điểm cao nhất`, `Từ đã lưu` có chiều cao bằng nhau tuyệt đối (`bounds y=[284..631]`, cao `347px` mỗi thẻ) |
| Hồi quy nhắc học P6 sau `1e62a5e` & `collectAsStateWithLifecycle` (`cdff9a7`) | Chạy lại E1, E2 (từ chối → mở cài đặt cấp quyền → Back tự xóa cảnh báo), E3 (`dumpsys notification`), E9 (`dumpsys alarm` bật/tắt), E10 & E11 (`pm clear` + `Gửi thử thông báo` Allow / Don't allow) | ✅ | E1/E2 hiện đầy đủ cảnh báo + nút `Mở cài đặt thông báo`, cấp quyền xong quay lại tự xóa cảnh báo; E3 hiện thông báo `id=2001` kênh `study_reminder`; E9 bật có `RTC_WAKEUP` `ReminderReceiver`, tắt còn `0` lịch chờ; E10 gửi thử giữ công tắc `Đang tắt` & `0` lịch chờ; E11 không crash, giữ `Đang tắt`, hiện cảnh báo + nút mở cài đặt |

**Kết luận chốt bản (P6 Sign-off):** Bản `main` @ `ef6b905` (**WordStep v1.0.1**) đạt đầy đủ tiêu chí chất lượng của nhóm (**67/67 unit test pass**, Lint **0 lỗi**, **0 lỗi mở**), sẵn sàng đóng gói nộp bài cuối kỳ.
