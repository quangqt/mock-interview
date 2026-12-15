import { useTranslation } from 'react-i18next';
import { ReviewGrade } from '../constants/enums';

interface Props {
  suggested: ReviewGrade | null;
  disabled: boolean;
  onGrade: (grade: ReviewGrade) => void;
}

/** "How well did you remember it?" The suggested grade (from the check) is highlighted. */
export function GradeButtons({ suggested, disabled, onGrade }: Props) {
  const { t } = useTranslation();
  return (
    <div className="grade-buttons">
      <span className="muted small">{t('review.howWell')}</span>
      {Object.values(ReviewGrade).map((grade) => (
        <button key={grade} type="button" disabled={disabled}
          className={`btn btn--small grade grade--${grade.toLowerCase()} ${suggested === grade ? 'grade--suggested' : ''}`}
          onClick={() => onGrade(grade)}>
          {t(`enum.grade.${grade}`)}
        </button>
      ))}
    </div>
  );
}
