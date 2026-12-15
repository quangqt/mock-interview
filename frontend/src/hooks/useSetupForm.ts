import type { TFunction } from 'i18next';
import { useState } from 'react';
import { useTranslation } from 'react-i18next';
import { ACCEPTED_CV_EXTENSIONS, APP_CONSTANTS } from '../constants/appConstants';
import { EnglishLevel, LanguageCode, PracticeMode, Seniority } from '../constants/enums';
import type { CreateSessionRequest } from '../models/session';
import { setupStorage } from '../services/setupStorage';
import { fileSizeMb, hasAcceptedExtension } from '../utils/format';

export type SetupErrors = Partial<Record<'cv' | 'targetRole' | 'topic', string>>;
export type UpdateSetup = <K extends keyof CreateSessionRequest>(key: K, value: CreateSessionRequest[K]) => void;

const defaultTurns = (mode: PracticeMode): number =>
  mode === PracticeMode.DAILY_CONVERSATION ? APP_CONSTANTS.DEFAULT_CONVERSATION_TURNS : APP_CONSTANTS.DEFAULT_QUESTIONS;

const initialValues = (): CreateSessionRequest => ({
  mode: PracticeMode.CV_INTERVIEW,
  candidateName: '',
  targetRole: '',
  seniority: Seniority.MIDDLE,
  focus: '',
  topic: '',
  language: LanguageCode.EN,
  showTranslation: true,
  languageFeedback: false,
  feedbackLanguage: LanguageCode.VI,
  level: EnglishLevel.B1,
  totalTurns: APP_CONSTANTS.DEFAULT_QUESTIONS,
  experienceNote: '',
  programmingLanguage: null,
  ...setupStorage.load(),
});

/** Form state + per-mode validation for the setup screen. */
export function useSetupForm() {
  const { t } = useTranslation();
  const [values, setValues] = useState<CreateSessionRequest>(initialValues);
  const [cv, setCv] = useState<File | null>(null);
  const [errors, setErrors] = useState<SetupErrors>({});

  const update: UpdateSetup = (key, value) => setValues((prev) => ({ ...prev, [key]: value }));
  const setMode = (mode: PracticeMode) => {
    setErrors({});
    setValues((prev) => ({ ...prev, mode, totalTurns: defaultTurns(mode) }));
  };

  const validate = (): boolean => {
    const next = validateValues(values, cv, t);
    setErrors(next);
    return Object.values(next).every((e) => !e);
  };

  return { values, cv, errors, update, setMode, setCv, validate };
}

function validateValues(values: CreateSessionRequest, cv: File | null, t: TFunction): SetupErrors {
  const roleError = values.targetRole?.trim() ? undefined : t('validation.roleRequired');
  switch (values.mode) {
    case PracticeMode.CV_INTERVIEW:
      return { cv: validateCv(cv, t), targetRole: roleError };
    case PracticeMode.DOMAIN_INTERVIEW:
      return { targetRole: roleError };
    default:
      return { topic: values.topic?.trim() ? undefined : t('validation.topicRequired') };
  }
}

function validateCv(cv: File | null, t: TFunction): string | undefined {
  if (!cv) return t('validation.cvRequired');
  if (!hasAcceptedExtension(cv.name, ACCEPTED_CV_EXTENSIONS)) return t('validation.cvType');
  if (fileSizeMb(cv) > APP_CONSTANTS.MAX_CV_SIZE_MB) return t('validation.cvSize', { size: APP_CONSTANTS.MAX_CV_SIZE_MB });
  return undefined;
}
