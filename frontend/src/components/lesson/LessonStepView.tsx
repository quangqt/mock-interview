import type { StepResult } from '../../hooks/useLessonRun';
import type { Step } from '../../utils/lessonBuilder';
import { ArrangeStep } from './ArrangeStep';
import { ChoiceStep } from './ChoiceStep';
import { DialogueStep } from './DialogueStep';
import { IntroCard } from './IntroCard';
import { SpeakStep } from './SpeakStep';
import { TypeStep } from './TypeStep';

interface Props {
  step: Step;
  value: string;
  onChange: (value: string) => void;
  result: StepResult;
  say: (text: string, slow?: boolean) => void;
  onSkip: () => void;
}

/** Picks the screen for the step kind. */
export function LessonStepView({ step, value, onChange, result, say, onSkip }: Props) {
  const locked = result !== null;
  switch (step.kind) {
    case 'INTRO':
      return <IntroCard item={step.item} say={say} />;
    case 'MEANING':
    case 'WORD':
    case 'LISTEN_PICK':
      return <ChoiceStep step={step} value={value} onChange={onChange} result={result} say={say} />;
    case 'GAP':
    case 'TYPE_HEARD':
      return <TypeStep step={step} value={value} onChange={onChange} locked={locked} say={say} />;
    case 'ARRANGE':
      return <ArrangeStep sentence={step.sentence} tiles={step.tiles} locked={locked} onChange={onChange} />;
    case 'SPEAK':
      return <SpeakStep sentence={step.sentence} value={value} onChange={onChange} locked={locked} onSkip={onSkip} say={say} />;
    case 'DIALOGUE':
      return <DialogueStep lines={step.lines} />;
  }
}
