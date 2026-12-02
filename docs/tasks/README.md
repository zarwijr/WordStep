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

## Definition of Done dùng chung

Một task chỉ được đánh dấu **Hoàn thành** sau khi:

1. Hành vi chính trong phiếu của task hoạt động.
2. Dữ liệu và callback khớp với quy ước chung đã chốt.
3. Người làm tự build và mở phần của mình trên emulator hoặc điện thoại, rồi thử trạng thái đúng, sai và biên liên quan.
4. Giao diện theo theme WordStep, dùng được ở portrait và landscape, không che nội dung hoặc nút.
5. PR ghi file đã sửa, cách thử, ảnh minh chứng và việc còn thiếu.
6. PR được review, nhập vào `main`, rồi chạy lại được trên bản `main`.

Khi code xong nhưng chưa được ghép/chạy lại trên `main`, cập nhật là **Chờ review**. Báo sớm nếu một điều kiện chưa đạt để nhóm hỗ trợ.
