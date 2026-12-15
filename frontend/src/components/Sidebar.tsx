import { useTranslation } from 'react-i18next';
import { NavLink, useLocation } from 'react-router-dom';
import { notebookApi } from '../api/NotebookApi';
import { ROUTES } from '../constants/routes';
import { useLoad } from '../hooks/useLoad';
import { LanguageSwitcher } from './LanguageSwitcher';

const LINKS = [
  { to: ROUTES.HOME, key: 'nav.home', end: true },
  { to: ROUTES.LEARN, key: 'nav.learn' },
  { to: ROUTES.PRACTICE, key: 'nav.practice' },
  { to: ROUTES.REVIEW, key: 'nav.review', showDue: true },
  { to: ROUTES.NOTEBOOK, key: 'nav.notebook' },
  { to: ROUTES.DIALOGS, key: 'nav.dialogs' },
  { to: ROUTES.READING, key: 'nav.reading' },
  { to: ROUTES.HISTORY, key: 'nav.history' },
] as const;

/** The notebook margin: navigation on the left, a red margin line as its edge. Becomes a top bar on phones. */
export function Sidebar() {
  const { t } = useTranslation();
  const location = useLocation();
  // Refresh the due count whenever the page changes (after saving or reviewing items).
  const stats = useLoad(() => notebookApi.stats(), [location.pathname]);
  const due = stats.data?.due ?? 0;
  return (
    <aside className="sidebar">
      <NavLink to={ROUTES.HOME} className="sidebar__brand">{t('app.name')}</NavLink>
      <nav className="sidebar__nav" aria-label={t('nav.label')}>
        {LINKS.map((link) => (
          <NavLink key={link.to} to={link.to} end={'end' in link} className="sidebar__link">
            {t(link.key)}
            {'showDue' in link && due > 0 && <span className="nav-badge" aria-label={t('nav.dueCount', { count: due })}>{due}</span>}
          </NavLink>
        ))}
      </nav>
      <div className="sidebar__foot"><LanguageSwitcher /></div>
    </aside>
  );
}
