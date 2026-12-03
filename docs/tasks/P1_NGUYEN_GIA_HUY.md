# P1 — Nguyễn Gia Huy

## Mục tiêu của phần này

Giữ WordStep thành một ứng dụng thống nhất. Các màn hình P2–P6 phải đi đúng luồng, nhận cùng dữ liệu chủ đề và cùng hoạt động trong bản `main` cuối.

## Việc bạn phụ trách

- Điều phối việc chốt `topicId`, `wordId`, dữ liệu quiz và cách P2–P5 trao đổi dữ liệu.
- Giữ điều hướng gốc và kết nối từng màn hình vào app.
- Review PR, hỏi rõ phần chưa hoàn chỉnh, nhập phần đạt yêu cầu vào `main`.
- Tích hợp sớm một luồng hoàn chỉnh của chủ đề Đồ ăn và thức uống.
- Chốt cách điều hướng nối với Android ViewModel và repository cùng P5. Sau khi nhập các phần, kiểm tra toàn luồng và phối hợp P6 chuẩn bị demo.

## File chính

- `app/src/main/java/com/nhom3/wordstep/WordStepApp.kt` — route, `NavHost` và callback giữa các màn hình.
- `app/src/main/java/com/nhom3/wordstep/MainActivity.kt` — chỉ khi cần thay đổi cách khởi chạy.
- `app/src/main/java/com/nhom3/wordstep/ui/WordStepComponents.kt` và `ui/theme/WordStepTheme.kt` — thành phần/màu chung nếu có quyết định giao diện cần sửa.

Phần khung ban đầu đã được nhập từ `feature/app-shell`. Tạo nhánh mới `feature/integration` từ `main` mới nhất cho các thay đổi tích hợp tiếp theo.

## Các mốc bàn giao của bạn

1. **Đến 03/12:** cùng Chiến rà [bảng bàn giao dữ liệu](../QUY_UOC_CODE_DU_LIEU.md) với P2–P4. Cập nhật nơi công bố quyết định, chữ ký hàm màn hình và cách lấy mã lượt quiz sau khi lưu. Review PR nền khi Chiến gửi.
2. **07–09/12:** nối các phần đã sẵn sàng cho chủ đề Đồ ăn và thức uống trên nhánh ghép thử. Kiểm tra chọn chủ đề → danh sách từ → flashcard → quiz 5 câu → kết quả → mở lại app vẫn thấy lượt trong Tiến độ. Báo cho từng người phần còn thiếu để họ cập nhật PR của mình.
3. **13–17/12:** nối đủ cả ba chủ đề, từ yêu thích, tiến độ và phần nhắc học từ P6. Dùng [checklist ghép](../CHECKLIST_GHEP_BAN_CUOI.md) để rà bản chung.

**Mốc đầu tiên — 03/12:** công bố route và model/API chung cùng Chiến, yêu cầu P2–P4 xác nhận từng trường mình cần. **Mốc luồng đầu — 09/12. Mốc ghép đủ — 17/12.**

## Điều kiện hoàn thành

- Màn hình mở đúng route và giữ đúng `topicId`.
- Nút quay lại, làm lại, về chủ đề và về Trang chủ hoạt động đúng.
- Trang chủ và danh sách chủ đề dùng dữ liệu thật từ nguồn chung.
- Không còn nút chính dẫn tới màn hình mẫu hoặc thông báo “sẽ xuất hiện khi tích hợp”.
- Bản `main` chạy được hết luồng chính trên emulator hoặc điện thoại.
- Có ảnh demo và ghi chú các hạn chế còn lại.

## Cách bàn giao

Mở PR tích hợp vào `main` khi có một nhóm thay đổi chạy được. Ghi PR tính năng nào liên quan, màn hình nào đã nối và cách kiểm tra. Sau khi nhập, cập nhật `main` và xem lại luồng vừa nối cùng người phụ trách.
