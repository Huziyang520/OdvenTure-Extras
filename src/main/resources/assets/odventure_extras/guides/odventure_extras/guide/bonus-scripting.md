---
navigation:
  parent: bonus-packages.md
  title: Scripting Bonus Packages
  position: 1
---

# Scripting Bonus Packages

A script in `kubejs/startup_scripts/` can register packages and keep the
blacklist of mod reward pools under control.

## A finished package, line by line

1. `OdventureBonusPackage.create({`
2. `    name: "starter_pack",`
3. `    items: [`
4. `        { id: "minecraft:wooden_pickaxe", count: 1 },`
5. `        { id: "minecraft:cooked_beef", count: 16 }`
6. `    ],`
7. `    key: "WELCOME-2026"`
8. `});`

`key` is optional; it sets the same one-time key that `/bonuspackage lock` would.
Each entry may also carry `nbt`, written as an SNBT string, to keep enchantments
or a custom name.

## What you can set

| Key | Type | Meaning |
|-----|------|---------|
| `name` | text | Package name, required. Using the name of an existing package overrides it. |
| `items` | list | Entries with `id`, an optional `count` and optional `nbt`. |
| `key` | text | Optional one-time key. |

## Keeping items out of mod pools

These three calls only affect packages made with `/bonuspackage build mod`:

- `OdventureBonusPackage.blacklist("modid:some_item")` — skip this item.
- `OdventureBonusPackage.allow("modid:some_item")` — stop skipping it.
- `OdventureBonusPackage.clearBlacklist()` — skip nothing.

A mod pool is filled when it is claimed, so items another mod adds later are
included automatically, and anything on the blacklist is left out.

## Why not a reward function

Older examples show a `dynamicReward` function that computes rewards on the fly.
It is not called: the server cannot safely jump back into a script later. The
simple replacement is to register one package per outcome and hand it out from a
server script, for example by running `/bonuspackage give <player> <name>`.
