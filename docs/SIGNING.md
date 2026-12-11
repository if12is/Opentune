# Signing and releasing on your fork

Releases are built and published by GitHub Actions (`.github/workflows/release.yml`). Android only installs an update when it is signed with the same key as the installed app, so create one key, keep it safe, and never replace it once people have installed a release.

## 1. Create a keystore

```sh
keytool -genkeypair -v \
  -keystore opentune-arabic.jks \
  -alias opentune \
  -keyalg RSA -keysize 4096 -validity 10000
```

Answer the prompts and choose a strong password. Back up `opentune-arabic.jks` and the passwords somewhere private (a password manager). Do not commit the file.

## 2. Add the four secrets

Encode the keystore:

```sh
base64 -w0 opentune-arabic.jks      # macOS: base64 -i opentune-arabic.jks
```

In the repository open **Settings → Secrets and variables → Actions → New repository secret** and add:

| Secret | Value |
|---|---|
| `SIGNING_KEYSTORE_BASE64` | The base64 text from the command above |
| `SIGNING_KEYSTORE_PASSWORD` | The keystore password |
| `SIGNING_KEY_ALIAS` | The alias (`opentune` above) |
| `SIGNING_KEY_PASSWORD` | The key password |

The workflow maps these to the `OPENTUNE_KEYSTORE*` environment variables that Gradle reads. If any is missing, the Release workflow stops with an error naming the missing secrets; debug-signed APKs are never published.

Optional:

- Secrets `LASTFM_API_KEY` and `LASTFM_API_SECRET` enable Last.fm scrobbling in release builds.
- Repository variable `DISCORD_APP_ID` (a Discord application id) enables Discord Rich Presence. Without it the feature stays inactive.
- Repository variable `SIGNING_CERT_SHA256` (the certificate's SHA-256 digest, as printed by `apksigner verify --print-certs`, lower-case hex without colons) makes the workflow check every APK against it.

## 3. Enable Actions and Pages

1. **Settings → Actions → General**: allow actions, and under *Workflow permissions* choose *Read and write permissions*.
2. **Settings → Pages → Source: GitHub Actions**. The Website workflow publishes `site/` and the web player to `https://<user>.github.io/Opentune/` after each release and push to `main`.

## 4. Make a release

Either push a tag such as `v1.0.0`, or merge to `main` a commit that sets a new `versionName` (and `versionCode`) in `app/build.gradle.kts`. The Release workflow then:

1. builds TDLib once from pinned sources (the `TDLib (Android)` workflow, cached), then the signed APKs, the TV APK and the watch APK, naming them `OpenTune-Arabic-<tag>-<abi>.apk`, `OpenTune-Arabic-TV-<tag>.apk` and `OpenTune-Arabic-Wear-<tag>.apk`;
2. creates the release **OpenTune Arabic <tag>** with notes from `docs/releases/<version>.md` and a `SHA256SUMS.txt`;
3. skips quietly when that release already exists.

The Desktop release, iOS and Website workflows follow and attach their files to the same release. Add `fastlane/metadata/android/en-US/changelogs/<versionCode>.txt` and `docs/releases/<version>.md` before bumping the version.

## 5. Optional: sign desktop updates

The desktop app installs an update from inside the app only when the release's checksum list is signed with a key the app trusts (see [desktop-updates.md](desktop-updates.md)). To turn that on, run `scripts/release/new-desktop-update-key.sh` on your own computer, commit the public key it writes to `keys/desktop-update-ed25519.pem`, and paste the private key it prints into a repository secret named `DESKTOP_UPDATE_SIGNING_KEY`. Without the secret the desktop app just points to the release page.
