# Hồ sơ kỹ thuật WordStep (bản 1.0.0)

Tài liệu này mô tả đúng mã nguồn đang có trên `main`. Đây là tài liệu kỹ thuật cho nhóm tra cứu, không phải report của môn.

## 1. Thông tin bản build

| Mục | Giá trị |
| --- | --- |
| `applicationId` | `com.nhom3.wordstep` |
| Phiên bản | `versionName 1.0.0`, `versionCode 1` |
| `minSdk` / `targetSdk` | 24 / 35 |
| Ngôn ngữ, UI | Kotlin, Jetpack Compose, Material 3 |
| Điều hướng | Navigation Compose 2.10.2 |
| Lưu trữ | Room 2.7.1 (KSP) cho chủ đề, từ và lượt quiz; SharedPreferences cho từ yêu thích và cài đặt nhắc học |
| Nhắc học | `AlarmManager` + `BroadcastReceiver`, kênh thông báo `study_reminder` |
| Unit test | JUnit 4.13.2, 55 test trong `app/src/test` |

## 2. Cấu trúc mã nguồn

```
app/src/main/java/com/nhom3/wordstep/
├── MainActivity.kt, WordStepApp.kt      P1: Activity, NavHost và các route
├── navigation/                          P1: LearningViewModel, QuizViewModel, nối quiz với repository
├── data/content/VocabularyCatalog.kt    P2: danh mục 3 chủ đề × 10 từ
├── data/model/WordStepModels.kt         P5: model dùng chung (Topic, Word, QuizQuestion, …)
├── data/local/                          P5: Room entity, DAO, database, dữ liệu nạp sẵn
├── data/repository/WordStepRepository.kt P5: repository + kho từ yêu thích
├── ui/topics/                           P2: Chủ đề, Danh sách từ
├── ui/flashcard/                        P3: Flashcard
├── ui/quiz/                             P4: Quiz, Kết quả, QuizQuestionFactory
├── ui/saved/, ui/progress/              P5: Từ đã lưu, Tiến độ
├── ui/reminder/, reminder/              P6: Cài đặt nhắc học, lên lịch, thông báo, ViewModel
└── ui/theme/, ui/WordStepComponents.kt  P1: theme hồng/xanh lá và thành phần dùng chung
```

## 3. Route

| Route | Màn hình |
| --- | --- |
| `home` | Trang chủ |
| `topics` | Khám phá chủ đề |
| `words/{topicId}` | Danh sách 10 từ của chủ đề |
| `flashcards/{topicId}` | Flashcard |
| `quiz/{topicId}` | Quiz 5 câu, 4 lựa chọn |
| `result/{topicId}/{attemptId}` | Kết quả của lượt quiz đã lưu |
| `practice` | Ôn tập (mở Từ đã lưu, Tiến độ) |
| `saved` | Từ đã lưu |
| `progress` | Tiến độ |
| `settings` | Cài đặt nhắc học |

`topicId` dùng một trong ba giá trị `food-drinks`, `daily-life`, `school-work`.

## 4. Luồng dữ liệu

1. Lần mở đầu, Room nạp 3 chủ đề và 30 từ từ `WordStepSeedData`.
2. `LearningViewModel` đọc chủ đề, từ và danh sách yêu thích từ `WordStepRepository` dưới dạng `Flow`.
3. Quiz lấy câu hỏi từ `QuizQuestionFactory` (5 từ khác nhau, mỗi câu 4 nghĩa khác nhau).
4. Khi nộp bài, `QuizSubmitter` kiểm tra câu trả lời rồi lưu lượt quiz cùng từng câu trả lời vào Room, sau đó mở `result/{topicId}/{attemptId}`.
5. Tiến độ đọc lại các lượt quiz đã lưu; dữ liệu còn sau khi tắt và mở lại app.
6. Nhắc học lưu bật/tắt và giờ trong SharedPreferences. Mỗi lần chỉ hẹn một báo thức kế tiếp. Sau khi báo thức chạy, khởi động lại máy hoặc cập nhật app, receiver tự hẹn lại.

## 5. Build và kiểm thử

Cần JDK 17 trở lên đúng kiến trúc máy. Trên Mac chip Apple, có thể dùng JDK đi kèm Android Studio:

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Trên Windows: `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`.

APK debug nằm ở `app/build/outputs/apk/debug/app-debug.apk`.

### Kết quả ngày 20/12/2026 trên `main`

| Kiểm tra | Kết quả |
| --- | --- |
| `assembleDebug` | Đạt |
| Unit test | 55/55 đạt, 0 lỗi |
| Lint | 0 lỗi, chỉ có cảnh báo |
| Chạy trên emulator Android 17 (API 37) | Mở app, học chủ đề Đời sống hằng ngày, làm quiz 5 câu, xem Kết quả, tắt app và mở lại Tiến độ vẫn còn lượt quiz |

| Nhóm unit test | Số test |
| --- | --- |
| `ui.flashcard.FlashcardNavigationTest` (P3) | 4 |
| `ui.quiz.QuizScreenTest`, `ui.quiz.QuizQuestionFactoryTest` (P4) | 12 |
| `data.QuizSubmissionValidationTest`, `data.RoomWordStepRepositoryTest` (P5) | 8 |
| `reminder.*Test` (P6) | 24 |
| `navigation.NavigationGlueTest` (P1) | 6 |
| `data.content.VocabularyCatalogTest` (P2) | 1 |

Kết quả kiểm thử thủ công chi tiết: [Báo cáo kiểm thử P6](BAO_CAO_KIEM_THU_P6.md).

## 6. Lỗi đã biết và giới hạn

- Các lỗi L01–L06 trong báo cáo kiểm thử P6 đã sửa. L04 phần 2 (ba thẻ Tiến độ khác chiều cao) sửa ngày 20/12.
- TalkBack có thể đọc kèm ký tự trang trí trên nút (`‹`, `×`, `⚙`, `♡`, `←`, `→`). Không chặn sử dụng.
- Chuỗi giao diện viết thẳng trong code, chưa tách `strings.xml`; app chưa có giao diện tối.
- Nhắc học dùng `AlarmManager` thay vì `WorkManager` để báo đúng giờ đã chọn; Android 12+ cần quyền "Báo thức và lời nhắc" để báo chính xác, nếu không có quyền vẫn báo nhưng có thể lệch vài phút.
