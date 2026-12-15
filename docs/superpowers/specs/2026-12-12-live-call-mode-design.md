# Live call mode + hide text - design (small change)

## Intent
Real interviews are online calls with no text on screen. Let the user practise that way: hide the question text,
and run the interview as a hands-free voice loop.

## Goals
- Toggle: hide question + translation (reveal on demand per question, replay audio).
- Mode: Normal (today) / Live call.
- Live call loop: new question -> auto read aloud (speechSynthesis) -> auto start mic -> submit -> "thinking" -> next.
- Submit mode chosen by user: "Done" button (or Space) / auto-submit after silence (3-15 s, default 5). Never auto-submit empty.
- Settings changeable mid-interview, remembered in localStorage.
- EN + VI texts; limits/defaults in constants.

## Non-goals
- No backend changes. No premium TTS voices. No barge-in (interrupting the AI while it speaks).

## Approaches
- A (picked): frontend-only settings in localStorage, edited in a settings bar on the interview screen. Changeable mid-call, remembered.
- B: chosen on Setup and stored per interview in the backend. Rejected: practice preference, not interview data; harder to change mid-call; more code.

## Builder notes
- Answer box still shows the recognised text in live mode (to verify the mic works).
- Silence timer restarts on every recognition result (use interimResults in live mode so speech in progress resets it).
- Mic errors from the existing speech error display still apply; on error the loop stops and waits for the user.
