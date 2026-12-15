import { useTranslation } from 'react-i18next';

/** Big round "play" button, with a smaller slow-down button next to it. */
export function SpeakerButton({ onPlay, onSlow, big = true }: { onPlay: () => void; onSlow?: () => void; big?: boolean }) {
  const { t } = useTranslation();
  return (
    <div className="speaker">
      <button type="button" className={`speaker__btn ${big ? 'speaker__btn--big' : ''}`} onClick={onPlay} aria-label={t('learn.listen')}>
        <svg viewBox="0 0 24 24" aria-hidden="true"><path d="M4 9v6h4l5 4V5L8 9H4zm12.5 3a4.5 4.5 0 0 0-2.5-4v8a4.5 4.5 0 0 0 2.5-4zM14 3.2v2.1a7 7 0 0 1 0 13.4v2.1a9 9 0 0 0 0-17.6z" /></svg>
      </button>
      {onSlow && (
        <button type="button" className="speaker__slow" onClick={onSlow}>{t('learn.slow')}</button>
      )}
    </div>
  );
}
