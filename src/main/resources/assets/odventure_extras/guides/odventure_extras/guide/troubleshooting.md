---
navigation:
  title: Troubleshooting
  position: 6
---

# Troubleshooting

## The save refuses to load

Log line:

```
Failed to get element ResourceKey[minecraft:dimension_type / odventure:...]
Failed to load level data or datapacks, can't proceed with server load
```

A dimension recorded in `level.dat` has no definition any more. The three built-in
dimensions ship inside the mod jar, so this only happens to a script dimension whose
script was removed, renamed or no longer loads.

Fix: restore the `OdventureDimension.create` call with exactly the same `id` and start the
game once. The data pack inside the save is rewritten from the scripts and the save opens
again. Deleting a dimension while a save has visited it always has this consequence —
check your saves before renaming or removing one.

## No commands

`/odventure` and `/bonuspackage` do not exist when **KubeJS** is not installed. The mod
logs a warning at startup and keeps the dimensions, the data pack and the teleporters
working. Install KubeJS and restart.

## The guide book does nothing

The guide book needs **GuideME**. Without it the item is not registered at all. Install
GuideME and restart; the book is then in the creative tab **Tools & Utilities**.

## There is no config screen

Install **Neo Configuration Screen Port**. It adds the config button that renders the
config file as a screen. Without it, edit `config/odventure_extras-common.toml` directly.

## A teleporter does nothing

- Watch the chat: a red message is shown for a cooldown and for a failed teleport.
- The destination dimension must be loaded. A dimension that no player has visited yet
  cannot be reached from another dimension by an item.
- The first use returns to the remembered position; a fresh world falls back to the
  configured landing spot.

## A dimension looks empty or the old layout

The terrain of a dimension is fixed when the world is created and stored in `level.dat`.
A world created before the platform was raised keeps its old layout. Create a new world to
get the platform described in this guide.

## The modular pattern is missing

Only chunks that are generated for the first time are decorated. A chunk that already
existed keeps its blocks, including anything a player built there. The pattern is also
skipped when the platform block at Y = 63 is not the expected one, for example in an old
world.

## Bonus data disappeared

Look next to `bonus_data.json`:

- `bonus_data.json.bak` is the previous version, written before every save.
- `bonus_data.unreadable-<timestamp>.json` is a file that could not be parsed. Fix the
  JSON and rename it back to `bonus_data.json`.

Claims and consumed keys are per save folder. Copying a world to another folder starts
with its own data unless you copy the matching folder as well.
