# Dynamic Waters Forge Fix

**Unofficial** fix for **Dynamic Waters** on **Forge 1.20.1**: river cuts get each biome's own surface
(sand, terracotta, snow, stone...) instead of grass everywhere.

> Not affiliated with or endorsed by Dynamic Waters or its author. This mod contains **no code from Dynamic Waters**.

## What it fixes

On Forge 1.20.1, Dynamic Waters 14.0.0 cannot reach Minecraft's surface rules. It looks up three Minecraft
methods by reflection using development names (`updateXZ`, `updateY`, `tryApply`), but a real Forge game uses
different (SRG) names, so the lookup fails. Dynamic Waters then logs:

```
[Dynamic Waters] Surface rules out of reach (java.lang.NoSuchMethodException: net.minecraft.world.level.levelgen.SurfaceRules$Context.updateXZ(int,int)); river cuts are dressed in grass.
```

...and every river cut is dressed in **grass**, even in deserts, badlands, snowy biomes or stone biomes.

This mod corrects those three method names while Dynamic Waters loads (a tiny mixin), so Dynamic Waters can use
the surface rules again and river cuts match the biome around them. Nothing else in Dynamic Waters is changed.

## Before vs after

- **Before:** river cuts have green grass on their walls in every biome — deserts, badlands, snowy and stone biomes.
- **After (with this fix):** river cuts take the biome's own surface. Snowy/mountain river with gravel and stone walls:

![Snowy mountain river with gravel and stone walls](https://raw.githubusercontent.com/Mago006/dw-forge-fix/main/docs/images/after-snowy-river.png)

<!-- Dica: também dá para subir os prints na aba "Images" do projeto no CurseForge e usar esses links. -->

## How to check it works

1. Open `logs/latest.log` after creating or loading a world.
2. You should see:
   ```
   [Dynamic Waters Forge Fix] Dynamic Waters surface rules: 'updateXZ' -> 'm_189569_'
   [Dynamic Waters Forge Fix] Dynamic Waters surface rules: 'updateY' -> 'm_189576_'
   [Dynamic Waters Forge Fix] Dynamic Waters surface rules: 'tryApply' -> 'm_183550_'
   ```
3. The warning `Surface rules out of reach` should **no longer** appear.

## Compatibility

- **Minecraft:** 1.20.1
- **Loader:** Forge 47.x (tested on 47.4.28)
- **Dynamic Waters:** 14.0.0
- **Sides:** install on client and server (world generation runs on the server).

Only the versions above are verified. Other Dynamic Waters versions may or may not need this fix.

**Known limitation:** Dynamic Waters' water particle code has a similar name issue (`addAlwaysVisibleParticle`).
It already falls back to normal particles, so it is not fixed in this version.

## FAQ

**Do I need Dynamic Waters?**
It is an optional dependency: without Dynamic Waters this mod simply does nothing (no crash). It is only
useful together with Dynamic Waters.

**Does it work on existing worlds?**
Yes, but only for chunks generated after you install it. Rivers that were already generated keep their grass.

**Can I use it in my modpack?**
Yes. It is MIT licensed; include it freely.

**Does it replace Dynamic Waters or include its files?**
No. You still need to download Dynamic Waters from its official page. This mod only ships its own small patch.

**Will this be needed forever?**
Hopefully not. This is a temporary workaround; once Dynamic Waters fixes it upstream, this mod will no longer
be needed and you can remove it.

## Issues and source

Found a problem? Please report it on this mod's issue tracker (link on the project sidebar), **not** to
Dynamic Waters. Source code: see the project's Source link.

## Credits

- **Dynamic Waters** by **AdamNew**, all credit for the river generation goes to them.
- Fix by **Mago006**. License: MIT.

---

## Formulário do CurseForge (não colar na página — referência para preencher o upload)

| Campo | Valor |
|---|---|
| Nome do projeto | `Dynamic Waters Forge Fix` |
| Resumo (96 caracteres) | `Unofficial Forge 1.20.1 fix: Dynamic Waters river cuts use each biome's surface instead of grass` |
| Categoria principal | Bug Fixes |
| Categorias extras | World Gen; Utility & QoL (opcional) |
| Licença | MIT License |
| Versão do jogo | 1.20.1 |
| Loader | Forge |
| Ambiente | Cliente e Servidor |
| Java | Java 17 |
| Relação de dependência | Dynamic Waters → **Optional Dependency** |
| Release type | **Release** (só depois da matriz de testes toda OK; senão usar **Beta**) |
| Arquivo | `dwforgefix-1.0.0.jar` (SHA-256 `963DD4962C8022182E032E2E3AC5CA0A8FEE5AE70A6CF72D6DC2F704D4EC997A`) |
| Display name do arquivo | `Dynamic Waters Forge Fix 1.0.0` |
| Ícone/logo | próprio (não usar a marca/logo do Dynamic Waters) |
| Links | Source e Issues: repositório público do mod (criar antes e preencher também em `mods.toml`) |

Contagem do resumo conferida: 96 caracteres (limite 100).

### Changelog para colar (Markdown)

```
## 1.0.0
### Fixed
- Dynamic Waters 14.0.0 on Forge 1.20.1 could not reach Minecraft's surface rules ("Surface rules out of reach (NoSuchMethodException ... updateXZ)"), so every river cut was dressed in grass. River cuts now use each biome's own surface again (affects newly generated chunks only).
```
