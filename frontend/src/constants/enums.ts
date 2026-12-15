/** Mirrors backend enums. Labels come from i18n (enum.<type>.<value>). */
export const LanguageCode = { EN: 'EN', VI: 'VI' } as const;
export type LanguageCode = (typeof LanguageCode)[keyof typeof LanguageCode];

export const Seniority = { INTERN: 'INTERN', JUNIOR: 'JUNIOR', MIDDLE: 'MIDDLE', SENIOR: 'SENIOR', LEAD: 'LEAD' } as const;
export type Seniority = (typeof Seniority)[keyof typeof Seniority];

export const PracticeMode = { CV_INTERVIEW: 'CV_INTERVIEW', DOMAIN_INTERVIEW: 'DOMAIN_INTERVIEW', DAILY_CONVERSATION: 'DAILY_CONVERSATION' } as const;
export type PracticeMode = (typeof PracticeMode)[keyof typeof PracticeMode];

export const EnglishLevel = { A2: 'A2', B1: 'B1', B2: 'B2', C1: 'C1' } as const;
export type EnglishLevel = (typeof EnglishLevel)[keyof typeof EnglishLevel];

export const HighlightType = { GRAMMAR: 'GRAMMAR', VOCABULARY: 'VOCABULARY', PHRASE: 'PHRASE' } as const;
export type HighlightType = (typeof HighlightType)[keyof typeof HighlightType];

export const NotebookItemType = { GRAMMAR: 'GRAMMAR', VOCABULARY: 'VOCABULARY', PHRASE: 'PHRASE', MISTAKE: 'MISTAKE' } as const;
export type NotebookItemType = (typeof NotebookItemType)[keyof typeof NotebookItemType];

export const ReviewGrade = { AGAIN: 'AGAIN', HARD: 'HARD', GOOD: 'GOOD', EASY: 'EASY' } as const;
export type ReviewGrade = (typeof ReviewGrade)[keyof typeof ReviewGrade];

export const ExerciseType = { CLOZE: 'CLOZE', WRITE_SENTENCE: 'WRITE_SENTENCE' } as const;
export type ExerciseType = (typeof ExerciseType)[keyof typeof ExerciseType];

export const SessionStatus = {
  CREATED: 'CREATED',
  IN_PROGRESS: 'IN_PROGRESS',
  EVALUATING: 'EVALUATING',
  EVALUATION_FAILED: 'EVALUATION_FAILED',
  COMPLETED: 'COMPLETED',
} as const;
export type SessionStatus = (typeof SessionStatus)[keyof typeof SessionStatus];

export const TurnStage = {
  OPENING: 'OPENING',
  CV_DEEP_DIVE: 'CV_DEEP_DIVE',
  DOMAIN_QUESTION: 'DOMAIN_QUESTION',
  FOLLOW_UP: 'FOLLOW_UP',
  CONVERSATION: 'CONVERSATION',
  LANGUAGE_THEORY: 'LANGUAGE_THEORY',
} as const;
export type TurnStage = (typeof TurnStage)[keyof typeof TurnStage];

/** Technical track an interview focuses on: language, framework or QA (backend ProgrammingLanguage; each has a question bank). */
export const ProgrammingLanguage = {
  JAVA: 'JAVA',
  JAVASCRIPT: 'JAVASCRIPT',
  PYTHON: 'PYTHON',
  REACT_NATIVE: 'REACT_NATIVE',
  QA: 'QA',
} as const;
export type ProgrammingLanguage = (typeof ProgrammingLanguage)[keyof typeof ProgrammingLanguage];

/** Topics of the sample dialogues (backend DialogTopic, from DailyDialog). */
export const DialogTopic = {
  ORDINARY_LIFE: 'ORDINARY_LIFE',
  WORK: 'WORK',
  TOURISM: 'TOURISM',
  RELATIONSHIP: 'RELATIONSHIP',
  HEALTH: 'HEALTH',
  FINANCE: 'FINANCE',
  SCHOOL_LIFE: 'SCHOOL_LIFE',
  ATTITUDE_EMOTION: 'ATTITUDE_EMOTION',
  CULTURE_EDUCATION: 'CULTURE_EDUCATION',
  POLITICS: 'POLITICS',
} as const;
export type DialogTopic = (typeof DialogTopic)[keyof typeof DialogTopic];

export const DialogSpeaker = { A: 'A', B: 'B' } as const;
export type DialogSpeaker = (typeof DialogSpeaker)[keyof typeof DialogSpeaker];

/** Topic presets for the daily conversation (labels in i18n setup.topics.<key>). */
export const CONVERSATION_TOPICS = ['coffee', 'smallTalk', 'standup', 'meeting', 'travel', 'restaurant', 'doctor', 'shopping', 'weekend', 'techNews'] as const;

/** BCP-47 tags used by the browser speech APIs. */
export const SPEECH_LOCALES: Record<LanguageCode, string> = { EN: 'en-US', VI: 'vi-VN' };

/** Web Speech API error codes that get their own message; anything else falls back to SPEECH_ERROR_DEFAULT. */
export const SPEECH_ERRORS = ['not-allowed', 'service-not-allowed', 'audio-capture', 'network', 'no-speech', 'language-not-supported'] as const;
export const SPEECH_ERROR_DEFAULT = 'default';
/** Chrome reports this after a few seconds of silence; in live mode the mic simply restarts. */
export const SPEECH_ERROR_NO_SPEECH = 'no-speech';

/** How the interview runs: NORMAL (click to listen / type) or LIVE (hands-free voice loop like an online call). */
export const CallMode = { NORMAL: 'NORMAL', LIVE: 'LIVE' } as const;
export type CallMode = (typeof CallMode)[keyof typeof CallMode];

/** How a spoken answer is sent in live mode: MANUAL (Done button / Space) or SILENCE (after N seconds of silence). */
export const SubmitMode = { MANUAL: 'MANUAL', SILENCE: 'SILENCE' } as const;
export type SubmitMode = (typeof SubmitMode)[keyof typeof SubmitMode];

/** Language prefix of SpeechSynthesisVoice.lang (e.g. "vi-VN", "vi_VN") used to match voices to an interview language. */
export const VOICE_LANG_PREFIXES: Record<LanguageCode, string> = { EN: 'en', VI: 'vi' };

/** i18next language used for texts that must be in the interview language (voice preview sentence). */
export const I18N_LANGUAGES: Record<LanguageCode, string> = { EN: 'en', VI: 'vi' };

/** Is the answer technically right (backend TechnicalVerdict). */
export const TechnicalVerdict = {
  CORRECT: 'CORRECT',
  PARTLY_CORRECT: 'PARTLY_CORRECT',
  INCORRECT: 'INCORRECT',
  NOT_APPLICABLE: 'NOT_APPLICABLE',
} as const;
export type TechnicalVerdict = (typeof TechnicalVerdict)[keyof typeof TechnicalVerdict];

/** Lesson state on the learning path (backend LessonState). */
export const LessonState = { LOCKED: 'LOCKED', OPEN: 'OPEN', DONE: 'DONE' } as const;
export type LessonState = (typeof LessonState)[keyof typeof LessonState];
