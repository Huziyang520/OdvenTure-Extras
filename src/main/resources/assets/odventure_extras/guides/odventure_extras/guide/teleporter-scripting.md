---
navigation:
  parent: teleporters.md
  title: Scripting Teleporters
  position: 1
---

# Scripting Teleporters

A script in `kubejs/startup_scripts/` can create its own teleporter item. The
example below returns you to your own platform:

1. `OdventureTeleporter.create({`
2. `    itemId: "my_platform_teleporter",`
3. `    boundDimension: "odventure:my_platform",`
4. `    targetMode: "last",`
5. `    targetPos: { x: 0, y: 64, z: 0 },`
6. `    activation: "instant",`
7. `    cooldownTick: 20`
8. `});`

## What you can set

| Key | Type | Default | Meaning |
|-----|------|---------|---------|
| `itemId` | text | required | The item name. A missing namespace becomes `odventure:`. |
| `boundDimension` | text | required | Destination dimension, from any namespace. |
| `targetMode` | text | `"last"` | `"last"` returns to where you left; `"fixed"` always uses `targetPos`. |
| `targetPos` | position | optional | `x`, `y`, `z` landing spot. Without it a safe spot is found. |
| `activation` | text | `"instant"` | `"instant"` on right-click, `"hold"` while holding the button. |
| `holdTicks` | number | `40` | Hold time for `"hold"`, 20 ticks per second. |
| `infiniteUse` | yes/no | `true` | When off, each teleport costs one point of durability. |
| `cooldownTick` | number | `20` | Delay before it can be used again. `0` turns the delay off. |
| `tooltip` | list | empty | Extra lines shown when you hover the item. |
| `modelResource` | text | optional | The texture, for example `odventure_extras:item/my_item`. |

## Giving it a look

An item without a model shows the purple and black missing texture. For every
scripted teleporter the mod writes a ready-made item model into
`config/odventureextras/generated_resources/`, which is loaded automatically.
The picture itself still has to exist in a resource pack at
`assets/<namespace>/textures/item/<path>.png`.

The easy way is to point `modelResource` at a texture that already exists, such
as one of the built-in teleporters. Then you need no new artwork at all.

## Sharing behaviour with the built-in ones

Scripted teleporters use the same cooldown, the same failure message and the
same "last place" memory as the built-in ones. A script cannot replace a
built-in item; a second registration with the same name is logged and skipped.
