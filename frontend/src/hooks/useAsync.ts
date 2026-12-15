import { useCallback, useState } from 'react';
import { ApiError } from '../api/ApiError';

interface AsyncState {
  loading: boolean;
  error: ApiError | null;
}

/** Wraps an async action with loading + error state. */
export function useAsync() {
  const [state, setState] = useState<AsyncState>({ loading: false, error: null });

  const run = useCallback(async <T,>(action: () => Promise<T>): Promise<T | undefined> => {
    setState({ loading: true, error: null });
    try {
      const result = await action();
      setState({ loading: false, error: null });
      return result;
    } catch (e) {
      setState({ loading: false, error: e instanceof ApiError ? e : new ApiError({}) });
      return undefined;
    }
  }, []);

  const clearError = useCallback(() => setState((s) => ({ ...s, error: null })), []);

  return { ...state, run, clearError };
}
