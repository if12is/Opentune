import { useEffect } from 'react';
import { t } from '@/i18n';
import { usePlayer } from '@/state/player';

/**
 * The tab says what's playing ("▶ Song · Artist"), so a listener with many tabs
 * open can find the music one; paused, the song without the mark; nothing
 * loaded, the page's own title.
 */
export function useNowPlayingTitle() {
  const title = usePlayer((s) => s.nowPlaying?.title ?? '');
  const artist = usePlayer((s) => s.nowPlaying?.artist ?? '');
  const playing = usePlayer((s) => s.status === 'playing' || s.status === 'buffering');
  useEffect(() => {
    // The page's own title in the language in use now, so a language change while playing isn't undone here.
    return () => {
      document.title = t('OpenTune Arabic · Web player');
    };
  }, []);
  useEffect(() => {
    if (!title) return;
    document.title = `${playing ? '▶ ' : ''}${[title, artist].filter(Boolean).join(' · ')}`;
    return () => {
      document.title = t('OpenTune Arabic · Web player');
    };
  }, [title, artist, playing]);
}
