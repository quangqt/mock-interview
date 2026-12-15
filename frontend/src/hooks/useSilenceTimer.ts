import { useCallback, useEffect, useRef, useState } from 'react';
import { CALL_SETTINGS_LIMITS } from '../constants/appConstants';

const TICK_MS = 250;

/**
 * Calls onTimeout after `seconds` without a reset() while active.
 * Returns the seconds left (rounded up) so the UI can show a countdown.
 */
export function useSilenceTimer(active: boolean, seconds: number, onTimeout: () => void) {
  const lastActivityRef = useRef(Date.now());
  const onTimeoutRef = useRef(onTimeout);
  const [secondsLeft, setSecondsLeft] = useState(seconds);
  onTimeoutRef.current = onTimeout;

  const reset = useCallback(() => {
    lastActivityRef.current = Date.now();
    setSecondsLeft(seconds);
  }, [seconds]);

  useEffect(() => {
    if (!active) return undefined;
    reset();
    const timer = window.setInterval(() => {
      const leftMs = seconds * CALL_SETTINGS_LIMITS.MS_PER_SECOND - (Date.now() - lastActivityRef.current);
      setSecondsLeft(Math.max(0, Math.ceil(leftMs / CALL_SETTINGS_LIMITS.MS_PER_SECOND)));
      if (leftMs <= 0) {
        lastActivityRef.current = Date.now();
        onTimeoutRef.current();
      }
    }, TICK_MS);
    return () => window.clearInterval(timer);
  }, [active, seconds, reset]);

  return { reset, secondsLeft };
}
