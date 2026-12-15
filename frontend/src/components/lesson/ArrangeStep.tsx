import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import type { Bilingual } from '../../models/course';

interface Props {
  sentence: Bilingual;
  tiles: string[];
  locked: boolean;
  onChange: (value: string) => void;
}

/** Build the English sentence from word tiles; tap a tile to move it up, tap it again to put it back. */
export function ArrangeStep({ sentence, tiles, locked, onChange }: Props) {
  const { t } = useTranslation();
  const [picked, setPicked] = useState<number[]>([]);

  // The answer is handed up in the same event as the tap, so Enter right after the last tile checks the full sentence.
  const toggle = (index: number) => {
    if (locked) return;
    const next = picked.includes(index) ? picked.filter((i) => i !== index) : [...picked, index];
    setPicked(next);
    onChange(next.map((i) => tiles[i]).join(' '));
  };
  return (
    <div className="arrange">
      <p className="lesson__prompt-label">{t('learn.prompt.ARRANGE')}</p>
      <h2 className="lesson__prompt">{sentence.vi}</h2>
      <div className="arrange__answer" aria-label={t('learn.yourAnswer')}>
        {picked.map((i) => (
          <button key={i} type="button" className="tile" onClick={() => toggle(i)} disabled={locked} lang="en">{tiles[i]}</button>
        ))}
      </div>
      <div className="arrange__bank">
        {tiles.map((tile, i) => (
          <button key={i} type="button" className={`tile ${picked.includes(i) ? 'tile--used' : ''}`}
            onClick={() => toggle(i)} disabled={locked || picked.includes(i)} lang="en">{tile}</button>
        ))}
      </div>
    </div>
  );
}
