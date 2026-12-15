import { useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import type { LessonItem } from '../../models/course';
import { SpeakerButton } from './SpeakerButton';

/** A new word or phrase: big text, listen, meaning, example with translation. Read aloud once on arrival. */
export function IntroCard({ item, say }: { item: LessonItem; say: (text: string, slow?: boolean) => void }) {
  const { t } = useTranslation();
  useEffect(() => say(item.text), [item.id]); // eslint-disable-line react-hooks/exhaustive-deps -- once per item
  return (
    <div className="intro">
      <p className="lesson__prompt-label">{t(`learn.newItem.${item.type}`)}</p>
      <div className="intro__word">
        <SpeakerButton onPlay={() => say(item.text)} onSlow={() => say(item.text, true)} />
        <h2 className="intro__text" lang="en">{item.text}</h2>
      </div>
      <p className="intro__meaning">{item.meaning.vi}</p>
      <p className="intro__meaning-en muted" lang="en">{item.meaning.en}</p>
      <div className="intro__example">
        <button type="button" className="intro__example-play" onClick={() => say(item.example.en)} aria-label={t('learn.listen')}>▶</button>
        <div>
          <p lang="en">{item.example.en}</p>
          <p className="muted">{item.example.vi}</p>
        </div>
      </div>
    </div>
  );
}
