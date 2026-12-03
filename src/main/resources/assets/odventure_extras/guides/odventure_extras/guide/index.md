---
navigation:
  title: Odventure Extras
---

# Odventure Extras

Odventure Extras is a helper mod for modpack authors. It ships floating industrial
dimensions, teleporter items that take you back to them, a command driven bonus package
system, and scripting APIs for KubeJS.

<SubPages />

## What is in the box

- **Three built-in industrial dimensions** — a sandstone platform and two modular
  platforms, all floating over the void.
- **Six built-in teleporters** — one per built-in dimension plus one for the Overworld,
  the Nether and the End. By default they return you to where you last left that dimension.
- **Bonus packages** — pack the items of an inventory, a container or a whole mod into a
  package, then hand it out once per player or protect it with a one-time key.
- **Scripting** — `OdventureDimension`, `OdventureTeleporter` and `OdventureBonusPackage`
  let a KubeJS script define all of the above without touching Java.

## Requirements

- **KubeJS** — required for the commands and the scripting APIs.
- **GuideME** — required for this guide book.
- **Neo Configuration Screen Port** — optional, adds the in-game configuration screen.

Without KubeJS the mod still loads: the built-in dimensions, their data pack and the
teleporters keep working, but no `/odventure` or `/bonuspackage` command is registered.
