---
navigation:
  parent: teleporters.md
  title: Scripting Teleporters
  position: 1
---

# Scripting Teleporters

A script in `kubejs/startup_scripts/` can register its own teleporter item:

```javascript
OdventureTeleporter.create({
    itemId: "my_platform_teleporter",
    boundDimension: "odventure:my_platform",
    targetMode: "last",                  // "last" or "fixed"
    targetPos: { x: 0, y: 64, z: 0 },    // fallback, and the target of "fixed"
    activation: "instant",               // "instant" or "hold"
    holdTicks: 40,                       // 20 ticks = 1 second
    infiniteUse: true,
    cooldownTick: 20,
    tooltip: ["Travels to my platform"],
    modelResource: "odventure_extras:item/industrial_sand_teleporter"
});
```

## Options

| Key | Type | Default | Effect |
|-----|------|---------|--------|
| `itemId` | String | required | Item id. A missing namespace becomes `odventure:`. |
| `boundDimension` | String | required | Destination dimension, any namespace. |
| `targetMode` | String | `"last"` | `"last"` returns to where you last left the dimension; `"fixed"` always uses `targetPos`. |
| `targetPos` | Object | optional | `{ x, y, z }` landing spot. Without it a safe spot is searched. |
| `activation` | String | `"instant"` | `"instant"` teleports on right click; `"hold"` needs the button to be held. |
| `holdTicks` | Integer | `40` | Hold duration for `"hold"`. |
| `infiniteUse` | Boolean | `true` | `false` consumes one point of durability per successful teleport. |
| `cooldownTick` | Integer | `20` | Right click cooldown in ticks; `0` disables it. Shared per player. |
| `tooltip` | Array | empty | Extra tooltip lines. |
| `modelResource` | String | optional | Texture of the item, for example `odventure_extras:item/my_item`. |

## Models and textures

An item without a model shows the purple and black missing texture. For every scripted
teleporter the mod writes a generated item model into

```
config/odventureextras/generated_resources/assets/<namespace>/models/item/<path>.json
```

which is loaded as a required client resource pack. The texture itself still has to exist
in a resource pack at `assets/<namespace>/textures/item/<path>.png`. Pointing
`modelResource` at an existing texture — as in the example above — needs no new art.

## Behaviour

Scripted teleporters use the same cooldown, failure message and `"last"` memory as the
built-in ones. A script cannot replace a built-in item id; the later registration is
logged and skipped.
