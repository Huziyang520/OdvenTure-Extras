package io.odventure.extras.client;

import com.mojang.logging.LogUtils;
import io.odventure.extras.OdventureExtras;
import net.minecraftforge.fml.ModList;
import org.slf4j.Logger;

/**
 * Registers this mod's configuration screen through Neo Configuration Screen Port.
 *
 * <p>The port is not published to a Maven repository (its release jar is reobfuscated and
 * cannot be linked from a development workspace), so the single entry point is called
 * reflectively. Everything is optional: without the port the config file itself keeps
 * working and only the in-game screen is missing.
 */
public final class ConfigScreenIntegration {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String PORT_MOD_ID = "neoconfigurationscreenport";
    private static final String REGISTRATION_CLASS =
            "com.huziyang.neoconfigurationscreenport.forge.ConfigScreenRegistration";

    private ConfigScreenIntegration() {
    }

    public static void registerIfPresent() {
        if (!ModList.get().isLoaded(PORT_MOD_ID)) {
            LOGGER.info("[Odventure Extras] Neo Configuration Screen Port is not installed - " +
                    "the in-game configuration screen stays unavailable.");
            return;
        }
        try {
            Class.forName(REGISTRATION_CLASS)
                    .getMethod("register", String.class)
                    .invoke(null, OdventureExtras.MODID);
            LOGGER.info("[Odventure Extras] Configuration screen registered through Neo Configuration Screen Port.");
        } catch (Throwable t) {
            LOGGER.warn("[Odventure Extras] The configuration screen could not be registered: {}", t.toString());
        }
    }
}
