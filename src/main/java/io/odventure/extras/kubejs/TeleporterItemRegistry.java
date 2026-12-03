package io.odventure.extras.kubejs;

import com.mojang.logging.LogUtils;
import io.odventure.extras.data.BuiltInDimensions;
import io.odventure.extras.data.TeleporterConfig;
import io.odventure.extras.item.TeleporterItem;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegisterEvent;
import org.slf4j.Logger;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class TeleporterItemRegistry {

    private static final Logger LOGGER = LogUtils.getLogger();
    private static final List<TeleporterConfig> pendingRegistrations = new ArrayList<>();

    /** The teleporters that ship with the mod: one per built-in dimension plus the three vanilla ones. */
    public static final ResourceLocation BUILTIN_SAND_ID = BuiltInDimensions.sand().teleporterItemId();
    public static final ResourceLocation BUILTIN_MODULAR_ID = BuiltInDimensions.all().get(1).teleporterItemId();
    public static final ResourceLocation BUILTIN_MODULAR_STONE_ID = BuiltInDimensions.all().get(2).teleporterItemId();
    public static final ResourceLocation BUILTIN_OVERWORLD_ID =
            new ResourceLocation("odventure_extras", "overworld_teleporter");
    public static final ResourceLocation BUILTIN_NETHER_ID =
            new ResourceLocation("odventure_extras", "nether_teleporter");
    public static final ResourceLocation BUILTIN_END_ID =
            new ResourceLocation("odventure_extras", "end_teleporter");

    private static final ResourceLocation OVERWORLD_DIMENSION = new ResourceLocation("minecraft", "overworld");
    private static final ResourceLocation NETHER_DIMENSION = new ResourceLocation("minecraft", "the_nether");
    private static final ResourceLocation END_DIMENSION = new ResourceLocation("minecraft", "the_end");

    /** Default landing spot of the industrial presets. The item re-reads the configured one when used. */
    private static final BlockPos INDUSTRIAL_FALLBACK = new BlockPos(0, 64, 0);
    private static final int HOLD_TICKS = 40;

    public static void registerTeleporter(TeleporterConfig config) {
        pendingRegistrations.add(config);
    }

    /**
     * Built-in teleporters, available even without KubeJS.
     *
     * <p>These definitions never read the config file: items are registered before Forge loads
     * it. {@link TeleporterItem} applies the configured trigger, cooldown, landing spot and
     * durability when a built-in teleporter is actually used.
     */
    public static List<TeleporterConfig> builtInTeleporters() {
        List<TeleporterConfig> builtIns = new ArrayList<>();

        for (BuiltInDimensions.Definition definition : BuiltInDimensions.all()) {
            builtIns.add(builtIn(definition.teleporterItemId(), definition.dimensionId(), INDUSTRIAL_FALLBACK,
                    TeleporterConfig.ActivationMode.INSTANT, 20));
        }

        // Vanilla dimensions: no fixed landing spot, so a missing memory falls back to a
        // safe position search instead of a hard-coded coordinate.
        builtIns.add(builtIn(BUILTIN_OVERWORLD_ID, OVERWORLD_DIMENSION, null,
                TeleporterConfig.ActivationMode.HOLD, 40));
        builtIns.add(builtIn(BUILTIN_NETHER_ID, NETHER_DIMENSION, null,
                TeleporterConfig.ActivationMode.HOLD, 40));
        builtIns.add(builtIn(BUILTIN_END_ID, END_DIMENSION, null,
                TeleporterConfig.ActivationMode.HOLD, 40));

        return builtIns;
    }

    private static TeleporterConfig builtIn(ResourceLocation itemId, ResourceLocation dimension,
                                            BlockPos fallback, TeleporterConfig.ActivationMode activation,
                                            int cooldownTicks) {
        String key = itemId.getPath();
        return new TeleporterConfig(
                itemId,
                dimension,
                fallback,
                TeleporterConfig.TargetMode.LAST_POSITION,
                activation,
                HOLD_TICKS,
                true,
                cooldownTicks,
                List.of(Component.translatable("tooltip.odventure_extras." + key)),
                new ResourceLocation("odventure_extras", "item/" + key),
                true);
    }

    public static void registerItems(RegisterEvent event) {
        if (!event.getRegistryKey().equals(ForgeRegistries.Keys.ITEMS)) {
            return;
        }

        Set<ResourceLocation> registered = new HashSet<>();
        for (TeleporterConfig config : builtInTeleporters()) {
            registerOne(event, config, registered);
        }
        for (TeleporterConfig config : pendingRegistrations) {
            registerOne(event, config, registered);
        }
        pendingRegistrations.clear();
    }

    private static void registerOne(RegisterEvent event, TeleporterConfig config, Set<ResourceLocation> registered) {
        if (!registered.add(config.getItemId())) {
            LOGGER.warn("[Odventure Extras] Item id '{}' was registered twice - the later definition is skipped "
                    + "(built-in teleporters cannot be replaced by scripts).", config.getItemId());
            return;
        }
        TeleporterItem item = new TeleporterItem(config);
        event.register(ForgeRegistries.Keys.ITEMS, config.getItemId(), () -> item);
    }

    public static List<TeleporterConfig> getPendingRegistrations() {
        return pendingRegistrations;
    }
}
