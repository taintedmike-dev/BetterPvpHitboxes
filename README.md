# taintedmikes better pvphitboxes — multi-version build

One source tree that produces a working jar for every Minecraft release from **1.21 through
1.21.11**, plus a second project under `mc26/` for **26.1 through 26.3**.

## Download

Ready-built jars are attached to the
**[latest release](https://github.com/taintedmike-dev/BetterPvpHitboxes/releases/latest)**. Pick the one
whose `+…` suffix matches your Minecraft version:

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

To install: install **Fabric Loader** for that Minecraft version, put **Fabric API** in the `mods`
folder, then put this jar beside it. **Mod Menu** is optional and only adds an entry to open the
settings screen. Java 21 is required for 1.21.x; the 26.x builds need Java 25.

Everything below is about working on the source — the layout, the renderer eras, the build targets and
the checks behind each release.

## What it does

Outlines the hitbox of **other players** while any one of five things is true:

- they are standing in a cobweb;
- they are swimming through water;
- they are crawling through a gap on dry land, which vanilla draws with the same swimming pose as
  swimming itself — the mod tells the two apart by whether the player is touching water, which is the
  test vanilla's own `Entity#isCrawling()` makes;
- they are gliding on an elytra, which vanilla gives a pose of its own. Creative flight is **not**
  covered: a player hovering that way (double-tapping jump in creative mode) keeps the standing pose,
  so there is no state to detect;
- they are walking or standing — the fallback, so any other player at all gets a box if that switch is
  on.

Each trigger has its own switch **and its own outline color**, all of them under one master toggle that
can also be flipped from a key binding (unbound until one is set in Options → Controls, where it is
listed under *taintedmikes better pvphitboxes*, or from the settings screen itself). The inside of
a highlighted box can optionally be **tinted** as well, at an opacity of its own, in the color of
whichever trigger matched. The player under the **crosshair** can be recoloured on top of that, in a
color of its own. Boxes can be limited to players within a chosen **distance** — 1 to 64 blocks in
half-block steps, 64 by default, which is past the point where a box is still visible, so it costs
nothing to leave alone.

It stays purely visual: targeting, reach, collision and hit registration are untouched, and both the
outline and the tint are occluded by blocks exactly like vanilla's own F3+B overlay, so it is not a
wallhack.

## Why this exists

The mod was originally written for Minecraft 1.21.11, where it draws using vanilla's *gizmo*
debug-drawing API (`GizmoDrawing` / `DrawStyle`). That API is **new in 1.21.11** — it does not exist
in 1.21.10 or anything earlier. So no other version is a version-number bump; each older version
needs a different way of drawing the box.

Rather than fork the project per version, everything is shared except the renderer.

## Layout

| Path | What it holds |
|---|---|
| `common/` | Everything that is the same on every version: the entrypoint, target selection and its per-tick cache (`HighlightTracker` — decides who gets an outline, and in which color), the config and its JSON persistence, the settings screens, the web drawn behind the sample (`PreviewWeb`, plain rectangles so it needs no texture of its own), the Mod Menu integration, and the resources (icon, lang, `fabric.mod.json`). |
| `renderers/<era>/` | One renderer implementation per rendering API era. Each era is a single file, `BetterPvpHitboxesRenderer.java`. |
| `guiinput/<era>/` | One way of receiving the mouse per input API era. Each era is a single file, `WheelInputScreen.java`, and it is needed only because the color wheel is drawn straight into the screen instead of being wrapped in a widget. |
| `keyinput/<era>/` | One way of receiving a keystroke per input API era. Each era is a single file, `KeyCaptureScreen.java`, the small screen that takes the next key pressed and gives it to the overlay toggle. |
| `keybinds/<era>/` | One way of naming a key binding's category per keybinding API era. Each era is a single file, `ToggleKey.java`, needed because that category is a plain translation key up to 1.21.8 and a `KeyBinding.Category` built from an identifier from 1.21.9. |
| `poses/<era>/` | One name per era: `GlidePose`, the class holding the `EntityPose` constant that means "gliding on an elytra", which Yarn renamed in 1.21.2. |
| `glide/<era>/` | One way of counting a gliding player per era: `PreviewPlayerGlide`, the copy of the player the settings sample draws, which supplies the counter the renderer blends the glide in with. Yarn renamed that counter at the same line it renamed the pose, so the era follows the pose's. |
| `webtex/<era>/` | One way of drawing the cobweb texture per era: `PreviewWebTexture`, which puts the game's own cobweb sprite on the screen. The call that draws a sprite changed shape three times, so there are four of them. |
| `previews/<era>/` | One way of getting a skin per skin-getter era: `PreviewPlayer`, the copy of the player the settings sample draws, which overrides the getter Yarn renamed in 1.21.9 so the copy wears the player's own skin instead of a default one. |
| `previewrender/<era>/` | One way of drawing that copy per GUI entity-rendering era: `PreviewRenderer`, which does vanilla's inventory-preview arithmetic and adds the quarter turn the lying poses need. Three eras, because the GUI drew entities immediately up to 1.21.5, handed them over as render states from 1.21.6, and fetched those states from the render manager from 1.21.9. |
| `versions/<target>/` | One Gradle subproject per build target. Each is a few lines: which Minecraft version, which mappings, which Fabric API, which Mod Menu, which renderer era, which input era, which pose era, which preview eras, and which Minecraft versions the resulting jar claims to support. |
| `gradle/target.gradle` | The shared build logic those subprojects apply. |
| `release/` | Copies of the built jars, ready to upload. |

## Build targets

A target covers a whole Minecraft release series, because the patch releases inside a series share a
class layout, so one jar runs on all of them. This mirrors how Mod Menu itself groups its releases.

| Target | Jar runs on | Renderer era | Input era | Pose era | Preview era | Mod Menu |
|---|---|---|---|---|---|---|
| 1.21.1 | 1.21, 1.21.1 | `eraB1` | `legacy` | `fallFlying` | `immediate` | 11.0.5 |
| 1.21.3 | 1.21.2, 1.21.3 | `eraB2` | `legacy` | `gliding` | `immediate` | 12.0.1 |
| 1.21.4 | 1.21.4 | `eraB2` | `legacy` | `gliding` | `immediate` | 13.0.4 |
| 1.21.5 | 1.21.5 | `eraB3` | `legacy` | `gliding` | `immediate` | 14.0.2 |
| 1.21.8 | 1.21.6, 1.21.7, 1.21.8 | `eraB3` | `legacy` | `gliding` | `deferredOld` | 15.0.2 |
| 1.21.10 | 1.21.9, 1.21.10 | `eraC` | `modern` | `gliding` | `deferredNew` | 16.0.1 |
| 1.21.11 | 1.21.11 | `eraD` | `modern` | `gliding` | `deferredNew` | 17.0.1 |

That is **7 jars for 12 Minecraft versions**, plus three more for 26.1 – 26.3 under the separate
`mc26/` project (see *The 26.x tree*).

## The renderer eras

Every era draws at `WorldRenderEvents.BEFORE_DEBUG_RENDER` — the same point in the frame at which
vanilla draws its own F3+B hitboxes — and every era leaves occlusion **on**, so the outline is
hidden by walls exactly like a vanilla debug hitbox. Drawing it through blocks would make this a
wallhack, which is why that is non-negotiable.

What differs is the drawing call and a few surrounding API names:

| Era | Versions | Fabric event package | Box drawing | Tick method | Entity position |
|---|---|---|---|---|---|
| `eraB1` | 1.21 – 1.21.1 | `rendering.v1` | `WorldRenderer.drawBox(MatrixStack, …)` | `getTickDelta` | `getPos()` |
| `eraB2` | 1.21.2 – 1.21.4 | `rendering.v1` | `VertexRendering.drawBox(MatrixStack, …)` | `getTickDelta` | `getPos()` |
| `eraB3` | 1.21.5 – 1.21.8 | `rendering.v1` | `VertexRendering.drawBox(MatrixStack, …)` | `getTickProgress` | `getPos()` |
| `eraC` | 1.21.9 – 1.21.10 | `rendering.v1.world` | `VertexRendering.drawBox(MatrixStack.Entry, …)` | `getTickProgress` | `getEntityPos()` |
| `eraD` | 1.21.11 | `rendering.v1.world` | `GizmoDrawing.box(Box, DrawStyle)` | `getTickProgress` | `getEntityPos()` |

Two changes are easy to trip over if you add a new version later:

- `RenderTickCounter.getTickDelta` was renamed to `getTickProgress` in **1.21.5**.
- `VertexRendering.drawBox` changed from taking a `MatrixStack` to a `MatrixStack.Entry` in
  **1.21.9**.

An era's optional tint is drawn by that era's own call: `WorldRenderer.renderFilledBox`,
`VertexRendering.drawFilledBox` (which, unlike `drawBox`, kept taking the whole `MatrixStack` in
1.21.9), or — on 1.21.11 — the very same `DrawStyle` the outline uses, via `filledAndStroked`, one
style carrying a stroke and a fill together.

On the four eras that go through a vertex provider, the tint and the outline cannot be interleaved
per player. An `Immediate` provider keeps one layer open at a time: asking it for a second layer's
buffer **flushes** the first, and a flushed `BufferBuilder` throws `IllegalStateException: Not
building!` the next time it is written to. Holding the fill buffer, fetching the lines buffer and
then drawing the fill is therefore not a harmless reordering — it crashes the client on the first
frame that has a tinted box on screen. The first two-player run found exactly that on 1.21.1 and
1.21.3; the fix is two passes over the players: every tint first, then every outline, with the layer
switch in between doing the flushing. 1.21.11 does not have the problem because the one `DrawStyle`
call carries both shapes.

## The input eras

The same era split covers the three things that changed together in **1.21.9**:

- a screen receives the mouse as `mouseClicked(double, double, int)` up to 1.21.8, and as
  `mouseClicked(Click, boolean)` from 1.21.9 onwards;
- a screen receives a keystroke as `keyPressed(int keyCode, int scanCode, int modifiers)` up to
  1.21.8, and as `keyPressed(KeyInput)` from 1.21.9 onwards;
- a key binding's category is a translation key passed as a plain `String` up to 1.21.8, and a
  `KeyBinding.Category` built from an `Identifier` from 1.21.9 onwards.

`guiinput/legacy|modern/`, `keyinput/legacy|modern/` and `keybinds/legacy|modern/` therefore each
hold their one file, and a target's `inputEra` decides which of each pair is compiled in. Nothing
else about the picker, the key screen or the key differs between versions.

The two files of the keybind era are worth a sentence each, because they say the same thing two ways:

- legacy: the category *is* the translation key, so `"key.category.betterpvphitboxes.main"` is passed
  through as a string;
- modern: `KeyBinding.Category.create(Identifier.of("betterpvphitboxes", "main"))`, which both builds
  the category and registers it, and which derives the same translation key from the identifier
  (`key.category.<namespace>.<path>`).

Either way the mod's key ends up in its own group in Options → Controls rather than under
Miscellaneous, and one language entry names that group on every version.

## The pose eras

One more single-line era split, and for the same reason: the constant cannot be named once.

Yarn calls the pose a player holds while gliding on an elytra `EntityPose.FALL_FLYING` up to **1.21.1**
and `EntityPose.GLIDING` from **1.21.2** on. The rename is invisible at runtime — both spellings
compile to the same field (`class_4050.field_18077`), which is what all seven jars end up referencing
— but a compiler only knows the name its own mappings use, so `common/` cannot hold it.
`poses/fallFlying/` and `poses/gliding/` therefore each hold a `GlidePose` with that one constant, and
a target's `poseEra` decides which of them is compiled in.

It was worth checking rather than guessing: the `1.21.3` target also covers 1.21.2, so naming the
wrong constant there would have been a `NoSuchFieldError` at runtime rather than an outline that
quietly never appears. The 1.21.2 mappings were read directly to settle it
(`f bwr b field_18077 GLIDING`).

## The glide era

The sample on the settings screen is a *copy* of the player, and nothing ever ticks it. A gliding
player is drawn as a blend between the standing pose and the gliding one, and that blend is driven
by a counter on the entity: the number of ticks it has been gliding for. A copy that is never ticked
keeps that counter at zero, so it stands bolt upright however it is posed — which is exactly what
the sample used to do, and why the flying state looked like a standing model on its side.

`glide/old/` and `glide/new/` therefore each hold a `PreviewPlayerGlide`, which answers that counter
with ten — what a real glider has within a fifth of a second — whenever the copy is in the gliding
pose. Yarn renamed the counter on the same line it renamed the pose, so the era follows the pose's:
`getFallFlyingTicks()` up to 1.21.1 and `getGlidingTicks()` from 1.21.2 on.

Two further things have to be true for the sample to read as *gliding* rather than merely lying
down, and both of them are answered rather than set, because the game keeps them in a flag and in a
controller that only a tick advances:

- the game decides whether the elytra is out from a **flag** it sets when a player starts a glide,
  and the copy never starts one, so the copy answers the question from its own pose instead;
- the **wing angles** are worked out from the entity's own movement, and the copy never moves, so
  they are worked out again from the pose.

The second of those only exists from 1.21.2 on. 1.21.1 works the wings out inside the renderer
itself and reads the same counter, so the old era needs nothing beyond the counter and the flag.

## The web era

The cobweb the sample player stands in is the real one: the game's own cobweb sprite, taken from the
block atlas and stretched across the faces of the two blocks the player is caught in — the one at
their feet and the one at their head. Nothing about it is drawn by hand, so it looks exactly like the
web in the world, holes and all, and the player is seen through it.

The call that puts a sprite on the screen is the one thing left that changes shape between the
versions, and it changes four times:

| Era | Versions | How the sprite is drawn | Where the sprite comes from |
|---|---|---|---|
| `one` | 1.21 – 1.21.1 | `drawSprite(x, y, z, width, height, sprite)` | `MinecraftClient.getSpriteAtlas` |
| `two` | 1.21.2 – 1.21.5 | `drawSpriteStretched(RenderLayer.getOutline, …)` | `MinecraftClient.getSpriteAtlas` |
| `three` | 1.21.6 – 1.21.8 | `drawSpriteStretched(RenderPipeline.GUI_TEXTURED, …)` | `MinecraftClient.getSpriteAtlas` |
| `four` | 1.21.9 – 1.21.11 | `drawSpriteStretched(RenderPipeline.GUI_TEXTURED, …)` | `AtlasManager.getAtlasTexture` |

The layer in the second row is worth a note. Every other layer of that era wants a lightmap or a
normal that a screen draw has no way of supplying, and the game answers with a crash rather than a
picture. The one it uses for a block's outline is a plain translucent quad, which is what a web is,
and it was found by trying every layer of that version and keeping the ones that drew.

The last row is the one worth a note as well: from 1.21.9 the atlases are known by what they hold
rather than by the file they are stitched into, so the block atlas is `minecraft:blocks` and not
`minecraft:textures/atlas/blocks.png` — the file is still the file, but the name the atlas is
looked up by is the other one.

The sprite itself is `minecraft:block/cobweb` on every version, which is the name the block atlas
gives it in all of them.

## The preview eras

The sample player on the settings screen is assembled from two small per-era pieces, because the skin
it borrows and the way the GUI draws it changed at different points.

- `previews/legacy|modern/` holds a `PreviewPlayer` that hands over the real player's skin. The getter
  is called `getSkinTextures()` up to 1.21.8 and `getSkin()` from 1.21.9; the inherited one looks the
  profile up in the player list and falls back to a default skin, so the sample overrides it and returns
  the player's own instead. A target's `inputEra` decides this pair too, since the rename falls on the
  same 1.21.9 line as the input changes.
- `previewrender/immediate|deferredOld|deferredNew/` holds the drawing. Up to 1.21.5 entities are drawn
  immediately, so it is `InventoryScreen.drawEntity` that takes the camera rotation; 1.21.6 hands them
  over as render states, fetched from the entity's own renderer, and 1.21.9 fetches them from the render
  manager instead. All three do vanilla's arithmetic and add a quarter turn to the model, which the
  lying poses need: a lying player faces the camera, and without it the pose would be seen end-on as a
  small blob. A target's `previewEra` picks one.

## The settings screens

Three screens, none of which needs a configuration library to ship with the mod. The settings screen is
built from vanilla widgets; the picker paints itself out of plain rectangles; the key screen only has
to catch one keystroke.

- **`BetterPvpHitboxesConfigScreen`** — the screen Mod Menu opens. It has two pages, **Triggers** and
  **Overlay**, because the nine option rows do not fit above the buttons on the shortest window the
  game allows. *Triggers* holds the master switch beside the key that flips it, then one row per
  trigger: Cobwebs, Swimming, Crawling, Gliding and Walking. A trigger's row is its switch on the left
  and the button for its color on the right, that button being labelled with the color's name — or its
  hex code, when it is not one of the presets — and painting a small swatch of the color on its right
  hand end. *Overlay* holds line width beside draw distance, the tint switch and its opacity slider,
  and the target highlight switch beside its color. Line width and distance share a row because they
  are both rendering settings; the distance slider covers 1 to 64 blocks in half-block steps. The tint
  slider is greyed out while the tint is switched off, and there is no extra color to choose for the
  tint, because it takes the color of whichever trigger matched. Reset and Done share the bottom bar.
  The rows spread further apart the taller the window is, so a large window gets roomy rows rather
  than a bare patch under the last one, and the one-line hint is only drawn when the rows stop clear
  of it. Switching pages is instant and the page you were on survives a resize.

  In the margin beside the rows, when the window is wide enough to leave one, sits a **sample**: a dark
  panel holding the player's own model with nothing worn or held but the elytra that belongs to the
  flying state — standing in a cobweb while the Cobwebs state is the one on — and under it one button
  per state: Cobwebs, Crawling, Swimming, Gliding and Walking. Pressing a button puts the model into
  that state's pose and redraws the box around it in that trigger's color, at the live line width and
  tint opacity: a player standing in a cobweb, a player lying face down swimming or crawling (vanilla
  gives both the same pose, and the same 0.6 by 0.6 box), a gliding player wearing that elytra with its
  wings out, and a walking player standing with no web around them.
  Because nothing ever ticks the copy, it answers for itself the three things the game would
  otherwise have worked out by ticking it: how far the body has leaned over, how long the glide has
  been going, and whether the elytra is out — so each state reads as the real pose rather than as a
  standing model wearing it. The box keeps the
  shape the outline draws in the world, and the position too: the game never moves a lying model, it only
  turns it about the player's own origin, so a swimming player's box really is a small square at their
  feet with the body stretched out ahead of it. The sample is scaled so the body and the box together fit
  the panel — 2.1 blocks across for a lying one, its 1.8 length plus the half block the box adds behind
  the origin — and the cursor swings it: the standing model turns to face the cursor, and a lying one
  pivots about its box. The box is drawn at that same origin, so it is where the pivot is. The web is
  the real thing — the game's own cobweb sprite, taken from the block atlas and stretched across the
  faces of the two blocks the player is standing in. It is drawn in two halves: the whole of it
  behind the player, and the blocks in front of them as well, so the strands run across their body
  the way they do in the game, with the near face a little larger than the far one, which is what
  gives the web its depth. The model is a cached copy of the player built
  from the same skin, never
  the player itself, so the pose and the elytra are set on the copy and nothing the real player wears or
  holds can appear; its name tag is suppressed too. A swimming or gliding player faces the camera, so
  those states are shown a quarter turn round, which needs a small per-era renderer because vanilla's own
  preview only lets a model turn by about thirty degrees. On the title screen there is no player to copy,
  so the panel is left empty. A narrow window drops the panel and the hint together rather than
  overlapping them.
- **`HitboxColorScreen`** — the picker a color button opens. It is the wheel a drawing program has: a
  ring carrying every hue, with a square inside it holding the light and dark shades of the hue
  currently chosen. Click or drag either one; a marker on each shows where the selection sits, and a
  preview bar under the wheel shows the color together with its name (or its hex code). Changes apply
  to the world immediately; the file is written on close.
- **`KeyCaptureScreen`** — the small screen behind the `Key: …` button on the master row: press the key
  you want and it is bound to the overlay toggle. Escape backs out without changing anything, and
  Backspace or Delete unbinds it. It is the reason for the second half of the input-era split — the
  key arrives as three ints up to 1.21.8 and as a `KeyInput` record from 1.21.9 — and its binding work
  lives in one shared class, `ToggleKeyBinding`, because assigning a key is more than a field write:
  the key is cleared from any other action that had it, the table vanilla routes presses through is
  rebuilt (`setBoundKey` on its own only writes the field, so a key set without that refresh would
  look right in a menu and never fire), and `options.txt` is written immediately rather than when the
  game is closed.

All five trigger colors default to white, the look the mod had before the colors were split apart, and
the target highlight defaults to red so it stands out without any setup. The tint is off by default as
well, and starts at 35%, and the distance starts at the top of its range, so a fresh install looks
exactly like the one before it too.

The wheel is painted with `DrawContext.fill` rectangles rather than a generated texture. Filling
rectangles is the one drawing call that is identical on all seven targets, whereas a texture would
need upload and drawing calls that changed shape in 1.21.2, 1.21.6 and 1.21.9. It comes to about
5,700 rectangles a frame, but their colors are worked out once per window size — and once more per
hue change — and then replayed from an array, so a frame does no trigonometry. Reaching the mouse
needs one small per-era class, `WheelInputScreen`, because a screen's mouse methods take
`(double x, double y, int)` up to 1.21.8 and a `Click` record from 1.21.9. That is the same era
split the renderers use, wired the same way.

## Building

`JAVA_HOME` must point at a **JDK 21** (Loom 1.18+ wants JVM 25, which is why this project stays on
Loom 1.17.21).

```powershell
$env:JAVA_HOME="<path to a JDK 21>"
.\gradlew.bat build
```

Everything lands in `versions/<target>/build/libs/`. To build one target only:

```powershell
.\gradlew.bat :v1_21_1:build
```

Jars are named `<archives_base_name>-<mod_version>+<range>.jar`, for example
`BetterPvpHitboxes-1.3.3+1.21.6-1.21.8.jar`. The base name lives in `gradle.properties`.

The first build for a Minecraft version downloads that version's client jar, mappings, Fabric API
and Mod Menu, so it is slow; afterwards it is quick.

### Checking it in a world

The overlay only draws for **another** player, so checking it takes a server and two clients. Three
run configurations exist for that, declared in `gradle/target.gradle`:

| Task | What it starts |
|---|---|
| `:v1_21_11:runServer` | a dev server in `versions/1.21.11/run-server/` — flat world, offline mode, port 25599, RCON on 25575 |
| `:v1_21_11:runClientGuest` | the client that stands in the block, in `run-guest/`, joining on its own |
| `:v1_21_11:runClientHost` | the client that looks at it, in `run-host/`, joining on its own |

Each gets a directory of its own because `options.txt`, `logs/` and `screenshots/` belong to a single
instance; the paths are in `.gitignore`.

`tools/two-player.ps1 -Version 1.21.11` drives the whole thing: it starts those three, waits for both
joins, builds the scene over RCON (creative mode, a cobweb, both players teleported with the view
angle set, name tags hidden by a team), presses F2 through the window's message queue, and stops
everything again. Two details in it are worth knowing, because both fail silently:

- A client whose `options.txt` the game rejects keeps the defaults and shows the accessibility
  onboarding screen instead of connecting — the window then sits there until somebody clicks. The
  script therefore seeds an options file with **no key bindings at all** and lets the game rewrite it.
- The game reads a posted key from its **scan code**, not from the virtual key, so a message that says
  F1 but carries F2's scan code is another screenshot.

## The 26.x tree

Minecraft 26.1 was the first unobfuscated release. That changes enough that 26.x is a **separate**
Gradle project, `mc26/`, rather than more targets in this one:

- there are no mappings and no remapping, so the plugin is `fabric-loom` and the jar task is `jar`;
- dependencies are `implementation`, not `modImplementation`;
- Java **25** is required, not 21 (Loom 1.18+ does run here, because the JVM is new enough).

```powershell
$env:JAVA_HOME="<path to a JDK 25>"
cd mc26
.\gradlew.bat :v26_3:build
```

The code is shared the same way - `mc26/common` plus one small directory per thing that changed -
and the three targets are `26.1`, `26.2` and `26.3`. Every class name is Mojang's, so the 1.21.x
sources cannot be reused directly.

Two things to know before changing anything there:

- `players()` is empty on a 26.x client, so entity lookups go through
  `level.entitiesForRendering()`. The mod's own tracker iterates entities rather than reading a
  player list, which is why it is unaffected.
- The sample player needs an entity id. 26.x reads it while working out how to draw a held item,
  and an unnumbered copy throws; `PreviewPlayer` assigns a fixed one, which is only used as a seed.

## Status

All ten builds **compile, package and launch** — the seven 1.21.x targets above and the three 26.x
ones. Each was started in its matching Minecraft version and the log confirms it loads and
initialises:

```
Loading 57 mods:
    - betterpvphitboxes 1.3.3+1.21-1.21.1
[betterpvphitboxes] No config file at ...\config\betterpvphitboxes.json, creating it with default values
[betterpvphitboxes] taintedmikes better pvphitboxes loaded (enabled=true, cobweb color=#FFFFFF, swimming color=#FFFFFF, crawling color=#FFFFFF, gliding color=#FFFFFF, line width=1.0, distance=64.0, fill=false, fill opacity=0.35)
```

Every jar was also scanned to confirm it carries no local paths, username or other personal data.

### Settings upgrades

`ConfigManager` reads each key individually with an explicit fallback, so a config file written by an
older version picks up the defaults for any key that did not exist yet and keeps everything else
untouched. The upgrade has been verified by hand, by seeding a file, launching, and reading back what
was written:

- A **1.0.0**-era file holding `red: 0.2, green: 0.9, blue: 0.4, lineWidth: 4.0` came back as
  `cobwebColor: "#33E666"` for every trigger and `lineWidth: 4.0`, with every switch on.
- A **1.1.0**-era file holding `red: 0.1, green: 0.5, blue: 1.0` and none of the colour keys at all
  came back as `#1A80FF` for **every** colour, with `showCrawling: true` supplied by default and
  `lineWidth` still `4.0` — one shared colour becomes identical colours everywhere, so an upgrade
  looks exactly as it did.
- The elytra trigger's own keys were seeded alongside that same legacy triple
  (`showGliding: false, glidingColor: "#FF0000"`). The startup log reported `cobweb color=#1A80FF,
  swimming color=#1A80FF, crawling color=#1A80FF, gliding color=#FF0000, line width=4.0`, the Gliding
  row came up `OFF` with a red swatch next to a `#FF0000` label, and the file rewritten at launch
  carried all nine keys — the two new ones from what was seeded, the rest from the legacy triple and
  the defaults, with `red`/`green`/`blue` gone.
- The **tint** keys were checked the same way: a file holding every key the previous 1.2.0 build wrote
  and neither `fill` nor `fillOpacity` came back with `fill: false` and `fillOpacity: 0.35` added,
  every other key left exactly as seeded (`lineWidth: 4.0`, the four colors, the switches), and the
  startup log reporting `fill=false, fill opacity=0.35`.
- The **distance** key was checked in the same run that produced the second gallery capture: the file
  was seeded with `"maxDistance": 1000`, a value twenty times past the top of the slider, and the log
  came back with `distance=64.0`, which shows the setter clamping on the way in as well as the key being
  read and the default being `64.0` for a file that never mentioned it.

Either way the legacy `red`/`green`/`blue` keys are dropped the next time the file is written.

### Renamed to taintedmikes better pvphitboxes

This build is published as **taintedmikes better pvphitboxes**. The whole identity moved with the
name, so nothing still uses the old one:

- the **mod id** is `betterpvphitboxes`, so the settings file is `config/betterpvphitboxes.json`;
- the **Java package** is `dev.taintedmike.betterpvphitboxes`;
- the jar prefix is `BetterPvpHitboxes-…`;
- the on-screen settings title, the Mod Menu entry and the key category all use the new name.

Because the mod id changed, a config written by an older build is not read; a fresh default file is
created on first launch.

### Changed in 1.3.3

Two additions, both off by default so an upgrade looks exactly like 1.2.2 did.

- **Walking / standing trigger.** Outlines every other player who is not in one of the four states —
  the player you are just walking up to — with its own switch and its own colour, the way the other
  four have. It is the fallback, so a player in a cobweb, swimming, crawling or gliding still gets
  their own state's colour and switch. Spectators are left out.
- **Target highlight.** While it is on, the box of whichever player is under the crosshair is drawn
  in its own colour instead of its state's, so the one you are pointing at stands out. It recolours a
  box that is already being drawn; it never adds one, and it uses the crosshair the game has already
  worked out, so no extra raycast is done.
- The settings screen is now split over two pages — **Triggers** and **Overlay** — because the two
  new rows did not fit above the buttons on the shortest window the game allows. Switching pages is
  instant and the page you were on survives a resize.
- The sample gained a fifth state, Walking, shown as a standing player with no cobweb around them.
- **Ported to Minecraft 26.1, 26.2 and 26.3.** Those releases are unobfuscated, so they build from a
  separate project (`mc26/`, see *The 26.x tree* above) and produce three more jars. All three were
  checked in a real world with two players: the tinted box draws around the other player on each.
  All five triggers were then checked against the tracker directly on 26.3, each configured with a
  colour of its own so the colour that came back named the trigger: walking, cobweb, cobweb switched
  off falling through to walking, swimming (pose plus water), crawling (the same pose, no water) and
  gliding, plus the out-of-range cutoff, the colour wheel's ring and outside presses and live
  dragging, and a bound toggle key flipping the switch both ways. 15 checks, no failures.

- **Line width no longer swallows the player from far away.** The stroke is thinned with distance (never
  below one pixel), so the box stays the player's real size but stops covering them when you back up.
- **The draw distance slider goes down to one block and moves in half blocks.** Eight blocks was more
  than anyone needs for a box at arm's length, and a whole-block step was too coarse up close.

This 1.3.3 build is also the one that renames the mod (see *Renamed to taintedmikes better
pvphitboxes* above), so a settings file written by 1.2.x is not carried over and a fresh default one
is created. The triggers, colours and defaults themselves are exactly the ones described here.

### Changed in 1.2.2

The sample's cobweb state now reads the way the game does.

- The standing sample is **fitted to the cobweb it stands in** — one block wide, two blocks tall, which
  is the space a player caught in one fills — instead of to the width of the panel, so the player is
  about a third bigger and their skin is readable at a glance.
- The strands **in front** of the sample are drawn fainter, and faintest over the head, so the face and
  the body show through the web the way they do in the world. Before this the strands sat over the
  whole model at full strength, which is what made a dark skin read as a black shape.
- The web is now drawn **even when there is no player to stand in it**, so the panel still shows what
  the box is for on the title screen.
- The sample is still a copy of the player you are currently in a world as, so it appears once you are
  in one; the box and its web are what the panel shows before that.

### Fixed in 1.2.1

Nothing about the overlay itself changed: the same four triggers, the same colours, the same boxes
around the same players, and the same file on disk. What changed is the **sample on the settings
screen**, which was showing the wrong thing.

- The three lying states — swimming, crawling and gliding — were a **standing** model rolled a
  quarter turn in the picture plane, because nothing ever ticks the copy of the player and the
  counters the renderer blends a pose with therefore stayed at zero. They are now the poses they
  are meant to be, and the gliding one has its elytra out with its wings spread.
- The box, drawn separately from the model, was therefore sitting off by itself. It is now where
  the game puts it: over the middle of the body for a swimmer or a crawler, at the feet for a
  glider.
- On the versions that draw the sample the old way, the copy still had the player's name over its
  head. There is nothing over it now.

The mod id, the Modrinth slug, the Java package and the settings file are all unchanged, so an
upgrade needs no action at all.

### Seen in a world

The drawing code only runs for **another** player who is in one of the five states, so it cannot be
checked from a single client parked at the title screen. It was
therefore exercised the way it is meant to be seen: a dev server (`tools/two-player.ps1`, described
under *Checking it in a world*) with two clients in it, one standing in a cobweb and one looking at
him from five blocks away. The observer's config was seeded with cobweb `#1A80FF`, width `3.0` and the
tint on at 35 %, and the screenshots are the game's own F2 captures.

That was done on **all seven targets** — 1.21.1, 1.21.3, 1.21.4, 1.21.5, 1.21.8, 1.21.10 and
1.21.11 — so every renderer era has now drawn a real box on a real player:

| Check | Result |
|---|---|
| The box appears at all | yes, on every target |
| It sits on the player | a 0.6 × 1.8 prism around the model, seen head-on and from a corner |
| The tint | drawn inside the box, the cobweb strands still visible through it |
| Occlusion | with a stone wall between the two players, nothing shows through it |
| Master switch | one press of F9 removed the box, the second brought it back, and the config came back `"enabled": true` |
| Line width | the slider at `3.0` produced a **3-pixel** edge on every target, measured in the captured images — so `RenderSystem.lineWidth` is *not* ignored by the 1.21.6+ pipelines |

The first run of that harness immediately paid for itself: it found that the tint crashed the client on
1.21.1 and 1.21.3 with `IllegalStateException: Not building!`, because the fill buffer and the outline
buffer were written in an order an `Immediate` provider does not allow (see *The renderer eras*). The
tint had never been drawn before that run. Both eras now draw twice over the player list — every fill,
then every outline — and the crash is gone.

### The sample on the settings screen

The sample was driven the same way, with a temporary probe that opens the settings screen from a
client tick so that a capture can be taken of it. The probe was removed afterwards and nothing of
it ships in the jars.

Each of the five states was clicked in turn and captured, with one colour per trigger seeded
(cobweb `#1A80FF`, crawling `#00C000`, swimming `#FFD700`, gliding `#FF3030`, walking
`#FF00FF`) so that the colour of the box proves which state is showing:

| Check | Result |
|---|---|
| The state follows the button | yes — the box is blue, green, gold and red in turn, each the colour of the trigger that state belongs to |
| The model is the player's own | yes — the player's own skin, worn by a copy of the player, with no name tag and nothing worn or held |
| A lying state really lies down | yes — the swimming and crawling samples are prone, and the gliding one is prone with its elytra out and its wings spread |
| The box sits where the game puts it | yes — over the middle of the body for a swimmer or crawler, and at the feet for a glider, which is what the renderer does with the model |

That last row is the one that was wrong before. Nothing ever ticks the copy of the player, so the
counters the renderer blends the pose with stayed at zero: the model was a **standing** player
rolled a quarter turn in the picture plane, which is why the three lying states looked flat and why
the box sat off by itself instead of on the body. The copy now answers for itself — how far it has
leaned over, how long it has been gliding, and whether the elytra is out — and the three states
read as the poses they are. See *The glide era*.

### What has still not been verified

- Only the **cobweb** trigger has been seen in a world. The other four are decided by the player's
  pose (`EntityPose.SWIMMING`, `CRAWLING`, `GLIDING`) and by water contact, and those branches have not
  been driven on screen. They share the tracker, the colour lookup and the renderer with the cobweb
  case, so what is untested is the trigger condition itself, not the drawing. The *sample* on the
  settings screen does show all five states, but that is the mod's own copy of a player, not another
  player in a world.
- One player, one distance, one colour per run. Two players in view at once, the distance limit at its
  edge, and a dozen boxes in a crowded area are reasoned about but not photographed.
- The sample was driven on 1.21.11 and on 1.21.1 — the newest and the oldest target, and the two ends
  of the renderer split. The five targets between them are the same code with the same three era
  files, so what the sample does not show is the middle renderer era, not the sample itself.

The **toggle key** was verified end to end from the mod's own screen. Starting from unbound, the rebind
path was driven on a real client: the label read `Key: Not Bound` before and `Key: F9` after,
`options.txt` gained `key_key.betterpvphitboxes.toggle:key.keyboard.f9` (written by the rebind rather
than by closing the game), and a press on that newly assigned key flipped the overlay — the log went
`enabled before = true` and `enabled after = false`, and the config file on disk came back with
`"enabled": false`. That single test covers the label, the field write, the press-routing refresh, the
Options write, the polling, the toggle, the cache invalidation and the save. The in-world runs then
pressed the same key with a real keystroke arriving from the window manager, which is the last part of
that chain no probe had exercised.

Vanilla's own `Keyboard#onKey` only records a key press into the key bindings when no screen is open,
so a client parked at the title screen cannot be made to press one from outside; the press is therefore
driven with the very same two calls the key handler makes (`KeyBinding.setKeyPressed` +
`KeyBinding.onKeyPressed`). That the key *appears* in Options → Controls is settled by vanilla's own
code rather than guessed: `ControlsListWidget` builds a category heading from each registered binding's
`getCategory()`, and on 1.21.9+ `KeyBinding.Category.create` registers the category it builds, while on
1.21.8 and older a category is simply the translation key that is passed in — the same
`key.category.betterpvphitboxes.main` entry resolves on both sides. The in-world runs then delivered
`WM_KEYDOWN`/`WM_KEYUP` into a real client's window queue — the path a physical key takes once the
window manager has translated it — and the overlay flipped on that press, so the delivery end is
exercised as well. Note that, exactly like a vanilla key binding, the key does nothing while a menu is
open.

The settings screens *have* been exercised by a temporary probe that drove them from a client tick
handler. On 1.21.1 it opened the picker, aimed at the wheel using the same layout arithmetic the
screen itself uses, and read the color back after every click. Starting from `#33E666` (hue 137°,
saturation 0.78, value 0.90): clicking the top of the ring gave `#E63333` (hue 0 → red), clicking its
right edge gave `#8DE633` (hue 90), clicking the top right of the shade square gave `#82F50F`, and
its bottom left gave `#0F100F` — all four matching an independent HSV calculation, which is what
shows the ring and the square take the mouse exactly where they are drawn. The wheel was also
captured as a screenshot and inspected, ring, square, both markers and preview bar included. An
earlier run of the same probe took each trigger's picker in turn and confirmed that setting one color
leaves the others untouched, that the color button labels follow the selection ("Aqua", or a hex code
for a custom color), that the picker opens on the color the row shows, and that all four colors
persist to the file. The probe was removed afterwards and nothing of it ships in the jars.

The captures and measurements in this section were taken on the single-page screen that shipped up to
1.2.2, and are kept as the record of those probes. 1.3.3 splits the settings over two pages and
adds the Walking and Target rows; the trigger, colour-wheel and key-binding checks were repeated on
26.3 (see *Changed in 1.3.3*). The gallery images still show the earlier screen.

The settings screen was checked the same way again each time it gained a row. That layout was
captured at the 427x240 GUI the 854x480 launcher window gives, which is the tightest layout the game
allows: the seven rows come out 24px apart with 4px of daylight between them, line width and distance
share the row below the triggers (`Line width: 1.0` beside `Distance: 64`), the tint switch and its
opacity slider sit side by side on the last row with the slider greyed out while the tint is off
(`Fill: OFF` beside `Opacity: 35%`), and the hint is correctly left off. The same screen was
then captured with the tint switched on, at 40%, where the slider is live (`Fill: ON` beside
`Opacity: 40%`). Those two captures are `release/gallery-settings.png` and `release/gallery-colors.png`.
The overlay itself was captured in a world on all seven targets — see *Seen in a world* — and
`release/gallery-inworld.png` is the 1.21.11 one: two players in a cobweb, the box and its tint around
the far one, HUD and name tags hidden, the game's own F2 capture at 854x480.
The master row was captured in both of its states as well: `Key: Not Bound` on a fresh install, and
`Key: F9` once a key has been set.

The sample panel was checked in all four of its states, on both sides of the renderer split. On
1.21.11 (deferred, fetched from the render manager) and 1.21.1 (immediate) the four buttons were
clicked through in turn: each one greyed itself and re-posed the model, the box changed to that
trigger's color — blue, green, gold and red in the capture — and its shape was the one the world
draws, 0.6 by 1.8 standing and 0.6 by 0.6 in the other three. The elytra appeared only while gliding,
the name tag never drew, and the armour and held items the player was wearing in the world stayed out
of the sample, which is the point of drawing a copy rather than the player. The standing state turned
to follow the cursor and stood in the web; the lying ones were side-on, which is what the quarter turn
is for — without it a swimming player is seen end-on as a small blob — and the cursor swung them about
the box at their feet, which is also the point the game turns a lying player around. The whole sample
stayed inside the panel at every cursor position: the lying body runs about 1.9 blocks from the origin
with the elytra, so it is the pair of body and box, not the body alone, that the scale is fitted to
(that fixed a build in which the head was cut off and the box sat alone at the edge). 1.21.8 was
captured as well, to exercise the third renderer path, and showed the same gliding sample. The panel is
drawn with the screen background, so the buttons sit on top of it instead of being dimmed by it.

At 427x240 the margin is 104px, so the panel comes out 76 wide; the model is scaled so a standing
player's 1.8 blocks, or a lying one's 2.1 with the box behind it, fit the 64px strip across, and the
buttons take the bottom 70px. On the defaults capture that is a white
outline at the 1.0 slider position with no filling and `Key: Not Bound`; on the second a blue one at
width 4 with a 40% tint behind the model and `Key: F9`. `release/gallery-settings.png`,
`release/gallery-colors.png` and `release/gallery-gliding.png` are those captures. The window was then
shrunk to a 652x480 client, a 326x240 GUI, where the margin is 53px: the panel, its buttons and the
hint are all gone, the seven rows still fit with their 106px halves, and nothing overlaps. That
capture is not shipped with the others; it exists so that the narrow case is observed rather than
assumed.

Earlier runs of the same probe measured the six-row screen in more detail: the widest switch label was
60px inside a 106px button and the widest colour label 42px (`#1A80FF`) beside a 10px swatch, so
nothing ran into anything; and at a 480x270 GUI the pitch reached its 30px maximum and the hint did
draw — *"Outlines other players in a cobweb, swimming, crawling or gliding."* — fitting inside 480px
with room to spare, which is the tighter case compared with the 640x360 a fullscreen window gives.

Reset on that screen was clicked by posting the click to the game window rather than by hand, and it
put every key back to its defaults in the file, the four switches and four colour buttons included, so
the whole path from button press to written JSON was exercised. That was when the file had nine keys;
the tint row and the distance slider feed the same reset path and synchronise the same widgets, but
that click has not been repeated since they were added.

Closing that gap needs two clients in one world. A workable setup: run the dev server for a target
(`:v1_21_1:runServer`), connect two dev clients with different `--username` values, then place a
cobweb and teleport one player into it (or into water, or under a low gap, to test the swimming and
crawling triggers, or into a dive with an elytra equipped for the gliding one) from the server
console (`/setblock`, `/tp`) — no manual gameplay needed. A temporary probe that calls
`ScreenshotRecorder.saveScreenshot` from a client tick event then captures the result automatically.

