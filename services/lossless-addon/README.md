# OpenTune Arabic lossless add-on

A Cloudflare Worker owned by this fork. It exposes OpenTune HTTP audio sources that resolve **native FLAC** files:

- `/archive/manifest.json` — Internet Archive FLAC recordings.
- `/musopen/manifest.json` — curated Musopen classical collection (Internet Archive).
- `/netease/manifest.json` — NetEase catalogue, validated native FLAC.
- `/monochrome/manifest.json` — served, but not offered by the apps (the clients retire it).

Live URL: `https://opentune-arabic-lossless.if12is.workers.dev` (Worker `opentune-arabic-lossless`, account subdomain `if12is`).

The apps (Android, Android TV, desktop, web player) have this server built in; users do not paste anything. See `docs/lossless.md`.

## Files

`worker.mjs` (adapters, FLAC header check, pause switch), `auth.mjs` (device verification + Durable Object `AddonAuthState`), `attestation.mjs` (Android hardware key attestation), `security.mjs` (rate limit), `cache.mjs` (edge cache behind verification), `wrangler.toml`, `verify-deployment.mjs` (post-deploy check) and tests. The upstream VPS server, usage/telemetry server and owner dashboard are intentionally not part of this fork.

## Access control (`VERIFICATION_MODE = "strict"`)

Manifests and `/health` are public. Search and stream resolution require a verified app:

- **Android/TV**: AndroidKeyStore hardware key attestation. The Worker checks Google's roots, locked verified boot, the package (`com.opentune.arabic` or `com.opentune.arabic.tv`, see `APP_PACKAGES` in `attestation.mjs`) and the app signing certificate SHA-256 (`APP_CERT_SHA256`, passed at deploy). Every request is then signed with the device key.
- **Web / desktop**: the browser or computer makes a key and is approved once from the verified phone app (Settings → Audio add-ons → Verify). `WEB_ORIGINS` (`https://if12is.github.io`) is the allowed pairing origin.

Unlocked-bootloader/rooted devices, debug builds and builds signed with another key are refused. Set `VERIFICATION_MODE = "staged"` in `wrangler.toml` to allow unverified access while debugging.

## Test and deploy

```sh
node --test services/lossless-addon/*.test.mjs
cd services/lossless-addon && npx wrangler dev          # local
```

Production deploys from GitHub Actions (`.github/workflows/lossless-addon-deploy.yml`) on every push to `main` that touches this folder, or by hand (Actions → Deploy lossless add-on → Run workflow). Needs repo secrets `CLOUDFLARE_API_TOKEN`, `CLOUDFLARE_ACCOUNT_ID` and repo variable `SIGNING_CERT_SHA256` (falls back to deriving it from `SIGNING_KEYSTORE_*`).

`PAUSED = "true"` in `wrangler.toml` turns every search/stream away with HTTP 503 (apps back off for six hours); set it back to `"false"` and deploy to resume.

Playback and downloads go straight from the provider to the device; the Worker never proxies audio. Cloudflare and upstream quotas still apply.

The Worker is published at https://opentune-arabic-lossless.if12is.workers.dev (its manifests: /monochrome/, /archive/, /musopen/, /netease/ + manifest.json).
