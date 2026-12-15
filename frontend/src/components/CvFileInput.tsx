import { useTranslation } from 'react-i18next';
import { ACCEPTED_CV_EXTENSIONS } from '../constants/appConstants';

interface Props {
  file: File | null;
  onChange: (file: File | null) => void;
}

export function CvFileInput({ file, onChange }: Props) {
  const { t } = useTranslation();
  return (
    <div className="file-input">
      <label className="btn btn--ghost">
        {t('setup.cvPick')}
        <input type="file" hidden accept={ACCEPTED_CV_EXTENSIONS.join(',')}
          onChange={(e) => onChange(e.target.files?.[0] ?? null)} />
      </label>
      {file && <span className="file-input__name">{t('setup.cvSelected', { name: file.name })}</span>}
    </div>
  );
}
