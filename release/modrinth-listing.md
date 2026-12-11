# Modrinth listing — copy/paste text

Paste each block into the matching field on the project page. Nothing here is auto-filled.

---

## Project name

```
taintedmikes better pvphitboxes
```

---

## Summary (search-result line, must stay under 256 characters)

```
Outlines other players' hitboxes in cobwebs, while swimming, crawling, gliding or walking — optionally tinted, with the crosshair target in its own colour. Purely visual: targeting, reach and hit registration are untouched.
```

---

## Description (project page body, markdown)

```markdown
Five situations make another player's hitbox almost impossible to judge by eye: they are caught in a
cobweb, they are swimming, they are crawling through a gap, they are gliding past on an elytra, or they
are simply walking up to you. This mod draws the real outline of their box in exactly those cases, and
nowhere else — vanilla's **F3+B** overlay, narrowed to the moments you actually need it.

## What it does

- Outlines **other players** while they are **standing in a cobweb**.
- Outlines them while they are **swimming**.
- Outlines them while they are **crawling** through a one-block gap on dry land — the state Minecraft
  gives a player who no longer fits standing up, and which it draws with the same pose as swimming.
- Outlines them while they are **gliding on an elytra**. Creative flight, where a player only hovers,
  has no state of its own, so that is not covered.
- Outlines them while they are **walking or standing** — the fallback for any other player at all,
  with its own switch and colour of its own.
- Recolours the box of whichever player is under your **crosshair**, without adding a box that would
  not otherwise be drawn.
- Optionally **tints the inside** of a highlighted box, at an opacity you choose, in whichever
  trigger's color applied — so a player is not just outlined but visible through the box.
- Lets you **limit the distance** boxes are drawn at — 1 to 64 blocks in half-block steps, 64 by
  default — so a busy server stays readable and cheap.
- Comes with a **key binding** that flips the whole overlay on and off and says which way it went in
  the action bar, for when opening a menu is not practical. It is set from the mod's own settings
  screen: the **Key** button next to the master switch waits for the next key you press.
- Nothing else: no mobs, no items, and never your own hitbox.

## What it does not do

- **No gameplay changes.** Targeting, reach, collision and hit registration are untouched.
- **No wallhack.** The outline and the tint are both hidden behind blocks exactly like F3+B.
- **No server involvement.** Client-side only, works on any server, sends nothing.

## Settings

**Mod Menu → taintedmikes better pvphitboxes**: two pages. **Triggers** holds a master switch with its
key binding beside it, then a switch and a colour for each of the five triggers — **Cobwebs**,
**Swimming**, **Crawling**, **Gliding** and **Walking**. **Overlay** holds line width beside the draw
distance, the tint, the target highlight, and reset to defaults. Saved to
`config/betterpvphitboxes.json`.

Each colour is picked from a colour wheel — a ring of every hue, with a square of light and dark shades
inside it — and every trigger's row shows a small swatch of what it is set to. The five colours are
independent: a player caught in a cobweb, a player swimming, a player crawling, a player gliding and a
player simply walking can all look completely different. The target highlight has its own colour as
well.

**Distance** is the other half of that row: boxes are only drawn for players within that many blocks,
from 1 up to 64 in half-block steps. It starts at 64, which is far enough that a box is not visible on
screen anyway, so you can leave it alone; turning it down is for crowded servers, where a dozen outlines
at once is harder to read than the five you care about.

The tint is the last row: a switch, and an opacity slider that greys out while the switch is off. It
takes the color of whichever trigger matched, so there is no extra color to choose, and it stays
see-through on purpose — you want to see the player inside the box, not a solid block. It is off by
default, and starts at 35% when you turn it on.

The **target highlight** is a switch and colour of its own, on the Overlay page: while it is on,
whichever player is under the crosshair is drawn in that colour instead of their state's. It only
recolours a box that is already being drawn — it never adds one — and it reads the crosshair the game
has already worked out, so no extra raycast is made.

The key binding starts **unbound** and is set from the mod's own screen: the **Key** button on the top
row waits for the next key you press, with Escape to back out and Backspace to clear it. A key that
another action already used is taken off that action, the same rule the game's own Controls screen
applies. It is listed in **Options → Controls** too, under *taintedmikes better pvphitboxes*, so
either place works; pressing it flips the master switch, saves it straight away and reports the new
state in the action bar. Like any Minecraft key binding, it responds while no menu is open.

Beside the rows, when the window is wide enough, there is a **sample**: your own skin with nothing
worn or held but the elytra that belongs to the flying state — standing in a cobweb while the Cobwebs
state is the one chosen — and a button under it for each state: Cobwebs, Crawling, Swimming, Gliding and
Walking. A button puts the model into that state's pose and redraws the box around it in that trigger's
color, at your line width and tint opacity, so a color, a width or an opacity can be judged — and the
states compared — without needing another player to walk past. The box keeps the world's shape *and* its
place: the game never moves a lying model, it only turns it about the player's own origin, so the box
really is the small square at their feet with the body stretched out in front of it — which is exactly
why a swimming or gliding player's hitbox is so much easier to misjudge than it looks. The sample is
scaled so the body and the box together fit, and the cursor swings it: the standing model turns to face
the cursor, and a lying one pivots about its box. The model is a copy of you, so your armor and held
items never appear and your real pose is never touched. On the title screen it is an empty panel, since
there is no player to copy. A narrow window drops it and keeps the rows.

## Requirements

Minecraft 1.21 – 1.21.11 on Fabric, plus 26.1 – 26.3 · Fabric API required · Mod Menu optional ·
Java 21 (Java 25 for the 26.x builds).

## Downloading

One file per Minecraft version range. The part after the `+` in the file name says which version it
is for:

| File name ends with | Minecraft |
|---|---|
| `+1.21-1.21.1` | 1.21 – 1.21.1 |
| `+1.21.2-1.21.3` | 1.21.2 – 1.21.3 |
| `+1.21.4` | 1.21.4 |
| `+1.21.5` | 1.21.5 |
| `+1.21.6-1.21.8` | 1.21.6 – 1.21.8 |
| `+1.21.9-1.21.10` | 1.21.9 – 1.21.10 |
| `+1.21.11` | 1.21.11 |
| `+26.1` | 26.1 |
| `+26.2` | 26.2 |
| `+26.3` | 26.3 |

Some servers treat client-side hitbox overlays as against their rules — check before using it
somewhere competitive.

Made by **taintedmike**. MIT licence.
```

---

## Changelog for the 1.3.3 version entries

Use the same changelog on all ten entries.

```markdown
Two new options, both off by default, so the boxes look exactly like 1.2.2 did.

This is also the release that renames the mod to **taintedmikes better pvphitboxes** and adds the
26.x builds; the new mod id means a fresh settings file on first launch.

### Added

- **Walking / standing trigger.** Outlines every other player who is not in one of the four states -
  the player you are simply walking up to - with its own switch and its own colour, the way the
  other four have. It is the fallback, so a player in a cobweb, swimming, crawling or gliding still
  gets that state's colour and switch. Spectators are left out.
- **Target highlight.** While it is on, the box of whichever player is under the crosshair is drawn
  in its own colour instead of its state's, so the one you are pointing at stands out. It recolours a
  box that is already being drawn; it never adds one, and it uses the crosshair the game has already
  worked out, so no extra raycast is done.

### Changed

- The settings screen is now split over two pages - **Triggers** and **Overlay** - because the two
  new rows did not fit above the buttons on the shortest window the game allows. Switching pages is
  instant and the page you were on survives a resize.
- The sample gained a fifth state, Walking, shown as a standing player with no cobweb around them.
- **The line is thinned with distance**, never below one pixel, so a box on a far player stops
  covering them while staying their real size.
- **The draw distance slider goes down to one block and moves in half blocks.** Eight blocks was
  more than anyone needs for a box at arm's length, and a whole-block step was too coarse up close.

### Still true

- Purely visual and client-side. Targeting, reach, collision and hit registration are untouched, and
  the outline and the tint both stay hidden behind blocks exactly like F3+B.
- Other players only - never you, never mobs.
- Works on Minecraft 1.21 through 1.21.11, plus 26.1 through 26.3.
```

---

## Changelog for the 1.2.2 version entries

Use the same changelog on all seven entries.

```markdown
The sample on the settings screen now shows a player standing in a cobweb the way the game does.

### Changed

- **The cobweb sample fills its panel.** It is fitted to the cobweb it stands in - a block wide and
  two blocks tall, which is the space a player caught in one fills - instead of to the width of the
  panel, so the player is a third bigger and their skin is readable at a glance.
- **The web no longer buries the player.** The strands in front of the sample are drawn fainter, and
  faintest over the head, so the face and the body show through the web the way they do in the world
  instead of disappearing behind it. This is what made a dark skin look like a black shape.
- **The web is drawn even with no player in it.** The panel always shows the cobweb behind the box,
  so the sample still says what the box is for before you have joined anything.

### Note

- The sample is a copy of the player you are currently in a world as, so it appears once you are in
  one. On the title screen, before any world has been joined, the panel shows the box and its web
  rather than a player.

### Still true

- Purely visual and client-side. Targeting, reach, collision and hit registration are untouched, and
  the outline and the tint both stay hidden behind blocks exactly like F3+B.
- Other players only - never you, never mobs.
- Works on Minecraft 1.21 through 1.21.11.
```

---

## Changelog for the 1.2.1 version entries

Use the same changelog on all seven entries.

```markdown
The sample on the settings screen now shows the poses it is supposed to show.

### Fixed

- **The sample player stands in a real cobweb.** It used to be a drawing of one, drawn from single
  pixels. It is now the game's own cobweb, taken straight out of the game and put on the faces of
  the two blocks the sample player is standing in, so the strands run across them the way they do
  in the world and the player is seen through the holes.
- **The three lying states are real 3D models again.** The sample is a copy of you, and nothing ever
  ticks a copy, so the counters the game blends a pose with stayed at zero: the swimming, crawling and
  gliding states were a standing model rolled on its side, and the box was drawn off by itself
  instead of on the body. The copy now answers for itself — how far it has leaned over, how long it
  has been gliding, and whether the elytra is out — so each state reads as the pose it is: a player
  lying face down swimming or crawling, and a player gliding with their elytra on and its wings out.
- **The box sits where the game puts it.** With the model lying down properly, the box is drawn around
  the middle of the body for a swimmer or a crawler, and at the feet for a glider, which is what the
  game does with the model.
- **The outline starts thinner.** A new install draws the box at the thinnest the **Line width**
  slider goes, so it reads as a line around the player rather than a slab over them. An existing
  settings file keeps the width it had.
- **No name tag over the sample.** On the versions that draw the sample the old way, the copy still
  had your name over its head. There is nothing over it now.

### Upgrading

- Nothing to do. Your existing settings file is read as-is and nothing about the overlay itself has
  changed — only the picture of it in the settings screen.

### Still true

- Purely visual and client-side. Targeting, reach, collision and hit registration are untouched, and
  the outline and the tint both stay hidden behind blocks exactly like F3+B.
- Other players only - never you, never mobs.
- Works on Minecraft 1.21 through 1.21.11.
```

---

## Changelog for the 1.2.0 version entries

Use the same changelog on all seven entries.

```markdown
The outline color is now set per trigger, so a player caught in a cobweb, a player swimming, a player
crawling and a player gliding can all look completely different, and crawling and gliding are triggers
of their own.

### Added

- **Crawling as a third trigger.** Crawling on dry land used to be covered by the swimming switch,
  because Minecraft gives a crawling player the same pose as a swimming one. It now has its own
  on/off switch and its own color, so the two can be told apart or turned on separately.
- **Gliding as a fourth trigger.** A player gliding on an elytra now gets an outline too, with its own
  switch and its own color. Creative flight is not covered, because a player who is only hovering has
  no state to detect.
- **A color picker for each trigger.** "Cobweb Hitbox Color", "Swimming Hitbox Color", "Crawling
  Hitbox Color" and "Gliding Hitbox Color" are set separately, from a color wheel: a ring of every
  hue, with a square of light and dark shades inside it. Click or drag to pick, and each row in the
  settings shows a swatch of the color it is set to.
- **An optional tint.** Turn it on and the inside of a highlighted box is filled in translucently, at
  an opacity you set with a slider. The tint uses that trigger's own color, so there is no extra color
  to pick, and it is off by default — an upgrade looks exactly like before until you switch it on.
- **A key binding to toggle the overlay.** Pressing it flips the master switch, saves it immediately,
  and says which way it went in the action bar. It starts unbound and can be set either from the
  mod's own settings screen — the **Key** button next to the master switch — or from Options →
  Controls, where it is listed under *taintedmikes better pvphitboxes*.
- **A draw distance.** A **Distance** slider next to **Line width** keeps boxes to players within 8 to
  64 blocks. It starts at 64, so nothing changes unless you move it; turning it down keeps a busy
  server readable.
- **A sample on the settings screen.** Beside the rows is your own skin, wearing nothing but the elytra
  that belongs to the flying state, with a button under it for each of the four states. Pressing one puts
  the model into that state's pose and draws the box around it in that trigger's color, at your line
  width and tint opacity: standing in a cobweb, lying face down swimming or crawling, or gliding with the
  elytra on. The lying states are turned side-on so the pose can be read, and the box is drawn where the
  game really puts it — at their feet, with the body stretched out ahead of it — with the pair scaled to
  fit the panel; the cursor swings the sample, and the Cobwebs state stands the model in a web. It is a
  copy of you rather than you, so your armor and held items never appear and your pose is never touched,
  and the box is the same shape the overlay draws in the world. On the title screen the panel is empty,
  since there is no player to copy.

### Changed

- The three Red/Green/Blue sliders on the main screen are gone. A color is now picked from the wheel
  instead, so setting one is a click rather than three sliders.
- The settings screen is now one row per trigger — that trigger's switch on the left, its color on the
  right — which keeps all four triggers above the **Reset to defaults** and **Done** bar even in a
  small window. Rows spread further apart in a taller one.
- The settings screen gained a row of its own for the tint, which is now the last row before the Reset
  and Done bar. The master switch also shares its row with the key binding that flips it, so the
  shortcut can be set and changed without leaving the screen. Line width shares its row with the new
  distance slider, which is what keeps the screen at seven rows in a small window.
- All four colors start white, so an upgrade looks exactly like 1.1.0 until you change something.
- The mod is now called **taintedmikes better pvphitboxes**, so the project page and the file
  names say all four triggers. It is the same mod: the settings file, the on/off switches and the line
  width all carry over untouched.

### Upgrading

- Nothing to do. Your existing settings file is read as-is: the single color you had becomes the
  color of *every* trigger, and the line width and the on/off switches are kept.

### Still true

- Purely visual and client-side. Targeting, reach, collision and hit registration are untouched, and
  the outline and the tint both stay hidden behind blocks exactly like F3+B.
- Other players only - never you, never mobs.
- Works on Minecraft 1.21 through 1.21.11.
```

---

## Upload checklist

1. Project **name** → above. Set the URL slug to `better-pvphitboxes`.
2. **Summary** → above.
3. **Description** → above.
4. **Icon** → `release\icon.png` (same file as `common\src\main\resources\assets\betterpvphitboxes\icon.png`).
5. **Versions** → upload the ten `BetterPvpHitboxes-1.3.3+….jar` files as ten separate
   entries, `1.3.3`, channel Release,
   loader Fabric, Fabric API required, Mod Menu optional, each tagged with the Minecraft versions
   in the table above. The three `+26.x` builds need Java 25.
6. Upload **1.3.3** as the first version on this project. The name, mod id and package are new, so
   there are no earlier version entries to keep.
7. **Gallery** → optional, but a project with no images looks unfinished. `release\gallery-inworld.png`
   is the overlay itself: another player standing in a cobweb with the box and its tint around them,
   taken in a real client with the HUD and name tags hidden. It is the one image that shows what the
   mod does, so put it first. `release\gallery-settings.png` and `release\gallery-colors.png` are the
   settings screen with the tint off as it ships, and the same screen with each trigger on its own
   color and the tint switched on at 40% — the sample panel is on the right in both, standing in its
   web on the defaults shot.
   `release\gallery-gliding.png` is the same panel with the **Gliding** button chosen: the model lying
   face down in its elytra, turned side-on with the box at its feet, which is the clearest single frame
   of the per-state sample.
   `release\gallery-color-wheel.png` and
   `release\gallery-color-wheel-custom.png` are the picker showing a named color and a custom one.

