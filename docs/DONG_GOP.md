# Đóng góp mã nguồn WordStep

Bảng dưới lấy từ lịch sử git và Pull Request của repo `zarwijr/WordStep` tới ngày 20/12/2026. Chỉ ghi phần đã có trên `main`. Mỗi thành viên tự bổ sung mô tả bằng lời của mình khi viết report.

## Tóm tắt theo thành viên

| Vai trò | Thành viên | Tài khoản GitHub / tên commit | PR đã merge | File chính trên `main` | Unit test của phần mình |
| --- | --- | --- | --- | --- | --- |
| P1 Khung app, điều hướng, tích hợp | Nguyễn Gia Huy | `zarwijr` | #1–#8, #21; nhánh `feature/p1-navigation-v2` | `MainActivity.kt`, `WordStepApp.kt`, `navigation/*`, `ui/theme/WordStepTheme.kt`, `ui/WordStepComponents.kt`, `ui/LearningPreview.kt` | `NavigationGlueTest` (6) |
| P2 Chủ đề và từ vựng | Đỗ Nguyên Chương | `dnchuong17` | #17, #20 | `data/content/VocabularyCatalog.kt`, `ui/topics/TopicsScreen.kt`, `ui/topics/WordListScreen.kt`, `docs/content/*`, `docs/BAN_GIAO_P2.md` | `VocabularyCatalogTest` (1) |
| P3 Flashcard | Trần Thị Ngọc Huyền | commit tên `=` (email `tranthingochuyen…`), PR từ `AhZZZzi` | #11 | `ui/flashcard/FlashcardScreen.kt` | `FlashcardNavigationTest` (4) |
| P4 Quiz và kết quả | Ngô Quang Hải | `yenthehaiquang` (tên commit `Wakana Forever`) | #9, #16, #20 (phần `QuizQuestionFactory`) | `ui/quiz/QuizScreen.kt`, `ui/quiz/QuizResultScreen.kt`, `ui/quiz/QuizQuestionFactory.kt` | `QuizScreenTest` (5), `QuizQuestionFactoryTest` (7) |
| P5 Dữ liệu, Room, tiến độ | Huỳnh Văn Quang Chiến | `HuynhChien2511` (tên commit `chienproccc`) | #15 | `data/model/*`, `data/local/*`, `data/repository/*`, `ui/saved/SavedWordsScreen.kt`, `ui/progress/ProgressScreen.kt` | `QuizSubmissionValidationTest` (5), `RoomWordStepRepositoryTest` (3) |
| P6 Nhắc học, kiểm thử | Nghiêm Tuấn Anh | `tuananh-b3-03` (tên commit `ta.Ken`) | #10, #18 | `reminder/*`, `ui/reminder/ReminderSettingsScreen.kt`, `docs/CHECKLIST_KIEM_THU_P6.md`, `docs/BAO_CAO_KIEM_THU_P6.md` | `ReminderEventsTest` (2), `ReminderMessagesTest` (3), `ReminderTimeTest` (6), `ReminderViewModelTest` (13) |

Số commit không tính merge, từ `git shortlog -sn --no-merges main`: `zarwijr` 22 (gồm 2 email), `yenthehaiquang` 9, `tuananh-b3-03` 7, `HuynhChien2511` 4, `dnchuong17` 4, Huyền 3. Số commit không phản ánh khối lượng việc: nhiều bạn gửi một PR lớn trong ít commit.

## Mốc chính

| Ngày | Việc | Người làm |
| --- | --- | --- |
| 29/11 | Tạo project, theme, điều hướng khung, bố cục theo prototype | P1 |
| 02–03/12 | Tài liệu phân công, quy ước dữ liệu, hướng dẫn GitHub | P1 |
| 03/12 | Màn hình Quiz bản đầu (#9) | P4 |
| 03–05/12 | Flashcard và unit test chuyển thẻ | P3 |
| 03–04/12 | Cài đặt nhắc học, thông báo, checklist kiểm thử (#10, merge 12/12) | P6 |
| 06–14/12 | Model dùng chung, Room, 30 từ nạp sẵn, Từ đã lưu, Tiến độ (#15) | P5 |
| 12–16/12 | Danh mục 30 từ cho 3 chủ đề (#17) | P2 |
| 15–16/12 | Nối toàn bộ màn hình vào điều hướng và dữ liệu chung; merge #11, #15, #16, #17 | P1 |
| 16–17/12 | `QuizQuestionFactory` dùng chung (#20), P1 dùng factory trong luồng học (#21) | P4, P1 |
| 15–18/12 | Kiểm thử tích hợp A–G trên Android 17, phát hiện và sửa lỗi L06 (#18) | P6 |
| 20/12 | Merge #18, sửa tiếp L06 (giữ thông báo lỗi khi hẹn lại thất bại), sửa L04 phần 2, nâng bản 1.0.0, hồ sơ kỹ thuật | P1 (có dùng AI, xem bên dưới) |
| 20/12 | Tìm kiếm trong chủ đề, bộ lọc Từ đã lưu, xử lý lỗi Room, README tiếng Anh, bản 1.0.1 (#22) | P1 (có dùng AI) |
| 22/12 | Chuyển tìm kiếm ra Trang chủ, bỏ ô tìm trong từng chủ đề, bản 1.0.2 | P1 (có dùng AI) |
| 23/12 | Đưa từ vựng vào bảng `words.tsv`, `topics.tsv`, tra từ nhanh khi có nhiều từ, bản 1.0.3 (#25) | P1 (có dùng AI) |

## Ghi chú dùng công cụ AI

Một phần commit trên tài khoản `zarwijr` được làm với trợ giúp của Codex và Claude (review PR, sửa lỗi ghép, kiểm thử trên emulator, các thay đổi ngày 20/12, 22/12 và 23/12). Commit do Claude tạo có dòng `Co-Authored-By: Claude`. Nhóm cần khai báo việc này trong phụ lục dùng AI của report. Các thành viên khác tự khai báo nếu đã dùng AI cho phần của mình.
