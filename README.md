# Flashback Forge 1.20.1 — SBW

A fork of [tatuto-riku/Flashback-Forge-1.20.1](https://github.com/tatuto-riku/Flashback-Forge-1.20.1), the unofficial Forge 1.20.1 port of Moulberry's [Flashback](https://github.com/Moulberry/Flashback), made to record cinematics with [Superb Warfare](https://www.curseforge.com/minecraft/mc-mods/superb-warfare), Brimm Armors and TACZ.

> [!IMPORTANT]
> This is not an official Flashback release. Do not ask for support in the official Flashback channels.

## What this fork adds

- **Right entities and items in replays.** Replays now save the world's Forge registry ids, so modded entities and items keep their own ids. Before, an SBW plane could come back as a wheelchair, or a helmet as a gun.
- **SBW vehicles show up.** Vehicles spawned through Forge's spawn packet (all SBW vehicles) now exist in the replay, whether you started recording before or after getting in.
- **Vehicles you drive move.** The plane or vehicle you pilot is recorded at its real position instead of staying frozen where it spawned.
- **TACZ effects.** Your own muzzle flash, shot and reload sounds, and TaCZ Eject shells are recorded (TACZ never sends them back to the shooter).
- **Right-click entity menu.** The entity picker (Copy UUID, etc.) aims correctly with Oculus and Distant Horizons installed.
- **Smooth entity tracking in exports.** A camera tracking a fast entity (a plane) no longer stutters in the exported video.
- **No crash at launch** when the pause menu opens before Flashback's config is loaded.

## Requirements

Minecraft 1.20.1, Forge 47.4.10 or newer, Java 17. Client-side only.

## Building

```
./gradlew build
```

Install `build/libs/flashback-1.0.2.jar` (not the `-slim` jar) and remove any other Flashback jar from the mods folder.

## Credits and license

- Flashback was created by [Moulberry](https://github.com/Moulberry/Flashback).
- Forge 1.20.1 port by [tatuto-riku](https://github.com/tatuto-riku/Flashback-Forge-1.20.1).

This project uses Flashback's custom license, see [LICENSE.md](LICENSE.md). Redistribution is not permitted.
