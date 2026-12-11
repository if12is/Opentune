import { readdirSync, readFileSync, statSync } from 'node:fs';
import { join } from 'node:path';
import { describe, expect, it } from 'vitest';
import { ar } from './ar';
import { en } from './en';
import { applyLanguage, translate, translatePlural } from './index';

const SRC = join(__dirname, '..');
const files: string[] = [];
(function walk(dir: string) {
  for (const name of readdirSync(dir)) {
    const path = join(dir, name);
    if (statSync(path).isDirectory()) walk(path);
    else if (/\.tsx?$/.test(name) && !/\.test\./.test(name) && !path.includes(`${SRC}/i18n/`)) files.push(path);
  }
})(SRC);

/** Every `t('…')` and `tp('…', n)` key written as a literal in the source. */
const used = new Map<string, 't' | 'tp'>();
for (const file of files) {
  const text = readFileSync(file, 'utf8');
  for (const m of text.matchAll(/(?<![\w.$])(tp?)\(\s*'((?:[^'\\\n]|\\.)*)'/g)) used.set(m[2]!.replace(/\\'/g, "'").replace(/\\\\/g, '\\'), m[1] as 't' | 'tp');
}

/** Keys that reach t() through a variable (a list of labels, a table), so the scan above can't see them. */
const DYNAMIC = [
  // Navigation and library sections
  'Search', 'Home', 'New', 'Replay', 'Explore', 'Library', 'Settings', 'Recently Played', 'Artists', 'Albums', 'Songs', 'Made for You', 'All Playlists',
  // Settings sections, accents, player styles
  'Audio', 'Playback', 'Lyrics', 'Appearance', 'Accounts', 'Your Devices', 'Listen Together', 'About',
  'Red', 'Amber', 'Yellow', 'Green', 'Teal', 'Sky', 'Indigo', 'Purple', 'Pink', 'Brown',
  'Classic', 'Vinyl', 'Lyrics first', 'Minimal', 'Cassette', 'Halo', 'Polaroid',
  // Keyboard shortcuts
  'Play or pause', 'Next song', 'Previous song', 'Skip forward 10 seconds', 'Skip back 10 seconds', 'Volume up', 'Volume down', 'Mute', 'Shuffle', 'Repeat', 'Search',
  'Fold the sidebar', 'Close the player or panel', 'This list',
  // Listen Together phases
  'Connecting to the relays…', 'Looking for the host…', 'Waiting for the host to let you in…', 'Listening together', 'Lost touch with the host. Trying again…', 'The room has ended',
  // Extension page
  'Playback ready · not signed in', 'Not connected', 'Off', 'Download for Chrome', 'Download for Firefox',
  // Kinds
  'Song', 'Video', 'Album', 'Playlist', 'Spotify Playlist', 'Artist', 'Episode', 'Podcast',
  // Discord presence
  'Listening to', 'Playing', 'Watching', 'Competing in', 'Online', 'Idle', 'Do Not Disturb', 'Invisible',
  // Settings another device offers (connect/sharedSettings.ts)
  'theme', 'pure black', 'accent color', 'colors from artwork', 'player background', 'player style', 'animations', 'AutoPlay', 'crossfade', 'loudness normalization', 'lyrics',
  // Connect notices
  "Your settings already match {0}’s",
  "{0} isn't answering", "Can't play this on {0}", 'Click in {0} first, then try again',
];

describe('translations', () => {
  it('translates the keys that are looked up through variables', () => {
    expect(DYNAMIC.filter((key) => !(key in ar))).toEqual([]);
  });

  it('has an Arabic text for every key the source uses', () => {
    const missing = [...used].filter(([key, kind]) => (kind === 'tp' ? !ar[`${key}|other`] : !(key in ar))).map(([key]) => key);
    expect(missing).toEqual([]);
  });

  it('gives every plural all six Arabic forms and the two English ones', () => {
    for (const [key] of [...used].filter(([, kind]) => kind === 'tp')) {
      for (const category of ['zero', 'one', 'two', 'few', 'many', 'other']) expect(ar[`${key}|${category}`], `${key}|${category}`).toBeTruthy();
      expect(en[`${key}|one`], `${key}|one`).toBeTruthy();
      expect(en[`${key}|other`], `${key}|other`).toBeTruthy();
    }
  });

  it('keeps the placeholders of each key in its Arabic text', () => {
    const names = (text: string) => [...text.matchAll(/\{(\w+)\}/g)].map((m) => m[1]!).sort();
    for (const [key, text] of Object.entries(ar)) {
      if (key.includes('|')) continue;
      expect(names(text), key).toEqual(names(key));
    }
  });

  it('fills placeholders and picks the plural form of the language', () => {
    expect(translate('en', 'Version {version} is available', { version: '1.2' })).toBe('Version 1.2 is available');
    expect(translate('ar', 'Version {version} is available', { version: '1.2' })).toBe('الإصدار 1.2 متاح');
    expect(translate('en', 'Not in any dictionary')).toBe('Not in any dictionary');
    expect(translatePlural('en', '{n} songs', 1)).toBe('1 song');
    expect(translatePlural('en', '{n} songs', 3)).toBe('3 songs');
    expect(translatePlural('ar', '{n} songs', 1)).toBe('أغنية واحدة');
    expect(translatePlural('ar', '{n} songs', 2)).toBe('أغنيتان');
    expect(translatePlural('ar', '{n} songs', 5)).toBe('5 أغانٍ');
    expect(translatePlural('ar', '{n} songs', 11)).toBe('11 أغنية');
  });

  it('sets the language, direction and Arabic face on the page without a reload', () => {
    const vars = new Map<string, string>();
    const root = { lang: '', dir: '', dataset: {} as Record<string, string>, style: { setProperty: (k: string, v: string) => vars.set(k, v) } } as unknown as HTMLElement;
    applyLanguage('ar', 'tajawal', root);
    expect([root.lang, root.dir, root.dataset.arabicFont]).toEqual(['ar', 'rtl', 'tajawal']);
    expect(vars.get('--ot-font-ar')).toContain('Tajawal');
    applyLanguage('en', 'tajawal', root);
    expect([root.lang, root.dir]).toEqual(['en', 'ltr']);
  });
});
