import { useTranslation } from 'react-i18next';
import { CONVERSATION_TOPICS, LanguageCode, type EnglishLevel, type ProgrammingLanguage, type Seniority } from '../constants/enums';
import type { CreateSessionRequest } from '../models/session';
import type { Options } from '../models/meta';
import type { SetupErrors, UpdateSetup } from '../hooks/useSetupForm';
import { Field } from './Field';

export interface SetupFieldProps {
  values: CreateSessionRequest;
  errors: SetupErrors;
  options: Options | null;
  update: UpdateSetup;
}

export function RoleFields({ values, errors, options, update, withName }: SetupFieldProps & { withName?: boolean }) {
  const { t } = useTranslation();
  return (
    <div className="form__row">
      {withName && (
        <Field label={`${t('setup.candidateName')} (${t('common.optional')})`}>
          <input className="input" value={values.candidateName ?? ''} onChange={(e) => update('candidateName', e.target.value)} />
        </Field>
      )}
      <Field label={t('setup.targetRole')} error={errors.targetRole}>
        <input className="input" value={values.targetRole ?? ''} placeholder={t('setup.targetRolePlaceholder')}
          onChange={(e) => update('targetRole', e.target.value)} />
      </Field>
      <Field label={t('setup.seniority')}>
        <select className="input" value={values.seniority} onChange={(e) => update('seniority', e.target.value as Seniority)}>
          {(options?.seniorities ?? []).map((s) => <option key={s} value={s}>{t(`enum.seniority.${s}`)}</option>)}
        </select>
      </Field>
    </div>
  );
}

/** Optional: focus the interview on one programming language (theory from a question bank + AI, ~3 practical questions). */
export function ProgrammingLanguageField({ values, options, update }: SetupFieldProps) {
  const { t } = useTranslation();
  return (
    <Field label={`${t('setup.programmingLanguage')} (${t('common.optional')})`} hint={t('setup.programmingLanguageHint')}>
      <select className="input" value={values.programmingLanguage ?? ''}
        onChange={(e) => update('programmingLanguage', (e.target.value || null) as ProgrammingLanguage | null)}>
        <option value="">{t('setup.noProgrammingLanguage')}</option>
        {(options?.programmingLanguages ?? []).map((l) => <option key={l} value={l}>{t(`enum.programmingLanguage.${l}`)}</option>)}
      </select>
    </Field>
  );
}

export function TurnCountField({ values, options, update, labelKey }: SetupFieldProps & { labelKey: string }) {
  const { t } = useTranslation();
  return (
    <Field label={t(labelKey)}>
      <input className="input" type="number" min={options?.minTurns} max={options?.maxTurns}
        value={values.totalTurns} onChange={(e) => update('totalTurns', Number(e.target.value))} />
    </Field>
  );
}

export function InterviewLanguageField({ values, options, update }: SetupFieldProps) {
  const { t } = useTranslation();
  const setLanguage = (language: LanguageCode) => {
    update('language', language);
    if (language !== LanguageCode.EN) update('languageFeedback', false);
  };
  return (
    <Field label={t('setup.language')}>
      <select className="input" value={values.language} onChange={(e) => setLanguage(e.target.value as LanguageCode)}>
        {(options?.languages ?? []).map((l) => <option key={l} value={l}>{t(`enum.language.${l}`)}</option>)}
      </select>
    </Field>
  );
}

/** Level of the learner and language of the explanations in the feedback card. */
export function EnglishFields({ values, options, update }: SetupFieldProps) {
  const { t } = useTranslation();
  return (
    <div className="form__row">
      <Field label={t('setup.level')} hint={t('setup.levelHint')}>
        <select className="input" value={values.level} onChange={(e) => update('level', e.target.value as EnglishLevel)}>
          {(options?.levels ?? []).map((l) => <option key={l} value={l}>{t(`enum.level.${l}`)}</option>)}
        </select>
      </Field>
      <Field label={t('setup.feedbackLanguage')}>
        <select className="input" value={values.feedbackLanguage} onChange={(e) => update('feedbackLanguage', e.target.value as LanguageCode)}>
          {(options?.languages ?? []).map((l) => <option key={l} value={l}>{t(`enum.language.${l}`)}</option>)}
        </select>
      </Field>
    </div>
  );
}

export function CheckboxField({ checked, disabled, label, onChange }: { checked: boolean; disabled?: boolean; label: string; onChange: (v: boolean) => void }) {
  return (
    <label className="checkbox">
      <input type="checkbox" checked={checked} disabled={disabled} onChange={(e) => onChange(e.target.checked)} />
      {label}
    </label>
  );
}

export function FocusField({ values, update }: SetupFieldProps) {
  const { t } = useTranslation();
  return (
    <Field label={t('setup.focus')} hint={t('setup.focusHint')}>
      <textarea className="input" rows={3} value={values.focus ?? ''} placeholder={t('setup.focusPlaceholder')}
        onChange={(e) => update('focus', e.target.value)} />
    </Field>
  );
}

/** Free-text topic with one-click presets. */
export function TopicField({ values, errors, update }: SetupFieldProps) {
  const { t } = useTranslation();
  return (
    <Field label={t('setup.topic')} error={errors.topic}>
      <input className="input" value={values.topic ?? ''} placeholder={t('setup.topicPlaceholder')}
        onChange={(e) => update('topic', e.target.value)} />
      <div className="chips">
        {CONVERSATION_TOPICS.map((key) => {
          const label = t(`setup.topics.${key}`);
          return (
            <button key={key} type="button" className={`chip chip--button ${values.topic === label ? 'chip--active' : ''}`}
              onClick={() => update('topic', label)}>{label}</button>
          );
        })}
      </div>
    </Field>
  );
}

export function ExperienceField({ values, update }: SetupFieldProps) {
  const { t } = useTranslation();
  return (
    <Field label={`${t('setup.experienceNote')} (${t('common.optional')})`}>
      <textarea className="input" rows={4} value={values.experienceNote ?? ''} placeholder={t('setup.experiencePlaceholder')}
        onChange={(e) => update('experienceNote', e.target.value)} />
    </Field>
  );
}
