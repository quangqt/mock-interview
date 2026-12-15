import { useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import type { StepResult } from '../../hooks/useLessonRun';
import type { ChoiceStep as Step } from '../../utils/lessonBuilder';
import { SpeakerButton } from './SpeakerButton';

interface Props {
  step: Step;
  value: string;
  onChange: (value: string) => void;
  result: StepResult;
  say: (text: string, slow?: boolean) => void;
}

/** Pick one of four: the meaning of a word, the word for a meaning, or the phrase you heard. Keys 1-4 pick. */
export function ChoiceStep({ step, value, onChange, result, say }: Props) {
  const { t } = useTranslation();
  const listen = step.kind === 'LISTEN_PICK';
  useEffect(() => {
    if (listen) say(step.item.text);
  }, [step.key]); // eslint-disable-line react-hooks/exhaustive-deps -- once per step

  useEffect(() => {
    const onKey = (e: KeyboardEvent) => {
      const index = Number(e.key) - 1;
      if (!result && index >= 0 && index < step.options.length) onChange(step.options[index]);
    };
    window.addEventListener('keydown', onKey);
    return () => window.removeEventListener('keydown', onKey);
  }, [step, result, onChange]);

  return (
    <div className="choice-step">
      <p className="lesson__prompt-label">{t(`learn.prompt.${step.kind}`)}</p>
      {step.kind === 'MEANING' && <h2 className="lesson__prompt" lang="en">{step.item.text}</h2>}
      {step.kind === 'WORD' && <h2 className="lesson__prompt">{step.item.meaning.vi}</h2>}
      {listen && <SpeakerButton onPlay={() => say(step.item.text)} onSlow={() => say(step.item.text, true)} />}
      <div className="choices" role="radiogroup">
        {step.options.map((option, i) => {
          const state = result && option === step.answer ? 'is-answer' : result && option === value ? 'is-wrong' : option === value ? 'is-picked' : '';
          return (
            <button key={option} type="button" role="radio" aria-checked={option === value} disabled={result !== null}
              className={`choice ${state}`} onClick={() => onChange(option)} lang={step.kind === 'MEANING' ? 'vi' : 'en'}>
              <span className="choice__key">{i + 1}</span>
              <span>{option}</span>
            </button>
          );
        })}
      </div>
    </div>
  );
}
