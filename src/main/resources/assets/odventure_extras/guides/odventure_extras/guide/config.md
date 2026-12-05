---
navigation:
  title: Configuration
  position: 5
---

# Configuration

All settings live in one file, `config/odventure_extras-common.toml`, which the
mod writes the first time it starts. Edit it while the game is closed, or open
it in game with the config button that **Neo Configuration Screen Port** adds to
the mod list.

## Dimensions

| Setting | Default | What it does |
|---------|---------|--------------|
| Explosion protection | on | Explosions cannot break blocks inside the three built-in dimensions. |
| Landing X / Y / Z | 0 / 64 / 0 | Where `/odventure dimension tp` and the built-in teleporters land you. Height 64 is the platform surface. |

## Teleporters

| Setting | Default | What it does |
|---------|---------|--------------|
| Enable built-in teleporters | on | Creates the six teleporters. Turning it off does not delete items already in a save. |
| Unlimited durability | on | Built-in teleporters never wear out. |
| Industrial trigger | Instant | How the three industrial teleporters react: a click, or a held click. |
| Industrial cooldown | 20 ticks | Delay after a successful industrial teleport. 0 turns it off. |
| Vanilla trigger | Hold | How the Overworld, Nether and End teleporters react. |
| Vanilla hold time | 40 ticks | How long those three must be held, in ticks. |

## Commands

| Setting | Default | What it does |
|---------|---------|--------------|
| Admin permission level | 2 | The permission level needed for the editing and admin bonus package commands. 2 is a normal operator, 4 the server owner. |

## Bonus packages

| Setting | Default | What it does |
|---------|---------|--------------|
| Data folder | `config/odventureextras/bonus_data` | Where each save's package data is kept. A blank value, or one containing `..`, falls back to the default. |

## After changing a value

Most settings are read when they are used and apply right away. The teleporter
trigger and landing spot are read when a teleporter is used; restart the game if
a change does not seem to take effect.
