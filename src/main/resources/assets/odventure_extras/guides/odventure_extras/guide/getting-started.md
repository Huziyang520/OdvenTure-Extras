---
navigation:
  title: Getting Started
  position: 1
item_ids:
  - odventure_extras:guide_book
---

# Getting Started

## Installing

1. Put the mod jar into the `mods` folder of your instance or server.
2. Install **KubeJS** as well, otherwise the commands and scripts stay disabled.
3. Install **GuideME** to get this guide and its book.
4. Start the game once. The mod creates its data folders on the first server start.

## Opening this guide

Crafting the book is not defined; take <ItemLink id="guide_book" /> from the creative
tab **Tools & Utilities**, or give it to yourself:

<CommandLink command="/give @s odventure_extras:guide_book">/give @s odventure_extras:guide_book</CommandLink>

Right-click the book to open this guide. While hovering any item of this mod, hold the
GuideME hotkey (default **G**) to jump straight to the page that explains it.

## Folders

| Folder | Content |
|--------|---------|
| `config/odventure_extras-common.toml` | The mod's configuration file |
| `config/odventureextras/bonus_data/` | Bonus package data, one folder per save |
| `kubejs/startup_scripts/` | Your dimension, teleporter and package scripts |
| `<save>/datapacks/odventure_extras_dimensions/` | Dimension data pack generated from your scripts |

## Restart after editing scripts

Dimensions and items are registered once, during startup. A script change only takes
effect after a full restart — reloading with F3+T or `/reload` is not enough.

## Configuration

The mod writes `config/odventure_extras-common.toml` on first start. Edit it by hand, or
install **Neo Configuration Screen Port** and use the config button in the mod list.
See [Configuration](config.md) for every option.
