import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';
import { buildPath, COURSE_PARAM, ROUTES } from '../../constants/routes';
import type { LessonResult } from '../../models/course';

/** End of a lesson: accuracy, XP, words added to the notebook, next lesson. */
export function LessonDone({ courseId, result }: { courseId: string; result: LessonResult }) {
  const { t } = useTranslation();
  return (
    <div className="lesson-done">
      <p className="lesson-done__title">{t('learn.doneTitle')}</p>
      <dl className="lesson-done__figures">
        <div><dt>{t('learn.xpEarned')}</dt><dd>+{result.xp}</dd></div>
        <div><dt>{t('learn.accuracy')}</dt><dd>{result.accuracy}%</dd></div>
        <div><dt>{t('learn.addedToNotebook')}</dt><dd>{result.itemsAdded}</dd></div>
      </dl>
      <p className="muted">{t('learn.notebookHint')}</p>
      <div className="lesson-done__actions">
        {result.nextLessonId ? (
          <Link className="lesson-btn lesson-btn--go" to={buildPath(ROUTES.LESSON, { courseId, lessonId: result.nextLessonId })}>
            {t('learn.nextLesson')}
          </Link>
        ) : <p className="lesson-done__title">{t('learn.courseDone')}</p>}
        <Link className="btn btn--ghost btn--large" to={`${ROUTES.LEARN}?${COURSE_PARAM}=${courseId}`}>{t('learn.backToPath')}</Link>
      </div>
    </div>
  );
}
