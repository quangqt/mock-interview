import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';
import { sessionApi } from '../api/SessionApi';
import { useLoad } from '../hooks/useLoad';
import type { SessionListItem } from '../models/session';
import { formatDateTime, scoreLevel } from '../utils/format';
import { sessionPath } from '../utils/sessionPath';
import { BaseScreen } from './BaseScreen';

export function HistoryScreen() {
  const { t } = useTranslation();
  const { data, error, loading, reload } = useLoad(() => sessionApi.list(), []);

  const remove = async (id: string) => {
    if (!window.confirm(t('common.confirmDelete'))) return;
    await sessionApi.delete(id);
    await reload();
  };

  return (
    <BaseScreen title={t('history.title')} loading={loading} error={error} onRetry={reload}>
      {data?.length === 0 && <p className="muted">{t('history.empty')}</p>}
      <div className="history">
        {data?.map((item) => <HistoryRow key={item.id} item={item} onDelete={remove} />)}
      </div>
    </BaseScreen>
  );
}

function HistoryRow({ item, onDelete }: { item: SessionListItem; onDelete: (id: string) => void }) {
  const { t, i18n } = useTranslation();
  return (
    <div className="card history__row">
      <div>
        <div className="history__role">{item.title ?? t(`enum.mode.${item.mode}`)}</div>
        <div className="muted small">
          {t(`enum.mode.${item.mode}`)} · {formatDateTime(item.createdAt, i18n.language)} · {t(`enum.language.${item.language}`)} · {t(`enum.status.${item.status}`)}
        </div>
      </div>
      <div className="history__actions">
        {item.overallScore != null && (
          <span className={`score-pill score-pill--${scoreLevel(item.overallScore)}`}>{item.overallScore}%</span>
        )}
        <Link className="btn btn--ghost btn--small" to={sessionPath(item)}>{t('history.open')}</Link>
        <button type="button" className="btn btn--link btn--small" onClick={() => onDelete(item.id)}>{t('common.delete')}</button>
      </div>
    </div>
  );
}
