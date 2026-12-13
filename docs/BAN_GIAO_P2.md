# Bàn giao P2 — Chủ đề và danh sách từ

Branch: `ChuongDN/topics`.

## Phạm vi và trạng thái

- Đủ ba chủ đề, mỗi chủ đề 10 từ, tổng cộng 30 từ; bảng nội dung bên dưới lấy từ catalog.
- Hai màn hình độc lập nhận dữ liệu và callback. Không tạo NavController, không truy cập database, không có dữ liệu mẫu riêng trong UI.
- Theo phạm vi đã thống nhất, **chưa nối vào app chính**. `WordStepApp.kt`, theme, components và model P5 không thay đổi. Dependency bổ sung gồm `debugImplementation` cho Compose Preview và `testImplementation` JUnit 4.13.2; không thêm dependency cho release. App đang mở vẫn hiển thị màn hình mẫu của P1 cho đến khi P1 tích hợp.
- `TopicContent`/`WordContent` là cấu trúc seed thuộc P2, không phải model dùng chung hay Room entity. Khi P5 chốt model, P1/P5/P2 thống nhất adapter hoặc chuyển chữ ký màn hình sang model chung; không tạo thêm một bộ từ riêng cho flashcard/quiz.

## File bàn giao

- `app/src/main/java/com/nhom3/wordstep/data/content/VocabularyCatalog.kt`
- `app/src/main/java/com/nhom3/wordstep/ui/topics/TopicsScreen.kt`
- `app/src/main/java/com/nhom3/wordstep/ui/topics/WordListScreen.kt`
- `app/src/test/java/com/nhom3/wordstep/data/content/VocabularyCatalogTest.kt`
- `scripts/check-topics.sh` (wrapper tùy chọn, không phải điều kiện để chạy test)

## Xem Compose Preview trong Android Studio

Mở `app/src/debug/java/com/nhom3/wordstep/ui/topics/TopicsPreviews.kt`, chọn build variant **debug**, Sync Gradle rồi chọn **Split** hoặc **Design** và **Build & Refresh** nếu IDE yêu cầu.

- Nhóm **01 · Chủ đề**: màn hình chủ đề ở kích thước thường, màn hình hẹp và chữ lớn.
- Nhóm **02 · Danh sách từ**: cả ba chủ đề, thêm bản chữ lớn và màn hình ngang cho chủ đề đồ ăn.
- Nhóm **03 · Trạng thái rỗng**: không có chủ đề, chủ đề chưa có từ và không tìm thấy chủ đề.
- Nhóm **04 · Tương tác** / `TopicsFlowPreview`: bật **Interactive mode** để chọn chủ đề, cuộn danh sách và quay lại. Nút Bắt đầu học mở hộp thoại hiển thị `topicId` callback; đây không phải màn hình flashcard thật.

Preview dùng trực tiếp dữ liệu `VocabularyCatalog`, theme và hai màn hình P2; không sao chép dữ liệu. Toàn bộ entry point preview nằm trong `src/debug`; `ui-tooling-preview` và `ui-tooling` chỉ được thêm bằng `debugImplementation` trong `app/build.gradle.kts`.

Ở lần làm preview trước, build debug, compile Kotlin release và lint đã thành công bằng lệnh dưới. Lần kiểm tra hiện tại bị chặn bởi các model quiz còn thiếu (xem mục Kiểm thử đã thực hiện); không dùng kết quả cũ để khẳng định bản hiện tại build được.

```bash
./gradlew :app:assembleDebug :app:compileReleaseKotlin :app:lintDebug
```

Chưa xác minh render hoặc thao tác trực tiếp trong cửa sổ Preview của Android Studio; build thành công không thay thế việc kiểm tra hình ảnh/tương tác.

## P1 — chữ ký màn hình và điểm tích hợp

```kotlin
@Composable
fun TopicsScreen(
    topics: List<TopicContent>,
    onTopicSelected: (topicId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
)

@Composable
fun WordListScreen(
    topic: TopicContent?,
    words: List<WordContent>,
    onStartLearning: (topicId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
)
```

Các màn hình tự có header và LazyColumn. Đặt trực tiếp trong phần nội dung Scaffold/NavHost đã xử lý insets; **không bọc trong `ContentPage` cuộn dọc** để tránh lồng hai vùng cuộn dọc không giới hạn chiều cao. Host cung cấp `WordStepTheme` như app hiện tại.

Ví dụ cho P1 thay nội dung route hiện có (không áp dụng tự động trong branch P2):

```kotlin
import android.net.Uri
import com.nhom3.wordstep.data.content.VocabularyCatalog
import com.nhom3.wordstep.ui.topics.TopicsScreen
import com.nhom3.wordstep.ui.topics.WordListScreen

composable("topics") {
    TopicsScreen(
        topics = VocabularyCatalog.topics,
        onTopicSelected = { topicId -> nav.navigate("words/${Uri.encode(topicId)}") },
        onBack = { nav.popBackStack() },
    )
}
// Trong route words/{topicId} mà P1 đã khai báo String navArgument:
// val topicId = backStackEntry.arguments?.getString("topicId").orEmpty()
// Thay block topicScreen("words") hiện tại, không đăng ký route words lần thứ hai.
WordListScreen(
    topic = VocabularyCatalog.topics.firstOrNull { it.id == topicId },
    words = VocabularyCatalog.wordsForTopic(topicId),
    onStartLearning = { selectedId -> nav.navigate("flashcards/${Uri.encode(selectedId)}") },
    onBack = { nav.popBackStack() },
)
```

- Callback chọn thẻ luôn trả ID của thẻ, không dùng nhãn tiếng Việt làm khóa.
- `WordListScreen` lọc theo `topic.id` ngay cả khi caller truyền toàn bộ catalog; đổi chủ đề sẽ đặt lại trạng thái cuộn.
- Chủ đề không tồn tại (`topic = null`): hiện thông báo và nút quay lại, không có hành động học.
- Chủ đề không có từ: hiện trạng thái rỗng, vô hiệu hóa nút bắt đầu.
- Chưa có trạng thái tải/lỗi repository vì P2 chỉ nhận danh sách đã sẵn sàng; P1/P5 xử lý state trước khi truyền vào.

## P5/P3/P4 — dùng chung dữ liệu

`VocabularyCatalog.topics`, `VocabularyCatalog.words` và `wordsForTopic(topicId)` là nguồn nội dung bàn giao. ID không thay đổi sau khi seed Room.

| Nội dung P2 | Model chung dự kiến của P5 |
| --- | --- |
| `TopicContent.id/titleVi/titleEn/icon` | `Topic.id/titleVi/titleEn/icon` |
| `WordContent.id` | `Word.id` (wordId khi liên kết yêu thích/quiz) |
| `WordContent.topicId/english/vietnamese/exampleSentence/icon` | Các trường cùng tên của `Word` |

P5 nạp ba chủ đề trước rồi seed từ theo ID, không sinh ID mới và không sao chép từ vào bảng yêu thích. Repository trả đúng từ theo `topicId`; P1 chuyển cùng chủ đề sang P3 flashcard/P4 quiz. Room/repository và tính năng lưu yêu thích không thuộc thay đổi P2 này.

Bước ghép đầu tiên: nạp `food-drinks`, đọc lại đúng 10 từ, đối chiếu `food-drinks-apple`, sau đó nạp đủ hai chủ đề còn lại. Khi nối UI với repository, không tiếp tục đọc catalog trực tiếp ở route ngoài mục đích seed/demo.

## Kiểm thử đã thực hiện

Chạy từ thư mục gốc project bằng Gradle; không cần script riêng hoặc cài `kotlinc`:

```bash
# Chạy riêng catalog và buộc chạy lại
./gradlew :app:testDebugUnitTest --tests 'com.nhom3.wordstep.data.content.VocabularyCatalogTest' --rerun-tasks

# Chạy toàn bộ unit test, build debug và lint
./gradlew :app:testDebugUnitTest :app:assembleDebug :app:lintDebug
```

- Test hiện là lớp JUnit có `@Test` trong source set mặc định `src/test`, được Gradle/Android Studio tự phát hiện. Một test JUnit giữ nguyên toàn bộ điều kiện kiểm tra của chương trình catalog cũ: 3 chủ đề, 30 ID duy nhất, định dạng ID, trường không rỗng, ví dụ, bộ Food & Drinks đã chốt, 20 ID còn lại, lọc chủ đề và ID không hợp lệ. Không đổi assertion hoặc catalog để làm test qua.
- Đây **không phải** bộ 21 test trên bản sao review PR; không dùng kết quả 21/21 đó làm kết quả của Gradle hiện tại.
- Báo cáo HTML: `app/build/reports/tests/testDebugUnitTest/index.html`; XML: `app/build/test-results/testDebugUnitTest/TEST-com.nhom3.wordstep.data.content.VocabularyCatalogTest.xml`. Chỉ nhận test đã chạy khi task thành công và báo cáo có testcase tương ứng.
- `scripts/check-topics.sh` tại local chỉ chuyển tiếp tới cùng lệnh Gradle; hướng dẫn chính không phụ thuộc script có trong PR hay không.
- Lần chạy Gradle sau khi chuyển test bị chặn ở `:app:compileDebugKotlin`: `ui/quiz/QuizScreen.kt` và `QuizResultScreen.kt` thiếu `QuizQuestion`, `QuizSubmission`, `QuizSubmittedAnswer`. **JUnit chưa chạy trong working tree này**. Không sửa file P4 hoặc thêm model giả để vượt compile; build/lint mới chưa được xác minh thành công.
- Xác minh chẩn đoán riêng: sao chép project sang scratch, chỉ loại nguồn `ui/quiz` đang thiếu model, giữ nguyên catalog/test/build config mới. Gradle tự phát hiện test cả khi không truyền `--tests`; XML báo **1 test, 0 skipped, 0 failures, 0 errors**. Kết quả này chỉ xác minh cơ chế chạy JUnit và các điều kiện catalog, **không phải** kết quả build/test toàn PR gốc hoặc bộ 21 test review. Đã so sánh thân test mới với chương trình cũ ở `HEAD`: các điều kiện kiểm tra giữ nguyên.
- Kết quả lịch sử của chương trình Kotlin chạy tay: catalog PASS, JSON/CSV khớp 20 bản ghi và bảng bàn giao khớp 30 từ; không thay thế kết quả unit test Gradle mới.
- Kết quả lịch sử trước khi có blocker quiz: build thành công, lint 0 lỗi/4 cảnh báo cấu hình. APK cũ có thể còn ở `app/build/outputs/apk/debug/app-debug.apk` nhưng **không phải bản đã xác minh chứa nội dung mới**. Hai màn hình P2 vẫn chưa được route chính gọi.
- Chưa kiểm tra thao tác, TalkBack, xoay ngang hoặc chữ lớn trên thiết bị: `adb devices -l` không có thiết bị/emulator kết nối. Chưa có screenshot UI thực tế hay test tự động Compose; không coi kiểm thử catalog là kiểm thử UI.

### Checklist P1 sau khi tích hợp

- [ ] Mở Chủ đề, chọn lần lượt cả ba thẻ; mỗi danh sách đúng 10 từ và tiêu đề tương ứng.
- [ ] Quay lại, đổi chủ đề, quay về chủ đề cũ: không lẫn từ, cuộn về đầu khi đổi chủ đề.
- [ ] Nhấn Bắt đầu học ở từng chủ đề, xác nhận P3 nhận đúng `topicId` và cùng 10 từ.
- [ ] Thử danh sách chủ đề rỗng, danh sách từ rỗng và ID không tồn tại.
- [ ] Thử màn hình hẹp/ngang, chữ lớn và TalkBack; nội dung cuộn được, nút quay lại/bắt đầu thao tác được.
- [ ] Chụp ảnh hai màn hình để bổ sung PR; nhóm rà nghĩa và ví dụ ở bảng dưới.

## Dữ liệu hai chủ đề còn lại để P5 nạp Room

- `docs/content/remaining-20-words.json`: mảng 20 bản ghi UTF-8.
- `docs/content/remaining-20-words.csv`: cùng 20 bản ghi, header rõ ràng; đọc bằng CSV parser để giữ dấu phẩy trong nghĩa và ví dụ.
- Mỗi bản ghi có `wordId`, `topicId`, `english`, `vietnamese`, `exampleSentence`, `icon`. Ánh xạ `wordId` của file sang `Word.id`/khóa chính Room; không tạo mã mới bằng tên hiển thị.
- Đúng 10 bản ghi `daily-life` và 10 bản ghi `school-work`; không chứa Food & Drinks để tránh nạp trùng bộ đã chốt ở PR #15. P5 dùng DAO/repository của nhóm để nạp; JSON/CSV không tự ghi database.
- Catalog Food & Drinks đã đồng bộ theo đúng 10 từ, nghĩa và câu tiếng Anh trong tin nhắn người dùng, gồm `food-drinks-juice`, không có banana. Chưa đối chiếu trực tiếp nội dung PR #15. Không đổi mã hay thực hiện migration trên dữ liệu Room đã có; nếu từng nạp catalog banana cũ, báo P5 xử lý riêng.
- Model chung hiện có chỉ yêu cầu `exampleSentence` tiếng Anh; bản dịch tiếng Việt của câu Food & Drinks được giữ bên dưới để nhóm rà, không tự thêm trường vào model P5.
- Kiểm thử bổ sung khóa bộ ID/câu ví dụ Food & Drinks đã chốt, giữ câu có `eggs` nguyên văn, và khóa 20 ID bàn giao. Lệnh build/kiểm thử dùng các lệnh ở trên; file JSON/CSV được đối chiếu từng trường với catalog.

## Nội dung 30 từ để nhóm rà

Bộ Food & Drinks theo tin nhắn đã chốt. Hai chủ đề còn lại là nội dung P2 bàn giao. Khi góp ý nghĩa/ví dụ, giữ nguyên ID.

| topicId | wordId | Tiếng Anh | Nghĩa tiếng Việt | Câu ví dụ |
| --- | --- | --- | --- | --- |
| food-drinks | food-drinks-apple | apple | Quả táo | This apple is very sweet. |
| food-drinks | food-drinks-bread | bread | Bánh mì | Can I have some bread, please? |
| food-drinks | food-drinks-rice | rice | Cơm / Gạo | We usually eat rice for dinner. |
| food-drinks | food-drinks-chicken | chicken | Thịt gà | My mother is cooking chicken. |
| food-drinks | food-drinks-egg | egg | Trứng | There are three eggs in the fridge. |
| food-drinks | food-drinks-water | water | Nước | I'm thirsty. I need some water. |
| food-drinks | food-drinks-milk | milk | Sữa | The baby is drinking milk. |
| food-drinks | food-drinks-juice | juice | Nước ép | Do you want some orange juice? |
| food-drinks | food-drinks-coffee | coffee | Cà phê | She doesn't like coffee. |
| food-drinks | food-drinks-tea | tea | Trà | My grandfather drinks tea every morning. |
| daily-life | daily-life-home | home | nhà | I go home after school. |
| daily-life | daily-life-morning | morning | buổi sáng | I study in the morning. |
| daily-life | daily-life-clock | clock | đồng hồ | There is a clock on the wall. |
| daily-life | daily-life-family | family | gia đình | My family eats dinner together. |
| daily-life | daily-life-door | door | cửa ra vào | Please close the door. |
| daily-life | daily-life-bed | bed | giường | My bed is next to the window. |
| daily-life | daily-life-shirt | shirt | áo sơ mi | I wear a blue shirt today. |
| daily-life | daily-life-bus | bus | xe buýt | I take the bus to school. |
| daily-life | daily-life-park | park | công viên | We walk in the park every evening. |
| daily-life | daily-life-sleep | sleep | ngủ | I sleep for eight hours every night. |
| school-work | school-work-notebook | notebook | vở ghi | I write new words in my notebook. |
| school-work | school-work-pencil | pencil | bút chì | This is my pencil. |
| school-work | school-work-desk | desk | bàn học, bàn làm việc | My bag is on the desk. |
| school-work | school-work-book | book | quyển sách | I read a book after class. |
| school-work | school-work-teacher | teacher | giáo viên | Our teacher helps us learn English. |
| school-work | school-work-student | student | học sinh, sinh viên | She is a student at this school. |
| school-work | school-work-lesson | lesson | bài học | The English lesson starts at nine. |
| school-work | school-work-computer | computer | máy tính | I use a computer at work. |
| school-work | school-work-office | office | văn phòng | My father works in an office. |
| school-work | school-work-meeting | meeting | cuộc họp | We have a meeting on Monday. |

### Bản dịch câu Food & Drinks do nhóm cung cấp

| wordId | Bản dịch câu ví dụ |
| --- | --- |
| food-drinks-apple | Quả táo này rất ngọt. |
| food-drinks-bread | Cho tôi một ít bánh mì được không? |
| food-drinks-rice | Chúng tôi thường ăn cơm vào bữa tối. |
| food-drinks-chicken | Mẹ tôi đang nấu thịt gà. |
| food-drinks-egg | Có ba quả trứng trong tủ lạnh. |
| food-drinks-water | Tôi khát nước. Tôi cần một ít nước. |
| food-drinks-milk | Em bé đang uống sữa. |
| food-drinks-juice | Bạn có muốn uống một ít nước cam không? |
| food-drinks-coffee | Cô ấy không thích cà phê. |
| food-drinks-tea | Ông tôi uống trà mỗi sáng. |
