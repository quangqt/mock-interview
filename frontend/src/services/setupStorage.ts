import { EMPTY_JSON_OBJECT, STORAGE_KEYS } from '../constants/storageKeys';
import type { CreateSessionRequest } from '../models/session';

/** Remembers the last setup form so the user does not retype it. */
export const setupStorage = {
  load(): Partial<CreateSessionRequest> {
    try {
      return JSON.parse(localStorage.getItem(STORAGE_KEYS.LAST_SETUP) ?? EMPTY_JSON_OBJECT);
    } catch {
      return {};
    }
  },
  save(request: CreateSessionRequest): void {
    localStorage.setItem(STORAGE_KEYS.LAST_SETUP, JSON.stringify(request));
  },
};
