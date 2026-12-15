import type { EnglishLevel, LanguageCode, PracticeMode, Seniority, ProgrammingLanguage } from '../constants/enums';

export interface Options {
  modes: PracticeMode[];
  languages: LanguageCode[];
  seniorities: Seniority[];
  levels: EnglishLevel[];
  defaultQuestions: number;
  defaultConversationTurns: number;
  minTurns: number;
  maxTurns: number;
  passThreshold: number;
  acceptedFileTypes: string[];
  programmingLanguages: ProgrammingLanguage[];
}

export interface LlmStatus {
  provider: string;
  model: string;
  baseUrl: string;
  reachable: boolean;
}

export interface ApiErrorBody {
  code: string;
  message: string;
  details?: string[];
}
