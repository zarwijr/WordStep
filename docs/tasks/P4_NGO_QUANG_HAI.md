# P4 — Ngô Quang Hải

## Mục tiêu của phần này

Người học trả lời quiz sau flashcard, nhận điểm đúng và thấy từ nào cần học lại.

## Việc bạn phụ trách

- Tạo 5 câu hỏi cho chủ đề hiện tại, mỗi câu có 4 lựa chọn.
- Hiện thứ tự câu, tiến độ, lựa chọn được chọn và phản hồi đúng/sai bằng chữ cùng màu.
- Khóa câu sau khi trả lời để không tính điểm nhiều lần.
- Tính số câu đúng; gửi `topicId`, lựa chọn và `wordId` của các câu sai cho P5 để lưu lượt quiz.
- Tạo màn hình kết quả có điểm `đúng/5`, từ cần ôn và nút làm lại/về Trang chủ.

## File dự kiến

- `app/src/main/java/com/nhom3/wordstep/ui/quiz/QuizScreen.kt`
- `app/src/main/java/com/nhom3/wordstep/ui/quiz/QuizResultScreen.kt`

Màn hình nhận câu hỏi và callback. Không ghi kết quả trực tiếp vào Room, không tính kết quả bằng cách so sánh chữ dịch tự gõ; dùng ID/model P5 đã chốt.

## Điều kiện hoàn thành

- Quiz của mỗi chủ đề có đúng 5 câu và mỗi câu có 4 lựa chọn hợp lệ.
- Điểm khớp với lựa chọn; mỗi câu chỉ ghi nhận một lần.
- Kết quả thuộc đúng lượt quiz vừa làm, có mã từ sai để xem lại.
- Làm lại tạo lượt mới và bắt đầu điểm từ 0.
- Khi thiếu câu hỏi/dữ liệu, app có trạng thái thông báo rõ thay vì crash.

## Cách bàn giao

Làm trên `feature/quiz`. Trong PR nêu cách tạo/nhận câu hỏi, cách thử câu đúng và sai, ví dụ kết quả mong đợi và ảnh màn hình. Thống nhất với Chiến trường dữ liệu cần lưu trước khi hoàn thiện callback. Dùng [mẫu bàn giao PR](../MAU_BAN_GIAO_PR.md).
