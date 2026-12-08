# CLAUDE.md

Client-only Fabric mod for the Clansbuild server. It shows the **Runes** plugin's state (vis, rune cooldowns) and binds
`/r1` `/r2` to keys. It must also work with a future **Clans** plugin. Sibling repos: `../../Runes/Runes` (Paper
plugin, see its README "Client mod protocol") and `../../Combat Core/Combat-Core`.

Target: Minecraft **26.3**, Fabric Loader **0.20.1**, Fabric API **0.169.0+26.3**, Loom **1.19-SNAPSHOT**, Java 25,
Gradle 9.9.3. Unobfuscated era: Mojang names, plugin `net.fabricmc.fabric-loom`, no `mappings` line, plain
`implementation`/`compileOnly`.

Use the installed Fabric skills for any Fabric work: `fabric-project-setup`, `fabric-client-rendering`,
`fabric-config-and-keybinds`, `fabric-mixins`. The user asked that work stop (and they be told) if those skills
can't be loaded.

## Commands

```bash
./gradlew build        # compiles and runs the unit tests (RunesPayloadsTest)
./gradlew runClient    # dev client with Mod Menu; join a server running Runes to see the HUD
./gradlew genSources   # decompiled Minecraft sources: check every vanilla name against these
```

## Layout

| File | What | Minecraft / Fabric APIs it touches |
|---|---|---|
| `src/main/.../runes/RunesPayloads.java` | The Runes protocol: three server-to-client payloads and their decoders | `CustomPacketPayload`, `StreamCodec`, `FriendlyByteBuf` |
| `src/client/.../ClansbuildClient.java` | Entrypoint; `id()` helper | `ClientModInitializer` |
| `src/client/.../ClansbuildConfig.java` | `config/clansbuild.json` (Gson) | `FabricLoader` only |
| `src/client/.../ConfigScreen.java` | Mod Menu "Configure" screen | `Screen`, `CycleButton`, `EditBox`, `Button`, `GuiGraphicsExtractor` |
| `src/client/.../ModMenuIntegration.java` | Mod Menu entrypoint; the **only** class that may reference Mod Menu | Mod Menu API |
| `src/client/.../runes/RunesClient.java` | Key mappings, payload receivers, client-side rune state, HUD registration | `KeyMappingHelper`, `KeyMapping`, `InputConstants`, `ClientPlayNetworking`, `PayloadTypeRegistry`, `HudElementRegistry`, `HudStatusBarHeightRegistry`, `ClientPacketListener.sendCommand` |
| `src/client/.../runes/RunesHud.java` | Draws the cooldown bar and the vis bar | `GuiGraphicsExtractor`, `RenderPipelines`, `Hud.isHidden()` |
| `src/client/resources/assets/clansbuild/textures/gui/sprites/` | `rune_frame` (24x24), `rune/<rune id>` (16x16), `rune/unknown`, `vis_bar_background` (81x9), `vis_bar_fill` (79x7) | GUI sprite atlas |

No mixins and no access wideners: keep it that way where a Fabric API exists, since mixins are what breaks first on a
Minecraft update.

New server plugins get their own package next to `runes` (`client/clans/...`), wired from `ClansbuildClient`.

## Runes protocol coupling

- Channels `runes:vis`, `runes:loadout`, `runes:cooldown`. Registering the receivers makes Fabric send
  `minecraft:register`; Runes answers with the full state, so nothing is requested.
- `RunesPayloads.PROTOCOL_VERSION` must equal `ClientSync.PROTOCOL_VERSION` in Runes (2). A payload with another
  version is skipped and logged once, never thrown (a decode exception disconnects the player). When Runes changes a
  payload: update the record, its `read`, the test, and the version.
- Cooldowns are counted down on the client from `remaining` at receipt (`Util.getMillis()`); the server only sends on
  start/end and on loadout changes.
- All state is cleared on disconnect, so nothing shows on other servers.

## Sprites

Rune icons are drawn with [pxl](https://github.com/uilianks/pxl) in `tools/runes.px.js` (needs Node 22.18+); the
frame and vis bar come from `tools/Sprites.java`. Neither is part of the Gradle build:

```bash
npx github:uilianks/pxl build tools/runes.px.js --out src/client/resources/assets/clansbuild/textures/gui --no-preview
java tools/Sprites.java src/client/resources/assets/clansbuild/textures/gui/sprites
```

Each ability icon depicts its active ability (Blitz, Thrusting Winds, ...) in the style of Monumenta's ability
icons: lit shapes on a dark tile, with a short halo on the tile around glowing keys. No Monumenta art is copied
(their repo has no clear licence). Icons are hand-placed 16x16 grids of palette keys (`.` is the tile), lit from the
top left with 3-5 shades per material; `arc()` and `field()` draw only what a grid can't (rings, spirals, slashes).
Don't add noise or dithering: every pixel should belong to a shape. A new rune: add a `rune(...)` call to
`runes.px.js`, build it without `--out` to get enlarged previews in `tools/out/_preview` (don't commit `tools/out`),
check it in the frame and at 1x, and run `pxl lint` before committing.

The vis bar is aqua, matching Runes' `<aqua>` action bar. The fill stays mid-toned because the white vis text is
drawn over it, and fill and trough share notches at every tenth (`Sprites.notch`).
Until then the rune shows `rune/unknown` (an echo shard). A hand-drawn PNG at the same path and size also works;
resource packs can override all of them.

## Porting to a new Minecraft version (26.4 and later)

1. Load `fabric-project-setup`. Take `minecraft_version`, `loader_version`, `loom_version` and `fabric_api_version`
   from https://fabricmc.net/develop and the `fabric-example-mod` branch for that version (its default branch is
   named after the version); `modmenu_version` from https://modrinth.com/mod/modmenu/versions. Match the Gradle
   wrapper and Java release to the example mod.
2. Update `gradle.properties` and the `depends` ranges in `fabric.mod.json` (`minecraft` `~26.4`, `fabric-api` lower
   bound).
3. `./gradlew genSources build`. Fix compile errors using the API column of the Layout table: look each name up in
   the generated sources and the Fabric API jar (`javap`), and in the version-matched docs
   (https://docs.fabricmc.net/develop/, version selector). Load `fabric-client-rendering` for HUD/screen renames
   and `fabric-config-and-keybinds` for key mapping/input changes (26.3 moved input to SDL).
4. `./gradlew runClient`: reach the title screen with no errors, open Mod Menu → Clansbuild → Configure, then join a
   Runes server and check the vis bar (above hunger; air bubbles stack above it), both cooldown icons, and the two
   keys in Controls.
