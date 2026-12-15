import { CALL_SETTINGS_LIMITS, VOICE_RATE_LIMITS } from '../constants/appConstants';
import { CallMode, LanguageCode, SubmitMode } from '../constants/enums';
import { DEFAULT_CALL_SETTINGS, type CallSettings } from '../models/callSettings';

/** Turns any stored value into valid settings: unknown fields fall back to defaults, seconds are clamped. */
export function normalizeCallSettings(raw: unknown): CallSettings {
  const value = (raw && typeof raw === 'object' ? raw : {}) as Record<string, unknown>;
  return {
    hideText: typeof value.hideText === 'boolean' ? value.hideText : DEFAULT_CALL_SETTINGS.hideText,
    mode: pickEnum(CallMode, value.mode, DEFAULT_CALL_SETTINGS.mode),
    submitMode: pickEnum(SubmitMode, value.submitMode, DEFAULT_CALL_SETTINGS.submitMode),
    silenceSeconds: clampSeconds(value.silenceSeconds),
    voices: normalizeVoices(value.voices),
    rate: clampRate(value.rate),
  };
}

export function parseCallSettings(json: string | null): CallSettings {
  if (!json) return DEFAULT_CALL_SETTINGS;
  try {
    return normalizeCallSettings(JSON.parse(json));
  } catch {
    return DEFAULT_CALL_SETTINGS;
  }
}

export function clampSeconds(value: unknown): number {
  if (typeof value !== 'number' || !Number.isFinite(value)) return DEFAULT_CALL_SETTINGS.silenceSeconds;
  const { SILENCE_MIN_SECONDS, SILENCE_MAX_SECONDS } = CALL_SETTINGS_LIMITS;
  return Math.min(SILENCE_MAX_SECONDS, Math.max(SILENCE_MIN_SECONDS, Math.round(value)));
}

export function clampRate(value: unknown): number {
  if (typeof value !== 'number' || !Number.isFinite(value)) return DEFAULT_CALL_SETTINGS.rate;
  const { MIN, MAX, STEP } = VOICE_RATE_LIMITS;
  const stepped = Math.round(value / STEP) * STEP;
  return Number(Math.min(MAX, Math.max(MIN, stepped)).toFixed(1));
}

/** Keeps only non-empty string voice ids for known interview languages. */
function normalizeVoices(raw: unknown): CallSettings['voices'] {
  if (!raw || typeof raw !== 'object') return {};
  const value = raw as Record<string, unknown>;
  return Object.values(LanguageCode).reduce<CallSettings['voices']>((voices, language) => {
    const id = value[language];
    return typeof id === 'string' && id ? { ...voices, [language]: id } : voices;
  }, {});
}

function pickEnum<T extends string>(values: Record<string, T>, value: unknown, fallback: T): T {
  return Object.values(values).includes(value as T) ? (value as T) : fallback;
}
