import { useCallback, useState } from 'react';
import { STORAGE_KEYS } from '../constants/storageKeys';
import type { CallSettings } from '../models/callSettings';
import { normalizeCallSettings, parseCallSettings } from '../utils/callSettings';

/** Interview practice settings (hide text, live call, submit mode), remembered in this browser. */
export function useCallSettings() {
  const [settings, setSettings] = useState<CallSettings>(() => parseCallSettings(localStorage.getItem(STORAGE_KEYS.CALL_SETTINGS)));

  const update = useCallback((patch: Partial<CallSettings>) => {
    setSettings((prev) => {
      const next = normalizeCallSettings({ ...prev, ...patch });
      localStorage.setItem(STORAGE_KEYS.CALL_SETTINGS, JSON.stringify(next));
      return next;
    });
  }, []);

  return { settings, update };
}
