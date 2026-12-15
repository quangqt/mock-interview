import { useCallback, useEffect, useRef, useState } from 'react';
import { TTS_LIMITS } from '../constants/appConstants';

export interface SpeakOptions {
  /** Voice to use; without it the browser picks one from `lang` (may fall back to an English voice). */
  voice?: SpeechSynthesisVoice;
  rate?: number;
}

function buildUtterance(text: string, lang: string, options: SpeakOptions): SpeechSynthesisUtterance {
  const utterance = new SpeechSynthesisUtterance(text);
  utterance.lang = options.voice?.lang ?? lang;
  if (options.voice) utterance.voice = options.voice;
  if (options.rate) utterance.rate = options.rate;
  return utterance;
}

/**
 * Reads text aloud with the browser's built-in voices (runs locally, free).
 * `stalled` turns true when the browser accepted the text but never started speaking (Chrome's engine hangs
 * sometimes and stays silent until the browser restarts), so the UI can tell the user instead of staying silent.
 */
export function useSpeechSynthesis() {
  const supported = typeof window !== 'undefined' && 'speechSynthesis' in window;
  const [speaking, setSpeaking] = useState(false);
  const [stalled, setStalled] = useState(false);
  // Chrome may garbage-collect an unreferenced utterance mid-speech, and then onend never fires.
  const utteranceRef = useRef<SpeechSynthesisUtterance | null>(null);
  const timersRef = useRef<number[]>([]);

  const clearTimers = () => {
    timersRef.current.forEach((id) => window.clearTimeout(id));
    timersRef.current = [];
  };

  const cancel = useCallback(() => {
    clearTimers();
    if (supported) window.speechSynthesis.cancel();
    setSpeaking(false);
  }, [supported]);

  /** onDone fires when reading finishes, fails or stalls, not when cancel() interrupts it. */
  const speak = useCallback((text: string, lang: string, onDone?: () => void, options: SpeakOptions = {}) => {
    if (!supported) {
      onDone?.();
      return;
    }
    cancel();
    const utterance = buildUtterance(text, lang, options);
    utteranceRef.current = utterance;
    const finish = (notify: boolean) => {
      clearTimers();
      setSpeaking(false);
      if (notify) onDone?.();
    };
    utterance.onstart = () => {
      clearTimers();
      setStalled(false);
    };
    utterance.onend = () => finish(true);
    utterance.onerror = (event) => finish(event.error !== 'interrupted' && event.error !== 'canceled');
    setSpeaking(true);
    const onStall = () => {
      utteranceRef.current = null;
      window.speechSynthesis.cancel();
      setStalled(true);
      finish(true);
    };
    const start = () => {
      window.speechSynthesis.speak(utterance);
      timersRef.current.push(window.setTimeout(onStall, TTS_LIMITS.START_TIMEOUT_MS));
    };
    timersRef.current.push(window.setTimeout(start, TTS_LIMITS.RESTART_DELAY_MS));
  }, [supported, cancel]);

  useEffect(() => cancel, [cancel]);

  return { supported, speaking, stalled, speak, cancel };
}
