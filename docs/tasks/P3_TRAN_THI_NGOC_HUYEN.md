# P3 — Trần Thị Ngọc Huyền

## Mục tiêu của phần này

Người học có thể học từng từ trong chủ đề bằng flashcard, biết mình đang ở thẻ thứ mấy và đi tiếp sang quiz.

## Việc bạn phụ trách

- Hiện từ tiếng Anh ở mặt trước; khi chạm thẻ hoặc nút, hiện nghĩa tiếng Việt và câu ví dụ.
- Hiện vị trí, ví dụ `3/10`, và tiến độ học.
- Cho chuyển sang từ kế tiếp, quay lại từ trước và đi từ đầu đến cuối mà không vượt khỏi danh sách.
- Gửi callback thêm/bỏ từ yêu thích cho P5 lưu.
- Khi hết thẻ, mở quiz của cùng `topicId`.

## File dự kiến

- `app/src/main/java/com/nhom3/wordstep/ui/flashcard/FlashcardScreen.kt`

Màn hình nhận danh sách từ và callback. Đừng tự tạo `NavController`, model `Word` riêng hoặc gọi Room trực tiếp.

## Điều kiện hoàn thành

- Từ và nghĩa đúng với chủ đề đã chọn.
- Trạng thái lật và vị trí hiện rõ; nút trước/sau xử lý đúng tại thẻ đầu và cuối.
- Yêu thích hiển thị trạng thái hiện tại và báo thao tác cho repository qua callback.
- Kết thúc bộ thẻ thì mở quiz đúng chủ đề.
- Có thể cuộn/đọc được trên màn hình điện thoại; dùng theme và component WordStep.

**Đánh dấu “Đã biết” hoặc “Ôn lại”** là phần bổ sung. Chỉ triển khai sau khi hỏi Chiến cách lưu trạng thái và xác nhận với Huy để không làm trễ luồng học chính.

## Cách bàn giao

Làm trên `feature/flashcard`. Gửi PR có ảnh màn hình, cách mở flashcard, cách thử thẻ đầu/giữa/cuối và ghi rõ callback nào P1 cần nối. Dùng [mẫu bàn giao PR](../MAU_BAN_GIAO_PR.md).
