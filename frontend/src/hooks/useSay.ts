import { useCallback } from 'react';
import { LanguageCode, SPEECH_LOCALES } from '../constants/enums';
import { useEnglishVoice } from './useEnglishVoice';
import { useSpeechSynthesis } from './useSpeechSynthesis';

/** Slow speed for the "listen slowly" button. */
const SLOW_RATE = 0.7;

/** Reads English with the learner's chosen voice; slow = a slower second listen. */
export function useSay() {
  const tts = useSpeechSynthesis();
  const voice = useEnglishVoice();
  const { speak } = tts;
  const voiceName = voice.voice?.name;
  const rate = voice.rate;
  const say = useCallback((text: string, slow = false) => {
    speak(text, SPEECH_LOCALES[LanguageCode.EN], undefined, { ...voice, rate: slow ? SLOW_RATE : rate });
    // eslint-disable-next-line react-hooks/exhaustive-deps -- the voice object is rebuilt every render; its name and rate identify it
  }, [speak, voiceName, rate]);
  return { say, speaking: tts.speaking, supported: tts.supported, cancel: tts.cancel };
}
