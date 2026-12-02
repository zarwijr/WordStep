# WordStep

Khung Android cho P1, dùng Jetpack Compose, Material 3 và Navigation Compose. Mở thư mục này trong Android Studio để đồng bộ Gradle. Cấu hình dựa trên Lab 9 của môn.

## Bắt đầu cùng nhóm

[Mở hướng dẫn nhóm theo thứ tự](docs/START_HERE.md): phần việc từng người, quy ước dữ liệu, thao tác GitHub và bàn giao.

[Xem hướng dẫn clone, đồng bộ nhánh, gửi Pull Request và nhận cập nhật](docs/HUONG_DAN_GITHUB.md).

## Giao diện chung

[Xem đặc tả UI WordStep v1](docs/THIET_KE_UI_WORDSTEP.md).

Các màn hình dùng `WordStepTheme` để lấy màu từ `MaterialTheme.colorScheme`.
Dùng `Button` cho hành động chính màu xanh lá, `FilledTonalButton` cho hành động phụ màu hồng và `surface` cho thẻ trắng.
Trong quiz, dùng `primaryContainer` cho phản hồi đúng, `errorContainer` cho phản hồi sai và luôn kèm nhãn chữ.

## Tích hợp

[Xem tài liệu bàn giao P1](docs/BAN_GIAO_P1.md).

[Xem quy ước code và dữ liệu dùng chung](docs/QUY_UOC_CODE_DU_LIEU.md).

[Xem checklist review PR và ghép bản cuối](docs/CHECKLIST_GHEP_BAN_CUOI.md).

- P2 thay màn hình chủ đề và danh sách từ. Mã chủ đề tạm là `daily-life`, `school-work` và `food-drinks`.
- P3 thay màn hình `flashcards/{topicId}`.
- P4 thay màn hình `quiz/{topicId}` và `result/{topicId}`. Chốt cách truyền mã lượt quiz với P5 trước khi tích hợp kết quả thật.
- P5 phụ trách nguồn dữ liệu chung, các màn hình từ đã lưu và tiến độ. Chốt mô hình dữ liệu với P2–P4.
- P6 thay màn hình cài đặt nhắc học và phối hợp kiểm thử.

Các nút trong luồng học hiện dùng để minh họa điều hướng giữa các màn hình khung.
