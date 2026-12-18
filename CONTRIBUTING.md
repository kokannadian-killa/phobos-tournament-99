# Contributing

Thanks for considering a contribution.

## Before you start

- Open an issue for large changes, new maps, new modes, or structural refactors so the approach can be discussed first.
- Keep changes focused. A bug fix should not include unrelated tuning.
- Do not add copyrighted Doom, Unreal Tournament, or other third-party assets. This project uses original procedural art and synthesized audio.
- This project is proprietary: Copyright (c) 2026 Kaine Mathew Couture, All Rights Reserved (see [LICENSE](LICENSE)). By contributing, you agree that your contribution becomes part of the project under those terms.

## Development setup

There is no build step.

```bash
python3 -m http.server 8080
```

Open `http://localhost:8080` and edit `index.html`.

See [docs/DEVELOPMENT.md](docs/DEVELOPMENT.md) for architecture, tuning locations, and the manual test plan.

## What to include in a change

- A clear description of the problem and the approach.
- The modes, maps, and devices you tested.
- Any balance impact, especially weapon damage, enemy stats, or frag targets.
- Documentation updates when behavior, controls, or configuration changes.
- A changelog entry for user-visible changes.

## Manual testing

There is no automated test suite. At minimum, verify:

- The page loads without console errors.
- Solo, co-op, and versus still start and end correctly.
- The touched map still builds with working collision and portal access.
- Save and load still restore progression.
- Touch layout still works if the change affects the HUD or input.

## Code guidelines

- Preserve the single-file structure unless a migration is explicitly planned.
- Follow the existing banner-comment organization.
- Prefer plain objects and arrays over new abstractions.
- Avoid unnecessary per-frame allocations.
- Keep the game playable without a build step.

## Reporting bugs

Use the bug report template and include:

- Browser and operating system.
- Mode, map, and difficulty.
- Steps to reproduce.
- Console errors if any.
- Whether the issue happens in solo, split-screen, or both.

## Pull requests

- Describe the change and the testing performed.
- Keep unrelated formatting changes out of functional diffs.
- Link the related issue when one exists.
