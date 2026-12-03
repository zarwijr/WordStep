# WordStep — lộ trình, đầu ra và deadline

## Mục tiêu chung

Đến **17/12/2026**, nhóm có bản MVP tích hợp gồm ba chủ đề, 30 từ, flashcard, quiz 5 câu, kết quả, lưu từ yêu thích và tiến độ. Bản nộp có thông báo nhắc học cục bộ. P6 chuẩn bị song song để ghép vào bản chung sau lần ghép thử một chủ đề.

Hạn nộp môn học là **23:59 ngày 27/12/2026**. Mốc bên dưới là deadline nội bộ để còn thời gian kiểm tra, viết report, làm slides và thu video.

## Mốc đầu tiên của cả sáu người

**Deadline 03/12/2026 — B1, mỗi người đưa ra một đầu ra xem được.**

| Người | Đầu ra đầu tiên cần có |
| --- | --- |
| **P1 — Huy** | Gửi route và chữ ký hàm màn hình dự kiến; cùng Chiến thống nhất nơi ghi quyết định model/API. |
| **P2 — Chương** | Bảng 10 từ của chủ đề `food-drinks`, gồm `topicId`, `wordId`, tiếng Anh, nghĩa tiếng Việt và câu ví dụ. |
| **P3 — Huyền** | Ảnh Compose Preview đầu tiên hoặc chữ ký `FlashcardScreen` với dữ liệu vào và callback cần dùng. |
| **P4 — Hải** | Chữ ký `QuizScreen`/`QuizResultScreen`, dữ liệu vào/ra và ví dụ một lượt 3 đúng, 2 sai ra `3/5`. |
| **P5 — Chiến** | Data Contract dự kiến cho Topic, Word, favorite và quiz attempt. P1–P4 phản hồi để dùng chung. |
| **P6 — Tuấn Anh** | Bố cục màn hình nhắc học đầu tiên và checklist kiểm thử thủ công luồng học chính. |

Đầu ra ngày 03/12 không yêu cầu mọi chức năng hoàn chỉnh. Mục tiêu là nhìn thấy phần mỗi người đã bắt đầu và biết các phần sẽ nối với nhau bằng dữ liệu nào. Gửi ảnh, file hoặc link vào nhóm trước khi hết ngày 03/12 rồi ghi tiến độ và số giờ vào tab Updates. Có thể gửi bản nháp ở mốc này. Nếu đang chờ người khác, ghi rõ đang chờ gì và gửi phần mình đã có.

## Vì sao chia việc theo các mốc này

- Mốc đầu yêu cầu sáu đầu ra nhỏ, nhìn và góp ý được. P2 có thể soạn từ, P3/P4/P6 dựng màn hình mẫu, trong lúc P1 và P5 thống nhất cách nối dữ liệu.
- Các màn hình nhận dữ liệu và gửi thao tác qua callback; P5 giữ model và nơi đọc/ghi chung, còn P1 nối route. Cách này bám theo hướng dẫn Android về một nguồn dữ liệu thống nhất và luồng dữ liệu một chiều trong Compose ([Android architecture recommendations](https://developer.android.com/topic/architecture/recommendations), [Compose state hoisting](https://developer.android.com/develop/ui/compose/state-hoisting)).
- Mốc 09/12 kiểm tra một lát cắt chạy từ đầu đến cuối trước khi nhân rộng ra ba chủ đề. Nếu dữ liệu hoặc giao diện không khớp, nhóm còn thời gian sửa trước khi hoàn thiện MVP.

## Các deadline tiếp theo

| Deadline | Kết quả chung | Ai phối hợp |
| --- | --- | --- |
| **03/12** | B1 đã chốt route, model/API và sáu đầu ra đầu tiên. | Huy + Chiến chốt dữ liệu, P2–P4 xác nhận trường cần, P6 chuẩn bị checklist. |
| **07/12** | P2–P4 có màn hình hoặc thao tác mẫu để xem thử. P6 có giao diện cài đặt mẫu. P5 gửi PR model/repository nền. | Huy rà PR nền của Chiến sớm để các nhánh dùng cùng model. |
| **09/12** | Integration Checkpoint chạy được một chủ đề từ danh sách từ → flashcard → quiz 5 câu → kết quả → lưu và đọc lại attempt. | Chương, Huyền, Hải, Chiến và Huy. Tuấn Anh ghi các bước thử và lỗi. |
| **12/12** | Các phần đã có PR để review, gồm đủ 30 từ, thông báo và ba unit test do P3–P5 phụ trách. | Mỗi người hoàn thiện phần được giao; Huy nhập PR từng phần. |
| **13–17/12** | B2, ghép đủ ba chủ đề, từ yêu thích, tiến độ và thông báo nhắc học. | Huy điều phối ghép, các tác giả sửa PR của mình. |
| **18–21/12** | Kiểm tra toàn app và sửa lỗi có thể tái hiện. | Cả nhóm chạy checklist, Tuấn Anh ghi lỗi, người phụ trách sửa. |
| **22–26/12** | Khóa bản demo, hoàn thiện report, slides và video. | Huy tổng hợp, mỗi bạn gửi minh chứng và mô tả đóng góp. |
| **27/12, 23:59** | Hạn nộp source code, report Word/PDF, slides và link video lên Blackboard. | Huy nộp với tư cách trưởng nhóm. |

Nếu thấy không kịp một deadline, báo Huy trước ngày đó, nêu phần đã xong, phần còn thiếu và điều đang chờ. Cập nhật thời gian/tiến độ vào tab Updates.

## Sơ đồ phụ thuộc và tiến độ

```mermaid
flowchart LR
    B1["03/12 · B1<br/>Sáu đầu ra đầu tiên<br/>P1/P5 chốt dữ liệu"]
    FEAT["04–07/12 · Làm phần riêng<br/>PR nền P5 và màn hình đầu"]
    SLICE["07–09/12 · Ghép thử một chủ đề<br/>Danh sách → flashcard → quiz<br/>lưu và đọc lại kết quả"]
    P2["P2 · 10 từ food-drinks"]
    P3["P3 · Flashcard"]
    P4["P4 · Quiz 5 câu"]
    P5["P5 · Room / Repository"]
    P1["P1 · Nối route và luồng"]
    B2["13–17/12 · B2<br/>Ba chủ đề, 30 từ<br/>favorite / progress / reminder"]
    QA["18–21/12 · Kiểm tra toàn app"]
    RELEASE["22–26/12 · Demo, report,<br/>slides, video"]
    SUBMIT["27/12 · Nộp bài"]

    B1 --> FEAT
    P2 --> SLICE
    P3 --> SLICE
    P4 --> SLICE
    P5 --> SLICE
    P1 --> SLICE
    FEAT --> SLICE
    SLICE --> B2
    B2 --> QA
    QA --> RELEASE
    RELEASE --> SUBMIT
```

## Cập nhật tiến độ

Mỗi lần cập nhật, ghi ngắn gọn theo mẫu **P__ — đã làm — còn lại — đang chờ ai — deadline kế tiếp**, kèm số giờ trong [tab Updates](https://docs.google.com/spreadsheets/d/1PzkgTASaeGPKuatCLVod1Zw6tgt7YDV6X-GWR79vCuM/edit#gid=594615074). Ví dụ: “P2 — xong bảng 10 từ food-drinks — đang làm list screen — cần Chiến chốt kiểu Topic — 07/12”.

Task chỉ được đánh dấu **Hoàn thành** khi PR đã được review, nhập vào `main` và phần liên quan đã được thử lại sau khi ghép. Trước đó dùng **Đang làm**, **Chờ phối hợp** hoặc **Chờ review**.
