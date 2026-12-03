# Phân công WordStep — phần việc và file bàn giao

Mỗi bạn làm phần được giao trong một nhánh riêng. Giữ giao diện theo [Thiết kế UI WordStep](THIET_KE_UI_WORDSTEP.md) và dùng đúng quy ước ở [Quy ước code và dữ liệu](QUY_UOC_CODE_DU_LIEU.md).

## P1 — Khung app và tích hợp: Nguyễn Gia Huy

**Nhánh:** phần khung ban đầu `feature/app-shell` đã được nhập vào `main`; cho thay đổi tích hợp tiếp theo, tạo nhánh mới `feature/integration` từ `main` đã cập nhật.

**Phụ trách:** điều hướng gốc, ghép các màn hình vào route hiện có, xử lý tích hợp và chốt luồng demo.

**File chính:**

- `app/src/main/java/com/nhom3/wordstep/WordStepApp.kt` — `NavHost`, route và nối callback giữa các màn hình.
- `app/src/main/java/com/nhom3/wordstep/MainActivity.kt` — chỉ sửa nếu cần thiết cho khởi chạy app.
- `app/src/main/java/com/nhom3/wordstep/ui/theme/WordStepTheme.kt` và `ui/WordStepComponents.kt` — thành phần giao diện dùng chung.

**Hoàn thành khi:** mọi màn hình đã vào đúng route, nút quay lại hoạt động, dữ liệu cùng `topicId` đi xuyên suốt, luồng chính chạy từ Trang chủ đến Kết quả.

**Lưu ý:** các bạn khác không tự sửa `WordStepApp.kt`; gửi tên màn hình và callback cho Huy để Huy nối route.

## P2 — Chủ đề và từ vựng: Đỗ Nguyên Chương

**Nhánh:** `feature/topics`.

**File dự kiến:**

- `app/src/main/java/com/nhom3/wordstep/ui/topics/TopicsScreen.kt`
- `app/src/main/java/com/nhom3/wordstep/ui/topics/WordListScreen.kt`
- `app/src/main/java/com/nhom3/wordstep/data/content/VocabularyCatalog.kt`

**Phụ trách:** ba chủ đề đã chọn (`food-drinks`, `daily-life`, `school-work`), mỗi chủ đề 10 từ; nghĩa tiếng Việt, câu ví dụ ngắn và nội dung danh sách từ. Dùng `Topic`/`Word` trong quy ước dữ liệu sau khi nhóm chốt model với P5.

**Hoàn thành khi:** có đủ 30 từ, mỗi từ có mã duy nhất và đúng chủ đề; người dùng mở được từng chủ đề và danh sách từ; nút bắt đầu học gửi đúng `topicId`.

**Có thể làm trước khi model được nhập:** chuẩn bị bảng 30 từ và hình/emoji gợi ý. Không tạo class `Topic` hoặc `Word` thứ hai.

## P3 — Flashcard: Trần Thị Ngọc Huyền

**Nhánh:** `feature/flashcard`.

**File dự kiến:** `app/src/main/java/com/nhom3/wordstep/ui/flashcard/FlashcardScreen.kt`.

**Phụ trách:** hiện từ tiếng Anh, chạm/nút để lật sang nghĩa, ví dụ, thứ tự thẻ và tiến độ; nút trước/tiếp theo; chuyển sang quiz; gửi callback thêm/bỏ từ yêu thích để P5 lưu.

**Hoàn thành khi:** thẻ đầu/giữa/cuối xử lý đúng, không vượt quá danh sách, có trạng thái lật rõ ràng và chuyển sang quiz của đúng chủ đề.

## P4 — Quiz và kết quả: Ngô Quang Hải

**Nhánh:** `feature/quiz`.

**File dự kiến:**

- `app/src/main/java/com/nhom3/wordstep/ui/quiz/QuizScreen.kt`
- `app/src/main/java/com/nhom3/wordstep/ui/quiz/QuizResultScreen.kt`

**Phụ trách:** quiz 5 câu cho chủ đề đang học, 4 lựa chọn mỗi câu, khóa lựa chọn sau khi trả lời, báo đúng/sai bằng chữ và màu, tính tổng điểm và gửi mã các từ trả lời sai cho P5.

**Hoàn thành khi:** mỗi câu tính điểm một lần; kết quả hiển thị `đúng / 5` và từ cần ôn; làm lại bắt đầu lượt mới, không cộng dồn điểm cũ.

## P5 — Dữ liệu, Room và tiến độ: Huỳnh Văn Quang Chiến

**Nhánh:** `feature/data-progress`.

**File dự kiến:**

- `app/src/main/java/com/nhom3/wordstep/data/model/WordStepModels.kt`
- `app/src/main/java/com/nhom3/wordstep/data/local/` — Room entities, DAO và database.
- `app/src/main/java/com/nhom3/wordstep/data/repository/WordStepRepository.kt`
- `app/src/main/java/com/nhom3/wordstep/ui/saved/SavedWordsScreen.kt`
- `app/src/main/java/com/nhom3/wordstep/ui/progress/ProgressScreen.kt`

**Phụ trách:** thống nhất model dùng chung với P1–P4; lưu dữ liệu từ, từ yêu thích và lượt quiz; cung cấp dữ liệu cho danh sách đã lưu và tiến độ. Phối hợp với P2 để nạp đủ 30 từ.

**Thứ tự:** gửi nhóm model/API dự kiến trước; làm một PR nền nhỏ cho model và cách các màn hình đọc/ghi dữ liệu; sau khi Huy nhập PR này, các bạn đồng bộ `main` rồi mới nối code thật. Sau đó hoàn tất Room, từ yêu thích và tiến độ.

**Hoàn thành khi:** app đọc được ba chủ đề và 30 từ; yêu thích và kết quả vẫn còn sau khi đóng/mở app; kết quả lưu đúng số câu và danh sách từ sai.

## P6 — Nhắc học và kiểm tra luồng: Nghiêm Tuấn Anh

**Nhánh:** `feature/reminder`.

**File dự kiến:**

- `app/src/main/java/com/nhom3/wordstep/ui/reminder/ReminderSettingsScreen.kt`
- `app/src/main/java/com/nhom3/wordstep/reminder/ReminderScheduler.kt`
- Nếu Android yêu cầu quyền thông báo: phối hợp Huy trước khi sửa `AndroidManifest.xml`.

**Phụ trách:** màn hình bật/tắt và chọn giờ nhắc; lên lịch thông báo cục bộ; chuẩn bị checklist thử trên thiết bị/emulator cùng bản `main` đã ghép.

**Hoàn thành khi:** người dùng có thể bật/tắt và đặt giờ; giải thích quyền thông báo khi Android hỏi; nhắc học không chặn hoặc làm hỏng luồng chính. Thông báo cục bộ cần có trong bản nộp. Nếu gặp lỗi lên lịch hoặc quyền, báo Huy sớm để cùng xử lý.

## Quy tắc chung cho mọi phần

- Chỉ sửa file thuộc phần mình. Một PR nên giải quyết một phần việc đã giao.
- Không thêm thư viện, sửa Gradle, đổi route, đổi model chung hoặc sửa theme mà chưa báo Huy/P5.
- Không chép thư viện hay project khác vào repo. Không commit `local.properties`, mật khẩu, token hay file build.
- Mỗi người tự mở màn hình mình làm, tự kiểm tra trạng thái thường gặp và ghi rõ phần nào đã chạy được, phần nào còn thiếu.
- Ghi thời gian và tiến độ trong tab Updates như nhóm đã thống nhất.
