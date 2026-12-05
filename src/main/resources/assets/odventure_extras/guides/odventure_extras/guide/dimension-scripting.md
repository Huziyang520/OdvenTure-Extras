---
navigation:
  parent: dimensions.md
  title: Scripting Dimensions
  position: 1
---

# Scripting Dimensions

Put a script in `kubejs/startup_scripts/` and it can build a flat dimension of
your own. Here is the smallest useful example:

1. `OdventureDimension.create({`
2. `    id: "my_platform",`
3. `    layers: [`
4. `        { block: "minecraft:stone_bricks", height: 3 }`
5. `    ],`
6. `    mobSpawnAllowed: false,`
7. `    fixedBrightness: 15`
8. `});`

The `id` becomes `odventure:my_platform` because the namespace defaults to
`odventure:`. Layers are listed from the bottom up.

## What you can set

| Key | Type | Default | Meaning |
|-----|------|---------|---------|
| `id` | text | required | The dimension name. A missing namespace becomes `odventure:`. |
| `layers` | list | empty | Flat layers of `block` and `height`, listed bottom to top. |
| `doDaylightCycle` | yes/no | `false` | When off, the time stays at noon. |
| `mobSpawnAllowed` | yes/no | `false` | Whether monsters may spawn. |
| `explosionBreakBlock` | yes/no | `false` | When off, explosions cannot break blocks here. |
| `fixedBrightness` | number | `15` | Ambient light, from 0 to 15. |
| `generateStructures` | yes/no | `false` | Whether vanilla structures may generate. |

`block` without a namespace means `minecraft:` and `height` defaults to 1.

## Two settings that do nothing here

`doWeatherCycle` and `gravityModifier` are accepted so old scripts keep loading,
but this version of Minecraft cannot apply them. Weather is controlled by a
world-wide game rule, and gravity belongs to each creature rather than to a
dimension. Both are ignored with a note in the log.

## Good to know

- The three built-in names cannot be replaced. A script that uses one of them is
  logged and skipped.
- Dimensions are created only while the game starts. Restart after every change.
- Never remove a dimension that an existing save has visited. The save records
  it, and losing the definition makes that save impossible to open. Restoring
  the script with the same name repairs it.
- In a modular dimension every new chunk is decorated once. Chunks that already
  exist are left alone, so your builds are never overwritten.
