---
navigation:
  title: Getting Started
  position: 1
item_ids:
  - odventure_extras:guide_book
---

# Getting Started

## Installing

1. Drop the mod jar into the `mods` folder of your client or server.
2. On the **client**, also install **Neo Configuration Screen Port**. The in-game
   settings screen needs it and a client without it will not start. A dedicated
   server does not need it.
3. Install **KubeJS** only if you want to use the commands and scripts. The built-in
   dimensions and teleporters work without it.
4. Start the game once so the mod can create its files.

## Opening this book

Take <ItemLink id="guide_book" /> from the creative tab **Tools & Utilities**, or
give yourself one:

<CommandLink command="/give @s odventure_extras:guide_book">/give @s odventure_extras:guide_book</CommandLink>

Right-click it to read. While you hover over any item from this mod, hold the
GuideME key (default **G**) to jump to the page that explains it.

## Where the mod keeps its files

| Folder | What lives there |
|--------|------------------|
| `config/odventure_extras-common.toml` | The settings file |
| `config/odventureextras/bonus_data/` | Bonus package data, one folder per save |
| `kubejs/startup_scripts/` | Your dimension, teleporter and package scripts |
| `<save>/datapacks/odventure_extras_dimensions/` | A data pack generated from your scripts |

## Restart after changing scripts

Dimensions and items are created once, while the game starts. After editing a
script, restart the game completely. Pressing F3+T or running `/reload` is not
enough.

## Settings

The mod writes `config/odventure_extras-common.toml` the first time it starts.
You can edit it by hand, or open it in game: click the config button next to
Odventure Extras in the mod list. Every option is described in
[Configuration](config.md).
