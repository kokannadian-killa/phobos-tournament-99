# Android app

A small native Android wrapper (one Java activity, no AndroidX, no Gradle) that runs the game offline
inside a full-screen WebView.

## How it works

- The game files in [`../web`](../web) are packaged into `assets/www/` inside the APK.
- `MainActivity` serves them to the WebView from the fixed secure origin
  `https://appassets.androidplatform.net/` by intercepting requests. Nothing is loaded from the network,
  and the app declares **no permissions** (not even INTERNET). Using an https origin keeps WebGL and
  `localStorage` (save games) working like a normal web page.
- Landscape only (`sensorLandscape`), immersive full-screen (hides status and navigation bars, draws into
  the display cutout on Android 9+), screen kept awake while playing.
- JavaScript, DOM storage and audio without a user gesture are enabled; zoom and long-press selection are off.
- **Back button:** during a match it pauses; on the pause screen it resumes; on the end-of-match screen it
  returns to the main menu; on the main menu it exits the app.
- When the app goes to the background during a match, the match is paused automatically.

## Requirements

- JDK 17
- Android SDK build-tools 34 (`aapt2`, `d8`, `zipalign`, `apksigner`) and `android.jar` from platform 34

Set `ANDROID_TOOLS` to a folder containing `jdk-17*`, the build-tools folder and the platform folder, or set
`JAVA_HOME`, `BUILD_TOOLS` and `ANDROID_JAR` individually.

## Build

```bash
# one-time: create a signing key (keep it private and backed up)
keytool -genkeypair -keystore signing/phobos99-release.keystore -alias phobos99 \
  -keyalg RSA -keysize 4096 -validity 10000

KEYSTORE=$PWD/signing/phobos99-release.keystore KS_PASS=<password> android/build-apk.sh
```

The signed APK is written to `releases/PhobosTournament99-v1.0.0.apk`.

## Install

Download the APK from the GitHub Releases page, open it on the phone and allow installs from that source
if Android asks. Requires Android 7.0 (API 24) or newer.

Package: `com.kokannadian.phobos99`
