import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Link, useParams } from 'react-router-dom';
import { ApiError } from '../api/ApiError';
import { Loader } from '../components/Loader';
import { ScoreRing } from '../components/ScoreRing';
import { TurnReviewCard } from '../components/TurnReviewCard';
import { SessionStatus } from '../constants/enums';
import { ROUTES } from '../constants/routes';
import type { Report } from '../models/session';
import { sessionService } from '../services/sessionService';
import { BaseScreen } from './BaseScreen';

/** Shows the result; polls while the background evaluation is running. */
export function ReportScreen() {
  const { t } = useTranslation();
  const { id = '' } = useParams();
  const [report, setReport] = useState<Report | null>(null);
  const [error, setError] = useState<ApiError | null>(null);

  const track = (job: Promise<Report>) => {
    setError(null);
    job.then(setReport).catch((e) => setError(e instanceof ApiError ? e : new ApiError({})));
  };

  useEffect(() => track(sessionService.waitForReport(id, setReport)), [id]);

  const retryEvaluation = () => track(sessionService.finishAndWait(id, setReport));

  return (
    <BaseScreen title={t('report.title')} subtitle={report ? report.title ?? t(`enum.mode.${report.mode}`) : undefined} loading={!report && !error} error={error}
      actions={<Link className="btn btn--primary" to={ROUTES.PRACTICE}>{t('report.practiceAgain')}</Link>}>
      {report && <ReportBody report={report} onRetry={retryEvaluation} />}
    </BaseScreen>
  );
}

function ReportBody({ report, onRetry }: { report: Report; onRetry: () => void }) {
  const { t } = useTranslation();
  if (report.status === SessionStatus.EVALUATING) return <Loader text={t('report.evaluating')} />;
  if (report.status === SessionStatus.EVALUATION_FAILED) {
    return (
      <div className="banner banner--error">
        <span>{t('report.evaluationFailed')}</span>
        <button type="button" className="btn btn--ghost" onClick={onRetry}>{t('report.retryEvaluation')}</button>
      </div>
    );
  }
  return (
    <div className="report">
      <ResultHeader report={report} />
      <h2 className="section-title">{t('report.turnByTurn')}</h2>
      {report.turns.map((turn) => <TurnReviewCard key={turn.order} turn={turn} sessionId={report.id} />)}
    </div>
  );
}

function ResultHeader({ report }: { report: Report }) {
  const { t } = useTranslation();
  const score = report.overallScore ?? 0;
  return (
    <section className="card result">
      <div className="result__score">
        <ScoreRing score={score} />
        {report.passed == null ? (
          <span className="muted small">{t('report.englishScore')}</span>
        ) : (
          <>
            <span className={`verdict ${report.passed ? 'verdict--pass' : 'verdict--fail'}`}>
              {report.passed ? t('report.passed') : t('report.failed')}
            </span>
            <span className="muted small">{t('report.threshold', { value: report.passThreshold })}</span>
          </>
        )}
      </div>
      <div className="result__text">
        <h3>{t('report.summary')}</h3>
        <p className="pre-line">{report.summary}</p>
        <BulletList title={t('report.strengths')} items={report.strengths} />
        <BulletList title={t('report.improvements')} items={report.improvements} />
      </div>
    </section>
  );
}

function BulletList({ title, items }: { title: string; items: string[] }) {
  if (items.length === 0) return null;
  return (
    <>
      <h3>{title}</h3>
      <ul className="bullets">{items.map((item) => <li key={item}>{item}</li>)}</ul>
    </>
  );
}
