# Đặc tả giao diện WordStep v1

WordStep dùng Material 3 trên Jetpack Compose. Nền hồng phấn `#FFF4F6`, thẻ trắng, nút chính xanh lá `#246347` và thẻ nhấn xanh nhạt `#DCEEE1`. Dùng xanh đậm cho thao tác chính của màn hình. Phông Roboto hệ thống hỗ trợ tiếng Việt. Tên app và nội dung học vẫn rõ khi điều chỉnh cỡ chữ.

| Thành phần | Quy ước |
| --- | --- |
| Lề màn hình, khoảng cách | 20 dp; khoảng cách 8, 16 và 24 dp |
| Thẻ và nút | Bo 20 dp cho thẻ, 16 dp cho nút |
| Vùng chạm | Tối thiểu 48 dp; nút chính tối thiểu 56 dp |
| Hệ màu | Lấy từ `MaterialTheme.colorScheme` qua `WordStepTheme` |
| Thành phần dùng chung | `WordStepCard`, `WordStepPrimaryButton`, `WordStepSecondaryButton` |
| Icon | Thẻ từ “Aa” và dấu tick, có bản thích ứng, đơn sắc và bản cho thiết bị cũ |

## Bàn giao màn hình

- **Trang chủ:** Một hành động chính “Bắt đầu học”. Từ bản 1.0.2 có ô “Tra từ” dưới tên app: khi gõ, kết quả (từ, nghĩa tiếng Việt, nút mở chủ đề) thay cho phần bên dưới; xóa ô thì trở lại như cũ. Thẻ bắt đầu có hình thẻ từ. Hai thẻ chủ đề nổi bật nằm phía dưới, thanh Trang chủ / Chủ đề / Ôn tập ghim cuối màn hình. Từ đã lưu và Tiến độ nằm trong Ôn tập.
- **Chủ đề, danh sách từ (P2):** Tiêu đề tiếng Việt rõ, kèm tiếng Anh. Nhấn thẻ chủ đề để mở từ. Thay dữ liệu mẫu bằng bộ từ dùng chung.
- **Flashcard (P3):** Ưu tiên từ đang học. Giữ một nút có chữ để đổi mặt thẻ, hiển thị thứ tự thẻ và câu ví dụ.
- **Quiz, kết quả (P4):** Hiện số câu, thanh tiến độ, câu hỏi và đáp án. Dùng lời phản hồi bên cạnh màu. Kết quả dựa trên lựa chọn; cho ôn lại. Bản mẫu có ba flashcard và một câu quiz với bốn lựa chọn mỗi chủ đề để xem giao diện. P4 nối quiz thật 5 câu.
- **Từ đã lưu, tiến độ, nhắc học (P5–P6):** Dùng thẻ thông báo trong trạng thái rỗng, giữ lối quay về Trang chủ. Nối Room và cài đặt vào các điểm đến hiện có.
- **Tích hợp (P1):** Giữ route và `topicId` theo tài liệu bàn giao P1. Các thành viên thay các màn hình mẫu bằng chức năng thật trong phần mình phụ trách.

Ảnh mô phỏng mục 7 là tham chiếu cho bố cục năm màn hình. Bản Android dùng tiếng Việt và ba chủ đề đã chốt. Trang chủ dùng dấu sách mở ở đầu trang và giữ icon thẻ từ cho launcher.

## Kiểm tra trước demo

- Người mới tự tìm nút bắt đầu học và quay về danh sách chủ đề.
- Dùng màn hình dọc, ngang và chữ lớn để kiểm tra nội dung có thể cuộn và không che nút.
- Kiểm tra đúng/sai bằng cả chữ lẫn màu; thử trạng thái rỗng và chủ đề thiếu dữ liệu.
- Xem icon trên launcher và thử TalkBack ở nút, thẻ và phản hồi câu hỏi.

Nguồn tham khảo: [Material Design 3](https://m3.material.io/), [Android Accessibility](https://developer.android.com/design/ui/mobile/guides/foundations/accessibility), [Adaptive icons](https://developer.android.com/develop/ui/compose/system/icon_design_adaptive).
