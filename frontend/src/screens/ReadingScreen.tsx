import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { readingApi } from '../api/ReadingApi';
import { ListenButton } from '../components/ListenButton';
import { Loader } from '../components/Loader';
import { MarkedText } from '../components/MarkedText';
import { ReadAloudCheck } from '../components/ReadAloudCheck';
import { EnglishLevel } from '../constants/enums';
import { useAsync } from '../hooks/useAsync';
import type { Reading } from '../models/notebook';
import { setupStorage } from '../services/setupStorage';
import { BaseScreen } from './BaseScreen';

/** Reading practice: a short AI text that reuses notebook items, to read, listen to and read aloud. */
export function ReadingScreen() {
  const { t } = useTranslation();
  const [level, setLevel] = useState<EnglishLevel>(setupStorage.load().level ?? EnglishLevel.B1);
  const [reading, setReading] = useState<Reading | null>(null);
  const job = useAsync();

  const generate = async () => {
    const result = await job.run(() => readingApi.generate({ level }));
    if (result) setReading(result);
  };

  return (
    <BaseScreen title={t('reading.title')} subtitle={t('reading.subtitle')} error={job.error}>
      <div className="card toolbar">
        <select className="input input--compact" value={level} onChange={(e) => setLevel(e.target.value as EnglishLevel)}>
          {Object.values(EnglishLevel).map((l) => <option key={l} value={l}>{t(`enum.level.${l}`)}</option>)}
        </select>
        <button type="button" className="btn btn--primary" disabled={job.loading} onClick={generate}>
          {reading ? t('reading.another') : t('reading.generate')}
        </button>
      </div>
      {job.loading && <Loader text={t('reading.writing')} />}
      {reading && !job.loading && <ReadingBody key={reading.passage} reading={reading} />}
    </BaseScreen>
  );
}

function ReadingBody({ reading }: { reading: Reading }) {
  const { t } = useTranslation();
  const [showTranslation, setShowTranslation] = useState(false);
  const terms = reading.items.map((i) => i.text);
  return (
    <>
      <article className="card reading">
        <div className="reading__top">
          <h2 className="reading__title">{reading.title}</h2>
          <ListenButton text={reading.passage} label={t('reading.listen')} />
        </div>
        <p className="reading__passage"><MarkedText text={reading.passage} terms={terms} variant="learn" /></p>
        {reading.translation && (
          <button type="button" className="btn btn--link btn--small" onClick={() => setShowTranslation(!showTranslation)}>
            {showTranslation ? t('reading.hideTranslation') : t('reading.showTranslation')}
          </button>
        )}
        {showTranslation && <p className="muted pre-line">{reading.translation}</p>}
      </article>
      {reading.items.length > 0 && (
        <section className="card">
          <h3 className="section-title">{t('reading.items')}</h3>
          <ul className="feedback__list">
            {reading.items.map((i) => <li key={i.id}><mark className="mark mark--learn">{i.text}</mark>{i.meaning && <span className="muted"> · {i.meaning}</span>}</li>)}
          </ul>
        </section>
      )}
      <ReadAloudCheck passage={reading.passage} />
    </>
  );
}
