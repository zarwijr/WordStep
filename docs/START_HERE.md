# WordStep — đọc file nào trước?

Alo cả nhà, mình để hướng dẫn theo thứ tự để mọi người biết app đang làm gì, nhận phần nào và gửi code lên ra sao. Đọc từ trên xuống giúp mình nhé.

## Việc cần làm hôm nay, 03/12

Mở phiếu mang tên mình và xem mục bàn giao đầu tiên. Trước khi hết ngày, trả lời trong nhóm theo mẫu **P__ | Đã xem phiếu | Đầu ra: ảnh, file hoặc link | Đang vướng: …**. Ghi tiến độ và số giờ vào [tab Updates](https://docs.google.com/spreadsheets/d/1PzkgTASaeGPKuatCLVod1Zw6tgt7YDV6X-GWR79vCuM/edit#gid=594615074). Mốc này chấp nhận bản nháp, chưa cần PR. Nếu chưa kịp, gửi phần đã có và ghi thời điểm dự kiến bổ sung.

## Thứ tự đọc

1. Mở phiếu riêng của mình trong [danh sách task P1–P6](tasks/README.md) — xem đầu ra đầu tiên, deadline và cách nghiệm thu.
2. [Lộ trình và mốc bàn giao](LO_TRINH_VA_MOC_BAN_GIAO.md) — xem cả nhóm làm gì ở từng mốc.
3. [Quy ước code và dữ liệu](QUY_UOC_CODE_DU_LIEU.md) — xem mã chủ đề, mã từ, dữ liệu quiz và cách các màn hình nối với nhau.
4. [Thiết kế UI WordStep](THIET_KE_UI_WORDSTEP.md) — xem màu, nút và bố cục giao diện chung.
5. [Hướng dẫn GitHub](HUONG_DAN_GITHUB.md) — clone/cập nhật, commit và gửi Pull Request.
6. [Checklist ghép bản cuối](CHECKLIST_GHEP_BAN_CUOI.md) — review, tích hợp và bàn giao.
7. [Tin nhắn giao việc](TIN_NHAN_GIAO_VIEC.md) — bản soạn sẵn để Huy gửi và tag từng bạn.

## Bản đầu tiên của app

WordStep giúp người Việt học từ vựng tiếng Anh. Bản đầu tiên có ba chủ đề, mỗi chủ đề 10 từ; người học chọn chủ đề, xem danh sách từ, học flashcard, làm quiz 5 câu và xem kết quả. Ứng dụng lưu từ yêu thích và tiến độ trên máy. Bản nộp có một thông báo nhắc học cục bộ. P6 làm song song, tách khỏi lần ghép thử luồng học ngày 09/12.

Luồng chính đi từ **Trang chủ → Chủ đề → Danh sách từ → Flashcard → Quiz 5 câu → Kết quả**. Ba tính năng học chính là học từ theo chủ đề, học bằng flashcard và làm quiz.

## Các yêu cầu kỹ thuật theo đề bài IT133IU

- P1–P6 dùng Jetpack Compose, Material 3 và Jetpack Navigation, chia chức năng theo lớp/file và kiểm tra cả màn hình dọc lẫn ngang.
- P1 và P5 thống nhất cách nối ViewModel với repository. P3/P4 quản lý trạng thái học và quiz theo MVVM. Màn hình nhận dữ liệu hiển thị và gửi thao tác qua callback.
- P5 lưu danh mục và lượt quiz bằng Room. P5/P6 thống nhất dùng SharedPreferences hoặc DataStore cho danh sách ID yêu thích và cài đặt nhắc học. P6 phụ trách thông báo cục bộ cùng xử lý quyền.
- P3, P4 và P5 mỗi người bàn giao một unit test bảo vệ hành vi của phần mình. P6 phối hợp chạy bộ test và kiểm tra luồng bằng tay. Xem [checklist ghép](CHECKLIST_GHEP_BAN_CUOI.md).

## Việc cần làm trước khi code

1. Mỗi bạn xác nhận với Huy phần P mình nhận, tài khoản GitHub và nhánh được giao.
2. Cả nhóm đọc [Quy ước code và dữ liệu](QUY_UOC_CODE_DU_LIEU.md), nhất là `topicId`, `wordId` và dữ liệu cần lưu sau quiz. Nếu thấy cần sửa, báo vào nhóm trước khi mỗi người tự đặt kiểu dữ liệu riêng.
3. Mọi người đồng bộ nhánh cá nhân với `main` mới nhất theo [Hướng dẫn GitHub](HUONG_DAN_GITHUB.md). Các nhánh P2–P6 được tạo trước khi nhập các PR giao diện gần đây.
4. Làm trong các file thuộc P của mình. Không sửa chung `WordStepApp.kt`, `MainActivity.kt`, màu giao diện hay file Gradle nếu chưa nhắn Huy.

Trong lúc Huy và Chiến chốt dữ liệu, Chương có thể soạn trước 10 từ Đồ ăn và thức uống, Huyền và Hải dùng dữ liệu mẫu để chuẩn bị bố cục, còn Tuấn Anh chuẩn bị giao diện cài đặt và các bước kiểm thử.

Nếu bạn chưa clone repo hoặc gặp lỗi quyền, báo Huy tên tài khoản GitHub và ảnh thông báo lỗi. Đừng gửi mật khẩu, mã xác thực hay file `local.properties` vào nhóm.
