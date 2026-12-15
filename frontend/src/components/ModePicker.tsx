import { useTranslation } from 'react-i18next';
import { PracticeMode } from '../constants/enums';

interface Props {
  value: PracticeMode;
  onChange: (mode: PracticeMode) => void;
}

/** Three cards to choose the kind of practice. */
export function ModePicker({ value, onChange }: Props) {
  const { t } = useTranslation();
  return (
    <div className="mode-picker" role="radiogroup" aria-label={t('setup.modeLabel')}>
      {Object.values(PracticeMode).map((mode) => (
        <button key={mode} type="button" role="radio" aria-checked={value === mode}
          className={`mode-card ${value === mode ? 'mode-card--active' : ''}`} onClick={() => onChange(mode)}>
          <span className="mode-card__title">{t(`enum.mode.${mode}`)}</span>
          <span className="mode-card__desc">{t(`setup.modeDescription.${mode}`)}</span>
        </button>
      ))}
    </div>
  );
}
