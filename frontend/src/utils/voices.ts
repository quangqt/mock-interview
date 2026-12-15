import { VOICE_LANG_PREFIXES, type LanguageCode } from '../constants/enums';

/** The subset of SpeechSynthesisVoice these helpers need (keeps them testable without a browser). */
export type VoiceLike = Pick<SpeechSynthesisVoice, 'voiceURI' | 'name' | 'lang' | 'default'>;

export function matchesLanguage(voice: VoiceLike, language: LanguageCode): boolean {
  return voice.lang.toLowerCase().startsWith(VOICE_LANG_PREFIXES[language]);
}

/** Voices for the language first (default voice on top), then every other voice; each group sorted by name. */
export function groupVoices<T extends VoiceLike>(voices: T[], language: LanguageCode): { matching: T[]; others: T[] } {
  const byName = (a: T, b: T) => Number(b.default) - Number(a.default) || a.name.localeCompare(b.name);
  return {
    matching: voices.filter((v) => matchesLanguage(v, language)).sort(byName),
    others: voices.filter((v) => !matchesLanguage(v, language)).sort(byName),
  };
}

/** The chosen voice if it still exists on this machine, otherwise the first voice for the language (or none). */
export function resolveVoice<T extends VoiceLike>(voices: T[], language: LanguageCode, chosenId?: string): T | undefined {
  const chosen = chosenId ? voices.find((v) => v.voiceURI === chosenId) : undefined;
  return chosen ?? groupVoices(voices, language).matching[0];
}
