# Bananaclient

Bananaclient is a client-side Fabric mod project for Minecraft Java 26.2.

## Click GUI

Press **Right Shift** to open the Click GUI. The interface contains categories for Combat, Movement, Render, Player, World, Misc, HUD, Client, Keybinds and Config.

The GUI supports:
- Category navigation
- Module list and details pages
- Paging through module lists
- Enable/disable controls for implemented modules
- A keybind reference
- Saving and resetting configuration

## What currently works

The following modules change real Minecraft client settings:
- **Max Brightness** — sets the vanilla brightness option to its maximum value.
- **No Vignette** — disables the vanilla vignette option.
- **Reduce Darkness** — sets the vanilla darkness-effect scale to zero.

Enabled module states are stored in `config/bananaclient.properties`.

## Planned modules

ESP, X-Ray, Freecam, combat, movement automation, HUD overlays and other entries are shown in the GUI as **PLANNED**. Their game logic is not implemented in this starter release; toggling a planned item does not affect gameplay. The GUI intentionally labels them so they are not mistaken for finished features.

## Keybinds

| Action | Default key |
|---|---|
| Open Click GUI | Right Shift |
| Toggle ESP | J |
| Toggle X-Ray | X |
| Toggle Freecam | F |

Change key assignments in **Options → Controls → Key Binds → Bananaclient**.

## Build

Toolchain used for Minecraft 26.2:
- Java 25
- Fabric Loader 0.19.3
- Fabric Loom 1.17 line
- Gradle 9.5.1
- Fabric API 0.161.2+26.2

GitHub Actions runs the build on pushes to `main`. Download the JAR from the successful workflow run's **Artifacts** section and place it in the Minecraft `mods` folder together with the matching Fabric API.

## Multiplayer

These client options run locally. Server rules still apply. The planned ESP, X-Ray and Freecam entries do not bypass server permissions, anti-cheat checks or restrictions.

## License

MIT
