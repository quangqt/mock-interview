import { DialogSpeaker, LanguageCode, SPEECH_LOCALES } from '../constants/enums';
import { groupVoices } from '../utils/voices';
import { useEnglishVoice } from './useEnglishVoice';
import type { SpeakOptions } from './useSpeechSynthesis';
import { useVoices } from './useVoices';

/** Speaker A uses the chosen English voice, speaker B another English voice when the machine has one. */
export function useDialogVoices(): Record<DialogSpeaker, SpeakOptions> & { lang: string } {
  const chosen = useEnglishVoice();
  const english = groupVoices(useVoices(), LanguageCode.EN).matching;
  const other = english.find((v) => v.voiceURI !== chosen.voice?.voiceURI) ?? chosen.voice;
  return { [DialogSpeaker.A]: chosen, [DialogSpeaker.B]: { voice: other, rate: chosen.rate }, lang: SPEECH_LOCALES[LanguageCode.EN] };
}
