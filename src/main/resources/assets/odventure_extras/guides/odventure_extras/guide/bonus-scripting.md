---
navigation:
  parent: bonus-packages.md
  title: Scripting Bonus Packages
  position: 1
---

# Scripting Bonus Packages

A script in `kubejs/startup_scripts/` can register packages and maintain the blacklist of
mod reward pools.

```javascript
OdventureBonusPackage.create({
    name: "starter_pack",
    items: [
        { id: "minecraft:wooden_pickaxe", count: 1 },
        { id: "minecraft:cooked_beef", count: 16 },
        { id: "minecraft:diamond_sword", count: 1,
          nbt: '{Enchantments:[{id:"minecraft:sharpness",lvl:5s}]}' }
    ],
    key: "WELCOME-2026"        // optional one-time key
});

// Keep these items out of every mod reward pool:
OdventureBonusPackage.blacklist("modid:some_item");
OdventureBonusPackage.allow("modid:some_item");
OdventureBonusPackage.clearBlacklist();
```

## Options

| Key | Type | Effect |
|-----|------|--------|
| `name` | String | Package name, required. Re-using the name of a package created by a command overrides it. |
| `items` | Array | `{ id, count, nbt }`. `count` defaults to 1, `nbt` is an SNBT string. |
| `key` | String | Optional one-time key, the same thing `/bonuspackage lock` sets. |

## Blacklist

`blacklist`, `allow` and `clearBlacklist` only affect packages created with
`/bonuspackage build mod`. A mod pool resolves its items when it is claimed, so items
added by another mod later are included automatically, and blacklisted ids are skipped.

## Dynamic rewards are not supported

`dynamicReward` functions from the early design are not called. A server thread cannot
safely call back into a script function later. Register one package per outcome instead
and hand it out from a server script event with a command such as
`/bonuspackage give <player> <name>`.
