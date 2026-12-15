# PROGRESS - Mock Interview

Last update: 2026-12-13 - Duolingo-style learning path done

## Goal (from Quang)
AI interview web app, EN + VI. Questions come from the CV (PDF/DOCX) and experience the user provides,
opening questions first, then questions that dig into the user's previous answers.
At the end: pass/fail with a percentage, plus suggested answers for next time.
Stack: BE Java 21 + Quarkus + LangChain4j + PostgreSQL; FE React (Vite + TS).
Conventions: see .claude/skills/mock-interview-conventions/SKILL.md (layer by package, base classes, patterns, no hard-coded strings, i18n).

## Decisions
- PostgreSQL (not MongoDB): data is relational (session 1-n turns), needs transactions and simple reporting queries.
- LangChain4j plain library (not quarkus-langchain4j extension) so provider switches by config at runtime (Strategy).
- One OpenAI-compatible provider covers Groq / Gemini / OpenRouter / OpenAI; Ollama is the default (qwen3:8b).
- Stage policy: first N questions OPENING, then alternate CV_DEEP_DIVE -> FOLLOW_UP (follow-up digs into the last answer).
- Evaluation runs async after finish (status EVALUATING), FE polls the report.
- Interview language EN or VI; optional translation of each question/suggested answer into the other language. Candidate may answer in either language.

## Done
- Backend complete: constants, AppConfig, entities, repositories, services, policies, AI gateway (LangChain4j AiServices + Ollama/OpenAI-compatible strategies), CV parsers (PDF/DOCX), REST API, i18n errors (EN/VI), prompts in resources/prompts.
- Backend tests (13, all green with `mvn verify`): full interview flow with StubLlmGateway, early finish, state errors, localized errors, unsupported file, prompt templates resolve, Ollama HTTP format (fake server).
- docker-compose.yml for PostgreSQL.
- Frontend complete (React 18 + TS + Vite, i18next EN/VI): Setup (CV upload, role, seniority, language, question count, translation toggle), Interview (question card, translation, answer box with voice input via Web Speech API and read-aloud via speechSynthesis, progress, finish early), Report (score ring, pass/fail, strengths, improvements, per-turn feedback + suggested answers + translations, retry evaluation), History, NotFound. `npm run build` and `npm test` (vitest 4/4) green.
- README.md (Vietnamese): setup, Ollama model choices, run commands, switching to Groq / Gemini / OpenRouter, voice notes, config table.
- Live smoke test in the cloud container: real PostgreSQL 16 + packaged jar + fake OpenAI-compatible LLM. Full flow passed (create with DOCX CV -> OPENING x2 -> CV_DEEP_DIVE -> FOLLOW_UP -> finish -> report COMPLETED 72% passed with suggested answers and translations). Localized error (vi) for unsupported file type works. Vite /api proxy works.

- 2026-12-12: voice input (Speak) no longer fails silently: useSpeechRecognition exposes `error` (Web Speech error code), AnswerBox shows a localized hint (mic blocked, network/Google speech service, no speech, no mic...). start() wrapped in try/catch; previous instance aborted before a new one starts.
- Local dev gotcha: if another app also listens on 8080 (IPv6 *:8080), Vite's proxy to `localhost` hits it instead of Quarkus (bound to 127.0.0.1) -> FE shows NETWORK error.

- 2026-12-12: practice settings on the interview screen (frontend only, localStorage `mi.callSettings`): hide question text (reveal per question), Live call mode (question auto-read -> mic auto-on -> send by Done/Space or after N s of silence, 3-15 s, default 5; never sends empty; mic paused while the question is read). Spec/plan in docs/superpowers/. Also fixed duplicate React key on QuestionCard/AnswerBox.
- Known limits: switching to Live mid-question does not auto-start the mic for that question (next question does); after a page reload Chrome may block auto-read until the user clicks once (then the mic starts anyway); no real-mic automated test (vitest covers settings parsing only).

- 2026-12-12: interviewer voice picker (frontend only, spec docs/superpowers/specs/2026-12-12-voice-picker-design.md). Root cause of VI interviews read in an English voice: utterance.lang was set but utterance.voice never was, so Chrome fell back to the default voice. Now: all installed voices listed (interview language first, then others), one remembered voice per interview language + speed 0.6-1.4x in `mi.callSettings`, preview button, warning + macOS install steps when no voice exists for the language. Not yet checked in a real browser.
- 2026-12-12: Chrome's speech engine can hang (speechSynthesis.speaking=true, no start event, silent for every voice/language, also with the old code; macOS `say` still works) until Chrome is quit. useSpeechSynthesis now waits 150 ms after cancel() before speak() and, if no start event comes within 4 s, cancels, sets `stalled` (UI shows a hint: quit Chrome with Cmd+Q, check tab mute) and calls onDone so live mode continues to the mic.

- 2026-12-12: **practice sessions, project 1 of 3** (spec docs/superpowers/specs/2026-12-12-practice-sessions-design.md). Quang's goal: improve English reading + speaking, and interview skills.
  - DB redesigned: `practice_session` (mode, status, language, languageFeedback, feedbackLanguage, level, totalTurns, `context` JSON) + `practice_turn` (aiMessage, answer, spoken, score/feedback/suggested answer, `language_feedback` JSON). Old `interview_*` tables unused (README shows the DROP command). API moved to `/api/v1/sessions`.
  - Modes via `ModePolicy` strategy: CV_INTERVIEW (EN/VI, optional English feedback when EN), DOMAIN_INTERVIEW (English, role + focus, no CV, stage DOMAIN_QUESTION), DAILY_CONVERSATION (topic + CEFR level, partner AI role-plays).
  - Feedback card per answer (TutorAi, prompt review-language.txt): score, corrected, natural (listen & repeat button), mistakes, highlights (GRAMMAR / VOCABULARY / PHRASE, marked in place), pronunciation hints when the answer came from the mic. Runs on a virtual thread in parallel with the next AI message; a failed review never fails the answer and is retried at evaluation.
  - End: interviews as before; conversation = average English score + summary in the explanation language, passed = null.
  - Frontend: mode picker + per-mode setup fields, SessionScreen (latest feedback above the next message, earlier turns folded), report with feedback cards, history with mode/title. `spoken` flag tracked in useAnswerInput.
  - Tests: backend 19 green (flows for all 3 modes, failed review refilled, mode-specific validation, prompt templates resolve), frontend 20 green. Test profile now uses a random HTTP port (8081 is taken by quarkus:dev).
  - Live check with Ollama llama3.1:8b on Quang's machine: all 3 modes work end to end (~7-11 s per answer incl. feedback). Quality with 8B: corrections OK, misses some mistakes, pronunciation hints often wrong. Prompts now forbid double quotes inside values (the model cut Vietnamese explanations at an inner quote).

- 2026-12-12: **notebook, spaced review, reading (project 2 of 3)** (spec docs/superpowers/specs/2026-12-12-notebook-review-design.md; Claude's calls, Quang handed over the how).
  - `notebook_item` (type GRAMMAR/VOCABULARY/PHRASE/MISTAKE, text, wrongForm, meaning, example, source sentence/session/turn, unique normalized key so saving twice returns the same item; mistakes keyed by correction + wrong form) + `review_log`.
  - `SchedulingPolicy` strategy, `LeitnerSchedulingPolicy`: boxes 0-6 = 0,1,3,7,14,30,60 days; AGAIN -> box 0 in 10 min, HARD same box half interval, GOOD +1, EASY +2; box >= 5 mastered. New items due immediately.
  - API: /notebook (save, list ?type&q, stats, delete), /reviews (due, record grade, check-sentence), /reading (AI passage using up to 6 items, due first). AI explanations follow the UI language (Accept-Language).
  - Frontend: ☆ Save on every mistake/highlight in feedback cards (session + report), Notebook screen (stats, filter, box meter), Review screen (cloze from the item's example/source sentence checked locally, otherwise write/say a sentence checked by the AI; suggested grade, Forgot/Hard/Good/Easy), Reading screen (passage with items highlighted, listen, translation, read-aloud check: mic transcript vs passage by longest common word sequence, missed words underlined, % heard). Nav shows due count.
  - Tests: backend 30 green (Leitner policy, notebook/review/reading flow, prompt templates), frontend 25 green (cloze, reading check, highlight). Checked in Chrome: notebook, review cloze, reading render with no console errors. Live with llama3.1:8b: sentence check ~3 s, reading ~6 s; 8B sometimes wrong in sentence checks.

- 2026-12-12: **UI revamp + dashboard (project 3 of 3)** (spec docs/superpowers/specs/2026-12-12-ui-revamp-dashboard-design.md; look chosen by Claude).
  - Identity "vở ô li + bút đỏ": grid-blue borders, purple ink primary, red pen for mistakes/due counts, highlighter for things to learn; Be Vietnam Pro for UI, Patrick Hand only for the teacher's handwriting (corrections, dashboard note, streak). Fonts self-hosted via @fontsource (no Google Fonts call). No all-caps labels anymore.
  - Left sidebar with a red margin line (top bar under 760px); due badge on Review.
  - `/` = dashboard: today's note + one-click actions (review due items, continue unfinished session, else read), streak circle, quick start per mode (opens `/practice/new?mode=...`), 12-week activity calendar, notebook figures, 5 recent sessions. Setup moved to `/practice/new`.
  - Feedback card: red-pen strike draws over mistakes (only animation; off with reduced motion), correction in handwriting.
  - Backend: GET /api/v1/dashboard (streak, today count, 84 days of answers + reviews, notebook stats, latest unfinished session, recent 5); session list items gain answeredCount/totalTurns; session list now mapped inside the transaction (fixed a lazy-load 500 the new fields exposed).
  - Tests: backend 33, frontend 28 green. Checked in Chrome: dashboard, report feedback card, setup with ?mode=, no console errors.

- 2026-12-12: **interview on a programming language + sample dialogues** (spec docs/superpowers/specs/2026-12-12-language-interview-and-dialogs-design.md; languages, sources and modes chosen by Quang).
  - Optional programming language (Java, JavaScript/TypeScript, Python) in both interview modes. Plan: 1 warm-up, mostly LANGUAGE_THEORY, up to 3 practical questions (at most half) spread out, last one practical, no follow-ups. Theory alternates curated bank (shown with no model call) and AI-written theory using the bank's topic list.
  - Question banks in resources/question-bank (32 Java, 31 Python, 30 JS/TS, written by Claude): EN + VI text, difficulty 1-3 filtered by seniority, key points. Least-asked first across sessions. Key points go to the evaluator and are shown in the report ("Key points of a good answer").
  - DailyDialog (ConvLab mirror, CC BY-NC-SA 4.0, personal use) in data/dailydialog/data.zip, imported in the background at startup (resumable, skips stored ids): sample_dialog + dialog_line, 10,711 dialogues, 10 topics.
  - /dialogs page: topic chips, script with A/B voices (listen all), translate once with the model then stored (9 s first, instant later), save a line to the notebook, role play A or B (app speaks the other side, your line is checked locally with the read-aloud word match, Vietnamese cue in handwriting).
  - Tests: backend 39, frontend 31 green. Live: Java interview flow on llama3.1:8b, import, translation; Chrome: dialogs page, role play, setup field.

- 2026-12-12: **technical answer check + QA / React Native tracks** (addendum in the same spec).
  - Bank questions carry a reference answer (EN + VI) and official doc links (194 links checked). Theory answers get a verdict and corrections against it; report block "Technical check" with red-pen corrections, correct answer, sources.
  - AI theory questions: reference answer written in a separate call before scoring, labelled as AI-written.
  - New tracks React Native and QA (25 questions each). Tests: backend 41, frontend 31. Live: QA and React Native sessions on llama3.1:8b, report checked in Chrome.
  - Known limit: on llama3.1:8b the AI-written references and corrections for AI theory questions can be wrong. Decision (Quang, 2026-12-12): keep the 1 bank : 1 AI theory ratio and rely on the AI-written warning.

- 2026-12-13: **learning path, Duolingo style** (spec docs/superpowers/specs/2026-12-13-learning-path-design.md, plan docs/superpowers/plans/2026-12-13-learning-path.md). Quang: practice/interview UI not pleasant, wants Duolingo-like lessons, vocabulary + conversation sentences, bigger UI, both everyday and IT English.
  - Content curated by Claude (not the model): resources/course/daily.json + it.json, 6 units x 3 lessons each, 180 items (EN + VI meaning, example with translation), 3 sentences + 4-6 line dialogue per lesson. Generators in the session scratchpad (course_lib.py, course_daily.py, course_it.py); the JSON is now the source.
  - Backend: CourseCatalog (loads JSON), `lesson_completion` (one row per finished run: correct, total, xp), CourseService (LOCKED/OPEN/DONE: next lesson opens after the previous one is done; XP = 10 + first-try correct; items saved to the notebook, existing ones skipped), GET /courses, GET /courses/{c}/lessons/{l}, POST .../complete. Dashboard: totalXp, nextLesson, completions count as activity.
  - Frontend: /learn (course tabs, winding path of lesson stops by unit, XP), /learn/:course/:lesson in focus mode (no sidebar, grid paper, progress bar, 28-44px text, 56px buttons, check bar green/red with the answer in handwriting). Steps built in the browser by utils/lessonBuilder.ts (intro + meaning per item, word or gap per item, 2 listen-and-pick, arrange tiles x2, type what you hear, say it (skippable, 70% words heard), dialogue + role play B). Wrong steps come back at the end. Keys 1-4, Enter.
  - Practice session screen: bigger question (25px), answer box (20px), buttons 52px; base font 17px.
  - Bug found in Chrome and fixed: arrange answer was handed up in an effect, so Enter right after the last tile checked the sentence without it.
  - Tests: backend 46 (CourseCatalogTest content checks, CourseFlowTest unlock/XP/notebook/404/400), frontend 41 (lessonBuilder on sample + all 36 real lessons, checkStep, sameAnswer). Checked in Chrome: path, lesson d1-1 end to end (every step kind, re-asked wrong steps, done screen +16 XP), dashboard, no console errors. That run is stored in Quang's DB (d1-1 done, 5 words in the notebook).

## Planned (agreed with Quang)
- Nothing planned: wait for Quang's feedback after a few days of real use.

## API (base /api/v1)
- POST /sessions (multipart: payload JSON {mode, ...} + file only for CV_INTERVIEW) -> 201 SessionResponse
- POST /sessions/{id}/start -> first AI message
- POST /sessions/{id}/answer {answer, spoken} -> feedback card on history[-1] + next AI message (readyToFinish when all answered)
- POST /sessions/{id}/finish -> 202, background evaluation (status EVALUATING)
- GET /sessions/{id}/report -> poll until COMPLETED (score, passed or null, suggested answers, feedback cards)
- GET /sessions (items with answeredCount/totalTurns), GET/DELETE /sessions/{id}, GET /meta/options, GET /meta/llm
- POST /notebook (201 new / 200 existing), GET /notebook?type&q, GET /notebook/stats, DELETE /notebook/{id}
- GET /reviews/due?limit, POST /reviews {itemId, grade, exercise}, POST /reviews/check-sentence {itemId, sentence, spoken}
- POST /reading {level}
- GET /dialogs/topics, GET /dialogs/random?topic=, POST /dialogs/{id}/translate
- GET /dashboard -> streakDays, todayCount, activity[84], notebook stats, inProgress, recentSessions, totalXp, nextLesson
- GET /courses (path with LOCKED/OPEN/DONE, xp, currentLessonId), GET /courses/{courseId}/lessons/{lessonId}, POST .../complete {correct, total} -> xp, accuracy, totalXp, itemsAdded, nextLessonId

## In progress
- Nothing. Version 1 is complete.

## Not verified yet (do these first on the local machine)
- Lessons: the speaking step and role play B with a real microphone (skipped in the Chrome check); lesson screens on a phone.
- Role play and read-aloud with a real microphone; the two-voice playback depends on the English voices installed on the Mac.
- AI-written theory references are not reliable on the 8B model (see above).
- Upgrading an existing DB: run `ALTER TABLE practice_turn DROP CONSTRAINT IF EXISTS practice_turn_stage_check;` once (done on Quang's machine 2026-12-12).
- Mobile layout (sidebar as top bar) was only built, not looked at on a phone.
- In a real browser: setup per mode, feedback card + ☆ Save, listen & repeat, live mode with conversation, write exercise with the mic, read-aloud check with a real mic (notebook / review cloze / reading render were checked).
- Feedback quality with a stronger model (qwen3:14b or Groq gpt-oss-120b); llama3.1:8b is weak at pronunciation hints.
- A real Ollama model (qwen3:8b / qwen3:14b / gemma3:12b): question quality in Vietnamese, JSON reliability, speed.
- Real Groq / Gemini / OpenRouter keys (Gemini may need OPENAI_JSON_MODE=false).
- The UI in a real browser (no headless browser in the cloud container), microphone input and read-aloud.

## Next ideas
- Stream questions token by token (SSE) for a faster feel.
- Let the user pick a job description (JD) as extra context.
- Export the report to PDF.
- Login / multi-user if it ever goes beyond local use.

## How to continue on your machine
Open the repo in Claude Code and send the prompt in CONTINUE_PROMPT.md.
