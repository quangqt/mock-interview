import { useCallback, useMemo, useState } from 'react';
import { checkStep, isExercise, type Step } from '../utils/lessonBuilder';

export type StepResult = 'RIGHT' | 'WRONG' | null;

/**
 * Runs a lesson: one step at a time, a wrong exercise comes back at the end (Duolingo style).
 * correct = exercises right on the first try; total = exercises tried (skipped speaking steps are left out).
 */
export function useLessonRun(steps: Step[]) {
  const [queue, setQueue] = useState<Step[]>(steps);
  const [pos, setPos] = useState(0);
  const [value, setValue] = useState('');
  const [result, setResult] = useState<StepResult>(null);
  const [attempted, setAttempted] = useState<Set<string>>(() => new Set());
  const [correct, setCorrect] = useState(0);

  const step = queue[pos] ?? null;
  const exercise = step ? isExercise(step) : false;

  const check = useCallback(() => {
    if (!step || result) return;
    const right = checkStep(step, value);
    if (!attempted.has(step.key)) {
      setAttempted(new Set(attempted).add(step.key));
      if (right) setCorrect((c) => c + 1);
    }
    if (!right) setQueue((q) => [...q, step]);
    setResult(right ? 'RIGHT' : 'WRONG');
  }, [step, value, result, attempted]);

  const next = useCallback(() => {
    setPos((p) => p + 1);
    setValue('');
    setResult(null);
  }, []);

  /** Leaves a speaking step out of the score (no mic, or not a good place to speak). */
  const skip = useCallback(() => {
    if (step) setQueue((q) => q.filter((s, i) => i <= pos || s.key !== step.key));
    next();
  }, [step, pos, next]);

  const progress = useMemo(() => (queue.length === 0 ? 0 : pos / queue.length), [pos, queue.length]);

  return { step, position: pos, exercise, value, setValue, result, check, next, skip, progress, finished: pos >= queue.length,
    correct, total: attempted.size };
}
