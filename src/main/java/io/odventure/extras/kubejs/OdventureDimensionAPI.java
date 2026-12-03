package io.odventure.extras.kubejs;

import com.mojang.logging.LogUtils;
import dev.latvian.mods.kubejs.typings.Info;
import io.odventure.extras.data.DimensionConfig;
import io.odventure.extras.data.DimensionRegistry;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * KubeJS binding: {@code OdventureDimension.create({...})}.
 *
 * <p>Every value coming from a script is treated as untrusted: a typo in a script must
 * produce a readable log line, never a crash during server startup.
 */
@SuppressWarnings("unused")
public class OdventureDimensionAPI {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String DEFAULT_NAMESPACE = "odventure";

    @Info("Create a custom dimension")
    public static void create(Map<String, Object> args) {
        if (args == null) {
            LOGGER.error("[Odventure Extras] OdventureDimension.create(...) was called without an argument object.");
            return;
        }

        ResourceLocation id = parseId(asString(args.get("id")), DEFAULT_NAMESPACE);
        if (id == null) {
            LOGGER.error("[Odventure Extras] OdventureDimension.create(...) needs a non-empty string 'id'.");
            return;
        }

        List<DimensionConfig.LayerConfig> layers = new ArrayList<>();
        Object layersRaw = args.get("layers");
        if (layersRaw instanceof List<?> layerList) {
            for (Object element : layerList) {
                if (!(element instanceof Map<?, ?> layerData)) {
                    LOGGER.warn("[Odventure Extras] Dimension '{}': a layer entry is not an object - skipped.", id);
                    continue;
                }
                ResourceLocation block = parseId(asString(layerData.get("block")), "minecraft");
                if (block == null) {
                    LOGGER.warn("[Odventure Extras] Dimension '{}': a layer entry has no 'block' - skipped.", id);
                    continue;
                }
                int height = asInt(layerData.get("height"), 1);
                if (height < 1) {
                    height = 1;
                }
                layers.add(new DimensionConfig.LayerConfig(block, height));
            }
        } else if (layersRaw != null) {
            LOGGER.warn("[Odventure Extras] Dimension '{}': 'layers' is not an array - the dimension gets no layers.", id);
        }
        if (layers.isEmpty()) {
            LOGGER.warn("[Odventure Extras] Dimension '{}' has no valid layers and will generate an empty void platform.", id);
        }

        DimensionConfig config = new DimensionConfig(
                id,
                layers,
                asBoolean(args.get("doDaylightCycle"), false),
                asBoolean(args.get("doWeatherCycle"), false),
                asBoolean(args.get("mobSpawnAllowed"), false),
                asBoolean(args.get("explosionBreakBlock"), false),
                asFloat(args.get("gravityModifier"), 1.0F),
                asInt(args.get("fixedBrightness"), 15),
                asBoolean(args.get("generateStructures"), false));

        if (args.containsKey("doWeatherCycle")) {
            LOGGER.warn("[Odventure Extras] Dimension '{}': 'doWeatherCycle' has no effect in 1.20.1 " +
                    "(the dimension type has no weather flag) - it is accepted and ignored.", id);
        }
        if (args.containsKey("gravityModifier") && asFloat(args.get("gravityModifier"), 1.0F) != 1.0F) {
            LOGGER.warn("[Odventure Extras] Dimension '{}': 'gravityModifier' has no effect in 1.20.1 " +
                    "(block gravity is controlled by the block, not the dimension) - it is accepted and ignored.", id);
        }

        DimensionRegistry.registerCustomDimension(config);
        LOGGER.info("[Odventure Extras] Registered KubeJS dimension '{}' ({} layer(s), structures {}).",
                id, layers.size(), config.isGenerateStructures() ? "enabled" : "disabled");
    }

    private static ResourceLocation parseId(String raw, String defaultNamespace) {
        if (raw == null || raw.isBlank()) {
            return null;
        }
        String value = raw.trim();
        String namespace = defaultNamespace;
        String path = value;
        int colon = value.indexOf(':');
        if (colon >= 0) {
            namespace = value.substring(0, colon);
            path = value.substring(colon + 1);
        }
        if (namespace.isBlank() || path.isBlank()) {
            return null;
        }
        try {
            return new ResourceLocation(namespace, path);
        } catch (Exception e) {
            LOGGER.error("[Odventure Extras] '{}' is not a valid resource id: {}", raw, e.toString());
            return null;
        }
    }

    private static String asString(Object value) {
        return value instanceof String s ? s : null;
    }

    private static boolean asBoolean(Object value, boolean fallback) {
        return value instanceof Boolean b ? b : fallback;
    }

    private static int asInt(Object value, int fallback) {
        // KubeJS hands numbers over as either Integer or Double.
        return value instanceof Number n ? n.intValue() : fallback;
    }

    private static float asFloat(Object value, float fallback) {
        return value instanceof Number n ? n.floatValue() : fallback;
    }
}
