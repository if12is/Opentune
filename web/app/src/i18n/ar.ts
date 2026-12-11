import { arPlurals } from './ar/plurals';
import { arPages } from './ar/pages';
import { arShell } from './ar/shell';
import { arParts } from './ar/parts';
import { arUpstream } from './ar/upstream';

/** Arabic (Modern Standard). Keys are the English source strings, exactly as written in `t('...')`. */
export const ar: Record<string, string> = { ...arUpstream, ...arShell, ...arParts, ...arPages, ...arPlurals };
