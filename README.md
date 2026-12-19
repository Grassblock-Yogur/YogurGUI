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

The 26.1 and 26.2 ports are deferred. Their HUD rendering APIs require a larger rewrite.

## Install

1. Install Fabric Loader for the matching Minecraft version.
2. Install Fabric API for that version.
3. Put the matching YogurGUI JAR in the instance `mods` folder.
4. Optionally install Mod Menu to configure YogurGUI from the Mods screen.

YogurGUI runs on the client. Multiplayer servers do not need it installed.

## Build

Use Java 21 for Minecraft 1.21.11 and Java 25 for Minecraft 26.x. Run the Gradle wrapper from the selected version folder. For 26.3 and 26.4, enter `ports/mc26.3` or `ports/mc26.4` first.

```sh
./gradlew build
```

For 1.21.11, the distributable JAR is under the root `build/libs` folder. For 26.3 and 26.4, it is under the matching port’s `build/libs` folder. Gradle downloads declared dependencies. Local caches and library JARs are excluded from Git.

## Configuration

Settings are stored in `config/yogurgui.json`. The Mod Menu screen saves settings automatically.

## Troubleshooting

- Confirm Minecraft, Fabric Loader, Fabric API, and YogurGUI target the same Minecraft version.
- Use the Java version listed above.
- Check `logs/latest.log` for Mixin or dependency errors.
- Temporarily remove other HUD mods to check for rendering conflicts.

## License

YogurGUI uses the MIT license. The bundled ArmorHUD component retains its license in `LICENSE-ArmorHUD`.
