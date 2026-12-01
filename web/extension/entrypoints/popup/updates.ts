import { t } from '../../lib/i18n';

/** Browser-managed installs can update in place. Unpacked builds still require browser approval. */
export function mountUpdates(parent: HTMLElement): void {
  const check = document.createElement('button');
  check.type = 'button';
  check.className = 'link';
  check.textContent = t('Check for updates');
  const status = document.createElement('p');
  status.className = 'update-status';
  status.setAttribute('role', 'status');
  const download = document.createElement('a');
  download.className = 'link';
  download.hidden = true;
  download.target = '_blank';
  download.rel = 'noreferrer';
  const manage = document.createElement('button');
  manage.type = 'button';
  manage.className = 'link';
  manage.textContent = t('Open extension manager');
  manage.hidden = true;
  const firefox = import.meta.env.FIREFOX;
  manage.onclick = () => { void browser.tabs.create({ url: firefox ? 'about:addons' : 'chrome://extensions/' }).catch(() => {
    status.textContent = firefox ? t('Open about:addons in a new tab.') : t('Open chrome://extensions in a new tab.');
  }); };
  check.onclick = async () => {
    check.disabled = true;
    status.textContent = t('Checking for updates…');
    download.hidden = true;
    manage.hidden = true;
    try {
      // Let the browser validate and install its signed update. Never execute remote code here.
      if (typeof browser.runtime.requestUpdateCheck === 'function') {
        try {
          const result = await browser.runtime.requestUpdateCheck();
          if (result.status === 'update_available') {
            status.textContent = t('A browser-verified update is ready.');
            check.textContent = t('Restart extension to update');
            check.onclick = () => browser.runtime.reload();
            return;
          }
        } catch { /* Firefox and unpacked installs may not support this API. */ }
      }
      const endpoint = 'https://if12is.github.io/Opentune/player/downloads/extension.json';
      const response = await fetch(endpoint, { cache: 'no-store', signal: AbortSignal.timeout(10_000) });
      if (!response.ok) throw new Error(t('Update service is unavailable. Try again later.'));
      const release = await response.json() as { version?: string; files?: { chrome?: string; firefox?: string } };
      if (!release.version || !/^\d+(\.\d+){0,3}$/.test(release.version)) throw new Error(t('The update information is invalid.'));
      const installed = browser.runtime.getManifest().version.split('.').map(Number);
      const latest = release.version.split('.').map(Number);
      let newer = false;
      for (let i = 0; i < Math.max(installed.length, latest.length); i++) {
        if ((latest[i] ?? 0) !== (installed[i] ?? 0)) { newer = (latest[i] ?? 0) > (installed[i] ?? 0); break; }
      }
      if (!newer) { status.textContent = t('You’re up to date (v{v}).', { v: release.version }); return; }
      const file = firefox ? release.files?.firefox : release.files?.chrome;
      if (!file || !/^opentune-extension-[^/\\]+\.zip$/.test(file)) throw new Error(t('The update download is invalid.'));
      status.textContent = t('v{v} is available. Browser-store installs update automatically. For a ZIP install, download, replace the unpacked files, then reload it in the extension manager.', { v: release.version });
      download.href = new URL(encodeURIComponent(file), endpoint).href;
      download.textContent = t('Download v{v}', { v: release.version });
      download.hidden = false;
      manage.hidden = false;
    } catch (error) {
      status.textContent = error instanceof Error ? error.message : t('Could not check for updates.');
    } finally { check.disabled = false; }
  };
  parent.append(check, download, manage, status);
}
