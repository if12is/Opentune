import type { DesktopUpdateState } from '@opentune/shared/bridge';
import { useMutation, useQuery } from '@tanstack/react-query';
import { useEffect, useRef } from 'react';
import { toast } from '@/components/toastStore';
import { getBridge } from '@/extension/bridge';
import { useExtension } from '@/extension/useExtension';
import { queryClient } from '@/lib/queryClient';
import { t } from '@/i18n';

/**
 * The desktop app's own updates (web/desktop/src/main/updates.ts finds, checks and installs
 * them; docs/desktop-updates.md): their state for Settings, and a one-time note when a new
 * version turns up.
 */

const updateQueryKey = ['desktop', 'update'] as const;

function useUpdateBridge() {
  const extension = useExtension();
  return extension.state === 'present' && extension.extension.info.capabilities.includes('desktop.update') ? extension.extension.bridge : null;
}

export function useDesktopUpdate(): DesktopUpdateState | null {
  const bridge = useUpdateBridge();
  const query = useQuery({
    queryKey: updateQueryKey,
    queryFn: () => bridge!.call('desktop.update', {}),
    enabled: !!bridge,
    staleTime: 60_000,
  });
  useEffect(() => {
    if (!bridge) return;
    return bridge.subscribe((event) => {
      if (event.event === 'desktop.update') queryClient.setQueryData(updateQueryKey, event.data);
    });
  }, [bridge]);
  return query.data ?? null;
}

type UpdateCall = { method: 'desktop.checkUpdate' } | { method: 'desktop.installUpdate' } | { method: 'desktop.setAutoUpdate'; enabled: boolean };

export function useDesktopUpdateAction() {
  return useMutation({
    mutationFn: async (call: UpdateCall): Promise<DesktopUpdateState> => {
      const bridge = getBridge();
      if (!bridge) throw new Error(t('The desktop app is not answering'));
      return call.method === 'desktop.setAutoUpdate' ? bridge.call(call.method, { enabled: call.enabled }) : bridge.call(call.method, {});
    },
    onSuccess: (state) => queryClient.setQueryData(updateQueryKey, state),
  });
}

export function megabytes(bytes: number): string {
  return `${(bytes / (1024 * 1024)).toFixed(bytes < 10 * 1024 * 1024 ? 1 : 0)} MB`;
}

/** One line for Settings. */
export function updateText(state: DesktopUpdateState | null): string {
  if (!state) return t('Checking…');
  switch (state.step) {
    case 'checking':
      return t('Checking…');
    case 'current':
      return t('Up to date');
    case 'available':
      return t('Version {version} is out', { version: state.latest ?? '' });
    case 'downloading':
      return state.size ? t('Downloading {received} of {size}', { received: megabytes(state.received ?? 0), size: megabytes(state.size) }) : t('Downloading…');
    case 'opened':
      return t('Installing {version}', { version: state.latest ?? '' });
    case 'failed':
      return t('Couldn’t check');
    default:
      return state.auto ? t('Checks by itself') : t('Not checked yet');
  }
}

/** Mounted once in the shell: says so, once per version, when a new one turns up. */
export function useUpdateAnnouncer(): void {
  const state = useDesktopUpdate();
  const told = useRef<string | null>(null);
  const latest = state?.step === 'available' ? (state.latest ?? null) : null;
  useEffect(() => {
    if (!latest || told.current === latest) return;
    told.current = latest;
    toast(t('OpenTune Arabic {version} is out. Update it from Settings, About.', { version: latest }));
  }, [latest]);
}
