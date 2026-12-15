import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { useNavigate, useParams } from 'react-router-dom';
import { sessionApi } from '../api/SessionApi';
import { AnswerBox } from '../components/AnswerBox';
import { CallSettingsBar } from '../components/CallSettingsBar';
import { Loader } from '../components/Loader';
import { ProgressBar } from '../components/ProgressBar';
import { QuestionCard } from '../components/QuestionCard';
import { LatestFeedback, TurnHistory } from '../components/TurnHistory';
import { CallMode, LanguageCode, PracticeMode, SessionStatus } from '../constants/enums';
import { buildPath, ROUTES } from '../constants/routes';
import { useAsync } from '../hooks/useAsync';
import { useCallSettings } from '../hooks/useCallSettings';
import { useLoad } from '../hooks/useLoad';
import { useVoices } from '../hooks/useVoices';
import type { Session } from '../models/session';
import { resolveVoice } from '../utils/voices';
import { BaseScreen } from './BaseScreen';

const REPORT_STATUSES: string[] = [SessionStatus.EVALUATING, SessionStatus.EVALUATION_FAILED, SessionStatus.COMPLETED];

/** A running practice session of any mode: AI message, answer box, feedback on the last answer, earlier turns. */
export function SessionScreen() {
  const { t } = useTranslation();
  const { id = '' } = useParams();
  const navigate = useNavigate();
  const { data: session, setData, error, loading, reload } = useLoad(() => sessionApi.getById(id), [id]);
  const action = useAsync();
  const goToReport = () => navigate(buildPath(ROUTES.REPORT, { id }));

  useEffect(() => {
    if (session && REPORT_STATUSES.includes(session.status)) goToReport();
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [session]);

  const submitAnswer = async (answer: string, spoken: boolean) => {
    const updated = await action.run(() => sessionApi.answer(id, answer, spoken));
    if (updated) setData(updated);
  };

  const finish = async (confirmKey?: string) => {
    if (confirmKey && !window.confirm(t(confirmKey))) return;
    const report = await action.run(() => sessionApi.finish(id));
    if (report) goToReport();
  };

  const title = session ? session.title ?? t(`enum.mode.${session.mode}`) : t('common.loading');
  return (
    <BaseScreen title={title} subtitle={session ? t(`enum.mode.${session.mode}`) : undefined} loading={loading}
      error={error ?? action.error} onRetry={error ? reload : undefined}>
      {session && <SessionBody session={session} busy={action.loading} onAnswer={submitAnswer} onFinish={finish} />}
    </BaseScreen>
  );
}

interface BodyProps {
  session: Session;
  busy: boolean;
  onAnswer: (answer: string, spoken: boolean) => void;
  onFinish: (confirmKey?: string) => void;
}

function SessionBody({ session, busy, onAnswer, onFinish }: BodyProps) {
  const { t } = useTranslation();
  const { settings, update } = useCallSettings();
  const [spokenTurnId, setSpokenTurnId] = useState<string | null>(null);
  const [questionSpeaking, setQuestionSpeaking] = useState(false);
  const voices = useVoices();
  const current = session.currentTurn;
  const latest = session.history[session.history.length - 1];
  const speakOptions = { voice: resolveVoice(voices, session.language, settings.voices[session.language]), rate: settings.rate };
  const englishVoice = { voice: resolveVoice(voices, LanguageCode.EN, settings.voices[LanguageCode.EN]), rate: settings.rate };
  const live = settings.mode === CallMode.LIVE;
  const progressKey = session.mode === PracticeMode.DAILY_CONVERSATION ? 'session.progressTurns' : 'interview.progress';
  const progressLabel = t(progressKey, { current: Math.min(session.answeredCount + 1, session.totalTurns), total: session.totalTurns });
  return (
    <div className="interview">
      <CallSettingsBar settings={settings} onChange={update} language={session.language} voices={voices} speakOptions={speakOptions} />
      <ProgressBar done={session.answeredCount} total={session.totalTurns} label={progressLabel} />
      {session.languageFeedback && latest && <LatestFeedback key={`feedback-${latest.id}`} sessionId={session.id} turn={latest} speakOptions={englishVoice} />}
      {current && (
        <QuestionCard key={`question-${current.id}`} turn={current} language={session.language} speakOptions={speakOptions} hideText={settings.hideText}
          autoSpeak={live} onSpoken={() => setSpokenTurnId(current.id)} onSpeakingChange={setQuestionSpeaking} />
      )}
      {busy && <Loader text={t(session.languageFeedback ? 'session.thinkingWithFeedback' : 'interview.thinking')} />}
      {current && !busy && (
        <AnswerBox key={`answer-${current.id}`} defaultSpeechLanguage={session.language} disabled={busy} onSubmit={onAnswer}
          live={live} autoListen={spokenTurnId === current.id} submitMode={settings.submitMode} silenceSeconds={settings.silenceSeconds}
          micBlocked={questionSpeaking} />
      )}
      <FinishActions session={session} busy={busy} onFinish={onFinish} />
      <TurnHistory sessionId={session.id} turns={session.history.slice(0, -1)} speakOptions={englishVoice} />
    </div>
  );
}

function FinishActions({ session, busy, onFinish }: Omit<BodyProps, 'onAnswer'>) {
  const { t } = useTranslation();
  if (session.readyToFinish) {
    return (
      <div className="card finish-box">
        <p>{t('session.readyToFinish')}</p>
        <button type="button" className="btn btn--primary btn--large" disabled={busy} onClick={() => onFinish()}>
          {t('interview.finish')}
        </button>
      </div>
    );
  }
  if (session.answeredCount === 0) return null;
  return (
    <button type="button" className="btn btn--link" disabled={busy} onClick={() => onFinish('session.confirmFinishEarly')}>
      {t('session.finishEarly')}
    </button>
  );
}
