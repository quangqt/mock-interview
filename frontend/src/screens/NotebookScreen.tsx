import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';
import { notebookApi } from '../api/NotebookApi';
import { NotebookItemCard } from '../components/NotebookItemCard';
import { NotebookItemType } from '../constants/enums';
import { ROUTES } from '../constants/routes';
import { useLoad } from '../hooks/useLoad';
import type { NotebookStats } from '../models/notebook';
import { BaseScreen } from './BaseScreen';

/** Everything saved from feedback cards, with filters, stats and the way into review / reading. */
export function NotebookScreen() {
  const { t } = useTranslation();
  const [type, setType] = useState<NotebookItemType | ''>('');
  const [query, setQuery] = useState('');
  const items = useLoad(() => notebookApi.list(type, query), [type, query]);
  const stats = useLoad(() => notebookApi.stats(), [items.data]);

  const remove = async (id: string) => {
    if (!window.confirm(t('notebook.confirmDelete'))) return;
    await notebookApi.delete(id);
    await items.reload();
  };

  return (
    <BaseScreen title={t('notebook.title')} subtitle={t('notebook.subtitle')} error={items.error} onRetry={items.reload}
      actions={<StartButtons due={stats.data?.due ?? 0} />}>
      {stats.data && <StatTiles stats={stats.data} />}
      <div className="card toolbar">
        <select className="input input--compact" value={type} onChange={(e) => setType(e.target.value as NotebookItemType | '')}>
          <option value="">{t('notebook.allTypes')}</option>
          {Object.values(NotebookItemType).map((v) => <option key={v} value={v}>{t(`enum.notebookType.${v}`)}</option>)}
        </select>
        <input className="input" value={query} placeholder={t('notebook.search')} onChange={(e) => setQuery(e.target.value)} />
      </div>
      {items.data?.length === 0 && <p className="muted">{t(type || query ? 'notebook.noMatch' : 'notebook.empty')}</p>}
      <div className="notebook-list">
        {items.data?.map((item) => <NotebookItemCard key={item.id} item={item} onDelete={remove} />)}
      </div>
    </BaseScreen>
  );
}

function StartButtons({ due }: { due: number }) {
  const { t } = useTranslation();
  return (
    <>
      <Link className="btn btn--ghost" to={ROUTES.READING}>{t('nav.reading')}</Link>
      <Link className="btn btn--primary" to={ROUTES.REVIEW}>{t('notebook.startReview', { count: due })}</Link>
    </>
  );
}

function StatTiles({ stats }: { stats: NotebookStats }) {
  const { t } = useTranslation();
  const tiles = [
    { label: t('notebook.stats.total'), value: stats.total },
    { label: t('notebook.stats.due'), value: stats.due },
    { label: t('notebook.stats.mastered'), value: stats.mastered },
  ];
  return (
    <div className="stat-tiles">
      {tiles.map((tile) => (
        <div key={tile.label} className="card stat-tile">
          <span className="stat-tile__value">{tile.value}</span>
          <span className="muted small">{tile.label}</span>
        </div>
      ))}
    </div>
  );
}
