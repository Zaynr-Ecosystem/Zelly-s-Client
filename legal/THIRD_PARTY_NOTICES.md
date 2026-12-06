# Third-party notices: Zaynr-Client

[README](../README.md) · [Contributing](../CONTRIBUTING.md) · [Scope](../SCOPE.md) · [History](../HISTORY.md) · [Privacy](PRIVACY.md) · [Security](../SECURITY.md) · [Third-party notices](THIRD_PARTY_NOTICES.md) · [License](../LICENSE)

Each component and each artwork stays under its own licence or belongs to its creator. Zaynr-Client is licensed under the terms in [LICENSE](../LICENSE), which cover only what the author of the mod owns.

## Included in the jar

No third-party library is in the jar. The artwork in the jar is listed under Artwork.

## Required at run time (installed by the player)

| Component | Version | Licence | Use |
|---|---|---|---|
| [Minecraft Java Edition](https://www.minecraft.net/) | 26.3 | [Minecraft EULA](https://www.minecraft.net/en-us/eula) | The game the mod changes |
| [Fabric Loader](https://github.com/FabricMC/fabric-loader) | >=0.19.5 | Apache-2.0 (licence file in its jar) | Loads the mod |
| [Fabric API](https://github.com/FabricMC/fabric) | 0.163.0+26.3 | Apache-2.0 (licence file in its jar) | Compiled against |
| [Mixin](https://github.com/FabricMC/Mixin) (Fabric version) | 0.17.4+mixin.0.8.7, with the loader | MIT (licence file in its jar) | The mod's changes to game screens |

## Build and test tools (not included in the jar)

| Component | Version | Licence | Use |
|---|---|---|---|
| [Gradle](https://github.com/gradle/gradle) and its wrapper | 9.7.1 | [Apache-2.0](https://github.com/gradle/gradle/blob/master/LICENSE) | Build; the wrapper is in this repository |
| [Fabric Loom](https://github.com/FabricMC/fabric-loom) | 1.18-SNAPSHOT | [MIT](https://github.com/FabricMC/fabric-loom/blob/dev/1.19/LICENSE) | Build |
| [JUnit](https://github.com/junit-team/junit-framework) | 5.11.4 | [EPL-2.0](https://github.com/junit-team/junit-framework/blob/main/LICENSE.md) | Tests |

## Artwork

Paths are under `src/main/resources/assets/`.

| File | Creator and origin |
|---|---|
| `zaynr/textures/gui/title/button_*.png` | The Play, Options and Quit buttons of the title screen, by Gianfranco Casado (known as Gian), licensed [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/), used with his written permission. Source: this repository. No change to the artwork is recorded |
| `zaynr/textures/gui/title/logo.png` | Flat pixel lettering drawn in code by Zar; no Minecraft textures or lettering |
| `zaynr/icon.png` | Creator not recorded |
| `docs/images/banner.png` (README banner, outside the jar) | Flat banner drawn in code by Zar; no Minecraft textures or lettering |

## Resource pack (separate download, not in the jar)

| Item | Detail |
|---|---|
| Creator | Milo Pavone Pingaro (Zizlar): the pack with all its content (the custom totem and emerald included) and the artwork of the main screen. He declared himself the author and gave his written permission, with his real name for the credits |
| Licence | [CC BY 4.0](https://creativecommons.org/licenses/by/4.0/) for his contributions. Credit: "Milo Pavone Pingaro (Zizlar), CC BY 4.0". No change to his artwork is recorded |
| Mojang material | The pack replaces game textures (container screens, hearts, effect, item and block textures) and edits game language entries. Those files derive from Minecraft material of Mojang Studios, which CC BY 4.0 does not cover; the pack is not published until Mojang gives written permission |
| Themes | Drawings themed on Hollow Knight, a game by Team Cherry. The creator declares the artwork his own; no image is known to reuse artwork of that game |
| Minecraft material | It replaces game textures, holds the game's end text with an added heading and holds copies of letters from the game's font made by its build script. That material belongs to Mojang Studios and is not covered by the licence above |

## Trademarks

Hollow Knight is a game by Team Cherry. This project is not made, approved or endorsed by Team Cherry.

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.
