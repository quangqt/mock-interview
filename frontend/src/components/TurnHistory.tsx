import { useTranslation } from 'react-i18next';
import type { SpeakOptions } from '../hooks/useSpeechSynthesis';
import type { Turn } from '../models/session';
import { FeedbackCard } from './FeedbackCard';
import { MarkedText } from './MarkedText';
import { StageBadge } from './StageBadge';

/** The words to mark in an AI message: highlights the tutor picked from it. */
export const learnTerms = (turn: { languageFeedback?: Turn['languageFeedback'] }): string[] =>
  (turn.languageFeedback?.highlights ?? []).map((h) => h.text);

interface LatestProps {
  sessionId: string;
  turn: Turn;
  speakOptions: SpeakOptions;
}

/** Feedback on the answer just sent, shown above the next AI message. */
export function LatestFeedback({ sessionId, turn, speakOptions }: LatestProps) {
  const { t } = useTranslation();
  if (!turn.languageFeedback) return <p className="muted small">{t('feedback.missing')}</p>;
  return <FeedbackCard answer={turn.answer ?? ''} feedback={turn.languageFeedback} speakOptions={speakOptions}
    source={{ sessionId, turnId: turn.id }} />;
}

interface HistoryProps {
  sessionId: string;
  turns: Turn[];
  speakOptions: SpeakOptions;
}

/** Earlier exchanges of this session, newest first, each folded with its feedback card. */
export function TurnHistory({ sessionId, turns, speakOptions }: HistoryProps) {
  const { t } = useTranslation();
  if (turns.length === 0) return null;
  return (
    <section className="turn-history">
      <h2 className="section-title">{t('session.earlier')}</h2>
      {[...turns].reverse().map((turn) => (
        <details key={turn.id} className="card turn-history__item">
          <summary>
            <StageBadge stage={turn.stage} />
            <span className="turn-history__preview">{turn.message}</span>
            {turn.languageFeedback?.score != null && <span className="muted small">{turn.languageFeedback.score}%</span>}
          </summary>
          <p className="turn-history__message"><MarkedText text={turn.message} terms={learnTerms(turn)} variant="learn" /></p>
          <p className="turn-history__answer"><span className="muted">{t('session.you')}: </span>{turn.answer}</p>
          {turn.languageFeedback && <FeedbackCard answer={turn.answer ?? ''} feedback={turn.languageFeedback} speakOptions={speakOptions}
            source={{ sessionId, turnId: turn.id }} />}
        </details>
      ))}
    </section>
  );
}
