# P5 — Huỳnh Văn Quang Chiến

## Mục tiêu của phần này

Room và repository là nguồn dữ liệu chung. Danh sách từ, flashcard, yêu thích, quiz và tiến độ phải đọc/ghi cùng một cấu trúc để đóng app mở lại vẫn còn dữ liệu cần thiết.

## Việc bạn phụ trách

- Chốt `Topic`, `Word`, dữ liệu câu hỏi và dữ liệu kết quả quiz với Huy, Chương, Huyền và Hải.
- Làm Room entities, DAO, database và repository dùng được trong app.
- Phối hợp với Chương để nạp ba chủ đề và 30 từ.
- Cung cấp thao tác lưu/bỏ lưu từ yêu thích, lưu lượt quiz và đọc tiến độ.
- Làm màn hình Từ đã lưu và Tiến độ, hoặc cung cấp state/callback để P1 nối màn hình.

## File dự kiến

- `app/src/main/java/com/nhom3/wordstep/data/model/WordStepModels.kt`
- `app/src/main/java/com/nhom3/wordstep/data/local/` — entity, DAO và database.
- `app/src/main/java/com/nhom3/wordstep/data/repository/WordStepRepository.kt`
- `app/src/main/java/com/nhom3/wordstep/ui/saved/SavedWordsScreen.kt`
- `app/src/main/java/com/nhom3/wordstep/ui/progress/ProgressScreen.kt`

Nếu cần dependency Room hoặc sửa manifest/Gradle, gửi PR riêng hoặc báo Huy trước để điều phối phần file chung.

## Bàn giao theo hai nhịp

1. **PR nền sớm:** gửi model/API và cách UI đọc/ghi dữ liệu. Huy nhập PR này trước khi P2–P4 nối dữ liệu thật.
2. **PR hoàn thiện:** nối Room, nạp từ, yêu thích và lịch sử quiz/tiến độ. Phối hợp Huy để thử đóng/mở app và xem dữ liệu còn nguyên.

## Điều kiện hoàn thành

- P2–P4 dùng cùng `Topic`, `Word`, `QuizAttempt`/câu trả lời; không có class trùng chức năng.
- Ba chủ đề và 30 từ được đọc từ một nguồn dữ liệu thống nhất.
- Từ yêu thích được thêm/bỏ và vẫn giữ sau khi mở lại app.
- Quiz lưu đúng điểm, chủ đề, thời điểm và các từ sai.
- Màn hình Từ đã lưu và Tiến độ hiển thị dữ liệu thật, có trạng thái rỗng.

## Cách bàn giao

Làm trên `feature/data-progress`. Trong PR nền ghi rõ model/API và những file P2–P4 cần dùng. Trong PR hoàn thiện ghi cách nạp dữ liệu, thao tác lưu và cách xác nhận dữ liệu còn sau khi khởi động lại. Dùng [mẫu bàn giao PR](../MAU_BAN_GIAO_PR.md).
