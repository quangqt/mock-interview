import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import type { DialogSpeaker } from '../constants/enums';
import type { DialogLine } from '../models/dialog';
import { ReadAloudCheck } from './ReadAloudCheck';

interface Props {
  lines: DialogLine[];
  role: DialogSpeaker;
  say: (line: DialogLine, onDone?: () => void) => void;
  onExit: () => void;
}

/** You take one side: the app reads the other side, you say your lines and they are compared with the script. */
export function RolePlay({ lines, role, say, onExit }: Props) {
  const { t } = useTranslation();
  const [index, setIndex] = useState(0);
  const line = lines[index];
  const mine = line?.speaker === role;

  useEffect(() => {
    if (line && !mine) say(line);
    // eslint-disable-next-line react-hooks/exhaustive-deps -- speak once when the partner's line comes up
  }, [index]);

  if (!line) {
    return (
      <section className="panel role-play">
        <p className="role-play__done">{t('dialogs.rolePlayDone')}</p>
        <div className="exercise__actions">
          <button type="button" className="btn btn--primary" onClick={() => setIndex(0)}>{t('dialogs.rolePlayAgain')}</button>
          <button type="button" className="btn btn--ghost" onClick={onExit}>{t('dialogs.backToScript')}</button>
        </div>
      </section>
    );
  }
  return (
    <section className="panel role-play">
      <div className="panel__head">
        <h2 className="panel__title">{t('dialogs.rolePlayTitle', { role })}</h2>
        <span className="muted small">{t('dialogs.progress', { current: index + 1, total: lines.length })}</span>
      </div>
      {mine ? <MyLine key={index} line={line} /> : <PartnerLine line={line} onReplay={() => say(line)} />}
      <div className="exercise__actions">
        <button type="button" className="btn btn--primary" onClick={() => setIndex(index + 1)}>{t('dialogs.nextLine')}</button>
        <button type="button" className="btn btn--link btn--small" onClick={onExit}>{t('dialogs.stopRolePlay')}</button>
      </div>
    </section>
  );
}

function PartnerLine({ line, onReplay }: { line: DialogLine; onReplay: () => void }) {
  const { t } = useTranslation();
  return (
    <div className="role-play__line">
      <span className="dialog-line__speaker">{line.speaker}</span>
      <p className="dialog-line__text">{line.text}</p>
      <button type="button" className="btn btn--ghost btn--small" onClick={onReplay}>{t('dialogs.replay')}</button>
    </div>
  );
}

/** Your turn: the Vietnamese meaning is the cue when there is one; the English line can be revealed. */
function MyLine({ line }: { line: DialogLine }) {
  const { t } = useTranslation();
  const [reveal, setReveal] = useState(!line.translation);
  return (
    <div className="role-play__mine">
      {line.translation && <p className="role-play__cue">{line.translation}</p>}
      {reveal ? <p className="dialog-line__text">{line.text}</p> : (
        <button type="button" className="btn btn--link btn--small" onClick={() => setReveal(true)}>{t('dialogs.showLine')}</button>
      )}
      <ReadAloudCheck passage={line.text} title={t('dialogs.yourLine')} hint={t('dialogs.yourLineHint')} />
    </div>
  );
}
