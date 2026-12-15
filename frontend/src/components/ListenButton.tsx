import { useTranslation } from 'react-i18next';
import { LanguageCode, SPEECH_LOCALES } from '../constants/enums';
import { useEnglishVoice } from '../hooks/useEnglishVoice';
import { useSpeechSynthesis } from '../hooks/useSpeechSynthesis';

/** Reads an English text aloud with the chosen voice; click again to stop. */
export function ListenButton({ text, label }: { text: string; label?: string }) {
  const { t } = useTranslation();
  const tts = useSpeechSynthesis();
  const voice = useEnglishVoice();
  if (!tts.supported || !text) return null;
  const toggle = () => (tts.speaking ? tts.cancel() : tts.speak(text, SPEECH_LOCALES[LanguageCode.EN], undefined, voice));
  return (
    <button type="button" className="btn btn--ghost btn--small" onClick={toggle}>
      {tts.speaking ? t('interview.stopListening') : label ?? t('interview.listen')}
    </button>
  );
}
