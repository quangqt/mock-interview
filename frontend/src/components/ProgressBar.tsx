import { progressPercent } from '../utils/format';

interface Props {
  done: number;
  total: number;
  label: string;
}

export function ProgressBar({ done, total, label }: Props) {
  const percent = progressPercent(done, total);
  return (
    <div className="progress">
      <div className="progress__label">{label}</div>
      <div className="progress__track">
        <div className="progress__fill" style={{ width: `${percent}%` }} />
      </div>
    </div>
  );
}
