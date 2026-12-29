<div align="center">

<img src="docs/screenshots/banner.png" alt="AniBolt" width="320" />

# AniBolt

**A fast, remote-first Android TV app for watching Chinese animation (donghua) in Vietnamese.**

Browse, search and play from the couch with nothing but a TV remote: no mouse, no pop-ups, no web page clutter.

[![Release](https://img.shields.io/github/v/release/latiosthinh/anibolt?label=download&color=F15A24)](https://github.com/latiosthinh/anibolt/releases/latest)
![Platform](https://img.shields.io/badge/platform-Android%20TV-3DDC84?logo=android&logoColor=white)
![Kotlin](https://img.shields.io/badge/Kotlin-1.9-7F52FF?logo=kotlin&logoColor=white)
![Min SDK](https://img.shields.io/badge/minSdk-21-blue)
![APK size](https://img.shields.io/badge/release%20APK-~1.6%20MB-orange)
![UI](https://img.shields.io/badge/UI-Ti%E1%BA%BFng%20Vi%E1%BB%87t-red)
![License](https://img.shields.io/badge/license-MIT-green)

</div>

---

<p align="center">
  <img src="docs/screenshots/home.jpg" alt="Trang chủ: a Phim nổi bật hero with Xem phim, Lưu phim and Chi tiết buttons, above the Mới cập nhật shelf" width="49%" />
  <img src="docs/screenshots/sidebar.jpg" alt="The left menu widened with labels: Tìm kiếm, Trang chủ, Mới cập nhật, Tu Tiên, Huyền Huyễn, Đã lưu" width="49%" />
</p>
<p align="center">
  <img src="docs/screenshots/category.jpg" alt="Mới cập nhật: a page of 10 posters in two rows, Thể loại and Sắp xếp filters with page buttons on top, the focused film's info on the left" width="49%" />
  <img src="docs/screenshots/details.jpg" alt="Details: art, synopsis, play and save buttons, with the episode list in pages of 20 (1–20, 21–40 …)" width="49%" />
</p>
<p align="center">
  <img src="docs/screenshots/search.jpg" alt="Tìm kiếm: an on-screen keyboard and poster results as you type — 'tien nghich' finds Tiên Nghịch without diacritics" width="49%" />
</p>

## ✨ Features

| | |
| --- | --- |
| 🏠 **Home** | *Xem tiếp* (continue watching), a *Phim nổi bật* hero with play/save/details buttons, and shelves for Mới cập nhật, Đề cử, Tu Tiên, Huyền Huyễn and Kiếm Hiệp |
| 🧭 **Left menu** | Tìm kiếm · Trang chủ · Mới cập nhật · Tu Tiên · Huyền Huyễn · Đã lưu · Ủng hộ (QR). Icons only, widening with labels while it has focus |
| 📄 **Paged listings** | A page of 10 posters (two rows of five) with the focused film's info beside the grid. Genre and sort filters; turn pages with **CH+ / CH−** (or ⏩ / ⏪) or the on-screen page buttons |
| 🔎 **Live search** | Poster results as you type (from 2 characters, diacritics optional), typed on the on-screen keyboard or the TV keyboard. Exact title matches come first, **Xem thêm** opens the rest |
| 🎬 **Details** | Poster, synopsis, *Xem tiếp* / latest episode, and long series in pages of 20 episodes (1–20, 21–40 …) |
| 🔖 **Saved films** | *Lưu phim* on any title keeps it in the *Đã lưu* tab on the device; hold OK on a card for details or to remove it |
| ▶️ **Player** | Autoplays the site's own player full screen behind native round icon controls: play/pause, ±10 s, start over, next episode, reload |
| ⏩ **Seek slider** | Hold ◀ ▶ to scrub (10 s → 30 s → 60 s steps), then OK or a short pause jumps there |
| 💾 **Watch history** | Remembers the last episode of each series and the playback position on the device, marks the episode in the grid, and resumes where you stopped |
| ⚡ **Light on the TV** | ~1.6 MB R8 release build, an ad/analytics blocklist inside the player, memory released when backgrounded, and recovery if the WebView renderer crashes |

## 🎮 Remote controls

| Where | Key | Action |
| --- | --- | --- |
| Everywhere | ◀ ▶ ▲ ▼ / OK | Move / choose |
| Everywhere | Back | Close the details page or a popup, else move focus to the menu; from the menu, back to Trang chủ |
| Rows and grids | ◀ on the first card | Open the left menu; in Search results, back to the on-screen keyboard instead |
| Listings | CH+ / CH− (or ⏩ / ⏪) | Next / previous page |
| Listings | ▲ from the top row | The filter and page toolbar (Thể loại, Sắp xếp, Trang đầu / Trước / Sau) |
| Search | OK on the field | Open the TV keyboard; the on-screen keys type without it |
| Home and Đã lưu | Hold OK on a card | Card menu: resume / details / remove (Xem tiếp row), details / unsave (Đã lưu) |
| Player, controls hidden | OK · ◀ ▶ · ▲ ▼ | Play/pause · seek ±10 s · show controls |
| Player, on the slider | ◀ ▶ (hold to speed up) · OK · ▼ | Scrub · jump there · go to the buttons |
| Player, on the buttons | ▼ | Hide the controls |
| Player | Back | Hide the controls first; press again to leave the player |
| Player | ⏯ ⏪ ⏩ ⏭ media keys | Toggle · rewind · forward · next episode (⏮ starts over) |

## 🚀 Install

### Download

Grab **`AniBolt-v1.2.0.apk`** from the [latest release](https://github.com/latiosthinh/anibolt/releases/latest) and sideload it: `adb install -r AniBolt-v1.2.0.apk`, or open it from a USB stick with a file manager on the TV.

### Build and install yourself

You need [adb](https://developer.android.com/tools/adb) and a TV with **Developer options → USB/Network debugging** turned on.

```bash
# Find and connect to the TV on your network
adb mdns services
adb connect 192.168.1.xxx:5555

# Build the optimized release APK (signed with the debug key, so it installs over a debug build)
./gradlew assembleRelease

# Install
adb install -r app/build/outputs/apk/release/app-release.apk
```

AniBolt appears on the TV home screen with its own launcher banner.

## 🛠 Build from source

| Requirement | Version |
| --- | --- |
| JDK | 17 |
| Android SDK | compileSdk 34 (set `sdk.dir` in `local.properties`) |
| Gradle | wrapper included |

```bash
./gradlew assembleDebug lintDebug   # debug build + lint (kept at 0 errors)
./gradlew assembleRelease           # R8-minified, resource-shrunk release
```

## 🧱 How it works

AniBolt uses the same TV screens as CineBolt (home, categories, search, details, saved), with anime from the provider and its own colours. Episodes still play in the provider's **own video player** inside a WebView, dressed up as a native TV player.

```
┌──── WebView (ui/, same screens as CineBolt) ────┐   AniBolt.play()   ┌──── PlayerActivity ────┐
│ home · Mới cập nhật · Tu Tiên · Huyền Huyễn     │ ─────────────────► │ provider player        │
│ search · details (episode pages of 20) · saved  │ ◄── watch history ─┤ + tv-player.js         │
└──────────────── fetch 127.0.0.1:7002 ───────────┘                    └────────────────────────┘
                     │
        web/AniServer (NanoHTTPD) → web/AniApi → scraper/HhpandaScraper (OkHttp + Jsoup)
```

- **Screens**: `ui/` holds CineBolt's screens with AniBolt's data, tabs and colours. `node scripts/sync-ui.cjs` copies them to `assets/web/`.
- **Data**: `web/AniServer.kt` serves `/catalog/…` and `/meta/…` in CineBolt's format from `web/AniApi.kt`, which reads `scraper/HhpandaScraper.kt` (listings, details, search and the page count from the site's WordPress pagination).
- **Player bridge**: `assets/tv-player.js` runs in every frame. It hides the embed's controls, autoplays only in the real player frame, and answers fixed `postMessage` commands (`toggle`, `seek:<s>`, `restart`…) with progress reports.
- **Hardening**: `PlayerRequestFilter` returns an empty 204 for ad and analytics hosts. Timers pause in `onStop`. A killed renderer recreates the screen instead of crashing the app.

```
app/src/main/
├── java/com/animetv/
│   ├── MainActivity.kt          WebView host for the screens, bridge to the player
│   ├── PlayerActivity.kt        provider player with native TV controls
│   ├── web/                     AniServer + AniApi: anime data for the screens
│   ├── AniBoltApp.kt            memory trimming when backgrounded
│   ├── PlayerRequestFilter.kt   ad / analytics blocklist
│   ├── WatchHistory.kt          last episode and playback position per series (SharedPreferences)
│   ├── scraper/  model/  ui/    (LoadingView for the player)
├── assets/web/                  the screens (copied from ui/)
├── assets/                      scripts injected into the player WebView
└── res/                         layouts, vector icons, Vietnamese strings
```

## ✅ Testing

```bash
# Unit tests for the injected player scripts (node:vm, fake DOM and frames)
node scripts/test-player-controls.cjs

# The screens: anime shelves, search, the player bridge, watch history, assets in sync
node scripts/sync-ui.cjs && node scripts/test-ui.cjs

# The anime backend (JVM unit tests)
./gradlew testDebugUnitTest

# End-to-end D-pad suite over adb + uiautomator (Windows PowerShell); written for the old native screens, so it needs updating
# ⚠ Runs `pm clear` first, which wipes the app's watch history on that device
powershell -File scripts/test-tv-remote.ps1 -Serial 192.168.1.xxx:5555
```

Every UI change is logged as *finding → impact → fix* in [`docs/UI-UX-AUDIT.md`](docs/UI-UX-AUDIT.md).

## ☕ Support / Donate

> *"If AniBolt makes your couch-watching evenings a little cozier, feel free to buy me a coffee via the QR code below. Every cup helps keep this study project alive — thank you!"*

<p align="center">
  <img src="docs/donate-qr.jpg" alt="MoMo / VietQR Donate QR — NGUYEN QUOC THINH" width="280" />
</p>

## ⚠️ Disclaimer & Study Purpose

AniBolt is built strictly for **study and educational purposes** (exploring Android TV WebView UIs, embedded Kotlin HTTP servers, D-pad focus management, and WebView-to-native player bridging). It is an unofficial, personal-use client that hosts no video and is not affiliated with the website it reads. All titles, artwork, and streams belong to their respective owners. If you are a rights holder and have concerns, please open an issue.

## 📄 License

This project is licensed under the **MIT License** — see [LICENSE](LICENSE) for details.

<div align="center">

Made for the couch with ❤️ and a TV remote.

</div>
