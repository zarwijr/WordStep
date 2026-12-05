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

## Luồng thử Đồ ăn và thức uống

P1 nối danh sách từ mẫu với màn hình Flashcard của P3, Quiz 5 câu của P4 và màn hình Kết quả trên cùng `food-drinks`. Bản thử dùng 5 từ mẫu để kiểm tra điều hướng. Điểm và mã từ sai được giữ trong lượt điều hướng hiện tại. Yêu thích chỉ giữ trong trạng thái bản thử. Bước mở lại app để xem tiến độ cần PR dữ liệu của P5 và danh mục của P2.

1. Mở **Bắt đầu học → Food & Drinks → Học flashcard**. Đi qua 5 thẻ, lật một thẻ và thử quay lại một thẻ.
2. Bấm **Làm Quiz chủ đề này**. Chọn 3 đáp án đúng, 2 đáp án sai. Xem điểm **3/5** và đúng hai từ cần ôn.
3. Bấm **Luyện lại** hoặc nút quay lại của thiết bị để trở về thẻ đầu. Làm quiz lần nữa và kiểm tra lượt bắt đầu ở câu 1. Bấm **Về trang chủ** ở Kết quả để thoát luồng.

## Các điểm Chiến và Hải cần xác nhận

| Người | Cần xác nhận để nối dữ liệu thật |
| --- | --- |
| Chiến (P5) | Kiểu danh mục trả về cho `topicId`, mã `wordId` ổn định và chữ ký hàm lưu câu trả lời. Đề xuất thao tác lưu trả `attemptId`; thao tác đọc lượt theo ID trả tổng câu, số đúng và danh sách mã từ sai. Xác nhận cách báo đang lưu và lưu lỗi. |
| Hải (P4) | Xác nhận dữ liệu nộp gồm `topicId` và các bộ `wordId`, `selectedOptionId`, `isCorrect`. Màn hình kết quả nhận số đúng, tổng số câu và danh sách từ sai đã được tra theo mã. Cùng đối chiếu tên test và hàm kiểm tra đầu vào giữa PR #12 và #13 trước khi nhập cả hai. |

Sau khi có repository thật, P1 sẽ gọi ViewModel để lưu bài, mở Kết quả bằng `attemptId` khi lưu thành công và lấy dữ liệu qua repository. Nếu lưu lỗi, giữ nguyên câu trả lời và cho người dùng thử lưu lại. Các điểm trên là đề xuất để nhóm xác nhận.
