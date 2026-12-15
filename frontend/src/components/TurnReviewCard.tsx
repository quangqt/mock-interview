import { useTranslation } from 'react-i18next';
import type { TurnReview } from '../models/session';
import { scoreLevel } from '../utils/format';
import { FeedbackCard } from './FeedbackCard';
import { MarkedText } from './MarkedText';
import { StageBadge } from './StageBadge';
import { TechnicalCheck } from './TechnicalCheck';
import { learnTerms } from './TurnHistory';

/** One evaluated turn: answer, content feedback, technical check and suggested answer (interviews), English feedback card. */
export function TurnReviewCard({ turn, sessionId }: { turn: TurnReview; sessionId: string }) {
  const { t } = useTranslation();
  return (
    <article className="card review">
      <div className="review__top">
        <span className="review__order">#{turn.order}</span>
        <StageBadge stage={turn.stage} />
        {turn.score != null && <span className={`score-pill score-pill--${scoreLevel(turn.score)}`}>{turn.score}%</span>}
      </div>
      <p className="review__question"><MarkedText text={turn.message} terms={learnTerms(turn)} variant="learn" /></p>
      {turn.messageTranslation && <p className="muted">{turn.messageTranslation}</p>}
      {!turn.languageFeedback && <ReviewBlock title={t('report.yourAnswer')} text={turn.answer || t('report.noAnswer')} />}
      {turn.feedback && <ReviewBlock title={t('report.feedback')} text={turn.feedback} />}
      {turn.technical && <TechnicalCheck review={turn.technical} />}
      {turn.keyPoints?.length > 0 && (
        <div className="review__block">
          <div className="review__block-title">{t('report.keyPoints')}</div>
          <ul className="bullets">{turn.keyPoints.map((p) => <li key={p}>{p}</li>)}</ul>
        </div>
      )}
      {turn.suggestedAnswer && (
        <ReviewBlock title={t('report.suggestedAnswer')} text={turn.suggestedAnswer} highlight
          translation={turn.suggestedAnswerTranslation} translationLabel={t('report.translation')} />
      )}
      {turn.languageFeedback && <FeedbackCard answer={turn.answer ?? ''} feedback={turn.languageFeedback} source={{ sessionId }} />}
    </article>
  );
}

interface BlockProps {
  title: string;
  text: string;
  highlight?: boolean;
  translation?: string | null;
  translationLabel?: string;
}

function ReviewBlock({ title, text, highlight, translation, translationLabel }: BlockProps) {
  return (
    <div className={`review__block ${highlight ? 'review__block--highlight' : ''}`}>
      <div className="review__block-title">{title}</div>
      <p className="pre-line">{text}</p>
      {translation && (
        <p className="pre-line muted">
          <strong>{translationLabel}: </strong>
          {translation}
        </p>
      )}
    </div>
  );
}
