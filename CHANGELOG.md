# Changelog

All notable changes to this project are documented here.

## [Unreleased] - Documentation and licensing

### Changed

- **License:** Replaced the MIT License with an **All Rights Reserved - Proprietary License**, Copyright (c) 2026 Kaine Mathew Couture. The bundled Three.js r128 MIT attribution and the trademark disclaimer are kept.
- **Documentation:** Added a detailed README.md and a plain-text README.txt for v2.1.0, updated DISCLAIMER.md to the proprietary license, and updated android/README.md for v2.1.0 (VIBRATE permission only, offline native TextToSpeech and haptics bridge, PhobosTournament99-v2.1.0.apk).
- **`.gitignore`:** Hardened to ignore OS and editor junk, `.env` and secret files, signing keys and keystores (`signing/`, `*.keystore`, `*.jks`, `*.p12`, `*.pem`, `*.key`, password files), Android/Gradle build intermediates and outputs (`android/apkbuild/`, `.gradle/`, `*.apk`, `*.aab`, `*.idsig`), `releases/`, `originals/`, and logs/temp files.

## [2.1.0] - 2026-12-17

### Added

- **5 Completable Textured Maps**: Added **4. Toxic Foundry** (20 Frags, bio-chemical acid vats & dual bridge catwalks) and **5. Astral Citadel** (24 Frags, ancient stone/lava citadel) alongside Phobos Deck '99, Lava Spire, and Facing Catwalks.
- **3 Arena Variants**: `Standard`, `Blood Moon`, and `Hyper Night` atmospheric lighting/fog modifiers selectable on the Title Screen.
- **13 New High-Resolution WebP Arena Textures**: Custom deck, lava, void, acid, barrel, jump pad, 4 skyboxes, and 3 new arena wall sets bundled offline.
- **Upgraded Android Wrapper (`v2.1.0`, `versionCode=3`)**: Unified `window.PhobosNative` (native Android `TextToSpeech` + typed `VibrationEffect` haptics) and `window.AndroidBridge` (`vibrate(ms)`), API 30+ `WindowInsetsController` immersive mode, hardware-accelerated WebView with `setOffscreenPreRaster(true)`, API 33+ Predictive Back, and double-Back-to-exit toast on the Title Screen.

### Fixed

- **Critical startup crash (TDZ `ReferenceError`)**: Fixed `Cannot access 'TEX_PAD_URI' before initialization` (and `TEX_BARREL_URI` / `artLoader`) caused by `texPad`/`texBarrel` being evaluated before their URI constants and `artLoader` were declared.
- **Android Java compile syntax error**: Fixed unescaped double quotes (`""title""`) in the incoming `MainActivity.java` back-button handler.
- **5-Map UI & state consistency**: Fixed remaining hardcoded 3-map labels (`1/3` -> `1/5`, `three distinct` -> `five distinct`, `unlockedMaps` array length 3 -> 5).
- **Settings Haptics gating**: Wired `haptic(ms)` to respect the Pause menu Haptics toggle.
- **Offline Three.js & Zero 404s**: Switched `web/index.html` from CDN Three.js to local `vendor/three.min.js` and added inline favicon so both mobile and desktop run with zero console errors.

## [2.0.0] - 2026-12-17

### Added

- **Movement, Gunplay & Combat Feel**:
  - UT99 Dash / Dodge (`Left Shift`, double-tap `WASD`, gamepad `B`/`L3`, or mobile `DASH` button) with HUD cooldown bar, FOV punch, and dash whoosh audio.
  - Coyote time (0.12s), jump buffering (0.14s) for keyboard, gamepad, and touch, and camera strafe-roll tilt.
  - Direct hitscan barrel detonation (bullets, flak, hammer, and Shock Rifle trigger chain-reaction explosions).
  - Enemy circle-strafe flanking AI.
- **Modern HUD & Tactical Clarity**:
  - Live Corner Radar / Minimap (`C` key or top HUD `RADAR` toggle) plotting arena geometry, pickups, enemies, pulsing gold bosses, unlocked Exit Portal, and player facing cone.
  - Directional red hit-indicator arcs around the crosshair.
  - 3D-projected floating damage numbers (`-58`, `-122 CRIT!`, `BARREL -16`).
  - Cyber-Baron Boss Health Bar, live U-Damage Amp ×2 countdown badge, low-HP pulsing crimson vignette, and FPS counter toggle.
  - High-resolution custom WebP art assets (title backdrop, Doom/UT99 enemy sprites, arena wall/floor/pillar/blood textures, weapon viewmodels, and marine face portrait) + Gore Intensity selector (`Off` / `Low` / `High` / `OVERKILL`).
- **Controls, Audio Foley & 2028 Settings**:
  - Full HTML5 Gamepad support (dual-stick move/aim, RT/LT fire/alt, A jump, B/L3 dodge, LB/RB weapon cycle, Start pause) for desktop and Android Bluetooth controllers.
  - 2P Split-Screen weapon cycling for Player 2 (`N` / `M`) with active weapon shown on P2's HUD.
  - Procedural non-music foley audio: speed-scaled footsteps, landing thuds, dodge whoosh, weapon-switch click, shield-break crunch, and low-HP heartbeat.
  - Persistent Settings panel inside Pause (saved to `localStorage`): FOV (70°–110°), Aim Sensitivity (0.4×–2.5×), Invert Y, Damage Numbers, Camera Shake (Off/Norm/High), Crosshair Style (Ring/Dot/Cross/Bracket), Minimap, FPS Counter, Master Volume, Graphics Quality (Low/Med/High/Ultra pixel-ratio scaling), Haptics, and Touch Auto-Fire Assist.
  - Fullscreen (`FS`) toggle, Screen Wake Lock, and portrait rotate-to-landscape hint.
  - Upgraded mobile touch layout with dedicated `DASH` and `WPN` buttons alongside `JUMP`, `ALT`, and `FIRE`.
- **UT99 Mutators & Progression**:
  - Multi-select offline UT99 Mutators on Title Screen: `INSTAGIB`, `LOW GRAV`, `VAMPIRE`, and `TURBO`.
  - Per-map Best Time & Best Frags persisted in `localStorage`.
  - Post-match Medals: `FIRST BLOOD`, `HEADHUNTER`, `SHOCK MASTER`, `GORE GOD`, `SPEEDRUNNER`, `IRON WILL`, and `PORTAL MASTER`.
- **Native Android Wrapper & Web Platform Readiness**:
  - `window.PhobosNative` Android bridge adding native `TextToSpeech` Unreal-style announcer voice lines (working offline inside Android WebView) and `VibrationEffect` tactile haptics (`VIBRATE` permission only — still zero network permissions).
  - Android 13+/14+ Predictive Back (`OnBackInvokedCallback`) and Bluetooth gamepad config-change handling.
  - Offline PWA manifest (`web/manifest.webmanifest`) and service worker (`web/sw.js`).
  - GitHub Actions CI workflow (`.github/workflows/android-apk.yml`) to automatically build and verify the APK on pushes and PRs.

## [1.0.0] - 2026-12-17

### Added

- Initial repository import of the single-file game.
- Offline Android WebView wrapper (`com.kokannadian.phobos99`) and signed release APK (`PhobosTournament99-v1.0.0.apk`).
- Three playable maps: Phobos Deck '99, Lava Spire, and Facing Catwalks.
- Solo campaign, two-player split-screen co-op, and two-player split-screen versus.
- Six weapons with primary and alternate fire, including shock combos.
- Synthesized breakbeat audio, weapon sounds, local storage save/continue, and touch/tilt controls.
