import { useTranslation } from 'react-i18next';
import { REVIEW_LIMITS } from '../constants/appConstants';
import { NotebookItemType } from '../constants/enums';
import type { NotebookItem } from '../models/notebook';
import { formatDateTime } from '../utils/format';
import { ListenButton } from './ListenButton';

/** One notebook entry: what to learn, its meaning and example, and how far it is in the review boxes. */
export function NotebookItemCard({ item, onDelete }: { item: NotebookItem; onDelete: (id: string) => void }) {
  const { t, i18n } = useTranslation();
  const due = new Date(item.dueAt).getTime() <= Date.now();
  return (
    <article className="card notebook-item">
      <div className="notebook-item__top">
        <span className={`chip chip--${item.type.toLowerCase()}`}>{t(`enum.notebookType.${item.type}`)}</span>
        <span className="notebook-item__text">
          {item.type === NotebookItemType.MISTAKE && item.wrongForm && <><s className="mark mark--mistake">{item.wrongForm}</s> → </>}
          <strong>{item.text}</strong>
        </span>
        <ListenButton text={item.text} />
      </div>
      {item.meaning && <p className="muted">{item.meaning}</p>}
      {item.example && <p className="small feedback__example">“{item.example}”</p>}
      <div className="notebook-item__meta small muted">
        <span className="box-meter" aria-label={t('notebook.box', { box: item.box, max: REVIEW_LIMITS.MAX_BOX })}>
          {Array.from({ length: REVIEW_LIMITS.MAX_BOX }, (_, i) => <span key={i} className={i < item.box ? 'is-on' : ''} />)}
        </span>
        <span>{item.mastered ? t('notebook.mastered') : due ? t('notebook.dueNow') : t('notebook.dueAt', { date: formatDateTime(item.dueAt, i18n.language) })}</span>
        <button type="button" className="btn btn--link btn--small" onClick={() => onDelete(item.id)}>{t('common.delete')}</button>
      </div>
    </article>
  );
}
