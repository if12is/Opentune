<p align="center">
  <img src="docs/banner.jpg" alt="OpenTune Arabic" width="100%">
</p>

<p align="center">
  <a href="https://github.com/if12is/Opentune/releases/latest"><b>تنزيل / Download</b></a>
  &nbsp;·&nbsp;
  <a href="https://if12is.github.io/Opentune/">الموقع / Website</a>
  &nbsp;·&nbsp;
  <a href="https://if12is.github.io/Opentune/player/">مشغّل الويب / Web player</a>
  &nbsp;·&nbsp;
  <a href="docs/features.md">Features</a>
</p>

<p align="center">
  <a href="https://github.com/if12is/Opentune/actions/workflows/ci.yml"><img src="https://github.com/if12is/Opentune/actions/workflows/ci.yml/badge.svg" alt="CI"></a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-3DDC84?logo=android&logoColor=white" alt="Android 8.0+">
  <img src="https://img.shields.io/badge/Kotlin-Compose-7F52FF?logo=kotlin&logoColor=white" alt="Kotlin and Jetpack Compose">
  <a href="LICENSE"><img src="https://img.shields.io/badge/license-GPL--3.0-blue" alt="GPL-3.0"></a>
</p>

<div dir="rtl" align="right">

# OpenTune Arabic

مشغّل موسيقى مجاني لمكتبة YouTube Music، بلا إعلانات وبلا حساب وبلا اشتراك. يعمل على هواتف وأجهزة أندرويد اللوحية والتلفاز، وعلى ويندوز وماك ولينكس، وفي المتصفح. سجّل الدخول فقط إن أردت إعجاباتك وقوائمك.

**ما الجديد في النسخة العربية؟**
- ترجمة عربية كاملة للتطبيق.
- دعم الاتجاه من اليمين إلى اليسار (RTL) في جميع الشاشات.
- أربعة خطوط عربية للاختيار، والافتراضي IBM Plex Sans Arabic.
- موقع ومشغّل ويب ثنائيا اللغة (العربية والإنجليزية).
- معرّف حزمة مستقل (`com.opentune.arabic`) فيُثبَّت إلى جانب التطبيق الأصلي.

</div>

<p align="center">
  <img src="site/img/app/fullcover.webp" alt="المشغّل وغلاف الألبوم يملأ أعلى الشاشة" width="19%">
  <img src="site/img/app/lyrics.webp" alt="كلمات متزامنة" width="19%">
  <img src="site/img/app/halo.webp" alt="مشغّل الهالة" width="19%">
  <img src="site/img/app/together.webp" alt="غرفة الاستماع معًا" width="19%">
  <img src="site/img/app/radio.webp" alt="محطات الراديو القريبة" width="19%">
</p>

<div dir="rtl" align="right">

## التنزيل

| المنصة | الطريقة |
|---|---|
| **هاتف أو جهاز لوحي أندرويد** | نزّل ملف APK من [آخر إصدار](https://github.com/if12is/Opentune/releases/latest) باسم `OpenTune-Arabic-<الإصدار>-<المعمارية>.apk` (مثل `OpenTune-Arabic-v1.0.0-arm64-v8a.apk`)، ثم افتحه واسمح بالتثبيت. يتطلب أندرويد 8.0 أو أحدث. |
| **أندرويد TV وGoogle TV** | ثبّت `OpenTune-Arabic-TV-<الإصدار>.apk` من [الإصدارات](https://github.com/if12is/Opentune/releases) وسجّل الدخول بمسح رمز من هاتفك. [المزيد](docs/install.md#android-tv) |
| **ويندوز وماك ولينكس** | ملفات سطح المكتب مرفقة في [آخر إصدار](https://github.com/if12is/Opentune/releases/latest) باسم `OpenTune-Arabic-<الإصدار>-<النظام>`. |
| **المتصفح** | افتح [مشغّل الويب](https://if12is.github.io/Opentune/player/). يحتاج إلى إضافة مرافقة صغيرة. [المزيد](docs/install.md#web-player-preview) |
| **آيفون وآيباد** (نسخة مبكرة) | عبر SideStore أو AltStore بمعرّف Apple الخاص بك. [الخطوات](docs/install.md#iphone-and-ipad) |

المعمارية `arm64-v8a` تناسب معظم الهواتف الحديثة، و`universal` تعمل على أي جهاز. كل إصدار يتضمن مجاميع SHA-256 لملفاته، ويفحص التطبيق وجود تحديثات مرة يوميًا ويمكنه تحديث نفسه.

## الميزات

- يشغّل أفضل بث متاح ويرفع الجودة أثناء الأغنية دون انقطاع.
- تلاشي بين الأغاني وAutomix وتسوية الصوت ومعادل من 15 نطاقًا.
- كلمات متزامنة كلمة بكلمة تعمل دون اتصال أيضًا.
- أكثر من 50,000 محطة راديو مباشرة، وبودكاست.
- الاستماع معًا: شارك رمز غرفة ليسمع أصدقاؤك الأغنية نفسها.
- Connect: شغّل على جهاز وتحكّم به من آخر، وفيديوهات موسيقية داخل المشغّل، وتوصيات تُختار على جهازك.
- تنزيلات دون اتصال، وملفات الموسيقى على هاتفك، وخادمك الخاص (Subsonic).
- إرسال إلى Chromecast والتلفاز ومكبرات الصوت، وAndroid Auto، وأداة على الشاشة الرئيسية.

القائمة الكاملة في [docs/features.md](docs/features.md) (بالإنجليزية).

## البناء من المصدر

```
./gradlew assembleDebug        # app/build/outputs/apk/debug/
./gradlew testDebugUnitTest    # unit tests
```

تحتاج إلى JDK 17 أو أحدث وAndroid SDK بمنصة 37. التفاصيل والتوقيع في [docs/building.md](docs/building.md) و[docs/SIGNING.md](docs/SIGNING.md).

## الخصوصية

لا إعلانات ولا حساب مطلوب، ولا يرسل OpenTune Arabic أي إحصاءات استخدام. [سياسة الخصوصية](https://if12is.github.io/Opentune/privacy/)

## الترخيص

التطبيق مرخّص بموجب رخصة GNU العامة الإصدار 3.0 (GPL-3.0). انظر [LICENSE](LICENSE). المكتبات والخطوط والبيانات من مشاريع أخرى مدرجة في [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md).

التطبيق في الأصل من تطوير justshivv باسم OpenTune، والنسخة العربية ودعم الاتجاه من اليمين لليسار من تطوير if12is.

</div>

---

# OpenTune Arabic

A free music player for the YouTube Music catalogue, with no ads, no account
and no subscription. It runs on Android phones and TVs, Windows, macOS, Linux
and in the browser. Sign in only if you want your likes and playlists.

**What's new in the Arabic edition**
- Full Arabic translation of the app.
- Right-to-left (RTL) fixes across every screen.
- A choice of four Arabic fonts, with IBM Plex Sans Arabic as the default.
- A bilingual website and web player (Arabic and English).
- Its own package ID (`com.opentune.arabic`), so it installs beside the original app.

<p align="center">
  <img src="site/img/app/fullcover.webp" alt="The player, its cover filling the top of the screen" width="19%">
  <img src="site/img/app/lyrics.webp" alt="Synced lyrics, the line being sung in white" width="19%">
  <img src="site/img/app/halo.webp" alt="The halo player: a round cover ringed with light" width="19%">
  <img src="site/img/app/together.webp" alt="A Listen together room with its code and listeners" width="19%">
  <img src="site/img/app/radio.webp" alt="Live radio stations near you" width="19%">
</p>

## Get it

| Where | How |
|---|---|
| **Android phone or tablet** | Download `OpenTune-Arabic-<version>-<abi>.apk` (for example `OpenTune-Arabic-v1.0.0-arm64-v8a.apk`) from the [latest release](https://github.com/if12is/Opentune/releases/latest), open it and allow the install. Android 8.0 or newer. |
| **Android TV, Google TV** | Install `OpenTune-Arabic-TV-<version>.apk` from the [releases](https://github.com/if12is/Opentune/releases) and sign in by scanning a code with your phone. [More](docs/install.md#android-tv) |
| **Windows, macOS, Linux** | Desktop builds named `OpenTune-Arabic-<version>-<system>` are attached to the [latest release](https://github.com/if12is/Opentune/releases/latest). |
| **Browser** | Open the [web player](https://if12is.github.io/Opentune/player/). It needs a small companion extension. [More](docs/install.md#web-player-preview) |
| **iPhone, iPad** (early build) | Through SideStore or AltStore, with your own Apple ID. [Steps](docs/install.md#iphone-and-ipad) |

On Android, `arm64-v8a` fits almost every recent phone and `universal` runs on
anything. Each release lists the SHA-256 checksums of its files, and the app
checks for updates once a day and can update itself.

## What it does

**Listening**
- Plays the best stream it can find, and upgrades mid-song without a gap.
- Crossfade and Automix, loudness levelling, a 15-band equalizer and AutoEq
  corrections for more than 8,000 headphones.
- Bit-perfect output to a USB DAC on Android 14 and newer.
- Lossless audio from add-ons you choose to connect. [How add-ons work](docs/audio-addons.md)
- Offline downloads, and the music files already on your phone.

**Lyrics**
- Synced lyrics lit word by word, from several sources, that also work offline.
- Tap a line to jump there, or share the lines you love as a picture or a video.

**Beyond music**
- Live radio from more than 50,000 stations, nearest first.
- Podcasts and audiobooks that pick up where you stopped.
- Listen together: share a room code and friends hear the same song in step.
- Connect: play on one device and control it from another; music videos in the player; recommendations picked on your device.

**Your library**
- Likes, playlists, smart playlists, daily mixes and Replay stories.
- Import from Spotify and YouTube playlists; scrobble to Last.fm and ListenBrainz.
- Your own music server (Subsonic).

**Look and feel**
- A player that takes its colours from the cover, in seven layouts, from a
  full-screen cover to vinyl, cassette and a glowing halo.
- Light, dark and pure black themes, accent colours, Liquid Glass, and
  36 languages, with right-to-left layouts and four Arabic fonts.

**Around the phone**
- Cast to Chromecasts, TVs and network speakers; Android Auto; a home-screen widget.
- Name that song: hold the phone up and it tells you what's playing.
- Your phone as the remote for the TV app.

The full list, with how each part works, is in [docs/features.md](docs/features.md).

## Documentation

| | |
|---|---|
| [Features](docs/features.md) | Everything the app does, in detail |
| [Installing](docs/install.md) | iPhone and iPad, Android TV and the web player, step by step |
| [Audio add-ons](docs/audio-addons.md) | Connecting your own lossless sources |
| [Android TV](docs/android-tv.md) | The TV app and the phone remote |
| [Appearance options](docs/appearance-options.md) | Themes, layouts and glass |
| [Languages](docs/languages.md) | Translations and how to add one |
| [Service integrations](docs/service-integrations.md) | Last.fm, Discord Rich Presence and build-owner setup |
| [Building](docs/building.md) | Building from source, CI, releases and the project layout |
| [Signing and releases](docs/SIGNING.md) | Creating a keystore, the four secrets, enabling Actions and Pages |

## Build it yourself

```
./gradlew assembleDebug        # app/build/outputs/apk/debug/
./gradlew testDebugUnitTest    # unit tests
```

You need JDK 17 or newer and an Android SDK with platform 37. Details, release
signing and the project layout are in [docs/building.md](docs/building.md).

## Privacy

OpenTune Arabic has no ads, needs no account and sends no usage statistics.
[Privacy policy](https://if12is.github.io/Opentune/privacy/)

## Issues

Bug reports and ideas are welcome in the
[issues](https://github.com/if12is/Opentune/issues).

## Disclaimer

The screenshots show real albums, artists and songs to show the app as it's
used. Cover art, names and recordings belong to their owners. OpenTune Arabic
isn't affiliated with or endorsed by YouTube, Google, Spotify or any artist or
label shown.

## License

OpenTune Arabic is licensed under the GNU General Public License v3.0. See
[LICENSE](LICENSE). Code, libraries, fonts and data from other projects are
listed in [THIRD_PARTY_NOTICES.md](THIRD_PARTY_NOTICES.md), as their licences
require.

Originally created by justshivv as OpenTune. Arabic edition and RTL support by if12is.
