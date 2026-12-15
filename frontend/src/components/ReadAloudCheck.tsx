import { useCallback, useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { LanguageCode, SPEECH_LOCALES } from '../constants/enums';
import { useSpeechRecognition } from '../hooks/useSpeechRecognition';
import { checkReading, type ReadingResult } from '../utils/readingCheck';
import { scoreLevel } from '../utils/format';

/** Read the passage aloud; afterwards words the browser did not hear are marked. */
export function ReadAloudCheck({ passage, title, hint }: { passage: string; title?: string; hint?: string }) {
  const { t } = useTranslation();
  const heardRef = useRef('');
  const [checkPending, setCheckPending] = useState(false);
  const [result, setResult] = useState<ReadingResult | null>(null);
  const onText = useCallback((text: string) => {
    heardRef.current = `${heardRef.current} ${text}`.trim();
  }, []);
  const speech = useSpeechRecognition(onText);

  // Chrome delivers the last words before it reports the end, so compare once the mic is really closed.
  useEffect(() => {
    if (!checkPending || speech.listening) return;
    setCheckPending(false);
    setResult(checkReading(passage, heardRef.current));
  }, [checkPending, speech.listening, passage]);

  const start = () => {
    heardRef.current = '';
    setResult(null);
    speech.start(SPEECH_LOCALES[LanguageCode.EN]);
  };
  const finish = () => {
    setCheckPending(true);
    speech.stop();
  };

  if (!speech.supported) return <p className="muted small">{t('interview.speechUnsupported')}</p>;
  return (
    <section className="card read-aloud">
      <div className="read-aloud__top">
        <strong>{title ?? t('reading.readAloud')}</strong>
        <button type="button" className={`btn ${speech.listening ? 'btn--danger' : 'btn--primary'}`} onClick={speech.listening ? finish : start}>
          {speech.listening ? t('reading.stopAndCheck') : t('reading.startReading')}
        </button>
      </div>
      <p className="muted small">{speech.listening ? t('interview.recording') : hint ?? t('reading.readAloudHint')}</p>
      {speech.error && <p className="answer-box__error small">{t('reading.micError', { code: speech.error })}</p>}
      {result && <ReadingResultView result={result} />}
    </section>
  );
}

function ReadingResultView({ result }: { result: ReadingResult }) {
  const { t } = useTranslation();
  return (
    <div className="read-aloud__result">
      <span className={`score-pill score-pill--${scoreLevel(result.accuracy)}`}>{t('reading.accuracy', { value: result.accuracy })}</span>
      <p className="reading__passage">
        {result.words.map((w, i) => <span key={i} className={w.read ? '' : 'word--missed'}>{w.text} </span>)}
      </p>
      <p className="muted small">{t('reading.missedHint')}</p>
    </div>
  );
}
