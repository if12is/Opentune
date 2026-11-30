'use strict';
// Fragment stays on the device; no analytics, storage of the code, network fetch or third-party scripts.
const payload = location.hash.slice(1);
history.replaceState(null, '', location.pathname);
if (/^[A-Za-z0-9_-]{40,512}$/.test(payload)) {
  const open = document.getElementById('open');
  open.href = `opentune://pair/#${payload}`;
  open.hidden = false;
} else {
  // The text follows the page language (see assets/i18n.js), also when it is switched later.
  const status = document.getElementById('status');
  status.setAttribute('data-i18n', 'pr.invalid');
  status.textContent = window.OT ? OT.t('pr.invalid') : 'Scan a fresh QR code from OpenTune → Settings → Account → Sign in with your phone.';
}
