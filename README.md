# Dynamic Waters Forge Fix

An **unofficial** fix for [Dynamic Waters](https://github.com/AdamNewGames/dynamicwaters-public) on **Forge 1.20.1**.
It makes the walls of Dynamic Waters' river cuts use each biome's own surface (sand, red sand/terracotta,
snow, stone...) instead of grass everywhere.

> This project is **not affiliated with or endorsed by Dynamic Waters or its author**. It contains **no code
> from Dynamic Waters**; it only adjusts, at load time, the method names that Dynamic Waters asks for.

## The problem

Dynamic Waters 14.0.0 (and 14.1.0, which has the same code) looks up three Minecraft methods by reflection in
the static initializer of `com.AdamNew.dynamicwaters.SurfaceGround`, using the **development (Mojang) names**:

| Class | Mojang name | Production (SRG) name |
|---|---|---|
| `SurfaceRules$Context` | `updateXZ(int,int)` | `m_189569_` |
| `SurfaceRules$Context` | `updateY(int,int,int,int,int,int)` | `m_189576_` |
| `SurfaceRules$SurfaceRule` | `tryApply(int,int,int)` | `m_183550_` |

A production Forge 1.20.1 game runs with SRG names, and reobfuscation does not rewrite strings, so the lookup
throws `NoSuchMethodException`. Dynamic Waters catches it and logs:

```
[Dynamic Waters] Surface rules out of reach (java.lang.NoSuchMethodException: net.minecraft.world.level.levelgen.SurfaceRules$Context.updateXZ(int,int)); river cuts are dressed in grass.
```

From then on every river cut is dressed in grass, in every biome: deserts, badlands, snowy biomes, Terralith's
stone biomes, and so on.

## The fix

A single `@Pseudo` mixin (`remap = false`) targets `SurfaceGround.<clinit>` and uses `@ModifyArg` on the
`Class.getDeclaredMethod` / `Class.getMethod` calls to replace `updateXZ`, `updateY` and `tryApply` with their
SRG names (passed through `ObfuscationReflectionHelper.remapName`, so it also works in a dev environment).
Any other lookup is left untouched.

If Dynamic Waters is not installed, the mixin target does not exist and the mod does nothing.

## Installation

1. Install Minecraft Forge 1.20.1 (47.x) and Dynamic Waters.
2. Drop `dwforgefix-<version>.jar` into the `mods` folder.
3. Install it on both client and server (on a dedicated server, world generation happens on the server).

Only chunks generated **after** installing the fix are affected; already generated terrain does not change.

## How to check it works

In `logs/latest.log` you should see:

```
[Dynamic Waters Forge Fix] Dynamic Waters surface rules: 'updateXZ' -> 'm_189569_'
[Dynamic Waters Forge Fix] Dynamic Waters surface rules: 'updateY' -> 'm_189576_'
[Dynamic Waters Forge Fix] Dynamic Waters surface rules: 'tryApply' -> 'm_183550_'
```

and the warning `Surface rules out of reach` should be gone. These lines appear when `SurfaceGround` is first
loaded (usually when world generation starts), not necessarily at the main menu.

## Compatibility

| | Version |
|---|---|
| Minecraft | 1.20.1 |
| Forge | 47.x (tested on 47.4.28; Dynamic Waters itself requires 47.4.10+) |
| Dynamic Waters | 14.0.0 (14.1.0 has identical code but has not been tested in game yet) |

Not needed (and not built) for other loaders or Minecraft versions.

### Known limitation

Dynamic Waters' `WaterParticleMixin` also uses a Mojang name (`getMethod("addAlwaysVisibleParticle")`, SRG
`m_7107_`). It falls back to `addParticle`, so particles still show up; this fix does not touch it (yet).

## Building

Requires a JDK (17 or newer) to run Gradle; the project compiles with a **Java 17 toolchain**
(downloaded automatically by Gradle if missing).

```
./gradlew build          # Linux/macOS
.\gradlew.bat build      # Windows
```

The reobfuscated jar is written to `build/libs/dwforgefix-<version>.jar`.

## Credits

- **Dynamic Waters** is made by **AdamNew** ([AdamNewGames/dynamicwaters-public](https://github.com/AdamNewGames/dynamicwaters-public),
  MPL-2.0). All credit for the river generation goes to them; this is only a compatibility patch.
- Fix by Mago006.

## License

[MIT](LICENSE)
