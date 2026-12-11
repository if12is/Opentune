/**
 * English is the source language: `t('Some text')` returns its own key when there is no entry here, so this file holds
 * only what a key can't say by itself, the plural forms (`tp('key', n)` looks up `key|one`, `key|other`, ...).
 */
import { enUpstream } from './en.upstream';

export const en: Record<string, string> = {
  ...enUpstream,
  "{n} seconds|one": "{n} second",
  "{n} seconds|other": "{n} seconds",
  "Pausing in {n} minutes|one": "Pausing in {n} minute",
  "Pausing in {n} minutes|other": "Pausing in {n} minutes",
  "{n} minutes|one": "{n} minute",
  "{n} minutes|other": "{n} minutes",
  "{n} min left|one": "{n} min left",
  "{n} min left|other": "{n} min left",
  "{hosts} and {n} more need the extension’s permission.|one": "{hosts} and {n} more need the extension’s permission.",
  "{hosts} and {n} more need the extension’s permission.|other": "{hosts} and {n} more need the extension’s permission.",
  "{n} lossless sources need the extension to reach their hosts.|one": "One lossless source needs the extension to reach its host.",
  "{n} lossless sources need the extension to reach their hosts.|other": "{n} lossless sources need the extension to reach their hosts.",
  "{n} add-ons|one": "{n} add-on",
  "{n} add-ons|other": "{n} add-ons",
  "{n} relays connected|one": "{n} relay connected",
  "{n} relays connected|other": "{n} relays connected",
  "{n} sources need your OK|one": "One source needs your OK",
  "{n} sources need your OK|other": "{n} sources need your OK",
  "{n} songs|one": "{n} song",
  "{n} songs|other": "{n} songs",
  "Make a private playlist of {n} songs?|one": "Make a private playlist of {n} song?",
  "Make a private playlist of {n} songs?|other": "Make a private playlist of {n} songs?",
};
