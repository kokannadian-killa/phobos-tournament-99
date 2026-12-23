# Development Guide

How to run, modify, test, and extend the game.

## Local workflow

There is no build step and no dependency install. Edit `index.html`, reload the browser, and test.

Recommended local server:

```bash
python3 -m http.server 8080
```

Open `http://localhost:8080`.

A server is preferred over opening the file directly because pointer lock, device orientation, and some storage behavior are more consistent over HTTP. The Three.js library still loads from a CDN, so development requires network access unless you vendor it.

## Offline development

To run without a network:

1. Download Three.js r128.
2. Save it locally, for example `vendor/three.min.js`.
3. Replace the CDN script tag in `index.html` with a relative path.
4. Keep the Three.js license file with the vendored copy.

The rest of the game has no external dependencies.

## Where to change things

### Map metadata and targets

Edit the `MAPS` array near the top of the inline script. Each entry controls name, frag target, fog, sky colors, wall and floor palettes, accents, hazard type, and portal position.

Changing colors or fog is low risk. Changing `portalPos` requires checking that the portal is reachable and not inside geometry.

### Map layout

Layout branches live inside `buildMap`, keyed by map index. Geometry helpers include:

- `addBox` for solid blocks and cover.
- `addRamp` for walkable slopes.
- `addJumpPad` for launch pads.
- Hazard plane creation for lava and void zones.

When adding geometry, confirm collision registration matches the visible mesh. A mesh without a collider can be walked through; a collider without a mesh is an invisible wall.

### Weapons

Weapon metadata is in `WEAPONS`. Fire behavior is in `firePlayerWeapon`. Damage, spread, projectile speed, and special cases are hard-coded per weapon ID.

If you add a weapon:

1. Add a `WEAPONS` entry with a unique ID, short name, ammo key, fire rates, color, and infinite flag.
2. Add ammo to `makePlayer` if it is a new ammo type.
3. Add a firing branch in `firePlayerWeapon`.
4. Update the weapon rack layout if the slot count changes.
5. Add pickups or starting ammo if the weapon should be usable.

### Enemies

Enemy stats are defined in the `st` table inside `spawnEnemy`. The spawn roll controls type distribution. Sprites are created by `makeSpriteTex` and bot variants by `makeBotSprite`.

To add an enemy, provide a sprite texture, a stat entry, a spawn probability, and any behavior differences in the enemy update loop. Most behavior is shared: approach the nearest player and fire projectiles.

### Difficulty

Difficulty multipliers are applied in `spawnEnemy` when enemy health and damage are set. Current values range from 0.72 to 1.6. Changing these affects new spawns only, not enemies already alive.

There is no separate player damage multiplier or enemy speed scaling.

### HUD and menus

HUD text is updated in `updateHud`. Announcements use `showAnnouncer`, the kill feed uses `addFeed`, and modal visibility is controlled by CSS classes on the modal backdrops.

Menu buttons are wired in the input listener section. If you add a button, add its listener there and ensure the relevant state transition is handled in the main loop.

### Audio

`AudioSys` contains the sequencer and sound synthesis. The music loop is a 16-step pattern with arrays for bass and arpeggio notes. Sound effects are oscillator and noise based.

Audio must start from a user gesture. Preserve the `AudioSys.init()` calls on start and touch input when changing input flow.

## Adding a fourth map

1. Add a `MAPS` entry with unique colors, fog, target, hazard type, and portal position.
2. Add a layout branch in `buildMap` for the new index.
3. Add spawn points if the default set is unsuitable. Spawn points are a shared array, not per-map.
4. Test collision, portal reachability, hazard damage, and pickup placement.
5. Update the title screen map buttons and `data-map` values.
6. Update documentation and the map table in the README.

The title screen exposes five map buttons. Another map needs a matching button and selection handling.

## Tuning checklist

After changing balance, test:

- Starting ammo against each enemy type.
- Time to kill on Novice and GODLIKE.
- Portal target achievable without excessive grinding.
- Pickup respawn pressure in split-screen.
- Explosion damage against barrels and the opposing player in versus.
- Shock combo strength against bosses.

## Manual test plan

There is no automated test suite. Run this checklist before shipping changes.

### Boot

- Page loads with no console errors.
- Title screen renders an orbiting arena.
- All five map buttons rebuild the preview without errors.
- Mode and difficulty selection highlights correctly.

### Solo

- Start match enters pointer lock.
- Movement, jump, mouse look, both fire buttons, and weapon switching work.
- Enemies spawn, approach, fire, take damage, and die.
- Frag target unlocks the portal and entering it clears the map.
- Death opens the game over summary.

### Co-Op

- Split divider and player two HUD appear.
- Player two movement, turning, fire, alternate fire, and jump work.
- Shared frag count increases from both players.
- Downed player respawns instead of ending the match.
- Portal clears the map for both players.

### Versus

- No enemies spawn.
- Players damage each other and respawn.
- First to 10 frags ends the match with the correct winner.
- Explosions do not damage their owner.

### Save and load

- Save from the top bar and pause menu shows a confirmation.
- Reloading the page shows the continue button with map and frag count.
- Loading restores map, mode, difficulty, stats, health, armor, ammo, and frags.
- Portal state matches the restored frag count.

### Mobile

- Touch controls appear on a phone-sized viewport.
- Joystick movement and all four action buttons work.
- Layout respects safe areas in landscape.
- Tilt permission flow works on iOS.
- Frame rate remains playable in split-screen.

## Debugging

- Use the browser console for runtime errors. The game has no logging framework.
- WebGL context loss usually appears as a blank canvas; reload the page.
- Pointer lock failures are often browser policy or iframe permissions, not game logic.
- Audio silence usually means audio was not initialized by a gesture or the tab is muted.
- Speech synthesis may be unavailable or silent depending on platform voices.
- Local storage can be inspected under the key `phobos99_save_v3`.

## Code style

- Keep the single-file structure unless there is a deliberate migration plan.
- Match the existing banner-comment organization.
- Prefer plain objects and arrays over abstractions that add indirection.
- Keep per-frame allocations reasonable, especially in split-screen.
- Avoid adding external assets unless you also document the loading and licensing impact.

## Deployment

The game is static. Any static host can serve `index.html`. Because Three.js loads from a CDN, the host does not need to serve the library unless you vendor it.

If you deploy under a subpath, confirm the script URL and any future local asset paths resolve correctly.

## Contributing

See [CONTRIBUTING.md](../CONTRIBUTING.md). Changes should include a manual test note describing which modes, maps, and devices were exercised.

## Android build toolchain

The APK build (`android/build-apk.sh`) uses the JDK and Android SDK under `/workspace/companion/toolchain/` on the shared build machine. Do not delete that folder during disk cleanup. See `android/README.md`, section "Build toolchain on the shared build machine".
