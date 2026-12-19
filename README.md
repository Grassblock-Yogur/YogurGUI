# YogurGUI

A client-side Fabric mod that moves Minecraft’s survival HUD to the top of the screen. Configure the hotbar, health, hunger, armor, status effects, equipment HUD, and low durability warning with Mod Menu.

## Supported versions

| Branch | Minecraft | Java | Status |
| --- | --- | --- | --- |
| `main` | 1.21.11 | 21 | Supported |
| `mc26.3` | 26.3 | 25 | Supported |
| `mc26.4` | 26.4 | 25 | Supported |
| `mc26.1` | 26.1 | 25 | Not available yet |
| `mc26.2` | 26.2 | 25 | Not available yet |

## Install

1. Install Fabric Loader for the matching Minecraft version.
2. Install Fabric API for that version.
3. Put the matching YogurGUI JAR in the instance `mods` folder.
4. Optionally install Mod Menu to configure YogurGUI from the Mods screen.

YogurGUI runs on the client. Multiplayer servers do not need it installed.

## Build


```sh
./gradlew build
```

## Configuration

Settings are stored in `config/yogurgui.json`. The Mod Menu screen saves settings automatically.

## License

YogurGUI uses the MIT license. The bundled ArmorHUD component retains its license in `LICENSE-ArmorHUD`.
