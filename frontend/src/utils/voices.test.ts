import { describe, expect, it } from 'vitest';
import { LanguageCode } from '../constants/enums';
import { groupVoices, resolveVoice, type VoiceLike } from './voices';

const voice = (voiceURI: string, lang: string, isDefault = false): VoiceLike => ({ voiceURI, name: voiceURI, lang, default: isDefault });
const samantha = voice('Samantha', 'en-US', true);
const daniel = voice('Daniel', 'en-GB');
const linh = voice('Linh', 'vi-VN');
const linhUnderscore = voice('Linh2', 'vi_VN');
const all = [daniel, linh, samantha, linhUnderscore];

describe('voices', () => {
  it('puts voices of the interview language first, default voice on top', () => {
    const { matching, others } = groupVoices(all, LanguageCode.EN);
    expect(matching.map((v) => v.voiceURI)).toEqual(['Samantha', 'Daniel']);
    expect(others.map((v) => v.voiceURI)).toEqual(['Linh', 'Linh2']);
  });

  it('matches vi-VN and vi_VN for Vietnamese', () => {
    expect(groupVoices(all, LanguageCode.VI).matching).toHaveLength(2);
  });

  it('uses the chosen voice, even from another language', () => {
    expect(resolveVoice(all, LanguageCode.VI, 'Daniel')).toBe(daniel);
  });

  it('falls back to the first voice of the language when the choice is gone or empty', () => {
    expect(resolveVoice(all, LanguageCode.VI, 'Gone')).toBe(linh);
    expect(resolveVoice(all, LanguageCode.VI)).toBe(linh);
  });

  it('returns nothing (never an English voice) when no Vietnamese voice exists', () => {
    expect(resolveVoice([samantha, daniel], LanguageCode.VI)).toBeUndefined();
  });
});
