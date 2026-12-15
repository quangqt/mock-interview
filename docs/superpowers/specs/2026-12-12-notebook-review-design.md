# Notebook, reading/writing practice and spaced review (project 2 of 3) - design

Date: 2026-12-12. Status: building ("ok lam tiep di"; Quang handed the how to Claude, calls below are Claude's).

## Intent
Quang practises English to improve reading and speaking and to do better in interviews (project 1 gives a
feedback card after every answer). What the card teaches is lost after the session. Project 2 keeps it:
save grammar / vocabulary / phrases / mistakes to a notebook, practise them by reading and writing, and
bring each item back on a spaced schedule until it sticks.

Non-goals: accounts/multi-user, audio pronunciation scoring, the visual revamp (project 3), import/export.

## Approaches
- A. Notebook items with a simple Leitner box schedule, exercises built from the item itself (cloze from
  its example sentence, write-a-sentence checked by the AI) plus an AI reading passage. **Picked**: cheap
  on a local model (cloze needs no LLM call), easy to understand, enough for a personal tool.
- B. Full SM-2 / FSRS scheduler. Rejected for now: more state and tuning than needed; the scheduler is a
  Strategy (`SchedulingPolicy`) so it can be swapped later.
- C. Generate whole AI exercise sets per review. Rejected: slow on Ollama for every item.

## Decisions (Claude's calls)
- `notebook_item`: type (GRAMMAR, VOCABULARY, PHRASE, MISTAKE), text, wrongForm (mistakes only),
  meaning, example, sourceSentence, source session/turn id, normalized text (unique, so saving twice
  returns the existing item), box (0-6), dueAt, reviewCount, lapses, lastReviewedAt.
  For a mistake: text = correction, wrongForm = original, meaning = explanation.
- `review_log`: item, exercise (CLOZE, WRITE_SENTENCE), grade (AGAIN, HARD, GOOD, EASY), reviewedAt.
- Leitner schedule: intervals by box 0,1,3,7,14,30,60 days. AGAIN -> box 0, due in 10 minutes;
  HARD -> same box, half the interval (min 1 day); GOOD -> box+1; EASY -> box+2. Box >= 5 = mastered.
  New items are due immediately.
- Exercises in the review screen, chosen by the frontend per item: CLOZE when the item text appears in its
  example or source sentence (checked locally, then self-grade with a suggested grade), otherwise
  WRITE_SENTENCE (type or speak a sentence using the item; the AI says if the usage is correct, gives a
  corrected sentence and a short explanation, and a suggested grade).
- Reading: the AI writes a short passage (80-150 words, at the chosen level) that uses up to 6 notebook
  items (due first, then most recent) word for word; the UI highlights them, can read it aloud, and has a
  "read aloud" check: the mic transcript is compared word by word with the passage, missed words are
  marked and an accuracy % is shown (speaking + reading practice, no LLM call). Passages are not stored.
- Explanation language of AI checks = the UI language (Accept-Language), so Vietnamese UI gets
  Vietnamese explanations.
- Save buttons on every highlight and mistake in the feedback card (session and report screens).
- Navigation: Notebook, Review (with due count), Reading.

## API (base /api/v1)
- POST /notebook {type, text, wrongForm?, meaning?, example?, sourceSentence?, sessionId?, turnId?} -> 201 new or 200 existing
- GET /notebook?type=&q= ; DELETE /notebook/{id} ; GET /notebook/stats -> {total, due, mastered, byType}
- GET /reviews/due?limit= ; POST /reviews {itemId, exercise, grade} -> updated item
- POST /reviews/check-sentence {itemId, sentence, spoken} -> {correct, score, corrected, feedback, suggestedGrade}
- POST /reading {level} -> {title, passage, items[]}

## Left to the builder
Prompt wording, component split, styling within the current CSS.
