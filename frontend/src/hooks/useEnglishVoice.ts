import { LanguageCode } from '../constants/enums';
import { resolveVoice } from '../utils/voices';
import { useCallSettings } from './useCallSettings';
import type { SpeakOptions } from './useSpeechSynthesis';
import { useVoices } from './useVoices';

/** The English voice and speed chosen in the practice settings, for read-aloud outside a session. */
export function useEnglishVoice(): SpeakOptions {
  const { settings } = useCallSettings();
  const voices = useVoices();
  return { voice: resolveVoice(voices, LanguageCode.EN, settings.voices[LanguageCode.EN]), rate: settings.rate };
}
