# Architecture

The game is a single self-contained HTML file. This document explains how that file is organized, how the main systems interact, and where to look when changing behavior.

## File composition

`index.html` contains four layers in order:

1. CSS for the HUD, overlays, modals, touch controls, and responsive layout.
2. DOM markup for HUD elements, menus, pause and end screens, and touch buttons.
3. A Three.js r128 script tag loaded from cdnjs.
4. One inline script wrapped in an immediately invoked function expression with strict mode.

There are no build tools, modules, or local assets. Everything except the Three.js library is defined in the file.

## Runtime targets

| Target | Purpose |
| --- | --- |
| `#gameCanvas` | WebGL rendering through Three.js |
| `#overlayCanvas` | 2D weapon viewmodel overlay |
| CSS HUD elements | Health, armor, ammo, score, kill feed, announcer, menus |
| `#faceCanvas` | Reactive pixel face |
| Web Audio graph | Music and sound effects |
| Speech synthesis | Announcer voice lines |
| Local storage | Save data |

## Boot sequence

On window load the game:

1. Sizes the renderer and overlay to the viewport.
2. Builds map zero.
3. Builds the weapon rack.
4. Updates the HUD.
5. Refreshes the saved-game button.
6. Starts the animation loop.

The loop runs through `requestAnimationFrame`. Delta time is clamped to 50 milliseconds to avoid large simulation steps after tab switches or stalls.

## Main state

A single `state` object holds the match phase, mode, difficulty, map index, score, timers, input flags, and two player objects. Player objects are created by `makePlayer` and carry position, velocity, orientation, health, armor, weapon, ammo, and frags.

There is no entity-component system. Enemies, projectiles, particles, pickups, barrels, colliders, ramps, jump pads, and hazard zones are plain arrays of objects.

Important globals:

| Name | Role |
| --- | --- |
| `state` | Match and player state |
| `MAPS` | Three map definitions |
| `WEAPONS` | Six weapon definitions |
| `scene` | Three.js scene |
| `arenaGroup` | Group holding the current arena geometry |
| `camera1`, `camera2` | Player one and player two cameras |
| `colliders`, `ramps`, `jumpPads`, `hazardZones` | Map collision and hazard data |
| `enemies`, `projectiles`, `particles`, `pickups`, `barrels` | Dynamic entities |
| `exitPortalObj` | Portal state and meshes |
| `SAVE_KEY` | Local storage key for saves |

## Map system

Each entry in `MAPS` defines presentation and progression values: name, frag target, fog, sky colors, wall and floor colors, accent colors, hazard type, and portal position.

`buildMap` clears the arena and rebuilds it:

- Sets scene fog and background.
- Generates map-specific textures.
- Creates a sky dome and lights.
- Builds floor, walls, cover, ramps, towers, and hazards.
- Adds jump pads, barrels, pickups, and the exit portal.
- Registers colliders and hazard zones for physics.

Map layouts are selected by map index inside `buildMap`, so adding a fourth map requires both a new `MAPS` entry and a new layout branch.

The arena is bounded by `ARENA_HALF`, a half-size constant of 42 units. Movement outside the bound is treated as solid.

## Textures and sprites

All art is generated at runtime with Canvas 2D.

- `makeCanvasTex` creates a canvas, runs a drawing function, wraps it in a `THREE.CanvasTexture`, and sets repeat wrapping.
- `makeMapTextures` produces wall, floor, deck, pillar, hazard, and sky textures from map colors.
- `makeSpriteTex` creates 256 by 256 enemy and bot sprites.
- Enemy and bot sprites are used on `THREE.Sprite` objects that always face the camera.
- The HUD face and weapon viewmodel are drawn separately on 2D canvases.

Because art is procedural, there are no image files to load and no asset pipeline to maintain. Changing a palette or drawing function changes the visuals immediately on reload.

## Rendering

A single `THREE.WebGLRenderer` renders the scene.

- Title screen: an orbiting camera circles the arena.
- Solo: one full-screen render from `camera1`.
- Split-screen: two scissored viewports, left for player one and right for player two, using `camera1` and `camera2`.
- Player avatars are sprites. The local player's avatar is hidden in their own viewport so it does not block the camera.
- The weapon overlay is drawn after the 3D render on the 2D overlay canvas.
- CSS overlays add scanlines, damage vignette, hit markers, crosshairs, and flash effects.

The renderer uses a 78 degree field of view and recomputes camera aspect on resize and on each split-screen frame.

## Combat

Weapons are data-driven through `WEAPONS`, with per-weapon fire rates, ammo keys, colors, and an infinite-ammo flag.

`firePlayerWeapon` handles both hitscan and projectile behavior:

- Hitscan uses a forward ray with optional spread, checks enemies by projected distance, and applies headshot multipliers.
- Projectiles are spawned with speed, damage, owner, and color, then advanced each frame with gravity where applicable.
- Explosions apply falloff damage to enemies, chain to barrels, and damage the opposing player in versus mode.
- The shock rifle primary can detonate an active shock orb for a high-damage area blast.

Enemies use a simple steering model: accelerate toward the nearest player, resolve collision axis by axis, hover for cacodemons, and fire projectiles on a cooldown when in range.

## Audio

`AudioSys` wraps Web Audio.

- A noise buffer provides percussion and impact texture.
- A 16-step sequencer schedules bass, arpeggio, kick, snare, and hat patterns for the breakbeat loop.
- Weapon, pickup, explosion, pain, and portal sounds are synthesized from oscillators, filters, and noise.
- Announcer lines use `speechSynthesis` when available.
- Audio starts on a user gesture to satisfy autoplay policies.

There are no audio files.

## Input

Input is handled through direct event listeners:

- Keyboard state is stored by `event.code`.
- Mouse look uses pointer lock when available, with click-drag fallback.
- Touch uses a virtual joystick and buttons.
- Device orientation adjusts yaw when tilt is enabled.
- Menu buttons update state directly.

Player two reads a separate set of keys and is only simulated when the mode is not solo.

## Save and load

`saveGame` serializes progression and player resources to local storage. `loadSavedGame` starts a fresh match, restores the saved values, recomputes portal state, and refreshes the HUD.

The save is intentionally not a full simulation snapshot. Positions, enemies, projectiles, and pickup timers are not persisted.

## Code map

The inline script uses banner comments to separate systems. Search for these headings:

| Section | Contents |
| --- | --- |
| `MAP DEFINITIONS` | Map metadata |
| `AUDIO ENGINE` | Web Audio and speech |
| `PROCEDURAL TEXTURES` | Canvas texture generation |
| `MONSTERS & FIGHTER SPRITES` | Enemy and bot art |
| `THREE.JS SETUP` | Renderer, cameras, scene, shared objects |
| `PLAYER & GAME STATE` | Player factory and state object |
| `SAVE / LOAD SYSTEM` | Local storage persistence |
| `ENEMIES` | Spawning and enemy stats |
| `HUD & OVERLAYS` | HUD updates, announcer, face, weapon overlay |
| `INPUT LISTENERS` | Keyboard, mouse, touch, tilt, menu buttons |
| `MAIN LOOP` | Simulation and split-screen rendering |

## Performance notes

- Split-screen renders the scene twice per frame, so it is the heaviest mode.
- Enemy and projectile counts are capped by wave and lifetime.
- Delta time is clamped, which prevents physics explosions after a stall but can slow simulation under sustained low frame rates.
- Procedural textures are generated once per map build, not per frame.
- Particle meshes are removed when their lifetime expires.

## Known architectural constraints

- All code lives in one file, so there is no module boundary or tree shaking.
- Difficulty only scales enemy health and damage, not behavior.
- Player two has no weapon-switch binding.
- Saving does not capture mid-fight positions or transient entities.
- The Three.js dependency is pinned to r128 by CDN URL but is not vendored locally.
