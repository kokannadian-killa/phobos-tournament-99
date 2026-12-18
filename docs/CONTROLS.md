# Controls

Complete input reference for desktop, split-screen, and touch.

## Player 1

| Action | Input |
| --- | --- |
| Move forward | W |
| Move backward | S |
| Strafe left | A |
| Strafe right | D |
| Turn left | Q or mouse |
| Turn right | E or mouse |
| Look up and down | Mouse |
| Fire | Left mouse button or F |
| Alternate fire | Right mouse button or R |
| Jump | Space |
| Switch weapon | 1 through 6 |
| Pause | P or Escape |

Mouse aiming uses pointer lock in solo mode. If pointer lock is unavailable or not active, click and drag to aim. In split-screen, player one aims with the mouse and player two uses keyboard turning.

## Player 2

Player two is only active in co-op and versus modes.

| Action | Input |
| --- | --- |
| Move forward | I or Up arrow |
| Move backward | K or Down arrow |
| Strafe left | J or Left arrow |
| Strafe right | L or Right arrow |
| Turn left | U |
| Turn right | O |
| Fire | Enter or / |
| Alternate fire | . |
| Jump | Right Shift |
| Switch weapon | Not bound |

Player two has no weapon-switch binding in the current build. The weapon rack is a player one HUD control.

## Menus and system

| Action | Input |
| --- | --- |
| Pause or resume | P or Escape |
| Start match | ENTER ARENA button |
| Save | SAVE button in the top bar or pause menu |
| Load | CONTINUE SAVED GAME on the title screen |
| Select map, mode, difficulty | Title screen buttons |
| Switch weapon by click | Weapon rack slots |
| Return to menu | Pause or end screen buttons |

Pausing exits pointer lock. Resuming does not automatically reacquire pointer lock in every browser; click the game canvas to regain mouse look.

## Touch controls

Touch controls appear automatically on touch-capable devices or narrow viewports.

| Control | Action |
| --- | --- |
| Left virtual joystick | Move |
| FIRE | Fire |
| ALT | Alternate fire |
| JUMP | Jump when grounded |
| WEAPON | Cycle to the next player one weapon |

Touch input uses a floating joystick knob inside a fixed pad. The joystick returns to center on release.

Touch devices do not expose a player two control scheme. Local split-screen assumes keyboard and mouse or hybrid input.

## Tilt to aim

The top bar includes a TILT toggle. When enabled, device orientation adjusts player one's yaw.

- On iOS, the browser may show a motion permission prompt. Tilt only enables if permission is granted.
- The tilt baseline is captured on the first orientation event after enabling, so hold the phone in a comfortable position when toggling.
- Orientation mapping switches between beta and gamma based on landscape versus portrait width.
- Tilt affects yaw only, not pitch.

## Input behavior notes

- Browser default scrolling is suppressed for Space and arrow keys while the game has focus.
- The context menu is suppressed during play so right-click can be used for alternate fire.
- The game requests pointer lock at match start in solo mode.
- Touch buttons initialize audio on first press, which satisfies browser autoplay restrictions.
- There is no gamepad support in the current build.
- Keyboard input is tracked per physical key code, so layout differences do not remap WASD.

## Recommended setup

Desktop:

- Landscape display, keyboard, and mouse.
- Headphones for the synthesized audio.
- A browser with hardware acceleration enabled.

Mobile:

- Landscape orientation.
- Sound on, since enemy audio cues matter.
- Tilt off until you are comfortable with the touch layout.
- Close other heavy tabs to protect frame rate.
