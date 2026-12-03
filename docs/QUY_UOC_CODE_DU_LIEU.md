# WordStep — quy ước code và dữ liệu dùng chung

Tài liệu này là đề xuất v1 để cả nhóm xác nhận trước khi code các phần phụ thuộc nhau. Mục tiêu là mọi người dùng chung một kiểu mã và dữ liệu, tránh mỗi màn hình tự tạo danh sách riêng.

## Phạm vi bản đầu

- Android app bằng Kotlin, Jetpack Compose và Material 3 trong một module `app`.
- Ba chủ đề: Đồ ăn và thức uống (`food-drinks`), Đời sống hằng ngày (`daily-life`), Trường học và công việc (`school-work`).
- Mỗi chủ đề có 10 từ; flashcard dùng các từ của chủ đề đang chọn; quiz có 5 câu, mỗi câu 4 lựa chọn.
- Dữ liệu học và kết quả lưu cục bộ bằng Room. Tập mã từ yêu thích và cấu hình nhắc học lưu bằng SharedPreferences hoặc DataStore do P5/P6 thống nhất. UI lấy từ yêu thích qua repository của P5. Không cần đăng nhập, server, Firebase, API ngoài hay nhiều ngôn ngữ ở bản đầu.
- Hỗ trợ thêm ngôn ngữ là định hướng sau khi hoàn thành bản tiếng Anh cho người Việt.

## Mã ID

ID là chữ thường, không dấu, dùng gạch nối. Không đổi sau khi đưa vào Room vì ID được dùng để nối từ, yêu thích và kết quả quiz.

| Loại | Quy tắc | Ví dụ |
| --- | --- | --- |
| Chủ đề | Một mã cố định cho cả project | `food-drinks`, `daily-life`, `school-work` |
| Từ | `<topicId>-<english-word>` | `food-drinks-apple`, `daily-life-home`, `school-work-pencil` |
| Lượt quiz | Mỗi lần nộp quiz có ID riêng | `attemptId` do P5 tạo, không tái sử dụng |
| Câu quiz | Dựa vào mã từ làm câu hỏi hoặc mã câu riêng | liên kết với `attemptId` và `wordId` |

Không dùng tên hiển thị như “Đồ ăn và thức uống” làm khóa dữ liệu; tên hiển thị có thể sửa, ID thì giữ nguyên.

## Thông tin cần có

### `Topic`

- `id`
- `titleVi`
- `titleEn`
- `icon` (emoji hoặc khóa icon đơn giản)

### `Word`

- `id`
- `topicId`
- `english`
- `vietnamese`
- `exampleSentence`
- `icon` (nếu dùng hình/emoji cho từ)

### `QuizAttempt` và câu trả lời

- `attemptId`, `topicId`, `completedAt`
- `totalQuestions`, `correctCount`
- từng câu cần lưu `wordId`, lựa chọn của người học và đúng/sai
- danh sách `wrongWordIds` để màn hình Kết quả biết từ nào cần ôn

### Từ yêu thích

- Lưu tập `wordId` yêu thích trong phần tùy chọn. Đọc chi tiết từ trong Room theo mã.
- Không lưu bản sao nguyên từ trong một bảng riêng nếu có thể liên kết tới `Word`.

## Những điểm cần xác nhận trước khi ghép

Dùng bảng này cho buổi chốt dữ liệu. Chiến và Huy thống nhất chữ ký hàm và kiểu trả về, rồi ghi quyết định vào PR nền để P2–P4 cùng dùng.

| Bên giao → bên nhận | Dữ liệu hoặc thao tác | Kết quả dùng để ghép thử |
| --- | --- | --- |
| Chương → Chiến | Danh mục chủ đề và từ; mỗi từ có `topicId`, `wordId`, tiếng Anh, nghĩa tiếng Việt và ví dụ | Chiến nạp trước 10 từ của `food-drinks`. Đọc lại theo `topicId` cho ra đúng 10 từ. |
| Chiến → Huy → Chương, Huyền, Hải | Danh sách chủ đề, từ theo `topicId` và trạng thái yêu thích theo `wordId` | Danh sách từ, flashcard và quiz cùng dùng dữ liệu của chủ đề đã chọn. |
| Huyền → Huy → Chiến | Yêu cầu lưu hoặc bỏ lưu, gồm `wordId` và trạng thái mong muốn | Thêm hoặc bỏ từ `food-drinks-apple`, rồi mở Từ đã lưu để đối chiếu. |
| Hải → Huy → Chiến | Một lần nộp gồm `topicId` và câu trả lời của từng từ. Mỗi câu có `wordId`, lựa chọn và đúng/sai. | Một lượt đúng ba câu được lưu với `correctCount = 3`, `totalQuestions = 5` và hai mã từ sai. |
| Chiến → Huy → Hải | `attemptId` sau khi lưu thành công và dữ liệu khi đọc lại lượt theo mã đó | Kết quả hiển thị đúng lượt vừa nộp. Sau khi mở lại app, Tiến độ vẫn có lượt đó. |

Huy và Chiến chốt thêm cách xử lý lúc đang lưu hoặc lưu lỗi. Đề xuất giữ màn hình quiz và cho thử lại khi lưu lỗi. Sau khi lưu thành công, Huy chuyển tới Kết quả với `attemptId` của lượt vừa lưu. Bản mẫu đang có route `result/{topicId}`; có thể giữ route này và chuyển `attemptId` qua `SavedStateHandle` như cách bản mẫu chuyển điểm quiz. Nếu nhóm đổi cách truyền, ghi quyết định trong PR nền của P5 trước khi P4 và P1 hoàn thiện phần nối.

## Màn hình gọi nhau thế nào

P1 giữ điều hướng tập trung trong `WordStepApp.kt`. Các màn hình chức năng nhận dữ liệu và callback; không tự tạo `NavController` hoặc bản sao danh sách chủ đề.

| Màn hình/route | Nhận | Gửi tiếp |
| --- | --- | --- |
| `topics` / `TopicsScreen` | danh sách `Topic` | `topicId` khi chọn |
| `words/{topicId}` / `WordListScreen` | `Topic`, danh sách `Word` | `topicId` để bắt đầu flashcard |
| `flashcards/{topicId}` / `FlashcardScreen` | tiêu đề chủ đề, danh sách `Word`, trạng thái yêu thích | `wordId` và trạng thái muốn lưu, bắt đầu quiz |
| `quiz/{topicId}` / `QuizScreen` | 5 câu của `topicId` | `topicId` và câu trả lời khi nộp |
| `result/{topicId}` / `QuizResultScreen` | P1 chuyển `attemptId` cho ViewModel đọc qua repository. Màn hình nhận điểm và danh sách từ sai đã tải. | làm lại hoặc về Trang chủ |
| `saved` / `SavedWordsScreen` | các từ đã lưu | `wordId` khi bỏ lưu hoặc mở từ |
| `progress` / `ProgressScreen` | các lượt quiz đã lưu | mở một chủ đề/lượt cần ôn nếu có |
| `settings` / `ReminderSettingsScreen` | trạng thái nhắc học | bật/tắt và giờ được chọn |

Ví dụ kiểu callback màn hình (tên có thể điều chỉnh khi P5 chốt model):

```kotlin
@Composable
fun TopicsScreen(
    topics: List<Topic>,
    onTopicSelected: (topicId: String) -> Unit,
)
```

P5 phụ trách cách Room/repository nạp dữ liệu. ViewModel đọc và lưu qua repository, đưa trạng thái cập nhật cho màn hình. Màn hình nhận state và callback.

## File và khu vực sở hữu

```text
app/src/main/java/com/nhom3/wordstep/
├── WordStepApp.kt                 # P1: route và nối các màn hình
├── data/
│   ├── model/                     # P5: model dùng chung
│   ├── local/                     # P5: Room
│   ├── repository/                # P5: đọc/ghi dữ liệu
│   └── content/                   # P2: danh mục ba chủ đề, 30 từ
├── ui/
│   ├── topics/                    # P2
│   ├── flashcard/                 # P3
│   ├── quiz/                      # P4
│   ├── saved/                     # P5
│   ├── progress/                  # P5
│   ├── reminder/                  # P6
│   ├── WordStepComponents.kt      # thành phần dùng chung; báo P1 trước khi sửa
│   └── theme/                     # theme chung; báo P1 trước khi sửa
└── reminder/                      # P6: lên lịch nhắc cục bộ
```

## Quy tắc để tránh xung đột

- P1 là người sửa `WordStepApp.kt` để thêm route và kết nối màn hình. Nếu một bạn nghĩ cần sửa file này, gửi cho Huy route cần có và hàm màn hình dự kiến.
- P2–P6 tạo file trong thư mục phần mình, không sửa file của phần khác.
- Không tự khai báo lại `Topic`, `Word`, `QuizAttempt` ở package khác; dùng model của P5.
- Giữ màu bằng `MaterialTheme.colorScheme`, thẻ/nút bằng thành phần chung hiện có và vùng chạm ít nhất 48 dp.
- Nếu muốn thêm dependency, sửa `AndroidManifest.xml` hoặc đổi API giữa các phần, nhắn Huy và Chiến trước khi làm.
