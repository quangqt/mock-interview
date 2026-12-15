import { useTranslation } from 'react-i18next';
import { metaApi } from '../api/MetaApi';
import { useLoad } from '../hooks/useLoad';

/** Tells the user up front whether Ollama / the API is reachable. */
export function LlmStatusBadge() {
  const { t } = useTranslation();
  const { data } = useLoad(() => metaApi.llmStatus(), []);
  if (!data) return null;
  const key = data.reachable ? 'llm.online' : 'llm.offline';
  return (
    <div className={`badge ${data.reachable ? 'badge--good' : 'badge--warn'}`}>
      {t(key, { model: data.model, provider: data.provider })}
    </div>
  );
}
