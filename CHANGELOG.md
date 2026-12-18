# Changelog

All notable changes to this project are documented here.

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
