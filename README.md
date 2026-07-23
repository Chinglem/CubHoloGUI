# CubHoloGUI (Fabric)

This mod adds **VRChat-like world-space UI dragging** for Vivecraft:

- Open any Minecraft UI in Vivecraft VR mode.
- A small `M` button at top-right: press-and-hold it to move the UI.
- A small `H/L` button at top-right toggles delayed head-follow mode (`L` = on).
- Head-follow uses smooth lag (about a few seconds), not instant lock.
- UI position/rotation changes are temporary and reset when UI is closed or reopened.
- Enable/disable CubHoloGUI in `Mod Menu -> CubHoloGUI -> Config`.

## Current target

- Minecraft: `26.2`
- Fabric Loader: `0.19.x`
- Fabric API: `0.155.2+26.2`
- Vivecraft: classes from `VivecraftMod` (`org.vivecraft.client_vr.*`) accessed by reflection

## Build

```bash
gradle build
```

Built jars are copied to `output/` in the project root after each build.

If your environment uses another MC/Fabric/Vivecraft version, update `gradle.properties`.
