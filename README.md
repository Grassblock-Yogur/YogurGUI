# YogurGUI for Minecraft 26.3

Client-side Fabric HUD mod for Minecraft 26.3. Moves the survival HUD to the top of the screen and provides configurable HUD elements and equipment durability warnings.


AppleSkin and Uku’s Armor HUD are optional integrations. YogurGUI repositions AppleSkin’s food overlays when AppleSkin is installed. For equipment slots and durability, install Uku’s original Armor HUD. YogurGUI does not include a second equipment HUD.

## Install

Use Minecraft 26.3 with Java 25, Fabric Loader, and Fabric API 0.162.0 or newer for 26.3. Add the built JAR to the client instance `mods` folder. Install Mod Menu to configure the HUD. Server installation is not required.

## Build

Run `gradlew build` on Windows or `./gradlew build` on macOS and Linux. The JAR is written to `build/libs`.

## License

MIT. The ArmorHUD component retains its bundled license in `LICENSE-ArmorHUD`.
