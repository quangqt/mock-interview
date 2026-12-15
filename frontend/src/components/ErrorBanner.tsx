import { useTranslation } from 'react-i18next';
import { ApiError, NETWORK_ERROR_CODE, UNKNOWN_ERROR_CODE } from '../api/ApiError';

const LOCAL_CODES = [NETWORK_ERROR_CODE, UNKNOWN_ERROR_CODE];

interface Props {
  error: ApiError | string | null;
  onRetry?: () => void;
}

/** Backend errors arrive translated; network/unknown errors are translated here. */
export function ErrorBanner({ error, onRetry }: Props) {
  const { t } = useTranslation();
  if (!error) return null;
  const text = typeof error === 'string' ? error : LOCAL_CODES.includes(error.code) ? t(`error.${error.code}`) : error.message;
  return (
    <div className="banner banner--error" role="alert">
      <span>{text}</span>
      {onRetry && (
        <button type="button" className="btn btn--ghost" onClick={onRetry}>
          {t('common.retry')}
        </button>
      )}
    </div>
  );
}
