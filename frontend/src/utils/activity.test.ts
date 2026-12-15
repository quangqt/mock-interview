import { describe, expect, it } from 'vitest';
import { activityLevel, dayPart, toWeeks } from './activity';

describe('activity calendar', () => {
  it('maps counts to shades', () => {
    expect([0, 1, 4, 5, 15, 29, 30, 100].map(activityLevel)).toEqual([0, 1, 1, 2, 3, 3, 4, 4]);
  });

  it('starts columns on Monday', () => {
    // 2026-12-10 is a Thursday: three empty cells before it.
    const days = ['2026-12-10', '2026-12-11', '2026-12-12', '2026-12-13', '2026-12-14'].map((date) => ({ date, count: 1 }));
    const weeks = toWeeks(days);
    expect(weeks).toHaveLength(2);
    expect(weeks[0].slice(0, 3)).toEqual([null, null, null]);
    expect(weeks[0][3]?.date).toBe('2026-12-10');
    expect(weeks[1][0]?.date).toBe('2026-12-14');
  });

  it('picks the greeting by hour', () => {
    expect([6, 12, 17, 18, 23].map(dayPart)).toEqual(['morning', 'afternoon', 'afternoon', 'evening', 'evening']);
  });
});
