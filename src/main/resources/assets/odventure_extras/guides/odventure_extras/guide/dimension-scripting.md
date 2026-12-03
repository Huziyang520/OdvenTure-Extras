---
navigation:
  parent: dimensions.md
  title: Scripting Dimensions
  position: 1
---

# Scripting Dimensions

Inside `kubejs/startup_scripts/` a script can define its own flat dimension:

```javascript
OdventureDimension.create({
    id: "my_platform",                  // odventure: is added when the namespace is omitted
    layers: [
        { block: "minecraft:stone_bricks", height: 3 },
        { block: "minecraft:smooth_quartz", height: 3 }
    ],
    doDaylightCycle: false,
    mobSpawnAllowed: false,
    explosionBreakBlock: false,
    fixedBrightness: 15,
    generateStructures: false
});
```

## Options

| Key | Type | Default | Effect |
|-----|------|---------|--------|
| `id` | String | required | Dimension id. A missing namespace becomes `odventure:`. |
| `layers` | Array | empty | Flat layers `{ block, height }`, bottom to top. `height` defaults to 1, `block` defaults to the `minecraft:` namespace. |
| `doDaylightCycle` | Boolean | `false` | `false` fixes the time at noon. |
| `mobSpawnAllowed` | Boolean | `false` | Whether monsters may spawn. |
| `explosionBreakBlock` | Boolean | `false` | `false` keeps explosions from destroying blocks in this dimension. |
| `fixedBrightness` | Integer | `15` | Ambient light, converted to `value / 15`. Values outside 0..15 are treated as 0. |
| `generateStructures` | Boolean | `false` | Whether vanilla structures may generate. |
| `doWeatherCycle` | Boolean | `false` | Accepted but has no effect on this game version; rain is controlled by the global game rule. |
| `gravityModifier` | Float | `1.0` | Accepted but has no effect; gravity belongs to the entity, not to the dimension. |

## Rules

- The three built-in ids cannot be replaced. A script that uses one of them is logged and
  ignored; the built-in definition wins.
- Dimensions are registered at startup only. Restart the game after every change.
- Never delete a dimension that an existing save has visited. `level.dat` refers to its
  dimension type, and a missing definition makes the save impossible to open.
- The generated data pack in the save keeps the scripts' dimensions alive; restoring the
  script with the same id is enough to repair such a save.
- Every new chunk in a modular dimension is decorated once. Chunks that already exist are
  left alone, so player builds are never overwritten.
