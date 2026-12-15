import { describe, expect, it } from 'vitest';
import type { CourseLesson } from '../models/course';
import { buildLesson, checkStep, expectedAnswer, isExercise, sentenceTiles, type Step } from './lessonBuilder';
import { normalizeWords, sameAnswer } from './text';

const item = (n: number, text: string, example: string) => ({
  id: `l-i${n}`, text, type: 'PHRASE' as const,
  meaning: { en: `meaning ${n}`, vi: `nghĩa ${n}` }, example: { en: example, vi: `ví dụ ${n}` },
});

const lesson: CourseLesson = {
  id: 'l', title: { en: 'Lesson', vi: 'Bài' },
  items: [
    item(1, "I'd like", "I'd like a cappuccino, please."),
    item(2, 'to go', 'Can I get a latte to go?'),
    item(3, 'for here', 'Is that for here or to go?'),
    item(4, 'large', 'Can I have a large iced tea?'),
    item(5, 'anything else', 'Anything else for you today?'),
  ],
  sentences: [
    { en: "I'd like a large coffee, please.", vi: 'Cho tôi một ly cà phê lớn.' },
    { en: 'Is this for here or to go?', vi: 'Dùng tại chỗ hay mang đi?' },
    { en: "No, that's all. Thank you.", vi: 'Không, vậy thôi. Cảm ơn.' },
  ],
  dialogue: [
    { speaker: 'A', en: 'Hi, what can I get for you?', vi: 'Chào anh, anh dùng gì ạ?' },
    { speaker: 'B', en: "I'd like a large latte, please.", vi: 'Cho tôi một ly latte lớn.' },
  ],
};

const itemOf = (step: Step) => ('item' in step ? step.item.id : null);

describe('buildLesson', () => {
  const steps = buildLesson(lesson, 42);

  it('introduces each item before it is first practised', () => {
    lesson.items.forEach((it) => {
      const intro = steps.findIndex((s) => s.kind === 'INTRO' && s.item.id === it.id);
      const first = steps.findIndex((s) => isExercise(s) && itemOf(s) === it.id);
      expect(intro).toBeGreaterThanOrEqual(0);
      expect(intro).toBeLessThan(first);
    });
  });

  it('practises every item at least twice and ends with the dialogue', () => {
    lesson.items.forEach((it) => expect(steps.filter((s) => isExercise(s) && itemOf(s) === it.id).length).toBeGreaterThanOrEqual(2));
    expect(steps[steps.length - 1].kind).toBe('DIALOGUE');
    expect(steps.filter((s) => s.kind === 'SPEAK')).toHaveLength(1);
  });

  it('gives four different choices that include the answer', () => {
    steps.forEach((s) => {
      if (s.kind !== 'MEANING' && s.kind !== 'WORD' && s.kind !== 'LISTEN_PICK') return;
      expect(s.options).toHaveLength(4);
      expect(new Set(s.options).size).toBe(4);
      expect(s.options).toContain(s.answer);
    });
  });

  it('arrange tiles hold the sentence words plus distractors that are not in it', () => {
    const arrange = steps.filter((s): s is Extract<Step, { kind: 'ARRANGE' }> => s.kind === 'ARRANGE');
    expect(arrange).toHaveLength(2);
    arrange.forEach((s) => {
      const own = sentenceTiles(s.sentence.en);
      const extra = [...s.tiles];
      own.forEach((w) => extra.splice(extra.indexOf(w), 1));
      expect(extra.length).toBeGreaterThanOrEqual(2);
      expect(extra.length).toBeLessThanOrEqual(3);
      extra.forEach((w) => expect(own.map(normalizeWords)).not.toContain(normalizeWords(w)));
    });
  });

  it('is the same for the same seed', () => {
    expect(buildLesson(lesson, 42).map((s) => s.key)).toEqual(steps.map((s) => s.key));
  });
});

describe('answers', () => {
  it('ignore case, punctuation, curly apostrophes and spaces', () => {
    expect(sameAnswer("i’d like a large coffee please", "I'd like a large coffee, please.")).toBe(true);
    expect(sameAnswer('  Is this for   here or to go ', 'Is this for here or to go?')).toBe(true);
    expect(sameAnswer('', '...')).toBe(false);
    expect(sameAnswer('I like a large coffee', "I'd like a large coffee")).toBe(false);
  });

  it('tiles drop punctuation but keep apostrophes', () => {
    expect(sentenceTiles("No, that's all. Thank you.")).toEqual(['No', "that's", 'all', 'Thank', 'you']);
  });
});

describe('real course content', async () => {
  const daily = (await import('../../../backend/src/main/resources/course/daily.json')).default as { units: { lessons: CourseLesson[] }[] };
  const it2 = (await import('../../../backend/src/main/resources/course/it.json')).default as { units: { lessons: CourseLesson[] }[] };
  const lessons = [...daily.units, ...it2.units].flatMap((u) => u.lessons);

  it('builds every lesson with valid choices and at least one distractor tile', () => {
    expect(lessons).toHaveLength(36);
    lessons.forEach((l) => {
      const steps = buildLesson(l, 7);
      steps.forEach((s) => {
        if ('options' in s) expect(new Set(s.options).size, `${l.id} ${s.key}`).toBe(4);
        if (s.kind === 'ARRANGE') expect(s.tiles.length, `${l.id} ${s.key}`).toBeGreaterThan(sentenceTiles(s.sentence.en).length);
        if (s.kind === 'GAP') expect(s.cloze.answer.toLowerCase()).toBe(s.item.text.toLowerCase());
      });
    });
  });
});

describe('checkStep', () => {
  const steps = buildLesson(lesson, 3);
  const find = <K extends Step['kind']>(kind: K) => steps.find((s) => s.kind === kind) as Extract<Step, { kind: K }>;

  it('accepts the right answer for every kind and rejects a wrong one', () => {
    const meaning = find('MEANING');
    expect(checkStep(meaning, meaning.answer)).toBe(true);
    expect(checkStep(meaning, meaning.options.find((o) => o !== meaning.answer)!)).toBe(false);
    const arrange = find('ARRANGE');
    expect(checkStep(arrange, sentenceTiles(arrange.sentence.en).join(' '))).toBe(true);
    expect(checkStep(arrange, sentenceTiles(arrange.sentence.en).reverse().join(' '))).toBe(false);
    const heard = find('TYPE_HEARD');
    expect(checkStep(heard, heard.sentence.en.toUpperCase())).toBe(true);
    expect(expectedAnswer(heard)).toBe(heard.sentence.en);
  });

  it('counts a spoken sentence as right when most words were heard', () => {
    const speak = find('SPEAK');
    expect(checkStep(speak, "I'd like a large coffee please")).toBe(true);
    expect(checkStep(speak, 'coffee')).toBe(false);
  });
});
