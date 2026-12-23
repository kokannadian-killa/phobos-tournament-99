# Android app

A small native Android wrapper (one Java activity, no AndroidX, no Gradle) that runs the game offline
inside a full-screen WebView. Current release: **v2.4.2** (`PhobosTournament99-v2.4.2.apk`). Online multiplayer connects automatically to the hosted server `wss://phobos99-matchmaker.onrender.com`; if it is asleep, the game shows "Waking the server, this can take about a minute" and retries. The old prefilled `ws://127.0.0.1:8787` saved by v2.4.1 or earlier is ignored in favor of the hosted server.

## How it works

- The game files in [`../web`](../web) are packaged into `assets/www/` inside the APK, including local
  Three.js r128 (`web/vendor/three.min.js`), so the game never needs the network.
- `MainActivity` serves them to the WebView from the fixed secure origin
  `https://appassets.androidplatform.net/` by intercepting requests. Nothing is loaded from the network.
  The app declares `VIBRATE`, `INTERNET`, and `ACCESS_NETWORK_STATE` so players can optionally connect to a hosted `wss://` Phobos matchmaking server while keeping all single-player and local 2P modes 100% offline. A `network_security_config.xml` policy enforces TLS (`wss://` / `https://`) for internet servers and permits cleartext only on `localhost` / `127.0.0.1`. Using an https origin
  keeps WebGL and `localStorage` (save games) working like a normal web page.
- Landscape only (`sensorLandscape`), immersive full-screen (hides status and navigation bars, draws into
  the display cutout on Android 9+; API 30+ `WindowInsetsController`), screen kept awake while playing.
- JavaScript, DOM storage and audio without a user gesture are enabled; zoom and long-press selection are off.
- **Native bridge:** the activity exposes `window.PhobosNative` (native Android `TextToSpeech` announcer
  voice lines that work offline inside the WebView, plus typed `VibrationEffect` haptics) and
  `window.AndroidBridge` (`vibrate(ms)`). Haptics respect the in-game Haptics setting.
- **Back button:** during a match it pauses; on the pause screen it resumes; on the end-of-match screen it
  returns to the main menu; on the main menu, press Back twice within 2 seconds to exit (a toast says
  "Press Back again to exit"). Android 13+ Predictive Back (`OnBackInvokedCallback`) is supported.
- When the app goes to the background during a match, the match is paused automatically.
- Bluetooth and USB gamepads are supported through the WebView's Gamepad API.

## Requirements

- JDK 17
- Android SDK build-tools 34 (`aapt2`, `d8`, `zipalign`, `apksigner`) and `android.jar` from platform 34

Set `ANDROID_TOOLS` to a folder containing `jdk-17*`, the build-tools folder and the platform folder, or set
`JAVA_HOME`, `BUILD_TOOLS` and `ANDROID_JAR` individually.

### Build toolchain on the shared build machine (do not delete)

The v2.4.0 release APK and later builds on the shared machine use a toolchain kept under
`/workspace/companion/toolchain/`. That folder sits inside the Companion project folder, but **Phobos
Tournament '99 depends on it**, so disk cleanups must not delete it. It was deleted by mistake on
2026-12-23 and restored the same day from Adoptium and Google (checksums verified).

| Component | Path |
| --- | --- |
| JDK 17 (Temurin 17.0.21+9) | `/workspace/companion/toolchain/jdk/jdk-17.0.21+9` |
| Android SDK build-tools 35.0.0 | `/workspace/companion/toolchain/android-sdk/build-tools/35.0.0` |
| Android platform 34 (`android.jar`) | `/workspace/companion/toolchain/android-sdk/platforms/android-34` |

Build with these paths (about 600 MB in total; no NDK, emulator or system images are needed):

```bash
export JAVA_HOME=/workspace/companion/toolchain/jdk/jdk-17.0.21+9
export PATH="$JAVA_HOME/bin:$PATH"   # apksigner needs java on PATH
export BUILD_TOOLS=/workspace/companion/toolchain/android-sdk/build-tools/35.0.0
export ANDROID_JAR=/workspace/companion/toolchain/android-sdk/platforms/android-34/android.jar
KS_PASS="$(sed -n 's/^password=//p' signing/KEYSTORE_PASSWORD.txt)" VERSION=2.4.0 \
  OUT_DIR=/some/scratch/dir android/build-apk.sh
```

If the folder is missing, restore it from the official downloads: Temurin
`OpenJDK17U-jdk_x64_linux_hotspot_17.0.21_9.tar.gz` (Adoptium), plus
`https://dl.google.com/android/repository/build-tools_r35_linux.zip` and
`https://dl.google.com/android/repository/platform-34-ext7_r03.zip` (Google).
The script's built-in defaults point at `/workspace/lillith-unmod-chat-tools`, which belongs to another
project; pass the variables above instead of relying on the defaults.
Set `OUT_DIR` to a scratch folder when testing so a released APK in `releases/` is not overwritten.

## Build

```bash
# one-time: create a signing key (keep it private and backed up)
keytool -genkeypair -keystore signing/phobos99-release.keystore -alias phobos99 \
  -keyalg RSA -keysize 4096 -validity 10000

KEYSTORE=$PWD/signing/phobos99-release.keystore KS_PASS=<password> VERSION=2.4.2 android/build-apk.sh
```

The signed APK is written to `releases/PhobosTournament99-v<VERSION>.apk`. The script's default `VERSION`
is `2.0.0`, so pass `VERSION=2.4.2` to name the output for the current release.

Keep a private backup of the release keystore and its password (both are excluded from Git). Android only
installs an update over an existing install if it is signed with the same key.

A GitHub Actions workflow ([`.github/workflows/android-apk.yml`](../.github/workflows/android-apk.yml))
builds and verifies a debug-signed APK on pushes and pull requests to `main`.

## Install

Download `PhobosTournament99-v2.4.2.apk` from the
[v2.4.2 release](https://github.com/kokannadian-killa/phobos-tournament-99/releases/tag/v2.4.2), open it on
the phone and allow installs from that source if Android asks. Requires Android 7.0 (API 24) or newer.
v2.4.2 is signed with the same release key as v1.0.0 and earlier v2.x releases, so it upgrades in place.

| Item | Value |
| --- | --- |
| Package | `com.kokannadian.phobos99` |
| Version | `versionName 2.4.2`, `versionCode 8` |
| SDK | `minSdk 24`, `targetSdk 34` |
| Permissions | `VIBRATE` only |
| SHA-256 | `9588e4af50ed31a5bdc85ff237e681f74215175d6a0f9159f743d7ee2d8e3141` |

## License

Copyright (c) 2026 Kaine Mathew Couture. All Rights Reserved. See [LICENSE](../LICENSE).
