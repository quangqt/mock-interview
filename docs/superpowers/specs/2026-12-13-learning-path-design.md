# Learning path (Duolingo-style lessons) - design

Date: 2026-12-13. Status: built 2026-12-13 (approved by Quang: "ok làm đi").

## Intent
Quang finds the conversation and interview practice screens not pleasant to use: small text, several things
on one screen, a chat/form feel. He wants something like Duolingo: learn vocabulary together with the
conversation sentences that use it, one thing per screen, big and clear. Content: both everyday English and
IT / work English (his words: "làm lộ trình bài học, cả từ vựng hằng ngày lẫn IT").

Goals
- A learning path: courses -> units -> lessons, each lesson a short sequence of big one-task screens.
- Every lesson teaches a few words/phrases and the sentences that use them, ends with a short dialogue.
- Words learnt go to the notebook so the existing spaced review brings them back.
- Bigger, clearer UI for the lesson and for the existing practice session screen.

Non-goals: hearts/lives, leagues, gems, accounts, a lesson editor, audio pronunciation scoring beyond the
existing word-match check.

Anti-goals: lessons that teach wrong English or wrong meanings (so no lesson content written live by the
8B model); a lesson that needs the LLM to be up to run; a lesson longer than ~5 minutes.

## Approaches
- A. **Curated lesson files + exercises built in the browser from them. Picked (Claude's call).** Content
  is written once (by Claude, like the question bank), checked, stored as JSON in the backend resources.
  Exercises are generated from the lesson data, checked locally, instant, work with Ollama off.
- B. AI-generated lessons on demand. Rejected: llama3.1:8b already gets meanings wrong; 10-20 s per lesson.
- C. Curated words, AI-written sentences/dialogues. Rejected: same reliability problem for the part that
  matters most (natural sentences).
The LLM is used only where it already is: optional free-answer checks reuse /reviews/check-sentence.

## Content (Claude's calls)
- Two courses in `backend/src/main/resources/course/`: `daily.json` (Everyday English, A2-B1) and
  `it.json` (English for IT work, B1, includes job-interview language).
- Each course: 6 units x 3 lessons = 18 lessons; each lesson 4-5 items (word or phrase) + 3 sentences
  + 1 mini dialogue of 4-6 lines. About 180 items in total.
- Item: id, text, type (VOCABULARY / PHRASE), meaning {en, vi}, example sentence {en, vi}. No IPA (dropped: the listen and slow-listen buttons cover pronunciation, and hand-written IPA risks errors).
- Sentence: {en, vi}, used for arrange / listen exercises. Dialogue line: speaker A/B, {en, vi}.
- Daily units (draft): greetings & small talk, food & ordering, shopping & money, directions & transport,
  health & feelings, plans & invitations.
  IT units (draft): daily standup, bugs & fixing, code review & PRs, meetings & estimates,
  deploy & incidents, job interview (introduce yourself, strengths, salary, questions to ask).
- A JSON test checks structure (ids unique, every item used in at least one sentence or example, vi present).

## Lesson flow (Claude's calls)
About 12-15 screens, built by `lessonBuilder` (pure TS, unit-tested):
1. New item card for each item: big word, listen + slower button, Vietnamese meaning, example + translation.
2. Practice screens, mixed: choose the meaning (4 options), choose the English word for a Vietnamese
   meaning, listen and choose, arrange word tiles into the sentence (with 2-3 distractor tiles),
   type what you hear, fill the gap in the example, say the sentence (mic, existing word-match check;
   skippable "can't speak now").
3. Mini dialogue: listen to it line by line with translation, then play role B (say or type your lines).
- Wrong answers are queued again at the end of the lesson (Duolingo style), no lives.
- Bottom check bar: "Check" -> green "Correct!" or red with the right answer -> "Continue". Keys: 1-4
  pick, Enter check/continue.
- End screen: accuracy %, XP earned (10 + 1 per correct first try), items added to notebook, "Next lesson".

## Progress (Claude's calls)
- Entity `lesson_completion`, one row per finished run: courseId, lessonId, correct, total, xp,
  createdAt. DONE = at least one row; best accuracy = max; total XP = sum; each row counts as activity.
- Unlock: a lesson opens when the previous one in the course is done; completed lessons can be replayed.
- On completion, each item is saved to the notebook (existing unique key, so repeats are no-ops) with
  source "lesson"; dashboard streak and activity count completed lessons; total XP shown on dashboard.

## API (base /api/v1)
- GET /courses -> courses with units, lessons (title EN/VI), state LOCKED / OPEN / DONE, totals.
- GET /courses/{courseId}/lessons/{lessonId} -> full lesson content (locked lessons are still served:
  locking is a UI guide only, personal app).
- POST /courses/{courseId}/lessons/{lessonId}/complete {correct, total} -> xp, accuracy, notebook items added,
  next lesson id.

## UI (Claude's calls)
- Sidebar: new first entry "Học" / "Learn" (`/learn`); dashboard top action becomes "Continue lesson".
- `/learn`: course switch (Everyday / IT), the path as big round lesson nodes going down in a gentle zigzag,
  grouped under unit headings; done nodes filled green, current node purple with "Start", locked grey.
- `/learn/:course/:lesson`: focus mode, no sidebar; top: close (X) + progress bar; centre column max 640px;
  prompt 28px, words on cards 22px, buttons 56px tall, full-width bottom bar. Keeps the "vở ô li" palette.
- Practice session screen (conversation / interview) gets the same big treatment: one AI message at a time
  at 22px, larger answer box and mic button, bottom action bar, earlier turns folded.
- Base font for the app goes 16 -> 17px.

## Left to the builder
Exact copy, component split, animation (one: the check bar sliding up), exercise mix ratios.
