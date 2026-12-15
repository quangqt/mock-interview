import { useCallback, useRef, useState } from 'react';
import type { DialogLine } from '../models/dialog';
import { useDialogVoices } from './useDialogVoices';
import { useSpeechSynthesis } from './useSpeechSynthesis';

/** Reads dialogue lines aloud one after another, each speaker with their own voice. */
export function useDialogPlayer() {
  const tts = useSpeechSynthesis();
  const voices = useDialogVoices();
  const [current, setCurrent] = useState<number | null>(null);
  const stopped = useRef(false);

  const say = useCallback((line: DialogLine, onDone?: () => void) => {
    tts.speak(line.text, voices.lang, onDone, voices[line.speaker]);
  }, [tts, voices]);

  const playAll = useCallback((lines: DialogLine[], from = 0) => {
    stopped.current = false;
    const step = (i: number) => {
      if (stopped.current || i >= lines.length) {
        setCurrent(null);
        return;
      }
      setCurrent(i);
      say(lines[i], () => step(i + 1));
    };
    step(from);
  }, [say]);

  const stop = useCallback(() => {
    stopped.current = true;
    tts.cancel();
    setCurrent(null);
  }, [tts]);

  return { supported: tts.supported, current, playing: current !== null, say, playAll, stop };
}
