# Báo cáo kiểm thử bản ghép WordStep (P6 — Cập nhật 18/12/2026)

Báo cáo thực hiện đầy đủ theo mẫu [CHECKLIST_KIEM_THU_P6.md](CHECKLIST_KIEM_THU_P6.md) trên nhánh chính `main` @ `b094cb1` (thay thế kết quả kiểm thử cũ trên `feature/p1-navigation` @ `7a6be50`, chạy đầy đủ toàn bộ ca A–G, gồm đủ E1–E13 và TalkBack F3, không còn mục `⏭`).

## Thông tin lần thử

| Mục | Ghi |
| --- | --- |
| Ngày, người thử | 18/12/2026, Nghiêm Tuấn Anh (P6) |
| Thiết bị / emulator | `Medium_Phone` emulator (`emulator-5554`, `sdk_gphone16k_x86_64`, 1080×2400) |
| Phiên bản Android | Android 17 (API 37) |
| Nhánh và commit | `main` @ `b094cb1` (`Merge pull request #21 from zarwijr/fix/p1-use-quiz-factory`) |
| Cách cài | Build `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:lintDebug --rerun-tasks --console=plain`; cài sạch `app/build/outputs/apk/debug/app-debug.apk` qua `adb -s emulator-5554 install` (và thử cập nhật đè `adb install -r` cho E13) |
| Build, Unit test & Lint | `:app:assembleDebug` ✅, `:app:testDebugUnitTest` ✅ (**51/51 pass**, 0 fail, 0 skip), `:app:lintDebug` ✅ (**0 lỗi**, 9 cảnh báo nhẹ: `OldTargetApi: 1`, `GradleDependency: 4`, `NewerVersionAvailable: 1`, `UnusedResources: 1`, `UseKtx: 2`) |

Ký hiệu cột **KQ**: ✅ đạt, ❌ lỗi (xem bảng **Ghi lỗi** cuối trang).

## Tóm tắt nhanh

- **Tổng số ca checklist (A–G)**: 44/44 mục đã chạy thực tế trên `main` @ `b094cb1` (**43 ✅ đạt, 1 ❌ lỗi, 0 ⏭ bỏ qua**).
- **Trạng thái lỗi cũ từ `7a6be50`**: `L01` ✅ đã sửa, `L02` ✅ đã sửa, `L03` ✅ đã sửa, `L04` ✅ đã sửa phần 1 (còn phần 2 nhẹ ở `ProgressScreen`), `L05` ✅ đã sửa.
- **Lỗi mới phát hiện trên `b094cb1`**: **`L06`** (mục **E2**, chủ sở hữu **P6 Tuấn Anh**) — nút `Mở cài đặt thông báo` bị ẩn ngay sau khi từ chối quyền thông báo trên Android 17 do `ReminderViewModel.syncPermission` chạy trên `ON_RESUME` ghi đè `needsPermission` về `false` khi `settings.enabled == false`. **Đã sửa và kiểm thử lại đạt ✅ trên nhánh riêng `fix/p6-permission-settings-button` @ `6d7fce1`** (54/54 unit test pass, Lint 0 lỗi, E2 & E11 đã đạt — chờ merge vào `main`; PR #18 giữ nguyên chỉ chứa báo cáo QA).

## A. Mở app và Trang chủ

| Mã | Bước | Mong đợi | KQ | Ghi chú & bằng chứng trên `b094cb1` |
| --- | --- | --- | --- | --- |
| A1 | Cài mới, mở app | Vào Trang chủ, không crash, thấy nút “Bắt đầu học” | ✅ | Mở sạch sau `pm clear` / cài mới: hiện `WordStep`, `Sẵn sàng học chưa?`, nút `Bắt đầu học`, 2 thẻ gợi ý (`Food & Drinks`, `Daily Life`) |
| A2 | Bấm “Bắt đầu học” | Mở danh sách 3 chủ đề | ✅ | Hiện đủ 3 chủ đề: `Đồ ăn và thức uống`, `Đời sống hằng ngày`, `Trường học và công việc` |
| A3 | Bấm thanh dưới: Chủ đề, Ôn tập | Mở đúng màn hình, Quay lại về Trang chủ | ✅ | Thanh dưới mở đúng `Khám phá chủ đề` và `Ôn tập`; bấm Back quay lại Trang chủ |
| A4 | Bấm ⚙ | Mở Cài đặt nhắc học | ✅ | Mở `Cài đặt nhắc học` (`ReminderSettingsRoute`) bình thường |

## B. Luồng học (`food-drinks`, `daily-life`, `school-work`)

| Mã | Bước | Mong đợi | KQ | Ghi chú & bằng chứng trên `b094cb1` |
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

| Mã | Bước | Mong đợi | KQ | Ghi chú & bằng chứng trên `b094cb1` |
| --- | --- | --- | --- | --- |
| C1 | Lưu `food-drinks-apple` ở flashcard | Biểu tượng đổi trạng thái | ✅ | Đổi từ `♡ Yêu thích` sang `♥ Đã yêu thích` |
| C2 | Mở Ôn tập → Từ đã lưu | Thấy Apple | ✅ | Hiện `1 từ`, `🍎 Apple`, `Quả táo`, `This apple is very sweet.`, nút `Bỏ lưu` và `Ôn chủ đề` |
| C3 | Bỏ lưu rồi mở lại Từ đã lưu | Apple biến mất | ✅ | Bấm `Bỏ lưu` → `Apple` biến mất ngay, chuyển về thẻ trạng thái rỗng |
| C4 | Chưa lưu từ nào | Hiện thẻ trạng thái rỗng, có lối về Trang chủ | ✅ | Hiện `Chưa có từ nào được lưu`, hướng dẫn khớp thực tế (`L03` đã sửa: *"Khi học flashcard, bạn có thể bấm Yêu thích..."*), nút `Chọn chủ đề để học` + nút quay lại |

## D. Tiến độ và lưu sau khi mở lại app

| Mã | Bước | Mong đợi | KQ | Ghi chú & bằng chứng trên `b094cb1` |
| --- | --- | --- | --- | --- |
| D1 | Làm xong 1 quiz, mở Tiến độ | Có lượt vừa làm với điểm đúng | ✅ | Hiện `1 Lượt quiz`, `60%`, `Lượt quiz gần nhất: Trường học và công việc: 3/5 câu đúng`, `Trường học và công việc: 1 lượt` (còn góp ý nhỏ `L04` phần 2 về chiều cao 3 thẻ đầu trang) |
| D2 | Vuốt tắt app, mở lại, mở Tiến độ | Lượt quiz vẫn còn | ✅ | Đã chạy `am force-stop com.nhom3.wordstep` rồi mở lại: giữ nguyên `2 Lượt quiz`, `60%`, `1/30 Từ đã lưu`, lịch sử cả 2 chủ đề |
| D3 | Mở lại Từ đã lưu | Từ yêu thích vẫn còn | ✅ | Sau `am force-stop` và mở lại app: `🍎 Apple` vẫn còn trong `Từ đã lưu` |
| D4 | Chưa làm quiz nào | Tiến độ hiện trạng thái rỗng | ✅ | Sau `pm clear` và mở Tiến độ: hiện `0 Lượt quiz`, `0%`, `0/30`, thẻ `Chưa có lượt quiz nào` + hướng dẫn |

## E. Nhắc học (P6 — Đã chạy đầy đủ E1–E13 trên `main` @ `b094cb1`)

| Mã | Bước | Mong đợi | KQ | Ghi chú & bằng chứng adb trên `b094cb1` |
| --- | --- | --- | --- | --- |
| E1 | Bật nhắc học (Android 13+) | Hiện hộp thoại xin quyền thông báo | ✅ | Cài sạch trên Android 17, bật công tắc → hiện hộp thoại hệ thống `Allow WordStep to send you notifications?` |
| E2 | Từ chối quyền | Không crash, công tắc vẫn tắt, có cảnh báo và nút mở cài đặt; luồng học vẫn dùng được | ❌ | Không crash, công tắc giữ `Đang tắt`, hiện cảnh báo `WordStep cần quyền gửi thông báo để nhắc bạn học.`, luồng học dùng bình thường — **nhưng nút `Mở cài đặt thông báo` KHÔNG xuất hiện** (đã thử từ chối cả lần 1 và lần 2). Xem chi tiết lỗi **`L06`** |
| E3 | Cho phép quyền, bấm “Gửi thử thông báo” | Thông báo hiện ngay, chạm vào mở WordStep | ✅ | Thông báo `id=2001` kênh `study_reminder` (`"Tin nóng 📰"`) hiện ngay trong thanh thông báo; chạm vào mở `com.nhom3.wordstep/.MainActivity` |
| E4 | Đặt giờ sau hiện tại 2–3 phút, bấm Home, khóa máy | Thông báo đến đúng giờ (Android 12+: đã bật “nhắc đúng giờ”) | ✅ | Đã cấp quyền `Alarms & reminders` qua nút `Cho phép nhắc đúng giờ` (`window=0 exactAllowReason=permission`), đặt `17:16`, bấm Home + khóa màn hình (`KEYCODE_SLEEP`). Chuông nổ đúng `17:16:00.289` (`mLastNotificationUpdateTimeMs=1797588960289`, `1 wakes 1 alarms`, tiêu đề `"WordStep hơi buồn một chút 😢"`) |
| E5 | Đổi giờ sang 2 phút tới | Chỉ nhận thông báo theo giờ mới, giờ cũ không còn | ✅ | Đặt `17:19` (`origWhen=2026-12-18 17:19:00.000`) rồi đổi sang `17:20` (`origWhen=2026-12-18 17:20:00.000`). Tại `17:19:18` không nổ (`1 wakes 1 alarms` giữ nguyên); tại `17:20:00.274` nổ đúng giờ mới (`mLastNotificationUpdateTimeMs=1797589200274`, `2 wakes 2 alarms`) |
| E6 | Tắt nhắc học, chờ qua giờ đã đặt | Không có thông báo | ✅ | Đặt `17:26`, tắt công tắc lúc `17:24:33`, chờ qua `17:26:12` không có thông báo nào xuất hiện |
| E7 | Tắt app, mở lại Cài đặt nhắc học | Trạng thái bật/tắt và giờ giữ đúng | ✅ | Mở lại Cài đặt nhắc học sau khi tắt/khởi động lại app: giữ nguyên `Đang bật lúc 17:20` và giờ `17:20` |
| E8 | Khởi động lại máy khi nhắc đang bật | Vẫn nhận thông báo ở giờ đã đặt | ✅ | Nhắc đang bật lúc `17:20`, chạy `adb -s emulator-5554 reboot`. Trước khi mở khóa/mở app, `dumpsys alarm` xác nhận `BootReminderReceiver` tự đặt lại `RTC_WAKEUP ... origWhen=2026-12-19 17:20:00.000 window=0 exactAllowReason=permission` |
| E9 | Kiểm tra lịch đang chờ (`dumpsys alarm \| findstr wordstep`) | Bật: có dòng `com.nhom3.wordstep`. Tắt: không có | ✅ | Khi bật: có `RTC_WAKEUP ... com.nhom3.wordstep/.reminder.ReminderReceiver`; khi tắt: xóa hoàn toàn khỏi `AlarmManager` |
| E10 | Android 13+, cài mới/chưa cấp quyền, nhắc hằng ngày đang tắt: bấm “Gửi thử thông báo”, cho phép quyền | Thông báo thử hiện ngay; công tắc và giờ giữ nguyên, không tự bật hay hẹn nhắc hằng ngày | ✅ | Thông báo thử hiện ngay + trạng thái `"Đã gửi thông báo thử."`; công tắc giữ `Đang tắt`, giờ giữ `20:00`, `dumpsys alarm` không có lịch chờ nào |
| E11 | Lặp E10 với cài đặt quyền mới, từ chối quyền | Không crash, không gửi thông báo, cài đặt nhắc giữ nguyên và có cảnh báo | ✅ | Không crash, không có thông báo, công tắc giữ `Đang tắt` / `20:00`, hiện cảnh báo quyền thông báo (ghi chú: cùng cơ chế `L06` làm ẩn nút mở cài đặt) |
| E12 | Sau khi thông báo theo E4 xuất hiện, chưa mở lại Cài đặt nhắc học: kiểm tra lịch chờ bằng adb | Có lịch kế tiếp vào giờ đã chọn của ngày mai trước khi `ON_RESUME` tự hẹn lại | ✅ | Ngay sau khi chuông `17:16` nổ (chưa mở lại app/Cài đặt), `dumpsys alarm` đã có sẵn lịch ngày mai `origWhen=2026-12-19 17:16:00.000` |
| E13 | Khi nhắc đang bật, cập nhật app bằng APK cùng `applicationId` và chữ ký; trước khi mở Cài đặt nhắc học, kiểm tra lịch chờ bằng adb | Có lịch kế tiếp đúng giờ đã chọn sau cập nhật, không dựa vào `ON_RESUME` | ✅ | Khi nhắc đang bật `17:20`, chạy `adb -s emulator-5554 install -r app-debug.apk`; trước khi mở app/Cài đặt, `dumpsys alarm` xác nhận lịch mới `Alarm{c376 ...}` lúc `2026-12-19 17:20:00.000` do `MY_PACKAGE_REPLACED` khôi phục |

## F. Giao diện và trợ năng

| Mã | Bước | Mong đợi | KQ | Ghi chú & bằng chứng trên `b094cb1` |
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
| G4 | `reminder/*Test` (`ReminderEventsTest`: 2, `ReminderMessagesTest`: 3, `ReminderTimeTest`: 6, `ReminderViewModelTest`: 9) | P6 Tuấn Anh | ✅ | 20/20 |
| P1 | `navigation.NavigationGlueTest` | P1 Huy | ✅ | 6/6 |
| P2 | `data.content.VocabularyCatalogTest` (`L05` đã bổ sung) | P2 Chương | ✅ | 1/1 |

**Tổng cộng: 51/51 unit test đạt (0 lỗi, 0 bỏ qua).**

## Theo dõi lỗi & góp ý tích hợp (`7a6be50` → `b094cb1`)

| Mã | Mức độ | Bước | Thiết bị / Android | Commit phát hiện / kiểm lại | Cách tái hiện | Mong đợi | Thực tế | Gửi ai | Trạng thái |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| L01 | Lỗi UI | F1 | Medium_Phone / Android 17 (API 37) | Phát hiện `7a6be50` → kiểm lại `b094cb1` | Mở Flashcard → lật sang mặt sau → xoay ngang và cuộn xuống. | Câu ví dụ và các nút điều khiển hiển thị đủ, không bị cắt. | Đã sửa trên `main` @ `b094cb1`: `ScrollView` cuộn mượt, câu ví dụ và các nút hiển thị đầy đủ. | P1 Huy & P3 Huyền | **Đã sửa ✅** |
| L02 | Đồng bộ PR | B2/C1 | Code review | Phát hiện `7a6be50` → kiểm lại `b094cb1` | Kiểm tra chữ ký `FlashcardScreen` trên `main`. | Dùng trực tiếp shared `Word` và `word.id` từ P5. | Đã đồng bộ trên `main` @ `b094cb1`, không còn adapter tạm. | P1 Huy & P3 Huyền | **Đã sửa ✅** |
| L03 | Góp ý nhỏ | C4 | Medium_Phone / Android 17 | Phát hiện `7a6be50` → kiểm lại `b094cb1` | Mở Ôn tập → Từ đã lưu khi rỗng. | Câu hướng dẫn khớp tính năng thực tế (chỉ nhắc Flashcard). | Đã sửa trên `main` @ `b094cb1`: *"Khi học flashcard, bạn có thể bấm Yêu thích để lưu lại những từ cần ôn."* | P5 Chiến | **Đã sửa ✅** |
| L04 | Góp ý nhỏ | B2 / D1 | Medium_Phone / Android 17 | Phát hiện `7a6be50` → kiểm lại `b094cb1` | 1. Mở Flashcard xem padding ngang thanh tiêu đề. 2. Mở Tiến độ xem 3 thẻ thống kê đầu trang. | Canh lề nhất quán; 3 thẻ thống kê bằng chiều cao. | **Phần 1 đã sửa ✅** (`FlashcardScreen` topBar đã có padding ngang). **Phần 2 còn nhẹ**: 3 thẻ đầu trang `ProgressScreen` có chiều cao `284px` (`Lượt quiz`), `347px` (`Điểm cao nhất` xuống 2 dòng), `263px` (`Từ đã lưu` dùng `headlineMedium`). Không chặn nộp bài. | P5 Chiến (phần 2) | **Sửa 1 phần (nhẹ)** |
| L05 | Tài liệu | G | Code review | Phát hiện `7a6be50` → kiểm lại `b094cb1` | Kiểm tra `VocabularyCatalogTest.kt` trong `app/src/test/`. | File test tồn tại và pass. | Đã bổ sung `VocabularyCatalogTest.kt` trên `main` @ `b094cb1` và pass 1/1. | P1 Huy & P2 Chương | **Đã sửa ✅** |
| **L06** | **Lỗi chức năng** | **E2** (và ghi chú ở E11) | Medium_Phone / Android 17 (API 37) | Phát hiện `b094cb1` → kiểm lại đạt trên `fix/p6-permission-settings-button` @ `6d7fce1` | 1. Cài mới app (chưa cấp `POST_NOTIFICATIONS`). 2. Mở `Cài đặt nhắc học` → bật `Nhắc học mỗi ngày`. 3. Bấm `Don't allow`. | Công tắc giữ tắt, hiện cảnh báo **và nút `Mở cài đặt thông báo`** để người dùng mở cài đặt hệ thống cấp lại quyền. | Trên `b094cb1`: nút `Mở cài đặt thông báo` bị ẩn do `ReminderViewModel.syncPermission` trên `ON_RESUME` ghi đè `needsPermission = settings.enabled && !canNotify` về `false`. **Đã sửa tại `fix/p6-permission-settings-button` @ `6d7fce1`**: giữ `needsPermission` khi `canNotify == false` và tự xóa cảnh báo khi người dùng cấp quyền rồi quay lại. | **P6 Tuấn Anh** | **Đã sửa trên nhánh `fix/p6-permission-settings-button` (`6d7fce1`), chờ merge** |

## Kiểm thử lại sau khi sửa `L06` (`fix/p6-permission-settings-button` @ `6d7fce1`)

- **Phạm vi sửa**: `ReminderViewModel.kt` (`syncPermission`) và 3 unit test mới trong `ReminderViewModelTest.kt`.
- **Build / Unit test / Lint**: `.\gradlew.bat :app:testDebugUnitTest :app:assembleDebug :app:lintDebug --rerun-tasks --console=plain` → **BUILD SUCCESSFUL**; **54/54 unit test pass** (`ReminderViewModelTest`: 12/12); Lint **0 lỗi**.
- **Kiểm thử lại trên `Medium_Phone` emulator (Android 17 / API 37) sau khi cài sạch APK mới**:
  - **E1**: ✅ Bật công tắc khi chưa có quyền → hiện hộp thoại `Allow WordStep to send you notifications?`.
  - **E2 (`L06` đã sửa ✅)**: Bấm `Don't allow` → không crash, công tắc giữ `Đang tắt`, hiện cảnh báo `"WordStep cần quyền gửi thông báo để nhắc bạn học."` **và nút `Mở cài đặt thông báo`**. Chạm `Mở cài đặt thông báo` mở đúng trang hệ thống `com.android.settings/.Settings$AppNotificationSettingsActivity` (`All WordStep notifications`). Bật quyền thông báo và bấm Back quay lại app → cảnh báo và nút mở cài đặt tự xóa sạch.
  - **E3 & E9**: ✅ Gửi thử thông báo hiện ngay `id=2001` kênh `study_reminder`; bật nhắc đặt đúng `RTC_WAKEUP ... ReminderReceiver`, tắt nhắc hủy lịch chờ.
  - **E11**: ✅ Cài sạch (`pm clear`), nhắc đang tắt, bấm `Gửi thử thông báo` → `Don't allow` → không crash, không gửi thông báo, giữ `Đang tắt` / `20:00`, `dumpsys alarm` không có lịch chờ, hiện cảnh báo + nút `Mở cài đặt thông báo`.
- **Kết quả dự kiến trên `main` sau khi merge `fix/p6-permission-settings-button` (`6d7fce1`)**: **44/44 ✅ đạt (0 ❌ lỗi, 0 ⏭ bỏ qua)**, **54/54 unit test pass**.
