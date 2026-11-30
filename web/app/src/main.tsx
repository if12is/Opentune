import { QueryClientProvider } from '@tanstack/react-query';
import { StrictMode } from 'react';
import { createRoot } from 'react-dom/client';
import { createHashRouter, RouterProvider } from 'react-router';
import { installKeyboardFocus } from '@/lib/keyboardFocus';
import { queryClient } from '@/lib/queryClient';
import { installStaleBuildRecovery } from '@/lib/staleBuild';
import { routes } from '@/routes';
import { playOpening } from '@/shell/opening';
import { installLanguage, useI18n } from '@/i18n';
import { useAppearance } from '@/state/appearance';
import '@/styles/global.css';

installLanguage();
installStaleBuildRecovery();
installKeyboardFocus();
const router = createHashRouter(routes);


/** Text comes from plain t() calls, so a language change re-renders the whole tree in place (no reload). */
function App() {
  const lang = useI18n((s) => s.lang);
  return (
    <QueryClientProvider client={queryClient}>
      <RouterProvider key={lang} router={router} />
    </QueryClientProvider>
  );
}

createRoot(document.getElementById('root')!).render(
  <StrictMode>
    <App />
  </StrictMode>,
);

// The opening's dive into the mark, once the player is up (index.html shows the mark meanwhile):
// left out with motion off in Settings or reduced by the system.
playOpening(useAppearance.getState().motion && !window.matchMedia('(prefers-reduced-motion: reduce)').matches);
