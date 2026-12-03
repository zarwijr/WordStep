# P6 — Nghiêm Tuấn Anh

## Mục tiêu của phần này

Người học tự đặt giờ nhắc học, bật/tắt nhắc và nhận thông báo phù hợp. Việc từ chối quyền thông báo không làm app lỗi hoặc cản trở học từ.

## Việc bạn phụ trách

- Tạo màn hình cài đặt để bật/tắt và chọn giờ nhắc. Lưu lựa chọn bằng SharedPreferences hoặc DataStore theo cách đã thống nhất với P5.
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

1. Có thể làm giao diện giờ nhắc và chuẩn bị checklist ngay trên nhánh riêng. Gửi Huy cách mở màn hình và các thay đổi ở file dùng chung nếu có.
2. Khi nhóm ghép thử chủ đề đầu tiên, tự đi từ Trang chủ đến Kết quả, mở lại app và kiểm tra Tiến độ. Ghi thiết bị, nhánh hoặc commit, bước tái hiện và kết quả để người phụ trách sửa được.
3. Giữ nhắc học ở mức một giờ nhắc cục bộ do người dùng đặt. Nếu gặp lỗi quyền hoặc lên lịch, báo Huy sớm để cùng xử lý. Phần thông báo cần có trong bản nộp theo đề bài.

**Mốc đầu tiên — 03/12:** gửi bố cục màn hình nhắc học và checklist kiểm thử luồng. **07/12:** có giao diện cài đặt mẫu. **09/12:** thử luồng ghép của chủ đề đầu và ghi lỗi. **12/12:** gửi PR nhắc học gồm bật/tắt, đổi giờ và xử lý quyền. **21/12:** chạy ba unit test do P3–P5 bàn giao và hoàn tất kiểm tra bản ghép.

## Cách bàn giao

Làm trên `feature/reminder`. PR ghi thiết bị hoặc emulator và cách thử bật, đổi giờ, tắt và từ chối quyền. Đặt giờ gần để kiểm tra có thông báo. Sau khi đổi giờ hoặc tắt, kiểm tra lịch cũ đã được hủy. Gửi kèm ghi chú kiểm tra luồng học và dùng [mẫu bàn giao PR](../MAU_BAN_GIAO_PR.md).
