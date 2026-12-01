import assert from 'node:assert/strict';
import { readdirSync, readFileSync } from 'node:fs';
import { join } from 'node:path';
import { test } from 'node:test';
import { detectLang } from './i18n.ts';

test('any Arabic locale in the browser list selects Arabic', () => {
  assert.equal(detectLang(['en-US', 'ar-EG']), 'ar');
  assert.equal(detectLang(['ar']), 'ar');
  assert.equal(detectLang(['en-US', 'de']), 'en');
  assert.equal(detectLang([]), 'en');
});

// Every sentence the pages pass to t(), and every data-t element's text, has an Arabic entry.
test('every translatable sentence in the extension pages has an Arabic entry', () => {
  const root = new URL('..', import.meta.url).pathname;
  const dict = readFileSync(join(root, 'lib/i18n.ts'), 'utf8');
  const have = new Set([...dict.matchAll(/^\s+'((?:[^'\\]|\\.)*)':\s/gm)].map((m) => m[1]!.replace(/\\'/g, "'")));
  const files: string[] = [];
  for (const dir of ['entrypoints/popup', 'entrypoints/grant', 'entrypoints/discord', 'lib']) {
    for (const name of readdirSync(join(root, dir))) if (/\.(ts|html)$/.test(name) && !name.endsWith('.test.ts') && name !== 'i18n.ts') files.push(join(root, dir, name));
  }
  const missing: string[] = [];
  for (const file of files) {
    const text = readFileSync(file, 'utf8');
    for (const m of text.matchAll(/\bt\(\s*'((?:[^'\\]|\\.)*)'/g)) if (!have.has(m[1]!.replace(/\\'/g, "'"))) missing.push(m[1]!);
    for (const m of text.matchAll(/\bt\(\s*\n?\s*'((?:[^'\\]|\\.)*)'/g)) if (!have.has(m[1]!.replace(/\\'/g, "'"))) missing.push(m[1]!);
    for (const m of text.matchAll(/<(\w+)[^>]*\bdata-t(?:\s[^>]*)?>([^<]*)</g)) {
      const key = m[2]!.replace(/\s+/g, ' ').trim();
      if (key && !have.has(key)) missing.push(key);
    }
    for (const m of text.matchAll(/data-t-attr="[^:]+:([^"]+)"/g)) if (!have.has(m[1]!)) missing.push(m[1]!);
  }
  assert.deepEqual([...new Set(missing)], []);
});
