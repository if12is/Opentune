import { ArrowUpRight, AudioLines, ChevronRight, Globe, Info, Lock, Mic2, MonitorSmartphone, Palette, Play, Plug, Smartphone, Tv, Users, Wrench, type LucideIcon } from 'lucide-react';
import { socialLinks } from '@/config/protocol';
import { Suspense, useEffect, useRef, useState, type ComponentType, type ReactNode } from 'react';
import { lazyRecovering } from '@/lib/staleBuild';
import { MdOutlineExtension } from 'react-icons/md';
import { SiApplemusic, SiDiscord, SiGithub, SiLastdotfm, SiSpotify, SiTelegram, SiYoutubemusic } from 'react-icons/si';
import { PageHeader } from '@/components/PageHeader';
import { PrefetchLink } from '@/components/PrefetchLink';
import { LogoMark } from '@/components/icons/LogoMark';
import { config } from '@/config';
import { isMobileBrowser } from '@/lib/platform';
import { DesktopCard } from '@/desktop/DesktopCard';
import { isDesktop } from '@/desktop/desktop';
import { useLastFm } from '@/desktop/lastfm';
import { LastFmDetails, lastFmFooter, LastFmIntegration } from '@/desktop/LastFmSettings';
import { telegramText, useHasTelegram, useTelegram } from '@/desktop/telegram';
import { DesktopUpdateSection } from '@/desktop/UpdateSettings';
import { useRemoteConfig } from '@/config/remote';
import { useAddons } from '@/addons/client';
import { useDiscord } from '@/extension/useDiscord';
import { useExtension } from '@/extension/useExtension';
import { useYtAuth } from '@/extension/useYtAuth';
import { useRoom } from '@/together/room';
import { useConnect } from '@/connect/connect';
import { useHistorySettings } from '@/playback/historyReporting';
import { CROSSFADE_CHOICES, usePlayer } from '@/state/player';
import { AppleMusicIntegration, AppleMusicToggles, CanvasToggle, LyricSourcesAccess, SpotifyIntegration, Toggle } from './IntegrationSettings';
import { AppearanceSettings } from './AppearanceSettings';
import { settingsUi } from './settingsStyles';
import { t, tp } from '@/i18n';

const LyricsSettings = lazyRecovering(() => import('@/shell/LyricsSettings').then((m) => ({ default: m.LyricsSettings })));

/** An integration's coloured glyph, as on the Extension page. */
/** Last.fm, in the desktop app: the main process holds the session and sends the scrobbles. */
function LastFmSection() {
  const state = useLastFm();
  return (
    <>
      <section className={`${settingsUi.group} mt-3`}>
        <div className={settingsUi.integration}>
          <Glyph Icon={SiLastdotfm} color="#d51007" />
          <span className={settingsUi.integrationName}>Last.fm</span>
          <LastFmIntegration />
        </div>
        <LastFmDetails />
      </section>
      <p className={settingsUi.footer}>
        {state?.problem && !state.waiting ? `${state.problem} ` : ''}
        {lastFmFooter(state?.buildHasKeys ?? true)}
      </p>
    </>
  );
}

function Glyph({ Icon, color, ink }: { Icon: ComponentType<{ size?: number }>; color: string; ink?: string }) {
  return (
    <span className={settingsUi.integrationIcon} style={{ backgroundColor: color, ...(ink && { color: ink }) }}>
      <Icon size={15} />
    </span>
  );
}

/** Telegram, in the desktop app with TDLib for this system: music from the listener's own chats. */
function TelegramRow() {
  const has = useHasTelegram();
  const info = useTelegram();
  if (!has) return null;
  return <LinkRow to="/settings/telegram" icon={<Glyph Icon={SiTelegram} color="#2aabee" />} title={t('Telegram')} value={telegramText(info)} />;
}

/** A row that opens a page of its own. */
function LinkRow({ to, icon, title, value }: { to: string; icon?: ReactNode; title: string; value?: string | null }) {
  return (
    <PrefetchLink to={to} className={`${icon ? settingsUi.integration : settingsUi.integrationPlain} ${settingsUi.linkRow}`}>
      {icon}
      <span className={settingsUi.integrationName}>{title}</span>
      <span className={settingsUi.value}>
        {value && <span>{value}</span>}
        <ChevronRight size={16} className="flex-none text-tertiary rtl:-scale-x-100" />
      </span>
    </PrefetchLink>
  );
}

/** A row that leaves for another site. */
function ExternalRow({ href, icon, title, value }: { href: string; icon: ReactNode; title: string; value?: string }) {
  return (
    <a href={href} target="_blank" rel="noreferrer" className={`${settingsUi.integration} ${settingsUi.linkRow}`}>
      {icon}
      <span className={settingsUi.integrationName}>{title}</span>
      <span className={settingsUi.value}>
        {value && <span>{value}</span>}
        <ArrowUpRight size={16} className="flex-none text-tertiary rtl:-scale-x-100" />
      </span>
    </a>
  );
}

/** The page's sections, in order: the side list and the chips are built from this. */
const SECTIONS: { id: string; name: string; icon: LucideIcon; color: string }[] = [
  { id: 'audio', name: 'Audio', icon: AudioLines, color: '#e5483a' },
  { id: 'playback', name: 'Playback', icon: Play, color: '#2fa84f' },
  { id: 'lyrics', name: 'Lyrics', icon: Mic2, color: '#d6337a' },
  { id: 'appearance', name: 'Appearance', icon: Palette, color: '#8e5bd8' },
  { id: 'accounts', name: 'Accounts', icon: Plug, color: '#3478f6' },
  { id: 'devices', name: 'Your Devices', icon: MonitorSmartphone, color: '#5e5ce6' },
  { id: 'together', name: 'Listen Together', icon: Users, color: '#f08a24' },
  { id: 'about', name: 'About', icon: Info, color: '#636366' },
];

function Section({ id, title, children }: { id: string; title: string; children: ReactNode }) {
  return (
    <section id={`set-${id}`} className="ot-set-section" aria-labelledby={`set-${id}-title`}>
      <h2 id={`set-${id}-title`} className="ot-set-title">{title}</h2>
      {children}
    </section>
  );
}

/** Which section the reader is in: the last one whose title has passed the top quarter of the page. */
function useCurrentSection(): string {
  const [current, setCurrent] = useState(SECTIONS[0]!.id);
  useEffect(() => {
    const page = document.getElementById('scrollable-page');
    if (!page) return;
    let frame = 0;
    const read = () => {
      frame = 0;
      const line = page.getBoundingClientRect().top + page.clientHeight * 0.25;
      let at = SECTIONS[0]!.id;
      for (const { id } of SECTIONS) {
        const el = document.getElementById(`set-${id}`);
        if (el && el.getBoundingClientRect().top <= line) at = id;
      }
      // At the very bottom the last sections may never reach the line; the last one is current.
      if (page.scrollTop + page.clientHeight >= page.scrollHeight - 4) at = SECTIONS[SECTIONS.length - 1]!.id;
      setCurrent(at);
    };
    const onScroll = () => { frame ||= requestAnimationFrame(read); };
    read();
    page.addEventListener('scroll', onScroll, { passive: true });
    return () => {
      page.removeEventListener('scroll', onScroll);
      cancelAnimationFrame(frame);
    };
  }, []);
  return current;
}

function jumpTo(id: string) {
  const reduce = window.matchMedia('(prefers-reduced-motion: reduce)').matches || document.documentElement.dataset.motion === 'false';
  document.getElementById(`set-${id}`)?.scrollIntoView({ behavior: reduce ? 'auto' : 'smooth', block: 'start' });
}

/**
 * The sections, twice over: a list beside the page where there's room for one,
 * chips that stick to the top where there isn't. CSS shows one or the other.
 */
function SectionNav({ current }: { current: string }) {
  const chips = useRef<HTMLDivElement>(null);
  // Keeps the current chip in view as the page scrolls past sections.
  useEffect(() => {
    const row = chips.current;
    const chip = row?.querySelector<HTMLElement>('[aria-current="true"]');
    if (!row || !chip || row.offsetParent === null) return;
    // Measured on screen, so it holds in a right-to-left row too (where scrollLeft counts back from zero).
    const box = row.getBoundingClientRect();
    const at = chip.getBoundingClientRect();
    if (at.left < box.left + 16) row.scrollBy({ left: at.left - box.left - 16, behavior: 'smooth' });
    else if (at.right > box.right - 40) row.scrollBy({ left: at.right - box.right + 40, behavior: 'smooth' });
  }, [current]);
  return (
    <>
      <nav className="ot-set-side" aria-label={t('Settings sections')}>
        {SECTIONS.map(({ id, name, icon: Icon, color }) => (
          <button key={id} aria-current={current === id || undefined} onClick={() => jumpTo(id)}>
            <span style={{ background: color }}><Icon size={14} strokeWidth={2.4} /></span>
            {t(name)}
          </button>
        ))}
      </nav>
      <div ref={chips} className="ot-set-jump" role="navigation" aria-label={t('Settings sections')}>
        {SECTIONS.map(({ id, name }) => (
          <button key={id} aria-current={current === id || undefined} onClick={() => jumpTo(id)}>{t(name)}</button>
        ))}
      </div>
    </>
  );
}

function youtubeText(auth: ReturnType<typeof useYtAuth>): string {
  if (auth.state === 'checking') return t('Checking…');
  if (auth.state === 'unavailable') return t('Needs the extension');
  if (auth.state === 'error') return t('Couldn’t load your account');
  const { browserSignedIn, connected, active } = auth.auth;
  if (!browserSignedIn) return t('Not signed in');
  if (!connected) return t('Disconnected');
  return active ? active.name : t('Couldn’t load your account');
}

/** The extension's state at the top: what works now, and the one thing to do next. */
function ExtensionCard() {
  const extension = useExtension();
  const yt = useYtAuth();
  const present = extension.state === 'present';
  // A phone browser can't install the extension: the app is the one thing to do next there.
  const phone = !present && isMobileBrowser();
  return (
    <section className="ot-set-hero" aria-label={t('OpenTune Arabic Extension')}>
      <LogoMark size={26} className="ot-set-mark" />
      <div className="ot-set-hero-text">
        <p className="type-title-3-emphasized">{present ? t('Extension connected') : t('OpenTune Arabic on the web')}</p>
        <p className="type-body-tall text-secondary">
          {present
            ? t('Version {version} · YouTube Music: {status}', { version: extension.extension.info.version, status: youtubeText(yt) })
            : phone
              ? t('Phone browsers can’t run the extension this page plays through. The Android app plays YouTube Music, with your library, lyrics and add-ons.')
              : t('Install the extension to play YouTube Music, sign in, and use Spotify and Discord.')}
        </p>
      </div>
      {phone ? (
        <a href={config.androidAppUrl} target="_blank" rel="noreferrer" className="ot-set-hero-button">{t('Get the app')}</a>
      ) : (
        <PrefetchLink to="/extension" className={present ? 'ot-set-hero-button ot-quiet' : 'ot-set-hero-button'}>
          {present ? t('Manage') : t('Get the extension')}
        </PrefetchLink>
      )}
    </section>
  );
}

/**
 * Settings (SettingsSheet on the phone): sources and playback first, then
 * how it looks, the accounts it uses, Listen Together, and where OpenTune
 * lives. One page, grouped rows, a list of the sections beside it.
 */
export default function SettingsPage() {
  const links = useRemoteConfig((s) => s.config.data.links);
  const extension = useExtension();
  const yt = useYtAuth();
  const discord = useDiscord();
  const room = useRoom((s) => s.view);
  const connectView = useConnect((s) => s.view);
  const autoplay = usePlayer((s) => s.autoplay);
  const crossfadeSec = usePlayer((s) => s.crossfadeSec);
  const normalize = usePlayer((s) => s.normalize);
  const shareHistory = useHistorySettings((s) => s.share);
  const setShareHistory = useHistorySettings((s) => s.setShare);
  const { setAutoplay, setCrossfade, setNormalize } = usePlayer.getState();
  const [lyrics, setLyrics] = useState(false);
  const sources = useAddons((st) => st.sources.filter((a) => a.enabled && !a.ownerOff).length);
  const jioSaavn = useAddons((st) => st.jioSaavn);
  const sourcesText = [sources ? tp('{n} add-ons', sources) : t('No add-ons'), jioSaavn ? 'JioSaavn' : null].filter(Boolean).join(' · ');
  const present = extension.state === 'present';
  const current = useCurrentSection();
  const discordText = !present
    ? t('Needs the extension')
    : discord.state === 'ready' && discord.discord.connected
      ? discord.discord.enabled
        ? t('On')
        : t('Off')
      : discord.state === 'ready' && discord.discord.available
        ? t('Not connected')
        : t('Update the extension');

  return (
    <div className="ot-settings">
      <div className="ot-set-frame">
      <PageHeader title={t('Settings')} />
      <div className="ot-set-layout">
        <SectionNav current={current} />
        <div className="ot-set-content">
          {isDesktop ? <DesktopCard /> : <ExtensionCard />}

          <Section id="audio" title={t('Audio')}>
            <section className={settingsUi.group}>
              <LinkRow to="/settings/addons" icon={<Glyph Icon={AudioLines} color="#e5483a" />} title={t('Audio sources')} value={sourcesText} />
            </section>
            <p className={settingsUi.footer}>{t('Lossless FLAC from add-ons and 320 kbps from JioSaavn, in the order you choose. YouTube Music is the fallback.')}</p>
          </Section>

          <Section id="playback" title={t('Playback')}>
            <section className={settingsUi.group}>
              <Toggle label={t('AutoPlay')} detail={t('When the queue ends, keep playing similar music.')} checked={autoplay} onChange={setAutoplay} />
              <label className={settingsUi.controlRow}>
                <span className={settingsUi.rowText}>
                  <span>{t('Crossfade')}</span>
                  <span className={settingsUi.rowDetail}>{t('Blend the end of one song into the next.')}</span>
                </span>
                <select className={settingsUi.select} value={crossfadeSec} onChange={(e) => setCrossfade(Number(e.currentTarget.value))}>
                  {CROSSFADE_CHOICES.map((seconds) => (
                    <option key={seconds} value={seconds}>
                      {seconds === 0 ? t('Off') : tp('{n} seconds', seconds)}
                    </option>
                  ))}
                </select>
              </label>
              <Toggle
                label={t('Loudness normalization')}
                detail={t('Turn down songs mastered louder than YouTube’s reference level, so the volume stays even from song to song.')}
                checked={normalize}
                onChange={setNormalize}
              />
            </section>
          </Section>

          <Section id="lyrics" title={t('Lyrics')}>
            <section className={settingsUi.group}>
              <button className={`${settingsUi.integrationPlain} ${settingsUi.linkRow}`} onClick={() => setLyrics(true)}>
                <span className={settingsUi.rowText}>
                  <span>{t('Lyric sources')}</span>
                  <span className={settingsUi.rowDetail}>{t('Order, sources, syllable timing')}</span>
                </span>
                <ChevronRight size={16} className="text-tertiary rtl:-scale-x-100" />
              </button>
              {!isDesktop && (
                <div className={settingsUi.integrationPlain}>
                  <span className={settingsUi.rowText}>
                    <span>{t('Access to lyric sites')}</span>
                    <span className={settingsUi.rowDetail}>{t('KuGou, Musixmatch, Genius and others answer only the extension.')}</span>
                  </span>
                  {present ? <LyricSourcesAccess /> : <span className={settingsUi.value}>{t('Needs the extension')}</span>}
                </div>
              )}
            </section>
          </Section>

          <Section id="appearance" title={t('Appearance')}>
            <AppearanceSettings />
          </Section>

          <Section id="accounts" title={t('Accounts & integrations')}>
            <section className={settingsUi.group}>
              <div className={settingsUi.integration}>
                <Glyph Icon={SiYoutubemusic} color="#ffffff" ink="#ff0033" />
                <span className={settingsUi.integrationName}>{t('YouTube Music')}</span>
                <span className={settingsUi.value}><span>{youtubeText(yt)}</span></span>
              </div>
              <div className={settingsUi.integration}>
                <Glyph Icon={SiSpotify} color="#1ed760" ink="#000000" />
                <span className={settingsUi.integrationName}>{t('Spotify')}</span>
                {present ? <SpotifyIntegration /> : <span className={settingsUi.value}>{t('Needs the extension')}</span>}
              </div>
              {/* The desktop app has no extension. */}
              <LinkRow to="/settings/discord" icon={<Glyph Icon={SiDiscord} color="#5865f2" />} title={t('Discord')} value={discordText} />
              {isDesktop && <TelegramRow />}
              {!isDesktop && (
                <LinkRow
                  to="/extension"
                  icon={<Glyph Icon={MdOutlineExtension} color="#636366" />}
                  title={t('OpenTune Arabic Extension')}
                  value={present ? `v${extension.extension.info.version}` : t('Not installed')}
                />
              )}
            </section>
            {isDesktop && <LastFmSection />}
            <section className={`${settingsUi.group} mt-3 empty:hidden`}>
              <Toggle
                label={t('Share listening activity to YouTube')}
                detail={
                  present && !extension.extension.info.capabilities.includes('yt.stats')
                    ? t('Update the OpenTune Arabic extension to share: this version can’t send plays to YouTube.')
                    : t('Songs you play here go to your YouTube Music history and shape its recommendations.')
                }
                checked={shareHistory}
                onChange={setShareHistory}
              />
              <CanvasToggle />
            </section>
            <h3 className={settingsUi.sectionHeader}>{t('Apple Music')}</h3>
            <section className={settingsUi.group}>
              {/* The desktop app reaches Apple Music's pages without asking, as it does the lyric sites. */}
              {!isDesktop && (
                <div className={settingsUi.integration}>
                  <Glyph Icon={SiApplemusic} color="#fa2d48" />
                  <span className={settingsUi.integrationName}>{t('Access to Apple Music')}</span>
                  {present ? <AppleMusicIntegration /> : <span className={settingsUi.value}>{t('Needs the extension')}</span>}
                </div>
              )}
              <AppleMusicToggles />
            </section>
            <p className={settingsUi.footer}>{t('Animated covers and artist art from Apple Music’s public pages. No Apple Music account needed.')}</p>
          </Section>

          <Section id="devices" title={t('Your Devices')}>
            <section className={settingsUi.group}>
              <LinkRow
                to="/settings/devices"
                icon={<Glyph Icon={MonitorSmartphone} color="#5e5ce6" />}
                title={t('Phone and computer')}
                value={connectView ? (connectView.devices.length ? connectView.devices.map((d) => d.name).join(t(', ')) : t('No other device here now')) : t('Play on one, control from the other')}
              />
            </section>
          </Section>

          <Section id="together" title={t('Listen Together')}>
            <section className={settingsUi.group}>
              <LinkRow
                to="/settings/listen-together"
                icon={<Glyph Icon={Users} color="#f08a24" />}
                title={t('Rooms')}
                value={room && room.phase !== 'ended' ? (room.hosting ? t('Hosting a room') : room.hostName ? t('In {name}’s room', { name: room.hostName }) : t('In a room')) : t('With the web player and the Android app')}
              />
            </section>
          </Section>

          <Section id="about" title={t('About')}>
            {isDesktop && <DesktopUpdateSection />}
            <section className={`${settingsUi.group}${isDesktop ? ' mt-5' : ''}`}>
              <ExternalRow href={config.androidAppUrl} icon={<Glyph Icon={Smartphone} color="#2fa84f" />} title={t('OpenTune Arabic for Android')} value={t('Download')} />
              <ExternalRow href={links.tv} icon={<Glyph Icon={Tv} color="#3478f6" />} title={t('OpenTune Arabic on TV')} />
              <ExternalRow href={`${links.tv}addons/`} icon={<Glyph Icon={Wrench} color="#e5483a" />} title={t('Build an add-on')} />
              <ExternalRow href={links.github} icon={<Glyph Icon={SiGithub} color="#24292f" />} title={t('Source code')} value="GitHub" />
              {/* The website, social accounts, donation page and privacy policy, each only when the dashboard sets it. */}
              {links.website && <ExternalRow href={links.website} icon={<Glyph Icon={Globe} color="#2f7d6d" />} title={t('Website')} />}
              {socialLinks.map((key) => links[key] && (
                <ExternalRow key={key} href={links[key]!} icon={<Glyph Icon={ArrowUpRight} color="#55575e" />} title={SOCIAL_NAMES[key]} />
              ))}
              {links.privacy && <ExternalRow href={links.privacy} icon={<Glyph Icon={Lock} color="#55575e" />} title={t('Privacy policy')} />}
            </section>
            <p className={settingsUi.footer}>{t('OpenTune Arabic is free and open source. Report bugs, suggest features and share the add-ons you build.')}</p>
            <p className={settingsUi.footer} dir="auto">{t('Originally created by justshivv as OpenTune. Arabic edition and RTL support by if12is.')}</p>
          </Section>
        </div>
      </div>
      </div>
      {lyrics && (
        <Suspense fallback={null}>
          <LyricsSettings onClose={() => setLyrics(false)} />
        </Suspense>
      )}
    </div>
  );
}

const SOCIAL_NAMES: Record<(typeof socialLinks)[number], string> = { x: 'X', instagram: 'Instagram', youtube: 'YouTube', telegram: 'Telegram', reddit: 'Reddit' };
