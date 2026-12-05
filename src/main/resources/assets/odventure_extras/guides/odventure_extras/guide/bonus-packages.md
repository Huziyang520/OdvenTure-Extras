---
navigation:
  title: Bonus Packages
  position: 4
---

# Bonus Packages

A bonus package is a named pile of items stored inside the save. You can fill it
from your inventory, from a chest, or from an entire mod, then hand it out once
per player or protect it with a secret key.

## Commands

Editing and admin commands are for operators. Reading and claiming are open to
everyone.

| Command | Who | What it does |
|---------|-----|--------------|
| `/bonuspackage build <name>` | OP | Creates an empty package. |
| `/bonuspackage build <name> inventory` | OP | Copies your inventory and hotbar into it. Your inventory is not emptied. |
| `/bonuspackage build <name> block add` | OP | Copies the container you are looking at. The container is not emptied. |
| `/bonuspackage build mod <modid> <name>` | OP | Creates a pool of every item that mod adds. The list is built when claimed. |
| `/bonuspackage remove <name>` | OP | Deletes the package. |
| `/bonuspackage list` | everyone | Lists package names only. |
| `/bonuspackage view <name>` | everyone | Shows the items, their count and whether they carry NBT. |
| `/bonuspackage lock <name> key <key>` | OP | Sets a one-time key for this package. |
| `/bonuspackage key <key>` | everyone | Claims the package that belongs to this key. |
| `/bonuspackage give <player> <name>` | OP | Gives the package to an online player. |
| `/bonuspackage reset <player> <name>` | OP | Forgets that the player claimed it, so it can be claimed again. |

Package names are a single word, with no spaces. The `remove`, `view`, `lock`,
`give` and `reset` commands complete names for you.

## How claiming works

- **Without a key** a package can be claimed once per player for the whole life
  of the save. Giving it a second time reports that they already claimed it.
- **With a key** the key is global and single use: the first player to use it
  gets the package, and the key is spent forever.
- Items that do not fit in the inventory drop at the player's feet.
- Enchantments, custom names and all other item data are preserved, whichever
  way you filled the package.

## Where it is stored

Each save keeps its own data, next to the game folder, in
`config/odventureextras/bonus_data/<save>/`.

Inside you find `bonus_data.json` and a backup named `bonus_data.json.bak`.
Saving is atomic, so a crash cannot leave a half-written file. If a hand-edited
file cannot be read, the mod renames it to `bonus_data.unreadable-<time>.json`
and starts with empty claim data rather than refusing to open the world. Fix the
file and rename it back to restore it.

The folder can be moved in the settings; see [Configuration](config.md).

## From a script

Packages can also be created by a KubeJS script, together with a blacklist for
mod reward pools. See [Scripting Bonus Packages](bonus-scripting.md).
