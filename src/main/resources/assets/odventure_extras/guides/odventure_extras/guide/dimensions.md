---
navigation:
  title: Dimensions
  position: 2
  icon: industrial_sand_teleporter
---

# Dimensions

The mod always registers three industrial dimensions. They do not depend on KubeJS.

| Dimension | Platform | Decoration |
|-----------|----------|------------|
| `odventure:industrial_sand` | Sandstone | Plain platform |
| `odventure:industrial_modular` | Deepslate | Deepslate tile border, sea lanterns in the four inner corners of every chunk |
| `odventure:industrial_modular_stone` | Smooth stone | Stone brick border, sea lanterns in the four inner corners of every chunk |

Every platform is a single layer at **Y = 63**, with air below it down to Y = 0. There is
no bedrock and no bottom layer: falling off the platform means falling into the void.
The three dimensions never generate vanilla structures such as villages or mineshafts.

Landing at Y = 64 puts you exactly on top of the platform.

## Commands

<CommandLink command="/odventure dimension list">/odventure dimension list</CommandLink>
lists the three built-in dimensions and every dimension your scripts registered.

<CommandLink command="/odventure dimension tp odventure:industrial_sand">/odventure dimension tp odventure:industrial_sand</CommandLink>
teleports the executing player to the configured landing spot (default `0 64 0`).
The `odventure:` prefix can be omitted. The command only works for dimensions this mod
knows about; for the End, the Nether or any other dimension use a teleporter.

## Generated data pack

A dimension is recorded in the save's `level.dat`. To make sure the save can still be
opened later, every script dimension is also written into the save itself:

```
<save>/datapacks/odventure_extras_dimensions/
├── pack.mcmeta
└── data/<namespace>/dimension_type/<id>.json
    data/<namespace>/dimension/<id>.json
```

The folder is rewritten on every server start from the current scripts. Do not edit it —
edit the script instead. The three built-in dimensions ship inside the mod jar and are
not part of that folder.

## Old saves

The generator of a dimension is stored in `level.dat` when the world is created. Changing
the mod later does not change the terrain of an existing world. Worlds made before the
platform was raised to Y = 63 keep their old layout; create a new world to see the
platform described here.

## Custom dimensions

Script dimensions are described in [Scripting Dimensions](dimension-scripting.md). You can
also add dimensions with a plain data pack; the file layout is the same as above and an
example ships in the project as `数据包编写示例.md`.
