# taintedmikes better pvphitboxes 1.3.3

A client-side Fabric mod that draws the real hitbox of **other players** — in cobwebs, while swimming,
crawling, gliding, or simply walking — with an optional tint and a crosshair highlight. Purely visual:
targeting, reach, collision and hit registration are untouched, and blocks hide it exactly like F3+B.

## Download

Pick the file whose `+…` suffix matches your Minecraft version.

| Minecraft | File |
|---|---|
| 1.21, 1.21.1 | `BetterPvpHitboxes-1.3.3+1.21-1.21.1.jar` |
| 1.21.2, 1.21.3 | `BetterPvpHitboxes-1.3.3+1.21.2-1.21.3.jar` |
| 1.21.4 | `BetterPvpHitboxes-1.3.3+1.21.4.jar` |
| 1.21.5 | `BetterPvpHitboxes-1.3.3+1.21.5.jar` |
| 1.21.6 – 1.21.8 | `BetterPvpHitboxes-1.3.3+1.21.6-1.21.8.jar` |
| 1.21.9, 1.21.10 | `BetterPvpHitboxes-1.3.3+1.21.9-1.21.10.jar` |
| 1.21.11 | `BetterPvpHitboxes-1.3.3+1.21.11.jar` |
| 26.1 – 26.1.2 | `BetterPvpHitboxes-1.3.3+26.1.jar` |
| 26.2 | `BetterPvpHitboxes-1.3.3+26.2.jar` |
| 26.3 | `BetterPvpHitboxes-1.3.3+26.3.jar` |

## Install

1. Install **Fabric Loader** for your Minecraft version.
2. Put **Fabric API** in your `mods` folder.
3. Put the jar above in the same `mods` folder.
4. Optional: install **Mod Menu** to open the settings screen from the mod list. The settings also
   live in `config/betterpvphitboxes.json`.

Java 21 is required for the 1.21.x builds; the 26.x builds need Java 25.

## Settings

Mod Menu → **taintedmikes better pvphitboxes**. Two pages: **Triggers** (master switch and its key
binding, then Cobwebs, Swimming, Crawling, Gliding and Walking, each with a colour) and **Overlay**
(line width, distance from 1 to 64 blocks, tint, target highlight, reset). Everything is saved
immediately.

## Notes

- Other players only — never you, never mobs.
- No gameplay changes, no server involvement, no wallhack.
- Some servers treat client-side hitbox overlays as against their rules; check before using it on a
  competitive server.

made by **taintedmike**. MIT licence. Source: <https://github.com/taintedmike-dev/BetterPvpHitboxes>
