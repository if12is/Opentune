import type { TelegramLibrary, TelegramSong } from '@opentune/shared/bridge';
import { Shuffle } from 'lucide-react';
import { useMemo, useState } from 'react';
import { Navigate, useNavigate, useParams } from 'react-router';
import { PageHeader } from '@/components/PageHeader';
import { PrefetchLink } from '@/components/PrefetchLink';
import { PlayIcon } from '@/components/icons/Transport';
import { Artwork } from '@/components/music/Artwork';
import { detailButton } from '@/components/music/DetailHeader';
import { playList, shuffleList } from '@/components/music/play';
import { EmptyState, LoadError, stateStyles } from '@/components/music/States';
import { TrackList } from '@/components/music/TrackList';
import { isDesktop } from '@/desktop/desktop';
import { trackOfSong, useHasTelegram, useTelegram, useTelegramLibrary } from '@/desktop/telegram';
import type { QueueSource } from '@/playback/queue/timeline';
import { PlainSkeleton } from '@/skeletons/PageSkeletons';
import { t, tp } from '@/i18n';
import { seeAllGrid, seeAllTracks } from './pageStyles';

/**
 * Songs from the listener's Telegram chats, in the desktop app (TelegramLibraryScreen on the
 * phone): every song, or by album or artist. They play like any other song: the queue, seeking
 * and Now Playing are the same; the main process serves the file as it downloads.
 */

type Section = 'songs' | 'albums' | 'artists';
const SECTIONS: [Section, () => string][] = [
  ['songs', () => t('Songs')],
  ['albums', () => t('Albums')],
  ['artists', () => t('Artists')],
];
const isSection = (s: string | undefined): s is Section => s === 'songs' || s === 'albums' || s === 'artists';

const href = (section: Section, id?: string) => (id ? `/telegram/${section}/${encodeURIComponent(id)}` : `/telegram/${section}`);

export default function TelegramPage() {
  const params = useParams();
  const has = useHasTelegram();
  const info = useTelegram();
  const library = useTelegramLibrary();
  const section = params.section ?? 'songs';

  if (!isDesktop) return <Navigate to="/home" replace />;
  if (!isSection(section)) return <Navigate to="/telegram" replace />;
  if (!has) return <EmptyState title={t('Telegram isn’t in this version of OpenTune Arabic')} />;
  if (!info) return <PlainSkeleton />;
  if (info.state.step !== 'ready') {
    return (
      <>
        <PageHeader title={t('Telegram')} />
        <div className={stateStyles.state}>
          <p className={stateStyles.title}>{t('Play music from your Telegram chats')}</p>
          <p className={stateStyles.detail}>
            {t('Sign in to Telegram, choose the chats with your music, and the songs in them appear here. OpenTune Arabic only reads: it never sends anything or marks anything read.')}
          </p>
          <PrefetchLink to="/settings/telegram" className={stateStyles.button}>
            {info.state.step === 'keys' ? t('Set Up Telegram') : t('Continue Signing In')}
          </PrefetchLink>
        </div>
      </>
    );
  }
  if (library.isError && !library.data) return <LoadError error={library.error} onRetry={() => void library.refetch()} />;
  if (!library.data) return <PlainSkeleton />;
  if (params.id) return <Detail library={library.data} section={section} id={params.id} />;
  return <Overview library={library.data} section={section} syncing={!!info.syncing} chats={info.sources.length} />;
}

function Tabs({ section }: { section: Section }) {
  const navigate = useNavigate();
  return (
    <div className="ot-segmented" role="radiogroup" aria-label={t('Show')}>
      {SECTIONS.map(([s, name]) => (
        <button key={s} role="radio" aria-checked={section === s} onClick={() => navigate(href(s), { replace: true })}>
          {name()}
        </button>
      ))}
    </div>
  );
}

function Overview({ library, section, syncing, chats }: { library: TelegramLibrary; section: Section; syncing: boolean; chats: number }) {
  const [filter, setFilter] = useState('');
  const needle = filter.trim().toLowerCase();
  const matches = (...texts: (string | null | undefined)[]) => !needle || texts.some((t) => t?.toLowerCase().includes(needle));
  const tracks = useMemo(
    () => library.songs.filter((s) => !needle || [s.title, s.artist, s.album].some((t) => t?.toLowerCase().includes(needle))).map(trackOfSong),
    [library, needle],
  );
  const source: QueueSource = { title: t('Telegram'), type: 'library', id: 'telegram' };
  const empty = !library.songs.length;
  return (
    <>
      <PageHeader title={t('Telegram')} />
      <div className="mx-(--body-gutter) mt-4 flex flex-wrap items-center gap-3.5">
        {section === 'songs' && !empty && (
          <>
            <button className={detailButton.circle} aria-label={t('Shuffle')} onClick={() => shuffleList(tracks, { source })} disabled={!tracks.length}>
              <Shuffle size={18} strokeWidth={2.2} />
            </button>
            <button className={detailButton.pill} onClick={() => playList(tracks, 0, { source })} disabled={!tracks.length}>
              <PlayIcon size={18} />
              <span>{t('Play')}</span>
            </button>
          </>
        )}
        <Tabs section={section} />
        {!empty && (
          <input
            type="search"
            className="ms-auto h-9 w-[min(260px,100%)] rounded-pill border border-search-border bg-page px-3.5 type-body text-primary placeholder:text-tertiary max-sm:ms-0 max-sm:w-full"
            placeholder={t('Filter')}
            aria-label={t('Filter Telegram songs')}
            value={filter}
            onChange={(e) => setFilter(e.target.value)}
          />
        )}
      </div>
      {empty &&
        (syncing ? (
          <EmptyState title={t('Reading your chats…')} detail={t('Songs appear here as they’re found.')} />
        ) : chats ? (
          <EmptyState title={t('No songs yet')} detail={t('None of the chats you chose has audio files OpenTune Arabic can play.')} />
        ) : (
          <div className={stateStyles.state}>
            <p className={stateStyles.title}>{t('Choose your chats')}</p>
            <p className={stateStyles.detail}>{t('Pick the chats, groups and channels with your music.')}</p>
            <PrefetchLink to="/settings/telegram" className={stateStyles.button}>
              {t('Choose Chats')}
            </PrefetchLink>
          </div>
        ))}
      {!empty && section === 'songs' && (
        <div className={seeAllTracks}>
          {tracks.length ? <TrackList tracks={tracks} variant="playlist" source={source} /> : <EmptyState title={t('No Matches')} />}
        </div>
      )}
      {!empty && section === 'albums' && (
        <Grid
          items={library.albums
            .filter((a) => matches(a.title, a.artist))
            .map((a) => ({ id: a.id, title: a.title, subtitle: a.year ? `${a.artist} · ${a.year}` : a.artist, artworkUrl: a.artworkUrl }))}
          section="albums"
        />
      )}
      {!empty && section === 'artists' && (
        <Grid
          items={library.artists
            .filter((a) => matches(a.name))
            .map((a) => ({ id: a.id, title: a.name, subtitle: tp('{n} songs', a.songIds.length), artworkUrl: a.artworkUrl }))}
          section="artists"
          round
        />
      )}
    </>
  );
}

interface Card {
  id: string;
  title: string;
  subtitle: string;
  artworkUrl: string | null;
}

function Grid({ items, section, round }: { items: Card[]; section: Section; round?: boolean }) {
  if (!items.length) return <EmptyState title={section === 'albums' ? t('No albums') : t('No artists')} detail={t('Songs with album tags are grouped here.')} />;
  const radius = round ? '50%' : 'var(--radius-artwork-medium)';
  return (
    <ul className={seeAllGrid}>
      {items.map((item) => (
        <li key={item.id} className="flex min-w-0 flex-col">
          <div className="ot-lockup-art relative" style={{ borderRadius: radius }}>
            <Artwork src={item.artworkUrl} displayWidth={220} aspect={1} radius={radius} />
            <PrefetchLink to={href(section, item.id)} className="absolute inset-0 z-1 rounded-[inherit]" aria-label={item.title} />
          </div>
          <div className={`mt-2 flex min-w-0 flex-col gap-px${round ? ' items-center text-center' : ''}`}>
            <PrefetchLink to={href(section, item.id)} className="ot-link truncate type-callout">
              {item.title}
            </PrefetchLink>
            <span className="truncate type-callout text-secondary">{item.subtitle}</span>
          </div>
        </li>
      ))}
    </ul>
  );
}

function Detail({ library, section, id }: { library: TelegramLibrary; section: Section; id: string }) {
  const byId = useMemo(() => new Map(library.songs.map((s) => [s.id, s])), [library]);
  const pick = (ids: readonly string[]) => ids.map((i) => byId.get(i)).filter((s): s is TelegramSong => !!s);
  const album = section === 'albums' ? library.albums.find((a) => a.id === id) : null;
  const artist = section === 'artists' ? library.artists.find((a) => a.id === id) : null;
  if (!album && !artist) return <Navigate to={href(section)} replace />;
  const title = album?.title ?? artist!.name;
  const songs = pick(album?.songIds ?? artist!.songIds);
  const tracks = songs.map(trackOfSong);
  const source: QueueSource = { title, type: album ? 'album' : 'artist', id: `telegram:${id}` };
  const albums = artist ? library.albums.filter((a) => artist.albumIds.includes(a.id)) : [];
  return (
    <>
      <PageHeader title={title} back={{ to: href(section), label: t('Telegram') }} />
      <div className="mx-(--body-gutter) mt-4 flex flex-wrap items-center gap-3.5">
        <button className={detailButton.circle} aria-label={t('Shuffle')} onClick={() => shuffleList(tracks, { source })} disabled={!tracks.length}>
          <Shuffle size={18} strokeWidth={2.2} />
        </button>
        <button className={detailButton.pill} onClick={() => playList(tracks, 0, { source })} disabled={!tracks.length}>
          <PlayIcon size={18} />
          <span>{t('Play')}</span>
        </button>
        <span className="type-body text-secondary">
          {album ? `${album.artist}${album.year ? ` · ${album.year}` : ''} · ` : ''}
          {tp('{n} songs', songs.length)}
        </span>
      </div>
      {albums.length > 0 && (
        <Grid
          items={albums.map((a) => ({ id: a.id, title: a.title, subtitle: a.year ? String(a.year) : t('Album'), artworkUrl: a.artworkUrl }))}
          section="albums"
        />
      )}
      <div className={seeAllTracks}>
        <TrackList tracks={tracks} variant={album ? 'album' : 'playlist'} fallbackArtwork={album?.artworkUrl ?? null} source={source} />
      </div>
    </>
  );
}
