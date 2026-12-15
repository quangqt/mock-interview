import { API_ENDPOINTS } from '../constants/apiEndpoints';
import type { DialogTopic } from '../constants/enums';
import type { Dialog, DialogTopics } from '../models/dialog';
import { BaseApi } from './BaseApi';

class DialogApi extends BaseApi {
  constructor() {
    super();
  }

  topics(): Promise<DialogTopics> {
    return this.get<DialogTopics>(API_ENDPOINTS.DIALOG_TOPICS);
  }

  random(topic?: DialogTopic | null): Promise<Dialog> {
    const suffix = topic ? `?topic=${encodeURIComponent(topic)}` : '';
    return this.get<Dialog>(`${API_ENDPOINTS.DIALOG_RANDOM}${suffix}`);
  }

  /** The model translates a dialogue once; later calls return the stored translation. */
  translate(id: string): Promise<Dialog> {
    return this.post<Dialog>(API_ENDPOINTS.DIALOG_TRANSLATE(id), {});
  }
}

export const dialogApi = new DialogApi();
