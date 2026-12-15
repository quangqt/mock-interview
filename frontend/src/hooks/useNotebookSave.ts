import { useCallback, useState } from 'react';
import { notebookApi } from '../api/NotebookApi';
import type { SaveNotebookItemRequest } from '../models/notebook';

export type SaveState = 'idle' | 'saving' | 'saved' | 'error';

const keyOf = (r: SaveNotebookItemRequest): string => `${r.type}|${r.text}|${r.wrongForm ?? ''}`;

/** Save buttons of a feedback card: remembers which items were saved so the button turns into "Saved". */
export function useNotebookSave() {
  const [states, setStates] = useState<Record<string, SaveState>>({});

  const save = useCallback(async (request: SaveNotebookItemRequest) => {
    const key = keyOf(request);
    setStates((prev) => ({ ...prev, [key]: 'saving' }));
    try {
      await notebookApi.save(request);
      setStates((prev) => ({ ...prev, [key]: 'saved' }));
    } catch {
      setStates((prev) => ({ ...prev, [key]: 'error' }));
    }
  }, []);

  const stateOf = useCallback((request: SaveNotebookItemRequest): SaveState => states[keyOf(request)] ?? 'idle', [states]);

  return { save, stateOf };
}
