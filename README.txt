# Bananaclient — Module Click Toggle Fix

This patch is for the full Meteor-derived Minecraft 26.2 source tree created by
`Bananaclient-Full-Meteor-26.2-Setup.zip`.

## What it does

In the GUI module widget:
- Left-click calls `module.toggle()` to turn that module ON/OFF.
- Right-click opens that module's settings.

The upstream Meteor GUI already uses this behavior. This patch verifies it and
repairs the `onPressed(int button)` method if it is missing or different.

## Apply it

1. Extract this ZIP.
2. Copy `fix-module-click-toggle.ps1` into the root of `Bananaclient-full-source`
   (the same folder that contains `gradlew` and `src`).
3. Run the script with PowerShell from that folder:
   `powershell -ExecutionPolicy Bypass -File .\fix-module-click-toggle.ps1`
4. Commit the changed `WMeteorModule.java` file to GitHub.
5. Run GitHub Actions again.

In Minecraft, open the GUI, choose Render, then **left-click Xray** to activate/deactivate it.
Right-click Xray opens its settings.

Note: Xray's implementation comes from the full Meteor-derived source project. This
patch only ensures the GUI click behavior; it does not add Xray to a minimal starter mod.
Follow the source project's GPL-3.0 license and keep its original notices.
