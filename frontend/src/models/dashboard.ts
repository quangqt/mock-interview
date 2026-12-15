import type { NextLesson } from './course';
import type { NotebookStats } from './notebook';
import type { SessionListItem } from './session';

export interface ActivityDay {
  /** ISO date (YYYY-MM-DD) in the learner's time zone. */
  date: string;
  count: number;
}

export interface Dashboard {
  streakDays: number;
  todayCount: number;
  activity: ActivityDay[];
  notebook: NotebookStats;
  inProgress?: SessionListItem | null;
  recentSessions: SessionListItem[];
  totalXp: number;
  nextLesson?: NextLesson | null;
}
