import { API_ENDPOINTS } from '../constants/apiEndpoints';
import type { Dashboard } from '../models/dashboard';
import { BaseApi } from './BaseApi';

class DashboardApi extends BaseApi {
  constructor() {
    super();
  }

  load(): Promise<Dashboard> {
    return this.get<Dashboard>(API_ENDPOINTS.DASHBOARD);
  }
}

export const dashboardApi = new DashboardApi();
