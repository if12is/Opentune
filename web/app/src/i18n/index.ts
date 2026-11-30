import { useEffect } from 'react';
import { create } from 'zustand';
import { ar } from './ar';
import { en } from './en';

export const LANGUAGES = ['ar', 'en'] as const;
export type Lang = (typeof LANGUAGES)[number];

/** The Arabic faces bundled in assets/fonts; the first is the default. */
export const ARABIC_FONTS = [
  { id: 'ibm-plex-sans-arabic', name: 'IBM Plex Sans Arabic', family: 'OT IBM Plex Sans Arabic' },
  { id: 'readex-pro', name: 'Readex Pro', family: 'OT Readex Pro' },
  { id: 'tajawal', name: 'Tajawal', family: 'OT Tajawal' },
  { id: 'noto-kufi-arabic', name: 'Noto Kufi Arabic', family: 'OT Noto Kufi Arabic' },
] as const;
export type ArabicFontId = (typeof ARABIC_FONTS)[number]['id'];

const KEY = 'opentune:language';
const FONT_KEY = 'opentune:arabic-font';

function browserLang(): Lang {
  try {
    const list = navigator.languages?.length ? navigator.languages : [navigator.language];
    return list.some((l) => /^ar\b/i.test(l ?? '')) ? 'ar' : 'en';
  } catch {
    return 'en';
  }
}

function readLang(): Lang {
  try {
    const saved = localStorage.getItem(KEY);
    if (saved === 'ar' || saved === 'en') return saved;
  } catch { /* Blocked storage: fall back to the browser's language. */ }
  return browserLang();
}

function readFont(): ArabicFontId {
  try {
    const saved = localStorage.getItem(FONT_KEY);
    if (ARABIC_FONTS.some((f) => f.id === saved)) return saved as ArabicFontId;
  } catch { /* Default face. */ }
  return ARABIC_FONTS[0].id;
}

interface I18nState {
  lang: Lang;
  arabicFont: ArabicFontId;
  setLang: (lang: Lang) => void;
  setArabicFont: (font: ArabicFontId) => void;
}

export const useI18n = create<I18nState>()((set) => ({
  lang: readLang(),
  arabicFont: readFont(),
  setLang(lang) {
    try { localStorage.setItem(KEY, lang); } catch { /* Applies for this session. */ }
    set({ lang });
  },
  setArabicFont(font) {
    try { localStorage.setItem(FONT_KEY, font); } catch { /* Applies for this session. */ }
    set({ arabicFont: font });
  },
}));

export const dir = (lang: Lang) => (lang === 'ar' ? 'rtl' : 'ltr');
export const currentLang = () => useI18n.getState().lang;

/** The locale for Intl: Latin digits in Arabic too, so times, counts and versions read the same everywhere. */
export const localeOf = (lang: Lang = currentLang()) => (lang === 'ar' ? 'ar-u-nu-latn' : 'en');

export type Vars = Record<string, string | number>;

function fill(text: string, vars?: Vars): string {
  if (!vars) return text;
  return text.replace(/\{(\w+)\}/g, (whole, name: string) => {
    const value = vars[name];
    return value === undefined ? whole : typeof value === 'number' ? formatNumber(value) : value;
  });
}

function lookup(lang: Lang, key: string): string {
  return (lang === 'ar' ? ar[key] : en[key]) ?? key;
}

/** Translates `key` (the English text) with `{name}` placeholders filled from `vars`. */
export function translate(lang: Lang, key: string, vars?: Vars): string {
  return fill(lookup(lang, key), vars);
}

/** Plural form: looks up `key|zero|one|two|few|many|other` by Intl's rule for the language, then `key|other`. */
export function translatePlural(lang: Lang, key: string, count: number, vars?: Vars): string {
  const category = new Intl.PluralRules(lang).select(count);
  const dict = lang === 'ar' ? ar : en;
  const text = dict[`${key}|${category}`] ?? dict[`${key}|other`] ?? key;
  return fill(text, { n: count, ...vars });
}

export const t = (key: string, vars?: Vars) => translate(currentLang(), key, vars);
export const tp = (key: string, count: number, vars?: Vars) => translatePlural(currentLang(), key, count, vars);

export function formatNumber(n: number, options?: Intl.NumberFormatOptions): string {
  return new Intl.NumberFormat(localeOf(), options).format(n);
}
export function formatCompact(n: number): string {
  return formatNumber(n, { notation: 'compact', maximumFractionDigits: 1 });
}
export function formatDate(value: Date | number, options: Intl.DateTimeFormatOptions = { dateStyle: 'medium' }): string {
  return new Intl.DateTimeFormat(localeOf(), options).format(value);
}
export function formatList(items: string[]): string {
  return new Intl.ListFormat(localeOf(), { style: 'long', type: 'conjunction' }).format(items);
}

/** Components call this to re-render when the language changes; the returned functions use that language. */
export function useT() {
  const lang = useI18n((s) => s.lang);
  return {
    lang,
    t: (key: string, vars?: Vars) => translate(lang, key, vars),
    tp: (key: string, count: number, vars?: Vars) => translatePlural(lang, key, count, vars),
  };
}

/** Reflects the language and Arabic face onto <html>, without a reload. */
export function applyLanguage(lang: Lang, font: ArabicFontId, root: HTMLElement = document.documentElement) {
  root.lang = lang;
  root.dir = dir(lang);
  root.dataset.arabicFont = font;
  const face = ARABIC_FONTS.find((f) => f.id === font)!;
  root.style.setProperty('--ot-font-ar', `'${face.family}'`);
  try { document.title = translate(lang, 'OpenTune Arabic · Web player'); } catch { /* No document. */ }
}

export function useApplyLanguage() {
  const lang = useI18n((s) => s.lang);
  const font = useI18n((s) => s.arabicFont);
  useEffect(() => applyLanguage(lang, font), [lang, font]);
}

/** Runs before first render so the page never paints in the wrong direction. */
export function installLanguage() {
  const { lang, arabicFont } = useI18n.getState();
  applyLanguage(lang, arabicFont);
  useI18n.subscribe((s) => applyLanguage(s.lang, s.arabicFont));
}
