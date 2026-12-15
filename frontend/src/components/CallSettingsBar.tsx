import { useTranslation } from 'react-i18next';
import { CALL_SETTINGS_LIMITS } from '../constants/appConstants';
import { CallMode, SubmitMode, type LanguageCode } from '../constants/enums';
import type { SpeakOptions } from '../hooks/useSpeechSynthesis';
import type { CallSettings } from '../models/callSettings';
import { VoicePicker } from './VoicePicker';

interface Props {
  settings: CallSettings;
  onChange: (patch: Partial<CallSettings>) => void;
}

interface BarProps extends Props {
  language: LanguageCode;
  voices: SpeechSynthesisVoice[];
  speakOptions: SpeakOptions;
}

/** Practice options for the interview: hide the question text, live call loop, how answers are sent, interviewer voice. */
export function CallSettingsBar({ settings, onChange, language, voices, speakOptions }: BarProps) {
  const { t } = useTranslation();
  const live = settings.mode === CallMode.LIVE;
  return (
    <section className="card call-settings" aria-label={t('interview.call.settingsTitle')}>
      <label className="call-settings__item">
        <input type="checkbox" checked={settings.hideText} onChange={(e) => onChange({ hideText: e.target.checked })} />
        {t('interview.call.hideText')}
      </label>
      <label className="call-settings__item">
        {t('interview.call.mode')}
        <select className="input input--compact" value={settings.mode} onChange={(e) => onChange({ mode: e.target.value as CallMode })}>
          {Object.values(CallMode).map((mode) => <option key={mode} value={mode}>{t(`interview.call.modes.${mode}`)}</option>)}
        </select>
      </label>
      {live && <SubmitOptions settings={settings} onChange={onChange} />}
      <VoicePicker settings={settings} onChange={onChange} language={language} voices={voices} speakOptions={speakOptions} />
    </section>
  );
}

function SubmitOptions({ settings, onChange }: Props) {
  const { t } = useTranslation();
  const { SILENCE_MIN_SECONDS, SILENCE_MAX_SECONDS } = CALL_SETTINGS_LIMITS;
  return (
    <>
      <label className="call-settings__item">
        {t('interview.call.submitMode')}
        <select className="input input--compact" value={settings.submitMode}
          onChange={(e) => onChange({ submitMode: e.target.value as SubmitMode })}>
          {Object.values(SubmitMode).map((mode) => <option key={mode} value={mode}>{t(`interview.call.submitModes.${mode}`)}</option>)}
        </select>
      </label>
      {settings.submitMode === SubmitMode.SILENCE && (
        <label className="call-settings__item">
          {t('interview.call.silenceSeconds')}
          <input type="number" className="input input--compact call-settings__seconds" min={SILENCE_MIN_SECONDS} max={SILENCE_MAX_SECONDS}
            value={settings.silenceSeconds} onChange={(e) => onChange({ silenceSeconds: Number(e.target.value) })} />
        </label>
      )}
    </>
  );
}
