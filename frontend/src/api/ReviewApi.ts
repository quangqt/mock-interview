import { API_ENDPOINTS } from '../constants/apiEndpoints';
import type { NotebookItem, ReviewRequest, SentenceCheck } from '../models/notebook';
import { BaseApi } from './BaseApi';

class ReviewApi extends BaseApi {
  constructor() {
    super();
  }

  due(limit: number): Promise<NotebookItem[]> {
    return this.get<NotebookItem[]>(`${API_ENDPOINTS.REVIEWS_DUE}?limit=${limit}`);
  }

  review(request: ReviewRequest): Promise<NotebookItem> {
    return this.post<NotebookItem>(API_ENDPOINTS.REVIEWS, request);
  }

  checkSentence(itemId: string, sentence: string, spoken: boolean): Promise<SentenceCheck> {
    return this.post<SentenceCheck>(API_ENDPOINTS.CHECK_SENTENCE, { itemId, sentence, spoken });
  }
}

export const reviewApi = new ReviewApi();
