# Privacy: Zaynr-Client

[README](../README.md) · [Contributing](../CONTRIBUTING.md) · [Scope](../SCOPE.md) · [History](../HISTORY.md) · [Privacy](PRIVACY.md) · [Security](../SECURITY.md) · [Third-party notices](THIRD_PARTY_NOTICES.md) · [License](../LICENSE)

Zaynr-Client is a client mod.

## What is stored

Only `config/zaynr.json` in your Minecraft folder: menu mode, interface toggles and whether the credits screen was shown. Delete the file to remove it. On the first start after an upgrade from an older build, the previous settings file is moved to this name, after a timestamped copy in `config/zaynr-backups/`.

## What is sent

- The mod talks only to the server you join, over the `zelly:clientmod` channel: its version, the interface features it supports, and what you type or press in its menus, including the password on the sign-in screen. That server stores and processes it under its operator's rules.
- Passwords are masked on screen. The mod does not write them to a file or log. On offline-mode servers the Minecraft connection is not encrypted.

## Outside services

- None. The mod opens no connection of its own: no update check, analytics, advertising or lookup. It only talks to the server you join. Links in its screens are opened by the game after you confirm them.

## Questions

Write to the publisher, Zar, at vgomez89@outlook.com, without personal data in the message. Never post personal data in a public issue.

---

*Last updated: 2026-12-05.*
