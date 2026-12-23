# Hồ sơ kỹ thuật WordStep (bản 1.0.3)

Tài liệu này mô tả đúng mã nguồn đang có trên `main`. Đây là tài liệu kỹ thuật cho nhóm tra cứu, không phải report của môn.

## 1. Thông tin bản build

| Mục | Giá trị |
| --- | --- |
| `applicationId` | `com.nhom3.wordstep` |
| Phiên bản | `versionName 1.0.3`, `versionCode 4` |
| `minSdk` / `targetSdk` | 24 / 35 |
| Ngôn ngữ, UI | Kotlin, Jetpack Compose, Material 3 |
| Điều hướng | Navigation Compose 2.10.2 |
| Lưu trữ | Room 2.7.1 (KSP) cho chủ đề, từ và lượt quiz; SharedPreferences cho từ yêu thích và cài đặt nhắc học |
| Nhắc học | `AlarmManager` + `BroadcastReceiver`, kênh thông báo `study_reminder` |
| Unit test | JUnit 4.13.2, 73 test trong `app/src/test` |
| Mạng | Không dùng. App chạy hoàn toàn offline |

## 2. Cấu trúc mã nguồn

```
app/src/main/java/com/nhom3/wordstep/
├── MainActivity.kt, WordStepApp.kt      P1: Activity, NavHost và các route
├── navigation/                          P1: LearningViewModel, QuizViewModel, QuizSubmitter, WordFilters (tìm kiếm, lọc)
├── data/content/VocabularyCatalog.kt    P2: danh mục cho các màn hình chủ đề, lấy từ bảng từ vựng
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
| `home` | Trang chủ, có ô tra từ trong mọi chủ đề |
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

## 4. Kiến trúc MVVM và StateFlow

Màn hình Compose chỉ nhận state và gửi sự kiện qua callback. ViewModel giữ state dưới dạng `StateFlow` và gọi `WordStepRepository`; repository đọc ghi Room và SharedPreferences. Không màn hình nào đọc repository trực tiếp.

| ViewModel | Giữ state gì | Màn hình dùng |
| --- | --- | --- |
| `LearningViewModel` | Chủ đề, các từ, mã từ đã lưu, lịch sử quiz, từ khóa tìm kiếm, bộ lọc Từ đã lưu, lỗi đọc dữ liệu | Trang chủ, Chủ đề, Danh sách từ, Flashcard, Quiz, Kết quả, Từ đã lưu, Tiến độ |
| `QuizViewModel` | Trạng thái lưu bài (`Idle`, `Saving`, `Saved`, `Failed`) qua `QuizSubmitter` | Quiz |
| `ReminderViewModel` | Bật/tắt, giờ nhắc, thiếu quyền thông báo, thông báo cho người dùng | Cài đặt nhắc học |

Nhóm dùng `StateFlow` thay cho LiveData vì Room đã trả về `Flow`: dữ liệu đi trong một chuỗi coroutine và Flow (`combine`, `catch`, `stateIn`) mà không phải đổi kiểu. Compose đọc state bằng `collectAsStateWithLifecycle`, dừng thu thập khi màn hình ở nền giống LiveData. Đề mục II.3 của đề bài có nêu StateFlow. Mọi màn hình đọc state theo cùng một cách đó. ViewModel sống qua lần xoay màn hình nên từ khóa tìm kiếm và bộ lọc vẫn giữ nguyên.

Tìm kiếm và lọc nằm trong `LearningViewModel`: từ khóa và chủ đề lọc là `MutableStateFlow`, được `combine` với Flow từ repository. Các hàm thuần ở `navigation/WordFilters.kt` làm phần lọc: `lookUpWords(index, query)` cho ô tra từ ở Trang chủ, `filterByTopic(words, topicId)` cho Từ đã lưu. Tìm kiếm không phân biệt hoa thường, dấu cách thừa và dấu tiếng Việt. Từ bản 1.0.3, `WordSearchIndex` bỏ dấu sẵn một lần khi đọc từ, và phần tìm, lọc chạy trên `Dispatchers.Default` nên gõ vẫn mượt khi có nhiều từ.

Từ bản 1.0.2, app chỉ có một ô tìm kiếm, đặt ở Trang chủ và tìm trong mọi chủ đề. Mỗi kết quả hiện nghĩa tiếng Việt và nút mở chủ đề của từ đó. Từ khớp hoàn toàn đứng trước, rồi đến từ bắt đầu bằng từ khóa; Trang chủ hiện tối đa 10 kết quả. Ô tìm trong từng chủ đề của bản 1.0.1 đã bỏ. Ô nhập tự giữ chữ đang gõ (`rememberSaveable`) và gửi từng thay đổi cho ViewModel; nếu lấy chữ ngược lại từ `StateFlow` thì gõ nhanh sẽ bị đảo chữ.

## 5. Luồng dữ liệu

1. Lần mở đầu, Room nạp 3 chủ đề và 30 từ từ `WordStepSeedData`, là nơi đọc `topics.tsv` và `words.tsv` trong `app/src/main/resources/vocabulary/`. Các lần sau, app so nội dung và chỉ ghi dòng mới hoặc dòng đã đổi.
2. `LearningViewModel` đọc chủ đề, từ và danh sách yêu thích từ `WordStepRepository` dưới dạng `Flow`.
3. Quiz lấy câu hỏi từ `QuizQuestionFactory` (5 từ khác nhau, mỗi câu 4 nghĩa khác nhau).
4. Khi nộp bài, `QuizSubmitter` kiểm tra câu trả lời rồi lưu lượt quiz cùng từng câu trả lời vào Room, sau đó mở `result/{topicId}/{attemptId}`.
5. Tiến độ đọc lại các lượt quiz đã lưu; dữ liệu còn sau khi tắt và mở lại app.
6. Nhắc học lưu bật/tắt và giờ trong SharedPreferences. Mỗi lần chỉ hẹn một báo thức kế tiếp. Sau khi báo thức chạy, khởi động lại máy hoặc cập nhật app, receiver tự hẹn lại.

## 6. Build và kiểm thử

Cần JDK 17 trở lên đúng kiến trúc máy. Trên Mac chip Apple, có thể dùng JDK đi kèm Android Studio:

```bash
export JAVA_HOME="/Applications/Android Studio.app/Contents/jbr/Contents/Home"
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

Trên Windows: `.\gradlew.bat :app:assembleDebug :app:testDebugUnitTest :app:lintDebug`.

APK debug nằm ở `app/build/outputs/apk/debug/app-debug.apk`.

### Kết quả bản 1.0.3 (nhánh `feature/large-vocabulary`, 23/12/2026)

| Kiểm tra | Kết quả |
| --- | --- |
| `assembleDebug` | Đạt |
| Unit test | 73/73 đạt, 0 lỗi |
| Lint | 0 lỗi, chỉ có cảnh báo |
| Chạy trên emulator Android 17 (API 37) | Bản 1.0.0: học chủ đề, làm quiz 5 câu, xem Kết quả, tắt và mở lại app vẫn còn lượt quiz. Bản 1.0.1: lọc ở Từ đã lưu, màn dọc và ngang. Bản 1.0.2: tra từ ở Trang chủ (gõ nhanh, xoay màn hình, mở chủ đề từ kết quả, không có kết quả), rồi chạy lại flashcard, quiz, kết quả, tiến độ, Từ đã lưu và nhắc học. Bản 1.0.3: nâng cấp từ 1.0.2 vẫn còn từ đã lưu và lịch sử quiz, làm quiz mới, cuộn, lọc và bỏ từ ở Từ đã lưu, tra từ với 20.000 từ thử nghiệm. Checklist thủ công 39 ca chưa chạy lại trên 1.0.3 |

| Nhóm unit test | Số test |
| --- | --- |
| `ui.flashcard.FlashcardNavigationTest` (P3) | 4 |
| `ui.quiz.QuizScreenTest`, `ui.quiz.QuizQuestionFactoryTest` (P4) | 12 |
| `data.QuizSubmissionValidationTest`, `data.RoomWordStepRepositoryTest` (P5) | 9 |
| `data.WordStepSeedDataTest` (đọc bảng từ và chủ đề) | 3 |
| `reminder.*Test` (P6) | 24 |
| `navigation.NavigationGlueTest` (P1) | 6 |
| `navigation.WordFiltersTest` (tìm kiếm, lọc) | 9 |
| `navigation.LearningViewModelTest` (lỗi Room, thử lại, tìm kiếm, bộ lọc, nộp bài không hợp lệ) | 5 |
| `data.content.VocabularyCatalogTest` (P2) | 1 |

Kết quả kiểm thử thủ công chi tiết: [Báo cáo kiểm thử P6](BAO_CAO_KIEM_THU_P6.md).

## 7. Xử lý lỗi (Error handling)

App chạy offline, không gọi mạng, nên không có lỗi mạng hay hết thời gian chờ. Các lỗi có thể gặp đến từ bộ nhớ máy (Room, SharedPreferences), dữ liệu không hợp lệ, quyền thông báo và lịch báo thức.

| Tình huống | Cách xử lý | File liên quan |
| --- | --- | --- |
| Đọc Room lỗi (database hỏng, đĩa đầy, bị khóa) | `.catch` trong `LearningViewModel` chuyển state sang lỗi. Màn hình hiện thẻ "Có lỗi khi tải dữ liệu" và nút **Thử lại**, bấm thì đăng ký đọc Room lại. Trang chủ vẫn mở được | `navigation/LearningViewModel.kt`, `WordStepApp.kt` (`LearningGate`, `ErrorPage`) |
| Lần mở đầu, Room chưa nạp xong dữ liệu mẫu | Hiện "Đang tải dữ liệu…" đến khi có từ | `LearningViewModel.kt`, `WordStepApp.kt` (`LoadingPage`) |
| Lưu bài quiz thất bại | `QuizSubmitter` chuyển sang `Failed`. Màn quiz giữ nguyên bài làm, hiện "Chưa lưu được kết quả" và nút **Thử nộp lại** | `navigation/QuizSubmitter.kt`, `WordStepApp.kt` |
| Bài nộp không hợp lệ (không đủ 5 câu, trùng từ, từ của chủ đề khác) | Repository kiểm tra trước khi ghi và trả `Result.failure`, không lưu gì vào Room. Màn quiz ra `Failed` như trên | `data/model/WordStepModels.kt` (`validateAndSummarizeQuizSubmission`), `data/repository/WordStepRepository.kt` |
| Bấm Nộp bài hai lần | Chỉ lưu một lần; nút bị bỏ qua khi đang lưu hoặc đã lưu | `QuizSubmitter.kt` |
| Chủ đề thiếu từ hoặc dữ liệu quiz sai | Không tạo quiz; màn quiz hiện "Chưa thể bắt đầu quiz" kèm lý do | `navigation/QuizBuilder.kt`, `ui/quiz/QuizScreen.kt` |
| Đọc kết quả quiz lỗi hoặc không còn lượt quiz | Lỗi đọc: thẻ lỗi kèm nút **Thử lại**. Không còn lượt quiz: "Không tìm thấy kết quả" kèm nút Học lại | `LearningViewModel.loadResult`, `WordStepApp.kt` |
| Mở chủ đề không tồn tại | Danh sách từ hiện "Không tìm thấy chủ đề" | `ui/topics/WordListScreen.kt` |
| Tìm kiếm không có kết quả | Thẻ "Không tìm thấy từ phù hợp" ở Trang chủ | `WordStepApp.kt` (`WordSearchResults`) |
| Lọc Từ đã lưu theo chủ đề chưa có từ nào | Thẻ "Chưa có từ đã lưu trong chủ đề này" | `ui/saved/SavedWordsScreen.kt` |
| Từ chối quyền thông báo | Công tắc giữ tắt, hiện cảnh báo và nút mở cài đặt thông báo | `reminder/ReminderViewModel.kt`, `ui/reminder/ReminderSettingsScreen.kt` |
| Giờ nhắc không hợp lệ, hẹn báo thức lỗi | Hiện thông báo lỗi, không crash; người dùng tắt bật lại để hẹn lại | `ReminderViewModel.kt` |
| Không có quyền báo thức chính xác (Android 12+) | Dùng báo thức không chính xác, có thể lệch vài phút | `reminder/ReminderScheduler.kt` |

Unit test cho các tình huống này: `LearningViewModelTest` (lỗi Room và Thử lại, lỗi đọc kết quả, bài nộp không hợp lệ không được lưu), `NavigationGlueTest` (nộp hai lần, lưu lỗi rồi thử lại), `QuizSubmissionValidationTest`, `ReminderViewModelTest`.

## 8. Lỗi đã biết và giới hạn

- Các lỗi L01–L06 trong báo cáo kiểm thử P6 đã sửa. L04 phần 2 (ba thẻ Tiến độ khác chiều cao) sửa ngày 20/12.
- TalkBack có thể đọc kèm ký tự trang trí trên nút (`‹`, `×`, `⚙`, `♡`, `←`, `→`). Không chặn sử dụng.
- Chuỗi giao diện viết thẳng trong code, chưa tách `strings.xml`; app chưa có giao diện tối.
- Nhắc học dùng `AlarmManager` thay vì `WorkManager` để báo đúng giờ đã chọn; Android 12+ cần quyền "Báo thức và lời nhắc" để báo chính xác, nếu không có quyền vẫn báo nhưng có thể lệch vài phút.
