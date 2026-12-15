# Programming-language interview + DailyDialog sample dialogs - design

Date: 2026-12-12. Status: built. Asked by Quang:
- "interview những câu hỏi core từ ngôn ngữ của user chọn, chỉ vài 3 câu liên quan đến câu hỏi thực tế,
  cũng phải có câu hỏi lý thuyết liên quan đến ngôn ngữ code"
- earlier: store conversation data and serve sentences from it "để đỡ mất công call ollama"; chose
  DailyDialog (personal use first, its CC BY-NC-SA licence fits).

Decided by Quang (question round): languages Java, JavaScript/TypeScript, Python; theory questions come
from BOTH a curated bank and the AI ("vì nó rất nhiều câu lý thuyết cần hỏi"); applies to both interview
modes; DailyDialog page approved and data.zip download approved.

## Part A - interview on a programming language
- Setup: optional "Programming language" select in CV interview and domain interview. Empty = today's
  behaviour, unchanged.
- Turn plan when a language is chosen (pure function, tested): 1 opening question, then
  `app.interview.practical-questions` (default 3, at most half of the remaining slots so theory stays the majority) real-world questions spread evenly with the last slot
  practical, every other slot is LANGUAGE_THEORY. No follow-ups in this plan, so the practical count
  stays exact. Example 8 questions: opening, theory, theory, practical, theory, practical, theory, practical.
- Theory source alternates: 1st, 3rd, 5th... theory question from the bank, the others written by the AI
  (stage guide LANGUAGE_THEORY + the language's topic list, avoiding what was already asked). When the
  bank has nothing left for this session, the AI writes it.
- Bank: `resources/question-bank/{java,javascript,python}.json`, ~30 questions each written by Claude
  (not copied from sites): id, topic, difficulty 1-3, English + Vietnamese text, key points (English).
  Difficulty by seniority: intern/junior 1-2, middle 1-3, senior/lead 2-3. Among allowed questions not yet
  asked in this session, pick randomly among the least asked across all sessions (count from practice_turn).
- Bank questions are shown with no LLM call (message in the interview language, translation from the
  other language text when translation is on).
- Practical questions (CV_DEEP_DIVE / DOMAIN_QUESTION) are told to be set in real projects with that language.
- Evaluation gets the key points for bank questions ("reference points"), and the model answer for theory
  explains the concept with an example instead of situation-action-result.
- Report shows "Key points" under bank questions so the learner can study them.
- Data: practice_turn gains nullable `bank_question_id`, `reference_points`; session context JSON gains
  `programmingLanguage` (no migration: Hibernate update adds nullable columns).

## Part B - sample dialogs from DailyDialog (no LLM)
- Source: data/dailydialog/data.zip (ConvLab mirror on Hugging Face, 13,118 dialogues, 10 topics,
  turns alternate user/system = A/B). Licence CC BY-NC-SA 4.0: credit shown on the page, personal use.
- Import job: at startup, in the background, if the `sample_dialog` table is empty and the zip exists
  (`app.dialogs.data-path`, default ../data/dailydialog/data.zip), stream the JSON and store dialogues with
  4-12 turns: sample_dialog(topic, source_id, line_count, translated flag) + dialog_line(order, speaker A/B,
  text, translation). Batches of 500 per transaction.
- Page "Sample dialogs" (/dialogs): topic chips, random dialogue of that topic, listen to all (two
  voices), role play (pick A or B: the app speaks the other side, you say your line, scored locally with
  the read-aloud word match, missed words marked), Save line to notebook (PHRASE, example = the line),
  Next dialogue.
- "Translate" calls the LLM once per dialogue and stores the translations; later visits show them free.
- API: GET /dialogs/topics (topic + count), GET /dialogs/random?topic=, POST /dialogs/{id}/translate.

## Notes from building
- Existing databases: Hibernate created a CHECK constraint on practice_turn.stage listing the old enum values;
  schema update does not change it, so LANGUAGE_THEORY inserts failed. Fix once:
  ALTER TABLE practice_turn DROP CONSTRAINT IF EXISTS practice_turn_stage_check; (same issue for any enum
  column that gets a new value later).
- Import result on the real file: 10,711 dialogues kept (4-12 lines), about 50 s in the background.
- A saved whole sentence (dialogue line) is reviewed as a cloze of ~3 words from its middle (Claude's call),
  so review stays offline.

## Left to the builder
Exact wording of bank questions and key points; topic display names (EN/VI); UI details.

## Addendum (same day): checking answers, QA and React Native tracks
Asked by Quang: check whether the answer is technically right, base it on information from the web, and show the
correct answer so the user understands the definition and does not repeat the mistake. Then: add question banks for QC
and React Native.
- Every bank question now carries a reference answer (EN + VI, 3-5 sentences with an example) written by Claude from
  the official docs, plus `sources` (links to those docs). All 194 links were checked to load (HTTP 200).
  The web is consulted when the bank is written, not at runtime: the app stays offline with the local model.
- Evaluation of theory turns (LANGUAGE_THEORY or bank) adds a technical check: verdict (CORRECT / PARTLY_CORRECT /
  INCORRECT), each wrong statement with a correction in the explanation language, judged against the reference answer.
  Verdict falls back to the score (>=80 correct, >=40 partly) when the model gives none. Experience and scenario turns
  get no check (the 8B model invented "mistakes" there).
- AI theory questions: before scoring, a separate call writes a reference answer + key points, then the evaluator
  judges against it. Shown with a warning "written by the AI, check the docs" and the track's docs link.
  Live result on llama3.1:8b: bank questions are checked well; AI-written references can be outdated or wrong
  (it claimed hooks work in class components). Decision (Quang): keep the 1 bank : 1 AI ratio, with the warning label.
- New tracks (enum ProgrammingLanguage keeps its name): REACT_NATIVE (25 questions) and QA (25 questions, ISTQB terms).
  Setup label renamed to "Technical track".
