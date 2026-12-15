import { useTranslation } from 'react-i18next';
import type { StepResult } from '../../hooks/useLessonRun';

interface Props {
  result: StepResult;
  /** The correct answer, shown when the learner was wrong. */
  answer: string;
  canCheck: boolean;
  /** Steps that only need "Continue" (new word card, dialogue). */
  continueOnly: boolean;
  onCheck: () => void;
  onContinue: () => void;
}

/** The bar at the bottom: Check, then green (right) or red with the correct answer, then Continue. Enter does the same. */
export function CheckBar({ result, answer, canCheck, continueOnly, onCheck, onContinue }: Props) {
  const { t } = useTranslation();
  const state = result === 'RIGHT' ? 'right' : result === 'WRONG' ? 'wrong' : 'idle';
  const showContinue = continueOnly || result !== null;
  return (
    <footer className={`check-bar check-bar--${state}`}>
      <div className="check-bar__inner">
        <div className="check-bar__message" role="status" aria-live="polite">
          {result === 'RIGHT' && <strong className="check-bar__verdict">{t('learn.right')}</strong>}
          {result === 'WRONG' && (
            <>
              <strong className="check-bar__verdict">{t('learn.wrong')}</strong>
              <span className="check-bar__answer" lang="en">{answer}</span>
            </>
          )}
        </div>
        {showContinue ? (
          <button type="button" className="lesson-btn lesson-btn--go" onClick={onContinue}>{t('learn.continue')}</button>
        ) : (
          <button type="button" className="lesson-btn" disabled={!canCheck} onClick={onCheck}>{t('learn.check')}</button>
        )}
      </div>
    </footer>
  );
}
