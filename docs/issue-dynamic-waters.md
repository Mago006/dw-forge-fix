<!-- Texto para abrir issue em https://github.com/AdamNewGames/dynamicwaters-public/issues (o usuário abre).
     Antes de abrir: procurar issue parecida já existente; preencher o link do fix no fim. -->

**Title:** [Forge 1.20.1] "Surface rules out of reach" – SurfaceGround reflection uses Mojang names, river cuts always grass

### Description

On Forge 1.20.1 (production, not dev), `com.AdamNew.dynamicwaters.SurfaceGround` fails in its static
initializer and every river cut is dressed in grass, in every biome (deserts, badlands, snowy biomes,
Terralith stone biomes, ...).

Log:

```
[Dynamic Waters] Surface rules out of reach (java.lang.NoSuchMethodException: net.minecraft.world.level.levelgen.SurfaceRules$Context.updateXZ(int,int)); river cuts are dressed in grass.
```

**Environment:** Minecraft 1.20.1, Forge 47.4.28, Dynamic Waters 14.0.0 (the same code is present in 14.1.0).

### Cause

`SurfaceGround.<clinit>` looks up Minecraft methods by reflection using the official (Mojang) names:

- `SurfaceRules$Context.updateXZ(int, int)`
- `SurfaceRules$Context.updateY(int, int, int, int, int, int)`
- `SurfaceRules$SurfaceRule.tryApply(int, int, int)`

These names exist in the dev environment, but a production Forge 1.20.1 runtime uses SRG names, and `reobfJar`
does not rewrite string literals, so `getDeclaredMethod`/`getMethod` throw `NoSuchMethodException`.

| Mojang name | SRG name (1.20.1) |
|---|---|
| `SurfaceRules$Context.updateXZ(II)V` | `m_189569_` |
| `SurfaceRules$Context.updateY(IIIIII)V` | `m_189576_` |
| `SurfaceRules$SurfaceRule.tryApply(III)Lnet/minecraft/world/level/block/state/BlockState;` | `m_183550_` |

### Suggested fix

Use the SRG names through Forge's `ObfuscationReflectionHelper`, which works in both dev and production:

```java
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;

// contextClass / ruleClass = the SurfaceRules$Context / SurfaceRules$SurfaceRule classes you already resolve
Method updateXZ = ObfuscationReflectionHelper.findMethod(
        contextClass, "m_189569_", int.class, int.class);
Method updateY = ObfuscationReflectionHelper.findMethod(
        contextClass, "m_189576_",
        int.class, int.class, int.class, int.class, int.class, int.class);
Method tryApply = ObfuscationReflectionHelper.findMethod(
        ruleClass, "m_183550_", int.class, int.class, int.class);
// findMethod remaps the SRG name in dev and calls setAccessible(true).
```

(Alternatively, an access transformer or an accessor/invoker mixin would avoid reflection entirely.)

The same pattern seems to affect `WaterParticleMixin`, which calls `getMethod("addAlwaysVisibleParticle", ...)`
(SRG `m_7107_`). It currently falls back to `addParticle`, so it is less visible, but it throws an exception
on that path.

### Temporary workaround

I published a small, unofficial MIT-licensed fix mod that rewrites those three names at load time with a mixin
(no Dynamic Waters code included): https://github.com/Mago006/dw-forge-fix. With it, the log shows
`'updateXZ' -> 'm_189569_'` etc., the warning disappears and river cuts use the biome surface again.
I'm happy to retire it as soon as this is fixed upstream. Thanks for the mod!
