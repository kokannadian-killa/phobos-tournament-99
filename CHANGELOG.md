# Changelog

All notable changes to this project are documented here.

## [Unreleased]

### Changed

- **License:** Replaced the MIT License with an **All Rights Reserved - Proprietary License**, Copyright (c) 2026 Kaine Mathew Couture. The bundled Three.js r128 MIT attribution and the trademark disclaimer are kept.
- **Documentation:** Added a detailed README.md and a plain-text README.txt for v2.1.0, updated DISCLAIMER.md to the proprietary license, and updated android/README.md for v2.1.0 (VIBRATE permission only, offline native TextToSpeech and haptics bridge, PhobosTournament99-v2.1.0.apk).
- **`.gitignore`:** Hardened to ignore OS and editor junk, `.env` and secret files, signing keys and keystores (`signing/`, `*.keystore`, `*.jks`, `*.p12`, `*.pem`, `*.key`, password files), Android/Gradle build intermediates and outputs (`android/apkbuild/`, `.gradle/`, `*.apk`, `*.aab`, `*.idsig`), `releases/`, `originals/`, and logs/temp files.

## [2.4.2] - 2026-12-23

Hosted online play: the game now connects to the hosted matchmaking server by itself.

### Added

- **Hosted server:** the matchmaking server runs on Render's free plan at `https://phobos99-matchmaker.onrender.com` (`wss://phobos99-matchmaker.onrender.com`). It is set as the default server in one constant, `DEFAULT_ONLINE_SERVER`, in `index.html` and `web/index.html`.
- **Automatic connect:** opening ONLINE MULTIPLAYER connects to the chosen server, so players do not have to type an address or press CONNECT.
- **Waking a sleeping server:** a free Render server sleeps after 15 idle minutes and takes about a minute to wake. If the hosted server does not answer within 3 seconds, the online screen shows "Waking the server, this can take about a minute. Retrying automatically..." and keeps retrying for up to 90 seconds instead of showing an error.

### Changed

- **Saved addresses:** an address the player saved is still used, and the SERVER field stays editable for people who host their own server. In the Android app and on static hosts (itch.io, GitHub Pages), the old prefilled default `ws://127.0.0.1:8787` saved by v2.4.1 or earlier is treated as not saved, so those players move to the hosted server. Any other saved address is kept.
- **Render setting:** `MAX_PER_IP=200` on the hosted server, because players reach it through Render's proxy and can share one counted IP.
- **Versions:** Android `versionName 2.4.2`, `versionCode 8`; server `VERSION` 2.4.2; page titles and service worker cache `phobos99-v2.4.2`.
- **Release files:** v2.4.2 attaches `PhobosTournament99-v2.4.2.apk` and `phobos_99_itch_kit.zip`.

## [2.4.1] - 2026-12-23

Online multiplayer fixes for the matchmaking server and the online client (pull request #1, corrected before release).

### Fixed

- **Host disconnect slot and winner:** when the host leaves during an online match, the remaining player (previously slot 2) is moved to slot 1 together with its ready, rematch and combat state, and the `room_update` tells the client its new slot. The client applies that slot in both `index.html` and `web/index.html`. The forfeit winner is now reported as slot 1 (v2.4.0 reported slot 2).
- **Redeemer splash damage:** v2.4.0 capped every online hit at 150, which cut the Redeemer (BFG) splash from up to 167 down to 150. The full splash is now applied.
- **Quick-match queue:** players are only removed from the queue after a room is successfully allocated.
- **Duplicate join:** joining the room you are already in returns the current room instead of an error.

### Changed

- **Pickup validation:** a pickup claim is relayed to the opponent only once per pickup within 14.5 s (pickups respawn after 15 s), so duplicate claims are ignored. Unknown pickup types and indexes outside the 11 pickups the game places (0-10) are rejected. All pickup types the game uses, including ammo and the Damage Amp, are still relayed, and locks are cleared when a match starts.
- **Damage limit:** hits up to 334 are accepted in full. That is the largest legitimate hit, the Redeemer splash of 167, with a x2 Damage Amp margin. Values above 334 are rejected instead of being reduced to 150.
- **Perk speeds:** server values for Tank (0.92) and Runner (1.18) now match the game.
- **Proxy IPs:** `X-Forwarded-For` is only used when `TRUST_PROXY=1` and the socket IP is listed in `TRUSTED_PROXY_IPS`.
- **Versions:** Android `versionName 2.4.1`, `versionCode 7`; server `VERSION` 2.4.1 (was 2.3.0); page titles and service worker cache `phobos99-v2.4.1`.

## [2.4.0] - 2026-12-23

### Added

- **Gladiator visor icon:** split cyan/molten-amber gladiator helmet as the Android launcher icon at all 5 densities (mdpi to xxxhdpi, square and round), the browser favicon (embedded WebP), the PWA manifest icons (`web/icons/`), and `docs/screenshots/icon-master.png`.
- **EH-i STUDIOS badge:** "EH-i STUDIOS • BY KAINECOUTURE" at the top of the title screen.
- **Studio links** on the title, pause and end screens, controlled from one place, `window.BRAND_LINKS` near the end of `index.html` / `web/index.html`:
  - LIFECRAFT.WORLD buttons link to https://lifecraft.world from the title screen, pause menu and end screen.
  - "★ EH-i STUDIOS ON ITCH.IO" buttons link to the EH-i STUDIOS itch.io profile, https://eh-istudios.itch.io, from the title and end screens. No Phobos '99 game page exists on itch.io yet, so the buttons go to the profile.
  - "☕ TIP ON KO-FI" buttons link to https://ko-fi.com/ko_kannadian from the title screen, pause menu and end screen.
  - Links open in a new tab in the browser. In the Android app they open in the phone's external browser.
- **itch.io kit** in `store/itch/`: `ITCH_IO_LISTING.md`, `cover_630x500.png`, `icon_512x512.png`, plus the browser build `phobos_99_itch_kit.zip` and the standalone PC bundle `phobos_99_goty.zip` attached to the release.

### Changed

- **Android wrapper (`versionName 2.4.0`, `versionCode 6`):** `target="_blank"` links (multiple windows enabled, handled in `onCreateWindow`) and any other navigation away from the bundled game (`shouldOverrideUrlLoading`) open http/https links in the external browser. Local asset loading and online WebSocket play are unchanged. Same package and signing key.
- **Online server default:** on static hosts such as itch.io or GitHub Pages, the online SERVER field no longer guesses a `wss://` address on the page's own host.
- **Service Worker:** cache version bumped to `phobos99-v2.4.0`.

### Fixed

- **Phone landscape:** in online matches the temporary "CONNECTED TO ROOM ..." kill-feed message now sits below the top button row on short landscape screens instead of overlapping it.

## [2.3.0] - 2026-12-17

### Added

- **Hosted Online Multiplayer & Matchmaking UI** (`🌐 ONLINE MULTIPLAYER` on the title screen):
  - **Quick Match** queue for `1v1 Deathmatch` and `2P Co-Op vs Monsters`.
  - **Create Room** (public or private) with short 4-character room codes (e.g. `A7K4`), selectable map (1–5), arena variant, and frag limit (5/10/15).
  - **Join by Code** and live **Room Browser** with one-click join and refresh.
  - **Configurable Server Address** saved in `localStorage`, live connection status + RTT ping indicator (`ms`), and clear error banners when a server is unreachable or a room code is invalid.
  - **Online Lobby** showing both fighters' customized callsigns, armor skins, accent colors, perks, Ready-up status, and copyable room code.
  - **Real-Time Online Gameplay**: fullscreen 1st-person view with interpolated remote opponent avatar + floating callsign nameplate, synced shots/beams/projectiles, server-authoritative HP/shield/damage/kills/respawns/win detection in 1v1 DM, host-relayed enemy sync in 2P Co-Op, live HUD score & ping pill, Rematch voting, and clean disconnect handling.
- **Self-Hostable Matchmaking & Relay Server** (`server/`):
  - Lightweight Node.js + `ws` server (`server/server.js`) with `GET /health` and `GET /api/rooms`, heartbeat timeouts, payload caps, input sanitization, and per-client rate limiting.
  - Production `server/Dockerfile` and `server/README.md` with deployment guides for Render, Railway, Fly.io, Docker, and self-hosting behind Caddy/Nginx.

### Changed

- **Android wrapper (`v2.3.0`, `versionCode` 5):** Added `INTERNET` and `ACCESS_NETWORK_STATE` permissions alongside `VIBRATE`, added `network_security_config.xml` enforcing TLS (`wss://` / `https://`) by default while permitting loopback (`localhost` / `127.0.0.1`) for local testing, allowed non-asset server traffic in `LocalAssetClient`, and wired the Android Back button to close the Online Arena modal.
- **Service Worker:** Bumped cache version to `phobos99-v2.3.0`. All offline single-player and local 2P split-screen modes remain 100% functional without a network connection.

## [2.2.0] - 2026-12-17

### Added

- **Fighter customization** (from the new Phobos zips), merged into the v2.1.0 build: "CUSTOMIZE FIGHTERS" on the title screen opens an Armory & Skins editor with Player 1 / Player 2 tabs, callsign, armor skin (Marine, Solaris, Spectre, Inferno, Valkyrie), accent/visor color, starting weapon, fighter class perk (Balanced, Tank, Runner, Gunner), live preview, Save & Close, Reset Defaults, and Cancel.
- Profiles persist in `localStorage` under `phobos99_profiles_v1` and are validated on load.
- Perks change starting HP, shield, movement speed, and starting ammo, and apply again on respawn. The chosen starting weapon is equipped at match start (Instagib still overrides it).
- Skins and accents show on the HUD status face, the 2P fighter avatars, the ring/dot crosshair, and the face frame; kill-feed entries show each player's callsign in their accent color.
- **New arena art** from the new build: per-map floor textures (maps 2-5), per-map pillar textures, decorative crates, blast door and energy cores, textured exit-portal ring, and explosion scorch marks (hidden when gore is Off).
- Title screen summary line showing each player's callsign, perk, and P1 starting weapon.

### Changed

- Android `versionName 2.2.0`, `versionCode 4`; same package `com.kokannadian.phobos99` and same release signing key, so it upgrades v2.1.0 in place.
- Android Back button closes the customization screen (discarding unsaved edits); auto-pause on background ignores it while open.
- PWA service worker cache bumped to `phobos99-v2.2.0`.
- Medkits no longer lower HP when a Tank is above 100 HP; mega health never lowers HP.
- Decorative crates are non-solid so they cannot trap players or block routes.

### Fixed

- The new zips' `index.html` still had the `texPad` / `TEX_PAD_URI` temporal-dead-zone startup crash, loaded Three.js from the CDN, and dropped the v2.1.0 mutators, touch DASH/WPN buttons, volume/quality/haptics/auto-fire settings, native TTS bridge, and PWA support. The new content was merged into v2.1.0 instead of replacing it, so none of these returned.
- The new zips' customization edited the live profile directly, so closing without saving kept the unsaved changes; editing now happens on a draft and Cancel discards it.
- Space and arrow keys typed in the callsign field were swallowed by the game's key handler.
- The new zips' Android project used package `com.phobos99.game` (would install as a separate app), requested the INTERNET permission, and had unescaped quotes in `MainActivity.java`. It was not used; the existing `com.kokannadian.phobos99` wrapper was kept. Its other wrapper changes (target SDK 35, dark theme, edge-to-edge) were already matched or not needed, and SDK 35 is not installed in the build environment.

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
