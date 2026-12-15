import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { DialogSpeaker } from '../../constants/enums';
import { useDialogPlayer } from '../../hooks/useDialogPlayer';
import type { DialogueLine } from '../../models/course';
import type { DialogLine } from '../../models/dialog';
import { RolePlay } from '../RolePlay';

const toDialogLines = (lines: DialogueLine[]): DialogLine[] =>
  lines.map((l, i) => ({ order: i, speaker: l.speaker, text: l.en, translation: l.vi }));

/** The lesson's mini dialogue: listen with the translation, then play B (the app reads A). Not scored. */
export function DialogueStep({ lines }: { lines: DialogueLine[] }) {
  const { t } = useTranslation();
  const player = useDialogPlayer();
  const [rolePlay, setRolePlay] = useState(false);
  const dialog = toDialogLines(lines);

  if (rolePlay) return <RolePlay lines={dialog} role={DialogSpeaker.B} say={player.say} onExit={() => setRolePlay(false)} />;
  return (
    <div className="dialogue">
      <p className="lesson__prompt-label">{t('learn.prompt.DIALOGUE')}</p>
      <div className="dialogue__actions">
        <button type="button" className="btn btn--ghost btn--large" onClick={() => (player.playing ? player.stop() : player.playAll(dialog))}>
          {player.playing ? t('learn.stop') : t('dialogs.listenAll')}
        </button>
        <button type="button" className="btn btn--primary btn--large" onClick={() => { player.stop(); setRolePlay(true); }}>
          {t('learn.playB')}
        </button>
      </div>
      <ol className="dialogue__lines">
        {lines.map((line, i) => (
          <li key={i} className={`bubble bubble--${line.speaker} ${player.current === i ? 'is-playing' : ''}`}>
            <button type="button" className="bubble__text" lang="en" onClick={() => player.say(dialog[i])}>{line.en}</button>
            <span className="bubble__vi">{line.vi}</span>
          </li>
        ))}
      </ol>
    </div>
  );
}
