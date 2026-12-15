import { useTranslation } from 'react-i18next';
import type { ActivityDay } from '../models/dashboard';
import { toWeeks } from '../utils/activity';

/** Twelve weeks on the ô li grid: one square per day, darker ink = more practice. */
export function ActivityCalendar({ days }: { days: ActivityDay[] }) {
  const { t, i18n } = useTranslation();
  const activeDays = days.filter((d) => d.count > 0).length;
  const label = (date: string, count: number) =>
    t('dashboard.activityCell', { date: new Date(`${date}T00:00:00`).toLocaleDateString(i18n.language, { day: 'numeric', month: 'short' }), count });
  return (
    <section className="panel activity">
      <div className="panel__head">
        <h2 className="panel__title">{t('dashboard.activityTitle')}</h2>
        <span className="muted small">{t('dashboard.activeDays', { count: activeDays, total: days.length })}</span>
      </div>
      <div className="activity__grid" role="img" aria-label={t('dashboard.activeDays', { count: activeDays, total: days.length })}>
        {toWeeks(days).map((week, w) => (
          <div key={w} className="activity__week">
            {week.map((cell, d) => cell
              ? <span key={d} className={`activity__day activity__day--${cell.level}`} title={label(cell.date, cell.count)} />
              : <span key={d} className="activity__day activity__day--pad" />)}
          </div>
        ))}
      </div>
    </section>
  );
}
