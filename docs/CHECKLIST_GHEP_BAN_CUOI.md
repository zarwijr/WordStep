# Checklist review PR, ghép app và bàn giao bản cuối

Huy dùng checklist này để nhận phần code của các bạn và hoàn thành bản chung. Mọi người không gửi code qua Drive để chép tay; code được nhập bằng Pull Request vào repo WordStep.

## A. Trước khi mọi người code song song

- [ ] Cả nhóm xác nhận ba `topicId`, quy tắc `wordId` và các trường cần lưu theo [Quy ước code và dữ liệu](QUY_UOC_CODE_DU_LIEU.md).
- [ ] P5 gửi sớm model và API dữ liệu dự kiến; P2, P3, P4 xác nhận dữ liệu màn hình mình cần.
- [ ] Huy review/nhập PR nền của P5 có model dùng chung và điểm gọi dữ liệu. Không để từng người tạo class trùng tên.
- [ ] Mỗi người lấy `main` mới nhất vào nhánh riêng theo [Hướng dẫn GitHub](HUONG_DAN_GITHUB.md).

Trong lúc chờ model, P2 chuẩn bị danh sách 30 từ; P3/P4/P6 có thể làm bố cục màn hình theo thiết kế nhưng không tạo model dữ liệu thay thế.

## B. Review từng Pull Request

Trước khi Huy merge PR, kiểm tra:

- [ ] Base là `main`, compare là nhánh đúng của người làm.
- [ ] Mô tả PR dùng [mẫu bàn giao](MAU_BAN_GIAO_PR.md), có route, file chính và phần còn thiếu.
- [ ] Người review theo tab Tasks đã xem; câu hỏi hoặc yêu cầu sửa đã được xử lý.
- [ ] Thay đổi chỉ nằm trong phần việc được giao; không có mật khẩu, `local.properties`, file build, dependency không thống nhất hoặc sửa nhầm file chung.
- [ ] Người làm đã mở app và tự xem phần của mình; Huy hoặc reviewer hiểu cách kiểm tra lại.
- [ ] PR không xóa tính năng đã có và dùng đúng `topicId`, `wordId`, model chung.
- [ ] Sau merge, chuyển `main` sang bản mới nhất và đảm bảo app vẫn mở được.

Nếu PR cần sửa, ghi góp ý rõ trong PR. Người làm sửa trên cùng nhánh, commit và push tiếp. Không merge PR đang lỗi hoặc không biết cách kiểm tra.

## C. Thứ tự ghép đề xuất

1. **P5 — model/API nền:** chốt model và cách đọc/ghi dữ liệu; nhập trước để các phần khác dùng chung.
2. **P2 — chủ đề và từ:** đưa đủ ba chủ đề, 30 từ vào nguồn dữ liệu và hoàn thiện danh sách chủ đề/từ.
3. **P3 — flashcard:** nhận danh sách từ của chủ đề, lật thẻ và gửi thao tác yêu thích qua callback.
4. **P4 — quiz/kết quả:** nhận đúng bộ từ/câu hỏi, trả về điểm và mã từ sai.
5. **P5 — Room, yêu thích, tiến độ:** nối màn hình và lưu dữ liệu thật sau khi các model/flow rõ.
6. **P6 — nhắc học:** thêm cài đặt và thông báo cục bộ nếu luồng chính đã ổn.
7. **P1/Huy — nối điều hướng và xử lý phần tích hợp:** thêm route vào `WordStepApp.kt`, sửa callback/dữ liệu theo thống nhất. Tạo nhánh tích hợp từ `main` và PR riêng nếu có thay đổi code.

Nếu thứ tự thực tế thay đổi, cập nhật nhóm và tab Tasks để mọi người biết phần nào đang chờ phần khác.

## D. Kiểm tra luồng hoàn chỉnh

Trên bản `main` mới nhất, Huy và ít nhất một thành viên khác cùng xem:

- [ ] Trang chủ mở được Chủ đề.
- [ ] Cả ba chủ đề có đúng 10 từ và mở đúng danh sách.
- [ ] Flashcard đi đúng chủ đề; nghĩa, ví dụ, thứ tự từ và yêu thích hoạt động.
- [ ] Quiz có 5 câu, mỗi câu 4 lựa chọn; điểm không bị tính hai lần.
- [ ] Kết quả đúng với câu trả lời và có các từ cần ôn.
- [ ] Từ đã lưu và tiến độ còn sau khi thoát/mở app.
- [ ] Nhắc học bật/tắt và quyền thông báo xử lý rõ; nếu chưa xong, ghi nhận là giới hạn.
- [ ] Không có nút chính dẫn tới màn hình trống hoặc route lỗi.
- [ ] Giao diện theo màu hồng phấn/xanh lá, chữ dễ đọc, màn hình cuộn được và các nút chính bấm được.

## E. Bàn giao từ từng bạn để Huy viết report

Mỗi thành viên gửi cùng PR:

- 2–3 câu mô tả mình đã làm và vì sao làm như vậy.
- Tên file/màn hình/chức năng đã hoàn thành.
- Những kiến thức hoặc công cụ đã dùng trong môn.
- Ảnh chụp phần app mình làm và cách mở lại.
- Phần còn thiếu, giới hạn và người hỗ trợ (nếu có).

Huy dùng thông tin thật từ code, nguồn tham khảo và đóng góp từng người để tự viết report. Không ghi tính năng là hoàn thành nếu chưa có trong `main` hoặc chưa kiểm tra được.

## F. Trước khi nộp

- [ ] Lưu bản cuối và mã nguồn đã ghép trong repo public `WordStep`.
- [ ] Hoàn thiện report theo định dạng Pre-thesis; ghi tên và đóng góp của sáu thành viên, dẫn nguồn và diễn đạt bằng hiểu biết của nhóm.
- [ ] Hoàn thiện slides dựa trên report.
- [ ] Thu video trình bày 10–15 phút có tiếng, đủ thành viên tham gia, YouTube đặt **Unlisted** và đưa link vào report.
- [ ] Trưởng nhóm nộp source code, report Word/PDF, slides và link video lên Blackboard trước **23:59 ngày 27/12/2026**.
- [ ] Sau mốc bản ổn định, lưu thêm bản backup riêng lên Drive theo cách nhóm đã thống nhất.
