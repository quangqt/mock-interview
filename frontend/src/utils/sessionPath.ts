import { SessionStatus } from '../constants/enums';
import { buildPath, ROUTES } from '../constants/routes';
import type { SessionListItem } from '../models/session';

/** Unfinished sessions open where you left off; finished ones open their report. */
export function sessionPath(item: Pick<SessionListItem, 'id' | 'status'>): string {
  const unfinished = item.status === SessionStatus.IN_PROGRESS || item.status === SessionStatus.CREATED;
  return buildPath(unfinished ? ROUTES.SESSION : ROUTES.REPORT, { id: item.id });
}
