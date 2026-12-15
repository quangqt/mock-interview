import { useCallback, useEffect, useRef, useState } from 'react';
import { SPEECH_ERROR_NO_SPEECH, SubmitMode } from '../constants/enums';
import { useSilenceTimer } from './useSilenceTimer';
import { useSpeechRecognition } from './useSpeechRecognition';

type Speech = ReturnType<typeof useSpeechRecognition>;

export interface AnswerInputOptions {
  speechLocale: string;
  /** Live call loop: mic starts by itself, restarts if the browser ends it, answer sent by Done/Space or silence. */
  live: boolean;
  /** In live mode: the question has been read, start listening now. */
  autoListen: boolean;
  submitMode: SubmitMode;
  silenceSeconds: number;
  /** The question is being read aloud: keep the mic off so it does not record the interviewer. */
  micBlocked: boolean;
  /** spoken = at least part of the answer came from the microphone. */
  onSubmit: (answer: string, spoken: boolean) => void;
}

/** Answer text + voice input + the live-call submit rules, shared by normal and live mode. */
export function useAnswerInput({ speechLocale, live, autoListen, submitMode, silenceSeconds, micBlocked, onSubmit }: AnswerInputOptions) {
  const [text, setText] = useState('');
  const [pendingSubmit, setPendingSubmit] = useState(false);
  const [userPaused, setUserPaused] = useState(false);
  const textRef = useRef(text);
  textRef.current = text;
  const spokenRef = useRef(false);
  const resetSilenceRef = useRef<() => void>(() => undefined);

  const appendText = useCallback((spoken: string) => {
    spokenRef.current = true;
    setText((prev) => joinText(prev, spoken));
  }, []);
  const speech = useSpeechRecognition(appendText, { interim: live, onActivity: () => resetSilenceRef.current() });
  const silenceActive = live && submitMode === SubmitMode.SILENCE && speech.listening && !pendingSubmit;
  const silence = useSilenceTimer(silenceActive, silenceSeconds, () => {
    if (textRef.current.trim()) setPendingSubmit(true);
  });
  resetSilenceRef.current = silence.reset;

  const requestSubmit = useCallback(() => {
    if (textRef.current.trim() || speech.listening) setPendingSubmit(true);
  }, [speech.listening]);

  useSubmitWhenMicClosed({ pendingSubmit, setPendingSubmit, speech, textRef, spokenRef, setText, onSubmit });
  useAutoListen({ live, autoListen, userPaused, pendingSubmit, micBlocked, speech, speechLocale });
  useSpaceToSubmit(live && submitMode === SubmitMode.MANUAL, requestSubmit);

  const toggleMic = () => {
    setUserPaused(speech.listening);
    if (speech.listening) speech.stop();
    else speech.start(speechLocale);
  };

  const showCountdown = silenceActive && Boolean(text.trim());
  return { text, setText, speech, requestSubmit, toggleMic, pendingSubmit, secondsLeft: showCountdown ? silence.secondsLeft : null };
}

interface SubmitArgs {
  pendingSubmit: boolean;
  setPendingSubmit: (value: boolean) => void;
  speech: Speech;
  textRef: { current: string };
  spokenRef: { current: boolean };
  setText: (value: string) => void;
  onSubmit: (answer: string, spoken: boolean) => void;
}

/** Sending waits for the mic to close: Chrome delivers the last words only after stop(). Empty answers are never sent. */
function useSubmitWhenMicClosed({ pendingSubmit, setPendingSubmit, speech, textRef, spokenRef, setText, onSubmit }: SubmitArgs) {
  const { listening, stop } = speech;
  useEffect(() => {
    if (!pendingSubmit) return;
    if (listening) {
      stop();
      return;
    }
    setPendingSubmit(false);
    const answer = textRef.current.trim();
    if (!answer) return;
    const spoken = spokenRef.current;
    spokenRef.current = false;
    setText('');
    onSubmit(answer, spoken);
  }, [pendingSubmit, listening, stop, textRef, spokenRef, setText, setPendingSubmit, onSubmit]);
}

interface AutoListenArgs {
  live: boolean;
  autoListen: boolean;
  userPaused: boolean;
  pendingSubmit: boolean;
  micBlocked: boolean;
  speech: Speech;
  speechLocale: string;
}

/** Live mode keeps the mic on (Chrome may end recognition by itself) unless the user stopped it or an error occurred. */
function useAutoListen({ live, autoListen, userPaused, pendingSubmit, micBlocked, speech, speechLocale }: AutoListenArgs) {
  const blockingError = Boolean(speech.error) && speech.error !== SPEECH_ERROR_NO_SPEECH;
  const shouldListen = live && autoListen && speech.supported && !userPaused && !pendingSubmit && !blockingError && !micBlocked;
  const { listening, start, stop } = speech;
  useEffect(() => {
    if (micBlocked && listening) stop();
    else if (shouldListen && !listening) start(speechLocale);
  }, [micBlocked, shouldListen, listening, start, stop, speechLocale]);
}

const TYPING_TAGS = ['TEXTAREA', 'INPUT', 'SELECT', 'BUTTON'];

/** Space sends the answer in live mode, except while typing or when a button has focus. */
function useSpaceToSubmit(enabled: boolean, submit: () => void) {
  useEffect(() => {
    if (!enabled) return undefined;
    const onKey = (e: KeyboardEvent) => {
      const tag = (e.target as HTMLElement | null)?.tagName ?? '';
      if (e.code !== 'Space' || e.repeat || TYPING_TAGS.includes(tag)) return;
      e.preventDefault();
      submit();
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [enabled, submit]);
}

const joinText = (prev: string, spoken: string): string => (prev ? `${prev} ${spoken}` : spoken).trim();
