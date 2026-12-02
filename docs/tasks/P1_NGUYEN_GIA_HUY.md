# P1 — Nguyễn Gia Huy

## Mục tiêu của phần này

Giữ WordStep thành một ứng dụng thống nhất. Các màn hình P2–P6 phải đi đúng luồng, nhận cùng dữ liệu chủ đề và cùng hoạt động trong bản `main` cuối.

## Việc bạn phụ trách

- Điều phối việc chốt `topicId`, `wordId`, dữ liệu quiz và cách P2–P5 trao đổi dữ liệu.
- Giữ điều hướng gốc và kết nối từng màn hình vào app.
- Review PR, hỏi rõ phần chưa hoàn chỉnh, nhập phần đạt yêu cầu vào `main`.
- Tích hợp sớm một luồng hoàn chỉnh của chủ đề Đồ ăn và thức uống.
- Khi tất cả phần đã nhập, chạy thử toàn bộ luồng, sửa lỗi tích hợp và chuẩn bị bản demo.

## File chính

- `app/src/main/java/com/nhom3/wordstep/WordStepApp.kt` — route, `NavHost` và callback giữa các màn hình.
- `app/src/main/java/com/nhom3/wordstep/MainActivity.kt` — chỉ khi cần thay đổi cách khởi chạy.
- `app/src/main/java/com/nhom3/wordstep/ui/WordStepComponents.kt` và `ui/theme/WordStepTheme.kt` — thành phần/màu chung nếu có quyết định giao diện cần sửa.

Phần khung ban đầu đã được nhập từ `feature/app-shell`. Tạo nhánh mới `feature/integration` từ `main` mới nhất cho các thay đổi tích hợp tiếp theo.

## Các mốc bàn giao của bạn

1. **B1:** thống nhất model/API với Chiến và xin P2–P4 xác nhận trường dữ liệu cần dùng.
2. **Checkpoint luồng đầu:** nối một chủ đề với danh sách từ, flashcard, quiz, kết quả và lưu tiến độ.
3. **B2:** nối đủ cả ba chủ đề, từ yêu thích, tiến độ và nhắc học nếu P6 hoàn thành.

## Điều kiện hoàn thành

- Màn hình mở đúng route và giữ đúng `topicId`.
- Nút quay lại, làm lại, về chủ đề và về Trang chủ hoạt động đúng.
- Trang chủ và danh sách chủ đề dùng dữ liệu thật từ nguồn chung.
- Không còn nút chính dẫn tới màn hình mẫu hoặc thông báo “sẽ xuất hiện khi tích hợp”.
- Bản `main` chạy được hết luồng chính trên emulator hoặc điện thoại.
- Có ảnh demo và ghi chú các hạn chế còn lại.

## Cách bàn giao

Mỗi lần sửa điều hướng hoặc tích hợp, tạo PR từ `feature/integration` vào `main`. Ghi PR nào đang chờ, màn hình nào đã nối và cách kiểm tra. Dùng checklist [ghép bản cuối](../CHECKLIST_GHEP_BAN_CUOI.md).
