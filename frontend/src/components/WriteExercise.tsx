import { useCallback, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { reviewApi } from '../api/ReviewApi';
import { APP_CONSTANTS } from '../constants/appConstants';
import { LanguageCode, SPEECH_LOCALES, type ReviewGrade } from '../constants/enums';
import { useAsync } from '../hooks/useAsync';
import { useSpeechRecognition } from '../hooks/useSpeechRecognition';
import type { NotebookItem, SentenceCheck } from '../models/notebook';
import { ErrorBanner } from './ErrorBanner';
import { ListenButton } from './ListenButton';
import { Loader } from './Loader';

interface Props {
  item: NotebookItem;
  onChecked: (suggested: ReviewGrade) => void;
}

/** Write or say a new sentence with the item; the AI checks the usage. */
export function WriteExercise({ item, onChecked }: Props) {
  const { t } = useTranslation();
  const [text, setText] = useState('');
  const [result, setResult] = useState<SentenceCheck | null>(null);
  const spokenRef = useRef(false);
  const checking = useAsync();
  const onSpeech = useCallback((spoken: string) => {
    spokenRef.current = true;
    setText((prev) => `${prev} ${spoken}`.trim());
  }, []);
  const speech = useSpeechRecognition(onSpeech);

  const check = async () => {
    if (speech.listening) speech.stop();
    const checked = await checking.run(() => reviewApi.checkSentence(item.id, text.trim(), spokenRef.current));
    if (checked) {
      setResult(checked);
      onChecked(checked.suggestedGrade);
    }
  };

  if (result) return <WriteResult result={result} />;
  return (
    <div className="exercise">
      <p className="muted small">{t('review.writeHint', { text: item.text })}</p>
      <textarea className="input" rows={3} value={text} maxLength={APP_CONSTANTS.MAX_ANSWER_LENGTH} autoFocus
        placeholder={t('review.writePlaceholder')} onChange={(e) => setText(e.target.value)} disabled={checking.loading} />
      <ErrorBanner error={checking.error} />
      {checking.loading ? <Loader text={t('review.checking')} /> : (
        <div className="exercise__actions">
          {speech.supported && (
            <button type="button" className={`btn ${speech.listening ? 'btn--danger' : 'btn--ghost'}`}
              onClick={() => (speech.listening ? speech.stop() : speech.start(SPEECH_LOCALES[LanguageCode.EN]))}>
              {speech.listening ? t('interview.stopListening') : t('interview.speak')}
            </button>
          )}
          <button type="button" className="btn btn--primary" disabled={!text.trim()} onClick={check}>{t('review.check')}</button>
        </div>
      )}
    </div>
  );
}

function WriteResult({ result }: { result: SentenceCheck }) {
  const { t } = useTranslation();
  return (
    <div className={`exercise__result ${result.correct ? 'is-correct' : 'is-wrong'}`}>
      <strong>{result.correct ? t('review.correct') : t('review.notQuite')} · {result.score}%</strong>
      <span>{result.feedback}</span>
      {result.corrected && (
        <span className="exercise__corrected">
          {result.corrected} <ListenButton text={result.corrected} />
        </span>
      )}
    </div>
  );
}
