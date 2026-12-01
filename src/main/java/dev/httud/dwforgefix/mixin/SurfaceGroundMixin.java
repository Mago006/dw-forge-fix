package dev.httud.dwforgefix.mixin;

import cpw.mods.modlauncher.api.INameMappingService;
import dev.httud.dwforgefix.DwForgeFix;
import net.minecraftforge.fml.util.ObfuscationReflectionHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Fixes Dynamic Waters' {@code SurfaceGround} on Forge 1.20.1.
 *
 * <p>Its static initializer looks up three Minecraft methods by reflection using development (Mojang)
 * names: {@code SurfaceRules$Context.updateXZ}, {@code SurfaceRules$Context.updateY} and
 * {@code SurfaceRules$SurfaceRule.tryApply}. A production Forge 1.20.1 game uses SRG names, so the lookup
 * throws {@link NoSuchMethodException}, Dynamic Waters logs "Surface rules out of reach" and every river
 * cut falls back to grass.
 *
 * <p>This mixin rewrites the name argument of those {@code Class.getDeclaredMethod}/{@code Class.getMethod}
 * calls to the SRG names. Every other lookup (e.g. {@code Function.apply}) passes through untouched.
 * {@link ObfuscationReflectionHelper#remapName} keeps it working in a development environment too, where the
 * SRG name is mapped back to the Mojang one.
 *
 * <p>{@code @Pseudo} + {@code remap = false}: the target is another mod's (unobfuscated) class that may not
 * be installed; nothing here needs a refmap.
 */
@Pseudo
@Mixin(targets = "com.AdamNew.dynamicwaters.SurfaceGround", remap = false)
public abstract class SurfaceGroundMixin {

    @ModifyArg(
            method = "<clinit>",
            at = @At(value = "INVOKE",
                    target = "Ljava/lang/Class;getDeclaredMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;"),
            index = 0,
            require = 0)
    private static String dwforgefix$fixDeclaredMethodName(String name) {
        return dwforgefix$toProductionName(name);
    }

    @ModifyArg(
            method = "<clinit>",
            at = @At(value = "INVOKE",
                    target = "Ljava/lang/Class;getMethod(Ljava/lang/String;[Ljava/lang/Class;)Ljava/lang/reflect/Method;"),
            index = 0,
            require = 0)
    private static String dwforgefix$fixPublicMethodName(String name) {
        return dwforgefix$toProductionName(name);
    }

    @Unique
    private static String dwforgefix$toProductionName(String name) {
        final String srg;
        switch (name) {
            case "updateXZ" -> srg = "m_189569_"; // SurfaceRules$Context.updateXZ(II)V
            case "updateY" -> srg = "m_189576_";  // SurfaceRules$Context.updateY(IIIIII)V
            case "tryApply" -> srg = "m_183550_"; // SurfaceRules$SurfaceRule.tryApply(III)BlockState
            default -> {
                return name; // e.g. Function.apply: not a Minecraft method, leave it alone
            }
        }
        // Production: SRG -> SRG (unchanged). Dev (ForgeGradle, official mappings): SRG -> Mojang name.
        String mapped = ObfuscationReflectionHelper.remapName(INameMappingService.Domain.METHOD, srg);
        DwForgeFix.LOGGER.info("[Dynamic Waters Forge Fix] Dynamic Waters surface rules: '{}' -> '{}'", name, mapped);
        return mapped;
    }
}
