import type { DialogSpeaker, DialogTopic } from '../constants/enums';

export interface DialogLine {
  order: number;
  speaker: DialogSpeaker;
  text: string;
  /** Vietnamese, once the dialogue was translated (stored, so free afterwards). */
  translation?: string | null;
}

export interface Dialog {
  id: string;
  topic: DialogTopic;
  translated: boolean;
  lines: DialogLine[];
}

export interface DialogTopics {
  available: boolean;
  importing: boolean;
  total: number;
  topics: { topic: DialogTopic; count: number }[];
}
