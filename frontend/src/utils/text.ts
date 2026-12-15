/** Lower case, no punctuation, single spaces: used to compare what the learner typed or said. */
export const normalizeWords = (value: string): string =>
  value.toLowerCase().replace(/[’']/g, "'").replace(/[^\p{L}\p{N}' ]+/gu, ' ').replace(/\s+/g, ' ').trim();

/** Drops quotes, ellipsis and punctuation around a term written by the model ("I have been working on..."). */
export const cleanTerm = (term: string): string => term.replace(/^[\s"'“”‘’.…,;:!?-]+|[\s"'“”‘’.…,;:!?-]+$/g, '');

/** Same words, ignoring case, punctuation, curly apostrophes and extra spaces; an empty answer never matches. */
export const sameAnswer = (input: string, expected: string): boolean =>
  normalizeWords(input) !== '' && normalizeWords(input) === normalizeWords(expected);
