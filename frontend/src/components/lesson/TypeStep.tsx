import { useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import type { Step } from '../../utils/lessonBuilder';
import { SpeakerButton } from './SpeakerButton';

type TypeKind = Extract<Step, { kind: 'TYPE_HEARD' | 'GAP' }>;

interface Props {
  step: TypeKind;
  value: string;
  onChange: (value: string) => void;
  locked: boolean;
  say: (text: string, slow?: boolean) => void;
}

/** Type what you hear, or fill the gap in an example sentence. Enter checks (handled by the lesson screen). */
export function TypeStep({ step, value, onChange, locked, say }: Props) {
  const { t } = useTranslation();
  const heard = step.kind === 'TYPE_HEARD';
  const text = heard ? step.sentence.en : step.item.example.en;
  useEffect(() => {
    if (heard) say(text);
  }, [step.key]); // eslint-disable-line react-hooks/exhaustive-deps -- once per step

  if (heard) {
    return (
      <div className="type-step">
        <p className="lesson__prompt-label">{t('learn.prompt.TYPE_HEARD')}</p>
        <SpeakerButton onPlay={() => say(text)} onSlow={() => say(text, true)} />
        <textarea className="lesson__input" rows={2} value={value} disabled={locked} autoFocus lang="en"
          placeholder={t('learn.typeHere')} aria-label={t('learn.yourAnswer')} onChange={(e) => onChange(e.target.value)} />
      </div>
    );
  }
  return (
    <div className="type-step">
      <p className="lesson__prompt-label">{t('learn.prompt.GAP')}</p>
      <p className="gap-sentence" lang="en">
        {step.cloze.before}
        <input className="gap-sentence__input" value={value} disabled={locked} autoFocus aria-label={t('learn.yourAnswer')}
          size={Math.max(step.cloze.answer.length, 5)} onChange={(e) => onChange(e.target.value)} />
        {step.cloze.after}
      </p>
      <p className="muted gap-sentence__hint">{step.item.example.vi}</p>
    </div>
  );
}
