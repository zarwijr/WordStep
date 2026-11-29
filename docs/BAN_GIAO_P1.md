# Bàn giao khung điều hướng P1

Trong `WordStepApp.kt`, mỗi điểm đến nhận màn hình tương ứng. Giao diện tính năng nhận dữ liệu và callback từ khung điều hướng. Mỗi bạn phát triển màn hình trong file riêng, sau đó Huy kết nối vào điểm đến tương ứng khi ghép.

| Phần | Điểm đến | Thông tin và thao tác |
| --- | --- | --- |
| P2 | `topics`, `words/{topicId}` | Chọn chủ đề bằng mã ổn định, mở danh sách từ, chuyển sang flashcard cùng mã. |
| P3 | `flashcards/{topicId}` | Nhận mã chủ đề, quay lại danh sách từ hoặc mở quiz cùng mã. |
| P4 | `quiz/{topicId}`, `result/{topicId}` | Nhận mã chủ đề. P4 và P5 cần thống nhất cách lưu và truyền mã lượt làm trước khi nối kết quả thật. |
| P5 | `saved`, `progress` | Nối màn hình với kho dữ liệu dùng chung của P2–P5. |
| P6 | `settings` | Nối phần cài đặt nhắc học. |

Mã chủ đề mẫu là `daily-life`, `school-work` và `food-drinks`. Chốt mã với P2 và P5 trước khi chuẩn bị dữ liệu.

Khi ghép, mở lần lượt cả ba chủ đề và đi qua Danh sách từ → Flashcard → Quiz → Kết quả. Kiểm tra tên chủ đề giữ đúng, nút Quay lại về màn hình trước, và nút Về danh sách chủ đề đưa người dùng ra khỏi luồng học. Từ Trang chủ, mở thêm Từ đã lưu, Tiến độ và Cài đặt nhắc học.
