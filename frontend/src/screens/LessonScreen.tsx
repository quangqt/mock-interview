import { useEffect, useMemo, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Link, useParams } from 'react-router-dom';
import { ApiError } from '../api/ApiError';
import { courseApi } from '../api/CourseApi';
import { ErrorBanner } from '../components/ErrorBanner';
import { Loader } from '../components/Loader';
import { LessonDone } from '../components/lesson/LessonDone';
import { LessonStepView } from '../components/lesson/LessonStepView';
import { CheckBar } from '../components/lesson/CheckBar';
import { COURSE_PARAM, ROUTES } from '../constants/routes';
import { useLessonRun } from '../hooks/useLessonRun';
import { useLoad } from '../hooks/useLoad';
import { useSay } from '../hooks/useSay';
import type { LessonDetail, LessonResult } from '../models/course';
import { bilingual } from '../utils/bilingual';
import { buildLesson, expectedAnswer } from '../utils/lessonBuilder';
import { BaseScreen } from './BaseScreen';

/** A lesson in focus mode: one big task per screen, a progress bar on top, the check bar at the bottom. */
export function LessonScreen() {
  const { courseId = '', lessonId = '' } = useParams();
  const { t, i18n } = useTranslation();
  const { data, error, loading, reload } = useLoad(() => courseApi.lesson(courseId, lessonId), [courseId, lessonId]);
  const title = data ? bilingual(data.lesson.title, i18n.language) : t('learn.title');
  const exit = `${ROUTES.LEARN}?${COURSE_PARAM}=${courseId}`;
  return (
    <BaseScreen title={title} focus loading={loading} error={error} onRetry={reload}>
      {data && <LessonRun key={lessonId} detail={data} exit={exit} />}
      {error && <Link className="btn btn--ghost" to={exit}>{t('learn.backToPath')}</Link>}
    </BaseScreen>
  );
}

function LessonRun({ detail, exit }: { detail: LessonDetail; exit: string }) {
  const { t, i18n } = useTranslation();
  const steps = useMemo(() => buildLesson(detail.lesson), [detail.lesson]);
  const run = useLessonRun(steps);
  const { say, cancel } = useSay();
  const [result, setResult] = useState<LessonResult | null>(null);
  const [saveError, setSaveError] = useState<ApiError | null>(null);

  const save = () => {
    setSaveError(null);
    courseApi.complete(detail.courseId, detail.lesson.id, run.correct, Math.max(run.total, 1))
      .then(setResult).catch((e) => setSaveError(e instanceof ApiError ? e : new ApiError({})));
  };
  useEffect(() => {
    if (run.finished) save();
  }, [run.finished]); // eslint-disable-line react-hooks/exhaustive-deps -- save once at the end
  useEffect(() => cancel, [cancel]);

  const continueOnly = run.step !== null && !run.exercise;
  const onContinue = () => {
    cancel();
    run.next();
  };
  useEnterKey(() => (continueOnly || run.result ? onContinue() : run.value.trim() && run.check()));

  return (
    <div className="lesson">
      <header className="lesson__top">
        <Link className="lesson__close" to={exit} aria-label={t('learn.quit')}>✕</Link>
        <div className="lesson__progress" role="progressbar" aria-valuemin={0} aria-valuemax={100}
          aria-valuenow={Math.round((run.finished ? 1 : run.progress) * 100)}>
          <span style={{ width: `${(run.finished ? 1 : run.progress) * 100}%` }} />
        </div>
        <span className="lesson__unit muted">{bilingual(detail.unitTitle, i18n.language)}</span>
      </header>
      <section className="lesson__stage">
        {run.step && <LessonStepView key={`${run.step.key}-${run.position}`} step={run.step} value={run.value}
          onChange={run.setValue} result={run.result} say={say} onSkip={run.skip} />}
        {run.finished && !result && !saveError && <Loader text={t('learn.saving')} />}
        {saveError && <ErrorBanner error={saveError} onRetry={save} />}
        {result && <LessonDone courseId={detail.courseId} result={result} />}
      </section>
      {run.step && (
        <CheckBar result={run.result} answer={expectedAnswer(run.step)} canCheck={run.value.trim() !== ''}
          continueOnly={continueOnly} onCheck={run.check} onContinue={onContinue} />
      )}
    </div>
  );
}

/** Enter checks or continues, also inside a text box (no new lines in answers) and on a focused button (no double click). */
function useEnterKey(action: () => void) {
  const ref = useMemo(() => ({ current: action }), []); // eslint-disable-line react-hooks/exhaustive-deps
  ref.current = action;
  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      if (e.key !== 'Enter' || e.isComposing || e.target instanceof HTMLAnchorElement) return;
      e.preventDefault();
      ref.current();
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [ref]);
}
