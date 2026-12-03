package io.odventure.extras.kubejs;

import dev.latvian.mods.kubejs.KubeJSPlugin;
import dev.latvian.mods.kubejs.script.BindingsEvent;
import dev.latvian.mods.kubejs.script.ScriptType;
import io.odventure.extras.OdventureExtras;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;

public class OdventureExtrasKubeJSPlugin extends KubeJSPlugin {
    private static final Logger LOGGER = LogUtils.getLogger();

    @Override
    public void registerBindings(BindingsEvent event) {
        if (!OdventureExtras.isKubeJSLoaded()) {
            return;
        }

        LOGGER.info("Registering Odventure Extras KubeJS bindings");
        event.add("OdventureDimension", OdventureDimensionAPI.class);
        event.add("OdventureTeleporter", OdventureTeleporterAPI.class);
        event.add("OdventureBonusPackage", io.odventure.extras.kubejs.OdventureBonusPackageAPI.class);
    }

    @Override
    public void init() {
        if (!OdventureExtras.isKubeJSLoaded()) {
            return;
        }
    }
}