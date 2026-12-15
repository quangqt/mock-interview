import { describe, expect, it } from 'vitest';
import { clozeFor, isClozeCorrect, makeCloze, sentenceCloze } from './cloze';
import { checkReading } from './readingCheck';

describe('cloze', () => {
  it('hides the term case-insensitively and keeps the original casing as answer', () => {
    expect(makeCloze('I really Look forward to it.', 'look forward to...')).toEqual({ before: 'I really ', answer: 'Look forward to', after: ' it.' });
  });

  it('falls back to the source sentence and returns null when the term is nowhere', () => {
    expect(clozeFor({ text: 'spin up', example: 'No match here', sourceSentence: 'We spin up a pod.' })?.answer).toBe('spin up');
    expect(clozeFor({ text: 'spin up', example: null, sourceSentence: 'nothing' })).toBeNull();
  });

  it('accepts answers that differ only in case, punctuation or spaces', () => {
    expect(isClozeCorrect('  look  Forward to! ', 'Look forward to')).toBe(true);
    expect(isClozeCorrect('look for', 'Look forward to')).toBe(false);
    expect(isClozeCorrect('', '')).toBe(false);
  });
});

describe('checkReading', () => {
  it('marks words that were not heard and computes accuracy', () => {
    const result = checkReading('Hello, my dear friend.', 'hello my friend');
    expect(result.words.map((w) => w.read)).toEqual([true, true, false, true]);
    expect(result.accuracy).toBe(75);
  });

  it('gives zero for an empty passage', () => {
    expect(checkReading('', 'anything').accuracy).toBe(0);
  });
});

describe('saved whole sentences', () => {
  it('hides a chunk from the middle instead of the whole sentence', () => {
    const c = sentenceCloze('Have you already sent your CV to us?');
    expect(c).toEqual({ before: 'Have you ', answer: 'already sent your', after: ' CV to us?' });
  });

  it('keeps trailing punctuation outside the gap and hides short sentences fully', () => {
    expect(sentenceCloze('Thanks, see you tomorrow.').answer).toBe('see you tomorrow');
    expect(sentenceCloze('Go straight on.').answer).toBe('Go straight on.');
  });

  it('is used by clozeFor when the item is the whole sentence', () => {
    const line = 'Is the position still available?';
    expect(clozeFor({ text: line, example: line })?.answer).toBe('the position still');
  });
});
