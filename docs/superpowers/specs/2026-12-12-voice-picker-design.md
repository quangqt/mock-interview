# Voice picker for read-aloud - design (small change)

## Intent
Interviews in Vietnamese are read aloud with an English voice. QuestionCard sets `utterance.lang = 'vi-VN'` but never
sets `utterance.voice`, so when Chrome finds no matching voice it falls back to the default (English) voice.
Quang wants every voice on the machine listed so the user can pick the interviewer's voice.

## Goals
- List all voices from `speechSynthesis.getVoices()` (loaded async: listen to `voiceschanged`).
- Picker shows voices for the interview's language first/only (filter by lang prefix `vi` / `en`), with a "preview" button.
- One remembered voice per interview language (EN, VI). No choice yet -> first voice matching the language.
- Speech rate slider (0.6-1.4, default 1.0), shared by all languages.
- No voice for the language -> visible warning + how to install one on macOS (System Settings -> Accessibility ->
  Spoken Content -> System Voice -> Manage Voices; Vietnamese "Linh"), instead of silently using an English voice.
- Settings in localStorage alongside the existing call settings; changeable mid-interview; EN + VI texts.

## Non-goals
- No backend change, no paid TTS. No per-question voice. The future practice modes will reuse this later.

## Approaches
- A (picked): extend the existing `CallSettings` (localStorage `mi.callSettings`) with `voices: {EN?, VI?}` (voiceURI)
  and `rate`; voice controls live in `CallSettingsBar`. Reuses normalize/parse + tests.
- B: separate `useVoiceSettings` store. Rejected: a second storage key and settings bar for the same "practice
  preferences"; no benefit now.

## Builder notes
- Store `voiceURI` (stable id); if the stored voice disappears (other machine), fall back to first matching voice.
- `useSpeechSynthesis.speak` takes an optional voice + rate; QuestionCard resolves them from settings.
