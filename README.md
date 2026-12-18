# PHOBOS TOURNAMENT '99

A single-file browser arena shooter that blends Doom-style monsters with Unreal Tournament '99 presentation. Five textured maps, local two-player split-screen, six weapons, procedural audio, and a save system, all in one HTML file.

The entire game ships as `index.html`. There is no build step, package manager, or asset pipeline.

## Highlights

- Five hand-built arenas (plus 3 atmospheric Arena Variants: Standard, Blood Moon, Hyper Night) with distinct layouts, palettes, hazards, and frag targets.
- 1P campaign, 2P split-screen co-op, and 2P split-screen versus.
- Six weapons with primary and alternate fire, including shock combos and explosive splash damage.
- Doom-inspired enemies plus UT-style bot opponents and a Cyber-Baron boss.
- Procedurally generated textures and sprites. No external art assets.
- Synthesized breakbeat soundtrack, weapon audio, and speech-synthesis announcer.
- Full HUD with health, armor, ammo, weapon rack, kill feed, hit markers, and a reactive face.
- Exit portal progression: reach the frag target, then enter the portal to clear the map.
- Save and continue through browser local storage.
- Touch controls, optional phone tilt-to-aim, and safe-area-aware layout for mobile.
- UT99 Dash/Dodge, coyote time, jump buffering, strafe-roll tilt, direct hitscan barrel detonation, and circle-strafe flanking AI.
- Live Corner Radar/Minimap, directional hit indicators, 3D floating damage numbers, Cyber-Baron boss bar, U-Damage Amp timer, and FPS counter.
- Offline UT99 Mutators (`INSTAGIB`, `LOW GRAV`, `VAMPIRE`, `TURBO`), per-map Best Time/Frags records, and 7 post-match Medals.
- Persistent Settings panel (FOV, sensitivity, Invert Y, crosshair style, camera shake, quality preset, master volume, haptics, auto-fire) + offline PWA support.
- Native Android APK (`v2.1.0`) with offline Three.js, native `TextToSpeech` announcer, `VibrationEffect` haptics, predictive back, and zero network permissions.

## Quick start

### Open directly

Open `index.html` in a modern desktop browser. The game loads Three.js from a CDN, so an internet connection is required on first load.

### Serve locally

A local server avoids some browser restrictions around pointer lock and local files:

```bash
python3 -m http.server 8080
```

Then visit `http://localhost:8080`.

### Controls

| Action | Player 1 | Player 2 |
| --- | --- | --- |
| Move | W A S D | I J K L or arrow keys |
| Turn | Mouse or Q / E | U / O |
| Fire | Left mouse or F | Enter or / |
| Alternate fire | Right mouse or R | . |
| Jump | Space | Right Shift |
| Switch weapon | 1 through 6 or wheel | N / M |
| Dash / Dodge | Left Shift or double-tap WASD | — |
| Toggle Radar | C | — |
| Pause | P or Escape | P or Escape |

Touch devices get an on-screen joystick plus Fire, Alt, Jump, Dash, and Weapon (`WPN`) buttons, plus optional Auto-Fire Assist, native haptics, and full Bluetooth/HTML5 gamepad support. Tilt-to-aim is optional and may require motion permission on iOS.

See [docs/CONTROLS.md](docs/CONTROLS.md) for the complete input reference.

## Android app

A signed Android APK is published on the [Releases](https://github.com/kokannadian-killa/phobos-tournament-99/releases) page as `PhobosTournament99-v2.1.0.apk`.
It bundles the game and Three.js, so it plays fully offline. Download it on the phone, open it, and allow
installation from that source if Android asks. Requires Android 7.0 or newer; the game runs in landscape.

The Android wrapper lives in [`android/`](android/README.md). The copy of the game it bundles is in
[`web/`](web): the mobile-oriented build (drag the arena to look, no pointer lock, local Three.js) with
persistent local-storage saves. The root `index.html` remains the desktop browser version.

<p align="center"><img src="docs/screenshots/screenshot-gameplay.png" alt="Gameplay on a phone-sized landscape screen" width="640"></p>

## Maps

| Map | Frag target | Character |
| --- | --- | --- |
| Phobos Deck '99 | 12 | Cyan and orange industrial deck with lava hazards and a central portal |
| Lava Spire | 15 | Raised central fortress surrounded by a magma moat |
| Facing Catwalks | 18 | Orbital citadel with twin sniper towers and void gaps |

Each map has its own skybox, fog, wall and floor textures, lighting accents, hazard type, and portal location. Maps are fully unlocked from the start, so you can play them in any order.

## Modes

| Mode | Players | Objective |
| --- | --- | --- |
| 1P Campaign | One | Reach the map frag target, then enter the exit portal |
| 2P Split Co-Op | Two, shared screen | Clear the map together; downed players respawn |
| 2P Split Versus | Two, shared screen | First player to 10 frags wins |

Difficulty scales enemy health and damage: Novice, Skilled, Masterful, and GODLIKE.

## Weapons

| Slot | Short name | Ammo | Role |
| --- | --- | --- | --- |
| 1 | IMPT | Infinite fuel | Starting impulse weapon |
| 2 | ENF | Bullets | Rapid-fire enforcer |
| 3 | FLAK | Shells | Close-range flak cannon, default start weapon |
| 4 | 8BAL | Rockets | Eightball rocket launcher |
| 5 | ASMD | Cells | Shock rifle with combo potential |
| 6 | REDR | BFG ammo | Heavy redeemer-style weapon |

Running dry automatically falls back to the infinite starting weapon. See [docs/GAMEPLAY.md](docs/GAMEPLAY.md) for enemy, pickup, scoring, and progression details.

## Tech stack

- HTML, CSS, and vanilla JavaScript in one file.
- Three.js r128 for WebGL rendering.
- Canvas 2D for procedural textures, sprites, the weapon overlay, and the HUD face.
- Web Audio API for synthesized music and sound effects.
- Web Speech API for announcer voice lines.
- Local storage for save data.
- Pointer Lock, Device Orientation, and touch events for input.

No frameworks, bundlers, or npm dependencies.

## Repository layout

```
.
├── index.html                  Complete game
├── LICENSE                     MIT License
├── README.md                   Project overview and quick start
├── CHANGELOG.md                Version history
├── CONTRIBUTING.md             Contribution guidance
├── DISCLAIMER.md               Trademark and fan-project notice
├── docs/
│   ├── ARCHITECTURE.md         Rendering, state, and system design
│   ├── CONTROLS.md             Full keyboard, mouse, touch, and tilt reference
│   ├── DEVELOPMENT.md          Local workflow, tuning, and extension guide
│   └── GAMEPLAY.md             Modes, maps, enemies, weapons, and scoring
├── web/                        Offline mobile build bundled by the Android app
├── android/                    Android WebView wrapper and no-Gradle build script
└── .github/
    └── ISSUE_TEMPLATE/         Bug report and feature request templates
```

## Documentation

- [Gameplay guide](docs/GAMEPLAY.md): modes, maps, enemies, weapons, pickups, scoring, saves.
- [Controls reference](docs/CONTROLS.md): every binding for both players, touch, and tilt.
- [Architecture](docs/ARCHITECTURE.md): how the single-file game is organized and rendered.
- [Development guide](docs/DEVELOPMENT.md): running locally, tuning values, adding content, testing.

## Browser support

Built for current Chrome, Edge, Firefox, and Safari with WebGL enabled. Mobile play expects a landscape orientation and a touch-capable browser.

Known constraints:

- Three.js loads from a CDN, so the first load needs network access.
- Pointer lock behavior varies by browser; mouse drag also aims when pointer lock is unavailable.
- Speech synthesis voices depend on the operating system and browser.
- iOS may require an explicit permission prompt before tilt controls work.
- Save data is per browser and per origin. Clearing site data removes saves.

## Project status

Initial repository import. The game is playable and feature-complete as provided. There is no automated test suite; validation is manual in a browser.

## Disclaimer

This is a fan-made tribute. Doom and Unreal Tournament are trademarks of their respective owners. The project uses original procedural art and synthesized audio, and is not affiliated with or endorsed by id Software, Bethesda, Epic Games, or Digital Extremes. See [DISCLAIMER.md](DISCLAIMER.md).

The source code is available under the MIT License. That license covers the original code and documentation in this repository only. It does not grant rights to Doom, Unreal Tournament, or other third-party intellectual property. See [LICENSE](LICENSE).
