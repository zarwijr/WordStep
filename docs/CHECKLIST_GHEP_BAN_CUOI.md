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
- [ ] Người làm ghi cách đã xem thử. Nếu màn hình chưa nối, ghi bước kiểm tra thực tế còn chờ Huy và cập nhật sau khi ghép.
- [ ] PR không xóa tính năng đã có và dùng đúng `topicId`, `wordId`, model chung.
- [ ] Sau merge, chuyển `main` sang bản mới nhất và đảm bảo app vẫn mở được.

Nếu PR cần sửa, ghi góp ý rõ trong PR. Người làm sửa trên cùng nhánh, commit và push tiếp. Không merge PR đang lỗi hoặc không biết cách kiểm tra.

## C. Thứ tự ghép đề xuất

1. **P5 cùng P1–P4 chốt dữ liệu.** Review PR nền rồi lấy model chung vào các nhánh làm việc.
2. **Ghép thử một chủ đề từ 07–09/12.** P2 cung cấp 10 từ Đồ ăn và thức uống và danh sách từ. P3 cung cấp flashcard, P4 cung cấp quiz và kết quả, P5 cung cấp thao tác lưu và đọc lượt quiz.
3. **P1 nối từng màn hình khi đã có phần bàn giao,** để cả nhóm sớm thử luồng đến Kết quả và xem lại Tiến độ sau khi mở lại app. P6 hỗ trợ chạy thử và ghi lỗi. Khi có lỗi trong tính năng, chuyển cho người phụ trách. Huy xử lý phần điều hướng và kết nối.
4. **Mở rộng ra cả ba chủ đề.** Nhập các PR hoàn thiện về danh mục 30 từ, flashcard, quiz, yêu thích và tiến độ. Ghép thông báo nhắc học từ P6 vào bản nộp. Chạy lại checklist dưới đây trên `main`.

Nếu thứ tự thực tế thay đổi, cập nhật nhóm và tab Tasks để mọi người biết phần nào đang chờ phần khác.

## D. Kiểm tra luồng hoàn chỉnh

Trên bản `main` mới nhất, Huy và ít nhất một thành viên khác cùng xem:

- [ ] Trang chủ mở được Chủ đề.
- [ ] Cả ba chủ đề có đúng 10 từ và mở đúng danh sách.
- [ ] Flashcard đi đúng chủ đề; nghĩa, ví dụ, thứ tự từ và yêu thích hoạt động.
- [ ] Quiz có 5 câu, mỗi câu 4 lựa chọn; điểm không bị tính hai lần.
- [ ] Kết quả đúng với câu trả lời và có các từ cần ôn.
- [ ] Từ đã lưu và tiến độ còn sau khi thoát/mở app.
- [ ] Nhắc học bật/tắt, đổi giờ, nhận được thông báo cục bộ và xử lý được trường hợp từ chối quyền.
- [ ] Không có nút chính dẫn tới màn hình trống hoặc route lỗi.
- [ ] Giao diện theo màu hồng phấn/xanh lá, chữ dễ đọc, màn hình cuộn được và các nút chính bấm được.

## E. Kiểm tra kiến trúc và unit test theo đề bài

- [ ] P1 và P5 đối chiếu ViewModel, repository và cách chia phần theo lớp/file. Danh mục và lượt quiz lưu Room. Các tùy chọn yêu thích và giờ nhắc còn sau khi mở lại app.
- [ ] P3 thêm unit test chuyển thẻ ở biên, ví dụ đang ở thẻ cuối và bấm tiếp.
- [ ] P4 thêm unit test tính điểm, ví dụ ba câu đúng và hai câu sai cho kết quả 3/5.
- [ ] P5 thêm unit test tổng hợp danh sách mã từ sai từ dữ liệu câu trả lời.
- [ ] P6 cùng các tác giả chạy ba unit test trên bản đã ghép. Các file unit test đặt trong `app/src/test/java/com/nhom3/wordstep/` theo phần phụ trách.

## F. Bàn giao từ từng bạn để Huy viết report

Mỗi thành viên gửi cùng PR:

- 2–3 câu mô tả mình đã làm và vì sao làm như vậy.
- Tên file/màn hình/chức năng đã hoàn thành.
- Những kiến thức hoặc công cụ đã dùng trong môn.
- Ảnh chụp phần app mình làm và cách mở lại.
- Phần còn thiếu, giới hạn và người hỗ trợ (nếu có).

Huy dùng thông tin thật từ code, nguồn tham khảo và đóng góp từng người để tự viết report. Không ghi tính năng là hoàn thành nếu chưa có trong `main` hoặc chưa kiểm tra được.

## G. Trước khi nộp

- [ ] Lưu bản cuối và mã nguồn đã ghép trong repo public `WordStep`.
- [ ] Hoàn thiện report theo định dạng Pre-thesis; ghi tên và đóng góp của sáu thành viên, dẫn nguồn và diễn đạt bằng hiểu biết của nhóm.
- [ ] Thành viên tự viết report và tự làm slides. Khai báo việc sử dụng AI trong phụ lục report theo đề bài.
- [ ] Thu video trình bày 10–15 phút có tiếng, đủ thành viên tham gia, YouTube đặt **Unlisted** và đưa link vào report.
- [ ] Trưởng nhóm nộp source code, report Word/PDF, slides và link video lên Blackboard trước **23:59 ngày 27/12/2026**.
- [ ] Sau mốc bản ổn định, lưu thêm bản backup riêng lên Drive theo cách nhóm đã thống nhất.
