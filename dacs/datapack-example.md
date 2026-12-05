# Odventure Extras — Datapack Examples (1.20.1)

> For modpack authors: add dimensions, override the built-in ones, and prepare textures for
> scripted teleporters with nothing but a data pack — no Java, no waiting for a mod update.
>
> See also: `README.md` (commands and KubeJS setup).
>
> **Background:** a dimension is two JSON files — `dimension_type` (what the dimension looks
> like: light, time, spawning…) and `dimension` (how it generates: the terrain generator).
> Minecraft reads both **when it opens a world**.

---

## 0. Where a data pack goes

Either location works:

| Location | Scope | Notes |
|---|---|---|
| `<save>/datapacks/<your pack>/` | That save only | Best for experiments. The mod's own scripted dimensions go here too (`datapacks/odventure_extras_dimensions/`). |
| A pack-wide data pack (shipped by your modpack loader) | All new worlds | Good for distribution. |

The layout is fixed:

```
<pack>/
├── pack.mcmeta
└── data/
    └── <namespace>/
        ├── dimension_type/<dimension name>.json
        └── dimension/<dimension name>.json
```

`pack.mcmeta` (`pack_format` for 1.20.1 is **15**; it must be strict JSON, UTF-8 without BOM):

```json
{
  "pack": {
    "pack_format": 15,
    "description": "My industrial dimensions"
  }
}
```

> ⚠️ Minecraft only opens a save that uses this dimension when both `dimension_type` and
> `dimension` exist under `data/<namespace>/dimension*/`. Miss one and you get
> `Failed to get element ResourceKey[minecraft:dimension_type / <id>]`.

---

## 1. Adding a dimension: a flat andesite platform (example)

Goal: a dimension much like "modular per-chunk platform", but with the **interior filled with
polished andesite, the chunk border in andesite, and the corners in glowstone**.

> Note: the **per-chunk pattern (border / interior / corners) cannot be expressed by a data
> pack**. The mod lays it down while it generates a chunk (see §3). A data pack controls
> "which blocks the platform uses, at what height, and the dimension's properties".

### 1.1 `data/my_pack/dimension_type/andesite_flat.json`

| Field | Meaning | Value here |
|---|---|---|
| `fixed_time` | Fixed time (omit and time flows) | `6000` (noon) |
| `has_skylight` | Whether there is sky light | `true` |
| `has_ceiling` | Whether there is a ceiling (like the Nether) | `false` |
| `ultrawarm` | Nether-like behaviour (water evaporates, lava flows faster) | `false` |
| `natural` | Whether it counts as a "natural" dimension (affects portals, compasses…) | `false` |
| `coordinate_scale` | Coordinate ratio to the Overworld | `1.0` |
| `bed_works` / `respawn_anchor_works` | Whether beds / respawn anchors work | both `false` |
| `piglin_safe` / `has_raids` | Whether piglins are safe / raids spawn | both `false` |
| `min_y` / `height` | World bottom / total height (1.20.1 commonly `0` + `256`) | `0` / `256` |
| `logical_height` | Logical height (portal / build limits) | `256` |
| `infiniburn` | Block tag that never burns | `#minecraft:infiniburn_overworld` |
| `effects` | Sky / fog effect, borrow a vanilla dimension's | `minecraft:overworld` |
| `ambient_light` | Ambient light `0.0~1.0` (`1.0` = light level 15) | `1.0` |
| `monster_spawn_light_level` | Light level cap for mob spawning (an integer or `{"type":"minecraft:uniform",...}`) | `0` (no spawning) |
| `monster_spawn_block_light_limit` | Block-light cap for mob spawning | `0` |

```json
{
  "fixed_time": 6000,
  "has_skylight": true,
  "has_ceiling": false,
  "ultrawarm": false,
  "natural": false,
  "coordinate_scale": 1.0,
  "bed_works": false,
  "respawn_anchor_works": false,
  "piglin_safe": false,
  "has_raids": false,
  "min_y": 0,
  "height": 256,
  "logical_height": 256,
  "infiniburn": "#minecraft:infiniburn_overworld",
  "effects": "minecraft:overworld",
  "ambient_light": 1.0,
  "monster_spawn_light_level": 0,
  "monster_spawn_block_light_limit": 0
}
```

### 1.2 `data/my_pack/dimension/andesite_flat.json`

The generator uses vanilla `minecraft:flat` (superflat); `layers` are laid **from the world
bottom upward**, so "63 blocks of air first, then 1 platform block" gives a **platform at
Y=63** (the player stands at Y=64).

| Field | Meaning |
|---|---|
| `type` | Must equal the `dimension_type` file name (here `my_pack:andesite_flat`) |
| `generator.type` | `minecraft:flat` |
| `settings.biome` | Biome (affects vegetation, spawning, colours) |
| `settings.layers` | `[{block, height}]`, bottom to top |
| `settings.lakes` | Whether lakes generate |
| `settings.features` | Whether features generate |
| `settings.structure_overrides` | `[]` = **no structures at all** (villages, mineshafts…); omit it entirely = follow the biome default |

```json
{
  "type": "my_pack:andesite_flat",
  "generator": {
    "type": "minecraft:flat",
    "settings": {
      "biome": "minecraft:plains",
      "lakes": false,
      "features": false,
      "structure_overrides": [],
      "layers": [
        { "block": "minecraft:air", "height": 63 },
        { "block": "minecraft:polished_andesite", "height": 1 }
      ]
    }
  }
}
```

### 1.3 Getting in

```
/odventure dimension tp my_pack:andesite_flat
```

> The command only teleports to **registered** dimensions: the three built-in ones plus those
> registered by a KubeJS script. For a dimension added by a data pack, use vanilla
> `/execute in my_pack:andesite_flat run tp @s 0 64 0`.

---

## 2. Overriding (reworking) an existing dimension

A data pack overrides a definition **with the same id by load order**: later packs win. So
"copy a built-in JSON → change values → drop it back under the same id in your own namespace
and pack" reworks it.

Example: change the built-in sandstone platform from **light 15** to **light 7**, and raise the
platform from **Y=63 to Y=100**:

```
data/odventure/dimension_type/industrial_sand.json   ← overrides the built-in
data/odventure/dimension/industrial_sand.json        ← overrides the built-in
```

```json
{
  "type": "odventure:industrial_sand",
  "generator": {
    "type": "minecraft:flat",
    "settings": {
      "biome": "minecraft:plains",
      "lakes": false,
      "features": false,
      "structure_overrides": [],
      "layers": [
        { "block": "minecraft:air", "height": 100 },
        { "block": "minecraft:sandstone", "height": 1 }
      ]
    }
  }
}
```

Key points and pitfalls:

1. **The id must match exactly** (`odventure:industrial_sand`), and the files must sit under
   `data/odventure/dimension*/`;
2. **Chunks that already exist are not regenerated**: changing layers only affects chunks
   generated afterwards; changing `dimension_type` (light, time, spawning…) applies to both old
   and new chunks immediately;
3. **The generator settings recorded in the save's `level.dat` win**: an existing save keeps the
   layers it was created with — create a **new world** to get the new ones;
4. If your pack conflicts with the mod's built-in one, make sure your pack loads **after** the
   built-in one (packs under the save's `datapacks/` override the mod's built-in data by default);
5. When overriding `dimension_type`, write every field — a missing field (e.g. `piglin_safe` /
   `has_raids`) makes the world fail to open.

---

## 3. Per-chunk patterns (why this needs the mod)

"Each chunk: one block for the border, another for the interior, a third for the corners"
**cannot be expressed with `minecraft:flat` layers** (layers are globally uniform). The mod
lays the pattern for the two modular built-in dimensions **when it generates a new chunk**:

| Dimension | Interior | Border | Inner corners | Platform Y |
|---|---|---|---|---|
| `odventure:industrial_modular` | deepslate | deepslate tiles | sea lanterns | 63 |
| `odventure:industrial_modular_stone` | smooth stone | stone bricks | sea lanterns | 63 |

The placement happens on "first chunk generation", so it **never overwrites player changes**.
A custom pattern needs a change to the mod code, or a feature request.

---

## 4. A teleporter definition (KubeJS)

A teleporter is an **item**, registered by KubeJS in a startup script (a data pack cannot
register items):

```javascript
// kubejs/startup_scripts/teleporters.js
OdventureTeleporter.create({
    itemId: "my_pack:andesite_teleporter",
    boundDimension: "my_pack:andesite_flat",

    // Target: "last" (default, return to where you last left the dimension); "fixed" always uses targetPos
    targetMode: "last",
    targetPos: { x: 0, y: 64, z: 0 },   // last mode: fallback when nothing is recorded

    // Trigger: "instant" on right-click; "hold" needs a held click
    activation: "hold",
    holdTicks: 40,                      // hold duration (20 ticks = 1 second)

    infiniteUse: true,                  // false: consume 1 durability per teleport
    cooldownTick: 20,                   // right-click debounce after a teleport

    tooltip: ["§7Andesite platform teleporter", "§8Hold right-click to teleport"],
    modelResource: "my_pack:item/andesite_teleporter"
});
```

Field overview:

| Field | Type | Default | Meaning |
|---|---|---|---|
| `itemId` | String | required | Item id; the `odventure:` namespace is filled in when omitted |
| `boundDimension` | String | required | Target dimension, and any vanilla dimension |
| `targetMode` | String | `"last"` | `"last"` returns to where you last left the dimension; `"fixed"` always uses `targetPos` |
| `targetPos` | Object | optional | `{x,y,z}`; in `last` mode a fallback, omitted finds a safe spot nearby |
| `activation` | String | `"instant"` | `"instant"` on right-click; `"hold"` needs a held click |
| `holdTicks` | Integer | `40` | Hold duration in `hold` mode |
| `infiniteUse` | Boolean | `true` | `false` consumes 1 durability per successful teleport |
| `cooldownTick` | Integer | `20` | Cooldown (per player, shared by all that player's teleporters) |
| `tooltip` | Array | `[]` | Hover text, supports `§` colour codes |
| `modelResource` | String | optional | Texture path; the mod generates the item model from it |

Model and texture:

- The mod writes `modelResource` into `config/odventureextras/generated_resources/` (a client
  resource pack, enabled automatically);
- **You supply the texture itself**: `assets/<namespace>/textures/item/<path>.png` (16×16).

Built-in teleporters (no script needed; take them from the creative tab **Tools & Utilities**):

| Item | Target dimension | Trigger | Target mode |
|---|---|---|---|
| `odventure_extras:industrial_sand_teleporter` | `odventure:industrial_sand` | right-click | last (fallback `0,64,0`) |
| `odventure_extras:industrial_modular_teleporter` | `odventure:industrial_modular` | right-click | last (fallback `0,64,0`) |
| `odventure_extras:industrial_modular_stone_teleporter` | `odventure:industrial_modular_stone` | right-click | last (fallback `0,64,0`) |
| `odventure_extras:overworld_teleporter` | `minecraft:overworld` | hold right-click | last (fallback: safe-spot search) |
| `odventure_extras:nether_teleporter` | `minecraft:the_nether` | hold right-click | last (fallback: safe-spot search) |
| `odventure_extras:end_teleporter` | `minecraft:the_end` | hold right-click | last (fallback: safe-spot search) |

---

## 5. Checklist

1. `pack.mcmeta` is strict JSON, `pack_format` = 15, no BOM;
2. `dimension_type` and `dimension` exist **in pairs**, with the id matching the `type` field;
3. Every `dimension_type` field is written (especially `piglin_safe`, `has_raids`,
   `monster_spawn_*`);
4. The dimension id's namespace does not clash with the built-in `odventure` (unless you mean
   to override it);
5. Restart the game after a change (dimensions are only registered during startup);
6. If the world will not open and reports `Failed to get element ... dimension_type / <id>`,
   the definition for that id was removed — put the JSON back to recover.
