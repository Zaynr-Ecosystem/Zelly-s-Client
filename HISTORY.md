# History: Zaynr-Client

[README](README.md) · [Contributing](CONTRIBUTING.md) · [Scope](SCOPE.md) · [History](HISTORY.md) · [Privacy](legal/PRIVACY.md) · [Security](SECURITY.md) · [Third-party notices](legal/THIRD_PARTY_NOTICES.md) · [License](LICENSE)

Optional Fabric client enhancement mod for Minecraft Java Edition 26.3 (Java 25).

This file summarizes the public milestone history of this repository.

## 2026-10-17 to 2026-11-01: Custom Title, Visual Settings, and In-Game Hub Baseline

- Created optional Fabric 26.3 client mod with custom title/splash artwork, animation settings, and in-game settings UI.
- Implemented `zelly:clientmod` `ui/v1` channel handshake and client menu rendering.

## 2026-11-13 to 2026-11-15: Localization, 4-Tab Hub, and Live Config Reload

- Replaced hardcoded UI strings with full EN/ES translation keys (289 keys across `en_us`, `es_es`, `es_mx`, `es_ar`, and `es_cl`).
- Standardized the `K` in-game hub to 4 tabs (Travel, Clans, Protection, Mod Settings) with inline inputs, `M` menu-mode toggle, live config file reload, and button-width bounds tests.

## 2026-11-17 to 2026-11-18: Auth Gate, Profile Negotiation, GameTest, and 854x480 Layout Fix

- Added real-time `K` and `M` authentication gating (`ZaynrAuthScreen` with `*` masking and zero credential logging) synchronized via `auth_status`.
- Implemented server-negotiated `profile` and `features` switches (`hello`/`welcome`/`profile_update`) with standalone `consumer` fallback.
- Made cross-thread session state fields `volatile`, added local `fabric-client-gametest-api-v1` screenshot tests, and fixed `854x480` layout overlap and clipping in `ZaynrConfigScreen` and `ZaynrInGameMenuScreen`.

## 2026-11-29: Menu labels shown whole

- The server menu screen grows up to the screen width, or uses one column, so that no button label is cut at GUI Scale 3, and a `FixShotGameTest` captures the menu screens in vanilla and mod mode with a cut-label check.
