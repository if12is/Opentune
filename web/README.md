# OpenTune Arabic web player

This extends an existing GPL-3.0 React player and WXT browser extension, named with its commit in [THIRD_PARTY_NOTICES.md](../THIRD_PARTY_NOTICES.md). It reuses that implementation rather than rebuilding the web app. Upstream design/research notes are preserved under `docs/` with their original attribution.

OpenTune Arabic is a fork with a bilingual (Arabic and English) interface and full right-to-left layout. Originally created by justshivv as OpenTune. Arabic edition and RTL support by if12is.

The interface ships Arabic and English dictionaries (`app/src/i18n/`), picks the browser's language on first visit, and lets the listener switch language and Arabic font (IBM Plex Sans Arabic, Readex Pro, Tajawal, Noto Kufi Arabic) in Settings › Appearance, without a reload. Run `pnpm --filter @opentune/app i18n:check` to confirm that every `t('…')` key in the source has an Arabic translation.

Google/Spotify session cookies remain inside the extension; the player receives metadata and request results. Chrome and Firefox extensions use the same protocol, and GitHub Pages routes the player under `/Opentune/player/`.

Names a person sees say OpenTune Arabic; names that existing installs, links and the other apps depend on keep the old spelling: the `@opentune/*` package names, `opentune:*` storage keys, the `opentune://` links, the `/Opentune/player/` path and repository URLs, `OPENTUNE_*` variables, the extension's id and download file names, and the "OpenTune Connect" playlist the phone app looks for.

## Build

Use Node 24 and pnpm (the package manager version is pinned in package.json).

```sh
cd web
pnpm install --frozen-lockfile
pnpm typecheck
pnpm test
pnpm --filter @opentune/extension icons
pnpm build:site
```

The test command downloads checksum-verified JSON fixtures from the pinned upstream commit if absent. There are no production API calls during those tests. `app/dist/` contains the site and packaged extensions under `downloads/`. The preview workflow uploads it as an artifact. GitHub Pages builds and publishes it at https://if12is.github.io/Opentune/player/ on updates to main.

For development run `pnpm dev` and `pnpm dev:ext`. The app uses a hash router so refreshing a nested route works on GitHub Pages. The production base is `/Opentune/player/`; set `OPENTUNE_WEB_BASE=/` for another root deployment and adjust extension allowed origins/paths deliberately.

## Desktop app (Electron)

`web/desktop` runs this same player in its own window for Windows, macOS and Linux, with the Electron main process doing the work the browser extension does (same bridge protocol), so the Arabic/English interface and RTL layout are the web player's own. Build it with `pnpm --filter @opentune/desktop dist`; see `desktop/README.md`. It is branded OpenTune Arabic (app id `io.github.if12is.opentune-arabic.desktop`, installers `OpenTune-Arabic-Desktop-<version>-<os>-<arch>`), its own native menus follow the system language, and its in-app update check reads this repository's GitHub releases. Without a signing key in the build (`keys/desktop-update-ed25519.pem`) it never installs an update by itself and only links the release page. Discord presence needs the listener's own application id unless the build sets `DISCORD_APP_ID`; Last.fm needs `LASTFM_API_KEY` and `LASTFM_API_SECRET` or the listener's own.

## Audio add-ons

Settings → Audio sources accepts a service root or manifest URL. Users can enable, remove and reorder sources. Background lookup verifies title, performer, duration and FLAC STREAMINFO; the best measured result wins, with source order breaking ties. Failed upgrades restore normal YouTube playback at the previous position. Audio stays on the listener's connection; there is no hosted audio proxy.

This browser preview supports **direct FLAC with CORS-enabled media**. Android additionally supports unencrypted HLS/DASH addons. Browser sources requiring a verified physical lossless output are skipped because the browser cannot attest the output route. Metadata requests can use the extension after the user grants the individual HTTPS host. The extension accepts bounded GET requests without custom headers, ambient credentials or redirects.

## Known platform limits

- Browser playback requires the OpenTune Arabic extension. It is not yet published to browser stores; install a preview package in developer mode. Firefox release installation requires Mozilla signing; temporary loading is suitable for testing.
- Native phone-to-TV QR sign-in is implemented in the Android app, using encrypted local-network pairing. It is not a web OAuth substitute and is not available in the JavaFX desktop or Wear UI.
- Android uses Nostr rooms; the inherited browser room protocol is different. Browser rooms require a separately configured compatible server. No upstream public server is silently selected, and cross-platform room interoperability is not claimed.
- Discord Rich Presence is optional and inert unless the build sets `DISCORD_APP_ID`. This build keeps no Discord community or invite links.
- The player makes no request to any hosted configuration service unless one is set at build time (`VITE_REMOTE_CONFIG_ORIGIN`, `VITE_ADDON_CONFIG_URL`, `VITE_ADDON_CATALOG_HOSTS`, `VITE_OFFICIAL_ADDON_ORIGIN`; see `app/.env.example`).
- Android-only visual customisations and device-output controls are not all represented in this browser preview.

See [the addon author guide](../docs/audio-addons.md) and [the starter](../examples/audio-addon/README.md).
