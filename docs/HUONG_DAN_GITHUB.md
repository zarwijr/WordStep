# Hướng dẫn GitHub Desktop cho nhóm WordStep

Làm theo hướng dẫn này khi bắt đầu nhận task, khi gửi phần đã làm và sau khi phần của bạn được nhập vào bản chung. Nhóm dùng **một repo**, mỗi người làm trên **một nhánh riêng**, rồi gửi **Pull Request (PR)** để Huy review và nhập vào `main`.

Repo: [github.com/zarwijr/WordStep](https://github.com/zarwijr/WordStep)

## 1. Nhận lời mời và clone repo

1. Đăng nhập GitHub Desktop bằng tài khoản GitHub đã gửi cho Huy.
2. Mở thông báo GitHub hoặc email mời cộng tác viên, bấm **Accept invitation**. Nếu repo không mở được, gửi Huy username GitHub để kiểm tra.
3. Chọn **File → Clone repository… → GitHub.com → zarwijr/WordStep → Clone**. Có thể chọn **Open in GitHub Desktop** từ trang repo.
4. Clone một lần vào máy. Nếu đã có thư mục `WordStep` thì dùng lại thư mục đó, không clone thêm bản thứ hai.
5. Mở Android Studio → **File → Open** → chọn thư mục `WordStep` có file `settings.gradle.kts`; chờ Gradle Sync xong.

## 2. Đồng bộ nhánh được giao trước khi code

Tại thời điểm hướng dẫn này được cập nhật (**02/12/2026**), các nhánh P2–P6 được tạo từ commit cũ trước khi nhập các PR giao diện. Vì vậy, trước lần code đầu tiên, cần lấy `main` mới nhất vào nhánh của mình.

1. Trong GitHub Desktop, chọn nhánh `main` ở **Current Branch**.
2. Bấm **Fetch origin**; nếu hiện **Pull origin**, bấm để lấy bản mới nhất.
3. Chọn nhánh được giao trong [Phân công P1–P6](PHAN_CONG_P1_P6.md), ví dụ `feature/topics`.
4. Chọn menu **Branch → Update from main**. Xác nhận chỉ khi danh sách **Changes** trống và bạn chưa có code riêng chưa lưu.
5. Nếu bạn đã bắt đầu code, hãy commit phần đang làm trước. Không bấm **Discard changes**, không chọn đưa thay đổi sang `main`. Nếu thấy conflict hoặc không chắc lựa chọn nào, dừng lại và gửi ảnh cho Huy.

Khi GitHub Desktop cho biết nhánh đã cập nhật với `main`, mở lại Android Studio và chờ Gradle Sync. Sau đó mới bắt đầu sửa file.

## 3. Làm và lưu phần việc

1. Kiểm tra **Current Branch** đang là nhánh của bạn trước khi sửa.
2. Mở file đúng trong [Phân công P1–P6](PHAN_CONG_P1_P6.md). Không sửa `WordStepApp.kt`, `MainActivity.kt`, theme hay Gradle nếu chưa báo Huy.
3. Thỉnh thoảng lưu trong Android Studio. Khi xong một việc nhỏ, quay lại GitHub Desktop và đọc danh sách **Changes**.
4. Chỉ giữ các file liên quan đến task. Không đưa `local.properties`, mật khẩu/token, thư mục `build`, `.gradle`, `.idea` hay bản sao project vào PR.
5. Ở ô **Summary**, ghi một câu cụ thể, ví dụ `Add topic list and vocabulary content`. Bấm **Commit to feature/topics**.
6. Có thể tạo nhiều commit nhỏ trên cùng nhánh; không cần chờ làm xong tất cả mới lưu.

## 4. Đẩy nhánh lên GitHub

- Lần đầu của nhánh: bấm **Publish branch**.
- Các lần sau: bấm **Push origin**.

Publish/Push chỉ đưa nhánh của bạn lên GitHub; nó chưa nhập code vào bản chính `main`.

## 5. Tạo Pull Request

1. Trên GitHub Desktop, bấm **Create Pull Request** hoặc mở repo trên GitHub → **Pull requests → New pull request**.
2. Chọn **base: `main`** và **compare: nhánh của bạn**. Kiểm tra chiều là nhánh của bạn sẽ đi vào `main`.
3. Dùng [mẫu bàn giao PR](MAU_BAN_GIAO_PR.md) để ghi nội dung, file chính, cách xem thử và phần còn thiếu.
4. Gửi link PR vào nhóm, nhờ người review được ghi ở tab Tasks xem giúp. Huy là người nhập PR vào `main` sau khi review.

Nếu Huy hoặc reviewer đề nghị sửa, tiếp tục sửa trên **cùng nhánh**, commit rồi bấm **Push origin**. PR cũ tự cập nhật; không tạo PR mới cho cùng một task.

## 6. Lấy bản mới sau khi PR được nhập

1. Commit mọi thay đổi còn dang dở trên nhánh của mình.
2. Chọn `main`, bấm **Fetch origin → Pull origin**.
3. Chuyển lại nhánh mình và chọn **Branch → Update from main** trước khi tiếp tục làm task tiếp theo.
4. Mở Android Studio, chờ Gradle Sync, rồi chạy app để xem phần đã nhập.

## GitHub Desktop đang hỏi chọn gì?

- **Leave my changes on [tên nhánh]**: để phần đang làm ở đúng nhánh, dùng khi cần chuyển nhánh mà chưa muốn mang thay đổi sang nhánh khác.
- **Bring my changes to main**: không chọn cho công việc nhóm WordStep.
- **Commit**: lưu một mốc code trên máy trong nhánh hiện tại.
- **Publish branch / Push origin**: tải nhánh và commit của bạn lên GitHub.
- **Pull Request**: đề nghị review và nhập nhánh vào `main`; PR chưa tự trở thành bản chính.
- **Merge**: nhập PR đã được review vào `main`; việc này do Huy thực hiện.

## Nếu gặp vấn đề

- **Không clone/mở repo được:** kiểm tra đã bấm Accept invitation chưa; gửi Huy username và ảnh lỗi.
- **Nhánh có Changes trước khi bắt đầu:** đừng bỏ các thay đổi; chụp màn hình và nhờ Huy kiểm tra.
- **Có conflict:** không xóa file hoặc chọn “ours/theirs” ngẫu nhiên; gửi link PR/ảnh conflict cho Huy.
- **App không chạy sau khi đồng bộ:** ghi nguyên thông báo lỗi, thiết bị/emulator đang chọn và file vừa sửa; gửi vào nhóm.

Không gửi mật khẩu GitHub, mã đăng nhập, token hay nội dung `local.properties` vào chat hoặc PR.
