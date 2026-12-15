import { useTranslation } from 'react-i18next';
import { Link } from 'react-router-dom';
import { ROUTES } from '../constants/routes';
import { BaseScreen } from './BaseScreen';

export function NotFoundScreen() {
  const { t } = useTranslation();
  return (
    <BaseScreen title={t('notFound.title')}>
      <Link className="btn btn--primary" to={ROUTES.HOME}>{t('nav.home')}</Link>
    </BaseScreen>
  );
}
