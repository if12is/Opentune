import { Check } from 'lucide-react';
import { liquidGlassSupported } from '@/lib/liquidGlass';
import { ACCENTS, PLAYER_STYLES, useAppearance } from '@/state/appearance';
import { Toggle } from './IntegrationSettings';
import { settingsUi } from './settingsStyles';
import { ARABIC_FONTS, t, useI18n } from '@/i18n';

const label = (value: string) => t(value.replace(/-/g, ' ').replace(/^./, (s) => s.toUpperCase()));

/** A row of choices with the picked one raised, as the app's segmented buttons. */
function Segmented<T extends string>({ title, value, options, onChange }: { title: string; value: T; options: [T, string][]; onChange: (v: T) => void }) {
  return (
    <div className={`${settingsUi.row} flex-wrap gap-3`}>
      <span>{title}</span>
      <div className="ot-segmented" role="radiogroup" aria-label={title}>
        {options.map(([v, name]) => (
          <button key={v} role="radio" aria-checked={value === v} onClick={() => onChange(v)}>{name}</button>
        ))}
      </div>
    </div>
  );
}

export function AppearanceSettings() {
  const a = useAppearance();
  const { lang, setLang, arabicFont, setArabicFont } = useI18n();
  return (
    <>
      <section className={settingsUi.group} aria-label={t('Language')}>
        <div className={`${settingsUi.row} flex-wrap gap-3`}>
          <span>{t('Language')}</span>
          <div className="ot-segmented" role="radiogroup" aria-label={t('Language')}>
            <button role="radio" aria-checked={lang === 'ar'} lang="ar" onClick={() => setLang('ar')}>العربية</button>
            <button role="radio" aria-checked={lang === 'en'} lang="en" onClick={() => setLang('en')}>English</button>
          </div>
        </div>
        <label className={settingsUi.controlRow}>
          <span className={settingsUi.rowText}>
            <span>{t('Arabic font')}</span>
            <span className={settingsUi.rowDetail}>{t('Used for Arabic text. English keeps its own font.')}</span>
          </span>
          <select className={settingsUi.select} value={arabicFont} onChange={(e) => setArabicFont(e.currentTarget.value as typeof arabicFont)}>
            {ARABIC_FONTS.map((f) => <option key={f.id} value={f.id}>{f.name}</option>)}
          </select>
        </label>
      </section>
      <h3 className={settingsUi.sectionHeader}>{t('Appearance')}</h3>
      <section className={settingsUi.group} aria-label={t('Appearance')}>
        <Segmented title={t('Theme')} value={a.mode} options={[['system', t('System')], ['light', t('Light')], ['dark', t('Dark')]]} onChange={(mode) => a.update({ mode })} />
        <Toggle label={t('Pure black')} detail={t('True black surfaces in dark mode.')} checked={a.pureBlack} onChange={(pureBlack) => a.update({ pureBlack })} />
        <Toggle
          label={t('Liquid Glass')}
          detail={liquidGlassSupported() ? t('The player and floating buttons bend what’s behind them, like a lens.') : t('Needs Chrome or Edge. This browser keeps frosted glass.')}
          checked={a.liquidGlass && liquidGlassSupported()}
          onChange={(liquidGlass) => a.update({ liquidGlass })}
        />
        <Toggle label={t('Colors from artwork')} detail={t('Let the playing song color OpenTune Arabic.')} checked={a.artworkColors} onChange={(artworkColors) => a.update({ artworkColors })} />
        <Segmented
          title={t('Page color')}
          value={a.pageTone}
          options={[['auto', t('Automatic')], ['dark', t('Dark')], ['light', t('Light')]]}
          onChange={(pageTone) => a.update({ pageTone })}
        />
        <Toggle
          label={t('Accent glow on Home')}
          detail={t('In dark mode, a soft glow of the accent color behind the top of Home. It follows the playing song when colors come from artwork.')}
          checked={a.homeGlow}
          onChange={(homeGlow) => a.update({ homeGlow })}
        />
        <fieldset className="ot-accent-picker hairline-[16px]">
          <legend>
            {t('Accent color')}
            {a.artworkColors && <span>{t('Picking one turns off colors from artwork.')}</span>}
          </legend>
          <div>
            {ACCENTS.map(([name, color]) => (
              <button key={color} aria-label={t(name)} title={t(name)} aria-pressed={!a.artworkColors && a.accent === color} onClick={() => a.update({ accent: color, artworkColors: false })} style={{ background: color }}>
                {!a.artworkColors && a.accent === color && <Check size={16} strokeWidth={3} />}
              </button>
            ))}
          </div>
        </fieldset>
      </section>
      <h3 className={settingsUi.sectionHeader}>{t('Now Playing')}</h3>
      <section className={settingsUi.group} aria-label={t('Now Playing')}>
        <Segmented title={t('Background')} value={a.playerBackground} options={[['mesh', t('Mesh')], ['gradient', t('Gradient')], ['echo', t('Echo glow')]]} onChange={(playerBackground) => a.update({ playerBackground })} />
        <label className={settingsUi.controlRow}>
          {t('Player style')}
          <select className={settingsUi.select} value={a.playerStyle} onChange={(e) => a.update({ playerStyle: e.target.value as typeof a.playerStyle })}>
            {PLAYER_STYLES.map((v) => <option key={v} value={v}>{label(v)}</option>)}
          </select>
        </label>
        <Toggle label={t('Animations')} detail={t('Moving artwork, the player’s waves and page motion. Your system’s reduced-motion setting also applies.')} checked={a.motion} onChange={(motion) => a.update({ motion })} />
      </section>
      <p className={settingsUi.footer}>{t('Saved in this browser. Wallpaper colors are in the Android app.')}</p>
    </>
  );
}
