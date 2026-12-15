import { useTranslation } from 'react-i18next';
import { TechnicalVerdict } from '../constants/enums';
import type { TechnicalReview } from '../models/session';

const VERDICT_LEVEL: Record<TechnicalVerdict, string> = {
  CORRECT: 'good',
  PARTLY_CORRECT: 'ok',
  INCORRECT: 'low',
  NOT_APPLICABLE: '',
};

/** Technical check of an answer: verdict, each wrong statement corrected in red pen, the correct answer and its sources. */
export function TechnicalCheck({ review }: { review: TechnicalReview }) {
  const { t } = useTranslation();
  const verdict = review.verdict && review.verdict !== TechnicalVerdict.NOT_APPLICABLE ? review.verdict : null;
  return (
    <section className="review__block technical">
      <div className="technical__head">
        <span className="review__block-title">{t('report.technicalCheck')}</span>
        {verdict && (
          <span className={`score-pill score-pill--${VERDICT_LEVEL[verdict]}`}>{t(`enum.technicalVerdict.${verdict}`)}</span>
        )}
      </div>
      {!review.curated && <p className="technical__note technical__note--warn">{t('report.aiNote')}</p>}
      {review.mistakes.length > 0 && (
        <div>
          <div className="review__block-title">{t('report.technicalMistakes')}</div>
          <ul className="technical__mistakes">
            {review.mistakes.map((m) => (
              <li key={m.claim + m.correction}>
                {m.claim && <span className="muted">{t('report.youSaid')}: <s className="mark--mistake">{m.claim}</s></span>}
                <span className="pen">{m.correction}</span>
              </li>
            ))}
          </ul>
        </div>
      )}
      {review.correctAnswer && <CorrectAnswer review={review} />}
    </section>
  );
}

function CorrectAnswer({ review }: { review: TechnicalReview }) {
  const { t } = useTranslation();
  return (
    <div className="technical__answer">
      <div className="review__block-title">{t('report.correctAnswer')}</div>
      <p className="pre-line">{review.correctAnswer}</p>
      {review.correctAnswerTranslation && <p className="pre-line muted">{review.correctAnswerTranslation}</p>}
      {review.curated && <p className="technical__note muted">{t('report.curatedNote')}</p>}
      {review.sources.length > 0 && (
        <div className="technical__sources">
          <span className="muted">{t('report.sources')}:</span>
          {review.sources.map((url) => (
            <a key={url} href={url} target="_blank" rel="noreferrer">{new URL(url).hostname}</a>
          ))}
        </div>
      )}
    </div>
  );
}
