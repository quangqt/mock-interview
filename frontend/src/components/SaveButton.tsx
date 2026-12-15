import { useTranslation } from 'react-i18next';
import type { SaveState } from '../hooks/useNotebookSave';

interface Props {
  state: SaveState;
  onSave: () => void;
}

/** Small "save to notebook" button that shows its progress. */
export function SaveButton({ state, onSave }: Props) {
  const { t } = useTranslation();
  const label = { idle: 'notebook.save', saving: 'notebook.saving', saved: 'notebook.saved', error: 'notebook.saveFailed' }[state];
  return (
    <button type="button" className={`btn btn--save btn--small ${state === 'saved' ? 'btn--saved' : ''}`}
      disabled={state === 'saving' || state === 'saved'} onClick={onSave}>
      {t(label)}
    </button>
  );
}
