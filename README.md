# Bananaclient

Starter project for a client-side Fabric mod targeting **Minecraft Java 26.2**.

## Current status

This is a clean project scaffold, not a finished cheat client. It registers three placeholder modules:
- ESP
- X-Ray
- Freecam

Their rendering/camera implementations and the click-GUI/keybind system still need to be added and tested against the exact 26.2 client.

## Toolchain

- Minecraft: 26.2
- Fabric Loader: 0.19.3
- Fabric API: 0.161.2+26.2
- Fabric Loom: 1.17 line
- Gradle: 9.5.1
- Java: 25
- Minecraft 26.2 unobfuscated environment (no separate mappings dependency)

## Build

Install JDK 25 and Gradle 9.5.1, then run:

```bash
gradle build
```

The mod jar will be in `build/libs/`. Put it in the Minecraft `mods` folder together with the matching Fabric API jar.

## GitHub

Create an empty GitHub repository named `Bananaclient`, then from this folder:

```bash
git init
git add .
git commit -m "Initial Bananaclient Fabric scaffold"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/Bananaclient.git
git push -u origin main
```

## Multiplayer note

This is a client-side mod. Server rules and anti-cheat systems still apply; client-side features do not bypass server permissions or protections. Use it only where permitted.

## License

MIT


## Keybinds

The current build registers these entries under **Options -> Controls -> Key Binds -> Bananaclient**:

| Module | Default key |
| --- | --- |
| Toggle ESP | J |
| Toggle X-Ray | X |
| Toggle Freecam | F |

Change them in Minecraft's normal Controls screen. These keybinds currently toggle the module state and log ON/OFF in the game log. The ESP, X-Ray, and Freecam feature implementations are still placeholders.


## Opening the GUI

Press **Right Shift** in-game to open the Bananaclient screen. The screen has buttons for toggling ESP, X-Ray, and Freecam module states. You can change the GUI key in **Options -> Controls -> Key Binds -> Bananaclient**.
