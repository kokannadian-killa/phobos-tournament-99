# Gameplay Guide

This document covers modes, maps, enemies, weapons, pickups, scoring, progression, and saves.

## Modes

### 1P Campaign

Solo arena survival. Kill enemies to raise the frag count, hit the map target, then enter the green exit portal to clear the map. Dying ends the run. Pointer lock is requested automatically when the match starts.

### 2P Split Co-Op

Two players share one screen and one frag counter. Enemies spawn continuously and target whichever player is closer. A downed player respawns at the arena spawn point with 100 health and 25 armor instead of ending the match. The exit portal unlocks at the shared frag target.

### 2P Split Versus

Two players fight each other with no enemies. First to 10 frags wins. Both players respawn after a death with 100 health and 50 armor. Explosions can damage the opposing player but not the owner. Enemy spawning is disabled in this mode.

## Difficulty

Difficulty multiplies enemy health and damage. Enemy speed and fire rate do not change.

| Difficulty | Multiplier | Notes |
| --- | --- | --- |
| Novice | 0.72 | Lower enemy health and damage |
| Skilled | 1.0 | Default balance |
| Masterful | 1.28 | Tougher enemies |
| GODLIKE | 1.6 | Highest enemy health and damage |

## Maps

### Phobos Deck '99

- Frag target: 12
- Palette: cyan and orange industrial
- Layout: central deck with ramps, lava hazard strips, barrels, and a portal near the center
- Hazard type: lava

### Lava Spire

- Frag target: 15
- Palette: orange and yellow over dark rock
- Layout: raised central fortress surrounded by a magma moat, reached by ramps
- Hazard type: lava

### Facing Catwalks

- Frag target: 18
- Palette: blue and violet orbital
- Layout: opposing catwalks, twin sniper towers, and void gaps
- Hazard type: void

All three maps are unlocked from the start. Selecting a map on the title screen rebuilds the arena immediately.

## Enemies

### Doom-style monsters

| Enemy | Health | Speed | Damage | Score | Behavior |
| --- | --- | --- | --- | --- | --- |
| Imp | 68 | 8.8 | 10 | 1 | Approaches and fires a projectile |
| Pinky | 100 | 14.8 | 16 | 1 | Fast approach and projectile attack |
| Cacodemon | 145 | 7.8 | 14 | 1 | Hovers above the floor and fires |
| Cyber-Baron | 320 | 9.4 | 22 | 2 | Boss-tier health and damage |

### UT-style bots

Bots share a stat line of 125 health, 12.6 speed, and 11 damage. The roster is Xan Kriegor, Loque, Malcolm, and Thundercrash. They are visually distinct but mechanically identical and worth 1 frag.

### Spawning

Enemy type is rolled randomly: roughly 36 percent bots, 22 percent imps, 18 percent pinkies, 14 percent cacodemons, and 10 percent bosses. Health and damage are scaled by difficulty after the roll.

The active enemy count is capped at `min(10, 5 + wave)`. New enemies spawn on a timer while below the cap.

All enemies fire projectiles at the nearest player within range. There is no separate melee attack.

## Weapons

| Slot | Name | Ammo | Primary | Alternate |
| --- | --- | --- | --- | --- |
| 1 | IMPT | Infinite | Hitscan impulse shot | Stronger hitscan blast at a slower rate |
| 2 | ENF | Bullets | Hitscan enforcer shot | Same shot at a faster rate |
| 3 | FLAK | Shells | Ten-pellet spread | Flak bomb projectile |
| 4 | 8BAL | Rockets | Rocket projectile with splash | Rocket at a slower rate |
| 5 | ASMD | Cells | Hitscan shock beam | Slow shock orb projectile |
| 6 | REDR | BFG ammo | Heavy projectile with a large blast | Same projectile |

### Shock combos

Firing the ASMD primary beam into an active shock orb detonates it for a large area blast. Each combo increments the shock combo stat and shows a SHOCK COMBO announcement. The explosion is strong enough to clear groups.

### Ammo and fallback

The starting weapon uses infinite fuel, so a player is never completely unarmed. If the selected weapon has no ammo, firing switches back to the starting weapon. Ammo is consumed once per shot, not per pellet.

### Headshots

Hits above an enemy's head threshold deal 2.1 times damage and count as headshots. Headshots trigger a dedicated announcement and increment the headshot stat.

## Pickups

Pickups respawn 15 seconds after collection. Players collect by walking within roughly 2.2 units.

| Pickup | Effect |
| --- | --- |
| Medkit | Restore 30 health, capped at 100 |
| Mega Health | Restore 60 health, capped at 200 |
| Armor | Add 50 armor, capped at 100 |
| Shield | Add 100 armor, capped at 200 |
| Shells | Add 12 shells |
| Rockets | Add 6 rockets |
| Cells | Add 20 cells |
| BFG Ammo | Add 2 BFG rounds |
| Damage Amp | Double damage for 15 seconds |

The damage amp doubles damage dealt to enemies. It is shown in the HUD with a countdown badge.

## Scoring and progression

- Normal enemies award 1 frag. The Cyber-Baron awards 2.
- The frag counter is shared in co-op and solo.
- Killing enemies raises the streak and tracks the best streak.
- Multi-kills within a 3.5 second window trigger DOUBLE KILL and M-M-MONSTER KILL announcements.
- First kill of a match triggers FIRST BLOOD.
- The wave number increases every 7 frags.
- On a wave increase, shells and rockets are added to player one's ammo.
- Reaching the map frag target unlocks the exit portal.

## Exit portal

The portal starts locked with a red core. At the frag target it turns green, a beacon appears, and the HUD shows an exit banner. Entering the portal clears the map and opens the end-of-match summary. The summary shows total frags, best streak, headshots, shock combos, map progress, and elapsed time. From there you can advance to the next map or return to the main menu.

Versus mode has no portal. The match ends at 10 frags.

## Damage and death

Armor absorbs 65 percent of incoming damage until it runs out, and the remainder is applied to health. Player damage triggers a screen vignette, controller shake, pain audio, and a pained HUD face.

| Mode | On death |
| --- | --- |
| Solo | Run ends with a game over summary |
| Co-Op | Respawn with 100 health and 25 armor |
| Versus | Opponent scores; respawn with 100 health and 50 armor |

## HUD

The main HUD includes:

- Health, armor, and current ammo.
- A six-slot weapon rack. Clicking a slot switches player one's weapon.
- A reactive pixel face that changes with damage and kills.
- Score or frag target, wave, and streak.
- Kill feed with color-coded entries.
- Announcer banners for first blood, headshots, multi-kills, portals, and shock combos.
- Damage amp timer.
- Exit portal banner when unlocked.
- Player two health, armor, and frags in split-screen.

## Save system

Saves use browser local storage under the key `phobos99_save_v3`. Use the SAVE button in the top bar or the pause menu.

Saved data includes map, mode, difficulty, frags, wave, streak, best streak, headshots, shock combos, elapsed time, and each player's health, armor, current weapon, ammo, and frags.

Loading calls a fresh match start and then restores those values. Player positions, enemy positions, active projectiles, and pickup timers are not restored. The portal state is recomputed from the restored frag count.

Saves are per browser and per origin. Clearing site data removes them.
