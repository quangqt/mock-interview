import { API_ENDPOINTS } from '../constants/apiEndpoints';
import type { Report, Session, SessionListItem } from '../models/session';
import { BaseApi } from './BaseApi';

class SessionApi extends BaseApi {
  constructor() {
    super();
  }

  create(form: FormData): Promise<Session> {
    return this.post<Session>(API_ENDPOINTS.SESSIONS, form);
  }

  list(): Promise<SessionListItem[]> {
    return this.get<SessionListItem[]>(API_ENDPOINTS.SESSIONS);
  }

  getById(id: string): Promise<Session> {
    return this.get<Session>(API_ENDPOINTS.SESSION(id));
  }

  start(id: string): Promise<Session> {
    return this.post<Session>(API_ENDPOINTS.START(id));
  }

  answer(id: string, answer: string, spoken: boolean): Promise<Session> {
    return this.post<Session>(API_ENDPOINTS.ANSWER(id), { answer, spoken });
  }

  finish(id: string): Promise<Report> {
    return this.post<Report>(API_ENDPOINTS.FINISH(id));
  }

  report(id: string): Promise<Report> {
    return this.get<Report>(API_ENDPOINTS.REPORT(id));
  }

  delete(id: string): Promise<void> {
    return this.remove(API_ENDPOINTS.SESSION(id));
  }
}

export const sessionApi = new SessionApi();
