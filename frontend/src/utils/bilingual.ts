import type { Bilingual } from '../models/course';

/** The Vietnamese text when the UI is in Vietnamese, else English. */
export const bilingual = (text: Bilingual, uiLanguage: string): string => (uiLanguage.startsWith('vi') ? text.vi : text.en);
