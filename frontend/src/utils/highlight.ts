import { cleanTerm } from './text';

/** A piece of text; `mark` is the index of the term it matches, if any. */
export interface TextSegment {
  text: string;
  mark?: number;
}

const escapeRegExp = (value: string): string => value.replace(/[.*+?^${}()|[\]\\]/g, '\\$&');

/**
 * Splits text into plain and marked segments for the given terms (case-insensitive, longest term first,
 * no overlaps). Used to highlight mistakes, grammar structures and vocabulary inside sentences.
 */
export function splitByTerms(text: string, terms: readonly string[]): TextSegment[] {
  const usable = terms.map((term, index) => ({ term: cleanTerm(term ?? ''), index })).filter((t) => t.term.length > 0);
  if (!text || usable.length === 0) return text ? [{ text }] : [];
  usable.sort((a, b) => b.term.length - a.term.length);
  const pattern = new RegExp(usable.map((t) => escapeRegExp(t.term)).join('|'), 'gi');
  const segments: TextSegment[] = [];
  let last = 0;
  for (const match of text.matchAll(pattern)) {
    const start = match.index ?? 0;
    if (start > last) segments.push({ text: text.slice(last, start) });
    const found = usable.find((t) => t.term.toLowerCase() === match[0].toLowerCase());
    segments.push({ text: match[0], mark: found?.index });
    last = start + match[0].length;
  }
  if (last < text.length) segments.push({ text: text.slice(last) });
  return segments;
}
