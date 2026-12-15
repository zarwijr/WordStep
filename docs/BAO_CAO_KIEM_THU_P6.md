# Báo cáo kiểm thử bản ghép WordStep (P6 — Đợt 15/12/2026)

Báo cáo thực hiện theo mẫu [CHECKLIST_KIEM_THU_P6.md](CHECKLIST_KIEM_THU_P6.md) trên nhánh ghép tổng `feature/p1-navigation` (gộp P1–P6) trong giai đoạn B2 (13–17/12/2026).

## Thông tin lần thử

| Mục | Ghi |
| --- | --- |
| Ngày, người thử | 15/12/2026, Nghiêm Tuấn Anh (P6) |
| Thiết bị / emulator | `Medium_Phone` emulator (`sdk_gphone16k_x86_64`) |
| Phiên bản Android | Android 17 (API 37) |
| Nhánh và commit | `feature/p1-navigation` @ `7a6be50` |
| Cách cài | Build `:app:assembleDebug`, gỡ bản cũ và cài sạch `app-debug.apk` qua `adb install` |
| Build & Lint | `:app:assembleDebug` ✅, `:app:lintDebug` ✅ (0 lỗi, 9 cảnh báo nhẹ), `:app:testDebugUnitTest` ✅ (42/42 pass) |

Ký hiệu cột **KQ**: ✅ đạt, ❌ lỗi (xem bảng **Ghi lỗi** cuối trang), ⏭ chưa thử trong lượt này (ghi rõ lý do).

## A. Mở app và Trang chủ

| Mã | Bước | Mong đợi | KQ | Ghi chú |
| --- | --- | --- | --- | --- |
| A1 | Cài mới, mở app | Vào Trang chủ, không crash, thấy nút “Bắt đầu học” | ✅ | Hiện đủ lời chào, nút Bắt đầu học, 2 thẻ chủ đề gợi ý |
| A2 | Bấm “Bắt đầu học” | Mở danh sách 3 chủ đề | ✅ | Hiện đủ 3 chủ đề: Đồ ăn và thức uống, Đời sống hằng ngày, Trường học và công việc |
| A3 | Bấm thanh dưới: Chủ đề, Ôn tập | Mở đúng màn hình, Quay lại về Trang chủ | ✅ | Mở đúng màn Chủ đề và Ôn tập, nút quay lại về Trang chủ |
| A4 | Bấm ⚙ | Mở Cài đặt nhắc học | ✅ | Mở màn `ReminderSettingsRoute` bình thường |

## B. Luồng học (`food-drinks`, `daily-life`, `school-work`)

| Mã | Bước | Mong đợi | KQ | Ghi chú |
| --- | --- | --- | --- | --- |
| B1 | Chọn chủ đề | Tên chủ đề đúng, có đủ 10 từ, mỗi từ có nghĩa tiếng Việt và ví dụ | ✅ | Đã mở kiểm tra cả 3 chủ đề, đều hiển thị đủ `10 từ vựng` với nghĩa và ví dụ |
| B2 | Bấm học flashcard | Thẻ đầu là từ của đúng chủ đề, hiện thứ tự thẻ (1/10) | ✅ | Thẻ đầu `food-drinks` là `Apple`, hiển thị `FLASHCARD • 1/10` |
| B3 | Lật thẻ, sang thẻ tiếp, về thẻ trước | Mặt trước/sau đúng, thứ tự đổi đúng | ✅ | Lật xem `🍎 / Quả táo / "This apple is very sweet."`, sang `2/10` (`Bread`), lùi về `1/10` đúng |
| B4 | Ở thẻ cuối bấm tiếp | Không crash, không vượt quá 10/10 | ✅ | Ở `10/10` (`Tea`) không vượt quá 10/10, nút chính đổi sang “Làm Quiz chủ đề này” |
| B5 | Bắt đầu quiz | Có 5 câu, mỗi câu 4 lựa chọn, có số câu và thanh tiến độ | ✅ | Hiển thị `1/5`, thanh tiến độ, 4 lựa chọn A–D |
| B6 | Chọn đáp án đúng rồi sai | Phản hồi có cả chữ lẫn màu | ✅ | Đúng: nền xanh + `✓ Chính xác!`; Sai: nền đỏ + `Chưa chính xác` + hiện đáp án đúng; khóa các lựa chọn sau khi chọn |
| B7 | Làm hết 5 câu (thử 3 đúng, 2 sai) | Kết quả 3/5, liệt kê 2 từ sai | ✅ | Thử đúng 3 (`Bread`, `Chicken`, `Egg`), sai 2 (`Milk`, `Coffee`) → ra đúng `3/5` và liệt kê `Milk (Sữa)`, `Coffee (Cà phê)` |
| B8 | Ở Kết quả bấm Làm lại | Quay lại đúng chủ đề | ✅ | Bấm “Luyện lại” quay lại Flashcard `1/10` của `Đồ ăn và thức uống` |
| B9 | Bấm Về trang chủ | Ra Trang chủ; bấm Back không quay lại giữa quiz | ✅ | Bấm “Về trang chủ” từ Kết quả ra Trang chủ; bấm Back hệ thống thoát về launcher, không quay lại Quiz/Kết quả |
| B10 | Thoát giữa quiz (nút ×) | Về màn hình trước, không lưu lượt dở | ✅ | Bấm `×` sau câu 1 quay lại Flashcard; kiểm tra Tiến độ sau khi làm 1 lượt hoàn chỉnh chỉ có đúng 1 lượt |

## C. Từ yêu thích

| Mã | Bước | Mong đợi | KQ | Ghi chú |
| --- | --- | --- | --- | --- |
| C1 | Lưu `food-drinks-apple` ở flashcard | Biểu tượng đổi trạng thái | ✅ | Đổi từ `♡ Yêu thích` sang `♥ Đã yêu thích` |
| C2 | Mở Ôn tập → Từ đã lưu | Thấy Apple | ✅ | Hiện `🍎 Apple / Quả táo` kèm câu ví dụ |
| C3 | Bỏ lưu rồi mở lại Từ đã lưu | Apple biến mất | ✅ | Bấm `Bỏ lưu` → Apple biến mất ngay, về trạng thái rỗng |
| C4 | Chưa lưu từ nào | Hiện thẻ trạng thái rỗng, có lối về Trang chủ | ✅ | Hiện thẻ `Chưa có từ nào được lưu` + nút `Chọn chủ đề để học` + nút quay lại (xem góp ý `L03`) |

## D. Tiến độ và lưu sau khi mở lại app

| Mã | Bước | Mong đợi | KQ | Ghi chú |
| --- | --- | --- | --- | --- |
| D1 | Làm xong 1 quiz, mở Tiến độ | Có lượt vừa làm với điểm đúng | ✅ | Hiện `1 Lượt quiz`, `60%`, `Đồ ăn và thức uống: 3/5 câu đúng` và lịch sử `3/5 (60%)` |
| D2 | Vuốt tắt app, mở lại, mở Tiến độ | Lượt quiz vẫn còn | ✅ | Đã `am force-stop` và mở lại app: lượt quiz `3/5` vẫn còn nguyên |
| D3 | Mở lại Từ đã lưu | Từ yêu thích vẫn còn | ✅ | Sau `am force-stop` và mở lại app: `Apple` vẫn còn trong Từ đã lưu |
| D4 | Chưa làm quiz nào | Tiến độ hiện trạng thái rỗng | ✅ | Khi cài mới hiện `0 Lượt quiz`, `0%`, `0/30` và thẻ `Chưa có lượt quiz nào` |

## E. Nhắc học (P6)

| Mã | Bước | Mong đợi | KQ | Ghi chú |
| --- | --- | --- | --- | --- |
| E1 | Bật nhắc học (Android 13+) | Hiện hộp thoại xin quyền thông báo | ✅ | Hiện hộp thoại hệ thống Android 17 `Allow WordStep to send you notifications?` |
| E2 | Từ chối quyền | Không crash, công tắc vẫn tắt, có cảnh báo và nút mở cài đặt; luồng học vẫn dùng được | ✅ | Không crash, công tắc giữ tắt, hiện cảnh báo `WordStep cần quyền gửi thông báo để nhắc bạn học.` (nút mở cài đặt hiện khi bị từ chối vĩnh viễn) |
| E3 | Cho phép quyền, bấm “Gửi thử thông báo” | Thông báo hiện ngay, chạm vào mở WordStep | ✅ | Thông báo `id=2001` kênh `study_reminder` hiện ngay với `contentIntent` mở `com.nhom3.wordstep` |
| E4 | Đặt giờ sau hiện tại 2–3 phút, khóa máy | Thông báo đến đúng giờ | ⏭ | Đã kiểm tra đạt ở PR #10 (`c7efa63`), phần `reminder/` không thay đổi trong `feature/p1-navigation`; sẽ chạy lại trên `main` ở đợt chốt 21/12 |
| E5 | Đổi giờ sang 2 phút tới | Chỉ nhận theo giờ mới | ⏭ | Như E4, chạy lại ở đợt chốt 21/12 |
| E6 | Tắt nhắc học, chờ qua giờ đã đặt | Không có thông báo | ✅ | Đã xác nhận tắt công tắc hủy lịch hẹn đang chờ trong `AlarmManager` (xem E9) |
| E7 | Tắt app, mở lại Cài đặt nhắc học | Trạng thái bật/tắt và giờ giữ đúng | ✅ | Đã kiểm tra đạt ở PR #10 và giữ nguyên trên bản ghép |
| E8 | Khởi động lại máy khi nhắc đang bật | Vẫn nhận thông báo ở giờ đã đặt | ⏭ | Đã có unit test `ReminderEventsTest` pass; chạy lại thực tế trên `main` đợt 21/12 |
| E9 | Kiểm tra lịch đang chờ (`dumpsys alarm`) | Bật: có `com.nhom3.wordstep`. Tắt: không có | ✅ | Khi bật: có `RTC_WAKEUP ... com.nhom3.wordstep/.reminder.ReminderReceiver`; khi tắt: không còn lịch chờ |
| E10–E13 | Gửi thử khi tắt nhắc, tự hẹn ngày mai, giữ lịch sau cập nhật APK | Đúng như checklist | ⏭ | Đã kiểm tra đạt đầy đủ trên API 37 ở PR #10 (`c7efa63`) và không đổi code `reminder/`; chạy lại trên `main` đợt 21/12 |

## F. Giao diện và trợ năng

| Mã | Bước | Mong đợi | KQ | Ghi chú |
| --- | --- | --- | --- | --- |
| F1 | Xoay ngang ở mỗi màn hình (Cài đặt nhắc học, Flashcard, Quiz) | Cuộn được, không che nút, không mất trạng thái đang học | ❌ | Cài đặt nhắc học ✅, Quiz ✅ (giữ nguyên câu và đáp án đã chọn); **Flashcard mặt sau bị ép/cắt dòng câu ví dụ khi xoay ngang** (xem lỗi `L01`) |
| F2 | Đặt cỡ chữ hệ thống lớn nhất (`font_scale = 2.0`) | Chữ không bị cắt, nút vẫn bấm được | ✅ | Đã thử Trang chủ, Danh sách từ và Flashcard (mặt trước + mặt sau): không cắt chữ, mọi nút đều bấm được |
| F3 | Bật TalkBack, đi qua nút, thẻ, đáp án quiz | Đọc đúng tên nút và phản hồi đúng/sai | ⏭ | Chưa thử trực tiếp bằng TalkBack trên emulator; đã rà soát `contentDescription` và `liveRegion` trong code, sẽ thử đợt 21/12 |
| F4 | Xem icon app trên launcher | Icon thẻ từ hiện đúng | ✅ | Icon WordStep thẻ từ hồng/xanh hiển thị rõ trên launcher |

## G. Unit test (`./gradlew :app:testDebugUnitTest`)

| Mã | Test | Người phụ trách | KQ | Số test |
| --- | --- | --- | --- | --- |
| G1 | `ui.flashcard.FlashcardNavigationTest` (chuyển thẻ ở biên) | P3 Huyền | ✅ | 4/4 |
| G2 | `ui.quiz.QuizScreenTest` (tính điểm quiz 3 đúng 2 sai → 3/5) | P4 Hải | ✅ | 5/5 |
| G3 | `data.QuizSubmissionValidationTest` & `data.RoomWordStepRepositoryTest` | P5 Chiến | ✅ | 8/8 (5 + 3) |
| G4 | `reminder/*Test` (`ReminderEventsTest`, `ReminderMessagesTest`, `ReminderTimeTest`, `ReminderViewModelTest`) | P6 Tuấn Anh | ✅ | 20/20 |
| P1 | `navigation.NavigationGlueTest` | P1 Huy | ✅ | 5/5 |

**Tổng cộng: 42/42 unit test đạt.**

## Ghi lỗi và góp ý tích hợp

| Mã | Mức độ | Bước | Thiết bị / Android | Commit | Cách tái hiện | Mong đợi | Thực tế | Gửi ai | Trạng thái |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| L01 | Lỗi UI | F1 | Medium_Phone / Android 17 (API 37) | `7a6be50` | 1. Mở `food-drinks` → Flashcard → lật thẻ `Apple` sang mặt sau. 2. Xoay ngang màn hình và cuộn xuống. | Câu ví dụ `"This apple is very sweet."` hiển thị đủ dòng, không bị cắt. | Khung câu ví dụ bị ép chiều cao xuống ~18px nên chữ bị cắt do `WordStepApp.kt` đặt `pageHeight = maxOf(maxHeight, 560.dp)` chưa đủ cao cho thẻ mặt sau (`weight(1f)` + emoji `displayLarge` + `padding(24.dp)`). | P1 Huy & P3 Huyền | Mới |
| L02 | Đồng bộ PR | B2/C1 | Code review | `7a6be50` | So sánh `origin/feature/flashcard` (`76667a6`) với `feature/p1-navigation` (`7a6be50`). | `FlashcardScreen` nhận trực tiếp shared `Word` và `word.id` từ P5. | `feature/p1-navigation` vẫn dùng bản cũ của `FlashcardScreen` kèm adapter tạm `flashcardIdsToWordIds` trong `ScreenAdapters.kt` vì PR #11 vừa cập nhật thêm 2 commit mới. | P1 Huy & P3 Huyền | Mới |
| L03 | Góp ý nhỏ | C4 | Medium_Phone / Android 17 | `7a6be50` | Mở Ôn tập → Từ đã lưu khi chưa lưu từ nào. | Câu hướng dẫn khớp tính năng thực tế; có lối quay về dễ hiểu. | `SavedWordsScreen.kt` ghi *"Khi học flashcard hoặc xem danh sách từ, bạn có thể bấm Yêu thích..."* nhưng `WordListScreen.kt` hiện chưa có nút Yêu thích (chỉ có ở Flashcard). | P5 Chiến | Mới |
| L04 | Góp ý nhỏ | B2 / D1 | Medium_Phone / Android 17 | `7a6be50` | 1. Mở Flashcard xem thanh tiêu đề. 2. Mở Tiến độ xem 3 thẻ thống kê đầu trang. | Canh lề nhất quán với các màn hình khác; 3 thẻ thống kê bằng chiều cao. | 1. `ScreenHeader` trong `FlashcardScreen` (nằm ở `Scaffold.topBar`) thiếu padding ngang nên nút `‹` sát mép trái hơn màn khác. 2. 3 thẻ trên cùng ở `ProgressScreen` lệch chiều cao nhẹ do nhãn *"Điểm cao nhất"* xuống 2 dòng và thẻ *"Từ đã lưu"* dùng `headlineMedium` thay vì `displaySmall`. | P3 Huyền & P5 Chiến | Mới |
| L05 | Tài liệu | G | Code review | `7a6be50` | Đọc mục Kiểm thử danh mục từ vựng trong `README.md`. | File test nhắc trong `README.md` tồn tại trong `app/src/test/`. | `README.md` nhắc tới `VocabularyCatalogTest.kt` nhưng file này không có trên nhánh `feature/p1-navigation`. | P1 Huy & P2 Chương | Mới |
