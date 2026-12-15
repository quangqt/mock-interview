import type { EnglishLevel, ProgrammingLanguage, HighlightType, LanguageCode, PracticeMode, Seniority, SessionStatus, TechnicalVerdict, TurnStage } from '../constants/enums';

export interface CreateSessionRequest {
  mode: PracticeMode;
  candidateName?: string;
  targetRole?: string;
  seniority?: Seniority;
  focus?: string;
  topic?: string;
  language: LanguageCode;
  showTranslation: boolean;
  languageFeedback: boolean;
  feedbackLanguage: LanguageCode;
  level: EnglishLevel;
  totalTurns: number;
  experienceNote?: string;
  /** null = a general interview without a programming-language focus. */
  programmingLanguage?: ProgrammingLanguage | null;
}

export interface Mistake {
  original: string;
  correction: string;
  explanation?: string | null;
}

export interface Highlight {
  type?: HighlightType | null;
  text: string;
  meaning?: string | null;
  example?: string | null;
}

export interface PronunciationHint {
  heard: string;
  meant: string;
  tip?: string | null;
}

/** English feedback card of one answer. */
export interface LanguageFeedback {
  score?: number | null;
  corrected?: string | null;
  natural?: string | null;
  mistakes?: Mistake[] | null;
  highlights?: Highlight[] | null;
  pronunciationHints?: PronunciationHint[] | null;
}

export interface Turn {
  id: string;
  order: number;
  stage: TurnStage;
  message: string;
  messageTranslation?: string | null;
  answer?: string | null;
  spoken: boolean;
  languageFeedback?: LanguageFeedback | null;
}

export interface Session {
  id: string;
  mode: PracticeMode;
  status: SessionStatus;
  title?: string | null;
  candidateName?: string | null;
  targetRole?: string | null;
  seniority?: Seniority | null;
  focus?: string | null;
  topic?: string | null;
  language: LanguageCode;
  showTranslation: boolean;
  languageFeedback: boolean;
  feedbackLanguage: LanguageCode;
  level: EnglishLevel;
  cvFileName?: string | null;
  totalTurns: number;
  answeredCount: number;
  readyToFinish: boolean;
  currentTurn?: Turn | null;
  history: Turn[];
  createdAt: string;
}

export interface TurnReview {
  order: number;
  stage: TurnStage;
  message: string;
  messageTranslation?: string | null;
  answer?: string | null;
  spoken: boolean;
  score?: number | null;
  feedback?: string | null;
  suggestedAnswer?: string | null;
  suggestedAnswerTranslation?: string | null;
  languageFeedback?: LanguageFeedback | null;
  /** Key points of a correct answer (curated bank questions only). */
  keyPoints: string[];
  technical: TechnicalReview | null;
}

/** A wrong statement in the answer and what is actually true. */
export interface TechnicalMistake {
  claim: string;
  correction: string;
}

/** Technical check of a theory answer; curated = correct answer from the question bank (official docs). */
export interface TechnicalReview {
  verdict: TechnicalVerdict | null;
  mistakes: TechnicalMistake[];
  correctAnswer: string | null;
  correctAnswerTranslation: string | null;
  sources: string[];
  curated: boolean;
}

export interface Report {
  id: string;
  mode: PracticeMode;
  status: SessionStatus;
  title?: string | null;
  candidateName?: string | null;
  seniority?: Seniority | null;
  language: LanguageCode;
  level: EnglishLevel;
  overallScore?: number | null;
  /** null for modes without pass/fail (conversation). */
  passed?: boolean | null;
  passThreshold: number;
  summary?: string | null;
  strengths: string[];
  improvements: string[];
  turns: TurnReview[];
  createdAt: string;
}

export interface SessionListItem {
  id: string;
  mode: PracticeMode;
  title?: string | null;
  language: LanguageCode;
  status: SessionStatus;
  overallScore?: number | null;
  passed?: boolean | null;
  answeredCount: number;
  totalTurns: number;
  createdAt: string;
}
