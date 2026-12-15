import { useCallback, useEffect, useRef, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { LanguageCode, SPEECH_LOCALES } from '../../constants/enums';
import { useSpeechRecognition } from '../../hooks/useSpeechRecognition';
import type { Bilingual } from '../../models/course';
import { checkReading } from '../../utils/readingCheck';
import { SpeakerButton } from './SpeakerButton';

interface Props {
  sentence: Bilingual;
  value: string;
  onChange: (value: string) => void;
  locked: boolean;
  onSkip: () => void;
  say: (text: string, slow?: boolean) => void;
}

/** Say the sentence: the mic transcript is compared word by word; can be skipped without counting as wrong. */
export function SpeakStep({ sentence, value, onChange, locked, onSkip, say }: Props) {
  const { t } = useTranslation();
  const heardRef = useRef('');
  const [stopping, setStopping] = useState(false);
  const onText = useCallback((text: string) => {
    heardRef.current = `${heardRef.current} ${text}`.trim();
  }, []);
  const speech = useSpeechRecognition(onText);

  // The last words arrive before the mic reports the end: hand the transcript over once it is closed.
  useEffect(() => {
    if (!stopping || speech.listening) return;
    setStopping(false);
    onChange(heardRef.current);
  }, [stopping, speech.listening, onChange]);

  const toggle = () => {
    if (speech.listening) {
      setStopping(true);
      speech.stop();
      return;
    }
    heardRef.current = '';
    onChange('');
    speech.start(SPEECH_LOCALES[LanguageCode.EN]);
  };
  const words = locked ? checkReading(sentence.en, value).words : null;

  return (
    <div className="speak-step">
      <p className="lesson__prompt-label">{t('learn.prompt.SPEAK')}</p>
      <div className="speak-step__sentence">
        <SpeakerButton big={false} onPlay={() => say(sentence.en)} onSlow={() => say(sentence.en, true)} />
        <h2 className="lesson__prompt" lang="en">
          {words ? words.map((w, i) => <span key={i} className={w.read ? '' : 'word--missed'}>{w.text} </span>) : sentence.en}
        </h2>
      </div>
      <p className="muted">{sentence.vi}</p>
      {speech.supported && !locked && (
        <button type="button" className={`mic ${speech.listening ? 'mic--on' : ''}`} onClick={toggle}>
          <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M12 14a3 3 0 0 0 3-3V5a3 3 0 0 0-6 0v6a3 3 0 0 0 3 3zm5-3a5 5 0 0 1-10 0H5a7 7 0 0 0 6 6.9V21h2v-3.1a7 7 0 0 0 6-6.9h-2z" /></svg>
          <span>{speech.listening ? t('learn.micStop') : value ? t('learn.micAgain') : t('learn.micStart')}</span>
        </button>
      )}
      {value && !speech.listening && <p className="speak-step__heard"><span className="muted">{t('learn.heard')}</span> {value}</p>}
      {(!speech.supported || speech.error) && <p className="muted">{speech.error ? t('reading.micError', { code: speech.error }) : t('interview.speechUnsupported')}</p>}
      {!locked && <button type="button" className="btn btn--link" onClick={onSkip}>{t('learn.cantSpeak')}</button>}
    </div>
  );
}
