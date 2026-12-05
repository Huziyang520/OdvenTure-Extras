---
navigation:
  title: Dimensions
  position: 2
  icon: industrial_sand_teleporter
---

# Dimensions

Odventure Extras always provides three industrial dimensions. They are part of
the mod, so they work even when KubeJS is not installed.

| Dimension | Platform | Look |
|-----------|----------|------|
| `odventure:industrial_sand` | Sandstone | A plain, wide platform |
| `odventure:industrial_modular` | Deepslate | Deepslate tile border, sea lanterns in the corners |
| `odventure:industrial_modular_stone` | Smooth stone | Stone brick border, sea lanterns in the corners |

Every platform is a single layer at **height 63**. Below it there is nothing but
air down to the bottom of the world. There is no bedrock and no floor, so falling
off the edge means falling into the void. None of the three dimensions generate
villages, mineshafts or any other structure.

Standing at height 64 puts you right on top of the platform.

## Traveling there

- <CommandLink command="/odventure dimension list">/odventure dimension list</CommandLink>
  prints every dimension you can reach, including the ones your scripts add.
- <CommandLink command="/odventure dimension tp odventure:industrial_sand">/odventure dimension tp odventure:industrial_sand</CommandLink>
  teleports you to the configured landing spot, which is `0 64 0` by default.

You can leave out the `odventure:` part of the name. The command only knows the
dimensions added by this mod; to visit the Nether, the End or any other place,
use a teleporter instead.

## The data pack behind the scenes

Minecraft remembers which dimensions a save has used inside that save's
`level.dat`. To make sure the save still opens later, every dimension created by
a script is also written into the save itself, in
`<save>/datapacks/odventure_extras_dimensions/`.

That folder is rebuilt from your scripts each time the server starts, so there is
nothing to maintain there. The three built-in dimensions ship inside the mod and
are not part of that folder.

## Worlds made before this version

A dimension's terrain is fixed the moment the world is created, and Minecraft
keeps that information in `level.dat`. Updating the mod does not reshape an
existing world. If a world was made before the platform was raised to height 63,
it keeps its old layout; create a new world to see the platform described here.

## Rolling your own

You can add your own dimensions with a KubeJS script — see
[Scripting Dimensions](dimension-scripting.md) — or with a plain data pack. The
project ships a data pack example in `数据包编写示例.md`.
