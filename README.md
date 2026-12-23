# WordStep

WordStep is an offline Android app that helps Vietnamese learners study English vocabulary one topic at a time. It is the group project of Nhóm 3 (IT133IU Mobile Application). Version 1.0.3.

## Features

- **Topics and word lists:** three topics (Food & Drinks, Daily Life, School & Work) with 10 words each, a Vietnamese meaning and an example sentence.
- **Word lookup:** the search box on Home looks through every topic in English or Vietnamese, ignoring case, extra spaces and Vietnamese diacritics. Each result shows the Vietnamese meaning and a button that opens its topic.
- **Flashcards:** flip a card to see the meaning and example, move forward and back, save a word as a favourite.
- **Quiz:** 5 questions per topic, 4 choices each, feedback in text and colour, score and words to review on the result screen.
- **Saved words:** all favourites, with filter chips to show one topic at a time.
- **Progress:** quiz history and best score, kept after the app is closed.
- **Study reminder:** a daily local notification at a chosen time; survives reboot and app updates.

## Architecture

MVVM with a single source of truth in Room:

```
Compose screens  ──events──▶  ViewModel  ──calls──▶  WordStepRepository  ──▶  Room DAO / SharedPreferences
       ▲                          │
       └──── StateFlow ◀──────────┘  (collectAsStateWithLifecycle)
```

| ViewModel | State it holds | Used by |
| --- | --- | --- |
| `LearningViewModel` | topics, words, saved word ids, quiz history, search query, saved words filter, load error | Home, Topics, Word list, Flashcard, Quiz, Result, Saved words, Progress |
| `QuizViewModel` | quiz save state (`Idle`, `Saving`, `Saved`, `Failed`) | Quiz |
| `ReminderViewModel` | reminder on/off, time, permission and message | Reminder settings |

State is exposed as `StateFlow`, not LiveData. Room already returns `Flow`, so data stays in one coroutine pipeline (`combine`, `catch`, `stateIn`), and Compose reads it with `collectAsStateWithLifecycle`, which pauses collection in the background as LiveData would. Filtering is done in `LearningViewModel` with pure functions (`lookUpWords`, `filterByTopic`) that are unit-tested. Room read errors become an error state with a "Thử lại" (retry) button instead of a crash; see [Error handling](docs/HO_SO_KY_THUAT.md#7-xử-lý-lỗi-error-handling).

**Stack:** Kotlin, Jetpack Compose, Material 3, Navigation Compose, Room (KSP), coroutines and Flow, `AlarmManager` for reminders, JUnit 4. `minSdk 24`, `targetSdk 35`. No network access.

## Package structure

```
com.nhom3.wordstep
├── MainActivity, WordStepApp     Activity, NavHost and routes
├── navigation/                   LearningViewModel, QuizViewModel, QuizSubmitter, WordFilters
├── data/model/                   shared models (Topic, Word, QuizQuestion, …)
├── data/local/                   Room entities, DAO, database, seed data
├── data/repository/              WordStepRepository (Room + favourites store)
├── data/content/                 vocabulary catalogue
├── reminder/                     reminder scheduling, notifications, ReminderViewModel
└── ui/                           topics, flashcard, quiz, saved, progress, reminder, theme
```

## Build and test

Requirements: Android Studio with Android SDK 35 and JDK 17 or newer for your CPU (on Apple silicon the JDK bundled with Android Studio works).

```bash
./gradlew :app:assembleDebug :app:testDebugUnitTest :app:lintDebug
```

On Windows use `.\gradlew.bat` instead of `./gradlew`. The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`; the unit test report to `app/build/reports/tests/testDebugUnitTest/index.html`. Unit tests run on the JVM and need no emulator.

More detail (routes, data flow, test counts, known limits) is in the [technical notes](docs/HO_SO_KY_THUAT.md), in Vietnamese.

---

## Tiếng Việt

App Android học từ vựng tiếng Anh theo chủ đề của Nhóm 3, bản 1.0.3. Dùng Kotlin, Jetpack Compose, Material 3, Navigation Compose và Room. Mở thư mục này trong Android Studio để đồng bộ Gradle.

- [Hồ sơ kỹ thuật](docs/HO_SO_KY_THUAT.md): cấu trúc mã, route, luồng dữ liệu, cách build và kết quả kiểm thử.
- [Đóng góp mã nguồn](docs/DONG_GOP.md): phần việc của từng thành viên theo lịch sử git.
- [Báo cáo kiểm thử P6](docs/BAO_CAO_KIEM_THU_P6.md).

## Bắt đầu cùng nhóm

[Mở hướng dẫn nhóm theo thứ tự](docs/START_HERE.md): phần việc từng người, quy ước dữ liệu, thao tác GitHub và bàn giao.

[Xem hướng dẫn clone, đồng bộ nhánh, gửi Pull Request và nhận cập nhật](docs/HUONG_DAN_GITHUB.md).

## Thêm từ hoặc chủ đề

Từ vựng nằm trong hai bảng ở `app/src/main/resources/vocabulary/`. Các cột cách nhau bằng phím Tab, dòng đầu là tên cột.

- `words.tsv`: mỗi từ một dòng. `id` là mã chủ đề, dấu gạch nối rồi đến từ tiếng Anh viết thường, ví dụ `food-drinks-apple`. Không đổi `id` của từ đã phát hành.
- `topics.tsv`: mỗi chủ đề một dòng. Chủ đề cần ít nhất 5 từ để làm quiz.

Thêm xong, chạy unit test: test báo nếu dòng thiếu cột, trùng mã hoặc sai chủ đề. Máy đã cài app nhận từ mới và nghĩa đã sửa khi mở bản cập nhật.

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
