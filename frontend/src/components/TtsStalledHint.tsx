import { useTranslation } from 'react-i18next';

/** Shown when the browser's speech engine accepted the text but never started reading (Chrome hang). */
export function TtsStalledHint() {
  const { t } = useTranslation();
  return <p className="tts-stalled" role="alert">{t('interview.call.voice.stalled')}</p>;
}
