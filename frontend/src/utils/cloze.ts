import { cleanTerm, normalizeWords } from './text';

export interface Cloze {
  before: string;
  answer: string;
  after: string;
}

/** Hides the term inside the sentence (first match, case-insensitive). null when the term is not in it. */
export function makeCloze(sentence: string | null | undefined, term: string): Cloze | null {
  const answer = cleanTerm(term);
  if (!sentence || !answer) return null;
  const start = sentence.toLowerCase().indexOf(answer.toLowerCase());
  if (start < 0) return null;
  return { before: sentence.slice(0, start), answer: sentence.slice(start, start + answer.length), after: sentence.slice(start + answer.length) };
}

/** Words hidden when a whole sentence was saved (e.g. a sample dialogue line). */
const SENTENCE_GAP_WORDS = 3;
const MIN_WORDS_FOR_PARTIAL_GAP = 4;

/** Hides a short chunk from the middle of a sentence (about a third in), so a saved sentence can still be practised. */
export function sentenceCloze(sentence: string): Cloze {
  const words = [...sentence.matchAll(/\S+/g)];
  if (words.length < MIN_WORDS_FOR_PARTIAL_GAP) return { before: '', answer: sentence, after: '' };
  const first = Math.floor(words.length / 3);
  const last = Math.min(words.length, first + SENTENCE_GAP_WORDS) - 1;
  const start = words[first].index ?? 0;
  const lastWord = words[last];
  const end = (lastWord.index ?? 0) + cleanTerm(lastWord[0]).length + lastWord[0].indexOf(cleanTerm(lastWord[0]));
  return { before: sentence.slice(0, start), answer: sentence.slice(start, end), after: sentence.slice(end) };
}

/** First sentence of the item that contains its text: the example, then the sentence it was saved from. */
export function clozeFor(item: { text: string; example?: string | null; sourceSentence?: string | null }): Cloze | null {
  const cloze = makeCloze(item.example, item.text) ?? makeCloze(item.sourceSentence, item.text);
  const wholeSentence = cloze && !cloze.before.trim() && !normalizeWords(cloze.after);
  return wholeSentence ? sentenceCloze(cloze.answer) : cloze;
}

/** Ignores case, punctuation and extra spaces. */
export const isClozeCorrect = (input: string, answer: string): boolean =>
  normalizeWords(input) !== '' && normalizeWords(input) === normalizeWords(answer);
