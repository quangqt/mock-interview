import { useState, type FormEvent } from 'react';
import { useTranslation } from 'react-i18next';
import { ReviewGrade } from '../constants/enums';
import { isClozeCorrect, type Cloze } from '../utils/cloze';
import { ListenButton } from './ListenButton';

interface Props {
  cloze: Cloze;
  /** Called once the learner checked the answer, with the grade to suggest. */
  onChecked: (suggested: ReviewGrade) => void;
}

/** Fill the gap: the item is hidden in its own example sentence. */
export function ClozeExercise({ cloze, onChecked }: Props) {
  const { t } = useTranslation();
  const [input, setInput] = useState('');
  const [result, setResult] = useState<boolean | null>(null);
  const sentence = `${cloze.before}${cloze.answer}${cloze.after}`;

  const check = (e?: FormEvent) => {
    e?.preventDefault();
    const correct = isClozeCorrect(input, cloze.answer);
    setResult(correct);
    onChecked(correct ? ReviewGrade.GOOD : ReviewGrade.AGAIN);
  };

  return (
    <form className="exercise" onSubmit={check}>
      <p className="muted small">{t('review.clozeHint')}</p>
      <p className="exercise__sentence">
        {cloze.before}
        <input className="input input--inline" value={input} disabled={result !== null} autoFocus
          size={Math.max(cloze.answer.length, 6)} aria-label={t('review.gap')} onChange={(e) => setInput(e.target.value)} />
        {cloze.after}
      </p>
      {result === null ? (
        <div className="exercise__actions">
          <button type="submit" className="btn btn--primary">{t('review.check')}</button>
          <button type="button" className="btn btn--link" onClick={() => check()}>{t('review.showAnswer')}</button>
        </div>
      ) : (
        <div className={`exercise__result ${result ? 'is-correct' : 'is-wrong'}`}>
          <strong>{result ? t('review.correct') : t('review.answerWas', { answer: cloze.answer })}</strong>
          <span>{sentence}</span>
          <ListenButton text={sentence} />
        </div>
      )}
    </form>
  );
}
