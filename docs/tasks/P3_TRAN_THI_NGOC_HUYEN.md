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

## Bắt đầu và bàn giao đầu tiên — deadline 03/12

1. Dùng `FlashcardPreview` trong `ui/LearningPreview.kt` làm mẫu bố cục. Gửi ảnh Compose Preview hoặc chữ ký hàm màn hình và callback để Huy nối.

## Sau mốc đầu tiên

1. Nhận danh sách từ cùng trạng thái yêu thích từ P1/P5. Khi bấm yêu thích, gửi lại `wordId` và trạng thái muốn lưu. Khi bấm làm quiz, báo cho P1 chuyển tiếp với đúng `topicId`.
2. Thử trước với chủ đề Đồ ăn và thức uống của Chương. Gửi Huy chữ ký hàm màn hình và callback để ghép thử.

**07/12:** lật và chuyển từ với dữ liệu mẫu. **09/12:** flashcard nối với 10 từ của chủ đề đầu. **12/12:** hỗ trợ đủ từ của ba chủ đề và gửi một unit test cho logic chuyển thẻ, ví dụ bấm tiếp ở thẻ cuối vẫn giữ chỉ số hợp lệ.

## Điều kiện hoàn thành

- Từ và nghĩa đúng với chủ đề đã chọn.
- Trạng thái lật và vị trí hiện rõ; nút trước/sau xử lý đúng tại thẻ đầu và cuối.
- Khi chuyển từ, thẻ mới mở ở mặt tiếng Anh. Nếu danh sách rỗng, có thông báo và đường quay lại.
- Yêu thích hiển thị trạng thái hiện tại và báo thao tác cho repository qua callback.
- Kết thúc bộ thẻ thì mở quiz đúng chủ đề.
- Có thể cuộn/đọc được trên màn hình điện thoại; dùng theme và component WordStep.

**Đánh dấu “Đã biết” hoặc “Ôn lại”** là phần bổ sung. Chỉ triển khai sau khi hỏi Chiến cách lưu trạng thái và xác nhận với Huy để không làm trễ luồng học chính.

## Cách bàn giao

Làm trên `feature/flashcard`. Gửi PR có ảnh màn hình, cách mở flashcard, cách thử thẻ đầu/giữa/cuối và ghi rõ callback nào P1 cần nối. Dùng [mẫu bàn giao PR](../MAU_BAN_GIAO_PR.md).
