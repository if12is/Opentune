// TEMPORARY visual QA harness: seeds the query cache and the player, then renders the real app. Not shipped.
import { QueryClientProvider } from '@tanstack/react-query';
import { createRoot } from 'react-dom/client';
import { createHashRouter, RouterProvider } from 'react-router';
import { installLanguage, useI18n } from '@/i18n';
import { queryClient } from '@/lib/queryClient';
import { routes } from '@/routes';
import { usePlayer } from '@/state/player';
import '@/styles/global.css';

installLanguage();
const art = (c: string) => `data:image/svg+xml;utf8,${encodeURIComponent(`<svg xmlns="http://www.w3.org/2000/svg" width="300" height="300"><defs><linearGradient id="g" x1="0" y1="0" x2="1" y2="1"><stop offset="0" stop-color="${c}"/><stop offset="1" stop-color="#222"/></linearGradient></defs><rect width="300" height="300" fill="url(#g)"/></svg>`)}`;
const colors = ['#e53935', '#3949ab', '#00897b', '#fdd835', '#8e24aa', '#039be5'];
const names = [['Fly Me To The Moon', 'Frank Sinatra'], ['حبيبي يا نور العين', 'عمرو دياب'], ['Here Comes The Sun', 'The Beatles'], ['فيروز', 'سهرنا يا ليل'], ['Blinding Lights', 'The Weeknd'], ['Hotel California', 'Eagles'], ['أنت عمري', 'أم كلثوم'], ['Believer', 'Imagine Dragons']];
const item = (i: number, kind: 'song' | 'album' | 'artist' | 'playlist' | 'video' = 'song') => ({ kind, id: kind === 'song' ? `vid${i}` : kind === 'artist' ? `UC${i}` : kind === 'album' ? `MPREb_${i}` : `VLPL${i}`, title: names[i % 8]![0], subtitle: kind === 'artist' ? '12M subscribers' : names[i % 8]![1], artists: [{ name: names[i % 8]![1], id: `UC${i}` }], album: { name: 'Album ' + i, id: `MPREb_${i}` }, thumbnail: art(colors[i % 6]!), wide: kind === 'video', durationSec: 180 + i * 7, explicit: i % 3 === 0 });
const track = (i: number) => ({ videoId: `vid${i}`, title: names[i % 8]![0], artists: [{ name: names[i % 8]![1], id: `UC${i}` }], album: { name: 'Album ' + i, id: `MPREb_${i}` }, durationSec: 180 + i * 7, explicit: i % 3 === 0, thumbnail: art(colors[i % 6]!), index: i + 1, plays: '19M plays' });
const items = (n: number, kind: Parameters<typeof item>[1] = 'song') => Array.from({ length: n }, (_, i) => item(i, kind));
const shelf = (title: string, layout: 'tracks' | 'square' | 'video' | 'circle', kind: Parameters<typeof item>[1]) => ({ title, strapline: null, layout, items: items(14, kind), seeAll: { browseId: 'FEx', params: null } });
const header = { subtitle: 'Album • 1997', meta: '8 songs • 32 minutes', description: 'وصف الألبوم باللغة العربية، يمتد على عدة أسطر ليُظهر محاذاة النص. This is a mixed English description too.', thumbnail: art('#e53935'), explicit: false, library: { playlistId: 'PLx', saved: false } };

(window as unknown as { qc: unknown }).qc = queryClient;
const seed = () => {
queryClient.setQueryData(['music', 'home'], { pages: [{ data: [shelf('Quick picks', 'tracks', 'song'), shelf('Albums for you', 'square', 'album'), shelf('Artists', 'circle', 'artist'), shelf('Videos', 'video', 'video')], next: null }], pageParams: [null] });
queryClient.setQueryData(['music', 'explore'], [shelf('New albums', 'square', 'album')]);
queryClient.setQueryData(['music', 'album', 'MPREb_x'], { ...header, id: 'MPREb_x', title: 'ألبوم تجريبي Test Album', artists: [{ name: 'عمرو دياب', id: 'UC1' }], tracks: Array.from({ length: 8 }, (_, i) => track(i)), playlistId: 'OLAK5uy', more: [shelf('More by this artist', 'square', 'album')] });
queryClient.setQueryData(['music', 'playlist', 'VLPL1'], { pages: [{ header: { ...header, id: 'VLPL1', title: 'قائمة تشغيلي', subtitle: 'Playlist • 2020', artists: [{ name: 'if12is', id: null }], tracks: [] }, tracks: Array.from({ length: 8 }, (_, i) => track(i)), next: null }], pageParams: [null] });
queryClient.setQueryData(['music', 'artist', 'UC123'], { id: 'UC123', name: 'عمرو دياب Amr Diab', description: 'نبذة عن الفنان. Biography in mixed text.', heroImage: art('#3949ab'), audience: '12M', subscription: { channelId: 'UC123', subscribed: false }, topSongs: Array.from({ length: 8 }, (_, i) => track(i)), topSongsSeeAll: null, shelves: [shelf('Albums', 'square', 'album')] });
queryClient.setQueryData(['music', 'search', 'test'], { top: items(3, 'song'), songs: items(8), artists: items(8, 'artist'), albums: items(8, 'album'), playlists: items(8, 'playlist'), videos: items(6, 'video') });
queryClient.setQueryData(['music', 'categories'], [{ title: 'Moods & genres', categories: ['Chill', 'Workout', 'Focus', 'Party', 'Romance', 'Sleep'].map((c, i) => ({ title: c, color: colors[i], link: { browseId: 'FEx', params: null } })) }]);

};
seed();
setInterval(seed, 400);

const queue = Array.from({ length: 6 }, (_, i) => ({ entryId: 'e' + i, track: track(i), tier: 'user' as const, source: { title: 'قائمة تشغيلي', type: 'other' as const } }));
usePlayer.setState({ queue: queue as never, index: 0, nowPlaying: { videoId: 'vid0', title: 'حبيبي يا نور العين Habibi', artist: 'عمرو دياب', artworkUrl: art('#e53935'), durationSec: 240, streamInfo: null }, status: 'paused', error: null } as never);

const router = createHashRouter(routes);
function App() { const lang = useI18n((s) => s.lang); return <QueryClientProvider client={queryClient}><RouterProvider key={lang} router={router} /></QueryClientProvider>; }
createRoot(document.getElementById('root')!).render(<App />);
