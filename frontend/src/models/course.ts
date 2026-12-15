import type { LessonState, NotebookItemType } from '../constants/enums';

export interface Bilingual {
  en: string;
  vi: string;
}

export interface LessonItem {
  id: string;
  text: string;
  type: NotebookItemType;
  meaning: Bilingual;
  example: Bilingual;
}

export interface DialogueLine {
  speaker: 'A' | 'B';
  en: string;
  vi: string;
}

export interface CourseLesson {
  id: string;
  title: Bilingual;
  items: LessonItem[];
  sentences: Bilingual[];
  dialogue: DialogueLine[];
}

export interface LessonSummary {
  id: string;
  title: Bilingual;
  state: LessonState;
  itemCount: number;
  bestAccuracy: number | null;
}

export interface UnitSummary {
  id: string;
  title: Bilingual;
  lessons: LessonSummary[];
}

export interface CourseSummary {
  id: string;
  title: Bilingual;
  description: Bilingual;
  level: string;
  units: UnitSummary[];
  completedLessons: number;
  totalLessons: number;
  xp: number;
  currentLessonId: string | null;
}

export interface LessonDetail {
  courseId: string;
  unitTitle: Bilingual;
  lesson: CourseLesson;
  state: LessonState;
}

export interface LessonResult {
  xp: number;
  accuracy: number;
  totalXp: number;
  itemsAdded: number;
  nextLessonId: string | null;
}

export interface NextLesson {
  courseId: string;
  courseTitle: Bilingual;
  lessonId: string;
  title: Bilingual;
}
