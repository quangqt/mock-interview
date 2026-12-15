import { useTranslation } from 'react-i18next';
import { dashboardApi } from '../api/DashboardApi';
import { ActivityCalendar } from '../components/ActivityCalendar';
import { NotebookPanel, QuickStart, RecentPanel, StreakPanel, TodayPanel } from '../components/DashboardPanels';
import { useLoad } from '../hooks/useLoad';
import { dayPart } from '../utils/activity';
import { BaseScreen } from './BaseScreen';

/** Home: what to practise now, then how the habit is going. */
export function DashboardScreen() {
  const { t, i18n } = useTranslation();
  const { data, error, loading, reload } = useLoad(() => dashboardApi.load(), []);
  const now = new Date();
  const date = now.toLocaleDateString(i18n.language, { weekday: 'long', day: 'numeric', month: 'long' });
  return (
    <BaseScreen title={t(`dashboard.greeting.${dayPart(now.getHours())}`)} subtitle={date} loading={loading} error={error} onRetry={reload}>
      {data && (
        <div className="dashboard">
          <div className="dashboard__top">
            <TodayPanel data={data} />
            <StreakPanel streak={data.streakDays} today={data.todayCount} xp={data.totalXp} />
          </div>
          <h2 className="section-title">{t('dashboard.startTitle')}</h2>
          <QuickStart />
          <ActivityCalendar days={data.activity} />
          <div className="dashboard__split">
            <NotebookPanel data={data} />
            <RecentPanel sessions={data.recentSessions} />
          </div>
        </div>
      )}
    </BaseScreen>
  );
}
