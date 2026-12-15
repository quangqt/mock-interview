import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';
import { LessonState } from '../../constants/enums';
import { buildPath, ROUTES } from '../../constants/routes';
import type { CourseSummary, LessonSummary } from '../../models/course';
import { bilingual } from '../../utils/bilingual';

/** Horizontal offsets (px) that make the path wind gently down the page. */
const WIND = [0, 56, 84, 56, 0, -56, -84, -56];

/** The course as a winding path of lesson stops, grouped by unit. */
export function LessonPath({ course }: { course: CourseSummary }) {
  const { t, i18n } = useTranslation();
  let index = 0;
  return (
    <div className="path">
      {course.units.map((unit, u) => (
        <section key={unit.id} className="path__unit">
          <header className="path__unit-head">
            <span className="path__unit-number">{t('learn.unit', { number: u + 1 })}</span>
            <h2 className="path__unit-title">{bilingual(unit.title, i18n.language)}</h2>
          </header>
          <ol className="path__stops">
            {unit.lessons.map((lesson) => (
              <PathStop key={lesson.id} courseId={course.id} lesson={lesson} offset={WIND[index++ % WIND.length]}
                current={lesson.id === course.currentLessonId} />
            ))}
          </ol>
        </section>
      ))}
    </div>
  );
}

function PathStop({ courseId, lesson, offset, current }: { courseId: string; lesson: LessonSummary; offset: number; current: boolean }) {
  const { t, i18n } = useTranslation();
  const title = bilingual(lesson.title, i18n.language);
  const locked = lesson.state === LessonState.LOCKED;
  const to = buildPath(ROUTES.LESSON, { courseId, lessonId: lesson.id });
  const mark = lesson.state === LessonState.DONE ? '✓' : locked ? '' : '★';
  const label = `${title}: ${t(`learn.state.${lesson.state}`)}`;
  return (
    <li className="path__stop" style={{ transform: `translateX(${offset}px)` }}>
      {locked ? (
        <span className="stop stop--locked" aria-label={label}><span className="stop__mark" aria-hidden="true">{mark}</span></span>
      ) : (
        <Link className={`stop stop--${lesson.state.toLowerCase()} ${current ? 'stop--current' : ''}`} to={to} aria-label={label}>
          <span className="stop__mark" aria-hidden="true">{mark}</span>
        </Link>
      )}
      <span className="path__stop-label">
        {current && <span className="path__start">{t('learn.start')}</span>}
        <span className={locked ? 'muted' : ''}>{title}</span>
        {lesson.bestAccuracy !== null && <span className="muted small">{t('learn.best', { value: lesson.bestAccuracy })}</span>}
      </span>
    </li>
  );
}
