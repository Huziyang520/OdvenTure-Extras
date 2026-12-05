---
navigation:
  title: Teleporters
  position: 3
  icon: overworld_teleporter
item_ids:
  - odventure_extras:industrial_sand_teleporter
  - odventure_extras:industrial_modular_teleporter
  - odventure_extras:industrial_modular_stone_teleporter
  - odventure_extras:overworld_teleporter
  - odventure_extras:nether_teleporter
  - odventure_extras:end_teleporter
---

# Teleporters

Six teleporters come with the mod. They work without KubeJS and sit in the
creative tab **Tools & Utilities**.

| Teleporter | Takes you to | How to use |
|------------|--------------|------------|
| <ItemLink id="industrial_sand_teleporter" /> | Sandstone platform | Right-click |
| <ItemLink id="industrial_modular_teleporter" /> | Deepslate platform | Right-click |
| <ItemLink id="industrial_modular_stone_teleporter" /> | Stone platform | Right-click |
| <ItemLink id="overworld_teleporter" /> | Overworld | Hold right-click for 2 seconds |
| <ItemLink id="nether_teleporter" /> | Nether | Hold right-click for 2 seconds |
| <ItemLink id="end_teleporter" /> | End | Hold right-click for 2 seconds |

## Where a teleporter lands you

By default a teleporter returns you to **the place where you last left that
dimension**. That spot is remembered when you travel away or log out inside the
dimension, and it is stored in your own player data, so every player has their
own.

If nothing is remembered yet — a new world, or a dimension you have never
visited — the teleporter falls back to a safe spot. The three industrial
teleporters use the configured landing position, `0 64 0` by default, which is
the surface of their platform. The vanilla teleporters have no fixed spot and
look for solid ground instead.

## Cooldown and failures

- A successful teleport starts a short cooldown. It belongs to the player and is
  shared by every teleporter they carry.
- Using a teleporter during its cooldown shows a red message in chat.
- If a teleport cannot be completed — for example the destination is not loaded
  — you get a red message instead of silence.
- Built-in teleporters never wear out. The trigger, the cooldown and the landing
  spot can all be changed in the settings; see [Configuration](config.md).

## Making your own

Scripts can add more teleporters, including ones that lead to the End, the
Nether or a dimension from another mod. See
[Scripting Teleporters](teleporter-scripting.md).
