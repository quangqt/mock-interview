import { API_ENDPOINTS } from '../constants/apiEndpoints';
import type { NotebookItemType } from '../constants/enums';
import type { NotebookItem, NotebookStats, SaveNotebookItemRequest } from '../models/notebook';
import { BaseApi } from './BaseApi';

class NotebookApi extends BaseApi {
  constructor() {
    super();
  }

  /** Saving the same thing twice returns the existing item. */
  save(request: SaveNotebookItemRequest): Promise<NotebookItem> {
    return this.post<NotebookItem>(API_ENDPOINTS.NOTEBOOK, request);
  }

  list(type?: NotebookItemType | '', query?: string): Promise<NotebookItem[]> {
    const params = new URLSearchParams();
    if (type) params.set('type', type);
    if (query?.trim()) params.set('q', query.trim());
    const suffix = params.toString() ? `?${params.toString()}` : '';
    return this.get<NotebookItem[]>(`${API_ENDPOINTS.NOTEBOOK}${suffix}`);
  }

  stats(): Promise<NotebookStats> {
    return this.get<NotebookStats>(API_ENDPOINTS.NOTEBOOK_STATS);
  }

  delete(id: string): Promise<void> {
    return this.remove(API_ENDPOINTS.NOTEBOOK_ITEM(id));
  }
}

export const notebookApi = new NotebookApi();
