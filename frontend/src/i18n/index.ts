import i18n from 'i18next';
import LanguageDetector from 'i18next-browser-languagedetector';
import { initReactI18next } from 'react-i18next';
import { DEFAULT_UI_LANGUAGE, SUPPORTED_UI_LANGUAGES } from '../constants/appConstants';
import { STORAGE_KEYS } from '../constants/storageKeys';
import en from './locales/en.json';
import vi from './locales/vi.json';

void i18n
  .use(LanguageDetector)
  .use(initReactI18next)
  .init({
    resources: { en: { translation: en }, vi: { translation: vi } },
    fallbackLng: DEFAULT_UI_LANGUAGE,
    supportedLngs: [...SUPPORTED_UI_LANGUAGES],
    interpolation: { escapeValue: false },
    detection: { order: ['localStorage', 'navigator'], lookupLocalStorage: STORAGE_KEYS.UI_LANGUAGE, caches: ['localStorage'] },
  });

export default i18n;
