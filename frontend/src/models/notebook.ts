import type { EnglishLevel, ExerciseType, NotebookItemType, ReviewGrade } from '../constants/enums';

export interface SaveNotebookItemRequest {
  type: NotebookItemType;
  text: string;
  wrongForm?: string | null;
  meaning?: string | null;
  example?: string | null;
  sourceSentence?: string | null;
  sessionId?: string | null;
  turnId?: string | null;
}

export interface NotebookItem {
  id: string;
  type: NotebookItemType;
  text: string;
  wrongForm?: string | null;
  meaning?: string | null;
  example?: string | null;
  sourceSentence?: string | null;
  sourceSessionId?: string | null;
  box: number;
  mastered: boolean;
  dueAt: string;
  reviewCount: number;
  lapses: number;
  createdAt: string;
}

export interface NotebookStats {
  total: number;
  due: number;
  mastered: number;
  byType: Record<NotebookItemType, number>;
}

export interface ReviewRequest {
  itemId: string;
  exercise: ExerciseType;
  grade: ReviewGrade;
}

export interface SentenceCheck {
  correct: boolean;
  score: number;
  corrected: string;
  feedback: string;
  suggestedGrade: ReviewGrade;
}

export interface ReadingRequest {
  level: EnglishLevel;
}

export interface Reading {
  title: string;
  passage: string;
  translation?: string | null;
  items: NotebookItem[];
}
