import { LESSON } from '../constants/appConstants';
import type { Bilingual, CourseLesson, DialogueLine, LessonItem } from '../models/course';
import { makeCloze, type Cloze } from './cloze';
import { checkReading } from './readingCheck';
import { normalizeWords, sameAnswer } from './text';

/** One screen of a lesson. Every kind except INTRO and DIALOGUE is an exercise that is checked. */
export type Step =
  | { key: string; kind: 'INTRO'; item: LessonItem }
  | { key: string; kind: 'MEANING'; item: LessonItem; options: string[]; answer: string }
  | { key: string; kind: 'WORD'; item: LessonItem; options: string[]; answer: string }
  | { key: string; kind: 'LISTEN_PICK'; item: LessonItem; options: string[]; answer: string }
  | { key: string; kind: 'GAP'; item: LessonItem; cloze: Cloze }
  | { key: string; kind: 'ARRANGE'; sentence: Bilingual; tiles: string[] }
  | { key: string; kind: 'TYPE_HEARD'; sentence: Bilingual }
  | { key: string; kind: 'SPEAK'; sentence: Bilingual }
  | { key: string; kind: 'DIALOGUE'; lines: DialogueLine[] };

export type StepKind = Step['kind'];
export type ChoiceStep = Extract<Step, { kind: 'MEANING' | 'WORD' | 'LISTEN_PICK' }>;

export const isExercise = (step: Step): boolean => step.kind !== 'INTRO' && step.kind !== 'DIALOGUE';

/** Small seeded generator so a lesson is reproducible in tests. */
function random(seed: number): () => number {
  let a = seed >>> 0;
  return () => {
    a = (a + 0x6d2b79f5) >>> 0;
    let t = a;
    t = Math.imul(t ^ (t >>> 15), t | 1);
    t ^= t + Math.imul(t ^ (t >>> 7), t | 61);
    return ((t ^ (t >>> 14)) >>> 0) / 4294967296;
  };
}

function shuffle<T>(values: T[], rnd: () => number): T[] {
  const copy = [...values];
  for (let i = copy.length - 1; i > 0; i--) {
    const j = Math.floor(rnd() * (i + 1));
    [copy[i], copy[j]] = [copy[j], copy[i]];
  }
  return copy;
}

/** The right answer plus up to CHOICES - 1 different wrong ones, shuffled. */
function choices(answer: string, pool: string[], rnd: () => number): string[] {
  const wrong = shuffle([...new Set(pool)].filter((v) => v !== answer), rnd).slice(0, LESSON.CHOICES - 1);
  return shuffle([answer, ...wrong], rnd);
}

/** Words of a sentence as tiles: punctuation dropped, apostrophes kept ("I'd", "it's"). */
export function sentenceTiles(sentence: string): string[] {
  return sentence.split(/\s+/).map((w) => w.replace(/^[^\p{L}\p{N}']+|[^\p{L}\p{N}']+$/gu, '')).filter(Boolean);
}

function arrangeTiles(sentence: Bilingual, others: Bilingual[], rnd: () => number): string[] {
  const own = sentenceTiles(sentence.en);
  const ownWords = new Set(own.map((w) => normalizeWords(w)));
  const extra = [...new Set(others.flatMap((s) => sentenceTiles(s.en)))].filter((w) => !ownWords.has(normalizeWords(w)));
  return shuffle([...own, ...shuffle(extra, rnd).slice(0, LESSON.DISTRACTOR_TILES)], rnd);
}

/**
 * Builds the lesson: each item is introduced and checked right away (meaning), then every item is practised
 * again (English word from the meaning, or the gap in its example), a few by ear, then the sentences
 * (arrange tiles, type what you hear, say it) and the dialogue last.
 */
export function buildLesson(lesson: CourseLesson, seed = Date.now()): Step[] {
  const rnd = random(seed);
  const { items, sentences } = lesson;
  const meanings = items.map((i) => i.meaning.vi);
  const texts = items.map((i) => i.text);
  const steps: Step[] = items.flatMap((item): Step[] => [
    { key: `intro-${item.id}`, kind: 'INTRO', item },
    { key: `meaning-${item.id}`, kind: 'MEANING', item, answer: item.meaning.vi, options: choices(item.meaning.vi, meanings, rnd) },
  ]);
  shuffle(items, rnd).forEach((item, i) => steps.push(practice(item, i, texts, rnd)));
  shuffle(items, rnd).slice(0, LESSON.LISTEN_PICK_ITEMS).forEach((item) => steps.push(
    { key: `listen-${item.id}`, kind: 'LISTEN_PICK', item, answer: item.text, options: choices(item.text, texts, rnd) }));
  const [first, second, third] = sentences;
  if (first) steps.push({ key: 'arrange-0', kind: 'ARRANGE', sentence: first, tiles: arrangeTiles(first, sentences, rnd) });
  if (second) steps.push({ key: 'heard-1', kind: 'TYPE_HEARD', sentence: second });
  if (third) steps.push({ key: 'arrange-2', kind: 'ARRANGE', sentence: third, tiles: arrangeTiles(third, sentences, rnd) });
  if (first) steps.push({ key: 'speak-0', kind: 'SPEAK', sentence: first });
  if (lesson.dialogue.length > 0) steps.push({ key: 'dialogue', kind: 'DIALOGUE', lines: lesson.dialogue });
  return steps;
}

/** Even positions: pick the English for the meaning; odd: fill the gap in the example (when it contains the item). */
function practice(item: LessonItem, index: number, texts: string[], rnd: () => number): Step {
  const cloze = makeCloze(item.example.en, item.text);
  if (index % 2 === 1 && cloze) return { key: `gap-${item.id}`, kind: 'GAP', item, cloze };
  return { key: `word-${item.id}`, kind: 'WORD', item, answer: item.text, options: choices(item.text, texts, rnd) };
}

/** The answer to show when the learner got a step wrong. */
export function expectedAnswer(step: Step): string {
  switch (step.kind) {
    case 'MEANING':
    case 'WORD':
    case 'LISTEN_PICK':
      return step.answer;
    case 'GAP':
      return `${step.cloze.before}${step.cloze.answer}${step.cloze.after}`;
    case 'ARRANGE':
    case 'TYPE_HEARD':
    case 'SPEAK':
      return step.sentence.en;
    default:
      return '';
  }
}

/** Whether the value is right: exact option for choices, same words for typed/arranged answers, enough heard words when spoken. */
export function checkStep(step: Step, value: string): boolean {
  switch (step.kind) {
    case 'MEANING':
    case 'WORD':
    case 'LISTEN_PICK':
      return value === step.answer;
    case 'GAP':
      return sameAnswer(value, step.cloze.answer);
    case 'ARRANGE':
    case 'TYPE_HEARD':
      return sameAnswer(value, step.sentence.en);
    case 'SPEAK':
      return checkReading(step.sentence.en, value).accuracy >= LESSON.SPEAK_PASS_PERCENT;
    default:
      return true;
  }
}
