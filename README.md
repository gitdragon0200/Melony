<p align="left">
  <img src="app/src/main/res/mipmap-xxxhdpi/ic_launcher_round.png" alt="Melony" width="88" align="left" />
  <h1>Melony</h1>
  <strong>High-fidelity music streaming &amp; local playback for Android, Wear OS, and Android TV</strong><br/>
  <sub>Version <code>1.0.0.0</code> · Crafted by <strong>Noir Studios crew</strong></sub>
</p>

<br clear="left"/>

Melony is a fast, modern Material 3 / Liquid Glass music client for Android built with Jetpack Compose, Kotlin Multiplatform shared core, Media3 playback, and custom Firebase Authentication.

---

## Why Melony

- **Quick-start playback**: Hedged stream extraction and tightened PoToken/InnerTube timeouts keep track startup snappy.
- **Unified Account Sign-In**: Native Google Sign-In (`CredentialManager`) and Email/Password authentication powered by Firebase Auth, with optional YouTube Music library linking inside Account settings.
- **Reference-grade audio path**: Gapless playback, adjustable crossfade (0–12s), Automix DJ transitions, USB DAC bit-perfect exclusive output, Dolby Atmos / Spatial Audio support, and real-time nerd stats.
- **Multi-device ecosystem**: Shared Kotlin core powering phone/tablet (`:app`), Wear OS companion (`:wearos`), Android TV (`:tv`), Android Auto, LAN Connect, and home-screen widgets.

---

## Key Capabilities

| Area | Highlights |
| :--- | :--- |
| **Streaming & Sources** | Search and stream via YouTube Music, pluggable custom JSON/module addons, HTTP/SOCKS5 proxy routing, and offline encrypted/tagged FLAC/M4A downloads in `Music/Melony` |
| **Audio Engine** | Gapless Media3 engine, skip silence, playback speed (`0.5x`–`2.0x`), smart Automix beat-matching, system EQ, USB Direct PCM/DSD transport |
| **Lyrics & Visuals** | Dynamic album-art theming, 3 customizable Glass UI styles (**Liquid**, **Frosted**, **Crystal**) with blur/opacity/vibrancy/refraction/rim sliders, Canvas motion artwork, synchronized word-by-word lyrics & share cards/videos |
| **Social & Scrobbling** | Listen Together real-time jam sessions, Spotify playlist import & playback, Last.fm and ListenBrainz scrobbling |
| **Updates, Backup & Secrets** | In-app GitHub Releases APK updater (`gitdragon0200/Melony-Releases`), local JSON export/import (`melony-backup-*.json`), Google Drive cloud backup, and hidden Noir Studios Easter eggs |

---

## Project Modules

```text
├── app        # Android phone/tablet client, Media3 PlaybackService, Firebase Auth, Android Auto
├── shared     # Kotlin Multiplatform networking, InnerTubeX, Audio Cache, Matchers, TrackLog
├── sharedUi   # Shared Compose UI screens, Liquid Glass components, Now Playing, Replay
├── tv         # Leanback / Compose Android TV experience & remote companion
└── wearos     # Wear OS companion app & self-updater bridge
```

---

## Building from Source

### Prerequisites
- **JDK 17**
- **Android SDK** (compileSdk `37`, targetSdk `36`, minSdk `26`)
- **NDK / CMake** (for native audio & analysis libraries)
- Your Firebase config placed at `app/google-services.json`

### Commands

```bash
# Release-optimized benchmark APKs (R8 minified, split per ABI + universal)
./gradlew :app:assembleProdBenchmark

# Standard debug build
./gradlew :app:assembleProdDebug

# Unit tests
./gradlew :app:testProdDebugUnitTest
```

Built APKs are written to `app/build/outputs/apk/prod/benchmark/`.

---

## Credits & Team

**Noir Studios crew**
- **Developers**: Manikandan · Santhosh · Rakesh

Includes open-source components and upstream playback/lyrics libraries under their respective licenses, plus Material 3 & Media3 by Android/Jetpack.

---

## License & Notice

Melony is distributed under the **GNU General Public License v3.0 (GPLv3)** — see [LICENSE](LICENSE).

Melony is an independent client and is not affiliated with or endorsed by Google LLC, YouTube Music, or Spotify AB. Users are responsible for complying with applicable terms and local laws.
