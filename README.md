<div align="center">

<!-- BANNER: 640px wide. Replace the src below with the project banner; keep the image in this place. -->
<img src="docs/images/banner.png" alt="Zaynr Ecosystem banner" width="640" />

# Zaynr-Client

![Version 0.1.0-alpha](https://img.shields.io/badge/version-0.1.0--alpha-blue?style=flat-square) ![Minecraft 26.3](https://img.shields.io/badge/Minecraft-26.3-brightgreen?style=flat-square) ![Fabric Loader 0.19.5 or newer](https://img.shields.io/badge/Fabric%20Loader-%3E%3D0.19.5-lightgrey?style=flat-square) ![Java 25](https://img.shields.io/badge/Java-25-orange?style=flat-square) ![License](https://img.shields.io/badge/license-PolyForm--NC--1.0.0-lightgrey?style=flat-square)

**Optional Fabric client mod that gives Zelly's Nexus and Zelly's Guard richer menus.**

</div>

## Features

- A control hub on `K` with travel, clans, protection, mod settings and credits.
- Login and register screen while the server's auth module is waiting for you; passwords are masked.
- `M` switches between the mod menus and the vanilla menus.
- Custom title and welcome screens and a dark theme for server menus. The title screen has a plain dark blue background until new art arrives.
- English and Spanish; any other game language shows the mod's texts in Spanish.
- No gameplay changes. The server works fully without the mod, and every action also exists as a command.

## Install

Download the jar from [Releases](https://github.com/Zaynr-Ecosystem/Zelly-s-Client/releases), or build from source with Java 25:

```bash
./gradlew build
```

```powershell
.\gradlew.bat build
```

Install Fabric Loader (0.19.5 or newer) and Fabric API `0.163.0+26.3` for Minecraft 26.3, then copy `build/libs/zaynr-client-0.1.0-alpha.jar` into your `mods/` folder.

## Quick start

1. Start Minecraft 26.3 with the mod.
2. Join a server that runs Zelly's Nexus.
3. If asked, sign in on the mod screen. Then press `K` for the hub or `M` to switch menu style.

## Commands and permissions

`/zc` and `/zaynr` change client settings. The mod grants no server permission: each action follows the permissions of the [Nexus](https://zaynr-ecosystem.github.io/nexus/commands/) and [Guard](https://zaynr-ecosystem.github.io/guard/commands/) commands.

## Configuration

Settings are saved in `config/zaynr.json` inside your Minecraft folder; edits made on disk are picked up automatically. Reference: [mod wiki page](https://zaynr-ecosystem.github.io/community/mod/).

## Integrations

| Software | Role |
|---|---|
| Zelly's Nexus | Required on the server for the hub, login screen and menus (channel `zelly:clientmod`, `ui/v1`) |
| Zelly's Guard | Optional: its menus are sent through Nexus |
| BlockProt Reloaded | Optional: the hub shortcut needs `use_menus: true` |

## Compatibility

| Side | Software | Versions |
|---|---|---|
| Client | Minecraft Java Edition | `~26.3` |
| Client | Fabric Loader / Fabric API | `>=0.19.5` / `0.163.0+26.3` |
| Client | Java | 25 or newer |
| Server | Paper, Purpur, Folia with Zelly's Nexus | 26.1.2 to 26.3 |
| Bedrock Edition | not applicable | Bedrock players use server forms |

## Wiki

[English](https://zaynr-ecosystem.github.io/community/mod/) · [Español](https://zaynr-ecosystem.github.io/es/community/mod/)

## Support

Check the [wiki](https://zaynr-ecosystem.github.io/community/mod/) first. Report bugs and ideas in this repository's [issue tracker](https://github.com/Zaynr-Ecosystem/Zaynr-Client/issues) with the game, loader and mod versions and the log. You can support development through [GitHub Sponsors](https://github.com/sponsors/Zaynr-Ecosystem). Donations give nothing in return.

Publisher: Zar. Contact: vgomez89@outlook.com.

## Contributing

Read [CONTRIBUTING.md](CONTRIBUTING.md) and [SCOPE.md](SCOPE.md). `./gradlew test` runs the unit tests and `./gradlew runClientGameTest` runs the screen tests in a local game window. Technical reference: [protocol](docs/PROTOCOL.md).

## Security

Report vulnerabilities privately as described in [SECURITY.md](SECURITY.md). What is stored and sent: [PRIVACY.md](legal/PRIVACY.md).

## License

Zaynr-Client is licensed under the PolyForm Noncommercial License 1.0.0 with additional project terms; see [LICENSE](LICENSE). Using it to play on a server that earns money is allowed. Selling or charging for the mod or a modified version is not.

The names and logos are reserved; the author's requests on forks and money are in the [project policy](https://zaynr-ecosystem.github.io/policy/). The licence covers only what the author of the mod owns. Third-party components keep their own licences: [third-party notices](legal/THIRD_PARTY_NOTICES.md).

## Credits

Zar is the author of the mod.

- Gianfranco Casado (Gian): the Play, Options and Quit buttons of the title screen and ideas for server features, under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).
- Milo Pavone Pingaro (Zizlar): the resource pack and the artwork of the main screen, under [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/).
- Built on [Fabric Loader, Fabric API](https://fabricmc.net/) and Mixin.
- Hollow Knight, which the theme refers to, belongs to Team Cherry. This project is not made, approved or endorsed by Team Cherry.
- Banners and icons: flat artwork drawn in code by Zar, with no Minecraft textures or lettering.

More: [credits](legal/CREDITS.md).

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.
