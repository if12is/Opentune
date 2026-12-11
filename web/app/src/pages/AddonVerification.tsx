import { useEffect, useState } from 'react';
import { disconnectVerification, pollPairing, startPairing, verifiedAddonName, verifiedUntil, type Pairing } from '@/addons/verification';
import { formatDate, t } from '@/i18n';

export function AddonVerification({ origin }: { origin: string }) {
  const name = verifiedAddonName(origin);
  const [pair, setPair] = useState<Pairing | null>(null), [until, setUntil] = useState(0), [message, setMessage] = useState(''), [busy, setBusy] = useState(false);
  useEffect(() => { void verifiedUntil(origin).then(setUntil).catch(() => setMessage(t('Browser storage is unavailable. Enable storage to verify this browser.'))); }, [origin]);
  useEffect(() => {
    if (!pair) return;
    let active = true, timer: ReturnType<typeof setTimeout>;
    const poll = async () => {
      try {
        const ready = await pollPairing(pair); if (!active) return;
        if (ready) { setUntil(await verifiedUntil(origin)); setPair(null); setMessage(t('Browser verified. The protected source is ready.')); }
        else timer = setTimeout(() => void poll(), 3000);
      } catch (e) { if (active) { setPair(null); setMessage(e instanceof Error ? e.message : t('Verification failed')); } }
    };
    timer = setTimeout(() => void poll(), 3000);
    return () => { active = false; clearTimeout(timer); };
  }, [pair, origin]);
  const button = 'rounded-pill bg-quinary px-4 py-2 disabled:opacity-45';
  return <section className="mx-4 mb-4 rounded-2xl bg-secondary/10 p-4" aria-label={t('{name} source verification', { name })}>
    <h2 className="font-semibold">{t('Protected {name} source', { name })}</h2>
    <p className="my-3 text-secondary">{t('{name} protects its streams with this verification. Your public add-ons work independently. Approve this browser in the current official Android or TV app. Access lasts up to 12 hours.', { name })}</p>
    {until > Date.now() && <p className="my-3">{t('Verified until {time}', { time: formatDate(until, { dateStyle: 'medium', timeStyle: 'short' }) })}</p>}
    {!pair && <button className={button} disabled={busy} onClick={() => { setBusy(true); setMessage(''); void startPairing(origin).then(setPair).catch(e => setMessage(e instanceof Error ? e.message : t('Could not start verification'))).finally(() => setBusy(false)); }}>{busy ? t('Starting…') : until > Date.now() ? t('Verify again') : t('Verify browser')}</button>}
    {until > 0 && <button className={button} onClick={() => void disconnectVerification(origin).then(() => { setUntil(0); setMessage(t('This browser’s local key and session were removed.')); })}>{t('Disconnect browser')}</button>}
    {pair && <div className="mt-3 space-y-3">
      <p>{t('Confirmation code:')} <strong className="font-mono tracking-widest" dir="ltr">{pair.code}</strong></p>
      <p className="text-secondary">{t('Open this link on your verified Android or TV device. Approve only when the app shows this same code and website.')}</p>
      <a className={button} href={pair.link}>{t('Open OpenTune Arabic')}</a>{' '}
      <button className={button} onClick={() => void navigator.clipboard.writeText(pair.link).then(() => setMessage(t('Approval link copied. Open it on your verified device.'))).catch(() => setMessage(t('Copy the approval link below.')))}>{t('Copy approval link')}</button>
      <input aria-label={t('Browser approval link')} readOnly dir="ltr" value={pair.link} className="block w-full bg-quinary p-2 rounded-lg" onFocus={e => e.currentTarget.select()} />
      <button className={button} onClick={() => { setPair(null); setMessage(t('Request cancelled locally. It expires automatically in five minutes.')); }}>{t('Cancel')}</button>
      <p className="text-secondary">{t('Waiting for your approval…')}</p>
    </div>}
    <p className="mt-3 text-secondary" role="status">{message}</p>
  </section>;
}
