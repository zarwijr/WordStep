# P5 — Huỳnh Văn Quang Chiến

## Mục tiêu của phần này

Room lưu danh mục học và lượt quiz. Repository cung cấp một đầu mối đọc và lưu cho các màn hình. Danh sách từ, flashcard, yêu thích, quiz và tiến độ phải đọc/ghi cùng một cấu trúc để đóng app mở lại vẫn còn dữ liệu cần thiết.

## Việc bạn phụ trách

- Chốt `Topic`, `Word`, dữ liệu câu hỏi và dữ liệu kết quả quiz với Huy, Chương, Huyền và Hải.
- Làm Room entities, DAO, database và repository dùng được trong app.
- Phối hợp với Chương để nạp ba chủ đề và 30 từ.
- Cung cấp thao tác lưu/bỏ lưu từ yêu thích, lưu lượt quiz và đọc tiến độ. Cùng P6 chọn SharedPreferences hoặc DataStore cho dữ liệu tùy chọn. P5 phụ trách lưu tập `wordId` yêu thích, P6 phụ trách cấu hình nhắc học.
- Làm màn hình Từ đã lưu và Tiến độ. Cung cấp state và callback để P1 nối hai màn hình vào app.

## File dự kiến

- `app/src/main/java/com/nhom3/wordstep/data/model/WordStepModels.kt`
- `app/src/main/java/com/nhom3/wordstep/data/local/` — entity, DAO và database.
- `app/src/main/java/com/nhom3/wordstep/data/repository/WordStepRepository.kt`
- `app/src/main/java/com/nhom3/wordstep/ui/saved/SavedWordsScreen.kt`
- `app/src/main/java/com/nhom3/wordstep/ui/progress/ProgressScreen.kt`

Nếu cần dependency Room hoặc sửa manifest/Gradle, gửi PR riêng hoặc báo Huy trước để điều phối phần file chung.

## Các mốc bàn giao

1. **Chốt đề xuất đến 03/12:** gửi tên kiểu dữ liệu, hàm đọc chủ đề và từ theo `topicId`, hàm lưu yêu thích theo `wordId`, hàm lưu lượt quiz và đọc lại theo `attemptId`. Dùng [bảng bàn giao dữ liệu](../QUY_UOC_CODE_DU_LIEU.md) để lấy phản hồi từ P1–P4. Trao đổi với P6 về cách lưu tùy chọn trước khi hai phần bắt đầu tích hợp.
2. **PR nền sớm:** đưa model chung và chữ ký các hàm đã thống nhất lên để P2–P4 dùng. Ghi ví dụ giao nhận cho một từ và một lượt quiz.
3. **Bản ghép đầu 07–09/12:** dùng danh mục 10 từ của Chương cho chủ đề Đồ ăn và thức uống. Ưu tiên lưu và đọc lại một lượt quiz thật để thử trên nhánh ghép. Sau đó nạp đủ 30 từ và hoàn thiện yêu thích, Tiến độ và Từ đã lưu.

**Mốc đầu tiên — 03/12:** gửi Data Contract cho Huy và P2–P4 xác nhận. **07/12:** PR model/repository nền. **09/12:** lưu và đọc lại lượt quiz của chủ đề đầu. **12/12:** đủ 30 từ, yêu thích, tiến độ và một unit test tổng hợp đúng mã từ sai từ danh sách câu trả lời. Tính điểm do P4 phụ trách.

## Điều kiện hoàn thành

- P2–P4 dùng cùng `Topic`, `Word`, `QuizAttempt`/câu trả lời; không có class trùng chức năng.
- Ba chủ đề và 30 từ được đọc từ một nguồn dữ liệu thống nhất.
- Từ yêu thích được thêm/bỏ và vẫn giữ sau khi mở lại app.
- Quiz lưu đúng điểm, chủ đề, thời điểm và các từ sai.
- Mở lại app, đối chiếu một lượt vừa làm với Kết quả và Tiến độ. Thêm rồi bỏ yêu thích một từ và mở lại app để kiểm tra cả hai thao tác.
- Màn hình Từ đã lưu và Tiến độ hiển thị dữ liệu thật, có trạng thái rỗng.

## Cách bàn giao

Làm trên `feature/data-progress`. Trong PR nền ghi rõ model/API và những file P2–P4 cần dùng. Trong PR hoàn thiện ghi cách nạp dữ liệu, thao tác lưu và cách xác nhận dữ liệu còn sau khi khởi động lại. Dùng [mẫu bàn giao PR](../MAU_BAN_GIAO_PR.md).
