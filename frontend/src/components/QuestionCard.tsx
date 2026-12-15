import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { SPEECH_LOCALES, type LanguageCode } from '../constants/enums';
import { useSpeechSynthesis, type SpeakOptions } from '../hooks/useSpeechSynthesis';
import type { Turn } from '../models/session';
import { StageBadge } from './StageBadge';
import { TtsStalledHint } from './TtsStalledHint';

interface Props {
  turn: Turn;
  language: LanguageCode;
  /** Voice and speed chosen in the practice settings. */
  speakOptions: SpeakOptions;
  /** Hide question + translation, like a real call (the user can still reveal this question). */
  hideText: boolean;
  /** Read the question aloud as soon as it appears (live call mode). */
  autoSpeak: boolean;
  /** Called once the auto-read question has finished (or right away if the browser cannot speak). */
  onSpoken?: () => void;
  /** Reports when the question is being read, so the mic can pause and not record the interviewer. */
  onSpeakingChange?: (speaking: boolean) => void;
}

/** The current question, its translation and a "listen" button (browser text-to-speech). */
export function QuestionCard({ turn, language, speakOptions, hideText, autoSpeak, onSpoken, onSpeakingChange }: Props) {
  const { t } = useTranslation();
  const tts = useSpeechSynthesis();
  const [revealed, setRevealed] = useState(false);
  const read = (onDone?: () => void) => tts.speak(turn.message, SPEECH_LOCALES[language], onDone, speakOptions);
  const toggleSpeak = () => (tts.speaking ? tts.cancel() : read());

  useEffect(() => {
    if (autoSpeak) read(onSpoken);
    // Run once per question (the card is keyed by turn id).
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, []);

  useEffect(() => {
    onSpeakingChange?.(tts.speaking);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [tts.speaking]);

  const showText = !hideText || revealed;
  return (
    <section className="card question-card">
      <div className="question-card__top">
        <StageBadge stage={turn.stage} />
        <div className="question-card__buttons">
          {hideText && (
            <button type="button" className="btn btn--ghost btn--small" onClick={() => setRevealed(!revealed)}>
              {revealed ? t('interview.call.hideTextAgain') : t('interview.call.showText')}
            </button>
          )}
          {tts.supported && (
            <button type="button" className="btn btn--ghost btn--small" onClick={toggleSpeak}>
              {tts.speaking ? t('interview.stopListening') : t('interview.listen')}
            </button>
          )}
        </div>
      </div>
      {tts.stalled && <TtsStalledHint />}
      {showText ? <QuestionText turn={turn} /> : <p className="question-card__hidden">{t(tts.speaking ? 'interview.call.speaking' : 'interview.call.hiddenQuestion')}</p>}
    </section>
  );
}

function QuestionText({ turn }: { turn: Turn }) {
  const { t } = useTranslation();
  return (
    <>
      <p className="question-card__text">{turn.message}</p>
      {turn.messageTranslation && (
        <p className="question-card__translation">
          <span className="muted">{t('interview.translation')}: </span>
          {turn.messageTranslation}
        </p>
      )}
    </>
  );
}
