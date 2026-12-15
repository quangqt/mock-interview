import { useCallback, useEffect, useRef, useState } from 'react';

const getRecognitionClass = (): SpeechRecognitionConstructor | undefined =>
  window.SpeechRecognition ?? window.webkitSpeechRecognition;

/** Error code reported when start() throws (e.g. InvalidStateError) instead of firing onerror. */
const START_FAILED = 'start-failed';

export interface SpeechRecognitionOptions {
  /** Also receive in-progress results (only used to signal activity; text is still delivered when final). */
  interim?: boolean;
  /** Called on every result, interim or final: the user is speaking. */
  onActivity?: () => void;
}

/** Browser speech-to-text (Chrome/Edge). Free, no key; Chrome sends audio to Google's speech service. */
export function useSpeechRecognition(onText: (text: string) => void, options: SpeechRecognitionOptions = {}) {
  const optionsRef = useRef(options);
  optionsRef.current = options;
  const [listening, setListening] = useState(false);
  const [error, setError] = useState<string | null>(null);
  const recognitionRef = useRef<SpeechRecognitionInstance | null>(null);
  const supported = Boolean(getRecognitionClass());

  /** Asks the browser to stop; `listening` turns false on its onend, after the last final words arrive. */
  const stop = useCallback(() => {
    if (recognitionRef.current) recognitionRef.current.stop();
    else setListening(false);
  }, []);

  const start = useCallback((lang: string) => {
    const RecognitionClass = getRecognitionClass();
    if (!RecognitionClass) return;
    recognitionRef.current?.abort();
    setError(null);
    // Events from an older (aborted) instance must not change the state of the current one.
    const isCurrent = () => recognitionRef.current === recognition;
    const handlers = {
      onText: (text: string) => isCurrent() && onText(text),
      onActivity: () => isCurrent() && optionsRef.current.onActivity?.(),
      onEnd: () => isCurrent() && setListening(false),
      onError: (code: string) => isCurrent() && setError(code),
    };
    const recognition = createRecognition(RecognitionClass, lang, Boolean(optionsRef.current.interim), handlers);
    recognitionRef.current = recognition;
    try {
      recognition.start();
      setListening(true);
    } catch (e) {
      console.error('[speech] start failed', e);
      setError(START_FAILED);
    }
  }, [onText]);

  useEffect(() => () => recognitionRef.current?.abort(), []);

  return { supported, listening, error, start, stop };
}

interface RecognitionHandlers {
  onText: (text: string) => unknown;
  onActivity: () => unknown;
  onEnd: () => unknown;
  onError: (code: string) => unknown;
}

function createRecognition(
  RecognitionClass: SpeechRecognitionConstructor,
  lang: string,
  interim: boolean,
  { onText, onActivity, onEnd, onError }: RecognitionHandlers,
): SpeechRecognitionInstance {
  const recognition = new RecognitionClass();
  recognition.lang = lang;
  recognition.continuous = true;
  recognition.interimResults = interim;
  recognition.onresult = (event) => {
    onActivity();
    const text = collectFinalText(event);
    if (text) onText(text);
  };
  recognition.onend = onEnd;
  recognition.onerror = (event) => {
    console.warn('[speech] recognition error:', event.error);
    if (event.error !== 'aborted') onError(event.error);
    onEnd();
  };
  return recognition;
}

function collectFinalText(event: SpeechRecognitionEvent): string {
  const parts: string[] = [];
  for (let i = event.resultIndex; i < event.results.length; i++) {
    if (event.results[i].isFinal) parts.push(event.results[i][0].transcript);
  }
  return parts.join(' ').trim();
}
