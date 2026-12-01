package dev.httud.dwforgefix;

import com.mojang.logging.LogUtils;
import net.minecraftforge.fml.common.Mod;
import org.slf4j.Logger;

/**
 * Dynamic Waters Forge Fix.
 *
 * <p>Unofficial fix for Dynamic Waters on Forge 1.20.1. Dynamic Waters looks up some Minecraft
 * methods by reflection using their development (Mojang) names, which do not exist in a
 * production Forge 1.20.1 game (it runs on SRG names). The lookup fails and river cuts fall back
 * to grass. The mixin in {@code dev.httud.dwforgefix.mixin} swaps those names for the SRG ones.
 *
 * <p>This class only exists so Forge loads the mod; all the work happens in the mixin, which is
 * declared as optional and does nothing if Dynamic Waters is not installed.
 */
@Mod(DwForgeFix.MOD_ID)
public final class DwForgeFix {
    public static final String MOD_ID = "dwforgefix";
    public static final Logger LOGGER = LogUtils.getLogger();

    public DwForgeFix() {
        LOGGER.info("[Dynamic Waters Forge Fix] loaded");
    }
}
