import { API_ENDPOINTS } from '../constants/apiEndpoints';
import type { Reading, ReadingRequest } from '../models/notebook';
import { BaseApi } from './BaseApi';

class ReadingApi extends BaseApi {
  constructor() {
    super();
  }

  generate(request: ReadingRequest): Promise<Reading> {
    return this.post<Reading>(API_ENDPOINTS.READING, request);
  }
}

export const readingApi = new ReadingApi();
