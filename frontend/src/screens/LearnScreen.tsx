import { useTranslation } from 'react-i18next';
import { Link, useSearchParams } from 'react-router-dom';
import { courseApi } from '../api/CourseApi';
import { LessonPath } from '../components/lesson/LessonPath';
import { buildPath, COURSE_PARAM, ROUTES } from '../constants/routes';
import { useLoad } from '../hooks/useLoad';
import { bilingual } from '../utils/bilingual';
import { BaseScreen } from './BaseScreen';

/** The learning path: pick a course, then follow its lessons from top to bottom. */
export function LearnScreen() {
  const { t, i18n } = useTranslation();
  const [params, setParams] = useSearchParams();
  const { data, error, loading, reload } = useLoad(() => courseApi.list(), []);
  const courses = data ?? [];
  const course = courses.find((c) => c.id === params.get(COURSE_PARAM)) ?? courses[0];

  return (
    <BaseScreen title={t('learn.title')} subtitle={t('learn.subtitle')} loading={loading} error={error} onRetry={reload}>
      {course && (
        <div className="learn">
          <div className="course-tabs" role="tablist">
            {courses.map((c) => (
              <button key={c.id} type="button" role="tab" aria-selected={c.id === course.id}
                className={`course-tab ${c.id === course.id ? 'is-active' : ''}`} onClick={() => setParams({ [COURSE_PARAM]: c.id })}>
                <span className="course-tab__title">{bilingual(c.title, i18n.language)}</span>
                <span className="course-tab__meta">{t('learn.courseMeta', { level: c.level, done: c.completedLessons, total: c.totalLessons })}</span>
              </button>
            ))}
          </div>
          <div className="learn__body">
            <LessonPath course={course} />
            <aside className="learn__side">
              <div className="panel learn__xp">
                <span className="learn__xp-number">{course.xp}</span>
                <span>{t('learn.xp')}</span>
              </div>
              <p className="muted">{bilingual(course.description, i18n.language)}</p>
              {course.currentLessonId && (
                <Link className="lesson-btn lesson-btn--go" to={buildPath(ROUTES.LESSON, { courseId: course.id, lessonId: course.currentLessonId })}>
                  {course.completedLessons === 0 ? t('learn.startCourse') : t('learn.continueCourse')}
                </Link>
              )}
            </aside>
          </div>
        </div>
      )}
    </BaseScreen>
  );
}
