# P6 — Nghiêm Tuấn Anh

## Mục tiêu của phần này

Người học tự đặt giờ nhắc học, bật/tắt nhắc và nhận thông báo phù hợp. Việc từ chối quyền thông báo không làm app lỗi hoặc cản trở học từ.

## Việc bạn phụ trách

- Tạo màn hình cài đặt để bật/tắt và chọn giờ nhắc.
- Lên lịch và hủy nhắc cục bộ theo lựa chọn của người dùng.
- Xử lý quyền thông báo trên phiên bản Android chạy thử; nếu quyền bị từ chối, báo rõ và để app tiếp tục dùng bình thường.
- Phối hợp với Huy nếu cần sửa route, `AndroidManifest.xml` hoặc dependency.
- Chuẩn bị checklist kiểm tra bằng tay cho toàn luồng trên bản `main` đã tích hợp và ghi lại lỗi thấy được.

## File dự kiến

- `app/src/main/java/com/nhom3/wordstep/ui/reminder/ReminderSettingsScreen.kt`
- `app/src/main/java/com/nhom3/wordstep/reminder/ReminderScheduler.kt`
- `AndroidManifest.xml` chỉ khi cần, sau khi thống nhất với Huy.

## Điều kiện hoàn thành

- Bật/tắt và giờ được chọn hiện đúng khi mở lại phần cài đặt.
- Bật nhắc thì lịch được đặt; tắt nhắc thì lịch được hủy.
- Cho phép hoặc từ chối quyền thông báo đều không làm crash app.
- Nhắc học không che hoặc phá luồng chọn chủ đề, flashcard, quiz và kết quả.
- Có checklist/ghi chú thiết bị và các bước đã thử; lỗi tích hợp được báo sớm.

## Thứ tự ưu tiên

Hoàn thành và kiểm tra luồng học chính trước. Sau đó hoàn thiện thông báo. Nếu cơ chế báo thức hoặc quyền Android làm phần này dài hơn dự kiến, báo Huy sớm và bàn giao trạng thái thực tế.

## Cách bàn giao

Làm trên `feature/reminder`. PR cần có ảnh màn hình cài đặt, các bước kiểm tra bật/tắt/đổi giờ/từ chối quyền và ghi rõ thiết bị hoặc emulator đã dùng. Dùng [mẫu bàn giao PR](../MAU_BAN_GIAO_PR.md).
