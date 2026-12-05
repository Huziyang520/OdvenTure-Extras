---
navigation:
  title: Troubleshooting
  position: 6
---

# Troubleshooting

## My save will not open

The log mentions a dimension that cannot be found, followed by
`Failed to load level data or datapacks`. A dimension this save has visited no
longer exists.

The three built-in dimensions travel inside the mod, so this only happens to a
dimension you created with a script. Put the script back with exactly the same
name, start the game once, and the save opens again. Removing a dimension that a
save has used always has this result, so check your saves before renaming or
deleting one.

## The commands are missing

`/odventure` and `/bonuspackage` need **KubeJS**. Without it the mod still
provides the dimensions, the data pack and the teleporters, and writes a note to
the log at startup. Install KubeJS and restart.

## The book does nothing

This book is powered by **GuideME**. Without it the book item is not created at
all, so install GuideME and restart. The book then appears in the creative tab
**Tools & Utilities**.

## There is no config screen

That screen comes from **Neo Configuration Screen Port**, which is required on the
client; a client without it refuses to start. On a dedicated server there is no
in-game screen, so edit `config/odventure_extras-common.toml` by hand instead.

## A teleporter does nothing

- Watch the chat: a cooldown and a failed teleport both show a red message.
- The destination must be loaded. A dimension nobody has visited yet cannot be
  reached with an item from another dimension.
- The first use returns to the remembered spot; a brand new world falls back to
  the configured landing position.

## A dimension looks empty, or still has the old layout

A dimension's terrain is set when the world is created and stored in
`level.dat`. Worlds made before the platform was raised keep the old layout.
Create a new world to see the platform described in this guide.

## The modular pattern is missing

Only chunks that are generated for the first time are decorated. A chunk that
already existed keeps its blocks, including anything a player built. The pattern
is also skipped when the platform block at height 63 is not the expected one,
which happens in old worlds.

## My bonus data disappeared

Look next to `bonus_data.json`:

- `bonus_data.json.bak` is the previous version, saved before each write.
- `bonus_data.unreadable-<time>.json` is a file that could not be read. Fix the
  text and rename it back to `bonus_data.json`.

Claims and used keys are tied to a save folder. Copying a world to another folder
starts with fresh data unless you copy the matching folder too.
