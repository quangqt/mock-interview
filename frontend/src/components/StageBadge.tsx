import { useTranslation } from 'react-i18next';
import type { TurnStage } from '../constants/enums';

export function StageBadge({ stage }: { stage: TurnStage }) {
  const { t } = useTranslation();
  return <span className={`stage stage--${stage.toLowerCase()}`}>{t(`enum.stage.${stage}`)}</span>;
}
