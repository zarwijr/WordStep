# P4 — Ngô Quang Hải

## Mục tiêu của phần này

Người học trả lời quiz sau flashcard, nhận điểm đúng và thấy từ nào cần học lại.

## Việc bạn phụ trách

- Tạo 5 câu hỏi từ 5 từ khác nhau của chủ đề hiện tại. Mỗi câu có 4 lựa chọn dễ phân biệt và đúng một đáp án.
- Hiện thứ tự câu, tiến độ, lựa chọn được chọn và phản hồi đúng/sai bằng chữ cùng màu.
- Khóa câu sau khi trả lời để không tính điểm nhiều lần.
- Tính số câu đúng. Khi nộp bài, gửi `topicId` và danh sách câu trả lời gồm `wordId`, lựa chọn và đúng/sai. P5 lưu lượt quiz và cung cấp `attemptId` để P1 mở đúng kết quả.
- Tạo màn hình kết quả có điểm `đúng/5`, từ cần ôn và nút làm lại/về Trang chủ.

## File dự kiến

- `app/src/main/java/com/nhom3/wordstep/ui/quiz/QuizScreen.kt`
- `app/src/main/java/com/nhom3/wordstep/ui/quiz/QuizResultScreen.kt`

Màn hình nhận câu hỏi và callback. Không ghi kết quả trực tiếp vào Room, không tính kết quả bằng cách so sánh chữ dịch tự gõ; dùng ID/model P5 đã chốt.

## Bắt đầu và bàn giao đầu tiên — deadline 03/12

1. Dùng bố cục quiz và kết quả trong `ui/LearningPreview.kt` để làm giao diện. Trao đổi với Chương về 10 từ của chủ đề Đồ ăn và thức uống để chuẩn bị bộ câu đầu tiên.
2. Chốt với Chiến dữ liệu gửi khi nộp và với Huy dữ liệu màn hình kết quả nhận. Gửi tên hai hàm màn hình và callback để Huy nối.
3. Gửi ví dụ trên giấy hoặc trong tin nhắn về lượt 3 câu đúng, 2 câu sai, dự kiến ra `3/5` và đúng hai mã từ sai.

## Sau mốc đầu tiên

Khi logic quiz chạy được, thử ví dụ trên và kiểm tra nút làm lại đưa lượt mới về câu 1.

**07/12:** giao diện và xử lý câu trả lời cho quiz mẫu. **09/12:** quiz 5 câu cùng kết quả chạy trong luồng chủ đề đầu. **12/12:** quiz cho cả ba chủ đề, dữ liệu kết quả gửi đúng cho P5 và một unit test tính điểm `3/5` cho bộ năm câu mẫu.

## Điều kiện hoàn thành

- Quiz của mỗi chủ đề có đúng 5 câu và mỗi câu có 4 lựa chọn hợp lệ.
- Điểm khớp với lựa chọn; mỗi câu chỉ ghi nhận một lần.
- Kết quả thuộc đúng lượt quiz vừa làm, có mã từ sai để xem lại.
- Làm lại tạo lượt mới và bắt đầu điểm từ 0.
- Khi thiếu câu hỏi/dữ liệu, app có trạng thái thông báo rõ thay vì crash.

## Cách bàn giao

Làm trên `feature/quiz`. Trong PR nêu cách tạo/nhận câu hỏi, cách thử câu đúng và sai, ví dụ kết quả mong đợi và ảnh màn hình. Thống nhất với Chiến trường dữ liệu cần lưu trước khi hoàn thiện callback. Dùng [mẫu bàn giao PR](../MAU_BAN_GIAO_PR.md).
