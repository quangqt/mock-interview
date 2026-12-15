import { splitByTerms } from '../utils/highlight';

interface Props {
  text: string;
  terms: readonly string[];
  /** CSS modifier for marked parts, e.g. "mistake" or "learn" (class mark--<variant>). */
  variant: 'mistake' | 'learn';
}

/** A sentence with some words marked (mistakes in red, things to learn in yellow). */
export function MarkedText({ text, terms, variant }: Props) {
  return (
    <>
      {splitByTerms(text, terms).map((segment, i) =>
        segment.mark === undefined ? <span key={i}>{segment.text}</span> : <mark key={i} className={`mark mark--${variant}`}>{segment.text}</mark>,
      )}
    </>
  );
}
