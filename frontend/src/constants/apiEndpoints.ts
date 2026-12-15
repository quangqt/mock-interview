export const API_ENDPOINTS = {
  SESSIONS: '/api/v1/sessions',
  SESSION: (id: string) => `/api/v1/sessions/${id}`,
  START: (id: string) => `/api/v1/sessions/${id}/start`,
  ANSWER: (id: string) => `/api/v1/sessions/${id}/answer`,
  FINISH: (id: string) => `/api/v1/sessions/${id}/finish`,
  REPORT: (id: string) => `/api/v1/sessions/${id}/report`,
  NOTEBOOK: '/api/v1/notebook',
  NOTEBOOK_ITEM: (id: string) => `/api/v1/notebook/${id}`,
  NOTEBOOK_STATS: '/api/v1/notebook/stats',
  REVIEWS: '/api/v1/reviews',
  REVIEWS_DUE: '/api/v1/reviews/due',
  CHECK_SENTENCE: '/api/v1/reviews/check-sentence',
  READING: '/api/v1/reading',
  DASHBOARD: '/api/v1/dashboard',
  DIALOG_TOPICS: '/api/v1/dialogs/topics',
  DIALOG_RANDOM: '/api/v1/dialogs/random',
  DIALOG_TRANSLATE: (id: string) => `/api/v1/dialogs/${id}/translate`,
  COURSES: '/api/v1/courses',
  LESSON: (courseId: string, lessonId: string) => `/api/v1/courses/${courseId}/lessons/${lessonId}`,
  LESSON_COMPLETE: (courseId: string, lessonId: string) => `/api/v1/courses/${courseId}/lessons/${lessonId}/complete`,
  OPTIONS: '/api/v1/meta/options',
  LLM_STATUS: '/api/v1/meta/llm',
} as const;

export const MULTIPART_FIELDS = {
  PAYLOAD: 'payload',
  FILE: 'file',
} as const;

export const HTTP_HEADERS = {
  ACCEPT_LANGUAGE: 'Accept-Language',
} as const;

export const CONTENT_TYPES = {
  JSON: 'application/json',
} as const;
