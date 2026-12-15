import { describe, expect, it } from 'vitest';
import { hasAcceptedExtension, progressPercent, scoreLevel } from './format';
import { buildPath, ROUTES } from '../constants/routes';

describe('format utils', () => {
  it('maps scores to levels', () => {
    expect(scoreLevel(85)).toBe('good');
    expect(scoreLevel(55)).toBe('ok');
    expect(scoreLevel(10)).toBe('low');
  });

  it('computes progress', () => {
    expect(progressPercent(2, 8)).toBe(25);
    expect(progressPercent(1, 0)).toBe(0);
  });

  it('checks CV extensions case-insensitively', () => {
    expect(hasAcceptedExtension('My CV.PDF', ['.pdf', '.docx'])).toBe(true);
    expect(hasAcceptedExtension('cv.txt', ['.pdf', '.docx'])).toBe(false);
  });

  it('builds route paths', () => {
    expect(buildPath(ROUTES.REPORT, { id: 'abc' })).toBe('/sessions/abc/report');
  });
});
