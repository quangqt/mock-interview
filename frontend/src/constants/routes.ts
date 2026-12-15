export const ROUTES = {
  HOME: '/',
  PRACTICE: '/practice/new',
  SESSION: '/sessions/:id',
  REPORT: '/sessions/:id/report',
  HISTORY: '/history',
  NOTEBOOK: '/notebook',
  REVIEW: '/review',
  READING: '/reading',
  DIALOGS: '/dialogs',
  LEARN: '/learn',
  LESSON: '/learn/:courseId/:lessonId',
} as const;

/** Query parameter that selects the course on the learning path. */
export const COURSE_PARAM = 'course';

/** Query parameter that preselects the practice mode on the setup screen. */
export const MODE_PARAM = 'mode';

export const buildPath = (route: string, params: Record<string, string>): string =>
  Object.entries(params).reduce((path, [key, value]) => path.replace(`:${key}`, value), route);
