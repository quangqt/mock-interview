import { APP_CONSTANTS } from '../constants/appConstants';
import { normalizeWords } from './text';

export interface ReadWord {
  text: string;
  read: boolean;
}

export interface ReadingResult {
  words: ReadWord[];
  /** Share of passage words the speech recognition heard, in percent. */
  accuracy: number;
}

/**
 * Compares the passage with what the speech recognition heard (longest common word sequence),
 * so the learner sees which words were skipped or not understood.
 */
export function checkReading(passage: string, heard: string): ReadingResult {
  const tokens = passage.split(/\s+/).filter(Boolean);
  const expected = tokens.map((t) => normalizeWords(t));
  const spoken = normalizeWords(heard).split(' ').filter(Boolean);
  const matched = lcsMatches(expected, spoken);
  const words = tokens.map((text, i) => ({ text, read: expected[i] === '' || matched.has(i) }));
  const countable = expected.filter((w) => w !== '').length;
  const accuracy = countable === 0 ? 0 : Math.round((matched.size / countable) * APP_CONSTANTS.PERCENT);
  return { words, accuracy };
}

/** Indexes of `a` that belong to a longest common subsequence with `b`. */
function lcsMatches(a: string[], b: string[]): Set<number> {
  const table = Array.from({ length: a.length + 1 }, () => new Array<number>(b.length + 1).fill(0));
  for (let i = a.length - 1; i >= 0; i--) {
    for (let j = b.length - 1; j >= 0; j--) {
      table[i][j] = a[i] !== '' && a[i] === b[j] ? table[i + 1][j + 1] + 1 : Math.max(table[i + 1][j], table[i][j + 1]);
    }
  }
  const result = new Set<number>();
  for (let i = 0, j = 0; i < a.length && j < b.length;) {
    if (a[i] !== '' && a[i] === b[j]) {
      result.add(i);
      i++;
      j++;
    } else if (table[i + 1][j] >= table[i][j + 1]) i++;
    else j++;
  }
  return result;
}
