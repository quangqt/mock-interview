import { useEffect, type FormEvent } from 'react';
import { useTranslation } from 'react-i18next';
import { useNavigate, useSearchParams } from 'react-router-dom';
import { metaApi } from '../api/MetaApi';
import { CvFileInput } from '../components/CvFileInput';
import { Field } from '../components/Field';
import { LlmStatusBadge } from '../components/LlmStatusBadge';
import { ModePicker } from '../components/ModePicker';
import {
  CheckboxField, EnglishFields, ExperienceField, FocusField, InterviewLanguageField, ProgrammingLanguageField, RoleFields, TopicField,
  TurnCountField,
  type SetupFieldProps,
} from '../components/SetupFields';
import { APP_CONSTANTS } from '../constants/appConstants';
import { LanguageCode, PracticeMode } from '../constants/enums';
import { buildPath, MODE_PARAM, ROUTES } from '../constants/routes';
import { useAsync } from '../hooks/useAsync';
import { useLoad } from '../hooks/useLoad';
import { useSetupForm } from '../hooks/useSetupForm';
import { sessionService } from '../services/sessionService';
import { setupStorage } from '../services/setupStorage';
import { BaseScreen } from './BaseScreen';

export function SetupScreen() {
  const { t } = useTranslation();
  const navigate = useNavigate();
  const form = useSetupForm();
  const options = useLoad(() => metaApi.options(), []);
  const submitting = useAsync();
  const fieldProps: SetupFieldProps = { values: form.values, errors: form.errors, options: options.data, update: form.update };
  const isCv = form.values.mode === PracticeMode.CV_INTERVIEW;
  useModeFromQuery(form.setMode);

  const onSubmit = async (e: FormEvent) => {
    e.preventDefault();
    if (!form.validate()) return;
    setupStorage.save(form.values);
    const cv = isCv ? form.cv : null;
    const session = await submitting.run(() => sessionService.createAndStart(form.values, cv));
    if (session) navigate(buildPath(ROUTES.SESSION, { id: session.id }));
  };

  return (
    <BaseScreen title={t('setup.title')} subtitle={t('app.tagline')} loading={submitting.loading}
      loadingText={t(isCv ? 'setup.creatingCv' : 'setup.creating')} error={submitting.error ?? options.error} actions={<LlmStatusBadge />}>
      <ModePicker value={form.values.mode} onChange={form.setMode} />
      <form className="card form" onSubmit={onSubmit} noValidate>
        {isCv && (
          <Field label={t('setup.cv')} hint={t('setup.cvHint', { size: APP_CONSTANTS.MAX_CV_SIZE_MB })} error={form.errors.cv}>
            <CvFileInput file={form.cv} onChange={form.setCv} />
          </Field>
        )}
        <ModeFields {...fieldProps} />
        <button type="submit" className="btn btn--primary btn--large">{t(`setup.submit.${form.values.mode}`)}</button>
      </form>
    </BaseScreen>
  );
}

/** Dashboard links open the form on a mode: /practice/new?mode=DAILY_CONVERSATION. */
function useModeFromQuery(setMode: (mode: PracticeMode) => void) {
  const [params] = useSearchParams();
  const requested = params.get(MODE_PARAM);
  useEffect(() => {
    if (requested && (Object.values(PracticeMode) as string[]).includes(requested)) setMode(requested as PracticeMode);
    // eslint-disable-next-line react-hooks/exhaustive-deps -- apply once per requested mode
  }, [requested]);
}

function ModeFields(props: SetupFieldProps) {
  const { t } = useTranslation();
  const { values, update } = props;
  const translation = <CheckboxField checked={values.showTranslation} label={t('setup.showTranslation')} onChange={(v) => update('showTranslation', v)} />;
  if (values.mode === PracticeMode.DAILY_CONVERSATION) {
    return (
      <>
        <TopicField {...props} />
        <div className="form__row"><TurnCountField {...props} labelKey="setup.totalTurns" /></div>
        <EnglishFields {...props} />
        {translation}
      </>
    );
  }
  if (values.mode === PracticeMode.DOMAIN_INTERVIEW) {
    return (
      <>
        <RoleFields {...props} />
        <ProgrammingLanguageField {...props} />
        <FocusField {...props} />
        <div className="form__row"><TurnCountField {...props} labelKey="setup.totalQuestions" /></div>
        <EnglishFields {...props} />
        {translation}
      </>
    );
  }
  return <CvInterviewFields {...props} translation={translation} />;
}

function CvInterviewFields(props: SetupFieldProps & { translation: JSX.Element }) {
  const { t } = useTranslation();
  const { values, update, translation } = props;
  const english = values.language === LanguageCode.EN;
  return (
    <>
      <RoleFields {...props} withName />
      <ProgrammingLanguageField {...props} />
      <div className="form__row">
        <InterviewLanguageField {...props} />
        <TurnCountField {...props} labelKey="setup.totalQuestions" />
      </div>
      {translation}
      <CheckboxField checked={english && values.languageFeedback} disabled={!english}
        label={t(english ? 'setup.languageFeedback' : 'setup.languageFeedbackEnglishOnly')} onChange={(v) => update('languageFeedback', v)} />
      {english && values.languageFeedback && <EnglishFields {...props} />}
      <ExperienceField {...props} />
    </>
  );
}
