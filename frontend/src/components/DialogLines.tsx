import { useTranslation } from 'react-i18next';
import { NotebookItemType } from '../constants/enums';
import { useNotebookSave } from '../hooks/useNotebookSave';
import type { DialogLine } from '../models/dialog';
import type { SaveNotebookItemRequest } from '../models/notebook';
import { SaveButton } from './SaveButton';

interface Props {
  lines: DialogLine[];
  showTranslation: boolean;
  /** Line being read aloud, highlighted. */
  current: number | null;
  onSay: (line: DialogLine) => void;
}

const saveRequest = (line: DialogLine): SaveNotebookItemRequest => ({
  type: NotebookItemType.PHRASE, text: line.text, meaning: line.translation ?? null, example: line.text,
});

/** The dialogue as a script: speaker, line, translation, listen and save buttons. */
export function DialogLines({ lines, showTranslation, current, onSay }: Props) {
  const { t } = useTranslation();
  const notebook = useNotebookSave();
  return (
    <ol className="dialog-lines">
      {lines.map((line, i) => (
        <li key={line.order} className={`dialog-line dialog-line--${line.speaker.toLowerCase()} ${current === i ? 'is-playing' : ''}`}>
          <span className="dialog-line__speaker" aria-label={t('dialogs.speaker', { name: line.speaker })}>{line.speaker}</span>
          <div className="dialog-line__body">
            <p className="dialog-line__text">{line.text}</p>
            {showTranslation && line.translation && <p className="muted small">{line.translation}</p>}
          </div>
          <div className="dialog-line__actions">
            <button type="button" className="btn btn--ghost btn--small" onClick={() => onSay(line)}>{t('interview.listen')}</button>
            <SaveButton state={notebook.stateOf(saveRequest(line))} onSave={() => notebook.save(saveRequest(line))} />
          </div>
        </li>
      ))}
    </ol>
  );
}
