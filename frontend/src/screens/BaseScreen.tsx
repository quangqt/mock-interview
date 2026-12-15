import type { ReactNode } from 'react';
import { useEffect } from 'react';
import { useTranslation } from 'react-i18next';
import type { ApiError } from '../api/ApiError';
import { ErrorBanner } from '../components/ErrorBanner';
import { Loader } from '../components/Loader';

interface Props {
  title: string;
  subtitle?: string;
  loading?: boolean;
  loadingText?: string;
  error?: ApiError | null;
  onRetry?: () => void;
  actions?: ReactNode;
  children?: ReactNode;
  /** Focus mode (lessons): no heading row, full-height column; the title still names the browser tab. */
  focus?: boolean;
}

/** Layout every screen renders inside: title, document title, loading and error states. */
export function BaseScreen({ title, subtitle, loading, loadingText, error, onRetry, actions, children, focus }: Props) {
  const { t } = useTranslation();
  useEffect(() => {
    document.title = `${title} · ${t('app.name')}`;
  }, [title, t]);
  return (
    <main className={focus ? 'screen screen--focus' : 'screen'}>
      {!focus && <div className="screen__head">
        <div>
          <h1 className="screen__title">{title}</h1>
          {subtitle && <p className="screen__subtitle">{subtitle}</p>}
        </div>
        {actions && <div className="screen__actions">{actions}</div>}
      </div>}
      <ErrorBanner error={error ?? null} onRetry={onRetry} />
      {loading ? <Loader text={loadingText ?? t('common.loading')} /> : children}
    </main>
  );
}
