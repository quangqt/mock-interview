import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';
import { reviewApi } from '../api/ReviewApi';
import { ClozeExercise } from '../components/ClozeExercise';
import { GradeButtons } from '../components/GradeButtons';
import { WriteExercise } from '../components/WriteExercise';
import { REVIEW_LIMITS } from '../constants/appConstants';
import { ExerciseType, NotebookItemType, ReviewGrade } from '../constants/enums';
import { ROUTES } from '../constants/routes';
import { useAsync } from '../hooks/useAsync';
import { useLoad } from '../hooks/useLoad';
import type { NotebookItem } from '../models/notebook';
import { clozeFor } from '../utils/cloze';
import { BaseScreen } from './BaseScreen';

/** One due item after another: an exercise, then "how well did you remember it?" moves it in the schedule. */
export function ReviewScreen() {
  const { t } = useTranslation();
  const due = useLoad(() => reviewApi.due(REVIEW_LIMITS.DUE_BATCH), []);
  const [index, setIndex] = useState(0);
  const [done, setDone] = useState(0);
  const items = due.data ?? [];
  const current = items[index];

  const next = () => {
    setDone((d) => d + 1);
    setIndex((i) => i + 1);
  };
  const restart = async () => {
    setIndex(0);
    await due.reload();
  };

  return (
    <BaseScreen title={t('review.title')} subtitle={current ? t('review.progress', { current: index + 1, total: items.length }) : undefined}
      loading={due.loading} error={due.error} onRetry={due.reload}>
      {current ? <ReviewCard key={current.id} item={current} onDone={next} /> : <ReviewFinished reviewed={done} onMore={restart} />}
    </BaseScreen>
  );
}

function ReviewCard({ item, onDone }: { item: NotebookItem; onDone: () => void }) {
  const { t } = useTranslation();
  const [suggested, setSuggested] = useState<ReviewGrade | null>(null);
  const saving = useAsync();
  const cloze = clozeFor(item);
  const exercise = cloze ? ExerciseType.CLOZE : ExerciseType.WRITE_SENTENCE;

  const grade = async (value: ReviewGrade) => {
    const updated = await saving.run(() => reviewApi.review({ itemId: item.id, exercise, grade: value }));
    if (updated) onDone();
  };

  return (
    <section className="card review-card">
      <div className="review-card__top">
        <span className={`chip chip--${item.type.toLowerCase()}`}>{t(`enum.notebookType.${item.type}`)}</span>
        {item.meaning && <span className="muted">{item.meaning}</span>}
      </div>
      {item.type === NotebookItemType.MISTAKE && item.wrongForm && (
        <p className="small">{t('review.avoid')} <s className="mark mark--mistake">{item.wrongForm}</s></p>
      )}
      {cloze ? <ClozeExercise cloze={cloze} onChecked={setSuggested} /> : <WriteExercise item={item} onChecked={setSuggested} />}
      {suggested && <GradeButtons suggested={suggested} disabled={saving.loading} onGrade={grade} />}
      {!suggested && (
        <button type="button" className="btn btn--link btn--small" disabled={saving.loading} onClick={() => grade(ReviewGrade.AGAIN)}>
          {t('review.dontKnow')}
        </button>
      )}
    </section>
  );
}

function ReviewFinished({ reviewed, onMore }: { reviewed: number; onMore: () => void }) {
  const { t } = useTranslation();
  return (
    <div className="card finish-box">
      <p>{reviewed > 0 ? t('review.finished', { count: reviewed }) : t('review.nothingDue')}</p>
      <div className="exercise__actions">
        <button type="button" className="btn btn--ghost" onClick={onMore}>{t('review.checkAgain')}</button>
        <Link className="btn btn--ghost" to={ROUTES.READING}>{t('nav.reading')}</Link>
        <Link className="btn btn--primary" to={ROUTES.NOTEBOOK}>{t('nav.notebook')}</Link>
      </div>
    </div>
  );
}
