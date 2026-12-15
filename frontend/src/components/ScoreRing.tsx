import { APP_CONSTANTS } from '../constants/appConstants';
import { scoreLevel } from '../utils/format';

const RADIUS = 52;
const STROKE = 10;
const SIZE = (RADIUS + STROKE) * 2;
const CIRCUMFERENCE = 2 * Math.PI * RADIUS;

/** Circular percentage, colored by score level. */
export function ScoreRing({ score }: { score: number }) {
  const offset = CIRCUMFERENCE * (1 - score / APP_CONSTANTS.PERCENT);
  return (
    <svg className={`score-ring score-ring--${scoreLevel(score)}`} width={SIZE} height={SIZE} viewBox={`0 0 ${SIZE} ${SIZE}`}>
      <circle className="score-ring__track" cx={SIZE / 2} cy={SIZE / 2} r={RADIUS} strokeWidth={STROKE} fill="none" />
      <circle
        className="score-ring__value"
        cx={SIZE / 2}
        cy={SIZE / 2}
        r={RADIUS}
        strokeWidth={STROKE}
        fill="none"
        strokeDasharray={CIRCUMFERENCE}
        strokeDashoffset={offset}
        transform={`rotate(-90 ${SIZE / 2} ${SIZE / 2})`}
      />
      <text x="50%" y="50%" dominantBaseline="central" textAnchor="middle" className="score-ring__text">
        {score}%
      </text>
    </svg>
  );
}
