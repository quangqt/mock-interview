import type { ReactNode } from 'react';
import { useTranslation } from 'react-i18next';
import { HighlightType, LanguageCode, NotebookItemType, SPEECH_LOCALES } from '../constants/enums';
import { useNotebookSave } from '../hooks/useNotebookSave';
import { useSpeechSynthesis, type SpeakOptions } from '../hooks/useSpeechSynthesis';
import type { SaveNotebookItemRequest } from '../models/notebook';
import type { Highlight, LanguageFeedback, Mistake, PronunciationHint } from '../models/session';
import { scoreLevel } from '../utils/format';
import { MarkedText } from './MarkedText';
import { SaveButton } from './SaveButton';

/** Where the card comes from, stored with saved notebook items. */
export interface FeedbackSource {
  sessionId?: string;
  turnId?: string;
}

type Saver = ReturnType<typeof useNotebookSave>;

interface Props {
  answer: string;
  feedback: LanguageFeedback;
  /** Voice used to read the natural sentence aloud for shadowing. */
  speakOptions?: SpeakOptions;
  source?: FeedbackSource;
}

/** English feedback on one answer: what was wrong, the fixed and natural versions, things to learn, pronunciation. */
export function FeedbackCard({ answer, feedback, speakOptions, source }: Props) {
  const { t } = useTranslation();
  const saver = useNotebookSave();
  const base = { sessionId: source?.sessionId, turnId: source?.turnId };
  const mistakeRequest = (m: Mistake): SaveNotebookItemRequest => ({ ...base, type: NotebookItemType.MISTAKE, text: m.correction,
    wrongForm: m.original, meaning: m.explanation, example: feedback.corrected, sourceSentence: answer });
  const highlightRequest = (h: Highlight): SaveNotebookItemRequest => ({ ...base, type: h.type ?? HighlightType.PHRASE, text: h.text,
    meaning: h.meaning, example: h.example, sourceSentence: feedback.natural });
  const mistakes = feedback.mistakes ?? [];
  const highlights = feedback.highlights ?? [];
  return (
    <section className="feedback">
      <div className="feedback__top">
        <span className="feedback__title">{t('feedback.title')}</span>
        {feedback.score != null && <span className={`score-pill score-pill--${scoreLevel(feedback.score)}`}>{feedback.score}%</span>}
      </div>
      <FeedbackRow label={t('feedback.youSaid')}>
        <MarkedText text={answer} terms={mistakes.map((m) => m.original)} variant="mistake" />
      </FeedbackRow>
      {feedback.corrected && feedback.corrected.trim() !== answer.trim() && (
        <FeedbackRow label={t('feedback.corrected')}>{feedback.corrected}</FeedbackRow>
      )}
      {feedback.natural && <NaturalRow text={feedback.natural} highlights={highlights} speakOptions={speakOptions} />}
      <MistakeList mistakes={mistakes} saver={saver} toRequest={mistakeRequest} />
      <HighlightList highlights={highlights} saver={saver} toRequest={highlightRequest} />
      <PronunciationList hints={feedback.pronunciationHints ?? []} />
    </section>
  );
}

function FeedbackRow({ label, children }: { label: string; children: ReactNode }) {
  return (
    <div className="feedback__row">
      <div className="feedback__label">{label}</div>
      <p className="feedback__text">{children}</p>
    </div>
  );
}

function NaturalRow({ text, highlights, speakOptions }: { text: string; highlights: Highlight[]; speakOptions?: SpeakOptions }) {
  const { t } = useTranslation();
  const tts = useSpeechSynthesis();
  const toggle = () => (tts.speaking ? tts.cancel() : tts.speak(text, SPEECH_LOCALES[LanguageCode.EN], undefined, speakOptions));
  return (
    <div className="feedback__row feedback__row--natural">
      <div className="feedback__label">
        {t('feedback.natural')}
        {tts.supported && (
          <button type="button" className="btn btn--ghost btn--small" onClick={toggle}>
            {tts.speaking ? t('interview.stopListening') : t('feedback.listenAndRepeat')}
          </button>
        )}
      </div>
      <p className="feedback__text"><MarkedText text={text} terms={highlights.map((h) => h.text)} variant="learn" /></p>
    </div>
  );
}

interface ListProps<T> {
  saver: Saver;
  toRequest: (item: T) => SaveNotebookItemRequest;
}

function MistakeList({ mistakes, saver, toRequest }: { mistakes: Mistake[] } & ListProps<Mistake>) {
  const { t } = useTranslation();
  if (mistakes.length === 0) return <p className="feedback__ok small">{t('feedback.noMistakes')}</p>;
  return (
    <div className="feedback__group">
      <div className="feedback__label">{t('feedback.mistakes')}</div>
      <ul className="feedback__list">
        {mistakes.map((m, i) => (
          <li key={i}>
            <s className="mark mark--mistake">{m.original}</s> → <strong className="pen">{m.correction}</strong>
            <SaveButton state={saver.stateOf(toRequest(m))} onSave={() => saver.save(toRequest(m))} />
            {m.explanation && <div className="muted small">{m.explanation}</div>}
          </li>
        ))}
      </ul>
    </div>
  );
}

function HighlightList({ highlights, saver, toRequest }: { highlights: Highlight[] } & ListProps<Highlight>) {
  const { t } = useTranslation();
  if (highlights.length === 0) return null;
  return (
    <div className="feedback__group">
      <div className="feedback__label">{t('feedback.toLearn')}</div>
      <ul className="feedback__list">
        {highlights.map((h, i) => (
          <li key={i}>
            {h.type && <span className={`chip chip--${h.type.toLowerCase()}`}>{t(`enum.highlight.${h.type}`)}</span>}
            <mark className="mark mark--learn">{h.text}</mark>
            {h.meaning && <span className="muted"> · {h.meaning}</span>}
            <SaveButton state={saver.stateOf(toRequest(h))} onSave={() => saver.save(toRequest(h))} />
            {h.example && <div className="small feedback__example">“{h.example}”</div>}
          </li>
        ))}
      </ul>
    </div>
  );
}

function PronunciationList({ hints }: { hints: PronunciationHint[] }) {
  const { t } = useTranslation();
  if (hints.length === 0) return null;
  return (
    <div className="feedback__group">
      <div className="feedback__label">{t('feedback.pronunciation')}</div>
      <ul className="feedback__list">
        {hints.map((h, i) => (
          <li key={i}>
            {t('feedback.heardAs', { heard: h.heard, meant: h.meant })}
            {h.tip && <div className="muted small">{h.tip}</div>}
          </li>
        ))}
      </ul>
    </div>
  );
}
