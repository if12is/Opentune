# Publishing OpenTune Arabic

OpenTune Arabic publishes through GitHub Releases. Pushing a tag such as `v1.0.0` (or merging to `main` a new `versionName` in `app/build.gradle.kts`) runs `.github/workflows/release.yml`, which builds signed APKs and creates the release. See [SIGNING.md](SIGNING.md) for the required secrets.

## Available routes

| Channel | What to use | Remaining step |
| --- | --- | --- |
| GitHub Releases | Signed APKs named `OpenTune-Arabic-<tag>-<abi>.apk` and `OpenTune-Arabic-TV-<tag>.apk` | Created automatically by the Release workflow. |
| Obtainium | `https://github.com/if12is/Opentune` | Add the repository as a GitHub source in Obtainium. |
| IzzyOnDroid | Signed release APK plus the Fastlane metadata and screenshots | Request inclusion at https://apt.izzysoft.de/fdroid/ and complete their review. |
| Official F-Droid | Source code, exported `fdroid/com.opentune.arabic.yml`, Fastlane metadata | Complete source-build review and submit via https://f-droid.org/docs/Submitting_to_F-Droid_Quick_Start_Guide/. The recipe is a submission draft, not proof of acceptance. |
| Your own F-Droid-compatible repository | The signed APKs | Use `fdroid init`, place APKs in its `repo/` folder, then `fdroid update`. See https://f-droid.org/docs/Setup_an_F-Droid_App_Repo/. |

## Prepare a package locally

```sh
python scripts/prepare-store-package.py --commit FULL_40_CHARACTER_COMMIT_SHA
./gradlew assembleRelease
./gradlew assembleRelease -PunsignedRelease=true -PuniversalOnly=true
```

The first command validates listing lengths and exports metadata and a source-pinned F-Droid recipe under `build/store-package`. Configure the release signing environment (`OPENTUNE_KEYSTORE`, `OPENTUNE_KEYSTORE_PASSWORD`, `OPENTUNE_KEY_ALIAS`, `OPENTUNE_KEY_PASSWORD`) for signed builds. Never substitute a new signing key for an already-distributed app.

## F-Droid review still required

- The app uses YouTube Music, JioSaavn and other external services (`NonFreeNet`).
- The build uses JitPack dependencies, including InnerTubeX and NewPipeExtractor. F-Droid maintainers must verify source provenance and scanner compatibility.
- The recipe pins the exported source commit and disables automatic version updates until a maintainer validates the build. Run `fdroid lint` and `fdroid build com.opentune.arabic` in an F-Droid build environment.
- The build currently requires JDK 21, Gradle 8.11.1 and Android compile SDK 37.
- An F-Droid signing certificate normally differs from GitHub's. Cross-store updates require matching signatures.

## Listing and website

Canonical app page: https://if12is.github.io/Opentune/

Privacy policy: https://if12is.github.io/Opentune/privacy/

Metadata source: `fastlane/metadata/android/en-US` (English) and `fastlane/metadata/android/ar` (Arabic). Add a changelog named after the new `versionCode` (for example `changelogs/101.txt`), keep the app ID `com.opentune.arabic`, increment `versionCode` for each release and describe only shipped features.

The website includes canonical URLs, app structured data, crawlable FAQs and `sitemap.xml`. Once published, submit `https://if12is.github.io/Opentune/sitemap.xml` in Google Search Console and Bing Webmaster Tools after verifying the site.
