import { CALL_SETTINGS_LIMITS, VOICE_RATE_LIMITS } from '../constants/appConstants';
import { CallMode, SubmitMode, type LanguageCode } from '../constants/enums';

/** Per-browser practice preferences for the interview screen (stored in localStorage, not on the server). */
export interface CallSettings {
  hideText: boolean;
  mode: CallMode;
  submitMode: SubmitMode;
  silenceSeconds: number;
  /** Chosen read-aloud voice (SpeechSynthesisVoice.voiceURI) per interview language; missing = first matching voice. */
  voices: Partial<Record<LanguageCode, string>>;
  /** Read-aloud speed (1 = normal). */
  rate: number;
}

export const DEFAULT_CALL_SETTINGS: CallSettings = {
  hideText: false,
  mode: CallMode.NORMAL,
  submitMode: SubmitMode.MANUAL,
  silenceSeconds: CALL_SETTINGS_LIMITS.SILENCE_DEFAULT_SECONDS,
  voices: {},
  rate: VOICE_RATE_LIMITS.DEFAULT,
};
