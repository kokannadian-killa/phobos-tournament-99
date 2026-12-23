# PHOBOS TOURNAMENT '99

**Version 2.4.2 - 2028-Ready Edition (Online Multiplayer, Matchmaking, 5 Maps, Fighter Customization, EH-i STUDIOS Branding)**

Copyright (c) 2026 Kaine Mathew Couture. All Rights Reserved. Proprietary license; see [LICENSE](LICENSE).

A single-file browser arena shooter that blends Doom-style monsters with Unreal Tournament '99 presentation. Five textured maps, three atmospheric arena variants, local two-player split-screen, six weapons, fighter customization (callsigns, skins, colors, class perks, starting weapons), UT99 mutators, procedural audio, and a save system, all in one HTML file, plus a signed, fully offline Android APK.

- **Repository:** https://github.com/kokannadian-killa/phobos-tournament-99
- **Latest release:** [v2.4.2](https://github.com/kokannadian-killa/phobos-tournament-99/releases/tag/v2.4.2) (`PhobosTournament99-v2.4.2.apk` and `phobos_99_itch_kit.zip`)
- **Hosted matchmaking server:** `wss://phobos99-matchmaker.onrender.com` (Render free plan). The game uses it by default, so online play needs no address typed in.
- **Android package:** `com.kokannadian.phobos99` (Android 7.0 / API 24 and newer)

<p align="center"><img src="docs/screenshots/screenshot-title.png" alt="Title screen with the EH-i STUDIOS badge, LIFECRAFT.WORLD, itch.io and Ko-fi links, map, arena variant, mode, difficulty, gore, and mutator selectors" width="720"></p>

## Table of contents

1. [Overview](#overview)
2. [v2.4.2 highlights](#v242-highlights---hosted-online-server)
   - [v2.4.1 highlights](#v241-highlights---online-multiplayer-fixes)
   - [v2.4.0 highlights](#v240-highlights---gladiator-icon-eh-i-studios-branding-itchio-kit)
   - [v2.3.0 highlights](#v230-highlights--online-multiplayer--matchmaking)
   - [v2.2.0 highlights](#v220-highlights)
   - [v2.1.0 highlights](#v210-highlights)
3. [Maps and arena variants](#maps-and-arena-variants)
4. [Game modes, difficulty, gore, and mutators](#game-modes-difficulty-gore-and-mutators)
5. [Weapons and combat](#weapons-and-combat)
6. [Enemies and pickups](#enemies-and-pickups)
7. [Controls](#controls)
8. [HUD](#hud)
9. [Settings](#settings)
10. [Audio, announcer, and haptics](#audio-announcer-and-haptics)
11. [Progression, saves, records, and medals](#progression-saves-records-and-medals)
12. [Android APK: install and upgrade](#android-apk-install-and-upgrade)
13. [Running in a browser and installing as a PWA](#running-in-a-browser-and-installing-as-a-pwa)
14. [Building the Android APK from source](#building-the-android-apk-from-source)
15. [Tech stack](#tech-stack)
16. [Repository layout](#repository-layout)
17. [Documentation](#documentation)
18. [Known constraints](#known-constraints)
19. [License, third-party attributions, and disclaimer](#license-third-party-attributions-and-disclaimer)

## Overview

Phobos Tournament '99 is an arena FPS played in first person. In solo and co-op you fight waves of Doom-inspired monsters and UT-style bots until you reach the map's frag target; the exit portal then unlocks and you step through it to clear the map. In 2P versus, two players fight each other on a split screen and the first to 10 frags wins.

The whole game is plain HTML, CSS, and JavaScript with Three.js for WebGL rendering. There is no build step, package manager, or asset pipeline for the game itself. The Android app wraps the offline copy of the game in `web/` inside a native full-screen WebView.

## v2.4.2 highlights - Hosted Online Server

- **No address to type:** ONLINE MULTIPLAYER connects automatically to the hosted server `wss://phobos99-matchmaker.onrender.com` (constant `DEFAULT_ONLINE_SERVER` in `index.html` and `web/index.html`). The SERVER field stays editable, and an address you saved earlier is kept.
- **Sleeping free server:** if the hosted server is asleep, the screen says "Waking the server, this can take about a minute. Retrying automatically..." and retries for up to 90 seconds.
- **Upgrade from older versions:** in the Android app and on itch.io or GitHub Pages, the old prefilled `ws://127.0.0.1:8787` saved by v2.4.1 or earlier is ignored in favor of the hosted server. Other saved addresses are kept.
- Android `versionName 2.4.2`, `versionCode 8`, same package and signing key, so it upgrades v2.x in place.

## v2.4.1 highlights - Online Multiplayer Fixes

- **Slot fix after the host leaves:** when the host disconnects during an online match, the remaining player is moved to slot 1 on the server and told its new slot, so the forfeit winner and lobby display are correct. The client applies the new slot in both `index.html` and `web/index.html`.
- **Full Redeemer splash:** the Redeemer (BFG) splash can deal up to 167, but v2.4.0 capped online hits at 150. It now does full damage.
- **Damage limit:** online hits up to 334 are accepted (the largest legitimate hit, 167, with a x2 Damage Amp margin); higher values are rejected.
- **Pickups:** duplicate claims of the same pickup within 14.5 s (pickups respawn after 15 s), unknown pickup types and invalid pickup indexes are rejected. Every pickup type in the game, including ammo and the Damage Amp, is still relayed to the opponent.
- **Quick Match and room codes:** Quick Match players stay in the queue if a room cannot be allocated, and entering the code of the room you are already in returns that room instead of an error.
- **Perk speeds:** server values for Tank (0.92x) and Runner (1.18x) now match the game.
- **Proxy IPs:** `X-Forwarded-For` is only trusted when `TRUST_PROXY=1` and the connection comes from an IP listed in `TRUSTED_PROXY_IPS`.
- Android `versionName 2.4.1`, `versionCode 7`, same package and signing key, so it upgrades v2.x in place. The matchmaking server reports version 2.4.1.

## v2.4.0 highlights - Gladiator Icon, EH-i STUDIOS Branding, itch.io Kit

- **New gladiator visor icon:** the split cyan/molten-amber gladiator helmet is now the Android launcher icon at all 5 densities (mdpi to xxxhdpi, square and round), the browser favicon (embedded WebP), the PWA manifest icons (`web/icons/`), and `docs/screenshots/icon-master.png`.
- **EH-i STUDIOS badge:** "EH-i STUDIOS • BY KAINECOUTURE" appears at the top of the title screen.
- **LIFECRAFT.WORLD buttons** link to https://lifecraft.world from the title screen, pause menu, and end screen. Links open in a new tab in the browser; in the Android app they open in the phone's external browser, and the game stays loaded.
- **itch.io buttons** ("★ EH-i STUDIOS ON ITCH.IO") link to the EH-i STUDIOS itch.io profile, https://eh-istudios.itch.io, from the title screen and the end screen. (No Phobos '99 game page exists on itch.io yet, so the buttons go to the profile.)
- **Ko-fi tips buttons** ("☕ TIP ON KO-FI") link to https://ko-fi.com/ko_kannadian from the title screen, pause menu, and end screen.
- All studio links are controlled from one place, `window.BRAND_LINKS` (`lifecraft`, `itch`, `kofi`) near the end of `index.html` / `web/index.html`. A link whose entry is empty is hidden. In the Android app, all three links open in the phone's external browser.
- **itch.io kit** in [`store/itch/`](store/itch/): `ITCH_IO_LISTING.md` (store setup, pricing suggestions, description), `cover_630x500.png`, `icon_512x512.png`, the self-contained browser build `phobos_99_itch_kit.zip`, and the standalone PC bundle `phobos_99_goty.zip`.
- **Phone landscape fix:** in online matches the temporary "CONNECTED TO ROOM ..." kill-feed message now sits below the top button row on short landscape screens instead of overlapping it.
- **Online server default:** on static hosts such as itch.io or GitHub Pages, the online SERVER field no longer guesses a `wss://` address on the page's own host; enter your matchmaking server address.
- Android `versionName 2.4.0`, `versionCode 6`, same package and signing key, so it upgrades v2.x in place. The online multiplayer protocol and server are unchanged from v2.3.0.

## v2.3.0 highlights — Online Multiplayer & Matchmaking

- **Online Arena (`🌐 ONLINE MULTIPLAYER` on the title screen):** Quick Match queue, Create Room (public or private 4-character room codes), Join by Code, live Room Browser, configurable server address (saved in `localStorage`), live RTT ping display, fighter customization profiles in the lobby, Ready-up, and Rematch.
- **Modes:** Server-authoritative **Online 1v1 Deathmatch** (synced movement, shots, HP/shield, kills, respawns, and frag limit) and host-relayed **Online 2P Co-Op vs Monsters**.
- **Self-Hostable Server (`server/`):** Minimal Node.js + WebSocket server with `/health`, `/api/rooms`, `Dockerfile`, and deployment docs in [`server/README.md`](server/README.md).
- **Offline First:** All 1P Campaign and 2P local split-screen modes still run 100% offline with zero network required.

## v2.2.0 highlights

- **Fighter customization ("Customize Fighters" on the title screen):** separate Player 1 and Player 2 profiles with a callsign (up to 16 characters), armor skin (Marine, Solaris, Spectre, Inferno, Valkyrie), accent/visor color (6 colors), fighter class perk, and starting weapon, with a live preview.
- **Profiles are saved** in `localStorage` (`phobos99_profiles_v1`) and restored on the next launch. Edits are made on a draft, so **Cancel** discards them; **Reset Defaults** restores the selected player's defaults. Saved profiles are validated on load, so damaged or edited data falls back to defaults instead of breaking the game.
- **Customization affects gameplay:**
  - Perks: **Balanced** (100 HP, 50 shield), **Tank** (125 HP, 80 shield, 0.92x speed), **Runner** (85 HP, 35 shield, 1.18x speed), **Gunner** (100 HP, 50 shield, +50% starting ammo). Perk HP/shield also apply on respawn, and medkits no longer reduce a Tank below its perk HP.
  - The chosen starting weapon is equipped at match start (Instagib still forces the Shock Rifle).
  - The P1 skin appears on the HUD status face; skins and accent colors appear on the 2P fighter avatars; the P1 accent colors the ring/dot crosshair and the HUD face frame; kill-feed entries use each player's callsign and accent color.
- **New arena art from the new build:** per-map floor textures (maps 2-5), per-map pillar textures, decorative crates, a blast door, energy cores, a textured exit-portal ring, and scorch marks left by explosions (hidden when gore is Off). The crates are non-solid so they cannot trap players or block routes.
- **Android Back button** now closes the customization screen (discarding unsaved edits) instead of pausing the match behind it.
- Everything from v2.1.0 is kept: 5 maps, 3 variants, UT99 mutators, touch DASH and WPN buttons, settings (volume, quality, haptics, auto-fire), medals, native TTS/haptics bridge, offline Three.js, and PWA.
- Android `versionName 2.2.0`, `versionCode 4`, same package and signing key, so it upgrades v2.1.0 in place.

## v2.1.0 highlights

- **5 completable textured maps:** Phobos Deck '99, Lava Spire, Facing Catwalks, Toxic Foundry, and Astral Citadel.
- **3 arena variants:** Standard, Blood Moon, and Hyper Night lighting and fog modifiers.
- **13 new high-resolution WebP arena textures** bundled offline (deck, lava, void, acid, barrel, jump pad, 4 skyboxes, and 3 new arena wall sets).
- **Startup crash fixed:** a `ReferenceError` (`Cannot access 'TEX_PAD_URI' before initialization`) that stopped the 5-map build from starting.
- **Android wrapper upgraded** (`versionCode 3`): unified `window.PhobosNative` (native `TextToSpeech` announcer and typed `VibrationEffect` haptics) and `window.AndroidBridge` (`vibrate(ms)`) bridges, API 30+ immersive mode, API 33+ Predictive Back, and a double-Back-to-exit toast on the title screen.
- **Fully offline:** the APK bundles local Three.js (`web/vendor/three.min.js`) and declares only the `VIBRATE` permission.
- Carried over from v2.0.0: UT99 Dash/Dodge, coyote time, jump buffering, barrel chain explosions, circle-strafe AI, corner radar, directional hit arcs, floating damage numbers, boss bar, gamepad support, 2P weapon cycling, procedural foley, persistent settings, mutators, per-map records, 7 medals, and PWA support.

<p align="center"><img src="docs/screenshots/screenshot-gameplay.png" alt="Gameplay on Toxic Foundry in landscape with touch controls, radar, and dash meter" width="720"></p>

## Maps and arena variants

| # | Map | Frag target | Hazard | Character |
| --- | --- | --- | --- | --- |
| 1 | Phobos Deck '99 | 12 | Lava | Cyan and orange industrial deck with ramps, lava strips, barrels, and a central portal |
| 2 | Lava Spire | 15 | Lava | Raised central fortress surrounded by a magma moat, reached by ramps |
| 3 | Facing Catwalks | 18 | Void | Blue and violet orbital citadel with opposing catwalks, twin sniper towers, and void gaps |
| 4 | Toxic Foundry | 20 | Acid | Green bio-chemical foundry with acid vats and dual bridge catwalks |
| 5 | Astral Citadel | 24 | Lava | Ancient stone and lava citadel with amber and red accents |

Each map has its own skybox, fog, wall and floor textures, lighting accents, hazard type, and portal location. All five maps are selectable from the start.

**Arena variants** (selected on the title screen; they change atmosphere, not layout):

| Variant | Effect |
| --- | --- |
| Standard | The map's default sky, fog, and lighting |
| Blood Moon | Deep red fog, slightly denser fog, and red ambient light |
| Hyper Night | Near-black blue fog, slightly lighter fog, and blue ambient light |

## Game modes, difficulty, gore, and mutators

### Modes

| Mode | Players | Objective |
| --- | --- | --- |
| 1P Campaign | One | Reach the map frag target, then enter the exit portal. Dying ends the run. |
| 2P Split Co-Op | Two, split screen | Clear the map together on a shared frag counter. A downed player respawns with 100 health and 25 armor. |
| 2P Split Versus | Two, split screen | Deathmatch with no enemies. First player to 10 frags wins; players respawn with 100 health and 50 armor. |

### Difficulty

Difficulty multiplies enemy health and damage.

| Difficulty | Multiplier |
| --- | --- |
| Novice | 0.72 |
| Skilled (default) | 1.0 |
| Masterful | 1.28 |
| GODLIKE | 1.6 |

### Gore intensity

`Off`, `Low`, `High` (default), or `OVERKILL`. Pick it on the title screen or cycle it with the `GORE` button in the top HUD.

### UT99 mutators

Optional and multi-select on the title screen. Active mutators are shown as badges in the HUD.

| Mutator | Effect |
| --- | --- |
| INSTAGIB | Both players start with the Shock Rifle (ASMD) and 999 cells. Hits deal instant-kill damage. Ammo is not consumed and weapon cycling is locked. |
| LOW GRAV | Lower gravity (13.5 instead of 26) and a stronger jump (14.2 instead of 12.2). |
| VAMPIRE | The attacker heals 25% of the damage dealt (at least 2 HP), up to 150 health. |
| TURBO | 1.35x movement speed (21.6 instead of 16.0) and faster fire rate (cooldowns x0.74). |

## Weapons and combat

| Slot | Short name | Ammo | Primary | Alternate |
| --- | --- | --- | --- | --- |
| 1 | IMPT | Infinite fuel | Hitscan impulse shot | Stronger hitscan blast at a slower rate |
| 2 | ENF | Bullets | Hitscan enforcer shot | Same shot at a faster rate |
| 3 | FLAK | Shells | Ten-pellet spread | Flak bomb projectile |
| 4 | 8BAL | Rockets | Rocket projectile with splash | Rocket at a slower rate |
| 5 | ASMD | Cells | Hitscan shock beam | Slow shock orb projectile |
| 6 | REDR | BFG ammo | Heavy projectile with a large blast | Same projectile |

Combat rules:

- **Shock combos:** firing the ASMD beam into an active shock orb detonates it for a large area blast.
- **Headshots:** hits above an enemy's head threshold deal 2.1x damage and count as headshots.
- **Ammo fallback:** if the selected weapon is out of ammo, firing switches back to the infinite IMPT.
- **Explosive barrels:** hitscan shots can hit barrels directly; explosions also damage barrels. A destroyed barrel explodes and can set off nearby barrels in a chain reaction.
- **U-Damage Amp:** a pickup that doubles damage dealt for 15 seconds, shown with a countdown badge.
- **Armor:** absorbs 65% of incoming damage until it runs out.

Movement and AI:

- **UT99 Dash/Dodge:** Left Shift, double-tap W/A/S/D (within 240 ms), gamepad B or L3, or the touch `DASH` button. Includes a HUD cooldown bar, FOV punch, and a dodge whoosh.
- **Coyote time (0.12 s) and jump buffering (0.14 s):** jumps still work just after walking off an edge, and a jump pressed slightly early fires on landing. Works for keyboard, gamepad, and touch.
- **Strafe-roll tilt:** the camera rolls slightly while strafing.
- **Circle-strafe AI:** enemies strafe sideways while closing in, making them harder to track.

## Enemies and pickups

| Enemy | Health | Speed | Damage | Frags | Behavior |
| --- | --- | --- | --- | --- | --- |
| Imp | 68 | 8.8 | 10 | 1 | Approaches and fires a projectile |
| Pinky | 100 | 14.8 | 16 | 1 | Fast approach and projectile attack |
| Cacodemon | 145 | 7.8 | 14 | 1 | Hovers above the floor and fires |
| Cyber-Baron (boss) | 320 | 9.4 | 22 | 2 | Boss-tier health and damage; shows the boss health bar |
| UT bots (Xan Kriegor, Loque, Malcolm, Thundercrash) | 125 | 12.6 | 11 | 1 | Visually distinct, mechanically identical |

Spawn odds are roughly 36% bots, 22% imps, 18% pinkies, 14% cacodemons, and 10% bosses. The active enemy cap is `min(10, 5 + wave)`, and the wave number rises every 7 frags.

| Pickup | Effect |
| --- | --- |
| Medkit | +30 health, up to 100 |
| Mega Health | +60 health, up to 200 |
| Armor | +50 armor, up to 100 |
| Shield | +100 armor, up to 200 |
| Shells / Rockets / Cells / BFG Ammo | +12 shells / +6 rockets / +20 cells / +2 BFG rounds |
| Damage Amp (U-Damage) | Double damage for 15 seconds |

Pickups respawn 15 seconds after collection.

## Controls

### Desktop - Player 1

| Action | Input |
| --- | --- |
| Move | W A S D |
| Aim / look | Mouse (pointer lock in solo; moving or dragging the mouse also aims when pointer lock is unavailable) |
| Turn left / right | Q / E |
| Fire | Left mouse button or F |
| Alternate fire | Right mouse button or R |
| Jump | Space |
| Dash / Dodge | Left Shift, or double-tap W/A/S/D |
| Switch weapon | 1 to 6, mouse wheel, or the weapon rack arrows |
| Toggle radar | C |
| Pause / resume | P or Escape |

### Desktop - Player 2 (split-screen co-op and versus)

| Action | Input |
| --- | --- |
| Move | I J K L or arrow keys |
| Turn left / right | U / O |
| Fire | Enter or / |
| Alternate fire | . (period) |
| Jump | Right Shift |
| Previous / next weapon | N / M |

Player 2 has no dash. In split-screen, Player 2's HUD shows the active weapon.

### Gamepad (HTML5 Gamepad API, USB or Bluetooth)

| Action | Input (standard mapping) |
| --- | --- |
| Move | Left stick |
| Aim / look | Right stick |
| Fire | RT (button 7) |
| Alternate fire | LT (button 6) |
| Jump | A (button 0) |
| Dash / Dodge | B (button 1) or left stick click L3 (button 10) |
| Previous / next weapon | LB (button 4) / RB (button 5) |
| Pause | Start (button 9) |

The game shows a toast when a gamepad connects. The gamepad controls Player 1.

### Mobile touch

Touch controls appear on touch devices or viewports narrower than 860 px.

| Control | Action |
| --- | --- |
| Left virtual joystick | Move |
| Drag on the arena view | Look / aim (multi-touch, independent of the joystick) |
| FIRE | Fire (hold) |
| ALT | Alternate fire (hold) |
| JUMP | Jump (with jump buffering) |
| DASH | Dash / Dodge in the joystick direction |
| WPN | Cycle to the next weapon |
| TILT (top HUD) | Optional tilt-to-aim for yaw; iOS may ask for motion permission |
| Top HUD buttons | SFX, UT BEAT, SAVE, GORE, TILT, RADAR, FS (fullscreen), PAUSE |

The **Auto-Fire** setting makes Player 1 fire automatically when an enemy is near the crosshair (within 65 units).

## HUD

- Health, shield, ammo, and a six-slot weapon rack with previous/next arrows.
- Reactive marine face portrait.
- Map name, frag count and target, wave, and streak.
- Kill feed and announcer banners (FIRST BLOOD, HEADSHOT, HUMILIATION, DOUBLE KILL, MULTI KILL, ULTRA KILL, shock combos, portal unlock).
- Live corner radar / minimap showing arena geometry, pickups, enemies, the boss, the unlocked exit portal, and the player's facing.
- Directional red hit-indicator arcs around the crosshair.
- 3D floating damage numbers (for example `-58`, `-122 CRIT!`, `BARREL -16`).
- Cyber-Baron boss health bar, U-Damage Amp x2 countdown, dash cooldown bar, FPS counter, mutator badges, and exit portal banner.
- Low-health pulsing crimson vignette.
- Player 2 health, shield, frags, and weapon in split-screen.
- Rotate-to-landscape hint on narrow portrait screens.

## Settings

The Pause menu contains a persistent settings panel saved to `localStorage` under `phobos99_settings_v1`.

<p align="center"><img src="docs/screenshots/screenshot-paused.png" alt="Pause menu with the persistent settings panel" width="720"></p>

| Setting | Range / options | Default |
| --- | --- | --- |
| FOV | 70 to 110 degrees | 78 |
| Aim Sensitivity | 0.4x to 2.5x | 1.0x |
| Invert Y | On / Off | Off |
| Damage Numbers | On / Off | On |
| Camera Shake | Off / Normal / High | Normal |
| Crosshair | Ring / Dot / Cross / Bracket | Ring |
| Minimap | On / Off | On |
| FPS Counter | On / Off | Off |
| Master Volume | 0% to 100% (steps of 5) | 100% |
| Graphics Quality | Low / Med / High / Ultra (pixel-ratio scaling) | High |
| Haptics | On / Off | On |
| Auto-Fire | On / Off (touch auto-fire assist) | Off |

The pause menu also offers Resume, Save Progress, Restart Map, and Main Menu.

## Audio, announcer, and haptics

- **Music:** synthesized UT99-style breakbeat soundtrack (Web Audio API), toggled with `UT BEAT`.
- **Sound effects:** synthesized weapon, impact, explosion, and pickup sounds, toggled with `SFX`.
- **Procedural foley:** speed-scaled footsteps, landing thuds, dodge whoosh, weapon-switch click, shield-break crunch, and low-health heartbeat.
- **Announcer:** in browsers, voice lines use the Web Speech API. Inside the Android app they are routed to the native Android `TextToSpeech` engine through `window.PhobosNative`, so the announcer works offline in the Android WebView.
- **Haptics:** the Android app uses `VibrationEffect` haptics; browsers use `navigator.vibrate` where supported. All haptics respect the Haptics setting.

## Progression, saves, records, and medals

### Exit portal

Reaching the map frag target unlocks the exit portal (it turns green and a beacon appears). Entering it clears the map and opens the end-of-match summary with total frags, best streak, headshots, shock combos, map progress, time, medals, and the map record. From there you can go to the next map or the main menu. Clearing Astral Citadel, the fifth map, ends the campaign with ALL 5 MAPS CONQUERED!

### Save and load

Use the `SAVE` button in the top bar or `SAVE PROGRESS` in the pause menu. Saves use `localStorage` key `phobos99_save_v3` and store map, mode, difficulty, frags, wave, streaks, headshots, shock combos, elapsed time, and each player's health, armor, weapon, ammo, and frags. `CONTINUE SAVED GAME` on the title screen loads it. Player positions, enemies, projectiles, and pickup timers are not restored. Saves are per browser/app and per origin.

### Per-map records

When a map is cleared faster than the stored best time for that map (or for the first time), the clear time and that run's frag count are stored under `phobos99_records_v1`. The end screen shows the map record as MAP BEST: <time> and <frags> FRAGS.

### Post-match medals

| Medal | How to earn |
| --- | --- |
| FIRST BLOOD | Get the match's first kill (awarded on a regular kill that is not a headshot or impulse kill) |
| HEADHUNTER | 3 or more headshots in the match |
| SHOCK MASTER | 1 or more shock combos |
| GORE GOD | Gore set to OVERKILL and 10 or more frags |
| SPEEDRUNNER | Clear the map in under 90 seconds |
| IRON WILL | Clear the map with Player 1 at 60 or more health |
| PORTAL MASTER | Clear the map through the exit portal |

## Android APK: install and upgrade

| Item | Value |
| --- | --- |
| Release | [v2.4.2](https://github.com/kokannadian-killa/phobos-tournament-99/releases/tag/v2.4.2) |
| File | [`PhobosTournament99-v2.4.2.apk`](https://github.com/kokannadian-killa/phobos-tournament-99/releases/download/v2.4.2/PhobosTournament99-v2.4.2.apk) |
| Size | 2,463,458 bytes (about 2.5 MB; larger mainly because of the detailed gladiator launcher icons) |
| Package | `com.kokannadian.phobos99` |
| Version | `versionName 2.4.2`, `versionCode 8` |
| SDK | `minSdk 24` (Android 7.0), `targetSdk 34` |
| Permissions | `VIBRATE`, `INTERNET`, `ACCESS_NETWORK_STATE` (internet is used only for online multiplayer and for opening the LIFECRAFT.WORLD, itch.io and Ko-fi links in the browser; offline play needs no connection) |
| Orientation | Landscape (`sensorLandscape`), immersive full-screen |
| SHA-256 | `9588e4af50ed31a5bdc85ff237e681f74215175d6a0f9159f743d7ee2d8e3141` |

**Install**

1. On the phone, download `PhobosTournament99-v2.4.2.apk` from the release page.
2. Open the downloaded file. If Android asks, allow installs from that source (browser or file manager).
3. Tap Install, then open **PHOBOS TOURNAMENT '99** from the launcher. Turn the phone sideways; the game is landscape only.

**Upgrade from v1.0.0 or any v2.x release:** v2.4.2 is signed with the same release key, so installing it over the older version upgrades in place and keeps saved progress. If Android reports a signature conflict, the installed copy was signed with a different key; uninstall it first (this removes its saves).

**Verify the download (optional):**

```bash
sha256sum PhobosTournament99-v2.4.2.apk
# expected: 9588e4af50ed31a5bdc85ff237e681f74215175d6a0f9159f743d7ee2d8e3141
```

**Back button in the app:** during a match it pauses; on the pause screen it resumes; on the end-of-match screen it returns to the main menu; on the main menu, press Back twice within 2 seconds to exit. If the fighter customization screen is open, Back closes it without saving. The match pauses automatically when the app goes to the background. Bluetooth and USB gamepads work in the app.

## Running in a browser and installing as a PWA

**Desktop version (`index.html` at the repo root):** open it in a modern browser. It loads local Three.js from `web/vendor/three.min.js` and falls back to the cdnjs CDN copy if that file is missing.

**Offline mobile build (`web/index.html`):** the copy bundled in the APK, using only local Three.js.

A local server avoids restrictions some browsers place on local files:

```bash
python3 -m http.server 8080
```

Then open `http://localhost:8080/` (desktop) or `http://localhost:8080/web/` (offline mobile build).

**PWA:** `web/` includes `manifest.webmanifest` and a service worker (`sw.js`, cache `phobos99-v2.4.2`) that caches the game and Three.js for offline play. Serve `web/` over HTTPS or localhost, open it in Chrome or another PWA-capable browser, and use **Install app** / **Add to Home screen**. Service workers do not run from `file://` URLs.

## Building the Android APK from source

The wrapper builds without Gradle.

Requirements:

- JDK 17
- Android SDK build-tools 34 (`aapt2`, `d8`, `zipalign`, `apksigner`) and `android.jar` from platform 34

Set `ANDROID_TOOLS` to a folder containing `jdk-17*`, the build-tools folder, and the platform folder, or set `JAVA_HOME`, `BUILD_TOOLS`, and `ANDROID_JAR` individually.

```bash
# one-time: create a signing key (keep it private and backed up)
keytool -genkeypair -keystore signing/phobos99-release.keystore -alias phobos99 \
  -keyalg RSA -keysize 4096 -validity 10000

KEYSTORE=$PWD/signing/phobos99-release.keystore KS_PASS=<password> VERSION=2.4.2 android/build-apk.sh
```

The script copies `web/` into the APK assets, compiles, aligns, signs (v1/v2/v3), verifies, and writes `releases/PhobosTournament99-v<VERSION>.apk`. The script's default `VERSION` is `2.0.0`, so pass `VERSION=2.4.2` for the current release.

**Keystore backup warning:** the release keystore (`signing/phobos99-release.keystore`) and its password are excluded from Git. Keep a private backup. Android only installs an update over an existing install if it is signed with the same key; losing the key means future builds cannot upgrade existing installs.

**GitHub Actions:** `.github/workflows/android-apk.yml` runs on pushes and pull requests to `main`. It checks that the offline web bundle and local Three.js are present and that the bundle has no CDN reference, builds a debug-signed APK with a temporary CI key, and uploads it as the `PhobosTournament99-ci-apk` artifact. CI builds are not signed with the release key.

See [android/README.md](android/README.md) for wrapper details.

## Tech stack

- HTML, CSS, and vanilla JavaScript in one file per build.
- Three.js r128 for WebGL rendering (bundled locally).
- Canvas 2D for procedural textures, sprites, and the weapon overlay; WebP art assets embedded in the HTML.
- Web Audio API for synthesized music, sound effects, and foley.
- Web Speech API (browser) and native Android `TextToSpeech` (app) for announcer lines.
- `localStorage` for saves, settings, and records.
- Pointer Lock, Device Orientation, touch events, and the Gamepad API for input.
- Service worker and web manifest for offline PWA use.
- Native Android WebView wrapper in Java (no AndroidX, no Gradle).

## Repository layout

```
.
|-- index.html                  Desktop browser build of the game
|-- README.md                   This file
|-- README.txt                  Plain-text version of this README
|-- LICENSE                     All Rights Reserved - Proprietary License, Copyright (c) 2026 Kaine Mathew Couture
|-- CHANGELOG.md                Version history
|-- CONTRIBUTING.md             Contribution guidance
|-- DISCLAIMER.md               Trademark, copyright, and third-party notice
|-- store/itch/                 itch.io listing, cover, icon, browser build and PC bundle zips
|-- server/                     Self-hostable online matchmaking server (Node.js + WebSocket)
|-- docs/
|   |-- ARCHITECTURE.md         Rendering, state, and system design
|   |-- CONTROLS.md             Keyboard, mouse, touch, and tilt reference
|   |-- DEVELOPMENT.md          Local workflow, tuning, and extension guide
|   |-- GAMEPLAY.md             Modes, maps, enemies, weapons, and scoring
|   +-- screenshots/            Title, gameplay, pause screenshots and icon master
|-- web/                        Offline mobile build bundled by the Android app
|   |-- index.html
|   |-- manifest.webmanifest    PWA manifest
|   |-- sw.js                   PWA service worker
|   +-- vendor/three.min.js     Three.js r128 (MIT)
|-- android/                    Android WebView wrapper and no-Gradle build script
|   |-- AndroidManifest.xml
|   |-- build-apk.sh
|   |-- README.md
|   |-- res/
|   +-- src/com/kokannadian/phobos99/MainActivity.java
+-- .github/
    |-- workflows/android-apk.yml   CI build and verification of the APK
    |-- ISSUE_TEMPLATE/
    +-- PULL_REQUEST_TEMPLATE.md
```

The `releases/`, `signing/`, and `originals/` folders are local working folders and are excluded from Git by `.gitignore`. Release APKs are published on the GitHub Releases page.

## Documentation

- [Gameplay guide](docs/GAMEPLAY.md): modes, maps, enemies, weapons, pickups, scoring, saves.
- [Controls reference](docs/CONTROLS.md): keyboard, mouse, touch, and tilt bindings.
- [Architecture](docs/ARCHITECTURE.md): how the single-file game is organized and rendered.
- [Development guide](docs/DEVELOPMENT.md): running locally, tuning values, adding content, testing.
- [Changelog](CHANGELOG.md): version history.

Note: some files under `docs/` were written for the original three-map build and do not yet describe every v2.x feature (5 maps, customization, online multiplayer); this README reflects v2.4.0.

## Known constraints

- Pointer lock behavior varies by browser; moving or dragging the mouse also aims when pointer lock is unavailable.
- Browser speech-synthesis voices depend on the operating system and browser.
- iOS may require an explicit permission prompt before tilt controls work.
- Save data, settings, and records are per browser or app and per origin. Clearing site data or app storage removes them.
- Local split-screen is designed for keyboard and mouse; touch controls drive Player 1.
- There is no online multiplayer.

## License, third-party attributions, and disclaimer

**Copyright (c) 2026 Kaine Mathew Couture. All rights reserved.**

**License:** [All Rights Reserved - Proprietary License](LICENSE)

All original source code, scripts, assets, user interface, audio, and documentation in this project are the proprietary property of Kaine Mathew Couture. They may not be copied, modified, distributed, sublicensed, or used, commercially or non-commercially, without prior written permission from Kaine Mathew Couture. Downloading and playing the official Android APK for personal, non-commercial use is permitted.

Earlier versions of this repository were published with an MIT License notice. Replacing it does not revoke permissions the MIT License granted for copies obtained while it applied to them.

**Third-party software:** Three.js r128 (`web/vendor/three.min.js`), Copyright 2010-2021 Three.js Authors, MIT License.

**Disclaimer:** This is a fan-made tribute. Doom and Unreal Tournament are trademarks of their respective owners. The project uses original procedural art and synthesized audio and is not affiliated with or endorsed by id Software, Bethesda, Epic Games, or Digital Extremes. Nothing in this repository grants rights to Doom, Unreal Tournament, or other third-party intellectual property. See [DISCLAIMER.md](DISCLAIMER.md).
