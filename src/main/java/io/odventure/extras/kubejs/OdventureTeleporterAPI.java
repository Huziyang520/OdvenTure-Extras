package io.odventure.extras.kubejs;

import com.mojang.logging.LogUtils;
import dev.latvian.mods.kubejs.typings.Info;
import io.odventure.extras.data.TeleporterConfig;
import io.odventure.extras.data.TeleporterResourceWriter;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * KubeJS binding: {@code OdventureTeleporter.create({...})}.
 *
 * <p>Script values are validated: a bad entry is logged and skipped instead of
 * throwing during startup.
 */
@SuppressWarnings("unused")
public class OdventureTeleporterAPI {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final String DEFAULT_NAMESPACE = "odventure";

    @Info("Create a teleporter item")
    public static void create(Map<String, Object> args) {
        if (args == null) {
            LOGGER.error("[Odventure Extras] OdventureTeleporter.create(...) was called without an argument object.");
            return;
        }

        ResourceLocation itemId = parseId(asString(args.get("itemId")), DEFAULT_NAMESPACE);
        if (itemId == null) {
            LOGGER.error("[Odventure Extras] OdventureTeleporter.create(...) needs a non-empty string 'itemId'.");
            return;
        }
        ResourceLocation boundDimension = parseId(asString(args.get("boundDimension")), DEFAULT_NAMESPACE);
        if (boundDimension == null) {
            LOGGER.error("[Odventure Extras] Teleporter '{}' needs a non-empty string 'boundDimension'.", itemId);
            return;
        }

        BlockPos targetPos = null;
        Object targetRaw = args.get("targetPos");
        if (targetRaw instanceof Map<?, ?> target) {
            targetPos = new BlockPos(
                    asInt(target.get("x"), 0),
                    asInt(target.get("y"), 64),
                    asInt(target.get("z"), 0));
        }

        TeleporterConfig.TargetMode targetMode = parseTargetMode(asString(args.get("targetMode")), targetPos);
        TeleporterConfig.ActivationMode activation = parseActivation(asString(args.get("activation")));

        int holdTicks = asInt(args.get("holdTicks"), 40);
        if (holdTicks < 1) {
            holdTicks = 40;
        }

        int cooldownTick = asInt(args.get("cooldownTick"), 20);
        if (cooldownTick < 0) {
            cooldownTick = 0;
        }

        List<Component> tooltip = new ArrayList<>();
        Object tooltipRaw = args.get("tooltip");
        if (tooltipRaw instanceof List<?> lines) {
            for (Object line : lines) {
                if (line != null) {
                    tooltip.add(Component.literal(String.valueOf(line)));
                }
            }
        } else if (tooltipRaw != null) {
            LOGGER.warn("[Odventure Extras] Teleporter '{}': 'tooltip' is not an array - ignored.", itemId);
        }

        ResourceLocation modelResource = parseId(asString(args.get("modelResource")), null);

        TeleporterConfig config = new TeleporterConfig(
                itemId,
                boundDimension,
                targetPos,
                targetMode,
                activation,
                holdTicks,
                asBoolean(args.get("infiniteUse"), true),
                cooldownTick,
                tooltip,
                modelResource);

        TeleporterItemRegistry.registerTeleporter(config);
        // Items need a model or they render as a missing texture; generate one when the
        // script asked for a custom texture.
        TeleporterResourceWriter.writeModel(itemId, modelResource);

        LOGGER.info("[Odventure Extras] Registered teleporter '{}' -> {} (target {}, activation {}).",
                itemId, boundDimension, targetMode, activation);
    }

    /** {@code targetMode: "last" | "fixed"}; defaults to "last" when a targetPos is given, else "last" too. */
    private static TeleporterConfig.TargetMode parseTargetMode(String raw, BlockPos targetPos) {
        if (raw != null) {
            String value = raw.trim().toLowerCase();
            if (value.equals("fixed") || value.equals("position")) {
                return TeleporterConfig.TargetMode.FIXED;
            }
            if (value.equals("last") || value.equals("last_position") || value.equals("back")) {
                return TeleporterConfig.TargetMode.LAST_POSITION;
            }
            LOGGER.warn("[Odventure Extras] Unknown targetMode '{}' - using 'last'.", raw);
        }
        return TeleporterConfig.TargetMode.LAST_POSITION;
    }

    private static TeleporterConfig.ActivationMode parseActivation(String raw) {
        if (raw != null) {
            String value = raw.trim().toLowerCase();
            if (value.equals("hold") || value.equals("long") || value.equals("charge")) {
                return TeleporterConfig.ActivationMode.HOLD;
            }
            if (value.equals("instant") || value.equals("click") || value.equals("right_click")) {
                return TeleporterConfig.ActivationMode.INSTANT;
            }
            LOGGER.warn("[Odventure Extras] Unknown activation '{}' - using 'instant'.", raw);
        }
        return TeleporterConfig.ActivationMode.INSTANT;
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
        if (namespace == null || namespace.isBlank() || path.isBlank()) {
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
        return value instanceof Number n ? n.intValue() : fallback;
    }
}
