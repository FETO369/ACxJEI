# ACxJEI

A small client-side Minecraft **1.21.1 / NeoForge** mod that keeps the search fields of **AnvilCraft** storage screens and **Just Enough Items (JEI)** in sync. Type in either box and the other follows.

> Current version: **0.1a** (early release). [中文说明](README.md)

## Preview

![The AnvilCraft crate query 561561 is mirrored in JEI's search box](docs/images/search-sync-demo.png)

The `561561` query entered in AnvilCraft's crate search box is mirrored in JEI's search box (bottom right).

## Features

- **Two-way text synchronization** for typing, deleting, pasting, clearing, and committed IME input.
- **JEI wins on open:** when an AnvilCraft storage screen is opened, its search box adopts the current JEI query and runs AnvilCraft's normal filter/sort path. An empty JEI query clears the storage query.
- **No sync after closing:** changing JEI search while no storage screen is open does not rewrite the saved AnvilCraft storage search. Reopening attaches the screen again.
- **Longer queries:** AnvilCraft's box normally allows 32 characters and JEI allows 128. While a storage screen is open, ACxJEI temporarily raises that box's limit so synced text is not silently truncated.
- **No extra runtime libraries:** integration uses JEI's public `IIngredientFilter` API and a small Mixin accessor for AnvilCraft's own search widget.

## Compatibility

| Component | Version |
| --- | --- |
| Minecraft | 1.21.1 |
| NeoForge | 21.1.268 or a newer build for Minecraft 1.21.1 |
| AnvilCraft | 1.6.0 (declared range `>=1.6.0, <1.7.0`) |
| JEI | 1.21.1, 19.70.0.469 or newer (compiled against that public API) |
| ACxJEI | 0.1a |
| Java | The mod targets Java 21; run the game with a JDK supported by your NeoForge build |

## Install

1. Install NeoForge 21.1.268, AnvilCraft 1.6.0 and JEI for Minecraft 1.21.1.
2. Download `ACxJEI0.1a.jar` from this repository's **Releases** page, or build it from source.
3. Put the JAR in the client's `mods` directory and start the game.
4. Check that `ACxJEI 0.1a` appears in the mod list.

This is a client feature; a dedicated server does not need it and the mod performs no server-side synchronization.

## Use

Open a supported AnvilCraft storage screen, such as a crate, container or interdimensional storage station that uses `StorageScreen`. The first client tick after opening copies JEI's current search into AnvilCraft. After that, edit either search field.

ACxJEI synchronizes **text, not search semantics**. JEI supports multi-term and exclusion queries, `@mod` and `#tag`; AnvilCraft has its own matching rules. Complex queries are copied verbatim, so result lists are not guaranteed to match. Only normal, non-preview `StorageScreen` instances are supported; hover quick-search popups, ordinary chests and other mods' containers are not.

## Build from source

Requirements: JDK 21 for the Gradle toolchain and network access for the first dependency download.

```powershell
powershell.exe -NoProfile -ExecutionPolicy Bypass -File scripts/fetch-anvilcraft.ps1
.\gradlew.bat clean build                 # output: build\libs\ACxJEI0.1a.jar
```

On Linux or macOS use `sh scripts/fetch-anvilcraft.sh` and `./gradlew clean build`. The wrapper is pinned to Gradle 9.7.1 with its distribution checksum. AnvilCraft and JEI are compile-only dependencies and are not redistributed in the output JAR.

See [architecture](docs/architecture.md), [testing](docs/testing.md) and [troubleshooting](docs/troubleshooting.md) for details. The project is licensed under the [MIT License](LICENSE).
