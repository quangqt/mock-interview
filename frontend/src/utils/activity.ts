import { DASHBOARD } from '../constants/appConstants';
import type { ActivityDay } from '../models/dashboard';

export type ActivityLevel = 0 | 1 | 2 | 3 | 4;

export interface ActivityCell extends ActivityDay {
  level: ActivityLevel;
}

/** 0 = nothing that day, 4 = a lot (thresholds in DASHBOARD.ACTIVITY_LEVELS). */
export function activityLevel(count: number): ActivityLevel {
  return DASHBOARD.ACTIVITY_LEVELS.filter((min) => count >= min).length as ActivityLevel;
}

/** Monday = 0 ... Sunday = 6, read from an ISO date without time-zone shifts. */
function weekdayIndex(isoDate: string): number {
  const [y, m, d] = isoDate.split('-').map(Number);
  return (new Date(Date.UTC(y, m - 1, d)).getUTCDay() + 6) % 7;
}

/** Splits days into week columns (Monday on top); the first column is padded with nulls. */
export function toWeeks(days: ActivityDay[]): (ActivityCell | null)[][] {
  if (days.length === 0) return [];
  const padding: null[] = Array(weekdayIndex(days[0].date)).fill(null);
  const cells = [...padding, ...days.map((d) => ({ ...d, level: activityLevel(d.count) }))];
  const weeks: (ActivityCell | null)[][] = [];
  for (let i = 0; i < cells.length; i += DASHBOARD.DAYS_PER_WEEK) weeks.push(cells.slice(i, i + DASHBOARD.DAYS_PER_WEEK));
  return weeks;
}

export type DayPart = 'morning' | 'afternoon' | 'evening';

export function dayPart(hour: number): DayPart {
  if (hour < DASHBOARD.AFTERNOON_HOUR) return 'morning';
  return hour < DASHBOARD.EVENING_HOUR ? 'afternoon' : 'evening';
}
