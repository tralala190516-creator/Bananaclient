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
- Official Mojang mappings (Yarn is no longer the supported mapping set for 26.1+)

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
