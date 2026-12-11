import { createPortal } from 'react-dom';
import { acceptSettings, declineSettings, useConnect } from '@/connect/connect';
import { listOf } from '@/connect/sharedSettings';
import { t } from '@/i18n';

const primary = 'flex-1 rounded-pill bg-key-bg px-5 py-2 type-body-emphasized text-white';
const secondary = 'flex-1 rounded-pill bg-quaternary px-4 py-2 type-body-emphasized text-primary';

/** "Send my settings" from another device (the phone's Connect list): take them here, or not. */
export function SettingsOfferAsk() {
  const offer = useConnect((s) => s.offer);
  if (!offer) return null;
  return createPortal(
    <div className="fixed inset-0 z-(--z-modal) grid animate-fade place-items-center bg-scrim p-4 [backdrop-filter:blur(6px)]">
      <div
        key={offer.id}
        className="flex w-[min(440px,100%)] animate-zoom flex-col rounded-[18px] bg-page px-6 pt-6 pb-5 shadow-glass"
        role="dialog"
        aria-modal="true"
        aria-labelledby="settings-offer-title"
        aria-describedby="settings-offer-detail"
        onKeyDown={(e) => e.key === 'Escape' && declineSettings()}
      >
        <h2 id="settings-offer-title" className="type-title-2-emphasized text-pretty">
          {offer.name ? t('Use {name}’s settings?', { name: offer.name }) : t('Use settings from your other device?')}
        </h2>
        <p id="settings-offer-detail" className="mt-1.5 type-body text-secondary text-pretty">
          {t('{list} will change to match.', { list: listOf(offer.settings.labels) })}
        </p>
        <div className="mt-5 flex gap-2">
          <button type="button" className={secondary} onClick={declineSettings}>{t('Not now')}</button>
          <button type="button" className={primary} onClick={acceptSettings} autoFocus>{t('Apply')}</button>
        </div>
      </div>
    </div>,
    document.body,
  );
}
