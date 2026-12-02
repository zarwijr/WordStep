# Phiếu công việc từng người

Mọi người đọc phiếu được gắn với tên mình. Tài liệu chung về sản phẩm, dữ liệu và GitHub nằm ở [START_HERE](../START_HERE.md).

| Người phụ trách | Phần | Phiếu công việc |
| --- | --- | --- |
| Nguyễn Gia Huy | P1 — Khung app và tích hợp | [P1 — Nguyễn Gia Huy](P1_NGUYEN_GIA_HUY.md) |
| Đỗ Nguyên Chương | P2 — Chủ đề và từ vựng | [P2 — Đỗ Nguyên Chương](P2_DO_NGUYEN_CHUONG.md) |
| Trần Thị Ngọc Huyền | P3 — Flashcard | [P3 — Trần Thị Ngọc Huyền](P3_TRAN_THI_NGOC_HUYEN.md) |
| Ngô Quang Hải | P4 — Quiz và kết quả | [P4 — Ngô Quang Hải](P4_NGO_QUANG_HAI.md) |
| Huỳnh Văn Quang Chiến | P5 — Dữ liệu và tiến độ | [P5 — Huỳnh Văn Quang Chiến](P5_HUYNH_VAN_QUANG_CHIEN.md) |
| Nghiêm Tuấn Anh | P6 — Nhắc học và kiểm tra | [P6 — Nghiêm Tuấn Anh](P6_NGHIEM_TUAN_ANH.md) |

## Cách dùng

1. Huy đăng một tin chung để cả nhóm nắm mục tiêu, luồng app và cách phối hợp.
2. Trong cùng tin đó hoặc trả lời bên dưới, Huy tag từng bạn và gửi đúng link phiếu của bạn ấy.
3. Mỗi bạn xác nhận phần việc, tài khoản/nhánh GitHub và báo sớm nếu thấy thiếu hoặc trùng với phần khác.
4. Tất cả cùng dùng [quy ước code và dữ liệu](../QUY_UOC_CODE_DU_LIEU.md). Nếu có đề xuất sửa, thống nhất trong nhóm rồi cập nhật tài liệu trước khi code phụ thuộc vào model đó.

Các phiếu là hướng dẫn làm việc theo phân công hiện tại. Người phụ trách có thể đề xuất cách làm khác trong PR nếu vẫn đáp ứng đầu ra và đã thống nhất với Huy.

## Tự thử phần của mình trước khi ghép

Các màn hình mới nằm trong file riêng. Khi Huy chưa nối chúng vào `WordStepApp.kt`, chạy app từ Trang chủ vẫn sẽ thấy màn hình mẫu.

- Nếu xem được bằng Compose Preview, dùng dữ liệu mẫu để rà bố cục. Với thao tác như lật thẻ, tính điểm hoặc lưu dữ liệu, chạy thử trên emulator hoặc điện thoại và ghi rõ cách mở.
- Nếu chưa có cách mở màn hình mới trên thiết bị, gửi chữ ký hàm màn hình cho Huy và mở PR nháp. Huy và người phụ trách có thể nối màn hình trên nhánh ghép thử để cùng kiểm tra. Ghi rõ bước nào đã thử và bước nào còn chờ ghép.
- Khi mở PR, gửi link vào nhóm kèm mã P, đầu ra đã có, cách thử và phần đang chờ ai. Dùng [hướng dẫn GitHub Desktop](../HUONG_DAN_GITHUB.md) và [mẫu mô tả PR](../MAU_BAN_GIAO_PR.md).

## Definition of Done dùng chung

Một task chỉ được đánh dấu **Hoàn thành** sau khi:

1. Hành vi chính trong phiếu của task hoạt động.
2. Dữ liệu và callback khớp với quy ước chung đã chốt.
3. Người làm tự build và mở phần của mình trên emulator hoặc điện thoại, rồi thử trạng thái đúng, sai và biên liên quan.
4. Với phần có giao diện, kiểm tra theme WordStep và khả năng đọc, cuộn, bấm nút ở màn hình dọc và ngang.
5. PR ghi file đã sửa, cách thử, minh chứng phù hợp và việc còn thiếu.
6. PR được review và nhập vào `main`. Nhóm đã thử lại màn hình hoặc luồng tương ứng trên `main` sau khi nối.

Khi gửi PR, cập nhật **Chờ review**. Nếu PR đã nhập nhưng màn hình còn chờ nối, ghi chú **Đã nhập PR, chờ ghép** kèm link. Đánh dấu **Hoàn thành** sau khi đã thử được luồng trên `main`. Ghi cập nhật trong tab Updates của nhóm.
