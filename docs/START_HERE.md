# WordStep — đọc file nào trước?

Alo cả nhà, mình để hướng dẫn theo thứ tự để mọi người biết app đang làm gì, nhận phần nào và gửi code lên ra sao. Đọc từ trên xuống giúp mình nhé.

## Thứ tự đọc

1. [Phân công P1–P6](PHAN_CONG_P1_P6.md) — xem tên người, phần việc, file cần làm và điều kiện hoàn thành.
2. Mở phiếu riêng của mình trong [danh sách task P1–P6](tasks/README.md) — xem mục tiêu, file, đầu ra và cách nghiệm thu.
3. [Quy ước code và dữ liệu](QUY_UOC_CODE_DU_LIEU.md) — xem mã chủ đề, mã từ, dữ liệu quiz và cách các màn hình nối với nhau.
4. [Thiết kế UI WordStep](THIET_KE_UI_WORDSTEP.md) — xem màu, nút và bố cục giao diện chung.
5. [Hướng dẫn GitHub](HUONG_DAN_GITHUB.md) — làm theo các bước clone/cập nhật, tạo commit và Pull Request.
6. [Checklist ghép bản cuối](CHECKLIST_GHEP_BAN_CUOI.md) — dùng khi review, tích hợp và bàn giao phần đã làm.

## Bản đầu tiên của app

WordStep giúp người Việt học từ vựng tiếng Anh. Bản đầu tiên có ba chủ đề, mỗi chủ đề 10 từ; người học chọn chủ đề, xem danh sách từ, học flashcard, làm quiz 5 câu và xem kết quả. Ứng dụng lưu từ yêu thích và tiến độ trên máy. Nhắc học là phần bổ sung nếu hoàn thành luồng học chính.

Luồng chính: **Trang chủ → Chủ đề → Danh sách từ → Flashcard → Quiz 5 câu → Kết quả**.

## Việc cần làm trước khi code

1. Mỗi bạn xác nhận với Huy phần P mình nhận, tài khoản GitHub và nhánh được giao.
2. Cả nhóm đọc [Quy ước code và dữ liệu](QUY_UOC_CODE_DU_LIEU.md), nhất là `topicId`, `wordId` và dữ liệu cần lưu sau quiz. Nếu thấy cần sửa, báo vào nhóm trước khi mỗi người tự đặt kiểu dữ liệu riêng.
3. Mọi người đồng bộ nhánh cá nhân với `main` mới nhất theo [Hướng dẫn GitHub](HUONG_DAN_GITHUB.md). Các nhánh P2–P6 được tạo trước khi nhập các PR giao diện gần đây.
4. Làm trong các file thuộc P của mình. Không sửa chung `WordStepApp.kt`, `MainActivity.kt`, màu giao diện hay file Gradle nếu chưa nhắn Huy.

## Mốc làm việc đang dự kiến

- **02–03/12:** chốt B1 gồm model/API, route và cách chạy chung project.
- **04–07/12:** làm chức năng đầu tiên; cập nhật tiến độ ở tab Updates.
- **07–09/12:** ghép thử một luồng học hoàn chỉnh trên chủ đề Đồ ăn và thức uống.
- **08–12/12:** hoàn thiện phần chính của P1–P6.
- **13–17/12:** ghép đủ ba chủ đề và hoàn thiện B2.
- **18–21/12:** kiểm tra toàn app và sửa lỗi.
- **22–26/12:** khóa bản demo, report, slides và video.
- **27/12/2026, 23:59:** hạn nộp đồ án theo đề bài.

Các mốc nội bộ là lịch đề xuất của nhóm. Nếu một phần có nguy cơ trễ, báo sớm để điều chỉnh thứ tự ghép.

Nếu bạn chưa clone repo hoặc gặp lỗi quyền, báo Huy tên tài khoản GitHub và ảnh thông báo lỗi. Đừng gửi mật khẩu, mã xác thực hay file `local.properties` vào nhóm.
