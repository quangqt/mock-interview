import { useTranslation } from 'react-i18next';
import { SUPPORTED_UI_LANGUAGES } from '../constants/appConstants';

export function LanguageSwitcher() {
  const { t, i18n } = useTranslation();
  return (
    <div className="lang-switch">
      {SUPPORTED_UI_LANGUAGES.map((lng) => (
        <button
          key={lng}
          type="button"
          className={`lang-switch__item ${i18n.resolvedLanguage === lng ? 'is-active' : ''}`}
          onClick={() => void i18n.changeLanguage(lng)}
        >
          {t(`uiLanguage.${lng}`)}
        </button>
      ))}
    </div>
  );
}
