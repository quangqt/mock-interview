import { describe, expect, it } from 'vitest';
import { CallMode, SubmitMode } from '../constants/enums';
import { DEFAULT_CALL_SETTINGS } from '../models/callSettings';
import { normalizeCallSettings, parseCallSettings } from './callSettings';

describe('call settings', () => {
  it('falls back to defaults for missing or corrupt storage', () => {
    expect(parseCallSettings(null)).toEqual(DEFAULT_CALL_SETTINGS);
    expect(parseCallSettings('{not json')).toEqual(DEFAULT_CALL_SETTINGS);
    expect(parseCallSettings('42')).toEqual(DEFAULT_CALL_SETTINGS);
  });

  it('defaults are normal mode, manual submit, 5 seconds, text visible', () => {
    expect(DEFAULT_CALL_SETTINGS).toEqual({
      hideText: false, mode: CallMode.NORMAL, submitMode: SubmitMode.MANUAL, silenceSeconds: 5, voices: {}, rate: 1,
    });
  });

  it('clamps silence seconds to 3..15', () => {
    expect(normalizeCallSettings({ silenceSeconds: 1 }).silenceSeconds).toBe(3);
    expect(normalizeCallSettings({ silenceSeconds: 99 }).silenceSeconds).toBe(15);
    expect(normalizeCallSettings({ silenceSeconds: 'x' }).silenceSeconds).toBe(5);
    expect(normalizeCallSettings({ silenceSeconds: 7.6 }).silenceSeconds).toBe(8);
  });

  it('rejects unknown enum values', () => {
    const s = normalizeCallSettings({ mode: 'VIDEO', submitMode: 'MAGIC', hideText: 'yes' });
    expect(s.mode).toBe(CallMode.NORMAL);
    expect(s.submitMode).toBe(SubmitMode.MANUAL);
    expect(s.hideText).toBe(false);
  });

  it('keeps a valid object unchanged', () => {
    const valid = { hideText: true, mode: CallMode.LIVE, submitMode: SubmitMode.SILENCE, silenceSeconds: 10, voices: { VI: 'linh' }, rate: 0.8 };
    expect(parseCallSettings(JSON.stringify(valid))).toEqual(valid);
  });

  it('keeps only string voice ids for known languages', () => {
    expect(normalizeCallSettings({ voices: { EN: 'samantha', VI: '', FR: 'x', JA: 3 } }).voices).toEqual({ EN: 'samantha' });
    expect(normalizeCallSettings({ voices: 'nope' }).voices).toEqual({});
  });

  it('clamps rate to 0.6..1.4 in 0.1 steps', () => {
    expect(normalizeCallSettings({ rate: 0.1 }).rate).toBe(0.6);
    expect(normalizeCallSettings({ rate: 3 }).rate).toBe(1.4);
    expect(normalizeCallSettings({ rate: 0.87 }).rate).toBe(0.9);
    expect(normalizeCallSettings({ rate: 'fast' }).rate).toBe(1);
  });
});
