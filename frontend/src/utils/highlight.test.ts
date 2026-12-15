import { describe, expect, it } from 'vitest';
import { splitByTerms } from './highlight';

describe('splitByTerms', () => {
  it('marks every term case-insensitively and keeps the rest', () => {
    const segments = splitByTerms('I have been working on Kafka. Kafka is great.', ['kafka', 'have been working']);
    expect(segments).toEqual([
      { text: 'I ' },
      { text: 'have been working', mark: 1 },
      { text: ' on ' },
      { text: 'Kafka', mark: 0 },
      { text: '. ' },
      { text: 'Kafka', mark: 0 },
      { text: ' is great.' },
    ]);
  });

  it('prefers the longest term and escapes regex characters', () => {
    expect(splitByTerms('Use C++ (really)', ['C++', 'C++ (really)'])).toEqual([{ text: 'Use ' }, { text: 'C++ (really)', mark: 1 }]);
  });

  it('ignores ellipsis and quotes around a term', () => {
    expect(splitByTerms('I have been working with Java.', ['"I have been working with..."'])).toEqual([
      { text: 'I have been working with', mark: 0 },
      { text: ' Java.' },
    ]);
  });

  it('returns the text unchanged without usable terms', () => {
    expect(splitByTerms('Hello', ['', '  '])).toEqual([{ text: 'Hello' }]);
    expect(splitByTerms('', ['a'])).toEqual([]);
  });
});
