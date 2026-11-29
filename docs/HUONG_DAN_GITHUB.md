# Làm việc chung trên WordStep

## 1. Clone và mở app

1. Đăng nhập GitHub Desktop bằng tài khoản đã gửi cho Huy. Nếu nhận lời mời vào repo, bấm **Accept invitation**.
2. Mở [repo WordStep](https://github.com/zarwijr/WordStep), chọn **Code → Open with GitHub Desktop**, chọn chỗ lưu trên máy rồi bấm **Clone**.
3. Trong Android Studio, chọn **File → Open** và mở thư mục **WordStep** vừa tải. Thư mục đúng có file `settings.gradle.kts`.
4. Chờ Gradle Sync. Nếu Android Studio yêu cầu cài Android SDK cho project, làm theo thông báo. Chọn thiết bị Android hoặc máy giả lập, rồi bấm **Run ▶**.

## 2. Tạo nhánh cho phần mình

Trong GitHub Desktop, chọn **Current Branch → main**, bấm **Fetch origin** rồi **Pull origin** nếu có cập nhật. Chọn **Current Branch → New Branch** để tạo nhánh từ `main`. Ví dụ: `feature/topics` (P2), `feature/flashcard` (P3), `feature/quiz` (P4), `feature/data-progress` (P5), `feature/reminder` (P6).

Giữ nhánh đó khi sửa bằng Android Studio. Mỗi nhánh nên tập trung vào một phần việc.

## 3. Gửi phần đã làm

1. Trong GitHub Desktop, xem **Changes**, chọn các file thuộc phần mình, điền **Summary** và bấm **Commit to [tên nhánh]**.
2. Bấm **Publish branch** lần đầu. Những lần sau bấm **Push origin**.
3. Trên [GitHub](https://github.com/zarwijr/WordStep), vào **Pull requests → New pull request**. Chọn **base** là `main`, **compare** là nhánh của mình. Ghi đã làm gì, cách mở thử và phần còn vướng nếu có.
4. Bấm **Create pull request** và gửi link vào nhóm để Huy và các bạn review. Nếu cần sửa, commit và push tiếp trên cùng nhánh. Pull Request sẽ tự cập nhật.

## 4. Lấy bản chung sau khi ghép

Commit phần đang làm trước khi chuyển nhánh. Trong GitHub Desktop, chuyển sang `main`, bấm **Fetch origin** rồi **Pull origin** nếu có. Quay lại Android Studio và **Run ▶** để xem bản vừa ghép.

Nếu không clone hoặc push được, gửi Huy tên tài khoản GitHub và thông báo lỗi để kiểm tra quyền truy cập.
