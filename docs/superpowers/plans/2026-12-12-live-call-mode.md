# Live call mode + hide text Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Let the user hide question text and run the interview as a hands-free voice loop, with settings they control.

**Architecture:** Frontend only. Settings are a small typed object persisted in localStorage (pure utils + `useCallSettings` hook). The live loop is driven by props: QuestionCard auto-speaks and reports when done, AnswerBox then auto-starts the mic and submits by button/Space or after a silence timer.

**Tech Stack:** React 18 + TS + Vite, react-i18next, vitest (node env, no DOM testing lib: test pure utils only).

**Spec:** `docs/superpowers/specs/2026-12-12-live-call-mode-design.md`

## Global Constraints
- No backend changes.
- Silence timeout: min 3 s, max 15 s, default 5 s.
- Every new user-facing string in BOTH `en.json` and `vi.json`; limits/defaults/keys in `src/constants`.
- Functions <= ~25 lines; layer-by-folder structure (constants / models / utils / hooks / components).
- Never auto-submit an empty answer.

## Review Focus
- Corrupt or old localStorage value -> settings fall back to defaults, app does not crash (test in Task 1).
- Out-of-range / non-number silence seconds -> clamped to 3..15 (test in Task 1).
- User keeps talking past the timeout -> timer resets on every recognition result (interim results on in live mode).
- Space pressed while typing in the textarea -> types a space, does not submit.
- Mic error during live loop -> loop stops, error shown, user can press Speak manually.

---

### Task 1: Settings model, constants, persistence

**Files:**
- Modify: `src/constants/enums.ts`, `src/constants/appConstants.ts`, `src/constants/storageKeys.ts`
- Create: `src/models/callSettings.ts`, `src/utils/callSettings.ts`, `src/utils/callSettings.test.ts`

**Interfaces:**
- Produces: `CallMode = { NORMAL, LIVE }`, `SubmitMode = { MANUAL, SILENCE }` (enums.ts);
  `CALL_SETTINGS_LIMITS = { SILENCE_MIN_SECONDS: 3, SILENCE_MAX_SECONDS: 15, SILENCE_DEFAULT_SECONDS: 5 }`;
  `STORAGE_KEYS.CALL_SETTINGS = 'mi.callSettings'`;
  `interface CallSettings { hideText: boolean; mode: CallMode; submitMode: SubmitMode; silenceSeconds: number }`;
  `DEFAULT_CALL_SETTINGS` (false, NORMAL, MANUAL, 5);
  `normalizeCallSettings(raw: unknown): CallSettings`, `parseCallSettings(json: string | null): CallSettings`.

- [ ] Step 1: tests `callSettings.test.ts`: null/invalid JSON -> defaults; `{silenceSeconds: 1}` -> 3; `{silenceSeconds: 99}` -> 15; `{silenceSeconds: 'x'}` -> 5; unknown mode -> NORMAL; valid object round-trips unchanged.
- [ ] Step 2: `npm test` -> FAIL (module missing).
- [ ] Step 3: implement.
- [ ] Step 4: `npm test` -> PASS.

### Task 2: Speech hooks support the loop

**Files:** Modify `src/hooks/useSpeechSynthesis.ts`, `src/hooks/useSpeechRecognition.ts`; Create `src/hooks/useCallSettings.ts`, `src/hooks/useSilenceTimer.ts`

**Interfaces:**
- `speak(text: string, lang: string, onDone?: () => void)`: onDone fires on end or error (not on cancel).
- `useSpeechRecognition(onText, options?: { interim?: boolean; onActivity?: () => void })`: with interim, final text still goes to onText only; every result (interim or final) calls onActivity.
- `useCallSettings(): { settings: CallSettings; update: (patch: Partial<CallSettings>) => void }`, persisted via `parseCallSettings` + `STORAGE_KEYS.CALL_SETTINGS`.
- `useSilenceTimer(active: boolean, seconds: number, onTimeout: () => void): { reset: () => void }`.

- [ ] Step 1: implement; `npm run build` passes.

### Task 3: UI: settings bar, hidden question, live answer box

**Files:** Create `src/components/CallSettingsBar.tsx`; Modify `src/components/QuestionCard.tsx`, `src/components/AnswerBox.tsx`, `src/screens/InterviewScreen.tsx`, `src/styles/*.css`, `src/i18n/locales/en.json`, `vi.json`

**Interfaces:**
- `CallSettingsBar({ settings, onChange })`: hide-text checkbox, mode select, submit-mode select, silence number input (only when SILENCE).
- `QuestionCard({ turn, language, hideText, autoSpeak, onSpoken })`: hidden -> placeholder + "Show text" (per question, local state) + Replay; autoSpeak -> speak on mount, call onSpoken when done (also call it if TTS unsupported).
- `AnswerBox` new props `live: boolean`, `autoListen: boolean`, `submitMode`, `silenceSeconds`: live + autoListen -> start mic; MANUAL -> "Done" button + Space (ignored when focus is in textarea/input/select); SILENCE -> submit via `useSilenceTimer` when text non-empty, show countdown hint.
- InterviewScreen keeps `questionSpoken` state per current question id; `autoListen = live && questionSpoken`.

- [ ] Step 1: implement; i18n keys under `interview.call.*` in both files.
- [ ] Step 2: `npm run build` and `npm test` green.
- [ ] Step 3: update PROGRESS.md.
