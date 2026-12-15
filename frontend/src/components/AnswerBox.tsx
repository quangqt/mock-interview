import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import type { TFunction } from 'i18next';
import { APP_CONSTANTS } from '../constants/appConstants';
import { LanguageCode, SPEECH_ERROR_DEFAULT, SPEECH_ERROR_NO_SPEECH, SPEECH_ERRORS, SPEECH_LOCALES, SubmitMode } from '../constants/enums';
import { useAnswerInput } from '../hooks/useAnswerInput';

interface Props {
  defaultSpeechLanguage: LanguageCode;
  disabled: boolean;
  onSubmit: (answer: string, spoken: boolean) => void;
  /** Live call loop (see useAnswerInput). */
  live: boolean;
  autoListen: boolean;
  submitMode: SubmitMode;
  silenceSeconds: number;
  micBlocked: boolean;
}

/** Text answer with optional voice input in English or Vietnamese; in live mode it listens and sends by itself. */
export function AnswerBox({ defaultSpeechLanguage, disabled, onSubmit, live, autoListen, submitMode, silenceSeconds, micBlocked }: Props) {
  const { t } = useTranslation();
  const [speechLanguage, setSpeechLanguage] = useState<LanguageCode>(defaultSpeechLanguage);
  const input = useAnswerInput({ speechLocale: SPEECH_LOCALES[speechLanguage], live, autoListen, submitMode, silenceSeconds, micBlocked, onSubmit });
  const { speech } = input;
  const visibleError = speech.error && !(live && speech.error === SPEECH_ERROR_NO_SPEECH) ? speech.error : null;

  return (
    <section className="card answer-box">
      <textarea
        className="input answer-box__input"
        value={input.text}
        maxLength={APP_CONSTANTS.MAX_ANSWER_LENGTH}
        placeholder={t('interview.answerPlaceholder')}
        aria-label={t('interview.yourAnswer')}
        disabled={disabled}
        onChange={(e) => input.setText(e.target.value)}
      />
      <LiveStatus listening={speech.listening} live={live} submitMode={submitMode} secondsLeft={input.secondsLeft} />
      {visibleError && <div className="answer-box__error small" role="alert">{speechErrorText(t, visibleError)}</div>}
      <div className="answer-box__actions">
        <SpeechControls
          supported={speech.supported}
          listening={speech.listening}
          language={speechLanguage}
          disabled={disabled}
          onLanguageChange={setSpeechLanguage}
          onToggle={input.toggleMic}
        />
        <button type="button" className="btn btn--primary" disabled={disabled || input.pendingSubmit || (!input.text.trim() && !speech.listening)}
          onClick={input.requestSubmit}>
          {live && submitMode === SubmitMode.MANUAL ? t('interview.call.done') : t('interview.send')}
        </button>
      </div>
    </section>
  );
}

interface LiveStatusProps {
  listening: boolean;
  live: boolean;
  submitMode: SubmitMode;
  secondsLeft: number | null;
}

function LiveStatus({ listening, live, submitMode, secondsLeft }: LiveStatusProps) {
  const { t } = useTranslation();
  if (!listening) return null;
  return (
    <div className="answer-box__recording">
      {t('interview.recording')}
      {live && submitMode === SubmitMode.MANUAL && <span className="muted small"> · {t('interview.call.spaceHint')}</span>}
      {secondsLeft !== null && <span className="muted small"> · {t('interview.call.autoSendIn', { seconds: secondsLeft })}</span>}
    </div>
  );
}

interface SpeechControlsProps {
  supported: boolean;
  listening: boolean;
  language: LanguageCode;
  disabled: boolean;
  onLanguageChange: (lang: LanguageCode) => void;
  onToggle: () => void;
}

function SpeechControls({ supported, listening, language, disabled, onLanguageChange, onToggle }: SpeechControlsProps) {
  const { t } = useTranslation();
  if (!supported) return <span className="muted small">{t('interview.speechUnsupported')}</span>;
  return (
    <div className="speech-controls">
      <span className="muted small">{t('interview.speakIn')}</span>
      <select className="input input--compact" value={language} disabled={disabled || listening}
        onChange={(e) => onLanguageChange(e.target.value as LanguageCode)}>
        {Object.values(LanguageCode).map((code) => (
          <option key={code} value={code}>{t(`enum.language.${code}`)}</option>
        ))}
      </select>
      <button type="button" className={`btn ${listening ? 'btn--danger' : 'btn--ghost'}`} disabled={disabled} onClick={onToggle}>
        {listening ? t('interview.stopListening') : t('interview.speak')}
      </button>
    </div>
  );
}

function speechErrorText(t: TFunction, code: string): string {
  const known = (SPEECH_ERRORS as readonly string[]).includes(code);
  return t(`interview.speechError.${known ? code : SPEECH_ERROR_DEFAULT}`, { code });
}

