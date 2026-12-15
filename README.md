# Mock Interview - luyện phỏng vấn và tiếng Anh với AI

Web app có 3 chế độ luyện tập:
- **Phỏng vấn theo CV** (EN / VI): tải CV (PDF/DOCX) + kinh nghiệm. AI hỏi câu làm quen, rồi hỏi sâu theo CV và hỏi xoáy vào chính câu trả lời của bạn. Cuối buổi có điểm %, ĐẬU/RỚT, nhận xét và câu trả lời gợi ý. Có thể bật sửa tiếng Anh (khi phỏng vấn bằng tiếng Anh).
- **Luyện phỏng vấn chuyên ngành** (tiếng Anh): nhập vị trí + nội dung muốn luyện (tech stack), không cần CV.
- **Giao tiếp hằng ngày** (tiếng Anh): chọn chủ đề/tình huống, AI đóng vai và nói chuyện với bạn.

**Trang chủ:** việc nên làm hôm nay (ôn mục đến hạn, tiếp tục buổi đang dở), chuỗi ngày luyện, lịch 12 tuần, sổ tay và các buổi gần đây. Form tạo buổi luyện ở `/practice/new`.

**Học theo lộ trình (`/learn`):** kiểu Duolingo, 2 khóa soạn sẵn trong `backend/src/main/resources/course`: Tiếng Anh giao tiếp hằng ngày (A2-B1) và Tiếng Anh cho dân IT (B1, gồm standup, bug, code review, họp, deploy, phỏng vấn xin việc). Mỗi khóa 6 chương x 3 bài; mỗi bài 4-5 từ/cụm từ, 3 câu và một đoạn hội thoại. Mỗi màn một việc: thẻ từ mới, chọn nghĩa, chọn từ, nghe chọn, điền chỗ trống, xếp chữ thành câu, nghe rồi gõ, nói (có thể bỏ qua), đóng vai B. Câu sai được hỏi lại cuối bài; xong bài được XP và từ vựng tự vào sổ tay để ôn. Không cần AI chạy. Phím tắt: 1-4 chọn, Enter kiểm tra / tiếp tục.

**Phỏng vấn theo mảng kỹ thuật:** chọn Java, JavaScript/TypeScript, Python, React Native hoặc QC/Kiểm thử khi tạo buổi phỏng vấn. Câu lý thuyết được chấm đúng/sai so với đáp án chuẩn (soạn từ tài liệu chính thức, có link), báo cáo chỉ ra chỗ nói sai và đáp án đúng bằng tiếng Anh và tiếng Việt. Phần lớn là câu lý thuyết (xen kẽ bộ câu soạn sẵn trong `backend/src/main/resources/question-bank` và câu AI viết), tối đa 3 câu tình huống thực tế. Báo cáo hiện các ý chính cần có cho câu lấy từ bộ câu.

**Hội thoại mẫu (DailyDialog):** đặt `data/dailydialog/data.zip` (bản ConvLab trên Hugging Face, giấy phép CC BY-NC-SA 4.0, dùng cá nhân) rồi chạy backend; dữ liệu tự nạp chạy nền ở lần khởi động đầu. Trang `/dialogs`: nghe cả đoạn, dịch một lần rồi lưu, lưu câu vào sổ tay, đóng vai A/B và được chấm phát âm ngay trên máy.

**Sổ tay, ôn tập, luyện đọc:** bấm ☆ Lưu trên thẻ góp ý để đưa lỗi sai, ngữ pháp, từ vựng vào sổ tay. Trang Ôn tập đưa từng mục ra đúng lúc cần ôn (lặp lại ngắt quãng kiểu Leitner: 1, 3, 7, 14, 30, 60 ngày) bằng bài điền chỗ trống hoặc viết/nói một câu cho AI chấm. Trang Luyện đọc cho AI viết một đoạn ngắn dùng lại các mục trong sổ tay; bạn nghe mẫu, đọc to và xem những từ máy chưa nghe ra.

Ở 2 chế độ tiếng Anh, sau mỗi câu trả lời có **thẻ góp ý**: lỗi được đánh dấu, câu sửa lại, câu người bản xứ sẽ nói (có nút nghe để nói theo), ngữ pháp/từ vựng/cụm từ nên học được highlight, và gợi ý phát âm (khi bạn trả lời bằng mic, AI đoán những từ Chrome nghe nhầm). Giải thích bằng tiếng Việt hoặc tiếng Anh, tuỳ chọn khi tạo buổi.

- backend/: Java 21, Quarkus 3, LangChain4j, PostgreSQL
- frontend/: React 18 + TypeScript + Vite, i18n EN/VI
- AI: Ollama chạy trên máy (mặc định, miễn phí) hoặc API kiểu OpenAI (Groq, Gemini, OpenRouter...)
- Quy ước code: `.claude/skills/mock-interview-conventions/SKILL.md`; tiến độ: `PROGRESS.md`

## 1. Cần cài
- JDK 21, Maven 3.9+
- Node.js 20+ (npm)
- Docker (để chạy PostgreSQL) hoặc PostgreSQL cài sẵn
- Ollama: https://ollama.com/download

## 2. Chọn và tải model Ollama
| Máy | Model gợi ý | Lệnh |
|---|---|---|
| PC Windows, RTX 2080 8GB | qwen3:8b (5.2GB, vừa VRAM) | `ollama pull qwen3:8b` |
| Mac M1 Max 32GB | qwen3:14b (9.3GB) hoặc gemma3:12b (8.2GB) | `ollama pull qwen3:14b` |
| Máy yếu | qwen3:4b (2.5GB) hoặc gemma3:4b (3.4GB) | `ollama pull qwen3:4b` |

Qwen3 và Gemma3 đều ghi hỗ trợ hơn 100 ngôn ngữ (theo trang ollama.com/library). Chất lượng tiếng Việt nên tự thử 1 buổi để so.
Đổi model: biến môi trường `OLLAMA_MODEL`. Với gemma3 (không có chế độ "thinking") đặt thêm `OLLAMA_THINK=` (để trống).

## 3. Chạy
```bash
# PostgreSQL
docker compose up -d

# Backend (cổng 8080)
cd backend
mvn quarkus:dev
# hoặc: mvn package && java -jar target/quarkus-app/quarkus-run.jar

# Frontend (cổng 5173, tự proxy /api sang 8080)
cd frontend
npm install
npm run dev
```
Mở http://localhost:5173. Góc trên trang Setup báo AI đã sẵn sàng hay chưa.
API docs: http://localhost:8080/q/swagger-ui

Windows PowerShell đặt biến môi trường: `$env:OLLAMA_MODEL="qwen3:8b"; mvn quarkus:dev`

## 4. Dùng API key thay cho Ollama (tuỳ chọn)
Tất cả đi qua một provider kiểu OpenAI, chỉ đổi URL, model và key. Key bạn tự tạo trên trang của từng bên, không commit key vào git.

| Bên | OPENAI_BASE_URL | OPENAI_MODEL (ví dụ) | Gói free (kiểm tra 2026-12-12) |
|---|---|---|---|
| Groq | https://api.groq.com/openai/v1 | openai/gpt-oss-120b | 30 lượt/phút, 1.000 lượt/ngày (trang chưa ghi rõ free hay Dev) |
| Google Gemini | https://generativelanguage.googleapis.com/v1beta/openai/ | một model Flash trong danh sách ai.google.dev/gemini-api/docs/models | Flash, Flash-Lite có gói free; dữ liệu gói free được Google dùng để cải thiện sản phẩm |
| OpenRouter | https://openrouter.ai/api/v1 | một model có đuôi `:free` | 20 lượt/phút, 50 lượt/ngày (1.000/ngày nếu đã nạp từ 10 credit) |

```bash
export LLM_PROVIDER=OPENAI_COMPATIBLE
export OPENAI_BASE_URL=https://api.groq.com/openai/v1
export OPENAI_MODEL=openai/gpt-oss-120b
export OPENAI_API_KEY=<key của bạn>
# nếu bên nào báo lỗi response_format thì: export OPENAI_JSON_MODE=false
```
Lưu ý: CV là dữ liệu cá nhân. Ollama giữ mọi thứ trên máy bạn; API cloud thì gửi CV lên server của họ.

## 5. Cấu hình chính (backend/src/main/resources/application.properties)
| Thuộc tính | Biến môi trường | Mặc định |
|---|---|---|
| app.llm.provider | LLM_PROVIDER | OLLAMA |
| app.llm.ollama.base-url | OLLAMA_BASE_URL | http://localhost:11434 |
| app.llm.ollama.model | OLLAMA_MODEL | qwen3:8b |
| app.llm.ollama.think | OLLAMA_THINK | false |
| app.interview.pass-threshold | - | 70 (%) |
| app.interview.default-questions | - | 8 |
| app.interview.opening-questions | - | 2 |
| app.interview.practical-questions | - | 3 (câu tình huống khi chọn ngôn ngữ lập trình) |
| app.dialogs.data-path | - | ../data/dailydialog/data.zip |
| app.practice.default-conversation-turns | - | 10 |
| quarkus.datasource.jdbc.url | DB_URL | jdbc:postgresql://localhost:5432/mock_interview |

## 6. Giọng nói
- Đọc câu hỏi: dùng giọng có sẵn của trình duyệt (chạy trên máy, miễn phí).
- Nói câu trả lời: Web Speech API của Chrome/Edge, chọn nói tiếng Anh hoặc tiếng Việt. Miễn phí, không cần key, nhưng Chrome gửi âm thanh lên dịch vụ nhận giọng nói của Google. Firefox không hỗ trợ.

## 7. Test
```bash
cd backend && mvn verify      # 46 test, dùng H2 + AI giả, không cần Ollama/Postgres
cd frontend && npm test && npm run build
```

## 8. Luồng luyện tập
API: `/api/v1/sessions` (tạo, start, answer, finish, report, list, get, delete). Tạo buổi là multipart; phần file CV chỉ cần cho chế độ CV_INTERVIEW.

Phỏng vấn (CV hoặc chuyên ngành):
1. Câu 1-2: làm quen (OPENING).
2. Sau đó xen kẽ: câu hỏi chính (CV_DEEP_DIVE về một mục trong CV, hoặc DOMAIN_QUESTION về tech stack) rồi câu hỏi xoáy vào câu vừa trả lời (FOLLOW_UP).
3. Kết thúc: chấm từng câu (điểm, nhận xét, câu trả lời gợi ý + bản dịch), tổng điểm có trọng số, ĐẬU nếu >= 70%.

Giao tiếp hằng ngày:
1. AI mở đầu tình huống, mỗi lượt 1-3 câu kèm một câu hỏi.
2. Sau mỗi câu bạn trả lời: thẻ góp ý (chạy song song với câu tiếp theo của AI, nên không phải chờ thêm).
3. Kết thúc: điểm tiếng Anh trung bình, nhận xét, điểm mạnh và những gì cần luyện (không có ĐẬU/RỚT).

Sổ tay và ôn tập: API `/api/v1/notebook`, `/api/v1/reviews`, `/api/v1/reading`. Giải thích của AI theo ngôn ngữ giao diện (EN/VI).

Nâng cấp cơ sở dữ liệu có sẵn (khi thêm loại câu hỏi mới): `ALTER TABLE practice_turn DROP CONSTRAINT IF EXISTS practice_turn_stage_check;`

Nâng cấp từ bản cũ: dữ liệu nằm trong bảng mới `practice_session` / `practice_turn`. Bảng cũ không còn dùng, có thể xoá:
`docker compose exec postgres psql -U mock -d mock_interview -c "DROP TABLE interview_turn, interview_session;"` (đổi tên service nếu docker-compose của bạn đặt khác).
