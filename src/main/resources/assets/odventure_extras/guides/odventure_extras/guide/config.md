---
navigation:
  title: Configuration
  position: 5
---

# Configuration

The mod keeps one common config file:

```
config/odventure_extras-common.toml
```

It is created on the first start. Edit it while the game is closed, or install
**Neo Configuration Screen Port** to get an in-game screen: the config button of the mod
in the mod list then opens it. Without that port the file is still used, only the screen
is missing.

## Dimensions

| Option | Default | Effect |
|--------|---------|--------|
| `builtInExplosionProtection` | `true` | Explosions do not break blocks inside the three built-in dimensions. Script dimensions use their own `explosionBreakBlock` option. |
| `teleportX` / `teleportY` / `teleportZ` | `0` / `64` / `0` | Landing spot of `/odventure dimension tp` and the fallback landing spot of the built-in teleporters. `64` is the surface of the built-in platforms. |

## Teleporters

| Option | Default | Effect |
|--------|---------|--------|
| `builtInTeleporters` | `true` | Registers the six built-in teleporters. Turning it off does not delete items that already exist in a save. |
| `infiniteUse` | `true` | Built-in teleporters never consume durability. |
| `industrialActivation` | `INSTANT` | `INSTANT` teleports on right click, `HOLD` requires holding the button. |
| `industrialCooldownTicks` | `20` | Cooldown after a successful industrial teleport, in ticks. `0` disables it. |
| `vanillaActivation` | `HOLD` | Trigger of the Overworld, Nether and End teleporters. |
| `vanillaHoldTicks` | `40` | Hold duration of those three teleporters, in ticks. |

## Commands

| Option | Default | Effect |
|--------|---------|--------|
| `adminPermissionLevel` | `2` | Permission level needed by the editing and admin commands of `/bonuspackage`. `2` is a normal operator, `4` the server owner. |

## Bonus packages

| Option | Default | Effect |
|--------|---------|--------|
| `dataDirectory` | `config/odventureextras/bonus_data` | Folder for the per-save package data, relative to the game or server directory. A blank value or one containing `..` falls back to the default. |

## After changing values

Most options are read when they are used and apply immediately. The teleporter triggers
and the landing spot are read when the items are registered or used; restart the game if
a change does not show up.
