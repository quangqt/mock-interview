import { API_ENDPOINTS } from '../constants/apiEndpoints';
import type { CourseSummary, LessonDetail, LessonResult } from '../models/course';
import { BaseApi } from './BaseApi';

class CourseApi extends BaseApi {
  constructor() {
    super();
  }

  list(): Promise<CourseSummary[]> {
    return this.get<CourseSummary[]>(API_ENDPOINTS.COURSES);
  }

  lesson(courseId: string, lessonId: string): Promise<LessonDetail> {
    return this.get<LessonDetail>(API_ENDPOINTS.LESSON(courseId, lessonId));
  }

  /** correct = exercises right on the first try, total = exercises answered (skipped ones left out). */
  complete(courseId: string, lessonId: string, correct: number, total: number): Promise<LessonResult> {
    return this.post<LessonResult>(API_ENDPOINTS.LESSON_COMPLETE(courseId, lessonId), { correct, total });
  }
}

export const courseApi = new CourseApi();
