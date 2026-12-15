import { sessionApi } from '../api/SessionApi';
import { APP_CONSTANTS } from '../constants/appConstants';
import { CONTENT_TYPES, MULTIPART_FIELDS } from '../constants/apiEndpoints';
import { SessionStatus } from '../constants/enums';
import type { CreateSessionRequest, Report, Session } from '../models/session';
import { sleep } from '../utils/async';

/** Business flows on top of the raw api: create + start, finish + wait for the evaluation. */
export const sessionService = {
  async createAndStart(request: CreateSessionRequest, cv: File | null): Promise<Session> {
    const created = await sessionApi.create(buildCreateForm(request, cv));
    return sessionApi.start(created.id);
  },

  async finishAndWait(id: string, onTick?: (report: Report) => void): Promise<Report> {
    await sessionApi.finish(id);
    return waitForReport(id, onTick);
  },

  waitForReport,
};

async function waitForReport(id: string, onTick?: (report: Report) => void): Promise<Report> {
  for (let attempt = 0; attempt < APP_CONSTANTS.REPORT_POLL_MAX_ATTEMPTS; attempt++) {
    const report = await sessionApi.report(id);
    onTick?.(report);
    if (isSettled(report)) {
      return report;
    }
    await sleep(APP_CONSTANTS.REPORT_POLL_INTERVAL_MS);
  }
  return sessionApi.report(id);
}

function isSettled(report: Report): boolean {
  return report.status === SessionStatus.COMPLETED || report.status === SessionStatus.EVALUATION_FAILED;
}

/** The CV file part is sent only when there is one (CV interview). */
export function buildCreateForm(request: CreateSessionRequest, cv: File | null): FormData {
  const form = new FormData();
  form.append(MULTIPART_FIELDS.PAYLOAD, new Blob([JSON.stringify(request)], { type: CONTENT_TYPES.JSON }));
  if (cv) form.append(MULTIPART_FIELDS.FILE, cv, cv.name);
  return form;
}
