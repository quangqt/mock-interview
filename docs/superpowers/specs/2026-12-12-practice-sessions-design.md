# Practice sessions (project 1 of 3) - design

Date: 2026-12-12. Status: approved to build ("ok lam di").

## Intent
Quang wants one app for three kinds of practice, not just the CV mock interview:
1. CV mock interview (exists today).
2. Daily English conversation with the AI.
3. Domain interview practice in English (role + tech stack, no CV needed).

In the English practice modes, every answer gets a feedback card: mistakes marked, a corrected
sentence, a more natural sentence, highlighted grammar structures / vocabulary / phrases to learn, and
pronunciation hints from words the browser speech recognition probably misheard.

Why (Quang): improve English reading and speaking, and get better at interviews. So speaking gets
priority in the card: the natural sentence has a listen button for shadowing, and pronunciation hints
are shown whenever the answer came from the mic. Reading practice is project 2.

Projects 2 (notebook + reading/writing + spaced review) and 3 (UI revamp + dashboard) come later and
build on this one. Out of scope here: saving items to a notebook, new visual design.

## Approaches (decided in conversation)
- A. One unified `practice_session` / `practice_turn` model with a `mode` column, mode settings in
  JSON, one strategy per mode. **Picked**: one flow, history and later the dashboard see every mode.
  Old interview data is dropped (local use only).
- B. Keep interview tables, add separate conversation tables. Rejected: two near-identical flows,
  history merged from two sources, against "để chung".

## Decisions
- Modes: `CV_INTERVIEW`, `DOMAIN_INTERVIEW`, `DAILY_CONVERSATION`.
- DB: `practice_session` (common columns + `context` JSON text: candidate name, role, seniority,
  focus, CV file/text, experience, topic) and `practice_turn` (AI message, translation, answer, spoken
  flag, score, feedback, suggested answer, `language_feedback` JSON text). Old `interview_*` tables are
  no longer used (Hibernate `update` does not drop them; README says how to drop them).
- Explanation language (proposed earlier, my call since unanswered): Vietnamese by default, switchable
  to English per session (`feedbackLanguage`). Corrected / natural / example sentences stay English.
- English practice modes are always in English. The CV interview keeps EN/VI and gets an optional
  "correct my English after each answer" switch (only when the interview language is English).
- English level (CEFR A2, B1, B2, C1) per session, used by the tutor prompts.
- Per-turn feedback is generated while answering, in parallel with the next AI message (two LLM calls
  on virtual threads), so the user sees the card together with the next question.
- Pronunciation: free approach only. The answer carries `spoken=true` when it came from the mic; the
  reviewer then guesses words that were probably misheard and gives a tip. No audio scoring.
- Highlights must be copied word-for-word from the natural sentence or the AI message, so the UI can
  mark them in place.
- End of session: interview modes keep today's evaluation (score per answer, suggested answers,
  summary, pass/fail). Conversation mode: overall score = average language score, summary with
  strengths and what to practise, no pass/fail.
- API moves to `/api/v1/sessions` (same verbs as before: create, start, answer, finish, report, list,
  get, delete). Create stays multipart; the file part is required only for CV_INTERVIEW.

## Strategy
`ModePolicy` (policy package), one bean per mode, picked by `ModePolicyFactory`:
- `nextStage(session)`: CV = OPENING then CV_DEEP_DIVE / FOLLOW_UP; domain = OPENING then
  DOMAIN_QUESTION / FOLLOW_UP; conversation = always CONVERSATION.
- `nextTurn(session, stage)`: asks the gateway for the next AI message.
- `scoresTurns()`: interview modes true, conversation false.
- `requiresCv()`, `forcesLanguageFeedback()`.

## Left to the builder
Exact prompt wording, topic presets in the setup form, component split, CSS details.
