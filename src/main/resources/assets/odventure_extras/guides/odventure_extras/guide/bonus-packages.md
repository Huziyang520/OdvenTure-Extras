---
navigation:
  title: Bonus Packages
  position: 4
---

# Bonus Packages

A bonus package is a named list of items stored in the save. Packages can be filled from
an inventory, from a container or from a whole mod, and handed out once per player or
protected by a one-time key.

## Commands

Editing and admin commands need operator permission (level 2 by default, configurable).
`list`, `view` and `key` are available to every player.

| Command | Permission | Effect |
|---------|------------|--------|
| `/bonuspackage build <name>` | OP | Creates an empty package. Fails when the name is already used. |
| `/bonuspackage build <name> inventory` | OP | Copies your inventory and hotbar into the package. Armour, offhand and curio slots are skipped, the inventory is **not** cleared. |
| `/bonuspackage build <name> block add` | OP | Copies every non-empty slot of the container you are looking at (within 20 blocks). The container is **not** cleared. |
| `/bonuspackage build mod <modid> <name>` | OP | Creates a mod reward pool: the items are collected from the registry when the package is claimed, not now. |
| `/bonuspackage remove <name>` | OP | Deletes the package. |
| `/bonuspackage list` | everyone | Lists the package names only. |
| `/bonuspackage view <name>` | everyone | Prints the items with count, name and whether they carry NBT. A mod pool is resolved live. |
| `/bonuspackage lock <name> key <key>` | OP | Sets the one-time key of the package. `/bonuspackage lock <name> <key>` works too. |
| `/bonuspackage key <key>` | everyone | Claims the package that owns this key. The key is consumed globally and never works again. |
| `/bonuspackage give <player> <name>` | OP | Hands the package to an online player. A package without a key can only be given once per player. |
| `/bonuspackage reset <player> <name>` | OP | Forgets that the player claimed this package, so it can be claimed again. |

Package names are single words, spaces are not allowed.

## Claim rules

- **Without a key** a package can be claimed once per player for the whole life of that
  save. Giving it again reports that the player already claimed it.
- **With a key** the key is consumed globally: whoever uses it first gets the package and
  the key is worthless afterwards. Giving a keyed package does not record a claim.
- Items that do not fit into the inventory are dropped on the ground at the player's feet.
- NBT, enchantments and custom names are preserved by every way of filling a package.

## Storage

Data is stored per save, next to the game directory:

```
config/odventureextras/bonus_data/<save folder>/
├── bonus_data.json
└── bonus_data.json.bak
```

The file holds `bonusPackages`, `playerClaims` and `consumedKeys`. Writes are atomic and
the previous file is kept as a backup. A hand-edited file that cannot be parsed is renamed
to `bonus_data.unreadable-<timestamp>.json` and the server starts with empty claim data
instead of refusing to load the world. Rename the file back after fixing it to restore it.

The folder can be changed in the config file, see [Configuration](config.md).

## Scripted packages

Packages can also be created by a KubeJS script, including a blacklist for mod reward
pools. See [Scripting Bonus Packages](bonus-scripting.md).
