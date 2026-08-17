# Spartan Fire — NeoForge 1.21.1 port

> **Unofficial NeoForge port** of **[Spartan Fire](https://github.com/KreloX/SpartanFire) 2.1.0** by **KreloX**, converted from the Forge 1.20.1 source.

Spartan Fire is the Ice and Fire add-on for Spartan Weaponry: it turns Ice and Fire's dragon
materials into the full Spartan weapon set (daggers, spears, battleaxes, boomerangs, …) and adds
the traits that make them behave like dragon gear — fire/ice damage bonuses, burning, freezing,
poison and shock on hit.

| | |
|---|---|
| Minecraft | 1.21.1 |
| Loader | NeoForge 21.1.233 (`[21.1.0,)`) |
| Java | 21 |
| Build | ModDevGradle 2.0.141, Gradle 9.2.1 |
| Jar | `spartanfire-1.21.1-2.1.0-unofficial.jar` |
| Status | Builds clean; loaded and played in a 115-mod 1.21.1 pack |

## Dependencies

| Mod | Requirement | Notes |
|---|---|---|
| [Ice and Fire: Community Edition](https://modrinth.com/mod/ice-and-fire-ce) | **required**, `[2.0,)` | Provides the dragon materials |
| [Citadel](https://modrinth.com/mod/citadel) | **required** (via Ice and Fire) | |
| [Spartan Weaponry](https://www.curseforge.com/minecraft/mc-mods/spartan-weaponry) | **required**, `[1.2.0,)` | Uses the unofficial 1.21.1 build, mod id `spartan_weaponry_unofficial` |
| [Spartan Toolkit](https://github.com/AEBT8527/spartan-toolkit-neoforge-1.21.1) | **required**, `[1.6.0,)` | Use the matching NeoForge 1.21.1 port |

Dependency jars are **not** in this repository — put your own copies in `libs/` before building.

## What changed in the port

**Content: the Myrmex weapons are gone, and they had to be.** Ice and Fire **Community Edition 2.0
removed the Myrmex entirely** — a jar-wide search for `myrmex` returns nothing. Spartan Fire's
desert/jungle Myrmex chitin material therefore has no items to build from, so the material was
dropped along with **420 generated data files** (models, recipes, tags, lang entries) for those
weapons. Everything else — dragonbone, dragonsteel fire/ice/lightning, silver, myrmex-free traits —
is intact. The single remaining `myrmex` mention is a commented-out material entry in
`SpartanFire.java`, kept so the cut is obvious to anyone reading the source.

**Code:** all 9 Java files were touched.
- `net.minecraftforge.*` → `net.neoforged.*`, `mods.toml` → `neoforge.mods.toml`, ForgeGradle →
  ModDevGradle, mixin config to `JAVA_21`
- `RegistryObject` → `DeferredHolder`, `ForgeRegistries` → `BuiltInRegistries`,
  `new ResourceLocation` → `ResourceLocation.fromNamespaceAndPath`
- **`MobType` no longer exists in 1.21.** `NonArthropodDamageBonusTrait` used
  `MobType.ARTHROPOD`; it now tests the entity type tag `minecraft:arthropod` instead, which is
  where vanilla moved that classification.
- Damage/effect traits rebuilt against 1.21's `Holder<MobEffect>` API and the new
  `LivingIncomingDamageEvent` (Forge's `LivingHurtEvent` is gone)
- Item state moved from NBT to **data components**

## Building

```bash
# JDK 21 required
./gradlew build      # -> build/libs/spartanfire-1.21.1-2.1.0-unofficial.jar
```

Datagen (`./gradlew runData`) regenerates the item models and recipes; the generated output is
committed so a plain `build` is enough.

## Credits & license

Spartan Fire is by **KreloX** — [GitHub](https://github.com/KreloX) ·
[CurseForge](https://www.curseforge.com/minecraft/mc-mods/spartan-fire). This is an **unofficial
port**, not affiliated with or endorsed by the author; all credit for the mod belongs to them.

Licensed under the **MIT License**, same as upstream — see [`LICENSE`](LICENSE).
