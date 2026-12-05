# Checklist kiểm thử WordStep (P6)

Dùng cho các lần thử: ghép chủ đề đầu (09/12), ghép đủ app (13–17/12) và kiểm thử cuối (21/12). Mỗi lần thử, chép phần **Thông tin lần thử** và bảng kết quả sang tab Updates hoặc comment trong PR.

## Thông tin lần thử

| Mục | Ghi |
| --- | --- |
| Ngày, người thử | |
| Thiết bị / emulator | Ví dụ: Pixel 7 emulator, Samsung A54 |
| Phiên bản Android | |
| Nhánh và commit | Ví dụ: `main` @ `e592dd8` |
| Cách cài | Run từ Android Studio / APK |

Cột **KQ** ghi: ✅ đạt, ❌ lỗi (ghi mã lỗi ở phần cuối), ⏭ chưa thử được (ghi lý do).

## A. Mở app và Trang chủ

| Mã | Bước | Mong đợi | KQ |
| --- | --- | --- | --- |
| A1 | Cài mới, mở app | Vào Trang chủ, không crash, thấy nút “Bắt đầu học” | |
| A2 | Bấm “Bắt đầu học” | Mở danh sách 3 chủ đề | |
| A3 | Bấm thanh dưới: Chủ đề, Ôn tập | Mở đúng màn hình, Quay lại về Trang chủ | |
| A4 | Bấm ⚙ | Mở Cài đặt nhắc học | |

## B. Luồng học (thử lần lượt `food-drinks`, `daily-life`, `school-work`)

| Mã | Bước | Mong đợi | KQ |
| --- | --- | --- | --- |
| B1 | Chọn chủ đề | Tên chủ đề đúng, có đủ 10 từ, mỗi từ có nghĩa tiếng Việt và ví dụ | |
| B2 | Bấm học flashcard | Thẻ đầu là từ của đúng chủ đề, hiện thứ tự thẻ (1/10) | |
| B3 | Lật thẻ, sang thẻ tiếp, về thẻ trước | Mặt trước/sau đúng, thứ tự đổi đúng | |
| B4 | Ở thẻ cuối bấm tiếp | Không crash, không vượt quá 10/10 | |
| B5 | Bắt đầu quiz | Có 5 câu, mỗi câu 4 lựa chọn, có số câu và thanh tiến độ | |
| B6 | Chọn đáp án đúng rồi sai | Phản hồi có cả chữ lẫn màu | |
| B7 | Làm hết 5 câu (thử 3 đúng, 2 sai) | Kết quả 3/5, liệt kê 2 từ sai | |
| B8 | Ở Kết quả bấm Làm lại | Quay lại đúng chủ đề | |
| B9 | Bấm Về trang chủ | Ra Trang chủ; bấm Back không quay lại giữa quiz | |
| B10 | Thoát giữa quiz (nút ×) | Về màn hình trước, không lưu lượt dở | |

## C. Từ yêu thích

| Mã | Bước | Mong đợi | KQ |
| --- | --- | --- | --- |
| C1 | Lưu `food-drinks-apple` ở flashcard | Biểu tượng đổi trạng thái | |
| C2 | Mở Ôn tập → Từ đã lưu | Thấy Apple | |
| C3 | Bỏ lưu rồi mở lại Từ đã lưu | Apple biến mất | |
| C4 | Chưa lưu từ nào | Hiện thẻ trạng thái rỗng, có lối về Trang chủ | |

## D. Tiến độ và lưu sau khi mở lại app

| Mã | Bước | Mong đợi | KQ |
| --- | --- | --- | --- |
| D1 | Làm xong 1 quiz, mở Tiến độ | Có lượt vừa làm với điểm đúng | |
| D2 | Vuốt tắt app, mở lại, mở Tiến độ | Lượt quiz vẫn còn | |
| D3 | Mở lại Từ đã lưu | Từ yêu thích vẫn còn | |
| D4 | Chưa làm quiz nào | Tiến độ hiện trạng thái rỗng | |

## E. Nhắc học (P6)

| Mã | Bước | Mong đợi | KQ |
| --- | --- | --- | --- |
| E1 | Bật nhắc học (Android 13+) | Hiện hộp thoại xin quyền thông báo | |
| E2 | Từ chối quyền | Không crash, công tắc vẫn tắt, có cảnh báo và nút mở cài đặt; luồng học vẫn dùng được | |
| E3 | Cho phép quyền, bấm “Gửi thử thông báo” | Thông báo hiện ngay, chạm vào mở WordStep | |
| E4 | Đặt giờ sau hiện tại 2–3 phút, bấm Home, khóa máy | Thông báo đến đúng giờ (Android 12+: đã bật “nhắc đúng giờ”) | |
| E5 | Đổi giờ sang 2 phút tới | Chỉ nhận thông báo theo giờ mới, giờ cũ không còn | |
| E6 | Tắt nhắc học, chờ qua giờ đã đặt | Không có thông báo | |
| E7 | Tắt app, mở lại Cài đặt nhắc học | Trạng thái bật/tắt và giờ giữ đúng | |
| E8 | Khởi động lại máy khi nhắc đang bật | Vẫn nhận thông báo ở giờ đã đặt | |
| E9 | Kiểm tra lịch đang chờ: `adb shell dumpsys alarm \| findstr wordstep` | Bật: có dòng `com.nhom3.wordstep`. Tắt: không có | |
| E10 | Android 13+, cài mới/chưa cấp quyền, nhắc hằng ngày đang tắt: bấm “Gửi thử thông báo”, cho phép quyền | Thông báo thử hiện ngay; công tắc và giờ giữ nguyên, không tự bật hay hẹn nhắc hằng ngày | |
| E11 | Lặp E10 với cài đặt quyền mới, từ chối quyền | Không crash, không gửi thông báo, cài đặt nhắc giữ nguyên và có cảnh báo | |
| E12 | Sau khi thông báo theo E4 xuất hiện, chưa mở lại Cài đặt nhắc học: kiểm tra lịch chờ bằng adb và thời điểm hẹn | Có lịch kế tiếp vào giờ đã chọn của ngày mai; kiểm tra trước khi ON_RESUME tự hẹn lại | |
| E13 | Khi nhắc đang bật, cập nhật app bằng APK cùng applicationId và chữ ký (không gỡ cài đặt); trước khi mở lại Cài đặt nhắc học, kiểm tra lịch chờ bằng adb | Có lịch kế tiếp đúng giờ đã chọn sau cập nhật; không dựa vào ON_RESUME của màn Cài đặt | |

Lưu ý: không bấm nút Stop ■ trong Android Studio khi thử E4–E8 vì nút này buộc dừng app và xóa lịch nhắc.

## F. Giao diện và trợ năng

| Mã | Bước | Mong đợi | KQ |
| --- | --- | --- | --- |
| F1 | Xoay ngang ở mỗi màn hình (cả hộp thoại chọn giờ) | Cuộn được, không che nút, không mất trạng thái đang học | |
| F2 | Đặt cỡ chữ hệ thống lớn nhất | Chữ không bị cắt, nút vẫn bấm được | |
| F3 | Bật TalkBack, đi qua nút, thẻ, đáp án quiz | Đọc đúng tên nút và phản hồi đúng/sai | |
| F4 | Xem icon app trên launcher | Icon thẻ từ hiện đúng | |

## G. Unit test (21/12)

Chạy `gradlew testDebugUnitTest` trên `main` đã ghép, hoặc chuột phải `app/src/test` → Run Tests.

| Mã | Test | Người phụ trách | KQ |
| --- | --- | --- | --- |
| G1 | Chuyển thẻ ở biên (đang ở thẻ cuối bấm tiếp) | P3 Huyền | |
| G2 | Tính điểm quiz (3 đúng 2 sai → 3/5) | P4 Hải | |
| G3 | Tổng hợp danh sách mã từ sai | P5 Chiến | |
| G4 | Test nhắc học (`reminder/`) | P6 Tuấn Anh | |

## Ghi lỗi

Mỗi lỗi một dòng, gửi người phụ trách phần đó (lỗi điều hướng, nối màn hình gửi Huy).

| Mã lỗi | Bước (mã ở trên) | Thiết bị / Android | Commit | Cách tái hiện | Mong đợi | Thực tế | Ảnh | Gửi ai | Trạng thái |
| --- | --- | --- | --- | --- | --- | --- | --- | --- | --- |
| L01 | | | | 1. … 2. … | | | | | Mới |
