import { APP_CONSTANTS } from '../constants/appConstants';

export const formatDateTime = (iso: string, locale: string): string =>
  new Date(iso).toLocaleString(locale, { dateStyle: 'medium', timeStyle: 'short' });

export type ScoreLevel = 'good' | 'ok' | 'low';

export const scoreLevel = (score: number): ScoreLevel => {
  if (score >= APP_CONSTANTS.SCORE_GOOD) return 'good';
  if (score >= APP_CONSTANTS.SCORE_OK) return 'ok';
  return 'low';
};

export const progressPercent = (done: number, total: number): number =>
  total <= 0 ? 0 : Math.min(APP_CONSTANTS.PERCENT, Math.round((done / total) * APP_CONSTANTS.PERCENT));

export const fileSizeMb = (file: File): number => file.size / APP_CONSTANTS.BYTES_PER_MB;

export const hasAcceptedExtension = (fileName: string, extensions: readonly string[]): boolean =>
  extensions.some((ext) => fileName.toLowerCase().endsWith(ext));
