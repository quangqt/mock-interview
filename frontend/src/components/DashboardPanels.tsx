import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';
import { PracticeMode } from '../constants/enums';
import { buildPath, MODE_PARAM, ROUTES } from '../constants/routes';
import type { Dashboard } from '../models/dashboard';
import type { SessionListItem } from '../models/session';
import { bilingual } from '../utils/bilingual';
import { scoreLevel } from '../utils/format';
import { sessionPath } from '../utils/sessionPath';

/** What to do now, written like the teacher's note at the top of the page. */
export function TodayPanel({ data }: { data: Dashboard }) {
  const { t, i18n } = useTranslation();
  const due = data.notebook.due;
  const session = data.inProgress;
  const lesson = data.nextLesson;
  const idle = due === 0 && !session;
  return (
    <section className="panel today">
      <p className="today__note">{idle ? t('dashboard.noteIdle') : t('dashboard.noteBusy', { count: due })}</p>
      <div className="today__actions">
        {lesson && (
          <Link className="lesson-btn lesson-btn--go" to={buildPath(ROUTES.LESSON, { courseId: lesson.courseId, lessonId: lesson.lessonId })}>
            {t('dashboard.nextLesson', { title: bilingual(lesson.title, i18n.language) })}
          </Link>
        )}
        {due > 0 && <Link className="btn btn--primary" to={ROUTES.REVIEW}>{t('dashboard.reviewNow', { count: due })}</Link>}
        {session && (
          <Link className="btn btn--ghost" to={sessionPath(session)}>
            {t('dashboard.continue', { title: session.title ?? t(`enum.mode.${session.mode}`), done: session.answeredCount, total: session.totalTurns })}
          </Link>
        )}
        {idle && !lesson && <Link className="btn btn--primary" to={ROUTES.READING}>{t('dashboard.readSomething')}</Link>}
      </div>
    </section>
  );
}

export function StreakPanel({ streak, today, xp }: { streak: number; today: number; xp: number }) {
  const { t } = useTranslation();
  return (
    <section className="panel streak">
      <span className="streak__number">{streak}</span>
      <span className="streak__label">{t('dashboard.streak', { count: streak })}</span>
      <span className="muted small">{today > 0 ? t('dashboard.todayCount', { count: today }) : t('dashboard.todayNone')}</span>
      <span className="streak__xp">{t('dashboard.xp', { count: xp })}</span>
    </section>
  );
}

export function QuickStart() {
  const { t } = useTranslation();
  return (
    <section className="quick-start" aria-label={t('dashboard.startTitle')}>
      {Object.values(PracticeMode).map((mode) => (
        <Link key={mode} className="quick-start__item" to={`${ROUTES.PRACTICE}?${MODE_PARAM}=${mode}`}>
          <span className="quick-start__title">{t(`enum.mode.${mode}`)}</span>
          <span className="quick-start__desc">{t(`setup.modeDescription.${mode}`)}</span>
        </Link>
      ))}
    </section>
  );
}

export function NotebookPanel({ data }: { data: Dashboard }) {
  const { t } = useTranslation();
  const { total, due, mastered } = data.notebook;
  return (
    <section className="panel">
      <div className="panel__head">
        <h2 className="panel__title">{t('nav.notebook')}</h2>
        <Link className="btn btn--link btn--small" to={ROUTES.NOTEBOOK}>{t('dashboard.openNotebook')}</Link>
      </div>
      {total === 0 ? <p className="muted">{t('dashboard.notebookEmpty')}</p> : (
        <dl className="figures">
          <div><dt>{t('notebook.stats.total')}</dt><dd>{total}</dd></div>
          <div><dt>{t('notebook.stats.due')}</dt><dd className={due > 0 ? 'figures__due' : ''}>{due}</dd></div>
          <div><dt>{t('notebook.stats.mastered')}</dt><dd className="figures__mastered">{mastered}</dd></div>
        </dl>
      )}
    </section>
  );
}

export function RecentPanel({ sessions }: { sessions: SessionListItem[] }) {
  const { t } = useTranslation();
  return (
    <section className="panel">
      <div className="panel__head">
        <h2 className="panel__title">{t('dashboard.recentTitle')}</h2>
        <Link className="btn btn--link btn--small" to={ROUTES.HISTORY}>{t('dashboard.allSessions')}</Link>
      </div>
      {sessions.length === 0 ? <p className="muted">{t('dashboard.recentEmpty')}</p> : (
        <ul className="recent">
          {sessions.map((s) => (
            <li key={s.id}>
              <Link className="recent__row" to={sessionPath(s)}>
                <span className="recent__text">
                  <span className="recent__title">{s.title ?? t(`enum.mode.${s.mode}`)}</span>
                  <span className="muted small">{t(`enum.mode.${s.mode}`)}</span>
                </span>
                {s.overallScore != null
                  ? <span className={`score-pill score-pill--${scoreLevel(s.overallScore)}`}>{s.overallScore}%</span>
                  : <span className="muted small">{t(`enum.status.${s.status}`)}</span>}
              </Link>
            </li>
          ))}
        </ul>
      )}
    </section>
  );
}
