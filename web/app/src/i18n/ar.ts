import { arPlurals } from './ar/plurals';
import { arPages } from './ar/pages';
import { arShell } from './ar/shell';
import { arParts } from './ar/parts';

/** Arabic (Modern Standard). Keys are the English source strings, exactly as written in `t('...')`. */
export const ar: Record<string, string> = { ...arShell, ...arParts, ...arPages, ...arPlurals };
