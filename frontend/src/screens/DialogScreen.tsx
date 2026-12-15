import { useEffect, useState } from 'react';
import { useTranslation } from 'react-i18next';
import { dialogApi } from '../api/DialogApi';
import { DialogLines } from '../components/DialogLines';
import { Loader } from '../components/Loader';
import { RolePlay } from '../components/RolePlay';
import { DialogSpeaker, type DialogTopic } from '../constants/enums';
import { useAsync } from '../hooks/useAsync';
import { useDialogPlayer } from '../hooks/useDialogPlayer';
import { useLoad } from '../hooks/useLoad';
import type { Dialog, DialogTopics } from '../models/dialog';
import { BaseScreen } from './BaseScreen';

/** Sample everyday dialogues (DailyDialog): read, listen, translate once, save lines, role play. No model call. */
export function DialogScreen() {
  const { t } = useTranslation();
  const topics = useLoad(() => dialogApi.topics(), []);
  const [topic, setTopic] = useState<DialogTopic | null>(null);
  const [dialog, setDialog] = useState<Dialog | null>(null);
  const job = useAsync();

  const next = async (chosen = topic) => {
    const result = await job.run(() => dialogApi.random(chosen));
    if (result) setDialog(result);
  };
  const ready = (topics.data?.total ?? 0) > 0;
  useEffect(() => {
    if (ready && !dialog) void next(null);
    // eslint-disable-next-line react-hooks/exhaustive-deps -- first dialogue once data is there
  }, [ready]);

  return (
    <BaseScreen title={t('dialogs.title')} subtitle={t('dialogs.subtitle')} loading={topics.loading} error={topics.error ?? job.error} onRetry={topics.reload}>
      {topics.data && !ready && <NotLoaded data={topics.data} onRetry={topics.reload} />}
      {topics.data && ready && (
        <TopicChips data={topics.data} value={topic} onChange={(v) => { setTopic(v); void next(v); }} />
      )}
      {job.loading && <Loader />}
      {dialog && !job.loading && <DialogBody key={dialog.id} dialog={dialog} onUpdate={setDialog} onNext={() => next()} />}
      {ready && <p className="muted small">{t('dialogs.credit')}</p>}
    </BaseScreen>
  );
}

function NotLoaded({ data, onRetry }: { data: DialogTopics; onRetry: () => void }) {
  const { t } = useTranslation();
  return (
    <section className="panel">
      <p>{data.importing ? t('dialogs.importing') : t('dialogs.missing')}</p>
      <button type="button" className="btn btn--ghost btn--small" onClick={onRetry}>{t('dialogs.checkAgain')}</button>
    </section>
  );
}

function TopicChips({ data, value, onChange }: { data: DialogTopics; value: DialogTopic | null; onChange: (v: DialogTopic | null) => void }) {
  const { t } = useTranslation();
  const chip = (active: boolean) => `chip chip--button ${active ? 'chip--active' : ''}`;
  return (
    <div className="chips" role="group" aria-label={t('dialogs.topics')}>
      <button type="button" className={chip(value === null)} onClick={() => onChange(null)}>{t('dialogs.anyTopic')}</button>
      {data.topics.map(({ topic, count }) => (
        <button key={topic} type="button" className={chip(value === topic)} onClick={() => onChange(topic)}>
          {t(`enum.dialogTopic.${topic}`)} <span className="muted">{count}</span>
        </button>
      ))}
    </div>
  );
}

function DialogBody({ dialog, onUpdate, onNext }: { dialog: Dialog; onUpdate: (d: Dialog) => void; onNext: () => void }) {
  const { t } = useTranslation();
  const player = useDialogPlayer();
  const translating = useAsync();
  const [showTranslation, setShowTranslation] = useState(dialog.translated);
  const [role, setRole] = useState<DialogSpeaker | null>(null);

  const translate = async () => {
    const result = await translating.run(() => dialogApi.translate(dialog.id));
    if (result) { onUpdate(result); setShowTranslation(true); }
  };
  const startRole = (r: DialogSpeaker) => { player.stop(); setRole(r); };

  if (role) return <RolePlay lines={dialog.lines} role={role} say={player.say} onExit={() => setRole(null)} />;
  return (
    <article className="panel dialog">
      <div className="dialog__toolbar">
        <span className="chip">{t(`enum.dialogTopic.${dialog.topic}`)}</span>
        {player.supported && (
          <button type="button" className="btn btn--ghost btn--small" onClick={() => (player.playing ? player.stop() : player.playAll(dialog.lines))}>
            {player.playing ? t('interview.stopListening') : t('dialogs.listenAll')}
          </button>
        )}
        {dialog.translated
          ? <button type="button" className="btn btn--ghost btn--small" onClick={() => setShowTranslation(!showTranslation)}>
              {showTranslation ? t('reading.hideTranslation') : t('reading.showTranslation')}
            </button>
          : <button type="button" className="btn btn--ghost btn--small" disabled={translating.loading} onClick={translate}>
              {translating.loading ? t('dialogs.translating') : t('dialogs.translate')}
            </button>}
        <span className="dialog__spacer" />
        <button type="button" className="btn btn--primary btn--small" onClick={onNext}>{t('dialogs.next')}</button>
      </div>
      {translating.error && <p className="answer-box__error small">{translating.error.message}</p>}
      <DialogLines lines={dialog.lines} showTranslation={showTranslation} current={player.current} onSay={(l) => player.say(l)} />
      <div className="dialog__roles">
        <span className="muted small">{t('dialogs.rolePlayPrompt')}</span>
        <button type="button" className="btn btn--ghost btn--small" onClick={() => startRole(DialogSpeaker.A)}>{t('dialogs.playAs', { role: 'A' })}</button>
        <button type="button" className="btn btn--ghost btn--small" onClick={() => startRole(DialogSpeaker.B)}>{t('dialogs.playAs', { role: 'B' })}</button>
      </div>
    </article>
  );
}
