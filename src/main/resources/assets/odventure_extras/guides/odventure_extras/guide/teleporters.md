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

Six teleporters ship with the mod. They work without KubeJS and are found in the
creative tab **Tools & Utilities**.

| Teleporter | Destination | Trigger | Fallback landing |
|------------|-------------|---------|------------------|
| <ItemLink id="industrial_sand_teleporter" /> | Sandstone platform | Right click | `0 64 0` |
| <ItemLink id="industrial_modular_teleporter" /> | Deepslate modular platform | Right click | `0 64 0` |
| <ItemLink id="industrial_modular_stone_teleporter" /> | Stone modular platform | Right click | `0 64 0` |
| <ItemLink id="overworld_teleporter" /> | Overworld | Hold right click (2 s) | Safe spot search |
| <ItemLink id="nether_teleporter" /> | Nether | Hold right click (2 s) | Safe spot search |
| <ItemLink id="end_teleporter" /> | End | Hold right click (2 s) | Safe spot search |

## Where they take you

By default a teleporter sends you back to **where you last left that dimension**. The
position is remembered when you travel away from the dimension or log out inside it, and
it is stored in your own player data, so every player has their own memory.

If nothing has been remembered yet — a fresh world, a dimension you never visited — the
teleporter uses its configured landing spot. The three industrial teleporters use the
configured landing position (`0 64 0` by default, the surface of their platform). The
vanilla teleporters have no fixed spot and instead search for a safe place to stand.

## Cooldown and failure

- A successful teleport starts a cooldown (20 ticks by default for the industrial ones).
  The cooldown belongs to the player and is shared by every teleporter they carry.
- Using a teleporter while it is cooling down shows a red message in chat.
- A teleport that cannot be completed — for example a destination that is not loaded —
  also shows a red message instead of silently doing nothing.
- Built-in teleporters have unlimited durability. Both the trigger and the cooldown can be
  changed in the config file, see [Configuration](config.md).

## Scripted teleporters

Scripts can create more teleporters, including ones bound to the End, the Nether or a
dimension of another mod. See [Scripting Teleporters](teleporter-scripting.md).
