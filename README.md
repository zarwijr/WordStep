# WordStep

App Android học từ vựng tiếng Anh theo chủ đề của Nhóm 3, bản 1.0.0. Dùng Kotlin, Jetpack Compose, Material 3, Navigation Compose và Room. Mở thư mục này trong Android Studio để đồng bộ Gradle.

- [Hồ sơ kỹ thuật](docs/HO_SO_KY_THUAT.md): cấu trúc mã, route, luồng dữ liệu, cách build và kết quả kiểm thử.
- [Đóng góp mã nguồn](docs/DONG_GOP.md): phần việc của từng thành viên theo lịch sử git.
- [Báo cáo kiểm thử P6](docs/BAO_CAO_KIEM_THU_P6.md).

## Bắt đầu cùng nhóm

[Mở hướng dẫn nhóm theo thứ tự](docs/START_HERE.md): phần việc từng người, quy ước dữ liệu, thao tác GitHub và bàn giao.

[Xem hướng dẫn clone, đồng bộ nhánh, gửi Pull Request và nhận cập nhật](docs/HUONG_DAN_GITHUB.md).

## Kiểm thử danh mục từ vựng

Unit test nằm tại `app/src/test/java/com/nhom3/wordstep/data/content/VocabularyCatalogTest.kt` và được Gradle tự phát hiện; không cần script riêng hoặc cài `kotlinc`.

```bash
# Chạy riêng kiểm thử catalog và buộc chạy lại
./gradlew :app:testDebugUnitTest --tests 'com.nhom3.wordstep.data.content.VocabularyCatalogTest' --rerun-tasks

# Chạy toàn bộ unit test, build debug và lint
./gradlew :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
```

Báo cáo HTML: `app/build/reports/tests/testDebugUnitTest/index.html`.
Kết quả XML: `app/build/test-results/testDebugUnitTest/TEST-com.nhom3.wordstep.data.content.VocabularyCatalogTest.xml`.
Cần môi trường JDK/Android SDK như khi build app; unit test catalog không cần emulator. Đây là một test JUnit giữ các điều kiện kiểm tra của chương trình catalog cũ, không phải bộ 21 test trên bản sao review PR.

## Giao diện chung

[Xem đặc tả UI WordStep v1](docs/THIET_KE_UI_WORDSTEP.md).

Các màn hình dùng `WordStepTheme` để lấy màu từ `MaterialTheme.colorScheme`.
Dùng `Button` cho hành động chính màu xanh lá, `FilledTonalButton` cho hành động phụ màu hồng và `surface` cho thẻ trắng.
Trong quiz, dùng `primaryContainer` cho phản hồi đúng, `errorContainer` cho phản hồi sai và luôn kèm nhãn chữ.

## Tích hợp

[Xem tài liệu bàn giao P1](docs/BAN_GIAO_P1.md).

[Xem quy ước code và dữ liệu dùng chung](docs/QUY_UOC_CODE_DU_LIEU.md).

[Xem checklist review PR và ghép bản cuối](docs/CHECKLIST_GHEP_BAN_CUOI.md).

Tất cả màn hình của P2–P6 đã nối vào điều hướng thật trên `main`. Danh sách route và người phụ trách xem trong [Hồ sơ kỹ thuật](docs/HO_SO_KY_THUAT.md).
