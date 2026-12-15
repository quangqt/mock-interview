import { API_ENDPOINTS } from '../constants/apiEndpoints';
import type { LlmStatus, Options } from '../models/meta';
import { BaseApi } from './BaseApi';

class MetaApi extends BaseApi {
  constructor() {
    super();
  }

  options(): Promise<Options> {
    return this.get<Options>(API_ENDPOINTS.OPTIONS);
  }

  llmStatus(): Promise<LlmStatus> {
    return this.get<LlmStatus>(API_ENDPOINTS.LLM_STATUS);
  }
}

export const metaApi = new MetaApi();
