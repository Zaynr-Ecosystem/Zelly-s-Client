# Zaynr plugin channel (`zelly:clientmod`)

Subprotocol: `ui/v1`

## Profile and feature negotiation

1. On play join, `Zaynr-Client` sends `hello` (`protocol`, `version`, `client`, `mode`, `features`) advertising the client mod version and supported feature IDs (`ui_menus`, `hub`, `auth_gate`, `animations`, `custom_title`).
2. `Zelly's Nexus` replies with `welcome` (`status`, `subprotocol`, `profile`, `features`) with the server `profile` (`"consumer"` by default).
3. On server reload, `Zelly's Nexus` broadcasts `profile_update` (`profile`, `features`) over `zelly:clientmod` so connected clients update without rejoining.
4. The client enables only feature IDs present in both the server list and `ZaynrUiManager.SUPPORTED_FEATURES`, ignoring unknown IDs for forward compatibility. Vanilla servers or servers without `zelly:clientmod` keep the standalone `consumer` profile. Server permissions are never inferred from client `hello` messages.
