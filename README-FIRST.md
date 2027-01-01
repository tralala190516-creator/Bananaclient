# Bananaclient Full Meteor 26.2 Setup

This installer prepares a complete local source tree from the public 26.2 community fork of Meteor Client.

## What this setup does

1. Downloads the full source from `RainMT-dv/meteor-client-26.2`, branch `26.2-update`.
2. Keeps the upstream source files, module implementations, original notices and GPL-3.0 `LICENSE`.
3. Changes the Fabric display name to **Bananaclient**.
4. Changes the output JAR name to `bananaclient`.
5. Changes the accent color metadata to yellow/gold.
6. Adds a GitHub Actions workflow that builds the JAR and uploads both the JAR and full source archive.

The internal Fabric mod ID stays `meteor-client` so upstream resource, mixin and integration identifiers continue to match.

## How to use on Windows

1. Extract this setup ZIP to a folder, for example Desktop.
2. Open that extracted folder in File Explorer.
3. Right-click `prepare-bananaclient.ps1` and choose **Run with PowerShell**.
   - If Windows blocks it, open PowerShell in this folder and run:
     `powershell -ExecutionPolicy Bypass -File .\prepare-bananaclient.ps1`
4. The script creates `Bananaclient-full-source`.
5. Open that new folder and upload **all its contents** (including hidden `.github`) to the root of your GitHub repository.
6. Commit the files. Open **Actions** on GitHub.
7. When the workflow succeeds, download `Bananaclient-Minecraft-26.2` from Artifacts. The full source is a separate `Bananaclient-26.2-source` artifact.

## Important licensing and safety notes

This is not an independent recreation of Meteor Client. It is a lightly rebranded build of an unofficial community fork for Minecraft 26.2. The original source includes code from Meteor Client, which is licensed under GPL-3.0. Keep the original `LICENSE` and copyright notices. If you distribute a modified JAR, make the corresponding source available under GPL-3.0.

The community fork is not an official Meteor Development release. Review the upstream source before running it. Multiplayer servers may restrict client mods or particular features; server rules still apply.

Upstream:
- https://github.com/RainMT-dv/meteor-client-26.2
- https://github.com/MeteorDevelopment/meteor-client
