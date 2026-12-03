# P2 — Đỗ Nguyên Chương

## Mục tiêu của phần này

Người học nhìn thấy ba chủ đề rõ ràng, mở được danh sách phù hợp và nhận đủ 10 từ để học trong từng chủ đề.

## Việc bạn phụ trách

- Chuẩn bị 30 từ tiếng Anh, mỗi từ có nghĩa tiếng Việt và một câu ví dụ đơn giản.
- Gán mỗi từ vào đúng một trong ba chủ đề: `food-drinks`, `daily-life`, `school-work`.
- Tạo màn hình chọn chủ đề và danh sách từ. Khi người học bắt đầu, gửi đúng `topicId` để P1/P3 mở flashcard.
- Dùng model và giao diện chung sau khi P5/P1 chốt hợp đồng dữ liệu.

## File dự kiến

- `app/src/main/java/com/nhom3/wordstep/ui/topics/TopicsScreen.kt`
- `app/src/main/java/com/nhom3/wordstep/ui/topics/WordListScreen.kt`
- `app/src/main/java/com/nhom3/wordstep/data/content/VocabularyCatalog.kt`

Không sửa `WordStepApp.kt`. Nếu route hoặc callback chưa rõ, gửi tên hàm màn hình và thông tin cần nhận cho Huy.

## Bắt đầu và bàn giao đầu tiên — deadline 03/12

1. Soạn 10 từ **Đồ ăn và thức uống** và gửi nhóm để rà. Mỗi dòng có `topicId`, `wordId`, từ tiếng Anh, nghĩa tiếng Việt và ví dụ. Một dòng mẫu là `food-drinks | food-drinks-apple | apple | quả táo | I eat an apple.`

## Sau mốc đầu tiên

1. Chốt với Chiến cách giao danh mục để Room nạp dữ liệu. Chương phụ trách nội dung ba chủ đề; Chiến phụ trách đọc và nạp danh mục. Giữ mã từ ổn định sau khi đã nạp.
2. Làm hai màn hình lấy danh sách qua tham số. Gửi Huy tên hàm và callback khi chọn chủ đề hoặc bắt đầu học. Hoàn thiện hai chủ đề còn lại cho bản đủ 30 từ.

**07/12:** danh sách chủ đề và 10 từ đầu có thể mở trong app. **09/12:** luồng đầu nối tới flashcard. **12/12:** đủ 30 từ và ba chủ đề.

## Điều kiện hoàn thành

- Có đúng ba chủ đề và mỗi chủ đề có đủ 10 từ.
- Cả 30 từ có mã duy nhất, nghĩa dễ hiểu và ví dụ đúng ngữ cảnh.
- Chọn chủ đề nào thì chỉ hiện từ của chủ đề đó.
- Đổi sang một chủ đề khác và quay lại để kiểm tra hai danh sách dùng đúng dữ liệu riêng của từng chủ đề.
- Nút bắt đầu học chuyển đúng `topicId` sang flashcard.
- Màn hình theo màu, thẻ và nút chung của WordStep; dữ liệu không còn là danh sách mẫu 3 từ.

## Cách bàn giao

Làm trên `feature/topics`, cập nhật nhánh với `main`, rồi gửi PR vào `main`. Trong PR ghi số từ mỗi chủ đề, ví dụ cách mở màn hình, ảnh chụp và những từ nào cần nhóm góp ý. Điền thêm [mẫu bàn giao PR](../MAU_BAN_GIAO_PR.md).
