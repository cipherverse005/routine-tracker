# Routine Tracker

A personal routine / habit tracker for Android. The whole interface is one
self-contained HTML file (`app/src/main/assets/index.html`); the Android shell
wraps it in a WebView and adds native pieces — alarms, reminders, wallpaper
maker and **16 home-screen widgets**.

## Install

Download **`dist/Routine-Tracker-3.6.apk`** and open it on the phone
(allow "install unknown apps" for the file manager / browser). Or grab it from
the repo's **Releases** page.

## Screenshots

| Today | Water |
|---|---|
| ![Today](docs/screenshot-today.png) | ![Water](docs/screenshot-water.png) |

## Features

- Daily rituals with a tick list, perfect-day streak, month calendar, 12-week
  heatmap, 30-day trend, per-habit bars and quick stats
- Water tracking with a filling glass, `+ glass` / `+ bottle` and undo
- Mood and sleep logging
- Alarm, reminders and a wallpaper maker (native, via the JS bridge)
- Backup: Settings → Export / paste to import
- 16 home-screen widgets — one for every widget in the app's Widgets tab:

  Rituals · Today · Water · Water glasses · Streak · Month progress ·
  Month dots · Today by habit · This week · 12-week heatmap · 30-day trend ·
  Habit bars · Missed rituals · Quick stats · Water — 7 days · Focus

  Long-press the home screen → **Widgets** → **Routine** → pick one. All are
  resizable; the water ones add a glass when you tap a glass on the widget.

## Build

Requirements: JDK 17 and Android SDK platform 34.

**Android Studio** — *File → Open* → this folder → let it sync → *Run*.

**Command line**

```sh
./gradlew assembleDebug      # app/build/outputs/apk/debug/app-debug.apk
./gradlew assembleRelease    # unsigned release APK
```

**GitHub Actions** — pushing to `main` builds a debug APK and uploads it as a
workflow artifact (`.github/workflows/android.yml`).

To sign a release build, create a keystore and add a `signingConfigs` block in
`app/build.gradle`; never commit the keystore (it is in `.gitignore`).

## Project layout

```
app/src/main/
├── AndroidManifest.xml
├── assets/index.html            the entire UI (HTML + CSS + JS, no dependencies)
├── assets/sw.js, manifest.webmanifest, icons
├── java/com/prem/routine/
│   ├── MainActivity.java        WebView shell + JS bridge (AndroidBridge)
│   ├── AlarmActivity.java, AlarmReceiver.java, AlarmService.java, AlarmSound.java
│   ├── ReminderReceiver.java, ReminderScheduler.java
│   ├── BootReceiver.java, ToneSynth.java, WallpaperMaker.java
│   └── widget/                  RoutineWidgetProvider + 16 W_* widgets + renderer
└── res/                         layouts, drawables, strings, widget info xml
```

## Data

Everything is stored on the device in the WebView's `localStorage`; nothing is
sent anywhere. Use **Settings → Export** for a text backup before uninstalling.

## Licence

MIT — see [LICENSE](LICENSE).
