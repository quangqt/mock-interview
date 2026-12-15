export const APP_CONSTANTS = {
  REPORT_POLL_INTERVAL_MS: 2000,
  REPORT_POLL_MAX_ATTEMPTS: 450,
  REQUEST_TIMEOUT_MS: 300_000,
  MAX_CV_SIZE_MB: 10,
  BYTES_PER_MB: 1024 * 1024,
  MAX_ANSWER_LENGTH: 8000,
  DEFAULT_QUESTIONS: 8,
  DEFAULT_CONVERSATION_TURNS: 10,
  PERCENT: 100,
  SCORE_GOOD: 70,
  SCORE_OK: 50,
} as const;

export const REVIEW_LIMITS = {
  DUE_BATCH: 20,
  /** Last Leitner box (backend LeitnerSchedulingPolicy); shown as progress "box / max". */
  MAX_BOX: 6,
} as const;

export const DASHBOARD = {
  /** Minimum activity count for calendar shades 1..4 (answers + reviews in a day). */
  ACTIVITY_LEVELS: [1, 5, 15, 30],
  DAYS_PER_WEEK: 7,
  /** Greeting changes at these hours: before noon morning, before 18:00 afternoon, then evening. */
  AFTERNOON_HOUR: 12,
  EVENING_HOUR: 18,
} as const;

export const SUPPORTED_UI_LANGUAGES = ['en', 'vi'] as const;
export type UiLanguage = (typeof SUPPORTED_UI_LANGUAGES)[number];
export const DEFAULT_UI_LANGUAGE: UiLanguage = 'vi';

export const ACCEPTED_CV_EXTENSIONS = ['.pdf', '.docx', '.doc'] as const;

export const CALL_SETTINGS_LIMITS = {
  SILENCE_MIN_SECONDS: 3,
  SILENCE_MAX_SECONDS: 15,
  SILENCE_DEFAULT_SECONDS: 5,
  MS_PER_SECOND: 1000,
} as const;

export const VOICE_RATE_LIMITS = {
  MIN: 0.6,
  MAX: 1.4,
  STEP: 0.1,
  DEFAULT: 1,
} as const;

export const TTS_LIMITS = {
  /** Chrome may drop or hang an utterance spoken right after cancel(); wait this long first. */
  RESTART_DELAY_MS: 150,
  /** No "start" event within this time = the browser's speech engine is stuck. */
  START_TIMEOUT_MS: 4000,
} as const;

export const LESSON = {
  /** Options shown in a multiple-choice step. */
  CHOICES: 4,
  /** Extra word tiles that are not in the sentence. */
  DISTRACTOR_TILES: 3,
  /** Items that also get a "listen and pick" step. */
  LISTEN_PICK_ITEMS: 2,
  /** Share of the sentence the mic must hear for a speaking step to count as right. */
  SPEAK_PASS_PERCENT: 70,
} as const;
