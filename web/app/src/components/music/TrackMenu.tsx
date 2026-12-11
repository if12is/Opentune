import {
  ArrowUpRight,
  ChevronLeft,
  ChevronRight,
  Disc3,
  Link2,
  ListEnd,
  ListPlus,
  ListStart,
  LogIn,
  MoreHorizontal,
  Plus,
  Radio,
  RotateCw,
  Star,
  User,
} from 'lucide-react';
import { isDesktop } from '@/desktop/desktop';
import { openPhoneSignIn } from '@/desktop/PhoneSignIn';
import { useCallback, useState, type MouseEvent } from 'react';
import { useNavigate } from 'react-router';
import { Menu, MenuHeader, MenuItem, MenuSeparator, type MenuPoint } from '@/components/Menu';
import { toast } from '@/components/Toast';
import { useAddToPlaylist, useCreatePlaylistWith, useLikeStatus, usePlaylistOptions, useSetLiked } from '@/data/music/queries';
import type { MusicItem, Track } from '@/data/music/types';
import { useYtAuth, type YtAuthStatus } from '@/extension/useYtAuth';
import { usePlayer } from '@/state/player';
import { albumHref, artistHref } from './links';
import { toTrack } from './play';
import { t } from '@/i18n';
import { isTelegramSong } from '@/desktop/telegramMedia';

const SIGN_IN_URL = 'https://accounts.google.com/ServiceLogin?service=youtube&continue=https://music.youtube.com/';

/** Why the account's actions can't run right now, or null when they can. */
function accountBlocker(auth: YtAuthStatus, what: 'playlist' | 'like'): string | null {
  if (auth.state === 'ready' && auth.auth.signedIn) return null;
  if (auth.state === 'checking') return t('Connecting to your account…');
  if (auth.state === 'unavailable') return t('Needs the OpenTune Arabic extension');
  if (auth.state === 'error' || (auth.auth.browserSignedIn && auth.auth.connected)) return t('Your account didn’t load. Retry from the sidebar.');
  return what === 'like' ? t('Sign in to like songs') : t('Sign in to add to your YouTube Music playlists');
}

/** A name for a new playlist, typed in the menu itself. */
function NewPlaylist({ videoId, onDone }: { videoId: string; onDone: () => void }) {
  const [naming, setNaming] = useState(false);
  const [title, setTitle] = useState('');
  const create = useCreatePlaylistWith();
  if (!naming) {
    return (
      <MenuItem icon={<Plus size={15} />} onSelect={() => setNaming(true)}>
        {t('New Playlist…')}
      </MenuItem>
    );
  }
  return (
    <form
      className="flex items-center gap-1.5 px-1 py-1"
      onSubmit={(event) => {
        event.preventDefault();
        const name = title.trim();
        if (!name) return;
        create.mutate(
          { title: name, videoId },
          {
            onSuccess: () => toast(t('Added to {name}', { name })),
            onError: () => toast(t('Couldn’t make the playlist')),
          },
        );
        onDone();
      }}
    >
      <input
        className="min-w-0 flex-1 rounded-[5px] bg-quinary px-2 py-1 type-body text-primary outline-none placeholder:text-tertiary focus-visible:ring-1 focus-visible:ring-key"
        placeholder={t('Playlist name')}
        aria-label={t('New playlist name')}
        maxLength={150}
        value={title}
        onChange={(event) => setTitle(event.target.value)}
        autoFocus
      />
      <button type="submit" className="rounded-[5px] px-2 py-1 type-body-emphasized text-key disabled:text-tertiary" disabled={!title.trim()}>
        {t('Create')}
      </button>
    </form>
  );
}

function PlaylistChoices({ videoId, onDone, onBack }: { videoId: string; onDone: () => void; onBack: () => void }) {
  const auth = useYtAuth();
  const blocked = accountBlocker(auth, 'playlist');
  const options = usePlaylistOptions(videoId, !blocked);
  const add = useAddToPlaylist();
  return (
    <>
      <MenuItem icon={<ChevronLeft size={14} className="rtl:-scale-x-100" />} onSelect={onBack}>
        {t('Back')}
      </MenuItem>
      <MenuSeparator />
      <MenuHeader>{t('Add to Playlist')}</MenuHeader>
      {blocked ? (
        <>
          <MenuItem disabled onSelect={() => {}}>
            {blocked}
          </MenuItem>
          {auth.state === 'ready' && !auth.auth.browserSignedIn && (
            <MenuItem
              icon={<LogIn size={15} />}
              trailing={<ArrowUpRight size={13} className="rtl:-scale-x-100" />}
              onSelect={() => {
                onDone();
                if (isDesktop) openPhoneSignIn();
                else window.open(SIGN_IN_URL, '_blank', 'noreferrer');
              }}
            >
              {t('Sign In')}
            </MenuItem>
          )}
        </>
      ) : (
        <>
          <NewPlaylist videoId={videoId} onDone={onDone} />
          <MenuSeparator />
          {!options.data && options.isFetching && (
            <MenuItem disabled onSelect={() => {}}>
              {t('Loading your playlists…')}
            </MenuItem>
          )}
          {!options.data && options.isError && (
            <>
              <MenuItem disabled onSelect={() => {}} detail={options.error instanceof Error ? options.error.message : undefined}>
                {t('Couldn’t load your playlists')}
              </MenuItem>
              <MenuItem icon={<RotateCw size={14} />} onSelect={() => void options.refetch()}>
                {t('Try Again')}
              </MenuItem>
            </>
          )}
          {options.data?.length === 0 && (
            <MenuItem disabled onSelect={() => {}}>
              {t('No playlists yet')}
            </MenuItem>
          )}
          {options.data?.map((option) => (
            <MenuItem
              key={option.playlistId}
              onSelect={() => {
                add.mutate(
                  { playlistId: option.playlistId, videoId },
                  { onError: () => toast(t('Couldn’t add to {name}', { name: option.title })) },
                );
                toast(t('Added to {name}', { name: option.title }));
                onDone();
              }}
            >
              {option.title}
            </MenuItem>
          ))}
        </>
      )}
    </>
  );
}

/**
 * Favorite and Add to Playlist: the account's actions. Liking needs only the
 * song's id, so Favorite never waits on the like status; it is unavailable
 * only when there is no account to like with, and then says why.
 */
function AccountItems({ track, onClose, onPlaylists }: { track: Track; onClose: () => void; onPlaylists: () => void }) {
  const auth = useYtAuth();
  const blocked = accountBlocker(auth, 'like');
  const status = useLikeStatus(track.videoId);
  const setLiked = useSetLiked();
  const liked = status.data === 'LIKE';
  return (
    <>
      <MenuSeparator />
      <MenuItem
        icon={<Star size={15} fill={liked ? 'currentColor' : 'none'} />}
        disabled={blocked !== null}
        detail={blocked ?? undefined}
        onSelect={() => {
          setLiked.mutate({ videoId: track.videoId, liked: !liked });
          toast(liked ? t('Removed from Favorites') : t('Added to Favorites'));
          onClose();
        }}
      >
        {liked ? t('Unfavorite') : t('Favorite')}
      </MenuItem>
      <MenuItem icon={<ListPlus size={15} />} trailing={<ChevronRight size={14} className="rtl:-scale-x-100" />} onSelect={onPlaylists}>
        {t('Add to Playlist')}
      </MenuItem>
    </>
  );
}

/** The song's link on YouTube Music, for sharing. */
const songLink = (videoId: string) => `https://music.youtube.com/watch?v=${encodeURIComponent(videoId)}`;

async function copyLink(track: Track) {
  try {
    await navigator.clipboard.writeText(songLink(track.videoId));
    toast(t('Link copied'));
  } catch {
    toast(t('Couldn’t copy the link'));
  }
}

function TrackMenuItems({ track, onClose }: { track: Track; onClose: () => void }) {
  const [view, setView] = useState<'main' | 'playlists'>('main');
  const navigate = useNavigate();
  if (view === 'playlists') {
    return <PlaylistChoices videoId={track.videoId} onDone={onClose} onBack={() => setView('main')} />;
  }
  const player = usePlayer.getState();
  // A song from the listener's Telegram chats (desktop) is theirs alone: no radio, link or YouTube playlist.
  const local = isTelegramSong(track.videoId);
  const artist = track.artists.find((a) => a.id) ?? null;
  const album = track.album?.id ? track.album : null;
  const go = (href: string | null) => {
    onClose();
    if (href) navigate(href);
  };
  return (
    <>
      <MenuItem
        icon={<ListStart size={15} />}
        onSelect={() => {
          onClose();
          player.playNext([track]);
          toast(t('Playing next: {title}', { title: track.title }));
        }}
      >
        {t('Play Next')}
      </MenuItem>
      <MenuItem
        icon={<ListEnd size={15} />}
        onSelect={() => {
          onClose();
          player.addToQueue([track]);
          toast(t('Added to queue: {title}', { title: track.title }));
        }}
      >
        {t('Add to Queue')}
      </MenuItem>
      {!local && <MenuItem
        icon={<Radio size={15} />}
        onSelect={() => {
          onClose();
          // The song, then AutoPlay keeps similar songs coming after it.
          if (!player.autoplay) player.setAutoplay(true);
          player.playTrack(track, { title: t('{title} Radio', { title: track.title }), type: 'other' });
        }}
      >
        {t('Start Radio')}
      </MenuItem>}
      {(artist || album) && <MenuSeparator />}
      {artist && (
        <MenuItem icon={<User size={15} />} onSelect={() => go(artistHref(artist.id))}>
          {t('Go to Artist')}
        </MenuItem>
      )}
      {album && (
        <MenuItem icon={<Disc3 size={15} />} onSelect={() => go(albumHref(album.id))}>
          {t('Go to Album')}
        </MenuItem>
      )}
      {!local && (
        <>
          <MenuSeparator />
          <MenuItem
            icon={<Link2 size={15} />}
            onSelect={() => {
              onClose();
              void copyLink(track);
            }}
          >
            {t('Copy Link')}
          </MenuItem>
          <AccountItems track={track} onClose={onClose} onPlaylists={() => setView('playlists')} />
        </>
      )}
    </>
  );
}

/**
 * A song's menu opened by a right-click: returns the handler to put on the row or card, and
 * the menu to render beside it.
 */
export function useTrackContextMenu(item: Track | MusicItem | null) {
  const [point, setPoint] = useState<MenuPoint | null>(null);
  const close = useCallback(() => setPoint(null), []);
  const onContextMenu = useCallback(
    (event: MouseEvent) => {
      if (!item) return;
      event.preventDefault();
      event.stopPropagation();
      setPoint({ x: event.clientX, y: event.clientY });
    },
    [item],
  );
  const track = item ? toTrack(item) : null;
  const menu =
    point && track ? (
      <Menu anchor={point} onClose={close} label={track.title}>
        <TrackMenuItems track={track} onClose={close} />
      </Menu>
    ) : null;
  return { onContextMenu, menu };
}

/**
 * The ⋯ button for a song (report §14), in rows, on cards and for what's playing: Play Next,
 * Add to Queue and Start Radio, Go to Artist and Album, Copy Link; Favorite and Add to Playlist (saying why when there is no account to use).
 */
export function TrackMenu({ track: item, className }: { track: Track | MusicItem; className?: string }) {
  const [anchor, setAnchor] = useState<HTMLElement | null>(null);
  const close = useCallback(() => setAnchor(null), []);
  const track = toTrack(item);
  return (
    <>
      <button
        className={className}
        aria-label={t('More options for {title}', { title: track.title })}
        aria-haspopup="menu"
        aria-expanded={anchor !== null}
        data-open={anchor !== null || undefined}
        onClick={(event) => {
          event.preventDefault();
          event.stopPropagation();
          setAnchor(anchor ? null : event.currentTarget);
        }}
        onDoubleClick={(event) => event.stopPropagation()}
      >
        <MoreHorizontal size={18} strokeWidth={2} />
      </button>
      {anchor && (
        <Menu anchor={anchor} onClose={close} label={track.title}>
          <TrackMenuItems track={track} onClose={close} />
        </Menu>
      )}
    </>
  );
}
