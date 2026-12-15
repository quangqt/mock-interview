import { useTranslation } from 'react-i18next';
import { VOICE_RATE_LIMITS } from '../constants/appConstants';
import { I18N_LANGUAGES, SPEECH_LOCALES, type LanguageCode } from '../constants/enums';
import { useSpeechSynthesis, type SpeakOptions } from '../hooks/useSpeechSynthesis';
import type { CallSettings } from '../models/callSettings';
import { groupVoices } from '../utils/voices';
import { TtsStalledHint } from './TtsStalledHint';

interface Props {
  settings: CallSettings;
  onChange: (patch: Partial<CallSettings>) => void;
  language: LanguageCode;
  voices: SpeechSynthesisVoice[];
  /** The voice + rate that will actually be used (resolved from settings), for the preview. */
  speakOptions: SpeakOptions;
}

/** Interviewer voice (all voices on this machine, the interview language first), speed and a preview button. */
export function VoicePicker({ settings, onChange, language, voices, speakOptions }: Props) {
  const { t } = useTranslation();
  const tts = useSpeechSynthesis();
  const { matching, others } = groupVoices(voices, language);
  const selectVoice = (id: string) => onChange({ voices: { ...settings.voices, [language]: id || undefined } });
  const preview = () => (tts.speaking ? tts.cancel()
    : tts.speak(t('interview.call.voice.previewText', { lng: I18N_LANGUAGES[language] }), SPEECH_LOCALES[language], undefined, speakOptions));
  if (!tts.supported) return null;
  return (
    <>
      <label className="call-settings__item">
        {t('interview.call.voice.label')}
        <select className="input input--compact call-settings__voice" value={settings.voices[language] ?? ''} onChange={(e) => selectVoice(e.target.value)}>
          <option value="">{t('interview.call.voice.auto')}</option>
          <VoiceGroup label={t('interview.call.voice.matching', { language: t(`enum.language.${language}`) })} voices={matching} />
          <VoiceGroup label={t('interview.call.voice.others')} voices={others} />
        </select>
      </label>
      <RateSlider rate={settings.rate} onChange={(rate) => onChange({ rate })} />
      <button type="button" className="btn btn--ghost btn--small" onClick={preview}>
        {tts.speaking ? t('interview.stopListening') : t('interview.call.voice.preview')}
      </button>
      {tts.stalled && <TtsStalledHint />}
      {voices.length > 0 && matching.length === 0 && <MissingVoiceHint language={language} />}
    </>
  );
}

function VoiceGroup({ label, voices }: { label: string; voices: SpeechSynthesisVoice[] }) {
  if (voices.length === 0) return null;
  return (
    <optgroup label={label}>
      {voices.map((v) => <option key={v.voiceURI} value={v.voiceURI}>{`${v.name} (${v.lang})`}</option>)}
    </optgroup>
  );
}

function RateSlider({ rate, onChange }: { rate: number; onChange: (rate: number) => void }) {
  const { t } = useTranslation();
  const { MIN, MAX, STEP } = VOICE_RATE_LIMITS;
  return (
    <label className="call-settings__item">
      {t('interview.call.voice.rate', { rate: rate.toFixed(1) })}
      <input type="range" min={MIN} max={MAX} step={STEP} value={rate} onChange={(e) => onChange(Number(e.target.value))} />
    </label>
  );
}

function MissingVoiceHint({ language }: { language: LanguageCode }) {
  const { t } = useTranslation();
  return (
    <p className="call-settings__warning" role="alert">
      {t('interview.call.voice.missing', { language: t(`enum.language.${language}`) })}
    </p>
  );
}
